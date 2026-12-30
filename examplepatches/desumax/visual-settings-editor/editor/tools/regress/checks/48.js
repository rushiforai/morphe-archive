// Regression checks, part 48 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// The bug hunt of Dec 29, the settings catalogue: what the extractor misread, as a user meets it. The extractor itself
// is checked by tools/catalogue_test.py, the watcher's reports by check_drift.py and catalogue_losses.py --self-test.
"use strict";
const { fs, path, open, ok, sleep } = require("../harness.js");
const PAGES = ["index.html", "app/index.html"];
const check = (name, report, run, pages = PAGES, opts = {}) => ({ name: "dec29-hunt-" + name, report: "Bug hunt, Dec 29: " + report, async run() {
  for (const page of pages) {
    const { p, ctx, errors } = await open(page, opts);
    try { await run(p, page); ok(!errors.length, page + ": " + errors.join("; ")); } finally { await ctx.close(); }
  }
} });
// a setting's row in its own tab, in the middle of the screen
const row = async (p, k) => { await p.evaluate(async k => { setPicker(false); goToSetting(k); await __rt.wait(1200); }, k); return p.locator(`#list [data-row="${k}"]`).last(); };

module.exports = [
  check("a-sliders-end-says-what-it-means", "Three sliders show a bare number (100, 150, 500) at their top step where Morphe says \"No limit\", and that step is the default of all three.", async (p, page) => {
    for (const [k, on, next] of [["morphe_niconico_comments_max_length", "morphe_niconico_comments", "90"], ["morphe_niconico_comments_max_refresh_rate", "morphe_niconico_comments", "120"],
      ["morphe_live_chat_translate_max_length", "morphe_live_chat_translate", "480"]]) {
      await p.evaluate(k => { setPref(k, true); commit(); }, on);
      const r = await row(p, k), w = r.locator(".wheel"), says = async () => [await w.getAttribute("aria-valuetext"), await w.innerText()];
      const [said, text] = await says(); ok(said === "No limit" && text.includes(said) && !new RegExp(`\\b${await w.getAttribute("data-max")}\\b`).test(text), `${page} ${k} at its default: ${said} / ${text.replace(/\n/g, " ")}`);
      const out = await w.evaluate(w => { const r = document.createRange(), t = [...w.querySelectorAll(":scope > .wtrack .wi")].find(e => e.textContent === "No limit"); r.selectNodeContents(t);
        const a = r.getBoundingClientRect(), b = w.querySelector(".wlens").getBoundingClientRect(); return Math.max(b.left - a.left, a.right - b.right); });
      ok(out <= 0, `${page} ${k}: its words stick out of the wheel's band by ${out} px`);
      await w.focus(); await p.keyboard.press("ArrowDown"); await sleep(600);
      const [then] = await says(); ok(then === next, `${page} ${k} one step on: ${then}, not ${next}`);
    }
  }),
  check("shorts-download-opens-with-a-mode", "\"Show Download button\" (Shorts) can never be unlocked in the preview, whatever Download mode is chosen.", async (p, page) => {
    const k = "morphe_shorts_download_action_button", r = await row(p, k);
    ok(!/Needs a change|Take me/.test(await r.innerText()), `${page}: locked with Download mode on its default: ${await r.innerText()}`);
    const was = await p.evaluate(k => state[k], k); await r.locator("[role=switch]").first().click(); await sleep(400);
    ok(await p.evaluate(k => state[k], k) !== was, `${page}: a tap on its switch does nothing`);
    for (const [mode, opens] of [["DEFAULT", false], ["EXTERNAL", true], ["EXPORT", true]])
      ok(await p.evaluate(([k, m]) => { setPref("morphe_download_mode", m); commit(); return parentsOk(k); }, [k, mode]) === opens, `${page}: Download mode ${mode}, open: ${!opens}`);
  }),
  check("cast-without-ads-from-21-23", "The three \"Cast without ads\" settings are offered on YouTube versions where Morphe does not have them (below 21.23).", async p => {
    const ks = ["cast_menu", "quality", "codecs"].map(x => "morphe_cast_ad_free_" + x);
    const shown = async v => { await p.evaluate(v => { const e = document.getElementById("ytVer"); if (![...e.options].some(o => o.value === v)) throw new Error("no version " + v); e.value = v; e.dispatchEvent(new Event("change")); }, v); await sleep(600);
      return p.evaluate(async ks => { setPicker(false); quickSection(sectionOf("morphe_cast_screen") || sectionOf(ks[0])); await __rt.wait(900); return ks.filter(k => inVersion(k) || document.querySelector(`#list [data-row="${k}"]`)); }, ks); };
    const [old, now] = await p.evaluate(() => { const v = [...document.getElementById("ytVer").options].map(o => o.value); return [v.at(-1), v[0]]; });
    let r = await shown(old); ok(old === "20.26.46" && !r.length, `offered on YouTube ${old}: ${r}`);
    r = await shown(now); ok(r.length === 3, `on YouTube ${now} only: ${r}`);
  }, ["index.html"]),
  // The review of that fix: the editor wrote these two itself, so Morphe never asked, tied them to no account and
  // recorded nothing, with the switch on. The app now taps Morphe's row and says off until Morphe has turned it on
  check("a-switch-morphe-asks-about-goes-back-when-refused", "Series Tracker's progress switches refuse in incognito: the editor's switch must go back, and come on once Morphe turned it on.", async p => {
    const J = path.join(__dirname, "../../../../extensions/visualeditor/src/main/java/app/morphe/extension/youtube/visualeditor"), java = f => fs.readFileSync(path.join(J, f), "utf8");
    // (not every switch without persisting: Morphe's ordinary ones, BooleanSettingPreference, are like that since 2.8, and each needed two taps to go on)
    ok(/if \(!p\.isPersistent\(\) && !ordinarySwitch\(p\)\) ACTIONS\.put\(s\.key/.test(java("LiveSettings.java")) && /"app\.morphe\.extension\.shared\.settings\.preference\.BooleanSettingPreference"/.test(java("LiveSettings.java")) && /LiveSettings\.runsItself\(key\)\) \{\s*sendBack\(s\);\s*action\(key\);\s*return;/.test(java("WebEditorDialog.java")), "the app saves a switch that Morphe's own row asks about and saves");
    const k = "morphe_series_tracker_record_followed_progress", at = () => p.evaluate(k => [state[k], pendingRestart().includes(k)], k);
    await p.evaluate(k => { setPref("morphe_series_tracker", true); commit(); LIVE.values[k] = false; window.__sent = [];
      MorpheApp.set = (mk, v) => { __sent.push([mk, v]); if (mk === k) setTimeout(() => { morpheSetValues({ [mk]: "false" }); morpheMessage("Tracking cannot be enabled in incognito"); }, 40); }; }, k);
    const sw = (await row(p, k)).locator("[role=switch]").first(); await sw.click(); await sleep(1500);
    ok(await p.evaluate(k => __sent.some(([mk, v]) => mk === k && v === "true"), k), "the tap was not sent to Morphe");
    ok(String(await at()) === "false,false" && await sw.getAttribute("aria-checked") === "false", `refused, and the switch says ${await at()} / ${await sw.getAttribute("aria-checked")}`);
    ok(/incognito/.test(await p.evaluate(() => document.body.innerText)), "Morphe's reason is not shown");
    await p.evaluate(k => { const was = MorpheApp.state; MorpheApp.state = () => { const s = JSON.parse(was.call(MorpheApp)); (s.values ??= {})[k] = true; return JSON.stringify(s); }; morpheReloadValues(); }, k); await sleep(1200);
    ok((await at())[0] === true && await sw.getAttribute("aria-checked") === "true", "agreed to in Morphe's question, and the switch stays off");
  }, ["app/index.html"]),
  // (no preview shows this icon yet, they draw the pause: the button is put on the stage here)
  check("the-ionicons-play-button-as-morphe-draws-it", "The Ionicons play button is drawn off-centre because the generated icon file is older than Morphe's drawable.", async p => {
    const off = await p.evaluate(() => { const d = document.createElement("div"); d.innerHTML = styledIcons(`<div class="pbtn">${I("play")}</div>`, "IONICONS"); document.getElementById("stage").append(d);
      const s = d.querySelector("svg.sty"), a = s.getBoundingClientRect(), b = s.querySelector("path").getBoundingClientRect(); return (b.left + b.width / 2 - a.left - a.width / 2) / a.width; });
    ok(Math.abs(off - 32 / 512) < .01, `off the middle by ${off.toFixed(3)} of its width, not 0.063 ("moved right to look centered")`); // Morphe moves it 32 of 512
  }, ["index.html"]),
  { name: "dec29-hunt-what-the-checks-read-starts-them", report: "Bug hunt, Dec 29: A push that changes only the native code under extensions/ does not start the editor checks, although several checks test that code.", async run() {
    const root = path.join(__dirname, "../../../.."), read = f => fs.readFileSync(path.join(root, f), "utf8");
    const paths = [...read(".github/workflows/editor-checks.yml").split("permissions:")[0].matchAll(/^ {6}- "(.+?)"/gm)].map(m => m[1].replace("/**", ""));
    const code = fs.readdirSync(__dirname).filter(f => f !== "48.js").map(f => fs.readFileSync(path.join(__dirname, f), "utf8")).join("\n");
    const used = [...new Set([...code.matchAll(/["'/](extensions|patches|scripts|docs)\/[\w./-]+/g)].map(m => m[1]))];
    ok(used.includes("extensions") && used.every(d => paths.includes(d)), `the checks read ${used}; a push starts them for ${paths}`);
    // the release waits for a run with the same files (.github/scripts/wait_for_editor_checks.sh): the same list
    const gate = read(".github/scripts/wait_for_editor_checks.sh").match(/^PATHS=\((.+)\)/m)[1].split(" ");
    ok(String(gate.sort()) === String(paths.sort()), `the release gate compares ${gate}, a push starts the checks for ${paths}`);
  } },
];
