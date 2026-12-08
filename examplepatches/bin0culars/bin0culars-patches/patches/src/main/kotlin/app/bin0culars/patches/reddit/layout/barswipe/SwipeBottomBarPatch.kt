package app.bin0culars.patches.reddit.layout.barswipe

import app.bin0culars.patches.reddit.layout.autoscroll.ScreenAttachFingerprint
import app.bin0culars.patches.reddit.layout.bottombar.BottomBarStateChangeFingerprint
import app.bin0culars.patches.reddit.layout.bottombar.disableBottomBarAutoHidePatch
import app.bin0culars.patches.reddit.layout.glassnav.BottomNavBarHeightFingerprint
import app.bin0culars.patches.reddit.layout.glassnav.NavScreenContentStateToStringFingerprint
import app.bin0culars.patches.reddit.layout.glassnav.isNavScreenContentStateInit
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.NAV_BEHAVIOUR
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.NAVIGATION
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/SwipeBottomBarPatch;"

@Suppress("unused")
val swipeBottomBarPatch =
    patch(
        name = "Swipe on bottom bar to hide or pin",
        description = "Swipe down on the bottom bar to hide it, swipe up to keep it visible. Turn it on in Settings → bin0culars mods.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        category(PatchCategory.NAVIGATION)
        dependsOn(binocularsModsSettingsPatch, disableBottomBarAutoHidePatch)
        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "swipe_bottom_bar",
                    section = NAVIGATION,
                    title = "Swipe on bar to hide or pin it",
                    summary = "Swipe down on the navigation bar to let it hide while scrolling, swipe up to keep it visible. Switches \"Keep bar visible\" for you.",
                    aiHint = "Use a quick up or down gesture on the bottom tabs to lock or auto-hide",
                    default = true,
                    group = NAV_BEHAVIOUR,
                ),
            )

            val barStateMethod = BottomBarStateChangeFingerprint.method
            val barStateRef = "${barStateMethod.definingClass}->${barStateMethod.name}(F)V"
            Fingerprint(definingClass = EXTENSION_CLASS, name = "setBarFraction").method.addInstructions(
                0,
                """
                    check-cast p0, Lcom/reddit/launch/bottomnav/BottomNavScreen;
                    invoke-virtual { p0, p1 }, $barStateRef
                    return-void
                """.trimIndent(),
            )

            // Runs before DisableBottomBarAutoHidePatch's index-0 hook so onBarFraction sees the raw value.
            barStateMethod.addInstructions(
                0,
                "invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->onBarFraction(F)V",
            )

            val barHeightMethod = BottomNavBarHeightFingerprint.method
            val literalIndex = BottomNavBarHeightFingerprint.instructionMatches[0].index
            // Scan forward from 50f in case GlassNavigationPatch already inserted barRowHeight before add-float/2addr.
            val addIndex = ((literalIndex + 1) until barHeightMethod.instructions.size).firstOrNull { i ->
                barHeightMethod.instructions[i].opcode == Opcode.ADD_FLOAT_2ADDR
            } ?: throw PatchException("Could not find add-float/2addr after 50f in BottomNavBarHeightFingerprint")
            val barHeightReg = barHeightMethod.getInstruction<TwoRegisterInstruction>(addIndex).registerA
            val invokeHeight = if (barHeightReg > 15) {
                "invoke-static/range { v$barHeightReg .. v$barHeightReg }, $EXTENSION_CLASS->onBarHeight(F)F"
            } else {
                "invoke-static { v$barHeightReg }, $EXTENSION_CLASS->onBarHeight(F)F"
            }
            barHeightMethod.addInstructions(
                addIndex + 1,
                """
                    $invokeHeight
                    move-result v$barHeightReg
                """.trimIndent(),
            )

            NavScreenContentStateToStringFingerprint.classDefOrNull
                ?.methods
                ?.firstOrNull { it.isNavScreenContentStateInit() }
                ?.addInstructions(
                    0,
                    "invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->onShowBottomNav(Z)V",
                )

            ScreenAttachFingerprint.method.addInstructions(
                0,
                "invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->onScreenAttached(Ljava/lang/Object;Landroid/view/View;)V",
            )
        }
    }
