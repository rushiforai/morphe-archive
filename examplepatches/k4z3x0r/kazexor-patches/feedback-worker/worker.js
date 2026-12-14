/**
 * KazeXor Patches — 1-Tap Feedback & Bug Log Gateway (Cloudflare Worker)
 *
 * Receives explicit opt-in bug reports & feature feedback from Zaxor Settings,
 * filters spam through 5 independent defense layers, deduplicates identical crashes,
 * creates/updates GitHub Issues, and alerts the maintainer on Telegram with the
 * full zaxor-log.txt file attached.
 *
 * Zero secrets ever ship inside the Android APK.
 *
 * Secrets (set via `wrangler secret put`):
 *   - GITHUB_TOKEN       : Fine-grained PAT with ONLY `Issues: Read & Write` on target repo
 *   - TELEGRAM_BOT_TOKEN : Bot token from @BotFather
 *   - TELEGRAM_CHAT_ID   : Maintainer user ID or private group/channel ID
 *
 * Optional Vars (in wrangler.toml / Cloudflare Dashboard):
 *   - ACCEPT_REPORTS     : "true" | "false" (instant Kill Switch)
 *   - GITHUB_REPO        : "K4Z3X0R/kazexor-patches"
 *   - POW_BITS           : "14" (leading zero bits required for SHA-256 Hashcash PoW)
 *
 * Optional KV Binding (recommended for multi-POP persistence):
 *   - FEEDBACK_KV        : Cloudflare KV namespace
 */

const MAX_BODY_BYTES = 180 * 1024; // 180 KB hard ceiling
const MAX_MESSAGE_LEN = 1000;
const MIN_MESSAGE_LEN = 10;
const MAX_CONTACT_LEN = 80;
const MAX_LOG_CHARS = 120_000;
const MAX_TIME_SKEW_SEC = 10 * 60; // +/- 10 minutes
const DEFAULT_POW_BITS = 14;

const RATE_LIMIT_IP_HOUR = 3;
const RATE_LIMIT_IP_DAY = 5;
const RATE_LIMIT_DEVICE_DAY = 3;
const RATE_LIMIT_GLOBAL_HOUR = 50;
const MAX_DUP_COMMENTS_PER_ISSUE = 10;

// In-memory isolate fallback when KV is not bound (e.g. quick deploy or tests).
const memoryStore = new Map();

function memGet(key) {
  const entry = memoryStore.get(key);
  if (!entry) return null;
  if (entry.expiresAt && Date.now() > entry.expiresAt) {
    memoryStore.delete(key);
    return null;
  }
  return entry.value;
}

function memPut(key, value, ttlSec) {
  memoryStore.set(key, {
    value: String(value),
    expiresAt: ttlSec ? Date.now() + ttlSec * 1000 : 0,
  });
}

async function storeGet(env, key) {
  if (env.FEEDBACK_KV) return env.FEEDBACK_KV.get(key);
  return memGet(key);
}

async function storePut(env, key, value, ttlSec) {
  if (env.FEEDBACK_KV) {
    await env.FEEDBACK_KV.put(key, String(value), ttlSec ? { expirationTtl: ttlSec } : undefined);
  } else {
    memPut(key, value, ttlSec);
  }
}

async function storeIncr(env, key, ttlSec) {
  const current = parseInt((await storeGet(env, key)) || "0", 10) || 0;
  const next = current + 1;
  await storePut(env, key, String(next), ttlSec);
  return next;
}

function jsonResponse(payload, status = 200, extraHeaders = {}) {
  return new Response(JSON.stringify(payload), {
    status,
    headers: {
      "Content-Type": "application/json; charset=utf-8",
      "Cache-Control": "no-store",
      ...extraHeaders,
    },
  });
}

export async function sha256Bytes(text) {
  const data = new TextEncoder().encode(text);
  const digest = await crypto.subtle.digest("SHA-256", data);
  return new Uint8Array(digest);
}

export async function sha256Hex(text) {
  const bytes = await sha256Bytes(text);
  let out = "";
  for (let i = 0; i < bytes.length; i++) {
    out += bytes[i].toString(16).padStart(2, "0");
  }
  return out;
}

export function hasLeadingZeroBits(bytes, bits) {
  const fullBytes = Math.floor(bits / 8);
  const remBits = bits % 8;
  for (let i = 0; i < fullBytes; i++) {
    if (bytes[i] !== 0) return false;
  }
  if (remBits > 0) {
    const mask = (0xff << (8 - remBits)) & 0xff;
    if ((bytes[fullBytes] & mask) !== 0) return false;
  }
  return true;
}

export function powInput(ts, deviceHash, type, message, nonce) {
  const prefix = String(message || "").trim().slice(0, 64);
  return `zaxor-v1|${ts}|${deviceHash}|${type}|${prefix}|${nonce}`;
}

export async function verifyPow(ts, deviceHash, type, message, nonce, bits = DEFAULT_POW_BITS) {
  if (nonce === undefined || nonce === null || String(nonce).length > 32) return false;
  const digest = await sha256Bytes(powInput(ts, deviceHash, type, message, nonce));
  return hasLeadingZeroBits(digest, bits);
}

export function isSpamContent(message) {
  const text = String(message || "").trim();
  if (text.length < MIN_MESSAGE_LEN || text.length > MAX_MESSAGE_LEN) return true;
  // Repeated single character flooding (e.g., "aaaaaaaaaaaaaaaaa")
  if (/(.)\1{14,}/u.test(text)) return true;
  // Too many URLs / promo links
  const urls = text.match(/https?:\/\/|t\.me\/|bit\.ly\/|tinyurl\.com\//gi) || [];
  if (urls.length >= 2) return true;
  // Very low unique character ratio on long text
  if (text.length >= 40) {
    const unique = new Set(text.toLowerCase().replace(/\s+/g, "")).size;
    if (unique <= 3) return true;
  }
  return false;
}

function escapeHtml(text) {
  return String(text || "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;");
}

function sanitizeSingleLine(text, maxLen = 120) {
  return String(text || "")
    .replace(/[\r\n\t]+/g, " ")
    .replace(/\s+/g, " ")
    .trim()
    .slice(0, maxLen);
}

/**
 * Redacts PII, contact handles, credentials, and tokens before any content is
 * posted to a public GitHub Issue or Issue comment.
 */
export function redactPublicText(text) {
  if (!text) return "";
  return String(text)
    // JWT tokens (3 base64url segments starting with eyJ)
    .replace(/\beyJ[A-Za-z0-9_-]{8,}\.[A-Za-z0-9_-]{8,}\.[A-Za-z0-9_-]{8,}\b/g, "[redacted-jwt]")
    // Common API / OAuth / PAT tokens
    .replace(/\b(?:ghp|gho|ghu|ghs|ghr|github_pat|sk|pk|AIza|xox[baprs])_[A-Za-z0-9_-]{8,}\b/g, "[redacted-token]")
    .replace(/\b(Bearer|Basic)\s+[A-Za-z0-9._~+/=-]{8,}\b/gi, "$1 [redacted-token]")
    // Key=value or header secrets
    .replace(/\b(authorization|cookie|set-cookie|password|passwd|secret|api[_-]?key|access[_-]?token|refresh[_-]?token)\s*[:=]\s*[^\s,;'"`]+/gi, "$1=[redacted]")
    // Email addresses
    .replace(/\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}\b/g, "[redacted-email]")
    // Phone numbers (9+ digits allowing +, spaces, hyphens, parens)
    .replace(/(?<!\w)(?:\+?\d[\d\s\-().]{7,}\d)(?!\w)/g, (match) => {
      const digits = match.replace(/\D/g, "");
      return digits.length >= 9 && digits.length <= 15 ? "[redacted-phone]" : match;
    });
}

export function buildPublicIssuePayload(report) {
  const prefix = report.type === "bug" ? "[Bug]" : "[Feedback]";
  const redactedMessage = redactPublicText(report.message);
  const redactedSummary = redactPublicText(report.summary);
  const redactedLog = redactPublicText(report.logText);
  const shortMsg = sanitizeSingleLine(redactedMessage, 68);
  const title = `${prefix} ${shortMsg} (#${report.id})`;

  const summaryBlock = redactedSummary
    ? `### Export Summary\n\`\`\`text\n${redactedSummary.slice(0, 6000)}\n\`\`\`\n`
    : "";
  const logSlice = redactedLog ? redactedLog.slice(0, 48_000) : "";
  const logBlock = logSlice
    ? `<details>\n<summary>Attached redacted zaxor-log.txt (${redactedLog.length} chars)</summary>\n\n\`\`\`text\n${logSlice}\n\`\`\`\n</details>\n`
    : "_No log file attached._\n";

  // Security: NEVER include reporter contact info in public GitHub Issues.
  // Contact info is routed strictly to the private maintainer Telegram alert.
  const body = [
    `> Automated 1-tap report \`#${report.id}\` (fingerprint \`${report.fingerprint}\`)`,
    "",
    "| Field | Value |",
    "| :--- | :--- |",
    `| **Type** | \`${report.type}\` |`,
    `| **Patch Bundle** | \`${sanitizeSingleLine(report.patchVersion, 40)}\` |`,
    `| **Zalo Version** | \`${sanitizeSingleLine(report.appVersion, 40)}\` |`,
    `| **Device** | \`${sanitizeSingleLine(report.device, 80)}\` |`,
    `| **Android** | \`${sanitizeSingleLine(report.androidVersion, 40)}\` |`,
    `| **Suspected Patch** | \`${report.suspectedPatch || "none"}\` |`,
    report.contact ? "| **Contact** | _Kept private (maintainer-only)_ |" : null,
    "",
    "### User Description",
    redactedMessage,
    "",
    summaryBlock,
    logBlock,
  ]
    .filter((line) => line !== null)
    .join("\n");

  return { title, body };
}

export function extractSuspectedPatch(summaryText, logText) {
  const source = String(summaryText || "") + "\n" + String(logText || "");
  const match = source.match(/^\s*([a-z0-9-]+):\s+\d+\s+(?:error|crash)/im);
  if (match) return match[1];
  const lineMatch = source.match(/\b[EW]\/([a-z0-9-]+)\//);
  return lineMatch ? lineMatch[1] : "";
}

async function computeFingerprint(type, summaryText, message, suspectedPatch) {
  const normalized = (
    type +
    "|" +
    (suspectedPatch || "") +
    "|" +
    String(summaryText || message || "")
      .toLowerCase()
      .replace(/\b\d{4}-\d{2}-\d{2}[ t]\d{2}:\d{2}:\d{2}(?:\.\d+)?\b/g, "")
      .replace(/\bpid[=:\s]*\d+\b/gi, "")
      .replace(/0x[0-9a-f]+/gi, "0x?")
      .replace(/\s+/g, " ")
      .trim()
      .slice(0, 300)
  );
  return (await sha256Hex(normalized)).slice(0, 24);
}

async function createGitHubIssue(env, report) {
  if (!env.GITHUB_TOKEN) return null;
  const repo = env.GITHUB_REPO || "K4Z3X0R/kazexor-patches";
  const { title, body } = buildPublicIssuePayload(report);

  const labels = ["user-report", report.type === "bug" ? "Bug report" : "Feature request"];
  const res = await fetch(`https://api.github.com/repos/${repo}/issues`, {
    method: "POST",
    headers: {
      Authorization: `Bearer ${env.GITHUB_TOKEN}`,
      Accept: "application/vnd.github+json",
      "User-Agent": "Zaxor-Feedback-Worker/1.0",
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ title, body, labels }),
  });
  if (!res.ok) {
    // Fallback without custom labels in case labels don't exist yet on repo.
    if (res.status === 422) {
      const retry = await fetch(`https://api.github.com/repos/${repo}/issues`, {
        method: "POST",
        headers: {
          Authorization: `Bearer ${env.GITHUB_TOKEN}`,
          Accept: "application/vnd.github+json",
          "User-Agent": "Zaxor-Feedback-Worker/1.0",
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ title, body }),
      });
      if (!retry.ok) throw new Error(`GitHub issue failed: ${retry.status}`);
      return retry.json();
    }
    throw new Error(`GitHub issue failed: ${res.status}`);
  }
  return res.json();
}

async function commentGitHubIssue(env, issueNumber, report, hitCount) {
  if (!env.GITHUB_TOKEN || !issueNumber) return false;
  const repo = env.GITHUB_REPO || "K4Z3X0R/kazexor-patches";
  const body = [
    `**+1 duplicate report (#${report.id}, total hits: ${hitCount})**`,
    `- **Device:** \`${sanitizeSingleLine(report.device, 80)}\` (Android \`${sanitizeSingleLine(report.androidVersion, 40)}\`)`,
    `- **Zalo / Patch:** \`${sanitizeSingleLine(report.appVersion, 40)}\` / \`${sanitizeSingleLine(report.patchVersion, 40)}\``,
    `- **Description:** ${sanitizeSingleLine(redactPublicText(report.message), 300)}`,
  ].join("\n");

  const res = await fetch(`https://api.github.com/repos/${repo}/issues/${issueNumber}/comments`, {
    method: "POST",
    headers: {
      Authorization: `Bearer ${env.GITHUB_TOKEN}`,
      Accept: "application/vnd.github+json",
      "User-Agent": "Zaxor-Feedback-Worker/1.0",
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ body }),
  });
  if (!res.ok) {
    throw new Error(`GitHub comment failed: ${res.status}`);
  }
  return true;
}

async function notifyTelegram(env, report, issueUrl, duplicateCount = 0) {
  if (!env.TELEGRAM_BOT_TOKEN || !env.TELEGRAM_CHAT_ID) return false;
  const base = `https://api.telegram.org/bot${env.TELEGRAM_BOT_TOKEN}`;
  const icon = report.type === "bug" ? "🐛" : "💡";

  const lines = duplicateCount > 1
    ? [
        `📈 <b>+${duplicateCount} máy gặp lại lỗi</b> (<code>#${escapeHtml(report.id)}</code>)`,
        `📱 ${escapeHtml(sanitizeSingleLine(report.device, 80))} · Android ${escapeHtml(sanitizeSingleLine(report.androidVersion, 32))}`,
        issueUrl ? `🔗 <a href="${escapeHtml(issueUrl)}">Xem GitHub Issue</a>` : "",
      ].filter(Boolean)
    : [
        `${icon} <b>[${report.type.toUpperCase()}] #${escapeHtml(report.id)}</b>`,
        `📦 Zalo <code>${escapeHtml(sanitizeSingleLine(report.appVersion, 32))}</code> · Patch <code>${escapeHtml(sanitizeSingleLine(report.patchVersion, 32))}</code>`,
        `📱 ${escapeHtml(sanitizeSingleLine(report.device, 80))} (Android ${escapeHtml(sanitizeSingleLine(report.androidVersion, 32))})`,
        report.suspectedPatch ? `🎯 Patch nghi vấn: <code>${escapeHtml(report.suspectedPatch)}</code>` : "",
        report.contact ? `👤 Liên hệ: <code>${escapeHtml(sanitizeSingleLine(report.contact, MAX_CONTACT_LEN))}</code>` : "",
        "",
        `📝 ${escapeHtml(report.message)}`,
        issueUrl ? `\n🔗 <a href="${escapeHtml(issueUrl)}">Mở GitHub Issue</a>` : "",
      ].filter((line) => line !== "");

  const msgRes = await fetch(`${base}/sendMessage`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      chat_id: env.TELEGRAM_CHAT_ID,
      text: lines.join("\n"),
      parse_mode: "HTML",
      disable_web_page_preview: true,
    }),
  });
  if (!msgRes.ok) {
    throw new Error(`Telegram sendMessage failed: ${msgRes.status}`);
  }

  // Send full zaxor-log.txt as a downloadable document on fresh reports.
  if (duplicateCount <= 1 && report.logText && report.logText.length > 0) {
    const form = new FormData();
    form.append("chat_id", env.TELEGRAM_CHAT_ID);
    form.append("caption", `📎 Log đính kèm #${report.id} (${report.suspectedPatch || report.type})`);
    const blob = new Blob([report.logText], { type: "text/plain; charset=utf-8" });
    form.append("document", blob, `zaxor-log-${report.id}.txt`);
    const docRes = await fetch(`${base}/sendDocument`, { method: "POST", body: form });
    if (!docRes.ok) {
      console.error(`Telegram sendDocument failed: ${docRes.status}`);
    }
  }
  return true;
}

export async function handleReportRequest(request, env, nowMs = Date.now()) {
  // Layer 5: Instant Kill Switch
  if (String(env.ACCEPT_REPORTS ?? "true").toLowerCase() === "false") {
    return jsonResponse({ ok: false, error: "paused", message: "Feedback intake temporarily paused." }, 503);
  }

  // Layer 4a: Hard body size ceiling
  const contentLength = parseInt(request.headers.get("content-length") || "0", 10);
  if (contentLength > MAX_BODY_BYTES) {
    return jsonResponse({ ok: false, error: "payload_too_large" }, 413);
  }
  const rawBody = await request.text();
  if (new TextEncoder().encode(rawBody).byteLength > MAX_BODY_BYTES) {
    return jsonResponse({ ok: false, error: "payload_too_large" }, 413);
  }

  let data;
  try {
    data = JSON.parse(rawBody);
  } catch {
    return jsonResponse({ ok: false, error: "invalid_json" }, 400);
  }

  // Layer 4b: Strict Schema & Spam Filter
  const type = data.type === "bug" || data.type === "feedback" ? data.type : null;
  const message = typeof data.message === "string" ? data.message.trim() : "";
  const deviceHash = typeof data.deviceHash === "string" ? data.deviceHash.trim().toLowerCase() : "";
  const ts = Number(data.ts);
  const nonce = data.nonce;

  if (!type || !/^[0-9a-f]{32,64}$/.test(deviceHash) || !Number.isFinite(ts)) {
    return jsonResponse({ ok: false, error: "invalid_schema" }, 400);
  }
  const nowSec = Math.floor(nowMs / 1000);
  if (Math.abs(nowSec - ts) > MAX_TIME_SKEW_SEC) {
    return jsonResponse({ ok: false, error: "timestamp_expired" }, 400);
  }
  if (isSpamContent(message)) {
    return jsonResponse({ ok: false, error: "invalid_or_spam_message" }, 400);
  }

  // Layer 4c: Mini Proof-of-Work verification
  const powBits = parseInt(env.POW_BITS || String(DEFAULT_POW_BITS), 10) || DEFAULT_POW_BITS;
  const powOk = await verifyPow(ts, deviceHash, type, message, nonce, powBits);
  if (!powOk) {
    return jsonResponse({ ok: false, error: "invalid_pow" }, 403);
  }

  // Layer 2: Edge Rate Limiting (IP + Device + Global Circuit Breaker)
  const ip = request.headers.get("CF-Connecting-IP") || "0.0.0.0";
  const ipHash = (await sha256Hex("ip|" + ip)).slice(0, 20);
  const hourBucket = Math.floor(nowSec / 3600);
  const dayBucket = Math.floor(nowSec / 86400);

  const [ipHour, ipDay, devDay, globalHour] = await Promise.all([
    storeIncr(env, `rl:iph:${ipHash}:${hourBucket}`, 3600),
    storeIncr(env, `rl:ipd:${ipHash}:${dayBucket}`, 86400),
    storeIncr(env, `rl:devd:${deviceHash.slice(0, 20)}:${dayBucket}`, 86400),
    storeIncr(env, `rl:glob:${hourBucket}`, 3600),
  ]);

  if (globalHour > RATE_LIMIT_GLOBAL_HOUR) {
    return jsonResponse({ ok: false, error: "service_busy" }, 503, { "Retry-After": "1800" });
  }
  if (ipHour > RATE_LIMIT_IP_HOUR || ipDay > RATE_LIMIT_IP_DAY || devDay > RATE_LIMIT_DEVICE_DAY) {
    return jsonResponse({ ok: false, error: "rate_limited" }, 429, { "Retry-After": "3600" });
  }

  const logText = typeof data.log === "string" ? data.log.slice(0, MAX_LOG_CHARS) : "";
  const summary = typeof data.summary === "string" ? data.summary.slice(0, 8000) : "";
  const suspectedPatch = extractSuspectedPatch(summary, logText);
  const fingerprint = await computeFingerprint(type, summary, message, suspectedPatch);
  const id = "ZX-" + (await sha256Hex(`${ts}|${deviceHash}|${nonce}`)).slice(0, 6).toUpperCase();

  const report = {
    id,
    type,
    message,
    contact: typeof data.contact === "string" ? data.contact.trim().slice(0, MAX_CONTACT_LEN) : "",
    appVersion: typeof data.appVersion === "string" ? data.appVersion : "unknown",
    patchVersion: typeof data.patchVersion === "string" ? data.patchVersion : "unknown",
    device: typeof data.device === "string" ? data.device : "unknown",
    androidVersion: typeof data.androidVersion === "string" ? data.androidVersion : "unknown",
    summary,
    logText,
    suspectedPatch,
    fingerprint,
  };

  // Optional dry-run preview so reporters can inspect the exact redacted public Issue before sending.
  if (data.preview === true) {
    return jsonResponse({
      ok: true,
      preview: true,
      id,
      publicIssue: buildPublicIssuePayload(report),
    });
  }

  // Layer 3a: Same-device silent duplicate drop (24h window)
  // NOTE: selfDupKey is written ONLY AFTER at least one destination confirms delivery,
  // so transient 503 outages never poison deduplication and block legitimate retries.
  const selfDupKey = `dup:self:${deviceHash.slice(0, 16)}:${fingerprint}`;
  const prevSelfId = await storeGet(env, selfDupKey);
  if (prevSelfId) {
    return jsonResponse({ ok: true, id: prevSelfId, duplicate: true }, 200);
  }

  const githubConfigured = Boolean(env.GITHUB_TOKEN);
  const telegramConfigured = Boolean(env.TELEGRAM_BOT_TOKEN && env.TELEGRAM_CHAT_ID);
  const hasConfiguredTarget = githubConfigured || telegramConfigured;

  // Layer 3b: Cross-device crash deduplication (30-day window)
  const issueKey = `issue:${fingerprint}`;
  const existingRaw = type === "bug" ? await storeGet(env, issueKey) : null;
  if (existingRaw) {
    let existing = null;
    try {
      existing = JSON.parse(existingRaw);
    } catch {
      existing = null;
    }
    if (existing && existing.number) {
      const nextCount = (existing.count || 1) + 1;
      let ghOk = false;
      let tgOk = false;
      if (nextCount <= MAX_DUP_COMMENTS_PER_ISSUE) {
        try {
          ghOk = await commentGitHubIssue(env, existing.number, report, nextCount);
        } catch (err) {
          console.error("GitHub duplicate comment failed:", err);
        }
      } else {
        // Comment cap reached intentionally; existing issue already tracks this crash.
        ghOk = true;
      }
      try {
        tgOk = await notifyTelegram(env, report, existing.url, nextCount);
      } catch (err) {
        console.error("Telegram duplicate delivery failed:", err);
      }
      if (hasConfiguredTarget && !ghOk && !tgOk) {
        return jsonResponse(
          {
            ok: false,
            error: "delivery_failed",
            retryable: true,
            id,
            delivery: { github: false, telegram: false },
          },
          503,
        );
      }
      existing.count = nextCount;
      await storePut(env, issueKey, JSON.stringify(existing), 30 * 86400);
      await storePut(env, selfDupKey, id, 86400);
      return jsonResponse({
        ok: true,
        id,
        duplicate: true,
        issueNumber: existing.number,
        issueUrl: existing.url,
        delivery: { github: ghOk, telegram: tgOk },
      });
    }
  }

  let issue = null;
  let githubDelivered = false;
  try {
    issue = await createGitHubIssue(env, report);
    githubDelivered = Boolean(issue);
  } catch (err) {
    // Still deliver to Telegram even if GitHub fails.
    console.error("GitHub issue creation failed:", err);
  }

  const issueUrl = issue?.html_url || "";
  const issueNumber = issue?.number || 0;
  if (type === "bug" && issueNumber > 0) {
    await storePut(
      env,
      issueKey,
      JSON.stringify({ number: issueNumber, url: issueUrl, count: 1 }),
      30 * 86400,
    );
  }

  let telegramDelivered = false;
  try {
    telegramDelivered = await notifyTelegram(env, report, issueUrl, 1);
  } catch (err) {
    console.error("Telegram delivery failed:", err);
  }

  if (hasConfiguredTarget && !githubDelivered && !telegramDelivered) {
    return jsonResponse(
      {
        ok: false,
        error: "delivery_failed",
        retryable: true,
        id,
        delivery: { github: false, telegram: false },
      },
      503,
    );
  }

  await storePut(env, selfDupKey, id, 86400);

  return jsonResponse({
    ok: true,
    id,
    duplicate: false,
    issueNumber,
    issueUrl,
    delivery: { github: githubDelivered, telegram: telegramDelivered },
  });
}

export function resetMemoryStoreForTests() {
  memoryStore.clear();
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (request.method === "GET" && url.pathname === "/health") {
      return jsonResponse({
        ok: true,
        service: "zaxor-feedback-gateway",
        acceptReports: String(env.ACCEPT_REPORTS ?? "true").toLowerCase() !== "false",
        githubConfigured: Boolean(env.GITHUB_TOKEN),
        telegramConfigured: Boolean(env.TELEGRAM_BOT_TOKEN && env.TELEGRAM_CHAT_ID),
        kvBound: Boolean(env.FEEDBACK_KV),
      });
    }
    if (request.method === "POST" && url.pathname === "/v1/report") {
      return handleReportRequest(request, env);
    }
    return jsonResponse({ ok: false, error: "not_found" }, 404);
  },
};
