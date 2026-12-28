// Regression checks, part 38 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// Max, Dec 27: "intertwined settings getting updated in terms of previews between each other would be great" (batch 6 of the
// coverage plan: the settings that change how a shared part looks, not whether it is there).
"use strict";
const { open, ok } = require("../harness.js");

module.exports = [{
  name: "stories-follow-the-labels-layout-and-logo-settings",
  report: "Max, Dec 27: \"intertwined settings getting updated in terms of previews between each other would be great\": the header logo, the navigation bar's labels, style, glass and narrow buttons, the Library tab, the Shorts buttons' labels, the feed's cards and the action bar's layout",
  async run() {
    const { p, ctx, errors } = await open("index.html", { viewport: { width: 1600, height: 980 } });
    const r = await p.evaluate(async () => {
      setPicker(false);
      const bad = [], phone = () => [...document.querySelectorAll("#canvas .dev")].find(e => e.getClientRects().length);
      const says = t => (phone()?.textContent || "").includes(t), css = (sel, k) => { const e = phone()?.querySelector(sel); return e ? getComputedStyle(e)[k] : ""; };
      const bar = '[data-part~="morphe_hide_navigation_bar"]', glass = () => { const e = phone()?.querySelector(bar); return !!e && e.offsetWidth < phone().clientWidth - 4; };
      const soon = async (f, want) => { let n = 0; while (!!f() !== want && ++n < 30) await __rt.wait(100); return !!f() === want; };
      // [setting, value, story, what the story shows only with that value]
      for (const [k, v, story, shows] of [
        ["header_logo", "MORPHE", "miniplayer_docked", () => says("Morphe") && !says("YouTube")],
        ["header_logo", "PREMIUM", "hide_feed_flyout_menu", () => says("Premium")],
        ["feed_card_layout", "CARDS", "miniplayer_docked", () => css(".th7", "borderBottomLeftRadius") === "0px"],
        ["feed_card_layout", "CARDS_WITH_ACTION_BUTTONS", "miniplayer_docked", () => says("341")],
        ["hide_navigation_button_labels", true, "series_tracker_show_navigation_button", () => phone()?.querySelector(".nvl7") && !says("Shorts")],
        ["hide_account_picture_as_library", true, "series_tracker_show_navigation_button", () => says("Library")],
        ["narrow_navigation_buttons", true, "miniplayer_docked", () => css(bar, "justifyContent") === "center"],
        ["navigation_bar_style", "TRANSPARENT", "miniplayer_docked", () => css(bar, "backgroundColor") === "rgba(0, 0, 0, 0)"],
        ["navigation_bar_glass", true, "miniplayer_docked", glass],
        ["hide_shorts_action_button_labels", true, "shorts_ambient_mode", () => says("512") && !says("Share")],
        ["video_action_bar_layout", "CLASSIC_TWO_ROWS", "hide_disabled_comments_button", () => says("Subscribe") && !says("More")],
        ["video_action_bar_layout", "MINIMAL", "hide_disabled_comments_button", () => says("Subscribe") && says("More")],
      ]) {
        const key = "morphe_" + k, was = state[key];
        await __rt.show("morphe_" + story); await soon(phone, true); await __rt.wait(100);
        if (shows()) bad.push(`${story} shows ${k} = ${v} before it is set`);
        setPref(key, v); await __rt.show("morphe_" + story);
        if (!await soon(shows, true)) bad.push(`${story} does not follow ${k} = ${v}`);
        setPref(key, was);
      }
      // a story's own setting is never applied to it: its Off side keeps the wide buttons
      setPref("morphe_narrow_navigation_buttons", true); await __rt.show("morphe_narrow_navigation_buttons"); await soon(phone, true);
      if (phone()?.querySelector("[data-snug]")) bad.push("the story of Narrow navigation buttons draws both of its sides narrow");
      setPref("morphe_narrow_navigation_buttons", false);
      // the live preview of the feed: the logo, and the cards with a glow (they were drawn as Classic)
      setPref("morphe_header_logo", "MORPHE"); setPref("morphe_feed_card_layout", "CARDS_WITH_AVATAR_GLOW");
      const feed = SCENES.feed(); if (!feed.includes(">Morphe</b>")) bad.push("the live feed keeps the YouTube logo");
      if (!feed.includes("linear-gradient(to top right")) bad.push("the live feed draws no cards with a glow");
      return bad;
    });
    ok(!r.length, r.join("; "));
    ok(!errors.length, errors.join("; "));
    await ctx.close();
  },
}];
