package app.morphe.patches.telegraph

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object TelegraphCompatibility {
    val TELEGRAPH = Compatibility(
        name = "Telegraph (Graph Messenger)",
        packageName = "ir.ilmili.telegraph",
        // O app é distribuído como bundle de splits (APKM/XAPK); o Morphe Manager mescla os
        // módulos num APK único antes de aplicar os patches.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0088CC,
        // SHA-256 do certificado original, usado pelo SpoofSignaturePatch para confirmar
        // que o APK de entrada ainda não foi reassinado antes de aplicar o patch.
        signatures = setOf("e7d5ad736aeecd2fe237679e4deaf2a40bb32fc07837fe48778a5b41c0418862"),
        targets = listOf(
            AppTarget(
                version = "13.2.2.2",
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 73051,
                    SupportedAbi.ARMEABI_V7A to 73051,
                    SupportedAbi.X86_64 to 73051,
                    SupportedAbi.X86 to 73051,
                ),
                minSdk = 23,
            ),
            // Fingerprints avoid obfuscated names, so newer releases may work too.
            AppTarget(version = null, isExperimental = true)
        )
    )
}
