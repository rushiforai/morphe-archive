// Builds the Palace plugins into Hermes bytecode that Crack's Hermes runs. A plugin is a directory
// here with a src/index.ts or src/index.tsx; its directory name is its ID, and it builds to <id>.hbc.
//
//   node build.mjs                    every plugin, into dist/, each next to <id>.js: the
//                                     JavaScript it was compiled from. What several plugins use is
//                                     built once, into dist/chunks/, and <id>.chunks lists the
//                                     chunks a plugin requires
//   node build.mjs <id>...            only these plugins, each alone as one file that requires no
//                                     chunks: for a plugin installed from a URL or given to a test
//                                     build as its bundle file
//   node build.mjs --out-dir <dir>    writes only the bytecode and chunk lists, there (the Gradle
//                                     build uses this)
//   node build.mjs --probe            also builds probe/hermes-probe.js, for checking a new Crack
//                                     or Hermes version
//   node build.mjs --palace <dir>     compiles the scripts of the Palace runtime in <dir>, in name
//                                     order, into one file, palace.hbc in dist/ or --out-dir,
//                                     instead of building every plugin (the Gradle build uses this)
//
// PALACE_LIBRARY_NOTICES names the licenses of the extensions' Java libraries, which the Gradle
// build writes, for the about plugin. PALACE_LICENSE names Palace's own license file, when it is
// not ../morphe-patches/LICENSE.
//
// Three steps, each needed by what Crack's Hermes does (see README.md, "Hermes"):
//
// 1. Babel gives each function marked 'worklet' its own source as a string, which Crack's UI thread
//    compiles and runs (see README.md, "Worklets"). Files without a worklet skip this step.
// 2. Rolldown bundles the sources and the npm packages they import, dropping unused code, compiles
//    each tempura template (.hbs) into the function that renders it, splits
//    what the plugins share into chunks (palace.chunks runs them), and lowers async functions,
//    async generators, and `for await`, which Hermes rejects. It does not lower a `class`, which
//    Hermes rejects too: SWC lowers the classes of every package (hermesPackages), and one in a
//    plugin's own code fails the next step.
// 3. hermesc compiles each script to bytecode with -block-scoping. Crack's Hermes compiles source
//    without that flag and then scopes `let` and `const` to the function, so closures made in a
//    loop all see the last value. A syntax problem fails the build here instead of showing up as
//    a plugin that does not load in the app. -g0 leaves out debug info, which cuts the bytecode
//    by about a quarter: stack traces give no source line or column.
import { execFileSync } from 'node:child_process';
import {
  existsSync,
  mkdirSync,
  mkdtempSync,
  readdirSync,
  readFileSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { basename, delimiter, dirname, extname, join, resolve, sep } from 'node:path';
import { fileURLToPath } from 'node:url';
import { transformAsync } from '@babel/core';
import blockScoping from '@babel/plugin-transform-block-scoping';
import { parseSync, transformSync } from '@swc/core';
import workletsPlugin from 'react-native-worklets/plugin/index.js';
import { build } from 'rolldown';
import { rolldown as tempura } from 'tempura/plugins';

const root = dirname(fileURLToPath(import.meta.url));

/** Where the package hermes-compiler, which package.json pins, keeps its compiler for each platform. */
const HERMESC_BINARIES = {
  linux: 'linux64-bin/hermesc',
  darwin: 'osx-bin/hermesc',
  win32: 'win64-bin/hermesc.exe',
};

/** The compiler of the hermes-compiler package for this machine, or undefined when it has none. */
function packagedHermesc() {
  // The package's Linux compiler is built for x64 only.
  const binary =
    process.platform === 'linux' && process.arch !== 'x64'
      ? undefined
      : HERMESC_BINARIES[process.platform];
  const file = binary && join(root, 'node_modules/hermes-compiler/hermesc', binary);
  return file && existsSync(file) ? file : undefined;
}

/**
 * Emits Hermes bytecode of the same version as Crack's bundle (96): the compiler HERMESC names, a
 * command on PATH or an absolute path, else the one of the hermes-compiler package, else `hermesc`
 * on PATH.
 */
const HERMESC = process.env.HERMESC || packagedHermesc() || 'hermesc';

/**
 * Palace's own license, which the about plugin shows first: the file PALACE_LICENSE names, which
 * the Gradle build sets from `palacePlugins.license`, else ../morphe-patches/LICENSE.
 */
const PALACE_LICENSE = process.env.PALACE_LICENSE || join(root, '../morphe-patches/LICENSE');

/**
 * The license file of a package directory: LICENSE, LICENSE.md, LICENCE.txt, and so on. A package
 * that publishes none, such as drizzle-orm, has its repository's in licenses/<package>.
 */
function licenseText(dir, what) {
  const name = readdirSync(dir).find((file) => /^licen[cs]e(\.(md|txt))?$/i.test(file));
  if (name) return readFileSync(join(dir, name), 'utf8').trim();
  const kept = join(root, 'licenses', what);
  if (existsSync(kept)) return readFileSync(kept, 'utf8').trim();
  throw new Error(`${what} has no LICENSE file in ${dir} or licenses/`);
}

/**
 * The license text of an extension library whose notice has no `text`: licenses/<name> first, for a
 * crate that publishes no license file or a Maven module, <group>:<artifact>, by its artifact, then
 * licenses/<SPDX ID>.
 */
function extensionLicenseText(library) {
  for (const key of [library.name, library.name?.split(':')[1], library.license]) {
    if (!key || key.includes('/') || key.includes('\\') || key.includes(':')) continue;
    const file = join(root, 'licenses', key);
    if (existsSync(file)) return readFileSync(file, 'utf8').trim();
  }
  throw new Error(
    `${library.name} ${library.version} has no license text in notices or licenses/ (checked ${library.name} and ${library.license})`,
  );
}

/**
 * The directory of the npm package the bundled module `id` comes from, or undefined for the plugins'
 * own code and `palace:notices`. Rolldown adds virtual modules of its own: its runtime, for
 * CommonJS interop, and its copy of @oxc-project/runtime's helpers for what it lowers, which
 * checkHelpers pins to the one in node_modules. Any other virtual module fails the build, since its
 * license is unknown.
 */
function packageDir(id) {
  if (id.startsWith(`\0${HELPERS.replace('/', '+')}@`)) return join(root, 'node_modules', HELPERS);
  if (id === '\0rolldown/runtime.js') return join(root, 'node_modules', 'rolldown');
  if (id.startsWith('\0')) {
    if (id === NOTICES_MODULE) return undefined;
    throw new Error(
      `Rolldown bundles the virtual module ${id.slice(1)}, whose license the about page cannot name`,
    );
  }
  const path = id.split(sep).join('/');
  const index = path.lastIndexOf('/node_modules/');
  if (index < 0) return undefined;
  const parts = path.slice(index + '/node_modules/'.length).split('/');
  return join(
    path.slice(0, index),
    'node_modules',
    ...parts.slice(0, parts[0].startsWith('@') ? 2 : 1),
  );
}

/**
 * The notices of the Master Icons drawings among the bundled modules `ids` of the package in `dir`.
 * A drawing adapted from another icon set keeps that set's license, which the package puts in a
 * comment at the top of the drawing's SVG files; one of Master's own has none. A notice covers a
 * drawing at every size and corner, so each is listed once, after the names of its drawings.
 */
function masterIconNotices(dir, ids) {
  const names = new Set(
    ids
      .map((id) => /\/dist\/data\/(?:.+\/)?([^/]+)\.js$/.exec(id.split(sep).join('/'))?.[1])
      .filter(Boolean),
  );
  const drawings = new Map();
  for (const name of [...names].sort()) {
    const svg = readFileSync(join(dir, 'icons/24/sharp', `${name}.svg`), 'utf8');
    const notice = /^<!--\n([\s\S]*?)\n-->/.exec(svg)?.[1].trim();
    if (notice) drawings.set(notice, [...(drawings.get(notice) ?? []), name]);
  }
  return [...drawings].map(([notice, of]) => `Artwork of ${of.join(', ')}:\n\n${notice}`);
}

/**
 * The npm packages whose code Rolldown rendered into `output`, its chunks, by name and version: a
 * package the plugins import, or one those pull in, such as p-retry's is-network-error, ships once it
 * leaves code in some chunk, and one whose modules tree shaking emptied ships nothing.
 */
function bundledPackages(output) {
  const dirs = new Map();
  for (const chunk of output) {
    for (const [id, module] of Object.entries(chunk.modules)) {
      const dir = module.renderedLength > 0 && packageDir(id);
      if (dir) dirs.set(dir, [...(dirs.get(dir) ?? []), id]);
    }
  }
  return [...dirs]
    .map(([dir, ids]) => {
      const meta = JSON.parse(readFileSync(join(dir, 'package.json'), 'utf8'));
      const url = typeof meta.repository === 'string' ? meta.repository : meta.repository?.url;
      const artwork = meta.name === '@master/icons' ? masterIconNotices(dir, ids) : [];
      const text = licenseText(dir, meta.name);
      return {
        name: meta.name,
        version: meta.version,
        // A package.json without a license leaves the first line of the text, such as "MIT License".
        license: meta.license ?? text.split('\n', 1)[0],
        url: url ? url.replace(/^git\+/, '').replace(/\.git$/, '') : '',
        text: [text, ...artwork].join('\n\n'),
      };
    })
    .sort(
      (a, b) =>
        a.name.localeCompare(b.name) ||
        a.version.localeCompare(b.version, undefined, { numeric: true }),
    );
}

/**
 * The open-source notices the about plugin shows: Palace and the patches, under the GPL in
 * PALACE_LICENSE, then every npm package Rolldown rendered code of into the bundle that
 * holds the about plugin (bundledPackages), then the Java, native, and Cargo libraries the Inject
 * extension packs. The Gradle build lists those extension libraries in the JSON files
 * PALACE_LIBRARY_NOTICES names, one per extension, separated as in PATH, each with its license text
 * or with its license's SPDX identifier (whose text is licenses/<name> or licenses/<identifier>). A
 * build without it, such as `node build.mjs` on its own, leaves them out.
 */
export function notices(output) {
  const packages = bundledPackages(output);
  const palace = {
    name: 'Palace',
    version: '',
    license: 'GPL-3.0',
    url: '',
    text: readFileSync(PALACE_LICENSE, 'utf8').trim(),
  };
  const files = (process.env.PALACE_LIBRARY_NOTICES || '').split(delimiter).filter(Boolean);
  const extension = files
    .flatMap((file) => JSON.parse(readFileSync(file, 'utf8')))
    .map((library) => ({
      ...library,
      text: library.text ? library.text.trim() : extensionLicenseText(library),
    }));
  return [palace, ...packages, ...extension];
}

/** Where the build writes the chunks the bytecode `outFile` requires, one file name a line. */
export const chunksFile = (outFile) =>
  join(dirname(outFile), `${basename(outFile, extname(outFile))}.chunks`);

/** Writes every BigInt literal under `node`, a node of SWC's syntax tree, as a BigInt("...") call. */
function bigIntCalls(node) {
  for (const [key, child] of Object.entries(node)) {
    if (!child || typeof child !== 'object') continue;
    if (child.type === 'BigIntLiteral') {
      const { span, raw } = child;
      const digits = raw.slice(0, -1).replaceAll('_', '');
      const argument = { type: 'StringLiteral', span, value: digits, raw: JSON.stringify(digits) };
      node[key] = {
        type: 'CallExpression',
        span,
        ctxt: 0,
        callee: { type: 'Identifier', span, ctxt: 0, value: 'BigInt', optional: false },
        arguments: [{ spread: null, expression: argument }],
        typeArguments: null,
      };
    } else bigIntCalls(child);
  }
}

/**
 * Moves the `entityKind` that SWC sets after each lowered Drizzle class in `code` into the pure
 * function call that makes the class, so Rolldown can drop the class when nothing uses it. Drizzle's
 * SQL module imports one function from its PostgreSQL columns, and with the assignment outside, that
 * import keeps every PostgreSQL column class.
 */
function pureEntityKinds(code) {
  return code.replace(
    /^( *return (\w+);\n\}\(\w*\);)\n(_define_property\(\2, entityKind, "\w+"\);)$/gm,
    '    $3\n$1',
  );
}

/**
 * Makes the code of every npm package what Hermes takes, whichever package it is, so a plugin
 * imports a package as it would anywhere:
 *
 * 1. SWC lowers each class to a function with its methods on the prototype, since Hermes rejects
 *    classes and Rolldown does not lower them. Its helpers for that are imports from @swc/helpers,
 *    which Rolldown bundles like any module, once for all packages.
 * 2. BigInt literals become BigInt("...") calls: Hermes has BigInt, but ES2016, which the bundle is
 *    lowered to, has no literals for it. SWC has no transform for this, so it is done on its syntax
 *    tree.
 *
 * Rolldown drops unused code afterwards: SWC marks a lowered class as free of side effects, though
 * not the static fields it sets after the class (see pureEntityKinds).
 * `resolve.alias` and `transform.define` in bundle() do the rest of what a package written for
 * Node.js needs.
 */
function hermesPackages() {
  return {
    name: 'palace-hermes-packages',
    transform(code, id) {
      if (!id.includes('/node_modules/') || !/\.[cm]?js$/.test(id)) return null;
      if (!/\bclass\b|\dn\b/.test(code)) return null;
      const program = parseSync(code, { syntax: 'ecmascript', isModule: 'unknown' });
      bigIntCalls(program);
      const lowered = transformSync(program, {
        filename: id,
        isModule: 'unknown',
        // Node 24 runs all of a package's other syntax, so only the class transforms run. Without the
        // ones for class members, lowering a class drops its fields. A lowered class is a function
        // in strict mode, which may not have default parameters, so those are lowered too.
        env: {
          targets: 'node 24',
          include: [
            'transform-parameters',
            'transform-class-properties',
            'transform-private-methods',
            'transform-private-property-in-object',
            'transform-class-static-block',
            'transform-classes',
          ],
        },
        jsc: { parser: { syntax: 'ecmascript' }, externalHelpers: true },
      }).code;
      return id.includes('/drizzle-orm/pg-core/') ? pureEntityKinds(lowered) : lowered;
    },
  };
}

/**
 * Makes the functions marked 'worklet', and the callbacks of gestures and Reanimated's hooks in the same
 * files, into worklets for the version of react-native-worklets that Crack ships. Each keeps its code as
 * a string, which Hermes compiles on the device without block scoping, so `let` and `const` are lowered
 * in that string. The environment is always production: any other puts this machine's paths in the code.
 */
function worklets() {
  return {
    name: 'palace-worklets',
    async transform(code, id) {
      if (id.includes('/node_modules/') || !/\.tsx?$/.test(id) || !/(['"])worklet\1;/.test(code)) {
        return null;
      }
      const result = await transformAsync(code, {
        filename: id,
        babelrc: false,
        configFile: false,
        envName: 'production',
        parserOpts: { plugins: id.endsWith('x') ? ['typescript', 'jsx'] : ['typescript'] },
        plugins: [[workletsPlugin, { extraPlugins: [blockScoping] }]],
      });
      return result.code;
    },
  };
}

/** The ID the module `palace:notices` has in the bundle, and the global that stands for its notices there. */
const NOTICES_MODULE = '\0palace:notices';
const NOTICES_GLOBAL = '__PALACE_NOTICES__';

/**
 * Gives plugins the module `palace:notices`. The packages it lists are known only once Rolldown has
 * rendered the bundle, so its code names a global until then, which the notices replace.
 */
function noticesModule() {
  return {
    name: 'palace-notices',
    resolveId: (source) => (source === 'palace:notices' ? NOTICES_MODULE : null),
    load: (id) => (id === NOTICES_MODULE ? `export const NOTICES = ${NOTICES_GLOBAL};` : null),
    generateBundle(_options, output) {
      const chunks = Object.values(output).filter((file) => file.type === 'chunk');
      for (const chunk of chunks) {
        if (chunk.code.includes(NOTICES_GLOBAL))
          chunk.code = chunk.code.replaceAll(NOTICES_GLOBAL, () => JSON.stringify(notices(chunks)));
      }
    },
  };
}

/**
 * Bundles the entry points, by name, and lowers what Hermes rejects (ES2016 turns async functions
 * into generators, and ?. and ?? into plain checks). Returns Rolldown's output: one chunk for each
 * entry and, when `split`, one for each set of modules that several entries share. JSX follows
 * tsconfig.json, as the type check does.
 *
 * `node:crypto` and `node:buffer` are replaced with lib/node/, which holds only what the packages'
 * bundled modules use; any other `node:` import fails the build. `process.platform` and
 * `process.arch`, which Hermes lacks, are a Mac's, and `process.env` is empty: a package that reads
 * them at all is one written for a desktop.
 */
async function bundle(input, split) {
  const { output } = await build({
    input,
    tsconfig: join(root, 'tsconfig.json'),
    logLevel: 'warn',
    resolve: {
      alias: {
        'node:crypto': join(root, 'lib/node/crypto.ts'),
        'node:buffer': join(root, 'lib/node/buffer.ts'),
      },
    },
    write: false,
    // Puts what a plugin's own script shares with a module it loads with import() in a chunk.
    // Otherwise that module would require the plugin's script, which is not a chunk.
    preserveEntrySignatures: 'strict',
    plugins: [worklets(), noticesModule(), hermesPackages(), tempura.transform()],
    transform: {
      target: 'es2016',
      define: { 'process.platform': '"darwin"', 'process.arch': '"arm64"', 'process.env': '{}' },
    },
    output: {
      format: split ? 'cjs' : 'iife',
      codeSplitting: split,
      entryFileNames: '[name].js',
      // The hash is of the chunk's content, so a chunk keeps its name until its code changes.
      chunkFileNames: '[name]-[hash].js',
      hashCharacters: 'base36',
      comments: false,
      // Names are not mangled: the mangler gives an inner variable the name of an outer one that only
      // a `finally` uses, and hermesc -block-scoping then runs that `finally` on the inner one when a
      // `return`, `break`, or `continue` leaves the `try` (see README.md, "Hermes"). It would save
      // about 1% of the bytecode.
      minify: { compress: true, mangle: false, codegen: true },
      // Split, each script runs at global scope when the loader runs it, so it gets a function scope
      // with what CommonJS output expects: a chunk registers its factory with palace.chunks, and a
      // plugin gets palace.chunks.require as its `require`. These go around the minified code, which
      // would otherwise rewrite the chunk's name, which Palace registers it under, in other quotes.
      ...(split && {
        postBanner: (chunk) =>
          chunk.isEntry
            ? '(function (require) {'
            : `palace.chunks.define(${JSON.stringify(chunk.fileName)}, function (require, module, exports) {`,
        postFooter: (chunk) => (chunk.isEntry ? '})(palace.chunks.require);' : '});'),
      }),
    },
  });
  return output.filter((file) => file.type === 'chunk');
}

/**
 * The file names of the chunks that `chunk` requires, at once or through import(), and those they
 * require, sorted.
 */
function requiredChunks(chunk, byName) {
  const seen = new Set();
  const visit = ({ imports, dynamicImports }) => {
    for (const name of [...imports, ...dynamicImports]) {
      if (seen.has(name)) continue;
      seen.add(name);
      visit(byName.get(name));
    }
  };
  visit(chunk);
  return [...seen].sort();
}

/** The package whose helpers Rolldown puts in a bundle for what it lowers, such as async functions. */
const HELPERS = '@oxc-project/runtime';

/**
 * Fails unless the helpers in `output` are of the version of the package in node_modules, whose
 * license the about page shows: Rolldown carries its own copy of them.
 */
function checkHelpers(output) {
  const { version } = JSON.parse(
    readFileSync(join(root, 'node_modules', HELPERS, 'package.json'), 'utf8'),
  );
  const prefix = `\0${HELPERS.replace('/', '+')}@`;
  for (const module of output.flatMap((chunk) => chunk.moduleIds)) {
    if (module.startsWith(prefix) && !module.startsWith(`${prefix}${version}/`)) {
      throw new Error(
        `Rolldown bundles ${module.slice(1).split('/')[0]}, but package.json has ${HELPERS} ${version}. Pin the version Rolldown bundles.`,
      );
    }
  }
}

/**
 * Builds the plugins in `entries`, their entry points by ID, together, so that the code several of
 * them use, such as Drizzle, is built once: into chunks, scripts that register with
 * `palace.chunks.define` and run when a plugin first requires them. Returns, without writing anything:
 *
 *   plugins   by ID: `source`, the plugin's script, and `chunks`, the file names of the chunks it requires
 *   chunks    by file name, such as database-1x2y3z.js: the chunk's script
 *   modules   by script, a plugin's ID or a chunk's file name: the IDs of the modules built into it
 *
 * Which code is shared depends on which plugins are built, so the build that ships builds them all.
 *
 * @param {Record<string, string>} [entries]
 * @returns {Promise<{ plugins: Record<string, { source: string, chunks: string[] }>, chunks: Record<string, string>, modules: Record<string, string[]> }>}
 */
export async function buildPlugins(
  entries = Object.fromEntries(pluginIds().map((id) => [id, pluginEntry(id)])),
) {
  const output = await bundle(entries, true);
  checkHelpers(output);
  const byName = new Map(output.map((chunk) => [chunk.fileName, chunk]));
  const plugins = {};
  const chunks = {};
  const modules = {};
  for (const chunk of output) {
    modules[chunk.isEntry ? chunk.name : chunk.fileName] = chunk.moduleIds;
    if (!chunk.isEntry) {
      chunks[chunk.fileName] = chunk.code;
      continue;
    }
    const required = requiredChunks(chunk, byName);
    plugins[chunk.name] = { source: chunk.code, chunks: required };
  }
  return { plugins, chunks, modules };
}

/** Compiles `source` into bytecode at `outFile`, through a file in a directory of its own. */
function compile(source, outFile) {
  const directory = mkdtempSync(join(tmpdir(), 'palace-plugin-'));
  const name = `${basename(outFile, extname(outFile))}.js`;
  try {
    writeFileSync(join(directory, name), source);
    execFileSync(
      HERMESC,
      ['-O', '-g0', '-block-scoping', '-emit-binary', '-out', resolve(outFile), name],
      { cwd: directory, stdio: ['ignore', 'pipe', 'pipe'] },
    );
  } catch (error) {
    if (error.code === 'ENOENT') {
      throw new Error(
        `${HERMESC} not found. Run npm ci for the hermes-compiler package, install hermesc for bytecode version 96, or set HERMESC.`,
      );
    }
    throw new Error(
      `hermesc rejected ${name}:\n${`${error.stdout || ''}${error.stderr || ''}`.trim()}`,
    );
  } finally {
    rmSync(directory, { recursive: true, force: true });
  }
}

/**
 * Builds the given entry points, in order, into one script that requires no chunks, as bytecode at
 * `outFile`. Returns the JavaScript the bytecode was compiled from, which Node.js can run.
 */
export async function buildScript(entries, outFile) {
  const id = basename(outFile, extname(outFile));
  const parts = [];
  for (const entry of entries) parts.push((await bundle({ [id]: entry }, false))[0].code);
  const source = parts.join('\n');
  mkdirSync(dirname(outFile), { recursive: true });
  compile(source, outFile);
  rmSync(chunksFile(outFile), { force: true });
  return source;
}

/**
 * Writes what `buildPlugins` returned to `outDir`: <id>.hbc for each plugin, with <id>.chunks next
 * to it when it requires chunks, and chunks/<name>.hbc for each chunk. With `sources`, also the
 * JavaScript each was compiled from.
 */
export function writePlugins({ plugins, chunks }, outDir, sources) {
  const chunksDir = join(outDir, 'chunks');
  // Chunks are named by their content, so the ones of an earlier build would pile up.
  rmSync(chunksDir, { recursive: true, force: true });
  mkdirSync(chunksDir, { recursive: true });
  const bytecode = (name) => `${basename(name, '.js')}.hbc`;
  for (const [name, source] of Object.entries(chunks)) {
    compile(source, join(chunksDir, bytecode(name)));
    if (sources) writeFileSync(join(chunksDir, name), source);
  }
  for (const [id, plugin] of Object.entries(plugins)) {
    const out = join(outDir, `${id}.hbc`);
    compile(plugin.source, out);
    if (sources) writeFileSync(join(outDir, `${id}.js`), plugin.source);
    if (plugin.chunks.length)
      writeFileSync(chunksFile(out), plugin.chunks.map((name) => `${bytecode(name)}\n`).join(''));
    else rmSync(chunksFile(out), { force: true });
  }
}

/**
 * Compiles the scripts of the Palace runtime in `dir`, joined in name order, into one bytecode file,
 * `outFile`, as plugins are, so Crack's Hermes scopes their `let` and `const` right too. Each script
 * keeps its names in a function of its own, so joined they run as they would one after another.
 */
export function compilePalace(dir, outFile) {
  const names = readdirSync(dir)
    .filter((name) => name.endsWith('.js'))
    .sort();
  mkdirSync(dirname(outFile), { recursive: true });
  compile(names.map((name) => readFileSync(join(dir, name), 'utf8')).join('\n'), outFile);
  return names;
}

/** The entry point of the plugin in the directory `id`, src/index.ts before src/index.tsx, or undefined. */
const findPluginEntry = (id) =>
  ['index.ts', 'index.tsx']
    .map((name) => join(root, id, 'src', name))
    .find((file) => existsSync(file));

/** The entry point of the plugin `id`. */
export function pluginEntry(id) {
  const entry = findPluginEntry(id);
  if (!entry) throw new Error(`No plugin ${id}: ${id}/src/index.ts does not exist`);
  return entry;
}

/** The IDs of every plugin. */
export function pluginIds() {
  return readdirSync(root, { withFileTypes: true })
    .filter((entry) => entry.isDirectory() && findPluginEntry(entry.name))
    .map((entry) => entry.name)
    .sort();
}

export const PROBE_ENTRY = join(root, 'probe/hermes-probe.js');

if (process.argv[1] && resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  const args = process.argv.slice(2);
  const outIndex = args.indexOf('--out-dir');
  const palaceIndex = args.indexOf('--palace');
  const outDir = resolve(outIndex >= 0 ? args[outIndex + 1] : join(root, 'dist'));
  const named = args.filter(
    (arg, index) => !arg.startsWith('--') && !['--out-dir', '--palace'].includes(args[index - 1]),
  );

  if (palaceIndex >= 0) {
    const out = join(outDir, 'palace.hbc');
    const names = compilePalace(resolve(args[palaceIndex + 1]), out);
    console.log(`compiled ${names.length} Palace scripts into ${out}`);
  } else if (!named.length) {
    // Every plugin, split. A plugin that is named is built alone instead, as one file.
    const built = await buildPlugins();
    writePlugins(built, outDir, outIndex < 0);
    console.log(`built ${pluginIds().length} plugins in ${outDir}`);
  }
  const targets = named.map((id) => [id, pluginEntry(id)]);
  if (args.includes('--probe')) targets.push(['hermes-probe', PROBE_ENTRY]);
  for (const [name, entry] of targets) {
    const out = join(outDir, `${name}.hbc`);
    const source = await buildScript([entry], out);
    if (outIndex < 0) writeFileSync(join(outDir, `${name}.js`), source);
    console.log(`built ${out}`);
  }
}
