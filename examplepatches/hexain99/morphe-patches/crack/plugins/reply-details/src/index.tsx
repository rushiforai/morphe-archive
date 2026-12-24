// Labels each of the story's replies in a story chat, at its bottom, with its turn number, its length,
// when it was written, and the crackers it cost: "4턴 · 2,381자 · 2026.12.21 17:18 · 크래커 163개".
//
// Turn N is the story's Nth reply since the chat started. A reply answers the turn named by its
// parentTurnId: regenerated replies share it, so they keep the number of the reply they replace, and a
// pull-to-continue reply has a new one, so it is a new turn. The opening message has no parentTurnId
// and is not a turn. Neither are a Plot event's direction and entry messages, which are no replies.
// Character chats are left alone.
//
// In Crack:
//   - useGetEpisodeChatMessageList(chatId, sortOrder) (module 8135) is the react-query hook behind a
//     story chat's message list. Its data is the loaded messages, flattened from pages of 10. A Plot
//     event's direction message (kind "eventDirection") has the story's role, "assistant", like a
//     reply, and its entry message has kind "eventEntry".
//   - getChatMessageList (module 4653) fetches one page of /v3/chats/<chatId>/messages:
//     { chatId, cursor, limit, sortOrder }, answering { messages, nextCursor }, newest first for "desc".
//   - Footer (module 8181) is the bottom row of every message, in both the novel and bubble layouts.
//     It holds the latest reply's action buttons and draws nothing for older replies. Module 7170's
//     default export, KeyboardAvoidingView, also has a Footer: a layout slot, not a message's.
//   - While a direction message follows the latest reply, or the player is offered to enter an event,
//     the reply's own Footer is deferred (isFooterDeferred): it draws the continue button at most.
//     EpisodeChatMessageFooter (module 8146) then draws a second Footer for the same reply apart
//     from it, below the direction message or the offer, in a message context of its own with
//     isMostRecentMessage and either isFollowedByDirection or hostsEntryChoice set. A direction
//     message's own row (PlotDirectionMessage, module 8147) has no Footer.
//   - useEpisodeChatMessageState (module 8148) gives the message being drawn, as `message`, and those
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
import { defines } from '../../lib/modules.ts';
import { Fragment, h, useSyncExternalStore } from '../../lib/react.ts';
import type { Component, Node } from '../../lib/react.ts';
import { registerChatSettingRow, STORY_ADVANCED_SETTINGS_TITLE } from '../../lib/chat-screen.ts';
import { crackIcon } from '../../lib/crack.ts';
import { createCrackChat, nativeCrackRequest } from '../../lib/crack-chat.ts';
import { openDatabase } from '../../lib/database.ts';
import { pluginDocuments } from '../../lib/documents.ts';
import { cursorTrail, errorMessage, formatCount, isFunction, isRecord } from '../../lib/util.ts';
import { costFinder, pricedReplies, startedAt, usageHistory } from './costs.ts';
import { migrations } from './migrations.ts';
import { replyCost } from './schema.ts';
import { eq } from 'drizzle-orm/sql';

const TITLE = '답변 정보';
const SWITCH = '이 채팅에서 답변 정보 보기';

/** Crack's InformationCircleStroke icon. */
const SwitchIcon = crackIcon([
  '0 0 24 24',
  [
    ['M11.21 6.51v2h1.6v-2zM14.01 17.1H10.3v-1.6h1.07v-4.02h-.7v-1.6h2.3v5.62h1.04z'],
    [
      'M12.01 1.99c-5.534 0-10.02 4.486-10.02 10.02s4.486 10.02 10.02 10.02 10.02-4.486 10.02-10.02S17.544 1.99 12.01 1.99M3.59 12.01a8.42 8.42 0 1 1 16.84 0 8.42 8.42 0 0 1-16.84 0',
      true,
    ],
  ],
]);

/** A message of a chat, as far as numbering reads it. */
interface Message {
  _id: string;
  role: string;
  content?: string;
  parentTurnId?: string;
  /** "eventDirection" and "eventEntry" for a Plot event's messages. Replies have none of the two. */
  kind?: string;
}

/** A story reply: the story's message that answers a turn. */
interface Reply extends Message {
  parentTurnId: string;
}

interface MessagePage {
  messages?: Array<Message | null>;
  nextCursor?: string | null;
}

type GetChatMessageList = (params: {
  chatId: string;
  cursor: string | undefined;
  limit: number;
  sortOrder: 'desc';
}) => Promise<MessagePage | null | undefined>;

/** Crack's hook for a story chat's messages. */
type UseMessageList = (chatId?: string) => { data?: Array<Message | null> } | null | undefined;

/** Crack's hook for the message being drawn. */
type UseMessageState = () => {
  message?: Message | null;
  isMostRecentMessage?: boolean;
  isFooterDeferred?: boolean;
  isFollowedByDirection?: boolean;
  hostsEntryChoice?: boolean;
};

/** Crack's hook for the chat a message is drawn in. A branch's copied messages name the chat they came from. */
type UseDataState = () => { chatId?: string };

interface ChatState {
  /** Newest first. */
  messages: Array<Message>;
  ids: Set<string>;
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
  loaded: Array<Message | null>;
  /** What each reply that is not looked up again cost, null without a charge. Undefined until it is read. */
  settled: Map<string, number | null> | undefined;
  /** How often each other reply's charge was looked for. */
  lookups: Map<string, number>;
  pricing: boolean;
  pricingFailedAt: number;
}

/** Crack's design system, as far as the label uses it. */
interface DesignSystem {
  View: Component<{ ph: number; pt: number; children?: Node }>;
  Typo: Component<{
    size: 'xs';
    weight: 'medium';
    leading: 'none';
    fontColor: 'lineGray2';
    children?: Node;
  }>;
}

function isReply(message: Message | null | undefined): message is Reply {
  return (
    !!message &&
    message.role === 'assistant' &&
    !!message.parentTurnId &&
    message.kind !== 'eventDirection' &&
    message.kind !== 'eventEntry'
  );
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

function labelText(message: Reply, turn: number | undefined, cost: number | undefined): string {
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

/** The chats a stored settings document turns the label off in. */
function readOff(text: string | null): Array<string> {
  const settings: unknown = text === null ? null : JSON.parse(text);
  return isRecord(settings) && Array.isArray(settings.off)
    ? settings.off.filter((id): id is string => typeof id === 'string')
    : [];
}

/** The costs a chat's stored document holds, by reply ID. */
function errorText(error: unknown): string {
  const stack: unknown =
    typeof error === 'object' && error !== null ? (error as { stack?: unknown }).stack : undefined;
  return String(stack || error);
}

palace.plugin({
  id: 'reply-details',
  name: 'Reply details',

  init({ onCleanup, db, logger }) {
    const { getModules, withProps } = palace.modules;
    const { after, instead } = palace.patcher;

    const PAGE_SIZE = 20;
    const MAX_PAGES = 1000;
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

    let getChatMessageList: GetChatMessageList | undefined;
    const chats = new Map<string, ChatState>();

    const documents = pluginDocuments(db, migrations);
    const { orm, ready } = openDatabase(db, migrations);
    // The chats the label is turned off in. Undefined until they are read, when no chat shows it.
    let off: Set<string> | undefined;
    let writing: Promise<unknown> = Promise.resolve();
    const isOn = (chatId: string) => off !== undefined && !off.has(chatId);
    void documents
      .read('settings')
      .then(readOff)
      .catch((error: unknown) => {
        logger.error(`Cannot read the settings: ${errorMessage(error)}`);
        return [];
      })
      .then((chatIds) => {
        off = new Set(chatIds);
        chats.forEach((chat, chatId) => follow(chatId, chat));
        notify();
      });

    function toggle(chatId: string) {
      if (!off) {
        return;
      }
      if (!off.delete(chatId)) {
        off.add(chatId);
      }
      const chat = chats.get(chatId);
      if (chat) {
        follow(chatId, chat);
      }
      notify();
      const text = JSON.stringify({ off: [...off] });
      writing = writing
        .then(() => documents.write('settings', text))
        .catch((error: unknown) =>
          logger.error(`Cannot save the settings: ${errorMessage(error)}`),
        );
    }

    onCleanup(
      registerChatSettingRow({
        section: TITLE,
        crackSection: () => STORY_ADVANCED_SETTINGS_TITLE,
        shows: (chat) => chat.kind === 'episode',
        title: SWITCH,
        icon: SwitchIcon,
        value: (chat) => isOn(chat.chatId),
        onPress: (chat) => toggle(chat.chatId),
      }),
    );

    function chatState(chatId: string): ChatState {
      let chat = chats.get(chatId);
      if (!chat) {
        chat = {
          messages: [],
          ids: new Set(),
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
      let turn = 0;
      let changed = false;
      const seen = new Set<string>();
      for (const message of chat.messages.slice().reverse()) {
        if (!isReply(message) || seen.has(message.parentTurnId)) {
          continue;
        }
        seen.add(message.parentTurnId);
        turn++;
        if (turnNumbers.get(message.parentTurnId) !== turn) {
          turnNumbers.set(message.parentTurnId, turn);
          changed = true;
        }
      }
      logger.log(`Chat ${chatId}: ${chat.messages.length} messages, ${turn} turns`);
      if (changed) {
        notify();
      }
    }

    /** Fetches the chat's messages newer than those already seen, all of them the first time. */
    function sync(chatId: string, chat: ChatState): boolean {
      const fetchPage = getChatMessageList;
      if (
        !isOn(chatId) ||
        chat.syncing ||
        !fetchPage ||
        Date.now() - chat.failedAt < RETRY_AFTER_MS
      ) {
        return false;
      }
      chat.syncing = true;
      const fresh: Array<Message> = [];
      const follow = cursorTrail();
      let pages = 0;
      let counted = false;

      const next = (cursor: string | undefined): Promise<void> =>
        Promise.resolve(fetchPage({ chatId, cursor, limit: PAGE_SIZE, sortOrder: 'desc' })).then(
          (response) => {
            let reachedSeen = false;
            for (const message of (response && response.messages) || []) {
              if (!message) {
                continue;
              }
              if (chat.ids.has(message._id)) {
                reachedSeen = true;
              } else {
                fresh.push(message);
              }
            }
            const nextCursor = response && response.nextCursor;
            if (reachedSeen || !nextCursor) {
              return;
            }
            follow(nextCursor);
            if (++pages >= MAX_PAGES) {
              throw new Error(`more than ${MAX_PAGES} pages`);
            }
            return next(nextCursor);
          },
        );

      void next(undefined)
        .then(() => {
          if (!chat.synced && fresh.length) {
            const oldest = fresh[fresh.length - 1];
            logger.log(
              `Chat ${chatId}: oldest message is ${oldest.role}, fields ${Object.keys(oldest).join(',')}`,
            );
          }
          chat.messages = fresh.concat(chat.messages);
          fresh.forEach((message) => chat.ids.add(message._id));
          chat.synced = true;
          renumber(chatId, chat);
          counted = true;
        })
        .catch((error: unknown) => {
          chat.failedAt = Date.now();
          logger.error(`Cannot count the turns of chat ${chatId}: ${errorText(error)}`);
        })
        .then(() => {
          chat.syncing = false;
          if (counted) {
            refetchLater(chatId, chat);
          }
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
      getModules(
        defines<{ getChatMessageList: GetChatMessageList }>({ getChatMessageList: isFunction }),
        (api) => {
          getChatMessageList = (params) => api.getChatMessageList(params);
        },
        { max: 1 },
      ),
    );

    onCleanup(
      getModules(
        defines<{ useGetEpisodeChatMessageList: UseMessageList }>({
          useGetEpisodeChatMessageList: isFunction,
        }),
        (exports, id) => {
          onCleanup(
            after(exports, 'useGetEpisodeChatMessageList', (result, args) => {
              const chatId = args[0];
              const data = result?.data;
              if (typeof chatId !== 'string' || !chatId || !Array.isArray(data)) {
                return;
              }
              const chat = chatState(chatId);
              chat.loaded = data;
              follow(chatId, chat);
            }),
          );
          logger.log(`Counting story chat turns in module ${id}`);
        },
        { max: 1 },
      ),
    );

    // Crack's design system, which draws the label so it follows the app's theme. Crack's chat screens
    // draw with it, so it has loaded before a reply renders.
    let designSystem: DesignSystem | undefined;
    onCleanup(
      getModules(
        withProps<DesignSystem>('NavigationHeader', 'Typo', 'Button', 'showDialog'),
        (exports) => {
          designSystem = exports;
        },
        { max: 1 },
      ),
    );

    let useEpisodeChatMessageState: UseMessageState | undefined;
    onCleanup(
      getModules(
        defines<{ useEpisodeChatMessageState: UseMessageState }>({
          useEpisodeChatMessageState: isFunction,
        }),
        (exports) => {
          useEpisodeChatMessageState = exports.useEpisodeChatMessageState;
        },
        { max: 1 },
      ),
    );

    let useEpisodeChatDataState: UseDataState | undefined;
    onCleanup(
      getModules(
        defines<{ useEpisodeChatDataState: UseDataState }>({ useEpisodeChatDataState: isFunction }),
        (exports) => {
          useEpisodeChatDataState = exports.useEpisodeChatDataState;
        },
        { max: 1 },
      ),
    );

    // Inside the footer's 16-point side padding, lines up with the story text's 20. The text is styled
    // like the reroll counter in the footer (RerollStatus), one size smaller.
    function ReplyLabel({ text }: { text: string }) {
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
    // (module 7170), the default export there, carry a Footer slot that draws outside any message.
    const definesFooter = defines<{ Footer: (...args: Array<unknown>) => Node }>({
      Footer: isFunction,
    });
    onCleanup(
      getModules(
        (exports, id): exports is { Footer: (...args: Array<unknown>) => Node } =>
          palace.metro.modules.get(id) === exports && definesFooter(exports),
        (exports, id) => {
          onCleanup(
            instead(exports, 'Footer', (args, original) => {
              const state = useEpisodeChatMessageState?.();
              const message = state?.message;
              const apart =
                !!state?.isMostRecentMessage &&
                !state.isFooterDeferred &&
                (!!state.isFollowedByDirection || !!state.hostsEntryChoice);
              const reply = isReply(message) && !apart ? message : undefined;
              const chatId = useEpisodeChatDataState?.().chatId;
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
