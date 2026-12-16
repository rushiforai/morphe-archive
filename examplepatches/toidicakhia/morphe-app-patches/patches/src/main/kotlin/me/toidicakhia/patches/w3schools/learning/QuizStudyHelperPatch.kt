// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/learning/QuizStudyHelperPatch.kt
package me.toidicakhia.patches.w3schools.learning

import app.morphe.patcher.patch.rawResourcePatch
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.AkiraToggleSpec
import me.toidicakhia.patches.w3schools.shared.ChunkRule
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_LEARNING
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT
import me.toidicakhia.patches.w3schools.shared.CssWorkspace
import me.toidicakhia.patches.w3schools.shared.JsChunkWorkspace
import me.toidicakhia.patches.w3schools.shared.jsChunkWorkspacePatch

private val QUIZ_FOOTER_PRE_SUBMIT_REGEX = Regex(
    """(function $IDENT\(\{state:($IDENT)="disabled",label:$IDENT,onClick:$IDENT,onLearnWhy:($IDENT),showLearnWhy:($IDENT)=!0,onShowAnswer:($IDENT),onSkipTask:$IDENT,canSkipTask:$IDENT=!1,isSubmitting:$IDENT=!1,isAnswerRevealed:$IDENT=!1,onToggleCode:$IDENT,isCodeShown:$IDENT=!1\}\)\{[\s\S]{0,650}?\(0,($IDENT)\.jsxs\)\("div",\{[\s\S]{0,650}?children:\[[\s\S]{0,650}?)(\("correct"===\2\|\|"wrong"===\2\)&&)""",
)

private val QUIZ_RESET_SETTERS_REGEX = Regex(
    """(($IDENT)=\(($IDENT),($IDENT),($IDENT)=\[\]\)=>\{($IDENT)\(\3\?\4:null\),($IDENT)\(\3\?\5:\[\]\),($IDENT)\(\[\]\),($IDENT)\(\[\]\),$IDENT\(null\),$IDENT\(\3\)\})""",
)

private val QUIZ_ON_SHOW_ANSWER_REGEX = Regex(
    """(onClick:\(\)=>\{(?:"next"===$IDENT\?$IDENT\?\.label\?$IDENT\.next\(\):$IDENT\(\):)($IDENT)\?$IDENT\?$IDENT\(\):($IDENT)\(\):[\s\S]{0,140}?\},onLearnWhy:\(\)=>$IDENT\(!0\),showLearnWhy:!!$IDENT,onShowAnswer:)("fill-in-blank"===($IDENT)\.type&&0===\5\.options\.length\?\(\)=>\{if\("fill-in-blank"!==\5\.type\)return;if\(($IDENT)\)\{($IDENT)\(($IDENT)\.current\),($IDENT)\(!1\);return\}let $IDENT=($IDENT)\(\5\);\8\.current=($IDENT),\7\($IDENT\),\9\(!0\)\}:void 0)""",
)

internal val QUIZ_STUDY_HELPER_TOGGLE = AkiraToggleSpec(
    key = AkiraRuntime.KEY_QUIZ_STUDY_HELPER,
    title = "Quiz study helper",
    description = "Show Fill answer and Learn why buttons across all quiz question types",
    category = CATEGORY_LEARNING,
    defaultEnabled = true,
)

internal fun quizStudyHelperRules(): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(
        QUIZ_STUDY_HELPER_TOGGLE.key,
        QUIZ_STUDY_HELPER_TOGGLE.defaultEnabled,
    )
    return listOf(
        ChunkRule(
            id = "QuizStudyHelper.footerPreSubmitActions",
            prefilter = { it.contains("isAnswerRevealed:") && it.contains("Wrong Answer") },
            regex = QUIZ_FOOTER_PRE_SUBMIT_REGEX,
            transform = { match ->
                val prefix = match.groupValues[1]
                val stateArg = match.groupValues[2]
                val learnWhyArg = match.groupValues[3]
                val showLearnWhyArg = match.groupValues[4]
                val showAnswerArg = match.groupValues[5]
                val jsxMod = match.groupValues[6]
                val postSubmitBlock = match.groupValues[7]

                val preSubmitBar =
                    "$enabledCheck&&(\"disabled\"===$stateArg||\"enabled\"===$stateArg)&&($showAnswerArg||$showLearnWhyArg&&$learnWhyArg)&&" +
                        "(0,$jsxMod.jsxs)(\"div\",{className:\"flex w-full items-center justify-end gap-1\"," +
                        "children:[" +
                        "$showAnswerArg&&(0,$jsxMod.jsx)(\"button\",{type:\"button\",onClick:$showAnswerArg,className:\"akira-target akira-focus rounded-sm bg-transparent px-3 py-1\"," +
                        "children:(0,$jsxMod.jsx)(\"span\",{className:\"font-mono text-sm font-normal leading-5 text-[color:var(--base-text-muted)]\",children:\"Fill answer\"})})," +
                        "$showLearnWhyArg&&$learnWhyArg&&(0,$jsxMod.jsx)(\"button\",{type:\"button\",onClick:$learnWhyArg,className:\"akira-target akira-focus rounded-sm bg-transparent px-3 py-1\"," +
                        "children:(0,$jsxMod.jsx)(\"span\",{className:\"font-mono text-sm font-normal leading-5 text-[color:var(--base-text-muted)]\",children:\"Learn why\"})})" +
                        "]}),"
                "$prefix$preSubmitBar$postSubmitBlock"
            },
        ),
        ChunkRule(
            id = "QuizStudyHelper.registerFillHelper",
            prefilter = { it.contains("isAnswerRevealed:") && it.contains("onShowAnswer:") },
            regex = QUIZ_RESET_SETTERS_REGEX,
            transform = { match ->
                val orig = match.groupValues[1]
                val setSingle = match.groupValues[6]
                val setMulti = match.groupValues[7]
                val setOrder = match.groupValues[8]
                val setBlanks = match.groupValues[9]

                "$orig,__akiraFill=(__q,__iI)=>{" +
                    "if(\"fill-in-blank\"===__q.type)return $setBlanks(__iI(__q)),!0;" +
                    "if(\"multiple-choice\"===__q.type)return __q.correctAnswers?$setMulti([...__q.correctAnswers]):$setSingle(__q.correctAnswer),!0;" +
                    "if(\"locate-error-line\"===__q.type)return $setSingle(__q.correctAnswer),!0;" +
                    "if(\"spot-the-error\"===__q.type)return $setSingle(__q.correctTokenIndex),!0;" +
                    "if(\"put-in-order\"===__q.type)return $setOrder([...__q.correctOrder]),!0;" +
                    "return!1}"
            },
        ),
        ChunkRule(
            id = "QuizStudyHelper.allTypesShowAnswer",
            prefilter = { it.contains("isAnswerRevealed:") && it.contains("onShowAnswer:") },
            regex = QUIZ_ON_SHOW_ANSWER_REGEX,
            transform = { match ->
                val prefix = match.groupValues[1]
                val hasCheckedVar = match.groupValues[2]
                val resetWrongFn = match.groupValues[3]
                val stockExpr = match.groupValues[4]
                val qVar = match.groupValues[5]
                val revealedVar = match.groupValues[6]
                val setBlanksFn = match.groupValues[7]
                val draftRef = match.groupValues[8]
                val setRevealedFn = match.groupValues[9]
                val fillBlanksFn = match.groupValues[10]
                val blanksVar = match.groupValues[11]

                // Pre-submit (!hasChecked) fills state without setting isAnswerRevealed so Check evaluates normally.
                val helperHandler =
                    "\"lesson\"!==$qVar.type?()=>{" +
                        "if(!$hasCheckedVar){__akiraFill($qVar,$fillBlanksFn);return}" +
                        "if(\"fill-in-blank\"===$qVar.type){if($revealedVar){$setBlanksFn($draftRef.current),$setRevealedFn(!1);return}$draftRef.current=$blanksVar,$setBlanksFn($fillBlanksFn($qVar)),$setRevealedFn(!0);return}" +
                        "if($revealedVar){$resetWrongFn(),$setRevealedFn(!1);return}" +
                        "__akiraFill($qVar,$fillBlanksFn),$setRevealedFn(!0)" +
                        "}:void 0"
                "$prefix($enabledCheck?$helperHandler:($stockExpr))"
            },
        ),
    )
}

@Suppress("unused")
val quizStudyHelperPatch = rawResourcePatch(
    name = "Quiz study helper",
    description = "Adds Fill answer and Learn why controls before submitting and unlocks Show answer across all quiz question types when you get stuck. Can be toggled on/off in Settings -> W3Schools patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_LEARNING)

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        CssWorkspace.ensureAkiraUiStyles(this)
        JsChunkWorkspace.registerToggle(QUIZ_STUDY_HELPER_TOGGLE)
        JsChunkWorkspace.registerRules("Quiz study helper", quizStudyHelperRules())
    }
}
