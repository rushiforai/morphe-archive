package app.template.extension.shared.settings;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.os.Build;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Publishes the launcher long-press shortcut "Morphe settings" on the host app's
 * own icon. A dynamic shortcut is used (no activity-alias, no second home-screen
 * icon). Existing app shortcuts are preserved; publishing is fail-open.
 */
public final class MorpheShortcut {

    public static final String SHORTCUT_ID = "morphe_settings";
    public static final String LABEL = "Morphe settings";
    public static final int RANK = 0;

    private MorpheShortcut() {
    }

    public static void ensure(Context context, Class<?> targetActivity) {
        if (targetActivity != null) ensure(context, targetActivity.getName());
    }

    public static void ensure(Context context, String targetActivityClassName) {
        try {
            if (context == null || targetActivityClassName == null
                    || targetActivityClassName.isEmpty()) {
                return;
            }
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) return;
            Context app = context.getApplicationContext();
            if (app == null) app = context;
            ShortcutManager manager = (ShortcutManager) app.getSystemService(
                    Context.SHORTCUT_SERVICE);
            if (manager == null) return;

            List<String> existingIds = new ArrayList<>();
            List<ShortcutInfo> current = manager.getDynamicShortcuts();
            if (current != null) {
                for (ShortcutInfo info : current) {
                    if (info != null && info.getId() != null) existingIds.add(info.getId());
                }
            }

            // Clean up the old pre-shared Phase AI shortcut id so upgraded installs
            // do not show a second stale "Morphe" shortcut next to the shared one.
            if (existingIds.contains("morphe_phaseai_settings")) {
                try {
                    manager.removeDynamicShortcuts(Collections.singletonList("morphe_phaseai_settings"));
                    existingIds.remove("morphe_phaseai_settings");
                } catch (Throwable ignored) {
                }
            }

            ShortcutInfo shortcut = build(app, targetActivityClassName);
            if (shortcut == null) return;

            if (existingIds.contains(SHORTCUT_ID)) {
                // Already published; idempotent so periodic callers stay quiet.
                return;
            } else if (existingIds.isEmpty()) {
                manager.setDynamicShortcuts(Collections.singletonList(shortcut));
            } else {
                manager.addDynamicShortcuts(Collections.singletonList(shortcut));
            }
        } catch (Throwable ignored) {
            // Fail open: the app simply keeps its stock launcher shortcut list.
        }
    }

    private static ShortcutInfo build(Context context, String targetActivityClassName) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setClassName(context.getPackageName(), targetActivityClassName);
            ShortcutInfo.Builder builder = new ShortcutInfo.Builder(context, SHORTCUT_ID)
                    .setShortLabel(LABEL)
                    .setLongLabel(LABEL)
                    .setRank(RANK)
                    .setIntent(intent);
            int iconRes = context.getApplicationInfo().icon;
            if (iconRes != 0) {
                builder.setIcon(Icon.createWithResource(context, iconRes));
            }
            return builder.build();
        } catch (Throwable ignored) {
            return null;
        }
    }
}
