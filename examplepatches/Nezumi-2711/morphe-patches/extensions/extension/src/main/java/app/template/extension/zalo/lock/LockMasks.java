package app.template.extension.zalo.lock;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The Android-free decisions behind the surfaces that must not show a locked chat's content (notifications,
 * message list previews, search snippets, popups) and the share sheet's send check. Unit tested on the JVM.
 */
final class LockMasks {
    private LockMasks() { }

    /** Tells whether a chat is currently unlocked. */
    interface UnlockCheck {
        boolean isUnlocked(String threadId);
    }

    /** Replacement for a message's text in notifications and the in-app banner. */
    static String notificationText(boolean vietnamese) {
        return vietnamese ? "Tin nhắn mới" : "New message";
    }

    /** Replacement for the last-message preview in the Messages tab. */
    static String previewText(boolean vietnamese) {
        return vietnamese ? "🔒 Đã khóa" : "🔒 Locked";
    }

    /** True when the chat hides its content everywhere outside the chat itself. */
    static boolean hidesContent(Map<String, Integer> locks, String threadId) {
        if (locks == null || threadId == null) return false;
        Integer mode = locks.get(threadId);
        return mode != null && mode == LockStore.ALWAYS;
    }

    /** Thread ids whose content is hidden. */
    static Set<String> hiddenIds(Map<String, Integer> locks) {
        Set<String> ids = new LinkedHashSet<>();
        if (locks == null) return ids;
        for (Map.Entry<String, Integer> lock : locks.entrySet()) {
            if (lock.getValue() != null && lock.getValue() == LockStore.ALWAYS) ids.add(lock.getKey());
        }
        return ids;
    }

    /**
     * The distinct share targets that are locked in any mode and not unlocked right now, in the given order;
     * sending to them needs authentication first.
     */
    static List<String> needingAuth(Collection<String> targets, Map<String, Integer> locks, UnlockCheck unlocked) {
        List<String> pending = new ArrayList<>();
        if (targets == null || locks == null) return pending;
        for (String target : targets) {
            if (target == null || pending.contains(target)) continue;
            Integer mode = locks.get(target);
            if (mode == null || mode == LockStore.OFF) continue;
            if (!unlocked.isUnlocked(target)) pending.add(target);
        }
        return pending;
    }

    /** Whether a popup for the chat must be dropped: the content is hidden and the chat is not unlocked. */
    static boolean blocksPopup(Map<String, Integer> locks, String threadId, UnlockCheck unlocked) {
        return hidesContent(locks, threadId) && !unlocked.isUnlocked(threadId);
    }
}
