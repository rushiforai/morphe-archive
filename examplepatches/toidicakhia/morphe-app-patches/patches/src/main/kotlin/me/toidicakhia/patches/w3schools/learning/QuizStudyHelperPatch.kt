// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/learning/QuizStudyHelperPatch.kt
package me.toidicakhia.patches.w3schools.learning

import app.morphe.patcher.patch.rawResourcePatch
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.*
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_LEARNING
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT

internal const val DUEL_CACHE_STORAGE_KEY = "w3s-akira-duel-cache"

private val QUIZ_FOOTER_PRE_SUBMIT_REGEX = Regex(
    """(function $IDENT\(\{state:($IDENT)="disabled",label:$IDENT,onClick:$IDENT,onLearnWhy:($IDENT),showLearnWhy:($IDENT)=!0,onShowAnswer:($IDENT),onSkipTask:$IDENT,canSkipTask:$IDENT=!1,isSubmitting:$IDENT=!1,isAnswerRevealed:$IDENT=!1,onToggleCode:$IDENT,isCodeShown:$IDENT=!1\}\)\{[\s\S]{0,650}?\(0,($IDENT)\.jsxs\)\("div",\{[\s\S]{0,650}?children:\[[\s\S]{0,650}?)(\("correct"===\2\|\|"wrong"===\2\)&&)""",
)

private val QUIZ_RESET_SETTERS_REGEX = Regex(
    """(($IDENT)=\(($IDENT),($IDENT),($IDENT)=\[\]\)=>\{($IDENT)\(\3\?\4:null\),($IDENT)\(\3\?\5:\[\]\),($IDENT)\(\[\]\),($IDENT)\(\[\]\),($IDENT)\(null\),($IDENT)\(\3\)\})""",
)

private val QUIZ_ON_SHOW_ANSWER_REGEX = Regex(
    """(onClick:\(\)=>\{(?:"next"===$IDENT\?$IDENT\?\.label\?$IDENT\.next\(\):$IDENT\(\):)($IDENT)\?$IDENT\?$IDENT\(\):$IDENT\(\):[\s\S]{0,140}?\},onLearnWhy:\(\)=>$IDENT\(!0\),showLearnWhy:!!$IDENT,onShowAnswer:)("fill-in-blank"===($IDENT)\.type&&0===\4\.options\.length\?\(\)=>\{if\("fill-in-blank"!==\4\.type\)return;if\(($IDENT)\)\{($IDENT)\(($IDENT)\.current\),($IDENT)\(!1\);return\}let $IDENT=($IDENT)\(\4\);\7\.current=($IDENT),\6\($IDENT\),\8\(!0\)\}:void 0)""",
)

private val ACTIVITY_PLAYER_FOOTER_REGEX = Regex(
    """(\(0,$IDENT\.jsx\)\($IDENT,\{task:($IDENT),activitySelector:$IDENT\.selector,answer:$IDENT,onAnswerChange:($IDENT),status:($IDENT),hasSubmitted:$IDENT\|\|($IDENT),disabled:($IDENT)\|\|\5,onRetryBeforeChange:\(\)=>\{($IDENT)\(!1\),($IDENT)\(\)\}[\s\S]{0,420}?\(0,$IDENT\.jsx\)\($IDENT,\{state:$IDENT,onClick:\(\)=>\{if\(!\6\)\{if\("SUCCEEDED"===\4\|\|"SKIPPED"===\4\|\|\5\)return void $IDENT\(\);if\("FAILED"===\4\)\{\7\(!1\),\8\(\);return\}$IDENT\(\)\}\},onLearnWhy:\(\)=>\7\(!0\),)(onSkipTask:\(\)=>void $IDENT\(\),canSkipTask:$IDENT,isSubmitting:\6)(\}\)\}\)\}\),\(0,$IDENT\.jsx\)\($IDENT\.ExplanationDrawer,\{isOpen:$IDENT,onClose:\(\)=>\7\(!1\),type:"SUCCEEDED"===\4\|\|\5\?"correct":"wrong",explanation:($IDENT),)""",
)

private val DUEL_RECORD_ANSWER_REGEX = Regex(
    """(let ($IDENT)=await $IDENT\.submitAnswer\($IDENT\.matchId,$IDENT,($IDENT)\.qId,$IDENT\);)""",
)

private val DUEL_HIGHLIGHT_KNOWN_REGEX = Regex(
    """(\(0,$IDENT\.memo\)\(function\(\{question:($IDENT),picked:($IDENT),answered:($IDENT),busy:($IDENT),onPick:$IDENT\}\)\{)let ($IDENT)=($IDENT)=>\4\?\7===\4\.correctIndex\?"correct":\7===\4\.picked\?"wrong":"default":\3===\7\?"selected":"default",($IDENT=!!\4\|\|\5,$IDENT=\2\.language\?\.toUpperCase\(\),)($IDENT)=\4\?\4\.correctIndex:\3,""",
)

private val DUEL_FILL_KNOWN_BAR_REGEX = Regex(
    """(children:\[($IDENT)\?(?:\(0,$IDENT\.jsx\)\($IDENT\.Fragment,\{children:)?\(0,($IDENT)\.jsx\)\($IDENT,\{question:\2,picked:$IDENT,answered:($IDENT),busy:($IDENT),onPick:($IDENT)\}\)(?:\}\))?:\(0,\3\.jsx\)\("p",\{className:"font-mono text-sm text-\[color:var\(--clash-label\)\]",children:"Loading question[^"]*"\}\),[\s\S]{0,260}?\]\}\),)($IDENT&&\4&&\(0,\3\.jsxs\)\("footer",\{className:"clash-fade-in)""",
)

internal val QUIZ_STUDY_HELPER_TOGGLE = AkiraToggleSpec(
    key = AkiraRuntime.KEY_QUIZ_STUDY_HELPER,
    title = "Quiz study helper",
    description = "Fill answer and Learn why across lessons, Weekly Quests, Advent, checkpoints, and remembered Code Clash duel answers",
    category = CATEGORY_LEARNING,
    defaultEnabled = true,
)

/**
 * Pre-React bootstrap snippet attaching `actAns(task)` and `duel` onto `globalThis.__w3sAkira`.
 *
 * - `actAns(task)` resolves Activity Player answers (`multiple_choice`, `guess_the_output`,
 *   `spot_the_error`, `locate_error_line`, `fill_in_the_blank`, `refactor_code`, `coding_challenge`,
 *   `free_text`) into `iK`-compatible shapes, returning `null` whenever keys are absent or invalid.
 *   For `fill_in_the_blank`, positional `options[idx]` fallback applies only when a blank omits all
 *   explicit answer fields (`acceptedAnswers`, `correctAnswer`, `correctOptionIndex`).
 * - `duel.{get,set,clear}` manages a lazily loaded, prototype-safe (`Object.create(null)`) Battle
 *   Area answer cache in [DUEL_CACHE_STORAGE_KEY] (zero `localStorage` reads at bootstrap), keyed by
 *   primary `q:<qId>` (checked before content hashing on the 250 ms timer path) and secondary 32-bit
 *   FNV-1a content hash `h:<hex>`, capped at 2,000 keys (~1,000 questions) via FIFO eviction.
 */
internal fun quizStudyHelperBootstrapSnippet(): String {
    val duelKey = AkiraRuntime.jsEscape(DUEL_CACHE_STORAGE_KEY)
    return "(()=>{" +
        "let R=globalThis.${AkiraRuntime.HELPER_GLOBAL};if(!R)return;" +
        "let dk=\"$duelKey\",dc=null,dn=0," +
        "H=(o,p)=>Object.prototype.hasOwnProperty.call(o,p)," +
        "B=k=>\"__proto__\"===k||\"constructor\"===k||\"prototype\"===k," +
        "D=o=>{let r=Object.create(null),n=0;if(o&&\"object\"==typeof o&&!Array.isArray(o)){let ks=Object.keys(o),s=ks.length>2000?ks.length-2000:0;for(let i=s;i<ks.length;i++){let p=ks[i],v=o[p];!B(p)&&Number.isInteger(v)&&v>=0&&(r[p]=v,n++)}}return dn=n,r}," +
        "L=()=>{if(dc)return dc;try{return dc=D(JSON.parse(localStorage.getItem(dk)||\"{}\"))}catch{return dn=0,dc=Object.create(null)}}," +
        "W=m=>{let ks=Object.keys(m);if(ks.length>2000){for(let i=0;i<ks.length-2000;i++)delete m[ks[i]];dn=2000}else dn=ks.length;try{localStorage.setItem(dk,JSON.stringify(m))}catch{}}," +
        "N=s=>\"string\"==typeof s?s.replace(/\\r\\n/g,\"\\n\").trim():\"\"," +
        "F=s=>{let h=2166136261;for(let i=0;i<s.length;i++)h=Math.imul(h^s.charCodeAt(i),16777619);return(h>>>0).toString(16)}," +
        "M=q=>\"locate-error-line\"===q.type?(\"string\"==typeof q.code&&q.code.length>0?q.code.split(\"\\n\").length:0):(Array.isArray(q.options)?q.options.length:0)," +
        "P=q=>{let id=\"string\"==typeof q.qId?q.qId.trim():\"\";return id&&!B(id)?\"q:\"+id:\"\"}," +
        "C=q=>{let pr=N(q.prompt),cd=N(q.code);if(!pr&&!cd)return\"\";let op=Array.isArray(q.options)?q.options.map(o=>\"string\"==typeof o?N(o):(o&&\"object\"==typeof o&&\"string\"==typeof o.text?N(o.text):\"\")).join(\"\\0\"):\"\";return\"h:\"+F(N(q.type)+\"\\0\"+pr+\"\\0\"+cd+\"\\0\"+op)};" +
        "try{globalThis.addEventListener?.(\"storage\",e=>{(!e||null===e.key||e.key===dk)&&(dc=null,dn=0)})}catch{}" +
        "R.actAns=t=>{" +
        "if(!t||\"object\"!=typeof t)return null;" +
        "let ty=t.taskType;" +
        "if(\"multiple_choice\"===ty||\"guess_the_output\"===ty||\"spot_the_error\"===ty){" +
        "let ci=t.correctOptionIndexes;if(!Array.isArray(ci)||0===ci.length)return null;" +
        "let len=Array.isArray(t.options)?t.options.length:1/0;if(0===len)return null;" +
        "if(t.allowMultiple)return ci.every(i=>Number.isInteger(i)&&i>=0&&i<len)?[...ci]:null;" +
        "let i=ci[0];return Number.isInteger(i)&&i>=0&&i<len?i:null}" +
        "if(\"locate_error_line\"===ty){" +
        "let ln=t.lineNumberWithError;if(!Number.isInteger(ln)||ln<1)return null;" +
        "let cd=t.codeWithError??t.codeSnippet;" +
        "if(\"string\"==typeof cd&&cd.length>0&&ln>cd.split(\"\\n\").length)return null;" +
        "return{lineNumber:ln}}" +
        "if(\"fill_in_the_blank\"===ty){" +
        "let bs=t.blanks;if(!Array.isArray(bs)||0===bs.length)return null;" +
        "let os=t.options,hasOs=Array.isArray(os),out=[];" +
        "for(let idx=0;idx<bs.length;idx++){" +
        "let bl=bs[idx];if(!bl||\"object\"!=typeof bl)return null;" +
        "let hasExp=null!=bl.acceptedAnswers||null!=bl.correctAnswer||null!=bl.correctOptionIndex;" +
        "let v=(Array.isArray(bl.acceptedAnswers)?bl.acceptedAnswers.find(x=>\"string\"==typeof x&&x.trim()):void 0)" +
        "??(\"string\"==typeof bl.correctAnswer&&bl.correctAnswer.trim()?bl.correctAnswer:void 0)" +
        "??(hasOs&&Number.isInteger(bl.correctOptionIndex)&&bl.correctOptionIndex>=0?os[bl.correctOptionIndex]:void 0)" +
        "??(!hasExp&&hasOs&&os.length===bs.length?os[idx]:void 0);" +
        "if(\"string\"!=typeof v||!v.trim())return null;out.push(v)}" +
        "return out}" +
        "if(\"refactor_code\"===ty){" +
        "let i=t.correctRefactoredCodeOptionIndex;if(!Number.isInteger(i)||i<0)return null;" +
        "let ro=t.suggestedRefactoredCodeOptions??t.options;" +
        "if(Array.isArray(ro)&&i>=ro.length)return null;" +
        "return{optionIndex:i}}" +
        "if(\"coding_challenge\"===ty||\"free_text\"===ty){" +
        "let s=t.suggestedSolution;return\"string\"==typeof s&&s.trim()?s:null}" +
        "return null};" +
        "R.duel={" +
        "get:q=>{" +
        "if(!q||\"object\"!=typeof q)return null;" +
        "let m=L();if(0===dn)return null;" +
        "let mx=M(q);if(mx<=0)return null;" +
        "let pk=P(q);" +
        "if(pk&&H(m,pk)){let v=m[pk];if(Number.isInteger(v)&&v>=0&&v<mx)return v}" +
        "let hk=C(q);" +
        "if(hk&&H(m,hk)){let v=m[hk];if(Number.isInteger(v)&&v>=0&&v<mx)return v}" +
        "return null}," +
        "set:(q,idx)=>{" +
        "if(!q||\"object\"!=typeof q||!Number.isInteger(idx)||idx<0)return!1;" +
        "let mx=M(q);if(mx<=0||idx>=mx)return!1;" +
        "let pk=P(q),hk=C(q);if(!pk&&!hk)return!1;" +
        "let m=L();" +
        "if(pk){delete m[pk];m[pk]=idx}" +
        "if(hk){delete m[hk];m[hk]=idx}" +
        "W(m);return!0}," +
        "clear:()=>{dc=Object.create(null);dn=0;try{localStorage.removeItem?localStorage.removeItem(dk):localStorage.setItem(dk,\"{}\")}catch{}}" +
        "}" +
        "})()"
}

internal fun quizStudyHelperRules(): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(QUIZ_STUDY_HELPER_TOGGLE.key, QUIZ_STUDY_HELPER_TOGGLE.defaultEnabled)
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
                val setFocus = match.groupValues[10]
                val setChecked = match.groupValues[11]

                "$orig,__akiraBlanks=(__q,__iI)=>{" +
                    "if(!__q||\"fill-in-blank\"!==__q.type)return null;" +
                    "let __r=__iI?.(__q),__b=Array.isArray(__r)?__r:[],__os=Array.isArray(__q.options)?__q.options:null;" +
                    "if(Array.isArray(__q.blanks)&&__q.blanks.length>0&&(__b.length<__q.blanks.length||__b.some(__v=>\"string\"!=typeof __v||!__v.trim())))" +
                    "__b=__q.blanks.map((__x,__i)=>{let __cur=__b[__i];if(\"string\"==typeof __cur&&__cur.trim())return __cur;" +
                    "let __a=(Array.isArray(__x?.acceptedAnswers)?__x.acceptedAnswers.find(__s=>\"string\"==typeof __s&&__s.trim()):void 0)" +
                    "??(\"string\"==typeof __x?.correctAnswer&&__x.correctAnswer.trim()?__x.correctAnswer:void 0)" +
                    "??(__os&&Number.isInteger(__x?.correctOptionIndex)&&__x.correctOptionIndex>=0&&__x.correctOptionIndex<__os.length?__os[__x.correctOptionIndex]:void 0);" +
                    "return\"string\"==typeof __a&&__a.trim()?__a:\"\"});" +
                    "return __b.length>0&&__b.every(__v=>\"string\"==typeof __v&&__v.trim())?__b:null}," +
                    "__akiraCanFill=(__q,__iI)=>{" +
                    "if(!__q)return!1;" +
                    "if(\"fill-in-blank\"===__q.type)return!!__akiraBlanks(__q,__iI);" +
                    "if(\"multiple-choice\"===__q.type)return Array.isArray(__q.correctAnswers)&&__q.correctAnswers.length>0||Number.isInteger(__q.correctAnswer);" +
                    "if(\"locate-error-line\"===__q.type)return Number.isInteger(__q.correctAnswer);" +
                    "if(\"spot-the-error\"===__q.type)return Number.isInteger(__q.correctTokenIndex);" +
                    "if(\"put-in-order\"===__q.type)return Array.isArray(__q.correctOrder)&&__q.correctOrder.length>0;" +
                    "return!1}," +
                    "__akiraFill=(__q,__iI)=>{" +
                    "if(\"fill-in-blank\"===__q.type){let __b=__akiraBlanks(__q,__iI);return __b?($setBlanks(__b),$setFocus(null),!0):!1}" +
                    "if(\"multiple-choice\"===__q.type)return Array.isArray(__q.correctAnswers)&&__q.correctAnswers.length?($setMulti([...__q.correctAnswers]),!0):Number.isInteger(__q.correctAnswer)?($setSingle(__q.correctAnswer),!0):!1;" +
                    "if(\"locate-error-line\"===__q.type)return Number.isInteger(__q.correctAnswer)?($setSingle(__q.correctAnswer),!0):!1;" +
                    "if(\"spot-the-error\"===__q.type)return Number.isInteger(__q.correctTokenIndex)?($setSingle(__q.correctTokenIndex),!0):!1;" +
                    "if(\"put-in-order\"===__q.type)return Array.isArray(__q.correctOrder)&&__q.correctOrder.length?($setOrder([...__q.correctOrder]),!0):!1;" +
                    "return!1},__akiraResetCheck=()=>{$setChecked(!1)}"
            },
        ),
        ChunkRule(
            id = "QuizStudyHelper.allTypesShowAnswer",
            prefilter = { it.contains("isAnswerRevealed:") && it.contains("onShowAnswer:") },
            regex = QUIZ_ON_SHOW_ANSWER_REGEX,
            transform = { match ->
                val prefix = match.groupValues[1]
                val hasCheckedVar = match.groupValues[2]
                val stockExpr = match.groupValues[3]
                val qVar = match.groupValues[4]
                val setRevealedFn = match.groupValues[8]
                val fillBlanksFn = match.groupValues[9]

                // Pre-submit (!hasChecked) fills state directly; post-submit wrong state clears hasChecked
                // and isAnswerRevealed before filling so Check submits immediately without Try again wiping state.
                val helperHandler =
                    "\"lesson\"!==$qVar.type&&__akiraCanFill($qVar,$fillBlanksFn)?()=>{" +
                        "if(!$hasCheckedVar){__akiraFill($qVar,$fillBlanksFn);return}" +
                        "__akiraCanFill($qVar,$fillBlanksFn)&&(__akiraResetCheck(),$setRevealedFn(!1),__akiraFill($qVar,$fillBlanksFn))" +
                        "}:void 0"
                "$prefix($enabledCheck?$helperHandler:($stockExpr))"
            },
        ),
        ChunkRule(
            id = "QuizStudyHelper.activityPlayerAutofill",
            prefilter = {
                it.contains("onRetryBeforeChange:") && it.contains("activitySelector:") && it.contains("canSkipTask:")
            },
            regex = ACTIVITY_PLAYER_FOOTER_REGEX,
            transform = { match ->
                val prefix = match.groupValues[1]
                val taskVar = match.groupValues[2]
                val onAnswerChangeVar = match.groupValues[3]
                val statusVar = match.groupValues[4]
                val isReviewVar = match.groupValues[5]
                val isSubmittingVar = match.groupValues[6]
                val setExplOpenVar = match.groupValues[7]
                val handleTryAgainVar = match.groupValues[8]
                val footerTail = match.groupValues[9]
                val suffix = match.groupValues[10]
                val explVar = match.groupValues[11]

                val injected =
                    "showLearnWhy:$enabledCheck?!!$explVar:!0," +
                        "onShowAnswer:$enabledCheck&&!$isReviewVar&&!$isSubmittingVar&&\"SUCCEEDED\"!==$statusVar&&\"SKIPPED\"!==$statusVar&&null!==(globalThis.${AkiraRuntime.HELPER_GLOBAL}?.actAns?.($taskVar)??null)?" +
                        "()=>{let __a=globalThis.${AkiraRuntime.HELPER_GLOBAL}?.actAns?.($taskVar);if(null==__a)return;\"FAILED\"===$statusVar&&($setExplOpenVar(!1),$handleTryAgainVar()),$onAnswerChangeVar(__a)}:void 0,"
                "$prefix$injected$footerTail$suffix"
            },
        ),
        ChunkRule(
            id = "QuizStudyHelper.duelRecordAnswer",
            prefilter = { it.contains(".submitAnswer(") && it.contains("Couldn't send your answer") },
            regex = DUEL_RECORD_ANSWER_REGEX,
            transform = { match ->
                val orig = match.groupValues[1]
                val resVar = match.groupValues[2]
                val qVar = match.groupValues[3]
                "${orig}if($enabledCheck&&\"number\"==typeof $resVar?.correctIndex&&$resVar.correctIndex>=0)globalThis.${AkiraRuntime.HELPER_GLOBAL}?.duel?.set?.($qVar,$resVar.correctIndex);"
            },
        ),
        ChunkRule(
            id = "QuizStudyHelper.duelHighlightKnown",
            prefilter = { it.contains("clash-question-in") && it.contains("correctIndex") },
            regex = DUEL_HIGHLIGHT_KNOWN_REGEX,
            transform = { match ->
                val header = match.groupValues[1]
                val qVar = match.groupValues[2]
                val pickedVar = match.groupValues[3]
                val ansVar = match.groupValues[4]
                val stateFn = match.groupValues[6]
                val idxVar = match.groupValues[7]
                val midDecls = match.groupValues[8]
                val previewVar = match.groupValues[9]

                "${header}let __akK=$enabledCheck&&!$ansVar?globalThis.${AkiraRuntime.HELPER_GLOBAL}?.duel?.get?.($qVar)??null:null," +
                    "$stateFn=$idxVar=>$ansVar?$idxVar===$ansVar.correctIndex?\"correct\":$idxVar===$ansVar.picked?\"wrong\":\"default\":$pickedVar===$idxVar?\"selected\":__akK===$idxVar?\"correct\":\"default\"," +
                    midDecls +
                    "$previewVar=$ansVar?$ansVar.correctIndex:null!=$pickedVar?$pickedVar:__akK,"
            },
        ),
        ChunkRule(
            id = "QuizStudyHelper.duelFillKnownBar",
            prefilter = { it.contains("clash-fade-in") && it.contains("Loading question") },
            regex = DUEL_FILL_KNOWN_BAR_REGEX,
            transform = { match ->
                val prefix = match.groupValues[1]
                val qVar = match.groupValues[2]
                val jsxMod = match.groupValues[3]
                val ansVar = match.groupValues[4]
                val busyVar = match.groupValues[5]
                val onPickVar = match.groupValues[6]
                val footerStart = match.groupValues[7]

                val knownBar =
                    "($enabledCheck&&$qVar&&!$ansVar&&!$busyVar?(()=>{let __akK=globalThis.${AkiraRuntime.HELPER_GLOBAL}?.duel?.get?.($qVar)??null;" +
                        "return null===__akK?null:(0,$jsxMod.jsx)(\"div\",{className:\"shrink-0 border-t border-[color:var(--clash-line)] bg-[color:var(--clash-bg)] px-4 pb-[max(8px,var(--safe-area-bottom-raw))] pt-2\"," +
                        "children:(0,$jsxMod.jsxs)(\"div\",{className:\"mx-auto flex w-full max-w-content items-center justify-between gap-2\",children:[" +
                        "(0,$jsxMod.jsx)(\"span\",{className:\"font-mono text-xs text-[color:var(--clash-label)]\",children:\"Known: \"+(\"locate-error-line\"===$qVar.type?\"Line \"+(__akK+1):\"Option \"+(__akK+1))})," +
                        "(0,$jsxMod.jsx)(\"button\",{type:\"button\",onClick:()=>$onPickVar(__akK),className:\"akira-target akira-focus rounded-sm border border-[color:var(--clash-line)] bg-transparent px-3 py-1\"," +
                        "children:(0,$jsxMod.jsx)(\"span\",{className:\"font-mono text-sm font-normal leading-5 text-[color:var(--base-text-primary)]\",children:\"Fill known answer\"})})" +
                        "]})})})():null),"
                "$prefix$knownBar$footerStart"
            },
        ),
    )
}

@Suppress("unused")
val quizStudyHelperPatch = rawResourcePatch(
    name = "Quiz study helper",
    description = "Adds Fill answer and Learn why controls across lessons, Weekly Quests, Advent Calendar, checkpoints, and milestones, and remembers seen Code Clash (Battle Area) duel answers for instant highlight and one-tap fill on repeats. Exams are strictly server-graded and Daily Quests is a preview screen. Can be toggled on/off in Settings -> W3Schools patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_LEARNING)

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        CssWorkspace.ensureAkiraUiStyles(this)
        JsChunkWorkspace.registerPreservedStorageKey(DUEL_CACHE_STORAGE_KEY)
        JsChunkWorkspace.registerBootstrapSnippet("quiz-study-helper", quizStudyHelperBootstrapSnippet())
        JsChunkWorkspace.registerToggle(QUIZ_STUDY_HELPER_TOGGLE)
        JsChunkWorkspace.registerRules("Quiz study helper", quizStudyHelperRules())
    }
}
