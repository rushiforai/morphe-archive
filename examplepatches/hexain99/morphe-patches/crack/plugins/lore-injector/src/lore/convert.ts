// 로어 추출/변환 > 지식 변환: turns source material, pasted text, a web page, or the wiki of the
// chat's story, into a new lore pack with a model. Follows the userscript's importFromText and
// importFromUrl: the text goes in pieces of 3,000 characters, each asked about with its import
// prompt, and the entries every piece gave are stored together only when every piece answered.
import type { Ai } from '../../../ai/src/api.ts';
import type { BackgroundHold } from '../../../lib/background.ts';
import type { AbortSignalLike } from '@azure/abort-controller';
import { plainLine, withoutHtml } from '../../../lib/story-wiki.ts';
import type { StoryWiki } from '../../../lib/story-wiki.ts';
import { timedOut, timeoutSignal } from '../../../lib/timeout.ts';
import { errorMessage, sleep } from '../../../lib/util.ts';
import { mergeImportedEntries, normalizeLoreEntry } from '../core/lore.ts';
import { read } from '../core/read.ts';
import { entryDraft } from '../core/read-entry.ts';
import type { Config } from '../defaults.ts';
import { buildEmbeddingOpts } from '../providers/embed.ts';
import type { Embeddings } from '../providers/embed.ts';
import { apiMissingReason, buildGenerationOpts } from '../providers/generate.ts';
import type { Generate } from '../providers/generate.ts';
import { parseJsonLoose } from '../providers/json.ts';
import { updatePackCount } from '../store/packs.ts';
import type { Store } from '../store/store.ts';
import type { EntryDraft, NewLoreEntry } from '../types.ts';
import * as prompts from '../upstream/prompts.ts';
import { fill } from '../util.ts';
import { isRecord } from '../../../lib/util.ts';
import type { ChatState } from './chat-state.ts';

/** Characters of source text one model call reads, and the most entries it may return: the userscript's importChunkSize and importMaxEntries. */
export const CHUNK_CHARS = 3000;
const MAX_ENTRIES = 50;
/** Tries per piece: the userscript's three attempts times one plus four recovery rounds. */
export const MAX_ATTEMPTS = 15;
const FETCH_TIMEOUT_MS = 15_000;
const FETCH_HEADERS = {
  Accept: 'text/html,application/xhtml+xml,application/xml;q=0.9,text/plain;q=0.8,*/*;q=0.7',
  'Accept-Language': 'ko-KR,ko;q=0.9,en-US;q=0.8,en;q=0.7',
  'Cache-Control': 'no-cache',
};

export interface ConverterDeps {
  store: Store;
  state: ChatState;
  generate: Generate;
  /** Which of the ai plugin's connections a stored choice stands for now, or why none. */
  resolve: Ai['resolve'];
  embeddings: Embeddings;
  /** Fetches the page a URL conversion reads. */
  fetch: typeof fetch;
  /** Keeps the app running while a conversion goes, so leaving the app does not cut it off. */
  keepRunning?: (title: string) => BackgroundHold;
  now?: () => number;
  wait?: (ms: number) => Promise<void>;
  /** The first wait before a piece is asked again, doubling with each try up to 16 times. Default 1 second. */
  backoffMs?: number;
}

/** What vectors the new pack got: how many, or why none were made. */
export type EmbedResult = { count: number } | { skipped: string } | { failed: string };

export interface ConvertReport {
  packName: string;
  /** Entries stored. */
  added: number;
  chunks: number;
  /** Pieces that gave entries, and pieces that gave none. */
  ok: number;
  empty: number;
  /** Null when nothing was stored, so nothing was embedded. */
  embed: EmbedResult | null;
}

const CONVERTING = {
  textImport: '텍스트를 로어로 변환 중',
  urlImport: 'URL 내용을 로어로 변환 중',
  wikiImport: '위키를 로어로 변환 중',
};

/** What a conversion turns into lore, as the cost log names it. */
export type ConvertSource = keyof typeof CONVERTING;

/** A conversion, going or finished. A new object each time it changes. */
export interface Conversion {
  source: ConvertSource;
  /** The chat it was started in. */
  chatKey: string;
  startedAt: number;
  /** What it is doing, or did last. */
  step: string;
  /** What it did, or the reason it failed to show the user. Null while it goes. */
  outcome: { report: ConvertReport } | { error: string } | null;
}

export interface Converter {
  /** Converts the text into entries of the pack, which it switches on for the chat. Rejects with the reason to show the user. */
  fromText(text: string, packName: string, chatKey: string): Promise<ConvertReport>;
  /** Reads the page at the URL as text and converts it as fromText does. */
  fromUrl(url: string, packName: string, chatKey: string): Promise<ConvertReport>;
  /** Converts the text of a story's wiki pages (`wikiText`) as fromText does. */
  fromWiki(text: string, packName: string, chatKey: string): Promise<ConvertReport>;
  /** The conversion going, or else the last one since the app started. One runs at a time. */
  conversion(): Conversion | null;
  /** Calls back when `conversion` changes. Returns the undo. */
  onChange(listener: () => void): () => void;
  /** Cuts off the conversion in progress, which then stores nothing. */
  stop(): void;
}

/** A page's text, as the userscript takes it: scripts, styles, and tags out, entities blanked, runs of empty lines shortened. */
function htmlToText(html: string): string {
  return html
    .replace(/<script[^>]*>[\s\S]*?<\/script>/gi, '')
    .replace(/<style[^>]*>[\s\S]*?<\/style>/gi, '')
    .replace(/<[^>]+>/g, '\n')
    .replace(/&[a-z]+;/gi, ' ')
    .replace(/\n{3,}/g, '\n\n')
    .trim();
}

/** The text of a wiki's pages: each under its title, without images, embeds, and the addresses of links. '' for pages that hold nothing else. */
export const wikiText = (pages: StoryWiki['pages']): string =>
  pages
    .flatMap(({ title, content }) => {
      const lines = withoutHtml(content).split('\n').map(plainLine).filter(Boolean);
      return lines.length ? [[`# ${title.trim()}`, ...lines].join('\n')] : [];
    })
    .join('\n\n');

/** The prompt for one piece: the user's import prompt and schema when they wrote them, and DeepSeek's own prompt for DeepSeek. */
function importPrompt(config: Config, source: string): string {
  const schema = config.importSchema || prompts.DEFAULT_IMPORT_SCHEMA;
  const values = { source, schema, maxEntries: String(MAX_ENTRIES) };
  if (config.autoExtApiType === 'deepseek' && config.deepSeekPromptOverridesEnabled) {
    const template = config.templates.find(
      (candidate) => candidate.id === (config.activeTemplateId || 'default'),
    );
    const deepSeekPrompt = (
      template?.deepSeekImportPrompt ||
      config.deepSeekImportPrompt ||
      prompts.DEFAULT_DEEPSEEK_IMPORT_PROMPT
    ).trim();
    if (deepSeekPrompt) {
      return fill(deepSeekPrompt, values);
    }
  }
  return fill(config.importPrompt || prompts.DEFAULT_IMPORT_PROMPT, values);
}

/** The entries a model's answer holds: an array, or an object with an `entries` array. Null when it holds neither. */
function readAnswer(text: string): Array<EntryDraft> | null {
  const parsed = parseJsonLoose(text);
  const items: unknown =
    isRecord(parsed) && Array.isArray(parsed.entries) ? parsed.entries : parsed;
  if (!Array.isArray(items)) {
    return null;
  }
  return items.flatMap((item) => {
    const draft = isRecord(item) ? read(entryDraft, item) : undefined;
    return draft ? [draft] : [];
  });
}

/** What a conversion did, in one line, as the userscript's screen says it. */
export function convertReportLine(report: ConvertReport): string {
  let line =
    report.added === 0 && report.empty === report.chunks
      ? `0개 - 모든 구간(${report.chunks}개)에서 저장할 내용을 찾지 못함`
      : `${report.added}개 생성`;
  const { embed } = report;
  if (!embed) {
    return line;
  }
  if ('failed' in embed) {
    line += ` / 검색 준비 실패: ${embed.failed.slice(0, 80)}`;
  } else if ('skipped' in embed) {
    line += ` / 검색 준비 생략: ${embed.skipped}`;
  } else {
    line += ` / 검색 준비 ${embed.count}개 완료`;
  }
  return line;
}

export function createConverter(deps: ConverterDeps): Converter {
  const { store, state, generate, resolve, embeddings } = deps;
  const now = deps.now || Date.now;
  const wait = deps.wait || sleep;
  const backoffMs = deps.backoffMs ?? 1000;
  let current: { abort(): void } | null = null;
  let conversion: Conversion | null = null;
  const listeners = new Set<() => void>();
  const show = (next: Conversion) => {
    conversion = next;
    listeners.forEach((listener) => listener());
  };

  async function run(
    source: ConvertSource,
    chatKey: string,
    task: (signal: AbortSignalLike, onProgress: (step: string) => void) => Promise<ConvertReport>,
  ): Promise<ConvertReport> {
    if (current) {
      throw new Error('이미 지식 변환이 진행 중입니다. 완료 후 다시 시도해 주세요.');
    }
    const control = new AbortController();
    current = control;
    const hold = deps.keepRunning?.('로어 변환 중') ?? null;
    let shown: Conversion = {
      source,
      chatKey,
      startedAt: now(),
      step: '준비 중',
      outcome: null,
    };
    show(shown);
    let outcome: Conversion['outcome'] = null;
    try {
      const report = await task(control.signal, (step) => {
        hold?.progress(step);
        shown = { ...shown, step };
        show(shown);
      });
      outcome = { report };
      return report;
    } catch (error) {
      outcome = { error: errorMessage(error) };
      throw error;
    } finally {
      hold?.release();
      current = null;
      show({ ...shown, outcome });
    }
  }

  async function embed(
    packName: string,
    chatKey: string,
    onProgress: (step: string) => void,
  ): Promise<EmbedResult> {
    const config = store.settings.config;
    if (!config.embeddingEnabled) {
      return { skipped: '의미 검색이 꺼져 있음' };
    }
    const missing = apiMissingReason(config, resolve, 'embed');
    if (missing) {
      return { skipped: missing };
    }
    try {
      onProgress('생성한 로어를 검색 준비 중');
      const opts = buildEmbeddingOpts(config, resolve, {}, { feature: 'importEmbed', chatKey });
      return {
        count: await embeddings.embedPack(packName, opts, (done, total) =>
          onProgress(`생성한 로어를 검색 준비 중: ${done}/${total}`),
        ),
      };
    } catch (error) {
      return { failed: errorMessage(error) };
    }
  }

  async function convert(
    text: string,
    requestedName: string,
    chatKey: string,
    feature: ConvertSource,
    signal: AbortSignalLike,
    onProgress: (step: string) => void,
  ): Promise<ConvertReport> {
    const config = store.settings.config;
    const packName = requestedName.trim();
    if (!text.trim()) {
      throw new Error('변환할 텍스트가 비어 있습니다.');
    }
    if (!packName) {
      throw new Error('저장할 로어팩 이름을 입력해 주세요.');
    }
    const missing = apiMissingReason(config, resolve, 'generate');
    if (missing) {
      throw new Error(missing);
    }
    const stopIfCutOff = () => {
      if (signal.aborted) {
        throw new Error('지식 변환이 중단됨.');
      }
    };

    const chunks: Array<string> = [];
    for (let at = 0; at < text.length; at += CHUNK_CHARS) {
      chunks.push(text.slice(at, at + CHUNK_CHARS));
    }
    const label = CONVERTING[feature];
    const apiType = config.autoExtApiType || 'key';
    const opts = buildGenerationOpts(
      config,
      { maxRetries: 0, timeoutMs: apiType === 'deepseek' ? 150_000 : 120_000, signal },
      { feature, chatKey },
    );
    const found: Array<EntryDraft> = [];
    let ok = 0;
    let empty = 0;
    const failures: Array<string> = [];

    for (let index = 0; index < chunks.length; index++) {
      const prompt = importPrompt(config, chunks[index]);
      let error = '';
      let answered: Array<EntryDraft> | null = null;
      for (let attempt = 1; attempt <= MAX_ATTEMPTS && !answered; attempt++) {
        stopIfCutOff();
        onProgress(
          `${label}: 구간 ${index + 1}/${chunks.length} · 시도 ${attempt}/${MAX_ATTEMPTS}`,
        );
        const res = await generate(prompt, opts);
        stopIfCutOff();
        if (!res.text) {
          error = `API 응답 없음 (${res.error || '알 수 없음'})`;
        } else {
          answered = readAnswer(res.text);
          if (!answered) {
            error = `JSON이 로어 배열이 아님: ${res.text.slice(0, 120)}`;
          }
        }
        if (!answered && attempt < MAX_ATTEMPTS) {
          await wait(
            Math.min(12 * backoffMs, backoffMs * 2 ** Math.min(4, attempt - 1)) +
              Math.random() * backoffMs * 0.5,
          );
        }
      }
      if (!answered) {
        failures.push(error);
      } else if (answered.length) {
        found.push(...answered);
        ok++;
      } else {
        empty++;
      }
    }

    stopIfCutOff();
    if (failures.length) {
      throw new Error(
        `지식 변환 실패: 일부 구간 처리 실패로 저장을 취소함 (${failures.length}/${chunks.length}, ${failures[0] || '알 수 없음'})`,
      );
    }

    const merged = mergeImportedEntries(found);
    const time = now();
    const { db } = store;
    merged.forEach(({ id: _id, ...draft }) => {
      const normalized = normalizeLoreEntry({ ...draft, type: draft.type ?? '' }, { now: time });
      const source = normalized.source || 'imported';
      const entry: NewLoreEntry = {
        ...normalized,
        name: draft.name || '',
        packName,
        project: '',
        enabled: true,
        source,
        src:
          normalized.src ||
          (source === 'user_stated' ? 'us' : source === 'auto_extracted' ? 'ax' : 'im'),
        ts: normalized.ts || time,
        lastUpdated: normalized.ts || time,
      };
      db.entries.put(entry);
    });
    if (merged.length) {
      updatePackCount(db, packName);
    }
    const report: ConvertReport = {
      packName,
      added: merged.length,
      chunks: chunks.length,
      ok,
      empty,
      embed: null,
    };
    if (merged.length) {
      state.setPackEnabled(chatKey, packName, true);
      report.embed = await embed(packName, chatKey, onProgress);
    }
    return report;
  }

  async function fetchPage(
    url: string,
    signal: AbortSignalLike,
    onProgress: (step: string) => void,
  ): Promise<string> {
    const normalized = url.trim();
    if (!/^https?:\/\//i.test(normalized)) {
      throw new Error('URL은 http:// 또는 https:// 로 시작해야 합니다.');
    }
    onProgress(`URL 가져오는 중 (최대 ${FETCH_TIMEOUT_MS / 1000}초)`);
    const fetchSignal = timeoutSignal(FETCH_TIMEOUT_MS, signal);
    let response: Awaited<ReturnType<typeof fetch>>;
    try {
      response = await deps.fetch(normalized, {
        method: 'GET',
        headers: FETCH_HEADERS,
        signal: fetchSignal,
      });
    } catch (error) {
      if (timedOut(error, signal)) {
        throw new Error(`URL 가져오기 실패: ${FETCH_TIMEOUT_MS / 1000}초 안에 응답 없음`);
      }
      if (signal.aborted) {
        throw new Error('지식 변환이 중단됨.');
      }
      throw new Error(`URL 가져오기 실패: ${errorMessage(error)}`);
    }
    if (!response.ok) {
      throw new Error(`URL 가져오기 실패: HTTP ${response.status}`);
    }
    const html = await response.text();
    onProgress(`URL 본문 받음 · ${(html.length / 1024).toFixed(1)}KB`);
    return html;
  }

  return {
    fromText: (text, packName, chatKey) =>
      run('textImport', chatKey, (signal, onProgress) =>
        convert(text.trim(), packName, chatKey, 'textImport', signal, onProgress),
      ),
    fromUrl: (url, packName, chatKey) =>
      run('urlImport', chatKey, async (signal, onProgress) => {
        if (!packName.trim()) {
          throw new Error('저장할 로어팩 이름을 입력해 주세요.');
        }
        const html = await fetchPage(url, signal, onProgress);
        onProgress('HTML 정리 중');
        const text = htmlToText(html);
        if (!text) {
          throw new Error('URL 텍스트 추출 결과가 비어 있습니다.');
        }
        return convert(text, packName, chatKey, 'urlImport', signal, onProgress);
      }),
    fromWiki: (text, packName, chatKey) =>
      run('wikiImport', chatKey, (signal, onProgress) =>
        convert(text, packName, chatKey, 'wikiImport', signal, onProgress),
      ),
    conversion: () => conversion,
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
    stop: () => current?.abort(),
  };
}
