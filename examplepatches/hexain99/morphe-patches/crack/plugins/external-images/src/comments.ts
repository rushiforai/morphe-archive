// The replies a story's author left under their pinned comment, or under their most liked comment
// when they pinned none, where authors list their image addresses. Read with Crack's own API
// client, as its comment screens do in Crack 2.2.12:
//   - GET /stories/<storyId>/comments/pinned answers the pinned comment (module 3698).
//   - GET /stories/<storyId>/comments with { sort: 'likeCount.desc', limit } answers
//     { comments, nextCursor }, the first page of the story's comments, most liked first, as its
//     "좋아요 많은 순" order asks (modules 3701 and 7722).
//   - The same with { parentId, sort: 'createdAt.asc', cursor, limit } answers a page of the
//     comment's replies, oldest first (modules 3701 and 7735).
//   - A comment has _id, content, writer.nickname, isBlind, and isMaker, which is true for the
//     story's author (modules 3705 and 4800).
import { cursorTrail, isRecord } from '../../lib/util.ts';

/** Crack's API client: a GET that resolves to the response's body. */
export type CrackGet = (path: string, params?: Record<string, unknown>) => Promise<unknown>;

export interface AuthorReplies {
  /** The author's comment the replies are under, and whether it is the story's pinned one. */
  comment: { nickname: string; content: string; pinned: boolean };
  /** The texts of the author's replies, oldest first. */
  replies: string[];
  /** The image addresses in those replies, each once, in order. */
  urls: string[];
  /** Whether the comment has more replies than were read. */
  truncated: boolean;
}

/** The most replies read, of anyone's. */
export const REPLY_LIMIT = 200;
const PAGE_SIZE = 20;

interface Comment extends Record<string, unknown> {
  _id: string;
  content: string;
}

const isComment = (value: unknown): value is Comment =>
  isRecord(value) && typeof value._id === 'string' && typeof value.content === 'string';

/** Whether the story's author wrote the comment and it can be read. */
const isAuthors = (comment: Comment) =>
  comment.isMaker === true && comment.isBlind !== true && comment.content.trim() !== '';

/** The comments in a response, which Crack wraps as {result, data}: one, a list, or a page's. */
function commentsIn(body: unknown): { comments: Comment[]; nextCursor: unknown } | null {
  let value = body;
  for (let depth = 0; depth < 3; depth++) {
    if (Array.isArray(value)) return { comments: value.filter(isComment), nextCursor: null };
    if (!isRecord(value)) return null;
    if (isComment(value)) return { comments: [value], nextCursor: null };
    if (Array.isArray(value.comments))
      return { comments: value.comments.filter(isComment), nextCursor: value.nextCursor };
    value = value.data;
  }
  return null;
}

const URL_IN_TEXT = /https?:\/\/[^\s<>"'`()[\]|\\^]+/g;

/** The addresses in a text, each once, without the punctuation a sentence puts after one. */
export function urlsIn(text: string): string[] {
  const urls: string[] = [];
  for (const found of text.match(URL_IN_TEXT) ?? []) {
    const url = found.replace(/[.,;:!?~*_]+$/, '');
    if (!/[{}]/.test(url) && !urls.includes(url)) urls.push(url);
  }
  return urls;
}

/**
 * The author's comment the story pinned, or else their most liked one on the first page of the
 * story's comments, or null.
 */
async function authorsComment(
  get: CrackGet,
  base: string,
): Promise<{ comment: Comment; pinned: boolean } | null> {
  const pinned = commentsIn(await get(`${base}/pinned`))?.comments.find(isAuthors);
  if (pinned) return { comment: pinned, pinned: true };
  const liked = commentsIn(
    await get(base, { sort: 'likeCount.desc', limit: PAGE_SIZE }),
  )?.comments.find(isAuthors);
  return liked ? { comment: liked, pinned: false } : null;
}

/**
 * The author's replies under the story's pinned comment of theirs, or else under their most liked
 * comment on the first page, or null when neither is found. Rejects when Crack's API fails.
 */
export async function readAuthorReplies(
  get: CrackGet,
  storyId: string,
): Promise<AuthorReplies | null> {
  const base = `/stories/${storyId}/comments`;
  const found = await authorsComment(get, base);
  if (!found) return null;

  const replies: string[] = [];
  const follow = cursorTrail();
  let read = 0;
  let cursor: unknown;
  let truncated = false;
  for (;;) {
    const page = commentsIn(
      await get(base, {
        parentId: found.comment._id,
        sort: 'createdAt.asc',
        limit: PAGE_SIZE,
        ...(cursor ? { cursor } : {}),
      }),
    );
    if (!page) throw new Error('크랙이 답글 목록을 알 수 없는 형식으로 보냈습니다.');
    for (const comment of page.comments) if (isAuthors(comment)) replies.push(comment.content);
    read += page.comments.length;
    if (!page.nextCursor || !page.comments.length) break;
    if (read >= REPLY_LIMIT) {
      truncated = true;
      break;
    }
    follow(page.nextCursor);
    cursor = page.nextCursor;
  }

  const writer = found.comment.writer;
  return {
    comment: {
      nickname: isRecord(writer) && typeof writer.nickname === 'string' ? writer.nickname : '',
      content: found.comment.content,
      pinned: found.pinned,
    },
    replies,
    urls: urlsIn(replies.join('\n')),
    truncated,
  };
}
