package app.template.extension.shared.settings;

import android.content.ComponentName;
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
 *
 * <p>An existing shortcut with the stable id is compared against the current
 * target activity. If the extension activity moved (for example the legacy
 * PdbExtrasActivity was replaced by PdbSettingsActivity), the stale shortcut is
 * republished with the new component instead of being left pointing at a removed
 * class. A pinned copy is refreshed best-effort too.</p>
 */
public final class MorpheShortcut {

    public static final String SHORTCUT_ID = "morphe_settings";
    public static final String LABEL = "Morphe settings";
    public static final int RANK = 0;

    /** Pre-shared Phase AI shortcut id removed during migration. */
    static final String LEGACY_SHORTCUT_ID = "morphe_phaseai_settings";
    static final String ACTION = Intent.ACTION_VIEW;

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

            String packageName = app.getPackageName();
            List<ShortcutInfo> preserved = new ArrayList<>();
            ShortcutInfo existing = null;
            boolean legacyFound = false;
            List<ShortcutInfo> current = manager.getDynamicShortcuts();
            if (current != null) {
                for (ShortcutInfo info : current) {
                    if (info == null || info.getId() == null) continue;
                    String id = info.getId();
                    if (isLegacyShortcutId(id)) {
                        legacyFound = true;
                    } else if (SHORTCUT_ID.equals(id)) {
                        if (existing == null) existing = info;
                    } else {
                        preserved.add(info);
                    }
                }
            }

            // Clean up the old pre-shared Phase AI shortcut id so upgraded installs
            // do not show a second stale "Morphe" shortcut next to the shared one.
            if (legacyFound) {
                try {
                    manager.removeDynamicShortcuts(
                            Collections.singletonList(LEGACY_SHORTCUT_ID));
                } catch (Throwable ignored) {
                }
            }

            ShortcutInfo shortcut = build(app, targetActivityClassName);
            if (shortcut == null) return;

            if (existing != null) {
                if (!needsPublish(true,
                        intentAction(existing),
                        intentPackage(existing),
                        intentClass(existing),
                        packageName,
                        targetActivityClassName)) {
                    // Already published with the current target; periodic callers stay quiet.
                    return;
                }
                replaceExisting(manager, packageName, targetActivityClassName,
                        preserved, existing, shortcut);
                return;
            }

            if (preserved.isEmpty()) {
                manager.setDynamicShortcuts(Collections.singletonList(shortcut));
            } else {
                manager.addDynamicShortcuts(Collections.singletonList(shortcut));
            }
        } catch (Throwable ignored) {
            // Fail open: the app simply keeps its stock launcher shortcut list.
        }
    }

    /**
     * Pure decision used by {@link #ensure} and unit tests: publish when absent, or
     * when the existing shortcut no longer has the expected action/component.
     */
    static boolean needsPublish(boolean exists,
                                String existingAction,
                                String existingPackage,
                                String existingClass,
                                String targetPackage,
                                String targetClass) {
        if (!exists) return true;
        return !matchesTarget(existingAction, existingPackage, existingClass,
                targetPackage, targetClass);
    }

    static boolean matchesTarget(String action,
                                 String componentPackage,
                                 String componentClass,
                                 String targetPackage,
                                 String targetClass) {
        return ACTION.equals(action)
                && targetPackage != null && !targetPackage.isEmpty()
                && targetPackage.equals(componentPackage)
                && targetClass != null && !targetClass.isEmpty()
                && targetClass.equals(componentClass);
    }

    static boolean isLegacyShortcutId(String id) {
        return LEGACY_SHORTCUT_ID.equals(id);
    }

    private static void replaceExisting(ShortcutManager manager,
                                        String packageName,
                                        String targetActivityClassName,
                                        List<ShortcutInfo> preserved,
                                        ShortcutInfo existing,
                                        ShortcutInfo shortcut) {
        try {
            // Updates a matching dynamic/pinned shortcut where supported.
            manager.updateShortcuts(Collections.singletonList(shortcut));
        } catch (Throwable ignored) {
        }
        try {
            List<ShortcutInfo> replacement = new ArrayList<>(preserved.size() + 1);
            replacement.addAll(preserved);
            replacement.add(shortcut);
            manager.setDynamicShortcuts(replacement);
        } catch (Throwable ignored) {
            try {
                manager.addDynamicShortcuts(Collections.singletonList(shortcut));
            } catch (Throwable ignoredAgain) {
            }
        }
        try {
            if (hasStalePinnedShortcut(manager, packageName, targetActivityClassName)) {
                // Best-effort: updates an already-pinned copy without a new prompt.
                manager.requestPinShortcut(shortcut, null);
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean hasStalePinnedShortcut(ShortcutManager manager,
                                                  String packageName,
                                                  String targetActivityClassName) {
        try {
            List<ShortcutInfo> pinned = manager.getShortcuts(
                    ShortcutManager.FLAG_MATCH_PINNED);
            if (pinned == null) return false;
            for (ShortcutInfo info : pinned) {
                if (info != null && SHORTCUT_ID.equals(info.getId())
                        && needsPublish(true,
                        intentAction(info),
                        intentPackage(info),
                        intentClass(info),
                        packageName,
                        targetActivityClassName)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static String intentAction(ShortcutInfo info) {
        try {
            Intent intent = primaryIntent(info);
            return intent == null ? null : intent.getAction();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String intentPackage(ShortcutInfo info) {
        try {
            Intent intent = primaryIntent(info);
            ComponentName component = intent == null ? null : intent.getComponent();
            return component == null ? null : component.getPackageName();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String intentClass(ShortcutInfo info) {
        try {
            Intent intent = primaryIntent(info);
            ComponentName component = intent == null ? null : intent.getComponent();
            return component == null ? null : component.getClassName();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Intent primaryIntent(ShortcutInfo info) {
        if (info == null) return null;
        Intent[] intents = info.getIntents();
        if (intents != null && intents.length > 0) return intents[0];
        return null;
    }

    private static ShortcutInfo build(Context context, String targetActivityClassName) {
        try {
            Intent intent = new Intent(ACTION);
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
