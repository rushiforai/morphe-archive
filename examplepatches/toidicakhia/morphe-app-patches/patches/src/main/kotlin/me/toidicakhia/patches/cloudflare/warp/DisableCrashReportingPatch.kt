package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData
import org.w3c.dom.Element

private const val PATCH = "Disable crash reporting"
private const val HANDLER_WRAPPER = "Lcom/cloudflare/app/domain/bugreporting/UncaughtExceptionHandlerWrapper;"
private const val ZENDESK_SERVICE = "Lcom/cloudflare/app/domain/bugreporting/zendesk/ZendeskService;"

@Suppress("unused")
val disableCrashReportingPatch = patch(
    name = PATCH,
    description = "Skips the Crashlytics block in the uncaught exception wrapper and no-ops the Zendesk support entry points.",
    default = true,
) {
    compatibleWith(WARP_COMPATIBILITY)
    dependsOn(warpAboutPatch)
    dependsOn(warpExtraPatch)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.addMetaData("firebase_crashlytics_collection_enabled", "false")
            manifest.addMetaData("firebase_sessions_enabled", "false")
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("$PATCH: AndroidManifest.xml has no application element")
            val children = (0 until application.childNodes.length)
                .mapNotNull { application.childNodes.item(it) as? Element }
            val startupProviders = setOf(
                "zendesk.support.SupportSdkStartupProvider",
                "zendesk.support.guide.GuideSdkStartupProvider",
            )
            for (child in children) {
                if (child.tagName == "provider" && child.getAttribute("android:name") in startupProviders) {
                    application.removeChild(child)
                }
            }
        }

        // Do not register Crashlytics, its native component, or Firebase Sessions with
        // FirebaseApp. The registrars create prefs/session directories and queue
        // telemetry even when collection is disabled by manifest metadata.
        val registrars = listOf(
            "Lcom/google/firebase/crashlytics/CrashlyticsRegistrar;",
            "Lcom/google/firebase/crashlytics/ndk/CrashlyticsNdkRegistrar;",
            "Lcom/google/firebase/sessions/FirebaseSessionsRegistrar;",
        )
        for (registrarType in registrars) {
            val registrar = mutableClassDefBy(registrarType)
            val getComponents = registrar.methods.firstOrNull {
                it.name == "getComponents" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/util/List;"
            } ?: throw PatchException("$PATCH: $registrarType.getComponents() not found")
            getComponents.addInstructions(
                0,
                """
                    invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
            )
        }

        // Do not start Crashpad's native signal handler / session files.
        val ndkClass = mutableClassDefBy("Lcom/google/firebase/crashlytics/ndk/FirebaseCrashlyticsNdk;")
        val ndkOpenSession = ndkClass.methods.firstOrNull {
            it.name == "c" && it.parameterTypes.size == 3 && it.returnType == "V"
        } ?: throw PatchException("$PATCH: FirebaseCrashlyticsNdk.c(session) not found")
        ndkOpenSession.addInstructions(0, "return-void")

        // Timber logs exceptions via FirebaseCrashlytics; skip only that block so
        // logging stays intact and the unregistered Crashlytics component is not requested.
        val timberClass = mutableClassDefBy("Lcom/cloudflare/app/helpers/CloudflareTimberTree;")
        val timberLog = timberClass.methods.firstOrNull {
            it.name == "h" && it.parameterTypes.size == 4 && it.returnType == "V"
        } ?: throw PatchException("$PATCH: CloudflareTimberTree.h not found")
        val crashlyticsCallIndex = timberLog.implementation!!.instructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                instruction.reference.toString().contains("Lcom/google/firebase/crashlytics/FirebaseCrashlytics;->getInstance()")
        }
        if (crashlyticsCallIndex < 0) {
            throw PatchException("$PATCH: CloudflareTimberTree crashlytics call not found")
        }
        timberLog.addInstructions(crashlyticsCallIndex, "return-void")

        val wrapperClass = mutableClassDefBy(HANDLER_WRAPPER)
        val handler = wrapperClass.methods.firstOrNull {
            it.name == "uncaughtException" &&
                it.returnType == "V" &&
                it.parameterTypes.size == 2
        } ?: throw PatchException("$PATCH: UncaughtExceptionHandlerWrapper.uncaughtException not found")

        // The delegate call starts at the original cond_69 label (field d).
        val instructions = handler.implementation!!.instructions
        val delegateIndex = instructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                instruction.reference.toString().contains("->d:Ljava/lang/Thread\$UncaughtExceptionHandler;")
        }
        if (delegateIndex < 0) {
            throw PatchException("$PATCH: delegate handler field load not found")
        }
        handler.addInstructions(
            0,
            "goto :cond_69",
            ExternalLabel("cond_69", delegateIndex),
        )

        val zendeskClass = mutableClassDefBy(ZENDESK_SERVICE)
        val entryPoints = zendeskClass.methods.filter { method ->
            method.returnType == "V" && (
                (method.name == "c" && method.parameterTypes.size == 1 &&
                    method.parameterTypes[0] == "Landroid/content/Context;") ||
                    (method.name == "b" && method.parameterTypes.size == 2 &&
                        method.parameterTypes[0] == "Landroid/content/Context;" &&
                        method.parameterTypes[1] == "Lzendesk/configurations/Configuration;")
                )
        }
        if (entryPoints.isEmpty()) {
            throw PatchException("$PATCH: ZendeskService entry points not found")
        }
        for (method in entryPoints) {
            method.addInstructions(0, "return-void")
        }

        // The Zendesk singleton writes shared preferences as soon as init() runs from
        // the constructor, even though the app entry points above are disabled.
        val zendeskCtor = zendeskClass.methods.firstOrNull {
            it.name == "<init>" && it.parameterTypes.size == 6
        } ?: throw PatchException("$PATCH: ZendeskService constructor not found")
        val ctorInstructions = zendeskCtor.implementation!!.instructions
        val zendeskInitIndex = ctorInstructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                instruction.reference.toString().contains("Lzendesk/core/Zendesk;->INSTANCE")
        }
        if (zendeskInitIndex < 0) {
            throw PatchException("$PATCH: ZendeskService init block not found")
        }
        zendeskCtor.addInstructions(zendeskInitIndex, "return-void")
    }
}
