// Turns the chosen entries into the text that goes into the user's message, within Crack's
// 2,000-character input limit. Gives the same result as the userscript's core-format.js;
// test/parity.test.ts checks that.
import { CORE_DEFAULTS } from '../defaults.ts';
import { charLen } from '../util.ts';
import type { LoreEntry, SummaryLevels, TemporalDecision } from '../types.ts';
import { isTimelineEvent, summaryAt } from './memory.ts';

export type Level = keyof SummaryLevels;

function chars(text: string): Array<string> {
  return Array.from(text);
}

const summaryTier = (entry: LoreEntry, level: Level) => summaryAt(entry.summary, level);

function callStatePairs(entry: LoreEntry, limit = 2): string {
  const out: Array<string> = [];
  for (const [pair, value] of Object.entries(entry.callState || {})) {
    const term = typeof value === 'string' ? value : value.currentTerm || value.term;
    if (!term) {
      continue;
    }
    const scope = typeof value === 'object' && value.scope ? `@${value.scope}` : '';
    out.push(`${pair}:${term}${scope}`);
    if (out.length >= limit) {
      break;
    }
  }
  return out.join('/');
}

const TYPE_ABBREVIATIONS: Record<string, string> = {
  character: 'Char',
  identity: 'Char',
  relationship: 'Rel',
  promise: 'Prom',
  location: 'Loc',
  event: 'Evt',
  timeline_event: 'Time',
  item: 'Item',
  concept: 'Sys',
  setting: 'Sys',
};

const nicknamePairs = (entry: LoreEntry) => Object.entries(entry.detail?.nicknames || {});

function formatFull(entry: LoreEntry): string {
  if (entry.inject?.full) {
    let line = `[${entry.name}|${entry.state || entry.type}] ${entry.inject.full}`;
    if (entry.call) {
      line += ` Call:${Object.entries(entry.call)
        .map(([pair, term]) => `${pair}:${term}`)
        .join('/')}`;
    } else {
      const callState = callStatePairs(entry);
      if (callState) {
        line += ` Call:${callState}`;
      }
    }
    return line;
  }
  const detail = entry.detail || {};
  const abbreviation = TYPE_ABBREVIATIONS[entry.type] || '';
  const status = detail.current_status || detail.status || '';
  let line = abbreviation ? `[${abbreviation}:${entry.name}` : `[${entry.name}`;
  if (status) {
    line += `|${status}`;
  }
  line += ']';
  const summary = summaryTier(entry, 'full');
  if (summary) {
    line += ` ${charLen(summary) > 90 ? `${chars(summary).slice(0, 87).join('')}...` : summary}`;
  }
  const nicknames = nicknamePairs(entry);
  if (nicknames.length > 0) {
    line += ` Call:${nicknames
      .map(([pair, term]) => {
        const match = pair.match(/^(.+?)→(.+?)$/);
        return match ? `${match[1]}->${match[2]}:${term}` : `${pair}:${term}`;
      })
      .join(', ')}`;
  }
  if (entry.type === 'promise' && detail.condition) {
    line += ` Cond:${chars(detail.condition).slice(0, 25).join('')}`;
  }
  return line;
}

function formatCompact(entry: LoreEntry): string {
  if (entry.inject?.compact) {
    return `${entry.name}|${entry.state || ''}: ${entry.inject.compact}`;
  }
  const detail = entry.detail || {};
  const status = detail.current_status || detail.status || '';
  let line = entry.name;
  if (status) {
    line += `|${status}`;
  }
  line += ':';
  const summary = summaryTier(entry, 'compact');
  if (summary) {
    line += ` ${charLen(summary) > 45 ? `${chars(summary).slice(0, 42).join('')}...` : summary}`;
  }
  if (detail.nicknames) {
    const nicknames = nicknamePairs(entry);
    if (nicknames.length > 0) {
      // Keep who uses the term; the addressee is this entry itself.
      line += ` Call:${nicknames
        .slice(0, 2)
        .map(([pair, term]) => {
          const match = pair.match(/^(.+?)→(.+?)$/);
          return match ? `${match[1]}→${term}` : term;
        })
        .join('/')}`;
    }
  } else {
    const callState = callStatePairs(entry, 2);
    if (callState) {
      line += ` Call:${callState}`;
    }
  }
  if (entry.type === 'promise' && detail.status) {
    line += `[${detail.status}]`;
  }
  return line;
}

function formatMicro(entry: LoreEntry): string {
  if (entry.inject?.micro) {
    return entry.inject.micro;
  }
  const detail = entry.detail || {};
  const summary = summaryTier(entry, 'micro');
  const value =
    detail.current_status ||
    detail.status ||
    (summary ? chars(summary).slice(0, 25).join('') : entry.type);
  const nicknames = nicknamePairs(entry);
  return `${entry.name}=${value}${nicknames.length > 0 ? `/${nicknames[0][1]}` : ''}`;
}

export function formatEntryAtLevel(entry: LoreEntry, level: Level): string {
  if (level === 'full') {
    return formatFull(entry);
  }
  if (level === 'compact') {
    return formatCompact(entry);
  }
  return formatMicro(entry);
}

/** Whom an entry is about, so entries about the same character are listed together. */
function bundleGroupKey(entry: LoreEntry, activeNames: Array<string>): string {
  if (entry.type === 'character' || entry.type === 'identity') {
    return entry.name;
  }
  if (entry.type === 'rel' || entry.type === 'relationship') {
    let parties = entry.parties || entry.detail?.parties;
    if (!parties || parties.length < 2) {
      const separator = entry.name.includes('↔') ? '↔' : entry.name.includes('&') ? '&' : '';
      if (separator) {
        parties = entry.name
          .split(separator)
          .map((part) => part.trim())
          .filter(Boolean);
      }
    }
    if (parties?.length) {
      const active = parties.find((party) =>
        activeNames.some((name) => name === party || party.includes(name) || name.includes(party)),
      );
      return active || parties[0];
    }
  }
  if (entry.type === 'promise' || entry.type === 'prom') {
    const match = entry.name.match(/^([^:[→—-]+)/);
    if (match) {
      return match[1].trim();
    }
  }
  return entry.name;
}

function entryPriority(entry: LoreEntry, index: number, activeNames: Array<string>): number {
  let score = (entry.imp || 5) * 3 + (entry.emo || 5) * 2 + (entry.sur || 5);
  if (entry.anchor) {
    score += 1000;
  }
  if (entry.type === 'promise' || entry.type === 'prom') {
    score += 80;
  }
  if (entry.type === 'relationship' || entry.type === 'rel') {
    score += 60;
  }
  if (isTimelineEvent(entry)) {
    score += 70;
    if (entry._temporalJudge?.recall) {
      score += 80;
    }
    score += (entry._nway?.timelineRecall || 0) * 90;
  }
  if (entry.state === 'pending' || entry.detail?.status === 'pending') {
    score += 40;
  }
  if (entry.callState || entry.call) {
    score += 25;
  }
  if (entry.eventHistory?.length) {
    score += 20;
  }
  if (entry.isCurrentArc) {
    score += 25;
  }
  if (entry._nway) {
    score +=
      (entry._nway.unresolved || 0) * 50 +
      (entry._nway.activeEntity || 0) * 35 +
      (entry._nway.relationshipGraph || 0) * 35 +
      (entry._nway.temporal || 0) * 25;
  }
  const entities = entry.entities || entry.parties || entry.detail?.parties || [];
  if (
    entities.some((entity) =>
      activeNames.some((name) => entity === name || entity.includes(name) || name.includes(entity)),
    )
  ) {
    score += 45;
  }
  return score - index * 2;
}

// Timeline events

function timelineSummary(entry: LoreEntry, level: Level): string {
  const summary = entry.summary;
  if (typeof summary === 'object') {
    return (
      summary[level] ||
      summary.compact ||
      summary.full ||
      summary.micro ||
      entry.title ||
      entry.name
    );
  }
  return summary || entry.inject?.compact || entry.title || entry.name;
}

function timelineWhenLabel(entry: LoreEntry, currentTurn: number): string {
  const when = entry.when || {};
  const anchor = when.anchor || entry.relativeTimeHint || entry.timeline?.sceneLabel;
  if (anchor) {
    return anchor;
  }
  const eventTurn = when.turnEnd || when.turnStart || entry.eventTurn || entry.timeline?.eventTurn;
  if (eventTurn && currentTurn && currentTurn > eventTurn) {
    return `약 ${currentTurn - eventTurn}턴 전`;
  }
  if (eventTurn && currentTurn && currentTurn === eventTurn) {
    return '현재 장면과 이어짐';
  }
  return '';
}

function formatTimelineEventAtLevel(entry: LoreEntry, level: Level, currentTurn: number): string {
  const when = timelineWhenLabel(entry, currentTurn);
  const participants = (entry.participants || []).slice(0, 4).join('·');
  const location = entry.location ? `@${entry.location}` : '';
  if (level === 'micro') {
    return [when, participants, location, timelineSummary(entry, 'micro')]
      .filter(Boolean)
      .join(' ');
  }

  const hooks = (entry.hooks || []).slice(0, level === 'full' ? 3 : 1).join('/');
  const actions = (entry.actions || []).slice(0, level === 'full' ? 4 : 2).join('/');
  let line = '';
  if (when) {
    line += `${when} — `;
  }
  if (participants || location) {
    line += `[${[participants, location].filter(Boolean).join(' ')}] `;
  }
  line += timelineSummary(entry, level) || '과거 사건';
  const tail: Array<string> = [];
  if (actions) {
    tail.push(`행동:${actions}`);
  }
  if (hooks) {
    tail.push(`후크:${hooks}`);
  }
  if (tail.length) {
    line += ` (${tail.join('; ')})`;
  }
  return line;
}

function trimToBudget(text: string, budget: number): string {
  if (charLen(text) <= budget) {
    return text;
  }
  if (budget <= 3) {
    return '';
  }
  return `${chars(text)
    .slice(0, budget - 3)
    .join('')}...`;
}

/** How an event was shortened to fit the block. */
export type CompressionAction =
  | { eventId: string; action: 'trim' | 'downgrade'; from: string; to: string }
  | { eventId: string; action: 'drop'; reason: string };

export interface TemporalRecallBlock {
  text: string;
  entries: Array<LoreEntry>;
  usedChars: number;
  eventIds: Array<string>;
  mode: string;
  level: string;
  compressionActions: Array<CompressionAction>;
  droppedEventIds: Array<string>;
}

/** What tells timeline events apart in one injection. */
export function eventIdOf(entry: LoreEntry): string {
  return entry.eventId || String(entry.id);
}

/** The block that reminds the model of past events, shortening or dropping events to fit the budget. */
export function buildTemporalRecallBlock(
  entries: Array<LoreEntry>,
  opts: {
    decision?: TemporalDecision;
    mode?: string;
    depth?: string;
    budget?: number;
    maxEvents?: number;
    currentTurn?: number;
    compressionEnabled?: boolean;
    minCompressedChars?: number;
  } = {},
): TemporalRecallBlock {
  const events = entries.filter(isTimelineEvent);
  if (!events.length) {
    return {
      text: '',
      entries: [],
      usedChars: 0,
      eventIds: [],
      mode: 'none',
      level: 'none',
      compressionActions: [],
      droppedEventIds: [],
    };
  }

  const decision = opts.decision || {};
  const mode = opts.mode || decision.mode || 'compact_timeline';
  const depth =
    opts.depth || decision.wantedDepth || (mode === 'specific_event' ? 'detail' : 'compact');
  const budget = Math.max(0, opts.budget || decision.maxChars || CORE_DEFAULTS.temporalHintChars);
  const maxEvents = Math.max(1, opts.maxEvents || (mode === 'specific_event' ? 3 : 2));
  const compressionEnabled = opts.compressionEnabled !== false;
  const currentTurn = opts.currentTurn || 0;

  const preferred: Level = depth === 'detail' ? 'full' : depth === 'micro' ? 'micro' : 'compact';
  const fallbacks: Array<Level> =
    preferred === 'full'
      ? ['full', 'compact', 'micro']
      : preferred === 'compact'
        ? ['compact', 'micro']
        : ['micro'];
  const levels = compressionEnabled ? fallbacks : [preferred];

  const selected = new Set(decision.eventIds);
  const rows = events
    .map((entry, index) => {
      const importance = entry.importance ?? entry.imp ?? 5;
      const emotion = entry.emotional ?? entry.emo ?? 5;
      const hook = entry.hooks?.length ? 1 : 0;
      const judged = entry._temporalJudge?.recall ? 1 : 0;
      return {
        entry,
        id: eventIdOf(entry),
        priority: importance * 3 + emotion * 2 + hook * 4 + judged * 12 - index * 0.1,
      };
    })
    .sort(
      (a, b) =>
        (selected.has(b.id) ? 1 : 0) - (selected.has(a.id) ? 1 : 0) || b.priority - a.priority,
    )
    .slice(0, maxEvents);

  const header =
    mode === 'specific_event'
      ? '[시간축 회상 — 직접 언급된 과거 사건]'
      : mode === 'unresolved_hook'
        ? '[시간축 회상 — 이어질 미해결 사건]'
        : '[시간축 회상]';
  const lines = [header];
  const included: Array<LoreEntry> = [];
  const compressionActions: Array<CompressionAction> = [];
  const droppedEventIds: Array<string> = [];

  for (const row of rows) {
    let picked = '';
    let pickedLevel = '';
    for (const level of levels) {
      const line = `- ${formatTimelineEventAtLevel(row.entry, level, currentTurn)}`;
      if (charLen(lines.concat(line).join('\n')) <= budget) {
        picked = line;
        pickedLevel = level;
        break;
      }
    }
    if (!picked && compressionEnabled) {
      const room = budget - charLen(lines.join('\n')) - 2;
      if (room >= Math.max(30, opts.minCompressedChars || 40)) {
        picked = trimToBudget(
          `- ${formatTimelineEventAtLevel(row.entry, 'micro', currentTurn)}`,
          room,
        );
        pickedLevel = 'micro-trimmed';
      }
    }
    if (picked) {
      lines.push(picked);
      included.push(row.entry);
      if (pickedLevel !== preferred) {
        compressionActions.push({
          eventId: row.id,
          action: pickedLevel === 'micro-trimmed' ? 'trim' : 'downgrade',
          from: preferred,
          to: pickedLevel,
        });
      }
    } else {
      droppedEventIds.push(row.id);
      compressionActions.push({ eventId: row.id, action: 'drop', reason: 'temporal_budget' });
    }
  }

  const text = lines.length > 1 ? lines.join('\n') : '';
  return {
    text,
    entries: included,
    usedChars: charLen(text),
    eventIds: included.map(eventIdOf).filter(Boolean),
    mode,
    level: included.length ? preferred : 'none',
    compressionActions,
    droppedEventIds,
  };
}

// The injection as a whole

interface LorePlan {
  text: string;
  included: Array<LoreEntry>;
  usedChars: number;
  level: string;
  downgraded: Array<{ name: string; from: string; to: string }>;
  dropped: Array<{ name: string; reason: string }>;
  bundledCount: number;
  budgetPlan: Record<string, number>;
}

/** Lists entries by priority, each at the most detailed level that still fits the budget. */
function buildLoreBudgetPlan(
  entries: Array<LoreEntry>,
  budget: number,
  bundleByEntity: boolean,
  activeNames: Array<string>,
): LorePlan {
  let ordered = entries
    .map((entry, index) => ({ entry, priority: entryPriority(entry, index, activeNames) }))
    .sort((a, b) => b.priority - a.priority);
  let bundledCount = 0;
  if (bundleByEntity && ordered.length > 1) {
    // Put entries about the same character next to each other. The rows are already sorted, so a
    // group's first row is its best and groups in order of first appearance are ordered by it.
    const groups = new Map<string, typeof ordered>();
    for (const row of ordered) {
      const key = bundleGroupKey(row.entry, activeNames);
      const group = groups.get(key);
      if (group) {
        group.push(row);
      } else {
        groups.set(key, [row]);
      }
    }
    bundledCount = ordered.length - groups.size;
    ordered = Array.from(groups.values()).flat();
  }

  const lines: Array<string> = [];
  const included: Array<LoreEntry> = [];
  const downgraded: LorePlan['downgraded'] = [];
  const dropped: LorePlan['dropped'] = [];
  let used = 0;
  for (const row of ordered) {
    const preferred: Level =
      row.priority >= 120 ? 'full' : row.priority >= 75 ? 'compact' : 'micro';
    const levels: Array<Level> =
      preferred === 'full'
        ? ['full', 'compact', 'micro']
        : preferred === 'compact'
          ? ['compact', 'micro']
          : ['micro'];
    let picked = '';
    let pickedLevel = '';
    for (const level of levels) {
      const line = formatEntryAtLevel(row.entry, level);
      if (line && used + charLen(line) + 1 <= budget) {
        picked = line;
        pickedLevel = level;
        break;
      }
    }
    if (picked) {
      lines.push(picked);
      included.push(row.entry);
      used += charLen(picked) + 1;
      if (pickedLevel !== preferred) {
        downgraded.push({ name: row.entry.name, from: preferred, to: pickedLevel });
      }
    } else {
      dropped.push({ name: row.entry.name, reason: 'budget' });
    }
  }
  return {
    text: lines.join('\n'),
    included,
    usedChars: used,
    level: included.length ? (downgraded.length ? 'planned+downgraded' : 'planned') : 'none',
    downgraded,
    dropped,
    bundledCount,
    budgetPlan: {
      loreBudget: budget,
      used,
      candidates: entries.length,
      included: included.length,
      dropped: dropped.length,
    },
  };
}

export interface BudgetConfig {
  sceneTagChars?: number;
  temporalRecallChars?: number;
  honorificMatrixChars?: number;
  temporalHintChars?: number;
  loreBudgetMax?: number;
  bundleByEntity?: boolean;
}

export interface InjectionInput {
  userInput: string;
  maxInputChars?: number;
  entries: Array<LoreEntry>;
  activeNames?: Array<string>;
  sceneTag?: string;
  honorifics?: string;
  temporalHints?: string;
  temporalRecallBlock?: string;
  config?: BudgetConfig;
  prefix?: string;
  suffix?: string;
}

export interface InjectionPlan {
  /** The injected block without its wrapper. */
  text: string;
  /** The block to add to the user's message, or '' when nothing is injected. */
  injected: string;
  included: Array<LoreEntry>;
  usedChars: number;
  level: string;
  downgraded: LorePlan['downgraded'];
  dropped: LorePlan['dropped'];
  budgetPlan: Record<string, number>;
  /** Length of the final message. */
  finalChars: number;
  reason: string;
  sections?: Record<string, number>;
  bundledCount?: number;
}

/**
 * Plans the injected block so the final message stays within the input limit: the fixed sections
 * first, each capped, then as much lore as fits. Cancels the injection when even the fixed
 * sections do not fit.
 */
export function planInjectionBudget(input: InjectionInput): InjectionPlan {
  const { userInput, maxInputChars = 2000, entries, activeNames = [], config = {} } = input;
  const prefix = input.prefix ?? CORE_DEFAULTS.prefix;
  const suffix = input.suffix ?? CORE_DEFAULTS.suffix;
  const userChars = charLen(userInput);
  const wrapperOverhead = charLen(`\n${prefix}\n\n${suffix}\n`) + 2;
  let available = maxInputChars - userChars - wrapperOverhead;
  const cancelled = (reason: string): InjectionPlan => ({
    text: '',
    injected: '',
    included: [],
    usedChars: 0,
    level: 'none',
    downgraded: [],
    dropped: [],
    budgetPlan: {},
    finalChars: userChars,
    reason,
  });
  if (available < 20) {
    return cancelled('no_space_after_user_and_wrapper');
  }

  const sections: Array<{ key: string; text: string }> = [];
  function addSection(key: string, text: string | undefined, max: number): void {
    if (!text || available <= 0) {
      return;
    }
    const capped = trimToBudget(text, Math.min(max, available));
    if (!capped) {
      return;
    }
    sections.push({ key, text: capped });
    available -= charLen(capped) + 1;
  }
  addSection('scene', input.sceneTag, config.sceneTagChars || 90);
  addSection('temporalRecall', input.temporalRecallBlock, config.temporalRecallChars || 450);
  addSection(
    'honorifics',
    input.honorifics,
    config.honorificMatrixChars || CORE_DEFAULTS.honorificMatrixChars,
  );
  addSection(
    'temporal',
    input.temporalHints,
    config.temporalHintChars || CORE_DEFAULTS.temporalHintChars,
  );

  // Every section and lore line was charged its length plus a newline, and joining them uses one
  // newline fewer, so the block fits what remained after the message and the wrapper.
  const loreBudget = Math.max(
    0,
    Math.min(available, config.loreBudgetMax || CORE_DEFAULTS.loreBudgetMax),
  );
  const lore = buildLoreBudgetPlan(
    entries,
    loreBudget,
    config.bundleByEntity !== false,
    activeNames,
  );
  const body = [...sections.map((section) => section.text), lore.text].filter(Boolean).join('\n');
  const injected = body ? `\n${prefix}\n${body}\n${suffix}\n` : '';
  const finalChars = userChars + charLen(injected) + 2;
  if (finalChars > maxInputChars) {
    return cancelled('cancel_over_limit');
  }

  const sectionChars: Record<string, number> = {};
  sections.forEach((section) => (sectionChars[section.key] = charLen(section.text)));
  return {
    text: body,
    injected,
    included: lore.included,
    usedChars: charLen(body),
    level: lore.level,
    downgraded: lore.downgraded,
    dropped: lore.dropped,
    budgetPlan: {
      ...lore.budgetPlan,
      userChars,
      wrapperOverhead,
      availableAfterCritical: available,
      finalChars,
      maxInputChars,
    },
    finalChars,
    reason: lore.included.length ? 'ok' : body ? 'critical_only' : 'empty',
    sections: sectionChars,
    bundledCount: lore.bundledCount || 0,
  };
}

export function buildInjectedMessage(
  originalText: string,
  injectedText: string,
  position: string | undefined,
): string {
  return position === 'before'
    ? `${injectedText}\n\n${originalText}`
    : `${originalText}\n\n${injectedText}`;
}
