import { eq } from 'drizzle-orm/sql';
import type { Orm } from '../../lib/database.ts';
import { PAGE_SIZE } from './api.ts';
import type { HistoryRow, SpendingApi } from './api.ts';
import { charge, historyRead } from './schema.ts';

const PAGES_PER_BATCH = 4;
const ROWS_PER_WRITE = PAGES_PER_BATCH * PAGE_SIZE;

export async function openHistory(orm: Orm, account: string) {
  const [rows, marker] = await Promise.all([
    orm.select().from(charge).where(eq(charge.account, account)),
    orm.select().from(historyRead).where(eq(historyRead.account, account)),
  ]);
  const charges = new Map<number, HistoryRow>(rows.map((row) => [row.at, row]));
  let complete = marker.length > 0;
  let oldest = rows.reduce((min, row) => Math.min(min, row.at), Infinity);
  let newest = rows.reduce((max, row) => Math.max(max, row.at), 0);

  async function keep(batch: Array<HistoryRow>) {
    if (!batch.length) {
      return;
    }
    await orm
      .insert(charge)
      .values(batch.map((row) => ({ ...row, account })))
      .onConflictDoNothing();
    for (const row of batch) {
      charges.set(row.at, row);
      oldest = Math.min(oldest, row.at);
      newest = Math.max(newest, row.at);
    }
  }

  async function refresh(api: SpendingApi, current: () => boolean) {
    if (!charges.size && !complete) {
      return;
    }
    const fresh: Array<HistoryRow> = [];
    for (let page = 1; current(); page++) {
      const batch = await api.history(page);
      fresh.push(...batch.filter(({ at }) => at > newest));
      if (batch.length < PAGE_SIZE || batch[batch.length - 1].at <= newest) {
        for (let end = fresh.length; end > 0 && current(); end -= ROWS_PER_WRITE) {
          await keep(fresh.slice(Math.max(0, end - ROWS_PER_WRITE), end));
        }
        return;
      }
    }
  }

  async function readOlder(api: SpendingApi, current: () => boolean) {
    const first = Math.floor(charges.size / PAGE_SIZE) + 1;
    const batch: Array<HistoryRow> = [];
    let atEnd = false;
    for (let i = 0; i < PAGES_PER_BATCH && !atEnd; i++) {
      const page = await api.history(first + i);
      if (!current()) {
        return;
      }
      batch.push(...page);
      atEnd = page.length < PAGE_SIZE;
    }
    await keep(batch);
    if (atEnd) {
      await orm.insert(historyRead).values({ account }).onConflictDoNothing();
      complete = true;
    }
  }

  return {
    account,
    refresh,
    readOlder,
    get complete() {
      return complete;
    },
    covers: (start: number) => complete || oldest < start,
    since: (start: number) => [...charges.values()].filter(({ at }) => at >= start),
  };
}
