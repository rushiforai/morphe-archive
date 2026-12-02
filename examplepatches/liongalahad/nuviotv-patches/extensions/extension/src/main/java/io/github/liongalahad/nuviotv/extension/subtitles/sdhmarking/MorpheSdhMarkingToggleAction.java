package io.github.liongalahad.nuviotv.extension.subtitles.sdhmarking;

import io.github.liongalahad.nuviotv.extension.settings.MorpheSettingsRefresh;

import kotlin.Unit;
import kotlin.jvm.functions.Function0;

/** Native Compose action for the independent SDH title-marking switch. */
public final class MorpheSdhMarkingToggleAction implements Function0<Unit> {
    private MorpheSdhMarkingToggleAction() {}

    public static Function0<Unit> create() { return new MorpheSdhMarkingToggleAction(); }

    @Override public Unit invoke() {
        SdhMarkingSettings.toggleSdhMarkingEnabled();
        MorpheSettingsRefresh.refreshSettingsPane();
        return Unit.INSTANCE;
    }
}
