// Regression checks, part 43 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// Max, Dec 28, 16:50: four answers to the ten points, and the settings of Morphe 2.9.0-dev.4.
"use strict";
const { open, ok, fakeApp } = require("../harness.js");
const MAX = "Max, Dec 28 16:50: ";
const check = (name, report, page, opts, run) => ({ name: "dec28-1650-" + name, report: MAX + report, async run() {
  const { p, ctx, errors } = await open(page, { latest: true, ...opts });
  try { await run(p, ctx); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
} });
const APP = { viewport: { width: 360, height: 632 }, touch: true };
const NEW4 = "disable_post_card_community_navigation expand_feed_post_text show_full_feed_post_text hide_account_menu_your_videos uncensor_thumbnails unwatched_videos_related copy_post_text live_stream_calendar media_notification_only_in_background shorts_speed_lock shorts_like_photo_enabled shorts_like_photo_big_heart shorts_like_photo_heart_shape shorts_like_photo_rim shorts_like_photo_size shorts_seekbar_position_percent shorts_seekbar_side_margin vot_yandex_fallback".split(" ")
  .concat(["player_buttons", "miniplayer_buttons", "quick_actions", "skip_buttons", "swipe_overlay", "heatmap"].flatMap(x => ["glass_player_controls_" + x, "liquid_glass_" + x]), "liquid_glass_snackbar");

module.exports = [
  check("theme-colors-colours-the-icons-too", "\"text and icons\", in the preview only text is changing. intended?", "index.html", {}, async p => {
    const r = await p.evaluate(async () => { setPref("morphe_theme_color_dark", "CUSTOM"); setPref("morphe_theme_color_dark_custom", "#101828"); setPref("morphe_theme_color_dark_foreground", "#FFB870"); commit(); setPicker(false); goToSetting("morphe_theme_colors"); await __rt.wait(700);
      const all = () => [...document.querySelectorAll("#stage [data-live] svg")], r = { n: all().length, grey: all().filter(e => e.closest(".fixed7")).length, apart: 0, own: 0 };
      for (let i = 0; i < 60; i++) { await __rt.wait(100); const ico = getComputedStyle(all()[0]).fill; if (ico !== getComputedStyle(document.querySelector("#stage [data-live] b")).color) r.apart++; if (ico === "rgb(255, 184, 112)") r.own++; } return r; });
    ok(r.n > 3 && !r.grey && !r.apart && r.own, JSON.stringify(r));
  }),
  ...["the edge swipe", "the phone's gesture"].map((how, i) => check("back-right-after-a-double-tap-returns-to-new-" + ["edge", "gesture"][i], "also if I use back gesture right after this action, it should return to \"new\". (" + how + ")", "app/index.html", APP, async (p, ctx) => {
    const c = await ctx.newCDPSession(p), t = (type, x, y) => c.send("Input.dispatchTouchEvent", { type: "touch" + type, touchPoints: type === "End" ? [] : [{ x, y }] });
    await p.evaluate(async () => { setPicker(false); quickSection("new"); await __rt.wait(900); });
    const [k, x, y] = await p.evaluate(async () => { const e = [...document.querySelectorAll("#list [data-row]")].filter(e => e.offsetHeight > 30)[4].querySelector(".ttl"); e.scrollIntoView({ block: "center" }); await __rt.wait(400); const b = e.getBoundingClientRect(); return [e.closest("[data-row]").dataset.row, b.left + 40, b.top + b.height / 2]; });
    for (let n = 0; n < 2; n++) { await t("Start", x, y); await p.waitForTimeout(40); await t("End"); await p.waitForTimeout(90); }
    await p.waitForFunction(() => section !== "new", null, { timeout: 4000 }); await p.waitForTimeout(350);
    if (i) await p.evaluate(async () => { morpheBackStart(0, 4); await __rt.wait(60); morpheBackProgress(.5); await __rt.wait(60); morpheBack(); });
    else { await t("Start", 6, 420); for (const x of [40, 90, 150, 220]) { await p.waitForTimeout(30); await t("Move", x, 422); } await t("End"); }
    await p.waitForTimeout(1000); ok(await p.evaluate(() => section) === "new", `${k}: Back led to ${await p.evaluate(() => section + ", " + nav.state)}`);
  })),
  check("a-double-tap-counts-when-the-preview-opens-over-the-card", "found while checking Back: the first tap opened the preview over the tapped card, and the second tap landed on it.", "app/index.html", APP, async (p, ctx) => {
    const c = await ctx.newCDPSession(p), out = []; const t = (type, x, y) => c.send("Input.dispatchTouchEvent", { type: "touch" + type, touchPoints: type === "End" ? [] : [{ x, y }] });
    for (const k of ["morphe_media_notification_only_in_background", "morphe_tint_player_icons"]) {
      const [x, y] = await p.evaluate(async k => { setPicker(false); quickSection("new"); await __rt.wait(900); const e = document.querySelector(`#list [data-row="${k}"] .ttl`); e.scrollIntoView({ block: "center" }); await __rt.wait(300); const b = e.getBoundingClientRect(); return [b.left + b.width / 2, b.top + b.height / 2]; }, k);
      for (let n = 0; n < 2; n++) { await t("Start", x, y); await p.waitForTimeout(40); await t("End"); await p.waitForTimeout(90); }
      await p.waitForTimeout(1000); out.push(await p.evaluate(k => section === sectionOf(k) && selected === k, k));
    }
    ok(out.every(Boolean), out.join());
  }),
  check("the-original-title-icon-left-new", "now more \"Icon to show original title & thumbnail\" to it's final location.", "index.html", {}, async p => {
    const r = await p.evaluate(() => [isNewKey("morphe_dearrow_icon"), sectionOf("morphe_dearrow_icon"), shownTitle("morphe_dearrow_icon")]); ok(!r[0] && r[1] === "dearrow", JSON.stringify(r));
  }),
  check("the-preview-lists-the-newest-morphes-settings", "update the live preview to latest patches then. (and what Morphe took out keeps its animation for when it comes back)", "index.html", {}, async p => {
    const r = await p.evaluate(ks => { const listed = new Set(SECTIONS.flatMap(s => [...MEMBERS[s.id].live, ...MEMBERS[s.id].misc])), full = ks.map(k => "morphe_" + k);
      return { gone: Object.keys(PREF).filter(k => PREF[k].removedIn && listed.has(k)), away: full.filter(k => !listed.has(k)), undrawn: full.filter(k => !SCN[k]), wordless: [...listed].filter(k => /_preview$/.test(k) && /^About/.test(title(k))),
        lost: ["morphe_shorts_like_photo", "morphe_shorts_seekbar_position", "morphe_dearrow_unblur_thumbnails"].filter(k => !PREF[k]?.removedIn || !SCN[k]), stray: full.filter(k => k.startsWith("morphe_liquid_glass_") && PARENT_OF[k] !== "morphe_liquid_glass") }; }, NEW4);
    ok(Object.values(r).every(a => !a.length), JSON.stringify(r));
  }),
  check("a-choice-the-phone-sends-without-its-choices-opens-in-morphe", "found while checking: Voice (Yandex, Morphe 2.9) was a card that did nothing, and its pop-up a dead end", "app/index.html", { ...APP, ...fakeApp({ version: "21.47.483", values: { morphe_vot_enabled: true, morphe_vot_yandex_voice: "OFF" },
    meta: { morphe_vot_enabled: { type: "boolean", default: false, available: true, title: "Voice over translation", summary: "" }, morphe_vot_yandex_voice: { type: "enum", custom: true, default: "OFF", available: true, title: "Voice", summary: "System" } } }) }, async p => {
    const r = await p.evaluate(async () => { const k = "morphe_vot_yandex_voice", calls = []; MorpheApp.action = x => calls.push(x); setPicker(false); goToSetting(k); await __rt.wait(900); document.querySelector(`#list [data-row="${k}"] .ttl`).click(); await __rt.wait(500); return calls.join(); });
    ok(r === "morphe_vot_yandex_voice", `a tap opened: ${r}`);
  }),
  check("short-names-stand-under-their-screens-name", "new settings named only \"Height\" and \"Photo size\" say what they belong to, in New and in Shorts", "index.html", {}, async p => {
    for (const s of ["shorts"]) { const r = await p.evaluate(async s => { setPicker(false); quickSection(s); await __rt.wait(800); let cap = ""; const out = {}; for (const e of document.querySelectorAll("#list .subhead, #list .gtitle, #list .sechead, #list [data-row]")) if (e.dataset.row) out[e.dataset.row.slice(7)] = cap; else cap = e.dataset.h; return [out.shorts_seekbar_position_percent, out.shorts_like_photo_size]; }, s);
      ok(r.join() === "Shorts seekbar,Shorts liked heart", s + ": " + r); }
  }),
  check("the-new-shorts-previews-draw-what-they-say", "previews of the settings of Morphe 2.9.0-dev.4", "index.html", {}, async p => {
    const r = await p.evaluate(async () => { const wait = __rt.wait, all = s => [...document.querySelectorAll("#canvas .dev")].map(d => d.querySelector(s)), out = {};
      const show = async (k, ms) => { setPicker(false); goToSetting("morphe_" + k); await wait(900); select("morphe_" + k, "list"); await wait(ms); };
      const till = async f => { for (const t0 = performance.now(); performance.now() - t0 < 7000;) { const v = f(); if (v) return v; await wait(30); } return null; };
      await show("shorts_seekbar_position_percent", 100); out.height = await till(() => { const [a, b] = all(".nsk7").map(e => e && e.getBoundingClientRect().top); return a - b > 40; });
      await show("shorts_speed_lock", 100); out.lock = await till(() => { const [a, b] = all(".spl7"); return !a && b && /^Locked at 2x/.test(b.textContent); });
      await show("shorts_like_photo_big_heart", 100); out.big = await till(() => { const [a, b] = all(".nsb7"); return a && b && !!a.querySelector("svg") && !b.querySelector(":scope > svg") && !!b.querySelector("i"); });
      return out; });
    ok(r.height && r.lock && r.big, JSON.stringify(r));
  }),
];
