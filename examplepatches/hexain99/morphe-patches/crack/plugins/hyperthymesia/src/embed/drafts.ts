// When the drafts asked about are encoded. A draft may first rest, so typing sends a cloud pack
// few, and then waits for the encoder, which takes one draft at a time. Only the newest draft is
// worth an answer: a draft asked about takes the place of the one resting, and a draft that reaches
// a busy encoder takes the place of the one waiting for it. The draft being encoded is never
// stopped, and answers for itself.

interface Draft<T> {
  encode: () => Promise<T | null>;
  resolve: (found: T | null) => void;
  reject: (error: unknown) => void;
}

/** The draft that rests, until its timer sends it to the encoder. */
interface Resting<T> {
  draft: Draft<T>;
  timer: ReturnType<typeof setTimeout>;
}

/** The encoder is free, or encodes one draft while at most one other waits for it. */
type Encoder<T> = { kind: 'free' } | { kind: 'busy'; waiting: Draft<T> | null };

export interface Drafts<T> {
  /**
   * Asks about a draft, which rests `restMs` first when that is above 0. Null when a newer draft
   * took its place before it was encoded, or when `encode` gives null. Rejects when `encode` does.
   */
  ask(encode: () => Promise<T | null>, restMs: number): Promise<T | null>;
  /** Answers the draft that rests with null. */
  dropResting(): void;
  /** Answers the draft that waits for the encoder with null. */
  dropWaiting(): void;
  /** Sends the draft that rests to the encoder now. */
  hurry(): void;
}

export function createDrafts<T>(): Drafts<T> {
  let resting: Resting<T> | null = null;
  let encoder: Encoder<T> = { kind: 'free' };

  function run(draft: Draft<T>): void {
    encoder = { kind: 'busy', waiting: null };
    void draft
      .encode()
      .then(draft.resolve, draft.reject)
      .then(() => {
        const next = encoder.kind === 'busy' ? encoder.waiting : null;
        encoder = { kind: 'free' };
        if (next) {
          run(next);
        }
      });
  }

  function send(draft: Draft<T>): void {
    if (encoder.kind === 'free') {
      run(draft);
      return;
    }
    encoder.waiting?.resolve(null);
    encoder = { kind: 'busy', waiting: draft };
  }

  function dropResting(): void {
    if (!resting) {
      return;
    }
    clearTimeout(resting.timer);
    resting.draft.resolve(null);
    resting = null;
  }

  function hurry(): void {
    if (!resting) {
      return;
    }
    const { draft, timer } = resting;
    clearTimeout(timer);
    resting = null;
    send(draft);
  }

  return {
    ask(encode, restMs) {
      dropResting();
      return new Promise((resolve, reject) => {
        const draft = { encode, resolve, reject };
        if (restMs > 0) {
          resting = { draft, timer: setTimeout(hurry, restMs) };
        } else {
          send(draft);
        }
      });
    },
    dropResting,
    dropWaiting() {
      if (encoder.kind === 'busy' && encoder.waiting) {
        encoder.waiting.resolve(null);
        encoder = { kind: 'busy', waiting: null };
      }
    },
    hurry,
  };
}
