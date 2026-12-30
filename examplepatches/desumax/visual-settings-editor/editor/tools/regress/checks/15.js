// Regression checks, part 15 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// Max, Dec 14: "if I remove an icon on a screen that is later shown in another later on, the preview show repsect already
// modified settings in regards to the animation that is shown to the user ... this has been asked before but I think it
// was only sprinkled here and there, I need this to go deeper". The stories' phones drew YouTube's bars and buttons as
// fixed pictures; now every shared builder draws them from the settings (stories/kit.js part7, kit-more.js barNow).
// These checks hold the builders; the private engine's follow check plays every story under three sets of settings.
"use strict";
const { open, ok } = require("../harness.js");
const WEB = { viewport: { width: 1600, height: 980 } };
const on = (name, report, run) => ({ name: "previews-follow-settings-" + name, report, async run() {
  const { p, ctx, errors } = await open("index.html", WEB);
  try { await run(p); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
} });
const SAID = "Max, Dec 14 (previews follow the other settings): ";
// page side: the settings' parts in a piece of story markup, by setting (without "morphe_"), in the order drawn
const partsOf = `window.__parts = html => { const t = document.createElement("template"); t.innerHTML = html;
  return [...t.content.querySelectorAll("[data-part]")].filter(e => e.dataset.part && e.dataset.partNow !== "gone").map(e => e.dataset.part.replace(/morphe_/g, "")); };
  window.__set = o => { setPicker(false); for (const k in o) setPref("morphe_" + k, o[k]); };`;

module.exports = [
  on("a-storys-navigation-bar-is-the-one-your-settings-leave", SAID + "a story's phone drew Home, Shorts, Create, Subscriptions and You whatever the navigation settings said.", async p => {
    await p.evaluate(partsOf);
    const r = await p.evaluate(() => { const bar = () => __parts(nav7()).filter(k => k !== "hide_navigation_bar").join();
      const a = bar(); __set({ hide_shorts_button: true, show_search_button: true }); const b = bar();
      __set({ swap_create_with_notifications_button: true }); const c = bar();
      __set({ navigation_buttons_order: [...BTNS.morphe_navigation_buttons_order()].reverse().map(x => x[0]).join(",") }); const d = bar();
      return [a, b, c, d]; });
    ok(r[0] === "hide_home_button,hide_shorts_button,hide_create_button,hide_subscriptions_button,hide_you_button", `at Morphe's defaults the bar has YouTube's five buttons, each tagged with its setting: ${r[0]}`);
    ok(r[1] === "hide_home_button,hide_create_button,hide_subscriptions_button,show_search_button,hide_you_button", `Shorts hidden and Search added: ${r[1]}`);
    ok(/hide_notifications_button/.test(r[2]) && !/hide_create_button/.test(r[2]), `the swap puts Notifications where Create was: ${r[2]}`);
    ok(r[3].split(",")[0] === "hide_you_button", `the saved order is applied (You first after reversing it): ${r[3]}`);
  }),
  on("a-storys-top-bar-is-the-one-your-settings-leave", SAID + "a story's top bar always showed Cast, Notifications and Search.", async p => {
    await p.evaluate(partsOf);
    const r = await p.evaluate(() => { const a = __parts(top7()).join(); __set({ hide_toolbar_search_button: true, show_toolbar_settings_button: true }); return [a, __parts(top7()).join()]; });
    ok(/hide_toolbar_search_button/.test(r[0]) && !/show_toolbar_settings_button/.test(r[0]), `at the defaults: Search, no Settings button: ${r[0]}`);
    ok(!/hide_toolbar_search_button/.test(r[1]) && /show_toolbar_settings_button/.test(r[1]), `Search hidden and Morphe's Settings button shown: ${r[1]}`);
  }),
  on("a-storys-short-and-player-buttons-follow-their-settings", SAID + "a Short in a story kept its Like, Comments, Share and Remix buttons, and the player its Captions and Fullscreen buttons, with their settings on Hide.", async p => {
    await p.evaluate(partsOf);
    const r = await p.evaluate(() => { __set({ hide_shorts_like_button: false, hide_shorts_subscribe_button: false, hide_captions_button: false, hide_fullscreen_button: false });
      const a = [__parts(shortUI7(2)).join(), __parts(pb7("cc", 8) + pb7("full", 8)).join()];
      __set({ hide_shorts_like_button: true, hide_shorts_subscribe_button: true, hide_captions_button: true });
      return [...a, __parts(shortUI7(2)).join(), __parts(pb7("cc", 8) + pb7("full", 8)).join()]; });
    ok(/hide_shorts_like_button/.test(r[0]) && /hide_shorts_subscribe_button/.test(r[0]) && r[1] === "hide_captions_button,hide_fullscreen_button", `shown while their settings are off: ${r[0]} / ${r[1]}`);
    ok(!/hide_shorts_like_button|hide_shorts_subscribe_button/.test(r[2]) && /hide_shorts_comments_button/.test(r[2]) && r[3] === "hide_fullscreen_button", `gone with their settings on, the others stay: ${r[2]} / ${r[3]}`);
  }),
  on("a-story-page-follows-a-setting-changed-after-the-editor-loaded", SAID + "the pages of the hide stories were drawn once when the editor loaded, so they could not follow a setting changed afterwards.", async p => {
    const k = "morphe_hide_shorts_history", q = '.dev [data-part="morphe_hide_toolbar_search_button"]';
    const count = () => p.evaluate(async ([k, q]) => { await __rt.play(k, 600); return document.querySelectorAll(q).length; }, [k, q]);
    const a = await count();
    await p.evaluate(() => { setPref("morphe_hide_toolbar_search_button", true); goToSetting("morphe_hide_shorts_subscriptions"); });
    const b = await count();
    ok(a > 0 && b === 0, `the History page's Search button is drawn, and gone once Hide search button is on (drawn before, after): ${a}, ${b}`);
  }),
  on("a-bar-the-story-acts-on-is-lent-not-removed", SAID + "(a part hidden by another setting is dimmed, not removed, in a story that acts on it, so the story still has its target.)", async p => {
    const r = await p.evaluate(async () => { setPref("morphe_hide_navigation_bar", true); await __rt.play("morphe_disable_home_button_feed_refresh", 900);
      const bars = [...document.querySelectorAll('.dev [data-part~="morphe_hide_navigation_bar"]')]; return [bars.length, bars.map(b => b.dataset.partNow).join(), bars.every(b => b.querySelector(".hb7"))]; });
    ok(r[0] > 0 && /^lent(,lent)*$/.test(r[1]) && r[2], `with Hide navigation bar on, the Home button story keeps its bar, dimmed, with its Home button (bars, state, has the button): ${r}`);
  }),
  on("the-live-shorts-and-miniplayer-bars-follow-the-navigation-settings", SAID + "the Shorts and Miniplayer tabs' live previews drew a fixed navigation bar.", async p => {
    const r = await p.evaluate(() => { const n = tab => { setSection(tab); const t = document.createElement("template"); t.innerHTML = SCENES[tab]();
        const bar = t.content.querySelector('[data-part~="morphe_hide_home_button"]'); return bar ? bar.querySelectorAll("svg, .av").length : -1; }; // (the You tab is an account picture)
      const a = [n("shorts"), n("miniplayer")]; setPref("morphe_hide_home_button", true); setPref("morphe_show_watch_later_button", true); setPref("morphe_hide_subscriptions_button", true);
      return [...a, n("shorts"), n("miniplayer")]; });
    ok(r[0] === 5 && r[1] === 5 && r[2] === 4 && r[3] === 4, `five buttons at the defaults; Home and Subscriptions hidden and Watch later added leaves four (Shorts, Miniplayer, then again): ${r}`);
  }),
];
