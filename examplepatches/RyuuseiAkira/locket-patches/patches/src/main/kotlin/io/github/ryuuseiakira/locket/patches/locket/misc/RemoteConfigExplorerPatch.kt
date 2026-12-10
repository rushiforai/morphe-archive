// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/misc/RemoteConfigExplorerPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Firebase Remote Config explorer & override hooks

package io.github.ryuuseiakira.locket.patches.locket.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_WIDGETS_SYSTEM
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_REMOTE_CONFIG_STORE_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.containsCallToMethod
import io.github.ryuuseiakira.locket.patches.shared.delegateOriginalBodyToSyntheticHelper
import io.github.ryuuseiakira.locket.patches.shared.findRNFBGetAllValuesForAppMethod
import io.github.ryuuseiakira.locket.patches.shared.hookBeforeAllReturns
import io.github.ryuuseiakira.locket.patches.shared.hookBeforeInstructionPreservingLabels
import io.github.ryuuseiakira.locket.patches.shared.hookRNFBGetAllValuesForRemoteConfigOverrides
import io.github.ryuuseiakira.locket.patches.shared.indexAfterSettingsInitOrSuper
import io.github.ryuuseiakira.locket.patches.shared.localRegisterCount
import io.github.ryuuseiakira.locket.patches.shared.mainApplicationOnCreateFingerprint
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.smaliRegisterName

private const val STRING_TYPE = "Ljava/lang/String;"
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
    description = "Adds an in-app Firebase Remote Config browser & typed override editor inside Akira Patches Settings (live for native getters, restart for JS). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_WIDGETS_SYSTEM)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.REMOTE_CONFIG_EXPLORER)

        // 1-2. Dynamically resolve UniversalFirebaseConfigModule (`Lwj/m;`), its
        //      `getAllValuesForApp(String)Map` (`o(String)`) method, and `FirebaseRemoteConfig` + `getAll`.
        val rnfbMatch = findRNFBGetAllValuesForAppMethod()
        val universalModuleClass = rnfbMatch.universalModuleClass
        val universalModuleType = universalModuleClass.type
        val targetValuesMethod = rnfbMatch.valuesMapMethod
        val rcClassType = rnfbMatch.firebaseRcType
        val resolvedGetAll = rnfbMatch.getAllMethodName
        val captureInstIndex = rnfbMatch.captureInstIndex
        val captureInstRawReg = rnfbMatch.captureInstRawReg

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
        val getSourceCandidates = rcValueClass.methods.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "I" &&
                method.parameterTypes.isEmpty() &&
                method.name != "hashCode"
        }
        if (getSourceCandidates.size != 1) {
            throw PatchException(
                "Expected 1 non-static ()I getSource method on $rcValueType, found ${getSourceCandidates.size} (${getSourceCandidates.map { it.name }}).",
            )
        }
        val getSourceName = getSourceCandidates.single().name

        // 4. Register fingerprinted method names in MainApplication.onCreate (uses 1 local register `v0`).
        val onCreate = mainApplicationOnCreateFingerprint.method
        if (onCreate.localRegisterCount() < 1) {
            throw PatchException("MainApplication.onCreate has no spare local register for RC reflection config.")
        }
        onCreate.addInstructions(
            onCreate.indexAfterSettingsInitOrSuper(),
            """
                const-string v0, "$resolvedGetAll|$getSourceName"
                invoke-static {v0}, $LOCKET_REMOTE_CONFIG_STORE_CLASS->configureReflectionPacked(Ljava/lang/String;)V
            """.trimIndent(),
        )

        // 5. Hook `UniversalFirebaseConfigModule.o(String)Map`: capture the FirebaseRemoteConfig
        //    singleton first (while captureInstIndex is exact), then inject overrides before every
        //    `return-object` (ordered before CaptionOverlaysAndCopyPatch custom caption preset merging).
        if (captureInstIndex >= 0 && captureInstRawReg >= 0 &&
            !targetValuesMethod.containsCallToMethod(LOCKET_REMOTE_CONFIG_STORE_CLASS, "captureInstance")
        ) {
            val rcRegName = targetValuesMethod.smaliRegisterName(captureInstRawReg)
            targetValuesMethod.hookBeforeInstructionPreservingLabels(
                captureInstIndex,
                "invoke-static/range {$rcRegName .. $rcRegName}, $LOCKET_REMOTE_CONFIG_STORE_CLASS->captureInstance(Ljava/lang/Object;)V",
            )
        }
        hookRNFBGetAllValuesForRemoteConfigOverrides(targetValuesMethod)

        // 6. Hook `FirebaseRemoteConfig` (`Lee/o;`): singleton capture + live boolean/string/long overrides.
        val rcClass = mutableClassDefBy(rcClassType)

        // 6a. `getInstance()` (`static ()Lee/o;`) AND 1-arg `getInstance(FirebaseApp)` (`static (L...;)Lee/o;`)
        val getInstanceMethods = rcClass.methods.filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == rcClassType &&
                method.implementation != null &&
                (
                    method.parameterTypes.isEmpty() ||
                        (method.parameterTypes.size == 1 && method.parameterTypes[0].toString().startsWith("L"))
                    )
        }
        for (getInstanceMethod in getInstanceMethods) {
            if (getInstanceMethod.containsCallToMethod(LOCKET_REMOTE_CONFIG_STORE_CLASS, "captureInstance")) {
                continue
            }
            getInstanceMethod.hookBeforeAllReturns(Opcode.RETURN_OBJECT) { _, retInsn ->
                val reg = (retInsn as? OneRegisterInstruction)?.registerA
                    ?: throw PatchException("Unable to inspect return register in $rcClassType->${getInstanceMethod.name}.")
                val regName = getInstanceMethod.smaliRegisterName(reg)
                "invoke-static/range {$regName .. $regName}, $LOCKET_REMOTE_CONFIG_STORE_CLASS->captureInstance(Ljava/lang/Object;)V"
            }
        }

        // 6b. `getBoolean(String)Z`
        val getBoolCandidates = rcClass.methods.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "Z" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == STRING_TYPE &&
                method.implementation != null
        }
        if (getBoolCandidates.size != 1) {
            throw PatchException(
                "Expected 1 getBoolean(String)Z on $rcClassType, found ${getBoolCandidates.size} (${getBoolCandidates.map { it.name }}).",
            )
        }
        val rawGetBoolMethod = getBoolCandidates.single()
        val getBoolMethod = if (rawGetBoolMethod.localRegisterCount() < 1) {
            rawGetBoolMethod.delegateOriginalBodyToSyntheticHelper(1)
        } else {
            rawGetBoolMethod
        }
        getBoolMethod.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p1}, $LOCKET_REMOTE_CONFIG_STORE_CLASS->getBooleanOverride($STRING_TYPE)Ljava/lang/Boolean;
                move-result-object v0
                if-eqz v0, :cond_rc_bool_stock
                invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
                move-result v0
                return v0
                :cond_rc_bool_stock
            """.trimIndent(),
        )

        // 6c. `getString(String)String`
        val getStringCandidates = rcClass.methods.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == STRING_TYPE &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == STRING_TYPE &&
                method.implementation != null
        }
        if (getStringCandidates.size != 1) {
            throw PatchException(
                "Expected 1 getString(String)String on $rcClassType, found ${getStringCandidates.size} (${getStringCandidates.map { it.name }}).",
            )
        }
        val rawGetStringMethod = getStringCandidates.single()
        val getStringMethod = if (rawGetStringMethod.localRegisterCount() < 1) {
            rawGetStringMethod.delegateOriginalBodyToSyntheticHelper(1)
        } else {
            rawGetStringMethod
        }
        getStringMethod.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p1}, $LOCKET_REMOTE_CONFIG_STORE_CLASS->getStringOverride($STRING_TYPE)$STRING_TYPE
                move-result-object v0
                if-eqz v0, :cond_rc_str_stock
                return-object v0
                :cond_rc_str_stock
            """.trimIndent(),
        )

        // 6d. `getLong(String)J`
        val getLongCandidates = rcClass.methods.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "J" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == STRING_TYPE &&
                method.implementation != null
        }
        if (getLongCandidates.size != 1) {
            throw PatchException(
                "Expected 1 getLong(String)J on $rcClassType, found ${getLongCandidates.size} (${getLongCandidates.map { it.name }}).",
            )
        }
        val rawGetLongMethod = getLongCandidates.single()
        val getLongMethod = if (rawGetLongMethod.localRegisterCount() < 2) {
            rawGetLongMethod.delegateOriginalBodyToSyntheticHelper(2)
        } else {
            rawGetLongMethod
        }
        getLongMethod.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p1}, $LOCKET_REMOTE_CONFIG_STORE_CLASS->getLongOverride($STRING_TYPE)Ljava/lang/Long;
                move-result-object v0
                if-eqz v0, :cond_rc_long_stock
                invoke-virtual {v0}, Ljava/lang/Long;->longValue()J
                move-result-wide v0
                return-wide v0
                :cond_rc_long_stock
            """.trimIndent(),
        )
    }
}
