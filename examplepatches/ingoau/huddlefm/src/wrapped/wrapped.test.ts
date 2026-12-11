import { Database } from "bun:sqlite";
import { expect, test } from "bun:test";
import { mkdtempSync, readFileSync, rmSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import type { Interaction } from "../slack-app.ts";
import { Store } from "../store.ts";
import { cachedFetcher, Images } from "./assets.ts";
import {
  clock,
  dayMonth,
  duration,
  hoursMinutes,
  short,
  times,
} from "./format.ts";
import { buildWrapped } from "./page.ts";
import {
  isWrappedDm,
  WRAPPED_ACTION_ID,
  WRAPPED_OPEN_URL_ACTION_ID,
  WRAPPED_REGEN_MS,
  WrappedService,
  type WrappedStorage,
} from "./service.ts";
import {
  artistsOf,
  parseAuditLine,
  parseAuditLog,
  WrappedStats,
  zoned,
  type Sources,
} from "./stats.ts";
import { Style } from "./style.ts";

const ALICE = "UALICE0001";
const BOB = "UBOB000002";
const BOT = "UBOT000003";
const CAROL = "UCAROL0004";

const SEP_2026_MS = Date.UTC(2026, 8, 1, 10, 0);

/** Two huddles in 2026: Alice and Bob in the first, Alice alone with the bot in the second. */
function sources(): Sources {
  const db = new Database(":memory:");
  db.run(
    "create table sessions (id text, creator_id text, created_at integer)",
  );
  db.run("create table session_participants (session_id text, user_id text)");
  db.run(
    "create table tracks (id text, requester_id text, title text, artist text, duration integer, automatic integer, live integer, artwork text, created_at integer)",
  );
  db.run(
    "create table track_plays (session_id text, user_id text, title text, artist text)",
  );
  db.run("insert into sessions values ('s1', ?, ?), ('s2', ?, ?)", [
    ALICE,
    SEP_2026_MS,
    ALICE,
    SEP_2026_MS + 20 * 60_000,
  ]);
  db.run(
    "insert into session_participants values ('s1', ?), ('s1', ?), ('s1', ?)",
    [ALICE, BOB, BOT],
  );
  db.run(
    `insert into tracks values
      ('t1', ?, 'Glue', 'Bicep', 270, 0, 0, null, ?),
      ('t2', ?, 'Opal', 'Bicep & Clara La San', 300, 0, 0, null, ?),
      ('t3', ?, 'Atlas', 'Bicep', 240, 1, 0, null, ?),
      ('t4', ?, 'Film', 'Someone', 7200, 0, 0, null, ?)`,
    [
      ALICE,
      SEP_2026_MS,
      BOB,
      SEP_2026_MS,
      ALICE,
      SEP_2026_MS,
      ALICE,
      SEP_2026_MS,
    ],
  );

  const at = (minute: number) =>
    new Date(Date.UTC(2026, 8, 1, 10, minute)).toISOString();
  const actor = (id: string) => ({
    id,
    name: id === ALICE ? "alice" : id === BOB ? "bob" : "HuddleFM",
  });
  const track = (
    id: string,
    title: string,
    artist: string,
    requesterId: string,
    origin = "manual",
  ) => ({
    trackId: id,
    title,
    artist,
    requesterId,
    origin,
  });
  const events = [
    {
      time: at(0),
      event: "session.started",
      actor: actor(ALICE),
      sessionId: "s1",
    },
    {
      time: at(1),
      event: "track.added",
      actor: actor(ALICE),
      sessionId: "s1",
      ...track("t1", "Glue", "Bicep", ALICE),
    },
    {
      time: at(1),
      event: "track.started",
      actor: actor("system"),
      sessionId: "s1",
      ...track("t1", "Glue", "Bicep", ALICE),
    },
    {
      time: at(3),
      event: "track.skipped",
      actor: actor(BOB),
      sessionId: "s1",
      ...track("t1", "Glue", "Bicep", ALICE),
    },
    {
      time: at(3),
      event: "track.started",
      actor: actor("system"),
      sessionId: "s1",
      ...track("t2", "Opal", "Bicep & Clara La San", BOB),
    },
    {
      time: at(8),
      event: "track.finished",
      actor: actor("system"),
      sessionId: "s1",
      ...track("t2", "Opal", "Bicep & Clara La San", BOB),
    },
    {
      time: at(8),
      event: "track.started",
      actor: actor("system"),
      sessionId: "s1",
      ...track("t3", "Atlas", "Bicep", ALICE, "autoplay"),
    },
    {
      time: at(9),
      event: "volume.changed",
      actor: actor(ALICE),
      sessionId: "s1",
      previous: 0.6,
      volume: 0.4,
    },
    {
      time: at(9),
      event: "action.denied",
      actor: actor(BOB),
      sessionId: "s1",
      capability: "volume",
    },
    {
      time: at(10),
      event: "communism.started",
      actor: actor(ALICE),
      sessionId: "s1",
    },
    {
      time: at(12),
      event: "session.ended",
      actor: actor(ALICE),
      sessionId: "s1",
    },
    {
      time: at(20),
      event: "session.started",
      actor: actor(ALICE),
      sessionId: "s2",
    },
    {
      time: at(21),
      event: "track.added",
      actor: actor(ALICE),
      sessionId: "s2",
      ...track("t1", "Glue", "Bicep", ALICE),
    },
    {
      time: at(21),
      event: "track.started",
      actor: actor("system"),
      sessionId: "s2",
      ...track("t1", "Glue", "Bicep", ALICE),
    },
    {
      time: at(26),
      event: "track.finished",
      actor: actor("system"),
      sessionId: "s2",
      ...track("t1", "Glue", "Bicep", ALICE),
    },
    {
      time: at(27),
      event: "session.ended",
      actor: actor(ALICE),
      sessionId: "s2",
    },
  ];
  return {
    db,
    audit: events
      .map((event) => parseAuditLine(JSON.stringify(event)))
      .filter((event) => event !== undefined),
    botUserId: BOT,
    year: 2026,
    users: {
      [ALICE]: {
        id: ALICE,
        name: "alice",
        realName: "Alice Liddell",
        tz: "Australia/Sydney",
      },
      [BOB]: { id: BOB, name: "bob", realName: "Bob", tz: "UTC" },
    },
  };
}

test("counts what each person heard, added and did", () => {
  const stats = new WrappedStats(sources());

  const alice = stats.forUser(ALICE);
  // Glue (2 min until Bob skipped it), Opal (5 min), Atlas (4 min) and Glue again (5 min).
  expect(alice.year).toBe(2026);
  expect(alice.period).toEqual({ from: "2026-09-01", to: "2026-09-01" });
  expect(alice.totals.minutes).toBe(16);
  expect(alice.totals.plays).toBe(4);
  expect(alice.totals.huddles).toBe(2);
  expect(alice.totals.added).toBe(2);
  expect(alice.totals.rank).toBe(1);
  expect(alice.topSongs).toEqual([
    { title: "Glue", artist: "Bicep", adds: 2, artwork: undefined },
  ]);
  expect(alice.topArtists.map((a) => a.name)).toEqual(["Bicep"]);
  expect(alice.humanVsAlgo).toEqual({ human: 3, algorithm: 1, yours: 2 });
  expect(alice.skippedYou).toMatchObject({
    count: 1,
    ofPlayed: 2,
    self: 0,
    topSkipper: { id: BOB, count: 1 },
  });
  expect(alice.controls).toMatchObject({
    volume: 1,
    volumeDown: 1,
    volumeUp: 0,
  });
  expect(alice.communism).toEqual({
    you: 1,
    everyone: 1,
    rank: 1,
    comrades: 1,
  });
  expect(alice.records.longestHuddle).toMatchObject({
    seconds: 720,
    songs: 3,
    peopleCount: 1,
  });
  // A two-hour film isn't a song.
  expect(alice.records.longestSong).toEqual({
    title: "Glue",
    artist: "Bicep",
    seconds: 270,
  });
  expect(alice.people.buddies).toMatchObject([{ id: BOB, count: 1 }]);
  // Sydney is UTC+10 in September, so 10:00 UTC listening lands at 8pm.
  expect(Math.round(alice.timing.hours[20]!)).toBe(16);

  const bob = stats.forUser(BOB);
  expect(bob.denied).toEqual([["volume", 1]]);
  expect(bob.totals.rank).toBe(2);
});

test("filters sessions, audit events and tracks to the target year", () => {
  const src = sources();
  const prevYear = new Date(Date.UTC(2025, 11, 31, 23, 0)).toISOString();
  src.audit.push(
    parseAuditLine(
      JSON.stringify({
        time: prevYear,
        event: "communism.started",
        actor: { id: ALICE, name: "alice" },
        sessionId: "old",
      }),
    )!,
  );
  src.db.run(
    "insert into tracks values ('old', ?, 'Old Song', 'Old Artist', 600, 0, 0, null, ?)",
    [ALICE, Date.UTC(2025, 5, 1)],
  );

  const alice = new WrappedStats(src).forUser(ALICE);
  expect(alice.communism.you).toBe(1);
  expect(alice.records.longestSong?.title).toBe("Glue");
});

test("parseAuditLog skips malformed lines cleanly", () => {
  const valid = JSON.stringify({
    time: "2026-09-01T10:00:00.000Z",
    event: "session.started",
  });
  expect(parseAuditLog(`${valid}\n{not json\n\n`).length).toBe(1);
});

test("finds a person's longest song among the ones they queued", () => {
  const src = sources();
  src.db.run("update tracks set requester_id = ? where id = 't2'", [ALICE]);
  expect(new WrappedStats(src).forUser(ALICE).records.longestSong).toEqual({
    title: "Opal",
    artist: "Bicep & Clara La San",
    seconds: 300,
  });
});

test("ignores songs that were queued but never played", () => {
  const src = sources();
  src.db.run(
    "insert into tracks values ('t5', ?, 'Overture', 'Chris Roe', 400, 0, 0, null, ?)",
    [ALICE, SEP_2026_MS],
  );
  // A whole album queued and cleared straight away, before any of it played.
  for (let minute = 2; minute <= 4; minute++) {
    const event = parseAuditLine(
      JSON.stringify({
        time: new Date(Date.UTC(2026, 8, 1, 10, minute)).toISOString(),
        event: "track.added",
        actor: { id: ALICE, name: "alice" },
        sessionId: "s1",
        trackId: `t5-${minute}`,
        title: "Overture",
        artist: "Chris Roe",
        requesterId: ALICE,
        origin: "manual",
      }),
    );
    if (event) src.audit.push(event);
  }
  const alice = new WrappedStats(src).forUser(ALICE);
  expect(alice.totals.added).toBe(2);
  expect(alice.topArtists.map((a) => a.name)).toEqual(["Bicep"]);
  expect(alice.topSongs.map((s) => s.title)).toEqual(["Glue"]);
  expect(alice.records.longestSong?.title).toBe("Glue");
});

test("leaves out people excluded after the stats are built, such as bots", () => {
  const stats = new WrappedStats(sources());
  expect(stats.listeners().sort()).toEqual([ALICE, BOB]);
  expect(stats.forUser(ALICE).people.buddies).toMatchObject([{ id: BOB }]);
  stats.exclude([BOB]);
  expect(stats.listeners()).toEqual([ALICE]);
  expect(stats.forUser(ALICE).people.buddies).toEqual([]);
  expect(stats.forUser(ALICE).totals.rank).toBe(1);
});

test("WrappedService asks Slack which listeners are bots, leaves them out, and remembers", async () => {
  const dir = mkdtempSync(join(tmpdir(), "wrapped-bots-"));
  try {
    const { store, auditPath } = seedStoreAndAudit(dir);
    const pages: string[] = [];
    const lookups: string[] = [];
    const make = () =>
      new WrappedService({
        config: {
          year: 2026,
          publicUrl: "https://wrapped.example.com",
          endpoint: "https://account.r2.cloudflarestorage.com",
          bucket: "huddlefm-wrapped",
          accessKeyId: "k",
          secretAccessKey: "s",
        },
        store,
        audit: { flush: async () => {} },
        auditPath,
        slack: {
          async ephemeral() {},
          async dm() {
            return undefined;
          },
          async userProfile(id) {
            lookups.push(id);
            return id === BOB
              ? { id, name: "robo", realName: "Robo", isBot: true }
              : { id, name: "alice", realName: "Alice Liddell", tz: "UTC" };
          },
        },
        botUserId: () => BOT,
        capture: () => {},
        storage: {
          async put(_key, html) {
            pages.push(html);
          },
          async delete() {},
        },
        fetcher: async () => undefined,
        cacheDir: dir,
        regenMs: 0,
      });

    await make().requestFromDm(ALICE, "D123");
    expect(pages).toHaveLength(1);
    expect(pages[0]).not.toContain("Robo");
    expect(JSON.parse(readFileSync(join(dir, "bots.json"), "utf8"))).toEqual({
      [ALICE]: false,
      [BOB]: true,
    });

    // A new service, as after a restart, reads the list instead of asking again.
    lookups.length = 0;
    await make().requestFromDm(ALICE, "D123");
    expect(pages).toHaveLength(2);
    expect(lookups).not.toContain(BOB);
    store.db.close();
  } finally {
    rmSync(dir, { recursive: true, force: true });
  }
});

test("splits artist credits", () => {
  expect(artistsOf("Bicep & Clara La San")).toEqual(["Bicep", "Clara La San"]);
  expect(artistsOf("Flume feat. MAY-A")).toEqual(["Flume", "MAY-A"]);
  expect(artistsOf("")).toEqual(["Unknown"]);
});

test("reads local time in the person's zone", () => {
  const local = zoned(Date.UTC(2026, 8, 30, 15, 12) / 1000, "Australia/Sydney");
  expect(local).toMatchObject({
    hour: 1,
    minute: 12,
    weekday: 3,
    month: "2026-10",
  });
  expect(local.iso).toBe("2026-10-01T01:12:00+10:00");
});

test("formats numbers and dates for the pages", () => {
  expect(times(1)).toBe("once");
  expect(times(2)).toBe("twice");
  expect(times(7)).toBe("7 times");
  expect(hoursMinutes(77796)).toBe("21h 36m");
  expect(duration(1079)).toBe("17:59");
  expect(duration(6421)).toBe("1:47:01");
  expect(dayMonth("2026-09-20T12:01:34+10:00")).toBe("20 September");
  expect(dayMonth("2026-08-16")).toBe("16 August");
  expect(clock("2026-09-30T01:12:12+10:00")).toBe("1:12am");
  expect(short({ name: "alice", realName: "Alice Liddell" })).toBe("Alice");
  expect(short({ name: "......alex....", realName: "......alex...." })).toBe(
    "......alex....",
  );
});

test("gives each person a stable look of their own", () => {
  expect(new Style(ALICE, 2026).describe()).toBe(
    new Style(ALICE, 2026).describe(),
  );
  const looks = new Set(
    Array.from({ length: 40 }, (_, i) =>
      new Style(`U${i}TEST`, 2026).describe(),
    ),
  );
  expect(looks.size).toBeGreaterThan(30);
});

test("builds a self-contained story without external lookups and fills profiles", async () => {
  const src = sources();
  src.users = {};
  const stats = new WrappedStats(src).forUser(ALICE);
  const { html, pages, name } = await buildWrapped(stats, {
    fetcher: async () => undefined,
    resolveProfile: async (id) =>
      id === ALICE
        ? { id, name: "alice", realName: "Alice Liddell" }
        : id === BOB
          ? { id, name: "bob", realName: "Bob Builder" }
          : undefined,
  });
  expect(name).toBe("Alice");
  expect(pages).toBeGreaterThan(10);
  expect(html).toContain("<title>Alice's HuddleFM Wrapped</title>");
  expect(html).toContain("Wrapped 2026");
  expect(html).toContain('data-label="Your card"');
  expect(html).toContain("modernScreenshot");
  expect(html).not.toContain(BOB);
  // Nothing outside the file: no external scripts, stylesheets or images.
  expect(html).not.toMatch(/<(script|link|img)[^>]+(src|href)="https?:/);
  // No missing values in the markup (the inlined screenshot library says "undefined" itself).
  expect(html.slice(0, html.indexOf("<script>"))).not.toContain("undefined");
});

function makeInteraction(overrides: Partial<Interaction> = {}): Interaction {
  return {
    type: "block_actions",
    userId: ALICE,
    actionId: WRAPPED_ACTION_ID,
    value: "2026",
    channelId: "C123",
    messageTs: "100.1",
    threadTs: "100.0",
    triggerId: "",
    metadata: "",
    state: {},
    ...overrides,
  };
}

function seedStoreAndAudit(dir: string) {
  const store = new Store(":memory:");
  const sessionAt = Date.UTC(2026, 8, 1, 10, 0);
  store.db.run(
    `INSERT INTO sessions (id, huddle_id, call_id, channel_id, thread_ts, creator_id, status, created_at, updated_at)
     VALUES ('s1', 'h1', 'call1', 'C123', '100.0', ?, 'ended', ?, ?)`,
    [ALICE, sessionAt, sessionAt + 600_000],
  );
  store.db.run(
    "INSERT INTO session_participants (session_id, user_id) VALUES ('s1', ?), ('s1', ?)",
    [ALICE, BOB],
  );
  store.db.run(
    `INSERT INTO tracks (id, session_id, requester_id, source_input, canonical_url, source_id, title, artist, duration, automatic, live, status, created_at)
     VALUES ('t1', 's1', ?, 'yt', 'https://example.com/t1', 'src1', 'Glue', 'Bicep', 270, 0, 0, 'played', ?)`,
    [ALICE, sessionAt + 60_000],
  );
  const at = (minute: number) =>
    new Date(Date.UTC(2026, 8, 1, 10, minute)).toISOString();
  const auditPath = join(dir, "audit.jsonl");
  const lines = [
    {
      time: at(0),
      event: "session.started",
      actor: { id: ALICE, name: "alice" },
      sessionId: "s1",
    },
    {
      time: at(1),
      event: "track.added",
      actor: { id: ALICE, name: "alice" },
      sessionId: "s1",
      trackId: "t1",
      title: "Glue",
      artist: "Bicep",
      requesterId: ALICE,
      origin: "manual",
    },
    {
      time: at(1),
      event: "track.started",
      actor: { id: "system", name: "HuddleFM" },
      sessionId: "s1",
      trackId: "t1",
      title: "Glue",
      artist: "Bicep",
      requesterId: ALICE,
      origin: "manual",
    },
    {
      time: at(5),
      event: "track.finished",
      actor: { id: "system", name: "HuddleFM" },
      sessionId: "s1",
      trackId: "t1",
      title: "Glue",
      artist: "Bicep",
      requesterId: ALICE,
      origin: "manual",
    },
    {
      time: at(6),
      event: "session.ended",
      actor: { id: ALICE, name: "alice" },
      sessionId: "s1",
    },
  ];
  writeFileSync(
    auditPath,
    lines.map((line) => JSON.stringify(line)).join("\n"),
  );
  return { store, auditPath };
}

test("WrappedService generates under a random slug, caches for 24h, overwrites after 24h, and deletes on forget", async () => {
  const dir = mkdtempSync(join(tmpdir(), "wrapped-service-"));
  try {
    const { store, auditPath } = seedStoreAndAudit(dir);
    let now = Date.UTC(2026, 11, 3, 12, 0);
    const uploads: { key: string; html: string }[] = [];
    const deleted: string[] = [];
    const ephemerals: {
      channel: string;
      user: string;
      text: string;
      threadTs?: string;
      blocks?: unknown[];
    }[] = [];

    const storage: WrappedStorage = {
      async put(key, html) {
        uploads.push({ key, html });
      },
      async delete(key) {
        deleted.push(key);
      },
    };
    const service = new WrappedService({
      config: {
        year: 2026,
        publicUrl: "https://wrapped.example.com",
        endpoint: "https://account.r2.cloudflarestorage.com",
        bucket: "huddlefm-wrapped",
        accessKeyId: "k",
        secretAccessKey: "s",
      },
      store,
      audit: { flush: async () => {} },
      auditPath,
      slack: {
        async ephemeral(channel, user, text, threadTs, blocks) {
          ephemerals.push({ channel, user, text, threadTs, blocks });
        },
        async dm() {
          return undefined;
        },
        async userProfile(id) {
          if (id === ALICE)
            return {
              id,
              name: "alice",
              realName: "Alice Liddell",
              tz: "UTC",
            };
          return { id, name: "bob", realName: "Bob", tz: "UTC" };
        },
      },
      botUserId: () => BOT,
      excludedUserIds: new Set(["UEXCLUDED1"]),
      storage,
      fetcher: async () => undefined,
      cacheDir: dir,
      now: () => now,
      slug: () => "AbCdEf123456",
    });

    // First click: generates and uploads under random slug (never the user ID).
    await service.action(makeInteraction());
    expect(uploads).toHaveLength(1);
    expect(uploads[0]!.key).toBe("2026/AbCdEf123456");
    expect(uploads[0]!.key).not.toContain(ALICE);
    expect(uploads[0]!.html).toContain("Alice's HuddleFM Wrapped");
    expect(store.wrappedPage(ALICE, 2026)).toEqual({
      slug: "AbCdEf123456",
      generatedAt: now,
    });
    expect(ephemerals.map((e) => e.text)).toEqual([
      "Building your 2026 HuddleFM Wrapped…",
      "Your 2026 HuddleFM Wrapped is ready: https://wrapped.example.com/2026/AbCdEf123456",
    ]);
    expect(ephemerals[1]!.threadTs).toBe("100.0");

    // Clicking the URL button itself is ignored cleanly.
    await service.action(
      makeInteraction({ actionId: WRAPPED_OPEN_URL_ACTION_ID }),
    );
    expect(ephemerals).toHaveLength(2);

    // Second click within 24 hours: instant cached link, no new upload.
    now += WRAPPED_REGEN_MS - 1_000;
    await service.action(makeInteraction());
    expect(uploads).toHaveLength(1);
    expect(ephemerals).toHaveLength(3);
    expect(ephemerals[2]!.text).toContain(
      "https://wrapped.example.com/2026/AbCdEf123456",
    );

    // Click after 24 hours: regenerates and overwrites the SAME R2 key.
    now += 2_000;
    await service.action(makeInteraction());
    expect(uploads).toHaveLength(2);
    expect(uploads[1]!.key).toBe("2026/AbCdEf123456");
    expect(store.wrappedPage(ALICE, 2026)?.generatedAt).toBe(now);
    expect(ephemerals[3]!.text).toBe("Refreshing your 2026 HuddleFM Wrapped…");
    expect(ephemerals[4]!.text).toContain(
      "https://wrapped.example.com/2026/AbCdEf123456",
    );

    // User with no listening history gets a friendly notice and no upload.
    await service.action(makeInteraction({ userId: CAROL }));
    expect(uploads).toHaveLength(2);
    expect(ephemerals.at(-1)!.text).toContain(
      "don’t have enough 2026 huddle listening history",
    );

    // Excluded user is ignored.
    const countBefore = ephemerals.length;
    await service.action(makeInteraction({ userId: "UEXCLUDED1" }));
    expect(ephemerals.length).toBe(countBefore);

    // Forget removes the R2 object and DB record.
    await service.forget(ALICE);
    expect(deleted).toEqual(["2026/AbCdEf123456"]);
    expect(store.wrappedPage(ALICE, 2026)).toBeUndefined();
    store.db.close();
  } finally {
    rmSync(dir, { recursive: true, force: true });
  }
});

test("WrappedService aborts an in-flight upload if the user is forgotten mid-build", async () => {
  const dir = mkdtempSync(join(tmpdir(), "wrapped-forget-"));
  try {
    const { store, auditPath } = seedStoreAndAudit(dir);
    const gate = Promise.withResolvers<void>();
    const uploaded: string[] = [];
    const deleted: string[] = [];
    const service = new WrappedService({
      config: {
        year: 2026,
        publicUrl: "https://wrapped.example.com",
        endpoint: "https://account.r2.cloudflarestorage.com",
        bucket: "huddlefm-wrapped",
        accessKeyId: "k",
        secretAccessKey: "s",
      },
      store,
      audit: { flush: async () => {} },
      auditPath,
      slack: {
        async ephemeral() {},
        async dm() {
          return undefined;
        },
        async userProfile(id) {
          await gate.promise;
          return { id, name: "alice", realName: "Alice Liddell", tz: "UTC" };
        },
      },
      botUserId: () => BOT,
      storage: {
        async put(key) {
          uploaded.push(key);
        },
        async delete(key) {
          deleted.push(key);
        },
      },
      fetcher: async () => undefined,
      cacheDir: dir,
      slug: () => "Slug12345678",
    });

    const pending = service.action(makeInteraction());
    await service.forget(ALICE);
    gate.resolve();
    await pending;

    expect(uploaded).toEqual([]);
    expect(deleted).toEqual([]);
    expect(store.wrappedPage(ALICE, 2026)).toBeUndefined();
    store.db.close();
  } finally {
    rmSync(dir, { recursive: true, force: true });
  }
});

test("rejects disallowed image MIME types, handles invalid timezones, and hides excluded users", async () => {
  const images = new Images(async (url) =>
    url.includes("xss")
      ? {
          body: new Uint8Array([1, 2, 3]),
          type: "image/png)}</style><script>alert(1)</script>",
        }
      : url.includes("svg")
        ? { body: new Uint8Array([1, 2, 3]), type: "image/svg+xml" }
        : {
            body: new Uint8Array([1, 2, 3]),
            type: "image/png; charset=binary",
          },
  );
  expect(await images.remote("https://example.com/xss.png")).toBeUndefined();
  expect(await images.remote("https://example.com/icon.svg")).toBeUndefined();
  expect(await images.remote("https://example.com/ok.png")).toBeDefined();
  expect(images.css()).not.toContain("<script>");

  // Invalid timezone falls back to UTC without throwing.
  expect(zoned(Date.UTC(2026, 8, 1, 10, 0) / 1000, "Mars/Phobos").hour).toBe(
    10,
  );

  // Excluded users are omitted from buddies, topSkipper, dj, and longestHuddle.
  const src = sources();
  src.excludedUserIds = new Set([BOB]);
  const alice = new WrappedStats(src).forUser(ALICE);
  expect(alice.people.buddies).toEqual([]);
  expect(alice.people.dj).toBeUndefined();
  expect(alice.skippedYou.topSkipper).toBeUndefined();
  expect(alice.records.longestHuddle?.people).toEqual([]);
});

test("excludes paused time, outside-huddle denials, zero-play participants, repeat track_plays, and deleted history", () => {
  const src = sources();
  // Add a zero-play participant, an outside-huddle denial, and a pause during s2.
  src.db.run("insert into session_participants values ('s1', ?)", [CAROL]);
  const at = (minute: number) =>
    new Date(Date.UTC(2026, 8, 1, 10, minute)).toISOString();
  src.audit.push(
    parseAuditLine(
      JSON.stringify({
        time: at(2),
        event: "action.denied",
        actor: { id: CAROL, name: "carol" },
        sessionId: "s1",
        reason: "not in huddle",
      }),
    )!,
  );
  // Pause Glue in s2 from minute 22 to 25 (3 minutes paused out of 5).
  const s2StartIdx = src.audit.findIndex(
    (e) => e.sessionId === "s2" && e.event === "track.started",
  );
  src.audit.splice(
    s2StartIdx + 1,
    0,
    parseAuditLine(
      JSON.stringify({
        time: at(22),
        event: "playback.paused",
        actor: { id: ALICE, name: "alice" },
        sessionId: "s2",
      }),
    )!,
    parseAuditLine(
      JSON.stringify({
        time: at(25),
        event: "playback.resumed",
        actor: { id: ALICE, name: "alice" },
        sessionId: "s2",
      }),
    )!,
  );

  // s1 plays: Alice heard Glue (2m), Opal (5m), Atlas (4m); s2: Glue (2m playing, 3m paused) = 13m total.
  const stats = new WrappedStats(src);
  const alice = stats.forUser(ALICE);
  expect(alice.totals.minutes).toBe(13);
  // Carol had a track_plays-free zero-play session? Actually Carol is in s1 participants,
  // let's check with track_plays so Carol has 0 plays and doesn't inflate listeners.
  src.db.run("drop table track_plays");
  src.db.run(
    "create table track_plays (session_id text, user_id text, title text, artist text, played_at integer)",
  );
  // In s1, only Alice heard Glue; Carol heard nothing.
  src.db.run("insert into track_plays values ('s1', ?, 'Glue', 'Bicep', ?)", [
    ALICE,
    Date.UTC(2026, 8, 1, 10, 3),
  ]);
  const tracked = new WrappedStats(src);
  expect(tracked.forUser(ALICE).totals.listeners).toBe(1);
  expect(tracked.forUser(CAROL).totals.plays).toBe(0);

  // After a data.deleted(kind: "all") event, earlier listening is hidden from Wrapped.
  src.audit.push(
    parseAuditLine(
      JSON.stringify({
        time: at(30),
        event: "data.deleted",
        actor: { id: ALICE, name: "alice" },
        kind: "all",
      }),
    )!,
  );
  const afterDelete = new WrappedStats(src).forUser(ALICE);
  expect(afterDelete.totals.minutes).toBe(0);
  expect(afterDelete.totals.plays).toBe(0);
  expect(afterDelete.totals.huddles).toBe(0);
});

test("retains failed R2 deletions and retries them until they succeed", async () => {
  const dir = mkdtempSync(join(tmpdir(), "wrapped-retry-"));
  try {
    const { store, auditPath } = seedStoreAndAudit(dir);
    let failDelete = true;
    const deleted: string[] = [];
    const service = new WrappedService({
      config: {
        year: 2026,
        publicUrl: "https://wrapped.example.com",
        endpoint: "https://account.r2.cloudflarestorage.com",
        bucket: "huddlefm-wrapped",
        accessKeyId: "k",
        secretAccessKey: "s",
      },
      store,
      audit: { flush: async () => {} },
      auditPath,
      slack: {
        async ephemeral() {},
        async dm() {
          return undefined;
        },
        async userProfile(id) {
          return { id, name: "alice", realName: "Alice Liddell", tz: "UTC" };
        },
      },
      botUserId: () => BOT,
      storage: {
        async put() {},
        async delete(key) {
          if (failDelete) throw new Error("R2 down");
          deleted.push(key);
        },
      },
      fetcher: async () => undefined,
      cacheDir: dir,
      slug: () => "RetrySlug123",
    });

    await service.action(makeInteraction());
    await service.forget(ALICE);
    // User row is gone immediately, but the opaque R2 key stays queued for retry.
    expect(store.wrappedPage(ALICE, 2026)).toBeUndefined();
    expect(store.pendingWrappedDeletions()).toEqual(["2026/RetrySlug123"]);

    failDelete = false;
    await service.drainPending();
    expect(deleted).toEqual(["2026/RetrySlug123"]);
    expect(store.pendingWrappedDeletions()).toEqual([]);
    store.db.close();
  } finally {
    rmSync(dir, { recursive: true, force: true });
  }
});

test("captures PostHog events and supports case-insensitive wrapped DMs", async () => {
  expect(isWrappedDm("wrapped")).toBe(true);
  expect(isWrappedDm("  WRAPPED \n")).toBe(true);
  expect(isWrappedDm("Wrapped")).toBe(true);
  expect(isWrappedDm("get wrapped")).toBe(false);

  const dir = mkdtempSync(join(tmpdir(), "wrapped-analytics-"));
  try {
    const { store, auditPath } = seedStoreAndAudit(dir);
    let failPut = false;
    const dms: { userId: string; text: string; channelId?: string }[] = [];
    const captured: [string, unknown][] = [];
    const service = new WrappedService({
      config: {
        year: 2026,
        publicUrl: "https://wrapped.example.com",
        endpoint: "https://account.r2.cloudflarestorage.com",
        bucket: "huddlefm-wrapped",
        accessKeyId: "k",
        secretAccessKey: "s",
      },
      store,
      audit: { flush: async () => {} },
      auditPath,
      slack: {
        async ephemeral() {},
        async dm(userId, text, options) {
          dms.push({ userId, text, channelId: options?.channelId });
          return undefined;
        },
        async userProfile(id) {
          return { id, name: "alice", realName: "Alice Liddell", tz: "UTC" };
        },
      },
      botUserId: () => BOT,
      capture: (event, context) => {
        captured.push([event, context]);
      },
      storage: {
        async put() {
          if (failPut) throw new Error("R2 down");
        },
        async delete() {},
      },
      fetcher: async () => undefined,
      cacheDir: dir,
      slug: () => "DmSlug123456",
    });

    // DM request builds and replies via DM, capturing requested + generated.
    await service.requestFromDm(ALICE, "D123");
    expect(dms.map((m) => m.text)).toEqual([
      "Building your 2026 HuddleFM Wrapped…",
      "Your 2026 HuddleFM Wrapped is ready: https://wrapped.example.com/2026/DmSlug123456",
    ]);
    expect(dms[1]!.channelId).toBe("D123");
    expect(captured[0]).toEqual([
      "wrapped.requested",
      {
        distinctId: ALICE,
        properties: { year: 2026, source: "dm", outcome: "building" },
      },
    ]);
    expect(captured[1]).toEqual([
      "wrapped.generated",
      {
        distinctId: ALICE,
        properties: expect.objectContaining({
          year: 2026,
          source: "dm",
          refreshed: false,
        }),
      },
    ]);

    // Cached hit + opening the URL button capture cached + opened.
    await service.requestFromDm(ALICE, "D123");
    await service.action(
      makeInteraction({ actionId: WRAPPED_OPEN_URL_ACTION_ID, value: "2026" }),
    );
    expect(captured[2]).toEqual([
      "wrapped.requested",
      {
        distinctId: ALICE,
        properties: { year: 2026, source: "dm", outcome: "cached" },
      },
    ]);
    expect(captured[3]).toEqual([
      "wrapped.opened",
      { distinctId: ALICE, properties: { year: 2026 } },
    ]);

    // Upload failure captures wrapped.failed.
    failPut = true;
    await service.action(makeInteraction({ userId: BOB }));
    expect(captured.at(-1)).toEqual([
      "wrapped.failed",
      {
        distinctId: BOB,
        properties: { year: 2026, source: "player", refreshed: false },
      },
    ]);

    store.db.close();
  } finally {
    rmSync(dir, { recursive: true, force: true });
  }
});

test("uses member.joined and member.left intervals when present and falls back for older sessions", () => {
  const db = new Database(":memory:");
  db.run(
    "create table sessions (id text, creator_id text, created_at integer)",
  );
  db.run("create table session_participants (session_id text, user_id text)");
  db.run(
    "create table tracks (id text, requester_id text, title text, artist text, duration integer, automatic integer, live integer, artwork text, created_at integer)",
  );
  db.run(
    "create table track_plays (session_id text, user_id text, title text, artist text)",
  );

  const legacyStart = Date.UTC(2026, 2, 1, 10, 0);
  const modernStart = Date.UTC(2026, 11, 5, 10, 0);
  db.run("insert into sessions values ('legacy', ?, ?), ('modern', ?, ?)", [
    ALICE,
    legacyStart,
    ALICE,
    modernStart,
  ]);
  db.run("insert into session_participants values ('legacy', ?)", [ALICE]);
  db.run(
    `insert into tracks values
      ('t-old', ?, 'Old Song', 'Artist A', 300, 0, 0, null, ?),
      ('t-1', ?, 'Song One', 'Artist B', 300, 0, 0, null, ?),
      ('t-2', ?, 'Song Two', 'Artist C', 300, 0, 0, null, ?)`,
    [ALICE, legacyStart, ALICE, modernStart, ALICE, modernStart],
  );

  const at = (base: number, minutes: number) =>
    new Date(base + minutes * 60_000).toISOString();
  const actor = (id: string) => ({ id, name: id });

  // Legacy session: 60 minutes long, no member.joined/member.left events -> falls back to full session span + song plays.
  // Modern session: 120 minutes long (0..120m):
  // - Alice is present [0..60m] and [90..120m] (90m = 1.5h total, closed at session.ended).
  // - Carol is a silent lurker who only has member.joined at 2m and member.left at 12m (10m total).
  // - Song One plays 0..5m (paused 2..4m -> active [0..2m] and [4..5m], 180s total):
  //   Alice hears all 180s (3m); Carol hears [4..5m] = 60s (1m).
  // - Song Two plays 65..70m (300s): neither Alice nor Carol is present!
  const lines = [
    {
      time: at(legacyStart, 0),
      event: "session.started",
      actor: actor(ALICE),
      sessionId: "legacy",
    },
    {
      time: at(legacyStart, 1),
      event: "track.started",
      actor: actor("system"),
      sessionId: "legacy",
      trackId: "t-old",
      title: "Old Song",
      artist: "Artist A",
      requesterId: ALICE,
      origin: "manual",
    },
    {
      time: at(legacyStart, 6),
      event: "track.finished",
      actor: actor("system"),
      sessionId: "legacy",
      trackId: "t-old",
    },
    {
      time: at(legacyStart, 60),
      event: "session.ended",
      actor: actor("system"),
      sessionId: "legacy",
    },
    {
      time: at(modernStart, 0),
      event: "session.started",
      actor: actor(ALICE),
      sessionId: "modern",
    },
    {
      time: at(modernStart, 0),
      event: "member.joined",
      actor: actor(ALICE),
      sessionId: "modern",
      source: "audio",
    },
    {
      time: at(modernStart, 0),
      event: "track.started",
      actor: actor("system"),
      sessionId: "modern",
      trackId: "t-1",
      title: "Song One",
      artist: "Artist B",
      requesterId: ALICE,
      origin: "manual",
    },
    {
      time: at(modernStart, 2),
      event: "playback.paused",
      actor: actor(ALICE),
      sessionId: "modern",
    },
    {
      time: at(modernStart, 2),
      event: "member.joined",
      actor: actor(CAROL),
      sessionId: "modern",
      source: "audio",
    },
    {
      time: at(modernStart, 4),
      event: "playback.resumed",
      actor: actor(ALICE),
      sessionId: "modern",
    },
    {
      time: at(modernStart, 5),
      event: "track.finished",
      actor: actor("system"),
      sessionId: "modern",
      trackId: "t-1",
    },
    {
      time: at(modernStart, 12),
      event: "member.left",
      actor: actor(CAROL),
      sessionId: "modern",
      source: "audio",
    },
    {
      time: at(modernStart, 60),
      event: "member.left",
      actor: actor(ALICE),
      sessionId: "modern",
      source: "audio",
    },
    {
      time: at(modernStart, 65),
      event: "track.started",
      actor: actor("system"),
      sessionId: "modern",
      trackId: "t-2",
      title: "Song Two",
      artist: "Artist C",
      requesterId: ALICE,
      origin: "manual",
    },
    {
      time: at(modernStart, 70),
      event: "track.finished",
      actor: actor("system"),
      sessionId: "modern",
      trackId: "t-2",
    },
    {
      time: at(modernStart, 90),
      event: "member.joined",
      actor: actor(ALICE),
      sessionId: "modern",
      source: "audio",
    },
    {
      time: at(modernStart, 120),
      event: "session.ended",
      actor: actor("system"),
      sessionId: "modern",
    },
  ];

  const stats = new WrappedStats({
    db,
    audit: parseAuditLog(lines.map((line) => JSON.stringify(line)).join("\n")),
    botUserId: BOT,
    year: 2026,
  });

  const alice = stats.forUser(ALICE)!;
  // Legacy fallback (1.0h) + modern real intervals (1.5h) = 2.5h, not 1.0 + 2.0 = 3.0h.
  expect(alice.totals.huddleHours).toBe(2.5);
  // Longest huddle uses Alice's real 90m (5400s) in modern, not the full 120m (7200s),
  // and counts only the 1 song she actually heard in that session.
  expect(alice.records.longestHuddle?.seconds).toBe(5400);
  expect(alice.records.longestHuddle?.songs).toBe(1);
  // Alice heard Old Song (5m) + Song One (3m) = 8m; Song Two (while absent) is excluded.
  expect(alice.totals.plays).toBe(2);
  expect(alice.totals.minutes).toBe(8);

  // Silent lurker Carol is discovered from member.joined/member.left alone.
  const carol = stats.forUser(CAROL)!;
  expect(carol.totals.huddles).toBe(1);
  // 10m = 0.1667h -> rounds to 0.2h.
  expect(carol.totals.huddleHours).toBe(0.2);
  expect(carol.records.longestHuddle?.seconds).toBe(600);
  expect(carol.records.longestHuddle?.songs).toBe(1);
  // Carol joined while Song One was paused (2..4m) and heard only the unpaused 4..5m (1m).
  expect(carol.totals.plays).toBe(1);
  expect(carol.totals.minutes).toBe(1);

  db.close();
});

test("presence intervals handle suspends, orphan leaves, capped tracks, deletions, and year boundaries", () => {
  const db = new Database(":memory:");
  db.run(
    "create table sessions (id text, creator_id text, created_at integer)",
  );
  db.run("create table session_participants (session_id text, user_id text)");
  db.run(
    "create table tracks (id text, requester_id text, title text, artist text, duration integer, automatic integer, live integer, artwork text, created_at integer)",
  );
  db.run(
    "create table track_plays (session_id text, user_id text, title text, artist text)",
  );

  const s1Start = Date.UTC(2026, 5, 1, 10, 0); // auto_rejoin + orphan leave + capped unclosed track + zero-presence user
  const s2Start = Date.UTC(2026, 5, 2, 10, 0); // detached restart keeps presence open across suspend/resume
  const s3Start = Date.UTC(2025, 11, 31, 23, 30); // crosses midnight into 2026

  db.run(
    "insert into sessions values ('s1', ?, ?), ('s2', ?, ?), ('s3', ?, ?)",
    [ALICE, s1Start, ALICE, s2Start, ALICE, s3Start],
  );
  // BOB is in session_participants for s1, but never connects audio.
  db.run("insert into session_participants values ('s1', ?)", [BOB]);
  db.run(
    `insert into tracks values
      ('t-cap', ?, 'Short Song', 'Artist A', 180, 0, 0, null, ?),
      ('t-ny', ?, 'New Year Track', 'Artist B', 240, 0, 0, null, ?)`,
    [ALICE, s1Start, ALICE, Date.UTC(2026, 0, 1, 0, 5)],
  );

  const at = (base: number, minutes: number) =>
    new Date(base + minutes * 60_000).toISOString();
  const actor = (id: string) => ({ id, name: id });

  const lines = [
    // s1: Alice joins 0m, auto_rejoin suspend at 10m (closes Alice & Carol).
    // On resume at 12m, only Alice rejoins (Carol left during outage).
    // Duplicate orphan member.left for Carol at 40m must NOT stretch back to 0m.
    // Unclosed Short Song (duration 180s -> capped 185s) starts at 12m; Carol rejoins at 50m..60m and must NOT hear it.
    {
      time: at(s1Start, 0),
      event: "session.started",
      actor: actor(ALICE),
      sessionId: "s1",
    },
    {
      time: at(s1Start, 0),
      event: "member.joined",
      actor: actor(ALICE),
      sessionId: "s1",
      source: "audio",
    },
    {
      time: at(s1Start, 0),
      event: "member.joined",
      actor: actor(CAROL),
      sessionId: "s1",
      source: "audio",
    },
    {
      time: at(s1Start, 10),
      event: "session.suspended",
      actor: actor("system"),
      sessionId: "s1",
      reason: "auto_rejoin",
      detach: false,
    },
    {
      time: at(s1Start, 12),
      event: "session.resumed",
      actor: actor("system"),
      sessionId: "s1",
    },
    {
      time: at(s1Start, 12),
      event: "member.joined",
      actor: actor(ALICE),
      sessionId: "s1",
      source: "audio",
    },
    {
      time: at(s1Start, 12),
      event: "track.started",
      actor: actor("system"),
      sessionId: "s1",
      trackId: "t-cap",
      title: "Short Song",
      artist: "Artist A",
      requesterId: ALICE,
      origin: "manual",
    },
    {
      time: at(s1Start, 40),
      event: "member.left",
      actor: actor(CAROL),
      sessionId: "s1",
      source: "audio",
    },
    {
      time: at(s1Start, 50),
      event: "member.joined",
      actor: actor(CAROL),
      sessionId: "s1",
      source: "audio",
    },
    {
      time: at(s1Start, 60),
      event: "session.ended",
      actor: actor("system"),
      sessionId: "s1",
    },

    // s2: detached restart keeps Alice's interval open across suspend/resume (0..30m = 30m).
    {
      time: at(s2Start, 0),
      event: "session.started",
      actor: actor(ALICE),
      sessionId: "s2",
    },
    {
      time: at(s2Start, 0),
      event: "member.joined",
      actor: actor(ALICE),
      sessionId: "s2",
      source: "audio",
    },
    {
      time: at(s2Start, 10),
      event: "session.suspended",
      actor: actor("system"),
      sessionId: "s2",
      reason: "restart",
      detach: true,
    },
    {
      time: at(s2Start, 11),
      event: "session.resumed",
      actor: actor("system"),
      sessionId: "s2",
    },
    {
      time: at(s2Start, 30),
      event: "session.ended",
      actor: actor("system"),
      sessionId: "s2",
    },

    // s3: started Dec 31 23:30 with Alice joining before midnight; plays a song 00:05..00:09 Jan 1 and ends 00:30 Jan 1.
    {
      time: at(s3Start, 0),
      event: "session.started",
      actor: actor(ALICE),
      sessionId: "s3",
    },
    {
      time: at(s3Start, 0),
      event: "member.joined",
      actor: actor(ALICE),
      sessionId: "s3",
      source: "audio",
    },
    {
      time: at(s3Start, 35),
      event: "track.started",
      actor: actor("system"),
      sessionId: "s3",
      trackId: "t-ny",
      title: "New Year Track",
      artist: "Artist B",
      requesterId: ALICE,
      origin: "manual",
    },
    {
      time: at(s3Start, 39),
      event: "track.finished",
      actor: actor("system"),
      sessionId: "s3",
      trackId: "t-ny",
    },
    {
      time: at(s3Start, 60),
      event: "session.ended",
      actor: actor("system"),
      sessionId: "s3",
    },
  ];

  const stats = new WrappedStats({
    db,
    audit: parseAuditLog(lines.map((line) => JSON.stringify(line)).join("\n")),
    botUserId: BOT,
    year: 2026,
  });

  // Carol: [0..10m] before auto_rejoin + [50..60m] = 20m (1200s); orphan leave at 40m ignored.
  // Carol did NOT hear t-cap (capped at 12..15:05m, before she rejoined at 50m).
  const carol = stats.forUser(CAROL)!;
  expect(carol.totals.huddles).toBe(1);
  expect(carol.totals.huddleHours).toBe(0.3);
  expect(carol.totals.plays).toBe(0);

  // Bob never connected audio in s1 -> excluded from huddles, listeners, and Alice's buddies.
  expect(stats.listeners()).not.toContain(BOB);
  expect(stats.forUser(BOB).totals.huddles).toBe(0);
  expect(stats.forUser(BOB).totals.huddleHours).toBe(0);

  // Alice: s1 (10m + 48m = 58m) + s2 (30m across detached restart) + s3 (00:05..00:30 = 25m in 2026) = 113m = 1.9h.
  const alice = stats.forUser(ALICE)!;
  expect(alice.totals.huddles).toBe(3);
  expect(alice.totals.huddleHours).toBe(1.9);
  expect(alice.people.buddies.map((b) => b.id)).toEqual([CAROL]);
  // Alice heard both Short Song (185s) and New Year Track (240s) across the midnight boundary.
  expect(alice.totals.plays).toBe(2);

  db.close();
});

test("fetches pictures only through the public network proxy", async () => {
  const dir = mkdtempSync(join(tmpdir(), "wrapped-proxy-"));
  // Stands in for the public network proxy, which gets the whole URL.
  const proxied: string[] = [];
  const server = Bun.serve({
    port: 0,
    hostname: "127.0.0.1",
    fetch(request) {
      proxied.push(request.url);
      return request.url.endsWith("/moved.png")
        ? Response.redirect("http://127.0.0.1/secret.png", 302)
        : new Response(new Uint8Array([1, 2, 3]), {
            headers: { "content-type": "image/png" },
          });
    },
  });
  try {
    let proxy: string | undefined;
    const fetcher = cachedFetcher(dir, () => proxy);
    // An address, so nothing here waits on DNS.
    const art = "http://93.184.216.34/art.png";
    // Without a proxy nothing is fetched, and that is not kept as a failure.
    expect(await fetcher(art)).toBeUndefined();
    expect(proxied).toEqual([]);

    proxy = server.url.href;
    const download = await fetcher(art);
    expect(download?.type).toBe("image/png");
    expect([...(download?.body ?? [])]).toEqual([1, 2, 3]);
    expect(proxied).toEqual([art]);

    // A redirect into the host's network is refused before it is followed.
    expect(await fetcher("http://93.184.216.34/moved.png")).toBeUndefined();
    expect(proxied).toEqual([art, "http://93.184.216.34/moved.png"]);

    // What was downloaded is served from disk, proxy or not.
    proxy = undefined;
    expect((await fetcher(art))?.type).toBe("image/png");
    expect(proxied).toHaveLength(2);
  } finally {
    server.stop(true);
    rmSync(dir, { recursive: true, force: true });
  }
});
