/*
 * Copyright 2026 wchill, IMXEren.
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.util.indexOfFirstInstruction
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.writeRegister
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction11n
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object CreateOkHttpClientFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
    returnType = "V",
    parameters = emptyList(),
    custom = { method, classDef ->
        classDef.sourceFile == "OkHttpHelper.java" &&
                method.instructions.count { it.opcode == Opcode.NEW_INSTANCE } == 1 &&
                method.indexOfFirstInstruction {
                    opcode == Opcode.CONST_4 && writeRegister == 1 && (this as Instruction11n).narrowLiteral == 0
                } == -1
    },
)

internal object OriginalUserAgentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    custom = { _, classDef -> classDef.sourceFile == "AccountSingleton.java" },
)

internal object GlideClientFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Lokhttp3/OkHttpClient;",
    parameters = emptyList(),
    custom = { method, classDef ->
        classDef.sourceFile == "OkHttpHelper.java" &&
                method.implementation?.instructions?.any {
                    val reference = it.getReference<MethodReference>()
                    reference?.definingClass == "Lokhttp3/OkHttpClient\$Builder;" &&
                            reference.name == "addInterceptor"
                } == true
    },
)
