package app.template.extension.zalo.modernui;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.TimeZone;

public class ChatStyleTest {
    private static final float R = 18f;
    private static final float J = 4f;

    @Test
    public void singleBubbleIsFullyRound() {
        assertArrayEquals(new float[] {R, R, R, R, R, R, R, R}, ChatStyle.corners(R, J, true, true, true), 0f);
        assertArrayEquals(new float[] {R, R, R, R, R, R, R, R}, ChatStyle.corners(R, J, false, true, true), 0f);
    }

    @Test
    public void sentRunJoinsOnTheRight() {
        // first: bottom-right drops; last: top-right drops; middle: both.
        assertArrayEquals(new float[] {R, R, R, R, J, J, R, R}, ChatStyle.corners(R, J, true, true, false), 0f);
        assertArrayEquals(new float[] {R, R, J, J, R, R, R, R}, ChatStyle.corners(R, J, true, false, true), 0f);
        assertArrayEquals(new float[] {R, R, J, J, J, J, R, R}, ChatStyle.corners(R, J, true, false, false), 0f);
    }

    @Test
    public void receivedRunJoinsOnTheLeft() {
        assertArrayEquals(new float[] {R, R, R, R, R, R, J, J}, ChatStyle.corners(R, J, false, true, false), 0f);
        assertArrayEquals(new float[] {J, J, R, R, R, R, R, R}, ChatStyle.corners(R, J, false, false, true), 0f);
        assertArrayEquals(new float[] {J, J, R, R, R, R, J, J}, ChatStyle.corners(R, J, false, false, false), 0f);
    }

    @Test
    public void flagsAreDecoded() {
        int flags = ChatStyle.FLAG_SENT | ChatStyle.FLAG_LAST | (1 << ChatStyle.STYLE_SHIFT) | (3 << ChatStyle.MODE_SHIFT);
        assertTrue(ChatStyle.has(flags, ChatStyle.FLAG_SENT));
        assertTrue(ChatStyle.has(flags, ChatStyle.FLAG_LAST));
        assertFalse(ChatStyle.has(flags, ChatStyle.FLAG_FIRST));
        assertFalse(ChatStyle.has(flags, ChatStyle.FLAG_PRESSED));
        assertEquals(1, ChatStyle.style(flags));
        assertEquals(3, ChatStyle.mode(flags));
    }

    @Test
    public void onlyPlainBubblesOfTheNormalChatAreRestyled() {
        assertTrue(ChatStyle.restyles(0, 1));
        assertFalse(ChatStyle.restyles(1, 1));
        assertFalse(ChatStyle.restyles(0, 2));
        assertFalse(ChatStyle.restyles(0, 3));
    }

    @Test
    public void spacingGivesTwoDpInRunAndEightBetweenRuns() {
        int bottom = ChatStyle.marginBottom(2);
        // Two bubbles of one run: bottom of the upper + top of the lower.
        assertEquals(2, bottom + ChatStyle.marginTop(false, 8, 2));
        // The next run starts after the previous bubble's bottom margin.
        assertEquals(8, bottom + ChatStyle.marginTop(true, 8, 2));
    }

    @Test
    public void maxWidthIsAShareLessTheWiderPadding() {
        // 1000px chat, 75%, 12dp padding vs 10dp stock text inset at 1px per dp: 750 - 2 * 2.
        assertEquals(746, ChatStyle.maxWidth(1000, 75, 12, 10));
        // Padding no wider than the stock inset subtracts nothing.
        assertEquals(750, ChatStyle.maxWidth(1000, 75, 10, 10));
        assertEquals(750, ChatStyle.maxWidth(1000, 75, 8, 10));
    }

    @Test
    public void receivedFillFollowsTheTheme() {
        assertEquals(0xFFF0F2F5, ChatStyle.receivedFill(false, false));
        assertEquals(0xFFF0F2F5, ChatStyle.receivedFill(false, true));
        assertEquals(0xFF303030, ChatStyle.receivedFill(true, false));
        assertEquals(0xFF1C1C1E, ChatStyle.receivedFill(true, true));
    }

    @Test
    public void blendMixesChannels() {
        assertEquals(0xFF808080, ChatStyle.blend(0xFFFFFFFF, 0xFF000000, 0.5f));
        assertEquals(0xFF000000, ChatStyle.blend(0xFFFFFFFF, 0xFF000000, 0f));
        assertEquals(0xFFFFFFFF, ChatStyle.blend(0xFFFFFFFF, 0xFF000000, 2f));
    }

    @Test
    public void pressedDarkensLightAndLightensDark() {
        assertEquals(0xFFD8DADD, ChatStyle.pressed(0xFFF0F2F5, false));
        assertEquals(0xFF454545, ChatStyle.pressed(0xFF303030, true));
    }

    @Test
    public void sentFillIsAFaintAccentTintOnThePage() {
        int accent = 0xFF0068FF;
        assertEquals(ChatStyle.blend(accent, 0xFFFFFFFF, 0.08f), ChatStyle.sentFill(accent, 0xFFFFFFFF, false));
        assertEquals(ChatStyle.blend(accent, 0xFF121212, 0.12f), ChatStyle.sentFill(accent, 0xFF121212, true));
        assertEquals(ChatStyle.blend(accent, 0xFF000000, 0.12f), ChatStyle.sentFill(accent, 0xFF000000, true));
        assertEquals(0xFF, ChatStyle.sentFill(accent, 0xFFFFFFFF, false) >>> 24);
        // Closer to the page than to the accent, in every theme.
        for (int page : new int[] {0xFFFFFFFF, 0xFF121212, 0xFF000000}) {
            boolean dark = page != 0xFFFFFFFF;
            int fill = ChatStyle.sentFill(accent, page, dark);
            assertTrue(distance(fill, page) < distance(fill, accent));
        }
    }

    private static int distance(int a, int b) {
        int sum = 0;
        for (int shift = 0; shift <= 16; shift += 8) sum += Math.abs(((a >> shift) & 0xFF) - ((b >> shift) & 0xFF));
        return sum;
    }

    @Test
    public void sentLinkIsTheAccentLightenedOnlyInDark() {
        int accent = 0xFF0068FF;
        assertEquals(accent, ChatStyle.sentLinkColor(accent, false));
        int dark = ChatStyle.sentLinkColor(accent, true);
        assertEquals(ChatStyle.blend(0xFFFFFFFF, accent, 0.35f), dark);
        assertTrue((dark & 0xFF) >= (accent & 0xFF));
        assertTrue(((dark >> 16) & 0xFF) > ((accent >> 16) & 0xFF));
    }

    @Test
    public void avatarIsBottomAlignedWithTheBubbleButNeverAboveTheRegion() {
        // 28px avatar, bubble bottom at 100: top at 72.
        assertEquals(72, ChatStyle.avatarTop(10, 100, 28));
        // A bubble shorter than the avatar keeps the avatar at the top of the region.
        assertEquals(10, ChatStyle.avatarTop(10, 30, 28));
        assertEquals(10, ChatStyle.avatarTop(10, 38, 28));
    }

    @Test
    public void onlyStickerRowsAreBubbleless() {
        assertTrue(ChatStyle.isStickerRow("com.zing.zalo.ui.chat.chatrow.ChatRowPhotoSticker"));
        assertTrue(ChatStyle.isStickerRow("com.zing.zalo.ui.chat.chatrow.ChatRowRecommendSticker"));
        assertTrue(ChatStyle.isStickerRow("com.zing.zalo.ui.chat.chatrow.ChatRowMultiStickers"));
        assertFalse(ChatStyle.isStickerRow("com.zing.zalo.ui.chat.chatrow.ChatRowText"));
        assertFalse(ChatStyle.isStickerRow("com.zing.zalo.ui.chat.chatrow.ChatRowGif"));
        assertFalse(ChatStyle.isStickerRow(null));
    }

    @Test
    public void senderNameIsGreyOnBothThemes() {
        assertEquals(0xFF65676B, ChatStyle.senderNameColor(false));
        assertEquals(0xFFB0B3B8, ChatStyle.senderNameColor(true));
    }

    @Test
    public void quoteCardIsOffTheBubbleFill() {
        assertEquals(0xFFE5E7EA, ChatStyle.quoteFill(0xFFF0F2F5, false));
        assertEquals(0xFF3E3E3E, ChatStyle.quoteFill(0xFF303030, true));
        // Sent: a light tinted fill gets darker, a dark one lighter.
        int light = ChatStyle.sentFill(0xFF0068FF, 0xFFFFFFFF, false);
        assertTrue((ChatStyle.quoteFill(light, false) & 0xFF) < (light & 0xFF));
        int dark = ChatStyle.sentFill(0xFF0068FF, 0xFF121212, true);
        assertTrue((ChatStyle.quoteFill(dark, true) & 0xFF) > (dark & 0xFF));
    }

    // ---- footer: time and status ----

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");
    private static final TimeZone HANOI = TimeZone.getTimeZone("Asia/Ho_Chi_Minh");
    /** Wednesday 2026-12-16 14:32 UTC. */
    private static final long NOW = 1_797_431_520_000L;
    private static final long HOUR = 3_600_000L;
    private static final long DAY = 24 * HOUR;

    @Test
    public void todayShowsOnlyTheClock() {
        assertEquals("14:32", ChatStyle.formatTime(NOW, NOW, UTC, true));
        assertEquals("09:05", ChatStyle.formatTime(NOW - 5 * HOUR - 27 * 60_000L, NOW, UTC, false));
        // A skewed clock: a time in the future counts as today.
        assertEquals("15:32", ChatStyle.formatTime(NOW + HOUR, NOW, UTC, true));
    }

    @Test
    public void thisWeekShowsTheWeekday() {
        // NOW is a Wednesday.
        assertEquals("Th 3 14:32", ChatStyle.formatTime(NOW - DAY, NOW, UTC, true));
        assertEquals("Tue 14:32", ChatStyle.formatTime(NOW - DAY, NOW, UTC, false));
        assertEquals("CN 14:32", ChatStyle.formatTime(NOW - 3 * DAY, NOW, UTC, true));
        assertEquals("Sun 14:32", ChatStyle.formatTime(NOW - 3 * DAY, NOW, UTC, false));
        assertEquals("Th 7 14:32", ChatStyle.formatTime(NOW - 4 * DAY, NOW, UTC, true));
        assertEquals("Th 5 14:32", ChatStyle.formatTime(NOW - 6 * DAY, NOW, UTC, true));
    }

    @Test
    public void olderThanAWeekShowsTheDate() {
        assertEquals("09/12/2026 14:32", ChatStyle.formatTime(NOW - 7 * DAY, NOW, UTC, true));
        assertEquals("09/12/2026 14:32", ChatStyle.formatTime(NOW - 7 * DAY, NOW, UTC, false));
        assertEquals("01/01/2026 14:32", ChatStyle.formatTime(NOW - 349 * DAY, NOW, UTC, true));
    }

    @Test
    public void dayBoundariesFollowTheZone() {
        // 2026-12-16 23:30 in Hanoi is 16:30 UTC; 40 minutes later it is already the next day there.
        long late = NOW + 2 * HOUR - 2 * 60_000L;
        assertEquals("23:30", ChatStyle.formatTime(late, late, HANOI, true));
        long justAfterMidnight = late + 40 * 60_000L;
        assertEquals("Th 4 23:30", ChatStyle.formatTime(late, justAfterMidnight, HANOI, true));
        // The same instants in UTC are the same day.
        assertEquals("16:30", ChatStyle.formatTime(late, justAfterMidnight, UTC, true));
    }

    @Test
    public void footerLineJoinsTimeAndStatus() {
        assertEquals("14:32 \u00b7 \u0110\u00e3 xem", ChatStyle.footerLine("14:32", "\u0110\u00e3 xem"));
        assertEquals("14:32", ChatStyle.footerLine("14:32", null));
        assertEquals("\u0110\u00e3 xem", ChatStyle.footerLine("", "\u0110\u00e3 xem"));
        assertEquals("", ChatStyle.footerLine(null, ""));
    }

    @Test
    public void footerVisibilityKeepsZalosAnswerForFailedAndRecalledRows() {
        // Stock shows the footer of a failed or recalled row: it stays.
        assertTrue(ChatStyle.footerVisible(true, true, false, false));
        // Stock shows the footer of an ordinary last-of-run row: hidden until revealed.
        assertFalse(ChatStyle.footerVisible(true, false, false, false));
        assertTrue(ChatStyle.footerVisible(true, false, true, false));
        // A row stock hides is shown once revealed, or as the last sent message.
        assertTrue(ChatStyle.footerVisible(false, false, true, false));
        assertTrue(ChatStyle.footerVisible(false, false, false, true));
        assertFalse(ChatStyle.footerVisible(false, true, false, false));
    }

    @Test
    public void tappingRevealsHidesAndMoves() {
        assertEquals("a", ChatStyle.nextReveal(null, "a"));
        assertEquals(null, ChatStyle.nextReveal("a", "a"));
        assertEquals("b", ChatStyle.nextReveal("a", "b"));
        assertEquals(null, ChatStyle.nextReveal("a", null));
    }

    @Test
    public void onlyTextBubblesReveal() {
        for (int type : new int[] {0, 3, 4, 19}) assertTrue(ChatStyle.revealsOnTap(type));
        for (int type : new int[] {1, 2, 5, 12, 18, 25, 100}) assertFalse(ChatStyle.revealsOnTap(type));
    }

    @Test
    public void footerTextSitsOnTheBubblesSide() {
        assertEquals(94f, ChatStyle.footerX(true, 10f, 200f, 100f, 6f), 0f);
        assertEquals(16f, ChatStyle.footerX(false, 10f, 200f, 100f, 6f), 0f);
    }

    @Test
    public void rowsWithTheirOwnFooterAreLeftAlone() {
        String base = "com.zing.zalo.ui.chat.chatrow.";
        assertTrue(ChatStyle.keepsOwnFooter(base + "ChatRowMsgInfo"));
        assertTrue(ChatStyle.keepsOwnFooter(base + "ChatRowEcardInfo"));
        assertFalse(ChatStyle.keepsOwnFooter(base + "ChatRowText"));
        assertFalse(ChatStyle.keepsOwnFooter("ChatRowMsgInfo"));
    }

    // ---- phase 4: header, composer, background ----

    @Test
    public void headerYieldsOnlyToAChatThemeThatIsOn() {
        assertTrue(ChatStyle.headerYieldsToTheme(true, true));
        assertFalse(ChatStyle.headerYieldsToTheme(true, false));
        assertFalse(ChatStyle.headerYieldsToTheme(false, true));
        assertFalse(ChatStyle.headerYieldsToTheme(false, false));
    }

    @Test
    public void everyChatGetsAHeaderAvatarWhileTheOptionIsOn() {
        assertTrue(ChatStyle.hasHeaderAvatar("123456789", true));
        assertTrue(ChatStyle.hasHeaderAvatar("group_987", true));
        assertFalse(ChatStyle.hasHeaderAvatar("", true));
        assertFalse(ChatStyle.hasHeaderAvatar(null, true));
        assertFalse(ChatStyle.hasHeaderAvatar("123456789", false));
        assertFalse(ChatStyle.hasHeaderAvatar("group_987", false));
        assertTrue(ChatStyle.isGroup("group_987"));
        assertFalse(ChatStyle.isGroup("123456789"));
    }

    @Test
    public void avatarIsScaledFromTheModuleSize() {
        assertEquals(32f / 90f, ChatStyle.avatarScale(32, 90), 0f);
        assertEquals(1f, ChatStyle.avatarScale(32, 0), 0f);
    }

    @Test
    public void pillIsAsRoundAsItsHeightAllows() {
        assertEquals(18f, ChatStyle.pillRadius(36f, 20f), 0f);
        assertEquals(20f, ChatStyle.pillRadius(60f, 20f), 0f);
        assertEquals(10f, ChatStyle.pillRadius(20f, 20f), 0f);
        assertEquals(0f, ChatStyle.pillRadius(0f, 20f), 0f);
        assertEquals(6f, ChatStyle.pillInset(48f, 6f), 0f);
        assertEquals(2f, ChatStyle.pillInset(8f, 6f), 0f);
        assertEquals(0f, ChatStyle.pillInset(0f, 6f), 0f);
    }

    @Test
    public void onlyTheStockColourInLightBecomesWhite() {
        int stock = 0xFFE2E9F1;
        assertTrue(ChatStyle.swapsBackground(false, true, stock, stock));
        // Dark and AMOLED keep Zalo's.
        assertFalse(ChatStyle.swapsBackground(true, true, stock, stock));
        // Wallpapers, chat themes (bitmaps) and a theme's own colour stay.
        assertFalse(ChatStyle.swapsBackground(false, false, 0, stock));
        assertFalse(ChatStyle.swapsBackground(false, true, 0xFF123456, stock));
    }

    @Test
    public void subtitleIsRecolouredUnlessItIsAChip() {
        assertTrue(ChatStyle.subtitleNeedsColor(0xB4FFFFFF, 0xFF6B7280, false));
        assertFalse(ChatStyle.subtitleNeedsColor(0xFF6B7280, 0xFF6B7280, false));
        assertFalse(ChatStyle.subtitleNeedsColor(0xB4FFFFFF, 0xFF6B7280, true));
    }

    @Test
    public void iconsAreTintedOncePerColour() {
        assertTrue(ChatStyle.needsTint(null, 0xFF081B3A));
        assertTrue(ChatStyle.needsTint(0xFFFFFFFF, 0xFF081B3A));
        assertFalse(ChatStyle.needsTint(0xFF081B3A, 0xFF081B3A));
    }
}
