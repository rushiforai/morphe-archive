/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.shared

import app.morphe.patcher.PackageMetadata
import app.morphe.patches.shared.compat.AppCompatibilities

/**
 * The builds a patch must apply to in full, where a required part it can't find stops the patch
 * rather than being left out silently. Derived from [AppCompatibilities.pineDrama] so retargets
 * keep strict enforcement in sync automatically.
 */
internal fun declaredVersions(): Set<String> = AppCompatibilities.pineDrama()
    .flatMap { it.targets }
    .mapNotNull { it.version?.let { version -> "PineDrama $version" } }
    .toSet()

/** Whether a bare version name (e.g. `"48.3.3"`) is a declared PineDrama build. */
internal fun isDeclaredBuildVersion(versionName: String): Boolean =
    "PineDrama $versionName" in declaredVersions()

/** What a patch's declared-build checks and notes call this build. */
internal val PackageMetadata.buildName: String
    get() = "PineDrama $versionName"
