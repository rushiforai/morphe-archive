package app.morphe.extension.shared.patches.toolkit;

import android.content.Context;

/** Test stand-in: records scheduled and cancelled Safe Offload background checks. */
final class SafeOffloadJobService {
    static int scheduledCount;
    static int cancelledCount;
    static long lastDelayMs;
    static long lastDeadlineMs;

    private SafeOffloadJobService() {}

    static void schedule(Context context, long delayMs, long deadlineMs) {
        scheduledCount++;
        lastDelayMs = delayMs;
        lastDeadlineMs = deadlineMs;
    }

    static void cancel(Context context) {
        cancelledCount++;
    }
}
