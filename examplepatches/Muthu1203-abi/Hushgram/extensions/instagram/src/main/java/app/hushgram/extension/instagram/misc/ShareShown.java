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

/**
 * Whether a bottom sheet is the share sheet (Muthu build), the only one Fully clear sheets clears. Every other one,
 * such as a reel's menu with Download and Remix, has words this can't turn white, so clearing it hid them. The share
 * sheet patch hands on the sheet's list of people and search bar as it's made; a build without it goes by their ids.
 */
public final class ShareShown {
    static final String[] PARTS = {"direct_private_share_container_view", "direct_private_share_recipients_recycler_view"};

    private static final Map<View, Boolean> MADE = Collections.synchronizedMap(new WeakHashMap<>());

    private ShareShown() {
    }

    /** The share sheet made [part], its search bar or its list of people. */
    public static void made(@Nullable View part) {
        if (part != null) MADE.put(part, Boolean.TRUE);
    }

    /** Whether one of [sheets]' shown sheets is the share sheet now. */
    static boolean in(ViewGroup sheets) {
        for (View part : new ArrayList<>(MADE.keySet())) if (shownIn(sheets, part)) return true;
        for (String name : PARTS) if (!GlassScreens.named(sheets, name).isEmpty()) return true;
        return false;
    }

    /**
     * Whether everything around [part] up to [sheets] shows. The part itself may not: HushGram can hide the search bar
     * or the people, and the sheet is still the share sheet.
     */
    private static boolean shownIn(ViewGroup sheets, View part) {
        ViewParent at = part.getParent();
        while (at instanceof View && at != sheets && ((View) at).getVisibility() == View.VISIBLE) at = at.getParent();
        return at == sheets;
    }

    static void resetForTests() {
        MADE.clear();
    }
}
