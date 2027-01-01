// Hides chat sets (대화 세트), which Crack shows to one group of an experiment: all of them, or only the
// ones Crack made, which it marks 기본.
//
// In Crack, useChatModeUiFlags (module 7855) turns the group of the experiment 26-11-story-chat-mode-ui
// into what the chat mode picker and the chat settings under MY show: 'A' gets the older picker, 'B' the
// newer one with pinned modes, and 'C' chat sets as well. Hiding all takes only the sets away, so
// group C sees what group B does, and the other groups see no change.
//
// A set of Crack's has the type 'operator', and one of the user's 'user'. The picker (StoryChatModelSheet,
// module 8301) gets the sets as a prop, and the screen 대화 세트 관리 (module 10500) reads them with
// useGetChatModelSets (module 10490). That screen saves an order as the IDs of all the sets it shows, so
// the hidden ones are put back into what putChatModelSetOrder (module 10502) sends.
import { hookFunction } from '../../lib/modules.ts';
import { h, useMemo } from '../../lib/react.ts';
import type { Component } from '../../lib/react.ts';
import { isOn, useOn } from './settings.ts';

interface ChatModeUi {
  useChatModeUiFlags(): { hasChatModelSets: boolean; hasPinnedSections: boolean };
}

interface ChatSet {
  _id: string;
  type: string;
}

interface ChatSets {
  useGetChatModelSets(): { sets: ReadonlyArray<ChatSet> };
}

interface ChatSetOrder {
  putChatModelSetOrder(order: { setIds: ReadonlyArray<string> }): Promise<unknown>;
}

interface PickerProps {
  chatModelSets?: ReadonlyArray<ChatSet>;
  selectedChatModelSetId?: string;
}

const isCracks = (set: ChatSet) => set.type === 'operator';

/** The sets to show. The same array until they or the switch change, since Crack's screens compare it. */
function useShownSets(sets: ReadonlyArray<ChatSet>): ReadonlyArray<ChatSet> {
  const hide = useOn('hideDefaultChatSets');
  return useMemo(() => (hide ? sets.filter((set) => !isCracks(set)) : sets), [hide, sets]);
}

/** The order of all sets once those in `setIds` have a new one: each of Crack's left out keeps its place. */
function wholeOrder(all: ReadonlyArray<ChatSet>, setIds: ReadonlyArray<string>): Array<string> {
  const order = [...setIds];
  all.forEach((set, at) => {
    if (isCracks(set) && !setIds.includes(set._id)) {
      order.splice(at, 0, set._id);
    }
  });
  return order;
}

const NO_SETS: ReadonlyArray<ChatSet> = [];

export function installHideChatSets(api: PalacePluginApi) {
  hookFunction<ChatModeUi>(api, 'useChatModeUiFlags', (exports, id) => {
    api.logger.log(`Hooked the chat sets through module ${id}`);
    return palace.patcher.after(exports, 'useChatModeUiFlags', (flags) =>
      flags.hasChatModelSets && isOn('hideChatSets')
        ? { ...flags, hasChatModelSets: false }
        : undefined,
    );
  });

  api.onCleanup(
    palace.react.wrapComponent<Component<PickerProps>>('StoryChatModelSheet', (Original) => {
      return function HideDefaultChatSets(props: PickerProps) {
        const { chatModelSets: all = NO_SETS, selectedChatModelSetId: selected } = props;
        const chatModelSets = useShownSets(all);
        // Crack marks no mode while a set is selected, so a hidden one would leave nothing marked.
        const isHidden =
          chatModelSets !== all && all.some((s) => s._id === selected && isCracks(s));
        return h(Original, {
          ...props,
          chatModelSets,
          selectedChatModelSetId: isHidden ? undefined : selected,
        });
      };
    }),
  );

  /** All sets, as 대화 세트 관리 last read them. */
  let allSets = NO_SETS;
  hookFunction<ChatSets>(api, 'useGetChatModelSets', (exports) =>
    palace.patcher.after(exports, 'useGetChatModelSets', (result) => {
      allSets = result.sets;
      return { ...result, sets: useShownSets(result.sets) };
    }),
  );
  hookFunction<ChatSetOrder>(api, 'putChatModelSetOrder', (exports) =>
    palace.patcher.instead(exports, 'putChatModelSetOrder', ([{ setIds }], putOrder) =>
      putOrder({ setIds: wholeOrder(allSets, setIds) }),
    ),
  );
}
