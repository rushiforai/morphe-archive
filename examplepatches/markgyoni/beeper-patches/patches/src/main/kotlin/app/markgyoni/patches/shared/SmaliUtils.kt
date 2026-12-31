package app.markgyoni.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

internal fun MethodReference.toSmali() =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

internal fun FieldReference.toSmali() = "$definingClass->$name:$type"

internal fun String.toSmaliString() = buildString {
    for (char in this@toSmaliString) {
        when (char) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            else -> append(char)
        }
    }
}

internal fun Long.toSmaliInt(): String {
    if (this !in 0..Int.MAX_VALUE) throw PatchException("Unexpected resource id: $this")
    return "0x" + toString(16)
}

/** Replaces the placeholder method [name] with [smali], which can use [locals] registers from v0. */
internal fun MutableClass.fillPlaceholder(name: String, locals: Int, smali: String) {
    val placeholder = methods.singleOrNull { it.name == name }
        ?: throw PatchException("$type has no single $name method")
    val parameterRegisters = placeholder.parameterTypes.sumOf {
        (if (it.toString() == "J" || it.toString() == "D") 2 else 1).toInt()
    } + if (AccessFlags.STATIC.isSet(placeholder.accessFlags)) 0 else 1

    val filled = ImmutableMethod(
        type,
        name,
        placeholder.parameters,
        placeholder.returnType,
        placeholder.accessFlags,
        null,
        null,
        ImmutableMethodImplementation(locals + parameterRegisters, emptyList(), null, null),
    ).toMutable().apply { addInstructions(0, smali) }
    methods.remove(placeholder)
    methods.add(filled)
}

/** Runs [smali] at the start of the method, but only while the setting [key] is on. It must return. */
internal fun MutableMethod.returnEarlyIfEnabled(key: String, smali: String = "return-void") {
    val parameterRegisters = parameterTypes.sumOf {
        (if (it.toString() == "J" || it.toString() == "D") 2 else 1).toInt()
    } + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    if (implementation!!.registerCount <= parameterRegisters) {
        throw PatchException("${toSmali()} has no free register")
    }

    addInstructionsWithLabels(
        0,
        """
            const-string v0, "$key"
            invoke-static { v0 }, $SETTINGS_CLASS->isEnabled(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :morphe_setting_off
            $smali
        """,
        ExternalLabel("morphe_setting_off", getInstruction(0)),
    )
}

internal const val SETTINGS_CLASS = "Lapp/markgyoni/extension/beeper/settings/Settings;"


/**
 * The feature flags repository of Beeper: it holds a cell for every plan feature, and rewrites the
 * cells when the flags of the account arrive. Its name is obfuscated.
 */
internal object FeatureFlagsFingerprint : Fingerprint(
    definingClass = "Lrw5;",
    name = "f",
    returnType = "V",
    parameters = listOf(),
)

/**
 * Finds where the value of the [cellName] flag cell is written in the feature flags update.
 *
 * @return the index to change that value at, right before the instruction that writes the cell,
 * and the register that holds the value there: `registerC` for the boolean cells (`zn5.C` keeps the
 * value first) and `registerE` for the limit cell (`bbf.m` keeps it last). A 35c call exposes its
 * three register arguments as `registerC`, `registerD` and `registerE`, in order.
 *
 * The write is returned, not the cell read before it, because the branches that parse the flag jump
 * forward to the read, and adding instructions before an instruction a branch points to leaves the
 * branch on the read, jumping over the added instructions. Between the read and the write the value
 * register already holds the flag, and only the write consumes it.
 */
internal fun BytecodePatchContext.featureFlagCellWrite(cellName: String): Pair<Int, Int> {
    val method = FeatureFlagsFingerprint.method
    val instructions = method.instructions
    val cellIndex = instructions.indexOfFirst {
        it.opcode == Opcode.IGET_OBJECT &&
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.let { reference ->
                reference.definingClass == "Lrw5;" && reference.name == cellName
            } == true
    }
    if (cellIndex < 0) throw PatchException("The feature flags update does not read the $cellName cell")

    val writeIndex = (cellIndex + 1 until instructions.size).firstOrNull { index ->
        val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        reference != null &&
            ((reference.definingClass == "Lzn5;" && reference.name == "C") ||
                (reference.definingClass == "Lbbf;" && reference.name == "m"))
    } ?: throw PatchException("No write follows the read of the $cellName cell")

    val write = instructions[writeIndex] as? Instruction35c
        ?: throw PatchException("Unexpected write of the $cellName cell")
    if (write.registerCount != 3) throw PatchException("Unexpected write of the $cellName cell")
    val reference = (instructions[writeIndex] as ReferenceInstruction).reference as MethodReference
    // zn5.C(value, cell, cause) keeps the value first, and bbf.m(cause, value) keeps it last.
    val register = if (reference.definingClass == "Lzn5;") write.registerC else write.registerE
    return writeIndex to register
}

/**
 * The Preferences row group of the Incognito section header. The header is drawn with two hard-coded
 * flags; its second flag controls the blue "+ Plus" pill. The resource id of
 * `pref_category_incognito` pins the call site, so only the Incognito header is touched.
 */
internal object IncognitoSectionFingerprint : Fingerprint(
    definingClass = "Lua1;",
    name = "c",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
)

private const val INCOGNITO_SECTION_TITLE_RES = 0x7f120822L

/**
 * Hides the "+ Plus" pill of the Incognito section when the Incognito patch setting is on.
 *
 * The header passes a literal true for the pill and never asks the account plan, so the billing
 * patches cannot turn it off. The second boolean argument of the header call is the pill flag; it
 * is replaced with `!Settings.isEnabled("incognito_mode")` right before the call. Adding the
 * instructions more than once is harmless: this method is only reached from the Incognito patch.
 */
internal fun MutableMethod.hideIncognitoSectionBadge() {
    val instructions = instructions
    if (instructions.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference != null && reference.definingClass == SETTINGS_CLASS
        }
    ) {
        return
    }

    val titleIndex = instructions.indexOfFirst { instruction ->
        (instruction as? NarrowLiteralInstruction)?.narrowLiteral?.toLong() == INCOGNITO_SECTION_TITLE_RES
    }
    if (titleIndex < 0) throw PatchException("The Preferences header no longer reads the Incognito title")

    val callIndex = (titleIndex + 1 until instructions.size).firstOrNull { index ->
        val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        reference != null && reference.definingClass == "Lwcl;" && reference.name == "a"
    } ?: throw PatchException("The Incognito section header no longer calls the section header")

    val call = instructions[callIndex] as? Instruction3rc
        ?: throw PatchException("The Incognito section header is not a range call")
    // (title, showPlus, showLocked, ...): the pill flag is the third register of the range.
    val flagRegister = call.startRegister + 2
    addInstructions(
        callIndex,
        """
            const-string v$flagRegister, "incognito_mode"
            invoke-static { v$flagRegister }, $SETTINGS_CLASS->isEnabled(Ljava/lang/String;)Z
            move-result v$flagRegister
            xor-int/lit8 v$flagRegister, v$flagRegister, 0x1
        """,
    )
}

/**
 * The trailing "+ Plus" badge of the App Icon row in Settings. The row builds this lambda with index
 * 1; the index is what distinguishes the badge from the other lambda in the same class.
 */
internal object AppIconBadgeFingerprint : Fingerprint(
    definingClass = "Lkpc;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
)

/**
 * Hides the "+ Plus" badge of the App Icon settings row when the App Icon patch setting is on.
 *
 * The row's badge lambda returns early without composing the pill. The other lambda in the same
 * class has index 0 and is left untouched.
 */
internal fun MutableMethod.hideAppIconBadgeWhenEnabled() {
    val instructions = instructions
    if (instructions.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference != null && reference.definingClass == SETTINGS_CLASS
        }
    ) {
        return
    }

    // Index 1 is the badge lambda; index 0 belongs to another row. v1 holds the lambda index and
    // v2/v3 are free at the entry before the original setup overwrites them.
    addInstructionsWithLabels(
        2,
        """
            const/4 v3, 1
            if-ne v1, v3, :morphe_badge_keep
            const-string v3, "custom_app_icon"
            invoke-static { v3 }, $SETTINGS_CLASS->isEnabled(Ljava/lang/String;)Z
            move-result v3
            if-eqz v3, :morphe_badge_keep
            sget-object v2, Lorg;->a:Lorg;
            return-object v2
        """,
        ExternalLabel("morphe_badge_keep", getInstruction(2)),
    )
}
