// palace.chunks: modules that several scripts share, each a file of its own.
//
// A plugin built with others is split: the code it shares with them, such as a library, is built
// once into chunks, and the plugin's own script requires them. A chunk is a script that only
// registers a factory, a CommonJS module body. The loader runs every chunk before the plugins.
//
//   palace.chunks.define('drizzle-1x2y3z.js', function (require, module, exports) {
//     exports.eq = function (a, b) { ... };
//   });
//   const { eq } = palace.chunks.require('./drizzle-1x2y3z.js');
//
// A factory runs the first time its chunk is required, so a chunk no plugin requires costs only
// its loading, and the order the chunk files run in does not matter. The `require` a factory gets
// is palace.chunks.require. Names are file names in one flat namespace; a leading "./" is ignored.
// A chunk's name carries a hash of its content, so two files of one name hold the same code.
//
// As in Node.js, a chunk required again while its factory still runs, through a cycle of chunks,
// gets the exports it has made so far. A chunk whose factory throws is forgotten and runs again on
// the next require.
(function () {
  const palace = globalThis.palace;
  if (palace.chunks) return;

  const factories = new Map();
  /** The modules of the chunks whose factories ran or are running, by name. */
  const modules = new Map();

  function nameOf(specifier) {
    const name = String(specifier);
    return name.slice(0, 2) === './' ? name.slice(2) : name;
  }

  function require(specifier) {
    const name = nameOf(specifier);
    const loaded = modules.get(name);
    if (loaded) return loaded.exports;
    const factory = factories.get(name);
    if (!factory) throw new Error(`palace.chunks: chunk ${name} is not defined`);

    const module = { exports: {} };
    modules.set(name, module);
    try {
      factory(require, module, module.exports);
    } catch (e) {
      modules.delete(name);
      throw e;
    }
    return module.exports;
  }

  palace.chunks = {
    /** Registers a chunk. The loader runs every script again for another bundle, so the first one stays. */
    define(name, factory) {
      if (typeof factory !== 'function') throw new TypeError('palace.chunks.define: a chunk needs a factory');
      const key = nameOf(name);
      if (!factories.has(key)) factories.set(key, factory);
    },
    require,
    /** Whether a chunk of that name is defined. */
    has: (name) => factories.has(nameOf(name)),
  };
})();
