package com.laurencedawson.reddit_sync.ui.preferences.defaults;

import android.content.Context;
import android.util.AttributeSet;

import androidx.preference.Preference;

/**
 * The plain row of Sync's settings, which draws itself in the app's own style. A row of ours is
 * one of these so that it is drawn the same way, and adds only what it puts inside.
 *
 * <p>Compile only, and named as the app names it.
 */
public class SyncPreference extends Preference {
    public SyncPreference(Context context, AttributeSet attributes) {
        super(context, attributes);
        throw new UnsupportedOperationException("Stub");
    }

    /** onBindViewHolder: called as the row is drawn. */
    public void S(androidx.preference.h holder) {
        throw new UnsupportedOperationException("Stub");
    }
}
