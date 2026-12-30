"use strict";
// Bug hunt, Dec 29: the preview's scenes (player, feed, Shorts and Miniplayer bars).
const h = require("../harness.js");
const { open, ok, sleep } = h;

const REPORT = "Bug hunt, Dec 29";
// the setting keys of the player's buttons, in the order the preview draws them (top row, then bottom row)
const playerButtons = () => [...document.querySelectorAll("#stage .ctrls .pbtn")].map(b => b.closest("[data-k]"))
  .filter(e => e && !/^morphe_hide_/.test(e.dataset.k)).map(e => ({ k: e.dataset.k.slice(7), off: e.classList.contains("off"), text: e.textContent.trim(), icon: e.querySelector("path")?.getAttribute("d") || "" }));
const SIX = ["dearrow_vote_button", "series_tracker_show_button", "autoplay_control", "fullscreen_video_alignment_button", "niconico_comments", "vot_enabled"];

module.exports = [
  {
    name: "the-player-draws-every-button-of-button-positions",
    report: REPORT,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      await p.evaluate(async six => { for (const k of [...six, "series_tracker"]) setPref("morphe_" + k, true); commit(); quickSection("player"); await __rt.wait(600); goToSetting("morphe_player_buttons_layout"); await __rt.wait(900); }, SIX);
      await p.click('#list [data-row="morphe_player_buttons_layout"]', { position: { x: 24, y: 12 } }); await sleep(900);
      const drawn = await p.evaluate(playerButtons);
      // (none was drawn, and Picture-in-picture, Loop, Copy and Mute stood in as if no button were on)
      ok(drawn.map(b => b.k).join() === SIX.join() && !drawn.some(b => b.off), `the buttons turned on are not the ones drawn, in their order: ${JSON.stringify(drawn.map(b => b.k + (b.off ? " (off)" : "")))}`);
      const at = async (key, value) => { await p.evaluate(async ([k, v]) => { setPref(k, v); commit(); renderStage(); await __rt.wait(700); }, ["morphe_" + key, value]); return p.evaluate(playerButtons); };
      const icons = [];
      for (const v of ["TOP", "CENTER", "BOTTOM"]) icons.push((await at("fullscreen_video_alignment", v)).find(b => b.k === SIX[3]).icon);
      ok(new Set(icons).size === 3 && icons.every(Boolean), `the alignment button's icon doesn't follow the alignment: ${icons.map(d => d.slice(0, 20))}`);
      ok((await at("autoplay_mode", "SINGLE")).find(b => b.k === "autoplay_control").text === "Single", "the Autoplay button doesn't write the mode set");
      ok(!(await at("series_tracker", false)).some(b => b.k === "series_tracker_show_button" && !b.off), "Series Tracker's button is drawn with Series Tracker off");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "the-feed-preview-top-bar-follows-the-toolbar-settings",
    report: REPORT,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      // the top bar's buttons of the preview shown, in order: the icon drawn, and "off" when it is drawn as hidden
      const bar = () => p.evaluate(() => { let r = [...document.querySelectorAll("#stage b")].find(b => b.textContent === "YouTube"); while (!r.parentElement.matches(".inner-scroll") && !r.matches(".fitrow")) r = r.parentElement;
        return [...r.querySelectorAll("svg.ico")].filter(e => !e.parentElement.matches('[style*="width:28px"]')).map(e => e.querySelector("path").getAttribute("d").slice(0, 24) + (e.closest(".off") ? " off" : "")); });
      const on = async k => { await p.evaluate(async k => { goToSetting("morphe_" + k); await __rt.wait(900); }, k); await p.click(`#list [data-sw="morphe_${k}"]`); await sleep(500); };
      for (const k of ["hide_toolbar_search_button", "hide_toolbar_notification_button"]) await on(k);
      const see = async (tab, key) => { await p.evaluate(async ([t, k]) => { quickSection(t); await __rt.wait(700); if (k) { select(k, "list"); await __rt.wait(700); } }, [tab, key]); return bar(); };
      // (Chat and Companion, which YouTube shows to some only, are drawn where their settings are: not part of what Feed must match)
      const some = await p.evaluate(() => ["chat", "phone"].map(n => I(n).match(/ d="([^"]{24})/)[1])), all = await see("nav");
      ok(some.every(x => all.includes(x)), `Chat and Companion are not in the Navigation tab's top bar: ${all}`);
      const navBar = async () => (await see("nav")).filter(x => !some.includes(x));
      let nav = await navBar(), feed = await see("feed");
      // (the bell and the magnifier stayed as they were)
      const hid = await p.evaluate(() => ["bell", "search"].map(n => I(n).match(/ d="([^"]{24})/)[1] + " off"));
      ok(feed.join() === nav.join() && hid.every(x => feed.includes(x)), `Feed's top bar is not the Navigation one: ${feed} | ${nav}`);
      await on("swap_create_with_notifications_button");
      nav = await navBar(); feed = await see("feed");
      const plus = await p.evaluate(() => I("plus").match(/ d="([^"]{24})/)[1]);
      ok(feed.join() === nav.join() && feed.some(x => x.startsWith(plus)), `the swap is not followed on Feed: ${feed} | ${nav}`);
      const views = await see("feed", "morphe_hide_videos_by_views_minimum");
      ok(views.join() === nav.join(), `the view count feed's top bar is another: ${views} | ${nav}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "every-drawn-navigation-bar-has-the-you-tab-icon-set",
    report: REPORT,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const icon = async (tab, sel) => p.evaluate(async ([t, s]) => { quickSection(t); await __rt.wait(700); const e = [...document.querySelectorAll(s)].pop(); return e ? e.outerHTML.replace(/ fixed7/g, "") : "none"; }, [tab, sel]);
      for (const v of ["ACCOUNT_PICTURE", "LIBRARY", "GENERIC"]) {
        await p.evaluate(v => { setPref("morphe_you_tab_icon", v); commit(); }, v);
        const nav = await icon("nav", "#stage .navbar .ntab > div > :first-child");
        for (const t of ["shorts", "miniplayer"]) {
          const got = await icon(t, '#stage [data-part*="morphe_hide_you_button"] > *');
          ok(got === nav, `${v}: the ${t} bar's last icon is not the Navigation one: ${got.slice(0, 90)}`);
        }
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "the-players-button-rows-fit-between-the-time-and-the-edge",
    report: REPORT + ": with many buttons on, the player's bottom row ran over the time and its last buttons out of the picture.",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 632 }, touch: true });
      await p.evaluate(() => { setPicker(false); quickSection("player"); });
      // what lies over the time, over another button or out of the picture, and the size of a row's smallest button
      const look = async n => { const r = await p.evaluate(async n => { const all = PLAYER_BUTTONS.map(b => b.key); for (const k of ["series_tracker", "sb_enabled", "ghost_play_enabled"]) setPref("morphe_" + k, true);
          all.forEach((k, i) => setPref("morphe_" + k, i % Math.ceil(all.length / n) === 0)); commit(); renderStage(); await __rt.wait(600);
          const st = document.querySelector("#stage .video").getBoundingClientRect(), parts = [...document.querySelectorAll("#stage .ctrls :is(.pbtn, .time, .traypill)")].map(e => [e.closest("[data-k]")?.dataset.k || "tray", e.getBoundingClientRect()]).filter(([, r]) => r.width), bad = [];
          parts.forEach(([k, a], i) => { if (a.left < st.left || a.right > st.right) bad.push(k + " is out of the picture"); parts.slice(i + 1).forEach(([l, b]) => { if (Math.min(a.right, b.right) - Math.max(a.left, b.left) > 1 && Math.min(a.bottom, b.bottom) - Math.max(a.top, b.top) > 1) bad.push(k + " over " + l); }); });
          return { bad, n: parts.length, small: Math.min(...parts.filter(([k]) => PLAYER_BUTTONS.some(b => "morphe_" + b.key === k)).map(([, r]) => r.width)) }; }, n);
        ok(!r.bad.length, `one in ${n}: ${r.bad.slice(0, 6).join("; ")}`); return r; };
      const few = await look(5), many = await look(12), full = await look(99);
      ok(few.small > 31, `a few buttons are drawn smaller than before: ${few.small}`);
      ok(full.n > many.n && full.small > 10, `every button on: ${JSON.stringify(full)}`);
      // a redraw of the same buttons leaves their size alone (each one started at full size and shrank)
      const film = await p.evaluate(async () => { const w = () => document.querySelector("#stage .ctrls .fitrow .pbtn").getBoundingClientRect().width, out = [w()]; renderStage(); for (let i = 0; i < 8; i++) { await new Promise(requestAnimationFrame); out.push(w()); } return out; });
      ok(Math.max(...film) - Math.min(...film) < .5, `a redraw changes the buttons' size on the way: ${film.map(x => x.toFixed(1))}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "the-theme-and-search-bar-previews-follow-the-toolbar-settings",
    report: REPORT + ": hidden toolbar buttons stayed in the top bars of the Theme and Search bar previews.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      // which of the top bar's icons the two previews draw, and whether the bell's count or dot is there
      const see = () => p.evaluate(() => { const on = (html, sel) => { const t = document.createElement("template"); t.innerHTML = html; const d = [...t.content.querySelectorAll("path")].map(e => e.getAttribute("d")); return ["bell", "search", "plus"].filter(n => d.includes(I(n).match(/ d="([^"]+)/)[1])).concat(t.content.querySelectorAll(sel).length); };
        return [on(SCENES.look(), ".ncount7"), on(themeLook(), 'span > .tha7')].map(x => x.join()).join(" | "); });
      const flip = async k => { await p.evaluate(async k => { goToSetting("morphe_" + k); await __rt.wait(900); }, k); await p.click(`#list [data-sw="morphe_${k}"]`); await sleep(500); return see(); };
      const start = await see(); ok(start === "bell,search,1 | bell,2", `at the defaults: ${start}`);
      const swap = await flip("swap_create_with_notifications_button"); ok(swap === "search,plus,0 | plus,0", `Create in the bell's place: ${swap}`);
      await flip("swap_create_with_notifications_button"); await flip("hide_toolbar_search_button");
      const hid = await flip("hide_toolbar_notification_button"); ok(hid === "0 | 0", `both hidden: ${hid}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-says-when-a-setting-is-not-in-the-picture-as-its-own-tab-does",
    report: REPORT + ": the New tab asked its list's name, not the screen it draws.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(() => { const k = newKeys().find(x => newOrigin(x)), was = [stageSection(k)]; setSection(NEW_TAB); const at = [stageSection(k), stageSection(null)]; setSection("feed"); return { k, from: newOrigin(k), was: was[0], at, back: stageSection(k) }; });
      ok(r.k && r.at[0] === r.from && r.at[1] === null && r.back === "feed", JSON.stringify(r));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
];
