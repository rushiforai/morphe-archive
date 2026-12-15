package com.laurencedawson.reddit_sync.ui.views.monet;

import android.content.Context;
import android.text.TextWatcher;
import android.view.View;
import android.widget.FrameLayout;

/**
 * The rounded search field at the top of Sync's searchable sheets. Compile only.
 */
public class MonetSearchBoxView extends FrameLayout {
    public MonetSearchBoxView(Context context) {
        super(context);
    }

    /** Listens to what is typed. */
    public void b(TextWatcher watcher) {
        throw new UnsupportedOperationException("Stub");
    }

    /** What the field's own more button does. */
    public void j(View.OnClickListener listener) {
        throw new UnsupportedOperationException("Stub");
    }

    /** The hint in the empty field. */
    public void l(String hint) {
        throw new UnsupportedOperationException("Stub");
    }
}
