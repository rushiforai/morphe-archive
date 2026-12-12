// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/learning/SkipCompletionScreensPatch.kt
package me.toidicakhia.patches.w3schools.learning

import app.morphe.patcher.patch.rawResourcePatch
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.AkiraToggleSpec
import me.toidicakhia.patches.w3schools.shared.ChunkRule
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_LEARNING
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT
import me.toidicakhia.patches.w3schools.shared.JsChunkWorkspace
import me.toidicakhia.patches.w3schools.shared.jsChunkWorkspacePatch

private const val PATCH_NAME = "Skip completion screens"

private val AUTO_COLLECT_COMPLETION_REGEX = Regex(
    """(,($IDENT)=async\(\)=>\{if\(($IDENT)\)return;if\(null===($IDENT)\)return void $IDENT\.push\($IDENT\?\?"/home"\);if\(($IDENT)\)return;[\s\S]{0,750}?returningFromCurriculumAutoWalk,"true"[\s\S]{0,260}?"/curriculum/league-welcome"\)\};)""" +
        """(return\(0,($IDENT)\.useEffect\)\(\(\)=>\{)""" +
        """(let $IDENT=0,$IDENT=0,$IDENT=-1,$IDENT=$IDENT=>\{$IDENT\|\|\($IDENT=$IDENT\);let $IDENT=Math\.min\(\($IDENT-$IDENT\)/800,1\);($IDENT)\(Math\.round\(100\*\(1-Math\.pow\(1-$IDENT,3\)\)\)\);[\s\S]{0,220}?heavyHaptic\)\(\),($IDENT)\(!0\)\)\};[\s\S]{0,90}?\(0,\7\.useEffect\)\(\(\)=>\{if\(!$IDENT\|\|($IDENT)<=0\|\|$IDENT\.current\)return;$IDENT\.current=!0;)""" +
        """(let $IDENT=0,$IDENT=-1,$IDENT=$IDENT=>\{$IDENT\|\|\($IDENT=$IDENT\);let $IDENT=Math\.min\(\($IDENT-$IDENT\)/800,1\);($IDENT)\(Math\.round\(\(1-Math\.pow\(1-$IDENT,3\)\)\*\11\)\);[\s\S]{0,220}?heavyHaptic\)\(\),($IDENT)\(!0\)\)\};)""",
)

internal val SKIP_COMPLETION_SCREENS_TOGGLE = AkiraToggleSpec(
    key = AkiraRuntime.KEY_SKIP_COMPLETION_SCREENS,
    title = "Skip completion screens",
    description = "Auto-collect XP and return straight to the map after lessons",
    category = CATEGORY_LEARNING,
    defaultEnabled = true,
)

internal fun skipCompletionScreensRules(): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(
        SKIP_COMPLETION_SCREENS_TOGGLE.key,
        SKIP_COMPLETION_SCREENS_TOGGLE.defaultEnabled,
    )
    return listOf(
        ChunkRule(
            id = "SkipCompletionScreens.autoCollectXp",
            prefilter = { it.contains("returningFromCurriculumAutoWalk") && it.contains("Collect XP") },
            regex = AUTO_COLLECT_COMPLETION_REGEX,
            ownerPatch = PATCH_NAME,
            transform = { match ->
                val handlerBlock = match.groupValues[1]
                val collectFn = match.groupValues[2]
                val busyVar = match.groupValues[3]
                val lessonVar = match.groupValues[4]
                val loadingVar = match.groupValues[5]
                val returnFirstEffect = match.groupValues[6]
                val reactMod = match.groupValues[7]
                val barLoopAndSecondHeader = match.groupValues[8]
                val setPct = match.groupValues[9]
                val setBarDone = match.groupValues[10]
                val xpTarget = match.groupValues[11]
                val xpLoopBody = match.groupValues[12]
                val setXp = match.groupValues[13]
                val setXpDone = match.groupValues[14]

                val autoCollectHook =
                    "let __akiraAuto=(0,$reactMod.useRef)(!1);" +
                        "(0,$reactMod.useEffect)(()=>{" +
                        "if($enabledCheck&&!__akiraAuto.current&&null!==$lessonVar&&!$loadingVar&&!$busyVar){" +
                        "__akiraAuto.current=!0,$collectFn()}" +
                        "},[$lessonVar,$loadingVar,$busyVar]);"

                "$handlerBlock$autoCollectHook${returnFirstEffect}if($enabledCheck)return $setPct(100),void $setBarDone(!0);${barLoopAndSecondHeader}if($enabledCheck)return $setXp($xpTarget),void $setXpDone(!0);$xpLoopBody"
            },
        ),
    )
}

@Suppress("unused")
val skipCompletionScreensPatch = rawResourcePatch(
    name = PATCH_NAME,
    description = "Automatically invokes Collect XP on the lesson completion screen and skips both haptic count-up animations so XP, lesson unlocks, and map auto-walk apply immediately. Can be toggled on/off in Settings -> W3Schools patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_LEARNING)

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        JsChunkWorkspace.registerToggle(SKIP_COMPLETION_SCREENS_TOGGLE)
        JsChunkWorkspace.registerRules(PATCH_NAME, skipCompletionScreensRules())
    }
}
