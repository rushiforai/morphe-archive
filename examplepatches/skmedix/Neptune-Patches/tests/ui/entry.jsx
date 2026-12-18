// Boots the real Venus runtime (patches/src/main/resources/venus/bootstrap.js, every feature patched in) on a tiny
// stand-in for Metro, then draws one Venus settings page in a phone-wide frame (412 dp, or WIDTH). Driven by the URL:
//   page=VENUS_PLUGINS        the route to draw (VENUS_PLUGINS, VENUS_GENERAL, VENUS_BACKUP, VENUS_LANGUAGE, VENUS_<FEATURE>)
//   on=noDelete,quests        features (or any boolean settings) turned on
//   set={"readAllMode":"dms"} any other saved settings, as JSON
//   fresh=1                   a fresh install: nothing saved yet (shows Start with the essentials)
//   theme=dark|light|midnight|darker   lang=de   search=pin   (search: typed into the Features search bar)
//   log=1                     the Message log and Activity log have made-up entries (page=VENUS_NODELETE_LOG, VENUS_USERNOTIF_LOG)
//   tap=Custom                 taps the element with that accessibility label or text once the page is drawn (a|b taps a, then b)
//   scene=serverMenu|readAll   instead of a settings page, a Discord screen with what Venus adds to it, on made-up
//                              data (tests/ui/scenes.jsx); sheets Venus opens (Server info, Read all) slide up over it
import * as React from "react";
import * as ReactDOM from "react-dom/client";
import * as RNW from "react-native-web";
import * as D from "./discord.jsx";
import * as S from "./scenes.jsx";

const M = window.__venusModules; // bootstrap.js's Metro modules by name (shot.cjs)
import colorsAll from "../../work/discord_colors.json";

const q = new URLSearchParams(location.search);
// Every feature patched in, like selecting every patch in Morphe.
window.__FEATURES = new Proxy({}, { get: (_, k) => typeof k === "string" && k !== "then" });

// Screenshots show the finished state: animations jump to where they end (Venus never depends on them finishing).
const jump = (value, cfg) => ({ start(cb) { try { value.setValue(cfg.toValue); } catch (_) {} if (cb) cb({ finished: true }); }, stop() {} });
const Animated = Object.assign({}, RNW.Animated, { timing: jump, spring: jump,
  sequence: list => ({ start(cb) { list.forEach(a => a.start()); if (cb) cb({ finished: true }); }, stop() {} }) });
const RN = Object.assign({}, RNW, { Animated, Modal: RNW.Modal || (() => null),
  Alert: { alert: (title, body) => console.log("ALERT " + title + " | " + body) },
  LayoutAnimation: { configureNext() {}, create() {}, Presets: {} },
  AccessibilityInfo: { isReduceMotionEnabled: () => ({ then: f => { f(false); return { then() {}, catch() {} }; } }), addEventListener() {} } });

// Discord's file module: the saved settings file comes from the URL, language packs from the repo.
const on = (q.get("on") || "").split(",").filter(Boolean);
// A scene starts with the features it draws turned on (S.SCENE_SETTINGS); on= and set= still win.
const scene = q.get("scene");
if (scene && !S.SCENE_SETTINGS[scene]) console.warn("No scene called " + scene + " (the list is at the top of tests/ui/scenes.jsx)");
const saved = Object.assign({ language: q.get("lang") || "en", setupDone: true }, scene ? S.SCENE_SETTINGS[scene] : null, Object.fromEntries(on.map(k => [k, true])), JSON.parse(q.get("set") || "{}"));
const settingsText = q.get("fresh") === "1" ? null : JSON.stringify(saved);
// installed=<file in work/themes>[,<file>...]: those published themes are installed (the first one in use), as if added
// from their links, so every page and scene draws in that theme's compiled colors (and wallpaper).
const installed = (q.get("installed") || "").split(",").filter(Boolean);
const themesText = installed.length ? Promise.all(installed.map(f => fetch("themes/" + f).then(r => r.text()).then(t => {
  const spec = JSON.parse(t.replace(/^\uFEFF/, "")); spec.url = spec.id = "https://example.com/" + f; return spec; })))
  .then(list => JSON.stringify({ version: 1, active: list[0].id, themes: list })) : null;
// log=1: the Message log and Activity log have a day and a half of made-up entries (Keep deleted messages, User activity notifications).
const H = 3600000, T0 = Date.now(), who = (id, n, h, b) => Object.assign({ id: "12000000000000000" + id, n, h }, b ? { b: 1 } : null);
const alex = who("01", "Alex", "alex"), sam = who("02", "Sam", "sam_"), jordan = who("03", "Jordan", "jordan"), bot = who("09", "Carl-bot", "carlbot", true);
const gn = { g: "1100000000000000001", gn: "Game Night" };
const LOGS = {
  messages: [
    Object.assign({ k: "d", t: T0 - 30 * H, m: "1", u: jordan, x: "anyone else think the new map is way too dark?", c: "11", cn: "general" }, gn),
    Object.assign({ k: "e", t: T0 - 27 * H, m: "2", u: alex, b: "ill be there at 8", x: "ill be there at 9, traffic is awful", c: "12", cn: "plans" }, gn),
    { k: "d", t: T0 - 5 * H, m: "3", u: sam, x: "", f: 2, c: "21", dm: 1, cn: "Sam" },
    Object.assign({ k: "d", t: T0 - 3 * H, m: "4", u: bot, x: "Reminder: game night starts in 30 minutes!", c: "13", cn: "announcements" }, gn),
    Object.assign({ k: "e", t: T0 - 2 * H, m: "5", u: jordan, b: "See you at 6", x: "See you at 7", c: "11", cn: "general" }, gn),
    Object.assign({ k: "d", t: T0 - 0.4 * H, m: "6", u: sam, x: "Oops, wrong chat. Deleting this.", c: "11", cn: "general" }, gn),
  ],
  activity: [
    { k: "s", t: T0 - 26 * H, u: alex, s: "online", p: "offline" },
    Object.assign({ k: "m", t: T0 - 25 * H, m: "7", u: alex, x: "who's up for ranked tonight?", c: "11", cn: "general" }, gn),
    { k: "s", t: T0 - 6 * H, u: jordan, s: "dnd", p: "online" },
    { k: "t", t: T0 - 1.5 * H, u: sam, c: "21", dm: 1, cn: "Sam" },
    { k: "m", t: T0 - 1.4 * H, m: "8", u: sam, x: "did you see the patch notes??", c: "21", dm: 1, cn: "Sam" },
    { k: "s", t: T0 - 0.2 * H, u: sam, s: "idle", p: "online" },
  ],
};
const logText = path => { const m = q.get("log") === "1" && /venus-log-(messages|activity)-\d+\.json$/.exec(path); return m ? JSON.stringify({ version: 1, entries: LOGS[m[1]] }) : null; };
// Local bookmarks: bookmarks=N gives the signed-in account N saved bookmarks (venus-bookmarks.json), shown on Backup and restore.
const bookmarksText = +q.get("bookmarks") > 0 ? JSON.stringify({ version: 1, bookmarks: Array.from({ length: +q.get("bookmarks") }, (_, i) =>
  ({ u: "123456789012345678", c: "110000000000000011", m: String(1300000000000000000n + BigInt(i)), t: Date.now() - i * 3600000 })) }) : null;
const files = { getConstants: () => ({ DocumentsDirPath: "/docs", CacheDirPath: "/cache" }), getSize() {},
  fileExists: path => Promise.resolve(/venus-patches\.json$/.test(path) ? !!settingsText : /venus-bookmarks\.json$/.test(path) ? !!bookmarksText : /venus-themes\.json$/.test(path) ? !!themesText : !!logText(path)),
  readFile: path => /venus-patches\.json$/.test(path) ? Promise.resolve(settingsText) : /venus-bookmarks\.json$/.test(path) && bookmarksText ? Promise.resolve(bookmarksText) : /venus-themes\.json$/.test(path) && themesText ? themesText : logText(path) ? Promise.resolve(logText(path)) : Promise.reject(new Error("none")),
  writeFile: () => Promise.resolve(), getVideoDimensions: () => Promise.resolve(),
  readAsset: name => fetch("i18n/" + name.split(":").pop() + ".json").then(r => r.text()) };

const me = { id: "123456789012345678", username: "venus", globalName: "Venus", avatar: null, premiumType: q.get("nitro") === "0" ? 0 : 2 };
const store = extra => Object.assign({ addChangeListener() {}, removeChangeListener() {} }, extra);
const go = route => { const next = new URLSearchParams(location.search); next.set("page", route); location.search = next.toString(); };
const modules = {
  [M.ReactNative]: React, [M.React]: RN, [M.NativeFileModule]: { default: files },
  [M.DesignText]: { Text: D.Text }, [M.Button]: { Button: D.Button }, [M.FormSwitch]: { FormSwitch: D.FormSwitch }, [M.TableRowIcon]: { TableRowIcon: D.TableRowIcon },
  [M.TableRow]: { TableRow: D.TableRow }, [M.TableRowGroup]: { TableRowGroup: D.TableRowGroup, TableRowGroupTitle: D.TableRowGroupTitle }, [M.TableSwitchRow]: { TableSwitchRow: D.TableSwitchRow },
  [M.TableRadioGroup]: { TableRadioGroup: D.TableRadioGroup }, [M.TableRadioRow]: { TableRadioRow: D.TableRadioRow }, [M.TableCheckboxRow]: { TableCheckboxRow: D.TableCheckboxRow },
  [M.SearchBar]: { SearchBar: D.SearchField }, [M.TextInput]: { TextInput: D.TextInput }, [M.Stack]: { Stack: D.Stack }, [M.createStyles]: { createStyles: D.createStyles },
  [M.ThemeTokens]: { default: { colors: D.colors } }, [M.ThemeContext]: { useThemeContext: () => ({ theme: D.themeName }) },
  [M.UserStore]: { default: store({ getCurrentUser: () => me, getUser: id => id === me.id ? me : null }) },
  [M.RelationshipStore]: { default: store({ getFriendIDs: () => [], getRelationships: () => ({}) }) },
  [M.useStackNavigation]: { useStackNavigation: () => ({ navigate: go }) }, [M.SettingScreens]: { onRouteSettingOnPress: ({ screen }) => go(screen.route) },
  [M.AlertActionCreators]: { default: { show: o => console.log("DIALOG " + o.title + " | " + o.body) } },
  [M.ToastActionCreators]: { default: { open: (key, o) => console.log("TOAST " + (o && o.text)) } },
  [M.showForLaterModal]: { showForLaterModal: type => console.log("FOR LATER " + type) },
  [M.Clipboard]: { Clipboard: { setString() {}, getString: () => Promise.resolve("") } },
  // Voice channel options: the sounds Discord's soundboard store has loaded, one list per server (the servers come from scenes.jsx).
  [M.SoundboardStore]: { default: store({ getSounds: () => SOUNDS }) }, [M.SoundboardConstants]: { DEFAULT_SOUND_GUILD_ID: "0" }, [M.SoundboardActionCreators]: { maybeFetchSoundboardSounds() {} },
};
const sound = (guildId, i, name, emojiName) => ({ soundId: String(100 + i), guildId, name, emojiName, emojiId: null, available: true });
const SOUNDS = q.get("sounds") === "0" ? new Map() : new Map([
  ["0", [["Quack", "\u{1F986}"], ["Airhorn", "\u{1F4E2}"], ["Crickets", "\u{1F997}"], ["Cow", "\u{1F42E}"], ["Wow", "\u{1F62E}"], ["Golf clap", "\u{1F44F}"],
    ["Sad horn", "\u{1F3BA}"], ["Bonk", "\u{1F528}"], ["Ba dum tss", "\u{1F941}"]].map(([name, emoji], i) => sound("0", i, name, emoji))],
  ["1100000000000000002", [["SUS", "\u{1F928}"], ["RAHHH", "\u{1F480}"], ["Cat laughing", "\u{1F63C}"], ["Metal pipe", "\u{1F974}"], ["Yippee", "\u{1F389}"], ["Boing", "\u{1F998}"],
    ["Fart", "\u{1F4A9}"]].map(([name, emoji], i) => sound("1100000000000000002", 20 + i, name, emoji))],
  ["1100000000000000003", [["EXE stopped", "\u274C"], ["Yoda death sound", ""], ["Trololo", "\u{1F921}"]].map(([name, emoji], i) => sound("1100000000000000003", 40 + i, name, emoji))],
]);
Object.assign(modules, S.modules(store, me));
const icons = {};
const fallback = new Proxy({}, { get: (_, k) => typeof k === "string" && /Icon$/.test(k) ? icons[k] || (icons[k] = D.makeIcon(k)) : undefined });

// Metro, minimally: __d runs a factory once and keeps its module; __r reads what Venus left in module.exports.
const defined = {};
global.__r = id => defined[id] ? defined[id].exports : id in modules ? modules[id] : fallback;
global.__d = (factory, id) => { const module = { exports: {} }; defined[id] = module; factory(global, global.__r, null, null, module); };

let registry = null;
// A green wallpaper's Android 12 palettes, for Material You colors (monet=0 acts like a phone without them).
const MONET = JSON.stringify({"accent1":["#ffffff","#f6ffef","#c9ffbe","#b8f1ad","#9cd593","#82b97a","#689e62","#4f834a","#376934","#1e511e","#023909","#002203","#000000"],"accent2":["#ffffff","#f6ffef","#e4f6dc","#d6e8ce","#baccb3","#9fb098","#85957f","#6b7c66","#53634f","#3b4b38","#253423","#111f0f","#000000"],"accent3":["#ffffff","#f4feff","#caf9fe","#bcebf0","#a0cfd4","#85b3b8","#6b989d","#527e83","#38656a","#1e4d52","#00363b","#002022","#000000"],"neutral1":["#ffffff","#fafdf4","#eff2e9","#e0e4da","#c4c8bf","#a9aca4","#8e928a","#747871","#5b6058","#444841","#2d322b","#191d17","#000000"],"neutral2":["#ffffff","#f8fef1","#edf3e6","#dee5d8","#c2c8bd","#a7ada2","#8c9388","#73796f","#5a6057","#424940","#2c322a","#171d16","#000000"]});
// Native color tables Material You sends ("map:..." / "off") are kept for inspection in window.__monet.
window.__monet = [];
window.__tok = name => D.tok(name);
window.__tables = D.tables;
files.getFileHash = uri => {
  if (/^venus-monet-v1:(map:|off)/.test(uri)) { window.__monet.push(uri.slice(15)); return Promise.resolve("on"); }
  return Promise.resolve(/^venus-monet-v1:colors$/.test(uri) && q.get("monet") !== "0" ? MONET : "");
};
let rerender = () => {};
function colorTables() {
  const d = colorsAll;
  D.tables.raw = Object.assign({}, d.raw);
  D.tables.sem = JSON.parse(JSON.stringify(d.sem));
  modules[M.RawColors] = { _private: { RawColors: D.tables.raw } };
  modules[M.SemanticColors] = { _private: { SemanticColors: D.tables.sem } };
  modules[M.SemanticColorExperiments] = { _private: { SemanticColorExperiments: JSON.parse(JSON.stringify(d.exp || {})) } };
  modules[M.ThemeStore] = { default: store({ theme: D.themeName, emitChange() { rerender(); } }) };
}
function boot() {
  colorTables();
  modules[M.SettingRendererConfig] = { SETTING_RENDERER_CONFIG: { ACCOUNT: { type: "route", IconComponent: D.makeIcon("UserCircleIcon") } } };
  modules[M.SettingsList] = { SettingsList: D.makeSettingsList(() => registry) };
  modules[M.SettingScreens] = { toSettingListItems: node => node };
  modules[M.SettingRenderer] = { renderSettingItem: D.makeSettingItem(() => registry) };
  modules[M.SettingBlocklistStore] = { default: D.makeBlocklistStore() };
  modules[M.createSettingsList] = { createList: x => x };
  const define = (id, exports) => global.__d((g, r, i, a, module) => { module.exports = exports; }, id, []);
  define(M.RNEnvironment, { default: () => {} });
  [M.ReactNative, M.React, M.NativeFileModule, M.TableRowGroup, M.TableSwitchRow, M.SettingsList, M.SettingRenderer, M.SettingScreens, M.SettingBlocklistStore, M.createSettingsList, M.SettingRendererConfig, M.RawColors, M.SemanticColors, M.SemanticColorExperiments, M.ThemeStore].concat(S.hooked).forEach(id => define(id, modules[id]));
  defined[M.RNEnvironment].exports.default();
  registry = defined[M.SettingRendererConfig].exports.SETTING_RENDERER_CONFIG;
}

window.__venusStart = function () {
  boot();
  if (q.get("scene")) {
    // Redrawn whenever a theme recompiles the color tables (ThemeStore.emitChange), like Discord's screens.
    function SceneFrame() { const [n, bump] = React.useState(0); rerender = () => bump(x => x + 1); return <S.Scene key={n} name={q.get("scene")} defined={defined} registry={registry} />; }
    ReactDOM.createRoot(document.getElementById("root")).render(<SceneFrame />); return;
  }
  const page = q.get("page") || "VENUS_PLUGINS", node = registry[page];
  if (!node) console.warn("No page called " + page);
  const Page = node && node.screen && node.screen.getComponent();
  if (q.get("search")) setTimeout(() => { const input = document.querySelector("input"); if (input) { const set = Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, "value").set; set.call(input, q.get("search")); input.dispatchEvent(new Event("input", { bubbles: true })); } }, 300);
  function Frame() {
    const [, bump] = React.useState(0), [sheets, setSheets] = React.useState([]);
    rerender = () => bump(n => n + 1);
    // Sheets Venus opens (showActionSheet) slide up over the page, like Discord's.
    S.setHost({ show: (key, content) => setSheets(list => list.filter(x => x.key !== key).concat([{ key, content }])), hide: key => setSheets(list => list.filter(x => x.key !== key)) });
    const title = node && node.useTitle ? node.useTitle() : page;
    return <RNW.View style={{ width: Number(q.get("width")) || D.W, minHeight: "100vh", backgroundColor: D.tok("BACKGROUND_BASE_LOW") }}>
      <RNW.View style={{ height: 56, flexDirection: "row", alignItems: "center", gap: 16, paddingHorizontal: 16 }}>
        {React.createElement(D.makeIcon("ArrowLargeLeftIcon"), { size: "md", color: D.tok("INTERACTIVE_ICON_DEFAULT") })}
        <D.Text variant="heading-lg/bold" color="text-strong">{title}</D.Text>
      </RNW.View>
      {Page ? <Page /> : <D.Text color="text-feedback-critical">No page called {page}</D.Text>}
      {sheets.length ? <RNW.View style={{ position: "fixed", top: 0, left: 0, bottom: 0, width: Number(q.get("width")) || 412, backgroundColor: D.tok("BACKGROUND_SCRIM"), justifyContent: "flex-end" }}>
        <RNW.View style={{ maxHeight: "92%", overflow: "scroll" }}>{sheets[sheets.length - 1].content}</RNW.View>
      </RNW.View> : null}
    </RNW.View>;
  }
  ReactDOM.createRoot(document.getElementById("root")).render(<Frame />);
  window.__venus = global.__venusPatches;
};

// tap=<text>: taps the first element whose accessibility label or text is exactly that, after the page draws.
// Several taps are separated by "|" and run one after another.
if (q.get("tap")) q.get("tap").split("|").forEach((want, i) => setTimeout(() => {
  const all = Array.from(document.querySelectorAll("#root [aria-label], #root div[tabindex], #root [role]"));
  // A row's own text (its title, without the description under it) taps the row it's in.
  const hit = all.find(e => e.getAttribute("aria-label") === want) || all.find(e => (e.innerText || "").trim() === want) ||
    Array.from(document.querySelectorAll("#root div[dir], #root span")).find(e => !e.children.length && (e.textContent || "").trim() === want);
  if (hit) hit.click(); else console.warn("tap: nothing labelled " + want);
}, 400 + i * 300));
