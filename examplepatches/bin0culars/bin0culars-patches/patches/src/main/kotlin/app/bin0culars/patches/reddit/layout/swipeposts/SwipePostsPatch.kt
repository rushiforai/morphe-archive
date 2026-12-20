package app.bin0culars.patches.reddit.layout.swipeposts

import app.bin0culars.patches.reddit.layout.autoscroll.MainActivityResumeFingerprint
import app.bin0culars.patches.reddit.layout.quickbuttons.feedMenuActionPatch
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsChoice
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.POSTS_GESTURES
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.POSTS
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsString
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val ACTION_CHOICES = listOf(
    BinocularsModsChoice("none", "Nothing"),
    BinocularsModsChoice("save", "Save or unsave"),
    BinocularsModsChoice("hide", "Hide"),
    BinocularsModsChoice("viewed", "Mark as viewed"),
    BinocularsModsChoice("follow", "Follow post"),
    BinocularsModsChoice("show_fewer", "Show fewer posts like this"),
    BinocularsModsChoice("report", "Report"),
    BinocularsModsChoice("menu", "Open ⋮ menu"),
)

private val SWIPE_STRINGS = listOf(
    "bin0culars_swipe_save" to "Save",
    "bin0culars_swipe_hide" to "Hide",
    "bin0culars_swipe_viewed" to "Viewed",
    "bin0culars_swipe_viewed_needs_hide" to "Turn on Hide viewed posts to use Mark as viewed",
    "bin0culars_swipe_follow" to "Follow",
    "bin0culars_swipe_show_fewer" to "Show fewer",
    "bin0culars_swipe_report" to "Report",
    "bin0culars_swipe_menu" to "More",
)

@Suppress("unused")
val swipePostsPatch =
    patch(
        name = "Swipe posts",
        description = "Swipe a post in the feed left or right to hide it, save it or run another action. Turn it on in Settings → bin0culars mods.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        category(PatchCategory.POSTS)
        dependsOn(binocularsModsSettingsPatch, feedMenuActionPatch)
        extendWith("extensions/extension.mpe")

        execute {
            registerSettings()
            hookFeedCardClicks()
            hookHiddenPostRow()
            hookSwipePostsBridges()
            MainActivityResumeFingerprint.method.addInstructions(
                0,
                "invoke-static { p0 }, $EXTENSION_CLASS->onActivityResumed(Landroid/app/Activity;)V",
            )
        }
    }

private fun registerSettings() {
    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "swipe_posts",
            section = POSTS,
            title = "Swipe posts",
            summary = "Swipe a post left or right like a card. Needs Swipe between feeds (under Home feed tabs) turned off. Posts you swipe also count as viewed for Hide viewed posts.",
            aiHint = "Swipe gestures on feed posts to hide, save or report them, like Tinder cards",
            default = false,
            group = POSTS_GESTURES,
            blockedByKey = "home_feed_tabs_swipe",
        ),
        afterKey = "viewed_posts_page",
    )
    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "swipe_posts_right",
            section = POSTS,
            parentKey = "swipe_posts",
            title = "Swipe right",
            summary = "What happens when you swipe a post to the right.",
            aiHint = "Action for swiping a feed post to the right",
            choices = ACTION_CHOICES,
            defaultChoice = "save",
            group = POSTS_GESTURES,
            restartRequired = false,
        ),
        afterKey = "swipe_posts",
    )
    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "swipe_posts_left",
            section = POSTS,
            parentKey = "swipe_posts",
            title = "Swipe left",
            summary = "What happens when you swipe a post to the left.",
            aiHint = "Action for swiping a feed post to the left",
            choices = ACTION_CHOICES,
            defaultChoice = "hide",
            group = POSTS_GESTURES,
            restartRequired = false,
        ),
        afterKey = "swipe_posts_right",
    )
    for ((name, value) in SWIPE_STRINGS) {
        addBinocularsModsString(name, value)
    }
}

private fun hookFeedCardClicks() {
    val matches = FeedCardClickFingerprint.matchAll()
    if (matches.isEmpty()) {
        throw PatchException("FeedCardClickFingerprint did not match any methods.")
    }
    for (match in matches) {
        val callMatch = match.instructionMatches[1]
        val vM = callMatch.instruction.registersUsed.first()
        val modifierType = callMatch.methodReference.parameterTypes[0].toString()
        match.method.addInstructions(
            callMatch.index,
            """
                invoke-static/range { v$vM .. v${vM + 9} }, $EXTENSION_CLASS->swipeModifier(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;ZLjava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;I)Ljava/lang/Object;
                move-result-object v$vM
                check-cast v$vM, $modifierType
            """.trimIndent(),
        )
    }
}

private fun hookHiddenPostRow() {
    val invokeMatch = HiddenPostRowFingerprint.instructionMatches[1]
    val method = HiddenPostRowFingerprint.method
    val instructions = method.instructions
    val endIndex = minOf(instructions.size - 1, invokeMatch.index + 10)
    val addIndex = (invokeMatch.index + 1..endIndex).firstOrNull { index ->
        val inst = instructions[index]
        if (inst.opcode != Opcode.INVOKE_VIRTUAL) return@firstOrNull false
        val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference
            ?: return@firstOrNull false
        ref.definingClass == "Ljava/util/ArrayList;" &&
            ref.name == "add" &&
            ref.parameterTypes == listOf("Ljava/lang/Object;") &&
            ref.returnType == "Z"
    } ?: throw PatchException("Could not find ArrayList.add after HiddenPostRow <init>")
    val addInst = instructions[addIndex] as? FiveRegisterInstruction
        ?: throw PatchException("ArrayList.add at $addIndex is not a FiveRegisterInstruction")
    val vList = addInst.registerC
    val vElem = addInst.registerD
    method.replaceInstruction(
        addIndex,
        "invoke-static { v$vList, v$vElem }, $EXTENSION_CLASS->addFeedElement(Ljava/util/ArrayList;Ljava/lang/Object;)V",
    )
}
