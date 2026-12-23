package app.morphe.extension.syncforreddit.ui.expressive;

import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;

import androidx.annotation.NonNull;

/**
 * A drawing inset from its bounds that says it has no padding. A background's padding becomes
 * its view's, so an inset that said so took a row's own padding away and shortened it, which
 * left a sheet measured for the taller rows floating above the bottom of the screen.
 */
final class Gap extends InsetDrawable {
    Gap(Drawable drawable, int left, int top, int right, int bottom) {
        super(drawable, left, top, right, bottom);
    }

    @Override
    public boolean getPadding(@NonNull Rect padding) {
        padding.set(0, 0, 0, 0);
        return false;
    }
}
