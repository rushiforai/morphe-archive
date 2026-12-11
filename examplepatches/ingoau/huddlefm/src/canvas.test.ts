import { expect, test } from "bun:test";
import {
  canvasBody,
  canvasMarkdown,
  canvasSections,
  canvasStamped,
  parseCanvasSections,
  publicTopChannels,
} from "./canvas.ts";

test("formats canvas stats as Slack canvas markdown", () => {
  const markdown = canvasMarkdown(
    {
      sessions: {
        count: 2,
        listened: 480,
        watched: 90,
        longest: 360,
        active: 1,
      },
      tracks: { count: 3, uniqueTracks: 2, artists: 2, autoplay: 1 },
      videos: { count: 2 },
      topArtists: [{ artist: "Artist", count: 2 }],
      topTracks: [{ title: "Song", artist: "Artist", count: 2 }],
      topVideos: [{ title: "Clip", channel: "Channel", count: 2 }],
      topVideoChannels: [{ channel: "Channel", count: 2 }],
      topChannels: [{ channelId: "C123", count: 3 }],
    },
    [{ label: "Next", count: 4 }],
    { updatedAt: 0 },
  );
  expect(markdown).toContain(
    "| Average listening per session | 4m 0s |\n| Longest session | 6m 0s |",
  );
  expect(markdown).not.toContain("requesters");
  expect(markdown).toContain("| Active sessions | 1 |");
  expect(markdown).toContain("| Unique tracks | 2 |");
  expect(markdown).toContain("| Average songs per session | 1.5 |");
  expect(markdown).toContain("| Next | 4 |");
  expect(markdown).toContain("1. ![](#C123) — 3 songs");
  expect(markdown).toContain(
    "| Time listened | 8m 0s |\n| Time watched | 1m 30s |",
  );
  expect(markdown).toContain("| Songs played | 3 |\n| Videos played | 2 |");
  expect(markdown).toContain("## Top videos\n1. **Clip** — Channel · 2 plays");
  expect(markdown).toContain(
    "## Top YouTube channels\n1. **Channel** — 2 videos",
  );
  expect(markdown).not.toContain("# HuddleFM stats");
  expect(markdown).not.toContain("## Integrations");
});

const stats = {
  sessions: { count: 0, listened: 0, watched: 0, longest: 0, active: 0 },
  tracks: { count: 0, uniqueTracks: 0, artists: 0, autoplay: 0 },
  videos: { count: 0 },
  topArtists: [],
  topTracks: [{ title: "Song", artist: "Artist", count: 1 }],
  topVideos: [],
  topVideoChannels: [],
  topChannels: [],
};

test("lists integrations by name and ID without mentioning them", () => {
  const markdown = canvasMarkdown(stats, [], {
    integrations: [
      { id: "U123", name: "Deploy Bot" },
      { id: "U456", name: "U456" },
    ],
    updatedAt: 0,
  });
  expect(markdown).toContain(
    "## Integrations\n- **Deploy Bot** · `U123`\n- `U456`\n\n_Updated",
  );
  expect(markdown).not.toContain("@U123");
});

test("renders only the chosen sections in the chosen order", () => {
  const markdown = canvasMarkdown(stats, [], {
    integrations: [{ id: "U123", name: "Deploy Bot" }],
    sections: ["integrations", "top-tracks"],
    updatedAt: 0,
  });
  expect(markdown).toBe(
    [
      "## Integrations",
      "- **Deploy Bot** · `U123`",
      "",
      "## Top tracks",
      "1. **Song** — Artist · 1 play",
      "",
      "_Updated 1970-01-01T00:00:00.000Z_",
    ].join("\n"),
  );
});

test("the canvas body leaves out when it was updated, so it compares by content", () => {
  const options = {
    integrations: [{ id: "U123", name: "Deploy Bot" }],
    sections: ["integrations", "top-tracks"] as const,
  };
  const body = canvasBody(stats, [], options);
  expect(body).not.toContain("_Updated");
  expect(body).toBe(
    [
      "## Integrations",
      "- **Deploy Bot** · `U123`",
      "",
      "## Top tracks",
      "1. **Song** — Artist · 1 play",
      "",
    ].join("\n"),
  );
  // The same stats a moment later give the same body.
  expect(canvasBody(stats, [], options)).toBe(body);
  const updatedAt = Date.UTC(2026, 0, 2, 3, 4, 5);
  expect(canvasMarkdown(stats, [], { ...options, updatedAt })).toBe(
    canvasStamped(body, updatedAt),
  );
  expect(canvasStamped(body, updatedAt)).toBe(
    `${body}\n_Updated 2026-01-02T03:04:05.000Z_`,
  );
});

test("parses canvas sections", () => {
  expect(parseCanvasSections()).toEqual([...canvasSections]);
  expect(parseCanvasSections(" , ")).toEqual([...canvasSections]);
  expect(parseCanvasSections("Top Songs, summary,top_tracks")).toEqual([
    "top-tracks",
    "summary",
  ]);
  expect(() => parseCanvasSections("constructor")).toThrow();
  expect(() => parseCanvasSections("summary,lyrics")).toThrow(
    'Unknown CANVAS_SECTIONS entry "lyrics"',
  );
});

test("lists active sessions with what each is playing", () => {
  const markdown = canvasMarkdown(stats, [], {
    active: [
      {
        channelId: "C123",
        listeners: 2,
        state: "playing",
        track: { title: "Song (Live)", artist: "Artist" },
      },
      {
        channelId: "C456",
        listeners: 1,
        state: "paused",
        track: { title: "Tune", artist: "Band" },
      },
      { channelId: "C789", listeners: 1, state: "ready" },
      { private: true, listeners: 3 },
    ],
    sections: ["active-sessions"],
    updatedAt: 0,
  });
  expect(markdown).toBe(
    [
      "## Active sessions",
      "- ![](#C123) · 2 listeners · Playing **Song \\(Live\\)** — Artist",
      "- ![](#C456) · 1 listener · Paused **Tune** — Band",
      "- ![](#C789) · 1 listener · Nothing playing",
      "- A private huddle · 3 listeners",
      "",
      "_Updated 1970-01-01T00:00:00.000Z_",
    ].join("\n"),
  );
});

test("says when no sessions are active", () => {
  const markdown = canvasMarkdown(stats, [], {
    sections: ["active-sessions"],
    updatedAt: 0,
  });
  expect(markdown).toContain("## Active sessions\nNo huddles right now.");
});

test("accepts active and now playing as section aliases", () => {
  expect(parseCanvasSections("active, now playing")).toEqual([
    "active-sessions",
  ]);
});

test("keeps track names on one line and free of strikethrough", () => {
  const markdown = canvasMarkdown(
    {
      ...stats,
      topTracks: [{ title: "Line one\n- ~~two~~", artist: "Artist", count: 1 }],
    },
    [],
    { sections: ["top-tracks"], updatedAt: 0 },
  );
  expect(markdown).toContain("1. **Line one - \\~\\~two\\~\\~** — Artist");
});

test("most active channels never names a private channel or DM", async () => {
  const channels = [
    { channelId: "D1", count: 9 },
    { channelId: "C1", count: 8 },
    { channelId: "G1", count: 7 },
    { channelId: "C2", count: 6 },
    { channelId: "C3", count: 5 },
  ];
  const asked: string[] = [];
  const listed = await publicTopChannels(
    channels,
    async (channelId) => {
      asked.push(channelId);
      return channelId.startsWith("C");
    },
    2,
  );
  // The list fills from further down the ranking, and stops once full.
  expect(listed).toEqual([
    { channelId: "C1", count: 8 },
    { channelId: "C2", count: 6 },
  ]);
  expect(asked).toEqual(["D1", "C1", "G1", "C2"]);
});
