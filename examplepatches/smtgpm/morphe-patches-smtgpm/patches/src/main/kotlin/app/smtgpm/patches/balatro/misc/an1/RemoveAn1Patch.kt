/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.balatro.misc.an1

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.smtgpm.patches.balatro.shared.Constants.COMPATIBILITY_BALATRO_AN1
import app.smtgpm.patches.balatro.shared.Constants.PACKAGE_NAME
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import java.io.File
import java.util.logging.Logger

/** Class the repack moved every string into: `d4(int)` returns string number `int`. */
private const val DECRYPTOR = "La1/b2/c3;"
private const val DECRYPT_METHOD = "d4"
private const val LIBRARY = "libaaaaaaaa.so"

private val logger = Logger.getLogger("BalatroPatches")

/** Strings read from the library, by id (one patching session at a time). */
private var strings: Map<Int, String>? = null

/** Reads the string table out of the AN1 library, then deletes the library from every ABI. */
private val an1StringLibraryPatch = rawResourcePatch {
    execute {
        if (packageMetadata.packageName != PACKAGE_NAME) throw PatchException("Not Balatro")
        val libraries = get("lib").listFiles().orEmpty()
            .map { File(it, LIBRARY) }.filter(File::isFile)
        if (libraries.isEmpty()) throw PatchException("$LIBRARY not found: this is not the AN1 build")

        strings = An1Strings.decrypt(libraries.first().readBytes())
        libraries.forEach {
            if (!it.delete()) throw PatchException("Cannot delete ${it.path}")
        }
        logger.info("AN1: ${strings!!.size} strings read, $LIBRARY removed")
    }
}

private fun MutableMethod.returnEarly() = addInstruction(0, "return-void")

private fun ClassDef.callsDecryptor() = methods.any { method ->
    method.implementation?.instructions?.any { it.isDecryptorCall() } == true
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.isDecryptorCall(): Boolean {
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return false
    val ref = (this as ReferenceInstruction).reference as MethodReference
    return ref.definingClass == DECRYPTOR && ref.name == DECRYPT_METHOD
}

/**
 * Removes what the AN1.com repack added to Balatro:
 *
 * - Its update check (a request to an1build.com at every launch and a "MOD Update Available"
 *   dialog with a download link) and its "AN1.COM" toast: both methods return at once.
 * - Its string encryption: the strings of 1347 calls to `a1.b2.c3.d4(id)` are put back as
 *   plain `const-string`s, the decryptor class no longer loads its library, and `libaaaaaaaa.so`
 *   is deleted.
 *
 * Not reversible: the PairIP removal (that is the crack itself) and the AN1 signature.
 */
@Suppress("unused")
val removeAn1Patch = bytecodePatch(
    name = "Clear all AN1 Repack additions",
    description = "Removes the AN1.com update check, toast and string encryption library.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BALATRO_AN1)

    dependsOn(an1StringLibraryPatch)

    execute {
        val table = strings ?: throw PatchException("AN1 strings were not read")

        // Update check: neutralize every void method of the class, so nothing is posted to
        // the executor and no dialog is built.
        val updateClass = mutableClassDefBy(An1UpdateCheckFingerprint.classDef)
        updateClass.methods
            .filter { it.implementation != null && it.returnType == "V" && it.name != "<init>" }
            .forEach { it.returnEarly() }

        An1ToastFingerprint.method.returnEarly()

        // Strings: `const/16 vX, id; invoke-static {vX}, d4; move-result-object vX`
        // becomes `const-string vX, "…"`.
        val callers = mutableListOf<ClassDef>()
        classDefForEach { if (it.type != DECRYPTOR && it.callsDecryptor()) callers += it }
        var restored = 0
        var unknown = 0
        callers.forEach { classDef ->
            mutableClassDefBy(classDef).methods.filter { it.implementation != null }.forEach { method ->
                var index = method.instructions.indexOfFirst { it.isDecryptorCall() }
                while (index >= 0) {
                    val instructions = method.instructions
                    val load = instructions.getOrNull(index - 1)
                    val result = instructions.getOrNull(index + 1)
                    if (load?.opcode?.name?.startsWith("const") != true ||
                        result?.opcode != Opcode.MOVE_RESULT_OBJECT
                    ) {
                        throw PatchException("Unexpected decryptor call in ${method.definingClass}->${method.name}")
                    }
                    val register = (result as OneRegisterInstruction).registerA
                    if ((load as OneRegisterInstruction).registerA != register) {
                        throw PatchException("Unexpected registers in ${method.definingClass}->${method.name}")
                    }
                    val id = (load as NarrowLiteralInstruction).narrowLiteral
                    val value = table[id] ?: "".also { unknown++ } // d4 returns "" for an unknown id
                    method.removeInstruction(index + 1)
                    method.removeInstruction(index)
                    method.replaceInstruction(
                        index - 1,
                        BuilderInstruction21c(Opcode.CONST_STRING, register, ImmutableStringReference(value)),
                    )
                    restored++
                    index = method.instructions.indexOfFirst { it.isDecryptorCall() }
                }
            }
        }
        if (restored == 0) throw PatchException("No AN1 encrypted strings found")

        // The decryptor is now unused; its static initializer loaded the deleted library.
        mutableClassDefBy(DECRYPTOR).methods
            .single { it.name == "<clinit>" }
            .returnEarly()

        logger.info("AN1: $restored strings restored in ${callers.size} classes ($unknown unknown ids)")
    }
}
