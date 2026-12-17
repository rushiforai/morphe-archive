/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.view.Window;
import android.view.WindowManager;
import java.util.WeakHashMap;

/** Chỉ hoàn tác cờ do Aurora đặt. Khóa ứng dụng và chế độ riêng tư có vòng đời riêng. */
public final class AuroraWindowPrivacy {
    private static final int SECURE = WindowManager.LayoutParams.FLAG_SECURE;
    private static final int PRIVACY = 1, LOCK = 2, HOST = 4;
    private static final WeakHashMap<Window, Integer> owners = new WeakHashMap<>();

    private AuroraWindowPrivacy() {}

    public static void privacy(Window window, boolean active) {
        update(window, PRIVACY, active);
    }

    public static void lock(Window window, boolean active) {
        update(window, LOCK, active);
    }

    private static synchronized void update(Window window, int owner, boolean active) {
        if (window == null) return;
        Integer previous = owners.get(window);
        if (previous == null && !active) return;
        boolean secure = (window.getAttributes().flags & SECURE) != 0;
        int state = previous == null ? (secure ? HOST : 0) : previous;
        state = active ? state | owner : state & ~owner;
        if ((state & (LOCK | PRIVACY)) != 0) {
            if (!secure) window.addFlags(SECURE);
            owners.put(window, state);
        } else {
            if ((state & HOST) == 0 && secure) window.clearFlags(SECURE);
            owners.remove(window);
        }
    }
}
