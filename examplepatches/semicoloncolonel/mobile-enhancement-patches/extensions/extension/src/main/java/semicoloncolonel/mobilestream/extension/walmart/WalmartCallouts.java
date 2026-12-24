package semicoloncolonel.mobilestream.extension.walmart;

import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Skips Walmart callout tooltips that appear on their own, such as "Tap to view
 * aisle location on store map" on list rows. Callouts that open when you tap an
 * info icon are not in the list and still show.
 */
@SuppressWarnings("unused")
public final class WalmartCallouts {
    private static final String TAG = "MSP-Walmart";
    private static final Set<String> SKIPPED = new HashSet<>(Arrays.asList("listDetailsCalloutId"));

    private WalmartCallouts() {
    }

    /**
     * Injection point: the start of the in-app message queue's show method,
     * (message) -> message id. Returns a stand-in id for a skipped callout, as
     * Walmart does when its callouts are turned off, or null to show the message.
     */
    public static String skip(Object message) {
        try {
            for (Field field : message.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                field.setAccessible(true);
                Object payload = field.get(message);
                String id = calloutId(payload);
                if (id != null) {
                    Log.i(TAG, "skipped the callout " + id);
                    return "msp-skipped-" + id;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "could not check a callout: " + t);
        }
        return null;
    }

    private static String calloutId(Object payload) throws IllegalAccessException {
        if (payload == null || payload instanceof String) return null;
        for (Field field : payload.getClass().getDeclaredFields()) {
            if (field.getType() != String.class || Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            Object value = field.get(payload);
            if (value instanceof String && SKIPPED.contains(value)) return (String) value;
        }
        return null;
    }
}
