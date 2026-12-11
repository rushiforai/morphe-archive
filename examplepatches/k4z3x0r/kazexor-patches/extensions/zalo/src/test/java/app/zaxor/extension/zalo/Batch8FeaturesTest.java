package app.zaxor.extension.zalo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.zaxor.extension.zalo.call.RecordingLibrary;
import app.zaxor.extension.zalo.call.RecordingRetention;
import app.zaxor.extension.zalo.chat.ConversationMenuRegistry;
import app.zaxor.extension.zalo.chat.EmojiReactionDialog;
import app.zaxor.extension.zalo.chat.InstantDeleteEffect;
import app.zaxor.extension.zalo.chat.ReactionControls;
import app.zaxor.extension.zalo.messages.CleanChatList;
import app.zaxor.extension.zalo.messages.NotificationRules;
import app.zaxor.extension.zalo.navigation.ChatScreenGlass;
import app.zaxor.extension.zalo.navigation.UnreadGlow;
import app.zaxor.extension.zalo.passcode.BiometricLock;

public class Batch8FeaturesTest {

    @Test
    public void biometricLockTimeoutScopeAndExemptionRules() {
        assertEquals(BiometricLock.SCOPE_BOTH, BiometricLock.normalizeScope(null));
        assertEquals(BiometricLock.SCOPE_BOTH, BiometricLock.normalizeScope("weird"));
        assertEquals(BiometricLock.SCOPE_APP, BiometricLock.normalizeScope(" APP "));
        assertEquals(BiometricLock.SCOPE_CHAT, BiometricLock.normalizeScope("chat"));

        assertEquals(0, BiometricLock.normalizeTimeoutSec(-5));
        assertEquals(60, BiometricLock.normalizeTimeoutSec(60));
        assertEquals(900, BiometricLock.normalizeTimeoutSec(99999));

        assertTrue(BiometricLock.needsAuthentication(-1L, 1000L, 60));
        assertTrue(BiometricLock.needsAuthentication(5000L, 4000L, 60));
        assertTrue(BiometricLock.needsAuthentication(1000L, 1001L, 0));
        assertFalse(BiometricLock.needsAuthentication(1000L, 60999L, 60));
        assertTrue(BiometricLock.needsAuthentication(1000L, 61000L, 60));

        // Session-vs-background relock invariants
        assertTrue(BiometricLock.shouldRequireAppUnlock(false, 0L, 5000L, 60));
        assertFalse(BiometricLock.shouldRequireAppUnlock(true, 0L, 999999L, 60));
        assertFalse(BiometricLock.shouldRequireAppUnlock(true, 10000L, 35000L, 60));
        assertTrue(BiometricLock.shouldRequireAppUnlock(true, 10000L, 70000L, 60));
        assertTrue(BiometricLock.shouldRequireAppUnlock(true, 10000L, 10001L, 0));

        // Exact VoIP activity class exemptions only (no loose suffix/substring match)
        assertTrue(BiometricLock.isExemptActivityClass("zm.voip.ui.incall.ZmInCallActivity"));
        assertTrue(BiometricLock.isExemptActivityClass("zm.voip.ui.incall.GroupCallActivity"));
        assertFalse(BiometricLock.isExemptActivityClass("com.zing.zalo.ui.InCallActivity"));
        assertFalse(BiometricLock.isExemptActivityClass("com.zing.zalo.ui.MainTabActivity"));
    }

    @Test
    public void notificationRulesDiacriticsPrecedenceZeroWidthAndJsonRoundTrip() {
        assertEquals("khuyen mai don hang", NotificationRules.normalize("Khuyến Mãi Đơn Hàng"));
        assertEquals("khuyen mai", NotificationRules.normalize("k\u200Bhuyến\uFEFF mãi"));
        NotificationRules.RuleSet rules = new NotificationRules.RuleSet(
            Arrays.asList("khuyến mãi", "quảng cáo", "KHUYEN MAI"),
            Collections.singletonList("mã otp"),
            Collections.singletonList("Shopee OA"),
            Collections.singletonList("Sếp Tuấn")
        );
        // Deduplicated diacritic-insensitively
        assertEquals(2, rules.blockKeywords.size());

        String json = NotificationRules.toJson(rules);
        NotificationRules.RuleSet restored = NotificationRules.fromJson(json);
        assertEquals(rules.blockKeywords, restored.blockKeywords);
        assertEquals(rules.allowKeywords, restored.allowKeywords);
        assertEquals(rules.blockSenders, restored.blockSenders);
        assertEquals(rules.allowSenders, restored.allowSenders);
        assertEquals(0, NotificationRules.fromJson("{corrupt").totalCount());

        // Block matching keyword (diacritic-insensitive and zero-width evasion resistant)
        assertTrue(NotificationRules.shouldBlock("Cửa hàng ABC", "Săn deal khuyen mai cực sốc!", restored, false));
        assertTrue(NotificationRules.shouldBlock("Cửa hàng ABC", "Săn deal k\u200Bhuyến mãi!", restored, false));
        // Precedence: blocked sender wins over allow keyword
        assertTrue(NotificationRules.shouldBlock("Shopee OA", "Khuyến mãi + Ma OTP của bạn là 123456", restored, false));
        // Allow keyword overrides block keyword for non-blocked senders
        assertFalse(NotificationRules.shouldBlock("Ngân hàng", "Khuyến mãi + Ma OTP của bạn là 123456", restored, false));
        // Allow VIP sender overrides block keyword
        assertFalse(NotificationRules.shouldBlock("Sep Tuan", "Gửi anh file quảng cáo nhé", restored, false));
        // Incoming calls / foreground notifications are NEVER blocked
        assertTrue(NotificationRules.shouldBlock("Shopee OA", "Đơn hàng", restored, false));
        assertFalse(NotificationRules.shouldBlock("Shopee OA", "Đơn hàng", restored, true));
    }

    @Test
    public void cleanChatListSanitizesBidiAndStripsEmojisFlagsAndKeycaps() {
        assertEquals("Anh Nam", CleanChatList.sanitizeDisplayName("  \u202EAnh\u0007 Nam\u200F  "));
        assertEquals("Anh Nam", CleanChatList.sanitizeDisplayName("\u2066Anh\u200B Nam\u2069"));
        assertEquals("", CleanChatList.sanitizeDisplayName(null));
        StringBuilder longInput = new StringBuilder();
        for (int i = 0; i < 100; i++) longInput.append('A');
        assertEquals(80, CleanChatList.sanitizeDisplayName(longInput.toString()).length());

        assertEquals("Hello world", CleanChatList.stripPreviewEmojis("Hello 🔥 world 😂"));
        assertEquals("VN test", CleanChatList.stripPreviewEmojis("VN 🇻🇳 test"));
        assertEquals("two", CleanChatList.stripPreviewEmojis("1️⃣ two"));
        assertEquals("[emoji]", CleanChatList.stripPreviewEmojis("🔥🔥❤️"));
        assertEquals("Plain text", CleanChatList.stripPreviewEmojis("Plain text"));

        // Baked menu contributor flags default to false until patched by Morphe
        assertFalse(ConversationMenuRegistry.isReadOnlyPatchApplied());
        assertFalse(ConversationMenuRegistry.isCleanChatListPatchApplied());
        assertFalse(ConversationMenuRegistry.isBiometricPatchApplied());
    }

    @Test
    public void instantDeleteAndReactionControlsAndEmojiRecents() {
        assertFalse(InstantDeleteEffect.shouldSkipDeleteSnackbar(false));
        assertTrue(InstantDeleteEffect.shouldSkipDeleteSnackbar(true));

        // Mutual exclusion: hiding the reaction bar forces custom emoji button inactive
        assertFalse(ReactionControls.isCustomEmojiButtonActive(true, true));
        assertFalse(ReactionControls.isCustomEmojiButtonActive(false, false));
        assertTrue(ReactionControls.isCustomEmojiButtonActive(false, true));

        assertEquals("🔥", EmojiReactionDialog.sanitizeSingleEmoji("  🔥 extra "));
        assertEquals("❤️", EmojiReactionDialog.sanitizeSingleEmoji("❤️"));
        assertEquals("🇻🇳", EmojiReactionDialog.sanitizeSingleEmoji("🇻🇳"));
        assertEquals("1️⃣", EmojiReactionDialog.sanitizeSingleEmoji("1️⃣"));
        assertEquals("", EmojiReactionDialog.sanitizeSingleEmoji("   "));
        assertEquals("", EmojiReactionDialog.sanitizeSingleEmoji("hello"));
        assertEquals("", EmojiReactionDialog.sanitizeSingleEmoji("🔥,💀"));
        assertEquals("", EmojiReactionDialog.sanitizeSingleEmoji("\u202E🔥"));

        // Legacy CSV read compatibility + JSON array persistence
        String jsonRecents = EmojiReactionDialog.prependRecent("😂,👍,🔥", "🔥");
        assertTrue(jsonRecents.startsWith("["));
        assertEquals(Arrays.asList("🔥", "😂", "👍"), EmojiReactionDialog.parseRecents(jsonRecents));

        String[] distinct = {
            "🔥", "💀", "😭", "🤣", "🥹", "😍", "🤩", "😎",
            "🥳", "🤯", "🫡", "🫶", "❤️", "💔", "💯",
            "✨", "🎉", "🙏", "👍", "🇻🇳"
        };
        String capped = "";
        for (String e : distinct) {
            capped = EmojiReactionDialog.prependRecent(capped, e);
        }
        List<String> parsed = EmojiReactionDialog.parseRecents(capped);
        assertEquals(18, parsed.size());
        assertEquals("🇻🇳", parsed.get(0));
    }

    @Test
    public void chatScreenGlassAndUnreadGlowHelpers() {
        assertTrue(ChatScreenGlass.resolveSurfaceColor(true, true) != ChatScreenGlass.resolveSurfaceColor(true, false));
        assertTrue(ChatScreenGlass.resolveSurfaceColor(false, true) != ChatScreenGlass.resolveSurfaceColor(false, false));
        assertTrue(ChatScreenGlass.resolveHairlineColor(true, true) != ChatScreenGlass.resolveHairlineColor(false, true));

        assertEquals(0.72f, UnreadGlow.pulseFactor(12345L, false), 0.001f);
        for (long t = 0; t <= 2200L; t += 200L) {
            float f = UnreadGlow.pulseFactor(t, true);
            assertTrue("pulse out of bounds: " + f, f >= 0.34f && f <= 1.01f);
        }
    }

    @Test
    public void recordingLibraryAndRetentionPureHelpers() {
        assertTrue(RecordingLibrary.matchesQuery("Cuộc gọi - Nguyễn Văn Đạt.m4a", "nguyen van dat"));
        assertTrue(RecordingLibrary.matchesQuery("call.m4a", ""));
        assertFalse(RecordingLibrary.matchesQuery("call.m4a", "minh"));
        assertEquals("0:05", RecordingLibrary.formatDuration(5000L));
        assertEquals("2:05", RecordingLibrary.formatDuration(125_000L));
        assertEquals("512 B", RecordingLibrary.formatSize(512L));
        assertEquals("1.5 MB", RecordingLibrary.formatSize((long) (1.5 * 1024 * 1024)));

        assertEquals(0, RecordingRetention.normalizeDays(15));
        assertEquals(30, RecordingRetention.normalizeDays(30));
        assertEquals(60, RecordingRetention.normalizeDays(60));
        assertEquals(90, RecordingRetention.normalizeDays(90));

        long day = 24L * 60L * 60L * 1000L;
        long now = RecordingRetention.MIN_PLAUSIBLE_EPOCH_MS + 100L * day;
        assertFalse(RecordingRetention.isExpired(now - 29 * day, now, 30));
        assertTrue(RecordingRetention.isExpired(now - 31 * day, now, 30));
        assertFalse(RecordingRetention.isExpired(now - 99 * day, now, 0));
        // Plausible epoch safety floor: bogus pre-2020 timestamps are NEVER auto-deleted
        assertFalse(RecordingRetention.isExpired(0L, now, 30));
        assertFalse(RecordingRetention.isExpired(1000L, now, 30));
        assertFalse(RecordingRetention.isExpired(RecordingRetention.MIN_PLAUSIBLE_EPOCH_MS - 1L, now, 30));

        assertTrue(RecordingRetention.shouldSweepNow(0L, now));
        assertFalse(RecordingRetention.shouldSweepNow(now - day / 2, now));
        assertTrue(RecordingRetention.shouldSweepNow(now - day, now));
    }
}
