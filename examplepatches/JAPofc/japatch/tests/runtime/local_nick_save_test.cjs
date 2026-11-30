// Saving a nickname, end to end at the level the bug lived in.
//
// Two things made "Save" a no-op on the phone:
//   1. `localServerNicks` is the only setting that holds a table. It fell through to the switch path of setSetting,
//      where every value that is not text becomes `true` — so the name was stored as `true`, `localNickAll()` returned
//      nothing, and no message could ever change.
//   2. The swap read `message.guild_id` alone, but a chat row's message usually carries only its channel, and the
//      channel is what knows the server. Even a correctly stored name was never found.
// Held to here: the table survives a save, other keys still fall through, and the swap finds the server through the
// channel exactly like the menu row does.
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
const ok = (value, label) => { if (!value) throw new Error(label); };
function slice(from, to) {
    const start = SOURCE.indexOf(from);
    if (start < 0) throw new Error("marker not found: " + from);
    const end = SOURCE.indexOf(to, start);
    if (end < 0) throw new Error("end marker not found: " + to);
    return SOURCE.slice(start, end);
}

// The real branch of setSetting, lifted out and run on its own, so this test reads the shipped code rather than a copy.
function tableBranch() {
    const start = SOURCE.indexOf("        if (key === LOCAL_NICKS_KEY) {");
    if (start < 0) throw new Error("setSetting has no LOCAL_NICKS_KEY branch: a saved name becomes `true` again");
    const end = SOURCE.indexOf("\n        }\n", start);
    if (end < 0) throw new Error("the LOCAL_NICKS_KEY branch has no end");
    return SOURCE.slice(start, end + 10);
}
function runTableSetting(key, value, store, storage) {
    const body = tableBranch() + "\nreturn 'fell through to the switch path';";
    const fn = new Function("key", "value", "settings", "dirty", "save", "notify", "status", "localNickClean", "rawId", "JSON", "LOCAL_NICKS_KEY", body);
    const dirty = [];
    const result = fn(key, value, store, {add(k) { dirty.push(k); }}, () => {}, () => {}, {storage: storage || "ready"},
        (raw) => {
            const out = {};
            if (!raw || typeof raw !== "object" || Array.isArray(raw)) return out;
            for (const guildId of Object.keys(raw)) {
                if (!/^\d+$/.test(guildId) || !raw[guildId] || typeof raw[guildId] !== "object") continue;
                const next = {};
                for (const userId of Object.keys(raw[guildId])) {
                    const name = raw[guildId][userId];
                    if (!/^\d+$/.test(userId) || typeof name !== "string") continue;
                    const clean = name.replace(/\s+/g, " ").trim().slice(0, 64);
                    if (clean) next[userId] = clean;
                }
                if (Object.keys(next).length) out[guildId] = next;
            }
            return out;
        },
        (value) => /^\d+$/.test(String(value)) && String(value) !== "0", JSON, "localServerNicks");
    return {result, store, dirty};
}

check("a saved nickname is stored as a table, not as `true`", () => {
    const store = {};
    const {result, dirty} = runTableSetting("localServerNicks", {100: {42: "  Ace  "}}, store);
    eq(result, true, "the branch took the save");
    eq(store.localServerNicks, {100: {42: "Ace"}}, "what reached the settings file");
    eq(dirty, ["localServerNicks"], "the key that has to be written");
});

check("clearing the last name empties the table instead of storing a flag", () => {
    const store = {localServerNicks: {100: {42: "Ace"}}};
    runTableSetting("localServerNicks", {}, store);
    eq(store.localServerNicks, {}, "the table after the last name was cleared");
});

check("every other key still falls through to the ordinary path", () => {
    const store = {localNick: false};
    eq(runTableSetting("localNick", true, store).result, "fell through to the switch path", "a switch is not swallowed");
    eq(store.localNick, false, "the branch must not write another key");
});

check("the table branch runs before the switch coercion", () => {
    // The coercion below turns every non-text value into `true`; if it ever moves above the table branch, saves stop
    // working again without any other test noticing.
    const branch = SOURCE.indexOf("if (key === LOCAL_NICKS_KEY) {");
    const coercion = SOURCE.indexOf("const holdsText = typeof settings[key] === \"string\";");
    ok(branch > 0 && coercion > 0, "one of the two is missing");
    ok(branch < coercion, "the table is coerced to a switch before it is read");
});

check("the swap finds the server through the channel, and changes the name", () => {
    const CHANNELS = {g1: {id: "g1", guild_id: "100"}, d1: {id: "d1"}};
    const ctx = {
        JSON, String, Number, Object, Array, Error, console,
        inspectedExport: (id) => id === 2068 ? {getChannel: (channelId) => CHANNELS[channelId] || null} : null,
        rawId: (value) => /^\d+$/.test(String(value)) && String(value) !== "0",
        settings: {localServerNicks: {100: {42: "Ace"}}},
        LOCAL_NICKS_KEY: "localServerNicks", LOCAL_NICK_MAX: 64, LOCAL_NICK_COUNT: 1000,
        enabled: () => true,
        copyWith: (object, key, value) => Object.assign({}, object, {[key]: value}),
    };
    vm.createContext(ctx);
    // rawId/enabled live above these in the file; the three helpers are cut out on their own.
    vm.runInContext([
        slice("    // The message itself often carries no server", "    function localNickRow"),
        slice("    function localNickAll() {", "    // The swap itself, on the row's own copy"),
        slice("    // The swap itself, on the row's own copy", "\n\n    // Message menu row."),
        "this.localNickMessage = localNickMessage; this.localNickGet = localNickGet; this.messageGuildId = messageGuildId;",
    ].join("\n"), ctx);

    const row = {id: "m1", channel_id: "g1", content: "hi", author: {id: "42", username: "kaoru", globalName: "Kaoru"}};
    const swapped = ctx.localNickMessage(row);
    eq(swapped.author.username, "Ace", "the name in a chat row, whose message has no server of its own");
    eq(swapped.author.globalName, "Ace", "the display name");
    eq(row.author.username, "kaoru", "the store's own message must not be modified");
    eq(ctx.localNickMessage({id: "m2", channel_id: "d1", author: {id: "42", username: "kaoru"}}).author.username, "kaoru",
        "a DM has no server and keeps Discord's name");
    eq(ctx.localNickMessage({id: "m3", channel_id: "g1", author: {id: "77", username: "other"}}).author.username, "other",
        "someone with no saved name is left alone");
    eq(ctx.localNickMessage({id: "m4", channel_id: "g1", webhookId: "w", author: {id: "42", username: "hook"}}).author.username, "hook",
        "a webhook is never renamed");
});

check("the page saves only a real name, and keeps the person on screen", () => {
    const page = slice("    function LocalNickSettings() {", "    function localNickServer(guildId)");
    ok(/const typed = name\.replace\(\/\\s\+\/g, " "\)\.trim\(\), canSave = typed\.length > 0;/.test(page), "there is no empty check");
    ok(/disabled:!canSave/.test(page), "Save stays pressable with an empty box");
    ok(/if \(!canSave\) return;/.test(page), "Save runs even when it is empty");
    ok(/Type a name first\./.test(page), "an empty box says nothing about why Save is grey");
    ok(!/localNickForgetWho\(\)[\s\S]{0,40}\},\s*\[\]\)/.test(page), "the page clears the person by itself again");
    const save = slice("    function localNickSaveFor(guildId, userId, name) {", "    function localNickForgetWho()");
    ok(!/localNickForgetWho\(\)/.test(save), "saving throws the person away, so the page goes blank again");
    ok(/localNickGet\(guildId, userId\) === clean/.test(save), "saving claims success without reading the name back");
    ok(/localNickRedraw\(/.test(save), "the message it came from is never redrawn");
});

let failed = 0;
for (const [name, fn] of checks) {
    try { fn(); console.log("PASS " + name); }
    catch (error) { failed++; console.log("FAIL " + name + "\n     " + error.message); }
}
if (failed) { console.log("local_nick_save: " + failed + " of " + checks.length + " failed"); process.exit(1); }
console.log("local_nick_save: PASS");
