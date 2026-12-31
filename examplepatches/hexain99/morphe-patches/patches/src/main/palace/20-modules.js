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
// Crack loads thousands of modules, so finders keep an index of them by the names of their exports. A
// filter with a property `needs`, a name that everything it matches has, is only asked about the
// modules with that name; any other filter is asked about every module. withProps sets it. Set it on
// a filter of your own:
//
//   const definesFoo = (exports) => typeof exports.foo === 'function';
//   definesFoo.needs = 'foo';
//
// The index holds the names a module had when it initialized.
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

  /** A module's default export when it is a plain value. A getter is not read: it may require another module. */
  function plainDefault(exports) {
    const descriptor = exports.__esModule ? Object.getOwnPropertyDescriptor(exports, 'default') : undefined;
    return descriptor && descriptor.value;
  }

  /** Returns what the filter matched in a module: its exports, its default export, or undefined. */
  function match(filter, exports, id) {
    try {
      if (!searchable(exports)) return undefined;
      if (filter(exports, id)) return exports;

      const value = plainDefault(exports);
      if (searchable(value) && filter(value, id)) return value;
    } catch (e) {
      logger.error(`Filter failed on module ${id}: ${(e && e.stack) || e}`);
    }
    return undefined;
  }

  /** The IDs of the initialized modules whose exports, or default export, have a name, as an array by name. */
  const idsByName = new Map();
  /** What waits for modules, by the name its filter needs, or by undefined. */
  const waitersByName = new Map();
  let waitersMade = 0;

  /** The name the filter needs, or undefined when it needs none or one that every function has. */
  function neededName(filter) {
    const name = filter.needs;
    return typeof name === 'string' && !(name in Function.prototype) ? name : undefined;
  }

  /**
   * Adds a module to the index under every name `value`, its exports or default export, has, own or
   * inherited, but those every function has. Puts what waits for one of the names in `due`. It runs
   * for every module Crack loads, so it allocates little.
   */
  function index(value, id, due) {
    if (!searchable(value)) return;
    let object = value;
    while (object && object !== Object.prototype && object !== Function.prototype) {
      const names = Object.getOwnPropertyNames(object);
      for (let i = 0; i < names.length; i++) {
        const ids = idsByName.get(names[i]);
        // The exports and the default export may share a name.
        if (ids && ids[ids.length - 1] === id) continue;
        if (ids) ids.push(id);
        else idsByName.set(names[i], [id]);
        const waiters = waitersByName.get(names[i]);
        if (waiters) waiters.forEach((waiter) => due.push(waiter));
      }
      object = Object.getPrototypeOf(object);
    }
  }

  metro.onAnyModuleInitialized((exports, id) => {
    const due = Array.from(waitersByName.get(undefined) || []);
    try {
      index(exports, id, due);
      if (searchable(exports)) index(plainDefault(exports), id, due);
    } catch (e) {
      logger.error(`Reading the exports of module ${id} failed: ${(e && e.stack) || e}`);
    }

    // In the order they started waiting, whatever name each waits for.
    if (due.length > 1) due.sort((a, b) => a.order - b.order);
    due.forEach((waiter) => {
      if (waiter.stopped) return;
      const matched = match(waiter.filter, exports, id);
      if (matched === undefined) return;
      try {
        waiter.callback(matched, id);
      } catch (e) {
        logger.error(`waitForModules callback failed on module ${id}: ${(e && e.stack) || e}`);
      }
    });
  });

  /** The IDs of the initialized modules the filter may match, in the order they initialized. */
  function candidates(filter) {
    const name = neededName(filter);
    if (name === undefined) return Array.from(metro.modules.keys());
    // A module is there twice when Crack's bundle loaded again into this runtime.
    return Array.from(new Set(idsByName.get(name)));
  }

  /** Every initialized module the filter matches, as [match, id] pairs. */
  function lookupModules(filter) {
    const found = [];
    candidates(filter).forEach((id) => {
      const matched = match(filter, metro.modules.get(id), id);
      if (matched !== undefined) found.push([matched, id]);
    });
    return found;
  }

  /** The first initialized module the filter matches, as [match, id], or [] when there is none. */
  function lookupModule(filter) {
    for (const id of candidates(filter)) {
      const matched = match(filter, metro.modules.get(id), id);
      if (matched !== undefined) return [matched, id];
    }
    return [];
  }

  /** Calls back for each module that initializes from now on and matches the filter. */
  function waitForModules(filter, callback) {
    const name = neededName(filter);
    const waiter = { filter, callback, order: waitersMade++, stopped: false };
    if (!waitersByName.has(name)) waitersByName.set(name, new Set());
    waitersByName.get(name).add(waiter);
    return () => {
      waiter.stopped = true;
      waitersByName.get(name).delete(waiter);
    };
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
      const filter = (exports) => props.every((prop) => prop in exports);
      filter.needs = props[0];
      return filter;
    },

    /** Matches an export whose own name is `name`, such as a function or a class. */
    withName(name) {
      return (exports) => exports.name === name;
    },
  };
})();
