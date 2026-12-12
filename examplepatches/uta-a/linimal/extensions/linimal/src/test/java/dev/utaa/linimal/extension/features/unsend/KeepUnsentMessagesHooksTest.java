package dev.utaa.linimal.extension.features.unsend;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public final class KeepUnsentMessagesHooksTest {
    private final List<String> notified = new ArrayList<>();
    private UnsentMessageStore store;

    @Before
    public void setUp() {
        notified.clear();
        store = new UnsentMessageStore(null, 100);
        UnsentMessageStore.resetForTesting(store);
        KeepUnsentMessagesHooks.setDependenciesForTesting(
                () -> true,
                () -> 123456L,
                () -> "u_self",
                (chatId, messageId) -> notified.add(chatId + ":" + messageId));
    }

    @After
    public void tearDown() {
        UnsentMessageStore.resetForTesting(null);
        KeepUnsentMessagesHooks.setDependenciesForTesting(null, null, null, null);
    }

    @Test
    public void mainUnsentKeepsAndRecordsWhenEnabled() {
        assertTrue(KeepUnsentMessagesHooks.isFeatureEnabled());
        assertTrue(KeepUnsentMessagesHooks.shouldKeepMainUnsent("u_friend", "987654321"));
        assertTrue(store.isUnsent("u_friend", 987654321L));
        assertEquals(1, notified.size());
        assertEquals("u_friend:987654321", notified.get(0));
    }

    @Test
    public void mainUnsentIsFailOpenWhenDisabledOrInvalidOrThrowing() {
        KeepUnsentMessagesHooks.setDependenciesForTesting(() -> false, () -> 1L, () -> "u_self", null);
        assertFalse(KeepUnsentMessagesHooks.isFeatureEnabled());
        assertFalse(KeepUnsentMessagesHooks.shouldKeepMainUnsent("u_friend", "12345"));
        assertFalse(store.isUnsent("u_friend", 12345L));

        KeepUnsentMessagesHooks.setDependenciesForTesting(
                () -> {
                    throw new RuntimeException("config error");
                },
                () -> 1L,
                () -> "u_self",
                null);
        assertFalse(KeepUnsentMessagesHooks.isFeatureEnabled());
        assertFalse(KeepUnsentMessagesHooks.shouldKeepMainUnsent("u_friend", "12345"));

        KeepUnsentMessagesHooks.setDependenciesForTesting(() -> true, () -> 1L, () -> "u_self", null);
        assertFalse(KeepUnsentMessagesHooks.shouldKeepMainUnsent("", "12345"));
        assertFalse(KeepUnsentMessagesHooks.shouldKeepMainUnsent("u_bad\nid", "12345"));
        assertFalse(KeepUnsentMessagesHooks.shouldKeepMainUnsent("u_friend", "not-a-number"));
        assertFalse(KeepUnsentMessagesHooks.shouldKeepMainUnsent("u_friend", "0"));
        assertFalse(KeepUnsentMessagesHooks.shouldKeepMainUnsent("u_friend", "-1"));
    }

    @Test
    public void mainSyncProtectsOthersMessagesButAllowsOwnUnsentUpdate() {
        // 相手のメッセージは保持する
        assertTrue(KeepUnsentMessagesHooks.shouldKeepMainSyncUnsent("c_group", 500L, "u_other"));
        assertTrue(store.isUnsent("c_group", 500L));

        // 自分のメッセージ（空文字 or 自分の mid）は通常どおり消す
        assertFalse(KeepUnsentMessagesHooks.shouldKeepMainSyncUnsent("c_group", 501L, ""));
        assertFalse(KeepUnsentMessagesHooks.shouldKeepMainSyncUnsent("c_group", 502L, null));
        assertFalse(KeepUnsentMessagesHooks.shouldKeepMainSyncUnsent("c_group", 503L, "u_self"));
        assertFalse(store.isUnsent("c_group", 501L));
        assertFalse(store.isUnsent("c_group", 502L));
        assertFalse(store.isUnsent("c_group", 503L));
    }

    @Test
    public void mainSyncStillProtectsOthersWhenOwnMidIsUnavailable() {
        KeepUnsentMessagesHooks.setDependenciesForTesting(() -> true, () -> 1L, () -> null, null);
        // 自分の空 senderMid は引き続き自分扱い、他人の非空 senderMid は保護される。
        assertFalse(KeepUnsentMessagesHooks.shouldKeepMainSyncUnsent("c_group", 600L, ""));
        assertTrue(KeepUnsentMessagesHooks.shouldKeepMainSyncUnsent("c_group", 601L, "u_other"));
    }

    @Test
    public void squareUnsentKeepsOthersMessagesAndAllowsOwnUnsent() {
        // 他のメンバーのメッセージは保持する
        assertTrue(KeepUnsentMessagesHooks.shouldKeepSquareUnsent("m_square", 700L, "p_other", true, "p_self"));
        assertTrue(store.isUnsent("m_square", 700L));
        assertEquals(1, notified.size());
        assertEquals("m_square:700", notified.get(0));

        // 自分の通常メッセージは消す（senderId が空または自分の memberId）
        assertFalse(KeepUnsentMessagesHooks.shouldKeepSquareUnsent("m_square", 701L, "", true, "p_self"));
        assertFalse(KeepUnsentMessagesHooks.shouldKeepSquareUnsent("m_square", 702L, "p_self", true, "p_self"));
        assertFalse(store.isUnsent("m_square", 701L));
        assertFalse(store.isUnsent("m_square", 702L));

        // システムメッセージ等 (isNormalMessage == false) は LINE 判定と同様に他者扱い
        assertTrue(KeepUnsentMessagesHooks.shouldKeepSquareUnsent("m_square", 703L, "p_self", false, "p_self"));
    }

    @Test
    public void uiNotificationErrorDoesNotPreventKeepingMessage() {
        KeepUnsentMessagesHooks.setDependenciesForTesting(
                () -> true,
                () -> 1L,
                () -> "u_self",
                (chatId, messageId) -> {
                    throw new RuntimeException("ui error");
                });
        assertTrue(KeepUnsentMessagesHooks.shouldKeepMainUnsent("u_friend", "777"));
        assertTrue(store.isUnsent("u_friend", 777L));
    }

    @Test
    public void nullTimestampOnBindIsIgnoredSafely() {
        KeepUnsentMessagesHooks.onMessageBound(null, "u_friend", 10L, true);
    }

    @Test
    public void badgeColorAdaptsToTimestampBrightnessAndNarrowWidthFallback() {
        assertEquals(UnsentBadgeDrawable.COLOR_ON_DARK_BG,
                UnsentBadgeDrawable.badgeColorForTimestampColor(0xFFFFFFFF));
        assertEquals(UnsentBadgeDrawable.COLOR_ON_LIGHT_BG,
                UnsentBadgeDrawable.badgeColorForTimestampColor(0xFF666666));
        // 幅がラベルより狭い場合（タイ語などの長文訳）は右見切れを防ぐため boundsLeft を返す。
        assertEquals(0f, UnsentBadgeDrawable.computeRowLeft(0, 120, 120, 80, 0, 0f, 50f, false), 0.01f);
        assertEquals(0f, UnsentBadgeDrawable.computeRowLeft(0, 120, 120, 80, 0, 30f, 80f, true), 0.01f);
        // 十分な幅がある場合は左端/右端にそろう。
        assertEquals(-20f, UnsentBadgeDrawable.computeRowLeft(0, 60, 60, 100, 0, 0f, 40f, false), 0.01f);
        assertEquals(20f, UnsentBadgeDrawable.computeRowLeft(0, 60, 60, 100, 0, 60f, 100f, true), 0.01f);
    }
}
