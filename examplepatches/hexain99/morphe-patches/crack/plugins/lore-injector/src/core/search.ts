// Finds the lore entries that matter for the message being sent: trigger words, embedding
// similarity, and what the scene and the timeline say, combined into one score per entry.
// Gives the same result as the userscript's core-search.js; test/parity.test.ts checks that.
import { CORE_DEFAULTS } from '../defaults.ts';
import type {
  ChatMessage,
  EmbeddingRow,
  LoreEntry,
  RankComponents,
  TemporalDecision,
} from '../types.ts';
import { escapeRegExp, fill } from '../util.ts';
import { errorMessage, isRecord } from '../../../lib/util.ts';
import { embeddingSourceHash } from './embedding-text.ts';
import {
  calcReinjectionScore,
  detectActiveCharacters,
  graphOverlapScore,
  isRelatedToActive,
  isTimelineEvent,
  maintenanceRecallScore,
  relationshipGraphScore,
  resolveTemporalRecall,
  temporalRecencyScore,
  unresolvedPriorityScore,
} from './memory.ts';
import type { DecayConfig, TemporalRecallCandidate } from './memory.ts';

export interface ScanConfig {
  scanRange?: number;
  scanOffset?: number;
  strictMatch?: boolean;
  similarityMatch?: boolean;
}

export interface SearchConfig extends ScanConfig, DecayConfig {
  turnCounter?: number | null;
  maxEntries?: number;
  embeddingEnabled?: boolean;
  embeddingWeight?: number;
  embeddingThreshold?: number;
  decayEnabled?: boolean;
  temporalGraphEnabled?: boolean;
  temporalWeight?: number;
  activeEntityWeight?: number;
  relationshipGraphWeight?: number;
  unresolvedWeight?: number;
  maintenanceWeight?: number;
  periodicRecallEnabled?: boolean;
  timelineRetrievalEnabled?: boolean;
  timelineRecallWeight?: number;
  timelineNoCuePenalty?: number;
  timelineRecallPoolLimit?: number;
  activeCharDetection?: boolean;
  activeCharBoost?: number;
  inactiveCharPenalty?: number;
}

export interface SearchSources {
  /** Embeds the query text. Absent when no embedding key is configured. */
  embedQuery?: (text: string) => Promise<Array<number> | null>;
  /** The stored embeddings of the given entries. */
  embeddings?: (entryIds: Array<number>) => Array<EmbeddingRow>;
  /** Per entry ID, the turn it was last injected at in this chat, for entries that do not record it themselves. */
  lastMention?: Record<string, number> | null;
  /** Fuzzy trigger scores worked out before, kept for later searches. */
  scanMemo?: ScanMemo;
  warn?: (message: string) => void;
}

export type ScoreComponents = RankComponents;

export interface Scored {
  entry: LoreEntry;
  score: number;
  tScore?: number;
  eSim?: number;
  matchedTrigger?: string;
  components?: ScoreComponents;
  temporalRecall?: TemporalRecallCandidate;
  temporalJudge?: TemporalDecision;
  origScore?: number;
  llmScore?: number;
}

export interface SearchResult {
  /** Entries with a score above zero, best first. */
  scored: Array<Scored>;
  activeNames: Array<string>;
  searchStats: {
    trigOnly: number;
    embOnly: number;
    both: number;
    embeddingOk: boolean;
    temporalRecallCount: number;
    temporalRecallHasCue: boolean;
  };
}

/** Similarity of two strings by the two-character sequences they share, 0 to 1. */
export function bigramSimilarity(a: string, b: string): number {
  if (!a || !b) {
    return 0;
  }
  const bigrams = (text: string) => {
    const set = new Set<string>();
    for (let i = 0; i < text.length - 1; i++) {
      set.add(text.slice(i, i + 2));
    }
    return set;
  };
  const A = bigrams(a.toLowerCase());
  const B = bigrams(b.toLowerCase());
  if (A.size === 0 || B.size === 0) {
    return 0;
  }
  let shared = 0;
  A.forEach((bigram) => {
    if (B.has(bigram)) {
      shared++;
    }
  });
  return (2 * shared) / (A.size + B.size);
}

function cosineSimilarity(a: Array<number>, b: Array<number>): number {
  let dot = 0;
  let na = 0;
  let nb = 0;
  for (let i = 0; i < a.length; i++) {
    dot += a[i] * b[i];
    na += a[i] * a[i];
    nb += b[i] * b[i];
  }
  const denominator = Math.sqrt(na) * Math.sqrt(nb);
  return denominator === 0 ? 0 : dot / denominator;
}

/** The configured window of recent messages that triggers are searched in, besides the user's message. */
function scanWindow(recentMsgs: Array<ChatMessage>, config: ScanConfig): string {
  const range = Math.max(1, config.scanRange || 6);
  const offset = Math.max(0, config.scanOffset || 0);
  const end = Math.max(0, recentMsgs.length - offset);
  const start = Math.max(0, end - range);
  return recentMsgs
    .slice(start, end)
    .map((m) => m.message)
    .join(' ');
}

const WORD_SEPARATORS = /[\s,.!?;:"'()[\]{}]+/;

/**
 * How close the words of a window of recent messages come to each fuzzy trigger, by the window's
 * text. Comparing every word with every pattern is most of a scan's work, and the window is known
 * before the user sends, so `prepareTriggerScan` fills this in the background and a send compares
 * only the words it adds.
 */
export type ScanMemo = Map<string, { words: Array<string>; best: Map<string, number> }>;

/** Windows kept in a memo: the chats whose logs are kept, each at a scan range or two. */
const MAX_MEMO_WINDOWS = 6;

/** The best similarity of `pattern` to a word of the window, from the memo when it has it. */
function windowSimilarity(window: string, pattern: string, memo?: ScanMemo): number {
  let known = memo?.get(window);
  if (memo && !known) {
    known = { words: window.split(WORD_SEPARATORS), best: new Map() };
    memo.set(window, known);
    for (const oldest of memo.keys()) {
      if (memo.size <= MAX_MEMO_WINDOWS) {
        break;
      }
      memo.delete(oldest);
    }
  }
  const cached = known?.best.get(pattern);
  if (cached !== undefined) {
    return cached;
  }
  let best = 0;
  for (const word of known?.words || window.split(WORD_SEPARATORS)) {
    if (word) {
      best = Math.max(best, bigramSimilarity(word, pattern));
    }
  }
  known?.best.set(pattern, best);
  return best;
}

/** Fills the memo for the fuzzy triggers of `entries` in the window `triggerScan` would search with these messages. */
export function prepareTriggerScan(
  recentMsgs: Array<ChatMessage>,
  entries: Array<LoreEntry>,
  config: ScanConfig,
  memo: ScanMemo,
): void {
  if (config.similarityMatch !== true) {
    return;
  }
  const window = scanWindow(recentMsgs, config).toLowerCase();
  for (const entry of entries) {
    if (entry.enabled === false) {
      continue;
    }
    for (const raw of entry.triggers || []) {
      const trigger = raw.trim();
      if (trigger.startsWith('~') && !trigger.includes('&&') && trigger.length > 1) {
        windowSimilarity(window, trigger.slice(1).toLowerCase(), memo);
      }
    }
  }
}

export interface TriggerHit {
  entry: LoreEntry;
  triggerScore: number;
  matchedTrigger: string;
}

/**
 * Matches each entry's triggers against the scan pool. A trigger is plain text, `A&&B` (all parts
 * must occur), or `~text` (fuzzy, only when similarityMatch is on). An entry scores by its first
 * trigger that matches. `memo` keeps the fuzzy triggers' scores in the window for the next scan.
 */
export function triggerScan(
  userInput: string,
  recentMsgs: Array<ChatMessage>,
  entries: Array<LoreEntry>,
  config: ScanConfig = {},
  memo?: ScanMemo,
): Array<TriggerHit> {
  const input = userInput.toLowerCase();
  const window = scanWindow(recentMsgs, config).toLowerCase();
  const pool = `${input} ${window}`;
  const inputWords = input.split(WORD_SEPARATORS);
  const strict = config.strictMatch !== false;
  const similar = config.similarityMatch === true;

  function match(raw: string): number {
    const trigger = raw.trim();
    if (!trigger) {
      return 0;
    }
    if (trigger.includes('&&')) {
      const parts = trigger
        .split('&&')
        .map((part) => part.trim().toLowerCase())
        .filter(Boolean);
      return parts.length && parts.every((part) => pool.includes(part)) ? 1.0 : 0;
    }
    if (trigger.startsWith('~')) {
      const pattern = trigger.slice(1).toLowerCase();
      if (!similar || !pattern) {
        return 0;
      }
      if (pool.includes(pattern)) {
        return 0.9;
      }
      // The pool's words are the message's and the window's: a space parts the two.
      let best = windowSimilarity(window, pattern, memo);
      for (const word of inputWords) {
        if (word) {
          best = Math.max(best, bigramSimilarity(word, pattern));
        }
      }
      return best >= 0.75 ? 0.7 * best : 0;
    }
    const lower = trigger.toLowerCase();
    if (!pool.includes(lower)) {
      return 0;
    }
    if (!strict || /[가-힣\u3400-\u9fff]/.test(lower)) {
      return 1.0;
    }
    return new RegExp(`(^|[^a-z0-9])${escapeRegExp(lower)}([^a-z0-9]|$)`, 'i').test(pool) ? 1.0 : 0;
  }

  const hits: Array<TriggerHit> = [];
  for (const entry of entries) {
    if (entry.enabled === false) {
      continue;
    }
    for (const raw of entry.triggers || []) {
      const score = match(raw);
      if (score > 0) {
        hits.push({ entry, triggerScore: score, matchedTrigger: raw.trim() });
        break;
      }
    }
  }
  return hits;
}

/** Best embedding similarity per entry ID, from stored embeddings that still match their entry. */
/** Whether a stored vector was made from the entry as it is now. */
function isCurrent(row: EmbeddingRow, entry: LoreEntry): boolean {
  return (
    (!row.packName || row.packName === entry.packName) &&
    (row.sourceHash || row.hash) === embeddingSourceHash(entry, row.field)
  );
}

function embeddingScores(
  queryVector: Array<number>,
  entries: Array<LoreEntry>,
  rows: Array<EmbeddingRow>,
): Map<number, number> {
  const byId = new Map(entries.map((entry) => [entry.id, entry]));
  const scores = new Map<number, number>();
  for (const row of rows) {
    const entry = byId.get(row.entryId);
    if (!entry || !isCurrent(row, entry)) {
      continue;
    }
    let boost = 1.0;
    if (row.field === 'condition') {
      boost = 1.2;
    }
    if (row.schemaVersion && row.schemaVersion < 2) {
      boost *= 0.95;
    }
    const similarity = cosineSimilarity(queryVector, row.vector) * boost;
    if (similarity > (scores.get(row.entryId) ?? -Infinity)) {
      scores.set(row.entryId, similarity);
    }
  }
  return scores;
}

/** Whether any row is a current vector of an entry, so that a query has something to be compared with. */
function hasCurrentEmbedding(entries: Array<LoreEntry>, rows: Array<EmbeddingRow>): boolean {
  const byId = new Map(entries.map((entry) => [entry.id, entry]));
  return rows.some((row) => {
    const entry = byId.get(row.entryId);
    return !!entry && isCurrent(row, entry);
  });
}

function setting(value: number | undefined | null, fallback: number): number {
  return value ?? fallback;
}

export async function hybridSearch(
  userInput: string,
  recentMsgs: Array<ChatMessage>,
  entries: Array<LoreEntry>,
  config: SearchConfig = {},
  sources: SearchSources = {},
): Promise<SearchResult> {
  const embeddingEnabled = !!config.embeddingEnabled;
  const embeddingWeight = embeddingEnabled ? setting(config.embeddingWeight, 0.4) : 0;
  const triggerWeight = 1 - embeddingWeight;
  const threshold = setting(config.embeddingThreshold, CORE_DEFAULTS.embeddingThreshold);
  const turnCounter = config.turnCounter ?? null;
  const activeBoost = setting(config.activeCharBoost, 1.0);
  const inactivePenalty = setting(config.inactiveCharPenalty, 1.0);
  const decayEnabled = config.decayEnabled !== false;
  const temporalEnabled = config.temporalGraphEnabled !== false;
  const activeEntityWeight = setting(config.activeEntityWeight, CORE_DEFAULTS.activeEntityWeight);
  const relationshipGraphWeight = setting(
    config.relationshipGraphWeight,
    CORE_DEFAULTS.relationshipGraphWeight,
  );
  const temporalWeight = setting(config.temporalWeight, CORE_DEFAULTS.temporalWeight);
  const unresolvedWeight = setting(config.unresolvedWeight, CORE_DEFAULTS.unresolvedWeight);
  const periodicRecallEnabled = config.periodicRecallEnabled !== false;
  const maintenanceWeight = periodicRecallEnabled
    ? setting(config.maintenanceWeight, CORE_DEFAULTS.maintenanceWeight)
    : 0;
  const timelineRetrievalEnabled = config.timelineRetrievalEnabled !== false;
  const timelineRecallWeight = setting(
    config.timelineRecallWeight,
    CORE_DEFAULTS.timelineRecallWeight,
  );
  const timelineNoCuePenalty = periodicRecallEnabled
    ? setting(config.timelineNoCuePenalty, CORE_DEFAULTS.timelineNoCuePenalty)
    : 0;
  const timelineRecallLimit =
    config.timelineRecallPoolLimit || Math.max(8, (config.maxEntries || 4) * 3);
  const lastMention = decayEnabled ? sources.lastMention || null : null;
  const warn = sources.warn || (() => {});

  const enabled = entries.filter((entry) => entry.enabled !== false);

  // The query is embedded only when a stored vector can be compared with it, and the request is
  // on its way while the trigger words are scanned.
  let similarities = new Map<number, number>();
  let embeddingOk = false;
  let queryVector: Promise<Array<number> | null> | null = null;
  let rows: Array<EmbeddingRow> = [];
  if (embeddingEnabled && sources.embedQuery && sources.embeddings) {
    const ids = enabled.map((entry) => entry.id);
    rows = ids.length ? sources.embeddings(ids) : [];
    if (hasCurrentEmbedding(enabled, rows)) {
      const tail = recentMsgs
        .slice(-2)
        .map((m) => m.message)
        .join(' ');
      queryVector = sources.embedQuery(`${userInput} ${tail}`.slice(0, 2000));
      // Handled where it is awaited; this keeps a rejection during the scan from going unhandled.
      queryVector.catch(() => {});
    }
  }

  const triggerHits = new Map(
    triggerScan(userInput, recentMsgs, enabled, config, sources.scanMemo).map((hit) => [
      hit.entry.id,
      hit,
    ]),
  );

  if (queryVector) {
    try {
      const vector = await queryVector;
      if (vector) {
        similarities = embeddingScores(vector, enabled, rows);
        embeddingOk = true;
      }
    } catch (error) {
      warn(`Query embedding failed: ${errorMessage(error)}`);
    }
  }

  const activeNames =
    config.activeCharDetection !== false ? detectActiveCharacters(recentMsgs, enabled) : [];

  const recalled = new Map<number, TemporalRecallCandidate>();
  let temporalRecallHasCue = false;
  let temporalRecallCount = 0;
  if (temporalEnabled && timelineRetrievalEnabled) {
    const recall = resolveTemporalRecall(userInput, recentMsgs, enabled, {
      currentTurn: turnCounter || 0,
      activeNames,
      limit: timelineRecallLimit,
      range: config.scanRange || 4,
    });
    temporalRecallHasCue = recall.hasCue;
    recall.candidates.forEach((candidate) => recalled.set(candidate.entry.id, candidate));
    temporalRecallCount = recalled.size;
  }

  let trigOnly = 0;
  let embOnly = 0;
  let both = 0;
  const scored: Array<Scored> = enabled.map((entry) => {
    const hit = triggerHits.get(entry.id);
    const tScore = hit ? hit.triggerScore : 0;
    const eSim = similarities.get(entry.id) || 0;
    const eScore = eSim > threshold ? eSim : 0;
    if (tScore > 0 && eScore > 0) {
      both++;
    } else if (tScore > 0) {
      trigOnly++;
    } else if (eScore > 0) {
      embOnly++;
    }

    let score = triggerWeight * tScore + embeddingWeight * eScore;
    let matchedTrigger = hit ? hit.matchedTrigger : '';

    let lastMentioned: number | null = entry.lastMentionedTurn ?? lastMention?.[entry.id] ?? null;
    // A mention after the current turn means the counter was reset; treat the entry as unmentioned.
    if (lastMentioned != null && turnCounter != null && lastMentioned > turnCounter) {
      lastMentioned = null;
    }
    if (decayEnabled && turnCounter != null && lastMentioned != null) {
      score *=
        1 + calcReinjectionScore(turnCounter - lastMentioned, entry.type, config, entry) * 0.5;
    }
    // A matched entry that was never injected gets a small head start.
    if (decayEnabled && lastMentioned == null && (tScore > 0 || eScore > 0)) {
      score *= 1.15;
    }

    // An archived part of a split entry.
    if (entry.rootId && entry.isCurrentArc === false) {
      score *= 0.3;
    }

    if (activeNames.length > 0 && (entry.type === 'character' || entry.type === 'identity')) {
      score *= isRelatedToActive(entry, activeNames) ? activeBoost : inactivePenalty;
    }

    const components: ScoreComponents = {};
    if (temporalEnabled) {
      const activeEntity = graphOverlapScore(entry, activeNames);
      const relationshipGraph = relationshipGraphScore(entry, activeNames);
      const temporal = temporalRecencyScore(entry, turnCounter || 0);
      const unresolved = unresolvedPriorityScore(entry);
      const maintenance = periodicRecallEnabled
        ? maintenanceRecallScore(entry, turnCounter || 0, config)
        : 0;
      // Added one at a time: the order of the additions decides the last digit, which the parity check compares.
      score += activeEntity * activeEntityWeight;
      score += relationshipGraph * relationshipGraphWeight;
      score += temporal * temporalWeight;
      score += unresolved * unresolvedWeight;
      score += maintenance * maintenanceWeight;
      const recall =
        timelineRetrievalEnabled && isTimelineEvent(entry) ? recalled.get(entry.id) : undefined;
      const timelineRecall = recall ? recall.score : 0;
      if (recall) {
        if (!matchedTrigger && recall.matchedTriggers.length) {
          matchedTrigger = recall.matchedTriggers.join(',');
        }
        let boost =
          timelineRecall * timelineRecallWeight * (temporalRecallHasCue ? 1 : timelineNoCuePenalty);
        if (!temporalRecallHasCue && tScore <= 0 && eScore <= 0 && timelineRecall < 0.45) {
          boost = 0;
        }
        score += boost;
      }
      Object.assign(components, {
        activeEntity,
        relationshipGraph,
        temporal,
        unresolved,
        maintenance,
        timelineRecall,
      });
    }

    // An anchor can be injected without any match, but only while periodic recall is on.
    if (entry.anchor && periodicRecallEnabled && score < 0.2) {
      score = 0.2;
    }
    if (entry.anchor && temporalEnabled && periodicRecallEnabled) {
      score += 0.4;
    }

    return { entry, score, tScore, eSim, matchedTrigger, components };
  });

  scored.sort((a, b) => b.score - a.score);
  return {
    scored: scored.filter((row) => row.score > 0),
    activeNames,
    searchStats: {
      trigOnly,
      embOnly,
      both,
      embeddingOk,
      temporalRecallCount,
      temporalRecallHasCue,
    },
  };
}

export interface RerankConfig {
  rerankMaxCandidates?: number;
  rerankBlendWeight?: number;
  rerankMinLlmScore?: number;
  rerankAnchorBoost?: number;
  rerankPrompt?: string;
}

function summaryOf(entry: LoreEntry): string {
  const summary = entry.summary;
  if (typeof summary === 'object') {
    return summary.compact || summary.full || summary.micro || '';
  }
  return summary || '';
}

/** The scores in a model's reply: {"scores":[5,4,...]} or [{"i":1,"s":5},...]. Null when it is neither. */
function readRerankScores(reply: string, count: number): Array<unknown> | null {
  const data: unknown = JSON.parse(
    reply
      .trim()
      .replace(/^```(?:json)?\s*/i, '')
      .replace(/\s*```$/i, '')
      .trim(),
  );
  if (isRecord(data)) {
    return Array.isArray(data.scores) ? data.scores : null;
  }
  if (!Array.isArray(data)) {
    return null;
  }
  const scores: Array<unknown> = Array.from({ length: count });
  for (const row of data) {
    if (!isRecord(row)) {
      continue;
    }
    const index = Number(row.i) - 1;
    if (index >= 0 && index < count) {
      scores[index] = row.s;
    }
  }
  return scores;
}

/**
 * Asks a model to score the top candidates for relevance, 1 to 5, and blends that with their
 * search scores. Returns the candidates unchanged when the model fails or calls all of them
 * irrelevant.
 */
export async function smartRerank(
  query: string,
  candidates: Array<Scored>,
  recentText: string,
  generate: (prompt: string) => Promise<string>,
  config: RerankConfig = {},
  opts: { deepSeek?: boolean; warn?: (message: string) => void } = {},
): Promise<Array<Scored>> {
  if (!candidates.length) {
    return candidates;
  }
  const maxCandidates = config.rerankMaxCandidates || 8;
  const blendWeight = setting(config.rerankBlendWeight, 0.5);
  const minLlmScore = setting(config.rerankMinLlmScore, 2);
  const anchorBoost = setting(config.rerankAnchorBoost, 1.0);
  const top = candidates.slice(0, maxCandidates);
  const list = top
    .map(
      (row, i) =>
        `${i + 1}. [${row.entry.type}] ${row.entry.name}: ${summaryOf(row.entry).slice(0, 100)}`,
    )
    .join('\n');
  const template = config.rerankPrompt || CORE_DEFAULTS.rerankPrompt;
  const prompt =
    fill(template, { context: recentText, query, candidates: list }) +
    (opts.deepSeek
      ? '\n\nReturn exactly one JSON object: {"scores":[5,4,...]}. No markdown.'
      : '\n\nReturn either {"scores":[5,4,...]} or [{"i":1,"s":5},...] as JSON only.');

  try {
    const llmScores = readRerankScores(await generate(prompt), top.length);
    if (!llmScores) {
      return candidates;
    }

    const scores = top.map((row) => row.score);
    const min = Math.min(...scores);
    const range = Math.max(...scores) - min || 1;
    const reranked = top.map((row, i) => {
      const value = llmScores[i];
      const llmScore = typeof value === 'number' && value >= 1 && value <= 5 ? value : 3;
      let score =
        (1 - blendWeight) * ((row.score - min) / range) + blendWeight * ((llmScore - 1) / 4);
      if (row.entry.anchor) {
        score += anchorBoost;
      }
      return { ...row, origScore: row.score, llmScore, score };
    });
    const kept = reranked.filter((row) => row.llmScore > minLlmScore || row.entry.anchor);
    if (kept.length === 0) {
      return candidates;
    }
    kept.sort((a, b) => b.score - a.score);
    const lowest = kept[kept.length - 1].score;
    const rest: Array<Scored> = candidates
      .slice(maxCandidates)
      .map((row) => ({ ...row, origScore: row.score, score: Math.min(row.score, lowest * 0.99) }));
    return [...kept, ...rest];
  } catch (error) {
    opts.warn?.(`Rerank failed, keeping search order: ${errorMessage(error)}`);
    return candidates;
  }
}
