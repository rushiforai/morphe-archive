/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram declarations of the same names. See scripts/port-hushgram.py.
 */
package app.hushgram.patches.shared.compat

import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.morphe.patcher.patch.Compatibility

/** The ported patches apply to the Instagram build the rest of Vetra does. */
internal object AppCompatibilities {
    fun instagram(): Array<Compatibility> = arrayOf(COMPATIBILITY_INSTAGRAM)
}
