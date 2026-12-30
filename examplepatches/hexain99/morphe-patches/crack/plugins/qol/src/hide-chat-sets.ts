// Hides chat sets (대화 세트), which Crack shows to one group of an experiment.
//
// In Crack, useChatModeUiFlags (module 7826) turns the group of the experiment 26-11-story-chat-mode-ui
// into what the chat mode picker and the chat settings under MY show: 'A' gets the older picker, 'B' the
// newer one with pinned modes, and 'C' chat sets as well. The feature takes only the sets away, so
// group C sees what group B does, and the other groups see no change.
import { hookFunction } from '../../lib/modules.ts';
import { isOn } from './settings.ts';

interface ChatModeUi {
  useChatModeUiFlags(): { hasChatModelSets: boolean; hasPinnedSections: boolean };
}

export function installHideChatSets(api: PalacePluginApi) {
  hookFunction<ChatModeUi>(api, 'useChatModeUiFlags', (exports, id) => {
    api.logger.log(`Hooked the chat sets through module ${id}`);
    return palace.patcher.after(exports, 'useChatModeUiFlags', (flags) =>
      flags.hasChatModelSets && isOn('hideChatSets')
        ? { ...flags, hasChatModelSets: false }
        : undefined,
    );
  });
}
