@file:Suppress("unused")

package io.github.slyakotdev.patches.logicgames.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import io.github.slyakotdev.patches.logicgames.shared.Constants.COMPATIBILITY_LOGICGAMES_FAMILY

// These patches apply to all seven apps. The managed edits are written against
// member names (see ManagedDll), so there is no per-app offset or token here.

internal val logicGamesExtension = patch(description = "Runtime helpers for the LogicGames family.") {
    extendWith("extensions/extension.mpe")
}

private fun hook(profile: LogicGamesProfile, name: String) =
    applicationOnCreateFingerprint(profile.applicationClass).method.addInstructions(
        0,
        "invoke-static {p0}, Lio/github/slyakotdev/extension/logicgames/Play;->$name(Landroid/app/Application;)V",
    )

/** Call [name] in the Play helper before the app's own Application.onCreate. */
internal fun enable(name: String) =
    hook(detectLogicGamesProfile(resourceFile(ASSEMBLIES_BLOB_PATH).readBytes(), null), name)

private fun editDll(edit: ManagedDll.() -> Unit) {
    val file = resourceFile(ASSEMBLIES_BLOB_PATH)
    file.writeBytes(editLogicGamesDll(file.readBytes()) { ManagedDll(it).edit() })
}

// Both the optional auto-resume and QoL tweaks need this lifecycle fix.
// The game clears GameToResume only when the board stops, which is after the
// home page has already drawn a Resume link for the level that was just solved.
internal val unfinishedResume = patch(description = "Keep Resume limited to unfinished puzzles.") {
    dependsOn(logicGamesExtension)
    execute {
        editDll {
            val solved = method("ProgressHelper::PuzzleSolved")
            if (has("ProgressHelper::get_SolvedDailyPuzzles") && has("DailyPuzzlesHelper::GetDailyPuzzles")) {
                // Parks: Seasons reads solved daily puzzles from their own list but never
                // adds to it, so they stay unsolved for ever. The leaderboard score made
                // room for this: it is only ever sent to Play Games.
                solved.rewrite(
                    """
                        ldnull; call AppDelegate::set_GameToResume
                        ldarg 1; call ProgressHelper::IsPuzzleSolved~$ONE_PUZZLE; brtrue @done
                        ldarg 1; callvirt GamePuzzle::get_GameType; ldc 6; beq @daily
                        call ProgressHelper::get_SolvedPuzzles; br @add
                        daily: call ProgressHelper::get_SolvedDailyPuzzles
                        add: ldarg 1; callvirt GamePuzzle::get_FullName; callvirt ${solved.calls("::Add")}
                        ldarg 0; call AppDelegate::SaveMainSettings
                        done: ret
                    """,
                )
            } else {
                solved.replace(
                    """
                        call ProgressHelper::get_SolvedPuzzles; ldarg 1; callvirt GamePuzzle::get_FullName
                        callvirt ${solved.calls("::Contains")}; brtrue
                    """,
                    """
                        ldnull; call AppDelegate::set_GameToResume
                        ldarg 1; call ProgressHelper::IsPuzzleSolved~$ONE_PUZZLE; brtrue =4
                    """,
                )
            }

            // Ignore a solved entry left behind by an older build too.
            val page = method("MainActivity::OnResume")
            val fix = page.uses("SimpleButton::FixBottomCut")
            page.replace(
                """
                    call AppDelegate::get_GameToResume; brfalse
                    ldarg 0; ldfld MainActivity::resumeLink; ldstr 'Resume '
                    call AppDelegate::get_GameToResume; callvirt Object::ToString; call String::Concat
                    callvirt TextView::set_Text
                    ldarg 0; ldfld MainActivity::resumeLink; ldc 0; callvirt View::set_Visibility
                    ${if (fix) "ldarg 0; ldfld MainActivity::resumeLink; callvirt SimpleButton::FixBottomCut" else ""}
                    br; ldarg 0; ldfld MainActivity::resumeLink; ldc 4; callvirt View::set_Visibility
                """,
                """
                    ldarg 0; ldfld MainActivity::resumeLink
                    call AppDelegate::get_GameToResume; brfalse @hide
                    call AppDelegate::get_GameToResume; call ProgressHelper::IsPuzzleSolved~$ONE_PUZZLE; brtrue @hide
                    dup; ${if (fix) "dup" else ""}
                    ldstr 'Resume '; call AppDelegate::get_GameToResume; callvirt Object::ToString
                    call String::Concat; callvirt TextView::set_Text
                    ${if (fix) "ldc 0; callvirt View::set_Visibility; callvirt SimpleButton::FixBottomCut; br @end" else "ldc 0; br @set"}
                    hide: ldc 4
                    set: callvirt View::set_Visibility
                """,
            )
        }
    }
}

// ProgressHelper.IsPuzzleSolved(GamePuzzle), not the (GameType, int) overload.
private const val ONE_PUZZLE = "00010212"

val fastStartPatch = patch(
    name = "Skip startup animations",
    description = "Shows the home screen immediately, keeping the first-launch instructions.",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_LOGICGAMES_FAMILY)
    execute {
        editDll {
            // ObjectAnimator.Y can run before the first layout. The final value then becomes
            // a translation relative to the initial off-screen frame. Set the actual margins
            // before measurement instead, from the same SizeHelper values.
            val margins = "callvirt View::get_LayoutParameters; castclass MarginLayoutParams"
            method("MainActivity::StartButtonsAnimation")
                .replace(
                    """
                        stloc 4; ldloc 4; ldc 700; ldloc 3
                        call SizeHelper::get_ScreenHeight; ldloc 2; sub; conv.r4; call AnimationHelper::MoveY
                    """,
                    "$margins; $4-6; callvirt MarginLayoutParams::set_TopMargin",
                )
                // Logo, title and subtitle.
                .replace(
                    "ldc *; ldc *; ldc *; call SizeHelper::ValueOfHeight; conv.r4; call AnimationHelper::MoveY",
                    "$margins; $2-3; callvirt MarginLayoutParams::set_TopMargin",
                    count = 3,
                )
                // The occasional promo button, for when QoL tweaks is not applied.
                .replaceAll(
                    """
                        ldc 700; ldc 2000; ldc 40; call SizeHelper::ValueOfWidth; conv.r4
                        call SizeHelper::get_ScreenWidth; conv.r4; call AnimationHelper::MoveX; pop
                    """,
                    "$margins; $2-3; callvirt MarginLayoutParams::set_LeftMargin",
                )
                // In LogicGames 2-5 it takes the place of Instructions, which slides away.
                .replaceAll(
                    """
                        ldc 700; ldc 2000; call SizeHelper::get_ScreenWidth; neg; conv.r4
                        ldc 40; call SizeHelper::ValueOfWidth; conv.r4; call AnimationHelper::MoveX; pop
                    """,
                    "ldc 4; callvirt View::set_Visibility",
                )
                .replaceAll("ldc *; ldc 2000; ldc 1; call AnimationHelper::Alpha; pop", SHOW)
                .replaceAll("ldc *; ldc 2000; ldc 1; ldc 1; call AnimationHelper::Alpha; pop", SHOW)
        }
    }
}

private const val SHOW = "ldc.r4 1; callvirt View::set_Alpha"

val fastBoardPatch = patch(
    name = "Skip puzzle loading animation",
    description = "Opens puzzles immediately instead of revealing the board tile by tile behind a loading icon.",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_LOGICGAMES_FAMILY)
    execute {
        editDll {
            // The board is complete before the loading popup is first drawn. Timers then reveal
            // one tile every 15-25 ms and restore a saved board one move at a time.
            method("BoardTile::FadeIn").rewrite("ldarg 0; $SHOW; ret")
            val reveal = method("BaseBoardPage::DoFadeInAction")
            val more = """
                ldarg 0; ldfld BaseBoardPage::fadeInTileIndex
                ldarg 0; ldfld BaseBoardPage::tiles; callvirt ${reveal.calls("::get_Count")}
            """
            // Some boards read tile positions once loaded, so continue in a new message. The
            // first one can run before the first layout.
            reveal.rewrite(
                """
                    $more; bge @load
                    next: ldarg 0; ldarg 0; ldarg 0; ldfld BaseBoardPage::fadeInTileIndex; stloc 0
                    ldloc 0; ldc 1; add; stfld BaseBoardPage::fadeInTileIndex
                    ldloc 0; call BaseBoardPage::TileFadeIn
                    $more; blt @next
                    ldarg 0; ldfld BaseBoardPage::fadeTilesTimerRunnable; brfalse @done
                    ldarg 0; ldfld BaseBoardPage::fadeTilesTimerHandler
                    ldarg 0; ldftn BaseBoardPage::DoFadeInAction; newobj Action::.ctor
                    ldc 0; conv.i8; callvirt Handler::PostDelayed; pop
                    done: ret
                    load: ldarg 0; callvirt BaseBoardPage::LoadProgress
                    ldarg 0; call BaseBoardPage::StopAndDeleteFadeTimer; ret
                """,
            )
            method("BaseBoardPage::LoadProgress").replace("ldc 200; conv.i8", "ldc 0; conv.i8")
            method("BaseBoardPage::DoLoadStatusAction").replace(
                """
                    ldarg 0; ldfld BaseBoardPage::loadStatusTimerHandler
                    ldarg 0; ldfld BaseBoardPage::loadStatusTimerRunnable
                    ldc 2; conv.i8; callvirt Handler::PostDelayed; pop; ret
                """,
                "br @start",
            )
            // Keep the popup, invisible, as it blocks taps until the board is ready.
            method("BaseBoardPage::LoadPuzzle").replace(
                "ldarg 0; ldfld BaseBoardPage::boardSize; ldc 10; blt; ldc *; br; ldc 25; conv.i8",
                """
                    ldarg 0; ldfld BaseBoardPage::loadingPopup; ldc 0; conv.r4; callvirt View::set_Alpha
                    ldc 15; conv.i8
                """,
            )
        }
    }
}

val pageNavigationPatch = patch(
    name = "Puzzle page navigation",
    description = "Replaces the More button on the level pages with previous and next buttons and a menu to jump to any page.",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_LOGICGAMES_FAMILY)
    dependsOn(logicGamesExtension)
    execute {
        enable("pages")
        editDll {
            // Java draws the buttons. It needs the number of levels, which replaces the decision
            // to show More (hidden until then), and taps the hidden button to open the page that
            // it left in the same extra.
            val count = """
                ldarg 0; call Activity::get_Intent; ldstr 'SelectedLevel'
                ldarg 0; ldfld GameBoardListPage::puzzleCount; callvirt Intent::PutExtra~0e08; pop
            """
            fun show(compare: String) = """
                ldarg 0; ldfld GameBoardListPage::moreButton; ldarg 0; ldfld GameBoardListPage::puzzleCount
                ldc 36; $compare; ldc 0; br; ldc 4; callvirt View::set_Visibility
            """
            val fill = methods("GameBoardListPage::FillGameBoards3").singleOrNull()
                ?: method("GameBoardListPage::FillGameBoards")
            val more = method("GameBoardListPage::moreButton_TouchUpInside")
            if (more.uses("GameBoardListPage::hedgehogGameButton")) {
                // LogicGames also offered a page with only a promo button here.
                fill.replace("ldsfld GameBoardListPage::gameType; ldc 91; beq; ${show("ble")}; br; ${show("blt")}", count)
            } else fill.replace(show("ble"), count)

            val requested = "ldarg 0; call Activity::get_Intent; callvirt Intent::get_Extras; ldstr 'SelectedLevel'; callvirt BaseBundle::GetInt"
            val static = more.instructions().any { it.op == "stsfld" && it.arg == "GameBoardListPage::puzzlePage" }
            val open = if (static) "$requested; stsfld GameBoardListPage::puzzlePage"
            else "ldarg 0; $requested; stfld GameBoardListPage::puzzlePage"
            if (more.uses("GameBoardListPage::checkDailyUpdateWorker_DoWork")) {
                // The daily set of Parks: Seasons uses the same button to update its puzzles.
                more.replace(
                    """
                        ldsfld GameBoardListPage::puzzlePage; ldc 1; add; stsfld GameBoardListPage::puzzlePage
                        ldsfld GameBoardListPage::puzzlePage; ldc 36; mul; ldarg 0; ldfld GameBoardListPage::puzzleCount
                        blt; ldc 0; stsfld GameBoardListPage::puzzlePage
                    """,
                    open,
                )
            } else {
                more.rewrite(
                    """
                        $open
                        ldarg 0; ldc 1; stfld GameBoardListPage::needsFilling
                        ldarg 0; call GameBoardListPage::FillGameBoards; ret
                    """,
                )
            }
        }
    }
}

val searchPatch = patch(
    name = "Puzzle favorites and search",
    description = "Search puzzle names and keep a list of favorites on the puzzle list.",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_LOGICGAMES_FAMILY)
    dependsOn(logicGamesExtension)
    execute { enable("search") }
}

val resumePatch = patch(
    name = "Resume last puzzle",
    description = "Automatically opens the last unfinished board on a fresh launch. Back returns to the menu.",
    default = false,
) {
    compatibleWith(*COMPATIBILITY_LOGICGAMES_FAMILY)
    dependsOn(unfinishedResume)
    execute { enable("resume") }
}

val compactPatch = patch(
    name = "Compact board layout",
    description = "Moves the board controls closer to the puzzle when the banner area is empty. Keeps quick input available.",
    default = false,
) {
    compatibleWith(*COMPATIBILITY_LOGICGAMES_FAMILY)
    dependsOn(removeAdsPatch)
    execute { enable("compact") }
}

val hideCountersPatch = patch(
    name = "Hide timer and move counter",
    description = "Starts with both counters hidden. Change them anytime in Settings → Counters.",
    default = false,
) {
    compatibleWith(*COMPATIBILITY_LOGICGAMES_FAMILY)
    dependsOn(logicGamesExtension)
    execute { enable("hideCounters") }
}

val backupPatch = patch(
    name = "Backup and restore progress",
    description = "Exports and restores solved levels and saved boards in Settings using the Android file picker.",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_LOGICGAMES_FAMILY)
    dependsOn(logicGamesExtension)
    execute { enable("backup") }
}

val nextLevelPatch = patch(
    name = "Next unsolved level",
    description = "Offers the next unfinished level on the Solved screen, wrapping around at the end.",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_LOGICGAMES_FAMILY)
    dependsOn(qolPatch)
    execute {
        enable("next")
        editDll {
            // The unused AppDelegate.Version getter becomes NextUnsolved(Activity, GamePuzzle),
            // with the signature of OpenGamePuzzle and the locals of the old GetMaxScore
            // (int, int, GameType, string[]). It tests each following index modulo the array
            // length, constructing a GamePuzzle because IsPuzzleSolved checks the internal ID,
            // which can differ from the display index. Java reads the result from the Intent.
            // This string was only logged by the Play Games sign-in that QoL tweaks removes.
            replaceString("Games Services Sign in failed: ", "NextUnsolved")
            val getPuzzles = method("ProgressHelper::GetPuzzles")
            val puzzle = methods("GamePuzzle::.ctor").single { "080e" in it.signatureText }
            // Parks: Seasons picks its three daily puzzles by date, so there is no next one.
            val daily = has("DailyPuzzlesHelper::GetDailyPuzzles") && has("ProgressHelper::get_SolvedDailyPuzzles")
            method("AppDelegate::get_Version").rewrite(
                """
                    ldarg 1; callvirt GamePuzzle::get_GameType; dup; stloc 2
                    ${if (daily) "ldc 6; beq @done; ldloc 2" else ""}
                    ${if (getPuzzles.signatureText.startsWith("0002")) "ldc 0" else ""}
                    call ProgressHelper::GetPuzzles; stloc 3
                    ldarg 1; callvirt GamePuzzle::get_PuzzleIndex; dup; stloc 0; stloc 1
                    next: ldloc 0; ldc 1; add; ldloc 3; ldlen; conv.i4; rem; dup; stloc 0
                    ldloc 1; beq @done
                    ldloc 2; ldloc 0; ldloc 3; ldloc 0; ldelem.ref
                    ${if (puzzle.signatureText.endsWith("080e02")) "ldc 0; newobj GamePuzzle::.ctor~080e02" else "newobj GamePuzzle::.ctor~080e"}
                    call ProgressHelper::IsPuzzleSolved~$ONE_PUZZLE; brtrue @next
                    ldarg 0; callvirt Activity::get_Intent; ldstr 'NextUnsolved'; ldloc 0
                    callvirt Intent::PutExtra~0e08; pop
                    done: ret
                """,
                signatureOf = method("ProgressHelper::OpenGamePuzzle"),
                localsOf = method("ProgressHelper::GetMaxScore"),
            )
            // CheckWinning calls it right after PuzzleSolved, in place of the disabled Play
            // Games connection, so levels are only searched when one is actually solved.
            method("BaseBoardPage::CheckWinning").replace(
                """
                    ldarg 0; ldfld BaseBoardPage::gameServicesHelper; brfalse
                    ldarg 0; ldfld BaseBoardPage::gameServicesHelper; callvirt GameServicesHelper::Connect
                    ldarg 0; ldfld BaseBoardPage::gameServicesHelper; ldarg 0; ldc 1
                    callvirt GameServicesHelper::PuzzleSolved
                """,
                "ldarg 0; ldarg 0; ldfld BaseBoardPage::gamePuzzle; call AppDelegate::get_Version",
            )
        }
    }
}

// Fixes and settings of QoL tweaks that are the same in every app.
internal fun patchFamilyFixes(dll: ByteArray) = with(ManagedDll(dll)) {
    // The unused GetMaxScore becomes the getter of the hint wait in minutes, which Java
    // keeps in the game's own preferences. Tap sound and Hint wait stay independent.
    replaceString("Version=", "HintWait")
    val preferences = if (hasString("LG2Preferences")) "LG2Preferences" else "LGPreferences"
    method("ProgressHelper::GetMaxScore").rewrite(
        """
            call Application::get_Context; ldstr '$preferences'; ldc 0; callvirt Context::GetSharedPreferences
            ldstr 'HintWait'; ldc 0; callvirt ISharedPreferences::GetInt; ret
        """,
    )
    if (has("BaseBoardPage::get_SecondsBeforeNextHint")) {
        method("BaseBoardPage::get_SecondsBeforeNextHint")
            .replace(
                "call BaseBoardPage::get_HintsBonanzaActive; brtrue; ldc 2; br; ldc 1; stloc 2",
                "call ProgressHelper::GetMaxScore; stloc 2",
            )
            // A longer wait than this means the clock went back. Allow the longest setting.
            .replace("ldc 420", "ldc 600")
    } else {
        val seconds = "call ProgressHelper::GetMaxScore; ldc 60; mul; ldloc 4; conv.i4; sub; stloc 5"
        method("BaseBoardPage::GiveHint")
            .replace("ldloc 1; ldc.r8 2; bge.un", "ldloc 1; call ProgressHelper::GetMaxScore; conv.r8; bge.un =2")
            .replaceAll("ldc.r8 120; ldloc 4; sub; conv.i4; stloc 5", seconds)
            // LogicGames compares the wait with its fixed 120 seconds and starts it again.
            .replaceAll("ldloc 5; ldc 120; ble", "br =2")
    }

    // Without a downloaded config LevelHasError calls Contains on null for every level that is
    // opened and relies on catching the exception. No config simply means no known error.
    val levelHasError = method("DownloadHelper::LevelHasError")
    val name = if (levelHasError.uses("GameTypeHelper::GetGameInternalName")) {
        "call GameTypeHelper::GetGameInternalName"
    } else "ldc *; call GameTypeHelper::GetGameName"
    val format = """
        ldstr '{0};{1};{2}'; ldarg 0; $name; ldarg 1; box Int32
        call Application::get_Context; call Helpers::GetAppVersionString; call String::Format; stloc 1
    """
    if (levelHasError.uses("'{0};*;{1}'")) {
        levelHasError.replace(
            """
                ldloc 0; ldloc 1; callvirt String::Contains; brtrue
                ldloc 0; ldloc 2; callvirt String::Contains; brfalse; ldc 1; stloc 3; leave; leave
            """,
            """
                ldloc 0; brfalse @no; ldloc 0; ldloc 1; callvirt String::Contains
                ldloc 0; ldloc 2; callvirt String::Contains; or; stloc 3; leave =10
                no: leave =11
            """,
        )
    } else {
        val copied = if (name.startsWith("ldc")) 10 else 9
        levelHasError.replace(
            "$format; ldloc 0; ldloc 1; callvirt String::Contains; brfalse; ldc 1; stloc 2; leave; leave",
            """
                ldloc 0; brfalse @no; $0-${copied - 1}
                ldloc 0; ldloc 1; callvirt String::Contains; stloc 2; leave =${copied + 6}
                no: leave =${copied + 7}
            """,
        )
    }

    // After an update the first tap on Play or Puzzles, and in some apps on a level, only
    // opened a promo page. With that page gone the tap would do nothing.
    method("MainActivity::button_Click").replaceAll("call AppDelegate::get_Updated", "ldc 0")
    method("ProgressHelper::OpenGamePuzzle").replaceAll("call AppDelegate::get_Updated", "ldc 0")
    // Cached news from an earlier version of the config.
    methodUsing(NEWS, "GameBoardListPage::OnCreate", "GameBoardListPage::OnResume").replace("call $NEWS", "ldc 0")

    // Every few solved levels the promo button replaced Instructions (LogicGames 2-5) or
    // the share row, and a dialog offered the other games.
    val home = method("MainActivity::StartButtonsAnimation")
    home.replaceAll("call AppDelegate::get_AllGamesInstalled", "ldc 1")
        .replaceAll("call OtherGame::get_AreAllOtherGamesInstalled", "ldc 1")
        .replace("call AppDelegate::get_MoreGamesTapped", "ldc 1")
    // Until then it was transparent but could still be tapped.
    method("MainActivity::CreateButton")
        .replaceAll("ldc.r4 0; callvirt View::set_Alpha", "ldc 8; callvirt View::set_Visibility")

    // Sets and levels in Parks: Seasons and Town and Country that needed a share, another
    // game or a purchase that no longer exists.
    listOf(
        "IsChristmasUnlocked", "IsNewYearsUnlocked", "IsBigTentsUnlocked", "IsBigSkyscrapersUnlocked", "IsCityPlannerUnlocked",
    ).flatMap { methods("ProgressHelper::get_$it") }.plus(methods("ProgressHelper::IsLevelUnlocked"))
        .forEach { it.rewrite("ldc 1; ret") }

    // Too long for its label in LogicGames 3, which showed only "Time Killers,".
    if (hasString("Time Killers, Times-Three")) replaceString("Time Killers, Times-Three", "Time Killers, Times 3")
    replaceString("Earn achievements and more points", "Turn off the hint button")
    replaceString("If you get stuck, you can have a hint every two minutes", "Choose Hint wait in Settings for instant or timed hints")
}

private const val NEWS = "DownloadHelper::get_NewConfigFileAvailable"
