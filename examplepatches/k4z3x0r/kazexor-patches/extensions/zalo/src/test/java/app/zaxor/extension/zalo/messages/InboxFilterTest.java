package app.zaxor.extension.zalo.messages;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.EnumSet;
import org.junit.Test;

public class InboxFilterTest {
    @Test
    public void partialBindingHidesStatusChoicesWithoutRewritingSavedModes() {
        EnumSet<InboxFilter.Mode> saved = EnumSet.of(InboxFilter.Mode.GROUPS, InboxFilter.Mode.UNREAD, InboxFilter.Mode.OA);
        assertEquals(EnumSet.of(InboxFilter.Mode.GROUPS), InboxFilter.supportedModes(saved, false));
        assertEquals(3, saved.size());
        assertEquals(saved, InboxFilter.supportedModes(saved, true));
    }
    @Test
    public void identityBindingAloneCannotEnableStatusFilters() {
        for (InboxFilter.Mode mode : InboxFilter.Mode.values()) {
            assertEquals(mode == InboxFilter.Mode.ALL || mode == InboxFilter.Mode.GROUPS,
                    InboxFilter.canApplyFilter(mode, false, false));
            assertTrue(InboxFilter.canApplyFilter(mode, true, false));
            assertTrue(InboxFilter.canApplyFilter(mode, false, true));
        }
    }

    @Test
    public void matchesAllSixModesAccurately() {
        // Direct unread friend
        assertTrue(InboxFilter.matches(InboxFilter.Mode.ALL, true, false, false, false));
        assertTrue(InboxFilter.matches(InboxFilter.Mode.PRIORITY, true, false, false, false));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.OTHER, true, false, false, false));
        assertTrue(InboxFilter.matches(InboxFilter.Mode.UNREAD, true, false, false, false));
        assertTrue(InboxFilter.matches(InboxFilter.Mode.DIRECT, true, false, false, false));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.GROUPS, true, false, false, false));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.STRANGERS, true, false, false, false));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.OA, true, false, false, false));

        // Read group
        assertTrue(InboxFilter.matches(InboxFilter.Mode.ALL, false, true, false, false));
        assertTrue(InboxFilter.matches(InboxFilter.Mode.PRIORITY, false, true, false, false));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.OTHER, false, true, false, false));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.UNREAD, false, true, false, false));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.DIRECT, false, true, false, false));
        assertTrue(InboxFilter.matches(InboxFilter.Mode.GROUPS, false, true, false, false));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.STRANGERS, false, true, false, false));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.OA, false, true, false, false));

        // Unread stranger
        assertTrue(InboxFilter.matches(InboxFilter.Mode.OTHER, true, false, true, false));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.PRIORITY, true, false, true, false));
        assertTrue(InboxFilter.matches(InboxFilter.Mode.STRANGERS, true, false, true, false));
        assertTrue(InboxFilter.matches(InboxFilter.Mode.UNREAD, true, false, true, false));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.DIRECT, true, false, true, false));

        // Official Account
        assertTrue(InboxFilter.matches(InboxFilter.Mode.OTHER, false, false, false, true));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.PRIORITY, false, false, false, true));
        assertTrue(InboxFilter.matches(InboxFilter.Mode.OA, false, false, false, true));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.DIRECT, false, false, false, true));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.STRANGERS, false, false, true, true));
    }

    @Test
    public void labelsAreLocalizedInVietnameseAndEnglish() {
        assertEquals("T\u1ea5t c\u1ea3", InboxFilter.Mode.ALL.label(true));
        assertEquals("All", InboxFilter.Mode.ALL.label(false));
        assertEquals("\u01afu ti\u00ean", InboxFilter.Mode.PRIORITY.label(true));
        assertEquals("Priority", InboxFilter.Mode.PRIORITY.label(false));
        assertEquals("Kh\u00e1c", InboxFilter.Mode.OTHER.label(true));
        assertEquals("Other", InboxFilter.Mode.OTHER.label(false));
        assertEquals("Ch\u01b0a \u0111\u1ecdc", InboxFilter.Mode.UNREAD.label(true));
        assertEquals("Ng\u01b0\u1eddi l\u1ea1", InboxFilter.Mode.STRANGERS.label(true));
        assertEquals("OA", InboxFilter.Mode.OA.label(true));
    }

    @Test
    public void parsesDefaultFilterModeSafely() {
        assertEquals(InboxFilter.Mode.ALL, InboxFilter.parseMode(null));
        assertEquals(InboxFilter.Mode.ALL, InboxFilter.parseMode(""));
        assertEquals(InboxFilter.Mode.ALL, InboxFilter.parseMode("UNKNOWN"));
        assertEquals(InboxFilter.Mode.UNREAD, InboxFilter.parseMode("unread"));
        assertEquals(InboxFilter.Mode.GROUPS, InboxFilter.parseMode(" GROUPS "));
        assertEquals(InboxFilter.Mode.PRIORITY, InboxFilter.parseMode("priority"));
        assertEquals(InboxFilter.Mode.OTHER, InboxFilter.parseMode(" OTHER "));
        assertEquals(InboxFilter.Mode.OA, InboxFilter.parseMode("oa"));
    }

    @Test
    public void formatsChipLabelsWithLiveUnreadCounts() {
        assertEquals("Nh\u00f3m", InboxFilter.formatChipLabel("Nh\u00f3m", 0, true));
        assertEquals("Nh\u00f3m", InboxFilter.formatChipLabel("Nh\u00f3m", 5, false));
        assertEquals("Nh\u00f3m \u00b7 5", InboxFilter.formatChipLabel("Nh\u00f3m", 5, true));
        assertEquals("Ch\u01b0a \u0111\u1ecdc \u00b7 99+", InboxFilter.formatChipLabel("Ch\u01b0a \u0111\u1ecdc", 120, true));
    }

    @Test
    public void accumulatesUnreadCountsAcrossBuiltInModesAndCustomTags() {
        int[] modeUnread = new int[InboxFilter.Mode.values().length];
        java.util.Map<String, Integer> tagUnread = new java.util.LinkedHashMap<>();

        // Unread direct with 2 tags
        InboxFilter.recordUnreadRow(modeUnread, tagUnread, true, false, false, false,
            java.util.Arrays.asList("vip", "work"));
        // Read group with tag (must NOT increment unread counts)
        InboxFilter.recordUnreadRow(modeUnread, tagUnread, false, true, false, false,
            java.util.Collections.singletonList("vip"));
        // Unread group with work tag
        InboxFilter.recordUnreadRow(modeUnread, tagUnread, true, true, false, false,
            java.util.Collections.singletonList("work"));
        // Unread stranger
        InboxFilter.recordUnreadRow(modeUnread, tagUnread, true, false, true, false,
            java.util.Collections.emptyList());
        // Unread OA
        InboxFilter.recordUnreadRow(modeUnread, tagUnread, true, false, false, true,
            java.util.Collections.emptyList());

        InboxFilter.CountSnapshot snap = new InboxFilter.CountSnapshot(modeUnread, tagUnread);
        assertEquals(0, snap.unreadFor(InboxFilter.Mode.ALL));
        assertEquals(2, snap.unreadFor(InboxFilter.Mode.PRIORITY));
        assertEquals(2, snap.unreadFor(InboxFilter.Mode.OTHER));
        assertEquals(4, snap.unreadFor(InboxFilter.Mode.UNREAD));
        assertEquals(1, snap.unreadFor(InboxFilter.Mode.DIRECT));
        assertEquals(1, snap.unreadFor(InboxFilter.Mode.GROUPS));
        assertEquals(1, snap.unreadFor(InboxFilter.Mode.STRANGERS));
        assertEquals(1, snap.unreadFor(InboxFilter.Mode.OA));
        assertEquals(1, snap.unreadForTag("vip"));
        assertEquals(2, snap.unreadForTag("work"));
        assertEquals(0, snap.unreadForTag("family"));
    }

    @Test
    public void sortsFilteredRowsPinnedFirstThenNewestThenStableIndex() {
        // Pinned older chat beats unpinned newer chat
        assertTrue(InboxFilter.compareRowEntries(true, 1000L, 5, false, 9000L, 0) < 0);
        assertTrue(InboxFilter.compareRowEntries(false, 9000L, 0, true, 1000L, 5) > 0);
        // Same pin status: newer timestamp wins
        assertTrue(InboxFilter.compareRowEntries(true, 5000L, 3, true, 2000L, 1) < 0);
        assertTrue(InboxFilter.compareRowEntries(false, 5000L, 3, false, 8000L, 1) > 0);
        // Tie on pin & timestamp: preserves original index order
        assertTrue(InboxFilter.compareRowEntries(false, 5000L, 1, false, 5000L, 4) < 0);
        assertEquals(0, InboxFilter.compareRowEntries(true, 5000L, 2, true, 5000L, 2));
    }

    @Test
    public void tabDockEasingBadgesAndFrostedGlassColorsAreWellBehaved() {
        assertEquals(0f, InboxTabDock.easeSlide(0f), 0.0001f);
        assertEquals(1f, InboxTabDock.easeSlide(1f), 0.0001f);
        assertEquals(0f, InboxTabDock.easeSlide(-0.5f), 0.0001f);
        assertEquals(1f, InboxTabDock.easeSlide(1.5f), 0.0001f);
        float mid = InboxTabDock.easeSlide(0.3f);
        assertTrue("Exponential ease should accelerate quickly (" + mid + ")", mid > 0.75f && mid < 1f);
        assertTrue(InboxTabDock.easeSlide(0.6f) > mid);

        assertEquals("", InboxTabDock.formatBadgeText(0));
        assertEquals("", InboxTabDock.formatBadgeText(-3));
        assertEquals("4", InboxTabDock.formatBadgeText(4));
        assertEquals("99", InboxTabDock.formatBadgeText(99));
        assertEquals("99+", InboxTabDock.formatBadgeText(100));

        int[] darkPill = InboxTabDock.resolveActivePillColors(true);
        int[] lightPill = InboxTabDock.resolveActivePillColors(false);
        assertEquals(3, darkPill.length);
        assertEquals(3, lightPill.length);
        assertTrue(((darkPill[0] >>> 24) & 0xFF) >= 0x90);
        assertTrue(((lightPill[0] >>> 24) & 0xFF) >= 0x90);

        int[] darkFrost = InboxTabDock.resolveFrostedGradientColors(0xFF0068FF, true);
        int[] lightFrost = InboxTabDock.resolveFrostedGradientColors(0xFF10B981, false);
        assertEquals(0x000068FF, darkFrost[0] & 0x00FFFFFF);
        assertEquals(0x000068FF, darkFrost[1] & 0x00FFFFFF);
        assertTrue(((darkFrost[1] >>> 24) & 0xFF) > ((darkFrost[0] >>> 24) & 0xFF));
        assertEquals(0x0010B981, lightFrost[2] & 0x00FFFFFF);
    }

    @Test
    public void parsesSerializesSanitizesAndSummarizesVisibleBuiltInModes() {
        // Unset/blank defaults to minimal Priority + Other (hiding Groups/Strangers/OA unless enabled)
        java.util.Set<InboxFilter.Mode> def = InboxFilter.parseVisibleModes("");
        assertEquals(2, def.size());
        assertTrue(def.contains(InboxFilter.Mode.PRIORITY));
        assertTrue(def.contains(InboxFilter.Mode.OTHER));
        assertFalse(def.contains(InboxFilter.Mode.GROUPS));
        assertFalse(def.contains(InboxFilter.Mode.STRANGERS));
        assertFalse(def.contains(InboxFilter.Mode.OA));
        assertEquals("PRIORITY,OTHER", InboxFilter.serializeVisibleModes(def));

        // Explicit NONE hides all optional built-in tabs
        java.util.Set<InboxFilter.Mode> none = InboxFilter.parseVisibleModes("NONE");
        assertTrue(none.isEmpty());
        assertEquals("NONE", InboxFilter.serializeVisibleModes(none));
        assertTrue(InboxFilter.formatVisibleModesSummary(none, true).contains("0/7"));

        // Sanitizer strips invalid/ALL tokens and canonicalizes order
        assertEquals("PRIORITY,GROUPS,OA", InboxFilter.sanitizeVisibleModes("oa, all, INVALID, groups, priority"));
        assertEquals("", InboxFilter.sanitizeVisibleModes("   "));
        assertTrue(InboxFilter.formatVisibleModesSummary(def, true).contains("\u01afu ti\u00ean"));
        assertTrue(InboxFilter.formatVisibleModesSummary(def, false).contains("Priority"));
        assertTrue(app.zaxor.extension.zalo.settings.SettingsBackup.isBackupableKey(
            app.zaxor.extension.zalo.settings.ZaxorPrefs.INBOX_FILTER_VISIBLE_MODES));
        assertTrue(app.zaxor.extension.zalo.settings.SettingsBackup.isBackupableKey(
            app.zaxor.extension.zalo.settings.ZaxorPrefs.INBOX_FILTER_SWIPE_TABS));
    }

    @Test
    public void buildsTabOrderAndStepsAcrossCustomTagsAndBuiltInModesOnSwipe() {
        java.util.List<ChatTags.Tag> tags = java.util.Arrays.asList(
            new ChatTags.Tag("t_imp", "Quan tr\u1ecdng", 0xFFEF4444),
            new ChatTags.Tag("t_work", "C\u00f4ng vi\u1ec7c", 0xFF3B82F6),
            new ChatTags.Tag("t_abc", "abcxyz", 0xFF10B981)
        );
        java.util.Set<InboxFilter.Mode> visible = InboxFilter.defaultVisibleModes();
        java.util.List<InboxFilter.TabSlot> order = InboxFilter.buildTabOrder(true, tags, visible);
        assertEquals(6, order.size());
        assertEquals(InboxFilter.TabSlot.ofMode(InboxFilter.Mode.ALL), order.get(0));
        assertEquals(InboxFilter.TabSlot.ofTag("t_imp"), order.get(1));
        assertEquals(InboxFilter.TabSlot.ofTag("t_work"), order.get(2));
        assertEquals(InboxFilter.TabSlot.ofTag("t_abc"), order.get(3));
        assertEquals(InboxFilter.TabSlot.ofMode(InboxFilter.Mode.PRIORITY), order.get(4));
        assertEquals(InboxFilter.TabSlot.ofMode(InboxFilter.Mode.OTHER), order.get(5));

        // Swipe left (+1): All -> Quan trọng -> Công việc -> abcxyz -> Ưu tiên -> Khác -> null
        assertEquals(InboxFilter.TabSlot.ofTag("t_imp"),
            InboxFilter.resolveSwipedTab(order, InboxFilter.Mode.ALL, null, +1));
        assertEquals(InboxFilter.TabSlot.ofTag("t_work"),
            InboxFilter.resolveSwipedTab(order, InboxFilter.Mode.ALL, "t_imp", +1));
        assertEquals(InboxFilter.TabSlot.ofTag("t_abc"),
            InboxFilter.resolveSwipedTab(order, InboxFilter.Mode.ALL, "t_work", +1));
        assertEquals(InboxFilter.TabSlot.ofMode(InboxFilter.Mode.PRIORITY),
            InboxFilter.resolveSwipedTab(order, InboxFilter.Mode.ALL, "t_abc", +1));
        assertEquals(InboxFilter.TabSlot.ofMode(InboxFilter.Mode.OTHER),
            InboxFilter.resolveSwipedTab(order, InboxFilter.Mode.PRIORITY, null, +1));
        assertEquals(null,
            InboxFilter.resolveSwipedTab(order, InboxFilter.Mode.OTHER, null, +1));

        // Swipe right (-1): Khác -> Ưu tiên -> abcxyz -> ... -> All -> null
        assertEquals(InboxFilter.TabSlot.ofMode(InboxFilter.Mode.PRIORITY),
            InboxFilter.resolveSwipedTab(order, InboxFilter.Mode.OTHER, null, -1));
        assertEquals(InboxFilter.TabSlot.ofTag("t_abc"),
            InboxFilter.resolveSwipedTab(order, InboxFilter.Mode.PRIORITY, null, -1));
        assertEquals(null,
            InboxFilter.resolveSwipedTab(order, InboxFilter.Mode.ALL, null, -1));

        // Single tab only -> never steps
        java.util.List<InboxFilter.TabSlot> single = InboxFilter.buildTabOrder(
            false, tags, java.util.EnumSet.noneOf(InboxFilter.Mode.class));
        assertEquals(1, single.size());
        assertEquals(null, InboxFilter.resolveSwipedTab(single, InboxFilter.Mode.ALL, null, +1));
    }

    @Test
    public void classifiesHorizontalSwipesAndDampsBoundaryOffsets() {
        // Horizontal swipe left -> +1 (next tab), swipe right -> -1 (previous tab)
        assertEquals(1, InboxFilter.computeSwipeDirection(-180f, 15f, -300f, 24f, 120f, 600f));
        assertEquals(-1, InboxFilter.computeSwipeDirection(180f, -10f, 300f, 24f, 120f, 600f));
        // Fast short fling beyond 1.5x touchSlop in matching direction
        assertEquals(1, InboxFilter.computeSwipeDirection(-60f, 5f, -900f, 24f, 160f, 600f));
        // Opposing velocity & drag rejects accidental bounce
        assertEquals(0, InboxFilter.computeSwipeDirection(-60f, 5f, 900f, 24f, 160f, 600f));
        // Predominantly vertical drag is ignored
        assertEquals(0, InboxFilter.computeSwipeDirection(-130f, 180f, -900f, 24f, 120f, 600f));
        // Short tap below distance and fling thresholds is ignored
        assertEquals(0, InboxFilter.computeSwipeDirection(-40f, 4f, -100f, 24f, 120f, 600f));

        // Boundary rubber-band is strictly softer than active-step drag
        float normal = InboxFilter.computeDampedSwipeOffset(-120f, true, 84f);
        float boundary = InboxFilter.computeDampedSwipeOffset(-120f, false, 84f);
        assertTrue(normal < 0f && boundary < 0f);
        assertTrue(Math.abs(boundary) < Math.abs(normal));
        assertEquals(0f, InboxFilter.computeDampedSwipeOffset(0f, true, 84f), 0f);
    }

    @Test
    public void listClearancePreventsDockOverlapRecoversFromResetsAndRestoresWhenHidden() {
        // Overlay mode (dock height 132px, gap 12px): physical overlap = 412 - 280 = 132 + 12 = 144px
        int first = InboxFilter.computeRequiredListTopPadding(0, 0, 412, 280, 132, true, 12, true);
        assertEquals(144, first);
        // Second layout pass with appliedExtra=144 stays idempotent (no double-stacking)
        assertEquals(144, InboxFilter.computeRequiredListTopPadding(144, 144, 412, 280, 132, true, 12, true));
        // If Zalo resets paddingTop back to 0 while appliedExtra=144, clearance immediately recovers to 144
        assertEquals(144, InboxFilter.computeRequiredListTopPadding(0, 144, 412, 280, 132, true, 12, true));
        // When native/Full-Bleed baseTop (145px) is already present, absolute clearance = max(baseTop, overlap + gap)
        // — NEVER baseTop + overlap + gap (which double-counted 145px and left a ~52dp gap below the dock!)
        assertEquals(144, InboxFilter.computeRequiredListTopPadding(20, 0, 412, 280, 132, true, 12, true));
        assertEquals(144, InboxFilter.computeRequiredListTopPadding(144, 124, 412, 280, 132, true, 12, true));
        assertEquals(276, InboxFilter.computeRequiredListTopPadding(145, 0, 493, 229, 132, true, 12, true));
        // Disabling the bar restores native top padding (20px)
        assertEquals(20, InboxFilter.computeRequiredListTopPadding(144, 124, 412, 280, 132, true, 12, false));
        // Overlay mode with ZERO physical overlap (dock sits above listView: dockBottom=280 <= listTop=280) -> baseTop (no gap!)
        assertEquals(0, InboxFilter.computeRequiredListTopPadding(0, 0, 280, 280, 132, true, 12, true));
        // Overlay mode before initial layout measurement (0, 0) uses max(baseTop, fallbackHeight + gap)
        assertEquals(144, InboxFilter.computeRequiredListTopPadding(0, 0, 0, 0, 132, true, 12, true));
        // Full-Bleed regression (#160): when listView starts at window y=0 (listTopInWindow == 0)
        // and dockBottomInWindow == 480 (below StatusBar + SearchBar + FilterDock), top padding MUST
        // be 480 + 12 = 492 in both overlay and in-place modes — never falling back to 144px or 0px!
        assertEquals(492, InboxFilter.computeRequiredListTopPadding(0, 0, 480, 0, 132, true, 12, true));
        assertEquals(492, InboxFilter.computeRequiredListTopPadding(0, 0, 480, 0, 132, false, 12, true));
        assertEquals(492, InboxFilter.computeRequiredListTopPadding(492, 492, 480, 0, 132, true, 12, true));

        // In-place mode with real physical overlap (dockBottom=390 > listTop=280 -> overlap 110 + 12 gap = 122)
        assertEquals(122, InboxFilter.computeRequiredListTopPadding(0, 0, 390, 280, 108, false, 12, true));
        // In-place mode stacked cleanly above list (dockBottom=280 <= listTop=280) -> 0 extra padding
        assertEquals(0, InboxFilter.computeRequiredListTopPadding(0, 0, 280, 280, 108, false, 12, true));

        // Full-Bleed in-place tabRow clearance ALWAYS preserves actionBar offset (Issue #109)
        assertEquals(310, InboxFilter.resolveInPlaceFullBleedPadTop(0, 310));
        assertEquals(322, InboxFilter.resolveInPlaceFullBleedPadTop(12, 310));
        assertEquals(12, InboxFilter.resolveInPlaceFullBleedPadTop(12, 0));
        assertEquals(12, InboxFilter.resolveInPlaceFullBleedPadTop(12, -40));

        // Overlay dock MUST clear native ZdsTabBar (Ưu tiên / Khác) even when Full-Bleed is OFF (Issue #158)
        assertEquals(126, InboxFilter.resolveOverlayDockTopMargin(true, 0, 120, 12, 6));
        assertEquals(232, InboxFilter.resolveOverlayDockTopMargin(true, 100, 120, 12, 6));
        assertEquals(0, InboxFilter.resolveOverlayDockTopMargin(true, 0, 0, 12, 6));
        assertEquals(0, InboxFilter.resolveOverlayDockTopMargin(false, 100, 120, 12, 6));
    }
}
