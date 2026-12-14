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

// 8. PII & Contact stripping from public GitHub Issue (contact stays private in Telegram only)
resetMemoryStoreForTests();
outboundCalls.length = 0;
const piiMsg = "Crash khi mo anh, mail user.test@example.com sdt +84 912 345 678 token Bearer secretToken123456";
const piiNonce = await solvePow(TS, DEV_A, "bug", piiMsg, 14);
const rPii = await handleReportRequest(
  makeRequest({
    type: "bug",
    message: piiMsg,
    contact: "@private_telegram_handle",
    summary: "authorization: Bearer superSecret999999",
    log: "email=leak@domain.org ghp_1234567890abcdef123456",
    deviceHash: DEV_A,
    ts: TS,
    nonce: piiNonce,
  }),
  ENV,
  NOW_MS,
);
assert.equal(rPii.status, 200);
const ghIssueCall = outboundCalls.find((c) => c.url.endsWith("/issues"));
assert.ok(ghIssueCall, "GitHub issue call expected");
const ghPayload = JSON.parse(ghIssueCall.body);
assert.equal(ghPayload.body.includes("@private_telegram_handle"), false, "Contact must NOT leak into public GitHub Issue");
assert.equal(ghPayload.body.includes("user.test@example.com"), false, "Email must be redacted in public Issue");
assert.equal(ghPayload.body.includes("912 345 678"), false, "Phone must be redacted in public Issue");
assert.equal(ghPayload.body.includes("secretToken123456"), false, "Bearer token must be redacted in public Issue");
assert.equal(ghPayload.body.includes("ghp_1234567890abcdef123456"), false, "PAT must be redacted in public Issue");
assert.equal(ghPayload.body.includes("Kept private (maintainer-only)"), true);
const tgCall = outboundCalls.find((c) => c.url.endsWith("/sendMessage"));
assert.ok(tgCall && tgCall.body.includes("@private_telegram_handle"), "Private Telegram alert should retain contact");

// 9. Preview mode returns redacted public Issue with 0 outbound calls and does not poison dedup
outboundCalls.length = 0;
const prevMsg = "Xem truoc noi dung cong khai user@demo.com truoc khi gui";
const prevNonce = await solvePow(TS, DEV_B, "feedback", prevMsg, 14);
const rPrev = await handleReportRequest(
  makeRequest({
    type: "feedback",
    message: prevMsg,
    contact: "@hidden_user",
    preview: true,
    deviceHash: DEV_B,
    ts: TS,
    nonce: prevNonce,
  }, "203.0.113.30"),
  ENV,
  NOW_MS,
);
assert.equal(rPrev.status, 200);
const jPrev = await rPrev.json();
assert.equal(jPrev.preview, true);
assert.equal(jPrev.publicIssue.body.includes("user@demo.com"), false);
assert.equal(jPrev.publicIssue.body.includes("@hidden_user"), false);
assert.equal(outboundCalls.length, 0);

// 10. Both GitHub & Telegram return 503 -> Worker returns 503 (NOT 200) and retry succeeds without duplicate drop!
resetMemoryStoreForTests();
const origFetch = globalThis.fetch;
globalThis.fetch = async () => new Response("upstream down", { status: 503 });
const failMsg = "App bi crash khi tai video o mang yeu";
const failNonce = await solvePow(TS, DEV_A, "bug", failMsg, 14);
const rFail = await handleReportRequest(
  makeRequest({
    type: "bug",
    message: failMsg,
    deviceHash: DEV_A,
    ts: TS,
    nonce: failNonce,
  }, "203.0.113.40"),
  ENV,
  NOW_MS,
);
assert.equal(rFail.status, 503);
const jFail = await rFail.json();
assert.equal(jFail.ok, false);
assert.equal(jFail.error, "delivery_failed");
assert.equal(jFail.retryable, true);

// Retry after upstream recovers -> must succeed with duplicate=false!
globalThis.fetch = origFetch;
outboundCalls.length = 0;
const rRetry = await handleReportRequest(
  makeRequest({
    type: "bug",
    message: failMsg,
    deviceHash: DEV_A,
    ts: TS,
    nonce: failNonce,
  }, "203.0.113.40"),
  ENV,
  NOW_MS,
);
assert.equal(rRetry.status, 200);
const jRetry = await rRetry.json();
assert.equal(jRetry.ok, true);
assert.equal(jRetry.duplicate, false);
assert.equal(jRetry.issueNumber, 42);

// 11. Partial failure (GitHub 503, Telegram 200) -> 200 OK with delivery={github:false, telegram:true}
resetMemoryStoreForTests();
globalThis.fetch = async (url) => {
  if (String(url).includes("api.github.com")) {
    return new Response("gh down", { status: 503 });
  }
  return new Response(JSON.stringify({ ok: true }), { status: 200 });
};
const partMsg = "Loi giao dien khi bat che do ban dem tren man hinh nho";
const partNonce = await solvePow(TS, DEV_B, "bug", partMsg, 14);
const rPart = await handleReportRequest(
  makeRequest({
    type: "bug",
    message: partMsg,
    deviceHash: DEV_B,
    ts: TS,
    nonce: partNonce,
  }, "203.0.113.50"),
  ENV,
  NOW_MS,
);
globalThis.fetch = origFetch;
assert.equal(rPart.status, 200);
const jPart = await rPart.json();
assert.equal(jPart.ok, true);
assert.deepEqual(jPart.delivery, { github: false, telegram: true });

console.log("ALL 11 CLOUDFLARE WORKER ANTI-SPAM, PRIVACY & RESILIENCE TESTS PASSED!");
