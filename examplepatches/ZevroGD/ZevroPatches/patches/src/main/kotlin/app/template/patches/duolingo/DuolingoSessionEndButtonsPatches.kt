package app.template.patches.duolingo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intOption

/**
 * Makes the Continue button of the lesson end screens appear sooner.
 *
 * Two kinds of page:
 * - Pages that use the shared button bar (`SessionEndButtonsFragment`: streak, friend streak, daily quests, XP boost
 *   and so on). Their view model builds a `DelaySessionEndCtaConfig` (`k3b`) per page. While the config's first flag
 *   (`shouldShowCtaAnimation`) is true, the buttons stay invisible until the page calls `frz.b` when its own animation
 *   is done, then fade in after the config's delay. With the flag false, the buttons are simply visible from the
 *   start. That path already exists for pages that do not animate their buttons.
 * - Pages that fade their own button in with `hl3.u` (the lesson summary, the Friends Quest intro and the Add Friend
 *   Quest card). The lesson summary builds that fade while it is set up and plays it only after its stat cards finish.
 *
 * Hooks, used when `showImmediately` is on:
 * - `k3b.<init>`: clears the flag and zeroes the delay. Only parameter registers are written, because the
 *   constructor has no locals.
 * - `hl3.u`: makes the button visible and opaque on the spot and zeroes the fade duration, so the animation that runs
 *   later has nothing left to change. `hl3.u` has locals, so `v0` is free at its entry.
 *
 * With `showImmediately` off, `delayMs` replaces the delay in `k3b.<init>` and `fadeMs` the duration in `hl3.u`
 * (-1 keeps Duolingo's value).
 *
 * What it leaves untouched: how long each page's own animation takes, and pages that run their own Continue logic
 * outside these two paths (for example the roleplay and video call end pages).
 */
val duolingoInstantSessionEndButtonsPatch = bytecodePatch(
    name = "Instant lesson end buttons",
    description = "Shows the Continue button of the lesson end screens right away instead of waiting for each screen's animation, or lets you set the fade-in delay and duration.",
) {
    compatibleWith(duolingoCompatibility)

    val showImmediately by booleanOption(
        key = "showImmediately",
        default = true,
        title = "Show buttons immediately",
        description = "Shows the Continue button as soon as the screen appears, without waiting for any animation. " +
            "Turn this off to set the fade-in delay and duration yourself.",
    )

    val delayMs by intOption(
        key = "delayMs",
        default = 0,
        title = "Fade-in delay (ms)",
        description = "Only used when \"Show buttons immediately\" is off. How long the buttons wait before they start to fade in. -1 keeps Duolingo's own delay.",
        validator = { it != null && it in -1..60_000 },
    )

    val fadeMs by intOption(
        key = "fadeMs",
        default = 0,
        title = "Fade-in duration (ms)",
        description = "Only used when \"Show buttons immediately\" is off. How long the fade-in itself takes. -1 keeps Duolingo's own duration.",
        validator = { it != null && it in -1..60_000 },
    )

    execute {
        val instant = showImmediately != false
        val delay = if (instant) 0 else delayMs ?: -1
        val fade = if (instant) 0 else fadeMs ?: -1

        val constructorSmali = buildList {
            if (instant) add("const/4 p5, 0x0")
            if (delay >= 0) add("const-wide/32 p1, 0x${delay.toString(16)}")
        }
        if (constructorSmali.isNotEmpty()) {
            SessionEndCtaConfigConstructorFingerprint.method.addInstructions(0, constructorSmali.joinToString("\n"))
        }

        val fadeSmali = buildList {
            if (instant) {
                add("const/high16 v0, 0x3f800000")
                add("invoke-virtual {p0, v0}, Landroid/view/View;->setAlpha(F)V")
                add("const/4 v0, 0x0")
                add("invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V")
            }
            if (fade >= 0) add("const-wide/32 p1, 0x${fade.toString(16)}")
        }
        if (fadeSmali.isNotEmpty()) {
            SessionEndButtonFadeFingerprint.method.addInstructions(0, fadeSmali.joinToString("\n"))
        }
    }
}
