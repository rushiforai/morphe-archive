package dev.utaa.linimal.extension.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dev.utaa.linimal.extension.config.LinimalFeature;

public final class FeatureCatalogTest {
    @Test
    public void installedEntriesForPageFiltersUnknownAndDuplicateIds() {
        List<FeatureCatalog.Entry> entries = FeatureCatalog.installedEntriesForPage(
                SettingsPage.HIDE,
                Arrays.asList(
                        "linimal.wallet",
                        "unknown.feature",
                        "linimal.premium",
                        "linimal.wallet"));

        assertEquals(1, entries.size());
        assertEquals("linimal.wallet", entries.get(0).getFeatureId());
        assertEquals(SettingsPage.HIDE, entries.get(0).getPage());
    }

    @Test
    public void installedEntriesForPageReturnsNoSettingsForMissingFeatureIds() {
        assertTrue(FeatureCatalog.installedEntriesForPage(SettingsPage.HIDE, null).isEmpty());
        assertTrue(FeatureCatalog.installedEntriesForPage(
                SettingsPage.HIDE, Collections.singletonList("unknown.feature")).isEmpty());
    }

    @Test
    public void installedEntriesForPageFiltersByPageAndKeepsCatalogOrder() {
        List<FeatureCatalog.Entry> entries = FeatureCatalog.installedEntriesForPage(
                SettingsPage.AGENT_I,
                Arrays.asList(
                        "linimal.line-ai-gallery-viewer",
                        "linimal.agent-i-home-header",
                        "linimal.premium",
                        "linimal.agent-i-chat-information"));

        assertFeatureIds(entries,
                "linimal.agent-i-home-header",
                "linimal.agent-i-chat-information",
                "linimal.line-ai-gallery-viewer");
        assertEquals(SettingsPage.AGENT_I, entries.get(0).getPage());
    }

    @Test
    public void adsPageGroupsAdsAndPremiumPrompts() {
        List<FeatureCatalog.Group> groups = FeatureCatalog.installedGroupsForPage(
                SettingsPage.ADS, allCatalogFeatureIds());

        assertEquals(2, groups.size());
        assertGroup(groups.get(0), SettingsSection.ADS_ADS,
                "linimal.smart-channel-ads",
                "linimal.home-top-ad",
                "linimal.square-ads");
        assertGroup(groups.get(1), SettingsSection.ADS_PREMIUM,
                "linimal.premium",
                "linimal.premium-settings-row",
                "linimal.font-premium-promotion");
        assertEquals("トーク一覧の広告を非表示", groups.get(0).getEntries().get(0).getTitle());
        assertEquals("ホームの広告を非表示", groups.get(0).getEntries().get(1).getTitle());
        assertEquals("オープンチャットの広告を非表示", groups.get(0).getEntries().get(2).getTitle());
        assertEquals("Premium の案内", groups.get(1).getSection().getTitle());
        FeatureCatalog.Entry promotion = groups.get(1).getEntries().get(2);
        assertEquals("フォントの Premium 案内を非表示", promotion.getTitle());
        assertTrue(promotion.getSummary().contains("フォント設定を開いたときの新着フォントの紹介ポップアップ"));
        assertTrue(promotion.getSummary().contains("限定フォント一覧の上にある Premium の加入案内バナー"));
        assertTrue(promotion.getSummary().contains("「適用」時の加入案内ダイアログ"));
        assertTrue(promotion.getSummary().contains("短いトースト"));
        assertTrue(promotion.getSummary().contains("利用条件、契約内容は変わりません"));
        assertTrue(promotion.getSummary().contains("フォント設定を開き直す"));
        assertNull(promotion.getBlockedBy());
    }

    @Test
    public void agentIPageGroupsTheNineEntryPointsByLocation() {
        List<FeatureCatalog.Group> groups = FeatureCatalog.installedGroupsForPage(
                SettingsPage.AGENT_I, allCatalogFeatureIds());

        assertEquals(3, groups.size());
        assertGroup(groups.get(0), SettingsSection.AGENT_I_SCREEN_HEADERS,
                "linimal.agent-i-home-header",
                "linimal.agent-i-wallet-header",
                "linimal.agent-i-chat-list-search");
        assertGroup(groups.get(1), SettingsSection.AGENT_I_CHAT,
                "linimal.agent-i-chat-information",
                "linimal.agent-i-chat-composer",
                "linimal.agent-i-chat-plus-menu",
                "linimal.line-ai-message-context-menu",
                "linimal.line-ai-gallery-viewer");
        assertGroup(groups.get(2), SettingsSection.AGENT_I_SETTINGS,
                "linimal.agent-i-settings");
        assertEquals("画面の上部", groups.get(0).getSection().getTitle());
        assertEquals("トーク", groups.get(1).getSection().getTitle());
        assertEquals("設定", groups.get(2).getSection().getTitle());
    }

    @Test
    public void hidePageGroupsEntriesByTheScreenTheyBelongTo() {
        List<FeatureCatalog.Group> groups = FeatureCatalog.installedGroupsForPage(
                SettingsPage.HIDE, allCatalogFeatureIds());

        assertEquals(4, groups.size());
        assertGroup(groups.get(0), SettingsSection.HIDE_BOTTOM_TABS,
                "linimal.shopping",
                "linimal.news",
                "linimal.wallet",
                "linimal.mini");
        assertGroup(groups.get(1), SettingsSection.HIDE_CHAT_LIST_HEADER,
                "linimal.chat-list-header-ai-friends",
                "linimal.chat-list-header-calendar",
                "linimal.chat-list-header-open-chat");
        assertGroup(groups.get(2), SettingsSection.HIDE_CHAT_PLUS_MENU,
                "linimal.chat-calendar",
                "linimal.chat-line-gift",
                "linimal.chat-line-pay");
        assertGroup(groups.get(3), SettingsSection.HIDE_HOME,
                "linimal.home-recommendations",
                "linimal.home-trending",
                "linimal.home-feed-post-cards",
                "linimal.home-featured-collections",
                "linimal.home-feed-live",
                "linimal.home-recent-history");
        assertEquals("下部タブ", groups.get(0).getSection().getTitle());
        assertEquals("トーク一覧", groups.get(1).getSection().getTitle());
        assertEquals("＋メニュー", groups.get(2).getSection().getTitle());
        assertEquals("ホーム", groups.get(3).getSection().getTitle());
    }

    /**
     * 小見出しが場所を示すため、項目名からは重複する接頭辞だけを外します。
     * ON が非表示を意味することを読み取れるよう、「非表示」の言い回しは残します。
     */
    @Test
    public void hidePageTitlesDropTheLocationPrefixButKeepTheSuppressionWording() {
        List<FeatureCatalog.Group> groups = FeatureCatalog.installedGroupsForPage(
                SettingsPage.HIDE, allCatalogFeatureIds());

        List<FeatureCatalog.Entry> chatListHeader = groups.get(1).getEntries();
        assertEquals("AI Friends を非表示", chatListHeader.get(0).getTitle());
        assertEquals("カレンダーを非表示", chatListHeader.get(1).getTitle());
        assertEquals("オープンチャットを非表示", chatListHeader.get(2).getTitle());
        assertEquals("トーク一覧の上部にあるアイコンを消します。", chatListHeader.get(2).getSummary());

        // + メニューのカレンダーは同じ項目名になるため、説明文で区別します。
        List<FeatureCatalog.Entry> plusMenu = groups.get(2).getEntries();
        assertEquals("カレンダーを非表示", plusMenu.get(0).getTitle());
        assertEquals("トークの ＋ メニューから外します。", plusMenu.get(0).getSummary());
    }


    @Test
    public void chatPageGroupsPreviewAndLinkSettings() {
        List<FeatureCatalog.Group> groups = FeatureCatalog.installedGroupsForPage(
                SettingsPage.TALK, allCatalogFeatureIds());

        assertEquals(3, groups.size());
        assertGroup(groups.get(0), SettingsSection.CHAT_PREVIEW,
                "linimal.preview-disable",
                "linimal.preview-scroll",
                "linimal.premium-preview-promotion");
        assertGroup(groups.get(1), SettingsSection.CHAT_MESSAGES,
                "linimal.keep-unsent-messages");
        assertGroup(groups.get(2), SettingsSection.CHAT_LINKS,
                "linimal.external-browser");
        assertEquals("プレビューを使わない", groups.get(0).getEntries().get(0).getTitle());
        assertEquals("プレビューの Premium 案内を非表示", groups.get(0).getEntries().get(2).getTitle());
        assertEquals("送信取消メッセージを残す", groups.get(1).getEntries().get(0).getTitle());
    }

    @Test
    public void notificationsPageHoldsThePushAndGoogleSignInEntries() {
        List<FeatureCatalog.Group> groups = FeatureCatalog.installedGroupsForPage(
                SettingsPage.NOTIFICATIONS, allCatalogFeatureIds());

        assertEquals(1, groups.size());
        assertGroup(groups.get(0), null,
                "linimal.push-notifications",
                "linimal.google-drive-backup");
        assertEquals("閉じている間も通知を受け取る", groups.get(0).getEntries().get(0).getTitle());
    }

    @Test
    public void previewSettingsAreBlockedOnlyWhilePreviewDisableIsOn() {
        FeatureCatalog.Entry disable = entryFor("linimal.preview-disable");
        FeatureCatalog.Entry scroll = entryFor("linimal.preview-scroll");
        FeatureCatalog.Entry promotion = entryFor("linimal.premium-preview-promotion");

        assertNull(disable.getBlockedBy());
        assertFalse(disable.isBlocked(true, true));
        for (FeatureCatalog.Entry entry : java.util.Arrays.asList(scroll, promotion)) {
            assertEquals(LinimalFeature.PREVIEW_DISABLE, entry.getBlockedBy());
            assertEquals("「プレビューを使わない」が ON の間は変更できません。", entry.getBlockedSummary());
            assertTrue(entry.isBlocked(true, true));
            assertFalse(entry.isBlocked(true, false));
            // 無効化のパッチが適用されていない・設定を読めない場合は止めません。
            assertFalse(entry.isBlocked(false, true));
        }
        for (FeatureCatalog.Entry entry : FeatureCatalog.entries()) {
            if (entry != scroll && entry != promotion) {
                assertNull(entry.getFeatureId(), entry.getBlockedBy());
            }
        }
    }

    private static FeatureCatalog.Entry entryFor(String featureId) {
        for (FeatureCatalog.Entry entry : FeatureCatalog.entries()) {
            if (entry.getFeatureId().equals(featureId)) {
                return entry;
            }
        }
        throw new AssertionError(featureId);
    }

    @Test
    public void themePageHoldsTheAmoledAndFontEntries() {
        List<FeatureCatalog.Group> groups = FeatureCatalog.installedGroupsForPage(
                SettingsPage.THEME, allCatalogFeatureIds());

        assertEquals(1, groups.size());
        assertGroup(groups.get(0), null, "linimal.amoled-theme", "linimal.official-fonts",
                "linimal.font-settings-entry", "linimal.custom-font");
        assertEquals("ダークモードを真っ黒にする", groups.get(0).getEntries().get(0).getTitle());
        assertEquals("LINE のフォント設定を有効にする", groups.get(0).getEntries().get(1).getTitle());
        FeatureCatalog.Entry entry = groups.get(0).getEntries().get(2);
        assertEquals("カスタムフォントの入口を表示", entry.getTitle());
        assertEquals("LINE のフォント設定から、Linimal の外観設定を開けるようにします。", entry.getSummary());
        assertEquals("カスタムフォントを使う", groups.get(0).getEntries().get(3).getTitle());
    }

    @Test
    public void readersPageGroupsOwnOthersOpeningAndSync() {
        List<FeatureCatalog.Group> groups = FeatureCatalog.installedGroupsForPage(
                SettingsPage.READ_RECEIPT_READERS, allCatalogFeatureIds());

        assertEquals(4, groups.size());
        assertGroup(groups.get(0), SettingsSection.READ_RECEIPT_READERS_OWN,
                "linimal.read-receipt-readers-icons");
        assertGroup(groups.get(1), SettingsSection.READ_RECEIPT_READERS_OTHERS,
                "linimal.read-receipt-readers-others-count",
                "linimal.read-receipt-readers-others-icons");
        assertGroup(groups.get(2), SettingsSection.READ_RECEIPT_READERS_OPEN,
                "linimal.read-receipt-readers-tap",
                "linimal.read-receipt-readers-menu");
        assertGroup(groups.get(3), SettingsSection.READ_RECEIPT_READERS_DATA,
                "linimal.read-receipt-readers-server-sync");
        assertEquals("既読者のアイコンを表示", groups.get(0).getEntries().get(0).getTitle());
    }

    @Test
    public void readersPageHidesTheSyncSectionWhenItsPatchIsMissing() {
        List<FeatureCatalog.Group> groups = FeatureCatalog.installedGroupsForPage(
                SettingsPage.READ_RECEIPT_READERS,
                Arrays.asList("linimal.read-receipt-readers-menu"));

        assertEquals(1, groups.size());
        assertGroup(groups.get(0), SettingsSection.READ_RECEIPT_READERS_OPEN,
                "linimal.read-receipt-readers-menu");
    }

    /** 見出しだけが残らないよう、項目がすべて消えた小見出しは Group を作りません。 */
    @Test
    public void installedGroupsForPageDropsSectionsWithoutAnyInstalledEntry() {
        List<FeatureCatalog.Group> groups = FeatureCatalog.installedGroupsForPage(
                SettingsPage.HIDE,
                Arrays.asList(
                        "linimal.news",
                        "linimal.home-trending"));

        assertEquals(2, groups.size());
        assertGroup(groups.get(0), SettingsSection.HIDE_BOTTOM_TABS, "linimal.news");
        assertGroup(groups.get(1), SettingsSection.HIDE_HOME, "linimal.home-trending");
    }

    @Test
    public void installedGroupsForPageReturnsNothingWhenNoEntryIsInstalled() {
        assertTrue(FeatureCatalog.installedGroupsForPage(SettingsPage.HIDE, null).isEmpty());
        assertTrue(FeatureCatalog.installedGroupsForPage(
                SettingsPage.HIDE, Collections.singletonList("unknown.feature")).isEmpty());
        assertTrue(FeatureCatalog.installedGroupsForPage(
                SettingsPage.ROOT, allCatalogFeatureIds()).isEmpty());
    }

    /** 同じ小見出しの項目が離れて並ぶと、見出しが二度描かれてしまうため禁止します。 */
    @Test
    public void everyPageKeepsItsSectionEntriesContiguous() {
        for (SettingsPage page : SettingsPage.values()) {
            Set<SettingsSection> closedSections = new HashSet<>();
            SettingsSection previousSection = null;
            boolean started = false;
            for (FeatureCatalog.Entry entry : FeatureCatalog.installedEntriesForPage(
                    page, allCatalogFeatureIds())) {
                if (started && entry.getSection() != previousSection) {
                    closedSections.add(previousSection);
                }
                assertTrue(page.name() + " / " + entry.getFeature().name(),
                        !closedSections.contains(entry.getSection()));
                previousSection = entry.getSection();
                started = true;
            }
        }
    }

    @Test
    public void installedEntriesForPageRejectsRootAndUnknownIds() {
        assertTrue(FeatureCatalog.installedEntriesForPage(
                SettingsPage.ROOT, Collections.singletonList("linimal.premium")).isEmpty());
        assertTrue(FeatureCatalog.installedEntriesForPage(
                null, Collections.singletonList("linimal.premium")).isEmpty());
    }

    /** deprecated な alias を除くすべての機能を、ちょうど一箇所に置きます。 */
    @Test
    public void everyConfigurableFeatureHasExactlyOneCatalogEntry() {
        for (LinimalFeature feature : LinimalFeature.values()) {
            if (isDeprecatedAlias(feature)) {
                continue;
            }
            int count = 0;
            for (FeatureCatalog.Entry entry : FeatureCatalog.entries()) {
                if (entry.getFeature() == feature) {
                    count++;
                }
            }
            assertEquals(feature.name(), 1, count);
        }
        for (FeatureCatalog.Entry entry : FeatureCatalog.entries()) {
            assertTrue(entry.getFeature().name(), !isDeprecatedAlias(entry.getFeature()));
        }
    }

    @Test
    public void everyFeatureCarriesTheFeatureIdTheCatalogUses() {
        for (LinimalFeature feature : LinimalFeature.values()) {
            String featureId = feature.getFeatureId();
            assertNotNull(feature.name(), featureId);
            assertTrue(feature.name(), featureId.startsWith("linimal."));
        }
        for (FeatureCatalog.Entry entry : FeatureCatalog.entries()) {
            assertEquals(entry.getFeature().getFeatureId(), entry.getFeatureId());
        }
    }

    @Test
    public void everyCatalogEntryBelongsToAPageThatShowsFeatureRows() {
        for (FeatureCatalog.Entry entry : FeatureCatalog.entries()) {
            SettingsPage page = entry.getPage();
            assertNotNull(entry.getFeature().name(), page);
            assertTrue(entry.getFeature().name(), page != SettingsPage.ROOT);
        }
    }

    private static boolean isDeprecatedAlias(LinimalFeature feature) {
        try {
            return LinimalFeature.class.getField(feature.name())
                    .isAnnotationPresent(Deprecated.class);
        } catch (NoSuchFieldException exception) {
            throw new AssertionError(exception);
        }
    }

    private static List<String> allCatalogFeatureIds() {
        List<String> featureIds = new ArrayList<>();
        for (FeatureCatalog.Entry entry : FeatureCatalog.entries()) {
            featureIds.add(entry.getFeatureId());
        }
        return featureIds;
    }

    private static void assertGroup(
            FeatureCatalog.Group group, SettingsSection expectedSection, String... expectedIds) {
        assertEquals(expectedSection, group.getSection());
        assertFeatureIds(group.getEntries(), expectedIds);
    }

    private static void assertFeatureIds(List<FeatureCatalog.Entry> entries, String... expectedIds) {
        assertEquals(expectedIds.length, entries.size());
        for (int index = 0; index < expectedIds.length; index++) {
            assertEquals(expectedIds[index], entries.get(index).getFeatureId());
        }
    }
}
