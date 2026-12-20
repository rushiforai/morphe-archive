import { expect, test } from "bun:test";
import {
  isTransientNetworkError,
  retryTransient,
  TransientNetworkError,
} from "./network-retry.ts";

function coded(message: string, code: string) {
  return Object.assign(new TypeError(message), { code });
}

test("treats errors from a network that is not up yet as transient", () => {
  // As Bun's fetch raised them while a router was still booting.
  for (const error of [
    coded("getaddrinfo EAI_AGAIN example.slack.com", "EAI_AGAIN"),
    coded("ECONNREFUSED: Unable to connect", "ECONNREFUSED"),
    coded("EPROTO: The TLS handshake failed", "EPROTO"),
    coded("socket hang up", "ECONNRESET"),
    new DOMException("The operation timed out.", "TimeoutError"),
    new TransientNetworkError("Socket Mode connection failed"),
    new Error("wrapped", { cause: coded("refused", "ECONNREFUSED") }),
  ])
    expect(isTransientNetworkError(error)).toBe(true);
});

test("treats answers from a service and other failures as final", () => {
  for (const error of [
    new Error("auth.test failed: invalid_auth"),
    new TypeError("Cannot read properties of undefined"),
    new DOMException("The operation was aborted.", "AbortError"),
    "EAI_AGAIN",
    undefined,
  ])
    expect(isTransientNetworkError(error)).toBe(false);
});

test("retries transient failures with growing waits until one succeeds", async () => {
  const waits: number[] = [];
  let attempts = 0;
  const result = await retryTransient(
    "test",
    async () => {
      if (++attempts < 6) throw coded("getaddrinfo EAI_AGAIN", "EAI_AGAIN");
      return "connected";
    },
    {
      initialDelayMs: 1_000,
      maxDelayMs: 10_000,
      sleep: async (ms) => waits.push(ms),
    },
  );
  expect(result).toBe("connected");
  expect(attempts).toBe(6);
  expect(waits).toEqual([1_000, 2_000, 4_000, 8_000, 10_000]);
});

test("fails at once on a failure the network did not cause", async () => {
  let attempts = 0;
  const waits: number[] = [];
  await expect(
    retryTransient(
      "test",
      async () => {
        attempts++;
        throw new Error("auth.test failed: invalid_auth");
      },
      { sleep: async (ms) => waits.push(ms) },
    ),
  ).rejects.toThrow("invalid_auth");
  expect(attempts).toBe(1);
  expect(waits).toEqual([]);
});

test("retries a rate limit raised with its response, as axios does", () => {
  const limited = Object.assign(new Error("Request failed with status 429"), {
    code: "ERR_BAD_REQUEST",
    response: { status: 429 },
  });
  expect(
    isTransientNetworkError(new Error("RequestError", { cause: limited })),
  ).toBe(true);
  expect(
    isTransientNetworkError(
      Object.assign(new Error("Not found"), {
        code: "ERR_BAD_REQUEST",
        response: { status: 404 },
      }),
    ),
  ).toBe(false);
});

test("stops retrying once aborted, with the reason it was aborted for", async () => {
  const stop = new AbortController();
  const reason = new Error("cleanup failed: EACCES");
  let attempts = 0;
  const retrying = retryTransient(
    "test",
    async () => {
      attempts++;
      throw coded("refused", "ECONNREFUSED");
    },
    { initialDelayMs: 60_000, signal: stop.signal },
  );
  await Bun.sleep(10);
  stop.abort(reason);
  await expect(retrying).rejects.toBe(reason);
  expect(attempts).toBe(1);
});
