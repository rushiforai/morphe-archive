// A plugin's own screens: real screens in Crack's navigator (palace.screens), which slide in from
// the right and go back with the back button as Crack's own do. Crack's root draws dialogs, toasts,
// and bottom sheets above them, and its gesture root and safe area reach them.
//
//   const settings = defineScreen<{ chatId: string }>('my-plugin/settings', SettingsScreen);
//   init() { return settings.register(); }
//   settings.open({ chatId });                                  // from a row's onPress
//
//   function SettingsScreen({ navigation, route }: ScreenProps<{ chatId: string }>) {
//     return <ScreenPage title="설정" navigation={navigation}>{...}</ScreenPage>;
//   }
import { crack, keyboardScreenLayout } from './crack.ts';
import {
  type Component,
  h,
  native,
  type Node,
  type Ref,
  type ScrollViewHandle,
  useEffect,
  useState,
} from './react.ts';

/** React Navigation's navigation object, as far as plugin screens use it. */
export interface Navigation {
  goBack(): void;
  /**
   * Calls back each time the screen comes to the top ("focus"), when it opens and when the screen
   * above it closes, or when another screen covers it ("blur"). Returns the unsubscribe.
   */
  addListener(event: 'focus' | 'blur', callback: () => void): () => void;
}

/** What a screen's component gets. A screen opened without params gets undefined. */
export interface ScreenProps<Params> {
  navigation: Navigation;
  route: { key: string; name: string; params: Params };
}

/** A plugin screen, made by `defineScreen`. */
export interface PluginScreen<Params> {
  readonly name: string;
  /** Adds it to Crack's navigator. Return the undo from init or pass it to `onCleanup`. */
  register(): () => void;
  /** Pushes it on Crack's stack, also over another instance of itself. */
  open(...params: Params extends undefined ? [] : [params: Params]): void;
}

/**
 * A screen named `name`, "<plugin id>/<screen>" by convention, drawn by `component`. Screens stay
 * mounted while others cover them; listen for "focus" to show what changed meanwhile.
 */
export function defineScreen<Params = undefined>(
  name: string,
  component: Component<ScreenProps<Params>>,
): PluginScreen<Params> {
  return {
    name,
    register: () => palace.screens.register(name, component),
    open: (...params) => palace.screens.open(name, params[0]),
  };
}

/**
 * A hook: how often the screen came back on top after another covered it. A covered screen stays
 * mounted, so one that reads what it shows when it mounts uses this as the `key` of its content,
 * which then mounts again to show what the screens above changed.
 */
export function useVisits(navigation: Navigation): number {
  const [visits, setVisits] = useState(0);
  useEffect(() => {
    let covered = false;
    const stopBlur = navigation.addListener('blur', () => (covered = true));
    const stopFocus = navigation.addListener('focus', () => {
      if (covered) setVisits((count) => count + 1);
      covered = false;
    });
    return () => {
      stopBlur();
      stopFocus();
    };
  }, []);
  return visits;
}

/**
 * A screen laid out as Crack's settings screens are: padded clear of the system bars, a header with
 * the title and a back button, or `header` in its place, `banner` under it, and the content in a
 * scroll view that lifts above the keyboard, so the box being typed in can scroll into view.
 */
export function ScreenPage(props: {
  title: string;
  navigation: Navigation;
  header?: Node;
  banner?: Node;
  scrollRef?: Ref<ScrollViewHandle | null>;
  children?: Node;
}) {
  const { ScrollView } = native();
  const { NavigationHeader } = crack();
  const Layout = keyboardScreenLayout();
  return (
    <Layout>
      {props.header || (
        <NavigationHeader
          variant="modal"
          title={props.title}
          divider
          onBackPress={() => props.navigation.goBack()}
        />
      )}
      {props.banner}
      <ScrollView
        ref={props.scrollRef}
        keyboardShouldPersistTaps="handled"
        contentContainerStyle={{ paddingBottom: 48 }}
      >
        {props.children}
      </ScrollView>
    </Layout>
  );
}
