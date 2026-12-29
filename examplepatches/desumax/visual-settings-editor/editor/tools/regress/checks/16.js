// Regression checks, part 16 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// Max, Dec 18, with a screenshot of the phone: "Check out this button and the toast that spawns. It's a new setting.
// Fix it and adapt future automatic patching compatibility logic for simile cases". Morphe 2.7 added "Glass player
// controls background", which needs "Hide player controls background" off. The editor's catalogue did not know the
// setting yet, so all it had was Morphe's "not available": the card said "Not available with the current settings",
// a tap said "Not available here", and nothing led to the setting to change. Now Morphe names what holds a locked
// setting (LiveSettings.blockedBy, list-needs.js liveNeeds).
"use strict";
const { open, ok, sleep, fakeApp } = require("../harness.js");
const WEB = { viewport: { width: 1600, height: 980 } };
const APP = { viewport: { width: 360, height: 632 }, touch: true };
const on = (name, report, page, opts, run) => ({ name: "new-setting-lock-" + name, report, async run() {
  const { p, ctx, errors } = await open(page, opts);
  try { await run(p); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
} });
const SAID = "Max, Dec 18 (a new setting, locked): ";
const VAGUE = /Not available (with the current settings|here)/;

// A Morphe newer than the catalogue: NEW is a setting the editor has never heard of, held by HOLDS being on.
const NEW = "morphe_ve_check_new_glass_setting", HOLDS = "morphe_hide_player_control_buttons_background", OTHER = "morphe_hide_captions_button";
const row = (title, extra) => ({ type: "boolean", default: false, available: true, title, summary: "", screenTitle: "Player", subScreenTitle: "Overlay buttons", ...extra });
const newerMorphe = blockedBy => fakeApp({ version: "21.47.483", values: { [HOLDS]: true, [OTHER]: false, [NEW]: false }, meta: {
  [HOLDS]: row("Hide player controls background"), [OTHER]: row("Hide Captions button"),
  // (a title no catalogue has: under Morphe's own title the editor takes NEW for a rename of the catalogue's row, as it should)
  [NEW]: row("Check-only setting newer than the catalogue", { available: false, ...(blockedBy ? { blockedBy } : {}) }) } });
const card = (p, k) => p.evaluate(async k => { await __rt.wait(700); const c = document.querySelector(`#list [data-row="${k}"]`);
  return { text: c ? c.innerText.replace(/\s+/g, " ") : "(no card)", takeMe: !!(c && c.querySelector(".goto")), locked: !parentsOk(k), blocker: blockerOf(k) }; }, k);

module.exports = [
  on("names-the-setting-it-needs", SAID + "Glass player controls background (new in Morphe 2.7, unknown to the catalogue) was locked with \"Not available with the current settings\", a tap said \"Not available here\", and there was no Take me.", "app/index.html",
    { ...APP, ...newerMorphe({ [HOLDS]: false }) }, async p => {
    await p.evaluate(k => { setPicker(false); goToSetting(k); }, NEW);
    const a = await card(p, NEW), title = await p.evaluate(k => shownTitle(k), HOLDS);
    ok(a.locked && a.text.includes(`Needs “${title}”`) && !VAGUE.test(a.text), `the locked card names the setting it needs: ${a.text}`);
    ok(a.takeMe && a.blocker === HOLDS, `Take me leads to that setting (button, where to): ${a.takeMe}, ${a.blocker}`);
    await p.tap(`#list [data-row="${NEW}"] [role=switch]`); await sleep(600);
    const toast = await p.evaluate(() => $("snackMsg").innerText);
    ok(toast.includes(title) && !VAGUE.test(toast), `the toast of a tap names it too: ${toast}`);
    // Morphe's next answers, as they come after every change
    await p.evaluate(k => window.morpheAvailability({ [k]: true }, {}), NEW);
    const b = await card(p, NEW);
    ok(!b.locked && !b.takeMe && !/Needs/.test(b.text), `unlocked once Morphe says so: ${b.text}`);
    await p.evaluate(([k, o]) => window.morpheAvailability({ [k]: false }, { [k]: { [o]: null } }), [NEW, OTHER]);
    const c = await card(p, NEW), other = await p.evaluate(k => shownTitle(k), OTHER);
    ok(c.locked && c.takeMe && c.blocker === OTHER && c.text.includes(other), `locked again for another reason, the card names the new one: ${c.text}`);
    await p.evaluate(k => window.morpheAvailability({ [k]: false }, { [k]: {} }), NEW);
    const d = await card(p, NEW);
    ok(d.locked && !d.takeMe && d.blocker == null, `a lock Morphe names no setting for (the device, the YouTube version) offers no Take me: ${d.text}`);
  }),
  on("an-older-app-without-reasons-still-opens", SAID + "the page must keep working with an app build that sends no reasons (the editor's page and the app's Java can be of different releases).", "app/index.html",
    { ...APP, ...newerMorphe(null) }, async p => {
    await p.evaluate(k => { setPicker(false); goToSetting(k); }, NEW);
    const a = await card(p, NEW);
    ok(a.locked && !a.takeMe && VAGUE.test(a.text), `locked, with the plain line: ${a.text}`);
    await p.evaluate(k => window.morpheAvailability({ [k]: true }), NEW);
    ok(!(await card(p, NEW)).locked, "an answer without reasons still unlocks it");
  }),
  ...[{ morphe_liquid_glass: null, morphe_glass_player_control_buttons: null }, { morphe_glass_player_control_buttons: true }].map((why, i) =>
  on("a-switch-that-is-on-is-not-what-it-needs" + (i ? "-exact" : ""), "Dec 28 (Max, on his phone): \"'player and miniplayer buttons' is locked but does not offer a 'take me' button\" and \"'this setting needs liquid glass on' ... with a 'turn on' button ... it's already on and pressing 'turn on' anyway does nothing\".", "app/index.html",
    (() => { const L = "morphe_liquid_glass", B = L + "_player_buttons", nav = (title, extra) => row(title, { screenTitle: "General", subScreenTitle: "Navigation bar", ...extra });
      return { ...APP, ...fakeApp({ version: "21.47.483", values: { [L]: true, [B]: true, morphe_glass_player_control_buttons: false }, meta: {
        [L]: nav("Liquid glass"), [B]: nav("Player and miniplayer buttons", { default: true, available: false, blockedBy: why }), morphe_glass_player_control_buttons: row("Glass player controls background") } }) }; })(), async p => {
    const B = "morphe_liquid_glass_player_buttons"; await p.evaluate(k => { setPicker(false); goToSetting(k); }, B);
    const a = await card(p, B), note = await p.evaluate(() => [...document.querySelectorAll("#list .kidnote")].filter(e => e.offsetParent).map(e => e.innerText).join(" "));
    ok(a.locked && a.takeMe && a.blocker === "morphe_glass_player_control_buttons" && /Glass player controls/.test(a.text), `the card names what is off and leads there: ${JSON.stringify(a)}`);
    ok(!note, `no notice asks for a setting that is on: ${note}`);
  })),
  // The class: whatever a catalogue update brings, a setting locked by another setting says which one and leads there.
  { name: "new-setting-lock-every-lock-of-the-catalogue-names-what-it-needs", limit: 300000,
    report: SAID + "\"adapt future automatic patching compatibility logic for simile cases\": every setting of the catalogue that another setting can lock must name that setting and offer the way to it, never \"Not available with the current settings\".",
    async run() {
      const { p, ctx, errors } = await open("index.html", WEB);
      try {
        const r = await p.evaluate(() => {
          setPicker(false);
          const vague = []; let rows = 0, locked = 0;
          for (const k of Object.keys(PREF)) {
            if (!PREF[k].type || !inVersion(k)) continue;
            const deps = [...new Set([...PREF[k].parents.map(x => x.key), ...availKeys(k)])].filter(x => PREF[x] && x !== k);
            if (!deps.length) continue;
            rows++;
            // the settings as they are, then each setting its rule names changed, one at a time
            const tries = [[]];
            for (const d of deps) for (const v of PREF[d].type === "boolean" ? [!state[d]] : entriesFor(d).map(e => e.value).filter(v => String(v) !== String(state[d]))) tries.push([d, v]);
            let seen = false;
            for (const [d, v] of tries) {
              const was = d ? state[d] : null; if (d) setPref(d, v);
              try {
                if (parentsOk(k)) continue;
                seen = true;
                const line = shortNeed(k), toast = needText(k), to = blockerOf(k);
                // (a lock by the device or the YouTube version names that instead, and has nowhere to lead)
                if (/^Not available (with the current settings|here)$/.test(line) || toast === "Not available here" || (!to && !/tablet|phone|Android|YouTube/i.test(line))) { vague.push(`${k} (after ${d || "nothing"} changed): "${line}" / "${toast.replace(/<[^>]*>/g, "")}" / leads to ${to}`); break; }
              } finally { if (d) setPref(d, was); }
            }
            if (seen) locked++;
          }
          return { rows, locked, vague };
        });
        ok(r.locked > 100, `the sweep locked settings at all (${r.locked} of ${r.rows})`);
        ok(!r.vague.length, `${r.vague.length} locked setting(s) do not say what they need: ${r.vague.slice(0, 5).join("; ")}`);
        ok(!errors.length, errors.join("; "));
      } finally { await ctx.close(); }
    } },
  { name: "dec27-a-setting-under-a-list-unlocks-with-the-lists-other-choices",
    report: "Max, Dec 27 (pull request 56, \"yes, fix\"): Morphe 2.9 made lists of switches, and its rule \"any choice but Never\" was read as \"the list is off\": Avoid the display cutout and four more settings stayed locked for good (the DeepL key did already)",
    async run() {
      const { p, ctx, errors } = await open("index.html", WEB);
      try {
        const r = await p.evaluate(() => {
          setPicker(false);
          const onList = Object.keys(PREF).flatMap(k => PREF[k].parents.filter(x => PREF[x.key] && PREF[x.key].type !== "boolean").map(x => k + " on " + x.key));
          const open = (k, list) => entriesFor(list).filter(e => { setPref(list, e.value); return parentsOk(k); }).map(e => e.value);
          setPref("morphe_ryd_enabled", true);
          return { onList, locks: [["morphe_translate_deepl_api_key", "morphe_translate_provider", "GOOGLE"], ["morphe_hide_status_bar_avoid_cutout", "morphe_hide_status_bar_mode", "NEVER"],
            ["morphe_ryd_feed_counts_position", "morphe_ryd_feed_likes", "OFF"]].map(([k, list, off]) => ({ k, off, open: open(k, list), all: entriesFor(list).map(e => e.value) })) };
        });
        ok(!r.onList.length, `read as a list being on or off: ${r.onList.join(", ")}`);
        for (const x of r.locks) ok(x.all.includes(x.off) && JSON.stringify(x.open) === JSON.stringify(x.all.filter(v => v !== x.off)), `open with every choice but ${x.off}: ${JSON.stringify(x)}`);
        ok(!errors.length, errors.join("; "));
      } finally { await ctx.close(); }
    } },
  { name: "glass-light-toast-reads-on-every-glass-level",
    report: "Max, Dec 18 (the toast that spawns): on a light YouTube with the Glass design, the toast was dark words on a dark pill (about 1.4:1) wherever the full glass is off",
    async run() {
      const lum = c => { const m = /(\d+), (\d+), (\d+)/.exec(c); return m ? [1, 2, 3].map(i => { const v = m[i] / 255; return v <= .03928 ? v / 12.92 : ((v + .055) / 1.055) ** 2.4; }).reduce((a, v, i) => a + v * [.2126, .7152, .0722][i], 0) : -1; };
      const { f, ctx, errors } = await open("index.html", { light: true });
      try {
        const r = await f.evaluate(async () => { setPicker(false); uiPick("glass"); await new Promise(r => setTimeout(r, 500));
          const ph = $("phone"), s = document.createElement("div"); s.className = "snack"; s.innerHTML = "Needs a setting <button>OK</button>"; ph.appendChild(s);
          const out = {}; for (const gt of ["0", "1", "2"]) { ph.dataset.gt = gt; const c = getComputedStyle(s); out[gt] = { lite: ph.classList.contains("lite"), bg: c.backgroundColor, fg: c.color, btn: getComputedStyle(s.querySelector("button")).color }; }
          s.remove(); return out; });
        for (const [gt, x] of Object.entries(r)) {
          ok(x.lite, `setup: glass level ${gt}: YouTube light gave no light look`);
          const a = lum(x.bg), b = lum(x.fg), cr = (Math.max(a, b) + .05) / (Math.min(a, b) + .05);
          ok(cr >= 4.5, `glass level ${gt}: the toast's words do not read on its pill: ${x.fg} on ${x.bg} (${cr.toFixed(1)}:1)`);
        }
        ok(!errors.length, errors.join("; "));
      } finally { await ctx.close(); }
    } },
];
