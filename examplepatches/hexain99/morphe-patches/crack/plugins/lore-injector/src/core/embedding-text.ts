// The text an entry is embedded as, and its hash. A stored embedding is stale when the hash of
// its entry's text no longer matches, so this text must stay identical to the userscript's
// (core-embedding.js) for embeddings in a backup to remain usable.
import { simpleHash } from '../util.ts';
import type { LoreEntry } from '../types.ts';
import { isTimelineEvent, summaryAt } from './memory.ts';

export type EmbeddingField = 'summary' | 'condition';

export const EMBEDDING_SCHEMA_VERSION = 2;

const summaryText = (entry: LoreEntry, level: 'full' | 'compact' | 'micro') =>
  summaryAt(entry.summary, level);

const joined = (value: Array<string> | undefined) => (value || []).join(' ');

function squeeze(parts: Array<string | undefined>): string {
  return parts.filter(Boolean).join(' ').replace(/\s+/g, ' ').trim();
}

function flattenCallState(entry: LoreEntry): string {
  const parts: Array<string> = [];
  Object.entries(entry.callState || {}).forEach(([pair, value]) => {
    if (typeof value === 'string') {
      parts.push(`${pair} ${value}`);
    } else {
      parts.push(
        [
          pair,
          value.currentTerm,
          ...(value.previousTerms || []).slice(0, 2),
          value.tone,
          value.scope,
          value.reason,
        ]
          .filter(Boolean)
          .join(' '),
      );
    }
  });
  Object.entries(entry.call || {}).forEach(([pair, term]) => parts.push(`${pair} ${term}`));
  return parts.join(' ');
}

function timelineEmbeddingText(entry: LoreEntry): string {
  const when = entry.when || {};
  const timeline = entry.timeline || {};
  const emotions = Object.entries(entry.emotions || {}).flatMap(([who, values]) => [
    who,
    ...(Array.isArray(values) ? values : [values]),
  ]);
  return squeeze([
    entry.title,
    entry.name,
    entry.type,
    entry.eventId,
    when.anchor,
    when.inferredOrder,
    when.relative,
    when.turnStart ? `start t${when.turnStart}` : '',
    when.turnEnd ? `end t${when.turnEnd}` : '',
    timeline.sceneLabel,
    timeline.relativeOrder,
    timeline.observedRecency,
    entry.location,
    joined(entry.participants),
    joined(entry.entities),
    joined(entry.actions),
    emotions.join(' '),
    joined(entry.hooks),
    joined(entry.recallTriggers),
    joined(entry.triggers),
    joined(entry.linkedLore),
    joined(entry.locations),
    entry.relativeTimeHint,
    entry.embed_text || '',
    summaryText(entry, 'full'),
    summaryText(entry, 'compact'),
    summaryText(entry, 'micro'),
  ]);
}

export function buildEmbeddingText(entry: LoreEntry, field: EmbeddingField = 'summary'): string {
  if (field === 'condition') {
    return entry.cond || entry.detail?.condition || '';
  }
  if (isTimelineEvent(entry)) {
    return timelineEmbeddingText(entry);
  }
  const detail = entry.detail || {};
  const parties = entry.parties || detail.parties || [];
  const { sceneLabel, relativeOrder, observedRecency, eventTurn } = entry.timeline || {};
  const timeline = [sceneLabel, relativeOrder, observedRecency, eventTurn ? `t${eventTurn}` : '']
    .filter(Boolean)
    .join(' ');
  const events = (entry.eventHistory || [])
    .slice(-4)
    .map((event) => event.summary)
    .join(' ');
  const hooks = [entry.state, detail.current_status, detail.status, entry.cond, detail.condition]
    .filter(Boolean)
    .join(' ');
  const aliases = [
    ...(entry.aliases || []),
    ...(detail.aliases || []),
    ...Object.values(detail.nicknames || {}),
  ];
  return squeeze([
    entry.name,
    entry.type,
    aliases.join(' '),
    (entry.triggers || []).join(' '),
    entry.embed_text || '',
    parties.join(' '),
    joined(entry.entities),
    hooks,
    flattenCallState(entry),
    timeline,
    events,
    summaryText(entry, 'full'),
    summaryText(entry, 'compact'),
    summaryText(entry, 'micro'),
  ]);
}

export function embeddingSourceHash(entry: LoreEntry, field: EmbeddingField = 'summary'): string {
  return simpleHash(buildEmbeddingText(entry, field));
}
