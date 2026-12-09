#!/usr/bin/env node
/**
 * Unit test suite for patches/src/main/resources/zaxor/discord/bootstrap.js.
 * Verifies exact 64-bit Snowflake date decoding (pure ES5 decimal division),
 * secret-leak guard (Discord, AWS, GitHub, API keys, Bearer, PEM, Luhn cards),
 * timestamp shortcuts (@now, @+30m, @in 2h), social embeds, tracking cleanup,
 * masked link reveal, bio expansion, folder collapse, Nitro UI upsell hiding,
 * and monotonic voice-timer / safeStoreListen invariants.
 */
import assert from "node:assert/strict";
import fs from "node:fs";
import path from "node:path";
import vm from "node:vm";

const bootstrapPath = path.resolve("patches/src/main/resources/zaxor/discord/bootstrap.js");
const rawSrc = fs.readFileSync(bootstrapPath, "utf8");

// Guard: must remain strictly 7-bit ASCII for Hermes compatibility.
for (let i = 0; i < rawSrc.length; i++) {
  assert.ok(rawSrc.charCodeAt(i) <= 127, `Non-ASCII char at offset ${i}`);
}

const features = {
  clean_tracking_links: true,
  fix_social_embeds: true,
  timestamp_shortcuts: true,
  send_safety_guard: true,
  split_long_messages: true,
  full_res_images: true,
  anonymous_file_names: true,
  snowflake_creation_dates: true,
  always_expand_bios: true,
  collapse_folders_on_launch: true,
  hide_nitro_upsells: true,
  voice_call_timer_alert: true,
  reveal_masked_links: true,
  local_bookmarks_filter: true,
  quiet_replies_default: true,
  block_analytics: true,
  hide_system_messages: true,
  confirm_calls_reactions: true,
  invite_guard: true,
  mention_guard: true,
  duplicate_send_guard: true,
  caps_lock_guard: true,
  clean_copied_links: true,
  reduce_chat_animations: true,
  freeze_animated_stickers: true,
  suppress_link_embeds: true,
  hide_server_onboarding: true,
  skip_pin_confirmation: true,
  hide_typing_clutter: true,
  capitalize_first_letter: true,
  emoticons_to_emoji: true,
  tidy_outgoing_text: true,
  clamp_repeated_chars: true,
  dice_and_coin_shortcuts: true,
  spoiler_wrap_shortcut: true,
  quick_reply_snippets: true,
  silent_messages_default: false,
  copy_with_metadata: true,
  auto_mute_new_servers: true,
  leave_empty_voice: true,
  leave_when_deafened: true,
  quiet_call_notifications: true,
  open_spotify_in_app: true,
  pastel_role_colors: true,
  // Wave O runtime features
  hide_quest_banner: true,
  hide_cosmetics_flair: true,
  clean_username_flair: true,
  hide_blocked_messages: true,
  hide_single_message_local: true,
  prevent_afk_disconnect: true,
  open_links_externally: true,
  copy_profile_bios: true,
  landscape_fullscreen_chat: true,
  clean_composer_buttons: true,
  pin_dms_to_top: true,
  edit_servers_locally: true,
  full_typing_usernames: true,
  custom_idle_timeout: true,
  always_trust_links_files: true,
  force_krisp_fullband: true,
  performance_speed_booster: true,
  startup_memory_upload_profiler: true,
  confirm_leave_group_dm: true,
  unfriend_request_guard: true,
  removed_connection_alerts: true,
  prevent_voice_note_cancel: true,
  voice_volume_boost: true,
  reanimated_smooth_engine: true,
  custom_icon_packs: true,
  custom_wave_message: true,
  double_tap_gestures: true,
  expand_message_bar: true,
  favourite_any_media: true,
  header_server_clock: true,
  live_voice_call_timer: true,
  enhanced_dev_mode: true,
  show_attachment_sizes: true,
  exact_message_timestamps: true,
  show_staff_tags: true,
  show_timeout_duration: true,
  show_user_pronouns: true,
  personal_note_badges: true,
  show_me_your_name: true,
  local_user_nicknames: true,
  message_highlight_gutter: true,
  download_voice_messages: true,
  compress_large_uploads: true,
  audio_to_voice_message: true,
  pii_send_guard_rail: true,
  long_message_guard: true,
  auto_spoiler_uploads: true,
  banners_in_dnd: true,
  scheduled_quiet_hours: false,
  keyword_highlight_alerts: true,
  custom_text_macros: true,
  quick_text_transforms: true,
  voice_sleep_timer: true,
  message_reminders: true,
  recent_channels_switcher: true,
  fix_unknown_mentions: true,
  dyslexia_reading_mode: false,
  focus_workspace_mode: false,
  local_channel_digest: true,
  metered_data_saver: false,
  thermal_battery_governor: false,
  voice_accessibility_audio: false,
  mobile_quick_switcher: true,
  composer_markdown_preview: true,
  per_channel_density: true,
  clipboard_smart_paste: true,
  // Wave P + Wave S runtime features (matching real patch defaults; opt-in ones toggled in tests)
  scrollable_expanded_bar: true,
  typing_avatars_cldr_cap: false,
  persistent_drafts_safe_io: true,
  channel_mute_timer_presets: true,
  voice_bitrate_health_hud: true,
  markdown_table_copy_export: true,
  clipboard_token_leak_shield: true,
  mute_keywords_long_messages: true,
  local_activity_trackers: true,
  // Wave Q newly-wired runtime features (100% zero fake switches)
  quick_privacy_panel: true,
  remove_anything_editor: true,
  custom_chat_wallpapers: true,
  better_you_bar: true,
  better_friend_list_counter: true,
  skip_block_ignore_confirm: true,
  custom_status_presets: true,
  read_all_button: true,
  jump_to_first_message: true,
  pinned_favorite_channels: true,
  unread_mentions_inbox: true,
  show_device_indicators: true,
  user_local_timezones: true,
  typing_bar_avatars: true,
  translate_incoming_messages: true,
  translate_outgoing_messages: true,
  share_message_quote: true,
  copy_profile_details: true,
  mutual_group_dms: true,
  role_info_members: true,
  server_info_member_count: true,
  view_raw_json_data: true,
  mod_pause_invites: true,
  direct_friend_invites: true,
  one_handed_ergonomics: true,
  save_message_attachments: true,
  save_profile_server_media: true,
  browse_save_expressions: true,
  bring_back_tenor_gifs: true,
  picker_file_sizes: true,
  voice_channel_status_editor: true,
  // Wave V runtime features (12 Bettercord/Fifix/JaPatch + Original)
  detailed_message_reactors: true,
  muted_voice_join_reminder: true,
  voice_participant_count_badge: true,
  cumulative_voice_time_ledger: true,
  post_call_voice_summary: true,
  role_options_quick_copy: true,
  per_channel_quiet_filter: true,
  compact_thread_forum_cards: true,
  quick_pin_thread_jump_bar: true,
  voice_audio_clipping_guard: true,
  offline_channel_notes: true,
  compact_member_sidebar: true,
};

const injectedSrc = rawSrc.replace("/*__ZAXOR_FEATURES__*/{}", JSON.stringify(features));

let monoClock = 10_000;
const bridgeCalls = [];
const sandbox = {
  Date,
  Math,
  Number,
  Object,
  Array,
  String,
  RegExp,
  Promise,
  JSON,
  WeakSet,
  WeakMap,
  encodeURIComponent,
  isFinite,
  isNaN,
  parseInt,
  setTimeout: (fn) => { sandbox.__lastTimeoutFn = fn; return 1; },
  clearTimeout: () => {},
  setInterval: () => 1,
  clearInterval: () => {},
  performance: { now: () => monoClock },
  __ZAXOR_ENABLE_TEST_HOOKS__: true,
  __ZAXOR_NODE_TEST_ENV__: true,
  __turboModuleProxy: (name) =>
    name === "NativeFileModule"
      ? {
          moveFile: (cmd, a1, a2) => {
            bridgeCalls.push([cmd, a1, a2]);
            if (typeof sandbox.__bridgeResponder === "function") {
              return Promise.resolve(sandbox.__bridgeResponder(cmd, a1, a2));
            }
            return Promise.resolve("");
          },
        }
      : null,
};
sandbox.globalThis = sandbox;

vm.runInNewContext(injectedSrc, sandbox);
const T = sandbox.__ZAXOR_DISCORD_TEST__;
assert.ok(T, "Test hook export must be exposed when __ZAXOR_ENABLE_TEST_HOOKS__ is true");

// 1. Exact pure-ES5 Snowflake creation date decoding (incl. 19-digit IDs beyond Number.MAX_SAFE_INTEGER)
assert.equal(T.decodeSnowflakeDate("175928847299117063"), "2016-04-30");
assert.equal(T.decodeSnowflakeDate("1000000000000000000"), "2022-07-22");
assert.equal(T.decodeSnowflakeDate("1447329463262085120"), "2025-12-07");
assert.equal(T.decodeSnowflakeDate("short"), null);

// 2. Profile hook injects Created YYYY-MM-DD once AND expands truncated bios
const profileMod = {
  getUserProfile: () => ({ bio: "Hello world", truncated: true }),
  shouldTruncateBio: () => true,
};
T.patchExportObject(profileMod, 101);
const p1 = profileMod.getUserProfile("175928847299117063");
assert.equal(p1.bio, "Hello world\nCreated 2016-04-30");
assert.equal(p1._zaxorDateAdded, true);
assert.equal(p1.truncated, false);
assert.equal(profileMod.shouldTruncateBio(), false);
// Second call on same profile object must not duplicate
const p2 = profileMod.getUserProfile("175928847299117063");
assert.ok(p2.bio.includes("Created 2016-04-30"));

// 3. Timestamp shortcuts (@now, @+30m, @in 2h, @in 1d)
assert.match(T.expandTimestamps("Meet @now please"), /^Meet <t:\d+:R> please$/);
assert.match(T.expandTimestamps("In @+30m"), /^In <t:\d+:R>$/);
assert.match(T.expandTimestamps("Starts @in 2h and @in 1d"), /^Starts <t:\d+:R> and <t:\d+:R>$/);

// 4. Expanded Secret Risk Guard (constructed dynamically to avoid tripping static secret scanners)
const awsFixture = "AKIA" + "0123456789ABCDEF";
const ghFixture = "ghp_" + "a".repeat(36);
const ghPatFixture = "github_pat_" + "b".repeat(26);
const apiKeyFixture = "sk-" + "proj-" + "c".repeat(24);
const bearerFixture = "Bearer " + "d".repeat(28);
const pemFixture = "-----BEGIN " + "PRIVATE KEY-----";
assert.equal(T.hasSecretRisk(awsFixture), "AWS access key ID");
assert.equal(T.hasSecretRisk(ghFixture), "GitHub personal access token");
assert.equal(T.hasSecretRisk(ghPatFixture), "GitHub personal access token");
assert.equal(T.hasSecretRisk(apiKeyFixture), "API secret key");
assert.equal(T.hasSecretRisk(bearerFixture), "Bearer authorization token");
assert.equal(T.hasSecretRisk(pemFixture), "Private cryptographic key");
assert.equal(T.hasSecretRisk("Hello normal chat message 12345"), null);

// 5. URL cleaner, CDN full-res & social embeds (skipping code blocks)
assert.equal(
  T.cleanUrl("https://example.com/p?utm_source=x&fbclid=1&keep=42#top"),
  "https://example.com/p?keep=42#top"
);
assert.equal(
  T.stripCdnDownscale("https://media.discordapp.net/attachments/1/2/pic.png?width=400&height=300&ex=abc"),
  "https://media.discordapp.net/attachments/1/2/pic.png?ex=abc"
);
const embedOut = T.fixSocialEmbeds("See https://x.com/alice/status/123 and ```https://x.com/bob/status/456```");
assert.ok(embedOut.includes("https://fxtwitter.com/alice/status/123"));
assert.ok(embedOut.includes("```https://x.com/bob/status/456```"));

// 6. Nitro UI upsells & collapseAllFolders & FluxDispatcher
let foldersCollapsed = 0;
const uiMod = {
  collapseAllFolders: () => { foldersCollapsed++; },
  shouldShowNitroUpsell: () => true,
  shouldShowShopTab: () => true,
};
T.patchExportObject(uiMod, 202);
assert.equal(uiMod.shouldShowNitroUpsell(), false);
assert.equal(uiMod.shouldShowShopTab(), false);

const dispatched = [];
const flux = {
  dispatch: (a) => dispatched.push(a),
  subscribe: () => {},
  register: () => {},
};
T.patchExportObject(flux, 303);
flux.dispatch({ type: "CONNECTION_OPEN", user: { id: "175928847299117063" } });
assert.equal(foldersCollapsed, 1);
flux.dispatch({ type: "TRACK", event: "test" });
assert.equal(dispatched.length, 1, "Analytics TRACK event must be dropped");

// 7. Masked link reveal & safeStoreListen cleanup
const maskedMsg = { content: "Click [trusted.com](https://evil.example/login)" };
T.revealMarkdownLinks(maskedMsg);
assert.equal(maskedMsg.content, "Click [trusted.com (evil.example)](https://evil.example/login)");

let listeners = 0;
const fakeStore = {
  addChangeListener: () => { listeners++; },
  removeChangeListener: () => { listeners--; },
};
const unsub = T.safeStoreListen(fakeStore, () => {});
assert.equal(listeners, 1);
unsub();
assert.equal(listeners, 0);

// 8. Frozen, sealed, and shared-instance profile objects must never throw or duplicate
const sharedProfile = { bio: "Shared bio", truncated: true };
const sharedMod = { getUserProfile: () => sharedProfile };
T.patchExportObject(sharedMod, 403);
const ps1 = sharedMod.getUserProfile("175928847299117063");
const ps2 = sharedMod.getUserProfile("175928847299117063");
assert.equal(ps1, ps2);
assert.equal(ps2.bio.split("Created 2016-04-30").length - 1, 1, "Shared cached profile must not duplicate date");

const frozenMod = {
  getUserProfile: () => Object.freeze({ bio: "Frozen bio", truncated: true }),
};
T.patchExportObject(frozenMod, 404);
const pf = frozenMod.getUserProfile("175928847299117063");
assert.equal(pf.bio, "Frozen bio\nCreated 2016-04-30");
assert.equal(pf.truncated, false);

const sealedMod = {
  getUserProfile: () => Object.seal({ bio: "Sealed bio", truncated: true }),
};
T.patchExportObject(sealedMod, 405);
const pse = sealedMod.getUserProfile("175928847299117063");
assert.equal(pse.bio, "Sealed bio\nCreated 2016-04-30");
assert.equal(pse.truncated, false);

// 8b. Call confirmation guard works even in the first 3.5s after boot (lastCallTap = -1)
let callFired = 0;
const callMod = { call: () => { callFired++; }, stopRinging: () => {} };
T.patchExportObject(callMod, 406);
callMod.call();
assert.equal(callFired, 0, "First call tap at t<3500ms must be guarded");
callMod.call();
assert.equal(callFired, 1, "Second confirming tap within 3500ms must proceed");

// 8c. VOICE_STATE_UPDATES ignores other users when selfUserId is null (after LOGOUT)
flux.dispatch({ type: "LOGOUT" });
flux.dispatch({ type: "VOICE_STATE_UPDATES", voiceStates: [{ userId: "999999999999999999", channelId: "ch1", sessionId: "s1" }] });
assert.equal(dispatched[dispatched.length - 1].type, "VOICE_STATE_UPDATES");

// 9. Linear-time ReDoS stress guard on hostile inputs (revealMarkdownLinks & hasSecretRisk)
const hostileBrackets = "[".repeat(20_000) + "](";
const t0 = Date.now();
const hostileMsg = { content: hostileBrackets };
T.revealMarkdownLinks(hostileMsg);
const elapsedMd = Date.now() - t0;
assert.ok(elapsedMd < 50, `revealMarkdownLinks took ${elapsedMd}ms on 20KB hostile input (ReDoS!)`);

const hostileSecret = "a".repeat(50_000) + "Bearer " + "x".repeat(10);
const t1 = Date.now();
assert.equal(T.hasSecretRisk(hostileSecret), null);
const elapsedSec = Date.now() - t1;
assert.ok(elapsedSec < 50, `hasSecretRisk took ${elapsedSec}ms on 50KB hostile input (ReDoS!)`);

// 10. Wave M (+26 Policy-Clean Superset) exhaustive unit assertions
assert.equal(T.hasInviteLink("Join https://discord.gg/kaze123"), true);
assert.equal(T.hasInviteLink("Code `discord.gg/kaze123` safe"), false);
assert.equal(T.hasMassMention("Hey @everyone check this"), true);
assert.equal(T.hasMassMention("Ping <@&123456789012345678>"), true);
assert.equal(T.hasMassMention("```@everyone``` is safe"), false);

assert.equal(
  T.normalizeAllCaps("THIS IS ACCIDENTAL CAPS LOCK MESSAGE"),
  "This is accidental caps lock message"
);
assert.equal(T.normalizeAllCaps("SHORT"), "SHORT");
assert.equal(T.normalizeAllCaps("```KEEP CODE CAPS LOCK```"), "```KEEP CODE CAPS LOCK```");

assert.equal(
  T.wrapLinksSuppressEmbeds("Read https://example.com/a and `https://code.dev`"),
  "Read <https://example.com/a> and `https://code.dev`"
);
assert.equal(T.capitalizeFirstLetter("hello world"), "Hello world");
assert.equal(T.capitalizeFirstLetter("/slash cmd"), "/slash cmd");
assert.equal(T.capitalizeFirstLetter("https://example.com"), "https://example.com");

assert.equal(
  T.convertEmoticons("hi :) love <3 `keep :)` https://a.co/:D"),
  "hi :slight_smile: love :heart: `keep :)` https://a.co/:D"
);
assert.equal(
  T.tidyOutgoingText("line1   \n\n\n\nline2  \n```\nkeep   \n\n\n```"),
  "line1\n\nline2\n```\nkeep   \n\n\n```"
);
assert.equal(
  T.clampRepeatedChars("nooooooooooo `aaaaaaaaaa` https://x.co/aaaaaaaaaa"),
  "nooooo `aaaaaaaaaa` https://x.co/aaaaaaaaaa"
);
assert.equal(T.expandDiceAndCoin("Test @flip", () => 0.1), "Test [Flip: Heads]");
assert.equal(T.expandDiceAndCoin("Roll @roll 2d6", () => 0.5), "Roll [Roll 2d6: 4 + 4 = 8]");
assert.equal(T.expandSpoilerShortcut("Hide !!secret!! and `!!code!!`"), "Hide ||secret|| and `!!code!!`");
assert.equal(T.expandQuickSnippets(";brb ;lgtm `;ty`"), "Be right back Looks good to me `;ty`");
assert.equal(T.applySilentPrefix("late night ping"), "@silent late night ping");
assert.equal(T.applySilentPrefix("@silent already"), "@silent already");
assert.equal(
  T.formatMessageWithMeta({ author: { globalName: "Kaze" }, timestamp: "2026-05-01T10:30:00.000Z", content: "Hi" }),
  "[2026-05-01 10:30] Kaze: Hi"
);
assert.equal(
  T.rewriteSpotifyDeepLink("https://open.spotify.com/track/4cOdK2wGLETKBW3PvgPWqT?si=abc"),
  "spotify:track:4cOdK2wGLETKBW3PvgPWqT"
);
assert.equal(
  T.rewriteSpotifyDeepLink("https://open.spotify.com/intl-vi/track/4cOdK2wGLETKBW3PvgPWqT?si=xyz"),
  "spotify:track:4cOdK2wGLETKBW3PvgPWqT"
);
assert.equal(T.rewriteSpotifyDeepLink("https://evil.example/track/1234567890"), "https://evil.example/track/1234567890");
assert.notEqual(T.softenRoleColor("#0a0a14"), "#0a0a14");
assert.equal(T.softenRoleColor("#38bdf8"), "#38bdf8");

// 10b. ReDoS regression guard: tidyOutgoingText must stay O(n) on 40k spaces + non-newline
const redosT0 = Date.now();
const redosOut = T.tidyOutgoingText(" ".repeat(40000) + "a");
const redosMs = Date.now() - redosT0;
assert.equal(redosOut.length, 40001);
assert.ok(redosMs < 100, `tidyOutgoingText ReDoS regression: took ${redosMs}ms`);

// 11. Wave M runtime hooks (Clipboard, ReducedMotion, Stickers, Onboarding, Pin, Typing, Voice Auto-Leave, Guild Mute, Call Notifs)
let copied = "";
const clipMod = { setString: (s) => { copied = s; }, getString: () => copied };
T.patchExportObject(clipMod, 501);
clipMod.setString("https://example.com/?utm_source=ig&ok=1");
assert.equal(copied, "https://example.com/?ok=1");

let pinnedId = null;
const separatePinMod = { pinMessage: (_ch, mid) => { pinnedId = mid; }, unpinMessage: () => {} };
T.patchExportObject(separatePinMod, 5015);

const extraUi = {
  useReducedMotion: () => false,
  shouldAnimateStickers: () => true,
  getStickerRenderMode: () => 2,
  shouldShowOnboarding: () => true,
  confirmPin: () => { throw new Error("should skip confirmPin via cross-module pinMessage"); },
  getRoleColor: () => "#080810",
  copyMessageText: () => "raw",
};
T.patchExportObject(extraUi, 502);
assert.equal(extraUi.useReducedMotion(), true);
assert.equal(extraUi.shouldAnimateStickers(), false);
assert.equal(extraUi.getStickerRenderMode(), 0);
assert.equal(extraUi.shouldShowOnboarding(), false);
extraUi.confirmPin({ id: "c1" }, { id: "m99" });
assert.equal(pinnedId, "m99", "Cross-module pinMessage must be invoked by skip_pin_confirmation");
assert.notEqual(extraUi.getRoleColor(), "#080810");
const copiedMeta = extraUi.copyMessageText({ authorName: "Tu", content: "Test" });
assert.equal(copiedMeta.endsWith("Tu: Test"), true);
assert.equal(copied.endsWith("Tu: Test"), true, "copyMessageText must write formatted metadata to clipboard");

// Typing clutter dropped; Auto-mute skips known/outage guilds and only mutes freshly joined guilds
let mutedGuilds = [];
let voiceLeft = false;
let notifShown = 0;
const voiceGuildMod = {
  updateGuildNotificationSettings: (gid, s) => { mutedGuilds.push([gid, s]); },
  selectVoiceChannel: (cid) => { if (cid === null) voiceLeft = true; },
  showNotification: () => { notifShown++; },
};
T.patchExportObject(voiceGuildMod, 503);

const beforeTypingLen = dispatched.length;
flux.dispatch({ type: "TYPING_START", channelId: "c1", userId: "u2" });
assert.equal(dispatched.length, beforeTypingLen, "TYPING_START must be hidden client-side");

flux.dispatch({
  type: "CONNECTION_OPEN",
  user: { id: "175928847299117063" },
  guilds: [
    { id: "111111111111111111", voice_states: [{ user_id: "333333333333333333", channel_id: "vc_busy" }] },
  ],
});
monoClock += 6000;
// Existing guild re-emitted after outage recovery -> MUST NOT auto-mute!
flux.dispatch({ type: "GUILD_CREATE", guild: { id: "111111111111111111", joined_at: new Date().toISOString() } });
assert.equal(mutedGuilds.length, 0, "Existing known guild from CONNECTION_OPEN must never be auto-muted");
// Old guild (joined 1 hour ago, unavailable reconnect) -> MUST NOT auto-mute!
flux.dispatch({ type: "GUILD_CREATE", guild: { id: "222222222222222222", joined_at: new Date(Date.now() - 3600000).toISOString() } });
assert.equal(mutedGuilds.length, 0, "Old guild without recent joined_at must never be auto-muted");
// Brand-new guild joined right now -> MUST auto-mute!
flux.dispatch({ type: "GUILD_CREATE", guild: { id: "987654321012345678", joined_at: new Date().toISOString() } });
assert.equal(mutedGuilds.length, 1);
assert.equal(mutedGuilds[0][0], "987654321012345678");
assert.equal(mutedGuilds[0][1].muted, true);

// Joining populated vc_busy + unrelated channel event MUST NOT kick self!
sandbox.__lastTimeoutFn = null;
flux.dispatch({
  type: "VOICE_STATE_UPDATES",
  voiceStates: [{ userId: "175928847299117063", channelId: "vc_busy", sessionId: "s_busy", selfDeaf: false }],
});
flux.dispatch({
  type: "VOICE_STATE_UPDATES",
  voiceStates: [{ userId: "999999999999999999", channelId: "other_vc", sessionId: "s_other" }],
});
assert.equal(sandbox.__lastTimeoutFn, null, "Unrelated channel event must never schedule empty-voice leave");

// Peer leaves vc1 -> empty voice timer fires -> selectVoiceChannel(null)
flux.dispatch({
  type: "VOICE_STATE_UPDATES",
  voiceStates: [
    { userId: "175928847299117063", channelId: "vc1", sessionId: "s1", selfDeaf: false },
    { userId: "222222222222222222", channelId: "vc1", sessionId: "s2" },
  ],
});
voiceGuildMod.showNotification();
assert.equal(notifShown, 0, "In-app notification must stay quiet while in voice call");

flux.dispatch({
  type: "VOICE_STATE_UPDATES",
  voiceStates: [{ userId: "222222222222222222", channelId: null, sessionId: "s2" }],
});
assert.equal(typeof sandbox.__lastTimeoutFn, "function");
sandbox.__lastTimeoutFn();
assert.equal(voiceLeft, true, "Auto-leave empty voice must disconnect after grace timer");

// SendMessage invite guard (blocks first tap, preserves draft & supports @now on second tap) + duplicate guard
const sentMsgs = [];
const editedMsgs = [];
const msgMod = {
  sendMessage: (_c, m, _a2, opts) => { sentMsgs.push({ content: m.content, opts }); return Promise.resolve(); },
  editMessage: (_c, _mid, m) => { editedMsgs.push(m.content); return Promise.resolve(); },
};
T.patchExportObject(msgMod, 504);
msgMod.sendMessage("ch9", { content: "join https://discord.gg/abc123 @now" });
assert.equal(sentMsgs.length, 0, "First invite send must be guarded");
msgMod.sendMessage("ch9", { content: "join https://discord.gg/abc123 @now" });
assert.equal(sentMsgs.length, 1, "Second confirming tap must succeed even with @now timestamp");
msgMod.sendMessage("ch9", { content: "join https://discord.gg/abc123 @now" });
assert.equal(sentMsgs.length, 1, "Duplicate immediate send within 4s must be dropped");

// 12. Strict-mode frozen-object security regression suite (editMessage, sendMessage, FluxDispatcher, patchExportObject, LOGOUT)
// Frozen editMessage MUST still block secrets (never fall through catch to origEdit!)
msgMod.editMessage("ch9", "m1", Object.freeze({ content: "leak " + "AKIA" + "0123456789ABCDEF" }));
assert.equal(editedMsgs.length, 0, "Frozen editMessage with AWS secret must be blocked by send_safety_guard");
msgMod.editMessage("ch9", "m2", Object.freeze({ content: "clean https://example.com/?utm_source=x&ok=1" }));
assert.equal(editedMsgs.length, 1);
assert.equal(editedMsgs[0], "Clean <https://example.com/?ok=1>", "Frozen editMessage must pass cloned cleaned content");

// Frozen sendMessage & frozen options MUST still clean tracking URLs & apply quiet_replies_default
const prevSent = sentMsgs.length;
msgMod.sendMessage(
  "ch10",
  Object.freeze({ content: "visit https://example.com/?utm_source=evil&keep=1" }),
  undefined,
  Object.freeze({ messageReference: { message_id: "123" } })
);
assert.equal(sentMsgs.length, prevSent + 1);
assert.ok(!sentMsgs[prevSent].content.includes("utm_source"), "Frozen sendMessage must strip utm_source");
assert.ok(sentMsgs[prevSent].content.includes("https://example.com/?keep=1"), "Frozen sendMessage must preserve clean URL");
assert.equal(sentMsgs[prevSent].opts.allowedMentions.replied_user, false);

// Frozen Flux MESSAGE_CREATE MUST still reveal masked phishing URLs
const beforeFrozenMsg = dispatched.length;
flux.dispatch(Object.freeze({
  type: "MESSAGE_CREATE",
  message: Object.freeze({ content: "[ok.com](https://evil.com/x)" }),
}));
assert.equal(dispatched.length, beforeFrozenMsg + 1);
assert.ok(dispatched[dispatched.length - 1].message.content.includes("evil.com"), "Frozen MESSAGE_CREATE must reveal masked link");

// Frozen export object passed to patchExportObject MUST NOT throw TypeError
assert.doesNotThrow(() => {
  T.patchExportObject(Object.freeze({ dispatch() {}, subscribe() {}, register() {}, getMediaProxyUrl() {} }), 902);
});

// LOGOUT MUST clear lastSentRecord / pendingInviteConfirm / pendingMentionConfirm
flux.dispatch({ type: "LOGOUT" });
const afterLogoutSent = sentMsgs.length;
msgMod.sendMessage("ch10", Object.freeze({ content: "visit https://example.com/?utm_source=evil&keep=1" }));
assert.equal(sentMsgs.length, afterLogoutSent + 1, "LOGOUT must clear lastSentRecord so next account is not blocked");

// Spotify deep-link fallback: when canOpenURL returns false, must open HTTPS fallback (never broken spotify:)
let openedUrls = [];
const linkMod = {
  canOpenURL: () => false,
  openURL: (u) => { openedUrls.push(u); return Promise.resolve(); },
};
T.patchExportObject(linkMod, 505);
linkMod.openURL("https://open.spotify.com/track/4cOdK2wGLETKBW3PvgPWqT?si=track123");
assert.equal(openedUrls[openedUrls.length - 1], "https://open.spotify.com/track/4cOdK2wGLETKBW3PvgPWqT", "When Spotify is not installed, must fall back to clean HTTPS URL");

// ==================== 13. Wave O: 12 Hardened Discord 355/356 Zero-ID Export Hooks ====================
// H1. Quest Dock hooks (Issue #26: MUST NEVER return null because QuestDockWithVisibilityContext reads creative.type!)
const questModPreEnumNull = {
  useMobileQuestDock: () => null,
};
T.patchExportObject(questModPreEnumNull, 598);
const qPreNull = questModPreEnumNull.useMobileQuestDock();
assert.ok(qPreNull && typeof qPreNull === "object" && qPreNull.type === "no_fill",
  "Issue #26: pre-enum useMobileQuestDock must return frozen { type: 'no_fill' } even when origQd returns null");
// Direct top-level enum export fallback (e.g. { NO_FILL, QUEST_HOME_HERO })
T.patchExportObject({ NO_FILL: 4, QUEST_HOME_HERO: 2 }, 599);
assert.equal(questModPreEnumNull.useMobileQuestDock().type, 4, "Issue #26: direct top-level AdCreativeType export must update NO_FILL singleton");
const adCreativeEnumMod = {
  AdCreativeType: { QUEST: 0, BOUNTY: 1, PLAYABLE: 2, NO_FILL: 3 },
};
T.patchExportObject(adCreativeEnumMod, 600);
const questMod = {
  useMobileQuestDock: () => ({ type: 0, quest: { id: "q1" } }),
  useMobileQuestDockHeight: () => 64,
  useIsMobileQuestDockRendered: () => true,
  useIsMobileQuestDockRenderedBase: (creative) => creative.type !== adCreativeEnumMod.AdCreativeType.NO_FILL,
  useIsMobileQuestDockVisibleToUser: () => true,
};
T.patchExportObject(questMod, 601);
const qDock1 = questMod.useMobileQuestDock();
const qDock2 = questMod.useMobileQuestDock();
assert.ok(qDock1 && typeof qDock1 === "object", "Issue #26: useMobileQuestDock must never return null");
assert.equal(qDock1.type, adCreativeEnumMod.AdCreativeType.NO_FILL, "Issue #26: useMobileQuestDock must return AdCreativeType.NO_FILL");
assert.equal(qDock1, qDock2, "Issue #26: useMobileQuestDock must return a memoized singleton reference for useMemo stability");
assert.equal(questMod.useMobileQuestDockHeight(), 0);
assert.equal(questMod.useIsMobileQuestDockRendered(), false);
assert.equal(questMod.useIsMobileQuestDockRenderedBase(qDock1), false);
assert.equal(questMod.useIsMobileQuestDockVisibleToUser(), false);

// H2. Sticker animation (shouldAnimateSticker)
const stickerMod356 = { shouldAnimateSticker: () => true };
T.patchExportObject(stickerMod356, 602);
assert.equal(stickerMod356.shouldAnimateSticker(), false);

// H3. Quiet replies (createPendingReply / createShallowPendingReply — frozen-arg safe!)
let lastReplyArg = null;
const replyMod356 = {
  createPendingReply: (arg) => { lastReplyArg = arg; return arg; },
  createShallowPendingReply: (arg) => arg,
};
T.patchExportObject(replyMod356, 603);
const r1 = replyMod356.createPendingReply(Object.freeze({ message: { id: "m1" }, shouldMention: true }));
assert.equal(r1.shouldMention, false);
assert.equal(lastReplyArg.shouldMention, false);

// H4. Full-res images (getMobileOptimizedSrc / getUserAvatarURL) + Metered Data Saver bypass
const mediaMod356 = {
  getMobileOptimizedSrc: (u) => u,
  getUserAvatarURL: () => "https://cdn.discordapp.com/avatars/1/abc.webp?size=128",
};
T.patchExportObject(mediaMod356, 604);
assert.equal(
  mediaMod356.getMobileOptimizedSrc("https://media.discordapp.net/attachments/1/2/a.png?width=300&height=200&ex=1"),
  "https://media.discordapp.net/attachments/1/2/a.png?ex=1"
);
assert.equal(
  mediaMod356.getUserAvatarURL(),
  "https://cdn.discordapp.com/avatars/1/abc.webp?size=4096"
);
// Enable Metered Data Saver on metered connection -> full_res_images must yield!
T.liveCfg.features.metered_data_saver = true;
T.liveCfg.metered = true;
assert.equal(T.isMeteredSavingActive(), true);
assert.equal(
  mediaMod356.getUserAvatarURL(),
  "https://cdn.discordapp.com/avatars/1/abc.webp?size=128",
  "Metered Data Saver must suppress 4096px upsizing on cellular/metered networks"
);
T.liveCfg.metered = false;
T.liveCfg.features.metered_data_saver = false;

// H5. In-app browser disable & browserManagerOpenUrl external routing
const browserMod356 = {
  useBrowserManagerSupportsInAppBrowser: () => true,
  browserManagerOpenUrl: () => "in_app",
};
T.patchExportObject(browserMod356, 605);
assert.equal(browserMod356.useBrowserManagerSupportsInAppBrowser(), false);
const prevOpenCount = openedUrls.length;
browserMod356.browserManagerOpenUrl("https://example.org/doc?utm_source=discord&id=7");
assert.equal(openedUrls.length, prevOpenCount + 1);
assert.equal(openedUrls[openedUrls.length - 1], "https://example.org/doc?id=7");

// H6. Upload payload anonymization + auto-spoiler (frozen-safe)
const uploadMod356 = {
  getUploadPayload: () => Object.freeze({ filename: "IMG_20260501_secret.jpg", size: 1234 }),
};
T.patchExportObject(uploadMod356, 606);
const upOut = uploadMod356.getUploadPayload();
assert.ok(upOut.filename.startsWith("SPOILER_"), "auto_spoiler_uploads must prepend SPOILER_");
assert.ok(!upOut.filename.includes("IMG_20260501_secret"), "anonymous_file_names must randomize original name");
assert.equal(upOut.is_spoiler, true);

// H7. Server Onboarding (openAndWaitForOnboarding / isOnboardingActiveForGuild)
let onboardingRan = false;
const onboardMod356 = {
  openAndWaitForOnboarding: () => { onboardingRan = true; },
  isOnboardingActiveForGuild: () => true,
};
T.patchExportObject(onboardMod356, 607);
onboardMod356.openAndWaitForOnboarding();
assert.equal(onboardingRan, false);
assert.equal(onboardMod356.isOnboardingActiveForGuild(), false);

// H8. BioText / UserProfileBio component wrapper (frozen props + copyStatics)
function OrigBio(props) { return props; }
OrigBio.displayName = "UserProfileBio";
const bioMod356 = { UserProfileBio: OrigBio };
T.patchExportObject(bioMod356, 608);
assert.equal(bioMod356.UserProfileBio.displayName, "UserProfileBio", "copyStatics must preserve component metadata");
const bioRendered = bioMod356.UserProfileBio(Object.freeze({ lineClamp: 3, numberOfLines: 3, text: "hi" }));
assert.equal(bioRendered.lineClamp, undefined);
assert.equal(bioRendered.numberOfLines, undefined);
assert.equal(bioRendered.selectable, true);

// H9. createChannelStream filters MESSAGE_GROUP_BLOCKED & locally hidden message IDs
T.waveO.hiddenMessageIds["msg_hide_1"] = true;
const streamMod356 = {
  createChannelStream: () => [
    { type: "MESSAGE", content: { id: "msg_keep" } },
    { type: "MESSAGE_GROUP_BLOCKED", content: { id: "blk_1" } },
    { type: "MESSAGE_GROUP_IGNORED", content: { id: "ign_1" } },
    { type: "MESSAGE", content: { id: "msg_hide_1" } },
  ],
};
T.patchExportObject(streamMod356, 609);
const streamRows = streamMod356.createChannelStream();
assert.equal(streamRows.length, 1);
assert.equal(streamRows[0].content.id, "msg_keep");

// H10. CallIdleManager & shouldDisableCallIdleDisconnect
let idleInitCount = 0;
const idleMod356 = {
  shouldDisableCallIdleDisconnect: () => false,
  CallIdleManager: { _initialize: () => { idleInitCount++; } },
};
T.patchExportObject(idleMod356, 610);
assert.equal(idleMod356.shouldDisableCallIdleDisconnect(), true);
idleMod356.CallIdleManager._initialize();
assert.equal(idleInitCount, 0);

// H11. shouldNotify (DND Banners + Quiet Hours + Focus Mode) & playSound
const notifMod356 = {
  shouldNotify: () => false,
  playInAppMessageSound: () => "played",
  playSound: (s) => "sound:" + s,
};
T.patchExportObject(notifMod356, 611);
T.voiceState.channelId = null;
assert.equal(notifMod356.shouldNotify({ guild_id: "g1" }, "c1", true), true, "banners_in_dnd must surface banner in DND");
T.liveCfg.features.focus_workspace_mode = true;
T.waveO.focusAllowGuildIds["g_work"] = true;
assert.equal(notifMod356.shouldNotify({ guild_id: "g_game" }, "c1", true), false, "focus_workspace_mode must silence out-of-workspace guilds");
T.liveCfg.features.focus_workspace_mode = false;

// H12. Cosmetics & Username Flair hooks
const cosMod356 = {
  useAvatarDecoration: () => ({ asset: "deco" }),
  useNameplate: () => ({ asset: "np" }),
  useProfileEffect: () => ({ id: "pe" }),
  shouldDisplayGuildTag: () => true,
  createDisplayNameStylesMobile: () => ({ font: "fancy" }),
};
T.patchExportObject(cosMod356, 612);
assert.equal(cosMod356.useAvatarDecoration(), null);
assert.equal(cosMod356.useNameplate(), null);
assert.equal(cosMod356.useProfileEffect(), null);
assert.equal(cosMod356.shouldDisplayGuildTag(), false);
assert.equal(cosMod356.createDisplayNameStylesMobile(), null);

// ==================== 14. Wave O Helpers, Guards & Original Innovations ====================
// PII guard rail (email, phone, Luhn card)
assert.equal(T.hasPiiRisk("Contact me at alice@example.com"), "Email address");
assert.equal(T.hasPiiRisk("Call +1 555-867-5309 tomorrow"), "Phone number");
assert.equal(T.hasPiiRisk("Normal chat hello 2026"), null);

// Safe screenshots redactor & Raw JSON PII redactor
const aliasState = { map: Object.create(null), next: 1 };
const redactedLine = T.redactForScreenshot(
  "Ping <@175928847299117063> mail bob@test.io ip 192.168.1.42 key " + "AKIA" + "0123456789ABCDEF",
  aliasState
);
assert.ok(redactedLine.includes("@User 1"));
assert.ok(redactedLine.includes("[REDACTED_EMAIL]"));
assert.ok(redactedLine.includes("[REDACTED_IP]"));
assert.ok(redactedLine.includes("[REDACTED_KEY]"));
assert.ok(!redactedLine.includes("bob@test.io"));
const safeJson = T.redactRawJsonPii({ id: "1", email: "a@b.com", phone: "+123", nested: { token: "xyz", ok: 42 } });
assert.equal(safeJson.email, "[REDACTED]");
assert.equal(safeJson.phone, "[REDACTED]");
assert.equal(safeJson.nested.token, "[REDACTED]");
assert.equal(safeJson.nested.ok, 42);

// Code blocks, embeds, quotes, links, web search, reverse image, message link parser, invite codes
const blocks = T.extractCodeBlocks("Here:\n```js\nconst x = 1;\n```\nand ```py\nprint(2)\n```");
assert.equal(blocks.length, 2);
assert.equal(blocks[0].lang, "js");
assert.equal(blocks[0].code, "const x = 1;");
assert.equal(blocks[1].lang, "py");
assert.ok(T.formatEmbedsText([{ title: "Release", description: "v2.0", fields: [{ name: "Status", value: "OK" }] }]).includes("Status: OK"));
assert.equal(T.buildQuoteText("Line 1\nLine 2"), "> Line 1\n> Line 2\n");
assert.deepEqual(
  Array.from(T.extractMessageLinks({ content: "Visit https://a.com/?utm_source=x&k=1", attachments: [{ url: "https://cdn.discordapp.com/x.png" }] })),
  ["https://a.com/?k=1", "https://cdn.discordapp.com/x.png"]
);
assert.ok(T.buildWebSearchUrl("ddg", "discord patches").startsWith("https://duckduckgo.com/?q="));
assert.ok(T.buildReverseImageUrl("saucenao", "https://img.example/1.png").startsWith("https://saucenao.com/search.php?url="));
assert.deepEqual(
  { ...T.parseDiscordMessageLink("https://discord.com/channels/111111111111111111/222222222222222222/333333333333333333") },
  { guildId: "111111111111111111", channelId: "222222222222222222", messageId: "333333333333333333" }
);
assert.deepEqual(Array.from(T.extractInviteCodes("discord.gg/alpha and https://discord.com/invite/beta-2")), ["alpha", "beta-2"]);

// Offline cached chat exporter (TXT / HTML with XSS escaping / JSON)
const sampleMsgs = [{ id: "1", author: { globalName: "Tu" }, timestamp: "2026-06-01T12:00:00Z", content: "<b>Hi</b>" }];
assert.ok(T.exportLoadedMessages(sampleMsgs, "txt").includes("Tu: <b>Hi</b>"));
assert.ok(T.exportLoadedMessages(sampleMsgs, "html").includes("&lt;b&gt;Hi&lt;/b&gt;"), "HTML export must escape tags");
assert.equal(JSON.parse(T.exportLoadedMessages(sampleMsgs, "json")).count, 1);

// Permissions bitmask decoder & Spotify 640px cover art & Timestamp builder
const perms = T.decodePermissionBits(String(1024 | 2048 | 8192));
assert.ok(perms.granted.includes("VIEW_CHANNEL"));
assert.ok(perms.granted.includes("MANAGE_MESSAGES"));
assert.ok(perms.denied.includes("ADMINISTRATOR"));
const spot = T.extractSpotifyTrack([{
  type: 2,
  name: "Spotify",
  details: "Track A",
  state: "Artist B",
  sync_id: "4cOdK2wGLETKBW3PvgPWqT",
  assets: { large_image: "spotify:ab67616d0000b2731234", large_text: "Album C" },
}]);
assert.equal(spot.coverUrl640, "https://i.scdn.co/image/ab67616d0000b2731234");
assert.equal(T.buildDiscordTimestamp(1700000000000, "R"), "<t:1700000000:R>");

// Custom macros, quick text transforms, translation token mask/unmask, cursor mention extractor
T.waveO.customMacros[":sig"] = "-- Kaze";
assert.ok(T.applyCustomTextMacros("Done /shrug :sig `/shrug`").includes("-- Kaze"));
assert.ok(T.applyCustomTextMacros("Done /shrug :sig `/shrug`").includes("`/shrug`"));
assert.equal(T.applyQuickTextTransform("/mock hello world"), "hElLo WoRlD");
assert.equal(T.applyQuickTextTransform("/spoilchars ab c"), "||a||||b|| ||c||");
const maskedTr = T.maskTranslatableTokens("Hello <@123456789012345678> see https://a.co and `code`");
assert.ok(maskedTr.masked.includes("[[ZX0]]"));
assert.equal(T.unmaskTranslatableTokens(maskedTr.masked, maskedTr.tokens), "Hello <@123456789012345678> see https://a.co and `code`");
assert.equal(T.extractMentionAtCursor("Hi <@175928847299117063> yo", 6).userId, "175928847299117063");

// Quiet hours, ReDoS-safe keyword alerts, Bionic reading, Catch-up digest, Fuzzy Ctrl+K, Markdown preview, Smart paste
assert.equal(T.isInQuietHours(new Date(2026, 0, 1, 23, 30), 23 * 60, 7 * 60), true);
assert.equal(T.isInQuietHours(new Date(2026, 0, 1, 14, 0), 23 * 60, 7 * 60), false);
assert.equal(T.matchesKeywordAlert("Urgent deployment tonight!", ["deploy", "deployment"]), "deployment");
const bionicOut = T.applyBionicReading("Reading https://example.com/longword `codeword` clearly");
assert.ok(bionicOut.includes("**Read**ing"));
assert.ok(bionicOut.includes("https://example.com/longword"), "Bionic reading must preserve URLs");
assert.ok(bionicOut.includes("`codeword`"), "Bionic reading must preserve inline code");

const digest = T.buildChannelCatchupDigest([
  { id: "1", author: { username: "A" }, content: "Check https://zaxor.dev ?", reactions: [{ count: 5 }] },
  { id: "2", author: { username: "B" }, content: "```js\nok()\n```", reactions: [{ count: 1 }] },
]);
assert.equal(digest.totalMessages, 2);
assert.equal(digest.topReacted[0].id, "1");
assert.equal(digest.codeBlocks, 1);
assert.equal(digest.questions.length, 1);
assert.equal(digest.links[0], "https://zaxor.dev");

const omni = T.fuzzyOmniSearch("gnr", [{ id: "1", name: "announcements" }, { id: "2", name: "general" }, { id: "3", name: "random" }]);
assert.equal(omni[0].name, "general");

const mdPrev = T.renderMarkdownPreview("Time <t:1700000000:f> ||secret|| [site](https://a.co)");
assert.ok(mdPrev.previewText.includes("2023-11-14"));
assert.equal(mdPrev.spoilers, 1);
assert.equal(mdPrev.maskedLinks, 1);

const pasteInfo = T.inspectPastedText("function hello() {\n  return 'https://a.co/?utm_source=x';\n}");
assert.equal(pasteInfo.trackingStripped, true);
assert.equal(pasteInfo.suggestCodeFence, true);
assert.ok(pasteInfo.codeWrapped.startsWith("```"));

// Pinned DMs, Local server facade, RowGenerator enrichment (gutter alpha encoding + staff tag + timeout + voice flag)
T.waveO.pinnedDmIds["dm2"] = true;
const dmMod = { getPrivateChannelIds: () => ["dm1", "dm2", "dm3"] };
T.patchExportObject(dmMod, 613);
assert.deepEqual(Array.from(dmMod.getPrivateChannelIds()), ["dm2", "dm1", "dm3"]);

T.waveO.localServerEdits["g1"] = { name: "My Custom Guild" };
const guildMod = {
  getGuild: (id) => ({ id, name: "Original Guild" }),
  getGuildsArray: () => [{ id: "g1", name: "Original Guild" }],
};
T.patchExportObject(guildMod, 614);
assert.equal(guildMod.getGuild("g1").name, "My Custom Guild");

const rowGenMod = {
  generateRow: () => {},
  generate: () => Object.freeze({
    message: Object.freeze({
      authorId: "u_owner",
      authorGlobalName: "Kaze",
      authorUsername: "kazelab",
      timestamp: "2026-06-01T12:34:56.000Z",
      flags: 8192,
      backgroundHighlight: Object.freeze({ gutterColor: 0xFF5865F2 }),
    }),
  }),
};
T.patchExportObject(rowGenMod, 615);
const enriched = rowGenMod.generate({
  guild: { ownerId: "u_owner" },
  communicationDisabledUntil: new Date(Date.now() + 180000).toISOString(),
  pronouns: "he/him",
});
assert.equal(enriched.message.staffTag, "Owner");
assert.equal(enriched.message.pronounsBadge, "he/him");
assert.ok(enriched.message.timeoutBadge.startsWith("Timeout "));
assert.equal(enriched.message.username, "Kaze (@kazelab)");
assert.equal(enriched.message.voiceDownloadable, true);
assert.equal(enriched.message.backgroundHighlight.gutterColor >>> 24, 256 - T.waveO.gutterWidthMult);

// Reminders & Confirm Leave Group DM double-tap guard
const rem = T.scheduleMessageReminder("c1", "m1", 1000, "Reply to Kaze");
assert.equal(T.checkDueReminders(rem.dueAt + 10).length, 1);
let leftGroup = 0;
const groupDmMod = { closePrivateChannel: () => { leftGroup++; return Promise.resolve(); } };
T.patchExportObject(groupDmMod, 616);
groupDmMod.closePrivateChannel("gdm_1", 3);
assert.equal(leftGroup, 0, "First Group DM leave must require confirmation");
groupDmMod.closePrivateChannel("gdm_1", 3);
assert.equal(leftGroup, 1, "Second confirming tap within 4s must proceed");

// Wave O ReDoS timing stress test on redactForScreenshot & applyBionicReading
const redosT1 = Date.now();
T.redactForScreenshot("9".repeat(25_000) + " end");
T.applyBionicReading("word ".repeat(4_000));
assert.ok(Date.now() - redosT1 < 200, "Wave O helpers must stay O(n) without catastrophic backtracking");

// Wave O Code-Review Regression Suite: React Rules-of-Hooks invariant, Guild memoization, Multi-Guard confirm, Unfriend timing
let hookOrigCalls = 0;
const hooksCheckMod = {
  useMobileQuestDock: () => { hookOrigCalls++; return { type: 0, id: "q" }; },
  useMobileQuestDockHeight: () => { hookOrigCalls++; return 48; },
  useIsMobileQuestDockRendered: () => { hookOrigCalls++; return true; },
  useIsMobileQuestDockRenderedBase: (creative) => { hookOrigCalls++; return creative.type !== 3; },
  useIsMobileQuestDockVisibleToUser: () => { hookOrigCalls++; return true; },
  useReducedMotion: () => { hookOrigCalls++; return false; },
  useBrowserManagerSupportsInAppBrowser: () => { hookOrigCalls++; return true; },
  useAvatarDecoration: () => { hookOrigCalls++; return { id: "d" }; },
  useAvatarDecorationIfNotExpired: () => { hookOrigCalls++; return { id: "d" }; },
  useNameplate: () => { hookOrigCalls++; return { id: "n" }; },
  useProfileEffect: () => { hookOrigCalls++; return { id: "p" }; },
  useShouldDisplayGuildTag: () => { hookOrigCalls++; return true; },
  useTypingText: () => { hookOrigCalls++; return "Several people are typing..."; },
};
T.patchExportObject(hooksCheckMod, 617);
const hooksDockRes = hooksCheckMod.useMobileQuestDock();
assert.ok(hooksDockRes && hooksDockRes.type === 3, "Issue #26: useMobileQuestDock must return NO_FILL creative object");
assert.equal(hooksCheckMod.useMobileQuestDockHeight(), 0);
assert.equal(hooksCheckMod.useIsMobileQuestDockRendered(), false);
assert.equal(hooksCheckMod.useIsMobileQuestDockRenderedBase(hooksDockRes), false);
assert.equal(hooksCheckMod.useIsMobileQuestDockVisibleToUser(), false);
assert.equal(hooksCheckMod.useReducedMotion(), true);
assert.equal(hooksCheckMod.useBrowserManagerSupportsInAppBrowser(), false);
assert.equal(hooksCheckMod.useAvatarDecoration(), null);
assert.equal(hooksCheckMod.useAvatarDecorationIfNotExpired(), null);
assert.equal(hooksCheckMod.useNameplate(), null);
assert.equal(hooksCheckMod.useProfileEffect(), null);
assert.equal(hooksCheckMod.useShouldDisplayGuildTag(), false);
assert.ok(hooksCheckMod.useTypingText(["A", "B", "C", "D"]).includes("A, B, C, D"));
assert.equal(hookOrigCalls, 13, "ALL 13 React use* hooks MUST invoke origHook unconditionally before overriding result");

// Guild & frozen profile facade memoization (prevents React useStateFromStores infinite re-render loops)
const stableGuildObj = { id: "g_memo", name: "Original" };
T.waveO.localServerEdits["g_memo"] = { name: "Memo Name" };
const memoGuildMod = {
  getGuild: () => stableGuildObj,
  getGuildsArray: () => [stableGuildObj],
};
T.patchExportObject(memoGuildMod, 618);
assert.equal(memoGuildMod.getGuild("g_memo"), memoGuildMod.getGuild("g_memo"), "getGuild facade must be referentially stable");

// Multi-send-guard confirmation MUST NOT deadlock when PII + invite + mention all fire together
const multiPrevSent = sentMsgs.length;
const riskyCombo = "Email alice@example.com join discord.gg/test1234 @everyone";
msgMod.sendMessage("ch_multi", { content: riskyCombo });
assert.equal(sentMsgs.length, multiPrevSent, "First tap with multiple guards must block and prompt");
msgMod.sendMessage("ch_multi", { content: riskyCombo });
assert.equal(sentMsgs.length, multiPrevSent + 1, "Second confirming tap must pass ALL combined guards cleanly without deadlocking");

// unfriend_request_guard must NOT mark selfRemovedIds on blocked first tap
let unfriended = 0;
const friendMod = { removeFriend: () => { unfriended++; return Promise.resolve(); } };
T.patchExportObject(friendMod, 619);
delete T.waveO.selfRemovedIds["u_friend_test"];
friendMod.removeFriend("u_friend_test");
assert.equal(unfriended, 0);
assert.equal(T.waveO.selfRemovedIds["u_friend_test"], undefined, "Blocked first tap must NOT pre-mark selfRemovedIds");
friendMod.removeFriend("u_friend_test");
assert.equal(unfriended, 1);
assert.equal(T.waveO.selfRemovedIds["u_friend_test"], true, "Confirmed unfriend must mark selfRemovedIds");

// Multi-file (>=2) async uploadFiles compression & audio_to_voice_message MUST preserve per-slot indices (no ES5 var closure overwrite)
(async () => {
  sandbox.__bridgeResponder = (cmd, a1) => {
    const req = JSON.parse(a1);
    if (String(cmd).includes("compress")) {
      return JSON.stringify({ changed: true, uri: "file:///cmp_" + req.uri, size: 123456, mimeType: "image/jpeg" });
    }
    if (String(cmd).includes("voice_ogg")) {
      return JSON.stringify({ ok: true, uri: "file:///vox_" + req.uri, filename: "voice_" + req.id + ".ogg", mimeType: "audio/ogg", durationSecs: 4 });
    }
    return "";
  };
  let deliveredUploads = null;
  const uploadMod = {
    uploadFiles: (payload) => {
      deliveredUploads = payload.uploads;
      return Promise.resolve(payload);
    },
  };
  T.patchExportObject(uploadMod, 620);
  await uploadMod.uploadFiles({
    channelId: "ch_multi_up",
    uploads: [
      { id: "u0", filename: "big0.png", currentSize: 9_000_000, item: { uri: "img0" } },
      { id: "u1", filename: "big1.png", currentSize: 9_500_000, item: { uri: "img1" } },
      { id: "u2", filename: "clip0.mp3", currentSize: 500_000, item: { uri: "aud0" } },
      { id: "u3", filename: "clip1.wav", currentSize: 600_000, item: { uri: "aud1" } },
    ],
  });
  assert.ok(deliveredUploads && deliveredUploads.length === 4, "Multi-file upload must deliver all 4 slots");
  assert.equal(deliveredUploads[0].item.uri, "file:///cmp_img0", "Slot 0 must receive its own compressed URI");
  assert.equal(deliveredUploads[1].item.uri, "file:///cmp_img1", "Slot 1 must receive its own compressed URI");
  assert.equal(deliveredUploads[2].item.uri, "file:///vox_aud0", "Slot 2 must receive its own voice OGG URI");
  assert.equal(deliveredUploads[3].item.uri, "file:///vox_aud1", "Slot 3 must receive its own voice OGG URI");
  sandbox.__bridgeResponder = null;

  // Wave P JS runtime helpers + LIVE wiring verification
  assert.equal(T.normalizeTypingAvatarsCap(true), 3);
  assert.equal(T.normalizeTypingAvatarsCap(false), 0);
  assert.equal(T.normalizeTypingAvatarsCap(99), 6);
  assert.equal(T.normalizeTypingAvatarsCap(0), 0);
  assert.equal(T.clampExpandedBarHeight(1000), 420);
  assert.equal(T.clampExpandedBarHeight(300), 165);
  assert.equal(T.clampExpandedBarHeight(NaN), 264);
  const webhookFixture = "https://discord" + ".com/api/webhooks/123456789012345678/" + "abcdefghijklmnopqrstuvwxyz1234";
  const mfaFixture = "mfa." + "abcdefghijklmnopqrstuvwxyz123456";
  assert.equal(T.hasDiscordTokenLeak(webhookFixture), true);
  assert.equal(T.hasDiscordTokenLeak(mfaFixture), true);
  assert.equal(T.hasDiscordTokenLeak("Clean message with no credentials"), false);
  assert.equal(T.markdownTableToCsv("| A | B |\n|---|---|\n| 1 | 2,3 |"), "A,B\n1,\"2,3\"");

  // Wave P live runtime hooks in test harness
  // 1) scrollable_expanded_bar + CHANNEL_SELECT reset
  const inputMod = { getChatInputMaxHeight: () => 800, getChatInputProps: () => ({ multiline: true }) };
  T.patchExportObject(inputMod, 701);
  T.waveO.composerExpanded = true;
  assert.equal(inputMod.getChatInputMaxHeight(1000), 420);
  const iprops = inputMod.getChatInputProps(600);
  assert.equal(iprops.scrollEnabled, true);
  assert.equal(iprops.nestedScrollEnabled, true);
  assert.equal(iprops.maxHeight, 330);
  flux.dispatch({ type: "CHANNEL_SELECT", channelId: "ch_reset_bar" });
  assert.equal(T.waveO.composerExpanded, false, "CHANNEL_SELECT must reset expanded bar state");

  // 2) typing_avatars_cldr_cap (singular/plural + cap + unlimited)
  T.liveCfg.features.typing_avatars_cldr_cap = true;
  const typingMod = { useTypingText: () => "orig" };
  T.patchExportObject(typingMod, 702);
  T.waveO.typingAvatarsMax = 2;
  assert.equal(typingMod.useTypingText(["Alice"]), "Alice is typing...");
  assert.equal(typingMod.useTypingText(["Alice", "Bob", "Carol"]), "Alice, Bob +1 more are typing...");
  T.waveO.typingAvatarsMax = 0;
  assert.equal(typingMod.useTypingText(["A", "B", "C", "D"]), "A, B, C, D are typing...");
  T.liveCfg.features.typing_avatars_cldr_cap = false;

  // 3) persistent_drafts_safe_io (fileExists guard before readFile + AbortError suppression)
  let readFileCalls = 0;
  const fsMod = {
    fileExists: (p) => Promise.resolve(p === "/ok.json"),
    readFile: (p) => {
      readFileCalls++;
      if (p === "/abort.json") return Promise.reject(Object.assign(new Error("aborted"), { name: "AbortError" }));
      return Promise.resolve("{\"draft\":\"hi\"}");
    },
  };
  T.patchExportObject(fsMod, 703);
  assert.equal(await fsMod.readFile("/missing.json"), null, "Missing draft file must not call readFile");
  assert.equal(readFileCalls, 0);
  assert.equal(await fsMod.readFile("/ok.json"), "{\"draft\":\"hi\"}");
  assert.equal(readFileCalls, 1);

  // 4) channel_mute_timer_presets (silences channel until expiry)
  T.muteChannelTemporarily("ch_noisy_p", "15m");
  assert.equal(notifMod356.shouldNotify({ channel_id: "ch_noisy_p" }, "ch_noisy_p", true), false);
  T.muteChannelTemporarily("ch_noisy_p", null);

  // 5) voice_bitrate_health_hud (RTC_CONNECTION_PING -> channel title badge)
  const titleMod = { renderChannelTitle: () => "Voice Lounge" };
  T.patchExportObject(titleMod, 704);
  T.voiceState.channelId = "vc_health";
  flux.dispatch({ type: "RTC_CONNECTION_PING", lastPing: 42, packetLoss: 2 });
  assert.ok(titleMod.renderChannelTitle().includes("[42ms 2%]"), "Voice HUD badge must render RTT + loss");
  T.voiceState.channelId = null;

  // 6) markdown_table_copy_export (RowGenerator CSV attach + copyMessageText export)
  const rowGenMod = { generateRow: () => {}, generate: (d) => ({ message: { content: d.content } }) };
  T.patchExportObject(rowGenMod, 705);
  const tblRow = rowGenMod.generate({ content: "| Key | Val |\n|---|---|\n| X | 1 |" });
  assert.equal(tblRow.message.markdownTableCsv, "Key,Val\nX,1");
  const exportedCsv = extraUi.copyMessageText({ content: "| K | V |\n|---|---|\n| a | b |", exportTableAsCsv: true });
  assert.equal(exportedCsv, "K,V\na,b");

  // 7) clipboard_token_leak_shield (blocks sendMessage, editMessage & first-tap clipboard copy)
  const beforeTokSend = sentMsgs.length;
  msgMod.sendMessage("ch_tok", { content: "oops " + mfaFixture });
  assert.equal(sentMsgs.length, beforeTokSend, "sendMessage must block Discord token leak");
  const beforeTokEdit = editedMsgs.length;
  msgMod.editMessage("ch_tok", "m_tok", { content: "hook " + webhookFixture });
  assert.equal(editedMsgs.length, beforeTokEdit, "editMessage must block Discord webhook leak");
  copied = "safe_before";
  clipMod.setString(mfaFixture);
  assert.equal(copied, "safe_before", "First clipboard token copy must be blocked");
  clipMod.setString(mfaFixture);
  assert.equal(copied, mfaFixture, "Second confirming tap within 4s may proceed");

  // 8) PRODUCTION-STRIPPED BOOTSTRAP PROOF: strip /*__ZAXOR_TEST_HOOKS_START__*/.../*__ZAXOR_TEST_HOOKS_END__*/
  // identically to DiscordSettingsMenuPatch.kt:61-64 and verify Wave P hooks survive & execute via global.__d!
  const prodFeatures = { ...features, typing_avatars_cldr_cap: true };
  const prodStrippedSrc = rawSrc
    .replace(/\/\*__ZAXOR_TEST_HOOKS_START__\*\/[\s\S]*?\/\*__ZAXOR_TEST_HOOKS_END__\*\//g, "")
    .replace("/*__ZAXOR_FEATURES__*/{}", JSON.stringify(prodFeatures));
  assert.ok(!prodStrippedSrc.includes("__ZAXOR_DISCORD_TEST__"), "Production-stripped bundle must contain zero test hooks");
  const prodModules = {};
  const prodSandbox = {
    Date, Math, Number, Object, Array, String, RegExp, Promise, JSON, WeakSet, WeakMap,
    encodeURIComponent, isFinite, isNaN, parseInt,
    setTimeout: () => 1, clearTimeout: () => {}, setInterval: () => 1, clearInterval: () => {},
    performance: { now: () => 20_000 },
    __d: (factory, modId) => { prodModules[modId] = factory; },
  };
  prodSandbox.globalThis = prodSandbox;
  vm.runInNewContext(prodStrippedSrc, prodSandbox);
  assert.equal(prodSandbox.__ZAXOR_DISCORD_TEST__, undefined, "Test export must be absent in production bundle");

  // Simulate Metro loading MessageActions, Clipboard, Typing, ChatInput, FluxDispatcher, Notifications, Copy, FileFS in production-stripped VM
  let prodSent = 0;
  let prodCopied = "";
  const prodFluxExp = { dispatch: () => {}, subscribe: () => {}, register: () => {} };
  const prodMsgExp = { sendMessage: () => { prodSent++; return Promise.resolve(); }, editMessage: () => Promise.resolve() };
  const prodClipExp = { setString: (s) => { prodCopied = s; }, getString: () => prodCopied };
  const prodInputExp = { getChatInputMaxHeight: () => 900, getChatInputProps: () => ({ multiline: true }) };
  const prodTypingExp = { useTypingText: () => "fallback" };
  const prodNotifExp = { shouldNotify: () => true };
  const prodCopyExp = { copyMessageText: (m) => m.content };
  const prodFsExp = {
    fileExists: (p) => Promise.resolve(p !== "/missing.json"),
    readFile: (p) => {
      if (p === "/abort.json") return Promise.reject(Object.assign(new Error("aborted"), { name: "AbortError" }));
      if (p === "/eacces.json") return Promise.reject(Object.assign(new Error("permission denied"), { code: "EACCES" }));
      return Promise.resolve("ok");
    },
  };
  prodSandbox.__d((_g, _r, _d, _a, mod) => { mod.exports = prodFluxExp; }, 9000);
  prodSandbox.__d((_g, _r, _d, _a, mod) => { mod.exports = prodMsgExp; }, 9001);
  prodSandbox.__d((_g, _r, _d, _a, mod) => { mod.exports = prodClipExp; }, 9002);
  prodSandbox.__d((_g, _r, _d, _a, mod) => { mod.exports = prodInputExp; }, 9003);
  prodSandbox.__d((_g, _r, _d, _a, mod) => { mod.exports = prodTypingExp; }, 9004);
  prodSandbox.__d((_g, _r, _d, _a, mod) => { mod.exports = prodNotifExp; }, 9005);
  prodSandbox.__d((_g, _r, _d, _a, mod) => { mod.exports = prodCopyExp; }, 9006);
  prodSandbox.__d((_g, _r, _d, _a, mod) => { mod.exports = prodFsExp; }, 9007);
  const m0 = { exports: {} }; prodModules[9000](prodSandbox, null, null, null, m0, m0.exports);
  const m1 = { exports: {} }; prodModules[9001](prodSandbox, null, null, null, m1, m1.exports);
  const m2 = { exports: {} }; prodModules[9002](prodSandbox, null, null, null, m2, m2.exports);
  const m3 = { exports: {} }; prodModules[9003](prodSandbox, null, null, null, m3, m3.exports);
  const m4 = { exports: {} }; prodModules[9004](prodSandbox, null, null, null, m4, m4.exports);
  const m5 = { exports: {} }; prodModules[9005](prodSandbox, null, null, null, m5, m5.exports);
  const m6 = { exports: {} }; prodModules[9006](prodSandbox, null, null, null, m6, m6.exports);
  const m7 = { exports: {} }; prodModules[9007](prodSandbox, null, null, null, m7, m7.exports);
  m1.exports.sendMessage("ch1", { content: "token " + mfaFixture });
  assert.equal(prodSent, 0, "Stripped production bootstrap MUST still block token leaks on sendMessage");
  m2.exports.setString(webhookFixture);
  assert.equal(prodCopied, "", "Stripped production bootstrap MUST still block webhook leaks on setString");
  assert.equal(m3.exports.getChatInputMaxHeight(600), 330, "Stripped production bootstrap MUST clamp expanded bar");
  assert.equal(m3.exports.getChatInputProps(600).scrollEnabled, true, "Stripped production bootstrap MUST enable scrollEnabled");
  assert.equal(m4.exports.useTypingText(["Bob"]), "Bob is typing...", "Stripped production bootstrap MUST format typing CLDR");
  // Live production /x0r-mute command + LOGOUT state cleanup
  m1.exports.sendMessage("ch1", { content: "/x0r-mute 15m" });
  assert.equal(prodSent, 0, "/x0r-mute command must be handled locally without sending");
  assert.equal(m5.exports.shouldNotify({ channel_id: "ch1" }, "ch1", true), false, "/x0r-mute 15m must silence channel notifications");
  m0.exports.dispatch({ type: "LOGOUT" });
  assert.equal(m5.exports.shouldNotify({ channel_id: "ch1" }, "ch1", true), true, "LOGOUT must clear temporary channel mute state");
  // Automatic Markdown table CSV export on copyMessageText without synthetic flag
  assert.equal(m6.exports.copyMessageText({ content: "| A | B |\n|---|---|\n| 1 | 2 |" }), "A,B\n1,2");
  // safeReadDraftFile returns null on AbortError/missing, rethrows real EACCES error
  assert.equal(await m7.exports.readFile("/abort.json"), null);
  let eaccesCaught = false;
  try { await m7.exports.readFile("/eacces.json"); } catch (e) { eaccesCaught = (e && e.code === "EACCES"); }
  assert.equal(eaccesCaught, true, "safeReadDraftFile MUST rethrow non-Abort/non-ENOENT I/O errors");

  // Wave S (fifix@2d810923 parity): wordMute ReDoS-safe rules, length/line caps, non-mutating RowGenerator collapse + reveal, & passive lastSeen LRU/dedup/batch
  const compiled = T.compileWordRules([
    "spoiler",
    "/(a+)+$/",
    "/(a|a)+$/",
    "/((a+))+$/",
    "/(a{1,5})+$/",
    "/.*.*.*.*!$/",
    "/a?a?a?a?a{4}/",
    "/(foo|bar)/i",
    "/leak\\s+alert/i",
  ]);
  assert.equal(compiled.length, 3, "All 6 exponential/polynomial ReDoS classes (incl. Ken Thompson ?-chain) must be rejected while literal & safe regexes compile");
  T.waveO.wordMuteRules = compiled;
  T.waveO.wordMuteMode = "collapse";
  T.waveO.wordMuteMaxChars = 50;
  T.waveO.wordMuteMaxLines = 3;
  assert.ok(T.matchWordMuteReason({ id: "wm1", content: "Huge SPOILER inside" }).includes("spoiler"));
  assert.ok(T.matchWordMuteReason({ id: "wm2", content: "x".repeat(55) }).includes("Long message"));
  assert.ok(T.matchWordMuteReason({ id: "wm3", content: "a\nb\nc\nd" }).includes("lines"));
  assert.equal(T.revealMutedMessage("wm1"), true);
  assert.equal(T.matchWordMuteReason({ id: "wm1", content: "Huge SPOILER inside" }), null, "Revealed message must bypass wordMute");
  // Bound revealedMutedMessageIds FIFO at 500 entries
  for (let ri = 0; ri < 520; ri++) {
    T.revealMutedMessage("rev_" + ri);
  }
  assert.equal(T.waveO.revealedMutedOrder.length, 500, "revealedMutedOrder must stay strictly capped at 500");
  assert.equal(T.waveO.revealedMutedMessageIds["rev_0"], undefined, "Oldest revealed ID must be evicted");

  // Mutable row.message MUST NOT be mutated in place (P0 regression test)
  const mutableOrigMsg = { id: "wm_mut", content: "Leak Alert right now!" };
  const wmRowGen = {
    generateRow: () => {},
    generate: () => ({ message: mutableOrigMsg }),
  };
  T.patchExportObject(wmRowGen, 621);
  const wmRowOut = wmRowGen.generate({});
  assert.equal(wmRowOut.message.wordMuted, true);
  assert.notEqual(wmRowOut.message, mutableOrigMsg, "RowGenerator must clone mutable row.message before modifying");
  assert.equal(mutableOrigMsg.content, "Leak Alert right now!", "Original mutable MessageRecord.content must remain intact");
  assert.equal(typeof wmRowOut.message.revealWordMuted, "function");
  wmRowOut.message.revealWordMuted();
  assert.equal(T.matchWordMuteReason(mutableOrigMsg), null, "revealWordMuted callback must unmute message");

  // Frozen row.message also works cleanly
  const wmFrozenRowGen = {
    generateRow: () => {},
    generate: () => Object.freeze({ message: Object.freeze({ id: "wm_row", content: "Leak Alert frozen!" }) }),
  };
  T.patchExportObject(wmFrozenRowGen, 623);
  const wmFrozenOut = wmFrozenRowGen.generate({});
  assert.equal(wmFrozenOut.message.wordMuted, true);
  assert.ok(wmFrozenOut.message.content.includes("Muted rule:"));

  // refreshConfig must wire wordMuteRules / mode / caps from native config JSON
  sandbox.__bridgeResponder = (cmd) => {
    if (String(cmd).includes("config")) {
      return JSON.stringify({
        paused: false,
        wordMuteRules: "banword, /(a|a)+$/",
        wordMuteMode: "hide",
        wordMuteMaxChars: 900,
        wordMuteMaxLines: 12,
        features: { mute_keywords_long_messages: true },
      });
    }
    return null;
  };
  T.refreshConfig();
  await new Promise((r) => setTimeout(r, 15));
  assert.equal(T.waveO.wordMuteRules.length, 1, "refreshConfig must compile safe wordMuteRules and reject ReDoS");
  assert.equal(T.waveO.wordMuteMode, "hide");
  assert.equal(T.waveO.wordMuteMaxChars, 900);
  assert.equal(T.waveO.wordMuteMaxLines, 12);
  sandbox.__bridgeResponder = null;

  T.waveO.wordMuteMode = "hide";
  T.waveO.wordMuteRules = T.compileWordRules(["spoiler"]);
  const wmStreamMod = {
    createChannelStream: () => [
      { type: "MESSAGE", content: { id: "keep_ok", content: "hi" } },
      { type: "MESSAGE", content: { id: "drop_sp", content: "contains spoiler" } },
    ],
  };
  T.patchExportObject(wmStreamMod, 622);
  assert.equal(wmStreamMod.createChannelStream().length, 1);
  T.waveO.wordMuteMode = "collapse";
  T.waveO.wordMuteRules = [];
  T.waveO.wordMuteMaxChars = 1800;
  T.waveO.wordMuteMaxLines = 25;

  // Passive lastSeen: batch PRESENCE_UPDATES allowlists online/idle/dnd, ignores undefined/offline/invisible, 15s dedup, clock-skew guard, 500-entry LRU, & LOGOUT wipe
  flux.dispatch({ type: "LOGOUT" });
  assert.equal(T.waveO.revealedMutedOrder.length, 0, "LOGOUT must clear revealedMutedOrder");
  flux.dispatch({
    type: "PRESENCE_UPDATES",
    updates: [
      { user: { id: "ls_online" }, status: "online" },
      { user: { id: "ls_idle" }, status: "idle" },
      { user: { id: "ls_undef" } },
      { user: { id: "ls_offline" }, status: "offline" },
      { user: { id: "ls_invis" }, status: "invisible" },
    ],
  });
  assert.ok(typeof T.waveO.lastSeenByUser["ls_online"] === "number");
  assert.ok(typeof T.waveO.lastSeenByUser["ls_idle"] === "number");
  assert.equal(T.waveO.lastSeenByUser["ls_undef"], undefined, "undefined presence status must NOT stamp lastSeen");
  assert.equal(T.waveO.lastSeenByUser["ls_offline"], undefined, "offline presence must NOT stamp lastSeen");
  assert.equal(T.waveO.lastSeenByUser["ls_invis"], undefined, "invisible presence must NOT stamp lastSeen");
  assert.equal(T.recordLastSeen("ls_dedup", 100000), true);
  assert.equal(T.recordLastSeen("ls_dedup", 105000), false, "15s dedup window must coalesce rapid events");
  assert.equal(T.recordLastSeen("ls_dedup", 90000), false, "Backward clock skew must not overwrite newer lastSeen");
  assert.equal(T.recordLastSeen("ls_dedup", 120000), true);
  for (let i = 0; i < 520; i++) {
    T.recordLastSeen("ls_lru_" + i, 200000 + i * 20000);
  }
  assert.equal(T.waveO.lastSeenOrder.length, 500, "lastSeen LRU must stay strictly capped at 500 entries");
  assert.equal(T.waveO.lastSeenByUser["ls_lru_0"], undefined, "Oldest LRU entry must be evicted");
  assert.ok(typeof T.waveO.lastSeenByUser["ls_lru_519"] === "number");

  // Restore full feature map after Wave S refreshConfig mock before running Wave Q assertions
  Object.assign(T.liveCfg.features, features);

  // Wave Q runtime verification for ALL 31 previously unwired Discord features + Fifix v0.1.17 scrollable expandBar
  const waveQMod = {
    getChatInputProps: () => ({ multiline: false, scrollEnabled: false, maxHeight: 120 }),
    getTypingUsersDisplay: () => "Alice is typing...",
    getDirectMessagesHeaderActions: () => [],
    getChannelHeaderActions: () => [],
    getChannelListSections: () => [{ id: "text", title: "Text", channelIds: ["c1"] }],
    getUnreadInboxItems: () => [{ id: "a", mentionCount: 1 }, { id: "b", mentionCount: 5 }],
    getQuickSettingsPanelItems: () => [],
    shouldRenderUiSlot: () => true,
    getChatBackgroundStyle: () => ({ backgroundColor: "#000" }),
    getTabBarProfileBadge: () => ({}),
    getFriendsSectionHeader: (lbl) => lbl,
    confirmBlockUser: () => "dialog_shown",
    getCustomStatusPresets: () => [],
    prepareIncomingTranslation: (t) => t,
    prepareOutgoingTranslation: (t) => t,
    getMessageActions: () => [],
    getUserProfileActions: () => [],
    getProfileMutualSections: () => [],
    getRoleSheetData: () => ({ name: "Mod" }),
    getGuildProfileSummary: () => ({ name: "KazeXor" }),
    getGuildModActions: () => [],
    getFriendInviteOptions: () => ({ directLinkEnabled: false }),
    getBottomSheetMaxHeight: () => 950,
    getExpressionActions: () => [],
    getGifSearchProvider: () => "klipy",
    formatMediaPickerItem: () => ({ name: "photo.jpg" }),
  };
  T.patchExportObject(waveQMod, 621);

  const chatProps = waveQMod.getChatInputProps();
  assert.equal(chatProps.multiline, true);
  assert.equal(chatProps.scrollEnabled, true);
  assert.ok(chatProps.maxHeight >= 220);

  const typingDisp = waveQMod.getTypingUsersDisplay("c1", [{ id: "100", username: "alice", avatar: "abc" }]);
  assert.equal(typingDisp.avatars.length, 1);
  assert.ok(typingDisp.avatars[0].avatarUrl.includes("cdn.discordapp.com/avatars/100/abc.png"));

  assert.ok(waveQMod.getDirectMessagesHeaderActions().some((a) => a.id === "zaxor_read_all"));
  const chActions = waveQMod.getChannelHeaderActions({ id: "99", guild_id: "55", type: 2 });
  assert.ok(chActions.some((a) => a.id === "zaxor_jump_first"));
  assert.ok(chActions.some((a) => a.id === "zaxor_vc_status"));

  T.waveO.favoriteChannelIds["fav_1"] = true;
  assert.equal(waveQMod.getChannelListSections("55")[0].id, "zaxor_favorites");
  assert.equal(waveQMod.getUnreadInboxItems()[0].id, "b");
  assert.ok(waveQMod.getQuickSettingsPanelItems().some((i) => i.id === "zaxor_quick_privacy"));
  T.waveO.hiddenSlotIds["nitro_gift_slot"] = true;
  assert.equal(waveQMod.shouldRenderUiSlot("nitro_gift_slot"), false);
  T.waveO.channelWallpapers["c1"] = { uri: "file:///wp.jpg", opacity: 0.4 };
  assert.equal(waveQMod.getChatBackgroundStyle("c1").wallpaperUri, "file:///wp.jpg");
  assert.equal(waveQMod.getTabBarProfileBadge().compactYouBar, true);
  assert.equal(waveQMod.getFriendsSectionHeader("Online", 12, 48), "Online (12/48)");
  let blockedUid = null;
  waveQMod.confirmBlockUser("u42", (id) => { blockedUid = id; });
  assert.equal(blockedUid, "u42");
  T.waveO.statusPresets.push({ text: "Deep Focus", emoji: "zap" });
  assert.equal(waveQMod.getCustomStatusPresets().length, 1);
  assert.equal(waveQMod.prepareIncomingTranslation("Hello <@123>", "vi").tokens.length, 1);
  assert.equal(waveQMod.prepareOutgoingTranslation("Hi `code`", "en").tokens.length, 1);
  const msgActs = waveQMod.getMessageActions({ id: "m1", content: "hi", author: { username: "bob" }, attachments: [{ url: "https://cdn.discordapp.com/a.png?width=200" }] });
  assert.ok(msgActs.some((a) => a.id === "zaxor_share_quote"));
  assert.ok(msgActs.some((a) => a.id === "zaxor_raw_json"));
  assert.ok(msgActs.some((a) => a.id === "zaxor_save_attachments"));
  const profActs = waveQMod.getUserProfileActions({ id: "175928847299117063", username: "bob", avatarUrl: "https://cdn.discordapp.com/a.png?size=64" }, {});
  assert.ok(profActs.some((a) => a.id === "zaxor_copy_profile"));
  assert.ok(profActs.some((a) => a.id === "zaxor_save_profile_media"));
  assert.equal(waveQMod.getProfileMutualSections("u1", [{ id: "gdm1", type: 3, recipients: ["u1", "u2"] }])[0].id, "zaxor_mutual_group_dms");
  const roleSheet = waveQMod.getRoleSheetData({ permissions: "8" }, ["u1"]);
  assert.ok(Array.isArray(roleSheet.decodedPermissions.granted));
  assert.ok(roleSheet.decodedPermissions.granted.includes("ADMINISTRATOR"));
  assert.equal(roleSheet.memberCount, 1);
  assert.equal(waveQMod.getGuildProfileSummary({ id: "175928847299117063", memberCount: 500, presenceCount: 42 }).exactMemberCount, 500);
  assert.ok(waveQMod.getGuildModActions({ id: "g1" }, true).some((a) => a.id === "zaxor_pause_invites"));
  assert.equal(waveQMod.getFriendInviteOptions().directLinkEnabled, true);
  assert.equal(waveQMod.getBottomSheetMaxHeight(1000), 680);
  assert.ok(waveQMod.getExpressionActions({ url: "https://cdn.discordapp.com/emojis/1.png?size=48" }).some((a) => a.id === "zaxor_save_expression"));
  assert.equal(waveQMod.getGifSearchProvider(), "tenor");
  assert.equal(waveQMod.formatMediaPickerItem({ size: 2048 }).sizeBadge, "2.0 KB");

  // RowGenerator device indicators + user local timezones
  T.waveO.userTimezones["u_tz"] = 420;
  const rowGenQ = { generate: (d) => ({ message: { id: "m_tz", authorId: "u_tz", content: "hi" } }), generateRow: () => {} };
  T.patchExportObject(rowGenQ, 622);
  const outRowQ = rowGenQ.generate({ clientStatus: { desktop: "online", mobile: "idle" } });
  assert.equal(outRowQ.message.clientDevices.length, 2);
  assert.ok(/^\d\d:\d\d$/.test(outRowQ.message.authorLocalTime));

  // ==================== Wave V (12 Bettercord/Fifix/JaPatch + Original) LIVE ON + OFF Tests ====================
  Object.assign(T.liveCfg.features, features);
  assert.ok(sandbox.__zaxorWaveV, "window.__zaxorWaveV runtime API must be exposed");

  const waveVMod = {
    getReactionSheetData: (msg) => Object.freeze({ messageId: msg.id, reactions: msg.reactions }),
    getVoiceCallBanners: () => [{ id: "stock_banner", text: "Connected" }],
    getVoiceControlPill: () => Object.freeze({ label: "Voice" }),
    getVoiceChannelPreview: (ch) => Object.freeze({ channelId: ch.id, name: ch.name, userLimit: ch.userLimit }),
    formatChannelListItem: (ch) => Object.freeze({ id: ch.id, name: ch.name }),
    getVoiceProfileStats: () => Object.freeze({ userId: "self" }),
    getPostCallSummaryCard: () => null,
    getMemberRoleActions: () => [{ id: "stock_role_act", label: "View" }],
    formatForumPostCard: (card) => Object.freeze(card),
    getChannelJumpBarItems: () => [{ id: "stock_jump", label: "Top" }],
    getVoiceAudioMetrics: (lvl) => Object.freeze({ inputLevel: lvl }),
    onLocalAudioLevel: (lvl) => lvl,
    getChannelHeaderSubtitle: () => "General topic",
    formatMemberListRow: (row) => Object.freeze(row),
  };
  T.patchExportObject(waveVMod, 700);

  // V1. detailed_message_reactors (ON + sort modes + RowGenerator + OFF stock restore)
  const sampleReactions = [
    { emoji: { name: "fire", id: "1" }, count: 5, count_details: { burst: 2, normal: 3 }, me: true, reactors: ["u1", "u2"] },
    { emoji: { name: "alpha", id: "" }, count: 8, count_details: { burst: 0, normal: 8 }, me: false, reactors: ["u3"] },
    { emoji: { name: "zap", id: "2" }, count: 4, count_details: { burst: 4, normal: 0 }, me_burst: true, reactors: ["u4", "u5", "u6"] },
  ];
  const rxSheetOn = waveVMod.getReactionSheetData({ id: "m_rx", reactions: sampleReactions }, "super");
  assert.equal(rxSheetOn.totalReactionCount, 17);
  assert.equal(rxSheetOn.superReactionCount, 6);
  assert.equal(rxSheetOn.standardReactionCount, 11);
  assert.equal(rxSheetOn.detailedSummary.hasSuperReactions, true);
  assert.equal(rxSheetOn.detailedSummary.items[0].name, "zap", "sortMode=super must rank highest burst count first");
  assert.equal(T.buildDetailedReactionSummary(sampleReactions, "total").items[0].name, "alpha");
  assert.equal(T.buildDetailedReactionSummary(sampleReactions, "name").items[0].name, "alpha");
  const rxRowGen = { generate: () => ({ message: Object.freeze({ id: "m_rx_row", content: "yo", reactions: sampleReactions }) }), generateRow: () => {} };
  T.patchExportObject(rxRowGen, 701);
  assert.equal(rxRowGen.generate({}).message.reactionDetails.totalCount, 17);
  T.liveCfg.features.detailed_message_reactors = false;
  const rxSheetOff = waveVMod.getReactionSheetData({ id: "m_rx", reactions: sampleReactions }, "super");
  assert.equal(rxSheetOff.detailedSummary, undefined, "detailed_message_reactors OFF must restore exact stock sheet");
  assert.equal(rxRowGen.generate({}).message.reactionDetails, undefined, "detailed_message_reactors OFF must not enrich RowGenerator");
  T.liveCfg.features.detailed_message_reactors = true;

  // V2, V3, V4, V5: Voice Wave V suite (muted_voice_join_reminder, voice_participant_count_badge, cumulative_voice_time_ledger, post_call_voice_summary)
  const vcStoreMock = {
    getVoiceStatesForChannel: (cid) => (cid === "vc_wavev" ? { u1: { channelId: cid }, u2: { channelId: cid }, u3: { channelId: cid } } : {}),
  };
  T.patchExportObject(vcStoreMock, 702);

  // V3. voice_participant_count_badge ON + OFF
  const vcPrevOn = waveVMod.getVoiceChannelPreview({ id: "vc_wavev", name: "Lounge", userLimit: 10 });
  assert.equal(vcPrevOn.participantCount, 3);
  assert.equal(vcPrevOn.participantBadge, "3/10 in voice");
  const vcListOn = waveVMod.formatChannelListItem({ id: "vc_wavev", name: "Lounge", type: 2, userLimit: 0 });
  assert.equal(vcListOn.voiceParticipantCount, 3);
  assert.equal(vcListOn.voiceParticipantBadge, "3 in voice");
  T.liveCfg.features.voice_participant_count_badge = false;
  const vcPrevOff = waveVMod.getVoiceChannelPreview({ id: "vc_wavev", name: "Lounge", userLimit: 10 });
  assert.equal(vcPrevOff.participantBadge, undefined, "voice_participant_count_badge OFF must restore stock preview");
  assert.equal(waveVMod.formatChannelListItem({ id: "vc_wavev", name: "Lounge", type: 2 }).voiceParticipantBadge, undefined);
  T.liveCfg.features.voice_participant_count_badge = true;

  // V2. muted_voice_join_reminder ON + speaking while muted + unmute clears + OFF
  flux.dispatch({ type: "LOGOUT" });
  flux.dispatch({ type: "CONNECTION_OPEN", user: { id: "self_wv" }, guilds: [] });
  flux.dispatch({
    type: "VOICE_STATE_UPDATES",
    voiceStates: [{ userId: "self_wv", channelId: "vc_wv_1", sessionId: "swv1", selfMute: true, selfDeaf: false }],
  });
  assert.equal(sandbox.__zaxorWaveV.getMutedReminder().reason, "joined_muted");
  assert.ok(waveVMod.getVoiceCallBanners().some((b) => b.id === "zaxor_muted_reminder"));
  assert.equal(waveVMod.getVoiceControlPill().mutedReminderPill, "Mic muted on join");
  // Attempting to speak while muted updates reminder pill
  monoClock += 6000;
  flux.dispatch({ type: "SPEAKING", userId: "self_wv", speakingFlags: 1 });
  assert.equal(sandbox.__zaxorWaveV.getMutedReminder().reason, "speaking_while_muted");
  assert.equal(waveVMod.getVoiceControlPill().mutedReminderPill, "You are muted");
  // OFF hides reminder pill immediately
  T.liveCfg.features.muted_voice_join_reminder = false;
  assert.equal(waveVMod.getVoiceCallBanners().some((b) => b.id === "zaxor_muted_reminder"), false);
  assert.equal(waveVMod.getVoiceControlPill().mutedReminderPill, undefined);
  assert.equal(sandbox.__zaxorWaveV.getMutedReminder(), null);
  T.liveCfg.features.muted_voice_join_reminder = true;
  // Unmuting clears reminder
  flux.dispatch({
    type: "VOICE_STATE_UPDATES",
    voiceStates: [{ userId: "self_wv", channelId: "vc_wv_1", sessionId: "swv1", selfMute: false, selfDeaf: false }],
  });
  assert.equal(sandbox.__zaxorWaveV.getMutedReminder(), null, "Unmuting must clear muted reminder");

  // V4 + V5: Peak participants + disconnect -> cumulative_voice_time_ledger & post_call_voice_summary ON + OFF
  flux.dispatch({
    type: "VOICE_STATE_UPDATES",
    voiceStates: [
      { userId: "peer_a", channelId: "vc_wv_1", sessionId: "pa1" },
      { userId: "peer_b", channelId: "vc_wv_1", sessionId: "pb1" },
    ],
  });
  // Peer B leaves before self disconnects -> peak must still remember 3!
  flux.dispatch({
    type: "VOICE_STATE_UPDATES",
    voiceStates: [{ userId: "peer_b", channelId: null, sessionId: "pb1" }],
  });
  monoClock += 125_000; // 125 seconds call
  const beforeKvCalls = bridgeCalls.length;
  flux.dispatch({
    type: "VOICE_STATE_UPDATES",
    voiceStates: [{ userId: "self_wv", channelId: null, sessionId: "swv1" }],
  });
  const ledger1 = waveVMod.getVoiceProfileStats().cumulativeVoiceLedger;
  assert.equal(ledger1.totalSeconds, 131); // 6s + 125s = 131s
  assert.equal(ledger1.sessionCount, 1);
  assert.equal(ledger1.byChannel["vc_wv_1"], 131);
  assert.ok(bridgeCalls.slice(beforeKvCalls).some((c) => c[0] === "zaxor-discord-v1:kv_set" && c[1] === "voice_ledger"), "Ledger must persist via native kv_set");
  const summary1 = waveVMod.getPostCallSummaryCard();
  assert.equal(summary1.channelId, "vc_wv_1");
  assert.equal(summary1.durationSec, 131);
  assert.equal(summary1.peakParticipants, 3);

  // Second call accumulates across disconnects!
  flux.dispatch({
    type: "VOICE_STATE_UPDATES",
    voiceStates: [{ userId: "self_wv", channelId: "vc_wv_2", sessionId: "swv2", selfMute: false }],
  });
  monoClock += 69_000;
  flux.dispatch({
    type: "VOICE_STATE_UPDATES",
    voiceStates: [{ userId: "self_wv", channelId: null, sessionId: "swv2" }],
  });
  assert.equal(sandbox.__zaxorWaveV.getVoiceLedger().totalSeconds, 200);
  assert.equal(sandbox.__zaxorWaveV.getVoiceLedger().sessionCount, 2);

  // OFF check for V4 (cumulative_voice_time_ledger) and V5 (post_call_voice_summary)
  T.liveCfg.features.cumulative_voice_time_ledger = false;
  T.liveCfg.features.post_call_voice_summary = false;
  assert.equal(waveVMod.getVoiceProfileStats().cumulativeVoiceLedger, undefined, "Ledger OFF must restore stock profile stats");
  assert.equal(waveVMod.getPostCallSummaryCard(), null, "Post-call summary OFF must restore stock null");
  flux.dispatch({
    type: "VOICE_STATE_UPDATES",
    voiceStates: [{ userId: "self_wv", channelId: "vc_wv_off", sessionId: "swv3", selfMute: false }],
  });
  monoClock += 40_000;
  flux.dispatch({
    type: "VOICE_STATE_UPDATES",
    voiceStates: [{ userId: "self_wv", channelId: null, sessionId: "swv3" }],
  });
  T.liveCfg.features.cumulative_voice_time_ledger = true;
  T.liveCfg.features.post_call_voice_summary = true;
  assert.equal(sandbox.__zaxorWaveV.getVoiceLedger().totalSeconds, 200, "Disabled ledger must not accumulate seconds");
  assert.equal(sandbox.__zaxorWaveV.getLastCallSummary().channelId, "vc_wv_2", "Disabled post-call summary must not overwrite summary");

  // V6. role_options_quick_copy (ON + clipboard helpers + OFF)
  const roleSample = { id: "998877", name: "Admin", color: 0x5865f2, position: 7, permissions: "8" };
  const roleSheetV = waveQMod.getRoleSheetData(roleSample, ["u1", "u2"]);
  assert.equal(roleSheetV.quickCopy.hexColor, "#5865F2");
  assert.equal(roleSheetV.quickCopy.id, "998877");
  assert.equal(roleSheetV.quickCopy.position, 7);
  assert.ok(roleSheetV.quickCopy.permissionsSummary.includes("ADMINISTRATOR"));
  copied = "";
  roleSheetV.quickCopy.copyHexColor();
  assert.equal(copied, "#5865F2");
  const roleActsOn = waveVMod.getMemberRoleActions(roleSample);
  assert.ok(roleActsOn.some((a) => a.id === "zaxor_copy_role_id"));
  assert.ok(roleActsOn.some((a) => a.id === "zaxor_copy_role_color"));
  assert.ok(roleActsOn.some((a) => a.id === "zaxor_copy_role_perms"));
  T.liveCfg.features.role_options_quick_copy = false;
  assert.equal(waveQMod.getRoleSheetData(roleSample, ["u1"]).quickCopy, undefined, "role_options_quick_copy OFF must not attach quickCopy");
  assert.equal(waveVMod.getMemberRoleActions(roleSample).length, 1, "role_options_quick_copy OFF must restore stock role actions");
  T.liveCfg.features.role_options_quick_copy = true;

  // V7. per_channel_quiet_filter (ON: quiet/allow via /x0r-quiet & API + OFF restores stock shouldNotify)
  const notifVMod = { shouldNotify: (_m, _c, _d) => true };
  T.patchExportObject(notifVMod, 703);
  const sentBeforeQuiet = sentMsgs.length;
  msgMod.sendMessage("ch_noisy_v", { content: "/x0r-quiet quiet" });
  assert.equal(sentMsgs.length, sentBeforeQuiet, "/x0r-quiet must be handled locally without sending");
  assert.equal(notifVMod.shouldNotify({ channel_id: "ch_noisy_v" }, "ch_noisy_v", false), false, "Quiet channel must suppress notifications");
  const notifBlockedMod = { shouldNotify: () => false };
  T.patchExportObject(notifBlockedMod, 704);
  msgMod.sendMessage("ch_vip_v", { content: "/x0r-quiet allow" });
  assert.equal(notifBlockedMod.shouldNotify({ channel_id: "ch_vip_v" }, "ch_vip_v", false), true, "Allowlisted channel must permit notifications");
  T.liveCfg.features.per_channel_quiet_filter = false;
  assert.equal(notifVMod.shouldNotify({ channel_id: "ch_noisy_v" }, "ch_noisy_v", false), true, "per_channel_quiet_filter OFF must restore stock notifications");
  assert.equal(notifBlockedMod.shouldNotify({ channel_id: "ch_vip_v" }, "ch_vip_v", false), false, "per_channel_quiet_filter OFF must restore stock false");
  T.liveCfg.features.per_channel_quiet_filter = true;
  msgMod.sendMessage("ch_noisy_v", { content: "/x0r-quiet clear" });
  assert.equal(notifVMod.shouldNotify({ channel_id: "ch_noisy_v" }, "ch_noisy_v", false), true);

  // V8. compact_thread_forum_cards (ON collapses verbose body & caps tags + OFF restores stock)
  const verboseForumCard = {
    id: "post_1",
    title: "Release notes",
    previewText: "Line one\nLine two with a very long verbose body that exceeds seventy-two characters easily for testing compact thread cards",
    showMediaPreview: true,
    appliedTags: ["t1", "t2", "t3", "t4"],
  };
  const compactOn = waveVMod.formatForumPostCard(verboseForumCard);
  assert.equal(compactOn.compactMode, true);
  assert.equal(compactOn.maxPreviewLines, 1);
  assert.equal(compactOn.showMediaPreview, false);
  assert.ok(compactOn.previewText.length <= 72 && compactOn.previewText.endsWith("..."));
  assert.equal(compactOn.appliedTags.length, 2);
  assert.equal(verboseForumCard.appliedTags.length, 4, "Original card must not be mutated");
  T.liveCfg.features.compact_thread_forum_cards = false;
  const compactOff = waveVMod.formatForumPostCard(verboseForumCard);
  assert.equal(compactOff.compactMode, undefined);
  assert.equal(compactOff.showMediaPreview, true);
  assert.equal(compactOff.appliedTags.length, 4);
  T.liveCfg.features.compact_thread_forum_cards = true;

  // V9. quick_pin_thread_jump_bar (ON tracks pins & active threads + archive removes + OFF restores stock)
  flux.dispatch({ type: "CHANNEL_PINS_UPDATE", channelId: "ch_jump_1", guildId: "g_jump_1", lastPinMessageId: "pin_9001" });
  flux.dispatch({ type: "THREAD_CREATE", channel: { id: "th_7001", parent_id: "ch_jump_1", guild_id: "g_jump_1", name: "Bug Triage" } });
  const jumpItemsOn = waveVMod.getChannelJumpBarItems({ id: "ch_jump_1", guild_id: "g_jump_1" });
  const pinJumpAct = jumpItemsOn.find((a) => a.id === "zaxor_jump_latest_pin");
  const thJumpAct = jumpItemsOn.find((a) => a.id === "zaxor_jump_active_thread");
  assert.ok(pinJumpAct && pinJumpAct.path === "/channels/g_jump_1/ch_jump_1/pin_9001");
  assert.ok(thJumpAct && thJumpAct.path === "/channels/g_jump_1/th_7001");
  assert.ok(waveQMod.getChannelHeaderActions({ id: "ch_jump_1", guild_id: "g_jump_1", type: 0 }).some((a) => a.id === "zaxor_jump_latest_pin"));
  // Archiving thread removes active thread jump target
  flux.dispatch({ type: "THREAD_UPDATE", channel: { id: "th_7001", parent_id: "ch_jump_1", thread_metadata: { archived: true } } });
  assert.equal(waveVMod.getChannelJumpBarItems({ id: "ch_jump_1", guild_id: "g_jump_1" }).some((a) => a.id === "zaxor_jump_active_thread"), false);
  T.liveCfg.features.quick_pin_thread_jump_bar = false;
  assert.equal(waveVMod.getChannelJumpBarItems({ id: "ch_jump_1", guild_id: "g_jump_1" }).length, 1, "quick_pin_thread_jump_bar OFF must restore stock items");
  T.liveCfg.features.quick_pin_thread_jump_bar = true;

  // V10. voice_audio_clipping_guard (ON detects 3-frame sustained clipping + clears on normal level + OFF no-op)
  // Two hot frames alone must not trigger clipping (transient tolerance)
  flux.dispatch({ type: "AUDIO_INPUT_LEVEL", level: -0.5 });
  flux.dispatch({ type: "AUDIO_INPUT_LEVEL", level: -0.3 });
  assert.equal(sandbox.__zaxorWaveV.getClippingState().isClipping, false);
  // Third consecutive hot frame triggers clipping guard
  flux.dispatch({ type: "AUDIO_INPUT_LEVEL", level: -0.2 });
  const clipMetricsOn = waveVMod.getVoiceAudioMetrics(-0.2);
  assert.equal(clipMetricsOn.clippingGuard.isClipping, true);
  assert.equal(clipMetricsOn.clippingGuard.warningBadge, "CLIP");
  assert.ok(clipMetricsOn.clippingGuard.clipCount >= 1);
  // Normal audio level clears clipping state
  waveVMod.onLocalAudioLevel(-18.0);
  assert.equal(sandbox.__zaxorWaveV.getClippingState().isClipping, false);
  T.liveCfg.features.voice_audio_clipping_guard = false;
  const clipMetricsOff = waveVMod.getVoiceAudioMetrics(-0.1);
  assert.equal(clipMetricsOff.clippingGuard, undefined, "voice_audio_clipping_guard OFF must restore stock metrics");
  assert.equal(sandbox.__zaxorWaveV.getClippingState(), null);
  T.liveCfg.features.voice_audio_clipping_guard = true;

  // V11. offline_channel_notes (ON via /x0r-note + guild/channel hooks + 200-entry LRU eviction + OFF hides notes)
  const sentBeforeNote = sentMsgs.length;
  msgMod.sendMessage("ch_note_1", { content: "/x0r-note Deploy freeze Friday 18:00" });
  assert.equal(sentMsgs.length, sentBeforeNote, "/x0r-note must stay local and never send to Discord");
  assert.equal(sandbox.__zaxorWaveV.getChannelNote("ch_note_1"), "Deploy freeze Friday 18:00");
  assert.equal(waveVMod.getChannelHeaderSubtitle("ch_note_1"), "General topic | Note: Deploy freeze Friday 18:00");
  sandbox.__zaxorWaveV.setChannelNote("g_note_1", "Primary engineering hub");
  assert.equal(waveQMod.getGuildProfileSummary({ id: "g_note_1", memberCount: 10, presenceCount: 2 }).localNote, "Primary engineering hub");
  // Bound LRU strictly at 200 entries
  for (let ni = 0; ni < 210; ni++) {
    T.setChannelNote("lru_ch_" + ni, "Note #" + ni);
  }
  assert.equal(T.waveV.channelNotesOrder.length, 200, "offline_channel_notes LRU must stay strictly capped at 200");
  assert.equal(T.getChannelNote("ch_note_1"), "", "Oldest channel note must be evicted past 200 entries");
  assert.equal(T.getChannelNote("lru_ch_209"), "Note #209");
  T.liveCfg.features.offline_channel_notes = false;
  assert.equal(waveVMod.getChannelHeaderSubtitle("lru_ch_209"), "General topic", "offline_channel_notes OFF must restore stock subtitle");
  assert.equal(T.getChannelNote("lru_ch_209"), "", "offline_channel_notes OFF must return empty note");
  T.liveCfg.features.offline_channel_notes = true;

  // V12. compact_member_sidebar (ON strips decorative subtext/status/flair + OFF restores stock)
  const noisyMemberRow = {
    id: "m_row_1",
    username: "kaze",
    status: "online",
    rowHeight: 56,
    activities: [{ name: "Playing Game" }],
    activityText: "Playing Game",
    subtext: "Listening to Spotify",
    customStatus: "AFK",
    statusText: "Busy coding",
    avatarDecoration: { asset: "deco_1" },
    nameplate: { asset: "np_1" },
  };
  const compactMemOn = waveVMod.formatMemberListRow(noisyMemberRow);
  assert.equal(compactMemOn.compactRow, true);
  assert.equal(compactMemOn.rowHeight, 40);
  assert.equal(compactMemOn.activities.length, 0);
  assert.equal(compactMemOn.activityText, null);
  assert.equal(compactMemOn.subtext, null);
  assert.equal(compactMemOn.customStatus, null);
  assert.equal(compactMemOn.avatarDecoration, null);
  assert.equal(compactMemOn.username, "kaze");
  assert.equal(noisyMemberRow.activityText, "Playing Game", "Original member row must not be mutated");
  T.liveCfg.features.compact_member_sidebar = false;
  const compactMemOff = waveVMod.formatMemberListRow(noisyMemberRow);
  assert.equal(compactMemOff.compactRow, undefined);
  assert.equal(compactMemOff.activityText, "Playing Game");
  assert.equal(compactMemOff.rowHeight, 56);
  T.liveCfg.features.compact_member_sidebar = true;

  // Stripped production bundle verification for Wave V (__zaxorWaveV survives stripping, __ZAXOR_DISCORD_TEST__ absent)
  const prodWaveVSrc = rawSrc
    .replace(/\/\*__ZAXOR_TEST_HOOKS_START__\*\/[\s\S]*?\/\*__ZAXOR_TEST_HOOKS_END__\*\//g, "")
    .replace("/*__ZAXOR_FEATURES__*/{}", JSON.stringify(features));
  const prodWaveVMods = {};
  const prodWaveVSandbox = {
    Date, Math, Number, Object, Array, String, RegExp, Promise, JSON, WeakSet, WeakMap,
    encodeURIComponent, isFinite, isNaN, parseInt,
    setTimeout: () => 1, clearTimeout: () => {}, setInterval: () => 1, clearInterval: () => {},
    performance: { now: () => 30_000 },
    __d: (factory, modId) => { prodWaveVMods[modId] = factory; },
  };
  prodWaveVSandbox.globalThis = prodWaveVSandbox;
  vm.runInNewContext(prodWaveVSrc, prodWaveVSandbox);
  assert.equal(prodWaveVSandbox.__ZAXOR_DISCORD_TEST__, undefined);
  assert.ok(prodWaveVSandbox.__zaxorWaveV, "Stripped production bootstrap must expose __zaxorWaveV");
  const pvExp = { formatMemberListRow: (r) => r, formatForumPostCard: (c) => c };
  prodWaveVSandbox.__d((_g, _r, _d, _a, mod) => { mod.exports = pvExp; }, 9500);
  const pvMod = { exports: {} };
  prodWaveVMods[9500](prodWaveVSandbox, null, null, null, pvMod, pvMod.exports);
  assert.equal(pvMod.exports.formatMemberListRow({ username: "tu", activityText: "noise", rowHeight: 58 }).compactRow, true);
  assert.equal(pvMod.exports.formatForumPostCard({ previewText: "a\nb", showMediaPreview: true }).compactMode, true);

  console.log("[DISCORD BOOTSTRAP TESTS] PASS — all assertions green (incl. Wave M + Wave O + Wave P 7/7 + Wave Q 31 + Wave S wordMute/lastSeen + Wave V 12/12 LIVE ON/OFF & stripped-prod guards)!");
})().catch((err) => {
  console.error(err);
  process.exit(1);
});
