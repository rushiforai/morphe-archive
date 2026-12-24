package com.inc.eleventh.patches.cisa

import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.inc.eleventh.patches.shared.Constants

private const val FIREBASE_MESSAGING =
    "Lcom/google/firebase/messaging/FirebaseMessaging;"
private const val TASKS_CLASS =
    "Lcom/google/android/gms/tasks/Tasks;"

// Default dari patch APK Editor lama — tetap ada sebagai pengingat.
// Bisa diganti lewat Patch Options saat apply.
private const val DEFAULT_FCM_TOKEN =
    "cEPhfnfRQbuyRH6kaeX9au:APA91bGF2_s0AGh4TLOCM0MTex8zowI5v8tOhX5w5aaSoijsB4lQm4hw5LxP1SA2kussJLIOi5QDDp8asire-4L3Tqfij5-pxPFZ0P7LC2QdvXF28iYVb5Q"

val simpatikCisaFirebaseTokenPatch = bytecodePatch(
    name = "Cisa Mobile Firebase Token Override",
    description = "Override FCM token hasil await FirebaseMessaging.getInstance()" +
        ".getToken(). Nilai bisa diubah lewat Patch Options; default-nya " +
        "token hardcoded pada patch APK Editor lama.",
    default = false
) {
    compatibleWith(Constants.COMPATIBILITY_CISA_MOBILE)

    val tokenOption = stringOption(
        key = "fcm_token",
        default = DEFAULT_FCM_TOKEN,
        title = "FCM Token",
        description = "Token FCM yang menggantikan hasil await getToken().",
        required = true
    )

    execute {
        val token = tokenOption.value
            ?: throw PatchException("FCM token tidak boleh kosong")
        if (token.isBlank()) {
            throw PatchException("FCM token tidak boleh kosong/spasi")
        }

        var hooked = 0

        classDefForEach { classDef ->
            // Fast-skip: hanya class yang punya invoke-static FirebaseMessaging
            val hasCandidate = classDef.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.INVOKE_STATIC &&
                        (insn as? ReferenceInstruction)?.reference is MethodReference &&
                        ((insn.reference as MethodReference).definingClass == FIREBASE_MESSAGING) &&
                        ((insn.reference as MethodReference).name == "getInstance")
                } == true
            }
            if (!hasCandidate) return@classDefForEach

            val mutableClass = mutableClassDefBy(classDef.type)

            mutableClass.methods.forEach { method ->
                var impl = method.implementation ?: return@forEach
                var insns = impl.instructions.toList()
                var i = 0

                while (i < insns.size) {
                    val match = matchFirebaseChain(insns, i)
                    if (match != null) {
                        val (startIdx, endIdx, reg) = match

                        // Ganti invoke pertama dengan const-string, lalu
                        // hapus sisa rantai (move-result, invoke getToken,
                        // move-result, invoke await, move-result).
                        // 'check-cast vX, String' setelahnya otomatis tetap
                        // valid karena String instanceof String.
                        method.replaceInstruction(
                            startIdx,
                            "const-string v$reg, \"${escapeSmaliString(token)}\""
                        )
                        val countToRemove = endIdx - startIdx
                        if (countToRemove > 0) {
                            method.removeInstructions(startIdx + 1, countToRemove)
                        }
                        hooked++
                        println(
                            "[CisaToken] ${classDef.type}->${method.name}: " +
                                "ganti ${endIdx - startIdx + 1} insns @ $startIdx (v$reg)"
                        )
                        // Re-list setelah mutasi, lanjut dari startIdx+1
                        impl = method.implementation ?: return@forEach
                        insns = impl.instructions.toList()
                        i = startIdx + 1
                        continue
                    }
                    i++
                }
            }
        }

        if (hooked == 0) {
            println("[CisaToken] PERINGATAN: tidak ada hook terpasang — cek versi aplikasi")
        } else {
            println("[CisaToken] Total hook: $hooked")
        }
    }
}

/**
 * Cari rantai:
 *   1) invoke-static {}, FirebaseMessaging.getInstance()
 *   2) move-result-object R
 *   3) invoke-virtual {R}, FirebaseMessaging.getToken()
 *   4) move-result-object R
 *   5) invoke-static {R}, Tasks.await()
 *   6) move-result-object R
 * Kembalikan (startIdx, endIdx, R) atau null.
 */
private fun matchFirebaseChain(
    insns: List<Instruction>,
    startIdx: Int
): Triple<Int, Int, Int>? {
    if (startIdx + 5 >= insns.size) return null

    val inv1 = insns[startIdx]
    if (inv1.opcode != Opcode.INVOKE_STATIC) return null
    val ref1 = (inv1 as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (ref1.definingClass != FIREBASE_MESSAGING || ref1.name != "getInstance") return null

    val mr1 = insns[startIdx + 1]
    if (mr1.opcode != Opcode.MOVE_RESULT_OBJECT) return null
    val reg = (mr1 as OneRegisterInstruction).registerA

    val inv2 = insns[startIdx + 2]
    if (inv2.opcode != Opcode.INVOKE_VIRTUAL) return null
    val ref2 = (inv2 as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (ref2.definingClass != FIREBASE_MESSAGING || ref2.name != "getToken") return null
    if (!invokeUsesRegister(inv2, reg)) return null

    val mr2 = insns[startIdx + 3]
    if (mr2.opcode != Opcode.MOVE_RESULT_OBJECT) return null
    if ((mr2 as OneRegisterInstruction).registerA != reg) return null

    val inv3 = insns[startIdx + 4]
    if (inv3.opcode != Opcode.INVOKE_STATIC) return null
    val ref3 = (inv3 as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (ref3.definingClass != TASKS_CLASS || ref3.name != "await") return null
    if (!invokeUsesRegister(inv3, reg)) return null

    val mr3 = insns[startIdx + 5]
    if (mr3.opcode != Opcode.MOVE_RESULT_OBJECT) return null
    if ((mr3 as OneRegisterInstruction).registerA != reg) return null

    return Triple(startIdx, startIdx + 5, reg)
}

private fun invokeUsesRegister(insn: Instruction, reg: Int): Boolean {
    return when (insn) {
        is FiveRegisterInstruction -> when (insn.registerCount) {
            1 -> insn.registerC == reg
            2 -> insn.registerC == reg || insn.registerD == reg
            3 -> insn.registerC == reg || insn.registerD == reg || insn.registerE == reg
            else -> false
        }
        is RegisterRangeInstruction -> {
            val start = insn.startRegister
            val count = insn.registerCount
            count > 0 && reg >= start && reg < start + count
        }
        is OneRegisterInstruction -> insn.registerA == reg
        else -> false
    }
}

/**
 * Escape karakter khusus agar string literal valid di smali.
 * Token FCM normalnya aman, tapi ini melindungi dari input aneh
 * yang mungkin diketik pengguna di Patch Options.
 */
private fun escapeSmaliString(s: String): String {
    return s.replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
        .replace("\t", "\\t")
}