/** What was being done when a deadline ran out, for the error it raised. */
export type TimeoutContext = { operation: string; timeoutMs: number };

const contexts = new WeakMap<object, TimeoutContext>();

/**
 * `AbortSignal.timeout(timeoutMs)`, cut short by `signal` when given, whose
 * TimeoutError says which `operation` timed out, and after how long, once it
 * reaches analytics. Nothing else about it differs.
 */
export function timeoutSignal(
  operation: string,
  timeoutMs: number,
  signal?: AbortSignal,
) {
  const timeout = AbortSignal.timeout(timeoutMs);
  timeout.addEventListener(
    "abort",
    () => {
      const reason: unknown = timeout.reason;
      if (reason && typeof reason === "object")
        contexts.set(reason, { operation, timeoutMs });
    },
    { once: true },
  );
  return signal ? AbortSignal.any([signal, timeout]) : timeout;
}

/** The deadline an error, or one of its causes, came from; if it is known. */
export function timeoutContext(error: unknown): TimeoutContext | undefined {
  const seen = new Set<unknown>();
  for (
    let current = error;
    current && typeof current === "object" && !seen.has(current);
    current = (current as { cause?: unknown }).cause
  ) {
    seen.add(current);
    const context = contexts.get(current);
    if (context) return context;
  }
}
