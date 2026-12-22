// Numbers the turns of a story chat: a small "N턴" label at the bottom of each of the story's replies.
//
// Turn N is the story's Nth reply since the chat started. A reply answers the turn named by its
// parentTurnId: regenerated replies share it, so they keep the number of the reply they replace, and a
// pull-to-continue reply has a new one, so it is a new turn. The opening message has no parentTurnId
// and is not a turn. Character chats are left alone.
//
// In Crack 2.2.12:
//   - useGetEpisodeChatMessageList(chatId, sortOrder) (module 8044) is the react-query hook behind a
//     story chat's message list. Its data is the loaded messages, flattened from pages of 10.
//   - getChatMessageList (module 4653) fetches one page of /v3/chats/<chatId>/messages:
//     { chatId, cursor, limit, sortOrder }, answering { messages, nextCursor }, newest first for "desc".
//   - Footer (module 8076) is the bottom row of every message, in both the novel and bubble layouts.
//     It holds the latest reply's action buttons and draws nothing for older replies. Module 7168's
//     default export, KeyboardAvoidingView, also has a Footer: a layout slot, not a message's.
//   - useEpisodeChatMessageState (module 8055) gives the message being drawn, as `message`.
//
// A chat opens on its newest messages, and the API gives no turn count, so the plugin reads the whole
// chat once with Crack's own API. Afterwards it fetches only the newest pages, up to a message it has
// already seen, when a reply with a new turn appears, and again every few seconds until the server
// lists that reply, which can lag behind the socket that delivered it. Until it has counted, replies
// show no number rather than a wrong one.
import { ownFunction } from '../../lib/modules.ts';
import { type Component, Fragment, h, type Node, useSyncExternalStore } from '../../lib/react.ts';
import { cursorTrail } from '../../lib/util.ts';

/** A message of a chat, as far as numbering reads it. */
interface Message {
  _id: string;
  role: string;
  parentTurnId?: string;
}

/** A story reply: the story's message that answers a turn. */
interface Reply extends Message {
  parentTurnId: string;
}

interface MessagePage {
  messages?: (Message | null)[];
  nextCursor?: string | null;
}

type GetChatMessageList = (params: {
  chatId: string;
  cursor: string | undefined;
  limit: number;
  sortOrder: 'desc';
}) => Promise<MessagePage | null | undefined>;

interface ChatState {
  /** Newest first. */
  messages: Message[];
  ids: Set<string>;
  synced: boolean;
  syncing: boolean;
  failedAt: number;
  /** The parentTurnIds of replies that have been fetched for. */
  requested: Set<string>;
  /** Fetches since a requested reply was last missing from the server's newest page. */
  refetches: number;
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
  return !!message && message.role === 'assistant' && !!message.parentTurnId;
}

function errorText(error: unknown): string {
  const stack: unknown =
    typeof error === 'object' && error !== null ? (error as { stack?: unknown }).stack : undefined;
  return String(stack || error);
}

palace.plugin({
  id: 'chat-turn-numbers',
  name: 'Number chat turns',

  init({ onCleanup, logger }) {
    const { getModules, withProps } = palace.modules;
    const { after, instead } = palace.patcher;

    const PAGE_SIZE = 20;
    const MAX_PAGES = 1000;
    const RETRY_AFTER_MS = 60 * 1000;
    // The chat shows a reply as soon as the socket delivers it, and the server can list it a few
    // seconds later; Crack itself polls every 3 seconds for it.
    const REFETCH_AFTER_MS = 3 * 1000;
    const MAX_REFETCHES = 5;

    // parentTurnId -> turn number, for every chat seen.
    const turnNumbers = new Map<string, number>();
    const listeners = new Set<() => void>();
    let notifyScheduled = false;

    // Called while Crack renders, so listeners hear of it after the render.
    function notify() {
      if (notifyScheduled) return;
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
        if (!isReply(message) || seen.has(message.parentTurnId)) continue;
        seen.add(message.parentTurnId);
        turn++;
        if (turnNumbers.get(message.parentTurnId) !== turn) {
          turnNumbers.set(message.parentTurnId, turn);
          changed = true;
        }
      }
      logger.log(`Chat ${chatId}: ${chat.messages.length} messages, ${turn} turns`);
      if (changed) notify();
    }

    /** Fetches the chat's messages newer than those already seen, all of them the first time. */
    function sync(chatId: string, chat: ChatState): boolean {
      const fetchPage = getChatMessageList;
      if (chat.syncing || !fetchPage || Date.now() - chat.failedAt < RETRY_AFTER_MS) return false;
      chat.syncing = true;
      const fresh: Message[] = [];
      const follow = cursorTrail();
      let pages = 0;
      let counted = false;

      const next = (cursor: string | undefined): Promise<void> =>
        Promise.resolve(fetchPage({ chatId, cursor, limit: PAGE_SIZE, sortOrder: 'desc' })).then(
          (response) => {
            let reachedSeen = false;
            for (const message of (response && response.messages) || []) {
              if (!message) continue;
              if (chat.ids.has(message._id)) reachedSeen = true;
              else fresh.push(message);
            }
            const nextCursor = response && response.nextCursor;
            if (reachedSeen || !nextCursor) return;
            follow(nextCursor);
            if (++pages >= MAX_PAGES) throw new Error(`more than ${MAX_PAGES} pages`);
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
          if (counted) refetchLater(chatId, chat);
        });
      return true;
    }

    const timers = new Set<ReturnType<typeof setTimeout>>();
    onCleanup(() => timers.forEach((timer) => clearTimeout(timer)));

    /** Fetches again, a few times, while a requested reply is not on the server's newest page yet. */
    function refetchLater(chatId: string, chat: ChatState) {
      const missing = [...chat.requested].some((key) => !turnNumbers.has(key));
      if (!missing) chat.refetches = 0;
      if (!missing || chat.refetches >= MAX_REFETCHES) return;
      chat.refetches++;
      const timer = setTimeout(() => {
        timers.delete(timer);
        sync(chatId, chat);
      }, REFETCH_AFTER_MS);
      timers.add(timer);
    }

    onCleanup(
      getModules(
        (exports) => !!ownFunction(exports, 'getChatMessageList'),
        (exports) => {
          const api = exports as { getChatMessageList: GetChatMessageList };
          getChatMessageList = (params) => api.getChatMessageList(params);
        },
        { max: 1 },
      ),
    );

    onCleanup(
      getModules(
        (exports) => !!ownFunction(exports, 'useGetEpisodeChatMessageList'),
        (exports, id) => {
          onCleanup(
            after(exports as object, 'useGetEpisodeChatMessageList', (result, args) => {
              const chatId = args[0];
              const data = (result as { data?: unknown } | null | undefined)?.data;
              if (typeof chatId !== 'string' || !chatId || !Array.isArray(data)) return;
              const chat = chatState(chatId);
              // Replies of turns not counted yet, such as one just sent. Each starts one fetch, which
              // refetchLater repeats while the server does not list the reply.
              const unknown = (data as (Message | null)[])
                .filter(
                  (message): message is Reply =>
                    isReply(message) &&
                    !turnNumbers.has(message.parentTurnId) &&
                    !chat.requested.has(message.parentTurnId),
                )
                .map((message) => message.parentTurnId);
              if ((!chat.synced || unknown.length) && sync(chatId, chat)) {
                unknown.forEach((key) => chat.requested.add(key));
                if (unknown.length) chat.refetches = 0;
              }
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
        withProps('NavigationHeader', 'Typo', 'Button', 'showDialog'),
        (exports) => {
          designSystem = exports as DesignSystem;
        },
        { max: 1 },
      ),
    );

    let useEpisodeChatMessageState: (() => { message?: Message | null }) | undefined;
    onCleanup(
      getModules(
        (exports) => !!ownFunction(exports, 'useEpisodeChatMessageState'),
        (exports) => {
          useEpisodeChatMessageState = (
            exports as { useEpisodeChatMessageState: typeof useEpisodeChatMessageState }
          ).useEpisodeChatMessageState;
        },
        { max: 1 },
      ),
    );

    // Inside the footer's 16-point side padding, lines up with the story text's 20. The text is styled
    // like the reroll counter in the footer (RerollStatus), one size smaller.
    function TurnLabel({ turn }: { turn: number }) {
      const { View, Typo } = designSystem!;
      return (
        <View ph={4} pt={8}>
          <Typo size="xs" weight="medium" leading="none" fontColor="lineGray2">{`${turn}턴`}</Typo>
        </View>
      );
    }

    // Draws the label under the footer, so it sits right below every reply's content, below the latest
    // reply's buttons too, and above the extra space Crack leaves under the latest reply. Wraps the
    // footer component itself, so its hooks and these run as one component. Only a module's own export
    // matches: finders also try default exports, and compound components such as KeyboardAvoidingView
    // (module 7168), the default export there, carry a Footer slot that draws outside any message.
    onCleanup(
      getModules(
        (exports, id) =>
          palace.metro.modules.get(id) === exports && !!ownFunction(exports, 'Footer'),
        (exports, id) => {
          onCleanup(
            instead(exports as object, 'Footer', (args, original) => {
              const message = useEpisodeChatMessageState
                ? useEpisodeChatMessageState().message
                : undefined;
              const key = isReply(message) ? message.parentTurnId : undefined;
              const turn = useSyncExternalStore(subscribe, () =>
                key ? turnNumbers.get(key) : undefined,
              );
              const footer = original(...args) as Node;
              if (!turn) return footer;
              return (
                <Fragment>
                  {footer}
                  <TurnLabel turn={turn} />
                </Fragment>
              );
            }),
          );
          logger.log(`Numbering story chat turns in module ${id}`);
        },
        { max: 1 },
      ),
    );
  },
});
