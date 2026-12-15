/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/ChatFileKeeperPatch.kt
// Kotlin / Morphe Patcher 2.x / Clean-room Anti-Expiry Chat File Keeper

package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Zalo's DownloadFileAsyncController file finalizer:
 * {@code public static String b(File src, DownloadInfo info, boolean move)}.
 * Returns the final on-disk path (or null on failure) of every downloaded chat document/file.
 */
private object DownloadFileFinalizeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/io/File;", "L", "Z"),
    filters = listOf(
        string("DownloadFileAsyncController"),
        string("Download source file not found: id="),
        string("Download output file not found: id="),
    ),
)

internal val chatFileKeeperPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.CHAT_FILE_KEEPER)

        check(DownloadFileFinalizeFingerprint.matchAll(1..1).size == 1)
        val method = DownloadFileFinalizeFingerprint.method
        val insns = checkNotNull(method.implementation).instructions.toList()
        val returnIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_OBJECT }
        check(returnIndices.isNotEmpty()) { "Expected at least one return-object in DownloadFileAsyncController finalizer" }

        for (retIdx in returnIndices.sortedDescending()) {
            val retReg = (insns[retIdx] as OneRegisterInstruction).registerA
            method.addInstructions(
                retIdx,
                "invoke-static/range {v$retReg .. v$retReg}, $CHAT_FILE_KEEPER->onFileDownloaded(Ljava/lang/String;)V",
            )
        }

        registerHooks(PatchId.CHAT_FILE_KEEPER, method)
        attachZaxorSettings("attachChatFileKeeper")
    }
}
