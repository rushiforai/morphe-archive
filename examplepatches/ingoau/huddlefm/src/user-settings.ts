import type { AuditLog } from "./audit-log.ts";
import type { ChannelAccess } from "./channel-access.ts";
import {
  actions,
  button,
  escape,
  plain,
  section,
  songCount,
  truncate,
} from "./coordinator-ui.ts";
import { safeError as message } from "./error-message.ts";
import type { Jellyfin } from "./jellyfin.ts";
import { JellyfinUi } from "./jellyfin-ui.ts";
import type { logger } from "./logger.ts";
import type { RecommendationCatalog } from "./recommendations.ts";
import type { ScrobbleDispatcher } from "./scrobbling.ts";
import {
  changedSettings,
  settingsChanges,
  type Settings,
} from "./settings-diff.ts";
import type { SessionSettingsView } from "./settings-schema.ts";
import {
  checked,
  defaultUserSettings,
  dialogMetadata,
  endChannelSessionAction,
  listenBrainzTokenView,
  mergeForm,
  parseSettingsMetadata,
  pickChannelAction,
  selected,
  settingsTabFromAction,
  settingsView,
  submittedHuddleMixSources,
  submittedScrobbleServices,
  withoutUserForm,
  yourDataView,
  type ActiveSessionView,
  type ChannelsView,
  type FormState,
  type SettingsTab,
} from "./settings-view.ts";
import type { Interaction, SlackAppAdapter } from "./slack-app.ts";
import { allowChannelAction, allowHuddleAction } from "./session-limits.ts";
import { scrobblingModes, type SessionSave, type Store } from "./store.ts";

/**
 * Stands in for a session ID on Settings opened outside any session, from a
 * DM with the bot, so its dialogs and buttons find their way back here.
 */
export const personalSettingsId = "personal";

/** The button in the bot's DM reply that opens the user's own Settings. */
export const openPersonalSettingsAction = "open_personal_settings";

// What Your data calls each kind of record it deletes.
const deletedNouns = {
  added: ["song", "songs"],
  plays: ["play", "plays"],
  likes: ["like", "likes"],
  skips: ["skipped song", "skipped songs"],
  scrobbles: ["scrobble", "scrobbles"],
} as const;

export type UserDataKind =
  | "own_save"
  | "channel_save"
  | "added"
  | "plays"
  | "likes"
  | "skips"
  | "scrobbles"
  | "all";

/** The Your data buttons, by the kind of record each deletes. */
export const deleteDataActions: Record<string, UserDataKind> = {
  delete_own_save: "own_save",
  delete_my_channel_save: "channel_save",
  delete_data_added: "added",
  delete_data_plays: "plays",
  delete_data_likes: "likes",
  delete_data_skips: "skips",
  delete_data_scrobbles: "scrobbles",
  delete_all_data: "all",
};

/** What Your data shows about the user, apart from where it is opened. */
export function yourData(store: Store, userId: string) {
  const data = store.userData(userId);
  const save = (save: SessionSave) => ({
    id: save.id,
    name: save.name,
    savedBy: save.savedBy,
    savedAt: save.savedAt,
    songs: save.tracks.length,
  });
  return {
    added: data.added,
    plays: data.plays,
    likes: data.likes,
    skips: data.skips,
    scrobbles: data.scrobbles,
    saves: data.saves.map(save),
    channelSaves: data.channelSaves.map((item) => ({
      ...save(item),
      channelId: item.owner.id,
    })),
    jellyfinServers: store.jellyfinServers(userId).map((server) => ({
      name: server.name,
      host: URL.parse(server.baseUrl)?.host ?? server.baseUrl,
      linkedAt: server.linkedAt,
    })),
  };
}

/**
 * Deletes one kind of what is kept about the user, or all of it. Only ever
 * the user's own: each kind is looked up by their ID. Says how many records
 * went, and what to tell the user.
 */
export async function deleteUserData(
  services: {
    store: Store;
    jellyfinUi?: Pick<JellyfinUi, "forget">;
    wrapped?: { forget(userId: string): Promise<void> };
    /** Takes the user's name off songs running sessions have played. */
    forgetAdded?(userId: string): void;
  },
  userId: string,
  kind: UserDataKind,
  saveId: string,
) {
  const { store } = services;
  if (kind === "own_save" || kind === "channel_save") {
    const data = store.userData(userId);
    const save = (kind === "own_save" ? data.saves : data.channelSaves).find(
      (save) => save.id === saveId,
    );
    if (!save) return { count: 0, notice: "That save is unavailable." };
    store.deleteSessionSave(save.id);
    return { count: 1, notice: `Deleted “${escape(save.name)}”.` };
  }
  if (kind === "all") {
    // Both forget hooks read their rows synchronously before any await; start
    // them before store.forgetUser wipes all tables so no concurrent request
    // sees pre-forget state while external cleanup runs.
    const forgetJellyfin = services.jellyfinUi?.forget(userId);
    const forgetWrapped = services.wrapped?.forget(userId);
    store.forgetUser(userId);
    services.forgetAdded?.(userId);
    await Promise.all([forgetJellyfin, forgetWrapped]);
    return {
      count: 0,
      notice: "Deleted your data except sessions you saved to channels.",
    };
  }
  const count =
    kind === "added"
      ? store.forgetAddedTracks(userId)
      : kind === "plays"
        ? store.deleteUserPlays(userId)
        : kind === "likes"
          ? store.deleteUserLikes(userId)
          : kind === "skips"
            ? store.deleteUserSkips(userId)
            : store.deleteUserScrobbles(userId);
  // Before the slower cleanup below, or a recap posted meanwhile names them.
  if (kind === "added") services.forgetAdded?.(userId);
  if (
    kind === "plays" ||
    kind === "added" ||
    kind === "skips" ||
    kind === "likes"
  ) {
    if (services.wrapped) {
      await services.wrapped.forget(userId);
    } else {
      store.queueWrappedDeletionsForUser(userId);
    }
  }
  const [one, many] = deletedNouns[kind];
  return {
    count,
    notice:
      kind === "added"
        ? `Your name is off ${songCount(count)} you added.`
        : `Deleted ${count} ${count === 1 ? one : many}.`,
  };
}

/** The dialog that walks the user through authorizing Last.fm. */
export function lastFmLoginView(
  sessionId: string,
  settings: unknown,
  url: string,
) {
  return {
    type: "modal",
    callback_id: "lastfm_login",
    private_metadata: dialogMetadata(sessionId, settings),
    title: plain("Connect Last.fm"),
    close: plain("Cancel"),
    blocks: [
      section(
        "Approve HuddleFM on Last.fm, then come back and press Continue.",
      ),
      actions("lastfm_login_actions", [
        button("open_lastfm_authorization", plain("Authorize Last.fm"), {
          url,
        }),
        button("continue_lastfm", plain("Continue"), {
          style: "primary",
          value: sessionId,
        }),
      ]),
    ],
  };
}

/** The Last.fm dialog once the account is connected. */
export function lastFmConnectedView(username: string) {
  return {
    type: "modal",
    title: plain("Connect Last.fm"),
    close: plain("Done"),
    blocks: [section(`Connected as *${escape(username)}*.`)],
  };
}

// Settings outside a session has only the You tab, which reads nothing of a
// session but whether it plays music, for the huddle mix.
const noSession: SessionSettingsView = {
  mediaMode: "music",
  volume: 1,
  displayMode: "default",
  autoplayMode: "off",
  loopMode: "off",
  transitionMode: "none",
  duckingMode: "off",
  anchorEnabled: false,
  progressBar: false,
  communism: false,
  allowed: new Set(),
};

const noAccess = {
  volume: false,
  configure: false,
  admin: false,
  endSession: false,
  saveDefaults: false,
  autoJoin: false,
  block: false,
};

// The tabs of Settings opened from a DM.
const personalTabs: SettingsTab[] = ["you", "channels"];

function parseMetadata(metadata: string | undefined): Record<string, unknown> {
  try {
    const value = JSON.parse(metadata || "{}");
    return value && typeof value === "object" ? value : {};
  } catch {
    return {};
  }
}

type SettingsMetadata = ReturnType<typeof parseSettingsMetadata>;

/**
 * A user's own settings, opened from a DM with the bot rather than from a
 * session's player: scrobbling, the huddle mix, linked accounts and Your
 * data, with nothing that belongs to a session.
 */
/** What sessions running meanwhile hear of the user's own settings. */
export type SessionsHook = {
  /** The user changed their settings; whether scrobbling to a service began. */
  changed(userId: string, change: { scrobblingEnabled: boolean }): void;
  /** The user's scrobbling default is about to change. */
  keepScrobbling(userId: string): void;
  /** The user took their name off the songs they added. */
  addedForgotten?(userId: string): void;
  /** HuddleFM was turned off in a channel: its sessions end. */
  channelBlocked?(channelId: string, userId: string): Promise<void>;
  /** The session running now in a channel. */
  active?(channelId: string): ActiveSessionView | undefined;
  /**
   * Ends a session for someone whose right to was checked; whether it was
   * still running.
   */
  end?(sessionId: string, userId: string, reason: string): Promise<boolean>;
};

export class UserSettings {
  private jellyfinUi?: JellyfinUi;
  // How many times each Settings has moved to another tab or channel, so a
  // slower redraw for what it showed before can't pull it back.
  private moves = new Map<string, number>();

  constructor(
    private services: {
      slack: SlackAppAdapter;
      store: Store;
      scrobbling?: ScrobbleDispatcher;
      jellyfin?: Jellyfin;
      wrapped?: { forget(userId: string): Promise<void> };
      recommendations?: Pick<RecommendationCatalog, "refreshUser">;
      audit: AuditLog;
      log: typeof logger;
      /** The sessions the user may be in while changing these. */
      sessions?: SessionsHook;
      /** What the user may change about the channels they pick. */
      channelAccess?: Pick<ChannelAccess, "roles">;
    },
  ) {
    const { slack, store, jellyfin, log, audit } = services;
    if (jellyfin)
      this.jellyfinUi = new JellyfinUi({
        sessionId: personalSettingsId,
        slack,
        store,
        jellyfin,
        log,
        videoMode: () => false,
        canUse: () => true,
        notice: (userId, text) => this.notice(userId, text),
        // Nothing to queue onto outside a session; these dialogs only link.
        queue: async () => false,
        refreshSettings: async (userId, viewId, settings) => {
          await this.view(userId, parseSettingsMetadata(settings))
            .then((view) => slack.updateModal(viewId, undefined, view))
            .catch((error) =>
              log.debug(
                { event: "settings_refresh_failed", err: error },
                "Could not redraw Settings",
              ),
            );
        },
        audit: (event, userId, fields) => audit.record(event, userId, fields),
        serversChanged: (userId) => this.changed(userId),
      });
  }

  private changed(userId: string, scrobblingEnabled = false) {
    this.services.sessions?.changed(userId, { scrobblingEnabled });
  }

  /** Whether an interaction came from Settings opened outside a session. */
  handles(interaction: Interaction) {
    return (
      interaction.actionId === openPersonalSettingsAction ||
      interaction.actionId === allowChannelAction ||
      interaction.actionId === allowHuddleAction ||
      // Every dialog from it carries this in its metadata. A button's value
      // is no guide, as a value can be what someone typed in a session's.
      parseMetadata(interaction.metadata).sessionId === personalSettingsId
    );
  }

  async action(interaction: Interaction) {
    if (this.jellyfinUi?.handles(interaction))
      return this.jellyfinUi.action(interaction);
    if (interaction.type === "view_closed") {
      if (interaction.viewId) this.moves.delete(interaction.viewId);
      return;
    }
    if (interaction.type === "view_submission") {
      if (interaction.actionId === "listenbrainz_token")
        return this.listenBrainzTokenSubmission(interaction);
      if (interaction.actionId === "save_settings")
        return this.submission(interaction);
      return;
    }
    const kind = deleteDataActions[interaction.actionId];
    if (kind) return this.deleteData(interaction, kind);
    const tab = settingsTabFromAction(interaction.actionId);
    if (tab) return this.switchTab(interaction, tab);
    const handlers: Record<string, () => Promise<void>> = {
      [openPersonalSettingsAction]: () => this.open(interaction),
      [allowChannelAction]: () => this.allowChannel(interaction),
      [allowHuddleAction]: () => this.allowHuddle(interaction),
      [pickChannelAction]: () => this.pickChannel(interaction),
      [endChannelSessionAction]: () => this.endChannelSession(interaction),
      block_channel: () => this.setChannelBlock(interaction, true),
      unblock_channel: () => this.setChannelBlock(interaction, false),
      enable_channel_auto_join: () =>
        this.setChannelAutoJoin(interaction, true),
      disable_channel_auto_join: () =>
        this.setChannelAutoJoin(interaction, false),
      clear_channel_defaults: () => this.clearChannelDefaults(interaction),
      delete_channel_save: () => this.deleteChannelSave(interaction),
      connect_lastfm: () => this.lastFmModal(interaction),
      continue_lastfm: () => this.continueLastFm(interaction),
      disconnect_lastfm: () => this.disconnect(interaction, "lastfm"),
      disconnect_listenbrainz: () =>
        this.disconnect(interaction, "listenbrainz"),
      open_listenbrainz_token: () => this.listenBrainzTokenModal(interaction),
      open_your_data: () => this.openYourData(interaction),
    };
    await handlers[interaction.actionId]?.();
  }

  close() {
    this.jellyfinUi?.close();
  }

  private async view(
    userId: string,
    context: Partial<SettingsMetadata> & { notice?: string } = {},
  ) {
    const { scrobbling } = this.services;
    const tab =
      context.tab && personalTabs.includes(context.tab) ? context.tab : "you";
    return settingsView({
      sessionId: personalSettingsId,
      tab,
      integrationPage: 0,
      ...(context.revision === undefined ? {} : { revision: context.revision }),
      ...(context.draft ? { draft: context.draft } : {}),
      ...(context.notice ? { notice: context.notice } : {}),
      access: noAccess,
      session: noSession,
      user: scrobbling?.settings(userId) ?? defaultUserSettings,
      ...(this.jellyfinUi ? { jellyfin: this.jellyfinUi.summary(userId) } : {}),
      yourData: true,
      channel: { saves: [] },
      ...(this.services.channelAccess
        ? { channels: await this.channelsView(userId, context.channelId) }
        : {}),
      integrations: [],
    });
  }

  // The Channels tab's channel, with what the user may change there looked
  // up afresh each time it is drawn.
  private async channelsView(
    userId: string,
    channelId: string | undefined,
  ): Promise<ChannelsView> {
    const { store, channelAccess } = this.services;
    if (!channelId || !channelAccess)
      return { manage: false, block: false, saves: [] };
    const roles = await channelAccess.roles(channelId, userId);
    const blocked = roles.block ? store.channelBlock(channelId) : undefined;
    const session = roles.block
      ? this.services.sessions?.active?.(channelId)
      : undefined;
    const autoJoin = roles.manage
      ? store.channelAutoJoin(channelId)
      : undefined;
    const defaults =
      roles.manage && store.channelDefaults(channelId)
        ? store.channelDefaultsSaved(channelId)
        : undefined;
    return {
      channelId,
      ...roles,
      ...(blocked ? { blocked } : {}),
      ...(session ? { session } : {}),
      ...(autoJoin ? { autoJoin } : {}),
      ...(defaults ? { defaults } : {}),
      // A manager may delete any of the channel's saves, as in a session.
      saves: roles.manage
        ? store
            .sessionSaves([{ type: "channel", id: channelId }])
            .map((save) => ({
              id: save.id,
              name: save.name,
              savedBy: save.savedBy,
              savedAt: save.savedAt,
              songs: save.tracks.length,
            }))
        : [],
    };
  }

  // The Settings an interaction came from, with the inputs on screen laid
  // over its draft. A dialog opened over Settings carries Settings' own.
  private context(interaction: Interaction): SettingsMetadata {
    const parent = parseMetadata(interaction.metadata).settings;
    if (parent) return parseSettingsMetadata(parent);
    const metadata = parseSettingsMetadata(interaction.metadata);
    return { ...metadata, draft: mergeForm(metadata.draft, interaction.state) };
  }

  private metadata(interaction: Interaction) {
    const context = this.context(interaction);
    return {
      sessionId: personalSettingsId,
      hostId: "",
      tab: context.tab ?? "you",
      ...(context.channelId ? { channelId: context.channelId } : {}),
      integrationPage: 0,
      revision: context.revision,
      draft: context.draft,
    };
  }

  private async redraw(
    interaction: Interaction,
    viewId: string | undefined,
    change: {
      notice?: string;
      draft?: FormState;
      tab?: SettingsTab;
      channelId?: string;
    } = {},
    // Whether the redraw is still wanted once it is drawn.
    current: () => boolean = () => true,
  ) {
    if (!viewId) return;
    const view = await this.view(interaction.userId, {
      ...this.context(interaction),
      ...change,
    });
    if (!current()) return;
    await this.services.slack.updateModal(
      viewId,
      viewId === interaction.viewId ? interaction.viewHash : undefined,
      view,
    );
  }

  // Outside a session there is no thread to answer in, so it's a DM.
  private async notice(userId: string, text: string) {
    await this.services.slack
      .dm(userId, text)
      .catch((error) =>
        this.services.log.warn(
          { event: "personal_settings_notice_failed", userId, err: error },
          "Could not tell the user about their settings",
        ),
      );
  }

  private async open(interaction: Interaction) {
    if (!interaction.triggerId) return;
    // Nothing to look up on the You tab, so it opens before the trigger ID
    // expires.
    await this.services.slack.modal(
      interaction.triggerId,
      await this.view(interaction.userId),
    );
  }

  // Moves Settings to another tab or channel; whether it is still there.
  private move(viewId: string) {
    const moves = (this.moves.get(viewId) ?? 0) + 1;
    this.moves.delete(viewId);
    this.moves.set(viewId, moves);
    // Settings closed without saying so leave theirs behind; the oldest go.
    if (this.moves.size > 500)
      this.moves.delete(this.moves.keys().next().value!);
    return this.unmoved(viewId);
  }

  // Whether Settings is still where it is now, once something slow is done.
  private unmoved(viewId = "") {
    const moves = this.moves.get(viewId);
    return () => this.moves.get(viewId) === moves;
  }

  private async switchTab(interaction: Interaction, tab: SettingsTab) {
    const { viewId } = interaction;
    if (!viewId || !personalTabs.includes(tab)) return;
    await this.redraw(interaction, viewId, { tab }, this.move(viewId));
  }

  private async pickChannel(interaction: Interaction) {
    const channelId = interaction.value;
    const { viewId } = interaction;
    if (!viewId || !/^[CG][A-Z0-9]+$/.test(channelId)) return;
    await this.redraw(
      interaction,
      viewId,
      { tab: "channels", channelId },
      this.move(viewId),
    );
  }

  // The channel the Channels tab has picked, if the user may still change
  // what they pressed, saying why not otherwise.
  private async pickedChannel(
    interaction: Interaction,
    role: "manage" | "block",
  ) {
    const { channelId } = this.context(interaction);
    if (!channelId || !this.services.channelAccess) return undefined;
    const unmoved = this.unmoved(interaction.viewId);
    const roles = await this.services.channelAccess.roles(
      channelId,
      interaction.userId,
    );
    if (roles[role]) return channelId;
    await this.redraw(
      interaction,
      interaction.viewId,
      {
        notice:
          role === "manage"
            ? `Only channel managers for <#${channelId}> can change that.`
            : `Only channel managers for <#${channelId}> and workspace admins can end sessions or turn HuddleFM on or off there.`,
      },
      unmoved,
    );
    return undefined;
  }

  private async setChannelBlock(interaction: Interaction, on: boolean) {
    // Turning it off ends the channel's session, which takes a while.
    const unmoved = this.unmoved(interaction.viewId);
    const channelId = await this.pickedChannel(interaction, "block");
    if (!channelId) return;
    const { store, audit, sessions } = this.services;
    store.setChannelBlock(channelId, on ? interaction.userId : undefined);
    audit.record(
      on ? "channel_block.enabled" : "channel_block.disabled",
      interaction.userId,
      { channelId, source: "personal_settings" },
    );
    if (on) await sessions?.channelBlocked?.(channelId, interaction.userId);
    await this.redraw(
      interaction,
      interaction.viewId,
      {
        notice: on
          ? `HuddleFM is off in <#${channelId}>.`
          : `HuddleFM is back on in <#${channelId}>.`,
      },
      unmoved,
    );
  }

  // Ends the session the Channels tab showed, and not one started since.
  private async endChannelSession(interaction: Interaction) {
    const unmoved = this.unmoved(interaction.viewId);
    const channelId = await this.pickedChannel(interaction, "block");
    if (!channelId) return;
    const { sessions, channelAccess } = this.services;
    const { userId, viewId, value: sessionId } = interaction;
    let ended = false;
    if (sessions?.active?.(channelId)?.sessionId === sessionId) {
      const manager = (await channelAccess?.roles(channelId, userId))?.manage;
      ended =
        (await sessions.end?.(
          sessionId,
          userId,
          `ended by a ${manager ? "channel manager" : "workspace admin"}`,
        )) ?? false;
    }
    await this.redraw(
      interaction,
      viewId,
      {
        // One that lost its connection comes back, so it can't be said to be
        // over.
        notice: ended
          ? `Ended the session in <#${channelId}>.`
          : "That session isn’t running. If it’s reconnecting, reopen Settings shortly to end it.",
      },
      unmoved,
    );
  }

  private async setChannelAutoJoin(interaction: Interaction, on: boolean) {
    const channelId = await this.pickedChannel(interaction, "manage");
    if (!channelId) return;
    this.services.store.setChannelAutoJoin(
      channelId,
      on ? interaction.userId : undefined,
    );
    this.services.audit.record(
      on ? "channel_auto_join.enabled" : "channel_auto_join.disabled",
      interaction.userId,
      { channelId, source: "personal_settings" },
    );
    await this.redraw(interaction, interaction.viewId, {
      notice: on
        ? `Auto join is on. I’ll join every new huddle in <#${channelId}>.`
        : `Auto join is off. I’ll join huddles in <#${channelId}> when invited.`,
    });
  }

  private async clearChannelDefaults(interaction: Interaction) {
    const channelId = await this.pickedChannel(interaction, "manage");
    if (!channelId) return;
    this.services.store.clearChannelDefaults(channelId);
    this.services.audit.record("channel_defaults.cleared", interaction.userId, {
      channelId,
      source: "personal_settings",
    });
    await this.redraw(interaction, interaction.viewId, {
      notice: `Restored the default settings for new sessions in <#${channelId}>.`,
    });
  }

  private async deleteChannelSave(interaction: Interaction) {
    const channelId = await this.pickedChannel(interaction, "manage");
    if (!channelId) return;
    const { store, audit } = this.services;
    const save = store
      .sessionSaves([{ type: "channel", id: channelId }])
      .find((save) => save.id === interaction.value);
    if (save) {
      store.deleteSessionSave(save.id);
      audit.record("session.save_deleted", interaction.userId, {
        ownerType: save.owner.type,
        ownerId: save.owner.id,
        saveId: save.id,
        name: save.name,
        songs: save.tracks.length,
        source: "personal_settings",
      });
    }
    await this.redraw(interaction, interaction.viewId, {
      notice: save
        ? `Deleted “${escape(save.name)}”.`
        : "That save is unavailable.",
    });
  }

  // The button on a refusal in a channel HuddleFM is off in, which turns it
  // back on for whoever may.
  private async allowChannel(interaction: Interaction) {
    const { store, audit, channelAccess, slack, log } = this.services;
    const channelId = interaction.value;
    if (!channelAccess || !/^[CG][A-Z0-9]+$/.test(channelId)) return;
    const roles = await channelAccess.roles(channelId, interaction.userId);
    const text = !roles.block
      ? `Only channel managers for <#${channelId}> and workspace admins can turn HuddleFM back on.`
      : `HuddleFM is back on in <#${channelId}>. Invite me or mention me in the huddle thread.`;
    if (roles.block && store.channelBlock(channelId)) {
      store.setChannelBlock(channelId, undefined);
      audit.record("channel_block.disabled", interaction.userId, {
        channelId,
        source: "refusal",
      });
    }
    const reply = interaction.responseUrl
      ? slack.replaceOriginal(interaction.responseUrl, text)
      : this.notice(interaction.userId, text);
    await reply.catch((error) =>
      log.warn(
        { event: "allow_channel_reply_failed", channelId, err: error },
        "Could not answer turning HuddleFM back on",
      ),
    );
  }

  // The button on a refusal in a huddle HuddleFM was kept out of, which lets
  // it back in for whoever may turn it off and on in the huddle's channel.
  private async allowHuddle(interaction: Interaction) {
    const { store, audit, channelAccess, slack, log } = this.services;
    const callId = interaction.value;
    if (!channelAccess || !callId) return;
    const block = store.huddleBlock(callId);
    const roles = block
      ? await channelAccess.roles(block.channelId, interaction.userId)
      : undefined;
    const text = !block
      ? "That huddle is already unblocked. Invite me or mention me in the huddle thread."
      : !roles?.block
        ? `Only channel managers for <#${block.channelId}> and workspace admins can remove the block.`
        : "Block removed. Invite me or mention me in the huddle thread.";
    if (block && roles?.block) {
      store.setHuddleBlock(callId, undefined);
      audit.record("huddle_block.removed", interaction.userId, {
        channelId: block.channelId,
        callId,
        blockedBy: block.blockedBy,
      });
    }
    const reply = interaction.responseUrl
      ? slack.replaceOriginal(interaction.responseUrl, text)
      : this.notice(interaction.userId, text);
    await reply.catch((error) =>
      log.warn(
        { event: "allow_huddle_reply_failed", callId, err: error },
        "Could not answer removing a huddle block",
      ),
    );
  }

  private snapshot(userId: string): Settings {
    const { scrobbling } = this.services;
    if (!scrobbling) return {};
    const settings = scrobbling.settings(userId);
    return {
      scrobblingMode: settings.mode,
      scrobbleOwnTracks: settings.scrobbleOwnTracks,
      huddleMixSources: settings.huddleMixSources,
      companionChannels: settings.companionChannels,
      lastFmScrobbling: settings.lastFmEnabled,
      listenBrainzScrobbling: settings.listenBrainzEnabled,
      listenBrainzConnected: settings.listenBrainzConnected,
    };
  }

  private audit(userId: string, source: string, previous: Settings) {
    const changes = settingsChanges(previous, this.snapshot(userId));
    this.services.audit.record("settings.changed", userId, {
      source,
      changed: changedSettings(changes),
      changes,
    });
    this.services.store.incrementUsage("settings");
  }

  private async submission(interaction: Interaction) {
    const { scrobbling, log } = this.services;
    if (!scrobbling) return;
    const { userId } = interaction;
    const state = this.context(interaction).draft;
    const previous = this.snapshot(userId);
    let newlyEnabled = false;
    try {
      const settings = scrobbling.settings(userId);
      // Saved before anything that calls out and can fail.
      const companionChannels = checked(state.companion_channels?.enabled);
      if (
        companionChannels !== undefined &&
        companionChannels !== settings.companionChannels
      )
        scrobbling.setCompanionChannels(userId, companionChannels);
      const mode = selected(state.scrobbling_mode?.mode, scrobblingModes);
      if (mode && mode !== settings.mode) {
        // It's the default for new huddles, so one going on stays as it is.
        this.services.sessions?.keepScrobbling(userId);
        scrobbling.setMode(userId, mode);
      }
      const ownTracks = checked(state.scrobble_own_tracks?.enabled);
      if (
        ownTracks !== undefined &&
        settings.configured &&
        ownTracks !== settings.scrobbleOwnTracks
      )
        scrobbling.setScrobbleOwnTracks(userId, ownTracks);
      const services = submittedScrobbleServices(state.scrobble_to);
      if (services?.lastfm !== undefined && settings.lastFmConnected) {
        newlyEnabled ||= services.lastfm && !settings.lastFmEnabled;
        scrobbling.setLastFmEnabled(userId, services.lastfm);
      }
      if (
        services?.listenbrainz !== undefined &&
        settings.listenBrainzConnected
      ) {
        newlyEnabled ||= services.listenbrainz && !settings.listenBrainzEnabled;
        await scrobbling.setListenBrainz(
          userId,
          undefined,
          services.listenbrainz,
        );
      }
      const sources = submittedHuddleMixSources(state.huddle_mix);
      if (sources) scrobbling.setHuddleMixSources(userId, sources);
    } catch (error) {
      log.error(
        { event: "scrobbling_settings_failed", userId, err: error },
        "Could not change scrobbling settings",
      );
      await this.notice(userId, message(error));
    }
    this.changed(userId, newlyEnabled);
    this.audit(userId, "modal", previous);
  }

  private async lastFmModal(interaction: Interaction) {
    const { scrobbling, slack, log } = this.services;
    if (!scrobbling || !interaction.triggerId) return;
    try {
      const url = await scrobbling.beginLastFm(interaction.userId);
      await slack.pushModal(
        interaction.triggerId,
        lastFmLoginView(personalSettingsId, this.metadata(interaction), url),
      );
    } catch (error) {
      log.error(
        {
          event: "lastfm_auth_start_failed",
          userId: interaction.userId,
          err: error,
        },
        "Could not start Last.fm authorization",
      );
      await this.notice(
        interaction.userId,
        `Could not start Last.fm login: ${message(error)}`,
      );
    }
  }

  private async continueLastFm(interaction: Interaction) {
    const { scrobbling, slack, log } = this.services;
    if (!scrobbling) return;
    try {
      const username = await scrobbling.finishLastFm(interaction.userId);
      this.changed(interaction.userId, true);
      if (interaction.viewId && interaction.viewHash)
        await slack.updateModal(
          interaction.viewId,
          interaction.viewHash,
          lastFmConnectedView(username),
        );
      await this.redraw(interaction, interaction.previousViewId);
    } catch (error) {
      log.error(
        { event: "lastfm_auth_failed", userId: interaction.userId, err: error },
        "Could not finish Last.fm authorization",
      );
      await this.notice(
        interaction.userId,
        `Last.fm login is not complete: ${message(error)}`,
      );
    }
  }

  private async disconnect(
    interaction: Interaction,
    service: "lastfm" | "listenbrainz",
  ) {
    const { scrobbling } = this.services;
    if (!scrobbling) return;
    if (service === "lastfm") scrobbling.disconnectLastFm(interaction.userId);
    else scrobbling.disconnectListenBrainz(interaction.userId);
    this.changed(interaction.userId);
    if (interaction.viewHash)
      await this.redraw(interaction, interaction.viewId);
  }

  private async listenBrainzTokenModal(interaction: Interaction) {
    if (!this.services.scrobbling || !interaction.triggerId) return;
    await this.services.slack.pushModal(
      interaction.triggerId,
      listenBrainzTokenView(personalSettingsId, this.metadata(interaction)),
    );
  }

  // The token form closes when submitted, so Settings under it says how
  // checking the token went.
  private async listenBrainzTokenSubmission(interaction: Interaction) {
    const { scrobbling, log } = this.services;
    if (!scrobbling) return;
    const { userId } = interaction;
    const token = interaction.state.listenbrainz_token?.value?.value?.trim();
    if (!token) return;
    let notice: string;
    try {
      const previous = this.snapshot(userId);
      const wasEnabled = scrobbling.settings(userId).listenBrainzEnabled;
      const username = await scrobbling.setListenBrainz(userId, token, true);
      this.changed(userId, !wasEnabled);
      notice = `ListenBrainz connected${username ? ` as ${escape(username)}` : ""}.`;
      this.audit(userId, "listenbrainz_token", previous);
    } catch (error) {
      log.warn(
        { event: "listenbrainz_connect_failed", userId, err: error },
        "Could not connect ListenBrainz",
      );
      notice = `ListenBrainz was not connected: ${escape(truncate(message(error), 500))}`;
    }
    if (interaction.previousViewId)
      await this.redraw(interaction, interaction.previousViewId, { notice });
    else await this.notice(userId, notice);
  }

  private yourDataView(
    userId: string,
    settings: ReturnType<UserSettings["metadata"]>,
    notice?: string,
  ) {
    return yourDataView({
      sessionId: personalSettingsId,
      settings,
      ...(notice ? { notice } : {}),
      ...yourData(this.services.store, userId),
    });
  }

  private async openYourData(interaction: Interaction) {
    if (!interaction.triggerId) return;
    await this.services.slack.pushModal(
      interaction.triggerId,
      this.yourDataView(interaction.userId, this.metadata(interaction)),
    );
  }

  private async deleteData(interaction: Interaction, kind: UserDataKind) {
    const { store, audit, recommendations, scrobbling, slack } = this.services;
    const { userId } = interaction;
    const { count, notice } = await deleteUserData(
      {
        store,
        ...(this.jellyfinUi ? { jellyfinUi: this.jellyfinUi } : {}),
        ...(this.services.wrapped ? { wrapped: this.services.wrapped } : {}),
        forgetAdded: (userId) =>
          this.services.sessions?.addedForgotten?.(userId),
      },
      userId,
      kind,
      interaction.value,
    );
    audit.record("data.deleted", userId, {
      kind,
      ...(kind === "all" ? {} : { count }),
    });
    if (kind !== "own_save" && kind !== "channel_save")
      void recommendations?.refreshUser(userId);
    if (kind === "all") {
      scrobbling?.syncAnalyticsUser(userId);
      this.changed(userId);
    }
    // Settings under it would otherwise save back what was just deleted.
    const settings = this.metadata(interaction);
    if (kind === "all") settings.draft = withoutUserForm(settings.draft);
    if (interaction.viewId)
      await slack.updateModal(
        interaction.viewId,
        interaction.viewHash,
        this.yourDataView(userId, settings, notice),
      );
    if (interaction.previousViewId)
      await slack.updateModal(
        interaction.previousViewId,
        undefined,
        await this.view(userId, settings),
      );
  }
}
