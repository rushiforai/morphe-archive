import { eq } from 'drizzle-orm/sql';
import type { Orm } from '../../lib/database.ts';
import { USAGE_PAGE_SIZE } from '../../lib/usage-history.ts';
import type { HistoryRow, SpendingApi } from './api.ts';
import { charge, historyRead } from './schema.ts';

/** With page 1, as many requests as Android's HTTP client sends to one host at once. */
const PAGES_PER_BATCH = 4;
const ROWS_PER_WRITE = PAGES_PER_BATCH * USAGE_PAGE_SIZE;

const isLast = (page: ReadonlyArray<HistoryRow>) => page.length < USAGE_PAGE_SIZE;
/** What changes on page 1 when a new charge moves rows to later pages. */
const endOf = (page: ReadonlyArray<HistoryRow>) => page[page.length - 1]?.at;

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
      if (batch.length < USAGE_PAGE_SIZE || batch[batch.length - 1].at <= newest) {
        for (let end = fresh.length; end > 0 && current(); end -= ROWS_PER_WRITE) {
          await keep(fresh.slice(Math.max(0, end - ROWS_PER_WRITE), end));
        }
        return;
      }
    }
  }

  /**
   * Reads the pages past the stored ones, some at once. A charge made while they are answered can move
   * a row between two of them so that neither has it. So pages are kept only when page 1 ended the same
   * before they were asked for and after they were answered, and are read again otherwise. The look
   * afterwards goes out with the next pages, so that it adds no wait.
   */
  async function readOlder(api: SpendingApi, current: () => boolean, onKept: () => void) {
    async function finish() {
      await orm.insert(historyRead).values({ account }).onConflictDoNothing();
      complete = true;
    }

    const top = await api.history(1);
    if (!current()) {
      return;
    }
    if (!charges.size) {
      await keep(top);
      if (isLast(top)) {
        await finish();
      }
      if (!current()) {
        return;
      }
      onKept();
    }

    let next = Math.floor(charges.size / USAGE_PAGE_SIZE) + 1;
    /** The pages read last, not known to be whole yet. */
    let read: Array<Array<HistoryRow>> = [];
    /** Where page 1 ended before `read` was asked for, and when it was answered. */
    let before = endOf(top);
    let during = before;
    while (!complete) {
      const atEnd = read.some(isLast);
      const [first, ...pages] = await Promise.all([
        api.history(1),
        ...Array.from({ length: atEnd ? 0 : PAGES_PER_BATCH }, (_, i) => api.history(next + i)),
      ]);
      if (!current()) {
        return;
      }
      const after = endOf(first);
      if (after !== before) {
        next -= read.length;
        read = [];
        before = after;
        during = after;
        continue;
      }
      if (read.length) {
        await keep(read.flat());
        if (atEnd) {
          await finish();
        }
        if (!current()) {
          return;
        }
        onKept();
      }
      next += pages.length;
      read = pages;
      before = during;
      during = after;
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
