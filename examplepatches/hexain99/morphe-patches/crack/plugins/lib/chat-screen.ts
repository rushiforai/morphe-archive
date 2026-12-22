// What a plugin needs to add to a chat's own screens: the chat whose screen is showing, and Crack's
// components for a chat's settings screen, which load with that screen, and adding a row to that
// screen.
import { findDesignSystem, type IconProps } from './crack.ts';
import { type Component, Fragment, h, useEffect, useState } from './react.ts';
import { isRecord } from './util.ts';

/** Which of Crack's two chat products a chat belongs to. They have separate message APIs. */
export type ChatKind = 'episode' | 'character';

export interface ScreenChat {
  chatId: string;
  kind: ChatKind;
  /** The story of an episode chat, when its screen's route names it. */
  storyId?: string;
}

/** The title of the first section in every chat settings screen (Crack 2.2.12). Plugins put their rows above it. */
export const CHAT_SETTINGS_FIRST_TITLE = '채팅방 설정';

/** The title of the section of a story chat's settings screen that holds "유저 사칭 방지" (Crack 2.2.12, module 7758). */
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

function hasExport<Name extends string, Value>(
  exports: unknown,
  name: Name,
): exports is Record<Name, Value> {
  return isRecord(exports) && exports[name] != null;
}

/** What Crack exports under `name` from a module that has loaded, or undefined. `Value` is what Crack 2.2.12 exports there. */
export function crackExport<Value>(name: string): Value | undefined {
  const [exports] = palace.modules.lookupModule(palace.modules.withProps(name));
  return hasExport<string, Value>(exports, name) ? exports[name] : undefined;
}

/**
 * A hook: the component Crack exports under `name`, or undefined until its module has loaded.
 * Crack loads a module when a component that uses it first renders, which for the component being
 * wrapped is after the wrapper's first render. So this looks again once that render is done.
 */
export function useCrackComponent<Props>(name: string): Component<Props> | undefined {
  const [, setChecked] = useState(false);
  const component = crackExport<Component<Props>>(name);
  useEffect(() => {
    if (!component && crackExport(name)) setChecked(true);
  }, []);
  return component;
}

/** Crack's hook for the current screen's route, found when a chat's screen first renders. */
let useRootRoute: (() => unknown) | null | undefined;

/** A hook: the route of the screen that is showing, or null when Crack's hook for it cannot be found. */
export function useScreenRoute(): unknown {
  if (useRootRoute === undefined) useRootRoute = crackExport<() => unknown>('useRootRoute') || null;
  return useRootRoute ? useRootRoute() : null;
}

/** A hook: the ID of the chat whose screen is showing, or null on a screen that is not a chat's. */
export function useChatIdOfScreen(): string | null {
  const route = useScreenRoute();
  const params = isRecord(route) ? route.params : null;
  return isRecord(params) && typeof params.chatId === 'string' && params.chatId
    ? params.chatId
    : null;
}

/** A hook: the chat whose settings screen, or own screen, is showing, with its kind, or null on any other screen. */
export function useChatOfSettingsScreen(): ScreenChat | null {
  const route = useScreenRoute();
  const params = isRecord(route) ? route.params : null;
  if (!isRecord(params) || typeof params.chatId !== 'string' || !params.chatId) return null;
  // An episode chat's screen gets the story's character with the chat; a character chat's only an ID.
  // The character's ID is the story's: Crack's settings screen asks for the story with it.
  const { characterInfo } = params;
  const storyId = isRecord(characterInfo) ? characterInfo.characterId : undefined;
  return {
    chatId: params.chatId,
    kind: characterInfo || params.baseSetId ? 'episode' : 'character',
    ...(typeof storyId === 'string' && storyId ? { storyId } : {}),
  };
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
  pluginSections?: readonly string[];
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
        if (!registered || !chat || !Row || !findDesignSystem() || row.shows?.(chat) === false)
          return h(Title, props);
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
        if (props.title === section) return h(Fragment, null, h(Title, props), item);
        const added = props.pluginSections ?? [];
        if (
          section !== row.section ||
          props.title !== CHAT_SETTINGS_FIRST_TITLE ||
          added.includes(section)
        )
          return h(Title, props);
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
