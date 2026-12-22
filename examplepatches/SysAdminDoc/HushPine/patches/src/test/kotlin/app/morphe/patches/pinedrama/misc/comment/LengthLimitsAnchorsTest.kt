/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.misc.comment

import app.morphe.Fixtures
import app.morphe.patcher.Fingerprint
import app.morphe.takes
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What Lift text length limits rests on, held to each declared PineDrama build: the comment
 * keyboard's limit getter, the length filter each repost note box builds, and the bio editor's
 * four comparisons with its limit. Each fingerprint is the patch's own and must take exactly one
 * method, since the patcher takes the first it meets. TikTok's LIVE repost note box and its post
 * editor hashtag cap aren't in PineDrama 48.2.3, so neither is checked here.
 */
class LengthLimitsAnchorsTest {
    @Test
    fun `every anchor is taken once, with the sites its hooks need`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val classes = classesOf(apk)

            val getter = only(version, CommentInputLimitFingerprint, classes)
            assertTrue("$version: the comment box's limit getter returns its int",
                getter.implementation!!.instructions.any { it.opcode == Opcode.RETURN })

            val isInputFilter = { type: String ->
                classes[type]?.interfaces?.contains("Landroid/text/InputFilter;") == true
            }
            for ((type, fingerprint) in REPOST_NOTE_INPUTS.zip(repostNoteInputFingerprints)) {
                val created = only(version, fingerprint, classes, "$type onViewCreated")
                val code = created.implementation!!.instructions.toList()
                val sites = code.lengthFilterConstructions(isInputFilter)
                assertTrue("$version: ${created.definingClass} builds a length filter", sites.isNotEmpty())
                for (site in sites) {
                    assertNotNull("$version: the filter's max is in a register", code[site].lengthFilterMaxRegister())
                }
            }

            val bioSites = BIO_EDITOR_CLASSES.sumOf { type ->
                val editor = classes[type]
                assertNotNull("$version: the bio editor class $type is in the app", editor)
                editor!!.methods.sumOf { method ->
                    method.implementation?.instructions?.toList()?.bioLimitConstants()?.size ?: 0
                }
            }
            assertEquals("$version: the bio editor compares with $BIO_LIMIT at four places", 4, bioSites)
        }
    }

    private fun only(
        version: String,
        fingerprint: Fingerprint,
        classes: Map<String, ClassDef>,
        label: String = fingerprint.javaClass.simpleName,
    ): Method {
        val taken = classes.values.flatMap { classDef -> classDef.methods.filter { fingerprint.takes(it, classDef) } }
        assertEquals("$version: $label takes ${taken.map { "${it.definingClass}->${it.name}" }}", 1, taken.size)
        return taken.single()
    }

    private fun classesOf(apk: File): Map<String, ClassDef> {
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        val byType = HashMap<String, ClassDef>()
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) byType.putIfAbsent(classDef.type, classDef)
        }
        return byType
    }
}
