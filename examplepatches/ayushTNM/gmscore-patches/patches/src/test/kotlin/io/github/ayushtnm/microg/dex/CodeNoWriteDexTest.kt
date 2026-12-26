package io.github.ayushtnm.microg.dex

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import io.github.ayushtnm.microg.core.MANIFEST
import io.github.ayushtnm.microg.core.StandardInput
import io.github.ayushtnm.microg.core.readDocument
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import io.github.ayushtnm.microg.dex.CodeSites as Release

/**
 * A failed precondition leaves the patcher's classes untouched: inside one patcher run, the stage entry point
 * rejects changed views of the input, and afterwards no class it would edit has been made mutable.
 */
class CodeNoWriteDexTest {
    @Test
    fun failedPreconditionsWriteNothing() {
        val outcome =
            StandardInput.inPatch {
                val view = observeCode()
                val nop = { type: String, member: String, index: Int ->
                    view.edit(type, member) { it.replaceInstruction(index, BuilderInstruction10x(Opcode.NOP)) }
                }
                val shifted = { type: String, member: String, index: Int ->
                    view.edit(type, member) { it.addInstruction(index, BuilderInstruction10x(Opcode.NOP)) }
                }
                val split = Release.SITES.single { it.kind == "split" }
                val cases =
                    listOf(
                        view.with(Release.HISTORY),
                        nop(Release.CLIENT, Release.CLIENT_MEMBER, 44),
                        nop(Release.SHARING, Release.SHARING_MEMBER, 36),
                        nop(Release.LOGIN, Release.A7, 6),
                        nop(Release.PAYMENT, Release.W, 38),
                        nop(Release.LOOKUP, Release.GCM_K1, 33),
                        shifted(Release.SERVICE, Release.GCM_S1, 276),
                        shifted(split.type, split.member, 141),
                        nop(Release.BROKER, Release.GET_SERVICE, 11),
                    )
                val messages =
                    cases.map { changed ->
                        try {
                            isolateCode(changed)
                            "no failure"
                        } catch (exception: PatchException) {
                            exception.message!!
                        }
                    }
                assertEquals("com.google.android.gms", readDocument(MANIFEST).documentElement.getAttribute("package"))
                val mutable = (CodeLedgerDexTest.EDITED + Release.LOGIN).filter { classDefBy(it) is MutableClass }

                // Control: the observation used here can see a class made mutable.
                val control = "Lorg/microg/gms/common/Constants;"
                val before = classDefBy(control) is MutableClass
                mutableClassDefBy(control)
                Triple(messages, mutable, before to (classDefBy(control) is MutableClass))
            }
        val (messages, mutable, control) = outcome
        assertEquals(
            listOf(
                "MG1 stage=dex reason=site-count expected=1 observed=0",
                "MG1 stage=dex reason=site-count expected=1 observed=0",
                "MG1 stage=dex reason=site-count expected=1 observed=0",
                "MG1 stage=dex reason=site-count expected=1 observed=0",
                "MG1 stage=dex reason=site-count expected=1 observed=0",
                "MG1 stage=dex reason=site-count expected=1 observed=0",
                "MG1 stage=dex reason=site-value expected=1 observed=0",
                "MG1 stage=dex reason=site-value expected=1 observed=0",
                "MG1 stage=dex reason=site-value expected=1 observed=0",
            ),
            messages,
        )
        assertTrue(mutable.toString(), mutable.isEmpty())
        assertFalse(control.first)
        assertTrue(control.second)
    }
}
