const assert = require("assert");
const fs = require("fs");
const path = require("path");
const vm = require("vm");

const pluginsDir = path.join(__dirname, "..");
const files = fs.readdirSync(pluginsDir).filter(f => f.endsWith(".js")).sort();
assert(files.length >= 6, "Expected at least 6 starter plugins");

const storage = { "wordFilter.words": ["spoilerword"], "macros.custom": { ";hi": "hello phoenix" } };
const hooks = {};
const commands = {};
const logs = [];

const listeners = {};
const bc = {
    version: "0.1.0-lab",
    abi: "node-mock",
    runtime: "quickjs-ng",
    log: (lvl, tag, msg) => logs.push({ lvl, tag, msg }),
    storage: {
        get: (k, d) => (Object.prototype.hasOwnProperty.call(storage, k) ? storage[k] : d),
        set: (k, v) => { storage[k] = v; return true; }
    },
    on: (ev, fn) => {
        if (!listeners[ev]) listeners[ev] = [];
        listeners[ev].push(fn);
        return () => {};
    },
    hook: (target, spec) => {
        if (!hooks[target]) hooks[target] = [];
        hooks[target].push(spec);
        return () => {};
    },
    commands: {
        register: (name, fn) => { commands[name] = fn; },
        run: (name, args) => commands[name] && commands[name](args)
    }
};

function runBefore(target, input) {
    let cur = input;
    for (const h of hooks[target] || []) {
        if (typeof h.before === "function") cur = h.before(cur);
    }
    return cur;
}

const ctx = vm.createContext({ bc, console, Date, Math, RegExp, Object, Array, String, Number, decodeURIComponent });
for (const file of files) {
    const src = fs.readFileSync(path.join(pluginsDir, file), "utf8");
    vm.runInContext(src, ctx, { filename: file });
}

// clean-links + fix-embeds + text-macros
const sent = runBefore("message.send", "https://x.com/user/status/123?utm_source=abc&keep=1 :shrug: ;hi");
assert.strictEqual(sent, "https://fxtwitter.com/user/status/123?keep=1 ¯\\_(ツ)_/¯ hello phoenix");

// clean-links must preserve Discord CDN emojis/stickers
const cdn = "https://cdn.discordapp.com/emojis/123456.webp?size=96&quality=lossless";
assert.strictEqual(runBefore("message.send", cdn), cdn);

// reveal-masked-links flags deceptive links, exempts Discord CDN emoji/sticker paths
assert.strictEqual(
    runBefore("message.render", "[free nitro](https://evil.example/claim)"),
    "[free nitro](https://evil.example/claim) (↗ evil.example)"
);
assert.strictEqual(
    runBefore("message.render", "[emoji](https://cdn.discordapp.com/emojis/12345.webp?size=96)"),
    "[emoji](https://cdn.discordapp.com/emojis/12345.webp?size=96)"
);

// word-filter wraps configured word
assert.strictEqual(runBefore("message.render", "watch out spoilerword here"), "watch out ||spoilerword|| here");

// timestamp-builder command
const ts = bc.commands.run("ts", { offsetSec: 60, style: "R" });
assert(/^<t:\d+:R>$/.test(ts), "Expected <t:unix:R>, got " + ts);

// silent-messages (disabled by default, prefixes @silent when enabled)
assert.strictEqual(runBefore("message.send", "hello"), "hello");
storage["silentMessages.enabled"] = true;
assert.strictEqual(runBefore("message.send", "hello"), "@silent hello");
assert.strictEqual(runBefore("message.send", "@silent already"), "@silent already");
storage["silentMessages.enabled"] = false;

// split-messages command
const chunks = JSON.parse(bc.commands.run("split", { text: "word ".repeat(120).trim(), limit: 250 }));
assert(Array.isArray(chunks) && chunks.length >= 2 && chunks.every(c => c.length <= 250), "Expected valid split chunks");

// anti-tracking-headers strips marketing params while preserving Discord CDN
assert.strictEqual(
    runBefore("message.render", "https://example.com/a?mc_cid=1&keep=2"),
    "https://example.com/a?keep=2"
);
assert.strictEqual(runBefore("message.render", cdn), cdn);

// quick-replies command and /qr send expansion
assert.strictEqual(bc.commands.run("qr", { key: "brb" }), "Be right back!");
assert.strictEqual(runBefore("message.send", "/qr omw"), "On my way!");

// no-typing-notice toggle
assert.strictEqual(bc.commands.run("typing-guard", {}), "off");
assert.strictEqual(bc.commands.run("typing-guard", { enabled: true }), "on");
assert.strictEqual(bc.commands.run("typing-guard", { enabled: false }), "off");

// format-helpers commands
assert.ok(bc.commands.run("lenny", {}).length > 0);
assert.strictEqual(bc.commands.run("code", { lang: "js", text: "1+1" }), "```js\n1+1\n```");

// spoiler-guard wraps configured term
storage["spoilerGuard.terms"] = ["secretword"];
assert.strictEqual(runBefore("message.send", "this is secretword ok"), "this is ||secretword|| ok");
assert.strictEqual(runBefore("message.send", "already ||secretword|| ok"), "already ||secretword|| ok");
storage["spoilerGuard.terms"] = [];

// smart-quotes (disabled by default, converts -- and ... when enabled)
assert.strictEqual(bc.commands.run("smart-quotes", {}), "off");
assert.strictEqual(bc.commands.run("smart-quotes", { enabled: true }), "on");
assert.strictEqual(runBefore("message.send", "wait... yes--ok"), "wait\u2026 yes\u2014ok");
assert.strictEqual(bc.commands.run("smart-quotes", { enabled: false }), "off");

// code-fence-lang /json command
assert.strictEqual(bc.commands.run("json", { text: '{"a":1}' }), '```json\n{\n  "a": 1\n}\n```');

// link-preview-hint tags shortened URLs
assert.strictEqual(
    runBefore("message.render", "see https://bit.ly/abc123"),
    "see https://bit.ly/abc123 [short-link]"
);

// event-logger plugin receives phoenix.event
const beforeLogs = logs.length;
for (const fn of listeners["phoenix.event"] || []) fn({ kind: "launch", detail: "MainPhoenix" });
assert(logs.length === beforeLogs + 1 && logs[logs.length - 1].tag === "ph:launch", "Expected event-logger to record ph:launch");

// zalgo-cleaner trims excessive combining marks while preserving normal accents
assert.strictEqual(runBefore("message.render", "a\u0301\u0302\u0303\u0304\u0305"), "a\u0301\u0302");
assert.strictEqual(runBefore("message.render", "caf\u00e9"), "caf\u00e9");

// unicode-confusables flags punycode domains
assert.strictEqual(
    runBefore("message.render", "check https://xn--d1acpjx3f.example/login"),
    "check https://xn--d1acpjx3f.example/login (\u26a0 punycode)"
);

// invite-sanitizer extracts clean invite URL
assert.strictEqual(bc.commands.run("invite", { url: "https://discord.com/invite/bettercord?utm=1" }), "https://discord.gg/bettercord");
assert.strictEqual(bc.commands.run("invite", { url: "not an invite" }), "");

// ping-guard neutralizes @everyone/@here only when enabled
assert.strictEqual(runBefore("message.send", "hi @everyone"), "hi @everyone");
assert.strictEqual(bc.commands.run("ping-guard", { enabled: true }), "on");
assert.strictEqual(runBefore("message.send", "hi @everyone and @here"), "hi @\u200beveryone and @\u200bhere");
assert.strictEqual(bc.commands.run("ping-guard", { enabled: false }), "off");

// markdown-table-hint /quote formatter
assert.strictEqual(bc.commands.run("quote", { text: "line 1\nline 2", author: "Bob" }), "> line 1\n> line 2\n> \u2014 *Bob*");

// shortcodes-extra commands
assert.ok(bc.commands.run("tableflip", {}).length > 0);
assert.ok(bc.commands.run("unflip", {}).length > 0);
assert.ok(bc.commands.run("disapprove", {}).length > 0);

// hidden-chars-strip removes zero-width chars
assert.strictEqual(runBefore("message.render", "he\u200bllo\ufeff!"), "hello!");
assert.strictEqual(runBefore("message.send", "te\u2060st\u200d"), "test");

// tone-indicators appends inline meaning
assert.strictEqual(runBefore("message.render", "oh sure /s"), "oh sure /s (sarcastic)");
assert.strictEqual(runBefore("message.render", "plain message"), "plain message");

// scam-link-guard flags lookalikes while leaving legit domains alone
assert.strictEqual(runBefore("message.render", "https://discord.com/app"), "https://discord.com/app");
assert.strictEqual(runBefore("message.render", "https://disc0rd.com/nitro"), "https://disc0rd.com/nitro [\u26a0 scam lookalike]");

// calc-cmd evaluates arithmetic safely without eval()
assert.strictEqual(runBefore("message.send", "/calc (2 + 3) * 4"), "(2 + 3) * 4 = 20");
assert.strictEqual(runBefore("message.send", "/calc 10 / 4"), "10 / 4 = 2.5");

// unit-convert converts common units offline
assert.strictEqual(runBefore("message.send", "/convert 100 c"), "100 \u00b0C = 212 \u00b0F");
assert.strictEqual(runBefore("message.send", "/convert 10 mi"), "10 mi = 16.09 km");

// dice-roll /roll and /flip
assert.match(runBefore("message.send", "/flip"), /^Coin flip: (Heads|Tails)$/);
assert.match(runBefore("message.send", "/roll 2d6"), /^Rolled 2d6: \[\d+, \d+\] = \d+$/);

// color-hex-preview annotates standalone hex codes with RGB
assert.strictEqual(runBefore("message.render", "color #5865F2"), "color #5865F2 [rgb(88,101,242)]");

// md-decode-cmd offline /rot13 and /hex
assert.strictEqual(runBefore("message.send", "/rot13 Hello"), "Uryyb");
assert.strictEqual(runBefore("message.send", "/hex Hi"), "48 69");

// spoiler-count-hint annotates 2+ spoilers
assert.strictEqual(runBefore("message.render", "||a|| and ||b||"), "||a|| and ||b|| [2 spoilers]");
assert.strictEqual(runBefore("message.render", "only ||one||"), "only ||one||");

console.log(`phoenix plugin smoke: ALL PASSED (${files.length} plugins, ${logs.length} logs)`);
