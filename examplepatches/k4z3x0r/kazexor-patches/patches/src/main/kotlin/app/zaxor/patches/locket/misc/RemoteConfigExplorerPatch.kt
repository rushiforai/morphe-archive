/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/misc/RemoteConfigExplorerPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Firebase Remote Config explorer & override hooks

package app.zaxor.patches.locket.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_REMOTE_CONFIG_STORE_CLASS
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.indexAfterSuperCall
import app.zaxor.patches.locket.shared.localRegisterCount
import app.zaxor.patches.locket.shared.mainApplicationOnCreateFingerprint
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.replaceAndShiftPreservingLabels
import app.zaxor.patches.locket.shared.rnfbConfigGetConstantsFingerprint
import app.zaxor.patches.locket.shared.smaliRegisterName

private const val STRING_TYPE = "Ljava/lang/String;"
private const val MAP_TYPE = "Ljava/util/Map;"
private const val BUNDLE_TYPE = "Landroid/os/Bundle;"

/**
 * Attachment: `FirebaseRemoteConfig` (`s()`, `getBoolean`, `getString`, `getLong` in `classes3.dex`)
 * and `UniversalFirebaseConfigModule.getAllValuesForApp(String)Map` (`classes4.dex`), all resolved
 * dynamically from `ReactNativeFirebaseConfigModule.module` with zero hardcoded R8 names.
 * Mechanism: Captures the live `FirebaseRemoteConfig` singleton, passes fingerprinted `getAll` /
 * `getSource` names to `LocketRemoteConfigStore`, intercepts native getters live, and merges user
 * overrides into RNFB's `values` map without colliding with top-level patch flags.
 * Constraint: Overrides live in isolated `locket_patches_rc` prefs; toggling OFF or Pause restores
 * stock pass-through immediately (native) and on restart (JS).
 */
@Suppress("unused")
val remoteConfigExplorerPatch = patch(
    name = "Remote Config explorer",
    description = "Adds an in-app Firebase Remote Config browser & typed override editor inside Locket Patches Settings (live for native getters, restart for JS). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.REMOTE_CONFIG_EXPLORER)

        // 1. Dynamically resolve UniversalFirebaseConfigModule (`Lwj/m;`) from RNFBConfigModule.module field.
        val rnfbConfigClass = rnfbConfigGetConstantsFingerprint.classDef
        val universalModuleType = rnfbConfigClass.fields.firstOrNull { field ->
            field.name == "module"
        }?.type ?: throw PatchException(
            "Could not locate 'module' field on ${rnfbConfigClass.type}.",
        )
        val universalModuleClass = mutableClassDefBy(universalModuleType)

        // 2. Locate `getAllValuesForApp(String)Map` (`o(String)Map`) and extract `FirebaseRemoteConfig` + `getAll`.
        var valuesMapMethod: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod? = null
        var firebaseRcType: String? = null
        var getAllMethodName: String? = null
        var captureInstIndex = -1
        var captureInstRawReg = -1

        for (method in universalModuleClass.methods) {
            if (method.implementation == null) continue
            if (method.returnType != MAP_TYPE) continue
            if (method.parameterTypes.size != 1 || method.parameterTypes[0].toString() != STRING_TYPE) continue
            val insns = method.instructions
            val hasLastFetchTime = insns.any {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "lastFetchTime"
            }
            if (hasLastFetchTime) continue

            // Find the `invoke-virtual {rc}, LFirebaseRC;->getAll()Map` call.
            for (i in insns.indices) {
                val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (insns[i].opcode == Opcode.INVOKE_VIRTUAL &&
                    ref.returnType == MAP_TYPE &&
                    ref.parameterTypes.isEmpty() &&
                    !ref.definingClass.startsWith("Ljava/") &&
                    !ref.definingClass.startsWith("Landroid/")
                ) {
                    valuesMapMethod = method
                    firebaseRcType = ref.definingClass
                    getAllMethodName = ref.name
                    // Preceding instruction is `move-result-object vX` producing the FirebaseRC instance.
                    if (i > 0 && insns[i - 1].opcode == Opcode.MOVE_RESULT_OBJECT) {
                        val move = insns[i - 1] as? OneRegisterInstruction
                        if (move != null) {
                            captureInstIndex = i
                            captureInstRawReg = move.registerA
                        }
                    }
                    break
                }
            }
            if (valuesMapMethod != null) break
        }

        val targetValuesMethod = valuesMapMethod ?: throw PatchException(
            "Could not locate values-map builder (String)Map on $universalModuleType.",
        )
        val rcClassType = firebaseRcType ?: throw PatchException(
            "Could not resolve FirebaseRemoteConfig class from $universalModuleType.",
        )
        val resolvedGetAll = getAllMethodName ?: throw PatchException(
            "Could not resolve FirebaseRemoteConfig.getAll() name from $universalModuleType.",
        )

        // 3. Locate `FirebaseRemoteConfigValue` (`Lee/r;`) via `k(Lee/r;)Bundle` and resolve `getSource()I`.
        val rcValueType = universalModuleClass.methods.firstOrNull { method ->
            method.returnType == BUNDLE_TYPE &&
                method.parameterTypes.size == 1 &&
                !method.parameterTypes[0].toString().startsWith("Ljava/") &&
                !method.parameterTypes[0].toString().startsWith("Landroid/")
        }?.parameterTypes?.first()?.toString() ?: throw PatchException(
            "Could not locate RemoteConfigValue -> Bundle converter on $universalModuleType.",
        )
        val rcValueClass = mutableClassDefBy(rcValueType)
        val getSourceName = rcValueClass.methods.firstOrNull { method ->
            method.returnType == "I" && method.parameterTypes.isEmpty()
        }?.name ?: throw PatchException(
            "Could not resolve getSource()I method on $rcValueType.",
        )

        // 4. Register fingerprinted method names in MainApplication.onCreate (uses 1 local register `v0`).
        val onCreate = mainApplicationOnCreateFingerprint.method
        if (onCreate.localRegisterCount() < 1) {
            throw PatchException("MainApplication.onCreate has no spare local register for RC reflection config.")
        }
        onCreate.addInstructions(
            onCreate.indexAfterSuperCall("onCreate"),
            """
                const-string v0, "$resolvedGetAll|$getSourceName"
                invoke-static {v0}, $LOCKET_REMOTE_CONFIG_STORE_CLASS->configureReflectionPacked(Ljava/lang/String;)V
            """.trimIndent(),
        )

        // 5. Hook `UniversalFirebaseConfigModule.o(String)Map`: apply overrides to returned values map,
        //    and capture the FirebaseRemoteConfig singleton (inject bottom-up so indices stay valid).
        val returnIndices = targetValuesMethod.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }
            .map { it.index }
            .reversed()
        if (returnIndices.isEmpty()) {
            throw PatchException("Expected return-object in $universalModuleType->${targetValuesMethod.name}.")
        }
        val shiftedCaptureIndex = if (captureInstIndex >= 0) {
            captureInstIndex + returnIndices.count { it < captureInstIndex }
        } else {
            -1
        }
        for (retIdx in returnIndices) {
            val reg = (targetValuesMethod.instructions[retIdx] as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Unable to inspect return register in ${targetValuesMethod.name}.")
            val regName = targetValuesMethod.smaliRegisterName(reg)
            targetValuesMethod.replaceAndShiftPreservingLabels(
                retIdx,
                "invoke-static/range {$regName .. $regName}, $LOCKET_REMOTE_CONFIG_STORE_CLASS->applyOverridesToRNFBValuesMap($MAP_TYPE)V",
                "return-object $regName",
            )
        }
        if (shiftedCaptureIndex >= 0 && captureInstRawReg >= 0) {
            val rcRegName = targetValuesMethod.smaliRegisterName(captureInstRawReg)
            targetValuesMethod.addInstructions(
                shiftedCaptureIndex,
                "invoke-static/range {$rcRegName .. $rcRegName}, $LOCKET_REMOTE_CONFIG_STORE_CLASS->captureInstance(Ljava/lang/Object;)V",
            )
        }

        // 6. Hook `FirebaseRemoteConfig` (`Lee/o;`): singleton capture + live boolean/string/long overrides.
        val rcClass = mutableClassDefBy(rcClassType)

        // 6a. `getInstance()` (`static ()Lee/o;`)
        val getInstanceMethod = rcClass.methods.firstOrNull { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes.isEmpty() &&
                method.returnType == rcClassType &&
                method.implementation != null
        }
        if (getInstanceMethod != null) {
            val retIdx = getInstanceMethod.instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            if (retIdx >= 0) {
                val reg = (getInstanceMethod.instructions[retIdx] as? OneRegisterInstruction)?.registerA
                if (reg != null) {
                    val regName = getInstanceMethod.smaliRegisterName(reg)
                    getInstanceMethod.addInstructions(
                        retIdx,
                        "invoke-static/range {$regName .. $regName}, $LOCKET_REMOTE_CONFIG_STORE_CLASS->captureInstance(Ljava/lang/Object;)V",
                    )
                }
            }
        }

        // 6b. `getBoolean(String)Z`
        val getBoolMethod = rcClass.methods.firstOrNull { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "Z" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == STRING_TYPE &&
                method.implementation != null
        } ?: throw PatchException("Could not locate getBoolean(String)Z on $rcClassType.")
        if (getBoolMethod.localRegisterCount() < 1) {
            throw PatchException("$rcClassType->${getBoolMethod.name}(String)Z needs >= 1 local register.")
        }
        getBoolMethod.addInstructions(
            0,
            """
                invoke-static {p1}, $LOCKET_REMOTE_CONFIG_STORE_CLASS->getBooleanOverride($STRING_TYPE)Ljava/lang/Boolean;
                move-result-object v0
                if-eqz v0, :cond_rc_bool_stock
                invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
                move-result v0
                return v0
                :cond_rc_bool_stock
            """.trimIndent(),
        )

        // 6c. `getString(String)String`
        val getStringMethod = rcClass.methods.firstOrNull { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == STRING_TYPE &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == STRING_TYPE &&
                method.implementation != null
        } ?: throw PatchException("Could not locate getString(String)String on $rcClassType.")
        if (getStringMethod.localRegisterCount() < 1) {
            throw PatchException("$rcClassType->${getStringMethod.name}(String)String needs >= 1 local register.")
        }
        getStringMethod.addInstructions(
            0,
            """
                invoke-static {p1}, $LOCKET_REMOTE_CONFIG_STORE_CLASS->getStringOverride($STRING_TYPE)$STRING_TYPE
                move-result-object v0
                if-eqz v0, :cond_rc_str_stock
                return-object v0
                :cond_rc_str_stock
            """.trimIndent(),
        )

        // 6d. `getLong(String)J`
        val getLongMethod = rcClass.methods.firstOrNull { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "J" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == STRING_TYPE &&
                method.implementation != null
        } ?: throw PatchException("Could not locate getLong(String)J on $rcClassType.")
        if (getLongMethod.localRegisterCount() < 2) {
            throw PatchException("$rcClassType->${getLongMethod.name}(String)J needs >= 2 local registers.")
        }
        getLongMethod.addInstructions(
            0,
            """
                invoke-static {p1}, $LOCKET_REMOTE_CONFIG_STORE_CLASS->getLongOverride($STRING_TYPE)Ljava/lang/Long;
                move-result-object v0
                if-eqz v0, :cond_rc_long_stock
                invoke-virtual {v0}, Ljava/lang/Long;->longValue()J
                move-result-wide v0
                return-wide v0
                :cond_rc_long_stock
            """.trimIndent(),
        )

        // 6e. `getDouble(String)D` (optional if present on FirebaseRemoteConfig)
        val getDoubleMethod = rcClass.methods.firstOrNull { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "D" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == STRING_TYPE &&
                method.implementation != null &&
                method.localRegisterCount() >= 2
        }
        getDoubleMethod?.addInstructions(
            0,
            """
                invoke-static {p1}, $LOCKET_REMOTE_CONFIG_STORE_CLASS->getDoubleOverride($STRING_TYPE)Ljava/lang/Double;
                move-result-object v0
                if-eqz v0, :cond_rc_double_stock
                invoke-virtual {v0}, Ljava/lang/Double;->doubleValue()D
                move-result-wide v0
                return-wide v0
                :cond_rc_double_stock
            """.trimIndent(),
        )
    }
}
