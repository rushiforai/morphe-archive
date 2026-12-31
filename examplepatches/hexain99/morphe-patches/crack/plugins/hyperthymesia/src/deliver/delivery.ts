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
// the flagged entries ahead as automatic reminders.
//
// With the switch for it on, the reply before a message holds the message's block in its place, for a
// send, a reroll, and an autoPlay alike, and the chat plugin takes it out at the same time. When no
// reply comes before the message, or that has no space for the block, the message holds what it would with
// the switch off.
//
// Sending reads only what is in memory and waits on nothing. Taking the block out can fail or come
// late: a refused edit, or a reply written while the player is away, leaves the reminder in the
// stored message for a while, and the player is told when the edit fails.
import type { Composer } from '../compose/composer.ts';
import { isListed, isSpeech, LIST_ID, PROBLEMS, render, SPEECH_ID } from '../compose/preview.ts';
import type { Chip, Preview } from '../compose/preview.ts';
import type { Turn } from '../compose/recall.ts';
import { labelOf, reasonOf } from '../store/delivery.ts';
import type { DeliveryLog, Reminder } from '../store/delivery.ts';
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
  /** Whether the chat's rerolls, or its autoPlays, are given reminders now. */
  rerolls(chatId: string, by: 'reroll' | 'autoPlay'): boolean;
  /** That the block went wrong in a stored message, as the chat plugin tells it. */
  block(what: 'stuck' | 'unadded'): void;
  /** A reroll or an autoPlay is going out in the chat. */
  reroll(chatId: string): void;
  /** Crack took the reroll or the autoPlay, or refused it. */
  rerolled(chatId: string, by: 'reroll' | 'autoPlay', accepted: boolean): void;
  /** Whether the chat's messages are given reminders now, also for a reroll of the reply to one. */
  reminds(chatId: string): boolean;
  /**
   * The player asked to regenerate the newest reply with these entries, by node ID, too: the next
   * reroll is given them ahead of what it recalls. A send before that reroll drops them.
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
}

export interface DeliveryDeps {
  /** Whether the chat uses this plugin. */
  ours(chatId: string): boolean;
  /** Whether the chat uses this plugin and its player allowed reminders in its messages. */
  consented(chatId: string): boolean;
  /** Whether the reply before a message holds its reminders. */
  inReply(): boolean;
  composer: Pick<Composer, 'state' | 'send' | 'remind'>;
  log: Pick<DeliveryLog, 'sent' | 'edited' | 'forget' | 'record'>;
  /** The note a message's reminders start with. */
  note(): string;
  /** Whether the chat's messages in memory end with a reply. False when they are not in memory. */
  answered(chatId: string): boolean;
  /** The chat's newest stored messages, oldest first, read from Crack now. */
  recent(chatId: string): Promise<Array<Turn>>;
  /** Whether the chat plugin's record says the stored message, reading `content`, still holds this plugin's block. */
  holdsBlock(chatId: string, messageId: string, content: string): boolean;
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

const GROUPS = [
  { is: isSpeech, by: 'speech', nodeId: SPEECH_ID, name: '호칭·말투' },
  { is: isListed, by: 'standing', nodeId: LIST_ID, name: '늘 붙는 기억' },
] as const;
/** The chips as the player sees them: after the others, one for how the characters speak and one for all the lines of the standing list. What is left out stays by itself. */
const grouped = (chips: ReadonlyArray<Chip>): Array<Chip> => [
  ...chips.filter((chip) => chip.status === 'in' && !GROUPS.some(({ is }) => is(chip))),
  ...GROUPS.flatMap(({ is, by, nodeId, name }): Array<Chip> => {
    const lines = chips.filter((chip) => chip.status === 'in' && is(chip));
    return lines.length
      ? [
          {
            nodeId,
            revision: 0,
            title: `${name} ${lines.length}개`,
            origin: 'auto',
            why: { by },
            statement: lines.map((chip) => chip.statement).join('\n'),
            status: 'in',
          },
        ]
      : [];
  }),
  ...chips.filter((chip) => chip.status !== 'in'),
];

const CLEANUP_FAILED =
  '기억을 메시지에서 지우지 못했습니다 — 보낸 메시지에 [OOC 기억]이 남아 있습니다. 메시지를 수정해 지울 수 있습니다.';
const CLEANUP_FAILED_IN_REPLY =
  '기억을 지우지 못했습니다 — AI 답변이나 보낸 메시지에 [OOC 기억]이 남아 있습니다. 수정해 지울 수 있습니다.';
const PICKS_LEFT_OUT = '고른 기억을 붙이지 못했습니다 — 메시지는 쓴 그대로 보냈습니다.';
const REROLL_UNREMINDED = '기억을 메시지에 붙이지 못했습니다 — 기억 없이 다시 생성합니다.';
const UNREMINDED = '기억을 붙이지 못했습니다 — 이번 답변은 기억 없이 생성합니다.';

/** How long a reroll waits for its reminders at most. */
const REROLL_WAIT_MS = 10_000;

export function createDelivery(deps: DeliveryDeps): Delivery {
  /** The chats whose reroll out was given reminders. */
  const given = new Set<string>();
  /** Per chat, the edit the player confirmed that Crack has not stored yet: the text it saves, and what the message holds once it has. */
  const confirmed = new Map<
    string,
    { messageId: string; text: string; reminders: Array<Reminder>; excluded: ReadonlyArray<string> }
  >();
  /** Per chat, the entries the player asked its next reroll to be given besides its own. */
  const repairing = new Map<string, ReadonlyArray<string>>();
  /** Per draft going out: what the composer made of it. */
  const offers = new WeakMap<Draft, Preview>();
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
    grouped(preview.chips.filter((chip) => chip.status === 'in')).map(toReminder);
  const toChatChip = (chatId: string, chip: Chip): ChatChip => ({
    id: chipId(chip.nodeId, chip.revision),
    title: chip.title,
    label: labelOf(chip),
    origin: chip.origin,
    text: chip.statement,
    reason: reasonOf(chip, '쓰고 있는 글'),
    unsent: UNSENT[chip.status],
    details: deps.details?.bind(null, chatId, chip),
  });
  const blockText = (chips: ReadonlyArray<Chip>) =>
    render(
      chips.filter((chip) => !isListed(chip) && !isSpeech(chip)).map((chip) => chip.statement),
      deps.note(),
      chips.filter(isListed).map((chip) => chip.statement),
      chips.filter(isSpeech).map((chip) => chip.statement),
    ).trimStart();

  /** Crack stored the message with the block of `chips`, or took the reroll the block was written for. */
  function arrived(chatId: string, chips: ReadonlyArray<Chip>, receipt: Receipt): void {
    const { messageId } = receipt;
    if (receipt.kind === 'reroll') {
      given.add(chatId);
    }
    deps.log
      .sent(chatId, messageId, grouped(chips).map(toReminder))
      .catch((error: unknown) =>
        deps.warn(`Cannot record what message ${messageId} was sent with: ${errorMessage(error)}`),
      );
  }
  const block = (
    chatId: string,
    chips: ReadonlyArray<Chip>,
    left?: ReadonlyArray<Chip>,
  ): Block => ({
    text: blockText(chips),
    left: left?.map((chip) => toChatChip(chatId, chip)),
    chips: grouped(chips).map((chip) => toChatChip(chatId, chip)),
    stored: (receipt) => arrived(chatId, chips, receipt),
  });
  /** The picks, and as many of the automatic reminders as there is room for. One that does not fit is left out and the ones after it are still tried, as in the preview. */
  const fitOf =
    (chatId: string, chips: ReadonlyArray<Chip>) =>
    (maxLength: number): Block | null => {
      const included = chips.filter((chip) => chip.status === 'in');
      const chosen = included.filter((chip) => chip.origin === 'manual');
      for (const chip of included) {
        if (chip.origin === 'auto' && blockText([...chosen, chip]).length <= maxLength) {
          chosen.push(chip);
        }
      }
      if (!chosen.length || blockText(chosen).length > maxLength) {
        return null;
      }
      const left = chips
        .filter((chip) => !chosen.includes(chip))
        .map((chip): Chip => (chip.status === 'in' ? { ...chip, status: 'over' } : chip));
      return block(chatId, chosen, left);
    };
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
  /** What a preview adds to its text. */
  function offered(chatId: string, preview: Preview): Snapshot | Held | null {
    if (preview.problem) {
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
    const picks = preview.chips.filter((chip) => chip.status === 'in' && chip.origin === 'manual');
    const { inMessage } = preview;
    return {
      chips: grouped(preview.chips).map((chip) => toChatChip(chatId, chip)),
      current: () => deps.consented(chatId),
      cleanup: 'firstChunk',
      minimum: picks.length ? block(chatId, picks) : undefined,
      fit: fitOf(chatId, preview.chips),
      inMessage: inMessage && (() => offered(chatId, inMessage())),
    };
  }

  /** What the text of the message a reroll answers recalls now, with the picks it was sent with. */
  function forReroll(draft: Draft & { kind: 'reroll' }): Snapshot | null {
    const { chatId } = draft.room;
    const repaired = repairing.get(chatId) || [];
    repairing.delete(chatId);
    if (!deps.consented(chatId)) {
      return null;
    }
    let inMessage: Preview['inMessage'];
    return {
      chips: [],
      current: () => deps.consented(chatId),
      cleanup: 'firstChunk',
      wait: REROLL_WAIT_MS,
      inMessage: () => (inMessage ? offered(chatId, inMessage()) : null),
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
        if (!preview || !deps.consented(chatId)) {
          return () => null;
        }
        if (preview.problem) {
          deps.alert(PICKS_LEFT_OUT);
          return () => null;
        }
        ({ inMessage } = preview);
        return fitOf(chatId, preview.chips);
      },
    };
  }

  /**
   * A reroll or an autoPlay went out without being given reminders: the record of the message it
   * answers goes, unless the message still holds the block. An autoPlay answers the player's message
   * only when it is the chat's last.
   */
  async function unremind(chatId: string, by: 'reroll' | 'autoPlay'): Promise<void> {
    const recent = await deps.recent(chatId);
    const index = lastOfPlayer(recent);
    if (index < 0 || (by === 'autoPlay' && index !== recent.length - 1)) {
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
      const preview = deps.composer.send(chatId, draft.original);
      if (preview && deps.consented(chatId)) {
        offers.set(draft, preview);
      }
    },

    snapshot(draft) {
      const { chatId } = draft.room;
      if (draft.kind === 'reroll') {
        return forReroll(draft);
      }
      if (draft.kind === 'send') {
        const preview = offers.get(draft);
        if (preview?.problem) {
          deps.alert(PICKS_LEFT_OUT);
        }
        return preview ? offered(chatId, preview) : null;
      }
      // What the input holds: shown, and never sent from here.
      const { preview, editing } = deps.composer.state(chatId);
      const shows = editing === (draft.kind === 'edit' ? draft.messageId : null);
      return preview && shows && deps.consented(chatId) ? offered(chatId, preview) : null;
    },

    rerolls: (chatId, by) => deps.consented(chatId) && (by === 'reroll' || !deps.answered(chatId)),

    block(what) {
      const [unadded, stuck] = deps.inReply()
        ? [UNREMINDED, CLEANUP_FAILED_IN_REPLY]
        : [REROLL_UNREMINDED, CLEANUP_FAILED];
      deps.alert(what === 'unadded' ? unadded : stuck);
    },

    reroll(chatId) {
      given.delete(chatId);
    },

    rerolled(chatId, by, accepted) {
      repairing.delete(chatId);
      // The chat plugin has told the reroll's block by now that it is stored.
      if (given.delete(chatId) || !accepted || !deps.ours(chatId)) {
        return;
      }
      if (by === 'autoPlay' && deps.answered(chatId)) {
        return;
      }
      unremind(chatId, by).catch((error: unknown) =>
        deps.warn(`Cannot record that a reroll went without reminders: ${errorMessage(error)}`),
      );
    },

    reminds: (chatId) => deps.consented(chatId),

    repair(chatId, entries) {
      repairing.set(chatId, entries);
    },

    confirmed(chatId, messageId, edit) {
      confirmed.delete(chatId);
      if (!deps.consented(chatId)) {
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
  };
}
