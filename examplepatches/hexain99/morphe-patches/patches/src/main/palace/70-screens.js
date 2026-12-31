// palace.screens: plugin screens in Crack's own navigator, which come and go like Crack's screens.
//
//   const undo = palace.screens.register('my-plugin/settings', SettingsScreen);   // in init
//   palace.screens.open('my-plugin/settings', { chatId });                         // pushes it
//
//   function SettingsScreen({ navigation, route }) {           // React Navigation's screen props
//     route.params.chatId;
//     navigation.goBack();
//   }
//
// Crack's screens sit in one native stack navigator (RootNavigation), which the app builds from
// `createNativeStackNavigator()` once, when its module loads, and renders with a fixed list of
// screens. Palace hooks that function to keep what it returned, and when the module exporting
// RootNavigation has initialized, the navigator it made last is the root one: the call is the
// module's own, after its imports. RootNavigation reads `Navigator` from that object every render,
// so Palace swaps it for one that adds a Screen for each registered plugin screen. A registered
// screen slides in from the right and goes back with the back button and the header's back button,
// as Crack's own do, and the root's dialog, toast, and bottom sheet hosts draw above it.
//
// Name a screen "<plugin id>/<name>" so it cannot clash with Crack's or another plugin's.
// `register` throws on a name already registered and returns a function that removes the screen,
// which also takes it out of the stack if it is open. Register in init or start, before the app
// renders, so the screen exists by the time something opens it; one registered later is added at the
// navigator's next render. A component receives `navigation` and `route`; params may hold functions
// and objects, since Crack does not persist its navigation state.
//
// `open(name, params)` pushes the screen on Crack's stack through Crack's navigationRef, also when the
// same screen is already open, so a screen can open another instance of itself. It throws for a name
// that is not registered and logs a warning when the navigator was not found or has not mounted.
(function () {
  const palace = globalThis.palace;
  if (palace.screens) return;

  const logger = palace.createLogger('Palace');
  const { getModules, lookupModule, withProps } = palace.modules;

  /** name -> { component, options }, in the order they were registered. */
  const screens = new Map();
  const listeners = new Set();
  /** Changes whenever `screens` does, so the navigator renders again. */
  let version = 0;

  function changed() {
    version++;
    listeners.forEach((listener) => {
      try {
        listener();
      } catch (e) {
        logger.error(`Screen listener failed: ${(e && e.stack) || e}`);
      }
    });
  }

  /** What createNativeStackNavigator returned last: { Navigator, Screen, Group }. */
  let lastCreated;
  /** Crack's root navigator, once found. */
  let root;

  // Hook the function where it is a plain value. Re-exports are getters that read it from there.
  function definesNavigator(exports) {
    const descriptor = Object.getOwnPropertyDescriptor(exports, 'createNativeStackNavigator');
    return !!descriptor && typeof descriptor.value === 'function';
  }
  definesNavigator.needs = 'createNativeStackNavigator';
  getModules(
    definesNavigator,
    (exports) => {
      palace.patcher.after(exports, 'createNativeStackNavigator', (navigator) => {
        if (navigator && typeof navigator === 'object' && navigator.Navigator && navigator.Screen) lastCreated = navigator;
      });
    },
  );

  getModules(
    withProps('RootNavigation'),
    (exports, id) => {
      if (!lastCreated) {
        logger.warn(`No stack navigator was made before RootNavigation (module ${id}); plugin screens cannot open`);
        return;
      }
      root = lastCreated;
      const Original = root.Navigator;
      root.Navigator = function PalaceRootNavigator(props) {
        const React = palace.react.React;
        React.useSyncExternalStore(subscribe, () => version);
        const added = [];
        screens.forEach((screen, name) => {
          added.push(React.createElement(root.Screen, { key: `palace:${name}`, name, component: screen.component, options: screen.options }));
        });
        if (!added.length) return React.createElement(Original, props);
        return React.createElement(Original, Object.assign({}, props, { children: [props.children, added] }));
      };
      logger.log(`Plugin screens go into the navigator of module ${id}`);
    },
    { max: 1 },
  );

  function subscribe(listener) {
    listeners.add(listener);
    return () => listeners.delete(listener);
  }

  let navigationRef;

  /** Crack's navigationRef, which controls its root navigator from outside a screen. */
  function findNavigationRef() {
    if (!navigationRef) {
      const [exports] = lookupModule(withProps('navigationRef'));
      const ref = exports && exports.navigationRef;
      if (ref && typeof ref.dispatch === 'function') navigationRef = ref;
    }
    return navigationRef;
  }

  palace.screens = {
    register(name, component, options) {
      if (typeof name !== 'string' || !name) throw new TypeError('palace.screens.register: a screen needs a name');
      if (screens.has(name)) throw new Error(`palace.screens.register: ${name} is already registered`);
      const screen = { component, options };
      screens.set(name, screen);
      changed();
      return () => {
        if (screens.get(name) !== screen) return;
        screens.delete(name);
        changed();
      };
    },

    open(name, params) {
      if (!screens.has(name)) throw new Error(`palace.screens.open: ${name} is not registered`);
      const ref = findNavigationRef();
      if (!root || !ref || (typeof ref.isReady === 'function' && !ref.isReady())) {
        logger.warn(`Cannot open ${name}: Crack's navigator has not mounted`);
        return;
      }
      // What StackActions.push(name, params) makes. It goes to the focused navigator first and up
      // to the root one, the only one with this screen.
      ref.dispatch({ type: 'PUSH', payload: { name, params } });
    },
  };
})();
