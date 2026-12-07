import assert from "node:assert/strict";
import {
  handleReportRequest,
  verifyPow,
  powInput,
  sha256Bytes,
  hasLeadingZeroBits,
  isSpamContent,
  resetMemoryStoreForTests,
} from "./worker.js";

async function solvePow(ts, deviceHash, type, message, bits = 14) {
  for (let nonce = 0; nonce < 2_000_000; nonce++) {
    const digest = await sha256Bytes(powInput(ts, deviceHash, type, message, String(nonce)));
    if (hasLeadingZeroBits(digest, bits)) return String(nonce);
  }
  throw new Error("PoW not found");
}

function makeRequest(bodyObj, ip = "203.0.113.10") {
  return new Request("https://zaxor-feedback.test/v1/report", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "CF-Connecting-IP": ip,
    },
    body: JSON.stringify(bodyObj),
  });
}

// Intercept outbound GitHub + Telegram fetches to assert exact fan-out behavior.
const outboundCalls = [];
globalThis.fetch = async (url, init) => {
  const urlStr = String(url);
  outboundCalls.push({ url: urlStr, method: init?.method || "GET", body: init?.body });
  if (urlStr.includes("api.github.com/repos/") && urlStr.endsWith("/issues")) {
    return new Response(
      JSON.stringify({ number: 42, html_url: "https://github.com/K4Z3X0R/kazexor-patches/issues/42" }),
      { status: 201, headers: { "Content-Type": "application/json" } },
    );
  }
  return new Response(JSON.stringify({ ok: true }), { status: 200 });
};

const ENV = {
  ACCEPT_REPORTS: "true",
  GITHUB_TOKEN: "ghp_test_token",
  GITHUB_REPO: "K4Z3X0R/kazexor-patches",
  TELEGRAM_BOT_TOKEN: "123:test",
  TELEGRAM_CHAT_ID: "-100999",
  POW_BITS: "14",
};

const NOW_MS = Date.now();
const TS = Math.floor(NOW_MS / 1000);
const DEV_A = "a".repeat(64);
const DEV_B = "b".repeat(64);

// 1. Valid bug report with log -> creates GitHub Issue + Telegram message + Telegram document
resetMemoryStoreForTests();
outboundCalls.length = 0;
const msg1 = "Mo tin nhan thu hoi bi lech chu o man hinh chat";
const nonce1 = await solvePow(TS, DEV_A, "bug", msg1, 14);
assert.equal(await verifyPow(TS, DEV_A, "bug", msg1, nonce1, 14), true);
const r1 = await handleReportRequest(
  makeRequest({
    type: "bug",
    message: msg1,
    contact: "@kaze",
    appVersion: "26.12.01",
    patchVersion: "1.0.0",
    device: "Xiaomi 22081212G",
    androidVersion: "15 (API 35)",
    summary: "keep-recalled-messages: 1 error",
    log: "2026-12-06 E/keep-recalled-messages/RecalledMessages boom",
    deviceHash: DEV_A,
    ts: TS,
    nonce: nonce1,
  }),
  ENV,
  NOW_MS,
);
assert.equal(r1.status, 200);
const j1 = await r1.json();
assert.equal(j1.ok, true);
assert.equal(j1.duplicate, false);
assert.equal(j1.issueNumber, 42);
assert.equal(outboundCalls.filter((c) => c.url.endsWith("/issues")).length, 1);
assert.equal(outboundCalls.filter((c) => c.url.endsWith("/sendMessage")).length, 1);
assert.equal(outboundCalls.filter((c) => c.url.endsWith("/sendDocument")).length, 1);

// 2. Same device repeats same bug -> Silent Drop (200 OK duplicate=true, ZERO outbound calls!)
outboundCalls.length = 0;
const r2 = await handleReportRequest(
  makeRequest({
    type: "bug",
    message: msg1,
    summary: "keep-recalled-messages: 1 error",
    log: "same log",
    deviceHash: DEV_A,
    ts: TS,
    nonce: nonce1,
  }),
  ENV,
  NOW_MS,
);
assert.equal(r2.status, 200);
const j2 = await r2.json();
assert.equal(j2.duplicate, true);
assert.equal(outboundCalls.length, 0);

// 3. Different device hits SAME bug -> Comments +1 on existing Issue #42 + compact Telegram alert (no new issue!)
outboundCalls.length = 0;
const nonce2 = await solvePow(TS, DEV_B, "bug", msg1, 14);
const r3 = await handleReportRequest(
  makeRequest(
    {
      type: "bug",
      message: msg1,
      device: "Samsung SM-S928B",
      androidVersion: "15",
      summary: "keep-recalled-messages: 1 error",
      deviceHash: DEV_B,
      ts: TS,
      nonce: nonce2,
    },
    "203.0.113.20",
  ),
  ENV,
  NOW_MS,
);
assert.equal(r3.status, 200);
const j3 = await r3.json();
assert.equal(j3.duplicate, true);
assert.equal(j3.issueNumber, 42);
assert.equal(outboundCalls.filter((c) => c.url.endsWith("/issues/42/comments")).length, 1);
assert.equal(outboundCalls.filter((c) => c.url.endsWith("/issues")).length, 0);
assert.equal(outboundCalls.filter((c) => c.url.endsWith("/sendMessage")).length, 1);

// 4. Invalid PoW -> 403
const r4 = await handleReportRequest(
  makeRequest({
    type: "feedback",
    message: "Them tinh nang doi mau vien avatar",
    deviceHash: DEV_B,
    ts: TS,
    nonce: "bad-nonce",
  }),
  ENV,
  NOW_MS,
);
assert.equal(r4.status, 403);

// 5. Spam content filter -> 400
assert.equal(isSpamContent("aaaaaaaaaaaaaaaaaaaaaaaa"), true);
assert.equal(isSpamContent("check https://spam1.com and https://spam2.com now"), true);
assert.equal(isSpamContent("short"), true);
assert.equal(isSpamContent("Huy hieu da thu hoi rat dep, cho minh xin them mau vang"), false);

// 6. Rate limiting per IP (max 3/hour -> 4th from same IP returns 429)
const rIp3 = await handleReportRequest(
  makeRequest({
    type: "feedback",
    message: "Feedback hop le so 3 tu cung IP nay",
    deviceHash: DEV_A,
    ts: TS,
    nonce: await solvePow(TS, DEV_A, "feedback", "Feedback hop le so 3 tu cung IP nay", 14),
  }),
  ENV,
  NOW_MS,
);
assert.equal(rIp3.status, 200);
const rIp4 = await handleReportRequest(
  makeRequest({
    type: "feedback",
    message: "Feedback thu 4 trong 1 gio se bi chan 429",
    deviceHash: DEV_A,
    ts: TS,
    nonce: await solvePow(TS, DEV_A, "feedback", "Feedback thu 4 trong 1 gio se bi chan 429", 14),
  }),
  ENV,
  NOW_MS,
);
assert.equal(rIp4.status, 429);

// 7. Kill switch -> 503
const rPaused = await handleReportRequest(
  makeRequest({ type: "feedback", message: "test kill switch message", deviceHash: DEV_B, ts: TS, nonce: "0" }),
  { ...ENV, ACCEPT_REPORTS: "false" },
  NOW_MS,
);
assert.equal(rPaused.status, 503);

console.log("ALL 7 CLOUDFLARE WORKER ANTI-SPAM & FAN-OUT TESTS PASSED!");
