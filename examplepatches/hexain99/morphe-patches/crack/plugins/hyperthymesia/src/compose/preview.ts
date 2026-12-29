// The one preview of a draft: the exact text the draft and its reminders make together, within a
// budget. The player's picks reserve their space first, in the order they were picked, and
// automatic reminders take what is left. Nothing is ever cut short: a reminder is in whole or out
// whole, and picks that cannot all go in stop the preview until the player decides. The room's
// standing list, the memories the story must not forget, goes with every text
// whatever it says, within a budget of its own: it gets only the space the reminders leave in the
// message, and lines that do not fit are left out.
import type { Entry, RoomView } from '../store/view.ts';
import type { PromptEdit } from '../prompts.ts';
import renderBlock from './block.hbs';
import { sameClaim, statement } from './recall.ts';
import type { Recalled, Why } from './recall.ts';

/** The most a message's reminder text may take, in Unicode code points, excluding the block's framing. */
export const ADDITION_BUDGET = 700;
/** The most the lines of the standing list may take besides, in Unicode code points, excluding `LIST_NOTE`. */
export const LIST_BUDGET = 300;
/** The longest message Crack's server takes in an edit, in UTF-16 units, as a string's length counts. */
export const MESSAGE_LIMIT = 2000;

/** What a message's reminders start with, for Crack's AI, unless the player wrote their own. */
export const NOTE = '현재 장면에 맞는 배경만 참고. 행동·대사 지시 아님. 이 블록은 언급·인용 금지';
/** What the standing list starts with, for Crack's AI, which would else bring up whoever it names. */
export const LIST_NOTE =
  '아래는 설정 이후 달라진 현재 상태로, 설정보다 우선. 등장할 때만 반영하고 없는 인물·일을 먼저 꺼내지 말 것. 최근 대화와 다르면 대화가 우선';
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
   * holds, 'over' for a reminder the budget has no room for, and 'repeat' for one that says what an
   * earlier chip says.
   */
  status: 'in' | 'stale' | 'over' | 'repeat';
}

export interface Preview {
  draft: string;
  /** Manual picks first, in the order picked, then automatic reminders, best first, then the lines of the standing list that go in. */
  chips: ReadonlyArray<Chip>;
  /** What the reminders add after the draft, or '' when they add nothing. */
  addition: string;
  /** Why nothing is added although the player picked something, for the player to resolve. */
  problem: 'stale' | 'over' | null;
}

/** Why picks hold a message, for the player to read. */
export const PROBLEMS = {
  stale: '고른 기억이 바뀌었거나 이 채팅에서 빠졌습니다. 빼거나 다시 골라 주세요.',
  over: '고른 기억이 한도를 넘습니다. 하나를 빼 주세요.',
};

/** The note with the player's edit, on one line. */
export const noteOf = ({ own, added }: PromptEdit): string =>
  [own || NOTE, added].join(' ').replace(/\s+/g, ' ').trim();

/** The block the statements and the lines of the standing list make after a draft: two line breaks, then one of them a line between the marks, the first of which holds the note. */
export const render = (
  statements: ReadonlyArray<string>,
  note: string,
  lines: ReadonlyArray<string> = [],
): string =>
  statements.length || lines.length
    ? renderBlock({ note, statements, listNote: LIST_NOTE, lines })
    : '';

/** The node ID the whole standing list goes by where one chip stands for it. */
export const LIST_ID = 'standing';
/** Whether a chip is a line of the standing list. */
export const isListed = (chip: Chip): boolean => chip.why?.by === 'standing';

/**
 * The preview of the draft with the picks and the automatic reminders. A pick counts only at the
 * revision picked, as the room's view holds it now. An automatic reminder that does not fit is left
 * out and the ones after it are still tried. The standing list goes with any text but an empty one,
 * without the memories whose node IDs `without` holds, or not at all when it holds `LIST_ID`. With
 * `inReply` the reply before the draft's message holds the addition, so it takes no space of the draft's message.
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
  const repeats = (entry: Entry) => included.some((other) => sameClaim(other, entry));
  const fits = (entry: Entry) => {
    const lines = [...included, entry].map(statement);
    return size(lines.join('\n')) <= ADDITION_BUDGET && hasRoom(render(lines, note));
  };

  const chips: Array<Chip> = [];
  for (const pick of picks) {
    const entry = held.get(pick.revision);
    const status = !entry ? 'stale' : repeats(entry) ? 'repeat' : fits(entry) ? 'in' : 'over';
    if (entry && status === 'in') {
      included.push(entry);
    }
    chips.push({ ...pick, origin: 'manual', statement: entry ? statement(entry) : '', status });
  }
  const problem = chips.some((chip) => chip.status === 'stale')
    ? 'stale'
    : chips.some((chip) => chip.status === 'over')
      ? 'over'
      : null;
  if (!problem) {
    for (const { entry, why } of automatic) {
      const status = repeats(entry) ? 'repeat' : fits(entry) ? 'in' : 'over';
      if (status === 'in') {
        included.push(entry);
      }
      if (status !== 'repeat') {
        chips.push({
          nodeId: entry.nodeId,
          revision: entry.revision,
          title: entry.title,
          origin: 'auto',
          why,
          statement: statement(entry),
          status,
        });
      }
    }
  }
  const lines: Array<string> = [];
  const listed = draft.trim() && !problem && !without.includes(LIST_ID);
  for (const entry of listed ? view.standing : []) {
    const next = [...lines, statement(entry)];
    if (
      !repeats(entry) &&
      !without.includes(entry.nodeId) &&
      size(next.join('\n')) <= LIST_BUDGET &&
      hasRoom(render(included.map(statement), note, next))
    ) {
      lines.push(statement(entry));
      chips.push({
        nodeId: entry.nodeId,
        revision: entry.revision,
        title: entry.title,
        origin: 'auto',
        why: { by: 'standing' },
        statement: statement(entry),
        status: 'in',
      });
    }
  }
  const addition = problem ? '' : render(included.map(statement), note, lines);
  return { draft, chips, addition, problem };
}
