// patches/src/main/kotlin/app/zaxor/patches/spotify/ui/CustomFontStudioPatch.kt

package app.zaxor.patches.spotify.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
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
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private const val TYPEFACE = "Landroid/graphics/Typeface;"
private const val TYPEFACE_BUILDER = "Landroid/graphics/Typeface\$Builder;"
private const val CUSTOM_FALLBACK_BUILDER = "Landroid/graphics/Typeface\$CustomFallbackBuilder;"
private const val FONT_BUILDER = "Landroid/graphics/fonts/Font\$Builder;"
private const val ASSET_MANAGER = "Landroid/content/res/AssetManager;"
private const val RESOURCES = "Landroid/content/res/Resources;"
private const val FILE_DESC = "Ljava/io/File;"
private const val STRING_DESC = "Ljava/lang/String;"

private fun isFontLoaderRef(op: Opcode, ref: MethodReference): Boolean = when {
    (op == Opcode.INVOKE_DIRECT || op == Opcode.INVOKE_DIRECT_RANGE) &&
        ref.definingClass == FONT_BUILDER && ref.name == "<init>" && ref.returnType == "V" &&
        (ref.parameterTypes.map(CharSequence::toString) == listOf(RESOURCES, "I") ||
            ref.parameterTypes.map(CharSequence::toString) == listOf(ASSET_MANAGER, STRING_DESC) ||
            ref.parameterTypes.map(CharSequence::toString) == listOf(FILE_DESC)) -> true
    (op == Opcode.INVOKE_DIRECT || op == Opcode.INVOKE_DIRECT_RANGE) &&
        ref.definingClass == TYPEFACE_BUILDER && ref.name == "<init>" && ref.returnType == "V" &&
        (ref.parameterTypes.map(CharSequence::toString) == listOf(ASSET_MANAGER, STRING_DESC) ||
            ref.parameterTypes.map(CharSequence::toString) == listOf(FILE_DESC) ||
            ref.parameterTypes.map(CharSequence::toString) == listOf(STRING_DESC)) -> true
    (op == Opcode.INVOKE_VIRTUAL || op == Opcode.INVOKE_VIRTUAL_RANGE) &&
        ref.definingClass == CUSTOM_FALLBACK_BUILDER && ref.name == "build" &&
        ref.parameterTypes.isEmpty() && ref.returnType == TYPEFACE -> true
    (op == Opcode.INVOKE_VIRTUAL || op == Opcode.INVOKE_VIRTUAL_RANGE) &&
        ref.definingClass == TYPEFACE_BUILDER && ref.name == "build" &&
        ref.parameterTypes.isEmpty() && ref.returnType == TYPEFACE -> true
    (op == Opcode.INVOKE_STATIC || op == Opcode.INVOKE_STATIC_RANGE) &&
        ref.definingClass == TYPEFACE && ref.name == "createFromFile" &&
        (ref.parameterTypes.map(CharSequence::toString) == listOf(FILE_DESC) ||
            ref.parameterTypes.map(CharSequence::toString) == listOf(STRING_DESC)) &&
        ref.returnType == TYPEFACE -> true
    (op == Opcode.INVOKE_STATIC || op == Opcode.INVOKE_STATIC_RANGE) &&
        ref.definingClass == TYPEFACE && ref.name == "createFromAsset" &&
        ref.parameterTypes.map(CharSequence::toString) == listOf(ASSET_MANAGER, STRING_DESC) &&
        ref.returnType == TYPEFACE -> true
    (op == Opcode.INVOKE_VIRTUAL || op == Opcode.INVOKE_VIRTUAL_RANGE) &&
        ref.definingClass == RESOURCES && ref.name == "getFont" &&
        ref.parameterTypes.map(CharSequence::toString) == listOf("I") &&
        ref.returnType == TYPEFACE -> true
    else -> false
}

@Suppress("unused")
val customFontStudioPatch = bytecodePatch(
    name = "Custom app font & UI scale studio",
    description = "Hooks Spotify's native Font.Builder, Typeface.CustomFallbackBuilder, Typeface.Builder, Typeface.createFromFile/Asset & Resources.getFont loaders (preserving icon fonts & bold weights) plus Activity view trees for 6 built-in styles or SAF .ttf/.otf fonts and 85%–135% UI font scale (opt-in).",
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
                    isFontLoaderRef(insn.opcode, ref)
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
                    if (!isFontLoaderRef(insn.opcode, ref)) continue

                    // 1. Track @font resource IDs, asset paths & files right after Font$Builder / Typeface$Builder.<init>
                    // so spoticon/icon/glyph fonts are NEVER replaced on API 26–37.
                    if ((ref.definingClass == FONT_BUILDER || ref.definingClass == TYPEFACE_BUILDER) && ref.name == "<init>") {
                        val params = ref.parameterTypes.map(CharSequence::toString)
                        val track = when (params) {
                            listOf(RESOURCES, "I") -> when (insn) {
                                is FiveRegisterInstruction ->
                                    "invoke-static { v${insn.registerD}, v${insn.registerE} }, $FONT_MANAGER_CLASS->onFontResourceId(${RESOURCES}I)V"
                                is RegisterRangeInstruction -> {
                                    val rRes = insn.startRegister + 1
                                    val rId = insn.startRegister + 2
                                    "invoke-static/range { v$rRes .. v$rId }, $FONT_MANAGER_CLASS->onFontResourceId(${RESOURCES}I)V"
                                }
                                else -> null
                            }
                            listOf(ASSET_MANAGER, STRING_DESC) -> {
                                val rPath = when (insn) {
                                    is FiveRegisterInstruction -> insn.registerE
                                    is RegisterRangeInstruction -> insn.startRegister + 2
                                    else -> -1
                                }
                                if (rPath >= 0) "invoke-static/range { v$rPath .. v$rPath }, $FONT_MANAGER_CLASS->onFontName($STRING_DESC)V" else null
                            }
                            listOf(STRING_DESC) -> {
                                val rPath = when (insn) {
                                    is FiveRegisterInstruction -> insn.registerD
                                    is RegisterRangeInstruction -> insn.startRegister + 1
                                    else -> -1
                                }
                                if (rPath >= 0) "invoke-static/range { v$rPath .. v$rPath }, $FONT_MANAGER_CLASS->onFontName($STRING_DESC)V" else null
                            }
                            listOf(FILE_DESC) -> {
                                val rFile = when (insn) {
                                    is FiveRegisterInstruction -> insn.registerD
                                    is RegisterRangeInstruction -> insn.startRegister + 1
                                    else -> -1
                                }
                                if (rFile >= 0) "invoke-static/range { v$rFile .. v$rFile }, $FONT_MANAGER_CLASS->onFontFile($FILE_DESC)V" else null
                            }
                            else -> null
                        }
                        if (track != null) {
                            m.addInstruction(idx + 1, track)
                            hooked++
                        }
                        continue
                    }

                    // 2. Replace 1-arg / 2-arg Typeface factory & builder build() calls cleanly
                    val rep = when {
                        ref.definingClass == CUSTOM_FALLBACK_BUILDER && ref.name == "build" -> {
                            val r = when (insn) {
                                is FiveRegisterInstruction -> insn.registerC
                                is RegisterRangeInstruction -> insn.startRegister
                                else -> -1
                            }
                            if (r >= 0) "invoke-static/range { v$r .. v$r }, $FONT_MANAGER_CLASS->buildCustomFallback(Ljava/lang/Object;)$TYPEFACE" else null
                        }
                        ref.definingClass == TYPEFACE_BUILDER && ref.name == "build" -> {
                            val r = when (insn) {
                                is FiveRegisterInstruction -> insn.registerC
                                is RegisterRangeInstruction -> insn.startRegister
                                else -> -1
                            }
                            if (r >= 0) "invoke-static/range { v$r .. v$r }, $FONT_MANAGER_CLASS->buildTypeface($TYPEFACE_BUILDER)$TYPEFACE" else null
                        }
                        ref.definingClass == TYPEFACE && ref.name == "createFromFile" -> {
                            val param = ref.parameterTypes.first().toString()
                            val r = when (insn) {
                                is FiveRegisterInstruction -> insn.registerC
                                is RegisterRangeInstruction -> insn.startRegister
                                else -> -1
                            }
                            if (r >= 0) "invoke-static/range { v$r .. v$r }, $FONT_MANAGER_CLASS->createFromFile($param)$TYPEFACE" else null
                        }
                        ref.definingClass == TYPEFACE && ref.name == "createFromAsset" -> {
                            when (insn) {
                                is FiveRegisterInstruction ->
                                    "invoke-static { v${insn.registerC}, v${insn.registerD} }, $FONT_MANAGER_CLASS->createFromAsset($ASSET_MANAGER$STRING_DESC)$TYPEFACE"
                                is RegisterRangeInstruction -> {
                                    val last = insn.startRegister + 1
                                    "invoke-static/range { v${insn.startRegister} .. v$last }, $FONT_MANAGER_CLASS->createFromAsset($ASSET_MANAGER$STRING_DESC)$TYPEFACE"
                                }
                                else -> null
                            }
                        }
                        ref.definingClass == RESOURCES && ref.name == "getFont" -> {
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
        Logger.getLogger("SpotifyFontStudio").info("Hooked $hooked native font loader sites (Font.Builder/CustomFallback/Builder/File/Asset/Resources)")
    }
}
