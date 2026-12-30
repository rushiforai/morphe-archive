// Regression checks, part 47 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// Bug hunt, Dec 29: values the controls take or show against what Morphe accepts and shows, and finding settings.
"use strict";
const h = require("../harness.js");
const { open, ok } = h;
const check = (name, report, run, page = "index.html", opts = {}) => ({ name: "dec29-hunt-" + name, report: "Bug hunt, Dec 29: " + report, async run() {
  const { p, ctx, errors } = await open(page, opts);
  try { await run(p, ctx); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
} });
const wait = (p, ms) => p.waitForTimeout(ms);
// search as a user does: the magnifier, then typing
async function search(p, q) {
  if (!await p.evaluate(() => searching)) { await p.evaluate(() => setPicker(false)); await p.click("#btnSearch"); await wait(p, 700); }
  await p.fill("#q", ""); await p.locator("#q").pressSequentially(q); await wait(p, 700);
  return p.evaluate(() => [...document.querySelectorAll("#list [data-res]")].map(e => e.dataset.res));
}
// a setting's card, its parents switched on
const card = async (p, k) => {
  await p.evaluate(async k => { setPicker(false); for (let x = PARENT_OF[k]; x; x = PARENT_OF[x]) if (PREF[x].type === "boolean" && x !== "morphe_hide_snackbar") setPref(x, true); commit(); goToSetting(k); await __rt.wait(1600); }, k);
  return p.locator(`#list [data-row="${k}"] .wheel`);
};
// the number in the wheel's band, and the typed value pill a tap on it opens
const banded = w => w.evaluate(el => [...el.querySelector(".wtrack").children].find(i => i.style.getPropertyValue("--wn").trim() === "1.00")?.textContent);
async function type(p, w, text) {
  await w.click(); await wait(p, 600);
  const was = await p.evaluate(() => ({ range: document.querySelector(".vpill .vpt span").textContent, field: document.querySelector(".vpin").value }));
  await p.fill(".vpin", text); await p.keyboard.press("Enter"); await wait(p, 900);
  return was;
}

module.exports = [
  check("search-offers-the-list-not-the-switches-it-replaced", "search lists the switches Morphe replaced with a list; they have no card, so the result opens a screen with nothing selected", async p => {
    for (const [q, old] of [["account picture", "morphe_hide_account_picture"], ["status bar", "morphe_hide_status_bar"], ["settings button", "morphe_show_settings_button"]]) {
      const list = await p.evaluate(old => MERGED[old][0], old), found = await search(p, q);
      const gone = await p.evaluate(ks => ks.filter(replaced), found);
      ok(!gone.length && found.includes(list), `"${q}": replaced switches ${gone}, its list ${list} ${found.includes(list) ? "found" : "missing"} in ${found.slice(0, 5)}`);
    }
    const k = await p.evaluate(() => MERGED.morphe_hide_account_picture[0]);
    await search(p, "account picture"); await p.click(`#list [data-res="${k}"]`); await wait(p, 1800);
    const r = await p.evaluate(k => ({ selected, h: document.querySelector(`#list [data-row="${k}"]`)?.getBoundingClientRect().height || 0 }), k);
    ok(r.selected === k && r.h > 40, "the result opens its card: " + JSON.stringify(r));
  }),
  { name: "dec29-hunt-the-phone-finds-a-list-by-the-switches-it-replaced", report: "Bug hunt, Dec 29: on the phone, whose Morphe has no row for a replaced switch, 'account picture' does not find 'You' tab icon", async run() {
    const list = "morphe_you_tab_icon", meta = { [list]: { type: "string", default: "DEFAULT" }, morphe_hide_home_button: { type: "boolean", default: false } };
    const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 780 }, touch: true, ...h.fakeApp({ values: { [list]: "DEFAULT" }, meta }) });
    try {
      const found = await search(p, "account picture"), old = await p.evaluate(() => "morphe_hide_account_picture" in PREF);
      ok(!old && found.includes(list), `old switch ${old}, found ${found}`); ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
  } },
  check("a-keyword-that-looks-like-code-stays-a-chip", "a keyword such as 'return', '<3' or '[mv]' turns the keyword chips into a plain text button, and no second line can be added", async p => {
    const K = "morphe_hide_keyword_content_phrases";
    await p.evaluate(async k => { setPref(k, ""); setPref("morphe_hide_keyword_content_home", true); commit(); setPicker(false); goToSetting(k); await __rt.wait(1600); }, K);
    const words = ["[mv]", "return of the king", "<3", "const a=b"];
    for (const w of words) {
      const field = p.locator(`#list [data-row="${K}"] .lin`);
      ok(await field.count(), `no field to add "${w}" to`);
      await field.fill(w); await p.click(`#list [data-row="${K}"] [data-ladd]`); await wait(p, 900);
    }
    const r = await p.evaluate(k => ({ chips: [...document.querySelectorAll(`#list [data-row="${k}"] .lchip`)].map(c => c.dataset.t), v: state[k] }), K);
    ok(r.chips.join("|") === words.join("|") && r.v === words.join("\n"), JSON.stringify(r));
  }),
  check("music-playlist-words-are-a-list", "'Music playlist words' takes one a line in Morphe, but its text box joined the lines: no second word could be added", async p => {
    const K = "morphe_music_playlist_words";
    await card(p, K);
    for (const w of ["music", "road trip"]) { await p.fill(`#list [data-row="${K}"] .lin`, w, { timeout: 3000 }); await p.click(`#list [data-row="${K}"] [data-ladd]`); await wait(p, 900); }
    const r = await p.evaluate(k => [state[k], document.querySelectorAll(`#list [data-row="${k}"] .lchip`).length], K);
    ok(r[0] === "music\nroad trip" && r[1] === 2, JSON.stringify(r));
  }),
  check("divided-sliders-read-as-morphe-shows-them", "wheels of sliders Morphe shows divided read the stored number: speech rate 15 for 1.5x, smoothing 2 for 0.2 s, splash 1200 for 1.2 s", async p => {
    for (const [k, range, typed, raw] of [["morphe_vot_max_speech_rate", "1.0 to 2.5", "2.2", 22], ["morphe_enhanced_ambient_mode_smoothing", "0.0 to 3.0", "1.4", 14], ["morphe_splash_screen_duration", "1.0 to 3.0", "2.4", 2400]]) {
      const w = await card(p, k), div = await p.evaluate(k => PREF[k].range.divisor, k), v0 = await p.evaluate(k => Number(state[k]), k);
      const shown = await banded(w), said = await w.getAttribute("aria-valuetext");
      ok(shown === (v0 / div).toFixed(1) && said === shown, `${k}: ${v0} reads ${shown} (spoken ${said})`);
      const was = await type(p, w, typed);
      ok(was.range === range && was.field === shown, `${k}: the pill says ${was.range}, holding ${was.field}`);
      const now = await p.evaluate(k => Number(state[k]), k);
      ok(now === raw && await banded(w) === typed, `${k}: typed ${typed}, stored ${now}, reads ${await banded(w)}`);
    }
  }),
  check("wheels-stop-where-morphe-does", "wheels offer what Morphe resets or clamps: speeds above 8x, miniplayer under 170, port and seek lengths out of range; corner radius stopped at 24 though Morphe takes more", async p => {
    await p.evaluate(() => { for (const k of ["morphe_replay_video_button", "morphe_custom_snackbar_theme"]) setPref(k, true); setPref("morphe_notification_media_prev_next", "SEEK"); commit(); });
    for (const [k, typed, want] of [["speed_tap_and_hold", "12", 8], ["replay_video_speed", "0", .05], ["replay_video_speed", "16", 8], ["hold_gesture_speed_min", "0", .1], ["hold_gesture_speed_max", "20", 8],
      ["proxy_port", "70000", 65535], ["proxy_port", "0", 1], ["seek_notification_media_rewind_length", "0", 1], ["seek_notification_media_fast_forward_length", "5000", 3600], ["custom_snackbar_corner_radius", "30", 30]]) {
      const w = await card(p, "morphe_" + k); await type(p, w, typed);
      const now = await p.evaluate(k => Number(state[k]), "morphe_" + k);
      ok(now === want, `${k}: typed ${typed}, stored ${now}, not ${want}`);
    }
  }),
  // (passed before the fix too: it holds the new port limit to the old feel)
  check("a-port-wheel-turns-a-port-at-a-time", "a wheel up to tens of thousands must still turn one number at a time under the finger, as an open-ended one", async p => {
    const w = await card(p, "morphe_proxy_port"), b = await w.boundingBox(), x = b.x + b.width / 2, y = b.y + b.height / 2;
    await p.mouse.move(x, y); await p.mouse.down();
    for (let i = 1; i <= 15; i++) { await p.mouse.move(x, y - i * 3); await wait(p, 30); }
    await wait(p, 300); await p.mouse.up(); await wait(p, 900);
    const v = await p.evaluate(() => Number(state.morphe_proxy_port));
    ok(v > 8080 && v <= 8087, "45 px of finger: 8080 to " + v);
  }),
  check("the-miniplayer-size-starts-where-morphe-s-does", "'Default size' offers 100 to 169, which Morphe clamps to 170 with an error", async p => {
    const k = "morphe_miniplayer_width_dip";
    await p.evaluate(async () => { $("ytVer").value = "21.28.208"; $("ytVer").onchange({ target: $("ytVer") }); await __rt.wait(600); setPref("morphe_miniplayer_type", "MODERN_1"); commit(); });
    const w = await card(p, k); await type(p, w, "120");
    ok(await p.evaluate(k => Number(state[k]), k) === 170, "typed 120, stored " + await p.evaluate(k => state[k], k));
  }),
  { name: "dec29-hunt-the-phone-s-miniplayer-size-stops-at-the-screen", report: "Bug hunt, Dec 29: in the app 'Default size' runs to 400, past the widest Morphe takes on this screen", async run() {
    const k = "morphe_miniplayer_width_dip", meta = { [k]: { type: "integer", default: 192 }, morphe_miniplayer_type: { type: "string", default: "MODERN_1" }, morphe_hide_home_button: { type: "boolean", default: false } };
    const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 780 }, touch: true, ...h.fakeApp({ values: { [k]: 192, morphe_miniplayer_type: "MODERN_1" }, meta, version: "21.28.208" }) });
    try {
      const w = await card(p, k), top = await w.getAttribute("aria-valuemax");
      ok(top === "345", "a 360 dp screen's widest is 345, the wheel stops at " + top); ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
  } },
  check("korean-and-chinese-words-find-their-settings", "a Korean syllable is cut to its first consonant (광고 finds 가격), and a two-letter Chinese word inside a title is not found", async p => {
    // (in the app the titles are the installed Morphe's own, in its language)
    const [ad, price, auto, zh] = await p.evaluate(() => { const ks = ["morphe_hide_fullscreen_ads", "morphe_speed_tap_and_hold", "morphe_proxy_port", "morphe_hide_video_ads"];
      ["전체 광고 숨기기", "기기 그룹 가격", "자동재생 모드", "屏蔽视频广告"].forEach((t, i) => { PREF[ks[i]].title = t; }); setDesign("material"); return ks; });
    for (const [q, has, not] of [["광고", ad, price], ["가격", price, ad], ["재생", auto, ad], ["广告", zh, ad], ["屏蔽", zh, ad]]) {
      const found = await search(p, q);
      ok(found.includes(has) && !found.includes(not), `"${q}": ${found.slice(0, 6)} (${found.length})`);
    }
  }),
  check("a-selected-card-inside-a-hidden-locked-parent-shows", "search \"casual votes\" opens DeArrow with the card 0 px tall: its locked parent is hidden with everything under it", async p => {
    const k = "morphe_dearrow_casual_mode_min_votes", h0 = () => p.evaluate(k => document.querySelector(`#list [data-row="${k}"]`)?.getBoundingClientRect().height || 0, k);
    await search(p, "casual votes"); await p.click(`#list [data-res="${k}"]`); await wait(p, 2200);
    ok(await h0() > 40, "after the search result the card is " + await h0() + " px");
    // another card selected folds it away; selecting it again (Take me there) brings it back
    await p.locator(`#list [data-row]:not(.dis) .ttl`).first().click(); await wait(p, 1500);
    ok(await h0() < 10, "with another card selected it is still " + await h0() + " px");
    await p.evaluate(async k => { select(k, "list"); await __rt.wait(1500); }, k);
    ok(await h0() > 40, "selected again it is " + await h0() + " px");
  }),
];
