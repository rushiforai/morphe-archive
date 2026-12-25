// A room's setup: URL templates with named placeholders, one per line, such as
// https://images.example/{인물}/{컷}.webp, and one parameter per placeholder that says which values
// it takes and what it does in the gallery. Expanding a setup gives the gallery: one group per
// combination of the group parameters' values, and in each group one image per combination of the
// image parameters' values. Each template takes only its own placeholders' values, and templates
// with the same groups share them. Nothing here touches the network.
import { isRecord } from '../../lib/util.ts';

/** How a parameter's `values` text is read. */
export type ParamType = 'list' | 'range' | 'fixed';
/** What a list or range parameter varies: the groups, or the images within each group. */
export type ParamRole = 'group' | 'image';

export interface Param {
  name: string;
  type: ParamType;
  /**
   * A list is comma-separated codes, each optionally `code=label`, and may hold ranges; a range is
   * one `prefix01..09`; a fixed value is the text as it is, and not blank.
   */
  values: string;
  role: ParamRole;
}

export interface Setup {
  template: string;
  params: Array<Param>;
}

export interface GalleryImage {
  /** The image parameters' values, or '' for a group's only image. */
  label: string;
  url: string;
}

export interface GalleryGroup {
  /** The group parameters' values, or '' when no parameter makes groups. */
  label: string;
  images: Array<GalleryImage>;
}

export interface Gallery {
  host: string;
  /** The images of all groups together. */
  count: number;
  groups: Array<GalleryGroup>;
}

/** What keeps a setup from expanding, for the user to read, with the parameter it is about when there is one. */
export interface Problem {
  param?: string;
  message: string;
}

export type Expansion = { ok: true; gallery: Gallery } | { ok: false; problems: Array<Problem> };

/** The most images one setup may make. */
export const LIMIT = 10_000;

const PLACEHOLDER = /\{([^{}\n]+)\}/g;
const RANGE = /^(.*?)(\d+)\.\.(\d+)$/;
/** HTTPS, and a host that no placeholder is part of. */
const ADDRESS = /^https:\/\/([^/?#{}\s]+)(?:[/?#]|$)/;
/** A link to si-ran.com/preview, which is a page and no image, with its query. */
const SIRAN_LINK = /^https?:\/\/(?:www\.)?si-ran\.com\/preview\/?(?:\?([^#]*))?/;

export const isSiranLink = (text: string): boolean => SIRAN_LINK.test(text);

/** Whether an address is on wrtn.ai or a domain under it, where Crack keeps its own images. */
export function isCrackAddress(text: string): boolean {
  try {
    // React Native's own URL keeps the host's case.
    return /(?:^|\.)wrtn\.ai$/i.test(new URL(text).hostname);
  } catch {
    return false;
  }
}

/** The distinct placeholder names of a template, in the order they first appear. */
function placeholdersOf(template: string): Array<string> {
  const names: Array<string> = [];
  template.replace(PLACEHOLDER, (whole, name: string) => {
    if (!names.includes(name)) {
      names.push(name);
    }
    return whole;
  });
  return names;
}

/** One parameter per placeholder of the template, in its order: those the setup has, and new lists of images for the rest. */
export function syncParams(template: string, params: ReadonlyArray<Param>): Array<Param> {
  return placeholdersOf(template).map(
    (name) =>
      params.find((param) => param.name === name) ?? {
        name,
        type: 'list',
        values: '',
        role: 'image',
      },
  );
}

/** The setup with another template, keeping the parameters whose placeholders are still there. */
export function withTemplate(setup: Setup, template: string): Setup {
  return { template, params: syncParams(template, setup.params) };
}

/** Why a parameter cannot be called `to`, or null when it can: not empty, no braces, and no other parameter's name. */
export function renameProblem(setup: Setup, from: string, to: string): string | null {
  if (to === '') {
    return '이름을 입력하세요.';
  }
  if (/[{}]/.test(to)) {
    return '이름에 { }를 쓸 수 없습니다.';
  }
  if (to !== from && setup.params.some((param) => param.name === to)) {
    return '다른 변수가 쓰는 이름입니다.';
  }
  return null;
}

/** The setup with a parameter renamed in every place of the template, or as it is when the name cannot be used. */
export function renameParam(setup: Setup, from: string, to: string): Setup {
  if (renameProblem(setup, from, to)) {
    return setup;
  }
  return {
    template: setup.template.split(`{${from}}`).join(`{${to}}`),
    params: setup.params.map((param) => (param.name === from ? { ...param, name: to } : param)),
  };
}

/** The setup with a new placeholder at the end of its template, named 변수1, 변수2, and so on. */
export function addParam(setup: Setup): Setup {
  let number = 1;
  while (setup.params.some((param) => param.name === `변수${number}`)) {
    number++;
  }
  return withTemplate(setup, `${setup.template}{변수${number}}`);
}

interface Value {
  code: string;
  label: string;
}

/** The codes of a range such as `s01..03`, which keeps its prefix and zero padding, or why it is none. */
function rangeOf(text: string): Array<Value> | string {
  const match = RANGE.exec(text);
  if (!match) {
    return '범위는 s01..09처럼 입력하세요.';
  }
  const [, prefix, from, to] = match;
  const start = Number(from);
  const end = Number(to);
  if (!Number.isSafeInteger(start) || !Number.isSafeInteger(end)) {
    return '범위의 숫자가 너무 큽니다.';
  }
  if (start > end) {
    return '범위의 끝이 시작보다 작습니다.';
  }
  if (end - start >= LIMIT) {
    return `범위가 ${LIMIT.toLocaleString()}개를 넘습니다.`;
  }
  const values: Array<Value> = [];
  for (let number = start; number <= end; number++) {
    const code = prefix + String(number).padStart(from.length, '0');
    values.push({ code, label: code });
  }
  return values;
}

/** The values a parameter takes, each code once, or why its text cannot be read. */
function valuesOf(param: Param): Array<Value> | string {
  const text = param.values.trim();
  if (!text) {
    return '값을 입력하세요.';
  }
  if (param.type === 'fixed') {
    return [{ code: param.values, label: param.values }];
  }
  if (param.type === 'range') {
    return rangeOf(text);
  }
  const values: Array<Value> = [];
  const add = (value: Value) => {
    if (!values.some((other) => other.code === value.code)) {
      values.push(value);
    }
  };
  for (const entry of text.split(',')) {
    const item = entry.trim();
    if (!item) {
      continue;
    }
    const at = item.indexOf('=');
    // A label may end like a range, so only an entry without one is read as a range.
    const range = at < 0 && RANGE.test(item) ? rangeOf(item) : null;
    if (typeof range === 'string') {
      return `${item}: ${range}`;
    }
    if (range) {
      range.forEach(add);
      continue;
    }
    const code = at < 0 ? item : item.slice(0, at).trim();
    if (!code) {
      return `${item}: = 앞에 코드를 입력하세요.`;
    }
    add({ code, label: at < 0 ? code : item.slice(at + 1).trim() || code });
  }
  return values.length ? values : '값을 입력하세요.';
}

/** Every combination of one value per list, the last list changing fastest. One empty combination for no lists. */
function combinations(lists: ReadonlyArray<Array<Value>>): Array<Array<Value>> {
  return lists.reduce<Array<Array<Value>>>(
    (rows, list) => rows.flatMap((row) => list.map((value) => [...row, value])),
    [[]],
  );
}

/** The URL templates in a setup's template text, one per line that is not blank. */
export const templatesOf = (text: string): Array<string> =>
  text
    .split('\n')
    .map((line) => line.trim())
    .filter(Boolean);

/**
 * Two of a setup's templates that one template with more values could replace, or null when there
 * are none. They are on one host and are the same but for their placeholders' names, or but for one
 * part of the address while the placeholders in the other parts share values, as a template for each
 * character does. Templates of different things, such as backgrounds and monsters, share none.
 */
export function mergeable(setup: Setup): [string, string] | null {
  const codesOf = (name: string): Array<string> => {
    const param = setup.params.find((each) => each.name === name);
    const values = param ? valuesOf(param) : [];
    return typeof values === 'string' ? [] : values.map((value) => value.code);
  };
  const lines = templatesOf(setup.template).map((template) => ({
    template,
    host: ADDRESS.exec(template)?.[1],
    parts: template.split(/(\{[^{}]+\}|[/._?&=-])/).filter(Boolean),
  }));
  const isSlot = (part: string) => part.startsWith('{');
  const isSeparator = (part: string) => /^[/._?&=-]$/.test(part);
  const shareValues = (a: string, b: string) => {
    const codes = codesOf(b.slice(1, -1));
    return a === b || codesOf(a.slice(1, -1)).some((code) => codes.includes(code));
  };
  for (const [at, one] of lines.entries()) {
    for (const other of lines.slice(at + 1)) {
      if (one.host !== other.host || one.parts.length !== other.parts.length) {
        continue;
      }
      const pairs = one.parts.map((part, index) => [part, other.parts[index]] as const);
      const slots = pairs.filter(([a, b]) => isSlot(a) && isSlot(b));
      const differing = pairs.filter(([a, b]) => a !== b && !(isSlot(a) && isSlot(b)));
      if (
        !differing.length ||
        (differing.length === 1 &&
          !differing[0].some(isSeparator) &&
          slots.every(([a, b]) => shareValues(a, b)))
      ) {
        return [one.template, other.template];
      }
    }
  }
  return null;
}

/** Why a template cannot be an image address, or null when it can. */
function addressProblem(template: string): string | null {
  if (isSiranLink(template)) {
    return '시란 미리보기 링크를 읽지 못했습니다. 템플릿, 캐릭터, 상황이 모두 있는 링크 하나만 붙여 넣으세요.';
  }
  if (isCrackAddress(template)) {
    return 'wrtn.ai 주소는 크랙 내부 이미지라 쓸 수 없습니다.';
  }
  return ADDRESS.test(template)
    ? null
    : 'https://로 시작하고 호스트에 변수가 없는 주소만 쓸 수 있습니다.';
}

/** Every image a template makes from its parameters' values, group by group. */
function imagesOf(
  template: string,
  params: ReadonlyArray<Param>,
  listOf: (param: Param) => Array<Value>,
) {
  const fixed = params.filter((param) => param.type === 'fixed');
  const varying = params.filter((param) => param.type !== 'fixed');
  const grouping = varying.filter((param) => param.role === 'group');
  const imaging = varying.filter((param) => param.role === 'image');
  const ordered = [...grouping, ...imaging, ...fixed];
  const labelOf = (row: Array<Value>) => row.map((value) => value.label).join(' · ');

  return combinations(ordered.map(listOf)).map((row) => {
    const codes = new Map(ordered.map((param, at) => [param.name, row[at].code]));
    return {
      groupKey: JSON.stringify(grouping.map((param) => [param.name, codes.get(param.name)])),
      groupLabel: labelOf(row.slice(0, grouping.length)),
      label: labelOf(row.slice(grouping.length, varying.length)),
      url: template.replace(PLACEHOLDER, (_, name: string) => codes.get(name) ?? ''),
    };
  });
}

/** The gallery a setup makes, or everything that keeps it from making one. */
export function expand(setup: Setup): Expansion {
  const problems: Array<Problem> = [];
  const templates = templatesOf(setup.template);
  if (!templates.length) {
    problems.push({ message: '템플릿 URL을 입력하세요.' });
  }
  templates.forEach((template, at) => {
    const message = addressProblem(template);
    if (message) {
      problems.push({ message: templates.length > 1 ? `템플릿 ${at + 1}: ${message}` : message });
    }
  });

  const params = syncParams(setup.template, setup.params);
  const values = new Map<string, Array<Value>>();
  for (const param of params) {
    const read = valuesOf(param);
    if (typeof read === 'string') {
      problems.push({ param: param.name, message: read });
    } else {
      values.set(param.name, read);
    }
  }
  if (problems.length) {
    return { ok: false, problems };
  }

  const listOf = (param: Param) => values.get(param.name) ?? [];
  // In the setup's order, so templates that name the same groups in another order still share them.
  const lines = templates.map((template) => {
    const names = placeholdersOf(template);
    return { template, params: params.filter((param) => names.includes(param.name)) };
  });
  const count = lines.reduce(
    (total, line) =>
      total + line.params.reduce((product, param) => product * listOf(param).length, 1),
    0,
  );
  if (count > LIMIT) {
    const [largest] = [...params]
      .sort((a, b) => listOf(b).length - listOf(a).length)
      .map((param) => param.name);
    return {
      ok: false,
      problems: [
        {
          param: largest,
          message: `조합이 ${count.toLocaleString()}개로 ${LIMIT.toLocaleString()}개를 넘습니다. 템플릿이나 변수 값을 줄이세요.`,
        },
      ],
    };
  }

  const groups = new Map<string, GalleryGroup>();
  const seen = new Set<string>();
  for (const line of lines) {
    for (const image of imagesOf(line.template, line.params, listOf)) {
      if (seen.has(image.url)) {
        continue;
      }
      seen.add(image.url);
      const group = groups.get(image.groupKey) ?? { label: image.groupLabel, images: [] };
      group.images.push({ label: image.label, url: image.url });
      groups.set(image.groupKey, group);
    }
  }
  const hosts = new Set(templates.map((template) => ADDRESS.exec(template)?.[1]));
  return {
    ok: true,
    gallery: { host: [...hosts].join(', '), count: seen.size, groups: [...groups.values()] },
  };
}

type SiranField = 'template' | 'character' | 'cloth' | 'situation';
const SIRAN_KEYS = new Map<string, SiranField>(
  Object.entries({
    t: 'template',
    template: 'template',
    c: 'character',
    character: 'character',
    l: 'cloth',
    cloth: 'cloth',
    s: 'situation',
    situation: 'situation',
  } satisfies Record<string, SiranField>),
);
/** The keywords of a preview link's template, with the placeholder each becomes and its role. */
const SIRAN_PARAMS = [
  ['캐릭터', 'character', 'group'],
  ['의상', 'cloth', 'group'],
  ['상황', 'situation', 'image'],
] as const;

/**
 * The setup a link to si-ran.com/preview stands for, or null for any other text and for a link
 * that cannot be read, which `expand` refuses as a template. The site puts each code where its
 * keyword first appears in the template and separates codes with "~"; a blank outfit is "X" there.
 */
export function importSiranLink(text: string): Setup | null {
  const link = text.trim();
  const pairs = SIRAN_LINK.exec(link)?.[1];
  if (!pairs || link.includes('\n')) {
    return null;
  }
  const query: Partial<Record<SiranField, string>> = {};
  try {
    for (const pair of pairs.split('&')) {
      const at = pair.indexOf('=');
      if (at < 0) {
        continue;
      }
      const key = SIRAN_KEYS.get(decodeURIComponent(pair.slice(0, at)));
      if (key) {
        query[key] ??= decodeURIComponent(pair.slice(at + 1).replace(/\+/g, ' '));
      }
    }
  } catch {
    return null;
  }
  if (!query.template || !query.character || !query.situation) {
    return null;
  }

  let template = query.template.trim();
  const params: Array<Param> = [];
  for (const [keyword, key, role] of SIRAN_PARAMS) {
    if (!template.includes(keyword)) {
      continue;
    }
    template = template.replace(keyword, `{${keyword}}`);
    const codes = (query[key] ?? '')
      .split('~')
      .map((code) => code.trim())
      .filter(Boolean);
    const values = codes.join(',') || (key === 'cloth' ? 'X' : '');
    params.push({
      name: keyword,
      type: codes.length === 1 && RANGE.test(codes[0]) ? 'range' : 'list',
      values,
      role,
    });
  }
  return { template, params: syncParams(template, params) };
}

/** A stored setup, or null for anything else. */
export function readSetup(stored: unknown): Setup | null {
  if (!isRecord(stored)) {
    return null;
  }
  const { template, params } = stored;
  if (typeof template !== 'string' || !Array.isArray(params)) {
    return null;
  }
  const read: Array<Param> = [];
  for (const param of params as Array<unknown>) {
    if (!isRecord(param)) {
      return null;
    }
    const { name, type, values, role } = param;
    if (typeof name !== 'string' || typeof values !== 'string') {
      return null;
    }
    read.push({
      name,
      type: type === 'range' || type === 'fixed' ? type : 'list',
      values,
      role: role === 'group' ? 'group' : 'image',
    });
  }
  return { template, params: syncParams(template, read) };
}
