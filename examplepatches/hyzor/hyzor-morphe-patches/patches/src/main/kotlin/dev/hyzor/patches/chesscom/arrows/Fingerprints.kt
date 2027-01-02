@file:Suppress("ktlint:standard:filename")

package dev.hyzor.patches.chesscom.arrows

import app.morphe.patcher.Fingerprint

/**
 * chess.com's Compose bottom bar button; the bar's Arrows and Clear use the same composable.
 * Ported from Showshin-Patches (GPL-3.0).
 */
internal object BottomButtonFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("\$this\$BottomButton"),
)
