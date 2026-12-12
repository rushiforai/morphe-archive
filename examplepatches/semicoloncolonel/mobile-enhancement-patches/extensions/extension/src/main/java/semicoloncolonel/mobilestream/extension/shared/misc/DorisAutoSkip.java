package semicoloncolonel.mobilestream.extension.shared.misc;

import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Auto-skip for apps on DICE's Doris player (AMC+ and Shudder). The player's
 * skip marker view calls its private setActiveMarker(marker) whenever the
 * active marker changes, then shows its skip button. A tap on that button
 * reports the marker to the player, which seeks past it.
 *
 * {@link #onActiveMarker} runs at the top of setActiveMarker. When the marker
 * is an intro or recap skip marker the user chose, the view's own skip button
 * is pressed once it is on screen.
 */
@SuppressWarnings("unused")
public final class DorisAutoSkip {
    private static final String TAG = "MSP-DorisAutoSkip";

    private DorisAutoSkip() {
    }

    public static void onActiveMarker(Object view, Object marker) {
        try {
            if (marker == null || !marker.getClass().getSimpleName().equals("SkipMarker")) return;
            String type = typeOf(marker);
            boolean recap;
            if ("INTRO".equals(type)) recap = false;
            else if ("RECAP".equals(type)) recap = true;
            else return;
            if (!AutoSkip.wants(recap) || !AutoSkip.claim(view, marker)) return;
            Method getSkipButton = view.getClass().getMethod("getSkipButton");
            AutoSkip.click(recap, getSkipButton.invoke(view));
        } catch (Throwable t) {
            Log.w(TAG, "onActiveMarker failed", t);
        }
    }

    // The marker's only enum field is its type (INTRO, RECAP, CREDITS, ...).
    private static String typeOf(Object marker) throws IllegalAccessException {
        for (Field field : marker.getClass().getDeclaredFields()) {
            if (field.getType().isEnum()) {
                field.setAccessible(true);
                Object value = field.get(marker);
                return value == null ? null : ((Enum<?>) value).name();
            }
        }
        return null;
    }
}
