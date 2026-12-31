/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.patches.pinedrama.interaction.hashtagpage

import app.morphe.Fixtures
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.takes
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * What Hide hashtag page button hooks, held to each declared build: the hashtag page's own
 * onResume, found once, with nothing jumping back to its first instruction, where the hook goes.
 * The button's id and the ShootAssem that owns it are RuntimeViewIdAnchorsTest's line.
 */
class HideHashtagPageButtonAnchorsTest {
    @Test
    fun `the hashtag page's onResume is found once and opens on the hook with the page itself`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            val taken = container.dexEntryNames.flatMap { entry ->
                container.getEntry(entry)!!.dexFile.classes.flatMap { classDef ->
                    classDef.methods.filter { HashtagPageResumeFingerprint.takes(it, classDef) }
                }
            }
            assertEquals("$version: hashtag page onResume ${taken.map { it.definingClass }}", 1, taken.size)

            val hooked = MutableMethod(taken.single())
            val implementation = hooked.implementation!!
            assertFalse("$version: something jumps to onResume's first instruction",
                implementation.instructions.any { it is BuilderOffsetInstruction && it.target.location.index == 0 })
            val stock = implementation.instructions.map { it.opcode }
            hooked.hookHashtagPageResume()

            val first = hooked.implementation!!.instructions.first()
            assertEquals(Opcode.INVOKE_STATIC_RANGE, first.opcode)
            // p0, the page, is the last register of an instance method with no parameters.
            assertEquals("$version: the hook's register", implementation.registerCount - 1, (first as RegisterRangeInstruction).startRegister)
            assertEquals("onHashtagResume", first.getReference<MethodReference>()!!.name)
            assertEquals("$version: PineDrama's own code follows untouched", stock, hooked.implementation!!.instructions.drop(1).map { it.opcode })
        }
    }
}
