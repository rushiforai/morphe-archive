import { afterEach, expect, test } from "bun:test";
import nodeDataChannel from "node-datachannel";
import { ChimeLink } from "./chime-link.ts";
import { decodeFrame, encodeFrame } from "./signaling.ts";
import { shareFormat } from "./video-format.ts";

const { PeerConnection } = nodeDataChannel;

type Subscribe = { duplex: string; videoDirection: string | undefined };

/**
 * A stand-in for Chime: a signaling WebSocket that answers JOIN and SUBSCRIBE,
 * with a real WebRTC peer behind it on loopback that counts the RTP it gets.
 */
function fakeChime(
  afterJoin: Uint8Array[] = [],
  subscribeAck: Promise<void> = Promise.resolve(),
  sendIndex: boolean | "after-offer" = true,
) {
  const received = { audio: 0, video: 0 };
  const joins: number[] = [];
  const subscribes: Subscribe[] = [];
  const protocols: string[] = [];
  const sendStreams: Record<string, unknown>[][] = [];
  const left = { leaves: 0, closed: 0 };
  let peer: InstanceType<typeof PeerConnection> | undefined;

  const answer = (offer: string) =>
    new Promise<string>((resolve) => {
      if (!peer) {
        peer = new PeerConnection("fake-chime", { iceServers: [] });
        peer.onTrack((track) =>
          track.onMessage((packet) => {
            if ((packet[1] ?? 0) >= 192 && (packet[1] ?? 0) <= 223) return;
            if (track.mid() === "0") received.audio++;
            else received.video++;
          }),
        );
      }
      const current = peer;
      let answered = false;
      const finish = () => {
        if (answered) return;
        answered = true;
        resolve(current.localDescription()!.sdp);
      };
      current.onLocalDescription((_sdp, type) => {
        if (type !== "answer") return;
        if (current.gatheringState() === "complete") finish();
      });
      current.onGatheringStateChange((state) => {
        if (state === "complete") finish();
      });
      // Chime is ICE-lite: it never starts connectivity checks, the client
      // does once it has the answer. Without the client's candidates this
      // peer cannot start them either, so it cannot begin DTLS before the
      // client knows its fingerprint.
      current.setRemoteDescription(
        offer.replace(/^a=candidate:.*\r\n/gm, ""),
        "offer",
      );
    });

  const server = Bun.serve({
    port: 0,
    hostname: "127.0.0.1",
    fetch(request, server) {
      protocols.push(request.headers.get("sec-websocket-protocol") ?? "");
      return server.upgrade(request, {
        headers: { "Sec-WebSocket-Protocol": "_aws_wt_session" },
      })
        ? undefined
        : new Response("upgrade failed", { status: 400 });
    },
    websocket: {
      async message(socket, data) {
        const frame = decodeFrame(new Uint8Array(data as Buffer)) as any;
        if (frame.type === "JOIN") {
          joins.push(Date.now());
          socket.send(
            encodeFrame("JOIN_ACK", {
              joinack: {
                turn_credentials: { username: "u", password: "p", uris: [] },
              },
            }),
          );
          if (sendIndex === true)
            socket.send(
              encodeFrame("INDEX", { index: { num_participants: 2 } }),
            );
          for (const frame of afterJoin) socket.send(frame);
        }
        if (frame.type === "SUBSCRIBE") {
          if (sendIndex === "after-offer")
            socket.send(
              encodeFrame("INDEX", { index: { num_participants: 2 } }),
            );
          const offer: string = frame.sub.sdp_offer;
          sendStreams.push(frame.sub.send_streams);
          const videoSection = offer.split(/^m=/m)[2] ?? "";
          subscribes.push({
            duplex: frame.sub.duplex,
            videoDirection: videoSection.match(
              /a=(sendrecv|sendonly|recvonly|inactive)/,
            )?.[1],
          });
          await subscribeAck;
          socket.send(
            encodeFrame("SUBSCRIBE_ACK", {
              suback: {
                duplex: frame.sub.duplex,
                sdp_answer: await answer(offer),
              },
            }),
          );
        }
        if (frame.type === "LEAVE") {
          left.leaves++;
          socket.send(encodeFrame("LEAVE_ACK"));
        }
      },
      close() {
        left.closed++;
      },
    },
  });

  return {
    url: `ws://127.0.0.1:${server.port}/control`,
    received,
    joins,
    subscribes,
    protocols,
    sendStreams,
    left,
    stop() {
      peer?.close();
      server.stop(true);
    },
  };
}

let cleanup: (() => void | Promise<void>)[] = [];
afterEach(async () => {
  for (const step of cleanup.reverse()) await step();
  cleanup = [];
});

async function until(check: () => boolean, timeoutMs = 10_000) {
  const deadline = Date.now() + timeoutMs;
  while (!check()) {
    if (Date.now() > deadline) throw new Error("Timed out waiting");
    await Bun.sleep(20);
  }
}

test("a display toggle renegotiates video on the live connection", async () => {
  const chime = fakeChime();
  cleanup.push(() => chime.stop());
  let videoChanges = 0;
  let reconnects = 0;
  const link = new ChimeLink(
    { MediaPlacement: { SignalingUrl: chime.url, AudioHostUrl: "audio" } },
    { AttendeeId: "bot", JoinToken: "token" },
    true,
    {
      log: () => {},
      onSignaling: () => {},
      onFrame: () => {},
      onConnected: (reconnect) => {
        if (reconnect) reconnects++;
      },
      onVideoChanged: () => videoChanges++,
      onPictureLoss: () => {},
      onTerminal: (code, reason) => {
        throw new Error(`terminal ${code}: ${reason}`);
      },
    },
    false,
  );
  cleanup.push(() => link.leave());
  await link.start();
  expect(link.sendingVideo).toBe(true);

  // Stream audio and a video access unit the way main.ts does.
  const payload = new Uint8Array(40).fill(1);
  const nal = Buffer.from([0x65, 1, 2, 3]);
  const pump = setInterval(() => {
    link.sendAudio(payload);
    link.sendVideo([nal], Date.now() * 90);
  }, 20);
  cleanup.push(() => clearInterval(pump));
  await until(() => chime.received.audio > 10 && chime.received.video > 10);

  link.setVideo(false);
  await until(() => videoChanges === 1);
  // Dropped node-datachannel track wrappers close their track when they are
  // collected, so collect now instead of whenever the GC gets to it.
  Bun.gc(true);
  expect(link.sendingVideo).toBe(false);
  const audioAtOff = chime.received.audio;
  const videoAtOff = chime.received.video;
  await Bun.sleep(300);
  expect(chime.received.audio).toBeGreaterThan(audioAtOff + 5);
  expect(chime.received.video).toBe(videoAtOff);

  link.setVideo(true);
  await until(() => videoChanges === 2);
  Bun.gc(true);
  expect(link.sendingVideo).toBe(true);
  await until(() => chime.received.video > videoAtOff + 5);

  // One JOIN for the whole session: the toggles never rebuilt the connection.
  expect(chime.joins).toHaveLength(1);
  expect(reconnects).toBe(0);
  expect(chime.subscribes).toEqual([
    { duplex: "DUPLEX", videoDirection: "sendrecv" },
    { duplex: "RX", videoDirection: "inactive" },
    { duplex: "DUPLEX", videoDirection: "sendrecv" },
  ]);
}, 30_000);

for (const index of [false, "after-offer"] as const)
  test(`joins and receives the initial attendee list with ${index ? "a late" : "no"} video index`, async () => {
    // Chime lists the attendees already in the meeting once, right after JOIN;
    // missing it leaves their volumes unattributed, so nobody ever ducks.
    const chime = fakeChime(
      [
        encodeFrame("AUDIO_STREAM_ID_INFO", {
          audio_stream_id_info: {
            streams: [{ audio_stream_id: 2, attendee_id: "person" }],
          },
        }),
      ],
      undefined,
      index,
    );
    cleanup.push(() => chime.stop());
    const events: string[] = [];
    const link = new ChimeLink(
      { MediaPlacement: { SignalingUrl: chime.url, AudioHostUrl: "audio" } },
      { AttendeeId: "bot", JoinToken: "token" },
      false,
      {
        log: () => {},
        onSignaling: () => events.push("signaling"),
        onFrame: (frame) => {
          const attendees = frame.audio_stream_id_info?.streams?.map(
            (stream) => stream.attendee_id,
          );
          if (attendees) events.push(`streams ${attendees.join(",")}`);
        },
        onConnected: () => events.push("connected"),
        onVideoChanged: () => {},
        onPictureLoss: () => {},
        onTerminal: (code, reason) => {
          throw new Error(`terminal ${code}: ${reason}`);
        },
      },
      false,
    );
    cleanup.push(() => link.leave());
    const started = link.start();
    // Chime need not publish an index before it receives the first offer.
    await until(() => chime.subscribes.length > 0, 3_000);
    await started;
    expect(events).toEqual(["signaling", "streams person", "connected"]);
  }, 30_000);

test("a screen share joins as the content attendee and offers its own size", async () => {
  const chime = fakeChime();
  cleanup.push(() => chime.stop());
  const format = shareFormat();
  // Like the JS SDK's content share: the same attendee and token with the
  // content modality on the end.
  const link = new ChimeLink(
    { MediaPlacement: { SignalingUrl: chime.url, AudioHostUrl: "audio" } },
    { AttendeeId: "bot#content", JoinToken: "token#content" },
    true,
    {
      log: () => {},
      onSignaling: () => {},
      onFrame: () => {},
      onConnected: () => {},
      onVideoChanged: () => {},
      onPictureLoss: () => {},
      onTerminal: (code, reason) => {
        throw new Error(`terminal ${code}: ${reason}`);
      },
    },
    false,
    format,
  );
  cleanup.push(() => link.leave());
  await link.start();
  expect(link.sendingVideo).toBe(true);
  expect(chime.protocols[0]).toContain("token#content");
  expect(chime.sendStreams[0]).toContainEqual(
    expect.objectContaining({
      media_type: "VIDEO",
      attendee_id: "bot#content",
      width: 1280,
      height: 720,
      framerate: 30,
      max_bitrate_kbps: format.maxKbps,
    }),
  );
}, 30_000);

test("a share stopped while it connects leaves, rather than staying in the meeting", async () => {
  // Holds the share joining until it has been stopped.
  const subscribeAck = Promise.withResolvers<void>();
  const chime = fakeChime([], subscribeAck.promise);
  cleanup.push(() => chime.stop());
  let connected = 0;
  const link = new ChimeLink(
    { MediaPlacement: { SignalingUrl: chime.url, AudioHostUrl: "audio" } },
    { AttendeeId: "bot#content", JoinToken: "token#content" },
    true,
    {
      log: () => {},
      onSignaling: () => {},
      onFrame: () => {},
      onConnected: () => connected++,
      onVideoChanged: () => {},
      onPictureLoss: () => {},
      onTerminal: (code, reason) => {
        throw new Error(`terminal ${code}: ${reason}`);
      },
    },
    false,
    shareFormat(),
  );
  cleanup.push(() => link.close());
  const started = link.start();
  // Video mode goes off again while the share is still joining.
  await until(() => chime.subscribes.length === 1);
  await link.leave();
  expect(chime.left.leaves).toBe(0);
  subscribeAck.resolve();
  await started;
  expect(chime.left.leaves).toBe(1);
  await until(() => chime.left.closed === 1);
  expect(link.connected).toBe(false);
  expect(connected).toBe(0);
  expect((link as any).watchdog).toBeUndefined();
}, 30_000);
