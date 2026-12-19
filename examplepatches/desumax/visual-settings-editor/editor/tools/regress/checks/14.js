// Regression checks, part 14 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// The Dec 14 bug hunt: found by reading and by headless runs, not reported from the phone.
"use strict";
const { open, ok, sleep, fakeApp } = require("../harness.js");
const WEB = { viewport: { width: 1600, height: 980 } };
const APP = { viewport: { width: 360, height: 632 }, touch: true };
const on = (name, report, page, opts, run) => ({ name: "dec14-hunt-" + name, report, async run() {
  const { p, ctx, errors } = await open(page, opts);
  try { await run(p); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
} });
const HUNT = "Dec 14 bug hunt: ";

module.exports = [
  on("a-dragged-language-order-is-saved", HUNT + "Preferred languages: a language dragged to a new place went back on Save (the list's \"ordmoved\" never reached the dialog).", "index.html", WEB, async p => {
    const k = "morphe_caption_language_order";
    await p.evaluate(async k => { setPicker(false); setPref(k, "de,fr"); goToSetting(k); await __rt.wait(400); pickDialog(k); await __rt.wait(400); }, k);
    const bb = await (await (await p.$$("#chPicked .ordrow"))[1].$(".ordh")).boundingBox(), x = bb.x + bb.width / 2, y = bb.y + bb.height / 2;
    await p.mouse.move(x, y); await p.mouse.down(); for (let i = 1; i <= 10; i++) await p.mouse.move(x, y - i * 8); await p.mouse.up(); await sleep(300);
    const dom = await p.$$eval("#chPicked .ordrow", r => r.map(x => x.dataset.id));
    await p.click("#chOk"); await sleep(400);
    const saved = await p.evaluate(k => state[k], k);
    ok(dom.join() === "fr,de" && saved === "fr,de", `the dragged order is the saved one (rows after the drag, saved): ${dom} / ${saved}`);
  }),
  on("a-colour-that-is-no-colour-code-still-opens-its-picker", HUNT + "a colour setting holding a value that is no #RRGGBB code (a pasted backup, \"#fff\") threw on every tap of its colour button.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { setPicker(false); const k = Object.keys(PREF).find(x => isColor(x)); setPref(k, "#fff"); commit(); goToSetting(k); await __rt.wait(400);
      let err = null; try { colorPop(k); } catch (e) { err = e.message; } await __rt.wait(400); return [k, err, !!document.querySelector("#dlg.show, #dlgBox :is(.cpk, canvas, input)")]; });
    ok(!r[1] && r[2], `the picker opens on the default colour (setting, error, open): ${r}`);
  }),
  on("a-hidden-tab-typed-in-another-case-is-one-toggle", HUNT + "Channel tab filter: \"videos\" (Morphe matches any case) showed Videos as Show plus a second toggle \"videos\".", "index.html", WEB, async p => {
    const r = await p.evaluate(() => { const k = "morphe_hide_channel_tab_filter_strings"; setPref(k, "videos\nMy tab");
      const d = document.createElement("div"); d.innerHTML = listChoices(k, "");
      const shown = [...d.querySelectorAll("[data-lch]")].map(b => b.dataset.lch + "=" + b.getAttribute("aria-checked")).filter(s => /video|my tab/i.test(s));
      listChoose(k, "Videos"); return [shown, state[k]]; });
    ok(r[0].join() === "Videos=true,My tab=true" && r[1] === "My tab", `one toggle for Videos, on; switching it takes the line out (toggles, value after): ${JSON.stringify(r)}`);
  }),
  on("a-choice-that-is-another-versions-default-survives-a-reload", HUNT + "Video action bar layout: a saved value equal to the catalogue's default was replaced by this YouTube version's default on every reload.", "index.html", WEB, async p => {
    const set = await p.evaluate(() => { setPicker(false); const out = {};
      for (const k in PREF) if (PREF[k].versionDefault && String(PREF[k].default) !== String(defaults[k]) && entriesFor(k).some(e => String(e.value) === String(PREF[k].default))) { setPref(k, PREF[k].default); out[k] = state[k]; }
      commit(); return out; });
    await p.reload(); await sleep(1800);
    const now = await p.evaluate(keys => Object.fromEntries(keys.map(k => [k, state[k]])), Object.keys(set));
    ok(Object.keys(set).length >= 1 && JSON.stringify(set) === JSON.stringify(now), `saved choices come back (saved, after the reload): ${JSON.stringify(set)} / ${JSON.stringify(now)}`);
  }),
  on("the-app-view-keeps-its-changes-over-a-reload", HUNT + "the App view in the browser saved its changes under its own key but started from nothing on every reload.", "app/index.html", APP, async p => {
    const k = "morphe_hide_youtube_doodles";
    const was = await p.evaluate(k => { const was = state[k]; setPref(k, !was); commit(); return was; }, k);
    await p.reload(); await sleep(1800);
    const now = await p.evaluate(k => state[k], k);
    ok(now === !was, `the changed switch is still changed (before, after the reload): ${was} / ${now}`);
  }),
  on("a-backup-made-in-the-app-holds-the-settings-morphe-edits-itself", HUNT + "in the app, Import / Export left out every setting that opens Morphe's own editor (SponsorBlock API URL, font and thumb files): the row is an action, and its value kind was dropped with its type.", "app/index.html",
    { ...APP, ...fakeApp({ values: { morphe_hide_general_ads: false, morphe_sb_enabled: true, morphe_sb_api_url: "https://my.sb.example" },
      meta: { morphe_hide_general_ads: { type: "boolean", default: true }, morphe_sb_enabled: { type: "boolean", default: true }, morphe_sb_api_url: { type: "string", default: "https://sponsor.ajay.app", custom: true } } }) }, async p => {
    const r = await p.evaluate(() => { const k = "morphe_sb_api_url", exp = exportText(); importText(exp.replace("my.sb.example", "other.example")); return [PREF[k].type, exp, state[k]]; });
    ok(r[0] == null && r[1].includes('"morphe_sb_api_url":"https://my.sb.example"') && r[2] === "https://other.example", `the row stays Morphe's, its value is in the text and is read back (type, text, value after an import): ${JSON.stringify(r)}`);
  }),
  on("a-failed-import-shows-its-text-as-text", HUNT + "a pasted backup with \"<\" in it was drawn as HTML in the \"Import failed\" message.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { setPicker(false); importText('"a": <b>bold</b>'); await __rt.wait(200); return [$("snackMsg").children.length, $("snackMsg").textContent]; });
    ok(r[0] === 0 && /^Import failed/.test(r[1]), `the message holds no element (elements, text): ${JSON.stringify(r)}`);
  }),
  on("a-second-finger-ends-a-hold", HUNT + "a second finger on another card while one was held left the first card in its hold look, and its hold never switched.", "index.html", { viewport: { width: 412, height: 896 }, touch: true }, async p => {
    const r = await p.evaluate(async () => { setPicker(false); await __rt.wait(300);
      const [a, b] = [...document.querySelectorAll("#list [data-k]")].filter(e => canToggle(e.dataset.k) && e.offsetParent && !e.querySelector("[data-k]")), was = state[a.dataset.k];
      const ev = (el, type, id, primary) => { const r = el.getBoundingClientRect(); el.dispatchEvent(new PointerEvent(type, { pointerId: id, isPrimary: primary, pointerType: "touch", button: 0, bubbles: true, clientX: r.x + 8, clientY: r.y + 8 })); };
      ev(a, "pointerdown", 1, true); await __rt.wait(PRESS_LEAD + 80); const held = a.classList.contains("pressing");
      ev(b, "pointerdown", 2, false); ev(b, "pointerup", 2, false); await __rt.wait(LONG + 200);
      return [held, !!document.querySelector("#list .pressing"), press === null, state[a.dataset.k] === was]; });
    ok(r[0] && !r[1] && r[2] && r[3], `the hold shows, then ends with the second finger and switches nothing (held, still held, press over, value kept): ${r}`);
  }),
  on("a-field-taken-again-while-its-card-drops-stays-lifted", HUNT + "a text field tapped again within the card's drop (about 460 ms after leaving it) lost its lifted look, and the card went back under the keyboard.", "index.html", { viewport: { width: 412, height: 896 }, touch: true }, async p => {
    const r = await p.evaluate(async () => { setPicker(false); let f = null;
      for (const s of SECTIONS) { quickSection(s.id); await __rt.wait(500); f = document.querySelector("#list input.lin:not([disabled])"); if (f) break; }
      if (!f) return ["no field"]; f.scrollIntoView({ block: "center" }); await __rt.wait(200);
      const card = typingCard(f); typedDown = f; f.focus({ preventScroll: true }); await __rt.wait(700); const up = card.classList.contains("typing7");
      f.blur(); await __rt.wait(120); typedDown = f; f.focus({ preventScroll: true }); await __rt.wait(800);
      return [up, !!typing && typing.card === card, card.classList.contains("typing7"), card.classList.contains("typeback")]; });
    ok(r[0] === true && r[1] && r[2] && !r[3], `the card is lifted, and still lifted after the second tap (lifted, typing, lifted look, dropping look): ${r}`);
  }),
  on("a-wheel-caught-mid-turn-comes-to-rest-on-a-value", HUNT + "a turning value wheel touched and swiped sideways stayed between two numbers, and the change was never saved.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { setPicker(false); let el = null;
      for (const s of SECTIONS) { quickSection(s.id); await __rt.wait(500); el = document.querySelector("#list .wheel:not(.off)"); if (el) break; }
      if (!el) return ["no wheel"]; el.scrollIntoView({ block: "center" }); await __rt.wait(200);
      const w = wheelOf(el), p0 = Number(el.dataset.pos), to = p0 + 3 <= w.n ? p0 + 3 : p0 - 3, b = el.getBoundingClientRect(), x = b.x + b.width / 2, y = b.y + b.height / 2;
      const ev = (type, dx) => el.dispatchEvent(new PointerEvent(type, { pointerId: 7, isPrimary: true, pointerType: "touch", button: 0, bubbles: true, clientX: x + dx, clientY: y }));
      wheelGlide(el, to); let mid = p0; for (let i = 0; i < 40 && !(mid % 1); i++) { await __rt.wait(16); mid = Number(el.dataset.pos); }
      ev("pointerdown", 0); const caught = Number(el.dataset.pos); ev("pointermove", 40); ev("pointerup", 40); await __rt.wait(900);
      const src = el.parentElement.querySelector(".wsrc"); return [caught % 1 !== 0, Number(el.dataset.pos), !!el._turning, "before" in src.dataset]; });
    ok(r[0] === true && r[1] % 1 === 0 && !r[2] && !r[3], `caught between two numbers, it rests on a whole one and saves it (caught mid-turn, position, turning, unsaved): ${r}`);
  }),
  on("a-trip-into-a-section-that-is-folding-opens-it", HUNT + "a search result or a pressed part whose card sits in a section still folding shut landed on a card the fold then hid.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { setPicker(false); let h = null, row = null;
      for (const s of SECTIONS) { quickSection(s.id); await __rt.wait(500);
        h = [...document.querySelectorAll("#list " + BANDS.split(",").join(",#list "))].find(x => !x.classList.contains("bandshut") && bandBody(x).some(e => e.querySelector("[data-row]") || e.matches("[data-row]"))); if (h) break; }
      if (!h) return ["no band"]; const body = bandBody(h); row = body.map(e => e.matches("[data-row]") ? e : e.querySelector("[data-row]")).find(Boolean);
      toggleBand(h); await __rt.wait(80); const folding = !!h._fold; unfoldFor(row.dataset.row); await __rt.wait(900);
      return [folding, h.classList.contains("bandshut"), !!row.closest(".secfold"), row.getBoundingClientRect().height > 0]; });
    ok(r[0] === true && !r[1] && !r[2] && r[3], `the section ends open with the card shown (was folding, band shut, card folded, card has a height): ${r}`);
  }),
  on("mark-episodes-watched-is-saved-as-the-users-own-change", HUNT + "Mark episodes watched: its Save was sent the way a reset or an import is (setBulk), which skips any question Morphe has for a single change.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { setPicker(false); const [pk, sk] = SERIES_KEYS; changedPrefs.clear(); bulkPrefs.clear(); seriesCompletionDialog(); await __rt.wait(300);
      $("scPct").value = "77"; $("scSec").value = "12"; $("scOk").click(); await __rt.wait(200);
      const sent = [changedPrefs.has(pk) || state[pk] === 77, bulkPrefs.has(pk) || bulkPrefs.has(sk)]; return [state[pk], state[sk], ...sent]; });
    ok(r[0] === 77 && r[1] === 12 && r[2] && !r[3], `both numbers are saved, neither as part of a batch (percent, seconds, saved, batch mark): ${r}`);
  }),
  on("a-reset-of-a-setting-waiting-for-its-warning-stays-a-batch", HUNT + "a reset or an import that touched a setting waiting for its warning lost the batch mark: once let go it was sent as a single change and Morphe asked again.", "app/index.html",
    { ...APP, ...fakeApp({ values: { morphe_hide_general_ads: false }, meta: { morphe_hide_general_ads: { type: "boolean", default: true } } }) }, async p => {
    const r = await p.evaluate(async () => { const k = "morphe_hide_general_ads", calls = []; await __rt.wait(300);
      MorpheApp.setBulk = key => calls.push("bulk:" + key); MorpheApp.set = key => calls.push("set:" + key); MorpheApp.setConfirmed = key => calls.push("sure:" + key);
      store.save(); calls.length = 0; heldKeys.add(k); setPrefs({ [k]: true }); store.save(); const while_ = calls.join();
      heldKeys.delete(k); changedPrefs.add(k); store.save(); return [while_, calls.join()]; });
    ok(r[0] === "" && r[1] === "bulk:morphe_hide_general_ads", `nothing is sent while it waits; let go, it goes as part of the batch (while held, after): ${JSON.stringify(r)}`);
  }),
  on("a-chip-a-demo-picked-is-as-it-was-once-the-demo-is-left", HUNT + "Speed change notifications, Quality change notifications: left to play for a few seconds and then left, the preview kept the chip the demo had picked (1.5x, 1080p) as if it were set.", "index.html", WEB, async p => {
    for (const k of ["morphe_remember_playback_speed_last_selected_toast", "morphe_remember_video_quality_last_selected_toast"]) {
      const r = await p.evaluate(async k => { setPicker(false); goToSetting(k); await __rt.wait(600);
        const m = MEMBERS[sectionOf(k)], other = [...m.live, ...m.misc].find(x => x !== k && !SCN[x] && !DEMOS[x] && PREF[x] && PREF[x].type === "boolean" && parentsOk(x));
        const chips = () => [...document.querySelectorAll("#stage .chip")].filter(c => c.offsetWidth).map(c => `${c.textContent.trim().slice(0, 8)}:${c.style.background || "-"}`).join(" ");
        select(other, "list"); await __rt.wait(1200); const before = chips(); select(k, "list"); await __rt.wait(4300); select(other, "list"); await __rt.wait(1200); return [before, chips()]; }, k);
      ok(r[0] && r[0] === r[1], `${k}: the chips are as they were before the demo (before, after): ${r.join(" / ")}`);
    }
  }),
  on("a-hint-a-demo-hid-is-back-once-the-demo-is-left", HUNT + "Precise seeking gesture, switched off and left to play: the hint of Player gesture hints stayed hidden in the preview until it was redrawn.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { const k = "morphe_disable_precise_seeking_gesture", o = "morphe_hide_player_gesture_hints"; setPicker(false); setPref(k, true); commit(); goToSetting(o); await __rt.wait(600);
      const hint = () => { const h = document.querySelector(`#stage [data-k="${o}"]`); return h ? h.style.visibility || "shown" : "none"; };
      const before = hint(); select(k, "list"); await __rt.wait(3600); const during = hint(); select(o, "list"); await __rt.wait(300); return [before, during, hint()]; });
    ok(r[0] === "shown" && r[1] === "hidden" && r[2] === "shown", `the hint is hidden while the demo plays and back after (before, during, after): ${r}`);
  }),
  on("a-demo-that-repeats-draws-its-pause-sign-once", HUNT + "Paused overlay buttons (Shorts): every round of its demo added another pause sign to the preview, and some stayed when the card was left.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { const k = "morphe_hide_shorts_paused_overlay_buttons"; setPicker(false); setPref(k, false); commit(); goToSetting(k); await __rt.wait(600);
      const m = MEMBERS[sectionOf(k)], other = [...m.live, ...m.misc].find(x => x !== k && !SCN[x] && !DEMOS[x] && PREF[x] && PREF[x].type === "boolean" && parentsOk(x));
      const n = () => document.querySelectorAll("#stage .psign7").length;
      select(k, "list"); await __rt.wait(14500); const during = n(); select(other, "list"); await __rt.wait(1200); return [during, n()]; });
    ok(r[0] === 1 && r[1] === 0, `one pause sign while it plays, none once it is left (during, after): ${r}`);
  }),
  { name: "dec14-hunt-a-comparison-whose-story-breaks-is-not-played-again", allowErrors: true, report: HUNT + "a comparison whose story broke closed, but went on being drawn again every round for as long as its card stayed selected, breaking each time.", async run() {
    const { p, ctx } = await open("index.html", WEB);
    try {
      for (const ask of [true, false]) {
        const r = await p.evaluate(async ask => { setPicker(false); await __rt.wait(300);
          const isAsk = k => PREF[k].type !== "boolean" && !SCN_SELF_DUO.has(k) && entriesFor(k).filter(e => String(e.value) !== String(defaults[k])).length > 1 && String(V(k)) === String(defaults[k]);
          const k = Object.keys(SCN).find(k => PREF[k] && inVersion(k) && parentsOk(k) && !BROKEN.has(k) && (ask ? isAsk(k) : PREF[k].type === "boolean" && !SCN_SELF_DUO.has(k)));
          let calls = 0; SCN[k] = () => { calls++; throw new Error("story broke (test)"); };
          goToSetting(k); await __rt.wait(500); select(k, "list"); await __rt.wait(1000); const first = calls; await __rt.wait(ask ? 11500 : 6000); return [k, first, calls]; }, ask);
        ok(r[1] >= 1 && r[2] === r[1], `${ask ? "a list" : "a switch"}: the broken story is not called again (setting, calls in the first second, calls after a round): ${r}`);
      }
    } finally { await ctx.close(); }
  } },
  on("a-caption-glides-on-one-frame-loop", HUNT + "a comparison's caption moving to a new layout ran two frame loops at once, every frame worked out twice.", "index.html", WEB, async p => {
    const n = await p.evaluate(async () => { await __rt.wait(300); const gen = document.createElement("div"), cap = document.createElement("div"); gen.appendChild(cap); document.body.appendChild(gen);
      const raf = window.requestAnimationFrame; let n = 0; window.requestAnimationFrame = f => { n++; return raf(f); };
      const at = { x: 0, y: 0, w: 80, fs: "12px", lh: "14px" };
      try { glideCap(gen, cap, at, { ...at, x: 20 }); } finally { window.requestAnimationFrame = raf; gen.remove(); } return n; });
    ok(n === 1, `one next frame is asked for when the glide starts: ${n}`);
  }),
  on("a-title-with-accents-is-found-typed-plainly", HUNT + "search, with the app in another language: a title with accents was not found typed without them (\"mas\" for \"Más\"), and after a capital İ the marked letters sat one letter off.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { setPicker(false); await __rt.wait(300);
      const k = Object.keys(PREF).find(k => PREF[k].type === "boolean" && inVersion(k) && parentsOk(k) && sectionOf(k) && !PREF[k].subScreen);
      PREF[k].title = "İndirme düğmesi Más"; setSearch(true); const q = $("q");
      const type = async t => { q.value = t; q.dispatchEvent(new Event("input")); await __rt.wait(250); const e = document.querySelector(`#list [data-res="${k}"]`); return e ? [...e.querySelectorAll(".ttl mark")].map(m => m.textContent).join("|") : null; };
      return [shownTitle(k), await type("düğmesi"), await type("mas"), await type("indirme")]; });
    ok(r[1] === "düğmesi" && r[2] === "Más" && r[3] === "İndirme", `each word is found and marked whole (title, marks for "düğmesi", "mas", "indirme"): ${JSON.stringify(r)}`);
  }),
  on("a-reset-question-closes-when-the-caption-profile-changes", HUNT + "Customize captions: the Reset question stayed up over a switch to the other profile, and its Reset then reset the profile now shown, not the one it had asked about.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { setPicker(false); await __rt.wait(300); captionDialog(); await __rt.wait(600);
      const tg = document.querySelector("#capCtl [data-captg]"); if (!tg) return ["no switch"]; tg.click(); await __rt.wait(300);
      $("capReset").click(); await __rt.wait(400); const asked = !$("capAsk").hidden;
      document.querySelector('.capseg[data-capseg="profile"] button[data-capv="1"]').click(); await __rt.wait(500);
      return [asked, $("capAsk").hidden, CAPE.dual]; });
    ok(r[0] === true && r[1] === true && r[2] === true, `the question shows, and is gone once the other profile is picked (asked, hidden after, on Bilingual): ${r}`);
  }),
  on("glass-parts-dealt-together-each-keep-their-lens", HUNT + "Glass: a screen with more sizes of glass than the lens store keeps (24) lost the lenses of the parts dealt first to the ones dealt last, so those drew without their glass until the next redraw.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { await __rt.wait(300); const L = Object.values(LENS).find(x => x && x.band != null), ids = [];
      for (let i = 0; i < 30; i++) ids.push(lensFilter(40 + i * 3, 30, 10, L));
      return [ids.length, ids.filter(id => !document.getElementById(id)).length]; });
    ok(r[0] === 30 && r[1] === 0, `every lens handed out in one deal is still there (dealt, gone): ${r}`);
  }),
  on("frames-after-leaving-glass-are-not-held-against-it", HUNT + "Glass: a frame watch still running when the design was switched away judged those frames as glass's and could lower its level for good.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { await __rt.wait(300); uiPick("m3"); await __rt.wait(200); localStorage.removeItem(GLASS_WIN_KEY);
      glassJudge(new Array(90).fill(120)); return [theme, localStorage.getItem(GLASS_WIN_KEY)]; });
    ok(r[0] === "m3" && r[1] == null, `nothing is noted about glass while another design is on (design, noted): ${JSON.stringify(r)}`);
  }),
  on("a-design-switch-fits-the-list-again", HUNT + "the Settings design switched (Original has larger titles): the list kept the fitting measured for the design before, so a title could run into its switch.", "app/index.html", APP, async p => {
    const snap = () => p.evaluate(async () => { await __rt.wait(900); return [theme, ...[...document.querySelectorAll("#list .ttl")].filter(e => e.offsetHeight).map(e => `${e.textContent.trim().slice(0, 24)}|${e.className}|${e.style.cssText}|${Math.round(e.getBoundingClientRect().width)}x${Math.round(e.getBoundingClientRect().height)}`)]; });
    await p.evaluate(async () => { await __rt.wait(600); uiPick(theme === "yt" ? "m3" : "yt"); });
    const after = await snap(); await p.reload(); await p.waitForFunction(() => window.__rt && document.querySelector("#list .ttl")); const fresh = await snap();
    const diff = after.filter((x, i) => x !== fresh[i]);
    ok(after.length > 4 && after[0] === fresh[0] && !diff.length, `every title is fitted as on a fresh start in that design (${after[0]} / ${fresh[0]}, ${after.length} titles), different: ${diff.slice(0, 4).join(" ; ")} / fresh: ${fresh.filter((x, i) => x !== after[i]).slice(0, 4).join(" ; ")}`);
  }),
  on("disable-resuming-miniplayer-draws-the-card-the-right-way-round", HUNT + "Disable resuming miniplayer: the preview hid the Continue watching card while resuming was allowed and drew it once it was disabled.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { const k = "morphe_miniplayer_disable_resuming", out = []; setPicker(false); goToSetting(k); await __rt.wait(700);
      for (const v of [false, true]) { setPref(k, v); commit(k); await __rt.wait(700); const e = document.querySelector(`#stage [data-k="${k}"]`); out.push(e ? e.classList.contains("off") : "no card"); }
      return out; });
    ok(r[0] === false && r[1] === true, `the card is there while resuming is allowed and gone once it is disabled (hidden at off, hidden at on): ${r}`);
  }),
  on("the-pinch-caption-says-what-the-picture-does", HUNT + "Disable pinch-to-zoom gesture: the picture showed the video snapping to fill while the caption said it zooms with the fingers; on YouTube before 21.36 it drew the snap that only 21.36 has.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { const k = "morphe_disable_fullscreen_zoom_gesture", out = []; setPicker(false);
      // (the newest YouTube the catalogue lists, and one before 21.36: Morphe's list moves with every release)
      const at = v => v.split(".")[0] * 100 + +v.split(".")[1], vs = CAT.youtubeVersions.map(v => v.version);
      for (const ver of [vs.find(v => at(v) >= 2136), vs.find(v => at(v) < 2136)]) { $("ytVer").value = ver; $("ytVer").onchange({ target: $("ytVer") }); await __rt.wait(500); setPref(k, false); goToSetting(k); let seen = "no picture";
        for (let i = 0; i < 20; i++) { await __rt.wait(150); const zr = [...document.querySelectorAll(".zr7")]; if (zr.length && seen !== "zooms") seen = zr.some(z => z.style.opacity === "1") ? "zooms" : "snaps"; }
        out.push(`${at(ver) >= 2136 ? "21.36+" : "older"}: ${seen}, says ${/zooms with your fingers/.test($("canvas").innerText) ? "zooms" : /only snaps/.test($("canvas").innerText) ? "snaps" : "neither"}`); }
      return out; });
    ok(r[0] === "21.36+: snaps, says snaps" && r[1] === "older: zooms, says zooms", `picture and caption agree, and each version draws its own pinch: ${r.join(" | ")}`);
  }),
  on("a-setting-of-another-youtube-version-is-not-drawn", HUNT + "Large fullscreen seekbar turned on, then a YouTube version picked that does not have it: the preview kept drawing the large seekbar.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { const k = "morphe_fullscreen_large_seekbar", pick = async v => { $("ytVer").value = v; $("ytVer").onchange({ target: $("ytVer") }); await __rt.wait(500); }, tall = () => { const e = document.querySelector("#stage #seek"); return e ? e.style.height : "no seekbar"; };
      setPicker(false); await pick("21.28.208"); goToSetting(k); await __rt.wait(600); setPref(k, true); commit(k); await __rt.wait(700); const a = tall();
      await pick("21.47.484"); setPref(k, true); goToSetting("morphe_custom_seekbar_thumb"); await __rt.wait(900); return [a, tall()]; });
    ok(r[0] === "9px" && r[1] === "4px", `large where the setting exists, plain where it does not (21.28, 21.47): ${r}`);
  }),
];
