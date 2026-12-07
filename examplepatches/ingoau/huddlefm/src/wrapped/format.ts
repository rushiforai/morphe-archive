// Small text helpers for the Wrapped pages.
import type { Person } from "./stats.ts";

export function esc(value: unknown) {
  return String(value)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#x27;");
}

export const n = (value: number) => value.toLocaleString("en-US");

export function times(count: number) {
  return count === 1 ? "once" : count === 2 ? "twice" : `${count} times`;
}

/** First name when the real name looks like one, otherwise the display name. */
export function short(person: Pick<Person, "name" | "realName">) {
  const real = (person.realName ?? "").trim();
  if (/^[A-Za-z][A-Za-z'-]+( .+)?$/.test(real)) return real.split(" ")[0]!;
  return person.name || real || "Someone";
}

export function hoursMinutes(seconds: number) {
  const h = Math.floor(seconds / 3600);
  const m = Math.floor((seconds % 3600) / 60);
  if (h) return `${h}h ${m}m`;
  if (m === 0 && seconds > 0) return "<1m";
  return `${m}m`;
}

export function duration(seconds: number) {
  const h = Math.floor(seconds / 3600);
  const m = Math.floor((seconds % 3600) / 60);
  const s = Math.floor(seconds % 60);
  const pad = (value: number) => String(value).padStart(2, "0");
  return h ? `${h}:${pad(m)}:${pad(s)}` : `${m}:${pad(s)}`;
}

const MONTHS = [
  "January",
  "February",
  "March",
  "April",
  "May",
  "June",
  "July",
  "August",
  "September",
  "October",
  "November",
  "December",
];

/** Local date and time straight from an ISO string with offset, without converting zones. */
function parts(iso: string) {
  const match = /^(\d+)-(\d+)-(\d+)(?:T(\d+):(\d+))?/.exec(iso);
  if (!match) return undefined;
  return {
    month: Number(match[2]),
    day: Number(match[3]),
    hour: Number(match[4] ?? 0),
    minute: Number(match[5] ?? 0),
  };
}

/** "20 September" */
export function dayMonth(iso: string) {
  const p = parts(iso);
  const month = p ? MONTHS[p.month - 1] : undefined;
  return p && month ? `${p.day} ${month}` : "";
}

/** "1:12am" */
export function clock(iso: string) {
  const p = parts(iso);
  if (!p) return "";
  return `${p.hour % 12 || 12}:${String(p.minute).padStart(2, "0")}${p.hour < 12 ? "am" : "pm"}`;
}

/** "6pm" */
export function hourLabel(hour: number) {
  return `${hour % 12 || 12}${hour < 12 ? "am" : "pm"}`;
}

/** "2026-09" to "September" or "Sep". */
export function monthName(key: string, abbreviated = false) {
  const name = MONTHS[Number(key.slice(5, 7)) - 1];
  if (!name) return "";
  return abbreviated ? name.slice(0, 3) : name;
}

export function listing(items: string[]) {
  return items.length <= 1
    ? items.join("")
    : `${items.slice(0, -1).join(", ")} and ${items.at(-1)}`;
}
