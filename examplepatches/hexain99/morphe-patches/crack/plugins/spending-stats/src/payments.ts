// The account's payments, kept in the plugin's database. Crack lists them newest first, and one can
// change only while it can still be refunded, so a visit reads back to the oldest of those.
import { eq, sql } from 'drizzle-orm/sql';
import type { Orm } from '../../lib/database.ts';
import { PAGE_SIZE } from './api.ts';
import type { Payment, SpendingApi } from './api.ts';
import { payment } from './schema.ts';

/** Statuses of payments that took no money. */
const UNPAID = new Set(['failPurchase', 'successRefund']);
/** Statuses that no longer change. */
const FINAL = new Set([...UNPAID, 'impossibleRefund']);

/** Every payment Crack listed, less those that failed or were refunded. */
export async function readPayments(
  api: SpendingApi,
  orm: Orm,
  account: string,
  isCurrent: () => boolean,
): Promise<Array<Payment>> {
  const stored = await orm.select().from(payment).where(eq(payment.account, account));
  const newest = stored.reduce((latest, { at }) => Math.max(latest, at), 0);
  const known = stored
    .filter(({ status }) => !FINAL.has(status))
    .reduce((oldest, { at }) => Math.min(oldest, at), newest);

  const read: Array<Payment> = [];
  for (let page = 1; isCurrent(); page++) {
    const rows = await api.payments(page);
    read.push(...rows);
    if (rows.length < PAGE_SIZE || rows[rows.length - 1].at <= known) {
      break;
    }
  }
  // Kept only together: payments missing between these and the stored ones would never be read.
  if (isCurrent() && read.length) {
    await orm
      .insert(payment)
      .values(read.map((row) => ({ ...row, account })))
      .onConflictDoUpdate({
        target: [payment.account, payment.at],
        set: { total: sql`excluded.total`, status: sql`excluded.status` },
      });
  }
  const all = new Map<number, Payment>([...stored, ...read].map((row) => [row.at, row]));
  return [...all.values()].filter(({ status }) => !UNPAID.has(status));
}
