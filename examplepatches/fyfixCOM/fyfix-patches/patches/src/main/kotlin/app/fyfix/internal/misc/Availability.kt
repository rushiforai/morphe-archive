/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Vendored from hxreborn/morphe-patches (GPL-3.0-only), file
 * patches/src/main/kotlin/app/morphe/patches/shared/misc/Availability.kt.
 */
package app.fyfix.internal.misc

import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.AvailabilityResolver
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability

internal val requireArm64 = AvailabilityResolver { _, architecture ->
    if (architecture == ApkArchitecture.UNIVERSAL || architecture == ApkArchitecture.ARM64_V8A) {
        PatchAvailability.ENABLED
    } else {
        PatchAvailability.UNAVAILABLE
    }
}

/**
 * Available for arm64-v8a packages patched with a standard (non root-mount) installer.
 *
 * The Ijiami packer hook ships arm64-v8a native libraries only, and mounting the patched
 * package over the installed one is not supported by the packer hook.
 */
internal val requireArm64StandardInstall = AvailabilityResolver { installer, architecture ->
    if (installer == InstallerType.MOUNT) {
        PatchAvailability.UNAVAILABLE
    } else {
        requireArm64.resolve(installer, architecture)
    }
}
