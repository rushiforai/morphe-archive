// What the plugin reads with Crack's API client: the account, its balance, its usage and payment
// history, the chat modes with their prices, and its story chats with their messages.
import type { CrackRequest, CrackRoom, MessagePage as Page } from '../../lib/crack-chat.ts';
import { requestUsagePage, startedAt } from '../../lib/usage-history.ts';
import type { UsageRow } from '../../lib/usage-history.ts';
import type { Charge, Mode, Reply } from './breakdown.ts';
import type { Balance, FreeLoss, Grant } from './expiring.ts';

/** The most rows a page of the payments, the chats, or a chat's messages may have. */
export const PAGE_SIZE = 20;

export interface HistoryRow extends Charge {
  /** "chat" for a reply. */
  kind: string;
}

export interface Payment {
  at: number;
  /** In won. */
  total: number;
  /** Crack's, such as "possibleRefund". */
  status: string;
}

export interface StoryChat {
  id: string;
  storyId: string;
  /** The story's name, which its charges have as their title. */
  story: string;
  messagedAt: string;
  pinned: boolean;
}

export interface StoredReply extends Reply {
  id: string;
}

export interface MessagePage {
  newest: number | undefined;
  oldest: number;
  replies: Array<StoredReply>;
  cursor: string | null;
}

/** The number a charge's additional info of a type starts with, such as 7 of "7%", or 0. */
const infoOf = ({ usageAdditionalInfos }: UsageRow, type: string): number =>
  Number.parseInt(usageAdditionalInfos?.find((info) => info.type === type)?.body ?? '', 10) || 0;

/** When a stored message was started, or NaN for an ID that does not say. */
const startOf = (id: string): number => startedAt(id) ?? Number.NaN;

/** A chat mode as Crack's API gives it. */
interface Model {
  _id: string;
  name: string;
  crackerQuantity: number;
  maxOutput?: { crackerPer100Token: number } | null;
  crackerEvent?: { startDate: string; endDate: string; discountedCrackerQuantity: number } | null;
}

const toMode = ({ _id, name, crackerQuantity, maxOutput, crackerEvent: event }: Model): Mode => ({
  id: _id,
  name,
  price: crackerQuantity,
  stepPrice: maxOutput?.crackerPer100Token ?? 0,
  sale: event
    ? {
        from: Date.parse(event.startDate),
        until: Date.parse(event.endDate),
        price: event.discountedCrackerQuantity,
      }
    : undefined,
});

export type SpendingApi = ReturnType<typeof spendingApi>;

export function spendingApi(request: CrackRequest) {
  const freeLosses = async (type: 'consumed' | 'expired', page: number): Promise<Array<FreeLoss>> =>
    (await requestUsagePage(request, page, type)).map((row) => ({
      at: Date.parse(row.date),
      total: row.balance.free,
    }));

  return {
    async account(): Promise<string> {
      return (await request<{ _id: string }>('Crack', 'get', '/profiles'))._id;
    },

    /** A page of what the account spent, from 1, newest first. A page past the end is empty. */
    async history(page: number): Promise<Array<HistoryRow>> {
      return (await requestUsagePage(request, page)).map((row) => ({
        at: Date.parse(row.date),
        kind: row.kind,
        title: row.title,
        total: row.balance.total,
        thinking: infoOf(row, 'thinking'),
        wiki: infoOf(row, 'wiki'),
      }));
    },

    async balance(): Promise<Balance> {
      // The parts leave the free ones out.
      const [{ quantity }, { paid }] = await Promise.all([
        request<{ quantity: number }>('CrackCash', 'get', '/cash'),
        request<{ paid: number }>('CrackCash', 'get', '/cash/balance'),
      ]);
      return { free: quantity - paid, paid };
    },

    /** A page of what the account received, from 1, newest first. */
    async grants(page: number): Promise<Array<Grant>> {
      return (await requestUsagePage(request, page, 'rewarded')).map((row) => ({
        at: Date.parse(row.date),
        until: Date.parse(row.expiredAt ?? ''),
        title: row.title,
        // Its parts are 0 for some kinds.
        received: row.balance.total,
        total: row.balance.total,
        paid: row.consumedType === 'paid',
      }));
    },

    /** Pages of the free crackers that each charge took, and of those that expired. */
    freeSpent: (page: number) => freeLosses('consumed', page),
    expired: (page: number) => freeLosses('expired', page),

    /** A page of the payments, from 1, newest first, with those that failed or were refunded. */
    async payments(page: number): Promise<Array<Payment>> {
      const params = { limit: PAGE_SIZE, page, type: 'all' };
      const { histories } = await request<{
        histories: Array<{ paymentDate: string; price: string; status: string }>;
      }>('CrackCash', 'get', '/cash/payment-history', params);
      return histories.map(({ paymentDate, price, status }) => ({
        at: Date.parse(paymentDate),
        // "46,000원"
        total: Number(price.replace(/\D/g, '')),
        status,
      }));
    },

    /** The story chat modes, those no longer offered too. */
    async modes(): Promise<Array<Mode>> {
      const params = { serviceType: 'story' };
      const { models } = await request<{ models: Array<Model> }>(
        'CrackGen',
        'get',
        '/v3/chat-models',
        params,
      );
      return models.map(toMode);
    },

    /** What an extended user note adds to each reply. */
    async notePrice(): Promise<number> {
      const { userNoteExtension } = await request<{ userNoteExtension: { cost: number } }>(
        'Crack',
        'get',
        '/cash/costs',
      );
      return userNoteExtension.cost;
    },

    /** A page of the story chats: the pinned ones, then the others, last used first. */
    async chats(
      cursor: string | null,
    ): Promise<{ chats: Array<StoryChat>; cursor: string | null }> {
      const params = { limit: PAGE_SIZE, ...(cursor === null ? null : { cursor }) };
      const { chats, nextCursor } = await request<{
        chats: Array<CrackRoom & { messagedAt?: string; pinnedAt?: string | null }>;
        nextCursor?: string | null;
      }>('CrackGen', 'get', '/v3/chats', params);
      return {
        chats: chats.map(({ _id, story, messagedAt, pinnedAt }) => ({
          id: _id,
          storyId: story?._id ?? '',
          story: story?.name ?? '',
          messagedAt: messagedAt ?? '',
          pinned: !!pinnedAt,
        })),
        cursor: nextCursor || null,
      };
    },

    /** A page of a chat's messages, newest first. */
    async messages(chatId: string, cursor: string | null): Promise<MessagePage> {
      const params = {
        limit: PAGE_SIZE,
        sortOrder: 'desc',
        ...(cursor === null ? null : { cursor }),
      };
      const { messages, nextCursor } = await request<Page>(
        'CrackGen',
        'get',
        `/v3/chats/${chatId}/messages`,
        params,
      );
      return {
        newest: messages.length ? startOf(messages[0]._id) : undefined,
        oldest: messages.length ? startOf(messages[messages.length - 1]._id) : 0,
        replies: messages.flatMap(({ _id: id, role, chatModelId: modeId }) =>
          role === 'assistant' && modeId ? [{ id, start: startOf(id), modeId }] : [],
        ),
        cursor: nextCursor || null,
      };
    },
  };
}
