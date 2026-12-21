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
    private const val version = "1.16.2"
    private const val versionCode = 100
    const val assetPath = "assets/index.android.bundle"
    const val originalSha256 = "a477459c889e0f62cf4e671b4d64d576b17004679275dfdfd880e927a9d55cfa"
    const val patchedSha256 = "bc8537d36447e30a0523d32a771cfbb0afb50a19c377db3293d73253e9541651"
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
        Edit(0x49df99, hex("450000001e92"), hex("950095009500")),
        Edit(0x4aa012, hex("450101001e92"), hex("950195019501")),
        // Inverse strict selector and lifetime-offer gating used by non-premium upsell.
        Edit(0x4b56af, hex("450101001e92"), hex("950195019501")),
        Edit(0x49fb6d, hex("450203001e92"), hex("950295029502")),
        // Lifetime-offer selectors reading the store directly.
        Edit(0x3ba8e0, hex("450504001e92"), hex("950595059505")),
        Edit(0x3ba9c6, hex("450706021e92"), hex("950795079507")),
        Edit(0x3ba9d5, hex("450806021e92"), hex("950895089508")),
        // Only force the status value; retain React hooks and async refresh completion.
        Edit(0x3abddc, hex("9309"), hex("9509")),
        Edit(0x3abde1, hex("10090a"), hex("100909")),
        Edit(0x3ba83b, hex(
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
