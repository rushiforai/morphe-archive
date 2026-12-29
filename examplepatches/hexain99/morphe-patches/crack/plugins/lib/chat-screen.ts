// What a plugin needs to add to a chat's own screens: the chat whose screen is showing, and Crack's
// components for a chat's settings screen, which load with that screen, and adding a row to that
// screen.
import { findDesignSystem } from './crack.ts';
import type { IconProps } from './crack.ts';
import { crackExport } from './modules.ts';
import {
  childrenOf,
  createContext,
  Fragment,
  h,
  isElement,
  replaceElement,
  useContext,
  useEffect,
  useState,
  withChildren,
} from './react.ts';
import type { Context } from 'react';
import type { LayoutChangeEvent } from 'react-native';
import type { EdgeInsets } from 'react-native-safe-area-context';
import type { Component, Node } from './react.ts';
import type { StoryMessage } from './crack-chat.ts';

/** Which of Crack's two chat products a chat belongs to. They have separate message APIs. */
export type ChatKind = 'episode' | 'character';

export interface ScreenChat {
  chatId: string;
  kind: ChatKind;
  /** The story of an episode chat, when its screen's route names it. */
  storyId?: string;
}

/**
 * The title of the first section in a story chat's and a character chat's settings screen.
 * Plugins put their rows above it. A party chat's screen has it second, after 참여자.
 */
export const CHAT_SETTINGS_FIRST_TITLE = '채팅방 설정';

/** The title of the section of a story chat's settings screen that holds "유저 사칭 방지" (module 7798). */
export const STORY_ADVANCED_SETTINGS_TITLE = '스토리 고급 설정';

/** The props of a section title of a chat's settings screen (ChatRoomSettingTitle). */
export interface ChatSettingTitleProps {
  title: string;
}

/**
 * The props of a row of a chat's settings screen (ChatRoomSettingItemMenu). An "arrow" row leads
 * somewhere; a "toggle" row shows a switch for `value` and calls `onPress` when it is flipped.
 */
export type ChatSettingItemProps = { title: string; Icon?: Component<IconProps> } & (
  | { type: 'arrow'; onPress(): void }
  | { type: 'toggle'; value: boolean; onPress(): void }
);

const noHook = () => undefined;

/**
 * The hook Crack exports under `name`, or one that returns undefined when Crack exports none, so a
 * component calls a hook on every render either way. `Result` is what Crack's hook returns.
 */
export function crackHook<Result>(name: string): () => Result | undefined {
  return crackExport<() => Result>(name) ?? noHook;
}

/**
 * A hook: the component Crack exports under `name`, or undefined until its module has loaded.
 * Crack loads a module when a component that uses it first renders, which for the component being
 * wrapped is after the wrapper's first render. So this looks again once that render is done.
 */
function useCrackComponent<Props>(name: string): Component<Props> | undefined {
  const [, setChecked] = useState(false);
  const component = crackExport<Component<Props>>(name);
  useEffect(() => {
    if (!component && crackExport(name)) {
      setChecked(true);
    }
  }, []);
  return component;
}

/** A route of Crack's navigator, with the params of the screens of chats. */
export interface ScreenRoute {
  name: string;
  params?: {
    /** Absent on a chat's screen until the chat is made. */
    chatId?: string;
    baseSetId?: string;
    characterInfo?: { characterId: string; characterName: string };
  };
}

/** Crack's hook for the current screen's route, found when a chat's screen first renders. */
let useRootRoute: (() => ScreenRoute | undefined) | undefined;

/** A hook: the route of the screen that is showing, or undefined when Crack's hook for it cannot be found. */
export function useScreenRoute(): ScreenRoute | undefined {
  if (!useRootRoute) {
    useRootRoute = crackHook<ScreenRoute>('useRootRoute');
  }
  return useRootRoute();
}

/** A hook: the ID of the chat whose screen is showing, or null on a screen that is not a chat's. */
export function useChatIdOfScreen(): string | null {
  return useScreenRoute()?.params?.chatId ?? null;
}

/** A hook: the chat whose settings screen, or own screen, is showing, with its kind, or null on any other screen. */
export function useChatOfSettingsScreen(): ScreenChat | null {
  const route = useScreenRoute();
  const { chatId, baseSetId, characterInfo } = route?.params ?? {};
  if (!route || !chatId) {
    return null;
  }
  // Crack opens an episode chat's own screen with its base set or without, as from its recent chats
  // and from links, so that screen's name tells its kind. The chat's settings screen gets the
  // story's character with the chat; a character chat's only an ID.
  // The character's ID is the story's: Crack's settings screen asks for the story with it.
  return {
    chatId,
    kind:
      route.name === 'EpisodeChatScreen' || characterInfo || baseSetId ? 'episode' : 'character',
    ...(characterInfo ? { storyId: characterInfo.characterId } : null),
  };
}

/**
 * A hook: the stored message the player is editing in a story chat's input, their own or a reply
 * (modules 7092 and 8275), or null.
 * Crack's hook throws outside a story chat, so call it only there, under an ErrorBoundary.
 */
export function useEditedMessage(): StoryMessage | null {
  const useDataState = crackHook<{ editingMessage?: StoryMessage | null }>(
    'useEpisodeChatDataState',
  );
  return useDataState()?.editingMessage ?? null;
}

/**
 * Crack's ChatInput, given as the child, with a bar above it. Crack lets a dragged-up input grow to
 * 20 dp under the safe area's top (module 7186), so the input gets a top that is
 * larger by the bar's height, which keeps the bar on screen above it.
 */
export function AboveChatInput(props: { bar: Node; children?: Node }): Node {
  const [[insetsContext, readInsets]] = useState(() => {
    const crackContext = crackExport<Context<EdgeInsets | null>>('SafeAreaInsetsContext');
    return [crackContext, crackContext ?? createContext<EdgeInsets | null>(null)] as const;
  });
  const insets = useContext(readInsets);
  const [height, setHeight] = useState(0);
  const ds = findDesignSystem();
  if (!ds) {
    return h(Fragment, null, props.children);
  }
  return h(
    Fragment,
    null,
    h(
      ds.View,
      {
        onLayout: (event: LayoutChangeEvent) => setHeight(event.nativeEvent.layout.height),
      },
      props.bar,
    ),
    insetsContext && insets
      ? h(
          insetsContext.Provider,
          { value: { ...insets, top: insets.top + height } },
          props.children,
        )
      : props.children,
  );
}

/** Crack's buttons under a story chat's input that a plugin's button can follow. */
type InputAnchor = 'ShortcutPanelTriggerActionButton' | 'EditCancelActionButton';

/**
 * The row of buttons under a story chat's input (ChatInput's `ExpandedArea`, module 8275) with
 * `button` after `anchor`: Crack's shortcuts button, or its cancel button while the player edits.
 * A row without the anchor comes back as it is. `resetTrigger` is ChatInput's own ResetTrigger,
 * which Crack wraps the anchor in.
 */
export function withInputButton(
  expandedArea: Node,
  button: Node,
  resetTrigger: unknown,
  anchor: InputAnchor,
): Node {
  const anchorButton = crackExport(anchor);
  if (anchorButton === undefined) {
    return expandedArea;
  }
  const tooltip = crackExport('ShortcutTooltip');
  const isSlot = (node: Node): boolean => {
    if (!isElement(node)) {
      return false;
    }
    if (node.type === anchorButton) {
      return true;
    }
    if (node.type !== resetTrigger && (tooltip === undefined || node.type !== tooltip)) {
      return false;
    }
    const children = childrenOf(node);
    return children.length === 1 && isSlot(children[0]);
  };
  return (
    replaceElement(
      expandedArea,
      (element) => childrenOf(element).some(isSlot),
      (element) => {
        const children = childrenOf(element);
        const after = children.findIndex(isSlot) + 1;
        return withChildren(element, ...children.slice(0, after), button, ...children.slice(after));
      },
    ) ?? expandedArea
  );
}

/** The section of a chat's settings screen that the plugins that keep a chat's long-term memory share. */
export const MEMORY_SECTION_TITLE = '장기 기억';

/** A row a plugin adds to the settings screens of chats. */
export interface ChatSettingRow {
  /** The title of the section the row goes in. Rows that name the same section share it, whichever plugins add them. */
  section: string;
  /**
   * The title of one of Crack's own sections on the chat's screen that the row goes in instead,
   * after that section's title. A chat without one gets the row in `section`.
   */
  crackSection?(chat: ScreenChat): string | undefined;
  title: string;
  /**
   * The icon in front of the title, which Crack draws 24 high in lineGray1. Crack's rows have one
   * except a few that show a value, and a row with one is 40 high, one without it 32.
   */
  icon?: Component<IconProps>;
  /** Whether a chat's screen gets the row. Without it every chat's does. */
  shows?(chat: ScreenChat): boolean;
  /**
   * What a "toggle" row's switch shows for the chat, read again after each press. A row without it
   * is an "arrow" row, which leads somewhere.
   */
  value?(chat: ScreenChat): boolean;
  onPress(chat: ScreenChat): void;
}

/** A section title's props as the wrappers pass them on. */
interface PassedTitleProps extends ChatSettingTitleProps {
  /** The sections that the wrappers around this one added above Crack's first. */
  pluginSections?: ReadonlyArray<string>;
}

/**
 * Adds a row to the settings screens of chats: in its section above Crack's first one, or in one of
 * Crack's own. Each registration wraps ChatRoomSettingTitle, so each wrapper renders the next: the
 * outermost one with a row for a section adds the section's title, names the section in the props
 * of Crack's first title, and the wrappers inside add their rows under the title it added instead
 * of another. The rows of a section are in the order they were registered. A section shows only
 * while one of its rows does. A screen that names no chat, such as a party chat's, and a Crack
 * whose row component or design system cannot be found get no row. Returns the undo, which takes
 * only this row away, in whatever order the plugins stop.
 */
export function registerChatSettingRow(row: ChatSettingRow): PalaceUndo {
  let registered = true;
  const unwrap = palace.react.wrapComponent<Component<PassedTitleProps>>(
    'ChatRoomSettingTitle',
    (Title) => {
      return function PluginChatSettingTitle(props) {
        const chat = useChatOfSettingsScreen();
        const Row = useCrackComponent<ChatSettingItemProps>('ChatRoomSettingItemMenu');
        const [, setTick] = useState(0);
        if (!registered || !chat || !Row || !findDesignSystem() || row.shows?.(chat) === false) {
          return h(Title, props);
        }
        const item = row.value
          ? h(Row, {
              title: row.title,
              Icon: row.icon,
              type: 'toggle',
              value: row.value(chat),
              onPress: () => {
                row.onPress(chat);
                setTick((tick) => tick + 1);
              },
            })
          : h(Row, {
              title: row.title,
              Icon: row.icon,
              type: 'arrow',
              onPress: () => row.onPress(chat),
            });
        const section = row.crackSection?.(chat) ?? row.section;
        if (props.title === section) {
          return h(Fragment, null, h(Title, props), item);
        }
        const added = props.pluginSections ?? [];
        if (
          section !== row.section ||
          props.title !== CHAT_SETTINGS_FIRST_TITLE ||
          added.includes(section)
        ) {
          return h(Title, props);
        }
        return h(
          Fragment,
          null,
          h(Title, { title: section }),
          item,
          h(Title, { ...props, pluginSections: [...added, section] }),
        );
      };
    },
  );
  return () => {
    registered = false;
    unwrap();
  };
}
