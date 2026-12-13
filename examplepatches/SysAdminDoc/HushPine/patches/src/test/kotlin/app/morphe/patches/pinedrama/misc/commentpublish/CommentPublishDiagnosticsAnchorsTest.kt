/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.misc.commentpublish

import app.morphe.Fixtures
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comment publish diagnostics numbers every way out of the publish entry and marks where the
 * comment is handed on. A build where the second part or its hand-offs moved (48.1.5 gave the
 * second part a fourth parameter and launches coroutines instead of calling the request builder)
 * has to fail here, not in the patch.
 */
class CommentPublishDiagnosticsAnchorsTest {
    @Test
    fun `the publish entry returns before the request and hands the comment on`() {
        Fixtures.forEachDeclared { apk ->
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            val owners = container.dexEntryNames.flatMap { name ->
                container.getEntry(name)!!.dexFile.classes.filter { it.type.endsWith(PUBLISH_VIEW_MODEL_SUFFIX) }
            }
            assertEquals("${apk.name}: publish view models", 1, owners.size)
            val owner = owners.single()
            val parts = publishParts(owner, owner.methods.filter { it.isPublishEntryPart() })

            val exits = parts.sumOf { part -> part.implementation!!.instructions.count { it.opcode == Opcode.RETURN_VOID } }
            val handOffs = parts.withIndex().sumOf { (ordinal, part) ->
                part.implementation!!.instructions.count { it.isHandOff(owner.type, launches = ordinal > 0) }
            }
            assertTrue("${apk.name}: the entry never returns", exits > 0)
            assertTrue("${apk.name}: the entry never hands the comment on (parts ${parts.map { it.name }})", handOffs > 0)
        }
    }
}
