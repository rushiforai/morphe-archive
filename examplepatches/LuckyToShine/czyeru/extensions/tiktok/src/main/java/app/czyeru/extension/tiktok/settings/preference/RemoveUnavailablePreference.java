package app.czyeru.extension.tiktok.settings.preference;

import android.app.AlertDialog;
import android.content.Context;
import android.preference.Preference;
import android.view.View;

import app.czyeru.extension.shared.Logger;
import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.tiktok.SignedInUser;
import app.czyeru.extension.tiktok.privacy.CollectionRequests;

/** Removes saved videos that no longer exist, after asking. */
@SuppressWarnings("deprecation")
public final class RemoveUnavailablePreference extends Preference {
    /** Main thread only. */
    private static boolean running;

    public RemoveUnavailablePreference(Context context) {
        super(context);
        setKey("action_remove_unavailable_favorites");
        setPersistent(false);
        setTitle("Remove unavailable videos");
        setSummary("Take videos that were deleted or made private out of your Favorites. Asks first.");
    }

    @Override
    protected void onClick() {
        String uid = SignedInUser.id();
        if (uid == null) {
            Utils.showToastShort("Sign in to TikTok first");
            return;
        }
        if (running) {
            Utils.showToastShort("Already removing");
            return;
        }
        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setTitle("Remove unavailable videos?")
                .setMessage("TikTok takes every saved video it counts as unavailable out of your Favorites. "
                        + "TikTok does not show which ones. This cannot be undone, even if a video "
                        + "comes back later.")
                .setPositiveButton("Remove", (ignored, which) -> remove(uid))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
        SettingsUi.styleStandardAlertDialog(dialog);
    }

    private static void remove(String uid) {
        running = true;
        Utils.runOnBackgroundThread(() -> {
            String notice;
            try {
                CollectionRequests.removeUnavailable(uid);
                notice = "TikTok accepted the request";
            } catch (Throwable failure) {
                Logger.printException(() -> "Remove unavailable videos failed", failure);
                notice = "TikTok did not confirm it. Check your Favorites before trying again.";
            }
            String said = notice;
            Utils.runOnMainThread(() -> {
                running = false;
                Utils.showToastLong(said);
            });
        });
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);
        app.czyeru.extension.tiktok.Utils.setTitleAndSummaryColor(view);
    }
}
