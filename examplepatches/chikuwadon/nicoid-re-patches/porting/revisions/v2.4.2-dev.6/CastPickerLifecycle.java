package e.e.a;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Bundle;

import java.util.IdentityHashMap;
import java.util.Map;

/** Main-thread registration scoped to the Activity hosting each picker. */
final class CastPickerLifecycle implements Application.ActivityLifecycleCallbacks {
    private static final Map<AlertDialog, CastPickerLifecycle> ACTIVE = new IdentityHashMap<>();
    private final Activity owner;
    private final AlertDialog dialog;

    private CastPickerLifecycle(Activity owner, AlertDialog dialog) {
        this.owner = owner;
        this.dialog = dialog;
    }

    static void watch(AlertDialog dialog) {
        Context context = dialog.getContext();
        while (context instanceof ContextWrapper && !(context instanceof Activity)) {
            Context base = ((ContextWrapper) context).getBaseContext();
            if (base == context) return;
            context = base;
        }
        if (!(context instanceof Activity) || ACTIVE.containsKey(dialog)) return;
        Activity activity = (Activity) context;
        CastPickerLifecycle watcher = new CastPickerLifecycle(activity, dialog);
        activity.getApplication().registerActivityLifecycleCallbacks(watcher);
        ACTIVE.put(dialog, watcher);
    }

    static void unwatch(android.content.DialogInterface dialog) {
        CastPickerLifecycle watcher = ACTIVE.remove(dialog);
        if (watcher != null) {
            watcher.owner.getApplication().unregisterActivityLifecycleCallbacks(watcher);
        }
    }

    private void close(Activity activity) {
        if (activity != owner) return;
        unwatch(dialog);
        dialog.dismiss();
    }

    @Override public void onActivityStopped(Activity activity) { close(activity); }
    @Override public void onActivityDestroyed(Activity activity) { close(activity); }
    @Override public void onActivityCreated(Activity activity, Bundle state) {}
    @Override public void onActivityStarted(Activity activity) {}
    @Override public void onActivityResumed(Activity activity) {}
    @Override public void onActivityPaused(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
}
