package app.template.patches.hogwartsmystery

import app.morphe.patcher.patch.RawResourcePatchBuilder
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.stringOption

internal fun hogwartsPatch(name: String, description: String, block: RawResourcePatchBuilder.() -> Unit) =
    rawResourcePatch(name = name, description = description, default = false) {
        compatibleWith(hogwartsCompatibility)
        dependsOn(verifyHogwartsBuild)
        block()
    }

@Suppress("unused")
val fasterHogwartsDialogue = hogwartsPatch(
    name = "Faster dialogue text",
    description = "Reveals dialogue text at 100 characters per second. Dialogue choices and manual advancement remain available.",
) {
    execute {
        // HPTypewriterLabel::applyDefaults has separate configured and fallback rate paths.
        editPotterLibraries(
            arm64 = listOf(
                PotterEdit(0x032ddf04, "0000221e", "0059a852"),
                PotterEdit(0x032ddf0c, "605209bd", "605209b9"),
                PotterEdit(0x032ddf44, "0000221e", "0059a852"),
                PotterEdit(0x032ddf4c, "605209bd", "605209b9"),
            ),
            x64 = listOf(
                PotterEdit(0x032957ef, "f30f2ac0f30f118370090000", "c783700900000000c8426690"),
                PotterEdit(0x0329582e, "f30f2ac0f30f118370090000", "c783700900000000c8426690"),
            ),
        )
    }
}

@Suppress("unused")
val fasterHogwartsActionFeedback = hogwartsPatch(
    name = "Faster action feedback",
    description = "Shortens the action button's local progress feedback from 0.3 to 0.125 seconds.",
) {
    execute {
        // InteractionActionButton::updateStats shares this duration with its scheduled callbacks.
        // The branch that uses a zero duration still does so.
        editPotterLibraries(
            arm64 = listOf(PotterEdit(0x03403da8, "0101271e", "0110281e")),
            x64 = listOf(PotterEdit(0x033c44be, "f30f100526b74cfe", "f30f1005b2b64cfe")),
        )
    }
}

@Suppress("unused")
val fasterHogwartsInteractionFades = hogwartsPatch(
    name = "Faster interaction fades",
    description = "Speeds up the brief pause and fade in the action-button completion animation.",
) {
    val speed = stringOption(
        key = "speed",
        default = "fast",
        values = mapOf("Normal" to "normal", "Fast" to "fast", "Very Fast" to "very-fast"),
        title = "Interaction fade speed",
        description = "Each stage takes 0.5 seconds on Normal, 0.25 on Fast, or 0.125 on Very Fast.",
        required = true,
    )

    execute {
        // InteractionActionButton::onAdvanceProgress schedules DelayTime, FadeOut and CallFunc.
        // Edit only the two duration inputs to keep the sequence and callback intact.
        val mode = speed.value
        if (mode != "normal") {
            val veryFast = mode == "very-fast"
            val armDuration = if (veryFast) "0010281e" else "00102a1e"
            editPotterLibraries(
                arm64 = listOf(
                    PotterEdit(0x03407798, "00102c1e", armDuration),
                    PotterEdit(0x034077a0, "00102c1e", armDuration),
                ),
                x64 = listOf(
                    PotterEdit(0x033c8171, "f30f1005fb764cfe", if (veryFast) "f30f1005ff794cfe" else "f30f10058b764cfe"),
                    PotterEdit(0x033c8181, "f30f1005eb764cfe", if (veryFast) "f30f1005ef794cfe" else "f30f10057b764cfe"),
                ),
            )
        }
    }
}

@Suppress("unused")
val quickerHogwartsRewardReveals = hogwartsPatch(
    name = "Quicker reward reveals",
    description = "Shortens three pauses in the reward reveal screen while keeping the original reward and collection flow.",
) {
    execute {
        // CollectRewardsVC::continueReveal passes 0.5 seconds to these three DelayTime calls.
        editPotterLibraries(
            arm64 = listOf(
                PotterEdit(0x02715840, "00102c1e", "0010281e"),
                PotterEdit(0x027158ec, "00102c1e", "0010281e"),
                PotterEdit(0x02715980, "00102c1e", "0010281e"),
            ),
            x64 = listOf(
                PotterEdit(0x0260b87e, "f30f1005ee3f28ff", "f30f1005f24228ff"),
                PotterEdit(0x0260b939, "f30f1005333f28ff", "f30f1005374228ff"),
                PotterEdit(0x0260b9e6, "f30f1005863e28ff", "f30f10058a4128ff"),
            ),
        )
    }
}

@Suppress("unused")
val hideHogwartsPaidGreeting = hogwartsPatch(
    name = "Hide automatic paid greeting",
    description = "Hides the paid greeting and two verified automatic starter offers. The shop and manually opened offers remain available.",
) {
    execute {
        hidePotterPaidGreetings()
    }
}

@Suppress("unused")
val quickerHogwartsCosmeticPreview = hogwartsPatch(
    name = "Quicker outfit previews",
    description = "Shortens avatar preview camera transitions when changing clothing categories or slots.",
) {
    execute {
        // CharacterViewerNode::updateConstraints passes the duration to AvatarBuilderSlotTransition.
        editPotterLibraries(
            arm64 = listOf(PotterEdit(0x0263f3a0, "88c9a772", "88b9a772")),
            x64 = listOf(PotterEdit(0x0252564a, "f30f1005daa236ff", "f30f100556a536ff")),
        )
    }
}

@Suppress("unused")
val noHogwartsEnergyConsumption = hogwartsPatch(
    name = "No energy consumption",
    description = "Keeps action costs without debiting energy. By default, each tap advances one point, even at an empty balance.",
) {
    val tapMode = stringOption(
        key = "tapMode",
        default = "manual",
        values = mapOf("One point per tap" to "manual", "Game default" to "game"),
        title = "Interaction taps",
        description = "Advance one point per tap and show progress out of the original cost, or follow the game's tap setting.",
        required = true,
    )

    execute {
        // EnergyPool::checkRemoveEnergy accepts any nonnegative balance after validating it.
        // EnergyPool::tryRemoveEnergy preserves the balance while keeping the original cost
        // and spend flow. onTryFinishAction uses the remaining price even at an empty balance.
        // Manual taps use onTryAction from both touch handlers and show the segmented progress.
        // Scripted progression and the explicit hold callback keep their own dispatch.
        val manual = tapMode.value == "manual"
        editPotterLibraries(
            arm64 = listOf(
                PotterEdit(0x02aa8a88, "730208eb0d030054", "1f0100f10a030054"),
                PotterEdit(0x02aa8d54, "160113cb", "f60308aa"),
                PotterEdit(0x03404a98, "35b1889a", "f50309aa"),
            ) + if (manual) listOf(
                PotterEdit(0x03404984, "a0000036", "05000014"),
                PotterEdit(0x0340a8e0, "a0000036", "05000014"),
                PotterEdit(0x03406ed4, "20010036", "09000014"),
            ) else emptyList(),
            x64 = listOf(
                PotterEdit(0x029e64dc, "4829cb7e5a", "4885c9795a"),
                PotterEdit(0x029e6799, "4929df", "909090"),
                PotterEdit(0x033c50b3, "4c0f4de0", "0f1f4000"),
            ) + if (manual) listOf(
                PotterEdit(0x033c4faf, "7407", "eb07"),
                PotterEdit(0x033cb1d0, "7407", "eb07"),
                PotterEdit(0x033c772e, "742a", "eb2a"),
            ) else emptyList(),
        )
    }
}

@Suppress("unused")
val fasterHogwartsLessonFeedback = hogwartsPatch(
    name = "Faster lesson feedback",
    description = "Shortens the pauses after focus minigames and lesson banners while keeping earned grades and lesson progress.",
) {
    execute {
        // FocusVC::onTap has already stored the earned grade when it schedules
        // the result pause. The two ProjectCompleteViewController waits follow
        // the banner fades, before the original close or button-init callback.
        editPotterLibraries(
            arm64 = listOf(
                PotterEdit(0x02c57680, "0010201e", "00102e1e"),
                PotterEdit(0x0372148c, "0001271e", "00102c1e"),
                PotterEdit(0x03721874, "00102f1e", "00102c1e"),
            ),
            x64 = listOf(
                PotterEdit(0x02bb5449, "f30f10054fa4cdfe", "f30f10050fa2cdfe"),
                PotterEdit(0x037234a8, "f30f1005e4c416fe", "f30f1005c4c316fe"),
                PotterEdit(0x03723908, "f30f100568be16fe", "f30f100564bf16fe"),
            ),
        )
    }
}

@Suppress("unused")
val skipHogwartsLocalQuestWaits = hogwartsPatch(
    name = "Skip local quest waits",
    description = "Experimental. Finishes the local countdown for an already eligible quest through its normal expiry path. Objective cooldowns and event schedules still apply.",
) {
    execute {
        // HPGoalProgress::passTime reaches this subtraction only with a positive
        // whole-goal countdown. Zero selects the existing quest-available branch.
        // Leave the elapsed-time argument intact for the separate timer paths.
        editPotterLibraries(
            arm64 = listOf(PotterEdit(0x0300df30, "080114eb", "080108eb")),
            x64 = listOf(PotterEdit(0x02fa0bdb, "4c29f0", "4829c0")),
        )
    }
}

@Suppress("unused")
val fullHogwartsDuelHealth = hogwartsPatch(
    name = "Full health in duels",
    description = "Keeps your health at its maximum during duels and other turn-based fights. Your opponent still loses health normally.",
) {
    execute {
        // After every hit, status effect and turn, CombatEncounterProgress clamps the player's health (+0x158) and
        // the opponent's (+0x15c) between zero and their maximum. The first three edits make the player's side always
        // yield the maximum. The last one keeps CombatEncounterView::updateQueuedHealth from previewing the loss.
        editPotterLibraries(
            arm64 = listOf(
                PotterEdit(0x02724c40, "00cc211e", "1f2003d5"),
                PotterEdit(0x02724e4c, "00cc221e", "1f2003d5"),
                PotterEdit(0x02725104, "00cc221e", "1f2003d5"),
                PotterEdit(0x02749528, "0028281e", "1f2003d5"),
            ),
            // The x86-64 clamps are vectorized: loading FLT_MAX as the player's health makes min() return the maximum.
            x64 = listOf(
                PotterEdit(0x0261c244, "f30f109758010000", "f30f1015303727ff"),
                PotterEdit(0x0261c49c, "0f109758010000", "0f1015d93427ff"),
                PotterEdit(0x0261c752, "410f108658010000", "0f1005233227ff90"),
                PotterEdit(0x02643e2b, "f3410f1186040d0000", "660f1f840000000000"),
            ),
        )
    }
}
