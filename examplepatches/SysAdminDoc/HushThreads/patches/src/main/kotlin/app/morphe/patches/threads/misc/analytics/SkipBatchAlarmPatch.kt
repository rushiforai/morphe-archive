/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 * Original implementation for discussion #46.
 */
package app.morphe.patches.threads.misc.analytics

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.misc.settings.settingsPatch
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.util.findMutableMethodOf
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method

@Suppress("unused")
val skipBatchAlarmPatch = patch(
    name = "Skip analytics batch alarm",
    description = "Skip new analytics batch alarms while Disable analytics is on. Existing alarms may still run. " +
        "This experimental patch isn't selected by default.",
    default = false,
) {
    category("Privacy")
    dependsOn(settingsPatch, threadsExtensionPatch, disableAnalyticsPatch)
    compatibleWith(*AppCompatibilities.threads())
    execute {
        requireStatusMethod("skipBatchAlarm")
        val guard = classDefBy(BatchAlarmSite.HELPER).methods.singleOrNull {
            it.name == BatchAlarmSite.NAME && it.returnType == "Z" &&
                it.parameterTypes.map { type -> type.toString() } == listOf("Z") &&
                AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags)
        }
        if (guard == null) throw PatchException("The analytics alarm guard is missing.")
        val matches = mutableListOf<Pair<Method, BatchAlarmSite.Site>>()
        classDefForEach { owner ->
            for (method in owner.methods) {
                val site = BatchAlarmSite.locate(method) ?: continue
                matches += method to site
            }
        }
        val (method, site) = matches.singleOrNull()
            ?: throw PatchException("Expected exactly one analytics batch alarm, found " + matches.size)
        val factory = classDefBy(site.factory.substringBefore("->")).methods.singleOrNull {
            it.toString() == site.factory && BatchAlarmSite.broadcasts(it)
        }
        if (factory == null) throw PatchException("No verified broadcast factory for the batch alarm.")
        val target = mutableClassDefBy(method.definingClass).findMutableMethodOf(method)
        if (BatchAlarmSite.locate(target) != site) throw PatchException("The alarm branch changed.")
        BatchAlarmSite.insert(target.implementation ?: throw PatchException("Missing code"), site)
        enableStatus("skipBatchAlarm")
    }
}
