/*
 * Copyright (C) 2026 lavin33.
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.assistant;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.Nullable;

/** Dismisses model dialogs with their activity, including pending confirmation. */
final class AssistantDialog implements Application.ActivityLifecycleCallbacks {
    private final Activity owner;
    private final Dialog dialog;

    private AssistantDialog(Activity owner, Dialog dialog) {
        this.owner = owner;
        this.dialog = dialog;
    }

    static void show(Activity owner, Dialog dialog, @Nullable Runnable onDismiss) {
        if (!SettingsAssistant.canShow(owner)) {
            return;
        }

        Application application = owner.getApplication();
        AssistantDialog lifecycle = new AssistantDialog(owner, dialog);
        dialog.setOwnerActivity(owner);
        dialog.setOnDismissListener(ignored -> {
            application.unregisterActivityLifecycleCallbacks(lifecycle);
            if (onDismiss != null) {
                onDismiss.run();
            }
        });
        dialog.show();
        application.registerActivityLifecycleCallbacks(lifecycle);
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        if (activity == owner) {
            dialog.dismiss();
        }
    }

    @Override
    public void onActivityCreated(Activity activity, @Nullable Bundle state) {
    }

    @Override
    public void onActivityStarted(Activity activity) {
    }

    @Override
    public void onActivityResumed(Activity activity) {
    }

    @Override
    public void onActivityPaused(Activity activity) {
    }

    @Override
    public void onActivityStopped(Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle state) {
    }
}
