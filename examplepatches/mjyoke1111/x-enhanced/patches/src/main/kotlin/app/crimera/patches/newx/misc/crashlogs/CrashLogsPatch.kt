package app.crimera.patches.newx.misc.crashlogs

import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.misc.mount.newXMountComponentProxyPatch
import app.morphe.patches.all.misc.extension.SHARED_UTILS_EXTENSION_CLASS
import app.crimera.patches.newx.misc.postoptions.newXPostOption
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.Groups
import app.crimera.patches.settings.action
import app.crimera.patches.settings.group
import app.crimera.patches.newx.settings.newXSettings
import app.crimera.patches.settings.settingStrings
import app.crimera.patches.settings.toggle
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.patch.resourceXml

private const val CRASH_HANDLER_DESCRIPTOR = "$EXTENSION_PACKAGE/misc/NewXCrashHandler;"
private const val CRASH_SETTINGS_ACTION_DESCRIPTOR = "$EXTENSION_PACKAGE/settings/NewXCrashSettingsAction;"
private const val BUG_REPORT_EXPORTER_DESCRIPTOR = "$EXTENSION_PACKAGE/misc/BugReportExporter;"
private const val CRASH_POST_OPTION_HANDLER_DESCRIPTOR = "$EXTENSION_PACKAGE/misc/NewXCrashPostOptionHandler;"
private const val CRASH_APP_ACTION = "AppealWarning"

private val newXCrashLogsResourcePatch =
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
        dependsOn(newXExtensionPatch, newXCrashLogsResourcePatch, newXMountComponentProxyPatch)

        newXSettings {
            category(Categories.ADVANCED) {
                group(Groups.DEBUG_TOOLS) {
                    action(
                        id = "newx.advanced.debug_tools.crash_app",
                        strings = settingStrings("piko_newx_crash_app"),
                        order = 250,
                        handlerClassDescriptor = CRASH_SETTINGS_ACTION_DESCRIPTOR,
                    )
                    action(
                        id = "newx.advanced.export_bug_report",
                        strings = settingStrings("piko_newx_export_bug_report"),
                        order = 255,
                        handlerClassDescriptor = BUG_REPORT_EXPORTER_DESCRIPTOR,
                    )
                    toggle(
                        id = "newx.advanced.debug_tools.crash_post_option",
                        strings = settingStrings("piko_newx_crash_post_option"),
                        order = 300,
                        defaultValue = false,
                    )
                }
            }
        }
        newXPostOption(
            handlerDescriptor = CRASH_POST_OPTION_HANDLER_DESCRIPTOR,
            actionName = CRASH_APP_ACTION,
            iconResourceName = "ic_vector_bug_stroke",
            order = 280,
        )

        execute {
            installNewXCrashHandler(mutableClassDefBy(SHARED_UTILS_EXTENSION_CLASS).methods)
        }
    }

internal fun installNewXCrashHandler(methods: Iterable<MutableMethod>) {
    // Shared extension finalize prepends setContext ahead of every feature execute hook.
    // Install at its entry, before shared logging/settings initialization. This still cannot
    // capture verification or class-initialization failures that occur before method entry.
    requireExactlyOne(
        "Shared Utils.setContext",
        methods.filter {
            it.definingClass == SHARED_UTILS_EXTENSION_CLASS &&
                it.name == "setContext" &&
                it.parameterTypes == listOf("Landroid/content/Context;") &&
                it.returnType == "V" && AccessFlags.STATIC.isSet(it.accessFlags)
        },
    ).apply {
        insertHook(index = 0, relocateBranchTargets = false) {
            invokeStatic(
                methodReference("$CRASH_HANDLER_DESCRIPTOR->install(Landroid/content/Context;)V"),
                p0Register,
            )
        }
    }
}
