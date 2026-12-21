package cv.nguoiquanli.nqlpatches.patches.soundcloud

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import cv.nguoiquanli.nqlpatches.patches.shared.uniqueMatch

private const val LIQUID_GLASS_HOOK = "Lcv/nguoiquanli/nqlpatches/extension/soundcloud/LiquidGlassTabBar;"

@Suppress("unused")
val liquidGlassTabBarPatch = bytecodePatch(
    name = "Liquid glass tab bar",
    description = "Replaces SoundCloud's bottom navigation bar and mini-player with a full-width Liquid Glass bar featuring real-time backdrop blur, refraction and RGB dispersion.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(INTERFACE)
    dependsOn(soundCloudExtension)

    execute {
        installSoundCloudOption("Glass")
        listOf(
            "Lcom/soundcloud/android/ui/components/navigations/BottomTabBarRestyle;",
            "Lcom/soundcloud/android/ui/components/navigations/BottomTabBar;",
        ).forEach { targetClass ->
            Fingerprint(
                definingClass = targetClass,
                name = "<init>",
                parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I"),
            ).uniqueMatch().method.apply {
                // Insert before the real return-void instead of "last instruction - 1",
                // so the hook never lands in the wrong place if the constructor ends differently.
                val returnIdx = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
                require(returnIdx >= 0) { "$targetClass.<init> has no return-void" }
                addInstructions(
                    returnIdx,
                    """
                        invoke-static {p0}, $LIQUID_GLASS_HOOK->attach(Landroid/view/View;)V
                    """.trimIndent(),
                )
            }
        }
    }
}
