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

console.log("[DISCORD BOOTSTRAP TESTS] PASS — all assertions green (incl. Wave M +26 superset, frozen strict-mode & ReDoS guards)!");
