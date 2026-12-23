// Takes the 쿠지 tab out of Crack's bottom tab bar and puts a 내 작품 tab in its place.
//
// In Crack 2.2.12:
//   - BottomTabNavigation (module 5185) builds the bar 홈, 채팅, 쿠지, MY from a navigator it makes once,
//     when its module loads, with createBottomTabNavigator (module 5216). Its Screen elements are
//     named HomeScreen, ChatRoomListScreen, KujiTabNavigator, and MyProfileScreen.
//   - 내 작품 is MyContentScreen (module 8177), a screen of the root stack that MY's 내 작품 row opens. Its
//     NavigationHeader is the "back" variant titled 내 작품.
//
// The feature wraps the navigator's Navigator and edits the Screen elements it is given: a 내 작품 tab
// that renders MyContentScreen takes 쿠지's place in the bar, and the 쿠지 tab is hidden but still
// registered, so Kuji links and the Kuji icon of a story still open it. In the tab, the screen's
// header is a title like the other tabs' instead of a back button, and its content ends above the tab
// bar, which floats over the screens.
import type {
  BottomTabNavigationOptions,
  createBottomTabNavigator,
} from '@react-navigation/bottom-tabs';
import type { ParamListBase } from '@react-navigation/native';
import type * as Svg from 'react-native-svg';
import { defines } from '../../lib/modules.ts';
import { isFunction } from '../../lib/util.ts';
import { cloneElement, createContext, h, useContext } from '../../lib/react.ts';
import type { Context, ReactElement } from 'react';
import type { Component, Node } from '../../lib/react.ts';
import { useOn } from './settings.ts';

const KUJI_ROUTE = 'KujiTabNavigator';
const MY_CONTENT_ROUTE = 'MyContentTabScreen';
const TITLE = '내 작품';

/** A Screen element of the tab navigator. */
interface ScreenElementProps {
  name: string;
  component: Component<unknown>;
  options?: BottomTabNavigationOptions;
}

/** The props of a screen's header the feature reads. Crack passes more, which it passes on. */
interface HeaderProps {
  variant?: string;
  title?: Node;
  onBackPress?: () => void;
}

type TabNavigator = ReturnType<typeof createBottomTabNavigator<ParamListBase>>;

interface IconProps {
  color: string;
  width: number;
  height: number;
}

/** Crack's icon component, which draws an icon given to it in a theme color. */
type ThemedIcon = Component<{
  color: 'primary' | 'ring';
  width: number;
  height: number;
  icon: Component<IconProps>;
}>;

// The icon of MY's 내 작품 row (module 6701).
const ICON_PATHS = [
  'M15.44 4.348a8.33 8.33 0 0 0-5.586-.465c-4.483 1.178-7.168 5.78-5.99 10.264 1.177 4.482 5.78 7.167 10.263 5.99 4.482-1.178 7.167-5.78 5.99-10.264l-.004-.012a8 8 0 0 0-.537-1.48l1.448-.682c.256.545.486 1.143.642 1.774 1.398 5.335-1.797 10.809-7.133 12.21-5.337 1.403-10.814-1.792-12.217-7.13C.914 9.216 4.11 3.74 9.446 2.336a9.93 9.93 0 0 1 6.655.556z',
  'M16.31 11.35c.3-.08.58.13.63.43a4.99 4.99 0 0 1-3.66 5.55c-2.48.66-5.02-.66-5.93-2.99-.11-.28.04-.61.33-.68l8.63-2.3zM8.09 8.9a1 1 0 1 1 .508 1.934A1 1 0 0 1 8.09 8.9M15.253 8.581l-2.11.57-.287-1.062 2.11-.57zM19 4.94l-.74-2.3a.163.163 0 0 0-.31 0l-.74 2.3-2.3.74c-.15.05-.15.26 0 .31l2.3.74.74 2.3c.05.15.26.15.31 0l.74-2.3 2.3-.74c.15-.05.15-.26 0-.31z',
];

function lookup<Exports>(...props: Array<string>): Exports | undefined {
  return palace.modules.lookupModule(palace.modules.withProps<Exports>(...props))[0];
}

function MyContentIcon({ color, width, height }: IconProps): Node {
  const svg = lookup<Pick<typeof Svg, 'Svg' | 'Path'>>('Svg', 'Path', 'SvgXml');
  if (!svg) {
    return null;
  }
  return h(
    svg.Svg,
    { width, height, viewBox: '0 0 24 24', fill: 'none', color },
    ICON_PATHS.map((d, i) => h(svg.Path, { key: i, d, fill: 'currentColor' })),
  );
}

function tabIcon({ focused }: { focused: boolean }): Node {
  const ThemedIcon = lookup<{ ThemedIcon: ThemedIcon }>('ThemedIcon', 'useColors')?.ThemedIcon;
  if (!ThemedIcon) {
    return null;
  }
  // As Crack draws its own tab icons.
  return (
    <ThemedIcon color={focused ? 'primary' : 'ring'} width={24} height={24} icon={MyContentIcon} />
  );
}

// The navigator is made when BottomTabNavigation's module loads, during Crack's entry module, so the
// hook goes in before that.
export function installMyContentTab({ onCleanup, logger }: PalacePluginApi) {
  const { getModules } = palace.modules;

  // Whether a component is in the 내 작품 tab. Made on first use, since React does not exist yet.
  let tabContext: Context<boolean> | undefined;
  const context = () => (tabContext ??= createContext(false));

  function MyContentTab(props: object): Node {
    const screen = lookup<{ MyContentScreen: Component<object> }>(
      'MyContentScreen',
    )?.MyContentScreen;
    const design = lookup<{ View: Component<{ flex: boolean; pb: number; children?: Node }> }>(
      'Typo',
      'useColors',
    );
    const tabBar = lookup<{ useBottomTabBarHeight: () => number }>(
      'useBottomTabBarHeight',
      'createBottomTabNavigator',
    )?.useBottomTabBarHeight;
    if (!screen || !design) {
      return null;
    }
    // The tab bar floats over the screens, so the list would end under it.
    const bottom = tabBar ? tabBar() : 0;
    return h(
      context().Provider,
      { value: true },
      h(design.View, { flex: true, pb: bottom }, h(screen, props)),
    );
  }

  // The header of a tab, as 홈's is, instead of a back button.
  onCleanup(
    palace.react.wrapComponent<Component<HeaderProps>>(
      'NavigationHeader',
      (NavigationHeader) => (props) => {
        const inTab = useContext(context());
        if (!inTab || props.variant !== 'back' || props.title !== TITLE) {
          return h(NavigationHeader, props);
        }
        return h(
          NavigationHeader,
          Object.assign({}, props, { variant: 'title', onBackPress: undefined }),
        );
      },
    ),
  );

  type Screen = ReactElement<ScreenElementProps>;
  const isKuji = (child: unknown): child is Screen =>
    child != null &&
    typeof child === 'object' &&
    (child as { props?: { name?: unknown } }).props?.name === KUJI_ROUTE;

  /** The tab bar's screens with 내 작품 in 쿠지's place, or the children as they are in other navigators. */
  function withMyContentTab(children: Node): Node {
    if (!Array.isArray(children)) {
      return children;
    }
    const screens: ReadonlyArray<Node> = children;
    const kuji = screens.find(isKuji);
    if (!kuji) {
      return screens;
    }
    const options = kuji.props.options ?? {};
    return screens.flatMap((child) =>
      child !== kuji
        ? [child]
        : [
            h(kuji.type, {
              key: MY_CONTENT_ROUTE,
              name: MY_CONTENT_ROUTE,
              component: MyContentTab,
              // Laid out like 쿠지, which has the other tabs' item style.
              options: Object.assign({}, options, { tabBarLabel: TITLE, tabBarIcon: tabIcon }),
            }),
            cloneElement(kuji, {
              options: Object.assign({}, options, { tabBarItemStyle: { display: 'none' } }),
            }),
          ],
    );
  }

  onCleanup(
    getModules(
      defines<{ createBottomTabNavigator: () => TabNavigator }>({
        createBottomTabNavigator: isFunction,
      }),
      (exports, id) => {
        onCleanup(
          palace.patcher.after(exports, 'createBottomTabNavigator', (made) => {
            const Navigator = made.Navigator;
            made.Navigator = (props) => {
              const on = useOn('myContentTab');
              return h(
                Navigator,
                on
                  ? Object.assign({}, props, { children: withMyContentTab(props.children) })
                  : props,
              );
            };
            return made;
          }),
        );
        logger.log(`Adding the 내 작품 tab through module ${id}`);
      },
      { max: 1 },
    ),
  );
}
