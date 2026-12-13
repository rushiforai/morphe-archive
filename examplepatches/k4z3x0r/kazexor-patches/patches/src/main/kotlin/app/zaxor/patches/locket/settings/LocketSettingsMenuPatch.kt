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
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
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
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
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

        // Native 2.2.3+ Compose Settings entry row injection (Issue #116):
        // Structurally resolve SettingsItem enum -> SUPPORT enum field -> SettingsRow composable ->
        // Support section lambda, and append a native Compose "Locket X0R" row right after SUPPORT
        // reusing the existing icon/size/Composer registers (zero hardcoded R8 names or 0x7f IDs).
        var nativeComposeSettingsRowInjected = false
        val settingsEnumClinit = Fingerprint(
            name = "<clinit>",
            returnType = "V",
            parameters = emptyList(),
            strings = listOf("APP_ICON", "WIDGET_FRAME", "CAMERA_THEME", "SUGGESTION", "SUPPORT"),
        ).methodOrNull
        if (settingsEnumClinit != null) {
            val enumType = settingsEnumClinit.definingClass
            val clinitInsns = settingsEnumClinit.instructions
            var supportFieldName: String? = null
            val supportStrIdx = clinitInsns.indexOfFirst { insn ->
                insn.opcode == Opcode.CONST_STRING &&
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "SUPPORT"
            }
            if (supportStrIdx >= 0) {
                for (i in (supportStrIdx + 1)..minOf(clinitInsns.lastIndex, supportStrIdx + 8)) {
                    if (clinitInsns[i].opcode == Opcode.SPUT_OBJECT) {
                        val ref = (clinitInsns[i] as? ReferenceInstruction)?.reference as? FieldReference
                        if (ref != null && ref.definingClass == enumType && ref.type == enumType) {
                            supportFieldName = ref.name
                            break
                        }
                    }
                }
            }
            if (supportFieldName != null) {
                var rowMethodClass: String? = null
                var rowMethodName: String? = null
                var rowMethodDesc: String? = null
                classDefForEach { cls ->
                    if (rowMethodClass != null) return@classDefForEach
                    if (cls.type.startsWith("Lapp/zaxor/") || cls.type.startsWith("Landroidx/") ||
                        cls.type.startsWith("Landroid/") || cls.type.startsWith("Ljava/") ||
                        cls.type.startsWith("Lkotlin/")
                    ) {
                        return@classDefForEach
                    }
                    for (m in cls.methods) {
                        if (!AccessFlags.PUBLIC.isSet(m.accessFlags) ||
                            !AccessFlags.STATIC.isSet(m.accessFlags) ||
                            !AccessFlags.FINAL.isSet(m.accessFlags) ||
                            m.returnType != "V" ||
                            m.parameterTypes.size != 13
                        ) {
                            continue
                        }
                        val params = m.parameterTypes
                        if (params[0].toString() == enumType &&
                            params[1].toString() == "I" &&
                            params[2].toString() == "F" &&
                            params[3].toString() == "F" &&
                            params[4].toString() == "Lkotlin/jvm/functions/Function1;" &&
                            params[5].toString() == "Ljava/lang/String;" &&
                            params[6].toString() == "Ljava/lang/String;" &&
                            params[7].toString() == "J" &&
                            params[8].toString() == "Z" &&
                            params[9].toString() == "Z" &&
                            params[11].toString() == "I" &&
                            params[12].toString() == "I"
                        ) {
                            rowMethodClass = cls.type
                            rowMethodName = m.name
                            rowMethodDesc = "(${params.joinToString("")})V"
                            break
                        }
                    }
                }
                if (rowMethodClass != null && rowMethodName != null && rowMethodDesc != null) {
                    val targetRowRef = "$rowMethodClass->$rowMethodName$rowMethodDesc"
                    var supportCardType: String? = null
                    classDefForEach { cls ->
                        if (supportCardType != null) return@classDefForEach
                        if (cls.type.startsWith("Lapp/zaxor/") || cls.type.startsWith("Landroidx/") ||
                            cls.type.startsWith("Landroid/") || cls.type.startsWith("Ljava/") ||
                            cls.type.startsWith("Lkotlin/")
                        ) {
                            return@classDefForEach
                        }
                        val matchesSupportCard = cls.methods.any { m ->
                            m.name == "invoke" &&
                                m.returnType == "Ljava/lang/Object;" &&
                                m.parameterTypes.size == 2 &&
                                m.implementation?.instructions?.toList()?.let { insns ->
                                    val sgetIdx = insns.indexOfFirst { insn ->
                                        insn.opcode == Opcode.SGET_OBJECT && run {
                                            val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                                            ref != null && ref.definingClass == enumType && ref.name == supportFieldName
                                        }
                                    }
                                    sgetIdx >= 0 && ((sgetIdx + 1)..minOf(insns.lastIndex, sgetIdx + 16)).any { idx ->
                                        insns[idx].opcode == Opcode.INVOKE_STATIC_RANGE && run {
                                            val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
                                            ref != null && ref.definingClass == rowMethodClass && ref.name == rowMethodName
                                        }
                                    }
                                } == true
                        }
                        if (matchesSupportCard) {
                            supportCardType = cls.type
                        }
                    }
                    val resolvedCardType = supportCardType
                    if (resolvedCardType != null) {
                        val cardClass = mutableClassDefBy(resolvedCardType)
                        val invokeMethod = cardClass.methods.firstOrNull { m ->
                            m.name == "invoke" &&
                                m.returnType == "Ljava/lang/Object;" &&
                                m.parameterTypes.size == 2 &&
                                m.implementation != null
                        }
                        if (invokeMethod != null) {
                            val insns = invokeMethod.instructions
                            val sgetIdx = insns.indexOfFirst { insn ->
                                insn.opcode == Opcode.SGET_OBJECT && run {
                                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                                    ref != null && ref.definingClass == enumType && ref.name == supportFieldName
                                }
                            }
                            val callIdx = if (sgetIdx >= 0) {
                                ((sgetIdx + 1)..minOf(insns.lastIndex, sgetIdx + 16)).firstOrNull { idx ->
                                    insns[idx].opcode == Opcode.INVOKE_STATIC_RANGE && run {
                                        val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
                                        ref != null && ref.definingClass == rowMethodClass && ref.name == rowMethodName
                                    }
                                } ?: -1
                            } else {
                                -1
                            }
                            if (callIdx >= 0) {
                                val rangeInsn = insns[callIdx] as? RegisterRangeInstruction
                                if (rangeInsn != null && rangeInsn.registerCount == 14) {
                                    val r0 = rangeInsn.startRegister
                                    val rEnd = r0 + 13
                                    if (rEnd < 256) {
                                        invokeMethod.addInstructions(
                                            callIdx + 1,
                                            """
                                                invoke-static {}, $LOCKET_PATCHES_ENTRY_CLASS->getNativeSettingsClickHandler()Ljava/lang/Object;
                                                move-result-object v${r0 + 4}
                                                check-cast v${r0 + 4}, Lkotlin/jvm/functions/Function1;
                                                invoke-static {}, $LOCKET_PATCHES_ENTRY_CLASS->getNativeSettingsSubtitle()Ljava/lang/String;
                                                move-result-object v${r0 + 5}
                                                invoke-static {}, $LOCKET_PATCHES_ENTRY_CLASS->getNativeSettingsTitle()Ljava/lang/String;
                                                move-result-object v${r0 + 6}
                                                const/16 v$rEnd, 0x380
                                                invoke-static/range {v$r0 .. v$rEnd}, $targetRowRef
                                            """.trimIndent(),
                                        )
                                        nativeComposeSettingsRowInjected = true
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bake LocketPatchesEntry.isNativeSettingsEntryInstalled() -> true whenever an in-app
        // Settings entry is installed (RN AccountManagementSheet OR Native 2.2.3+ Compose Support)
        // so the floating "X0R" pill defaults to OFF and screenshots stay clean (#116).
        if (intentModuleClass != null || nativeComposeSettingsRowInjected) {
            runCatching { mutableClassDefBy(LOCKET_PATCHES_ENTRY_CLASS) }.getOrNull()?.methods
                ?.firstOrNull { m ->
                    m.name == "isNativeSettingsEntryInstalled" &&
                        m.parameterTypes.isEmpty() &&
                        m.returnType == "Z" &&
                        m.implementation != null
                }?.replaceInstruction(0, "const/4 v0, 0x1")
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
            "Aurora settings hub",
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
