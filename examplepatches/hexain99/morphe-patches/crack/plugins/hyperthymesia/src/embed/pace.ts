// How fast a provider is sent a room's entries on one connection. Requests go several at once
// until the provider refuses one for its rate limit. Encoding then waits, longer after each
// refusal in a row, and goes on one request at a time, also once a request is answered again.

/**
 * How long encoding waits after each refusal in a row for the provider's rate limit. Together they
 * outlast a limit counted by the minute; a refusal after the last is a failure.
 */
const RATE_WAITS_MS: ReadonlyArray<number> = [5000, 10_000, 20_000, 40_000];

/**
 * The provider takes requests, this many at once, or it refused the last ones sent: nothing is
 * sent until `until`, and no request sent since was answered. A refusal of a request sent before
 * `until` belongs to a wait that was already counted.
 */
type Rate =
  | { kind: 'open'; parallel: number; until: number }
  | { kind: 'limited'; refusals: number; until: number };

export interface Pace {
  /** How many requests may be on their way at once. */
  parallel(): number;
  /** How long from `now` until a request may be sent. Not above 0 when one may be sent now. */
  wait(now: number): number;
  /** A request sent at `sent` was answered. */
  answered(sent: number): void;
  /**
   * A request sent at `sent` was refused for the rate limit. Whether to send it again after the
   * wait: false when it was refused after every wait.
   */
  refused(sent: number, now: number): boolean;
}

export function createPace(parallel: number): Pace {
  let rate: Rate = { kind: 'open', parallel, until: 0 };
  return {
    parallel: () => (rate.kind === 'open' ? rate.parallel : 1),
    wait: (now) => (rate.kind === 'open' ? 0 : rate.until - now),
    answered(sent) {
      if (rate.kind === 'limited' && sent >= rate.until) {
        rate = { kind: 'open', parallel: 1, until: rate.until };
      }
    },
    refused(sent, now) {
      // Requests sent together are refused together, which counts once.
      if (sent < rate.until) {
        return true;
      }
      const refusals = rate.kind === 'limited' ? rate.refusals : 0;
      if (refusals === RATE_WAITS_MS.length) {
        return false;
      }
      rate = { kind: 'limited', refusals: refusals + 1, until: now + RATE_WAITS_MS[refusals] };
      return true;
    },
  };
}
