package app.pcx.ext;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewParent;

/**
 * Hooks of the Mod settings patch, called from patched smali: the application start, the drawer's "Mod settings" item and the bottom
 * navigation tabs. The tabs are only hidden views (GONE, so the other three share the bar evenly): the navigation manager still owns
 * them, so deep links and buttons that open Browse or Deals keep working.
 */
public final class PcxSettingsHooks {
    private PcxSettingsHooks() {}

    private static final String TAG = "PCXSETTINGS";

    /** True in the helper process of the Restart app button (":pcxrestart"): LDApp.onCreate returns at once there, the app's own startup needs the main process. */
    public static boolean isRestartProcess() {
        try {
            if (Build.VERSION.SDK_INT >= 28) return String.valueOf(Application.getProcessName()).endsWith(":pcxrestart");
            java.io.BufferedReader r = new java.io.BufferedReader(new java.io.FileReader("/proc/self/cmdline"));
            try { return r.readLine().trim().endsWith(":pcxrestart"); } finally { r.close(); }
        } catch (Throwable t) {
            return false;
        }
    }

    /** LDApp.onCreate: preferences, and a lifecycle callback that re-applies the tabs whenever the main screen is shown again. */
    public static void init(Application app) {
        PcxPrefs.init(app);
        try {
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityResumed(Activity a) {
                    if (a.getClass().getName().endsWith(".MainActivity")) tabs(a.getWindow().getDecorView());
                }
                @Override public void onActivityCreated(Activity a, Bundle b) { }
                @Override public void onActivityStarted(Activity a) { }
                @Override public void onActivityPaused(Activity a) { }
                @Override public void onActivityStopped(Activity a) { }
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
                @Override public void onActivityDestroyed(Activity a) { }
            });
        } catch (Throwable t) {
            Log.w(TAG, "lifecycle", t);
        }
    }

    private static View byName(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    /** Navigation manager's tab binding (one call per tab, whenever a screen shows the bar): hide Browse and Deals unless their switch is on. */
    public static void tab(View item) {
        try {
            if (item == null) return;
            String name = item.getResources().getResourceEntryName(item.getId());
            if ("nav_browse".equals(name)) item.setVisibility(PcxPrefs.get(PcxPrefs.TAB_BROWSE) ? View.VISIBLE : View.GONE);
            else if ("nav_deals".equals(name)) item.setVisibility(PcxPrefs.get(PcxPrefs.TAB_DEALS) ? View.VISIBLE : View.GONE);
        } catch (Throwable ignored) {
        }
    }

    private static void tabs(View root) {
        tab(byName(root, "nav_browse"));
        tab(byName(root, "nav_deals"));
    }

    /** MainActivity: the drawer was just inflated. Wire its "Mod settings" item (added to the layout by the patch). */
    public static void drawer(final View drawer) {
        try {
            if (drawer == null) return;
            View item = byName(drawer, "drawer_pcx_mod");
            if (item == null) return;
            item.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    try {
                        Context c = v.getContext();
                        for (ViewParent p = drawer.getParent(); p != null; p = p.getParent()) {
                            if (p.getClass().getName().endsWith("DrawerLayout")) {
                                // R8 renamed DrawerLayout.closeDrawer(View) to b(View) in this build; the drawer is the child that holds our row
                                View d = drawer;
                                while (d.getParent() != p) d = (View) d.getParent();
                                p.getClass().getMethod("b", View.class).invoke(p, d);
                                break;
                            }
                        }
                        c.startActivity(new Intent().setClassName(c.getPackageName(), PcxSettingsActivity.class.getName()));
                    } catch (Throwable t) {
                        Log.w(TAG, "open settings", t);
                    }
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "drawer", t);
        }
    }
}
