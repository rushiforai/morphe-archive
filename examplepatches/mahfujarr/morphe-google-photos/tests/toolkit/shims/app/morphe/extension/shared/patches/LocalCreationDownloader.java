package app.morphe.extension.shared.patches;

import android.content.Context;
import java.util.concurrent.atomic.AtomicInteger;

public final class LocalCreationDownloader {
    public static volatile String mockToken = "token-1";
    public static volatile String nextRefreshedToken = "token-2";
    public static final AtomicInteger getTokenCalls = new AtomicInteger(0);
    public static final AtomicInteger invalidateCalls = new AtomicInteger(0);

    public static void reset() {
        mockToken = "token-1";
        nextRefreshedToken = "token-2";
        getTokenCalls.set(0);
        invalidateCalls.set(0);
    }

    public static String getAuthToken(Context context, String preferredAccountName) {
        getTokenCalls.incrementAndGet();
        return mockToken;
    }

    public static void invalidateAuthToken(Context context, String token) {
        invalidateCalls.incrementAndGet();
        mockToken = nextRefreshedToken;
    }
}
