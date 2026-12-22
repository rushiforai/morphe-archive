// Palace is the runtime Crack plugins are written against. The build joins these files, in name
// order, into one script, which runs before every other script and before Crack's bundle:
//
//   palace.native    Calls into Java.
//   palace.chunks    Modules that several scripts share, run on first use.
//   palace.metro     Events for Crack's Metro modules: first required, initialized.
//   palace.modules   Finds Crack's modules by what they export.
//   palace.patcher   Hooks functions: before, after, instead.
//   palace.react     React, React Native, and replacing components.
//   palace.plugin    Registers a plugin; palace.plugins manages them.
//   palace.crack     Crack's own concepts, such as its stores.
//
// The build compiles that script to Hermes bytecode with block scoping, as it does the plugins, so
// `let` and `const` are scoped to the block. Each file keeps its names inside its own function. Hermes still rejects classes and async arrows.
//
// This file defines palace.native and palace.createLogger.
//
//   palace.native.info()                           // answers at once, on the JS thread
//   await palace.native.readFile('notes.txt')      // a Promise: runs on a background thread
//
// palace.native is CrackBridge, a Nitro module: the object the extension's native library puts on
// globalThis.__palaceNative before this file runs. extensions/inject/nitro/src/CrackBridge.nitro.ts
// lists its methods. They are the object's own, so call them on palace.native, not on their own.
(function () {
  const g = globalThis;
  if (g.palace) return;

  const palace = {};
  Object.defineProperty(g, 'palace', { value: palace });

  const LEVELS = { log: 1, warn: 2, error: 3 };

  // Logs to logcat under the ReactNativeJS tag, as "[tag] message".
  palace.createLogger = function (tag) {
    const logger = {};
    Object.keys(LEVELS).forEach((level) => {
      logger[level] = (message) => {
        try {
          if (typeof g.nativeLoggingHook === 'function') g.nativeLoggingHook(`[${tag}] ${message}`, LEVELS[level]);
        } catch (e) {}
      };
    });
    return logger;
  };

  const bridge = g.__palaceNative;
  Object.defineProperty(palace, 'native', {
    enumerable: true,
    get() {
      if (!bridge) throw new Error('palace.native: the native bridge is not installed');
      return bridge;
    },
  });
})();
