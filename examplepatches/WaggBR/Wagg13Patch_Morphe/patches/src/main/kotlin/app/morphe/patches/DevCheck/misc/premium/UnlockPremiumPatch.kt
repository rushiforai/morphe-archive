/*
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Port (Wagg13Patch_Morphe, morphe-patcher 1.14.1): patch{} do 2.x vira
 * bytecodePatch{}; returnEarly/getReference de app.morphe.util;
 * stockSigningCertificate local (padrão BgEraser deste repo) com o hash
 * esperado do SignatureCheck do 6.68 lido do dex via jadx; availability
 * (requireArm64 do repo de origem) omitida — a biblioteca 1.6.0 não traz o
 * helper e o framework PairIP já trata as ABIs. Fonte:
 */
package app.morphe.patches.devcheck.misc.premium

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.devcheck.DEVCHECK_COMPATIBILITY
import app.morphe.patches.devcheck.misc.pairip.restoreVirtualizedMethodsPatch
import app.morphe.patches.shared.misc.smali.allocateRegisters
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.security.MessageDigest
import java.security.cert.X509Certificate
import java.util.Base64

// SHA-256 (Base64) do certificado original do DevCheck 6.68, o mesmo valor
// embutido em com.pairip.SignatureCheck (expectedSignature, lido do dex).
private const val STOCK_CERTIFICATE_SHA256_BASE64 =
    "+BaqX/ciY9Gppq+4Hkwl5y+/kAJET4Cm4EPwgMcBCZA="

private fun PackageMetadata.stockSigningCertificate(): X509Certificate {
    val certificate = signingCertificates.values.flatten().firstOrNull()
        ?: throw PatchException("The app being patched is not signed")

    val sha256 = Base64.getEncoder()
        .encodeToString(MessageDigest.getInstance("SHA-256").digest(certificate.encoded))
    if (sha256 != STOCK_CERTIFICATE_SHA256_BASE64) {
        throw PatchException(
            "The app being patched is not signed with the expected DevCheck certificate " +
                "($sha256). Patch the stock APK instead.",
        )
    }
    return certificate
}

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks the Pro tools, tests, themes and colors.",
) {
    compatibleWith(DEVCHECK_COMPATIBILITY)

    dependsOn(restoreVirtualizedMethodsPatch)

    execute {
        val stockCertificateSha1Base64 = Base64.getEncoder().encodeToString(
            MessageDigest.getInstance("SHA-1").digest(packageMetadata.stockSigningCertificate().encoded),
        )
        SigningCertificateDigestFingerprint.method.returnEarly(stockCertificateSha1Base64)

        IsPremiumFingerprint.method.returnEarly(true)

        val premiumStateMatch = PremiumStateFingerprint.match()
        val premiumState = premiumStateMatch.method
        val (_, _, mediatorInstantiation) = premiumStateMatch.instructionMatches
        val mediatorType = requireNotNull(mediatorInstantiation.instruction.getReference<TypeReference>()).type
        val (mode, _) = liveDataModeFingerprint(mediatorType, premiumState.returnType).match().instructionMatches
        val liveDataMode = mode.getInstruction<WideLiteralInstruction>().wideLiteral
        val liveDataConstructor = liveDataConstructorFingerprint(premiumState.returnType).method
        val setValue = LiveDataSetValueFingerprint.method
        val (t0, t1) = premiumState.allocateRegisters(2)
        premiumState.addInstructions(
            0,
            """
                new-instance $t0, ${premiumState.returnType}
                const/16 $t1, $liveDataMode
                invoke-direct {$t0, $t1}, $liveDataConstructor
                sget-object $t1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-virtual {$t0, $t1}, $setValue
                return-object $t0
            """,
        )
    }
}
