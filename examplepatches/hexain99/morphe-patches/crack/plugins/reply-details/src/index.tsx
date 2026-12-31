// Labels each of the story's replies in a story chat, at its bottom, with its turn number, its length,
// when it was written, and the crackers it cost: "4턴 · 2,381자 · 2026.12.21 17:18 · 크래커 163개".
//
// Turn N is the story's Nth reply since the chat started. A reply answers the turn named by its
// parentTurnId: regenerated replies share it, so they keep the number of the reply they replace, and a
// pull-to-continue reply has a new one, so it is a new turn. The opening message has no parentTurnId
// and is not a turn. A turn the player deletes no longer counts. Neither are a Plot event's direction and entry messages, which are no replies.
// Character chats are left alone.
//
// In Crack:
//   - useGetEpisodeChatMessageList(chatId, sortOrder) (module 8098) is the react-query hook behind a
//     story chat's message list. Its data is the loaded messages, flattened from pages of 10. A Plot
//     event's direction message (kind "eventDirection") has the story's role, "assistant", like a
//     reply, and its entry message has kind "eventEntry".
//   - getChatMessageList (module 4986) fetches one page of /v3/chats/<chatId>/messages:
//     { chatId, cursor, limit, sortOrder }, answering { messages, nextCursor }, newest first for "desc".
//   - Footer (module 8144) is the bottom row of every message, in both the novel and bubble layouts.
//     It holds the latest reply's action buttons and draws nothing for older replies. Module 7165's
//     default export, KeyboardAvoidingView, also has a Footer: a layout slot, not a message's.
//   - While a direction message follows the latest reply, or the player is offered to enter an event,
//     the reply's own Footer is deferred (isFooterDeferred): it draws the continue button at most.
//     EpisodeChatMessageFooter (module 8109) then draws a second Footer for the same reply apart
//     from it, below the direction message or the offer, in a message context of its own with
//     isMostRecentMessage and either isFollowedByDirection or hostsEntryChoice set. A direction
//     message's own row (PlotDirectionMessage, module 8110) has no Footer.
//   - useEpisodeChatMessageState (module 8111) gives the message being drawn, as `message`, and those
//     flags.
//
// A chat opens on its newest messages, and the API gives no turn count, so the plugin reads the whole
// chat once with Crack's own API. Afterwards it fetches only the newest pages, up to a message it has
// already seen, when a reply with a new turn appears, and again every few seconds until the server
// lists that reply, which can lag behind the socket that delivered it. Until it has counted, replies
// show no number rather than a wrong one.
//
// The length, the time, and the cost are those of the reply on screen, so they change when the player
// looks at another regenerated reply of the turn. The length leaves out image links, which the chat
// draws as pictures. The time is when Crack started the reply, which its ID holds. The API gives
// messages no cost, so it is looked up in the account's usage history (costs.ts), for the messages
// Crack has loaded. A reply without a charge there, such as a free one, shows no cost. What was found is
// stored for each chat, so that no reply is looked up twice.
//
// A switch in a story chat's settings screen turns the label off for that chat, which also stops the
// requests for it.
import type { UseInfiniteQueryResult } from '@tanstack/react-query';
import { crackExport, defines, hookFunction } from '../../lib/modules.ts';
import { Fragment, h, useSyncExternalStore } from '../../lib/react.ts';
import type { Node } from '../../lib/react.ts';
import {
  crackHook,
  registerChatSettingRow,
  STORY_ADVANCED_SETTINGS_TITLE,
} from '../../lib/chat-screen.ts';
import { crackIcon, findDesignSystem } from '../../lib/crack.ts';
import {
  createCrackChat,
  isReply,
  nativeCrackRequest,
  storyTurns,
  watchDeletions,
} from '../../lib/crack-chat.ts';
import type { GetChatMessageList, StoryMessage as Message } from '../../lib/crack-chat.ts';
import { openDatabase } from '../../lib/database.ts';
import { pluginDocuments } from '../../lib/documents.ts';
import { createSettingsStore } from '../../lib/settings.ts';
import { cursorTrail, errorMessage, formatCount, isFunction, isRecord } from '../../lib/util.ts';
import { startedAt } from '../../lib/usage-history.ts';
import { costFinder, pricedReplies, usageHistory } from './costs.ts';
import { migrations } from './migrations.ts';
import { replyCost } from './schema.ts';
import { eq } from 'drizzle-orm/sql';

const TITLE = '답변 정보';
const SWITCH = '이 채팅에서 답변 정보 보기';

const SwitchIcon = crackIcon('informationCircleStroke');

/** Crack's hook for a story chat's messages. */
type UseMessageList = (chatId?: string) => UseInfiniteQueryResult<Array<Message>>;

/** What Crack's hook for the message being drawn gives. */
interface MessageState {
  message?: Message | null;
  isMostRecentMessage?: boolean;
  isFooterDeferred?: boolean;
  isFollowedByDirection?: boolean;
  hostsEntryChoice?: boolean;
}

/** What Crack's hook for the chat a message is drawn in gives. A branch's copied messages name the chat they came from. */
interface DataState {
  chatId?: string;
}

interface ChatState {
  /** Newest first. */
  messages: Array<Message>;
  ids: Set<string>;
  /** The messages the player deleted, which count as no turn. */
  deleted: Set<string>;
  synced: boolean;
  syncing: boolean;
  failedAt: number;
  /** The parentTurnIds of replies that have been fetched for. */
  requested: Set<string>;
  /** Fetches since a requested reply was last missing from the server's newest page. */
  refetches: number;
  /** The story's name, which the usage history lists its charges under. */
  title: string;
  /** The messages Crack has loaded. */
  loaded: Array<Message>;
  /** What each reply that is not looked up again cost, null without a charge. Undefined until it is read. */
  settled: Map<string, number | null> | undefined;
  /** How often each other reply's charge was looked for. */
  lookups: Map<string, number>;
  pricing: boolean;
  pricingFailedAt: number;
}

const IMAGE_LINK = /!\[[^\]]*\]\([^)]*\)/g;

function letterCount(content: string): number {
  return Array.from(content.replace(IMAGE_LINK, '').trim()).length;
}

function formatTime(time: number): string {
  const date = new Date(time);
  const two = (value: number) => String(value).padStart(2, '0');
  return (
    `${date.getFullYear()}.${two(date.getMonth() + 1)}.${two(date.getDate())} ` +
    `${two(date.getHours())}:${two(date.getMinutes())}`
  );
}

function labelText(message: Message, turn: number | undefined, cost: number | undefined): string {
  const started = startedAt(message._id);
  return [
    turn && `${turn}턴`,
    // A reply still being written has a temporary ID.
    started && message.content && `${formatCount(letterCount(message.content))}자`,
    started && formatTime(started),
    cost !== undefined && `크래커 ${formatCount(cost)}개`,
  ]
    .filter(Boolean)
    .join(' · ');
}

/** The chats the stored settings turn the label off in. */
function readOff(stored: unknown): { off: ReadonlyArray<string> } {
  const off = isRecord(stored) && Array.isArray(stored.off) ? stored.off : [];
  return { off: off.filter((id): id is string => typeof id === 'string') };
}

function errorText(error: unknown): string {
  const stack: unknown =
    typeof error === 'object' && error !== null ? (error as { stack?: unknown }).stack : undefined;
  return String(stack || error);
}

palace.plugin({
  id: 'reply-details',
  name: 'Reply details',

  init({ onCleanup, db, logger }) {
    const { getModules } = palace.modules;
    const { after, instead } = palace.patcher;

    const PAGE_SIZE = 20;
    const RETRY_AFTER_MS = 60 * 1000;
    // The chat shows a reply as soon as the socket delivers it, and the server can list it a few
    // seconds later; Crack itself polls every 3 seconds for it.
    const REFETCH_AFTER_MS = 3 * 1000;
    const MAX_REFETCHES = 5;
    // How long after its start a reply's charge may still be missing from the usage history.
    const CHARGED_WITHIN_MS = 5 * 60 * 1000;

    // parentTurnId -> turn number, for every chat seen.
    const turnNumbers = new Map<string, number>();
    // Message ID -> crackers, for every reply whose charge was found.
    const costs = new Map<string, number>();
    const listeners = new Set<() => void>();
    let notifyScheduled = false;

    // Called while Crack renders, so listeners hear of it after the render.
    function notify() {
      if (notifyScheduled) {
        return;
      }
      notifyScheduled = true;
      setTimeout(() => {
        notifyScheduled = false;
        listeners.forEach((listener) => listener());
      }, 0);
    }

    function subscribe(listener: () => void) {
      listeners.add(listener);
      return () => {
        listeners.delete(listener);
      };
    }

    const chats = new Map<string, ChatState>();

    const settings = createSettingsStore({
      documents: pluginDocuments(db, migrations),
      parse: readOff,
      report: (message) => logger.error(message),
    });
    const { orm, ready } = openDatabase(db, migrations);
    const isSwitchedOn = (chatId: string) => !settings.get().off.includes(chatId);
    // No chat shows the label until the settings are read, since it may be off in that chat.
    const isOn = (chatId: string) => settings.isLoaded() && isSwitchedOn(chatId);
    settings.subscribe(() => {
      chats.forEach((chat, chatId) => follow(chatId, chat));
      notify();
    });

    function switchOn(chatId: string, on: boolean) {
      settings.change(({ off }) => {
        const others = off.filter((id) => id !== chatId);
        return { off: on ? others : [...others, chatId] };
      });
    }

    onCleanup(
      registerChatSettingRow({
        section: TITLE,
        crackSection: () => STORY_ADVANCED_SETTINGS_TITLE,
        shows: (chat) => chat.kind === 'episode',
        title: SWITCH,
        icon: SwitchIcon,
        value: (chat) => isSwitchedOn(chat.chatId),
        onPress: (chat) => switchOn(chat.chatId, !isSwitchedOn(chat.chatId)),
      }),
    );

    function chatState(chatId: string): ChatState {
      let chat = chats.get(chatId);
      if (!chat) {
        chat = {
          messages: [],
          ids: new Set(),
          deleted: new Set(),
          synced: false,
          syncing: false,
          failedAt: 0,
          requested: new Set(),
          refetches: 0,
          title: '',
          loaded: [],
          settled: undefined,
          lookups: new Map(),
          pricing: false,
          pricingFailedAt: 0,
        };
        chats.set(chatId, chat);
      }
      return chat;
    }

    function renumber(chatId: string, chat: ChatState) {
      const messages = chat.messages.filter(({ _id }) => !chat.deleted.has(_id)).reverse();
      const turns = storyTurns(messages);
      let count = 0;
      let changed = false;
      for (const [index, message] of messages.entries()) {
        if (!isReply(message)) {
          continue;
        }
        const turn = turns[index];
        count = Math.max(count, turn);
        if (turnNumbers.get(message.parentTurnId) !== turn) {
          turnNumbers.set(message.parentTurnId, turn);
          changed = true;
        }
      }
      logger.log(`Chat ${chatId}: ${chat.messages.length} messages, ${count} turns`);
      if (changed) {
        notify();
      }
    }

    /** Fetches the chat's messages newer than those already seen, all of them the first time. */
    function sync(chatId: string, chat: ChatState): boolean {
      if (!isOn(chatId) || chat.syncing || Date.now() - chat.failedAt < RETRY_AFTER_MS) {
        return false;
      }
      const fetchPage = crackExport<GetChatMessageList>('getChatMessageList');
      if (!fetchPage) {
        return false;
      }
      chat.syncing = true;
      const fresh: Array<Message> = [];
      const follow = cursorTrail();

      const next = (cursor: string | undefined): Promise<void> =>
        fetchPage({ chatId, cursor, limit: PAGE_SIZE, sortOrder: 'desc' }).then((response) => {
          let reachedSeen = false;
          for (const message of response.messages) {
            if (chat.ids.has(message._id)) {
              reachedSeen = true;
            } else {
              fresh.push(message);
            }
          }
          const { nextCursor } = response;
          if (reachedSeen || !nextCursor) {
            return;
          }
          follow(nextCursor);
          return next(nextCursor);
        });

      void next(undefined)
        .then(() => {
          chat.messages = fresh.concat(chat.messages);
          fresh.forEach((message) => chat.ids.add(message._id));
          chat.synced = true;
          renumber(chatId, chat);
          refetchLater(chatId, chat);
        })
        .catch((error: unknown) => {
          chat.failedAt = Date.now();
          logger.error(`Cannot count the turns of chat ${chatId}: ${errorText(error)}`);
        })
        .then(() => {
          chat.syncing = false;
        });
      return true;
    }

    const timers = new Set<ReturnType<typeof setTimeout>>();
    onCleanup(() => timers.forEach((timer) => clearTimeout(timer)));

    /** Fetches again, a few times, while a requested reply is not on the server's newest page yet. */
    function refetchLater(chatId: string, chat: ChatState) {
      const missing = [...chat.requested].some((key) => !turnNumbers.has(key));
      if (!missing) {
        chat.refetches = 0;
      }
      if (!missing || chat.refetches >= MAX_REFETCHES) {
        return;
      }
      chat.refetches++;
      const timer = setTimeout(() => {
        timers.delete(timer);
        sync(chatId, chat);
      }, REFETCH_AFTER_MS);
      timers.add(timer);
    }

    const request = nativeCrackRequest();
    const crack = createCrackChat(request);
    const findCosts = costFinder(usageHistory(request));

    /** The chat's stored costs, which the first call reads and shows. */
    async function settledCosts(chatId: string, chat: ChatState) {
      if (!chat.settled) {
        chat.settled = await ready
          .then(() =>
            orm
              .select({ id: replyCost.messageId, cost: replyCost.cost })
              .from(replyCost)
              .where(eq(replyCost.chatId, chatId)),
          )
          .then((rows) => new Map(rows.map(({ id, cost }) => [id, cost])))
          .catch((error: unknown) => {
            logger.error(`Cannot read the costs of chat ${chatId}: ${errorMessage(error)}`);
            return new Map<string, number | null>();
          });
        chat.settled.forEach((cost, id) => {
          if (cost !== null) {
            costs.set(id, cost);
          }
        });
        notify();
      }
      return chat.settled;
    }

    /** Looks up what the loaded replies cost, and a new reply's again until it is charged. */
    async function price(chatId: string, chat: ChatState): Promise<void> {
      if (!isOn(chatId)) {
        return;
      }
      const unsettled = () =>
        pricedReplies(chat.loaded.filter(isReply)).filter(
          ({ id }) => !chat.settled?.has(id) && (chat.lookups.get(id) ?? 0) < MAX_REFETCHES,
        );
      if (
        chat.pricing ||
        !unsettled().length ||
        Date.now() - chat.pricingFailedAt < RETRY_AFTER_MS
      ) {
        return;
      }
      chat.pricing = true;
      try {
        const settled = await settledCosts(chatId, chat);
        const wanted = unsettled();
        if (wanted.length) {
          chat.title ||= await crack.title(chatId);
          if (!chat.title) {
            throw new Error('the story has no name');
          }
          const found = await findCosts(wanted, chat.title);
          const newlySettled: Array<{ chatId: string; messageId: string; cost: number | null }> =
            [];
          for (const { id, start } of wanted) {
            const cost = found.get(id);
            if (cost !== undefined) {
              costs.set(id, cost);
            }
            if (cost !== undefined || Date.now() - start > CHARGED_WITHIN_MS) {
              settled.set(id, cost ?? null);
              newlySettled.push({ chatId, messageId: id, cost: cost ?? null });
            } else {
              chat.lookups.set(id, (chat.lookups.get(id) ?? 0) + 1);
            }
          }
          if (found.size) {
            notify();
          }
          if (newlySettled.length) {
            await orm
              .insert(replyCost)
              .values(newlySettled)
              .onConflictDoNothing()
              .catch((error: unknown) =>
                logger.error(`Cannot save the costs of chat ${chatId}: ${errorMessage(error)}`),
              );
          }
        }
      } catch (error) {
        chat.pricing = false;
        chat.pricingFailedAt = Date.now();
        logger.error(`Cannot read what chat ${chatId} cost: ${errorText(error)}`);
        return;
      }
      // Replies loaded meanwhile wait for this too.
      const timer = setTimeout(() => {
        timers.delete(timer);
        chat.pricing = false;
        void price(chatId, chat);
      }, REFETCH_AFTER_MS);
      timers.add(timer);
    }

    /** Counts and prices what Crack has loaded of a chat and is not counted or priced yet. */
    function follow(chatId: string, chat: ChatState) {
      void price(chatId, chat);
      // Replies of turns not counted yet, such as one just sent. Each starts one fetch, which
      // refetchLater repeats while the server does not list the reply.
      const unknown = chat.loaded
        .filter(isReply)
        .map((message) => message.parentTurnId)
        .filter((key) => !turnNumbers.has(key) && !chat.requested.has(key));
      if ((!chat.synced || unknown.length) && sync(chatId, chat)) {
        unknown.forEach((key) => chat.requested.add(key));
        if (unknown.length) {
          chat.refetches = 0;
        }
      }
    }

    onCleanup(
      watchDeletions(
        (message) => logger.warn(message),
        (chatId, messageId) => {
          const chat = chats.get(chatId);
          if (!chat) {
            return;
          }
          chat.deleted.add(messageId);
          if (chat.synced) {
            renumber(chatId, chat);
          }
        },
      ),
    );

    hookFunction<{ useGetEpisodeChatMessageList: UseMessageList }>(
      { onCleanup },
      'useGetEpisodeChatMessageList',
      (exports, id) => {
        logger.log(`Counting story chat turns in module ${id}`);
        return after(exports, 'useGetEpisodeChatMessageList', (result, args) => {
          const chatId = args[0];
          const { data } = result;
          if (!chatId || !data) {
            return;
          }
          const chat = chatState(chatId);
          chat.loaded = data;
          follow(chatId, chat);
        });
      },
    );

    let useMessageState: (() => MessageState | undefined) | undefined;
    let useDataState: (() => DataState | undefined) | undefined;

    // Inside the footer's 16-point side padding, lines up with the story text's 20. The text is styled
    // like the reroll counter in the footer (RerollStatus), one size smaller.
    function ReplyLabel({ text }: { text: string }) {
      const designSystem = findDesignSystem();
      if (!designSystem) {
        return null;
      }
      const { View, Typo } = designSystem;
      return (
        <View ph={4} pt={8}>
          <Typo size="xs" weight="medium" leading="none" fontColor="lineGray2">
            {text}
          </Typo>
        </View>
      );
    }

    // Draws the label under the footer, so it sits right below every reply's content, below the latest
    // reply's buttons too, and above the extra space Crack leaves under the latest reply. A footer
    // Crack draws apart from its reply gets none: the reply's own, deferred footer has it. Wraps the
    // footer component itself, so its hooks and these run as one component. Only a module's own export
    // matches: finders also try default exports, and compound components such as KeyboardAvoidingView
    // (module 7165), the default export there, carry a Footer slot that draws outside any message.
    const definesFooter = defines<{ Footer: (...args: Array<unknown>) => Node }>({
      Footer: isFunction,
    });
    onCleanup(
      getModules(
        Object.assign(
          (
            exports: unknown,
            id: number,
          ): exports is { Footer: (...args: Array<unknown>) => Node } =>
            palace.metro.modules.get(id) === exports && definesFooter(exports),
          { needs: definesFooter.needs },
        ),
        (exports, id) => {
          onCleanup(
            instead(exports, 'Footer', (args, original) => {
              useMessageState ??= crackHook<MessageState>('useEpisodeChatMessageState');
              useDataState ??= crackHook<DataState>('useEpisodeChatDataState');
              const state = useMessageState();
              const message = state?.message;
              const apart =
                !!state?.isMostRecentMessage &&
                !state.isFooterDeferred &&
                (!!state.isFollowedByDirection || !!state.hostsEntryChoice);
              const reply = isReply(message) && !apart ? message : undefined;
              const chatId = useDataState()?.chatId;
              const on = useSyncExternalStore(subscribe, () => !!chatId && isOn(chatId));
              const turn = useSyncExternalStore(subscribe, () =>
                reply ? turnNumbers.get(reply.parentTurnId) : undefined,
              );
              const cost = useSyncExternalStore(subscribe, () =>
                reply ? costs.get(reply._id) : undefined,
              );
              const footer = original(...args);
              const text = on && reply && labelText(reply, turn, cost);
              if (!text) {
                return footer;
              }
              return (
                <Fragment>
                  {footer}
                  <ReplyLabel text={text} />
                </Fragment>
              );
            }),
          );
          logger.log(`Labeling story chat replies in module ${id}`);
        },
        { max: 1 },
      ),
    );
  },
});
