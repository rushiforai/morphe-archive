/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.misc.navigation

import app.morphe.Fixtures
import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.Reference
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * Open on Home's hook on the real default landing tab of every declared build. 48.0.3 filled the
 * default's lazy holder inside a `synchronized` block, and the v0.4.0 release verifier caught the
 * old hook, which added a call before every return, failing ART's lock verification there (one
 * return sat inside the block's catch-all range). 48.3.3's default has no lock, but the wrap is the
 * same either way: the getter PineDrama calls holds no lock code and no try block, and the copy it
 * asks is PineDrama's own body, instruction for instruction, try blocks included.
 */
class OpenOnHomeWrapFixturesTest {
    @get:Rule val temporary = TemporaryFolder()

    private fun Method.body(): List<String> = implementation!!.instructions.map { instruction ->
        val reference = instruction.getReference<Reference>()
        "${instruction.opcode}${reference?.let { " $it" } ?: ""}"
    }

    @Test
    fun `the getter wraps PineDrama's untouched default on every declared build`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            var checked = false
            val probe = patch(name = "open on home wrap probe") {
                execute {
                    val readerClass = LandingTabOldUserFingerprint.classDef
                    val tabType = readerClass.staticReturnTypes()
                        .single { type -> classDefByOrNull(type)?.isLandingTabEnum() == true }
                    val clean = readerClass.methods.single { it.isLandingTabDefault(tabType) }
                    val cleanBody = clean.body()
                    val cleanRegisters = clean.implementation!!.registerCount
                    val cleanTries = clean.implementation!!.tryBlocks.size

                    val wrapped = wrapLandingTabDefault()
                    val owner = mutableClassDefBy(readerClass)
                    val named = owner.methods.filter { it.name == clean.name && it.parameterTypes.isEmpty() && it.returnType == tabType }
                    assertEquals("$version: one getter named ${clean.name}", 1, named.size)
                    assertTrue("$version: the getter in the class is the wrapper", named.single() === wrapped.getter)
                    assertTrue("$version: the copy is in the class", owner.methods.any { it === wrapped.kept })

                    val getter = wrapped.getter
                    assertEquals("$version: the getter keeps its access", clean.accessFlags, getter.accessFlags)
                    assertEquals("$version: the getter has no try block", 0, getter.implementation!!.tryBlocks.size)
                    val getterOps = getter.implementation!!.instructions.map { it.opcode }
                    assertEquals(
                        "$version: the getter's body",
                        listOf(
                            Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_STATIC,
                            Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST, Opcode.RETURN_OBJECT,
                        ),
                        getterOps,
                    )
                    val calls = getter.implementation!!.instructions.mapNotNull { it.getReference<MethodReference>() }
                    assertEquals("$version: the getter asks the copy first", wrapped.kept.name, calls[0].name)
                    assertEquals("$version: the copy is on the same class", readerClass.type, calls[0].definingClass)
                    assertEquals("$version: then the extension", "landingTab", calls[1].name)

                    val kept = wrapped.kept
                    assertEquals("$version: the copy's name", clean.name + KEPT_DEFAULT_SUFFIX, kept.name)
                    assertTrue("$version: the copy is private", AccessFlags.PRIVATE.isSet(kept.accessFlags))
                    assertTrue("$version: the copy is static", AccessFlags.STATIC.isSet(kept.accessFlags))
                    assertTrue("$version: the copy isn't public", !AccessFlags.PUBLIC.isSet(kept.accessFlags))
                    assertEquals("$version: the copy is PineDrama's code", cleanBody, kept.body())
                    assertEquals("$version: the copy's registers", cleanRegisters, kept.implementation!!.registerCount)
                    assertEquals("$version: the copy's try blocks", cleanTries, kept.implementation!!.tryBlocks.size)
                    assertTrue(
                        "$version: nothing calls the extension inside the copy",
                        kept.implementation!!.instructions.none {
                            it.getReference<MethodReference>()?.name == "landingTab"
                        },
                    )
                    checked = true
                }
            }
            LandingTabOldUserFingerprint.clearMatch()
            Patcher(PatcherConfig(apk, temporary.newFolder())).use { patcher ->
                patcher += setOf(probe)
                runBlocking { patcher().collect { result -> result.exception?.let { throw it } } }
            }
            LandingTabOldUserFingerprint.clearMatch()
            assertTrue("$version: the probe ran", checked)
        }
    }
}
