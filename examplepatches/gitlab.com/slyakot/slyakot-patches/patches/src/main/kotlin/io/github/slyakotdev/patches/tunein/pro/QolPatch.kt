package io.github.slyakotdev.patches.tunein.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import io.github.slyakotdev.patches.tunein.shared.Constants.COMPATIBILITY_TUNEIN

@Suppress("unused")
val qolPatch = patch(
    name = "Skip walls & prompts",
    description = "Skips unprompted sign-in registration walls (startup, play, and favorite " +
        "prompts) while keeping Profile → LOGIN / SIGN UP working, disables TuneIn's in-app " +
        "update prompts so the supported versions keep working, never shows the rate-this-app " +
        "prompt, removes the splash delay, and auto-plays the last station immediately in " +
        "the background on launch with no continue-listening card (respects the Autoplay " +
        "toggle in Settings).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TUNEIN)

    execute {
        // 1. Skip unprompted sign-in registration walls (startup onboarding, play/favorite
        //    prompts) while preserving explicit sign-in from Profile -> "LOGIN / SIGN UP":
        //    - Disable play-action and post-favorite regwall triggers directly so they
        //      never kick the user out of Now Playing.
        //    - Tag the explicit Profile login Intent with `slyakot_explicit_login=true`.
        //    - In RegWallActivity.onCreate, allow tagged explicit logins through; for all
        //      other launches, forward straight to HomeActivity with FLAG_ACTIVITY_NEW_TASK
        //      | FLAG_ACTIVITY_CLEAR_TOP (0x14000000 = 0x14 << 0x18) and finish.
        ShouldShowRegWallPlayFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                const/4 t0, 0x0
                return t0
            """,
        )
        listOf(
            MaybeShowRegWallFavoriteFingerprint,
            MaybeShowRegWallFavoriteFingerprint43,
        ).forEach { fingerprint ->
            fingerprint.matchOrNull()?.method?.addInstructions(0, "return-void")
        }
        // 43.0.1 inlines the play regwall check in Lew7.G: startActivity is only
        // reached after the "user.saw.regwall.play" gate. Nop the startActivity.
        ShouldShowRegWallPlayFingerprint43.matchOrNull()?.let { regwallMatch ->
            val regwallMethod = regwallMatch.method
            val regwallInstructions = regwallMethod.implementation!!.instructions.toList()
            val classIndex = regwallInstructions.indices.firstOrNull { index ->
                regwallInstructions[index].opcode == Opcode.CONST_CLASS &&
                    (regwallInstructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                    "Ltunein/ui/activities/signup/RegWallActivity;"
            } ?: -1
            check(classIndex >= 0) { "Could not locate RegWallActivity class load in Lew7.G" }
            val startIndex = (classIndex until regwallInstructions.size).firstOrNull { index ->
                regwallInstructions[index].opcode == Opcode.INVOKE_VIRTUAL &&
                    (regwallInstructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                    "Landroid/content/Context;->startActivity(Landroid/content/Intent;)V"
            } ?: -1
            check(startIndex >= 0) { "Could not locate RegWall startActivity in Lew7.G" }
            regwallMethod.replaceInstructions(startIndex, "nop")
        }
        UserProfileLoginClickFingerprint.matchOrNull()?.let { loginMatch ->
            val loginMethod = loginMatch.method
            val instructions = loginMethod.implementation!!.instructions.toList()
            val regWallClassIndex = instructions.indices.firstOrNull { index ->
                instructions[index].opcode == Opcode.CONST_CLASS &&
                    (instructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                    "Ltunein/ui/activities/signup/RegWallActivity;"
            } ?: -1
            check(regWallClassIndex >= 0) { "Could not locate RegWallActivity class load in UserProfileFragment login lambda" }
            val intentInitIndex = (regWallClassIndex + 1 until instructions.size).firstOrNull { index ->
                instructions[index].opcode == Opcode.INVOKE_DIRECT &&
                    (instructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                    "Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V"
            } ?: -1
            check(intentInitIndex >= 0) { "Could not locate RegWall Intent constructor in UserProfileFragment login lambda" }
            // Reuse v1 and v2 (both dead right after Intent.<init>(v2, v1)) so register
            // indices stay within v0..v15 (invoke() has 17 locals).
            loginMethod.addInstructions(
                intentInitIndex + 1,
                """
                    const-string v1, "slyakot_explicit_login"
                    const/4 v2, 0x1
                    invoke-virtual {v0, v1, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;
                """,
            )
        }
        UserProfileLoginClickFingerprint43.matchOrNull()?.let { loginMatch ->
            val loginMethod = loginMatch.method
            val instructions = loginMethod.implementation!!.instructions.toList()
            val regWallClassIndex = instructions.indices.firstOrNull { index ->
                instructions[index].opcode == Opcode.CONST_CLASS &&
                    (instructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                    "Ltunein/ui/activities/signup/RegWallActivity;"
            } ?: -1
            check(regWallClassIndex >= 0) { "Could not locate RegWallActivity class load in 43 login click" }
            val intentInitIndex = (regWallClassIndex + 1 until instructions.size).firstOrNull { index ->
                instructions[index].opcode == Opcode.INVOKE_DIRECT &&
                    (instructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                    "Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V"
            } ?: -1
            check(intentInitIndex >= 0) { "Could not locate RegWall Intent constructor in 43 login click" }
            // The Intent is built into p1 in 43 (all argument registers are free here).
            loginMethod.addInstructions(
                intentInitIndex + 1,
                """
                    const-string t0, "slyakot_explicit_login"
                    const/4 t1, 0x1
                    invoke-virtual {p1, t0, t1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;
                """,
            )
        }
        RegWallOnCreateFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                invoke-virtual {p0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;
                move-result-object t0
                if-eqz t0, :skip_regwall
                const-string t1, "slyakot_explicit_login"
                const/4 t2, 0x0
                invoke-virtual {t0, t1, t2}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z
                move-result t0
                if-nez t0, :orig_start
                :skip_regwall
                invoke-super {p0, p1}, Ltunein/ui/activities/TuneInBaseActivity;->onCreate(Landroid/os/Bundle;)V
                new-instance t0, Landroid/content/Intent;
                const-class t1, Ltunein/ui/activities/HomeActivity;
                invoke-direct {t0, p0, t1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V
                const/16 t2, 0x14
                shl-int/lit8 t2, t2, 0x18
                invoke-virtual {t0, t2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;
                move-result-object t0
                invoke-virtual {p0, t0}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                return-void
            """,
            ExternalLabel("orig_start", 0),
        )

        // 2. Disable in-app update prompts: HomeActivity only starts the Play Core
        //    update check when inAppUpdatesEnabled() is true.
        InAppUpdatesEnabledFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                sget-object t0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object t0
            """,
        )

        // 43.0.1 inlines the same check in HomeActivity.onCreate. Replace the
        // getBoolean("app.updates.enabled") result with false.
        InAppUpdatesFingerprint43.matchOrNull()?.let { updatesMatch ->
            val updatesMethod = updatesMatch.method
            val updatesInstructions = updatesMethod.implementation!!.instructions.toList()
            val prefIndex = updatesInstructions.indices.firstOrNull { index ->
                updatesInstructions[index].opcode == Opcode.CONST_STRING &&
                    (updatesInstructions[index] as? ReferenceInstruction)?.reference?.toString() == "app.updates.enabled"
            } ?: -1
            check(prefIndex >= 0) { "Could not locate app.updates.enabled in 43 HomeActivity" }
            val getBooleanIndex = (prefIndex until updatesInstructions.size).firstOrNull { index ->
                updatesInstructions[index].opcode == Opcode.INVOKE_INTERFACE &&
                    (updatesInstructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                    "Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z"
            } ?: -1
            check(getBooleanIndex >= 0) { "Could not locate app.updates getBoolean in 43 HomeActivity" }
            val resultInstruction = updatesInstructions[getBooleanIndex + 1]
            check(resultInstruction.opcode == Opcode.MOVE_RESULT) {
                "Unexpected instruction after app.updates getBoolean: ${resultInstruction.opcode}"
            }
            val resultReg = (resultInstruction as OneRegisterInstruction).registerA
            updatesMethod.replaceInstructions(getBooleanIndex + 1, "const/4 v$resultReg, 0x0")
        }

        // 3. Never show the rate-this-app prompt: the prompt gate requires both the
        //    remote-enabled flag and !isNeverShowPrompt(), so force both off/on.
        RatingsNeverShowFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                const/4 t0, 0x1
                return t0
            """,
        )
        RatingsConfigEnabledFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                const/4 t0, 0x0
                return t0
            """,
        )

        // 43.0.1 combines the ratings prompt gate into Lu29.a(); force it false.
        RatingsPromptGateFingerprint43.matchOrNull()?.method?.addInstructions(
            0,
            """
                const/4 t0, 0x0
                return t0
            """,
        )

        // 4. Remove the splash delay: startAnimation() staggers image animations
        //    (start delays 150-900ms, durations 300-400ms) and only the final
        //    animation's end action signals the startup flow. Zero every duration /
        //    start-delay constant feeding those animator calls so the flow proceeds
        //    immediately; the 7s splash timeout safety net for slow startup work is
        //    left untouched.
        SplashFragmentStartAnimationFingerprint.matchOrNull()?.let { splashMatch ->
            val splashMethod = splashMatch.method
            val instructions = splashMethod.implementation!!.instructions.toList()

            val timingConstIndices = mutableListOf<Pair<Int, Int>>()
            for (index in instructions.indices) {
                val reference = (instructions[index] as? ReferenceInstruction)?.reference?.toString()
                if (instructions[index].opcode == Opcode.INVOKE_VIRTUAL &&
                    (reference?.contains("ViewPropertyAnimator;->setDuration") == true ||
                        reference?.contains("ViewPropertyAnimator;->setStartDelay") == true)
                ) {
                    val constIndex = (index - 1 downTo 0).firstOrNull { candidate ->
                        instructions[candidate].opcode == Opcode.CONST_WIDE_16
                    } ?: -1
                    check(constIndex >= 0) { "Could not locate splash timing constant" }
                    val register =
                        (instructions[constIndex] as OneRegisterInstruction).registerA
                    timingConstIndices += constIndex to register
                }
            }
            check(timingConstIndices.isNotEmpty()) { "Could not locate splash animation timings" }

            // Replace from the last constant to the first so earlier indices stay valid.
            timingConstIndices.sortedByDescending { it.first }.forEach { (constIndex, register) ->
                splashMethod.replaceInstructions(
                    constIndex,
                    "const-wide/16 v$register, 0x0",
                )
            }
        }

        // 43.0.1 has no SplashScreenFragment; HomeActivity.c0 fades content in with
        // the standard mediumAnimTime. Zero the duration passed to setDuration.
        SplashFadeFingerprint43.matchOrNull()?.let { splashMatch ->
            val splashMethod = splashMatch.method
            val instructions = splashMethod.implementation!!.instructions.toList()
            val setDurationIndex = instructions.indices.firstOrNull { index ->
                instructions[index].opcode == Opcode.INVOKE_VIRTUAL &&
                    (instructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                    "Landroid/view/ViewPropertyAnimator;->setDuration(J)Landroid/view/ViewPropertyAnimator;"
            } ?: -1
            check(setDurationIndex >= 0) { "Could not locate setDuration in 43 HomeActivity.c0" }
            val intToLongIndex = (setDurationIndex - 1 downTo 0).firstOrNull { index ->
                instructions[index].opcode == Opcode.INT_TO_LONG
            } ?: -1
            check(intToLongIndex >= 0) { "Could not locate int-to-long before setDuration in 43 HomeActivity.c0" }
            val reg = (instructions[intToLongIndex] as TwoRegisterInstruction).registerA
            splashMethod.replaceInstructions(intToLongIndex, "const-wide/16 v$reg, 0x0")
        }

        // 5. Auto-play the last station immediately in the background with no
        //    "Continue listening" card (while keeping the Settings toggle functional):
        //    - Default `player.autoplay.flow.setting` to true instead of remote config's
        //      `player.autoplay.defaultvalue`, while still reading the persisted user
        //      preference so toggling Autoplay off/on in Settings works normally.
        //    - In HomeActivity's LiveData observer (Lnt/n.onChanged), handle Ready
        //      (invoke onVisible) and AwaitingRouting (invoke onRoute with HomeActivity)
        //      directly instead of creating/showing AutoPlayBottomSheetFragment or
        //      AutoPlayDialogFragment.
        //    - In AutoplayCardViewModel.access$displayUi, skip the LDq/s card +
        //      countdown coroutine and invoke access$play(viewModel, playAction) directly.
        AutoPlayEnabledFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                sget-object t0, LLk/f;->Companion:LLk/f${'$'}a;
                invoke-virtual {t0}, LLk/f${'$'}a;->getPostLogoutSettings()LLk/g;
                move-result-object t0
                const-string t1, "player.autoplay.flow.setting"
                const/4 t2, 0x1
                invoke-interface {t0, t1, t2}, LLk/g;->readPreference(Ljava/lang/String;Z)Z
                move-result t0
                return t0
            """,
        )
        AutoPlayEnabledFingerprint43.matchOrNull()?.method?.addInstructions(
            0,
            """
                sget-object v0, Lzz;->h:Lu00;
                iget-object v0, v0, Lu00;->b:Ljava/lang/Object;
                check-cast v0, Landroid/content/SharedPreferences;
                const-string v1, "player.autoplay.flow.setting"
                const/4 v2, 0x1
                invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
                move-result v0
                return v0
            """,
        )
        HomeAutoplayObserverFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                instance-of t0, p1, LDq/l${'$'}b${'$'}h;
                if-eqz t0, :check_routing
                check-cast p1, LDq/l${'$'}b${'$'}h;
                iget-object t0, p1, LDq/l${'$'}b${'$'}h;->a:Lnm/a;
                invoke-interface {t0}, Lnm/a;->invoke()Ljava/lang/Object;
                return-void
                :check_routing
                instance-of t0, p1, LDq/l${'$'}b${'$'}a;
                if-eqz t0, :orig_start
                check-cast p1, LDq/l${'$'}b${'$'}a;
                iget-object t0, p1, LDq/l${'$'}b${'$'}a;->a:Lnm/l;
                iget-object t1, p0, Lnt/n;->a:Ltunein/ui/activities/HomeActivity;
                invoke-interface {t0, t1}, Lnm/l;->invoke(Ljava/lang/Object;)Ljava/lang/Object;
                return-void
            """,
            ExternalLabel("orig_start", 0),
        )
        // 43.0.1: the HomeActivity autoplay observer is Lx35.invoke's default branch.
        // Handle Ready (Lyj0) and AwaitingRouting (Lqj0) directly in HomeActivity.
        HomeAutoplayObserverFingerprint43.matchOrNull()?.method?.addInstructions(
            0,
            """
                instance-of t0, p1, Lyj0;
                if-eqz t0, :check_routing43
                check-cast p1, Lyj0;
                iget-object t0, p1, Lyj0;->a:Lta;
                invoke-virtual {t0}, Lta;->invoke()Ljava/lang/Object;
                sget-object t0, Lepb;->a:Lepb;
                return-object t0
                :check_routing43
                instance-of t0, p1, Lqj0;
                if-eqz t0, :orig_start43
                check-cast p1, Lqj0;
                iget-object t0, p1, Lqj0;->a:Lio4;
                iget-object t1, p0, Lx35;->b:Ltunein/ui/activities/HomeActivity;
                invoke-interface {t0, t1}, Lio4;->invoke(Ljava/lang/Object;)Ljava/lang/Object;
                sget-object t0, Lepb;->a:Lepb;
                return-object t0
            """,
            ExternalLabel("orig_start43", 0),
        )
        AutoplayDisplayUiFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            """
                if-eqz p1, :error_loading
                invoke-virtual {p1}, Los/u;->getViewModelCellAction()Los/v;
                move-result-object t0
                if-eqz t0, :error_loading
                iget-object t0, t0, Los/v;->mPlayAction:Lps/t;
                if-eqz t0, :error_loading
                invoke-static {p0, t0}, LDq/l;->access${'$'}play(LDq/l;Lps/t;)V
                return-void
                :error_loading
                iget-object t0, p0, LDq/l;->C:Ln3/C;
                new-instance t1, LDq/l${'$'}b${'$'}c;
                sget-object t2, LDq/l${'$'}b${'$'}c${'$'}a;->ErrorLoading:LDq/l${'$'}b${'$'}c${'$'}a;
                invoke-direct {t1, t2}, LDq/l${'$'}b${'$'}c;-><init>(LDq/l${'$'}b${'$'}c${'$'}a;)V
                invoke-virtual {t0, t1}, Ln3/C;->setValue(Ljava/lang/Object;)V
                return-void
            """,
        )

        // 43.0.1: displayUi is the Lek0 coroutine; play directly instead of emitting
        // the countdown card and waiting.
        AutoplayDisplayUiFingerprint43.matchOrNull()?.method?.addInstructions(
            0,
            """
                iget-object t0, p0, Lek0;->y:Lfk0;
                if-eqz t0, :orig_start43_ui
                iget-object t1, p0, Lek0;->x:Ly2c;
                if-eqz t1, :orig_start43_ui
                invoke-virtual {t1}, Ly2c;->e()Lz2c;
                move-result-object t1
                if-eqz t1, :orig_start43_ui
                iget-object t1, t1, Lz2c;->c:Lch8;
                if-eqz t1, :orig_start43_ui
                sget-object t2, Lkh8;->d:Lkh8;
                invoke-virtual {t0, t1, t2}, Lfk0;->n(Lch8;Lkh8;)V
                sget-object t0, Lepb;->a:Lepb;
                return-object t0
            """,
            ExternalLabel("orig_start43_ui", 0),
        )

        // 6. Play the resumed station in the background instead of opening the Now
        //    Playing screen: the autoplay play lambda passes showPlayer=true to
        //    playItem; flip that constant to false so playback starts in the
        //    mini-player and Home stays usable for picking another station.
        AutoplayPlayLambdaFingerprint.matchOrNull()?.let { playMatch ->
            val playMethod = playMatch.method
            val instructions = playMethod.implementation!!.instructions.toList()
            val playItemIndex = instructions.indices.firstOrNull { index ->
                instructions[index].opcode == Opcode.INVOKE_VIRTUAL_RANGE &&
                    (instructions[index] as? ReferenceInstruction)?.reference?.toString()
                        ?.startsWith("LUj/w0;->playItem(") == true
            } ?: -1
            check(playItemIndex >= 0) { "Could not locate playItem call in autoplay lambda" }
            val showPlayerConstIndex = (playItemIndex - 1 downTo 0).firstOrNull { index ->
                val instruction = instructions[index]
                instruction.opcode == Opcode.CONST_4 &&
                    (instruction as? com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction)?.narrowLiteral == 1
            } ?: -1
            check(showPlayerConstIndex >= 0) { "Could not locate showPlayer constant in autoplay lambda" }
            val showPlayerRegister =
                (instructions[showPlayerConstIndex] as OneRegisterInstruction).registerA
            playMethod.replaceInstructions(
                showPlayerConstIndex,
                "const/4 v$showPlayerRegister, 0x0",
            )
        }
        // 43.0.1: the autoplay play lambda is Lqm0.invoke, case byte 3, calling
        // ph8.f(context, guideId, token, showPlayer=true, isSwitch=false, AUTOPLAY).
        AutoplayPlayLambdaFingerprint43.matchOrNull()?.let { playMatch ->
            val playMethod = playMatch.method
            val instructions = playMethod.implementation!!.instructions.toList()
            val playIndex = instructions.indices.firstOrNull { index ->
                instructions[index].opcode == Opcode.INVOKE_VIRTUAL_RANGE &&
                    (instructions[index] as? ReferenceInstruction)?.reference?.toString()
                        ?.startsWith("Lph8;->f(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;ZZLkh8;)V") == true
            } ?: -1
            check(playIndex >= 0) { "Could not locate ph8.f call in 43 autoplay lambda" }
            val startRegister = (instructions[playIndex] as RegisterRangeInstruction).startRegister
            val showPlayerRegister = startRegister + 4
            val showPlayerConstIndex = (playIndex - 1 downTo 0).firstOrNull { index ->
                val instruction = instructions[index]
                instruction.opcode == Opcode.CONST_4 &&
                    (instruction as OneRegisterInstruction).registerA == showPlayerRegister
            } ?: -1
            check(showPlayerConstIndex >= 0) { "Could not locate showPlayer constant in 43 autoplay lambda" }
            playMethod.replaceInstructions(
                showPlayerConstIndex,
                "const/4 v$showPlayerRegister, 0x0",
            )
        }
    }
}
