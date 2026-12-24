/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the atvTools patches in hxreborn/morphe-patches (GPL-3.0-only),
 * re-resolved for 2.0.0 build 66.
 */

package dev.hyzor.patches.atvtools.signature

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

internal val disableSignatureCheckPatch = patch {
    execute {
        val versionCode = packageMetadata.versionCode
        val targets = AtvToolsSignatureCheckTarget.targetsByVersionCode[versionCode]
            ?: throw PatchException(
                "atvTools ${packageMetadata.versionName} build $versionCode is not supported, supported builds: " +
                    AtvToolsSignatureCheckTarget.targetsByVersionCode.keys.joinToString(),
            )

        val present = targets
            .map { it to resourceFile(it.libraryPath, true) }
            .filter { (_, library) -> library.exists() }

        if (present.isEmpty()) {
            throw PatchException(
                "no atvTools native library found: expected one of " +
                    targets.joinToString { it.libraryPath },
            )
        }

        present.forEach { (target, library) ->
            val bytes = library.readBytes()
            target.applyTo(bytes)
            library.writeBytes(bytes)
        }
    }
}
