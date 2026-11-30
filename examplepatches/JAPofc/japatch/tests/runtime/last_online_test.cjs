// Last online: Discord's PresenceStore is the only thing that knows when somebody was online, so the store's
// getStatus is shadowed and every answer it gives is noted. What is kept is only the moment somebody dropped to
// offline — that is the last time they were online.
//
// The rules this holds the code to:
//   - a person who has never been seen online is never written down;
//   - going online keeps the time moving, going offline freezes it;
//   - the list is never written before the saved file has been read;
//   - a damaged file starts empty instead of throwing.
const fs = require("fs");
const path = require("path");
const vm = require("vm");

const ROOT = path.resolve(__dirname, "..", "..");
const SOURCE = fs.readFileSync(path.join(ROOT, "patches/src/main/resources/japatch/bootstrap.js"), "utf8");

let failures = 0;
const checks = [];
function check(name, fn) { checks.push([name, fn]); }
const eq = (actual, expected, label) => {
    if (JSON.stringify(actual) !== JSON.stringify(expected))
        throw new Error((label || "") + " expected " + JSON.stringify(expected) + ", got " + JSON.stringify(actual));
};
function slice(from, to) {
    const start = SOURCE.indexOf(from);
    if (start < 0) throw new Error("marker not found: " + from);
    const end = SOURCE.indexOf(to, start);
    if (end < 0) throw new Error("end marker not found: " + to);
    return SOURCE.slice(start, end);
}
const DIR = "/data/user/0/com.discord/files";
const FILE = DIR + "/japatch-last-online.json";
const ME = "123456789012345678";

function makeEnv(disk) {
    const writes = [];
    const ctx = {
        JSON, Promise, Date, Math, String, Number, Array, Object, RegExp, Error, Set, Map,
        files: {
            getConstants: () => ({DocumentsDirPath: DIR}),
            fileExists: (p) => Promise.resolve(Object.prototype.hasOwnProperty.call(disk, p)),
            readFile: (p) => Promise.resolve(disk[p]),
            writeFile: (scope, name, body) => { writes.push(body); disk[DIR + "/" + name] = body; return Promise.resolve(); },
        },
        tr: (text, vars) => String(text).replace(/\{(\w+)\}/g, (all, key) => String(vars && vars[key] !== undefined ? vars[key] : all)),
        notify: () => {},
        later: (fn) => fn(),
        rawId: (id) => typeof id === "string" && /^\d{17,20}$/.test(id),
        copyStatics: () => {},
        replaceValue: (object, key, value) => { object[key] = value; return object; },
        inspectedExport: () => null,
        userStore: {getUser: (id) => ({id, username: "user-" + id.slice(-3)})},
    };
    vm.createContext(ctx);
    vm.runInContext(slice("    const LAST_ONLINE_FILE", "    function LastOnlineSettings() {") +
        "\nthis.state = lastOnline; this.note = lastOnlineNote; this.watch = lastOnlineWatch; " +
        "this.ago = lastOnlineAgo; this.load = lastOnlineLoad; this.save = lastOnlineSave;", ctx);
    return {ctx, writes, disk};
}
const settle = () => new Promise(resolve => setTimeout(resolve, 30));

check("a person never seen online is never written down", () => {
    const {ctx, writes} = makeEnv({});
    ctx.state.loaded = true;
    ctx.note(ME, "offline");
    eq(ctx.state.map.size, 0, "the tracked list");
    eq(writes.length, 0, "writes");
});

check("online keeps the time moving, offline freezes it", async () => {
    const {ctx, disk} = makeEnv({});
    ctx.load();
    await settle();
    ctx.note(ME, "online");
    eq(ctx.state.map.has(ME), true, "tracked after being online");
    const first = ctx.state.map.get(ME);
    await new Promise(resolve => setTimeout(resolve, 5));
    ctx.note(ME, "idle");
    const second = ctx.state.map.get(ME);
    if (!(second >= first)) throw new Error("the time did not move while online");
    ctx.note(ME, "offline");
    const frozen = ctx.state.map.get(ME);
    await new Promise(resolve => setTimeout(resolve, 5));
    ctx.note(ME, "offline");
    eq(ctx.state.map.get(ME), frozen, "the time after going offline");
    await settle();
    eq(JSON.parse(disk[FILE]).seen[ME] > 0, true, "what the file holds");
});

check("nothing is written before the saved file has been read", () => {
    const {ctx, writes} = makeEnv({});
    ctx.state.dirty = true;
    ctx.save();
    eq(writes.length, 0, "writes before the read");
});

check("a saved list is read back", async () => {
    const {ctx} = makeEnv({[FILE]: JSON.stringify({version:1, savedAt:1, seen:{[ME]: 12345}})});
    ctx.load();
    await settle();
    eq(ctx.state.map.get(ME), 12345, "the saved time");
});

check("a damaged file starts empty instead of throwing", async () => {
    const {ctx} = makeEnv({[FILE]: "{not json"});
    ctx.load();
    await settle();
    eq(ctx.state.map.size, 0, "the list after a damaged file");
});

check("the times read the way a person says them", () => {
    const {ctx} = makeEnv({});
    const now = Date.now();
    eq(ctx.ago(now - 30 * 1000), "1m ago", "half a minute rounds to one");
    eq(ctx.ago(now - 90 * 60 * 1000), "2h ago", "an hour and a half");
    eq(ctx.ago(now - 50 * 60 * 60 * 1000), "2d ago", "two days");
});

check("the store is shadowed once, not twice", () => {
    const {ctx} = makeEnv({});
    const store = {getStatus: () => "online"};
    ctx.state.loaded = true;
    ctx.watch(store);
    const first = store.getStatus;
    ctx.watch(store);
    eq(store.getStatus, first, "the second watch wrapped it again");
    eq(store.getStatus(ME), "online", "the answer Discord gave");
    eq(ctx.state.map.has(ME), true, "the status was noted");
});

(async () => {
    for (const [name, fn] of checks) {
        try { await fn(); console.log("PASS " + name); }
        catch (error) { failures++; console.log("FAIL " + name + " - " + error.message); }
    }
    console.log("last_online: " + (failures ? "FAIL (" + failures + ")" : "PASS"));
    process.exit(failures ? 1 : 0);
})();
