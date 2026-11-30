// The Nicknames hold-menu row: which server and which person it is for.
//
// The row was offered only when the *message* carried its own server, and Discord's messages usually carry the channel
// instead: the channel knows the server. The row therefore never appeared, while the page it opens said "hold a message
// and pick Nickname". Held to here:
//   - the server comes from the message when it has one, and from its channel when it does not;
//   - a DM (no server anywhere) and a webhook get no row;
//   - the person comes from the author, whichever of Discord's two shapes the sheet hands over.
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

const CHANNELS = {g1: {id: "g1", guild_id: "100"}, d1: {id: "d1"}};

function makeEnv() {
    const ctx = {
        JSON, String, Number, Object, Array, Error, console,
        // inspectedExport answers the export itself, the way ChannelStore is reached everywhere else.
        inspectedExport: (id, name) => id === 2068 ? {getChannel: (channelId) => CHANNELS[channelId] || null} : null,
        rawId: (value) => /^\d+$/.test(String(value)) && String(value) !== "0",
    };
    vm.createContext(ctx);
    vm.runInContext(slice("    // The message itself often carries no server", "    function localNickRow") +
        "\nthis.messageGuildId = messageGuildId; this.messageAuthorId = messageAuthorId;", ctx);
    return ctx;
}

check("the server comes from the message, or from the channel it is in", () => {
    const ctx = makeEnv();
    eq(ctx.messageGuildId({guild_id: "100", channel_id: "g1"}), "100", "the message's own server");
    eq(ctx.messageGuildId({channel_id: "g1"}), "100", "the server of the channel");
    eq(ctx.messageGuildId({channelId: "g1"}), "100", "the server of the channel, camelCase");
    eq(ctx.messageGuildId({channel_id: "d1"}), "", "a DM has no server");
    eq(ctx.messageGuildId({}), "", "a message with no channel");
    eq(ctx.messageGuildId(null), "", "no message at all");
});

check("the person comes from the author, in either shape", () => {
    const ctx = makeEnv();
    eq(ctx.messageAuthorId({author: {id: "42"}}), "42", "the author object");
    eq(ctx.messageAuthorId({authorId: "42"}), "42", "a bare author id");
    eq(ctx.messageAuthorId({author_id: "42"}), "42", "snake_case");
    eq(ctx.messageAuthorId({}), "", "no author");
});

check("the page keeps the person it was opened for, and says when a name is saved", () => {
    // The page cleared the pair from an effect, so the field it draws from that pair disappeared before anyone could
    // type: tapping the menu row opened a page that looked empty.
    const page = slice("    function LocalNickSettings() {", "    function localNickServer(guildId)");
    ok(!/localNickForgetWho\(\)[\s\S]{0,40}\},\s*\[\]\)/.test(page), "the page clears who it was opened for by itself");
    ok(/localNickSaveFor\(guildId, userId, typed\)/.test(page), "Save does not store what was typed");
    ok(/localNickForgetWho\(\)/.test(page), "there is no way to leave without saving");
    ok(/disabled:!canSave/.test(page), "Save is pressable with an empty box");
    const save = slice("    function localNickSaveFor(guildId, userId, name) {", "    function localNickForgetWho() {");
    ok(/localNickSet\(guildId, userId, clean\)/.test(save), "Save does not store the name");
    ok(!/localNickForgetWho\(\)/.test(save), "Save throws the person away");
    ok(/Nickname saved/.test(save), "Save says nothing when it works");
    const row = slice("    function localNickRow(orig, self, args)", "    // A menu row cannot type by itself");
    ok(/openLocalNickSheet\(guildId, userId\)/.test(row), "the row does not open the page for that person");
});

check("the row is only added for a real person in a real server", () => {
    const row = slice("    function localNickRow(orig, self, args)", "    // A menu row cannot type by itself");
    ok(/messageGuildId\(message\)/.test(row), "the row does not ask the channel for the server");
    ok(/!rawId\(guildId\) \|\| !rawId\(userId\) \|\| message\.webhookId/.test(row), "a webhook or a DM can still get a row");
    ok(/localNick\.added\+\+/.test(row), "nothing counts the rows it adds");
    ok(/selectModules\(\[9978, 2068, 1392\]\)/.test(SOURCE), "the channel and user stores are not selected");
});

(async () => {
    for (const [name, fn] of checks) {
        try { await fn(); console.log("PASS " + name); }
        catch (error) { failures++; console.log("FAIL " + name + " - " + error.message); }
    }
    console.log(failures ? `nickname_row: FAIL (${failures})` : "nickname_row: PASS");
    process.exit(failures ? 1 : 0);
})();
