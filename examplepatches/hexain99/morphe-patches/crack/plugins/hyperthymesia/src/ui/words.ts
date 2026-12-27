// What the plugin's screens call the kinds of memories and the links between them.

export const KINDS: Record<string, string> = {
  entity: '인물·사물',
  scene: '장면',
  rule: '규칙',
  state: '상태',
  promise: '약속',
  report: '전해 들은 일',
};

/** The phases of a promise. */
export const PHASES: Record<string, string> = {
  open: '아직 지키지 않음',
  due: '지킬 때가 됨',
  fulfilled: '지킴',
  abandoned: '그만둠',
};

/** Who put a memory on the standing list. */
export const LISTED_BY: Record<string, string> = { player: '직접 붙임', on: 'AI가 붙임' };

export const ROLE_NAMES: Record<string, string> = {
  actor: '한 사람',
  recipient: '받는 사람',
  item: '물건',
  location: '장소',
  witness: '본 사람',
  condition: '조건',
  speaker: '말한 사람',
  about: '내용',
  subject: '대상',
  holder: '가진 사람',
  place: '있는 곳',
  qualifier: '상대',
  reason: '계기',
};
