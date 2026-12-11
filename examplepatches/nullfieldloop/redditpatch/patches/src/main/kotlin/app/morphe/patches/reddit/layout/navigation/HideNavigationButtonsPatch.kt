/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.layout.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.reddit.AppCompatibility
import app.morphe.patches.reddit.misc.extension.redditExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val GAMES_ELIGIBILITY_REPO = "Lcom/reddit/devplatform/data/repository/d;"
internal const val DEVVIT_GAMES_REPO = "Lcom/reddit/devplatform/data/repository/g;"
internal const val ANSWERS_PREFS = "Lcom/reddit/answers/data/preferences/a;"
internal const val BOTTOM_NAV_TAB_FACTORY = "Lv7a0;"
internal const val BOTTOM_NAV_CLICK_HANDLER = "Lcom/reddit/launch/bottomnav/b;"
internal const val RIF_BOTTOM_TOOLBAR_HELPER = "Lapp/morphe/extension/reddit/RifBottomToolbarHelper;"

internal data class HideNavigationTargets(
    val gamesTabEligible: Method,
    val gamesDrawerEligible: Method,
    val answersPrefWrite: Method,
)

internal fun resolveHideNavigationTargets(classes: Collection<ClassDef>): HideNavigationTargets {
    val byType = classes.associateBy { it.type }

    val gamesRepo = byType[GAMES_ELIGIBILITY_REPO]
        ?: throw PatchException("Missing games eligibility repo: $GAMES_ELIGIBILITY_REPO")
    val gamesTabEligible = gamesRepo.methods.singleOrNull {
        it.name == "c" && it.parameterTypes.map(CharSequence::toString) == listOf("J") && it.returnType == "Z"
    } ?: throw PatchException("Expected unique games eligibility method in $GAMES_ELIGIBILITY_REPO")

    val devvitRepo = byType[DEVVIT_GAMES_REPO]
        ?: throw PatchException("Missing Devvit games repo: $DEVVIT_GAMES_REPO")
    val gamesDrawerEligible = devvitRepo.methods.singleOrNull {
        it.name == "f" && it.parameterTypes.isEmpty() && it.returnType == "Z"
    } ?: throw PatchException("Expected unique Devvit games flag method in $DEVVIT_GAMES_REPO")

    val answersPrefs = byType[ANSWERS_PREFS]
        ?: throw PatchException("Missing Reddit Answers prefs: $ANSWERS_PREFS")
    val answersPrefWrite = answersPrefs.methods.singleOrNull {
        it.name == "a" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") && it.returnType == "V"
    } ?: throw PatchException("Expected unique Reddit Answers prefs method in $ANSWERS_PREFS")

    return HideNavigationTargets(gamesTabEligible, gamesDrawerEligible, answersPrefWrite)
}

@Suppress("unused")
val hideNavigationButtonsPatch = patch(
    name = "Hide navigation clutter",
    description = "Hides the Games tab and Reddit Answers, and adds RIF-style Refresh and Incognito buttons to the " +
        "bottom bar (the buttons can be switched off in redditpatch settings).",
    default = true,
) {
    compatibleWith(AppCompatibility.Reddit)
    dependsOn(redditExtensionPatch)

    execute {
        val gamesRepo = mutableClassDefBy(GAMES_ELIGIBILITY_REPO)
        val gamesMethod = gamesRepo.methods.firstOrNull {
            it.name == "c" && it.parameterTypes.map(CharSequence::toString) == listOf("J") && it.returnType == "Z"
        } ?: throw PatchException("Could not find games eligibility method in $GAMES_ELIGIBILITY_REPO")
        gamesMethod.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        val devvitRepo = mutableClassDefBy(DEVVIT_GAMES_REPO)
        val devvitMethod = devvitRepo.methods.firstOrNull {
            it.name == "f" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        } ?: throw PatchException("Could not find Devvit games flag method in $DEVVIT_GAMES_REPO")
        devvitMethod.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        val answersPrefs = mutableClassDefBy(ANSWERS_PREFS)
        val answersMethod = answersPrefs.methods.firstOrNull {
            it.name == "a" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") && it.returnType == "V"
        } ?: throw PatchException("Could not find Reddit Answers prefs method in $ANSWERS_PREFS")
        answersMethod.addInstructions(0, "return-void")

        // 1. Capture native bottom nav tab factory (v7a0) at constructor exit to build native
        //    Compose Refresh and Anon tabs using Reddit's own icons & labels.
        val tabFactoryClass = mutableClassDefBy(BOTTOM_NAV_TAB_FACTORY)
        val tabFactoryInit = tabFactoryClass.methods.firstOrNull { it.name == "<init>" }
            ?: throw PatchException("Could not find constructor in $BOTTOM_NAV_TAB_FACTORY")
        val initReturns = tabFactoryInit.implementation?.instructions?.toList().orEmpty()
            .mapIndexedNotNull { idx, insn -> if (insn.opcode == Opcode.RETURN_VOID) idx else null }
        for (retIdx in initReturns.asReversed()) {
            tabFactoryInit.addInstructions(
                retIdx,
                """
                    invoke-static/range { p0 .. p0 }, $RIF_BOTTOM_TOOLBAR_HELPER->onTabFactoryCreated(Ljava/lang/Object;)V
                """.trimIndent(),
            )
        }

        // 2. Customize the native ArrayList<Lhl6> inside v7a0.a(Z)Lpiq; right before La57;.m0(Iterable)
        //    so Reddit's own Compose bottom toolbar renders [Home, Refresh, Anon, Inbox].
        val buildTabsMethod = tabFactoryClass.methods.firstOrNull {
            it.name == "a" && it.parameterTypes.map(CharSequence::toString) == listOf("Z") && it.returnType == "Lpiq;"
        } ?: throw PatchException("Could not find a(Z)Lpiq; in $BOTTOM_NAV_TAB_FACTORY")
        val buildInsns = buildTabsMethod.implementation?.instructions?.toList().orEmpty()
        val m0CallIdx = buildInsns.indexOfLast { insn ->
            insn.opcode == Opcode.INVOKE_STATIC &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == "La57;" && ref.name == "m0"
                } == true
        }
        if (m0CallIdx != -1 && m0CallIdx + 2 < buildInsns.size) {
            val listReg = (buildInsns[m0CallIdx] as FiveRegisterInstruction).registerC
            val retReg = (buildInsns[m0CallIdx + 1] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
            // Insert at m0CallIdx + 2 (after the loop's branch target on m0CallIdx) so the loop
            // exit never jumps over our customization hook.
            buildTabsMethod.addInstructions(
                m0CallIdx + 2,
                """
                    invoke-static { v$listReg }, $RIF_BOTTOM_TOOLBAR_HELPER->customizeBottomNavTabs(Ljava/util/List;)V
                    invoke-static { v$listReg }, La57;->m0(Ljava/lang/Iterable;)Lpiq;
                    move-result-object v$retReg
                """.trimIndent(),
            )
        }

        // 3. Intercept native Compose bottom nav clicks in com.reddit.launch.bottomnav.b.invoke()
        //    so tapping Refresh or Anon runs our action and returns Unit.INSTANCE.
        val clickHandlerClass = mutableClassDefBy(BOTTOM_NAV_CLICK_HANDLER)
        val invokeMethod = clickHandlerClass.methods.firstOrNull {
            it.name == "invoke" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;"
        } ?: throw PatchException("Could not find invoke()Ljava/lang/Object; in $BOTTOM_NAV_CLICK_HANDLER")
        invokeMethod.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                iget-object v0, v0, $BOTTOM_NAV_CLICK_HANDLER->b:Lhl6;
                invoke-static { v0 }, $RIF_BOTTOM_TOOLBAR_HELPER->handleNativeTabClick(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :continue_nav_click
                sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;
                return-object v0
                :continue_nav_click
                nop
            """.trimIndent(),
        )
    }
}
