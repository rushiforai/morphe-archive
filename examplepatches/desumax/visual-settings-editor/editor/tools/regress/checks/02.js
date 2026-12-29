"use strict";
// Regression checks, part 2 (in the order they were written; reports from Nov 25 to Nov 26).
// See ../regress.js for how they run and ../README.md for how to add one.
const h = require("../harness.js");
const { routeFonts, fs, path, VE, sleep, open, ok } = h;

module.exports = [
  {
    name: "disable-new-design-pill-fits",
    report: "Nov 25 (14:35): the 'Disable new design' pill in the main menu had empty space at its right side; it should be a slightly faded red",
    async run() {
      for (const th of ["yt", "glass"]) {
        const { p, ctx } = await open("app/index.html");
        const r = await p.evaluate(async th => {
          theme = th; applyTheme(); setPicker(true); await new Promise(r => setTimeout(r, 500));
          const b = document.querySelector("[data-editor-off]"), bb = b.getBoundingClientRect(), cs = getComputedStyle(b);
          const words = [...b.querySelectorAll(".ofl")].map(s => { const rg = document.createRange(); rg.selectNodeContents(s); return rg.getBoundingClientRect().right; });
          const m = /rgba?\(([\d.]+), ([\d.]+), ([\d.]+)/.exec(cs.color);
          return { gap: Math.round(bb.right - Math.max(...words) - parseFloat(cs.paddingRight) - parseFloat(cs.borderRightWidth)), rgb: m ? m.slice(1).map(Number) : null };
        }, th);
        ok(r.gap <= 2, `${th}: ${r.gap}px of empty space at the pill's right`);
        ok(r.rgb && r.rgb[0] > r.rgb[1] + 40 && r.rgb[0] > r.rgb[2] + 40, `${th}: the pill isn't red: ${r.rgb}`);
        await ctx.close();
      }
    },
  },
  {
    name: "menu-settings-design-rows-nov30",
    report: "Nov 30 (10:26): Disable new design to the top bar as one line 'Disable redesign'; Group screens into tabs without its description and with the Off/On toggle; UI design and Settings design alike and together; the Settings design sample opens with the change, growing from the toggle, not after a delay; Miscellaneous not set apart under 'No preview · standard settings'; card titles 20% larger",
    async run() {
      for (const page of ["app/index.html", "index.html"]) {
        const { p, ctx } = await open(page);
        const r = await p.evaluate(async () => {
          const W = ms => new Promise(r => setTimeout(r, ms)), out = {};
          setPicker(true); await W(700);
          const off = document.querySelector("#barOff"), bk = $("btnBack");
          const shown = [...document.querySelector(".appbar").children].filter(x => x.offsetWidth);
          out.offNext = shown[shown.indexOf(bk) + 1] === off;
          out.offText = off ? off.textContent.trim() : "";
          out.offLines = off ? (() => { const rg = document.createRange(); rg.selectNodeContents(off.querySelector(".ofl")); return rg.getClientRects().length; })() : 0;
          out.offInMenu = !!document.querySelector("#pickGrid [data-editor-off]");
          const bar = document.querySelector(".appbar").getBoundingClientRect();
          out.barFits = shown.every(x => { const q = x.getBoundingClientRect(); return q.right <= bar.right + 1 && q.left >= bar.left - 1; });
          out.rows = [...document.querySelectorAll("#pickGrid .themerow .tt")].map(t => t.firstChild.textContent.trim());
          const tog = document.querySelector("#pickGrid [data-group-toggle]");
          out.togDesc = !!tog.querySelector("small"); out.togLt7 = !!tog.querySelector(".lt7") && !tog.querySelector(".sw");
          const ui = document.querySelector("#pickGrid [data-ui]").closest(".themerow"), de = document.querySelector("#pickGrid [data-design]").closest(".themerow");
          out.sameLook = ui.className === de.className && ui.nextElementSibling === de;
          const tx = parseFloat(getComputedStyle($("app")).getPropertyValue("--tx")) || 1;
          out.gct = parseFloat(getComputedStyle(document.querySelector("#pickGrid .gc-t")).fontSize) / tx;
          // the sample: open in the same click, growing out of the picked option
          const cur = design, pick = LIST_DESIGNS.map(d => d[0]).find(d => d !== cur);
          const b = document.querySelector(`#pickGrid [data-design="${pick}"]`), br = b.getBoundingClientRect();
          b.dispatchEvent(new PointerEvent("pointerdown", { bubbles: true, clientX: br.x + 5, clientY: br.y + 5 })); b.click();
          out.dlgNow = $("dlg").classList.contains("open");
          await W(40); const q = $("dlgBox").getBoundingClientRect();
          out.fromBtn = Math.abs((q.top + q.bottom) / 2 - (br.top + br.bottom) / 2) < 140;
          await W(900); closeDialog && closeDialog(); await W(500);
          // ungrouped: every screen in one grid, no "No preview" heading
          if (tog.getAttribute("aria-checked") === "true") document.querySelector("#pickGrid [data-group-toggle]").click(); await W(700);
          out.plain = !!document.querySelector("#pickGrid .plaincard") || /No preview/.test($("pickGrid").textContent);
          out.misc = [...document.querySelectorAll("#pickGrid .pg.pvis > .pick .pt")].some(t => /Miscellaneous/.test(t.textContent));
          out.pt = parseFloat(getComputedStyle(document.querySelector("#pickGrid .pick .pt")).fontSize) / tx;
          out.ptWant = document.documentElement.classList.contains("inapp") ? 17.4 : 16.8;
          return out;
        });
        ok(r.offNext && r.offText === "Disable" && r.offLines === 1 && !r.offInMenu, `${page}: Disable isn't one line right of the back arrow (${JSON.stringify([r.offNext, r.offText, r.offLines, r.offInMenu])})`);
        ok(r.barFits, `${page}: the menu's top bar runs past the phone`);
        ok(JSON.stringify(r.rows) === JSON.stringify(["UI design", "Settings design", "Group screens into tabs"]), `${page}: rows ${r.rows}`);
        ok(!r.togDesc && r.togLt7, `${page}: Group screens into tabs has a description or not the Off/On toggle`);
        ok(r.sameLook, `${page}: UI design and Settings design aren't alike and together`);
        ok(Math.abs(r.gct - 18) < .2, `${page}: group card title ${r.gct}px, not 18px`);
        ok(r.dlgNow && r.fromBtn, `${page}: the Settings design sample didn't open at once from the toggle (${r.dlgNow}, ${r.fromBtn})`);
        ok(!r.plain && r.misc, `${page}: Miscellaneous set apart under a "No preview" heading`);
        ok(Math.abs(r.pt - r.ptWant) < .2, `${page}: screen card title ${r.pt}px, not ${r.ptWant}px`);
        await ctx.close();
      }
    },
  },
  {
    name: "menu-fits-and-orders-nov30-1216",
    report: "Nov 30 (12:16): 'Seekbar & Gestures' cut in the grouped menu (now Seekbar&Gestures, tab lines the largest size that fits); the menu must fit one page with no scrolling on common phone sizes; Settings design toggle not the size of UI design; Group screens into tabs toggle 1.5x longer; ungrouped menu not in Morphe's order (Miscellaneous first); Miscellaneous split over two lines in App view; the top bar's screen icon sat in a round pill that looked pressable",
    async run() {
      // common phone screens (CSS px): small, 6.1-6.7 inch, large
      for (const [w, h] of [[360, 640], [360, 740], [393, 852], [412, 896], [412, 915], [430, 932], [480, 1040]]) {
        const { p, ctx } = await open("app/index.html", { viewport: { width: w, height: h } });
        await p.evaluate(() => { grouped = true; renderBar(); }); await sleep(500);
        const r = await p.evaluate(() => {
          const pk = $("picker"), pr = pk.getBoundingClientRect();
          const els = [...document.querySelectorAll("#pickGrid .gc-t, #pickGrid .gc-tabs span, #pickGrid .themerow .tt, #pickGrid .seg3 button")].filter(e => e.offsetWidth);
          return { over: pk.scrollHeight - pk.clientHeight, cut: els.filter(e => e.scrollWidth > e.clientWidth + 1).map(e => e.textContent.trim()),
            below: els.filter(e => e.getBoundingClientRect().bottom > pr.bottom + 1).map(e => e.textContent.trim()),
            seek: [...document.querySelectorAll("#pickGrid .gc-tabs span")].some(e => e.textContent.trim() === "Seekbar&Gestures") };
        });
        ok(r.over <= 1, `${w}x${h}: the menu scrolls by ${r.over}px`);
        ok(!r.cut.length && !r.below.length, `${w}x${h}: cut or below the screen: ${r.cut.concat(r.below)}`);
        ok(r.seek, `${w}x${h}: no Seekbar&Gestures tab line`);
        await ctx.close();
      }
      for (const page of ["app/index.html", "index.html"]) {
        const { p, ctx } = await open(page);
        const r = await p.evaluate(async () => {
          const W = ms => new Promise(r => setTimeout(r, ms)), out = {};
          setPicker(true); await W(700);
          const seg = [...document.querySelectorAll("#pickGrid .themerow.uirow .seg3")].map(e => [e.offsetWidth, e.offsetHeight]);
          out.seg = seg; out.segSame = seg.length === 2 && Math.abs(seg[0][0] - seg[1][0]) <= 1 && Math.abs(seg[0][1] - seg[1][1]) <= 1;
          const lt = document.querySelector("#pickGrid [data-group-toggle] .lt7"); out.lt7 = lt ? lt.offsetWidth : 0;
          const tog = document.querySelector("#pickGrid [data-group-toggle]");
          if (tog.getAttribute("aria-checked") === "true") tog.click(); await W(700);
          out.order = [...document.querySelectorAll("#pickGrid .pg.pvis > .pick")].map(b => b.dataset.sec);
          // no word broken over two lines (two words on two lines are fine)
          out.split = [];
          document.querySelectorAll("#pickGrid .pick .pt, #pickGrid .themerow .tt").forEach(t => {
            const tn = [...t.childNodes].find(n => n.nodeType === 3); if (!tn) return;
            const re = /\S+/g; let m; while ((m = re.exec(tn.data))) { const rg = document.createRange(); rg.setStart(tn, m.index); rg.setEnd(tn, m.index + m[0].length); const tops = new Set([...rg.getClientRects()].map(q => Math.round(q.top))); if (tops.size > 1) out.split.push(m[0]); }
          });
          setPicker(false); await W(900);
          const sp = $("secPill"), cs = getComputedStyle(sp);
          out.pill = [cs.backgroundColor, cs.boxShadow, sp.offsetWidth > 0];
          out.inapp = document.documentElement.classList.contains("inapp");
          return out;
        });
        ok(r.segSame, `${page}: UI design and Settings design toggles differ in size ${JSON.stringify(r.seg)}`);
        ok(r.lt7 >= 100, `${page}: Group screens into tabs toggle ${r.lt7}px, not about 1.5x its old 72px`);
        const want = ["ads", "dearrow", "feed", "channel", "explore", "look", "nav", "snackbar", "misc", "endscreen", "behaviour", "watch", "ambient", "captions", "comments", "flyout", "miniplayer", "danmaku", "player", "description", "seekbar", "shorts", "sponsorblock", "fullscreen", "playback"];
        const got = r.order.filter(x => want.includes(x)), exp = want.filter(x => r.order.includes(x));
        ok(got.length > 15 && JSON.stringify(got) === JSON.stringify(exp), `${page}: ungrouped menu not in Morphe's order: ${r.order}`);
        ok(!r.split.length, `${page}: words split over two lines: ${r.split}`);
        if (r.inapp) ok(r.pill[2] && /rgba\(0, 0, 0, 0\)|transparent/.test(r.pill[0]) && r.pill[1] === "none", `${page}: the screen icon still sits in a pill (${r.pill})`);
        await ctx.close();
      }
    },
  },
  {
    name: "lists-and-menu-nov30-1259",
    report: "Nov 30 (12:59): Volume steps read only 'Default' (Morphe shows the phone's levels, 'Default (160)'); Seekbar&Gestures broken in the web menu with grouping off (its mark on a line of its own, the card overrun); glass tabs and option pills use version 1 Deeper; Custom filter's add field jumped sideways when an entry was added; Comments carousel filter's Reset not centred under its toggle; Community cut in the two-column toggles although the left column had room",
    async run() {
      // Volume steps, both views, with Morphe's own catalogue label
      for (const page of ["app/index.html", "index.html"]) {
        const { p, ctx } = await open(page);
        const r = await p.evaluate(async () => {
          const W = ms => new Promise(r => setTimeout(r, ms)), out = {}; setPicker(false); await W(300);
          setPref("morphe_swipe_left_zone", "VOLUME"); renderList(); goToSetting("morphe_swipe_volume_steps"); await W(1500);
          out.vol = [...document.querySelectorAll('#list [data-row="morphe_swipe_volume_steps"] .opt')].filter(e => e.offsetWidth).map(e => e.textContent.trim());
          out.lens = [!!liquidKind(document.querySelector("#tabs")), !!document.getElementById("pillLens")];
          // Comments carousel filter: Reset centred under the toggle
          setPref("morphe_hide_comments_carousel", true); renderList(); goToSetting("morphe_hide_comments_carousel"); await W(1500);
          const sr = [...document.querySelectorAll(".sreset")].find(t => t.offsetWidth);
          if (sr) { const a = sr.querySelector(".resetbtn").getBoundingClientRect(), g = sr.parentElement.querySelector(".lt7, .sw").getBoundingClientRect(); out.rc = Math.abs((a.left + a.right) / 2 - (g.left + g.right) / 2); }
          // Custom filter: the add field keeps its place across, only moves down
          setPref("morphe_custom_filter", true); listSet("morphe_custom_filter_strings", ["video_action_bar", "shorts_shelf"]); renderList(); goToSetting("morphe_custom_filter_strings"); await W(1500);
          const f0 = document.querySelector('[data-lst="morphe_custom_filter_strings"] .ladd').getBoundingClientRect();
          listAdd("morphe_custom_filter_strings", "comments_entry_point"); await W(1200);
          const f1 = document.querySelector('[data-lst="morphe_custom_filter_strings"] .ladd').getBoundingClientRect();
          out.field = [Math.round(f0.left), Math.round(f1.left), f1.top >= f0.top];
          // the menu with screens not grouped: no card overrun, a title's last word keeps its mark
          grouped = false; renderBar(); setPicker(true); await W(1000);
          out.over = [...document.querySelectorAll("#pickGrid .pick:not(.gcard)")].filter(c => c.offsetWidth && c.scrollWidth > c.clientWidth + 1).map(c => c.textContent.slice(0, 20));
          out.split = [...document.querySelectorAll("#pickGrid .pick .pt .wmark")].filter(w => w.getClientRects().length > 1).map(w => w.textContent);
          out.marks = document.querySelectorAll("#pickGrid .pick .pt .wmark").length;
          return out;
        });
        ok(r.vol[0] === "Default (160)", `${page}: Volume steps first option reads ${JSON.stringify(r.vol[0])}, not "Default (160)"`);
        ok(r.lens[0] && !r.lens[1], `${page}: the tabs press with the liquid glass only (${JSON.stringify(r.lens)})`);
        ok(r.rc !== undefined && r.rc < 1.5, `${page}: Reset is ${r.rc}px off its toggle's centre`);
        ok(Math.abs(r.field[0] - r.field[1]) < 1.5 && r.field[2], `${page}: Custom filter's add field moved sideways ${JSON.stringify(r.field)}`);
        ok(!r.over.length, `${page}: menu cards overrun: ${r.over}`);
        ok(!r.split.length, `${page}: a mark broke from its word: ${r.split}`);
        await ctx.close();
      }
      // two-column toggles: a short left column gives the right one room (narrow phone)
      const { p, ctx } = await open("app/index.html", { viewport: { width: 360, height: 900 } });
      const r = await p.evaluate(async () => {
        const W = ms => new Promise(r => setTimeout(r, ms)); setPicker(false); await W(300);
        setPref("morphe_hide_comments_carousel", true); renderList(); goToSetting("morphe_hide_comments_carousel"); await W(1800);
        const g = document.querySelector(".ctl.lch2"); g.scrollIntoView({ block: "center" }); await W(300);
        return [...g.querySelectorAll(".lchn")].filter(n => n.scrollWidth > n.clientWidth + 1).map(n => n.textContent);
      });
      ok(!r.length, `360 px: Comments carousel filter names cut: ${r}`);
      await ctx.close();
    },
  },
  {
    name: "list-cards-nov30-1112",
    report: "Nov 30 (11:12): Comments carousel filter kept a description line about typing that no longer applies; Downloads sat apart from the Library / You bottom menu filter's toggles; Volume steps read 'Device default (160)' with narrow number pills",
    async run() {
      const { p, ctx } = await open("app/index.html");
      const r = await p.evaluate(async () => {
        const W = ms => new Promise(r => setTimeout(r, ms)), out = {}; setPicker(false); await W(300);
        out.sum = summaryFor("morphe_hide_comments_carousel");
        setPref("morphe_hide_account_menu", true); renderList(); goToSetting("morphe_hide_account_menu_filter_strings"); await W(1500);
        const box = document.querySelector('[data-lst="morphe_hide_account_menu_filter_strings"]');
        out.cells = box ? [...box.querySelectorAll(".lchc .lchn")].map(e => e.textContent) : [];
        out.dlRow = !!document.querySelector('#list [data-row="morphe_hide_account_menu_downloads"]');
        // Morphe 2.5.0-dev.8 took Downloads out from under the menu switch: drawn among the list's toggles only while it shares its parents
        out.shared = (PREF.morphe_hide_account_menu_filter_strings.parents || []).every(p => (PREF.morphe_hide_account_menu_downloads.parents || []).some(q => q.key === p.key));
        const b = box && box.querySelector('[data-sw="morphe_hide_account_menu_downloads"]'); const was = V("morphe_hide_account_menu_downloads");
        if (b) { b.click(); await W(600); } out.dlFlip = V("morphe_hide_account_menu_downloads") !== was; out.sel = selected;
        PREF.morphe_swipe_volume_steps.entries[0].label = "Device default (160)";
        setPref("morphe_swipe_left_zone", "VOLUME"); setPref("morphe_swipe_right_zone", "VOLUME"); renderList(); goToSetting("morphe_swipe_volume_steps"); await W(1500);
        const o = [...document.querySelectorAll('#list [data-row="morphe_swipe_volume_steps"] .opt')].filter(e => e.offsetWidth);
        out.vol = o.map(e => [e.textContent.trim(), e.offsetWidth]);
        return out;
      });
      ok(!/Enter a keyword/.test(r.sum) && /Hiding all items/.test(r.sum) && !/^\s*\u2022/.test(r.sum), `Comments carousel filter description: ${JSON.stringify(r.sum)}`);
      if (r.shared) {
        ok(r.cells[1] === "Downloads" && !r.dlRow, `Downloads is not among the menu filter's toggles in its place: ${r.cells.slice(0, 3)} (own row: ${r.dlRow})`);
        ok(r.dlFlip && r.sel === "morphe_hide_account_menu_filter_strings", `the Downloads toggle didn't switch Hide Downloads from the filter's card (${r.dlFlip}, ${r.sel})`);
      } else ok(!r.cells.includes("Downloads") && r.dlRow, `Downloads no longer hangs under the menu switch, so it needs its own row and no toggle in the filter: ${r.cells.slice(0, 3)} (own row: ${r.dlRow})`);
      const nums = r.vol.slice(1).map(x => x[1]);
      ok(r.vol[0] && r.vol[0][0] === "Default (160)", `Volume steps' first pill reads ${r.vol[0] && r.vol[0][0]}`);
      ok(nums.length === 6 && Math.max(...nums) - Math.min(...nums) <= 1 && r.vol[0][1] < nums[0] * 3, `Volume steps' number pills aren't given the room: ${JSON.stringify(r.vol)}`);
      await ctx.close();
    },
  },
  {
    name: "ambient-light-blur-and-dim-duration-nov30",
    report: "Nov 30 (11:12): Light blur in Ambient mode didn't follow Morphe's light (the whole picture blurred top to bottom); Dim duration set off no scroll when the wheel turned, and its loop carried on through a change",
    async run() {
      const { p, ctx } = await open("app/index.html");
      const r = await p.evaluate(async () => {
        const W = ms => new Promise(r => setTimeout(r, ms)), out = {}; setPicker(false); await W(300);
        setPref("morphe_enhanced_ambient_mode", true);
        // the light is one picture: how soft its edges are, from how fast it fades across the top row's end (at the film, 24 px down) and across the page's left edge, far below
        const near = async b => { setPref("morphe_enhanced_ambient_mode_blur", b); quickSection("ambient"); renderStage(); const e = document.querySelector("#stage .amb-light > div"); if (!e) return null;
          const i = new Image(); i.src = /url\("?(data:[^")]+)/.exec(e.style.background)[1]; await i.decode(); const c = document.createElement("canvas"); c.width = i.width; c.height = i.height; const g = c.getContext("2d"); g.drawImage(i, 0, 0); const q = i.width / 360, a = (x, y) => g.getImageData(Math.round(x * q), Math.round(y * q), 1, 1).data[3] / 255;
          let far = 0; while (far < 90 && a(far, 320) < .8413) far++; return [16 / (a(180, 16) - a(180, 32)) / 2.5066, far]; };
        out.b0 = await near(0); out.b100 = await near(100);
        renderList(); goToSetting("morphe_enhanced_ambient_mode_dim_duration"); await W(1500);
        const row = document.querySelector('[data-row="morphe_enhanced_ambient_mode_dim_duration"]'); row.click(); await W(2500);
        const y = () => { const c = document.querySelector("#canvas .acn7"); return c ? new DOMMatrix(getComputedStyle(c).transform).f : null; };
        const wh = row.querySelector(".wheel"), w = wheelOf(wh), cur = (V("morphe_enhanced_ambient_mode_dim_duration") - w.min) / w.step;
        wheelSet(wh, cur + 3, false); await W(80); out.y0 = y(); await W(1500); out.y1 = y(); wheelSet(wh, cur + 3, true);
        return out;
      });
      ok(r.b0 && Math.abs(r.b0[0] - 360 / 32) < 2 && Math.abs(r.b0[1] - 36) < 5, `Light blur 0: next to the film W/32, far W/10 (${r.b0})`);
      ok(r.b100 && r.b100[0] > r.b0[0] * 3.5, `Light blur 100: next to the film four times W/32 (${r.b100})`);
      ok(r.y0 !== null && Math.abs(r.y0) < 1 && r.y1 < -40, `a turn of the Dim duration wheel doesn't start one scroll (page at ${r.y0} then ${r.y1})`);
      await ctx.close();
    },
  },
  {
    name: "list-editor-entries-move-nov30",
    report: "Nov 30 (11:12): Custom filter, adding words and using the entry box had no animation",
    async run() {
      const { p, ctx } = await open("app/index.html");
      const r = await p.evaluate(async () => {
        const W = ms => new Promise(r => setTimeout(r, ms)), out = {}, K = "morphe_custom_filter_strings"; setPicker(false); await W(300);
        if (PREF.morphe_custom_filter) setPref("morphe_custom_filter", true); setPref(K, "^video_lockup"); renderList(); goToSetting(K); await W(1500);
        let box = document.querySelector(`[data-lst="${K}"]`), inp = box.querySelector(".lin"); const w0 = inp.offsetWidth;
        inp.focus(); inp.value = "channel_bar"; inp.dispatchEvent(new Event("input", { bubbles: true })); await W(600);
        out.grow = inp.offsetWidth > w0 + 20 && box.querySelector(".ladd").classList.contains("has");
        inp.dispatchEvent(new KeyboardEvent("keydown", { key: "Enter", bubbles: true })); await W(20);
        box = document.querySelector(`[data-lst="${K}"]`); const c = box.querySelector('.lchip[data-t="channel_bar"]');
        out.addMoves = !!c && c.getAnimations().length > 0; await W(700);
        box.querySelector(".lin").value = "channel_bar"; box.querySelector(".lin").dispatchEvent(new KeyboardEvent("keydown", { key: "Enter", bubbles: true })); await W(20);
        out.nope = box.querySelector(".ladd").getAnimations().some(a => a.effect && a.effect.getKeyframes().some(k => /translateX/.test(k.transform || ""))); await W(700);
        box.querySelector('.lchip[data-t="^video_lockup"] .lx').click(); await W(20);
        out.ghost = !!document.querySelector(`[data-lst="${K}"] .lghost`); await W(500); out.gone = !document.querySelector(`[data-lst="${K}"] .lghost`);
        return out;
      });
      ok(r.grow, "the entry field doesn't widen or light up while typed in");
      ok(r.addMoves, "a new entry doesn't grow out of the field");
      ok(r.nope, "a repeated entry doesn't shake the field");
      ok(r.ghost && r.gone, `a removed entry doesn't shrink away (${r.ghost}, ${r.gone})`);
      await ctx.close();
    },
  },
  {
    name: "landscape-popups-and-menu-fit",
    report: "Nov 25 (landscape): the card menu was poorly laid out, popups were cut off at the top and bottom, and card lists cut off their longest line",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 915, height: 412 } });
      const menu = await p.evaluate(() => { const pg = document.querySelector("#pickGrid .pg.pgroups"); return { cols: getComputedStyle(pg).gridTemplateColumns.split(" ").length, cut: [...document.querySelectorAll(".gc-tabs span, .gc-t")].filter(s => s.scrollWidth > s.clientWidth + 1).map(s => s.textContent) }; });
      ok(menu.cols === 3 && !menu.cut.length, `landscape menu: ${JSON.stringify(menu)}`);
      // a tall popup: the box that previews a setting from another screen, and a list dialog
      const r = await p.evaluate(async () => {
        const out = [];
        for (const open of [() => borrowPopup("morphe_hide_shorts_button", "morphe_hide_navigation_bar"), () => restartDialog && openDialog(`<h2 id="dlgTitle">T</h2>${"<p>line</p>".repeat(30)}<div class="acts"><button class="dbtn" data-x>OK</button></div>`)]) {
          open(); await new Promise(r => setTimeout(r, 700));
          const b = $("dlgBox").getBoundingClientRect(), app = $("app").getBoundingClientRect();
          out.push({ top: Math.round(b.top - app.top), bottom: Math.round(app.bottom - b.bottom) });
          closeDialog(); await new Promise(r => setTimeout(r, 400));
        }
        return out;
      });
      ok(r.every(x => x.top >= 0 && x.bottom >= 0), `popups run past the screen: ${JSON.stringify(r)}`);
      await ctx.close();
    },
  },
  {
    name: "menu-card-lists-never-cut",
    report: "Nov 25: the Player card cut off \"Seekbar & ge…\" and Watch page \"Flying comm…\" in the main menu",
    async run() {
      for (const vp of [{ width: 360, height: 740 }, { width: 384, height: 832 }, { width: 412, height: 915 }]) {
        const { p, ctx } = await open("app/index.html", { viewport: vp });
        await p.waitForTimeout(800);
        const cut = await p.evaluate(() => [...document.querySelectorAll(".gc-tabs span, .gc-t")].filter(s => s.scrollWidth > s.clientWidth + 1).map(s => s.textContent));
        ok(!cut.length, `${vp.width}x${vp.height}: cut off ${cut.join(", ")}`);
        await ctx.close();
      }
      // the web view (Max, 14:35: "doesn't happen in web view"): the menu opened from its button grows with
      // a scale, and the fit measured the words mid-growth
      for (const vp of [{ width: 1280, height: 900 }, { width: 412, height: 860 }]) {
        const { p, ctx } = await open("index.html", { viewport: vp });
        await p.evaluate(() => { grouped = true; renderBar(); setPicker(false); }); await p.waitForTimeout(400);
        await p.evaluate(() => { $("pickGrid").style.removeProperty("--gz"); $("secPill").click(); }); await p.waitForTimeout(900);
        const cut = await p.evaluate(() => [...document.querySelectorAll("#pickGrid .gc-tabs span, #pickGrid .gc-t")].filter(s => s.scrollWidth > s.clientWidth + 1).map(s => s.textContent));
        ok(!cut.length, `web ${vp.width}x${vp.height}: cut off ${cut.join(", ")}`);
        await ctx.close();
      }
    },
  },
  {
    name: "area-order-as-asked-nov25",
    report: "Nov 25 (12:49): Player controls background after the three area boxes; 'New posts' with the suggested actions (bottom), copied without \"button\"; Player menu without top/bottom boxes",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const out = {};
        setPicker(false); quickSection("player"); await new Promise(r => setTimeout(r, 600));
        const bgRow = document.querySelector('#list [data-row="morphe_hide_player_control_buttons_background"]'), box = document.querySelector('#list [data-area="Bottom area"]');
        out.bg = bgRow ? 1 : -1; out.bottom = box ? 0 : -1; if (bgRow && box) out.bg = box.compareDocumentPosition(bgRow) & Node.DOCUMENT_POSITION_FOLLOWING ? 1 : -2;
        quickSection("shorts"); await new Promise(r => setTimeout(r, 600));
        const np = document.querySelector('#list [data-row="morphe_hide_shorts_new_posts_button"]');
        out.npBox = np && np.closest("[data-area]")?.dataset.area; out.npTitle = np && np.querySelector(".ttl").textContent;
        quickSection("flyout"); await new Promise(r => setTimeout(r, 600));
        out.flyout = [...document.querySelectorAll("#list [data-area]")].map(e => e.dataset.area);
        return out;
      });
      ok(r.bottom >= 0 && r.bg > r.bottom, `Player controls background not after the Bottom area box: ${JSON.stringify(r)}`);
      ok(r.npBox === "Bottom area" && !/button/i.test(r.npTitle || "x button"), `'New posts': ${JSON.stringify(r)}`);
      ok(!r.flyout.some(a => /Top of|Bottom of/.test(a)), `Player menu boxes: ${JSON.stringify(r.flyout)}`);
      await ctx.close();
    },
  },
  {
    name: "shorts-icon-style-draws-its-icons",
    report: "Nov 25 (12:49): 'Shorts icon style' did nothing in the preview",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const out = {};
        setPicker(false); quickSection("shorts"); await new Promise(r => setTimeout(r, 500));
        for (const st of ["AUTO", "FLUENT", "PHOSPHOR"]) {
          setPref("morphe_shorts_icon_style", st); commit(); renderStage(); await new Promise(r => setTimeout(r, 100));
          const like = document.querySelector('#stage [data-k="morphe_hide_shorts_like_button"] svg');
          out[st] = like ? like.outerHTML : "";
        }
        return out;
      });
      ok(r.AUTO && r.FLUENT && r.PHOSPHOR, `no like button: ${JSON.stringify(r).slice(0, 200)}`);
      ok(r.FLUENT !== r.AUTO && r.PHOSPHOR !== r.AUTO && r.FLUENT !== r.PHOSPHOR, "the like icon is the same in every Shorts icon style");
      await ctx.close();
    },
  },
  {
    name: "shorts-menu-opens-once",
    report: "Nov 25 (12:49): Audio track, Captions and Playback speed in the Shorts menu restarted the menu's opening animation; Download in Shorts menu was a different drawing",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const out = { slides: [], download: null };
        setPref("morphe_download_mode", "EXTERNAL"); commit();
        setPicker(false); quickSection("shorts"); await new Promise(r => setTimeout(r, 500));
        for (const k of ["morphe_hide_shorts_flyout_captions", "morphe_shorts_playback_speed_flyout_button", "morphe_hide_shorts_flyout_audio_track", "morphe_shorts_download_flyout_button"]) {
          select(k, "list"); await new Promise(r => setTimeout(r, 40));
          out.slides.push(document.getAnimations().filter(a => a.animationName === "sheetup" && a.effect?.target?.closest?.("#stage")).length);
          await new Promise(r => setTimeout(r, 400));
        }
        out.download = !!document.querySelector('#stage [data-k="morphe_shorts_download_flyout_button"]');
        return out;
      });
      ok(r.slides[0] === 1, `the Shorts menu did not slide up when it opened: ${JSON.stringify(r)}`);
      ok(r.slides.slice(1).every(n => n === 0), `the Shorts menu slid up again while open: ${JSON.stringify(r)}`);
      ok(r.download, "Download in Shorts menu is not in the Shorts menu");
      await ctx.close();
    },
  },
  {
    name: "about-is-not-a-shorts-setting",
    report: "Nov 25 (12:49): 'About' was listed in Shorts and did nothing (Morphe's About row sits above every screen)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); quickSection("shorts"); await new Promise(r => setTimeout(r, 500));
        return { row: !!document.querySelector('#list [data-row="morphe_settings_screen_00_about"]'), anywhere: Object.keys(MEMBERS).filter(s => [...MEMBERS[s].live, ...MEMBERS[s].misc].includes("morphe_settings_screen_00_about")) };
      });
      ok(!r.row && !r.anywhere.length, `About is listed: ${JSON.stringify(r)}`);
      await ctx.close();
    },
  },
  {
    name: "back-swipe-shows-menu-once",
    report: "Nov 25 (14:35, severe, recurring): a Back swipe from the right in Navigation showed the menu, then the menu popped in again; sometimes a ghost popup, sometimes the menu's text resized",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { touch: true });
      for (const sec of ["nav", "player", "misc"]) {
        const r = await p.evaluate(async sec => {
          const wait = ms => new Promise(r => setTimeout(r, ms));
          setPicker(false); quickSection(sec); await wait(700);
          // the system's Back swipe starts as a press on whatever is under the finger at the right edge, then takes it over
          const btn = [...document.querySelectorAll("#list button")].filter(b => b.getBoundingClientRect().right > innerWidth - 80 && b.getBoundingClientRect().top > 300)[0] || $("btnSearch");
          const bb = btn.getBoundingClientRect(), at = { bubbles: true, clientX: bb.right - 4, clientY: bb.top + 4, pointerId: 7, pointerType: "touch" };
          btn.dispatchEvent(new PointerEvent("pointerdown", at)); btn.dispatchEvent(new PointerEvent("pointercancel", at));
          const zoom = () => $("pickGrid").style.getPropertyValue("--gz") + "/" + $("pickGrid").style.getPropertyValue("--gch");
          morpheBackStart(1, innerWidth - 4); await wait(30);
          for (let x = innerWidth - 20; x > 120; x -= 30) { morpheBackProgress(0, x); await wait(16); }
          const during = zoom();
          const seen = new Set(document.getAnimations());
          morpheBack(); await wait(900);
          const pops = document.getAnimations().filter(a => !seen.has(a) && a.effect?.target?.closest?.("#picker") && JSON.stringify(a.effect.getKeyframes()).includes("scale")).length;
          // animations that started and ended in the 900 ms: count by watching instead
          return { menupage: document.documentElement.classList.contains("menupage"), during, after: zoom(), pops, popKind: $("picker")._pop ? "running" : "none" };
        }, sec);
        // pops that ran and finished: popFrom leaves _pop set while running; sample it right after the swipe ends too
        ok(r.menupage, `${sec}: the Back swipe did not end on the menu`);
        ok(r.during === r.after, `${sec}: the menu's text resized after the swipe (${r.during} → ${r.after})`);
        ok(!r.pops && r.popKind === "none", `${sec}: the menu popped in again after the swipe`);
      }
      // and the same with the pop caught while it runs
      const again = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        setPicker(false); quickSection("nav"); await wait(700);
        const btn = [...document.querySelectorAll("#list button")].filter(b => b.getBoundingClientRect().right > innerWidth - 80)[0];
        const bb = btn.getBoundingClientRect(), at = { bubbles: true, clientX: bb.right - 4, clientY: bb.top + 4, pointerId: 8, pointerType: "touch" };
        btn.dispatchEvent(new PointerEvent("pointerdown", at)); btn.dispatchEvent(new PointerEvent("pointercancel", at));
        let popped = false; const orig = Element.prototype.animate;
        Element.prototype.animate = function (k, o) { if (this.id === "picker") popped = true; return orig.call(this, k, o); };
        morpheBackStart(1, innerWidth - 4); for (let x = innerWidth - 20; x > 120; x -= 30) { morpheBackProgress(0, x); await wait(16); }
        morpheBack(); await wait(800); Element.prototype.animate = orig;
        return popped;
      });
      ok(!again, "the menu grew from a button after the Back swipe (a second pop-in)");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "leaving-fades-out-first",
    report: "Nov 25 (14:35): leaving the redesign for YouTube's settings was abrupt; the window turned white the moment Back was triggered, then animated",
    async run() {
      const { p, ctx } = await open("app/index.html", { touch: true });
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const out = {}; let closedAt = null, t0 = 0;
        window.MorpheApp = Object.assign(window.MorpheApp || {}, { close() { closedAt = { t: performance.now() - t0, o: +getComputedStyle($("app")).opacity }; } });
        // a Back swipe on the menu page: the editor follows the finger, smaller with round corners
        morpheBackStart(1, innerWidth - 4); for (let x = innerWidth - 20; x > 200; x -= 30) { morpheBackProgress(0, x); await wait(16); }
        const m = getComputedStyle($("app")); out.peek = { t: m.transform, r: m.borderRadius };
        t0 = performance.now(); morpheBack(); await wait(500);
        out.closed = closedAt;
        return out;
      });
      ok(/matrix/.test(r.peek.t) && parseFloat(r.peek.r) > 4, `the editor did not follow a Back swipe on the menu page: ${JSON.stringify(r.peek)}`);
      ok(r.closed && r.closed.t > 120 && r.closed.o < .2, `the editor closed before it faded out: ${JSON.stringify(r.closed)}`);
      await ctx.close();
    },
  },
  {
    name: "menu-card-grows-into-screen",
    report: "Nov 25 (14:35): a menu card opens its screen with a pop-in from the card (morph); the menu from the Back arrow is 50% less bouncy",
    async run() {
      const { p, ctx } = await open("app/index.html", { touch: true });
      await p.waitForTimeout(500);
      const gid = await p.evaluate(() => groupOf("nav").id);
      const card = await p.$(`#pickGrid [data-group="${gid}"]`); await card.tap(); await p.waitForTimeout(40);
      const r = await p.evaluate(() => { const e = document.querySelector(".editor"), a = e.getAnimations().find(x => !x.animationName && !x.transitionProperty); return a ? { kf: JSON.stringify(a.effect.getKeyframes()[0]) + (a._clip ? JSON.stringify(a._clip.effect.getKeyframes()[0]) : ""), corners: getComputedStyle(e).borderTopLeftRadius, dur: a.effect.getTiming().duration } : null; });
      ok(r && /scale/.test(r.kf) && (/border-?[Rr]adius|inset\(.*round/.test(r.kf) || parseFloat(r.corners) > 0), `the screen did not grow from its card (with the card's round corners: held still since Dec 2, so they are drawn once): ${JSON.stringify(r)}`);
      await p.waitForTimeout(800);
      const easing = await p.evaluate(async () => { let e = null; const orig = Element.prototype.animate; Element.prototype.animate = function (k, o) { if (this.id === "picker") e = o && o.easing; return orig.call(this, k, o); }; $("btnBack").click(); await new Promise(r => setTimeout(r, 50)); Element.prototype.animate = orig; return e; });
      const peak = easing && Math.max(...(easing.match(/[\d.]+/g) || []).map(Number));
      ok(easing && peak > 1.01 && peak < 1.03, `the menu from the Back arrow overshoots ${peak} (the spring peaks at 1.054; half is about 1.027): ${String(easing).slice(0, 60)}`);
      await ctx.close();
    },
  },
  {
    name: "code-values-never-chips",
    report: "Nov 25 (14:35, regression in 0.1.14): 'Edit video effects' in Miscellaneous showed hundreds of removable pills with garbled code text",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(() => {
        const out = {};
        const code = '[\n  {"effect": "blur", "radius": 4},\n  {"effect": "tint", "color": "#ff0000"}\n]';
        const js = Array.from({ length: 200 }, (_, i) => `const fx${i} = applyEffect(frame, ${i});`).join("\n");
        for (const [k, v] of [["morphe_video_effects_filter", code], ["morphe_video_effects_script", js]]) {
          PREF[k] = { key: k, title: "Edit video effects", type: "string", widget: "TextPreference", default: v, parents: [] }; setPref(k, v);
          const html = controlFor(k, "");
          out[k] = { chips: (html.match(/class="lchip"/g) || []).length, field: /type="text"|data-txtbtn=/.test(html) }; // (a text box, or since Dec 1 the box that opens its dialog)
          delete PREF[k];
        }
        // a real word list keeps its chips
        out.words = (controlFor("morphe_custom_playback_speeds", "").match(/class="lchip"/g) || []).length;
        return out;
      });
      for (const k of ["morphe_video_effects_filter", "morphe_video_effects_script"]) ok(!r[k].chips && r[k].field, `${k}: ${JSON.stringify(r[k])}`);
      ok(r.words > 2, `Custom playback speeds lost its chips (${r.words})`);
      await ctx.close();
    },
  },
  {
    name: "top-bar-follows-only-the-finger",
    report: "Nov 25 (14:35): in Miscellaneous on the phone, a swipe made the top bar appear and then disappear, again on each swipe and sometimes at the top",
    async run() {
      const { p, ctx } = await open("app/index.html", { touch: true });
      await p.evaluate(async () => { setPicker(false); quickSection("misc"); await new Promise(r => setTimeout(r, 900)); });
      const cdp = await ctx.newCDPSession(p);
      const tp = (type, y) => cdp.send("Input.dispatchTouchEvent", { type, touchPoints: type === "touchEnd" ? [] : [{ x: 200, y }] });
      let y = 700; await tp("touchStart", y); for (let i = 0; i < 14; i++) { y -= 20; await tp("touchMove", y); await sleep(16); } await tp("touchEnd", y); await sleep(700);
      const r = await p.evaluate(async () => {
        const app = $("app"), sc = $("scroller"), out = { hidden: app.classList.contains("barhidden") };
        // the page moving the list by itself (a card above changing height): no finger, no bar change
        const flips = []; const mo = new MutationObserver(() => flips.push(app.classList.contains("barhidden"))); mo.observe(app, { attributes: true, attributeFilter: ["class"] });
        for (const d of [-60, -40, 50, -70]) { sc.scrollTop += d; await new Promise(r => setTimeout(r, 120)); }
        mo.disconnect(); out.flips = flips.filter((v, i, a) => i === 0 || v !== a[i - 1]).length; out.after = app.classList.contains("barhidden");
        return out;
      });
      ok(r.hidden, "a swipe down the list did not hide the top bar");
      ok(r.after && !r.flips, `the top bar flipped when the list moved by itself: ${JSON.stringify(r)}`);
      await ctx.close();
    },
  },
  {
    name: "areas-as-asked-nov25-pm",
    report: "Nov 25 (14:35): Player controls background straight after the three area boxes (asked twice); Player menu's hide switches two to a line in a box; Shorts menu toggles in the order the preview's sheet shows them",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = () => new Promise(r => setTimeout(r, 600)), out = {};
        const seq = () => [...document.querySelectorAll("#list .group > *, #list > :not(.group)")].map(e => e.dataset.area ? "@" + e.dataset.area : (e.querySelector("[data-row]") || e).dataset.row || "");
        setPicker(false); quickSection("player"); await wait();
        const s1 = seq(); out.afterBottom = s1[s1.indexOf("@Bottom area") + 1];
        quickSection("flyout"); await wait();
        out.flyBox = [...document.querySelectorAll('#list [data-area="YouTube\'s entries"] [data-row]')].map(x => x.dataset.row);
        quickSection("shorts"); await wait();
        out.shortsMenu = [...document.querySelectorAll('#list [data-area="Shorts menu"] [data-row]')].map(x => x.dataset.row.replace("morphe_", ""));
        return out;
      });
      ok(r.afterBottom === "morphe_hide_player_control_buttons_background", `after the Bottom area box comes ${r.afterBottom}`);
      ok(r.flyBox.length >= 8 && r.flyBox.includes("morphe_hide_player_flyout_speed"), `Player menu hide switches aren't boxed: ${r.flyBox.join(", ")}`);
      ok(JSON.stringify(r.shortsMenu) === JSON.stringify(["shorts_playback_speed_flyout_button", "shorts_autoplay_flyout_button", "shorts_copy_link_flyout_button", "shorts_download_flyout_button", "hide_shorts_flyout_captions", "hide_shorts_flyout_audio_track"]), `Shorts menu order: ${r.shortsMenu.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "snackbar-story-three-times-unclipped",
    report: "Nov 25 (14:35): Show messages in YouTube snackbar: loop it 3 times, 10% faster, and the right column's snackbar was clipped / broken (it hung half under the navigation bar)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const k = "morphe_native_snackbar";
        setPicker(false); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 600)); select(k, "list");
        const devs = () => [...document.querySelectorAll("#canvas .dev:not(.pt7)")];
        const seen = [0, 0], was = [false, false], bad = [];
        for (let t = 0; t < 9200; t += 100) {
          await new Promise(r => setTimeout(r, 100));
          devs().forEach((d, i) => {
            const m = d.querySelector(".msg7"), vis = !!m && +getComputedStyle(m).opacity > .9;
            if (vis && !was[i]) seen[i]++;
            was[i] = vis;
            if (vis) {
              const mb = m.getBoundingClientRect(), db = d.getBoundingClientRect(), nav = [...d.children].find(c => c !== m && c.getBoundingClientRect().bottom >= db.bottom - 8 && c.getBoundingClientRect().height < db.height / 4);
              if (mb.bottom > db.bottom - 1 || (nav && mb.bottom > nav.getBoundingClientRect().top + 1) || m.scrollWidth > m.clientWidth + 1) bad.push(`${i ? "On" : "Off"} at ${t}ms`);
            }
          });
        }
        return { seen, bad: [...new Set(bad)].slice(0, 4), hold: SCN_HOLD[k] };
      });
      ok(r.seen[0] === 3 && r.seen[1] === 3, `messages shown ${r.seen.join(" / ")} times (3 each)`);
      ok(!r.bad.length, `the message is clipped or under the navigation bar: ${r.bad.join(", ")}`);
      ok(r.hold <= 9000, `three loops take ${r.hold} ms (10% faster than 3 x 3.2 s)`);
      await ctx.close();
    },
  },
  {
    name: "pills-keep-their-side",
    report: "Nov 25 (14:35): Copy timestamp by default (severe): the black pill with the link and the time switched sides, left to right, as the story looped; fix it and make sure no story does this",
    async run() {
      const { p, ctx } = await open();
      // every story, its steps run in order without waiting: a message pill that one side shows while the
      // other shows a second pill, and later the other way round, has swapped sides
      const r = await p.evaluate(() => {
        let cur = null; const real = window.startCollected, bad = [];
        window.startCollected = list => { cur = list; };
        const texts = () => [...document.querySelectorAll("#canvas .dev:not(.pt7)")].slice(0, 2).map(d => [...d.querySelectorAll(".toastin")].filter(e => e.style.opacity !== "0").map(e => e.textContent.trim()).join("|"));
        let n = 0;
        try {
          for (const k of Object.keys(SCN)) {
            cur = null; try { setPicker(false); select(k, "list"); } catch (e) { continue; }
            if (!cur) continue; n++;
            const pairs = new Set();
            const steps = cur.slice().sort((a, b) => a[0] - b[0]);
            for (const [i, [t, f, side]] of steps.entries()) {
              const was = scSide; scSide = side; try { f(); } catch (e) {} finally { scSide = was; }
              // (read once both sides have run the steps of this moment: the left phone's step at 800 ms running before the
              // right one's is not a swap; Dec 11, Shorts speed's "1×" turning "1.5×" on both phones at once read as one)
              if (steps[i + 1] && steps[i + 1][0] === t) continue;
              const [a, c] = texts();
              if (a && c && a !== c) { if (pairs.has(c + "\n" + a)) bad.push(`${k.replace("morphe_", "")}: "${a}" / "${c}"`); pairs.add(a + "\n" + c); }
            }
          }
        } finally { window.startCollected = real; }
        return { n, bad: [...new Set(bad)].slice(0, 6) };
      });
      ok(r.n > 100, `stories run: ${r.n}`);
      ok(!r.bad.length, `pills that change sides: ${r.bad.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "time-clear-of-the-seekbar",
    report: "Nov 25 (14:35): Copy timestamp by default: the timestamp still overlapped the seekbar (it wasn't the black pill)",
    async run() {
      const { p, ctx } = await open();
      // every story with a mini seekbar: a time like 3:12 / 18:42 never touches the bar, at any step
      const r = await p.evaluate(() => {
        let cur = null; const real = window.startCollected, bad = []; let n = 0;
        window.startCollected = list => { cur = list; };
        const look = k => document.querySelectorAll("#canvas .dev").forEach(d => {
          const bar = d.querySelector(".msk"); if (!bar) return; const b = bar.getBoundingClientRect();
          [...d.querySelectorAll("*")].filter(e => !e.children.length && /\d:\d\d\s*\/\s*\d/.test(e.textContent)).forEach(e => {
            const t = e.getBoundingClientRect(); n++;
            if (t.width && t.bottom > b.top - 1 && t.top < b.bottom + 1 && t.right > b.left && t.left < b.right) bad.push(`${k.replace("morphe_", "")} (${Math.round(t.bottom - b.top)}px into the bar)`);
          });
        });
        try {
          for (const k of Object.keys(SCN)) {
            cur = null; try { setPicker(false); select(k, "list"); } catch (e) { continue; }
            if (!cur) continue; look(k);
            for (const [, f, side] of cur.slice().sort((a, b) => a[0] - b[0])) { const was = scSide; scSide = side; try { f(); } catch (e) {} finally { scSide = was; } look(k); }
          }
        } finally { window.startCollected = real; }
        return { n, bad: [...new Set(bad)].slice(0, 6) };
      });
      ok(r.n > 0, `time labels found: ${r.n}`);
      ok(!r.bad.length, `times on the seekbar: ${r.bad.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "setting-never-hides-itself",
    report: "Nov 25 (15:17): Navigation bar style broke and disappeared when Opaque was chosen (Opaque makes the glass bar unavailable, and the style row sat in the glass bar's card)",
    async run() {
      const { p, ctx } = await open();
      // every switch and every option of every setting with a parent: picking a value never hides the row
      // it was picked on
      const r = await p.evaluate(() => {
        const bad = []; let n = 0;
        for (const k of Object.keys(PARENT_OF)) {
          const pr = PREF[k]; if (!pr) continue;
          const vals = pr.type === "boolean" ? [true, false] : (pr.entries || []).map(e => e.value);
          if (!vals.length) continue;
          const was = state[k];
          for (const v of vals) {
            setPref(k, v === undefined ? was : v);
            if (!kidVisible(k)) continue; // hidden for another reason before the pick
            for (const w of vals) { if (w === v) continue; setPref(k, w); n++; if (!kidVisible(k)) bad.push(`${k.replace("morphe_", "")} = ${w}`); setPref(k, v); }
          }
          setPref(k, was);
        }
        return { n, bad: [...new Set(bad)].slice(0, 8) };
      });
      ok(r.n > 100, `picks tried: ${r.n}`);
      ok(!r.bad.length, `rows that hide themselves: ${r.bad.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "stories-as-asked-nov25-1517",
    report: "Nov 25 (15:17): Navigation bar animations loops 4 times; Narrow navigation buttons, Long press to reorder playlist videos, Search within channel without white sentences; Search within channel half-faded with Morphe's channel search icon; Open Shorts with reviewed; Subscribed channels bar shows 4 icons like Subscribed channel names; Dim while scrolling actually scrolls",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const go = async k => { setPicker(false); quickSection(sectionOf(k)); await wait(400); select(k, "list"); };
        const words = () => [...document.querySelectorAll("#canvas .sit, #canvas .sf7")].filter(e => e.offsetHeight && e.textContent.trim()).map(e => e.textContent.trim());
        const out = { lines: [], runs: 0, tapped: false, icon: false, crop: false, avatars: [], scrolled: false, dimOn: 1, dimOff: 0 };
        for (const k of ["morphe_narrow_navigation_buttons", "morphe_playlist_long_press_drag", "morphe_channel_search", "morphe_shorts_player_type", "morphe_enhanced_ambient_mode_dim_while_scrolling"]) {
          await go(k);
          const seen = new Set();
          for (let t = 0; t < 2600; t += 130) {
            await wait(130); words().forEach(w => seen.add(w));
            const devs = [...document.querySelectorAll("#canvas .dev:not(.pt7)")];
            if (k === "morphe_channel_search") { if (devs.some(d => d.innerHTML.includes("M3,11a8,8"))) out.icon = true; if (devs.length && devs.every(d => d.classList.contains("crop7"))) out.crop = true; }
            if (k === "morphe_enhanced_ambient_mode_dim_while_scrolling") devs.forEach((d, i) => {
              const c = d.querySelector(".acn7"), l = d.querySelector(".aml7"); if (!c || !l) return;
              if (new DOMMatrix(getComputedStyle(c).transform).m42 < -20) out.scrolled = true;
              const o = +getComputedStyle(l).opacity; if (i) out.dimOn = Math.min(out.dimOn, o); else out.dimOff = Math.max(out.dimOff, o);
            });
          }
          if (seen.size) out.lines.push(`${k.replace("morphe_", "")}: ${[...seen].join(" / ")}`);
        }
        // (each run switches tabs four times since Dec 10, at half speed: Home, Shorts, Subscriptions, Home, Shorts; a round
        // is counted once even when the comparison plays it only once)
        const nk = "morphe_navigation_bar_animations"; const L = SCN_HOLD[nk] || SC_HOLD; out.runs = Math.max(1, Math.floor(SC_TOTAL / (L * 1.45))) * 4;
        await go(nk);
        for (let t = 0; t < 1500 && !out.tapped; t += 40) { await wait(40); if (document.querySelector("#canvas .tap, #scFinger.tap")) out.tapped = true; }
        for (const k of ["morphe_hide_subscribed_channels_bar", "morphe_hide_subscribed_channels_bar_names"]) {
          await go(k); await wait(300);
          const d = document.querySelector("#canvas .dev");
          out.avatars.push(d ? [...d.querySelectorAll('span[style*="border-radius:50%"]')].filter(e => e.style.width === "13px").length : -1);
        }
        return out;
      });
      ok(!r.lines.length, `stories still have sentences: ${r.lines.join("; ")}`);
      ok(r.runs >= 4, `Navigation bar animations switches tabs ${r.runs} times per loop (4)`);
      ok(r.tapped, "Navigation bar animations: the finger never taps the tab");
      ok(r.icon, "Search within channel does not draw Morphe's channel search icon");
      ok(r.crop, "Search within channel phones are not half phones");
      ok(r.avatars[0] === 4 && r.avatars[1] === 4, `subscribed channels bar icons ${r.avatars.join(" / ")} (4 / 4)`);
      ok(r.scrolled, "Dim while scrolling: the page never scrolls");
      ok(r.dimOn < .4 && r.dimOff > .6, `Dim while scrolling: light on ${r.dimOn.toFixed(2)} (dims), off ${r.dimOff.toFixed(2)} (stays)`);
      await ctx.close();
    },
  },
  {
    name: "nav-style-own-card-opaque-hides-nothing",
    report: "Nov 25 (16:12): with Navigation bar style on Opaque, Narrow navigation buttons and Glass navigation bar hid; Navigation bar style should be its own card above Glass navigation bar",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const k = "morphe_navigation_bar_style";
        setPicker(false); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 500)); select(k, "list"); await new Promise(r => setTimeout(r, 500));
        document.querySelector(`[data-set="${k}"][data-val="OPAQUE"]`).click(); await new Promise(r => setTimeout(r, 1200));
        const row = x => document.querySelector(`#list .row[data-k="${x}"]`);
        const vis = x => { const e = row(x); return !!e && !e.classList.contains("hide") && e.offsetHeight > 0; };
        const top = x => row(x) ? row(x).getBoundingClientRect().top : NaN;
        return { parent: DIRECT_PARENT[k] || "", glass: vis("morphe_navigation_bar_glass"), narrow: vis("morphe_narrow_navigation_buttons"), style: vis(k), above: top(k) < top("morphe_navigation_bar_glass") };
      });
      ok(r.parent !== "morphe_navigation_bar_glass", "Navigation bar style is still inside the Glass navigation bar card");
      ok(r.style && r.glass && r.narrow, `with Opaque: style ${r.style}, glass ${r.glass}, narrow ${r.narrow} (all shown)`);
      ok(r.above, "Navigation bar style is not above Glass navigation bar");
      await ctx.close();
    },
  },
  {
    name: "channel-search-off-leaves-the-channel",
    report: "Nov 25 (16:12): Search within channel: the Off animation was not correct (YouTube's results showed inside the channel page)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const k = "morphe_channel_search";
        setPicker(false); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 400)); select(k, "list");
        await new Promise(r => setTimeout(r, 2900));
        const off = document.querySelector("#canvas .dev");
        return { banner: !!off && [...off.querySelectorAll("b")].some(b => /Fjord/.test(b.textContent) && +getComputedStyle(b.closest("div")).opacity > .5), results: !!off && !!off.querySelector(".res7") };
      });
      ok(r.results, "the Off phone never shows YouTube's results page");
      ok(!r.banner, "the Off phone still shows the channel page under the results");
      await ctx.close();
    },
  },
  {
    name: "playlist-drag-finger-on-the-row",
    report: "Nov 25 (16:12): Long press to reorder playlist videos: on the On side the finger was not on the row it dragged",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const k = "morphe_playlist_long_press_drag";
        setPicker(false); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 400)); select(k, "list");
        const worst = [];
        for (let t = 0; t < 2600; t += 60) {
          await new Promise(r => setTimeout(r, 60));
          const d = document.querySelectorAll("#canvas .dev")[1]; if (!d) continue;
          const f = d.parentElement.querySelector("#scFinger.hold, .finger.hold") || document.querySelectorAll("#canvas #scFinger")[1];
          const row = d.querySelector(".pi7"); if (!f || !row || !f.classList.contains("hold") || row.style.background !== "rgb(51, 51, 51)") continue;
          const fr = f.getBoundingClientRect(), rr = row.getBoundingClientRect(), z = d.getBoundingClientRect().width / d.clientWidth;
          const tip = fr.top; // the finger box is 0 x 0 at the touch point
          worst.push(Math.abs(tip - (rr.top + rr.height / 2)) / z);
        }
        return { n: worst.length, max: worst.length ? Math.max(...worst) : 0 };
      });
      ok(r.n > 3, `drag frames seen: ${r.n}`);
      ok(r.max < 9, `the finger is ${r.max.toFixed(1)} px off the dragged row`);
      await ctx.close();
    },
  },
  {
    name: "entering-is-leaving-reversed",
    report: "Nov 26: leaving the redesign is smooth; entering was clunky with a hitch: make it the same animation in reverse, equally smooth. Dec 5 (Max): the animation in and out matches the timing of the official YouTube app navigation (Android's screen motion: 450 ms fast_out_extra_slow_in, fade 83 ms from 50 ms in, out from 35 ms in)",
    async run() {
      const { ctx, p } = await open("app/index.html", { touch: true, init: () => {
        window.__anims = []; const real = Element.prototype.animate;
        Element.prototype.animate = function (kf, o) { if (this.id === "app") window.__anims.push({ kf: JSON.parse(JSON.stringify(kf)), d: typeof o === "number" ? o : o && o.duration, delay: (o && o.delay) || 0, e: o && o.easing }); return real.call(this, kf, o); };
      } });
      const r = await p.evaluate(async () => {
        const enter = window.__anims.slice();
        window.MorpheApp = Object.assign(window.MorpheApp || {}, { close() {} });
        morpheBack(); await new Promise(r => setTimeout(r, 700));
        return { enter, leave: window.__anims.slice(enter.length) };
      });
      const mv = l => l.find(a => a.kf.some(k => k.transform)), fd = l => l.find(a => a.kf.every(k => "opacity" in k && !k.transform));
      const em = mv(r.enter), ef = fd(r.enter), lm = mv(r.leave), lf = fd(r.leave);
      ok(em && ef && lm && lf, `entering or leaving did not animate the editor: ${JSON.stringify(r)}`);
      const a = em.kf, b = lm.kf, last = b[b.length - 1];
      ok(/scale\(\.9\)|scale\(0\.9\)/.test(a[0].transform) && a[0].borderRadius === last.borderRadius && a[0].transform === last.transform, `entering does not start where leaving ends: ${JSON.stringify(a[0])} vs ${JSON.stringify(last)}`);
      ok(/scale\(1\)/.test(a[a.length - 1].transform) && +ef.kf[0].opacity === 0 && +ef.kf[ef.kf.length - 1].opacity === 1, `entering does not end on the editor: ${JSON.stringify([a[a.length - 1], ef.kf])}`);
      ok(em.d === 450 && lm.d === 450, `the move is not Android's 450 ms: enter ${em.d}, leave ${lm.d}`);
      ok(/^linear\(/.test(em.e) && em.e === lm.e, `the move is not on fast_out_extra_slow_in both ways: ${em.e} / ${lm.e}`);
      // fast_out_extra_slow_in passes 0.4 at 16.7% and is near its end by half way
      const pts = em.e.slice(7, -1).split(",").map(x => x.trim().split(" ").map(parseFloat)), at = x => { for (let i = 1; i < pts.length; i++) if (pts[i][1] >= x * 100) { const [y0, x0] = pts[i - 1], [y1, x1] = pts[i]; return y0 + (y1 - y0) * (x * 100 - x0) / ((x1 - x0) || 1); } return 1; };
      ok(Math.abs(at(.166666) - .4) < .02 && at(.5) > .9, `the curve is not fast_out_extra_slow_in: ${at(.166666).toFixed(3)} at 16.7%, ${at(.5).toFixed(3)} at 50%`);
      ok(ef.d === 83 && ef.delay === 50 && lf.d === 83 && lf.delay === 35, `fades are not Android's: in ${ef.d} ms from ${ef.delay}, out ${lf.d} ms from ${lf.delay}`);
      await ctx.close();
    },
  },
  {
    name: "entering-shows-youtubes-background-not-black",
    report: "Dec 5 (Max): in light mode there's a black screen flash when entering the redesign menu; it should adapt to the theme so it's seamless",
    async run() {
      // native code (no headless run): the settings screen hidden before the editor comes in shows its window's
      // background, which must take YouTube's colour, and the editor's first backdrop is that same colour
      const J = path.join(VE, "..", "extensions", "visualeditor", "src", "main", "java", "app", "morphe", "extension", "youtube", "visualeditor");
      const entry = fs.readFileSync(path.join(J, "VisualEditorEntry.java"), "utf8"), dlg = fs.readFileSync(path.join(J, "WebEditorDialog.java"), "utf8");
      const pre = entry.slice(entry.indexOf("private static void preHide"), entry.indexOf("static View takePreHidden"));
      ok(/setVisibility\(View\.INVISIBLE\)/.test(pre) && /getDecorView\(\)[\s\S]*setBackgroundColor\(WebEditorDialog\.themeBackground\(activity\)\)/.test(pre), "preHide hides the settings screen without giving the window behind it YouTube's background");
      ok(/backdrop = themeBackground\(activity\);/.test(dlg), "the editor's first backdrop is not YouTube's background");
      ok(/decor\.setBackground\(preHiddenOldBg\)/.test(entry), "the window's own background is not put back when no editor opens");
      // the page: in a light YouTube everything behind the editor while it comes in is light
      const { p, ctx } = await open("app/index.html", { light: true });
      const bg = await p.evaluate(() => [getComputedStyle(document.documentElement).backgroundColor, getComputedStyle(document.body).backgroundColor]);
      ok(bg.every(c => { const m = c.match(/\d+/g).map(Number); return m[0] + m[1] + m[2] > 600; }), `behind the editor in a light YouTube: ${bg.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "entering-shows-only-the-editors-drawn-frame",
    report: "Dec 7 (Max): the black flash on opening the redesign settings still happens, most visible in light mode (filmed: #0f0f0f for 4-10 frames in every light run, from the WebView's first frames)",
    async run() {
      // native code (no headless run): the editor's view at alpha 0 was never drawn, so its WebView drew nothing until
      // the reveal and showed an empty dark frame first. The window is what hides now (the WebView keeps drawing out of
      // sight), and it shows once the WebView has the page's first screen (its visual state callback).
      const J = path.join(VE, "..", "extensions", "visualeditor", "src", "main", "java", "app", "morphe", "extension", "youtube", "visualeditor");
      const dlg = fs.readFileSync(path.join(J, "WebEditorDialog.java"), "utf8");
      const ctor = dlg.slice(dlg.indexOf("WebEditorDialog(Activity activity) {"), dlg.indexOf("public void show() {"));
      const reveal = dlg.slice(dlg.indexOf("private void reveal() {"), dlg.indexOf("private static final long ENTER_MS"));
      ok(!/root\.setAlpha\(0f\)/.test(ctor), "the editor's view is hidden with alpha 0, so its WebView draws nothing until the reveal");
      ok(/lp\.alpha = 0f;[\s\S]*setAttributes\(lp\)/.test(ctor) && /lp\.alpha = 1f;[\s\S]*setAttributes\(lp\)/.test(reveal), "the editor's window is not what hides it until the reveal");
      ok(/public void ready\(\) \{[^}]*revealOnceDrawn/.test(dlg) && /postVisualStateCallback\([\s\S]*reveal\(\)/.test(dlg), "the reveal does not wait for the WebView to have the page's first screen");
      // phone round entry2: showing the window right after the WebView had the screen still showed the frame before
      // (3 of 10 light runs), and Morphe's theme colour (pure black) sat under the page's own dark colour
      ok(/onComplete\(long requestId\) \{\s*afterPresented\(/.test(dlg) && /registerFrameCommitCallback/.test(dlg.slice(dlg.indexOf("private void afterPresented"))), "the window shows before the WebView's drawn frame has gone to the screen");
      // entry3: 1 undrawn frame in the earliest-ready runs, and a long frame at the end of the growth (format change)
      ok(/PRESENTED_FRAMES = [3-9]/.test(dlg) && /MIN_HIDDEN_MS - SystemClock\.uptimeMillis\(\)/.test(dlg), "the window shows right after the first drawn frame, however early the page was ready");
      ok(/setFormat\(android\.graphics\.PixelFormat\.TRANSLUCENT\)/.test(ctor), "the editor's window changes its format from see-through to opaque at the end of its growth");
      ok(/PRESENTED_FRAMES_COLD = \d+/.test(dlg) && /coldStart \? PRESENTED_FRAMES_COLD/.test(dlg), "the first editor since YouTube started (cold WebView) shows as early as a warm one");
      // entry4: the screen behind the menu was drawn 400 ms after ready, inside the growth's last frames (one 66-100 ms frame)
      const post = fs.readFileSync(path.join(VE, "app", "app-post.js"), "utf8");
      ok(/a\.onfinish = a\.oncancel = \(\) => \{[^}]*drawBehindSoon\(\)/.test(post) && !/drawBehind\(\); \}, 400\);/.test(post), "the screen behind the menu is drawn at a fixed time after ready, which can fall inside the editor's growth");
      const tb = dlg.slice(dlg.indexOf("static int themeBackground"), dlg.indexOf("static boolean isYouTubeDark"));
      ok(/backdrop_dark/.test(tb) && tb.indexOf("backdrop_dark") < tb.indexOf("ThemeUtils") && /putInt\(ytDark \? "backdrop_dark"/.test(dlg), "the colour behind the editor is not the page's own colour from the last visit");
      ok(/app\.morphe\.extension\.shared\.theme\.ThemeUtils/.test(dlg.slice(dlg.indexOf("static int themeBackground"))), "the colour behind the editor is not read from Morphe's ThemeUtils (its theme colours)");
      ok(/out\.put\("backdrop"/.test(dlg), "the page is not told the colour behind it");
      // the page: before it knows its colour it shows the WebView's own (the app's YouTube colour), never a dark one
      const pre = fs.readFileSync(path.join(VE, "app", "app-pre.js"), "utf8");
      ok(/LIVE\.backdrop[\s\S]{0,120}--app-bg/.test(pre), "the page does not wear the app's colour from its first paint");
      const { p, ctx } = await open("app/index.html", { light: true });
      const bg = await p.evaluate(() => { const r = document.documentElement; r.style.removeProperty("--app-bg"); const c = getComputedStyle(r).backgroundColor; applyAppColors(); return c; });
      const m = bg.match(/[\d.]+/g).map(Number), clear = m.length === 4 && m[3] === 0;
      ok(clear || m[0] + m[1] + m[2] > 600, `before the page knows its colour it shows ${bg} behind the editor`);
      await ctx.close();
    },
  },
  {
    name: "menu-card-opens-without-a-flash",
    report: "Nov 26: every card on the main menu animates open and then pops/flashes",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      for (const g of ["g_playback", "g_feed"]) {
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(800); }
        const xy = await p.evaluate(g => { const r = document.querySelector(`#pickGrid [data-group="${g}"]`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, g);
        await p.evaluate(() => { const ed = document.querySelector(".editor"), pk = $("picker"), out = window.__cg = [], t0 = performance.now();
          const f = () => { if (performance.now() - t0 > 1200) return; const es = getComputedStyle(ed), m = /matrix\(([\d.]+)/.exec(es.transform);
            out.push({ grow: document.documentElement.classList.contains("cardgrow"), op: +es.opacity, sc: m ? +m[1] : 1, pk: +getComputedStyle(pk).opacity, open: pk.classList.contains("open") }); requestAnimationFrame(f); };
          requestAnimationFrame(f); });
        await p.touchscreen.tap(xy[0], xy[1]); await sleep(1300);
        const fr = await p.evaluate(() => window.__cg), i = fr.findIndex(x => x.grow && x.op > .05);
        ok(i >= 0, `${g}: the screen did not grow out of its card`);
        ok(fr[i].sc < .6, `${g}: the first frame of the growth already shows the screen at ${Math.round(fr[i].sc * 100)}% of its size (it jumped past the card)`);
        const after = fr.slice(i).filter(x => !x.grow && !x.open);
        ok(after.length, `${g}: the growth never ended`);
        const flash = after.find(x => x.pk > .02);
        ok(!flash, `${g}: once the screen had grown, the menu showed over it again (opacity ${flash && flash.pk.toFixed(2)}) and faded out`);
      }
      await ctx.close();
    },
  },
  {
    name: "menu-is-put-away-once-the-growing-screen-covers-it",
    report: "Nov 29 (Max's phone, recorded): a card tapped within ~0.6 s of a Back showed the whole main menu for one frame near the end of its growth",
    // The phone's frame came from the WebView drawing the screen without its clip's new mask (not ready yet),
    // which a headless browser never does. What is checked is the cure: late in the growth the menu under the
    // screen is no longer drawn, so nothing can show through; early on it still shows around the card.
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      for (const c of [{ g: "g_browse", back: false }, { g: "g_feed", back: true }]) {
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(800); }
        if (c.back) { await p.evaluate(() => { quickSection("misc"); setPicker(false); }); await sleep(900); }
        const xy = await p.evaluate(g => { const r = document.querySelector(`#pickGrid [data-group="${g}"]`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, c.g);
        await p.evaluate(() => { const ed = document.querySelector(".editor"), pk = $("picker"), out = window.__pa = [], t0 = performance.now();
          const f = () => { if (performance.now() - t0 > 1500) return; const a = ed._grow, ps = getComputedStyle(pk);
            out.push({ grow: document.documentElement.classList.contains("cardgrow"), t: a && a.playState === "running" ? a.currentTime : null, shown: ps.visibility !== "hidden" && +ps.opacity > .02 }); requestAnimationFrame(f); };
          requestAnimationFrame(f); });
        if (c.back) { await p.evaluate(() => { morpheBackStart(2, 0); morpheBack(); }); await sleep(150); }
        await p.touchscreen.tap(xy[0], xy[1]); await sleep(1500);
        const fr = (await p.evaluate(() => window.__pa)).filter(x => x.grow && x.t != null);
        ok(fr.length > 3, `${c.g}${c.back ? " after a Back" : ""}: the screen did not grow out of its card`);
        const early = fr.filter(x => x.t < 100), late = fr.filter(x => x.t > .75 * 380);
        ok(early.length && early.every(x => x.shown), `${c.g}${c.back ? " after a Back" : ""}: the menu was not shown around the card as the growth began`);
        ok(late.length && late.every(x => !x.shown), `${c.g}${c.back ? " after a Back" : ""}: the menu was still drawn under the screen late in its growth (it shows through when the phone draws a frame without the screen)`);
      }
      await ctx.close();
    },
  },
  {
    name: "quick-tab-taps-land-on-the-last-tab-without-flipping",
    report: "Nov 30 (Max, phone): switching between Fullscreen and Seekbar & gestures, fast or slow, back and forth, the tabs' labels and sizes flipped between them",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { quickSection("fullscreen"); setPicker(false); }); await sleep(1500);
      const tapSeq = async (ids, gap) => {
        await p.evaluate(() => { const out = window.__ts = [], t0 = performance.now(); const f = () => { if (performance.now() - t0 > 2200) return; const s = document.querySelector('#tabs [aria-selected="true"]'); const id = s && s.dataset.tab; if (out[out.length - 1] !== id) out.push(id); requestAnimationFrame(f); }; requestAnimationFrame(f); });
        for (const id of ids) { const xy = await p.evaluate(id => { const r = document.querySelector(`#tabs [data-tab="${id}"]`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, id); await p.touchscreen.tap(xy[0], xy[1]); await sleep(gap); }
        await sleep(2300 - gap * ids.length);
        return p.evaluate(() => ({ seq: window.__ts, section }));
      };
      // there and back within the old screen's slide-out: the second tap counts, and nothing flips afterwards
      let r = await tapSeq(["seekbar", "fullscreen"], 60);
      ok(r.section === "fullscreen" && r.seq[r.seq.length - 1] === "fullscreen", `Seekbar then Fullscreen 60 ms apart ended on ${r.section} (tabs: ${r.seq.join(" > ")})`);
      ok(r.seq.length <= 3, `Seekbar then Fullscreen 60 ms apart: the tabs flipped ${r.seq.join(" > ")}`);
      // three tabs in a row: the selection only moves forward
      r = await tapSeq(["seekbar", "flyout", "fullscreen"], 70);
      ok(r.section === "fullscreen", `three quick taps ended on ${r.section}`);
      ok(r.seq.join(">") === "fullscreen>seekbar>flyout>fullscreen", `three quick taps: the tabs went ${r.seq.join(" > ")} (a queued switch re-marked its own tab)`);
      await ctx.close();
    },
  },
  {
    name: "moving-tab-labels-stay-on-the-tab-row",
    report: "Nov 30 (Max, phone): Fullscreen to Player menu resizes the preview, and the whole tab row's text lingered and was clipped over the preview for a moment",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => uiPick("glass")); await sleep(1200);
      await p.evaluate(() => { if ($("phone").dataset.gt !== "2") { glassForced = 2; glassTierApply(); } quickSection("fullscreen"); setPicker(false); }); await sleep(1500);
      for (const id of ["flyout", "fullscreen"]) {
        await p.evaluate(() => { const out = window.__lc = { n: 0, off: 0, h: [] }, t0 = performance.now();
          // read after the frame's other callbacks, as the frame is drawn (the copy is placed in one of them)
          const look = () => { const c = document.querySelector("#tabs > .lqgl"), b = document.querySelector("#tabs > .lqbub > b")?.getBoundingClientRect(); out.h.push(Math.round(document.querySelector(".stagebox").getBoundingClientRect().height));
            if (c && b && c.style.visibility !== "hidden") { const r = c.getBoundingClientRect(), t = $("tabs").getBoundingClientRect(); out.n++; out.off = Math.max(out.off, r.top - Math.max(b.top, t.top), Math.min(b.bottom, t.bottom) - r.bottom, r.left - Math.max(b.left, t.left), Math.min(b.right, t.right) - r.right); } };
          const f = () => { if (performance.now() - t0 > 900) return; setTimeout(look, 0); requestAnimationFrame(f); }; requestAnimationFrame(f); });
        const xy = await p.evaluate(id => { const r = document.querySelector(`#tabs [data-tab="${id}"]`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, id);
        await p.touchscreen.tap(xy[0], xy[1]); await sleep(1100);
        const r = await p.evaluate(() => window.__lc);
        ok(new Set(r.h).size > 2, `setup: the preview did not change size going to ${id}`);
        ok(r.n > 0, `setup: no moving copy of the tab labels going to ${id} (glass motion lens)`);
        ok(r.off < 1.5, `going to ${id}: the moving copy of the tab labels stood ${r.off.toFixed(1)}px away from the tab row (over the preview)`);
      }
      await ctx.close();
    },
  },
  {
    name: "tab-labels-stay-on-one-line-while-the-fill-glides",
    report: "Nov 30 (Max, phone): going from Miniplayer to Player menu, Player menu showed on two lines inside its pill during the glide, one line again at its end; also Flying comments, not Ambient mode",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      for (const ui of ["glass", "m3"]) {
        await p.evaluate(u => { uiPick(u); setPicker(false); }, ui); await sleep(1200);
        // every tab label of every screen: its dark copies (list.js inkPrep) are one line, as wide as the label
        const bad = [];
        for (const g of await p.evaluate(() => GROUPS.map(g => g.tabs.map(t => t[0])))) {
          await p.evaluate(id => quickSection(id), g[0]); await sleep(700);
          bad.push(...await p.evaluate(() => { const box = $("tabs"), out = [];
            if (!inkPrep(box, [[{ x: 0, w: 0, h: 0 }], [{ x: 0, w: 0, h: 0 }]], { x: -1e4, w: 1 })) return ["no dark copies were made"];
            box.querySelectorAll(":scope > .tab7 > .ol > .tx:not(.inkc)").forEach(tx => { const R = tx.getBoundingClientRect();
              tx.parentNode.querySelectorAll(".inkc").forEach(c => { const r = c.getBoundingClientRect();
                if (r.height > R.height + 1 || r.width < R.width - .5) out.push(`${tx.textContent}: label ${R.width.toFixed(2)}x${R.height.toFixed(1)}, copy ${r.width.toFixed(2)}x${r.height.toFixed(1)}`); }); });
            inkClear(box); return [...new Set(out)]; }));
        }
        ok(!bad.length, `${ui}: dark copies of tab labels broke onto two lines: ${bad.slice(0, 6).join("; ")}`);
        // and the reported glide itself, Miniplayer to Player menu, frame by frame
        await p.evaluate(() => quickSection("miniplayer")); await sleep(900);
        await p.evaluate(() => { const box = $("tabs"), out = window.__wrap = []; window.__wrapOn = true;
          const f = () => { if (!window.__wrapOn) return; box.querySelectorAll(".inkc").forEach(c => { const tx = c.parentNode.querySelector(".tx:not(.inkc)"); if (c.getBoundingClientRect().height > tx.getBoundingClientRect().height + 1) out.push(tx.textContent); }); requestAnimationFrame(f); };
          requestAnimationFrame(f); });
        const xy = await p.evaluate(() => { const r = document.querySelector('#tabs [data-tab="flyout"]').getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; });
        await p.touchscreen.tap(xy[0], xy[1]); await sleep(900);
        const w = await p.evaluate(() => { window.__wrapOn = false; return [...new Set(window.__wrap)]; });
        ok(!w.length, `${ui}: Miniplayer to Player menu: labels on two lines during the glide: ${w.join(", ")}`);
      }
      await ctx.close();
    },
  },
  {
    name: "new-tab-label-is-dark-when-its-fill-lands",
    report: "Nov 30 (Max, phone): switching tabs quickly, the tapped tab's text stayed white and popped to black at the end of the transition; the phone recording: labels white on the white fill at 60 to 350 ms between taps",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      // (Glass moves its tabs by the liquid glass since Dec 2, which takes every label's colour from the tab itself each frame)
      for (const ui of ["m3"]) {
        await p.evaluate(u => { uiPick(u); quickSection("fullscreen"); setPicker(false); }, ui); await sleep(1500);
        // every frame: each label's darkness against how much of it the moving fill covers
        await p.evaluate(() => { const box = $("tabs"), out = window.__ink = [];
          const lum = c => { const m = /rgba?\(([\d.]+), ([\d.]+), ([\d.]+)/.exec(c); return m ? (0.3 * m[1] + 0.59 * m[2] + 0.11 * m[3]) / 255 : 0; };
          // (read after the frame's own callbacks, as it is painted: inkFollow sets the colours in a frame callback too)
          const f = () => setTimeout(g, 0), g = () => { if (!window.__inkOn) return;
            if (box.classList.contains("gliding")) {
              // the moving fill and the landing copy that takes over from it
              const blobs = [...box.querySelectorAll(".glayer > i")].filter(i => box._glide && (i.parentNode === box._glide.layer || i.parentNode === box._glide.settle)).map(i => ({ r: i.getBoundingClientRect(), o: +getComputedStyle(i).opacity * +getComputedStyle(i.parentNode).opacity })).filter(b => b.r.width > 1);
              box.querySelectorAll(":scope > .tab7 > .ol > .tx:not(.inkc)").forEach(tx => { const R = tx.getBoundingClientRect();
                // what is seen over the label's middle part: the label, and the dark copy's strip there at its strength (list.js inkPrep)
                const cs = [...tx.parentNode.querySelectorAll(".inkc")], n = Math.max(1, cs.length), m = Math.floor(n / 2), c = cs[m];
                const r = cs.length ? { left: R.left + R.width * m / n, right: R.left + R.width * (m + 1) / n, width: R.width / n } : R;
                const cov = r.width ? Math.min(1, blobs.reduce((k, b) => k + Math.max(0, Math.min(b.r.right, r.right) - Math.max(b.r.left, r.left)) / r.width * b.o, 0)) : 0;
                const op = c ? +getComputedStyle(c).opacity : 0, l = lum(getComputedStyle(tx).color) * (1 - op) + (c ? lum(getComputedStyle(c).color) * op : 0);
                out.push({ tab: tx.closest(".tab7").dataset.tab, cov, l }); });
            }
            requestAnimationFrame(f); };
          window.__inkOn = true; requestAnimationFrame(f); });
        const tap = async id => { const xy = await p.evaluate(id => { const r = document.querySelector(`#tabs [data-tab="${id}"]`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, id); await p.touchscreen.tap(xy[0], xy[1]); };
        for (const gap of [60, 120, 200, 350]) for (const [x, y] of [["seekbar", "flyout"], ["fullscreen", "seekbar"]]) { await tap(x); await sleep(gap); await tap(y); await sleep(700); }
        const fr = await p.evaluate(() => { window.__inkOn = false; return window.__ink; });
        const ink = Math.min(...fr.map(x => x.l)), plain = Math.max(...fr.map(x => x.l));
        const bad = fr.filter(x => x.cov > .85 && x.l > ink + .6 * (plain - ink) || x.cov < .15 && x.l < ink + .4 * (plain - ink));
        ok(fr.length > 20, `${ui}: no glide frames were seen (${fr.length})`);
        ok(!bad.length, `${ui}: ${bad.length} label frames had the wrong colour for the fill under them, e.g. ${JSON.stringify(bad.slice(0, 4))}`);
      }
      await ctx.close();
    },
  },
  {
    name: "top-bar-leaves-with-the-screen-on-back",
    report: "Nov 30: the top bar animates with the right timing when a card opens, but not when leaving the card back to the main menu",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { if (pickerOpen) setPicker(false); }); await sleep(900);
      // a swipe Back: the screen's bar parts fade with the slide, not after it
      const r = await p.evaluate(async () => {
        const parts = () => [...document.querySelectorAll(".appbar .secpill, .appbar #btnReset, .appbar .seg")].filter(x => x.offsetWidth);
        const f = () => new Promise(r => requestAnimationFrame(r));
        const before = parts().map(x => +getComputedStyle(x).opacity);
        const sx = () => $("btnSearch").getBoundingClientRect().left, x0 = sx();
        morpheBackStart(0, 0); const ops = [], xs = [];
        for (let i = 1; i <= 8; i++) { morpheBackProgress(i / 16, i * 20); await f(); await f(); ops.push(parts().map((x, j) => +getComputedStyle(x).opacity / before[j]).reduce((a, b) => Math.max(a, b))); xs.push(sx() - x0); }
        morpheBackCancel(); await new Promise(r => setTimeout(r, 600));
        return { n: parts().length, ops, xs, before, after: parts().map((x, j) => +getComputedStyle(x).opacity / before[j]).reduce((a, b) => Math.min(a, b)) };
      });
      ok(r.n > 0, "no bar parts on the screen");
      ok(r.ops.every(v => v <= 1.01), `a bar part grew brighter than its own look during the slide (a greyed Reset lit up): ${JSON.stringify(r.ops)}`);
      ok(r.ops[r.ops.length - 1] < .5 && r.ops[0] > r.ops[r.ops.length - 1], `the bar did not fade with the slide: ${JSON.stringify(r.ops)}`);
      ok(r.after > .99, `cancelled Back left the bar faded: ${JSON.stringify(r)}`);
      ok(r.xs[r.xs.length - 1] > 4 && r.xs[0] < r.xs[r.xs.length - 1], `search did not move toward its menu place with the slide: ${JSON.stringify(r.xs)}`);
      // the whole Back slide: the menu's bar, once it takes over, is where the slide left it (no jump)
      const j = await p.evaluate(async () => {
        const f = () => new Promise(r => requestAnimationFrame(r)), sx = () => $("btnSearch").getBoundingClientRect().left, out = [];
        morpheBackStart(0, 0); for (let i = 1; i <= 4; i++) { morpheBackProgress(i / 10, i * 30); await f(); }
        morpheBack(); for (let i = 0; i < 40; i++) { await f(); out.push(sx()); }
        return out;
      });
      const steps = j.slice(1).map((x, i) => Math.abs(x - j[i])), end = j[j.length - 1];
      ok(Math.max(...steps) < 90 && Math.abs(end - j[j.length - 2]) < 1, `search jumped ${Math.max(...steps).toFixed(1)} px in one frame on Back: ${j.map(x => x.toFixed(0))}`);
      await p.evaluate(() => { const c = document.querySelector('#pickGrid [data-group]'); c && c.click(); }); await sleep(1200);
      // the Back arrow: the screen stays drawn under the menu growing out of the arrow, no empty frame
      const a = await p.evaluate(async () => {
        // (its content is what is drawn; app.css puts that away with content-visibility)
        const ed = document.querySelector(".editor"), shown = () => ed.firstElementChild.checkVisibility({ visibilityProperty: true }) ? "visible" : "hidden", out = [], ops = [], xs = [], pill = $("secPill"), x0 = $("btnSearch").getBoundingClientRect().left, rb = +getComputedStyle($("btnReset")).opacity;
        $("btnBack").click();
        for (let i = 0; i < 12; i++) { await new Promise(r => requestAnimationFrame(r)); out.push(shown()); ops.push(Math.min(...[pill, $("btnReset"), document.querySelector(".appbar .seg")].map(e => e.offsetWidth ? +getComputedStyle(e).opacity / (e.id === "btnReset" ? Math.max(.01, rb) : 1) : 0))); xs.push($("btnSearch").getBoundingClientRect().left - x0); }
        await new Promise(r => setTimeout(r, 700));
        return { out, ops, xs, end: shown(), open: pickerOpen };
      });
      ok(a.open, "the arrow did not open the menu");
      ok(a.out.slice(0, 3).every(v => v === "visible"), `the screen vanished before the menu grew over it: ${a.out}`);
      ok(a.end === "hidden", `the screen stayed drawn under the open menu: ${a.end}`);
      ok(a.ops.some(v => v > .05 && v < .95), `the arrow: the screen's bar parts (icon, Reset, Original/Morphe) went in one step: ${a.ops.map(v => v.toFixed(2))}`);
      const ax = a.xs.slice(1).map((x, i) => Math.abs(x - a.xs[i]));
      ok(Math.max(...ax, Math.abs(a.xs[0])) < 90, `the arrow: search jumped to its menu place: ${a.xs.map(x => x.toFixed(0))}`);
      await ctx.close();
    },
  },
  {
    name: "back-swipe-on-the-app-card-starts-without-restyling-the-page",
    report: "Nov 30: the Back gesture on the App card hitches at its very start (also when swiping slowly); other cards are fine",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { if (!pickerOpen) setPicker(true); }); await sleep(900);
      await p.evaluate(() => document.querySelector('#pickGrid [data-group="g_app"]').click()); await sleep(1400);
      const r = await p.evaluate(async () => {
        const f = () => new Promise(r => requestAnimationFrame(r)), root = document.documentElement, sr = $("btnSearch"), o = $("barOrd"), bar = document.querySelector(".appbar");
        // where the menu itself puts search and the Reset order (measured once, with the swipe not running)
        const had = ["menupage", "pickopen"].map(c => root.classList.contains(c));
        root.classList.add("menupage", "pickopen"); const b = bar.getBoundingClientRect(), off = $("barOff"), want = { s: sr.getBoundingClientRect().left, o: o.getBoundingClientRect(), f: off.getBoundingClientRect(), b };
        root.classList.toggle("menupage", had[0]); root.classList.toggle("pickopen", had[1]); void root.offsetWidth;
        // (peekback, the one class every card's Back has always set, is allowed; trying the menu's layout on the
        // page, html.menupage and pickopen, also hid and showed the whole screen, which then painted again)
        const mo = new MutationObserver(() => {}); mo.observe(root, { attributes: true, attributeFilter: ["class"], attributeOldValue: true });
        morpheBackStart(0, 0); const cls = v => new Set((v || "").split(/\s+/).filter(Boolean)), atStart = [];
        mo.takeRecords().forEach((m, i, l) => { const a = cls(m.oldValue), b = cls(i + 1 < l.length ? l[i + 1].oldValue : root.className);
          [...a].filter(c => !b.has(c)).concat([...b].filter(c => !a.has(c))).filter(c => c !== "peekback").forEach(c => atStart.push(c)); }); morpheBackProgress(1, 9999); await f(); await f();
        const got = { s: sr.getBoundingClientRect().left, o: o.getBoundingClientRect(), f: off.getBoundingClientRect(), fo: +getComputedStyle(off).opacity };
        morpheBackCancel(); await new Promise(r => setTimeout(r, 600)); mo.disconnect();
        return { atStart, ds: got.s - want.s, dox: got.o.left - want.o.left, doy: (got.o.top + got.o.height / 2) - (want.o.top + want.o.height / 2), ow: want.o.width,
          dfx: got.f.left - want.f.left, dfy: (got.f.top + got.f.height / 2) - (want.f.top + want.f.height / 2), fw: want.f.width, fo: got.fo };
      });
      ok(r.atStart.length === 0, `Back's first frame changed the page's own classes, which restyles every row of a long screen (the hitch): ${r.atStart.join(", ")}`);
      ok(r.ow > 0, "the Reset order is not in the menu's bar");
      ok(Math.abs(r.ds) < 1.5, `at the end of the swipe search is ${r.ds.toFixed(1)} px off its place in the menu`);
      ok(Math.abs(r.dox) < 1.5 && Math.abs(r.doy) < 1.5, `at the end of the swipe the Reset order is ${r.dox.toFixed(1)}, ${r.doy.toFixed(1)} px off its place in the menu`);
      /* Disable redesign moved into the menu's bar (Nov 30): it fades in at its place there with the swipe */
      ok(r.fw > 0 && r.fo > .9 && Math.abs(r.dfx) < 1.5 && Math.abs(r.dfy) < 1.5, `at the end of the swipe Disable redesign is ${r.dfx.toFixed(1)}, ${r.dfy.toFixed(1)} px off its place in the menu (opacity ${r.fo})`);
      await ctx.close();
    },
  },
  {
    name: "scrolling-the-long-main-menu-keeps-its-glass",
    report: "Nov 30 (Max, phone): scrolling the main page with Group screens into tabs off flashes text and controls, like the flash fixed before (a lens put on or taken off drops a toggle's words and thumb for a frame)",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { uiPick("glass"); setGlassForce(2); }); await sleep(900);
      await p.evaluate(() => { if (!pickerOpen) setPicker(true); }); await sleep(900);
      await p.evaluate(() => { const t = document.querySelector("#pickGrid [data-group-toggle]"); if (t.getAttribute("aria-checked") === "true") t.click(); }); await sleep(1200);
      await p.evaluate(() => { if (!pickerOpen) setPicker(true); $("picker").scrollTop = 0; }); await sleep(1000);
      const r = await p.evaluate(async () => {
        const pk = $("picker"), f = () => new Promise(r => requestAnimationFrame(r)), seen = [];
        const key = () => [...lensOn].filter(e => pk.contains(e)).map(e => e.className).sort().join(",");
        const room = pk.scrollHeight - pk.clientHeight; let prev = key(); const first = prev;
        let on = true; (async () => { while (on) { const k = key(); if (k !== prev) { seen.push(`at ${Math.round(pk.scrollTop)}: [${k}]`); prev = k; } await f(); } })();
        for (const [a, b] of [[0, room], [room, 0], [0, room / 2], [room / 2, 0]]) { for (let i = 1; i <= 20; i++) { pk.scrollTop = a + (b - a) * i / 20; await f(); } await new Promise(r => setTimeout(r, 600)); }
        on = false; return { room, first, seen, gt: $("phone").dataset.gt, grouped: document.querySelector("#pickGrid [data-group-toggle]").getAttribute("aria-checked") };
      });
      ok(r.gt === "2" && r.grouped === "false", `setup: ${JSON.stringify(r)}`);
      ok(r.room > 100, `setup: the menu does not scroll (${r.room})`);
      ok(!r.seen.length, `the menu's glass changed as it scrolled (each change drops a toggle's words and thumb for a frame on the phone): ${r.seen.join("; ")}`);
      ok(r.first.length > 0, "the menu's toggles have no glass at all");
      await ctx.close();
    },
  },
  {
    name: "scrolling-any-page-never-changes-the-glass",
    report: "Nov 30 (Max, phone): scrolling search results flashes text again, and the same text and control flash shows on other pages of the redesign: a lens put on or taken off as parts scroll in or out, or as the top bar slides back, drops their words for a frame",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { uiPick("glass"); setGlassForce(2); }); await sleep(900);
      const scroll = () => p.evaluate(async () => {
        const sc = $("scroller"), f = () => new Promise(r => requestAnimationFrame(r)), seen = [];
        const ids = new WeakMap(); let nid = 0; const id = e => { if (!ids.has(e)) ids.set(e, ++nid); return ids.get(e); };
        const name = e => String(e.className || e.tagName).split(" ")[0] + "#" + id(e) + ":" + (e.firstChild && e.firstChild.textContent || "").replace(/\s+/g, " ").trim().slice(0, 12);
        const key = () => [...lensOn].map(name).sort().join("|");
        const room = sc.scrollHeight - sc.clientHeight; let prev = key(), on = true, deals = 0;
        const real = liquidSync; window.liquidSync = (...a) => { deals++; return real(...a); };
        (async () => { while (on) { const k = key(); if (k !== prev) { seen.push(`[${prev}] -> [${k}] at ${Math.round(sc.scrollTop)}`); prev = k; } await f(); } })();
        // down and back up again, the top bar sliding away and back (barFollow follows the scroll events)
        for (const [a, c] of [[0, room], [room, 0]]) { for (let i = 1; i <= 30; i++) { sc.scrollTop = a + (c - a) * i / 30; await f(); } await new Promise(r => setTimeout(r, 700)); }
        on = false; window.liquidSync = real; return { room, seen, deals };
      });
      const bad = [];
      await p.evaluate(() => setSearch(true)); await sleep(600);
      await p.evaluate(() => { const q = $("q"); q.value = "button"; q.dispatchEvent(new Event("input", { bubbles: true })); q.blur(); }); await sleep(1200);
      const s = await scroll();
      if (s.room < 1000) bad.push(`setup: search results do not scroll (${s.room})`);
      if (s.deals > 2) bad.push(`search results: the glass was dealt ${s.deals} times during one scroll (a class written at every frame)`);
      if (s.seen.length) bad.push(`search results: ${s.seen[0]}`);
      await p.evaluate(() => setSearch(false)); await sleep(800);
      for (const id of await p.evaluate(() => GROUPS.flatMap(g => g.tabs.map(t => t[0])))) {
        await p.evaluate(id => { setPicker(false); quickSection(id); }, id); await sleep(800);
        await p.waitForFunction(() => !document.querySelector(".gliding, .inkc")); await sleep(600); // the tab change itself is over
        const r = await scroll(); if (r.seen.length) bad.push(`${id}: ${r.seen[0]}`);
      }
      ok(!bad.length, `the glass changed while scrolling (${bad.length} pages): ${bad.slice(0, 5).join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "main-menu-has-no-title-and-no-rule-under-its-bar",
    report: "Nov 30: remove the light grey line between the main menu's top bar and the cards (it lingered when the top two cards opened), and the Visual settings title",
    async run() {
      for (const theme of ["glass", "m3"]) {
        const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
        await p.evaluate(t => uiPick(t), theme); await sleep(1200);
        await p.evaluate(() => { if (!pickerOpen) setPicker(true); }); await sleep(900);
        const r = await p.evaluate(() => { const pk = $("picker"), cs = getComputedStyle(pk), t = document.querySelector(".menutitle");
          return { shadow: cs.boxShadow, border: cs.borderBottomWidth, title: t ? t.textContent.trim() : "" }; });
        ok(r.title === "", `${theme}: the main menu still has the title "${r.title}"`);
        ok((r.shadow === "none" || !/inset/.test(r.shadow)) && parseFloat(r.border || 0) === 0, `${theme}: a rule is still drawn under the main menu's bar: ${JSON.stringify(r)}`);
        await ctx.close();
      }
    },
  },
  {
    name: "growing-preview-stays-inside-its-frame",
    report: "Nov 30: switching from Fullscreen to Player menu, the text of the tab row lingered and clipped over the live preview (the phone: the preview's text was drawn through the tab row for about 80 ms)",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const pairs = [["fullscreen", "flyout"], ["flyout", "fullscreen"], ["player", "flyout"], ["flyout", "player"]];
      let grew = 0;
      for (const [a, b] of pairs) {
        await p.evaluate(a => { quickSection(a); setPicker(false); }, a); await sleep(1300);
        const r = await p.evaluate(async b => {
          const box = document.querySelector(".stagebox"), tabs = $("tabs"), h0 = box.offsetHeight, out = { hits: [], h0, frames: 0 };
          tabs.querySelector(`[data-tab="${b}"]`).click();
          const t0 = performance.now();
          while (performance.now() - t0 < 700) {
            await new Promise(r => requestAnimationFrame(r));
            if (!box.getAnimations().length) continue; out.frames++;
            // (the preview's own parts take no touches, so this is measured, not hit-tested)
            const bx = box.getBoundingClientRect(), tr = tabs.getBoundingClientRect(), cut = /clip|hidden/.test(getComputedStyle(box).overflow);
            const over = Math.max(...[$("stage"), $("canvas")].map(e => e.getBoundingClientRect().bottom)) - bx.bottom;
            if (over > 1 && bx.bottom + over > tr.top && !cut) out.hits.push(Math.round(over));
          }
          out.h1 = box.offsetHeight; return out;
        }, b);
        if (r.h1 > r.h0 + 2 && r.frames) grew++;
        ok(!r.hits.length, `${a} to ${b}: the preview was drawn over the tab row in ${r.hits.length} frame(s) while its frame grew (${r.h0} to ${r.h1} px)`);
      }
      ok(grew > 0, "no switch grew the preview, nothing was checked");
      await ctx.close();
    },
  },
  {
    name: "glass-backdrop-stays-behind-the-preview",
    report: "Nov 26: opening SponsorBlock showed a hard-edged green block behind the tabs, gone after Behaviour and back",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => uiPick("glass")); await sleep(1200);
      for (const g of ["g_playback", "g_feed", "g_player"]) {
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(800); }
        const xy = await p.evaluate(g => { const r = document.querySelector(`#pickGrid [data-group="${g}"]`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, g);
        await p.touchscreen.tap(xy[0], xy[1]); await sleep(1000);
        const r = await p.evaluate(() => { const ph = $("phone"), pr = ph.getBoundingClientRect(), k = pr.width / ph.offsetWidth;
          return { got: getComputedStyle(ph).getPropertyValue("--g-art-x").trim(), want: Math.round(($("stick").getBoundingClientRect().left - pr.left) / k - ph.clientLeft) }; });
        ok(Math.abs(parseFloat(r.got) - r.want) <= 1, `${g}: the preview's copy of the glass backdrop is placed for ${r.got}, but the preview sits at ${r.want}px`);
      }
      await ctx.close();
    },
  },
  {
    name: "top-bar-and-list-follow-only-the-finger",
    report: "Nov 25/26: scrolling down or up hid and showed the top bar on one swipe; the list stuttered and text doubled up",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { quickSection("sponsorblock"); setPicker(false); }); await sleep(1500);
      await p.evaluate(() => { $("scroller").scrollTop = 600; }); await sleep(300);
      const cdp = await ctx.newCDPSession(p);
      const tp = (type, y) => cdp.send("Input.dispatchTouchEvent", { type, touchPoints: type === "touchEnd" ? [] : [{ x: 300, y }] });
      // a swipe down; halfway, a card above the screen grows and the page keeps what you read in place (as
      // scroll anchoring does: the card's growth is added to the scroll position in the same frame)
      await p.evaluate(() => { const sc = $("scroller"), top = sc.getBoundingClientRect().top + sc.clientHeight / 2;
        const ref = [...document.querySelectorAll("#list [data-row]")].find(r => r.getBoundingClientRect().top > top);
        const out = window.__sw = { shows: 0, back: 0, ref, last: ref.getBoundingClientRect().top, hid: $("app").classList.contains("barhidden") };
        const f = () => { const y = ref.getBoundingClientRect().top, h = $("app").classList.contains("barhidden"); if (y > out.last + 2) out.back = Math.max(out.back, y - out.last); if (out.hid && !h) out.shows++; out.last = y; out.hid = h; if (!out.stop) requestAnimationFrame(f); }; requestAnimationFrame(f); });
      await tp("touchStart", 800);
      for (let i = 1; i <= 24; i++) {
        await tp("touchMove", 800 - i * 12); await sleep(16);
        if (i === 12) await p.evaluate(() => { const sc = $("scroller"), st = sc.getBoundingClientRect().top + $("stick").offsetHeight;
          const above = [...document.querySelectorAll("#list [data-row]")].filter(r => r.getBoundingClientRect().bottom < st - 20).pop(); above.style.paddingBottom = "90px"; sc.scrollTop += 90; });
      }
      await sleep(60); const s = await p.evaluate(() => { window.__sw.stop = true; const o = window.__sw; return { shows: o.shows, back: o.back, hid: $("app").classList.contains("barhidden") }; });
      await tp("touchEnd"); await sleep(600);
      ok(s.hid, "setup: the top bar did not hide on the swipe down");
      ok(!s.shows, "the top bar came back during a swipe down (the page's own adjustment read as scrolling up)");
      ok(s.back < 3, `the list jumped back ${Math.round(s.back)}px under the finger during a swipe down`);
      // a finger that rolls back a little as it lifts: the list does not fling back the other way
      await tp("touchStart", 800); for (let i = 1; i <= 15; i++) { await tp("touchMove", 800 - i * 18); await sleep(16); }
      await sleep(90); const y0 = await p.evaluate(() => $("scroller").scrollTop);
      for (let i = 1; i <= 4; i++) { await tp("touchMove", 530 + i * 3); await sleep(8); }
      const y1 = await p.evaluate(() => $("scroller").scrollTop); await tp("touchEnd"); await sleep(700);
      const y2 = await p.evaluate(() => $("scroller").scrollTop);
      ok(y1 - y2 < 2, `after a finger rolled back ${Math.round(y0 - y1)}px as it lifted, the list flung back another ${Math.round(y1 - y2)}px`);
      await ctx.close();
    },
  },
  {
    name: "hiding-the-top-bar-restyles-little",
    report: "Nov 26: stutters while scrolling; every top bar hide or show restyled the whole page (~650 elements) mid-swipe",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => uiPick("glass")); await sleep(1000);
      await p.evaluate(() => { quickSection("sponsorblock"); setPicker(false); }); await sleep(1500);
      const cdp = await ctx.newCDPSession(p), ev = []; cdp.on("Tracing.dataCollected", d => ev.push(...d.value));
      const done = new Promise(r => cdp.once("Tracing.tracingComplete", r));
      await cdp.send("Tracing.start", { categories: "devtools.timeline", transferMode: "ReportEvents" });
      await p.evaluate(() => { for (let i = 0; i < 4; i++) { void document.body.offsetHeight; $("app").classList.toggle("barhidden"); getComputedStyle($("list")).color; void document.body.offsetHeight; } });
      await cdp.send("Tracing.end"); await done;
      const n = Math.max(0, ...ev.filter(e => e.name === "UpdateLayoutTree").map(e => (e.args && e.args.elementCount) || 0));
      ok(n < 200, `hiding or showing the top bar restyled ${n} elements`);
      await ctx.close();
    },
  },
  {
    name: "swipe-start-shows-no-hold-flash",
    report: "Nov 26: ghost text flashing while scrolling (a swipe that began slowly popped a quarter of the hold, and of a hidden part in the preview, into view)",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { quickSection("sponsorblock"); setPicker(false); }); await sleep(1500);
      // (a scroll lets the preview above the list settle first: the row is read where it ends up)
      await p.evaluate(() => document.querySelector('#list [data-row="morphe_sb_compact_skip_button"]').scrollIntoView({ block: "center" })); await sleep(600);
      const xy = await p.evaluate(() => { const q = document.querySelector('#list [data-row="morphe_sb_compact_skip_button"]').getBoundingClientRect(); return [q.x + q.width * .3, q.y + q.height / 2]; });
      // how far the hold has run in the first frame it shows
      await p.evaluate(() => { const r = document.querySelector('#list [data-row="morphe_sb_compact_skip_button"]');
        new MutationObserver((ms, o) => { if (!r.classList.contains("pressing")) return; o.disconnect();
          requestAnimationFrame(() => { const a = r.getAnimations({ subtree: true }).find(x => x.animationName === "bar"); window.__hold = a ? a.effect.getComputedTiming().progress : -1; }); }).observe(r, { attributes: true, attributeFilter: ["class"] }); });
      const cdp = await ctx.newCDPSession(p);
      const tp = (type, y) => cdp.send("Input.dispatchTouchEvent", { type, touchPoints: type === "touchEnd" ? [] : [{ x: xy[0], y }] });
      await tp("touchStart", xy[1]); await sleep(250);
      const pr = await p.evaluate(() => window.__hold);
      await tp("touchEnd"); await sleep(300);
      ok(pr !== undefined && pr >= 0, "setup: holding still did not show the hold");
      ok(pr < .12, `the hold line shows already ${Math.round(pr * 100)}% of the way in on its first frame (it pops in when a swipe begins slowly)`);
      await ctx.close();
    },
  },
];
