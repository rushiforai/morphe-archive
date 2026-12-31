/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Local-only group role badge override for UI preview/customization.
 * Modes: 0 = original role, 1 = Group Owner (Trưởng nhóm), 2 = Group Admin (Phó nhóm).
 */
public final class FakeGroupRoleController {
    public static final int MODE_ORIGINAL = 0;
    public static final int MODE_OWNER = 1;
    public static final int MODE_ADMIN = 2;

    private FakeGroupRoleController() { }

    public static int getMode(Context context) {
        if (context == null) return MODE_ORIGINAL;
        int mode = ZaxorPrefs.integer(context, ZaxorPrefs.FAKE_GROUP_ROLE_MODE, MODE_ORIGINAL);
        return (mode >= MODE_ORIGINAL && mode <= MODE_ADMIN) ? mode : MODE_ORIGINAL;
    }

    public static boolean isRoleOverrideActive() {
        Context context = ZaloEnv.appContext(Patch.FAKE_GROUP_ROLE);
        return getMode(context) != MODE_ORIGINAL;
    }

    public static boolean filterIsAdmin(boolean original) {
        if (original) return true;
        Context context = ZaloEnv.appContext(Patch.FAKE_GROUP_ROLE);
        return getMode(context) != MODE_ORIGINAL;
    }

    public static boolean filterIsOwner(boolean original) {
        if (original) return true;
        Context context = ZaloEnv.appContext(Patch.FAKE_GROUP_ROLE);
        return getMode(context) == MODE_OWNER;
    }
}
