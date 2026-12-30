// Regression checks, part 45 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// Bug hunt, Dec 29: values that come from outside (Import / Export, what Morphe hands over, what is typed) and the dialogs that take them.
"use strict";
const { open, ok, sleep, fakeApp } = require("../harness.js");
const TOUCH = { touch: true, viewport: { width: 360, height: 740 } };
const check = (name, report, run, page = "index.html", opts = {}) => ({ name: "hunt-values-" + name, report: "Bug hunt, Dec 29: " + report, async run() {
  const { p, ctx, errors } = await open(page, { ...TOUCH, ...opts });
  try { await run(p); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
} });
// the page in the real app, with every row of the catalogue; put: values Morphe hands over in place of the defaults
let rows = null;
const phone = async (put, edit) => {
  if (!rows) { const { p, ctx } = await open("app/index.html", TOUCH);
    rows = await p.evaluate(() => { const values = {}, meta = {}; for (const x of CAT.preferences) { const t = x.type && x.type !== "screen"; if (t) values[x.key] = defaults[x.key];
      if (t || x.key === "morphe_pref_import_export") meta[x.key] = { ...(t ? { type: x.type, default: defaults[x.key] } : { action: true }), title: x.title, summary: x.summary, entries: (x.entries || []).map(e => [e.label, e.value]), screenTitle: x.screenTitle, subScreenTitle: x.subScreenTitle, available: true }; } return { values, meta }; });
    await ctx.close(); }
  const app = { values: { ...rows.values, ...put }, meta: { ...rows.meta }, version: "20.45.36" }; if (edit) edit(app);
  return fakeApp(app);
};
const inApp = (name, report, put, run, edit) => ({ name: "hunt-values-" + name, report: "Bug hunt, Dec 29: " + report, async run() { await check("", "", run, "app/index.html", await phone(put, edit)).run(); } });
const go = (p, k) => p.evaluate(async k => { setPicker(false); goToSetting(k); await __rt.wait(1200); }, k);
// a finger on the middle of sel, brought out from under the preview first
const tap = async (p, sel, ms = 700) => {
  const at = bring => p.evaluate(([sel, bring]) => { const e = document.querySelector(sel); if (!e) return null; const r = e.getBoundingClientRect(), x = r.x + r.width / 2, y = r.y + r.height / 2;
    if (bring) { let s = e.parentElement; while (s && !(s.scrollHeight > s.clientHeight + 2 && /auto|scroll/.test(getComputedStyle(s).overflowY))) s = s.parentElement; const by = y - ($("stick").getBoundingClientRect().bottom + innerHeight) / 2; (s || document.scrollingElement).scrollBy(0, by); }
    return { x, y, hit: e.contains(document.elementFromPoint(x, y)) }; }, [sel, bring]);
  let t = await at(); for (let i = 0; i < 3 && t && !t.hit; i++) { await at(true); await sleep(700); t = await at(); }
  ok(t?.hit, `${sel} can't be tapped: ${JSON.stringify(t)}`); await p.touchscreen.tap(t.x, t.y); await sleep(ms);
};
const titleOf = p => p.evaluate(() => $("dlg").classList.contains("open") ? $("dlgTitle").textContent : "");
// Import / Export as a person does it: the row's Open, the text in the box, Save
const importBox = async (p, text) => { await go(p, "morphe_pref_import_export"); await tap(p, '[data-act="morphe_pref_import_export"]'); ok(await titleOf(p) === "Import / Export", `Open opened: ${await titleOf(p) || "nothing, " + await p.evaluate(() => $("snackMsg").textContent)}`);
  const was = await p.inputValue("#iexText"); if (text != null) { await p.fill("#iexText", text); await tap(p, "#iexSave"); } else await p.evaluate(() => closeDialog()); return was; };

const RUNS = 'x"><img src=x onerror="window.__ran=1"><b class=ran>';
const COLOURS = ["morphe_custom_snackbar_color_dark", "morphe_niconico_comments_font_color", "morphe_seekbar_custom_color_primary"];

module.exports = [
  check("a-morphe-backup-restores-its-values", "a backup of Morphe's (names without morphe_, a comma at the end) was refused, and without the comma it reset every setting.", async p => {
    await p.evaluate(() => { setPrefs({ morphe_hide_general_ads: false, morphe_custom_snackbar_theme: true, morphe_series_tracker_youtube_progress: !defaults.morphe_series_tracker_youtube_progress, morphe_caption_scale: 120 }); commit(); });
    const text = await importBox(p, null), at = () => p.evaluate(() => [state.morphe_hide_general_ads, state.morphe_custom_snackbar_theme, state.morphe_caption_scale, state.morphe_series_tracker_youtube_progress === defaults.morphe_series_tracker_youtube_progress].join());
    ok(text === '"caption_scale":120,\n"custom_snackbar_theme":true,\n"hide_general_ads":false,', `the text is written as Morphe writes it: ${text}`);
    await importBox(p, '"hide_general_ads":false,\n"caption_scale":110,'); ok(await at() === "false,false,110,false", `Morphe's text: what it names is taken, the rest is reset but for what Morphe never writes: ${await at()}`);
    await importBox(p, '"morphe_custom_snackbar_theme":true,\n"morphe_caption_scale":90'); ok(await at() === "true,true,90,false", `an older editor's text: ${await at()}`);
    await importBox(p, '"series_tracker_youtube_progress":' + await p.evaluate(() => defaults.morphe_series_tracker_youtube_progress)); ok(await at() === "true,false,100,true", `a text that does name it sets it: ${await at()}`);
  }),
  inApp("import-export-opens-in-the-app", "Open on Import / Export only said \"Update the visual editor patch to use this\" in the app.", { morphe_hide_general_ads: false }, async p => {
    await p.evaluate(() => { window.__sent = {}; MorpheApp.setBulk = () => {}; MorpheApp.setBulkAll = t => Object.assign(__sent, JSON.parse(t)); });
    const text = await importBox(p, '"custom_snackbar_theme":true,'); ok(/^"hide_general_ads":false,$/m.test(text), `the phone's values are in the box: ${text}`);
    const r = await p.evaluate(() => [__sent.morphe_custom_snackbar_theme, __sent.morphe_hide_general_ads].join()); ok(r === "true,true", `Morphe gets the imported values under its own names: ${r}`);
  }),
  check("import-refuses-what-is-no-colour", "Import took any text as a colour, and the preview wrote it into the page, so a pasted text could run its own code there.", async p => {
    await importBox(p, `"custom_snackbar_theme":true,"custom_snackbar_color_dark":${JSON.stringify(RUNS)}`);
    const r = await p.evaluate(() => [state.morphe_custom_snackbar_color_dark === defaults.morphe_custom_snackbar_color_dark, $("snackMsg").textContent]); ok(r[0] && /^Import failed: custom_snackbar_color_dark can't be/.test(r[1]), `the text is refused: ${r}`);
    await p.evaluate(() => closeDialog()); await go(p, "morphe_custom_snackbar_color_dark"); ok(!await p.evaluate(() => window.__ran), "the pasted text ran in the page");
    await importBox(p, '"custom_snackbar_color_dark":"#80FF0000",'); ok(await p.evaluate(() => state.morphe_custom_snackbar_color_dark) === "#80FF0000", "a colour is taken");
  }),
  inApp("morphe-finishes-an-import", "an Import text turned on the Yandex voice or a proxy server unasked in the app, where Morphe's own import asks first; and what the editor has no row for was left out without a word, both ways.", {}, async p => {
    await p.evaluate(() => { window.__calls = []; const app = JSON.parse(MorpheApp.state()); MorpheApp.setBulk = () => {}; MorpheApp.setBulkAll = s => { __calls.push("saved"); Object.assign(app.values, JSON.parse(s)); };
      MorpheApp.imported = () => { __calls.push("imported"); app.values.morphe_vot_yandex_voice = "OFF"; MorpheApp.state = () => JSON.stringify(app); morpheReloadValues(); }; });
    await importBox(p, '"hide_general_ads":false,\n"vot_yandex_token":"secret",\n"vot_yandex_voice":"REGULAR",');
    const r = await p.evaluate(() => [__calls.join(), state.morphe_vot_yandex_voice, state.morphe_hide_general_ads, $("snackMsg").textContent].join(" / "));
    ok(/^saved,imported \/ OFF \/ false \/ Imported \d+ settings, left out 1 that this editor has no row for$/.test(r), `saved, then Morphe's own work, and the voice waits for its answer: ${r}`);
    await tap(p, '[data-act="morphe_pref_import_export"]'); ok(/your Yandex sign-in too. Export to file has everything/.test(await p.textContent("#dlgBox")) && !/token|secret/.test(await p.inputValue("#iexText")), "the box says what its text lacks");
  }),
  inApp("handed-over-colours-are-colours", "a colour setting whose value is no colour, as Morphe handed it over, was written into the page and could run there.", Object.fromEntries([...COLOURS.map(k => [k, RUNS]), ["morphe_custom_snackbar_theme", true], ["morphe_niconico_comments_enabled", true], ["morphe_seekbar_custom_color", true]]), async p => {
    for (const k of COLOURS) { await go(p, k); const r = await p.evaluate(k => [!window.__ran && !document.querySelector(".ran"), state[k] === defaults[k]].join(), k); ok(r === "true,true", `${k}: no code ran, and Morphe's default stands in: ${r}`); }
  }),
  ...[["morphe_hide_you_button", '[data-ordbtn="morphe_navigation_buttons_order"]', "ordList"], ["morphe_hide_youtube_doodles", '[data-selbtn="morphe_post_translate_language"]', "dlgTitle"],
    ["morphe_dearrow_anonymize", '[data-txtbtn="morphe_dearrow_api_url"]', "dText"], ["morphe_debug_render_next", '[data-act="morphe_pref_import_export"]', "iexText"]].map(([k, opener, part]) =>
    check("held-question-comes-before-" + opener.slice(6, opener.indexOf("=")), "a setting Morphe asks about, then a tap on a button that opens a pop-up: the pop-up opened over the question, which was answered no unseen, so the change was undone.", async p => {
      const at = () => p.evaluate(k => [state[k] !== defaults[k], !!$("dlgBox").dataset.confirm, $("dlg").classList.contains("open")].join(), k);
      const flip = async () => { await go(p, k); await tap(p, `#list [data-row="${k}"] [data-sw]`); ok(await at() === "true,false,false", `on, and its question waits: ${await at()}`); await tap(p, "#list " + opener); ok(await at() === "true,true,true", `the question comes first, with the change still there: ${await at()} "${await titleOf(p)}"`); };
      await flip(); await tap(p, "[data-dlg-ok]"); ok(await at() === "true,false,true" && await p.locator("#dlgBox #" + part).count(), `OK keeps the change, then the pop-up comes: ${await at()} "${await titleOf(p)}"`);
      await p.evaluate(k => { closeDialog(); setPref(k, defaults[k]); commit(); }, k); await sleep(400);
      await flip(); await tap(p, "[data-dlg-cancel]"); ok(await at() === "false,false,false" && /^Cancelled/.test(await p.evaluate(() => $("snackMsg").textContent)), `Cancel puts it back and says so: ${await at()}`);
    })),
  check("a-typed-colour-can-be-seen", "a six-digit code typed for a colour that was fully see-through was saved see-through.", async p => {
    const k = "morphe_custom_snackbar_stroke_color"; await p.evaluate(() => { setPref("morphe_custom_snackbar_theme", true); commit(); }); await go(p, k);
    const type = async v => { await tap(p, `#list [data-color="${k}"]`); await p.fill("#cpHex", v); await tap(p, "#cpOk"); return p.evaluate(k => state[k], k); };
    let v = await type("#FF0000"); ok(v === "#FFFF0000", `six digits: ${v}`); v = await type("#80FF0000"); ok(v === "#80FF0000", `with its opacity: ${v}`); v = await type("#00FF00"); ok(v === "#8000FF00", `an opacity that shows is kept: ${v}`);
  }),
  check("the-import-box-has-a-name", "a screen reader said nothing about what the Import / Export text box is.", async p => {
    await go(p, "morphe_pref_import_export"); await tap(p, '[data-act="morphe_pref_import_export"]'); ok(await p.getByRole("textbox", { name: "Import / Export" }).count() === 1, "the box is named after its pop-up");
  }),
  inApp("the-restart-prompt-names-what-was-changed", "after Theme colors the restart prompt listed raw names (morphe_theme_color_dark, ..._foreground, ..._accent) as three settings.", {}, async p => {
    await go(p, "morphe_theme_colors"); await tap(p, '[data-act="morphe_theme_colors"]'); await tap(p, ".thdot:nth-child(4)"); await tap(p, "#thOk");
    const n = await p.evaluate(() => pendingRestart().length); ok(n > 1, `the preset changes more than one value: ${n}`);
    await tap(p, "#btnBack", 1200); await tap(p, "#btnBack", 1200); const said = () => p.evaluate(() => $("dlgTitle").textContent + ": " + [...document.querySelectorAll("#dlgBox li")].map(x => x.textContent).join() + " / " + $("dlgBox").querySelector("p").textContent);
    ok(/^Restart to apply: Theme colors \/ 1 setting only takes effect/.test(await said()), `leaving: ${await said()}`);
    await p.evaluate(() => { closeDialog(); setBaseline({ ...state }); pendingDialog(["morphe_theme_color_dark", "morphe_theme_color_dark_accent"]); }); await sleep(500);
    ok(/^Changes not applied yet: Theme colors \/ You saved 1 setting/.test(await said()), `opening again: ${await said()}`);
  }, a => { for (const k of ["dark", "light", "dark_custom", "light_custom"]) delete a.meta["morphe_theme_color_" + k]; a.meta.morphe_theme_colors = { type: "action", title: "Theme colors", available: true }; }),
  check("a-default-the-setting-refuses-is-not-offered", "Your private user ID offered Default, and OK then refused it (at least 30 characters); Morphe has Copy there.", async p => {
    const u = "morphe_sb_private_user_id_Do_Not_Share", id = "abcdefghijklmnopqrstuvwxyz0123456789"; await p.evaluate(() => { window.__copied = ""; Object.defineProperty(navigator, "clipboard", { value: { writeText: async t => { __copied = t; } } }); setPref("morphe_sb_enabled", true); commit(); });
    await go(p, u); await tap(p, `#list [data-txtbtn="${u}"]`); ok(await p.locator("#dtDef").isDisabled(), "nothing to copy yet"); await p.fill("#dText", id); await sleep(500); await tap(p, "#dtOk"); ok(await p.evaluate(u => state[u], u) === id, "OK keeps the ID");
    await tap(p, `#list [data-txtbtn="${u}"]`); const word = await p.textContent("#dtDef"); ok(word === "Copy", `the third button: ${word}`); await tap(p, "#dtDef");
    const r = await p.evaluate(u => [__copied, state[u], $("dlg").classList.contains("open"), $("snackMsg").textContent].join(), u); ok(r === `${id},${id},false,Copied to clipboard`, `Copy copies it and changes nothing: ${r}`);
    await go(p, "morphe_dearrow_api_url"); await tap(p, '#list [data-txtbtn="morphe_dearrow_api_url"]'); ok(await p.textContent("#dtDef") === "Default", "another text keeps its Default");
  }),
  check("a-text-with-lines-keeps-them", "the boxes for scriptlets and caption cookies dropped every line break: a // comment swallowed the rest of a script.", async p => {
    for (const k of ["morphe_spoof_video_streams_player_js_scriptlets", "morphe_spoof_video_streams_website_scriptlets", "morphe_caption_cookies"]) {
      await p.evaluate(k => { for (const x of PREF[k].parents) setPref(x.key, true); commit(); }, k); await go(p, k); await tap(p, `#list [data-txtbtn="${k}"]`);
      await p.fill("#dText", "// one\ntwo();"); await p.press("#dText", "Enter"); await p.keyboard.type("three"); await sleep(700); await tap(p, "#dtOk"); // (the pop-up has come to rest)
      const v = await p.evaluate(k => state[k], k); ok(v === "// one\ntwo();\nthree", `${k}: ${JSON.stringify(v)}`);
    }
    const u = "morphe_dearrow_api_url"; await p.evaluate(k => { for (const x of PREF[k].parents) setPref(x.key, true); commit(); }, u); await go(p, u); await tap(p, `#list [data-txtbtn="${u}"]`); await p.fill("#dText", "https://a.example\n"); await p.press("#dText", "Enter"); await sleep(600);
    ok(await p.evaluate(u => state[u], u) === "https://a.example", "a link is still one line, and Enter keeps it");
    const k = "morphe_caption_cookies"; await go(p, k); await tap(p, `#list [data-txtbtn="${k}"]`); await p.fill("#dText", "line\n".repeat(80)); await sleep(500);
    const r = await p.locator("#dText").boundingBox(), c = await p.context().newCDPSession(p), x = r.x + r.width / 2, at = y => [{ x, y }]; await p.evaluate(() => { $("dText").scrollTop = 0; });
    await c.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: at(r.y + r.height - 20) }); for (let i = 1; i < 9; i++) await c.send("Input.dispatchTouchEvent", { type: "touchMove", touchPoints: at(r.y + r.height - 20 - i * 15) }); await c.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] });
    await sleep(1500); const y = await p.evaluate(() => $("dText").scrollTop); ok(y > 40, `a finger scrolls a long text: ${y}`);
  }),
  check("ok-on-the-default-button-positions-changes-nothing", "OK in Button positions with nothing moved saved the default layout as a change, with a restart to go with it.", async p => {
    const k = "morphe_player_buttons_layout", at = () => p.evaluate(k => state[k], k), open = () => tap(p, `#list [data-ordbtn="${k}"]`);
    await go(p, k); await open(); const list = await p.evaluate(() => [...$("ordList").children].map(r => r.dataset.id)); await tap(p, "#odOk"); ok(await at() === "", `OK without a move: ${await at()}`);
    await p.evaluate(([k, v]) => { setPref(k, v); commit(); }, [k, list.join(",").replace(/,?\|,?/, "|").replace(/^([^,|]+),([^,|]+)/, "$2,$1")]);
    await open(); await tap(p, "#odOk"); ok(/\|/.test(await at()), `a layout of one's own is kept: ${await at()}`);
    await open(); await tap(p, "#odReset"); ok(await at() === "", `Reset: ${await at()}`);
  }),
  check("save-with-the-same-picks-changes-nothing", "Save in Preferred languages or the Auto-translate menu with nothing picked wrote an empty list over Morphe's own value, as a change.", async p => {
    for (const [k, key] of [["morphe_caption_language_order", "morphe_caption_language_order"], ["morphe_caption_translation_menu", "morphe_caption_favorites"]]) {
      const all = () => p.evaluate(() => JSON.stringify(state)), was = await all(), open = () => tap(p, `#list [data-pickbtn="${k}"]`);
      await go(p, k); await open(); await tap(p, "#chOk"); ok(await all() === was, `${k}: Save with nothing picked changed ${await p.evaluate(key => JSON.stringify(state[key]), key)}`);
      await open(); await tap(p, "#dlgBox [data-chv]:not([aria-selected=true])"); await tap(p, "#chOk"); const v = await p.evaluate(key => state[key], key); ok(v && v !== "legacy", `${k}: a pick is saved: ${v}`);
    }
  }),
  inApp("a-renamed-row-of-morphes-opens", "a row that opens Morphe's own editor, which Morphe holds under a newer name, was run by its old one and only said \"Not available right now\".", {}, async p => {
    const k = "morphe_translate_exclude"; await p.evaluate(() => { window.__ran = []; MorpheApp.action = x => __ran.push(x); });
    ok(await p.evaluate(k => ext.morpheKey(k), k) === "morphe_renamed_row", "the row is known under both names"); await go(p, k); await tap(p, `#list [data-row="${k}"] .txt`);
    const ran = await p.evaluate(() => __ran.join()); ok(ran === "morphe_renamed_row", `Morphe is asked for its own name: ${ran || "nothing"}`);
  }, a => { const k = "morphe_translate_exclude", n = "morphe_renamed_row"; a.meta[n] = { ...a.meta[k], custom: true }; a.values[n] = a.values[k]; delete a.meta[k]; delete a.values[k]; }),
  check("held-question-is-not-answered-by-the-tap-that-brings-it", "a tap on another card brought the question up as the finger lifted, and the same tap then landed on it and answered it no.", async p => {
    const k = "morphe_debug_render_next"; await go(p, k); await tap(p, `#list [data-row="${k}"] [data-sw]`);
    // (at the start of its text: the question grows out of the card, and there the click fell beside it, which means Cancel)
    const row = '#list [data-row="morphe_bypass_link_redirects"] .sum', at = () => p.evaluate(s => { const r = document.querySelector(s).getBoundingClientRect(); return { x: r.x + 30, y: r.y + r.height / 2 }; }, row);
    await p.evaluate(by => $("scroller").scrollBy(0, by), (await at()).y - 600); await sleep(700); const t = await at();
    await p.touchscreen.tap(t.x, t.y); await sleep(700); ok(await p.evaluate(k => [state[k], $("dlgBox").dataset.confirm, $("dlg").classList.contains("open")].join(), k) === `true,${k},true`, `the question stays up: ${await p.evaluate(() => $("snackMsg").textContent)}`);
    await tap(p, "[data-dlg-ok]"); ok(await p.evaluate(k => state[k] && !heldKeys.size && !$("dlg").classList.contains("open"), k), "a tap on OK answers it");
    await p.evaluate(k => { setPref(k, defaults[k]); commit(); }, k); await go(p, k); await tap(p, `#list [data-row="${k}"] [data-sw]`); await p.evaluate(by => $("scroller").scrollBy(0, by), (await at()).y - 600); await sleep(700); const d = await at();
    await p.touchscreen.tap(d.x, d.y); await sleep(120); await p.touchscreen.tap(d.x, d.y); await sleep(700); ok(await p.evaluate(k => [state[k], $("dlgBox").dataset.confirm].join(), k) === `true,${k}`, "two quick taps on the other card don't answer it either");
    await sleep(300); await p.touchscreen.tap(180, 12); await sleep(700); ok(!await p.evaluate(k => state[k] || $("dlg").classList.contains("open"), k), "a tap beside it is a no");
  }),
  check("held-question-comes-before-the-restart-prompt", "the Back arrow of the web page asked to restart over a change whose own question was never asked.", async p => {
    await go(p, "morphe_hide_you_button"); await tap(p, '#list [data-row="morphe_hide_you_button"] [data-sw]'); await tap(p, "#btnBack");
    ok(await p.evaluate(() => $("dlgBox").dataset.confirm) === "morphe_hide_you_button", `the setting's question first: ${await titleOf(p)}`);
    await tap(p, "[data-dlg-ok]"); ok(await titleOf(p) === "Restart to apply", `then the restart: ${await titleOf(p)}`);
  }),
];
