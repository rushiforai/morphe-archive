package app.jumpjump.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import java.util.Arrays;

public final class ModChangelogSplash {
    public static final String REPO_URL = "https://github.com/NaxonM/morphe-jumpjump-patches";
    public static final String TELEGRAM_URL = "https://t.me/naxworks";
    public static final String ACTION_SHOW_MOD_INFO = "app.jumpjump.action.SHOW_MOD_INFO";
    private static final String PREFS_NAME = "morphe_mod_splash";
    private static final String KEY_HIDE = "hide_splash_v365";

    private static final String SEEN = "notes_seen_version";
    private static final String VERSION = PatchUpdateChecker.PATCH_VERSION;
    private final Activity activity;
    private final SharedPreferences prefs;
    private final HomeBadge badge;
    private Dialog dialog;
    private boolean checking;
    private boolean available;
    private String latest = "", url = "", status = "";
    private ModDialog panel;

    private ModChangelogSplash(Activity activity) {
        this.activity = activity;
        prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        badge = new HomeBadge(activity, new ModCopy(activity), this::open);
        badge.setTag(this);
    }

    public static void showIfNeeded(Activity activity) {
        if (activity == null) return;
        activity.getWindow().getDecorView().post(() -> {
            if (activity.isDestroyed() || activity.isFinishing()) return;
            registerShortcuts(activity);
            ModChangelogSplash controller = new ModChangelogSplash(activity);
            controller.badge.attach();
            controller.refresh();
            controller.check(false);
            if (requested(activity.getIntent()) || (controller.unread() && !controller.hidden())) {
                controller.badge.postDelayed(controller::open, 280);
            }
        });
    }

    private static boolean requested(Intent intent) {
        return intent != null && ACTION_SHOW_MOD_INFO.equals(intent.getAction());
    }

    public static void handleNewIntent(Activity activity, Intent intent) {
        if (activity == null || !requested(intent)) return;
        activity.getWindow().getDecorView().post(() -> {
            android.view.ViewGroup content = activity.findViewById(android.R.id.content);
            for (int i = 0; i < content.getChildCount(); i++) {
                Object tag = content.getChildAt(i).getTag();
                if (tag instanceof ModChangelogSplash) {
                    ((ModChangelogSplash) tag).open();
                    break;
                }
            }
        });
    }

    private boolean unread() {
        return !VERSION.equals(prefs.getString(SEEN, ""));
    }

    private boolean hidden() {
        return prefs.getBoolean(KEY_HIDE, false);
    }

    private void open() {
        if (activity.isFinishing() || activity.isDestroyed() || dialog != null) return;
        registerShortcuts(activity);
        panel = new ModDialog(activity, new ModCopy(activity));
        dialog = panel.build(!hidden(), enabled -> prefs.edit().putBoolean(KEY_HIDE, !enabled).apply(),
                () -> {
                    if (available) PatchUpdateChecker.openMorpheOrReleases(activity, url);
                    else check(true);
                });
        dialog.setOnDismissListener(ignored -> {
            dialog = null;
            panel = null;
        });
        dialog.show();
        prefs.edit().putString(SEEN, VERSION).apply();
        refresh();
    }

    private void check(boolean force) {
        if (checking) return;
        checking = true;
        refresh();
        PatchUpdateChecker.checkInBackground(activity, force, (update, version, link, state) -> {
            checking = false;
            available = update;
            latest = version;
            url = link;
            status = state;
            refresh();
        });
    }

    private void refresh() {
        badge.render(new ModCopy(activity), available, unread());
        if (panel != null) {
            panel.status(checking, available, latest, "up_to_date".equals(status), "error".equals(status));
        }
    }

    static int dp(Context context, int amount) {
        return Math.round(context.getResources().getDisplayMetrics().density * amount);
    }

    private static void registerShortcuts(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) {
            return;
        }
        try {
            ShortcutManager sm = activity.getSystemService(ShortcutManager.class);
            if (sm == null) {
                return;
            }
            ModCopy copy = new ModCopy(activity);
            Intent infoIntent = new Intent(activity, activity.getClass());
            infoIntent.setAction(ACTION_SHOW_MOD_INFO);
            infoIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            ShortcutInfo infoShortcut = new ShortcutInfo.Builder(activity, "mod_info")
                    .setShortLabel(copy.text("title"))
                    .setIcon(Icon.createWithResource(activity, android.R.drawable.ic_menu_info_details))
                    .setIntent(infoIntent)
                    .build();

            Intent tgIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(TELEGRAM_URL));
            ShortcutInfo tgShortcut = new ShortcutInfo.Builder(activity, "telegram_channel")
                    .setShortLabel(copy.text("telegram_short"))
                    .setLongLabel(copy.text("telegram"))
                    .setIcon(Icon.createWithResource(activity, android.R.drawable.ic_menu_send))
                    .setIntent(tgIntent)
                    .build();

            Intent repoIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(REPO_URL));
            ShortcutInfo repoShortcut = new ShortcutInfo.Builder(activity, "patch_repo")
                    .setShortLabel(copy.text("repo"))
                    .setIcon(Icon.createWithResource(activity, android.R.drawable.ic_menu_compass))
                    .setIntent(repoIntent)
                    .build();

            sm.setDynamicShortcuts(Arrays.asList(infoShortcut, tgShortcut, repoShortcut));
        } catch (Throwable t) {
            Log.e("JJ_SPLASH", "registerShortcuts error", t);
        }
    }

}
