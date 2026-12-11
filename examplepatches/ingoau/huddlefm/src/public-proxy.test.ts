import { expect, test } from "bun:test";
import { createServer } from "node:net";
import { connectFirst, publicIp } from "./public-proxy.ts";

test("rejects private and reserved addresses", () => {
  for (const address of [
    "127.0.0.1",
    "192.0.2.1",
    "198.18.0.1",
    "198.51.100.1",
    "203.0.113.1",
    "::1",
    "::ffff:127.0.0.1",
    "2001:db8::1",
    "fc00::1",
  ])
    expect(publicIp(address)).toBeFalse();
  expect(publicIp("1.1.1.1")).toBeTrue();
  expect(publicIp("2606:4700:4700::1111")).toBeTrue();
});

test("connects to the next address that can be reached", async () => {
  const server = createServer((socket) => socket.end("hello"));
  await new Promise<void>((resolve) => server.listen(0, "127.0.0.1", resolve));
  const { port } = server.address() as { port: number };
  try {
    // Nothing listens on IPv6, as on a host with no IPv6 route, nor on the
    // first IPv4 address.
    const socket = await connectFirst(
      [
        { address: "::1", family: 6 },
        { address: "127.0.0.2", family: 4 },
        { address: "127.0.0.1", family: 4 },
      ],
      port,
    );
    expect(socket.remoteAddress).toBe("127.0.0.1");
    socket.destroy();
    await expect(
      connectFirst([{ address: "127.0.0.2", family: 4 }], port),
    ).rejects.toThrow();
    // Gives up on a client that went away while connecting.
    const gone = new AbortController();
    const cancelled = connectFirst(
      [{ address: "127.0.0.1", family: 4 }],
      port,
      gone.signal,
    );
    gone.abort();
    await expect(cancelled).rejects.toThrow("cancelled");
  } finally {
    server.close();
  }
});
