import { expect, setSystemTime, test } from "bun:test";
import { ScrobbleDispatcher } from "./scrobbling.ts";
import { Store } from "./store.ts";

test("links Last.fm once as a global Slack user setting", async () => {
  const calls: URLSearchParams[] = [];
  const request = (async (_input, init) => {
    const body = new URLSearchParams(String(init?.body));
    calls.push(body);
    if (body.get("method") === "auth.getToken")
      return Response.json({ token: "request-token" });
    return Response.json({
      session: { name: "last-user", key: "session-key" },
    });
  }) as typeof fetch;
  const store = new Store(":memory:");
  const dispatcher = new ScrobbleDispatcher(
    store,
    { lastFmApiKey: "api-key", lastFmSharedSecret: "secret" },
    request,
  );
  expect(await dispatcher.beginLastFm("slack-user")).toContain(
    "token=request-token",
  );
  expect(await dispatcher.finishLastFm("slack-user")).toBe("last-user");
  expect(store.getUserScrobbling("slack-user")).toEqual(
    expect.objectContaining({
      lastFmUsername: "last-user",
      lastFmSessionKey: "session-key",
      lastFmEnabled: true,
    }),
  );
  expect(calls.map((call) => call.get("method"))).toEqual([
    "auth.getToken",
    "auth.getSession",
  ]);
  expect(
    calls.every((call) => call.get("api_sig")?.match(/^[a-f0-9]{32}$/)),
  ).toBeTrue();
  expect(calls.every((call) => !String(call).includes("secret"))).toBeTrue();
  store.close();
});

test.each([
  [
    14,
    "This token has not been authorized",
    "Authorize HuddleFM on Last.fm first, then press Continue again",
  ],
  [4, "Invalid authentication token supplied", "login expired; start again"],
  [15, "This token has expired", "login expired; start again"],
  [11, "Service Offline", "Service Offline"],
])(
  "explains Last.fm error %i when finishing a login",
  async (error, message, shown) => {
    let approved = false;
    const request = (async (_input, init) => {
      const method = new URLSearchParams(String(init?.body)).get("method");
      if (method === "auth.getToken")
        return Response.json({ token: "request-token" });
      return approved
        ? Response.json({ session: { name: "last-user", key: "session-key" } })
        : Response.json({ error, message }, { status: 403 });
    }) as typeof fetch;
    const store = new Store(":memory:");
    const dispatcher = new ScrobbleDispatcher(
      store,
      { lastFmApiKey: "api-key", lastFmSharedSecret: "secret" },
      request,
    );
    await dispatcher.beginLastFm("user");
    await expect(dispatcher.finishLastFm("user")).rejects.toThrow(shown);
    // The pending token is kept, so Continue works once it is approved.
    approved = true;
    expect(await dispatcher.finishLastFm("user")).toBe("last-user");
    store.close();
  },
);

test("disconnects saved scrobbling credentials", () => {
  const store = new Store(":memory:");
  store.connectLastFm("user", "last-user", "session-key");
  store.setListenBrainzToken("user", "lb-token", "lb-user");
  store.setListenBrainzEnabled("user", true);
  const dispatcher = new ScrobbleDispatcher(store, {});
  dispatcher.disconnectLastFm("user");
  dispatcher.disconnectListenBrainz("user");
  expect(dispatcher.settings("user")).toEqual({
    lastFmAvailable: false,
    lastFmConnected: false,
    lastFmUsername: undefined,
    lastFmEnabled: false,
    listenBrainzConnected: false,
    listenBrainzUsername: undefined,
    listenBrainzEnabled: false,
    huddleMixOptIn: true,
    huddleMixSources: ["added"],
    huddleMixUsable: ["added"],
    mode: "always",
    scrobbleOwnTracks: false,
    companionChannels: true,
    configured: false,
    enabledIntegration: false,
  });
  store.close();
});

test("sends now playing immediately and queues scrobbles at the listening threshold", async () => {
  const calls: { url: string; body: string }[] = [];
  const request = (async (input, init) => {
    calls.push({ url: String(input), body: String(init?.body) });
    if (String(input).includes("audioscrobbler")) {
      const method = new URLSearchParams(String(init?.body)).get("method");
      return Response.json(
        method === "track.scrobble"
          ? { scrobbles: { "@attr": { accepted: "1", ignored: "0" } } }
          : { nowplaying: { ignoredMessage: { code: "0" } } },
      );
    }
    return Response.json({ status: "ok" });
  }) as typeof fetch;
  const store = new Store(":memory:");
  store.connectLastFm("user", "last-user", "session-key");
  store.setListenBrainzToken("user", "lb-token", "lb-user");
  store.setListenBrainzEnabled("user", true);
  const dispatcher = new ScrobbleDispatcher(
    store,
    { lastFmApiKey: "api-key", lastFmSharedSecret: "secret" },
    request,
  );
  const playback = dispatcher.playback("huddle-session", "bot");
  playback.start(
    {
      id: "track",
      requesterId: "user",
      title: "Title",
      artist: "Artist, Featured Artist",
      album: "Album",
      duration: 40,
    },
    ["user", "bot"],
  );
  await until(() => calls.length === 2);
  for (const seconds of [5, 10, 15, 20]) playback.position(seconds);
  await until(
    () =>
      (
        store.db
          .query(
            "SELECT count(*) AS count FROM scrobbles WHERE status = 'sent'",
          )
          .get() as { count: number }
      ).count === 2,
  );

  const lastFmMethods = calls
    .filter((call) => call.url.includes("audioscrobbler"))
    .map((call) => new URLSearchParams(call.body).get("method"));
  const listenBrainzTypes = calls
    .filter((call) => call.url.includes("listenbrainz"))
    .map((call) => JSON.parse(call.body).listen_type);
  expect(lastFmMethods).toEqual(["track.updateNowPlaying", "track.scrobble"]);
  expect(listenBrainzTypes).toEqual(["playing_now", "single"]);
  expect(
    calls
      .filter((call) => call.url.includes("audioscrobbler"))
      .map((call) => new URLSearchParams(call.body).get("artist")),
  ).toEqual(["Artist, Featured Artist", "Artist, Featured Artist"]);
  expect(
    calls
      .filter((call) => call.url.includes("listenbrainz"))
      .map(
        (call) => JSON.parse(call.body).payload[0].track_metadata.artist_name,
      ),
  ).toEqual(["Artist, Featured Artist", "Artist, Featured Artist"]);
  store.close();
});

test("a looped track scrobbles once for every play", async () => {
  const store = new Store(":memory:");
  store.setListenBrainzToken("user", "token", "user");
  store.setListenBrainzEnabled("user", true);
  const dispatcher = new ScrobbleDispatcher(store, {}, (async () =>
    Response.json({ status: "ok" })) as unknown as typeof fetch);
  const track = {
    id: "track",
    requesterId: "user",
    title: "Title",
    artist: "Artist",
    duration: 600,
  };
  const listen = (
    playback: ReturnType<typeof dispatcher.playback>,
    from: number,
  ) => {
    for (let seconds = from + 5; seconds <= from + 300; seconds += 5)
      playback.position(seconds);
  };
  try {
    let playback = dispatcher.playback("session", "bot");
    for (const [play, start] of [
      [1, 1_000_000],
      [2, 2_000_000],
    ] as const) {
      setSystemTime(start);
      playback.start(track, ["user"], true, 0, true, play);
      listen(playback, 0);
      if (play === 2) break;
      // A loop finishes the track before starting it again.
      playback.finish();
    }
    // The same play, once scrobbled, does not scrobble again: not after
    // scrobbling is switched off and on, nor after a restart.
    playback.sessionEnabled("user");
    listen(playback, 300);
    setSystemTime(2_400_000);
    playback = dispatcher.playback("session", "bot");
    playback.start(track, ["user"], true, 300, false, 2);
    listen(playback, 300);
  } finally {
    setSystemTime();
  }
  await Bun.sleep(0);
  expect(
    store.db
      .query("SELECT play, listened_at FROM scrobbles ORDER BY play")
      .all(),
  ).toEqual([
    { play: 1, listened_at: 1000 },
    { play: 2, listened_at: 2000 },
  ]);
  store.close();
});

test("does not count seeks as listening time", async () => {
  const store = new Store(":memory:");
  store.setListenBrainzToken("user", "token", "user");
  store.setListenBrainzEnabled("user", true);
  const dispatcher = new ScrobbleDispatcher(store, {}, (async () =>
    Response.json({ status: "ok" })) as unknown as typeof fetch);
  const playback = dispatcher.playback("session", "bot");
  playback.start(
    {
      id: "track",
      requesterId: "user",
      title: "Title",
      artist: "Artist",
      duration: 60,
    },
    ["user"],
  );
  playback.position(5);
  playback.position(50);
  playback.position(55);
  await Bun.sleep(0);
  expect(
    store.db.query("SELECT count(*) AS count FROM scrobbles").get(),
  ).toEqual({ count: 0 });
  store.close();
});

test("one user connection applies to every huddle playback", async () => {
  let playingNow = 0;
  const store = new Store(":memory:");
  store.setListenBrainzToken("user", "token", "user");
  store.setListenBrainzEnabled("user", true);
  const dispatcher = new ScrobbleDispatcher(store, {}, (async (
    _input,
    init,
  ) => {
    if (JSON.parse(String(init?.body)).listen_type === "playing_now")
      playingNow++;
    return Response.json({ status: "ok" });
  }) as typeof fetch);
  const track = {
    id: "track",
    requesterId: "user",
    title: "Title",
    artist: "Artist",
    duration: 120,
  };
  dispatcher.playback("huddle-one", "bot").start(track, ["user"]);
  dispatcher.playback("huddle-two", "bot").start(track, ["user"]);
  await until(() => playingNow === 2);
  store.close();
});

test("shared modes and session overrides gate every configured service", () => {
  const store = new Store(":memory:");
  for (const id of ["ask-session", "other-session"])
    store.createSession({
      id,
      huddleId: id,
      callId: id,
      channelId: "channel",
      threadTs: "1.0",
      creatorId: "user",
      hostId: "user",
      volume: 0.6,
    });
  store.connectLastFm("user", "last-user", "session-key");
  store.setListenBrainzToken("user", "lb-token", "lb-user");
  store.setListenBrainzEnabled("user", true);
  const dispatcher = new ScrobbleDispatcher(store, {});

  dispatcher.setMode("user", "ask");
  expect(dispatcher.shouldPrompt("ask-session", "user")).toBe(true);
  expect(dispatcher.sessionEnabled("ask-session", "user")).toBe(false);
  dispatcher.setSessionEnabled("ask-session", "user", true);
  expect(dispatcher.shouldPrompt("ask-session", "user")).toBe(false);
  expect(dispatcher.sessionEnabled("ask-session", "user")).toBe(true);

  dispatcher.setMode("user", "always");
  expect(dispatcher.sessionEnabled("other-session", "user")).toBe(true);
  dispatcher.setMode("user", "disabled");
  expect(dispatcher.sessionEnabled("other-session", "user")).toBe(false);
  expect(dispatcher.sessionEnabled("ask-session", "user")).toBe(true);
  store.close();
});

test("ask mode does not prompt users without an enabled integration", () => {
  const store = new Store(":memory:");
  const dispatcher = new ScrobbleDispatcher(store, {});
  dispatcher.setMode("user", "ask");
  expect(dispatcher.shouldPrompt("session", "user")).toBe(false);
  store.setListenBrainzToken("user", "token", "user");
  expect(dispatcher.shouldPrompt("session", "user")).toBe(false);
  store.setListenBrainzEnabled("user", true);
  expect(dispatcher.shouldPrompt("session", "user")).toBe(true);
  store.close();
});

test("ask mode gates playback for every service until the session is enabled", async () => {
  const calls: string[] = [];
  const store = new Store(":memory:");
  store.createSession({
    id: "session",
    huddleId: "huddle",
    callId: "call",
    channelId: "channel",
    threadTs: "1.0",
    creatorId: "user",
    hostId: "user",
    volume: 0.6,
  });
  store.connectLastFm("user", "last-user", "session-key");
  store.setListenBrainzToken("user", "lb-token", "lb-user");
  store.setListenBrainzEnabled("user", true);
  store.setScrobblingMode("user", "ask");
  const dispatcher = new ScrobbleDispatcher(
    store,
    { lastFmApiKey: "api-key", lastFmSharedSecret: "secret" },
    (async (input, init) => {
      calls.push(String(input));
      if (String(input).includes("audioscrobbler")) {
        const method = new URLSearchParams(String(init?.body)).get("method");
        return Response.json(
          method === "track.scrobble"
            ? { scrobbles: { "@attr": { ignored: "0" } } }
            : {},
        );
      }
      return Response.json({ status: "ok" });
    }) as typeof fetch,
  );
  const playback = dispatcher.playback("session", "bot");
  playback.start(
    {
      id: "track",
      requesterId: "user",
      title: "Title",
      artist: "Artist",
      duration: 40,
    },
    ["user"],
  );
  playback.position(5);
  await Bun.sleep(0);
  expect(calls).toHaveLength(0);

  dispatcher.setSessionEnabled("session", "user", true);
  playback.sessionEnabled("user");
  await until(() => calls.length === 2);
  for (const seconds of [10, 15, 20, 25]) playback.position(seconds);
  await until(
    () =>
      (
        store.db
          .query(
            "SELECT count(*) AS count FROM scrobbles WHERE status = 'sent'",
          )
          .get() as { count: number }
      ).count === 2,
  );
  expect(calls).toHaveLength(4);
  store.close();
});

async function until(predicate: () => boolean) {
  for (let index = 0; index < 100 && !predicate(); index++) await Bun.sleep(1);
  expect(predicate()).toBeTrue();
}

test("ask-for-every-track mode asks about each track and scrobbles only confirmed ones", async () => {
  const calls: string[] = [];
  const store = new Store(":memory:");
  store.createSession({
    id: "session",
    huddleId: "huddle",
    callId: "call",
    channelId: "channel",
    threadTs: "1.0",
    creatorId: "user",
    hostId: "user",
    volume: 0.6,
  });
  store.setListenBrainzToken("user", "lb-token", "lb-user");
  store.setListenBrainzEnabled("user", true);
  const dispatcher = new ScrobbleDispatcher(store, {}, (async (input) => {
    calls.push(String(input));
    return Response.json({ status: "ok" });
  }) as typeof fetch);
  dispatcher.setMode("user", "ask_track");
  const asked: string[] = [];
  const playback = dispatcher.playback("session", "bot", (userId, track) =>
    asked.push(`${userId}:${track.id}`),
  );
  const track = (id: string) => ({
    id,
    requesterId: "user",
    title: "Title",
    artist: "Artist",
    duration: 40,
  });
  const sent = () =>
    (
      store.db
        .query("SELECT track_id FROM scrobbles WHERE status = 'sent'")
        .all() as { track_id: string }[]
    ).map((row) => row.track_id);

  playback.start(track("first"), ["user", "bot"]);
  expect(asked).toEqual(["user:first"]);
  for (const seconds of [5, 10, 15, 20, 25]) playback.position(seconds);
  await Bun.sleep(0);
  expect(calls).toHaveLength(0);

  // Confirming after the threshold sends the listen straight away.
  expect(playback.confirm("user", "first")).toBe("scrobbling");
  await until(() => sent().includes("first"));

  // An unanswered track is never scrobbled, and nobody without a service is
  // asked.
  playback.start(track("second"), ["user"]);
  playback.memberJoined("guest");
  expect(asked).toEqual(["user:first", "user:second"]);
  for (const seconds of [5, 10, 15, 20, 25]) playback.position(seconds);

  // Confirming before the threshold scrobbles once it is reached.
  playback.start(track("third"), ["user"]);
  expect(playback.confirm("user", "third")).toBe("scrobbling");
  for (const seconds of [5, 10, 15, 20, 25]) playback.position(seconds);
  await until(() => sent().includes("third"));
  expect(sent()).not.toContain("second");

  // Only the current and previous tracks can still be confirmed.
  expect(playback.confirm("user", "first")).toBe("unknown");

  // With the whole huddle enabled there is nothing to ask.
  dispatcher.setSessionEnabled("session", "user", true);
  playback.start(track("fourth"), ["user"]);
  expect(asked).toEqual(["user:first", "user:second", "user:third"]);
  store.close();
});

function askTrackSetup(request: typeof fetch) {
  const store = new Store(":memory:");
  store.createSession({
    id: "session",
    huddleId: "huddle",
    callId: "call",
    channelId: "channel",
    threadTs: "1.0",
    creatorId: "user",
    hostId: "user",
    volume: 0.6,
  });
  store.setListenBrainzToken("user", "lb-token", "lb-user");
  store.setListenBrainzEnabled("user", true);
  const dispatcher = new ScrobbleDispatcher(store, {}, request);
  dispatcher.setMode("user", "ask_track");
  const asked: string[] = [];
  const playback = dispatcher.playback("session", "bot", (userId, track) =>
    asked.push(`${userId}:${track.id}`),
  );
  const pending = () =>
    (
      store.db
        .query("SELECT track_id FROM scrobbles WHERE status = 'pending'")
        .all() as { track_id: string }[]
    ).map((row) => row.track_id);
  return { store, dispatcher, playback, asked, pending };
}

const askTrack = (id: string) => ({
  id,
  requesterId: "user",
  title: "Title",
  artist: "Artist",
  duration: 40,
});

test("ask-for-every-track mode asks once per track, not per replay or restart", () => {
  const { store, playback, asked } = askTrackSetup((async () =>
    Response.json({ status: "ok" })) as unknown as typeof fetch);
  playback.start(askTrack("loop"), ["user"]);
  expect(playback.confirm("user", "loop")).toBe("scrobbling");
  // A loop finishes the track before starting it again.
  playback.finish();
  playback.start(askTrack("loop"), ["user"]);
  expect(asked).toEqual(["user:loop"]);
  expect(playback.confirm("user", "loop")).toBe("scrobbling");

  // A restored session does not ask again about the track it resumes.
  const restored = askTrackSetup((async () =>
    Response.json({ status: "ok" })) as unknown as typeof fetch);
  restored.playback.start(askTrack("resumed"), ["user"], false, 12, false);
  expect(restored.asked).toEqual([]);
  restored.store.close();
  store.close();
});

test("songs a listener adds scrobble without asking when they choose so", () => {
  const { store, dispatcher, playback, asked, pending } = askTrackSetup(
    (async () =>
      new Response("down", { status: 500 })) as unknown as typeof fetch,
  );
  const listen = (track: ReturnType<typeof askTrack>) => {
    playback.start(track, ["user"]);
    for (const seconds of [5, 10, 15, 20, 25]) playback.position(seconds);
  };
  const theirs = (id: string) => ({ ...askTrack(id), requesterId: "guest" });
  const autoplay = (id: string) => ({ ...askTrack(id), automatic: true });

  // Off, their own songs are asked about like any other.
  listen(askTrack("own-off"));
  expect(asked).toEqual(["user:own-off"]);
  expect(pending()).toEqual([]);

  dispatcher.setScrobbleOwnTracks("user", true);
  listen(askTrack("own"));
  listen(theirs("theirs"));
  listen(autoplay("autoplay"));
  expect(asked).toEqual(["user:own-off", "user:theirs", "user:autoplay"]);
  expect(pending()).toEqual(["own"]);

  // Asking every huddle, their songs scrobble until they turn this one off.
  dispatcher.setMode("user", "ask");
  listen(askTrack("own-ask"));
  listen(theirs("theirs-ask"));
  dispatcher.setSessionEnabled("session", "user", false);
  listen(askTrack("own-declined"));
  expect(pending()).toEqual(["own", "own-ask"]);
  store.close();
});

test("a finished track can only be confirmed if enough of it was heard", () => {
  const { store, playback, pending } = askTrackSetup(
    (async () =>
      new Response("down", { status: 500 })) as unknown as typeof fetch,
  );
  playback.start(askTrack("skipped"), ["user"]);
  playback.position(5);
  playback.start(askTrack("next"), ["user"]);
  expect(playback.confirm("user", "skipped")).toBe("too_short");
  expect(pending()).toEqual([]);
  store.close();
});

test("a late yes to a looped track scrobbles the play it was about too", () => {
  const { store, playback } = askTrackSetup(
    (async () =>
      new Response("down", { status: 500 })) as unknown as typeof fetch,
  );
  playback.start(askTrack("loop"), ["user"], true, 0, true, 1);
  for (const seconds of [5, 10, 15, 20, 25]) playback.position(seconds);
  playback.finish();
  playback.start(askTrack("loop"), ["user"], true, 0, true, 2);
  expect(playback.confirm("user", "loop")).toBe("scrobbling");
  for (const seconds of [5, 10, 15, 20, 25]) playback.position(seconds);
  expect(
    store.db.query("SELECT play FROM scrobbles ORDER BY play").all(),
  ).toEqual([{ play: 1 }, { play: 2 }]);
  store.close();
});

test("confirmed scrobbles survive mode and session changes until sent", async () => {
  const { store, dispatcher, playback, pending } = askTrackSetup(
    (async () =>
      new Response("down", { status: 503 })) as unknown as typeof fetch,
  );
  playback.start(askTrack("kept"), ["user"]);
  expect(playback.confirm("user", "kept")).toBe("scrobbling");
  for (const seconds of [5, 10, 15, 20, 25]) playback.position(seconds);
  await dispatcher.flush();
  expect(pending()).toEqual(["kept"]);

  dispatcher.setMode("user", "disabled");
  dispatcher.setSessionEnabled("session", "user", true);
  dispatcher.setSessionEnabled("session", "user", false);
  expect(pending()).toEqual(["kept"]);

  // Disconnecting the service is still the end of it.
  dispatcher.disconnectListenBrainz("user");
  expect(pending()).toEqual([]);
  store.close();
});

test("enabling the session keeps the listening already counted for a confirmed track", () => {
  const { store, dispatcher, playback, pending } = askTrackSetup(
    (async () =>
      new Response("down", { status: 503 })) as unknown as typeof fetch,
  );
  playback.start(askTrack("long"), ["user"]);
  for (const seconds of [5, 10, 15]) playback.position(seconds);
  playback.confirm("user", "long");
  dispatcher.setSessionEnabled("session", "user", true);
  playback.sessionEnabled("user");
  for (const seconds of [20, 25]) playback.position(seconds);
  expect(pending()).toEqual(["long"]);
  store.close();
});

test("a listen is remembered once however often scrobbling is switched on", () => {
  const { store, dispatcher, playback } = askTrackSetup(
    (async () =>
      new Response("down", { status: 503 })) as unknown as typeof fetch,
  );
  playback.start(askTrack("heard"), ["user"]);
  for (const seconds of [5, 10, 15, 20, 25]) playback.position(seconds);
  playback.confirm("user", "heard");
  dispatcher.setSessionEnabled("session", "user", true);
  playback.sessionEnabled("user");
  playback.settingsEnabled("user");
  for (const seconds of [30, 35]) playback.position(seconds);
  expect(store.recentPlays(["user"], 0)).toHaveLength(1);
  store.close();
});

test("remembers a real listen for the huddle mix, scrobbler or not", () => {
  const store = new Store(":memory:");
  const dispatcher = new ScrobbleDispatcher(store, {});
  const track = {
    id: "track",
    requesterId: "host",
    title: "Song",
    artist: "Band",
    duration: 200,
  };
  // Not listened to for long enough to count as heard.
  expect(dispatcher.reached("session", "host", track, 1_000, 10)).toBeFalse();
  expect(store.recentPlays(["host"], 0)).toEqual([]);

  // Past the threshold, with no scrobbling service connected at all.
  expect(dispatcher.reached("session", "host", track, 1_000, 120)).toBeTrue();
  expect(store.recentPlays(["host"], 0)).toEqual([
    {
      userId: "host",
      title: "Song",
      artist: "Band",
      // reached() works in seconds; the memory is stored in milliseconds.
      playedAt: 1_000_000,
    },
  ]);
});

test("does not remember listens for someone who opted out of the mix", () => {
  const store = new Store(":memory:");
  const dispatcher = new ScrobbleDispatcher(store, {});
  store.setHuddleMixOptIn("private", false);
  dispatcher.reached(
    "session",
    "private",
    {
      id: "track",
      requesterId: "private",
      title: "Song",
      artist: "Band",
      duration: 200,
    },
    1_000,
    120,
  );
  expect(store.recentPlays(["private"], 0)).toEqual([]);
});

test("resuming tells only the listeners still in the huddle what is playing", async () => {
  const playingNow: string[] = [];
  const store = new Store(":memory:");
  for (const userId of ["stays", "leaves"]) {
    store.setListenBrainzToken(userId, userId, userId);
    store.setListenBrainzEnabled(userId, true);
  }
  const dispatcher = new ScrobbleDispatcher(store, {}, (async (
    _input,
    init,
  ) => {
    if (JSON.parse(String(init?.body)).listen_type === "playing_now")
      playingNow.push(
        new Headers(init?.headers).get("authorization")!.slice(6),
      );
    return Response.json({ status: "ok" });
  }) as typeof fetch);
  const playback = dispatcher.playback("session", "bot");
  const track = { id: "t", requesterId: "stays", title: "T", artist: "A" };
  playback.start({ ...track, duration: 120 }, ["stays", "leaves"]);
  await until(() => playingNow.length === 2);
  playback.memberLeft("leaves");
  playback.pause();
  playback.resume();
  await until(() => playingNow.length === 3);
  await Bun.sleep(10);
  expect(playingNow.slice(2)).toEqual(["stays"]);
  // Coming back makes them a listener again.
  playback.memberJoined("leaves");
  await until(() => playingNow.length === 4);
  expect(playingNow[3]).toBe("leaves");
  store.close();
});

test("a provider that never answers fails the request, and a queued scrobble keeps only what it needs", async () => {
  const silent = ((_input, init) =>
    new Promise((_resolve, reject) => {
      const signal = init?.signal;
      signal?.addEventListener("abort", () => reject(signal.reason));
    })) as typeof fetch;
  const store = new Store(":memory:");
  const dispatcher = new ScrobbleDispatcher(
    store,
    { lastFmApiKey: "api-key", lastFmSharedSecret: "secret" },
    silent,
    20,
  );
  await expect(dispatcher.beginLastFm("user")).rejects.toThrow(
    "Last.fm did not answer in time",
  );
  await expect(
    dispatcher.setListenBrainz("user", "token", true),
  ).rejects.toThrow("ListenBrainz did not answer in time");
  expect(dispatcher.settings("user").listenBrainzConnected).toBeFalse();

  // A scrobble is kept to send later, with only what sending it reads of the
  // track: the coordinator's queue entry also has a stream URL with a token.
  store.setListenBrainzToken("user", "token", "user");
  store.setListenBrainzEnabled("user", true);
  const track = { id: "track", requesterId: "user", title: "T", artist: "A" };
  dispatcher.queueListen(
    "session",
    "user",
    { ...track, stream: { url: "https://jf.test/1?api_key=secret" } } as never,
    1_000,
  );
  await dispatcher.flush();
  expect(
    store.db.query("SELECT status, attempts, track FROM scrobbles").all(),
  ).toEqual([{ status: "pending", attempts: 1, track: JSON.stringify(track) }]);
  store.close();
});
