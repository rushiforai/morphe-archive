// Which turns of a story chat a summary is written from. The newest five wait for the next summary,
// as Crack's own does, so that a turn the player may still reroll is in none. The rest are the turns
// since the last summary: since the reply the plugin or the player set as the last one summarized, or
// else since the reply that came with Crack's update before this one. When neither is known, the
// newest twenty are read.
import { isEventMessage } from '../../lib/crack-chat.ts';
import type { CrackRequest, MessagePage, StoryMessage } from '../../lib/crack-chat.ts';
import { cursorTrail } from '../../lib/util.ts';
import { hasNote } from '../../lib/reply-notes.ts';
import { withoutNotes } from './notes.ts';

const HELD = 5;
const UNKNOWN = 20;
/** How far back Crack's update before this one is looked for. */
const SEARCHED = 80;
const PAGE_SIZE = 20;
const MOST_PAGES = 200;

/** Where a chat's summaries have come to: the turn last summarized, or the chat's start. */
export type Checkpoint = Readonly<{ after: string } | { start: true }>;

export interface LogLine {
  /** Counted within the summarized turns, from 1. The story's opening is 0. */
  turn: number;
  role: 'user' | 'assistant';
  text: string;
}

export interface Range {
  logs: Array<LogLine>;
  /** Where the summaries have come to once these turns are summarized. */
  next: Checkpoint;
  /** How many turns are summarized. */
  count: number;
  /** What the range is, for the player to read. */
  note: string;
}

interface Message {
  id: string;
  content: string;
}

interface Turn {
  /** What a reply shares with its regenerations. */
  key: string;
  reply: Message;
  user?: Message;
}

/** What identifies the turn of a stored reply, or null when the message is no reply. */
export const turnKeyOf = (reply: Pick<StoryMessage, '_id' | 'parentTurnId'>): string =>
  reply.parentTurnId || reply._id;

/** Turns of a chat's messages, newest first, and the story's opening once `complete` says the messages reach it. */
function groupTurns(
  messages: ReadonlyArray<StoryMessage>,
  complete: boolean,
): { turns: Array<Turn>; opening?: Turn } {
  const turns: Array<Turn> = [];
  let pending: { turn: Turn; numbered: boolean; selected: boolean } | undefined;
  for (const message of messages) {
    if (message.isDeleted || isEventMessage(message)) {
      continue;
    }
    const line = { id: message._id, content: message.content ?? '' };
    if (message.role === 'user') {
      if (pending) {
        turns.push({ ...pending.turn, user: line });
        pending = undefined;
      }
      continue;
    }
    if (message.role !== 'assistant') {
      continue;
    }
    const selected = !!message.isSelected;
    if (pending && pending.numbered && pending.turn.key === message.parentTurnId) {
      // A regenerated reply. The newest counts, unless the player went back to an older one.
      if (selected && !pending.selected) {
        pending = { ...pending, turn: { ...pending.turn, reply: line }, selected };
      }
      continue;
    }
    if (pending) {
      turns.push(pending.turn);
    }
    pending = {
      turn: { key: turnKeyOf(message), reply: line },
      numbered: !!message.parentTurnId,
      selected,
    };
  }
  if (!pending || !complete) {
    return { turns };
  }
  return pending.numbered ? { turns: [...turns, pending.turn] } : { turns, opening: pending.turn };
}

interface History {
  turns: Array<Turn>;
  opening?: Turn;
  complete: boolean;
}

/** Reads back from the chat's newest message until `enough` or its start. */
async function readBack(
  request: CrackRequest,
  chatId: string,
  enough: (turns: ReadonlyArray<Turn>) => boolean,
): Promise<History> {
  const follow = cursorTrail();
  const messages: Array<StoryMessage> = [];
  let cursor: string | undefined;
  for (let pages = 0; pages < MOST_PAGES; pages++) {
    const page = await request<MessagePage>('CrackGen', 'get', `/v3/chats/${chatId}/messages`, {
      limit: PAGE_SIZE,
      sortOrder: 'desc',
      ...(cursor ? { cursor } : null),
    });
    messages.push(...page.messages);
    if (messages.find((message) => !isEventMessage(message))?.role === 'user') {
      throw new Error('최신 답변이 완성되어야 요약할 수 있습니다.');
    }
    const next = page.nextCursor;
    const found = groupTurns(messages, !next);
    if (!next || enough(found.turns)) {
      return { ...found, complete: !next };
    }
    cursor = next;
    follow(cursor);
  }
  throw new Error(
    '요약 구간을 확인하려면 너무 많은 대화가 필요합니다. 요약할 턴 수를 직접 지정해 주세요.',
  );
}

/**
 * Where the summaries have to have come to for the next to be of `count` turns: the newest five wait.
 * None starts over from now.
 */
export async function checkpointFor(
  request: CrackRequest,
  chatId: string,
  count: number,
): Promise<Checkpoint> {
  const active = count ? count + HELD : 0;
  const { turns } = await readBack(request, chatId, (found) => found.length > active);
  if (turns.length < active) {
    throw new Error(
      `최근 ${HELD}턴을 제외하면 최대 ${Math.max(0, turns.length - HELD)}턴까지 선택할 수 있습니다.`,
    );
  }
  return turns.length > active ? { after: turns[active].key } : { start: true };
}

/** The turns the next summary is written from. */
export async function rangeOf(
  request: CrackRequest,
  chatId: string,
  options: {
    checkpoint: Checkpoint | null;
    /** The turns whose replies came with an update of Crack's. */
    updates: ReadonlyArray<string>;
    prefix: string;
    /** What the player typed for a stored message, when plugins added to it. */
    typed: (messageId: string, content: string) => string | undefined;
  },
): Promise<Range> {
  const { checkpoint, updates, prefix, typed } = options;
  const after = checkpoint && 'after' in checkpoint ? checkpoint.after : null;
  const placeOf = (turns: ReadonlyArray<Turn>, key: string) =>
    turns.findIndex((turn) => turn.key === key);
  // The newest reply may itself have come with an update, which is the one to summarize for.
  const updateIn = (turns: ReadonlyArray<Turn>) =>
    turns.findIndex((turn, at) => at > 0 && updates.includes(turn.key));

  const history = await readBack(request, chatId, (turns) => {
    if (checkpoint) {
      return after !== null && placeOf(turns, after) >= 0;
    }
    const update = updateIn(turns);
    return turns.length >= (update > 0 ? update + HELD : updates.length ? SEARCHED : UNKNOWN);
  });
  const { turns, opening, complete } = history;

  let active: number;
  let source: string;
  if (after !== null) {
    active = placeOf(turns, after);
    source = '직전 요약 이후';
    if (active < 0) {
      throw new Error(
        '이전에 요약한 마지막 답변을 찾을 수 없습니다. 요약할 턴 수를 직접 지정해 주세요.',
      );
    }
  } else if (checkpoint) {
    active = turns.length;
    source = '처음부터';
  } else if (updateIn(turns) > 0) {
    active = Math.min(turns.length, updateIn(turns) + HELD);
    source = '직전 업데이트 이후';
  } else {
    active = Math.min(turns.length, UNKNOWN);
    source =
      complete && active === turns.length
        ? '처음부터'
        : `직전 갱신 경계 불명 · 최근 ${UNKNOWN}턴 추정`;
  }

  const summarized = turns.slice(HELD, Math.max(HELD, active)).reverse();
  const fromStart = after === null && complete && active === turns.length;
  const told = (message: Message, own: boolean) => {
    const content = (own ? typed(message.id, message.content) : undefined) ?? message.content;
    const line = withoutNotes(content, prefix, true)
      .replace(/data:[^\s,;]+(?:;base64)?,\S+/gi, '')
      .replace(/\r\n?/g, '\n')
      .trim();
    return hasNote(line) ? '' : line;
  };
  const linesOf = ({ user, reply }: Turn, turn: number): Array<LogLine> =>
    [
      ...(user ? [{ turn, role: 'user' as const, text: told(user, true) }] : []),
      { turn, role: 'assistant' as const, text: told(reply, false) },
    ].filter((line) => line.text);
  const logs = [
    ...(fromStart && opening ? linesOf(opening, 0) : []),
    ...summarized.flatMap((turn, at) => linesOf(turn, at + 1)),
  ];
  const last = active > HELD ? turns[HELD] : undefined;
  return {
    logs,
    next: last ? { after: last.key } : (checkpoint ?? { start: true }),
    count: summarized.length,
    note: `${source} · ${summarized.length}턴 · 최근 ${Math.min(HELD, active)}턴 보류`,
  };
}
