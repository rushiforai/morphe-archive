import { logger } from "./logger.ts";

const log = logger.child({ component: "network-retry" });

/**
 * A failure to reach a service, rather than an answer from it: worth trying
 * again once the network is back.
 */
export class TransientNetworkError extends Error {
  override name = "TransientNetworkError";
}

// Codes Node, Bun and undici give errors raised while a connection is made,
// or before the server has answered.
const transientCodes = new Set([
  "EAI_AGAIN",
  "ENOTFOUND",
  "ECONNREFUSED",
  "ECONNRESET",
  "ECONNABORTED",
  "ETIMEDOUT",
  "EPIPE",
  "EPROTO",
  "EHOSTUNREACH",
  "EHOSTDOWN",
  "ENETUNREACH",
  "ENETDOWN",
  "ENETRESET",
  "ConnectionRefused",
  "ConnectionClosed",
  "ConnectionReset",
  "FailedToOpenSocket",
  "UND_ERR_CONNECT_TIMEOUT",
  "UND_ERR_SOCKET",
  "UND_ERR_HEADERS_TIMEOUT",
  // Axios, which YouTube Music's client uses: no answer, or a server error.
  "ERR_NETWORK",
  "ERR_BAD_RESPONSE",
  // A clock still behind after a power cut, until it syncs.
  "CERT_NOT_YET_VALID",
]);

/**
 * True when `error`, or one of its causes, comes from the network not being
 * there yet: DNS not answering, connections refused or reset, TLS failing, or
 * a request timing out. An answer the service gave, such as a rejected token,
 * is not one.
 */
export function isTransientNetworkError(error: unknown): boolean {
  const seen = new Set<unknown>();
  for (
    let current = error;
    current && typeof current === "object" && !seen.has(current);
    current = (current as { cause?: unknown }).cause
  ) {
    seen.add(current);
    if (current instanceof TransientNetworkError) return true;
    const { code, name } = current as { code?: unknown; name?: unknown };
    if (typeof code === "string" && transientCodes.has(code)) return true;
    if (name === "TimeoutError") return true;
    // A rate limit, as axios raises it for YouTube Music, passes in time.
    const { response } = current as { response?: { status?: unknown } };
    if (response?.status === 429) return true;
  }
  return false;
}

export type RetryOptions = {
  initialDelayMs?: number;
  maxDelayMs?: number;
  sleep?: (ms: number) => Promise<unknown>;
  /** Stops retrying, throwing its reason, once aborted. */
  signal?: AbortSignal;
};

/**
 * Runs `work` until it succeeds, waiting longer after each failure the
 * network caused, up to `maxDelayMs`. Any other failure is thrown at once.
 */
export async function retryTransient<T>(
  task: string,
  work: () => Promise<T>,
  {
    initialDelayMs = 1_000,
    maxDelayMs = 30_000,
    sleep = Bun.sleep,
    signal,
  }: RetryOptions = {},
): Promise<T> {
  for (let attempt = 1; ; attempt++) {
    signal?.throwIfAborted();
    try {
      return await work();
    } catch (error) {
      signal?.throwIfAborted();
      if (!isTransientNetworkError(error)) throw error;
      const delayMs = Math.min(maxDelayMs, initialDelayMs * 2 ** (attempt - 1));
      log.warn(
        {
          event: "network_retry_scheduled",
          task,
          attempt,
          delayMs,
          err: error,
        },
        "Network not reachable yet; retrying",
      );
      await (signal
        ? Promise.race([
            sleep(delayMs),
            new Promise((resolve) =>
              signal.addEventListener("abort", resolve, { once: true }),
            ),
          ])
        : sleep(delayMs));
    }
  }
}
