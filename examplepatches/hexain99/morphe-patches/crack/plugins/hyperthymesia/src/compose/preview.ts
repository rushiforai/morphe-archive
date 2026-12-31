// The one preview of a draft: the exact text the draft and its reminders make together, within a
// budget. The player's picks reserve their space first, in the order they were picked, and
// automatic reminders take what is left. Nothing is ever cut short: a reminder is in whole or out
// whole, and picks that cannot all go in stop the preview until the player decides. The room's
// standing list, the memories the story must not forget, goes with every text
// whatever it says, within a budget of its own: it gets only the space the reminders leave in the
// message, and lines that do not fit are left out. How the characters of the scene speak to each other
// has another space, which it gets after the automatic reminders and before the list, and only what
// recall found of it goes. Crack's model forgets how someone spoke once they left the story for a while,
// so it is needed while they are there or come back, and it is no use while they are away.
import type { Entry, RoomView } from '../store/view.ts';
import type { PromptEdit } from '../prompts.ts';
import renderBlock from './block.hbs';
import { claim, statement } from './recall.ts';
import type { Recalled, Why } from './recall.ts';

/** The most a message's reminder text may take, in Unicode code points, excluding the block's framing. `limitOf` doubles it in a reply. */
export const ADDITION_BUDGET = 700;
/** The most the lines of the standing list may take besides, in Unicode code points, excluding `LIST_NOTE`. `limitOf` doubles it in a reply. */
export const LIST_BUDGET = 300;
/** The space of how characters speak to each other, in Unicode code points, excluding `SPEECH_NOTE`. `limitOf` doubles it in a reply. */
const SPEECH_BUDGET = 300;
/** A budget of what goes with one message: twice as much when the reply before it holds that, which has more space. */
export const limitOf = (budget: number, inReply: boolean): number =>
  inReply ? 2 * budget : budget;
/** The longest message Crack's server takes in an edit, in UTF-16 units, as a string's length counts. */
export const MESSAGE_LIMIT = 2000;

/** What a message's reminders start with, for Crack's AI, unless the player wrote their own. */
export const NOTE =
  "현재 장면에 맞는 배경만 참고. 최근 대화와 다르면 대화가 우선. 기억 속 '내일'·'모레'·'어제'는 오늘 기준이 아님. 언제인지 모르면 날을 단정하지 말 것. 행동·대사 지시 아님. 이 블록은 언급·인용 금지";
/** What the standing list starts with, for Crack's AI, which would else bring up whoever it names. */
export const LIST_NOTE =
  '아래는 설정 이후 달라진 현재 상태로, 설정보다 우선. 등장할 때만 반영하고 없는 인물·일을 먼저 꺼내지 말 것. 최근 대화와 다르면 대화가 우선';
/** What the lines of how characters speak start with, for Crack's AI. The block's own note says it gives no lines to speak. */
export const SPEECH_NOTE =
  '아래는 인물이 상대를 부르는 호칭과 말투로, 설정보다 우선. 그 인물이 말할 때 그대로 유지할 것. 최근 대화에서 달라졌으면 대화가 우선';
/** The longest note, in code points: it takes its room from what the player types. */
export const NOTE_LIMIT = 300;

/** The length of a text in Unicode code points. */
export const size = (text: string): number => Array.from(text).length;

/** An entry the player picked with `@`, at the revision that was shown. */
export interface Pick {
  nodeId: string;
  revision: number;
  title: string;
}

export interface Chip {
  nodeId: string;
  revision: number;
  title: string;
  origin: 'manual' | 'auto';
  /** Why an automatic reminder was recalled. */
  why?: Why;
  /** The sentence the chip adds to the message, or '' for a pick the room no longer holds. */
  statement: string;
  /**
   * 'in' when its statement is in the preview. 'stale' for a pick whose revision the room no longer
   * holds, 'over' for one there is no space for, and 'repeat' for one that says what an
   * earlier chip says.
   */
  status: 'in' | 'stale' | 'over' | 'repeat';
}

export interface Preview {
  draft: string;
  /** Manual picks first, in the order picked, then the automatic reminders, best first, then how the characters speak, then the lines of the standing list, in the order they get space, and last what is left out for space. */
  chips: ReadonlyArray<Chip>;
  /** What the reminders add after the draft, or '' when they add nothing. */
  addition: string;
  /** Why nothing is added although the player picked something, for the player to resolve. */
  problem: 'stale' | 'over' | null;
  /** For a preview of what the reply before the message holds: the one of what the message itself takes, when that reply cannot. */
  inMessage?: () => Preview;
}

/** Why picks hold a message, for the player to read. */
export const PROBLEMS = {
  stale: '고른 기억이 바뀌었거나 이 채팅에서 빠졌습니다. 빼거나 다시 골라 주세요.',
  over: '고른 기억이 한도를 넘습니다. 하나를 빼 주세요.',
};

/** The note with the player's edit, on one line. */
export const noteOf = ({ own, added }: PromptEdit): string =>
  [own || NOTE, added].join(' ').replace(/\s+/g, ' ').trim();

/** The block the statements, how the characters speak, and the lines of the standing list make after a draft: two line breaks, then one of them a line between the marks, the first of which holds the note. */
export const render = (
  statements: ReadonlyArray<string>,
  note: string,
  lines: ReadonlyArray<string> = [],
  speech: ReadonlyArray<string> = [],
): string =>
  statements.length || lines.length || speech.length
    ? renderBlock({
        note,
        statements,
        speechNote: SPEECH_NOTE,
        speech,
        listNote: LIST_NOTE,
        lines,
      })
    : '';

/** The node ID the whole standing list goes by where one chip stands for it. */
export const LIST_ID = 'standing';
/** The node ID that how the characters speak goes by where one chip stands for all of it. */
export const SPEECH_ID = 'speech';
export const isSpeech = (chip: Chip): boolean => chip.why?.by === 'speech';
/** Whether a chip is a line of the standing list. */
export const isListed = (chip: Chip): boolean => chip.why?.by === 'standing';

/**
 * The preview of the draft with the picks and the automatic reminders. A pick counts only at the
 * revision picked, as the room's view holds it now. An automatic reminder that does not fit is left
 * out, and the ones after it are still tried. The standing list goes with any text but an empty one,
 * without the memories whose node IDs `without` holds, or not at all when it holds `LIST_ID`. With
 * `inReply` the reply before the draft's message holds the addition, so it takes no space of the draft's message
 * and the budgets are doubled. Of how the characters speak only what is among `automatic` goes, or none
 * when `without` holds `SPEECH_ID`, as far as the automatic reminders leave the message space and within
 * `SPEECH_BUDGET`. One that gets no space there goes as any other reminder.
 * Whatever gets no space at all has a chip that is 'over'.
 */
export function preview(
  view: RoomView,
  draft: string,
  picks: ReadonlyArray<Pick>,
  automatic: ReadonlyArray<Recalled>,
  note: string,
  without: ReadonlyArray<string> = [],
  inReply = false,
): Preview {
  const hasRoom = (addition: string) => inReply || draft.length + addition.length <= MESSAGE_LIMIT;
  const held = new Map(view.entries.map((entry) => [entry.revision, entry]));
  const included: Array<Entry> = [];
  const claims = new Set<string>();
  const speech: Array<string> = [];
  /** What the budget holds so far, with a line break after each statement. */
  let used = 0;
  const include = (entry: Entry) => {
    included.push(entry);
    claims.add(claim(entry));
    used += size(statement(entry)) + 1;
  };
  const repeats = (entry: Entry) => claims.has(claim(entry));
  const fits = (entry: Entry) =>
    used + size(statement(entry)) <= limitOf(ADDITION_BUDGET, inReply) &&
    hasRoom(render([...included, entry].map(statement), note, [], speech));

  const chips: Array<Chip> = [];
  for (const pick of picks) {
    const entry = held.get(pick.revision);
    const status = !entry ? 'stale' : repeats(entry) ? 'repeat' : fits(entry) ? 'in' : 'over';
    if (entry && status === 'in') {
      include(entry);
    }
    chips.push({ ...pick, origin: 'manual', statement: entry ? statement(entry) : '', status });
  }
  const problem = chips.some((chip) => chip.status === 'stale')
    ? 'stale'
    : chips.some((chip) => chip.status === 'over')
      ? 'over'
      : null;
  const goes = !!draft.trim() && !problem;
  const chip = (entry: Entry, why: Why, status: Chip['status']): Chip => ({
    nodeId: entry.nodeId,
    revision: entry.revision,
    title: entry.title,
    origin: 'auto',
    why,
    statement: statement(entry),
    status,
  });
  const recalled = problem ? [] : automatic;
  const remind = (reminders: ReadonlyArray<Recalled>) => {
    for (const { entry, why } of reminders) {
      if (!repeats(entry) && fits(entry)) {
        include(entry);
        chips.push(chip(entry, why, 'in'));
      }
    }
  };
  const called = recalled.flatMap(
    ({ entry }) => view.speech.find((each) => each.revision === entry.revision) ?? [],
  );
  const spoken =
    goes && !without.includes(SPEECH_ID)
      ? called.filter((entry) => !repeats(entry) && !without.includes(entry.nodeId))
      : [];
  const inSpeechBudget = (entry: Entry, before: ReadonlyArray<string>) =>
    size([...before, statement(entry)].join('\n')) <= limitOf(SPEECH_BUDGET, inReply);
  /** The revisions of the lines the space of speech holds, which take none of the reminders'. */
  const own = new Set<number>();
  const planned: Array<string> = [];
  for (const entry of spoken) {
    if (inSpeechBudget(entry, planned)) {
      planned.push(statement(entry));
      own.add(entry.revision);
    }
  }
  remind(recalled.filter(({ entry }) => !own.has(entry.revision)));
  for (const entry of spoken) {
    if (
      !repeats(entry) &&
      inSpeechBudget(entry, speech) &&
      hasRoom(render(included.map(statement), note, [], [...speech, statement(entry)]))
    ) {
      speech.push(statement(entry));
      claims.add(claim(entry));
      chips.push(chip(entry, { by: 'speech' }, 'in'));
    }
  }
  // A recalled line whose own space the message had no room for may still fit without that space's note.
  remind(recalled);
  const lines: Array<string> = [];
  const listed =
    goes && !without.includes(LIST_ID)
      ? view.standing.filter((entry) => !without.includes(entry.nodeId))
      : [];
  for (const entry of listed) {
    const next = [...lines, statement(entry)];
    if (
      !repeats(entry) &&
      size(next.join('\n')) <= limitOf(LIST_BUDGET, inReply) &&
      hasRoom(render(included.map(statement), note, next, speech))
    ) {
      lines.push(statement(entry));
      claims.add(claim(entry));
      chips.push(chip(entry, { by: 'standing' }, 'in'));
    }
  }
  for (const { entry, why } of [
    ...recalled,
    ...listed.map((entry): Recalled => ({ entry, why: { by: 'standing' } })),
  ]) {
    if (!repeats(entry)) {
      claims.add(claim(entry));
      chips.push(chip(entry, why, 'over'));
    }
  }
  const addition = problem ? '' : render(included.map(statement), note, lines, speech);
  return { draft, chips, addition, problem };
}
