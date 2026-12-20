/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 */

package app.morphe.patches.music.misc.debugging

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicFeatureFlagLookupTest {
    private fun lookup(vararg parameterTypes: String) = ImmutableMethod(
        "LTest;", "lookup", parameterTypes.map { ImmutableMethodParameter(it, null, null) }, "Z",
        AccessFlags.PUBLIC.value, null, null, null
    )

    @Test
    fun acceptsEveryYouTubeMusicLookupShape() {
        // 9.50: indexed lookups, with and without default.
        assertTrue(lookup("I", "J", "Z").isFlagLookup("Z"))
        assertTrue(lookup("I", "J").isFlagLookup("Z"))
        // 9.40 and 8.12 cold and hot lookups.
        assertTrue(lookup("J", "Z").isFlagLookup("Z"))
        assertTrue(lookup("J").isFlagLookup("Z"))
        // 8.12 static lookup and the 6.20 static lookup without default.
        assertTrue(lookup("Lconfig;", "J", "Z").isFlagLookup("Z"))
        assertTrue(lookup("Lconfig;", "J").isFlagLookup("Z"))
    }

    @Test
    fun longDefaultIsNotTakenForTheFlag() {
        assertTrue(lookup("J", "J").isFlagLookup("J"))
        assertTrue(lookup("I", "J", "J").isFlagLookup("J"))
        assertFalse(lookup("J", "J").isFlagLookup("D"))
    }

    @Test
    fun rejectsMethodsThatDoNotReadAFlag() {
        assertFalse(lookup().isFlagLookup("Z"))
        assertFalse(lookup("Z").isFlagLookup("Z"))
        assertFalse(lookup("J", "I").isFlagLookup("Z"))
        assertFalse(lookup("J", "Z", "Z").isFlagLookup("Z"))
        assertFalse(lookup("D", "J").isFlagLookup("D"))
        assertFalse(lookup("I", "I", "J").isFlagLookup("Z"))
    }
}
