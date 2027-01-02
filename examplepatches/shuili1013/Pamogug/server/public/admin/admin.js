import { LEVELS, TYPES, SORTS, itemName, KINDS, LANES, el, limits, heading, things, map, dot, way, wind, bearing } from "/report/words.js";
import { calm, fade } from "/report/motion.js";

const $ = id => document.getElementById(id);
const STATES = { pending: "待審", approved: "已核准", rejected: "已退回", published: "已發布" }, ON_THE_WAY = "taps", ACTS = { approve: "核准", reject: "退回", undo: "復原" };
const REASONS = ["看不出是哪一支", "內容不完整", "和現場不符", "已經有了"], NEW = "#d45e00", OLD = "#8430ce", OTHER = "#7a8784", SPOT = "#0a84c6";
let state = "pending", groups = [], chosen = null, chart = null, marks = null, told = null, fading = 0;

async function ask(path, body) {
  const answer = await fetch(`/admin/api/${path}`, body && { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) });
  const back = await answer.json();
  if (!answer.ok) throw new Error(back.message);
  return back;
}

/** Says it at the bottom for a while, with a way back if there is one. */
function tell(text, bad, back) {
  clearTimeout(fading);
  $("toast").className = `toast on${bad ? " wrong" : ""}`;
  $("toast").replaceChildren(text, back ? el("button", { type: "button", onclick: () => { $("toast").classList.remove("on"); back().catch(wrong); } }, "復原") : "");
  fading = setTimeout(() => $("toast").classList.remove("on"), bad || back ? 8000 : 4000);
}
const wrong = e => tell(e instanceof TypeError ? "連不上，請檢查網路再試一次。" : e.message, true);

const day = date => { const days = Math.round((Date.parse(new Date(Date.now() + 8 * 3600e3).toISOString().slice(0, 10)) - Date.parse(date)) / 864e5); return days <= 0 ? "今天" : days === 1 ? "昨天" : days < 7 ? `${days} 天前` : date; };
const limit = p => p?.limit ? limits(p, 0) : "不明", winds = to => to?.length ? `往${to.map(d => wind(d)[0]).join("、")}` : "不明";

/** What would change, as [what, now, then]. Then alone for a point that is new. */
function changes(r, now) {
  if (r.type === "missing") return [["拍什麼", null, things(r.items, 0)], ["速限", null, limit(r)], ["方向", null, winds(r.to)]];
  if (r.type === "limit") return [["速限", limit(now), limit(r)]];
  if (r.type === "direction") return [["方向", winds(now?.dir?.to), winds(r.to)]];
  if (r.type === "kind") return [["拍什麼", things(now?.items, 0) || "不明", things(r.items, 0)]];
  if (r.type === "position") return [["位置", null, now ? `移動 ${Math.round(L.latLng(now).distanceTo(r))} 公尺` : "新的位置"]];
  return [];
}
/** What the reviewer made of it, all that differs. */
function edits(p, now) {
  const rows = [["地址", now?.address, p.address], ["拍什麼", now && things(now.items, 0), things(p.items, 0)], ["速限", now && limit(now), limit(p)], ["方向", now && winds(now.dir?.to), winds(p.to)], ["平面或高架", now && (LEVELS[now.level] ?? "不明"), LEVELS[p.level] ?? "不明"]].filter(([, a, b]) => a !== b).map(([what, a, b]) => [what, a ?? null, b]);
  const far = now ? Math.round(L.latLng(now).distanceTo(p)) : 0;
  return [...rows, ...far ? [["位置", null, `移動 ${far} 公尺`]] : [], ...p.gone ? [["狀態", null, "已經拆除"]] : []];
}
/** The point as it would be if the report is right. */
function start(r, now) {
  const p = { address: now?.address ?? "", items: now?.items ?? [], limit: now?.limit, limit_slow: now?.limit_slow, lane: now?.lane, to: now?.dir?.to ?? [], lat: now?.lat, lng: now?.lng, level: now?.level, gone: r.type === "gone" }, all = r.type === "missing";
  if (all || r.type === "limit") Object.assign(p, { limit: r.limit, limit_slow: r.limit_slow, lane: r.lane });
  if (all || r.type === "kind") p.items = r.items;
  if (all || r.type === "direction") p.to = r.to;
  if (all || r.type === "position") Object.assign(p, { lat: r.lat, lng: r.lng });
  return p;
}
const brief = (r, now) => ({ ok: "資料正確", gone: "已經拆除", missing: ["少一支", things(r.items, 0), r.limit && limit(r)].filter(Boolean).join(" · ") })[r.type] ?? changes(r, now).map(([what, a, b]) => a === null ? b : `${what} ${a} → ${b}`).join("");

/** Reports of one point that say the same are looked at once. */
function together(reports) {
  const found = new Map();
  for (const r of reports) {
    const key = r.point ? JSON.stringify([r.point, r.type, r.to, r.limit, r.limit_slow, r.lane, r.items, r.lat, r.lng]) : r.id;
    if (!found.has(key)) found.set(key, { key, rows: [], place: r.point ?? r.id });
    found.get(key).rows.push(r);
  }
  // Those of one point below each other, in the order in which the first of them came.
  const places = [...new Set([...found.values()].map(g => g.place))];
  return [...found.values()].sort((a, b) => places.indexOf(a.place) - places.indexOf(b.place));
}

/** The states of what people wrote, and apart from them what was pressed inside of Google Maps. */
function tabs(counts) {
  $("tabs").replaceChildren(...Object.entries({ ...STATES, [ON_THE_WAY]: "行車中回報" }).map(([key, word]) => el("button", { type: "button", class: key === ON_THE_WAY && "apart", "aria-current": key === state && "true", onclick: () => { state = key; $("desk").classList.remove("open"); list().catch(wrong); } }, word, el("span", {}, `${counts[key] ?? 0}`))));
}

async function list(next = 0) {
  if (state === ON_THE_WAY) return ways();
  const back = await ask(`reports?status=${state}`);
  groups = together(back.reports);
  if (state === ON_THE_WAY) return;
  tabs(back.counts);
  chosen = groups[next] ?? groups.at(-1) ?? null;
  names();
  if (chosen) return show();
  $("desk").classList.add("empty"); $("desk").classList.remove("open"); $("acts").replaceChildren(); $("facts").replaceChildren();
  $("list").replaceChildren(el("p", { class: "quiet none" }, state === "pending" ? "都看完了，沒有待審的回報。" : `沒有${STATES[state]}的回報。`));
}

function names() {
  let place = null;
  fade($("list"), () => $("list").replaceChildren(...groups.map(g => {
    const [r] = g.rows, same = g.place === place, note = g.rows.find(x => x.note)?.note; place = g.place;
    return el("button", { type: "button", "data-k": g.key, class: same && "same", "aria-current": g === chosen && "true", onclick: e => { chosen = g; for (const b of $("list").children) b.toggleAttribute("aria-current", b === e.currentTarget); $("desk").classList.add("open"); show().catch(wrong); } },
      el("b", {}, brief(r, r.now), g.rows.length > 1 && el("span", { class: "many" }, `${g.rows.length} 筆`)),
      !same && el("span", {}, r.now?.address ?? "新的點"),
      note && el("span", { class: "said" }, note),
      g.rows.some(x => x.photos || x.contact) && el("span", {}, [g.rows.some(x => x.photos) && "有照片", g.rows.some(x => x.contact) && "有 Email"].filter(Boolean).join(" · ")),
      el("small", {}, day(r.received)));
  })));
}

async function show() {
  const mine = chosen, ids = mine.rows.map(r => r.id), { report, status, point, near, same, reviews } = await ask(`reports/${ids[0]}`);
  if (mine !== chosen) return;
  // What was approved is what it was changed to.
  const edited = reviews.findLast(v => v.action === "approve")?.changed, r = edited && status !== "pending" ? { ...report, ...edited } : report;
  if (r !== report && point && point.lat === r.lat && point.lng === r.lng) r.lat = r.lng = null;
  const at = r.lat != null ? r : point, metres = p => Math.round(L.latLng(p).distanceTo([at.lat, at.lng]));
  const rows = r === report ? changes(r, point) : edits({ ...r, lat: at.lat, lng: at.lng }, point), known = rows.map(c => c[0]), others = same.filter(s => !ids.includes(s.id)), close = at ? near.map(p => ({ ...p, metres: metres(p) })).sort((a, b) => a.metres - b.metres) : [];
  const osm = p => el("a", { href: `https://www.openstreetmap.org/?mlat=${p.lat}&mlon=${p.lng}#map=19/${p.lat}/${p.lng}`, target: "_blank", rel: "noreferrer" }, `${(+p.lat).toFixed(6)}, ${(+p.lng).toFixed(6)}`);
  const fact = (what, ...is) => el("div", {}, el("dt", {}, what), el("dd", {}, ...is));

  $("facts").replaceChildren(...[
    el("button", { class: "back", type: "button", onclick: () => $("desk").classList.remove("open") }, "回到清單"),
    el("div", { class: "title" }, el("p", {}, TYPES[r.type][0], mine.rows.length > 1 && el("span", { class: "many" }, `${mine.rows.length} 筆一樣`)), el("h1", {}, point?.address ?? "新的點")),
    rows.length > 0 ? el("dl", { class: "change" }, rows.map(([what, a, b]) => fact(what, a !== null && [el("s", {}, a), el("i", { "aria-label": "改成" }, "→")], el("strong", {}, b))))
      : el("p", { class: "change alone" }, r.type === "gone" ? "這一支已經不在了" : "現在的資料沒有錯"),
    ...mine.rows.filter(x => x.note).map(x => el("blockquote", {}, x.note)),
    mine.rows.some(x => x.photos) && el("div", { class: "shots" }, mine.rows.flatMap(x => Array.from({ length: x.photos }, (_, i) => el("a", { href: `/admin/api/reports/${x.id}/photos/${i}`, target: "_blank" }, el("img", { src: `/admin/api/reports/${x.id}/photos/${i}`, alt: `照片 ${i + 1}` }))))),
    close[0]?.metres <= 100 && r.type === "missing" && el("p", { class: "careful" }, `${close[0].metres} 公尺外已經有一支${KINDS[close[0].kind]?.[0]}，先看看是不是同一支。`),
    el("dl", { class: "plainly" },
      point && [fact("種類", KINDS[point.kind]?.[0] ?? point.kind), !known.includes("拍什麼") && fact("拍什麼", things(point.items, 0) || "不明"), !known.includes("速限") && fact("速限", limit(point)), !known.includes("方向") && fact("方向", winds(point.dir?.to)), LEVELS[point.level] && !known.includes("平面或高架") && fact("平面或高架", LEVELS[point.level])],
      at && fact("位置", osm(at), r.lat != null && (r.at_pole ? el("span", {}, `人在桿子旁${r.accuracy != null ? `，誤差約 ${r.accuracy} 公尺` : ""}`) : el("span", {}, "在地圖上指的"))),
      fact("看到", day(report.seen)), fact("來自", report.app === "web" ? "網頁" : `App ${report.app}`), report.point && fact("編號", report.point),
      mine.rows.some(x => x.contact) && fact("Email", [...new Set(mine.rows.map(x => x.contact).filter(Boolean))].map(m => el("a", { href: `mailto:${encodeURIComponent(m).replace("%40", "@")}?subject=${encodeURIComponent("Pamogug 回報")}` }, m)))),
    close.length > 0 && el("details", { open: r.type === "missing" }, el("summary", {}, `附近還有 ${close.length} 支`), el("ul", {}, close.map(p => el("li", {}, el("button", { type: "button", onclick: () => { chart.panTo([p.lat, p.lng]); p.mark.openTooltip(); } }, el("b", {}, `${p.metres} 公尺 · ${KINDS[p.kind]?.[0]}`), el("span", {}, p.address), el("small", {}, `速限${p.limit ? " " : ""}${limit(p)} · ${p.dir?.to?.length ? winds(p.dir.to) : "方向不明"}`)))))),
    others.length > 0 && el("details", {}, el("summary", {}, `這一支還有 ${others.length} 筆回報`), el("ul", {}, others.map(s => el("li", {}, el("b", {}, brief(s, point)), s.note && el("span", {}, s.note), el("small", {}, `${STATES[s.status]} · ${day(s.received)}`))))),
    reviews.length > 0 && el("details", {}, el("summary", {}, "審核紀錄"), el("ul", {}, reviews.map(v => el("li", {}, el("b", {}, ACTS[v.action], v.changed && "（改過）"), v.reason && el("span", {}, v.reason), el("small", {}, new Date(v.at).toLocaleString("zh-TW", { timeZone: "Asia/Taipei", dateStyle: "short", timeStyle: "short" })))))),
  ].flat().filter(Boolean));
  $("facts").scrollTop = 0;
  $("desk").classList.remove("empty");
  buttons(mine, edited?.address !== undefined ? edited : start(report, point), status);
  if (at) draw(r, point, close);
  street(at, r.to[0] ?? point?.dir?.to?.[0] ?? 0);
}

/**
 * What Google has photographed there, looking the way the cars go. Only to look at: no position is taken from it. It does not
 * tell where one walks to, so the mark on the map is where it was opened, by a press on the map.
 */
let seen = "", home = null, spot = null, editing = null;
function street(at, to) {
  const key = at ? `${at.lat},${at.lng}/${to}` : "";
  // Another report of the same place leaves it as it is.
  if (at && key === seen) return;
  seen = key; home = at && { lat: at.lat, lng: at.lng, to };
  spot?.remove(); spot = null;
  $("street").replaceChildren(...at ? [view(home), again()] : [el("p", { class: "quiet none" }, "沒有座標，看不到街景。")]);
}
const view = p => el("iframe", { title: "Google 街景", allowfullscreen: true, referrerpolicy: "no-referrer", src: `https://www.google.com/maps?layer=c&cbll=${p.lat},${p.lng}&cbp=11,${home.to},0,0,0&hl=zh-TW&output=svembed` });
function walk({ latlng }) {
  editing?.place(latlng);
  if (!home) return;
  // While a point is edited its pin is there already.
  if (editing) { spot?.remove(); spot = null; } else {
    spot ??= dot(latlng.lat, latlng.lng, SPOT).bindTooltip("街景在這裡打開");
    spot.setLatLng(latlng).addTo(chart).bringToFront();
  }
  $("street").replaceChildren(view({ lat: latlng.lat.toFixed(6), lng: latlng.lng.toFixed(6) }), again());
}
function back() {
  spot?.remove(); spot = null;
  $("street").replaceChildren(view(home), again());
}
const again = () => el("button", { type: "button", onclick: back }, "回到回報的位置");

/** One map for all of them, so that it only has to move. */
function draw(r, point, close) {
  const at = r.lat != null ? r : point, fresh = !chart;
  chart ??= map("map", at.lat, at.lng, 18);
  if (fresh) chart.on("click", walk);
  marks ??= L.layerGroup().addTo(chart);
  // What was reported goes away while the point is edited.
  told ??= L.layerGroup().addTo(chart);
  marks.clearLayers(); told.clearLayers();
  chart.invalidateSize({ pan: false });
  const look = r.lat != null && point ? L.latLngBounds([[r.lat, r.lng], [point.lat, point.lng]]).pad(.6) : null, far = !fresh && chart.getCenter().distanceTo([at.lat, at.lng]) > 1500;
  const move = { animate: !fresh && !far && !calm.matches };
  if (look) chart.fitBounds(look, { maxZoom: 18, ...move }); else chart.setView([at.lat, at.lng], 18, move);
  for (const p of close) p.mark = dot(p.lat, p.lng, OTHER, 7).bindTooltip(p.address).addTo(marks);
  // Where only the way is wrong both arrows start at the same place.
  for (const d of point?.dir?.to ?? []) way(point.lat, point.lng, d, OLD).addTo(marks);
  if (point && r.lat != null) L.polyline([point, r], { color: NEW, weight: 3, dashArray: "2 8", lineCap: "round" }).addTo(told);
  for (const d of r.to) way(at.lat, at.lng, d, NEW).addTo(told);
  if (point) dot(point.lat, point.lng, OLD).addTo(marks);
  if (r.lat != null) dot(r.lat, r.lng, NEW).addTo(told);
  $("legend").replaceChildren(...[[r.lat != null || r.to.length, NEW, "回報的"], [point, OLD, "現在的"], [close.length, OTHER, "附近的"]].filter(l => l[0]).map(([, colour, word]) => el("span", { style: `--dot:${colour}` }, word)), el("em", {}, "點地圖，街景就跳到那裡"));
}

const TAKES = { speed: "測速", red: "闖紅燈", both: "測速和闖紅燈" };
/** What the presses inside of Google Maps come to. All that is ticked is applied at once. */
async function ways() {
  const [{ suggestions: all, digest }, { counts }] = await Promise.all([ask("taps"), ask("reports?status=pending")]);
  if (state !== ON_THE_WAY) return;
  tabs(counts); chosen = null; editing?.stop();
  const ticked = new Set(all.filter(s => s.facts.sure).map(s => s.n));
  const act = (path, body, after) => async e => { const all = [...$("acts").querySelectorAll("button"), e.currentTarget]; for (const b of all) b.disabled = true; try { await ask(`taps/${path}`, body); await list(); after?.(); } catch (x) { for (const b of all) b.disabled = false; wrong(x); } };
  const anew = () => el("button", { type: "button", class: "link", onclick: act("digest", {}, () => tell("整理好了")) }, "現在整理");
  const told = el("section", { class: "told" }, digest ? [digest.words && el("p", {}, digest.words), el("small", {}, `${day(digest.day)}整理，共 ${digest.facts.taps} 次，其中 ${digest.facts.still} 次說還在。`, digest.words && "上面的文字是 AI 寫的，次數是程式算的。")] : el("p", { class: "quiet" }, "還沒有整理過。每兩天會自動整理一次。"), anew());
  if (!all.length) {
    $("desk").classList.add("empty"); $("desk").classList.remove("open"); $("acts").replaceChildren(); $("facts").replaceChildren();
    return $("list").replaceChildren(told, el("p", { class: "quiet none" }, "沒有要決定的。"));
  }
  const name = s => s.what === "gone" ? "可能已拆除" : "少一支", times = ({ what, facts: f }) => `${f.yes} 次${what === "gone" ? "說不在了" : "回報"}${f.no ? `，${f.no} 次說還在` : ""}，分布 ${f.days} 天`;
  function decide() {
    const apply = [...ticked], drop = all.map(s => s.n).filter(n => !ticked.has(n));
    $("acts").replaceChildren(...[
      drop.length > 0 && el("button", { type: "button", class: "plain", onclick: act("decide", { digest: digest.n, drop }, () => tell(`丟掉了 ${drop.length} 個`, false, async () => { await ask("taps/undo", { undo: drop }); await list(); })) }, `丟掉沒勾的 ${drop.length} 個`),
      el("button", { type: "button", class: "main", disabled: !apply.length, onclick: act("decide", { digest: digest.n, apply }, () => tell(`套用了 ${apply.length} 個`, false, async () => { await ask("taps/undo", { undo: apply }); await list(); })) }, `套用勾選的 ${apply.length} 個`)].filter(Boolean));
  }
  function pick(s) {
    for (const row of $("list").children) row.querySelector("button")?.toggleAttribute("aria-current", row.dataset.n === `${s.n}`);
    const f = s.facts, at = s.now ?? f, fact = (what, is) => el("div", {}, el("dt", {}, what), el("dd", {}, is));
    const close = s.near.map(p => ({ ...p, metres: Math.round(L.latLng(p).distanceTo([at.lat, at.lng])) })).sort((a, b) => a.metres - b.metres);
    $("facts").replaceChildren(...[
      el("button", { class: "back", type: "button", onclick: () => $("desk").classList.remove("open") }, "回到清單"),
      el("div", { class: "title" }, el("p", {}, name(s)), el("h1", {}, s.now?.address ?? "新的點")),
      el("p", { class: "change alone" }, s.what === "gone" ? "套用後標成「可能已拆除」" : "套用後加進資料，標成「網友回報」"),
      f.mixed && el("p", { class: "careful" }, "有人說不在了，也有人說還在。"),
      close[0] && el("p", { class: "careful" }, `${close[0].metres} 公尺外已經有一支${KINDS[close[0].kind]?.[0]}，先看看是不是同一支。`),
      el("dl", { class: "plainly" }, fact(s.what === "gone" ? "說不在了" : "回報", `${f.yes} 次，分布 ${f.days} 天`), s.what === "gone" && fact("說還在", `${f.no} 次`), fact("最近", day(f.last)),
        f.kinds && fact("拍什麼", Object.entries(f.kinds).map(([k, n]) => `${TAKES[k]} ${n} 次`).join("、")), f.heading != null && fact("方向", winds([f.heading])), s.now && fact("種類", KINDS[s.now.kind]?.[0] ?? s.now.kind), s.now && fact("速限", limit(s.now)), s.point && fact("編號", s.point)),
    ].filter(Boolean));
    $("facts").scrollTop = 0; $("desk").classList.remove("empty");
    draw(s.now ? { lat: null, lng: null, to: [] } : { ...f, to: [f.heading] }, s.now, close);
    street(at, s.now?.dir?.to?.[0] ?? f.heading ?? 0);
  }
  $("list").replaceChildren(told, ...all.map(s => el("div", { class: "tap", "data-n": s.n },
    el("label", {}, el("input", { type: "checkbox", checked: ticked.has(s.n), "aria-label": `套用：${s.now?.address ?? "新的點"}`, onchange: e => { if (e.currentTarget.checked) ticked.add(s.n); else ticked.delete(s.n); decide(); } })),
    el("button", { type: "button", onclick: () => { $("desk").classList.add("open"); pick(s); } }, el("b", {}, name(s)), el("span", {}, s.now?.address ?? "新的點"), el("span", {}, times(s)), s.facts.mixed && el("span", { class: "said" }, "說法不一"), el("small", {}, day(s.facts.last))))));
  decide(); $("desk").classList.remove("empty"); pick(all[0]);
}

/** Approve, change or send back, always at the same place. */
function buttons(mine, now, status) {
  editing?.stop();
  const many = mine.rows.length > 1 ? ` ${mine.rows.length} 筆` : "", put = (...parts) => $("acts").replaceChildren(...parts.flat().filter(Boolean));
  const button = (word, look, press) => el("button", { type: "button", class: look, onclick: press }, word);
  const act = (action, body = {}) => async () => {
    const all = [...$("acts").querySelectorAll("button")], ids = mine.rows.map(x => x.id), at = groups.indexOf(mine);
    for (const b of all) b.disabled = true;
    try { for (const id of ids) await ask(`reports/${id}/${action}`, body); }
    catch (e) { for (const b of all) b.disabled = false; return wrong(e); }
    await leave(at);
    tell(`${ACTS[action]}了${many || "這一筆"}`, false, action !== "undo" && (async () => { for (const id of ids) await ask(`reports/${id}/undo`, {}); await list(state === "pending" ? at : 0); }));
    await list(at).catch(wrong);
  };
  const first = () => { editing?.stop(); put(button("退回", "plain", back), button("修改", "plain", change), button(`核准${many}`, "main", act("approve"))); chart?.invalidateSize({ pan: false }); };
  function back() {
    const why = el("input", { type: "text", maxlength: 200, placeholder: "其他原因", "aria-label": "退回的原因", oninput: () => { send.disabled = !why.value.trim(); for (const c of quick.querySelectorAll("input")) c.checked = c.value === why.value; } });
    const quick = el("div", { class: "chips" }, REASONS.map(word => el("label", {}, el("input", { type: "radio", name: "why", value: word, onchange: () => { why.value = word; send.disabled = false; } }), el("span", {}, word))));
    const send = button(`退回${many}`, "main", () => act("reject", { reason: why.value })());
    send.disabled = true;
    put(el("div", { class: "more" }, el("h2", {}, "為什麼退回？"), quick, why), button("取消", "plain", first), send);
    quick.querySelector("input").focus();
  }
  function change() {
    editing?.stop();
    const { inside, pin, put: place, read, show, hide } = form(now);
    editing = { place, stop() { hide(); told?.addTo(chart); editing = null; } };
    if (chart) { told?.remove(); show(); }
    put(el("div", { class: "more" }, el("h2", {}, "改成對的再核准"), inside), button("取消", "plain", first), button(`用改過的核准${many}`, "main", () => act("approve", { changed: read() })()));
    // On a phone the map has another height now.
    chart?.invalidateSize({ pan: false }); if (pin) chart?.panTo(pin.getLatLng(), { animate: false });
  }
  if (status === "pending") first(); else put(status !== "published" && button("放回待審", "plain", act("undo")));
}

/** The line that is done fades before the list is written anew. */
async function leave(at) {
  const line = $("list").children[at];
  if (!line || calm.matches) return;
  await line.animate({ opacity: 0 }, { duration: 120, fill: "forwards" }).finished.catch(() => {});
}

/** All of the point, as it is with what the report says put in. */
function form(p) {
  const box = {}, field = (name, word, value) => el("label", {}, word, box[name] = el("input", { type: "text", inputmode: "decimal", value: value ?? "" }));
  const only = keys => Object.fromEntries(keys.map(k => [k, [itemName(k, 0)]]));
  const ticks = (name, words, now) => el("div", { class: "chips" }, Object.entries(words).map(([k, w]) => el("label", {}, el("input", { type: "checkbox", name, value: k, checked: now.includes(k) }), el("span", {}, w[0]))));
  let to = [...p.to];
  const says = el("p", {}), both = el("input", { type: "checkbox", checked: to.length > 1, onchange: () => turn(to[0] ?? 0) });
  const none = el("button", { type: "button", class: "link", onclick: () => { to = []; both.checked = false; arrow(); } }, "方向不明");
  const gone = el("input", { type: "checkbox", checked: p.gone });
  const inside = el("div", { class: "change-form" },
    el("label", {}, "地址或路名", box.address = el("input", { type: "text", maxlength: 200, value: p.address })),
    Object.entries(SORTS).map(([k, items]) => [el("h3", {}, KINDS[k][0]), ticks("items", only(items), p.items)]).flat(),
    el("h3", {}, "速限"), el("div", { class: "row" }, field("limit", "速限", p.limit), field("limit_slow", "慢車道速限", p.limit_slow), el("label", {}, "車道", box.lane = el("select", {}, el("option", { value: "" }, "都拍"), Object.entries(LANES).map(([k, w]) => el("option", { value: k, selected: p.lane === k }, w[0]))))),
    el("h3", {}, "車子往哪裡開"), el("p", { class: "quiet" }, "拖地圖上箭頭前面的圓點。"), says, el("label", { class: "tick" }, both, "對向的車也拍"),
    el("div", { class: "row" }, el("label", {}, "角度（北 0、東 90）", box.angle = el("input", { type: "text", inputmode: "numeric", onchange: () => { const d = Number(box.angle.value); if (box.angle.value.trim() && Number.isFinite(d)) turn(d); else arrow(); } })), none),
    el("h3", {}, "位置"), el("p", { class: "quiet" }, "點地圖，或拖曳橘色的點。"), el("div", { class: "row" }, field("lat", "緯度", p.lat), field("lng", "經度", p.lng)),
    el("label", {}, "平面或高架", box.level = el("select", {}, el("option", { value: "unknown" }, "不明"), Object.entries(LEVELS).map(([k, w]) => el("option", { value: k, selected: p.level === k }, w)))),
    el("label", { class: "tick" }, gone, "這一支已經拆除"));
  const pin = p.lat == null ? null : L.marker([p.lat, p.lng], { draggable: true, keyboard: false, zIndexOffset: 1000, icon: L.divIcon({ className: "pin", iconSize: [30, 30] }) });
  const put = ({ lat, lng }) => { box.lat.value = (+lat).toFixed(6); box.lng.value = (+lng).toFixed(6); pin?.setLatLng([lat, lng]); arrow(); };
  // The arrow starts at the pin and is turned by its tip, which keeps the same distance on the screen.
  const FAR = 84, tip = pin && L.marker(pin.getLatLng(), { draggable: true, keyboard: false, zIndexOffset: 1100, icon: L.divIcon({ className: "tip", iconSize: [26, 26] }) });
  let shown = [];
  function turn(d) { d = (Math.round(d) % 360 + 360) % 360; to = both.checked ? [d, (d + 180) % 360] : [d]; arrow(); }
  function arrow(held = false) {
    says.textContent = to.length ? `${winds(to)}${to.length === 1 ? `（${to[0]}°）` : ""}` : "不明";
    box.angle.value = to[0] ?? "";
    if (!pin || !chart?.hasLayer(pin)) return;
    for (const s of shown) s.remove();
    const at = pin.getLatLng(), first = to[0] ?? 0;
    shown = (to.length ? to : [0]).map(d => way(at.lat, at.lng, d, to.length ? NEW : OTHER, false).addTo(chart));
    if (!held) tip.setLatLng(chart.layerPointToLatLng(chart.latLngToLayerPoint(at).add([Math.sin(first * Math.PI / 180) * FAR, -Math.cos(first * Math.PI / 180) * FAR])));
  }
  tip?.on("drag", () => { const by = chart.latLngToLayerPoint(tip.getLatLng()).subtract(chart.latLngToLayerPoint(pin.getLatLng())); if (by.x || by.y) { const d = bearing(by.x, by.y); to = both.checked ? [d, (d + 180) % 360] : [d]; arrow(true); } });
  tip?.on("dragend", () => arrow());
  const again = () => arrow();
  const show = () => { if (!pin) return arrow(); pin.addTo(chart); tip.addTo(chart); chart.on("zoomend", again); arrow(); };
  const hide = () => { for (const s of [...shown, pin, tip]) s?.remove(); shown = []; chart?.off("zoomend", again); };
  pin?.on("drag", () => arrow());
  pin?.on("dragend", () => { const at = pin.getLatLng(); put(at); walk({ latlng: at }); });
  // Typed in, the pin goes there as well.
  for (const b of [box.lat, box.lng]) b.addEventListener("change", () => { const at = [+box.lat.value, +box.lng.value]; if (at.every(Number.isFinite) && at[0] && at[1]) { pin?.setLatLng(at); arrow(); chart?.panTo(at); } });
  return { inside, pin, put, show, hide, read() {
    const number = v => v.trim() === "" ? null : Number.isNaN(Number(v)) ? v : Number(v), all = { address: box.address.value.trim(), lane: box.lane.value || null, level: box.level.value, to, gone: gone.checked };
    for (const k of ["limit", "limit_slow", "lat", "lng"]) all[k] = number(box[k].value);
    all.items = [...inside.querySelectorAll("[name=items]:checked")].map(b => b.value);
    return all;
  } };
}

list().catch(wrong);
