// Stops a tap on the 홈 tab from switching between the story home and the character home.
//
// In Crack 2.2.12, tapping the tab of the screen already open scrolls it to the top, or, when it is at
// the top, runs the action the screen registered with useTabReselectAtTop (module 5229). HomeScreen
// (module 5547) registers one that switches between the two homes. 채팅 and 쿠지 register theirs with
// the same hook, which registers nothing when its options say `enabled: false`, so the plugin says so
// for HomeScreen's route alone. Scrolling to the top is registered by another hook.
import type { useRoute } from '@react-navigation/native';
import { defines } from '../../lib/modules.ts';
import { isFunction } from '../../lib/util.ts';
import { useOn } from './settings.ts';

const HOME_ROUTE = 'HomeScreen';

interface TabReselect {
  useTabReselectAtTop(
    action: () => void,
    options?: { enabled?: boolean; routeName?: string },
  ): void;
}

export function installHomeSwitch({ onCleanup, logger }: PalacePluginApi) {
  const { getModules, lookupModule } = palace.modules;
  let navigation: { useRoute: typeof useRoute } | undefined;

  onCleanup(
    getModules(
      defines<TabReselect>({ useTabReselectAtTop: isFunction }),
      (exports, id) => {
        onCleanup(
          palace.patcher.before(
            exports,
            'useTabReselectAtTop',
            ([action, options]): Parameters<TabReselect['useTabReselectAtTop']> | undefined => {
              const on = useOn('homeSwitch');
              navigation ??= lookupModule(
                defines<{ useRoute: typeof useRoute }>({ useRoute: isFunction }),
              )[0];
              if (navigation?.useRoute().name !== HOME_ROUTE || !on) {
                return undefined;
              }
              return [action, Object.assign({}, options, { enabled: false })];
            },
          ),
        );
        logger.log(`Hooked the home switch through module ${id}`);
      },
      { max: 1 },
    ),
  );
}
