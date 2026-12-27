// A fake Metro and app to run the Palace runtime in, for its own tests and the plugins'.
import { readdirSync, readFileSync } from 'node:fs';

export const PALACE = new URL('../../main/palace/', import.meta.url);

export function run(g, source) {
  // The scripts only reach the global object through `globalThis` and `palace`. A vm context would
  // give their arrays and objects another realm's prototypes, which assert.deepEqual tells apart.
  new Function('globalThis', 'palace', source)(g, g.palace);
}

/**
 * Runs Palace and the given plugin sources in the global `g` with `run`, then installs Metro.
 * @param {any} g
 * @param {(source: string) => void} run
 * @param {string[]} plugins
 */
export function bootIn(g, run, plugins) {
  readdirSync(PALACE)
    .sort()
    .forEach((name) => run(readFileSync(new URL(name, PALACE), 'utf8')));
  plugins.forEach((source) => run(source));

  // What Metro's prelude does at the top of a bundle.
  const modules = new Map();
  g.__r = (id) => {
    const module = modules.get(id);
    if (!module) throw new Error(`Requiring unknown module ${id}`);
    if (!module.initialized) {
      module.initialized = true;
      module.public.id = id;
      module.factory(g, g.__r, null, null, module.public, module.public.exports, module.dependencyMap);
    }
    return module.public.exports;
  };
  g.__d = (factory, id, dependencyMap) => {
    if (!modules.has(id)) modules.set(id, { factory, dependencyMap, initialized: false, public: { exports: {} } });
  };
  return g;
}

/**
 * Defines a module that exports the given properties.
 * @param {any} g
 * @param {number} id
 * @param {Record<string, any>} exports
 */
export function define(g, id, exports) {
  g.__d((global, require, importDefault, importAll, module) => Object.assign(module.exports, exports), id, []);
}

/** What Palace and the plugins logged as errors. @returns {string[]} */
export const errors = (g) => g.logs.filter(([level]) => level === 3).map(([, message]) => message);

/** Defines what Crack's bundle has around its entry module: React (a fake), and React Native's AppRegistry. `onEntry` runs as the entry module. */
export function defineApp(g, { onEntry = (/** @type {(id: number) => any} */ require) => {} } = {}) {
  define(g, 10, {
    Fragment: Symbol.for('react.fragment'),
    createElement: (type, props, ...children) => ({ type, props, children }),
    useState() {},
    useSyncExternalStore: (subscribe, getSnapshot) => getSnapshot(),
  });
  define(g, 11, { registerComponent() {}, runApplication: () => 'rendered' });
  // React Native saves runApplication when its AppRegistry module loads, and native code calls that copy.
  g.__d((global, require, importDefault, importAll, module) => {
    module.exports.AppRegistry = require(11);
    global.RN$SurfaceRegistry = { renderSurface: require(11).runApplication };
  }, 12, [11]);
  g.__d((global, require, importDefault, importAll, module) => {
    [10, 12].forEach(require);
    onEntry(require);
  }, 0, [10, 12]);
}
