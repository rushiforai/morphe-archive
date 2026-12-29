import android.os.SystemClock;
import app.vibegram.extension.settings.VibeGramLog;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;

/**
 * Deferred-send helper for Ghost Mode on Telegram Android 13.4.6 (build 74211).
 *
 * Assigns a short future scheduleDate inside SendMessagesHelper.sendMessage (Lh4a.q0(Lf4a))
 * so Telegram delivers the message via its native scheduled queue without flipping online
 * status, and suppresses the immediate jump to Scheduled Messages (Lvr1.za).
 */
final class VibeGramGhostDeferredSend {
    static final int DEFAULT_DELAY_SEC = 15;
    static final int[] DELAY_OPTIONS_SEC = new int[] { 10, 15, 30 };

    private static final long SUPPRESS_OPEN_SCHEDULED_WINDOW_MS = 1800L;
    // Bitmasks verified in Ljb3.B(J)Z and Ljb3.C(J)Z for Telegram 13.4.6 (build 74211).
    private static final long SPECIAL_POSITIVE_DIALOG_MASK = 0x6000000000000000L;

    private static volatile long lastDeferredSendElapsedMs = 0L;

    private VibeGramGhostDeferredSend() {
    }

    static void clearSuppressionWindow() {
        lastDeferredSendElapsedMs = 0L;
    }

    static int normalizeDelaySec(int value) {
        for (int i = 0; i < DELAY_OPTIONS_SEC.length; i++) {
            if (DELAY_OPTIONS_SEC[i] == value) {
                return value;
            }
        }
        return DEFAULT_DELAY_SEC;
    }

    static void applyDeferredSend(vc0 sender, f4a params, int delaySec) {
        if (sender == null || params == null) {
            return;
        }
        try {
            // Respect manual scheduleDate (A) and quick-reply shortcuts (C).
            if (params.A != 0 || params.C != 0) {
                return;
            }
            long dialogId = params.p;
            if (dialogId == 0L) {
                return;
            }
            // Skip encrypted (secret) chats and folder/special positive dialog IDs.
            if (dialogId > 0L && (dialogId & SPECIAL_POSITIVE_DIALOG_MASK) != 0L) {
                return;
            }
            int account = sender.currentAccount;
            // Skip Saved Messages (sending to self).
            a6c userConfig = a6c.h(account);
            if (userConfig != null && dialogId == userConfig.e()) {
                return;
            }
            // Skip bots (Telegram rejects scheduled messages to bots).
            if (dialogId > 0L) {
                x87 controller = x87.s1(account);
                if (controller != null) {
                    TLRPC.User user = controller.X1(Long.valueOf(dialogId));
                    if (user != null && user.bot) {
                        return;
                    }
                }
            }
            ConnectionsManager cm = ConnectionsManager.getInstance(account);
            int now = cm != null ? cm.getCurrentTime() : 0;
            if (now <= 0) {
                now = (int) (System.currentTimeMillis() / 1000L);
            }
            params.A = now + normalizeDelaySec(delaySec);
            lastDeferredSendElapsedMs = SystemClock.elapsedRealtime();
        } catch (Throwable t) {
            VibeGramLog.warn("ghost.applyDeferredSend", t);
        }
    }

    static boolean shouldSuppressOpenScheduled(boolean active) {
        if (!active) {
            lastDeferredSendElapsedMs = 0L;
            return false;
        }
        long ts = lastDeferredSendElapsedMs;
        if (ts <= 0L) {
            return false;
        }
        long elapsed = SystemClock.elapsedRealtime() - ts;
        if (elapsed >= 0L && elapsed < SUPPRESS_OPEN_SCHEDULED_WINDOW_MS) {
            return true;
        }
        lastDeferredSendElapsedMs = 0L;
        return false;
    }
}
