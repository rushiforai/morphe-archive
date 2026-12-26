/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.privacy

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.execute
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.pinterest.ui.PinPageKit
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.experimental.categories.Category

/** Android's recent apps picture, which only the extension asks about, in each declared APK. */
@Category(FixtureTests::class)
class RecentsPreviewFixtureTest {
    @Test
    fun `no declared build asks about its recent apps picture itself, and the patch only turns on its switch`() {
        for (build in Fixtures.declaredBuilds()) {
            val callers = mutableListOf<String>()
            FixtureDex.forEach(build) { dex ->
                for (owner in dex.classes) for (method in owner.methods) {
                    val asks = method.implementation?.instructions?.any { instruction ->
                        (instruction as? ReferenceInstruction)?.reference?.toString()
                            ?.endsWith(";->setRecentsScreenshotEnabled(Z)V") == true
                    } == true
                    if (asks) callers += "${owner.type}->${method.name}"
                }
            }
            assertEquals("${build.name}: Pinterest's own code would undo the switch", emptyList<String>(), callers)

            val context = PatchContexts.of(ExtensionDex.classes())
            hideRecentsPreviewPatch.execute(context)
            assertEquals("${build.name}: hideRecentsPreview", 1, PinPageKit.flag(context, "hideRecentsPreview"))
        }
        val missing = PatchContexts.of(PinPageKit.extensionWithout("hideRecentsPreview"))
        assertThrows("no hideRecentsPreview stub", PatchException::class.java) { hideRecentsPreviewPatch.execute(missing) }
    }
}
