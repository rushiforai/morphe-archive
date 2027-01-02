package dev.ytmruskippper.skipper;

import android.content.Context;
import android.preference.DialogPreference;
import android.util.AttributeSet;
import android.widget.Toast;

/** Clears the artist cache after asking. */
@SuppressWarnings("deprecation")
public final class ClearCachePreference extends DialogPreference {
    public ClearCachePreference(Context context, AttributeSet attributes) {
        super(context, attributes);
        setDialogTitle("Clear the artist cache?");
        setDialogMessage("All stored artists and the statistics are deleted. Artists are looked up again when they play, "
                + "and \"Prepare my playlists\" starts over if it is on.");
        setPositiveButtonText("Clear");
        setNegativeButtonText(android.R.string.cancel);
    }

    @Override
    protected void onDialogClosed(boolean clear) {
        super.onDialogClosed(clear);
        if (!clear) return;
        CachePrefill.clearCache();
        Toast.makeText(getContext(), "Artist cache cleared", Toast.LENGTH_SHORT).show();
    }
}
