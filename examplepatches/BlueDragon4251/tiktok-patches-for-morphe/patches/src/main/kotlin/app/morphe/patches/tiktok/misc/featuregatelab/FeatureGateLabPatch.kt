/*
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 */
package app.morphe.patches.tiktok.misc.featuregatelab

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tiktok.misc.absettings.APP_AB_DESCRIPTOR
import app.morphe.patches.tiktok.misc.absettings.APP_AB_INT_KEY_REGISTER
import app.morphe.patches.tiktok.misc.absettings.APP_AB_INT_METHOD
import app.morphe.patches.tiktok.misc.absettings.APP_AB_INT_PARAMETERS
import app.morphe.patches.tiktok.misc.absettings.appAbOwners
import app.morphe.patches.tiktok.misc.absettings.isRawAbGetter
import app.morphe.patches.tiktok.misc.absettings.keyedReturnCall
import app.morphe.patches.tiktok.misc.settings.settingsPatch
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.cloneMutableAndPreserveParameters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val ABMOCK_SETTINGS_MANAGER_DESCRIPTOR = "Lcom/bytedance/ies/abmock/SettingsManager;"
private const val LIVE_SETTINGS_DESCRIPTOR = "Lcom/bytedance/android/live_settings/SettingsManager;"
private const val ACTIVITY_CENTER_DESCRIPTOR = "Lcom/ss/android/ugc/tiktok/pns/activitycenter/EnterActivityCenterAction;"
private const val VE_CONFIG_DESCRIPTOR = "Lcom/ss/android/vesdk/VEConfigCenter;"
private const val PLAYER_SETTING_SERVICE_DESCRIPTOR =
    "Lcom/ss/android/ugc/aweme/video/simplayer/PlayerSettingServiceImpl;"
private const val RUNTIME_DESCRIPTOR = "Lapp/morphe/extension/tiktok/featuregatelab/FeatureGateLabRuntime;"

private data class TypedBoundary(
    val targetDescriptor: String,
    val methodName: String,
    val returnType: String,
    val parameters: List<String>,
    val keyParameter: String,
    val returnOpcode: Opcode,
    val runtimeMethod: String,
    val runtimeDescriptor: String,
)

private val boundaries = listOf(
    TypedBoundary(APP_AB_DESCRIPTOR, "LIZ", "Z", listOf("I", "Ljava/lang/String;", "Z", "Z"), "p2", Opcode.RETURN, "overrideBoolean", "(Ljava/lang/String;Z)Z"),
    TypedBoundary(APP_AB_DESCRIPTOR, "LIZJ", "D", listOf("D", "I", "Ljava/lang/String;", "Z"), "p4", Opcode.RETURN_WIDE, "overrideDouble", "(Ljava/lang/String;D)D"),
    TypedBoundary(APP_AB_DESCRIPTOR, "LIZLLL", "F", listOf("I", "Ljava/lang/String;", "Z", "F"), "p2", Opcode.RETURN, "overrideFloat", "(Ljava/lang/String;F)F"),
    TypedBoundary(APP_AB_DESCRIPTOR, APP_AB_INT_METHOD, "I", APP_AB_INT_PARAMETERS, APP_AB_INT_KEY_REGISTER, Opcode.RETURN, "overrideInt", "(Ljava/lang/String;I)I"),
    TypedBoundary(APP_AB_DESCRIPTOR, "LJII", "J", listOf("I", "J", "Ljava/lang/String;", "Z"), "p4", Opcode.RETURN_WIDE, "overrideLong", "(Ljava/lang/String;J)J"),
    TypedBoundary(APP_AB_DESCRIPTOR, "LJIIIIZZ", "Ljava/lang/String;", listOf("I", "Ljava/lang/String;", "Ljava/lang/String;", "Z"), "p2", Opcode.RETURN_OBJECT, "overrideString", "(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"),
    TypedBoundary(ABMOCK_SETTINGS_MANAGER_DESCRIPTOR, "LIZ", "Z", listOf("Ljava/lang/String;", "Z"), "p0", Opcode.RETURN, "overrideBoolean", "(Ljava/lang/String;Z)Z"),
    TypedBoundary(ABMOCK_SETTINGS_MANAGER_DESCRIPTOR, "LIZIZ", "D", listOf("Ljava/lang/String;", "D"), "p0", Opcode.RETURN_WIDE, "overrideDouble", "(Ljava/lang/String;D)D"),
    TypedBoundary(ABMOCK_SETTINGS_MANAGER_DESCRIPTOR, "LIZJ", "F", listOf("Ljava/lang/String;", "F"), "p0", Opcode.RETURN, "overrideFloat", "(Ljava/lang/String;F)F"),
    TypedBoundary(ABMOCK_SETTINGS_MANAGER_DESCRIPTOR, "LJ", "I", listOf("Ljava/lang/String;", "I"), "p0", Opcode.RETURN, "overrideInt", "(Ljava/lang/String;I)I"),
    TypedBoundary(ABMOCK_SETTINGS_MANAGER_DESCRIPTOR, "LJFF", "J", listOf("Ljava/lang/String;", "J"), "p0", Opcode.RETURN_WIDE, "overrideLong", "(Ljava/lang/String;J)J"),
    TypedBoundary(ABMOCK_SETTINGS_MANAGER_DESCRIPTOR, "LJI", "Ljava/lang/String;", listOf("Ljava/lang/String;", "Ljava/lang/String;"), "p0", Opcode.RETURN_OBJECT, "overrideString", "(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"),
    TypedBoundary(LIVE_SETTINGS_DESCRIPTOR, "getBooleanValue", "Z", listOf("Ljava/lang/String;", "Z"), "p1", Opcode.RETURN, "overrideLiveBoolean", "(Ljava/lang/String;Z)Z"),
    TypedBoundary(LIVE_SETTINGS_DESCRIPTOR, "getDoubleValue", "D", listOf("Ljava/lang/String;", "D"), "p1", Opcode.RETURN_WIDE, "overrideLiveDouble", "(Ljava/lang/String;D)D"),
    TypedBoundary(LIVE_SETTINGS_DESCRIPTOR, "getFloatValue", "F", listOf("Ljava/lang/String;", "F"), "p1", Opcode.RETURN, "overrideLiveFloat", "(Ljava/lang/String;F)F"),
    TypedBoundary(LIVE_SETTINGS_DESCRIPTOR, "getIntValue", "I", listOf("Ljava/lang/String;", "I"), "p1", Opcode.RETURN, "overrideLiveInt", "(Ljava/lang/String;I)I"),
    TypedBoundary(LIVE_SETTINGS_DESCRIPTOR, "getLongValue", "J", listOf("Ljava/lang/String;", "J"), "p1", Opcode.RETURN_WIDE, "overrideLiveLong", "(Ljava/lang/String;J)J"),
    TypedBoundary(LIVE_SETTINGS_DESCRIPTOR, "getStringValue", "Ljava/lang/String;", listOf("Ljava/lang/String;", "Ljava/lang/String;"), "p1", Opcode.RETURN_OBJECT, "overrideLiveString", "(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"),
    TypedBoundary(VE_CONFIG_DESCRIPTOR, "getValue", "Ljava/lang/Boolean;", listOf("Ljava/lang/String;", "Z"), "p1", Opcode.RETURN_OBJECT, "overrideVeBoolean", "(Ljava/lang/String;Ljava/lang/Boolean;)Ljava/lang/Boolean;"),
    TypedBoundary(VE_CONFIG_DESCRIPTOR, "getValue", "F", listOf("Ljava/lang/String;", "F"), "p1", Opcode.RETURN, "overrideVeFloat", "(Ljava/lang/String;F)F"),
    TypedBoundary(VE_CONFIG_DESCRIPTOR, "getValue", "I", listOf("Ljava/lang/String;", "I"), "p1", Opcode.RETURN, "overrideVeInt", "(Ljava/lang/String;I)I"),
    TypedBoundary(VE_CONFIG_DESCRIPTOR, "getValue", "J", listOf("Ljava/lang/String;", "J"), "p1", Opcode.RETURN_WIDE, "overrideVeLong", "(Ljava/lang/String;J)J"),
    TypedBoundary(VE_CONFIG_DESCRIPTOR, "getValue", "Ljava/lang/String;", listOf("Ljava/lang/String;", "Ljava/lang/String;"), "p1", Opcode.RETURN_OBJECT, "overrideVeString", "(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"),
)

@Suppress("unused")
val featureGateLabPatch = bytecodePatch(
    name = "Feature Gate Lab",
    description = "Adds a menu for viewing and overriding supported TikTok feature flags and configuration values.",
    default = true,
) {
    dependsOn(settingsPatch)
    compatibleWith(*AppCompatibilities.tiktok4643())

    execute {
        val readers = appAbOwners()
        for (boundary in boundaries) {
            val isAppAb = boundary.targetDescriptor == APP_AB_DESCRIPTOR
            val isManager = boundary.targetDescriptor == ABMOCK_SETTINGS_MANAGER_DESCRIPTOR
            val owners = if (isAppAb) readers else listOf(boundary.targetDescriptor)
            for (owner in owners) {
                val candidates = mutableClassDefBy(owner).methods.filter {
                    (isAppAb || isManager || it.name == boundary.methodName) &&
                        AccessFlags.STATIC.isSet(it.accessFlags) == isManager &&
                        it.returnType == boundary.returnType &&
                        it.parameterTypes == boundary.parameters && it.implementation != null
                }
                val method = candidates.singleOrNull() ?: throw PatchException(
                    "Feature Gate Lab: expected one $owner->${boundary.methodName}${boundary.parameters}, " +
                        "found ${candidates.size}",
                )
                method.patchBoundary(boundary)
            }
        }

        // 48.4.2 exposes two raw getters on the primary reader, with the same key and flag.
        val rawGetters = mutableClassDefBy(readers.first()).methods.filter { it.isRawAbGetter() }
        if (rawGetters.isEmpty()) throw PatchException("Feature Gate Lab raw App AB boundary not found")
        rawGetters.forEach { it.patchRawAbBoundary() }

        val settingsManager = mutableClassDefBy(ABMOCK_SETTINGS_MANAGER_DESCRIPTOR)
        val objectGetterWithoutDefault = settingsManager.methods.singleOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "Ljava/lang/Object;" &&
                it.parameterTypes == listOf("Ljava/lang/String;", "Ljava/lang/Class;")
        } ?: throw PatchException("Feature Gate Lab SettingsManager object boundary without default not found")
        objectGetterWithoutDefault
            .cloneMutableAndPreserveParameters()
            .patchSettingsManagerObjectBoundary(
                hasDefault = false,
                isStatic = true,
            )

        val objectGetterWithDefault = settingsManager.methods.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "Ljava/lang/Object;" &&
                it.parameterTypes == listOf(
                    "Ljava/lang/String;",
                    "Ljava/lang/Class;",
                    "Ljava/lang/Object;",
                )
        } ?: throw PatchException("Feature Gate Lab SettingsManager object boundary with default not found")
        objectGetterWithDefault.patchSettingsManagerObjectBoundary(
            hasDefault = true,
            isStatic = false,
        )

        val liveSettingsManager = mutableClassDefBy(LIVE_SETTINGS_DESCRIPTOR)
        val liveObjectGetterWithDefault = liveSettingsManager.methods.singleOrNull {
            it.name == "getValueSafely" &&
                it.returnType == "Ljava/lang/Object;" &&
                it.parameterTypes == listOf("Ljava/lang/String;", "Ljava/lang/Object;")
        } ?: throw PatchException("Feature Gate Lab Live object boundary with default not found")
        liveObjectGetterWithDefault.patchLiveSettingsObjectBoundary(hasClassKey = false)

        val liveObjectGetterByClass = liveSettingsManager.methods.singleOrNull {
            it.name == "getValueSafely" &&
                it.returnType == "Ljava/lang/Object;" &&
                it.parameterTypes == listOf("Ljava/lang/Class;")
        } ?: throw PatchException("Feature Gate Lab Live object boundary by class not found")
        liveObjectGetterByClass.patchLiveSettingsObjectBoundary(hasClassKey = true)

        val liveStringArrayGetter = liveSettingsManager.methods.singleOrNull {
            it.name == "getStringArrayValue" &&
                it.returnType == "[Ljava/lang/String;" &&
                it.parameterTypes == listOf("Ljava/lang/String;", "[Ljava/lang/String;")
        } ?: throw PatchException("Feature Gate Lab Live string-array boundary not found")
        liveStringArrayGetter.patchLiveSettingsObjectBoundary(hasClassKey = false)

        val playerSettings = mutableClassDefBy(PLAYER_SETTING_SERVICE_DESCRIPTOR)
        val playerGetter = playerSettings.methods.singleOrNull {
            it.name == "get" &&
                it.returnType == "Ljava/lang/Object;" &&
                it.parameterTypes == listOf(
                    "Ljava/lang/String;",
                    "Ljava/lang/reflect/Type;",
                    "Ljava/lang/Object;",
                    "Z",
                    "Z",
                )
        } ?: throw PatchException("Feature Gate Lab PlayerSettingService boundary not found")
        playerGetter.patchPlayerSettingBoundary()

        val activityCenter = mutableClassDefBy(ACTIVITY_CENTER_DESCRIPTOR)
        // This hook only consumes the return value. The Uri parameter added after
        // 46.7.3 does not participate in the bridge.
        val getSchema = activityCenter.methods.singleOrNull {
            it.name == "getSchema" && it.returnType == "Ljava/lang/String;" && it.implementation != null
        } ?: throw PatchException("Feature Gate Lab Activity Center schema boundary not found")
        getSchema.patchActivityCenterSchema()

        val runtime = mutableClassDefBy(RUNTIME_DESCRIPTOR)
        val installed = runtime.methods.singleOrNull {
            it.name == "isInstalled" && it.returnType == "Z" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("Feature Gate Lab runtime marker not found")
        installed.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}

private fun MutableMethod.patchLiveSettingsObjectBoundary(hasClassKey: Boolean) {
    val implementation = implementation
        ?: throw PatchException("Feature Gate Lab Live object boundary has no implementation")
    implementation.instructions
        .withIndex()
        .filter { (_, instruction) -> instruction.opcode == Opcode.RETURN_OBJECT }
        .map { (index, instruction) ->
            index to ((instruction as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Feature Gate Lab Live object return without result register"))
        }
        .asReversed()
        .forEach { (index, register) ->
            val returnCast = if (returnType == "Ljava/lang/Object;") {
                ""
            } else {
                "\ncheck-cast v$register, $returnType"
            }
            val hook = if (hasClassKey) {
                """
                    invoke-static {p1, v$register}, $RUNTIME_DESCRIPTOR->observeLiveSettingsClassObject(Ljava/lang/Class;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$register$returnCast
                """
            } else {
                """
                    invoke-static {p1, p2, v$register}, $RUNTIME_DESCRIPTOR->observeLiveSettingsObject(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$register$returnCast
                """
            }
            addInstructions(index, hook)
        }
}

private fun MutableMethod.patchSettingsManagerObjectBoundary(
    hasDefault: Boolean,
    isStatic: Boolean,
) {
    val implementation = implementation
        ?: throw PatchException("Feature Gate Lab SettingsManager object boundary has no implementation")
    implementation.instructions
        .withIndex()
        .filter { (_, instruction) -> instruction.opcode == Opcode.RETURN_OBJECT }
        .map { (index, instruction) ->
            index to ((instruction as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Feature Gate Lab SettingsManager object return without result register"))
        }
        .asReversed()
        .forEach { (index, register) ->
            val hook = if (hasDefault) {
                """
                    invoke-static {p1, p2, p3, v$register}, $RUNTIME_DESCRIPTOR->observeSettingsObject(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$register
                """
            } else if (isStatic) {
                """
                    invoke-static {p0, p1, v$register}, $RUNTIME_DESCRIPTOR->observeSettingsObjectWithoutDefault(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$register
                """
            } else {
                """
                    invoke-static {p1, p2, v$register}, $RUNTIME_DESCRIPTOR->observeSettingsObjectWithoutDefault(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$register
                """
            }
            addInstructions(index, hook)
        }
}

private fun MutableMethod.patchPlayerSettingBoundary() {
    val implementation = implementation
        ?: throw PatchException("Feature Gate Lab PlayerSettingService boundary has no implementation")
    implementation.instructions
        .withIndex()
        .filter { (_, instruction) -> instruction.opcode == Opcode.RETURN_OBJECT }
        .map { (index, instruction) ->
            index to ((instruction as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Feature Gate Lab PlayerSettingService return without result register"))
        }
        .asReversed()
        .forEach { (index, register) ->
            addInstructions(
                index,
                """
                    invoke-static {p1, p2, v$register}, $RUNTIME_DESCRIPTOR->overridePlayerValue(Ljava/lang/String;Ljava/lang/reflect/Type;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$register
                """,
            )
        }
}

private fun MutableMethod.patchRawAbBoundary() {
    val implementation = implementation
        ?: throw PatchException("Feature Gate Lab raw App AB boundary has no implementation")
    implementation.instructions
        .withIndex()
        .filter { (_, instruction) -> instruction.opcode == Opcode.RETURN_OBJECT }
        .map { (index, instruction) ->
            index to ((instruction as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Feature Gate Lab raw App AB return without result register"))
        }
        .asReversed()
        .forEach { (index, register) ->
            addInstructions(
                index,
                """
                    invoke-static {p1, v$register, p2}, $RUNTIME_DESCRIPTOR->overrideRawAbValue(Ljava/lang/String;Ljava/lang/Object;Z)Ljava/lang/Object;
                    move-result-object v$register
                """,
            )
        }
}

private fun MutableMethod.patchActivityCenterSchema() {
    val implementation = implementation
        ?: throw PatchException("Feature Gate Lab Activity Center boundary has no implementation")
    implementation.instructions
        .withIndex()
        .filter { (_, instruction) -> instruction.opcode == Opcode.RETURN_OBJECT }
        .map { (index, instruction) ->
            index to ((instruction as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Feature Gate Lab Activity Center return without result register"))
        }
        .asReversed()
        .forEach { (index, register) ->
            addInstructionsAtControlFlowLabel(
                index,
                """
                    invoke-static/range {v$register .. v$register}, $RUNTIME_DESCRIPTOR->transformActivityCenterSchema(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$register
                """,
            )
        }
}

private fun MutableMethod.patchBoundary(boundary: TypedBoundary) {
    val implementation = implementation ?: throw PatchException("Feature Gate Lab boundary has no implementation: $this")
    implementation.instructions
        .withIndex()
        .filter { (_, instruction) -> instruction.opcode == boundary.returnOpcode }
        .map { (index, instruction) ->
            index to ((instruction as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Feature Gate Lab return without result register: $this"))
        }
        .asReversed()
        .forEach { (index, register) ->
            val call = keyedReturnCall(
                boundary.keyParameter,
                register,
                "$RUNTIME_DESCRIPTOR->${boundary.runtimeMethod}${boundary.runtimeDescriptor}",
            )
            val moveResult = when (boundary.returnOpcode) {
                Opcode.RETURN_WIDE -> "move-result-wide v$register"
                Opcode.RETURN_OBJECT -> "move-result-object v$register"
                else -> "move-result v$register"
            }
            addInstructionsAtControlFlowLabel(index, "$call\n$moveResult")
        }
}
