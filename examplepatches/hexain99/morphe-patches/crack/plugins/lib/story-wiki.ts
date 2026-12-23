// The pages of a story's wiki (오리지널 위키), read with Crack's own API client:
//   - GET /stories/<storyId>/wiki answers the wiki's main page, and 404 for a story without a wiki.
//   - GET /wiki/documents/<documentId> answers any page in the same form: `document`, with
//     documentId, title, isSpoilerPage, and its markdown in `content`.
// Nothing lists a wiki's pages. They link to each other in their markdown as
// [name](/__wiki/<documentId>). So a whole wiki is its main page and every page reached from it by
// links. Read whole, it comes without what the author hid as a spoiler: Crack keeps that from the
// story's AI, so nothing a plugin adds to a message may tell it.
import { statusOf } from './crack-chat.ts';
import type { CrackRequest } from './crack-chat.ts';
import { isRecord } from './util.ts';

export interface WikiPage {
  id: string;
  title: string;
  /** Markdown, with what the author hid from readers still between <SPOILER> and </SPOILER>. */
  content: string;
  /** Whether the author hid the whole page as a spoiler. */
  spoiler: boolean;
}

const text = (value: unknown) => (typeof value === 'string' ? value : '');

/** A response's body, which Crack wraps as {result, data} unless its client already unwrapped it. */
export function dataOf(body: unknown): Record<string, unknown> | null {
  let value = body;
  while (isRecord(value) && isRecord(value.data)) {
    value = value.data;
  }
  return isRecord(value) ? value : null;
}

/** The page a wiki request answered with, or null when it holds none. */
export function wikiPageOf(body: unknown): WikiPage | null {
  const page = dataOf(body)?.document;
  return isRecord(page)
    ? {
        id: text(page.documentId),
        title: text(page.title),
        content: text(page.content),
        spoiler: page.isSpoilerPage === true,
      }
    : null;
}

/** The IDs of the wiki pages a text links to. */
export const wikiLinks = (markdown: string): Array<string> =>
  Array.from(markdown.matchAll(/\/__wiki\/([0-9a-f]+)/g), (link) => link[1]);

/** One page of a story's wiki. Rejects when it cannot be read. */
export async function readWikiPage(
  get: (path: string) => Promise<unknown>,
  id: string,
): Promise<WikiPage> {
  const page = wikiPageOf(await get(`/wiki/documents/${id}`));
  if (!page) {
    throw new Error('크랙이 위키 문서를 알 수 없는 형식으로 보냈습니다.');
  }
  return page;
}

export interface StoryWiki {
  /** The story whose wiki it is. */
  story: { id: string; name: string };
  /** The main page, then the others in the order they were first linked to, without spoilers. */
  pages: Array<Pick<WikiPage, 'id' | 'title' | 'content'>>;
  /** How many linked pages could not be read. */
  unread: number;
}

export interface WikiReader {
  /** Whether the chat's story has a wiki with something to read on its main page. Rejects when that cannot be found out. */
  has(chatId: string): Promise<boolean>;
  /**
   * The wiki of the chat's story, or null when it has none. Calls `progress` with how many pages it
   * has read, and reads no further once `stopped` answers true. Rejects when the chat or the main
   * page cannot be read.
   */
  read(
    chatId: string,
    progress: (pages: number) => void,
    stopped: () => boolean,
  ): Promise<StoryWiki | null>;
}

/** How many pages are read at once. */
const READS = 4;

/** The markdown without what is between <SPOILER> and </SPOILER>. A spoiler never closed reaches the end. */
export function withoutSpoilers(markdown: string): string {
  let depth = 0;
  return markdown
    .split(/(<\/?SPOILER>)/i)
    .filter((part) => {
      if (/^<SPOILER>$/i.test(part)) {
        depth++;
      } else if (/^<\/SPOILER>$/i.test(part)) {
        depth = Math.max(0, depth - 1);
      } else {
        return depth === 0;
      }
      return false;
    })
    .join('');
}

export function createWikiReader(request: CrackRequest): WikiReader {
  const get = (path: string) => request('Crack', 'get', path);

  /** The chat's story and its wiki's main page, or null when it has no wiki or the page shows nothing. */
  async function start(
    chatId: string,
  ): Promise<{ story: StoryWiki['story']; main: WikiPage } | null> {
    const story = dataOf(await request('CrackGen', 'get', `/v3/chats/${chatId}`))?.story;
    if (!isRecord(story) || typeof story._id !== 'string') {
      throw new Error('이 채팅의 스토리를 찾지 못했습니다.');
    }
    const main = wikiPageOf(
      await get(`/stories/${story._id}/wiki`).catch((error: unknown) => {
        if (statusOf(error) === 404) {
          return null;
        }
        throw error;
      }),
    );
    if (!main || main.spoiler || !withoutSpoilers(main.content).trim()) {
      return null;
    }
    const name = typeof story.name === 'string' ? story.name.trim() : '';
    return { story: { id: story._id, name: name || main.title.trim() || '스토리 위키' }, main };
  }

  return {
    has: async (chatId) => (await start(chatId)) !== null,

    async read(chatId, progress, stopped) {
      const started = await start(chatId);
      if (!started) {
        return null;
      }
      const { story, main } = started;
      const wiki: StoryWiki = { story, pages: [], unread: 0 };
      const seen = new Set([main.id]);
      const waiting: Array<string> = [];
      const take = ({ id, title, content, spoiler }: WikiPage) => {
        if (spoiler) {
          return;
        }
        const shown = withoutSpoilers(content);
        wiki.pages.push({ id, title, content: shown });
        for (const link of wikiLinks(shown)) {
          if (!seen.has(link)) {
            waiting.push(link);
          }
          seen.add(link);
        }
      };
      take(main);
      while (waiting.length && !stopped()) {
        progress(wiki.pages.length);
        const read = await Promise.all(
          waiting.splice(0, READS).map((id) => readWikiPage(get, id).catch(() => null)),
        );
        for (const page of read) {
          if (page) {
            take(page);
          } else {
            wiki.unread++;
          }
        }
      }
      return wiki;
    },
  };
}

const ENTITIES: Record<string, string> = { nbsp: ' ', amp: '&', lt: '<', gt: '>', quot: '"' };

/** The markdown with HTML tables, breaks, and embeds as plain lines, and character codes as characters. */
export const withoutHtml = (markdown: string): string =>
  markdown
    .replace(/<\/tr>|<\/p>|<br\s*\/?>/gi, '\n')
    .replace(/<\/?(?:iframe|img|table|thead|tbody|tr|th|td|p|div|span)\b[^>]*>/gi, ' ')
    .replace(/&#x([0-9a-f]{1,5});/gi, (_, code: string) =>
      String.fromCodePoint(Number.parseInt(code, 16)),
    )
    .replace(/&(nbsp|amp|lt|gt|quot);/g, (_, name: string) => ENTITIES[name]);

/** One line as text: links as their names, without images and emphasis. '' for a line that is only a link to another page, a table's rule, or a code fence. */
export function plainLine(line: string): string {
  const text = line.replace(/!\[[^\]]*\]\([^)]*\)/g, '').trim();
  if (/^\[[^[\]]*\]\([^)]*\)$/.test(text) || /^[|:\-\s]*$/.test(text) || text.startsWith('```')) {
    return '';
  }
  return text
    .replace(/\[([^[\]]*)\]\([^)]*\)/g, '$1')
    .replace(/(\*\*|~~)(.+?)\1/g, '$2')
    .replace(/\\([^\p{L}\p{N}\s])/gu, '$1')
    .replace(/\s+/g, ' ')
    .trim();
}
