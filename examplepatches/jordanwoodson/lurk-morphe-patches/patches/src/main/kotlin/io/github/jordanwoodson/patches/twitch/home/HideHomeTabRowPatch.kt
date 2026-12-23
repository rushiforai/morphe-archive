package io.github.jordanwoodson.patches.twitch.home

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.settings.ChoiceSetting
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.replaceInstruction
import io.github.jordanwoodson.patches.twitch.shared.twitchHermes
import io.github.jordanwoodson.patches.twitch.shared.twitchHermesPatch
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val TAB_ROW = "hide_home_tabs"
private const val TAB_LAYOUT = "Lcom/google/android/material/tabs/TabLayout;"

@Suppress("unused")
val hideHomeTabRowPatch = bytecodePatch(
    name = "Hide Home's tab row",
    description = "Hides the Following, Live and Clips tabs at the top of Home, always or when only one is left.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch, twitchHermesPatch)
    execute {
        hideNativeTabRow()
        // React Native Home and the placeholder it shows while loading draw the same component. It takes the space of
        // the row from its layout, so without the row the feed moves up.
        twitchHermes.returnAtEntry("FeedTabsRow", TAB_ROW, defaultEnabled = false)
        twitchSettings.add(ChoiceSetting(TAB_ROW, "Hide Home's tab row",
            "The Following, Live and Clips tabs at the top of Home. Swiping sideways still changes the page.",
            Section.INTERFACE, default = "0",
            choices = listOf("Twitch's default (shown)" to "0", "When only one tab is left" to "1", "Always" to "2"),
            restart = true))
    }
}

/** Native Home has two rows for its tabs, of which it shows one, if there is more than one tab, and hides the other. */
private fun BytecodePatchContext.hideNativeTabRow() {
    val method = HomeTabRowFingerprint.twitchMatch("Home tab row").method
    val instructions = method.implementation!!.instructions.toList()
    fun call(index: Int) = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
    val shown = instructions.indices.filter { call(it)?.name == "setVisibility" && call(it)?.definingClass == "Landroid/view/View;" }
        .takeIf { it.size == 2 && it[1] == it[0] + 1 && instructions[it[0]].opcode == Opcode.INVOKE_VIRTUAL }?.first()
        ?: throw PatchException("Twitch: Home's tab rows are no longer shown and hidden together")
    val row = instructions[shown] as FiveRegisterInstruction
    // The row that is shown is the one the pager's tabs go into right after.
    val attached = (shown + 2 until instructions.size).first { call(it)?.parameterTypes?.firstOrNull()?.toString() == TAB_LAYOUT }
    if (attached > shown + 12 || (instructions[attached] as FiveRegisterInstruction).registerD != row.registerC) {
        throw PatchException("Twitch: Home shows another tab row than the one it fills")
    }
    method.replaceInstruction(shown, invokeStatic(
        "Lio/github/jordanwoodson/extension/shared/twitch/TwitchHome;->showTabs(Landroid/view/View;I)V", row.registerC, row.registerD))
}
