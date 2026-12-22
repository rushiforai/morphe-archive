import { expect, test } from "bun:test";
import {
  manifestVersion,
  parseSavedSlackApp,
  sessionCall,
  setUpSlackApp,
  slackAppManifest,
  slackAppTokens,
  SlackAppSetupError,
  type SavedSlackApp,
  type SlackResponse,
} from "./slack-setup.ts";
import { Store } from "./store.ts";

type Handler = (
  fields: Record<string, string | Blob>,
  token?: string,
) => SlackResponse;

// A Slack that answers each method with its handler, recording every call.
function fakeSlack(overrides: Record<string, Handler> = {}) {
  const calls: { method: string; fields: Record<string, string | Blob> }[] = [];
  let apps = 0;
  let installs = 0;
  const handlers: Record<string, Handler> = {
    "auth.test": (_fields, token) =>
      token === "xoxp-dead"
        ? { ok: false, error: "token_revoked" }
        : { ok: true, user_id: "U1", team_id: "T1" },
    "apps.connections.open": (_fields, token) =>
      token === "xapp-dead"
        ? { ok: false, error: "invalid_auth" }
        : { ok: true, url: "wss://example" },
    "apps.manifest.create": () => ({ ok: true, app_id: `A${++apps}` }),
    "apps.manifest.update": () => ({ ok: true, permissions_updated: false }),
    "apps.icon.set": () => ({ ok: true }),
    "apps.developerInstall": () => ({
      ok: true,
      api_access_tokens: {
        user: `xoxp-${++installs}`,
        app_level: `xapp-${installs}`,
      },
    }),
    ...overrides,
  };
  return {
    calls,
    methods: () => calls.map((call) => call.method),
    call: async (
      method: string,
      fields: Record<string, string | Blob> = {},
      token?: string,
    ) => {
      calls.push({ method, fields });
      const handler = handlers[method];
      if (!handler) throw new Error(`unexpected ${method}`);
      return handler(fields, token);
    },
  };
}

function memoryStore(app?: SavedSlackApp) {
  let saved: unknown = app;
  return {
    slackApp: () => saved,
    setSlackApp: (value: SavedSlackApp | undefined) => {
      saved = value && structuredClone(value);
    },
    get saved() {
      return parseSavedSlackApp(saved);
    },
  };
}

function setUp(
  slack: ReturnType<typeof fakeSlack>,
  store: ReturnType<typeof memoryStore>,
  manifest: object = slackAppManifest,
) {
  let clock = 0;
  return setUpSlackApp({
    call: slack.call,
    store,
    manifest,
    icon: async () => new Blob(["png"], { type: "image/png" }),
    now: () => clock,
    sleep: async (ms) => {
      clock += ms;
    },
    pollMs: 5_000,
    approvalWaitMs: 20_000,
  });
}

const version = manifestVersion();

const installed: SavedSlackApp = {
  appId: "A9",
  teamId: "T1",
  userId: "U1",
  manifest: version,
  installedManifest: version,
  userToken: "xoxp-saved",
  appToken: "xapp-saved",
  iconSet: true,
};

test("the manifest has user scopes, Socket Mode and interactivity only", () => {
  expect(slackAppManifest).toEqual({
    display_information: { name: "HuddleFM" },
    oauth_config: {
      scopes: {
        user: [
          "chat:write",
          "canvases:write",
          "users:read",
          "im:write",
          "channels:read",
          "groups:read",
          "im:read",
          "mpim:read",
        ],
      },
    },
    settings: {
      interactivity: { is_enabled: true },
      socket_mode_enabled: true,
    },
  });
});

test("creates, decorates and installs an app on first start", async () => {
  const slack = fakeSlack();
  const store = memoryStore();
  expect(await setUp(slack, store)).toEqual({ xoxp: "xoxp-1", xapp: "xapp-1" });
  expect(slack.methods()).toEqual([
    "auth.test",
    "apps.manifest.create",
    "apps.icon.set",
    "apps.developerInstall",
  ]);
  expect(JSON.parse(String(slack.calls[1]!.fields.manifest))).toEqual(
    slackAppManifest,
  );
  expect(slack.calls[2]!.fields.app_id).toBe("A1");
  expect(slack.calls[2]!.fields.file).toBeInstanceOf(Blob);
  expect(store.saved).toEqual({
    appId: "A1",
    teamId: "T1",
    userId: "U1",
    manifest: version,
    installedManifest: version,
    userToken: "xoxp-1",
    appToken: "xapp-1",
    approvalRequested: undefined,
    iconSet: true,
  });
});

test("reuses a saved app whose tokens still work", async () => {
  const slack = fakeSlack();
  const store = memoryStore(installed);
  expect(await setUp(slack, store)).toEqual({
    xoxp: "xoxp-saved",
    xapp: "xapp-saved",
  });
  expect(slack.methods()).toEqual([
    "auth.test",
    "auth.test",
    "apps.connections.open",
  ]);
});

test("installs again when the saved user token was revoked", async () => {
  const slack = fakeSlack();
  const store = memoryStore({ ...installed, userToken: "xoxp-dead" });
  expect(await setUp(slack, store)).toEqual({ xoxp: "xoxp-1", xapp: "xapp-1" });
  expect(slack.methods()).toContain("apps.developerInstall");
  expect(store.saved?.userToken).toBe("xoxp-1");
});

test("a manifest change without new permissions keeps the tokens", async () => {
  const slack = fakeSlack();
  const store = memoryStore({
    ...installed,
    manifest: "old",
    installedManifest: "old",
  });
  expect(await setUp(slack, store)).toEqual({
    xoxp: "xoxp-saved",
    xapp: "xapp-saved",
  });
  expect(slack.methods()).toEqual([
    "auth.test",
    "apps.manifest.update",
    "auth.test",
    "apps.connections.open",
  ]);
  expect(store.saved?.manifest).toBe(version);
  expect(store.saved?.installedManifest).toBe(version);
});

test("new permissions are installed for fresh tokens", async () => {
  const slack = fakeSlack({
    "apps.manifest.update": () => ({ ok: true, permissions_updated: true }),
  });
  const store = memoryStore({
    ...installed,
    manifest: "old",
    installedManifest: "old",
  });
  expect(await setUp(slack, store)).toEqual({ xoxp: "xoxp-1", xapp: "xapp-1" });
  expect(slack.methods()).toEqual([
    "auth.test",
    "apps.manifest.update",
    "auth.test",
    "apps.connections.open",
    "apps.developerInstall",
  ]);
  expect(store.saved?.installedManifest).toBe(version);
});

test("makes a new app when the saved one was deleted", async () => {
  const slack = fakeSlack({
    "apps.manifest.update": () => ({ ok: false, error: "app_not_found" }),
  });
  const store = memoryStore({ ...installed, manifest: "old" });
  expect(await setUp(slack, store)).toEqual({ xoxp: "xoxp-1", xapp: "xapp-1" });
  expect(store.saved?.appId).toBe("A1");
});

test("makes a new app when the install finds the app gone", async () => {
  let first = true;
  const slack = fakeSlack({
    "apps.developerInstall": () => {
      if (first) {
        first = false;
        return { ok: false, error: "app_not_found" };
      }
      return {
        ok: true,
        api_access_tokens: { user: "xoxp-new", app_level: "xapp-new" },
      };
    },
  });
  const store = memoryStore({ ...installed, userToken: "xoxp-dead" });
  expect(await setUp(slack, store)).toEqual({
    xoxp: "xoxp-new",
    xapp: "xapp-new",
  });
  expect(store.saved?.appId).toBe("A1");
});

test("starts over when the session belongs to another account", async () => {
  const slack = fakeSlack();
  const store = memoryStore({ ...installed, userId: "U2" });
  await setUp(slack, store);
  expect(slack.methods()).toContain("apps.manifest.create");
  expect(store.saved?.userId).toBe("U1");
});

test("an icon Slack refuses is tried again next start", async () => {
  const slack = fakeSlack({
    "apps.icon.set": () => ({ ok: false, error: "invalid_image" }),
  });
  const store = memoryStore();
  expect(await setUp(slack, store)).toEqual({ xoxp: "xoxp-1", xapp: "xapp-1" });
  expect(store.saved?.iconSet).toBe(false);
});

// A workspace where installs need an admin's approval, which `approveAfter`
// list checks see granted (never, if undefined).
function approvalSlack(
  approveAfter?: number,
  status = "approved",
  overrides: Record<string, Handler> = {},
) {
  let approved = false;
  let checks = 0;
  let requested = false;
  return fakeSlack({
    "apps.developerInstall": () =>
      approved
        ? {
            ok: true,
            api_access_tokens: { user: "xoxp-ok", app_level: "xapp-ok" },
          }
        : {
            ok: false,
            error: requested
              ? status === "denied"
                ? "app_approval_request_denied"
                : "app_approval_request_pending"
              : "app_approval_request_eligible",
            team_id: "T1",
          },
    "apps.approvals.requests.create": () => {
      requested = true;
      return { ok: true, request_id: "Ar1" };
    },
    "apps.approvals.requests.list": () => {
      checks++;
      const settled = approveAfter !== undefined && checks >= approveAfter;
      if (settled && status === "approved") approved = true;
      return {
        ok: true,
        requests: requested
          ? [{ id: "Ar1", team_id: "T1", status: settled ? status : "pending" }]
          : [],
      };
    },
    ...overrides,
  });
}

test("asks for approval once and installs when it comes", async () => {
  const slack = approvalSlack(2);
  const store = memoryStore();
  expect(await setUp(slack, store)).toEqual({
    xoxp: "xoxp-ok",
    xapp: "xapp-ok",
  });
  const requests = slack.calls.filter(
    (call) => call.method === "apps.approvals.requests.create",
  );
  expect(requests).toHaveLength(1);
  expect(requests[0]!.fields).toEqual({ app: "A1", team_id: "T1" });
  expect(store.saved?.approvalRequested).toBeUndefined();
});

test("gives up after the wait, and a restart waits without asking again", async () => {
  const slack = approvalSlack();
  const store = memoryStore();
  await expect(setUp(slack, store)).rejects.toBeInstanceOf(SlackAppSetupError);
  expect(store.saved?.approvalRequested).toBe(version);
  const checks = slack
    .methods()
    .filter((m) => m === "apps.approvals.requests.list");
  expect(checks).toHaveLength(4);

  await setUp(slack, store).catch(() => {});
  expect(
    slack.methods().filter((m) => m === "apps.approvals.requests.create"),
  ).toHaveLength(1);
});

test("a declined app fails without asking again", async () => {
  const slack = approvalSlack(1, "denied");
  const store = memoryStore();
  await expect(setUp(slack, store)).rejects.toThrow("did not approve");
  await setUp(slack, store).catch(() => {});
  expect(
    slack.methods().filter((m) => m === "apps.approvals.requests.create"),
  ).toHaveLength(1);
});

test("carries on with working tokens while new permissions wait", async () => {
  const slack = approvalSlack(undefined, "approved", {
    "apps.manifest.update": () => ({ ok: true, permissions_updated: true }),
  });
  const store = memoryStore({
    ...installed,
    manifest: "old",
    installedManifest: "old",
  });
  expect(await setUp(slack, store)).toEqual({
    xoxp: "xoxp-saved",
    xapp: "xapp-saved",
  });
  expect(store.saved?.installedManifest).toBe("old");
  expect(store.saved?.approvalRequested).toBe(version);
});

test("tokens from the environment skip setting up an app", async () => {
  expect(
    await slackAppTokens(
      {
        workspaceUrl: "https://example.slack.com",
        xoxp: "xoxp-env",
        xapp: "xapp-env",
        xoxd: "xoxd",
      },
      memoryStore(),
    ),
  ).toEqual({ xoxp: "xoxp-env", xapp: "xapp-env" });
});

test("setting up an app needs the workspace session token", async () => {
  await expect(
    slackAppTokens(
      { workspaceUrl: "https://example.slack.com", xoxd: "xoxd" },
      memoryStore(),
    ),
  ).rejects.toThrow("SLACK_XOXC");
});

test("session calls send the client token and cookie, tokens go alone", async () => {
  const requests: Request[] = [];
  const fetchImpl = (async (url: URL, init: RequestInit) => {
    requests.push(new Request(url, init));
    return new Response(JSON.stringify({ ok: true }));
  }) as unknown as typeof fetch;
  const call = sessionCall(
    {
      workspaceUrl: "https://example.slack.com/",
      xoxc: "xoxc-1",
      xoxd: "xoxd-1",
    },
    fetchImpl,
  );
  await call("apps.manifest.create", { manifest: "{}" });
  await call("auth.test", {}, "xoxp-1");
  expect(requests[0]!.url).toBe(
    "https://example.slack.com/api/apps.manifest.create",
  );
  expect(requests[0]!.headers.get("cookie")).toBe("d=xoxd-1");
  const form = await requests[0]!.formData();
  expect(form.get("token")).toBe("xoxc-1");
  expect(form.get("manifest")).toBe("{}");
  expect(requests[1]!.headers.get("cookie")).toBeNull();
  expect(requests[1]!.headers.get("authorization")).toBe("Bearer xoxp-1");
  expect((await requests[1]!.formData()).get("token")).toBeNull();
  expect(requests[0]!.signal).toBeDefined();
});

test("the store keeps one Slack app", () => {
  const store = new Store(":memory:");
  expect(store.slackApp()).toBeUndefined();
  store.setSlackApp(installed);
  store.setSlackApp({ ...installed, appId: "A10" });
  expect(parseSavedSlackApp(store.slackApp())?.appId).toBe("A10");
  store.setSlackApp(undefined);
  expect(store.slackApp()).toBeUndefined();
  store.close();
});

test("a later change keeps waiting on permissions an earlier one added", async () => {
  const slack = approvalSlack();
  const store = memoryStore({
    ...installed,
    manifest: "v2",
    installedManifest: "v1",
    approvalRequested: "v2",
  });
  // The update adds nothing over v2, but the tokens only have v1's.
  expect(await setUp(slack, store)).toEqual({
    xoxp: "xoxp-saved",
    xapp: "xapp-saved",
  });
  expect(store.saved?.installedManifest).toBe("v1");
  expect(slack.methods()).toContain("apps.developerInstall");
});

test("the newest request decides, and an old approval can't loop", async () => {
  const slack = fakeSlack({
    "apps.developerInstall": () => ({
      ok: false,
      error: "app_approval_request_pending",
    }),
    "apps.approvals.requests.list": () => ({
      ok: true,
      requests: [
        { id: "Ar1", team_id: "T1", status: "approved", date_created: 1 },
        { id: "Ar2", team_id: "T1", status: "pending", date_created: 2 },
      ],
    }),
  });
  const store = memoryStore();
  await expect(setUp(slack, store)).rejects.toThrow("needs a Slack admin");
  expect(
    slack.methods().filter((m) => m === "apps.developerInstall"),
  ).toHaveLength(1);
});

test("an approval the install hasn't caught up with is retried, within the wait", async () => {
  const slack = fakeSlack({
    "apps.developerInstall": () => ({
      ok: false,
      error: "app_approval_request_eligible",
    }),
    "apps.approvals.requests.list": () => ({
      ok: true,
      requests: [{ id: "Ar1", team_id: "T1", status: "approved" }],
    }),
  });
  const store = memoryStore({
    appId: "A9",
    teamId: "T1",
    userId: "U1",
    manifest: version,
    approvalRequested: version,
    iconSet: true,
  });
  await expect(setUp(slack, store)).rejects.toThrow("needs a Slack admin");
  // Every 5 seconds over the 20 second wait, then no more.
  expect(
    slack.methods().filter((m) => m === "apps.developerInstall").length,
  ).toBeLessThanOrEqual(5);
  expect(slack.methods()).not.toContain("apps.approvals.requests.create");
});

test("a pending change holds a restart up only briefly", async () => {
  const slack = approvalSlack(undefined, "approved", {
    "apps.manifest.update": () => ({ ok: true, permissions_updated: true }),
  });
  const store = memoryStore({
    ...installed,
    manifest: "old",
    installedManifest: "old",
  });
  let clock = 0;
  await setUpSlackApp({
    call: slack.call,
    store,
    icon: async () => new Blob([]),
    now: () => clock,
    sleep: async (ms) => {
      clock += ms;
    },
  });
  expect(clock).toBeLessThanOrEqual(30_000);
});

test("a token check Slack can't answer doesn't install again", async () => {
  const slack = fakeSlack({
    "auth.test": (_fields, token) =>
      token
        ? { ok: false, error: "ratelimited" }
        : { ok: true, user_id: "U1", team_id: "T1" },
  });
  const store = memoryStore(installed);
  expect(await setUp(slack, store)).toEqual({
    xoxp: "xoxp-saved",
    xapp: "xapp-saved",
  });
  expect(slack.methods()).not.toContain("apps.developerInstall");
});

test("a new request Slack doesn't list yet is still waited on", async () => {
  let checks = 0;
  let approved = false;
  const slack = fakeSlack({
    "apps.developerInstall": () =>
      approved
        ? {
            ok: true,
            api_access_tokens: { user: "xoxp-ok", app_level: "xapp-ok" },
          }
        : { ok: false, error: "app_approval_request_eligible", team_id: "T1" },
    "apps.approvals.requests.create": () => ({ ok: true }),
    "apps.approvals.requests.list": () => {
      approved = ++checks >= 2;
      return {
        ok: true,
        requests: approved ? [{ team_id: "T1", status: "approved" }] : [],
      };
    },
  });
  expect(await setUp(slack, memoryStore())).toEqual({
    xoxp: "xoxp-ok",
    xapp: "xapp-ok",
  });
});

test("a request that has gone since a restart counts as withdrawn", async () => {
  const slack = fakeSlack({
    "apps.developerInstall": () => ({
      ok: false,
      error: "app_approval_request_eligible",
    }),
    "apps.approvals.requests.list": () => ({ ok: true, requests: [] }),
  });
  const store = memoryStore({
    appId: "A9",
    teamId: "T1",
    userId: "U1",
    manifest: version,
    approvalRequested: version,
    iconSet: true,
  });
  await expect(setUp(slack, store)).rejects.toThrow("did not approve");
  expect(slack.methods()).not.toContain("apps.approvals.requests.create");
});

test("a change with no new permissions keeps the standing request", async () => {
  const slack = approvalSlack();
  const store = memoryStore({
    appId: "A9",
    teamId: "T1",
    userId: "U1",
    manifest: "old",
    approvalRequested: "old",
    iconSet: true,
  });
  await setUp(slack, store).catch(() => {});
  expect(store.saved?.approvalRequested).toBe(version);
  expect(slack.methods()).not.toContain("apps.approvals.requests.create");
});

test("a token Slack says is gone for another reason is replaced", async () => {
  const slack = fakeSlack({
    "auth.test": (_fields, token) =>
      token
        ? { ok: false, error: "user_removed_from_team" }
        : { ok: true, user_id: "U1", team_id: "T1" },
  });
  expect(await setUp(slack, memoryStore(installed))).toEqual({
    xoxp: "xoxp-1",
    xapp: "xapp-1",
  });
});

test("a dead app-level token is replaced too", async () => {
  const slack = fakeSlack();
  const store = memoryStore({ ...installed, appToken: "xapp-dead" });
  expect(await setUp(slack, store)).toEqual({ xoxp: "xoxp-1", xapp: "xapp-1" });
});

test("an app recreated during an upgrade gets the full approval wait", async () => {
  let first = true;
  const slack = approvalSlack(undefined, "approved", {
    "apps.manifest.update": () => ({ ok: true, permissions_updated: true }),
  });
  const install = slack.call;
  let clock = 0;
  const store = memoryStore({
    ...installed,
    manifest: "old",
    installedManifest: "old",
  });
  await expect(
    setUpSlackApp({
      call: async (method, fields, token) => {
        if (method === "apps.developerInstall" && first) {
          first = false;
          return { ok: false, error: "app_not_found" };
        }
        return install(method, fields, token);
      },
      store,
      icon: async () => new Blob([]),
      now: () => clock,
      sleep: async (ms) => {
        clock += ms;
      },
    }),
  ).rejects.toThrow("needs a Slack admin");
  expect(clock).toBeGreaterThanOrEqual(5 * 60_000);
});

test("a failed request mid-upgrade carries on with working tokens", async () => {
  const slack = fakeSlack({
    "apps.manifest.update": () => ({ ok: true, permissions_updated: true }),
    "apps.developerInstall": () => {
      throw new DOMException("The operation timed out.", "TimeoutError");
    },
  });
  const store = memoryStore({
    ...installed,
    manifest: "old",
    installedManifest: "old",
  });
  expect(await setUp(slack, store)).toEqual({
    xoxp: "xoxp-saved",
    xapp: "xapp-saved",
  });
});

test("a failed request on a first install still fails startup", async () => {
  const slack = fakeSlack({
    "apps.developerInstall": () => {
      throw new DOMException("The operation timed out.", "TimeoutError");
    },
  });
  await expect(setUp(slack, memoryStore())).rejects.toThrow("timed out");
});

test("a token check that times out doesn't fail startup", async () => {
  const slack = fakeSlack({
    "apps.connections.open": () => {
      throw new DOMException("The operation timed out.", "TimeoutError");
    },
  });
  expect(await setUp(slack, memoryStore(installed))).toEqual({
    xoxp: "xoxp-saved",
    xapp: "xapp-saved",
  });
});
