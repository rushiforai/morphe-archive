// The story's own pages, which name its characters when the author's replies only point to a
// roster. Read with Crack's own API client:
//   - GET /stories/<storyId> answers the story (getStory, module 3724): its
//     description, and startingSets, each with a name and initialMessages, the opening a chat
//     starts with. Openings show images by address, which is how the story writes them.
//   - The story's wiki main page (lib/story-wiki.ts), where authors list their characters. A
//     failure leaves the wiki out.
import { readWikiPage as readPage, wikiPageOf } from '../../lib/story-wiki.ts';
import type { WikiAnswer } from '../../lib/story-wiki.ts';
import { urlsIn } from './comments.ts';
import type { CrackGet } from './comments.ts';

export interface StoryInfo {
  description: string;
  /** Each starting set's name and opening messages. */
  openings: Array<string>;
  /** The wiki main page, or '' when the story has none or it could not be read. */
  wiki: string;
  /** The image addresses the openings show, each once, in order. */
  examples: Array<string>;
}

/** A story as Crack's API gives it, as far as the draft uses it. */
interface Story {
  description?: string;
  detailDescription?: string;
  startingSets?: Array<{ name?: string; initialMessages?: Array<string> }>;
}

/** The most characters of each text sent, so one long wiki cannot crowd out the replies. */
const TEXT_LIMIT = 20_000;

const clip = (text: string) => (text.length > TEXT_LIMIT ? text.slice(0, TEXT_LIMIT) : text);

/** One page of a story's wiki. Rejects when it cannot be read. */
export async function readWikiPage(
  get: CrackGet,
  id: string,
): Promise<{ title: string; content: string }> {
  const { title, content } = await readPage(get, id);
  return { title, content: clip(content) };
}

/** The story's description, openings, and wiki main page. Rejects when the story cannot be read. */
export async function readStoryInfo(get: CrackGet, storyId: string): Promise<StoryInfo> {
  const [story, wiki] = await Promise.all([
    get<Story>(`/stories/${storyId}`),
    get<WikiAnswer>(`/stories/${storyId}/wiki`).catch(() => null),
  ]);
  const openings = (story.startingSets ?? []).map(({ name, initialMessages = [] }) =>
    [name, ...initialMessages].filter(Boolean).join('\n\n'),
  );
  return {
    description: clip(story.description || story.detailDescription || ''),
    openings: openings.filter(Boolean).map(clip),
    wiki: clip((wiki && wikiPageOf(wiki)?.content) || ''),
    examples: urlsIn(openings.join('\n')),
  };
}
