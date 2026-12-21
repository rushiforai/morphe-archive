package me.toidicakhia.patches.azota

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class RemoveAppLeaveWatcherPatchTest {
    @Test
    fun `patch metadata targets Azota Student 9_7_2`() {
        assertEquals("Remove app-leave watcher", removeAppLeaveWatcherPatch.name)
        assertTrue(removeAppLeaveWatcherPatch.default)

        val compat = assertNotNull(removeAppLeaveWatcherPatch.compatibility)
            .single { it.packageName == AzotaConstants.PACKAGE_NAME }
        assertTrue(compat.targets.any { it.version == "9.7.2" })
        assertTrue(azotaSettingsInitPatch in removeAppLeaveWatcherPatch.dependencies)
        assertTrue(azotaPairIpBypassPatch in removeAppLeaveWatcherPatch.dependencies)
        assertTrue(removeAppLeaveWatcherPatch.dependencies.none { it.name == "Patches settings" })
    }

    @Test
    fun `ANTI_WATCHER_JS is single-line ASCII smali safe with headless-safe guard`() {
        assertTrue(ANTI_WATCHER_JS.all { it.code in 0x20..0x7E }, "must be printable single-line ASCII")
        assertFalse(ANTI_WATCHER_JS.contains('"'), "must not contain double quotes")
        assertFalse(ANTI_WATCHER_JS.contains('\\'), "must not contain backslashes")
        assertFalse(ANTI_WATCHER_JS.contains('\n'), "must not contain LF")
        assertFalse(ANTI_WATCHER_JS.contains('\r'), "must not contain CR")

        val guardPrefix =
            "(function(){if(window.__azotaPatches&&!window.__azotaPatches.isWebAntiWatcherEnabled()){"
        assertTrue(ANTI_WATCHER_JS.startsWith(guardPrefix), "must start with headless-safe guard")
        val disabledBranch = ANTI_WATCHER_JS.substringAfter(guardPrefix).substringBefore("return;}")
        assertTrue(
            disabledBranch.contains("window.flutter_inappwebview.callHandler('onWindowBlur')"),
            "disabled branch must restore stock onWindowBlur handler"
        )
        assertTrue(
            ANTI_WATCHER_JS.indexOf(guardPrefix) < ANTI_WATCHER_JS.indexOf("window.__aztNoLeaveWatch"),
            "guard must run before installing anti-watcher shim"
        )
        val activeBranch = ANTI_WATCHER_JS.substringAfter("return;}")
        assertFalse(activeBranch.contains("onWindowBlur"), "active branch must not forward onWindowBlur")
    }

    @Test
    fun `ANTI_WATCHER_JS locks visibility and event handlers on document and window`() {
        val evHandlers = listOf(
            "onvisibilitychange",
            "onwebkitvisibilitychange",
            "onblur",
            "onfocusout",
            "onpagehide",
            "onfreeze"
        )
        for (prop in listOf("hidden", "visibilityState", "webkitHidden", "webkitVisibilityState", "hasFocus")) {
            assertTrue(ANTI_WATCHER_JS.contains("dp,'$prop'") || ANTI_WATCHER_JS.contains("dp.$prop="), "missing $prop on Document.prototype")
            assertTrue(ANTI_WATCHER_JS.contains("document,'$prop'") || ANTI_WATCHER_JS.contains("document.$prop="), "missing $prop on document")
        }
        for (handler in evHandlers) {
            assertTrue(ANTI_WATCHER_JS.contains("'$handler'"), "missing handler $handler")
        }
        assertTrue(ANTI_WATCHER_JS.contains("lockNull(dp,evHandlers)"), "must lock evHandlers on Document.prototype")
        assertTrue(ANTI_WATCHER_JS.contains("lockNull(document,evHandlers)"), "must lock evHandlers on document")
        assertTrue(ANTI_WATCHER_JS.contains("lockNull(window,evHandlers)"), "must lock evHandlers on window")
    }

    @Test
    fun `ANTI_WATCHER_JS registers capture stoppers on both document and window`() {
        for (target in listOf("document", "window")) {
            for (event in listOf("visibilitychange", "webkitvisibilitychange", "pagehide", "freeze")) {
                assertTrue(
                    ANTI_WATCHER_JS.contains("origAdd.call($target,'$event',stop,true)"),
                    "missing capture stopper for $event on $target"
                )
            }
            for (event in listOf("blur", "focusout")) {
                assertTrue(
                    ANTI_WATCHER_JS.contains("origAdd.call($target,'$event',stopWinBlur,true)"),
                    "missing guarded capture stopper for $event on $target"
                )
            }
        }
        assertTrue(
            ANTI_WATCHER_JS.contains("if(!e||e.target===window||e.target===document)stop(e)"),
            "blur/focusout stopper must guard target to preserve in-page inputs"
        )
    }

    @Test
    fun `WINDOW_FOCUS_JS is smali-safe with headless-safe guard restoring onWindowFocus when disabled`() {
        assertTrue(WINDOW_FOCUS_JS.all { it.code in 0x20..0x7E }, "must be printable single-line ASCII")
        assertFalse(WINDOW_FOCUS_JS.contains('"'))
        assertFalse(WINDOW_FOCUS_JS.contains('\\'))
        assertFalse(WINDOW_FOCUS_JS.contains('\r'))
        assertFalse(WINDOW_FOCUS_JS.contains('\n'))

        val guardPrefix =
            "(function(){if(window.__azotaPatches&&!window.__azotaPatches.isWebAntiWatcherEnabled()){"
        assertTrue(WINDOW_FOCUS_JS.startsWith(guardPrefix), "must start with headless-safe guard")
        val disabledBranch = WINDOW_FOCUS_JS.substringAfter(guardPrefix).substringBefore("return;}")
        assertTrue(
            disabledBranch.contains("window.flutter_inappwebview.callHandler('onWindowFocus')"),
            "disabled branch must restore stock onWindowFocus handler"
        )
        assertEquals("})();", WINDOW_FOCUS_JS.substringAfter("return;}"), "active branch must be a noop")
    }

    @Test
    fun `exam prefs prefix matches only exam keys and preserves user settings`() {
        assertEquals("flutter.exam_", EXAM_PREFS_PREFIX)

        val examKeys = listOf(
            "flutter.exam_active",
            "flutter.exam_alive_at",
            "flutter.exam_detail",
            "flutter.exam_start_1",
            "flutter.exam_session_1",
            "flutter.exam_log_seq_1"
        )
        for (key in examKeys) {
            assertTrue(key.startsWith(EXAM_PREFS_PREFIX), "expected $key to match $EXAM_PREFS_PREFIX")
        }

        val preservedKeys = listOf(
            "flutter.APP_CURRENT_USER",
            "flutter.DOMAIN_CONFIG_AZT_STUDENT",
            "flutter.LANG_CODE_AZT_STUDENT",
            "flutter.EXPENSE_SPLITTER_DATA"
        )
        for (key in preservedKeys) {
            assertFalse(key.startsWith(EXAM_PREFS_PREFIX), "must preserve non-exam key $key")
        }
    }

    @Test
    fun `EXTRA_EXAM_PREFS_KEYS contains pending and dead test logs`() {
        assertTrue("flutter.pending_test_logs" in EXTRA_EXAM_PREFS_KEYS)
        assertTrue("flutter.dead_test_logs" in EXTRA_EXAM_PREFS_KEYS)
    }

    @Test
    fun `injectIgnoreWindowFocusLoss gates focus suppression with isKeepWebViewVisibleActive`() {
        val method = ImmutableMethod(
            "LTestWebView;",
            "onWindowFocusChanged",
            listOf(ImmutableMethodParameter("Z", null, null)),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            ImmutableMethodImplementation(
                3,
                listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                null,
                null,
            ),
        ).toMutable()

        injectIgnoreWindowFocusLoss(method)

        val insns = method.implementation!!.instructions
        assertEquals(7, insns.size)
        val checkRef = (insns[0] as ReferenceInstruction).reference as MethodReference
        assertEquals("Lme/toidicakhia/extension/azota/AzotaSettings;", checkRef.definingClass)
        assertEquals("isKeepWebViewVisibleActive", checkRef.name)
        assertEquals("()Z", checkRef.parameterTypes.joinToString("", "(", ")") + checkRef.returnType)
        assertEquals(Opcode.MOVE_RESULT, insns[1].opcode)
        assertEquals(Opcode.IF_EQZ, insns[2].opcode)
        assertEquals(Opcode.IF_NEZ, insns[3].opcode)
        assertEquals(Opcode.RETURN_VOID, insns[4].opcode)
        assertEquals(Opcode.NOP, insns[5].opcode)
        assertEquals(Opcode.RETURN_VOID, insns[6].opcode)

        var address = 0
        val addressOf = insns.associateWith { insn ->
            val current = address
            address += insn.codeUnits
            current
        }
        val insnByAddress = addressOf.entries.associate { (insn, addr) -> addr to insn }
        val enabledTarget = insnByAddress[addressOf.getValue(insns[2]) + (insns[2] as OffsetInstruction).codeOffset]
        val focusTarget = insnByAddress[addressOf.getValue(insns[3]) + (insns[3] as OffsetInstruction).codeOffset]
        assertTrue(enabledTarget === insns[5], "disabled branch must jump to nop")
        assertTrue(focusTarget === insns[5], "focus-gained branch must jump to nop")
    }

    @Test
    fun `injectClearExamLogsHelper isolates cleanup in 4-register private static helper without clobbering`() {
        val pluginType = "LTestPrefsPlugin;"
        val prefsType = "Landroid/content/SharedPreferences;"
        val prefsField = ImmutableFieldReference(pluginType, "prefs", prefsType)

        val classDef = ImmutableClassDef(
            pluginType,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            null,
            null,
            null,
            listOf(ImmutableField(pluginType, "prefs", prefsType, AccessFlags.PUBLIC.value, null, null, null)),
            listOf(
                ImmutableMethod(
                    pluginType,
                    "onAttachedToEngine",
                    listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, null)),
                    "V",
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    ImmutableMethodImplementation(
                        3,
                        listOf(
                            // v0 = prefs, v1 = this (p0), v2 = binding (p1)
                            ImmutableInstruction22c(Opcode.IPUT_OBJECT, 0, 1, prefsField),
                            ImmutableInstruction10x(Opcode.RETURN_VOID),
                        ),
                        null,
                        null,
                    ),
                ),
                ImmutableMethod(
                    pluginType,
                    "clear",
                    listOf(
                        ImmutableMethodParameter("Ljava/lang/String;", null, null),
                        ImmutableMethodParameter("Ljava/util/List;", null, null),
                    ),
                    "Z",
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    ImmutableMethodImplementation(3, listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)), null, null),
                ),
            ),
        )

        val mutableClass = MutableClass(classDef)
        val attachMethod = mutableClass.methods.single { it.name == "onAttachedToEngine" }
        val clearMethod = mutableClass.methods.single { it.name == "clear" }

        injectClearExamLogsHelper(mutableClass, attachMethod, clearMethod)

        assertEquals(3, attachMethod.implementation!!.registerCount)
        val attachInsns = attachMethod.implementation!!.instructions
        assertEquals(3, attachInsns.size)
        assertEquals(Opcode.IPUT_OBJECT, attachInsns[0].opcode)
        assertEquals(Opcode.INVOKE_STATIC, attachInsns[1].opcode)
        val callRef = (attachInsns[1] as ReferenceInstruction).reference as MethodReference
        assertEquals(pluginType, callRef.definingClass)
        assertEquals("azotaClearExamLogs", callRef.name)
        assertEquals(listOf(pluginType, prefsType), callRef.parameterTypes.map { it.toString() })
        assertEquals("V", callRef.returnType)
        val callArgs = attachInsns[1] as FiveRegisterInstruction
        assertEquals(1, callArgs.registerC)
        assertEquals(0, callArgs.registerD)
        assertEquals(Opcode.RETURN_VOID, attachInsns[2].opcode)

        val helper = mutableClass.methods.single { it.name == "azotaClearExamLogs" }
        val expectedFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value
        assertEquals(expectedFlags, helper.accessFlags and expectedFlags)
        assertEquals(listOf(pluginType, prefsType), helper.parameterTypes.map { it.toString() })
        assertEquals("V", helper.returnType)
        assertEquals(4, helper.implementation!!.registerCount)

        val helperStrings = helper.implementation!!.instructions
            .filter { it.opcode == Opcode.CONST_STRING }
            .map { ((it as ReferenceInstruction).reference as StringReference).string }
        assertTrue(EXAM_PREFS_PREFIX in helperStrings)
        for (key in EXTRA_EXAM_PREFS_KEYS) {
            assertTrue(key in helperStrings, "helper must remove $key")
        }
        assertEquals(Opcode.RETURN_VOID, helper.implementation!!.instructions.last().opcode)
    }

    @Test
    fun `injectClearExamLogsHelper handles non-contiguous upper 4-bit registers without clobbering`() {
        val pluginType = "LTestHighRegPrefsPlugin;"
        val prefsType = "Landroid/content/SharedPreferences;"
        val prefsField = ImmutableFieldReference(pluginType, "prefs", prefsType)

        val classDef = ImmutableClassDef(
            pluginType,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            null,
            null,
            null,
            listOf(ImmutableField(pluginType, "prefs", prefsType, AccessFlags.PUBLIC.value, null, null, null)),
            listOf(
                ImmutableMethod(
                    pluginType,
                    "onAttachedToEngine",
                    listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, null)),
                    "V",
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    ImmutableMethodImplementation(
                        16,
                        listOf(
                            // this=v14 (p0), prefs=v2 (non-contiguous 4-bit registers)
                            ImmutableInstruction22c(Opcode.IPUT_OBJECT, 2, 14, prefsField),
                            ImmutableInstruction10x(Opcode.RETURN_VOID),
                        ),
                        null,
                        null,
                    ),
                ),
                ImmutableMethod(
                    pluginType,
                    "clear",
                    listOf(
                        ImmutableMethodParameter("Ljava/lang/String;", null, null),
                        ImmutableMethodParameter("Ljava/util/List;", null, null),
                    ),
                    "Z",
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    ImmutableMethodImplementation(3, listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)), null, null),
                ),
            ),
        )

        val mutableClass = MutableClass(classDef)
        injectClearExamLogsHelper(
            mutableClass,
            mutableClass.methods.single { it.name == "onAttachedToEngine" },
            mutableClass.methods.single { it.name == "clear" },
        )

        val attach = mutableClass.methods.single { it.name == "onAttachedToEngine" }
        assertEquals(16, attach.implementation!!.registerCount)
        val callInsn = attach.implementation!!.instructions[1]
        assertEquals(Opcode.INVOKE_STATIC, callInsn.opcode)
        val args = callInsn as FiveRegisterInstruction
        assertEquals(14, args.registerC)
        assertEquals(2, args.registerD)
    }
}
