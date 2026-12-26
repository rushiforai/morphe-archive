import { expect, test } from "bun:test";
import {
  compactForm,
  defaultUserSettings,
  dialogMetadata,
  fieldFormState,
  mergeForm,
  parseSettingsMetadata,
  settingsView,
  visibleSettingsTabs,
  yourDataView,
  type ChannelsView,
  type SettingsViewOptions,
} from "./settings-view.ts";
import { settingFields } from "./settings-schema.ts";

const access = {
  volume: false,
  configure: false,
  admin: false,
  endSession: false,
  saveDefaults: false,
  autoJoin: false,
  block: false,
};

function options(
  change: Partial<SettingsViewOptions> = {},
): SettingsViewOptions {
  return {
    sessionId: "session",
    hostId: "host",
    integrationPage: 0,
    access: { ...access, volume: true, configure: true },
    session: {
      hostId: "host",
      mediaMode: "music",
      volume: 0.6,
      displayMode: "default",
      autoplayMode: "off",
      loopMode: "off",
      transitionMode: "none",
      duckingMode: "gentle",
      anchorEnabled: false,
      progressBar: true,
      communism: false,
      allowed: new Set(["add"]),
    },
    user: defaultUserSettings,
    channel: { saves: [] },
    integrations: [],
    ...change,
  };
}

type View = ReturnType<typeof settingsView>;
const block = (view: View, id: string) =>
  view.blocks.find(
    (item) => (item as { block_id?: string }).block_id === id,
  ) as Record<string, any> | undefined;
const tabsOf = (view: View) =>
  (block(view, "settings_tabs")?.elements ?? []).map(
    (element: { value: string }) => element.value,
  );

test("each tab shows only to those who can change something on it", () => {
  const save = { id: "s", name: "Mix", savedBy: "U", savedAt: 0, songs: 1 };
  expect(visibleSettingsTabs({ access, channel: { saves: [] } })).toEqual([
    "you",
  ]);
  expect(
    visibleSettingsTabs({
      access: { ...access, endSession: true },
      channel: { saves: [] },
    }),
  ).toEqual(["you", "session"]);
  expect(visibleSettingsTabs({ access, channel: { saves: [save] } })).toEqual([
    "you",
    "channel",
  ]);
  expect(
    visibleSettingsTabs({
      access: { ...access, saveDefaults: true, admin: true },
      channel: { saves: [] },
    }),
  ).toEqual(["you", "channel", "host"]);
  expect(
    visibleSettingsTabs({
      access: { ...access, autoJoin: true },
      channel: { saves: [] },
    }),
  ).toEqual(["you", "channel"]);
});

test("Settings opens on the session's tab, and a lone tab has no tab bar", () => {
  const view = settingsView(options());
  expect(tabsOf(view)).toEqual(["you", "session"]);
  expect(block(view, "volume")).toBeDefined();
  const selected = block(view, "settings_tabs")!.elements.find(
    (element: { style?: string }) => element.style === "primary",
  );
  expect(selected.value).toBe("session");

  const own = settingsView(options({ access }));
  expect(block(own, "settings_tabs")).toBeUndefined();
  expect(block(own, "huddle_mix")).toBeDefined();
  // A tab the viewer cannot see falls back to the one they can.
  expect(
    block(settingsView(options({ access, tab: "host" })), "huddle_mix"),
  ).toBeDefined();
});

test("communism mode's Host tab only says so", () => {
  const base = options({
    access: { ...access, volume: true, configure: true, admin: true },
  });
  const communism = { ...base, session: { ...base.session, communism: true } };
  const host = settingsView({ ...communism, tab: "host" });
  expect(block(host, "communism_active")?.text.text).toContain(
    "Communism mode is on",
  );
  expect(block(host, "communism_actions")).toBeUndefined();
  expect(block(host, "host")).toBeUndefined();
  expect(JSON.stringify(host)).not.toContain("apply_permission_preset");
  expect(
    block(host, "settings_tabs")!.elements.map(
      (element: { text: { text: string } }) => element.text.text,
    ),
  ).toContain("Our session");

  const usual = settingsView({ ...base, tab: "host" });
  expect(block(usual, "communism_active")).toBeUndefined();
  expect(block(usual, "host")).toBeDefined();
  // Starting it is the tab's last thing, and asks first.
  expect(usual.blocks.at(-1)).toMatchObject({
    block_id: "communism_actions",
    elements: [
      {
        action_id: "start_communism",
        confirm: { title: { text: "Start communism mode?" } },
      },
    ],
  });
});

test("a tab shows the edits a draft kept for it", () => {
  const view = settingsView(
    options({
      access: { ...access, volume: true, configure: true, admin: true },
      tab: "host",
      draft: {
        permissions: {
          selected: {
            selected_options: [{ value: "skip" }, { value: "pause" }],
          },
        },
        host: { user: { selected_user: "guest" } },
      },
    }),
  );
  // Slack takes at most 10 checkboxes, so the permissions are two lists.
  expect(block(view, "permissions")!.element.initial_options).toEqual([]);
  expect(
    block(view, "permissions_playback")!.element.initial_options.map(
      (option: { value: string }) => option.value,
    ),
  ).toEqual(["skip", "pause"]);
  for (const id of ["permissions", "permissions_playback"])
    expect(block(view, id)!.element.options.length).toBeLessThanOrEqual(10);
  expect(block(view, "host")!.element.initial_user).toBe("guest");

  const session = settingsView(
    options({
      draft: {
        autoplay: { mode: { selected_option: { value: "huddle" } } },
        anchor: { enabled: { selected_options: [{ value: "enabled" }] } },
        volume: { percent: { value: "35" } },
      },
    }),
  );
  expect(block(session, "autoplay")!.element.initial_option.value).toBe(
    "huddle",
  );
  expect(block(session, "anchor")!.element.initial_options).toHaveLength(1);
  expect(block(session, "volume")!.element.initial_value).toBe("35");
  // The draft goes with the modal, for the next interaction to hand back.
  expect(parseSettingsMetadata(session.private_metadata)).toEqual({
    sessionId: "session",
    hostId: "host",
    tab: "session",
    integrationPage: 0,
    revision: 0,
    draft: {
      autoplay: { mode: { selected_option: { value: "huddle" } } },
      anchor: { enabled: { selected_options: [{ value: "enabled" }] } },
      volume: { percent: { value: "35" } },
    },
  });
});

test("a draft keeps only form values, and never a token", () => {
  expect(
    compactForm({
      autoplay: {
        mode: {
          type: "static_select",
          selected_option: {
            text: { type: "plain_text", text: "Huddle mix" },
            value: "huddle",
          },
        },
      },
      listenbrainz_token: { value: { type: "plain_text_input", value: "x" } },
      broken: "not a block",
      odd: { action: { selected_options: [{ value: 3 }, { value: "ok" }] } },
    }),
  ).toEqual({
    autoplay: { mode: { selected_option: { value: "huddle" } } },
    odd: { action: { selected_options: [{ value: "ok" }] } },
  });
  // What is on screen replaces what the draft held for the same block.
  expect(
    mergeForm(
      {
        autoplay: { mode: { selected_option: { value: "huddle" } } },
        loop: { mode: { selected_option: { value: "track" } } },
      },
      { autoplay: { mode: { selected_option: { value: "off" } } } },
    ),
  ).toEqual({
    autoplay: { mode: { selected_option: { value: "off" } } },
    loop: { mode: { selected_option: { value: "track" } } },
  });
});

test("malformed metadata reads as none", () => {
  expect(parseSettingsMetadata("{")).toEqual({
    integrationPage: 0,
    revision: 0,
    draft: {},
  });
  expect(
    parseSettingsMetadata(
      JSON.stringify({
        tab: "elsewhere",
        integrationPage: -1,
        revision: 1.5,
        draft: [],
      }),
    ),
  ).toEqual({ integrationPage: 0, revision: 0, draft: {} });
});

test("a draft too large for the modal is let go", () => {
  const view = settingsView(
    options({
      draft: {
        padding: { value: { value: "x".repeat(3000) } },
        autoplay: { mode: { selected_option: { value: "huddle" } } },
      },
    }),
  );
  expect(view.private_metadata.length).toBeLessThanOrEqual(3000);
  expect(parseSettingsMetadata(view.private_metadata).draft).toEqual({});
});

test("the Channel tab says who saved the defaults and lists saves to delete", () => {
  const view = settingsView(
    options({
      access: { ...access, saveDefaults: true },
      tab: "channel",
      channel: {
        defaults: { savedBy: "U1", savedAt: Date.UTC(2026, 9, 1) },
        saves: [
          {
            id: "save-1",
            name: "Friday <mix>",
            savedBy: "U2",
            savedAt: Date.UTC(2026, 9, 2),
            songs: 3,
          },
        ],
      },
    }),
  );
  expect(block(view, "channel_defaults_saved")!.elements[0].text).toContain(
    "Saved by <@U1> <!date^1790812800^{date_short_pretty}|2026-10-01>",
  );
  const save = block(view, "channel_save_save-1")!;
  expect(save.text.text).toContain("*Friday &lt;mix&gt;*\n3 songs");
  expect(save.accessory).toMatchObject({
    action_id: "delete_channel_save",
    value: "save-1",
  });
});

test("saving defaults warns when new sessions will start in Communism mode", () => {
  const base = options({
    access: { ...access, saveDefaults: true },
    tab: "channel",
  });
  const confirmation = (communism: boolean) => {
    const view = settingsView({
      ...base,
      session: { ...base.session, communism },
    });
    return block(view, "channel_defaults_actions")!.elements[0].confirm.text
      .text;
  };
  expect(confirmation(true)).toContain(
    "start in Communism mode, which can’t be turned off",
  );
  expect(confirmation(false)).not.toContain("Communism mode");
});

test("channel managers turn auto join on and off from the Channel tab", () => {
  const off = settingsView(
    options({ access: { ...access, autoJoin: true }, tab: "channel" }),
  );
  const offBlock = block(off, "channel_auto_join")!;
  expect(offBlock.text.text).toContain("*Off.*");
  expect(offBlock.accessory).toMatchObject({
    action_id: "enable_channel_auto_join",
    value: "session",
  });
  expect(offBlock.accessory.confirm).toBeDefined();
  expect(block(off, "channel_defaults_saved")).toBeUndefined();

  const on = settingsView(
    options({
      access: { ...access, autoJoin: true },
      tab: "channel",
      channel: {
        saves: [],
        autoJoin: { enabledBy: "U1", enabledAt: Date.UTC(2026, 9, 1) },
      },
    }),
  );
  const onBlock = block(on, "channel_auto_join")!;
  expect(onBlock.text.text).toContain("Enabled by <@U1>");
  expect(onBlock.accessory).toMatchObject({
    action_id: "disable_channel_auto_join",
  });

  const viewer = settingsView(
    options({
      tab: "channel",
      channel: {
        saves: [{ id: "s", name: "Mix", savedBy: "U", savedAt: 0, songs: 1 }],
      },
    }),
  );
  expect(block(viewer, "channel_auto_join")).toBeUndefined();
});

test("whoever may turns HuddleFM off from the Channel tab, after a warning", () => {
  const view = settingsView(
    options({ access: { ...access, block: true }, tab: "channel" }),
  );
  const off = block(view, "channel_block")!;
  expect(off.text.text).toContain("*On.*");
  expect(off.accessory).toMatchObject({
    action_id: "block_channel",
    value: "session",
    style: "danger",
  });
  expect(off.accessory.confirm.text.text).toContain("ends any session");
  expect(block(view, "channel_auto_join")).toBeUndefined();
  expect(
    block(settingsView(options({ tab: "channel" })), "channel_block"),
  ).toBeUndefined();
});

test("the Channels tab is only on Settings opened from a DM", () => {
  expect(visibleSettingsTabs(options())).not.toContain("channels");
  const picker = settingsView(
    options({
      tab: "channels",
      channels: { manage: false, block: false, saves: [] },
    }),
  );
  expect(block(picker, "settings_channel")!.accessory).toMatchObject({
    type: "conversations_select",
    action_id: "pick_settings_channel",
  });
  expect(block(picker, "channel_block")).toBeUndefined();

  const blocked = settingsView(
    options({
      tab: "channels",
      channels: {
        channelId: "C1",
        manage: true,
        block: true,
        blocked: { blockedBy: "U1", blockedAt: Date.UTC(2026, 9, 1) },
        autoJoin: { enabledBy: "U2", enabledAt: Date.UTC(2026, 9, 1) },
        saves: [],
      },
    }),
  );
  expect(JSON.parse(blocked.private_metadata).channelId).toBe("C1");
  expect(block(blocked, "settings_channel.C1")!.accessory).toMatchObject({
    initial_conversation: "C1",
  });
  expect(block(blocked, "channel_block")!.accessory).toMatchObject({
    action_id: "unblock_channel",
  });
  expect(block(blocked, "channel_auto_join")!.text.text).toContain("Paused");
  expect(parseSettingsMetadata(blocked.private_metadata).channelId).toBe("C1");
});

test("the Channels tab shows the picked channel's session and ends it", () => {
  const session = {
    sessionId: "s",
    communism: false,
    people: 1,
    startedAt: Date.UTC(2026, 9, 1),
  };
  const channels = { channelId: "C1", manage: false, block: true, saves: [] };
  const draw = (change: Partial<ChannelsView>) =>
    settingsView(
      options({ tab: "channels", channels: { ...channels, ...change } }),
    );
  const playing = block(
    draw({
      session: {
        ...session,
        hostId: "U1",
        track: { title: "A <b>", artist: "B" },
      },
    }),
    "channel_session",
  )!;
  expect(playing.text.text).toContain("\nA &lt;b&gt; — B\nHost: <@U1>");
  expect(playing.text.text).toContain("1 person ·");
  expect(playing.accessory).toMatchObject({
    action_id: "end_channel_session",
    value: "s",
    style: "danger",
  });
  const idle = draw({ session: { ...session, communism: true, people: 3 } });
  expect(block(idle, "channel_session")!.text.text).toContain(
    "Nothing playing\nCommunism mode · 3 people",
  );
  expect(block(idle, "channel_session_none")).toBeUndefined();

  expect(block(draw({}), "channel_session")).toBeUndefined();
  expect(block(draw({}), "channel_session_none")).toBeDefined();
  // Off says enough by itself.
  const off = draw({ blocked: { blockedBy: "U1", blockedAt: 0 } });
  expect(block(off, "channel_session_none")).toBeUndefined();
  // One that outlived being turned off can still be ended.
  const outlived = draw({
    blocked: { blockedBy: "U1", blockedAt: 0 },
    session,
  });
  expect(block(outlived, "channel_session")).toBeDefined();
});

test("volume is typed as a percent, keeping a volume between steps", () => {
  expect(block(settingsView(options()), "volume")).toMatchObject({
    type: "input",
    label: { type: "plain_text", text: "Volume (%)" },
    element: {
      type: "number_input",
      action_id: "percent",
      is_decimal_allowed: true,
      min_value: "0",
      max_value: "100",
      initial_value: "60",
    },
  });
  const between = settingsView(
    options({ session: { ...options().session, volume: 0.625 } }),
  );
  expect(block(between, "volume")!.element.initial_value).toBe("62.5");
});

test("a typed volume round-trips through the draft", () => {
  const field = settingFields({
    access: { volume: true, configure: true, admin: false },
    session: options().session,
  }).find((field) => field.id === "volume")!;
  const state = fieldFormState(field, "42.5");
  expect(state).toEqual({ volume: { percent: { value: "42.5" } } });
  // What Slack hands back is kept as the draft, and shown again.
  const draft = compactForm({
    volume: { percent: { type: "number_input", value: "42.5" } },
  });
  expect(draft).toEqual(state);
  const view = settingsView(options({ draft }));
  expect(block(view, "volume")!.element.initial_value).toBe("42.5");
  expect(parseSettingsMetadata(view.private_metadata).draft).toEqual(state);
  // A cleared input keeps the session's volume.
  const cleared = settingsView(
    options({ draft: { volume: { percent: { value: " " } } } }),
  );
  expect(block(cleared, "volume")!.element.initial_value).toBe("60");
  // So does one outside 0 to 100, or not a number, which Slack wouldn't take.
  for (const value of ["150", "-5", "abc"]) {
    const view = settingsView(
      options({ draft: { volume: { percent: { value } } } }),
    );
    expect(block(view, "volume")!.element.initial_value).toBe("60");
  }
});

test("a preset's refill gives the permission inputs new block IDs", () => {
  const view = settingsView(
    options({
      access: { ...access, admin: true },
      tab: "host",
      revision: 2,
      draft: {
        permissions: { selected: { selected_options: [{ value: "skip" }] } },
      },
    }),
  );
  expect(block(view, "permissions.2")!.element.initial_options).toEqual([]);
  expect(
    block(view, "permissions_playback.2")!.element.initial_options,
  ).toHaveLength(1);
  expect(block(view, "permission_preset.2")).toMatchObject({
    dispatch_action: true,
    element: { action_id: "apply_permission_preset" },
  });
  expect(block(view, "permission_preset.2")!.element.initial_option).toBe(
    undefined,
  );
  // Read back, the form is under the usual IDs, and a preset is not kept.
  expect(
    compactForm({
      "permissions.2": {
        selected: { selected_options: [{ value: "pause" }] },
      },
      "permission_preset.2": {
        apply_permission_preset: { selected_option: { value: "default" } },
      },
    }),
  ).toEqual({
    permissions: { selected: { selected_options: [{ value: "pause" }] } },
  });
});

test("Your data stays within Slack's block limit however much was saved", () => {
  const save = (index: number) => ({
    id: `s${index}`,
    name: `Save ${index}`,
    savedBy: "U1",
    savedAt: 0,
    songs: 1,
  });
  const songs = { count: 0, recent: [] };
  const view = yourDataView({
    sessionId: "session",
    added: songs,
    plays: songs,
    likes: songs,
    skips: songs,
    scrobbles: 0,
    saves: Array.from({ length: 25 }, (_, index) => save(index)),
    channelSaves: Array.from({ length: 60 }, (_, index) => ({
      ...save(100 + index),
      channelId: "C1",
    })),
  });
  expect(view.blocks.length).toBeLessThanOrEqual(100);
  expect(JSON.stringify(view)).toContain("20 more saved to channels");
  // Nothing to delete has no Delete button.
  expect(
    view.blocks.find(
      (block) => (block as { block_id?: string }).block_id === "data_plays",
    ),
  ).not.toHaveProperty("accessory");
});

test("a dialog over Settings lets go of a draft too large to carry", () => {
  const settings = {
    tab: "you",
    draft: { padding: { value: { value: "x".repeat(3000) } } },
  };
  const metadata = dialogMetadata("session", settings);
  expect(metadata.length).toBeLessThanOrEqual(3000);
  expect(JSON.parse(metadata)).toEqual({
    sessionId: "session",
    settings: { tab: "you", draft: {} },
  });
  expect(
    JSON.parse(dialogMetadata("session", { tab: "you", draft: {} })),
  ).toEqual({ sessionId: "session", settings: { tab: "you", draft: {} } });
});

test("the host picks the mode, and video mode leaves out the music's settings", () => {
  const music = settingsView(options({ tab: "session" }));
  expect(block(music, "media_mode")).toBeUndefined();
  for (const id of ["display", "autoplay", "loop", "transition", "ducking"])
    expect(block(music, id)).toBeDefined();
  const host = settingsView(
    options({
      tab: "session",
      access: { ...access, volume: true, configure: true, admin: true },
    }),
  );
  expect(block(host, "media_mode")?.element.initial_option.value).toBe("music");
  const video = settingsView(
    options({
      tab: "session",
      access: { ...access, volume: true, configure: true, admin: true },
      session: { ...options().session, mediaMode: "video" },
    }),
  );
  expect(block(video, "media_mode")?.element.initial_option.value).toBe(
    "video",
  );
  for (const id of ["display", "autoplay", "transition", "ducking"])
    expect(block(video, id)).toBeUndefined();
  expect(block(video, "loop")).toBeDefined();
  expect(block(video, "anchor")).toBeDefined();
  // The progress bar is drawn over videos, so only video mode offers it.
  expect(block(music, "progress_bar")).toBeUndefined();
  expect(block(video, "progress_bar")?.element.initial_options).toHaveLength(1);
  // The huddle mix is autoplay's.
  expect(
    block(settingsView(options({ tab: "you" })), "huddle_mix"),
  ).toBeDefined();
  expect(
    block(
      settingsView(
        options({
          tab: "you",
          session: { ...options().session, mediaMode: "video" },
        }),
      ),
      "huddle_mix",
    ),
  ).toBeUndefined();
});

test("the You tab links Jellyfin, or says how many servers are linked", () => {
  const text = (jellyfin?: { linked: number; needsLink: number }) =>
    JSON.stringify(
      settingsView(options({ tab: "you", ...(jellyfin ? { jellyfin } : {}) })),
    );
  expect(text()).not.toContain("Jellyfin");
  expect(text({ linked: 0, needsLink: 0 })).toContain(
    "*Jellyfin*\\nNot linked",
  );
  expect(text({ linked: 0, needsLink: 0 })).toContain("jellyfin_open_link");
  expect(text({ linked: 2, needsLink: 0 })).toContain("2 servers linked");
  expect(text({ linked: 2, needsLink: 0 })).toContain("jellyfin_view_servers");
  expect(text({ linked: 1, needsLink: 1 })).toContain(
    "1 server linked · 1 needs linking again",
  );
});

test("Your data lists linked Jellyfin servers", () => {
  const empty = { count: 0, recent: [] };
  const view = yourDataView({
    sessionId: "session",
    added: empty,
    plays: empty,
    likes: empty,
    skips: empty,
    scrobbles: 0,
    saves: [],
    channelSaves: [],
    jellyfinServers: [
      {
        name: "Home",
        host: "jellyfin.example.com",
        linkedAt: 1_700_000_000_000,
      },
    ],
  });
  const text = JSON.stringify(view);
  expect(text).toContain("*Home* · jellyfin.example.com");
  expect(text).toContain("unlinks Jellyfin");
});

test("the two permission lists are read back as one", () => {
  expect(
    compactForm({
      "permissions.3": {
        selected: { selected_options: [{ value: "add" }] },
      },
      "permissions_playback.3": {
        selected: { selected_options: [{ value: "vote-skip" }] },
      },
    }),
  ).toEqual({
    permissions: {
      selected: {
        selected_options: [{ value: "add" }, { value: "vote-skip" }],
      },
    },
  });
});
