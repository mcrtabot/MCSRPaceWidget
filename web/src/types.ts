export type TimelineItem = {
  type: string;
  igt: number;
};

export type TimelineData = {
  timelines: TimelineItem[];
  igt: number | null;
};

export type PBSetting = { [key in string]?: string };

export type TimelineNextItemStyle = 'hyphen' | 'random' | 'igt';

export type Setting = {
  label: { [key: string]: string };
  /** 共通アイコンセットの id (icon/<id>/)。未指定ならテーマ同梱の icon/ を使う */
  iconSet?: string;
  /** true で Indicator の顔を走者のスキンにする */
  faceSkin?: boolean;
  /** Visual Timeline で PB が無いときに最初から見せる幅（秒）。既定 600 */
  scaleMinSeconds?: number;
  /** Visual Timeline の横軸を伸ばす単位（秒）。既定 180 */
  scaleStepSeconds?: number;
  segmentLabel: { [key: string]: string[] };
  enteringDuration: number;
  pbTimelineTitle: string;
  paceTimelineTitle: string;
  nextItemStyle: TimelineNextItemStyle;
};

export type Theme = {
  name: string;
  timeline: boolean;
  indicator: boolean;
  segment: boolean;
};

/** icon/<id>/icons.json の中身 */
export type IconSetData = {
  name: string;
  icons: { [type: string]: string };
};

/** 解決済みのアイコンセット。id は /icon/<id>/ のパスに使う */
export type IconSet = IconSetData & { id: string };

/** /api/player の応答。id は Minecraft ID か UUID */
export type Player = {
  id: string;
  source: 'setting' | 'stats' | 'record';
};

/** /api/environment の応答。ウィジェットが動く前提が揃っているか */
export type Environment = {
  worldPath: string | null;
  /** SpeedRunIGT の Auto Save Interval。TICKS / PAUSE / NONE。読めなければ null */
  autoSaveInterval: string | null;
  optionsPath: string | null;
  autoSaveIntervalOk: boolean;
};
