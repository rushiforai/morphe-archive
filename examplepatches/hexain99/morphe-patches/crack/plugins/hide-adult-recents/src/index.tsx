// Blanks adult story chats in Android's Recents list while screenshots keep working, the way
// https://stackoverflow.com/a/49442984 does it: FLAG_SECURE is set when the app pauses and cleared
// when it resumes. The bridge method `hideRecents` does that in Java; this plugin turns it on
// while an adult story chat is open and the user has switched it on.
//
// The switch is a toggle row "성인 스토리 최근 앱 화면 가리기" at the end of 전체 설정, the section of
// the app's 채팅방 설정 that applies to every chat. It is off until the user turns it on.
//
// In Crack:
//   - ChatDefaultSettingScreen (module 7847) is 채팅방 설정, a plain function. 전체 설정 is its last
//     group of ChatRoomSettingItemMenu rows (module 7845); a row with type "toggle" shows a switch
//     for `value` and calls `onPress` when it is flipped. The group's last child is a row or
//     `false`, and a row's `rightElement` is a prop, not a child.
//   - EpisodeChat (module 8088) is a story chat's screen, rendered once per chat screen inside
//     EpisodeChatDataProvider (module 7092), which has already loaded useRootRoute (module 3634)
//     and useGetEpisodeChat (module 7094).
//   - useRootRoute().params.chatId is the open chat, and useGetEpisodeChat(chatId).chat.story.isAdult
//     says whether its story is for adults.
//   - A chat's screen stays mounted while other screens cover it; React Navigation's useIsFocused
//     (module 906) says whether it is on top.
//   - ImageViewerScreen (module 11194) shows an image of a chat full-screen, as a screen of its own
//     on the root stack. A story's page, its wiki, and other chats open it too, and its route holds
//     only the image's URL, so the screens below it in the stack say where it was opened. A story
//     chat's is named EpisodeChatScreen (module 5520).
//   - EpisodeChatCustomEndingCardScreen (module 10688) makes a new image for an ending. Only the
//     ending window of a story chat opens it.
//   - ChatCollectedEndingsScreen (module 10478) is 엔딩 컬렉션, the endings a chat has collected. Only
//     the settings of a story chat, EpisodeChatSettingScreen, open it, and only it opens
//     ChatCollectedEpiloguesScreen (module 10491), the cards of one ending. A card's text can hold
//     images, which open in the viewer.
//   - ChatImageLibraryScreen (module 10447) is 이미지 보관함, the images a chat has collected, which it
//     also enlarges. It opens from the settings of story and character chats, and its route's
//     `isAdult` says whether the story is for adults, false for a character chat.
//
// Plugins whose own screens show a story chat's content, such as external-images' gallery, render
// the watch this plugin exposes (api.ts) in those screens, so they are blanked as the chat is.
import {
  childrenOf,
  Fragment,
  h,
  isElement,
  isFunctionComponent,
  useEffect,
  useSyncExternalStore,
  withChildren,
} from '../../lib/react.ts';
import type { Component, Element, Node } from '../../lib/react.ts';
import { pluginDocuments } from '../../lib/documents.ts';
import { crackExport } from '../../lib/modules.ts';
import type { HideAdultRecents } from './api.ts';
import { migrations } from './migrations.ts';
import { createSettingsStore } from '../../lib/settings.ts';
import { isRecord } from '../../lib/util.ts';

const TITLE = '성인 스토리 최근 앱 화면 가리기';

/** Crack's screens that only a story chat leads to, so the chat they belong to is below them. */
const CHAT_SCREENS = new Set([
  'EpisodeChatSettingScreen',
  'EpisodeChatCustomEndingCardScreen',
  'ChatCollectedEndingsScreen',
  'ChatCollectedEpiloguesScreen',
]);

type Row = Component<{ title: string; type: 'toggle'; value: boolean; onPress(): void }>;

interface ChatHooks {
  useRootRoute: () => { params?: { chatId?: string; isAdult?: boolean } } | undefined;
  useGetEpisodeChat: (
    chatId: string | undefined,
  ) => { chat?: { story?: { isAdult?: boolean } } | null } | undefined;
  useIsFocused: () => boolean;
}

interface StackRoute {
  key: string;
  name: string;
  params?: { chatId?: string };
}

interface StackHooks {
  useRootRoute: () => StackRoute;
  useRootNavigation: () => { getState(): { routes: Array<StackRoute> } };
}

function chatHooks(): ChatHooks | undefined {
  const useRootRoute = crackExport<ChatHooks['useRootRoute']>('useRootRoute');
  const useGetEpisodeChat = crackExport<ChatHooks['useGetEpisodeChat']>('useGetEpisodeChat');
  const useIsFocused = crackExport<ChatHooks['useIsFocused']>('useIsFocused');
  if (
    typeof useRootRoute !== 'function' ||
    typeof useGetEpisodeChat !== 'function' ||
    typeof useIsFocused !== 'function'
  ) {
    return undefined;
  }
  return { useRootRoute, useGetEpisodeChat, useIsFocused };
}

// The settings screen's rows.

/**
 * What a settings screen rendered, with `added` after the last row of its last group of `Row`s.
 * Undefined for a screen without such a group.
 */
function withRowAtEnd(node: Node, Row: unknown, added: Node): Element | undefined {
  if (!isElement(node)) {
    return undefined;
  }
  const children = childrenOf(node);
  if (children.some((child) => isElement(child) && child.type === Row)) {
    return withChildren(node, ...children, added);
  }
  for (let at = children.length - 1; at >= 0; at--) {
    const changed = withRowAtEnd(children[at], Row, added);
    if (changed) {
      return withChildren(node, ...children.slice(0, at), changed, ...children.slice(at + 1));
    }
  }
  return undefined;
}

palace.plugin({
  id: 'hide-adult-recents',
  name: 'Hide adult story chats in Recents',

  init({ onCleanup, db, logger, expose }) {
    const settings = createSettingsStore({
      documents: pluginDocuments(db, migrations),
      parse: (stored) => ({ enabled: isRecord(stored) && stored.enabled === true }),
      report: (message) => logger.error(message),
    });
    const isEnabled = () => settings.get().enabled;
    let adultChats = 0;
    let hidden = false;

    /** Tells Java whether to blank the app in Recents, when that changed. */
    function apply() {
      const hide = isEnabled() && adultChats > 0;
      if (hide === hidden) {
        return;
      }
      try {
        palace.native.hideRecents(hide);
        hidden = hide;
      } catch (error) {
        logger.error(
          `Cannot ${hide ? 'hide the app in' : 'show the app in'} Recents: ${String(error)}`,
        );
      }
    }

    settings.subscribe(apply);

    function toggle() {
      const enabled = !isEnabled();
      settings.change(() => ({ enabled }));
    }

    function ToggleRow(props: { Row: Row }) {
      const value = useSyncExternalStore(settings.subscribe, isEnabled);
      return h(props.Row, { title: TITLE, type: 'toggle', value, onPress: toggle });
    }

    /** Counts the screen this is in while it is for adults and no other screen covers it. Renders nothing. */
    function AdultWatch(props: { useIsFocused: ChatHooks['useIsFocused']; isAdult: boolean }) {
      const shouldHide = props.useIsFocused() && props.isAdult;
      useEffect(() => {
        if (!shouldHide) {
          return;
        }
        adultChats++;
        apply();
        return () => {
          adultChats--;
          apply();
        };
      }, [shouldHide]);
      return null;
    }

    /** The watch for the chat `chatId` names, or else the one the screen's route names. */
    function AdultChatWatch(props: { hooks: ChatHooks; chatId?: string }) {
      const routeChatId = props.hooks.useRootRoute()?.params?.chatId;
      const chatId = props.chatId ?? routeChatId;
      const isAdult = props.hooks.useGetEpisodeChat(chatId)?.chat?.story?.isAdult === true;
      return <AdultWatch useIsFocused={props.hooks.useIsFocused} isAdult={isAdult} />;
    }

    /** The watch for a screen opened from a story chat or one of its CHAT_SCREENS: that of the chat, if any. */
    function OpenerWatch(props: { hooks: ChatHooks; stack: StackHooks }) {
      const { key } = props.stack.useRootRoute();
      const { routes } = props.stack.useRootNavigation().getState();
      const opener = routes
        .slice(
          0,
          routes.findIndex((route) => route.key === key),
        )
        .reverse()
        .find((route) => !CHAT_SCREENS.has(route.name));
      return opener?.name === 'EpisodeChatScreen' ? (
        <AdultChatWatch hooks={props.hooks} chatId={opener.params?.chatId} />
      ) : null;
    }

    /** The watch for a screen whose route says whether its story is for adults. */
    function RouteWatch(props: { hooks: ChatHooks }) {
      const isAdult = props.hooks.useRootRoute()?.params?.isAdult === true;
      return <AdultWatch useIsFocused={props.hooks.useIsFocused} isAdult={isAdult} />;
    }

    /** Renders the watch that `watch` makes next to Crack's screen `name`. */
    function watchScreen(name: string, watch: (hooks: ChatHooks) => Node) {
      onCleanup(
        palace.react.wrapComponent<Component<object>>(name, (Screen) => {
          return function HideAdultRecentsScreen(props: object) {
            const hooks = chatHooks();
            return (
              <Fragment>
                {h(Screen, props)}
                {hooks ? watch(hooks) : null}
              </Fragment>
            );
          };
        }),
      );
    }

    function watchOpener(hooks: ChatHooks): Node {
      const useRootRoute = crackExport<StackHooks['useRootRoute']>('useRootRoute');
      const useRootNavigation = crackExport<StackHooks['useRootNavigation']>('useRootNavigation');
      return useRootRoute && useRootNavigation ? (
        <OpenerWatch hooks={hooks} stack={{ useRootRoute, useRootNavigation }} />
      ) : null;
    }

    expose({
      AdultChatWatch(props: { chatId: string }) {
        const hooks = chatHooks();
        return hooks ? <AdultChatWatch hooks={hooks} chatId={props.chatId} /> : null;
      },
      AdultStoryWatch(props: { isAdult: boolean }) {
        const useIsFocused = crackExport<ChatHooks['useIsFocused']>('useIsFocused');
        return useIsFocused ? (
          <AdultWatch useIsFocused={useIsFocused} isAdult={props.isAdult} />
        ) : null;
      },
    } satisfies HideAdultRecents);

    onCleanup(() => {
      adultChats = 0;
      apply();
    });
    onCleanup(
      palace.react.wrapComponent<Component<object>>('ChatDefaultSettingScreen', (Screen) => {
        if (!isFunctionComponent(Screen)) {
          return Screen;
        }
        return function HideAdultRecentsSettingScreen(props: object) {
          // Crack's screen renders as part of this component, hooks and all, so the row can go among its rows.
          const screen = Screen(props);
          const Row = crackExport<Row>('ChatRoomSettingItemMenu');
          if (!Row) {
            return screen;
          }
          return withRowAtEnd(screen, Row, <ToggleRow Row={Row} />) ?? screen;
        };
      }),
    );
    watchScreen('EpisodeChat', (hooks) => <AdultChatWatch hooks={hooks} />);
    watchScreen('ImageViewerScreen', watchOpener);
    watchScreen('EpisodeChatCustomEndingCardScreen', watchOpener);
    watchScreen('ChatCollectedEndingsScreen', watchOpener);
    watchScreen('ChatCollectedEpiloguesScreen', watchOpener);
    watchScreen('ChatImageLibraryScreen', (hooks) => <RouteWatch hooks={hooks} />);
  },
});
