// Lorebook extraction: every few turns a model reads the newest part of the chat and returns the
// facts worth keeping, which merge.ts puts into the chat's pack. Prompts, the answer format, and
// the order of the steps follow the userscript (runAutoExtract), since its prompts were tuned
// against exactly this exchange.
import type { Ai } from '../../../ai/src/api.ts';
import type { BackgroundHold } from '../../../lib/background.ts';
import { AbortError } from '@azure/abort-controller';
import type { AbortSignalLike } from '@azure/abort-controller';
import pRetry from 'p-retry';
import { levelsOf } from '../core/memory.ts';
import { readExtractItem } from '../core/read-entry.ts';
import type { AddItem, ExtractItem, PatchItem } from '../core/read-entry.ts';
import { TIMELINE_EVENT_TYPE } from '../defaults.ts';
import type { Config, ExtractTemplate } from '../defaults.ts';
import type { CrackChat } from '../../../lib/crack-chat.ts';
import { buildEmbeddingOpts } from '../providers/embed.ts';
import type { Embeddings } from '../providers/embed.ts';
import { apiMissingReason, buildGenerationOpts } from '../providers/generate.ts';
import type { Generate, GenerationOpts, GenerationResult } from '../providers/generate.ts';
import { parseJsonLoose } from '../providers/json.ts';
import { createSnapshot } from '../store/history.ts';
import type { Store } from '../store/store.ts';
import { chatKeyOf } from '../types.ts';
import type { CallCost, ChatRef, ExtLogItem, LoreEntry } from '../types.ts';
import * as prompts from '../upstream/prompts.ts';
import { cloneJson, fill } from '../util.ts';
import { errorMessage, sleep } from '../../../lib/util.ts';
import type { ChatState } from './chat-state.ts';
import {
  applyTemporalPatchOp,
  isRecognizedExtractResponse,
  mergeExtractedData,
  normalizeExtractItems,
  rawExtractItems,
  snapshotPackState,
} from './merge.ts';
import type { ExtractAnswer, MergeContext } from './merge.ts';

/** How many stored entries the model is shown. The userscript's `autoExtDbDigestLimit` setting is not read by it either. */
const DIGEST_LIMIT = 20;
const SCENE_DIGEST_LIMIT = 30;
const DAY_MS = 864e5;

// region Prompt parts

function activeTemplate(config: Config): Partial<ExtractTemplate> {
  const { templates } = config;
  return (
    templates.find((template) => template.id === (config.activeTemplateId || 'default')) ||
    (templates.length ? templates[0] : {})
  );
}

function buildExtractSchema(template: Partial<ExtractTemplate>): string {
  return `${template.schema || prompts.DEFAULT_AUTO_EXTRACT_SCHEMA}${prompts.EXTRACT_SCHEMA_ADDENDUM}${prompts.DEFAULT_AUTO_EXTRACT_PATCH_SCHEMA}`;
}

/** Which topics a run extracts. A topic is on unless the setting turns it off. */
function normalizeExtractTopics(
  setting: Partial<Record<string, boolean>>,
): Record<string, boolean> {
  return Object.fromEntries(
    prompts.EXTRACTION_SCOPE_ROWS.map(([key]) => [key, setting[key] !== false]),
  );
}

function buildExtractionScope(rawTopics: Partial<Record<string, boolean>>): string {
  const topics = normalizeExtractTopics(rawTopics);
  const rows = prompts.EXTRACTION_SCOPE_ROWS;
  const enabled = rows.filter(([key]) => topics[key]).map(([, text]) => `- ${text}`);
  const disabled = rows
    .filter(([key]) => !topics[key])
    .map(([, text]) => `- Do not extract ${text.split(':')[0].toLowerCase()} in this run.`);
  return `\n\nEXTRACTION SCOPE FOR THIS RUN:\n${enabled.length ? enabled.join('\n') : '- No general category selected. Return the required empty JSON shape.'}${disabled.length ? `\n${disabled.join('\n')}` : ''}`;
}

/** The output instructions as the provider needs them: DeepSeek's JSON mode returns an object, never a bare array. */
function providerOutputMode(text: string, apiType: string | undefined): string {
  if (apiType !== 'deepseek') {
    return text;
  }
  const empty = '{"entries":[]}';
  return `${text
    .replace(
      /Output must be one JSON array\. Never return a bare object\./g,
      'Output must be one JSON object. Never return a bare array.',
    )
    .replace(
      /If nothing changed at all, return exactly \[\]\./g,
      `If nothing changed at all, return exactly ${empty}.`,
    )
    .replace(
      /If the conversation only repeats already stored scene memories, output \[\]\./g,
      `If the conversation only repeats already stored scene memories, return exactly ${empty}.`,
    )
    .replace(
      /For unchanged existing entries, output nothing\./g,
      'For unchanged existing entries, add nothing to entries.',
    )
    .replace(
      /For unchanged existing scene memories, output nothing\./g,
      'For unchanged existing scene memories, add nothing to entries.',
    )
    .replace(
      /For each NEW lore, output the complete entry object\./g,
      'For each NEW lore, put the complete entry object inside entries.',
    )
    .replace(
      /For each UPDATED existing entry, output the complete updated entry object/g,
      'For each UPDATED existing entry, put the complete updated entry object inside entries',
    )
    .replace(
      /For each NEW important scene, output the complete timeline_event object\./g,
      'For each NEW important scene, put the complete timeline_event object inside entries.',
    )
    .replace(
      /For each UPDATED existing scene, output the complete updated timeline_event object/g,
      'For each UPDATED existing scene, put the complete updated timeline_event object inside entries',
    )}\n- Top-level object shape must be exactly {"entries":[...]}.`;
}

const usesDeepSeekPrompts = (config: Config, apiType: string | undefined) =>
  apiType === 'deepseek' && config.deepSeekPromptOverridesEnabled;

function extractPromptTemplate(
  config: Config,
  template: Partial<ExtractTemplate>,
  includeDb: boolean,
  apiType: string | undefined,
): string {
  if (!usesDeepSeekPrompts(config, apiType)) {
    return (includeDb ? template.promptWithDb : template.promptWithoutDb) || '';
  }
  const key = includeDb ? 'deepSeekPromptWithDb' : 'deepSeekPromptWithoutDb';
  return (
    template[key] ||
    config[key] ||
    (includeDb
      ? prompts.DEFAULT_DEEPSEEK_AUTO_EXTRACT_PROMPT_WITH_DB
      : prompts.DEFAULT_DEEPSEEK_AUTO_EXTRACT_PROMPT_WITHOUT_DB)
  );
}

function scenePromptTemplate(config: Config, apiType: string | undefined): string {
  if (!usesDeepSeekPrompts(config, apiType)) {
    return config.temporalExtractPrompt || prompts.DEFAULT_TEMPORAL_EXTRACT_PROMPT;
  }
  return (
    activeTemplate(config).deepSeekTemporalExtractPrompt ||
    config.deepSeekTemporalExtractPrompt ||
    prompts.DEFAULT_DEEPSEEK_TEMPORAL_EXTRACT_PROMPT
  );
}

// region What the model is shown of the stored lore

function summaryDigest(entry: LoreEntry, fallback = ''): { compact: string; micro: string } {
  const summary = entry.summary;
  if (typeof summary === 'object') {
    return { compact: summary.compact || summary.full || '', micro: summary.micro || '' };
  }
  return { compact: (summary || fallback).slice(0, 180), micro: '' };
}

const isPromise = (entry: LoreEntry) => entry.type === 'prom' || entry.type === 'promise';

/** What the model is shown of a stored entry. JSON leaves out the fields that are undefined. */
function entryDigest(entry: LoreEntry) {
  return {
    id: entry.id,
    type: entry.type,
    name: entry.name,
    state: entry.state || entry.detail?.status || entry.detail?.current_status || '',
    triggers: (entry.triggers || []).slice(0, 6),
    summary: summaryDigest(entry, entry.inject?.compact),
    entities: (entry.entities || entry.parties || entry.detail?.parties || []).slice(0, 8),
    anchor: entry.anchor || undefined,
    callState: entry.callState,
    eventHistoryTail: entry.eventHistory?.length ? entry.eventHistory.slice(-3) : undefined,
    cond: isPromise(entry) ? entry.cond || entry.detail?.condition || '' : undefined,
  };
}

/** How much an entry belongs in front of the model for this stretch of chat. */
function digestScore(entry: LoreEntry, context: string, now: number): number {
  let score = 0;
  const name = entry.name.toLowerCase();
  if (name && context.includes(name)) {
    score += 120;
  }
  for (const trigger of entry.triggers || []) {
    if (trigger.length < 2) {
      continue;
    }
    const parts = trigger
      .split('&&')
      .map((part) => part.trim().toLowerCase())
      .filter(Boolean);
    if (parts.length && parts.every((part) => context.includes(part))) {
      score += parts.length > 1 ? 80 : 30;
      break;
    }
  }
  if (entry.anchor) {
    score += 100;
  }
  if (entry.isCurrentArc) {
    score += 60;
  }
  if (isPromise(entry) || entry.type === 'rel' || entry.type === 'relationship') {
    score += 30;
  }
  score += (entry.imp || 5) + (entry.emo || 0) + (entry.sur || 0);
  if (entry.lastUpdated) {
    score += Math.max(0, 30 - Math.floor((now - entry.lastUpdated) / DAY_MS));
  }
  const words = [
    entry.name,
    ...(entry.triggers || []),
    entry.embed_text || '',
    ...(entry.entities || []),
    ...(entry.parties || []),
    ...(entry.detail?.parties || []),
  ]
    .join(' ')
    .toLowerCase();
  if (context && words.split(/\s+/).some((word) => word.length >= 2 && context.includes(word))) {
    score += 10;
  }
  return score;
}

/** The stored entries most relevant to the chat context, as the JSON digest the prompt carries. */
function buildExistingLoreContext(
  entries: Array<LoreEntry>,
  context: string,
  limit: number,
  now: number,
): string {
  const lowered = context.toLowerCase();
  const selected = entries
    .map((entry) => ({ entry, score: digestScore(entry, lowered, now) }))
    .sort((a, b) => b.score - a.score)
    .slice(0, limit)
    .map((item) => item.entry);
  return JSON.stringify(selected.map(entryDigest), null, 2);
}

function sceneDigest(entry: LoreEntry) {
  return {
    id: entry.id,
    eventId: entry.eventId,
    title: entry.title || entry.name,
    name: entry.name,
    when: entry.when
      ? {
          anchor: entry.when.anchor || '',
          relative: entry.when.relative || '',
          turnStart: entry.when.turnStart || entry.timeline?.eventTurn || 0,
        }
      : undefined,
    participants: (entry.participants || entry.entities || []).slice(0, 8),
    location: entry.location || '',
    actions: (entry.actions || []).slice(0, 6),
    hooks: (entry.hooks || []).slice(0, 6),
    recallTriggers: (entry.recallTriggers || entry.triggers || []).slice(0, 8),
    summary: summaryDigest(entry),
  };
}

/** The scene prompt with the stored scene memories and the output instructions put before the conversation log. */
function withExistingScenes(prompt: string, existingText: string, outputModeText: string): string {
  const block = `${outputModeText}

Existing Important Scene Memories:
${existingText}

DEDUP RULE:
- Output [] if the conversation only repeats or overlaps with the existing memories above.
- Do not restate, rename, or re-summarize an existing memory.
- Output only genuinely new important scene memories not already covered above.
`;
  const index = prompt.indexOf('\nConversation Log:');
  return index >= 0
    ? `${prompt.slice(0, index)}\n${block}${prompt.slice(index)}`
    : `${prompt}\n\n${block}`;
}

/** The new scene memories of a model's answer, with scores in the entry fields the merge reads. */
function normalizeSceneCandidates(answer: ExtractAnswer, limit: number): Array<AddItem> {
  const listed = Array.isArray(answer)
    ? undefined
    : ['events', 'entries', 'items', 'timeline_events', 'memories', 'results']
        .map((key) => answer[key])
        .find(Array.isArray);
  // A score of null counts as 0, as in the userscript, and so becomes the lowest score.
  const score = (value: number | null | undefined, fallback: number) =>
    value === undefined ? fallback : Math.max(1, Math.min(10, Math.round(value ?? 0)));
  return rawExtractItems(listed ?? answer)
    .map(readExtractItem)
    .filter((item) => item?.op === 'add')
    .map(({ entry: raw }) => {
      const summary = levelsOf(raw.summary);
      const title = raw.title || raw.name || summary.micro || summary.compact || 'timeline event';
      // A scene has no surprise score of its own; the model's confidence in it stands in. Without either it scores lowest.
      const surprise =
        raw.sur ?? raw.surprise ?? (raw.confidence !== undefined ? 10 * raw.confidence : null);
      const imp = score(raw.imp ?? raw.importance, 6);
      const emo = score(raw.emo ?? raw.emotional, 5);
      const sur = score(surprise, 6);
      const entry = {
        ...raw,
        type: TIMELINE_EVENT_TYPE,
        title,
        name: raw.name || title,
        imp,
        emo,
        sur,
        gs: imp + emo + sur,
        source: raw.source || 'temporal_extracted',
      };
      return { op: 'add' as const, entry };
    })
    .slice(0, Math.max(1, limit || 5));
}

// region Model call

/**
 * Asks for JSON. When the answer is not one of the shapes an extraction returns, asks once more
 * with a note saying so, calling `onRepair` first. `parsed` is null when both answers are unusable.
 */
async function callJsonWithRepair(
  generate: Generate,
  prompt: string,
  opts: GenerationOpts,
  repairHint: string,
  onRepair?: () => void,
): Promise<{ res: GenerationResult; parsed: ExtractAnswer | null }> {
  const deepSeek = opts.apiType === 'deepseek';
  const finalPrompt = deepSeek
    ? `${prompt}

Structured output reminder:
- Return exactly one valid json object.
- The top-level shape is {"entries":[...]}.
- No markdown, no prose, no comments, no trailing text.`
    : prompt;
  let res = await generate(finalPrompt, opts);
  let parsed = parseJsonLoose(res.text);
  if (res.text && !isRecognizedExtractResponse(parsed)) {
    const firstCost = res.cost;
    onRepair?.();
    const hint = deepSeek
      ? repairHint
          .replace(/one JSON array/gi, 'one JSON object with an entries array')
          .replace(/complete JSON array/gi, 'complete JSON object with an entries array')
          .replace(
            /Wrap patch\/add items in an array\./gi,
            'Wrap patch/add items in {"entries":[...]}.',
          )
      : repairHint;
    const retryPrompt = `${finalPrompt}\n\nJSON REPAIR REQUEST:\n- Your previous response was not valid complete JSON, or it was truncated.\n${
      deepSeek
        ? '- Return only one complete JSON object in this exact shape: {"entries":[...]}.\n- If there is no change, return exactly {"entries":[]}.\n'
        : '- Return only one complete JSON array.\n- If there is no change, return exactly [].\n'
    }${hint}`;
    res = await generate(retryPrompt, {
      ...opts,
      maxRetries: 0,
      responseMimeType: 'application/json',
    });
    parsed = parseJsonLoose(res.text);
    if (firstCost && res.cost) {
      // The log shows one cost for the exchange: both calls together.
      const retryCost = res.cost;
      const unknown =
        firstCost.unknown || retryCost.unknown || firstCost.usd == null || retryCost.usd == null;
      res.cost = {
        ...retryCost,
        inTok: (firstCost.inTok || 0) + (retryCost.inTok || 0),
        outTok: (firstCost.outTok || 0) + (retryCost.outTok || 0),
        usd: unknown ? null : (firstCost.usd || 0) + (retryCost.usd || 0),
        unknown,
        estimated: !!(firstCost.estimated || retryCost.estimated),
        repairRetry: true,
      };
    }
  }
  return { res, parsed: isRecognizedExtractResponse(parsed) ? parsed : null };
}

// region Whole-chat extraction

/** Cuts a chat into stretches of `turnsPerBatch` turns, two messages a turn, each starting `overlap` turns before the last one ended. */
export function splitBatches<T>(
  messages: Array<T>,
  turnsPerBatch: number,
  overlap: number,
): Array<Array<T>> {
  const size = Math.max(2, 2 * turnsPerBatch);
  const step = Math.max(1, size - Math.max(0, 2 * overlap));
  const batches: Array<Array<T>> = [];
  for (let start = 0; start < messages.length; start += step) {
    const slice = messages.slice(start, start + size);
    if (slice.length < 2) {
      break;
    }
    batches.push(slice);
    if (start + size >= messages.length) {
      break;
    }
  }
  return batches;
}

export interface BatchOptions {
  /** Turns a stretch holds. Default 50. */
  turnsPerBatch?: number;
  /** Turns a stretch shares with the one before it. Default 5. */
  overlap?: number;
  /** How often a stretch's model call is tried. Default 3. */
  maxAttempts?: number;
  /** Only these stretches, numbered from 1: the ones an earlier run failed on. */
  onlyBatchIndexes?: Array<number>;
}

export interface BatchResult {
  batch: number;
  status: 'ok' | 'empty' | 'failed' | 'temporal_failed';
  attempts: number;
  entries?: number;
  error?: string;
}

export interface BatchReport {
  totalBatches: number;
  attemptedBatches: number;
  totalMsgs: number;
  /** Stretches that gave lore. */
  ok: number;
  /** Stretches that gave none. */
  empty: number;
  /** Stretches still to retry, counting those an earlier run left. */
  failed: number;
  failedBatchIndexes: Array<number>;
  entriesAdded: number;
  batchResults: Array<BatchResult>;
  embedded?: boolean;
  embedError?: string;
}

/** The stretches of a chat that a whole-chat extraction failed on, with what it ran with, so they can be tried again. */
export interface BatchRetryJob extends Required<Omit<BatchOptions, 'onlyBatchIndexes'>> {
  totalBatches: number;
  totalMsgs: number;
  failedBatchIndexes: Array<number>;
  batchErrors: Array<{ batch: number; error: string }>;
  lastEntriesAdded: number;
}

/** Where the retry jobs are kept, by chat key: the userscript's localStorage key. */
const BATCH_JOBS = 'lore-batch-extraction-jobs-v1';
const BATCH_REPAIR_HINT =
  'Return the requested JSON shape only. For DeepSeek use {"entries":[...]} with no markdown.';

// region Extraction runs

export interface ExtractorDeps {
  store: Store;
  state: ChatState;
  chat: CrackChat;
  generate: Generate;
  /** Which of the ai plugin's connections a stored choice stands for now, or why none. */
  resolve: Ai['resolve'];
  embeddings: Embeddings;
  warn: (message: string) => void;
  /** Shows what extraction is doing, or clears it with null. */
  status?: (text: string | null) => void;
  now?: () => number;
  wait?: (ms: number) => Promise<void>;
  /** The wait before a whole-chat extraction asks about a stretch again, doubling with each try. Default 1 second. */
  backoffMs?: number;
  /** Keeps the app running while a run goes, so leaving the app does not cut it off. */
  keepRunning?: (title: string) => BackgroundHold;
}

export interface ExtractReport {
  /** Entries the general pass added or changed. */
  general: number;
  /** Scene memories added or changed, or null when the scene pass did not run. */
  scenes: number | null;
  /** The result in words, for the user who asked for the run. */
  message: string;
}

/** The run in progress. A new object each time the step changes. */
export interface ExtractProgress {
  /** What the run is doing, such as '대화 분석 중 (1/2)'. */
  step: string;
  startedAt: number;
  manual: boolean;
}

export interface Extractor {
  /**
   * Extracts lore from the chat's newest turns into its pack.
   *
   * A run the app starts (`manual` false) never rejects: it records what happened in the chat's
   * extraction log and resolves to null when it did nothing. While another run is going it only
   * marks the chat, which then gets a run of its own afterwards.
   *
   * A run the user starts rejects with the reason to show them.
   */
  run(chat: ChatRef, manual?: boolean): Promise<ExtractReport | null>;
  /**
   * Extracts lore from the whole chat, a stretch at a time, into its pack. Stretches whose model
   * calls fail are remembered as the chat's retry job; the lore of the others is stored together
   * once every stretch was asked about. Rejects with the reason to show the user when nothing ran.
   */
  runBatch(chat: ChatRef, options?: BatchOptions): Promise<BatchReport>;
  /** The stretches the chat's last whole-chat extraction failed on, or null. */
  retryJob(chatKey: string): BatchRetryJob | null;
  /** The run in progress, or null. Each change of step also goes to `status`. */
  progress(): ExtractProgress | null;
  /**
   * Says whether the app is in the foreground. A run that fails after the app left it was cut off,
   * not refused: it is logged as 중단됨 and stays due. Coming back runs every run that is due. A run
   * that keeps the app running is not cut off by leaving it, so it keeps going and its failure is its result.
   */
  setActive(active: boolean): void;
  /**
   * Starts the app's runs that came due and never ended: cut off in the background, by `stop`, or
   * by the app closing. Only the chat's, when a chat ID is given.
   */
  resume(chatId?: string): void;
  /** Drops the chat's waiting run and cuts off its run in progress, which then stores nothing. Each stays due for `resume`. */
  cancel(chatId: string): void;
  /** Drops the runs that are waiting and cuts off the run in progress, which then stores nothing. Each stays due for `resume`. */
  stop(): void;
}

interface SceneResult {
  count: number;
  patches: Array<PatchItem>;
  events: Array<AddItem>;
  api: ExtLogItem['api'];
  elapsedMs: number;
  cost: CallCost | null;
}

const REPAIR_HINT =
  'Return the requested JSON shape only. For DeepSeek use {"entries":[...]} with no markdown.';
const SCENE_REPAIR_HINT = 'Use patch objects only when a real timeline memory changes.';
const RERUN_DELAY_MS = 500;
/** Added to the step while a model is asked again for an answer it could not read. */
const REPAIR_STEP = '답 형식 오류로 다시 요청 중';

/**
 * The app's runs that came due and have not ended, by chat ID. Kept in the store, so a run the app
 * closing cut off is done the next time. The userscript has no such key, so no backup carries it.
 */
const DUE_RUNS = 'lore-injector-due-extractions';
const CUT_OFF_NOTE = '앱이 백그라운드에 있는 동안 끊김. 앱으로 돌아오면 다시 추출함';

/** The run that has the worker, as far as the app's coming and going touches it. */
interface RunControl {
  ref: ChatRef;
  /** Whether the user started it. Only the app's runs are queued and recorded as due. */
  manual: boolean;
  abort: () => void;
  signal: AbortSignalLike;
  /** Whether the app left the foreground at some point during the run. */
  backgrounded: boolean;
  /** Keeps the app running while the run goes. */
  hold: BackgroundHold | null;
  /** What `progress` reports. A new object each time the step changes. */
  progress: ExtractProgress;
}

/**
 * Who has the worker. One extraction runs at a time, whichever chat it is for and whoever started it.
 *
 * - `idle`: nobody. Any run starts at once.
 * - `running`: `run` has it until it ends. The app's runs join the queue; the user's are refused.
 * - `delayed`: the queue has it for RERUN_DELAY_MS, after which the first chat waiting runs. The
 *   app's runs join the queue. A run the user starts takes the worker, and the queue gets it back
 *   when that run ends.
 */
type Worker = { state: 'idle' } | { state: 'running'; run: RunControl } | { state: 'delayed' };

/**
 * Why a run that fails was cut off rather than refused, or null when the failure is its result:
 * `cancel` or `stop` ended it, or the app was in the background without being kept running.
 */
type CutOff = 'cancelled' | 'background' | null;

const BUSY = '이미 로어 추출이 진행 중입니다. 완료 후 다시 시도해 주세요.';

/**
 * The query parameter, with the value `extract`, that makes a link to a chat open 로어 추출 over it
 * (ui/entry.tsx). A run's notification opens its chat with it.
 */
export const EXTRACT_PAGE_PARAM = 'loreInjector';

const timeoutFor = (apiType: string) => (apiType === 'deepseek' ? 150_000 : 120_000);
const batchTimeoutFor = (apiType: string) => (apiType === 'deepseek' ? 150_000 : 90_000);
const apiLogOf = (res: GenerationResult) => ({
  status: res.status,
  error: res.error,
  retries: res.retries,
});

export function createExtractor(deps: ExtractorDeps): Extractor {
  const { store, state, chat, generate, resolve, embeddings, warn } = deps;
  const now = deps.now || Date.now;
  const wait = deps.wait || sleep;
  const status = deps.status || (() => {});
  /** Set by `stop`, for good: the app's runs no longer start. */
  let stopped = false;
  /** Whether the app is in the foreground. */
  let foreground = true;
  let worker: Worker = { state: 'idle' };
  /** The app's runs waiting for the worker, by chat ID, first come first. A chat waits once, however often it came due. */
  const queue = new Map<string, ChatRef>();
  /**
   * The app's runs that came due and have not ended (DUE_RUNS). A chat is due from the moment the
   * app asks for its run until a run of it ends with a result, so it outlives the worker, the
   * queue, and the session.
   */
  const due = {
    byChat: () => store.values.get<Partial<Record<string, ChatRef>>>(DUE_RUNS, {}),
    all: () => Object.values(due.byChat()).filter((ref) => ref !== undefined),
    has: (chatId: string) => !!due.byChat()[chatId],
    add(ref: ChatRef): void {
      store.values.set(DUE_RUNS, {
        ...due.byChat(),
        [ref.chatId]: { chatId: ref.chatId, kind: ref.kind },
      });
    },
    remove(chatId: string): void {
      const { [chatId]: _ended, ...rest } = due.byChat();
      store.values.set(DUE_RUNS, rest);
    },
    clear: () => store.values.delete(DUE_RUNS),
  };

  const running = () => (worker.state === 'running' ? worker.run : null);

  /**
   * Gives the worker to a new run: `idle` or `delayed` to `running`. The run holds the app running
   * until `end`, and its notification opens 로어 추출 over the chat.
   */
  function begin(ref: ChatRef, manual: boolean, title: string): RunControl {
    const cancel = new AbortController();
    const hold = deps.keepRunning?.(title) ?? null;
    if (hold) {
      void chat
        .link(ref.chatId)
        .then((url) => url && hold.link(`${url}?${EXTRACT_PAGE_PARAM}=extract`));
    }
    const control: RunControl = {
      ref,
      manual,
      signal: cancel.signal,
      abort: () => cancel.abort(),
      backgrounded: !foreground,
      hold,
      progress: { step: '', startedAt: now(), manual },
    };
    worker = { state: 'running', run: control };
    return control;
  }

  /** Takes the worker back from a run that ended: `running` to `idle`, and on to the queue, which `again` joins. */
  function end(control: RunControl, again: ChatRef | null): void {
    control.hold?.release();
    // Before the status, so whoever the status wakes reads no run.
    worker = { state: 'idle' };
    status(null);
    if (again) {
      queue.set(again.chatId, again);
    }
    serveQueue();
  }

  /**
   * Gives an idle worker to the queue: `idle` to `delayed`, and after the delay to `running` with
   * the first chat waiting. Does nothing after the delay when the worker went to someone else
   * meanwhile, who serves the queue on ending.
   */
  function serveQueue(): void {
    if (stopped || worker.state !== 'idle' || !queue.size) {
      return;
    }
    const delay: Worker = { state: 'delayed' };
    worker = delay;
    void wait(RERUN_DELAY_MS).then(() => {
      if (worker !== delay) {
        return;
      }
      worker = { state: 'idle' };
      const next: ChatRef | undefined = queue.values().next().value;
      if (next) {
        queue.delete(next.chatId);
        void run(next);
      }
    });
  }

  /** Says which step the run in progress is on, here and in its notification, which shows `done` of `total` as a bar. */
  const step = (text: string, done?: number, total?: number) => {
    const control = running();
    if (control) {
      control.progress = { ...control.progress, step: text };
    }
    status(`에리가 ${text}`);
    control?.hold?.progress(text, done, total);
  };

  const cutOff = (control: RunControl): CutOff => {
    if (control.signal.aborted) {
      return 'cancelled';
    }
    return control.backgrounded && !control.hold?.kept() ? 'background' : null;
  };

  /** The app's run ended with a result, so the chat is no longer due, unless it came due again meanwhile and waits for a run of its own. */
  function settle(control: RunControl): void {
    if (!control.manual && !queue.has(control.ref.chatId)) {
      due.remove(control.ref.chatId);
    }
  }

  /**
   * Follows the pack a run read, which the user can rename while a model answers. The result gives
   * the name to read and store under now. The run keeps to its pack while the pack exists, even when
   * the user picks another for the chat, since the answers name the pack's entries by ID. When there
   * is no pack of that name, as after a rename or before the first extraction, it is the chat's pack.
   */
  function followPack(chatKey: string, packName: string): () => string {
    let current = packName;
    return () => {
      if (!store.db.packs.get(current)) {
        current = store.settings.config.urlAutoExtPacks[chatKey] || current;
      }
      return current;
    };
  }

  /** Asks the model for the scene memories of the context, showing `label` and the run's `count` as its step. Stores nothing. */
  async function collectScenes(
    config: Config,
    packName: string,
    context: string,
    label: string,
    opts: GenerationOpts,
    count: [number?, number?] = [],
  ): Promise<SceneResult> {
    const apiType = config.autoExtApiType || 'key';
    const template = scenePromptTemplate(config, apiType);
    if (!template || !context) {
      return { count: 0, patches: [], events: [], api: null, elapsedMs: 0, cost: null };
    }
    const schema = `${config.temporalExtractSchema || prompts.DEFAULT_TEMPORAL_EXTRACT_SCHEMA}\n\nPatch-mode alternative when OUTPUT MODE asks for SAVE ONLY CHANGES:\n${prompts.TEMPORAL_PATCH_SCHEMA}`;
    const patchMode = config.autoExtIncludeDb && config.autoExtPatchMode;
    const stored = store.db.entries
      .filter((entry) => entry.packName === packName && entry.type === TIMELINE_EVENT_TYPE)
      .sort((a, b) => (b.lastUpdated || b.ts || 0) - (a.lastUpdated || a.ts || 0));
    const existingText = stored.length
      ? JSON.stringify(stored.slice(0, SCENE_DIGEST_LIMIT).map(sceneDigest), null, 2)
      : '[]';
    const outputMode = providerOutputMode(
      patchMode ? prompts.TEMPORAL_OUTPUT_MODE_PATCH : prompts.TEMPORAL_OUTPUT_MODE_FULL,
      apiType,
    );
    const prompt = withExistingScenes(
      fill(template, { context, schema }),
      existingText,
      outputMode,
    );

    const started = now();
    step(label, ...count);
    const { res, parsed } = await callJsonWithRepair(
      generate,
      prompt,
      opts,
      SCENE_REPAIR_HINT,
      () => step(`${label} · ${REPAIR_STEP}`, ...count),
    );
    if (!res.text) {
      throw new Error(`시간축 AI 응답없음 (${res.error || '알수없음'})`);
    }
    if (!parsed) {
      throw new Error(`시간축 JSON 파싱 실패 (응답 스니포: ${res.text.slice(0, 100)})`);
    }
    const patches = normalizeExtractItems(parsed).filter((item) => item.op === 'patch');
    const events = normalizeSceneCandidates(parsed, config.temporalMaxEventsPerPass || 5);
    return {
      count: patches.length + events.length,
      patches,
      events,
      api: apiLogOf(res),
      elapsedMs: now() - started,
      cost: res.cost || null,
    };
  }

  /** What tells the model who the user plays, or '' when the setting is off or the chat has no persona. */
  async function personaPrefixFor(config: Config, chatId: string): Promise<string> {
    if (!config.autoExtIncludePersona) {
      return '';
    }
    const persona = await chat.personaName(chatId);
    return persona
      ? `[User Persona: "${persona}"] All "user" role messages are from this character. Use "${persona}" as the character name, NOT "user".\n\n`
      : '';
  }

  /** The general pass's prompt for one stretch of chat. */
  function generalPrompt(
    config: Config,
    packName: string,
    context: string,
    topics: Record<string, boolean>,
    runScenes: boolean,
    personaPrefix: string,
  ): string {
    const apiType = config.autoExtApiType || 'key';
    const includeDb = config.autoExtIncludeDb;
    let entriesText = '[]';
    if (includeDb) {
      const existing = store.db.entries.filter((entry) => entry.packName === packName);
      if (existing.length) {
        entriesText = buildExistingLoreContext(existing, context, DIGEST_LIMIT, now());
      }
    }
    const template = activeTemplate(config);
    const outputMode = includeDb
      ? providerOutputMode(
          config.autoExtPatchMode ? prompts.OUTPUT_MODE_PATCH : prompts.OUTPUT_MODE_FULL,
          apiType,
        )
      : '';
    return (
      personaPrefix +
      fill(extractPromptTemplate(config, template, includeDb, apiType), {
        context,
        entries: entriesText,
        schema: buildExtractSchema(template),
        outputMode,
      }) +
      buildExtractionScope(topics) +
      (runScenes
        ? '\n\nRUNTIME COORDINATION: A dedicated scene-memory pass will run after this response. Do not output type="timeline_event" in this general pass.'
        : '')
    );
  }

  /** Stores what the passes returned in the pack, in one step that is taken back whole when part of it fails. */
  function commit(
    ctx: MergeContext,
    items: Array<ExtractItem>,
    patches: Array<PatchItem>,
    events: Array<AddItem>,
  ): { general: number; scenes: number } {
    let general = 0;
    let scenes = 0;
    if (!items.length && !patches.length && !events.length) {
      return { general, scenes };
    }
    const rollback = snapshotPackState(store, ctx.packName);
    try {
      if (store.db.packs.get(ctx.packName)) {
        createSnapshot(store.db, ctx.packName, '자동 병합 전 백업', 'auto', now());
      }
      if (items.length) {
        general = mergeExtractedData(ctx, items, { skipSnapshot: true });
      }
      patches.forEach((patch) => {
        scenes += applyTemporalPatchOp(ctx, patch);
      });
      if (events.length) {
        scenes += mergeExtractedData(ctx, events, { skipSnapshot: true });
      }
    } catch (error) {
      try {
        rollback();
      } catch (rollbackError) {
        throw new Error(`${errorMessage(error)} / 롤백 실패: ${errorMessage(rollbackError)}`);
      }
      throw error;
    }
    return { general, scenes };
  }

  async function extract(control: RunControl): Promise<ExtractReport | null> {
    const { ref, manual } = control;
    const config = store.settings.config;
    const chatKey = chatKeyOf(ref.chatId);
    const log = (item: Partial<ExtLogItem>) =>
      state.addExtLog(chatKey, {
        time: new Date(now()).toLocaleTimeString(),
        count: 0,
        msgs: 0,
        isManual: manual,
        ...item,
      });
    /**
     * Ends a run that was cut off. A stopped run writes nothing, since the store is being saved for
     * the last time. Either way the app's run stays due.
     */
    const endCutOff = (reason: string, item: Partial<ExtLogItem>): null => {
      if (control.signal.aborted) {
        if (manual) {
          throw new Error('로어 추출이 중단됨.');
        }
        return null;
      }
      log({ ...item, status: '중단됨', error: manual ? reason : `${reason} (${CUT_OFF_NOTE})` });
      if (manual) {
        throw new Error(`앱이 백그라운드로 전환되어 중단됨: ${reason}`);
      }
      warn(`Lore extraction was cut off in the background: ${reason}`);
      return null;
    };

    const missing = apiMissingReason(config, resolve, 'generate');
    if (missing) {
      settle(control);
      if (manual) {
        throw new Error(missing);
      }
      log({ status: '건너뜀', error: missing });
      return null;
    }

    // Two messages a turn. The newest `scanOffset` turns are left for a later run, when the scene they belong to is over.
    const scanRange = manual
      ? config.manualExtScanRange || config.autoExtScanRange || 6
      : config.autoExtScanRange || 6;
    const scanOffset = manual ? config.manualExtOffset : config.autoExtOffset;
    const fetchCount = 2 * (scanRange + scanOffset);
    step('대화 불러오는 중');
    let messages = await chat.fetchLogs(ref.chatId, fetchCount > 0 ? fetchCount : 20).then(
      (logs) => ({ logs, why: '' }),
      (error: unknown) => ({ logs: [], why: errorMessage(error) }),
    );
    if (!messages.logs.length) {
      const message = `대화 기록 없음${messages.why ? `: ${messages.why}` : ''}.`;
      if (messages.why && cutOff(control)) {
        return endCutOff(message, {});
      }
      settle(control);
      if (manual) {
        throw new Error(message);
      }
      log({ status: '실패', error: message });
      return null;
    }
    const offsetCount = 2 * scanOffset;
    if (offsetCount > 0 && messages.logs.length > offsetCount) {
      messages = { logs: messages.logs.slice(0, messages.logs.length - offsetCount), why: '' };
    }
    const msgs = messages.logs.length;
    const context = messages.logs
      .map((message) => `${message.role}: ${message.content}`)
      .join('\n');

    const apiType = config.autoExtApiType || 'key';
    const topics = normalizeExtractTopics(
      manual ? config.manualExtractTopics : config.autoExtractTopics,
    );
    const packNow = followPack(
      chatKey,
      await state.autoExtPack(chatKey, () => chat.title(ref.chatId)),
    );

    const personaPrefix = await personaPrefixFor(config, ref.chatId);
    const runScenes =
      topics.majorScenes &&
      config.temporalExtractEnabled &&
      (manual || config.temporalExtractAutoEnabled);
    const prompt = generalPrompt(config, packNow(), context, topics, runScenes, personaPrefix);
    const opts = buildGenerationOpts(
      config,
      { timeoutMs: timeoutFor(apiType), signal: control.signal },
      { feature: 'autoExtract', chatKey },
    );

    let api: ExtLogItem['api'] = null;
    let elapsedMs = 0;
    let cost: CallCost | null = null;
    // The model calls are the slow steps, so they are counted.
    const generalLabel = runScenes ? '대화 분석 중 (1/2)' : '대화 분석 중';
    try {
      const started = now();
      step(generalLabel);
      const { res, parsed } = await callJsonWithRepair(generate, prompt, opts, REPAIR_HINT, () =>
        step(`${generalLabel} · ${REPAIR_STEP}`),
      );
      elapsedMs = now() - started;
      cost = res.cost || null;
      api = apiLogOf(res);
      if (!res.text) {
        throw new Error(`AI 응답없음 (${res.error || '알수없음'})`);
      }
      if (!parsed) {
        throw new Error(`JSON 파싱 실패 (응답 스니포: ${res.text.slice(0, 100)})`);
      }
      const items = normalizeExtractItems(parsed);
      const sceneOpts = buildGenerationOpts(
        config,
        { timeoutMs: timeoutFor(apiType), signal: control.signal },
        { feature: 'temporalExtract', chatKey },
      );
      const scenes = runScenes
        ? await collectScenes(config, packNow(), context, '중요 장면 분석 중 (2/2)', sceneOpts)
        : null;
      if (control.signal.aborted) {
        throw new Error('aborted');
      }

      // Both answers are in hand, so the pack changes in one step, with nothing awaited in between.
      const { general, scenes: sceneCount } = commit(
        { store, state, chatKey, packName: packNow(), now },
        items,
        scenes ? scenes.patches : [],
        scenes ? scenes.events : [],
      );

      log({
        count: general,
        msgs,
        status: items.length ? (general > 0 ? '성공' : '변경 없음') : '추출 내용 없음',
        api,
        model: opts.model,
        elapsedMs,
        cost,
      });
      if (scenes) {
        log({
          count: sceneCount,
          msgs,
          status: sceneCount > 0 ? '중요 장면 정리 성공' : '중요 장면 변경 없음',
          api: scenes.api,
          model: opts.model,
          elapsedMs: scenes.elapsedMs,
          cost: scenes.cost,
        });
      }
      // The lore is stored, so the run is done even if embedding it is cut off.
      settle(control);

      let embedNote = '';
      if (general + sceneCount > 0 && config.embeddingEnabled && config.autoEmbedOnExtract) {
        step('검색 준비 중');
        try {
          const embedOpts = buildEmbeddingOpts(config, resolve, {}, { feature: 'embed', chatKey });
          const embedded = await embeddings.embedPack(packNow(), embedOpts, (done, total) => {
            if (total) {
              step(`검색 준비 중 ${done}/${total}`, done, total);
            }
          });
          embedNote = ` (검색 준비 ${embedded}개 완료)`;
        } catch (error) {
          // The lore is stored; it is searched by trigger until its vectors can be made.
          warn(`Cannot embed the extracted lore: ${errorMessage(error)}`);
          embedNote = ' (검색 준비 실패)';
        }
      }
      const message = `${general > 0 ? `${general}개 로어 추출 및 병합됨` : '새로운 일반 로어 없음'}${runScenes ? ` / 중요 장면 ${sceneCount}개` : ''}${embedNote}.`;
      return { general, scenes: runScenes ? sceneCount : null, message };
    } catch (error) {
      if (cutOff(control)) {
        return endCutOff(errorMessage(error), { msgs, api, model: opts.model, elapsedMs, cost });
      }
      settle(control);
      log({
        msgs,
        status: '실패',
        error: errorMessage(error),
        api,
        model: opts.model,
        elapsedMs,
        cost,
      });
      if (manual) {
        throw error;
      }
      warn(`Lore extraction failed: ${errorMessage(error)}`);
      return null;
    }
  }

  async function run(ref: ChatRef, manual = false): Promise<ExtractReport | null> {
    if (manual) {
      if (worker.state === 'running') {
        throw new Error(BUSY);
      }
    } else {
      if (stopped) {
        return null;
      }
      due.add(ref);
      if (worker.state !== 'idle') {
        queue.set(ref.chatId, ref);
        return null;
      }
    }
    const control = begin(ref, manual, '로어 추출 중');
    try {
      return await extract(control);
    } catch (error) {
      if (manual) {
        throw error;
      }
      // Whatever went wrong before the model was asked: a turn's extraction must not break the chat.
      if (!cutOff(control)) {
        settle(control);
      }
      warn(`Lore extraction failed: ${errorMessage(error)}`);
      return null;
    } finally {
      // A run the background cut off, when the app is back already, goes again at once. A cancelled one waits for `resume`.
      const again =
        !manual && foreground && cutOff(control) === 'background' && due.has(ref.chatId);
      end(control, again ? ref : null);
    }
  }

  const retryJobs = () => store.values.get<Partial<Record<string, BatchRetryJob>>>(BATCH_JOBS, {});
  function retryJob(chatKey: string): BatchRetryJob | null {
    const job = retryJobs()[chatKey];
    return job?.failedBatchIndexes.length ? cloneJson(job) : null;
  }
  function saveRetryJob(chatKey: string, job: BatchRetryJob | null): void {
    const { [chatKey]: _old, ...jobs } = retryJobs();
    store.values.set(
      BATCH_JOBS,
      job ? { ...jobs, [chatKey]: { ...job, version: 1, chatKey, updatedAt: now() } } : jobs,
    );
  }

  async function extractAll(
    ref: ChatRef,
    options: BatchOptions,
    control: RunControl,
  ): Promise<BatchReport> {
    const config = store.settings.config;
    const chatKey = chatKeyOf(ref.chatId);
    const turnsPerBatch = Math.max(1, options.turnsPerBatch || 50);
    const overlap = Math.max(0, options.overlap ?? 5);
    const maxAttempts = Math.max(1, options.maxAttempts || 3);
    const retrying = !!options.onlyBatchIndexes;
    const stopIfCutOff = () => {
      if (control.signal.aborted) {
        throw new AbortError('로어 추출이 중단됨.');
      }
    };
    const missing = apiMissingReason(config, resolve, 'generate');
    if (missing) {
      throw new Error(missing);
    }

    step('전체 대화 가져오는 중');
    const all = await chat.fetchLogs(ref.chatId, 99_999);
    if (!all.length) {
      throw new Error('대화 기록 없음');
    }
    const batches = splitBatches(all, turnsPerBatch, overlap);
    const inRange = (index: number) =>
      Number.isInteger(index) && index >= 1 && index <= batches.length;
    const selected = new Set(
      options.onlyBatchIndexes
        ? options.onlyBatchIndexes.filter(inRange)
        : batches.map((_, index) => index + 1),
    );
    if (!selected.size) {
      throw new Error('다시 시도할 대화 구간이 없음');
    }

    // A retry of some stretches leaves the others of the earlier run's failures to retry.
    const unresolved = new Set(retrying ? retryJob(chatKey)?.failedBatchIndexes : []);
    const report: BatchReport = {
      totalBatches: batches.length,
      attemptedBatches: selected.size,
      totalMsgs: all.length,
      ok: 0,
      failed: 0,
      empty: 0,
      entriesAdded: 0,
      failedBatchIndexes: [],
      batchResults: [],
    };
    const total = { usd: 0, known: false, hasUnknown: false, estimated: false };
    const addCost = (cost: CallCost | null | undefined) => {
      if (!cost) {
        return;
      }
      if (cost.usd != null) {
        total.usd += cost.usd;
        total.known = true;
      } else {
        total.hasUnknown = true;
      }
      if (cost.estimated) {
        total.estimated = true;
      }
    };
    const started = now();
    const apiType = config.autoExtApiType || 'key';
    const topics = normalizeExtractTopics(config.manualExtractTopics);
    const runScenes =
      topics.majorScenes && config.temporalExtractEnabled && config.temporalExtractBatchEnabled;
    const packNow = followPack(
      chatKey,
      await state.autoExtPack(chatKey, () => chat.title(ref.chatId)),
    );
    const personaPrefix = await personaPrefixFor(config, ref.chatId).catch(() => '');
    const opts = buildGenerationOpts(
      config,
      { maxRetries: 0, timeoutMs: batchTimeoutFor(apiType), signal: control.signal },
      { feature: retrying ? 'batchExtractRetry' : 'batchExtract', chatKey },
    );
    const log = (item: Partial<ExtLogItem>) =>
      state.addExtLog(chatKey, {
        time: new Date(now()).toLocaleTimeString(),
        count: 0,
        msgs: 0,
        isManual: true,
        model: opts.model,
        ...item,
      });

    /** Tries a model call up to `maxAttempts` times, waiting longer before each new try. */
    async function attempt<T>(
      call: () => Promise<T>,
    ): Promise<{ value: T; attempts: number } | { value: null; attempts: number; error: string }> {
      let attempts = 0;
      const backoffMs = deps.backoffMs ?? 1000;
      try {
        const value = await pRetry(
          () => {
            attempts++;
            stopIfCutOff();
            return call();
          },
          {
            retries: maxAttempts - 1,
            minTimeout: backoffMs,
            maxTimeout: 8 * backoffMs,
            randomize: true,
            shouldRetry: ({ error }) => error.name !== 'AbortError',
          },
        );
        return { value, attempts };
      } catch (error) {
        stopIfCutOff();
        return { value: null, attempts, error: errorMessage(error) };
      }
    }

    const items: Array<ExtractItem> = [];
    const patches: Array<PatchItem> = [];
    const events: Array<AddItem> = [];
    for (let index = 1; index <= batches.length; index++) {
      if (!selected.has(index)) {
        continue;
      }
      const messages = batches[index - 1];
      const label = `대화 구간 ${index}/${batches.length}`;
      const context = messages.map((message) => `${message.role}: ${message.content}`).join('\n');
      const fail = (
        status: BatchResult['status'],
        what: string,
        attempts: number,
        error: string,
      ) => {
        unresolved.add(index);
        report.batchResults.push({ batch: index, status, attempts, error });
        log({
          msgs: messages.length,
          status: `전체 추출 구간 ${index}/${batches.length} ${what}`,
          error,
        });
      };

      const prompt = generalPrompt(config, packNow(), context, topics, runScenes, personaPrefix);
      const general = await attempt(async () => {
        step(`${label} 분석 중`, index - 1, batches.length);
        const { res, parsed } = await callJsonWithRepair(generate, prompt, opts, BATCH_REPAIR_HINT);
        addCost(res.cost);
        if (!res.text) {
          throw new Error(`API 응답 없음 (${res.error || '알 수 없음'})`);
        }
        if (!parsed) {
          throw new Error(`JSON 파싱 실패: ${res.text.slice(0, 160)}`);
        }
        return normalizeExtractItems(parsed);
      });
      if (!general.value) {
        fail('failed', '실패', general.attempts, 'error' in general ? general.error : '');
        continue;
      }

      let scenes: SceneResult | null = null;
      if (runScenes) {
        const tried = await attempt(async () => {
          const result = await collectScenes(
            config,
            packNow(),
            context,
            `${label} 중요 장면 분석 중`,
            opts,
            [index - 1, batches.length],
          );
          addCost(result.cost);
          return result;
        });
        if (!tried.value) {
          fail(
            'temporal_failed',
            '중요 장면 실패',
            tried.attempts,
            'error' in tried ? tried.error : '',
          );
          continue;
        }
        scenes = tried.value;
      }

      const found = general.value.length + (scenes ? scenes.count : 0);
      items.push(...general.value);
      if (scenes) {
        patches.push(...scenes.patches);
        events.push(...scenes.events);
      }
      unresolved.delete(index);
      if (found) {
        report.ok++;
      } else {
        report.empty++;
      }
      report.batchResults.push({
        batch: index,
        status: found ? 'ok' : 'empty',
        attempts: general.attempts,
        entries: found,
      });
    }

    stopIfCutOff();
    // Every answer is in hand, so the pack changes in one step, with nothing awaited in between.
    const stored = commit(
      { store, state, chatKey, packName: packNow(), now },
      items,
      patches,
      events,
    );
    report.entriesAdded = stored.general + stored.scenes;

    report.failedBatchIndexes = Array.from(unresolved)
      .filter(inRange)
      .sort((a, b) => a - b);
    report.failed = report.failedBatchIndexes.length;
    saveRetryJob(
      chatKey,
      report.failed
        ? {
            turnsPerBatch,
            overlap,
            maxAttempts,
            totalBatches: batches.length,
            totalMsgs: all.length,
            failedBatchIndexes: report.failedBatchIndexes,
            batchErrors: report.batchResults
              .filter((result) => result.status === 'failed' || result.status === 'temporal_failed')
              .map((result) => ({ batch: result.batch, error: result.error || '' })),
            lastEntriesAdded: report.entriesAdded,
          }
        : null,
    );
    log({
      count: report.entriesAdded,
      msgs: all.length,
      status: report.failed
        ? `전체 추출 일부 완료 (성공 ${report.ok + report.empty} / 다시 시도 ${report.failed})`
        : `전체 추출 완료 (${batches.length}개 구간)`,
      elapsedMs: now() - started,
      cost: {
        usd: total.known ? total.usd : null,
        estimated: total.estimated,
        hasUnknown: total.hasUnknown,
        isBatchAggregate: true,
      },
    });

    // The lore is stored; it is searched by trigger until its vectors can be made.
    if (report.entriesAdded > 0 && config.embeddingEnabled && config.autoEmbedOnExtract) {
      step('검색 준비 중');
      try {
        const embedOpts = buildEmbeddingOpts(
          config,
          resolve,
          { model: config.embeddingModel || 'gemini-embedding-001' },
          { feature: 'embed', chatKey },
        );
        await embeddings.embedPack(packNow(), embedOpts, (done, total) => {
          if (total) {
            step(`검색 준비 중 ${done}/${total}`);
          }
        });
        report.embedded = true;
      } catch (error) {
        report.embedError = errorMessage(error);
      }
    }
    return report;
  }

  async function runBatch(ref: ChatRef, options: BatchOptions = {}): Promise<BatchReport> {
    if (worker.state === 'running') {
      throw new Error(BUSY);
    }
    const control = begin(ref, true, '전체 대화 로어 추출 중');
    try {
      return await extractAll(ref, options, control);
    } finally {
      end(control, null);
    }
  }

  function resume(chatId?: string): void {
    if (stopped) {
      return;
    }
    const runs = due.all();
    // Turning automatic extraction off cancels what it left due.
    if (!store.settings.config.autoExtEnabled) {
      if (runs.length) {
        due.clear();
      }
      return;
    }
    runs
      .filter((ref) => (!chatId || ref.chatId === chatId) && ref.chatId !== running()?.ref.chatId)
      .forEach((ref) => void run(ref));
  }

  return {
    run,
    runBatch,
    retryJob,
    progress: () => running()?.progress ?? null,
    setActive(isActive) {
      foreground = isActive;
      const control = running();
      if (!isActive && control) {
        control.backgrounded = true;
      }
      if (isActive) {
        resume();
      }
    },
    resume,
    cancel(chatId) {
      queue.delete(chatId);
      const control = running();
      if (control?.ref.chatId === chatId) {
        control.abort();
      }
    },
    stop() {
      stopped = true;
      queue.clear();
      if (worker.state === 'delayed') {
        worker = { state: 'idle' };
      }
      running()?.abort();
    },
  };
}
