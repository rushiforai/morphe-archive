import {
  actions,
  button,
  confirm,
  context,
  escape,
  input,
  plain,
  section,
  songCount,
  staticSelect,
  toggle,
  truncate,
  when,
} from "./coordinator-ui.ts";
import {
  integrationSettingsBlocks,
  slackModalBlockLimit,
} from "./integration.ts";
import {
  scrobbleServices,
  settingFields,
  videoAutoplayModes,
  type ScrobbleService,
  type SessionSettingsView,
  type SettingField,
  type SettingFieldValue,
  type UserSettingsView,
} from "./settings-schema.ts";
import type { Interaction } from "./slack-app.ts";
import { huddleMixSources, type HuddleMixSource } from "./store.ts";

export {
  scrobbleServices,
  type ScrobbleService,
  type UserSettingsView,
} from "./settings-schema.ts";

/** What a modal's inputs hold, by block and then action ID. */
export type FormState = Interaction["state"];
type InputState = FormState[string][string];

// The option a select block holds, when it is one of `modes`.
export function selected<Mode extends string>(
  state: InputState | undefined,
  modes: readonly Mode[],
) {
  const value = state?.selected_option?.value as Mode | undefined;
  return value && modes.includes(value) ? value : undefined;
}

// Whether video mode's autoplay select is on, or undefined when it was not
// part of the submission.
export function videoAutoplaySelected(state: InputState | undefined) {
  const mode = selected(state, videoAutoplayModes);
  return mode && mode !== "off";
}

// Whether a single-option checkbox block is ticked, or undefined when the
// block was not part of the submission.
export function checked(state: InputState | undefined) {
  if (!state) return undefined;
  return (
    state.selected_options?.some((option) => option.value === "enabled") ??
    false
  );
}

// The settings modal's huddle mix checkboxes name the sources they offer in
// their action ID. Only those sources are saved, so a service the user had
// not connected keeps its choice for when they do, and a refreshed modal
// that offers a different set starts from the saved ticks rather than Slack
// carrying over the old ones.
const huddleMixActionPrefix = "sources:";

// The services a user scrobbles to, named in the checkboxes' action ID as the
// huddle mix sources are, so only the services the form offered are saved.
const scrobbleServicesPrefix = "services:";

// The choice a settings form makes for each huddle mix source it offered, or
// undefined when the checkboxes were not part of it.
export function submittedHuddleMixSources(
  block: Record<string, InputState> | undefined,
) {
  const [actionId, state] =
    Object.entries(block ?? {}).find(([actionId]) =>
      actionId.startsWith(huddleMixActionPrefix),
    ) ?? [];
  if (!actionId || !state) return undefined;
  const offered = new Set(
    actionId.slice(huddleMixActionPrefix.length).split(","),
  );
  const ticked = new Set(
    state.selected_options?.map((option) => option.value) ?? [],
  );
  return Object.fromEntries(
    huddleMixSources
      .filter((source) => offered.has(source))
      .map((source) => [source, ticked.has(source)]),
  ) as Partial<Record<HuddleMixSource, boolean>>;
}

// Channels is only on Settings opened from a DM, where the channel is one the
// user picks rather than the session's.
export const settingsTabs = [
  "you",
  "session",
  "channel",
  "channels",
  "host",
] as const;
export type SettingsTab = (typeof settingsTabs)[number];
const tabLabels: Record<SettingsTab, string> = {
  you: "You",
  session: "Session",
  channel: "Channel",
  channels: "Channels",
  host: "Host",
};
// Communism mode's session is everyone's.
function tabLabel(tab: SettingsTab, communism: boolean) {
  return communism && tab === "session" ? "Our session" : tabLabels[tab];
}
// Each tab's button is its own action, as Slack wants the IDs in a block to
// differ.
export const settingsTabActionPrefix = "settings_tab_";

export function settingsTabFromAction(actionId: string) {
  const tab = actionId.slice(settingsTabActionPrefix.length);
  return actionId.startsWith(settingsTabActionPrefix) &&
    settingsTabs.includes(tab as SettingsTab)
    ? (tab as SettingsTab)
    : undefined;
}

// Inputs whose values never go into a draft, which Slack hands back to every
// later interaction with the modal. Settings no longer asks for a token
// itself, but a token form's state must not be carried either, and a preset
// is only ever a way to fill in the permissions. The Channels tab's channel
// is kept in the metadata instead.
const undraftedBlocks = new Set([
  "listenbrainz_token",
  "permission_preset",
  "settings_channel",
]);

// Inputs whose block IDs change when Settings refills them, which the form
// reads back under their usual ID.
const versionedBlocks = [
  "permissions",
  "permissions_playback",
  "permission_preset",
];

// Slack takes at most 10 options in one set of checkboxes, so the
// permissions are two: the queue's, and playback's and the session's, which
// the form reads back as one.
const playbackPermissions = new Set([
  "vote-skip",
  "skip",
  "pause",
  "volume",
  "configure-settings",
  "end-session",
]);

function versionedBlockId(blockId: string, revision: number) {
  return revision ? `${blockId}.${revision}` : blockId;
}

function unversionedBlockId(blockId: string) {
  const [base, revision] = blockId.split(".");
  return revision && versionedBlocks.includes(base!) ? base! : blockId;
}

/**
 * The meaningful part of a form, without the labels Slack echoes back, so a
 * draft of it fits in a modal's private metadata. Anything that is not a
 * form value is dropped, which also makes it safe to read one back.
 */
export function compactForm(state: unknown): FormState {
  const form: FormState = {};
  if (!isRecord(state)) return form;
  for (const [versionedId, block] of Object.entries(state)) {
    const blockId = unversionedBlockId(versionedId);
    if (undraftedBlocks.has(blockId.split(".")[0]!) || !isRecord(block))
      continue;
    for (const [actionId, value] of Object.entries(block)) {
      if (!isRecord(value)) continue;
      const input: InputState = {};
      if (typeof value.value === "string") input.value = value.value;
      if (typeof value.selected_user === "string")
        input.selected_user = value.selected_user;
      if (
        isRecord(value.selected_option) &&
        typeof value.selected_option.value === "string"
      )
        input.selected_option = { value: value.selected_option.value };
      if (Array.isArray(value.selected_options))
        input.selected_options = value.selected_options.flatMap((option) =>
          isRecord(option) && typeof option.value === "string"
            ? [{ value: option.value }]
            : [],
        );
      (form[blockId] ??= {})[actionId] = input;
    }
  }
  const playback = form.permissions_playback?.selected?.selected_options;
  const queue = form.permissions?.selected?.selected_options;
  if (playback && queue) queue.push(...playback);
  delete form.permissions_playback;
  return form;
}

function isRecord(value: unknown): value is Record<string, any> {
  return typeof value === "object" && value !== null && !Array.isArray(value);
}

/** What Settings keeps in its private metadata between interactions. */
export type SettingsMetadata = {
  sessionId?: string;
  hostId?: string;
  tab?: SettingsTab;
  // The channel picked on the Channels tab of Settings opened from a DM.
  channelId?: string;
  integrationPage: number;
  // How many times a preset has refilled the permissions.
  revision: number;
  // Edits not yet saved, from tabs no longer on screen.
  draft: FormState;
};

// Reads Settings' metadata, as Slack hands it back or as a dialog opened
// over Settings keeps it.
export function parseSettingsMetadata(metadata: unknown): SettingsMetadata {
  let parsed = metadata;
  if (typeof metadata === "string" || metadata === undefined)
    try {
      parsed = JSON.parse(metadata || "{}");
    } catch {
      parsed = {};
    }
  const value = isRecord(parsed) ? parsed : {};
  const page = value.integrationPage;
  return {
    ...(typeof value.sessionId === "string"
      ? { sessionId: value.sessionId }
      : {}),
    ...(typeof value.hostId === "string" ? { hostId: value.hostId } : {}),
    ...(settingsTabs.includes(value.tab) ? { tab: value.tab } : {}),
    ...(typeof value.channelId === "string" &&
    /^[CG][A-Z0-9]+$/.test(value.channelId)
      ? { channelId: value.channelId }
      : {}),
    integrationPage:
      typeof page === "number" && Number.isInteger(page) && page > 0 ? page : 0,
    revision:
      typeof value.revision === "number" &&
      Number.isInteger(value.revision) &&
      value.revision > 0
        ? value.revision
        : 0,
    draft: compactForm(value.draft),
  };
}

// The You tab's inputs, which no longer hold once the user's data is deleted.
const userFormBlocks = [
  "companion_channels",
  "huddle_mix",
  "session_scrobbling",
  "scrobbling_mode",
  "scrobble_own_tracks",
  "scrobble_to",
];

/**
 * The metadata of a dialog opened over Settings, carrying Settings' own to
 * redraw it with. A draft that would not fit is let go.
 */
export function dialogMetadata(sessionId: string, settings: unknown) {
  const metadata = JSON.stringify({ sessionId, settings });
  if (metadata.length <= metadataLimit || !isRecord(settings)) return metadata;
  return JSON.stringify({ sessionId, settings: { ...settings, draft: {} } });
}

/** The draft without the You tab's edits. */
export function withoutUserForm(draft: FormState): FormState {
  return Object.fromEntries(
    Object.entries(draft).filter(
      ([blockId]) => !userFormBlocks.includes(blockId),
    ),
  );
}

/** The draft with the inputs on screen, which are newer, laid over it. */
export function mergeForm(draft: FormState, state: FormState): FormState {
  return { ...draft, ...compactForm(state) };
}

// Slack refuses private metadata over this many characters.
const metadataLimit = 3000;

export const defaultUserSettings: UserSettingsView = {
  lastFmAvailable: false,
  lastFmConnected: false,
  lastFmEnabled: false,
  listenBrainzConnected: false,
  listenBrainzEnabled: false,
  huddleMixSources: ["added"],
  huddleMixUsable: ["added"],
  mode: "always",
  scrobbleOwnTracks: false,
  companionChannels: true,
  configured: false,
  sessionEnabled: false,
};

/** A session saved to the channel, as the Channel tab lists it. */
export type ChannelSaveView = {
  id: string;
  name: string;
  savedBy: string;
  savedAt: number;
  songs: number;
};

export type SettingsViewOptions = {
  sessionId: string;
  hostId?: string;
  tab?: SettingsTab;
  integrationPage: number;
  revision?: number;
  draft?: FormState;
  // A word on what just happened, shown once above the tab.
  notice?: string;
  // Whether the viewer can open Your data from here.
  yourData?: boolean;
  // What the viewer may change.
  access: {
    volume: boolean;
    configure: boolean;
    admin: boolean;
    endSession: boolean;
    saveDefaults: boolean;
    // Whether the viewer may turn the channel's auto join on or off.
    autoJoin: boolean;
    // Whether the viewer may turn HuddleFM off in the channel.
    block: boolean;
  };
  session: SessionSettingsView;
  user: UserSettingsView;
  // The viewer's Jellyfin servers, when Jellyfin is available.
  jellyfin?: { linked: number; needsLink: number };
  channel: {
    // Who saved the channel's defaults, when it has any.
    defaults?: { savedBy: string; savedAt: number };
    // The channel's saved sessions the viewer may delete.
    saves: ChannelSaveView[];
    // Who turned on joining every new huddle in the channel, when it is on.
    autoJoin?: { enabledBy: string; enabledAt: number };
  };
  // The Channels tab, on Settings opened from a DM.
  channels?: ChannelsView;
  integrations: { userId: string; requestId: string; permissions: string[] }[];
};

/**
 * A channel picked on the Channels tab, and what the viewer may change there.
 * The settings are only filled in for what they may change.
 */
export type ChannelsView = {
  channelId?: string;
  // What the viewer may change in the picked channel.
  manage: boolean;
  block: boolean;
  // Who turned HuddleFM off in the channel, when it is off.
  blocked?: { blockedBy: string; blockedAt: number };
  // The session running there, for whoever may turn HuddleFM off.
  session?: ActiveSessionView;
  autoJoin?: { enabledBy: string; enabledAt: number };
  defaults?: { savedBy: string; savedAt: number };
  saves: ChannelSaveView[];
};

/** A running session, as the Channels tab shows it. */
export type ActiveSessionView = {
  sessionId: string;
  hostId?: string;
  communism: boolean;
  // The people in the huddle, leaving out the bot.
  people: number;
  startedAt: number;
  track?: { title: string; artist: string };
};

/** The tabs the viewer has something on, in order. */
export function visibleSettingsTabs(
  options: Pick<SettingsViewOptions, "access" | "channel" | "channels">,
) {
  const { access, channel } = options;
  return settingsTabs.filter((tab) =>
    tab === "you"
      ? true
      : tab === "session"
        ? access.volume || access.configure || access.endSession
        : tab === "channel"
          ? access.saveDefaults ||
            access.autoJoin ||
            access.block ||
            channel.saves.length > 0
          : tab === "channels"
            ? Boolean(options.channels)
            : access.admin,
  );
}

// Settings opens on the session's settings for those who can change them,
// and on the viewer's own otherwise.
function activeTab(tabs: SettingsTab[], requested?: SettingsTab) {
  if (requested && tabs.includes(requested)) return requested;
  return tabs.includes("session") ? "session" : "you";
}

// A Slack date, which each viewer sees in their own time zone.
function slackDate(at: number, format = "{date_short_pretty}") {
  const seconds = Math.floor(at / 1000);
  const fallback = new Date(at).toISOString().slice(0, 10);
  return `<!date^${seconds}^${format}|${fallback}>`;
}

export function settingsView(options: SettingsViewOptions) {
  const { access } = options;
  const form = options.draft ?? {};
  const tabs = visibleSettingsTabs(options);
  const tab = activeTab(tabs, options.tab);
  const tabBlocks = when(
    tabs.length > 1,
    actions(
      "settings_tabs",
      tabs.map((item) =>
        button(
          `${settingsTabActionPrefix}${item}`,
          plain(tabLabel(item, options.session.communism)),
          {
            value: item,
            ...(item === tab ? { style: "primary" } : {}),
          },
        ),
      ),
    ),
  );
  const noticeBlocks = when(
    options.notice,
    context("settings_notice", options.notice ?? ""),
  );
  const content =
    tab === "you"
      ? youBlocks(options, form)
      : tab === "session"
        ? sessionBlocks(options, form)
        : tab === "channel"
          ? channelBlocks(options)
          : tab === "channels"
            ? channelsBlocks(options.channels!)
            : hostBlocks(options, form);
  // Last on the Host tab, as there is no going back from it.
  const communismBlocks = when(
    tab === "host" && access.admin && !options.session.communism,
    { type: "divider" },
    actions("communism_actions", [
      button("start_communism", plain("Start communism mode"), {
        style: "danger",
        value: options.sessionId,
        confirm: confirm(
          "Start communism mode?",
          "Everyone gets full control. Nobody can take over as host. This stays on until the session ends.",
          "Start",
        ),
      }),
    ]),
  );
  const integrationBlocks =
    tab === "host" && access.admin
      ? integrationSettingsBlocks({
          sessionId: options.sessionId,
          grants: options.integrations,
          maxBlocks:
            slackModalBlockLimit -
            tabBlocks.length -
            content.length -
            communismBlocks.length,
          page: options.integrationPage,
        })
      : [];
  const metadata = (draft: FormState) =>
    JSON.stringify({
      sessionId: options.sessionId,
      // Kept even when there is no host, so a host set while Settings is
      // open still makes it stale.
      hostId: options.hostId ?? "",
      tab,
      ...(options.channels?.channelId
        ? { channelId: options.channels.channelId }
        : {}),
      integrationPage: options.integrationPage,
      revision: options.revision ?? 0,
      draft,
    });
  // A draft too large to keep is let go rather than the modal refused.
  let privateMetadata = metadata(form);
  if (privateMetadata.length > metadataLimit) privateMetadata = metadata({});
  return {
    type: "modal",
    callback_id: "save_settings",
    private_metadata: privateMetadata,
    title: plain("HuddleFM settings"),
    submit: plain("Save"),
    close: plain("Cancel"),
    blocks: [
      ...tabBlocks,
      ...noticeBlocks,
      ...content,
      ...integrationBlocks,
      ...communismBlocks,
    ],
  };
}

// The action ID of each setting's input. Selects are `mode` and toggles
// `enabled` unless named here; the huddle mix and scrobbling checkboxes name
// what they offer after their prefix.
const actionIds: Record<string, string> = {
  volume: "percent",
  host: "user",
  permissions: "selected",
};
const offeringPrefixes: Record<string, string> = {
  huddle_mix: huddleMixActionPrefix,
  scrobble_to: scrobbleServicesPrefix,
};

function actionId(field: SettingField) {
  const prefix = offeringPrefixes[field.id];
  if (prefix && field.kind === "multi")
    return `${prefix}${field.options.map((option) => option.value).join(",")}`;
  return (
    actionIds[field.id] ??
    (field.kind === "toggle"
      ? "enabled"
      : field.kind === "user"
        ? "user"
        : "mode")
  );
}

/**
 * A setting's new value as Settings submits it, for whoever changes it
 * without the dialog: the form state of that field alone, so Settings
 * applies it and leaves the rest as they are.
 */
export function fieldFormState(
  field: SettingField,
  value: SettingFieldValue,
): FormState {
  const id = actionId(field);
  switch (field.kind) {
    case "select":
      return {
        [field.id]: { [id]: { selected_option: { value: String(value) } } },
      };
    case "number":
      return { [field.id]: { [id]: { value: String(value) } } };
    case "toggle":
      return {
        [field.id]: {
          [id]: {
            selected_options: value === true ? [{ value: "enabled" }] : [],
          },
        },
      };
    case "user":
      return { [field.id]: { [id]: { selected_user: String(value) } } };
    case "multi":
      return {
        [field.id]: {
          [id]: {
            selected_options: (Array.isArray(value) ? value : []).map(
              (option) => ({ value: String(option) }),
            ),
          },
        },
      };
  }
}

// What a draft holds for a setting, or undefined when it holds nothing
// that applies, read as each input reads back.
function draftValue(
  field: SettingField,
  form: FormState,
): SettingFieldValue | undefined {
  const block = form[field.id];
  if (!block) return undefined;
  switch (field.kind) {
    case "select": {
      const value = block[actionId(field)]?.selected_option?.value;
      if (value === undefined) return undefined;
      return field.options.some((option) => option.value === value)
        ? value
        : undefined;
    }
    case "number": {
      // Only a number Slack would take: tab switches don't check the range,
      // so one outside it would become the input's initial value.
      const value = block[actionId(field)]?.value?.trim();
      const number = Number(value);
      return value &&
        Number.isFinite(number) &&
        number >= field.min &&
        number <= field.max
        ? value
        : undefined;
    }
    case "toggle":
      return checked(block.enabled);
    case "user":
      return block.user?.selected_user;
    case "multi": {
      const prefix = offeringPrefixes[field.id];
      if (!prefix) {
        const ticked = block[actionId(field)]?.selected_options;
        if (!ticked) return undefined;
        const values = new Set(ticked.map((option) => option.value));
        return field.options
          .map((option) => option.value)
          .filter((value) => values.has(value));
      }
      // Only what the form offered is its choice; the rest keep theirs.
      const [offeredBy, state] =
        Object.entries(block).find(([id]) => id.startsWith(prefix)) ?? [];
      if (!offeredBy || !state) return undefined;
      const offered = new Set(offeredBy.slice(prefix.length).split(","));
      const ticked = new Set(
        state.selected_options?.map((option) => option.value) ?? [],
      );
      return field.options
        .map((option) => option.value)
        .filter((value) =>
          offered.has(value) ? ticked.has(value) : field.value.includes(value),
        );
    }
  }
}

// The settings the viewer may change, with the draft's edits in them.
function fieldsFor(options: SettingsViewOptions, form: FormState) {
  const { access, session, user } = options;
  const context = {
    access: {
      volume: access.volume,
      configure: access.configure,
      admin: access.admin,
    },
    session,
    user,
  };
  const overrides: Record<string, SettingFieldValue> = {};
  for (const field of settingFields(context)) {
    const value = draftValue(field, form);
    if (value !== undefined) overrides[field.id] = value;
  }
  return settingFields(context, overrides);
}

function settingInput(field: SettingField, revision: number) {
  const id = actionId(field);
  const options = { optional: field.optional, hint: field.hint };
  switch (field.kind) {
    case "select":
      return input(
        field.id,
        field.label,
        staticSelect(
          id,
          field.options.map((option) => ({
            text: plain(option.label),
            value: option.value,
            ...(option.description
              ? { description: plain(option.description) }
              : {}),
          })),
          field.value,
        ),
        options,
      );
    case "number":
      return input(
        field.id,
        field.label,
        {
          type: "number_input",
          action_id: id,
          is_decimal_allowed: true,
          min_value: String(field.min),
          max_value: String(field.max),
          initial_value: field.value,
        },
        options,
      );
    case "toggle":
      return input(
        field.id,
        field.label,
        toggle(id, field.text, field.value),
        options,
      );
    case "user":
      return input(
        field.id,
        field.label,
        {
          type: "users_select",
          action_id: id,
          ...(field.value ? { initial_user: field.value } : {}),
        },
        options,
      );
    case "multi": {
      const checkboxes = (blockId: string, label: string, values: string[]) => {
        const all = field.options
          .filter((option) => values.includes(option.value))
          .map((option) => ({
            text: plain(option.label),
            value: option.value,
          }));
        return input(
          blockId,
          label,
          {
            type: "checkboxes",
            action_id: id,
            options: all,
            initial_options: all.filter((option) =>
              field.value.includes(option.value),
            ),
          },
          options,
        );
      };
      const values = field.options.map((option) => option.value);
      if (field.id !== "permissions")
        return [checkboxes(field.id, field.label, values)];
      return [
        checkboxes(
          versionedBlockId(field.id, revision),
          `${field.label}, with the queue`,
          values.filter((value) => !playbackPermissions.has(value)),
        ),
        checkboxes(
          versionedBlockId("permissions_playback", revision),
          `${field.label}, with playback and the session`,
          values.filter((value) => playbackPermissions.has(value)),
        ),
      ];
    }
  }
}

// A tab's settings, each under the heading it starts, and the permissions
// after the presets that fill them in.
function settingBlocks(
  options: SettingsViewOptions,
  form: FormState,
  tab: SettingField["tab"],
) {
  const revision = options.revision ?? 0;
  return fieldsFor(options, form)
    .filter((field) => field.tab === tab)
    .flatMap((field) => [
      ...when(field.section, {
        type: "header",
        text: plain(field.section ?? ""),
      }),
      ...(field.kind === "multi" && field.presets
        ? [presetInput(field.presets, revision)]
        : []),
      ...[settingInput(field, revision)].flat(),
    ]);
}

// A preset fills in the checkboxes when picked. Slack keeps what an input
// showed across a redraw unless its block ID changes, so each fill gives
// both inputs new ones.
function presetInput(
  presets: { value: string; label: string }[],
  revision: number,
) {
  return {
    ...input(
      versionedBlockId("permission_preset", revision),
      "Start from a preset",
      {
        type: "static_select",
        action_id: "apply_permission_preset",
        placeholder: plain("Choose a preset"),
        options: presets.map((preset) => ({
          text: plain(preset.label),
          value: preset.value,
        })),
      },
      {
        optional: true,
        hint: "Fills in the permissions below. Save to apply.",
      },
    ),
    dispatch_action: true,
  };
}

function sessionBlocks(options: SettingsViewOptions, form: FormState) {
  const { access, sessionId: value } = options;
  return [
    ...settingBlocks(options, form, "session"),
    ...when(
      access.endSession,
      { type: "divider" },
      actions("session_actions", [
        // Ending asks in a dialog of its own rather than a confirmation,
        // which cannot carry the choice to save the session.
        button(
          "open_end_session",
          plain(options.session.communism ? "End our session" : "End session"),
          { style: "danger", value },
        ),
      ]),
    ),
  ];
}

// Whether the bot joins every new huddle in the channel by itself.
function autoJoinBlocks(
  value: string,
  autoJoin: { enabledBy: string; enabledAt: number } | undefined,
  blocked = false,
  where = "this channel",
) {
  return [
    { type: "header", text: plain("Auto join") },
    {
      type: "section",
      block_id: "channel_auto_join",
      text: {
        type: "mrkdwn",
        text: autoJoin
          ? `*On.* I join every new huddle in ${where}. Enabled by <@${autoJoin.enabledBy}> ${slackDate(autoJoin.enabledAt)}.${blocked ? " Paused while HuddleFM is off." : ""}`
          : `*Off.* Invite me to join a huddle in ${where}.`,
      },
      accessory: autoJoin
        ? button("disable_channel_auto_join", plain("Turn off"), { value })
        : button("enable_channel_auto_join", plain("Turn on"), {
            value,
            style: "primary",
            confirm: confirm(
              "Turn on auto join?",
              `I’ll join every new huddle in ${where} automatically.`,
              "Turn on",
            ),
          }),
    },
  ];
}

// The channel's saved sessions the viewer may delete.
function channelSaveBlocks(saves: ChannelSaveView[], where = "this channel") {
  return [
    ...when(saves.length, {
      type: "header",
      text: plain("Saved sessions"),
    }),
    ...saves.map((save) => ({
      type: "section",
      block_id: `channel_save_${save.id}`,
      text: {
        type: "mrkdwn",
        text: `*${escape(save.name)}*\n${songCount(save.songs)} · saved by <@${save.savedBy}> ${slackDate(save.savedAt)}`,
      },
      accessory: button("delete_channel_save", plain("Delete"), {
        style: "danger",
        value: save.id,
        confirm: confirm(
          "Delete saved session?",
          `Nobody in ${where} can load it again.`,
          "Delete",
        ),
      }),
    })),
  ];
}

// Turning HuddleFM off in the channel, which ends any session there, or back
// on.
function channelBlockBlocks(
  value: string,
  blocked: { blockedBy: string; blockedAt: number } | undefined,
  where = "this channel",
) {
  return [
    { type: "header", text: plain("HuddleFM in this channel") },
    {
      type: "section",
      block_id: "channel_block",
      text: {
        type: "mrkdwn",
        text: blocked
          ? `*Off.* <@${blocked.blockedBy}> disabled HuddleFM in ${where} ${slackDate(blocked.blockedAt)}.`
          : `*On.* Anyone in ${where} can start a session.`,
      },
      accessory: blocked
        ? button("unblock_channel", plain("Turn on"), {
            value,
            style: "primary",
          })
        : button("block_channel", plain("Turn off"), {
            value,
            style: "danger",
            confirm: confirm(
              "Turn off HuddleFM in this channel?",
              `This ends any session in ${where} and blocks new ones until a channel manager or workspace admin turns HuddleFM back on.`,
              "Turn off",
            ),
          }),
    },
  ];
}

function channelBlocks(options: SettingsViewOptions) {
  const { access, channel, sessionId: value } = options;
  const defaults = channel.defaults;
  const blocks = [
    ...when(access.autoJoin, ...autoJoinBlocks(value, channel.autoJoin)),
    ...when(
      access.saveDefaults,
      { type: "header", text: plain("Channel defaults") },
      context(
        "channel_defaults_saved",
        defaults
          ? `Saved by <@${defaults.savedBy}> ${slackDate(defaults.savedAt)}. Applies to new sessions here.`
          : "No channel defaults. New sessions use the standard settings.",
      ),
      actions("channel_defaults_actions", [
        button("save_channel_defaults", plain("Save current settings"), {
          value,
          confirm: confirm(
            "Save channel defaults?",
            `New sessions here will use these settings and permissions, including unsaved changes.${options.session.communism ? " They’ll start in Communism mode, which can’t be turned off." : ""}`,
            "Save",
          ),
        }),
        ...when(
          defaults,
          button("clear_channel_defaults", plain("Clear"), {
            value,
            confirm: confirm(
              "Clear channel defaults?",
              "New sessions here will use the standard settings.",
              "Clear",
            ),
          }),
        ),
      ]),
    ),
    ...channelSaveBlocks(channel.saves),
  ];
  // Last, as it ends the session, and set apart from anything above it.
  return [
    ...blocks,
    ...when(
      access.block,
      ...when(blocks.length, { type: "divider" }),
      ...channelBlockBlocks(value, undefined),
    ),
  ];
}

/** The action of the Channels tab's channel picker. */
export const pickChannelAction = "pick_settings_channel";

/** The Channels tab's button that ends the picked channel's session. */
export const endChannelSessionAction = "end_channel_session";

// The session running in the picked channel, with a way to end it.
function channelSessionBlock(
  session: ActiveSessionView | undefined,
  where: string,
) {
  if (!session)
    return context("channel_session_none", `No active session in ${where}.`);
  const { track, communism, hostId, people, startedAt } = session;
  const text = [
    "*Session running*",
    track
      ? `${escape(truncate(track.title, 200))} — ${escape(truncate(track.artist, 200))}`
      : "Nothing playing",
    [
      communism ? "Communism mode" : hostId ? `Host: <@${hostId}>` : "No host",
      `${people} ${people === 1 ? "person" : "people"}`,
      `started ${slackDate(startedAt, "{date_short_pretty} at {time}")}`,
    ].join(" · "),
  ].join("\n");
  return {
    ...section(text, "channel_session"),
    accessory: button(endChannelSessionAction, plain("End session"), {
      style: "danger",
      value: session.sessionId,
      confirm: confirm(
        "End session?",
        `This stops playback and ends the session in ${where}. Anyone there can start another unless you turn HuddleFM off.`,
        "End",
      ),
    }),
  };
}

// The Channels tab of Settings opened from a DM: a channel the user picks,
// and what they may change there. Changes apply at once, as the in-session
// Channel tab's do; Save only saves the You tab.
function channelsBlocks(channels: ChannelsView) {
  const { channelId } = channels;
  // Named for the channel, so Slack shows the one these settings are for
  // rather than keeping whatever was last picked in it.
  const picker = {
    type: "section",
    block_id: channelId ? `settings_channel.${channelId}` : "settings_channel",
    text: {
      type: "mrkdwn",
      text: "Choose a channel you manage.",
    },
    accessory: {
      type: "conversations_select",
      action_id: pickChannelAction,
      placeholder: plain("Pick a channel"),
      ...(channelId ? { initial_conversation: channelId } : {}),
      filter: {
        include: ["public", "private"],
        exclude_bot_users: true,
      },
    },
  };
  if (!channelId) return [picker];
  if (!channels.manage && !channels.block)
    return [
      picker,
      context(
        "settings_channel_denied",
        `Only channel managers for <#${channelId}> and workspace admins can change these settings.`,
      ),
    ];
  const value = channelId;
  const where = `<#${channelId}>`;
  const defaults = channels.defaults;
  return [
    picker,
    ...when(
      channels.block,
      ...channelBlockBlocks(value, channels.blocked, where),
      ...when(
        channels.session || !channels.blocked,
        channelSessionBlock(channels.session, where),
      ),
    ),
    ...when(
      channels.manage,
      ...autoJoinBlocks(
        value,
        channels.autoJoin,
        Boolean(channels.blocked),
        where,
      ),
      { type: "header", text: plain("Channel defaults") },
      context(
        "channel_defaults_saved",
        defaults
          ? `Saved by <@${defaults.savedBy}> ${slackDate(defaults.savedAt)} for new sessions in ${where}. To update these defaults, save new ones from Settings during a session there.`
          : `No defaults for ${where}. Save them from Settings during a session there.`,
      ),
      ...when(
        defaults,
        actions("channel_defaults_actions", [
          button("clear_channel_defaults", plain("Clear"), {
            value,
            confirm: confirm(
              "Clear channel defaults?",
              "New sessions here will use the standard settings.",
              "Clear",
            ),
          }),
        ]),
      ),
    ),
    ...channelSaveBlocks(channels.saves, where),
  ];
}

// Whether the form ticks each scrobbling service it offered, or undefined
// when the checkboxes were not part of it.
export function submittedScrobbleServices(
  block: Record<string, InputState> | undefined,
) {
  const [actionId, state] =
    Object.entries(block ?? {}).find(([actionId]) =>
      actionId.startsWith(scrobbleServicesPrefix),
    ) ?? [];
  if (!actionId || !state) return undefined;
  const offered = new Set(
    actionId.slice(scrobbleServicesPrefix.length).split(","),
  );
  const ticked = new Set(
    state.selected_options?.map((option) => option.value) ?? [],
  );
  return Object.fromEntries(
    scrobbleServices
      .filter((service) => offered.has(service))
      .map((service) => [service, ticked.has(service)]),
  ) as Partial<Record<ScrobbleService, boolean>>;
}

function hostBlocks(options: SettingsViewOptions, form: FormState) {
  // Communism mode has no host to change or permissions to hand out, and
  // lasts until the session ends; the tab only says so.
  return [
    ...when(
      options.session.communism,
      section(
        "☭ *Communism mode is on.* Everyone has full control. Nobody can take over as host until the session ends.",
        "communism_active",
      ),
    ),
    ...settingBlocks(options, form, "host"),
  ];
}

function youBlocks(options: SettingsViewOptions, form: FormState) {
  const { user: settings, sessionId: value } = options;
  const lastFm = settings.lastFmConnected
    ? `Connected as ${escape(settings.lastFmUsername ?? "unknown")}`
    : "Not connected";
  const listenBrainz = settings.listenBrainzConnected
    ? settings.listenBrainzUsername
      ? `Connected as ${escape(settings.listenBrainzUsername)}`
      : "Token saved"
    : "Not connected";
  return [
    ...settingBlocks(options, form, "you"),

    { type: "header", text: plain("Accounts") },
    ...when(settings.lastFmConnected || settings.lastFmAvailable, {
      type: "section",
      block_id: "lastfm_account",
      text: { type: "mrkdwn", text: `*Last.fm*\n${lastFm}` },
      accessory: settings.lastFmConnected
        ? button("disconnect_lastfm", plain("Disconnect"), {
            style: "danger",
            value,
            confirm: confirm(
              "Disconnect Last.fm?",
              "This deletes your saved login and stops Last.fm scrobbling.",
              "Disconnect",
            ),
          })
        : button("connect_lastfm", plain("Connect"), { value }),
    }),
    {
      type: "section",
      block_id: "listenbrainz_account",
      text: { type: "mrkdwn", text: `*ListenBrainz*\n${listenBrainz}` },
      accessory: settings.listenBrainzConnected
        ? button("disconnect_listenbrainz", plain("Remove"), {
            style: "danger",
            value,
            confirm: confirm(
              "Remove ListenBrainz token?",
              "This deletes your token and stops ListenBrainz scrobbling.",
              "Remove",
            ),
          })
        : button("open_listenbrainz_token", plain("Add token"), { value }),
    },
    ...when(options.jellyfin, {
      type: "section",
      block_id: "jellyfin_account",
      text: {
        type: "mrkdwn",
        text: `*Jellyfin*\n${jellyfinSummary(options.jellyfin ?? { linked: 0, needsLink: 0 })}`,
      },
      accessory: options.jellyfin?.linked
        ? button("jellyfin_view_servers", plain("View"), { value })
        : button("jellyfin_open_link", plain("Link"), { value }),
    }),
    ...when(
      options.yourData,
      { type: "header", text: plain("Your data") },
      {
        type: "section",
        block_id: "your_data",
        text: {
          type: "mrkdwn",
          text: "View or delete your listening history and saved sessions.",
        },
        accessory: button("open_your_data", plain("Manage"), { value }),
      },
    ),
  ];
}

function jellyfinSummary(jellyfin: { linked: number; needsLink: number }) {
  if (!jellyfin.linked) return "Not linked";
  const linked = `${jellyfin.linked} ${jellyfin.linked === 1 ? "server" : "servers"} linked`;
  return jellyfin.needsLink
    ? `${linked} · ${jellyfin.needsLink} ${jellyfin.needsLink === 1 ? "needs" : "need"} linking again`
    : linked;
}

/** The form a ListenBrainz token is pasted into, over Settings. */
export function listenBrainzTokenView(sessionId: string, settings: unknown) {
  return {
    type: "modal",
    callback_id: "listenbrainz_token",
    private_metadata: dialogMetadata(sessionId, settings),
    title: plain("Connect ListenBrainz"),
    submit: plain("Connect"),
    close: plain("Cancel"),
    blocks: [
      section(
        "Paste your user token from <https://listenbrainz.org/settings/|your ListenBrainz settings>. HuddleFM checks it with ListenBrainz before saving it.",
      ),
      input("listenbrainz_token", "User token", {
        type: "plain_text_input",
        action_id: "value",
        placeholder: plain("Paste token"),
      }),
    ],
  };
}

/** A kind of song a user is kept with, as Your data lists and deletes it. */
export const userSongKinds = ["added", "plays", "likes", "skips"] as const;
export type UserSongKind = (typeof userSongKinds)[number];
const userSongLabels: Record<UserSongKind, { title: string; effect: string }> =
  {
    added: {
      title: "Songs you added",
      effect:
        "Removes your name from finished songs and excludes them from the huddle mix. Playing and queued songs keep your name.",
    },
    plays: {
      title: "Songs you heard",
      effect: "The huddle mix forgets your listening history.",
    },
    likes: {
      title: "Songs you liked",
      effect: "Autoplay forgets your likes.",
    },
    skips: {
      title: "Songs you skipped",
      effect:
        "Autoplay forgets your skips. They still count in each huddle, anonymously.",
    },
  };

// Your data lists this many of the channel saves a user made, at most, so
// the modal stays within Slack's block limit.
const yourDataChannelSaveLimit = 40;

export type YourDataOptions = {
  sessionId: string;
  // The metadata of Settings under Your data, kept to redraw it.
  settings?: unknown;
  notice?: string;
  added: { count: number; recent: { title: string; artist: string }[] };
  plays: YourDataOptions["added"];
  likes: YourDataOptions["added"];
  skips: YourDataOptions["added"];
  scrobbles: number;
  saves: ChannelSaveView[];
  // Sessions the user saved to a channel, with the channel they are in.
  channelSaves: (ChannelSaveView & { channelId: string })[];
  // Jellyfin servers the user linked.
  jellyfinServers?: { name: string; host: string; linkedAt: number }[];
};

/** What HuddleFM keeps about the user, each kind with a way to delete it. */
export function yourDataView(options: YourDataOptions) {
  const deleteButton = (
    actionId: string,
    value: string,
    title: string,
    text: string,
  ) =>
    button(actionId, plain("Delete"), {
      style: "danger",
      value,
      confirm: confirm(title, text, "Delete"),
    });
  const saveBlock = (
    save: ChannelSaveView,
    actionId: string,
    where: string,
    effect: string,
  ) => ({
    type: "section",
    block_id: `${actionId}_${save.id}`,
    text: {
      type: "mrkdwn",
      text: `*${escape(save.name)}*${where}\n${songCount(save.songs)} · saved ${slackDate(save.savedAt)}`,
    },
    accessory: deleteButton(actionId, save.id, "Delete saved session?", effect),
  });
  const channelSaves = options.channelSaves.slice(0, yourDataChannelSaveLimit);
  const hidden = options.channelSaves.length - channelSaves.length;
  const songs = (kind: UserSongKind) => {
    const { count, recent } = options[kind];
    const label = userSongLabels[kind];
    const lines = recent.map(
      (song) => `${escape(song.title)} — ${escape(song.artist)}`,
    );
    const more = count > recent.length ? "\n…" : "";
    return {
      type: "section",
      block_id: `data_${kind}`,
      text: {
        type: "mrkdwn",
        text: `*${label.title}* · ${count}${lines.length ? `\n${lines.join("\n")}${more}` : ""}`,
      },
      ...(count
        ? {
            accessory: deleteButton(
              `delete_data_${kind}`,
              options.sessionId,
              `Delete ${label.title.toLowerCase()}?`,
              label.effect,
            ),
          }
        : {}),
    };
  };
  return {
    type: "modal",
    callback_id: "your_data",
    private_metadata: dialogMetadata(options.sessionId, options.settings),
    title: plain("Your data"),
    close: plain("Done"),
    blocks: [
      context(
        "data_about",
        "Deletions take effect immediately. HuddleFM also tracks which sessions you join and host. The audit log of who did what is never deleted.",
      ),
      ...when(options.notice, context("data_notice", options.notice ?? "")),
      { type: "header", text: plain("Saved sessions") },
      ...options.saves.map((save) =>
        saveBlock(save, "delete_own_save", "", "You can’t load it again."),
      ),
      ...channelSaves.map((save) =>
        saveBlock(
          save,
          "delete_my_channel_save",
          ` in <#${save.channelId}>`,
          "Nobody in the channel can load it again.",
        ),
      ),
      ...when(
        hidden > 0,
        context(
          "data_saves_more",
          `${hidden} more saved to channels. Delete them from Settings in those channels.`,
        ),
      ),
      ...when(
        !options.saves.length && !options.channelSaves.length,
        context("data_saves_none", "None."),
      ),
      { type: "header", text: plain("Listening") },
      ...userSongKinds.map(songs),
      {
        type: "section",
        block_id: "data_scrobbles",
        text: {
          type: "mrkdwn",
          text: `*Scrobbles* · ${options.scrobbles}\nPending and sent listens for Last.fm and ListenBrainz.`,
        },
        ...(options.scrobbles
          ? {
              accessory: deleteButton(
                "delete_data_scrobbles",
                options.sessionId,
                "Delete scrobbles?",
                "Pending listens won’t be sent. Last.fm and ListenBrainz keep any they’ve already received.",
              ),
            }
          : {}),
      },
      ...when(
        options.jellyfinServers?.length,
        { type: "header", text: plain("Jellyfin") },
        section(
          [
            ...(options.jellyfinServers ?? []).map(
              (server) =>
                `*${escape(server.name)}* · ${escape(server.host)} · linked ${slackDate(server.linkedAt)}`,
            ),
            "HuddleFM stores a login for each server. Unlink it in Settings › You.",
          ].join("\n"),
          "data_jellyfin",
        ),
      ),
      { type: "divider" },
      actions("data_everything", [
        button("delete_all_data", plain("Delete everything"), {
          style: "danger",
          value: options.sessionId,
          confirm: confirm(
            "Delete everything?",
            "This deletes your personal saves and listening history, disconnects Last.fm and ListenBrainz, unlinks Jellyfin, and resets your preferences. Channel saves stay until you delete them separately.",
            "Delete everything",
          ),
        }),
      ]),
    ],
  };
}
