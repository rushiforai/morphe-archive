"use strict";
// Regression checks, part 9 (in the order they were written; from the Dec 11 UX review of every tab's settings list on).
// See ../regress.js for how they run and ../README.md for how to add one.
const h = require("../harness.js");
const { open, ok, sleep } = h;

const TABS = ["player", "seekbar", "fullscreen", "flyout", "miniplayer", "playback", "behaviour", "endscreen", "captions", "sponsorblock", "watch", "description",
  "ambient", "comments", "danmaku", "feed", "shorts", "ads", "dearrow", "channel", "explore", "nav", "look", "ghost", "snackbar", "discord", "misc"];

module.exports = [
  {
    name: "dec11-ux-review-list-order-captions-boxes-notes-above-no-more-settings-no-duplicate-titles",
    report: "Dec 11 (Max, UX review verdicts): Feed > Home's 24 settings sat at the top with no caption (approved, tweak: \"the 'About' info areas ... should spawn before the setting list, after the section name/title. This is for this redesign and all others\"); info notes under their card rejected (\"Above is best\"); DeArrow titles in one box, thumbnails in one block; area boxes keep their cards with sub-settings inside; picture-in-picture buttons captioned, left to right; Miniplayer tab opens with the miniplayer; the debug switches join Debugging; no two cards with the same title in one tab (\"Loop videos by default\"); \"the 'no preview/animation' listing at the bottom rule should be ignored and removed ... settings should be grouped by logic and related behaviour\".",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 744 }, touch: true });
      const r = await p.evaluate(async tabs => {
        const w = ms => new Promise(res => setTimeout(res, ms)), out = {};
        const NOTE = k => isNote(k);
        for (const id of tabs) {
          CAT.newSince.keys = []; newOf = null; // (each in its own place, not under New settings)
          setPicker(false); quickSection(id); await w(500);
          const L = document.getElementById("list"), heads = [...L.querySelectorAll(".subhead, .gtitle, .sechead")];
          const rows = [...L.querySelectorAll(".row[data-row]")];
          // the list's order: headings and top cards (not sub-settings), with the box each sits in
          const seq = [];
          (function walk(el) { for (const c of el.children) {
            if (c.matches(".sechead, .subhead, .gtitle")) seq.push({ h: c.textContent.trim() });
            else if (c.matches(".row[data-row]")) seq.push({ k: c.dataset.row, box: c.closest(".shared[data-area]")?.dataset.area || "" });
            else if (c.matches(".kids")) continue;
            else walk(c);
          } })(L);
          // the same title twice under the same heading, box, parent and overline
          const ctxOf = r => { let h = ""; for (const hd of heads) if (hd.compareDocumentPosition(r) & Node.DOCUMENT_POSITION_FOLLOWING) h = hd.textContent.trim();
            let over = "", x = r; while (x) { const q = x.querySelector && x.querySelector(":scope > .txt > .over"); if (q) { over = q.textContent.trim(); break; } x = x.previousElementSibling; }
            return [r.closest(".shared[data-share]")?.dataset.share, DIRECT_PARENT[r.dataset.row] || "", h, over].join("|"); };
          const seen = {}, dups = [];
          rows.forEach(r => { const t = r.querySelector(":scope > .txt > .ttl")?.textContent.trim().replace(/New$/, "").toLowerCase(); if (!t) return; const c = t + "@" + ctxOf(r); if (seen[c]) dups.push(t); seen[c] = 1; });
          // a note that comes after the first card related to it (the same Morphe sub-screen) in its run of cards
          const late = [];
          seq.forEach((e, i) => { if (!e.k || !NOTE(e.k)) return; const sub = PREF[e.k].subScreenTitle; if (!sub) return;
            for (let j = i - 1; j >= 0 && !seq[j].h; j--) if (seq[j].k && !NOTE(seq[j].k) && PREF[seq[j].k]?.subScreenTitle === sub) { late.push(e.k); break; } });
          out[id] = { seq, dups, late, more: !!L.querySelector('.sechead[data-h="more"]') };
        }
        return out;
      }, TABS);
      const idx = (id, k) => r[id].seq.findIndex(e => e.k === "morphe_" + k), head = (id, t) => r[id].seq.findIndex(e => e.h && e.h.startsWith(t));
      for (const id of TABS) {
        ok(!r[id].more, `${id}: no "More settings · No live preview or animation" heading`);
        ok(!r[id].dups.length, `${id}: no two cards with the same title under the same heading: ${r[id].dups.join(", ")}`);
        ok(!r[id].late.length, `${id}: an About note comes before the settings it explains: ${r[id].late.join(", ")}`);
      }
      // Feed > Home: every top card under a caption, each About right under its caption
      const f = r.feed.seq, firstHead = f.findIndex(e => e.h);
      ok(firstHead === 0 || f.slice(0, firstHead).every(e => !e.k || NOTE(e.k)), `Feed > Home: no setting before the first caption: ${f.slice(0, firstHead).map(e => e.k).join(", ")}`);
      function NOTE(k) { return /_about$|_attribution$|_info$/.test(k); }
      for (const [cap, about] of [["Duration filter", "hide_videos_by_duration_about"], ["View count filter", "hide_videos_by_views_about"], ["Unwatched videos", "unwatched_videos_about"], ["Keyword filter", "hide_keyword_content_about"], ["AI channel filter", "hide_aislist_about"]])
        ok(head("feed", cap) >= 0 && idx("feed", about) === head("feed", cap) + 1, `Feed > Home: "${cap}" caption, its About right under it (${head("feed", cap)}, ${idx("feed", about)})`);
      ok(idx("feed", "hide_account_menu_downloads") > head("feed", "You tab") && idx("feed", "hide_view_channel_button") > head("feed", "You tab"), "Feed > Home: account menu entries and View channel under You tab");
      // DeArrow: one Titles box with the five places; the thumbnails one block under their caption
      const d = r.dearrow.seq, tb = d.filter(e => e.box === "Titles from DeArrow").map(e => e.k);
      ok(["home", "subscription", "search", "player", "library"].every(x => tb.includes("morphe_dearrow_titles_" + x)), `DeArrow: the five title places in one box: ${tb.join(", ")}`);
      const th = ["home", "subscription", "search", "player", "library"].map(x => idx("dearrow", "dearrow_thumbnail_" + x)), tc = head("dearrow", "Thumbnails from DeArrow");
      ok(tc >= 0 && th.every((v, i) => v > tc && (!i || v === th[i - 1] + 1)), `DeArrow: the five thumbnail pickers in one block under their caption: ${tc} ${th}`);
      // area boxes keep their cards with sub-settings
      for (const [id, box, k] of [["seekbar", "On the player", "seekbar_custom_color"], ["seekbar", "On the player", "custom_seekbar_thumb"], ["flyout", "YouTube's entries", "hide_player_flyout_quality"], ["description", "Bottom area", "hide_info_cards_section"], ["player", "Bottom area", "copy_video_link_button"], ["nav", "Toolbar", "header_logo"], ["nav", "Toolbar", "toolbar_buttons_order"]])
        ok((r[id].seq.find(e => e.k === "morphe_" + k) || {}).box === box, `${id}: ${k} is in the "${box}" box`);
      // picture-in-picture buttons, left to right, under their caption
      const pc = head("behaviour", "Picture-in-picture buttons"), pip = ["left", "center", "right"].map(x => idx("behaviour", "pip_action_" + x));
      ok(pc >= 0 && pip[0] === pc + 1 && pip[1] === pc + 2 && pip[2] === pc + 3, `Behaviour: "Picture-in-picture buttons" caption, then Left, Center, Right: ${pc} ${pip}`);
      // Miniplayer tab opens with the miniplayer
      ok(idx("miniplayer", "miniplayer_type") === 0 && idx("miniplayer", "notification_media_prev_next") > head("miniplayer", "Notification and lock screen controls"), `Miniplayer: Miniplayer type first, the notification controls under their caption`);
      // debug switches in Debugging
      const dg = head("misc", "Debugging");
      for (const k of ["debug_litho", "debug_save_push_notifications", "debug_saved_push_notifications"]) ok(dg >= 0 && idx("misc", k) > dg, `Miscellaneous: ${k} in the Debugging group`);
      // related settings together whatever their preview: Shorts quality right under video quality
      ok(idx("playback", "shorts_quality_default_wifi") === idx("playback", "hide_premium_video_quality") + 1, "Video & audio: Default Shorts quality right after the video quality settings");
      // notes above: Return YouTube Dislike's note right before its card
      ok(idx("watch", "ryd_attribution") === idx("watch", "ryd_enabled") - 1, "Watch page: Return YouTube Dislike's note right above its card");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec11-ux-review-cards-lock-notice-take-me-sponsorblock-order-middle-button-swatches-language-dropdown-zone-button-band-fold",
    report: "Dec 11 (Max, UX review verdicts): one lock notice per locked group; the orange Needs line under the title and description, Take me (not Change it here); toggles of a group one size; SponsorBlock's choices in the same place in every category, one caption; Swap Create with Notifications as a Middle button choice; theme colours as swatches; Secondary language a drop-down; Swipe zone preview a normal button; no sub-settings pill over the toggle; no \"Information\" filler; Litho logging's pills on one line; section bands fold with an arrow on the right (15:39).",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 744 }, touch: true });
      const r = await p.evaluate(async () => {
        const w = ms => new Promise(res => setTimeout(res, ms)), out = {}, row = k => document.querySelector(`#list .row[data-row="${k}"]`);
        const go = async id => { setPicker(false); quickSection(id); await w(600); };
        // Comments with Live chat translation off: one notice, no line or Take me on its locked rows
        await go("comments"); setPref("morphe_live_chat_translate", false); commit(); await w(300);
        document.querySelector('[data-kidpeek="morphe_live_chat_translate"], [data-row="morphe_live_chat_translate"] .kidbtn')?.click(); await w(500);
        const kin = document.querySelector('[data-kids-of="morphe_live_chat_translate"] > .kin');
        out.note = kin ? kin.querySelectorAll(":scope > .kidnote").length : -1;
        out.kidLines = kin ? [...kin.querySelectorAll(":scope > .row.dis")].filter(r => r.querySelector(".need3, .goto") && blockerOf(r.dataset.row) === "morphe_live_chat_translate").length : -1; // (one locked by another setting keeps its own line)
        // a locked card elsewhere: its line under the title, its button says Take me
        await go("nav"); const g = row("morphe_ghost_play_toolbar_button");
        out.need = g ? !!g.querySelector(":scope > .txt > .need3") : null; out.goto = g ? g.querySelector(".goto")?.textContent.trim() : null;
        out.change = document.body.innerHTML.includes("Change it here");
        // toggles of one box one size
        const ws = [...document.querySelectorAll('#list .shared[data-area="Toolbar"] .lt7')].filter(t => /^(Hide|Show|Off|On)$/.test(t.querySelector("span").textContent.trim())).map(t => Math.round(t.getBoundingClientRect().width)).filter(Boolean);
        out.even = [Math.min(...ws), Math.max(...ws)];
        // Middle button
        const m = row("morphe_swap_create_with_notifications_button");
        out.middle = m ? [m.querySelector(".ttl").textContent.trim(), [...m.querySelectorAll(".lt7 > span")].map(x => x.textContent.trim()).join("|")] : null;
        // the section bands fold and unfold
        const band = document.querySelector('#list .shared[data-area="Toolbar"] > .shead');
        out.band = band ? [!!band.querySelector(":scope > .bandbtn svg"), band.getAttribute("role")] : null;
        if (band) { band.click(); await w(450); out.folded = [...band.parentElement.querySelectorAll(":scope > .kin")].every(k => !k.offsetHeight); band.click(); await w(450); out.open = [...band.parentElement.querySelectorAll(":scope > .kin")].some(k => k.offsetHeight > 0); }
        // SponsorBlock: the same order, the line once
        await go("sponsorblock");
        const segs = [...document.querySelectorAll("#list .row.segcol")];
        out.sbOrders = new Set(segs.map(r => [...r.querySelectorAll("button.opt")].map(b => b.dataset.val).filter(v => ["skip", "skip-once", "manual-skip", "seekbar-only", "ignore"].includes(v)).join(","))).size;
        out.sbSums = segs.filter(r => /What SponsorBlock does/.test(r.querySelector(".sum")?.textContent || "")).length;
        // App look: swatches
        await go("look"); out.sw = document.querySelectorAll('#list [data-row="morphe_theme_color_dark"] .swgrid .swc').length;
        // Captions: Secondary language a drop-down
        await go("captions"); const sl = row("morphe_secondary_caption_language");
        out.lang = sl ? [!!sl.querySelector(".sw"), !!sl.querySelector(".pickbtn, .selbtn")] : null;
        // Fullscreen: the zone preview is a button across the card, its title on one line
        await go("fullscreen"); const zp = row("morphe_swipe_zone_preview");
        out.zone = zp ? [getComputedStyle(zp).writingMode, zp.querySelector(".ttl").textContent.trim()] : null;
        // Miniplayer: no sub-settings pill over the toggle
        delete MERGED.morphe_hide_notification_media_prev_next; buildMembers(); await go("miniplayer"); const pn = row("morphe_hide_notification_media_prev_next");
        out.pill = pn ? pn.querySelector(".ttl").classList.contains("tpill") : null;
        // Miscellaneous: no "Information"; Litho logging's pills on one line
        await go("misc"); out.info = [...document.querySelectorAll("#list .row .sum")].filter(e => e.textContent.trim() === "Information").length;
        const lt = [...(row("morphe_debug_litho")?.querySelectorAll("button.opt") || [])].map(b => Math.round(b.getBoundingClientRect().top));
        out.litho = new Set(lt).size; out.lithoWrap = [...(row("morphe_debug_litho")?.querySelectorAll("button.opt") || [])].some(b => b.getClientRects().length && b.offsetHeight > 44);
        return out;
      });
      ok(r.note === 1 && r.kidLines === 0, `Live chat translation off: one notice over its locked sub-settings, none of them repeats the line or Take me: ${r.note} ${r.kidLines}`);
      ok(r.need === true && r.goto === "Take me" && !r.change, `a locked card: its Needs line under the title, its button "Take me", no "Change it here": ${JSON.stringify([r.need, r.goto, r.change])}`);
      ok(r.even[0] === r.even[1], `the Toolbar box's toggles are one size: ${r.even}`);
      ok(r.middle && r.middle[0].startsWith("Middle button") && r.middle[1] === "Create|Notifications", `Swap Create with Notifications reads Middle button: Create | Notifications: ${JSON.stringify(r.middle)}`);
      ok(r.band && r.band[0] && r.band[1] === "button" && r.folded && r.open, `a section band has its arrow and folds / unfolds what it heads: ${JSON.stringify([r.band, r.folded, r.open])}`);
      ok(r.sbOrders === 1 && r.sbSums === 0, `SponsorBlock: the same choice order in every category (${r.sbOrders}), the line not repeated (${r.sbSums})`);
      ok(r.sw >= 10, `Dark theme background as colour swatches: ${r.sw}`);
      ok(r.lang && !r.lang[0] && r.lang[1], `Secondary language is a drop-down, not a bare switch: ${JSON.stringify(r.lang)}`);
      ok(r.zone && r.zone[0] === "horizontal-tb", `Swipe zone preview is a button across the card: ${JSON.stringify(r.zone)}`);
      ok(r.pill === false, "Previous & Next buttons: no sub-settings pill in the corner over the toggle");
      ok(r.info === 0, `no "Information" filler: ${r.info}`);
      ok(r.litho === 1 && !r.lithoWrap, `Litho logging's choices on one line, none broken: ${r.litho} ${r.lithoWrap}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec11-1630-section-band-is-the-cards-rounded-top",
    report: "Dec 11 16:30 (Max, picture of Seeking gestures and Haptics in the Morphe design): \"this new section design separation should merge into the top part of the section, where it starts curving, rather than being a rectangle and then the top part still part of the section looks off. that also means the shading tricks should merge and be rounded on top too\". The band sat 12 px under the card's rounded top as a square strip.",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 744 }, touch: true });
      const out = [];
      for (const th of ["m3", "glass"]) {
        const r = await p.evaluate(async t => {
          const w = ms => new Promise(res => setTimeout(res, ms));
          setPicker(false); quickSection("seekbar"); setTheme(t); applyTheme(); renderAll(); await w(600);
          return [...document.querySelectorAll("#list .band:first-child")].filter(b => b.offsetParent).map(b => {
            const c = b.parentElement, cs = getComputedStyle(c), bs = getComputedStyle(b);
            return { name: b.textContent.trim(), gap: Math.round(b.getBoundingClientRect().top - c.getBoundingClientRect().top - parseFloat(cs.borderTopWidth)),
              card: parseFloat(cs.borderTopLeftRadius), band: parseFloat(bs.borderTopLeftRadius), bandR: parseFloat(bs.borderTopRightRadius) };
          });
        }, th);
        out.push([th, r]);
      }
      for (const [th, r] of out) {
        ok(r.length >= 2, `${th}: bands that open a card: ${r.length}`);
        for (const b of r) ok(b.gap === 0 && (b.card < 4 || (b.band >= b.card - 2 && b.bandR >= b.card - 2)),
          `${th}: ${b.name} band is the card's top, rounded with it: gap ${b.gap}, card ${b.card}, band ${b.band}/${b.bandR}`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec11-1650-section-bands-fold-smoothly-join-their-card-and-follow-the-design",
    report: "Dec 11 16:50 (Max): \"the new section titles and drop downs. a) smooth out the roll/unroll animation, specially the last frames hitch. b) some section titles/names are not merged to the settings they drop down which causes them to look like rectangles ... Fullscreen > On the player (correct) vs Swipe zones. c) these new section drop down pills should follow our UI design better, including our glass design reactivity and language\"; 16:51: \"in some areas they appear to have different shading and design all together. Seekbar & Gestures (correct) vs Fullscreen (incorrect)\". Rows stopped at their padding and vanished in the last frame; captions were square strips over separate cards with a drawn 3D gradient.",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 744 }, touch: true });
      // b + 16:51: every band in the card designs is the rounded top of the card it heads, with the card's colour
      for (const th of ["m3", "glass"]) {
        const r = await p.evaluate(async ([tabs, t]) => {
          const w = ms => new Promise(res => setTimeout(res, ms)), bad = [], seen = [0, 0];
          setTheme(t); applyTheme();
          for (const id of tabs) {
            setPicker(false); quickSection(id); await w(350);
            for (const b of document.querySelectorAll("#list .band")) {
              if (!b.offsetParent || b.getAttribute("aria-expanded") !== "true") continue;
              const bs = getComputedStyle(b), br = b.getBoundingClientRect(), name = id + " > " + b.textContent.trim();
              const card = b.matches(".shead") ? b.parentElement : null;
              if (card) { seen[0]++; if (Math.abs(br.top - card.getBoundingClientRect().top) > 2) bad.push(name + ": not at its box's top"); continue; }
              seen[1]++;
              const j = b.closest("#list").querySelector(".bandjoin") && [...document.querySelectorAll("#list .bandjoin")].find(e => Math.abs(e.getBoundingClientRect().top - br.bottom) < 1.5);
              if (parseFloat(bs.borderTopLeftRadius) < 16) bad.push(name + ": square top " + bs.borderTopLeftRadius);
              if (bs.backgroundColor === "rgba(0, 0, 0, 0)") bad.push(name + ": no card colour");
              if (!j) bad.push(name + ": no card joined under it");
              else if (parseFloat(getComputedStyle(j).borderTopLeftRadius) > 1 || Math.abs(j.getBoundingClientRect().left - br.left) > 1.5 || Math.abs(j.getBoundingClientRect().width - br.width) > 1.5) bad.push(name + ": the card under it is not joined");
            }
          }
          return { bad, seen };
        }, [TABS, th]);
        ok(r.seen[0] > 3 && r.seen[1] > 10, `${th}: bands looked at (box names, captions and titles): ${r.seen}`);
        ok(!r.bad.length, `${th}: every band is its card's rounded top: ${r.bad.slice(0, 8).join("; ")}`);
      }
      // c: the arrow is the sub-settings pill (its look in every design, its glass in Glass); no drawn 3D gradient
      const c = await p.evaluate(async () => {
        setTheme("glass"); applyTheme(); setPicker(false); quickSection("fullscreen"); await new Promise(r => setTimeout(r, 400));
        const b = [...document.querySelectorAll("#list .band")].find(x => x.textContent.includes("Swipe zones"));
        return { pill: !!b.querySelector(":scope > .kidbtn.bandbtn svg"), after: getComputedStyle(b, "::after").content, grad: getComputedStyle(b).backgroundImage };
      });
      ok(c.pill && (c.after === "none" || c.after === "normal") && !/180deg/.test(c.grad), `a band's arrow is the sub-settings pill, no drawn chevron or 3D gradient: ${JSON.stringify(c)}`);
      // a: folding and unfolding glide to the end: no frame after the fastest one moves more than the one before it
      for (const th of ["yt", "m3"]) for (const [tab, q] of [["fullscreen", "Swipe zones"], ["seekbar", "On the player"], ["misc", "Debugging"]]) {
        const r = await p.evaluate(async ([t, tab, q]) => {
          setTheme(t); applyTheme(); setPicker(false); quickSection(tab); renderAll(); await new Promise(r => setTimeout(r, 500));
          const out = [];
          for (const step of [0, 1]) {
            const bands = [...document.querySelectorAll("#list .band")], i = bands.findIndex(x => x.textContent.includes(q)), h = bands[i], nx = bands[i + 1];
            h.scrollIntoView({ block: "start" }); await new Promise(r => setTimeout(r, 250));
            const ys = [], t0 = performance.now(); h.click();
            await new Promise(res => { const f = () => { ys.push(nx.getBoundingClientRect().top); performance.now() - t0 < 650 ? requestAnimationFrame(f) : res(); }; requestAnimationFrame(f); });
            const d = ys.slice(1).map((y, k) => Math.abs(y - ys[k])), top = d.indexOf(Math.max(...d));
            const jump = d.slice(top + 1).map((v, k) => v - d[top + k]).filter(v => v > 3);
            out.push({ step: step ? "unfold" : "fold", moved: Math.round(Math.abs(ys.at(-1) - ys[0])), jump: jump.map(Math.round), d: d.map(Math.round).join(" ") });
          }
          return out;
        }, [th, tab, q]);
        for (const x of r) ok(x.moved > 40 && !x.jump.length, `${th} ${tab} > ${q} ${x.step}s smoothly to the end (moved ${x.moved}): ${x.d}`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec11-1709-relock-group-notice-and-lock-line-come-in-after-the-fold",
    report: "Dec 11 17:09 (Max): \"the yellow/orange setting was changed to a different one and the previous fix where it should spawn in the background after the setting folds is broken again\". The one-per-group lock notice (Dec 11 UX review) was drawn at once when Niconico comments was turned off, over the sub-settings still folding; the line under the title faded with the wrong selector.",
    async run() {
      const { p, ctx, errors } = await open();
      const k = "morphe_live_chat_translate";
      await p.evaluate(async k => { setPicker(false); goToSetting(k); await __rt.wait(800); if (!prefValues[k]) { toggle(k); await __rt.wait(1500); } }, k);
      const r = await p.evaluate(async k => {
        const seen = []; document.querySelector(`#list [data-sw="${k}"]`).click();
        for (let t = 0; t < 22; t++) { await __rt.wait(60); const kin = document.querySelector(`[data-kids-of="${k}"]`), n = document.querySelector(`.kidnote[data-kidnote="${k}"]`);
          seen.push({ h: kin ? kin.offsetHeight : 0, note: !!(n && n.offsetParent && n.getBoundingClientRect().height > 0) }); }
        return seen; }, k);
      const folding = r.filter(x => x.h > 0);
      ok(folding.length >= 3, `setup: the sub-settings did not fold: ${JSON.stringify(r)}`);
      ok(folding.every(x => !x.note), `the group's lock notice came in while the sub-settings folded: ${JSON.stringify(folding)}`);
      // a card's own line fades in under its title once its lock has shut (relockMorph after)
      const f = await p.evaluate(() => { const r = document.createElement("div"); r.className = "row dis"; r.innerHTML = '<div class="txt"><div class="ttl">x</div><div class="need3">Needs y</div></div><div class="side"><button class="goto">Take me</button></div>'; document.getElementById("list").appendChild(r);
        relockMorph(r, 40, 60, true); const n = r.querySelectorAll(":scope > .txt > .need3, :scope > .side > .goto"), a = [...n].map(e => e.getAnimations().length); r.remove(); return a; });
      ok(f.length === 2 && f.every(Boolean), `the line under the title and Take me fade in after the lock shuts: ${f}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec11-1711-relock-folds-at-the-unlock-pace-after-the-doors",
    report: "Dec 11 17:11 (Max): \"the lock fold animation speed does not match the speed when a sub setting is unlocked, it's slower\". After the locks shut, the list was drawn anew first and the sub-settings' fold waited for it: on a busy phone the fold ran in its last 2 or 3 frames. Measured at 4x CPU slow-down.",
    async run() {
      const { p, ctx, errors } = await open();
      const k = "morphe_live_chat_translate";
      await p.evaluate(async k => { setPicker(false); goToSetting(k); await __rt.wait(800); if (!prefValues[k]) { toggle(k); await __rt.wait(1500); } }, k);
      const cdp = await ctx.newCDPSession(p); await cdp.send("Emulation.setCPUThrottlingRate", { rate: 4 });
      // By the order of things, not by frames: how many frames a fold gets at 4x is the machine's speed (3 to 7 on Max's PC, 8 or more on GitHub).
      // draws: how often the card with its sub-settings was drawn anew before they started to turn (the switch's own redraw is one)
      const run = () => p.evaluate(async k => {
        const log = [], out = { draws: 0, pace: "" }, open = c => /(^| )open( |$)/.test(c || ""); let turned = 0;
        const mo = new MutationObserver(rs => { for (const r of rs) {
          if (turned) return;
          if (r.type === "childList") { if ([...r.addedNodes].some(n => n.nodeType === 1 && n.matches(".unit") && n.querySelector(`[data-kids-of="${k}"]`))) out.draws++; }
          else if (r.target.dataset.kidsOf === k && open(r.oldValue) !== open(r.target.className)) {
            turned = performance.now(); const t = r.target.getAnimations().find(a => a.transitionProperty === "grid-template-rows")?.effect.getTiming(); if (t) out.pace = t.duration + " ms " + t.easing; }
        } });
        mo.observe($("list"), { subtree: true, childList: true, attributes: true, attributeFilter: ["class"], attributeOldValue: true });
        document.querySelector(`#list [data-sw="${k}"]`).click(); const t0 = performance.now();
        await new Promise(res => { const f = () => { const kin = document.querySelector(`[data-kids-of="${k}"]`), now = performance.now(); log.push([now - t0, kin ? kin.offsetHeight : 0, document.querySelectorAll(`[data-kids-of="${k}"] .lk7.go.back`).length]); now - (turned || t0 + 4000) < 2000 ? requestAnimationFrame(f) : res(); }; requestAnimationFrame(f); });
        mo.disconnect();
        const mv = log.filter((x, i) => i && x[1] !== log[i - 1][1]), doors = log.filter(x => x[2]);
        const grew = mv.filter((x, i) => i && x[1] > mv[i - 1][1]).length;
        return { ...out, start: mv.length ? Math.round(mv[0][0]) : 0, doorsEnd: doors.length ? Math.round(doors.at(-1)[0]) : 0, grew };
      }, k);
      const off = await run(); await p.waitForTimeout(2000); const on = await run(); await p.waitForTimeout(2000); const off2 = await run();
      await cdp.send("Emulation.setCPUThrottlingRate", { rate: 1 });
      ok(on.pace, `the unfold was not seen: ${JSON.stringify(on)}`);
      for (const f of [off, off2]) {
        ok(f.pace === on.pace, `the relock fold plays at the unlock's pace: fold ${f.pace}, unfold ${on.pace}`);
        ok(f.draws === 1, `the fold waited for the list to be drawn anew: drawn ${f.draws} times before it started, the switch's own redraw is one`);
        ok(!f.grew, `the sub-settings folded once, not twice: ${JSON.stringify(f)}`);
        ok(!f.doorsEnd || f.start >= f.doorsEnd - 60, `the fold starts once the doors have met: ${JSON.stringify(f)}`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec11-1713-section-bands-keep-their-rounded-corners-through-every-redraw",
    report: "Dec 11 17:13 (Max): \"the rounded top left/right borders of the new section titles flash back into an edge and then round again on certain actions like toggle changes or pressing option pills. global bug\". A band got its look from a pass after the redraw; parts drawn later (dripped in) came without it.",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 744 }, touch: true });
      const cdp = await ctx.newCDPSession(p); await cdp.send("Emulation.setCPUThrottlingRate", { rate: 4 });
      const out = [];
      for (const [tab, th] of [["fullscreen", "m3"], ["seekbar", "glass"], ["misc", "m3"]]) {
        const r = await p.evaluate(async ([tab, th]) => {
          setTheme(th); applyTheme(); setPicker(false); quickSection(tab); await new Promise(r => setTimeout(r, 900));
          const bad = new Set(), acts = [];
          const watch = ms => new Promise(res => { const t0 = performance.now(); const f = () => {
            for (const b of document.querySelectorAll("#list :is(.subhead, .gtitle, .shared[data-area] > .shead)")) {
              if (!b.getClientRects().length) continue;
              const rad = parseFloat(getComputedStyle(b).borderTopLeftRadius), card = b.matches(".shead") ? parseFloat(getComputedStyle(b.parentElement).borderTopLeftRadius) : 22;
              if (!b.classList.contains("band") || rad < card - 2) bad.add(b.textContent.trim() + (b.classList.contains("band") ? " r" + rad : " no band"));
            }
            performance.now() - t0 < ms ? requestAnimationFrame(f) : res(); }; requestAnimationFrame(f); });
          // a toggle, then an option pill, on screen
          for (const sel of ["#list .row:not(.dis) .lt7", "#list .row:not(.dis) .ctl.optgrid > .opt:not([aria-pressed=\"true\"])"]) {
            const c = [...document.querySelectorAll(sel)].find(e => { const q = e.getBoundingClientRect(); return q.top > 80 && q.bottom < innerHeight - 80; });
            if (!c) continue; acts.push(sel); const w = watch(900); c.click(); await w;
          }
          return { bad: [...bad], acts };
        }, [tab, th]);
        out.push([tab, th, r]);
      }
      await cdp.send("Emulation.setCPUThrottlingRate", { rate: 1 });
      for (const [tab, th, r] of out) {
        ok(r.acts.length, `${tab}: nothing to press`);
        ok(!r.bad.length, `${tab} (${th}): a band lost its rounded corners for a frame: ${r.bad.join("; ")}`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec11-1726-band-bottom-corners-round-with-the-fold",
    report: "Dec 11 17:26 (Max): \"the bottom left/right edges of the section pills adjust correctly (round) as the drop down fold occurs in Seekbar & Gestures but in most other tabs the rounding of the bottom edges does not match timing and happens after the drop down finishes, instead of with it\".",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 744 }, touch: true });
      for (const [tab, q, th] of [["fullscreen", "Swipe zones", "m3"], ["misc", "Debugging", "glass"], ["seekbar", "Seeking gestures", "m3"]]) {
        const r = await p.evaluate(async ([tab, q, th]) => {
          setTheme(th); applyTheme(); setPicker(false); quickSection(tab); await new Promise(r => setTimeout(r, 600));
          const h = [...document.querySelectorAll("#list .band")].find(x => x.textContent.includes(q)); h.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 200));
          const log = [], t0 = performance.now(); h.click();
          await new Promise(res => { const f = () => { const b = h.matches(".shead") ? h.parentElement : h, r = b.getBoundingClientRect(), hr = h.getBoundingClientRect();
            log.push([performance.now() - t0, parseFloat(getComputedStyle(h).borderBottomLeftRadius), parseFloat(getComputedStyle(b).borderBottomLeftRadius), r.bottom - hr.bottom]); performance.now() - t0 < 600 ? requestAnimationFrame(f) : res(); }; requestAnimationFrame(f); });
          h.click(); await new Promise(r => setTimeout(r, 500));
          // the band's own corners (a caption), or its box's corners closing in on it (an area box)
          const shape = x => h.matches(".shead") ? (x[3] < 2 ? x[2] : 0) : x[1];
          // (Dec 11 21:56, Max: the section's rounded bottom edge retracts and merges into the band, so the band's own corners
          // round in the fold's last corner's height, still inside the fold: dec11-2156-...)
          const mid = log.filter(x => x[0] > 100 && x[0] < 295).map(shape), end = shape(log.at(-1));
          return { mid: mid.map(Math.round), end: Math.round(end) };
        }, [tab, q, th]);
        ok(r.end >= 18, `${tab} > ${q}: rounded once folded: ${r.end}`);
        if (tab !== "seekbar") ok(r.mid.some(v => v > 2 && v < r.end), `${tab} > ${q}: the bottom corners round during the fold, not after it: ${r.mid}`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec11-a-bounce-at-the-end-of-a-page-never-blanks-it",
    report: "Dec 11 (test 0.1.37 CI, scrolling-any-page-never-changes-the-glass): after search results, the player page scrolled to its end bounced, and the whole page went blank (its content's style came out hidden: Chrome started the bounce from a style it kept from when the page sat hidden behind the menu); its tabs and pills lost their glass.",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { uiPick("glass"); setGlassForce(2); }); await sleep(900);
      const sweep = () => p.evaluate(async () => {
        const sc = $("scroller"), f = () => new Promise(r => requestAnimationFrame(r)), room = sc.scrollHeight - sc.clientHeight; let hidden = 0, on = true;
        (async () => { while (on) { if (getComputedStyle($("content")).visibility !== "visible") hidden++; await f(); } })();
        for (const [a, c] of [[0, room], [room, 0]]) { for (let i = 1; i <= 30; i++) { sc.scrollTop = a + (c - a) * i / 30; await f(); } await new Promise(r => setTimeout(r, 700)); }
        on = false; return { room, hidden };
      });
      await p.evaluate(() => setSearch(true)); await sleep(600);
      await p.evaluate(() => { const q = $("q"); q.value = "button"; q.dispatchEvent(new Event("input", { bubbles: true })); q.blur(); }); await sleep(1200);
      await sweep(); await p.evaluate(() => setSearch(false)); await sleep(800);
      const out = [];
      for (const id of ["player", "seekbar", "fullscreen"]) {
        await p.evaluate(id => { setPicker(false); quickSection(id); }, id); await sleep(800);
        await p.waitForFunction(() => !document.querySelector(".gliding, .inkc")); await sleep(600);
        out.push([id, await sweep()]);
      }
      for (const [id, r] of out) ok(r.room > 300 && !r.hidden, `${id}: the page went blank for ${r.hidden} frames after a bounce at its end (room ${r.room})`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec11-2156-a-section-folds-as-one-card-its-rounded-bottom-edge-retracting-into-the-band",
    report: "Dec 11 21:56 (Max): the bottom rounding of the section titles: weird glitching, not seamless and distracting. The bottom edges of the last setting card in a section should retract on fold and merge into the bottom of the section title in a rounded way.",
    limit: 120000,
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 744 }, touch: true });
      const r = await p.evaluate(async () => {
        const w = ms => new Promise(res => setTimeout(res, ms)), out = {};
        uiPick("m3"); await w(300); setPicker(false); goToSetting("morphe_hide_youtube_doodles"); await w(1200);
        const b = [...document.querySelectorAll("#list .subhead.band")].find(e => e.getClientRects().length && !e.classList.contains("bandshut"));
        const body = bandBody(b).filter(e => e.getClientRects().length), next = [...document.querySelectorAll("#list .band")].find(e => e.compareDocumentPosition(body[body.length - 1]) & Node.DOCUMENT_POSITION_PRECEDING);
        const h0 = body.map(e => Math.round(e.getBoundingClientRect().height)), top0 = b.getBoundingClientRect().top;
        b.click(); const an = document.getAnimations(); an.forEach(a => a.pause());
        out.frames = [];
        for (const t of [0, 60, 120, 180, 240, 290]) {
          an.forEach(a => { try { a.currentTime = t; } catch (e) { /* done */ } });
          const bb = b.getBoundingClientRect(), cs = getComputedStyle(b);
          out.frames.push({ t, heights: body.map(e => Math.round(e.getBoundingClientRect().height)), bandTop: Math.round(bb.top - top0),
            radius: cs.borderBottomLeftRadius, nextGap: next ? Math.round(next.getBoundingClientRect().top - bb.bottom) : null });
        }
        an.forEach(a => { try { a.finish(); } catch (e) { /* done */ } }); await w(200);
        out.h0 = h0; out.shut = b.classList.contains("bandshut") && body.every(e => !e.getClientRects().length); out.endR = getComputedStyle(b).borderBottomLeftRadius;
        return out; });
      const f = r.frames, still = f.every(x => JSON.stringify(x.heights) === JSON.stringify(r.h0));
      ok(still, `the cards keep their size while the section's edge passes over them (nothing squeezed): ${JSON.stringify(f.map(x => x.heights))} vs ${r.h0}`);
      ok(f.every(x => Math.abs(x.bandTop) <= 1), `the band stays where it was tapped: ${f.map(x => x.bandTop)}`);
      ok(f.slice(0, 3).every(x => parseFloat(x.radius) === 0), `the band's bottom corners stay square while the cards are still under it: ${f.map(x => x.radius)}`);
      const gaps = f.map(x => x.nextGap);
      ok(gaps[0] > gaps[gaps.length - 1] && gaps.every((g, i) => !i || g <= gaps[i - 1] + 1), `the next section rises with the edge: ${gaps}`);
      ok(r.shut && parseFloat(r.endR) > 10, `the band ends as a whole rounded card: ${JSON.stringify([r.shut, r.endR])}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
];
