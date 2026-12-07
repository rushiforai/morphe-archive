// patches/src/main/kotlin/app/zaxor/patches/spotify/system/DisablePlayAutoUpdatesPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Play Store auto-update blocker with in-app PackageInfo versionCode restoration

package app.zaxor.patches.spotify.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_SYSTEM
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_PREFIX
import app.zaxor.patches.spotify.shared.SpotifyConstants.RUNTIME_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.applySpotifyDefault
import app.zaxor.patches.spotify.shared.fieldRefOrNull
import app.zaxor.patches.spotify.shared.getSpotifyOriginalVersionCode
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import app.zaxor.patches.spotify.shared.methodRefOrNull
import app.zaxor.patches.spotify.shared.setSpotifyOriginalVersionCode
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import java.util.logging.Logger

private const val PACKAGE_INFO_DESC = "Landroid/content/pm/PackageInfo;"

@Suppress("unused")
val disablePlayAutoUpdatesPatch = patch(
    name = "Disable Play Store auto-updates",
    description = "Sets manifest versionCode to Int.MAX_VALUE so Google Play never auto-updates over patched Spotify, while restoring the real stock versionCode on in-app PackageInfo lookups.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_SYSTEM)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.DISABLE_PLAY_AUTO_UPDATES)
        val originalVc = document("AndroidManifest.xml").use { manifest ->
            val raw = manifest.documentElement?.getAttribute("android:versionCode").orEmpty()
            raw.toIntOrNull()
                ?: throw PatchException("Spotify: Invalid android:versionCode '$raw' in AndroidManifest.xml.")
        }
        setSpotifyOriginalVersionCode(originalVc)
        applySpotifyDefault("sp_real_version_code", originalVc.toString())
    }

    finalize {
        val originalVersionCode = getSpotifyOriginalVersionCode()
        if (originalVersionCode <= 0) {
            throw PatchException("Spotify: Original versionCode was not captured.")
        }

        // 1. Set manifest versionCode to Int.MAX_VALUE so Google Play skips auto-updating over patched APK.
        document("AndroidManifest.xml").use { manifest ->
            manifest.documentElement.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
        }

        // 2. Intercept all in-app PackageInfo.versionCode & getLongVersionCode() reads (excluding our extension).
        val targetTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hasHit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    when (insn.opcode) {
                        Opcode.IGET -> {
                            val f = insn.fieldRefOrNull()
                            f?.definingClass == PACKAGE_INFO_DESC && f.name == "versionCode" && f.type == "I"
                        }
                        Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE -> {
                            val r = insn.methodRefOrNull()
                            r?.definingClass == PACKAGE_INFO_DESC && r.name == "getLongVersionCode" &&
                                r.parameterTypes.isEmpty() && r.returnType == "J"
                        }
                        else -> false
                    }
                } == true
            }
            if (hasHit) targetTypes += cls.type
        }

        var replaced = 0
        for (type in targetTypes) {
            val cls = mutableClassDefBy(type)
            for (m in cls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (idx in insns.indices.reversed()) {
                    val insn = insns[idx]
                    if (insn.opcode == Opcode.IGET) {
                        val f = insn.fieldRefOrNull() ?: continue
                        if (f.definingClass == PACKAGE_INFO_DESC && f.name == "versionCode" && f.type == "I") {
                            val twoReg = insn as? TwoRegisterInstruction ?: continue
                            if (twoReg.registerA <= 255) {
                                m.addInstruction(idx + 1, "move-result v${twoReg.registerA}")
                                m.replaceInstruction(
                                    idx,
                                    "invoke-static/range { v${twoReg.registerB} .. v${twoReg.registerB} }, $RUNTIME_CLASS->getSpoofedVersionCode($PACKAGE_INFO_DESC)I",
                                )
                                replaced++
                            }
                        }
                    } else if (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                        val r = insn.methodRefOrNull() ?: continue
                        if (r.definingClass == PACKAGE_INFO_DESC && r.name == "getLongVersionCode" &&
                            r.parameterTypes.isEmpty() && r.returnType == "J" &&
                            insns.getOrNull(idx + 1)?.opcode == Opcode.MOVE_RESULT_WIDE
                        ) {
                            val objReg = when (insn) {
                                is FiveRegisterInstruction -> insn.registerC
                                is RegisterRangeInstruction -> insn.startRegister
                                else -> continue
                            }
                            m.replaceInstruction(
                                idx,
                                "invoke-static/range { v$objReg .. v$objReg }, $RUNTIME_CLASS->getSpoofedLongVersionCode($PACKAGE_INFO_DESC)J",
                            )
                            replaced++
                        }
                    }
                }
            }
        }
        Logger.getLogger("SpotifyDisableUpdates")
            .info("Spoofed versionCode $originalVersionCode across $replaced PackageInfo read sites")
    }
}
