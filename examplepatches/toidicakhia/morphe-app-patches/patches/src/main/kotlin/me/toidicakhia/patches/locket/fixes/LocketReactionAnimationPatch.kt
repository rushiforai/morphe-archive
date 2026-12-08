package me.toidicakhia.patches.locket.fixes

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.locket.HERMES_BUNDLE_PATH
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.hermesStringId
import me.toidicakhia.patches.locket.rehashHermes
import me.toidicakhia.patches.locket.requireHermes96
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.HermesBytecodeBuilder
import me.toidicakhia.patches.util.Label
import me.toidicakhia.patches.util.hexToByteArray
import me.toidicakhia.patches.util.uniqueOffset

/**
 * Timing config inside `AnimatedEmojiV2.play()` in the Locket 1.247.3 bundle:
 *
 *   LoadFromEnvironment r9, r10, 4
 *   GetById r12, r9, "Easing"
 *   GetById r11, r12, "in"
 *   GetById r8, r9, "Easing"
 *   GetById r8, r8, "quad"
 *   Call2 r8, r11, r12, r8
 *   PutNewOwnById r5, r8, "easing"
 *
 * Reanimated reads the system Reduce Motion flag when a timing config has no
 * `reduceMotion` field. With Android animations turned off, `withTiming`
 * jumps straight to its final value, so the reaction emoji rain is never
 * visible even though the reaction request still reaches the server. The
 * config is replaced with the equivalent `Easing.quad` (Reanimated's
 * `Easing.in` is the identity function) plus `reduceMotion: true`, which
 * makes Reanimated animate regardless of the system flag.
 *
 * Reanimated's ReduceMotion enum is string-valued in this bundle ("system",
 * "always", "never"). `getReduceMotionFromConfig` returns true only for
 * "always", so `true` (like "never") forces the animation. The two-byte
 * `LoadConstTrue` is used instead of loading the "never" string because the
 * replacement must fit the original 38-byte block.
 */
private val EMOJI_TIMING_CONFIG =
    "2e090a04370c0907b894370b0c08e15b37080907b8943708080923a753080b0c08400508be62"
        .hexToByteArray()

/** Jumps over five unreachable padding bytes to the replacement body. */
private const val EMOJI_TIMING_PADDING = 5

/**
 * Keeps the reaction emoji rain on screen when Android's animation scale is
 * zero (for example Samsung's "Remove animations" accessibility setting).
 */
@Suppress("unused")
val locketReactionAnimationPatch = resourcePatch(
    name = "Keep reaction animations",
    description = "Keeps the emoji rain visible after sending or receiving a reaction when " +
        "Android's animations are turned off. Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.FIXES)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        val offset = bytecode.uniqueOffset(
            EMOJI_TIMING_CONFIG,
            "the reaction emoji timing config"
        )

        val easingId = bytecode.hermesStringId("Easing")
        val quadId = bytecode.hermesStringId("quad")
        val easingKeyId = bytecode.hermesStringId("easing")
        val reduceMotionId = bytecode.hermesStringId("reduceMotion")

        val replacement = HermesBytecodeBuilder().apply {
            val body = Label()
            jmpLong(body)
            append(ByteArray(EMOJI_TIMING_PADDING))
            mark(body)
            loadFromEnvironment(9, 10, 4)
            // Cache slots 7 and 9 are the ones the original lookups used.
            getById(8, 9, 7, easingId)
            getById(8, 8, 9, quadId)
            putNewOwnById(5, 8, easingKeyId)
            loadConstTrue(8)
            putNewOwnById(5, 8, reduceMotionId)
        }.build()

        if (replacement.size != EMOJI_TIMING_CONFIG.size) {
            throw PatchException(
                "The reaction animation config changed size " +
                    "(${replacement.size} != ${EMOJI_TIMING_CONFIG.size})."
            )
        }

        replacement.copyInto(bytecode, offset)
        bytecode.rehashHermes()
        bundle.writeBytes(bytecode)
    }
}
