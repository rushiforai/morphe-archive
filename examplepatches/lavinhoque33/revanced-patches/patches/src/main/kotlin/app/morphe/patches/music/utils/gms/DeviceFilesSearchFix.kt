/*
 * Copyright (C) 2026 lavinhoque33
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4725
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-11-17.
 * Written by lavinhoque33, 2026-11-17.
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.music.utils.gms

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.util.Utils.printWarn

private const val EXTENSION_CLASS = "Lapp/morphe/extension/music/patches/DeviceFilesSearchPatch;"

/**
 * Device files search queries the Play Services app search index, which GmsCore does not have,
 * so it never finds anything. The media provider is searched instead, on the same executor.
 * The app still turns the returned content uris into the search results.
 */
internal fun BytecodePatchContext.searchDeviceFilesWithMediaProvider() {
    val search = DeviceFilesSearchFingerprint.matchOrNull()
    val submitMethod = FuturesSubmitFingerprint.matchOrNull()?.originalMethod
    if (search == null || submitMethod == null || (search.method.implementation?.registerCount ?: 0) < 5) {
        printWarn("Device files search: native search executor unavailable on ${packageMetadata.versionName}.")
        return
    }

    search.let {
        val executorField = it.instructionMatches[1].getFieldAccessed()
        val searchMethod = "$EXTENSION_CLASS->search(Ljava/lang/String;[Ljava/lang/String;)" +
                "Ljava/util/concurrent/Callable;"

        it.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p2 }, $searchMethod
                move-result-object v0
                move-object/from16 v1, p0
                iget-object v1, v1, $executorField
                check-cast v1, Ljava/util/concurrent/Executor;
                invoke-static { v0, v1 }, $submitMethod
                move-result-object v0
                return-object v0
            """
        )
    }
}
