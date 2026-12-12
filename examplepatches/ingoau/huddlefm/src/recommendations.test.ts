import { expect, test } from "bun:test";
import { FatigueIndex } from "./fatigue.ts";
import {
  applySkipPenalties,
  balanceTaste,
  likeHalfLifeMs,
  likeWindowMs,
  mergeTaste,
  laneWeight,
  primaryArtist,
  ReceptionIndex,
  RecommendationCatalog,
  type RecommendationTracks,
  supportedLikes,
  trackKey,
  weightedSample,
} from "./recommendations.ts";
import { Store } from "./store.ts";

test("mergeTaste boosts tracks shared by more than one listener", () => {
  const ranked = mergeTaste([
    {
      userId: "a",
      weight: 2,
      source: "huddlefm",
      title: "Shared",
      artist: "Band",
    },
    {
      userId: "b",
      weight: 2,
      source: "lastfm",
      title: "Shared",
      artist: "Band",
    },
    {
      userId: "a",
      weight: 5,
      source: "lastfm",
      title: "Solo",
      artist: "Outlier",
    },
  ]);
  expect(ranked[0]).toMatchObject({ title: "Shared", artist: "Band" });
  expect(ranked[0]?.userIds).toEqual(["a", "b"]);
  expect(ranked[0]!.score).toBeGreaterThan(ranked[1]!.score);
});

test("mergeTaste keeps artwork when a later contribution adds a source id", () => {
  const ranked = mergeTaste([
    {
      userId: "a",
      weight: 1,
      source: "lastfm",
      title: "Song",
      artist: "Band",
      artwork: "https://example.com/art.jpg",
      duration: 180,
    },
    {
      userId: "b",
      weight: 1,
      source: "huddlefm",
      title: "Song",
      artist: "Band",
      sourceId: "video123456",
      sourceInput: "https://music.youtube.com/watch?v=video123456",
      canonicalUrl: "https://music.youtube.com/watch?v=video123456",
    },
  ]);
  expect(ranked[0]).toMatchObject({
    sourceId: "video123456",
    artwork: "https://example.com/art.jpg",
    duration: 180,
  });
});

test("skip penalties lower exact tracks and skipped artists", () => {
  const ranked = applySkipPenalties(
    mergeTaste([
      {
        userId: "a",
        weight: 10,
        source: "lastfm",
        title: "Skip Me",
        artist: "Noisy",
        sourceId: "skipskipski",
      },
      {
        userId: "a",
        weight: 3,
        source: "lastfm",
        title: "Keep",
        artist: "Quiet",
      },
    ]),
    { sourceIds: ["skipskipski"], artists: ["Noisy"] },
  );
  expect(ranked[0]).toMatchObject({ title: "Keep", artist: "Quiet" });
});

test("huddle mix omits opted-out listeners and survives a Last.fm failure", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Host Song", "Host Artist", "hosthosthos");
  addPastTrack(store, "guest", "Guest Song", "Guest Artist", "guestguestg");
  store.setHuddleMixOptIn("guest", false);
  store.connectLastFm("host", "last-user", "session-key");
  const searched: string[] = [];
  const lastFmCalls: string[] = [];
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async (title: string, artist: string) => {
        searched.push(`${title} ${artist}`);
        return {
          sourceInput: `https://music.youtube.com/watch?v=${title.slice(0, 11).padEnd(11, "x")}`,
          canonicalUrl: `https://music.youtube.com/watch?v=${title.slice(0, 11).padEnd(11, "x")}`,
          sourceId: title.slice(0, 11).padEnd(11, "x"),
          title,
          artist,
        };
      },
      upNextTracks: async () => [],
    } satisfies RecommendationTracks,
    { lastFmApiKey: "key" },
    (async (input) => {
      const url = String(input);
      lastFmCalls.push(url);
      if (
        url.includes("user.getTopTracks") ||
        url.includes("user.getRecentTracks")
      )
        throw new Error("Last.fm down");
      return new Response("{}", { status: 404 });
    }) as typeof fetch,
  );
  const candidates = await catalog.autoplayCandidates({
    userIds: ["host", "guest"],
  });
  expect(candidates.map((track) => track.metadata.title)).toEqual([
    "Host Song",
  ]);
  expect(searched.join(" ")).not.toContain("Guest Song");
  expect(
    lastFmCalls.some(
      (url) =>
        url.includes("user.getTopTracks") ||
        url.includes("user.getRecentTracks"),
    ),
  ).toBe(true);
  store.close();
});

test("huddle mix treats YouTube up-next as a light nudge", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Shared", "Band", "sharedshared");
  addPastTrack(store, "guest", "Shared", "Band", "sharedshared");
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async (title: string, artist: string) => ({
        sourceInput: `https://music.youtube.com/watch?v=${title.slice(0, 11).padEnd(11, "x")}`,
        canonicalUrl: `https://music.youtube.com/watch?v=${title.slice(0, 11).padEnd(11, "x")}`,
        sourceId: title.slice(0, 11).padEnd(11, "x"),
        title,
        artist,
      }),
      upNextTracks: async () => [
        {
          sourceInput: "https://music.youtube.com/watch?v=upnextnudge",
          canonicalUrl: "https://music.youtube.com/watch?v=upnextnudge",
          sourceId: "upnextnudge",
          title: "Up Next Only",
          artist: "Other",
        },
      ],
    },
    { random: () => 0 },
  );
  const candidates = await catalog.autoplayCandidates({
    userIds: ["host", "guest"],
    nowPlaying: {
      title: "Now Playing",
      artist: "Band",
      sourceId: "nowplaying0",
    },
  });
  expect(candidates[0]?.metadata).toMatchObject({
    title: "Shared",
    artist: "Band",
  });
  expect(
    candidates.find((track) => track.metadata.title === "Up Next Only")
      ?.sources,
  ).toEqual(["related"]);
  store.close();
});

test("personal recommendations split discover from favourites and exclude recent adds", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Already Added", "Band", "alreadyadde");
  store.connectLastFm("host", "last-user", "session-key");
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async (title: string, artist: string) =>
        fakeSong(title, artist),
      upNextTracks: async () => [
        {
          sourceInput: "https://music.youtube.com/watch?v=nextnextnex",
          canonicalUrl: "https://music.youtube.com/watch?v=nextnextnex",
          sourceId: "nextnextnex",
          title: "Fresh Pick",
          artist: "Band",
        },
      ],
    },
    { lastFmApiKey: "key", random: sequence() },
    lastFmStub({
      "user.getTopTracks": {
        toptracks: {
          track: [
            {
              name: "Old Favourite",
              artist: { name: "Band" },
              playcount: "40",
            },
          ],
        },
      },
      "user.getRecentTracks": { recenttracks: { track: [] } },
      "user.getTopArtists": {
        topartists: { artist: [{ name: "Band", playcount: "80" }] },
      },
      "track.getSimilar": {
        similartracks: {
          track: [
            { name: "Old Favourite", artist: { name: "Band" } },
            { name: "New Sound", artist: { name: "Stranger" } },
          ],
        },
      },
      "artist.getSimilar": {
        similarartists: { artist: [{ name: "Neighbour", match: "0.9" }] },
      },
      "artist.getTopTracks": {
        toptracks: {
          track: [{ name: "Neighbour Hit", artist: { name: "Neighbour" } }],
        },
      },
    }),
  );
  await catalog.prefetchUser("host");
  const recs = catalog.userRecommendations("host");
  const titles = (tracks: { title: string }[]) => tracks.map((t) => t.title);
  expect(titles(recs.discover).sort()).toEqual([
    "Fresh Pick",
    "Neighbour Hit",
    "New Sound",
  ]);
  expect(titles(recs.favourites)).toEqual(["Old Favourite"]);
  expect(titles([...recs.discover, ...recs.favourites])).not.toContain(
    "Already Added",
  );
  expect(catalog.recommendation(recs.discover[0]!.id)?.title).toBe(
    recs.discover[0]!.title,
  );
  store.close();
});

test("the pool accumulates across builds and the sample is stable until then", async () => {
  const store = new Store(":memory:");
  store.connectLastFm("host", "last-user", "session-key");
  let round = 0;
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async (title: string, artist: string) =>
        fakeSong(title, artist),
      upNextTracks: async () => [],
    },
    { lastFmApiKey: "key", random: sequence() },
    lastFmStub({
      // Refreshing also refreshes taste, so the second build seeds from a
      // different track and asks Last.fm a new question.
      "user.getTopTracks": () => ({
        toptracks: {
          track: [
            {
              name: round === 0 ? "Seed" : "Seed Two",
              artist: { name: "Band" },
              playcount: "10",
            },
          ],
        },
      }),
      "user.getRecentTracks": { recenttracks: { track: [] } },
      "user.getTopArtists": { topartists: { artist: [] } },
      "track.getSimilar": () => ({
        similartracks: {
          track: [
            {
              name: round === 0 ? "First Wave" : "Second Wave",
              artist: { name: "Other" },
            },
          ],
        },
      }),
    }),
  );
  await catalog.prefetchUser("host");
  const first = catalog.userRecommendations("host");
  expect(first.discover.map((t) => t.title)).toEqual(["First Wave"]);
  expect(catalog.userRecommendations("host")).toEqual(first);
  round = 1;
  await catalog.refreshUser("host");
  const second = catalog.userRecommendations("host");
  expect(second.discover.map((t) => t.title).sort()).toEqual([
    "First Wave",
    "Second Wave",
  ]);
  const kept = second.discover.find((t) => t.title === "First Wave");
  expect(kept?.id).toBe(first.discover[0]!.id);
  expect(catalog.recommendation(kept!.id)?.title).toBe("First Wave");
  store.close();
});

test("a stale pool keeps serving while the rebuild is in flight", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Seed", "Band", "seedseedsee");
  let release!: () => void;
  const gate = new Promise<void>((resolve) => (release = resolve));
  let builds = 0;
  const catalog = new RecommendationCatalog(store, {
    searchSong: async () => undefined,
    upNextTracks: async () => {
      builds++;
      if (builds > 1) await gate;
      return [
        {
          sourceInput: "https://music.youtube.com/watch?v=nextnextnex",
          canonicalUrl: "https://music.youtube.com/watch?v=nextnextnex",
          sourceId: "nextnextnex",
          title: "Fresh Pick",
          artist: "Other",
        },
      ];
    },
  });
  await catalog.prefetchUser("host");
  expect(catalog.userRecommendations("host").discover).toHaveLength(1);
  const rebuild = catalog.refreshUser("host");
  expect(catalog.userRecommendations("host").discover).toHaveLength(1);
  release();
  await rebuild;
  expect(catalog.userRecommendations("host").discover).toHaveLength(1);
  store.close();
});

test("session exclusions filter the sample and a depleted pool goes stale", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Seed", "Band", "seedseedsee");
  const catalog = new RecommendationCatalog(store, {
    searchSong: async () => undefined,
    upNextTracks: async () => [
      {
        sourceInput: "https://music.youtube.com/watch?v=nextnextnex",
        canonicalUrl: "https://music.youtube.com/watch?v=nextnextnex",
        sourceId: "nextnextnex",
        title: "Fresh Pick",
        artist: "Other",
      },
    ],
  });
  await catalog.prefetchUser("host");
  const pools = Reflect.get(catalog, "pools") as Map<
    string,
    { expires: number; value: { builtAt: number } }
  >;
  expect(pools.get("host")!.expires).toBeGreaterThan(Date.now());
  // Just built: a depleted read does not rebuild straight away.
  expect(
    catalog.userRecommendations("host", ["nextnextnex"]).discover,
  ).toHaveLength(0);
  expect(pools.get("host")!.expires).toBeGreaterThan(Date.now());
  pools.get("host")!.value.builtAt = 0;
  expect(
    catalog.userRecommendations("host", ["nextnextnex"]).discover,
  ).toHaveLength(0);
  expect(pools.get("host")!.expires).toBe(0);
  await catalog.prefetchUser("host");
  expect(catalog.userRecommendations("host").discover).toHaveLength(0);
  store.close();
});

test("resolution reuses the memo and tracks this workspace has played", async () => {
  const store = new Store(":memory:");
  store.connectLastFm("host", "last-user", "session-key");
  addPastTrack(
    store,
    "someone",
    "Played Here",
    "Other",
    "playedhere1",
    "played",
  );
  const searched: string[] = [];
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async (title: string, artist: string) => {
        searched.push(title);
        return title === "Unfindable" ? undefined : fakeSong(title, artist);
      },
      upNextTracks: async () => [],
    },
    { lastFmApiKey: "key", random: sequence() },
    lastFmStub({
      "user.getTopTracks": {
        toptracks: {
          track: [{ name: "Seed", artist: { name: "Band" }, playcount: "10" }],
        },
      },
      "user.getRecentTracks": { recenttracks: { track: [] } },
      "user.getTopArtists": { topartists: { artist: [] } },
      "track.getSimilar": {
        similartracks: {
          track: [
            { name: "Played Here", artist: { name: "Other" } },
            { name: "Searched", artist: { name: "Other" } },
            { name: "Unfindable", artist: { name: "Other" } },
          ],
        },
      },
    }),
  );
  await catalog.prefetchUser("host");
  expect(searched.sort()).toEqual(["Searched", "Seed", "Unfindable"]);
  const recs = catalog.userRecommendations("host");
  expect(recs.discover.find((t) => t.title === "Played Here")?.sourceId).toBe(
    "playedhere1",
  );
  await catalog.refreshUser("host");
  expect(searched).toHaveLength(3);
  store.close();
});

test("weightedSample favours heavier items and never repeats", () => {
  const items = [
    { name: "heavy", weight: 90 },
    { name: "light", weight: 10 },
  ];
  let heavyFirst = 0;
  for (let i = 0; i < 200; i++) {
    const picked = weightedSample(items, 2, (item) => item.weight);
    expect(picked.map((item) => item.name).sort()).toEqual(["heavy", "light"]);
    if (picked[0]!.name === "heavy") heavyFirst++;
  }
  expect(heavyFirst).toBeGreaterThan(150);
  expect(weightedSample(items, 5, (item) => item.weight)).toHaveLength(2);
  expect(weightedSample([], 3, () => 1)).toEqual([]);
});

test("a discovery turn leads huddle mix with tracks nobody has listened to", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Shared", "Band", "sharedshare");
  addPastTrack(store, "guest", "Shared", "Band", "sharedshare");
  store.connectLastFm("host", "last-user", "session-key");
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async (title: string, artist: string) =>
        fakeSong(title, artist),
      upNextTracks: async () => [],
    },
    { lastFmApiKey: "key", random: sequence() },
    lastFmStub({
      "user.getTopTracks": { toptracks: { track: [] } },
      "user.getRecentTracks": { recenttracks: { track: [] } },
      "user.getTopArtists": { topartists: { artist: [] } },
      "track.getSimilar": {
        similartracks: {
          track: [{ name: "Unheard", artist: { name: "Stranger" } }],
        },
      },
      "artist.getSimilar": { similarartists: { artist: [] } },
    }),
  );
  const nowPlaying = { title: "Now", artist: "Band", sourceId: "nownownownow" };
  const usual = await catalog.autoplayCandidates({
    userIds: ["host", "guest"],
    nowPlaying,
  });
  expect(usual[0]?.metadata.title).toBe("Shared");
  expect(usual[0]?.discovery).toBe(false);
  const discovery = await catalog.autoplayCandidates({
    userIds: ["host", "guest"],
    nowPlaying,
    discover: true,
  });
  expect(discovery[0]?.metadata.title).toBe("Unheard");
  expect(discovery[0]?.discovery).toBe(true);
  expect(discovery.some((track) => track.metadata.title === "Shared")).toBe(
    true,
  );
  store.close();
});

test("a refresh during an in-flight build still rebuilds afterwards", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Seed", "Band", "seedseedsee");
  let release!: () => void;
  const gate = new Promise<void>((resolve) => (release = resolve));
  let builds = 0;
  const catalog = new RecommendationCatalog(store, {
    searchSong: async () => undefined,
    upNextTracks: async () => {
      builds++;
      if (builds === 1) await gate;
      return [];
    },
  });
  const first = catalog.prefetchUser("host");
  const refreshed = catalog.refreshUser("host");
  release();
  await first;
  await refreshed;
  expect(builds).toBe(2);
  const pools = Reflect.get(catalog, "pools") as Map<
    string,
    { expires: number; dirty?: boolean }
  >;
  expect(pools.get("host")!.expires).toBeGreaterThan(Date.now());
  expect(pools.get("host")!.dirty).toBeFalsy();
  store.close();
});

test("a failed Last.fm lookup is retried soon while not-found sticks", async () => {
  const store = new Store(":memory:");
  store.connectLastFm("host", "last-user", "session-key");
  let similarCalls = 0;
  let topTrackCalls = 0;
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async (title: string, artist: string) =>
        fakeSong(title, artist),
      upNextTracks: async () => [],
    },
    { lastFmApiKey: "key", random: sequence() },
    (async (input) => {
      const url = new URL(String(input));
      const method = url.searchParams.get("method");
      if (method === "user.getTopTracks")
        return Response.json({
          toptracks: {
            track: [{ name: "Seed", artist: { name: "Band" }, playcount: "5" }],
          },
        });
      if (method === "user.getTopArtists")
        return Response.json({
          topartists: { artist: [{ name: "Ghost", playcount: "9" }] },
        });
      if (method === "track.getSimilar") {
        similarCalls++;
        if (similarCalls === 1) return new Response("", { status: 503 });
        return Response.json({
          similartracks: {
            track: [{ name: "Recovered", artist: { name: "Other" } }],
          },
        });
      }
      if (method === "artist.getSimilar")
        return Response.json({
          similarartists: {
            artist: [
              { name: "Neighbour", match: "0.8" },
              { name: "Broken", match: "0.7" },
            ],
          },
        });
      if (method === "artist.getTopTracks") {
        topTrackCalls++;
        // Last.fm uses code 6 for both; only the first is a real answer.
        return Response.json(
          url.searchParams.get("artist") === "Neighbour"
            ? {
                error: 6,
                message: "The artist you supplied could not be found",
              }
            : {
                error: 6,
                message:
                  "Invalid parameters - Your request is missing a required parameter",
              },
        );
      }
      return Response.json({});
    }) as typeof fetch,
  );
  await catalog.prefetchUser("host");
  expect(catalog.userRecommendations("host").discover).toHaveLength(0);
  expect(similarCalls).toBe(1);
  expect(topTrackCalls).toBe(2);
  const memoTtl = (key: string) => {
    const entries = Reflect.get(
      Reflect.get(catalog, "lookups") as object,
      "entries",
    ) as Map<string, { expires: number }>;
    return entries.get(key)!.expires - Date.now();
  };
  expect(memoTtl("top-tracks\0neighbour")).toBeGreaterThan(60 * 60_000);
  expect(memoTtl("top-tracks\0broken")).toBeLessThan(10 * 60_000);
  // Still within the failure TTL: no retry yet.
  await catalog.refreshUser("host");
  expect(similarCalls).toBe(1);
  // Once the short failure TTL lapses the outage is retried, but the
  // not-found answer is kept for the full TTL.
  const lookups = Reflect.get(catalog, "lookups") as {
    entries: Map<string, { expires: number }>;
  };
  for (const [key, entry] of Reflect.get(lookups, "entries") as Map<
    string,
    { expires: number }
  >)
    if (key.startsWith("similar\0")) entry.expires = 0;
  await catalog.refreshUser("host");
  expect(similarCalls).toBe(2);
  expect(topTrackCalls).toBe(2);
  expect(
    catalog.userRecommendations("host").discover.map((t) => t.title),
  ).toEqual(["Recovered"]);
  store.close();
});

test("an evicted recommendation id stays resolvable for a grace period", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Seed", "Band", "seedseedsee");
  let round = 0;
  const catalog = new RecommendationCatalog(store, {
    searchSong: async () => undefined,
    upNextTracks: async () => [
      round === 0
        ? {
            sourceInput: "https://music.youtube.com/watch?v=firstfirst1",
            canonicalUrl: "https://music.youtube.com/watch?v=firstfirst1",
            sourceId: "firstfirst1",
            title: "First",
            artist: "Other",
          }
        : {
            sourceInput: "https://music.youtube.com/watch?v=secondsecon",
            canonicalUrl: "https://music.youtube.com/watch?v=secondsecon",
            sourceId: "secondsecon",
            title: "Second",
            artist: "Other",
          },
    ],
  });
  await catalog.prefetchUser("host");
  const first = catalog.userRecommendations("host").discover[0]!;
  expect(first.title).toBe("First");
  // The session played it, so the next build drops it from the pool.
  (
    Reflect.get(catalog, "pools") as Map<string, { value: { builtAt: number } }>
  ).get("host")!.value.builtAt = 0;
  catalog.userRecommendations("host", [first.sourceId]);
  round = 1;
  await catalog.prefetchUser("host");
  expect(
    catalog.userRecommendations("host").discover.map((t) => t.title),
  ).toEqual(["Second"]);
  expect(catalog.recommendation(first.id)?.title).toBe("First");
  const evicted = Reflect.get(catalog, "evicted") as Map<string, number>;
  evicted.set(first.id, Date.now() - 31 * 60_000);
  await catalog.refreshUser("host");
  expect(catalog.recommendation(first.id)).toBeUndefined();
  store.close();
});

test("re-recommended tracks are bumped, not stacked, and newcomers keep a share", async () => {
  const store = new Store(":memory:");
  store.connectLastFm("host", "last-user", "session-key");
  let round = 0;
  const incumbents = Array.from({ length: 50 }, (_, i) => ({
    name: `Incumbent ${i + 1}`,
    artist: { name: "Regular" },
    match: "1.0",
  }));
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async (title: string, artist: string) =>
        fakeSong(title, artist),
      upNextTracks: async () => [],
    },
    { lastFmApiKey: "key", random: sequence() },
    lastFmStub({
      // A fresh seed each round so getSimilar is asked again rather than
      // served from the memo.
      "user.getTopTracks": () => ({
        toptracks: {
          track: [
            {
              name: `Seed ${round}`,
              artist: { name: "Band" },
              playcount: "10",
            },
          ],
        },
      }),
      "user.getRecentTracks": { recenttracks: { track: [] } },
      "user.getTopArtists": { topartists: { artist: [] } },
      "track.getSimilar": () => ({
        similartracks: {
          track:
            round < 2
              ? incumbents
              : [
                  ...incumbents,
                  { name: "Newcomer", artist: { name: "Fresh" }, match: "0.1" },
                ],
        },
      }),
    }),
  );
  const pools = Reflect.get(catalog, "pools") as Map<
    string,
    { value: { discover: { score: number; metadata: { title: string } }[] } }
  >;
  await catalog.prefetchUser("host");
  for (round = 1; round < 3; round++) await catalog.refreshUser("host");
  const discover = pools.get("host")!.value.discover;
  expect(discover).toHaveLength(45);
  const incumbent = discover.find(
    (track) => track.metadata.title === "Incumbent 1",
  );
  // Three builds at 2.5 each: stacking would reach 5.5, bumping stays put.
  expect(incumbent!.score).toBeLessThanOrEqual(1.5 * 2.5);
  expect(discover.some((track) => track.metadata.title === "Newcomer")).toBe(
    true,
  );
  store.close();
});

test("a discover track the user has since listened to leaves the pool", async () => {
  const store = new Store(":memory:");
  store.connectLastFm("host", "last-user", "session-key");
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async (title: string, artist: string) =>
        fakeSong(title, artist),
      upNextTracks: async () => [],
    },
    { lastFmApiKey: "key", random: sequence() },
    lastFmStub({
      "user.getTopTracks": {
        toptracks: {
          track: [{ name: "Seed", artist: { name: "Band" }, playcount: "10" }],
        },
      },
      "user.getRecentTracks": { recenttracks: { track: [] } },
      "user.getTopArtists": { topartists: { artist: [] } },
      "track.getSimilar": {
        similartracks: {
          track: [{ name: "New Sound", artist: { name: "Stranger" } }],
        },
      },
    }),
  );
  await catalog.prefetchUser("host");
  expect(
    catalog.userRecommendations("host").discover.map((t) => t.title),
  ).toEqual(["New Sound"]);
  addPastTrack(store, "host", "New Sound", "Stranger", "newsoundnew");
  await catalog.refreshUser("host");
  const recs = catalog.userRecommendations("host");
  expect(recs.discover.map((t) => t.title)).not.toContain("New Sound");
  expect(recs.favourites.map((t) => t.title)).not.toContain("New Sound");
  store.close();
});

test("similarity-only tracks do not count as seeds in huddle mix", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Host Song", "Regular", "hostsonghos");
  store.connectLastFm("host", "last-user", "session-key");
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async (title: string, artist: string) =>
        fakeSong(title, artist),
      upNextTracks: async () => [
        {
          sourceInput: "https://music.youtube.com/watch?v=everywhere1",
          canonicalUrl: "https://music.youtube.com/watch?v=everywhere1",
          sourceId: "everywhere1",
          title: "Everywhere",
          artist: "Stranger",
        },
      ],
    },
    { lastFmApiKey: "key", random: sequence() },
    lastFmStub({
      "user.getTopTracks": { toptracks: { track: [] } },
      "user.getRecentTracks": { recenttracks: { track: [] } },
      "user.getTopArtists": { topartists: { artist: [] } },
      "track.getSimilar": {
        similartracks: {
          track: [
            { name: "Everywhere", artist: { name: "Stranger" }, match: "0.1" },
          ],
        },
      },
      "artist.getSimilar": { similarartists: { artist: [] } },
    }),
  );
  const candidates = await catalog.autoplayCandidates({
    userIds: ["host"],
    nowPlaying: { title: "Now", artist: "Band", sourceId: "nownownownow" },
  });
  expect(candidates.map((track) => track.metadata.title)).toEqual([
    "Host Song",
    "Everywhere",
  ]);
  expect(candidates[1]?.seedCount).toBe(1);
  store.close();
});

test("similar tracks are weighted by Last.fm match rather than rank", async () => {
  const store = new Store(":memory:");
  store.connectLastFm("host", "last-user", "session-key");
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async (title: string, artist: string) =>
        fakeSong(title, artist),
      upNextTracks: async () => [],
    },
    { lastFmApiKey: "key", random: sequence() },
    lastFmStub({
      "user.getTopTracks": {
        toptracks: {
          track: [{ name: "Seed", artist: { name: "Band" }, playcount: "10" }],
        },
      },
      "user.getRecentTracks": { recenttracks: { track: [] } },
      "user.getTopArtists": { topartists: { artist: [] } },
      "track.getSimilar": {
        similartracks: {
          track: [
            { name: "Weak", artist: { name: "Other" }, match: "0.2" },
            { name: "Strong", artist: { name: "Other" }, match: "0.9" },
          ],
        },
      },
    }),
  );
  await catalog.prefetchUser("host");
  const pools = Reflect.get(catalog, "pools") as Map<
    string,
    { value: { discover: { score: number; metadata: { title: string } }[] } }
  >;
  const discover = pools.get("host")!.value.discover;
  expect(discover.map((track) => track.metadata.title)).toEqual([
    "Strong",
    "Weak",
  ]);
  expect(discover[0]!.score).toBeCloseTo(2.25);
  expect(discover[1]!.score).toBeCloseTo(0.5);
  store.close();
});

test("ListenBrainz recommendations ask for artist metadata and route heard ones to favourites", async () => {
  const store = new Store(":memory:");
  store.setListenBrainzToken("host", "", "lb-user");
  const urls: string[] = [];
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async (title: string, artist: string) =>
        fakeSong(title, artist),
      upNextTracks: async () => [],
    },
    { random: sequence() },
    (async (input) => {
      const url = String(input);
      urls.push(url);
      if (url.includes("/cf/recommendation/"))
        return Response.json({
          payload: {
            mbids: [
              {
                recording_mbid: "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
                score: 1.4,
                latest_listened_at: "2026-09-01T00:00:00.000Z",
              },
              {
                recording_mbid: "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb",
                score: 1.1,
                latest_listened_at: null,
              },
            ],
          },
        });
      if (url.includes("/metadata/recording/"))
        return Response.json({
          "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa": {
            recording: { name: "Heard It" },
            artist: { name: "Band & Friend", artists: [{ name: "Band" }] },
            release: { name: "Album" },
          },
          "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb": {
            recording: { name: "Brand New" },
            artist: { name: "Stranger", artists: [{ name: "Stranger" }] },
          },
        });
      return Response.json({ payload: {} });
    }) as typeof fetch,
  );
  await catalog.prefetchUser("host");
  const metadata = urls.find((url) => url.includes("/metadata/recording/"));
  expect(metadata).toContain("inc=artist%20release");
  const recs = catalog.userRecommendations("host");
  expect(recs.discover.map((t) => t.title)).toEqual(["Brand New"]);
  expect(recs.favourites.map((t) => t.title)).toEqual(["Heard It"]);
  expect(recs.discover[0]?.sources).toEqual(["listenbrainz"]);
  store.close();
});

test("balanceTaste gives each listener the same share, within a limit", () => {
  const song = (userId: string, title: string, weight: number) => ({
    userId,
    weight,
    source: "lastfm",
    title,
    artist: "Band",
  });
  const heavy = Array.from({ length: 30 }, (_, i) =>
    song("heavy", `Heavy ${i}`, 4),
  );
  const light = [song("light", "Light", 30)];
  const total = (
    userId: string,
    tracks: { userId: string; weight: number }[],
  ) =>
    tracks
      .filter((track) => track.userId === userId)
      .reduce((sum, track) => sum + track.weight, 0);
  const balanced = balanceTaste([heavy, light]);
  // 120 and 30 average to 75 each.
  expect(total("heavy", balanced)).toBeCloseTo(75);
  expect(total("light", balanced)).toBeCloseTo(75);
  // One song is not scaled into an overwhelming favourite.
  const lopsided = balanceTaste([heavy, [song("light", "Light", 2)]]);
  expect(total("light", lopsided)).toBeCloseTo(8);
  expect(total("heavy", lopsided)).toBeCloseTo(61);
  // Alone, a listener's taste is left as it is.
  expect(balanceTaste([heavy])).toEqual(heavy);
});

test("huddle mix takes turns between listeners", async () => {
  const store = new Store(":memory:");
  for (let i = 0; i < 6; i++)
    addPastTrack(
      store,
      "host",
      `Host Pick ${i}`,
      `Host Band ${i}`,
      `hostpick00${i}`,
    );
  addPastTrack(store, "guest", "Guest Pick", "Guest Band", "guestpick01");
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async () => undefined,
      upNextTracks: async () => [],
    },
    { random: () => 0 },
  );
  const lead = async (
    credited: Record<string, number>,
    lastCredited: string[] = [],
  ) => {
    const [first] = await catalog.autoplayCandidates({
      userIds: ["host", "guest"],
      credited,
      lastCredited,
    });
    return first?.listenerIds;
  };
  // Six songs to one do not make it the host's pick every time.
  expect(await lead({ host: 1, guest: 1 }, ["host"])).toEqual(["guest"]);
  // Whoever has had fewer recent picks goes first.
  expect(await lead({ host: 4, guest: 0 })).toEqual(["guest"]);
  expect(await lead({ host: 0, guest: 4 })).toEqual(["host"]);
  // A newcomer catching up alternates with the room instead of taking
  // every pick until the counts even out.
  expect(await lead({ host: 5, guest: 0 }, ["guest"])).toEqual(["host"]);
  store.close();
});

test("huddle mix passes the turn on when a listener has nothing to play", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Host Pick", "Host Band", "hostpick001");
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async () => undefined,
      upNextTracks: async () => [],
    },
    { random: () => 0 },
  );
  const candidates = await catalog.autoplayCandidates({
    userIds: ["host", "guest"],
    credited: { host: 4, guest: 0 },
  });
  expect(candidates[0]?.metadata.title).toBe("Host Pick");
  store.close();
});

test("a song that follows on from the one playing is credited to whoever it was for", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Host Pick", "Host Band", "hostpick001");
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async () => undefined,
      upNextTracks: async (id: string) =>
        id === "guestsong01" ? [fakeSong("Follow On", "Neighbour")] : [],
    },
    { random: () => 0 },
  );
  const candidates = await catalog.autoplayCandidates({
    userIds: ["host", "guest"],
    nowPlaying: {
      title: "Guest Song",
      artist: "Guest Band",
      sourceId: "guestsong01",
    },
    nowPlayingListenerIds: ["guest"],
    credited: { host: 1, guest: 1 },
    lastCredited: ["host"],
  });
  expect(candidates[0]?.metadata.title).toBe("Follow On");
  expect(candidates[0]?.listenerIds).toEqual(["guest"]);
  store.close();
});

test("a discovery turn draws on the listeners' own Discover pools", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Seed", "Band", "seedseedsee");
  addPastTrack(store, "guest", "Seed", "Band", "seedseedsee");
  const catalog = new RecommendationCatalog(store, {
    searchSong: async (title: string, artist: string) =>
      fakeSong(title, artist),
    upNextTracks: async (id: string) =>
      id === "seedseedsee"
        ? [
            {
              sourceInput: "https://music.youtube.com/watch?v=pooledpick1",
              canonicalUrl: "https://music.youtube.com/watch?v=pooledpick1",
              sourceId: "pooledpick1",
              title: "Pooled Pick",
              artist: "Stranger",
            },
          ]
        : [],
  });
  await Promise.all([
    catalog.prefetchUser("host"),
    catalog.prefetchUser("guest"),
  ]);
  const discovery = await catalog.autoplayCandidates({
    userIds: ["host", "guest"],
    nowPlaying: { title: "Now", artist: "Other", sourceId: "nownownownow" },
    discover: true,
  });
  expect(discovery[0]?.metadata.title).toBe("Pooled Pick");
  expect(discovery[0]?.discovery).toBe(true);
  expect(discovery[0]?.listenerIds?.sort()).toEqual(["guest", "host"]);
  // Nobody has played it, so it is a single seed despite two listeners.
  expect(discovery[0]?.seedCount).toBe(1);
  store.close();
});

test("seeds count listeners who played a track, not who were merely recommended it", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Shared", "Band", "sharedshare");
  addPastTrack(store, "guest", "Shared", "Band", "sharedshare");
  addPastTrack(store, "guest", "Guest Only", "Solo", "guestonly01");
  const catalog = new RecommendationCatalog(store, {
    searchSong: async (title: string, artist: string) =>
      fakeSong(title, artist),
    upNextTracks: async () => [],
  });
  const candidates = await catalog.autoplayCandidates({
    userIds: ["host", "guest"],
  });
  const shared = candidates.find((c) => c.metadata.title === "Shared");
  const solo = candidates.find((c) => c.metadata.title === "Guest Only");
  expect(shared?.seedCount).toBe(2);
  expect(solo?.seedCount).toBe(1);
  store.close();
});

test("the same-artist segue boost turns into damping after a run", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "More Band", "Band", "morebandxxx");
  addPastTrack(store, "host", "Something Else", "Other", "somethingel");
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async () => undefined,
      upNextTracks: async () => [],
    },
    { random: () => 0 },
  );
  const nowPlaying = { title: "Now", artist: "Band", sourceId: "nownownownow" };
  const first = await catalog.autoplayCandidates({
    userIds: ["host"],
    nowPlaying,
    artistRun: 1,
  });
  expect(first[0]?.metadata.title).toBe("More Band");
  const run = await catalog.autoplayCandidates({
    userIds: ["host"],
    nowPlaying,
    artistRun: 2,
  });
  expect(run[0]?.metadata.title).toBe("Something Else");
  store.close();
});

test("penalize pushes a skipped track and its artist down in the skipper's pools", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Seed", "Band", "seedseedsee");
  const catalog = new RecommendationCatalog(store, {
    searchSong: async () => undefined,
    upNextTracks: async () => [
      {
        sourceInput: "https://music.youtube.com/watch?v=skipmeplzxx",
        canonicalUrl: "https://music.youtube.com/watch?v=skipmeplzxx",
        sourceId: "skipmeplzxx",
        title: "Skip Me",
        artist: "Noisy",
      },
      {
        sourceInput: "https://music.youtube.com/watch?v=samebandxxx",
        canonicalUrl: "https://music.youtube.com/watch?v=samebandxxx",
        sourceId: "samebandxxx",
        title: "Same Band",
        artist: "Noisy",
      },
      {
        sourceInput: "https://music.youtube.com/watch?v=untouchedxx",
        canonicalUrl: "https://music.youtube.com/watch?v=untouchedxx",
        sourceId: "untouchedxx",
        title: "Untouched",
        artist: "Calm",
      },
    ],
  });
  await catalog.prefetchUser("host");
  const pools = Reflect.get(catalog, "pools") as Map<
    string,
    { value: { discover: { metadata: { title: string }; score: number }[] } }
  >;
  const before = Object.fromEntries(
    pools.get("host")!.value.discover.map((t) => [t.metadata.title, t.score]),
  );
  expect(
    catalog.userRecommendations("host").discover.map((t) => t.title),
  ).toContain("Skip Me");
  catalog.penalize("host", { title: "Skip Me", artist: "Noisy" });
  const after = Object.fromEntries(
    pools.get("host")!.value.discover.map((t) => [t.metadata.title, t.score]),
  );
  expect(after["Skip Me"]).toBeCloseTo(before["Skip Me"]! * 0.2);
  expect(after["Same Band"]).toBeCloseTo(before["Same Band"]! * 0.6);
  expect(after["Untouched"]).toBe(before["Untouched"]!);
  expect(
    catalog.userRecommendations("host").discover.map((t) => t.title),
  ).not.toContain("Skip Me");
  catalog.penalize("nobody", { title: "Skip Me", artist: "Noisy" });
  store.close();
});

test("a favourites lane that the session plays through is topped up on its own", async () => {
  const store = new Store(":memory:");
  store.connectLastFm("host", "last-user", "session-key");
  const favourites = Array.from({ length: 40 }, (_, i) => ({
    name: `Favourite ${i + 1}`,
    artist: { name: "Band" },
    playcount: String(100 - i),
  }));
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async (title: string, artist: string) =>
        fakeSong(title, artist),
      upNextTracks: async () => [],
    },
    { lastFmApiKey: "key", random: sequence() },
    lastFmStub({
      "user.getTopTracks": { toptracks: { track: favourites } },
      "user.getRecentTracks": { recenttracks: { track: [] } },
      "user.getTopArtists": { topartists: { artist: [] } },
      // Discover stays full so only the favourites lane can run low.
      "track.getSimilar": {
        similartracks: {
          track: Array.from({ length: 30 }, (_, i) => ({
            name: `New ${i + 1}`,
            artist: { name: "Stranger" },
            match: "0.9",
          })),
        },
      },
    }),
  );
  await catalog.prefetchUser("host");
  const pools = Reflect.get(catalog, "pools") as Map<
    string,
    { expires: number; value: { builtAt: number } }
  >;
  const before = catalog.userRecommendations("host", []);
  expect(before.favourites.length).toBeGreaterThanOrEqual(20);
  expect(before.discover.length).toBeGreaterThanOrEqual(20);
  // Autoplay works through most of the favourites.
  const played = before.favourites.slice(0, 15).map((t) => t.sourceId);
  pools.get("host")!.value.builtAt = 0;
  catalog.noteSessions(["host"], played);
  expect(pools.get("host")!.expires).toBe(0);
  await catalog.prefetchUser("host");
  const after = catalog.userRecommendations("host", played);
  expect(after.favourites.length).toBeGreaterThanOrEqual(20);
  expect(after.favourites.some((t) => played.includes(t.sourceId))).toBe(false);
  store.close();
});

test("trackKey ignores punctuation and case", () => {
  expect(trackKey("Karma Police!", "Radiohead")).toBe(
    trackKey("karma police", "RADIOHEAD"),
  );
});

test("trackKey matches the same song across featured-artist credit styles", () => {
  const key = trackKey("STAY", "The Kid LAROI");
  expect(trackKey("STAY (with Justin Bieber)", "The Kid LAROI")).toBe(key);
  expect(trackKey("STAY", "The Kid LAROI & Justin Bieber")).toBe(key);
  expect(
    trackKey("STAY feat. Justin Bieber", "The Kid LAROI, Justin Bieber"),
  ).toBe(key);
  expect(trackKey("Tommy Lee [ft. Post Malone]", "Tyla Yaweh")).toBe(
    trackKey("Tommy Lee", "Tyla Yaweh"),
  );
  expect(trackKey("Feat", "Band")).toBe(trackKey("feat", "band"));
  // Words that can be part of a name are not separators.
  expect(primaryArtist("Simon and Garfunkel")).toBe("Simon and Garfunkel");
  expect(primaryArtist("Malcolm X")).toBe("Malcolm X");
  expect(primaryArtist("Florence + the Machine")).toBe("Florence");
  expect(primaryArtist("Tyla Yaweh feat. Post Malone")).toBe("Tyla Yaweh");
  expect(trackKey("Song (Remix)", "Band")).not.toBe(trackKey("Song", "Band"));
  // YouTube video labels are not part of the song.
  expect(trackKey("THOUSAND MILES (Official Video)", "The Kid LAROI")).toBe(
    trackKey("Thousand Miles", "The Kid LAROI"),
  );
  expect(trackKey("Song [Official Music Video]", "Band")).toBe(
    trackKey("Song", "Band"),
  );
  expect(trackKey("Song (Lyrics) (feat. Guest)", "Band")).toBe(
    trackKey("Song", "Band"),
  );
});

test("all-time history keeps old favourites out of Discover without scoring them", async () => {
  const store = new Store(":memory:");
  store.connectLastFm("host", "last-user", "session-key");
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async (title: string, artist: string) =>
        fakeSong(title, artist),
      upNextTracks: async () => [],
    },
    { lastFmApiKey: "key", random: sequence() },
    lastFmStub({
      "user.getTopTracks": () => ({
        toptracks: { track: [] },
      }),
      "user.getRecentTracks": { recenttracks: { track: [] } },
      "user.getTopArtists": { topartists: { artist: [] } },
    }),
  );
  // The 3-month call and the all-time call share a method name; answer by
  // period instead.
  Reflect.set(catalog, "request", (async (input: string) => {
    const url = new URL(String(input));
    const method = url.searchParams.get("method");
    const period = url.searchParams.get("period");
    if (method === "user.getTopTracks" && period === "overall")
      return Response.json({
        toptracks: {
          track: [{ name: "Old Flame", artist: { name: "Band" } }],
        },
      });
    if (method === "user.getTopTracks")
      return Response.json({
        toptracks: {
          track: [{ name: "Seed", artist: { name: "Band" }, playcount: "5" }],
        },
      });
    if (method === "track.getSimilar")
      return Response.json({
        similartracks: {
          track: [
            { name: "Old Flame (with Guest)", artist: { name: "Band" } },
            { name: "Truly New", artist: { name: "Other" } },
          ],
        },
      });
    return Response.json({});
  }) as typeof fetch);
  await catalog.prefetchUser("host");
  const recs = catalog.userRecommendations("host");
  expect(recs.discover.map((t) => t.title)).toEqual(["Truly New"]);
  expect(recs.favourites.map((t) => t.title).sort()).toEqual([
    "Old Flame (with Guest)",
    "Seed",
  ]);
  store.close();
});

function fakeSong(title: string, artist: string) {
  const id = title
    .replace(/[^a-zA-Z0-9]/g, "")
    .slice(0, 11)
    .padEnd(11, "x");
  return {
    sourceInput: `https://music.youtube.com/watch?v=${id}`,
    canonicalUrl: `https://music.youtube.com/watch?v=${id}`,
    sourceId: id,
    title,
    artist,
  };
}

test("huddle mix draws its lead by score instead of always taking the top", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "More Band", "Band", "morebandxxx");
  addPastTrack(store, "host", "Something Else", "Other", "somethingel");
  const tracks = {
    searchSong: async () => undefined,
    upNextTracks: async () => [],
  };
  const nowPlaying = { title: "Now", artist: "Band", sourceId: "nownownownow" };
  // A roll near the top of the range lands on the lighter candidate.
  const upset = new RecommendationCatalog(store, tracks, {
    random: () => 0.99,
  });
  const upsetPicks = await catalog(upset, nowPlaying);
  expect(upsetPicks).toEqual(["Something Else", "More Band"]);
  // A roll at the bottom keeps the strongest candidate in front.
  const usual = new RecommendationCatalog(store, tracks, { random: () => 0 });
  expect(await catalog(usual, nowPlaying)).toEqual([
    "More Band",
    "Something Else",
  ]);
  store.close();

  async function catalog(
    catalog: RecommendationCatalog,
    playing: typeof nowPlaying,
  ) {
    const candidates = await catalog.autoplayCandidates({
      userIds: ["host"],
      nowPlaying: playing,
      artistRun: 1,
    });
    return candidates.map((track) => track.metadata.title);
  }
});

test("recent autoplay picks count as neither a listener's recent scrobbles nor their top tracks", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Own Pick", "Band", "ownpickxxxx");
  store.createSession({
    id: "mix-session",
    huddleId: "huddle",
    callId: "call",
    channelId: "channel",
    threadTs: "1.0",
    creatorId: "host",
    hostId: "host",
    volume: 0.6,
  });
  store.addTrack({
    id: "mix-pick",
    sessionId: "mix-session",
    requesterId: "host",
    sourceInput: "https://example.com/mixpickxxxx",
    canonicalUrl: "https://example.com/mixpickxxxx",
    sourceId: "mixpickxxxx",
    title: "Mix Pick",
    artist: "Stranger",
    automatic: true,
    status: "played",
  });
  store.connectLastFm("host", "last-user", "session-key");
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async (title: string, artist: string) =>
        fakeSong(title, artist),
      upNextTracks: async () => [],
    },
    { lastFmApiKey: "key", random: () => 0 },
    lastFmStub({
      "user.getTopTracks": {
        toptracks: {
          track: [
            { name: "Mix Pick", artist: { name: "Stranger" }, playcount: "40" },
            {
              name: "Top Pick",
              artist: { name: "Elsewhere" },
              playcount: "40",
            },
          ],
        },
      },
      "user.getRecentTracks": {
        recenttracks: {
          track: [
            { name: "Mix Pick", artist: { "#text": "Stranger" } },
            { name: "Scrobbled", artist: { "#text": "Elsewhere" } },
          ],
        },
      },
      "user.getTopArtists": { topartists: { artist: [] } },
    }),
  );
  const candidates = await catalog.autoplayCandidates({ userIds: ["host"] });
  const titles = candidates.map((track) => track.metadata.title);
  expect(titles).toContain("Scrobbled");
  expect(titles).toContain("Top Pick");
  expect(titles).not.toContain("Mix Pick");
  store.close();
});

// A deterministic stand-in for Math.random that walks a fixed cycle, so
// weighted sampling is reproducible.
function sequence(values = [0.1, 0.5, 0.9, 0.3, 0.7]) {
  let index = 0;
  return () => values[index++ % values.length]!;
}

function lastFmStub(
  responses: Record<string, object | (() => object)>,
): typeof fetch {
  return (async (input) => {
    const url = new URL(String(input));
    const method = url.searchParams.get("method") ?? "";
    const response = responses[method];
    if (!response) return new Response("{}", { status: 404 });
    const body = typeof response === "function" ? response() : response;
    return Response.json(body);
  }) as typeof fetch;
}

function addPastTrack(
  store: Store,
  userId: string,
  title: string,
  artist: string,
  sourceId: string,
  status = "played",
) {
  store.createSession({
    id: `session-${userId}-${sourceId}`,
    huddleId: "huddle",
    callId: "call",
    channelId: "channel",
    threadTs: "1.0",
    creatorId: userId,
    hostId: userId,
    volume: 0.6,
  });
  store.addTrack({
    id: `${userId}-${sourceId}`,
    sessionId: `session-${userId}-${sourceId}`,
    requesterId: userId,
    sourceInput: `https://example.com/${sourceId}`,
    canonicalUrl: `https://example.com/${sourceId}`,
    sourceId,
    title,
    artist,
    status,
  });
}

test("huddle mix pushes down what these listeners already heard elsewhere", async () => {
  const build = () => {
    const store = new Store(":memory:");
    addPastTrack(store, "host", "Alpha", "First Band", "alphaalphaa");
    addPastTrack(store, "host", "Beta", "Second Band", "betabetabet");
    const catalog = new RecommendationCatalog(
      store,
      {
        searchSong: async (title: string, artist: string) => ({
          sourceInput: `https://music.youtube.com/watch?v=${title.toLowerCase().padEnd(11, "x")}`,
          canonicalUrl: `https://music.youtube.com/watch?v=${title.toLowerCase().padEnd(11, "x")}`,
          sourceId: title.toLowerCase().padEnd(11, "x"),
          title,
          artist,
        }),
        upNextTracks: async () => [],
      } satisfies RecommendationTracks,
      // A fixed draw keeps the sample in ranked order, so the only thing that
      // can reorder these is the score itself.
      { random: () => 0 },
      (async (_input: unknown) =>
        new Response("{}", { status: 404 })) as unknown as typeof fetch,
    );
    return { store, catalog };
  };

  const plain = build();
  const before = await plain.catalog.autoplayCandidates({ userIds: ["host"] });
  expect(before.map((track) => track.metadata.title)).toEqual([
    "Beta",
    "Alpha",
  ]);
  plain.store.close();

  const weary = build();
  const now = Date.now();
  const after = await weary.catalog.autoplayCandidates({
    userIds: ["host"],
    fatigue: new FatigueIndex(
      [{ userId: "host", title: "Beta", artist: "Second Band", playedAt: now }],
      [],
      [],
      now,
    ),
  });
  // Beta is the one they have just heard, so Alpha leads instead.
  expect(after.map((track) => track.metadata.title)).toEqual(["Alpha", "Beta"]);
  weary.store.close();
});

test("a track that resolves to another song is weighed again under that song's name", async () => {
  // Last.fm knows a song YouTube Music does not have, and the search turns
  // it into a different one; the skips are remembered under that one.
  const build = (random: () => number) => {
    const store = new Store(":memory:");
    addPastTrack(store, "host", "my cousin earl", "wtfpreston", "earl");
    addPastTrack(store, "host", "Other", "Band", "other");
    const catalog = new RecommendationCatalog(
      store,
      {
        searchSong: async (title: string) =>
          title === "my cousin earl"
            ? fakeSong("My Cousin Is My Wife", "Biscuit Beats")
            : fakeSong(title, "Band"),
        upNextTracks: async () => [],
      } satisfies RecommendationTracks,
      { random },
      (async (_input: unknown) =>
        new Response("{}", { status: 404 })) as unknown as typeof fetch,
    );
    return { store, catalog };
  };
  const titles = (candidates: { metadata: { title: string } }[]) =>
    candidates.map((track) => track.metadata.title).sort();
  const now = Date.now();
  const skipped = new FatigueIndex(
    [],
    [1, 2, 3].map((day) => ({
      userId: "host",
      title: "My Cousin Is My Wife",
      artist: "Biscuit Beats",
      weight: 1,
      skippedAt: now - day * 24 * 60 * 60_000,
    })),
    [],
    now,
  );

  const fresh = build(() => 0.5);
  expect(
    titles(await fresh.catalog.autoplayCandidates({ userIds: ["host"] })),
  ).toEqual(["My Cousin Is My Wife", "Other"]);
  fresh.store.close();

  // Skipped three times, it now comes back only a fifth as often.
  const weary = build(() => 0.5);
  expect(
    titles(
      await weary.catalog.autoplayCandidates({
        userIds: ["host"],
        fatigue: skipped,
      }),
    ),
  ).toEqual(["Other"]);
  weary.store.close();
  const lucky = build(() => 0.1);
  expect(
    titles(
      await lucky.catalog.autoplayCandidates({
        userIds: ["host"],
        fatigue: skipped,
      }),
    ),
  ).toEqual(["My Cousin Is My Wife", "Other"]);
  lucky.store.close();

  // Skipped earlier in this huddle under its real name.
  const skippedHere = build(() => 0.5);
  expect(
    titles(
      await skippedHere.catalog.autoplayCandidates({
        userIds: ["host"],
        skipped: {
          tracks: [{ title: "My Cousin Is My Wife", artist: "Biscuit Beats" }],
        },
      }),
    ),
  ).toEqual(["Other"]);
  skippedHere.store.close();

  // Just heard in this huddle under its real name, it is out regardless.
  const heard = build(() => 0);
  expect(
    titles(
      await heard.catalog.autoplayCandidates({
        userIds: ["host"],
        recent: [{ title: "My Cousin Is My Wife", artist: "Biscuit Beats" }],
      }),
    ),
  ).toEqual(["Other"]);
  heard.store.close();
});

test("huddle mix ignores fatigue carried by listeners who are not here", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Alpha", "First Band", "alphaalphaa");
  addPastTrack(store, "host", "Beta", "Second Band", "betabetabet");
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async (title: string, artist: string) => ({
        sourceInput: `https://music.youtube.com/watch?v=${title.toLowerCase().padEnd(11, "x")}`,
        canonicalUrl: `https://music.youtube.com/watch?v=${title.toLowerCase().padEnd(11, "x")}`,
        sourceId: title.toLowerCase().padEnd(11, "x"),
        title,
        artist,
      }),
      upNextTracks: async () => [],
    } satisfies RecommendationTracks,
    { random: () => 0 },
    (async (_input: unknown) =>
      new Response("{}", { status: 404 })) as unknown as typeof fetch,
  );
  const now = Date.now();
  const candidates = await catalog.autoplayCandidates({
    userIds: ["host"],
    fatigue: new FatigueIndex(
      [],
      [
        {
          userId: "absent",
          title: "Beta",
          artist: "Second Band",
          weight: 1,
          skippedAt: now,
        },
      ],
      [],
      now,
    ),
  });
  expect(candidates.map((track) => track.metadata.title)).toEqual([
    "Beta",
    "Alpha",
  ]);
  store.close();
});

function likeCatalog(store: Store) {
  return new RecommendationCatalog(
    store,
    {
      searchSong: async (title: string, artist: string) => ({
        sourceInput: `https://music.youtube.com/watch?v=${title.toLowerCase().padEnd(11, "x")}`,
        canonicalUrl: `https://music.youtube.com/watch?v=${title.toLowerCase().padEnd(11, "x")}`,
        sourceId: title.toLowerCase().padEnd(11, "x"),
        title,
        artist,
      }),
      upNextTracks: async () => [],
    } satisfies RecommendationTracks,
    // A fixed draw keeps the sample in ranked order, so the only thing that
    // can reorder these is the score itself.
    { random: () => 0 },
    (async (_input: unknown) =>
      new Response("{}", { status: 404 })) as unknown as typeof fetch,
  );
}

test("a like outweighs having added the song, and fades as it ages", async () => {
  const build = (likedAt?: number) => {
    const store = new Store(":memory:");
    addPastTrack(store, "host", "Beta", "Second Band", "betabetabet");
    if (likedAt !== undefined)
      store.likeTrack({
        userId: "host",
        title: "Alpha",
        artist: "First Band",
        likedAt,
      });
    return { store, catalog: likeCatalog(store) };
  };
  const now = Date.now();

  const plain = build();
  const untouched = await plain.catalog.autoplayCandidates({
    userIds: ["host"],
  });
  expect(untouched.map((track) => track.metadata.title)).toEqual(["Beta"]);
  plain.store.close();

  // Liking a song says more than having queued one, so it leads.
  const fresh = build(now);
  const liked = await fresh.catalog.autoplayCandidates({ userIds: ["host"] });
  expect(liked.map((track) => track.metadata.title)).toEqual(["Alpha", "Beta"]);
  const freshScore = liked[0]!.score;
  fresh.store.close();

  // The button is one way, so age is what takes a like back: one half-life on,
  // it carries half the weight and no longer outranks an added song.
  const aged = build(now - likeHalfLifeMs);
  const faded = await aged.catalog.autoplayCandidates({ userIds: ["host"] });
  expect(
    faded.find((track) => track.metadata.title === "Alpha")!.score,
  ).toBeCloseTo(freshScore / 2, 5);
  expect(faded.map((track) => track.metadata.title)).toEqual(["Beta", "Alpha"]);
  aged.store.close();

  // Past the window the decay has taken it to nothing worth reading.
  const forgotten = build(now - likeWindowMs - 1);
  expect(
    (await forgotten.catalog.autoplayCandidates({ userIds: ["host"] })).map(
      (track) => track.metadata.title,
    ),
  ).toEqual(["Beta"]);
  forgotten.store.close();
});

test("a liked song comes back in the listener's own favourites", async () => {
  const store = new Store(":memory:");
  store.likeTrack({ userId: "host", title: "Alpha", artist: "First Band" });
  const catalog = likeCatalog(store);
  await catalog.prefetchUser("host");
  const recommendations = catalog.userRecommendations("host");
  // A like is the listener seeing their own feedback come back as a
  // recommendation, which is the only place it is ever visible.
  expect(recommendations.favourites.map((track) => track.title)).toEqual([
    "Alpha",
  ]);
  expect(recommendations.discover.map((track) => track.title)).toEqual([]);
  store.close();
});

test("an aged like seeds its artist as weakly as it seeds the song", async () => {
  // With no scrobbler connected, the artists someone liked are all the mix has
  // to seed similar-artist lookups with, so the age of a like has to carry
  // through to the seed. "Faded" is liked twice and "Fresh" once, so counting
  // likes alone puts Faded ahead however old its likes are.
  const discoverFor = async (fadedLikedAt: number) => {
    const store = new Store(":memory:");
    for (const title of ["Old One", "Old Two"])
      store.likeTrack({
        userId: "host",
        title,
        artist: "Faded",
        likedAt: fadedLikedAt,
      });
    store.likeTrack({ userId: "host", title: "New One", artist: "Fresh" });
    const videoId = (title: string) =>
      title
        .toLowerCase()
        .replace(/[^a-z0-9]/g, "")
        .slice(0, 11)
        .padEnd(11, "x");
    const catalog = new RecommendationCatalog(
      store,
      {
        searchSong: async (title: string, artist: string) => ({
          sourceInput: `https://music.youtube.com/watch?v=${videoId(title)}`,
          canonicalUrl: `https://music.youtube.com/watch?v=${videoId(title)}`,
          sourceId: videoId(title),
          title,
          artist,
        }),
        upNextTracks: async () => [],
      } satisfies RecommendationTracks,
      { lastFmApiKey: "key", random: () => 0 },
      (async (input: unknown) => {
        const url = new URL(String(input));
        const method = url.searchParams.get("method") ?? "";
        const artist = url.searchParams.get("artist") ?? "";
        if (method === "artist.getSimilar")
          return Response.json({
            similarartists: {
              artist: [{ name: `${artist} Neighbour`, match: "1" }],
            },
          });
        if (method === "artist.getTopTracks")
          return Response.json({
            toptracks: {
              track: [{ name: `${artist} Hit`, artist: { name: artist } }],
            },
          });
        return new Response("{}", { status: 404 });
      }) as typeof fetch,
    );
    await catalog.prefetchUser("host");
    const titles = catalog
      .userRecommendations("host")
      .discover.map((track) => track.title);
    store.close();
    return titles;
  };

  const now = Date.now();
  // All three likes fresh: two likes beat one, so Faded leads its neighbour in.
  expect(await discoverFor(now)).toEqual([
    "Faded Neighbour Hit",
    "Fresh Neighbour Hit",
  ]);

  // The same two likes, three half-lives old. They are still the only thing
  // seeding Faded, but what is left of them no longer outweighs one fresh
  // like, so the order turns over.
  expect(await discoverFor(now - likeHalfLifeMs * 3)).toEqual([
    "Fresh Neighbour Hit",
    "Faded Neighbour Hit",
  ]);
});

test("liking the same song under two spellings is still one like", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Rival", "Other Band", "rivalrivalr");
  // Two rows as far as SQLite is concerned, one song as far as the mix is
  // concerned: the autoplay pick resolved to a differently-titled video than
  // the one this listener had added, and they liked both airings.
  store.likeTrack({
    userId: "host",
    title: "Alpha (Official Video)",
    artist: "First Band",
  });
  store.likeTrack({
    userId: "host",
    title: "Alpha",
    artist: "First Band feat. Guest",
  });
  expect(store.recentLikes(["host"], 0)).toHaveLength(2);
  const catalog = likeCatalog(store);
  const candidates = await catalog.autoplayCandidates({ userIds: ["host"] });
  const alpha = candidates.find((track) =>
    track.metadata.title.startsWith("Alpha"),
  )!;
  // One like's worth, not two.
  expect(alpha.score).toBeCloseTo(3, 5);
  store.close();
});

test("a like from a clock that stepped backwards is not worth more than a fresh one", async () => {
  const store = new Store(":memory:");
  store.likeTrack({
    userId: "host",
    title: "Alpha",
    artist: "First Band",
    likedAt: Date.now() + likeHalfLifeMs * 2,
  });
  const catalog = likeCatalog(store);
  const candidates = await catalog.autoplayCandidates({ userIds: ["host"] });
  expect(candidates[0]!.score).toBeCloseTo(3, 5);
  store.close();
});

test("huddle mix only uses the sources each listener gives it", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Added Song", "Band", "addedsongxx");
  store.connectLastFm("host", "last-user", "session-key");
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async (title: string, artist: string) =>
        fakeSong(title, artist),
      upNextTracks: async () => [],
    },
    { lastFmApiKey: "key", random: sequence() },
    lastFmStub({
      "user.getTopTracks": {
        toptracks: {
          track: [
            {
              name: "Scrobbled Song",
              artist: { name: "Other" },
              playcount: "9",
            },
          ],
        },
      },
      "user.getRecentTracks": { recenttracks: { track: [] } },
    }),
  );
  const titles = async () =>
    (await catalog.autoplayCandidates({ userIds: ["host"] })).map(
      (candidate) => candidate.metadata.title,
    );

  store.setHuddleMixSources("host", { lastfm: false });
  expect(await titles()).toEqual(["Added Song"]);
  store.setHuddleMixSources("host", { added: false, lastfm: true });
  expect(await titles()).toEqual(["Scrobbled Song"]);
  store.setHuddleMixSources("host", { lastfm: false });
  expect(catalog.huddleMixOptedIn("host")).toBe(false);
  expect(await titles()).toEqual([]);
  store.close();
});

test("a live stream someone added is not a song for the mix to pick", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Beta", "Second Band", "betabetabet");
  // Saved with a YouTube ID, so it would be taken as it is, as a file to
  // download, with nothing left to say it never ends.
  store.addTrack({
    id: "host-radio",
    sessionId: "session-host-betabetabet",
    requesterId: "host",
    sourceInput: "https://www.youtube.com/watch?v=radioradior",
    canonicalUrl: "https://www.youtube.com/watch?v=radioradior",
    sourceId: "radioradior",
    title: "Radio",
    artist: "Channel",
    live: true,
    status: "played",
  });
  expect(store.recentTracks("host").map((track) => track.title)).toContain(
    "Radio",
  );
  const catalog = likeCatalog(store);
  const candidates = await catalog.autoplayCandidates({ userIds: ["host"] });
  expect(candidates.map((track) => track.metadata.title)).toEqual(["Beta"]);
  await catalog.prefetchUser("host");
  const { favourites, discover } = catalog.userRecommendations("host");
  expect(
    [...favourites, ...discover].map((track) => track.title),
  ).not.toContain("Radio");
  store.close();
});

test("laneWeight rewards independent lanes agreeing, and Last.fm a little", () => {
  expect(laneWeight(["similar"])).toBe(1);
  // Adding and liking are the same listener's choices, not two lanes.
  expect(laneWeight(["huddlefm", "liked"])).toBe(1);
  expect(laneWeight(["similar", "related"])).toBe(1);
  expect(laneWeight(["huddlefm", "similar"])).toBeCloseTo(1.6);
  expect(laneWeight(["lastfm"])).toBeCloseTo(1.3);
  expect(laneWeight(["huddlefm", "lastfm", "similar"])).toBeCloseTo(2.2 * 1.3);
});

test("a like stays in the mix only with another lane or most of the room", () => {
  const like = (userId: string, title: string) => ({
    userId,
    weight: 3,
    source: "liked",
    title,
    artist: "Band",
  });
  const contributions = [
    like("a", "Alone"),
    like("a", "Backed"),
    {
      userId: "similar",
      weight: 1,
      source: "similar",
      title: "Backed",
      artist: "Band",
    },
    // Adding it too is still only the listeners' own choice.
    {
      userId: "b",
      weight: 2,
      source: "huddlefm",
      title: "Alone",
      artist: "Band",
    },
    like("a", "Shared"),
    like("b", "Shared"),
  ];
  const kept = (roomSize: number) =>
    supportedLikes(contributions, roomSize)
      .filter((track) => track.source === "liked")
      .map((track) => `${track.userId}:${track.title}`);
  expect(kept(1)).toEqual(["a:Alone", "a:Backed", "a:Shared", "b:Shared"]);
  expect(kept(3)).toEqual(["a:Backed", "a:Shared", "b:Shared"]);
  expect(kept(4)).toEqual(["a:Backed"]);
  // Other lanes are never dropped.
  expect(supportedLikes(contributions, 4)).toContainEqual(contributions[3]!);
});

test("ReceptionIndex pushes down songs rooms keep turning away", () => {
  const row = (
    sourceId: string,
    title: string,
    plays: number,
    skips: number,
    removals = 0,
  ) => ({ sourceId, title, artist: "Band", plays, skips, removals });
  const index = new ReceptionIndex([
    row("rejected001", "Rejected", 8, 6),
    row("fewouting01", "Few", 3, 3),
    row("liked000001", "Liked", 10, 2),
    // Two uploads of one song add up by name.
    row("uploadone01", "Split", 3, 3),
    row("uploadtwo01", "Split (Official Video)", 2, 2),
    // Taken out of the queue before it played: each is an outing too.
    row("removed0001", "Removed", 10, 0, 6),
    row("removed0002", "Mostly Removed", 4, 1, 4),
    // Older removals read as skips, so skips can outnumber plays.
    row("oldremoved1", "Old", 1, 6),
  ]);
  const song = (title: string, sourceId?: string) => ({
    title,
    artist: "Band",
    ...(sourceId ? { sourceId } : {}),
  });
  expect(index.multiplier(song("Rejected", "rejected001"))).toBeCloseTo(0.25);
  expect(index.multiplier(song("Rejected"))).toBeCloseTo(0.25);
  expect(index.multiplier(song("Few", "fewouting01"))).toBe(1);
  expect(index.multiplier(song("Liked", "liked000001"))).toBe(1);
  expect(index.multiplier(song("Split", "uploadone01"))).toBeCloseTo(0.1);
  // Six removals over sixteen outings is not more often than not.
  expect(index.multiplier(song("Removed", "removed0001"))).toBe(1);
  // Five of eight outings turned away.
  expect(index.multiplier(song("Mostly Removed", "removed0002"))).toBeCloseTo(
    0.5625,
  );
  expect(index.multiplier(song("Old", "oldremoved1"))).toBeCloseTo(0.1);
  expect(index.multiplier(song("Unknown", "unknown0001"))).toBe(1);
  // One skip of a song played once does not sink what it says about taste.
  const once = new ReceptionIndex([row("onceonly001", "Once", 1, 1)]);
  expect(once.addedShare(song("Once", "onceonly001"))).toBeCloseTo(0.75);
  // On a tie, the song's tally wins, with its other uploads' skips in it.
  const tied = new ReceptionIndex([
    row("tiedplayed1", "Tied", 10, 0),
    row("tiedskippd1", "Tied (Lyrics)", 0, 6),
  ]);
  expect(tied.multiplier(song("Tied", "tiedplayed1"))).toBeCloseTo(0.64);
  expect(index.addedShare(song("Few", "fewouting01"))).toBeCloseTo(0.55);
  expect(index.addedShare(song("Liked", "liked000001"))).toBeCloseTo(0.875);
  expect(index.addedShare(song("Unknown"))).toBe(1);
  // A name that says nothing is not matched to other songs by it.
  const unnamed = new ReceptionIndex([row("unnamed0001", "!!!", 9, 9)]);
  expect(unnamed.multiplier(song("???"))).toBe(1);
  expect(unnamed.multiplier(song("!!!", "unnamed0001"))).toBeCloseTo(0.1);
});

test("songReception counts plays, skips and removals by upload", () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Song", "Band", "songsongson");
  addPastTrack(store, "guest", "Song", "Band", "songsongson");
  addPastTrack(store, "guest", "Queued", "Band", "queuedqueue", "ready");
  addPastTrack(store, "guest", "Failed", "Band", "failedfaile", "failed");
  // Played three times over by looping; a row from before plays were counted
  // played once.
  store.setTrack("host-songsongson", { plays: 3 });
  // Video mode's plays count, as its skips are in the room's.
  store.addTrack({
    id: "video-play",
    sessionId: "session-host-songsongson",
    requesterId: "host",
    sourceInput: "https://example.com/songsongson",
    canonicalUrl: "https://example.com/songsongson",
    sourceId: "songsongson",
    title: "Song",
    artist: "Band",
    status: "played",
    isVideo: true,
  });
  const skip = (extra: { skippedAt?: number; removed?: boolean } = {}) =>
    store.recordRoomSkip({
      roomId: "channel",
      userId: "guest",
      sourceId: "songsongson",
      title: "Song",
      artist: "Band",
      ...extra,
    });
  skip();
  skip();
  skip({ removed: true });
  // Out of the window.
  skip({ skippedAt: 1 });
  store.recordRoomSkip({
    roomId: "channel",
    title: "No Source",
    artist: "Band",
  });
  expect(store.songReception(1_000)).toEqual([
    {
      sourceId: "songsongson",
      title: "Song",
      artist: "Band",
      plays: 5,
      skips: 2,
      removals: 1,
    },
  ]);
  store.close();
});

test("huddle mix pushes down added songs rooms keep skipping", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Kept", "First Band", "keptkeptkep");
  addPastTrack(store, "host", "Skipped", "Second Band", "skippedskip");
  for (let index = 0; index < 6; index++) {
    addPastTrack(
      store,
      `other${index}`,
      "Skipped",
      "Second Band",
      "skippedskip",
    );
    store.recordRoomSkip({
      roomId: "channel",
      userId: `other${index}`,
      sourceId: "skippedskip",
      title: "Skipped",
      artist: "Second Band",
    });
  }
  const catalog = new RecommendationCatalog(
    store,
    { searchSong: async () => undefined, upNextTracks: async () => [] },
    { random: () => 0 },
  );
  const candidates = await catalog.autoplayCandidates({ userIds: ["host"] });
  const score = (title: string) =>
    candidates.find((track) => track.metadata.title === title)!.score;
  // Turned away 6 of 7 times: the room-wide record alone leaves 0.08 of its
  // score, and the adder's own weight halving with it takes it under 0.06.
  expect(score("Skipped")).toBeLessThan(score("Kept") * 0.06);
  store.close();
});

test("huddle mix drops a lone like unless its likers are most of the room", async () => {
  const store = new Store(":memory:");
  addPastTrack(store, "host", "Added", "First Band", "addedadded0");
  store.likeTrack({ userId: "host", title: "Liked", artist: "Second Band" });
  const catalog = new RecommendationCatalog(
    store,
    {
      searchSong: async (title: string, artist: string) => ({
        sourceInput: `https://music.youtube.com/watch?v=${title.toLowerCase().padEnd(11, "x")}`,
        canonicalUrl: `https://music.youtube.com/watch?v=${title.toLowerCase().padEnd(11, "x")}`,
        sourceId: title.toLowerCase().padEnd(11, "x"),
        title,
        artist,
      }),
      upNextTracks: async () => [],
    },
    { random: () => 0 },
  );
  const titles = async (userIds: string[]) =>
    (await catalog.autoplayCandidates({ userIds })).map(
      (track) => track.metadata.title,
    );
  expect(await titles(["host"])).toContain("Liked");
  // The guest's choice to keep out of the mix still makes them part of the
  // room the like has to win over.
  store.setHuddleMixOptIn("guest", false);
  expect(await titles(["host", "guest"])).not.toContain("Liked");
  expect(await titles(["host", "guest"])).toContain("Added");
  store.close();
});
