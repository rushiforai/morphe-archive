// Regression checks, part 52 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// Bug hunt, Dec 29: comparisons that drew something Morphe does not do at the user's values.
"use strict";
const { open, fakeApp, ok, sleep } = require("../harness.js");
const HUNT = "Bug hunt, Dec 29: ";
const check = (name, report, run) => ({ name: "dec29-stories-" + name, report: HUNT + report, async run() {
  const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 632 }, touch: true });
  try { await run(p); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
} });
const set = (p, values) => p.evaluate(v => { for (const [k, x] of Object.entries(v)) setPref("morphe_" + k, x); commit(); }, values);
// the setting's comparison, started by a finger on its card (the card is opened in its tab, at rest, then tapped)
async function tapRow(p, key) {
  const k = "morphe_" + key;
  const [x, y] = await p.evaluate(async k => { setPicker(false); (PREF[k].parents || []).forEach(x => setPref(x.key, x.mode !== "not")); commit(); goToSetting(k); await __rt.wait(1100); stopScenario(); await __rt.wait(400);
    const t = document.querySelector(`#list [data-row="${k}"] .ttl`); $("scroller").scrollTop += t.getBoundingClientRect().top - 540; await __rt.wait(300); const r = t.getBoundingClientRect(); return [r.x + 4, r.y + 6]; }, k);
  await p.touchscreen.tap(x, y); await sleep(50);
}
// what both phones showed over ms: their labels, the most launcher places, every caption, pill, lock badge and volume
const watch = (p, ms) => p.evaluate(async ms => {
  const sides = [0, 1].map(() => ({ label: "", places: 0, caps: [], pills: [], badge: 0, texts: [], watched: 0 })), add = (a, t) => { if (t && !a.includes(t)) a.push(t); };
  let foot = "";
  for (const t0 = performance.now(); performance.now() - t0 < ms;) {
    await __rt.wait(60);
    document.querySelectorAll("#canvas .dl7").forEach((c, i) => {
      const s = sides[i], q = x => c.querySelector(x); s.label = c.firstElementChild.textContent.trim();
      s.places = Math.max(s.places, c.querySelectorAll(".hla7").length); s.badge = Math.max(s.badge, c.querySelectorAll(".hb7").length); s.watched = Math.max(s.watched, c.querySelectorAll(".wp8").length);
      add(s.caps, q(".hgl7")?.textContent); add(s.pills, q(".hg7")?.textContent); add(s.texts, (q(".vb") || q(".vl7"))?.textContent);
      add(s.texts, (c.textContent.match(/Daily video limit reached \([^)]*\)/) || [])[0]);
    });
    foot = document.querySelector("#canvas .foot .fp7")?.textContent || foot;
  }
  return { sides, foot };
}, ms);

module.exports = [
  check("the-launcher-holds-the-chosen-actions", "the Hold gesture Launcher comparison drew the four default actions whatever Launcher actions was set to.", async p => {
    await set(p, { hold_gesture: true, transcript_search: true, hold_gesture_launcher_actions: "TRANSCRIPT_SEARCH,TIMESTAMP_URL" });
    await tapRow(p, "hold_gesture_launcher"); let r = await watch(p, 4500);
    ok(r.sides[1].places === 2 && r.sides[1].caps.join() === "Copy link at current time", `two chosen actions, two places: ${JSON.stringify(r)}`);
    await set(p, { transcript_search: false }); // (LauncherAction.isAvailable: no transcript search, no place for it)
    await tapRow(p, "hold_gesture_launcher"); r = await watch(p, 4500);
    ok(r.sides[1].places === 1 && r.sides[1].caps.join() === "Copy link at current time", `Search transcript is off: ${JSON.stringify(r)}`);
    await set(p, { hold_gesture_launcher_actions: "" });
    await tapRow(p, "hold_gesture_launcher"); r = await watch(p, 4500);
    ok(!r.sides[1].places && r.foot === "The launcher is not shown without actions", `no actions, no launcher: ${JSON.stringify(r)}`);
    // a Morphe from before Launcher actions shows Action 1 to 5 (app-pre.js takes their removedIn off): those are drawn
    await p.evaluate(() => { delete PREF.morphe_hold_gesture_launcher_slot_1.removedIn; });
    await tapRow(p, "hold_gesture_launcher"); r = await watch(p, 4500);
    ok(r.sides[1].places === 4, `an older Morphe's four slots: ${JSON.stringify(r)}`);
  }),
  check("no-hold-gesture-at-tap-and-hold-speed-0", "with Tap and hold playback speed at 0 the Hold gesture comparisons still showed a 2x hold and a working gesture; Morphe switches the hold off, so the gesture never starts.", async p => {
    await set(p, { hold_gesture: true, speed_tap_and_hold: 0 });
    for (const k of ["hold_gesture", "hold_gesture_launcher", "hold_gesture_lock"]) {
      await tapRow(p, k); const r = await watch(p, 4500);
      ok(r.sides.every(s => !s.pills.length && !s.places && !s.badge) && r.foot === "Tap and hold speed is 0: the hold gesture is off", `${k}: ${JSON.stringify(r)}`);
    }
  }),
  check("the-pill-under-a-comparison-keeps-its-size-with-reduced-motion", "with reduced motion on, the line under the Hold gesture comparisons was drawn at half its size.", async p => {
    await set(p, { hold_gesture: true, speed_tap_and_hold: 0 });
    const height = async () => { await tapRow(p, "hold_gesture"); await sleep(900); return p.evaluate(() => document.querySelector("#canvas .foot .fp7").getBoundingClientRect().height); };
    const full = await height(); await p.emulateMedia({ reducedMotion: "reduce" }); const reduced = await height();
    ok(full > 15 && Math.abs(full - reduced) < 2, `pill height ${full}, with reduced motion ${reduced}`);
  }),
  check("a-daily-limit-of-0-blocks-the-feeds-at-once", "Maximum videos per day at 0 was drawn as 5: both phones ended on (5 / 5).", async p => {
    await set(p, { daily_video_limit_enabled: true, daily_video_limit_max: 0 });
    await tapRow(p, "daily_video_limit_max"); let r = await watch(p, 4500);
    const zero = r.sides.find(s => s.label === "0"), other = r.sides.find(s => s.label !== "0");
    ok(zero && zero.texts.join() === "Daily video limit reached (0 / 0)" && !zero.watched && other.watched, `0 is blocked before a video is opened: ${JSON.stringify(r)}`);
    await tapRow(p, "daily_video_limit_enabled"); r = await watch(p, 4500);
    ok(r.sides[1].texts.join() === "Daily video limit reached (0 / 0)" && !r.sides[1].watched && !r.sides[0].texts.length, `the switch at 0: ${JSON.stringify(r)}`);
  }),
  check("volume-reads-as-morphes-overlay-does", "Volume boost showed \"Boost 130%\"; Morphe shows 125%, 150% and on, and without boost the volume step alone.", async p => {
    await set(p, { swipe_volume_steps: "STEPS_15", volume_boost: false });
    await tapRow(p, "volume_boost"); let r = await watch(p, 3500);
    ok(r.sides[0].texts.join() === "🔊 15" && r.sides[1].texts.join() === "🔊 100%,🔊 125%,🔊 150%", `Off the step, On the percentages: ${JSON.stringify(r)}`);
    await tapRow(p, "swipe_press_to_engage"); r = await watch(p, 3800);
    ok(r.sides.every(s => s.texts.length && s.texts.every(t => /^🔊 \d+$/.test(t))), `press to swipe without boost shows steps: ${JSON.stringify(r)}`);
    await tapRow(p, "swipe_ignore_when_locked"); r = await watch(p, 2500);
    ok(r.sides[0].texts.filter(Boolean).length > 1 && r.sides[0].texts.every(t => /^\s*\d+$/.test(t)), `a swipe on a locked player without boost shows steps: ${JSON.stringify(r)}`);
  }),
  check("the-speed-notification-says-morphes-words", "the Speed change notifications preview said \"Changed default speed to: 1.5x\"; Morphe says \"Changed default playback speed to: 1.50x\".", async p => {
    await set(p, { remember_playback_speed_last_selected_toast: true });
    await tapRow(p, "remember_playback_speed_last_selected_toast");
    const said = await p.evaluate(async () => { for (let i = 0; i < 40; i++) { await __rt.wait(60); const t = document.querySelector("#stage .toastin")?.textContent; if (t) return t; } return ""; });
    ok(said === "Changed default playback speed to: 1.50x", `the toast: ${said}`);
  }),
  check("only-a-comment-over-the-limit-is-hidden", "with Max comment length at 60 to 90 the comparison struck out a 58-character comment and called it over the limit.", async p => {
    for (const max of [60, 90]) {
      await set(p, { niconico_comments_max_length: max });
      await tapRow(p, "niconico_comments_max_length");
      const r = await p.evaluate(async () => { const seen = new Set(); for (let i = 0; i < 50; i++) { await __rt.wait(60); document.querySelectorAll("#canvas .dl7").forEach(c => c.querySelectorAll(".nc7").forEach(e => { if (e.style.textDecoration.includes("line-through")) seen.add(c.firstElementChild.textContent.trim() + "|" + e.textContent.length); })); } return [...seen]; });
      ok(r.length && r.every(x => +x.split("|")[1] > parseInt(x, 10)), `at ${max} only longer comments are struck (limit|length): ${r.join(" ")}`);
    }
  }),
  check("a-long-auto-hide-delay-still-plays-the-bar-coming-back", "with a long Auto-hide delay the car display comparison started over before the navigation bar hid or before the swipe brought it back.", async p => {
    await set(p, { change_form_factor_car_display: true, change_form_factor_car_display_hide_navigation_bar: true, change_form_factor_car_display_hide_navigation_bar_delay: 60 });
    for (const k of ["change_form_factor_car_display_hide_navigation_bar_delay", "change_form_factor_car_display_hide_navigation_bar"]) {
      await tapRow(p, k);
      // every bar that hid must be back before its round is drawn again
      const r = await p.evaluate(async () => { const bars = new Map(); let cut = 0, back = 0;
        for (const t0 = performance.now(); performance.now() - t0 < 9000;) { await __rt.wait(40);
          document.querySelectorAll("#canvas .cn7").forEach(e => { const h = e.getBoundingClientRect().height, s = bars.get(e) || bars.set(e, { full: 0 }).get(e); s.full = Math.max(s.full, h); if (h < s.full * .2) s.hid = true; else if (s.hid && h > s.full * .9) s.back = true; }); }
        for (const [e, s] of bars) if (s.hid) { if (s.back) back++; else if (!e.isConnected) cut++; }
        return { back, cut }; });
      ok(r.back && !r.cut, `${k}: bars back after hiding, rounds cut off: ${JSON.stringify(r)}`);
    }
  }),
  check("the-launcher-label-counts-what-is-drawn", "Launcher actions with Search transcript picked and Transcript search off said one action more than the launcher drew.", async p => {
    await set(p, { hold_gesture: true, transcript_search: false, hold_gesture_launcher_actions: "SCREEN_LOCK,LOOP,TRANSCRIPT_SEARCH" });
    await tapRow(p, "hold_gesture_launcher_actions"); const r = await watch(p, 4500);
    ok(r.sides.some(s => s.label === "2 actions" && s.places === 2), `two places, "2 actions": ${JSON.stringify(r)}`);
  }),
  check("a-swipe-always-moves-the-volume", "with few volume steps and a long Swipe volume distance the number stood still while the finger swiped.", async p => {
    await set(p, { swipe_volume_steps: "STEPS_5", swipe_volume_distance: 30, volume_boost: false });
    for (const k of ["swipe_press_to_engage", "swipe_ignore_when_locked"]) { await tapRow(p, k); const r = await watch(p, 3800);
      ok(r.sides[0].texts.filter(Boolean).length > 1, `${k}: ${JSON.stringify(r)}`); }
  }),
  { name: "dec29-stories-a-missing-tap-and-hold-speed-is-not-0", report: HUNT + "in a Morphe without the Tap and hold speed setting every Hold gesture preview said the gesture was off.", async run() {
    const bool = { type: "boolean", default: false }, { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 632 }, touch: true, ...fakeApp({ values: { morphe_hold_gesture: true, morphe_hold_gesture_swipe: true }, meta: { morphe_hold_gesture: bool, morphe_hold_gesture_swipe: bool } }) });
    try { await tapRow(p, "hold_gesture"); const r = await watch(p, 2500);
      ok(!r.foot && r.sides[1].pills.includes("2.00x"), `it plays from 2x: ${JSON.stringify(r)}`); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
  } },
  check("an-icon-drawn-anew-under-the-glass", "Liquid glass threw \"'' is not a valid enum value\" when the list drew an icon anew while the glass held it.", async p => {
    const glass = await p.evaluate(async () => { uiPick("glass"); glassForced = 2; glassTierApply(); renderAll(); await __rt.wait(800);
      const b = $("btnSearch"), s = liquidStart(b, liquidKind(b)); let n = 0; for (let i = 0; i < 20; i++) { await __rt.wait(40); n += !!s?.gl && s.words.length > 0; b.querySelectorAll(":scope > svg").forEach(e => { e.innerHTML = e.innerHTML; }); } return n; });
    ok(glass > 5, "setup: no glass on the search button"); // (the thrown error fails the check)
  }),
];
