package io.github.jordanwoodson.patches.twitch.layout

import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH

internal const val LAYOUT_CLASS = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchLayout;"

// isTablet three times (the form factor; the Ultralight player's eligibility, which leaves tablets on the native
// player; and the same check inlined in the main screen's second splash, which only phones get), is_tablet three
// times (cast dialogs), following_drawer_use_sidebar twice (the main screen's onCreate and onConfigurationChanged).
// The welcome screen's isTablet read isn't counted: it is skipped, see below.
private val EXPECTED_READS = mapOf("isTablet" to 3, "is_tablet" to 3, "following_drawer_use_sidebar" to 2)

// The locator of each hooked read: twitch.tablet_layout.<this>_<n>, numbered in the order of the methods' names.
private val READ_LOCATORS = mapOf("isTablet" to "form_factor_read", "is_tablet" to "cast_dialog_read",
    "following_drawer_use_sidebar" to "sidebar_read")

@Suppress("unused")
val tabletLayoutPatch = bytecodePatch(
    name = "Tablet layout",
    description = "Adds a switch that makes Twitch treat the phone as a tablet: Home and the player rotate, the " +
        "player shows chat beside the video in landscape, and a navigation rail on the left replaces the bottom " +
        "bar in landscape (and in portrait too with a second switch). Applies after a restart. Starts off. Turn " +
        "it on in Lurk settings > Interface.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)
    execute {
        val bools = TABLET_BOOLS.associateBy { resourceId(ResourceType.BOOL, it) }
        val reads = mutableMapOf<String, Int>()
        val readers = mutableListOf<Pair<String, String>>()
        // The signed-out welcome screen sizes its scrolling text for a tablet's screen (40 sp, each line doubled):
        // that depends on the real screen, so its read is left alone.
        val welcomeText = resourceId(ResourceType.ARRAY, "welcome_exp_text_left_updated")
        var welcomeReads = 0
        TabletBoolFingerprint.matchAll().forEach { match ->
            val method = match.method
            val code = method.implementation!!.instructions
            if (code.any { it.opcode == Opcode.CONST && (it as NarrowLiteralInstruction).wideLiteral == welcomeText }) {
                welcomeReads++
                return@forEach
            }
            code.indices.reversed().forEach { index ->
                val instruction = code[index]
                val value = (instruction as? NarrowLiteralInstruction)?.wideLiteral
                val name = bools[value]
                if (instruction.opcode != Opcode.CONST || name == null) return@forEach
                // const vX, R.bool.<name>; invoke-virtual { resources, vX }, getBoolean; move-result vY
                val id = (instruction as OneRegisterInstruction).registerA
                val call = code.getOrNull(index + 1) as? FiveRegisterInstruction
                val reference = (call as? ReferenceInstruction)?.reference as? MethodReference
                val result = code.getOrNull(index + 2)
                if (call == null || reference?.definingClass != "Landroid/content/res/Resources;" ||
                    reference.name != "getBoolean" || call.registerCount != 2 || call.registerD != id ||
                    result?.opcode != Opcode.MOVE_RESULT) {
                    throw PatchException("Twitch: unexpected $name read in ${method.definingClass}->${method.name}")
                }
                val register = (result as OneRegisterInstruction).registerA
                val hook = if (name == "following_drawer_use_sidebar") "navigationRail" else "tablet"
                method.addInstructions(index + 3, """
                    invoke-static/range { v$register .. v$register }, $LAYOUT_CLASS->$hook(Z)Z
                    move-result v$register
                """)
                reads[name] = (reads[name] ?: 0) + 1
                readers += name to "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"
            }
        }
        if (reads != EXPECTED_READS) throw PatchException("Twitch: expected tablet switch reads $EXPECTED_READS, found $reads")
        if (welcomeReads != 1) throw PatchException("Twitch: expected one welcome screen tablet read, found $welcomeReads")
        readers.groupBy({ it.first }, { it.second }).forEach { (name, methods) ->
            methods.distinct().sorted().forEachIndexed { number, reader ->
                Locators.record("twitch.tablet_layout.${READ_LOCATORS.getValue(name)}_${number + 1}", reader)
            }
        }

        twitchSettings.add(
            SwitchSetting("tablet_layout", "Tablet layout",
                "Twitch's tablet interface on this phone: Home and the player rotate, chat sits beside the video in " +
                    "landscape, and a navigation rail replaces the bottom bar in landscape.",
                Section.INTERFACE, default = false, restart = true),
            SwitchSetting("tablet_rail_portrait", "Navigation rail in portrait",
                "Keep the navigation rail when the phone is upright too. Signed in, Twitch opens its Following " +
                    "sidebar next to the rail, which covers most of the screen until it's closed.",
                Section.INTERFACE, default = false, parent = "tablet_layout", restart = true),
        )
    }
}
