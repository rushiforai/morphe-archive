import { expect, test } from "bun:test";
import {
  parseIds,
  parseLimits,
  parseRolePermissions,
  parseVideoLimits,
  parseWholeNumber,
  parseWrappedConfig,
} from "./config.ts";

test("parses comma and whitespace separated IDs", () => {
  expect([...parseIds("C123,C456 C789\nC123")]).toEqual([
    "C123",
    "C456",
    "C789",
  ]);
});

test("falls back when a count is unset, fractional, or too small", () => {
  expect(parseWholeNumber(undefined, 2, 1)).toBe(2);
  expect(parseWholeNumber(" ", 2, 1)).toBe(2);
  expect(parseWholeNumber("4", 2, 1)).toBe(4);
  expect(parseWholeNumber("0", 2, 1)).toBe(2);
  expect(parseWholeNumber("0", 30)).toBe(0);
  expect(parseWholeNumber("1.5", 2, 1)).toBe(2);
  expect(parseWholeNumber("lots", 2, 1)).toBe(2);
});

test("an offset may be negative, within its bounds", () => {
  expect(parseWholeNumber("-250", 0, -10_000)).toBe(-250);
  expect(parseWholeNumber("300", 0, -10_000)).toBe(300);
  expect(parseWholeNumber("-20000", 0, -10_000)).toBe(0);
  expect(parseWholeNumber("150000", 0, -10_000, 10_000)).toBe(0);
});

test("a mistyped port, limit, timer or volume keeps its default with a warning", () => {
  const defaults = {
    port: 3_210,
    queueLimit: 50,
    durationSeconds: 1_200,
    downloadBytes: 100_000_000,
    initialVolume: 0.35,
    aloneMs: 120_000,
    idleMs: 600_000,
    pausedMs: 600_000,
  };
  expect(parseLimits({})).toEqual({ ...defaults, warnings: [] });
  // Set but empty, as a Compose file passes an unset variable.
  expect(
    parseLimits({ PORT: "", IDLE_TIMEOUT_MS: " ", INITIAL_VOLUME: "" }),
  ).toEqual({ ...defaults, warnings: [] });
  expect(
    parseLimits({ PORT: "8080", QUEUE_LIMIT: "5", PAUSED_TIMEOUT_MS: "1000" }),
  ).toMatchObject({
    port: 8_080,
    queueLimit: 5,
    pausedMs: 1_000,
    warnings: [],
  });
  const mistyped = parseLimits({
    PORT: "0",
    QUEUE_LIMIT: "abc",
    TRACK_DURATION_LIMIT_SECONDS: "0",
    TRACK_DOWNLOAD_LIMIT_BYTES: "100MB",
    INITIAL_VOLUME: "35",
    ALONE_TIMEOUT_MS: "0",
    IDLE_TIMEOUT_MS: "10m",
    // Past what a timer can hold, which would fire at once.
    PAUSED_TIMEOUT_MS: "999999999999",
  });
  expect(mistyped).toMatchObject(defaults);
  expect(mistyped.warnings).toEqual([
    "PORT must be a whole number from 1 to 65535; using 3210 instead",
    "QUEUE_LIMIT must be a whole number of at least 1; using 50 instead",
    "TRACK_DURATION_LIMIT_SECONDS must be a whole number of at least 1; using 1200 instead",
    "TRACK_DOWNLOAD_LIMIT_BYTES must be a whole number of at least 1; using 100000000 instead",
    "INITIAL_VOLUME must be a fraction from 0 to 1; using 0.35 instead",
    "ALONE_TIMEOUT_MS must be a whole number from 1000 to 2147483647; using 120000 instead",
    "IDLE_TIMEOUT_MS must be a whole number from 1000 to 2147483647; using 600000 instead",
    "PAUSED_TIMEOUT_MS must be a whole number from 1000 to 2147483647; using 600000 instead",
  ]);
  expect(parseLimits({ INITIAL_VOLUME: "loud" }).initialVolume).toBe(0.35);
  expect(parseLimits({ INITIAL_VOLUME: "0" }).initialVolume).toBe(0);
});

test("channel managers and workspace admins can end sessions by default", () => {
  expect(parseRolePermissions({})).toEqual({
    channelManagers: "end",
    workspaceAdmins: "end",
    warnings: [],
  });
  expect(
    parseRolePermissions({
      CHANNEL_MANAGER_PERMISSIONS: " Host ",
      WORKSPACE_ADMIN_PERMISSIONS: "none",
    }),
  ).toEqual({ channelManagers: "host", workspaceAdmins: "none", warnings: [] });
});

test("a mistyped role permission falls back to end with a warning", () => {
  const parsed = parseRolePermissions({
    CHANNEL_MANAGER_PERMISSIONS: "hots",
    WORKSPACE_ADMIN_PERMISSIONS: "all",
  });
  expect(parsed.channelManagers).toBe("end");
  expect(parsed.workspaceAdmins).toBe("end");
  expect(parsed.warnings).toEqual([
    "CHANNEL_MANAGER_PERMISSIONS must be none, end, or host; using end instead",
    "WORKSPACE_ADMIN_PERMISSIONS must be none, end, or host; using end instead",
  ]);
});

test("WORKSPACE_ADMINS_AS_MANAGERS still grants host until replaced", () => {
  expect(
    parseRolePermissions({ WORKSPACE_ADMINS_AS_MANAGERS: "true" }),
  ).toEqual({
    channelManagers: "end",
    workspaceAdmins: "host",
    warnings: [
      "WORKSPACE_ADMINS_AS_MANAGERS is deprecated; use WORKSPACE_ADMIN_PERMISSIONS instead",
    ],
  });
  expect(
    parseRolePermissions({ WORKSPACE_ADMINS_AS_MANAGERS: "false" })
      .workspaceAdmins,
  ).toBe("end");
  const replaced = parseRolePermissions({
    WORKSPACE_ADMINS_AS_MANAGERS: "true",
    WORKSPACE_ADMIN_PERMISSIONS: "nope",
  });
  expect(replaced.workspaceAdmins).toBe("end");
  expect(replaced.warnings).toContain(
    "WORKSPACE_ADMINS_AS_MANAGERS is ignored because WORKSPACE_ADMIN_PERMISSIONS is set",
  );
});

test("video limits default to an hour at 720p30 and keep their bounds", () => {
  expect(parseVideoLimits({})).toEqual({
    durationSeconds: 3_600,
    downloadBytes: 1_500_000_000,
    maxHeight: 720,
    maxFps: 30,
    sessionLimit: 2,
    cacheBytes: 5_000_000_000,
  });
  expect(
    parseVideoLimits({
      VIDEO_DURATION_LIMIT_SECONDS: "7200",
      VIDEO_DOWNLOAD_LIMIT_BYTES: "2000000000",
      VIDEO_MAX_HEIGHT: "1080",
      VIDEO_MAX_FPS: "24",
      VIDEO_SESSION_LIMIT: "0",
      VIDEO_CACHE_LIMIT_BYTES: "0",
    }),
  ).toEqual({
    durationSeconds: 7_200,
    downloadBytes: 2_000_000_000,
    maxHeight: 1_080,
    maxFps: 24,
    sessionLimit: 0,
    cacheBytes: 0,
  });
  // Out of range: the default.
  expect(
    parseVideoLimits({ VIDEO_MAX_HEIGHT: "4320", VIDEO_MAX_FPS: "60" }),
  ).toMatchObject({ maxHeight: 720, maxFps: 30 });
});

test("wrapped is off unless WRAPPED=true and requires public URL and R2 settings", () => {
  expect(parseWrappedConfig({})).toBeUndefined();
  expect(parseWrappedConfig({ WRAPPED: "false" })).toBeUndefined();
  expect(() => parseWrappedConfig({ WRAPPED: "true" })).toThrow(
    "Missing WRAPPED_PUBLIC_URL",
  );
  const valid = {
    WRAPPED: "true",
    WRAPPED_PUBLIC_URL: "https://wrapped.example.com///",
    WRAPPED_R2_ENDPOINT: "https://account.r2.cloudflarestorage.com/",
    WRAPPED_R2_BUCKET: "huddlefm-wrapped",
    WRAPPED_R2_ACCESS_KEY_ID: "key-id",
    WRAPPED_R2_SECRET_ACCESS_KEY: "secret-key",
  };
  expect(parseWrappedConfig(valid, new Date(Date.UTC(2026, 11, 3)))).toEqual({
    year: 2026,
    publicUrl: "https://wrapped.example.com",
    endpoint: "https://account.r2.cloudflarestorage.com",
    bucket: "huddlefm-wrapped",
    accessKeyId: "key-id",
    secretAccessKey: "secret-key",
  });
  expect(parseWrappedConfig({ ...valid, WRAPPED_YEAR: "2025" })).toMatchObject({
    year: 2025,
  });
  expect(() =>
    parseWrappedConfig({ ...valid, WRAPPED_PUBLIC_URL: "not-a-url" }),
  ).toThrow("WRAPPED_PUBLIC_URL must be an http or https URL");
  expect(() =>
    parseWrappedConfig({
      ...valid,
      WRAPPED_PUBLIC_URL: "https://wrapped.example.com?foo=1",
    }),
  ).toThrow("WRAPPED_PUBLIC_URL must not include a query or fragment");
  expect(() =>
    parseWrappedConfig({
      ...valid,
      WRAPPED_PUBLIC_URL: "https://wrapped.example.com#top",
    }),
  ).toThrow("WRAPPED_PUBLIC_URL must not include a query or fragment");
  expect(() =>
    parseWrappedConfig({ ...valid, WRAPPED_R2_BUCKET: "   " }),
  ).toThrow("Missing WRAPPED_R2_BUCKET");
});
