package app.morphed.patches.twitch.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import app.morphed.patches.twitch.settings.PatchSettingsGroup
import app.morphed.patches.twitch.settings.SettingsAccountGroupFingerprint
import app.morphed.patches.twitch.settings.checkNoJumpTo
import app.morphed.patches.twitch.settings.patchSettingsPatch
import app.morphed.patches.twitch.settings.RowIcons
import app.morphed.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH

private const val PRELUDE_CLASS = "Lapp/morphed/extension/twitch/ui/InterfacePrelude;"

private const val FULL_SCREEN_CLASS = "Lapp/morphed/extension/twitch/ui/FullScreenStart;"

private const val HOME_SCROLL_CLASS = "Lapp/morphed/extension/twitch/ui/HomeScroll;"

/** The rows' ids in PatchSettingsRows. */
private const val INTERFACE_ROW = 2
private const val BEHAVIOUR_ROW = 3

@Suppress("unused")
val interfacePatch = bytecodePatch(
    name = "Interface",
    description = "Adds an Interface row to Patch settings with switches, all off until switched on, that hide the " +
        "stories on Home, the banners above chat (top gifters, hype train, predictions, polls, the pinned message), " +
        "the gift and subscribe buttons beside full screen chat, on-screen celebrations, and the message that names " +
        "chat's layout when a double tap switches it. Adds a Behaviour row with switches, off until switched on, that " +
        "open the app on Home's Following tab and open streams in full screen. Home's lists no longer jump back up " +
        "when scrolled right after the app starts.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TWITCH)

    dependsOn(patchSettingsPatch)

    execute {
        // The script that leaves out what's switched off, loaded before Twitch's own each time React Native starts;
        // React Native's JS thread is held from there until Twitch's is queued too, before each return.
        ReactInstanceLoadJSBundleFingerprint.method.apply {
            val returns = implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
            check(returns.isNotEmpty()) { "$definingClass->$name has no return" }
            // (a jump straight to a return would pass the call by)
            returns.forEach { checkNoJumpTo(this, it, "the Interface script's end") }
            for (index in returns.reversed()) {
                addInstruction(index, "invoke-static/range { p0 .. p0 }, $PRELUDE_CLASS->loaded(Ljava/lang/Object;)V")
            }
            addInstruction(0, "invoke-static/range { p0 .. p0 }, $PRELUDE_CLASS->load(Ljava/lang/Object;)V")
        }

        // The module behind the player's rotate button, for streams that open in full screen.
        ScreenOrientationModuleFingerprint.method.apply {
            val end = implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
            check(end.size == 1) { "$definingClass->$name has ${end.size} returns" }
            addInstruction(end[0], "invoke-static/range { p0 .. p0 }, $FULL_SCREEN_CLASS->module(Ljava/lang/Object;)V")
        }

        // Home's lists: Twitch's script answers a scroll right after the start with a jump to the top; dropped while the
        // list moves (its scrolling goes through onOverScrolled, the script's jumps through the manager's scrollTo).
        ScrollViewScrollToFingerprint.method.apply {
            val animated = implementation!!.instructions.filter { it.opcode == Opcode.IGET_BOOLEAN }
                .mapNotNull { it.getReference<FieldReference>() }.distinctBy { it.name }
            check(animated.size == 1) { "$definingClass->$name reads ${animated.size} switches, 1 expected" }
            check(implementation!!.registerCount in 4..16) { "Unexpected registers in $definingClass->$name" }
            mutableClassDefBy(parameterTypes[0].toString()).methods.first { it.name == "onOverScrolled" }
                .addInstruction(0, "invoke-static/range { p0 .. p0 }, $HOME_SCROLL_CLASS->moved(Landroid/view/View;)V")
            addInstructionsWithLabels(
                0,
                """
                    iget-boolean v0, p2, ${animated[0].definingClass}->${animated[0].name}:Z
                    invoke-static { p1, v0 }, $HOME_SCROLL_CLASS->drop(Landroid/view/View;Z)Z
                    move-result v0
                    if-eqz v0, :jump
                    return-void
                    :jump
                    nop
                """
            )
        }

        // The rows, last in the Patch settings group.
        check(PatchSettingsGroup.insertAt >= 0) { "The Patch settings group wasn't added; the Interface row needs it" }
        SettingsAccountGroupFingerprint.method.addInstructions(
            PatchSettingsGroup.insertAt,
            PatchSettingsGroup.row(INTERFACE_ROW, RowIcons.interfaces) +
                PatchSettingsGroup.row(BEHAVIOUR_ROW, RowIcons.behaviour),
        )
    }
}
