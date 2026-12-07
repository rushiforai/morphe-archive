// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/CustomFontStudioPatch.kt

package app.zaxor.patches.spotify.ui

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_INTERFACE
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_PREFIX
import app.zaxor.patches.spotify.shared.SpotifyConstants.FONT_MANAGER_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import app.zaxor.patches.spotify.shared.methodRefOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import java.util.logging.Logger

private const val TYPEFACE = "Landroid/graphics/Typeface;"
private const val ASSET_MANAGER = "Landroid/content/res/AssetManager;"
private const val RESOURCES = "Landroid/content/res/Resources;"

@Suppress("unused")
val customFontStudioPatch = bytecodePatch(
    name = "Custom app font & UI scale studio",
    description = "Hooks Spotify's Typeface.createFromAsset & Resources.getFont loaders plus Activity view trees to apply 6 built-in styles or SAF .ttf/.otf fonts (zero storage permissions) and 85%–135% UI font scale (opt-in).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_INTERFACE)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.CUSTOM_FONT_STUDIO)
        val targetTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hasHit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    val ref = insn.methodRefOrNull() ?: return@any false
                    (ref.definingClass == TYPEFACE && ref.name == "createFromAsset" &&
                        ref.parameterTypes.map(CharSequence::toString) == listOf(ASSET_MANAGER, "Ljava/lang/String;") &&
                        ref.returnType == TYPEFACE) ||
                        (ref.definingClass == RESOURCES && ref.name == "getFont" &&
                            ref.parameterTypes.map(CharSequence::toString) == listOf("I") && ref.returnType == TYPEFACE)
                } == true
            }
            if (hasHit) targetTypes += cls.type
        }
        var hooked = 0
        for (type in targetTypes) {
            for (m in mutableClassDefBy(type).methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (idx in insns.indices.reversed()) {
                    val insn = insns[idx]
                    val ref = insn.methodRefOrNull() ?: continue
                    val rep = when {
                        (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                            ref.definingClass == TYPEFACE && ref.name == "createFromAsset" &&
                            ref.parameterTypes.map(CharSequence::toString) == listOf(ASSET_MANAGER, "Ljava/lang/String;") &&
                            ref.returnType == TYPEFACE -> {
                            when (insn) {
                                is FiveRegisterInstruction ->
                                    "invoke-static { v${insn.registerC}, v${insn.registerD} }, $FONT_MANAGER_CLASS->createFromAsset($ASSET_MANAGER" + "Ljava/lang/String;)$TYPEFACE"
                                is RegisterRangeInstruction -> {
                                    val last = insn.startRegister + 1
                                    "invoke-static/range { v${insn.startRegister} .. v$last }, $FONT_MANAGER_CLASS->createFromAsset($ASSET_MANAGER" + "Ljava/lang/String;)$TYPEFACE"
                                }
                                else -> null
                            }
                        }
                        (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                            ref.definingClass == RESOURCES && ref.name == "getFont" &&
                            ref.parameterTypes.map(CharSequence::toString) == listOf("I") && ref.returnType == TYPEFACE -> {
                            when (insn) {
                                is FiveRegisterInstruction ->
                                    "invoke-static { v${insn.registerC}, v${insn.registerD} }, $FONT_MANAGER_CLASS->getFont(${RESOURCES}I)$TYPEFACE"
                                is RegisterRangeInstruction -> {
                                    val last = insn.startRegister + 1
                                    "invoke-static/range { v${insn.startRegister} .. v$last }, $FONT_MANAGER_CLASS->getFont(${RESOURCES}I)$TYPEFACE"
                                }
                                else -> null
                            }
                        }
                        else -> null
                    }
                    if (rep != null) {
                        m.replaceInstruction(idx, rep)
                        hooked++
                    }
                }
            }
        }
        Logger.getLogger("SpotifyFontStudio").info("Hooked $hooked native Typeface/Resources.getFont loader sites")
    }
}
