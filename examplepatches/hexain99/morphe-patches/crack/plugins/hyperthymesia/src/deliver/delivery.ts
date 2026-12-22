// Delivers a draft's reminders by first-chunk cleanup. A message of a room that allowed it goes out
// as exactly its preview: what the player typed, then the `[기억]` block. Crack stores that text and
// echoes it with the stored message's ID. When the first piece of the reply arrives the reply has
// its context, so the message is edited back to what the player typed, which starts no new reply,
// and the reminder stays out of the chat's history from then on. Until that edit has answered, the
// chat shows the stored message as typed, so the block never shows.
//
// A reroll names no message, and Crack's server writes the new reply from the stored history, which
// no longer holds the block. So before a reroll goes out, the chat's newest user message is read
// again, its current text is recalled for as a send would be, with the picks it was sent with, and
// the block is edited onto it. The reroll waits for that edit, and the block is edited out again at
// the first piece of the new reply. Once Crack takes the reroll, the record holds what the new reply
// was given, or nothing.
//
// An autoPlay writes the reply to the player's last message when that message has none, as after
// the player deleted its reply. It names no message either, so it is given reminders as a reroll
// is, only when the chat's last message is the player's.
//
// A repair is a reroll the player starts from a continuity flag: it is given what a reroll is, with
// the flagged entries ahead as automatic reminders, even in a chat whose rerolls otherwise get none.
//
// Sending reads only what is in memory and waits on nothing. Cleanup can fail: a reply that never
// starts, a lost connection, or a refused edit leaves the reminder in the stored message, and the
// player is told when the edit fails. The edit writes what the player typed when they sent, so it
// would also undo a correction they made to the message in between.
import type { Preview } from '../compose/preview.ts';
import type { Turn } from '../compose/recall.ts';
import type { DeliveryRecord, Reminder } from '../store/delivery.ts';
import { errorMessage } from '../../../lib/util.ts';

export interface Delivery {
  /** A message is going out in the chat. Returns the text to send in its place. */
  outgoing(chatId: string, message: string): string;
  /** Crack refused the message that went out. */
  refused(chatId: string): void;
  /** Crack stored a message the player sent. */
  stored(chatId: string, messageId: string, content: string): void;
  /** A piece of the reply arrived. */
  chunk(chatId: string): void;
  /** The reply has finished. */
  replied(chatId: string): void;
  /**
   * A reroll is going out in the chat. Resolves when it may go out, once the message it answers holds
   * what the new reply should be given. Null when it may go out at once.
   */
  reroll(chatId: string): Promise<void> | null;
  /** Crack took the reroll, or refused it. */
  rerolled(chatId: string, accepted: boolean): void;
  /**
   * An autoPlay is going out in the chat. Resolves when it may go out: when the chat's last message
   * is the player's, once that message holds what its reply should be given, as for a reroll. Null
   * when it may go out at once.
   */
  autoPlay(chatId: string): Promise<void> | null;
  /** Crack took the autoPlay, or refused it. */
  autoPlayed(chatId: string, accepted: boolean): void;
  /** Whether a stored message of the chat can be given picks for the next reroll of its reply. */
  repicks(chatId: string): boolean;
  /** Whether the chat's newest reply can be regenerated with entries it missed, which needs its permission for reminders. */
  repairs(chatId: string): boolean;
  /**
   * The player asked to regenerate the newest reply with these entries, by node ID, too: the next
   * reroll is given them ahead of what it recalls, even while rerolls get no reminders otherwise. A
   * send before that reroll drops them.
   */
  repair(chatId: string, nodeIds: readonly string[]): void;
  /**
   * The player confirmed an edit of their message to `text`, with this preview and without the
   * entries of `excluded`. They become what the message holds, and what the next reroll of its reply
   * is given, once Crack has stored the edit, or now when `unchanged` says Crack stores nothing.
   */
  confirmed(
    chatId: string,
    messageId: string,
    edit: { text: string; unchanged: boolean; preview: Preview; excluded: readonly string[] },
  ): void;
  /** Crack stored the player's edit of a message. */
  edited(chatId: string, messageId: string, content: string): void;
  /**
   * What the chat shows in place of a stored message's text: what the player typed, from the moment
   * Crack stores the message with its addition until the edit that takes the addition out has
   * answered. Undefined for any other text, so a message that still holds its addition after a
   * failed edit, or that the player changed, shows as it is.
   */
  shown(messageId: string, content: string): string | undefined;
  onChange(listener: () => void): () => void;
}

export interface DeliveryDeps {
  /** Whether the chat uses this plugin. */
  ours(chatId: string): boolean;
  /** Claims the chat for this plugin as it is used now. The result tells whether the chat has used this plugin ever since. */
  claim(chatId: string): () => boolean;
  /** Whether the chat's player allowed reminders in its messages. */
  consented(chatId: string): boolean;
  /** Whether the chat's rerolls get reminders too. */
  rerolls(chatId: string): boolean;
  composer: {
    send(chatId: string, message: string): Preview | null;
    delivered(chatId: string): void;
    refused(chatId: string): void;
    remind(
      chatId: string,
      text: string,
      picked: readonly { nodeId: string; title: string }[],
      recent: readonly Turn[],
      excluded: readonly string[],
      repaired?: readonly string[],
    ): Promise<Preview | null>;
  };
  log: {
    sent(
      chatId: string,
      messageId: string,
      addition: string,
      reminders: readonly Reminder[],
    ): Promise<void>;
    cleaned(chatId: string, messageId: string): Promise<void>;
    edited(
      chatId: string,
      messageId: string,
      reminders: readonly Reminder[],
      excluded: readonly string[],
    ): Promise<void>;
    forget(chatId: string, messageId: string): Promise<void>;
    record(chatId: string, messageId: string): Promise<DeliveryRecord | undefined>;
  };
  /** Whether the chat's messages in memory end with a reply. False when they are not in memory. */
  answered(chatId: string): boolean;
  /** The chat's newest stored messages, oldest first, read from Crack now. */
  recent(chatId: string): Promise<Turn[]>;
  /** Edits a stored message. Resolves with whether Crack took the edit. */
  edit(
    chatId: string,
    messageId: string,
    text: string,
  ): Promise<{ ok: boolean; status: number; error?: string }>;
  /** Shows a message's new text in the chat on screen. */
  show(messageId: string, content: string): void;
  /** Tells the player something went wrong. */
  alert(message: string): void;
  warn(message: string): void;
}

export const CLEANUP_FAILED =
  '기억을 메시지에서 지우지 못했습니다 — 보낸 메시지에 [기억]이 남아 있습니다. 메시지를 수정해 지울 수 있습니다.';
export const PICKS_LEFT_OUT = '고른 기억을 붙이지 못했습니다 — 메시지는 쓴 그대로 보냈습니다.';
export const REROLL_UNREMINDED = '기억을 메시지에 붙이지 못했습니다 — 기억 없이 다시 생성합니다.';

/** A message that went out with an addition, until it is edited back. */
interface Pending {
  typed: string;
  addition: string;
  /** The reminders the addition is made of, in its order. */
  reminders: Reminder[];
  /** The stored message, once Crack has echoed it. */
  messageId: string | null;
  /** Whether a piece of the reply has arrived. */
  replying: boolean;
}

export function createDelivery(deps: DeliveryDeps): Delivery {
  const pending = new Map<string, Pending>();
  /** The chats with a message out that Crack has neither stored nor refused. */
  const leaving = new Set<string>();
  /** Per stored message whose addition is not edited out yet: the text that went out, and what was typed. */
  const covered = new Map<string, { sent: string; typed: string }>();
  /** Per chat with a reroll out: the message it answers and what the new reply is given, until Crack answers. */
  const rerolls = new Map<string, { messageId: string; addition: string; reminders: Reminder[] }>();
  /** Per chat, the edit the player confirmed that Crack has not stored yet: the text it saves, and what the message holds once it has. */
  const confirmed = new Map<
    string,
    { messageId: string; text: string; reminders: Reminder[]; excluded: readonly string[] }
  >();
  /** Per chat, the entries the player asked its next reroll to be given besides its own. */
  const repairing = new Map<string, readonly string[]>();
  const listeners = new Set<() => void>();
  const inChips = (preview: Preview): Reminder[] =>
    preview.chips
      .filter((chip) => chip.status === 'in')
      .map(({ nodeId, revision, title, origin, statement, why }) => ({
        nodeId,
        revision,
        title,
        origin,
        statement,
        ...(why
          ? { why: why.by === 'link' ? { by: 'link', from: { title: why.from.title } } : why }
          : {}),
      }));
  const repicks = (chatId: string) =>
    deps.ours(chatId) && deps.consented(chatId) && deps.rerolls(chatId);
  function keep(
    chatId: string,
    messageId: string,
    reminders: readonly Reminder[],
    excluded: readonly string[],
  ): void {
    deps.log
      .edited(chatId, messageId, reminders, excluded)
      .catch((error: unknown) =>
        deps.warn(
          `Cannot record what the edit of message ${messageId} was confirmed with: ${errorMessage(error)}`,
        ),
      );
  }
  function uncover(messageId: string): void {
    covered.delete(messageId);
    listeners.forEach((listener) => listener());
  }

  function clean(chatId: string, sent: Pending & { messageId: string }): void {
    pending.delete(chatId);
    const { messageId, typed } = sent;
    const failed = (why: string) => {
      uncover(messageId);
      deps.warn(`Cannot edit the reminders out of message ${messageId}: ${why}`);
      deps.alert(CLEANUP_FAILED);
    };
    deps.edit(chatId, messageId, typed).then(
      (result) => {
        if (!result.ok) return failed(result.error || `HTTP ${result.status}`);
        deps.show(messageId, typed);
        uncover(messageId);
        deps.log
          .cleaned(chatId, messageId)
          .catch((error: unknown) =>
            deps.warn(`Cannot record the cleanup of message ${messageId}: ${errorMessage(error)}`),
          );
      },
      (error: unknown) => failed(errorMessage(error)),
    );
  }

  /** Edits the chat's message back when it is stored and its reply has what it was sent with. */
  function cleanWhenDue(chatId: string, replied: boolean): void {
    const sent = pending.get(chatId);
    if (!sent || sent.messageId === null || !(sent.replying || replied)) return;
    clean(chatId, { ...sent, messageId: sent.messageId });
  }

  /**
   * Edits onto the message a reroll answers the block its current text recalls, or takes out a block
   * it holds that recalls nothing now. The chat can stop allowing the block while it is recalled, so
   * that is asked again before the edit; a block the message already holds is taken out all the
   * same. `unanswered` is for an autoPlay, which answers that message only when it is the chat's last.
   * `repaired` are the node IDs of entries the player asked for from a continuity flag.
   */
  async function attach(
    chatId: string,
    held: () => boolean,
    unanswered = false,
    repaired: readonly string[] = [],
  ): Promise<void> {
    const allowed = () =>
      held() && deps.consented(chatId) && (repaired.length > 0 || deps.rerolls(chatId));
    const recent = await deps.recent(chatId);
    const index = recent.map((turn) => turn.role).lastIndexOf('user');
    if (index < 0 || (unanswered && index !== recent.length - 1)) return;
    const message = recent[index];
    if (!message.id) return;
    const messageId = message.id;
    const { content } = message;
    // The message may still hold an addition: one whose cleanup is under way, or one a failed cleanup left.
    const record = await deps.log.record(chatId, messageId);
    const cover = covered.get(messageId);
    const typed =
      cover && cover.sent === content
        ? cover.typed
        : record && record.state === 'sent' && record.addition && content.endsWith(record.addition)
          ? content.slice(0, -record.addition.length)
          : content;
    if (!allowed()) return;
    const upTo = recent.slice(0, index).concat({ ...message, content: typed });
    const picked = (record?.reminders || []).flatMap(({ nodeId, title, origin }) =>
      origin === 'manual' && nodeId ? [{ nodeId, title }] : [],
    );
    const preview = await deps.composer.remind(
      chatId,
      typed,
      picked,
      upTo,
      record?.excluded || [],
      repaired,
    );
    if (!preview) return;
    const attaches = allowed();
    if (!attaches && typed === content) return;
    if (attaches && preview.problem) deps.alert(PICKS_LEFT_OUT);
    const addition = attaches && !preview.problem ? preview.addition : '';
    const text = typed + addition;
    if (text !== content) {
      if (addition) covered.set(messageId, { sent: text, typed });
      const result = await deps
        .edit(chatId, messageId, text)
        .catch((error: unknown) => ({ ok: false, status: 0, error: errorMessage(error) }));
      if (!result.ok) {
        if (addition) uncover(messageId);
        deps.warn(
          `Cannot edit the reminders onto message ${messageId} for a reroll: ${result.error || `HTTP ${result.status}`}`,
        );
        if (addition) deps.alert(REROLL_UNREMINDED);
        return;
      }
      if (!addition) {
        deps.show(messageId, typed);
        uncover(messageId);
        deps.log
          .cleaned(chatId, messageId)
          .catch((error: unknown) =>
            deps.warn(`Cannot record the cleanup of message ${messageId}: ${errorMessage(error)}`),
          );
      }
    }
    const reminders = addition ? inChips(preview) : [];
    if (addition) pending.set(chatId, { typed, addition, reminders, messageId, replying: false });
    rerolls.set(chatId, { messageId, addition, reminders });
  }

  /** Crack answered the reroll or autoPlay that `attach` decided for: records what the new reply is given. Returns whether one was decided for. */
  function given(chatId: string, accepted: boolean): boolean {
    const decided = rerolls.get(chatId);
    rerolls.delete(chatId);
    if (!decided) return false;
    if (!accepted) {
      cleanWhenDue(chatId, true);
      return true;
    }
    const { messageId, addition, reminders } = decided;
    const recorded = addition
      ? deps.log.sent(chatId, messageId, addition, reminders)
      : deps.log.forget(chatId, messageId);
    recorded.catch((error: unknown) =>
      deps.warn(
        `Cannot record what the new reply to message ${messageId} was given: ${errorMessage(error)}`,
      ),
    );
    return true;
  }

  /** A reroll went out without being given reminders: the record of the message it answers goes, unless the message still holds its addition. */
  async function unremind(chatId: string): Promise<void> {
    const recent = await deps.recent(chatId);
    const index = recent.map((turn) => turn.role).lastIndexOf('user');
    if (index < 0) return;
    const { id, content } = recent[index];
    if (!id) return;
    const record = await deps.log.record(chatId, id);
    if (record && !(record.addition && content.endsWith(record.addition)))
      await deps.log.forget(chatId, id);
  }

  return {
    outgoing(chatId, message) {
      repairing.delete(chatId);
      if (!deps.ours(chatId)) return message;
      // A message still waiting for its reply is edited back before the next one goes out.
      cleanWhenDue(chatId, true);
      pending.delete(chatId);
      leaving.add(chatId);
      const preview = deps.composer.send(chatId, message);
      if (!preview || !deps.consented(chatId)) return message;
      if (preview.problem) {
        deps.alert(PICKS_LEFT_OUT);
        return message;
      }
      if (!preview.addition) return message;
      pending.set(chatId, {
        typed: message,
        addition: preview.addition,
        reminders: inChips(preview),
        messageId: null,
        replying: false,
      });
      return preview.text;
    },

    refused(chatId) {
      if (!leaving.delete(chatId)) return;
      pending.delete(chatId);
      deps.composer.refused(chatId);
    },

    stored(chatId, messageId, content) {
      if (!leaving.delete(chatId)) return;
      deps.composer.delivered(chatId);
      const sent = pending.get(chatId);
      if (!sent) return;
      // Only the exact text that went out identifies the stored message as the one to edit back.
      if (content !== sent.typed + sent.addition) {
        pending.delete(chatId);
        deps.warn(`Message ${messageId} is not the text that went out, so it is left as it is`);
        return;
      }
      sent.messageId = messageId;
      covered.set(messageId, { sent: content, typed: sent.typed });
      deps.log
        .sent(chatId, messageId, sent.addition, sent.reminders)
        .catch((error: unknown) =>
          deps.warn(
            `Cannot record what message ${messageId} was sent with: ${errorMessage(error)}`,
          ),
        );
      cleanWhenDue(chatId, false);
    },

    chunk(chatId) {
      const sent = pending.get(chatId);
      if (!sent) return;
      sent.replying = true;
      cleanWhenDue(chatId, false);
    },

    replied(chatId) {
      cleanWhenDue(chatId, true);
    },

    reroll(chatId) {
      rerolls.delete(chatId);
      const repaired = repairing.get(chatId) || [];
      repairing.delete(chatId);
      const held = deps.claim(chatId);
      if (!held() || !deps.consented(chatId) || !(repaired.length || deps.rerolls(chatId)))
        return null;
      return attach(chatId, held, false, repaired).catch((error: unknown) =>
        deps.warn(`Cannot give a reroll its reminders: ${errorMessage(error)}`),
      );
    },

    rerolled(chatId, accepted) {
      if (given(chatId, accepted)) return;
      if (accepted && deps.ours(chatId))
        unremind(chatId).catch((error: unknown) =>
          deps.warn(`Cannot record that a reroll went without reminders: ${errorMessage(error)}`),
        );
    },

    autoPlay(chatId) {
      rerolls.delete(chatId);
      const held = deps.claim(chatId);
      if (!held() || !deps.consented(chatId) || !deps.rerolls(chatId) || deps.answered(chatId))
        return null;
      return attach(chatId, held, true).catch((error: unknown) =>
        deps.warn(`Cannot give an autoPlay its reminders: ${errorMessage(error)}`),
      );
    },

    autoPlayed(chatId, accepted) {
      given(chatId, accepted);
    },

    repicks,

    repairs: (chatId) => deps.ours(chatId) && deps.consented(chatId),

    repair(chatId, entries) {
      repairing.set(chatId, entries);
    },

    confirmed(chatId, messageId, edit) {
      confirmed.delete(chatId);
      if (!repicks(chatId)) return;
      const reminders = inChips(edit.preview);
      if (edit.unchanged) keep(chatId, messageId, reminders, edit.excluded);
      else
        confirmed.set(chatId, { messageId, text: edit.text, reminders, excluded: edit.excluded });
    },

    edited(chatId, messageId, content) {
      const edit = confirmed.get(chatId);
      if (!edit || edit.messageId !== messageId || edit.text !== content) return;
      confirmed.delete(chatId);
      keep(chatId, messageId, edit.reminders, edit.excluded);
    },

    shown(messageId, content) {
      const cover = covered.get(messageId);
      return cover && cover.sent === content ? cover.typed : undefined;
    },

    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
  };
}
