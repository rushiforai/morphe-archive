/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.extension.pinedrama.navigation;

import android.view.View;

import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.pinedrama.settings.Settings;

/**
 * The unread badges on PineDrama's bottom tabs: a red count or a dot.
 *
 * <p>The tab icon view draws both, and every show or hide of either goes through its own setter
 * (the count through {@code setCountDotVisibility}, the dot through {@code setTabDotVisibility});
 * the callers that fetch the views themselves animate them and never write a visibility. So the
 * answer is taken in the setter: hidden, it is GONE whatever PineDrama asked for, and a repeated
 * native update cannot bring it back.
 */
public final class TabBadges {
    static final String FAMILY = "tab badges";

    private TabBadges() {
    }

    public static int countDotVisibility(int visibility) {
        HookStatus.bound(FAMILY, "count badge");
        return hide(visibility);
    }

    public static int tabDotVisibility(int visibility) {
        HookStatus.bound(FAMILY, "dot badge");
        return hide(visibility);
    }

    private static int hide(int visibility) {
        return Settings.HIDE_TAB_BADGES.get() ? View.GONE : visibility;
    }
}
