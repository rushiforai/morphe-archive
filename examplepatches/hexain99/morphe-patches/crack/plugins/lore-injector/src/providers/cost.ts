// The API cost log, kept under the userscript's storage keys so a backup carries it.
import type { Usage } from '../../../ai/src/api.ts';
import type { Values } from '../store/state.ts';

interface Price {
  in: number;
  out: number;
  longIn?: number;
  longOut?: number;
  longThreshold?: number;
  cacheHitIn?: number;
}

/** US dollars per million tokens, from the userscript. */
const PRICING: Partial<Record<string, Price>> = {
  'gemini-helium': { in: 1.5, out: 7.5 },
  'gemini-4-carbon': { in: 4, out: 20 },
  'gemini-4-neon': { in: 3, out: 15 },
  'gemini-4-hydrogen': { in: 1.5, out: 7.5 },
  'gemini-4-argon': { in: 4, out: 20 },
  'gemini-3.8-flash': { in: 0.75, out: 3.75 },
  'gemini-3.6-flash': { in: 0.75, out: 3.75 },
  'gemini-3.5-flash-lite': { in: 0.3, out: 2.5 },
  'gemini-3.1-pro-preview': { in: 2, out: 12, longIn: 4, longOut: 18, longThreshold: 2e5 },
  'gemini-3-pro-preview': { in: 2, out: 12, longIn: 4, longOut: 18, longThreshold: 2e5 },
  'gemini-3.1-flash-lite': { in: 0.25, out: 1.5 },
  'gemini-3.1-flash-lite-preview': { in: 0.25, out: 1.5 },
  'gemini-3.5-flash': { in: 1.5, out: 9 },
  'gemini-3-flash-preview': { in: 0.5, out: 3 },
  'gemini-2.5-pro': { in: 1.25, out: 10, longIn: 2.5, longOut: 15, longThreshold: 2e5 },
  'gemini-2.5-flash': { in: 0.3, out: 2.5 },
  'gemini-2.5-flash-lite': { in: 0.1, out: 0.4 },
  'gemini-2.0-flash': { in: 0.1, out: 0.4 },
  'gemini-2.0-flash-lite': { in: 0.075, out: 0.3 },
  'gemini-embedding-001': { in: 0.15, out: 0 },
  'gemini-embedding': { in: 0.15, out: 0 },
  'deepseek-v4-flash': { in: 0.14, out: 0.28, cacheHitIn: 0.0028 },
  'deepseek-v4-pro': { in: 0.435, out: 0.87, cacheHitIn: 0.003625 },
  'claude-fable-5-2': { in: 8, out: 40 },
  'claude-opus-5-5': { in: 4, out: 20 },
  'claude-sonnet-5-5': { in: 2, out: 10 },
  'claude-haiku-5-5': { in: 0.1, out: 0.5, longIn: 0.5, longOut: 2.5, longThreshold: 1e5 },
};

const LOG_KEY = 'lore-api-cost-log';
const CUMULATIVE_KEY = 'lore-api-cost-cumulative';
const MAX_EVENTS = 1500;

export interface CostContext {
  feature: string;
  chatKey: string;
}

export interface CostEvent {
  chatKey?: string;
  feature?: string;
  model: string;
  inTok: number;
  outTok: number;
  estimated?: boolean;
  /** Whether the provider reported no token counts for the call, so its cost is not known. */
  uncounted?: boolean;
  cacheHitTok?: number;
  cacheMissTok?: number;
  /** The call's USD cost when the provider itself reported it, as OpenRouter does. */
  cost?: number;
}

function normalizeModel(model: string): string {
  const m = model.trim().toLowerCase();
  return (m.startsWith('models/') ? m.slice(7) : m).replace(/^(tuned-|ft-)/, '');
}

function priceOf(model: string): Price | null {
  const m = normalizeModel(model);
  if (!m) {
    return null;
  }
  const prefix = Object.keys(PRICING)
    .sort((a, b) => b.length - a.length)
    .find((key) => m.startsWith(key));
  return PRICING[m] || (prefix && PRICING[prefix]) || null;
}

/** The cost in US dollars, or null for a model without a known price or a call whose tokens the provider did not report. */
function computeCost(event: CostEvent): number | null {
  if (typeof event.cost === 'number' && Number.isFinite(event.cost) && event.cost >= 0) {
    return event.cost;
  }
  if (event.uncounted) {
    return null;
  }
  const price = priceOf(event.model);
  if (!price) {
    return null;
  }
  const { inTok, outTok, cacheHitTok: hit = 0, cacheMissTok: miss = 0 } = event;
  if (price.cacheHitIn != null && (hit > 0 || miss > 0)) {
    const other = Math.max(0, inTok - hit - miss);
    return (hit * price.cacheHitIn + (miss + other) * price.in + outTok * price.out) / 1e6;
  }
  const long = price.longThreshold != null && inTok > price.longThreshold;
  const inRate = long && price.longIn != null ? price.longIn : price.in;
  const outRate = long && price.longOut != null ? price.longOut : price.out;
  return (inTok * inRate + outTok * outRate) / 1e6;
}

/** One API call, as the log keeps it. */
export interface CostRecord {
  ts: number;
  chatKey: string;
  feature: string;
  model: string;
  inTok: number;
  outTok: number;
  /** Null for a model without a known price, and for a call whose tokens the provider did not report. */
  usd: number | null;
  unknown: boolean;
  estimated: boolean;
}

interface Bucket {
  usd: number;
  count: number;
}

/** What every call so far cost together. It outlives the log, which keeps only the newest calls. */
export interface CostTotal {
  usd: number;
  count: number;
  unknownCount: number;
  estimatedCount: number;
  firstTs: number | null;
  lastTs: number | null;
  byFeature: Partial<Record<string, Bucket>>;
  byModel: Partial<Record<string, Bucket>>;
}

/** What some calls to one model, for one feature, or in one chat cost. */
export interface CostRow {
  key: string;
  calls: number;
  /** The dollars of the calls with a known price. */
  usd: number;
  /** Calls whose cost is not known: to a model without a known price, or with no tokens reported. */
  unknown: number;
  estimated: number;
  inTok: number;
  outTok: number;
}

export interface CostBreakdown {
  usd: number;
  calls: number;
  unknown: number;
  estimated: number;
  /** Costliest first, then the most called. */
  byModel: Array<CostRow>;
  byFeature: Array<CostRow>;
  byChat: Array<CostRow>;
}

/** Sums the calls in all and by model, feature, and chat, as the userscript's log screen does. */
export function breakdownCosts(events: Array<CostRecord>): CostBreakdown {
  const groups = {
    byModel: new Map<string, CostRow>(),
    byFeature: new Map<string, CostRow>(),
    byChat: new Map<string, CostRow>(),
  };
  const total = { usd: 0, calls: 0, unknown: 0, estimated: 0 };
  for (const event of events) {
    const known = !event.unknown && event.usd != null;
    total.calls++;
    if (known) {
      total.usd += event.usd || 0;
    } else {
      total.unknown++;
    }
    if (event.estimated) {
      total.estimated++;
    }
    for (const [group, key] of [
      [groups.byModel, event.model || '?'],
      [groups.byFeature, event.feature || '?'],
      [groups.byChat, event.chatKey || 'global'],
    ] as const) {
      const row = group.get(key) || {
        key,
        calls: 0,
        usd: 0,
        unknown: 0,
        estimated: 0,
        inTok: 0,
        outTok: 0,
      };
      row.calls++;
      row.inTok += event.inTok || 0;
      row.outTok += event.outTok || 0;
      if (event.estimated) {
        row.estimated++;
      }
      if (known) {
        row.usd += event.usd || 0;
      } else {
        row.unknown++;
      }
      group.set(key, row);
    }
  }
  const sorted = (group: Map<string, CostRow>) =>
    [...group.values()].sort((a, b) => b.usd - a.usd || b.calls - a.calls);
  return {
    ...total,
    byModel: sorted(groups.byModel),
    byFeature: sorted(groups.byFeature),
    byChat: sorted(groups.byChat),
  };
}

export interface CostLog {
  record(event: CostEvent): CostRecord;
  events(): Array<CostRecord>;
  cumulative(): CostTotal;
  clear(): void;
}

/** Logs one answer a provider billed. Null when that fails, which is not worth failing the call for. */
export function recordUsage(
  costs: CostLog,
  { tokens, ...counts }: Usage,
  context: CostContext,
): CostRecord | null {
  try {
    return costs.record({
      ...context,
      ...counts,
      estimated: tokens === 'estimated',
      uncounted: tokens === 'unknown',
    });
  } catch {
    return null;
  }
}

export function createCostLog(values: Values, now: () => number = Date.now): CostLog {
  const events = () => values.get<Array<CostRecord>>(LOG_KEY, []);

  function cumulative(): CostTotal {
    // A total stored by an older version may lack the fields added since.
    const total = values.get<Partial<CostTotal>>(CUMULATIVE_KEY, {});
    return {
      usd: total.usd || 0,
      count: total.count || 0,
      unknownCount: total.unknownCount || 0,
      estimatedCount: total.estimatedCount || 0,
      firstTs: total.firstTs || null,
      lastTs: total.lastTs || null,
      byFeature: total.byFeature || {},
      byModel: total.byModel || {},
    };
  }

  return {
    record(event) {
      const usd = computeCost(event);
      const record: CostRecord = {
        ts: now(),
        chatKey: event.chatKey || 'global',
        feature: event.feature || 'unknown',
        model: normalizeModel(event.model) || event.model,
        inTok: Math.max(0, event.inTok),
        outTok: Math.max(0, event.outTok),
        usd,
        unknown: usd == null,
        estimated: !!event.estimated,
      };
      values.set(LOG_KEY, [...events(), record].slice(-MAX_EVENTS));

      const total = cumulative();
      total.usd += usd || 0;
      total.count++;
      if (record.unknown) {
        total.unknownCount++;
      }
      if (record.estimated) {
        total.estimatedCount++;
      }
      if (!total.firstTs || record.ts < total.firstTs) {
        total.firstTs = record.ts;
      }
      if (!total.lastTs || record.ts > total.lastTs) {
        total.lastTs = record.ts;
      }
      for (const [group, key] of [
        [total.byFeature, record.feature],
        [total.byModel, record.model],
      ] as const) {
        const bucket = group[key] || { usd: 0, count: 0 };
        group[key] = { usd: bucket.usd + (usd || 0), count: bucket.count + 1 };
      }
      values.set(CUMULATIVE_KEY, total);
      return record;
    },
    events: () => events().slice(),
    cumulative,
    clear() {
      values.delete(LOG_KEY);
      values.delete(CUMULATIVE_KEY);
    },
  };
}
