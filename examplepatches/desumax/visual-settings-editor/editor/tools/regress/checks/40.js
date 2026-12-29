// Regression checks, part 40 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// Max, Dec 28: "some of the fixes you implemented must refine the logic for future settings so they don't have these issues when
// users patch with new morphe patches versions." Morphe's rules are made up here, for settings no catalogue has: each kind of
// rule Morphe can write (Setting.java), over switches and lists of this and of other screens, in every state that locks.
"use strict";
const { open, ok, fakeApp } = require("../harness.js");
const NEW = "morphe_ve_check_future_setting";
// what the rules read: two switches beside NEW, one on another screen, and a list
const A = "morphe_hide_captions_button", B = "morphe_hide_autoplay_button", FAR = "morphe_hide_home_button", LIST = "morphe_miniplayer_type";
const sw = (title, sub = "Overlay buttons", screen = "Player") => ({ type: "boolean", default: false, available: true, title, summary: "", screenTitle: screen, subScreenTitle: sub });
// (a setting the catalogue knows, under a switch)
const OLD = "morphe_restore_home_feed_redo", UNDER = "morphe_restore_home_feed";
const V = ["DISABLED", "DEFAULT", "MINIMAL"];

module.exports = [{
  name: "dec28-a-lock-of-any-future-rule-leads-to-what-opens-it", limit: 300000,
  report: "Max, Dec 28: \"refine the logic for future settings so they don't have these issues when users patch with new morphe patches versions\" (a setting locked without Take me, or said to need a switch that is on)",
  async run() {
    const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 632 }, touch: true, ...fakeApp({ version: "21.47.483",
      values: { [A]: false, [B]: false, [FAR]: false, [LIST]: "DEFAULT", [NEW]: false, [OLD]: false, [UNDER]: false },
      meta: { [A]: sw("Hide Captions button"), [B]: sw("Hide Autoplay button"), [FAR]: sw("Hide Home button", "Navigation bar", "General"),
        [LIST]: { type: "list", default: "DEFAULT", available: true, title: "Miniplayer type", summary: "", screenTitle: "Miniplayer", entries: V.map(v => ({ value: v, label: v })) },
        [OLD]: { ...sw("Show the redo button", undefined, "Feed"), available: false }, [UNDER]: sw("Restore Home feed", undefined, "Feed"),
        [NEW]: { ...sw("Check-only setting newer than the catalogue"), available: false } } }) });
    const bad = await p.evaluate(async ({ NEW, A, B, FAR, LIST, V, OLD, UNDER }) => {
      setPicker(false); goToSetting(NEW); await __rt.wait(900);
      const out = [], q = x => shownTitle(x), isOn = x => PREF[x].type === "boolean" && !!state[x];
      // a rule: does it hold, and what LiveSettings.blockedBy says of it while it doesn't
      const off = ks => ks.filter(k => !state[k]);
      const all = (...ks) => ({ say: "all of " + ks, ok: () => !off(ks).length, why: () => Object.fromEntries(off(ks).map(k => [k, off(ks).length < ks.length || ks.length === 1 ? true : null])) });
      const any = (...ks) => ({ say: "any of " + ks, ok: () => off(ks).length < ks.length, why: () => Object.fromEntries(ks.map(k => [k, ks.length === 1 ? true : null])) });
      const not = k => ({ say: "not " + k, ok: () => !state[k], why: () => ({ [k]: false }) });
      const both = (...rs) => ({ say: rs.map(r => r.say).join(" and "), ok: () => rs.every(r => r.ok()), why: () => Object.assign({}, ...rs.filter(r => !r.ok()).map(r => r.why())) });
      // (a class of its own, which names what it reads and no more)
      const own = (say, ks, f) => ({ say, ok: f, why: () => Object.fromEntries(ks.map(k => [k, null])) });
      const rules = [all(A), all(FAR), not(A), not(FAR), all(A, B), all(A, FAR), any(A, B), any(A, FAR), both(all(A), not(B)), both(all(FAR), not(A)), both(any(A, B), all(FAR)),
        own("own: a list", [LIST], () => state[LIST] === "MINIMAL"), own("own: a switch and a list", [A, LIST], () => state[A] && state[LIST] === "MINIMAL"),
        own("own: another screen's switch and a list", [FAR, LIST], () => state[FAR] && state[LIST] !== "DISABLED"), own("own: two switches", [A, FAR], () => state[A] && state[FAR]), own("own: a switch off", [FAR], () => !state[FAR])];
      const answer = r => morpheAvailability({ [NEW]: r.ok() }, r.ok() ? {} : { [NEW]: r.why() });
      const starts = []; for (const a of [0, 1]) for (const b of [0, 1]) for (const f of [0, 1]) for (const l of ["DISABLED", "MINIMAL"]) starts.push([a, b, f, l]);
      for (const r of rules) for (const [a, b, f, l] of starts) {
        setPref(A, !!a); setPref(B, !!b); setPref(FAR, !!f); setPref(LIST, l); if (r.ok()) continue;
        const from = `${r.say}, from ${[a, b, f, l]}`;
        // as a user would: change what the card leads to, until it opens
        let n = 0; for (; !r.ok() && n < 4; n++) {
          answer(r); relockQuiet.clear(); /* (its lock's closing animation) */ const to = blockerOf(NEW), card = document.createElement("div"); card.innerHTML = rowHTML(NEW); const line = [shortNeed(NEW), needText(NEW).replace(/<[^>]*>/g, "")].join(" / ");
          if (!card.querySelector(".goto") || !to) { out.push(`${from}: no Take me (${line})`); break; }
          for (const x of [A, B, FAR]) if (isOn(x) && line.includes(`“${q(x)}” ${stateWord(x, true)}`) || !state[x] && line.includes(`“${q(x)}” ${stateWord(x, false)}`)) out.push(`${from}: asks for what is so already: ${line}`);
          if (sectionOf(to) !== section) { // (the pop-up offers it, and says which side)
            borrowPopup(NEW, to); const says = document.querySelector(".dlgwhere").innerText, rows = [...document.querySelectorAll("#dlgBox [data-row]")].map(e => e.dataset.row); closeDialog();
            if (!rows.includes(to)) out.push(`${from}: the pop-up lacks ${to}`);
            if (PREF[to].type === "boolean" && !says.includes(`${q(to)} ${stateWord(to, !state[to])}`)) out.push(`${from}: the pop-up says "${says}" with ${q(to)} ${stateWord(to, !!state[to])}`);
          }
          if (PREF[to].type === "boolean") setPref(to, !state[to]); else setPref(to, "MINIMAL");
        }
        if (!r.ok() && n === 4) out.push(`${from}: still locked after four changes`);
        answer(r); if (r.ok() && !parentsOk(NEW)) out.push(`${from}: stays locked`);
      }
      // a setting the catalogue knows, given another condition by a later Morphe: Morphe's answer is what counts
      setPref(UNDER, false); setPref(A, false); if (PREF[OLD].parents[0]?.key !== UNDER) out.push("setup: " + OLD); ext.liveAvail[OLD] = false; ext.snapCat(); ext.liveWhy = { [OLD]: { [A]: true } };
      const line = shortNeed(OLD); if (blockerOf(OLD) !== A || !line.includes(q(A))) out.push(`${OLD}, whose condition Morphe changed to ${A}: "${line}", leads to ${blockerOf(OLD)}`);
      return { out, n: rules.length * starts.length };
    }, { NEW, A, B, FAR, LIST, V, OLD, UNDER });
    await ctx.close();
    ok(!errors.length, errors.join("; ")); ok(!bad.out.length, `${bad.out.length} of ${bad.n}: ${bad.out.slice(0, 6).join(" | ")}`);
  },
}];
