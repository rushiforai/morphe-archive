/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.interaction.feedmute

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.shared.guardAtEntry
import app.morphe.util.findMutableMethodOf

/**
 * Asks the extension before PineDrama takes the sound: the player session's lasting request and
 * the page helper's transient one, made on each resume. Mute feed videos turns both down while a
 * muted feed video is in front, and Screen time keeps both until the first video gets its tap.
 * Installed once, whichever of the two was picked.
 */
internal val feedFocusPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)

    execute {
        val sessionType = readSessionAbandon(SimAudioSessionAbandonFingerprint.method).session
        val session = classDefByOrNull(sessionType)
            ?: throw PatchException("$PATCH: $sessionType isn't in this build.")
        val request = sessionFocusRequest(session, SimAudioFocusRequestFingerprint.method)
        val page = resolvePageFocus(
            AbandonAudioFocusFingerprint.matchAllOrNull().orEmpty().map { it.originalClassDef },
        ) { classDefByOrNull(it) }

        mutableClassDefBy(session.type).methods
            .single { it.name == request.name && it.parameterTypes.isEmpty() }
            .guardAtEntry(PATCH, "invoke-static/range { p0 .. p0 }, $FEED_MUTE->holdSessionFocus(Ljava/lang/Object;)Z", "return-void")
        mutableClassDefBy(page.helper).findMutableMethodOf(page.request)
            .guardAtEntry(PATCH, "invoke-static/range { p0 .. p0 }, $FEED_MUTE->holdPageFocus(Ljava/lang/Object;)Z", "return-void")

        rewriteFeedMuteBridge("requestSessionFocus", 1, sessionBridge(session.type, request.name))
        rewriteFeedMuteBridge("requestPageFocus", 1, pageBridge(page.helper, page.request.name))
    }
}
