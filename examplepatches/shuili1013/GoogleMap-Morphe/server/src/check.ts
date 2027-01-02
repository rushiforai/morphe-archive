/** What a report may say. The words are those of patch/tools/camera_points/FORMAT.md. */
export const TYPES = ["ok", "position", "limit", "direction", "kind", "gone", "missing"] as const;
export const ITEMS = ["speed", "average", "red", "pedestrian", "wrongway", "lane", "turn", "ban", "box", "sidewalk", "belt", "junction"] as const;

export type Report = {
  id: string; point: string | null; type: (typeof TYPES)[number];
  lat: number | null; lng: number | null; accuracy: number | null; at_pole: boolean;
  to: number[]; limit: number | null; limit_slow: number | null; lane: "fast" | "slow" | null; items: string[];
  seen: string; note: string; data: string | null; app: string;
};

export class Wrong extends Error {
  readonly code: string;
  constructor(code: string, message: string) { super(message); this.code = code; }
}

export const MAX_BODY = 8192;
const UUID = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/;
const POINT = /^(tw|c)-[0-9a-z]{4,12}$/;
const DAY = /^\d{4}-\d\d-\d\d$/;

export const today = (now = Date.now()) => new Date(now + 8 * 3600_000).toISOString().slice(0, 10);

/** All of a point as the reviewer wants it, whatever the report was about. */
export type Whole = Pick<Report, "lat" | "lng" | "to" | "limit" | "limit_slow" | "lane" | "items"> & { address: string; level: "surface" | "elevated" | "unknown"; gone: boolean };

export function whole(raw: unknown, report: Report, now = Date.now()): Whole {
  const r = (typeof raw === "object" && raw !== null ? raw : {}) as Record<string, unknown>;
  // One that is missing is the one that is asked for everything.
  const { lat, lng, to, limit, limit_slow, lane, items, note: address } = check({ ...r, id: report.id, type: "missing", seen: report.seen, note: r.address }, now);
  if (!address) throw new Wrong("address", "要填地址或路名");
  const level = r.level ?? "unknown";
  if (level !== "surface" && level !== "elevated" && level !== "unknown") throw new Wrong("level", "要選平面、高架或不明");
  return { items, limit, limit_slow, lane, to, lat, lng, address, level, gone: r.gone === true };
}

/** An address to write back to, or null. It is kept apart from the report, which becomes public. */
export function contact(raw: unknown): string | null {
  const said = typeof raw === "string" ? raw.trim() : "";
  if (!said) return null;
  if (said.length > 120 || !/^[^\s@<>"',;:()\u0000-\u001f\u200b-\u200f\u202a-\u202e]+@[^\s@<>"',;:()\u0000-\u001f\u200b-\u200f\u202a-\u202e]+\.[a-z0-9-]{2,}$/i.test(said)) throw new Wrong("contact", "Email 格式不對");
  return said;
}

/** Only what is known gets through, and only where it matters: no place is kept of somebody who corrects a limit. */
export function check(raw: unknown, now = Date.now()): Report {
  if (typeof raw !== "object" || raw === null || Array.isArray(raw)) throw new Wrong("form", "內容不是一筆回報");
  const r = raw as Record<string, unknown>;
  const fail = (code: string, message: string): never => { throw new Wrong(code, message); };
  const text = (name: string, most: number) => {
    const v = r[name] ?? "";
    // Control characters and those that turn the direction of the text have no place in a note.
    return typeof v === "string" ? v.replace(/[\u0000-\u0009\u000b-\u001f\u007f\u200b-\u200f\u202a-\u202e\u2066-\u2069]/g, "").trim().slice(0, most) : fail(name, `${name} 格式不對`);
  };
  const number = (name: string, low: number, high: number) => {
    const v = r[name] ?? null;
    if (v === null) return null;
    return typeof v === "number" && Number.isFinite(v) && v >= low && v <= high ? v : fail(name, `${name} 超出範圍`);
  };
  const speed = (name: string) => {
    const v = number(name, 10, 120);
    return v === null || v % 5 === 0 ? v : fail(name, "速限要是 5 的倍數");
  };

  const id = typeof r.id === "string" && UUID.test(r.id) ? r.id : fail("id", "編號格式不對");
  const type = TYPES.find(t => t === r.type) ?? fail("type", "沒有這種回報");
  const point = type === "missing" ? null : typeof r.point === "string" && POINT.test(r.point) ? r.point : fail("point", "要說明是哪一個執法點");

  const placed = type === "missing" || type === "position";
  const lat = placed ? number("lat", 21.5, 26.6) : null, lng = placed ? number("lng", 118, 122.6) : null;
  if (placed && (lat === null || lng === null)) fail("place", "要有位置");

  const to = r.to ?? [];
  if (!Array.isArray(to) || to.length > 2 || !to.every(d => Number.isInteger(d) && d >= 0 && d < 360) || new Set(to).size !== to.length) fail("to", "方向格式不對");
  const items = r.items ?? [];
  if (!Array.isArray(items) || !items.every(i => (ITEMS as readonly unknown[]).includes(i)) || new Set(items).size !== items.length) fail("items", "種類格式不對");
  const lane = r.lane ?? null;
  if (lane !== null && lane !== "fast" && lane !== "slow") fail("lane", "車道格式不對");
  const limit = speed("limit"), limit_slow = speed("limit_slow");
  if (limit_slow !== null && (limit === null || limit_slow > limit)) fail("limit_slow", "慢車道速限不能高於快車道");
  if (limit_slow !== null && lane !== null) fail("lane", "只拍一種車道時，速限只寫一個");
  const seen = typeof r.seen === "string" && DAY.test(r.seen) && !Number.isNaN(Date.parse(r.seen)) ? r.seen : fail("seen", "日期格式不對");
  if (seen > today(now) || seen < today(now - 366 * 86400_000)) fail("seen", "日期要在一年內");

  if (type === "limit" && limit === null) fail("limit", "要填正確的速限");
  if (type === "direction" && !(to as number[]).length) fail("to", "要填正確的方向");
  if ((type === "kind" || type === "missing") && !(items as string[]).length) fail("items", "要選拍什麼");

  const says = (...types: string[]) => types.includes(type) || type === "missing";
  return {
    id, point, type, lat: lat && +lat.toFixed(6), lng: lng && +lng.toFixed(6),
    accuracy: placed && number("accuracy", 0, 100000) !== null ? Math.round(r.accuracy as number) : null, at_pole: placed && r.at_pole === true,
    to: says("direction") ? to as number[] : [], limit: says("limit") ? limit : null, limit_slow: says("limit") ? limit_slow : null,
    lane: says("limit") ? lane as Report["lane"] : null, items: says("kind") ? items as string[] : [],
    seen, note: text("note", 200), data: text("data", 40) || null, app: text("app", 20) || "web",
  };
}
