package app.crimera.patches.newx.misc.crashlogs

import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.misc.extension.newXInitHook
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private const val CRASH_HANDLER_DESCRIPTOR = "$EXTENSION_PACKAGE/misc/NewXCrashHandler;"

internal val newXCrashLogsResourcePatch =
    patch(
        description = "Adds NewX crash log receivers to the Android manifest.",
    ) {
        finalize {
            resourceXml("AndroidManifest.xml").use { manifest ->
                val application = manifest.elements("application").first()

                listOf(
                    "app.morphe.extension.newx.misc.NewXCrashCopyReceiver",
                ).forEach { receiverName ->
                    application.appendChild("receiver") {
                        setAttribute("android:name", receiverName)
                        setAttribute("android:exported", "false")
                    }
                }
            }
        }
    }

@Suppress("unused")
val newXCrashLogsPatch =
    patch(
        name = "NewX: Crash logs",
        description = "Saves crash logs and shows a notification with share and copy actions.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXExtensionPatch, newXCrashLogsResourcePatch)

        execute {
            val applicationOnCreate = newXInitHook.fingerprint.method
            // X 12.48.1 calls super.onCreate() in three branches, the first for isolated processes
            // only. The method entry runs in every process.
            applicationOnCreate.insertHook(0, relocateBranchTargets = false) {
                invokeStatic(
                    methodReference("$CRASH_HANDLER_DESCRIPTOR->install(Landroid/content/Context;)V"),
                    applicationOnCreate.p0Register,
                )
            }
        }
    }
