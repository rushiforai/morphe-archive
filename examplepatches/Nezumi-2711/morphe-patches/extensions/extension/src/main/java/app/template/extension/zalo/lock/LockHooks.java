package app.template.extension.zalo.lock;

import android.app.Activity;
import android.app.Notification;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.template.extension.zalo.buglog.Hits;
import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Hook entry points of the Lock chats patch for every surface outside the chat itself: notifications and the
 * in-app banner, the Messages tab preview, global search, the message / retry popups and the share sheet's send
 * button. Each one is a no-op unless the chat is locked ({@link LockStore#ALWAYS} for the surfaces that show
 * message content, any lock for the share sheet), and never throws into Zalo's code.
 */
public final class LockHooks {
    private LockHooks() { }

    private static final String TAG = "LockHooks";
    /** Extra that Zalo's chat notification builders put on the notification: the chat's thread id. */
    private static final String NOTIFICATION_THREAD_EXTRA = "extra_notification_uid_sender";
    private static final String MESSAGE_TEXT = "text";
    private static final String CONTACT_PROFILE = "com.zing.zalo.control.ContactProfile";

    private static volatile Field profileThread;
    private static volatile Field hitConversation;
    private static volatile Field conversationOwner;
    private static volatile Field popupThread;
    private static volatile Field sharePending;
    private static boolean shareAuthRunning;
    private static boolean shareResending;

    // ---------------------------------------------------------------------------------------------
    // Notifications
    // ---------------------------------------------------------------------------------------------

    /**
     * Hook in {@code mcu.f(int, Notification, kbu)} right before the notification is posted. For a chat in
     * {@link LockStore#ALWAYS} mode: the text, big text, inbox lines, messaging-style lines and ticker become
     * "New message", the picture preview is removed, and the inline Reply (RemoteInput) action is dropped. The
     * title (sender) stays.
     */
    public static void maskNotification(Notification notification) {
        try {
            if (notification == null || notification.extras == null) return;
            Bundle extras = notification.extras;
            String threadId = extras.getString(NOTIFICATION_THREAD_EXTRA);
            if (threadId == null || !LockMasks.hidesContent(ChatLock.all(), threadId)) return;
            Hits.lockChats();
            String text = LockMasks.notificationText(vietnamese());

            extras.putCharSequence(Notification.EXTRA_TEXT, text);
            if (extras.containsKey(Notification.EXTRA_BIG_TEXT)) extras.putCharSequence(Notification.EXTRA_BIG_TEXT, text);
            if (extras.containsKey(Notification.EXTRA_TEXT_LINES)) {
                extras.putCharSequenceArray(Notification.EXTRA_TEXT_LINES, new CharSequence[] { text });
            }
            maskMessages(extras, Notification.EXTRA_MESSAGES, text);
            maskMessages(extras, Notification.EXTRA_HISTORIC_MESSAGES, text);
            extras.remove(Notification.EXTRA_PICTURE);
            extras.remove("android.pictureIcon");
            notification.tickerText = text;
            notification.tickerView = null;
            notification.contentView = null;
            notification.bigContentView = null;
            notification.headsUpContentView = null;
            notification.actions = withoutReply(notification.actions);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.LOCK_CHATS, TAG, "notification not masked", failure);
        }
    }

    private static void maskMessages(Bundle extras, String key, String text) {
        Parcelable[] messages = extras.getParcelableArray(key);
        if (messages == null) return;
        for (Parcelable message : messages) {
            if (message instanceof Bundle) ((Bundle) message).putCharSequence(MESSAGE_TEXT, text);
        }
        extras.putParcelableArray(key, messages);
    }

    private static Notification.Action[] withoutReply(Notification.Action[] actions) {
        if (actions == null) return null;
        List<Notification.Action> kept = new ArrayList<>(actions.length);
        for (Notification.Action action : actions) {
            if (action != null && (action.getRemoteInputs() == null || action.getRemoteInputs().length == 0)) kept.add(action);
        }
        return kept.isEmpty() ? null : kept.toArray(new Notification.Action[0]);
    }

    /**
     * Hook in the in-app notification banner ({@code qwc}), right after the message text of the
     * {@code ContactProfile} was read: returns the replacement text for a locked chat, the text unchanged otherwise.
     */
    public static String maskBanner(Object profile, String text) {
        try {
            String threadId = threadOf(profile);
            if (threadId == null || !LockMasks.hidesContent(ChatLock.all(), threadId)) return text;
            Hits.lockChats();
            return LockMasks.notificationText(vietnamese());
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.LOCK_CHATS, TAG, "banner not masked", failure);
            return text;
        }
    }

    private static String threadOf(Object profile) {
        if (profile == null) return null;
        try {
            Field field = profileThread;
            if (field == null) {
                field = Class.forName(CONTACT_PROFILE).getField("c");
                profileThread = field;
            }
            Object id = field.get(profile);
            return id instanceof String ? (String) id : null;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.LOCK_CHATS, TAG, "contact profile id unavailable (ContactProfile.c)", failure);
            return null;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Messages tab
    // ---------------------------------------------------------------------------------------------

    /** Preview text for the conversation row of {@code threadId}; null when the row keeps Zalo's own preview. */
    public static CharSequence previewMask(String threadId) {
        try {
            if (threadId == null || !LockMasks.hidesContent(ChatLock.all(), threadId)) return null;
            Hits.lockChats();
            return LockMasks.previewText(vietnamese());
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.LOCK_CHATS, TAG, "preview not masked", failure);
            return null;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Global search
    // ---------------------------------------------------------------------------------------------

    /**
     * Hook at the start of the message search result constructor: removes the hits (one per conversation, each
     * {@code rlm.a} is a {@code wlm} whose {@code f} is the owner thread id) that belong to a hidden chat. Conversation
     * and contact results come from other searches and stay.
     */
    @SuppressWarnings("rawtypes")
    public static void filterSearchHits(ArrayList hits) {
        try {
            if (hits == null || hits.isEmpty()) return;
            Set<String> hidden = LockMasks.hiddenIds(ChatLock.all());
            if (hidden.isEmpty()) return;
            Iterator iterator = hits.iterator();
            while (iterator.hasNext()) {
                Object hit = iterator.next();
                if (hit == null) continue;
                if (hitConversation == null) hitConversation = hit.getClass().getField("a");
                Object conversation = hitConversation.get(hit);
                if (conversation == null) continue;
                if (conversationOwner == null) conversationOwner = conversation.getClass().getField("f");
                Object owner = conversationOwner.get(conversation);
                if (owner instanceof String && hidden.contains(owner)) {
                    iterator.remove();
                    Hits.lockChats();
                }
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.LOCK_CHATS, TAG, "search hits not filtered (rlm.a / wlm.f)", failure);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Popups
    // ---------------------------------------------------------------------------------------------

    /**
     * Hook at the start of {@code MessagePopupActivity.onNewIntent}: drops the popup entries ({@code E1}, the
     * static list the pager is built from) of locked chats that are not unlocked. When none is left, Zalo's own
     * code closes the popup.
     */
    @SuppressWarnings("rawtypes")
    public static void filterMessagePopups(Activity popup) {
        try {
            if (popup == null) return;
            Object value = popup.getClass().getField("E1").get(null);
            if (!(value instanceof ArrayList)) return;
            ArrayList entries = (ArrayList) value;
            Map<String, Integer> locks = ChatLock.all();
            if (entries.isEmpty() || LockMasks.hiddenIds(locks).isEmpty()) return;
            Iterator iterator = entries.iterator();
            while (iterator.hasNext()) {
                Object entry = iterator.next();
                if (entry == null) continue;
                if (popupThread == null) popupThread = entry.getClass().getField("a");
                Object id = popupThread.get(entry);
                if (id instanceof String && LockMasks.blocksPopup(locks, (String) id, ChatLock::isUnlocked)) {
                    iterator.remove();
                    Hits.lockChats();
                }
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.LOCK_CHATS, TAG, "message popup not filtered (MessagePopupActivity.E1)", failure);
        }
    }

    /**
     * Hook at the start of {@code RetryMsgPopupActivity.onCreate}: for a locked chat that is not unlocked the
     * static thread id ({@code p1}) is cleared, which makes Zalo's own code close the popup without showing the
     * failed message.
     */
    public static void guardRetryPopup(Activity popup) {
        try {
            if (popup == null) return;
            Field field = popup.getClass().getField("p1");
            Object id = field.get(null);
            if (id instanceof String && LockMasks.blocksPopup(ChatLock.all(), (String) id, ChatLock::isUnlocked)) {
                field.set(null, "");
                Hits.lockChats();
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.LOCK_CHATS, TAG, "retry popup not guarded (RetryMsgPopupActivity.p1)", failure);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Share sheet
    // ---------------------------------------------------------------------------------------------

    /**
     * Hook at the start of {@code ShareView.U7(npn)}, which sends the message to the selected targets
     * ({@code P2}, profiles keyed by thread id). Returns true when the send must not go on right now: a target
     * is locked and not unlocked, so authentication was started; on success every locked target is unlocked and
     * the send runs again, on cancel nothing is sent.
     */
    @SuppressWarnings("rawtypes")
    public static boolean guardShareSend(Object shareView, Object message) {
        try {
            if (shareView == null || message == null || shareResending) return false;
            Object value = shareView.getClass().getField("P2").get(shareView);
            if (!(value instanceof List) || ((List) value).isEmpty()) return false;
            List<String> targets = new ArrayList<>();
            for (Object profile : (List) value) {
                String id = threadOf(profile);
                if (id != null) targets.add(id);
            }
            List<String> pending = LockMasks.needingAuth(targets, ChatLock.all(), ChatLock::isUnlocked);
            if (pending.isEmpty()) return false;
            Hits.lockChats();
            // U7 also runs on Zalo's background executor; the prompt needs the main thread.
            if (Looper.myLooper() == Looper.getMainLooper()) startShareAuth(shareView, message, pending);
            else new Handler(Looper.getMainLooper()).post(() -> startShareAuth(shareView, message, pending));
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.LOCK_CHATS, TAG, "share send not guarded (ShareView.P2)", failure);
            return false;
        }
    }

    private static void startShareAuth(Object shareView, Object message, List<String> pending) {
        try {
            if (shareAuthRunning) return;
            Activity activity = ChatLock.activityOf(shareView);
            if (activity == null) return;
            shareAuthRunning = true;
            ChatLock.requireAuth(activity, pending.get(0),
                () -> {
                    shareAuthRunning = false;
                    for (String id : pending) ChatLock.unlock(id);
                    resend(shareView, message);
                },
                () -> shareAuthRunning = false);
        } catch (RuntimeException | LinkageError failure) {
            shareAuthRunning = false;
            NezumiLog.swallowedOnce(Patch.LOCK_CHATS, TAG, "share authentication not started", failure);
        }
    }

    private static void resend(Object shareView, Object message) {
        shareResending = true;
        try {
            for (Method method : shareView.getClass().getMethods()) {
                if (method.getName().equals("U7") && method.getParameterTypes().length == 1
                    && method.getParameterTypes()[0].isInstance(message)) {
                    method.invoke(shareView, message);
                    return;
                }
            }
            NezumiLog.swallowedOnce(Patch.LOCK_CHATS, TAG, "share send not resumed (ShareView.U7 missing)", new NoSuchMethodException("U7"));
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.LOCK_CHATS, TAG, "share send not resumed (ShareView.U7)", failure);
        } finally {
            shareResending = false;
        }
    }

    private static boolean vietnamese() {
        Context context = ChatLock.context();
        return context != null && ZaloEnv.isVietnamese(Patch.LOCK_CHATS, context);
    }
}
