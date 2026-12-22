import { lookup } from "node:dns/promises";
import { createServer, request as httpRequest } from "node:http";
import { connect, isIP, type Socket } from "node:net";
import { logger } from "./logger.ts";

const log = logger.child({ component: "public-proxy" });

export class PublicNetworkProxy {
  private checkedHosts = new Map<
    string,
    { addresses: Address[]; until: number }
  >();
  private constructor(private server: ReturnType<typeof createServer>) {}

  /** Carry an audio link's validated addresses over to the very next
   * connection. Both HTTP and CONNECT dial these numeric addresses. */
  async checkAudioLink(url: URL) {
    this.checkedHosts.delete(url.hostname);
    const addresses = await assertPublicUrl(url);
    if (this.checkedHosts.size >= 64)
      this.checkedHosts.delete(this.checkedHosts.keys().next().value!);
    this.checkedHosts.set(url.hostname, {
      addresses,
      until: performance.now() + 1_000,
    });
  }

  private async connectionAddresses(hostname: string) {
    const checked = this.checkedHosts.get(hostname);
    if (checked) {
      this.checkedHosts.delete(hostname);
      if (performance.now() < checked.until) return checked.addresses;
    }
    return publicAddresses(hostname);
  }

  static async start() {
    const server = createServer(async (request, response) => {
      try {
        const url = new URL(request.url!);
        if (url.protocol !== "http:")
          throw new Error("Unsupported proxy protocol");
        const target = (await proxy.connectionAddresses(url.hostname))[0]!;
        const upstream = httpRequest(
          {
            host: target.address,
            family: target.family,
            port: url.port || 80,
            method: request.method,
            path: `${url.pathname}${url.search}`,
            headers: { ...request.headers, host: url.host },
          },
          (result) => {
            response.writeHead(result.statusCode ?? 502, result.headers);
            result.pipe(response);
          },
        );
        upstream.on("error", () => response.destroy());
        request.on("error", () => upstream.destroy());
        response.on("close", () => upstream.destroy());
        request.pipe(upstream);
      } catch {
        response.writeHead(403).end();
      }
    });
    server.on("connect", async (request, client, head) => {
      try {
        const url = new URL(`http://${request.url}`);
        // Stops opening the tunnel if the client goes away meanwhile.
        const gone = new AbortController();
        client.on("error", () => gone.abort());
        client.on("close", () => gone.abort());
        const addresses = await proxy.connectionAddresses(url.hostname);
        const upstream = await connectFirst(
          addresses,
          Number(url.port || 443),
          gone.signal,
        ).catch(() => undefined);
        if (!upstream)
          return void client.end("HTTP/1.1 502 Bad Gateway\r\n\r\n");
        if (gone.signal.aborted) return void upstream.destroy();
        upstream.on("error", () => client.destroy());
        upstream.on("close", () => client.destroy());
        client.on("error", () => upstream.destroy());
        client.on("close", () => upstream.destroy());
        client.write("HTTP/1.1 200 Connection Established\r\n\r\n");
        if (head.length) upstream.write(head);
        upstream.pipe(client);
        client.pipe(upstream);
      } catch {
        client.end("HTTP/1.1 403 Forbidden\r\n\r\n");
      }
    });
    const proxy = new PublicNetworkProxy(server);
    await new Promise<void>((resolve, reject) => {
      server.once("error", reject);
      server.listen(0, "127.0.0.1", resolve);
    });
    const address = server.address();
    log.info(
      {
        event: "started",
        port: address && typeof address !== "string" ? address.port : undefined,
      },
      "Public network proxy started",
    );
    return proxy;
  }

  get url() {
    const address = this.server.address();
    if (!address || typeof address === "string")
      throw new Error("Network proxy is not listening");
    return `http://127.0.0.1:${address.port}`;
  }

  close() {
    return new Promise<void>((resolve, reject) =>
      this.server.close((error) => {
        if (error) return reject(error);
        log.info({ event: "stopped" }, "Public network proxy stopped");
        resolve();
      }),
    );
  }
}

type Address = { address: string; family: number };

export async function assertPublicUrl(url: URL) {
  if (url.username || url.password)
    throw new Error("Credentials in URLs are not allowed");
  if (url.protocol !== "http:" && url.protocol !== "https:")
    throw new Error("Only HTTP and HTTPS URLs are allowed");
  return publicAddresses(url.hostname);
}

async function publicAddresses(hostname: string): Promise<Address[]> {
  hostname = hostname.replace(/^\[|\]$/g, "");
  if (hostname === "localhost" || hostname.endsWith(".localhost"))
    throw new Error("Local URLs are not allowed");
  const addresses = isIP(hostname)
    ? [{ address: hostname, family: isIP(hostname) }]
    : await lookup(hostname, { all: true, verbatim: true });
  if (!addresses.length || addresses.some(({ address }) => !publicIp(address)))
    throw new Error("Private or reserved network destinations are not allowed");
  return addresses;
}

const connectAttemptMs = 5_000;
const connectTotalMs = 15_000;

/**
 * A connection to the first of a host's addresses that takes one. They have
 * all passed the check, and the first need not be reachable: a host with no
 * IPv6 route is still given IPv6 addresses, sometimes ahead of the others.
 */
export async function connectFirst(
  addresses: Address[],
  port: number,
  signal?: AbortSignal,
) {
  const deadline = Date.now() + connectTotalMs;
  let failure: unknown = new Error("No address to connect to");
  for (const { address, family } of addresses) {
    if (signal?.aborted || Date.now() >= deadline) break;
    try {
      return await new Promise<Socket>((resolve, reject) => {
        const socket = connect({ host: address, family, port });
        const fail = (error: Error) => {
          clearTimeout(timer);
          signal?.removeEventListener("abort", cancel);
          socket.destroy();
          reject(error);
        };
        const cancel = () => fail(new Error("Connection cancelled"));
        const timer = setTimeout(
          () => fail(new Error("Connection timed out")),
          Math.min(connectAttemptMs, deadline - Date.now()),
        );
        signal?.addEventListener("abort", cancel, { once: true });
        socket.once("error", fail);
        socket.once("connect", () => {
          clearTimeout(timer);
          signal?.removeEventListener("abort", cancel);
          socket.off("error", fail);
          resolve(socket);
        });
      });
    } catch (error) {
      failure = error;
    }
  }
  throw failure;
}

export function publicIp(address: string) {
  if (!address.includes(":")) {
    const parts = address.split(".").map(Number);
    if (
      parts.length !== 4 ||
      parts.some(
        (value) => !Number.isInteger(value) || value < 0 || value > 255,
      )
    )
      return false;
    const [a, b, c] = parts;
    return !(
      a === 0 ||
      a === 10 ||
      a === 127 ||
      (a === 100 && b! >= 64 && b! <= 127) ||
      (a === 169 && b === 254) ||
      (a === 172 && b! >= 16 && b! <= 31) ||
      (a === 192 && b === 0 && c === 0) ||
      (a === 192 && b === 0 && c === 2) ||
      (a === 192 && b === 88 && c === 99) ||
      (a === 192 && b === 168) ||
      (a === 198 && (b === 18 || b === 19)) ||
      (a === 198 && b === 51 && c === 100) ||
      (a === 203 && b === 0 && c === 113) ||
      a! >= 224
    );
  }
  const value = ipv6(address);
  if (value === undefined) return false;
  return ![
    ["::", 128],
    ["::1", 128],
    ["::", 96],
    ["::ffff:0:0", 96],
    ["64:ff9b::", 96],
    ["64:ff9b:1::", 48],
    ["100::", 64],
    ["2001::", 23],
    ["2001:db8::", 32],
    ["2002::", 16],
    ["3fff::", 20],
    ["5f00::", 16],
    ["fc00::", 7],
    ["fe80::", 10],
    ["ff00::", 8],
  ].some(([base, bits]) =>
    samePrefix(value, ipv6(String(base))!, Number(bits)),
  );
}

function samePrefix(value: bigint, base: bigint, bits: number) {
  const shift = BigInt(128 - bits);
  return value >> shift === base >> shift;
}

function ipv6(address: string) {
  if (!address.includes(":")) return;
  const [left, right = ""] = address.toLowerCase().split("::");
  if (address.split("::").length > 2) return;
  const parse = (part: string) =>
    part
      ? part.split(":").flatMap((value) => {
          if (!value.includes(".")) return [Number.parseInt(value, 16)];
          const bytes = value.split(".").map(Number);
          return [(bytes[0]! << 8) + bytes[1]!, (bytes[2]! << 8) + bytes[3]!];
        })
      : [];
  const before = parse(left!);
  const after = parse(right);
  const fill = address.includes("::") ? 8 - before.length - after.length : 0;
  const parts = [...before, ...Array(fill).fill(0), ...after];
  if (
    parts.length !== 8 ||
    parts.some(
      (value) => !Number.isInteger(value) || value < 0 || value > 0xffff,
    )
  )
    return;
  return parts.reduce((result, part) => (result << 16n) | BigInt(part), 0n);
}
