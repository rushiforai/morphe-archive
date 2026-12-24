package com.inc.eleventh.patches.simpatik

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.inc.eleventh.patches.shared.Constants

// Pasangan method -> nilai pengganti. Method ada di Helper/Preferences.
// Nama class sengaja dicek dengan endsWith("Helper/Preferences;") agar
// tahan terhadap perubahan package (mis. dipindah ke helper lain).
private val PREFERENCE_HOOKS = listOf(
    "getSpSuperAdmin" to "YA",
    "getSpUnker" to " ",
    "getSpUnkerSub" to " "
)

private const val PREFERENCES_CLASS_SUFFIX = "Helper/Preferences;"
private const val DAFTAR_PEGAWAI_SUFFIX = "DaftarPegawaiActivity;"

val simpatikDaftarPegawaiPatch = bytecodePatch(
    name = "Daftar Pegawai Global Scope",
    description = "Paksa getSpSuperAdmin()=YA, getSpUnker()=spasi, " +
        "getSpUnkerSub()=spasi di DaftarPegawaiActivity agar daftar " +
        "pegawai tampil dalam scope global.",
    default = false
) {
    compatibleWith(Constants.COMPATIBILITY_SIMPATIK)

    execute {
        runCatching {
            var totalHooked = 0

            classDefForEach { classDef ->
                if (!classDef.type.endsWith(DAFTAR_PEGAWAI_SUFFIX)) return@classDefForEach

                val mutableClass = mutableClassDefBy(classDef.type)

                mutableClass.methods.forEach { method ->
                    val impl = method.implementation ?: return@forEach
                    val insns = impl.instructions.toList()

                    var i = 0
                    while (i < insns.size) {
                        val insn = insns[i]
                        if (insn.opcode == Opcode.INVOKE_VIRTUAL) {
                            val ref = (insn as? ReferenceInstruction)
                                ?.reference as? MethodReference
                            if (ref != null &&
                                ref.definingClass.endsWith(PREFERENCES_CLASS_SUFFIX)
                            ) {
                                val hook = PREFERENCE_HOOKS.firstOrNull {
                                    it.first == ref.name
                                }
                                if (hook != null) {
                                    // Cari move-result-object persis setelah invoke.
                                    // Move-result-object harus menempel ke invoke;
                                    // tidak ada instruksi lain di antara keduanya
                                    // kecuali metadata (line/position) yang bukan
                                    // bagian dari instruction list.
                                    if (i + 1 < insns.size &&
                                        insns[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT
                                    ) {
                                        val moveInsn = insns[i + 1]
                                        val reg = (moveInsn as OneRegisterInstruction).registerA
                                        method.replaceInstruction(
                                            i + 1,
                                            "const-string v$reg, \"${hook.second}\""
                                        )
                                        totalHooked++
                                        println(
                                            "[DaftarPegawai] ${method.name}::" +
                                                "${hook.first} → \"${hook.second}\" (v$reg)"
                                        )
                                    } else {
                                        println(
                                            "[DaftarPegawai] ${method.name}::${ref.name}: " +
                                                "move-result-object tidak ditemukan setelah invoke"
                                        )
                                    }
                                }
                            }
                        }
                        i++
                    }
                }
            }

            if (totalHooked == 0) {
                println("[DaftarPegawai] Tidak ada hook yang terpasang — " +
                    "cek apakah DaftarPegawaiActivity dan Preferences ada di APK.")
            } else {
                println("[DaftarPegawai] Total hook terpasang: $totalHooked")
            }
        }.onFailure { e ->
            println("[DaftarPegawai] GAGAL: ${e::class.simpleName}: ${e.message}")
        }
    }
}