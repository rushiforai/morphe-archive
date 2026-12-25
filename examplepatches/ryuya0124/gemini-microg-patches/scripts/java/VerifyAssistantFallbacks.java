package app.geminipatch.extension;

import java.util.concurrent.TimeUnit;

public final class VerifyAssistantFallbacks {
    public static void main(String[] args) {
        long now = TimeUnit.MINUTES.toNanos(10);
        long oldest = now - TimeUnit.MINUTES.toNanos(2);
        if (!GeminiLocationFallback.fresher(1, oldest, now)
                || GeminiLocationFallback.fresher(1, oldest - 1, now)
                || GeminiLocationFallback.fresher(now, now, now)
                || GeminiLocationFallback.fresher(now, now - 1, now)
                || GeminiLocationFallback.fresher(1, now + 1, now)
                || GeminiLocationFallback.fresher(0, 0, now)) throw new AssertionError("location age");
        Throwable denied = new Exception("PERMISSION_DENIED: Permission denied on the service.");
        if (!DeviceVoiceSearch.isDenied(denied) || !DeviceVoiceSearch.isDenied(new Exception("outer", denied))
                || DeviceVoiceSearch.isDenied(null) || DeviceVoiceSearch.isDenied(new Exception("UNAVAILABLE"))
                || DeviceVoiceSearch.isDenied(new Exception("not PERMISSION_DENIED"))
                || DeviceVoiceSearch.isDenied(new Exception())) throw new AssertionError("voice denial");
        System.out.println("Assistant fallback policies verified");
    }
}
