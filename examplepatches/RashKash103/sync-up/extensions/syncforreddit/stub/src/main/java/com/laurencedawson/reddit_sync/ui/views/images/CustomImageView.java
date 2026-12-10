package com.laurencedawson.reddit_sync.ui.views.images;

import android.content.Context;
import android.util.AttributeSet;

import android.widget.ImageView;

/**
 * Sync's own image view, which fetches what it is given through the app's own pipeline.
 *
 * <p>Compile only, declaring the two members this bundle reaches and nothing else. Both are
 * `public` on the app's class, which is what lets an injected call reach them at all.
 *
 * <p>Declared as an {@link ImageView} rather than as the `AppCompatImageView` the app's own
 * class extends: it is one either way, nothing here reaches a member of appcompat's, and the
 * stub project carries no appcompat to extend.
 *
 * <p>Why it is worth reaching rather than drawing into: it goes through Glide on the client
 * Sync registers, so a picture asked for this way is fetched with the instance's password and
 * client certificate, is cached on disk like every other, and is cancelled when the row it
 * belongs to is recycled. A bitmap set by hand is none of those things.
 */
public class CustomImageView extends ImageView {
    public CustomImageView(Context context) {
        super(context);
    }

    public CustomImageView(Context context, AttributeSet attributes) {
        super(context, attributes);
    }

    /** Takes back whatever was being fetched, and clears what is drawn. */
    public void f() {
        throw new UnsupportedOperationException("Stub");
    }

    /** Fetches this address and draws it here. */
    public void o(String address) {
        throw new UnsupportedOperationException("Stub");
    }
}
