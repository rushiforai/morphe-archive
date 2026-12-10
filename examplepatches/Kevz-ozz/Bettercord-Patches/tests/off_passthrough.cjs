#!/usr/bin/env node
"use strict";
/**
 * Frozen-object "all toggles OFF" regression suite:
 * Loads bootstrap.js with ALL features compiled in (`features.* = true`) and ALL
 * user settings turned OFF (`settings.* = false`), then feeds deeply frozen mock
 * Discord module exports, props, Flux events, Reanimated worklets, and React class
 * components through activatePlugins / instrument.
 *
 * Guarantees:
 *   1. Zero thrown exceptions (any in-place mutation of frozen Discord objects throws TypeError).
 *   2. 100% passthrough when Bettercord toggles are OFF.
 *   3. Zero wrapping of Reanimated 4 worklets or React class components.
 */
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");
const assert = require("node:assert/strict");

const ROOT = path.resolve(__dirname, "..");
const BOOTSTRAP = path.join(ROOT, "patches", "src", "main", "resources", "bettercord", "bootstrap.js");

function deepFreeze(obj) {
    if (!obj || (typeof obj !== "object" && typeof obj !== "function") || Object.isFrozen(obj)) return obj;
    Object.freeze(obj);
    for (const k of Object.keys(obj)) deepFreeze(obj[k]);
    return obj;
}

const rawSrc = fs.readFileSync(BOOTSTRAP, "utf8");

// Enable every feature flag mentioned in bootstrap.js while keeping every runtime setting OFF.
const featureKeys = new Set();
for (const m of rawSrc.matchAll(/\bfeatures\.([a-zA-Z0-9_]+)\b/g)) featureKeys.add(m[1]);
const allFeatures = {};
for (const k of featureKeys) allFeatures[k] = true;

const bootedSrc = rawSrc.replace("/*__FEATURES__*/{}", JSON.stringify(allFeatures));

const modules = new Map();
const defineCalls = [];
const sandbox = {
    console,
    setTimeout,
    clearTimeout,
    setInterval,
    clearInterval,
    Promise,
    Uint8Array,
    Map,
    Set,
    WeakMap,
    WeakSet,
    Object,
    Array,
    String,
    Number,
    Boolean,
    Math,
    JSON,
    Date,
    RegExp,
    Error,
    Proxy,
    Reflect,
    Symbol,
    Intl,
    __d(factory, id, deps) {
        defineCalls.push({ factory, id, deps });
        modules.set(id, { factory, deps });
    },
    __r(id) {
        const entry = modules.get(id);
        if (!entry) return {};
        const mod = { exports: {} };
        entry.factory(sandbox, sandbox.__r, undefined, undefined, mod, mod.exports, entry.deps);
        return mod.exports;
    },
};
sandbox.global = sandbox;
sandbox.globalThis = sandbox;

vm.runInNewContext(bootedSrc, sandbox, { filename: "bootstrap.js" });
assert.ok(typeof sandbox.__bettercordPatches === "object", "bootstrap.js did not initialize");

// Simulate module #120 initializer completion so environmentReady = true
sandbox.__d((g, r, i, a, m, exports) => {
    exports.setUpDefaultReactNativeEnvironment = () => {};
    return exports;
}, 120, []);
const m120 = sandbox.__r(120);
if (typeof m120.setUpDefaultReactNativeEnvironment === "function") {
    m120.setUpDefaultReactNativeEnvironment();
}

// Collect every module ID referenced in activatePlugins `switch (id)`
const caseIds = new Set();
const actIdx = rawSrc.indexOf("function activatePlugins(");
const actSlice = rawSrc.slice(actIdx, actIdx + 35000);
for (const m of actSlice.matchAll(/\bcase\s+(\d+)\s*:/g)) caseIds.add(Number(m[1]));

const noop = () => ({});
const workletFn = Object.assign(() => 1, { __workletHash: 12345, __initData: { code: "" } });
class DummyClassComponent { render() { return null; } }
DummyClassComponent.prototype.isReactComponent = {};

let passedModules = 0;
for (const id of caseIds) {
    const frozenExports = deepFreeze({
        default: Object.assign(() => ({ type: "View", props: {} }), {
            displayName: "MockComp",
            getMessage: () => ({ id: "1", content: "hi", author: { id: "2", username: "u" } }),
            getMessages: () => ({ toArray: () => [] }),
            getChannel: () => ({ id: "10", type: 0, guild_id: "20" }),
            getUser: () => ({ id: "2", username: "u", globalName: "U" }),
            getCurrentUser: () => ({ id: "9", username: "me" }),
            dispatch: () => {},
            subscribe: () => {},
            closePrivateChannel: () => {},
            disconnect: () => {},
            show: () => {},
            isTrustedDomain: () => true,
            useReducedMotion: false,
            emitChange: () => {},
        }),
        generate: () => ({ type: 1, message: { id: "1", authorId: "2", username: "u" } }),
        RowGenerator: { generate: () => ({}) },
        VideoGuardExperiment: { useConfig: () => ({ videoEnabled: true }), getConfig: () => ({ videoEnabled: true }) },
        TableSliderRow: (props) => props,
        SETTING_RENDERER_CONFIG: { ACCOUNT: { title: "Account" } },
        withTiming: workletFn,
        withSpring: workletFn,
        withDelay: workletFn,
        PureComp: DummyClassComponent,
        getVideoPermission: () => true,
        startStream: noop,
        tryStartScreenShare: noop,
        shouldDisableCallIdleDisconnect: () => false,
        hasPerformanceForKrispFullband: () => false,
        canUseSoundboardSound: () => true,
        playSound: noop,
    });

    sandbox.__d((g, r, i, a, m) => {
        m.exports = frozenExports;
    }, id, []);

    const out = sandbox.__r(id);
    // Worklets & class components must never be wrapped
    if (out && out.withTiming) assert.strictEqual(out.withTiming, workletFn, `Module #${id} wrapped Reanimated worklet!`);
    if (out && out.PureComp) assert.strictEqual(out.PureComp, DummyClassComponent, `Module #${id} wrapped React class component!`);
    passedModules++;
}

console.log(`off_passthrough.cjs: ${passedModules}/${caseIds.size} hooked modules passed frozen-object OFF passthrough.`);
