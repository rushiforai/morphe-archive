// The 내 작품 tab.
//
// In Crack, 내 작품 is MyContentScreen (module 8372), a screen of the root stack that MY's 내 작품 row
// opens. Its NavigationHeader is titled 내 작품 and has a back button, in the "modal" variant. In the tab,
// the header is a title like the other tabs' instead, and the content ends above the tab bar.
import type { Context } from 'react';
import { crackIcon, findDesignSystem } from '../../lib/crack.ts';
import { createContext, h, useContext } from '../../lib/react.ts';
import type { Component, Node } from '../../lib/react.ts';
import { useTabBarHeight } from './tab.tsx';
import type { Tab, TabProps } from './tab.tsx';

const TITLE = '내 작품';

/** The props of a screen's header the tab reads. Crack passes more, which it passes on. */
interface HeaderProps {
  variant?: string;
  title?: Node;
  onBackPress?: () => void;
}

// The filled form of the icon of MY's 내 작품 row.
const MyContentIcon = crackIcon('myCharacterFill');

export function installMyContentTab({ onCleanup }: PalacePluginApi): Tab {
  // Whether a component is in the tab. Made on first use, since React does not exist yet.
  let tabContext: Context<boolean> | undefined;
  const context = () => (tabContext ??= createContext(false));

  function MyContentTab(props: TabProps): Node {
    const [found] = palace.modules.lookupModule(
      palace.modules.withProps<{ MyContentScreen: Component<TabProps> }>('MyContentScreen'),
    );
    const View = findDesignSystem()?.View;
    const bottom = useTabBarHeight();
    if (!found || !View) {
      return null;
    }
    return h(
      context().Provider,
      { value: true },
      h(View, { flex: true, pb: bottom }, h(found.MyContentScreen, props)),
    );
  }

  onCleanup(
    palace.react.wrapComponent<Component<HeaderProps>>(
      'NavigationHeader',
      (NavigationHeader) => (props) => {
        const inTab = useContext(context());
        if (!inTab || props.title !== TITLE) {
          return h(NavigationHeader, props);
        }
        return h(
          NavigationHeader,
          Object.assign({}, props, { variant: 'title', onBackPress: undefined }),
        );
      },
    ),
  );

  return { route: 'MyContentTabScreen', label: TITLE, icon: MyContentIcon, Screen: MyContentTab };
}
