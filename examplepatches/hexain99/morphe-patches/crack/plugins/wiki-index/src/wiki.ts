// Reading a story's whole wiki: its main page and every page reached from it by links, with what the
// author hid as spoilers, since the player may choose to use it. (lib/story-wiki.ts reads wikis
// without it.) The version of the story it was read at tells whether a stored copy still holds.
import type { AbortSignalLike } from '@azure/abort-controller';
import { statusOf } from '../../lib/crack-chat.ts';
import type { CrackRequest } from '../../lib/crack-chat.ts';
import { sleep } from '../../lib/util.ts';

export interface Doc {
  id: string;
  title: string;
  /** Markdown, with spoilers. */
  content: string;
  /** Whether the author hid the whole page as a spoiler. */
  spoiler: boolean;
  main: boolean;
}

/** A story's wiki at one version of the story. */
export interface Edition {
  story: string;
  name: string;
  /** The ID of the main page. */
  main: string;
  version: string;
}

export interface Work extends Edition {
  /** The main page, then the others in the order they were first linked to. */
  docs: ReadonlyArray<Doc>;
  /** How many linked pages belong to other stories, which are left out. */
  foreign: number;
  /** The pages that could not be read. A wiki with any is not stored. */
  errors: ReadonlyArray<{ id: string; reason: string }>;
  at: number;
}

const REQUEST_MS = 26_000;
const PASSES = 3;
/** Pages read at once, and the pause between two such groups. */
const READS = 2;
const BETWEEN_MS = 275;
/** The statuses worth asking again for. 0 is no answer at all. */
const PASSING = new Set([0, 408, 429, 500, 502, 503, 504]);
const TOO_SLOW = '크랙의 응답이 너무 늦습니다.';

export const sameEdition = (a: Edition, b: Edition): boolean =>
  a.story === b.story && a.main === b.main && a.version === b.version;

/** A story as Crack's API gives it, as far as its wiki needs it. */
interface StoryAnswer {
  _id: string;
  name: string;
  wiki?: { available: boolean; mainDocumentId?: string | null; hasContent?: boolean } | null;
  snapshotId?: string;
  updatedAt?: string;
}

/** What the request for any page of a wiki answers. */
interface PageAnswer {
  document: {
    documentId: string;
    title: string;
    content: string;
    isMain: boolean;
    isSpoilerPage?: boolean;
  };
  mainDocument: { documentId: string };
  story: { storyId: string };
}

const STOPPED = '중단했습니다.';
function check(signal: AbortSignalLike | undefined): void {
  if (signal?.aborted) {
    throw new Error(STOPPED);
  }
}

/** The promise's result, or a rejection with `message` once `ms` have passed. */
function bounded<T>(promise: Promise<T>, ms: number, message: string): Promise<T> {
  return new Promise((resolve, reject) => {
    const timer = setTimeout(() => reject(new Error(message)), ms);
    promise.then(resolve, reject).finally(() => clearTimeout(timer));
  });
}

function reasonOf(status: number): string {
  if (status === 401 || status === 403) {
    return '현재 계정으로 열람할 수 없습니다.';
  }
  return status === 404
    ? '공개 문서를 찾지 못했습니다.'
    : `크랙에서 위키를 읽지 못했습니다${status ? ` (HTTP ${status})` : ''}.`;
}

/** What Crack answers. Rejects with a message for the player, whose `status` is Crack's. */
async function get<Answer>(
  request: CrackRequest,
  path: string,
  signal?: AbortSignalLike,
): Promise<Answer> {
  for (let pass = 1; ; pass++) {
    check(signal);
    let data: Answer;
    try {
      data = await bounded(request<Answer>('Crack', 'get', path), REQUEST_MS, TOO_SLOW);
    } catch (error) {
      check(signal);
      const status = statusOf(error);
      if (!PASSING.has(status) || pass === PASSES) {
        throw Object.assign(new Error(reasonOf(status)), { status });
      }
      await sleep((status === 429 ? 4000 : 750) * pass);
      continue;
    }
    check(signal);
    return data;
  }
}

export async function readEdition(
  request: CrackRequest,
  story: string,
  signal?: AbortSignalLike,
): Promise<Edition> {
  const data = await get<StoryAnswer>(request, `/stories/${story}`, signal);
  if (data._id !== story) {
    throw new Error('크랙이 다른 작품의 정보를 보냈습니다.');
  }
  const { name, wiki } = data;
  if (/세이프티\s*필터\s*적용\s*스토리/.test(name)) {
    throw new Error('세이프티 필터가 작품을 가려 위키를 읽지 않았습니다.');
  }
  if (!wiki?.available) {
    throw new Error('현재 계정에서 이 작품의 위키를 열 수 없습니다.');
  }
  const main = wiki.mainDocumentId;
  if (wiki.hasContent === false || !main) {
    throw new Error('작성된 위키가 없습니다.');
  }
  return {
    story,
    name: name || '작품',
    main,
    version: data.snapshotId || data.updatedAt || '',
  };
}

/** The IDs of the wiki pages a text links to. Any other address in it is never asked for. */
function linksOf(markdown: string): Set<string> {
  const links =
    /(?:^|[\s("'=<>])(?:https:\/\/crack\.wrtn\.ai)?\/(?:__wiki|wiki)\/([a-f\d]{24})(?=$|[\s)"'<>?#\]/])/gim;
  return new Set(Array.from(markdown.matchAll(links), (link) => link[1]));
}

/** The page in an answer, or null when it is one of another story. */
function docOf(answer: PageAnswer, edition: Edition, id: string): Doc | null {
  const { document, mainDocument, story } = answer;
  if (story.storyId !== edition.story) {
    return null;
  }
  const main = id === edition.main;
  if (
    mainDocument.documentId !== edition.main ||
    document.documentId !== id ||
    document.isMain !== main
  ) {
    throw new Error('작품 또는 문서 정보가 일치하지 않습니다.');
  }
  return {
    id,
    title: document.title || (main ? '본문' : '제목 없음'),
    content: document.content,
    spoiler: !!document.isSpoilerPage,
    main,
  };
}

/**
 * Reads the wiki of the story. `before` is a copy whose missing pages alone are read again, when the
 * story has not changed since. A page that cannot be read is in the result's `errors`. Rejects
 * when the story or its main page cannot be read, the story changes meanwhile, or `signal` aborts.
 */
export async function readWork(
  request: CrackRequest,
  story: string,
  options: {
    before?: Work | null;
    signal: AbortSignalLike;
    progress: (done: number, total: number) => void;
  },
): Promise<Work> {
  const { before, signal, progress } = options;
  const edition = await readEdition(request, story, signal);
  const main = docOf(
    await get<PageAnswer>(request, `/stories/${story}/wiki`, signal),
    edition,
    edition.main,
  );
  if (!main) {
    throw new Error('작품 또는 문서 정보가 일치하지 않습니다.');
  }
  const kept = new Map<string, Doc>(
    before && sameEdition(before, edition) && before.docs[0]?.content === main.content
      ? before.docs.map((doc) => [doc.id, doc])
      : [],
  );
  const docs = [main];
  const errors: Array<Work['errors'][number]> = [];
  let foreign = 0;
  const seen = new Set([main.id]);
  const waiting: Array<string> = [];
  const follow = (doc: Doc) => {
    for (const id of linksOf(doc.content)) {
      if (!seen.has(id)) {
        seen.add(id);
        waiting.push(id);
      }
    }
  };
  follow(main);

  const read = async (id: string) => {
    try {
      return (
        kept.get(id) ??
        docOf(await get<PageAnswer>(request, `/wiki/documents/${id}`, signal), edition, id)
      );
    } catch (error) {
      check(signal);
      const status = statusOf(error);
      if (status === 401 || status === 429) {
        throw error;
      }
      return { id, reason: error instanceof Error ? error.message : String(error) };
    }
  };
  while (waiting.length) {
    progress(docs.length + errors.length + foreign, seen.size);
    for (const page of await Promise.all(waiting.splice(0, READS).map(read))) {
      if (!page) {
        foreign++;
      } else if ('reason' in page) {
        errors.push(page);
      } else {
        docs.push(page);
        follow(page);
      }
    }
    if (waiting.length) {
      await sleep(BETWEEN_MS);
      check(signal);
    }
  }
  if (seen.size > 1 && !sameEdition(edition, await readEdition(request, story, signal))) {
    throw new Error('읽는 동안 작품이 바뀌었습니다. 다시 불러와 주세요.');
  }
  return { ...edition, docs, foreign, errors, at: Date.now() };
}
