// Opens the web shop instead of Crack's in-app Cracker shop.
//
// Crack 2.2.12 sells Crackers in two places:
//   - SuperChatScreen, the "크래커" shop screen, which the super-chat/... deep link also opens.
//   - IapSheet, the purchase bottom sheet chats open. It shows while useIapStore's iapSheetVisible is set.
import type { StoreApi } from 'zustand';
import { h, native, useEffect } from '../../lib/react.ts';
import type { Component } from '../../lib/react.ts';
import type { Navigation } from '../../lib/screen.tsx';
import { useOn } from './settings.ts';

const SHOP_URL = 'https://crack.wrtn.ai/cracker';

/** Crack's store of in-app purchases, as far as the redirect uses it. */
type IapStore = StoreApi<{ setIapSheetVisible(visible: boolean): void }>;

interface ShopProps {
  navigation: Navigation;
}

interface SheetProps {
  visible: boolean;
}

export function installCrackerShop({ onCleanup, logger }: PalacePluginApi) {
  function openShop() {
    native()
      .Linking.openURL(SHOP_URL)
      .catch((error: unknown) => logger.error(`Cannot open ${SHOP_URL}: ${String(error)}`));
  }

  // Stands in for the shop screen: opens the web shop and leaves right away.
  function CrackerShopRedirect({ navigation }: ShopProps) {
    useEffect(() => {
      openShop();
      // A deep link can open the shop with nothing underneath it.
      if (navigation.canGoBack()) {
        navigation.goBack();
      } else {
        navigation.navigate('BottomTabNavigator');
      }
    }, []);
    return null;
  }

  // Stands in for the purchase sheet: opens the web shop whenever the sheet would show.
  function CrackerSheetRedirect({ visible }: SheetProps) {
    useEffect(() => {
      if (!visible) {
        return;
      }
      openShop();
      palace.crack.store<IapStore>('useIapStore').getState().setIapSheetVisible(false);
    }, [visible]);
    return null;
  }

  /** Draws `Redirect` in place of Crack's component while the feature is on. */
  function redirect<Props extends object>(name: string, Redirect: Component<Props>) {
    onCleanup(
      palace.react.wrapComponent<Component<Props>>(name, (Original) => {
        return function CrackerRedirect(props: Props) {
          return h(useOn('crackerShop') ? Redirect : Original, props);
        };
      }),
    );
  }
  redirect('SuperChatScreen', CrackerShopRedirect);
  redirect('IapSheet', CrackerSheetRedirect);
}
