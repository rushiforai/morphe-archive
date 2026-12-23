/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.misc;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushgram.extension.instagram.settings.FamilyNames;
import app.hushgram.extension.shared.diagnostics.HookStatus;

/**
 * Whether a bottom sheet shows comments (Muthu build), which {@link GlassScreens} then leaves alone with Fully clear
 * sheets on. Search comments and Pure black dark mode both hand on each comments screen's root as it's made. A build
 * with neither, or a comments screen neither knows, is told by the box a comment is typed in.
 */
public final class CommentsShown {
    static final String COUNT_LEFT = "comments sheets kept as Instagram has them";
    /** The row holding the comment box, and the newer box drawn with Compose. */
    static final String[] BOXES = {"comment_composer_parent_updated", "comment_composer_compose_view"};

    private static final Map<View, Boolean> ROOTS = Collections.synchronizedMap(new WeakHashMap<>());
    private static boolean counted;

    private CommentsShown() {
    }

    /** A comments screen's root [view] was made. */
    public static void made(@Nullable Object view) {
        if (view instanceof View) ROOTS.put((View) view, Boolean.TRUE);
    }

    /** Whether one of [sheets]' shown sheets has comments in it now. */
    static boolean in(ViewGroup sheets) {
        boolean found = known(sheets) || boxed(sheets);
        if (found && !counted) HookStatus.counted(FamilyNames.GLASS_TAB_BAR, COUNT_LEFT);
        counted = found;
        return found;
    }

    private static boolean known(ViewGroup sheets) {
        for (View root : new ArrayList<>(ROOTS.keySet())) {
            View at = root;
            while (at != null && at != sheets && at.getVisibility() == View.VISIBLE) {
                ViewParent up = at.getParent();
                at = up instanceof View ? (View) up : null;
            }
            if (at == sheets) return true;
        }
        return false;
    }

    private static boolean boxed(ViewGroup sheets) {
        for (String name : BOXES) {
            for (View box : GlassScreens.named(sheets, name)) if (box.isShown()) return true;
        }
        return false;
    }

    static void resetForTests() {
        ROOTS.clear();
        counted = false;
    }
}
