// The session's usage: what the answers since the plugin started took, counted once each, by the
// connection and model that gave them and the feature that asked. Kept in memory only, and made of
// counts alone: no prompt, answer, vector, chat, or anything a request is made with. A plugin's own
// records, such as the lore injector's cost log, are apart from it.
import type { AiFeatureRef } from './features.ts';
import type { Usage } from './generate.ts';

/** What the answers of one connection and model to one feature took. */
export interface UsageRow {
  /** The connection's ID, and the name it had when it last answered: it may be gone since. */
  connection: string;
  name: string;
  model: string;
  /** The plugin and feature the calls named, or '' for calls that named none. */
  plugin: string;
  feature: string;
  /** The answers a provider billed, those of failed attempts included. */
  answers: number;
  /** The tokens of the answers whose provider reported them. */
  inTok: number;
  outTok: number;
  /** The answers whose provider reported no tokens and whose tokens were estimated, and the tokens they were taken to be. */
  estimatedAnswers: number;
  estimatedInTok: number;
  estimatedOutTok: number;
  /** The answers whose provider reported no tokens and whose tokens were not estimated. */
  unknownAnswers: number;
  /** The answers whose provider reported their cost, and the sum of those costs in USD. The cost of the others is not known. */
  pricedAnswers: number;
  cost: number;
}

export interface UsageSummary {
  /** Counts the answers of one call. */
  record: (
    connection: { id: string; name: string },
    feature: AiFeatureRef | undefined,
    usage: ReadonlyArray<Usage>,
  ) => void;
  /** The rows in the order their first answers came. */
  rows: () => ReadonlyArray<UsageRow>;
}

export function createUsageSummary(): UsageSummary {
  const rows = new Map<string, UsageRow>();
  return {
    record(connection, feature, usage) {
      const plugin = typeof feature?.plugin === 'string' ? feature.plugin : '';
      const named = plugin && typeof feature?.feature === 'string' ? feature.feature : '';
      for (const each of usage) {
        const key = JSON.stringify([connection.id, each.model, plugin, named]);
        const row = rows.get(key) ?? {
          connection: connection.id,
          name: connection.name,
          model: each.model,
          plugin,
          feature: named,
          answers: 0,
          inTok: 0,
          outTok: 0,
          estimatedAnswers: 0,
          estimatedInTok: 0,
          estimatedOutTok: 0,
          unknownAnswers: 0,
          pricedAnswers: 0,
          cost: 0,
        };
        rows.set(key, row);
        row.name = connection.name;
        row.answers++;
        if (each.tokens === 'unknown') {
          row.unknownAnswers++;
        } else if (each.tokens === 'estimated') {
          row.estimatedAnswers++;
          row.estimatedInTok += each.inTok;
          row.estimatedOutTok += each.outTok;
        } else {
          row.inTok += each.inTok;
          row.outTok += each.outTok;
        }
        if (each.cost !== undefined) {
          row.pricedAnswers++;
          row.cost += each.cost;
        }
      }
    },
    rows: () => [...rows.values()].map((row) => ({ ...row })),
  };
}

/** The sum of rows, under the first one's connection, model, and feature. */
export function sumUsage(rows: ReadonlyArray<UsageRow>): UsageRow {
  const sum = { ...rows[0] };
  for (const row of rows.slice(1)) {
    for (const key of [
      'answers',
      'inTok',
      'outTok',
      'estimatedAnswers',
      'estimatedInTok',
      'estimatedOutTok',
      'unknownAnswers',
      'pricedAnswers',
      'cost',
    ] as const) {
      sum[key] += row[key];
    }
  }
  return sum;
}

/** The rows of each connection and model, in the order their first answers came. */
export function usageByModel(rows: ReadonlyArray<UsageRow>): Array<Array<UsageRow>> {
  const groups = new Map<string, Array<UsageRow>>();
  for (const row of rows) {
    const key = JSON.stringify([row.connection, row.model]);
    groups.set(key, [...(groups.get(key) ?? []), row]);
  }
  return [...groups.values()];
}
