/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.reddit.AppCompatibility
import app.morphe.patches.reddit.misc.extension.redditExtensionPatch
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

internal const val FRONTPAGE_APPLICATION = "Lcom/reddit/frontpage/FrontpageApplication;"
internal const val CRASH_LOG_HELPER = "Lapp/morphe/extension/reddit/CrashLogHelper;"

internal fun resolveApplicationOnCreate(classes: Collection<ClassDef>): Method {
    val appClass = classes.firstOrNull { it.type == FRONTPAGE_APPLICATION }
        ?: throw PatchException("Missing FrontpageApplication class: $FRONTPAGE_APPLICATION")
    return appClass.methods.singleOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: throw PatchException("Expected unique onCreate()V in $FRONTPAGE_APPLICATION")
}

@Suppress("unused")
val crashLogPatch = patch(
    name = "Log exceptions",
    description = "Saves crashes and errors on the device so you can read them in redditpatch settings.",
    default = true,
) {
    category("App")
    compatibleWith(AppCompatibility.Reddit)
    dependsOn(redditExtensionPatch)

    execute {
        val appClass = mutableClassDefBy(FRONTPAGE_APPLICATION)
        val onCreate = appClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("Could not find onCreate()V in $FRONTPAGE_APPLICATION")

        onCreate.addInstructions(
            0,
            """
                invoke-static { p0 }, $CRASH_LOG_HELPER->install(Landroid/content/Context;)V
            """.trimIndent(),
        )
    }
}
