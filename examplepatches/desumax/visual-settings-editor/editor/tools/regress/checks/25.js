"use strict";
const fs = require("fs"), path = require("path");
const { open, ok, VE = path.join(__dirname, "../../..") } = require("../harness.js");
const phone = async ({ theme = "glass", design = "clean", ...o } = {}) => {
  const r = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true, ...o });
  await r.p.evaluate(([theme, design]) => { setTheme(theme); if (theme === "glass") setGlassForce(2); setDesign(design); applyTheme(); renderAll(); setPicker(true, null); morpheEnter(); }, [theme, design]);
  await r.p.waitForTimeout(600); return r;
};

module.exports = [{
  name: "dec24-the-coloured-background-stays-where-it-is-when-the-keyboard-comes",
  report: "Dec 24 (Max): \"Background images gets replaced via pop in when the keyboard spawns\" (search: the glows were squeezed to the page the keyboard left)",
  async run() {
    const H = 860, KB = 330, bad = [], { p, ctx, errors } = await phone();
    try {
      // the size of every glow on the screen, in px
      const glows = () => p.evaluate(() => { const of = (e, s) => { const c = getComputedStyle(e, s); return c.backgroundImage.includes("radial-gradient(120% 55%") && e.getClientRects().length ? [`${e.id || e.className.split(" ")[0]}${s || ""} ${c.backgroundSize}`] : []; }; return [...document.querySelectorAll("body, body *")].flatMap(e => [...of(e), ...of(e, "::before")]).join("; "); });
      const type = async (what, sel) => {
        const was = await glows(); ok(was, `${what}: setup: no glow found`);
        const xy = await p.evaluate(s => { const r = document.querySelector(s).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, sel); await p.touchscreen.tap(...xy); await p.waitForTimeout(400);
        ok(await p.evaluate(() => document.activeElement.matches("input, textarea")), `${what}: setup: nothing is being typed in`);
        const before = await glows(); await p.evaluate(px => morpheKeyboard(px), KB); await p.waitForTimeout(250);
        await p.setViewportSize({ width: 395, height: H - KB }); await p.waitForTimeout(300);
        const up = await glows(); if (up !== before) bad.push(`${what}, keyboard up: ${before} became ${up}`);
        await p.setViewportSize({ width: 395, height: H }); await p.waitForTimeout(500);
        const down = await glows(); if (!down.includes(`${H}px`)) bad.push(`${what}, keyboard gone: ${down}`);
      };
      await type("search", "#btnSearch");
      await p.evaluate(() => { setSearch(false); setPref("morphe_custom_filter", true); renderAll(); setPicker(false); goToSetting("morphe_custom_filter_strings"); }); await p.waitForTimeout(1500);
      await type("a text box in the list", "[data-lin=morphe_custom_filter_strings]");
      // a page that really gets shorter still takes its glows along
      await p.evaluate(() => document.activeElement.blur()); await p.setViewportSize({ width: 395, height: 700 }); await p.waitForTimeout(300);
      const short = await glows(); if (!short.includes("700px")) bad.push("a shorter page without a keyboard: " + short);
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    ok(!bad.length, bad.join(" | "));
  },
}, {
  name: "dec24-an-expanded-card-folds-in-steps-whatever-is-pressed-next",
  report: "Dec 24 (Max): \"leaving by pressing another setting animated the setting back to normal height but pressing a toggle in another setting list pop in the new height instead, no animation\"",
  async run() {
    const bad = []; let tested = 0;
    for (const design of ["clean", "toggles"]) {
      const { p, ctx, errors } = await phone({ design });
      try {
        for (const sec of ["player", "misc"]) {
          await p.evaluate(s => { setPicker(false); quickSection(s); }, sec); await p.waitForTimeout(900);
          const pairs = await p.evaluate(() => { const rows = [...document.querySelectorAll("#list .row:not(.dis)")].filter(e => e.offsetHeight), out = [];
            rows.forEach((A, i) => { const B = rows.slice(i + 1, i + 4).find(r => !r.querySelector(".kidbtn") && r.querySelector(":scope > .side > :is(.lt7, .sw)")); if (B && A.querySelector(":scope > .txt > .sum.long")) out.push([A.dataset.row, B.dataset.row]); }); return out.slice(0, 2); });
          for (const [A, B] of pairs) for (const how of [":scope > .txt > .ttl", ":scope > .side > :is(.lt7, .sw)"]) {
            const tap = async (k, sel) => { const xy = await p.evaluate(([k, sel]) => { const b = document.querySelector(`#list .row[data-row="${k}"]`).querySelector(sel).getBoundingClientRect(); return [b.x + b.width / 2, b.y + b.height / 2]; }, [k, sel]); await p.touchscreen.tap(...xy); };
            const high = () => p.evaluate(k => document.querySelector(`#list .row[data-row="${k}"]`).offsetHeight, A);
            await p.evaluate(k => { $("scroller").scrollTop += document.querySelector(`#list .row[data-row="${k}"]`).getBoundingClientRect().top - 480; }, A); await p.waitForTimeout(250);
            const folded = await high(); await tap(A, ":scope > .txt > .ttl"); await p.waitForTimeout(700); const full = await high(); if (full < folded + 12) continue;
            await p.evaluate(k => { window.seen = []; const t0 = performance.now(), f = () => { seen.push(document.querySelector(`#list .row[data-row="${k}"]`).offsetHeight); if (performance.now() - t0 < 600) requestAnimationFrame(f); }; f(); }, A);
            await tap(B, how); await p.waitForTimeout(800); const seen = await p.evaluate(() => seen), end = seen[seen.length - 1];
            if (end !== folded) continue; // (the tap reached nothing)
            tested++; const between = new Set(seen.filter(h => h > folded + 1 && h < full - 1)).size;
            if (between < 4) bad.push(`${design} ${sec}: ${A} went from ${full} to ${folded} with ${between} heights between (${how.includes("side") ? "toggle" : "card"} of ${B} pressed)`);
          }
        }
        ok(!errors.length, errors.join("; "));
      } finally { await ctx.close(); }
    }
    ok(tested >= 8, "setup: only " + tested + " presses folded a card");
    ok(!bad.length, bad.join(" | "));
  },
}, {
  name: "dec24-no-screen-blurs-large-or-many-parts-while-its-card-opens",
  report: "Dec 24 (Max): \"'ambient mode' tab, when spawning a card with this tab it has a similar lag that was fixed in the others. Any other applicable\" (its light was two page-wide blurs behind masks, and each number of a number wheel was a layer with a blur of its own: 33 on this tab, 28 on Flying comments)",
  async run() {
    const bad = [], { p, ctx, errors } = await phone();
    try {
      const cdp = await ctx.newCDPSession(p); let layers = []; cdp.on("LayerTree.layerTreeDidChange", e => { if (e.layers) layers = e.layers; });
      await cdp.send("DOM.enable"); await cdp.send("DOM.getDocument", { depth: 0 }); await cdp.send("LayerTree.enable");
      const ids = await p.evaluate(() => { for (const k in PREF) if (state[k] === false && !/hide|disable/.test(k)) setPref(k, true); renderAll(); setPicker(false); return SECTIONS.map(s => s.id); });
      let wheels = 0;
      for (const enhanced of [true, false]) for (const id of enhanced ? ids : ["ambient"]) {
        const big = await p.evaluate(async ([id, on]) => { setPref("morphe_enhanced_ambient_mode", on); quickSection(id); renderStage(); await new Promise(r => setTimeout(r, 350));
          return [...document.querySelectorAll("#stage *")].filter(e => /blur\((?!0px)/.test(getComputedStyle(e).filter) && e.offsetWidth * e.offsetHeight > 9000).map(e => `${e.className || e.tagName} ${e.offsetWidth}x${e.offsetHeight}`); }, [id, enhanced]);
        if (big.length) bad.push(`${id}: large live blurs in the preview: ${big.join(", ")}`);
        if (!enhanced || !["ambient", "danmaku"].includes(id)) continue;
        wheels += await p.evaluate(() => document.querySelectorAll("#list .wheel .wi:not(.gone)").length);
        const nodes = layers.filter(l => l.drawsContent && l.backendNodeId).map(l => l.backendNodeId), { nodeIds } = await cdp.send("DOM.pushNodesByBackendIdsToFrontend", { backendNodeIds: nodes });
        let own = 0; for (const nodeId of nodeIds) if (nodeId) { const { attributes: a } = await cdp.send("DOM.getAttributes", { nodeId }).catch(() => ({ attributes: [] })); if (/\bwi\b/.test(a[a.indexOf("class") + 1] || "")) own++; }
        if (own) bad.push(`${id}: ${own} numbers of its wheels are layers of their own`);
      }
      ok(wheels > 20, "setup: wheels not found: " + wheels); ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    ok(!bad.length, bad.join(" | "));
  },
}, {
  name: "dec24-coming-back-to-youtube-shows-the-page-not-an-empty-background",
  report: "Dec 24 (Max): \"when leaving the youtube app with redesign open to another app, after a while returning causes the whole redesign area to flash as if refreshing\" (Android's WebView drops its drawn page out of sight. Seen on the emulator only: adb shell am send-trim-memory <YouTube> BACKGROUND, then back by the recents key, filmed; here only that the page's picture is taken, shown and taken away)",
  async run() {
    const java = fs.readFileSync(path.join(VE, "..", "extensions/visualeditor/src/main/java/app/morphe/extension/youtube/visualeditor/WebEditorDialog.java"), "utf8");
    for (const [when, what] of [["Paused", "keepPicture"], ["Stopped", "coverPage"], ["Started", "uncoverOnceDrawn"]]) ok(new RegExp(`onActivity${when}\\([^)]*\\) \\{[^}]*${what}\\(\\)`).test(java), `${what}() is no longer called when the activity is ${when.toLowerCase()}`);
    ok(/postDelayed\(done, COVER_MAX_MS\)/.test(java), "the picture has no longest time: a WebView that never answers would leave it over the page");
    ok(/public void dismiss\(\) \{[^}]*uncover\(\)/.test(java), "closing the editor leaves the picture on the settings screen");
  },
}, {
  name: "dec24-a-dropdown-opens-without-work-for-cards-out-of-sight-or-waits-for-the-graphics-chip",
  report: "Dec 24 (Max): \"'Niconico comments' need an optimization pass on the cold open of this drop down and other affected dropdowns\" (18 cards played their lock opening with 6 on screen, and the glass's pictures were fetched back from the graphics chip in the middle of the opening)",
  async run() {
    const bad = [];
    await Promise.all(["morphe_live_chat_translate", "morphe_vot_enabled", "morphe_enhanced_ambient_mode"].map(async key => {
      const { p, ctx, errors } = await phone();
      try {
        await p.evaluate(k => {
          window.chip = new Set(); const D = HTMLCanvasElement.prototype.toDataURL;
          HTMLCanvasElement.prototype.toDataURL = function (...a) { if (!this.getContext("2d")?.getContextAttributes().willReadFrequently) chip.add(`${this.width}x${this.height}`); return D.apply(this, a); };
          setPref(k, false); renderAll(); setPicker(false); quickSection(SECTIONS.map(s => s.id).find(s => MEMBERS[s].live.includes(k) || MEMBERS[s].misc.includes(k)));
        }, key); await p.waitForTimeout(1200);
        const at = () => p.evaluate(k => { const r = document.querySelector(`#list .row[data-row="${k}"]`); $("scroller").scrollTop += r.getBoundingClientRect().top - Math.max(400, document.querySelector("#stick").getBoundingClientRect().bottom + 12); const b = r.querySelector(":scope > .side > :is(.lt7, .sw)").getBoundingClientRect(); return [b.x + b.width / 2, b.y + b.height / 2]; }, key);
        await at(); await p.waitForTimeout(500); const xy = await at();
        await p.evaluate(() => { window.doors = { seen: 0, unseen: 0 }; const t0 = performance.now(), f = () => { const g = [...document.querySelectorAll("#list .lk7.go")].map(e => e.closest(".row").getBoundingClientRect()), out = g.filter(b => b.bottom < -80 || b.top > innerHeight + 80).length;
          doors.unseen = Math.max(doors.unseen, out); doors.seen = Math.max(doors.seen, g.length - out); if (performance.now() - t0 < 1800) requestAnimationFrame(f); }; f(); });
        await p.touchscreen.tap(...xy); await p.waitForTimeout(2200);
        const { doors, chip } = await p.evaluate(() => ({ doors, chip: [...chip] }));
        if (!doors.seen) bad.push(`${key}: no card on screen played its lock opening`);
        if (doors.unseen) bad.push(`${key}: ${doors.unseen} cards out of sight played their lock opening`);
        if (chip.length) bad.push(`${key}: pictures fetched back from the graphics chip: ${chip.join(", ")}`);
        if (errors.length) bad.push(`${key}: ${errors.join("; ")}`);
      } finally { await ctx.close(); }
    }));
    ok(!bad.length, bad.join(" | "));
  },
}];
