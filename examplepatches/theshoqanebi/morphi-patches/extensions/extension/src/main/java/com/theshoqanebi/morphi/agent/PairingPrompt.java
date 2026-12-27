package com.theshoqanebi.morphi.agent;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

/**
 * Asks the user, inside the app, to compare the pairing code. It keeps the
 * agent visible and stops another app that took the port from reading files.
 */
final class PairingPrompt implements Application.ActivityLifecycleCallbacks {
    enum Answer {
        WAITING,
        CONFIRMED,
        REFUSED
    }

    private final Handler main = new Handler(Looper.getMainLooper());

    // Everything below is used on the main thread only, except answer.
    private Activity resumed;
    private AlertDialog dialog;
    private Activity owner;
    private String code;
    private volatile Answer answer = Answer.WAITING;
    private String askedCode; // Agent thread only.

    /** Shows the code if needed and returns what the user has said so far. */
    Answer ask(final String newCode) {
        if (!newCode.equals(askedCode)) {
            askedCode = newCode;
            answer = Answer.WAITING;
            main.post(
                    () -> {
                        close();
                        code = newCode;
                        show();
                    });
        }
        return answer;
    }

    void dismiss() {
        askedCode = null;
        main.post(
                () -> {
                    code = null;
                    close();
                });
    }

    private void finish(Answer result) {
        code = null;
        dialog = null;
        answer = result;
    }

    private void show() {
        if (code == null || resumed == null || dialog != null || resumed.isFinishing()) return;
        try {
            owner = resumed;
            dialog =
                    new AlertDialog.Builder(
                                    resumed, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                            .setTitle("Connect to Data Explorer?")
                            .setMessage(
                                    "This is a patched copy of the app. Data Explorer is asking"
                                            + " to open its private files.\n\nCode: "
                                            + code
                                            + "\n\nAllow it only if Data Explorer shows the same"
                                            + " code for this app.")
                            .setCancelable(false)
                            .setPositiveButton("Codes match", (d, w) -> finish(Answer.CONFIRMED))
                            .setNegativeButton("Don't allow", (d, w) -> finish(Answer.REFUSED))
                            .show();
        } catch (RuntimeException e) {
            dialog = null;
            Log.w(AgentProvider.TAG, "Cannot show the pairing code", e);
        }
    }

    private void close() {
        AlertDialog open = dialog;
        dialog = null;
        if (open == null) return;
        try {
            open.dismiss();
        } catch (RuntimeException e) {
            // Its window is already gone.
        }
    }

    @Override
    public void onActivityResumed(Activity activity) {
        if (resumed != activity) close();
        resumed = activity;
        show();
    }

    @Override
    public void onActivityPaused(Activity activity) {
        if (resumed == activity) resumed = null;
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        if (owner == activity) {
            close();
            owner = null;
        }
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle state) {}

    @Override
    public void onActivityStarted(Activity activity) {}

    @Override
    public void onActivityStopped(Activity activity) {}

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
}
