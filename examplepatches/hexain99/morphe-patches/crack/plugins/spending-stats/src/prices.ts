// The chat modes with their prices, and the price of an extended user note. Crack changes them
// seldom but without notice, so they are kept in the plugin's database for an hour.
import { eq } from 'drizzle-orm/sql';
import type { Orm } from '../../lib/database.ts';
import type { SpendingApi } from './api.ts';
import type { Mode } from './breakdown.ts';
import { prices } from './schema.ts';

const MAX_AGE_MS = 60 * 60 * 1000;

export async function readPrices(
  api: SpendingApi,
  orm: Orm,
  account: string,
): Promise<{ modes: Map<string, Mode>; notePrice: number }> {
  const byId = (modes: ReadonlyArray<Mode>) => new Map(modes.map((mode) => [mode.id, mode]));
  const stored = await orm.select().from(prices).where(eq(prices.account, account)).get();
  const now = Date.now();
  if (stored && stored.readAt <= now && now - stored.readAt < MAX_AGE_MS) {
    return { modes: byId(stored.modes), notePrice: stored.notePrice };
  }
  const [modes, notePrice] = await Promise.all([api.modes(), api.notePrice()]);
  const next = { readAt: now, modes, notePrice };
  await orm
    .insert(prices)
    .values({ account, ...next })
    .onConflictDoUpdate({ target: prices.account, set: next });
  return { modes: byId(modes), notePrice };
}
