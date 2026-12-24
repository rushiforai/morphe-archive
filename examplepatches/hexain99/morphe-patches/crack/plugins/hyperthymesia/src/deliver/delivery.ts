// What the reminders add to a chat's messages, for the chat plugin, which puts each message
// together with the blocks of the other plugins the room switched on and may leave reminders out
// for room. A message of a room that allowed it goes out with its preview's `[OOC 기억]` block after
// what the player typed. Crack stores the message, and when the first piece of the reply arrives
// the reply has its context, so the chat plugin takes the block out again, which starts no new
// reply, and the reminder stays out of the chat's history from then on. Until then the chat shows
// the stored message without the block, so the block never shows.
//
// A reroll names no message, and Crack's server writes the new reply from the stored history, which
// no longer holds the block. So before a reroll goes out, the chat plugin asks for the message it
// answers: what the player typed is recalled for as a send would be, with the picks it was sent
// with, and the block is written onto the message until the new reply's first piece. Once Crack
// takes the reroll, the record holds what the new reply was given, or nothing.
//
// An autoPlay writes the reply to the player's last message when that message has none, as after
// the player deleted its reply. It names no message either, so it is given reminders as a reroll
// is, only when the chat's last message is the player's.
//
// A repair is a reroll the player starts from a continuity flag: it is given what a reroll is, with
// the flagged entries ahead as automatic reminders, even in a chat whose rerolls otherwise get none.
//
// Sending reads only what is in memory and waits on nothing. Taking the block out can fail: a
// reply that never starts, a lost connection, or a refused edit leaves the reminder in the stored
// message, and the player is told when the edit fails.
import { PROBLEMS, render, size } from '../compose/preview.ts';
import type { Chip, Preview } from '../compose/preview.ts';
import type { Turn } from '../compose/recall.ts';
import { reasonOf } from '../store/delivery.ts';
import type { DeliveryRecord, Reminder } from '../store/delivery.ts';
import type {
  Block,
  Chip as ChatChip,
  Detail,
  Draft,
  Held,
  Receipt,
  Snapshot,
} from '../../../chat/src/api.ts';
import { lastOfPlayer } from '../../../lib/crack-chat.ts';
import { errorMessage } from '../../../lib/util.ts';

export interface Delivery {
  /**
   * A message is going out in the chat, as typed, before the chat plugin asks what goes with it.
   * The draft's picks and removals leave with it.
   */
  outgoing(draft: Draft): void;
  /**
   * What the reminders add to a message, for the chat plugin: for a draft `outgoing` took note of,
   * the picks as the least and as many automatic reminders as there is room for; for the message a
   * reroll answers, what its text recalls now, once that is worked out. The chat plugin takes the
   * block out again when the reply has started. Null when the draft has no reminders or its chat
   * does not allow them.
   */
  snapshot(draft: Draft): Snapshot | Held | null;
  /** Crack refused the message that went out. */
  refused(chatId: string): void;
  /** Crack stored a message the player sent. */
  stored(chatId: string): void;
  /** Whether the chat's rerolls, or its autoPlays, are given reminders now. */
  rerolls(chatId: string, by: 'reroll' | 'autoPlay'): boolean;
  /** That the block went wrong in a stored message, as the chat plugin tells it. */
  block(what: 'stuck' | 'unadded'): void;
  /** A reroll or an autoPlay is going out in the chat. */
  reroll(chatId: string): void;
  /** Crack took the reroll, or refused it. */
  rerolled(chatId: string, accepted: boolean): void;
  /** Whether a stored message of the chat can be given picks for the next reroll of its reply. */
  repicks(chatId: string): boolean;
  /** Whether the chat's newest reply can be regenerated with entries it missed, which needs its permission for reminders. */
  repairs(chatId: string): boolean;
  /**
   * The player asked to regenerate the newest reply with these entries, by node ID, too: the next
   * reroll is given them ahead of what it recalls, even while rerolls get no reminders otherwise. A
   * send before that reroll drops them.
   */
  repair(chatId: string, nodeIds: ReadonlyArray<string>): void;
  /**
   * The player confirmed an edit of their message to `text`, with this preview and without the
   * entries of `excluded`. They become what the message holds, and what the next reroll of its reply
   * is given, once Crack has stored the edit, or now when `unchanged` says Crack stores nothing.
   */
  confirmed(
    chatId: string,
    messageId: string,
    edit: { text: string; unchanged: boolean; preview: Preview; excluded: ReadonlyArray<string> },
  ): void;
  /** Crack stored the player's edit of a message. */
  edited(chatId: string, messageId: string, content: string): void;
  /**
   * What the chat shows in place of a stored message's text: the message without its reminders,
   * from the moment Crack stores it with them until they are taken out. Undefined for any other
   * text, so a message that still holds them after a failed edit, or that the player changed, shows
   * as it is.
   */
  shown(chatId: string, messageId: string, content: string): string | undefined;
  onChange(listener: () => void): () => void;
}

export interface DeliveryDeps {
  /** Whether the chat uses this plugin. */
  ours(chatId: string): boolean;
  /** Whether the chat's player allowed reminders in its messages. */
  consented(chatId: string): boolean;
  /** Whether the chat's rerolls get reminders too. */
  rerolls(chatId: string): boolean;
  composer: {
    /** What the chat's input holds now: its preview, and the stored message being edited in it, if any. */
    state(chatId: string): { preview: Preview | null; editing: string | null };
    send(chatId: string, message: string): Preview | null;
    delivered(chatId: string): void;
    refused(chatId: string): void;
    remind(
      chatId: string,
      text: string,
      picked: ReadonlyArray<{ nodeId: string; title: string }>,
      recent: ReadonlyArray<Turn>,
      excluded: ReadonlyArray<string>,
      repaired?: ReadonlyArray<string>,
    ): Promise<Preview | null>;
  };
  log: {
    sent(chatId: string, messageId: string, reminders: ReadonlyArray<Reminder>): Promise<void>;
    edited(
      chatId: string,
      messageId: string,
      reminders: ReadonlyArray<Reminder>,
      excluded: ReadonlyArray<string>,
    ): Promise<void>;
    forget(chatId: string, messageId: string): Promise<void>;
    record(chatId: string, messageId: string): Promise<DeliveryRecord | undefined>;
  };
  /** The note a message's reminders start with. */
  note(): string;
  /** Whether the chat's messages in memory end with a reply. False when they are not in memory. */
  answered(chatId: string): boolean;
  /** The chat's newest stored messages, oldest first, read from Crack now. */
  recent(chatId: string): Promise<Array<Turn>>;
  /** Whether the chat plugin's record says the stored message, reading `content`, still holds this plugin's block. */
  holdsBlock(chatId: string, messageId: string, content: string): boolean;
  /** What the chat plugin has the chat show in place of a stored message's text, or undefined. */
  shown(chatId: string, messageId: string, content: string): string | undefined;
  /** Calls back when what `shown` answers changes. Returns the undo. */
  onShown(listener: () => void): () => void;
  /** What a chip's dialog shows of its entry, as the memory page does. Without it, nothing. */
  details?(
    chatId: string,
    chip: { nodeId: string; revision: number },
  ): Promise<ReadonlyArray<Detail>>;
  /** Tells the player something went wrong. */
  alert(message: string): void;
  warn(message: string): void;
}

/** The chat plugin's ID of a chip: the entry and the revision shown. */
const chipId = (nodeId: string, revision: number) => `${nodeId}@${revision}`;
/** The entry of a chip the chat plugin names. */
export const nodeOfChip = (id: string) => id.slice(0, id.lastIndexOf('@'));

const UNSENT: Partial<Record<Chip['status'], NonNullable<ChatChip['unsent']>>> = {
  stale: { label: '바뀜', note: '고른 뒤에 바뀌었거나 이 채팅에서 빠져서 붙지 않습니다.' },
  over: { label: '한도 초과', note: '한도를 넘어 이번 메시지에는 붙지 않습니다.' },
  repeat: { label: '중복', note: '앞의 기억과 같은 문장이라 한 번만 붙습니다.' },
};

const CLEANUP_FAILED =
  '기억을 메시지에서 지우지 못했습니다 — 보낸 메시지에 [OOC 기억]이 남아 있습니다. 메시지를 수정해 지울 수 있습니다.';
const PICKS_LEFT_OUT = '고른 기억을 붙이지 못했습니다 — 메시지는 쓴 그대로 보냈습니다.';
const REROLL_UNREMINDED = '기억을 메시지에 붙이지 못했습니다 — 기억 없이 다시 생성합니다.';

/** How long a reroll waits for its reminders at most. */
const REROLL_WAIT_MS = 10_000;

export function createDelivery(deps: DeliveryDeps): Delivery {
  /** The chats with a message out that Crack has neither stored nor refused. */
  const leaving = new Set<string>();
  /** The chats whose reroll out was given reminders. */
  const given = new Set<string>();
  /** Per chat, the edit the player confirmed that Crack has not stored yet: the text it saves, and what the message holds once it has. */
  const confirmed = new Map<
    string,
    { messageId: string; text: string; reminders: Array<Reminder>; excluded: ReadonlyArray<string> }
  >();
  /** Per chat, the entries the player asked its next reroll to be given besides its own. */
  const repairing = new Map<string, ReadonlyArray<string>>();
  /** Per draft going out: what the composer made of it, and whether its chat has used the plugin since. */
  const offers = new WeakMap<Draft, { preview: Preview; alerted: boolean }>();
  const toReminder = ({ nodeId, revision, title, origin, statement, why }: Chip): Reminder => ({
    nodeId,
    revision,
    title,
    origin,
    statement,
    ...(why
      ? { why: why.by === 'link' ? { by: 'link', from: { title: why.from.title } } : why }
      : null),
  });
  const inChips = (preview: Preview): Array<Reminder> =>
    preview.chips.filter((chip) => chip.status === 'in').map(toReminder);
  const toChatChip = (chatId: string, chip: Chip): ChatChip => ({
    id: chipId(chip.nodeId, chip.revision),
    title: chip.title,
    origin: chip.origin,
    text: chip.statement,
    reason: reasonOf(chip, '쓰고 있는 글'),
    unsent: UNSENT[chip.status],
    details: deps.details?.bind(null, chatId, chip),
  });
  const blockText = (chips: ReadonlyArray<Chip>) =>
    render(
      chips.map((chip) => chip.statement),
      deps.note(),
    ).trimStart();

  /** Crack stored the message with the block of `chips`, or took the reroll the block was written for. */
  function arrived(chatId: string, chips: ReadonlyArray<Chip>, receipt: Receipt): void {
    const { messageId } = receipt;
    if (receipt.kind === 'reroll') {
      given.add(chatId);
    }
    deps.log
      .sent(chatId, messageId, chips.map(toReminder))
      .catch((error: unknown) =>
        deps.warn(`Cannot record what message ${messageId} was sent with: ${errorMessage(error)}`),
      );
  }
  const block = (chatId: string, chips: ReadonlyArray<Chip>): Block => ({
    text: blockText(chips),
    chips: chips.map((chip) => toChatChip(chatId, chip)),
    stored: (receipt) => arrived(chatId, chips, receipt),
  });
  /** The picks, and as many of the automatic reminders as there is room for. One that does not fit is left out and the ones after it are still tried, as in the preview. */
  const fitOf =
    (chatId: string, included: ReadonlyArray<Chip>) =>
    (maxCodePoints: number): Block | null => {
      const chosen = included.filter((chip) => chip.origin === 'manual');
      for (const chip of included) {
        if (chip.origin === 'auto' && size(blockText([...chosen, chip])) <= maxCodePoints) {
          chosen.push(chip);
        }
      }
      return chosen.length && size(blockText(chosen)) <= maxCodePoints
        ? block(chatId, chosen)
        : null;
    };
  const repicks = (chatId: string) =>
    deps.ours(chatId) && deps.consented(chatId) && deps.rerolls(chatId);
  const repairs = (chatId: string) => deps.ours(chatId) && deps.consented(chatId);
  function keep(
    chatId: string,
    messageId: string,
    reminders: ReadonlyArray<Reminder>,
    excluded: ReadonlyArray<string>,
  ): void {
    deps.log
      .edited(chatId, messageId, reminders, excluded)
      .catch((error: unknown) =>
        deps.warn(
          `Cannot record what the edit of message ${messageId} was confirmed with: ${errorMessage(error)}`,
        ),
      );
  }
  /** What a preview adds to its text. `problem` is called when its picks cannot go out as shown. */
  function offered(
    chatId: string,
    preview: Preview,
    current: () => boolean,
    problem: () => void,
  ): Snapshot | Held | null {
    if (preview.problem) {
      problem();
      return {
        problem: PROBLEMS[preview.problem],
        picks: preview.chips
          .filter((chip) => chip.origin === 'manual')
          .map((chip) => toChatChip(chatId, chip)),
      };
    }
    if (!preview.chips.length) {
      return null;
    }
    const included = preview.chips.filter((chip) => chip.status === 'in');
    const picks = included.filter((chip) => chip.origin === 'manual');
    return {
      chips: preview.chips.map((chip) => toChatChip(chatId, chip)),
      current,
      cleanup: 'firstChunk',
      minimum: picks.length ? block(chatId, picks) : undefined,
      fit: fitOf(chatId, included),
    };
  }

  /** What the text of the message a reroll answers recalls now, with the picks it was sent with. */
  function forReroll(draft: Draft & { kind: 'reroll' }): Snapshot | null {
    const { chatId } = draft.room;
    const repaired = repairing.get(chatId) || [];
    repairing.delete(chatId);
    const allowed = () => (repaired.length ? repairs(chatId) : repicks(chatId));
    if (!allowed()) {
      return null;
    }
    return {
      chips: [],
      current: allowed,
      cleanup: 'firstChunk',
      wait: REROLL_WAIT_MS,
      async prepare() {
        const recent = await deps.recent(chatId);
        const index = recent.findIndex((turn) => turn.id === draft.messageId);
        if (index < 0) {
          return () => null;
        }
        const record = await deps.log.record(chatId, draft.messageId);
        const upTo = recent.slice(0, index).concat({ ...recent[index], content: draft.original });
        const picked = (record?.reminders || []).flatMap(({ nodeId, title, origin }) =>
          origin === 'manual' && nodeId ? [{ nodeId, title }] : [],
        );
        const preview = await deps.composer.remind(
          chatId,
          draft.original,
          picked,
          upTo,
          record?.excluded || [],
          repaired,
        );
        if (!preview || !allowed()) {
          return () => null;
        }
        if (preview.problem) {
          deps.alert(PICKS_LEFT_OUT);
          return () => null;
        }
        return fitOf(
          chatId,
          preview.chips.filter((chip) => chip.status === 'in'),
        );
      },
    };
  }

  /** A reroll went out without being given reminders: the record of the message it answers goes, unless the message still holds the block. */
  async function unremind(chatId: string): Promise<void> {
    const recent = await deps.recent(chatId);
    const index = lastOfPlayer(recent);
    if (index < 0) {
      return;
    }
    const { id, content } = recent[index];
    if (id && !deps.holdsBlock(chatId, id, content)) {
      await deps.log.forget(chatId, id);
    }
  }

  return {
    outgoing(draft) {
      const { chatId } = draft.room;
      if (draft.kind !== 'send') {
        return;
      }
      repairing.delete(chatId);
      if (!deps.ours(chatId)) {
        return;
      }
      leaving.add(chatId);
      const preview = deps.composer.send(chatId, draft.original);
      if (preview && deps.consented(chatId)) {
        offers.set(draft, { preview, alerted: false });
      }
    },

    snapshot(draft) {
      const { chatId } = draft.room;
      if (draft.kind === 'reroll') {
        return forReroll(draft);
      }
      if (draft.kind === 'send') {
        const offer = offers.get(draft);
        if (!offer) {
          return null;
        }
        return offered(
          chatId,
          offer.preview,
          () => deps.consented(chatId),
          () => {
            if (!offer.alerted) {
              deps.alert(PICKS_LEFT_OUT);
            }
            offer.alerted = true;
          },
        );
      }
      // What the input holds: shown, and never sent from here.
      const { preview, editing } = deps.composer.state(chatId);
      const shows =
        draft.kind === 'edit'
          ? editing === draft.messageId && repicks(chatId)
          : editing === null && deps.ours(chatId) && deps.consented(chatId);
      return preview && shows
        ? offered(
            chatId,
            preview,
            () => true,
            () => {},
          )
        : null;
    },

    refused(chatId) {
      if (leaving.delete(chatId)) {
        deps.composer.refused(chatId);
      }
    },

    stored(chatId) {
      if (leaving.delete(chatId)) {
        deps.composer.delivered(chatId);
      }
    },

    rerolls: (chatId, by) =>
      by === 'reroll'
        ? repicks(chatId) || (repairs(chatId) && repairing.has(chatId))
        : repicks(chatId) && !deps.answered(chatId),

    block: (what) => deps.alert(what === 'unadded' ? REROLL_UNREMINDED : CLEANUP_FAILED),

    reroll(chatId) {
      given.delete(chatId);
    },

    rerolled(chatId, accepted) {
      repairing.delete(chatId);
      // The chat plugin has told the reroll's block by now that it is stored.
      if (given.delete(chatId) || !accepted || !deps.ours(chatId)) {
        return;
      }
      unremind(chatId).catch((error: unknown) =>
        deps.warn(`Cannot record that a reroll went without reminders: ${errorMessage(error)}`),
      );
    },

    repicks,

    repairs,

    repair(chatId, entries) {
      repairing.set(chatId, entries);
    },

    confirmed(chatId, messageId, edit) {
      confirmed.delete(chatId);
      if (!repicks(chatId)) {
        return;
      }
      const reminders = inChips(edit.preview);
      if (edit.unchanged) {
        keep(chatId, messageId, reminders, edit.excluded);
      } else {
        confirmed.set(chatId, { messageId, text: edit.text, reminders, excluded: edit.excluded });
      }
    },

    edited(chatId, messageId, content) {
      const edit = confirmed.get(chatId);
      if (!edit || edit.messageId !== messageId || edit.text !== content) {
        return;
      }
      confirmed.delete(chatId);
      keep(chatId, messageId, edit.reminders, edit.excluded);
    },

    shown: (chatId, messageId, content) => deps.shown(chatId, messageId, content),
    onChange: (listener) => deps.onShown(listener),
  };
}
