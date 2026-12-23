// The settings UI itself: one plugin screen in Crack's navigator, pushed once for each of the
// settings' screens, opened from the rows that entry.tsx adds to Crack's own settings. Crack's root
// draws dialogs and the refiner's sheet above it.
import type { App } from '../app.ts';
import type { ChatRef } from '../types.ts';
import { crack } from '../../../lib/crack.ts';
import { h, native, useEffect, useState } from '../../../lib/react.ts';
import { defineScreen, ScreenPage, useVisits } from '../../../lib/screen.tsx';
import type { ScreenProps } from '../../../lib/screen.tsx';
import { closeShownProposal } from './proposal.tsx';
import { menuScreen } from './screens/menu.tsx';
import type { Screen, Ui } from './ui.ts';

export const UI_TITLE = '로어 인젝터';

/** What each pushed instance draws: the injector, the chat it is for, and which of the settings' screens. */
interface Params {
  app: App;
  chat: ChatRef;
  screen: Screen;
}

/** One of the settings' screens: its header, the injector's status, and its body. */
function SettingsScreen(props: ScreenProps<Params>) {
  const { app, chat, screen } = props.route.params;
  const { navigation } = props;
  const { BackHandler } = native();
  const { Typo, View, showDialog } = crack();
  const [, setTick] = useState(0);
  const [status, setStatus] = useState(app.status());
  const visits = useVisits(navigation);
  useEffect(() => app.onStatus(setStatus), []);
  // The back button closes the refiner's question before the screen. Handlers added last run first,
  // so this runs before the navigator's.
  useEffect(() => {
    const subscription = BackHandler.addEventListener('hardwareBackPress', closeShownProposal);
    return () => subscription.remove();
  }, []);

  const refresh = () => setTick((tick) => tick + 1);
  const ui: Ui = {
    app,
    chat,
    open: (next) => settingsScreen.open({ app, chat, screen: next }),
    back: () => navigation.goBack(),
    refresh,
    change(change) {
      change(app.store.settings.config);
      app.store.settings.save();
      refresh();
    },
    alert: (message) =>
      void showDialog({ title: UI_TITLE, description: message, primaryLabel: '확인' }),
    confirm: async (message, okLabel = '확인') =>
      (await showDialog({
        title: UI_TITLE,
        description: message,
        primaryLabel: okLabel,
        secondaryLabel: '취소',
      })) === 'primary',
  };

  const Body = screen.body;
  const banner = status ? (
    <View bg="card" ph={20} pv={6}>
      <Typo size="xs" fontColor="mutedForeground" numberOfLines={1}>
        {status}
      </Typo>
    </View>
  ) : null;
  return (
    <ScreenPage title={screen.title} navigation={navigation} banner={banner}>
      <Body key={visits} ui={ui} />
    </ScreenPage>
  );
}

const settingsScreen = defineScreen<Params>('lore-injector/settings', SettingsScreen);

/** Adds the settings' screen to Crack's navigator. Returns the undo. */
export const registerSettings = (): (() => void) => settingsScreen.register();

/** Opens the settings for the chat on its menu, or on each of `screens`, the menu first, when given. */
export function openSettings(app: App, chat: ChatRef, screens: Array<Screen> = [menuScreen]): void {
  screens.forEach((screen) => settingsScreen.open({ app, chat, screen }));
}
