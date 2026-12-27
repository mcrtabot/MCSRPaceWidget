package com.oyaniwatori.mcsrwidget.utils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Minecraft の latest.log から、最後に入ったワールドを調べる。
 *
 * latest_world.json は SpeedRunIGT が最初のイベント（鉄など）を記録するまで前のワールドを
 * 指したままなので、それより早く切り替わりを知るために使う。
 *
 * 入場の行のスレッド名に SeedQueue がワールドを入れている。新規でも再入場でも出る。
 * [Server thread #123/INFO]: <player> joined the game → Random Speedrun #123 か Set Speedrun #123
 * [Server thread - <name>/INFO]: <player> joined the game → <name>
 */
class WorldLog {
    private static final Pattern JOINED = Pattern
            .compile("^\\[[^\\]]*\\] \\[Server thread (?:(#\\d+)|- (.+))/INFO\\]: \\S+ joined the game$");
    /** SeedQueue がスレッド名で「#番号」に縮めるワールド名 */
    private static final String[] NUMBERED_PREFIXES = { "Random Speedrun ", "Set Speedrun " };
    private static final int BUFFER_SIZE = 64 * 1024;

    private static File currentLog;
    private static long offset;
    /** スレッド名から取ったもの。「#番号」かワールド名 */
    private static String lastWorld;

    /** 最後に入ったワールドのパス。ログから分からなければ null */
    static synchronized String findWorldPath(File minecraftDir) {
        File log = new File(new File(minecraftDir, "logs"), "latest.log");
        try {
            readAppended(log);
        } catch (IOException e) {
            return null;
        }
        if (lastWorld == null) {
            return null;
        }
        File world = findWorld(new File(minecraftDir, "saves"));
        return world == null ? null : world.getPath();
    }

    private static File findWorld(File savesDir) {
        if (!lastWorld.startsWith("#")) {
            File world = new File(savesDir, lastWorld);
            return world.isDirectory() ? world : null;
        }

        // 同じ番号が両方に残っていることがある。session.lock はワールドを開くたびに
        // 書き直されるので、新しい方がいまのワールド
        File latest = null;
        long latestOpened = -1;
        for (String prefix : NUMBERED_PREFIXES) {
            File world = new File(savesDir, prefix + lastWorld);
            long opened = new File(world, "session.lock").lastModified();
            if (world.isDirectory() && opened > latestOpened) {
                latest = world;
                latestOpened = opened;
            }
        }
        return latest;
    }

    /** 何度も呼ばれるので、前回から増えた分だけを読む */
    private static void readAppended(File log) throws IOException {
        try (RandomAccessFile file = new RandomAccessFile(log, "r")) {
            long length = file.length();
            // 別のインスタンスか、ゲームの再起動などでログが作り直された
            if (!log.equals(currentLog) || length < offset) {
                currentLog = log;
                offset = 0;
                lastWorld = null;
            }

            file.seek(offset);
            byte[] buffer = new byte[BUFFER_SIZE];
            ByteArrayOutputStream line = new ByteArrayOutputStream();
            long position = offset;
            int size;
            while ((size = file.read(buffer)) > 0) {
                int start = 0;
                for (int i = 0; i < size; i++) {
                    if (buffer[i] == '\n') {
                        line.write(buffer, start, i - start);
                        readLine(new String(line.toByteArray(), StandardCharsets.UTF_8));
                        line.reset();
                        start = i + 1;
                        // 書きかけの行は次回読み直すので、行の終わりまでしか進めない
                        offset = position + start;
                    }
                }
                line.write(buffer, start, size - start);
                position += size;
            }
        }
    }

    private static void readLine(String line) {
        if (!line.contains(" joined the game")) {
            return;
        }
        Matcher matcher = JOINED.matcher(line.trim());
        if (matcher.matches()) {
            lastWorld = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
        }
    }
}
