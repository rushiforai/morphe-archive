import { today, Wrong } from "./check.ts";

/** One press inside of Google Maps: a point is still there, is gone, or one is missing here. */
export type Tap = { id: string; answer: "still" | "gone" | "new"; point: string | null; lat: number | null; lng: number | null; heading: number | null; kind: "speed" | "red" | "both" | null; day: string; app: string };

/** So many come at once at most: the answers of one trip that had no connection. */
export const MOST_AT_ONCE = 10;
/** Days that a tap counts. Nobody knows after that whether it is still true. */
export const COUNTS = 60;
/** As much as two lanes and a phone that is off by some metres. */
const NEAR = 50;
const UUID = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/, POINT = /^(tw|c)-[0-9a-z]{4,12}$/;

export function taps(raw: unknown, now = Date.now()): Tap[] {
  const all = (raw as { taps?: unknown } | null)?.taps;
  if (!Array.isArray(all) || !all.length || all.length > MOST_AT_ONCE) throw new Wrong("form", "內容格式不對");
  return all.map(r => {
    const fail = (code: string): never => { throw new Wrong(code, "內容格式不對"); };
    if (typeof r !== "object" || r === null) return fail("form");
    const number = (v: unknown, low: number, high: number) => typeof v === "number" && v >= low && v <= high ? v : fail("place");
    const id = typeof r.id === "string" && UUID.test(r.id) ? r.id as string : fail("id");
    const app = typeof r.app === "string" && /^[0-9.]{1,20}$/.test(r.app) ? r.app as string : fail("app"), day = today(now);
    if (r.answer === "still" || r.answer === "gone") return { id, answer: r.answer, point: typeof r.point === "string" && POINT.test(r.point) ? r.point : fail("point"), lat: null, lng: null, heading: null, kind: null, day, app };
    if (r.answer !== "new") return fail("answer");
    const kind = r.kind === "speed" || r.kind === "red" || r.kind === "both" ? r.kind : fail("kind");
    return { id, answer: "new", point: null, lat: +number(r.lat, 21.5, 26.6).toFixed(5), lng: +number(r.lng, 118, 122.6).toFixed(5), heading: Math.round(number(r.heading, 0, 360)) % 360, kind, day, app };
  });
}

/** The numbers behind a suggestion. "sure" is what is ticked beforehand. */
export type Facts = { yes: number; no: number; days: number; last: string; sure: boolean; mixed: boolean; lat?: number; lng?: number; heading?: number; kinds?: Record<string, number> };
export type Suggestion = { what: "gone" | "new"; point: string | null; facts: Facts; taps: string[] };

const metres = (a: { lat: number; lng: number }, b: { lat: number; lng: number }) => Math.hypot((a.lat - b.lat) * 111_320, (a.lng - b.lng) * 111_320 * Math.cos(a.lat * Math.PI / 180));
const apart = (a: number, b: number) => Math.abs((a - b + 540) % 360 - 180);
const days = (all: Tap[]) => new Set(all.map(t => t.day)).size, last = (all: Tap[]) => all.reduce((m, t) => t.day > m ? t.day : m, "");
/** Three on two days, and most of those that answered: one person on one trip never gets that far. */
const sure = (yes: Tap[], no: number) => yes.length >= 3 && days(yes) >= 2 && yes.length > 2 * no;

/** Counts. Every number that is shown comes from here and never from the AI. */
export function count(all: Tap[]): Suggestion[] {
  const points = Map.groupBy(all.filter(t => t.point), t => t.point!), found: Suggestion[] = [];
  for (const [point, some] of points) {
    const gone = some.filter(t => t.answer === "gone"), still = some.length - gone.length;
    if (gone.length) found.push({ what: "gone", point, taps: some.map(t => t.id), facts: { yes: gone.length, no: still, days: days(gone), last: last(gone), sure: sure(gone, still), mixed: gone.length > 1 && still > 0 && gone.length <= 2 * still } });
  }
  const groups: Tap[][] = [];
  for (const t of all.filter(t => t.answer === "new")) {
    const there = groups.find(g => metres(middle(g), t as Placed) <= NEAR && apart(turn(g), t.heading!) <= 45);
    if (there) there.push(t); else groups.push([t]);
  }
  for (const g of groups) found.push({
    what: "new", point: null, taps: g.map(t => t.id),
    facts: { yes: g.length, no: 0, days: days(g), last: last(g), sure: sure(g, 0), mixed: false, ...middle(g), heading: turn(g), kinds: Object.fromEntries([...Map.groupBy(g, t => t.kind!)].map(([k, v]) => [k, v.length])) },
  });
  return found.sort((a, b) => +b.facts.sure - +a.facts.sure || b.facts.yes - a.facts.yes);
}

type Placed = { lat: number; lng: number };
const middle = (g: Tap[]): Placed => ({ lat: +(g.reduce((s, t) => s + t.lat!, 0) / g.length).toFixed(5), lng: +(g.reduce((s, t) => s + t.lng!, 0) / g.length).toFixed(5) });
function turn(g: Tap[]): number {
  const sum = (f: (r: number) => number) => g.reduce((s, t) => s + f(t.heading! * Math.PI / 180), 0);
  return Math.round((Math.atan2(sum(Math.sin), sum(Math.cos)) * 180 / Math.PI + 360) % 360) % 360;
}
