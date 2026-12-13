package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * #197: Message storage lists "Turn off secure storage" (backup on) or "Delete secure storage" (backup off but still
 * stored) under "Manage secure storage". 590 hides that whole section, and Turn off with it, while a server flag is on
 * (the page state's boolean set from MobileConfig 0x2081032f01551c27), unless a second state flag lets it through. The
 * rows' tap actions don't read the flag: each opens Messenger's own confirmation, which does the work.
 *
 * The page's render method reads the flag once into a register, branches on it for the section, and branches on the
 * same register again right before Turn off. With the switch on, the read is answered "off", so both branches show
 * what the page shows to accounts without the flag.
 */
internal const val SECURE_STORAGE_ROWS = "secure_storage_rows"
internal const val SECURE_STORAGE_ROWS_CALL = "$SETTINGS->secureStorageHidden(I)Z"

/**
 * The titles "Manage secure storage", "Turn off secure storage" and "Delete secure storage" in 590's string packs.
 * 348023504's pack numbers all three three higher than the other builds'.
 */
private val SECURE_STORAGE_TITLES = setOf(
    Triple(0x7f1417b2, 0x7f1417cf, 0x7f1417a3),
    Triple(0x7f1417b5, 0x7f1417d2, 0x7f1417a6),
)

/** Where the flag is read: the read's index, the register it lands in, and the titles that proved the page. */
internal class SecureStorageSite(val read: Int, val flag: Int, val titles: Triple<Int, Int, Int>)

private fun Instruction.storageRegister() = (this as? OneRegisterInstruction)?.registerA

private fun Instruction.storageLiteral() = (this as? NarrowLiteralInstruction)?.narrowLiteral

private fun Instruction.isGoto() = opcode == Opcode.GOTO || opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32

/** A boolean field read of the object in [owner] into a register other than [not], or null. */
private fun Instruction.storageFlagRead(owner: Int, not: Int = -1): Int? {
    if (opcode != Opcode.IGET_BOOLEAN) return null
    val read = this as TwoRegisterInstruction
    return read.registerA.takeIf { read.registerB == owner && it != not && it != owner }
}

/** A section title: the title load, then a one-int call on another register that sets it, then the row's own title. */
private fun List<Instruction>.storageTitles(at: Int): Pair<Int, Int>? {
    if (at < 0 || at + 2 > lastIndex) return null
    val (title, set, row) = subList(at, at + 3)
    if (title.opcode != Opcode.CONST || row.opcode != Opcode.CONST) return null
    val register = title.storageRegister()!!
    if (row.storageRegister() != register || set.opcode != Opcode.INVOKE_VIRTUAL) return null
    val call = (set as ReferenceInstruction).reference as? MethodReference ?: return null
    val args = set as FiveRegisterInstruction
    if (call.returnType != "V" || call.parameterTypes.map { it.toString() } != listOf("I") || args.registerCount != 2 ||
        args.registerD != register || args.registerC == register) return null
    return title.storageLiteral()!! to row.storageLiteral()!!
}

/**
 * The flag read in the page's render method: the read, a branch on it to the section, a second flag that also lets the
 * section through, and a jump past the section. At the section: a third flag picks Turn off or Delete, and Turn off is
 * skipped again while the first register holds the flag. Null for anything else.
 */
internal fun Method.secureStorageSite(): SecureStorageSite? {
    if (name != "render" || AccessFlags.STATIC.isSet(accessFlags) || returnType == "V" || parameterTypes.size != 1) return null
    val code = implementation?.instructions?.toList() ?: return null
    val sites = code.indices.mapNotNull { at ->
        if (at + 4 > code.lastIndex || code[at].opcode != Opcode.IGET_BOOLEAN) return@mapNotNull null
        val owner = (code[at] as TwoRegisterInstruction).registerB
        val flag = code[at].storageFlagRead(owner) ?: return@mapNotNull null
        val (onFlag, other, onOther, skip) = code.subList(at + 1, at + 5)
        if (onFlag.opcode != Opcode.IF_EQZ || onFlag.storageRegister() != flag) return@mapNotNull null
        val second = other.storageFlagRead(owner, flag) ?: return@mapNotNull null
        if (onOther.opcode != Opcode.IF_NEZ || onOther.storageRegister() != second || !skip.isGoto()) return@mapNotNull null
        val section = code.branchTarget(at + 1)
        if (section < 0 || code.branchTarget(at + 3) != section) return@mapNotNull null
        val past = code.branchTarget(at + 4)
        if (section + 3 > code.lastIndex) return@mapNotNull null
        code[section].storageFlagRead(owner, flag) ?: return@mapNotNull null
        val state = code[section].storageRegister()!!
        val (onState, again) = code.subList(section + 1, section + 3)
        if (onState.opcode != Opcode.IF_EQZ || onState.storageRegister() != state) return@mapNotNull null
        if (again.opcode != Opcode.IF_NEZ || again.storageRegister() != flag || code.branchTarget(section + 2) != past) return@mapNotNull null
        val (manage, turnOff) = code.storageTitles(section + 3) ?: return@mapNotNull null
        // Delete's side loads its own lines first, then sets the same section title and adds its row.
        val delete = code.branchTarget(section + 1)
        if (delete < 0) return@mapNotNull null
        val deleteTitles = (delete..minOf(delete + 16, code.lastIndex)).firstNotNullOfOrNull { i ->
            code.storageTitles(i)?.takeIf { it.first == manage }
        } ?: return@mapNotNull null
        val titles = Triple(manage, turnOff, deleteTitles.second)
        if (titles !in SECURE_STORAGE_TITLES) return@mapNotNull null
        SecureStorageSite(at, flag, titles)
    }
    val site = sites.singleOrNull() ?: return null
    return site.takeIf { it.read + 1 !in jumpTargets() }
}

internal val secureStorageRenders = methodCheck { _, method -> method.secureStorageSite() != null }

/** The page's render method, taken only while exactly one method has its shape. */
internal fun findSecureStorageRows(classes: Iterable<ClassDef>): List<Method> =
    listOfNotNull(secureStorageRenders.methods(classes).singleOrNull())

private fun secureStorageChanged(method: Method): Nothing =
    throw PatchException("Messenger controls: the Message storage page's ${method.hookId()} no longer matches the tested build")

internal fun Method.validateSecureStorageRows() {
    secureStorageSite() ?: secureStorageChanged(this)
}

/**
 * Right after the read, the flag goes through the switch: on, it reads as off for both of the page's checks. The read
 * is an iget-boolean, whose register always fits the four bits a plain invoke takes.
 */
internal fun MutableMethod.injectSecureStorageRows() {
    val site = secureStorageSite() ?: secureStorageChanged(this)
    addInstructions(
        site.read + 1,
        """
            invoke-static {v${site.flag}}, $SECURE_STORAGE_ROWS_CALL
            move-result v${site.flag}
        """.trimIndent(),
    )
}
