// The crackers the account still has, by when they expire. Crack gives the balance, and what was
// received with its expiry, but not how much of it is left, so that is worked out here.
//
// Crack spends the crackers that expire soonest first, and says how many of a charge's were free. So
// what is left of the free ones follows from replaying what was received and spent since the account
// last had none. That is never long ago for an account that spends a lot, as free ones expire within a
// year and paid ones after five. The paid ones left are those that expire last.
import { USAGE_PAGE_SIZE } from '../../lib/usage-history.ts';
import type { SpendingApi } from './api.ts';

/** Crackers received at once. */
export interface Grant {
  at: number;
  /** When they expire. */
  until: number;
  title: string;
  received: number;
  /** How many are left: all of them, until what was spent is taken off. */
  total: number;
  paid: boolean;
}

/** Free crackers that were spent or expired. */
export interface FreeLoss {
  at: number;
  total: number;
}

export interface Balance {
  free: number;
  paid: number;
}

export interface Expiring {
  /** What is left of each grant, the soonest to expire first. */
  free: Array<Grant>;
  paid: Array<Grant>;
  /** Paid crackers received before Crack's history starts, whose expiry it does not give. */
  undated: number;
}

const bySoonest = (a: Grant, b: Grant) => a.until - b.until;

/** Takes crackers from the grants in their order, and gives how many they did not have. */
function take(grants: ReadonlyArray<Grant>, count: number): number {
  let missing = count;
  for (const grant of grants) {
    const taken = Math.min(missing, grant.total);
    grant.total -= taken;
    missing -= taken;
  }
  return missing;
}

/**
 * When the account last had no free crackers, just before something was received, and otherwise how many
 * it had before the first of the changes.
 */
function lastEmpty(
  free: number,
  grants: ReadonlyArray<Grant>,
  losses: ReadonlyArray<FreeLoss>,
): { from: number; held: number } {
  const changes = [
    ...grants.map(({ at, total }) => ({ at, change: total })),
    ...losses.map(({ at, total }) => ({ at, change: -total })),
  ].sort((a, b) => b.at - a.at);
  let held = free;
  for (const { at, change } of changes) {
    held -= change;
    if (held <= 0) {
      return { from: at, held: 0 };
    }
  }
  return { from: -Infinity, held };
}

/** What is left of the free grants. `spent` goes back to when there were none, or to the start. */
function freeLeft(
  free: number,
  grants: ReadonlyArray<Grant>,
  spent: ReadonlyArray<FreeLoss>,
  expired: ReadonlyArray<FreeLoss>,
  now: number,
): Array<Grant> {
  const start = lastEmpty(free, grants, [...spent, ...expired]);
  // What the account had before the history starts expires before all that it received since.
  let older = start.held;
  const left = grants
    .filter(({ at }) => at >= start.from)
    .map((grant) => ({ ...grant }))
    .sort(bySoonest);
  for (const { at, total } of spent.slice().sort((a, b) => a.at - b.at)) {
    if (at >= start.from) {
      const fromOlder = Math.min(older, total);
      older -= fromOlder;
      take(
        left.filter((grant) => grant.at <= at && grant.until > at),
        total - fromOlder,
      );
    }
  }
  const lasting = left.filter(({ until }) => until > now);
  // Crack's balance has the last word on how many there are.
  take(lasting, Math.max(0, lasting.reduce((all, { total }) => all + total, 0) - free));
  return lasting.filter(({ total }) => total > 0);
}

/** What is left of the paid grants, and how many are from before them. */
function paidLeft(paid: number, grants: ReadonlyArray<Grant>, now: number) {
  let missing = paid;
  const left: Array<Grant> = [];
  for (const grant of grants.filter(({ until }) => until > now).sort((a, b) => bySoonest(b, a))) {
    const total = Math.min(missing, grant.total);
    missing -= total;
    if (total) {
      left.unshift({ ...grant, total });
    }
  }
  return { left, missing };
}

/** The rows of all pages. A new row can move one to the next page, which then has it again. */
async function readAll<Row extends { at: number }>(
  read: (page: number) => Promise<Array<Row>>,
  isDone: (rows: ReadonlyArray<Row>) => boolean,
): Promise<Array<Row>> {
  const rows = new Map<number, Row>();
  for (let page = 1; ; page++) {
    const batch = await read(page);
    batch.forEach((row) => rows.set(row.at, row));
    const all = [...rows.values()];
    if (batch.length < USAGE_PAGE_SIZE || isDone(all)) {
      return all;
    }
  }
}

export async function readExpiring(
  api: SpendingApi,
  now: number,
  isCurrent: () => boolean,
): Promise<Expiring> {
  const stopped = () => !isCurrent();
  const [balance, grants, expired] = await Promise.all([
    api.balance(),
    readAll((page) => api.grants(page), stopped),
    readAll(api.expired, stopped),
  ]);
  const free = grants.filter(({ paid }) => !paid);
  const reachesEmpty = (rows: ReadonlyArray<FreeLoss>) => {
    const oldest = rows.reduce((min, { at }) => Math.min(min, at), Infinity);
    const since = <Row extends { at: number }>(all: ReadonlyArray<Row>) =>
      all.filter(({ at }) => at >= oldest);
    return lastEmpty(balance.free, since(free), [...rows, ...since(expired)]).from > -Infinity;
  };
  const spent = balance.free
    ? await readAll(api.freeSpent, (rows) => stopped() || reachesEmpty(rows))
    : [];
  const { left, missing } = paidLeft(
    balance.paid,
    grants.filter(({ paid }) => paid),
    now,
  );
  return {
    free: freeLeft(balance.free, free, spent, expired, now),
    paid: left,
    undated: missing,
  };
}
