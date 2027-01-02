export const TYPES = {
  ok: ["資料正確", "It is correct"], limit: ["速限不對", "Wrong speed limit"], direction: ["方向不對", "Wrong direction"], position: ["位置不對", "Wrong place"],
  kind: ["種類不對", "Wrong kind"], gone: ["已經拆除", "It is gone"], missing: ["這裡少一支", "One is missing here"],
};
export const ITEMS = {
  speed: ["測速", "Speed"], average: ["區間測速", "Average speed"], red: ["闖紅燈", "Red light"], pedestrian: ["未停讓行人", "Yield to pedestrians"],
  wrongway: ["逆向行駛", "Wrong way"], lane: ["未依標線行駛", "Lane markings"], turn: ["違規轉彎", "Illegal turns"], ban: ["禁行車種", "Banned vehicles"],
  box: ["未淨空路口", "Keep junction clear"], sidewalk: ["占用人行道", "Footpath"], belt: ["未繫安全帶", "Seat belts"], junction: ["路口違規", "Junction"],
};
/** The two sorts of enforcement, and what each of them can watch. */
export const SORTS = { speed: ["speed", "average"], enforcement: Object.keys(ITEMS).filter(i => !["speed", "average"].includes(i)) };
/** What an item is called below its sort. */
export const itemName = (item, n) => item === "speed" ? ["一般測速", "Spot speed"][n] : ITEMS[item][n];
export const KINDS = { speed: ["測速照相", "Speed camera"], enforcement: ["科技執法", "Technology enforcement"], zone: ["區間測速", "Average speed check"] };
export const WINDS = [["北", "North"], ["東北", "Northeast"], ["東", "East"], ["東南", "Southeast"], ["南", "South"], ["西南", "Southwest"], ["西", "West"], ["西北", "Northwest"]];
export const LANES = { fast: ["只拍快車道", "Fast lane only"], slow: ["只拍慢車道", "Slow lane only"] };

export const wind = d => WINDS[Math.round(d / 45) % 8];

/** An element: el("p", { class: "x" }, "text", child). Text is only ever text. */
export function el(name, set = {}, ...inside) {
  const e = document.createElement(name);
  for (const [k, v] of Object.entries(set)) if (k.startsWith("on")) e.addEventListener(k.slice(2), v); else if (v === true) e.setAttribute(k, ""); else if (v !== false && v != null) e.setAttribute(k, v);
  e.append(...inside.flat().filter(i => i != null && i !== false));
  return e;
}

/** What is known of a point or was reported, in the words of a person. n is 0 for Chinese and 1 for English. */
export function limits(p, n) {
  if (!p.limit) return ["不明", "Not known"][n];
  return [p.limit_slow ? [`${p.limit}／慢車道 ${p.limit_slow}`, `${p.limit}, slow lane ${p.limit_slow}`][n] : `${p.limit}`, p.lane && LANES[p.lane]?.[n]].filter(Boolean).join(["，", ", "][n]);
}
export function heading(to, both, n) {
  if (both || to?.length > 1) return ["雙向都拍", "Both ways"][n] + (to?.length ? ` (${to.map(d => wind(d)[n]).join(["、", ", "][n])})` : "");
  return to?.length ? [`拍往${wind(to[0])[0]}的車`, `Traffic heading ${wind(to[0])[1].toLowerCase()}`][n] : ["不明", "Not known"][n];
}
export const things = (items, n) => (items ?? []).map(i => ITEMS[i]?.[n] ?? i).join(["、", ", "][n]);

export function map(where, lat, lng, zoom) {
  const m = L.map(where, { zoomControl: true }).setView([lat, lng], zoom);
  L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", { maxZoom: 19, attribution: '© <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>' }).addTo(m);
  return m;
}
export const dot = (lat, lng, colour, size = 9) => L.circleMarker([lat, lng], { radius: size, color: "#fff", weight: 2, fillColor: colour, fillOpacity: 1 });

/** The way from one place on a map with north above to another, 0 is north. */
export const bearing = (dx, dy) => (Math.round(Math.atan2(dx, -dy) * 180 / Math.PI) + 360) % 360;

/** An arrow of so many pixels from x, y, as SVG. One that grows comes out of its place. */
export function arrow(x, y, degrees, length, colour, from = 0, grows = false) {
  const g = document.createElementNS("http://www.w3.org/2000/svg", "g"), inside = document.createElementNS("http://www.w3.org/2000/svg", "g");
  if (grows) inside.setAttribute("class", "grows");
  g.append(inside);
  g.setAttribute("transform", `translate(${x} ${y}) rotate(${degrees})`);
  for (const [paint, width] of [["#fff", 12], [colour, 7]]) {
    const p = document.createElementNS("http://www.w3.org/2000/svg", "path");
    for (const [k, v] of Object.entries({ d: `M0 ${-from}V${-length}M-15 ${16 - length}L0 ${-length}L15 ${16 - length}`, fill: "none", stroke: paint, "stroke-width": width, "stroke-linecap": "round", "stroke-linejoin": "round" })) p.setAttribute(k, v);
    inside.append(p);
  }
  return g;
}

/** The same on a map of the review page. */
export const LEVELS = { surface: "平面", elevated: "高架" };
export function way(lat, lng, degrees, colour, grows = true) {
  const svg = document.createElementNS("http://www.w3.org/2000/svg", "svg");
  svg.setAttribute("viewBox", "-80 -80 160 160"); svg.setAttribute("width", 160); svg.setAttribute("height", 160);
  svg.append(arrow(0, 0, degrees, 66, colour, 14, grows));
  return L.marker([lat, lng], { icon: L.divIcon({ html: svg, className: "", iconSize: [160, 160], iconAnchor: [80, 80] }), interactive: false, keyboard: false });
}
