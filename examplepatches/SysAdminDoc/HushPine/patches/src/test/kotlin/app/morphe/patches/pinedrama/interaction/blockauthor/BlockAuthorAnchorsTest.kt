/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.patches.pinedrama.interaction.blockauthor

import app.morphe.Fixtures
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * The block button's request and its skip to the next video, held to each declared PineDrama
 * build through the same check the patch makes before it puts the button in.
 */
class BlockAuthorAnchorsTest {
    @Test
    fun `everything the block button reaches is on each declared build`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            assertNull("${apk.name}", blockContractProblem { classes[it] })
        }
    }

    @Test
    fun `a build without one of them is refused by name`() {
        assertEquals("BlockApi\$BlockService is gone", blockContractProblem { null })
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            val api = classes.getValue(BLOCK_API_CLASS)
            val noService = api.copy(fields = api.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) })
            assertEquals("BlockApi no longer keeps PineDrama's BlockService in a static field",
                blockContractProblem { if (it == BLOCK_API_CLASS) noService else classes[it] })
            val pager = classes.getValue(BLOCK_PAGER_CLASS)
            assertEquals("VerticalViewPager no longer declares setCurrentItem(I)V",
                blockPagerProblem(pager.copy(methods = pager.methods.filter { it.name != "setCurrentItem" })))
        }
    }

    private fun ClassDef.copy(
        fields: Iterable<com.android.tools.smali.dexlib2.iface.Field> = this.fields,
        methods: Iterable<com.android.tools.smali.dexlib2.iface.Method> = this.methods,
    ): ClassDef = ImmutableClassDef(type, accessFlags, superclass, interfaces, sourceFile, annotations, fields, methods)

    private fun classesOf(apk: File): Map<String, ClassDef> {
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        val byType = HashMap<String, ClassDef>()
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) byType.putIfAbsent(classDef.type, classDef)
        }
        return byType
    }
}
