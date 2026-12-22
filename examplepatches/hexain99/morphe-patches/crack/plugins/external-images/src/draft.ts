// A template drafted by a writing model from the author's replies and the story's pages, and the
// check of it that needs no model: which of the addresses in the replies and the openings the
// draft makes, which it makes that the replies do not hold, and which codes it took from nowhere.
import { AGENT_INSTRUCTION, DRAFT_INSTRUCTION } from './prompts.ts';
import type { StoryInfo } from './story.ts';
import { expand, type Param, readSetup, type Setup, syncParams } from './template.ts';
import { isRecord } from '../../lib/util.ts';

/** The texts of the story's pages by name, without the empty ones. */
export function storyParts(story: StoryInfo): [name: string, text: string][] {
  const parts: [string, string][] = [
    ['description', story.description && `--- description ---\n${story.description}`],
    [
      'openings',
      story.openings.map((opening, at) => `--- opening ${at + 1} ---\n${opening}`).join('\n\n'),
    ],
    ['wiki', story.wiki && `--- wiki ---\n${story.wiki}`],
  ];
  return parts.filter(([, text]) => text);
}

/**
 * What the model is sent: the instruction, the author's replies, the addresses found in them, and
 * the story's description, openings, and wiki main page. A model with tools (agent.ts) gets only
 * the names of those pages, which it reads with a tool. Nothing of the chat.
 */
export function draftPrompt(
  replies: readonly string[],
  urls: readonly string[],
  story: StoryInfo | null,
  tools = false,
): string {
  const notes = replies.map((reply, at) => `--- reply ${at + 1} ---\n${reply}`).join('\n\n');
  const parts = [
    tools ? AGENT_INSTRUCTION : DRAFT_INSTRUCTION,
    `AUTHOR'S NOTES\n\n${notes}`,
    `IMAGE ADDRESSES\n\n${urls.join('\n') || '(none found)'}`,
  ];
  if (story) {
    const pages = storyParts(story);
    const shown = tools
      ? pages.length &&
        `Not included here. The story tool reads: ${pages.map(([name]) => name).join(', ')}.`
      : pages.map(([, text]) => text).join('\n\n');
    parts.push(`STORY INFORMATION\n\n${shown || '(none)'}`);
  }
  return parts.join('\n\n');
}

/** What a draft is checked against besides the replies' addresses. */
export interface DraftSources {
  /** Every text a code may come from. */
  text: string;
  /** The addresses the openings show. */
  examples: readonly string[];
}

export const sourcesOf = (replies: readonly string[], story: StoryInfo | null): DraftSources => ({
  text: [...replies, ...(story ? [story.description, ...story.openings, story.wiki] : [])].join(
    '\n',
  ),
  examples: story?.examples ?? [],
});

/** The codes of a draft's list parameters, without the ranges a list may hold. */
function listCodes(setup: Setup): string[] {
  return setup.params
    .filter((param) => param.type === 'list')
    .flatMap((param) => param.values.split(','))
    .map((entry) => entry.split('=')[0].trim())
    .filter((code) => code && !code.includes('..'));
}

/** A parameter's values as the editor writes them: the text, or a list the model gave in its place. */
function valuesText(values: unknown): string | null {
  if (typeof values === 'string' || typeof values === 'number') return String(values);
  if (Array.isArray(values) && values.every((value) => ['string', 'number'].includes(typeof value)))
    return values.join(',');
  return null;
}

/** The setup in a model's answer, which may put a code fence or words around the JSON, or null when it holds none. */
export function parseDraft(answer: string): Setup | null {
  const start = answer.indexOf('{');
  const end = answer.lastIndexOf('}');
  if (start < 0 || end < start) return null;
  let parsed: unknown;
  try {
    parsed = JSON.parse(answer.slice(start, end + 1));
  } catch {
    return null;
  }
  return draftOf(parsed);
}

/** The setup in a value a model gave, or null when it is none. */
export function draftOf(parsed: unknown): Setup | null {
  if (!isRecord(parsed) || !Array.isArray(parsed.params)) return null;
  const params: unknown[] = parsed.params.map((param: unknown) =>
    isRecord(param) ? { ...param, values: valuesText(param.values) } : param,
  );
  return readSetup({ template: parsed.template, params });
}

/** How a draft compares with the addresses in the replies. */
export interface DraftCheck {
  setup: Setup;
  unfilled: string[];
  /** How many images the draft makes. */
  count: number;
  /** How many of the replies' addresses it makes. */
  reproduced: number;
  /** The replies' addresses it does not make. */
  missing: string[];
  /** The addresses it makes that the replies do not hold. */
  extra: string[];
  /** The openings' addresses under the template's fixed start, which it should make. */
  examples: string[];
  /** Those it does not make. */
  examplesMissing: string[];
  /** List codes that neither the replies nor the story's pages contain, which the model made up. */
  unsourced: string[];
  /**
   * List codes with a space in them though no opening's address has one: names written out in full
   * where the author's addresses shorten them.
   */
  spaced: string[];
}

/** Whether the check found nothing to correct. */
export const isClean = (check: DraftCheck): boolean =>
  [check.unfilled, check.missing, check.examplesMissing, check.unsourced, check.spaced].every(
    (faults) => faults.length === 0,
  );

/** Checks a draft against the replies' addresses and the story's pages, or says why it cannot be used at all. */
export function checkDraft(
  setup: Setup,
  urls: readonly string[],
  sources?: DraftSources,
): { ok: true; check: DraftCheck } | { ok: false; reason: string } {
  const expansion = expand(setup);
  const unfilled = setup.params.filter((param) => !param.values.trim()).map((param) => param.name);
  const start = setup.template.split('{')[0];
  const examples = (sources?.examples ?? []).filter((url) => url.startsWith(start));
  const unsourced = sources ? listCodes(setup).filter((code) => !sources.text.includes(code)) : [];
  const spaced =
    examples.length && !examples.some((url) => /%20|\+/.test(url))
      ? listCodes(setup).filter((code) => /\s/.test(code))
      : [];
  const known = { examples, unsourced, spaced };
  if (
    !expansion.ok &&
    expansion.problems.every((problem) => problem.param && unfilled.includes(problem.param))
  )
    return {
      ok: true,
      check: {
        setup,
        unfilled,
        count: 0,
        reproduced: 0,
        missing: [...urls],
        extra: [],
        examplesMissing: examples,
        ...known,
      },
    };
  if (!expansion.ok)
    return {
      ok: false,
      reason: expansion.problems
        .map((problem) => (problem.param ? `{${problem.param}}: ` : '') + problem.message)
        .join(' '),
    };
  const made = new Set(
    expansion.gallery.groups.flatMap((group) => group.images.map((image) => image.url)),
  );
  const listed = new Set(urls);
  return {
    ok: true,
    check: {
      setup,
      unfilled,
      count: expansion.gallery.count,
      reproduced: urls.filter((url) => made.has(url)).length,
      missing: urls.filter((url) => !made.has(url)),
      extra: Array.from(made).filter((url) => !listed.has(url)),
      examplesMissing: examples.filter((url) => !made.has(url)),
      ...known,
    },
  };
}

/**
 * The replies' addresses as a plain list, for addresses that follow no pattern: what they all start
 * with as the template, and the rest of each as a code. Null unless they are HTTPS addresses on one
 * host whose remainders can be list codes.
 */
export function listSetup(urls: readonly string[]): Setup | null {
  if (!urls.length) return null;
  let prefix = urls[0].slice(0, urls[0].lastIndexOf('/') + 1);
  for (const url of urls) {
    while (prefix && !url.startsWith(prefix))
      prefix = prefix.slice(0, prefix.lastIndexOf('/', prefix.length - 2) + 1);
  }
  const codes = urls.map((url) => url.slice(prefix.length));
  if (codes.some((code) => !code || /[,={}]/.test(code) || /\d\.\.\d/.test(code))) return null;
  const template = `${prefix}{이미지}`;
  const params: Param[] = [
    { name: '이미지', type: 'list', values: codes.join(','), role: 'image' },
  ];
  const setup = { template, params: syncParams(template, params) };
  return expand(setup).ok ? setup : null;
}
