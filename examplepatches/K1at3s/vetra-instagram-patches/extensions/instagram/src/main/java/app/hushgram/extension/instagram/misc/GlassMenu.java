/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.instagram.misc;

import android.view.View;
import android.widget.PopupMenu;

import androidx.annotation.Nullable;

/** HushGram can draw a popup as glass. Here it's Android's own. */
public final class GlassMenu {
    private GlassMenu() {
    }

    public static boolean wanted() {
        return false;
    }

    public static void pop(PopupMenu popup, View anchor) {
        popup.show();
    }

    /** Answers whether the popup is a glass one. */
    public static boolean show(PopupMenu popup, View anchor, boolean glass, String family) {
        popup.show();
        return false;
    }

    public static void onClose(PopupMenu popup, @Nullable PopupMenu.OnDismissListener closed) {
        popup.setOnDismissListener(closed);
    }

    public static void dismiss(@Nullable PopupMenu popup) {
        if (popup != null) popup.dismiss();
    }
}
