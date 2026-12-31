// palace.react: React, React Native, and replacing components.
//
//   const { useEffect } = palace.react.React;
//   palace.react.ReactNative.Linking.openURL('https://example.com');
//   palace.react.onRunApplication(() => {});                       // React Native starts rendering the app
//   palace.react.replaceComponent('IapSheet', MyIapSheet);         // returns a function that undoes it
//   palace.react.wrapComponent('SettingList', (SettingList) => MySettingList);   // likewise
//
// React and ReactNative are Crack's own copies. They throw until their modules have initialized,
// which is the case from a plugin's init stage on. React Native loads each of its exports on first
// use, so read them when you need them, not up front.
(function () {
  const palace = globalThis.palace;
  if (palace.react) return;

  const logger = palace.createLogger('Palace');
  const { getModules, withProps } = palace.modules;

  const react = {};

  function library(name, filter) {
    let exports;
    getModules(filter, (found) => (exports = found), { max: 1 });
    Object.defineProperty(react, name, {
      enumerable: true,
      get() {
        if (!exports) throw new Error(`palace.react.${name} has not loaded yet. Use it from the init stage on.`);
        return exports;
      },
    });
  }

  library('React', withProps('useState', 'createElement'));
  library('ReactNative', withProps('AppRegistry', 'StyleSheet'));

  const runApplicationCallbacks = new Set();

  // React Native saves a reference to runApplication in RN$SurfaceRegistry while it loads
  // AppRegistry, so hook the function the moment its module has initialized, before that happens.
  getModules(
    withProps('runApplication', 'registerComponent'),
    (AppRegistry) => {
      palace.patcher.before(AppRegistry, 'runApplication', () => {
        runApplicationCallbacks.forEach((callback) => {
          try {
            callback();
          } catch (e) {
            logger.error(`onRunApplication callback failed: ${(e && e.stack) || e}`);
          }
        });
      });
      // The headless task the extension's BackgroundService runs while a plugin keeps the app
      // running (holdBackground). React Native pauses timers once the app leaves the
      // foreground unless such a task runs. It never ends by itself; the service finishes it.
      if (typeof AppRegistry.registerHeadlessTask === 'function') {
        AppRegistry.registerHeadlessTask('PalaceKeepRunning', () => () => new Promise(() => {}));
      }
    },
    { max: 1 },
  );

  /** Calls back each time React Native starts rendering an app surface, before it renders. */
  react.onRunApplication = function (callback) {
    runApplicationCallbacks.add(callback);
    return () => runApplicationCallbacks.delete(callback);
  };

  function isComponent(value) {
    return typeof value === 'function' || (value != null && typeof value === 'object' && value.$$typeof !== undefined);
  }

  /**
   * Replaces the component that Crack exports as `name`, in every module that defines it, now or
   * when the module initializes. `wrap` gets the original and returns its replacement, which can
   * render the original. Crack reads a component from its module each time it renders one, so the
   * replacement shows wherever the original would have, with the same props.
   */
  react.wrapComponent = function (name, wrap) {
    const restores = [];

    // Only the defining module holds the component as a plain value. Re-exports are getters that
    // read from it, so they follow along.
    function definesComponent(exports) {
      const descriptor = Object.getOwnPropertyDescriptor(exports, name);
      return !!descriptor && isComponent(descriptor.value);
    }
    definesComponent.needs = name;

    const stop = getModules(definesComponent, (exports, id) => {
      const descriptor = Object.getOwnPropertyDescriptor(exports, name);
      const Replacement = wrap(descriptor.value);
      Object.defineProperty(exports, name, Object.assign({}, descriptor, { value: Replacement }));
      logger.log(`Replaced component ${name} of module ${id}`);
      restores.push(() => {
        if (exports[name] === Replacement) Object.defineProperty(exports, name, descriptor);
      });
    });

    return () => {
      stop();
      restores.forEach((restore) => restore());
    };
  };

  /** Replaces the component that Crack exports as `name` with one that does not need the original. */
  react.replaceComponent = function (name, Replacement) {
    return react.wrapComponent(name, () => Replacement);
  };

  palace.react = react;
})();
