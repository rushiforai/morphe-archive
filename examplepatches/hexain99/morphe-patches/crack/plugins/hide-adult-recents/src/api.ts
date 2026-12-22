// What this plugin offers the plugins whose own screens show a story chat's content, such as
// external-images' gallery: a watch that blanks the app in Recents while their screen is on top,
// as a story chat's own screen does.
import type { Component } from '../../lib/react.ts';

export const HIDE_ADULT_RECENTS_PLUGIN = 'hide-adult-recents';

export interface HideAdultRecents {
  /**
   * Renders nothing. While the screen it is in is on top and the story chat `chatId` belongs to a
   * story for adults, it blanks the app in Recents, when the user has switched that on. Render it
   * only for story chats.
   */
  AdultChatWatch: Component<{ chatId: string }>;
}

/**
 * The plugin's API, or undefined in an app without it. Runs this plugin's init first when its turn
 * has not come, so call it in or after init.
 */
export function useHideAdultRecents(): HideAdultRecents | undefined {
  const api = palace.plugins.use(HIDE_ADULT_RECENTS_PLUGIN);
  return api != null &&
    typeof api === 'object' &&
    typeof Reflect.get(api, 'AdultChatWatch') === 'function'
    ? (api as HideAdultRecents)
    : undefined;
}
