// What a charge of the usage history paid for: its chat mode, and the extras on top of the mode's price.
//
// A charge names its story but neither its mode nor most extras. The mode is that of the reply it paid
// for, which is the story's newest reply started in the three minutes before it. A charge whose reply
// was deleted gets the mode of the nearest charge of its story whose price fits.
//
// A reply costs its mode's price, plus the mode's price per 100 tokens for each 100 tokens past the
// included length, plus a fixed price for an extended user note, plus the wiki's, which the charge
// states. A free reply pays the extras alone. Thinking has no price of its own: its tokens count
// towards the length, and the charge states their share of the reply, so its cost is that share of
// what the length cost, an estimate.

export interface Mode {
  id: string;
  name: string;
  /** Crackers for a reply of the included length. */
  price: number;
  /** Crackers for each 100 tokens past it, or 0 when the mode sells none. */
  stepPrice: number;
  /** A sale, with the price of a reply while it lasts. */
  sale?: { from: number; until: number; price: number };
}

export interface Charge {
  at: number;
  /** The story's name. */
  title: string;
  total: number;
  /** The percentage of the reply that was thinking, or 0. */
  thinking: number;
  /** Crackers for the story's wiki, or 0. */
  wiki: number;
}

/** A story's reply, as far as its charge is matched to it. */
export interface Reply {
  start: number;
  modeId: string;
}

/** The crackers of one charge, by what they paid for. */
export interface Parts {
  reply: number;
  length: number;
  thinking: number;
  note: number;
  wiki: number;
}

type Attribution =
  | { source: 'reply'; mode: Mode; parts: Parts | undefined }
  | { source: 'inferred'; mode: Mode; parts: Parts }
  | { source: 'unknown' };

/** How long after its start a reply can be charged for. */
export const CHARGE_WINDOW_MS = 3 * 60 * 1000;
/** A reply's start is rounded down to the second: the reply started less than this after it. */
const START_PRECISION_MS = 1000;

/** The parts of a charge, or undefined when the mode's price does not explain it, as an older price. */
function splitCharge(charge: Charge, mode: Mode, notePrice: number): Parts | undefined {
  const { sale } = mode;
  const prices = [mode.price];
  if (sale && charge.at >= sale.from && charge.at < sale.until) {
    prices.push(sale.price);
  }
  // A free reply comes last: its length alone can add up to a paid reply's total. One with an extended
  // note is left unexplained, since an older price mostly looks like that.
  for (const reply of [...prices, 0]) {
    for (const note of reply ? [0, notePrice] : [0]) {
      const extra = charge.total - charge.wiki - reply - note;
      if (extra === 0 || (extra > 0 && mode.stepPrice > 0 && extra % mode.stepPrice === 0)) {
        const thinking = Math.round((extra * charge.thinking) / 100);
        return { reply, length: extra - thinking, thinking, note, wiki: charge.wiki };
      }
    }
  }
  return undefined;
}

function matchReplies(
  charges: ReadonlyArray<Charge>,
  replies: ReadonlyArray<Reply>,
  modes: ReadonlyMap<string, Mode>,
) {
  const pending: Array<Reply> = [];
  let started = 0;
  return charges.map(({ at }) => {
    while (started < replies.length && replies[started].start <= at) {
      pending.push(replies[started++]);
    }
    // The newest reply that had surely started. One from the charge's own second may have started after
    // it, so it is taken only when no other can be charged for.
    let index = pending.length - 1;
    while (
      index > 0 &&
      at - pending[index].start < START_PRECISION_MS &&
      at - pending[index - 1].start < CHARGE_WINDOW_MS
    ) {
      index--;
    }
    const reply = pending.splice(index, 1).pop();
    return reply && at - reply.start < CHARGE_WINDOW_MS ? modes.get(reply.modeId) : undefined;
  });
}

function infer(
  charge: Charge,
  candidates: Array<{ mode: Mode; at: number }>,
  notePrice: number,
): Attribution {
  const distance = (at: number) => Math.abs(at - charge.at);
  candidates.sort((a, b) => distance(a.at) - distance(b.at) || a.at - b.at);
  let fallback: Attribution = { source: 'unknown' };
  for (const { mode } of candidates) {
    const parts = splitCharge(charge, mode, notePrice);
    if (!parts) {
      continue;
    }
    if (parts.reply > 0 && parts.note === 0) {
      return { source: 'inferred', mode, parts };
    }
    if (fallback.source === 'unknown') {
      fallback = { source: 'inferred', mode, parts };
    }
  }
  return fallback;
}

/** The mode of each of one story's charges. Both lists are oldest first. */
export function attributeCharges(
  charges: ReadonlyArray<Charge>,
  replies: ReadonlyArray<Reply>,
  modes: ReadonlyMap<string, Mode>,
  notePrice: number,
) {
  const matched = matchReplies(charges, replies, modes);
  const uses = new Map<Mode, Array<number>>();
  for (let i = charges.length - 1; i >= 0; i--) {
    const mode = matched[i];
    if (mode) {
      const times = uses.get(mode) ?? [];
      times.push(charges[i].at);
      uses.set(mode, times);
    }
  }

  return charges.map((charge, index) => {
    const mode = matched[index];
    if (mode) {
      return {
        charge,
        attribution: {
          source: 'reply' as const,
          mode,
          parts: splitCharge(charge, mode, notePrice),
        },
      };
    }
    const candidates = [];
    for (const [candidate, times] of uses) {
      const distance = (i: number) => Math.abs(charge.at - times[i]);
      while (times.length > 1 && distance(times.length - 2) < distance(times.length - 1)) {
        times.pop();
      }
      candidates.push({ mode: candidate, at: times[times.length - 1] });
    }
    return { charge, attribution: infer(charge, candidates, notePrice) };
  });
}
