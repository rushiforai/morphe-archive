// The tools a model drafts a template with. It hands a draft in through submit, which checks it as
// draft.ts checks every draft and tells the model what it found, so the model can fix the draft and
// submit again. It reads the story's description, openings, and wiki main page
// when it needs them, and the wiki pages that one links to, where authors describe each character.
// With probe it asks the image hosts those texts name whether images exist. It gets no image, and no
// other host is asked, so a text that tricks the model cannot send it elsewhere.
import type { AbortSignalLike } from '@azure/abort-controller';
import * as v from 'valibot';
import type { AgentTool } from '../../ai/src/api.ts';
import { timedOut, timeoutSignal } from '../../lib/timeout.ts';
import { parametersOf } from '../../lib/tool-schema.ts';
import { errorMessage } from '../../lib/util.ts';
import type { AuthorNotes, CrackGet } from './comments.ts';
import { checkDraft, draftOf, isClean, sourcesOf, storyParts } from './draft.ts';
import type { DraftCheck } from './draft.ts';
import { mergeable, templatesOf } from './template.ts';
import { wikiLinks } from '../../lib/story-wiki.ts';
import { readWikiPage } from './story.ts';
import type { StoryInfo } from './story.ts';

/** The most addresses a list in submit's answer holds. */
const LISTED = 20;
/** The most templates a draft may have, so the user can still edit them. */
const TEMPLATES = 5;
/** The most wiki pages one call reads. */
const PAGES = 6;
/** The most image addresses one call probes. */
const PROBES = 20;
/** How long an image host has to answer one request. */
const PROBE_MS = 10_000;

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
const Probes = v.object({ urls: v.array(v.string()) });

const some = (urls: ReadonlyArray<string>) => ({
  count: urls.length,
  first: urls.slice(0, LISTED),
});

/** The host of a whole HTTPS address, in lower case, or undefined for one with a placeholder left. */
const hostOf = (url: string): string | undefined =>
  /^https:\/\/([^/?#{}\s]+)(?:[/?#][^{}]*)?$/i.exec(url)?.[1].toLowerCase();

/** Whether a text names the host by itself, not as a part of another host's name. */
const namesHost = (text: string, host: string): boolean =>
  text
    .toLowerCase()
    .split(/[\s/?#{}()[\]<>"'`|,]+/)
    .includes(host);

/**
 * Whether an address has an image: true, false, or why its host does not tell. Some hosts refuse
 * HEAD, so any refusal but "not found" is asked again with a GET of one byte. Some answer a missing
 * image with a page and status 200, so a text is no image.
 */
async function probeImage(url: string, signal: AbortSignalLike): Promise<boolean | string> {
  const ask = (init: { method: string; headers?: Record<string, string> }) =>
    fetch(url, { ...init, credentials: 'omit', signal: timeoutSignal(PROBE_MS, signal) });
  const isMissing = (status: number) => status === 404 || status === 410;
  try {
    let response = await ask({ method: 'HEAD' });
    if (!response.ok && !isMissing(response.status)) {
      response = await ask({ method: 'GET', headers: { Range: 'bytes=0-0' } });
    }
    if (isMissing(response.status)) {
      return false;
    }
    if (!response.ok) {
      return `HTTP ${response.status}`;
    }
    return !/^(?:text\/|application\/json)/i.test(response.headers.get('content-type') ?? '');
  } catch (error) {
    return timedOut(error, signal) ? 'No answer in time' : errorMessage(error);
  }
}

/**
 * The tools for one run, which `signal` ends. A code may also come from the user's `instructions`,
 * and a probe may ask a host they name. `submitted` gets the check of each draft that can be
 * used, the last of which is the run's, `read` how many wiki pages each call read, and `probed` how
 * many image addresses each call asked about. A page read or an image found after a draft takes the
 * codes it contains out of that draft's `unsourced`.
 */
export function draftTools(
  notes: AuthorNotes,
  story: StoryInfo | null,
  instructions: string,
  get: CrackGet,
  signal: AbortSignalLike,
  submitted: (check: DraftCheck) => void,
  read: (pages: number) => void,
  probed: (images: number) => void,
): Record<string, AgentTool> {
  const { text: given, examples } = sourcesOf(notes, story);
  let text = `${given}\n${instructions}`;
  const linked = new Set(wikiLinks(text));
  let latest: DraftCheck | undefined;
  let hasProbed = false;
  /** Adds a text codes may come from, also those of the draft already handed in. */
  const addSource = (added: string) => {
    text += `\n${added}`;
    if (latest) {
      latest.unsourced = latest.unsourced.filter((code) => !text.includes(code));
    }
  };
  const tools: Record<string, AgentTool> = {
    submit: {
      description: `Hands in a whole draft and checks it. Refuses one that cannot be used, has more than ${TEMPLATES} templates, or has templates that one could replace, and says why. Of any other it says how many images it makes, which addresses of the notes and the openings it does not make, which codes no source contains and no probe found or are written unlike the addresses of the openings, and which placeholders lack values. A later draft that is not refused replaces this one.`,
      parameters: parametersOf(Draft),
      execute(input) {
        const setup = draftOf(input);
        if (!setup) {
          throw new Error(
            'Give "template" as a string and "params" as a list of {"name", "type", "values", "role"}.',
          );
        }
        const templates = templatesOf(setup.template).length;
        if (templates > TEMPLATES) {
          throw new Error(
            `This draft has ${templates} templates, and at most ${TEMPLATES} are allowed. Keep those that make the most addresses, leave the rest out, and submit it again.`,
          );
        }
        const pair = mergeable(setup);
        if (pair) {
          throw new Error(
            `One template can replace these two:\n${pair.join('\n')}\nMake the part that differs a placeholder, give each placeholder every value the two need, and submit it again. Addresses without an image do no harm: the gallery leaves them out.`,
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
          missingFromOpenings: some(check.examplesMissing),
          codesInNoSource: check.unsourced,
          codesWithSpaces: check.spaced,
          withoutValues: check.unfilled,
          next: isClean(check)
            ? hasProbed
              ? 'Nothing is left to correct. Stop, and call no more tools, unless a probe showed a code to be wrong.'
              : 'The texts leave nothing to correct. Probe a sample of its addresses once, and stop unless a code turns out wrong.'
            : 'Correct every fault the texts settle with values or a general template, and submit the whole draft again. Stop when only stray addresses are left.',
        };
      },
    },
    probe: {
      description: `Asks image hosts whether whole image addresses exist, at most ${PROBES} a call, without showing you the images. Answers with the addresses that "exist", those that are "missing", those "unknown" because the host did not tell, with its reason, and those "notProbed": past the limit, not whole https addresses, or on a host that neither the notes nor any page you read names.`,
      parameters: parametersOf(Probes),
      async execute(input) {
        const asked = v.safeParse(Probes, input);
        const urls = asked.success ? Array.from(new Set(asked.output.urls)) : [];
        const sources = [text, ...notes.linked.map((setup) => setup.template)].join('\n');
        const allowed = urls
          .filter((url) => {
            const host = hostOf(url);
            return host !== undefined && namesHost(sources, host);
          })
          .slice(0, PROBES);
        if (!allowed.length) {
          throw new Error(
            'Give whole https image addresses in "urls", without placeholders, on a host that the notes or a page you read names.',
          );
        }
        const answers = await Promise.all(
          allowed.map(async (url) => ({ url, found: await probeImage(url, signal) })),
        );
        hasProbed = true;
        probed(allowed.length);
        const those = (found: boolean) =>
          answers.filter((answer) => answer.found === found).map(({ url }) => url);
        const exist = those(true);
        addSource(exist.join('\n'));
        return {
          exist,
          missing: those(false),
          unknown: answers.flatMap(({ url, found }) =>
            typeof found === 'string' ? [{ url, reason: found }] : [],
          ),
          notProbed: urls.filter((url) => !allowed.includes(url)),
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
          addSource(`${page.title}\n${page.content}`);
          wikiLinks(page.content).forEach((id) => linked.add(id));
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
