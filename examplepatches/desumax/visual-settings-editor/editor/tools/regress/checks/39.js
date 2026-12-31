// Regression checks, part 39 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// Max, Dec 27, his first look at the previews of the 2.8 and 2.9 settings.
"use strict";
const { open, sleep, ok } = require("../harness.js");
const PHONE = { viewport: { width: 360, height: 632 }, touch: true };

module.exports = [{
  name: "locked-settings-lead-to-what-unlocks-them",
  report: "Max, Dec 27: \"App > Discord · 2 is broken, it's disabled and pressing on it doesn't bring up the option\": the New tab lists them without the switch that unlocks them, and their row left the button to that switch's notice, which is only drawn under it",
  async run() {
    const { p, ctx, errors } = await open("index.html", PHONE);
    const r = await p.evaluate(async () => {
      setPicker(false);
      const bad = [], dlg = () => document.querySelector("#dlg.open"), wait = async f => { let n = 0; while (!f() && ++n < 40) await __rt.wait(50); return !!f(); };
      // every locked card of every screen has a button to what unlocks it, or stands under a notice that has one
      const seen = [];
      for (const s of [...SECTIONS, { id: "new" }]) {
        if (seen.some(x => x.startsWith(s.id + "morphe_"))) continue;
        switchSection(s.id); if (!await wait(() => section === s.id && !document.querySelector(".swap-out"))) { bad.push(s.id + " did not open"); continue; }
        for (const par of new Set(Object.values(PARENT_OF))) if (document.querySelector(`#list [data-kidpeek="${par}"]`)) { setPeekPar(par); renderList(); look(s.id); }
        setPeekPar(null); renderList(); look(s.id);
      }
      function look(id) {
        for (const row of document.querySelectorAll("#list .row.dis:not(.hide)")) {
          const k = row.dataset.row, note = row.closest(".kids")?.querySelector("[data-turnon]");
          if (seen.includes(id + k)) continue; seen.push(id + k);
          if (!note && !row.querySelector("[data-goto], [data-ytgo]")) bad.push(`${k} on ${id} is locked and leads nowhere`);
        }
      }
      if (seen.length < 40) bad.push("only " + seen.length + " locked cards were looked at");
      // the lock of a setting that stands in the New tab without what unlocks it brings that up (Animated preview, reported,
      // has left New since; any that is locked there now does)
      // (settings leave New once reviewed: one that stays locked is put there)
      CAT.newSince = { ...CAT.newSince, keys: [...CAT.newSince.keys, "morphe_live_chat_translate_bold"] }; newOf = null; buildMembers(); renderAll();
      switchSection("new"); await wait(() => section === "new"); await __rt.wait(500);
      const K = [...document.querySelectorAll("#list .row.dis:not(.kids .hide)")].map(e => e.dataset.row).find(k => PREF[k].type === "boolean" && blockerOf(k) && !newKeys().includes(blockerOf(k)));
      if (!K) { bad.push("no locked switch is in the New tab: look at another tab here"); return bad; }
      const B = blockerOf(K), row = () => document.querySelector(`#list [data-row="${K}"]`), here = () => dlg()?.querySelector(`[data-sw="${B}"], [data-set="${B}"][aria-pressed="false"], [data-set="${B}"]:not(.on)`);
      row().querySelector("[data-sw], .lt7, .seg3 button").click();
      if (!await wait(here)) { bad.push(`the lock of ${K} does not bring up ${B}`); return bad; }
      here().click();
      if (!await wait(() => !dlg() && row() && !row().classList.contains("dis"))) bad.push(`${B} changed does not unlock ${K}`);
      return bad;
    });
    ok(!r.length, r.join("; "));
    ok(!errors.length, errors.join("; "));
    await ctx.close();
  },
}, {
  name: "every-press-plays-the-story",
  report: "Max, Dec 27: \"Clear search when opened only opens animation once and never again, severe bug\": in the New tab, where its own screen has no preview, the second press shut the preview while the story started in it",
  async run() {
    const { p, ctx, errors } = await open("index.html", PHONE);
    const r = await p.evaluate(async () => {
      setPicker(false);
      const bad = [], stick = $("stick"), keys = Object.keys(PREF).filter(k => isNewKey(k) && SCN[k] && inVersion(k));
      switchSection("new"); await __rt.wait(700);
      const plays = () => !stick.hidden && !stick.classList.contains("noscene") && !stick.classList.contains("stageshut") && $("canvas").classList.contains("show") && !!$("canvas").querySelector(".scbox *");
      for (const k of keys) for (let i = 1; i <= 3; i++) {
        select(k, "list"); await __rt.wait(i < 3 ? 60 : 340); // (longer than the preview takes to shut)
        if (!plays()) { bad.push(`${k}, press ${i}`); break; }
      }
      return bad;
    });
    ok(!r.length, "no story in the preview: " + r.join("; "));
    ok(!errors.length, errors.join("; "));
    await ctx.close();
  },
}, {
  name: "a-story-that-opens-the-preview-starts-in-place",
  report: "Max, Dec 27, Animate search bar cursor: \"the off and on tags go from the sides to the top right in the beginning, for no reason\": while the preview opened, the pair was laid out again at every height (tools/animcheck has the same as a rule, opens-moving, for every preview)",
  async run() {
    const { p, ctx, errors } = await open("index.html", PHONE);
    const r = await p.evaluate(async () => {
      setPicker(false);
      const bad = [], stick = $("stick"), where = () => [...$("canvas").querySelectorAll(".dl7 > span, .dl7 .dev")].map(e => { const b = e.getBoundingClientRect(); return [b.left, b.width].map(Math.round); });
      for (const k of ["morphe_animate_search_cursor", "morphe_clear_search_on_open"]) {
        switchSection("misc"); await __rt.wait(700); switchSection("new"); await __rt.wait(900);
        if (!(stick.hidden || stick.classList.contains("noscene"))) { bad.push("the New tab has a preview of its own"); break; }
        select(k, "list"); const seen = [], t0 = performance.now();
        while (performance.now() - t0 < 600) { await new Promise(requestAnimationFrame); const w = where(); if (w.length === 4) seen.push(w); }
        if (seen.length < 5) { bad.push(k + " drew no pair"); continue; }
        const d = Math.max(...seen.map(s => Math.max(...s.flatMap((w, i) => w.map((v, n) => Math.abs(v - seen[0][i][n]))))));
        if (d > 4) bad.push(`${k}: a phone or label moves ${d} px while the preview opens`);
      }
      return bad;
    });
    ok(!r.length, r.join("; "));
    ok(!errors.length, errors.join("; "));
    await ctx.close();
  },
}, {
  name: "tabletop-swipe-shows-the-status-bar",
  report: "Max, Dec 27: \"Hide status bar: if in tabletop mode, swiping down also reveals the status bar, it should be shown just like in always\" (HideStatusBarPatch hides both with the same call)",
  async run() {
    const { p, ctx, errors } = await open("index.html", PHONE);
    const r = await p.evaluate(async () => {
      const out = {};
      for (const v of ["ALWAYS", "TABLETOP"]) {
        setPref("morphe_hide_status_bar_mode", v); await __rt.show("morphe_hide_status_bar_mode");
        const seen = []; let was = null; const t0 = performance.now();
        while (performance.now() - t0 < 4600 * scStretch) { await __rt.wait(40); const sb = $("canvas").querySelectorAll(".side")[1]?.querySelector(".sb7"); if (!sb) continue; const vis = +getComputedStyle(sb).opacity * +getComputedStyle(sb.firstElementChild).opacity > .5 && sb.getBoundingClientRect().bottom > sb.closest(".hu7, .dev").getBoundingClientRect().top + 8; if (vis !== was) seen.push(was = vis); }
        out[v] = seen.slice(0, 4).join();
      }
      return out;
    });
    for (const v of ["ALWAYS", "TABLETOP"]) ok(r[v] === "true,false,true,false", `${v}: the status bar should show, hide, come back with the swipe and hide again, not ${r[v]}`);
    ok(!errors.length, errors.join("; "));
    await ctx.close();
  },
}, {
  name: "unlock-popups-offer-only-what-unlocks",
  report: "Max, Dec 27, Custom activity name: \"the feature only enables if custom is selected so why are the other options presented? ... it has a more button in this popup that does nothing. furthermore the description is garbled\"",
  async run() {
    const { p, ctx, errors } = await open("index.html", PHONE);
    const r = await p.evaluate(async () => {
      setPicker(false); const bad = [], k0 = "morphe_discord_rpc_custom_activity_name", box = $("dlgBox"), first = {};
      let n = 0, pressed = 0;
      for (const k of Object.keys(PREF)) {
        if (!inVersion(k) || parentsOk(k) || isNote(k)) continue;
        const target = blockerOf(k); if (!target || !PREF[target].type) continue;
        n++; borrowPopup(k, target);
        if (box.querySelector("[data-goto],[data-more],[data-ytgo],.lk7")) bad.push(k + ": a button that leads nowhere, or a lock, in the pop-up");
        if (k === k0) Object.assign(first, { say: box.querySelector(".dlgwhere").textContent, opts: [...box.querySelectorAll("[data-one] span")].map(b => b.textContent) });
        // a choice list offers the choices that unlock, never one that leaves the setting locked
        const was = { ...state };
        for (const b of box.querySelectorAll("button.opt[data-set]")) { const x = b.dataset.set, v = state[x]; setPref(x, coerce(x, b.dataset.val));
          if (unmetClauses(k).some(c => c.includes(`"${x}"`) && !c.includes("||"))) bad.push(`${k}: "${b.textContent}" in ${x} leaves it locked`); setPref(x, v); }
        // pressed through, it unlocks, and no switch it turned stays locked itself (Player and miniplayer buttons, Dec 27: "I can't
        // enable because it's also locked")
        const either = / or /.test(box.querySelector(".dlgwhere").textContent), asks = PREF[k] && [...box.querySelectorAll("[data-sw]")].some(b => PREF[b.dataset.sw].dialog);
        if (!asks && !box.querySelector("button.opt[data-set], select, input, [data-choice]")) {
          for (const x of [...box.querySelectorAll("[data-sw],[data-one]")].map(b => b.dataset.sw || b.dataset.one)) {
            if (parentsOk(k)) break;
            const b = box.querySelector(`[data-sw="${x}"],[data-one="${x}"]`), v = state[x]; if (!b || v !== was[x]) continue;
            b.click(); if (state[x] === v) bad.push(`${k}: ${x} can't be pressed`);
          }
          if (!parentsOk(k)) bad.push(`${k}: every press made, still locked by ${unmetClauses(k)}`);
          else pressed++;
          Object.keys(state).forEach(x => { if (state[x] !== was[x]) setPref(x, was[x]); }); closeDialog();
        }
      }
      closeDialog();
      // pressed through, it unlocks
      await __rt.wait(500); borrowPopup(k0, blockerOf(k0)); box.querySelector("[data-sw]").click(); await __rt.wait(100); const mid = parentsOk(k0); box.querySelector("[data-one]").click(); await __rt.wait(1200);
      const garbled = Object.keys(PREF).filter(k => /^[^{}]*:\s*\{[\w.]+\}/.test(summaryFor(k)));
      return { n, pressed, bad: bad.slice(0, 12), count: bad.length, first, mid, open: parentsOk(k0), closed: !document.querySelector("#dlg.open"), garbled, sum: summaryFor(k0) };
    });
    ok(r.n > 40 && r.pressed > 25 && !r.count, `${r.count} faults in ${r.n} pop-ups (${r.pressed} pressed through): ${r.bad.join("; ")}`);
    ok(r.first.opts.length === 2 && r.first.opts[1] === "Custom" && /Discord Rich Presence On and Activity name set to Custom\./.test(r.first.say), `Custom activity name's pop-up: ${JSON.stringify(r.first)}`);
    ok(!r.mid && r.open && r.closed, `both presses don't unlock it: ${JSON.stringify([r.mid, r.open, r.closed])}`);
    ok(!r.garbled.length, `raw placeholder lists shown: ${r.garbled}`);
    ok(!errors.length, errors.join("; ")); await ctx.close();
  },
}, {
  name: "moved-settings-leave-the-preview-list-but-stay-new-in-a-release",
  report: "Max, Dec 27: \"when I say move I meant that in this local preview it should actually leave the list and go to its place but in the actual patch the new tab is supposed to list all new options based on the time limit that was set\"",
  async run() {
    const { p, ctx, errors } = await open("index.html", PHONE);
    const r = await p.evaluate(() => { const k = "morphe_clear_search_on_open", d = n => new Date(Date.now() - n * 864e5).toISOString().slice(0, 10), was = newFresh, out = {};
      out.preview = [isNewKey(k), sectionOf(k), newKeys().includes(k)];
      newFresh = day => !day || Date.now() - Date.parse(day) < 7 * 864e5; // (as a release decides it)
      CAT.newSince.added[k] = d(2); newOf = null; out.fresh = isNewKey(k); CAT.newSince.added[k] = d(9); newOf = null; out.old = isNewKey(k);
      out.undated = CAT.newSince.reviewed.filter(x => !CAT.newSince.added[x] && isNewKey(x)).length;
      newFresh = was; newOf = null; return out; });
    ok(!r.preview[0] && r.preview[1] && r.preview[1] !== "new" && !r.preview[2], `a moved setting is still in the preview's New list: ${JSON.stringify(r)}`);
    ok(r.fresh && !r.old && !r.undated, `a release doesn't list a moved setting for its week: ${JSON.stringify(r)}`);
    ok(!errors.length, errors.join("; ")); await ctx.close();
  },
}, {
  name: "restore-old-youtube-font-draws-the-real-letters",
  report: "Max, Dec 27: \"is the font shown real?\" It was Roboto squeezed; it is now the outlines of YouTube Marquee and YouTube Sans",
  async run() {
    const { p, ctx, errors } = await open("index.html", PHONE);
    const r = await p.evaluate(async () => { setPicker(false); await __rt.show("morphe_restore_old_youtube_font"); await __rt.swait(2600);
      return [...document.querySelectorAll("#canvas .dev")].map(d => [...d.querySelectorAll(".fo7")].map(e => [...e.children].map(s => [s.querySelector("path").getAttribute("d").length > 1000, Math.round(getComputedStyle(s).opacity)]))); });
    ok(r.length === 2 && r.flat(2).every(x => x[0]) && r[0].length === 2, `outlines: ${JSON.stringify(r)}`);
    ok(r[0].every(w => w[0][1] === 1 && !w[1][1]) && r[1].every(w => !w[0][1] && w[1][1] === 1), `Off keeps the new letters, On brings the old: ${JSON.stringify(r)}`);
    ok(!errors.length, errors.join("; ")); await ctx.close();
  },
}, {
  name: "button-spacing-moves-the-bar-or-says-why-not",
  report: "Max, Dec 27: \"button spacing is broken in the live preview at higher numbers\" (the widest label was measured where Morphe takes the median, so five buttons filled the bar at every number)",
  async run() {
    const { p, ctx, errors } = await open("index.html", PHONE);
    const r = await p.evaluate(async () => {
      const K = "morphe_navigation_bar_glass_button_spacing", out = []; setPicker(false); setPref("morphe_navigation_bar_glass", true); commit(); goToSetting(K); await __rt.wait(1200);
      for (const v of [8, 24, 32, 72, 96]) { setPref(K, v); commit(); await __rt.wait(700); const b = document.querySelector("#stage .navbar"); out.push([v, Math.round(parseFloat(b.style.width)), b.querySelector(".spnote")?.textContent || ""]); }
      select("morphe_navigation_bar_glass_width", "list"); await __rt.wait(700); return { out, after: document.querySelectorAll("#stage .spnote").length };
    });
    const [a, b, c, d, e] = r.out;
    ok(a[1] < b[1] && b[1] < c[1] && c[1] < d[1], `the bar should widen with the spacing: ${JSON.stringify(r.out)}`);
    ok(!b[2] && !c[2] && /^Narrowest from \d+ dp$/.test(a[2]) && /^Full width from \d+ dp$/.test(d[2]) && d[2] === e[2] && d[1] === e[1], `the note belongs only where the bar stands still: ${JSON.stringify(r.out)}`);
    ok(!r.after, "the note stays on another setting"); ok(!errors.length, errors.join("; ")); await ctx.close();
  },
}, {
  name: "auto-hiding-bar-is-the-bar-as-set-up",
  report: "Max, Dec 27: \"does auto-hiding navigation bar live preview update live from our changes based on how the navigation bar is configured?\"",
  async run() {
    const { p, ctx, errors } = await open("index.html", PHONE);
    const r = await p.evaluate(async () => {
      const K = "morphe_disable_auto_hide_navigation_bar", out = {}, G = { morphe_navigation_bar_glass: true };
      const sets = { plain: {}, hidden: { morphe_hide_shorts_button: true }, you: { morphe_move_you_button_to_toolbar: true }, glass: G, tall: { ...G, morphe_navigation_bar_glass_height: 130, morphe_navigation_bar_glass_bottom_margin: 40 }, narrow: { ...G, morphe_navigation_bar_glass_width: 60 }, orb: { ...G, morphe_liquid_glass: true, morphe_liquid_glass_detached_search: true } };
      setPicker(false);
      for (const [n, set] of Object.entries(sets)) {
        const was = Object.keys(set).map(k => [k, state[k]]); for (const k in set) setPref(k, set[k]); commit(); await __rt.show(K); await __rt.wait(150);
        const dev = document.querySelector("#canvas .dev"), bar = dev.querySelector(".nb"), d = dev.getBoundingClientRect(), q = bar.getBoundingClientRect();
        out[n] = { btns: [...bar.children].filter(e => !e.classList.contains("orb7") && e.tagName !== "STYLE").length, w: q.width / d.width, h: q.height / d.height, up: (d.bottom - q.bottom) / d.height, orb: !!bar.querySelector(".orb7") };
        if (n === "plain" || n === "tall" || n === "orb") await __rt.swait(3300), out[n].gone = [...document.querySelectorAll("#canvas .dev")].map(x => x.querySelector(".nb").getBoundingClientRect().top >= x.getBoundingClientRect().bottom - 8);
        for (const [k, v] of was) setPref(k, v);
      }
      return out;
    });
    const say = JSON.stringify(r);
    ok(r.plain.btns === 5 && r.hidden.btns === 4 && r.you.btns === 4, `buttons: ${say}`);
    ok(r.tall.h > r.glass.h * 1.15 && r.tall.up > r.glass.up + .02, `size and bottom margin: ${say}`);
    ok(r.narrow.w < r.glass.w - .05 && r.orb.orb && !r.glass.orb, `width and search button: ${say}`);
    for (const n of ["plain", "tall", "orb"]) ok(r[n].gone.filter(Boolean).length === 1, `${n}: the bar should slide off one phone only: ${say}`);
    ok(!errors.length, errors.join("; ")); await ctx.close();
  },
}, {
  name: "a-cancelled-question-shows-what-it-undid",
  report: "Max, Dec 27: \"if I cancel, what happens? the user can't see the action being canceled\"; swiping back out of the question, then out of the editor, no restart prompt came",
  async run() {
    const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 632 }, touch: true });
    const r = await p.evaluate(async () => {
      const K = "morphe_navigation_bar_style", O = "morphe_restore_old_youtube_font", w = __rt.wait, out = {}; let closed = 0; MorpheApp.close = () => { closed++; };
      const dlg = () => ($("dlg").classList.contains("open") ? $("dlgBox").innerText : ""), said = () => ($("snack").classList.contains("show") ? $("snackMsg").textContent : "");
      const back = async () => { morpheBackStart(0, 5); for (const f of [.1, .3, .5]) { morpheBackProgress(f, 5 + 300 * f); await w(30); } morpheBack(); await w(900); };
      const change = async () => { setPicker(false); goToSetting(K); await w(1200); const b = state[K]; setPref(K, "TRANSPARENT"); afterChange(K, b); await w(400); };
      const now = () => [state[K], pickerOpen, closed, said()];
      await change(); await back(); out.ask = dlg(); await back(); out.swiped = now(); await back(); await back(); out.left = [closed, dlg()];
      closed = 0; setPref(O, !state[O]); commit(); await change(); await back(); $("dlgBox").querySelector("[data-dlg-cancel]").click(); await w(900); out.cancelled = now();
      await back(); await back(); out.restart = [closed, dlg()]; return out;
    });
    ok(/Navigation bar style: Transparent/.test(r.ask), `the question doesn't name what it is about: ${r.ask.slice(0, 80)}`);
    for (const x of [r.swiped, r.cancelled]) ok(x[0] === "DEFAULT" && !x[1] && !x[2] && /^Cancelled\. Navigation bar style is back on Default/.test(x[3]), `cancelling doesn't show: ${JSON.stringify(x)}`);
    ok(r.left[0] === 1 && !r.left[1], `with nothing left to apply the editor just closes: ${JSON.stringify(r.left)}`);
    ok(!r.restart[0] && /Restart/.test(r.restart[1]), `another change still waiting must bring the restart prompt: ${JSON.stringify(r.restart)}`);
    ok(!errors.length, errors.join("; ")); await ctx.close();
  },
}, {
  name: "text-boxes-in-pop-ups-glide-with-the-keyboard",
  report: "Max, Dec 27: \"if I press to type the code manually instead of nicely animating with the keyboard, it just snaps on top of it. fix all such instances\"",
  async run() {
    const { p, ctx, errors } = await open("app/index.html", PHONE);
    const r = await p.evaluate(async () => {
      const KB = 260, w = __rt.wait, box = $("dlgBox"), out = {}; setPicker(false);
      // the keyboard as the app tells it: what is typed in rides up over it with no frame that jumps, and back down
      const film = async (f, el) => {
        f.dispatchEvent(new PointerEvent("pointerdown", { bubbles: true })); f.focus({ preventScroll: true }); await w(60);
        const run = async px => { const ys = [[performance.now(), el().getBoundingClientRect().bottom]]; let on = true; (function s() { if (!on) return; const e = el(); if (e) ys.push([performance.now(), e.getBoundingClientRect().bottom]); requestAnimationFrame(s); })();
          await w(30); morpheKeyboard(px); await w(900); on = false;
          const far = Math.abs(ys.at(-1)[1] - ys[0][1]), step = Math.max(...ys.slice(1).map((y, i) => Math.abs(y[1] - ys[i][1]) / Math.max(1, (y[0] - ys[i][0]) / 17))); return { far: Math.round(far), step: Math.round(step), end: Math.round(ys.at(-1)[1]) }; };
        const up = await run(KB), field = Math.round(f.getBoundingClientRect().bottom), top = Math.round(f.getBoundingClientRect().top); return { up, field, top, down: await run(0) };
      };
      const pop = async (name, open, sel) => { closeDialog(); await w(350); await open(); await w(700); out[name] = await film(box.querySelector(sel), () => box); };
      const cols = Object.keys(PREF).filter(k => inVersion(k) && /^#[0-9A-F]{6,8}$/i.test(String(PREF[k].default)) && SCENES[sectionOf(k)]);
      await pop("colour", async () => { switchSection(sectionOf(cols[0])); await w(600); colorPop(cols[0]); }, "#cpHex");
      await pop("choices", () => choicesDialog({ title: "T", searchHint: "Find", choices: Array.from({ length: 40 }, (_, i) => ({ value: "v" + i, label: "Choice " + i })), picked: [] }, () => {}), "#chQ");
      await pop("native", () => morpheNativeDialog({ id: 1, title: "T", texts: ["x"], inputs: [{ value: "a" }], buttons: [{ label: "OK", primary: true }] }), ".ndin");
      closeDialog(); await w(400); goToSetting("morphe_splash_screen_duration"); await w(1200);
      valueEdit(document.querySelector('#list .wsrc[data-set="morphe_splash_screen_duration"]').previousElementSibling); await w(500);
      const pill = document.querySelector(".vpill"); out.value = await film(pill.querySelector(".vpin"), () => (vEdit ? pill : null)); delete out.value.down;
      return { out, edge: innerHeight - KB };
    });
    for (const [n, x] of Object.entries(r.out)) {
      ok(x.top >= 0 && x.field <= r.edge, `${n}: its box is not in view over the keyboard (${r.edge}): ${JSON.stringify(x)}`);
      for (const d of ["up", "down"]) if (x[d] && x[d].far > 40) ok(x[d].step < x[d].far * .4, `${n}: it jumps ${d} with the keyboard: ${JSON.stringify(x)}`);
    }
    ok(r.out.colour.up.far > 150 && r.out.value.up.far > 150, `the colour box and the value pill should ride up: ${JSON.stringify(r.out)}`);
    ok(!errors.length, errors.join("; ")); await ctx.close();
  },
}, {
  name: "nothing-in-a-pop-up-moves-when-the-keyboard-has-risen",
  report: "Max, Dec 28: \"popups that spawn the keyboard after a second click instead of on open ... in most instances I tested it bugs out/flickers at the end of the animation\"",
  async run() {
    // As the phone does it: the app tells the keyboard's height as it starts to rise, and ends the page at its edge once it
    // stands. The pop-up and its parts have glided to their place by then, and the page ending there changes nothing.
    const KB = 290, W = 360, H = 740, { p, ctx, errors } = await open("app/index.html", { viewport: { width: W, height: H }, touch: true });
    const pops = {
      colour: [`(async () => { const c = Object.keys(PREF).find(k => inVersion(k) && /^#[0-9A-F]{6,8}$/i.test(String(PREF[k].default)) && SCENES[sectionOf(k)]); switchSection(sectionOf(c)); await __rt.wait(600); colorPop(c); })()`, "#cpHex"],
      choices: [`choicesDialog({ title: "T", searchHint: "Find", choices: Array.from({ length: 40 }, (_, i) => ({ value: "v" + i, label: "Choice " + i })), picked: [] }, () => {})`, "#chQ"],
      long: [`morpheNativeDialog({ id: 1, title: "T", texts: ["Some words about this setting. ".repeat(20)], inputs: [{ value: "a" }], buttons: [{ label: "OK", primary: true }, { label: "Cancel" }] })`, ".ndin"],
      short: [`morpheNativeDialog({ id: 1, title: "T", texts: ["x"], inputs: [{ value: "a" }], buttons: [{ label: "OK", primary: true }] })`, ".ndin"],
      text: [`textDialog("morphe_custom_music_package_name")`, "#dText"],
      file: [`importExportDialog()`, "#iexText"],
    };
    await p.evaluate(() => { setPicker(false); });
    for (const [n, [code, sel]] of Object.entries(pops)) {
      await p.evaluate(code); await p.evaluate(sel => $("dlgBox").querySelector(sel).scrollIntoView({ block: "nearest" }), sel); await sleep(250); await p.evaluate(() => document.activeElement?.blur()); await sleep(1000);
      const look = () => p.evaluate(async sel => { await new Promise(y => requestAnimationFrame(() => requestAnimationFrame(y))); const all = [$("dlgBox"), $("dlgBox").querySelector(sel), ...$("dlgBox").querySelectorAll(".acts .dbtn, .cpk > *, .chlist, .dbody, textarea")]; return all.map(e => { const r = e.getBoundingClientRect(); return [r.top, r.bottom].map(Math.round); }); }, sel);
      const rest = await look(), at = await p.evaluate(sel => { const r = $("dlgBox").querySelector(sel).getBoundingClientRect(); return [r.x + 30, r.y + Math.min(r.height / 2, 20)]; }, sel);
      await p.touchscreen.tap(...at); await sleep(60);
      // every frame of the way up: no step back, none that jumps
      const way = await p.evaluate(async kb => { const b = $("dlgBox"), f = [[performance.now(), b.getBoundingClientRect().bottom]]; let on = true; (function s() { if (!on) return; f.push([performance.now(), b.getBoundingClientRect().bottom]); requestAnimationFrame(s); })(); morpheKeyboard(kb); await __rt.wait(700); on = false; return f; }, KB);
      const far = way[0][1] - way.at(-1)[1], step = Math.max(...way.slice(1).map((y, i) => Math.abs(y[1] - way[i][1]) / Math.max(1, (y[0] - way[i][0]) / 17))), back = Math.max(...way.slice(1).map((y, i) => (y[1] - way[i][1]) * Math.sign(far)));
      ok(back < 1, `${n}: it goes ${back.toFixed(1)} px back on its way up`); ok(Math.abs(far) < 40 || step < Math.abs(far) * .4, `${n}: it jumps ${step.toFixed(0)} of ${far.toFixed(0)} px in a frame`);
      const risen = await look(); await p.setViewportSize({ width: W, height: H - KB }); const first = await look(); await sleep(500); const after = await look();
      for (const [when, x] of [["at once", first], ["later", after]]) ok(x.every((r, i) => r.every((y, j) => Math.abs(y - risen[i][j]) <= 1)), `${n}: the page ending at the keyboard moved it ${when}: ${JSON.stringify([risen, x])}`);
      // the browser part taking the keyboard off a second time (its visualViewport for a frame or two) is not believed
      const dart = await p.evaluate(kb => { const vv = visualViewport, b = $("dlgBox"), t = b.getBoundingClientRect().top; Object.defineProperty(vv, "height", { configurable: true, get: () => innerHeight - kb }); vv.dispatchEvent(new Event("resize")); const kbU = kbEdge(); delete vv.height; vv.dispatchEvent(new Event("resize")); return [kbU - innerHeight, b._glide ? 1 : 0, b.getBoundingClientRect().top - t]; }, KB);
      ok(dart.every(x => !x), `${n}: it darts when the browser part reports the keyboard twice: ${dart}`);
      ok(after[0][0] >= 0 && after[0][1] <= H - KB && after[1][1] <= H - KB && after.slice(2).every(r => r[1] <= after[0][1]), `${n}: not all of it is over the keyboard: ${JSON.stringify(after)}`);
      // the keyboard goes: back to its place; closed with the keyboard up: it shrinks from where it is seen
      await p.setViewportSize({ width: W, height: H }); await sleep(900); const down = await look();
      ok(down.every((r, i) => r.every((y, j) => Math.abs(y - rest[i][j]) <= 1)), `${n}: it does not go back to its place: ${JSON.stringify([rest, down])}`);
      await p.touchscreen.tap(...at); await sleep(60); await p.evaluate(kb => morpheKeyboard(kb), KB); await sleep(500); await p.setViewportSize({ width: W, height: H - KB }); await sleep(200);
      const mid = b => (b[0][0] + b[0][1]) / 2, open = mid(await look()); await p.evaluate(() => { closeDialog(); }); await p.setViewportSize({ width: W, height: H });
      const seen = await p.evaluate(async () => { await new Promise(y => requestAnimationFrame(() => requestAnimationFrame(y))); const r = $("dlgBox").getBoundingClientRect(); return (r.top + r.bottom) / 2; }); ok(Math.abs(seen - open) < 30, `${n}: closing, it drops ${(seen - open).toFixed(0)} px with the keyboard`);
      await sleep(700);
    }
    ok(!errors.length, errors.join("; ")); await ctx.close();
  },
}, {
  name: "dec28-a-pop-up-keeps-its-glass-while-it-rides-and-the-page-its-height",
  report: "Max, Dec 28: \"the hitch is fixed but at the end of animation the whole pop up flashes...also pressing ok/cancel/back doesn't have a smooth exit animation\"",
  async run() {
    // A new lens is worn only once its map is read, never one for a size the pop-up only passes; and the app is asked to
    // leave the page its height under the keyboard, so nothing is drawn again as the pop-up lands or closes.
    const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 744 }, touch: true });
    const r = await p.evaluate(async () => {
      const w = __rt.wait, box = $("dlgBox"), asked = [], worn = []; window.MorpheApp ||= {}; MorpheApp.overKeyboard = v => asked.push(v);
      uiPick("glass"); glassForced = 2; glassTierApply(); setPicker(false); await w(900);
      choicesDialog({ title: "T", searchHint: "Find", choices: Array.from({ length: 40 }, (_, i) => ({ value: "v" + i, label: "Choice " + i })), picked: [] }, () => {}); await w(900);
      let on = true; (function s() { if (!on) return; const id = /lens\d+/.exec(box.style.backdropFilter)?.[0]; if (id !== worn.at(-1)?.id) worn.push({ id, h: +document.getElementById(id)?.getAttribute("height"), read: lensRead.has(id) }); requestAnimationFrame(s); })();
      const f = $("chQ"); f.dispatchEvent(new PointerEvent("pointerdown", { bubbles: true })); f.focus({ preventScroll: true }); await w(60);
      const h0 = box.offsetHeight; morpheKeyboard(290); await w(900); const h1 = box.offsetHeight; morpheKeyboard(0); await w(900); on = false; const h2 = box.offsetHeight;
      closeDialog(); await w(400); const q = document.createElement("input"); document.body.append(q); q.focus(); q.remove();
      return { worn, hs: [h0, h1, h2], asked };
    });
    ok(r.hs[1] < r.hs[0] - 40 && r.hs[2] === r.hs[0], `the pop-up should give up height for the keyboard: ${r.hs}`);
    ok(r.worn.length === 3 && r.worn.every((x, i) => x.read && Math.abs(x.h - r.hs[i]) <= 1), `its glass must change only between its two sizes, and only to a lens already read: ${JSON.stringify(r)}`);
    ok(r.asked.join() === "true,false", `the page keeps its height under a pop-up's keyboard, not under another's: ${r.asked}`);
    ok(!errors.length, errors.join("; ")); await ctx.close();
  },
}, {
  name: "the-navigation-preview-scrolls-under-its-bar",
  report: "Max, Dec 27: \"for the live preview that contains the navigation bar, it must be scrollable. Improve also the default position\"; Match glass player controls edge \"doesn't seem to change anything\"; Show the tab as Library \"is it actually larger than what it's replacing?\"",
  async run() {
    const { p, ctx, errors } = await open("index.html", PHONE);
    const r = await p.evaluate(async () => {
      const w = __rt.wait, out = {}, E = "morphe_navigation_bar_glass_edge_match_player", S = "morphe_navigation_bar_style"; setPicker(false); switchSection("nav"); await w(700);
      const sc = () => document.querySelector("#stage .inner-scroll"), bar = () => document.querySelector("#stage .navbar").getBoundingClientRect();
      const look = () => { const r = sc().getBoundingClientRect(), b = bar(); return { more: sc().scrollHeight - sc().clientHeight, under: Math.round(r.bottom - b.top), pic: [...sc().querySelectorAll(".thumb")].some(t => { const q = t.getBoundingClientRect(); return q.top < b.top - 20 && q.bottom > b.bottom - 14; }) }; };
      out.plain = look(); setPref(S, "OPAQUE"); commit(); await w(500); out.opaque = look(); setPref(S, "DEFAULT"); setPref("morphe_navigation_bar_glass", true); commit(); await w(500); out.glass = look();
      const at = bar().top; sc().scrollTop = 400; await w(100); out.scrolled = [sc().scrollTop, Math.round(bar().top - at)]; setPref("morphe_navigation_bar_glass_round", true); commit(); await w(500); out.kept = sc().scrollTop;
      // Match glass player controls edge: both edges large side by side while it is picked, the same once it is on
      select(E); await w(500); const eds = () => [...document.querySelectorAll("#stage .edgenote .ed7")].map(e => { const c = getComputedStyle(e); return [c.borderTopWidth, c.boxShadow].join(" "); });
      out.off = eds(); setPref(E, true); commit(); await w(500); out.on = eds(); select("morphe_navigation_bar_glass"); await w(400); out.gone = eds().length;
      // Morphe locks it while Liquid glass draws the bar, and the tint's strength while there is no tint (rules written in place)
      out.open = parentsOk(E); setPref("morphe_liquid_glass", true); setPref("morphe_liquid_glass_navigation_bar", true); out.locked = !parentsOk(E); setPref("morphe_liquid_glass_navigation_bar", false); out.freed = parentsOk(E); setPref("morphe_liquid_glass", false);
      setPref("morphe_glass_player_control_buttons", true); const T = "morphe_glass_player_control_buttons_tint"; setPref(T, "none"); out.tint = [parentsOk(T + "_intensity")]; setPref(T, "ambient"); out.tint.push(parentsOk(T + "_intensity"));
      // the glass bar's width as Morphe works it out: the buttons' middle width, so Library in place of You adds a little, never the whole word
      const wide = names => glassButton(names, 412).bw * names.length; out.lib = wide(["Home", "Shorts", "", "Subscriptions", "Library"]) - wide(["Home", "Shorts", "", "Subscriptions", "You"]);
      return out;
    });
    const say = JSON.stringify(r);
    for (const n of ["plain", "glass", "opaque"]) ok(r[n].more > 300, `${n}: the page doesn't scroll: ${say}`);
    ok(r.glass.pic && r.plain.pic && r.glass.under > 40 && r.opaque.under <= 1, `a picture should run on under the bar, and the page end over an opaque one: ${say}`);
    ok(r.scrolled[0] === 400 && Math.abs(r.scrolled[1]) <= 1 && r.kept === 400, `the bar should stay and the place be kept: ${say}`);
    ok(r.off.length === 2 && r.off[0] !== r.off[1] && r.on.length === 2 && r.on[0] === r.on[1] && !r.gone, `the two edges: ${say}`);
    ok(r.open && r.locked && r.freed && !r.tint[0] && r.tint[1], `locks: ${say}`);
    ok(r.lib >= 0 && r.lib <= 12, `Library: ${say}`);
    ok(!errors.length, errors.join("; ")); await ctx.close();
  },
}, {
  name: "a-switch-morphe-made-a-list-of-has-no-card-beside-the-list",
  report: "Max, Dec 27: \"'You' tab icon offers 3 choices doesn't this setting conflict with some others mentioned here?\"; \"AI search this option has no description\"; Custom activity name \"pressing on it should show in live preview the actual placeholders\"",
  async run() {
    const { p, ctx, errors } = await open("index.html", PHONE);
    const r = await p.evaluate(async () => {
      setPicker(false); const out = {}, listed = () => new Set(SECTIONS.flatMap(s => sectionKeys(s.id) || []));
      const both = []; for (const s of SECTIONS) { switchSection(s.id); const ks = sectionKeys(); ks.forEach(k => { if (k in MERGED && MERGED[k][0] in PREF) both.push(k); }); } out.both = both; out.merged = Object.keys(MERGED).length;
      out.list = !!sectionOf("morphe_you_tab_icon"); out.ai = summaryFor("morphe_settings_ai_search_type");
      const K = "morphe_discord_rpc_custom_activity_name"; setPref("morphe_discord_rpc_enabled", true); setPref("morphe_discord_rpc_activity_name", PREF.morphe_discord_rpc_activity_name.entries.at(-1).value); commit();
      const seen = new Set(), t0 = performance.now(); __rt.show(K); while (performance.now() - t0 < 5200 * scStretch) { await __rt.wait(80); const t = [...$("canvas").querySelectorAll(".drn7")].map(e => e.textContent).join(); if (t.includes("{video.name}")) seen.add("raw"); else if (seen.has("raw") && !/\{[a-z]+\.name\}/.test(t)) seen.add("filled"); }
      out.seen = [...seen]; return out;
    });
    ok(r.merged > 3 && !r.both.length && r.list, `switches shown beside the list that replaced them: ${JSON.stringify(r)}`);
    ok(/Morphe's settings/.test(r.ai) || /settings/i.test(r.ai), `AI search has no description: ${r.ai}`);
    ok(r.seen.join() === "raw,filled", `Custom activity name should show its placeholders, then what they stand for: ${r.seen}`);
    ok(!errors.length, errors.join("; ")); await ctx.close();
  },
}, {
  name: "morphes-own-answers-show-in-the-editor",
  report: "Max, Dec 27, Auto-export settings: \"I choose a folder on my phone but then description says off ... also spawns at the same time a toast 'preview unsupported yet'\"; Select music playlists \"should first check if applicable before appearing\"",
  async run() {
    const { p, ctx, errors } = await open("app/index.html", PHONE);
    const r = await p.evaluate(async () => {
      const w = __rt.wait, K = "morphe_auto_export", out = {}, shown = () => [...document.querySelectorAll(".snack.show, .snack.on, #snack.show, .pvtoast")].map(e => e.textContent).join(" ");
      setPicker(false); goToSetting(K); await w(1200); out.section = section; out.stage = !!SCENES[section];
      select(K, "list"); previewToast(K); await w(300); out.toast = shown();
      const ext = JSON.parse(MorpheApp.state()); ext.summaries = { [K]: "Folder: Download" }; const old = MorpheApp.state; MorpheApp.state = () => JSON.stringify(ext);
      morpheReloadValues(); await w(300); MorpheApp.state = old; out.sum = summaryFor(K); out.row = document.querySelector(`#list [data-row="${K}"]`)?.textContent.includes("Folder: Download");
      morpheMessage("Sign in to choose playlists"); await w(300); out.said = document.body.innerText.includes("Sign in to choose playlists"); return out;
    });
    ok(!r.stage && !/unsupported/i.test(r.toast), `a preview toast on a page without a preview: ${JSON.stringify(r)}`);
    ok(r.sum === "Folder: Download" && r.row, `Morphe's new description should show once the folder is picked: ${JSON.stringify(r)}`);
    ok(r.said, "Morphe's message should show in the editor");
    ok(!errors.length, errors.join("; ")); await ctx.close();
  },
}, {
  name: "the-setting-that-unlocks-the-rest-stays-in-view-until-it-is-on",
  report: "Max, Dec 28: \"the setting that unlocks all the below must be pinned on scroll until enabled ... search for 'max refresh rate' and then press, setting should open (greyed out) and the main pinned setting gets a flash ... Pressing on a greyed out setting should again flash the parent one. Make sure all animations involved are smooth.\"",
  async run() {
    const bad = [];
    await Promise.all(["yt", "m3", "glass"].flatMap(d => [[d, 0], [d, 1]]).map(async ([design, part]) => {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 632 }, touch: true });
      const r = await p.evaluate(async ([design, part]) => {
        const w = __rt.wait, bad = [], sc = $("scroller"), frame = () => new Promise(f => requestAnimationFrame(f)), num = (e, n) => parseFloat(getComputedStyle(e).getPropertyValue(n)) || 0;
        const edge = () => $("stick").getBoundingClientRect().bottom, rowOf = k => document.querySelector(`#list [data-row="${k}"]`);
        // where the card starts and ends under the preview, and what it gave up
        const at = k => { const b = rowOf(k).getBoundingClientRect(), h = rowOf(k).closest(".pinned"), pd = h ? num(h, "--pd") : 0; return { top: b.top - edge(), end: b.bottom - pd - edge(), pd }; };
        const film = async (k, ms) => { const out = [], t0 = performance.now(); const more = () => pin && (pin.off || pin.k !== 1) && performance.now() - t0 < 4 * ms; /* (a busy machine: to the end of the slide) */ while (performance.now() - t0 < ms * scStretch || more()) { if (rowOf(k).closest(".pinned")) out.push(at(k).end); await frame(); } return out; };
        const calm = (f, what, up) => { const way = Math.max(...f) - Math.min(...f), back = f.slice(1).filter((y, i) => up ? y < f[i] - 1 : y > f[i] + 1).length, step = Math.max(0, ...f.slice(1).map((y, i) => Math.abs(y - f[i])));
          if (way < 30 || back || step > way * .6) bad.push(`${what}: ${Math.round(way)} px in ${f.length} frames, ${back} back, one of ${Math.round(step)} px`); };
        setTheme(design); applyTheme(); setPicker(false);
        const lit = m => rowOf(m).matches(".attn");
        for (const [sec, m] of Object.entries(MAIN_SWITCH).filter((x, i) => i % 2 === part)) {
          quickSection(sec); await w(700); if (!!state[m] !== isHideKey(m)) { setPref(m, isHideKey(m)); commit(); await w(900); }
          $("list").style.paddingBottom = "700px"; const full = rowOf(m).offsetHeight; let last = null;
          for (let y = 0; y <= 320; y += 16) {
            sc.scrollTop = y; await frame(); await frame(); const a = at(m), next = $("list").querySelector(".row.under").getBoundingClientRect().top - edge();
            if (a.top < -1 || a.end < 30) bad.push(`${sec} at ${y}: out of view (${JSON.stringify(a)})`);
            if (a.pd && a.end > 60 && a.end - next > 1) bad.push(`${sec} at ${y}: covers the next card by ${Math.round(a.end - next)} px`);
            if (last && Math.abs(a.end - last) > 18) bad.push(`${sec} at ${y}: jumped from ${Math.round(last)} to ${Math.round(a.end)}`);
            last = a.end;
          }
          const c = document.elementFromPoint(180, edge() + 20); if (!c || !rowOf(m).contains(c)) bad.push(`${sec}: something else is over the held setting`);
          if (full > 80 && last > 60) bad.push(`${sec}: held at its whole height (${Math.round(last)})`);
          const bg = getComputedStyle(rowOf(m)).backgroundColor; if (/^rgba.* 0\)$/.test(bg)) bad.push(`${sec}: the list shows through it (${bg})`);
          // a greyed setting pressed, and pressed again
          const u = [...document.querySelectorAll("#list .row.under.asleep")].find(x => x.getBoundingClientRect().top > edge() + 60);
          for (const n of [1, 2]) { select(u.dataset.row, "list"); await w(200); if (!lit(m)) bad.push(`${sec}: press ${n} on ${u.dataset.row} does not flash it`); else if (!(+getComputedStyle(rowOf(m), "::after").opacity > .1)) bad.push(`${sec}: press ${n}: the flash cannot be seen`); await w(300); }
          await w(1100); const y0 = sc.scrollTop = 320; await w(200);
          // on: it slides away, and nothing else moves; off again: it comes back
          const cards = () => rowOf(u.dataset.row).getBoundingClientRect().top; const c0 = cards();
          rowOf(m).querySelector("[data-sw]").click(); calm(await film(m, 1300), `${sec}, on`, false);
          if (document.querySelector("#list .pinned")) bad.push(`${sec}: still held once on`);
          if (Math.abs(cards() - c0) > 2 && sc.scrollTop === y0) bad.push(`${sec}: turning it on moved the list by ${Math.round(cards() - c0)} px`);
          setPref(m, isHideKey(m)); commit(); calm(await film(m, 900), `${sec}, off again`, true);
          if (at(m).top < -1) bad.push(`${sec}: not held again once off`);
          $("list").style.paddingBottom = "";
        }
        if (!part) return bad;
        // from the search
        const K = "morphe_niconico_comments_max_refresh_rate", M = "morphe_niconico_comments"; quickSection("feed"); await w(500); setSearch(true); await w(400); $("q").value = "max refresh rate"; $("q").dispatchEvent(new Event("input", { bubbles: true })); await w(600);
        document.querySelector(`[data-res="${K}"]`).click(); let seen = 0; for (let t = performance.now(); performance.now() - t < 1500 * scStretch;) { if (section === "danmaku" && rowOf(M)?.matches(".attn") && at(M).top > -1) seen = Math.max(seen, +getComputedStyle(rowOf(M), "::after").opacity); await frame(); }
        const b = rowOf(K).getBoundingClientRect(); if (seen < .8) bad.push(`search: the main setting does not flash in view (${seen})`);
        if (!rowOf(K).matches(".asleep.sel") || b.top < edge() + at(M).end - 1 || b.top > innerHeight - 40) bad.push(`search: the setting is not in view, greyed and selected (${Math.round(b.top)})`);
        // an ordinary card whose locked sub-settings are open is held until they end
        const G = Object.keys(KIDS).find(k => sectionOf(k) && !Object.values(MAIN_SWITCH).includes(k) && KIDS[k].filter(lockedByParent).length > 6); quickSection(sectionOf(G)); await w(700); $("list").style.paddingBottom = "900px";
        document.querySelector(`[data-kidpeek="${G}"]`).click(); await w(900); sc.scrollTop += rowOf(G).getBoundingClientRect().top - edge() + 200; await w(150); if (Math.abs(at(G).top) > 1.5) bad.push(`${G}: not held over its sub-settings (${Math.round(at(G).top)})`);
        const box = () => rowOf(G).closest(".unit").getBoundingClientRect().bottom - edge(); sc.scrollTop += box() - 20; await w(150); if (at(G).end > 21) bad.push(`${G}: held past its last sub-setting (${Math.round(at(G).end)})`);
        return bad;
      }, [design, part]);
      bad.push(...r.map(x => `${design}, ${x}`), ...errors); await ctx.close();
    }));
    ok(!bad.length, bad.slice(0, 14).join(" | "));
  },
}, {
  name: "liquid-glass-in-the-live-preview-bends-the-page-at-its-edges",
  report: "Dec 28 (Max): \"liquid glass in the live preview is NOT displayed/processing/rendering correctly.\" (it was a clear tint: the page behind ran straight through, where Morphe's bends it at the edges)",
  async run() {
    const bad = [];
    await Promise.all(["yt", "m3", "glass"].map(async design => {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 632 }, touch: true, dpr: 2 });
      const say = x => bad.push(`${design}: ${x}`);
      const r = await p.evaluate(async design => {
        setTheme(design); applyTheme(); setPicker(false); const st = $("stage"), w = ms => __rt.wait(ms), bad = [];
        const put = async (sec, o = {}) => { for (const k in o) setPref("morphe_" + k, o[k]); commit(); quickSection(sec); await w(900); };
        const bent = (sel, want = true) => { const l = [...st.querySelectorAll(sel)].filter(e => e.offsetWidth); if (!l.length) bad.push(`${sel}: not in the preview`);
          for (const e of l) { const id = /#(bend\d+)/.exec(e.style.backdropFilter)?.[1], f = id && document.getElementById(id); if (!!f !== want) bad.push(`${sel}: ${want ? "nothing bends the page" : "still bent"} (${e.style.backdropFilter})`);
            else if (f && Math.abs(f.querySelector("feImage").getAttribute("width") - e.offsetWidth) > 1) bad.push(`${sel}: the lens is not its size`); } };
        const G = Object.fromEntries(["navigation_bar_glass", "miniplayer_glass", "feed_glass_badges", "glass_player_control_buttons", "liquid_glass", ...["badges", "detached_search", "miniplayer", "navigation_bar", "player_buttons"].map(x => "liquid_glass_" + x)].map(k => [k, true]));
        await put("feed", G); await w(1500); bent(".fgb7");
        await put("player"); bent(".ctrls:not(.bare) .pbtn:not(.nobg), .ctrls .bigbtn"); bent(".ctrls .time");
        await put("miniplayer", { miniplayer_type: "MINIMAL_BAR" }); bent(".mini, .lgorb");
        await put("nav"); bent(".navbar, .lgorb");
        for (let n = 100; n <= 130; n += 2) { setPref("morphe_navigation_bar_glass_height", n); commit(); await w(30); if (!st.querySelector(".navbar").style.backdropFilter.includes("#bend")) bad.push(`at size ${n} the bar loses its bend`); } // (the slider dragged)
        await w(500); bent(".navbar, .lgorb"); const n = document.querySelectorAll('#lensDefs filter[id^="bend"]').length; if (n > 30) bad.push(`${n} lenses kept`);
        await put("nav", { liquid_glass_navigation_bar: false }); bent(".navbar", false); await put("nav", { liquid_glass_navigation_bar: true, navigation_bar_glass_height: 100 });
        // lines behind the bar: straight in its middle, bent near its ends
        const bar = st.querySelector(".navbar"), row = [...st.firstElementChild.children].find(e => e.contains(bar)) || bar;
        row.insertAdjacentHTML("beforebegin", `<div style="position:absolute;inset:0;background:repeating-linear-gradient(#fff 0 3px,#000 3px 6px)"></div>`);
        bar.innerHTML = ""; Object.assign(bar.style, { background: "none", boxShadow: "none" }); bar.style.setProperty("--bend", "bar 0 0"); bar.style.backdropFilter = "none"; await w(60); const b = bar.getBoundingClientRect(); return { bad, clip: { x: b.x, y: b.y, width: b.width, height: b.height } };
      }, design);
      const plain = await p.screenshot({ clip: r.clip }); await p.evaluate(async () => { const e = document.querySelector("#stage .navbar"); e.style.backdropFilter = "saturate(1)"; await __rt.wait(300); }); const glass = await p.screenshot({ clip: r.clip });
      const [mid, top] = await p.evaluate(async shots => {
        const [a, b] = await Promise.all(shots.map(async s => { const i = new Image(); i.src = "data:image/png;base64," + s; await i.decode(); const c = new OffscreenCanvas(i.width, i.height).getContext("2d"); c.drawImage(i, 0, 0); return c.getImageData(0, 0, i.width, i.height); }));
        const diff = (y0, y1) => { let n = 0, t = 0; for (let y = Math.round(a.height * y0); y < a.height * y1; y++) for (let x = a.width >> 2; x < a.width * .75; x++, t++) n += Math.abs(a.data[(y * a.width + x) * 4 + 1] - b.data[(y * a.width + x) * 4 + 1]); return Math.round(n / t); };
        return [diff(.46, .54), diff(.04, .3)];
      }, [plain, glass].map(x => x.toString("base64")));
      r.bad.forEach(say); if (top < 50 || mid > top * .6) say(`the page behind the bar is changed by ${top} at its edge and ${mid} in its middle`); errors.forEach(say); await ctx.close();
    }));
    ok(!bad.length, bad.slice(0, 12).join(" | "));
  },
}, {
  name: "dec28-the-live-previews-glass-bar-is-morphes-and-costs-a-scrolled-frame-little",
  report: "Max, Dec 28: \"the scrolling of the settings list and scrolling inside the live preview has issues with performance ... it only affects this tab\"; \"continue checking what's missing regarding the navigation bar so everything that appears in live preview looks exactly as in the live app when applied\"",
  async run() {
    const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 744 }, touch: true, dpr: 3 });
    const r = await p.evaluate(async () => {
      const w = __rt.wait, st = $("stage"), out = {}; uiPick("glass"); setPicker(false); switchSection("nav"); await w(500);
      setPref("morphe_navigation_bar_glass", true); for (const x of ["", "_navigation_bar", "_detached_search"]) setPref("morphe_liquid_glass" + x, true); commit(); await w(1200);
      const bar = () => st.querySelector(".navbar"), box = e => { const r = e.getBoundingClientRect(); return [r.x, r.y, r.width, r.height]; }, load = async u => { const i = new Image(); i.src = u; await i.decode(); return i; };
      // every map goes to the graphics side with each frame, once for each step that reads it: small, and in no filter that branches
      out.maps = await Promise.all([bar(), st.querySelector(".lgorb")].map(async e => { let px = 0, steps = 0; for (const [, id] of e.style.backdropFilter.matchAll(/#(bend\d+)/g)) for (const f of document.getElementById(id).querySelectorAll("feImage")) { const i = await load(f.getAttribute("href")), reads = f.parentElement.querySelectorAll(`[in2="${f.getAttribute("result")}"]`).length, twice = [...f.parentElement.querySelectorAll("[result]")].some(n => !["m", "b"].includes(n.getAttribute("result")) && f.parentElement.querySelectorAll(`[in="${n.getAttribute("result")}"], [in2="${n.getAttribute("result")}"]`).length > 1); px += i.width * i.height * reads * (twice ? 2 : 1); steps++; } return px / e.offsetWidth / e.offsetHeight; }));
      // the bar's light: brighter at its top left than in its middle, and the selected tab's bubble 4 dp inside the bar
      const light = async () => { const e = bar(), i = await load(/url\("(data:[^"]+)/.exec(e.style.background)[1]), c = new OffscreenCanvas(i.width, i.height).getContext("2d"); c.drawImage(i, 0, 0); const k = i.width / e.offsetWidth; return (x, y) => [...c.getImageData(Math.round(x * k), Math.round(y * k), 1, 1).data]; };
      let at = await light(); const tab = () => { const B = box(bar()), T = box(st.querySelector(".gsel")); return T[0] - B[0] + T[2] / 2; };
      out.light = [at(134, 1), at(134, 26), at(tab(), 26)]; out.plain = getComputedStyle(st.querySelector(".gsel > div"), "::before").content;
      // beside the search button the buttons are squeezed, no lower than 88 %, and all 12 dp from the screen's edges
      const [bx, , bw] = box(bar()), [ox, , ow, oh] = box(st.querySelector(".lgorb")), sc = box(st.firstElementChild); out.room = [bx - sc[0], ox - bx - bw, sc[0] + sc[2] - ox - ow].map(v => Math.round(v * 2) / 2);
      const m = new DOMMatrixReadOnly(getComputedStyle(st.querySelector(".ntab > div")).transform); out.squeeze = [m.a, m.d]; const s = box(st.querySelector(".lgorb circle")); out.icon = s[2] / oh;
      // buttons added: the bubble goes along with its button, to where the tab comes to rest
      setPref("morphe_show_search_button", true); setPref("morphe_show_settings_button", true); commit(); await w(1200); at = await light(); out.moved = [at(tab(), 26), at(tab() + 45, 26)];
      return out;
    });
    r.maps.forEach((v, i) => ok(v < 12, `${["the bar", "the search button"][i]} hands ${v.toFixed(1)} map pixels for each of its own to every frame`));
    const [rim, mid, tab] = r.light; ok(rim[3] > mid[3] + 40 && tab[3] < mid[3] && tab[0] > mid[0] + 30, `its light isn't the shader's: ${JSON.stringify(r.light)}`); ok(r.plain === "none", "the old selected mark is still under the bubble");
    ok(r.room.every((v, i) => Math.abs(v - [12, 9, 12][i]) <= 1), `the bar and the search button stand ${r.room} dp apart`); ok(r.squeeze[0] < .9 && Math.abs(r.squeeze[1] - .88) < .01, `the buttons beside the search button are drawn at ${r.squeeze}`);
    ok(Math.abs(r.icon - .33) < .05, `the search icon's circle is ${r.icon.toFixed(2)} of the button`); ok(r.moved[0][0] > r.moved[1][0] + 30, `the bubble did not follow its button: ${JSON.stringify(r.moved)}`);
    ok(!errors.length, errors.join("; ")); await ctx.close();
  },
}];
