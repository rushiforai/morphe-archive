// The story's own pages, which name its characters when the author's replies only point to a
// roster. Read with Crack's own API client:
//   - GET /stories/<storyId> answers the story (getStory, module 3683 in Crack 2.2.12): its
//     description, and startingSets, each with a name and initialMessages, the opening a chat
//     starts with. Openings show images by address, which is how the story writes them.
//   - GET /stories/<storyId>/wiki answers the story's wiki main page, with its markdown in
//     document.content, where authors list their characters. Crack's web wiki reads it; the app in
//     Crack 2.2.12 does not, so a failure leaves the wiki out.
//   - GET /wiki/documents/<documentId> answers any page of a wiki in the same form. Pages link to
//     each other in their markdown as [name](/__wiki/<documentId>).
import { isRecord } from '../../lib/util.ts';
import { type CrackGet, urlsIn } from './comments.ts';

export interface StoryInfo {
  description: string;
  /** Each starting set's name and opening messages. */
  openings: string[];
  /** The wiki main page, or '' when the story has none or it could not be read. */
  wiki: string;
  /** The image addresses the openings show, each once, in order. */
  examples: string[];
}

/** The most characters of each text sent, so one long wiki cannot crowd out the replies. */
export const TEXT_LIMIT = 20_000;

const clip = (text: string) => (text.length > TEXT_LIMIT ? text.slice(0, TEXT_LIMIT) : text);
const text = (value: unknown) => (typeof value === 'string' ? value : '');

/** A response's body, which Crack wraps as {result, data} unless its client already unwrapped it. */
function dataOf(body: unknown): Record<string, unknown> | null {
  let value = body;
  while (isRecord(value) && isRecord(value.data)) value = value.data;
  return isRecord(value) ? value : null;
}

/** The IDs of the wiki pages a text links to. */
export const wikiLinks = (markdown: string): string[] =>
  Array.from(markdown.matchAll(/\/__wiki\/([0-9a-f]+)/g), (link) => link[1]);

/** One page of a story's wiki. Rejects when it cannot be read. */
export async function readWikiPage(
  get: CrackGet,
  id: string,
): Promise<{ title: string; content: string }> {
  const page = dataOf(await get(`/wiki/documents/${id}`))?.document;
  if (!isRecord(page)) throw new Error('크랙이 위키 문서를 알 수 없는 형식으로 보냈습니다.');
  return { title: text(page.title), content: clip(text(page.content)) };
}

/** The story's description, openings, and wiki main page. Rejects when the story cannot be read. */
export async function readStoryInfo(get: CrackGet, storyId: string): Promise<StoryInfo> {
  const [story, wiki] = await Promise.all([
    get(`/stories/${storyId}`),
    get(`/stories/${storyId}/wiki`).catch(() => null),
  ]);
  const data = dataOf(story);
  if (!data) throw new Error('크랙이 스토리 정보를 알 수 없는 형식으로 보냈습니다.');
  const sets = Array.isArray(data.startingSets) ? data.startingSets.filter(isRecord) : [];
  const openings = sets.map((set) =>
    [text(set.name), ...(Array.isArray(set.initialMessages) ? set.initialMessages.map(text) : [])]
      .filter(Boolean)
      .join('\n\n'),
  );
  const page = dataOf(wiki)?.document;
  return {
    description: clip(text(data.description) || text(data.detailDescription)),
    openings: openings.filter(Boolean).map(clip),
    wiki: clip(isRecord(page) ? text(page.content) : ''),
    examples: urlsIn(openings.join('\n')),
  };
}
