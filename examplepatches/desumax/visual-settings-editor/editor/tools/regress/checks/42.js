// Regression checks, part 42 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// Max, Dec 28, 16:08: ten points on 0.1.53 and preview v297.
"use strict";
const { open, ok, fakeApp } = require("../harness.js");
const MAX = "Max, Dec 28 16:08: ";
const check = (name, report, page, opts, run) => ({ name: "dec28-1608-" + name, report: MAX + report, async run() {
  const { p, ctx, errors } = await open(page, opts);
  try { await run(p, ctx); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
} });
const WEB = {}, APP = { viewport: { width: 360, height: 632 }, touch: true };
// the middle of a part's words on the screen, scrolled into view first
const at = (p, sel) => p.evaluate(async sel => { const e = document.querySelector(sel); e.scrollIntoView({ block: "center" }); await __rt.wait(400); const b = e.getBoundingClientRect(); return { x: b.left + Math.min(60, b.width / 2), y: b.top + b.height / 2 }; }, sel);
const touch = async (ctx, p, { x, y }, ms) => { const c = await ctx.newCDPSession(p); await c.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: [{ x, y }] }); await p.waitForTimeout(ms); await c.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] }); };

module.exports = [
  ...[["index.html", WEB], ["app/index.html", APP]].map(([page, o]) => check("a-folded-section-stays-folded-" + page.split(/\W/)[0], "\"dropdown state should be remembered locally and not reset on updates. if I collapse the 'youtube's entries' drop down, this state needs to be remembered where I leave and come back from any scenario. global change.\"", page, o, async p => {
    const go = id => p.evaluate(async id => { setPicker(false); quickSection(id); await __rt.wait(700); }, id);
    const look = () => p.evaluate(() => ({ band: document.querySelector("#list .band")?.getAttribute("aria-expanded"), kids: document.querySelector("#list [data-kidtoggle]")?.getAttribute("aria-expanded") }));
    await go("nav"); const secs = await p.evaluate(async () => { const out = {}; for (const s of SECTIONS.map(s => s.id)) { if (out.band && out.kids) break; quickSection(s); await __rt.wait(350); if (!out.band && document.querySelector("#list .band")) out.band = s; if (!out.kids && document.querySelector("#list .kids.open")) out.kids = s; } return out; });
    ok(secs.band && secs.kids, "setup: " + JSON.stringify(secs));
    await go(secs.band); const seek = await p.evaluate(async () => { const h = document.querySelector("#list .band"), k = bandBody(h).map(e => e.matches("[data-row]") ? e : e.querySelector("[data-row]")).find(Boolean).dataset.row; h.click(); await __rt.wait(600); return k; });
    ok((await look()).band === "false", "setup: the section did not fold");
    await go(secs.kids); await p.evaluate(async () => { document.querySelector("#list .kids.open").closest(".unit").querySelector("[data-kidtoggle]").click(); await __rt.wait(500); window.__k = document.querySelector('#list [data-kidtoggle][aria-expanded="false"]').dataset.kidtoggle; });
    const par = await p.evaluate(() => __k), shut = async () => { await go(secs.band); const b = (await look()).band; await go(secs.kids); return [b, await p.evaluate(k => document.querySelector(`#list [data-kidtoggle="${k}"]`).getAttribute("aria-expanded"), par)].join(); };
    ok(await shut() === "false,false", "left and opened again, it was unfolded");
    // sought, a card opens its section for this visit only
    await go(secs.kids); await p.evaluate(async k => { goToSetting(k); await __rt.wait(1200); }, seek); ok((await look()).band === "true", "a setting that is sought shows in its section");
    if (secs.kids !== secs.band) ok(await shut() === "false,false", "opened once by a search, it stayed unfolded");
    // a new visit, as after a restart or an update: only what is stored is left
    await p.reload(); await p.waitForFunction(() => window.ext?.booted || document.querySelector("#list [data-row], #pickGrid .pick")); await p.waitForTimeout(900);
    ok(await shut() === "false,false", "after a restart it was unfolded");
  })),
  ...["double tap", "hold"].map(how => check("a-" + how.replace(" ", "-") + "-in-new-goes-to-the-settings-place", "\"in 'new' double click or click and hold the drop downs listing the new settings, it should take me to the target tab/setting.\"", "app/index.html", APP, async (p, ctx) => {
    const press = async xy => { if (how === "hold") await touch(ctx, p, xy, 620); else { await touch(ctx, p, xy, 40); await p.waitForTimeout(90); await touch(ctx, p, xy, 40); } await p.waitForTimeout(1500); };
    const inNew = async () => { await p.evaluate(async () => { setPicker(false); quickSection("new"); await __rt.wait(900); }); };
    await inNew();
    const k = await p.evaluate(() => [...document.querySelectorAll("#list [data-row]")].filter(e => e.offsetHeight > 30)[4].dataset.row);
    const was = await p.evaluate(() => JSON.stringify(state)); await press(await at(p, `#list [data-row="${k}"] .ttl`));
    let r = await p.evaluate(k => { const b = document.querySelector(`#list [data-row="${k}"]`)?.getBoundingClientRect(); return { sec: section, own: sectionOf(k), selected, on: !!b && b.top > 0 && b.bottom < innerHeight + 5 }; }, k);
    ok(r.sec === r.own && r.sec !== "new" && r.selected === k && r.on, `a card goes to its own place: ${k} ${JSON.stringify(r)}`);
    ok(await p.evaluate(() => JSON.stringify(state)) === was, "no setting was changed on the way");
    ok(await p.evaluate(async () => { document.getElementById("btnBack").click(); await __rt.wait(900); return section; }) === "new", "Back returns to New");
    const want = await p.evaluate(() => { const h = document.querySelectorAll("#list .gtitle")[2]; h.id = "headUnderTest"; return sectionOf(bandBody(h).map(e => e.matches("[data-row]") ? e : e.querySelector("[data-row]")).find(Boolean).dataset.row); });
    await press(await at(p, "#headUnderTest")); r = await p.evaluate(() => section); ok(r === want, `a heading goes to its tab: ${r}, not ${want}`);
    await inNew(); ok(await p.evaluate(() => [...document.querySelectorAll("#list .band")].every(h => h.getAttribute("aria-expanded") === "true")), "and leaves its group unfolded");
  })),
  check("theme-colors-pop-up-shows-the-changes-live", "\"Theme colors\": \"I mean in the pop up, since you can't see changes live from editing...at least should show main elements that apply.\"", "app/index.html", { viewport: { width: 360, height: 780 }, touch: true, ...fakeApp({ version: "21.47.483",
    values: { morphe_theme_color_dark: "DARK_BLUE", morphe_theme_color_light: "WHITE", morphe_theme_color_dark_custom: "#0F0F0F", morphe_theme_color_light_custom: "#FFFFFF", morphe_theme_color_dark_foreground: "#E0E8FF", morphe_theme_color_light_foreground: "#000000", morphe_theme_color_dark_accent: "#7AA2F7", morphe_theme_color_light_accent: "#FF0000" },
    meta: { morphe_theme_colors: { type: "action", title: "Theme colors", summary: "Background, text and accent colors of the app", screenTitle: "General", available: true }, morphe_gradient_loading_screen: { type: "boolean", default: false, available: true, title: "Gradient loading screen", summary: "", screenTitle: "General" } } }) }, async p => {
    const k = "morphe_theme_colors";
    const look = () => p.evaluate(async () => { await __rt.wait(450); const v = document.getElementById("thView"), c = e => "#" + getComputedStyle(e)[e.classList.contains("thred") ? "backgroundColor" : e === v ? "backgroundColor" : "color"].match(/\d+/g).slice(0, 3).map(n => (+n).toString(16).padStart(2, "0")).join("");
      return [c(v), c(v.querySelector(".thtxt b")), ...new Set([...v.querySelectorAll(".thred")].map(c))].join(); });
    await p.evaluate(async k => { window.__put = []; for (const n of ["set", "setBulk"]) MorpheApp[n] = (a, b) => __put.push([a, b].join()); MorpheApp.setAll = j => __put.push(...Object.entries(JSON.parse(j)).map(([a, b]) => a + "," + JSON.stringify(b))); window.__ran = []; MorpheApp.action = x => __ran.push(x); setPicker(false); goToSetting(k); await __rt.wait(1000); document.querySelector(`#list [data-row="${k}"] [data-act]`)?.click(); await __rt.wait(700); }, k);
    ok(await p.evaluate(() => !!document.querySelector("#dlg.open #thView") && !__ran.length), "the card's Open shows a pop-up with a preview");
    ok(await look() === "#001029,#e0e8ff,#7aa2f7", "it starts with the phone's colours: " + await look());
    ok(await p.evaluate(() => { const b = document.getElementById("dlgBox").getBoundingClientRect(), v = document.getElementById("thView").getBoundingClientRect(); return v.height > 100 && v.top >= b.top && document.getElementById("cpHex").getBoundingClientRect().bottom < document.getElementById("thOk").getBoundingClientRect().top && v.bottom < b.bottom; }), "preview and picker fit together");
    // the picker, dragged
    const sv = await p.evaluate(() => { const b = document.querySelector("#thPart .cpsv").getBoundingClientRect(); return { x: b.right - 1, y: b.top + 1 }; }); await p.mouse.move(sv.x - 90, sv.y + 40); await p.mouse.down(); const mid = await look(); await p.mouse.move(sv.x, sv.y); const end = await look(); await p.mouse.up();
    ok(mid !== end && mid.split(",")[0] !== "#001029" && end.endsWith("#e0e8ff,#7aa2f7"), `the preview follows the finger: ${mid} then ${end}`);
    await p.evaluate(() => [...document.querySelectorAll(".thdot")].find(d => d.title === "Nord").click()); ok(await look() === "#2e3440,#eceff4,#88c0d0", "a preset: " + await look());
    ok(await p.evaluate(() => !__put.length), "nothing is saved while picking");
    await p.evaluate(async () => { document.getElementById("dBack").click(); await __rt.wait(500); document.querySelector('[data-act="morphe_theme_colors"]').click(); await __rt.wait(600); }); ok(await look() === "#001029,#e0e8ff,#7aa2f7", "Cancel leaves it as it was");
    const r = await p.evaluate(async () => { [...document.querySelectorAll(".thdot")].find(d => d.title === "Nord").click(); document.querySelector('[data-throle="accent"]').click(); await __rt.wait(300); document.getElementById("thSys").click(); await __rt.wait(400); const pick = document.querySelector("#thPart .cpk").offsetHeight; document.getElementById("thOk").click(); await __rt.wait(700); return { pick, put: __put.sort(), rest: pendingRestart().length, page: themeColor(true, k => state[k]) }; });
    ok(r.pick === 0, "the phone's own colour needs no picker");
    ok(["dark,\"CUSTOM\"", "dark_accent,\"@android:color/system_accent1_200\"", "dark_custom,\"#2E3440\"", "dark_foreground,\"#ECEFF4\""].every(x => r.put.includes("morphe_theme_color_" + x)) && r.put.length === 4, `OK saves what changed, as Morphe does: ${JSON.stringify(r)}`);
    ok(r.rest >= 1 && r.page === "#2e3440", `it asks for the restart it needs, and the editor follows: ${JSON.stringify(r)}`);
  }),
  check("the-named-settings-left-new", "\"Theme colors\", all items in \"App › Miscellaneous · 5\", \"Move You button to toolbar\", ... \"HDR video\" (to their final place, as on Dec 28 14:13)", "index.html", WEB, async p => {
    const bad = await p.evaluate(() => { const fresh = new Set(newKeys()); return "theme_colors debug_render_next disable_litho_thread_limit force_rendernext settings_ai_search_type auto_export move_you_button_to_toolbar dearrow_anonymize feed_glass_badges show_full_feed_titles hide_shorts_chat_button hide_shorts_gemini_button hide_shorts_header caption_appearance_editor caption_known_audio_languages caption_language_order caption_reset_cc caption_translation_menu captions_in_miniplayer hide_captions_on_fullscreen_drag transcript_search sb_player_button hdr_video"
      .split(" ").map(k => "morphe_" + k).filter(k => !PREF[k] || fresh.has(k) || isNewKey(k)); });
    ok(!bad.length, "still New: " + bad.join(", "));
  }),
  check("the-original-title-icon-is-the-real-one", "confirm \"Icon to show original title & thumbnail\" shows the real icon in preview.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { const k = "morphe_dearrow_icon"; setPref("morphe_dearrow_titles_home", true); commit(); await __rt.show(k); let out = null;
      for (const t0 = performance.now(); performance.now() - t0 < 6000;) { await new Promise(r => requestAnimationFrame(r)); const i = [...document.querySelectorAll("#canvas .di8")].find(e => e.offsetWidth > 3), s = i && i.querySelector("svg"); if (!s) continue;
        const op = +getComputedStyle(i).opacity; if (!out || op > out.op) out = { path: s.innerHTML.length, size: +(parseFloat(getComputedStyle(s).height) / parseFloat(getComputedStyle(i.parentElement).fontSize)).toFixed(2), op }; }
      return out; });
    ok(r && r.path > 40, "setup: " + JSON.stringify(r)); ok(Math.abs(r.size - .85) < .02 && Math.abs(r.op - .5) < .02, `.85 of the title's size at half strength, as DeArrowTitleIcon draws it: ${JSON.stringify(r)}`);
  }),
  check("a-preview-in-new-keeps-its-size", "\"HDR video\" when pressing on this setting card it has specific dimensions in live preview, the second I select an option, the dimensions change. cannot happen.", "index.html", WEB, async p => {
    const bad = await p.evaluate(async () => { const w = __rt.wait, out = [], size = () => document.querySelector(".stagebox").offsetHeight; for (const x of ["morphe_hdr_video", "morphe_captions_in_miniplayer", "morphe_hide_shorts_chat_button", "morphe_shorts_view_count", "morphe_hide_like_count", "morphe_uncensor_thumbnails", "morphe_disable_ambient_mode_where"]) if (!CAT.newSince.keys.includes(x)) CAT.newSince.keys.push(x); newOf = null; buildMembers(); renderAll();
      setPicker(false); quickSection("new"); await w(800);
      const keys = newKeys().filter(k => PREF[k].type === "boolean" || PREF[k].type === "enum").filter(k => parentsOk(k) && document.querySelector(`#list [data-row="${k}"]`)).slice(-14);
      for (const k of keys) { select(k, "list"); await w(650); const a = size(), was = state[k], v = PREF[k].type === "boolean" ? !was : entriesFor(k).find(e => !sameVal(e.value, was)).value; setPref(k, v); afterChange(k, was); await w(650); const b = size(); if (a !== b) out.push(`${shownTitle(k)}: ${a} px on the press, ${b} after the change`); setPref(k, was); }
      return keys.length < 5 ? ["setup: " + keys.length] : out; });
    ok(!bad.length, bad.join("; "));
  }),
  check("the-shorts-preview-keeps-its-height", "\"View count\" toggling this adjusts live preview up and down (increases height).", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { const w = __rt.wait, out = {}; setPicker(false); quickSection("shorts"); await w(800); const size = () => document.querySelector(".stagebox").offsetHeight;
      for (const k of ["morphe_shorts_view_count", "morphe_shorts_clear_screen_button", "morphe_shorts_download_button"].filter(k => PREF[k])) { select(k, "list"); await w(500); const a = size(), was = state[k]; setPref(k, typeof was === "boolean" ? !was : entriesFor(k).find(e => !sameVal(e.value, was)).value); afterChange(k, was); await w(900); out[k] = [a, size()]; } return out; });
    ok(Object.keys(r).length && Object.values(r).every(([a, b]) => a === b), JSON.stringify(r));
    // and the buttons stay clear of the top bar, the third one too while it only shows faintly
    const top = await p.evaluate(async () => { const k = "morphe_shorts_view_count", bar = document.querySelector('#stage [data-k="morphe_hide_shorts_chat_button"], #stage .pbtn'), out = []; for (const x of ["clear_screen_button", "download_button"]) setPref("morphe_shorts_" + x, true); for (const v of [false, true]) { setPref(k, v); commit(); select(null); select(k, "list"); await __rt.wait(700); const c = document.querySelector('#stage [data-k="morphe_shorts_clear_screen_button"]').getBoundingClientRect(); out.push(Math.round(c.top - document.getElementById("stage").getBoundingClientRect().top)); } return out; });
    ok(top.every(t => t >= 30), "the button column starts at " + top + " px, over the top bar");
  }),
  check("the-playlist-scrolls-right-after-the-tap", "\"Keep playlist panel position\" transition scroll is too slow.", "index.html", WEB, async p => {
    const t = await p.evaluate(async () => { const k = "morphe_keep_playlist_panel_position"; setPicker(false); goToSetting(k); await __rt.wait(900); select(k, "list"); let tap = 0; const pos = e => new DOMMatrix(getComputedStyle(e).transform).f;
      for (const t0 = performance.now(); performance.now() - t0 < 9000;) { await new Promise(r => requestAnimationFrame(r)); const l = [...document.querySelectorAll("#canvas .npo7")]; if (!l.length) { tap = 0; continue; }
        if (!tap && l.some(e => e.children[3].style.background)) tap = performance.now(); if (tap && l.some(e => pos(e) < -53)) return Math.round(performance.now() - tap); } return 9999; });
    ok(t < 1100, `the list is there ${t} ms after the tap`);
  }),
  check("a-replaced-setting-is-found-by-its-old-name", "\"Unblurred thumbnails\", \"Shorts seekbar\" and possibly others don't show up on my phone search, why? (Morphe replaced them: Uncensor thumbnails, and Height and Side space on a screen of their own)", "app/index.html", { ...APP, ...fakeApp({ version: "21.47.483",
    values: { morphe_uncensor_thumbnails: false, morphe_shorts_seekbar_position_percent: 0, morphe_shorts_seekbar_side_margin: 0, morphe_gradient_loading_screen: false },
    meta: { morphe_uncensor_thumbnails: { type: "boolean", default: false, available: true, title: "Uncensor thumbnails", summary: "", screenTitle: "Feed" }, morphe_shorts_seekbar_position_percent: { type: "integer", default: 0, available: true, title: "Height", summary: "", screenTitle: "Shorts player", subScreenTitle: "Shorts seekbar" },
      morphe_shorts_seekbar_side_margin: { type: "integer", default: 0, available: true, title: "Side space", summary: "", screenTitle: "Shorts player", subScreenTitle: "Shorts seekbar" }, morphe_gradient_loading_screen: { type: "boolean", default: false, available: true, title: "Gradient loading screen", summary: "", screenTitle: "General" } } }) }, async p => {
    const r = await p.evaluate(async () => { setSearch(true); await __rt.wait(400); const q = async t => { const e = document.getElementById("q"); e.value = t; e.dispatchEvent(new Event("input", { bubbles: true })); await __rt.wait(200); return [...document.querySelectorAll("#list .sres .ttl")].slice(0, 2).map(x => x.textContent); }; return [await q("unblurred thumbnails"), await q("shorts seekbar"), [...document.querySelectorAll("#list .sres .where")].slice(0, 2).map(x => x.textContent)]; });
    ok(r[0][0] === "Uncensor thumbnails" && r[1].join() === "Height,Side space" && r[2].every(w => /Shorts seekbar$/.test(w)), JSON.stringify(r));
  }),
  check("what-morphe-took-out-again-is-not-new", "\"Unblurred thumbnails\" stood under New while the newest Morphe no longer has it", "index.html", WEB, async p => {
    const r = await p.evaluate(() => newKeys().filter(k => PREF[k].removedIn).map(shownTitle)); ok(!r.length, r.join(", "));
  }),
  check("what-changes-by-itself-changes-soon", "review the rest of the list in \"new\" for similar issues so far. (Translate comments, Translation style, Automatic TV connection and the original title icon stood still for 1.4 s before their first change)", "index.html", WEB, async p => {
    const slow = await p.evaluate(async () => { const out = [], one = { comment_translate: ".npx7 br", comment_translate_style: ".npx7 br", disable_tv_autoconnect: ".npr7", dearrow_icon: '.di8[style*="width: 7px"]' }; setPref("morphe_dearrow_titles_home", true); commit();
      for (const [n, sel] of Object.entries(one)) { const k = "morphe_" + n; setPicker(false); goToSetting(k); await __rt.wait(900); select(k, "list"); let shown = 0, t = 9999; for (const t0 = performance.now(); performance.now() - t0 < 4000;) { await new Promise(r => requestAnimationFrame(r)); if (!shown && document.querySelector("#canvas .dev")) shown = performance.now(); if (shown && document.querySelector("#canvas " + sel)) { t = Math.round(performance.now() - shown); break; } }
        if (t > 1150 || t < 300) out.push(`${shownTitle(k)}: ${t} ms`); } return out; });
    ok(!slow.length, slow.join("; "));
  }),
];
