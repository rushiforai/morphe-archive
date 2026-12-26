// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.messenger;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Switches for the hide and story patches. Each plugin group is inactive until its patch enables it at startup. */
public final class MessengerFeatures {
    private static final String MSG = "com.facebook.messaging.";
    private static final String QP = MSG + "quickpromotion.plugins.";
    private static final String STICKERS = "com.facebook.stickers.keyboardls.";

    /** Messenger asks for each plugin by full class name before building it; these are the names each group refuses. */
    enum Group {
        ADS("ads",
                MSG + "business.ads.plugins.core.BusinessAdsCoreKillSwitch",
                MSG + "business.marketingmessaging.plugins.BusinessMarketingmessagingKillSwitch",
                MSG + "business.plugins.marketingmessaging.BusinessMarketingmessagingKillSwitch",
                MSG + "business.plugins.adcreation.BusinessAdcreationKillSwitch",
                MSG + "marketingmessages.plugins.MarketingmessagesKillSwitch",
                MSG + "nativepagereply.plugins.adscontextprovider.AdsContextProviderKillSwitch",
                MSG + "nativepagereply.plugins.adscontextprovider.threadviewbanner.CTMAdsThreadViewBannerImplementation",
                MSG + "navigation.plugins.promodeadscreationfolder.NavigationPromodeadscreationfolderKillSwitch",
                MSG + "marketplace.plugins.marketplacefolder.threadlistqp.MarketplaceThreadlistQuickPromotionItemSupplierImplementation",
                MSG + "friending.plugins.growthpromotioninboxunit.FriendingGrowthpromotioninboxunitKillSwitch",
                QP + "threadlist.QuickpromotionThreadlistKillSwitch",
                QP + "threadlistmsys.QuickpromotionThreadlistmsysKillSwitch",
                QP + "threadview.QuickpromotionThreadviewKillSwitch",
                QP + "threadviewmsys.QuickpromotionThreadviewmsysKillSwitch"),
        META_AI("metaai",
                MSG + "inbox.tab.plugins.core.tabtoolbarbutton.aihomebutton.AiHomeButtonKillSwitch",
                MSG + "aibot.plugins.tab.tabcontent.MetaAiTabContentImplementation",
                MSG + "aiagent.plugins.tab.tabcontent.MuseTabContentImplementation",
                MSG + "navigation.plugins.aicreationfolder.folderitem.AiCreationFolderItem",
                MSG + "navigation.plugins.aihomefolder.folderitem.AiHomeFolderItem"),
        AI_STICKERS("aistickers",
                STICKERS + "generatedtab.plugins.core.KeyboardlsGeneratedtabCoreKillSwitch",
                MSG + "suggestedkeyboard.plugins.core.composer.rows.genai.GenAiSearchSuggestedRow"),
        CLUTTER("clutter",
                MSG + "friending.plugins.inboxunit.InboxPeopleYouMayKnowSectionKillSwitch",
                MSG + "friending.plugins.inboxthreadlistend.InboxPYMKThreadListEndKillSwitch",
                MSG + "friending.plugins.friendrequestinboxunit.FriendingFriendrequestinboxunitKillSwitch",
                MSG + "inbox2.activenow.upsell.plugins.banner.Inbox2ActivenowUpsellBannerKillSwitch",
                MSG + "storagemanagement.upsells.plugins.upsellbanner.StoragemanagementUpsellsUpsellbannerKillSwitch",
                MSG + "events.plugins.qp.EventsQpKillSwitch",
                MSG + "business.plugins.suggestedreply.SuggestedReplyKillSwitch",
                MSG + "business.plugins.suggestasyoutype.SAYTKillSwitch",
                MSG + "reels.plugins.badge.ReelsBadgeKillSwitch",
                MSG + "navigation.plugins.momentsfolder.NavigationMomentsfolderKillSwitch"),
        EXTRA_TABS("extratabs",
                MSG + "peopletab.plugins.tab.tabcontent.PeopleTabContentImplementation",
                MSG + "inbox.jewel.jeweltab.plugins.core.tabcontent.JewelTabContentImplementation"),
        INSTANTS("instants",
                MSG + "quicksnap.plugins.QuicksnapKillSwitch",
                MSG + "inbox.tab.plugins.core.tabtoolbarbutton.quicksnapbutton.InboxTabCoreTabtoolbarbuttonQuicksnapbuttonKillSwitch",
                MSG + "quicksnap.notify.plugins.quicksnapreaction.QuicksnapNotifyQuicksnapreactionKillSwitch",
                MSG + "quicksnap.notify.plugins.quicksnapsent.QuicksnapNotifyQuicksnapsentKillSwitch",
                MSG + "inbox.jewel.plugins.quicksnapreaction.InboxJewelQuicksnapreactionKillSwitch",
                MSG + "inbox.jewel.plugins.quicksnapsent.InboxJewelQuicksnapsentKillSwitch"),
        GAMES("games",
                MSG + "games.plugins.composerentrypoint.GamesComposerentrypointKillSwitch",
                MSG + "games.plugins.cta.GamesCtaKillSwitch",
                MSG + "games.plugins.dailygamechallenge.GamesDailygamechallengeKillSwitch",
                MSG + "games.plugins.horizongamingchallenge.GamesHorizongamingchallengeKillSwitch",
                MSG + "games.plugins.launcher.mobile.GamesLauncherMobileKillSwitch",
                MSG + "games.plugins.threadlist.GamesThreadlistKillSwitch",
                MSG + "games.tab.plugins.core.GamesTabCoreKillSwitch"),
        STORY_CARDS("storycards",
                MSG + "montage.viewer.activenowmidcard.plugins.MontageViewerActivenowmidcardKillSwitch",
                MSG + "montage.viewer.friendrequestsmidcard.plugins.MontageViewerFriendrequestsmidcardKillSwitch",
                MSG + "montage.viewer.newfriendmidcard.plugins.MontageViewerNewfriendmidcardKillSwitch",
                MSG + "montage.viewer.friendpogcard.plugins.storymidcard.StoryFriendPogCardStoryMidCardProviderImplementation"),
        FRIEND_CARDS("friendcards",
                MSG + "friending.plugins.friendrequestinboxviewbinders.FriendingFriendrequestinboxviewbindersKillSwitch",
                MSG + "friending.plugins.pymkinboxviewbinders.FriendingPymkinboxviewbindersKillSwitch",
                MSG + "friending.plugins.homedrawer.FriendRequestsHomeDrawerKillSwitch",
                MSG + "friendsinboxunit.plugins.inboxunit.FriendsInboxUnitKillSwitch"),
        QR_CODE("qrcode",
                MSG + "inbox.tab.plugins.core.tabtoolbarbutton.qrcodebutton.InboxTabCoreTabtoolbarbuttonQrcodebuttonKillSwitch",
                MSG + "navigation.plugins.qrcodefolder.NavigationQrcodefolderKillSwitch"),
        NEW_MESSAGE("newmessage",
                MSG + "inbox.tab.plugins.core.tabtoolbarbutton.composerbutton.composertoolbarbutton.ComposeButtonTabButtonImplementation"),
        MARK_READ_ITEM("markreaditem",
                MSG + "threadlist.threaditemmenu.plugins.core.markreadmenuitem.MarkReadMenuItemImplementation"),
        CALL_BUTTONS("callbuttons",
                MSG + "rtc.plugins.threadviewbutton.videocalling.implementation.VideoCallingButtonImplementation",
                MSG + "rtc.plugins.threadviewbutton.joincall.implementation.JoinCallButtonImplementation"),
        AVATAR_STICKERS("avatarstickers",
                STICKERS + "avatartab.plugins.core.KeyboardlsAvatartabCoreKillSwitch",
                MSG + "avatar.avatartab.plugins.AvatarAvatartabKillSwitch",
                MSG + "suggestedkeyboard.plugins.core.composer.rows.avatar.AvatarSearchSuggestedRow",
                MSG + "suggestedkeyboard.plugins.core.composer.rows.avatarpowerup.AvatarPowerUpSuggestedRow"),
        QUICK_REACTION("quickreaction",
                MSG + "composer.hotlike.plugins.base.ComposerHotlikeBaseKillSwitch"),
        MENU_ITEMS("menuitems",
                MSG + "customthreads.plugins.core.customize.threadsettingsactionbutton.ThreadSettingsCustomizeChatActionButton",
                MSG + "friending.plugins.threadsettings.addfriend.ThreadSettingsAddFriendButton",
                MSG + "photobucket.plugins.threadsettingsrow.impl.ThreadSettingsPhotoBucketMomentsRow",
                MSG + "photobucket.plugins.threadsettingsrow.momentssettings.ThreadSettingsMomentsSettingsRow"),
        COMMUNITY_SUGGESTIONS("communitysuggest",
                MSG + "communitymessaging.plugins.suggestedcommunitychats.CommunitymessagingSuggestedcommunitychatsKillSwitch",
                MSG + "communitymessaging.plugins.suggestedcommunitychatslist.CommunitymessagingSuggestedcommunitychatslistKillSwitch");

        final String key;
        final Set<String> plugins;
        volatile boolean installed;

        Group(String key, String... plugins) {
            this.key = key;
            this.plugins = new HashSet<>(Arrays.asList(plugins));
        }
    }

    static final String ANONYMOUS_STORIES = "anonstories";
    static final String HOLD_STORIES = "holdstories";

    private MessengerFeatures() {}

    public static void enableAds() { Group.ADS.installed = true; }
    public static void enableMetaAi() { Group.META_AI.installed = true; }
    public static void enableAiStickers() { Group.AI_STICKERS.installed = true; }
    public static void enableClutter() { Group.CLUTTER.installed = true; }
    public static void enableExtraTabs() { Group.EXTRA_TABS.installed = true; }
    public static void enableInstants() { Group.INSTANTS.installed = true; }
    public static void enableGames() { Group.GAMES.installed = true; }
    public static void enableStoryCards() { Group.STORY_CARDS.installed = true; }
    public static void enableFriendCards() { Group.FRIEND_CARDS.installed = true; }
    public static void enableQrCode() { Group.QR_CODE.installed = true; }
    public static void enableNewMessage() { Group.NEW_MESSAGE.installed = true; }
    public static void enableHideMarkRead() { Group.MARK_READ_ITEM.installed = true; }
    public static void enableHideCallButtons() { Group.CALL_BUTTONS.installed = true; }
    public static void enableHideAvatarStickers() { Group.AVATAR_STICKERS.installed = true; }
    public static void enableHideQuickReaction() { Group.QUICK_REACTION.installed = true; }
    public static void enableHideMenuItems() { Group.MENU_ITEMS.installed = true; }
    public static void enableHideCommunitySuggestions() { Group.COMMUNITY_SUGGESTIONS.installed = true; }

    public static boolean blocks(String plugin) {
        for (Group group : Group.values()) {
            if (group.installed && group.plugins.contains(plugin)) return MessengerSettings.on(group.key);
        }
        return false;
    }

    public static boolean hideAiButton() { return MessengerSettings.on(Group.META_AI.key); }
    public static boolean anonymousStories() { return MessengerSettings.on(ANONYMOUS_STORIES); }
    public static boolean holdStories() { return MessengerSettings.on(HOLD_STORIES); }
}
