package app.mapsvoice.patches.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.string
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.logging.Logger

// "BYD Settings" (named as in the Maps bundle): one row in Files' Settings, in Other above About, for all of
// this bundle's Files patches with settings. Each such patch calls addToBydSettings with its settings class: that
// turns the class's patched() on, so the list lists it, and the first one adds the row.
//
// Files builds its Settings rows with AndroidX Preference, minified (1.13458: E setKey, I setTitle, n setSummary,
// D setIcon, o the click listener frk, W addPreference), so the row is built with the calls Files itself makes for its
// About row, found here.

private const val HUB = "Lapp/mapsvoice/extension/settings/BydSettings;"
private const val HUB_TITLE = "BYD Settings"
private const val PREFERENCE = "Landroidx/preference/Preference;"
private const val CONTEXT = "Landroid/content/Context;"
private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
private const val ROW_KEY = "MAPSVOICE_BYD_SETTINGS_PREF_KEY"
private val logger = Logger.getLogger("app.mapsvoice.patches.settings.BydSettingsRow")

/** Settings' builder (lli): its last section, Other, ends with the About row. */
internal object SettingsScreenFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("ABOUT_FILES_PREF_KEY"),
        string("About Files Go preference clicked"),
    ),
)

internal fun addToBydSettings(settingsClass: String) {
    turnOn(settingsClass)
    if (turnOn(HUB)) addSettingsRow()
}

/** Makes [type]'s patched() return true; false if it already did. */
private fun turnOn(type: String): Boolean {
    val method = mutableClassDefBy(type).methods.firstOrNull {
        it.name == "patched" && it.parameterTypes.isEmpty() && it.returnType == "Z"
    } ?: throw PatchException("$type has no patched()")
    val first = method.implementation!!.instructions.first()
    if (first.opcode == Opcode.CONST_4 && (first as NarrowLiteralInstruction).narrowLiteral == 1) return false
    method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    return true
}

private fun Instruction.method() = getReference<MethodReference>()
private fun MethodReference.params() = parameterTypes.map(CharSequence::toString)
private fun MethodReference.smali() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
private fun FieldReference.smali() = "$definingClass->$name:$type"

/** A call on the row (its register first): `row.name(params)`, returning V. */
private fun Instruction.isRowCall(row: Int, params: List<String>): Boolean {
    val call = method() ?: return false
    return opcode == Opcode.INVOKE_VIRTUAL && this is FiveRegisterInstruction && registerC == row &&
        call.returnType == "V" && call.params() == params
}

private fun addSettingsRow() {
    val method = SettingsScreenFingerprint.method
    val code = method.instructions.toList()
    fun fail(what: String): Nothing = throw PatchException("$HUB_TITLE: $what in $method")

    // The About row, as Files builds it:
    //   new-instance vRow, Preference; invoke-direct { vRow, vContext, vNull }, <init>(Context, AttributeSet)
    //   setPersistent-like T(); const-string "ABOUT_FILES_PREF_KEY"; E(key); I(title)
    //   iget-boolean y (icon space); D(icon); iput-object listener, o; vCategory.W(vRow)
    val keyAt = code.indexOfFirst {
        it.opcode == Opcode.CONST_STRING && it.getReference<StringReference>()?.string == "ABOUT_FILES_PREF_KEY"
    }.takeIf { it >= 0 } ?: fail("no About row")
    val newAt = (keyAt - 1 downTo 0).firstOrNull {
        code[it].opcode == Opcode.NEW_INSTANCE && code[it].getReference<TypeReference>()?.type == PREFERENCE
    } ?: fail("no About row created")
    val row = (code[newAt] as OneRegisterInstruction).registerA
    val initAt = (newAt + 1 until keyAt).firstOrNull {
        code[it].opcode == Opcode.INVOKE_DIRECT && code[it].method()?.name == "<init>" &&
            (code[it] as FiveRegisterInstruction).registerC == row
    } ?: fail("no About row constructor")
    val init = code[initAt].method()!!
    if (init.params() != listOf(CONTEXT, "Landroid/util/AttributeSet;")) fail("unexpected Preference constructor $init")
    val contextRegister = (code[initAt] as FiveRegisterInstruction).registerD
    val unsaved = (initAt + 1 until keyAt).firstNotNullOfOrNull { i ->
        code[i].takeIf { it.isRowCall(row, emptyList()) }?.method()
    }
    val setKey = (keyAt + 1 until code.size).firstNotNullOfOrNull { i ->
        code[i].takeIf { it.isRowCall(row, listOf("Ljava/lang/String;")) }?.method()
    } ?: fail("no setKey on the About row")
    val clickAt = (keyAt + 1 until code.size).firstOrNull { i ->
        code[i].opcode == Opcode.IPUT_OBJECT && (code[i] as TwoRegisterInstruction).registerB == row &&
            code[i].getReference<FieldReference>()?.definingClass == PREFERENCE
    } ?: fail("no click listener on the About row")
    val click = code[clickAt].getReference<FieldReference>()!!
    val addAt = (clickAt + 1 until code.size).firstOrNull { i ->
        val call = code[i].method() ?: return@firstOrNull false
        code[i].opcode == Opcode.INVOKE_VIRTUAL && (code[i] as FiveRegisterInstruction).let {
            it.registerCount == 2 && it.registerD == row
        } && call.params() == listOf(PREFERENCE)
    } ?: fail("About row not added")
    val add = code[addAt].method()!!
    val category = (code[addAt] as FiveRegisterInstruction).registerC
    val setTitle = (keyAt + 1 until clickAt).firstNotNullOfOrNull { i ->
        code[i].takeIf { it.isRowCall(row, listOf(CHAR_SEQUENCE)) }?.method()
    } ?: fail("no setTitle on the About row")
    val iconShown = (keyAt + 1 until clickAt).firstNotNullOfOrNull { i ->
        if (code[i].opcode == Opcode.IGET_BOOLEAN && (code[i] as TwoRegisterInstruction).registerB == row) {
            code[i].getReference<FieldReference>()
        } else null
    }
    val setIcon = (keyAt + 1 until clickAt).firstNotNullOfOrNull { i ->
        code[i].takeIf { it.isRowCall(row, listOf("I")) }?.method()
    }
    // setSummary: Files' other rows call it on Preference; the other (CharSequence)V setter than setTitle.
    val setSummary = code.firstNotNullOfOrNull { instruction ->
        val call = instruction.method() ?: return@firstNotNullOfOrNull null
        call.takeIf {
            instruction.opcode == Opcode.INVOKE_VIRTUAL && it.definingClass == PREFERENCE && it.returnType == "V" &&
                it.params() == listOf(CHAR_SEQUENCE) && it.name != setTitle.name
        }
    } ?: fail("no setSummary")

    val icon = listOf("quantum_gm_ic_settings_vd_theme_24").firstNotNullOfOrNull {
        runCatching { resourceId(ResourceType.DRAWABLE, it).toInt() }.getOrNull()
    }
    val iconCode = if (icon != null && iconShown != null && setIcon != null) {
        """
            iget-boolean v1, v0, ${iconShown.smali()}
            if-eqz v1, :no_icon
            const v1, $icon
            invoke-virtual { v0, v1 }, ${setIcon.smali()}
            :no_icon
        """
    } else ""

    // BydSettings.addRow(category, context): the row as Files' About row is built, with BydSettings' title, summary
    // and click listener.
    val categoryType = add.definingClass
    val helper = ImmutableMethod(
        HUB, "addRow",
        listOf(ImmutableMethodParameter(categoryType, null, null), ImmutableMethodParameter(CONTEXT, null, null)),
        "V", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null, null, MutableMethodImplementation(4),
    ).toMutable().apply {
        addInstructionsWithLabels(
            0,
            """
                new-instance v0, $PREFERENCE
                const/4 v1, 0x0
                invoke-direct { v0, p1, v1 }, ${init.smali()}
                ${unsaved?.let { "invoke-virtual { v0 }, ${it.smali()}" } ?: ""}
                const-string v1, "$ROW_KEY"
                invoke-virtual { v0, v1 }, ${setKey.smali()}
                invoke-static { p1 }, $HUB->title($CONTEXT)$CHAR_SEQUENCE
                move-result-object v1
                invoke-virtual { v0, v1 }, ${setTitle.smali()}
                invoke-static { p1 }, $HUB->summary($CONTEXT)$CHAR_SEQUENCE
                move-result-object v1
                invoke-virtual { v0, v1 }, ${setSummary.smali()}
                $iconCode
                const-class v1, ${click.type}
                invoke-static { p1, v1 }, $HUB->clickListener(${CONTEXT}Ljava/lang/Class;)Ljava/lang/Object;
                move-result-object v1
                check-cast v1, ${click.type}
                iput-object v1, v0, ${click.smali()}
                invoke-virtual { p0, v0 }, ${add.smali()}
                return-void
            """,
        )
    }
    mutableClassDefBy(HUB).methods.add(helper)

    // Called just before Files adds its About row, so the row sits above it.
    val call = "$HUB->addRow($categoryType$CONTEXT)V"
    if (category < 16 && contextRegister < 16) {
        method.addInstructions(addAt, "invoke-static { v$category, v$contextRegister }, $call")
    } else {
        val free = method.getFreeRegisterProvider(addAt, 2, category, contextRegister, row)
        val a = free.getFreeRegister4Bit()
        val b = free.getFreeRegister4Bit()
        method.addInstructions(
            addAt,
            """
                move-object/from16 v$a, v$category
                move-object/from16 v$b, v$contextRegister
                invoke-static { v$a, v$b }, $call
            """,
        )
    }
    logger.info("$HUB_TITLE: Settings row added (category v$category, context v$contextRegister)")
}
