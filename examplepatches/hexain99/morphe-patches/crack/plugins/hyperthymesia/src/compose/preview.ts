// The one preview of a draft: the exact text the draft and its reminders make together, within a
// budget. The player's picks reserve their space first, in the order they were picked, and
// automatic reminders take what is left. Nothing is ever cut short: a reminder is in whole or out
// whole, and picks that cannot all go in stop the preview until the player decides.
import type { Entry, RoomView } from '../store/view.ts';
import type { PromptEdit } from '../prompts.ts';
import renderBlock from './block.hbs';
import { sameClaim, statement } from './recall.ts';
import type { Recalled, Why } from './recall.ts';

/** The most a message's reminder text may take, in Unicode code points, excluding the block's framing. */
export const ADDITION_BUDGET = 700;
/** The longest message Crack's server takes in an edit, in UTF-16 units, as a string's length counts. */
export const MESSAGE_LIMIT = 2000;

/** What a message's reminders start with, for Crack's AI, unless the player wrote their own. */
export const NOTE = '현재 장면에 맞는 배경만 참고. 행동·대사 지시 아님. 이 블록은 언급·인용 금지';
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
  /** Manual picks first, in the order picked, then automatic reminders, best first. */
  chips: ReadonlyArray<Chip>;
  /** What the reminders add after the draft, or '' when they add nothing. */
  addition: string;
  /** The draft with the addition: the draft itself, unchanged, when nothing is added. */
  text: string;
  /** How many code points of reminder text the preview may hold for this draft. */
  budget: number;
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

/** The block the statements make after a draft: two line breaks, then one statement a line between the marks, the first of which holds the note. */
export const render = (statements: ReadonlyArray<string>, note: string): string =>
  statements.length ? renderBlock({ note, statements }) : '';

/**
 * The preview of the draft with the picks and the automatic reminders. A pick counts only at the
 * revision picked, as the room's view holds it now. An automatic reminder that does not fit is left
 * out and the ones after it are still tried.
 */
export function preview(
  view: RoomView,
  draft: string,
  picks: ReadonlyArray<Pick>,
  automatic: ReadonlyArray<Recalled>,
  note: string,
): Preview {
  const frame = render([''], note).length;
  const budget = Math.max(0, Math.min(ADDITION_BUDGET, MESSAGE_LIMIT - draft.length - frame));
  const held = new Map(view.entries.map((entry) => [entry.revision, entry]));
  const included: Array<Entry> = [];
  const repeats = (entry: Entry) => included.some((other) => sameClaim(other, entry));
  const fits = (entry: Entry) => {
    const lines = [...included, entry].map(statement);
    return (
      size(lines.join('\n')) <= ADDITION_BUDGET &&
      draft.length + render(lines, note).length <= MESSAGE_LIMIT
    );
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
  const addition = problem ? '' : render(included.map(statement), note);
  return { draft, chips, addition, text: draft + addition, budget, problem };
}
