// Stops a tap on the 홈 tab from switching between the story home and the character home.
//
// In Crack, tapping the tab of the screen already open scrolls it to the top, or, when it is at
// the top, runs the action the screen registered with useTabReselectAtTop (module 5565). HomeScreen
// (module 5893) registers one that switches between the two homes. 채팅 and 쿠지 register theirs with
// the same hook, which registers nothing when its options say `enabled: false`, so the plugin says so
// for HomeScreen's route alone. Scrolling to the top is registered by another hook.
import { crackExport, hookFunction } from '../../lib/modules.ts';
import { useOn } from './settings.ts';

const HOME_ROUTE = 'HomeScreen';

interface TabReselect {
  useTabReselectAtTop(
    action: () => void,
    options?: { enabled?: boolean; routeName?: string },
  ): void;
}

export function installHomeSwitch(api: PalacePluginApi) {
  let useRoute: (() => { name: string }) | undefined;

  hookFunction<TabReselect>(api, 'useTabReselectAtTop', (exports, id) => {
    api.logger.log(`Hooked the home switch through module ${id}`);
    return palace.patcher.before(
      exports,
      'useTabReselectAtTop',
      ([action, options]): Parameters<TabReselect['useTabReselectAtTop']> | undefined => {
        const on = useOn('homeSwitch');
        useRoute ??= crackExport('useRoute');
        if (useRoute?.().name !== HOME_ROUTE || !on) {
          return undefined;
        }
        return [action, Object.assign({}, options, { enabled: false })];
      },
    );
  });
}
