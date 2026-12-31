/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.folders

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.requireReachable

internal const val APP_PASSCODE = "$EXTENSION_PACKAGE/misc/AppPasscode;"
internal const val SHARED_CONFIG = "Lorg/telegram/messenger/SharedConfig;"
internal const val PASSCODE_HASH = "$SHARED_CONFIG->passcodeHash:Ljava/lang/String;"
internal const val PASSCODE_TYPE = "$SHARED_CONFIG->passcodeType:I"
internal const val CHECK_PASSCODE = "$SHARED_CONFIG->checkPasscode(Ljava/lang/String;)Z"
internal const val PASSCODE_RETRY = "$SHARED_CONFIG->passcodeRetryInMs:J"
internal const val PASSCODE_COUNTED = "$SHARED_CONFIG->lastUptimeMillis:J"
internal const val BAD_PASSCODE_TRIES = "$SHARED_CONFIG->badPasscodeTries:I"
internal const val MISSED_PASSCODE = "$SHARED_CONFIG->increaseBadPasscodeTries()V"
internal const val SAVE_CONFIG = "$SHARED_CONFIG->saveConfig()V"

/**
 * The app passcode the hidden chats ask for again. The runtime only reads Telegram's own passcode
 * state and has Telegram check what was typed, so there is no hook in Telegram's code: this checks
 * the things the stubs read are reachable, or throws and the switch is left out. That includes
 * Telegram's own count of wrong tries and the wait it makes, which a wrong try here adds to, so
 * the prompt is never an easier way to guess the passcode than Telegram's lock screen.
 */
internal fun BytecodePatchContext.requireAppPasscodeRuntime() {
    requireStatusMethod("hiddenPasscode")
    controlHook(APP_PASSCODE, "passcodeSet", emptyList(), "Z")
    controlHook(APP_PASSCODE, "passcodePin", emptyList(), "Z")
    controlHook(APP_PASSCODE, "passcodeMatches", listOf("Ljava/lang/String;"), "Z")
    controlHook(APP_PASSCODE, "retryMillis", emptyList(), "J")
    controlHook(APP_PASSCODE, "retryCounted", emptyList(), "J")
    controlHook(APP_PASSCODE, "retryLeft", listOf("J", "J"), "V")
    controlHook(APP_PASSCODE, "missedTry", emptyList(), "V")
    controlHook(APP_PASSCODE, "matchedTry", emptyList(), "V")
    requireReachable(PASSCODE_HASH, true)
    requireReachable(PASSCODE_TYPE, true)
    requireReachable(CHECK_PASSCODE, true)
    requireReachable(PASSCODE_RETRY, true)
    requireReachable(PASSCODE_COUNTED, true)
    requireReachable(BAD_PASSCODE_TRIES, true)
    requireReachable(MISSED_PASSCODE, true)
    requireReachable(SAVE_CONFIG, true)
}

internal fun BytecodePatchContext.writeAppPasscodeStubs() {
    // Telegram keeps "" for no passcode, and a PIN is type 0.
    writeStub(APP_PASSCODE, "passcodeSet", 1, """
        sget-object v0, $PASSCODE_HASH
        if-eqz v0, :none
        invoke-virtual {v0}, Ljava/lang/String;->length()I
        move-result v0
        if-eqz v0, :none
        const/4 v0, 0x1
        return v0
        :none
        const/4 v0, 0x0
        return v0
    """)
    writeStub(APP_PASSCODE, "passcodePin", 1, """
        sget v0, $PASSCODE_TYPE
        if-nez v0, :password
        const/4 v0, 0x1
        return v0
        :password
        const/4 v0, 0x0
        return v0
    """)
    writeStub(APP_PASSCODE, "passcodeMatches", 2, """
        invoke-static {p0}, $CHECK_PASSCODE
        move-result v0
        return v0
    """)
    // Telegram's lock screen counts its wait down from lastUptimeMillis, on the elapsed realtime clock.
    writeStub(APP_PASSCODE, "retryMillis", 2, """
        sget-wide v0, $PASSCODE_RETRY
        return-wide v0
    """)
    writeStub(APP_PASSCODE, "retryCounted", 2, """
        sget-wide v0, $PASSCODE_COUNTED
        return-wide v0
    """)
    writeStub(APP_PASSCODE, "retryLeft", 4, """
        sput-wide p0, $PASSCODE_RETRY
        sput-wide p2, $PASSCODE_COUNTED
        invoke-static {}, $SAVE_CONFIG
        return-void
    """)
    // The lock screen's own wrong try: one more on the count, and from the third a wait, saved.
    writeStub(APP_PASSCODE, "missedTry", 0, """
        invoke-static {}, $MISSED_PASSCODE
        return-void
    """)
    // And its right one: the count starts again, saved.
    writeStub(APP_PASSCODE, "matchedTry", 1, """
        const/4 v0, 0x0
        sput v0, $BAD_PASSCODE_TRIES
        invoke-static {}, $SAVE_CONFIG
        return-void
    """)
}
