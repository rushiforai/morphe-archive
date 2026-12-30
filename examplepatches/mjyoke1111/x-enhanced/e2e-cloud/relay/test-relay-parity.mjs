import http from "node:http";
import { spawn, spawnSync } from "node:child_process";
import { mkdirSync, readFileSync, writeFileSync } from "node:fs";
import { join, resolve } from "node:path";
import { pathToFileURL } from "node:url";

const REPO_ROOT = resolve(".");
const OUT_DIR = resolve(process.env.OUT_DIR ?? "e2e-cloud/out/relay");
mkdirSync(OUT_DIR, { recursive: true });

// 1. Start ephemeral local HTTP mock upstream server (no internet needed)
const recordedRequests = [];
const mockServer = http.createServer((req, res) => {
  const chunks = [];
  req.on("data", (c) => chunks.push(c));
  req.on("end", () => {
    const bodyText = Buffer.concat(chunks).toString("utf8");
    const intendedUrl = req.headers["x-mock-intended-url"] || req.url;
    let forwardedHeaders = {};
    try {
      const pairs = JSON.parse(String(req.headers["x-mock-forwarded-headers"] || "[]"));
      for (const [k, v] of pairs) forwardedHeaders[String(k).toLowerCase()] = String(v);
    } catch {
      forwardedHeaders = {};
    }

    const reqUrl = new URL(req.url, "http://127.0.0.1");
    const entry = {
      intendedUrl: String(intendedUrl),
      method: req.method,
      path: reqUrl.pathname + reqUrl.search,
      forwardedHeaders,
      bodyText,
    };
    recordedRequests.push(entry);

    if (reqUrl.pathname === "/redirect-rel") {
      res.writeHead(302, { Location: "/i/flow/login", "content-type": "text/plain" });
      res.end("redirect");
      return;
    }
    if (reqUrl.pathname === "/stream") {
      res.writeHead(200, { "content-type": "text/event-stream" });
      res.end("data: ping\n\n");
      return;
    }
    res.writeHead(200, { "content-type": "application/json" });
    res.end(JSON.stringify({ upstream: true, intendedUrl: entry.intendedUrl, method: entry.method }));
  });
});

await new Promise((resolveListen) => mockServer.listen(0, "127.0.0.1", resolveListen));
const mockPort = mockServer.address().port;
const MOCK_UPSTREAM_URL = `http://127.0.0.1:${mockPort}`;

const origFetch = globalThis.fetch;

async function withMockUpstreamFetch(fn) {
  globalThis.fetch = async (input, init = {}) => {
    const urlStr = input instanceof Request ? input.url : String(input);
    if (urlStr.startsWith(MOCK_UPSTREAM_URL) || urlStr.startsWith("http://127.0.0.1:")) {
      return origFetch(input, init);
    }
    const parsed = new URL(urlStr);
    const hdrs = new Headers(init.headers ?? (input instanceof Request ? input.headers : undefined));
    const pairs = Array.from(hdrs.entries());
    const proxyHeaders = new Headers();
    proxyHeaders.set("x-mock-intended-url", urlStr);
    proxyHeaders.set("x-mock-forwarded-headers", JSON.stringify(pairs));
    if (hdrs.has("content-type")) proxyHeaders.set("content-type", hdrs.get("content-type"));

    let body = init.body;
    if (body instanceof ReadableStream) {
      body = await new Response(body).text();
    }
    return origFetch(`${MOCK_UPSTREAM_URL}${parsed.pathname}${parsed.search}`, {
      method: init.method ?? (input instanceof Request ? input.method : "GET"),
      headers: proxyHeaders,
      body,
      redirect: init.redirect ?? "manual",
    });
  };
  try {
    return await fn();
  } finally {
    globalThis.fetch = origFetch;
  }
}

// 2. Load Cloudflare Worker and AWS Lambda handlers
const cfWorker = (await import(pathToFileURL(join(REPO_ROOT, "scripts/withheld-relay/cloudflare_worker.js")).href)).default;
const awsLambda = await import(pathToFileURL(join(REPO_ROOT, "scripts/withheld-relay/aws_lambda_relay.mjs")).href);

// 3. Boot real Deno HTTP server running scripts/withheld-relay/deno_relay.ts
const denoRunnerPath = join(REPO_ROOT, "e2e-cloud/relay/deno-runner.ts");
const denoRelayPath = join(REPO_ROOT, "scripts/withheld-relay/deno_relay.ts");

let denoProc = null;
let denoBaseUrl = null;
let denoBootError = null;

try {
  denoProc = spawn(
    "deno",
    ["run", "--allow-net", "--allow-read", "--allow-env", denoRunnerPath, denoRelayPath],
    {
      env: { ...process.env, MOCK_UPSTREAM_URL },
      stdio: ["ignore", "pipe", "pipe"],
    },
  );
  denoBaseUrl = await new Promise((resolveReady, rejectReady) => {
    let stderrBuf = "";
    const timer = setTimeout(() => rejectReady(new Error(`Deno boot timeout. stderr=${stderrBuf}`)), 25_000);
    denoProc.stdout.on("data", (chunk) => {
      const s = chunk.toString("utf8");
      const m = /READY\s+(\d+)/.exec(s);
      if (m) {
        clearTimeout(timer);
        resolveReady(`http://127.0.0.1:${m[1]}`);
      }
    });
    denoProc.stderr.on("data", (chunk) => {
      stderrBuf += chunk.toString("utf8");
    });
    denoProc.on("exit", (code) => {
      clearTimeout(timer);
      rejectReady(new Error(`Deno exited early with ${code}. stderr=${stderrBuf}`));
    });
  });
} catch (err) {
  denoBootError = err?.message || String(err);
}

async function invokeCloudflare(sc) {
  recordedRequests.length = 0;
  const url = `https://relay.example.workers.dev${sc.path}`;
  const req = new Request(url, {
    method: sc.method || "GET",
    headers: sc.headers || {},
    body: sc.body ?? undefined,
  });
  Object.defineProperty(req, "cf", { value: { colo: "IAD", country: "US" } });
  const resp = await withMockUpstreamFetch(() => cfWorker.fetch(req));
  const respBody = await resp.text();
  const hdrs = {};
  for (const [k, v] of resp.headers.entries()) hdrs[k.toLowerCase()] = v;
  return {
    status: resp.status,
    headers: hdrs,
    bodyText: respBody,
    upstreamCalls: [...recordedRequests],
  };
}

async function invokeLambda(sc) {
  recordedRequests.length = 0;
  const u = new URL(`https://relay.example.on.aws${sc.path}`);
  const event = {
    requestContext: { http: { method: sc.method || "GET" } },
    rawPath: u.pathname,
    rawQueryString: u.search ? u.search.slice(1) : "",
    headers: sc.headers || {},
    cookies: sc.cookies || [],
    body: sc.body ?? null,
    isBase64Encoded: false,
  };
  const out = await withMockUpstreamFetch(() => awsLambda.handler(event));
  const hdrs = {};
  for (const [k, v] of Object.entries(out.headers || {})) hdrs[k.toLowerCase()] = String(v);
  return {
    status: out.statusCode,
    headers: hdrs,
    bodyText: typeof out.body === "string" ? out.body : "",
    upstreamCalls: [...recordedRequests],
  };
}

async function invokeDeno(sc) {
  if (!denoBaseUrl) {
    return { status: -1, headers: {}, bodyText: denoBootError || "Deno unavailable", upstreamCalls: [] };
  }
  recordedRequests.length = 0;
  const hdrs = new Headers(sc.headers || {});
  if (sc.cookies?.length && !hdrs.has("cookie")) {
    hdrs.set("cookie", sc.cookies.join("; "));
  }
  const resp = await origFetch(`${denoBaseUrl}${sc.path}`, {
    method: sc.method || "GET",
    headers: hdrs,
    body: sc.body ?? undefined,
    redirect: "manual",
  });
  const bodyText = await resp.text();
  const respHdrs = {};
  for (const [k, v] of resp.headers.entries()) respHdrs[k.toLowerCase()] = v;
  return {
    status: resp.status,
    headers: respHdrs,
    bodyText,
    upstreamCalls: [...recordedRequests],
  };
}

// 4. End-user & security scenarios derived from docs/withheld_bypass_relay.md
const SCENARIOS = [
  {
    id: "health_endpoint",
    description: "Health endpoint GET /__relay_health documented in docs/withheld_bypass_relay.md returns 200 JSON locally without hitting X upstream",
    path: "/__relay_health",
    assert(res) {
      if (res.status !== 200) return `expected 200, got ${res.status}`;
      if (res.upstreamCalls.length !== 0) return `leaked health check to upstream ${res.upstreamCalls[0]?.intendedUrl}`;
      try {
        const j = JSON.parse(res.bodyText);
        if (!j.ok) return `health JSON missing ok:true (${res.bodyText})`;
      } catch {
        return `health endpoint did not return JSON (${res.bodyText.slice(0, 80)})`;
      }
      return null;
    },
  },
  {
    id: "allowed_api_x",
    description: "Forwards allowed api.x.com request",
    path: "/graphql/UserByScreenName?variables=%7B%7D",
    headers: { "x-relay-target-host": "api.x.com", authorization: "Bearer test-token" },
    assert(res) {
      if (res.status !== 200) return `expected 200, got ${res.status}`;
      if (res.upstreamCalls[0]?.intendedUrl !== "https://api.x.com/graphql/UserByScreenName?variables=%7B%7D") {
        return `unexpected upstream URL ${res.upstreamCalls[0]?.intendedUrl}`;
      }
      return null;
    },
  },
  {
    id: "allowed_video_twimg",
    description: "Forwards allowed video.twimg.com media segment",
    path: "/ext_tw_video/123/pu/vid/avc1/720x1280/clip.mp4",
    headers: { "x-relay-target-host": "video.twimg.com" },
    assert: (res) => (res.status === 200 ? null : `expected 200, got ${res.status}`),
  },
  {
    id: "allowed_pbs_twimg",
    description: "Forwards documented supported domain pbs.twimg.com (docs/withheld_bypass_relay.md)",
    path: "/media/photo.jpg?format=png",
    headers: { "x-relay-target-host": "pbs.twimg.com" },
    assert: (res) => (res.status === 200 ? null : `expected 200 per docs, got ${res.status} (${res.bodyText})`),
  },
  {
    id: "allowed_ton_twimg",
    description: "Forwards documented supported domain ton.twimg.com (docs/withheld_bypass_relay.md)",
    path: "/ton/data/blob.json",
    headers: { "x-relay-target-host": "ton.twimg.com" },
    assert: (res) => (res.status === 200 ? null : `expected 200 per docs, got ${res.status} (${res.bodyText})`),
  },
  {
    id: "allowed_subdomain",
    description: "Forwards allowed *.x.com subdomain",
    path: "/1.1/account/settings.json",
    headers: { "x-relay-target-host": "abs.x.com" },
    assert: (res) => (res.status === 200 ? null : `expected 200, got ${res.status}`),
  },
  {
    id: "blocked_evil_host",
    description: "Rejects arbitrary non-X host with 403",
    path: "/steal",
    headers: { "x-relay-target-host": "evil.example.com" },
    assert: (res) => (res.status === 403 && res.upstreamCalls.length === 0 ? null : `expected 403 without upstream call, got ${res.status}`),
  },
  {
    id: "blocked_suffix_spoof",
    description: "Rejects suffix-spoofed domain evil-x.com with 403",
    path: "/steal",
    headers: { "x-relay-target-host": "evil-x.com" },
    assert: (res) => (res.status === 403 && res.upstreamCalls.length === 0 ? null : `expected 403, got ${res.status}`),
  },
  {
    id: "blocked_ssrf_loopback",
    description: "Blocks SSRF to loopback 127.0.0.1 with 403",
    path: "/admin",
    headers: { "x-relay-target-host": "127.0.0.1" },
    assert: (res) => (res.status === 403 && res.upstreamCalls.length === 0 ? null : `expected 403, got ${res.status}`),
  },
  {
    id: "blocked_ssrf_metadata",
    description: "Blocks SSRF to cloud metadata 169.254.169.254 with 403",
    path: "/latest/meta-data/",
    headers: { "x-relay-target-host": "169.254.169.254" },
    assert: (res) => (res.status === 403 && res.upstreamCalls.length === 0 ? null : `expected 403, got ${res.status}`),
  },
  {
    id: "blocked_whitespace_host",
    description: "Blocks whitespace/CRLF host smuggling with 403",
    path: "/",
    headers: { "x-relay-target-host": "api.x.com evil.com" },
    assert: (res) => (res.status === 403 && res.upstreamCalls.length === 0 ? null : `expected 403, got ${res.status}`),
  },
  {
    id: "privacy_header_stripping",
    description: "Strips client IP and forwarding headers (cf-connecting-ip, x-forwarded-*, true-client-ip, x-real-ip, x-relay-target-host)",
    path: "/2/timeline.json",
    headers: {
      "x-relay-target-host": "api.x.com",
      "cf-connecting-ip": "203.0.113.10",
      "x-forwarded-for": "203.0.113.10",
      "x-forwarded-host": "relay.attacker.test",
      "x-forwarded-proto": "https",
      "true-client-ip": "203.0.113.10",
      "x-real-ip": "203.0.113.10",
      "x-amzn-trace-id": "Root=1-test",
    },
    assert(res) {
      if (res.status !== 200) return `expected 200, got ${res.status}`;
      const sent = res.upstreamCalls[0]?.forwardedHeaders || {};
      const leaked = [
        "x-relay-target-host",
        "cf-connecting-ip",
        "x-forwarded-for",
        "x-forwarded-host",
        "x-forwarded-proto",
        "true-client-ip",
        "x-real-ip",
        "x-amzn-trace-id",
      ].filter((h) => h in sent);
      return leaked.length === 0 ? null : `leaked client privacy header(s) upstream: ${leaked.join(", ")}`;
    },
  },
  {
    id: "redirect_location_rewrite",
    description: "Rewrites relative 302 Location header (/i/flow/login) to absolute https://api.x.com/i/flow/login",
    path: "/redirect-rel",
    headers: { "x-relay-target-host": "api.x.com" },
    assert(res) {
      if (res.status !== 302) return `expected 302, got ${res.status}`;
      const loc = res.headers["location"];
      return loc === "https://api.x.com/i/flow/login"
        ? null
        : `expected rewritten location https://api.x.com/i/flow/login, got ${JSON.stringify(loc)}`;
    },
  },
  {
    id: "post_body_and_cookie_forwarding",
    description: "Forwards POST JSON body and X session auth/cookie headers cleanly",
    method: "POST",
    path: "/1.1/statuses/update.json",
    headers: {
      "x-relay-target-host": "api.x.com",
      "content-type": "application/json",
      authorization: "Bearer user-session",
    },
    cookies: ["auth_token=abc123", "ct0=def456"],
    body: JSON.stringify({ status: "hello" }),
    assert(res) {
      if (res.status !== 200) return `expected 200, got ${res.status}`;
      const call = res.upstreamCalls[0];
      if (!call || call.bodyText !== '{"status":"hello"}') return `body mismatch: ${call?.bodyText}`;
      return null;
    },
  },
];

// 5. Static config & deploy script checks
const configChecks = [];
try {
  const wranglerRaw = readFileSync(join(REPO_ROOT, "scripts/withheld-relay/wrangler.jsonc"), "utf8");
  const stripped = wranglerRaw.replace(/\/\/.*$/gm, "").replace(/\/\*[\s\S]*?\*\//g, "");
  const parsed = JSON.parse(stripped);
  const region = parsed?.placement?.region || "";
  configChecks.push({
    name: "wrangler_us_placement",
    ok: region === "aws:us-east-1",
    detail: `placement.region=${region}`,
  });
} catch (err) {
  configChecks.push({ name: "wrangler_us_placement", ok: false, detail: String(err) });
}

const bashCheck = spawnSync("bash", ["-n", join(REPO_ROOT, "scripts/withheld-relay/deploy_aws_lambda.sh")], {
  encoding: "utf8",
});
configChecks.push({
  name: "deploy_aws_lambda_sh_syntax",
  ok: bashCheck.status === 0,
  detail: bashCheck.stderr || "syntax ok",
});

// 6. Execute scenario matrix across all 3 runtimes
const matrix = [];
const findings = [];

for (const sc of SCENARIOS) {
  const cf = await invokeCloudflare(sc);
  const lambda = await invokeLambda(sc);
  const deno = await invokeDeno(sc);

  const cfErr = sc.assert(cf);
  const lambdaErr = sc.assert(lambda);
  const denoErr = sc.assert(deno);

  const allSameStatus = cf.status === lambda.status && lambda.status === deno.status;
  const ok = !cfErr && !lambdaErr && !denoErr && allSameStatus;

  matrix.push({
    id: sc.id,
    description: sc.description,
    ok,
    cloudflare: { status: cf.status, error: cfErr },
    awsLambda: { status: lambda.status, error: lambdaErr },
    denoDeploy: { status: deno.status, error: denoErr },
  });

  if (!ok) {
    findings.push({
      severity: "high",
      category: "cross-surface-parity",
      title: `Relay parity/contract mismatch on "${sc.id}"`,
      details: [
        sc.description,
        `Cloudflare Worker: status=${cf.status} (${cfErr || "ok"})`,
        `AWS Lambda: status=${lambda.status} (${lambdaErr || "ok"})`,
        `Deno Deploy: status=${deno.status} (${denoErr || "ok"})`,
      ].join(" | "),
    });
  }
}

for (const cc of configChecks) {
  if (!cc.ok) {
    findings.push({
      severity: "high",
      category: "relay-config",
      title: `Relay config check failed: ${cc.name}`,
      details: cc.detail,
    });
  }
}

if (denoProc) denoProc.kill("SIGTERM");
mockServer.close();

const passedScenarios = matrix.filter((m) => m.ok).length;
const failedScenarios = matrix.length - passedScenarios;

const report = {
  generatedAt: new Date().toISOString(),
  denoAvailable: Boolean(denoBaseUrl),
  denoBootError,
  configChecks,
  totalScenarios: matrix.length,
  passedScenarios,
  failedScenarios,
  matrix,
  findings,
};

writeFileSync(join(OUT_DIR, "relay-report.json"), JSON.stringify(report, null, 2));

const mdLines = [
  "### Withheld Relay 3-Runtime Cross-Surface Parity",
  "",
  `Passed ${passedScenarios}/${matrix.length} scenarios across Cloudflare Worker, AWS Lambda, and Deno Deploy.`,
  "",
  "| Scenario | Cloudflare Worker | AWS Lambda | Deno Deploy |",
  "|---|---|---|---|",
  ...matrix.map(
    (m) =>
      `| \`${m.id}\` | ${m.cloudflare.error ? `FAIL (${m.cloudflare.status}: ${m.cloudflare.error})` : `PASS (${m.cloudflare.status})`} | ${m.awsLambda.error ? `FAIL (${m.awsLambda.status}: ${m.awsLambda.error})` : `PASS (${m.awsLambda.status})`} | ${m.denoDeploy.error ? `FAIL (${m.denoDeploy.status}: ${m.denoDeploy.error})` : `PASS (${m.denoDeploy.status})`} |`
  ),
];

writeFileSync(join(OUT_DIR, "relay-report.md"), mdLines.join("\n"));
console.log(mdLines.join("\n"));

if (failedScenarios > 0 || configChecks.some((c) => !c.ok)) {
  process.exitCode = 1;
}
