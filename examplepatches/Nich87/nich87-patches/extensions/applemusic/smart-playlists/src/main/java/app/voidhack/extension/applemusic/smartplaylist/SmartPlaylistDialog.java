package app.voidhack.extension.applemusic.smartplaylist;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.os.Bundle;

/** Keep dialogs tied to their host even when its view model survives rotation. */
final class SmartPlaylistDialog implements Application.ActivityLifecycleCallbacks {
    private final Activity owner;
    private final Dialog dialog;
    private final Runnable onRotate;

    SmartPlaylistDialog(Activity owner, Dialog dialog, Runnable onRotate, Runnable onDismiss) {
        this.owner = owner;
        this.dialog = dialog;
        this.onRotate = onRotate;
        owner.getApplication().registerActivityLifecycleCallbacks(this);
        dialog.setOnDismissListener(ignored -> {
            owner.getApplication().unregisterActivityLifecycleCallbacks(this);
            if (onDismiss != null) onDismiss.run();
        });
    }

    @Override public void onActivityDestroyed(Activity activity) {
        if (activity != owner || !dialog.isShowing()) return;
        if (activity.isChangingConfigurations() && onRotate != null) onRotate.run();
        dialog.dismiss();
    }

    @Override public void onActivityCreated(Activity owner, Bundle state) {}
    @Override public void onActivityStarted(Activity owner) {}
    @Override public void onActivityResumed(Activity owner) {}
    @Override public void onActivityPaused(Activity owner) {}
    @Override public void onActivityStopped(Activity owner) {}
    @Override public void onActivitySaveInstanceState(Activity owner, Bundle state) {}
}
