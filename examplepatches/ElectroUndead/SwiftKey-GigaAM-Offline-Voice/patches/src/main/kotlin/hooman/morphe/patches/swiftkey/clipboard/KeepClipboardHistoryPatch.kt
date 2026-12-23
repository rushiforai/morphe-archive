package hooman.morphe.patches.swiftkey.clipboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility

// The item class is R8-renamed per release (Lu90/v; in 9.13.19.3, Lw90/v; in
// 9.13.21.4); the toString() field labels are the stable anchor. The class name
// is derived from the expiry method's own defining class in execute{}.
private val clipboardItemClass = Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("LocalClipboardItem(text=", ", isAutoAdded=", ", isPinned="),
)
private val clipboardExpiry = Fingerprint(
    classFingerprint = clipboardItemClass,
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("J"),
)
private val clipboardOrdering = Fingerprint(
    classFingerprint = clipboardItemClass,
    name = "compareTo",
    returnType = "I",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("other"),
)

/**
 * Original Microsoft 9.13.19.3 ARM64 APK inspected 2026-11-10.
 * LocalClipboardItem.b(now) is the age predicate used by save-time cleanup.
 * Keep the surrounding cleanup: it also implements explicit user deletion.
 * The local ArrayList and sk_clipboard.json reader/writer have no count cap.
 */
@Suppress("unused")
val keepClipboardHistoryPatch = bytecodePatch(
    name = "Keep clipboard history forever",
    description = "Keeps local clipboard entries for longer than one hour until you delete them yourself. Pinning and manual deletion are preserved, and sorting of entries after weeks is fixed. No artificial limit on the number of entries is added; storage and memory are finite. It does not extend cloud clipboard history or restore already expired entries.",
) {
    compatibleWith(swiftKeyCompatibility)
    execute {
        // Validate BOTH methods before changing either.
        val expiry = clipboardExpiry.method
        val ordering = clipboardOrdering.method
        val age = expiry.instructions.toList()
        val order = ordering.instructions.toList()
        fun referenceAt(index: Int) = (age.getOrNull(index) as? ReferenceInstruction)?.reference?.toString()
        fun fieldAt(list: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>, index: Int) =
            (list.getOrNull(index) as? ReferenceInstruction)?.reference as? FieldReference
        fun methodAt(list: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>, index: Int) =
            (list.getOrNull(index) as? ReferenceInstruction)?.reference as? MethodReference
        // Structural shape instead of pinned R8 names: the time-provider cluster
        // (Ltm0/* in 9.13.19.3, Lxm0/* in 9.13.21.4) and the item class are derived
        // from the expiry method itself. Field letters g/h/d survive R8 in both
        // releases, but we check owner+type rather than the literal field string.
        val clip = expiry.definingClass
        val singletonHolder = fieldAt(age, 0)
        val clock = fieldAt(age, 1)
        val clockOffset = methodAt(age, 3)
        val now = methodAt(age, 5)
        val timeField = fieldAt(age, 8)
        val pinnedField = fieldAt(age, 15)
        val autoField = fieldAt(age, 17)
        val expiryShapeOk = singletonHolder != null && clock != null && clockOffset != null && now != null &&
            clockOffset.name == "o" && clockOffset.returnType == "J" &&
            clockOffset.parameterTypes.map(CharSequence::toString) == listOf("I", clock.type) &&
            now.name == "d" && now.returnType == "J" &&
            now.parameterTypes.map(CharSequence::toString) == listOf("J") &&
            now.definingClass == singletonHolder.definingClass &&
            timeField != null && timeField.definingClass == clip && timeField.type == "J" &&
            pinnedField != null && pinnedField.definingClass == clip && pinnedField.type == "Z" &&
            autoField != null && autoField.definingClass == clip && autoField.type == "Z"
        val orderTimeA = fieldAt(order, 14)
        val orderTimeB = fieldAt(order, 15)
        fun sameField(a: FieldReference?, b: FieldReference?) =
            a != null && b != null && a.definingClass == b.definingClass && a.name == b.name && a.type == b.type
        if (age.map { it.opcode } != listOf(
                Opcode.SGET_OBJECT, Opcode.SGET_OBJECT, Opcode.CONST_4, Opcode.INVOKE_STATIC,
                Opcode.MOVE_RESULT_WIDE, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_WIDE,
                Opcode.SUB_LONG_2ADDR, Opcode.IGET_WIDE, Opcode.CMP_LONG, Opcode.CONST_4,
                Opcode.IF_GEZ, Opcode.MOVE, Opcode.GOTO, Opcode.MOVE, Opcode.IGET_BOOLEAN,
                Opcode.IF_NEZ, Opcode.IGET_BOOLEAN, Opcode.IF_EQZ, Opcode.IF_EQZ,
                Opcode.RETURN, Opcode.RETURN,
            ) || !expiryShapeOk || expiry.implementation!!.registerCount < 4
        ) throw PatchException("SwiftKey clipboard expiry code differs from the verified shape; refusing to patch.")

        if (order.map { it.opcode } != listOf(
                Opcode.CHECK_CAST, Opcode.CONST_STRING, Opcode.INVOKE_STATIC,
                Opcode.IGET_BOOLEAN, Opcode.IF_EQZ, Opcode.IGET_BOOLEAN, Opcode.IF_NEZ,
                Opcode.CONST_4, Opcode.RETURN, Opcode.IF_NEZ, Opcode.IGET_BOOLEAN,
                Opcode.IF_EQZ, Opcode.CONST_4, Opcode.RETURN, Opcode.IGET_WIDE,
                Opcode.IGET_WIDE, Opcode.SUB_LONG_2ADDR, Opcode.LONG_TO_INT, Opcode.RETURN,
            ) || !sameField(orderTimeA, timeField) || !sameField(orderTimeB, timeField)
        ) throw PatchException("SwiftKey clipboard ordering code differs from the verified shape; refusing to patch.")

        val subtract = order[16] as TwoRegisterInstruction
        val narrow = order[17] as TwoRegisterInstruction
        if (narrow.registerB != subtract.registerA) {
            throw PatchException("SwiftKey clipboard timestamp register flow changed; refusing to patch.")
        }
        // No huge timeout: false avoids timestamp arithmetic overflow.
        // v0 is a verified local, so parameters/register allocation stay unchanged.
        expiry.addInstructions(0, "const/4 v0, 0x0\nreturn v0")

        // Stock (int)(other.time - this.time) misorders clips ~25 days apart.
        // Compare without overflow; keep existing pinned-first branches.
        ordering.replaceInstruction(16,
            "cmp-long v${narrow.registerA}, v${subtract.registerA}, v${subtract.registerB}")
        ordering.replaceInstruction(17, "nop")
    }
}
