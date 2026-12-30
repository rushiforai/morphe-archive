// Deploy on Deno Deploy (https://dash.deno.com) — US/EU egress IP, zero VPN needed.
const ALLOWED_EXACT_HOSTS = new Set([
  "api.x.com",
  "api.twitter.com",
  "x.com",
  "twitter.com",
  "pscp.tv",
  "periscope.tv",
  "video.twimg.com",
  "pbs.twimg.com",
  "ton.twimg.com",
]);

const ALLOWED_SUFFIXES = [".x.com", ".twitter.com", ".pscp.tv", ".periscope.tv"];

const STRIP_REQ_HEADERS = new Set([
  "x-relay-target-host",
  "host",
  "connection",
  "keep-alive",
  "content-length",
  "true-client-ip",
  "x-real-ip",
  "cdn-loop",
]);

function isAllowedHost(host: string): boolean {
  if (!host || /\s/.test(host)) return false;
  if (ALLOWED_EXACT_HOSTS.has(host)) return true;
  return ALLOWED_SUFFIXES.some((suffix) => host.endsWith(suffix));
}

Deno.serve(async (req: Request): Promise<Response> => {
  const url = new URL(req.url);
  if (url.pathname === "/__relay_health") {
    return Response.json({
      ok: true,
      runtime: "deno-deploy",
      region: Deno.env.get("DENO_REGION") || null,
    });
  }

  const targetHost = (req.headers.get("x-relay-target-host") || "api.x.com").trim().toLowerCase();
  if (!isAllowedHost(targetHost)) {
    return new Response("Forbidden target host", { status: 403 });
  }

  const targetUrl = `https://${targetHost}${url.pathname}${url.search}`;
  const headers = new Headers();
  for (const [k, v] of req.headers.entries()) {
    const lower = k.toLowerCase();
    if (
      STRIP_REQ_HEADERS.has(lower) ||
      lower.startsWith("cf-") ||
      lower.startsWith("x-forwarded-") ||
      lower.startsWith("x-amzn-") ||
      lower.startsWith("cloudfront-")
    ) {
      continue;
    }
    headers.set(k, v);
  }
  headers.set("host", targetHost);

  const init: RequestInit = {
    method: req.method,
    headers,
    redirect: "manual",
  };
  if (req.method !== "GET" && req.method !== "HEAD") {
    init.body = req.body;
  }

  const upstream = await fetch(targetUrl, init);
  const respHeaders = new Headers(upstream.headers);
  const loc = respHeaders.get("location");
  if (loc) {
    try {
      respHeaders.set("location", new URL(loc, targetUrl).toString());
    } catch {}
  }

  return new Response(upstream.body, {
    status: upstream.status,
    statusText: upstream.statusText,
    headers: respHeaders,
  });
});
