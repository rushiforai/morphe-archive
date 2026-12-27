"use strict";
const { open, fakeApp, ok, fs, path, sleep } = require("../harness.js");
// Settings of every kind the app knows, each with a value of its own and another one to change to.
const CAT = JSON.parse(fs.readFileSync(path.join(__dirname, "../../../web/catalogue.json"), "utf8"));
const MANY = (() => {
  const values = {}, meta = {}, to = {};
  const add = (p, type, a, b, extra) => { values[p.key] = a; to[p.key] = b; meta[p.key] = { type, default: a, ...extra }; };
  const pick = (test, n, make) => CAT.preferences.filter(p => !(p.key in values) && test(p)).slice(0, n).forEach(make);
  pick(p => p.type === "boolean", 60, (p, i) => add(p, "boolean", i % 2 === 0, i % 2 !== 0));
  pick(p => p.type === "enum" && (p.entries || []).length > 1, 4, p => add(p, "enum", p.entries[0].value, p.entries[1].value, { entries: p.entries }));
  pick(p => p.type === "integer", 3, p => add(p, "integer", 5, 7));
  pick(p => p.type === "float", 1, p => add(p, "float", 1.5, 0.25));
  pick(p => p.type === "string", 2, p => add(p, "string", "one", "two \"quoted\"\nlines"));
  return { values, meta, to };
})();
const REPORT = "Dec 26 (analysis of 0.1.49, L-38): a reset, an undo, an import and taking back pending changes were saved one setting at a time, each with a write of Morphe's whole settings file (300 settings held the page for 863 ms)";
// the app's page, with a bridge that writes down every call it gets; has: which ways to save it knows
const page = async (has, run) => {
  const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true, ...fakeApp({ values: MANY.values, meta: MANY.meta }) });
  try {
    await p.evaluate(has => { window.__calls = []; for (const m of ["set", "setConfirmed", "setBulk", "setBulkAll"]) { delete MorpheApp[m]; if (has.includes(m)) MorpheApp[m] = (...a) => { __calls.push([m, ...a]); }; }
      for (const m of ["restart", "close", "savePending", "resetPending"]) MorpheApp[m] = () => { __calls.push([m]); }; }, has);
    await sleep(300); await run(p); ok(!errors.length, errors.join("; "));
  } finally { await ctx.close(); }
};
const ALL = ["set", "setConfirmed", "setBulk", "setBulkAll"];
// every value the app was handed by a batch, against what was asked for
const wrong = (got, want) => [...Object.keys(want).filter(k => JSON.stringify(got[k]) !== JSON.stringify(want[k])), ...Object.keys(got).filter(k => !(k in want))];

module.exports = [{
  name: "dec26-many-settings-at-once-reach-the-app-in-one-call",
  report: REPORT,
  async run() {
    await page(ALL, async p => {
      const r = await p.evaluate(({ to, from }) => {
        const take = () => __calls.splice(0), out = {}; take();
        setPrefs(to); commit(); leaveHostNow(); out.there = take();
        setPrefs(from); commit(); out.back = take(); commit(); out.idle = take(); return out;
        function leaveHostNow() { MorpheApp.restart(); }
      }, { to: MANY.to, from: MANY.values });
      ok(r.there.map(c => c[0]).join() === "setBulkAll,restart", `${Object.keys(MANY.to).length} settings changed at once, then a restart: one call with all of them, before the restart (calls: ${count(r.there)})`);
      ok(r.back.map(c => c[0]).join() === "setBulkAll", `changed back: one call (calls: ${count(r.back)})`);
      const bad = [...wrong(JSON.parse(r.there[0][1]), MANY.to), ...wrong(JSON.parse(r.back[0][1]), MANY.values)];
      ok(!bad.length, `every value as it was asked for, whatever its type: ${bad.slice(0, 5)}`);
      ok(!r.idle.length, `nothing is sent twice: ${count(r.idle)}`);
    });
  },
}, {
  name: "dec26-a-batch-keeps-taps-single-and-in-their-order",
  report: REPORT + ": a tap, and a setting waiting for its question, must be sent as before",
  async run() {
    await page(ALL, async p => {
      const [a, b, c, d] = Object.keys(MANY.to).slice(0, 4);
      const r = await p.evaluate(({ keys: [a, b, c, d], to }) => {
        const take = () => __calls.splice(0).map(x => x[0] === "setBulkAll" ? [x[0], Object.keys(JSON.parse(x[1])).join("+")] : [x[0], x[1]]).join(" "), out = {}; take();
        setPref(a, to[a]); commit(); out.tap = take();
        setPrefs({ [b]: to[b] }); setPref(c, to[c]); setPrefs({ [d]: to[d] }); commit(); out.mixed = take();
        heldKeys.add(a); setPrefs({ [a]: !to[a], [b]: !to[b] }); commit(); out.held = take(); heldKeys.delete(a); commit(); out.freed = take();
        return out;
      }, { keys: [a, b, c, d], to: MANY.to });
      ok(r.tap === `set,${a}`, `a tap is a change of its own: ${r.tap}`);
      ok(r.mixed === `setBulkAll,${b} set,${c} setBulkAll,${d}`, `the app hears the changes in their order: ${r.mixed}`);
      ok(r.held === `setBulkAll,${b}` && r.freed === `setBulkAll,${a}`, `a setting waiting for its question is left out, and sent as a batch once let go: ${r.held} / ${r.freed}`);
    });
  },
}, {
  name: "dec26-a-batch-the-app-cannot-take-is-sent-one-by-one",
  report: REPORT + ": an app without the shared call, or one that fails on it, must still get every value",
  async run() {
    for (const [what, has, fail] of [["no setBulkAll", ["set", "setConfirmed", "setBulk"]], ["setBulkAll fails", ALL, true], ["neither", ["set", "setConfirmed"]]]) await page(has, async p => {
      const r = await p.evaluate(({ to, fail }) => { if (fail) MorpheApp.setBulkAll = () => { __calls.push(["failed"]); throw new Error("Java exception was raised during method invocation"); };
        __calls.length = 0; setPrefs(to); commit(); return __calls; }, { to: MANY.to, fail });
      const got = Object.fromEntries(r.filter(c => c.length === 3).map(c => [c[1], JSON.parse(c[2])])), bad = wrong(got, MANY.to), via = has.includes("setBulk") ? "setBulk" : "set";
      ok(!bad.length && r.filter(c => c[0] === via).length === Object.keys(MANY.to).length, `${what}: every value through ${via} (calls: ${count(r)}; wrong: ${bad.slice(0, 5)})`);
      ok(!fail || r.filter(c => c[0] === "failed").length === 1, `${what}: the shared call was tried once`);
    });
  },
}, {
  name: "dec26-the-values-the-app-kept-are-drawn-once",
  report: REPORT + ". Its answer drew the page again for every setting",
  async run() {
    await page(ALL, async p => {
      const r = await p.evaluate(({ to, first }) => { const was = commit; let n = 0; window.commit = () => { n++; };
        if (!window.morpheSetValues) return { none: true };
        __calls.length = 0; const kept = Object.fromEntries(Object.entries(to).map(([k, v]) => [k, JSON.stringify(v)])); kept[first] = "not json"; kept.morphe_no_such_setting = "true";
        morpheSetValues(kept); const drawn = n; window.commit = was; was();
        return { drawn, off: Object.keys(to).filter(k => JSON.stringify(state[k]) !== JSON.stringify(to[k])), sent: __calls.map(c => c[0]) }; }, { to: MANY.to, first: Object.keys(MANY.to)[0] });
      ok(!r.none, "the page takes the values of many settings in one answer");
      ok(r.drawn === 1, `${Object.keys(MANY.to).length} values the app kept draw the page once (drawn ${r.drawn} times)`);
      ok(r.off.join() === Object.keys(MANY.to)[0], `every value is taken, and one that cannot be read leaves the others alone (not taken: ${r.off})`);
      ok(!r.sent.length, `they are not sent to the app again: ${r.sent}`);
    });
  },
}];
function count(calls) { const n = {}; for (const c of calls) n[c[0]] = (n[c[0]] || 0) + 1; return JSON.stringify(n); }
