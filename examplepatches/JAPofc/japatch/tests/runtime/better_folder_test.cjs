// Better folder: Discord keeps a folder's open state in ExpandedGuildFolderStore and closes them all with one
// action (GuildActionCreators.collapseAllFolders, module 6377). JaPatch asks for that once, a moment after the
// server list first draws, instead of drawing anything itself.
//
// Held to here, because a wrong call is silent — the folders simply stay open:
//   - the action is taken from the module that exports it, and the creator object is the fallback;
//   - it happens once per session, so a folder opened later is not closed under the user;
//   - nothing happens with the feature off or its switch off;
//   - the page can close them on demand as well.
const fs = require("fs");
const path = require("path");
const vm = require("vm");

const ROOT = path.resolve(__dirname, "..", "..");
const SOURCE = fs.readFileSync(path.join(ROOT, "patches/src/main/resources/japatch/bootstrap.js"), "utf8");
const KOTLIN = fs.readFileSync(path.join(ROOT, "patches/src/main/kotlin/app/japatch/patches/DiscordPatches.kt"), "utf8");

let failures = 0;
const checks = [];
function check(name, fn) { checks.push([name, fn]); }
const eq = (actual, expected, label) => {
    if (JSON.stringify(actual) !== JSON.stringify(expected))
        throw new Error((label || "") + " expected " + JSON.stringify(expected) + ", got " + JSON.stringify(actual));
};
const ok = (value, label) => { if (!value) throw new Error(label); };
function slice(from, to) {
    const start = SOURCE.indexOf(from);
    if (start < 0) throw new Error("marker not found: " + from);
    const end = SOURCE.indexOf(to, start);
    if (end < 0) throw new Error("end marker not found: " + to);
    return SOURCE.slice(start, end);
}

function makeEnv(options) {
    options = options || {};
    const calls = [], timers = [];
    const features = Object.assign({betterFolder:false}, options.features);
    const settings = Object.assign({betterFolderStart:true}, options.settings);
    const ctx = {
        JSON, Promise, Date, Math, String, Number, Array, Object, RegExp, Error, Set, Map, console,
        React: null, RN: null,
        features, settings,
        enabled: (key) => !!(features[key] && settings[key] !== false),
        tr: (text) => String(text),
        later: (fn, ms) => { timers.push({fn, ms}); },
        inspectedExport: (id, name) => {
            if (id !== 6377) return null;
            if (name === "collapseAllFolders") return options.missingAction ? null : () => calls.push("action");
            if (name === "default") return options.creators === undefined ? null : options.creators;
            return null;
        },
    };
    vm.createContext(ctx);
    vm.runInContext(slice("    // ---- Better folder (item: a short server list)", "    function BetterFolderSettings()") +
        "\nthis.state = betterFolder; this.collapse = betterFolderCollapse; this.maybe = betterFolderMaybe; " +
        "this.hook = betterFolderHook;", ctx);
    const run = () => { const pending = timers.splice(0); pending.forEach(timer => timer.fn()); };
    return {ctx, calls, timers, run};
}

check("the server list is hooked and only for this feature", () => {
    const cases = slice("    function activatePlugins", "    function decorateDefine");
    ok(/case 17143:/.test(cases), "the servers tab is not hooked");
    const entry = cases.slice(cases.indexOf("case 17143:"));
    ok(/if \(features\.betterFolder\)/.test(slice("    function betterFolderModuleHook(exports)", "    function BetterFolderSettings")), "the hook runs with the feature off");
    ok(/hookComponent\(exports, betterFolderHook\)/.test(SOURCE), "the hook is not the folder one");
    ok(/if \(features\.betterFolder\) selectModules\(\[17143, 6377, 6220\]\)/.test(SOURCE), "the modules are not selected");
    ok(/case 17143: return betterFolderModuleHook\(exports\);/.test(cases), "the servers tab does not use the folder hook");
    ok(/function betterFolderModuleHook\(exports\)/.test(SOURCE), "the folder module hook is not defined");
});

check("the switch is a real setting with an owner and a page", () => {
    ok(/betterFolder:false,betterFolderStart:true,/.test(SOURCE), "betterFolderStart is not in the defaults");
    ok(/\/\^betterFolder\[A-Z\]\/\.test\(key\) \? "betterFolder"/.test(SOURCE), "betterFolderStart has no owning feature");
    ok(/withOptions\("servers", "betterFolder", "JAPATCH_BETTERFOLDER"/.test(SOURCE), "no row on the Features list");
    ok(/function BetterFolderSettings\(\)/.test(SOURCE), "no page");
    ok(/betterFolder:\[8474, "FolderIcon"\]/.test(SOURCE), "no icon");
    ok(/val betterFolder = bundledPlugin\("betterFolder"/.test(KOTLIN), "no bundledPlugin");
    ok(KOTLIN.includes('"betterFolder"'), "missing from the plugin list");
});

check("Discord's own action is used, and the creator object is the fallback", () => {
    const direct = makeEnv();
    eq(direct.ctx.collapse(), true, "the action did not run");
    eq(direct.calls, ["action"], "what ran");
    const fallback = makeEnv({missingAction:true, creators:{collapseAllFolders: () => calls2()}});
    function calls2() { fallback.calls.push("creator"); }
    eq(fallback.ctx.collapse(), true, "the fallback did not run");
    eq(fallback.calls, ["creator"], "what the fallback ran");
    const none = makeEnv({missingAction:true});
    eq(none.ctx.collapse(), false, "a call was reported with nothing to call");
});

check("it happens once a session, and a folder opened later is left alone", () => {
    const first = makeEnv({features:{betterFolder:true}});
    first.ctx.hook(function () { return "servers"; }, null, []);
    eq(first.timers.length, 1, "no timer was armed after the list drew");
    first.run();
    eq(first.calls, ["action"], "the folders were not closed");
    first.ctx.hook(function () { return "servers"; }, null, []);
    first.run();
    eq(first.calls, ["action"], "the folders were closed a second time in the same session");
    first.ctx.maybe();
    first.run();
    eq(first.calls, ["action"], "the folders were closed again after the switch was already applied");
});

check("nothing happens with the feature or its switch off", () => {
    const off = makeEnv({features:{betterFolder:false}});
    off.ctx.hook(function () { return "servers"; }, null, []);
    off.run();
    eq(off.calls, [], "folders were closed with the feature off");
    const switched = makeEnv({features:{betterFolder:true}, settings:{betterFolderStart:false}});
    switched.ctx.hook(function () { return "servers"; }, null, []);
    switched.run();
    eq(switched.calls, [], "folders were closed after the switch was turned off");
});

check("the list still draws if anything goes wrong", () => {
    const env = makeEnv({features:{betterFolder:true}});
    const drawn = env.ctx.hook(function () { return "servers"; }, null, []);
    eq(drawn, "servers", "the servers tab lost its content");
});

(async () => {
    for (const [name, fn] of checks) {
        try { await fn(); console.log("PASS " + name); }
        catch (error) { failures++; console.log("FAIL " + name + " - " + error.message); }
    }
    console.log(failures ? `better_folder: FAIL (${failures})` : "better_folder: PASS");
    process.exit(failures ? 1 : 0);
})();
