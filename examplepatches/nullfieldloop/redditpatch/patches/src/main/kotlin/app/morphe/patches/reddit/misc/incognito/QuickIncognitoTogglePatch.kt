/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.misc.incognito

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
import app.morphe.patches.reddit.shared.setExtensionString
import app.morphe.patches.reddit.shared.singleMethod
import app.morphe.patches.reddit.shared.usesString
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

internal const val NUX_OPEN_OPPORTUNITY = "Lcom/reddit/incognito/nux/RedditIncognitoNuxCoordinator\$openOpportunity\$1;"
internal const val QUICK_TOGGLE_HELPER = "Lapp/morphe/extension/reddit/IncognitoQuickToggleHelper;"
internal const val INTERNAL_SESSION_EVENT = "Lcom/reddit/session/mode/event/InternalSessionEvent;"

/**
 * Reddit's session event factory (`tko0` in build 2649050, `elo0` in 2649001): the class whose static
 * `d(String, boolean)` builds the "enter_incognito" InternalSessionEvent. The extension uses it by name.
 */
internal fun resolveSessionEventFactory(classes: Collection<ClassDef>): ClassDef {
    val builder = classes.singleMethod("enter_incognito session event builder (String, Z)InternalSessionEvent") { _, m ->
        m.params == listOf("Ljava/lang/String;", "Z") && m.returnType == INTERNAL_SESSION_EVENT &&
            m.usesString("enter_incognito")
    }
    return classes.first { it.type == builder.definingClass }
}

/** The static builder of the "login" InternalSessionEvent in the session event factory (e in 2649050 and 2650001). */
internal val LOGIN_EVENT_BUILDER_PARAMS = listOf(
    "Ljava/lang/String;", "Ljava/lang/String;", "Z", "Z", "Ljava/lang/String;", "Landroid/content/Intent;", "Z", "Z", "Z", "I",
)

/**
 * RedditSessionManager (`com.reddit.session.h` in 2649050, `com.reddit.session.i` in 2650001), found by the
 * session services it holds.
 */
internal fun resolveSessionManager(classes: Collection<ClassDef>): ClassDef {
    val services = setOf(
        "Lcom/reddit/session/loid/a;",
        "Lcom/reddit/session/token/a;",
        "Lcom/reddit/session/orchestrator/a;",
    )
    val hits = classes.filter { cls -> cls.fields.map { it.type }.toSet().containsAll(services) }
    return hits.singleOrNull()
        ?: throw PatchException("Expected one RedditSessionManager, found ${hits.size}: ${hits.joinToString { it.type }}")
}

/** RedditSessionManager's dispatch(InternalSessionEvent) (D), the one that posts to "mainThreadHandler". */
internal fun resolveSessionDispatch(classes: Collection<ClassDef>, manager: ClassDef = resolveSessionManager(classes)): Method =
    manager.methods.singleOrNull {
        it.params == listOf(INTERNAL_SESSION_EVENT) && it.returnType == "V" && it.usesString("mainThreadHandler")
    } ?: throw PatchException("Expected unique session event dispatch method in ${manager.type}")

internal data class SessionEventNames(val factory: String, val enterIncognito: String, val login: String)

/** The session event factory and the names of its enter_incognito and login builders (d/b and e). */
internal fun resolveSessionEventNames(classes: Collection<ClassDef>): SessionEventNames {
    val factory = resolveSessionEventFactory(classes)
    val enter = factory.methods.single {
        it.params == listOf("Ljava/lang/String;", "Z") && it.returnType == INTERNAL_SESSION_EVENT && it.usesString("enter_incognito")
    }
    val login = factory.methods.singleOrNull {
        it.params == LOGIN_EVENT_BUILDER_PARAMS && it.returnType == INTERNAL_SESSION_EVENT
    } ?: throw PatchException("Expected unique login session event builder in ${factory.type}")
    return SessionEventNames(factory.type, enter.name, login.name)
}

internal data class QuickIncognitoToggleTargets(
    val nuxController: ClassDef,
    val nuxEligible: Method,
    val nuxShow: Method,
)

/**
 * RedditIncognitoNuxCoordinator (`com.reddit.incognito.nux.f` in 2026.49.0 and 2026.50.0, `e` in 2026.51.0), found
 * through its openOpportunity coroutine, whose constructor takes the coordinator first. The eligibility check is
 * its ()Z method that asks Session.isLoggedIn (e), and the show method is its ()V method that starts
 * openOpportunity (i, then h in 2026.51.0).
 */
internal fun resolveQuickIncognitoToggleTargets(classes: Collection<ClassDef>): QuickIncognitoToggleTargets {
    val opportunity = classes.firstOrNull { it.type == NUX_OPEN_OPPORTUNITY }
        ?: throw PatchException("Missing incognito NUX openOpportunity coroutine: $NUX_OPEN_OPPORTUNITY")
    val controllerType = opportunity.methods.firstOrNull { it.name == "<init>" }?.params?.firstOrNull()
        ?: throw PatchException("Missing constructor in $NUX_OPEN_OPPORTUNITY")
    val nuxCls = classes.firstOrNull { it.type == controllerType }
        ?: throw PatchException("Missing incognito NUX controller: $controllerType")

    val nuxEligible = nuxCls.methods.singleOrNull { m ->
        m.params.isEmpty() && m.returnType == "Z" &&
            m.insns.any { methodRef(it)?.let { r -> r.name == "isLoggedIn" && r.definingClass == "Lcom/reddit/session/Session;" } == true }
    } ?: throw PatchException("Expected unique incognito NUX eligibility method in $controllerType")

    val nuxShow = nuxCls.methods.singleOrNull { m ->
        m.params.isEmpty() && m.returnType == "V" &&
            m.insns.any { methodRef(it)?.let { r -> r.name == "<init>" && r.definingClass == NUX_OPEN_OPPORTUNITY } == true }
    } ?: throw PatchException("Expected unique incognito NUX show method in $controllerType")

    return QuickIncognitoToggleTargets(nuxCls, nuxEligible, nuxShow)
}

internal const val TRANSITION_DONT_SHOW_AGAIN_CHECK =
    "Lcom/reddit/incognito/data/RedditIncognitoTransitionPrefsDelegate\$isDontShowAgainEnabled\$1;"

/**
 * RedditIncognitoTransitionPrefsDelegate's suspend isDontShowAgainEnabled() (`com.reddit.incognito.data.d.a` in
 * 2649050), which reads "key_incognito_transition_dont_show_again". When it returns true, Reddit skips its
 * "You're incognito" sheet, as if the user had tapped "Don't show again".
 */
internal fun resolveIncognitoTransitionSheetCheck(classes: Collection<ClassDef>): Method =
    classes.singleMethod("isDontShowAgainEnabled(Continuation)") { _, m ->
        m.returnType == "Ljava/lang/Object;" && m.params.size == 1 &&
            m.usesString("key_incognito_transition_dont_show_again") &&
            m.insns.any { insn -> methodRef(insn)?.let { it.definingClass == TRANSITION_DONT_SHOW_AGAIN_CHECK && it.name == "<init>" } == true }
    }

@Suppress("unused")
val quickIncognitoTogglePatch = patch(
    name = "Quick anonymous toggle",
    description = "Skips Reddit's Anonymous (Incognito) intro, confirmation and \"You're incognito\" screens, so " +
        "Incognito turns on and off in one tap, including from the bottom bar's Incognito button.",
    default = true,
) {
    category("Anonymous browsing")
    compatibleWith(AppCompatibility.Reddit)
    dependsOn(redditExtensionPatch)

    execute {
        val targets = resolveQuickIncognitoToggleTargets(allClasses())
        val nuxClass = mutableClassDefBy(targets.nuxController.type)

        mutable(targets.nuxEligible).addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
        mutable(targets.nuxShow).addInstructions(0, "return-void")

        // Skip the "You're incognito" sheet shown after switching, as if "Don't show again" had been tapped.
        mutable(resolveIncognitoTransitionSheetCheck(allClasses())).addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0
            """.trimIndent(),
        )

        // Capture live incognito NUX controller (which holds Session) at constructor exit.
        val nuxInit = nuxClass.methods.firstOrNull { it.name == "<init>" }
            ?: throw PatchException("Could not find constructor in ${targets.nuxController.type}")
        val nuxReturns = nuxInit.implementation?.instructions?.toList().orEmpty()
            .mapIndexedNotNull { idx, insn -> if (insn.opcode == Opcode.RETURN_VOID) idx else null }
        for (retIdx in nuxReturns.asReversed()) {
            nuxInit.addInstructions(
                retIdx,
                """
                    invoke-static/range { p0 .. p0 }, $QUICK_TOGGLE_HELPER->registerNuxController(Ljava/lang/Object;)V
                """.trimIndent(),
            )
        }

        // Tell the extension which class builds session events and which methods to call, since these names differ
        // per build.
        val classes = allClasses()
        val events = resolveSessionEventNames(classes)
        setExtensionString(
            QUICK_TOGGLE_HELPER,
            "sessionEventFactoryClass",
            events.factory.removePrefix("L").removeSuffix(";").replace('/', '.'),
        )
        setExtensionString(QUICK_TOGGLE_HELPER, "enterIncognitoBuilderName", events.enterIncognito)
        setExtensionString(QUICK_TOGGLE_HELPER, "loginBuilderName", events.login)

        // Capture live RedditSessionManager singleton at constructor exit so the bottom toolbar
        // Anon button genuinely dispatches enter_incognito / exit events.
        val sessionManager = resolveSessionManager(classes)
        setExtensionString(QUICK_TOGGLE_HELPER, "sessionDispatchMethodName", resolveSessionDispatch(classes, sessionManager).name)
        val sessionMgrClass = mutableClassDefBy(sessionManager.type)
        val sessionMgrInit = sessionMgrClass.methods.firstOrNull { it.name == "<init>" }
            ?: throw PatchException("Could not find constructor in ${sessionManager.type}")
        val mgrReturns = sessionMgrInit.implementation?.instructions?.toList().orEmpty()
            .mapIndexedNotNull { idx, insn -> if (insn.opcode == Opcode.RETURN_VOID) idx else null }
        for (retIdx in mgrReturns.asReversed()) {
            sessionMgrInit.addInstructions(
                retIdx,
                """
                    invoke-static/range { p0 .. p0 }, $QUICK_TOGGLE_HELPER->registerSessionManager(Ljava/lang/Object;)V
                """.trimIndent(),
            )
        }
    }
}
