package me.toidicakhia.patches.tdtu

import app.morphe.patcher.patch.*

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.junit.jupiter.api.Assumptions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class TdtuPatchMetadataAndContractTest {

    private fun Fingerprint.readReturnType(): String? =
        Fingerprint::class.java.getMethod("getReturnType").invoke(this) as String?

    private fun fingerprintMatchesMethod(
        fingerprint: Fingerprint,
        method: Method,
        classDef: ClassDef,
    ): Boolean {
        val expectedReturn = fingerprint.readReturnType()
        if (expectedReturn != null && method.returnType != expectedReturn) {
            return false
        }
        val customPredicate = fingerprint.custom
        if (customPredicate != null && !customPredicate(method, classDef)) {
            return false
        }
        val filters = fingerprint.filters ?: emptyList()
        if (filters.isNotEmpty()) {
            val insns = method.implementation?.instructions?.toList() ?: return false
            var filterIdx = 0
            for (insn in insns) {
                if (filters[filterIdx].matches(method, insn)) {
                    filterIdx++
                    if (filterIdx == filters.size) break
                }
            }
            if (filterIdx != filters.size) return false
        }
        return true
    }

    @Test
    fun `platformPluginSetSystemChromeStyleFingerprintMatchesUniquelyInBaseApk`() {
        val baseApk = resolveOptionalTestApk("tdtu.test.baseApk", "TDTU_TEST_BASE_APK")
        Assumptions.assumeTrue(
            baseApk != null,
            "Skipping real base APK fingerprint test (set -Dtdtu.test.baseApk or TDTU_TEST_BASE_APK to enable).",
        )

        val container = DexFileFactory.loadDexContainer(baseApk!!, null)
        val matches = mutableListOf<Pair<ClassDef, Method>>()
        for (entryName in container.dexEntryNames) {
            val dexFile = container.getEntry(entryName)?.dexFile ?: continue
            for (classDef in dexFile.classes) {
                for (method in classDef.methods) {
                    if (fingerprintMatchesMethod(PlatformPluginSetSystemChromeStyleFingerprint, method, classDef)) {
                        matches.add(classDef to method)
                    }
                }
            }
        }

        assertEquals(
            1,
            matches.size,
            "Expected PlatformPluginSetSystemChromeStyleFingerprint to match uniquely across all DEX files in ${baseApk.name}, found ${matches.size}: " +
                matches.joinToString { "${it.first.type}->${it.second.name}" },
        )

        val (matchedClass, matchedMethod) = matches.single()
        val mutableClass = matchedClass.toMutable()
        val mutableMethod = mutableClass.methods.first { candidate ->
            candidate.name == matchedMethod.name &&
                candidate.returnType == matchedMethod.returnType &&
                candidate.parameterTypes.map { it.toString() } == matchedMethod.parameterTypes.map { it.toString() }
        }

        val returnVoidCountBefore = mutableMethod.instructions.count { it.opcode == Opcode.RETURN_VOID }
        assertTrue(returnVoidCountBefore >= 1, "Expected at least one return-void in matched PlatformPlugin method")

        hookPlatformPluginSystemChromeStyle(mutableMethod)

        val insns = mutableMethod.instructions.toList()
        val injectedHooks = insns.mapIndexedNotNull { idx, insn ->
            if (insn.opcode == Opcode.INVOKE_STATIC_RANGE) {
                val ref = (insn as ReferenceInstruction).reference as? MethodReference
                if (ref?.definingClass == TDTU_WINDOW_HOOK_TYPE && ref.name == "onSystemUiOverlayStyleApplied") {
                    idx to insn
                } else {
                    null
                }
            } else {
                null
            }
        }
        assertEquals(returnVoidCountBefore, injectedHooks.size)
        for ((idx, hookInsn) in injectedHooks) {
            val range = hookInsn as RegisterRangeInstruction
            assertEquals(1, range.registerCount)
            assertEquals(0, range.startRegister, "Expected Activity.getWindow() register v0 in stock v2.0.21")
            val ref = (hookInsn as ReferenceInstruction).reference as MethodReference
            assertEquals(listOf("Landroid/view/Window;"), ref.parameterTypes.map { it.toString() })
            assertEquals("V", ref.returnType)
            assertEquals(Opcode.RETURN_VOID, insns[idx + 1].opcode)
        }
    }

    @Test
    fun `hookPlatformPluginSystemChromeStyle locates windowReg, preserves branch targets, and supports high registers`() {
        val styleParam = listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, "style"))
        val method = buildMutableMethod(
            name = "setSystemChromeSystemUIOverlayStyle",
            parameters = styleParam,
            returnType = "V",
            registerCount = 8,
            smaliBody = """
                invoke-virtual {v2}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object v3
                if-eqz v4, :done
                invoke-virtual {v3, v4}, Landroid/view/Window;->setStatusBarColor(I)V
                invoke-virtual {v3, v4}, Landroid/view/Window;->setNavigationBarColor(I)V
                :done
                return-void
            """.trimIndent(),
        )

        hookPlatformPluginSystemChromeStyle(method)

        val insns = method.instructions.toList()
        val ifEqz = insns[2] as BuilderOffsetInstruction
        val hookIdx = 5
        assertEquals(Opcode.INVOKE_STATIC_RANGE, insns[hookIdx].opcode)
        val range = insns[hookIdx] as RegisterRangeInstruction
        assertEquals(3, range.startRegister)
        assertEquals(1, range.registerCount)
        val ref = (insns[hookIdx] as ReferenceInstruction).reference as MethodReference
        assertEquals(TDTU_WINDOW_HOOK_TYPE, ref.definingClass)
        assertEquals("onSystemUiOverlayStyleApplied", ref.name)
        assertEquals(listOf("Landroid/view/Window;"), ref.parameterTypes.map { it.toString() })
        assertEquals("V", ref.returnType)
        assertEquals(Opcode.RETURN_VOID, insns[hookIdx + 1].opcode)
        assertEquals(hookIdx, ifEqz.target.location.index, "Branch targeting return-void must land on injected hook")

        // High windowReg (v16) encoded cleanly via invoke-static/range
        val highRegMethod = buildMutableMethod(
            name = "setSystemChromeSystemUIOverlayStyle",
            parameters = styleParam,
            returnType = "V",
            registerCount = 20,
            smaliBody = """
                invoke-virtual {v1}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object v16
                invoke-virtual/range {v16 .. v17}, Landroid/view/Window;->setStatusBarColor(I)V
                invoke-virtual/range {v16 .. v17}, Landroid/view/Window;->setNavigationBarColor(I)V
                return-void
            """.trimIndent(),
        )
        hookPlatformPluginSystemChromeStyle(highRegMethod)
        val highInsns = highRegMethod.instructions.toList()
        val highHook = highInsns[4] as RegisterRangeInstruction
        assertEquals(Opcode.INVOKE_STATIC_RANGE, highHook.opcode)
        assertEquals(16, highHook.startRegister)
        assertEquals(1, highHook.registerCount)
        assertEquals(Opcode.RETURN_VOID, highInsns[5].opcode)
    }

    @Test
    fun `hookPlatformPluginSystemChromeStyle rejects clobbered windowReg, receiver mismatch, early return, and static methods`() {
        val styleParam = listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, "style"))

        // Clobbered windowReg via single-register write
        val clobberedMethod = buildMutableMethod(
            parameters = styleParam,
            registerCount = 6,
            smaliBody = """
                invoke-virtual {v1}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object v2
                invoke-virtual {v2, v3}, Landroid/view/Window;->setStatusBarColor(I)V
                const/4 v2, 0x0
                return-void
            """.trimIndent(),
        )
        assertFailsWith<PatchException> { hookPlatformPluginSystemChromeStyle(clobberedMethod) }

        // Clobbered windowReg via wide-register write to (windowReg - 1)
        val wideClobberedMethod = buildMutableMethod(
            parameters = styleParam,
            registerCount = 6,
            smaliBody = """
                invoke-virtual {v0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object v2
                invoke-virtual {v2, v3}, Landroid/view/Window;->setStatusBarColor(I)V
                const-wide/16 v1, 0x0
                return-void
            """.trimIndent(),
        )
        assertFailsWith<PatchException> { hookPlatformPluginSystemChromeStyle(wideClobberedMethod) }

        // setStatusBarColor invoked on a different register than windowReg
        val wrongReceiverMethod = buildMutableMethod(
            parameters = styleParam,
            registerCount = 6,
            smaliBody = """
                invoke-virtual {v0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object v1
                invoke-virtual {v2, v3}, Landroid/view/Window;->setStatusBarColor(I)V
                return-void
            """.trimIndent(),
        )
        assertFailsWith<PatchException> { hookPlatformPluginSystemChromeStyle(wrongReceiverMethod) }

        // Early return-void before Activity.getWindow() would leave windowReg uninitialized
        val earlyReturnMethod = buildMutableMethod(
            parameters = styleParam,
            registerCount = 6,
            smaliBody = """
                if-eqz v0, :cont
                return-void
                :cont
                invoke-virtual {v0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object v1
                invoke-virtual {v1, v2}, Landroid/view/Window;->setStatusBarColor(I)V
                return-void
            """.trimIndent(),
        )
        assertFailsWith<PatchException> { hookPlatformPluginSystemChromeStyle(earlyReturnMethod) }

        // Branch before Activity.getWindow() jumping past getWindow() to trailing return-void leaves windowReg uninitialized
        val bypassGetWindowMethod = buildMutableMethod(
            parameters = styleParam,
            registerCount = 6,
            smaliBody = """
                if-eqz v0, :done
                invoke-virtual {v0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object v1
                invoke-virtual {v1, v2}, Landroid/view/Window;->setStatusBarColor(I)V
                :done
                return-void
            """.trimIndent(),
        )
        assertFailsWith<PatchException> { hookPlatformPluginSystemChromeStyle(bypassGetWindowMethod) }

        // Static method rejected
        val staticMethod = buildMutableMethod(
            parameters = styleParam,
            accessFlags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            registerCount = 6,
            smaliBody = """
                invoke-virtual {v0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object v1
                invoke-virtual {v1, v2}, Landroid/view/Window;->setStatusBarColor(I)V
                return-void
            """.trimIndent(),
        )
        assertFailsWith<PatchException> { hookPlatformPluginSystemChromeStyle(staticMethod) }
    }

    @Test
    fun `tdtuWindowHookPatch declares valid metadata and PlatformPlugin fingerprint avoids obfuscated names`() {
        assertNotNull(tdtuWindowHookPatch.description)
        assertTrue(tdtuRuntimeConfigPatch in tdtuWindowHookPatch.dependencies)
        assertEquals("V", PlatformPluginSetSystemChromeStyleFingerprint.readReturnType())
        assertEquals(3, PlatformPluginSetSystemChromeStyleFingerprint.filters?.size)
        assertNotNull(PlatformPluginSetSystemChromeStyleFingerprint.custom)
    }
}
