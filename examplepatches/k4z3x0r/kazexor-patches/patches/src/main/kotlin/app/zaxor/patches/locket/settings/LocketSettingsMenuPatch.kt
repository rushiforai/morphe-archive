/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/settings/LocketSettingsMenuPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget in-app Settings UI & single-pass bundle flush

package app.zaxor.patches.locket.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.shared.isParamIntact
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SETTINGS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_BRIDGE_DISPATCHER_CLASS
import app.zaxor.patches.locket.shared.LOCKET_PATCHES_ENTRY_CLASS
import app.zaxor.patches.locket.shared.LOCKET_PATCHES_RUNTIME_CLASS
import app.zaxor.patches.locket.shared.LOCKET_PATCHES_SETTINGS_CLASS
import app.zaxor.patches.locket.shared.LOCKET_RESULT_ACTIVITY_NAME
import app.zaxor.patches.locket.shared.LocketBundleSession
import app.zaxor.patches.locket.shared.RN_INTENT_MODULE_CLASS
import app.zaxor.patches.locket.shared.VOLUME_BUTTON_MODULE_CLASS
import app.zaxor.patches.locket.shared.ensureActivity
import app.zaxor.patches.locket.shared.ensureMainActivityTouchHooked
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.indexAfterSuperCall
import app.zaxor.patches.locket.shared.localRegisterCount
import app.zaxor.patches.locket.shared.resolveMainActivityClass
import app.zaxor.patches.locket.shared.resolveMainActivityOnCreateMethod
import app.zaxor.patches.locket.shared.resolveMainActivityOnNewIntentMethodOrNull
import app.zaxor.patches.locket.shared.resolveMainActivityOnResumeMethod
import app.zaxor.patches.locket.shared.resolveMainApplicationOnCreateMethod
import app.zaxor.patches.locket.shared.queueBundleMutations
import app.zaxor.patches.locket.shared.rnfbConfigGetConstantsFingerprint
import app.zaxor.patches.locket.shared.smaliRegisterName

/**
 * Adds a "Locket Patches" entry to Locket's Support settings sheet (`AccountManagementSheet`)
 * that opens a native Android settings dialog to toggle runtime patches without repatching, and
 * flushes all queued Hermes bundle mutations in one pass during `finalize`.
 *
 * Attachment: `MainApplication.onCreate`, `MainActivity.onResume` / `onNewIntent`,
 * `ReactNativeFirebaseConfigModule.getConstants()`, and `AccountManagementSheet` in HBC v96.
 * Mechanism: Exposes the Support beta section, injects a sibling `"Locket Patches"` cell calling
 * `Linking.openURL("com.locket.locket://x/extras")`, intercepts that URI natively before React
 * Native handles it, publishes live toggle flags into `RNFBConfigModule` constants, and applies
 * all dependent patches' queued Hermes mutations in a single `finalize` bundle write.
 * Constraint: Base dependency of all toggleable patches; requires `spoofFirebaseCertPatch`.
 */
internal val locketSettingsMenuPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SETTINGS)

    dependsOn(spoofFirebaseCertPatch)

    extendWith("extensions/locket.mpe")

    val defaultLogMode by stringOption(
        key = "defaultLogMode",
        default = "standard",
        values = mapOf(
            "Off (No bug logs or crash recording)" to "off",
            "Standard (Default)" to "standard",
            "Detailed (Verbose hook, bridge & video traces)" to "detailed",
        ),
        title = "Default diagnostic logging mode",
        description = "Initial logging level on first launch (can also be changed live anytime in Locket Patches settings).",
        required = true,
    ) { value -> value in setOf("off", "standard", "detailed") }

    execute {
        LocketBundleSession.reset()

        val logMode = defaultLogMode ?: "standard"
        if (logMode !in setOf("off", "standard", "detailed")) {
            throw PatchException("defaultLogMode must be one of off, standard, detailed (got '$logMode').")
        }

        val onCreateMethod = resolveMainApplicationOnCreateMethod()
        if (onCreateMethod.localRegisterCount() < 1) {
            throw PatchException("MainApplication.onCreate has no spare local register for setDefaultLogMode.")
        }
        onCreateMethod.addInstructions(
            onCreateMethod.indexAfterSuperCall("onCreate"),
            """
                const-string v0, "$logMode"
                invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->setDefaultLogMode(Ljava/lang/String;)V
                invoke-static {p0}, $LOCKET_PATCHES_SETTINGS_CLASS->init(Landroid/content/Context;)V
            """.trimIndent(),
        )

        val onCreateActivityMethod = resolveMainActivityOnCreateMethod()
        onCreateActivityMethod.addInstructions(
            onCreateActivityMethod.indexAfterSuperCall("onCreate"),
            "invoke-static {p0, p1}, $LOCKET_PATCHES_SETTINGS_CLASS->recordLaunchIntent(Landroid/app/Activity;Landroid/os/Bundle;)V",
        )
        // Inspect Quick Settings Tile / launcher shortcut URIs BEFORE super.onCreate() boots React Native,
        // so RNFBConfigModule.getConstants() on cold launch always receives oneShotShortcutTab in time.
        onCreateActivityMethod.addInstructions(
            0,
            "invoke-static {p0}, $LOCKET_PATCHES_ENTRY_CLASS->preHandleLaunchIntent(Landroid/app/Activity;)V",
        )

        val onResumeMethod = resolveMainActivityOnResumeMethod()
        onResumeMethod.addInstructions(
            onResumeMethod.indexAfterSuperCall("onResume"),
            "invoke-static {p0}, $LOCKET_PATCHES_ENTRY_CLASS->install(Landroid/app/Activity;)V",
        )

        resolveMainActivityOnNewIntentMethodOrNull()?.addInstructions(
            0,
            "invoke-static {p0, p1}, $LOCKET_PATCHES_ENTRY_CLASS->handleIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
        )

        val getConstantsMethod = rnfbConfigGetConstantsFingerprint.methodOrNull
        if (getConstantsMethod != null) {
            val returnIndex = getConstantsMethod.instructions.indexOfLast {
                it.opcode == Opcode.RETURN_OBJECT
            }
            if (returnIndex < 0) {
                throw PatchException("Expected return-object in ReactNativeFirebaseConfigModule.getConstants().")
            }
            val returnReg = (getConstantsMethod.instructions[returnIndex] as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Unable to inspect return register in ReactNativeFirebaseConfigModule.getConstants().")
            val regName = getConstantsMethod.smaliRegisterName(returnReg)
            getConstantsMethod.addInstructions(
                returnIndex,
                "invoke-static {$regName}, $LOCKET_PATCHES_RUNTIME_CLASS->addConfigConstants(Ljava/util/Map;)V",
            )
        }

        // Intercept internal `com.locket.locket://x/...` deep links directly inside React Native's
        // IntentModule when present (React Native builds), skipping cleanly on Native 2.2.3+ builds.
        val intentModuleClass = runCatching { mutableClassDefBy(RN_INTENT_MODULE_CLASS) }.getOrNull()
        if (intentModuleClass != null) {
            val openUrlMethod = intentModuleClass.methods.firstOrNull { method ->
                method.name == "openURL" &&
                    method.returnType == "V" &&
                    method.parameterTypes.size == 2 &&
                    method.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                    method.parameterTypes[1].toString() == "Lcom/facebook/react/bridge/Promise;" &&
                    method.implementation != null
            } ?: throw PatchException(
                "Could not locate openURL(String, Promise)V on $RN_INTENT_MODULE_CLASS.",
            )
            if (openUrlMethod.localRegisterCount() < 1) {
                throw PatchException("$RN_INTENT_MODULE_CLASS->openURL needs >= 1 local register.")
            }
            openUrlMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static {p0, p1, p2}, $LOCKET_PATCHES_ENTRY_CLASS->interceptOpenUrl(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :zaxor_allow_open_url
                    return-void
                """.trimIndent(),
                ExternalLabel("zaxor_allow_open_url", openUrlMethod.getInstruction(0)),
            )

            val canOpenUrlMethod = intentModuleClass.methods.firstOrNull { method ->
                method.name == "canOpenURL" &&
                    method.returnType == "V" &&
                    method.parameterTypes.size == 2 &&
                    method.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                    method.parameterTypes[1].toString() == "Lcom/facebook/react/bridge/Promise;" &&
                    method.implementation != null
            } ?: throw PatchException(
                "Could not locate canOpenURL(String, Promise)V on $RN_INTENT_MODULE_CLASS.",
            )
            if (canOpenUrlMethod.localRegisterCount() < 1) {
                throw PatchException("$RN_INTENT_MODULE_CLASS->canOpenURL needs >= 1 local register.")
            }
            canOpenUrlMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static {p1, p2}, $LOCKET_PATCHES_ENTRY_CLASS->interceptCanOpenUrl(Ljava/lang/String;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :zaxor_allow_can_open_url
                    return-void
                """.trimIndent(),
                ExternalLabel("zaxor_allow_can_open_url", canOpenUrlMethod.getInstruction(0)),
            )
        }

        // Tagged JS->Native bridge over VolumeButtonModule (only on React Native builds).
        val volumeModuleClass = runCatching { mutableClassDefBy(VOLUME_BUTTON_MODULE_CLASS) }.getOrNull()
        if (volumeModuleClass != null) {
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
                "invoke-static {p0, p1}, $LOCKET_BRIDGE_DISPATCHER_CLASS->onAddListener(Ljava/lang/Object;Ljava/lang/String;)V",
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
                "invoke-static {p0, p1}, $LOCKET_BRIDGE_DISPATCHER_CLASS->onConsumeEvents(Ljava/lang/Object;Z)V",
            )
        }

        // Native 2.2.3+ Remote Config bridge (pq4.b(String)String resolved structurally without hardcoded names).
        val nativeRcBoolMethod = Fingerprint(
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            returnType = "Z",
            parameters = listOf("Ljava/lang/String;"),
            strings = listOf("true", "yes", "on"),
        ).methodOrNull
        if (nativeRcBoolMethod != null) {
            val rcClass = mutableClassDefBy(nativeRcBoolMethod.definingClass)
            val rcStringGetter = rcClass.methods.firstOrNull { m ->
                AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                    AccessFlags.FINAL.isSet(m.accessFlags) &&
                    m.returnType == "Ljava/lang/String;" &&
                    m.parameterTypes.size == 1 &&
                    m.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                    m.implementation != null
            }
            if (rcStringGetter != null && !app.zaxor.patches.shared.isParamRegisterClobbered(rcStringGetter, 1)) {
                val impl = rcStringGetter.implementation
                val retIdx = rcStringGetter.instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
                if (impl != null && retIdx >= 0) {
                    val retReg = (rcStringGetter.instructions[retIdx] as? OneRegisterInstruction)?.registerA
                    val p1Reg = impl.registerCount - 1
                    if (retReg != null && retReg < 16 && p1Reg < 16) {
                        val retRegName = rcStringGetter.smaliRegisterName(retReg)
                        rcStringGetter.addInstructions(
                            retIdx,
                            """
                                invoke-static {p1, $retRegName}, Lapp/zaxor/extension/locket/LocketNative223ConfigBridge;->resolveOverride(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                                move-result-object $retRegName
                            """.trimIndent(),
                        )
                    }
                }
            }
        }

        // Passive MainActivity.dispatchTouchEvent observer for avatar long-press + grid quick toggle.
        ensureMainActivityTouchHooked(resolveMainActivityClass())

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
            "Aurora X0R settings hub",
            HermesMutation.RemoteConfigReturnConst(
                functionName = "betaFeaturesEnabled",
                getterMethodName = "getBoolean",
                configKey = "beta_features_enabled",
                returnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
            HermesMutation.InjectSettingsRowInAccountManagementSheet(),
            HermesMutation.CommandChannel,
        )
    }

    finalize {
        LocketBundleSession.flush()
    }
}
