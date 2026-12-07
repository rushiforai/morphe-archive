package app.zaxor.patches.maps.car

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

private const val EV_BATTERY_EXT = "Lapp/zaxor/extension/maps/MapsEvBatteryIcon;"
private const val INFO_TITLE = "BatteryOnArrivalInfo(icon="
private const val PERCENT_TEXT = ", percentText="
private const val CHAR_SEQ = "Ljava/lang/CharSequence;"
private const val OBJECT = "Ljava/lang/Object;"
private const val DRAWABLE_OF_CONTEXT = "(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;"

private fun Instruction.strOf(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.fldOf(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Instruction.mthOf(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.regsOf(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is ThreeRegisterInstruction -> listOf(registerA, registerB, registerC)
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}

private fun Instruction.writesReg(reg: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val a = (this as? OneRegisterInstruction)?.registerA ?: return false
    return a == reg || (opcode.setsWideRegister() && a + 1 == reg)
}

private fun fieldAfterLabel(toString: List<Instruction>, owner: String, label: String): FieldReference {
    val at = toString.indexOfFirst { it.strOf()?.let { s -> s == label || s.startsWith(label) } == true }
    if (at < 0) throw PatchException("$owner.toString lacks '$label'")
    return toString.drop(at + 1).firstOrNull {
        it.opcode == Opcode.IGET_OBJECT && it.fldOf()?.definingClass == owner
    }?.fldOf() ?: throw PatchException("$owner.toString reads no field after '$label'")
}

private fun paramReg(method: Method, paramIndex: Int): Int {
    val sizes = method.parameterTypes.map { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    val first = method.implementation!!.registerCount - sizes.sum() - 1
    return first + 1 + sizes.take(paramIndex).sum()
}

private fun landsAtZero(code: List<Instruction>, index: Int, branch: OffsetInstruction): Boolean {
    if (branch.opcode in setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA)) return false
    val pos = code.take(index).sumOf { it.codeUnits }
    return pos + branch.codeOffset == 0
}

/**
 * Opt-in EV Arrival Battery Pill: replaces Maps' side-by-side upright battery icon + percentage
 * text in BatteryOnArrivalInfo with a compact color-coded horizontal battery pill showing the
 * percentage inside (green >= 50%, amber 20-49%, red < 20%). Toggleable in Customization Hub.
 * Adapted from fangkampanat/google-maps-automotive-patches (GPL-3.0).
 */
@Suppress("unused")
val evBatteryIconPatch = bytecodePatch(
    name = "EV arrival battery icon",
    description = "Draws EV arrival battery estimates as a color-coded horizontal battery pill with " +
        "the percentage inside (green, amber, or red by level). Toggleable in Customization.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch, applicationStartHookPatch)

    execute {
        val log = Logger.getLogger("app.zaxor.patches.maps.car.EvBatteryIconPatch")

        val infoClasses = mutableListOf<ClassDef>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type)) return@classDefForEach
            if (cls.methods.any { m -> m.implementation?.instructions?.any { it.strOf()?.startsWith(INFO_TITLE) == true } == true }) {
                infoClasses += cls
            }
        }
        val info = infoClasses.singleOrNull()
            ?: throw PatchException("Expected one BatteryOnArrivalInfo class, found ${infoClasses.size}")

        val toString = info.methods.singleOrNull {
            it.name == "toString" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
        }?.implementation?.instructions?.toList()
            ?: throw PatchException("${info.type} missing toString()")
        val iconField = fieldAfterLabel(toString, info.type, INFO_TITLE)
        val textField = fieldAfterLabel(toString, info.type, PERCENT_TEXT)
        if (textField.type != CHAR_SEQ || iconField == textField) {
            throw PatchException("${info.type} percentText $textField invalid")
        }

        val drawableValue = classDefByOrNull(iconField.type)
            ?: throw PatchException("Icon drawable type ${iconField.type} missing")
        if (!AccessFlags.ABSTRACT.isSet(drawableValue.accessFlags) || drawableValue.methods.none {
                AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.parameterTypes.size == 1 &&
                    "(${it.parameterTypes[0]})${it.returnType}" == DRAWABLE_OF_CONTEXT
            }
        ) {
            throw PatchException("${iconField.type} is not an abstract $DRAWABLE_OF_CONTEXT")
        }

        val ctorDef = info.methods.filter { it.name == "<init>" }.singleOrNull()
            ?: throw PatchException("Expected one ${info.type} constructor")
        val params = ctorDef.parameterTypes.map(CharSequence::toString)
        if (params.size < 2 || params[0] != iconField.type || params[1] != CHAR_SEQ) {
            throw PatchException("${info.type}.<init> signature mismatch: $params")
        }
        val code = ctorDef.implementation?.instructions?.toList()
            ?: throw PatchException("${info.type}.<init> has no code")
        val iconReg = paramReg(ctorDef, 0)
        val textReg = paramReg(ctorDef, 1)
        if (textReg != iconReg + 1) {
            throw PatchException("${info.type}.<init> icon v$iconReg and text v$textReg not adjacent")
        }

        fun verifyDirectStore(reg: Int, field: FieldReference) {
            val stores = code.indices.filter {
                code[it].opcode == Opcode.IPUT_OBJECT && code[it].fldOf() == field &&
                    (code[it] as TwoRegisterInstruction).registerA == reg
            }
            val at = stores.singleOrNull()
                ?: throw PatchException("$ctorDef stores v$reg into $field ${stores.size} times")
            val overwritten = code.indices.firstOrNull { code[it].writesReg(reg) } ?: code.size
            val uses = (0 until overwritten).filter { reg in code[it].regsOf() }
            if (uses != listOf(at)) {
                throw PatchException("$ctorDef uses v$reg at $uses instead of solely storing $field at $at")
            }
        }
        verifyDirectStore(iconReg, iconField)
        verifyDirectStore(textReg, textField)
        if (code.indices.any { (code[it] as? OffsetInstruction)?.let { br -> landsAtZero(code, it, br) } == true }) {
            throw PatchException("Branch lands on index 0 of $ctorDef")
        }

        // Verify equals compares icon null-safely
        val equals = info.methods.singleOrNull {
            it.name == "equals" && it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf(OBJECT)
        } ?: throw PatchException("${info.type} missing equals")
        val eqCode = equals.implementation!!.instructions.toList()
        val eqReads = eqCode.indices.filter { eqCode[it].opcode == Opcode.IGET_OBJECT && eqCode[it].fldOf() == iconField }
        if (eqReads.size != 2 || eqReads[1] != eqReads[0] + 1) {
            throw PatchException("${info.type}.equals icon reads unexpected: $eqReads")
        }
        val eqPair = eqReads.map { (eqCode[it] as TwoRegisterInstruction).registerA }
        val eqTest = eqCode.getOrNull(eqReads[1] + 1)
        val eqCallee = eqTest?.mthOf()
        if (eqTest?.opcode != Opcode.INVOKE_STATIC || eqTest.regsOf() != eqPair ||
            eqCallee?.returnType != "Z" || eqCallee.parameterTypes.map(CharSequence::toString) != listOf(OBJECT, OBJECT)
        ) {
            throw PatchException("${info.type}.equals does not compare icon null-safely")
        }

        // Make hashCode null-safe for null icon
        val hashDef = info.methods.singleOrNull {
            it.name == "hashCode" && it.parameterTypes.isEmpty() && it.returnType == "I"
        } ?: throw PatchException("${info.type} missing hashCode")
        val hashCode = hashDef.implementation!!.instructions.toList()
        val hashRead = hashCode.indices.filter {
            hashCode[it].opcode == Opcode.IGET_OBJECT && hashCode[it].fldOf() == iconField
        }.singleOrNull() ?: throw PatchException("${info.type}.hashCode icon read ambiguous")
        val hashReg = (hashCode[hashRead] as TwoRegisterInstruction).registerA
        val hashCall = hashCode.getOrNull(hashRead + 1)
        val hashCallee = hashCall?.mthOf()
        if (hashCall?.opcode != Opcode.INVOKE_VIRTUAL || hashCall.regsOf() != listOf(hashReg) ||
            hashCallee?.name != "hashCode" || hashCallee.parameterTypes.isNotEmpty() ||
            hashCallee.returnType != "I" || hashReg > 15
        ) {
            throw PatchException("${info.type}.hashCode does not invoke hashCode() on icon")
        }

        val mutableInfo = mutableClassDefBy(info.type)
        mutableInfo.methods.single {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == params
        }.addInstructions(
            0,
            """
                invoke-static/range { v$iconReg .. v$textReg }, $EV_BATTERY_EXT->arrivalText($OBJECT$CHAR_SEQ)$CHAR_SEQ
                move-result-object v$textReg
                invoke-static/range { v$iconReg .. v$textReg }, $EV_BATTERY_EXT->arrivalIcon($OBJECT$CHAR_SEQ)$OBJECT
                move-result-object v$iconReg
                check-cast v$iconReg, ${iconField.type}
            """.trimIndent(),
        )
        mutableInfo.methods.single {
            it.name == "hashCode" && it.parameterTypes.isEmpty() && it.returnType == "I"
        }.replaceInstruction(
            hashRead + 1,
            "invoke-static { v$hashReg }, Ljava/util/Objects;->hashCode(Ljava/lang/Object;)I",
        )

        markZaxorPatched("evBatteryIconPatched")
        log.info("EvBatteryIcon: hooked ${info.type}.<init> and null-safe hashCode")
    }
}
