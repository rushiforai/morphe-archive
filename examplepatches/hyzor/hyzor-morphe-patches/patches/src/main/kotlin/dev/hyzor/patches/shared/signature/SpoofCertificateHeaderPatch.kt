/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the shared signature patches in hxreborn/morphe-patches
 * (GPL-3.0-only).
 */

package dev.hyzor.patches.shared.signature

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.util.argumentRegister
import java.util.logging.Logger

private const val HEADER_VALUE_ARGUMENT = 2

private val logger = Logger.getLogger("dev.hyzor.patches.shared.signature")

/**
 * Replaces the value passed to the `X-Android-Cert` header with the stock APK's SHA-1
 * signing-certificate digest, so re-signing with the project key does not change the value
 * the app reports to its backend.
 *
 * Firebase refuses push registration (HTTP 403) without it when the developer restricted the
 * API key to their certificate. That is confirmed for Duolingo, NYT Games and Nova Launcher; the
 * other apps get it as a precaution. Notifications an app schedules on the device never need it.
 */
internal val spoofCertificateHeaderPatch = patch {
    execute {
        val headerWrites = CertificateHeaderFingerprint.matchAllOrNull() ?: return@execute

        val certificateSha1Hex = try {
            packageMetadata.stockSigningCertificate().digest("SHA-1").toHexString()
        } catch (ex: PatchException) {
            logger.warning("X-Android-Cert header left unchanged: ${ex.message}")
            return@execute
        }

        headerWrites.forEach { match ->
            val headerWrite = match.instructionMatches.last()
            val valueRegister = headerWrite.instruction.argumentRegister(HEADER_VALUE_ARGUMENT)
            match.method.addInstruction(
                headerWrite.index,
                "const-string v$valueRegister, \"$certificateSha1Hex\"",
            )
        }
    }
}
