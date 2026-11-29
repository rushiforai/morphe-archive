package app.gogamid.morphed.extension.projectivy;

import android.content.res.Resources;
import android.net.Uri;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Fallback for icon packs whose appfilter still names an old package or
 * activity. Journey uses the Blueprint pack, which lists CloudStream's
 * pre-4.x launcher activity and GeForce NOW under the old Shield Hub package,
 * so those two cards fell back to their untinted TV banners.
 */
public final class IconPackAliases {

    private static final Map<String, String> BY_COMPONENT = new HashMap<>();

    static {
        BY_COMPONENT.put(
                "com.lagradost.cloudstream3/com.lagradost.cloudstream3.ui.account.accountselectactivity2",
                "cloudstream");
        BY_COMPONENT.put(
                "com.nvidia.geforcenow/com.nvidia.geforcenow.launchactivity",
                "geforce_now");
    }

    private IconPackAliases() {
    }

    /** Returns the active pack's drawable for a known stale component, or null. */
    public static Uri resolve(String pkg, String activity, Resources packResources, String packPackage) {
        if (pkg == null || activity == null || packResources == null || packPackage == null) {
            return null;
        }
        String drawable = BY_COMPONENT.get((pkg + "/" + activity).toLowerCase(Locale.ROOT));
        if (drawable == null) {
            return null;
        }
        if (packResources.getIdentifier(drawable, "drawable", packPackage) == 0) {
            return null;
        }
        return new Uri.Builder()
                .scheme("android.resource")
                .authority(packPackage)
                .appendPath("drawable")
                .appendPath(drawable)
                .build();
    }
}
