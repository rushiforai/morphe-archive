/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/filemanager/shared/FileManagerHookEngine.kt

package app.zaxor.patches.filemanager.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.filemanager.shared.FileManagerConstants.HOOKS_CLASS
import app.zaxor.patches.shared.injectSafeFeatureMarker

private fun BytecodePatchContext.resolveFileManagerAppClassType(): String? {
    val known = listOf(
        "Lcom/alphainventor/filemanager/FileManagerApplication;",
        "Lcom/alphainventor/filemanager/App;",
        "Lcom/alphainventor/filemanager/MainApplication;",
    )
    for (cand in known) {
        if (mutableClassDefByOrNull(cand) != null) return cand
    }
    val appSupers = setOf(
        "Landroid/app/Application;",
        "Landroidx/multidex/MultiDexApplication;",
    )
    var found: String? = null
    classDefForEach { cls ->
        if (found == null && cls.type.startsWith("Lcom/alphainventor/filemanager/") && cls.superclass in appSupers) {
            found = cls.type
        }
    }
    if (found == null) {
        classDefForEach { cls ->
            if (found == null && cls.type.startsWith("Lcom/alphainventor/filemanager/")
                && cls.methods.any { it.name == "onCreate" && it.returnType == "V" && it.implementation != null }
            ) {
                found = cls.type
            }
        }
    }
    return found
}

internal fun BytecodePatchContext.ensureFileManagerAppCreateHook() {
    val appType = resolveFileManagerAppClassType() ?: return
    val appCls = mutableClassDefByOrNull(appType) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    if (onCreate.implementation!!.instructions.any { it.toString().contains("FileManagerHooks;->onApplicationCreate") }) {
        return
    }
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.markFileManagerFeatureApplied(featureId: String) {
    val appType = resolveFileManagerAppClassType() ?: return
    injectSafeFeatureMarker(appType, HOOKS_CLASS, "markFeatureApplied", featureId)
}
