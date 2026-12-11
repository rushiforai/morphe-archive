/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.misc.incognito

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.reddit.AppCompatibility
import app.morphe.patches.reddit.misc.extension.redditExtensionPatch
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val ACCOUNT_PICKER_VM = "Lcom/reddit/screens/accountpicker/compose/AccountPickerViewModel;"
internal const val INCOGNITO_EXIT_USECASE = "Lcom/reddit/incognito/domain/e;"
internal const val INCOGNITO_HELPER = "Lapp/morphe/extension/reddit/IncognitoPersistenceHelper;"
internal const val DEEP_LINK_ACTIVITY = "Lcom/reddit/frontpage/RedditDeepLinkActivity;"
internal const val SESSION_INTERFACE = "Lcom/reddit/session/Session;"

/**
 * Reddit's Incognito session state (backed by the "com.reddit.incognito.state" store). Its `d(J)V` runs every
 * time the app returns to the foreground and ends Incognito when "last_activity" is older than the 30-minute
 * (or server-flagged 5-minute) timeout, or when the app was swiped away from recents in the meantime.
 */
internal const val INCOGNITO_SESSION_STATE = "Lo6r;"

/** Index of `invoke-interface Session->isIncognito()Z` inside [method], or -1. */
internal fun indexOfIsIncognitoCall(method: Method): Int =
    method.implementation?.instructions?.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_INTERFACE &&
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                it.definingClass == SESSION_INTERFACE && it.name == "isIncognito"
            } == true
    } ?: -1

/** Index of the `move-result` that receives the foreground "exit suppressed" check in [method], or -1. */
internal fun indexOfForegroundSuppressedResult(method: Method): Int {
    val insns = method.implementation?.instructions?.toList() ?: return -1
    val call = insns.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_VIRTUAL &&
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                it.definingClass == "Ljava/lang/Boolean;" && it.name == "booleanValue"
            } == true
    }
    if (call < 0 || call + 1 >= insns.size || insns[call + 1].opcode != Opcode.MOVE_RESULT) return -1
    return call + 1
}

/** The Incognito foreground check `o6r.d(J)V`: takes a timestamp, reads "last_activity" and decides whether to exit. */
internal fun resolveIncognitoForegroundCheck(classes: Collection<ClassDef>): Method {
    val stateClass = classes.firstOrNull { it.type == INCOGNITO_SESSION_STATE }
        ?: throw PatchException("Missing Incognito session state class: $INCOGNITO_SESSION_STATE")
    return stateClass.methods.singleOrNull { isIncognitoForegroundCheck(it) }
        ?: throw PatchException("Expected unique Incognito foreground check d(J)V in $INCOGNITO_SESSION_STATE")
}

internal fun isIncognitoForegroundCheck(method: Method): Boolean =
    method.name == "d" &&
        method.parameterTypes.map(CharSequence::toString) == listOf("J") &&
        method.returnType == "V" &&
        method.implementation?.instructions?.any { insn ->
            insn.opcode == Opcode.CONST_STRING &&
                (insn as ReferenceInstruction).reference.toString() == "last_activity"
        } == true &&
        indexOfForegroundSuppressedResult(method) >= 0

internal data class PersistentIncognitoTargets(
    val toggleMethod: Method,
    val exitMethod: Method,
)

internal fun resolvePersistentIncognitoTargets(classes: Collection<ClassDef>): PersistentIncognitoTargets {
    val byType = classes.associateBy { it.type }
    val accountPickerVm = byType[ACCOUNT_PICKER_VM]
        ?: throw PatchException("Missing AccountPickerViewModel class: $ACCOUNT_PICKER_VM")
    val toggleMethod = accountPickerVm.methods.singleOrNull {
        it.name == "O" &&
            it.parameterTypes.size == 2 &&
            it.parameterTypes[1].toString() == "Z"
    } ?: throw PatchException("Expected unique AccountPickerViewModel incognito toggle method in $ACCOUNT_PICKER_VM")

    val exitUseCase = byType[INCOGNITO_EXIT_USECASE]
        ?: throw PatchException("Missing incognito exit use-case class: $INCOGNITO_EXIT_USECASE")
    val exitMethod = exitUseCase.methods.singleOrNull {
        it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: throw PatchException("Expected unique incognito exit method in $INCOGNITO_EXIT_USECASE")

    return PersistentIncognitoTargets(toggleMethod, exitMethod)
}

@Suppress("unused")
val persistentIncognitoPatch = patch(
    name = "Persistent anonymous browsing",
    description = "Keeps Anonymous (Incognito) browsing on until you turn it off: no 30-minute inactivity timeout, " +
        "no exit when the app is swiped away or restarted, and no exit when opening links.",
    default = true,
) {
    compatibleWith(AppCompatibility.Reddit)
    dependsOn(redditExtensionPatch)

    execute {
        // Mark explicit user-initiated exit when the user toggles Incognito in AccountPickerViewModel.
        val accountPickerVm = mutableClassDefBy(ACCOUNT_PICKER_VM)
        val toggleMethod = accountPickerVm.methods.firstOrNull {
            it.name == "O" &&
                it.parameterTypes.size == 2 &&
                it.parameterTypes[1].toString() == "Z"
        } ?: throw PatchException("Could not find AccountPickerViewModel incognito toggle method in $ACCOUNT_PICKER_VM")

        toggleMethod.addInstructions(
            0,
            """
                invoke-static { p1 }, $INCOGNITO_HELPER->setUserIncognitoEnabled(Z)V
            """.trimIndent(),
        )

        // Reddit's foreground check o6r.d(J) is what actually ends Incognito: after 30 minutes in the background
        // (5 with a server flag) it posts an "incognito timeout" session exit, and after the app was swiped away
        // it posts an "app closed" exit. Both are skipped when the "suppressed" check is true, which also refreshes
        // "last_activity", so feed that check through the helper.
        val stateClass = mutableClassDefBy(INCOGNITO_SESSION_STATE)
        val foregroundCheck = stateClass.methods.singleOrNull { isIncognitoForegroundCheck(it) }
            ?: throw PatchException("Could not find Incognito foreground check d(J)V in $INCOGNITO_SESSION_STATE")
        val suppressedIndex = indexOfForegroundSuppressedResult(foregroundCheck)
        val suppressedReg = (foregroundCheck.instructions.elementAt(suppressedIndex) as OneRegisterInstruction).registerA
        foregroundCheck.addInstructions(
            suppressedIndex + 1,
            """
                invoke-static { v$suppressedReg }, $INCOGNITO_HELPER->keepIncognitoOnForeground(Z)Z
                move-result v$suppressedReg
            """.trimIndent(),
        )

        // RedditIncognitoLongPressRecorder.onAccountSwitcherOpened: only records the long-press NUX tip, skipped
        // while the user is in persistent Incognito.
        val exitUseCase = mutableClassDefBy(INCOGNITO_EXIT_USECASE)
        val exitMethod = exitUseCase.methods.firstOrNull {
            it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("Could not find incognito exit method in $INCOGNITO_EXIT_USECASE")

        exitMethod.addInstructions(
            0,
            """
                invoke-static {}, $INCOGNITO_HELPER->shouldBlockAutoExit()Z
                move-result v0
                if-eqz v0, :allow_exit
                return-void
                :allow_exit
                nop
            """.trimIndent(),
        )

        // RedditDeepLinkActivity exits Incognito before routing any deep link (REDDIT_DEEP_LINK_ACTIVITY_INCOGNITO_EXIT),
        // which logged users back into their account when opening posts from r/all. Feed the routing decision
        // through the helper so persistent Incognito keeps the session and opens the link inside it.
        val deepLinkClass = mutableClassDefBy(DEEP_LINK_ACTIVITY)
        val routeMethod = deepLinkClass.methods.firstOrNull { m ->
            m.parameterTypes.map(CharSequence::toString) == listOf("Z") && m.returnType == "V" &&
                indexOfIsIncognitoCall(m) >= 0 &&
                m.implementation!!.instructions.any { insn ->
                    insn.opcode == Opcode.CONST_STRING &&
                        (insn as ReferenceInstruction).reference.toString() == "key_incognito_mode_welcome_screen_seen"
                }
        } ?: throw PatchException("Could not find incognito deep-link exit method in $DEEP_LINK_ACTIVITY")
        val callIndex = indexOfIsIncognitoCall(routeMethod)
        val moveResult = routeMethod.instructions.elementAt(callIndex + 1)
        if (moveResult.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("Unexpected instruction after Session.isIncognito() in $DEEP_LINK_ACTIVITY")
        }
        val reg = (moveResult as OneRegisterInstruction).registerA
        routeMethod.addInstructions(
            callIndex + 2,
            """
                invoke-static/range { v$reg .. v$reg }, $INCOGNITO_HELPER->incognitoForDeepLinkExit(Z)Z
                move-result v$reg
            """.trimIndent(),
        )
    }
}
