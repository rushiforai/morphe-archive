/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3942
 * https://github.com/MorpheApp/morphe-patches/pull/5697
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-12-11: shared by the comments search and the unwatched videos toggle, and
 * a hook that is not found only turns these features off, it does not fail the patch that depends on it.
 */

package app.morphe.patches.youtube.utils.sectionlist

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.misc.bridge.addBridge
import app.morphe.patches.youtube.utils.extension.Constants.SHARED_PATH
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.playservice.is_20_05_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.util.Utils.printWarn

private const val EXTENSION_CLASS = "$SHARED_PATH/SectionList;"
private const val ACCESS_INTERFACE = $$"$$SHARED_PATH/SectionList$Access;"

/**
 * If the controllers of the section lists are hooked, which the features that reload and refresh
 * the lists depend on. Set when the patch is executed.
 */
internal var isSectionListHooked = false
    private set

val sectionListHookPatch = bytecodePatch(
    description = "sectionListHookPatch"
) {
    dependsOn(
        sharedExtensionPatch,
        versionCheckPatch,
    )

    execute {
        isSectionListHooked = false

        val refresh = SectionListRefreshFingerprint.matchOrNull()
        val constructor = (if (is_20_05_or_greater) SectionListControllerConstructorFingerprint
        else SectionListLegacyConstructorFingerprint).matchOrNull()
        val getListViewMethod = if (is_20_05_or_greater) null else SectionListViewFingerprint.matchOrNull()

        if (refresh == null || constructor == null || (!is_20_05_or_greater && getListViewMethod == null)) {
            printWarn(
                "Section lists were not found. The unwatched videos toolbar toggle and chip, " +
                        "and the comments search, are not available."
            )
            return@execute
        }

        val refreshMethod = refresh.method
        val refreshMatches = refresh.instructionMatches
        val reloadContinuationType = refreshMatches.first().fieldReference
        val hasContinuationMethod = refreshMatches[1].getMethodCalled()
        val reloadMethod = refreshMatches.last().getMethodCalled()
        val getListView = if (is_20_05_or_greater) {
            val field = constructor.instructionMatches.first().fieldReference
            "iget-object v0, p0, $field"
        } else {
            """
                invoke-virtual { p0 }, ${getListViewMethod!!.method}
                move-result-object v0
            """
        }

        mutableClassDefBy(constructor.method.definingClass).apply {
            interfaces.add(ACCESS_INTERFACE)
            addBridge(
                "patch_getListView", listOf(), "Landroid/view/View;", 2,
                """
                    $getListView
                    return-object v0
                """
            )
            // The comments are reloaded after a search, as when the sort order is changed.
            addBridge(
                "patch_reload", listOf(), "Z", 2,
                """
                    sget-object v0, $reloadContinuationType
                    invoke-virtual { p0, v0 }, $hasContinuationMethod
                    move-result v0
                    if-eqz v0, :no_reload_continuation
                    invoke-virtual { p0 }, $reloadMethod
                    :no_reload_continuation
                    return v0
                """
            )
            addBridge(
                "patch_refresh", listOf(), "V", 1,
                """
                    invoke-virtual { p0 }, ${refreshMethod.definingClass}->${refreshMethod.name}()V
                    return-void
                """
            )
        }

        constructor.method.addInstruction(
            constructor.instructionMatches.last().index,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onCreated($ACCESS_INTERFACE)V"
        )

        isSectionListHooked = true
    }
}
