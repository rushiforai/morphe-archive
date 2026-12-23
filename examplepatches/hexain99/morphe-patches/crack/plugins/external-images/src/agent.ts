// The tools a model drafts a template with. It hands a draft in through submit, which checks it as
// draft.ts checks every draft and tells the model what the screen would tell the user, so the model
// can fix the draft and submit again. It reads the story's description, openings, and wiki main page
// when it needs them, and the wiki pages that one links to, where authors describe each character. No tool asks an image host for anything.
import * as v from 'valibot';
import type { AgentTool } from '../../ai/src/api.ts';
import { parametersOf } from '../../lib/tool-schema.ts';
import type { AuthorNotes, CrackGet } from './comments.ts';
import { checkDraft, draftOf, isClean, sourcesOf, storyParts } from './draft.ts';
import type { DraftCheck } from './draft.ts';
import { wikiLinks } from '../../lib/story-wiki.ts';
import { readWikiPage } from './story.ts';
import type { StoryInfo } from './story.ts';

/** The most addresses a list in submit's answer holds. */
const LISTED = 20;
/** The most wiki pages one call reads. */
const PAGES = 6;

const Draft = v.object({
  template: v.string(),
  params: v.array(
    v.object({
      name: v.string(),
      type: v.picklist(['list', 'range', 'fixed']),
      values: v.string(),
      role: v.picklist(['group', 'image']),
    }),
  ),
});
const Pages = v.object({ ids: v.array(v.string()) });

const some = (urls: ReadonlyArray<string>) => ({
  count: urls.length,
  first: urls.slice(0, LISTED),
});

/**
 * The tools for one run. `submitted` gets the check of each draft that can be used, the last of
 * which is the run's, and `read` how many wiki pages each call read. A page read after a draft
 * takes the codes it contains out of that draft's `unsourced`.
 */
export function draftTools(
  notes: AuthorNotes,
  story: StoryInfo | null,
  get: CrackGet,
  submitted: (check: DraftCheck) => void,
  read: (pages: number) => void,
): Record<string, AgentTool> {
  const { text: given, examples } = sourcesOf(notes, story);
  let text = given;
  const linked = new Set(wikiLinks(text));
  let latest: DraftCheck | undefined;
  const tools: Record<string, AgentTool> = {
    submit: {
      description:
        'Hands in a whole draft and checks it. Refuses one that cannot be used, and says why. Of any other it says how many images it makes, which addresses of the notes and the openings it does not make, which it makes that the notes do not hold, which codes no source contains or are written unlike the addresses of the openings, and which placeholders lack values. A later draft that is not refused replaces this one.',
      parameters: parametersOf(Draft),
      execute(input) {
        const setup = draftOf(input);
        if (!setup) {
          throw new Error(
            'Give "template" as a string and "params" as a list of {"name", "type", "values", "role"}.',
          );
        }
        const checked = checkDraft(setup, notes.urls, { text, examples });
        if (!checked.ok) {
          throw new Error(
            `This draft cannot be used: ${checked.reason} Fix it and submit it again.`,
          );
        }
        const { check } = checked;
        latest = check;
        submitted(check);
        return {
          images: check.count,
          missingFromNotes: some(check.missing),
          notInNotes: some(check.extra),
          missingFromOpenings: some(check.examplesMissing),
          codesInNoSource: check.unsourced,
          codesWithSpaces: check.spaced,
          withoutValues: check.unfilled,
          next: isClean(check)
            ? 'Nothing is left to correct. Stop.'
            : 'Correct every fault the texts settle and submit the whole draft again. Stop when they settle no more.',
        };
      },
    },
  };
  const parts = new Map(story ? storyParts(story) : []);
  if (parts.size) {
    const Parts = v.object({ parts: v.array(v.picklist([...parts.keys()])) });
    tools.story = {
      description:
        "Reads STORY INFORMATION, by the names of its parts: the story's description, its openings, which show images by address, and its wiki's main page, which often lists the characters. Read every part you need in one call.",
      parameters: parametersOf(Parts),
      execute(input) {
        const asked = v.safeParse(Parts, input);
        if (!asked.success || !asked.output.parts.length) {
          throw new Error(`Give names among ${[...parts.keys()].join(', ')} in "parts".`);
        }
        return Object.fromEntries(asked.output.parts.map((name) => [name, parts.get(name)]));
      },
    };
  }
  if (linked.size) {
    tools.wiki = {
      description: `Reads pages of the story's wiki by the IDs in links such as [name](/__wiki/ID), at most ${PAGES} a call.`,
      parameters: parametersOf(Pages),
      async execute(input) {
        const asked = v.safeParse(Pages, input);
        const ids = asked.success ? Array.from(new Set(asked.output.ids)) : [];
        const known = ids.filter((id) => linked.has(id)).slice(0, PAGES);
        if (!known.length) {
          throw new Error(
            'Give the IDs of pages that STORY INFORMATION or a page you read links to in "ids".',
          );
        }
        const pages = await Promise.all(
          known.map((id) =>
            readWikiPage(get, id).then(
              (page) => ({ id, ...page }),
              () => null,
            ),
          ),
        );
        const found = pages.filter((page) => page !== null);
        for (const page of found) {
          text += `\n${page.title}\n${page.content}`;
          wikiLinks(page.content).forEach((id) => linked.add(id));
        }
        if (latest) {
          latest.unsourced = latest.unsourced.filter((code) => !text.includes(code));
        }
        read(found.length);
        return {
          pages: found,
          unread: ids.filter((id) => !found.some((page) => page.id === id)),
        };
      },
    };
  }
  return tools;
}
