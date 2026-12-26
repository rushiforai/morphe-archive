package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import app.zaxor.extension.zalo.media.VoiceNoteTools;

import java.io.File;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class WaveVZaloSuiteTest {
    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Before
    public void setUp() {
        WaveVZaloSuite.clearTestState();
    }

    @Test
    public void destructiveActionConfirmGuardEnforcesTwoTapWindow() {
        assertTrue(WaveVZaloSuite.isDestructiveRelationshipAction("Hủy kết bạn"));
        assertTrue(WaveVZaloSuite.isDestructiveRelationshipAction("Leave group"));
        assertTrue(WaveVZaloSuite.isDestructiveRelationshipAction("  Delete chat  "));
        assertFalse(WaveVZaloSuite.isDestructiveRelationshipAction("Gửi tin nhắn"));
        assertFalse(WaveVZaloSuite.isDestructiveRelationshipAction("How do I leave group conversations?"));
        assertFalse(WaveVZaloSuite.isDestructiveRelationshipAction("Đừng hủy kết bạn nhé"));

        assertTrue(WaveVZaloSuite.sameRelationshipAccount("qa-one", "qa-one"));
        assertFalse(WaveVZaloSuite.sameRelationshipAccount("qa-one", "qa-two"));
        assertFalse(WaveVZaloSuite.sameRelationshipAccount("qa-one", null));
        assertFalse(WaveVZaloSuite.sameRelationshipAccount("default", "default"));
        assertTrue(WaveVZaloSuite.shouldInterceptDestructiveAction(true, "leave:grp1", 10_000L));
        assertFalse(WaveVZaloSuite.shouldInterceptDestructiveAction(true, "leave:grp1", 12_000L));
        assertTrue(WaveVZaloSuite.shouldInterceptDestructiveAction(true, "leave:grp1", 20_000L));
        assertFalse(WaveVZaloSuite.shouldInterceptDestructiveAction(false, "leave:grp2", 20_000L));
    }

    @Test
    public void voiceSpeedMemoryDraftsCleanCopyPinnedAndCompactBarWork() {
        assertEquals(1.5f, VoiceNoteTools.resolveRememberedVoiceSpeedPure(true, 1.0f, 1.5f), 0.001f);
        assertEquals(2.0f, VoiceNoteTools.resolveRememberedVoiceSpeedPure(true, 2.0f, 1.5f), 0.001f);
        assertEquals(1.0f, VoiceNoteTools.resolveRememberedVoiceSpeedPure(false, 1.0f, 1.5f), 0.001f);

        WaveVZaloSuite.saveDraft("chat_42", "Tin nháp Đại Ca");
        assertEquals("Tin nháp Đại Ca", WaveVZaloSuite.getDraft("chat_42"));
        WaveVZaloSuite.clearDraft("chat_42");
        assertNull(WaveVZaloSuite.getDraft("chat_42"));

        String dirty = "Xin\u200B chào\uFEFF   \r\n\r\n\r\nAnh em  ";
        assertEquals("Xin chào\n\nAnh em", WaveVZaloSuite.cleanCopiedChatText(dirty, true));
        assertEquals(dirty, WaveVZaloSuite.cleanCopiedChatText(dirty, false));

        assertTrue(WaveVZaloSuite.isPinnedBannerCandidate("chat_pin_board_bar", ""));
        assertTrue(WaveVZaloSuite.isPinnedBannerCandidate("", "Tin nhắn đã ghim: Họp 9h"));
        assertFalse(WaveVZaloSuite.isPinnedBannerCandidate("normal_row", "Xin chào"));

        assertEquals(276, WaveVZaloSuite.computeCompactTrayHeightPx(500, 3.0f, true));
        assertEquals(500, WaveVZaloSuite.computeCompactTrayHeightPx(500, 3.0f, false));
    }

    @Test
    public void callHudCacheBreakdownTimestampsAndMiniChatBoundsClampingWork() throws Exception {
        assertEquals("Wi-Fi • HD", WaveVZaloSuite.classifyCallNetworkLabel(true, false, 50_000, false));
        assertEquals("4G/5G • OK (M)", WaveVZaloSuite.classifyCallNetworkLabel(false, true, 5_000, true));
        assertEquals("4G/5G • LOW (M)", WaveVZaloSuite.classifyCallNetworkLabel(false, true, 500, true));

        File cacheDir = tmp.newFolder("zalo_cache");
        writeDummy(new File(cacheDir, "photo.jpg"), 2048);
        writeDummy(new File(cacheDir, "clip.mp4"), 4096);
        writeDummy(new File(cacheDir, "note.m4a"), 1024);
        writeDummy(new File(cacheDir, "pack.webp"), 512);
        WaveVZaloSuite.CacheBreakdown bd = WaveVZaloSuite.computeCacheBreakdown(cacheDir);
        assertEquals(4, bd.fileCount);
        assertEquals(2048L, bd.imageBytes);
        assertEquals(4096L, bd.videoBytes);
        assertEquals(1024L, bd.voiceBytes);
        assertEquals(512L, bd.stickerBytes);
        assertEquals(7680L, bd.totalBytes());
        assertEquals("7.5 KB", WaveVZaloSuite.formatByteSize(bd.totalBytes()));

        assertTrue(WaveVZaloSuite.isTimestampCandidate("", "09:15"));
        assertTrue(WaveVZaloSuite.isTimestampCandidate("chat_timestamp_tv", "Hôm qua"));
        assertFalse(WaveVZaloSuite.isTimestampCandidate("", "Tin nhắn thường"));

        int[] clamped = WaveVZaloSuite.clampOverlayCoordinates(2200, 2600, 160, 160, 1080, 2400, 120);
        assertEquals(960, clamped[0]);
        assertEquals(2280, clamped[1]);
        int[] full = WaveVZaloSuite.clampOverlayCoordinates(0, 0, -1, -1, 1080, 2400, 120);
        assertEquals(0, full[0]);
        assertEquals(0, full[1]);
    }

    private static void writeDummy(File file, int bytes) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(new byte[bytes]);
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeChatPresenter {
        private final String id;
        FakeChatPresenter(String id) { this.id = id; }
        public String g2() { return id; }
    }

    @SuppressWarnings("unused")
    private static final class FakeChatHost {
        final FakeChatPresenter H1;
        FakeChatHost(String convId) { this.H1 = new FakeChatPresenter(convId); }
    }

    private static class FakeInteractiveView extends View implements WaveVZaloSuite.ClickListenerAccessor {
        final Map<Integer, Object> tags = new HashMap<>();
        CharSequence desc;
        boolean clickable;
        OnClickListener clickListener;
        OnTouchListener touchListener;

        FakeInteractiveView(CharSequence desc) {
            super(null);
            this.desc = desc;
        }

        @Override public Object getTag(int key) { return tags.get(key); }
        @Override public void setTag(int key, Object tag) {
            if (tag == null) tags.remove(key); else tags.put(key, tag);
        }
        @Override public CharSequence getContentDescription() { return desc; }
        @Override public boolean isClickable() { return clickable; }
        @Override public void setClickable(boolean c) { this.clickable = c; }
        @Override public boolean hasOnClickListeners() { return clickListener != null; }
        @Override public void setOnClickListener(OnClickListener l) {
            this.clickListener = l;
        }
        @Override public View.OnClickListener getClickListenerForTest() { return clickListener; }
        @Override public void setOnTouchListener(OnTouchListener l) { this.touchListener = l; }
    }

    @SuppressWarnings("unused")
    private static final class FakeChatListView extends View {
        int lastScrolledPos = -1;
        FakeChatListView() { super(null); }
        public void smoothScrollToPosition(int pos) { this.lastScrolledPos = pos; }
    }

    private static final class FakeContainerGroup extends ViewGroup {
        final View[] children;
        FakeContainerGroup(View... children) {
            super(null);
            this.children = children;
        }
        @Override protected void onLayout(boolean changed, int l, int t, int r, int b) { }
        @Override public int getChildCount() { return children.length; }
        @Override public View getChildAt(int index) { return children[index]; }
    }

    @Test
    public void draftsFailClosedWithoutConversationIdAndIsolatePerThread() {
        // Fail closed when no unambiguous conversation ID exists (never fall back to Activity class or title!)
        assertNull(WaveVZaloSuite.resolveDraftConversationKey(null));
        assertNull(WaveVZaloSuite.resolveDraftConversationKey(null, null));

        Map<String, Object> onlyTitle = new LinkedHashMap<>();
        onlyTitle.put("title", "Zalo");
        onlyTitle.put("activityClass", "com.zing.zalo.ui.MainActivity");
        assertNull(WaveVZaloSuite.resolveDraftConversationKey(onlyTitle, null));

        // Reject invalid / placeholder / whitespace IDs
        Map<String, Object> badIds = new LinkedHashMap<>();
        badIds.put("uid", "0");
        badIds.put("userId", "-1");
        badIds.put("convId", "null");
        badIds.put("threadId", "Zalo");
        badIds.put("chatId", "chat with spaces");
        assertNull(WaveVZaloSuite.resolveDraftConversationKey(badIds, null));

        // Valid per-conversation keys extracted from extras and from Zalo ChatView/presenter g2()
        Map<String, Object> chatAExtras = new LinkedHashMap<>();
        chatAExtras.put("extra_uid", "1001001");
        String keyA = WaveVZaloSuite.resolveDraftConversationKey(chatAExtras, null);
        assertEquals("conv:1001001", keyA);

        Map<String, Object> chatBExtras = new LinkedHashMap<>();
        chatBExtras.put("groupId", "889900");
        String keyB = WaveVZaloSuite.resolveDraftConversationKey(chatBExtras, null);
        assertEquals("group:889900", keyB);

        String keyFromPresenter = WaveVZaloSuite.resolveDraftConversationKey(null, new FakeChatHost("group_42001"));
        assertEquals("conv:group_42001", keyFromPresenter);

        // Strict thread isolation: saving draft for chat A never leaks to chat B or null
        WaveVZaloSuite.saveDraft(keyA, "Private draft for Alice");
        assertEquals("Private draft for Alice", WaveVZaloSuite.getDraft(keyA));
        assertNull(WaveVZaloSuite.getDraft(keyB));
        assertNull(WaveVZaloSuite.getDraft(null));
        WaveVZaloSuite.saveDraft(null, "Must not store");
        assertNull(WaveVZaloSuite.getDraft(null));
    }

    @Test
    public void sensitiveClipboardDetectionAndSelfWriteLoopGuardWork() {
        assertTrue(WaveVZaloSuite.isSensitiveClipboardText("482910"));
        assertTrue(WaveVZaloSuite.isSensitiveClipboardText("Mã xác thực OTP của bạn là 654321"));
        assertTrue(WaveVZaloSuite.isSensitiveClipboardText("Your verification code is 998877"));
        assertTrue(WaveVZaloSuite.isSensitiveClipboardText("eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjM0NTY3ODkwIn0.sig"));
        assertTrue(WaveVZaloSuite.isSensitiveClipboardText("Bearer abcdef0123456789xyz"));
        assertTrue(WaveVZaloSuite.isSensitiveClipboardText("password: SuperSecret123"));
        assertTrue(WaveVZaloSuite.isSensitiveClipboardText("4532 1234 5678 9010"));
        assertTrue(WaveVZaloSuite.isSensitiveClipboardText("-----BEGIN RSA " + "PRIVATE KEY-----\nMIIE..."));

        assertFalse(WaveVZaloSuite.isSensitiveClipboardText("Hẹn anh em 7h tối ăn lẩu nhé!"));
        assertFalse(WaveVZaloSuite.isSensitiveClipboardText("Hello team, meeting moved to room 202."));

        // Self-write loop guard prevents infinite recursion on identical text or within active self-write window
        assertTrue(WaveVZaloSuite.shouldSkipClipboardRewrite("Clean", "Clean", false, null, 0L, 10_000L));
        assertTrue(WaveVZaloSuite.shouldSkipClipboardRewrite("Dirty\u200B", "Dirty", true, null, 0L, 10_000L));
        assertTrue(WaveVZaloSuite.shouldSkipClipboardRewrite("Dirty\u200B", "Dirty", false, "Dirty\u200B", 9_500L, 10_000L));
        assertFalse(WaveVZaloSuite.shouldSkipClipboardRewrite("Dirty\u200B", "Dirty", false, "Other", 9_500L, 10_000L));
    }

    @Test
    public void liveSweepWiresDestructiveGuardAndPinnedJumpReversiblyAndBoundsTapMap() {
        // Destructive tap map stays strictly bounded to 64 entries
        for (int i = 0; i < 100; i++) {
            assertTrue(WaveVZaloSuite.shouldInterceptDestructiveAction(true, "action_" + i, 10_000L + i));
        }
        assertTrue("DESTRUCTIVE_LAST_TAP must be bounded to <= 64 entries",
                WaveVZaloSuite.destructiveTapCacheSizeForTest() <= 64);

        // Live sweep wires destructive confirmation guard & pinned-message quick-jump click listener
        FakeInteractiveView leaveBtn = new FakeInteractiveView("Rời nhóm");
        leaveBtn.setClickable(true);
        View.OnClickListener originalLeaveClick = v -> {};
        leaveBtn.setOnClickListener(originalLeaveClick);
        FakeInteractiveView pinnedBanner = new FakeInteractiveView("Tin nhắn đã ghim: Thông báo quan trọng");
        FakeChatListView chatList = new FakeChatListView();
        FakeContainerGroup root = new FakeContainerGroup(leaveBtn, pinnedBanner, chatList);

        WaveVZaloSuite.sweepViews(root, root, false, false, true, true, false, 3.0f, new int[]{0});
        assertNotNull(leaveBtn.getTag(WaveVZaloSuite.TAG_DESTRUCTIVE_GUARD_ATTACHED));
        assertNotNull("Destructive button must keep click confirmation guard", leaveBtn.clickListener);
        assertTrue(leaveBtn.clickListener != originalLeaveClick);

        assertEquals(Boolean.TRUE, pinnedBanner.getTag(WaveVZaloSuite.TAG_PINNED_JUMP_ATTACHED));
        assertNotNull("Pinned banner must receive quick-jump click listener", pinnedBanner.clickListener);
        pinnedBanner.clickListener.onClick(pinnedBanner);
        assertEquals("Clicking pinned banner must jump chat list to top", 0, chatList.lastScrolledPos);

        // Toggling OFF cleans up both listeners and tags completely
        WaveVZaloSuite.sweepViews(root, root, false, false, false, false, false, 3.0f, new int[]{0});
        assertNull(leaveBtn.getTag(WaveVZaloSuite.TAG_DESTRUCTIVE_GUARD_ATTACHED));
        assertEquals(originalLeaveClick, leaveBtn.clickListener);
        assertNull(pinnedBanner.getTag(WaveVZaloSuite.TAG_PINNED_JUMP_ATTACHED));
        assertNull(pinnedBanner.clickListener);
        assertFalse(pinnedBanner.isClickable());

        // Gravity-aware clamping preserves CENTER and RIGHT/END offsets
        int[] rightClamped = WaveVZaloSuite.clampOverlayCoordinates(
                -90, 100, 160, 160, 1080, 2400, 120, Gravity.RIGHT | Gravity.TOP);
        assertEquals(-90, rightClamped[0]);
        assertEquals(100, rightClamped[1]);
    }
}
