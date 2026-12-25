// Tests for the Palace runtime. Run with: node --test patches/src/test/js
// The plugins' tests are in crack/plugins, next to each plugin.
//
// Each test boots Palace the way the extension does: the palace files in name order, then plugins,
// then a bundle whose Metro prelude assigns __d and __r.
import assert from 'node:assert/strict';
import { readdirSync, readFileSync } from 'node:fs';
import { test } from 'node:test';

const PALACE = new URL('../../main/palace/', import.meta.url);

function run(g, source) {
  // The scripts only reach the global object through `globalThis` and `palace`.
  new Function('globalThis', 'palace', source)(g, g.palace);
}

/** Boots Palace and the given plugin sources in a fresh global, then installs Metro. */
function boot(...plugins) {
  const g = { logs: [], native: {} };
  g.nativeLoggingHook = (message, level) => g.logs.push([level, message]);
  // What the extension's native library installs: an object with CrackBridge's methods. A test
  // answers every one of them with g.native.call, which gets the method's name and arguments and
  // answers what the method does: a value or a Promise, or it throws.
  g.__palaceNative = new Proxy({}, { get: (target, method) => (...args) => g.native.call(method, args) });

  readdirSync(PALACE)
    .sort()
    .forEach((name) => run(g, readFileSync(new URL(name, PALACE), 'utf8')));
  plugins.forEach((source) => run(g, source));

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

/** Defines a module that exports the given properties. */
function define(g, id, exports) {
  g.__d((global, require, importDefault, importAll, module) => Object.assign(module.exports, exports), id, []);
}

const errors = (g) => g.logs.filter(([level]) => level === 3).map(([, message]) => message);

test('metro reports each module when it is first required and when it has initialized', () => {
  const g = boot();
  const events = [];
  g.palace.metro.onModuleFirstRequired(1, (id) => events.push(`required ${id}`));
  g.palace.metro.onModuleInitialized(1, (exports, id) => events.push(`initialized ${id} ${exports.value}`));
  g.palace.metro.onAnyModuleInitialized((exports, id) => events.push(`any ${id}`));

  g.__d((global, require, importDefault, importAll, module) => {
    events.push('factory 1');
    module.exports = { value: require(2).value + 1 };
  }, 1, [2]);
  define(g, 2, { value: 41 });

  assert.deepEqual(events, [], 'defining a module does not run it');
  assert.equal(g.__r(1).value, 42);
  g.__r(1);
  assert.deepEqual(events, ['required 1', 'factory 1', 'any 2', 'any 1', 'initialized 1 42']);
  assert.deepEqual([...g.palace.metro.modules.keys()], [2, 1]);
});

test('metro leaves a module whose factory throws uninitialized, and survives a failing listener', () => {
  const g = boot();
  g.palace.metro.onAnyModuleInitialized(() => {
    throw new Error('listener bug');
  });
  g.__d(() => {
    throw new Error('factory bug');
  }, 1, []);
  define(g, 2, { ok: true });

  assert.throws(() => g.__r(1), /factory bug/);
  assert.equal(g.__r(2).ok, true);
  assert.deepEqual([...g.palace.metro.modules.keys()], [2]);
  assert.match(errors(g)[0], /Module 2 listener failed: Error: listener bug/);
});

test('a chunk runs when it is first required, once, and a second definition of its name is ignored', () => {
  const g = boot();
  const { chunks } = g.palace;
  let runs = 0;
  chunks.define('shared-1a.js', (require, module, exports) => {
    runs++;
    exports.value = 'first';
  });
  // The loader runs every script again when React Native loads another bundle.
  chunks.define('shared-1a.js', (require, module) => (module.exports = { value: 'second' }));
  // Defined after the chunk that requires it: the order of the files does not matter.
  chunks.define('user-2b.js', (require, module) => (module.exports = { shared: require('./shared-1a.js') }));
  assert.equal(runs, 0);
  assert.equal(chunks.has('./shared-1a.js'), true);

  assert.equal(chunks.require('./user-2b.js').shared.value, 'first');
  assert.equal(chunks.require('shared-1a.js'), chunks.require('./user-2b.js').shared);
  assert.equal(runs, 1);
  assert.throws(() => chunks.require('./missing.js'), /chunk missing\.js is not defined/);
});

test('chunks that require each other get the exports made so far, and a chunk that throws runs again', () => {
  const g = boot();
  const { chunks } = g.palace;
  chunks.define('a.js', (require, module, exports) => {
    exports.early = 'a';
    exports.fromB = require('./b.js').seen;
  });
  chunks.define('b.js', (require, module, exports) => (exports.seen = require('./a.js').early));
  assert.equal(chunks.require('./a.js').fromB, 'a');

  let attempts = 0;
  chunks.define('flaky.js', (require, module, exports) => {
    if (++attempts === 1) throw new Error('not yet');
    exports.ok = true;
  });
  assert.throws(() => chunks.require('./flaky.js'), /not yet/);
  assert.equal(chunks.require('./flaky.js').ok, true);
});

test('finders match exports and default exports, for initialized and future modules', () => {
  const g = boot();
  const { getModules, lookupModule, lookupModules, waitForModules, withName, withProps } = g.palace.modules;

  function Logger() {}
  define(g, 1, { open: 1, close: 1 });
  define(g, 2, { __esModule: true, default: Logger });
  define(g, 3, { open: 3 });
  define(g, 4, { open: 4 });
  g.__r(1);

  assert.deepEqual(lookupModule(withProps('open', 'close')), [g.__r(1), 1]);
  assert.deepEqual(lookupModule(withProps('missing')), []);
  assert.deepEqual(lookupModule(withName('Logger')), [], 'lookup does not initialize modules');

  const waited = [];
  waitForModules(withName('Logger'), (match, id) => waited.push([match, id]));
  const got = [];
  getModules(withProps('open'), (match, id) => got.push(id), { max: 2 });
  assert.deepEqual(got, [1], 'calls back at once for an initialized module');

  [2, 3, 4].forEach(g.__r);
  assert.deepEqual(waited, [[Logger, 2]]);
  assert.deepEqual(got, [1, 3], 'stops after max matches');
  assert.equal(lookupModules(withProps('open')).length, 3);
});

test('loadDependent runs the one uninitialized module with all the dependencies, and no other', () => {
  const g = boot();
  const { loadDependent, withName } = g.palace.modules;
  const ran = [];
  const component = (name, id, dependencies) =>
    g.__d((global, require, importDefault, importAll, module) => {
      ran.push(id);
      module.exports = { __esModule: true, default: { name } };
    }, id, dependencies);
  component('Loaded', 3, [1, 2]);
  component('Slider', 4, [9, 2, 1]);
  component('Partial', 5, [1, 9]);
  g.__r(3);

  assert.deepEqual(loadDependent([1, 9, 2], withName('Other')), [], 'the filter refuses what ran');
  component('Slider', 6, [1, 2]);
  assert.deepEqual(loadDependent([1, 2], withName('Slider')), [{ name: 'Slider' }, 6]);
  assert.deepEqual(ran, [3, 4, 6]);

  component('Slider', 7, [1, 2]);
  component('Slider', 8, [1, 2]);
  assert.deepEqual(loadDependent([1, 2], withName('Slider')), [], 'two could be meant');
  assert.deepEqual(ran, [3, 4, 6]);
});

test('loadByDependencies runs the one uninitialized module whose dependencies are accepted', () => {
  const g = boot();
  const { loadByDependencies, withProps } = g.palace.modules;
  const ran = [];
  const icons = (id, dependencies) =>
    g.__d((global, require, importDefault, importAll, module) => {
      ran.push(id);
      module.exports = { Icons: {} };
    }, id, dependencies);
  const pair = (dependencies) => dependencies.length === 2;
  icons(1, [8]);
  icons(2, [8, 9]);

  assert.deepEqual(loadByDependencies(pair, withProps('Icons')), [{ Icons: {} }, 2]);
  assert.deepEqual(loadByDependencies(pair, withProps('Icons')), [], 'it has run');
  icons(3, [8, 9]);
  icons(4, [9, 8]);
  assert.deepEqual(loadByDependencies(pair, withProps('Icons')), [], 'two could be meant');
  assert.deepEqual(ran, [2]);
});

test('finders never run getters or trust catch-all proxies', () => {
  const g = boot();
  const { getModules, withProps } = g.palace.modules;
  let getterRuns = 0;
  const lazy = { __esModule: true };
  ['Linking', 'default'].forEach((key) =>
    Object.defineProperty(lazy, key, { enumerable: true, get: () => ++getterRuns && { Linking: 1 } }),
  );

  g.__d((global, require, importDefault, importAll, module) => (module.exports = lazy), 1, []);
  g.__d((global, require, importDefault, importAll, module) => {
    module.exports = new Proxy({}, { has: () => true, get: () => 1 });
  }, 2, []);
  g.__d((global, require, importDefault, importAll, module) => (module.exports = 'a string'), 3, []);

  const found = [];
  getModules(withProps('Linking'), (match, id) => found.push(id));
  [1, 2, 3].forEach(g.__r);
  assert.deepEqual(found, [1]);
  assert.equal(getterRuns, 0);
});

test('patcher runs before, instead, and after hooks in order and restores the function', () => {
  const g = boot();
  const { after, before, instead } = g.palace.patcher;
  const calls = [];
  const original = function (a, b) {
    calls.push(`original ${a} ${b} ${this.name}`);
    return a + b;
  };
  const api = { name: 'api', add: original };

  const unpatch = [
    before(api, 'add', ([a, b]) => [a * 10, b]),
    before(api, 'add', (args) => void calls.push(`observed ${args}`)),
    instead(api, 'add', function (args, next) {
      calls.push(`older instead ${this.name}`);
      return next(...args) + 1;
    }),
    instead(api, 'add', (args, next) => next(args[0], args[1] + 1) * 2),
    after(api, 'add', (result) => void calls.push(`result ${result}`)),
    after(api, 'add', (result, args) => `${result} from ${args}`),
  ];

  assert.equal(api.add.length, 2, 'the stand-in reads like the original');
  // before: (1, 2) -> (10, 2). Newest instead: (10, 3), doubles what the older one returns, 13 + 1.
  assert.equal(api.add(1, 2), '28 from 10,2');
  assert.deepEqual(calls, ['observed 10,2', 'older instead api', 'original 10 3 api', 'result 28']);

  unpatch[3]();
  unpatch[3]();
  assert.equal(api.add(1, 2), '13 from 10,2', 'removing a hook twice removes it once');
  unpatch.forEach((remove) => remove());
  assert.equal(api.add, original);
});

test('patcher skips a before or after hook that throws, and hooks constructors and re-exports', () => {
  const g = boot();
  const { after, before, instead } = g.palace.patcher;

  const api = { double: (n) => n * 2 };
  before(api, 'double', () => {
    throw new Error('hook bug');
  });
  after(api, 'double', () => {
    throw new Error('hook bug');
  });
  assert.equal(api.double(2), 4);
  assert.equal(errors(g).length, 2);

  class Socket {
    constructor(url) {
      this.url = url;
    }
  }
  const net = { Socket };
  before(net, 'Socket', ([url]) => [`${url}?patched`]);
  const socket = new net.Socket('wss://example');
  assert.equal(socket.url, 'wss://example?patched');
  assert.ok(socket instanceof Socket);

  // Babel compiles `export { send } from './source'` to a getter.
  const source = { send: () => 'sent' };
  const barrel = {};
  Object.defineProperty(barrel, 'send', { enumerable: true, configurable: true, get: () => source.send });
  const unpatch = instead(barrel, 'send', () => 'blocked');
  assert.equal(barrel.send(), 'blocked');
  assert.equal(source.send(), 'sent');
  unpatch();
  source.send = () => 'updated';
  assert.equal(barrel.send(), 'updated', 'the re-export follows its source again');

  assert.throws(() => before({ value: 1 }, 'value', () => {}), /value is not a function/);
});

test('replaceComponent swaps function and memo components in the modules that define them', () => {
  const g = boot();
  const Original = () => 'original';
  const Memo = { $$typeof: Symbol.for('react.memo'), type: () => 'memo' };
  const Replacement = () => 'replacement';

  define(g, 1, { Screen: Original, title: 'kept' });
  g.__d((global, require, importDefault, importAll, module) => {
    Object.defineProperty(module.exports, 'Screen', { enumerable: true, get: () => require(1).Screen });
  }, 2, [1]);
  define(g, 3, { Screen: Memo });
  define(g, 4, { Screen: 'not a component' });
  g.__r(1);

  const restore = g.palace.react.replaceComponent('Screen', Replacement);
  [2, 3, 4].forEach(g.__r);
  assert.equal(g.__r(1).Screen, Replacement);
  assert.equal(g.__r(2).Screen, Replacement, 'a re-export follows its source');
  assert.equal(g.__r(3).Screen, Replacement);
  assert.equal(g.__r(4).Screen, 'not a component');
  assert.equal(g.__r(1).title, 'kept');

  restore();
  assert.equal(g.__r(1).Screen, Original);
  assert.equal(g.__r(3).Screen, Memo);
});

test('wrapComponent hands the original of each defining module to the wrapper', () => {
  const g = boot();
  const First = () => 'first';
  const Second = () => 'second';
  define(g, 1, { Row: First });
  define(g, 2, { Row: Second });
  g.__r(1);

  const restore = g.palace.react.wrapComponent('Row', (Original) => () => `wrapped ${Original()}`);
  g.__r(2);
  assert.equal(g.__r(1).Row(), 'wrapped first');
  assert.equal(g.__r(2).Row(), 'wrapped second');

  restore();
  assert.equal(g.__r(1).Row, First);
  assert.equal(g.__r(2).Row, Second);
});

/** Defines what Crack's bundle has around its entry module: React, and React Native's AppRegistry. */
function defineApp(g, { onEntry = () => {} } = {}) {
  const effects = [];
  define(g, 10, {
    Fragment: Symbol.for('react.fragment'),
    createElement: (type, props, ...children) => ({ type, props, children }),
    useState() {},
    useEffect: (effect) => effects.push(effect),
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
  return effects;
}

test('plugins run preInit, init, and start as Crack boots, in registration order', () => {
  const events = [];
  const g = boot();
  ['first', 'second'].forEach((id) => {
    const stage = (name) => (api) => events.push(`${api.plugin.id} ${name}`);
    g.palace.plugin({ id, preInit: stage('preInit'), init: stage('init'), start: stage('start') });
  });
  g.palace.plugin({ id: 'first', init: () => events.push('duplicate') });
  defineApp(g, { onEntry: () => events.push('entry module') });

  assert.deepEqual(events, [], 'nothing runs before Crack requires its entry module');
  g.__r(0);
  assert.deepEqual(events, [
    'first preInit',
    'second preInit',
    'entry module',
    'first init',
    'second init',
  ]);

  assert.equal(g.RN$SurfaceRegistry.renderSurface(), 'rendered');
  g.RN$SurfaceRegistry.renderSurface();
  assert.deepEqual(events.slice(5), ['first start', 'second start'], 'start runs once');

  g.palace.plugin({ id: 'late', preInit: () => events.push('late preInit'), start: () => events.push('late start') });
  assert.deepEqual(events.slice(7), ['late preInit', 'late start'], 'a late plugin catches up');
  assert.deepEqual(g.palace.plugins.list().map((plugin) => plugin.id), ['first', 'second', 'late']);
  assert.deepEqual(errors(g), []);
});

test('returned and registered cleanups share one stack and a failure does not interrupt teardown', () => {
  const events = [];
  const g = boot();
  g.palace.plugin({
    id: 'effects',
    preInit: () => () => events.push('preInit'),
    init({ onCleanup }) {
      onCleanup(() => events.push('registered'));
      return () => { throw new Error('undo failed'); };
    },
    start: () => () => events.push('start'),
    stop: () => events.push('stop'),
  });
  defineApp(g);
  g.__r(0);
  g.RN$SurfaceRegistry.renderSurface();
  assert.deepEqual(events, []);
  g.palace.plugins.stop('effects');
  g.palace.plugins.remove('effects');
  assert.deepEqual(events, ['stop', 'start', 'registered', 'preInit']);
  assert.match(errors(g)[0], /Cleanup failed: Error: undo failed/);
});

test('a stage that stops its own plugin cleans up late registrations and its return immediately', () => {
  const events = [];
  const g = boot();
  g.palace.plugin({
    id: 'self-stop',
    init({ onCleanup }) {
      g.palace.plugins.stop('self-stop');
      onCleanup(() => events.push('registered'));
      return () => events.push('returned');
    },
  });
  defineApp(g);
  g.__r(0);
  assert.deepEqual(events, ['registered', 'returned']);
});

test('a plugin whose stage throws is stopped: cleanups run newest first and later stages are skipped', () => {
  const events = [];
  const g = boot();
  g.palace.plugins.configure('fragile', { early: 1 });
  g.palace.plugin({
    id: 'fragile',
    preInit({ onCleanup }) {
      onCleanup(() => events.push('cleanup 1'));
      return () => events.push('cleanup 2');
    },
    init({ onCleanup, options }) {
      events.push(`options ${JSON.stringify(options)}`);
      onCleanup(() => events.push('cleanup 3'));
      throw new Error('init bug');
    },
    start: () => events.push('start'),
    stop: () => events.push('stop'),
  });
  g.palace.plugins.configure('fragile', { late: 2 });
  g.palace.plugin({ id: 'healthy', start: () => events.push('healthy start') });
  defineApp(g);

  g.__r(0);
  g.RN$SurfaceRegistry.renderSurface();
  assert.deepEqual(events, ['options {"early":1,"late":2}', 'stop', 'cleanup 3', 'cleanup 2', 'cleanup 1', 'healthy start']);
  assert.match(errors(g)[0], /^\[Palace:fragile\] init failed: Error: init bug/);
  assert.deepEqual(g.palace.plugins.list(), [
    { stopped: true, id: 'fragile', name: 'fragile' },
    { stopped: false, id: 'healthy', name: 'healthy' },
  ]);
});

test('a plugin gets what another exposes, whichever registered first, until that one stops', () => {
  const events = [];
  const g = boot();
  // The user registers first, so its init is the one Crack's boot reaches first.
  g.palace.plugin({
    id: 'user',
    preInit: () => events.push(`preInit sees ${g.palace.plugins.use('provider')}`),
    init: () => events.push(`init sees ${g.palace.plugins.use('provider').greet()}`),
  });
  g.palace.plugin({
    id: 'provider',
    init({ expose }) {
      events.push('provider init');
      // Asking for the plugin that is waiting on this one runs nothing twice.
      events.push(`provider sees ${g.palace.plugins.use('user')}`);
      expose({ greet: () => 'hello' });
    },
  });
  defineApp(g);
  g.__r(0);
  assert.deepEqual(events, ['preInit sees undefined', 'provider init', 'provider sees undefined', 'init sees hello']);
  assert.equal(g.palace.plugins.use('nobody'), undefined);

  g.palace.plugins.stop('provider');
  assert.equal(g.palace.plugins.use('provider'), undefined, 'a stopped plugin offers nothing');
  assert.deepEqual(errors(g), []);
});

test('a removed plugin is stopped and forgotten, so its ID can register again and catches up', () => {
  const events = [];
  const g = boot();
  let lateCleanup;
  g.palace.plugin({
    id: 'guest',
    init({ onCleanup }) {
      lateCleanup = onCleanup;
      return () => events.push('v1 cleaned up');
    },
    start: () => events.push('v1 start'),
  });
  defineApp(g);
  g.__r(0);
  g.RN$SurfaceRegistry.renderSurface();
  assert.deepEqual(events, ['v1 start']);

  // Stopping alone keeps the ID taken: the loader may run every script again.
  g.palace.plugins.stop('guest');
  g.palace.plugin({ id: 'guest', init: () => events.push('ignored') });
  assert.deepEqual(events, ['v1 start', 'v1 cleaned up']);
  lateCleanup(() => events.push('late 1'));
  lateCleanup(() => events.push('late 2'));
  assert.deepEqual(events, ['v1 start', 'v1 cleaned up', 'late 1', 'late 2'], 'a stopped plugin\'s late cleanups run at once');

  g.palace.plugins.remove('guest');
  assert.deepEqual(g.palace.plugins.list(), []);
  g.palace.plugin({ id: 'guest', name: 'v2', init: () => events.push('v2 init'), start: () => events.push('v2 start') });
  assert.deepEqual(events.slice(4), ['v2 init', 'v2 start'], 'the new one runs the stages Crack has reached');
  assert.deepEqual(g.palace.plugins.list(), [{ stopped: false, id: 'guest', name: 'v2' }]);

  g.palace.plugins.remove('nobody');
  assert.deepEqual(errors(g), []);
});

test('palace.native is the bridge the native library installed, and throws without one', async () => {
  const g = boot();
  g.native.call = (method, args) => (method === 'info' ? { name: 'CrackInject' } : Promise.resolve([method, args]));

  assert.deepEqual(g.palace.native.info(), { name: 'CrackInject' });
  assert.deepEqual(await g.palace.native.readFile('a.txt'), ['readFile', ['a.txt']]);
  assert.equal(g.palace.native, g.__palaceNative);

  const bare = {};
  bare.nativeLoggingHook = () => {};
  run(bare, readFileSync(new URL('00-native.js', PALACE), 'utf8'));
  assert.throws(() => bare.palace.native.info(), /not installed/);
});

test('a plugin\'s database calls reach Java one at a time, in order, with the plugin\'s ID', async () => {
  const g = boot();
  const received = [];
  const pending = [];
  g.native.call = (method, args) => {
    received.push([method, ...args]);
    // Java answers when the test says, as a slow statement would.
    return new Promise((resolve, reject) => pending.push({ resolve, reject }));
  };
  run(g, `palace.plugin({ id: 'notes', preInit: (api) => { globalThis.db = api.db; } });`);
  g.palace.metro.onModuleFirstRequired(0, () => {});
  g.__d(() => {}, 0, []);
  g.__r(0);
  const db = g.db;

  const first = db.execute('INSERT INTO notes (text) VALUES (?)', ['a']);
  const second = db.query('SELECT text FROM notes WHERE text IS NOT ?', [undefined]);
  const third = db.transaction(['DELETE FROM notes', ['INSERT INTO notes (text, extra) VALUES (?, ?)', ['b', undefined]]]);
  const settle = () => new Promise((resolve) => setTimeout(resolve, 0));
  await settle();
  assert.deepEqual(received, [['dbExecute', 'notes', [{ sql: 'INSERT INTO notes (text) VALUES (?)', args: ['a'] }], 0]], 'the query waits for the insert');

  pending.shift().reject(new Error('disk I/O error'));
  await assert.rejects(first, /disk I\/O error/);
  await settle();
  assert.deepEqual(received[1], ['dbQuery', 'notes', 'SELECT text FROM notes WHERE text IS NOT ?', [null], 0], 'a failed call does not hold up the next');
  pending.shift().resolve({ columns: ['id', 'text'], rows: [[1, 'a'], [2, null]] });
  assert.deepEqual(await second, [{ id: 1, text: 'a' }, { id: 2, text: null }], 'rows become objects by column name');
  await settle();
  assert.deepEqual(received[2], ['dbExecute', 'notes', [{ sql: 'DELETE FROM notes', args: [] }, { sql: 'INSERT INTO notes (text, extra) VALUES (?, ?)', args: ['b', null] }], 0]);
  pending.shift().resolve(2);
  assert.equal(await third, undefined);
});

test('a plugin\'s transaction holds its other database calls until it commits, and rolls back when its work fails', async () => {
  const g = boot();
  const received = [];
  g.native.call = async (method, args) => {
    received.push([method, ...args.slice(1)]);
    return method === 'dbQuery' ? { columns: ['n'], rows: [[2]] } : method === 'dbBegin' ? 7 : undefined;
  };
  run(g, `palace.plugin({ id: 'notes', preInit: (api) => { globalThis.db = api.db; } });`);
  g.__d(() => {}, 0, []);
  g.__r(0);
  const { db } = g;
  const settle = () => new Promise((resolve) => setTimeout(resolve, 0));

  let release;
  const committed = db.transaction((tx) =>
    tx.values('SELECT n').then(([[n]]) => {
      // Not awaited: the commit still waits for it.
      tx.execute('INSERT INTO notes VALUES (?)', [n + 1]);
      return new Promise((resolve) => (release = () => resolve('done')));
    }),
  );
  const outside = db.execute('DELETE FROM notes');
  await settle();
  assert.deepEqual(received, [['dbBegin'], ['dbQuery', 'SELECT n', [], 7], ['dbExecute', [{ sql: 'INSERT INTO notes VALUES (?)', args: [3] }], 7]], 'calls through tx carry its number, and the call outside waits');
  release();
  assert.equal(await committed, 'done');
  await outside;
  assert.deepEqual(received.slice(3), [['dbCommit', 7], ['dbExecute', [{ sql: 'DELETE FROM notes', args: [] }], 0]]);

  received.length = 0;
  await assert.rejects(db.transaction((tx) => tx.execute('UPDATE notes SET n = 0').then(() => Promise.reject(new Error('changed my mind')))), /changed my mind/);
  assert.deepEqual(received.map(([method]) => method), ['dbBegin', 'dbExecute', 'dbRollback']);

  let kept;
  await assert.rejects(db.transaction((tx) => ((kept = tx), tx.transaction(() => Promise.resolve()))), /Transactions do not nest/);
  await assert.rejects(kept.query('SELECT 1'), /The transaction has ended/, 'tx is closed once the transaction ends');
});

test('a plugin that registers again, and another script through palace.plugins.database, share its queue, so their calls wait for its open transaction', async () => {
  const g = boot();
  const received = [];
  g.native.call = async (method, args) => {
    received.push([method, ...args]);
    return method === 'dbBegin' ? 1 : method === 'dbQuery' ? { columns: [], rows: [] } : undefined;
  };
  const register = `palace.plugin({ id: 'notes', preInit: (api) => { globalThis.dbs = (globalThis.dbs || []).concat([api.db]); } });`;
  run(g, register);
  g.__d(() => {}, 0, []);
  g.__r(0);
  const settle = () => new Promise((resolve) => setTimeout(resolve, 0));

  let release;
  const committed = g.dbs[0].transaction((tx) => tx.execute('DELETE FROM notes').then(() => new Promise((resolve) => (release = resolve))));
  await settle();
  g.palace.plugins.remove('notes');
  run(g, register);
  const replaced = g.dbs[1].query('SELECT 1');
  const seeded = g.palace.plugins.database('notes').execute('INSERT INTO notes VALUES (1)');
  await settle();
  assert.deepEqual(received.map(([method]) => method), ['dbBegin', 'dbExecute'], 'the new registration and the other script wait');
  release();
  await committed;
  await Promise.all([replaced, seeded]);
  assert.deepEqual(received.slice(2).map(([method, id]) => [method, id]), [['dbCommit', 'notes'], ['dbQuery', 'notes'], ['dbExecute', 'notes']]);
});
