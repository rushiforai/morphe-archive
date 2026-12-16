// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/ui/ReduceMotionPatch.kt
package me.toidicakhia.patches.w3schools.misc.ui

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.rawResourcePatch
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.AkiraSubOptionSpec
import me.toidicakhia.patches.w3schools.shared.AkiraToggleSpec
import me.toidicakhia.patches.w3schools.shared.ChunkRule
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_INTERFACE
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT
import me.toidicakhia.patches.w3schools.shared.CssWorkspace
import me.toidicakhia.patches.w3schools.shared.JsChunkWorkspace
import me.toidicakhia.patches.w3schools.shared.jsChunkWorkspacePatch

private const val PATCH_NAME = "Reduce motion"
private const val REDUCE_MOTION_MARKER = "html.akira-reduce-motion "

private val MAP_AUTO_MOVE_REGEX = Regex(
    """(autoMoveToLesson:($IDENT)=>)(this\.autoMoveToLesson\(\2\))""",
)

internal const val REDUCE_MOTION_CSS =
    "html.akira-reduce-motion{scroll-behavior:auto!important}" +
        "html.akira-reduce-motion *:not(.animate-spin),html.akira-reduce-motion ::before,html.akira-reduce-motion ::after{" +
        "animation-duration:0.001ms!important;animation-iteration-count:1!important;animation-delay:0ms!important;transition-duration:0.001ms!important;transition-delay:0ms!important;scroll-behavior:auto!important}"

internal val REDUCE_MOTION_BOOTSTRAP_SNIPPET: String = """
const runtime = globalThis.${AkiraRuntime.HELPER_GLOBAL};
const reduceMotionQueryRe = /^\s*(?:(?:only\s+)?all\s+and\s+)?\(\s*prefers-reduced-motion(?:\s*:\s*(reduce|no-preference))?\s*\)\s*$/i;
const listeners = new Set();
const onchangeRecords = new Set();
const isEnabled = () => !!runtime?.g("${AkiraRuntime.KEY_REDUCE_MOTION}", !1);
let prevEnabled = isEnabled();

const makeChangeEvent = (target, query, matches, proxy) => ({
    type: "change",
    media: target.media || query,
    matches,
    target: proxy,
    currentTarget: proxy,
});

const invokeListener = (listener, proxy, event) => {
    if (typeof listener === "function") listener.call(proxy, event);
    else listener?.handleEvent?.(event);
};

const cleanupRecord = record => {
    listeners.delete(record);
    if (record.onAbort) record.signal?.removeEventListener?.("abort", record.onAbort);
    if (record.legacy) record.target.removeListener?.(record.wrapped);
    else record.target.removeEventListener?.("change", record.wrapped, record.capture);
};

const removeRecord = (proxy, listener, capture) => {
    for (const record of listeners) {
        if (record.proxy === proxy && record.listener === listener && record.capture === capture) {
            cleanupRecord(record);
            return !0;
        }
    }
    return !1;
};

const sync = () => {
    const enabled = isEnabled();
    document.documentElement?.classList?.toggle("akira-reduce-motion", enabled);
    if (enabled === prevEnabled) return;
    const prev = prevEnabled;
    prevEnabled = enabled;
    for (const record of [...listeners]) {
        if (!listeners.has(record)) continue;
        const prevMatches = prev ? !record.isNoPref : record.target.matches;
        const nextMatches = enabled ? !record.isNoPref : record.target.matches;
        if (nextMatches !== prevMatches) {
            if (record.once) cleanupRecord(record);
            try {
                invokeListener(record.listener, record.proxy, makeChangeEvent(record.target, record.query, nextMatches, record.proxy));
            } catch {}
        }
    }
    for (const record of [...onchangeRecords]) {
        if (typeof record.handler !== "function") continue;
        const prevMatches = prev ? !record.isNoPref : record.target.matches;
        const nextMatches = enabled ? !record.isNoPref : record.target.matches;
        if (nextMatches !== prevMatches) {
            try {
                record.handler.call(record.proxy, makeChangeEvent(record.target, record.query, nextMatches, record.proxy));
            } catch {}
        }
    }
};

const nativeMatchMedia =
    !globalThis.matchMedia?.__akiraRm && globalThis.matchMedia?.bind(globalThis);

if (nativeMatchMedia) {
    globalThis.matchMedia = query => {
        const target = nativeMatchMedia(query);
        const queryMatch = typeof query === "string" ? reduceMotionQueryRe.exec(query) : null;
        if (!queryMatch) return target;
        const isNoPref = queryMatch[1]?.toLowerCase() === "no-preference";
        const getMatches = () => (isEnabled() ? !isNoPref : target.matches);
        const onchangeRecord = { query, target, proxy: null, handler: null, isNoPref };
        const proxy = new Proxy(target, {
            get(obj, prop) {
                if (prop === "matches") return getMatches();
                if (prop === "onchange") return onchangeRecord.handler;
                if (prop === "addEventListener") {
                    return (type, listener, options) => {
                        if (type === "change" && listener) {
                            const isObj = !!options && typeof options === "object";
                            const signal = isObj ? options.signal : null;
                            if (signal?.aborted) return;
                            const capture = typeof options === "boolean" ? options : !!(isObj && options.capture);
                            const once = !!(isObj && options.once);
                            for (const existing of listeners) {
                                if (existing.proxy === proxy && existing.listener === listener && existing.capture === capture) return;
                            }
                            let record;
                            const wrapped = event => {
                                if (isEnabled()) return;
                                if (record.once) cleanupRecord(record);
                                invokeListener(listener, proxy, event);
                            };
                            const onAbort = signal ? () => cleanupRecord(record) : null;
                            record = { query, target, proxy, listener, capture, once, isNoPref, wrapped, legacy: !1, signal, onAbort };
                            listeners.add(record);
                            if (onAbort) signal.addEventListener?.("abort", onAbort, { once: !0 });
                            const nativeOptions = isObj && once
                                ? Object.assign({ capture }, options.passive != null && { passive: !!options.passive }, signal && { signal })
                                : options;
                            return obj.addEventListener?.(type, wrapped, nativeOptions);
                        }
                        return obj.addEventListener?.(type, listener, options);
                    };
                }
                if (prop === "removeEventListener") {
                    return (type, listener, options) => {
                        if (type === "change" && listener) {
                            const capture = typeof options === "boolean" ? options : !!(options && typeof options === "object" && options.capture);
                            if (removeRecord(proxy, listener, capture)) return;
                        }
                        return obj.removeEventListener?.(type, listener, options);
                    };
                }
                if (prop === "addListener") {
                    return listener => {
                        if (listener) {
                            for (const existing of listeners) {
                                if (existing.proxy === proxy && existing.listener === listener && !existing.capture) return;
                            }
                            const wrapped = event => {
                                if (isEnabled()) return;
                                invokeListener(listener, proxy, event);
                            };
                            listeners.add({ query, target, proxy, listener, capture: !1, once: !1, isNoPref, wrapped, legacy: !0, signal: null, onAbort: null });
                            return obj.addListener?.(wrapped);
                        }
                        return obj.addListener?.(listener);
                    };
                }
                if (prop === "removeListener") {
                    return listener => {
                        if (listener && removeRecord(proxy, listener, !1)) return;
                        return obj.removeListener?.(listener);
                    };
                }
                return typeof obj[prop] === "function" ? obj[prop].bind(obj) : obj[prop];
            },
            set(obj, prop, value) {
                if (prop === "onchange") {
                    const handler = typeof value === "function" ? value : null;
                    onchangeRecord.handler = handler;
                    if (handler) onchangeRecords.add(onchangeRecord);
                    else onchangeRecords.delete(onchangeRecord);
                    try {
                        obj.onchange = handler
                            ? event => { if (!isEnabled()) handler.call(proxy, event); }
                            : null;
                    } catch {}
                    return !0;
                }
                return Reflect.set(obj, prop, value);
            },
        });
        onchangeRecord.proxy = proxy;
        return proxy;
    };
    globalThis.matchMedia.__akiraRm = !0;
}

${AkiraRuntime.domReadyCall("sync")};
runtime?.sub(sync);
""".trimIndent()

internal fun reduceMotionToggle(
    instantMapSnapDefault: Boolean = true,
): AkiraToggleSpec = AkiraToggleSpec(
    key = AkiraRuntime.KEY_REDUCE_MOTION,
    title = "Reduce motion",
    description = "Shorten CSS animations/transitions, report prefers-reduced-motion, and snap Lynx on map",
    category = CATEGORY_INTERFACE,
    defaultEnabled = false,
    subOptions = listOf(
        AkiraSubOptionSpec(
            key = AkiraRuntime.SUBKEY_REDUCE_MOTION_MAP_SNAP,
            title = "Instant Lynx map snap",
            defaultBoolean = instantMapSnapDefault,
        ),
    ),
)

internal val REDUCE_MOTION_TOGGLE: AkiraToggleSpec = reduceMotionToggle()

internal fun reduceMotionRules(
    instantMapSnapDefault: Boolean = true,
): List<ChunkRule> {
    val reduceEnabled = AkiraRuntime.enabledExpr(
        AkiraRuntime.KEY_REDUCE_MOTION,
        defaultEnabled = false,
    )
    val snapEnabled = AkiraRuntime.enabledExpr(
        AkiraRuntime.SUBKEY_REDUCE_MOTION_MAP_SNAP,
        defaultEnabled = instantMapSnapDefault,
    )
    return listOf(
        ChunkRule(
            id = "ReduceMotion.instantMapSnap",
            prefilter = {
                it.contains("sceneBridge") &&
                    it.contains("autoMoveToLesson") &&
                    it.contains("snapLynxToLesson")
            },
            regex = MAP_AUTO_MOVE_REGEX,
            ownerPatch = PATCH_NAME,
            transform = { match ->
                val arg = match.groupValues[2]
                "${match.groupValues[1]}(($reduceEnabled&&$snapEnabled)?this.snapLynxToLesson($arg):${match.groupValues[3]})"
            },
        ),
    )
}

@Suppress("unused")
val reduceMotionPatch = rawResourcePatch(
    name = PATCH_NAME,
    description = "Eliminates CSS transitions and UI animations (while keeping loading spinners), reports prefers-reduced-motion: reduce, and optionally snaps Lynx instantly on the Phaser map instead of slow-walking. Can be toggled live in Settings -> W3Schools patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTERFACE)

    val instantMapSnap by booleanOption(
        key = "instantMapSnap",
        default = true,
        title = "Instant Lynx map snap",
        description = "Teleport Lynx straight to the target lesson on the Phaser map instead of walking when Reduce motion is active.",
    )

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        val snapDefault = instantMapSnap != false
        CssWorkspace.appendToPrimaryStylesheet(this, REDUCE_MOTION_MARKER, REDUCE_MOTION_CSS)
        JsChunkWorkspace.registerToggle(reduceMotionToggle(snapDefault))
        JsChunkWorkspace.registerBootstrapSnippet("reduceMotion", REDUCE_MOTION_BOOTSTRAP_SNIPPET)
        JsChunkWorkspace.registerRules(PATCH_NAME, reduceMotionRules(snapDefault))
    }
}
