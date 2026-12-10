/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import android.view.View;

import java.lang.ref.WeakReference;
import java.util.LinkedHashMap;
import java.util.Map;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Which slide of a carousel pin its closeup shows, so a download from that closeup saves that slide
 * and not the cover. Pinterest's closeup carousel module tells it each time it moves to a slide: on
 * screen, after a swipe and after a tap on a thumbnail. Only while Download pins is on, and only in
 * memory. A closeup that's gone from the screen no longer counts.
 */
public final class CarouselSlides {
    private CarouselSlides() {}

    /** Plenty: one closeup is on screen at a time, and a few more wait behind it. */
    private static final int KEPT = 16;

    private static final class Shown {
        final WeakReference<View> module;
        final int index;

        Shown(View module, int index) {
            this.module = new WeakReference<>(module);
            this.index = index;
        }
    }

    /** By pin id, the closeup that last showed it and the slide it moved to, oldest first. */
    private static final Map<String, Shown> SHOWN = new LinkedHashMap<String, Shown>() {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Shown> eldest) {
            return size() > KEPT;
        }
    };

    /**
     * Called by the patch first thing in the closeup carousel module's slide change, with the module,
     * its pin and the slide it moves to, counted from 0 in the order the closeup shows them. Never
     * throws.
     */
    public static void shown(View module, Object pin, int index) {
        try {
            if (module == null || index < 0 || !PinDownloads.active()) return;
            String id = PinMedia.id(pin);
            if (id == null) return;
            synchronized (SHOWN) {
                SHOWN.remove(id);
                SHOWN.put(id, new Shown(module, index));
            }
            HookStatus.counted(FamilyNames.DOWNLOAD_PINS, "carousel slide shown");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DOWNLOAD_PINS, "carousel slide shown", failure);
        }
    }

    /** The slide a closeup of [pinId] shows now, counted from 0, or -1 when none is on screen. */
    static int index(String pinId) {
        if (pinId == null) return -1;
        Shown shown;
        synchronized (SHOWN) {
            shown = SHOWN.get(pinId);
        }
        if (shown == null) return -1;
        View module = shown.module.get();
        return module != null && module.isAttachedToWindow() ? shown.index : -1;
    }
}
