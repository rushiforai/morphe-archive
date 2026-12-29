// A template drafted by a writing model from the author's notes, their comment and the replies they
// left under it, and the story's pages, or taken from a preview link in the notes. And the check of
// it that needs no model: which of the addresses in the notes and the openings the draft makes,
// and which codes it took from nowhere.
import type { AuthorNotes } from './comments.ts';
import { DRAFT_INSTRUCTION, USER_INSTRUCTIONS } from './prompts.ts';
import { keyOf } from './seen.ts';
import type { StoryInfo } from './story.ts';
import { expand, readSetup, syncParams, templatesOf } from './template.ts';
import type { Param, Setup } from './template.ts';
import { isRecord } from '../../lib/util.ts';

/** The texts of the story's pages by name, without the empty ones. */
export function storyParts(story: StoryInfo): Array<[name: string, text: string]> {
  const parts: Array<[string, string]> = [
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
 * What the model is sent: the instruction, what the user added to it, the author's comment and
 * replies, the addresses found in them, and the names of the story's pages, which it reads with a
 * tool (agent.ts). Nothing of the chat.
 */
export function draftPrompt(
  { comment, replies, urls }: Pick<AuthorNotes, 'comment' | 'replies' | 'urls'>,
  story: StoryInfo | null,
  instructions: string,
): string {
  const notes = [
    `--- comment ---\n${comment.content}`,
    ...replies.map((reply, at) => `--- reply ${at + 1} ---\n${reply}`),
  ].join('\n\n');
  const parts = [
    DRAFT_INSTRUCTION,
    ...(instructions.trim() ? [`${USER_INSTRUCTIONS}\n\n${instructions.trim()}`] : []),
    `AUTHOR'S NOTES\n\n${notes}`,
    `IMAGE ADDRESSES\n\n${urls.join('\n') || '(none found)'}`,
  ];
  if (story) {
    const names = storyParts(story).map(([name]) => name);
    parts.push(
      `STORY INFORMATION\n\n${names.length ? `Not included here. The story tool reads: ${names.join(', ')}.` : '(none)'}`,
    );
  }
  return parts.join('\n\n');
}

/** What a draft is checked against besides the notes' addresses. */
export interface DraftSources {
  /** Every text a code may come from. */
  text: string;
  /** The addresses the openings show. */
  examples: ReadonlyArray<string>;
}

export const sourcesOf = (
  { comment, replies, linked }: AuthorNotes,
  story: StoryInfo | null,
): DraftSources => ({
  text: [
    comment.content,
    ...replies,
    // A preview link holds its codes percent-encoded.
    ...linked.flatMap((setup) => setup.params.map((param) => param.values)),
    ...(story ? [story.description, ...story.openings, story.wiki] : []),
  ].join('\n'),
  examples: story?.examples ?? [],
});

/** The codes of a draft's list parameters, without the ranges a list may hold. */
function listCodes(setup: Setup): Array<string> {
  return setup.params
    .filter((param) => param.type === 'list')
    .flatMap((param) => param.values.split(','))
    .map((entry) => entry.split('=')[0].trim())
    .filter((code) => code && !code.includes('..'));
}

/** A text with what it holds percent-encoded, as addresses may be, decoded. */
const decoded = (text: string): string => text.replace(/(?:%[\da-f]{2})+/gi, (run) => keyOf(run));

/** The codes the text does not hold, percent-encoded or not. */
export function absentFrom(text: string, codes: ReadonlyArray<string>): Array<string> {
  const source = decoded(text);
  return codes.filter((code) => !source.includes(decoded(code)));
}

/** A parameter's values as the editor writes them: the text, or a list the model gave in its place. */
function valuesText(values: unknown): string | null {
  if (typeof values === 'string' || typeof values === 'number') {
    return String(values);
  }
  if (
    Array.isArray(values) &&
    values.every((value) => ['string', 'number'].includes(typeof value))
  ) {
    return values.join(',');
  }
  return null;
}

/** The setup in a value a model gave, or null when it is none. */
export function draftOf(parsed: unknown): Setup | null {
  if (!isRecord(parsed) || !Array.isArray(parsed.params)) {
    return null;
  }
  const params: Array<unknown> = parsed.params.map((param: unknown) =>
    isRecord(param) ? { ...param, values: valuesText(param.values) } : param,
  );
  // Some models escape the line breaks between templates twice. No address holds a backslash.
  const template =
    typeof parsed.template === 'string' ? parsed.template.replace(/\\n/g, '\n') : parsed.template;
  return readSetup({ template, params });
}

/** How a draft compares with the addresses in the notes. */
export interface DraftCheck {
  setup: Setup;
  unfilled: Array<string>;
  /** How many images the draft makes. */
  count: number;
  /** The notes' addresses it does not make. */
  missing: Array<string>;
  /** The openings' addresses under the template's fixed start, which it should make. */
  examples: Array<string>;
  /** Those it does not make. */
  examplesMissing: Array<string>;
  /**
   * List codes in neither the notes, the story's pages, the user's instructions, nor an address a
   * probe found: made up.
   */
  unsourced: Array<string>;
  /**
   * List codes with a space in them though no opening's address has one: names written out in full
   * where the author's addresses shorten them.
   */
  spaced: Array<string>;
}

/** Whether the check found nothing to correct. */
export const isClean = (check: DraftCheck): boolean =>
  [check.unfilled, check.missing, check.examplesMissing, check.unsourced, check.spaced].every(
    (faults) => faults.length === 0,
  );

/** Checks a draft against the notes' addresses and the story's pages, or says why it cannot be used at all. */
export function checkDraft(
  setup: Setup,
  urls: ReadonlyArray<string>,
  sources?: DraftSources,
): { ok: true; check: DraftCheck } | { ok: false; reason: string } {
  const expansion = expand(setup);
  const unfilled = setup.params.filter((param) => !param.values.trim()).map((param) => param.name);
  const starts = templatesOf(setup.template).map((line) => decoded(line.split('{')[0]));
  const examples = (sources?.examples ?? []).filter((url) =>
    starts.some((start) => decoded(url).startsWith(start)),
  );
  const unsourced = sources ? absentFrom(sources.text, listCodes(setup)) : [];
  const spaced =
    examples.length && !examples.some((url) => /%20|\+/.test(url))
      ? listCodes(setup).filter((code) => /\s/.test(code))
      : [];
  if (
    !expansion.ok &&
    !expansion.problems.every((problem) => problem.param && unfilled.includes(problem.param))
  ) {
    return {
      ok: false,
      reason: expansion.problems
        .map((problem) => (problem.param ? `{${problem.param}}: ` : '') + problem.message)
        .join(' '),
    };
  }
  const { count, groups } = expansion.ok ? expansion.gallery : { count: 0, groups: [] };
  const made = new Set(groups.flatMap((group) => group.images.map((image) => decoded(image.url))));
  const isMissing = (url: string) => !made.has(decoded(url));
  return {
    ok: true,
    check: {
      setup,
      unfilled,
      count,
      missing: urls.filter(isMissing),
      examples,
      examplesMissing: examples.filter(isMissing),
      unsourced,
      spaced,
    },
  };
}

/** The check of the preview link in the notes that makes the most images, or null when none makes any. */
export function linkedDraft(notes: AuthorNotes, story: StoryInfo | null): DraftCheck | null {
  let best: DraftCheck | null = null;
  for (const setup of notes.linked) {
    const checked = checkDraft(setup, notes.urls, sourcesOf(notes, story));
    if (checked.ok && checked.check.count > (best?.count ?? 0)) {
      best = checked.check;
    }
  }
  return best;
}

/**
 * The notes' addresses as a plain list, for addresses that follow no pattern: what they all start
 * with as the template, and the rest of each as a code. Null unless they are HTTPS addresses on one
 * host whose remainders can be list codes.
 */
export function listSetup(urls: ReadonlyArray<string>): Setup | null {
  if (!urls.length) {
    return null;
  }
  let prefix = urls[0].slice(0, urls[0].lastIndexOf('/') + 1);
  for (const url of urls) {
    while (prefix && !url.startsWith(prefix)) {
      prefix = prefix.slice(0, prefix.lastIndexOf('/', prefix.length - 2) + 1);
    }
  }
  const codes = urls.map((url) => url.slice(prefix.length));
  if (codes.some((code) => !code || /[,={}]/.test(code) || /\d\.\.\d/.test(code))) {
    return null;
  }
  const template = `${prefix}{이미지}`;
  const params: Array<Param> = [
    { name: '이미지', type: 'list', values: codes.join(','), role: 'image' },
  ];
  const setup = { template, params: syncParams(template, params) };
  return expand(setup).ok ? setup : null;
}
