// What the injector knows about a scene without asking a model: which characters are active, how
// stale an entry is, how characters address each other, and which past events the text recalls.
//
// Every function here is pure and gives the same result as the userscript's core-memory.js for
// the same input, which test/parity.test.ts checks against upstream's own code.
import { CORE_DEFAULTS, TIMELINE_EVENT_TYPE, TIMELINE_SCHEMA_VERSION } from '../defaults.ts';
import type {
  CallChange,
  CallTerm,
  ChatMessage,
  EntryDraft,
  EventTime,
  LoreEntry,
  SummaryLevels,
} from '../types.ts';
import { escapeRegExp, simpleHash } from '../util.ts';

/** A lore entry, stored or not. */
export type Entry = EntryDraft;

export interface DecayConfig {
  decayHalfLife?: Record<string, number>;
  aiMemoryTurns?: number;
}

const CJK = /[가-힣\u3400-\u9fff]/;

/** Whether `word` occurs in `text` with no ASCII letter or digit on either side. */
function hasAsciiWord(text: string, word: string): boolean {
  return new RegExp(`(^|[^a-z0-9])${escapeRegExp(word)}([^a-z0-9]|$)`, 'i').test(text);
}

/** The items of a list, trimmed, without the empty ones. */
function strings(value: ReadonlyArray<string | undefined> | undefined): Array<string> {
  return (value || []).map((item) => (item || '').trim()).filter(Boolean);
}

function unique(value: ReadonlyArray<string | undefined> | undefined): Array<string> {
  return Array.from(new Set(strings(value)));
}

// Time decay

function getHalfLife(entryType: string, config?: DecayConfig): number {
  const halfLife = config?.decayHalfLife || CORE_DEFAULTS.decayHalfLife;
  return halfLife[entryType] || halfLife.default || 20;
}

/**
 * How much an entry needs injecting again, 0 to 1: nothing while the model still remembers its
 * last mention, then rising, and falling again as the entry loses relevance. Anchors always need it.
 */
export function calcReinjectionScore(
  turnsSinceLastMention: number,
  entryType: string,
  config?: DecayConfig,
  entry?: Entry,
): number {
  if (turnsSinceLastMention <= 0) {
    return 0;
  }
  if (entry?.anchor) {
    return 1;
  }
  const aiMemory = config?.aiMemoryTurns || 4;
  const needsReinjection =
    turnsSinceLastMention <= aiMemory ? 0 : 1 - Math.exp(-(turnsSinceLastMention - aiMemory) * 0.5);
  const relevance = Math.exp((-turnsSinceLastMention * Math.LN2) / getHalfLife(entryType, config));
  return needsReinjection * relevance;
}

// Active characters

/** Names of the character entries that the last six messages mention, by name or nickname. */
export function detectActiveCharacters(
  recentMsgs: Array<ChatMessage>,
  entries: Array<Entry>,
): Array<string> {
  const pool = recentMsgs
    .slice(-6)
    .map((m) => m.message)
    .join(' ')
    .toLowerCase();

  const active: Array<string> = [];
  for (const entry of entries) {
    if (entry.type !== 'identity' && entry.type !== 'character') {
      continue;
    }
    const hit = [entry.name, ...Object.values(entry.detail?.nicknames || {})]
      .map((name) => (name || '').toLowerCase())
      .filter((name) => name.length >= 2)
      .some((name) => (CJK.test(name) ? pool.includes(name) : hasAsciiWord(pool, name)));
    if (hit && entry.name) {
      active.push(entry.name);
    }
  }
  return active;
}

export function isRelatedToActive(entry: Entry, activeNames: Array<string>): boolean {
  if (!activeNames.length) {
    return true;
  }
  const text = `${entry.name} ${(entry.triggers || []).join(' ')}`.toLowerCase();
  return activeNames.some((name) => text.includes(name.toLowerCase()));
}

// Scene

const LOCATION_KO =
  /(?:에서|으로|에|장소[:\s]*|곳[:\s]*)([\uAC00-\uD7A3a-zA-Z]+(?:방|집|카페|학교|공원|거리|사무실|병원|숲|바다|호텔|교실|옥상|지하|성|궁전|마을|도시|광장|시장|골목|강|호수|산|절벽|동굴|탑|성벽|아파트|편의점))/gi;
const LOCATION_EN =
  /\b(?:at|in|on|into|inside|toward|towards|near)\s+(?:the\s+|a\s+|an\s+)?([a-z][a-z\s'-]{1,30}?(?:room|house|home|cafe|school|park|street|office|hospital|forest|woods|sea|ocean|beach|hotel|classroom|rooftop|basement|castle|palace|village|town|city|plaza|market|alley|river|lake|mountain|cliff|cave|tower|wall|apartment|store|shop|bar|club|restaurant|library|garden|bridge|station|airport|harbor|temple|church|shrine))\b/gi;
const ACTION_WORDS = [
  '키스',
  '포옹',
  '악수',
  '싸움',
  '도망',
  '울',
  '웃',
  '잡',
  '안',
  '밀',
  '때리',
  '달리',
  '숨',
  '기다',
  '잠',
  '먹',
  '마시',
  '요리',
  '노래',
  '춤',
  '싸우',
  '치료',
  'kiss',
  'hug',
  'embrace',
  'shake',
  'fight',
  'flee',
  'cry',
  'laugh',
  'hold',
  'push',
  'hit',
  'run',
  'hide',
  'wait',
  'sleep',
  'eat',
  'drink',
  'cook',
  'sing',
  'dance',
  'heal',
];
const EMOTION_WORDS = [
  '기쁨',
  '슬픔',
  '분노',
  '공포',
  '놀람',
  '긴장',
  '행복',
  '불안',
  '절망',
  '설렘',
  '부끄',
  '당황',
  '차분',
  'joy',
  'sad',
  'sadness',
  'anger',
  'angry',
  'fear',
  'scared',
  'surprise',
  'surprised',
  'tension',
  'tense',
  'happy',
  'happiness',
  'anxiety',
  'anxious',
  'despair',
  'excited',
  'shy',
  'embarrass',
  'embarrassed',
  'calm',
  'relief',
  'relieved',
];

export interface SceneKeywords {
  locations: Array<string>;
  actions: Array<string>;
  emotions: Array<string>;
}

export function extractSceneKeywords(recentMsgs: Array<ChatMessage>): SceneKeywords {
  const text = recentMsgs
    .slice(-4)
    .map((m) => m.message)
    .join(' ');
  const lower = text.toLowerCase();

  const locations: Array<string> = [];
  for (const match of text.matchAll(LOCATION_KO)) {
    locations.push(match[1]);
  }
  for (const match of text.matchAll(LOCATION_EN)) {
    locations.push(match[1].trim());
  }

  const occurs = (word: string) =>
    /[가-힣]/.test(word) ? text.includes(word) : hasAsciiWord(lower, word);
  return {
    locations,
    actions: ACTION_WORDS.filter(occurs),
    emotions: EMOTION_WORDS.filter(occurs),
  };
}

export function formatSceneTag(keywords: SceneKeywords | null | undefined): string {
  const location = keywords?.locations.length
    ? keywords.locations[keywords.locations.length - 1]
    : '';
  return location ? `[현재 장면: 장소=${location}]` : '';
}

// Timeline events and the entity graph

function clamp(text: string, max: number): string {
  const clean = text.replace(/\s+/g, ' ').trim();
  if (!max || clean.length <= max) {
    return clean;
  }
  return `${clean.slice(0, Math.max(0, max - 1)).trim()}…`;
}

/** A summary's levels. A summary that is one string has none. */
export function levelsOf(summary: string | SummaryLevels | undefined): SummaryLevels {
  return typeof summary === 'object' ? summary : {};
}

/** A summary at one level, or the nearest level it has. */
export function summaryAt(
  summary: string | SummaryLevels | undefined,
  level: keyof SummaryLevels,
): string {
  if (typeof summary === 'object') {
    return summary[level] || summary.full || summary.compact || summary.micro || '';
  }
  return summary || '';
}

function summaryLevels(
  summary: string | SummaryLevels | undefined,
  fallback: string,
): Required<SummaryLevels> {
  const levels = levelsOf(summary);
  const raw = typeof summary === 'string' ? summary : '';
  const full = clamp(levels.full || levels.compact || levels.micro || raw || fallback, 700);
  const compact = clamp(levels.compact || levels.micro || full || fallback, 180);
  const micro = clamp(levels.micro || compact || fallback, 60);
  return { full, compact, micro };
}

export function isTimelineEvent(entry: Entry): boolean {
  return (entry.type || '').toLowerCase() === TIMELINE_EVENT_TYPE;
}

/** The ID that tells timeline events apart. An event keeps the one it has. */
export function stableTimelineEventId(entry: Entry): string {
  if (entry.eventId) {
    return entry.eventId;
  }
  const when = entry.when || {};
  const seed = [
    entry.packName || '',
    entry.title || entry.name || '',
    strings(entry.participants).join('|'),
    entry.location || '',
    when.anchor || '',
    when.turnStart || entry.eventTurn || entry.timeline?.eventTurn || '',
    when.turnEnd || '',
  ].join('::');
  return `te_${simpleHash(seed)}`;
}

export interface TurnContext {
  currentTurn?: number;
  turn?: number;
  sceneId?: string;
  arcId?: string;
  /** The time to stamp new entries with. Defaults to now. */
  now?: number;
}

/** Returns a copy of a timeline event with every field the injector reads filled in. */
export function normalizeTimelineEvent<T extends Entry>(entry: T, ctx: TurnContext = {}): T {
  const e: T = { ...entry };
  const levels = levelsOf(e.summary);
  const nowTurn =
    ctx.currentTurn ||
    ctx.turn ||
    e.when?.turnEnd ||
    e.when?.turnStart ||
    e.eventTurn ||
    e.timeline?.eventTurn ||
    0;
  const title = e.title || e.name || levels.micro || levels.compact || 'Timeline event';
  const turnStart =
    e.when?.turnStart || e.timeline?.turnStart || e.eventTurn || e.timeline?.eventTurn || nowTurn;
  const when: EventTime = {
    ...e.when,
    turnStart,
    turnEnd: e.when?.turnEnd || e.timeline?.turnEnd || turnStart || nowTurn,
    relative: e.when?.relative || e.timeline?.relativeOrder || 'past',
    anchor: e.when?.anchor || e.relativeTimeHint || e.timeline?.sceneLabel || '',
    inferredOrder: e.when?.inferredOrder || '',
    confidence: e.when?.confidence ?? 0.7,
  };
  const participants = unique(e.participants || e.parties || e.entities);
  const location = e.location || e.place || e.timeline?.location || '';
  const recallTriggers = unique(e.recallTriggers || e.triggers).slice(
    0,
    CORE_DEFAULTS.temporalEventMaxTriggers,
  );
  const linkedLore = unique(e.linkedLore || e.relatedLore).slice(
    0,
    CORE_DEFAULTS.temporalEventMaxLinkedLore,
  );

  e.type = TIMELINE_EVENT_TYPE;
  e.timelineSchemaVersion = TIMELINE_SCHEMA_VERSION;
  e.title = title;
  e.name = e.name || title;
  e.when = when;
  e.participants = participants;
  e.location = location;
  e.actions = unique(e.actions || e.action);
  e.emotions = e.emotions || {};
  e.hooks = unique(e.hooks || e.openHooks || e.unresolvedHooks).slice(
    0,
    CORE_DEFAULTS.temporalEventMaxHooks,
  );
  e.recallTriggers = recallTriggers;
  e.triggers = unique([...(e.triggers || []), ...recallTriggers]).slice(
    0,
    CORE_DEFAULTS.temporalEventMaxTriggers,
  );
  e.linkedLore = linkedLore;
  e.summary = summaryLevels(e.summary, title);
  e.eventId = stableTimelineEventId(e);
  e.sceneId = e.sceneId || when.sceneId || e.timeline?.sceneId || '';
  e.arcId = e.arcId || when.arcId || e.timeline?.arcId || e.rootId || '';
  const eventTurn = when.turnEnd || turnStart || nowTurn;
  e.timeline = {
    ...e.timeline,
    eventTurn,
    relativeOrder: when.relative,
    sceneLabel: e.sceneId || when.anchor,
    observedRecency: e.timeline?.observedRecency || 'old',
  };
  e.entities = unique([...(e.entities || []), ...participants, location, ...linkedLore]);
  e.subjects = unique(e.subjects || participants.slice(0, 1));
  e.objects = unique(e.objects || participants.slice(1));
  e.locations = unique(e.locations || (location ? [location] : []));
  e.createdTurn = e.createdTurn || turnStart || nowTurn;
  e.updatedTurn = nowTurn || when.turnEnd || e.createdTurn;
  e.eventTurn = e.eventTurn || eventTurn || e.createdTurn;
  e.realTimestamp = e.realTimestamp || e.ts || (ctx.now ?? Date.now());
  e.relativeTimeHint = e.relativeTimeHint || when.anchor || when.relative;
  e.compressionState = e.compressionState || CORE_DEFAULTS.temporalEventDefaultCompression;
  return e;
}

const isCharacter = (entry: Entry) => entry.type === 'character' || entry.type === 'identity';
const isRelationship = (entry: Entry) => entry.type === 'rel' || entry.type === 'relationship';
const isPromise = (entry: Entry) => entry.type === 'promise' || entry.type === 'prom';

/** Every name an entry is about: its parties, subjects, objects, places, and for a character, itself. */
export function inferEntryEntities(entry: Entry): Array<string> {
  const names: Array<string | undefined> = [
    ...(entry.entities || []),
    ...(isTimelineEvent(entry)
      ? [...(entry.participants || []), ...(entry.linkedLore || []), entry.location]
      : []),
    ...(entry.parties || []),
    ...(entry.detail?.parties || []),
    ...(entry.subjects || []),
    ...(entry.objects || []),
    ...(entry.locations || []),
  ];
  if (isCharacter(entry)) {
    names.push(entry.name);
  }
  if (isRelationship(entry) && entry.name) {
    if (entry.name.includes('↔')) {
      names.push(...entry.name.split('↔'));
    } else if (entry.name.includes('&')) {
      names.push(...entry.name.split('&'));
    }
  }
  return unique(names);
}

/**
 * Fills in an entry's entity and turn fields. A timeline event comes back as a normalized copy;
 * any other entry is changed in place and returned.
 */
export function normalizeTemporalGraph<T extends Entry>(entry: T, ctx: TurnContext = {}): T {
  if (isTimelineEvent(entry)) {
    return normalizeTimelineEvent(entry, ctx);
  }
  const nowTurn = ctx.currentTurn || ctx.turn || 0;
  const detail = entry.detail || {};
  entry.entities = inferEntryEntities(entry);
  entry.subjects = unique(entry.subjects || (isCharacter(entry) ? [entry.name] : []));
  entry.objects = unique(entry.objects || detail.objects);
  entry.locations = unique(
    entry.locations ||
      detail.locations ||
      (entry.timeline?.location ? [entry.timeline.location] : []),
  );
  entry.promises = unique(entry.promises || (isPromise(entry) ? [entry.name] : []));
  entry.relations = entry.relations || [];
  if (!entry.createdTurn) {
    entry.createdTurn = entry.timeline?.eventTurn || nowTurn;
  }
  entry.updatedTurn = nowTurn || entry.updatedTurn || entry.createdTurn;
  entry.eventTurn = entry.timeline?.eventTurn || entry.eventTurn || entry.createdTurn;
  entry.sceneId = entry.sceneId || ctx.sceneId || entry.timeline?.sceneId || '';
  entry.arcId = entry.arcId || ctx.arcId || entry.rootId || entry.sceneId;
  entry.realTimestamp = entry.realTimestamp || entry.ts || (ctx.now ?? Date.now());
  entry.relativeTimeHint = entry.relativeTimeHint || entry.timeline?.relativeOrder || '';
  return entry;
}

/** Turns since the entry's event, or null when either turn is unknown. */
function temporalGap(entry: Entry, currentTurn: number): number | null {
  const eventTurn = entry.eventTurn || entry.timeline?.eventTurn || entry.createdTurn;
  if (!eventTurn || !currentTurn) {
    return null;
  }
  return Math.max(0, currentTurn - eventTurn);
}

// Ranking components, each 0 to 1

export function graphOverlapScore(entry: Entry, activeNames: Array<string>): number {
  const active = strings(activeNames).map((name) => name.toLowerCase());
  if (!active.length) {
    return 0;
  }
  const entities = inferEntryEntities(entry).map((name) => name.toLowerCase());
  if (!entities.length) {
    return 0;
  }
  const hits = active.filter((a) =>
    entities.some((e) => e === a || e.includes(a) || a.includes(e)),
  ).length;
  return Math.min(1, hits / active.length);
}

export function relationshipGraphScore(entry: Entry, activeNames: Array<string>): number {
  let score = 0;
  if (isRelationship(entry)) {
    score += 0.45;
  }
  if (entry.callState || entry.call || entry.callHistory) {
    score += 0.25;
  }
  score += graphOverlapScore(entry, activeNames) * 0.35;
  const relations = entry.relations?.length || 0;
  if (relations) {
    score += Math.min(0.2, relations * 0.05);
  }
  return Math.min(1, score);
}

export function unresolvedPriorityScore(entry: Entry): number {
  const detail = entry.detail || {};
  const status = (entry.state || detail.status || detail.current_status || '').toLowerCase();
  let score = 0;
  if (isPromise(entry)) {
    score += 0.55;
  }
  if (/pending|open|unresolved|미해결|보류|진행|약속/.test(status)) {
    score += 0.35;
  }
  if (entry.cond || detail.condition) {
    score += 0.2;
  }
  if (entry.eventHistory?.length) {
    score += 0.1;
  }
  return Math.min(1, score);
}

export function maintenanceRecallScore(
  entry: Entry,
  currentTurn: number,
  config?: DecayConfig,
): number {
  if (entry.lastMentionedTurn == null || !currentTurn) {
    return 0;
  }
  return calcReinjectionScore(
    Math.max(0, currentTurn - entry.lastMentionedTurn),
    entry.type || '',
    config,
    entry,
  );
}

export function temporalRecencyScore(entry: Entry, currentTurn: number): number {
  const gap = temporalGap(entry, currentTurn);
  if (gap == null) {
    return 0;
  }
  if (entry.anchor) {
    return 1;
  }
  const recency = Math.exp((-gap * Math.LN2) / 12);
  return Math.min(1, recency + unresolvedPriorityScore(entry) * 0.35);
}

// Continuity hints

function buildTemporalHint(entry: Entry, currentTurn: number): string {
  const gap = temporalGap(entry, currentTurn);
  const eventTurn = entry.eventTurn || entry.timeline?.eventTurn || entry.createdTurn || 0;
  const rawScene = entry.sceneId || entry.timeline?.sceneLabel || '';
  const rawArc = entry.arcId || entry.rootId || '';
  const scene = rawScene && !rawScene.startsWith('chat:') ? rawScene : '';
  const arc = rawArc && !String(rawArc).startsWith('chat:') ? rawArc : '';
  if (!eventTurn && !scene && !arc) {
    return '';
  }
  const parts: Array<string> = [];
  if (gap != null && gap > 0) {
    parts.push(`현재보다 약 ${gap}턴 앞선 설정`);
  } else if (gap === 0) {
    parts.push('현재 장면과 이어지는 설정');
  } else {
    parts.push('이전 저장 설정');
  }
  if (scene) {
    parts.push(`장면: ${scene}`);
  }
  if (arc) {
    parts.push(`흐름: ${arc}`);
  }
  return `[과거/연속성 참고: ${entry.name} — ${parts.join('; ')}]`;
}

function buildRelationDeltaHint(entry: Entry): string {
  const last = entry.callHistory?.[entry.callHistory.length - 1];
  if (!last?.from || !last.to || !last.term) {
    return '';
  }
  const previous = last.prevTerm ? `, 이전 호칭 '${last.prevTerm}'` : '';
  return `[호칭 변화: ${last.from}가 ${last.to}를 '${last.term}'라고 부름${previous}]`;
}

/** Lines on how each entry relates to the current turn, as many as fit in `budget` UTF-16 units. */
export function formatTemporalHints(
  entries: Array<Entry>,
  opts: { currentTurn?: number; budget?: number } = {},
): string {
  const currentTurn = opts.currentTurn || 0;
  const budget = opts.budget || 120;
  const lines: Array<string> = [];
  if (currentTurn) {
    lines.push('[현재 맥락: 이번 응답에서 참고할 연속성 정보]');
  }
  for (const entry of entries) {
    for (const line of [buildRelationDeltaHint(entry), buildTemporalHint(entry, currentTurn)]) {
      if (!line) {
        continue;
      }
      if (lines.concat(line).join('\n').length > budget) {
        return lines.join('\n');
      }
      lines.push(line);
    }
  }
  return lines.join('\n');
}

// Recalling timeline events

const RECALL_CUES = [
  '그때',
  '전에',
  '기억',
  '지난번',
  '처음',
  '이후',
  '그 후',
  '그날',
  '예전',
  '아까',
  '방금',
  '지난',
  '앞서',
  '이전',
  '나중',
  '다시',
  '재회',
  '약속',
  'remember',
  'before',
  'after',
  'last time',
  'first time',
  'back then',
  'previously',
];

/** How strongly a text asks about the past, 0 to 1. */
export function temporalRecallCueScore(text: string): number {
  const raw = text.toLowerCase();
  if (!raw) {
    return 0;
  }
  let score = 0;
  for (const cue of RECALL_CUES) {
    const hit = /^[\u0020-\u007e]+$/.test(cue) ? hasAsciiWord(raw, cue) : raw.includes(cue);
    if (hit) {
      score += cue.length >= 4 ? 0.22 : 0.16;
    }
  }
  return Math.min(1, score);
}

function temporalTokenize(text: string): Array<string> {
  const raw = text.toLowerCase();
  const parts = raw
    .split(/[\s,.!?;:"'()[\]{}<>/\\|]+/)
    .map((part) => part.trim())
    .filter((part) => part.length >= 2);
  return unique(parts.concat(raw.match(/[가-힣]{2,}|[\u4e00-\u9fff]{2,}/g) || []));
}

function temporalFieldTerms(entry: Entry): Array<string> {
  const summary = levelsOf(entry.summary);
  return strings([
    ...(entry.triggers || []),
    ...(entry.recallTriggers || []),
    ...(entry.participants || []),
    ...(entry.entities || []),
    ...(entry.linkedLore || []),
    ...(entry.actions || []),
    ...(entry.hooks || []),
    ...(entry.locations || []),
    entry.title,
    entry.name,
    entry.location,
    entry.when?.anchor,
    entry.when?.inferredOrder,
    summary.micro,
    summary.compact,
    ...Object.entries(entry.emotions || {}).flatMap(([name, values]) => [
      name,
      ...(Array.isArray(values) ? values : []),
    ]),
  ]);
}

/** `poolTokens` are the pool's, which callers work out once for all entries. */
function temporalTermOverlap(
  entry: Entry,
  pool: string,
  poolTokens: Array<string>,
): { score: number; matched: Array<string> } {
  if (!pool) {
    return { score: 0, matched: [] };
  }
  const terms = temporalFieldTerms(entry);
  const matched: Array<string> = [];
  for (const raw of terms) {
    const term = raw.toLowerCase();
    if (term.length < 2) {
      continue;
    }
    if (term.includes('&&')) {
      const parts = term
        .split('&&')
        .map((part) => part.trim())
        .filter(Boolean);
      if (parts.length && parts.every((part) => pool.includes(part))) {
        matched.push(raw);
      }
    } else if (pool.includes(term)) {
      matched.push(raw);
    }
  }
  const direct = Math.min(1, matched.length * 0.18);
  const tokenHits = temporalTokenize(terms.join(' ')).filter(
    (token) =>
      poolTokens.includes(token) ||
      poolTokens.some((p) => p.length >= 2 && (p.includes(token) || token.includes(p))),
  ).length;
  const fuzzy = Math.min(0.45, tokenHits * 0.06);
  return { score: Math.min(1, direct + fuzzy), matched: unique(matched).slice(0, 6) };
}

function temporalAnchorMatchScore(entry: Entry, pool: string): number {
  const anchors = strings([
    entry.when?.anchor,
    entry.when?.inferredOrder,
    entry.relativeTimeHint,
    entry.timeline?.sceneLabel,
  ]);
  if (!anchors.length || !pool) {
    return 0;
  }
  let score = 0;
  for (const anchor of anchors) {
    const lower = anchor.toLowerCase();
    if (lower.length >= 2 && pool.includes(lower)) {
      score = Math.max(score, 0.7);
    }
    if (temporalTokenize(lower).some((token) => pool.includes(token))) {
      score = Math.max(score, 0.35);
    }
  }
  return Math.min(1, score);
}

export interface TemporalRecallCandidate {
  entry: LoreEntry;
  score: number;
  matchedTriggers: Array<string>;
  components: {
    cue: number;
    overlap: number;
    anchor: number;
    entity: number;
    recency: number;
    unresolved: number;
  };
}

export interface TemporalRecall {
  candidates: Array<TemporalRecallCandidate>;
  /** Whether the text asks about the past at all. */
  hasCue: boolean;
  cueScore: number;
  pool: string;
}

/** The timeline events that the user's message and the last few messages point back to, best first. */
export function resolveTemporalRecall(
  userInput: string,
  recentMsgs: Array<ChatMessage>,
  entries: Array<LoreEntry>,
  opts: { currentTurn?: number; limit?: number; activeNames?: Array<string>; range?: number } = {},
): TemporalRecall {
  const currentTurn = opts.currentTurn || 0;
  const activeNames = opts.activeNames || [];
  const tail = recentMsgs
    .slice(-(opts.range || 4))
    .map((m) => m.message)
    .join(' ');
  const pool = `${userInput} ${tail}`.toLowerCase();
  const cue = temporalRecallCueScore(pool);
  const poolTokens = temporalTokenize(pool);

  const candidates: Array<TemporalRecallCandidate> = [];
  for (const entry of entries) {
    if (!isTimelineEvent(entry) || entry.enabled === false) {
      continue;
    }
    const overlap = temporalTermOverlap(entry, pool, poolTokens);
    const anchor = temporalAnchorMatchScore(entry, pool);
    const entity = graphOverlapScore(entry, activeNames);
    const recency = temporalRecencyScore(entry, currentTurn);
    const unresolved = unresolvedPriorityScore(entry);
    let score =
      cue * 0.22 +
      overlap.score * 0.38 +
      anchor * 0.22 +
      entity * 0.1 +
      recency * 0.05 +
      unresolved * 0.08;
    if (!cue && overlap.score < 0.22 && anchor < 0.35) {
      score *= 0.35;
    }
    if (score <= 0.08) {
      continue;
    }
    candidates.push({
      entry,
      score: Math.min(1, score),
      matchedTriggers: overlap.matched,
      components: { cue, overlap: overlap.score, anchor, entity, recency, unresolved },
    });
  }
  candidates.sort((a, b) => b.score - a.score);
  return { candidates: candidates.slice(0, opts.limit || 4), hasCue: cue > 0, cueScore: cue, pool };
}

// How characters address each other

interface CallState {
  currentTerm: string;
  previousTerms: Array<string>;
  tone: string;
  scope: string;
  lastChangedTurn: number;
  confidence: number | undefined;
  reason: string;
}

export interface HonorificMatrix {
  /** matrix[from][to] is what `from` calls `to` now. */
  matrix: Record<string, Record<string, string>>;
  /** The term before the current one, by "from→to". */
  prevMap: Partial<Record<string, string>>;
  states: Partial<Record<string, CallState>>;
}

function parseCallKey(key: string): { from: string; to: string } | null {
  const match = key.match(/^(.+?)→(.+?)$/);
  return match ? { from: match[1], to: match[2] } : null;
}

function normalizeCallState(raw: string | CallTerm, fallbackTerm?: string): CallState {
  const source: CallTerm = typeof raw === 'string' ? { currentTerm: raw } : raw;
  const currentTerm = source.currentTerm || source.term || fallbackTerm || '';
  return {
    currentTerm,
    previousTerms: unique(source.previousTerms).filter((term) => term !== currentTerm),
    tone: source.tone || '',
    scope: source.scope || '',
    lastChangedTurn: source.lastChangedTurn || 0,
    confidence: source.confidence,
    reason: source.reason || '',
  };
}

function isActiveCallPair(from: string, to: string, activeNames: Array<string>): boolean {
  if (activeNames.length === 0) {
    return true;
  }
  return (
    activeNames.some((n) => from.includes(n) || n.includes(from)) ||
    activeNames.some((n) => to.includes(n) || n.includes(to))
  );
}

/** Collects, from the relationship entries, what the active characters call each other. */
export function buildHonorificMatrix(
  entries: Array<Entry>,
  activeNames: Array<string>,
): HonorificMatrix {
  const matrix: HonorificMatrix['matrix'] = {};
  const prevMap: HonorificMatrix['prevMap'] = {};
  const states: HonorificMatrix['states'] = {};

  function set(key: string, raw: string | CallTerm, fallbackTerm?: string): void {
    const pair = parseCallKey(key);
    if (!pair || !isActiveCallPair(pair.from, pair.to, activeNames)) {
      return;
    }
    const state = normalizeCallState(raw, fallbackTerm);
    if (!state.currentTerm) {
      return;
    }
    if (!(pair.from in matrix)) {
      matrix[pair.from] = {};
    }
    matrix[pair.from][pair.to] = state.currentTerm;
    states[`${pair.from}→${pair.to}`] = state;
  }

  for (const entry of entries) {
    if (!isRelationship(entry)) {
      continue;
    }

    for (const [key, term] of Object.entries(entry.call || entry.detail?.nicknames || {})) {
      set(key, term, term);
    }
    for (const [key, state] of Object.entries(entry.callState || entry.detail?.callState || {})) {
      set(key, state, typeof state === 'string' ? state : state.currentTerm || state.term);
    }

    const byKey = new Map<string, Array<CallChange & { term: string }>>();
    for (const item of entry.callHistory || []) {
      if (
        !item.from ||
        !item.to ||
        !item.term ||
        !isActiveCallPair(item.from, item.to, activeNames)
      ) {
        continue;
      }
      const key = `${item.from}→${item.to}`;
      byKey.set(key, [...(byKey.get(key) || []), { ...item, term: item.term }]);
    }
    byKey.forEach((changes, key) => {
      const calls = changes.sort((a, b) => (a.turn || 0) - (b.turn || 0));
      const last = calls[calls.length - 1];
      const previousTerms = Array.from(
        new Set(
          calls
            .slice(0, -1)
            .map((call) => call.term)
            .filter((term) => term !== last.term),
        ),
      );
      if (previousTerms.length) {
        prevMap[key] = previousTerms[previousTerms.length - 1];
      }
      set(
        key,
        {
          currentTerm: last.term,
          previousTerms,
          tone: last.tone,
          scope: last.scope,
          lastChangedTurn: last.turn,
          confidence: last.confidence,
          reason: last.reason,
        },
        last.term,
      );
    });
  }
  return { matrix, prevMap, states };
}

/** One line listing who calls whom what, cut to `budget` UTF-16 units. */
export function formatHonorificMatrix(result: HonorificMatrix, budget: number): string {
  const { matrix, prevMap, states } = result;
  const lines: Array<string> = [];
  Object.entries(matrix).forEach(([from, targets]) => {
    Object.entries(targets).forEach(([to, honorific]) => {
      const key = `${from}→${to}`;
      const state =
        states[key] ||
        normalizeCallState(
          { currentTerm: honorific, previousTerms: prevMap[key] ? [prevMap[key]] : [] },
          honorific,
        );
      const current = state.currentTerm || honorific;
      if (!current) {
        return;
      }
      const previous = unique([...state.previousTerms, prevMap[key]]).filter(
        (term) => term !== current,
      );
      let line = `${from}는 ${to}를 '${current}'라고 부름`;
      if (previous.length) {
        line += ` (이전 호칭 ${previous[previous.length - 1]}은 참고만)`;
      }
      lines.push(line);
    });
  });
  let out = lines.length ? `[호칭] ${lines.join('; ')}` : '';
  if (out.length > budget) {
    out = `${out.slice(0, Math.max(0, budget - 1)).replace(/[;,(][^;,(]*$/, '')}…`;
  }
  return out;
}

// How many turns the chat model itself remembers

function estimateTextTokens(text: string): number {
  if (!text) {
    return 0;
  }
  const cjk = (text.match(/[\u3040-\u30ff\u3400-\u9fff\uac00-\ud7af]/g) || []).length;
  return Math.max(1, Math.ceil(cjk * 0.9 + (text.length - cjk) / 4));
}

export interface AiMemoryConfig {
  aiMemoryTurns?: number;
  adaptiveAiMemory?: boolean;
  nativeContextMinTurns?: number;
  nativeContextMaxTurns?: number;
  nativeContextTokenBudget?: number;
}

/** Estimates how many user turns fit in the chat model's context, from the size of recent messages. */
export function deriveAiMemoryTurns(
  recentMsgs: Array<ChatMessage>,
  config: AiMemoryConfig = {},
): number {
  const fallback = Math.max(1, config.aiMemoryTurns || CORE_DEFAULTS.aiMemoryTurns);
  if (config.adaptiveAiMemory === false || !recentMsgs.length) {
    return fallback;
  }
  const minTurns = Math.max(1, config.nativeContextMinTurns || CORE_DEFAULTS.nativeContextMinTurns);
  const maxTurns = Math.max(
    minTurns,
    config.nativeContextMaxTurns || CORE_DEFAULTS.nativeContextMaxTurns,
  );
  const budget = Math.max(
    1000,
    config.nativeContextTokenBudget || CORE_DEFAULTS.nativeContextTokenBudget,
  );
  let used = 0;
  let userTurns = 0;
  let messagesSeen = 0;
  for (let i = recentMsgs.length - 1; i >= 0; i--) {
    const msg = recentMsgs[i];
    const tokens = estimateTextTokens(msg.message) + 6;
    if (messagesSeen > 0 && used + tokens > budget) {
      break;
    }
    used += tokens;
    messagesSeen++;
    if (msg.role.toLowerCase() === 'user') {
      userTurns++;
    }
    if (userTurns >= maxTurns) {
      break;
    }
  }
  const inferred = userTurns || Math.ceil(messagesSeen / 2) || fallback;
  return Math.max(minTurns, Math.min(maxTurns, inferred));
}
