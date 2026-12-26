// The injection pipeline: given the message the user is sending, find the lore that matters now
// and offer a lore block to go with it. Follows the userscript's inject (injecter-5.js)
// step for step; each early return logs why nothing was injected.
import type { Ai } from '../../../ai/src/api.ts';
import { buildTemporalRecallBlock, eventIdOf, planInjectionBudget } from '../core/format.ts';
import type { InjectionPlan, TemporalRecallBlock } from '../core/format.ts';
import {
  buildHonorificMatrix,
  deriveAiMemoryTurns,
  detectActiveCharacters,
  extractSceneKeywords,
  formatHonorificMatrix,
  formatSceneTag,
  formatTemporalHints,
  isTimelineEvent,
  resolveTemporalRecall,
} from '../core/memory.ts';
import { hybridSearch, prepareTriggerScan, smartRerank, triggerScan } from '../core/search.ts';
import type { ScanMemo, Scored, SearchConfig } from '../core/search.ts';
import { CORE_DEFAULTS, MAX_INPUT_CHARS } from '../defaults.ts';
import type { Config } from '../defaults.ts';
import { buildEmbeddingOpts } from '../providers/embed.ts';
import type { EmbeddingOpts, EmbedTexts } from '../providers/embed.ts';
import { buildGenerationOpts, featureModel } from '../providers/generate.ts';
import type { Generate } from '../providers/generate.ts';
import { parseJsonLoose } from '../providers/json.ts';
import type { Store } from '../store/store.ts';
import { chatKeyOf } from '../types.ts';
import type { ChatMessage, ChatRef, InjLogItem, LoreEntry, TemporalDecision } from '../types.ts';
import type { RawChatMessage } from '../../../lib/crack-chat.ts';
import * as prompts from '../upstream/prompts.ts';
import { charLen, cloneJson, fill } from '../util.ts';
import { errorMessage, isRecord } from '../../../lib/util.ts';
import type { ChatState } from './chat-state.ts';
import { stripLoreContext } from './cleanup.ts';
import type { Cleanup } from './cleanup.ts';
import type { ChatHistory } from './history.ts';

export interface InjectorDeps {
  store: Store;
  state: ChatState;
  history: ChatHistory;
  embedTexts: EmbedTexts;
  generate: Generate;
  /** Which of the ai plugin's connections a stored choice stands for now, or why none. */
  resolve: Ai['resolve'];
  cleanup: Cleanup;
  /** Starts lorebook extraction for the chat; called when a turn is due for it. */
  runAutoExtract(chat: ChatRef): void;
  warn: (message: string) => void;
  /** Shows what the injector is waiting on, or clears it with null. */
  status?: (text: string | null) => void;
  now?: () => number;
}

/** The lore block a send would add to its message. */
export interface LoreBlock {
  /** The block with its wrapper, as it goes next to the message. */
  text: string;
  /** The names of the entries in it. */
  names: Array<string>;
  /** The block went out: records its mentions and cooldowns and logs it, once. */
  record(): void;
}

/**
 * The best block for a send at most `room` long, in UTF-16 units, or null when nothing is added,
 * which is logged once with the reason. Chooses again for another `room` without searching again.
 */
export type LoreFit = (room: number) => LoreBlock | null;

export interface Injector {
  /**
   * Counts the send as a turn and searches the lore for it. `prevMessageId` is the newest message
   * the send follows, when Crack names it. Resolves to what the search offers the
   * message, for whoever puts the message together to ask with the room it has.
   */
  propose: (chat: ChatRef, userInput: string, prevMessageId?: string) => Promise<LoreFit>;
  /**
   * Works out in the background what the chat's next send would otherwise work out while the user
   * waits, from the log `history` read ahead for it. Call it after a refresh; resolves when done.
   */
  prepare: (chat: ChatRef) => Promise<void>;
}

/** How many of the newest messages a send searches, scene notes and all. */
export function historyCount(config: Config): number {
  return Math.max(48, 3 * (config.scanRange || 6));
}

/** How long a send waits for its query's embedding before searching without it. */
const QUERY_EMBEDDING_TIMEOUT_MS = 4000;
/** Query embeddings kept, so a message sent again is not embedded again. */
const MAX_QUERY_VECTORS = 8;
/** How many entries `prepare` goes through before it lets the app run again. */
const PREPARE_SLICE = 50;

/** Milliseconds each step of a send waited, for the injection log. */
interface Timings {
  history?: number;
  /** The log came from the read made after the last reply. */
  historyCached?: boolean;
  embedding?: number;
  judge?: number;
  rerank?: number;
  total?: number;
}

/** The judge's decision, or why there is none (`fallback`), in which case the search order stands. */
interface JudgeDecision extends TemporalDecision {
  error?: string;
  fallback?: boolean;
  query?: Record<string, unknown>;
  reason?: string;
}

const JUDGE_MODES = new Set(['none', 'compact_timeline', 'specific_event', 'unresolved_hook']);

/** The decision in a judge's reply, which is a model's text: every field is checked here, and nowhere after. */
function readJudgeReply(reply: string, validIds: Set<string>): JudgeDecision {
  const parsed = parseJsonLoose(reply);
  if (!isRecord(parsed)) {
    return { error: 'invalid_json', fallback: true };
  }
  const text = (value: unknown) => (typeof value === 'string' ? value : '');
  const mode = JUDGE_MODES.has(text(parsed.mode))
    ? text(parsed.mode)
    : parsed.recall
      ? 'compact_timeline'
      : 'none';
  return {
    recall: !!parsed.recall && mode !== 'none',
    mode,
    wantedDepth:
      text(parsed.wantedDepth) ||
      (mode === 'specific_event' ? 'detail' : mode === 'none' ? 'none' : 'compact'),
    maxChars: Math.max(0, Math.min(600, Number(parsed.maxChars) || 0)),
    eventIds: (Array.isArray(parsed.eventIds) ? parsed.eventIds : [])
      .map((id) => (typeof id === 'number' ? String(id) : text(id)))
      .filter((id) => validIds.has(id))
      .slice(0, 3),
    query: isRecord(parsed.query) ? parsed.query : {},
    reason: text(parsed.reason).slice(0, 160),
  };
}

/** The past events an injection reminds the model of, and where the choice came from. */
interface TemporalPlan extends TemporalRecallBlock {
  entryIds: Array<string>;
  source: 'none' | 'judge' | 'deterministic';
}

const NO_TEMPORAL_PLAN: TemporalPlan = {
  text: '',
  entries: [],
  entryIds: [],
  eventIds: [],
  usedChars: 0,
  mode: 'none',
  level: 'none',
  source: 'none',
  compressionActions: [],
  droppedEventIds: [],
};

/** A send in progress: the turn it counts as, and the lore it may draw on. */
interface Send {
  ref: ChatRef;
  chatKey: string;
  config: Config;
  turn: number;
  userInput: string;
  prevMessageId?: string;
  startedAt: number;
  timings: Timings;
  activePacks: Array<string>;
  /**
   * Copies of the chat's enabled entries, taken before the first await: `db.entries.update` changes
   * live rows, so an edit or another send finishing meanwhile would otherwise change this one's lore.
   */
  entries: Array<LoreEntry>;
}

/** The rows a send may inject, best first, and what ranking learned on the way. */
interface Ranked {
  recentMsgs: Array<ChatMessage>;
  scored: Array<Scored>;
  activeNames: Array<string>;
  judgeDecision: JudgeDecision | null;
}

/** The notes about the scene that go in with the lore. */
interface SceneNotes {
  honorifics: string;
  sceneTag: string;
}

/** Lore chosen for the budget: what the injection and the log are built from. */
interface Selection {
  ranked: Ranked;
  notes: SceneNotes;
  temporalPlan: TemporalPlan;
}

/**
 * How a send ends, and so what it records. `staleCooldowns` are cooldowns from a later turn, which
 * the send forgets whatever it adds.
 */
type Outcome =
  /** Nothing to add: injection off, no lore, all of it on cooldown, no candidates, or no room. `why` is the log entry. */
  | { kind: 'unchanged'; staleCooldowns: Array<number>; why: Partial<InjLogItem> }
  /** The budget cancelled the chosen lore. */
  | {
      kind: 'cancelled';
      staleCooldowns: Array<number>;
      selection: Selection;
      why: Partial<InjLogItem>;
    }
  | { kind: 'injected'; staleCooldowns: Array<number>; selection: Selection; plan: InjectionPlan };

function searchConfigFor(
  config: Config,
  turn: number,
  recentMsgs: Array<ChatMessage>,
): SearchConfig {
  return {
    turnCounter: turn,
    scanRange: config.scanRange || 6,
    scanOffset: config.scanOffset,
    strictMatch: config.strictMatch,
    similarityMatch: config.similarityMatch,
    embeddingEnabled: config.embeddingEnabled,
    embeddingWeight: config.embeddingWeight || 0.4,
    decayEnabled: config.decayEnabled,
    decayHalfLife: config.decayHalfLife,
    temporalGraphEnabled: config.temporalGraphEnabled,
    temporalWeight: config.temporalWeight,
    activeEntityWeight: config.activeEntityWeight,
    relationshipGraphWeight: config.relationshipGraphWeight,
    unresolvedWeight: config.unresolvedWeight,
    maintenanceWeight: config.maintenanceWeight,
    periodicRecallEnabled: config.periodicRecallEnabled,
    timelineRetrievalEnabled: config.timelineRetrievalEnabled,
    timelineRecallWeight: config.timelineRecallWeight,
    timelineNoCuePenalty: config.timelineNoCuePenalty,
    timelineRecallPoolLimit: config.timelineRecallPoolLimit || 12,
    aiMemoryTurns: deriveAiMemoryTurns(recentMsgs, config),
    activeCharDetection: config.activeCharDetection,
    activeCharBoost: config.activeCharBoostEnabled ? CORE_DEFAULTS.activeCharBoost : 1,
    inactiveCharPenalty: config.activeCharBoostEnabled ? CORE_DEFAULTS.inactiveCharPenalty : 1,
  };
}

function summaryOf(entry: LoreEntry): string {
  const summary = entry.summary;
  if (typeof summary === 'object') {
    return summary.compact || summary.full || summary.micro || '';
  }
  return summary || entry.inject?.compact || entry.name;
}

/**
 * The chat log as a send searches it. Earlier user messages keep their lore blocks until cleanup
 * removes them. That lore is not what the chat said, and searching it would bring the same entries
 * back every turn.
 */
const searchable = (messages: Array<RawChatMessage>): Array<ChatMessage> =>
  messages.map((message) => ({ role: message.role, message: stripLoreContext(message.content) }));

export function createInjector(deps: InjectorDeps): Injector {
  const { store, state, history, embedTexts, generate, cleanup, warn } = deps;
  const { db, settings } = store;
  const now = deps.now || (() => Date.now());
  const status = deps.status || (() => {});
  /** How many sends are waiting for a rerank. The status shows while any is. */
  let reranking = 0;
  /** Query embeddings by model and text, the newest last. */
  const queryVectors = new Map<string, Array<number>>();
  /** Fuzzy trigger scores in windows of recent messages, which `prepare` fills before a send needs them. */
  const scanMemo: ScanMemo = new Map();

  /** Runs `step` and records how long it took under `name`. */
  async function timed<T>(
    send: Send,
    name: 'history' | 'embedding' | 'judge' | 'rerank',
    step: () => Promise<T>,
  ): Promise<T> {
    const started = now();
    try {
      return await step();
    } finally {
      send.timings[name] = now() - started;
    }
  }

  /** Asks a model whether the user is recalling past events, and which. Null when off or nothing to judge. */
  async function judgeTemporalRecall(
    userInput: string,
    recentMsgs: Array<ChatMessage>,
    scored: Array<Scored>,
    config: Config,
    chatKey: string,
  ): Promise<JudgeDecision | null> {
    if (!config.temporalRecallJudgeEnabled) {
      return null;
    }
    const candidates = scored
      .filter((row) => isTimelineEvent(row.entry))
      .slice(0, Math.max(1, config.temporalRecallJudgeCandidateLimit || 6))
      .map((row) => {
        const entry = row.entry;
        return {
          id: eventIdOf(entry),
          name: entry.name || entry.title || '',
          anchor: entry.when?.anchor || entry.relativeTimeHint || entry.timeline?.sceneLabel || '',
          participants: (entry.participants || []).slice(0, 6),
          location: entry.location || '',
          actions: (entry.actions || []).slice(0, 6),
          hooks: (entry.hooks || []).slice(0, 4),
          summary: summaryOf(entry).slice(0, 220),
          score: Number(row.score.toFixed(3)),
          recall: row.temporalRecall?.score || row.components?.timelineRecall || 0,
        };
      });
    if (!candidates.length) {
      return null;
    }
    const template =
      config.temporalRecallJudgePrompt || prompts.DEFAULT_TEMPORAL_RECALL_JUDGE_PROMPT;
    if (!template) {
      return null;
    }
    const recentText = recentMsgs
      .slice(-4)
      .map((m) => `${m.role}: ${m.message.slice(0, 180)}`)
      .join('\n');
    const prompt = fill(template, {
      schema:
        config.temporalRecallJudgeSchema || prompts.DEFAULT_TEMPORAL_RECALL_JUDGE_SCHEMA || '{}',
      context: `${recentText}\nuser: ${userInput.slice(0, 500)}`.trim(),
      candidates: JSON.stringify(candidates, null, 2),
    });

    const timeoutMs = Math.max(0, config.temporalRecallJudgeTimeoutMs);
    const abort = new AbortController();
    let timer: ReturnType<typeof setTimeout> | undefined;
    try {
      const call = generate(
        prompt,
        buildGenerationOpts(
          config,
          {
            model: featureModel(config, 'temporalRecallJudgeModel', 'gemini-3.1-flash-lite'),
            responseMimeType: 'application/json',
            maxRetries: 1,
            skipGenerationQueue: true,
            timeoutMs: Math.max(8000, timeoutMs + 2000),
            signal: abort.signal,
          },
          { feature: 'judge', chatKey },
        ),
      );
      // The send is waiting on this, so give up at the configured time whatever the request is doing.
      const timeout = new Promise<never>((_, reject) => {
        if (timeoutMs > 0) {
          timer = setTimeout(() => {
            abort.abort();
            reject(new Error('temporal_judge_timeout'));
          }, timeoutMs);
        }
      });
      const result = await Promise.race([call, timeout]);
      if (!result.text) {
        return { error: result.error || 'empty_response', fallback: true };
      }
      return readJudgeReply(result.text, new Set(candidates.map((candidate) => candidate.id)));
    } catch (error) {
      warn(`Temporal recall judge failed, using the search order: ${errorMessage(error)}`);
      return { error: errorMessage(error), fallback: true };
    } finally {
      clearTimeout(timer);
    }
  }

  function applyJudge(scored: Array<Scored>, decision: JudgeDecision): Array<Scored> {
    const selected = new Set(decision.eventIds);
    scored.forEach((row) => {
      if (!isTimelineEvent(row.entry)) {
        return;
      }
      const recalled = !!(row.components?.timelineRecall || row.temporalRecall);
      row.temporalJudge = decision;
      if (!decision.recall) {
        if (recalled) {
          row.score *= 0.55;
        }
      } else if (selected.has(eventIdOf(row.entry))) {
        row.score *=
          decision.mode === 'specific_event'
            ? 1.45
            : decision.mode === 'unresolved_hook'
              ? 1.25
              : 1.18;
      } else if (selected.size > 0 && recalled) {
        row.score *= 0.85;
      }
    });
    return scored.sort((a, b) => b.score - a.score);
  }

  /** Chooses the past events to remind the model of, and formats them within their own budget. */
  function planTemporalInjection(
    scored: Array<Scored>,
    decision: JudgeDecision | null,
    config: Config,
    currentTurn: number,
  ): TemporalPlan {
    if (!config.temporalInjectionEnabled) {
      return NO_TEMPORAL_PLAN;
    }
    const rows = scored.filter((row) => isTimelineEvent(row.entry));
    if (!rows.length) {
      return NO_TEMPORAL_PLAN;
    }
    const judged =
      decision && !decision.error && !decision.fallback && decision.recall ? decision : null;
    const selected = new Set(judged?.eventIds);
    const recallScore = (row: Scored) => row.components?.timelineRecall || 0;
    const hasSignal = (row: Scored) =>
      selected.has(eventIdOf(row.entry)) || !!row.temporalRecall || recallScore(row) > 0;
    const explicitMax = Math.max(1, config.temporalRecallExplicitMaxEvents || 3);
    const naturalMax = Math.max(1, config.temporalRecallMaxEvents || 2);
    const picked = selected.size
      ? rows.filter((row) => selected.has(eventIdOf(row.entry))).slice(0, explicitMax)
      : judged
        ? rows.filter(hasSignal).slice(0, explicitMax)
        : rows
            .filter((row) => hasSignal(row) && (row.temporalRecall || recallScore(row) >= 0.12))
            .slice(0, naturalMax);
    if (!picked.length) {
      return NO_TEMPORAL_PLAN;
    }
    const mode = judged?.mode || 'compact_timeline';
    const depth = judged?.wantedDepth || 'compact';
    const budget = judged
      ? Math.max(120, Math.min(650, judged.maxChars || config.temporalRecallChars || 450))
      : Math.max(
          80,
          Math.min(config.temporalRecallChars || 450, config.temporalRecallNaturalChars || 260),
        );
    const block = buildTemporalRecallBlock(
      // The formatter ranks judged events by the decision on the entry.
      picked.map((row) =>
        row.temporalJudge ? { ...row.entry, _temporalJudge: row.temporalJudge } : row.entry,
      ),
      {
        decision: judged || { mode, wantedDepth: depth, maxChars: budget },
        mode,
        depth,
        budget,
        maxEvents: judged ? explicitMax : naturalMax,
        currentTurn,
        compressionEnabled: config.temporalCompressionEnabled,
        minCompressedChars: config.temporalCompressionMinChars || 40,
      },
    );
    if (!block.text) {
      return NO_TEMPORAL_PLAN;
    }
    return {
      ...block,
      entryIds: block.entries.map(eventIdOf),
      source: judged ? 'judge' : 'deterministic',
    };
  }

  /** Adds an entry to the chat's injection log, for this send's turn. */
  function log(send: Send, item: Partial<InjLogItem>): void {
    const timings = { ...send.timings, total: now() - send.startedAt };
    state.addInjLog(send.chatKey, {
      time: new Date(now()).toLocaleTimeString(),
      turn: send.turn,
      matched: [],
      count: 0,
      ...item,
      timings,
    });
  }

  /** Counts the turn and starts what every send starts, then copies the lore this send may draw on. */
  function begin(
    ref: ChatRef,
    userInput: string,
    prevMessageId: string | undefined,
  ): { send: Send; skip?: Partial<InjLogItem> } {
    const startedAt = now();
    const chatKey = chatKeyOf(ref.chatId);
    const config = settings.config;
    const turn = state.incrementTurn(chatKey);
    cleanup.schedule(ref, 2500);
    const activePacks = state.activePacks(chatKey);
    // Extraction is checked before the injection switch, so the lorebook keeps growing with injection off.
    const extractHere = !config.autoOnlyWithPacks || activePacks.length > 0;
    if (config.autoExtEnabled && extractHere && turn > 0 && turn % config.autoExtTurns === 0) {
      setTimeout(() => deps.runAutoExtract(ref), 100);
    }

    const send: Send = {
      ref,
      chatKey,
      config,
      turn,
      userInput,
      prevMessageId,
      startedAt,
      timings: {},
      activePacks: [],
      entries: [],
    };
    if (!config.enabled) {
      return { send, skip: { note: '자동 삽입 꺼짐', reason: 'injection_disabled' } };
    }
    send.activePacks = activePacks;
    if (!send.activePacks.length) {
      return { send, skip: { note: '활성 로어팩 없음', reason: 'no_active_packs' } };
    }
    send.entries = cloneJson(enabledEntries(chatKey, activePacks));
    if (!send.entries.length) {
      return {
        send,
        skip: {
          note: '사용 가능한 로어 없음',
          reason: 'no_enabled_entries',
          activePacks: send.activePacks.slice(0, 8),
        },
      };
    }
    return { send };
  }

  /** The live rows of the entries a chat injects from. */
  function enabledEntries(chatKey: string, activePacks: Array<string>): Array<LoreEntry> {
    const disabled = new Set(state.disabledEntries(chatKey));
    return db.entries.filter(
      (entry) => activePacks.includes(entry.packName) && !disabled.has(entry.id),
    );
  }

  /**
   * Orders the copied lore for this send: search, the second recall pass, the judge, fixed boosts,
   * and the optional rerank.
   */
  async function rank(send: Send): Promise<Ranked> {
    const { config } = send;
    const recentMsgs: Array<ChatMessage> = await timed(send, 'history', () =>
      history.read(send.ref.chatId, send.prevMessageId),
    ).then(
      ({ messages, cached }) => {
        send.timings.historyCached = cached;
        return searchable(messages);
      },
      (error: unknown) => {
        warn(`Cannot read the chat log, searching the message alone: ${errorMessage(error)}`);
        return [];
      },
    );
    const { scored, activeNames, judgeDecision } = await search(send, recentMsgs);

    if (config.pendingPromiseBoost) {
      scored.forEach((row) => {
        if (row.entry.type === 'promise' && row.entry.detail?.status === 'pending') {
          row.score = Math.max(row.score, 0.3);
        }
      });
    }
    // An entry superseded by a newer arc of the same story line.
    scored.forEach((row) => {
      if (row.entry.rootId && !row.entry.isCurrentArc) {
        row.score *= 0.3;
      }
    });
    scored.sort((a, b) => b.score - a.score);

    return {
      recentMsgs,
      activeNames,
      judgeDecision,
      scored: config.rerankEnabled
        ? await timed(send, 'rerank', () => rerank(send, scored, recentMsgs))
        : scored,
    };
  }

  /** Hybrid search, the second recall pass and the judge; trigger words alone when any of them fails. */
  async function search(
    send: Send,
    recentMsgs: Array<ChatMessage>,
  ): Promise<Omit<Ranked, 'recentMsgs'>> {
    const { config, chatKey, turn, userInput, entries } = send;
    const searchConfig = searchConfigFor(config, turn, recentMsgs);
    let judgeDecision: JudgeDecision | null = null;
    try {
      const embeddingOpts = buildEmbeddingOpts(
        config,
        deps.resolve,
        {},
        { feature: 'embed', chatKey },
      );
      const result = await hybridSearch(userInput, recentMsgs, entries, searchConfig, {
        embedQuery: embeddingOpts.credential
          ? (text) => embedQuery(send, text, embeddingOpts)
          : undefined,
        embeddings: (ids) => {
          const wanted = new Set(ids);
          return db.embeddings.filter((row) => wanted.has(row.entryId));
        },
        lastMention: state.lastMentions(chatKey),
        scanMemo,
        warn,
      });
      let scored = addTemporalRecall(send, recentMsgs, result.scored, result.activeNames);
      if (config.temporalRecallJudgeEnabled) {
        judgeDecision = await timed(send, 'judge', () =>
          judgeTemporalRecall(userInput, recentMsgs, scored, config, chatKey),
        );
      }
      if (judgeDecision && !judgeDecision.fallback && !judgeDecision.error) {
        scored = applyJudge(scored, judgeDecision);
      }
      return { scored, activeNames: result.activeNames, judgeDecision };
    } catch (error) {
      warn(`Lore search failed, falling back to trigger words: ${errorMessage(error)}`);
      const scored = triggerScan(userInput, recentMsgs, entries, searchConfig, scanMemo).map(
        (hit): Scored => ({ entry: hit.entry, score: hit.triggerScore }),
      );
      return { scored, activeNames: detectActiveCharacters(recentMsgs, entries), judgeDecision };
    }
  }

  /**
   * The second recall pass: up to four past events the message or the last four messages point at,
   * added to the search rows or raising their scores. Separate from the search's own timeline recall,
   * as upstream's is: the two ask for different ranges and pools.
   */
  function addTemporalRecall(
    send: Send,
    recentMsgs: Array<ChatMessage>,
    scored: Array<Scored>,
    activeNames: Array<string>,
  ): Array<Scored> {
    if (!send.config.timelineRetrievalEnabled) {
      return scored;
    }
    const resolved = resolveTemporalRecall(send.userInput, recentMsgs, send.entries, {
      currentTurn: send.turn,
      activeNames,
      limit: 4,
    });
    if (!resolved.candidates.length || !(send.config.periodicRecallEnabled || resolved.hasCue)) {
      return scored;
    }
    const byId = new Map(scored.map((row) => [row.entry.id, row]));
    resolved.candidates.forEach((candidate) => {
      const existing = byId.get(candidate.entry.id);
      const triggers = candidate.matchedTriggers.join(',');
      if (!existing) {
        const row: Scored = {
          entry: candidate.entry,
          score: candidate.score * (resolved.hasCue ? 0.9 : 0.45),
          tScore: 0,
          eSim: 0,
          matchedTrigger: triggers,
          temporalRecall: candidate,
        };
        scored.push(row);
        byId.set(candidate.entry.id, row);
      } else if ((existing.components?.timelineRecall || 0) > 0) {
        // The search already counted this recall.
        existing.temporalRecall = existing.temporalRecall || candidate;
        if (!existing.matchedTrigger && triggers) {
          existing.matchedTrigger = triggers;
        }
      } else {
        existing.score += candidate.score * (resolved.hasCue ? 0.75 : 0.35);
        existing.temporalRecall = candidate;
      }
    });
    return scored.sort((a, b) => b.score - a.score);
  }

  /**
   * The query's vector. The send is waiting, so the query is embedded now, once, and given up on
   * after a few seconds, when the search goes on with trigger words alone.
   */
  async function embedQuery(send: Send, text: string, opts: EmbeddingOpts): Promise<Array<number>> {
    const key = `${opts.model}\n${text}`;
    const known = queryVectors.get(key);
    if (known) {
      return known;
    }
    const [vector] = await timed(send, 'embedding', () =>
      embedTexts([text], {
        ...opts,
        taskType: 'RETRIEVAL_QUERY',
        skipEmbeddingQueue: true,
        maxRetries: 0,
        timeoutMs: QUERY_EMBEDDING_TIMEOUT_MS,
      }),
    );
    queryVectors.set(key, vector);
    for (const oldest of queryVectors.keys()) {
      if (queryVectors.size <= MAX_QUERY_VECTORS) {
        break;
      }
      queryVectors.delete(oldest);
    }
    return vector;
  }

  /** Lets a model reorder the rows, keeping the order when it fails. The status shows while any send waits for one. */
  async function rerank(
    send: Send,
    scored: Array<Scored>,
    recentMsgs: Array<ChatMessage>,
  ): Promise<Array<Scored>> {
    reranking++;
    status('에리가 로어 재정렬 중');
    try {
      const opts = buildGenerationOpts(
        send.config,
        {
          model: featureModel(send.config, 'rerankModel', 'gemini-3-flash-preview'),
          skipGenerationQueue: true,
          responseMimeType: 'application/json',
          maxRetries: 1,
        },
        { feature: 'rerank', chatKey: send.chatKey },
      );
      const recentText = recentMsgs
        .slice(-4)
        .map((m) => `${m.role}: ${m.message}`)
        .join('\n');
      return await smartRerank(
        send.userInput,
        scored,
        recentText,
        async (prompt) => (await generate(prompt, opts)).text || '',
        send.config,
        { deepSeek: opts.apiType === 'deepseek', warn },
      );
    } catch (error) {
      warn(`Rerank failed: ${errorMessage(error)}`);
      return scored;
    } finally {
      // Another send may still be waiting for its own rerank.
      if (--reranking === 0) {
        status(null);
      }
    }
  }

  /**
   * Chooses what to add from the ranked rows, as a block of at most `room` code points. Changes
   * nothing: `finish` applies what the outcome earned.
   */
  function select(send: Send, ranked: Ranked, room: number): Outcome {
    const { config, chatKey, turn, userInput } = send;
    const activePacks = send.activePacks.slice(0, 8);

    // A cooldown from a later turn than this one predates a counter reset: the entry may go in, and the cooldown is forgotten.
    const cooldowns = config.cooldownEnabled ? state.cooldownMap(chatKey) : {};
    const staleCooldowns: Array<number> = [];
    const rested = ranked.scored.filter((row) => {
      const last = cooldowns[row.entry.id];
      if (last === undefined) {
        return true;
      }
      if (last > turn) {
        staleCooldowns.push(row.entry.id);
        return true;
      }
      return turn - last >= config.cooldownTurns;
    });
    if (ranked.scored.length && !rested.length) {
      return {
        kind: 'unchanged',
        staleCooldowns,
        why: {
          note: '삽입 쿨타임 대기',
          reason: 'cooldown_filtered_all',
          cooldownTurns: config.cooldownTurns,
          activePacks,
        },
      };
    }

    const temporalPlan = planTemporalInjection(rested, ranked.judgeDecision, config, turn);
    const temporalIds = new Set(temporalPlan.entryIds);
    const lore = rested
      .filter((row) => !temporalIds.has(eventIdOf(row.entry)) && !isTimelineEvent(row.entry))
      .slice(0, config.maxEntries || 4)
      // The formatter ranks entries by the search's components on the entry.
      .map((row) => (row.components ? { ...row.entry, _nway: row.components } : row.entry));
    if (!lore.length && !temporalPlan.text) {
      return {
        kind: 'unchanged',
        staleCooldowns,
        why: { note: '삽입 후보 없음', reason: 'no_injection_candidates', activePacks },
      };
    }
    const userChars = charLen(userInput);
    // A message of its own takes all but 2 of the limit's code points, for the break before it.
    if (room <= 18) {
      return {
        kind: 'unchanged',
        staleCooldowns,
        why: {
          note: '공간부족',
          budgetPlan: { userChars, maxInputChars: MAX_INPUT_CHARS },
          finalChars: userChars,
          reason: 'user_input_too_long',
        },
      };
    }

    const notes = sceneNotes(send, ranked);
    const plan = planInjectionBudget({
      userInput,
      maxInputChars: userChars + 2 + room,
      entries: lore,
      activeNames: ranked.activeNames,
      sceneTag: notes.sceneTag,
      honorifics: notes.honorifics,
      temporalHints: config.firstEncounterWarning
        ? formatTemporalHints(lore, {
            currentTurn: turn,
            budget: Math.min(
              config.temporalHintChars || CORE_DEFAULTS.temporalHintChars || 120,
              120,
            ),
          })
        : '',
      temporalRecallBlock: temporalPlan.text,
      config,
      prefix: config.prefix || prompts.OOC_FORMATS.default.prefix,
      suffix: config.suffix || prompts.OOC_FORMATS.default.suffix,
    });
    const selection: Selection = { ranked, notes, temporalPlan };
    if (!plan.injected) {
      return {
        kind: 'cancelled',
        staleCooldowns,
        selection,
        why: {
          note: '주입 취소',
          budgetPlan: plan.budgetPlan,
          finalChars: plan.finalChars || userChars,
          reason: plan.reason || 'empty',
        },
      };
    }
    return { kind: 'injected', staleCooldowns, selection, plan };
  }

  /** The honorifics, and, with scene notes on, where the scene is. */
  function sceneNotes(send: Send, { recentMsgs, activeNames }: Ranked): SceneNotes {
    const { config } = send;
    return {
      honorifics: config.honorificMatrixEnabled
        ? formatHonorificMatrix(buildHonorificMatrix(send.entries, activeNames), 80)
        : '',
      sceneTag:
        config.firstEncounterWarning && recentMsgs.length
          ? formatSceneTag(extractSceneKeywords(recentMsgs))
          : '',
    };
  }

  /**
   * Records what the outcome earned and logs it. Before this, every send counted its turn and
   * started cleanup and extraction. Here a send that reached selection forgets stale cooldowns, and
   * only an injection records mentions and cooldowns.
   */
  function finish(send: Send, outcome: Outcome): void {
    if (outcome.staleCooldowns.length) {
      const cooldowns = state.cooldownMap(send.chatKey);
      outcome.staleCooldowns.forEach((id) => delete cooldowns[id]);
      settings.save();
    }
    if (outcome.kind !== 'injected') {
      return log(send, outcome.why);
    }
    recordInjection(send, outcome.selection, outcome.plan);
  }

  function recordInjection(
    send: Send,
    { ranked, notes, temporalPlan }: Selection,
    plan: InjectionPlan,
  ): void {
    const { chatKey, turn, userInput } = send;
    const included = Array.from(
      new Map(
        plan.included.concat(temporalPlan.entries).map((entry) => [entry.id, entry]),
      ).values(),
    );
    included.forEach((entry) => {
      state.recordMention(chatKey, entry.id);
      state.setCooldown(chatKey, entry.id, turn);
      db.entries.update(entry.id, { lastMentionedTurn: turn });
    });
    const injectedChars = charLen(plan.injected);
    const userChars = charLen(userInput);
    const finalChars = plan.finalChars || userChars + injectedChars + 2;
    const sections = plan.sections || {};
    log(send, {
      matched: included.map((entry) => entry.name),
      count: included.length,
      budget: plan.budgetPlan.loreBudget || 0,
      used: plan.usedChars,
      level: plan.level,
      activeChars: ranked.activeNames.slice(0, 5),
      userInputChars: userChars,
      injectedChars,
      totalChars: finalChars,
      maxChars: MAX_INPUT_CHARS,
      budgetPlan: plan.budgetPlan,
      downgraded: plan.downgraded,
      dropped: plan.dropped,
      finalChars,
      reason: plan.reason || 'ok',
      temporalJudge: ranked.judgeDecision,
      temporalInjection: {
        source: temporalPlan.source,
        mode: temporalPlan.mode,
        level: temporalPlan.level,
        eventIds: temporalPlan.eventIds,
        chars: temporalPlan.usedChars,
        compressionActions: temporalPlan.compressionActions,
        droppedEventIds: temporalPlan.droppedEventIds,
      },
      bundled: plan.bundledCount || 0,
      sections: {
        scene: sections.scene || charLen(notes.sceneTag),
        honor: sections.honorifics || charLen(notes.honorifics),
        temporalRecall: sections.temporalRecall || charLen(temporalPlan.text),
        lore: charLen(plan.text || ''),
      },
    });
  }

  async function propose(
    ref: ChatRef,
    userInput: string,
    prevMessageId?: string,
  ): Promise<LoreFit> {
    const { send, skip } = begin(ref, userInput, prevMessageId);
    if (skip) {
      finish(send, { kind: 'unchanged', staleCooldowns: [], why: skip });
      return () => null;
    }
    const ranked = await rank(send);
    let logged = false;
    return (room) => {
      let outcome = select(send, ranked, room);
      // `select` counts code points, of which a text with emoji has fewer than UTF-16 units.
      for (let points = room; outcome.kind === 'injected';) {
        const over = outcome.plan.injected.length - room;
        if (over <= 0) {
          break;
        }
        points -= over;
        outcome = select(send, ranked, points);
      }
      if (outcome.kind !== 'injected') {
        if (!logged) {
          finish(send, outcome);
        }
        logged = true;
        return null;
      }
      let recorded = false;
      return {
        text: outcome.plan.injected,
        names: outcome.plan.included
          .concat(outcome.selection.temporalPlan.entries)
          .map((entry) => entry.name),
        record() {
          logged = true;
          if (!recorded) {
            finish(send, outcome);
          }
          recorded = true;
        },
      };
    };
  }

  return {
    propose,
    async prepare(ref) {
      const messages = await history.peek(ref.chatId);
      const config = settings.config;
      const chatKey = chatKeyOf(ref.chatId);
      const activePacks = state.activePacks(chatKey);
      if (!messages || !config.enabled || !config.similarityMatch || !activePacks.length) {
        return;
      }
      const recentMsgs = searchable(messages);
      const entries = enabledEntries(chatKey, activePacks);
      // The app's own work, such as showing the reply, goes on between slices.
      for (let start = 0; start < entries.length; start += PREPARE_SLICE) {
        if (start) {
          await new Promise<void>((resolve) => {
            setTimeout(resolve, 0);
          });
        }
        prepareTriggerScan(
          recentMsgs,
          entries.slice(start, start + PREPARE_SLICE),
          {
            scanRange: config.scanRange,
            scanOffset: config.scanOffset,
            similarityMatch: config.similarityMatch,
          },
          scanMemo,
        );
      }
    },
  };
}
