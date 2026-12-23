/*
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 *
 * Modified for HushPine (PineDrama), 2026: PineDrama's tabs, and only the filters, the strip of
 * names and the badges.
 */
package app.morphe.patches.pinedrama.misc.navigation

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PATCH_NAME = "Feed and bottom tabs"
private const val TABS = "Lapp/morphe/extension/pinedrama/navigation/NavigationTabsFilter;"
private const val BADGES = "Lapp/morphe/extension/pinedrama/navigation/TabBadges;"

/** Every list the getter hands back passes through [filter] on its way out. */
internal fun MutableMethod.filterTabList(filter: String) {
    val returns = implementation!!.instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_OBJECT }
        .map { it.index }
    returns.asReversed().forEach { index ->
        val register = (implementation!!.instructions[index] as OneRegisterInstruction).registerA
        addInstructionsAtControlFlowLabel(
            index,
            """
                invoke-static/range { v$register .. v$register }, $TABS->$filter(Ljava/util/List;)Ljava/util/List;
                move-result-object v$register
            """,
        )
    }
}

/** The visibility a badge setter was handed goes through [hook] before PineDrama uses it. */
internal fun MutableMethod.answerBadgeVisibility(hook: String) = addInstructions(
    0,
    """
        invoke-static/range { p1 .. p1 }, $BADGES->$hook(I)I
        move-result p1
    """,
)

@Suppress("unused")
val feedTabsPatch = bytecodePatch(
    name = "Feed and bottom tabs",
    description = "Lets you choose which tabs show above the feed and along the bottom, and hide " +
        "the names above the feed or the unread badges on the bottom tabs. Starts off. Turn it " +
        "on in HushPine settings > Feed tabs.",
    default = true,
) {
    category("Interface")
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        // One method answering to both scenes would take both hooks and leave the other list
        // unfiltered, with nothing failing.
        val top = TopTabModelListFingerprint.method
        val bottom = BottomTabModelListFingerprint.method
        if (top.name == bottom.name) throw PatchException("$PATCH_NAME: both tab lists resolved to ${top.name}.")
        top.filterTabList("filterTopTabs")
        bottom.filterTabList("filterBottomTabs")

        TopTabLayoutConstructorFingerprint.method.apply {
            val returns = implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
            val end = returns.singleOrNull()
                ?: throw PatchException("$PATCH_NAME: TopTabLayoutAbility's constructor returns in ${returns.size} places, not one.")
            addInstructionsAtControlFlowLabel(
                end,
                "invoke-static/range { p1 .. p1 }, $TABS->onTabStrip(Landroid/view/View;)V",
            )
        }

        // Every show of a red count or a dot passes through the tab icon's own setter, so the
        // visibility is answered there, and a repeated update can't bring a hidden badge back.
        val countSetter = TabCountDotVisibilityFingerprint.method
        val icon = classDefBy(countSetter.definingClass)
        if (icon.methods.none { it.name == "getCountDotView" } || icon.methods.none { it.name == "getRedDotVIew" }) {
            throw PatchException("$PATCH_NAME: ${icon.type} has no badge views, so it isn't the tab icon.")
        }
        val dotSetter = TabDotVisibilityFingerprint.match(icon).method
        countSetter.answerBadgeVisibility("countDotVisibility")
        dotSetter.answerBadgeVisibility("tabDotVisibility")

        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableFeedTabs()V",
        )
    }
}
