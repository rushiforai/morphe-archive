#!/usr/bin/env node
// esm/split: Phases 3, 4 and 11 of the ES modules plan, pure moves (nothing is rewritten, only placed in another file):
//   - scenes.js becomes web/js/scenes/, one file per preview screen (or family of screens), in the old
//     order, so everything still runs in the same sequence (Phase 3);
//   - scenarios.js and scenario-kit.js become web/js/stories/, demos.js web/js/demos/, by topic, in the
//     old order (Phase 4);
//   - $ and the paint helpers (textSwap, paint) move from list.js into web/js/dom.js, which runs before
//     core.js (they only declare functions, so running earlier changes nothing);
//   - list.js keeps its first part, and its later parts become list-*.js right after it (Phase 11).
// Then web/index.html lists the new files in their place, and tools/esm/convert.js (run at the end)
// writes every file's imports. Running it again changes nothing.
//
//   node tools/esm/split.js
"use strict";
const fs = require("fs"), path = require("path"), cp = require("child_process");
const { classic, VE } = require("./xref.js");
const JS = path.join(VE, "web", "js"), HTML = path.join(VE, "web", "index.html");
const read = f => fs.readFileSync(f, "utf8");
const preload = rel => `<link rel="modulepreload" href="js/${rel}">`;

// A cut goes before the line that starts with `marker`, and before the comment lines right above it
// (they describe what follows).
function cutAt(lines, marker, from = 0) {
  let i = lines.findIndex((l, j) => j >= from && l.startsWith(marker));
  if (i < 0) throw new Error("marker not found: " + marker);
  while (i > from && /^\/\//.test(lines[i - 1])) i--;
  return i;
}
const HEAD = desc => `"use strict";\n// ${desc}\n`;

// ---- one file -> a folder of files, in the old order ---------------------------------------------------
// [file, first line of the piece, description]; the first piece starts after the file's own header.
const H = "// ------------------------------------------------------------------ ";
const SPLITS = [
  { src: "scenes.js", dir: "scenes", pieces: [
    ["shared", null, "The scene registry (SCENES) and the player parts several screens draw (time, seekbar, video frame)."],
    ["player", "SCENES.player = ", "The player screens: player controls, end screen, seekbar and gestures, watch page, fullscreen."],
    ["feed", "SCENES.feed = ", "The home feed."],
    ["shorts", "SCENES.shorts = ", "The Shorts player."],
    ["nav", "function navBar(", "The navigation bar and its screen."],
    ["sheets", "SCENES.comments = ", "The sheets over the player: comments, the player menu (flyout) and captions."],
    ["miniplayer", "SCENES.miniplayer = ", "The miniplayer, over the home feed."],
    ["sections", H + "more sections and scenes", "Screens added to Morphe's own sections (description, ambient mode, flying comments, channel page, Explore menu), the shared scene state, and the section order."],
    ["description", "const DESC = ", "The description sheet."],
    ["ambient", "const AMB_TREES = ", "Ambient mode."],
    ["danmaku", "const DANMAKU = ", "Flying comments."],
    ["channel", "SCENES.channel = ", "The channel page."],
    ["explore", "const EXPLORE = ", "The Explore menu."],
    ["extras", "// Extra adapters on existing scenes", "Extra parts patched into the screens above, and the player menu's sub-sheets."],
  ] },
  // Phase 4: the Off / On comparison stories, by topic, in the old order
  { src: "scenarios.js", dir: "stories", pieces: [
    ["kit", null, "Off / On comparison animations: the kit (scen, the canvas, phones, finger, captions helpers)."],
    ["player", 'scen("seekbar", "disable_haptic_feedback_chapters"', "Stories: haptics, player buttons, loop, Shorts autoplay, chapter skip, speed on hold."],
    ["version", H + "YouTube version model", "The YouTube version model (which settings and defaults a version has), and settings' availability rules."],
    ["watch", H + "watch page, per action bar layout", "Stories: the watch page, per action bar layout."],
    ["miniplayer", H + "miniplayer, one design per type", "Stories: the miniplayer, one design per type."],
    ["sponsorblock", H + "SponsorBlock", "Stories: SponsorBlock."],
    ["fullscreen", H + "fullscreen gestures (scenarios)", "Stories: fullscreen gestures."],
    ["swipe-overlay", H + "swipe controls: overlay style settings", "Stories: the swipe controls' overlay style settings."],
    ["shorts", H + "shorts player extras", "Stories: Shorts player extras."],
    ["nav", H + "navigation: glass bar", "Stories: the navigation bar (glass bar)."],
    ["miniplayer-gestures", H + "miniplayer gestures (scenarios)", "Stories: miniplayer gestures."],
    ["misc", H + "player: rolling numbers, exit fullscreen", "Stories: rolling numbers, exit fullscreen, ads, app look, snackbar, playback, DeArrow."],
    ["section-order", H + "section order with the new ones", "The section order with the sections the stories add."],
  ] },
  { src: "scenario-kit.js", dir: "stories", pieces: [
    ["kit-more", null, "More of the comparison kit (round 9): the home feed and other screens' building blocks."],
    ["feed", "// ---------- Home feed", "Stories: the home feed."],
    ["screens", "// ---------- other screens", "Stories: app look, navigation, ambient mode, captions, comments, Shorts and other screens."],
    ["playback", "// ---------- Playback", "Stories: playback."],
    ["members", "function inScope(", "Which settings each tab holds (buildMembers), sub-options (buildKids) and each setting's tab (sectionOf)."],
    ["danmaku", "// ---------- Flying comments", "Stories: flying comments (Niconico comments)."],
    ["ryd", "// ---------- Return YouTube Dislike", "Stories: Return YouTube Dislike."],
  ] },
  { src: "demos.js", dir: "demos", pieces: [
    ["engine", null, "Live demos: the looping animations played on the preview itself for gestures and behaviours (the engine)."],
    ["gestures", "const DEMOS = {", "Demos: gestures and behaviours."],
    ["seekbar", H + "seekbar: more animations", "Demos: the seekbar."],
    ["more", H + "section membership", "Demos and stories added later: comments, channel, description, watch page, Shorts, action bar."],
  ] },
];
function splitFile({ src: name, dir, pieces }) {
  const src = path.join(JS, name);
  if (!fs.existsSync(src)) return false;
  const lines = classic(read(src)).split("\n");
  // the file's header ("use strict" and its description) is replaced by each piece's own
  let start = 0;
  if (/^"use strict";/.test(lines[0])) start = 1;
  while (/^\/\//.test(lines[start])) start++;
  while (lines[start] === "") start++;
  const cuts = [];
  pieces.forEach(([, m], i) => cuts.push(i ? cutAt(lines, m, cuts[i - 1] + 1) : start));
  fs.mkdirSync(path.join(JS, dir), { recursive: true });
  pieces.forEach(([piece, , desc], i) => {
    const out = path.join(JS, dir, piece + ".js");
    if (fs.existsSync(out)) throw new Error(out + " exists");
    let body = lines.slice(cuts[i], i + 1 < cuts.length ? cuts[i + 1] : lines.length).join("\n");
    body = body.replace(/^\n+/, "").replace(/\n+$/, "") + "\n";
    fs.writeFileSync(out, HEAD(desc) + "\n" + body);
  });
  fs.unlinkSync(src);
  let html = read(HTML);
  if (!html.includes(preload(name))) throw new Error("index.html: no preload line for " + name);
  html = html.replace(preload(name), pieces.map(([n]) => preload(`${dir}/${n}.js`)).join(""));
  fs.writeFileSync(HTML, html);
  return `${name} -> ${dir}/`;
}

// ---- $ and the paint helpers: list.js -> dom.js ------------------------------------------------------
function splitDom() {
  const dst = path.join(JS, "dom.js");
  if (fs.existsSync(dst)) return false;
  const lp = path.join(JS, "list.js");
  const lines = classic(read(lp)).split("\n");
  const a = lines.findIndex(l => l.startsWith("const $ = id => "));
  const b = cutAt(lines, "// The settings list's own paint", a);
  if (a < 0 || !lines[a + 1].startsWith("// Every redraw")) throw new Error("list.js: $ and paint() not where expected");
  const moved = lines.slice(a, b);
  fs.writeFileSync(dst, HEAD("The page's own DOM helpers: $ and paint() (every redraw of the editor's UI), and textSwap.") + "\n" + moved.join("\n").replace(/\n+$/, "") + "\n");
  fs.writeFileSync(lp, lines.slice(0, a).concat(lines.slice(b)).join("\n"));
  let html = read(HTML);
  html = html.replace(preload("hooks.js"), preload("hooks.js") + preload("dom.js"));
  fs.writeFileSync(HTML, html);
  return true;
}

// ---- Phase 11: list.js -> list.js and list-*.js, by part, in the old order --------------------------
// list.js keeps its first part (and its name, which the app layer and the docs use); each later part
// becomes a file of its own right after it.
const KEEP_SPLITS = [
  { src: "list.js", pieces: [
    ["list", null, "Rendering the settings list: its paint, the main menu's paint, and the animation tour (web only)."],
    ["list-menu", "function renderTabs(", "The main menu: tabs, the screens' and groups' order, the menu's frame and zoom, the preview stage's redraws."],
    ["list-words", "const MARGINS = ", "Cards' words: hugging parts, descriptions in their shared form, typed lines."],
    ["list-controls", "const FMT_FILL = ", "Each setting's control: switches, pills, wheels, text and list boxes."],
    ["list-needs", "function shortNeed(", "What a locked setting needs: its lock line and the rule's unmet parts."],
    ["list-dialogs", "const ACTION_ROWS = ", "Action rows and the editor's own dialogs: import and export, text, menu filter, colour, Series Tracker, links."],
    ["list-fit", "function deepKidPill(", "Fitting cards: sub-option pills, families and areas, two-column packing, titles and their reflow."],
    ["list-render", "function rowTitle(", "Drawing the list: rows, shared cards, order by place in the preview, renderList, unlocking."],
    ["list-glide", "let optCtx = null;", "Option pills' fitting, and the glide: one motion for every picked thumb."],
    ["list-lock", "// ---- The lock on a locked setting", "The lock on a locked setting's control, and its opening."],
    ["list-search", "// ------------------------------------------------------------------ search", "Search."],
    ["list-popups", "// ------------------------------------------------------------------ restart handling", "The restart prompt, and popups that grow out of what was tapped."],
    ["list-changes", "function designPreview(", "The design sample popup, change confirmations and warnings, resets, and the bar that hides on scroll."],
  ] },
  { src: "stories/screens.js", pieces: [
    ["stories/screens", null, "Stories: app look, navigation, ambient mode, captions, comments, Shorts and other screens."],
    ["stories/screens-car", "// ---------- Car displays", "Stories: car displays (ChangeFormFactorPatch)."],
    ["stories/screens-series", "// ---------- Series Tracker", "Stories: Series Tracker."],
    ["stories/screens-icons", "// ---------- App icon and Notification icon", "Stories: App icon and Notification icon."],
    ["stories/screens-more", "// ---------- New in Morphe 2.5", "Stories: settings new in Morphe 2.5, and Miscellaneous settings the live preview can't show."],
  ] },
  { src: "stories/playback.js", pieces: [
    ["stories/playback", null, "Stories: playback."],
    ["stories/playback-ghost", "// ---------- Ghost mode tab", "Stories: the Ghost mode tab (GhostPlayPatch and its dialogs)."],
    ["stories/playback-more", "// ---------- New in Morphe 2.5, batch 2d", "Stories: Copy transcript, video alignment, video effects (Morphe 2.5)."],
  ] },
];
function splitKeep({ src: name, pieces }) {
  const src = path.join(JS, name);
  if (fs.existsSync(path.join(JS, pieces[1][0] + ".js"))) return false;
  const lines = classic(read(src)).split("\n");
  const cuts = [0];
  pieces.slice(1).forEach(([, m], i) => cuts.push(cutAt(lines, m, cuts[i] + 1)));
  pieces.forEach(([piece, , desc], i) => {
    let body = lines.slice(cuts[i], i + 1 < cuts.length ? cuts[i + 1] : lines.length).join("\n");
    body = body.replace(/^\n+/, "").replace(/\n+$/, "") + "\n";
    if (i === 0) body = body.replace(/^("use strict";\n)\/\/ [^\n]*\n/, `$1// ${desc}\n`);
    fs.writeFileSync(path.join(JS, piece + ".js"), i ? HEAD(desc) + "\n" + body : body);
  });
  let html = read(HTML);
  if (!html.includes(preload(name))) throw new Error("index.html: no preload line for " + name);
  html = html.replace(preload(name), pieces.map(([n]) => preload(`${n}.js`)).join(""));
  fs.writeFileSync(HTML, html);
  return `${name} -> ${pieces.map(([n]) => n + ".js").join(", ")}`;
}

// an id counter the icons count up from another file now: a function in its owner does it (seams.js gives
// setters for plain writes only)
function markCounter() {
  const own = path.join(JS, "stories/screens.js"), icons = path.join(JS, "stories/screens-icons.js");
  if (!fs.existsSync(icons) || !read(icons).includes("(++markN)")) return false;
  fs.writeFileSync(own, read(own).replace("let markN = 0;\n", "let markN = 0;\nfunction nextMarkN() { return ++markN; } // a new id for each drawn mark, also for the icons in screens-icons.js\n"));
  fs.writeFileSync(icons, read(icons).split("(++markN)").join("nextMarkN()"));
  return true;
}
const did = [...SPLITS.map(splitFile), splitDom() && "list.js -> dom.js", ...KEEP_SPLITS.map(splitKeep), markCounter() && "markN counter"].filter(Boolean);
console.log(did.length ? "split: " + did.join(", ") : "split: nothing to do");
cp.execFileSync(process.execPath, [path.join(__dirname, "convert.js")], { stdio: "inherit" });
