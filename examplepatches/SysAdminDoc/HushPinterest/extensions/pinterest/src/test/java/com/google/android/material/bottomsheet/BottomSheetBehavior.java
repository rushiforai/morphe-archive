package com.google.android.material.bottomsheet;

/**
 * Stands in for the material library's bottom sheet behavior, which the extension finds by its
 * name: its peek height, and the one Pinterest's sheet controller keeps to put back.
 */
public class BottomSheetBehavior {
    public int peek;
    public int kept;

    public BottomSheetBehavior(int peek) {
        this.peek = peek;
        this.kept = peek;
    }
}
