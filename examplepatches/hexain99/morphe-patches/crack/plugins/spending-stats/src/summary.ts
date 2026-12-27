// The numbers the screens show, from what was read of the account's history.
import type { HistoryRow, StoryChat } from './api.ts';
import { attributeCharges } from './breakdown.ts';
import type { Mode, Parts, Reply } from './breakdown.ts';

/** What the names of the chat modes with a Fable model, such as 페이블챗, contain. */
const FABLE = '페이블';

export type Period = 'week' | 'month' | 'quarter' | 'year';

/** A bar of the chart: the crackers spent from `from` until the next bar's. */
export interface Bar {
  from: number;
  total: number;
}

export interface Ranked {
  name: string;
  total: number;
  count: number;
}

export interface Breakdown {
  modes: Array<Ranked>;
  /** What a charged reply cost, without those in 페이블챗 or an unknown mode. */
  perTurn: { count: number; average: number; median: number };
  /** Crackers of replies whose mode is not known. */
  unknownMode: number;
  /** Crackers whose mode was taken from another charge of the story. */
  inferredMode: number;
  extras: Record<Exclude<keyof Parts, 'reply'>, { total: number; count: number }>;
  /** Crackers of replies whose price could not be split, without those of an unknown mode. */
  unsplit: number;
  /** What the account spent on other things than replies. */
  others: { total: number; count: number };
}

/** The same day a year earlier, which is about as far back as Crack's history goes. */
export function yearBefore(now: number): number {
  const date = new Date(now);
  return new Date(date.getFullYear() - 1, date.getMonth(), date.getDate()).getTime();
}

/**
 * When each bar of a period starts, oldest first: days, weeks that end today, or calendar months, the
 * first of which starts on the day a year ago.
 */
export function barStarts(period: Period, now: number): Array<number> {
  const today = new Date(now);
  const day = (offset: number) =>
    new Date(today.getFullYear(), today.getMonth(), today.getDate() + offset).getTime();
  const month = (offset: number) =>
    new Date(today.getFullYear(), today.getMonth() + offset, 1).getTime();
  const starts = (count: number, startOf: (back: number) => number) =>
    Array.from({ length: count }, (_, i) => startOf(count - 1 - i));
  switch (period) {
    case 'week':
      return starts(7, (back) => day(-back));
    case 'month':
      return starts(30, (back) => day(-back));
    case 'quarter':
      return starts(13, (back) => day(-6 - 7 * back));
    case 'year': {
      const first = yearBefore(now);
      return [first, ...starts(12, (back) => month(-back)).filter((from) => from > first)];
    }
  }
}

/** The bars of the charges, all of which are from the first bar's start or later. */
export function bars(starts: ReadonlyArray<number>, charges: ReadonlyArray<HistoryRow>) {
  const all: Array<Bar> = starts.map((from) => ({ from, total: 0 }));
  for (const { at, total } of charges) {
    const next = all.findIndex(({ from }) => from > at);
    all[next < 0 ? all.length - 1 : Math.max(0, next - 1)].total += total;
  }
  return all;
}

const isReply = (charge: HistoryRow) => charge.kind === 'chat';

export const sum = (items: ReadonlyArray<{ total: number }>) =>
  items.reduce((all, { total }) => all + total, 0);

function rank(items: Iterable<{ name: string; total: number }>): Array<Ranked> {
  const byName = new Map<string, Ranked>();
  for (const { name, total } of items) {
    const ranked = byName.get(name) ?? { name, total: 0, count: 0 };
    ranked.total += total;
    ranked.count++;
    byName.set(name, ranked);
  }
  return [...byName.values()].sort((a, b) => b.total - a.total);
}

/** The stories the replies were for, the most expensive first. */
export function stories(charges: ReadonlyArray<HistoryRow>): Array<Ranked> {
  return rank(charges.filter(isReply).map(({ title, total }) => ({ name: title, total })));
}

/** The IDs of the stories with each title. A charge has only the title, which stories can share. */
export function storyIds(
  chats: ReadonlyArray<Pick<StoryChat, 'story' | 'storyId'>>,
): Map<string, Set<string>> {
  const ids = new Map<string, Set<string>>();
  for (const { story, storyId } of chats) {
    ids.set(story, (ids.get(story) ?? new Set()).add(storyId));
  }
  return ids;
}

function byStory<Item>(items: ReadonlyArray<Item>, storyOf: (item: Item) => string) {
  const groups = new Map<string, Array<Item>>();
  for (const item of items) {
    const group = groups.get(storyOf(item));
    if (group) {
      group.push(item);
    } else {
      groups.set(storyOf(item), [item]);
    }
  }
  return groups;
}

function perTurn(prices: Array<number>): Breakdown['perTurn'] {
  const count = prices.length;
  if (!count) {
    return { count, average: 0, median: 0 };
  }
  const sorted = prices.sort((a, b) => a - b);
  return {
    count,
    average: sorted.reduce((all, price) => all + price, 0) / count,
    median: (sorted[Math.floor((count - 1) / 2)] + sorted[Math.floor(count / 2)]) / 2,
  };
}

/** What the charges paid for. Charges and replies may come in any order. */
export function breakDown(
  charges: ReadonlyArray<HistoryRow>,
  replies: ReadonlyArray<Reply & { story: string }>,
  modes: ReadonlyMap<string, Mode>,
  notePrice: number,
): Breakdown {
  const other = charges.filter((charge) => !isReply(charge));
  const none = () => ({ total: 0, count: 0 });
  const result: Breakdown = {
    modes: [],
    perTurn: perTurn([]),
    unknownMode: 0,
    inferredMode: 0,
    extras: { length: none(), thinking: none(), note: none(), wiki: none() },
    unsplit: 0,
    others: { total: sum(other), count: other.length },
  };
  const paid: Array<{ name: string; total: number }> = [];
  const repliesOf = byStory(
    replies.slice().sort((a, b) => a.start - b.start),
    ({ story }) => story,
  );
  const sorted = charges.filter(isReply).sort((a, b) => a.at - b.at);
  for (const [story, own] of byStory(sorted, ({ title }) => title)) {
    const attributed = attributeCharges(own, repliesOf.get(story) ?? [], modes, notePrice);
    for (const { charge, attribution } of attributed) {
      if (attribution.source === 'unknown') {
        result.unknownMode += charge.total;
        continue;
      }
      const { mode, parts } = attribution;
      paid.push({ name: mode.name, total: charge.total });
      if (attribution.source === 'inferred') {
        result.inferredMode += charge.total;
      }
      if (!parts) {
        result.unsplit += charge.total;
        continue;
      }
      for (const name of ['length', 'thinking', 'note', 'wiki'] as const) {
        if (parts[name]) {
          result.extras[name].total += parts[name];
          result.extras[name].count++;
        }
      }
    }
  }
  result.modes = rank(paid);
  result.perTurn = perTurn(
    paid.filter(({ name }) => !name.includes(FABLE)).map(({ total }) => total),
  );
  return result;
}
