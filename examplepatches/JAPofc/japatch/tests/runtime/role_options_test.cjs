// Role options: a Copy roles button at the end of the roles list on a profile.
//
// What was wrong before: the button was put on the exported RoleItem chip, but the card that draws a profile's roles
// calls its chip component *inside* module 7158, so the exported one is never rendered and nothing appeared on any
// profile. The card itself is exported as `default`, so the button is drawn after the card instead. Held to here:
//   - the card's default export is what is wrapped, and only when it really carries a guild and a person;
//   - the roles come from Discord's own stores (member ids, then role records), never guessed;
//   - the text is one role per line, name first and the colour only when the role has one;
//   - the clipboard, a haptic and a toast all happen, and a role list that has not loaded says so;
//   - the module is hooked once, and the settings page reports whether the card was found.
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

function makeEnv(features, stores) {
    stores = stores || {};
    const copied = [], toasts = [], haptics = [];
    const React = {
        isValidElement: () => true,
        createElement: (type, props, ...kids) => ({ type, props: Object.assign({}, props), kids }),
    };
    const ctx = {
        JSON, Promise, Date, Math, String, Number, Array, Object, RegExp, Error, Set, Map, console,
        React,
        RN: { Pressable: "Pressable", View: "View", Text: "Text", Clipboard: { setString: (text) => copied.push(text) } },
        features: Object.assign({roleOptions: false}, features),
        settings: {},
        enabled: (key) => !!ctx.features[key],
        tr: (text, vars) => String(text).replace(/\{(\w+)\}/g, (all, key) => vars && vars[key] !== undefined ? String(vars[key]) : all),
        el: function (type, props) { return ctx.React.createElement.apply(ctx.React, arguments); },
        haptic: (kind) => haptics.push(kind),
        reviewUI: () => ({clipboard: null}),
        reviewToast: (ui, text) => toasts.push(text),
        japatchIcon: () => () => null,
        rowIcon: () => () => null,
        // inspectedExport(id, name) answers the export itself, the way Discord's stores are reached everywhere else.
        inspectedExport: (id, name) => {
            if (id === 2128) return stores.members || null;
            if (id === 2122) return stores.roles || null;
            return null;
        },
        useSettings: () => {},
    };
    vm.createContext(ctx);
    vm.runInContext(slice("    // ---- Role options (item: what you can do with a role)", "    function RoleOptionsSettings") +
        "\nthis.rolesForUser = rolesForUser; this.rolesText = rolesText; this.copyRoleText = copyRoleText; " +
        "this.rolesCardCopy = rolesCardCopy; this.RoleCopyRow = RoleCopyRow; this.roleOptions = roleOptions;", ctx);
    return {ctx, copied, toasts, haptics};
}

const MEMBERS = {getMember: (guildId, userId) => userId === "u1"
    ? {roles: ["r1", "r2", "r3", "r4"]} : null};
const ROLE_RECORDS = {
    r1: {id: "r1", name: "Mod", color: 0x5865f2, icon: "ab12cd"},
    r2: {id: "r2", name: "Members", color: 0},
    r3: {id: "r3", name: "Minecraft", colorString: "#57f287", unicodeEmoji: "🪓"},
    r4: {id: "r4", name: "Booster", color: 0},
};
const ROLES = {getRole: (guildId, id) => ROLE_RECORDS[id] || null};
const TEXT = "Mod  ·  #5865f2  ·  icon:ab12cd  ·  id:r1\nMembers  ·  id:r2\nMinecraft  ·  #57f287  ·  emoji:🪓  ·  id:r3\nBooster  ·  id:r4";
const card = () => ({ type:"View", props:{children:["chip", "chip"]} });

check("the roles come from Discord's own stores, and only for a real person", () => {
    const {ctx} = makeEnv({roleOptions:true}, {members:MEMBERS, roles:ROLES});
    eq(ctx.rolesForUser("g1", "u1").map(role => role.name), ["Mod", "Members", "Minecraft", "Booster"], "the roles of that person");
    eq(ctx.rolesForUser("g1", "nobody"), [], "roles for a person Discord does not know");
    eq(ctx.rolesForUser("", "u1"), [], "roles without a server");
    const notReady = makeEnv({roleOptions:true}, {members:null, roles:ROLES});
    eq(notReady.ctx.rolesForUser("g1", "u1"), [], "roles were invented while the member store was empty");
});

check("the copied text is one role per line: name, colour, icon, emoji and id", () => {
    const {ctx} = makeEnv({roleOptions:true}, {members:MEMBERS, roles:ROLES});
    eq(ctx.rolesText(ctx.rolesForUser("g1", "u1")), TEXT, "the text, with icon, emoji and id");
    eq(ctx.rolesText([]), "", "an empty list");
});

check("the button is drawn after the card, and only when there is someone to draw it for", () => {
    const {ctx} = makeEnv({roleOptions:true}, {members:MEMBERS, roles:ROLES});
    const original = card();
    const wrapped = ctx.rolesCardCopy(function () { return original; }, null, [{guildId:"g1", userId:"u1"}]);
    eq(wrapped.kids[0], original, "Discord's own card was redrawn");
    eq(wrapped.kids[1].type.name, "RoleCopyRow", "the copy button is not after the card");
    eq(ctx.roleOptions.drawn, 1, "the page is not told the button was drawn");
    eq(ctx.rolesCardCopy(function () { return original; }, null, [{guildId:"g1"}]), original, "a card with no person was wrapped");
    eq(ctx.rolesCardCopy(function () { return original; }, null, [{}]), original, "a card with no server was wrapped");
    const off = makeEnv({roleOptions:false}, {members:MEMBERS, roles:ROLES});
    eq(off.ctx.rolesCardCopy(function () { return original; }, null, [{guildId:"g1", userId:"u1"}]), original, "the card was wrapped with the feature off");
});

check("the button copies, the clipboard and the toast say so, and an empty list says why", () => {
    const {ctx, copied, toasts, haptics} = makeEnv({roleOptions:true}, {members:MEMBERS, roles:ROLES});
    const row = ctx.RoleCopyRow({guildId:"g1", userId:"u1"});
    eq(row.type, "Pressable", "the button is not pressable");
    eq(row.props.accessibilityLabel, "Copy roles", "the button does not say what it does");
    row.props.onPress();
    eq(copied, [TEXT], "what reached the clipboard");
    eq(toasts, ["Copied"], "what the user was told");
    eq(haptics, ["SELECTION"], "the copy has no haptic");
    const empty = makeEnv({roleOptions:true}, {members:null, roles:ROLES});
    empty.ctx.RoleCopyRow({guildId:"g1", userId:"u1"}).props.onPress();
    eq(empty.copied, [], "an empty list was copied as an empty clipboard");
    eq(empty.toasts, ["Roles are not loaded yet."], "an empty list said nothing");
});

check("the card is hooked once, and the page reports what happened", () => {
    const cases = slice("    function activatePlugins", "    function decorateDefine");
    ok(/case 7158: return rolesCardModuleHook\(exports\);/.test(cases), "the roles card case does not use its hook");
    eq(cases.split("case 7158:").length - 1, 1, "the module is handled twice, so one case is dead");
    const hook = slice("    function rolesCardModuleHook(exports)", "    function RoleOptionsSettings");
    ok(/roleOptions\.found = true/.test(hook), "nothing records that the card was found");
    ok(/hookComponent\(exports, rolesCardCopy\)/.test(hook), "the card is not the export that is wrapped");
    ok(!/roleItemOptions/.test(SOURCE), "the chip wrapper that never runs is still in the source");
    ok(/if \(features\.roleOptions\) selectModules\(\[7158, 2122, 2128, 6393, 5141, 5207\]\)/.test(SOURCE), "the modules are not selected");
});

check("the feature is switched on, listed and translated like the rest", () => {
    ok(/roleOptions:false,/.test(SOURCE), "roleOptions is not in the defaults");
    ok(/key === "roleOptions" \? "roleOptions"/.test(SOURCE), "roleOptions has no owner rule");
    ok(/roleOptions:\[6393, "ClipboardListIcon"\]/.test(SOURCE), "no icon");
    ok(/withOptions\("people", "roleOptions", "JAPATCH_ROLEOPTIONS"/.test(SOURCE), "no row on the Features list");
});

(async () => {
    for (const [name, fn] of checks) {
        try { await fn(); console.log("PASS " + name); }
        catch (error) { failures++; console.log("FAIL " + name + " - " + error.message); }
    }
    console.log(failures ? `role_options: FAIL (${failures})` : "role_options: PASS");
    process.exit(failures ? 1 : 0);
})();
