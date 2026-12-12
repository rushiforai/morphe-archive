package app.morphe.extension.maps.patches;

import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

import java.lang.reflect.Method;
import java.util.Arrays;

import app.morphe.extension.shared.Utils;

/**
 * Broadcasts Maps' navinfo protobuf (state, steps: maneuver, instruction text, structured lanes) to C5 App:
 * action app.ojapp.MAPS_GUIDE, package app.ojapp, extra "navinfo" (byte[]). Called on Maps' navigation-state thread.
 * Sent only when the bytes changed and >= 500 ms after the last send. Never throws into Maps.
 * shortcut: a change inside the 500 ms window is dropped until the next update (Maps sends one per GPS fix, ~1 s),
 * add a delayed resend if that shows.
 */
public final class GuideTapPatch {
    private static byte[] last;
    private static long lastAt;
    private static Class<?> messageClass;
    private static Method toByteArray;

    private GuideTapPatch() {
    }

    public static void onUpdate(Object message) {
        try {
            if (message == null) return;
            Method m = toByteArray;
            if (m == null || messageClass != message.getClass()) {
                m = message.getClass().getMethod("toByteArray"); // com.google.protobuf.MessageLite, not obfuscated
                messageClass = message.getClass();
                toByteArray = m;
            }
            byte[] bytes = (byte[]) m.invoke(message);
            if (Arrays.equals(bytes, last)) return;
            long now = SystemClock.elapsedRealtime();
            if (now - lastAt < 500) return;
            Context context = Utils.getContext();
            if (context == null) return;
            Intent intent = new Intent("app.ojapp.MAPS_GUIDE");
            intent.setPackage("app.ojapp");
            intent.putExtra("navinfo", bytes);
            context.sendBroadcast(intent);
            last = bytes;
            lastAt = now;
        } catch (Throwable ignored) {
        }
    }
}
