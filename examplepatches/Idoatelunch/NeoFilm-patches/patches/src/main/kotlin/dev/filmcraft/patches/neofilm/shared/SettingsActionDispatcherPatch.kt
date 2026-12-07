package dev.filmcraft.patches.neofilm.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val SENTINEL_FILMCRAFT_SETTINGS = 98
internal const val SENTINEL_CAMERA_HARDWARE_INFO = 99

private const val SETTINGS_DIALOG_CLASS = "Ldev/filmcraft/extension/neofilm/FilmCraftSettingsDialog;"
private const val CAMERA_INFO_DIALOG_CLASS = "Ldev/filmcraft/extension/neofilm/CameraInfoDialog;"

internal object SettingsAboutCardFingerprint : Fingerprint(
    name = "invoke",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        string("\$this\$SettingsGroupCard"),
        resourceLiteral(ResourceType.STRING, "settings_permissions_title"),
        resourceLiteral(ResourceType.STRING, "settings_check_update_title")
    )
)

internal data class SettingsActionHandles(
    val lambdaCtor: MethodReference,
    val clickableMethod: MethodReference,
    val settingsRowMethod: MethodReference,
    val modifierCompanionField: FieldReference,
    val unitField: FieldReference
)

internal fun resolveSettingsActionHandles(): SettingsActionHandles {
    val aboutMatch = SettingsAboutCardFingerprint
    val insns = aboutMatch.originalMethod.implementation!!.instructions.toList()
    val permIdx = aboutMatch.instructionMatches[1].index
    val updateTitleIdx = aboutMatch.instructionMatches[2].index

    var lambdaCtorRef: MethodReference? = null
    for (i in permIdx until updateTitleIdx) {
        val insn = insns[i]
        if (insn.opcode == Opcode.INVOKE_DIRECT && insn is ReferenceInstruction) {
            val ref = insn.reference as? MethodReference ?: continue
            if (ref.name == "<init>" &&
                ref.parameterTypes.size == 2 &&
                ref.parameterTypes[0] == "Landroid/content/Context;" &&
                ref.parameterTypes[1] == "I"
            ) {
                lambdaCtorRef = ref
                break
            }
        }
    }
    val resolvedLambdaCtor = lambdaCtorRef
        ?: throw PatchException("Could not locate Context action lambda constructor in Settings About card")

    var clickableMethodRef: MethodReference? = null
    for (i in permIdx until updateTitleIdx) {
        val insn = insns[i]
        if ((insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
            insn is ReferenceInstruction
        ) {
            val ref = insn.reference as? MethodReference ?: continue
            val isLegacyClickable = ref.parameterTypes.size == 5 &&
                ref.parameterTypes[1] == "Z" &&
                ref.parameterTypes[2] == "Ljava/lang/String;" &&
                ref.parameterTypes[4] == "I"
            val isModernClickable = ref.parameterTypes.size == 6 &&
                ref.parameterTypes[1] == "Z" &&
                ref.parameterTypes[2] == "Ljava/lang/String;" &&
                ref.parameterTypes[5] == "I"
            if (ref.definingClass.startsWith("Landroidx/compose/foundation/") &&
                (isLegacyClickable || isModernClickable) &&
                ref.returnType == ref.parameterTypes[0]
            ) {
                clickableMethodRef = ref
                break
            }
        }
    }
    val resolvedClickable = clickableMethodRef
        ?: throw PatchException("Could not locate Compose clickable helper in Settings About card")

    var settingsRowRef: MethodReference? = null
    for (i in permIdx until updateTitleIdx) {
        val insn = insns[i]
        if ((insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
            insn is ReferenceInstruction
        ) {
            val ref = insn.reference as? MethodReference ?: continue
            if (ref.parameterTypes.size == 7 &&
                ref.parameterTypes[0] == "Ljava/lang/String;" &&
                ref.parameterTypes[1] == "Ljava/lang/String;" &&
                ref.parameterTypes[5] == "I" &&
                ref.parameterTypes[6] == "I" &&
                ref.returnType == "V"
            ) {
                settingsRowRef = ref
                break
            }
        }
    }
    val resolvedSettingsRow = settingsRowRef
        ?: throw PatchException("Could not locate SettingsRow composable in Settings About card")

    val modifierType = resolvedClickable.parameterTypes[0].toString()
    val modifierPkg = modifierType.substringBeforeLast('/') + "/"
    var modifierCompanionFieldRef: FieldReference? = null
    for (insn in insns) {
        if (insn.opcode == Opcode.SGET_OBJECT && insn is ReferenceInstruction) {
            val ref = insn.reference as? FieldReference ?: continue
            if (ref.definingClass.startsWith(modifierPkg) && ref.type == ref.definingClass) {
                modifierCompanionFieldRef = ref
                break
            }
        }
    }
    val resolvedModifierField = modifierCompanionFieldRef
        ?: throw PatchException("Could not locate Modifier.Companion field in Settings About card")

    var unitFieldRef: FieldReference? = null
    for (i in insns.lastIndex - 1 downTo updateTitleIdx) {
        val insn = insns[i]
        if (insn.opcode == Opcode.SGET_OBJECT &&
            insns[i + 1].opcode == Opcode.RETURN_OBJECT &&
            insn is ReferenceInstruction
        ) {
            unitFieldRef = insn.reference as? FieldReference
            if (unitFieldRef != null) break
        }
    }
    val resolvedUnitField = unitFieldRef
        ?: throw PatchException("Could not locate Unit.INSTANCE field in Settings About card")

    return SettingsActionHandles(
        lambdaCtor = resolvedLambdaCtor,
        clickableMethod = resolvedClickable,
        settingsRowMethod = resolvedSettingsRow,
        modifierCompanionField = resolvedModifierField,
        unitField = resolvedUnitField
    )
}

/**
 * Shared internal patch that installs sentinel handlers (98 = FilmCraft Settings,
 * 99 = Camera Hardware Info) on NeoFilm's Context-capturing Function0 action lambda
 * exactly once so FilmCraft Settings and Camera Hardware Info coexist cleanly.
 */
internal val settingsActionDispatcherPatch = patch {
    dependsOn(neofilmExtensionPatch)

    execute {
        val handles = resolveSettingsActionHandles()
        val lambdaClass = mutableClassDefBy(handles.lambdaCtor.definingClass)
        val lambdaCaseField = lambdaClass.instanceFields.firstOrNull { it.type == "I" }
            ?: throw PatchException("Could not find int switch field on ${lambdaClass.type}")
        val lambdaCtxField = lambdaClass.instanceFields.firstOrNull { it.type == "Landroid/content/Context;" }
            ?: throw PatchException("Could not find Context field on ${lambdaClass.type}")
        val lambdaInvoke = lambdaClass.methods.firstOrNull {
            it.name == "invoke" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;"
        } ?: throw PatchException("Could not find invoke() on ${lambdaClass.type}")

        val unitDesc = "${handles.unitField.definingClass}->${handles.unitField.name}:${handles.unitField.type}"

        lambdaInvoke.addInstructionsWithLabels(
            0,
            """
                iget v0, p0, ${lambdaClass.type}->${lambdaCaseField.name}:I
                const/16 v1, $SENTINEL_FILMCRAFT_SETTINGS
                if-ne v0, v1, :check_camera_info
                iget-object v0, p0, ${lambdaClass.type}->${lambdaCtxField.name}:Landroid/content/Context;
                invoke-static { v0 }, $SETTINGS_DIALOG_CLASS->show(Landroid/content/Context;)V
                sget-object v0, $unitDesc
                return-object v0
                :check_camera_info
                const/16 v1, $SENTINEL_CAMERA_HARDWARE_INFO
                if-ne v0, v1, :original_action
                iget-object v0, p0, ${lambdaClass.type}->${lambdaCtxField.name}:Landroid/content/Context;
                invoke-static { v0 }, $CAMERA_INFO_DIALOG_CLASS->show(Landroid/content/Context;)V
                sget-object v0, $unitDesc
                return-object v0
                :original_action
                nop
            """
        )
    }
}
