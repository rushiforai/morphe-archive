// palace.modules: finds Crack's modules by what they export.
//
// Module IDs change with every Crack build, but export names do not, so plugins find modules with
// filters. A filter is a function (exports, id) => boolean. Finders try it on a module's exports and
// then on its default export, and hand back whichever matched.
//
//   const { getModules, lookupModule, waitForModules, withProps, withName } = palace.modules;
//
//   const [exports, id] = lookupModule(withProps('useIapStore'));    // initialized modules only
//   waitForModules(withName('Logger'), (Logger, id) => {});          // modules that initialize later
//   getModules(withProps('IapSheet'), (exports, id) => {});          // both
//   const [StepSlider] = loadDependent([thumbId, trackId], withName('StepSlider'));   // runs a module
//
//   const [exports] = loadByDependencies((ids) => ids.length === 2, withProps('Icons'));   // runs a module
//
// No finder runs a module's factory: forcing a module to initialize early can break Crack. Only
// loadDependent and loadByDependencies do, for a module whose own code, and that of any dependency
// Crack has not loaded, is known to do nothing but define its exports.
// waitForModules and getModules return a function that stops them.
(function () {
  const palace = globalThis.palace;
  if (palace.modules) return;

  const logger = palace.createLogger('Palace');
  const metro = palace.metro;

  const CATCH_ALL = Symbol('palace.catchAll');

  function searchable(value) {
    if (value == null || (typeof value !== 'object' && typeof value !== 'function')) return false;
    // A proxy that claims to have every property would match every filter.
    return !(CATCH_ALL in value);
  }

  /** Returns what the filter matched in a module: its exports, its default export, or undefined. */
  function match(filter, exports, id) {
    try {
      if (!searchable(exports)) return undefined;
      if (filter(exports, id)) return exports;

      // Read a default export only when it is a plain value. A getter may require another module.
      const descriptor = exports.__esModule ? Object.getOwnPropertyDescriptor(exports, 'default') : undefined;
      if (descriptor && searchable(descriptor.value) && filter(descriptor.value, id)) return descriptor.value;
    } catch (e) {
      logger.error(`Filter failed on module ${id}: ${(e && e.stack) || e}`);
    }
    return undefined;
  }

  /** Every initialized module the filter matches, as [match, id] pairs. */
  function lookupModules(filter) {
    const found = [];
    metro.modules.forEach((exports, id) => {
      const matched = match(filter, exports, id);
      if (matched !== undefined) found.push([matched, id]);
    });
    return found;
  }

  /** The first initialized module the filter matches, as [match, id], or [] when there is none. */
  function lookupModule(filter) {
    // A Map cannot stop a forEach early, and for...of keeps this file free of loop closures.
    for (const entry of metro.modules) {
      const matched = match(filter, entry[1], entry[0]);
      if (matched !== undefined) return [matched, entry[0]];
    }
    return [];
  }

  /** Calls back for each module that initializes from now on and matches the filter. */
  function waitForModules(filter, callback) {
    return metro.onAnyModuleInitialized((exports, id) => {
      const matched = match(filter, exports, id);
      if (matched !== undefined) callback(matched, id);
    });
  }

  /**
   * Calls back for each matching module: at once for those already initialized, and later for the
   * rest as they initialize. Stops by itself after options.max matches.
   */
  function getModules(filter, callback, options) {
    let remaining = (options && options.max) || Infinity;
    let stop = () => {};

    function deliver(matched, id) {
      if (remaining <= 0) return;
      if (--remaining === 0) stop();
      try {
        callback(matched, id);
      } catch (e) {
        logger.error(`getModules callback failed on module ${id}: ${(e && e.stack) || e}`);
      }
    }

    lookupModules(filter).forEach((found) => deliver(found[0], found[1]));
    if (remaining > 0) stop = waitForModules(filter, deliver);
    return () => {
      remaining = 0;
      stop();
    };
  }

  /**
   * Runs the one uninitialized module whose dependencies, a list of module IDs, `test` accepts, and
   * returns it as [match, id] if the filter matches it. An uninitialized module has no exports to
   * find it by, but what it depends on tells it apart. Returns [], and runs nothing, when `test`
   * accepts none or several.
   */
  function loadByDependencies(test, filter) {
    const found = [];
    metro.dependencies.forEach((dependencies, id) => {
      if (metro.modules.has(id) || !Array.isArray(dependencies)) return;
      if (test(dependencies)) found.push(id);
    });
    if (found.length !== 1) return [];
    const matched = match(filter, globalThis.__r(found[0]), found[0]);
    return matched === undefined ? [] : [matched, found[0]];
  }

  /** Runs the one uninitialized module that depends on every module in `ids`, as loadByDependencies does. */
  function loadDependent(ids, filter) {
    return loadByDependencies((dependencies) => ids.every((id) => dependencies.includes(id)), filter);
  }

  palace.modules = {
    lookupModule,
    lookupModules,
    waitForModules,
    getModules,
    loadByDependencies,
    loadDependent,

    /** Matches exports that have all of the given properties. Does not run getters. */
    withProps(...props) {
      return (exports) => props.every((prop) => prop in exports);
    },

    /** Matches an export whose own name is `name`, such as a function or a class. */
    withName(name) {
      return (exports) => exports.name === name;
    },
  };
})();
