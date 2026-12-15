package app.morphe.extension.syncforreddit.ui.share;

import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;

import app.morphe.extension.shared.Logger;

/**
 * Carries out a copy chosen at the top of the share sheet. Android confirms it on the screen
 * itself, since every version that offers these actions shows its own clipboard preview.
 */
public final class ShareActionReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String what = intent.getStringExtra(ShareActions.EXTRA_COPY);
        if (what == null) return;
        String label = intent.getStringExtra(ShareActions.EXTRA_LABEL);
        try {
            ClipboardManager clipboard =
                    (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText(label == null ? "Text" : label, what));
            Logger.printInfo(() -> "share: copied the " + label);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "share: could not copy: " + ex);
        }
    }
}
