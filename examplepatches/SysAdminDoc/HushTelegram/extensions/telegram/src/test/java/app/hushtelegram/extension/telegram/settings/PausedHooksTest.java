/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Built on SysAdminDoc/Hushfacebook (GPL-3.0).
 */
package app.hushtelegram.extension.telegram.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.ResolveInfo;
import android.net.Uri;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowPackageManager;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.hushtelegram.extension.telegram.ads.Ads;
import app.hushtelegram.extension.telegram.misc.Analytics;
import app.hushtelegram.extension.telegram.misc.UpdateChecks;
import app.hushtelegram.extension.telegram.misc.Stories;
import app.hushtelegram.extension.telegram.misc.Recommendations;
import app.hushtelegram.extension.telegram.misc.Suggestions;
import app.hushtelegram.extension.telegram.misc.LinkRouting;
import app.hushtelegram.extension.telegram.ads.ProxyPromotions;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.BaseSettings;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;

/**
 * What Pause and safe mode promise: every hook a switch runs takes Telegram's own path, and every
 * saved value stays as it is.
 *
 * <p>Each probe is one hook with its switch on. It must change what Telegram does while HushTelegram
 * runs, which is the control, and leave it alone while paused. A family that gains a switch
 * without a probe here fails the first test.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {PausedHooksTest.AvatarScope.class, PausedHooksTest.ProxyScope.class, PausedHooksTest.LinkScope.class, PausedHooksTest.IdScope.class},
        instrumentedPackages = {"app.hushtelegram.extension.telegram.misc", "app.hushtelegram.extension.telegram.ads"})
public class PausedHooksTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final Object DIALOG_AVATAR = new Object();
    private static final Object PREVIEWED_CHANNEL = new Object();
    private static final String PROBE_BROWSER = "org.example.probe.browser";
    private static final String PROBE_URL = "https://example.com/path";
    private static final String TRACKED_URL = PROBE_URL + "?utm_source=probe";
    private static final Object SPONSORED_PROXY_CONTROLLER = new Object();
    private static final Object SPONSORED_PROXY_DIALOG = new Object();

    /** The fixture tests cover the real scope bytecode; this supplies a dialog avatar to probes. */
    @Implements(value = Stories.class, isInAndroidSdk = false)
    public static class AvatarScope {
        @Implementation protected static boolean isDialogAvatar(Object params) {
            return params == DIALOG_AVATAR;
        }

        /** A channel you only previewed; fixture tests cover the real membership check. */
        @Implementation protected static boolean memberOf(Object chat) {
            return chat != PREVIEWED_CHANNEL;
        }
    }

    /** Supplies a known unjoined proxy sponsor; fixture tests cover the real host bridge. */
    @Implements(value = ProxyPromotions.class, isInAndroidSdk = false)
    public static class ProxyScope {
        static int calls;
        @Implementation protected static boolean isSponsoredProxyDialog(Object controller, Object dialog) {
            calls++;
            return controller == SPONSORED_PROXY_CONTROLLER && dialog == SPONSORED_PROXY_DIALOG;
        }
    }

    /** Fixture tests cover native classification; these probes use an ordinary unprotected URL. */
    @Implements(value = LinkRouting.class, isInAndroidSdk = false)
    public static class LinkScope {
        @Implementation protected static boolean protectedByTelegram(Uri uri) { return false; }
    }

    /** Fixture tests verify the native factory. This supplies a local inspection menu to Pause. */
    @Implements(value = app.hushtelegram.extension.telegram.misc.LocalIds.class, isInAndroidSdk = false)
    public static class IdScope {
        @Implementation protected static android.view.View nativeAddRow(Object menu, String text) {
            android.widget.TextView row = new android.widget.TextView(((android.view.View) menu).getContext());
            row.setText(text);
            ((android.widget.FrameLayout) menu).addView(row);
            return row;
        }
    }

    /** One hook with its switch on: true when it changed what Telegram would have done. */
    interface Probe {
        boolean changedTelegram();
    }

    @After
    public void restore() {
        PauseForTests.resume();
        for (BooleanSetting setting : settingsSwitches()) setting.resetToDefault();
        Settings.CHAT_LIST_TITLE_TEXT.resetToDefault();
        ReleaseCheckForTests.forget();
        app.hushtelegram.extension.telegram.misc.DoNotDisturbForTests.forget();
        app.hushtelegram.extension.telegram.misc.CodeFontForTests.restore();
    }

    /**
     * The settings entry's own switches, which no family owns, one probe each, held to the same
     * promise as a family's: paused, or before the settings are ready, a start makes no request.
     */
    private static Map<BooleanSetting, Probe> entryProbes() {
        Map<BooleanSetting, Probe> probes = new LinkedHashMap<>();
        // Loads the check's own settings here, with the context, so a probe run without one reads
        // them rather than loading them.
        ReleaseCheck.Stored.CHECKED_AT.savedValue();
        // A Telegram start a day after the last try asks GitHub for the newest release.
        probes.put(Settings.CHECK_FOR_RELEASES, ReleaseCheckForTests::aStartAsksGitHub);
        return probes;
    }

    private static Map<PatchFamily, List<Probe>> probes() {
        registerProbeBrowser();
        Map<PatchFamily, List<Probe>> probes = new EnumMap<>(PatchFamily.class);
        // A sponsored messages, video ads or search ads request is answered without ever being made,
        // and so is a Plus Messenger banner or native ad load.
        probes.put(PatchFamily.HIDE_ADS, Arrays.asList(Ads::skipSponsoredMessages, Ads::skipVideoAds, Ads::skipSearchAds,
                Ads::skipPlusBanner, Ads::skipPlusNativeAd));
        probes.put(PatchFamily.HIDE_STORIES, Arrays.asList(
                Stories::skipStoryRequests, Stories::hideStoryBar,
                () -> !Stories.showStoryCamera(true),
                () -> Stories.hideAvatarStories(DIALOG_AVATAR),
                () -> Stories.hideAvatarStoryTouches(DIALOG_AVATAR),
                () -> Stories.rowChat(PREVIEWED_CHANNEL) == null));
        probes.put(PatchFamily.HIDE_RECOMMENDATIONS, Arrays.asList(
                Recommendations::skipRecommendations, Recommendations::skipCachedRecommendations,
                () -> {
                    ArrayList<Object> featured = new ArrayList<>();
                    return Recommendations.keyboardFeatured(featured) != featured;
                }));
        probes.put(PatchFamily.HIDE_COMMERCE, Arrays.asList(
                () -> !app.hushtelegram.extension.telegram.misc.Commerce.addSettingsRow(new ArrayList<>(), new Object()),
                () -> !app.hushtelegram.extension.telegram.misc.Commerce.showGiftsTab(true),
                () -> !app.hushtelegram.extension.telegram.misc.Commerce.showWalletRow(true),
                () -> !app.hushtelegram.extension.telegram.misc.Commerce.showAttachWallet(true),
                () -> !app.hushtelegram.extension.telegram.misc.Commerce.showMenuWallet(true),
                () -> !app.hushtelegram.extension.telegram.misc.Commerce.showProfileSendGram(true),
                () -> !app.hushtelegram.extension.telegram.misc.Commerce.showAddressSendGram(true),
                () -> !app.hushtelegram.extension.telegram.misc.Commerce.showTransferSendGram(true),
                app.hushtelegram.extension.telegram.misc.EmojiStatus::hide,
                () -> app.hushtelegram.extension.telegram.misc.EmojiStatus.statusRepeatType(7) != 7));
        probes.put(PatchFamily.HIDE_PROMOTIONAL_BANNERS, Arrays.asList(
                () -> !Suggestions.filterChatList(Collections.singleton("PREMIUM_UPGRADE")).contains("PREMIUM_UPGRADE"),
                () -> Suggestions.birthdayGiftBannerDismissed(false)));
        probes.put(PatchFamily.HIDE_SPONSORED_PROXY, Arrays.asList(
                () -> ProxyPromotions.hideCachedProxyDialog(SPONSORED_PROXY_CONTROLLER, SPONSORED_PROXY_DIALOG),
                () -> !ProxyPromotions.showSelectedDialog(true, SPONSORED_PROXY_CONTROLLER, SPONSORED_PROXY_DIALOG)));
        probes.put(PatchFamily.DISABLE_CALL_DEBUG, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.CallDebug.skipCallDebugUpload(true),
                app.hushtelegram.extension.telegram.misc.CallDebug::skipCallLogFileUpload,
                app.hushtelegram.extension.telegram.misc.CallDebug::skipCallLogUpload,
                app.hushtelegram.extension.telegram.misc.CallRecorderForTests::takesAFrame,
                app.hushtelegram.extension.telegram.misc.CallRecorderForTests::takesAFrameAfterATap,
                app.hushtelegram.extension.telegram.misc.CallRecorderForTests::addsARecordButton));
        // An unsent message's link preview is never asked for, on any compose surface, its draft
        // stays off Telegram's server, what's typed in search stays here too, a search is read for
        // operators, and a sent link's preview comes from the site its rule names.
        probes.put(PatchFamily.DISABLE_DRAFT_PREVIEWS, Arrays.asList(
                app.hushtelegram.extension.telegram.misc.DraftPreviews::skipChatPreview,
                app.hushtelegram.extension.telegram.misc.DraftPreviews::skipSharePreview,
                app.hushtelegram.extension.telegram.misc.DraftPreviews::skipPollPreview,
                app.hushtelegram.extension.telegram.misc.DraftPreviews::skipStoryLinkPreview,
                app.hushtelegram.extension.telegram.misc.DraftPreviews::skipBotSharePreview,
                () -> app.hushtelegram.extension.telegram.misc.LocalDrafts.keepOnPhone(new Object()),
                app.hushtelegram.extension.telegram.misc.LocalSearch::keep,
                () -> app.hushtelegram.extension.telegram.misc.LocalSearch.sent("cat") == null,
                () -> !"none".equals(app.hushtelegram.extension.telegram.misc.LocalSearch.emptyText("none")),
                () -> app.hushtelegram.extension.telegram.misc.LocalSearch.keepsText("cat"),
                () -> app.hushtelegram.extension.telegram.misc.LocalSearch.phones(new Object(), "+15551234",
                        true, true, true, true, false, 0, true, 0, 7, 0L, null),
                app.hushtelegram.extension.telegram.misc.AdvancedSearchForTests::on,
                app.hushtelegram.extension.telegram.misc.LinkPreviewRulesForTests::on));
        // Search's Apps tab neither loads nor draws the Popular apps list, and search keeps to your
        // own chats: no public tab, lookup, account match or hashtag posts, and Downloads opens
        // where it now sits.
        probes.put(PatchFamily.HIDE_POPULAR_APPS, Arrays.asList(
                app.hushtelegram.extension.telegram.misc.PopularApps::skipLoad,
                app.hushtelegram.extension.telegram.misc.PopularApps::hideSection,
                app.hushtelegram.extension.telegram.misc.MyChatsSearch::keep,
                () -> app.hushtelegram.extension.telegram.misc.MyChatsSearch.sent("cat") == null,
                () -> app.hushtelegram.extension.telegram.misc.MyChatsSearch.phones(new Object(), "+15551234",
                        true, true, true, true, false, 0, true, 0, 7, 0L, null),
                () -> !app.hushtelegram.extension.telegram.misc.MyChatsSearch.keepHashtag(new Object(), "#cats", 2),
                app.hushtelegram.extension.telegram.misc.MyChatsSearchForTests::dropsPublicResults,
                app.hushtelegram.extension.telegram.misc.MyChatsSearchForTests::dropsPublicTabs,
                app.hushtelegram.extension.telegram.misc.MyChatsSearchForTests::movesDownloads,
                () -> "ann".equals(app.hushtelegram.extension.telegram.misc.NameFold.fold("𝐀𝐧𝐧", true, false)),
                // New channels and groups join and open, as Telegram's do, while paused.
                () -> app.hushtelegram.extension.telegram.misc.NewChatsBlock.drop(new org.telegram.tgnet.TLRPC.TL_channels_joinChannel(), null),
                app.hushtelegram.extension.telegram.misc.NewChatsBlock::refuseOpen));
        // A sideways swipe on a chat row starts nothing.
        probes.put(PatchFamily.DISABLE_CHAT_SWIPE, Collections.singletonList(
                app.hushtelegram.extension.telegram.misc.ChatSwipe::keepRowStill));
        probes.put(PatchFamily.DISABLE_CHANNEL_PULL, Arrays.asList(
                app.hushtelegram.extension.telegram.misc.ChannelPull::stopBottomPull,
                app.hushtelegram.extension.telegram.misc.ChannelPull::keepChannelStill,
                app.hushtelegram.extension.telegram.misc.ForumTopicPull::stopTopicPull,
                app.hushtelegram.extension.telegram.misc.ForumTopicPull::keepTopicStill,
                // Back from a pinned message is Telegram's own again.
                app.hushtelegram.extension.telegram.misc.PinnedReturnForTests::on));
        probes.put(PatchFamily.NORMAL_PASTE, Arrays.asList(app.hushtelegram.extension.telegram.misc.TextReplacementsForTests::replaces,
                app.hushtelegram.extension.telegram.misc.MessageUndoForTests::offers,
                () -> app.hushtelegram.extension.telegram.misc.LengthCounter.shown(3) == 3, () -> {
            android.content.ClipboardManager clipboard = (android.content.ClipboardManager) RuntimeEnvironment.getApplication()
                    .getSystemService(android.content.Context.CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("text", "plain"));
            return app.hushtelegram.extension.telegram.misc.NormalPaste.contextMenuAction(
                    new android.widget.EditText(RuntimeEnvironment.getApplication()), android.R.id.paste) == android.R.id.pasteAsPlainText;
        }));
        probes.put(PatchFamily.SHOW_LOCAL_IDS, Arrays.asList(() -> {
            android.widget.FrameLayout menu = new android.widget.FrameLayout(RuntimeEnvironment.getApplication());
            app.hushtelegram.extension.telegram.misc.LocalIds.addToProfile(menu, 42, 0);
            // The ID row goes first; other switches (Ignore in groups) add rows of their own under it.
            return menu.getChildCount() > 0
                    && "User ID 42".equals(((android.widget.TextView) menu.getChildAt(0)).getText().toString());
        }, () -> app.hushtelegram.extension.telegram.misc.ProfileDcForTests.row(
                new android.widget.FrameLayout(RuntimeEnvironment.getApplication())),
                app.hushtelegram.extension.telegram.misc.SpecialContactsForTests::records));
        probes.put(PatchFamily.DISABLE_DOUBLE_TAP_REACTIONS, Arrays.asList(
                app.hushtelegram.extension.telegram.misc.DoubleTapReactions::stopReaction,
                () -> app.hushtelegram.extension.telegram.misc.DoubleTapReactions.rows(new Object(), false, false) == null,
                () -> app.hushtelegram.extension.telegram.misc.DoubleTapReactions.spoken(new org.telegram.tgnet.TLRPC.TL_messageReactions()) == null,
                () -> !app.hushtelegram.extension.telegram.misc.DoubleTapReactions.picker(true),
                () -> app.hushtelegram.extension.telegram.misc.DoubleTapReactions.hideEffect(new Object())));
        probes.put(PatchFamily.HIDE_CONTACTS_BLOCK, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.ContactsBlock.rows(new java.util.ArrayList<>(Collections.singletonList("contact"))) == null,
                () -> !app.hushtelegram.extension.telegram.misc.ContactsBlock.placeholder(true)));
        probes.put(PatchFamily.HIDE_GREETING_STICKERS, Collections.singletonList(() -> {
            android.widget.FrameLayout stickers = new android.widget.FrameLayout(RuntimeEnvironment.getApplication());
            app.hushtelegram.extension.telegram.misc.GreetingStickers.measure(stickers, new Object());
            return stickers.getVisibility() == android.view.View.GONE;
        }));
        // After a "Not now", the Contacts tab neither asks again nor marks its icon.
        probes.put(PatchFamily.QUIET_CONTACTS_NAG, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.ContactsNag.skipAsk(declinedContactsPrompt()),
                () -> app.hushtelegram.extension.telegram.misc.ContactsNag.hideBadge(declinedContactsPrompt())));
        // Telegram's holiday check skips its date test and shows the New Year look, and the chat
        // list's title shows the person's own text in place of Telegram's name.
        Settings.CHAT_LIST_TITLE_TEXT.save("Mine");
        probes.put(PatchFamily.HOLIDAY_LOOK, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.HolidayLook.mode() == app.hushtelegram.extension.telegram.misc.HolidayLook.SHOW,
                () -> {
                    android.text.SpannableStringBuilder title = new android.text.SpannableStringBuilder("Telegram");
                    app.hushtelegram.extension.telegram.misc.TitleEmoji.decorate(title);
                    return !"Telegram".contentEquals(title);
                }));
        // Telegram's medium font file is answered with the phone's own face, and so is the variable
        // monospace face Wallet builds itself.
        probes.put(PatchFamily.USE_SYSTEM_FONT, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.SystemFont.typeface("fonts/rmedium.ttf") != null,
                () -> app.hushtelegram.extension.telegram.misc.SystemFont.built("fonts/rmono_var.ttf",
                        android.graphics.Typeface.DEFAULT) != android.graphics.Typeface.DEFAULT,
                () -> {
                    app.hushtelegram.extension.telegram.misc.CodeFontForTests.pickSerifAndStartAgain();
                    return app.hushtelegram.extension.telegram.misc.SystemFont.monospace(
                            android.graphics.Typeface.MONOSPACE) != android.graphics.Typeface.MONOSPACE;
                }));
        // Night's window color, as Telegram reads it from the theme file, turns black, and with a
        // picture saved the list pages' color comes back marked for the picture to show through. A
        // group's wallpaper is left out, and a reply takes the theme's color.
        probes.put(PatchFamily.AMOLED_BLACK, Arrays.asList(() -> {
            app.hushtelegram.extension.telegram.misc.BlackThemeForTests.useStandInIds();
            android.util.SparseIntArray night = new android.util.SparseIntArray();
            night.put(1, 0xFF181819);
            app.hushtelegram.extension.telegram.misc.BlackTheme.loaded("night.attheme", night);
            return night.get(1) == 0xFF000000;
        }, () -> app.hushtelegram.extension.telegram.misc.ChatWallpapers.group(new Object()) == null,
                () -> app.hushtelegram.extension.telegram.misc.PlainReplies.plain(-1, 0), () -> {
            android.content.Context context = RuntimeEnvironment.getApplication();
            try {
                app.hushtelegram.extension.telegram.misc.ListBackgroundForTests.keepPicture(context);
                app.hushtelegram.extension.telegram.misc.ListBackgroundForTests.useIds();
                app.hushtelegram.extension.telegram.misc.ListBackground.refreshing();
                return app.hushtelegram.extension.telegram.misc.ListBackground.mark(1, 0xFFFFFFFF) != 0xFFFFFFFF;
            } finally {
                app.hushtelegram.extension.telegram.misc.ListBackgroundForTests.forget(context);
            }
        }));
        // A finished set of theme colors moves into the phone's palette.
        probes.put(PatchFamily.DYNAMIC_COLORS, Collections.singletonList(
                app.hushtelegram.extension.telegram.misc.DynamicColorsForTests::recolors));
        // A chat that isn't being translated answers that its translate bar is hidden, and the
        // pinned message bar answers hidden too.
        probes.put(PatchFamily.HIDE_TRANSLATE_BAR, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.TranslateBar.hidden(new Object(), 42L),
                app.hushtelegram.extension.telegram.misc.TranslateBar::pinnedBarHidden));
        // A count comes back written in full.
        probes.put(PatchFamily.EXACT_NUMBERS, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.ExactNumbers.format(12345, null) != null));
        // Spoiler text and media only the sender covered come back uncovered, and a letter loses its fourth accent.
        probes.put(PatchFamily.REVEAL_SPOILERS, Arrays.asList(
                app.hushtelegram.extension.telegram.misc.SpoilersForTests::textUncovered,
                app.hushtelegram.extension.telegram.misc.SpoilersForTests::mediaUncovered,
                app.hushtelegram.extension.telegram.misc.ChatRevealForTests::menuActive,
                app.hushtelegram.extension.telegram.misc.ChatRevealForTests::searchActive, () -> {
                    CharSequence marked = new String(new char[]{'a', (char) 0x301, (char) 0x302, (char) 0x303, (char) 0x304});
                    return app.hushtelegram.extension.telegram.misc.StackedMarks.clean(new Object(), marked) != marked;
                }));
        // A drag closes the keyboard.
        probes.put(PatchFamily.HIDE_KEYBOARD_ON_SCROLL, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.ScrollKeyboardForTests.dragCloses()));
        // A volume key in a chat goes to the volume.
        probes.put(PatchFamily.KEEP_VIDEOS_MUTED, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.VolumeKeysForTests.keyGoesToTheVolume(),
                () -> app.hushtelegram.extension.telegram.misc.VideoTurnForTests.turnsEitherWay(),
                app.hushtelegram.extension.telegram.misc.VideoUprightForTests::holdsPortrait));
        // A swipe on a profile's photos goes back.
        probes.put(PatchFamily.SWIPE_BACK_ON_PROFILES, Collections.singletonList(
                () -> !app.hushtelegram.extension.telegram.misc.SwipeBack.touchBlocks(true)));
        // Your own number gets covered, and a new contact screen's share box starts clear.
        probes.put(PatchFamily.HIDE_PHONE_NUMBER, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.HidePhoneForTests.covers(),
                () -> !app.hushtelegram.extension.telegram.misc.ContactShare.startsTicked(new Object(), true, true)));
        // Message times get their seconds.
        probes.put(PatchFamily.MESSAGE_SECONDS, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.MessageTimeForTests.addsSeconds()));
        // Any phone may blur chats, the phone rates as slow, and windows ask for 60 Hz.
        probes.put(PatchFamily.ALLOW_CHAT_BLUR, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.ChatBlur.allowed(),
                () -> app.hushtelegram.extension.telegram.misc.SlowerPhone.performanceClass() == 0,
                () -> app.hushtelegram.extension.telegram.misc.RefreshRate.rate(120f) == 60f));
        // The next voice message doesn't start on its own.
        probes.put(PatchFamily.VOICE_ONE_AT_A_TIME, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.VoicePlaylist.queue(new java.util.ArrayList<>(Collections.singletonList("next"))) == null));
        // Telegram's taps stop vibrating.
        probes.put(PatchFamily.NO_HAPTICS, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.HapticsForTests.quiet()));
        // Reaction effects don't play.
        probes.put(PatchFamily.REACTION_EFFECTS_OFF, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.ReactionEffects.skipped()));
        // Folder tabs show no unread counts, the chat list opens on the picked folder without All Chats
        // and leaves hidden chats out.
        probes.put(PatchFamily.HIDE_FOLDER_COUNTERS, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.FolderTabs.countersHidden(),
                app.hushtelegram.extension.telegram.misc.LaunchFolderForTests::opens,
                app.hushtelegram.extension.telegram.misc.LaunchFolderForTests::leavesOutAllChats,
                app.hushtelegram.extension.telegram.misc.HiddenChatsForTests::leavesOut));
        // New forwards start with the sender hidden.
        probes.put(PatchFamily.FORWARD_HIDE_SENDER, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.ForwardSenderForTests.on()));
        // A voice message opens the full player and gets next and previous.
        probes.put(PatchFamily.VOICE_MUSIC_PLAYER, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.VoicePlayerForTests.voiceOpensThePlayer(),
                () -> app.hushtelegram.extension.telegram.misc.VoiceSkipForTests.voiceGetsSkipButtons()));
        // A download the server didn't flag keeps Telegram's small pieces, Data Saver on a metered
        // network holds neither automatic downloads nor the download mask, a photo nobody pressed HD on
        // and a video under 1000 MB go out at Telegram's usual quality, and Telegram picks a story's
        // copy, its bitrate and its canvas. Pictures, channel updates and notifications come in as usual.
        probes.put(PatchFamily.FASTER_DOWNLOADS, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.DownloadSpeed.fast(false),
                () -> app.hushtelegram.extension.telegram.misc.DataSaverDownloadsForTests.holdsOnMeteredDataSaver(),
                () -> app.hushtelegram.extension.telegram.misc.DataSaverDownloadsForTests.holdsMaskOnMeteredDataSaver(),
                () -> app.hushtelegram.extension.telegram.misc.MediaQuality.hdPhoto(false),
                () -> app.hushtelegram.extension.telegram.misc.MediaQuality.videoLimit(0x3e800000L) < 0,
                () -> app.hushtelegram.extension.telegram.misc.StoryQuality.smallerCopies(new java.util.ArrayList<>(Collections.singletonList("small"))) == null,
                () -> app.hushtelegram.extension.telegram.misc.StoryQuality.videoBitrate(640_000) > 640_000,
                () -> app.hushtelegram.extension.telegram.misc.StoryQuality.photoWidth(640) > 640,
                () -> app.hushtelegram.extension.telegram.misc.UltraLiteForTests.on()));
        // A finished file from a message is queued for a copy in Download/Telegram, and so are one from
        // a chat that doesn't allow saving and a view-once photo. An APK in Shared media gets its own icon,
        // and the Files tab makes room for its row of types.
        probes.put(PatchFamily.SAVE_DOWNLOADS, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.SaveDownloadsForTests.queuesACopy(),
                () -> app.hushtelegram.extension.telegram.misc.SaveDownloadsForTests.queuesARestrictedCopy(),
                () -> app.hushtelegram.extension.telegram.misc.SaveDownloadsForTests.queuesATimedCopy(),
                () -> app.hushtelegram.extension.telegram.misc.FileIconsForTests.on(),
                PausedHooksTest::filesTabHasTypes));
        // Flipping the switch on asks Telegram for the folders.
        probes.put(PatchFamily.CHAT_TYPE_FOLDERS, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.ChatTypeFoldersForTests.asksForFolders()));
        // A stranger's notification goes out silently.
        probes.put(PatchFamily.SILENCE_NON_CONTACTS, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.NonContactsForTests.on()));
        // A hidden archive stays out of the chat list.
        probes.put(PatchFamily.DISABLE_ARCHIVE_PULL, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.ArchivePullForTests.on()));
        // The attachment camera starts on the rear lens, and a photo skips the shutter sound.
        probes.put(PatchFamily.REAR_CAMERA_FIRST, Arrays.asList(
                () -> !app.hushtelegram.extension.telegram.misc.RearCamera.front(true),
                () -> app.hushtelegram.extension.telegram.misc.CameraShutterForTests.quiets()));
        // The attachment gallery is built without its camera tile.
        probes.put(PatchFamily.HIDE_GALLERY_CAMERA_TILE, Collections.singletonList(
                () -> !app.hushtelegram.extension.telegram.misc.GalleryCameraTile.tile(true)));
        // A sticker skips its time.
        probes.put(PatchFamily.HIDE_STICKER_TIME, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.StickerTimeForTests.on()));
        // A sticker takes the picked size.
        probes.put(PatchFamily.CHANGE_STICKER_SIZE, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.StickerSizeForTests.on()));
        // A mention in a muted chat stays quiet.
        probes.put(PatchFamily.IGNORE_MUTED_MENTIONS, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.MutedMentionsForTests.on()));
        // A blocked person's group messages are left out, and so are an ignored person's.
        probes.put(PatchFamily.HIDE_BLOCKED_IN_GROUPS, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.BlockedSendersForTests.on(),
                () -> app.hushtelegram.extension.telegram.misc.BlockedSendersForTests.ignoreListOn(),
                () -> app.hushtelegram.extension.telegram.misc.BlockedSendersForTests.repliesOn(),
                () -> app.hushtelegram.extension.telegram.misc.BlockedSendersForTests.unblockAll()));
        // Messages that match a filter are left out.
        probes.put(PatchFamily.HIDE_BY_KEYWORD, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.MessageFiltersForTests.on()));
        // Settings loses Telegram Features and Contacts loses Invite Friends.
        probes.put(PatchFamily.HIDE_FEATURES_AND_INVITE, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.FeaturesInviteForTests.on()));
        // A message's long-press menu offers Repeat, Copy photo, Message details and Quick forward, each under its own switch.
        probes.put(PatchFamily.MESSAGE_MENU_REPEAT, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.MessageMenuForTests.repeatOn(),
                () -> app.hushtelegram.extension.telegram.misc.MessageMenuForTests.copyPhotoOn(),
                () -> app.hushtelegram.extension.telegram.misc.MessageMenuForTests.detailsOn(),
                () -> app.hushtelegram.extension.telegram.misc.MessageMenuForTests.quickForwardOn()));
        // A message another person deletes stays on the phone, and its deleted label can be red.
        probes.put(PatchFamily.KEEP_DELETED_MESSAGES, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.KeepDeleted.on(),
                () -> app.hushtelegram.extension.telegram.misc.KeepDeletedForTests.paintsRed()));
        // A sticker, a GIF, a voice message, a round video message, a typed message, a tapped command, a call
        // and a voice chat's join each ask first, under their own switches, and what's sent makes no sound.
        probes.put(PatchFamily.ASK_BEFORE_STICKER, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.SendConfirmForTests.stickerOn(),
                () -> app.hushtelegram.extension.telegram.misc.SendConfirmForTests.gifOn(),
                () -> app.hushtelegram.extension.telegram.misc.SendConfirmForTests.voiceOn(),
                () -> app.hushtelegram.extension.telegram.misc.SendConfirmForTests.roundVideoOn(),
                () -> app.hushtelegram.extension.telegram.misc.SendConfirmForTests.messageOn(),
                () -> app.hushtelegram.extension.telegram.misc.SendConfirmForTests.commandOn(),
                () -> app.hushtelegram.extension.telegram.misc.SendConfirmForTests.callOn(),
                () -> app.hushtelegram.extension.telegram.misc.SendConfirmForTests.joinOn(),
                () -> app.hushtelegram.extension.telegram.misc.SilentSendForTests.quiets()));
        // Translation only works while the switch is on.
        probes.put(PatchFamily.OUTSIDE_TRANSLATE, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.OutsideTranslateForTests.active(),
                () -> app.hushtelegram.extension.telegram.misc.TranslateTypedForTests.on()));
        // A channel's bar keeps Search, Direct messages and Info, and its posts keep their share button.
        probes.put(PatchFamily.HIDE_CHANNEL_BUTTONS, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.ChannelButtonsForTests.on(),
                () -> app.hushtelegram.extension.telegram.misc.ChannelMuteForTests.on(),
                () -> app.hushtelegram.extension.telegram.misc.ChannelShare.on()));
        // The message box keeps its Send as, gift, bot commands and AI buttons, and a channel's bell.
        probes.put(PatchFamily.HIDE_SEND_AS, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.ChannelButtonsForTests.sendAsOn(),
                () -> !app.hushtelegram.extension.telegram.misc.MessageBar.gift(1),
                () -> app.hushtelegram.extension.telegram.misc.MessageBar.slash(0),
                () -> !app.hushtelegram.extension.telegram.misc.MessageBar.bell(1),
                () -> !app.hushtelegram.extension.telegram.misc.MessageBar.ai(1)));
        // The main screen keeps its Contacts tab, and a swipe from Chats lands on its page. Its bar
        // keeps Telegram's 72 dp height.
        probes.put(PatchFamily.HIDE_CONTACTS_TAB, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.MainTabs.skipsContacts(0, 1) != 1,
                () -> app.hushtelegram.extension.telegram.misc.MainTabs.barHeight(72) != 72,
                () -> app.hushtelegram.extension.telegram.misc.MainTabsForTests.hidesNewMessage(),
                () -> app.hushtelegram.extension.telegram.misc.MainTabsForTests.outlinesBar()));
        // The gallery's camera stays off until a tap, and a tap that asks for the permission wakes it.
        probes.put(PatchFamily.GALLERY_CAMERA_ON_TAP, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.GalleryCamera.keepCameraOff(new Object()),
                () -> app.hushtelegram.extension.telegram.misc.GalleryCamera.wakeOnTap(new Object(), null),
                () -> {
                    Object gallery = new Object();
                    app.hushtelegram.extension.telegram.misc.GalleryCamera.wakeForPermission(gallery);
                    return app.hushtelegram.extension.telegram.misc.GalleryCamera.openWhenReady(gallery, new Object());
                }));
        // A channel's read time is never sent, and neither are Premium screen interactions.
        probes.put(PatchFamily.DISABLE_ANALYTICS, Arrays.asList(
                () -> Analytics.skipReadMetrics(new ArrayList<>()),
                () -> Analytics.skipPremiumAppLog("premium.promo_screen_show"),
                () -> Analytics.skipPremiumAppLog("premium.promo_screen_tap"),
                () -> Analytics.skipPremiumAppLog("premium.promo_screen_accept"),
                () -> Analytics.skipPremiumAppLog("premium.promo_screen_fail"),
                () -> Analytics.skipDeviceAppLog("android_dual_camera"),
                // Ghost mode keeps story views back, and a pause lets them go out.
                () -> app.hushtelegram.extension.telegram.misc.GhostMode.drop(
                        new org.telegram.tgnet.tl.TL_stories.TL_stories_readStories(), null),
                () -> app.hushtelegram.extension.telegram.misc.GhostMode.drop(
                        new org.telegram.tgnet.tl.TL_stories.TL_stories_incrementStoryViews(), null),
                // Typing and going online are kept back too, and a pause lets both go out.
                () -> app.hushtelegram.extension.telegram.misc.GhostMode.drop(new org.telegram.tgnet.TLRPC.TL_messages_setTyping(), null),
                () -> app.hushtelegram.extension.telegram.misc.GhostMode.drop(new org.telegram.tgnet.TLRPC.TL_messages_setEncryptedTyping(), null),
                () -> {
                    org.telegram.tgnet.tl.TL_account.updateStatus status = new org.telegram.tgnet.tl.TL_account.updateStatus();
                    return app.hushtelegram.extension.telegram.misc.GhostMode.drop(status, null) || status.offline;
                },
                // Instant lock shortens Auto-lock, and a pause gives the user's own delay back.
                () -> app.hushtelegram.extension.telegram.misc.InstantLock.autoLockIn(60) != 60,
                // Don't notify contacts asks for a quiet sign-up, and a pause leaves Telegram's own request.
                () -> app.hushtelegram.extension.telegram.misc.QuietSignUp.noJoinedNotifications(0),
                // A photo sent as a file goes out as a copy without its details, and a pause sends the photo itself.
                PausedHooksTest::photoCleaned));
        // Links open in the browser, and Mini Apps and web pages inside Telegram get no location. A
        // page opened inside it turns into an Instant View.
        probes.put(PatchFamily.OPEN_EXTERNAL_LINKS, Arrays.asList(
                PausedHooksTest::externalBrowserOpened,
                PausedHooksTest::instantViewOffered,
                app.hushtelegram.extension.telegram.misc.MiniAppLocation::refuse,
                () -> app.hushtelegram.extension.telegram.misc.MiniAppLocation.location(new android.location.Location("gps")) == null,
                () -> app.hushtelegram.extension.telegram.misc.MiniAppLocation.refusePrompt("https://example.com",
                        (android.webkit.GeolocationPermissions.Callback) (origin, allow, retain) -> { }),
                () -> Boolean.FALSE.equals(app.hushtelegram.extension.telegram.misc.MiniAppLocation.answer(Boolean.TRUE))));
        probes.put(PatchFamily.STRIP_LINK_TRACKING, Arrays.asList(
                () -> PROBE_URL.equals(LinkRouting.cleanOpenedUri(Uri.parse(TRACKED_URL), false, new boolean[1]).toString()),
                () -> PROBE_URL.equals(LinkRouting.cleanShareIntent(new Intent(Intent.ACTION_SEND).setType("text/plain")
                        .putExtra(Intent.EXTRA_TEXT, TRACKED_URL)).getStringExtra(Intent.EXTRA_TEXT)),
                () -> !LinkRouting.addAutologinToken(true)));
        // telegram.org's build never asks the server whether a newer one is out.
        probes.put(PatchFamily.DISABLE_UPDATE_CHECKS, Collections.singletonList(UpdateChecks::skipUpdateCheck));
        probes.put(PatchFamily.REPAIR_FIREBASE_PUSH, Collections.singletonList(PausedHooksTest::firebaseHeaderChanged));
        // A Firebase sign-up signs up the UnifiedPush address instead.
        probes.put(PatchFamily.UNIFIED_PUSH, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.UnifiedPushForTests.swapsFirebase()));
        // The sign-in screen offers Test Backend on an account that isn't on the test servers, and
        // takes the 999 code of a test number.
        probes.put(PatchFamily.TEST_SERVER_SIGN_IN, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.TestServers.shown(0),
                () -> app.hushtelegram.extension.telegram.misc.TestServers.countryState(2, testNumberCode()) == 0));
        // The phone number screen offers a bot token sign-in.
        probes.put(PatchFamily.BOT_TOKEN_SIGN_IN, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.BotSignIn.offered(0)));
        // A screenshot in a secret chat sends no notice, and Telegram's windows stay out of screenshots.
        probes.put(PatchFamily.SUPPRESS_SCREENSHOT_NOTIFICATION, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.ScreenshotNotification.suppress(1),
                app.hushtelegram.extension.telegram.misc.SecureWindows::on));
        // A chat and a message that forbid forwarding allow it, and a chat restricted for copyright or local law opens.
        probes.put(PatchFamily.BYPASS_CHANNEL_RESTRICTIONS, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.ChannelRestrictions.isChatNoForwards(1) == 0,
                () -> app.hushtelegram.extension.telegram.misc.ChannelRestrictions.noForwards(1) == 0,
                () -> app.hushtelegram.extension.telegram.misc.ChannelRestrictions.ignoreRestrictionReason(
                        new ArrayList<>(Collections.singletonList("copyright")))));
        probes.put(PatchFamily.BYPASS_INTEGRITY_CHECK, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.IntegrityBypass.skipIntegrityCheck(1),
                () -> app.hushtelegram.extension.telegram.misc.IntegrityBypass.spoofSignature(1)));
        probes.put(PatchFamily.CROP_GUARD, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.CropGuard.missing(null)));
        // Unpicking the first of several captioned photos asks for the new first photo's caption.
        probes.put(PatchFamily.CAPTION_ORDER, Collections.singletonList(() -> {
            ArrayList<Object> order = new ArrayList<>(Arrays.asList(1, 2));
            app.hushtelegram.extension.telegram.misc.CaptionOrder.before(order, 0, new Object());
            order.remove(0);
            return app.hushtelegram.extension.telegram.misc.CaptionOrder.after(order, 0) != null;
        }));
        // Proxy stays where Telegram puts it, and Do Not Disturb, tapped on, holds no notification or sound.
        app.hushtelegram.extension.telegram.misc.DoNotDisturbForTests.on(true);
        probes.put(PatchFamily.PROXY_MENU, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.ProxyMenu.show(1),
                app.hushtelegram.extension.telegram.misc.DoNotDisturb::quiet,
                () -> !app.hushtelegram.extension.telegram.misc.DoNotDisturb.chatSound(1)));
        // The sign-in button shows, and V2Ray-style servers keeps its local proxy and its entry.
        probes.put(PatchFamily.FREE_PROXIES, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.FreeProxies.signInButton(1),
                app.hushtelegram.extension.telegram.misc.V2RayProxies::wanted));
        probes.put(PatchFamily.MY_MESSAGES, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.MyMessagesForTests.active(),
                PausedHooksTest::deleteMineOffered));
        probes.put(PatchFamily.TEXT_DIRECTION, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.TextDirectionForTests.active()));
        probes.put(PatchFamily.LYRICS, Arrays.asList(
                () -> app.hushtelegram.extension.telegram.misc.LyricsForTests.lyrics(),
                () -> app.hushtelegram.extension.telegram.misc.LyricsForTests.songDates(),
                PausedHooksTest::sleepTimerOffered));
        probes.put(PatchFamily.CHAT_PREVIEW_BUTTONS, Collections.singletonList(
                () -> app.hushtelegram.extension.telegram.misc.ChatPreviewForTests.active()));
        // New messages are looked at for forwarding.
        probes.put(PatchFamily.AUTO_FORWARDING, Collections.singletonList(() -> {
            List<String> before = HookStatus.report();
            app.hushtelegram.extension.telegram.misc.AutoForwarding.onNewMessages(new ArrayList<>(), 0);
            return !before.equals(HookStatus.report());
        }));
        return probes;
    }

    private static android.widget.TextView testNumberCode() {
        android.widget.TextView field = new android.widget.TextView(org.robolectric.RuntimeEnvironment.getApplication());
        field.setText("999");
        return field;
    }

    private static boolean firebaseHeaderChanged() {
        try {
            java.net.URLConnection connection = new java.net.URLConnection(new java.net.URL(
                    "https://firebaseinstallations.googleapis.com/v1/projects/test/installations")) {
                @Override public void connect() { throw new AssertionError("a header hook must not connect"); }
            };
            connection.setRequestProperty("X-Android-Package", "org.telegram.messenger.web");
            String original = "test-installed-signer";
            return !original.equals(app.hushtelegram.extension.telegram.misc.FirebasePush.certificateHeader(connection, original));
        } catch (java.net.MalformedURLException impossible) {
            throw new AssertionError(impossible);
        }
    }

    /** Telegram's prompt flags after a "Not now" in the Contacts tab. */
    private static android.content.SharedPreferences declinedContactsPrompt() {
        android.content.SharedPreferences prefs = org.robolectric.RuntimeEnvironment.getApplication()
                .getSharedPreferences("paused_hooks_contacts", android.content.Context.MODE_PRIVATE);
        prefs.edit().putBoolean("askAboutContacts2", false).commit();
        return prefs;
    }

    /** A browser handling both schemes without a domain restriction, using the runtime's real query. */
    private static void registerProbeBrowser() {
        while (shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity() != null) { }
        ResolveInfo info = new ResolveInfo();
        info.activityInfo = new ActivityInfo();
        info.activityInfo.packageName = PROBE_BROWSER;
        info.activityInfo.name = PROBE_BROWSER + ".BrowserActivity";
        info.activityInfo.enabled = true;
        info.activityInfo.exported = true;
        info.filter = new IntentFilter(Intent.ACTION_VIEW);
        info.filter.addCategory(Intent.CATEGORY_DEFAULT);
        info.filter.addCategory(Intent.CATEGORY_BROWSABLE);
        info.filter.addDataScheme("http");
        info.filter.addDataScheme("https");
        ShadowPackageManager manager = shadowOf(RuntimeEnvironment.getApplication().getPackageManager());
        for (String scheme : new String[]{"http", "https"}) manager.addResolveInfoForIntent(
                new Intent(Intent.ACTION_VIEW, Uri.parse(scheme + "://")).addCategory(Intent.CATEGORY_BROWSABLE), info);
    }

    /** A build with the file types in it makes room for their row over the Files tab's list. */
    private static boolean filesTabHasTypes() {
        PatchFamilyForTests.installed(PatchFamily.Capability.FILE_TYPES);
        try {
            return app.hushtelegram.extension.telegram.misc.FileTypes.height(new android.view.View(RuntimeEnvironment.getApplication()), 1) > 0;
        } finally {
            PatchFamilyForTests.resetCapabilities();
        }
    }

    /** A build whose player was patched for the sleep timer offers it. */
    private static boolean sleepTimerOffered() {
        PatchFamilyForTests.installed(PatchFamily.Capability.SLEEP_TIMER);
        try {
            return app.hushtelegram.extension.telegram.misc.LyricsForTests.sleepTimer();
        } finally {
            PatchFamilyForTests.resetCapabilities();
        }
    }

    /** A build whose chat menu was patched for Delete my messages here offers it. */
    private static boolean deleteMineOffered() {
        PatchFamilyForTests.installed(PatchFamily.Capability.DELETE_MINE);
        try {
            return app.hushtelegram.extension.telegram.misc.MyMessagesForTests.deleteMine();
        } finally {
            PatchFamilyForTests.resetCapabilities();
        }
    }

    /** A build whose browser was patched for Open links in Instant View opens an article as one. */
    private static boolean instantViewOffered() {
        PatchFamilyForTests.installed(PatchFamily.Capability.INSTANT_VIEW_LINKS);
        try {
            return app.hushtelegram.extension.telegram.misc.InstantViewLinksForTests.on();
        } finally {
            PatchFamilyForTests.resetCapabilities();
        }
    }

    /** A JPEG with nothing but a comment to take out of it. */
    private static boolean photoCleaned() {
        java.io.File photo = new java.io.File(RuntimeEnvironment.getApplication().getCacheDir(), "paused.jpg");
        try {
            java.nio.file.Files.write(photo.toPath(), new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xFE, 0, 3, 'x',
                    (byte) 0xFF, (byte) 0xDA, 0, 2, 1, (byte) 0xFF, (byte) 0xD9});
        } catch (java.io.IOException failure) {
            throw new AssertionError(failure);
        }
        return !photo.getPath().equals(app.hushtelegram.extension.telegram.misc.SentPhotos.clean(photo.getPath()));
    }

    /** A true probe is an actual sandbox launch; disabled and paused probes must launch nothing. */
    private static boolean externalBrowserOpened() {
        boolean redirected = LinkRouting.tryOpenExternal(RuntimeEnvironment.getApplication(),
                Uri.parse(PROBE_URL), false, new boolean[1], PROBE_BROWSER);
        Intent launched = shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity();
        assertEquals("routing and the actual browser launch disagree", redirected, launched != null);
        if (launched != null) {
            assertEquals(Intent.ACTION_VIEW, launched.getAction());
            assertEquals(PROBE_BROWSER, launched.getPackage());
            assertEquals(Uri.parse(PROBE_URL), launched.getData());
        }
        return redirected;
    }

    /** Every switch the settings screen can show, read off the class so a new one can't hide. */
    static List<BooleanSetting> settingsSwitches() {
        List<BooleanSetting> switches = new ArrayList<>();
        for (Field field : Settings.class.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) || field.getType() != BooleanSetting.class) continue;
            try {
                switches.add((BooleanSetting) field.get(null));
            } catch (IllegalAccessException unreadable) {
                throw new AssertionError(unreadable);
            }
        }
        return switches;
    }

    private static Set<PatchFamily> switched() {
        Set<PatchFamily> switched = EnumSet.noneOf(PatchFamily.class);
        for (PatchFamily family : PatchFamily.values()) {
            if (!family.switches.isEmpty()) switched.add(family);
        }
        return switched;
    }

    /** Adds a line to [wrong] for every probe that didn't answer [changes]. */
    private static void everyProbe(Map<PatchFamily, List<Probe>> probes, boolean changes, String when,
                                   List<String> wrong) {
        ProxyScope.calls = 0;
        for (Map.Entry<PatchFamily, List<Probe>> entry : probes.entrySet()) {
            for (int i = 0; i < entry.getValue().size(); i++) {
                if (entry.getValue().get(i).changedTelegram() != changes) {
                    wrong.add(entry.getKey().patchName + ", probe " + i + ", " + when
                            + (changes ? ": left Telegram alone" : ": still changed Telegram"));
                }
            }
        }
        int expectedProxyScopeCalls = changes ? 2 : 0;
        if (ProxyScope.calls != expectedProxyScopeCalls) {
            wrong.add("proxy host scope, " + when + ": expected " + expectedProxyScopeCalls
                    + " calls, got " + ProxyScope.calls);
        }
    }

    /** Adds a line to [wrong] for every entry probe that didn't answer [changes]. */
    private static void everyEntryProbe(Map<BooleanSetting, Probe> probes, boolean changes, String when,
                                        List<String> wrong) {
        for (Map.Entry<BooleanSetting, Probe> entry : probes.entrySet()) {
            if (entry.getValue().changedTelegram() != changes) {
                wrong.add(entry.getKey().key + ", " + when + (changes ? ": left Telegram alone" : ": still changed Telegram"));
            }
        }
    }

    @Test
    public void everyHookASwitchRunsTakesTelegramsOwnPathWhilePaused() {
        for (BooleanSetting setting : settingsSwitches()) setting.save(true);
        Map<PatchFamily, List<Probe>> probes = probes();
        assertEquals("every family with a switch needs a probe here", switched(), probes.keySet());
        Map<BooleanSetting, Probe> entry = entryProbes();
        assertEquals("every switch of the settings entry needs a probe here",
                new HashSet<>(PatchFamily.ENTRY_SWITCHES), entry.keySet());

        // Every hook is asked every time, so one run names every hook that broke the promise.
        List<String> wrong = new ArrayList<>();
        everyProbe(probes, true, "running", wrong);
        everyEntryProbe(entry, true, "running", wrong);

        for (HushTelegramPause.Reason why : new HushTelegramPause.Reason[]{
                HushTelegramPause.Reason.SWITCH, HushTelegramPause.Reason.CRASH_LOOP,
                HushTelegramPause.Reason.MARKER_FILE}) {
            PauseForTests.pause(why);
            everyProbe(probes, false, "paused by " + why, wrong);
            everyEntryProbe(entry, false, "paused by " + why, wrong);
        }

        PauseForTests.resume();
        everyProbe(probes, true, "running again", wrong);
        everyEntryProbe(entry, true, "running again", wrong);
        assertEquals(Collections.emptyList(), wrong);
    }

    /** With its switch off, each hook leaves Telegram alone too, so a probe can't pass by luck. */
    @Test
    public void everyHookLeavesTelegramAloneWithItsSwitchOff() {
        for (BooleanSetting setting : settingsSwitches()) setting.save(false);
        List<String> wrong = new ArrayList<>();
        everyProbe(probes(), false, "switched off", wrong);
        everyEntryProbe(entryProbes(), false, "switched off", wrong);
        assertEquals(Collections.emptyList(), wrong);
    }

    /**
     * Telegram can call a hook before its application's onCreate hands HushTelegram the context,
     * from a thread it starts early, and again while setContext is still deciding whether this
     * start runs paused. Until both are done, every hook takes Telegram's own path whatever is
     * saved (see Utils.settingsReady). This JVM's Setting class loaded with a context, so a hook
     * that reads its switch anyway answers on here and is named.
     */
    @Test
    public void untilTheSettingsAreReadyEveryHookTakesTelegramsOwnPath() {
        for (BooleanSetting setting : settingsSwitches()) setting.save(true);
        Map<PatchFamily, List<Probe>> probes = probes();
        assertEquals("every family with a switch needs a probe here", switched(), probes.keySet());
        Map<BooleanSetting, Probe> entry = entryProbes();

        List<String> wrong = new ArrayList<>();
        SettingsContextRule.withoutContext(() -> {
            everyProbe(probes, false, "before the context is set", wrong);
            everyEntryProbe(entry, false, "before the context is set", wrong);
        });
        // Safe mode on, as after three crashed starts: the context is set and the pause undecided.
        BaseSettings.SAFE_MODE.save(true);
        try {
            SettingsContextRule.beforeThePauseIsDecided(() -> {
                everyProbe(probes, false, "before the pause is decided", wrong);
                everyEntryProbe(entry, false, "before the pause is decided", wrong);
            });
        } finally {
            BaseSettings.SAFE_MODE.resetToDefault();
        }
        everyProbe(probes, true, "once they're ready", wrong);
        everyEntryProbe(entry, true, "once they're ready", wrong);
        assertEquals(Collections.emptyList(), wrong);
    }

    @Test
    public void pausedEverySwitchAnswersOffAndKeepsWhatWasSaved() {
        List<BooleanSetting> switches = settingsSwitches();
        assertFalse("found no switches to check", switches.isEmpty());
        for (BooleanSetting setting : switches) setting.save(true);

        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        for (BooleanSetting setting : switches) {
            assertFalse(setting.key + " answered on while paused", setting.get());
            assertTrue(setting.key + " lost what was saved", setting.savedValue());
        }

        PauseForTests.resume();
        for (BooleanSetting setting : switches) {
            assertTrue(setting.key + " stayed off after the pause ended", setting.get());
        }
    }

    /**
     * The Pause row and the paused card say Debug logging keeps working, which is how a paused
     * start gets logged for a report.
     */
    @Test
    public void debugLoggingKeepsWorkingWhilePaused() {
        BaseSettings.DEBUG.save(true);
        try {
            for (HushTelegramPause.Reason why : HushTelegramPause.Reason.values()) {
                if (why == HushTelegramPause.Reason.NONE) continue;
                PauseForTests.pause(why);
                assertTrue("Debug logging answered off while paused by " + why, BaseSettings.DEBUG.get());
            }
        } finally {
            BaseSettings.DEBUG.resetToDefault();
        }
    }
}
