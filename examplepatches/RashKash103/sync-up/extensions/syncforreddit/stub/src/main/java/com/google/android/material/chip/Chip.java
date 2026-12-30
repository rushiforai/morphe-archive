package com.google.android.material.chip;

import android.content.Context;
import android.content.res.ColorStateList;
import android.widget.CheckBox;

/**
 * Material's chip, which Sync's own chips extend. Compile only, with the minifier's names for
 * the three members used, each of which hands its argument straight to the chip's drawing.
 */
public class Chip extends CheckBox {
    public Chip(Context context) {
        super(context);
    }

    /** The chip's background color. */
    public void N(ColorStateList color) {
        throw new UnsupportedOperationException("Stub");
    }

    /** The color of its outline. */
    public void S(ColorStateList color) {
        throw new UnsupportedOperationException("Stub");
    }

    /** How wide its outline is, in pixels. */
    public void T(float width) {
        throw new UnsupportedOperationException("Stub");
    }

    /** setChipIconResource. */
    public void Q(int icon) {
        throw new UnsupportedOperationException("Stub");
    }
}
