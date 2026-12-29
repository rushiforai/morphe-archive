// Replaces a story chat's short-term, relationship, and goal cards on Crack's server, and puts back
// what they read before.
//
// Crack takes a rewritten card for free only until the player's next message (memory.ts), so the
// server is asked right before each write whether it still is, and nothing is written once it is not
// or once a card reads otherwise than expected. What the cards read before is stored before the
// first write (records.ts), and all cards are read back after the last.
import type { Room } from '../../chat/src/api.ts';
import type { CrackRequest } from '../../lib/crack-chat.ts';
import { memoriesOf, rewrite } from './memory.ts';
import type { Backup, Records } from './records.ts';
import { CARD_NAMES, CARD_TYPES, problemsOf } from './summary.ts';
import type { Card, Memories, Written } from './summary.ts';
import type { Checkpoint } from './turns.ts';

const NOT_FREE =
  '지금은 무료로 수정할 수 없습니다. 크랙이 요약한 뒤 다음 메시지를 보내기 전까지만 무료입니다.';
const CHANGED = '카드가 달라졌습니다. 직접 편집한 내용이 덮이지 않도록 중단했습니다.';
const UNFINISHED = '이 카드들의 저장이 중단된 기록이 있습니다. 먼저 원복해 주세요.';

export interface Draft {
  cards: ReadonlyArray<Card>;
  /** Where the summaries have come to once the cards are stored. */
  next: Checkpoint;
}

export interface ReplacementDeps {
  request: CrackRequest;
  records: Records;
  /** Whether the player wrote on since the last update that this app saw. */
  hasLeft: (chatId: string) => boolean;
  /** Runs work that changes cards, for which the player's next message waits. */
  storing: (room: Room, work: () => Promise<void>) => Promise<void>;
  /** Tells the player which card is being stored. */
  progress: (chatId: string, title: string, detail: string) => void;
}

export const same = (a: Written, b: Written) => a.title === b.title && a.summary === b.summary;

/** Refuses cards some of which were stored and then cut short: what they read first is only in the backup. */
export function mustBeFinished(backup: Backup | undefined, cards: ReadonlyArray<Card>): void {
  if (
    backup?.phase === 'pending' &&
    backup.cards.some(({ id }) => cards.some((c) => c.id === id))
  ) {
    throw new Error(UNFINISHED);
  }
}

/** Each `check` throws once the work it is part of was stopped. */
export function createReplacement(deps: ReplacementDeps) {
  const { request, records } = deps;

  const mustBeOpen = (chatId: string, free: boolean) => {
    if (!free || deps.hasLeft(chatId)) {
      throw new Error(NOT_FREE);
    }
  };

  /** Crack's cards as they are now, while they are free to change. */
  async function readCards(chatId: string, check: () => void): Promise<Memories> {
    const memories = { shortTerm: [], relationship: [], goal: [] } as Record<
      (typeof CARD_TYPES)[number],
      Awaited<ReturnType<typeof memoriesOf>>['items']
    >;
    for (const type of CARD_TYPES) {
      const { items, free } = await memoriesOf(request, chatId, type);
      check();
      mustBeOpen(chatId, free);
      memories[type] = items;
    }
    return memories;
  }

  /**
   * Stores the backup's cards as they were rewritten, or as they were before when `restore`, each
   * only while Crack still has the other text, and reads all of them back. The caller keeps the
   * player's message waiting.
   */
  async function store(chatId: string, cards: Backup['cards'], restore: boolean): Promise<void> {
    const from = (card: Backup['cards'][number]) => (restore ? card.after : card.before);
    const to = (card: Backup['cards'][number]) => (restore ? card.before : card.after);
    for (const [at, card] of cards.entries()) {
      const { items, free } = await memoriesOf(request, chatId, card.type);
      if (!free) {
        throw new Error(NOT_FREE);
      }
      const now = items.find(({ id }) => id === card.id);
      if (!now || (!same(now, from(card)) && !same(now, to(card)))) {
        throw new Error(CHANGED);
      }
      if (same(now, to(card))) {
        continue;
      }
      deps.progress(
        chatId,
        restore ? '원본 복원 중' : '새 카드 저장 중',
        `${CARD_NAMES[card.type]} · ${at + 1} / ${cards.length}`,
      );
      const { title, summary } = to(card);
      await rewrite(
        request,
        chatId,
        card.id,
        card.type === 'goal' ? { summary } : { title, summary },
      );
    }
    for (const type of CARD_TYPES) {
      const { items } = await memoriesOf(request, chatId, type);
      const wrong = cards.some(
        (card) =>
          card.type === type && !items.some((item) => item.id === card.id && same(item, to(card))),
      );
      if (wrong) {
        throw new Error(
          `저장된 ${CARD_NAMES[type]}의 제목 또는 본문이 다릅니다. 백업을 확인하세요.`,
        );
      }
    }
  }

  return {
    readCards,

    /** Checks that nothing changed since the cards were read, then replaces them. */
    async replace(room: Room, { cards, next }: Draft, check: () => void): Promise<void> {
      const { chatId } = room;
      const wrong = cards.find((card) => problemsOf(card).length);
      if (wrong) {
        throw new Error(
          `${CARD_NAMES[wrong.type]} ${wrong.key} · ${problemsOf(wrong).join(' · ')}`,
        );
      }
      const record = await records.read(chatId);
      mustBeFinished(record.backup, cards);
      const now = await readCards(chatId, check);
      if (
        cards.some((card) => !now[card.type].some((i) => i.id === card.id && same(i, card.before)))
      ) {
        throw new Error(CHANGED);
      }
      const backup: Backup = {
        at: Date.now(),
        cards: cards.map(({ type, id, before, after }) => ({ type, id, before, after })),
        previous: record.checkpoint,
        next,
        phase: 'pending',
      };
      await records.change(chatId, () => ({ backup }));
      check();
      mustBeOpen(chatId, true);
      await deps.storing(room, async () => {
        await store(chatId, backup.cards, false);
        await records.change(chatId, () => ({
          checkpoint: next,
          backup: { ...backup, phase: 'complete' },
        }));
      });
    },

    /** Puts back what the last replaced cards read before. Resolves to how many there are. */
    async restore(room: Room, check: () => void): Promise<number> {
      const { chatId } = room;
      const { backup } = await records.read(chatId);
      if (!backup || backup.phase === 'restored') {
        throw new Error('원복할 백업이 없습니다.');
      }
      await readCards(chatId, check);
      await deps.storing(room, async () => {
        await store(chatId, backup.cards, true);
        await records.change(chatId, ({ checkpoint }) => ({
          // A range the player set since then stays.
          checkpoint:
            JSON.stringify(checkpoint) === JSON.stringify(backup.next)
              ? backup.previous
              : checkpoint,
          backup: { ...backup, phase: 'restored' },
        }));
      });
      return backup.cards.length;
    },
  };
}
