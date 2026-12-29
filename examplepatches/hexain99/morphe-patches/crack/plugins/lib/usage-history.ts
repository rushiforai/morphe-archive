// The account's usage history (크래커 이용 내역), and what ties one of its charges to a reply.
//
// GET /cash/history?type=consumed&limit=20&page=N on Crack's CrackCash API lists every charge of the
// account, newest first, at most 20 a page: { kind: "chat", date, title, balance: { total } }, where
// title is the story's name, and balance.free how many of them were free. A charge does not name its chat or message. It is made when a reply is
// finished, while the reply's ID holds when it was started. In 895 replies of one account, all charges
// but one came within 90 seconds.
import type { CrackRequest } from './crack-chat.ts';

/** The most rows a page of the usage history may have. A page with fewer is the last. */
export const USAGE_PAGE_SIZE = 20;
/** How long after its start a reply can be charged for. */
export const CHARGE_WINDOW_MS = 3 * 60 * 1000;
/** A reply's start is rounded down to the second: the reply started less than this after it. */
export const START_PRECISION_MS = 1000;

/**
 * When a message was started, rounded down to the second: its ID is a MongoDB ObjectId. Undefined for
 * a temporary ID.
 */
export function startedAt(id: string): number | undefined {
  return /^[0-9a-f]{24}$/i.test(id) ? Number.parseInt(id.slice(0, 8), 16) * 1000 : undefined;
}

/** A row of the usage history. */
export interface UsageRow {
  /** "chat" for a reply. */
  kind: string;
  date: string;
  title: string;
  balance: { total: number; free: number };
  /** Such as { type: "thinking", body: "7%" }. */
  usageAdditionalInfos?: Array<{ type: string; body: string }>;
  /** Of what the account received: when it expires, and "paid" for what it bought. */
  expiredAt?: string;
  consumedType?: string;
}

/**
 * Crack's answer for a page of what the account spent, received, or let expire, from 1, newest first. A
 * page past the end is empty.
 */
export const requestUsagePage = (
  request: CrackRequest,
  page: number,
  type: 'consumed' | 'rewarded' | 'expired' = 'consumed',
): Promise<Array<UsageRow>> =>
  request('CrackCash', 'get', '/cash/history', { limit: USAGE_PAGE_SIZE, page, type });
