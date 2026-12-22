package app.template.extension.phaseai;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

import app.template.extension.shared.settings.MorpheMenuController;
import app.template.extension.shared.settings.MorpheShortcut;

import java.util.HashMap;
import java.util.Map;

/**
 * Startup content provider injected by every Phase AI app's "Morphe settings" patch.
 * Runs before Application.onCreate so runtime hooks resolve their settings store and
 * safe-mode state on the very first tracker/sign-in call.
 */
public final class PhaseAiInitProvider extends ContentProvider {
    /**
     * Apps whose UI has no native settings row seam get the shared Morphe FAB controller
     * targeting their own Phase AI settings activity (Compose/React Native hosts).
     */
    private static final Map<String, String> FLOATING_ENTRY_TARGETS = new HashMap<>();
    private static final Map<String, String> SHORTCUT_TARGETS = new HashMap<>();
    static {
        SHORTCUT_TARGETS.put("com.deepseek.chat",
                "app.template.extension.phaseai.deepseek.DeepSeekSettingsActivity");
        SHORTCUT_TARGETS.put("com.moonshot.kimichat",
                "app.template.extension.phaseai.kimi.KimiSettingsActivity");
        SHORTCUT_TARGETS.put("ai.x.grok",
                "app.template.extension.phaseai.grok.GrokSettingsActivity");
        SHORTCUT_TARGETS.put("com.minimax.ai",
                "app.template.extension.phaseai.minimax.MiniMaxSettingsActivity");
        SHORTCUT_TARGETS.put("com.getliner.liner",
                "app.template.extension.phaseai.liner.LinerSettingsActivity");
        SHORTCUT_TARGETS.put("ai.sider.ChatGPT.android",
                "app.template.extension.phaseai.sider.SiderSettingsActivity");
        SHORTCUT_TARGETS.put("com.google.android.apps.pixel.creativeassistant",
                "app.template.extension.phaseai.pixelstudio.PixelStudioSettingsActivity");
        SHORTCUT_TARGETS.put("com.microsoft.office.officehubrow",
                "app.template.extension.phaseai.copilot.CopilotSettingsActivity");
        SHORTCUT_TARGETS.put("com.google.android.apps.privacy.wildlife",
                "app.template.extension.phaseai.wildlife.WildlifeSettingsActivity");
        FLOATING_ENTRY_TARGETS.put("ai.x.grok",
                "app.template.extension.phaseai.grok.GrokSettingsActivity");
        FLOATING_ENTRY_TARGETS.put("com.getliner.liner",
                "app.template.extension.phaseai.liner.LinerSettingsActivity");
        FLOATING_ENTRY_TARGETS.put("ai.sider.ChatGPT.android",
                "app.template.extension.phaseai.sider.SiderSettingsActivity");
        FLOATING_ENTRY_TARGETS.put("com.google.android.apps.pixel.creativeassistant",
                "app.template.extension.phaseai.pixelstudio.PixelStudioSettingsActivity");
        FLOATING_ENTRY_TARGETS.put("com.moonshot.kimichat",
                "app.template.extension.phaseai.kimi.KimiSettingsActivity");
        FLOATING_ENTRY_TARGETS.put("com.microsoft.office.officehubrow",
                "app.template.extension.phaseai.copilot.CopilotSettingsActivity");
        FLOATING_ENTRY_TARGETS.put("com.google.android.apps.privacy.wildlife",
                "app.template.extension.phaseai.wildlife.WildlifeSettingsActivity");
    }

    @Override
    public boolean onCreate() {
        try {
            Context context = getContext();
            if (context != null) {
                PhaseAiRuntime.initialize(context);
                try {
                    android.app.Application application =
                            (android.app.Application) context.getApplicationContext();
                    if (application != null) {
                        final String shortcutTarget = SHORTCUT_TARGETS.get(
                                context.getPackageName());
                        application.registerActivityLifecycleCallbacks(
                                new android.app.Application.ActivityLifecycleCallbacks() {
                            @Override
                            public void onActivityCreated(android.app.Activity activity, android.os.Bundle state) {}

                            @Override
                            public void onActivityStarted(android.app.Activity activity) {}

                            @Override
                            public void onActivityResumed(android.app.Activity activity) {
                                try {
                                    PhaseAiMicrogPermissions.onResumed(activity);
                                } catch (Throwable ignored) {
                                    // Fail open: never block the host activity.
                                }
                                if (shortcutTarget != null) {
                                    try {
                                        // Hosts (Kimi, DeepSeek, etc.) replace their dynamic
                                        // shortcut list while starting or navigating; keep
                                        // our additive shortcut present on every resume.
                                        MorpheShortcut.ensure(activity, shortcutTarget);
                                    } catch (Throwable ignored) {
                                        // Fail open: shortcut is an optional entry point.
                                    }
                                }
                            }

                            @Override
                            public void onActivityPaused(android.app.Activity activity) {}

                            @Override
                            public void onActivityStopped(android.app.Activity activity) {}

                            @Override
                            public void onActivitySaveInstanceState(
                                    android.app.Activity activity, android.os.Bundle state) {}

                            @Override
                            public void onActivityDestroyed(android.app.Activity activity) {}
                        });
                    }
                } catch (Throwable ignored) {
                    // Fail open: the per-activity hook is still installed where available.
                }
                try {
                    String target = FLOATING_ENTRY_TARGETS.get(context.getPackageName());
                    if (target != null) {
                        MorpheShortcut.ensure(context, target);
                        MorpheMenuController.install(context, target);
                    }
                    String shortcutTarget = SHORTCUT_TARGETS.get(context.getPackageName());
                    if (shortcutTarget != null) {
                        MorpheShortcut.ensure(context, shortcutTarget);
                    }
                } catch (Throwable ignored) {
                    // Fail open: the launcher shortcut from the app-start hook still exists.
                }
                try {
                    PhaseAiCacheCleanup.schedule(context);
                } catch (Throwable ignored) {
                    // Fail open.
                }
            }
        } catch (Throwable ignored) {
            // Fail open: the host app keeps booting with stock behavior.
        }
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
