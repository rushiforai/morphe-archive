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
import app.morphe.patches.reddit.shared.allClasses
import app.morphe.patches.reddit.shared.insns
import app.morphe.patches.reddit.shared.methodRef
import app.morphe.patches.reddit.shared.mutable
import app.morphe.patches.reddit.shared.params
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val GAMES_ELIGIBILITY_REPO = "Lcom/reddit/devplatform/data/repository/d;"
internal const val DEVVIT_GAMES_REPO = "Lcom/reddit/devplatform/data/repository/g;"
internal const val ANSWERS_PREFS = "Lcom/reddit/answers/data/preferences/a;"
internal const val BOTTOM_NAV_CLICK_HANDLER = "Lcom/reddit/launch/bottomnav/b;"
internal const val RIF_BOTTOM_TOOLBAR_HELPER = "Lapp/morphe/extension/reddit/RifBottomToolbarHelper;"
internal const val SESSION_MODE = "Lcom/reddit/session/mode/common/SessionMode;"

/**
 * Reddit's Compose bottom bar, found by shape because its classes are obfuscated differently per build
 * (build 2649050 / 2649001): the tab model `hl6` / `jl6` (BottomNavTabUiModel), the tab factory `v7a0` / `w7a0`
 * that holds one template per tab and builds the visible list in `a(Z)`, and the `m0(Iterable)` call (`a57` /
 * another grab-bag class) that freezes that list.
 */
internal data class BottomNavTargets(
    val tabModel: String,
    val factoryClass: ClassDef,
    val buildTabs: Method,
    val freezeCallIndex: Int,
    val freezeCall: MethodReference,
)

internal fun resolveBottomNavTargets(classes: Collection<ClassDef>): BottomNavTargets {
    val clickHandler = classes.firstOrNull { it.type == BOTTOM_NAV_CLICK_HANDLER }
        ?: throw PatchException("Missing bottom nav click handler: $BOTTOM_NAV_CLICK_HANDLER")
    val tabModel = clickHandler.fields.singleOrNull { it.name == "b" }?.type
        ?: throw PatchException("Missing tab model field b in $BOTTOM_NAV_CLICK_HANDLER")

    val factories = classes.filter { cls ->
        cls.fields.count { it.type == tabModel } >= 6 && cls.fields.any { it.type == SESSION_MODE } &&
            cls.methods.any { it.name == "a" && it.params == listOf("Z") }
    }
    val factoryClass = factories.singleOrNull()
        ?: throw PatchException("Expected one bottom nav tab factory for $tabModel, found ${factories.map { it.type }}")
    val buildTabs = factoryClass.methods.single { it.name == "a" && it.params == listOf("Z") }

    val insns = buildTabs.insns
    val freezeCallIndex = insns.indexOfLast { insn ->
        insn.opcode == Opcode.INVOKE_STATIC && methodRef(insn)?.let {
            it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Iterable;") &&
                it.returnType == buildTabs.returnType
        } == true
    }
    if (freezeCallIndex < 0 || freezeCallIndex + 2 >= insns.size || insns[freezeCallIndex + 1].opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("Could not find the tab list freeze call in ${factoryClass.type}->a(Z)")
    }
    return BottomNavTargets(tabModel, factoryClass, buildTabs, freezeCallIndex, methodRef(insns[freezeCallIndex])!!)
}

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

        val nav = resolveBottomNavTargets(allClasses())

        // 1. Capture the native bottom nav tab factory at constructor exit to build native Compose Refresh and Anon
        //    tabs using Reddit's own icons & labels.
        val tabFactoryClass = mutableClassDefBy(nav.factoryClass.type)
        val tabFactoryInit = tabFactoryClass.methods.firstOrNull { it.name == "<init>" }
            ?: throw PatchException("Could not find constructor in ${nav.factoryClass.type}")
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

        // 2. Customize the native tab list inside the factory's a(Z) right after it is frozen, then freeze it
        //    again, so Reddit's own Compose bottom toolbar renders [Home, Refresh, Anon, Inbox].
        val buildTabsMethod = mutable(nav.buildTabs)
        val buildInsns = buildTabsMethod.implementation!!.instructions.toList()
        val listReg = (buildInsns[nav.freezeCallIndex] as FiveRegisterInstruction).registerC
        val retReg = (buildInsns[nav.freezeCallIndex + 1] as OneRegisterInstruction).registerA
        val freeze = nav.freezeCall
        // Insert at freezeCallIndex + 2 (after the loop's branch target on the call) so the loop exit never jumps
        // over our customization hook.
        buildTabsMethod.addInstructions(
            nav.freezeCallIndex + 2,
            """
                invoke-static { v$listReg }, $RIF_BOTTOM_TOOLBAR_HELPER->customizeBottomNavTabs(Ljava/util/List;)V
                invoke-static { v$listReg }, ${freeze.definingClass}->${freeze.name}(Ljava/lang/Iterable;)${freeze.returnType}
                move-result-object v$retReg
            """.trimIndent(),
        )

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
                iget-object v0, v0, $BOTTOM_NAV_CLICK_HANDLER->b:${nav.tabModel}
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
