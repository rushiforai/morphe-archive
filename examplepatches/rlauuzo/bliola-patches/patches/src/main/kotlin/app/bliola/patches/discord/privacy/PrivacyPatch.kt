// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:Suppress("unused")

package app.bliola.patches.discord.privacy

import app.bliola.patches.discord.misc.phoenix.Applies
import app.bliola.patches.discord.misc.phoenix.EXTENSION_PACKAGE
import app.bliola.patches.discord.misc.phoenix.SwitchedFeature
import app.bliola.patches.discord.misc.phoenix.phoenixFeaturePatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PRIVACY = "${EXTENSION_PACKAGE}privacy/Privacy;"
private const val APP_LOCK = "${EXTENSION_PACKAGE}privacy/AppLock;"
private const val PHOENIX_DSN_KEY = "com.discord.nativeapp.SENTRY_DSN"

// Sentry treats an empty DSN as disabled.
private object SentrySetDsnFingerprint : Fingerprint(
    name = "setDsn",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IPUT_OBJECT, name = "dsn")
    )
)

// AndroidX's ComponentDialog, the dialog class of every Phoenix sheet and modal, and of React Native's modals.
private object DialogStartFingerprint : Fingerprint(
    name = "onStart",
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_SUPER, definingClass = "Landroid/app/Dialog;", name = "onStart"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "ON_RESUME")
    )
)

private object PhoenixCrashDsnFingerprint : Fingerprint(
    filters = listOf(
        string(PHOENIX_DSN_KEY),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "Landroid/os/BaseBundle;",
            name = "getString",
            parameters = listOf("Ljava/lang/String;"),
            returnType = "Ljava/lang/String;"
        )
    )
)

// The SDK's own class, whose public names AppsFlyer keeps. Its other start methods end in this one.
private object StartAppsFlyerFingerprint : Fingerprint(
    superclass = "Lcom/appsflyer/AppsFlyerLib;",
    name = "start",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Lcom/appsflyer/attribution/AppsFlyerRequestListener;"
    )
)

internal fun filterCrashDsnCall(register: Int): String {
    val invoke = if (register > 15) {
        "invoke-static/range { v$register .. v$register }"
    } else {
        "invoke-static { v$register }"
    }
    return """
        $invoke, $PRIVACY->filterCrashDsn(Ljava/lang/String;)Ljava/lang/String;
        move-result-object v$register
    """.trimIndent()
}

val privacyPatch = phoenixFeaturePatch(
    name = "Privacy",
    description = "Blocks analytics, crash reports and tracking in links you send, and adds switches in the Bliola " +
            "menu to lock the app, keep your status from going idle, hide your typing indicator and keep read state local.",
    group = "Privacy",
    features = listOf(
        SwitchedFeature(
            label = "App lock",
            description = "Asks for your phone's screen lock when you open Discord or return after 30 seconds. On " +
                    "Android 8 or newer it also hides Discord's screen in recent apps.",
            feature = "privacy/AppLock;->appLock",
            default = false,
            applies = Applies.AT_ONCE,
            early = true
        ),
        SwitchedFeature(
            label = "Block analytics",
            description = "Stops Discord from logging what you do.",
            feature = "privacy/Privacy;->blockAnalytics",
            applies = Applies.AT_ONCE
        ),
        SwitchedFeature(
            label = "Block crash reports",
            description = "Stops Discord from sending crash reports.",
            feature = "privacy/Privacy;->blockCrashReports",
            applies = Applies.AFTER_RESTART,
            early = true
        ),
        SwitchedFeature(
            label = "Clean sent links",
            description = "Removes tracking from links when you send them.",
            feature = "privacy/Privacy;->cleanOutgoingLinks",
            applies = Applies.AT_ONCE
        ),
        SwitchedFeature(
            label = "Disable idle status",
            description = "Keeps your status from turning idle while Discord is in the background.",
            feature = "privacy/Privacy;->disableIdleStatus",
            default = false,
            applies = Applies.AT_ONCE
        ),
        SwitchedFeature(
            label = "Hide typing indicator",
            description = "Stops others from seeing that you are typing.",
            feature = "privacy/Privacy;->hideTypingIndicator",
            default = false,
            applies = Applies.AT_ONCE
        ),
        SwitchedFeature(
            label = "Local read state",
            description = "Marks messages as read on this phone only.",
            feature = "privacy/Privacy;->localReadState",
            default = false,
            applies = Applies.AT_ONCE
        )
    )
) {
    DialogStartFingerprint.method.addInstruction(0, "invoke-static { }, $APP_LOCK->onDialog()V")

    SentrySetDsnFingerprint.method.addInstructions(
        0,
        """
            invoke-static { p1 }, $PRIVACY->filterCrashDsn(Ljava/lang/String;)Ljava/lang/String;
            move-result-object p1
        """
    )

    StartAppsFlyerFingerprint.method.addInstructions(
        0,
        """
            invoke-static { }, $PRIVACY->blocksAnalytics()Z
            move-result v0
            if-eqz v0, :start
            return-void
            :start
            nop
        """
    )

    PhoenixCrashDsnFingerprint.method.apply {
        val moveResultIndex = PhoenixCrashDsnFingerprint.instructionMatches.last().index + 1
        val moveResult = getInstruction(moveResultIndex)
        require(moveResult.opcode == Opcode.MOVE_RESULT_OBJECT) {
            "Expected move-result-object after $PHOENIX_DSN_KEY lookup, found ${moveResult.opcode}"
        }
        val dsnRegister = (moveResult as OneRegisterInstruction).registerA

        addInstructions(
            moveResultIndex + 1,
            filterCrashDsnCall(dsnRegister)
        )
    }
}
