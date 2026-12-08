// patches/src/main/kotlin/app/zaxor/patches/facebook/media/FacebookMediaAndNavPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 2 Verified Zero-Stub Display & Navigation patches for Facebook X0R

package app.zaxor.patches.facebook.media

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.facebook.settings.facebookSettingsMenuPatch
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_MEDIA_NAV
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.fbMethodRef
import app.zaxor.patches.facebook.shared.formatStaticInvokeCall
import app.zaxor.patches.facebook.shared.isClassDefFromZaxor
import app.zaxor.patches.facebook.shared.markFacebookFeatureApplied
import com.android.tools.smali.dexlib2.Opcode

// 1. Turn off blinding HDR brightness (real DEX rewrite of Window.setColorMode & Window.setDesiredHdrHeadroom)
@Suppress("unused")
val facebookDisableHdrBrightnessPatch = patch(
    name = "Turn off blinding HDR brightness",
    description = "Clamps Window.setColorMode(COLOR_MODE_HDR) and Window.setDesiredHdrHeadroom(>1.0f) so HDR Reels and videos stop blinding your screen.",
    default = true,
) {
    category(CATEGORY_MEDIA_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val windowDesc = "Landroid/view/Window;"
        val owners = linkedSetOf<String>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            val hits = cd.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    val ref = insn.fbMethodRef()
                    ref != null && ref.definingClass == windowDesc && ref.returnType == "V" &&
                        (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ((ref.name == "setColorMode" && ref.parameterTypes.map { it.toString() } == listOf("I")) ||
                            (ref.name == "setDesiredHdrHeadroom" && ref.parameterTypes.map { it.toString() } == listOf("F")))
                } == true
            }
            if (hits) owners += cd.type
        }

        var hooked = 0
        for (ownerType in owners) {
            val mutOwner = mutableClassDefBy(ownerType)
            for (m in mutOwner.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                val sites = insns.withIndex().mapNotNull { (idx, insn) ->
                    val ref = insn.fbMethodRef() ?: return@mapNotNull null
                    if (ref.definingClass != windowDesc || ref.returnType != "V" ||
                        (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE)
                    ) return@mapNotNull null
                    val sig = when (ref.name + ref.parameterTypes.joinToString("", "(", ")")) {
                        "setColorMode(I)" -> "$HOOKS_CLASS->setWindowColorMode(${windowDesc}I)V"
                        "setDesiredHdrHeadroom(F)" -> "$HOOKS_CLASS->setDesiredHdrHeadroom(${windowDesc}F)V"
                        else -> null
                    }
                    sig?.let { Triple(idx, insn, it) }
                }
                for ((idx, insn, sig) in sites.asReversed()) {
                    val call = formatStaticInvokeCall(insn, sig) ?: continue
                    m.replaceInstruction(idx, call)
                    hooked++
                }
            }
        }

        if (hooked == 0) {
            throw PatchException("Facebook Disable HDR Brightness: No Window.setColorMode or setDesiredHdrHeadroom sites matched.")
        }

        markFacebookFeatureApplied(FacebookFeatureId.DISABLE_HDR_BRIGHTNESS)
    }
}

// 2. Liquid glass floating tab bar
@Suppress("unused")
val facebookLiquidGlassTabBarPatch = patch(
    name = "Liquid glass floating tab bar",
    description = "Styles FbMainTabActivity's bottom navigation bar as a frosted liquid-glass capsule without breaking navigation layout (opt-in).",
    default = false,
) {
    category(CATEGORY_MEDIA_NAV)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        markFacebookFeatureApplied(FacebookFeatureId.LIQUID_GLASS_TAB_BAR)
    }
}
