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
import app.smtgpm.patches.balatro.shared.Constants.COMPATIBILITY_BALATRO_REPACK
import app.smtgpm.patches.balatro.shared.Constants.PACKAGE_NAME
import app.smtgpm.patches.balatro.shared.Constants.VERSION_CODE
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import java.io.File
import java.security.MessageDigest
import java.util.logging.Logger

/** Class the repack moved every string into: `d4(int)` returns string number `int`. */
private const val DECRYPTOR = "La1/b2/c3;"
private const val DECRYPT_METHOD = "d4"
private const val LIBRARY = "lib/arm64-v8a/libaaaaaaaa.so"
private const val STRING_LIBRARY_SHA256 = "0936cfe733c98cb24936ea875a1e573c8ead6b296432a3ac628264c00987dba4"

private val gameLibraries = mapOf(
    "lib/arm64-v8a/liblove.so" to "a7d382d536400fb8d4697e2375b3be4dc3bb8df064fe5cfe252cf9a130093f45",
    "lib/arm64-v8a/libmpg123.so" to "7113f403fa1121e1a14af523a722827759bee5bbe6845ac9e42826205472799c",
    "lib/arm64-v8a/libopenal.so" to "5979609e2e299c5d26a43eac69494d056bcf597f62c0ff92ef180aafee5a199e",
)

private val logger = Logger.getLogger("BalatroPatches")

/** Strings read from the library, by id (one patching session at a time). */
private var strings: Map<Int, String>? = null

private const val AN1_DEX = "39ced699113c3963758d2def46186a62cbefee30a02801d685eeac5e155ad57d"
private const val APKVISION_DEX = "49b10fcf8187fc74ec9e219fe82aaae0399ca8ffa5fb6adb62d48fb7b89fc54e"

private fun File.sha256(): String {
    val digest = MessageDigest.getInstance("SHA-256")
    inputStream().buffered().use { input ->
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            digest.update(buffer, 0, count)
        }
    }
    return digest.digest().joinToString("") { "%02x".format(it) }
}

private val repackResourcesPatch = rawResourcePatch {
    execute {
        strings = null
        if (packageMetadata.packageName != PACKAGE_NAME || packageMetadata.versionCode != VERSION_CODE.toString()) {
            throw PatchException("Expected Balatro build 48")
        }
        // Both repacks have identical version metadata and the same string library.
        val entries = listApkEntries()
        if (entries.count { it.endsWith(".dex") } != 1) throw PatchException("Expected one Balatro DEX")
        val additions = when (get("classes.dex").sha256()) {
            APKVISION_DEX -> listOf("lib/arm64-v8a/libstub.so", "lib/arm64-v8a/libAPKVISION.so", "assets/AVConfig.json")
            AN1_DEX -> emptyList()
            else -> throw PatchException("Unrecognized Balatro repack DEX")
        }
        val expected = gameLibraries.keys + LIBRARY + additions
        val files = entries.filter { it.endsWith(".so") || it == "assets/AVConfig.json" }
        if (files.toSet() != expected) throw PatchException("Unexpected Balatro repack files")
        for ((path, hash) in gameLibraries) {
            if (get(path).sha256() != hash) throw PatchException("Unexpected game library: $path")
        }

        // Full resource decoding leaves native libraries in the input APK until requested by path.
        val file = get(LIBRARY)
        if (file.sha256() != STRING_LIBRARY_SHA256) throw PatchException("Unexpected Balatro string library")
        strings = An1Strings.decrypt(file.readBytes())
        delete(LIBRARY)
        additions.forEach { delete(it) }
        logger.info("Balatro: ${strings!!.size} strings read, $LIBRARY removed")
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

@Suppress("unused")
val removeRepackPatch = bytecodePatch(
    name = "Remove potential malicious code (AN1 or APKVision)",
    description = "Removes the AN1 updater and toast or the APKVision startup loader, plus the shared string library.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BALATRO_REPACK)

    dependsOn(repackResourcesPatch)

    execute {
        val table = strings ?: throw PatchException("Repack strings were not read")

        if (classDefByOrNull("Lnp/dcc/protect/EntryPoint;") != null) {
            removeApkVision()
        } else {
            // Update check: neutralize every void method of the class, so nothing is posted to
            // the executor and no dialog is built.
            val updateClass = mutableClassDefBy(An1UpdateCheckFingerprint.classDef)
            updateClass.methods
                .filter { it.implementation != null && it.returnType == "V" && it.name != "<init>" }
                .forEach { it.returnEarly() }

            An1ToastFingerprint.method.returnEarly()
        }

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
        if (restored == 0) throw PatchException("No repack encrypted strings found")

        // The decryptor is now unused; its static initializer loaded the deleted library.
        mutableClassDefBy(DECRYPTOR).methods
            .single { it.name == "<clinit>" }
            .returnEarly()

        logger.info("Balatro: $restored strings restored in ${callers.size} classes ($unknown unknown ids)")
    }
}
