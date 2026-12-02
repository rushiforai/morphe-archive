package io.github.liongalahad.nuviotv.extension.settings;

import kotlin.jvm.functions.Function0;

public final class MorpheSettingsRefresh {
    private static volatile Function0<?> refreshAction;
    private MorpheSettingsRefresh() {}

    static void captureRefreshAction(Function0<?> action) {
        refreshAction = action;
    }

    public static void refreshSettingsPane() {
        Function0<?> action = refreshAction;
        if (action != null) action.invoke();
    }
}
