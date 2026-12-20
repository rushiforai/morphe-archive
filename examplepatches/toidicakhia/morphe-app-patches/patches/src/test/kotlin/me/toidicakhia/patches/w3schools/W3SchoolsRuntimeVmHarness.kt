// patches/src/test/kotlin/me/toidicakhia/patches/w3schools/W3SchoolsRuntimeVmHarness.kt
package me.toidicakhia.patches.w3schools

import java.nio.file.Files
import kotlin.test.assertEquals

internal object W3SchoolsRuntimeVmHarness {
    val nodeExecutable: String? by lazy {
        val cmd = if (System.getProperty("os.name").lowercase().contains("win")) "node.exe" else "node"
        val exit = runCatching { ProcessBuilder(cmd, "--version").start().waitFor() }.getOrDefault(-1)
        if (exit == 0) cmd else null
    }

    fun resolveNodeCommand(): String? = nodeExecutable

    fun quoteJs(value: String): String =
        "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r") + "\""

    val SANDBOX_PRELUDE = """
        const assert = require('node:assert');
        const vm = require('node:vm');

        const findNodes = (node, pred, out = []) => {
          if (!node || typeof node !== 'object') return out;
          if (Array.isArray(node)) { for (const c of node) findNodes(c, pred, out); return out; }
          if (pred(node)) out.push(node);
          if (node.p && node.p.children !== undefined) findNodes(node.p.children, pred, out);
          return out;
        };

        let reads = 0, store = {};
        const mkBox = () => {
          const listenerLists = {};
          const listeners = {};
          const classes = new Set(['dark']);
          const meta = { nodeName: 'META', name: 'viewport', content: 'width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no, viewport-fit=cover' };
          const themeColorMeta = { content: '#2c2c2c', dataset: {} };
          let qsaCalls = 0, moCallback = null, elMoCallback = null, headTakeRecords = 0;
          const box = {
            __nativeMqls: [],
            localStorage: {
              getItem: k => { reads++; return k in store ? store[k] : null; },
              setItem: (k, v) => { store[k] = String(v); },
              removeItem: k => { delete store[k]; },
            },
            addEventListener: (ev, fn) => {
              if (!listenerLists[ev]) {
                listenerLists[ev] = [];
                listeners[ev] = e => { for (const f of [...listenerLists[ev]]) f(e); };
              }
              listenerLists[ev].push(fn);
            },
            matchMedia: q => {
              const addEvListeners = [];
              const legacyListeners = [];
              const entry = {
                media: q,
                matches: false,
                onchange: null,
                addEventListener: (ty, fn, opt) => {
                  if (ty !== 'change' || !fn) return;
                  const cp = typeof opt === 'boolean' ? opt : !!(opt && typeof opt === 'object' && opt.capture);
                  const once = !!(opt && typeof opt === 'object' && opt.once);
                  const passive = !!(opt && typeof opt === 'object' && opt.passive);
                  const signal = opt && typeof opt === 'object' ? opt.signal : undefined;
                  if (!addEvListeners.some(x => x.fn === fn && x.cp === cp)) addEvListeners.push({ fn, cp, once, passive, signal });
                },
                __nativeAddEvListeners: addEvListeners,
                removeEventListener: (ty, fn, opt) => {
                  if (ty !== 'change' || !fn) return;
                  const cp = typeof opt === 'boolean' ? opt : !!(opt && typeof opt === 'object' && opt.capture);
                  for (let i = addEvListeners.length - 1; i >= 0; i--) {
                    if (addEvListeners[i].fn === fn && addEvListeners[i].cp === cp) addEvListeners.splice(i, 1);
                  }
                },
                addListener: fn => {
                  if (fn && !legacyListeners.includes(fn)) legacyListeners.push(fn);
                },
                removeListener: fn => {
                  const idx = legacyListeners.indexOf(fn);
                  if (idx >= 0) legacyListeners.splice(idx, 1);
                },
                __fireNativeChange: newMatches => {
                  entry.matches = newMatches;
                  const e = { type: 'change', media: q, matches: newMatches, target: entry, currentTarget: entry };
                  for (const rec of [...addEvListeners]) {
                    if (rec.once) {
                      const idx = addEvListeners.indexOf(rec);
                      if (idx >= 0) addEvListeners.splice(idx, 1);
                    }
                    if (typeof rec.fn === 'function') rec.fn.call(entry, e);
                    else if (rec.fn && typeof rec.fn.handleEvent === 'function') rec.fn.handleEvent(e);
                  }
                  for (const fn of [...legacyListeners]) {
                    if (typeof fn === 'function') fn.call(entry, e);
                    else if (fn && typeof fn.handleEvent === 'function') fn.handleEvent(e);
                  }
                  if (typeof entry.onchange === 'function') entry.onchange.call(entry, e);
                },
              };
              box.__nativeMqls.push(entry);
              return entry;
            },
            MutationObserver: class {
              constructor(cb) { this.cb = cb; this.target = null; }
              observe(target) {
                this.target = target;
                if (target === box.document.documentElement) elMoCallback = this.cb;
                else moCallback = this.cb;
              }
              takeRecords() { if (this.target === box.document.head) headTakeRecords++; return []; }
            },
            document: {
              readyState: 'complete',
              head: {
                querySelector: sel => sel === 'meta[name="theme-color"]' ? themeColorMeta : null,
              },
              documentElement: {
                classList: {
                  add: (...cls) => { for (const c of cls) classes.add(c); },
                  remove: (...cls) => { for (const c of cls) classes.delete(c); },
                  toggle: (cls, force) => { force ? classes.add(cls) : classes.delete(cls); },
                  contains: cls => classes.has(cls),
                },
              },
              addEventListener: () => {},
              querySelectorAll: () => { qsaCalls++; return [meta]; },
            },
          };
          box.globalThis = box;
          return { box, classes, meta, themeColorMeta, listeners, getQsaCalls: () => qsaCalls, getMoCallback: () => moCallback, getElMoCallback: () => elMoCallback, getHeadTakeRecords: () => headTakeRecords };
        };
    """.trimIndent()

    fun runNodeVmTest(testBodyJs: String) {
        val nodeCmd = resolveNodeCommand() ?: return
        val scriptFile = Files.createTempFile("w3s_vm_test_", ".cjs").toFile()
        try {
            scriptFile.writeText(
                """
                $SANDBOX_PRELUDE
                (async () => {
                $testBodyJs
                })().catch(err => { console.error(err); process.exit(1); });
                """.trimIndent(),
            )
            val proc = ProcessBuilder(nodeCmd, scriptFile.absolutePath)
                .redirectErrorStream(true)
                .start()
            val out = proc.inputStream.bufferedReader().readText()
            assertEquals(0, proc.waitFor(), "Node VM runtime test failed:\n$out")
        } finally {
            scriptFile.delete()
        }
    }
}
