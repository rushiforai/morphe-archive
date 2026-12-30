// Deno runner for scripts/withheld-relay/deno_relay.ts against a local mock upstream.
// Starts a real loopback Deno.serve HTTP server so test-relay-parity.mjs sends real HTTP requests.
import { resolve, toFileUrl } from "https://deno.land/std@0.224.0/path/mod.ts";

const relayPath = resolve(Deno.args[0] ?? "scripts/withheld-relay/deno_relay.ts");
const mockUpstreamUrl = (Deno.env.get("MOCK_UPSTREAM_URL") ?? "").replace(/\/$/, "");
if (!mockUpstreamUrl) {
  console.error("MOCK_UPSTREAM_URL env var is required");
  Deno.exit(2);
}

const origServe = Deno.serve;
const origFetch = globalThis.fetch;

let capturedHandler: ((req: Request) => Response | Promise<Response>) | null = null;

// Intercept Deno.serve called by deno_relay.ts so we can attach to 127.0.0.1:0 and print its port.
(Deno as unknown as { serve: unknown }).serve = (
  arg1: unknown,
  arg2?: unknown,
) => {
  const handler = typeof arg1 === "function" ? arg1 : arg2;
  capturedHandler = handler as (req: Request) => Response | Promise<Response>;
  return origServe(
    {
      hostname: "127.0.0.1",
      port: 0,
      onListen: ({ port }) => {
        console.log(`READY ${port}`);
      },
    },
    capturedHandler,
  );
};

// Intercept outbound fetch from deno_relay.ts and route to our local mock upstream server.
globalThis.fetch = async (input: string | URL | Request, init?: RequestInit): Promise<Response> => {
  const reqObj = input instanceof Request ? input : null;
  const targetStr = reqObj ? reqObj.url : String(input);
  const parsed = new URL(targetStr);

  // Never hijack direct loopback calls to mockUpstreamUrl itself.
  if (targetStr.startsWith(mockUpstreamUrl)) {
    return origFetch(input, init);
  }

  const forwardedHeaders = new Headers(init?.headers ?? reqObj?.headers);
  const rawHeaderList: Array<[string, string]> = [];
  for (const [k, v] of forwardedHeaders.entries()) {
    rawHeaderList.push([k, v]);
  }

  const mockTarget = `${mockUpstreamUrl}${parsed.pathname}${parsed.search}`;
  const outHeaders = new Headers();
  outHeaders.set("x-mock-intended-url", targetStr);
  outHeaders.set("x-mock-forwarded-headers", JSON.stringify(rawHeaderList));
  if (forwardedHeaders.has("content-type")) {
    outHeaders.set("content-type", forwardedHeaders.get("content-type")!);
  }

  return origFetch(mockTarget, {
    method: init?.method ?? reqObj?.method ?? "GET",
    headers: outHeaders,
    body: init?.body ?? reqObj?.body,
    redirect: init?.redirect ?? "manual",
  });
};

await import(toFileUrl(relayPath).href);
if (!capturedHandler) {
  console.error("deno_relay.ts did not register a handler via Deno.serve");
  Deno.exit(1);
}
