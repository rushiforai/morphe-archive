import { TYPES, SORTS, itemName, KINDS, LANES, el, limits, heading, things, map, dot, bearing, arrow } from "./words.js";
import { fade, reword } from "./motion.js";
import { human } from "./human.js";

const asked = new URLSearchParams(location.search), main = document.getElementById("main"), NEW = "#d45e00";
let n = (asked.get("lang") ?? navigator.language).startsWith("zh") ? 0 : 1;
const t = (zh, en) => [zh, en][n];
const SPEEDS = [30, 40, 50, 60, 70, 80, 90, 100, 110];
const said = { type: null, way: null, both: false, sorts: [], items: [], limit: null, limit_slow: null, lane: "", note: "", contact: "", photos: [], lat: null, lng: null, accuracy: null, at_pole: false };
// What is folded out, and whether the pole is being placed or the way being drawn.
const ui = { drawing: false, slow: false, note: false, contact: false };
/** Names a part, by which it is known again when the page is written anew. */
const part = (key, e) => { e.dataset.k = key; return e; };
// The same when it is sent again, so that a lost answer does not make two of it.
let id = crypto.randomUUID(), point = null, problem = null, sent = false, busy = false;

const language = document.getElementById("language");
let wants = n, turning = false;
language.onclick = async () => {
  wants = 1 - wants;
  if (turning) return;
  turning = true;
  while (wants !== n) await reword(main, language, () => { n = wants; draw(); });
  turning = false;
};

const wanted = asked.get("point");
if (wanted) try {
  const answer = await fetch(`v1/points/${encodeURIComponent(wanted)}`);
  if (answer.ok) point = await answer.json(); else problem = ["找不到這個執法點，可以改成回報少一支。", "This point was not found. You can report a missing one."];
} catch { problem = ["連不上，請檢查網路後重新整理。", "No connection. Check it and load this page again."]; }
if (point) { said.lat = point.lat; said.lng = point.lng; } else said.type = "missing";

/** One map for all of it, which stays when the rest is written anew. */
const board = (() => {
  const place = el("div", { class: "map" }), over = document.createElementNS("http://www.w3.org/2000/svg", "svg"), box = el("div", { class: "board" }, place, over);
  let chart = null, stroke = null, shown = [];
  over.setAttribute("class", "over"); over.setAttribute("role", "application");
  const at = e => { const r = over.getBoundingClientRect(); return [e.clientX - r.left, e.clientY - r.top]; };
  function show() {
    const [x, y] = [over.clientWidth / 2, over.clientHeight / 2], parts = [];
    if (stroke) { const [a, b, c, d] = stroke; parts.push(arrow(a, b, bearing(c - a, d - b), Math.max(20, Math.hypot(c - a, d - b)), NEW)); }
    else if (ui.drawing) for (const d of ways()) parts.push(arrow(x, y, d, 92, NEW, 12, !shown.includes(d)));
    if (!stroke) shown = ui.drawing ? ways() : [];
    if (!stroke) { const cross = document.createElementNS("http://www.w3.org/2000/svg", "path"); cross.setAttribute("class", "cross"); cross.setAttribute("d", `M${x - 18} ${y}h36M${x} ${y - 18}v36`); const edge = cross.cloneNode(); edge.setAttribute("class", "cross edge"); parts.push(edge, cross); }
    over.replaceChildren(...parts);
  }
  over.onpointerdown = e => { if (!ui.drawing) return; e.preventDefault(); over.setPointerCapture(e.pointerId); stroke = [...at(e), ...at(e)]; };
  over.onpointermove = e => { if (stroke) { stroke.splice(2, 2, ...at(e)); show(); } };
  over.onpointerup = over.onpointercancel = e => {
    if (!stroke) return;
    const [a, b, c, d] = stroke; stroke = null;
    // Shorter it was a tap.
    if (e.type === "pointerup" && Math.hypot(c - a, d - b) > 28) { said.way = bearing(c - a, d - b); problem = null; draw(); } else show();
  };
  // For those who have no finger or mouse to draw with.
  over.onkeydown = e => { const by = { ArrowRight: 15, ArrowLeft: -15 }[e.key]; if (by && ui.drawing) { e.preventDefault(); said.way = said.way === null ? 0 : (said.way + by + 360) % 360; draw(); over.focus({ preventScroll: true }); } };
  return {
    box, show,
    start() {
      if (!chart) {
        chart = map(place, said.lat ?? 23.7, said.lng ?? 120.9, said.lat ? 18 : 7);
        if (point) dot(point.lat, point.lng, "#8430ce").addTo(chart);
        chart.on("moveend", () => { if (ui.drawing) return; const c = chart.getCenter(); said.lat = c.lat; said.lng = c.lng; });
        // Moved by hand it is no longer what the phone measured.
        chart.on("dragstart", () => { said.accuracy = null; said.at_pole = false; });
        addEventListener("resize", show);
      }
      chart.invalidateSize({ pan: false });
      for (const how of ["dragging", "scrollWheelZoom", "doubleClickZoom", "touchZoom", "keyboard"]) chart[how]?.[ui.drawing ? "disable" : "enable"]();
      over.classList.toggle("drawing", ui.drawing); over.setAttribute("tabindex", ui.drawing ? 0 : -1); over.setAttribute("aria-label", t("畫車子開的方向，也可以用左右鍵", "Draw which way the cars go, or use the left and right keys"));
      show();
    },
    to(lat, lng) { chart.setView([lat, lng], 18, { animate: false }); },
    near: () => chart?.getZoom() >= 15,
  };
})();

const ways = () => said.way === null ? [] : said.both ? [said.way, (said.way + 180) % 360] : [said.way];

function chips(name, words, many, now, change) {
  return el("div", { class: "chips" }, words.map(([key, word]) =>
    el("label", { "data-k": `${name}=${key}` }, el("input", { type: many ? "checkbox" : "radio", name, value: key, checked: many ? now.includes(key) : now === key, onchange: e => { problem = null; change(key, e.target.checked); } }), el("span", {}, word))));
}
/** Something to do, which must not look like something to choose. */
const link = (key, word, press, look = "") => el("button", { class: `link ${look}`, "data-k": key, type: "button", onclick: () => { problem = null; press(); draw(); } }, word);
const speeds = (name, now, change) => { const c = chips(name, SPEEDS.map(s => [s, `${s}`]), false, now, change); c.classList.add("speeds"); return c; };
const bad = () => problem && el("p", { class: "bad", "data-k": `bad ${problem[1]}`, role: "alert" }, problem[n]);

function draw() {
  document.documentElement.lang = t("zh-Hant", "en"); language.textContent = t("English", "中文"); document.title = t("回報執法點 · Pamogug", "Report a point · Pamogug");
  // The map changes over only while the page is written: taken away before, the page would be shorter for a moment and scroll up.
  const put = (...parts) => {
    const { name, value } = main.contains(document.activeElement) ? document.activeElement : {};
    fade(main, () => { main.replaceChildren(...parts.flat().filter(Boolean)); main.querySelector("[data-k=map]")?.append(board.box); });
    if (name) main.querySelector(`[name="${name}"][value="${value}"]`)?.focus({ preventScroll: true });
  };
  if (sent) return put(part("sent", el("div", { class: "thanks" }, tick(), el("h1", {}, t("收到了，謝謝", "Received, thank you")), el("p", {}, t("我們看過之後才會更新到地圖上。", "It goes on the map after we have looked at it.")), el("button", { class: "link", type: "button", onclick: takeBack }, t("撤回這筆回報", "Withdraw this report")))), bad());

  const missing = said.type === "missing", placed = missing || said.type === "position", directed = missing || said.type === "direction", { type } = said;
  put(
    part("top", el("div", {}, el("h1", {}, point ? t("這一支的資料對嗎？", "Is this point correct?") : t("這裡少一支", "One is missing here")), el("p", { class: "quiet" }, t("請停好車再填。", "Please stop before you fill this in.")))),
    point && el("div", { class: "card", "data-k": "card" }, el("h2", {}, KINDS[point.kind]?.[n] ?? ""), el("p", {}, point.address), el("p", {}, t("速限 ", "Limit "), limits(point, n), " · ", heading(point.dir?.to, point.dir?.way === "both", n)), el("p", { class: "quiet" }, things(point.items, n))),
    point && el("fieldset", { "data-k": "type" }, chips("type", Object.entries(TYPES).filter(([k]) => k !== "missing").map(([k, w]) => [k, w[n]]), false, type, key => {
      said.type = key; ui.drawing = key === "direction"; id = crypto.randomUUID();
      if (key === "direction") { said.lat = point.lat; said.lng = point.lng; }
      draw(); if (key === "direction") board.to(point.lat, point.lng);
    })),
    (placed || directed) && part("board", el("fieldset", {},
      el("h2", { "data-k": `ask ${ui.drawing}` }, ui.drawing ? t("車子往哪裡開會被拍？", "Which way do the cars go that it watches?") : t("桿子在哪裡？", "Where is the pole?")),
      el("p", { "data-k": `how ${ui.drawing} ${said.way === null}` }, ui.drawing ? (said.way === null ? t("用手指順著車子開的方向畫一條線。", "Draw a line with your finger, the way the cars go.") : t("畫錯了就再畫一次。", "If it is wrong, draw it again.")) : t("移動地圖，讓十字對準桿子。", "Move the map until the cross is on the pole.")),
      part("map", el("div", {})),
      ui.drawing && said.way !== null && part("both", el("label", { class: "tick" }, el("input", { type: "checkbox", checked: said.both, onchange: e => { said.both = e.target.checked; board.show(); } }), t("對向的車也拍", "It watches the other way too"))),
      el("div", { class: "does" },
        !ui.drawing && missing && el("button", { class: "main wide", "data-k": "right", type: "button", onclick: () => { problem = board.near() ? null : ["請把地圖放大，對準桿子的位置。", "Zoom in and put the cross on the pole."]; ui.drawing = !problem; draw(); } }, t("位置對了", "This is the place")),
        !ui.drawing && navigator.geolocation && el("button", { class: "link here", "data-k": "here", type: "button", onclick: locate }, t("使用目前位置", "Use my current location")),
        // A finger that only wanted to scroll draws too.
        ui.drawing && said.way !== null && link("clear", t("清掉箭頭", "Remove the arrow"), () => { said.way = null; said.both = false; }),
        ui.drawing && missing && link("again", t("改位置", "Change the place"), () => { ui.drawing = false; })))),
    // One thing after the other: the rest comes when the place is set.
    (missing && ui.drawing || type === "kind") && part("items", el("fieldset", {}, el("h2", {}, t("拍什麼？", "What does it watch?")), el("p", { class: "quiet" }, t("兩種都有就都選。", "Choose both if it does both.")),
      chips("sort", Object.keys(SORTS).map(k => [k, KINDS[k][n]]), true, said.sorts, (key, on) => {
        said.sorts = on ? [...said.sorts, key] : said.sorts.filter(k => k !== key);
        // Most speed cameras are of the plain sort. What was chosen below goes with its sort.
        said.items = on ? (key === "speed" ? [...said.items, "speed"] : said.items) : said.items.filter(i => !SORTS[key].includes(i));
        draw();
      }),
      Object.entries(SORTS).filter(([k]) => said.sorts.includes(k)).map(([k, items]) => part(`sort ${k}`, el("div", {}, el("h3", {}, KINDS[k][n]),
        chips("items", items.map(i => [i, itemName(i, n)]), true, said.items, (key, on) => { said.items = on ? [...said.items, key] : said.items.filter(i => i !== key); })))))),
    (missing && ui.drawing || type === "limit") && part("limit", el("fieldset", {}, el("h2", {}, t("速限多少？", "What is the limit?")), missing && el("p", { class: "quiet" }, t("不知道就跳過。", "Skip it if you do not know.")),
      speeds("limit", said.limit, key => { said.limit = key; }),
      ui.slow ? part("slow", el("div", {}, el("h3", {}, t("慢車道速限", "Slow lane")), speeds("limit_slow", said.limit_slow, key => { said.limit_slow = key; said.lane = ""; draw(); }), chips("lane", [["", t("快慢車道都拍", "All lanes")], ...Object.entries(LANES).map(([k, w]) => [k, w[n]])], false, said.lane, key => { said.lane = key; if (key) said.limit_slow = null; draw(); })))
        : link("slower", t("慢車道不一樣", "The slow lane differs"), () => { ui.slow = true; }, "add"))),
    type && (!missing || ui.drawing) && [
      ui.note && el("label", { "data-k": "note" }, el("h3", {}, t("備註", "Note")), el("textarea", { maxlength: 200, oninput: e => { said.note = e.target.value; } }, said.note)),
      said.photos.length > 0 && el("div", { "data-k": "photos" }, el("h3", {}, t("照片", "Photos")), el("ul", { class: "photos" }, said.photos.map((p, i) => part(`photo ${p.url}`, el("li", {}, el("img", { src: p.url, alt: t(`第 ${i + 1} 張`, `Photo ${i + 1}`) }), el("button", { type: "button", "aria-label": t(`拿掉第 ${i + 1} 張`, `Remove photo ${i + 1}`), onclick: () => { URL.revokeObjectURL(p.url); said.photos = said.photos.filter(x => x !== p); draw(); } }, "×")))))),
      ui.contact && el("label", { "data-k": "contact" }, el("h3", {}, "Email"), el("input", { type: "email", autocomplete: "email", maxlength: 120, value: said.contact, oninput: e => { said.contact = e.target.value; if (problem) { problem = null; main.querySelector(".bad")?.remove(); } } }), el("span", { class: "quiet" }, t("只有審核的人看得到，有問題才會寫信給你。", "Only the reviewer sees it, and only writes if there is a question."))),
      (!ui.note || !ui.contact || said.photos.length < 3) && el("div", { class: "extras", "data-k": `extras ${ui.note} ${ui.contact} ${said.photos.length < 3}` },
        !ui.note && link("add", t("加備註", "Add a note"), () => { ui.note = true; }, "add"),
        said.photos.length < 3 && el("button", { class: "link add", "data-k": "photo", type: "button", onclick: () => picker.click() }, t("加照片", "Add photos")),
        !ui.contact && link("mail", t("留 Email", "Leave your email"), () => { ui.contact = true; }, "add")),
      bad(), el("div", { "data-k": "send" }, el("button", { class: "main wide", type: "button", disabled: busy, onclick: send }, busy ? t("送出中", "Sending") : t("送出", "Send"))),
      el("p", { class: "quiet", "data-k": "sends" }, t("只送出你填的內容和今天的日期", "Only what you filled in and today's date are sent") + (placed ? t("，還有桿子的位置。", ", and the place of the pole.") : t("，不會送出你的位置。", ", not where you are.")) + t("不用留名字。", " No name is needed."), " ", el("a", { href: "privacy.html", target: "_blank" }, t("隱私說明", "Privacy"))),
    ],
    !(type && (!missing || ui.drawing)) && bad(),
  );
  if (placed || directed) board.start();
}

/** Only one, outside of the page that is written anew. */
const picker = el("input", { type: "file", accept: "image/*", multiple: true, hidden: true, onchange: async () => {
  const files = [...picker.files]; picker.value = ""; problem = null;
  if (said.photos.length + files.length > 3) problem = ["照片最多 3 張。", "No more than 3 photos."];
  for (const f of files.slice(0, 3 - said.photos.length)) {
    const blob = await smaller(f);
    if (blob) said.photos.push({ blob, url: URL.createObjectURL(blob) }); else problem = ["有一張照片打不開，請換一張。", "One photo could not be opened. Choose another."];
  }
  draw();
} });
document.body.append(picker);

/** Drawn anew and small enough, so that nothing goes along of what the camera noted, such as the place. */
async function smaller(file) {
  try {
    const all = await createImageBitmap(file, { imageOrientation: "from-image" }), canvas = el("canvas", {});
    for (const [side, quality] of [[1600, .8], [1600, .6], [1200, .6], [900, .5]]) {
      const by = Math.min(1, side / Math.max(all.width, all.height));
      canvas.width = Math.round(all.width * by); canvas.height = Math.round(all.height * by);
      canvas.getContext("2d").drawImage(all, 0, 0, canvas.width, canvas.height);
      const blob = await new Promise(done => canvas.toBlob(done, "image/jpeg", quality));
      if (blob?.size <= 500_000) return blob;
    }
  } catch { /* Not a picture this browser knows. */ }
  return null;
}

function locate() {
  navigator.geolocation.getCurrentPosition(p => { board.to(p.coords.latitude, p.coords.longitude); said.accuracy = Math.round(p.coords.accuracy); said.at_pole = true; },
    () => { problem = ["拿不到你的位置，請直接移動地圖。", "Your position is not available. Move the map instead."]; draw(); }, { enableHighAccuracy: true, timeout: 15000 });
}

function tick() {
  const svg = document.createElementNS("http://www.w3.org/2000/svg", "svg"), line = document.createElementNS("http://www.w3.org/2000/svg", "path");
  svg.setAttribute("viewBox", "0 0 64 64"); svg.setAttribute("aria-hidden", "true"); line.setAttribute("d", "M18 33l10 10 19-21"); svg.append(line);
  return svg;
}

async function send() {
  const { type } = said, missing = type === "missing", placed = missing || type === "position";
  problem = placed && !board.near() ? ["請把地圖放大，對準桿子的位置。", "Zoom in and put the cross on the pole."]
    : (missing || type === "kind") && !said.sorts.length ? ["請選拍什麼。", "Choose what it watches."]
    : (missing || type === "kind") && said.sorts.some(k => !SORTS[k].some(i => said.items.includes(i))) ? ["請選下面的項目。", "Choose from the list below it."]
    : type === "direction" && said.way === null ? ["請在地圖上畫出車子開的方向。", "Draw on the map which way the cars go."]
    : type === "limit" && !said.limit ? ["請選速限。", "Choose the limit."]
    : said.limit_slow && !(said.limit >= said.limit_slow) ? ["慢車道速限不能比快車道高，兩個都要選。", "Choose both limits. The slow lane cannot have the higher one."]
    : said.contact.trim() && !/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(said.contact.trim()) ? ["Email 好像打錯了。", "This email address does not look right."] : null;
  if (problem) return draw();
  busy = true; draw();
  const place = document.getElementById("human"), token = await human(place, t("zh-tw", "en"), on => place.classList.toggle("on", on));
  if (!token) { busy = false; problem = ["沒有通過機器人檢查，請再按一次。如果一直不行，請關掉擋廣告的功能或換一個瀏覽器。", "The bot check did not go through. Try again, and if it keeps failing turn off your ad blocker or use another browser."]; return draw(); }
  try {
    const form = new FormData();
    form.append("report", JSON.stringify({
      token, id, contact: said.contact, point: point?.id ?? null, type, to: ways(), items: said.items, limit: said.limit, limit_slow: said.limit_slow, lane: said.lane || null, note: said.note, accuracy: said.accuracy, at_pole: said.at_pole,
      lat: placed ? said.lat : null, lng: placed ? said.lng : null, app: "web", seen: new Date(Date.now() + 8 * 3600e3).toISOString().slice(0, 10),
    }));
    for (const p of said.photos) form.append("photo", p.blob, "photo.jpg");
    const answer = await fetch("v1/reports", { method: "POST", body: form });
    const back = await answer.json();
    if (answer.ok) { sent = true; scrollTo(0, 0); } else problem = [back.message, `Not accepted (${back.error})`];
  } catch { problem = ["沒有送出，請檢查網路再按一次。", "Not sent. Check the connection and try again."]; }
  busy = false; draw();
}

async function takeBack() {
  try {
    const answer = await fetch(`v1/reports/${id}`, { method: "DELETE" });
    if (answer.ok) { sent = false; problem = null; id = crypto.randomUUID(); } else problem = ["已經處理過，不能撤回。", "It has been dealt with and cannot be taken back."];
  } catch { problem = ["連不上，請再試一次。", "No connection. Try again."]; }
  draw();
}

draw();
