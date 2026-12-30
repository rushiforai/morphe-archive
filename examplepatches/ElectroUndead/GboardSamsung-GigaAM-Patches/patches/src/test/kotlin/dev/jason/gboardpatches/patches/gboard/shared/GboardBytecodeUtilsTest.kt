package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Test

class GboardBytecodeUtilsTest {
    private val sampleBody = """
        :try_start
        const/4 v0, 0x1
        :try_end
        return v0
        .catch Ljava/lang/Throwable; {:try_start .. :try_end} :catch_all
        :catch_all
        const/4 v0, 0x0
        return v0
    """.trimIndent()

    @Test
    fun `retainHelperExceptionMetadata registers try blocks when assembler omitted them`() {
        val method = ImmutableMethod(
            "LTest;",
            "sample",
            emptyList(),
            "Z",
            0x9,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable()

        method.addInstructions(0, sampleBody)
        method.retainHelperExceptionMetadata(sampleBody)

        assertEquals(1, method.implementation!!.tryBlocks.size)
        assertEquals("Ljava/lang/Throwable;", method.implementation!!.tryBlocks.single().exceptionHandlers.single().exceptionType)
    }

    @Test
    fun `retainHelperExceptionMetadata succeeds without duplicating when patcher already supplied tryBlocks`() {
        val method = ImmutableMethod(
            "LTest;",
            "sample",
            emptyList(),
            "Z",
            0x9,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable()

        method.addInstructions(0, sampleBody)
        val code = method.implementation!!
        if (code.tryBlocks.isEmpty()) {
            code.addCatch(
                "Ljava/lang/Throwable;",
                code.newLabelForIndex(0),
                code.newLabelForIndex(1),
                code.newLabelForIndex(2),
            )
        }
        val beforeCount = code.tryBlocks.size

        // Must not throw IllegalStateException on Morphe Patcher 2.10.0-dev.3+
        method.retainHelperExceptionMetadata(sampleBody)

        assertEquals(beforeCount, code.tryBlocks.size)
    }
}
