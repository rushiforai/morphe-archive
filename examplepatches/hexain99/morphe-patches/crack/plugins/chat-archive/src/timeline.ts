// Reading the part of a chat that goes into an archive, turn by turn.
//
// Turns are counted as Crack's replies are labeled by the plugin reply-details: turn N is the
// story's Nth reply, with its regenerations and the messages sent before it since the reply before.
// The opening message is turn 0, as in the userscript.
//
// In Crack, both chat products answer a page of messages for { cursor, limit, sortOrder }, as
// { messages, nextCursor }, from the newest for "desc" and from the oldest for "asc" (modules 4986
// and 5500). A story chat's reply names its turn with parentTurnId, a character chat's with
// parentMessageId; regenerations share it and the opening message has none.
import { BASES, isEventMessage, markdownOf } from '../../lib/crack-chat.ts';
import type { MessagePage, StoryMessage } from '../../lib/crack-chat.ts';
import type { ScreenChat } from '../../lib/chat-screen.ts';
import { cursorTrail, formatCount, isRecord, text } from '../../lib/util.ts';
import { publicImage } from './images.ts';
import { userError } from './job.ts';
import type { Job } from './job.ts';

/** Which turns to save. Turns of `range` count from the chat's start, and those of `lastRange` from its newest reply. */
export type Range =
  | { scope: 'all' }
  | { scope: 'recent'; count: number }
  | { scope: 'range' | 'lastRange'; start: number; end: number };

interface Message {
  id: string;
  role: 'user' | 'assistant';
  raw: string;
  /** What a reply answers. */
  parent: string;
  /** A story event's own message, which is not a reply. */
  event: boolean;
}

export interface Turn {
  turn: number;
  messages: Array<Message>;
  /** Whether the story replied in it. Only a chat's last turn may have no reply. */
  answered: boolean;
}

const PAGE_SIZE = 100;
/** Crack's own page size, for a server that refuses a larger one. */
const SMALL_PAGE_SIZE = 20;
const PAGE_PAUSE_MS = 135;

/** A stored message with the pictures it holds beside its text, whose form Crack's bundle does not show. */
type StoredMessage = StoryMessage & { imageUrl?: unknown; images?: unknown };

/** The addresses of the pictures a message holds beside its text. */
function attachedImages(message: StoredMessage): Array<string> {
  const images: Array<unknown> = Array.isArray(message.images) ? message.images : [];
  return [message.imageUrl, ...images]
    .map((image) => (isRecord(image) ? text(image.url) || text(image.imageUrl) : text(image)))
    .filter(publicImage);
}

function readMessage(message: StoredMessage): Message | null {
  const { _id: id, role } = message;
  if (role === 'system') {
    return null;
  }
  const body = markdownOf(message);
  const images = attachedImages(message).filter((url) => !body.includes(url));
  return {
    id,
    role: role === 'user' ? 'user' : 'assistant',
    raw: [body, ...images.map((url) => `![](<${url}>)`)].filter(Boolean).join('\n'),
    parent: message.parentTurnId || message.parentMessageId || '',
    event: isEventMessage(message),
  };
}

/** The messages as an archive has them, from what the server listed oldest first. */
function readMessages(records: ReadonlyArray<StoredMessage>): Array<Message> {
  const seen = new Set<string>();
  const ids = new Set(records.map((record) => record._id));
  return records
    .flatMap((record) => {
      // A story event's direction message, which the list leaves out, follows the message that holds it.
      const direction = record.directionMessage;
      return direction && !ids.has(direction._id) ? [record, direction] : [record];
    })
    .flatMap((record) => {
      const message = readMessage(record);
      // A reply still being written has no text yet.
      if (!message || seen.has(message.id) || (message.role === 'assistant' && !message.raw)) {
        return [];
      }
      seen.add(message.id);
      return [message];
    });
}

/**
 * The turns of messages given oldest first. With `fromStart` they begin at the chat's start, so the
 * messages before anything the player or a reply said are the opening, turn 0.
 */
function turnsOf(messages: ReadonlyArray<Message>, fromStart: boolean): Array<Turn> {
  const opening: Turn = { turn: 0, messages: [], answered: false };
  const turns: Array<Turn> = [];
  const byParent = new Map<string, Turn>();
  let waiting: Array<Message> = [];
  for (const message of messages) {
    const reply = message.role === 'assistant' && !message.event;
    if (fromStart && reply && !message.parent && !turns.length && !waiting.length) {
      opening.messages.push(message);
      continue;
    }
    waiting.push(message);
    if (!reply) {
      continue;
    }
    const parent = message.parent || message.id;
    let turn = byParent.get(parent);
    if (!turn) {
      turn = { turn: turns.length + 1, messages: [], answered: true };
      byParent.set(parent, turn);
      turns.push(turn);
    }
    turn.messages.push(...waiting);
    waiting = [];
  }
  if (waiting.length) {
    turns.push({ turn: turns.length + 1, messages: waiting, answered: false });
  }
  return opening.messages.length ? [opening, ...turns] : turns;
}

const answeredOf = (turns: ReadonlyArray<Turn>) => turns.filter((turn) => turn.answered);

/** Fetches a chat's messages page by page from one of its ends, until there are no more or `enough`, if given, says so. */
async function fetchMessages(
  job: Job,
  chat: ScreenChat,
  sortOrder: 'asc' | 'desc',
  enough?: (messages: Array<Message>) => boolean,
): Promise<{ messages: Array<Message>; whole: boolean }> {
  const listed: Array<StoredMessage> = [];
  const follow = cursorTrail();
  const oldestFirst = () => readMessages(sortOrder === 'asc' ? listed : listed.slice().reverse());
  let cursor: string | null | undefined;
  let limit = PAGE_SIZE;
  while (true) {
    const params = { limit, sortOrder, ...(cursor ? { cursor } : null) };
    const page = await job
      .request<MessagePage<StoredMessage>>(`${BASES[chat.kind](chat.chatId)}/messages`, params)
      .catch((error: unknown) => {
        if (limit === SMALL_PAGE_SIZE || ![400, 413, 422].includes(job.statusOf(error))) {
          throw error;
        }
        limit = SMALL_PAGE_SIZE;
        return null;
      });
    if (page === null) {
      continue;
    }
    listed.push(...page.messages);
    job.notify('대화 읽는 중', `${formatCount(listed.length)}개 메시지 확인`);
    cursor = page.nextCursor;
    if (!cursor) {
      return { messages: oldestFirst(), whole: true };
    }
    if (enough) {
      const messages = oldestFirst();
      if (enough(messages)) {
        return { messages, whole: false };
      }
    }
    follow(cursor);
    await job.pause(PAGE_PAUSE_MS);
  }
}

/** The newest `count` turns with a reply. Fewer when the chat has fewer. */
async function newestTurns(job: Job, chat: ScreenChat, count: number): Promise<Array<Turn>> {
  const { messages, whole } = await fetchMessages(
    job,
    chat,
    'desc',
    // The oldest turn read may miss its first messages, so it takes one more than is saved.
    (read) => answeredOf(turnsOf(read, false)).length > count,
  );
  const newest = answeredOf(turnsOf(messages, whole)).slice(-count);
  // Only a chat read to its start tells a turn's own number.
  return whole ? newest : newest.map((turn, index) => ({ ...turn, turn: index + 1 }));
}

/** Reads the turns of the range, oldest first. Reads no more of the chat than it takes to find them. */
export async function readTurns(job: Job, chat: ScreenChat, range: Range): Promise<Array<Turn>> {
  if (range.scope === 'all') {
    const { messages } = await fetchMessages(job, chat, 'desc');
    const turns = turnsOf(messages, true);
    if (!turns.length) {
      throw userError('저장할 대화가 없습니다.');
    }
    return turns;
  }
  if (range.scope === 'recent') {
    const turns = await newestTurns(job, chat, range.count);
    if (!turns.length) {
      throw userError('답변까지 완성된 턴이 없습니다.');
    }
    return turns;
  }
  const { start, end } = range;
  if (range.scope === 'lastRange') {
    const turns = await newestTurns(job, chat, end);
    if (turns.length < end) {
      throw userError(`답변이 있는 대화는 ${turns.length}턴입니다. 구간을 확인하세요.`);
    }
    return turns.slice(0, end - start + 1);
  }
  const { messages } = await fetchMessages(
    job,
    chat,
    'asc',
    (read) => answeredOf(turnsOf(read, true)).length > end,
  );
  const turns = turnsOf(messages, true);
  const last = turns.length ? turns[turns.length - 1].turn : 0;
  if (end > last) {
    throw userError(`대화는 ${last}턴까지 있습니다. 지정한 범위를 확인하세요.`);
  }
  const chosen = turns.filter(({ turn }) => turn >= start && turn <= end);
  if (!chosen.length) {
    throw userError('저장할 대화가 없습니다.');
  }
  return chosen;
}
