// Puts the chosen tab in 쿠지's place in Crack's bottom tab bar.
//
// In Crack, BottomTabNavigation (module 5521) builds the bar 홈, 채팅, 쿠지, MY from a navigator it makes
// once, when its module loads, with createBottomTabNavigator (module 5552). Its Screen elements are
// named HomeScreen, ChatRoomListScreen, KujiTabNavigator, and MyProfileScreen.
//
// The plugin wraps the navigator's Navigator and edits the Screen elements it is given: the chosen tab
// takes 쿠지's place in the bar, and the 쿠지 tab is hidden but still registered, so Kuji links and the
// Kuji icon of a story still open it.
import type {
  BottomTabNavigationOptions,
  createBottomTabNavigator,
} from '@react-navigation/bottom-tabs';
import type { ParamListBase } from '@react-navigation/native';
import type { ReactElement } from 'react';
import { findDesignSystem } from '../../lib/crack.ts';
import type { IconProps } from '../../lib/crack.ts';
import { defines } from '../../lib/modules.ts';
import { cloneElement, h } from '../../lib/react.ts';
import type { Component, Node } from '../../lib/react.ts';
import type { Navigation } from '../../lib/screen.tsx';
import { isFunction } from '../../lib/util.ts';
import { useThirdTab } from './choice.ts';
import type { ThirdTab } from './choice.ts';

const KUJI_ROUTE = 'KujiTabNavigator';

/** What a tab's screen gets from React Navigation. */
export interface TabProps {
  navigation: Navigation;
}

/** A tab that can take 쿠지's place. */
export interface Tab {
  /** Its name in the navigator. Crack cuts the name off at a "-" when the tab is pressed. */
  route: string;
  label: string;
  icon: Component<IconProps>;
  Screen: Component<TabProps>;
}

/** A Screen element of the tab navigator. */
type ScreenElement = ReactElement<{
  name: string;
  component: Component<TabProps>;
  options?: BottomTabNavigationOptions;
}>;

type TabNavigator = ReturnType<typeof createBottomTabNavigator<ParamListBase>>;

/** A hook: how much of a tab's screen the tab bar, which floats over it, covers. */
export function useTabBarHeight(): number {
  const [tabs] = palace.modules.lookupModule(
    palace.modules.withProps<{ useBottomTabBarHeight: () => number }>(
      'useBottomTabBarHeight',
      'createBottomTabNavigator',
    ),
  );
  return tabs ? tabs.useBottomTabBarHeight() : 0;
}

const isKuji = (child: unknown): child is ScreenElement =>
  child != null &&
  typeof child === 'object' &&
  (child as { props?: { name?: unknown } }).props?.name === KUJI_ROUTE;

/** The tab bar's screens with the tab in 쿠지's place, or the children as they are in other navigators. */
function withTab(children: Node, { route, label, icon, Screen }: Tab): Node {
  if (!Array.isArray(children)) {
    return children;
  }
  const screens: ReadonlyArray<Node> = children;
  const kuji = screens.find(isKuji);
  if (!kuji) {
    return screens;
  }
  const options = kuji.props.options ?? {};
  // As Crack draws its own tab icons.
  const tabBarIcon = ({ focused }: { focused: boolean }): Node => {
    const ThemedIcon = findDesignSystem()?.ThemedIcon;
    return ThemedIcon ? (
      <ThemedIcon color={focused ? 'primary' : 'ring'} size={24} icon={icon} />
    ) : null;
  };
  return screens.flatMap((child) =>
    child !== kuji
      ? [child]
      : [
          h(kuji.type, {
            key: route,
            name: route,
            component: Screen,
            // Laid out like 쿠지, which has the other tabs' item style.
            options: Object.assign({}, options, { tabBarLabel: label, tabBarIcon }),
          }),
          cloneElement(kuji, {
            options: Object.assign({}, options, { tabBarItemStyle: { display: 'none' } }),
          }),
        ],
  );
}

// The navigator is made when BottomTabNavigation's module loads, during Crack's entry module, so the
// hook goes in before that.
export function installTabs(
  { onCleanup, logger }: PalacePluginApi,
  tabs: Record<Exclude<ThirdTab, 'kuji'>, Tab>,
) {
  onCleanup(
    palace.modules.getModules(
      defines<{ createBottomTabNavigator: () => TabNavigator }>({
        createBottomTabNavigator: isFunction,
      }),
      (exports, id) => {
        onCleanup(
          palace.patcher.after(exports, 'createBottomTabNavigator', (made) => {
            const Navigator = made.Navigator;
            made.Navigator = (props) => {
              const tab = useThirdTab();
              return h(
                Navigator,
                tab === 'kuji'
                  ? props
                  : Object.assign({}, props, { children: withTab(props.children, tabs[tab]) }),
              );
            };
            return made;
          }),
        );
        logger.log(`Choosing the third tab through module ${id}`);
      },
      { max: 1 },
    ),
  );
}
