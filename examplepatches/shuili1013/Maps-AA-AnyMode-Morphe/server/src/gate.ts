import { DurableObject } from "cloudflare:workers";

const MOST = 6, WHILE = 60_000;

/** Counts exactly what one address has sent in the last minute. Only in memory, and gone a minute later. */
export class Gate extends DurableObject {
  sent: number[] = [];
  timer: ReturnType<typeof setTimeout> | undefined;

  take(): boolean {
    const now = Date.now();
    this.sent = this.sent.filter(t => now - t < WHILE);
    // Without something to wait for the memory would be dropped after ten seconds.
    clearTimeout(this.timer);
    this.timer = setTimeout(() => { this.sent = []; }, WHILE);
    if (this.sent.length >= MOST) return false;
    this.sent.push(now);
    return true;
  }
}

/** One household with IPv6 has a whole /64, so that is what counts as one address. */
export function household(address: string | null): string {
  if (!address?.includes(":")) return address ?? "unknown";
  const [head, tail] = address.split("::"), a = head ? head.split(":") : [], b = tail ? tail.split(":") : [];
  const all = tail === undefined ? a : [...a, ...Array(Math.max(0, 8 - a.length - b.length)).fill("0"), ...b];
  return all.slice(0, 4).map(p => parseInt(p || "0", 16).toString(16)).join(":");
}
