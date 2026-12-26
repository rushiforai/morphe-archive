import { expect, test } from "bun:test";
import { logger } from "./logger.ts";
import { ScrobbleDispatcher } from "./scrobbling.ts";
import type { Interaction, SlackAppAdapter } from "./slack-app.ts";
import { Store } from "./store.ts";
import type { AuditLog } from "./audit-log.ts";
import type { ActiveSessionView } from "./settings-view.ts";
import {
  openPersonalSettingsAction,
  personalSettingsId,
  UserSettings,
} from "./user-settings.ts";

type View = {
  callback_id?: string;
  private_metadata?: string;
  blocks: {
    block_id?: string;
    elements?: { action_id?: string }[];
    accessory?: { action_id?: string };
  }[];
};

function setup(
  options: {
    roles?: (
      channelId: string,
      userId: string,
    ) => { manage: boolean; block: boolean };
    // The session running in each channel.
    active?: Record<string, ActiveSessionView>;
    // What happens while a session ends.
    ending?: () => Promise<void>;
  } = {},
) {
  const store = new Store(":memory:");
  const scrobbling = new ScrobbleDispatcher(store, {});
  const calls: { method: string; view?: View; viewId?: string }[] = [];
  const slack = {
    modal: async (_trigger: string, view: View) => {
      calls.push({ method: "modal", view });
      return { id: "settings" };
    },
    pushModal: async (_trigger: string, view: View) => {
      calls.push({ method: "pushModal", view });
      return { id: "dialog" };
    },
    updateModal: async (viewId: string, _hash: string, view: View) => {
      calls.push({ method: "updateModal", viewId, view });
    },
    dm: async (_user: string, text: string) => {
      calls.push({ method: "dm", text } as never);
    },
    replaceOriginal: async (_url: string, text: string) => {
      calls.push({ method: "replaceOriginal", text } as never);
    },
  } as unknown as SlackAppAdapter;
  const blockedChannels: [string, string][] = [];
  const ended: string[][] = [];
  const active = options.active ?? {};
  const audited: string[] = [];
  const audit = {
    record: (event: string) => audited.push(event),
  } as unknown as AuditLog;
  const settings = new UserSettings({
    slack,
    store,
    scrobbling,
    audit,
    log: logger,
    sessions: {
      changed: () => {},
      keepScrobbling: () => {},
      channelBlocked: async (channelId, userId) => {
        blockedChannels.push([channelId, userId]);
        await options.ending?.();
      },
      active: (channelId) => active[channelId],
      end: async (...args) => {
        const channel = Object.keys(active).find(
          (channelId) => active[channelId]!.sessionId === args[0],
        );
        if (!channel) return false;
        delete active[channel];
        ended.push(args);
        await options.ending?.();
        return true;
      },
    },
    ...(options.roles
      ? {
          channelAccess: {
            roles: async (channelId: string, userId: string) =>
              options.roles!(channelId, userId),
          },
        }
      : {}),
  });
  return {
    store,
    scrobbling,
    settings,
    calls,
    audited,
    blockedChannels,
    ended,
  };
}

const interaction = (
  actionId: string,
  fields: Partial<Interaction> = {},
): Interaction =>
  ({
    type: "block_actions",
    userId: "user",
    actionId,
    value: "",
    channelId: "D1",
    messageTs: "1",
    triggerId: "trigger",
    metadata: "",
    state: {},
    ...fields,
  }) as Interaction;

const blockIds = (view: View | undefined) =>
  (view?.blocks ?? []).map((block) => block.block_id ?? "");

test("routes only interactions from Settings outside a session", () => {
  const { settings } = setup();
  expect(settings.handles(interaction(openPersonalSettingsAction))).toBe(true);
  expect(
    settings.handles(
      interaction("connect_lastfm", {
        value: personalSettingsId,
        metadata: JSON.stringify({ sessionId: personalSettingsId }),
      }),
    ),
  ).toBe(true);
  // What someone types in a session's dialog is not a way in.
  expect(
    settings.handles(
      interaction("jellyfin_address", {
        value: personalSettingsId,
        metadata: JSON.stringify({ sessionId: "session" }),
      }),
    ),
  ).toBe(false);
  expect(
    settings.handles(
      interaction("save_settings", {
        type: "view_submission",
        metadata: JSON.stringify({ sessionId: personalSettingsId }),
      }),
    ),
  ).toBe(true);
  expect(
    settings.handles(
      interaction("open_settings", {
        value: "session",
        metadata: JSON.stringify({ sessionId: "session" }),
      }),
    ),
  ).toBe(false);
});

test("opens just the You tab, without this session's scrobbling", async () => {
  const { store, settings, calls } = setup();
  store.connectLastFm("user", "last-user", "session-key");
  await settings.action(interaction(openPersonalSettingsAction));
  const opened = calls.find((call) => call.method === "modal")?.view;
  expect(opened?.callback_id).toBe("save_settings");
  expect(JSON.parse(opened!.private_metadata!).sessionId).toBe(
    personalSettingsId,
  );
  const ids = blockIds(opened);
  expect(ids).not.toContain("settings_tabs");
  expect(ids.some((id) => id.startsWith("session_scrobbling"))).toBe(false);
  expect(ids.some((id) => id.startsWith("scrobbling_mode"))).toBe(true);
  expect(ids.some((id) => id.startsWith("scrobble_to"))).toBe(true);
  // Every account button finds its way back here.
  const buttons = opened!.blocks.flatMap((block) => [
    ...(block.elements ?? []),
    ...(block.accessory ? [block.accessory] : []),
  ]);
  expect(buttons.some((item) => item.action_id === "open_your_data")).toBe(
    true,
  );
});

test("saves the user's own scrobbling settings", async () => {
  const { store, scrobbling, settings, audited } = setup();
  store.connectLastFm("user", "last-user", "session-key");
  const before = scrobbling.settings("user");
  const mode = before.mode === "always" ? "disabled" : "always";
  await settings.action(
    interaction("save_settings", {
      type: "view_submission",
      metadata: JSON.stringify({ sessionId: personalSettingsId }),
      state: {
        scrobbling_mode: { mode: { selected_option: { value: mode } } },
        scrobble_to: { "services:lastfm": { selected_options: [] } },
      },
    }),
  );
  const after = scrobbling.settings("user");
  expect(after.mode).toBe(mode);
  expect(after.lastFmEnabled).toBe(false);
  expect(audited).toContain("settings.changed");
});

test("saves whether the user is added to controls channels", async () => {
  const { store, settings, calls } = setup();
  await settings.action(interaction(openPersonalSettingsAction));
  const opened = calls.find((call) => call.method === "modal")?.view;
  // Offered to someone who doesn't scrobble too.
  expect(blockIds(opened)).toContain("companion_channels");
  await settings.action(
    interaction("save_settings", {
      type: "view_submission",
      metadata: JSON.stringify({ sessionId: personalSettingsId }),
      state: { companion_channels: { enabled: { selected_options: [] } } },
    }),
  );
  expect(store.companionChannelsEnabled("user")).toBe(false);
});

test("disconnecting redraws Settings", async () => {
  const { store, scrobbling, settings, calls } = setup();
  store.connectLastFm("user", "last-user", "session-key");
  await settings.action(
    interaction("disconnect_lastfm", {
      value: personalSettingsId,
      viewId: "settings",
      viewHash: "hash",
      metadata: JSON.stringify({ sessionId: personalSettingsId }),
    }),
  );
  expect(scrobbling.settings("user").lastFmConnected).toBe(false);
  expect(calls.at(-1)).toMatchObject({
    method: "updateModal",
    viewId: "settings",
  });
});

test("Your data opens over Settings and deletes the user's own", async () => {
  const { settings, calls, audited } = setup();
  await settings.action(
    interaction("open_your_data", {
      value: personalSettingsId,
      metadata: JSON.stringify({ sessionId: personalSettingsId }),
    }),
  );
  const dialog = calls.find((call) => call.method === "pushModal")?.view;
  expect(JSON.parse(dialog!.private_metadata!).sessionId).toBe(
    personalSettingsId,
  );
  await settings.action(
    interaction("delete_data_likes", {
      value: personalSettingsId,
      viewId: "dialog",
      previousViewId: "settings",
      metadata: dialog!.private_metadata!,
    }),
  );
  expect(audited).toContain("data.deleted");
  expect(
    calls
      .filter((call) => call.method === "updateModal")
      .map((call) => call.viewId),
  ).toEqual(["dialog", "settings"]);
});

test("tells running sessions what changed", async () => {
  const { store } = setup();
  const events: string[] = [];
  const scrobbling = new ScrobbleDispatcher(store, {});
  store.connectLastFm("user", "last-user", "session-key");
  store.setLastFmEnabled("user", false);
  const settings = new UserSettings({
    slack: { dm: async () => {} } as unknown as SlackAppAdapter,
    store,
    scrobbling,
    audit: { record: () => {} } as unknown as AuditLog,
    log: logger,
    sessions: {
      changed: (userId, change) =>
        events.push(`changed ${userId} ${change.scrobblingEnabled}`),
      keepScrobbling: (userId) => events.push(`keep ${userId}`),
    },
  });
  const mode =
    scrobbling.settings("user").mode === "always" ? "disabled" : "always";
  await settings.action(
    interaction("save_settings", {
      type: "view_submission",
      metadata: JSON.stringify({ sessionId: personalSettingsId }),
      state: {
        scrobbling_mode: { mode: { selected_option: { value: mode } } },
        scrobble_to: {
          "services:lastfm": { selected_options: [{ value: "lastfm" }] },
        },
      },
    }),
  );
  expect(events).toEqual(["keep user", "changed user true"]);
  expect(scrobbling.settings("user").mode).toBe(mode);
});

test("tells running sessions when the user takes their name off songs", async () => {
  const { store } = setup();
  const forgotten: string[] = [];
  // How many times sessions had been told when Wrapped's cleanup ran.
  const toldBeforeCleanup: number[] = [];
  const settings = new UserSettings({
    slack: { updateModal: async () => {} } as unknown as SlackAppAdapter,
    store,
    audit: { record: () => {} } as unknown as AuditLog,
    log: logger,
    sessions: {
      changed: () => {},
      keepScrobbling: () => {},
      addedForgotten: (userId) => forgotten.push(userId),
    },
    wrapped: {
      forget: () =>
        Promise.resolve().then(
          () => void toldBeforeCleanup.push(forgotten.length),
        ),
    },
  });
  const press = (actionId: string) =>
    settings.action(
      interaction(actionId, {
        value: personalSettingsId,
        viewId: "dialog",
        metadata: JSON.stringify({ sessionId: personalSettingsId }),
      }),
    );
  // Other kinds leave who added what alone.
  await press("delete_data_likes");
  expect(forgotten).toEqual([]);
  await press("delete_data_added");
  await press("delete_all_data");
  expect(forgotten).toEqual(["user", "user"]);
  expect(toldBeforeCleanup).toEqual([0, 1, 2]);
});

// Settings opened from a DM, on its Channels tab with the channel picked.
const channelsMetadata = (channelId?: string) =>
  JSON.stringify({
    sessionId: personalSettingsId,
    tab: "channels",
    ...(channelId ? { channelId } : {}),
  });

const actionIds = (view: View | undefined) =>
  JSON.stringify(view?.blocks ?? []).match(/"action_id":"[a-z_]+"/g) ?? [];

test("the Channels tab shows what the user may change in a channel they pick", async () => {
  const { store, settings, calls } = setup({
    roles: (channelId) =>
      channelId === "C1"
        ? { manage: true, block: true }
        : { manage: false, block: false },
  });
  await settings.action(interaction(openPersonalSettingsAction));
  const opened = calls.at(-1)?.view;
  expect(actionIds(opened)).toContain('"action_id":"settings_tab_channels"');

  await settings.action(
    interaction("settings_tab_channels", {
      metadata: JSON.stringify({ sessionId: personalSettingsId }),
      viewId: "settings",
    }),
  );
  expect(blockIds(calls.at(-1)?.view)).toContain("settings_channel");
  expect(blockIds(calls.at(-1)?.view)).not.toContain("channel_block");

  store.setChannelAutoJoin("C1", "manager");
  await settings.action(
    interaction("pick_settings_channel", {
      value: "C1",
      metadata: channelsMetadata(),
      viewId: "settings",
    }),
  );
  const picked = calls.at(-1)?.view;
  expect(JSON.parse(picked!.private_metadata!).channelId).toBe("C1");
  expect(blockIds(picked)).toEqual(
    expect.arrayContaining([
      "settings_channel.C1",
      "channel_block",
      "channel_auto_join",
      "channel_defaults_saved",
    ]),
  );
  expect(actionIds(picked)).toContain('"action_id":"block_channel"');
  expect(actionIds(picked)).toContain(
    '"action_id":"disable_channel_auto_join"',
  );

  await settings.action(
    interaction("pick_settings_channel", {
      value: "C2",
      metadata: channelsMetadata("C1"),
      viewId: "settings",
    }),
  );
  const denied = calls.at(-1)?.view;
  expect(blockIds(denied)).toContain("settings_channel_denied");
  expect(blockIds(denied)).not.toContain("channel_block");
});

test("workspace admins turn HuddleFM off and on, but not auto join", async () => {
  const { store, settings, calls, audited, blockedChannels } = setup({
    roles: () => ({ manage: false, block: true }),
  });
  await settings.action(
    interaction("block_channel", {
      value: "C1",
      metadata: channelsMetadata("C1"),
      viewId: "settings",
    }),
  );
  expect(store.channelBlock("C1")?.blockedBy).toBe("user");
  expect(blockedChannels).toEqual([["C1", "user"]]);
  expect(audited).toContain("channel_block.enabled");
  const view = calls.at(-1)?.view;
  expect(actionIds(view)).toContain('"action_id":"unblock_channel"');
  expect(blockIds(view)).not.toContain("channel_auto_join");

  await settings.action(
    interaction("enable_channel_auto_join", {
      metadata: channelsMetadata("C1"),
      viewId: "settings",
    }),
  );
  expect(store.channelAutoJoin("C1")).toBeUndefined();

  await settings.action(
    interaction("unblock_channel", {
      value: "C1",
      metadata: channelsMetadata("C1"),
      viewId: "settings",
    }),
  );
  expect(store.channelBlock("C1")).toBeUndefined();
  expect(audited).toContain("channel_block.disabled");
});

test("someone who manages nothing can't turn HuddleFM off", async () => {
  const { store, settings, blockedChannels } = setup({
    roles: () => ({ manage: false, block: false }),
  });
  await settings.action(
    interaction("block_channel", {
      metadata: channelsMetadata("C1"),
      viewId: "settings",
    }),
  );
  expect(store.channelBlock("C1")).toBeUndefined();
  expect(blockedChannels).toEqual([]);
});

const running = (sessionId: string): ActiveSessionView => ({
  sessionId,
  hostId: "host",
  communism: false,
  people: 2,
  startedAt: 0,
  track: { title: "Song", artist: "Artist" },
});

const endSession = (sessionId: string, channelId = "C1") =>
  interaction("end_channel_session", {
    value: sessionId,
    metadata: channelsMetadata(channelId),
    viewId: "settings",
  });

test("the Channels tab ends the session in the channel picked", async () => {
  const { settings, calls, ended } = setup({
    roles: () => ({ manage: true, block: true }),
    active: { C1: running("s1"), C2: running("s2") },
  });
  await settings.action(
    interaction("pick_settings_channel", {
      value: "C1",
      metadata: channelsMetadata(),
      viewId: "settings",
    }),
  );
  expect(JSON.stringify(calls.at(-1)?.view)).toContain('"value":"s1"');
  expect(JSON.stringify(calls.at(-1)?.view)).not.toContain('"value":"s2"');

  expect(settings.handles(endSession("s1"))).toBe(true);
  await settings.action(endSession("s1"));
  expect(ended).toEqual([["s1", "user", "ended by a channel manager"]]);
  const view = calls.at(-1)?.view;
  expect(JSON.stringify(view)).toContain("Ended the session in <#C1>.");
  expect(blockIds(view)).toContain("channel_session_none");
  expect(blockIds(view)).not.toContain("channel_session");
});

test("End session leaves alone a session it wasn't shown for", async () => {
  const { settings, calls, ended } = setup({
    roles: () => ({ manage: true, block: true }),
    active: { C1: running("newer"), C2: running("s2") },
  });
  for (const stale of ["older", "s2"]) {
    await settings.action(endSession(stale));
    expect(JSON.stringify(calls.at(-1)?.view)).toContain("isn’t running");
  }
  expect(ended).toEqual([]);
});

test("workspace admins end sessions, and others neither see nor end them", async () => {
  const setupWith = (block: boolean) =>
    setup({
      roles: () => ({ manage: false, block }),
      active: { C1: running("s1") },
    });
  const admin = setupWith(true);
  await admin.settings.action(endSession("s1"));
  expect(admin.ended).toEqual([["s1", "user", "ended by a workspace admin"]]);

  const other = setupWith(false);
  await other.settings.action(endSession("s1"));
  expect(other.ended).toEqual([]);
  const view = other.calls.at(-1)?.view;
  expect(JSON.stringify(view)).toContain("Only channel managers for <#C1>");
  expect(blockIds(view)).not.toContain("channel_session");
});

test("ending a session doesn't pull Settings back from where it moved to", async () => {
  const press = (actionId: string, value = "") =>
    interaction(actionId, {
      value,
      metadata: channelsMetadata("C1"),
      viewId: "settings",
    });
  for (const [move, shown] of [
    [press("pick_settings_channel", "C2"), { channelId: "C2" }],
    [press("settings_tab_you"), { tab: "you" }],
  ] as const)
    for (const ending of [
      press("end_channel_session", "s1"),
      press("block_channel", "C1"),
    ]) {
      const { settings, calls } = setup({
        roles: () => ({ manage: true, block: true }),
        active: { C1: running("s1") },
        ending: () => settings.action(move),
      });
      await settings.action(press("pick_settings_channel", "C1"));
      await settings.action(ending);
      const views = calls.filter((call) => call.method === "updateModal");
      expect(views).toHaveLength(2);
      expect(JSON.parse(views[1]!.view!.private_metadata!)).toMatchObject(
        shown,
      );
    }
});

test("a refusal doesn't pull Settings back from a channel picked meanwhile", async () => {
  let picked: Promise<void> | undefined;
  const { settings, calls } = setup({
    roles: (channelId) => {
      // Picks C2 while C1's roles are looked up.
      if (channelId === "C1")
        picked ??= settings.action(
          interaction("pick_settings_channel", {
            value: "C2",
            metadata: channelsMetadata("C1"),
            viewId: "settings",
          }),
        );
      return { manage: false, block: false };
    },
  });
  await settings.action(endSession("s1"));
  await picked;
  const views = calls.filter((call) => call.method === "updateModal");
  expect(views).toHaveLength(1);
  expect(JSON.parse(views[0]!.view!.private_metadata!).channelId).toBe("C2");
});

test("Allow HuddleFM here turns a channel back on for whoever may", async () => {
  let allowed = false;
  const { store, settings, calls } = setup({
    roles: () => ({ manage: false, block: allowed }),
  });
  store.setChannelBlock("C1", "manager");
  const allow = interaction("allow_channel", {
    value: "C1",
    responseUrl: "https://hooks.slack.test/response",
  });
  expect(settings.handles(allow)).toBe(true);
  await settings.action(allow);
  expect(store.channelBlock("C1")).toBeDefined();
  expect((calls.at(-1) as { text?: string }).text).toContain("Only");

  allowed = true;
  await settings.action(allow);
  expect(store.channelBlock("C1")).toBeUndefined();
  expect((calls.at(-1) as { text?: string }).text).toContain(
    "HuddleFM is back on in <#C1>.",
  );
});

test("Remove block lets HuddleFM back into a huddle for whoever may", async () => {
  let allowed = false;
  const { store, settings, calls } = setup({
    roles: () => ({ manage: false, block: allowed }),
  });
  store.setHuddleBlock("R1", { channelId: "C1", userId: "host" });
  const allow = interaction("allow_huddle", {
    value: "R1",
    responseUrl: "https://hooks.slack.test/response",
  });
  expect(settings.handles(allow)).toBe(true);
  await settings.action(allow);
  expect(store.huddleBlock("R1")).toBeDefined();
  expect((calls.at(-1) as { text?: string }).text).toContain(
    "Only channel managers for <#C1>",
  );

  allowed = true;
  await settings.action(allow);
  expect(store.huddleBlock("R1")).toBeUndefined();
  expect((calls.at(-1) as { text?: string }).text).toContain("Block removed.");

  await settings.action(allow);
  expect((calls.at(-1) as { text?: string }).text).toContain(
    "That huddle is already unblocked.",
  );
});

test("a slower pick doesn't replace the channel picked after it", async () => {
  let release!: () => void;
  const slow = new Promise<void>((resolve) => (release = resolve));
  const { settings, calls } = setup({
    roles: () => ({ manage: true, block: true }),
  });
  const roles = (
    settings as unknown as {
      services: { channelAccess: { roles: (c: string) => Promise<unknown> } };
    }
  ).services.channelAccess;
  const fast = roles.roles;
  roles.roles = async (channelId: string) => {
    if (channelId === "C1") await slow;
    return fast(channelId);
  };
  const pick = (channelId: string) =>
    settings.action(
      interaction("pick_settings_channel", {
        value: channelId,
        metadata: channelsMetadata(),
        viewId: "settings",
      }),
    );
  const first = pick("C1");
  await pick("C2");
  release();
  await first;
  const updates = calls.filter((call) => call.method === "updateModal");
  expect(updates).toHaveLength(1);
  expect(JSON.parse(updates[0]!.view!.private_metadata!).channelId).toBe("C2");
});
