package app.template.extension.xswipe;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Listeners hear a Space several seconds late, but mic events arrive at once. This holds
 * mic events back by the delay of the audio stream. Event and chat class
 * names are the same in X 12.53.0-prod.01 and 12.54.3-prod.01.
 */
public final class SpaceDelay {
    private static final String TAG = "XSpaceDelay";
    private static final Pattern NTP = Pattern.compile("\"ntp\":([0-9.]+)");
    private static final long NTP_TO_UNIX_SECONDS = 2208988800L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Set<Object> RELEASED =
            Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());

    private static volatile long delayMs;
    private static volatile long measuredAt;

    /** Called with every timed metadata block of the audio stream. */
    public static void metadata(Object metadata) {
        try {
            Matcher match = NTP.matcher(String.valueOf(metadata));
            if (!match.find()) return;
            long sentAt = (long) ((Double.parseDouble(match.group(1)) - NTP_TO_UNIX_SECONDS) * 1000);
            long delay = System.currentTimeMillis() - sentAt;
            // Larger values mean a replay of a recorded Space: leave those alone.
            delayMs = delay > 0 && delay < 60000 ? delay : 0;
            measuredAt = SystemClock.elapsedRealtime();
        } catch (Throwable t) {
            Log.e(TAG, "metadata", t);
        }
    }

    /** True when the event is kept here and will be sent again later. */
    public static boolean hold(final Object bus, Object event) {
        try {
            if (event == null
                    || !"com.x.spaces.statemachine.f1".equals(event.getClass().getName())) {
                return false;
            }
            synchronized (RELEASED) {
                if (RELEASED.remove(event)) return false;
            }
            long delay = delayMs;
            // No metadata lately: not listening to the delayed stream (for example speaking).
            if (delay < 500 || SystemClock.elapsedRealtime() - measuredAt > 10000) return false;

            Field field = event.getClass().getDeclaredField("a");
            field.setAccessible(true);
            final Object chat = field.get(event);
            String name = chat.getClass().getName();
            // Muted, unmuted, host muted all, host unmuted all.
            if (!name.equals("com.x.calling.chatman.y") && !name.equals("com.x.calling.chatman.a0")
                    && !name.equals("com.x.calling.chatman.r")
                    && !name.equals("com.x.calling.chatman.s")) {
                return false;
            }
            final Class<?> type = event.getClass();
            MAIN.postDelayed(() -> send(bus, type, chat), delay);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "hold", t);
            return false;
        }
    }

    private static void send(Object bus, Class<?> type, Object chat) {
        try {
            // A fresh time stamp, so the app does not treat the event as out of date.
            Object event = type.getConstructors()[0].newInstance(chat, System.currentTimeMillis());
            synchronized (RELEASED) {
                RELEASED.add(event);
            }
            // Non-suspending bus send: c(Object) in 12.53, d(Object) in
            // 12.54.3. Neither exists in the other version.
            try {
                bus.getClass().getMethod("c", Object.class).invoke(bus, event);
            } catch (NoSuchMethodException e) {
                bus.getClass().getMethod("d", Object.class).invoke(bus, event);
            }
        } catch (Throwable t) {
            Log.e(TAG, "send", t);
        }
    }
}
