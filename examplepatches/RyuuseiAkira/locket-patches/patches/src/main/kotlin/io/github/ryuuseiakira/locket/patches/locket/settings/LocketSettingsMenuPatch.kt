// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/settings/LocketSettingsMenuPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget in-app Settings UI & single-pass bundle flush

package io.github.ryuuseiakira.locket.patches.locket.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_SETTINGS
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_BRIDGE_DISPATCHER_CLASS
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_PATCHES_ENTRY_CLASS
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_PATCHES_RUNTIME_CLASS
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_PATCHES_SETTINGS_CLASS
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_RESULT_ACTIVITY_NAME
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_SHORTCUTS_MANAGER_CLASS
import io.github.ryuuseiakira.locket.patches.shared.LocketBundleSession
import io.github.ryuuseiakira.locket.patches.shared.MAIN_ACTIVITY_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.VOLUME_BUTTON_MODULE_CLASS
import io.github.ryuuseiakira.locket.patches.shared.ensureActivity
import io.github.ryuuseiakira.locket.patches.shared.ensureMainActivityTouchHooked
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hookBeforeAllReturns
import io.github.ryuuseiakira.locket.patches.shared.indexAfterSuperCall
import io.github.ryuuseiakira.locket.patches.shared.localRegisterCount
import io.github.ryuuseiakira.locket.patches.shared.mainActivityOnCreateFingerprint
import io.github.ryuuseiakira.locket.patches.shared.mainActivityOnNewIntentFingerprint
import io.github.ryuuseiakira.locket.patches.shared.mainActivityOnResumeFingerprint
import io.github.ryuuseiakira.locket.patches.shared.mainApplicationOnCreateFingerprint
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations
import io.github.ryuuseiakira.locket.patches.shared.rnfbConfigGetConstantsFingerprint
import io.github.ryuuseiakira.locket.patches.shared.smaliRegisterName

/**
 * Adds an "Akira Patches" entry to Locket's Support settings sheet (`AccountManagementSheet`)
 * that opens a native Android settings dialog to toggle runtime patches without repatching, and
 * flushes all queued Hermes bundle mutations in one pass during `finalize`.
 *
 * Attachment: `MainApplication.onCreate`, `MainActivity.onResume` / `onNewIntent`,
 * `ReactNativeFirebaseConfigModule.getConstants()`, and `AccountManagementSheet` in HBC v96.
 * Mechanism: Exposes the Support beta section, injects a sibling `"Akira Patches"` cell calling
 * `Linking.openURL("com.locket.locket://x/extras")`, intercepts that URI natively before React
 * Native handles it, publishes live toggle flags into `RNFBConfigModule` constants, and applies
 * all dependent patches' queued Hermes mutations in a single `finalize` bundle write.
 * Constraint: Base dependency of all toggleable patches; requires `spoofSignaturePatch`.
 */
@Suppress("unused")
val locketSettingsMenuPatch = patch(
    name = "Settings menu",
    description = "Adds a Locket-styled 'Akira Patches' bottom sheet inside Locket's Support settings to toggle patches live or on restart, plus a master Pause all patches switch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SETTINGS)

    dependsOn(spoofSignaturePatch)

    extendWith("extensions/extension.mpe")

    val defaultLogMode by stringOption(
        key = "defaultLogMode",
        default = "standard",
        values = mapOf(
            "Off (No bug logs or crash recording)" to "off",
            "Standard (Default)" to "standard",
            "Detailed (Verbose hook, bridge & video traces)" to "detailed",
        ),
        title = "Default diagnostic logging mode",
        description = "Initial logging level on first launch (can also be changed live anytime in Akira Patches settings).",
        required = true,
    ) { value -> value in setOf("off", "standard", "detailed") }

    execute {
        LocketBundleSession.reset()

        val logMode = defaultLogMode ?: "standard"
        if (logMode !in setOf("off", "standard", "detailed")) {
            throw PatchException("defaultLogMode must be one of off, standard, detailed (got '$logMode').")
        }

        val onCreateMethod = mainApplicationOnCreateFingerprint.method
        if (onCreateMethod.localRegisterCount() < 1) {
            throw PatchException("MainApplication.onCreate has no spare local register for setDefaultLogMode.")
        }
        onCreateMethod.addInstructions(
            onCreateMethod.indexAfterSuperCall("onCreate"),
            """
                const-string v0, "$logMode"
                invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->setDefaultLogMode(Ljava/lang/String;)V
                invoke-static/range {p0 .. p0}, $LOCKET_PATCHES_SETTINGS_CLASS->init(Landroid/content/Context;)V
            """.trimIndent(),
        )

        // Built-in LocketLifecycle window privacy & awake toggles (bundled in extension.mpe).
        markFeatureAppliedInMainApplication(PatchFeatureId.KEEP_SCREEN_AWAKE)
        markFeatureAppliedInMainApplication(PatchFeatureId.RECENTS_PRIVACY_SHIELD)

        val onCreateActivityMethod = mainActivityOnCreateFingerprint.method
        onCreateActivityMethod.addInstructions(
            onCreateActivityMethod.indexAfterSuperCall("onCreate"),
            "invoke-static/range {p0 .. p1}, $LOCKET_PATCHES_SETTINGS_CLASS->recordLaunchIntent(Landroid/app/Activity;Landroid/os/Bundle;)V",
        )

        val onResumeMethod = mainActivityOnResumeFingerprint.method
        onResumeMethod.addInstructions(
            onResumeMethod.indexAfterSuperCall("onResume"),
            "invoke-static/range {p0 .. p0}, $LOCKET_PATCHES_ENTRY_CLASS->install(Landroid/app/Activity;)V",
        )

        mainActivityOnNewIntentFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p1}, $LOCKET_PATCHES_ENTRY_CLASS->handleIntent(Landroid/app/Activity;Landroid/content/Intent;)V
                invoke-static/range {p0 .. p1}, $LOCKET_SHORTCUTS_MANAGER_CLASS->handleLaunchIntent(Landroid/app/Activity;Landroid/content/Intent;)V
            """.trimIndent(),
        )

        val getConstantsMethod = rnfbConfigGetConstantsFingerprint.method
        getConstantsMethod.hookBeforeAllReturns(Opcode.RETURN_OBJECT) { _, retInsn ->
            val returnReg = (retInsn as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Unable to inspect return register in ReactNativeFirebaseConfigModule.getConstants().")
            val regName = getConstantsMethod.smaliRegisterName(returnReg)
            "invoke-static/range {$regName .. $regName}, $LOCKET_PATCHES_RUNTIME_CLASS->addConfigConstants(Ljava/util/Map;)V"
        }

        // Tagged JS->Native bridge over VolumeButtonModule (0 local registers required on both methods).
        val volumeModuleClass = mutableClassDefBy(VOLUME_BUTTON_MODULE_CLASS)
        val addListenerMethod = volumeModuleClass.methods.firstOrNull { method ->
            method.name == "addListener" &&
                method.returnType == "V" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                method.implementation != null
        } ?: throw PatchException(
            "Could not locate addListener(String)V on $VOLUME_BUTTON_MODULE_CLASS.",
        )
        addListenerMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $LOCKET_BRIDGE_DISPATCHER_CLASS->onAddListener(Ljava/lang/Object;Ljava/lang/String;)V",
        )

        val consumeEventsMethod = volumeModuleClass.methods.firstOrNull { method ->
            method.name == "consumeEvents" &&
                method.returnType == "V" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == "Z" &&
                method.implementation != null
        } ?: throw PatchException(
            "Could not locate consumeEvents(Z)V on $VOLUME_BUTTON_MODULE_CLASS.",
        )
        consumeEventsMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $LOCKET_BRIDGE_DISPATCHER_CLASS->onConsumeEvents(Ljava/lang/Object;Z)V",
        )

        // Passive MainActivity.dispatchTouchEvent observer for avatar long-press + grid quick toggle.
        ensureMainActivityTouchHooked(mutableClassDefBy(MAIN_ACTIVITY_CLASS))

        // Register transparent proxy activity for SAF backup/restore & API 26-28 credential confirm.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml does not contain an <application> element.")
            application.ensureActivity(
                activityName = LOCKET_RESULT_ACTIVITY_NAME,
                attributes = mapOf(
                    "android:exported" to "false",
                    "android:excludeFromRecents" to "true",
                    "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                ),
            )
        }

        queueBundleMutations(
            "Settings menu",
            HermesMutation.RemoteConfigReturnConst(
                functionName = "betaFeaturesEnabled",
                getterMethodName = "getBoolean",
                configKey = "beta_features_enabled",
                returnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
            HermesMutation.InjectSettingsRowInAccountManagementSheet(
                rowTitle = "Akira Patches",
            ),
            HermesMutation.CommandChannel,
        )
    }

    finalize {
        try {
            LocketBundleSession.flush()
        } finally {
            LocketBundleSession.reset()
        }
    }
}
