// What a reply cost, from the account's usage history (크래커 이용 내역).
//
// A charge names its story, but not its chat or message (lib/usage-history.ts). A chat writes one reply
// at a time, so a reply's charge is the first one of its story after its start. Chats of the same story
// written to at the same time can be mistaken for each other.
//
// The ID holds the start rounded down to the second, so a charge from that second can be the reply's
// or the one before's. It goes to the one before, unless that one has an earlier charge or is too old.
//
// An account can have thousands of charges a month, so the page of a reply's time is searched for by
// halving instead of reading all pages before it. New charges only push older ones to later pages, so
// a later search for an older reply goes on from the page an earlier one ended at.
import type { CrackRequest } from '../../lib/crack-chat.ts';
import {
  CHARGE_WINDOW_MS,
  requestUsagePage,
  START_PRECISION_MS,
  startedAt,
  USAGE_PAGE_SIZE,
} from '../../lib/usage-history.ts';
import type { UsageRow } from '../../lib/usage-history.ts';

interface Charge {
  at: number;
  /** The story's name, or null for what is not a chat's charge. */
  title: string | null;
  total: number;
}

/** Reads a page of the history, from 1, newest first. A page past the end is empty. */
type ReadPage = (page: number) => Promise<Array<Charge>>;

export interface PricedReply {
  id: string;
  start: number;
  /** When a charge can no longer be this reply's. */
  end: number;
  /** The chat's reply before this one, which a charge from this one's first second can belong to. */
  previous?: PricedReply;
}

/** The replies of one chat that Crack has stored, newest first. */
export function pricedReplies(messages: ReadonlyArray<{ _id: string }>): Array<PricedReply> {
  const replies = messages
    .flatMap(({ _id: id }): Array<PricedReply> => {
      const start = startedAt(id);
      return start === undefined ? [] : [{ id, start, end: start + CHARGE_WINDOW_MS }];
    })
    .sort((a, b) => b.start - a.start);
  replies.forEach((reply, index) => {
    reply.previous = replies[index + 1];
    if (index) {
      reply.end = Math.min(reply.end, replies[index - 1].start + START_PRECISION_MS);
    }
  });
  return replies;
}

const toCharge = ({ kind, date, title, balance }: UsageRow): Charge => ({
  at: Date.parse(date),
  ...(kind === 'chat' ? { title, total: balance.total } : { title: null, total: 0 }),
});

export const usageHistory =
  (request: CrackRequest): ReadPage =>
  async (page) =>
    (await requestUsagePage(request, page)).map(toCharge);

/** What each of `replies`, newest first, cost, by ID, less those without a charge. */
type FindCosts = (
  replies: ReadonlyArray<PricedReply>,
  title: string,
) => Promise<Map<string, number>>;

export function costFinder(readPage: ReadPage): FindCosts {
  /** Searches that ended: every charge on the pages before `page` is from `time` or later. */
  const searched: Array<{ time: number; page: number }> = [];
  return (replies, title) => findCosts(replies, title, readPage, searched);
}

async function findCosts(
  replies: ReadonlyArray<PricedReply>,
  title: string,
  readPage: ReadPage,
  searched: Array<{ time: number; page: number }>,
): Promise<Map<string, number>> {
  const pages = new Map<number, Array<Charge>>();
  const read = async (number: number) => {
    const page = pages.get(number) ?? (await readPage(number));
    pages.set(number, page);
    return page;
  };
  /** Whether the pages up to this one hold every charge since `time`. */
  const reaches = async (number: number, time: number) => {
    const page = await read(number);
    return page.length < USAGE_PAGE_SIZE || page[page.length - 1].at < time;
  };

  // A page that reaches the last start looked for. Older charges are on it or further on.
  let first = 1;
  /** The story's oldest charge from `start` until before `end`. */
  const chargeWithin = async (start: number, end: number): Promise<Charge | undefined> => {
    for (const { time, page } of searched) {
      if (time >= start && page > first) {
        first = page;
      }
    }
    if (!(await reaches(first, start))) {
      let short = first;
      let step = 1;
      while (!(await reaches(short + step, start))) {
        short += step;
        step *= 2;
      }
      first = short + step;
      while (first - short > 1) {
        const middle = Math.floor((short + first) / 2);
        if (await reaches(middle, start)) {
          first = middle;
        } else {
          short = middle;
        }
      }
      searched.push({ time: start, page: first });
    }
    // From the oldest charge since the start to newer ones, until one is the story's.
    for (let number = first; number >= 1; number--) {
      const page = await read(number);
      const own = page.filter(
        (charge) => charge.at >= start && charge.at < end && charge.title === title,
      );
      if (own.length) {
        return own[own.length - 1];
      }
      if (page.length && page[0].at >= end) {
        break;
      }
    }
    return undefined;
  };

  const costs = new Map<string, number>();
  for (const reply of replies) {
    // The reply and those before it that can own a charge from the next one's first second, oldest first.
    const rivals = [reply];
    for (
      let { start, previous } = reply;
      previous && previous.end > start && (await chargeWithin(start, previous.end));
      { start, previous } = previous
    ) {
      rivals.unshift(previous);
    }
    let charge: Charge | undefined;
    let takenUntil = 0;
    for (const { start, end } of rivals) {
      charge = await chargeWithin(Math.max(start, takenUntil), end);
      if (charge) {
        takenUntil = charge.at + 1;
      }
    }
    if (charge) {
      costs.set(reply.id, charge.total);
    }
  }
  return costs;
}
