/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.hushthreads.buildlogic;

import org.gradle.api.Plugin;
import org.gradle.api.initialization.Settings;

/**
 * Applied in settings.gradle.kts only for what it carries: the classes of this package, which then
 * reach the settings script and every project's build script. It changes nothing by being applied.
 */
public class BuildLogicPlugin implements Plugin<Settings> {
    @Override
    public void apply(Settings settings) {
    }
}
