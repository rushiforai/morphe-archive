// Opens the web shop instead of Crack's in-app Cracker shop.
//
// Crack 2.2.12 sells Crackers in two places:
//   - SuperChatScreen, the "크래커" shop screen, which the super-chat/... deep link also opens.
//   - IapSheet, the purchase bottom sheet chats open. It shows while useIapStore's iapSheetVisible is set.
//
// Options: shopUrl, the web page to open. The "Redirect Cracker shop to web" patch sets it.
import { native, useEffect } from '../../lib/react.ts';

/** The part of React Navigation's navigation prop that the redirect uses. */
interface Navigation {
  canGoBack(): boolean;
  goBack(): void;
  navigate(route: string): void;
}

/** Crack's zustand store of in-app purchases, as far as the redirect uses it. */
interface IapStore {
  getState(): { setIapSheetVisible(visible: boolean): void };
}

palace.plugin({
  id: 'cracker-shop-web',
  name: 'Redirect Cracker shop to web',

  init({ onCleanup, logger, options }) {
    const shopUrl = options.shopUrl;

    function openShop() {
      native()
        .Linking.openURL(shopUrl)
        .catch((error: unknown) => logger.error(`Cannot open ${shopUrl}: ${String(error)}`));
    }

    // Stands in for the shop screen: opens the web shop and leaves right away.
    function CrackerShopRedirect({ navigation }: { navigation: Navigation }) {
      useEffect(() => {
        openShop();
        // A deep link can open the shop with nothing underneath it.
        if (navigation.canGoBack()) navigation.goBack();
        else navigation.navigate('BottomTabNavigator');
      }, []);
      return null;
    }

    // Stands in for the purchase sheet: opens the web shop whenever the sheet would show.
    function CrackerSheetRedirect({ visible }: { visible: boolean }) {
      useEffect(() => {
        if (!visible) return;
        openShop();
        (palace.crack.store('useIapStore') as IapStore).getState().setIapSheetVisible(false);
      }, [visible]);
      return null;
    }

    onCleanup(palace.react.replaceComponent('SuperChatScreen', CrackerShopRedirect));
    onCleanup(palace.react.replaceComponent('IapSheet', CrackerSheetRedirect));
  },
});
