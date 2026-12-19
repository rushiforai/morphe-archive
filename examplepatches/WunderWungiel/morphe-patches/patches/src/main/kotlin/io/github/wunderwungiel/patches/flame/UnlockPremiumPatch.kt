package io.github.wunderwungiel.patches.flame

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.rawResourcePatch
import io.github.wunderwungiel.patches.shared.native.NativePatcher
import io.github.wunderwungiel.patches.shared.native.hex
import java.security.MessageDigest

internal object FlameBuild {
    private const val packageName = "com.aura.streaktracker"
    private const val version = "1.16.0"
    private const val versionCode = 99
    const val assetPath = "assets/index.android.bundle"
    const val originalSha256 = "a12779232c4c52a6250b4e80004689227e524de757ab0de489612e4b047290e8"
    const val patchedSha256 = "0c4bbc43a28af97a9cdca02c9e0d953b54576632d4b784332e43665a38cc0ba8"
    val compatibility = Compatibility(
        packageName = packageName,
        name = "Habit Tracker - Flame",
        targets = listOf(AppTarget(
            version = version,
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to versionCode),
            minSdk = 32,
            isExperimental = false,
        )),
    )

    fun validate(metadata: PackageMetadata) {
        if (metadata.packageName != packageName || metadata.versionName != version ||
            metadata.versionCode != versionCode.toString()) {
            throw PatchException("Only the analyzed Flame $version ($versionCode) build is accepted.")
        }
    }
}

internal object PremiumEdits {
    internal data class Edit(val offset: Int, val before: ByteArray, val after: ByteArray)

    // Hermes v99: LoadConstTrue = 0x95, Ret = 0x76, Unreachable = 0x00.
    // The first selector body is intentionally shared by 13 function headers.
    val edits = listOf(
        Edit(0x49df95, hex("450000001e92"), hex("950095009500")),
        Edit(0x4aa009, hex("450101001e92"), hex("950195019501")),
        // Inverse strict selector and lifetime-offer gating used by non-premium upsell.
        Edit(0x4b56a6, hex("450101001e92"), hex("950195019501")),
        Edit(0x49fb64, hex("450203001e92"), hex("950295029502")),
        // Lifetime-offer selectors reading the store directly.
        Edit(0x3ba8dc, hex("450504001e92"), hex("950595059505")),
        Edit(0x3ba9c2, hex("450706021e92"), hex("950795079507")),
        Edit(0x3ba9d1, hex("450806021e92"), hex("950895089508")),
        // Only force the status value; retain React hooks and async refresh completion.
        Edit(0x3abddc, hex("9309"), hex("9509")),
        Edit(0x3abde1, hex("10090a"), hex("100909")),
        Edit(0x3ba837, hex(
            "890301450403002398440404012b97001c010400b12c0145030302857a45030303b352450403040f699402160204029303b10902450304054a561302031301027601",
        ), hex("95007600") + ByteArray(62)),
    )

    fun apply(original: ByteArray): ByteArray {
        if (NativePatcher.sha256(original) != FlameBuild.originalSha256) {
            throw PatchException("Flame JavaScript differs from the analyzed original.")
        }
        val footer = original.size - 20
        val digest = MessageDigest.getInstance("SHA-1")
        if (!digest.digest(original.copyOfRange(0, footer)).contentEquals(original.copyOfRange(footer, original.size))) {
            throw PatchException("Invalid Hermes bytecode checksum.")
        }
        val result = original.copyOf()
        edits.forEach { edit ->
            if (edit.before.size != edit.after.size ||
                !original.copyOfRange(edit.offset, edit.offset + edit.before.size).contentEquals(edit.before)) {
                throw PatchException("Flame premium instruction signature mismatch at ${edit.offset}.")
            }
            edit.after.copyInto(result, edit.offset)
        }
        digest.digest(result.copyOfRange(0, footer)).copyInto(result, footer)
        if (NativePatcher.sha256(result) != FlameBuild.patchedSha256) {
            throw PatchException("Unexpected patched Flame bytecode hash.")
        }
        return result
    }
}

@Suppress("unused")
val unlockPremiumPatch = rawResourcePatch(
    name = "Unlock premium",
    description = "Unlocks premium features and removes paywall restrictions.",
    default = true,
) {
    compatibleWith(FlameBuild.compatibility)
    execute {
        FlameBuild.validate(packageMetadata)
        val bundle = get(FlameBuild.assetPath)
        if (!bundle.isFile) throw PatchException("Missing Flame Hermes bytecode asset.")
        val dex = get(SigningCompatibility.dexPath)
        if (!dex.isFile) throw PatchException("Missing Flame startup DEX.")
        val patchedBundle = PremiumEdits.apply(bundle.readBytes())
        val patchedDex = SigningCompatibility.apply(dex.readBytes())
        bundle.writeBytes(patchedBundle)
        dex.writeBytes(patchedDex)
    }
}
