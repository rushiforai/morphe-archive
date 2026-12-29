// The chat's messages as the plugin reads them: which replies can hold wiki text, how much each has
// room for, and what the chat's latest messages say. All lists are newest first, as Crack answers.
import { REPLY_LIMIT } from '../../chat/src/api.ts';
import type { Addition } from '../../chat/src/api.ts';
import { hasNote } from '../../lib/reply-notes.ts';
import { compact, withoutNotes, wrap } from './select.ts';
import type { StoryMessage } from '../../lib/crack-chat.ts';

const MOST_REPLIES = 6;
/** The least room worth using in one of several replies. */
const LEAST_ROOM = 100;

export interface Row {
  id: string;
  role: string;
  content: string;
  /** The turn a reply answers, which its rerolled versions share. '' for none. */
  turn: string;
  /** Whether it is a finished reply that Crack lets the player edit. */
  editable: boolean;
  /** Whether it is something said in the chat, not an error or a message still being written. */
  said: boolean;
  reroll: boolean;
}

/** A message of a page of the chat, with what else says whether its text can be changed. */
export interface ListedMessage extends StoryMessage {
  error?: unknown;
  reroll?: boolean;
  isEditable?: boolean;
  canEdit?: boolean;
  isPrologue?: boolean;
}

const DONE = new Set(['end', 'completed', 'complete', 'done', 'success']);
const UNDONE = new Set(['start', 'error', 'timeout', 'pending', 'generating']);
const SCENES = new Set(['eventDirection', 'eventEntry', 'epilogue']);

export function toRow(raw: ListedMessage): Row {
  const { content = '', kind = '', role, status } = raw;
  const gone = !!raw.error || !!raw.isDeleted;
  return {
    id: raw._id,
    role,
    content,
    turn: raw.parentTurnId ?? '',
    editable:
      role === 'assistant' &&
      !gone &&
      !SCENES.has(kind) &&
      (!status || DONE.has(status)) &&
      raw.isEditable !== false &&
      raw.canEdit !== false &&
      !raw.isPrologue &&
      !!content.trim(),
    said: !gone && !(status && UNDONE.has(status)) && kind !== 'eventDirection' && !!content,
    reroll: !!raw.reroll,
  };
}

/** What the latest messages say, at most `count` of them. Of a reply's versions, `chosen` or else the newest counts. */
export function historyOf(rows: ReadonlyArray<Row>, count: number, chosen?: string): Array<string> {
  const said: Array<string> = [];
  for (let at = 0; at < rows.length && said.length < count; at++) {
    let row = rows[at];
    if (row.role === 'assistant' && row.turn) {
      const versions = [row];
      while (rows[at + 1]?.role === 'assistant' && rows[at + 1].turn === row.turn) {
        versions.push(rows[++at]);
      }
      row = versions.find((version) => version.id === chosen) ?? row;
    } else if (row.role !== 'assistant' && row.role !== 'user') {
      continue;
    }
    const words = compact(
      withoutNotes(row.said ? row.content : '')
        .replace(/https?:\/\/\S+/g, ' ')
        .replace(/```[\s\S]*?```/g, ' '),
    );
    if (words) {
      said.push(words.slice(-1400));
    }
  }
  return said;
}

/**
 * The replies the story's AI reads last, newest first: the one the player's message answers, and
 * before it one for each turn as long as it is clear which version counts. Empty when the last one
 * cannot be edited, or when `chosen` is no version of it.
 */
export function repliesOf(rows: ReadonlyArray<Row>, chosen?: string): Array<Row> {
  const newest = rows[0] as Row | undefined;
  if (!newest?.editable) {
    return [];
  }
  const start = chosen ? rows.findIndex((row) => row.id === chosen) : 0;
  const top = rows[start] as Row | undefined;
  if (
    !top ||
    (start > 0 &&
      (!newest.turn ||
        rows.slice(0, start + 1).some((row) => !row.editable || row.turn !== newest.turn)))
  ) {
    return [];
  }
  const replies = [top];
  let at = start + 1;
  while (top.turn && rows[at]?.role === 'assistant' && rows[at].turn === top.turn) {
    at++;
  }
  while (at < rows.length - 1 && replies.length < MOST_REPLIES) {
    const [message, reply] = [rows[at], rows[at + 1]];
    at += 2;
    if (
      message.role !== 'user' ||
      !reply.editable ||
      reply.reroll ||
      rows[at]?.role === 'assistant' ||
      (reply.turn && replies.some((each) => each.turn === reply.turn))
    ) {
      break;
    }
    replies.push(reply);
  }
  return replies;
}

/** The text in as many parts as there are rooms, each at most as long as its room and none empty. */
function split(whole: string, rooms: ReadonlyArray<number>): Array<string> {
  let rest = whole;
  return rooms.map((room, at) => {
    const later = rooms.length - at - 1;
    const reserve = Math.min(LEAST_ROOM, Math.floor(rest.length / (later + 1))) * later;
    let cut = Math.min(room, rest.length - reserve);
    if (cut < rest.length) {
      // Cut at the end of a line or a sentence when what follows still fits the other rooms.
      const slack = rooms.slice(at + 1).reduce((sum, each) => sum + each, 0) - (rest.length - cut);
      const end = Math.max(
        rest.lastIndexOf('\n', cut - 1),
        rest.lastIndexOf('。', cut - 1),
        rest.lastIndexOf('. ', cut - 1),
      );
      if (end > 0 && end >= cut - Math.min(320, slack)) {
        cut = end + 1;
      }
      if (/[\uDC00-\uDFFF]/.test(rest[cut])) {
        cut--;
      }
    }
    const part = rest.slice(0, cut);
    rest = rest.slice(cut);
    return part;
  });
}

export const roomOf = (reply: Row): number => REPLY_LIMIT - reply.content.length;

/**
 * Where the whole wiki goes: after the last reply, or with `spread` over as few of the replies as
 * hold it, in the order of the chat. Null when there is no room for all of it.
 */
export function placeWhole(
  wiki: string,
  rule: string,
  replies: ReadonlyArray<Row>,
  spread: boolean,
): ReadonlyArray<Addition> | null {
  const item = ({ id }: Row, extra: string) => ({ messageId: id, text: extra.trim() });
  const [last] = replies;
  const one = wrap(wiki, rule);
  if (one.length <= roomOf(last)) {
    return [item(last, one)];
  }
  if (!spread) {
    return null;
  }
  const label = (at: number, count: number) => `〔위키 자료 ${at}/${count}〕\n`;
  const framing = wrap(label(1, MOST_REPLIES), rule).length;
  const used: Array<Row> = [];
  let left = wiki.length;
  for (const reply of replies) {
    const room = roomOf(reply) - framing;
    if (left <= 0 || room < LEAST_ROOM || hasNote(reply.content)) {
      break;
    }
    used.unshift(reply);
    left -= room;
  }
  if (left > 0) {
    return null;
  }
  const parts = split(
    wiki,
    used.map((reply) => roomOf(reply) - framing),
  );
  // A letter of two units that would have been cut in half can leave one unit over.
  return parts.join('') === wiki
    ? used.map((reply, at) => item(reply, wrap(label(at + 1, parts.length) + parts[at], rule)))
    : null;
}
