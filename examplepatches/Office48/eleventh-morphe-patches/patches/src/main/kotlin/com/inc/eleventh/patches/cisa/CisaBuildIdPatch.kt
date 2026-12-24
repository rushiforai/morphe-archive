package com.inc.eleventh.patches.cisa

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.inc.eleventh.patches.shared.Constants

private const val BUILD_CLASS = "Landroid/os/Build;"
private const val STRING_TYPE = "Ljava/lang/String;"
private const val DEFAULT_BUILD_ID = "TP1A.220905.001"

@Suppress("unused")
val cisaBuildIdPatch = bytecodePatch(
    name = "Cisa Mobile Build ID Override",
    description = "Mengganti semua pembacaan Build.ID dengan nilai custom. " +
        "Default: $DEFAULT_BUILD_ID",
    default = false
) {
    compatibleWith(Constants.COMPATIBILITY_CISA_MOBILE)

    val buildIdOption by stringOption(
        key = "buildId",
        default = DEFAULT_BUILD_ID,
        title = "Build ID",
        description = "Nilai pengganti Build.ID. Default: $DEFAULT_BUILD_ID",
        required = true
    )

    execute {
        val buildId = buildIdOption?.takeIf { it.isNotBlank() }
            ?: throw PatchException("Build ID tidak boleh kosong")

        val escaped = escapeSmaliString(buildId)
        var hooked = 0

        classDefForEach { classDef ->
            val mutableClass = mutableClassDefBy(classDef.type)
            mutableClass.methods.forEach { method ->
                val impl = method.implementation ?: return@forEach
                val insns = impl.instructions.toList()

                for (i in insns.indices) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.SGET_OBJECT) continue

                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    if (ref == null) continue
                    if (ref.definingClass != BUILD_CLASS) continue
                    if (ref.name != "ID") continue
                    if (ref.type != STRING_TYPE) continue

                    val reg = (insn as OneRegisterInstruction).registerA
                    method.replaceInstruction(i, "const-string v$reg, \"$escaped\"")
                    hooked++
                    println(
                        "[CisaBuildId] ${classDef.type}->${method.name} " +
                            "sget Build.ID (v$reg) → \"$buildId\""
                    )
                }
            }
        }

        println("[CisaBuildId] Total hook: $hooked")
        if (hooked == 0) {
            println("[CisaBuildId] PERINGATAN: tidak ada referensi Build.ID ditemukan")
        }
    }
}

/**
 * Escape karakter khusus agar string literal valid di smali.
 */
private fun escapeSmaliString(s: String): String {
    return s.replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
        .replace("\t", "\\t")
}