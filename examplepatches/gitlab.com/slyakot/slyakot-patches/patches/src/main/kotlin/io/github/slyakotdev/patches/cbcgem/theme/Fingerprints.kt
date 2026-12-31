package io.github.slyakotdev.patches.cbcgem.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal

/**
 * The Compose colour palette in 11.56.0.253300 (`LOk/j;-><clinit>()V`, `OttColor.kt`).
 *
 * The app's Compose screens do not read `res/values/colors.xml`; they use their own copy of
 * the same greys, written as ARGB literals in this static initializer.
 */
object ComposePaletteFingerprint : Fingerprint(
    name = "<clinit>",
    parameters = listOf(),
    returnType = "V",
    filters = listOf(
        literal(0xff191919L),
        literal(0x80191919L),
        literal(0xcc191919L),
        literal(0xff222222L),
    ),
)
