// Regression checks, part 39 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// Max, Dec 27, his first look at the previews of the 2.8 and 2.9 settings.
"use strict";
const { open, ok } = require("../harness.js");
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
      // the lock of Animated preview in the New tab brings up Discord Rich Presence, which unlocks it
      const K = "morphe_discord_rpc_animated_artwork", B = "morphe_discord_rpc_enabled";
      switchSection("new"); await wait(() => section === "new"); await __rt.wait(500);
      const row = () => document.querySelector(`#list [data-row="${K}"]`);
      if (!row()) { bad.push("Animated preview is not in the New tab (reviewed since? then name another here)"); return bad; }
      row().querySelector("[data-sw], .lt7, .seg3 button").click();
      if (!await wait(() => dlg()?.querySelector(`[data-sw="${B}"]`))) { bad.push("the lock of Animated preview does not bring up Discord Rich Presence"); return bad; }
      dlg().querySelector(`[data-sw="${B}"]`).click();
      if (!await wait(() => !dlg() && row() && !row().classList.contains("dis"))) bad.push("Discord Rich Presence on does not unlock Animated preview");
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
}];
