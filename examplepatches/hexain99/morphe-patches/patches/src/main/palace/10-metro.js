// palace.metro: events for Crack's Metro modules.
//
// Crack's bundle is thousands of Metro modules, each registered with __d(factory, id, dependencies)
// and run the first time something requires it. Palace wraps __d, so it sees every factory run.
// Metro's own require stays in place, with its error handling and segment loading.
//
//   palace.metro.onModuleFirstRequired(0, () => {})             // right before module 0's factory
//   palace.metro.onModuleInitialized(0, (exports) => {})        // right after it returns
//   palace.metro.onAnyModuleInitialized((exports, id) => {})
//   palace.metro.modules                                        // Map of id -> exports, initialized modules only
//   palace.metro.dependencies                                   // Map of id -> the IDs it requires, every module
//
// Each on* function returns a function that unsubscribes. None of them fire for a module that
// already initialized; read palace.metro.modules for those.
(function () {
  const g = globalThis;
  const palace = g.palace;
  if (palace.metro) return;

  const logger = palace.createLogger('Palace');

  /** Listeners for one module ID, which fire once, and listeners for every module. */
  function createEvent() {
    const byId = new Map();
    const any = new Set();

    function call(callback, exports, id) {
      try {
        callback(exports, id);
      } catch (e) {
        logger.error(`Module ${id} listener failed: ${(e && e.stack) || e}`);
      }
    }

    return {
      on(id, callback) {
        let callbacks = byId.get(id);
        if (!callbacks) byId.set(id, (callbacks = new Set()));
        callbacks.add(callback);
        return () => callbacks.delete(callback);
      },
      onAny(callback) {
        any.add(callback);
        return () => any.delete(callback);
      },
      emit(id, exports) {
        any.forEach((callback) => call(callback, exports, id));
        const callbacks = byId.get(id);
        if (!callbacks) return;
        byId.delete(id);
        callbacks.forEach((callback) => call(callback, exports, id));
      },
    };
  }

  const modules = new Map();
  const dependencies = new Map();
  const firstRequired = createEvent();
  const initialized = createEvent();

  function wrapDefine(define) {
    return function (factory, id, dependencyMap) {
      if (typeof factory !== 'function') return define.apply(this, arguments);
      dependencies.set(id, dependencyMap);

      const args = Array.prototype.slice.call(arguments);
      // Metro calls factory(global, require, importDefault, importAll, module, exports, dependencyMap).
      args[0] = function (global, require, importDefault, importAll, module) {
        firstRequired.emit(id, undefined);
        // A factory that throws stays uninitialized here; Metro reports the error.
        const result = factory.apply(this, arguments);
        modules.set(id, module.exports);
        initialized.emit(id, module.exports);
        return result;
      };
      return define.apply(this, args);
    };
  }

  // Metro's prelude, the first code in Crack's bundle, assigns globalThis.__d.
  let define;
  Object.defineProperty(g, '__d', {
    configurable: true,
    enumerable: true,
    get: () => define,
    set: (value) => {
      define = typeof value === 'function' ? wrapDefine(value) : value;
    },
  });

  palace.metro = {
    modules,
    dependencies,
    onModuleFirstRequired: (id, callback) => firstRequired.on(id, () => callback(id)),
    onModuleInitialized: (id, callback) => initialized.on(id, callback),
    onAnyModuleInitialized: (callback) => initialized.onAny(callback),
  };
})();
