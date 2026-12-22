package me.toidicakhia.patches.tdtu

import app.morphe.patcher.patch.*

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import me.toidicakhia.patches.shared.Constants.TDTU_COMPATIBILITY
import me.toidicakhia.patches.tdtu.ui.hookExtraEntryOnNewIntent
import me.toidicakhia.patches.tdtu.ui.hookExtraEntryOnPostResume
import me.toidicakhia.patches.tdtu.ui.hookM3eOnActivityResult
import me.toidicakhia.patches.tdtu.ui.hookM3eOnNewIntent
import me.toidicakhia.patches.tdtu.ui.hookM3eOnPostResume
import me.toidicakhia.patches.tdtu.ui.hookM3eOnRequestPermissionsResult
import me.toidicakhia.patches.tdtu.ui.tdtuMaterial3ExpressivePatch
import org.junit.jupiter.api.Assumptions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class TdtuMaterial3ExpressivePatchTest {

    private fun buildMainActivityClass(
        superclass: String? = "Lp5/m;",
        existingMethods: List<ImmutableMethod> = emptyList(),
    ): MutableClass = ImmutableClassDef(
        TDTU_MAIN_ACTIVITY_TYPE,
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        superclass,
        emptyList(),
        null,
        emptySet(),
        emptyList(),
        existingMethods,
    ).toMutable()

    @Test
    fun `patch declares exact metadata, options, defaults, compatibility, and dependencies`() {
        assertEquals("Material 3 Expressive UI", tdtuMaterial3ExpressivePatch.name)
        assertTrue(tdtuMaterial3ExpressivePatch.default)
        assertNotNull(tdtuMaterial3ExpressivePatch.description)
        assertTrue(tdtuMaterial3ExpressivePatch.compatibility?.contains(TDTU_COMPATIBILITY) == true)

        assertTrue(tdtuRuntimeConfigPatch in tdtuMaterial3ExpressivePatch.dependencies)
        assertTrue(tdtuWindowHookPatch in tdtuMaterial3ExpressivePatch.dependencies)
        assertTrue(tdtuPrefsHookPatch in tdtuMaterial3ExpressivePatch.dependencies)
        assertTrue(tdtuPrefsSetStringHookPatch in tdtuMaterial3ExpressivePatch.dependencies)

        assertEquals(1 shl 16, TDTU_BIT_M3E_UI)

        @Suppress("UNCHECKED_CAST")
        val colorScheme = tdtuMaterial3ExpressivePatch.options["colorScheme"] as Option<String>
        assertEquals("tdtu_expressive", colorScheme.default)
        assertEquals(
            setOf("dynamic", "tdtu_expressive", "botanical_sage", "sunset_iris"),
            colorScheme.values?.values?.toSet(),
        )

        @Suppress("UNCHECKED_CAST")
        val themeMode = tdtuMaterial3ExpressivePatch.options["themeMode"] as Option<String>
        assertEquals("follow_system", themeMode.default)
        assertEquals(
            setOf("follow_system", "dark", "light"),
            themeMode.values?.values?.toSet(),
        )

        @Suppress("UNCHECKED_CAST")
        val expressiveMotion = tdtuMaterial3ExpressivePatch.options["expressiveMotion"] as Option<Boolean>
        assertEquals(true, expressiveMotion.default)

        @Suppress("UNCHECKED_CAST")
        val startInExpressiveUi = tdtuMaterial3ExpressivePatch.options["startInExpressiveUi"] as Option<Boolean>
        assertEquals(true, startInExpressiveUi.default)

        @Suppress("UNCHECKED_CAST")
        val refreshIntervalMinutes = tdtuMaterial3ExpressivePatch.options["refreshIntervalMinutes"] as Option<String>
        assertEquals("60", refreshIntervalMinutes.default)
        assertEquals(
            linkedMapOf(
                "15 minutes" to "15",
                "30 minutes" to "30",
                "1 hour (Default)" to "60",
                "3 hours" to "180",
                "6 hours" to "360",
                "24 hours" to "1440",
                "Manual only" to "0",
            ),
            refreshIntervalMinutes.values,
        )
    }

    @Test
    fun `addM3eOnBackPressedOverride creates valid override calling host and falling back to super`() {
        val mainActivity = buildMainActivityClass(superclass = "Lp5/m;")
        addM3eOnBackPressedOverride(mainActivity)

        val method = mainActivity.methods.single { it.name == "onBackPressed" }
        assertEquals(AccessFlags.PUBLIC.value, method.accessFlags)
        assertTrue(method.parameterTypes.isEmpty())
        assertEquals("V", method.returnType)
        assertEquals(2, method.implementation?.registerCount)

        val insns = method.instructions.toList()
        assertEquals(6, insns.size)

        val hostCall = insns[0] as RegisterRangeInstruction
        assertEquals(Opcode.INVOKE_STATIC_RANGE, hostCall.opcode)
        assertEquals(1, hostCall.startRegister, "p0 must map to v1 when registerCount=2")
        assertEquals(1, hostCall.registerCount)
        val hostRef = (insns[0] as ReferenceInstruction).reference as MethodReference
        assertEquals(TDTU_M3E_HOST_TYPE, hostRef.definingClass)
        assertEquals("handleBackPressed", hostRef.name)
        assertEquals(listOf("Landroid/app/Activity;"), hostRef.parameterTypes.map { it.toString() })
        assertEquals("Z", hostRef.returnType)

        assertEquals(Opcode.MOVE_RESULT, insns[1].opcode)
        val branch = insns[2] as BuilderOffsetInstruction
        assertEquals(Opcode.IF_EQZ, branch.opcode)
        assertEquals(4, branch.target.location.index, "if-eqz must jump to invoke-super when host returns false")
        assertEquals(Opcode.RETURN_VOID, insns[3].opcode)

        val superCall = insns[4] as RegisterRangeInstruction
        assertEquals(Opcode.INVOKE_SUPER_RANGE, superCall.opcode)
        assertEquals(1, superCall.startRegister)
        assertEquals(1, superCall.registerCount)
        val superRef = (insns[4] as ReferenceInstruction).reference as MethodReference
        assertEquals("Lp5/m;", superRef.definingClass)
        assertEquals("onBackPressed", superRef.name)
        assertTrue(superRef.parameterTypes.isEmpty())
        assertEquals("V", superRef.returnType)
        assertEquals(Opcode.RETURN_VOID, insns[5].opcode)

        // Calling again replaces existing override idempotently without duplicating.
        val existingImpl = MutableMethodImplementation(4).apply {
            addInstruction(0, BuilderInstruction10x(Opcode.RETURN_VOID))
        }
        val existing = ImmutableMethod(
            TDTU_MAIN_ACTIVITY_TYPE,
            "onBackPressed",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            existingImpl,
        )
        val withExisting = buildMainActivityClass(superclass = "Lp5/m;", existingMethods = listOf(existing))
        addM3eOnBackPressedOverride(withExisting)
        addM3eOnBackPressedOverride(withExisting)
        assertEquals(1, withExisting.methods.count { it.name == "onBackPressed" })

        // Missing superclass throws PatchException.
        val noSuper = buildMainActivityClass(superclass = null)
        assertFailsWith<PatchException> {
            addM3eOnBackPressedOverride(noSuper)
        }

        // java.lang.Object superclass throws PatchException.
        val objectSuper = buildMainActivityClass(superclass = "Ljava/lang/Object;")
        assertFailsWith<PatchException> {
            addM3eOnBackPressedOverride(objectSuper)
        }
    }

    @Test
    fun `hookM3eOnPostResume composes cleanly with settings menu hook across low and high registers`() {
        for (regCount in listOf(4, 20)) {
            val method = buildMutableMethod(
                definingClass = "Lio/flutter/embedding/android/FlutterFragmentActivity;",
                name = "onPostResume",
                parameters = emptyList(),
                returnType = "V",
                registerCount = regCount, // p0 = regCount - 1
                smaliBody = """
                    invoke-super/range {p0 .. p0}, Landroidx/fragment/app/FragmentActivity;->onPostResume()V
                    if-eqz v0, :done
                    nop
                    :done
                    return-void
                """.trimIndent(),
            )

            hookExtraEntryOnPostResume(method)
            hookM3eOnPostResume(method)

            val insns = method.instructions.toList()
            val ifEqz = insns[1] as BuilderOffsetInstruction
            assertEquals(3, ifEqz.target.location.index, "Branch targeting return-void must land on first injected hook")

            val extraHookRef = (insns[3] as ReferenceInstruction).reference as MethodReference
            assertEquals(TDTU_EXTRA_ENTRY_TYPE, extraHookRef.definingClass)
            assertEquals("install", extraHookRef.name)

            val m3eHook = insns[4] as RegisterRangeInstruction
            assertEquals(Opcode.INVOKE_STATIC_RANGE, m3eHook.opcode)
            assertEquals(regCount - 1, m3eHook.startRegister)
            assertEquals(1, m3eHook.registerCount)
            val m3eHookRef = (insns[4] as ReferenceInstruction).reference as MethodReference
            assertEquals(TDTU_M3E_HOST_TYPE, m3eHookRef.definingClass)
            assertEquals("attachOrSync", m3eHookRef.name)
            assertEquals(listOf("Landroid/app/Activity;"), m3eHookRef.parameterTypes.map { it.toString() })
            assertEquals("V", m3eHookRef.returnType)

            assertEquals(Opcode.RETURN_VOID, insns[5].opcode)
        }

        val staticMethod = buildMutableMethod(
            definingClass = "Lio/flutter/embedding/android/FlutterFragmentActivity;",
            name = "onPostResume",
            parameters = emptyList(),
            returnType = "V",
            accessFlags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            registerCount = 2,
            smaliBody = "return-void",
        )
        assertFailsWith<PatchException> { hookM3eOnPostResume(staticMethod) }
    }

    @Test
    fun `hookM3eOnNewIntent composes cleanly with settings menu hook across low and high registers`() {
        val intentParams = listOf(ImmutableMethodParameter("Landroid/content/Intent;", null, "intent"))

        for (regCount in listOf(6, 20)) {
            val method = buildMutableMethod(
                definingClass = "Lio/flutter/embedding/android/FlutterFragmentActivity;",
                name = "onNewIntent",
                parameters = intentParams,
                returnType = "V",
                registerCount = regCount,
                smaliBody = """
                    invoke-super/range {p0 .. p1}, Landroidx/fragment/app/FragmentActivity;->onNewIntent(Landroid/content/Intent;)V
                    if-eqz v0, :done
                    nop
                    :done
                    return-void
                """.trimIndent(),
            )

            hookExtraEntryOnNewIntent(method)
            hookM3eOnNewIntent(method)

            val insns = method.instructions.toList()
            val ifEqz = insns[1] as BuilderOffsetInstruction
            assertEquals(3, ifEqz.target.location.index)

            val extraRef = (insns[3] as ReferenceInstruction).reference as MethodReference
            assertEquals(TDTU_EXTRA_ENTRY_TYPE, extraRef.definingClass)
            assertEquals("handleIntent", extraRef.name)

            val m3eHook = insns[4] as RegisterRangeInstruction
            assertEquals(Opcode.INVOKE_STATIC_RANGE, m3eHook.opcode)
            assertEquals(regCount - 2, m3eHook.startRegister)
            assertEquals(2, m3eHook.registerCount)
            val m3eRef = (insns[4] as ReferenceInstruction).reference as MethodReference
            assertEquals(TDTU_M3E_HOST_TYPE, m3eRef.definingClass)
            assertEquals("onNewIntent", m3eRef.name)
            assertEquals(
                listOf("Landroid/app/Activity;", "Landroid/content/Intent;"),
                m3eRef.parameterTypes.map { it.toString() },
            )
            assertEquals("V", m3eRef.returnType)
            assertEquals(Opcode.RETURN_VOID, insns[5].opcode)
        }

        val wrongParam = buildMutableMethod(
            definingClass = "Lio/flutter/embedding/android/FlutterFragmentActivity;",
            name = "onNewIntent",
            parameters = listOf(ImmutableMethodParameter("Ljava/lang/String;", null, "bad")),
            returnType = "V",
            registerCount = 4,
            smaliBody = "return-void",
        )
        assertFailsWith<PatchException> { hookM3eOnNewIntent(wrongParam) }
    }

    @Test
    fun `hookM3eOnActivityResult hooks across low and high registers and rejects invalid signatures`() {
        val params = listOf(
            ImmutableMethodParameter("I", null, "requestCode"),
            ImmutableMethodParameter("I", null, "resultCode"),
            ImmutableMethodParameter("Landroid/content/Intent;", null, "data"),
        )

        for (regCount in listOf(6, 24)) {
            val method = buildMutableMethod(
                definingClass = "Lio/flutter/embedding/android/FlutterFragmentActivity;",
                name = "onActivityResult",
                parameters = params,
                returnType = "V",
                registerCount = regCount,
                smaliBody = """
                    invoke-super/range {p0 .. p3}, Landroidx/fragment/app/FragmentActivity;->onActivityResult(IILandroid/content/Intent;)V
                    if-eqz v0, :done
                    nop
                    :done
                    return-void
                """.trimIndent(),
            )

            hookM3eOnActivityResult(method)

            val insns = method.instructions.toList()
            val ifEqz = insns[1] as BuilderOffsetInstruction
            assertEquals(3, ifEqz.target.location.index, "Branch targeting return-void must land on injected hook")

            val hookInsn = insns[3] as RegisterRangeInstruction
            assertEquals(Opcode.INVOKE_STATIC_RANGE, hookInsn.opcode)
            assertEquals(regCount - 4, hookInsn.startRegister)
            assertEquals(4, hookInsn.registerCount)
            val hookRef = (insns[3] as ReferenceInstruction).reference as MethodReference
            assertEquals(TDTU_M3E_HOST_TYPE, hookRef.definingClass)
            assertEquals("onActivityResult", hookRef.name)
            assertEquals(
                listOf("Landroid/app/Activity;", "I", "I", "Landroid/content/Intent;"),
                hookRef.parameterTypes.map { it.toString() },
            )
            assertEquals("V", hookRef.returnType)
            assertEquals(Opcode.RETURN_VOID, insns[4].opcode)
        }

        val staticMethod = buildMutableMethod(
            definingClass = "Lio/flutter/embedding/android/FlutterFragmentActivity;",
            name = "onActivityResult",
            parameters = params,
            returnType = "V",
            accessFlags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            registerCount = 6,
            smaliBody = "return-void",
        )
        assertFailsWith<PatchException> { hookM3eOnActivityResult(staticMethod) }

        val wrongParam = buildMutableMethod(
            definingClass = "Lio/flutter/embedding/android/FlutterFragmentActivity;",
            name = "onActivityResult",
            parameters = listOf(ImmutableMethodParameter("I", null, "requestCode")),
            returnType = "V",
            registerCount = 4,
            smaliBody = "return-void",
        )
        assertFailsWith<PatchException> { hookM3eOnActivityResult(wrongParam) }

        val wrongReturn = buildMutableMethod(
            definingClass = "Lio/flutter/embedding/android/FlutterFragmentActivity;",
            name = "onActivityResult",
            parameters = params,
            returnType = "Z",
            registerCount = 6,
            smaliBody = """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
        assertFailsWith<PatchException> { hookM3eOnActivityResult(wrongReturn) }
    }

    @Test
    fun `hookM3eOnRequestPermissionsResult hooks across low and high registers and rejects invalid signatures`() {
        val params = listOf(
            ImmutableMethodParameter("I", null, "requestCode"),
            ImmutableMethodParameter("[Ljava/lang/String;", null, "permissions"),
            ImmutableMethodParameter("[I", null, "grantResults"),
        )

        for (regCount in listOf(6, 24)) {
            val method = buildMutableMethod(
                definingClass = "Lio/flutter/embedding/android/FlutterFragmentActivity;",
                name = "onRequestPermissionsResult",
                parameters = params,
                returnType = "V",
                registerCount = regCount,
                smaliBody = """
                    invoke-super/range {p0 .. p3}, Landroidx/fragment/app/FragmentActivity;->onRequestPermissionsResult(I[Ljava/lang/String;[I)V
                    if-eqz v0, :done
                    nop
                    :done
                    return-void
                """.trimIndent(),
            )

            hookM3eOnRequestPermissionsResult(method)

            val insns = method.instructions.toList()
            val ifEqz = insns[1] as BuilderOffsetInstruction
            assertEquals(3, ifEqz.target.location.index, "Branch targeting return-void must land on injected hook")

            val hookInsn = insns[3] as RegisterRangeInstruction
            assertEquals(Opcode.INVOKE_STATIC_RANGE, hookInsn.opcode)
            assertEquals(regCount - 4, hookInsn.startRegister)
            assertEquals(4, hookInsn.registerCount)
            val hookRef = (insns[3] as ReferenceInstruction).reference as MethodReference
            assertEquals(TDTU_M3E_HOST_TYPE, hookRef.definingClass)
            assertEquals("onRequestPermissionsResult", hookRef.name)
            assertEquals(
                listOf("Landroid/app/Activity;", "I", "[Ljava/lang/String;", "[I"),
                hookRef.parameterTypes.map { it.toString() },
            )
            assertEquals("V", hookRef.returnType)
            assertEquals(Opcode.RETURN_VOID, insns[4].opcode)
        }

        val staticMethod = buildMutableMethod(
            definingClass = "Lio/flutter/embedding/android/FlutterFragmentActivity;",
            name = "onRequestPermissionsResult",
            parameters = params,
            returnType = "V",
            accessFlags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            registerCount = 6,
            smaliBody = "return-void",
        )
        assertFailsWith<PatchException> { hookM3eOnRequestPermissionsResult(staticMethod) }

        val wrongParam = buildMutableMethod(
            definingClass = "Lio/flutter/embedding/android/FlutterFragmentActivity;",
            name = "onRequestPermissionsResult",
            parameters = listOf(
                ImmutableMethodParameter("I", null, "requestCode"),
                ImmutableMethodParameter("[Ljava/lang/String;", null, "permissions"),
            ),
            returnType = "V",
            registerCount = 4,
            smaliBody = "return-void",
        )
        assertFailsWith<PatchException> { hookM3eOnRequestPermissionsResult(wrongParam) }

        val wrongReturn = buildMutableMethod(
            definingClass = "Lio/flutter/embedding/android/FlutterFragmentActivity;",
            name = "onRequestPermissionsResult",
            parameters = params,
            returnType = "Z",
            registerCount = 6,
            smaliBody = """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
        assertFailsWith<PatchException> { hookM3eOnRequestPermissionsResult(wrongReturn) }
    }

    @Test
    fun `baseApkSupportsM3eActivityLifecycleHooksAndMainActivityBackOverride`() {
        val baseApk = resolveOptionalTestApk("tdtu.test.baseApk", "TDTU_TEST_BASE_APK")
        Assumptions.assumeTrue(
            baseApk != null,
            "Skipping real base APK M3E compatibility test (set -Dtdtu.test.baseApk or TDTU_TEST_BASE_APK to enable).",
        )

        val container = DexFileFactory.loadDexContainer(baseApk!!, null)
        val classesByType = mutableMapOf<String, ClassDef>()
        var flutterActivityMatch: ClassDef? = null

        for (entryName in container.dexEntryNames) {
            val dexFile = container.getEntry(entryName)?.dexFile ?: continue
            for (classDef in dexFile.classes) {
                classesByType[classDef.type] = classDef
                val matchesOnCreate = classDef.methods.any { method ->
                    method.name == "onCreate" &&
                        method.parameterTypes.map { it.toString() } == listOf("Landroid/os/Bundle;") &&
                        method.returnType == "V" &&
                        method.implementation?.instructions?.any { insn ->
                            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                                "io.flutter.embedding.android.NormalTheme"
                        } == true
                }
                if (matchesOnCreate) {
                    flutterActivityMatch = classDef
                }
            }
        }

        val activityClass = assertNotNull(flutterActivityMatch, "Could not match FlutterFragmentActivity onCreate in base APK")
        val mutableActivity = activityClass.toMutable()
        val onPostResume = findMethodOnClass(mutableActivity, "onPostResume", emptyList(), "V")
        val onNewIntent = findMethodOnClass(mutableActivity, "onNewIntent", listOf("Landroid/content/Intent;"), "V")
        val onActivityResult = findMethodOnClass(
            mutableActivity,
            "onActivityResult",
            listOf("I", "I", "Landroid/content/Intent;"),
            "V",
        )
        val onRequestPermissionsResult = findMethodOnClass(
            mutableActivity,
            "onRequestPermissionsResult",
            listOf("I", "[Ljava/lang/String;", "[I"),
            "V",
        )

        hookExtraEntryOnPostResume(onPostResume)
        hookM3eOnPostResume(onPostResume)
        hookExtraEntryOnNewIntent(onNewIntent)
        hookM3eOnNewIntent(onNewIntent)
        hookM3eOnActivityResult(onActivityResult)
        hookM3eOnRequestPermissionsResult(onRequestPermissionsResult)

        assertTrue(onPostResume.instructions.any {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == TDTU_M3E_HOST_TYPE
        })
        assertTrue(onNewIntent.instructions.any {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == TDTU_M3E_HOST_TYPE
        })
        assertTrue(onActivityResult.instructions.any {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == TDTU_M3E_HOST_TYPE && ref.name == "onActivityResult"
        })
        assertTrue(onRequestPermissionsResult.instructions.any {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == TDTU_M3E_HOST_TYPE && ref.name == "onRequestPermissionsResult"
        })

        val mainActivityDef = assertNotNull(classesByType[TDTU_MAIN_ACTIVITY_TYPE], "Missing MainActivity in base APK")
        val mutableMain = mainActivityDef.toMutable()
        addM3eOnBackPressedOverride(mutableMain)
        assertTrue(mutableMain.methods.any { it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "V" })

        // Verify superclass hierarchy actually declares onBackPressed()V
        var curType = mainActivityDef.superclass
        var foundOnBackPressed = false
        while (curType != null && !foundOnBackPressed) {
            val curDef = classesByType[curType] ?: break
            if (curDef.methods.any { it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "V" }) {
                foundOnBackPressed = true
            }
            curType = curDef.superclass
        }
        assertTrue(foundOnBackPressed, "Expected MainActivity superclass chain to declare onBackPressed()V")
    }
}
