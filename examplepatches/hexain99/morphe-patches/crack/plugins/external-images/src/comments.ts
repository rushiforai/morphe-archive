// A story author's pinned comment, or their most liked one when they pinned none, and the replies
// they left under it, where authors list their image addresses. Read with Crack's own API
// client, as its comment screens do:
//   - GET /stories/<storyId>/comments/pinned answers the pinned comment (module 3739).
//   - GET /stories/<storyId>/comments with { sort: 'likeCount.desc', limit } answers
//     { comments, nextCursor }, the first page of the story's comments, most liked first, as its
//     "좋아요 많은 순" order asks (modules 3742 and 7752).
//   - The same with { parentId, sort: 'createdAt.asc', cursor, limit } answers a page of the
//     comment's replies, oldest first (modules 3742 and 7768).
//   - A comment has _id, content, writer.nickname, isBlind, and isMaker, which is true for the
//     story's author (modules 3746 and 5133).
import { cursorTrail } from '../../lib/util.ts';
import { importSiranLink, isCrackAddress, isSiranLink } from './template.ts';
import type { Setup } from './template.ts';

/** Crack's API client: a GET that resolves to the response's body. */
export type CrackGet = <Answer>(path: string, params?: Record<string, unknown>) => Promise<Answer>;

export interface AuthorNotes {
  /** The author's comment, and whether it is the story's pinned one. */
  comment: { nickname: string; content: string; pinned: boolean };
  /** The texts of the author's replies to it, oldest first. */
  replies: Array<string>;
  /** The external image addresses in the comment and those replies, each once, in order. */
  urls: Array<string>;
  /** The setups that preview links in the comment and those replies stand for. */
  linked: Array<Setup>;
  /** Whether the comment has more replies than were read. */
  truncated: boolean;
}

/** The most replies read, of anyone's. */
export const REPLY_LIMIT = 200;
const PAGE_SIZE = 20;

interface Comment {
  _id: string;
  content: string;
  writer?: { nickname: string } | null;
  isBlind?: boolean;
  isMaker?: boolean;
}

interface CommentPage {
  comments: Array<Comment>;
  nextCursor?: string | null;
}

/** Whether the story's author wrote the comment and it can be read. */
const isAuthors = (comment: Comment) =>
  comment.isMaker && !comment.isBlind && comment.content.trim() !== '';

/** An address, with closed parentheses, and with apostrophes inside a word, since one may also quote it. */
const URL_IN_TEXT =
  /https?:\/\/(?:[^\s<>"'`()[\]|\\^]|'(?=[A-Za-z0-9])|\([^\s<>"'`()[\]|\\^]*\))+/g;

/** The addresses in a text, each once, without the punctuation or the note in parentheses that a text puts after one. */
export function urlsIn(text: string): Array<string> {
  const urls: Array<string> = [];
  for (const found of text.match(URL_IN_TEXT) ?? []) {
    const url = found
      .replace(/(\.[a-z]+)\([^()]*\)[.,;:!?~*_]*$/i, '$1')
      .replace(/[.,;:!?~*_]+$/, '');
    if (!/[{}]/.test(url) && !urls.includes(url)) {
      urls.push(url);
    }
  }
  return urls;
}

/** An address with the quotes and closed parentheses a query may hold unencoded. */
const LINK_IN_TEXT = /https?:\/\/(?:[^\s<>"`()[\]|\\^]|\([^\s<>"`()[\]|\\^]*\))+/g;

/**
 * The setups that preview links in a text stand for. A link's last code may end in "_" or ")", so
 * only what a sentence, a quote, or bold text puts after a link is left out.
 */
function linkedSetups(text: string): Array<Setup> {
  return (text.match(LINK_IN_TEXT) ?? [])
    .map((link) => importSiranLink(link.replace(/[.,;:!?'*]+$/, '')))
    .filter((setup) => setup !== null);
}

/**
 * The author's comment the story pinned, or else their most liked one on the first page of the
 * story's comments, or null.
 */
async function authorsComment(
  get: CrackGet,
  base: string,
): Promise<{ comment: Comment; pinned: boolean } | null> {
  const pinned = await get<Comment | null | undefined>(`${base}/pinned`);
  if (pinned && isAuthors(pinned)) {
    return { comment: pinned, pinned: true };
  }
  const { comments } = await get<CommentPage>(base, { sort: 'likeCount.desc', limit: PAGE_SIZE });
  const liked = comments.find(isAuthors);
  return liked ? { comment: liked, pinned: false } : null;
}

/**
 * The story's pinned comment of the author's, or else their most liked comment on the first page,
 * with their replies under it, or null when neither is found. Rejects when Crack's API fails.
 */
export async function readAuthorNotes(get: CrackGet, storyId: string): Promise<AuthorNotes | null> {
  const base = `/stories/${storyId}/comments`;
  const found = await authorsComment(get, base);
  if (!found) {
    return null;
  }

  const replies: Array<string> = [];
  const follow = cursorTrail();
  let read = 0;
  let cursor: string | undefined;
  let truncated = false;
  for (;;) {
    const page: CommentPage = await get(base, {
      parentId: found.comment._id,
      sort: 'createdAt.asc',
      limit: PAGE_SIZE,
      ...(cursor ? { cursor } : null),
    });
    for (const comment of page.comments) {
      if (isAuthors(comment)) {
        replies.push(comment.content);
      }
    }
    read += page.comments.length;
    if (!page.nextCursor || !page.comments.length) {
      break;
    }
    if (read >= REPLY_LIMIT) {
      truncated = true;
      break;
    }
    follow(page.nextCursor);
    cursor = page.nextCursor;
  }

  const text = [found.comment.content, ...replies].join('\n');
  return {
    comment: {
      nickname: found.comment.writer?.nickname ?? '',
      content: found.comment.content,
      pinned: found.pinned,
    },
    replies,
    urls: urlsIn(text).filter((url) => !isSiranLink(url) && !isCrackAddress(url)),
    linked: linkedSetups(text),
    truncated,
  };
}
