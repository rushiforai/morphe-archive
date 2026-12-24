// Blanks adult story chats in Android's Recents list while screenshots keep working, the way
// https://stackoverflow.com/a/49442984 does it: FLAG_SECURE is set when the app pauses and cleared
// when it resumes. The bridge method `hideRecents` does that in Java; this plugin turns it on
// while an adult story chat is open and the user has switched it on.
//
// The switch is a toggle row "성인 스토리 최근 앱 화면 가리기" at the end of 전체 설정, the section of
// the app's 채팅방 설정 that applies to every chat. It is off until the user turns it on.
//
// In Crack:
//   - ChatDefaultSettingScreen (module 7851) is 채팅방 설정, a plain function. 전체 설정 is its last
//     group of ChatRoomSettingItemMenu rows (module 7849); a row with type "toggle" shows a switch
//     for `value` and calls `onPress` when it is flipped. The group's last child is a row or
//     `false`, and a row's `rightElement` is a prop, not a child.
//   - EpisodeChat (module 8092) is a story chat's screen, rendered once per chat screen inside
//     EpisodeChatDataProvider (module 7101), which has already loaded useRootRoute (module 3596)
//     and useGetEpisodeChat (module 7103).
//   - useRootRoute().params.chatId is the open chat, and useGetEpisodeChat(chatId).chat.story.isAdult
//     says whether its story is for adults.
//   - A chat's screen stays mounted while other screens cover it; React Navigation's useIsFocused
//     (module 906) says whether it is on top.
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
import type { HideAdultRecents } from './api.ts';
import { migrations } from './migrations.ts';
import { errorMessage, isRecord } from '../../lib/util.ts';

const TITLE = '성인 스토리 최근 앱 화면 가리기';

type Row = Component<{ title: string; type: 'toggle'; value: boolean; onPress(): void }>;

interface ChatHooks {
  useRootRoute: () => { params?: { chatId?: string } } | undefined;
  useGetEpisodeChat: (
    chatId: string | undefined,
  ) => { chat?: { story?: { isAdult?: boolean } } | null } | undefined;
  useIsFocused: () => boolean;
}

/** The export `name` of a module Crack has loaded, or undefined. Never loads a module. */
function loaded<Export>(name: string): Export | undefined {
  const [exports] = palace.modules.lookupModule(
    palace.modules.withProps<Record<string, Export>>(name),
  );
  return exports?.[name];
}

function chatHooks(): ChatHooks | undefined {
  const useRootRoute = loaded<ChatHooks['useRootRoute']>('useRootRoute');
  const useGetEpisodeChat = loaded<ChatHooks['useGetEpisodeChat']>('useGetEpisodeChat');
  const useIsFocused = loaded<ChatHooks['useIsFocused']>('useIsFocused');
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
    const documents = pluginDocuments(db, migrations);
    let enabled = false;
    let adultChats = 0;
    let hidden = false;
    let writing: Promise<unknown> = Promise.resolve();
    const listeners = new Set<() => void>();

    /** Tells Java whether to blank the app in Recents, when that changed. */
    function apply() {
      const hide = enabled && adultChats > 0;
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

    function setEnabled(next: boolean) {
      enabled = next;
      listeners.forEach((listener) => listener());
      apply();
    }

    function subscribe(listener: () => void) {
      listeners.add(listener);
      return () => void listeners.delete(listener);
    }

    void documents
      .read('settings')
      .then((text) => {
        if (text == null) {
          return;
        }
        const settings: unknown = JSON.parse(text);
        setEnabled(isRecord(settings) && settings.enabled === true);
      })
      .catch((error: unknown) => logger.error(`Cannot read the settings: ${errorMessage(error)}`));

    function toggle() {
      setEnabled(!enabled);
      const text = JSON.stringify({ enabled });
      writing = writing
        .then(() => documents.write('settings', text))
        .catch((error: unknown) =>
          logger.error(`Cannot save the settings: ${errorMessage(error)}`),
        );
    }

    function ToggleRow(props: { Row: Row }) {
      const value = useSyncExternalStore(subscribe, () => enabled);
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

    expose({
      AdultChatWatch(props: { chatId: string }) {
        const hooks = chatHooks();
        return hooks ? <AdultChatWatch hooks={hooks} chatId={props.chatId} /> : null;
      },
      AdultStoryWatch(props: { isAdult: boolean }) {
        const useIsFocused = loaded<ChatHooks['useIsFocused']>('useIsFocused');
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
          const Row = loaded<Row>('ChatRoomSettingItemMenu');
          if (!Row) {
            return screen;
          }
          return withRowAtEnd(screen, Row, <ToggleRow Row={Row} />) ?? screen;
        };
      }),
    );
    onCleanup(
      palace.react.wrapComponent<Component<object>>('EpisodeChat', (Chat) => {
        return function HideAdultRecentsChat(props: object) {
          const hooks = chatHooks();
          return (
            <Fragment>
              {h(Chat, props)}
              {hooks ? <AdultChatWatch hooks={hooks} /> : null}
            </Fragment>
          );
        };
      }),
    );
  },
});
