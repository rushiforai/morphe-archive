// You bar shortcuts and Junk cleanup.
//
// Better You bar and Better friend list put buttons into Discord's You bar; Junk cleanup leaves out the rows
// Discord already draws. What is held to here, because none of it throws when it is wrong — the buttons just do
// not appear and the rows just stay:
//   - the You bar hook is attached, and only when one of the two features is on;
//   - the bar keeps every child Discord drew and adds exactly one strip of buttons;
//   - a feature that adds nothing leaves the bar exactly as it was (no empty strip, no clone);
//   - the friend count comes from Discord's own store, and is left out when the store is not ready;
//   - a route Discord refuses falls back instead of doing nothing;
//   - Junk cleanup hides its own list without Remove anything being on, and each switch owns its rows.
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

// A tiny React that records what was drawn, so the wrapper's output can be read without running React Native.
function makeReact() {
    const React = {
        isValidElement: (node) => node && typeof node === "object" && node.type !== undefined,
        createElement: (type, props, ...kids) => ({ type, props: Object.assign({}, props, kids.length ? {children: kids.length === 1 ? kids[0] : kids} : {}), kids }),
        Children: {
            toArray: (node) => {
                if (node == null) return [];
                if (Array.isArray(node)) return node.slice();
                return [node];
            },
        },
        cloneElement: (node, props, kids) => ({ type: node.type, props: Object.assign({}, node.props, props, {children: kids}), cloned: true, kids }),
        Fragment: "Fragment",
    };
    return React;
}

function makeEnv(options) {
    options = options || {};
    const navigated = [], opened = [];
    const features = Object.assign({betterYouBar:false, betterFriendList:false, junkCleanup:false}, options.features);
    const settings = Object.assign({betterYouBarSettings:true, betterYouBarFavorites:true, betterFriendListCount:true,
        junkShop:true, junkQuests:true, junkGift:true, junkCalls:true, hideAnythingSpots:"", hideAnything:false}, options.settings);
    const ctx = {
        JSON, Promise, Date, Math, String, Number, Array, Object, RegExp, Error, Set, Map, console,
        React: makeReact(),
        RN: { Pressable: "Pressable", Text: "Text", View: "View" },
        features, settings,
        useSettings: () => {},
        enabled: (key) => !!(features[key] && settings[key] !== false),
        tr: (text) => String(text),
        pl: (n, one, other) => String(n === 1 ? one : other).replace("{n}", String(n)),
        el: function (type, props) {
            const n = arguments.length;
            return ctx.React.createElement.apply(ctx.React, Array.prototype.slice.call(arguments));
        },
        inspectedExport: (id, name) => {
            if (id === 5073) return () => options.navigation === "none" ? null : {navigate: (route) => navigated.push(route)};
            if (id === 1114) return (path) => opened.push(path);
            if (id === 14782) return options.onlineStore === undefined ? null : options.onlineStore;
            if (id === 4910) return () => "FriendsIcon";
            if (id === 7368) return () => "SettingsIcon";
            if (id === 13769) return () => "BookmarkOutlineIcon";
            if (id === 17537) return "YouBarButton";
            if (id === 16140) return 20;
            return null;
        },
        japatchIcon: null,
        reviewUI: () => ({ActionSheet:"ActionSheet", showSheet: (options) => opened.push(options.key),
            simpleSheet: (options) => opened.push(options.key)}),
        openBookmarks: () => opened.push("bookmarks"),
        hideSpotCache: null,
        hiddenSpots: () => new Set((settings.hideAnythingSpots || "").split(",").filter(Boolean)),
        HIDE_SPOTS: [["you.nitro"], ["you.shop"], ["you.quests"], ["you.questBanner"], ["chat.gift"], ["profile.call"]],
    };
    vm.createContext(ctx);
    // The shortcuts live with the You bar's own section, which is written before the buttons that are added to the
    // bar itself; the state they share (`youBar`) is set up by the first slice.
    vm.runInContext(slice("    // ---- You bar shortcuts", "    // ---- Last online (item: who was online when) ---") +
        "\nthis.youBarFriendCount = youBarFriendCount; this.youBarModuleHook = youBarModuleHook; " +
        "this.youBarShortcutRows = youBarShortcutRows; this.youBarShortcuts = youBarShortcuts; " +
        "this.YouBarShortcutsButton = YouBarShortcutsButton; " +
        "this.youBarNavigate = youBarNavigate; this.onlineFriendCount = onlineFriendCount; " +
        "this.junkSpotHidden = junkSpotHidden; this.junkActive = junkActive;", ctx);
    vm.runInContext(slice("    let youBarParts = null;", "    // Account switcher: unlocks") +
        "\nthis.youBarButtons = youBarButtons; this.youBarOwnButtons = youBarOwnButtons; this.youBarOwnChild = youBarOwnChild;", ctx);
    // hideActive and spotHidden live with the rest of the hide helpers, outside the section above.
    vm.runInContext(slice("    function hideActive()", "    function hideEditing()") + "\nthis.hideActive = hideActive; this.spotHidden = spotHidden;", ctx);
    return {ctx, navigated, opened, features, settings};
}

const bar = () => ({type:"View", props:{children:["avatar", "name", "gear"]}});

check("the fly-out pill is gone and the bar itself is hooked once", () => {
    const cases = slice("    function activatePlugins", "    function decorateDefine");
    ok(/case 17506: return youBarModuleHook\(exports\);/.test(cases), "the You bar module is not hooked at all");
    ok(!/appModuleHook|appWithShortcuts|YouBarStrip|youBarWithShortcuts/.test(SOURCE),
        "the floating pill is still in the source, so it can still cover the screen");
    ok(!/case 15590:/.test(cases), "the app container is hooked twice, so the removal bar's case is dead");
    ok(SOURCE.split("case 15590: return hookComponent(exports, appWithHideBar);").length - 1 === 1,
        "the removal bar lost the app container");
    ok(/case 17538: return \(features\.youBarSettings \|\| features\.accountSwitcher \|\| features\.betterYouBar \|\| features\.betterFriendList\)/.test(cases),
        "the bar wrapper does not run for the two new features");
});

check("the bar gets one JaPatch button, and Discord's own are kept", () => {
    const {ctx} = makeEnv({features:{betterYouBar:true, youBarSettings:true, betterFriendList:true}});
    const drawn = ctx.youBarButtons(function () { return {type:"Bell"}; }, null, [{hasNameplate:false}]);
    eq(drawn.kids[0].type, "Bell", "Discord's own button was dropped");
    // One, not three: every extra button takes width from the account name beside it, and with three the name was
    // squeezed out of the bar entirely.
    eq(drawn.kids.length, 2, "more than one button was added to the bar");
    eq(drawn.kids[1].type.name, "YouBarShortcutsButton", "the wrong button was added");
    eq(drawn.kids[1].type({hasNameplate:false}).type, "YouBarButton", "the shortcut is not a bar button");
    eq(ctx.youBarOwnButtons(), ["japatch"], "which buttons the bar was asked for");
    eq(drawn.kids[1].props.style, undefined, "the button is stretched to fill the bar");
});

check("the button holds one row per switch, and a single row needs no sheet", () => {
    const both = makeEnv({features:{betterYouBar:true, youBarSettings:true, betterFriendList:true, lastOnline:true}});
    eq(both.ctx.youBarShortcutRows().map(row => row.key), ["settings", "friends", "bookmarks", "lastonline"], "the rows behind the button");
    both.ctx.youBarShortcuts();
    eq(both.opened.filter(x => x === "JaPatchYouBar").length, 1, "the list was not opened");

    const only = makeEnv({features:{betterFriendList:true}});
    eq(only.ctx.youBarShortcutRows().map(row => row.key), ["friends"], "a switched-off row is still in the list");
    only.ctx.youBarShortcuts();
    eq(only.navigated, ["friends"], "a one-row button opened a list instead of doing the row");
    eq(only.opened, [], "a one-row button opened a sheet");

    const empty = makeEnv({features:{}});
    eq(empty.ctx.youBarOwnButtons(), [], "a button was added with every feature off");
    eq(empty.ctx.youBarButtons(function () { return {type:"Bell"}; }, null, [{}]).kids.length, 1, "something was added to the bar");
    const off = makeEnv({features:{betterYouBar:true}, settings:{betterYouBarSettings:false, betterYouBarFavorites:false}});
    eq(off.ctx.youBarOwnButtons(), [], "a switched-off row still drew the button");
});

check("the button listens to its settings, so a picked icon actually changes it", () => {
    // Without a subscription the button is drawn once: the icon stayed on the grid whatever was picked.
    const button = slice("    function YouBarShortcutsButton(props) {", "    // Friends, with how many of them are online");
    ok(/useYouBarSettings\(\);/.test(button), "the button does not subscribe to its settings");
    ok(/useSettings\(key\)/.test(slice("    function useYouBarSettings() {", "    function YouBarShortcutsButton(props) {")), "nothing is subscribed to");
    const styles = slice("    const YOU_BAR_STYLES", "    function youBarShortcutIcon()");
    for (const key of ["grid", "gear", "friends", "bookmarks"]) ok(new RegExp(key + ":\\[").test(styles), key + " is not one of the icons");
    ok(/settings\.betterYouBarIcon/.test(slice("    function youBarShortcutIcon()", "    function YouBarShortcutsButton(props) {")), "the picked icon is never read");
});

check("the friend count is Discord's, and is left out when Discord has none", () => {
    const known = makeEnv({features:{betterFriendList:true}, onlineStore:{getOnlineFriendCount: () => 7}});
    eq(known.ctx.onlineFriendCount(), 7, "the store's own count");
    eq(known.ctx.youBarFriendCount(), 7, "the number the Friends row draws");
    const friends = known.ctx.youBarButtons(function () { return {type:"Bell"}; }, null, [{}]).kids[1];
    eq(friends.type({hasNameplate:false}).props.icon.type.name, "YouBarCountIcon", "the bar button has no icon");
    const unknown = makeEnv({features:{betterFriendList:true}, onlineStore:null});
    eq(unknown.ctx.onlineFriendCount(), null, "no count when the store is not ready");
    eq(unknown.ctx.youBarFriendCount(), null, "a made-up number was drawn");
    const off = makeEnv({features:{betterFriendList:true}, settings:{betterFriendListCount:false}, onlineStore:{getOnlineFriendCount: () => 7}});
    eq(off.ctx.youBarFriendCount(), null, "the count was drawn after it was switched off");
});

check("a route Discord refuses falls back instead of doing nothing", () => {
    const nav = makeEnv({features:{betterYouBar:true}, navigation:"none"});
    nav.ctx.youBarNavigate("friends", "/channels/@me");
    eq(nav.navigated, [], "navigation happened without a navigator");
    eq(nav.opened, ["/channels/@me"], "the fallback path was not used");
    const real = makeEnv({features:{betterYouBar:true}});
    real.ctx.youBarNavigate("settings", null);
    eq(real.navigated, ["settings"], "the route was not asked for");
});

check("Junk cleanup hides its own rows without Remove anything", () => {
    const {ctx, settings} = makeEnv({features:{junkCleanup:true}});
    eq(ctx.hideActive(), true, "the hide helpers stay off with only Junk cleanup on");
    for (const key of ["you.nitro", "you.shop", "you.quests", "you.questBanner", "chat.gift", "profile.call", "dm.call", "dm.video"])
        eq(ctx.junkSpotHidden(key), true, key + " is not cleaned up");
    eq(ctx.junkSpotHidden("chat.attach"), false, "a row nobody asked about was hidden");
    eq(ctx.junkSpotHidden("dm.search"), false, "the search button was taken for a call button");
    settings.junkGift = false;
    eq(ctx.junkSpotHidden("chat.gift"), false, "the gift switch does not own its row");
    eq(ctx.junkSpotHidden("dm.call"), true, "one switch turned off another");
    settings.junkCalls = false;
    eq(ctx.junkSpotHidden("dm.call"), false, "the call and video buttons stay with their switch off");
    eq(ctx.junkSpotHidden("dm.video"), false, "the video button stays with its switch off");
    const off = makeEnv({features:{junkCleanup:false}});
    eq(off.ctx.junkSpotHidden("you.nitro"), false, "rows are hidden with the feature off");
});

check("the walk that leaves rows out runs for Junk cleanup too", () => {
    // hideTree() only walked the tree when Remove anything had saved spots or its removal mode was on, so Junk
    // cleanup's own list was never applied: the switches saved and nothing moved.
    ok(/edit \|\| settings\.hideAnythingSpots \|\| junkActive\(\) \? hideWalk/.test(SOURCE), "the walk still only runs for Remove anything");
    const on = makeEnv({features:{junkCleanup:true}});
    eq(on.ctx.junkActive(), true, "no junk switch is read at all");
    on.settings.junkGift = false; on.settings.junkQuests = false; on.settings.junkShop = false; on.settings.junkCalls = false;
    eq(on.ctx.junkActive(), false, "the walk runs with every switch off");
    eq(makeEnv({features:{}}).ctx.junkActive(), false, "the walk runs with the feature off");
});

check("each module JaPatch hooks is asked for once, so no case is dead", () => {
    const cases = slice("    function activatePlugins", "    function decorateDefine");
    for (const id of ["17143", "17506", "17538", "7158"]) {
        const times = cases.split("case " + id + ":").length - 1;
        eq(times, 1, "case " + id + " appears this many times:");
    }
    eq(cases.split("case 15590:").length - 1, 0, "the app container is hooked in this switch too");
});

check("the hide helpers run when Junk cleanup is on, and the editing mode stays Remove anything's", () => {
    ok(/features\.hideAnything \|\| features\.junkCleanup\) && HIDE_HOOKED\[id\]/.test(SOURCE), "the Remove anything hooks are not shared");
    ok(/function hideEditing\(\) \{ return hideEdit\.on && enabled\("hideAnything"\); \}/.test(SOURCE), "Junk cleanup can enter removal mode");
    ok(/function hideActive\(\) \{ return enabled\("hideAnything"\) \|\| !!features\.junkCleanup; \}/.test(SOURCE), "hideActive does not answer for both");
    ok(/function spotHidden\(key\) \{ return junkSpotHidden\(key\) \|\|/.test(SOURCE), "spotHidden does not ask Junk cleanup first");
    // The hide hooks listen for "hideAnything"; a Junk cleanup switch must wake them or nothing redraws.
    ok(/const shared = owner === "junkCleanup" \? "hideAnything" : null;/.test(SOURCE), "a Junk cleanup switch does not wake the hide hooks");
    ok(/shared && entry\.key === shared/.test(SOURCE), "the hide hooks are not woken");
});

(async () => {
    for (const [name, fn] of checks) {
        try { await fn(); console.log("PASS " + name); }
        catch (error) { failures++; console.log("FAIL " + name + " - " + error.message); }
    }
    console.log(failures ? `you_bar_junk: FAIL (${failures})` : "you_bar_junk: PASS");
    process.exit(failures ? 1 : 0);
})();
