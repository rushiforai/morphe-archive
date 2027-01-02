package tw.maps;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.SystemClock;
import android.util.Log;
import java.util.LinkedHashMap;
import java.util.Map;

/** Lets Pamogug say that a large motorcycle is led another way, and what that costs. Once for the same roads in a while. */
final class DetourNotice {
    private static final Uri DETOURS = Uri.parse("content://tw.pamogug.app.settings/v1/detours");
    /** A trip is asked for many times while it is planned and driven. */
    private static final long AGAIN_MS = 30 * 60_000;
    private static final Map<String, Long> told = new LinkedHashMap<>();

    private DetourNotice() {}

    static void tell(Detour detour, Detour.Best best) {
        String roads = String.join("、", detour.avoided), how = how(best);
        if (!fresh(roads + how, SystemClock.elapsedRealtime())) return;
        ContentValues all = new ContentValues();
        all.put("roads", roads);
        all.put("how", how);
        all.put("seconds", best.trip.seconds - detour.first.seconds);
        all.put("metres", best.trip.metres - detour.first.metres);
        new Thread(() -> {
            try {
                Context app = NativeCameraEvents.application();
                app.getContentResolver().insert(DETOURS, all);
            } catch (Throwable e) {
                Log.w("PamogugRoute", "Pamogug did not take it: " + e.getClass().getSimpleName());
            }
        }, "DetourNotice").start();
    }

    /** "through" with places to pass, "other" for another way of Google's own, "none" if there is none that is allowed. */
    static String how(Detour.Best best) {
        return best.allowed.isEmpty() ? "none" : best.question.through.isEmpty() ? "other" : "through";
    }

    static synchronized boolean fresh(String what, long now) {
        Long before = told.get(what);
        if (before != null && now - before < AGAIN_MS) return false;
        told.put(what, now);
        return true;
    }
}
