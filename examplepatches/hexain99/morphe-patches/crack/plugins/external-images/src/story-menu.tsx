// An item in the menu that "…" opens on a story's page.
//
// In Crack, both layouts of the page get the menu from useStoryUserActions (module 7496),
// whose onPressActions passes the items to ActionSheet.show (module 4607) before it returns. The
// items are ActionSheetItem elements (module 4623), which close the sheet before their onPress.
import { crackExport } from '../../lib/chat-screen.ts';
import type { IconProps } from '../../lib/crack.ts';
import { defines } from '../../lib/modules.ts';
import { h } from '../../lib/react.ts';
import type { Component, Element } from '../../lib/react.ts';
import { isFunction } from '../../lib/util.ts';
import type { StoryRoom } from './store.ts';

interface StoryActions {
  character?: { isAdult?: boolean } | null;
  /** The player's latest chat of the story, if any. */
  recentChat?: { _id: string } | null;
  onPressActions(...args: Array<unknown>): void;
}

interface StoryActionsModule {
  useStoryUserActions(options: { characterId: string }): StoryActions;
}

interface ActionSheet {
  show(options: { actions: Array<Element> }): Promise<unknown>;
}

type ShowArgs = Parameters<ActionSheet['show']>;

interface MenuItem {
  title: string;
  icon: Component<IconProps>;
  onPress(story: StoryRoom): void;
}

/** The key of "싫어요", the last item that every story's menu has. */
const LAST_COMMON_KEY = 'dislike';

/** Adds the item after "싫어요". A Crack whose menu cannot be found keeps its own. Returns the undo. */
export function addStoryMenuItem(item: MenuItem): PalaceUndo {
  let unhook: PalaceUndo | undefined;

  const openMenu = (story: StoryRoom, open: () => void) => {
    const sheet = crackExport<ActionSheet>('ActionSheet');
    if (!sheet) {
      open();
      return;
    }
    const restore = palace.patcher.before(sheet, 'show', ([options]): ShowArgs | undefined => {
      const Item =
        crackExport<Component<{ title: string; Icon: Component<IconProps>; onPress(): void }>>(
          'ActionSheetItem',
        );
      if (!Item) {
        return undefined;
      }
      const { actions } = options;
      const at = actions.findIndex((action) => action.key === LAST_COMMON_KEY) + 1;
      const added = (
        <Item
          key="external-images"
          title={item.title}
          Icon={item.icon}
          onPress={() => item.onPress(story)}
        />
      );
      return [{ ...options, actions: [...actions.slice(0, at), added, ...actions.slice(at)] }];
    });
    try {
      open();
    } finally {
      restore();
    }
  };

  const stopWaiting = palace.modules.getModules(
    defines<StoryActionsModule>({ useStoryUserActions: isFunction }),
    (exports) => {
      unhook = palace.patcher.after(
        exports,
        'useStoryUserActions',
        (actions, [{ characterId: storyId }]) => ({
          ...actions,
          onPressActions: (...args) =>
            openMenu(
              {
                kind: 'episode',
                storyId,
                played: actions.recentChat != null,
                isAdult: actions.character?.isAdult === true,
              },
              () => actions.onPressActions(...args),
            ),
        }),
      );
    },
    { max: 1 },
  );
  return () => {
    stopWaiting();
    unhook?.();
  };
}
