/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.tarot.ad

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * MainActivity.onCreate: `getPackageName().endsWith(".full")`. The paid app (package `*.full`)
 * skips adding the "ads" fragment; the free one adds it.
 */
internal object FullVersionCheckFingerprint : Fingerprint(
    definingClass = "Lcom/eryodsoft/android/cards/common/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string(".full"),
        methodCall(smali = "Ljava/lang/String;->endsWith(Ljava/lang/String;)Z"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)
