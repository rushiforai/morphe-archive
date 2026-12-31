/*
 * Copyright 2026 PrathxmOp
 * https://github.com/PrathxmOp/Prathxm-Patches
 *
 * Ported into Noam's chess.com patches (GPL-3.0).
 */

package app.showshin.patches.chesscom.gamereview

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.smali.ExternalLabel
import app.showshin.patches.chesscom.coach.levyBlunderCorePatch
import app.showshin.patches.chesscom.misc.settings.settingsPatch
import app.showshin.patches.chesscom.shared.Constants
import app.showshin.patches.chesscom.shared.getterForLabel
import app.showshin.patches.chesscom.shared.markFeaturePatched
import app.showshin.patches.chesscom.upsell.NavigateFingerprint
import app.showshin.patches.chesscom.upsell.ShowDialogDirectionFingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val EXTENSION_CLASS = "${Constants.EXTENSION_PACKAGE}/gamereview/GameReviewExtension;"
private const val GAME_REVIEW = "${Constants.EXTENSION_PACKAGE}/gamereview/GameReview;"
private const val CHOOSER = "${Constants.EXTENSION_PACKAGE}/gamereview/ReviewChooser;"

private const val ANALYSIS_CONFIG = "Lcom/chess/entities/ComputerAnalysisConfiguration;"
private const val SESSION_STORE = "Lcom/chess/net/v1/users/SessionStore;"
/** The review navigation's "signed out" result: 4.10.18 calls it f$d, 4.10.23 f$c, 4.10.40 e$c. */
private val GUEST_RESULTS = setOf(
    "Lcom/chess/gamereview/api/e\$c;",
    "Lcom/chess/gamereview/api/f\$c;",
    "Lcom/chess/gamereview/api/f\$d;",
)

/**
 * Where the review navigation's "signed in" check ends and the register it stored the answer in,
 * in the method that also builds the navigation's guest result; null anywhere else.
 */
private fun Method.guestCheck(): Pair<Int, Int>? {
    if (!parameterTypes.map(CharSequence::toString).contains(ANALYSIS_CONFIG)) return null
    val instructions = implementation?.instructions?.toList() ?: return null
    val buildsGuestResult = instructions.any { instruction ->
        val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        field != null && field.definingClass in GUEST_RESULTS
    }
    if (!buildsGuestResult) return null
    val check = instructions.indexOfFirst { instruction ->
        val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        call != null && call.definingClass == SESSION_STORE && call.returnType == "Z"
    }
    if (check < 0) return null
    val result = instructions.getOrNull(check + 1) as? OneRegisterInstruction ?: return null
    return (check + 2) to result.registerA
}

private const val LICHESS_MARKS = "chesscom/lichessreview"

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
private val REVIEW_SCREENS = listOf(
    "app.showshin.extension.chesscom.gamereview.LichessLoginActivity" to "Lichess",
    "app.showshin.extension.chesscom.gamereview.LichessActivity" to "Lichess",
    "app.showshin.extension.chesscom.gamereview.ChessigmaActivity" to "Chessigma",
    "app.showshin.extension.chesscom.gamereview.ChessBirdActivity" to "ChessBird",
)

/** Lichess's move marks (?! ? ?? badges in its colors, and its words) and review browser pages. */
private val lichessMarksResourcePatch = patch(
    description = "Adds Lichess's move badges, colors and words, and the Lichess, Chessigma and ChessBird review pages.",
) {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("The manifest has no application element")
            REVIEW_SCREENS.forEach { (screen, label) ->
                application.appendChild(
                    document.createElement("activity").apply {
                        setAttributeNS(ANDROID_NAMESPACE, "android:name", screen)
                        setAttributeNS(ANDROID_NAMESPACE, "android:exported", "false")
                        setAttributeNS(ANDROID_NAMESPACE, "android:label", label)
                        setAttributeNS(ANDROID_NAMESPACE, "android:theme", "@android:style/Theme.Material.NoActionBar")
                        setAttributeNS(
                            ANDROID_NAMESPACE, "android:configChanges",
                            "orientation|screenSize|smallestScreenSize|screenLayout|keyboardHidden",
                        )
                    },
                )
            }
        }
        listOf("inaccuracy", "mistake", "blunder", "quiet").forEach { name ->
            val badge = object {}.javaClass.classLoader?.getResourceAsStream("$LICHESS_MARKS/morphe_lichess_$name.xml")
                ?: throw PatchException("The $name badge is missing from the patches")
            badge.use { input ->
                resourceFile("res/drawable/morphe_lichess_$name.xml", false).apply {
                    parentFile.mkdirs()
                }.outputStream().use { input.copyTo(it) }
            }
        }
        listOf("chesscom", "lichess", "chessigma", "chessbird").forEach { name ->
            val logo = object {}.javaClass.classLoader?.getResourceAsStream("$LICHESS_MARKS/morphe_logo_$name.png")
                ?: throw PatchException("The $name logo is missing from the patches")
            logo.use { input ->
                resourceFile("res/drawable/morphe_logo_$name.png", false).apply {
                    parentFile.mkdirs()
                }.outputStream().use { input.copyTo(it) }
            }
        }
        document("res/values/colors.xml").use { document ->
            mapOf("inaccuracy" to "#FF56B4E9", "mistake" to "#FFE69F00", "blunder" to "#FFDF5353").forEach { (name, color) ->
                document.documentElement.appendChild(
                    document.createElement("color").apply {
                        setAttribute("name", "morphe_lichess_$name")
                        textContent = color
                    },
                )
            }
        }
        document("res/values/strings.xml").use { document ->
            mapOf(
                "morphe_lichess_inaccuracy_phrase" to "?! Inaccuracy.",
                "morphe_lichess_mistake_phrase" to "? Mistake.",
                "morphe_lichess_blunder_phrase" to "?? Blunder.",
                "morphe_lichess_quiet" to "",
            ).forEach { (name, text) ->
                document.documentElement.appendChild(
                    document.createElement("string").apply {
                        setAttribute("name", name)
                        textContent = text
                    },
                )
            }
        }
    }
}

@Suppress("unused")
val gameReviewPatch = bytecodePatch(
    name = "Unlimited Game Review",
    description = "Game Review lets you pick a reviewer (and choose which sources show — picking one opens it directly): " +
        "Chess.com, Stockfish 19 on your phone (offline, no daily limit, Full or built-in Lite — lighter and faster " +
        "with matching review accuracy, via the Stockfish analysis patch), Stockfish on your computer (over Wi-Fi), " +
        "Lichess (online with your Lichess account), Chessigma, or ChessBird (in-app WebViews, " +
        "no login required). The phone and Lichess judge moves the Lichess way (?! inaccuracies, " +
        "? mistakes, ?? blunders, accuracy and centipawn loss) in chess.com's own review screen, and the " +
        "phone marks the remaining moves Best, Excellent or Good. Finished games only; a live game on " +
        "screen is never analysed. Companion patches in this bundle add Stockfish on your computer, " +
        "Great (!) / Brilliant (!!) / Tricky (!?) marks, plus built-in offline Tactical Coach commentary across 10 languages. " +
        "Select Unlimited Game Review from this bundle only. " +
        "In-app Lichess, Chessigma and ChessBird WebViews do not work with root mounting.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch, lichessMarksResourcePatch, levyBlunderCorePatch)

    execute {
        markFeaturePatched("gameReviewPatched")

        // Opening Game Review asks who reviews: navigate(activity, directions) for the full
        // screen and show(router, direction, fragmentManager) for the dialog are held back
        // until a reviewer is picked.
        listOf(NavigateFingerprint, ShowDialogDirectionFingerprint).forEach { fingerprint ->
            fingerprint.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p2 }, $CHOOSER->intercept(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :morphe_review_chooser
                    return-void
                """,
                ExternalLabel("morphe_review_chooser", fingerprint.method.getInstruction(0)),
            )
        }

        // A signed-out user never reaches the chooser: the review navigation view model answers with
        // its "guest" result as soon as SessionStore says the session is anonymous, which the app
        // turns into the "Sign up to use this feature." screen. When a reviewer on the phone or on the
        // computer is available, the guest may open the review and pick it. The check is the "signed
        // in" call in the method that also builds that guest result; the class and the method names
        // differ between 4.10.18 and 4.10.23, so both are found by what they reference.
        val guestClass = classDefByOrNull { classDef ->
            classDef.type.startsWith("Lcom/chess/gamereview/") && classDef.methods.any { it.guestCheck() != null }
        } ?: throw PatchException("The Game Review guest check was not found")
        val guestMethod = mutableClassDefBy(guestClass).methods.single { it.guestCheck() != null }
        val (checkEnd, signedIn) = guestMethod.guestCheck()
            ?: throw PatchException("The Game Review guest check was not found in ${guestMethod.name}")
        guestMethod.addInstructions(
            checkEnd,
            """
                invoke-static { v$signedIn }, $EXTENSION_CLASS->allowGuestReview(Z)Z
                move-result v$signedIn
            """,
        )

        // A Lichess-style review shows Lichess's move types, plus chess.com's Book and Miss and, from
        // Local Stockfish, Best, Excellent and Good: the overview's other summary rows and the
        // board's other badges are not drawn. The rows stay in the data, as the overview looks
        // each one up and fails on a missing one.
        val classification = "Lcom/chess/compengine/AnalysisMoveClassification;"
        val overview = mutableClassDefByOrNull("Lcom/chess/gamereview/ui/GameReviewOverviewScreenKt;")
        // 4.10.23 rewrote the overview; its rows and badges are skipped there.
        if (overview != null) {
        val overviewModel = "Lcom/chess/gamereview/ui/u1;"
        val tallyRow = overview.methods.singleOrNull { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                method.parameterTypes.map { it.toString() }.let {
                    it.size == 5 && it[0] == overviewModel && it[2] == classification
                }
        } ?: throw PatchException("The review's summary rows were not found")
        val badges = mutableClassDefBy("Lcom/chess/gamereview/ui/chessboard/d;").methods.filter { method ->
            method.returnType == "V" && method.parameterTypes.map { it.toString() }.let {
                it.size >= 3 && it[0] == "Landroid/graphics/Canvas;" && it[2] == classification
            }
        }
        if (badges.size != 2) throw PatchException("Expected two badge painters, found ${badges.size}")
        (badges.map { it to "p3" } + (tallyRow to "p2")).forEach { (method, register) ->
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { $register .. $register }, $GAME_REVIEW->shows(Ljava/lang/Object;)Z
                    move-result v0
                    if-nez v0, :morphe_shown
                    return-void
                """,
                ExternalLabel("morphe_shown", method.getInstruction(0)),
            )
        }

        // Lichess shows all of its marks at once: the summary's rows are always unfolded.
        mutableClassDefBy(overviewModel).getterForLabel(", isMoveTallyExpanded=").apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $GAME_REVIEW->lichessStyle()Z
                    move-result v0
                    if-eqz v0, :morphe_folded
                    return v0
                """,
                ExternalLabel("morphe_folded", getInstruction(0)),
            )
        }
        }

        // In a Lichess-style review chess.com's mark lookups (color, phrase, icon per move type) answer
        // with Lichess's own; everywhere else they answer as before.
        // 4.10.23 inlines the mark resources; the lookups are skipped there.
        if (classDefByOrNull("Lcom/chess/colors/a;") != null) {
        val marks = mutableClassDefBy("Lcom/chess/features/analysis/d;").methods.filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "I" &&
                method.parameterTypes.map { it.toString() } == listOf(classification)
        }
        fun mark(reads: String, name: String? = null) = marks.singleOrNull { method ->
            (name == null || method.name == name) && method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass == reads
            } == true
        } ?: throw PatchException("The review's $reads mark lookup was not found")
        mapOf(
            mark("Lcom/chess/colors/a;") to "lichessColor",
            mark("Lcom/chess/palette/drawables/a;") to "lichessIcon",
            mark("Lcom/chess/appstrings/c;", "b") to "lichessPhrase",
        ).forEach { (method, lookup) ->
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $GAME_REVIEW->$lookup(Ljava/lang/Object;)I
                    move-result v0
                    if-eqz v0, :morphe_chess_mark
                    return v0
                """,
                ExternalLabel("morphe_chess_mark", method.getInstruction(0)),
            )
        }
        }

        // The extension builds the permissions object by reflection (all capabilities on). A build
        // that changes how many flags the class carries would otherwise fail mid-review with the
        // app's "couldn't review your game" message; fail here instead, with a clear reason.
        // 4.10.31 added advanced stats and unlimited reviews, so the shape is not fixed either.
        val permissionCtors = mutableClassDefBy("Lcom/chess/entities/GameAnalysisPermissions;")
            .methods.filter { method ->
                method.name == "<init>" && method.parameterTypes.size >= 5 &&
                    method.parameterTypes.all { type ->
                        type.toString() == "Z" ||
                            type.toString() == "Lcom/chess/entities/GameAnalysisPermissions\$QuotaType;"
                    }
            }
        if (permissionCtors.isEmpty()) {
            throw PatchException("GameAnalysisPermissions has no all-capabilities constructor")
        }

        // The five quota/permission flags Game Review's UI reads before it will render full
        // content. getCanViewAccuracyAndMoves() genuinely reads the same backing field as
        // getCanCreate() in chess.com's own code (confirmed against this build, not a typo).
        for (fingerprint in listOf(
            GameAnalysisPermissionsGetCanCreateFingerprint,
            GameAnalysisPermissionsGetCanMoveFeedbackFingerprint,
            GameAnalysisPermissionsGetCanMoveStrengthFingerprint,
            GameAnalysisPermissionsGetCanViewAccuracyAndMovesFingerprint,
            GameAnalysisPermissionsGetCanViewCoachCommentaryFingerprint,
        )) {
            val field = when (fingerprint) {
                GameAnalysisPermissionsGetCanCreateFingerprint,
                GameAnalysisPermissionsGetCanViewAccuracyAndMovesFingerprint -> "canCreate"
                GameAnalysisPermissionsGetCanMoveFeedbackFingerprint -> "canMoveFeedback"
                GameAnalysisPermissionsGetCanMoveStrengthFingerprint -> "canMoveStrength"
                else -> "canViewCoachCommentary"
            }
            val name = fingerprint.method.name
            fingerprint.method.addInstructions(
                0,
                """
                    iget-boolean v0, p0, Lcom/chess/entities/GameAnalysisPermissions;->$field:Z
                    const-string v1, "$name"
                    invoke-static { v0, v1 }, $EXTENSION_CLASS->getAnalysisPermission(ZLjava/lang/String;)Z
                    move-result v0
                    return v0
                """,
            )
        }

        // Replace chess.com's own (quota-limited) Game Review data source with the local
        // review flow. Off, or chess.com picked in the chooser: falls through to the original
        // method, so Game Review works normally against chess.com's server.
        val repoMethod = GameAnalysisRepositoryGetGameAnalysisFingerprint.method
        val repoReturnType = repoMethod.returnType
        val repoParams = repoMethod.parameterTypes.map(CharSequence::toString)
        val configIdx = repoParams.indexOf("Lcom/chess/entities/ComputerAnalysisConfiguration;")
        val pgnReg = "p${if (configIdx >= 0) configIdx + 1 else 1}"
        val sideIdx = repoParams.indexOf("Lcom/chess/entities/UserSide;")
        val noteContext = if (sideIdx >= 0) {
            """
                move-object/from16 v0, p${sideIdx + 1}
                invoke-static { v0 }, $EXTENSION_CLASS->noteUserSide(Ljava/lang/Object;)V
            """
        } else {
            ""
        }
        repoMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $GAME_REVIEW->local()Z
                move-result v0
                if-eqz v0, :original
                $noteContext
                const-class v0, $repoReturnType
                move-object/from16 v1, $pgnReg
                invoke-static { v0, v1 }, $EXTENSION_CLASS->getLocalAnalysisFlowForConfig(Ljava/lang/Class;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, $repoReturnType
                return-object v0
            """,
            ExternalLabel("original", repoMethod.getInstruction(0)),
        )

        // In our own reviews the engine-line preview, which the app rebuilds from the eval PV, is
        // left out: returning null makes the review fall back to the (always valid) played/best
        // move. chess.com's own reviews show theirs.
        GameReviewV2V0DFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $GAME_REVIEW->local()Z
                move-result v0
                if-eqz v0, :morphe_continuation
                const/4 v0, 0
                return-object v0
            """,
            ExternalLabel("morphe_continuation", GameReviewV2V0DFingerprint.method.getInstruction(0)),
        )

        // If the app is about to build an item of our own review from data it cannot replay (no
        // played move / unconvertible suggestion), return a neutral "book" item instead of
        // crashing. chess.com's own reviews build theirs as before.
        val moveResultType = GameReviewV2V0JFingerprint.method.returnType
        GameReviewV2V0JFingerprint.method.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p1
                invoke-static { v0, v1 }, $EXTENSION_CLASS->shouldUseDummyMove(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :proceed
                const-class v0, $moveResultType
                move-object/from16 v1, p1
                invoke-static { v0, v1 }, $EXTENSION_CLASS->buildDummyMoveResult(Ljava/lang/Class;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :proceed
                check-cast v0, $moveResultType
                return-object v0
                :proceed
                nop
            """,
        )

        // The initial "what can I do with this game" permissions fetch, so the Review button
        // itself does not stay gated before the user even opens the screen. The review navigation
        // asks once more after it has seen a signed-out session, and a guest who can pick a local
        // reviewer needs the full set there too.
        GameAnalysisServiceImplGetPermissionsFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $GAME_REVIEW->localPermissions()Z
                move-result v0
                if-eqz v0, :original
                invoke-static { }, $EXTENSION_CLASS->getFullGameAnalysisPermissions()Ljava/lang/Object;
                move-result-object v0
                return-object v0
            """,
            ExternalLabel("original", GameAnalysisServiceImplGetPermissionsFingerprint.method.getInstruction(0)),
        )
    }
}
