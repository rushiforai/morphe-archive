package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.google.gson.JsonParser
import dev.jason.gboardpatches.patches.gboard.features.rambler.buildAutoStopDirectInvoke
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File
import java.security.MessageDigest
import java.time.LocalDateTime

class RamblerEnhancementsPatchTest {
    @Test
    fun catalogPublishesEverySingleAppGboardRamblerPatch() {
        val patches = PatchCatalog.morpheRegistrations
        assertEquals(24, patches.size)
        assertEquals(
            setOf(
                "Rambler Bangla Lite Script Policy", "Rambler Bangla Phonetic & Multilingual Engine", "AMOLED Dark Keyboard",
                "Clipboard Drag-to-Reorder", "Rambler Toolbar & Revert Extras", "Hidden Flags Override",
                "At-Mention & Email Strip Suggestions", "Rambler Waveform Animation", "Rambler Custom Instructions",
                "Rambler Personal Dictionary", "Rambler Contact Names", "Rambler Cursor-Aware Editing", "Rambler App Context",
                "Rambler Productivity Tools", "Rambler Voice Toolbar", "Row Swipe Undo & Redo", "Unlimited Undo History",
                "Unlimited Translate", "Inline Spell Checker Chips", "TalkBack Features Menu Fix", "Rambler Bangla Akkhor Keyboard Layout",
                "Rambler Bangla Avro & Ridmik Layouts", "Rambler Live Themes & Effects", "Spoof Version",
            ),
            patches.mapNotNull { it.name }.toSet(),
        )
        patches.forEach { patch ->
            assertEquals(1, patch.compatibility?.size)
            val compat = patch.compatibility!!.single()
            assertEquals(GBOARD_PACKAGE, compat.packageName)
            assertTrue("Patch ${patch.name} should declare stable verified target $VERIFIED_GBOARD_VERSION", compat.targets.any { it.version == VERIFIED_GBOARD_VERSION && !it.isExperimental })
            assertTrue("Patch ${patch.name} should declare experimental target $EXPERIMENTAL_GBOARD_VERSION", compat.targets.any { it.version == EXPERIMENTAL_GBOARD_VERSION && it.isExperimental })
            assertTrue("Patch ${patch.name} description should note verified 18.5.4 + unverified newer builds", patch.description.orEmpty().contains("18.5.4"))
            if (patch.name == SPOOF_VERSION_PATCH_NAME) {
                assertFalse("Spoof Version must default off", patch.default)
                assertEquals(SPOOF_VERSION_CODE_DEFAULT, patch.options[SPOOF_VERSION_CODE_OPTION_KEY].default)
            } else {
                assertTrue("Patch ${patch.name} must depend on a feature-selection resource patch", patch.dependencies.any { ramblerSharedSettingsResourcePatch in it.dependencies })
            }
        }
    }

    @Test
    fun manifestRegistrationAndSettingsInjectionAreIdempotent() {
        val manifest = parseTestXml("""<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.google.android.inputmethod.latin"><application /></manifest>""")
        repeat(2) { registerSettingsActivity(manifest); ensureLauncherQueries(manifest); registerOfflineInferenceService(manifest) }
        val app = manifest.documentElement.childElements("application").single()
        val act = app.childElements("activity").single()
        assertEquals("false", act.androidAttr("exported")); assertEquals(SETTINGS_ACTIVITY_CLASS, act.androidAttr("name"))
        val svc = app.childElements("service").single()
        assertEquals(OFFLINE_INFERENCE_SERVICE_CLASS, svc.androidAttr("name")); assertEquals("false", svc.androidAttr("exported")); assertEquals(OFFLINE_INFERENCE_PROCESS, svc.androidAttr("process"))
        val queries = manifest.documentElement.childElements("queries").also { assertEquals(1, it.size) }
        assertEquals(1, queries.single().childElements("intent").size)

        fun prefScreen(body: String) = parseTestXml("""<PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">$body</PreferenceScreen>""")
        val allFeatures = RamblerFeature.values().toSet()
        val screen = prefScreen("""<Preference android:key="rambler_dictionary" /><androidx.preference.PreferenceCategory><Preference android:key="pref_key_jetson_feedback" /></androidx.preference.PreferenceCategory>""")
        repeat(2) { injectExhaustiveJetsonVoicePreferences(screen, allFeatures) }
        val top = screen.documentElement.childElements()
        assertEquals(2, top.size); assertEquals("rambler_dictionary", top[0].androidAttr("key")); assertEquals("rambler_enh_cat_enhancements", top[1].androidAttr("key"))
        assertTrue("pref_key_jetson_feedback must be stripped", "pref_key_jetson_feedback" !in screen.allKeys())
        assertEquals(0, screen.getElementsByTagName("EditTextPreference").length); assertEquals(0, screen.getElementsByTagName("SwitchPreferenceCompat").length)
        val injectedPrefs = top[1].childElements("Preference")
        assertEquals(listOf("rambler_enh_custom_instructions_entry", "rambler_enh_hub_entry"), injectedPrefs.map { it.androidAttr("key") })
        val ciIntent = injectedPrefs[0].childElements("intent").single().also { assertEquals(OPEN_SETTINGS_ACTION, it.androidAttr("action")) }
        ciIntent.childElements("extra").single().also { assertEquals("section", it.androidAttr("name")); assertEquals("custom_instructions", it.androidAttr("value")) }
        injectedPrefs[1].childElements("intent").single().also { assertEquals(OPEN_SETTINGS_ACTION, it.androidAttr("action")); assertEquals(0, it.childElements("extra").size) }

        val mixedScreen = prefScreen("""<androidx.preference.PreferenceCategory android:key="cat_voice_misc"><Preference android:key="pref_key_voice_haptic_feedback" /><Preference android:key="pref_key_jetson_feedback" /><Preference android:key="pref_key_help_and_feedback" /></androidx.preference.PreferenceCategory>""")
        injectExhaustiveJetsonVoicePreferences(mixedScreen, allFeatures)
        val mixedTop = mixedScreen.documentElement.childElements()
        assertEquals(2, mixedTop.size); assertEquals("cat_voice_misc", mixedTop[0].androidAttr("key"))
        assertEquals(listOf("pref_key_voice_haptic_feedback"), mixedTop[0].childElements("Preference").map { it.androidAttr("key") })
        assertEquals("rambler_enh_cat_enhancements", mixedTop[1].androidAttr("key"))

        for (solo in listOf(RamblerFeature.WAVEFORM, RamblerFeature.AMOLED_DARK_KEYBOARD)) {
            val soloScreen = prefScreen("""<androidx.preference.PreferenceCategory><Preference android:key="pref_key_jetson_feedback" /></androidx.preference.PreferenceCategory>""")
            injectExhaustiveJetsonVoicePreferences(soloScreen, setOf(solo))
            assertEquals(0, soloScreen.getElementsByTagName("EditTextPreference").length); assertEquals(0, soloScreen.getElementsByTagName("SwitchPreferenceCompat").length)
            assertEquals(1, soloScreen.documentElement.childElements().size)
            val cat = soloScreen.documentElement.childElements().single()
            assertEquals("rambler_enh_cat_enhancements", cat.androidAttr("key"))
            assertEquals(listOf("rambler_enh_hub_entry"), cat.childElements("Preference").map { it.androidAttr("key") })
            assertEquals(0, soloScreen.getElementsByTagName("extra").length)
        }

        val voiceScreen = prefScreen("<PreferenceCategory />")
        assertFalse(shouldInjectParentVoiceTypingFallback(hasJetsonVoiceXml = true))
        assertTrue(shouldInjectParentVoiceTypingFallback(hasJetsonVoiceXml = false))
        repeat(2) { injectSettingsEntryPreference(voiceScreen) }
        assertEquals(1, voiceScreen.getElementsByTagName("Preference").length)

        val unifiedScreen = prefScreen("""<PreferenceCategory android:title="Typing"><com.google.android.libraries.inputmethod.preferencewidgets.CustomSelectorWithWidgetPreference android:key="dictation_type_jetson" android:title="Rambler+" /><com.google.android.libraries.inputmethod.preferencewidgets.CustomSelectorWithWidgetPreference android:key="dictation_type_traditional" android:title="Standard" /></PreferenceCategory>""")
        repeat(2) { injectOfflineVoiceSelectorPreference(unifiedScreen) }
        repeat(2) { injectVoiceRoutingPreference(unifiedScreen) }
        val route = unifiedScreen.documentElement.childElements("Preference").single()
        assertEquals("rambler_voice_routing", route.androidAttr("key"))
        val routeExtra = route.childElements("intent").single().childElements("extra").single()
        assertEquals("section", routeExtra.androidAttr("name"))
        assertEquals("voice_routing", routeExtra.androidAttr("value"))
        val selectors = unifiedScreen.getElementsByTagName("com.google.android.libraries.inputmethod.preferencewidgets.CustomSelectorWithWidgetPreference")
        assertEquals(3, selectors.length)
        assertEquals(listOf("dictation_type_jetson", "dictation_type_traditional", "dictation_type_offline"), (0 until selectors.length).map { (selectors.item(it) as Element).androidAttr("key") })
        (selectors.item(2) as Element).also {
            assertEquals("@drawable/ic_voice_offline_hex", it.androidAttr("icon"))
            assertTrue(it.androidAttr("enabled").isNullOrBlank() && it.androidAttr("selectable").isNullOrBlank())
        }

        fun readRes(path: String) = object {}.javaClass.classLoader.getResourceAsStream(path)?.bufferedReader()?.use { it.readText() } ?: error("Missing $path")
        assertTrue(readRes("rambler-bangla/voice/drawable/ic_voice_offline_hex.xml").contains("android:tint=\"?android:attr/colorControlNormal\""))
        val hexKeyVectorXml = readRes("rambler-bangla/voice/drawable/ic_voice_offline_hex_key_vector.xml")
        assertFalse("Keyboard vector drawable must not apply translucent ?android:attr/colorControlNormal tint", hexKeyVectorXml.contains("colorControlNormal"))
        listOf("android:tint=\"?android:attr/textColorPrimary\"", "android:tintMode=\"src_in\"", "android:fillColor=\"@android:color/white\"").forEach { assertTrue(hexKeyVectorXml.contains(it)) }
        assertTrue("libhexspeech.so.gz" in OFFLINE_NATIVE_ASSET_NAMES)
        val hexKeyDoc = parseTestXml(readRes("rambler-bangla/voice/drawable/ic_voice_offline_hex_key.xml"))
        assertEquals("layer-list", hexKeyDoc.documentElement.tagName)
        hexKeyDoc.documentElement.childElements("item").single().also {
            assertEquals("@drawable/ic_voice_offline_hex_key_vector", it.androidAttr("drawable"))
            assertEquals("2dp", it.androidAttr("left")); assertEquals("-2dp", it.androidAttr("right"))
        }
    }

    @Test
    fun patchesBundleJsonMatchesMorpheLocalDateTimeSchema() {
        val json = JsonParser.parseString(listOf(File("patches-bundle.json"), File("../patches-bundle.json")).first { it.isFile }.readText()).asJsonObject
        assertTrue(LocalDateTime.parse(json.get("created_at").asString).year >= 2026)
        assertTrue(json.get("download_url").asString.endsWith(".mpp") && json.get("version").asString.isNotBlank())
    }

    @Test
    fun dynamicConfigClinitAllocatesRegistersEvenWhenOriginalHadZero() {
        val configClass = dexMutableClass(DYNAMIC_CONFIG_TYPE, DEX_PUB_FINAL, methods = listOf(dexMethod(DYNAMIC_CONFIG_TYPE, "<clinit>", flags = DEX_STATIC_CTOR, impl = MutableMethodImplementation(0))))
        rewriteDynamicConfigClinitOnClass(configClass, RamblerPatchRunState().apply { selectedFeatures.addAll(RamblerFeature.values()) })
        val impl = configClass.methods.single { it.name == "<clinit>" }.implementation!!
        assertTrue("Expected registerCount >= 1 so v0 passes ART DEX verification, got ${impl.registerCount}", impl.registerCount >= 1)
        assertTrue("Expected non-empty <clinit> instructions", impl.instructions.size > 20)
        assertEquals(Opcode.RETURN_VOID, impl.instructions.last().opcode)
    }

    @Test
    fun dynamicConfigClinitWritesResolvedSurroundingTextMethods() {
        val dummyClass = dexMutableClass("Lfhv;")
        val dummyMethod = dexMethod("Lfhv;", "commit", regs = 1, impl = MutableMethodImplementation(1))
        runClinitConfig(
            RamblerPatchRunState().apply {
                selectedFeatures.add(RamblerFeature.PRODUCTIVITY_TOOLS)
                appendSpacingTargets = AppendSpacingTargets(dummyClass, dummyMethod, 0, 1, 2, "Lpcn;", "h", "surrX", "Lpdx;", "beforeY", "afterZ")
            },
            expectedStrings = mapOf("PCN_GET_SURROUNDING_METHOD" to "surrX", "PDX_BEFORE_CURSOR_METHOD" to "beforeY", "PDX_AFTER_CURSOR_METHOD" to "afterZ"),
        )
        runClinitConfig(
            RamblerPatchRunState().apply { selectedFeatures.add(RamblerFeature.PRODUCTIVITY_TOOLS) },
            expectedStrings = mapOf("PCN_GET_SURROUNDING_METHOD" to "l", "PDX_BEFORE_CURSOR_METHOD" to "n", "PDX_AFTER_CURSOR_METHOD" to "m"),
        )
    }

    @Test
    fun helperMethodRetainsTryCatchMetadataForMoveException() {
        val host = dexMutableClass("Lcom/example/Host;")
        host.addHelperMethodIfMissing(
            "safeCommit", listOf(TYPE_OBJECT), "Z", DEX_PRIV or DEX_STATIC, 3,
            """
            :start
            invoke-static {}, $FLAG_RUNTIME_TYPE->isAppendOnlyEnabled()Z
            move-result v0
            if-eqz v0, :commit
            :end
            .catch Ljava/lang/Throwable; {:start .. :end} :failed
            goto :commit
            :failed
            move-exception v0
            :commit
            const/4 v0, 0x1
            return v0
            """,
        )
        val impl = host.methods.single { it.name == "safeCommit" }.implementation!!
        assertEquals(1, impl.tryBlocks.size)
        val handler = impl.tryBlocks.single().exceptionHandlers.single()
        assertEquals("Ljava/lang/Throwable;", handler.exceptionType)
        val moveExIdx = impl.instructions.indexOfFirst { it.opcode == Opcode.MOVE_EXCEPTION }
        assertTrue("Expected move-exception instruction", moveExIdx > 0)
        assertEquals(impl.instructions[moveExIdx].location.codeAddress, handler.handlerCodeAddress)
    }

    @Test
    fun helperMethodAcceptsTryCatchMetadataAlreadyAssembledByNewerPatcher() {
        val body = """
            :start
            const/4 v0, 0x0
            :end
            return-void
            .catch Ljava/lang/Throwable; {:start .. :end} :failed
            :failed
            move-exception v0
            throw v0
        """.trimIndent()
        val method = dexMethod("Lcom/example/Host;", "safeRefresh", smali = body)
        val impl = method.implementation!!
        if (impl.tryBlocks.isEmpty()) {
            impl.addCatch("Ljava/lang/Throwable;", impl.newLabelForIndex(0), impl.newLabelForIndex(1), impl.newLabelForIndex(2))
        }
        assertEquals(1, impl.tryBlocks.size)

        method.retainHelperExceptionMetadata(body)

        assertEquals(1, impl.tryBlocks.size)
    }

    @Test
    fun flagHookInsertionTargetsFirstPostLoopSnapshotCheckBeforeBranchReusesV0() {
        val insns = listOf(agetObjInsn(8, 8, 7), ifEqzInsn(8, 4), const4Insn(5, 1), ifEqzInsn(0, 10), igetBoolInsn(0, 10, dexFieldRef("Loki;", "e", "Z")), ifEqzInsn(0, 4), nopInsn())
        assertEquals(3, RamblerDynamicResolver.findPostLoopSnapshotCheckIndex(insns, arrayLoadIndex = 0, equalsIndex = 6, snapshotReg = 0))
    }

    @Test
    fun perAppCustomInstructionHookPreservesBranchesTargetingReturnObject() {
        val method = dexMethod("Lfhv;", "t", listOf("Lkth;"), TYPE_BUNDLE, DEX_PUB, impl = dexImpl(11, const4Insn(1, 0), const4Insn(4, 0), ifEqzInsn(4, 3), const4Insn(0, 1), retObjInsn(1)))
        installPerAppCustomInstructionHook(SessionBundleTargets(method, "b", "h", listOf(method.insns.indexOfLast { it.opcode == Opcode.RETURN_OBJECT } to 1)))
        val insns = method.insns
        assertEquals(Opcode.INVOKE_STATIC, insns[0].opcode)
        val applyIdx = insns.indexOfFirst { it.methodRefOrNull?.name == "applyPerAppCustomInstruction" }
        assertTrue("Expected applyPerAppCustomInstruction before return-object", applyIdx in 1 until insns.indexOfLast { it.opcode == Opcode.RETURN_OBJECT })
        assertEquals(
            "Branch targeting return-object must land on applyPerAppCustomInstruction, not skip over it",
            (insns[applyIdx] as BuilderInstruction).location.codeAddress, (insns.first { it.opcode == Opcode.IF_EQZ } as BuilderOffsetInstruction).target.location.codeAddress,
        )
    }

    @Test
    fun activateHookUsesInvokeStaticRangeForHighRegisterMethods() {
        val m = dexMethod("Lfhv;", "I", listOf(TYPE_EDITOR_INFO), "V", DEX_PUB, regs = 26)
        installExtensionActivateHook(ActivateHookTargets(m, "b"))
        assertEquals(Opcode.INVOKE_STATIC_RANGE, m.insns.first().opcode)
    }

    @Test
    fun voiceLifecycleStatsHooksInjectZeroArgStaticCallsAtEntry() {
        val onStart = dexVoidMethod("Lfhv;", "f", listOf("Lyvx;"), 9); val onStop = dexVoidMethod("Lfhv;", "fH", emptyList(), 9)
        installVoiceLifecycleStatsHooks(VoiceLifecycleTargets(onStart, onStop))
        val insns = onStart.insns
        assertEquals(listOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE), insns.take(2).map { it.opcode })
        assertEquals(Opcode.INVOKE_STATIC, onStop.insns.first().opcode)
        assertEquals("onVoiceStart", insns[0].methodRefOrNull!!.name)
        assertEquals("onVoiceStart", insns[1].methodRefOrNull!!.name)
        assertEquals(listOf(TYPE_OBJECT), insns[1].methodRefOrNull!!.parameterTypes.map { it.toString() })
        assertEquals("onListeningStop", onStop.insns.first().methodRefOrNull?.name)
    }

    @Test
    fun toolbarAccessPointHooksInjectCatalogAndControllerDelegates() {
        val orderMethod = dexMethod("Laagb;", "m", listOf(TYPE_CONTEXT, "Laaiz;", "Lackz;", "Lauco;", "Lauco;"), "Laagb;", DEX_PUB_STATIC, impl = dexImpl(21, const4Insn(0, 0), retObjInsn(0)))
        val controllerCtor = dexMethod("Laajh;", "<init>", listOf(TYPE_CONTEXT, "Laalq;"), "V", DEX_PUB_CTOR, impl = dexImpl(11, invokeDirectInsn(1, 8, ref = dexMethodRef(TYPE_OBJECT, "<init>")), const4Insn(9, 1), retVoidInsn()))
        val cls = dexMutableClass("Laajh;", methods = listOf(controllerCtor))
        val apTargets = AccessPointTargets(
            orderMethod, cls, cls.methods.single { it.name == "<init>" },
            "Lauco;", "aajh", "g", "g", "aaia", "b", "auco", "n", "aadr", "m", "aadm", "aaej", "q", "v", "b", "c", "d",
        )
        repeat(2) { installToolbarAccessPointHooks(apTargets) }
        assertEquals(1, countMethodCalls(orderMethod, name = "includeOrderCatalog"))
        val publicWrap = cls.methods.single { it.name == "<init>" && it.parameterTypes.size == 2 }
        val privDel = cls.methods.single { it.name == "<init>" && it.parameterTypes.size == 3 }
        assertTrue("Delegate constructor must be private", privDel.isPrivate)
        assertEquals(TOOLBAR_ACCESS_POINT_TYPE, privDel.parameterTypes.last().toString())
        assertEquals(12, privDel.implementation!!.registerCount); assertEquals(3, privDel.insns.size)
        assertEquals(4, publicWrap.implementation!!.registerCount)
        assertEquals(listOf(Opcode.CONST_4, Opcode.INVOKE_DIRECT, Opcode.INVOKE_STATIC_RANGE, Opcode.RETURN_VOID), publicWrap.insns.map { it.opcode })
        assertEquals("<init>", publicWrap.insns[1].methodRefOrNull!!.name); assertEquals(3, publicWrap.insns[1].methodRefOrNull!!.parameterTypes.size)
        assertEquals("afterControllerCreated", publicWrap.insns[2].methodRefOrNull?.name)
        dexSerialize(cls)
    }

    @Test
    fun spacebarTriggerHooksWrapInitialStateWithFiveRegistersAndCaptureExtensionSafely() {
        val agenticCtor = dexMethod("Lkov;", "<init>", listOf(TYPE_CONTEXT, "Lagrh;", "Lagrd;", "Lkwy;", "Lkny;"), "V", DEX_PUB_CTOR, impl = dexImpl(7, invokeDirectInsn(1, 1, ref = dexMethodRef("Ladbc;", "<init>")), retVoidInsn()))
        val agenticClass = dexMutableClass("Lkov;", superClass = "Ladbc;", methods = listOf(agenticCtor))
        val langPickerClass = dexMutableClass(
            "Lafzt;", superClass = "Ladbc;",
            methods = listOf(
                dexMethod("Lafzt;", "m", listOf("Ladan;"), "Z", DEX_PUB_FINAL, impl = dexImpl(12, const4Insn(0, 0), retInsn(0))),
                dexMethod("Lafzt;", "em", listOf("Laeuj;", TYPE_EDITOR_INFO), "J", DEX_PUB_FINAL, impl = dexImpl(3, constWideInsn(0, 0x10000000000L), retWideInsn(0))),
            ),
        )
        val skvClass = dexMutableClass(TYPE_SOFT_KEYBOARD_VIEW, superClass = "Landroid/widget/FrameLayout;", methods = listOf(dexMethod(TYPE_SOFT_KEYBOARD_VIEW, "dispatchTouchEvent", listOf(TYPE_MOTION_EVENT), "Z", DEX_PUB_FINAL, impl = dexImpl(6, const4Insn(0, 1), retInsn(0)))))
        val agenticTargets = AgenticExtensionTargets(agenticClass, agenticClass.methods.single(), 1)
        val lpConsume = langPickerClass.methods.single { it.name == "m" }; val lpInit = langPickerClass.methods.single { it.name == "em" }
        installAgenticCtorStartupHook(agenticTargets)
        installSpacebarTriggerHooks(agenticTargets, SpacebarTriggerTargets(langPickerClass, lpConsume, lpInit, skvClass, skvClass.methods.single(), "g", "a", "d", "f", "ae", "aj", "C", "kov", "c", "h"))
        assertEquals(listOf("<init>", "onRamblerStart", "onAgenticExtensionCreated"), calledMethodNames(agenticTargets.contextConstructor))
        assertEquals(Opcode.RETURN_VOID, agenticTargets.contextConstructor.insns.last().opcode)
        assertEquals("maybeHandleSpaceLongPress", lpConsume.insns.first().methodRefOrNull?.name)

        val wrappedTouch = skvClass.methods.single { it.name == "dispatchTouchEvent" }; val stockTouch = skvClass.methods.single { it.name == "morpheRamblerStockDispatchTouch" }
        assertEquals(3, wrappedTouch.implementation!!.registerCount); assertEquals(6, stockTouch.implementation!!.registerCount); assertTrue(stockTouch.isPrivate)
        assertEquals(listOf("onKeyboardTouchEvent", "morpheRamblerStockDispatchTouch"), calledMethodNames(wrappedTouch))

        val wrappedInit = langPickerClass.methods.single { it.name == "em" }; val helperInit = langPickerClass.methods.single { it.name == "morpheRamblerStockInitialState" }
        assertEquals(7, wrappedInit.implementation!!.registerCount); assertEquals(3, helperInit.implementation!!.registerCount); assertTrue(helperInit.isPrivate)
        assertEquals(listOf("morpheRamblerStockInitialState", "shouldClearNoImePickerState"), calledMethodNames(wrappedInit))
        assertEquals(0x10000000000L.inv(), (wrappedInit.insns.single { it.opcode == Opcode.CONST_WIDE } as WideLiteralInstruction).wideLiteral)
        assertTrue(wrappedInit.insns.any { it.opcode == Opcode.AND_LONG_2ADDR } && wrappedInit.insns.none { it.opcode == Opcode.CONST_WIDE_16 })
    }

    @Test
    fun spacebarTouchWrapperStacksCleanlyWithGboardWuV450ClipboardSelectAllInBothOrders() {
        fun makeSkv() = dexMutableClass(TYPE_SOFT_KEYBOARD_VIEW, superClass = "Landroid/widget/FrameLayout;", methods = listOf(dexMethod(TYPE_SOFT_KEYBOARD_VIEW, "dispatchTouchEvent", listOf(TYPE_MOTION_EVENT), "Z", DEX_PUB_FINAL, impl = dexImpl(6, const4Insn(0, 1), retInsn(0)))))
        fun applyWu(skv: MutableClass) {
            val t = skv.methods.single { it.name == "dispatchTouchEvent" }
            skv.methods.remove(t)
            skv.methods.add(MutableMethod(ImmutableMethod(skv.type, "jasondevClipboardStockTouch", t.parameters, "Z", DEX_PRIV_FINAL, t.annotations, t.hiddenApiRestrictions, t.implementation!!)))
            skv.methods.add(MutableMethod(ImmutableMethod(skv.type, "dispatchTouchEvent", t.parameters, "Z", t.accessFlags, emptySet(), emptySet(), MutableMethodImplementation(4))).apply {
                addInstructions(0, "invoke-static/range {p0 .. p1}, Ldev/jason/gboardpatches/extension/clipboard/GboardClipboardSelectAllRuntime;->interceptTouch(Ljava/lang/Object;Landroid/view/MotionEvent;)Z\nmove-result v0\nif-eqz v0, :stock\nreturn v0\n:stock\ninvoke-direct/range {p0 .. p1}, ${skv.type}->jasondevClipboardStockTouch(Landroid/view/MotionEvent;)Z\nmove-result v0\nreturn v0")
            })
        }
        fun runRambler(skv: MutableClass): MutableClass {
            val agenticClass = dexMutableClass("Lfhv;", methods = listOf(dexMethod("Lfhv;", "<init>", listOf(TYPE_CONTEXT), "V", DEX_PUB_CTOR, regs = 3)))
            val lpClass = dexMutableClass("Lpvd;", methods = listOf(
                dexMethod("Lpvd;", "m", listOf("Lohe;"), "Z", DEX_PUB_FINAL, impl = dexImpl(6, const4Insn(0, 0), retInsn(0))),
                dexMethod("Lpvd;", "em", listOf("Lfoo;", TYPE_EDITOR_INFO), "J", DEX_PUB_FINAL, impl = dexImpl(3, constWideInsn(0, 0x10000000000L), retWideInsn(0))),
            ))
            installSpacebarTriggerHooks(
                AgenticExtensionTargets(agenticClass, agenticClass.methods.single(), 1),
                SpacebarTriggerTargets(lpClass, lpClass.methods.single { it.name == "m" }, lpClass.methods.single { it.name == "em" }, skv, skv.methods.single { it.name == "dispatchTouchEvent" }, "g", "a", "d", "f", "ae", "aj", "C", "fhv", "c", "h"),
            )
            return lpClass
        }
        val skvWuFirst = makeSkv().also(::applyWu)
        val lpClass = runRambler(skvWuFirst)
        dexVerifyBranches(skvWuFirst).also { assertEquals(emptyList<Pair<Int, Int>>(), it["dispatchTouchEvent"]); assertEquals(listOf(4 to 3), it["morpheRamblerStockDispatchTouch"]) }

        val skvRamblerFirst = makeSkv().also { runRambler(it); applyWu(it) }
        dexVerifyBranches(skvRamblerFirst).also { assertEquals(listOf(4 to 3), it["dispatchTouchEvent"]); assertEquals(emptyList<Pair<Int, Int>>(), it["jasondevClipboardStockTouch"]) }
        lpClass.methods.single { it.name == "em" }.addInstructions(0, "invoke-static {}, Ljava/lang/System;->gc()V")
        assertTrue(dexVerifyBranches(lpClass)["em"]!!.isNotEmpty())
    }

    @Test
    fun nativeRequestCandidatesHookEnforcesRegisterBounds4To16() {
        fun req(regs: Int) = dexMethod("Lpbo;", "aa", listOf("I", "Z"), "V", DEX_PUB, regs = regs)
        assertPatchThrows("registerCount=3 must fail closed so v0 cannot clobber p0") { installNativeRequestCandidatesHook(req(3)) }
        assertPatchThrows("registerCount=17 must fail closed for 4-bit invoke-static") { installNativeRequestCandidatesHook(req(17)) }
        for (regs in listOf(4, 16)) { val m = req(regs); installNativeRequestCandidatesHook(m); assertEquals(Opcode.INVOKE_STATIC, m.insns.first().opcode) }
    }

    @Test
    fun agenticCtorStartupHookUsesInvokeStaticRangeForHighRegisterConstructors() {
        val ctor = dexMethod("Lkov;", "<init>", listOf(TYPE_CONTEXT, "La;", "Lb;", "Lc;", "Ld;"), "V", DEX_PUB_CTOR, impl = dexImpl(22, invokeDirectRangeInsn(16, 1, dexMethodRef("Ladbc;", "<init>")), retVoidInsn()))
        val cls = dexMutableClass("Lkov;", superClass = "Ladbc;", methods = listOf(ctor))
        val targets = AgenticExtensionTargets(cls, cls.methods.single(), 1)
        installAgenticCtorStartupHook(targets)
        val insn = targets.contextConstructor.insns[1]
        assertEquals(Opcode.INVOKE_STATIC_RANGE, insn.opcode); assertEquals("onRamblerStart", insn.methodRefOrNull?.name)
    }

    @Test
    fun nativeTextCandidatesAndHandleEventHooksEnforceRegisterSafety() {
        val tcHigh = dexMethod("Lpbh;", "K", listOf("Z"), "V", DEX_PUB, regs = 20).also(::installNativeTextCandidatesUpdatedHook)
        assertEquals(Opcode.INVOKE_STATIC_RANGE, tcHigh.insns.first().opcode)
        fun he(regs: Int) = dexMethod("Lphr;", "aw", listOf("Lohe;"), "Z", DEX_PUB, impl = dexImpl(regs, const4Insn(0, 0), retInsn(0)))
        assertPatchThrows("registerCount=2 must fail closed so v0 cannot clobber p0") { installNativeHandleEventHook(he(2)) }
        val heHigh = he(20).also(::installNativeHandleEventHook)
        assertEquals(Opcode.INVOKE_STATIC_RANGE, heHigh.insns.first().opcode)
    }

    @Test
    fun amoledIdempotencyChecksRuntimeHookNotColorBlack() {
        val fields = listOf("Lrmt;->a:I", "Lrmt;->b:I", "Lrmt;->c:I", "Lrmt;->d:I")
        val ctor = dexMethod("Lrmt;", "<init>", listOf(TYPE_CONTEXT, "Z"), "V", DEX_PUB_CTOR, 5, smali = "const/high16 v0, 0xff000000\niput v0, p0, Lrmt;->a:I\niput v0, p0, Lrmt;->b:I\niput v0, p0, Lrmt;->c:I\niput v0, p0, Lrmt;->d:I\nreturn-void")
        ctor.applyAmoledDarkPalette("Lrmt;->e:Z", fields)
        assertEquals("Stock Color.BLACK must NOT prevent AMOLED hook injection", 1, countMethodCalls(ctor, SETTINGS_CLASS_TYPE, "isAmoledDarkKeyboardEnabled"))
        ctor.applyAmoledDarkPalette("Lrmt;->e:Z", fields)
        assertEquals("Second applyAmoledDarkPalette call must be idempotent", 1, countMethodCalls(ctor, SETTINGS_CLASS_TYPE, "isAmoledDarkKeyboardEnabled"))
    }

    @Test
    fun clipboardCallbackResolutionSkipsAbstractOnSwipedAndWrapsStockOverrides() {
        val rv = "Lrv;"; val vh = "Lvh;"; val emptyImpl = dexImpl(4, retVoidInsn()); val intRetImpl = dexImpl(4, const4Insn(0, 0), retInsn(0))
        val base = dexClass("Llw;", DEX_PUB_ABSTRACT, methods = listOf(dexMethod("Llw;", "onSwiped", listOf(vh, "I"), "V", DEX_PUB_ABSTRACT), dexMethod("Llw;", "onSelectedChanged", listOf(vh, "I"), "V", DEX_PUB, impl = emptyImpl), dexMethod("Llw;", "clearView", listOf(rv, vh), "V", DEX_PUB, impl = emptyImpl)))
        val mid = dexClass("Lma;", DEX_PUB_ABSTRACT, "Llw;", methods = listOf(dexMethod("Lma;", "onSwiped", listOf(vh, "I"), "V", DEX_PUB, impl = emptyImpl)))
        val (clearName, selectedName) = resolveItemTouchCallbackBaseMethods("Lma;", rv, vh, mapOf("Lma;" to mid, "Llw;" to base))
        assertEquals("clearView", clearName); assertEquals("onSelectedChanged", selectedName)
        val owner = dexMutableClass(
            "Lfqi;", superClass = "Lma;", fields = listOf(dexField("Lfqi;", "a", "Ladapter;", DEX_FINAL)),
            methods = listOf(
                dexMethod("Lfqi;", "getMovementFlags", listOf(rv, vh), "I", DEX_PUB, impl = intRetImpl),
                dexMethod("Lfqi;", "onChildDraw", listOf(TYPE_CANVAS, rv, vh, "F", "F", "I", "Z"), "V", DEX_PUB, impl = dexImpl(10, retVoidInsn())),
                dexMethod("Lfqi;", "isLongPressDragEnabled", emptyList(), "Z", DEX_PUB, impl = intRetImpl),
                dexMethod("Lfqi;", "onMove", listOf(rv, vh, vh), "Z", DEX_PUB, impl = intRetImpl),
                dexMethod("Lfqi;", "onSelectedChanged", listOf(vh, "I"), "V", DEX_PUB, impl = emptyImpl),
                dexMethod("Lfqi;", "clearView", listOf(rv, vh), "V", DEX_PUB, impl = emptyImpl),
            ),
        )
        val m = { n: String -> owner.methods.single { it.name == n } }
        repeat(2) { applyClipboardDragReorder(ClipboardTouchCallbackTargets(owner, "Lma;", "Lfqi;->a:Ladapter;", rv, vh, m("getMovementFlags"), m("onChildDraw"), m("isLongPressDragEnabled"), m("onMove"), "clearView", "onSelectedChanged")) }
        assertTrue(owner.methods.any { it.name == "ramblerStockOnSelectedChanged" } && owner.methods.any { it.name == "ramblerStockClearView" })
        assertEquals(Opcode.INVOKE_DIRECT, m("onSelectedChanged").insns.first().opcode); assertEquals(Opcode.INVOKE_DIRECT, m("clearView").insns.first().opcode)
    }

    @Test
    fun leadingInvokeSkipNeverSplitsInvokeFromMoveResult() {
        val ime = dexMutableClass("Lphr;", methods = listOf(
            dexVoidMethod("Lphr;", "onStartInputView", listOf(TYPE_EDITOR_INFO, "Z"), 5, smali = "invoke-static {}, Ljava/lang/System;->currentTimeMillis()J\nmove-result-wide v0\nreturn-void"),
            dexVoidMethod("Lphr;", "onUpdateSelection", listOf("I", "I", "I", "I", "I", "I"), 9, smali = "invoke-direct {p0}, Lphr;->helperObj()Ljava/lang/Object;\nmove-result-object v0\nreturn-void"),
            dexVoidMethod("Lphr;", "onWindowHidden", emptyList(), 2, smali = "return-void"),
            dexVoidMethod("Lphr;", "onFinishInputView", listOf("Z"), 4, smali = "invoke-static/range {p0 .. p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;\nmove-result-object v0\nreturn-void"),
        ))
        installAtMentionLifecycleHooksOnClass(ime, "Lphr;->iv:$TYPE_INPUT_VIEW")
        assertEquals(listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_WIDE, Opcode.INVOKE_STATIC_RANGE), ime.methods.single { it.name == "onStartInputView" }.insns.take(3).map { it.opcode })
        assertEquals(listOf(Opcode.INVOKE_DIRECT, Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_DIRECT), ime.methods.single { it.name == "onUpdateSelection" }.insns.take(3).map { it.opcode })
        assertEquals(listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_STATIC_RANGE), ime.methods.single { it.name == "onFinishInputView" }.insns.take(3).map { it.opcode })
    }

    @Test
    fun banglaLiteEnforcesStrictMoveResultAliasAndWideRegisterSafety() {
        val rule = "3. Test Hinglish Override Rule ".padEnd(240, 'x')
        val sha = MessageDigest.getInstance("SHA-256").digest(rule.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
        fun makeBuilder(smali: String) = dexMethod("Lkfd;", "build", listOf(TYPE_STRING, TYPE_STRING), TYPE_STRING, DEX_PUB_STATIC, regs = 8, smali = smali)
        assertPatchThrows("move-result-object at idx+2 must fail closed") {
            analyzeBanglaLiteBuilder(makeBuilder("const-string v0, \"$rule\"\nconst-string v1, \"{ENABLED_LANGUAGES}\"\ninvoke-virtual {p0, v1, p1}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;\ninvoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;\nmove-result-object v2\nreturn-object v2"), sha)
        }
        listOf(
            "promptResultRegister == languagesRegister must fail closed" to "const-string v0, \"$rule\"\nconst-string v1, \"{ENABLED_LANGUAGES}\"\ninvoke-virtual {p0, v1, p1}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;\nmove-result-object p1\nreturn-object p1",
            "ruleRegister == languagesRegister must fail closed" to "const-string v1, \"{ENABLED_LANGUAGES}\"\ninvoke-virtual {p0, v1, v3}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;\nmove-result-object v2\nconst-string v3, \"$rule\"\nreturn-object v2",
            "Wide write on languagesRegister - 1 must fail closed" to "const-string v0, \"$rule\"\nconst-wide/16 v2, 0x0\nconst-string v1, \"{ENABLED_LANGUAGES}\"\ninvoke-virtual {p0, v1, v3}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;\nmove-result-object v4\nreturn-object v4",
        ).forEach { (msg, smali) -> assertPatchThrows(msg) { installBanglaLiteScriptHooks(analyzeBanglaLiteBuilder(makeBuilder(smali), sha)) } }
        val clean = makeBuilder("const-string v0, \"$rule\"\nconst-string v1, \"{ENABLED_LANGUAGES}\"\ninvoke-virtual {p0, v1, p1}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;\nmove-result-object v2\nreturn-object v2")
        installBanglaLiteScriptHooks(analyzeBanglaLiteBuilder(clean, sha))
        calledMethodNames(clean).also { assertTrue("selectHinglishOverrideRule" in it && "rewriteCleanupPromptScriptGate" in it) }
    }

    @Test
    fun dynamicResolverHandlesInvokeDirectRangeAndClearsStaleRegInts() {
        val clinit = dexMethod("Lsdo;", "<clinit>", flags = DEX_STATIC_CTOR, regs = 22, smali = "const/16 v3, 0x17\nconst-string v3, \"clobbered\"\nnew-instance v0, Lsdo;\nconst-string v1, \"A\"\nconst/4 v2, 0x0\ninvoke-direct {v0, v1, v2, v3}, Lsdo;-><init>(Ljava/lang/String;II)V\nsput-object v0, Lsdo;->a:Lsdo;\nconst/16 v3, 0x17\nconst-wide/16 v2, 0x0\ninvoke-direct {v0, v1, v4, v3}, Lsdo;-><init>(Ljava/lang/String;II)V\nsput-object v0, Lsdo;->b:Lsdo;\nnew-instance v16, Lsdo;\nconst-string v17, \"Z\"\nconst/16 v18, 0x1\nconst/16 v19, 0x17\ninvoke-direct/range {v16 .. v19}, Lsdo;-><init>(Ljava/lang/String;II)V\nsput-object v16, Lsdo;->z:Lsdo;\nreturn-void")
        assertEquals("z", RamblerDynamicResolver.findEnumFieldForFeatureId(dexClass("Lsdo;", DEX_PUB_ENUM, TYPE_ENUM, methods = listOf(clinit)), 23))
    }

    @Test
    fun legacyWaveformCloseHookDefersAfterExternalLabelPatchAndSerializesCleanly() {
        val close = dexMethod("Lflb;", "i", listOf("Z"), "V", DEX_PUB_FINAL, 6, smali = "const/4 v0, 0x0\nreturn-void")
        close.addInstructionsWithLabels(1, "if-eqz p1, :morphe_reset_fallback\nconst/4 v0, 0x1", ExternalLabel("morphe_reset_fallback", close.insns[1]))
        repeat(2) { installLegacyWaveformCloseHook(close) }
        val ref = close.insns[0].methodRefOrNull!!
        assertEquals(Opcode.INVOKE_STATIC_RANGE, close.insns[0].opcode)
        assertEquals(LEGACY_WAVEFORM_RUNTIME_TYPE, ref.definingClass); assertEquals("onStop", ref.name)
        assertEquals(1, countMethodCalls(close, LEGACY_WAVEFORM_RUNTIME_TYPE, "onStop"))
        assertTrue("Expected at least one serialized branch instruction", dexVerifyBranches(dexMutableClass("Lflb;", methods = listOf(close))).getValue("i").isNotEmpty())
    }

    @Test
    fun featureSelectionGatesMatchProductivityAndBanglaCapabilities() {
        for (standalone in listOf(RamblerFeature.AMOLED_DARK_KEYBOARD, RamblerFeature.CLIPBOARD_REORDER, RamblerFeature.WAVEFORM)) {
            val s = setOf(standalone)
            assertFalse("$standalone must not install Toolbar Access Point or Spacebar hooks", needsProductivityAccessPointAndSpacebarHooks(s))
            assertFalse(needsSessionBundleHook(s) || needsActivateHook(s) || needsVoiceStartKeyboardSyncHook(s))
        }
        val phonetic = setOf(RamblerFeature.BANGLA_PHONETIC)
        assertTrue(needsSessionBundleHook(phonetic) && needsActivateHook(phonetic) && needsVoiceStartKeyboardSyncHook(phonetic) && !needsProductivityAccessPointAndSpacebarHooks(phonetic))
        val lite = setOf(RamblerFeature.BANGLA_LITE_SCRIPT)
        assertTrue(!needsSessionBundleHook(lite) && needsActivateHook(lite) && needsVoiceStartKeyboardSyncHook(lite) && !needsProductivityAccessPointAndSpacebarHooks(lite))
        val prod = setOf(RamblerFeature.PRODUCTIVITY_TOOLS)
        assertTrue(needsProductivityAccessPointAndSpacebarHooks(prod) && needsActivateHook(prod) && !needsSessionBundleHook(prod))

        val onStart = dexVoidMethod("Lfhv;", "f", listOf("Lyvx;"), 6); val onStop = dexVoidMethod("Lfhv;", "fH", emptyList(), 6)
        installVoiceStartKeyboardSyncHook(VoiceLifecycleTargets(onStart, onStop))
        assertEquals(2, onStart.insns.size); assertEquals(Opcode.INVOKE_STATIC_RANGE, onStart.insns[0].opcode)
        assertEquals(TEXT_PIPELINE_TYPE, onStart.insns[0].methodRefOrNull!!.definingClass); assertEquals("onVoiceStart", onStart.insns[0].methodRefOrNull!!.name)
        assertEquals(1, onStop.insns.size)
    }

    @Test
    fun agenticCtorStartupHookFailsClosedWithoutSuperInit() {
        val cls = dexMutableClass("Lfhv;", superClass = "Ladbc;", methods = listOf(dexMethod("Lfhv;", "<init>", listOf(TYPE_CONTEXT), "V", DEX_PUB_CTOR, regs = 4)))
        assertPatchThrows("Missing super.<init> must fail closed with PatchException") { installAgenticCtorStartupHook(AgenticExtensionTargets(cls, cls.methods.single(), 1)) }
    }

    @Test
    fun ramblerAutoStopDirectInvokeUsesRangeAboveSixteenRegistersAndFailsClosedBelowParamWords() {
        fun t(regs: Int) = dexMethod("Lkrm;", "e", listOf("I"), "V", DEX_PUB, regs = regs)
        assertEquals("invoke-direct {p0, p1}, Lkrm;->morpheRamblerAutoStopLevel(I)V", buildAutoStopDirectInvoke(t(16), "morpheRamblerAutoStopLevel", listOf("I")))
        assertEquals("invoke-direct/range {p0 .. p1}, Lkrm;->morpheRamblerAutoStopLevel(I)V", buildAutoStopDirectInvoke(t(17), "morpheRamblerAutoStopLevel", listOf("I")))
        assertPatchThrows("registerCount < paramWords must fail closed with PatchException") { buildAutoStopDirectInvoke(t(1), "morpheRamblerAutoStopLevel", listOf("I")) }
    }

    @Test
    fun voiceOrbComputeInsetsHookCoversEveryReturnVoidPreservesBranchesIsIdempotentAndRangeSafe() {
        val param = listOf("Landroid/inputmethodservice/InputMethodService\$Insets;")
        val computeInsets = dexMethod("Lphr;", "onComputeInsets", param, "V", DEX_PUB_FINAL, impl = dexImpl(21, const4Insn(0, 0), ifEqzInsn(0, 3), retVoidInsn(), const4Insn(1, 1), ifEqzInsn(1, 3), const4Insn(2, 2), retVoidInsn()))
        repeat(2) { installVoiceOrbComputeInsetsHook(computeInsets) }
        val insns = computeInsets.insns
        val hookIdx = insns.indices.filter { insns[it].methodRefIf(VOICE_ORB_RUNTIME_TYPE, "adjustComputeInsets") != null }
        assertEquals("Expected exactly 2 adjustComputeInsets hooks (one per return-void)", 2, hookIdx.size)
        for (i in hookIdx) {
            assertEquals(Opcode.INVOKE_STATIC_RANGE, insns[i].opcode)
            (insns[i] as RegisterRangeInstruction).also { assertEquals(19, it.startRegister); assertEquals(2, it.registerCount) }
            assertEquals("Each adjustComputeInsets call must be immediately followed by return-void", Opcode.RETURN_VOID, insns[i + 1].opcode)
        }
        val secondBranch = insns.filter { it.opcode == Opcode.IF_EQZ }[1] as BuilderOffsetInstruction
        assertEquals("Branch targeting return-void must land on adjustComputeInsets, not skip over it", (insns[hookIdx[1]] as BuilderInstruction).location.codeAddress, secondBranch.target.location.codeAddress)
        dexVerifyBranches(dexMutableClass("Lphr;", superClass = "Landroid/inputmethodservice/InputMethodService;", methods = listOf(computeInsets)))
        assertPatchThrows("onComputeInsets with registerCount < 2 must fail closed") { installVoiceOrbComputeInsetsHook(dexMethod("Lphr;", "onComputeInsets", param, "V", DEX_PUB, regs = 1)) }
    }

    @Test
    fun voiceOrbConfigurationChangedHookPrependsRangeInvokeAtEntryAndIsIdempotent() {
        val param = listOf("Landroid/content/res/Configuration;")
        val m = dexMethod("Lphr;", "onConfigurationChanged", param, "V", DEX_PUB, regs = 19)
        repeat(2) { installVoiceOrbConfigurationChangedHook(m) }
        val insns = m.insns
        assertEquals(2, insns.size); assertEquals(Opcode.INVOKE_STATIC_RANGE, insns[0].opcode)
        (insns[0] as RegisterRangeInstruction).also { assertEquals(17, it.startRegister); assertEquals(2, it.registerCount) }
        insns[0].methodRefOrNull!!.also {
            assertEquals(VOICE_ORB_RUNTIME_TYPE, it.definingClass); assertEquals("onConfigurationChanged", it.name)
            assertEquals(listOf(TYPE_OBJECT, "Landroid/content/res/Configuration;"), it.parameterTypes.map { p -> p.toString() }); assertEquals("V", it.returnType)
        }
        assertPatchThrows("onConfigurationChanged with registerCount < 2 must fail closed") { installVoiceOrbConfigurationChangedHook(dexMethod("Lphr;", "onConfigurationChanged", param, "V", DEX_PUB, regs = 1)) }
    }

    @Test
    fun floatingBottomBarSuppressionHookPrependsGuardWithExactSmaliAndIsIdempotent() {
        val m = dexMethod("Lfln;", "g", emptyList(), "Lqcl;", DEX_PUB_STATIC, 1, smali = "invoke-static {}, Lmsg;->x()Z\nmove-result v0\nif-eqz v0, :widget\nsget-object v0, Lqcl;->a:Lqcl;\nreturn-object v0\n:widget\nsget-object v0, Lqcl;->d:Lqcl;\nreturn-object v0")
        repeat(2) { installFloatingBottomBarSuppressionHook(m, "Lqcl;", "a") }
        val insns = m.insns
        assertEquals(12, insns.size); assertEquals(Opcode.INVOKE_STATIC, insns[0].opcode)
        insns[0].methodRefOrNull!!.also {
            assertEquals(VOICE_ORB_RUNTIME_TYPE, it.definingClass); assertEquals("isFloatingModeActive", it.name)
            assertEquals(emptyList<String>(), it.parameterTypes.map { p -> p.toString() }); assertEquals("Z", it.returnType)
        }
        assertEquals(Opcode.MOVE_RESULT, insns[1].opcode); assertEquals(0, (insns[1] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.IF_EQZ, insns[2].opcode)
        assertEquals("Guard branch must jump straight to original first instruction (Lmsg;->x()Z)", (insns[5] as BuilderInstruction).location.codeAddress, (insns[2] as BuilderOffsetInstruction).target.location.codeAddress)
        assertEquals(Opcode.SGET_OBJECT, insns[3].opcode)
        insns[3].fieldRefOrNull!!.also { assertEquals("Lqcl;", it.definingClass); assertEquals("a", it.name); assertEquals("Lqcl;", it.type) }
        assertEquals(Opcode.RETURN_OBJECT, insns[4].opcode)
        dexSerialize(dexMutableClass("Lfln;", methods = listOf(m)))
        assertPatchThrows("Non-static mode selector must fail closed") { installFloatingBottomBarSuppressionHook(dexMethod("Lfln;", "g", emptyList(), "Lqcl;", DEX_PUB, impl = dexImpl(1, retObjInsn(0))), "Lqcl;", "a") }
    }

    @Test
    fun resolveVoiceOrbTargetsResolvesAllHooksAndDefaultRamblerUiManagerAndFailsClosed() {
        val imeService = dexClass("Lalt/ImeSvc;", DEX_PUB, "Landroid/inputmethodservice/InputMethodService;", fields = listOf(dexField("Lalt/ImeSvc;", "iv", TYPE_INPUT_VIEW)), methods = listOf(
            dexMethod("Lalt/ImeSvc;", "onComputeInsets", listOf("Landroid/inputmethodservice/InputMethodService\$Insets;"), "V", DEX_PUB, 4, smali = "const/4 v0, 0x0\niput v0, p1, Landroid/inputmethodservice/InputMethodService${'$'}Insets;->visibleTopInsets:I\nreturn-void"),
            dexVoidMethod("Lalt/ImeSvc;", "onConfigurationChanged", listOf("Landroid/content/res/Configuration;"), 3, smali = "return-void"),
        ))
        val switchSrc = dexEnumClass("Lalt/SrcEnum;", "u" to "UNSPECIFIED", "lp" to "LANGUAGE_PICKER")
        val enabledEntries = dexClass("Lalt/EnabledEntries;", methods = listOf(
            dexMethod("Lalt/EnabledEntries;", "getDumpableTag", emptyList(), TYPE_STRING, DEX_PUB, 2, smali = "const-string v0, \"EnabledInputMethodEntriesNotification\"\nreturn-object v0"),
            dexMethod("Lalt/EnabledEntries;", "readAll", emptyList(), "Ljava/util/List;", DEX_PUB_STATIC, 1, smali = "const/4 v0, 0x0\nreturn-object v0"),
        ))
        val imeMgr = dexClass("Lalt/ImeMgr;", methods = listOf(
            dexMethod("Lalt/ImeMgr;", "getDumpableTag", emptyList(), TYPE_STRING, DEX_PUB, 2, smali = "const-string v0, \"InputMethodEntryManager\"\nreturn-object v0"),
            dexMethod("Lalt/ImeMgr;", "getInst", listOf(TYPE_CONTEXT), "Lalt/ImeMgr;", DEX_PUB_STATIC, 2, smali = "const/4 v0, 0x0\nreturn-object v0"),
            dexMethod("Lalt/ImeMgr;", "curEntry", emptyList(), "Lalt/Entry;", DEX_PUB, 2, smali = "const/4 v0, 0x0\nreturn-object v0"),
            dexMethod("Lalt/ImeMgr;", "swEntry", listOf("Lalt/Entry;", "Lalt/SrcEnum;"), "V", DEX_PUB, 4, smali = "const-string v0, \"setCurrentInputMethodEntry\"\ninvoke-static {}, Lalt/EnabledEntries;->readAll()Ljava/util/List;\nreturn-void"),
        ))
        val modeEnum = dexEnumClass("Lalt/AccMode;", "vMode" to "VOICE")
        val accNotif = dexClass("Lalt/AccNotif;", methods = listOf(
            dexMethod("Lalt/AccNotif;", "getDumpableTag", emptyList(), TYPE_STRING, DEX_PUB, 2, smali = "const-string v0, \"AccessoryInputModeNotification\"\nreturn-object v0"),
            dexMethod("Lalt/AccNotif;", "isVk", emptyList(), "Z", DEX_PUB_STATIC, 1, smali = "const/4 v0, 0x1\nreturn v0"),
            dexMethod("Lalt/AccNotif;", "startMode", listOf("Lalt/AccMode;", "Z"), "V", DEX_PUB_STATIC, 3, smali = "const-string v0, \"AccessoryInputModeNotification.notifyStartMode->NotificationCenter.notify\"\nreturn-void"),
            dexMethod("Lalt/AccNotif;", "endModes", listOf("[Lalt/AccMode;"), "V", DEX_PUB_STATIC, 2, smali = "const-string v0, \"AccessoryInputModeNotification.notifyEndMode->NotificationCenter.notify\"\nreturn-void"),
            dexMethod("Lalt/AccNotif;", "openVoice", emptyList(), "V", DEX_PUB_STATIC, 2, smali = "sget-object v0, Lalt/AccMode;->vMode:Lalt/AccMode;\nconst/4 v1, 0x0\ninvoke-static {v0, v1}, Lalt/AccNotif;->startMode(Lalt/AccMode;Z)V\nreturn-void"),
            dexMethod("Lalt/AccNotif;", "closeVoice", emptyList(), "V", DEX_PUB_STATIC, 3, smali = "const/4 v0, 0x1\nnew-array v0, v0, [Lalt/AccMode;\nconst/4 v1, 0x0\nsget-object v2, Lalt/AccMode;->vMode:Lalt/AccMode;\naput-object v2, v0, v1\ninvoke-static {v0}, Lalt/AccNotif;->endModes([Lalt/AccMode;)V\nreturn-void"),
        ))
        val viewAreaEnum = dexEnumClass("Lalt/ViewArea;", "vkArea" to "HEADER", "widArea" to "WIDGET")
        fun makeUiMgr(modeSmali: String?) = dexClass("Lalt/UiMgr;", methods = listOfNotNull(
            dexMethod("Lalt/UiMgr;", "<clinit>", flags = DEX_STATIC_CTOR, regs = 1, smali = "const-string v0, \"com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/DefaultRamblerUiManager\"\nreturn-void"),
            modeSmali?.let { dexMethod("Lalt/UiMgr;", "pickArea", emptyList(), "Lalt/ViewArea;", DEX_PUB_STATIC, 1, smali = it) },
        ))
        fun runResolver(classes: List<com.android.tools.smali.dexlib2.iface.ClassDef>): VoiceOrbTargets {
            val byType = classes.associateBy { it.type }
            return RamblerDynamicResolver.resolveVoiceOrbTargets({ block -> classes.forEach(block) }, { byType[it] }, dexLookup(classes))
        }

        val base = listOf(imeService, switchSrc, enabledEntries, imeMgr, modeEnum, accNotif, viewAreaEnum)
        val eqz = runResolver(base + makeUiMgr("invoke-static {}, Lalt/AccNotif;->isVk()Z\nmove-result v0\nif-eqz v0, :widget\nsget-object v0, Lalt/ViewArea;->vkArea:Lalt/ViewArea;\nreturn-object v0\n:widget\nsget-object v0, Lalt/ViewArea;->widArea:Lalt/ViewArea;\nreturn-object v0"))
        assertEquals(
            listOf("Lalt/ImeSvc;", "onComputeInsets", "onConfigurationChanged", "alt.ImeMgr", "getInst", "curEntry", "swEntry", "alt.EnabledEntries", "readAll", "alt.SrcEnum", "lp", "alt.AccNotif", "openVoice", "closeVoice", "Lalt/UiMgr;", "pickArea", "Lalt/ViewArea;", "vkArea"),
            listOf(eqz.computeInsetsMethod.definingClass, eqz.computeInsetsMethod.name, eqz.configurationChangedMethod?.name, eqz.imeManagerClass, eqz.imeManagerGetInstance, eqz.imeManagerGetCurrent, eqz.imeManagerSwitch, eqz.enabledEntriesClass, eqz.enabledEntriesMethod, eqz.switchSourceClass, eqz.switchSourceField, eqz.nativeToolbarClass, eqz.nativeToolbarOpen, eqz.nativeToolbarClose, eqz.ramblerUiModeSelectMethod?.definingClass, eqz.ramblerUiModeSelectMethod?.name, eqz.ramblerUiVkAreaEnumType, eqz.ramblerUiVkAreaEnumField),
        )
        val nez = runResolver(base + makeUiMgr("invoke-static {}, Lalt/AccNotif;->isVk()Z\nmove-result v0\nif-nez v0, :vk\nsget-object v0, Lalt/ViewArea;->widArea:Lalt/ViewArea;\nreturn-object v0\n:vk\nsget-object v0, Lalt/ViewArea;->vkArea:Lalt/ViewArea;\nreturn-object v0"))
        assertEquals(listOf("pickArea", "Lalt/ViewArea;", "vkArea"), listOf(nez.ramblerUiModeSelectMethod?.name, nez.ramblerUiVkAreaEnumType, nez.ramblerUiVkAreaEnumField))
        val minimal = runResolver(base)
        assertEquals(listOf(null, null, null), listOf(minimal.ramblerUiModeSelectMethod, minimal.ramblerUiVkAreaEnumType, minimal.ramblerUiVkAreaEnumField))
        assertPatchThrows("DefaultRamblerUiManager present without valid mode selector must fail closed") { runResolver(base + makeUiMgr(null)) }
    }

    @Test
    fun accessPointsPanelCompactHookPrependsRangeInvokeAtEntryAndIsIdempotent() {
        val panelType = "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanel;"
        val onMeasure = dexMethod(panelType, "onMeasure", listOf("I", "I"), "V", DEX_PROT or DEX_FINAL, regs = 30)
        repeat(2) { installAccessPointsPanelCompactHook(onMeasure) }
        val insns = onMeasure.insns
        assertEquals(2, insns.size); assertEquals(Opcode.INVOKE_STATIC_RANGE, insns[0].opcode)
        (insns[0] as RegisterRangeInstruction).also { assertEquals(27, it.startRegister); assertEquals(1, it.registerCount) }
        insns[0].methodRefOrNull!!.also {
            assertEquals(VOICE_ORB_RUNTIME_TYPE, it.definingClass); assertEquals("compactLegacyAccessPointsPanel", it.name)
            assertEquals(listOf("Landroid/view/ViewGroup;"), it.parameterTypes.map { p -> p.toString() }); assertEquals("V", it.returnType)
        }
        dexSerialize(dexMutableClass(panelType, superClass = "Landroid/view/ViewGroup;", methods = listOf(onMeasure)))
        assertPatchThrows("onMeasure with registerCount < 3 must fail closed") { installAccessPointsPanelCompactHook(dexMethod(panelType, "onMeasure", listOf("I", "I"), "V", DEX_PROT, regs = 2)) }
    }

    @Test
    fun voiceOrbStandaloneGatingAndCombinedZeroDoubleHooking() {
        val voiceOrbOnly = setOf(RamblerFeature.VOICE_ORB)
        assertTrue(needsFlagHook(voiceOrbOnly) && needsAccessPointHooks(voiceOrbOnly) && needsInputViewLifecycleHooks(voiceOrbOnly) && needsWaveformAudioFeedHooks(voiceOrbOnly))
        assertFalse("Standalone VOICE_ORB must not force Spacebar long-press hooks", needsProductivityAccessPointAndSpacebarHooks(voiceOrbOnly))
        assertFalse(needsSessionBundleHook(voiceOrbOnly) || needsActivateHook(voiceOrbOnly) || needsVoiceStartKeyboardSyncHook(voiceOrbOnly))
        assertTrue(needsWaveformAudioFeedHooks(setOf(RamblerFeature.WAVEFORM)) && !needsInputViewLifecycleHooks(setOf(RamblerFeature.WAVEFORM)) && !needsAccessPointHooks(setOf(RamblerFeature.WAVEFORM)) && !needsFlagHook(setOf(RamblerFeature.WAVEFORM)))
        assertTrue(needsAccessPointHooks(setOf(RamblerFeature.PRODUCTIVITY_TOOLS)) && needsProductivityAccessPointAndSpacebarHooks(setOf(RamblerFeature.PRODUCTIVITY_TOOLS)) && !needsWaveformAudioFeedHooks(setOf(RamblerFeature.PRODUCTIVITY_TOOLS)) && !needsInputViewLifecycleHooks(setOf(RamblerFeature.PRODUCTIVITY_TOOLS)))
        assertTrue(needsInputViewLifecycleHooks(setOf(RamblerFeature.AT_MENTION_SUGGESTIONS)) && !needsAccessPointHooks(setOf(RamblerFeature.AT_MENTION_SUGGESTIONS)) && !needsWaveformAudioFeedHooks(setOf(RamblerFeature.AT_MENTION_SUGGESTIONS)))
        val combined = setOf(RamblerFeature.VOICE_ORB, RamblerFeature.WAVEFORM, RamblerFeature.PRODUCTIVITY_TOOLS, RamblerFeature.AT_MENTION_SUGGESTIONS)
        assertTrue(needsFlagHook(combined) && needsAccessPointHooks(combined) && needsProductivityAccessPointAndSpacebarHooks(combined) && needsInputViewLifecycleHooks(combined) && needsWaveformAudioFeedHooks(combined))

        val drawableClass = dexMutableClass("Lfkl;", superClass = "Landroid/graphics/drawable/Drawable;")
        fun makeWfTargets(speechRegs: Int) = WaveformTargets(
            "Lfkm;", drawableClass, dexVoidMethod("Lfkl;", "draw", listOf(TYPE_CANVAS), 4), dexVoidMethod("Lflb;", "attach", listOf(TYPE_VIEW, "Lfkl;"), 5),
            dexVoidMethod("Lflb;", "speechLevel", listOf("I", "Lfkl;", TYPE_VIEW), speechRegs, isStatic = true),
            "e", "h", "l", "i", "j", "o", "Lflb;", "e",
            dexVoidMethod("Lflb;", "start", emptyList(), 3), dexVoidMethod("Lflb;", "level", listOf("I"), 18),
            dexVoidMethod("Lflb;", "processing", emptyList(), 18), dexVoidMethod("Lflb;", "done", emptyList(), 18), dexVoidMethod("Lflb;", "i", listOf("Z"), 6),
        )
        fun assertWfCounts(t: WaveformTargets) {
            assertEquals(1, countMethodCalls(t.speechLevelMethod, WAVEFORM_RUNTIME_TYPE, "onSpeechLevel"))
            mapOf(t.legacyStartMethod to "onSessionStart", t.legacyLevelMethod to "onListeningLevel", t.legacyProcessingMethod to "onProcessing", t.legacyDoneMethod to "onStop", t.legacyCloseMethod to "onStop")
                .forEach { (m, name) -> assertEquals(1, countMethodCalls(m, LEGACY_WAVEFORM_RUNTIME_TYPE, name)) }
        }
        val wfTargets = makeWfTargets(5).apply {
            speechLevelMethod.addInstructions(0, "invoke-static {p0, p1, p2}, $WAVEFORM_RUNTIME_TYPE->onSpeechLevel(ILandroid/graphics/drawable/Drawable;Landroid/view/View;)V")
            legacyStartMethod.addInstructions(0, "invoke-static {}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onSessionStart()V")
            legacyLevelMethod.addInstructions(0, "invoke-static/range {p0 .. p1}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onListeningLevel(Ljava/lang/Object;I)V")
            legacyProcessingMethod.addInstructions(0, "invoke-static/range {p0 .. p0}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onProcessing(Ljava/lang/Object;)V")
            legacyDoneMethod.addInstructions(0, "invoke-static/range {p0 .. p0}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onStop(Ljava/lang/Object;)V")
        }
        repeat(2) { installWaveformAudioFeedHooks(wfTargets) }; assertWfCounts(wfTargets)
        val standaloneWf = makeWfTargets(18).also(::installWaveformAudioFeedHooks).also(::assertWfCounts)
        assertEquals(1, standaloneWf.drawMethod.insns.size); assertEquals(1, standaloneWf.attachMethod.insns.size)

        val ime = dexMutableClass("Lphr;", superClass = "Landroid/inputmethodservice/InputMethodService;", methods = listOf(
            dexVoidMethod("Lphr;", "onStartInputView", listOf(TYPE_EDITOR_INFO, "Z"), 24),
            dexVoidMethod("Lphr;", "onUpdateSelection", listOf("I", "I", "I", "I", "I", "I"), 8),
            dexVoidMethod("Lphr;", "onViewClicked", listOf("Z"), 3),
            dexMethod("Lphr;", "onShowInputRequested", listOf("I", "Z"), "Z", DEX_PUB, impl = dexImpl(7, const4Insn(0, 1), retInsn(0))),
            dexVoidMethod("Lphr;", "onWindowHidden", emptyList(), 4), dexVoidMethod("Lphr;", "onFinishInputView", listOf("Z"), 13),
        ))
        installInputViewLifecycleHooksOnClass(ime); installAtMentionLifecycleHooksOnClass(ime, "Lphr;->i:$TYPE_INPUT_VIEW"); installInputViewLifecycleHooksOnClass(ime)
        fun imeM(n: String) = ime.methods.single { it.name == n }
        listOf(
            Triple("onStartInputView", AT_MENTION_STRIP_RUNTIME_TYPE, "onInputViewStarted"),
            Triple("onUpdateSelection", "Lphr;", "ramblerBanglaVoiceOrbSelection"), Triple("onUpdateSelection", "Lphr;", "ramblerBanglaAtMentionSelection"),
            Triple("onViewClicked", "Lphr;", "ramblerBanglaVoiceOrbViewClicked"), Triple("onShowInputRequested", "Lphr;", "ramblerBanglaVoiceOrbShowRequested"),
            Triple("onWindowHidden", AT_MENTION_STRIP_RUNTIME_TYPE, "onInputWindowHidden"), Triple("onFinishInputView", AT_MENTION_STRIP_RUNTIME_TYPE, "onInputViewFinished"),
        ).forEach { (mName, owner, call) -> assertEquals(1, countMethodCalls(imeM(mName), owner, call)) }

        val agenticCls = dexMutableClass("Lfhv;", methods = listOf(dexMethod("Lfhv;", "<init>", listOf(TYPE_CONTEXT), "V", DEX_PUB_CTOR, regs = 6)))
        val agenticTargets = AgenticExtensionTargets(agenticCls, agenticCls.methods.single(), 1)
        val lpCls = dexMutableClass("Lpvd;", methods = listOf(
            dexMethod("Lpvd;", "m", listOf("Lohe;"), "Z", DEX_PUB, impl = dexImpl(4, const4Insn(0, 0), retInsn(0))),
            dexMethod("Lpvd;", "initState", listOf(TYPE_CONTEXT, TYPE_EDITOR_INFO), "J", DEX_PUB, impl = dexImpl(5, constWideInsn(0, 0x10000000000L), retWideInsn(0))),
        ))
        val spTargets = SpacebarTriggerTargets(lpCls, lpCls.methods.single { it.name == "m" }, lpCls.methods.single { it.name == "initState" }, null, null, "g", "a", "c", "e", "ac", "ag", "C", "fhv", "c", "h")
        installAgenticExtensionCaptureHook(agenticTargets); repeat(2) { installSpacebarTriggerHooks(agenticTargets, spTargets) }
        assertEquals(1, countMethodCalls(agenticTargets.contextConstructor, SPACEBAR_TRIGGER_TYPE, "onAgenticExtensionCreated"))
        assertEquals(1, countMethodCalls(spTargets.consumeEventMethod, SPACEBAR_TRIGGER_TYPE, "maybeHandleSpaceLongPress"))

        val stdWfTargets = WaveformTargets(
            "Lfkm;", drawableClass, dexVoidMethod("Lfkl;", "draw", listOf(TYPE_CANVAS), 4), dexVoidMethod("Lflb;", "attach", listOf(TYPE_VIEW, "Lfkl;"), 5),
            dexVoidMethod("Lflb;", "speechLevel", listOf("I", "Lfkl;", TYPE_VIEW), 6, isStatic = true),
            "e", "h", "l", "i", "j", "o", "Lflb;", "e",
            dexVoidMethod("Lflb;", "start", emptyList(), 3), dexVoidMethod("Lflb;", "level", listOf("I"), 5),
            dexVoidMethod("Lflb;", "processing", emptyList(), 5), dexVoidMethod("Lflb;", "done", emptyList(), 5), dexVoidMethod("Lflb;", "i", listOf("Z"), 6),
            dexVoidMethod("Lknm;", "q", listOf(TYPE_CONTEXT, "I", "Z", TYPE_RUNNABLE), 18),
            dexVoidMethod("Lknm;", "m", listOf("I"), 18),
            dexVoidMethod("Lknm;", "c", listOf("Z", "Z"), 18),
            dexVoidMethod("Lknm;", "j", emptyList(), 18),
        )
        repeat(2) { installStandardVoiceWaveformHooks(stdWfTargets) }
        assertEquals(1, countMethodCalls(stdWfTargets.standardVoiceStartMethod!!, STANDARD_WAVEFORM_HOST_TYPE, "onStandardVoiceStart"))
        assertEquals(1, countMethodCalls(stdWfTargets.standardVoiceLevelMethod!!, STANDARD_WAVEFORM_HOST_TYPE, "onStandardSpeechLevel"))
        assertEquals(1, countMethodCalls(stdWfTargets.standardVoiceStopMethod!!, STANDARD_WAVEFORM_HOST_TYPE, "onStandardVoiceStop"))
        assertEquals(1, countMethodCalls(stdWfTargets.standardVoiceDestroyMethod!!, STANDARD_WAVEFORM_HOST_TYPE, "onStandardVoiceStop"))

        val baseApp = dexMutableClass("Leux;", superClass = "Landroid/app/Application;", methods = listOf(dexVoidMethod("Leux;", "onCreate", emptyList(), 2)))
        val hiltApp = dexMutableClass("Lcom/google/android/apps/inputmethod/latin/HiltLatinApp;", superClass = "Leux;")
        val byType = mapOf(baseApp.type to baseApp, hiltApp.type to hiltApp)
        val mutables = mapOf(baseApp.type to baseApp, hiltApp.type to hiltApp)
        repeat(2) { installXmlCacheGuardHook(byType) { mutables.getValue(it) } }
        assertEquals(1, countMethodCalls(baseApp.methods.single(), XML_CACHE_GUARD_TYPE, "maybePurgeStaleCaches"))
    }

    @Test
    fun dynamicConfigClinitWritesVoiceOrbFlagAndResolvedOrDefaultBindings() {
        val dummyInsets = dexMethod("Lphr;", "onComputeInsets", listOf("Landroid/inputmethodservice/InputMethodService\$Insets;"), "V", DEX_PUB, regs = 2)
        runClinitConfig(
            RamblerPatchRunState().apply {
                selectedFeatures.add(RamblerFeature.VOICE_ORB)
                voiceOrbTargets = VoiceOrbTargets(dummyInsets, null, null, "aaa", "getI", "curE", "swE", "bbb", "enM", "ccc", "srcF", "ddd", "openV", "closeV")
            },
            expectedStrings = mapOf(
                "VOICE_ORB_IME_MANAGER_CLASS" to "aaa", "VOICE_ORB_IME_MANAGER_GET_INSTANCE_METHOD" to "getI",
                "VOICE_ORB_IME_MANAGER_GET_CURRENT_METHOD" to "curE", "VOICE_ORB_IME_MANAGER_SWITCH_METHOD" to "swE",
                "VOICE_ORB_ENABLED_ENTRIES_CLASS" to "bbb", "VOICE_ORB_ENABLED_ENTRIES_METHOD" to "enM",
                "VOICE_ORB_SWITCH_SOURCE_CLASS" to "ccc", "VOICE_ORB_SWITCH_SOURCE_FIELD" to "srcF",
                "VOICE_ORB_NATIVE_TOOLBAR_CLASS" to "ddd", "VOICE_ORB_NATIVE_TOOLBAR_OPEN_METHOD" to "openV", "VOICE_ORB_NATIVE_TOOLBAR_CLOSE_METHOD" to "closeV",
            ),
            expectedBools = mapOf("FEATURE_VOICE_ORB" to true),
        )
        runClinitConfig(
            RamblerPatchRunState().apply { selectedFeatures.add(RamblerFeature.WAVEFORM) },
            expectedStrings = mapOf(
                "VOICE_ORB_IME_MANAGER_CLASS" to "pga", "VOICE_ORB_IME_MANAGER_GET_INSTANCE_METHOD" to "F",
                "VOICE_ORB_IME_MANAGER_GET_CURRENT_METHOD" to "C", "VOICE_ORB_IME_MANAGER_SWITCH_METHOD" to "l",
                "VOICE_ORB_ENABLED_ENTRIES_CLASS" to "peu", "VOICE_ORB_ENABLED_ENTRIES_METHOD" to "a",
                "VOICE_ORB_SWITCH_SOURCE_CLASS" to "pfi", "VOICE_ORB_SWITCH_SOURCE_FIELD" to "c",
                "VOICE_ORB_NATIVE_TOOLBAR_CLASS" to "msg", "VOICE_ORB_NATIVE_TOOLBAR_OPEN_METHOD" to "p", "VOICE_ORB_NATIVE_TOOLBAR_CLOSE_METHOD" to "k",
            ),
            expectedBools = mapOf("FEATURE_VOICE_ORB" to false),
        )
    }

    @Test
    fun dynamicResolverFindsEnumFieldByNameAcrossEnumInitAndInvokeRange() {
        val clinit = dexMethod("Lpfi;", "<clinit>", flags = DEX_STATIC_CTOR, regs = 20, smali = "const-string v1, \"LANGUAGE_PICKER\"\nconst/4 v1, 0x0\nnew-instance v0, Lpfi;\nconst/4 v2, 0x0\ninvoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V\nsput-object v0, Lpfi;->a:Lpfi;\nnew-instance v16, Lpfi;\nconst-string v17, \"LANGUAGE_PICKER\"\nconst/16 v18, 0x2\ninvoke-direct/range {v16 .. v18}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V\nsput-object v16, Lpfi;->c:Lpfi;\nreturn-void")
        val enumDef = dexClass("Lpfi;", DEX_PUB_ENUM, TYPE_ENUM, methods = listOf(clinit))
        assertEquals("c", RamblerDynamicResolver.findEnumFieldByName(enumDef, "LANGUAGE_PICKER"))
        assertEquals(null, RamblerDynamicResolver.findEnumFieldByName(enumDef, "NON_EXISTENT"))
    }

    @Test
    fun nativeVoiceToolbarRamblerFixInsertsGuardIsIdempotentAndValidatesBranches() {
        val listener = dexMethod(
            "Lkrt;", "gi", listOf("Lqch;", "Lqcl;", TYPE_VIEW), "V", DEX_PUB, 7, withLabels = true,
            smali = "iget v4, p0, Lkrt;->cid:I\niget-object v3, p0, Lkrt;->a:Lkru;\nconst/4 v0, 0x0\nif-eqz v4, :header\ninvoke-static {}, Lmsg;->a()Lmqz;\nmove-result-object v4\niget-object v1, v3, Lkru;->d:Lmqz;\nsget-object v2, Lmqz;->c:Lmqz;\nif-ne v1, v2, :skip\nif-eq v4, v2, :skip\nif-eqz v4, :skip\nconst/4 v4, 0x0\niput-object v4, v3, Lkru;->d:Lmqz;\ninvoke-virtual {v3}, Lkru;->stopVoice()V\nreturn-void\n:skip\niget-boolean v1, v3, Lkru;->e:Z\nreturn-void\n:header\niput-boolean v0, v3, Lkru;->h:Z\nreturn-void",
        )
        val targets = NativeVoiceToolbarRamblerFixTargets(listener, 11, 15, 4, 1, 3, 2, "Lmqz;", "d", "Lkru;", "d")
        installNativeVoiceToolbarRamblerFixHook(targets)
        val countAfterFirst = listener.insns.size
        installNativeVoiceToolbarRamblerFixHook(targets)
        val insns = listener.insns
        assertEquals("Second installNativeVoiceToolbarRamblerFixHook call must be a no-op", countAfterFirst, insns.size)
        val sgetIdx = insns.indexOfFirst { it.fieldRefIf(Opcode.SGET_OBJECT, "Lmqz;", name = "d") != null }.also { assertEquals(11, it) }
        assertEquals(listOf(Opcode.IF_NE, Opcode.IPUT_OBJECT, Opcode.GOTO_16), listOf(insns[sgetIdx + 1].opcode, insns[sgetIdx + 2].opcode, insns[sgetIdx + 3].opcode))
        val addrs = insns.buildCodeAddresses(); val valid = addrs.toSet()
        insns.forEachIndexed { idx, insn -> if (insn is OffsetInstruction) { assertTrue("Branch offset must be non-zero at $idx", insn.codeOffset != 0); assertTrue("Branch target at $idx must land on valid instruction address", (addrs[idx] + insn.codeOffset) in valid) } }
        val gotoTarget = insns[insns.resolveBranchTargetIndex(addrs, sgetIdx + 3)!!].fieldRefOrNull
        assertEquals("Lkru;", gotoTarget?.definingClass); assertEquals("e", gotoTarget?.name)
        assertEquals(Opcode.CONST_4, insns[insns.resolveBranchTargetIndex(addrs, sgetIdx + 1)!!].opcode)
        val headerTarget = insns[insns.resolveBranchTargetIndex(addrs, 3)!!].fieldRefOrNull
        assertEquals("Lkru;", headerTarget?.definingClass); assertEquals("h", headerTarget?.name)
        assertPatchThrows("Colliding scratch register must throw PatchException") { installNativeVoiceToolbarRamblerFixHook(targets.copy(startedRegister = targets.currentModeRegister)) }
    }

    @Test
    fun rowSwipeUndoHooksCaptureUndoExtensionWrapDispatchTouchIdempotentlyAndRewriteConfig() {
        val undoExt = dexMutableClass("Lryr;", methods = listOf(dexMethod("Lryr;", "<init>", listOf("Lqec;"), "V", DEX_PUB_CTOR, 3, smali = "invoke-direct {p0}, Ljava/lang/Object;-><init>()V\nreturn-void")))
        val skv = dexMutableClass(TYPE_SOFT_KEYBOARD_VIEW, superClass = "Landroid/widget/FrameLayout;", methods = listOf(dexMethod(TYPE_SOFT_KEYBOARD_VIEW, "dispatchTouchEvent", listOf(TYPE_MOTION_EVENT), "Z", DEX_PUB, 3, smali = "const/4 v0, 0x0\nreturn v0")))
        val targets = UndoExtensionTargets(undoExt, undoExt.methods.single { it.name == "<init>" }, "ryr", "c", "f", "u", "b", "b", "c", "d", skv)
        repeat(2) { installRowSwipeUndoHooks(targets) }
        assertEquals(1, countMethodCalls(undoExt.methods.single { it.name == "<init>" }, name = "onUndoExtensionCreated"))
        assertTrue(skv.methods.any { it.name == "morpheRamblerRowSwipeNextDispatchTouch" })
        val insns = skv.methods.single { it.name == "dispatchTouchEvent" }.insns
        val addrs = insns.buildCodeAddresses(); val branchIdx = insns.indexOfFirst { it.opcode == Opcode.IF_EQZ }
        assertTrue("Wrapper must contain if-eqz branch to next delegate", branchIdx >= 0)
        assertTrue("Wrapper branch offset must be non-zero", (insns[branchIdx] as OffsetInstruction).codeOffset > 0)
        assertEquals("morpheRamblerRowSwipeNextDispatchTouch", insns[insns.resolveBranchTargetIndex(addrs, branchIdx)!!].methodRefOrNull?.name)

        runClinitConfig(
            RamblerPatchRunState().apply {
                selectedFeatures.add(RamblerFeature.ROW_SWIPE_UNDO); rowSwipeTouchHookInstalled = true
                undoExtensionTargets = targets.copy(undoExtensionClassName = "altUndo", undoStackFieldName = "st", undoSuspendedFieldName = "sp", undoStepMethodName = "go", undoStackGetRangeMethodName = "rg", undoRangeOlderFieldName = "ol", undoRangeNewerFieldName = "nw", undoRangeCurrentIdFieldName = "ci")
            },
            expectedStrings = mapOf(
                "UNDO_EXTENSION_CLASS" to "altUndo", "UNDO_EXTENSION_STACK_FIELD" to "st", "UNDO_EXTENSION_SUSPENDED_FIELD" to "sp",
                "UNDO_EXTENSION_STEP_METHOD" to "go", "UNDO_STACK_GET_RANGE_METHOD" to "rg", "UNDO_RANGE_OLDER_FIELD" to "ol",
                "UNDO_RANGE_NEWER_FIELD" to "nw", "UNDO_RANGE_CURRENT_ID_FIELD" to "ci",
            ),
            expectedBools = mapOf("FEATURE_ROW_SWIPE_UNDO" to true),
        )
        val unCfg = dexConfigClass()
        rewriteDynamicConfigClinitOnClass(unCfg, RamblerPatchRunState().apply { selectedFeatures.add(RamblerFeature.ROW_SWIPE_UNDO); rowSwipeTouchHookInstalled = false })
        assertFalse("FEATURE_ROW_SWIPE_UNDO must remain false if touch hook was not installed", clinitAssignments(unCfg).second["FEATURE_ROW_SWIPE_UNDO"] == true)
    }

    @Test
    fun voiceToolbarParityHooksRedirectLaunchRestoreIdleAndRewriteDynamicConfig() {
        val launch = dexMethod("Lkrb;", "h", listOf(TYPE_STRING, "Ljava/util/function/Consumer;"), "V", DEX_PUB_STATIC, 7, smali = "const/16 v0, -10042\ninvoke-static {v0, v5}, Lohe;->e(ILjava/lang/Object;)Lohe;\nmove-result-object v5\ninvoke-interface {v6, v5}, Ljava/util/function/Consumer;->accept(Ljava/lang/Object;)V\nreturn-void")
        val idle = dexMethod("Lflw;", "c", emptyList(), "V", DEX_PUB, 4, withLabels = true, smali = "invoke-super {v3}, Lflb;->c()V\ninvoke-static {}, Lnca;->c()Z\nmove-result v0\nif-eqz v0, :done\nconst/4 v1, 0x0\n:done\nreturn-void")
        val parity = VoiceToolbarParityTargets(launch, 0, 0, 2, 5, "altSel", "selM", "srcF", "altAp", "apF", idle, "Lflb;", "g", "Lfkw;", "altMsg", "getM", "listF", "isR", "endR", "openV", "altEnum", "vF")
        installVoiceToolbarLaunchParityHook(parity)
        val launchCount = launch.insns.size
        installVoiceToolbarLaunchParityHook(parity)
        val launchInsns = launch.insns
        assertEquals(launchCount, launchInsns.size)
        assertEquals(1, launchInsns.indexOfFirst { it.methodRefIf(VOICE_TOOLBAR_RUNTIME_TYPE, "resolveLaunchVoiceKeyCode") != null })
        assertEquals(Opcode.MOVE_RESULT, launchInsns[2].opcode)
        assertEquals(5, launchInsns.indexOfFirst { it.methodRefIf(VOICE_TOOLBAR_RUNTIME_TYPE, "prepareLaunchEventForRamblerIfNeeded") != null })

        installWidgetRamblerIdleRestoreHook(parity)
        val idleCount = idle.insns.size
        installWidgetRamblerIdleRestoreHook(parity)
        val idleInsns = idle.insns
        assertEquals(idleCount, idleInsns.size)
        assertEquals(Opcode.IGET_OBJECT, idleInsns[0].opcode)
        assertEquals(VOICE_TOOLBAR_RUNTIME_TYPE, idleInsns[1].methodRefOrNull?.definingClass)
        assertEquals("capturePreIdleWidgetState", idleInsns[1].methodRefOrNull?.name)
        val eqzIdx = idleInsns.indexOfFirst { it.opcode == Opcode.IF_EQZ }.also { assertTrue(it >= 0) }
        val targetIdx = idleInsns.resolveBranchTargetIndex(idleInsns.buildCodeAddresses(), eqzIdx)!!
        assertEquals(VOICE_TOOLBAR_RUNTIME_TYPE, idleInsns[targetIdx].methodRefOrNull?.definingClass)
        assertEquals("restoreVoiceToolbarAfterRamblerIdle", idleInsns[targetIdx].methodRefOrNull?.name)
        assertEquals(Opcode.RETURN_VOID, idleInsns[targetIdx + 1].opcode)

        runClinitConfig(
            RamblerPatchRunState().apply { selectedFeatures.add(RamblerFeature.VOICE_ORB); voiceToolbarParityTargets = parity },
            expectedStrings = mapOf(
                "VOICE_TOOLBAR_RAMBLER_SELECTOR_CLASS" to "altSel", "VOICE_TOOLBAR_RAMBLER_SELECTOR_METHOD" to "selM",
                "VOICE_TOOLBAR_EVENT_SOURCE_FIELD" to "srcF", "VOICE_TOOLBAR_ACCESS_POINT_SOURCE_CLASS" to "altAp",
                "VOICE_TOOLBAR_ACCESS_POINT_SOURCE_FIELD" to "apF", "VOICE_TOOLBAR_MODE_NOTIFICATION_GET_METHOD" to "getM",
                "VOICE_TOOLBAR_MODE_NOTIFICATION_LIST_FIELD" to "listF", "VOICE_TOOLBAR_MODE_NOTIFICATION_IS_RAMBLER_METHOD" to "isR",
                "VOICE_TOOLBAR_MODE_NOTIFICATION_END_RAMBLER_METHOD" to "endR", "VOICE_TOOLBAR_MODE_ENUM_CLASS" to "altEnum",
                "VOICE_TOOLBAR_MODE_ENUM_VOICE_FIELD" to "vF", "VOICE_ORB_NATIVE_TOOLBAR_CLASS" to "altMsg", "VOICE_ORB_NATIVE_TOOLBAR_OPEN_METHOD" to "openV",
            ),
        )
        runClinitConfig(
            RamblerPatchRunState().apply { selectedFeatures.add(RamblerFeature.VOICE_ORB) },
            expectedStrings = mapOf(
                "VOICE_TOOLBAR_RAMBLER_SELECTOR_CLASS" to "nca", "VOICE_TOOLBAR_RAMBLER_SELECTOR_METHOD" to "b",
                "VOICE_TOOLBAR_EVENT_SOURCE_FIELD" to "l", "VOICE_TOOLBAR_ACCESS_POINT_SOURCE_CLASS" to "mua",
                "VOICE_TOOLBAR_ACCESS_POINT_SOURCE_FIELD" to "a", "VOICE_TOOLBAR_MODE_NOTIFICATION_GET_METHOD" to "d",
                "VOICE_TOOLBAR_MODE_NOTIFICATION_LIST_FIELD" to "a", "VOICE_TOOLBAR_MODE_NOTIFICATION_IS_RAMBLER_METHOD" to "t",
                "VOICE_TOOLBAR_MODE_NOTIFICATION_END_RAMBLER_METHOD" to "g", "VOICE_TOOLBAR_MODE_ENUM_CLASS" to "mqz", "VOICE_TOOLBAR_MODE_ENUM_VOICE_FIELD" to "c",
            ),
        )
    }

    @Test
    fun wave1BFeatureGatesAndVoiceLifecycleExtendedHooksWorkCleanly() {
        assertTrue(needsHiddenFlagOverrideTargets(setOf(RamblerFeature.PERSONAL_DICTIONARY)) && needsHiddenFlagOverrideTargets(setOf(RamblerFeature.CONTACT_NAMES)))
        assertTrue(needsFlagHook(setOf(RamblerFeature.CONTACT_NAMES)) && needsFlagHook(setOf(RamblerFeature.UNLIMITED_UNDO)) && needsFlagHook(setOf(RamblerFeature.UNLIMITED_TRANSLATE)) && needsFlagHook(setOf(RamblerFeature.SPELL_CHECKER_CHIPS)))
        fun stubVoid(cls: String, name: String, params: List<String>, regs: Int) = dexMethod(cls, name, params, "V", DEX_PUB, impl = dexImpl(regs, constStrInsn(0, "anchor"), retVoidInsn()))
        val onStart = stubVoid("Lfhv;", "f", listOf("Lyvx;"), 9); val onListenStop = stubVoid("Lfhv;", "fH", emptyList(), 9)
        val onVoiceStop = stubVoid("Lfhv;", "g", emptyList(), 9); val onVoiceError = stubVoid("Lfhv;", "h", listOf("I"), 9)
        val onAbort = stubVoid("Lfhv;", "i", emptyList(), 9); val soundPlay = stubVoid("Lshf;", "c", listOf("I"), 6)
        installVoiceLifecycleStatsHooks(VoiceLifecycleTargets(onStart, onListenStop, onVoiceStop, 0, null, onVoiceError, 0, null, onAbort, 0, soundPlay))
        assertTrue("onVoiceStop" in calledMethodNames(onVoiceStop) && "onVoiceAbort" in calledMethodNames(onAbort) && "shouldSuppressStockVoiceSound" in calledMethodNames(soundPlay))
        assertEquals(listOf("onVoiceErrorBegin", "onVoiceErrorInactive", "onVoiceErrorFinished"), calledMethodNames(onVoiceError))
    }

    @Test
    fun accessPointsVisibilityHookPassesThisAndVisibilityP2NotChangedViewP1() {
        val m = dexMethod("Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelV2;", "onVisibilityChanged", listOf(TYPE_VIEW, "I"), "V", DEX_PROT, regs = 3)
        assertTrue(installAccessPointsVisibilityHook(m))
        (m.insns.first() as FiveRegisterInstruction).also {
            assertEquals("onAccessPointsPanelVisibilityChanged", it.methodRefOrNull?.name); assertEquals(0, it.registerC); assertEquals(2, it.registerD)
        }
    }

    @Test
    fun translateKeyboardFilterHookMatchesLowercaseDexlib2InvokeOpcodeName() {
        val ref = dexMethodRef("Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;", "setInputType", listOf("I"))
        val m = dexMethod("Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;", "H", emptyList(), "V", DEX_PRIV_FINAL, impl = dexImpl(3, invokeVirtInsn(2, 2, ref = ref), retVoidInsn()))
        assertTrue(installTranslateKeyboardFilterHook(m))
        calledMethodNames(m).also { assertTrue("Expected isUnlimitedTranslateEnabled guard", "isUnlimitedTranslateEnabled" in it); assertTrue("Expected TextView.setFilters clear", "setFilters" in it) }
        assertFalse("Hook should be idempotent", installTranslateKeyboardFilterHook(m))
    }

    @Test
    fun bluetoothAudioHooksPatchAllFourTargetsIdempotently() {
        val startRef = dexMethodRef("Landroid/media/AudioRecord;", "startRecording")
        val postRef = dexMethodRef("Landroid/os/Handler;", "postDelayed", listOf(TYPE_RUNNABLE, "J"), "Z")
        val clearRef = dexMethodRef("Lps\$\$ExternalSyntheticApiModelOutline6;", "m", listOf("Landroid/media/AudioManager;"))
        val micCtor = dexMethod("Laaxf;", "<init>", emptyList(), "V", DEX_PUB_CTOR, impl = dexImpl(4, invokeVirtInsn(1, 1, ref = startRef), retVoidInsn()))
        val utilsCls = dexMutableClass("Ltgq;", DEX_PUB_FINAL, methods = listOf(dexMethod("Ltgq;", "b", listOf(TYPE_CONTEXT), "Z", DEX_PUB_STATIC, impl = dexImpl(2, const4Insn(0, 0), retInsn(0)))))
        val focusCls = dexMutableClass("Ltfq;", methods = listOf(
            dexMethod("Ltfq;", "d", listOf(TYPE_RUNNABLE), "Z", DEX_PUB, impl = dexImpl(12, constWide16Insn(8, 2000), invokeVirtInsn(4, 2, 3, 8, 9, ref = postRef), const4Insn(0, 1), retInsn(0))),
            dexMethod("Ltfq;", "a", emptyList(), "V", DEX_PUB, impl = dexImpl(4, invokeStaticInsn(1, 1, ref = clearRef), retVoidInsn())),
        ))
        val targets = BluetoothAudioTargets(micCtor, 0, 1, utilsCls, utilsCls.methods.single { it.name == "b" }, focusCls, focusCls.methods.single { it.name == "d" }, 0, 8, focusCls.methods.single { it.name == "a" }, 0, 1)
        assertTrue(targets.hasAnyHook())
        repeat(2) { installBluetoothAudioHooks(targets) }
        assertEquals(listOf("configureAudioRecordBeforeStart", "startRecording"), calledMethodNames(micCtor))
        assertEquals(1, utilsCls.methods.count { it.name == "morpheRamblerStockUseBtMic" })
        assertEquals(listOf("morpheRamblerStockUseBtMic", "overrideUseBluetoothMic"), calledMethodNames(utilsCls.methods.single { it.name == "b" }))
        assertEquals(1, focusCls.methods.count { it.name == "morpheRamblerStockRequestFocus" })
        assertEquals(listOf("onAudioFocusRequested", "morpheRamblerStockRequestFocus"), calledMethodNames(focusCls.methods.single { it.name == "d" }))
        assertEquals(listOf("resolveScoTimeoutMs", "postDelayed"), calledMethodNames(focusCls.methods.single { it.name == "morpheRamblerStockRequestFocus" }))
        assertEquals(listOf("handleClearCommunicationDevice"), calledMethodNames(focusCls.methods.single { it.name == "a" }))
    }

    @Test
    fun perAppAutocorrectHookWrapsLatinImeIdempotently() {
        val type = "Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;"
        val cls = dexMutableClass(type, superClass = "Lcom/google/android/libraries/inputmethod/ime/AbstractIme;", methods = listOf(dexMethod(type, "y", listOf(TYPE_EDITOR_INFO, "Lypu;"), "Z", DEX_PUB, impl = dexImpl(4, const4Insn(0, 1), retInsn(0)))))
        val targets = PerAppAutocorrectTargets(cls, cls.methods.single { it.name == "y" })
        repeat(2) { installPerAppAutocorrectHooks(targets) }
        assertEquals(1, cls.methods.count { it.name == "morpheRamblerStockShouldAutoCorrect" })
        assertEquals(listOf("shouldDisableAutocorrect", "morpheRamblerStockShouldAutoCorrect"), calledMethodNames(cls.methods.single { it.name == "y" }))
    }

    @Test
    fun translateKeyboardFilterHookFailsClosedWhenScratchRegisterIsLiveOrPartOfWidePair() {
        val setInputTypeRef = dexMethodRef("Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;", "setInputType", listOf("I"))
        val intFieldRef = dexFieldRef("Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;", "cachedInputType", "I")
        fun buildMethod(regs: Int, editTextReg: Int, scratchReg: Int, vararg trailing: Instruction) =
            dexMethod("Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;", "H", emptyList(), "V", DEX_PRIV_FINAL, impl = dexImpl(regs, invokeVirtInsn(2, editTextReg, scratchReg, ref = setInputTypeRef), *trailing))
        assertFalse("Live scratchReg read after setInputType must fail closed", installTranslateKeyboardFilterHook(buildMethod(3, 2, 0, iputInsn(0, 2, intFieldRef), retVoidInsn())))
        assertFalse("scratchReg used as high half of live wide pair must fail closed", installTranslateKeyboardFilterHook(buildMethod(5, 4, 1, moveWideInsn(2, 0), retVoidInsn())))
        assertTrue("Overwritten scratchReg is dead and should patch cleanly", installTranslateKeyboardFilterHook(buildMethod(3, 2, 0, const4Insn(0, 1), iputInsn(0, 2, intFieldRef), retVoidInsn())))
    }

    @Test
    fun unlimitedUndoHookUsesGoto16FallbackWhenPostEvictIgetClobbersObjRegAndRecognizesIdempotency() {
        val addLast = dexMethodRef("Ljava/util/ArrayDeque;", "addLast", listOf(TYPE_OBJECT))
        val removeFirst = dexMethodRef("Ljava/util/ArrayDeque;", "removeFirst", emptyList(), TYPE_OBJECT)
        val valueOf = dexMethodRef("Ljava/lang/Integer;", "valueOf", listOf("I"), "Ljava/lang/Integer;")
        val sizeField = dexFieldRef("LUndoStack;", "size", "I")
        fun buildOffer(objReg: Int, sizeReg: Int) = dexMethod(
            "LUndoStack;", "offer", listOf(TYPE_OBJECT), "V", DEX_PUB,
            impl = dexImpl(6, constStrInsn(0, "Chunk ID must be monotonically incremental"), invokeVirtInsn(2, 4, 5, ref = addLast), const4Insn(sizeReg, 0), constInsn(2, 0x10000), invokeVirtInsn(1, 4, ref = removeFirst), igetInsn(sizeReg, objReg, sizeField), addIntLit8Insn(sizeReg, sizeReg, -1), invokeStaticInsn(1, sizeReg, ref = valueOf), retVoidInsn()),
        )
        val aliasing = buildOffer(1, 1)
        assertTrue(installUnlimitedUndoHook(aliasing)); assertEquals(Opcode.GOTO_16, aliasing.insns[2].opcode)
        assertTrue("Fallback goto/16 targeting postEvictTarget must be recognized as already patched", aliasing.isUnlimitedUndoAlreadyPatched())
        assertFalse("Fallback re-patch must be idempotent", installUnlimitedUndoHook(aliasing))
        val clean = buildOffer(4, 1)
        assertTrue(installUnlimitedUndoHook(clean)); assertTrue(clean.isUnlimitedUndoAlreadyPatched()); assertEquals(Opcode.INVOKE_STATIC, clean.insns[2].opcode)
        assertFalse("Live-toggle re-patch must be idempotent", installUnlimitedUndoHook(clean))
    }

    @Test
    fun isRegisterDeadAtReturnsFalseWhenRegisterConsumedByCheckCast() {
        assertFalse("check-cast v0 consumes v0 and must not be treated as a pure register write", isRegisterDeadAt(dexImpl(2, checkCastInsn(0, TYPE_STRING), retVoidInsn()), 0, 0))
        assertFalse("check-cast v0 before const/4 v0 still reads v0 first", isRegisterDeadAt(dexImpl(2, checkCastInsn(0, TYPE_STRING), const4Insn(0, 0), retVoidInsn()), 0, 0))
        assertTrue("check-cast on an unrelated register followed by overwrite leaves targetReg dead", isRegisterDeadAt(dexImpl(2, checkCastInsn(1, TYPE_STRING), const4Insn(0, 0), retVoidInsn()), 0, 0))
    }

    @Test
    fun isRegisterDeadAtReturnsFalseWhenTryBlockEndingAtStartIndexHasCatchReadingRegister() {
        val setInputTypeRef = dexMethodRef("Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;", "setInputType", listOf("I"))
        val intFieldRef = dexFieldRef("Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;", "cachedInputType", "I")
        fun buildWithTry(reads: Boolean) = dexMutableImpl(3, *buildList {
            add(invokeVirtInsn(2, 2, 0, ref = setInputTypeRef)); add(const4Insn(0, 0)); add(retVoidInsn()); add(moveExInsn(1))
            if (reads) add(iputInsn(0, 2, intFieldRef)); add(retVoidInsn())
        }.toTypedArray()).apply { addCatch("Ljava/lang/Throwable;", newLabelForIndex(0), newLabelForIndex(1), newLabelForIndex(3)) }
        assertFalse("Try block ending at startIndex covers inserted throwing instructions; catch handler reading v0 must fail closed", isRegisterDeadAt(buildWithTry(true), 1, 0))
        assertTrue("Try block ending at startIndex whose catch handler does not read v0 leaves v0 dead", isRegisterDeadAt(buildWithTry(false), 1, 0))
    }

    @Test
    fun offlineVoiceResolverHardensEventArrFieldResolvesVoiceIconModuleAndPatchesSafely() {
        fun m(owner: String, name: String, params: List<String>, ret: String, regs: Int, smali: String, flags: Int = DEX_PUB) =
            dexMethod(owner, name, params, ret, flags, regs, smali, withLabels = true)
        val classes = listOf(
            // Placed BEFORE real event handler to verify Loys;->handleMessage(Message)Z cannot shadow Lkrc;->g(Lohe;)Z.
            dexClass("Lalt/MsgHandler;", methods = listOf(m("Lalt/MsgHandler;", "handleMessage", listOf("Landroid/os/Message;"), "Z", 3, "const/16 v0, -0x273a\nconst/16 v1, -0x273b\nconst/4 v0, 0x0\nreturn v0"))),
            // Placed BEFORE real event handler: has -10042/-10043 on Lalt/KeyEv; without [L KeyData field access, so arrField != null hardening must skip it cleanly.
            dexClass("Lalt/DecoyNoArrHandler;", methods = listOf(m("Lalt/DecoyNoArrHandler;", "handle", listOf("Lalt/KeyEv;"), "Z", 3, "const/16 v0, -0x273a\nconst/16 v1, -0x273b\nconst/4 v0, 0x0\nreturn v0"))),
            dexClass("Lalt/KeyData;", fields = listOf(dexField("Lalt/KeyData;", "code", "I"))),
            dexClass("Lalt/KeyEv;", fields = listOf(dexField("Lalt/KeyEv;", "kd", "[Lalt/KeyData;"))),
            dexClass("Lalt/VoiceHandler;", methods = listOf(m("Lalt/VoiceHandler;", "handle", listOf("Lalt/KeyEv;"), "Z", 5, "iget-object v0, p1, Lalt/KeyEv;->kd:[Lalt/KeyData;\nconst/4 v1, 0x0\naget-object v0, v0, v1\niget v0, v0, Lalt/KeyData;->code:I\nconst/16 v1, -0x273a\nconst/16 v2, -0x273b\nconst/4 v0, 0x0\nreturn v0"))),
            dexClass("Lalt/AgenticHandler;", methods = listOf(m("Lalt/AgenticHandler;", "onEv", listOf("Lalt/KeyEv;"), "Z", 3, "const/16 v0, -0x27e9\nconst/4 v0, 0x0\nreturn v0"))),
            dexClass("Lalt/NgaSwitcher;", methods = listOf(m("Lalt/NgaSwitcher;", "g", listOf("Lalt/KeyEv;"), "Z", 3, "const-string v0, \"com/google/android/apps/inputmethod/libs/nga/impl/NgaVoiceInputHandlerSwitcher\"\nconst/16 v0, -0x273a\nconst/4 v0, 0x0\nreturn v0"))),
            dexClass("Lalt/VoiceExt4;", methods = listOf(m("Lalt/VoiceExt4;", "m", listOf("Lalt/KeyEv;"), "Z", 3, "const-string v0, \"consuming LAUNCH_VOICE_IME [RD]\"\nconst/16 v0, -0x273a\nconst/4 v0, 0x0\nreturn v0"))),
            dexClass("Lalt/ActType;", superClass = TYPE_ENUM),
            dexClass("Lalt/ActDef;", fields = listOf(dexField("Lalt/ActDef;", "t", "Lalt/ActType;"))),
            dexClass("Lalt/ResList;", interfaces = listOf("Ljava/util/List;")),
            dexClass("Lalt/ResWrap;", fields = listOf(dexField("Lalt/ResWrap;", "lst", "Lalt/ResList;"))),
            dexClass("Lalt/TokItem;", fields = listOf(dexField("Lalt/TokItem;", "txt", TYPE_STRING), dexField("Lalt/TokItem;", "fin", "Z"), dexField("Lalt/TokItem;", "part", "Z"))),
            dexClass("Lalt/PredPart;", methods = listOf(m("Lalt/PredPart;", "apply", listOf("Lalt/TokItem;"), "Z", 3, "iget-boolean v0, p1, Lalt/TokItem;->part:Z\nreturn v0"))),
            dexClass("Lalt/PredFin;", methods = listOf(m("Lalt/PredFin;", "apply", listOf("Lalt/TokItem;"), "Z", 3, "iget-boolean v0, p1, Lalt/TokItem;->fin:Z\nreturn v0"))),
            dexClass("Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;", methods = listOf(m("Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;", "vc", listOf("Lalt/ResWrap;", TYPE_OBJECT, TYPE_STRING), "V", 6, "const/4 v0, 0x0\niget-object v1, v0, Lalt/TokItem;->txt:Ljava/lang/String;\nnew-instance v0, Lalt/PredPart;\nnew-instance v1, Ljava/lang/StringBuilder;\ninvoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;\nnew-instance v0, Lalt/PredFin;\nreturn-void"))),
            dexClass("Lalt/ApBuilder;", fields = listOf(dexField("Lalt/ApBuilder;", "acts", TYPE_OBJECT)), methods = listOf(
                m("Lalt/ApBuilder;", "ic", listOf("I"), "V", 2, "return-void"), m("Lalt/ApBuilder;", "pk", listOf("I", TYPE_OBJECT), "V", 3, "return-void"),
                m("Lalt/ApBuilder;", "ad", listOf("Lalt/ActDef;"), "V", 4, "iget-object v0, p0, Lalt/ApBuilder;->acts:Ljava/lang/Object;\niget-object v1, p1, Lalt/ActDef;->t:Lalt/ActType;\nreturn-void"),
                m("Lalt/ApBuilder;", "bld", emptyList(), "Lalt/ApDef;", 2, "const/4 v0, 0x0\nreturn-object v0"),
            )),
            dexClass("Lalt/ApDef;", methods = listOf(m("Lalt/ApDef;", "tb", emptyList(), "Lalt/ApBuilder;", 2, "const/4 v0, 0x0\nreturn-object v0"))),
            dexClass("Lalt/Notif;", methods = listOf(m("Lalt/Notif;", "notify", listOf("Lalt/ApDef;", "Z", "[I"), "V", 4, "const-string v0, \"AddAccessPointNotification.notifyInternal->NotificationCenter.notify\"\nreturn-void", DEX_PUB_STATIC))),
            // Listener inner class ($1) placed before module to ensure exact class-tag match picks Lalt/VoiceIconMod;.
            dexClass("Lalt/VoiceIconListener;", methods = listOf(m("Lalt/VoiceIconListener;", "onReceive", listOf(TYPE_OBJECT), "V", 2, "const-string v0, \"com/google/android/apps/inputmethod/latin/voiceicon/VoiceIconAccessPointProviderModule$1\"\nreturn-void"))),
            dexClass("Lalt/LangTag;", methods = listOf(
                m("Lalt/LangTag;", "parse", listOf(TYPE_STRING), "Lalt/LangTag;", 4, "const/16 v0, 0x5f\nconst/16 v1, 0x2d\ninvoke-virtual {p0, v0, v1}, Ljava/lang/String;->replace(CC)Ljava/lang/String;\nmove-result-object p0\nconst/4 v0, 0x0\nreturn-object v0", DEX_PUB_STATIC),
            )),
            dexClass("Lalt/SessParams;", fields = listOf(
                dexField("Lalt/SessParams;", "primF", "Lalt/LangTag;"),
                dexField("Lalt/SessParams;", "secF", "Ljava/util/Collection;"),
                dexField("Lalt/SessParams;", "jetF", "Z"),
            ), methods = listOf(
                m("Lalt/SessParams;", "toString", emptyList(), TYPE_STRING, 6, "const/4 v0, 0x2\nnew-array v1, v0, [Ljava/lang/Object;\niget-boolean v2, p0, Lalt/SessParams;->jetF:Z\ninvoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;\nmove-result-object v3\nconst/4 v4, 0x1\naput-object v3, v1, v4\nconst-string v0, \"primary;jetsonVoiceInput\"\nreturn-object v0"),
            )),
            dexClass("Lalt/SessBuilder;", fields = listOf(
                dexField("Lalt/SessBuilder;", "bpF", "Lalt/LangTag;"),
                dexField("Lalt/SessBuilder;", "bsF", "Ljava/util/Collection;"),
            ), methods = listOf(
                m("Lalt/SessBuilder;", "<init>", listOf("Lalt/SessParams;"), "V", 2, "return-void", DEX_PUB or AccessFlags.CONSTRUCTOR.value),
                m("Lalt/SessBuilder;", "mk", emptyList(), "Lalt/SessParams;", 2, "const/4 v0, 0x0\nreturn-object v0"),
            )),
            dexClass("Lalt/VoiceImeUtilsDecoy;", methods = listOf(
                m("Lalt/VoiceImeUtilsDecoy;", "log", emptyList(), "V", 1, "const-string v0, \"com/google/android/apps/inputmethod/libs/voiceime/VoiceImeUtils\"\nreturn-void"),
            )),
            dexClass("Lalt/VoiceImeUtils;", methods = listOf(
                m("Lalt/VoiceImeUtils;", "sp", listOf(TYPE_EDITOR_INFO, TYPE_OBJECT), "Lalt/SessParams;", 4, "const-string v0, \"com/google/android/apps/inputmethod/libs/voiceime/VoiceImeUtils\"\nconst-string v0, \"Unrecognized OnDeviceFallbackReason code: \"\nnew-instance v0, Lalt/SessBuilder;\ninvoke-virtual {v0}, Lalt/SessBuilder;->mk()Lalt/SessParams;\nmove-result-object v0\nreturn-object v0"),
            )),
            dexClass("Lalt/StopReason;", superClass = TYPE_ENUM, methods = listOf(
                m("Lalt/StopReason;", "<clinit>", emptyList(), "V", 2, "const-string v0, \"SELECTION_CHANGE\"\nconst-string v1, \"ABORT_COMPOSING\"\nreturn-void", DEX_STATIC_CTOR),
            )),
            dexClass("Lalt/BigStopReason;", superClass = TYPE_ENUM, methods = listOf(
                m("Lalt/BigStopReason;", "<clinit>", emptyList(), "V", 2, "const-string v0, \"SELECTION_CHANGE\"\nconst-string v1, \"ABORT_COMPOSING\"\nconst-string v0, \"RECOGNITION_ERROR\"\nconst-string v1, \"SHUTDOWN\"\nreturn-void", DEX_STATIC_CTOR),
            )),
            dexClass("Lalt/VimWrapDecoy;", methods = listOf(
                m("Lalt/VimWrapDecoy;", "d", listOf("Lalt/BigStopReason;"), "V", 3, "const-string v0, \"com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManagerWrapper\"\nreturn-void"),
            )),
            dexClass("Lalt/VimWrap;", methods = listOf(
                m("Lalt/VimWrap;", "c", listOf("Lalt/BigStopReason;"), "V", 3, "const-string v0, \"VoiceInputManager.startVoiceInput\"\nreturn-void"),
                m("Lalt/VimWrap;", "onStop", listOf("Lalt/StopReason;"), "V", 3, "const-string v0, \"com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManagerWrapper\"\nreturn-void"),
            )),
            dexClass("Lalt/VoiceIconMod;", fields = listOf(dexField("Lalt/VoiceIconMod;", "ctxF", TYPE_CONTEXT), dexField("Lalt/VoiceIconMod;", "stF", "I")), methods = listOf(
                m("Lalt/VoiceIconMod;", "<clinit>", emptyList(), "V", 1, "const-string v0, \"com/google/android/apps/inputmethod/latin/voiceicon/VoiceIconAccessPointProviderModule\"\nreturn-void", DEX_STATIC_CTOR),
                m("Lalt/VoiceIconMod;", "rf", emptyList(), "V", 2, "iget v0, p0, Lalt/VoiceIconMod;->stF:I\ninvoke-virtual {p0, v0}, Lalt/VoiceIconMod;->upd(I)V\nreturn-void"),
                m("Lalt/VoiceIconMod;", "upd", listOf("I"), "V", 15, "iput p1, p0, Lalt/VoiceIconMod;->stF:I\nconst/4 v3, 0x0\nconst/4 v5, 0x0\nconst/4 v6, 0x0\nconst v4, 0x7f0805ec\ninvoke-virtual {v3, v4}, Lalt/ApBuilder;->ic(I)V\nconst/16 v8, -0x273a\ninvoke-virtual {v3, v8, v5}, Lalt/ApBuilder;->pk(ILjava/lang/Object;)V\ninvoke-virtual {v3}, Lalt/ApBuilder;->bld()Lalt/ApDef;\nmove-result-object v5\nif-eqz v5, :hidden\nfilled-new-array {v6}, [I\nmove-result-object p0\ninvoke-static {v5, v6, p0}, Lalt/Notif;->notify(Lalt/ApDef;Z[I)V\n:hidden\nreturn-void"),
            )),
        )
        val mutables = hashMapOf<String, MutableClass>(); val byType = classes.associateBy { it.type }
        fun getMutable(type: String) = mutables.getOrPut(type) { MutableClass(byType.getValue(type)) }

        val t = RamblerDynamicResolver.resolveOfflineVoiceTargets({ block -> classes.forEach(block) }, ::getMutable)
        assertEquals(
            listOf("Lalt/VoiceHandler;", "handle", "kd", "code", "Lalt/AgenticHandler;", "onEv", "Lalt/NgaSwitcher;", "g", "Lalt/VoiceExt4;", "m", "lst", "txt", "part", "fin", "Lalt/VoiceIconMod;", "upd", 5, "Lalt/ApDef;", "rf", "ctxF", "stF", "tb", "ic", "pk", "alt.ApDef", "alt.ApBuilder", "bld", "acts", "alt.ActType"),
            listOf(t.voiceInputEventMethod?.definingClass, t.voiceInputEventMethod?.name, t.eventKeyDataField, t.keyDataCodeField, t.agenticEventMethod?.definingClass, t.agenticEventMethod?.name, t.ngaVoiceEventMethod?.definingClass, t.ngaVoiceEventMethod?.name, t.voiceImeExtensionEventMethod?.definingClass, t.voiceImeExtensionEventMethod?.name, t.resultListField, t.tokenTextField, t.tokenPartialField, t.tokenFinalField, t.voiceIconUpdateMethod?.definingClass, t.voiceIconUpdateMethod?.name, t.voiceIconUpdateDefReg, t.voiceIconDescriptorType, t.voiceIconRefreshMethodName, t.voiceIconContextFieldName, t.voiceIconStateFieldName, t.apToBuilderMethodName, t.apBuilderIconResMethodName, t.apBuilderPressKeyMethodName, t.apDescriptorClass, t.apBuilderClass, t.apBuilderBuildMethod, t.apBuilderActionsField, t.apActionEnumClass),
        )
        assertTrue(t.voiceIconUpdateIfEqzIndex >= 0)
        assertEquals(
            listOf("Lalt/VoiceImeUtils;", "sp", "Lalt/VimWrap;", "onStop", "primF", "secF", "jetF", "alt.SessBuilder", "bpF", "bsF", "mk", "alt.LangTag", "parse"),
            listOf(t.voiceImeUtilsGetSessionParamsMethod?.definingClass, t.voiceImeUtilsGetSessionParamsMethod?.name, t.voiceInputManagerStopEventMethod?.definingClass, t.voiceInputManagerStopEventMethod?.name, t.sessionParamsPrimaryLangField, t.sessionParamsSecondaryLangsField, t.sessionParamsJetsonField, t.sessionParamsBuilderClass, t.sessionParamsBuilderPrimaryField, t.sessionParamsBuilderSecondaryField, t.sessionParamsBuilderBuildMethod, t.languageTagClass, t.languageTagFactoryMethod),
        )

        repeat(2) { installOfflineVoiceAndTranslateHooks(::getMutable, t) }
        listOf("Lalt/VoiceHandler;" to "handle", "Lalt/AgenticHandler;" to "onEv", "Lalt/NgaSwitcher;" to "g", "Lalt/VoiceExt4;" to "m")
            .forEach { (cls, mn) -> assertEquals(1, countMethodCalls(getMutable(cls).methods.single { it.name == mn }, OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE, "maybeInterceptVoiceEvent")) }
        assertEquals(1, countMethodCalls(getMutable("Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;").methods.single { it.name == "vc" }, STANDARD_VOICE_RUNTIME_TYPE, "beforeStandardLatinVoiceResult"))
        assertEquals(1, countMethodCalls(getMutable("Lalt/VoiceImeUtils;").methods.single { it.name == "sp" }, STANDARD_VOICE_RUNTIME_TYPE, "rewriteSessionParamsIfNeeded"))
        assertEquals(1, countMethodCalls(getMutable("Lalt/VimWrap;").methods.single { it.name == "onStop" }, STANDARD_VOICE_RUNTIME_TYPE, "shouldIgnoreStopEvent"))
        assertEquals(0, countMethodCalls(getMutable("Lalt/VimWrap;").methods.single { it.name == "c" }, STANDARD_VOICE_RUNTIME_TYPE, "shouldIgnoreStopEvent"))
        assertEquals(0, countMethodCalls(getMutable("Lalt/VimWrapDecoy;").methods.single { it.name == "d" }, STANDARD_VOICE_RUNTIME_TYPE, "shouldIgnoreStopEvent"))

        val updMethod = t.voiceIconUpdateMethod!!; val updInsns = updMethod.insns
        assertEquals(OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE, updInsns[0].methodRefOrNull?.definingClass); assertEquals("captureVoiceIconModule", updInsns[0].methodRefOrNull?.name)
        assertEquals(1, countMethodCalls(updMethod, name = "maybeRewriteVoiceAccessPoint"))
        val eqzIdx = updInsns.indexOfFirst { it.opcode == Opcode.IF_EQZ }.also { assertTrue(it > 0) }
        assertEquals(Opcode.RETURN_VOID, updInsns[(updInsns[eqzIdx] as BuilderOffsetInstruction).target.location.index].opcode)
        assertEquals(Opcode.INVOKE_STATIC, updInsns[eqzIdx + 1].opcode)
        (updInsns[eqzIdx + 2] as OneRegisterInstruction).also { assertEquals(Opcode.MOVE_RESULT_OBJECT, it.opcode); assertEquals(5, it.registerA) }
        assertEquals(Opcode.CHECK_CAST, updInsns[eqzIdx + 3].opcode); assertEquals("Lalt/ApDef;", updInsns[eqzIdx + 3].typeRefOrNull)
        dexSerialize(*mutables.values.toTypedArray())

        runClinitConfig(
            RamblerPatchRunState().apply { selectedFeatures.add(RamblerFeature.WAVEFORM); offlineVoiceTargets = t },
            expectedStrings = mapOf(
                "VOICE_ICON_REFRESH_METHOD" to "rf", "VOICE_ICON_CONTEXT_FIELD" to "ctxF", "VOICE_ICON_STATE_FIELD" to "stF",
                "AP_TO_BUILDER_METHOD" to "tb", "AP_BUILDER_ICON_RES_METHOD" to "ic", "AP_BUILDER_PRESS_KEY_METHOD" to "pk",
                "AP_DESCRIPTOR_CLASS" to "alt.ApDef", "AP_BUILDER_BASE_CLASS" to "alt.ApBuilder", "AP_BUILDER_BUILD_METHOD" to "bld",
                "AP_BUILDER_ACTIONS_FIELD" to "acts", "AP_ACTION_ENUM_CLASS" to "alt.ActType", "LATIN_IME_RESULT_LIST_FIELD" to "lst",
                "LATIN_IME_TOKEN_TEXT_FIELD" to "txt", "LATIN_IME_TOKEN_FINAL_FIELD" to "fin", "LATIN_IME_TOKEN_PARTIAL_FIELD" to "part",
                "SESSION_PARAMS_PRIMARY_LANG_FIELD" to "primF", "SESSION_PARAMS_SECONDARY_LANGS_FIELD" to "secF", "SESSION_PARAMS_JETSON_FIELD" to "jetF",
                "SESSION_PARAMS_BUILDER_CLASS" to "alt.SessBuilder", "SESSION_PARAMS_BUILDER_PRIMARY_FIELD" to "bpF", "SESSION_PARAMS_BUILDER_SECONDARY_FIELD" to "bsF",
                "SESSION_PARAMS_BUILDER_BUILD_METHOD" to "mk", "LANGUAGE_TAG_CLASS" to "alt.LangTag", "LANGUAGE_TAG_FACTORY_METHOD" to "parse",
            ),
        )
        runClinitConfig(
            RamblerPatchRunState().apply { selectedFeatures.add(RamblerFeature.WAVEFORM) },
            expectedStrings = mapOf(
                "VOICE_ICON_REFRESH_METHOD" to "a", "VOICE_ICON_CONTEXT_FIELD" to "b", "VOICE_ICON_STATE_FIELD" to "d",
                "AP_TO_BUILDER_METHOD" to "d", "AP_BUILDER_ICON_RES_METHOD" to "i", "AP_BUILDER_PRESS_KEY_METHOD" to "p",
                "AP_DESCRIPTOR_CLASS" to "mtr", "AP_BUILDER_BASE_CLASS" to "mtm", "AP_BUILDER_BUILD_METHOD" to "a",
                "AP_BUILDER_ACTIONS_FIELD" to "a", "AP_ACTION_ENUM_CLASS" to "qae", "LATIN_IME_TOKEN_FINAL_FIELD" to "d", "LATIN_IME_TOKEN_PARTIAL_FIELD" to "e",
                "SESSION_PARAMS_PRIMARY_LANG_FIELD" to "b", "SESSION_PARAMS_SECONDARY_LANGS_FIELD" to "c", "SESSION_PARAMS_JETSON_FIELD" to "n",
                "SESSION_PARAMS_BUILDER_CLASS" to "ktg", "SESSION_PARAMS_BUILDER_PRIMARY_FIELD" to "a", "SESSION_PARAMS_BUILDER_SECONDARY_FIELD" to "b",
                "SESSION_PARAMS_BUILDER_BUILD_METHOD" to "a", "LANGUAGE_TAG_CLASS" to "sfc", "LANGUAGE_TAG_FACTORY_METHOD" to "f",
            ),
        )

        val imeCls = dexClass("Lalt/TestIme;", DEX_PUB, "Landroid/inputmethodservice/InputMethodService;", fields = listOf(dexField("Lalt/TestIme;", "iv", TYPE_INPUT_VIEW)), methods = listOf(dexVoidMethod("Lalt/TestIme;", "onStartInputView", listOf(TYPE_EDITOR_INFO, "Z"), 4, smali = "return-void"), dexVoidMethod("Lalt/TestIme;", "onFinishInputView", listOf("Z"), 3, smali = "return-void")))
        val imeNoOptCls = dexClass("Lalt/TestImeNoOptional;", DEX_PUB, "Landroid/inputmethodservice/InputMethodService;", fields = listOf(dexField("Lalt/TestImeNoOptional;", "iv", TYPE_INPUT_VIEW)), methods = listOf(dexVoidMethod("Lalt/TestImeNoOptional;", "onStartInputView", listOf(TYPE_EDITOR_INFO, "Z"), 4, smali = "return-void")))
        val imeClasses = listOf(imeCls, imeNoOptCls); val getImeMutable = dexLookup(imeClasses)
        repeat(2) { installVoiceOrbInputViewLifecycleHooks({ block -> imeClasses.forEach(block) }, getImeMutable) }
        assertEquals(1, countMethodCalls(getImeMutable("Lalt/TestIme;").methods.single { it.name == "onStartInputView" }, name = "onInputViewStarted"))
        assertEquals(1, countMethodCalls(getImeMutable("Lalt/TestImeNoOptional;").methods.single { it.name == "onStartInputView" }, name = "onInputViewStarted"))
        assertEquals(1, countMethodCalls(getImeMutable("Lalt/TestIme;").methods.single { it.name == "onFinishInputView" }, name = "onInputViewFinished"))
    }

    @Test
    fun offlineVoiceDevUnlockOptionDefaultsFalseAndRewritesDynamicConfigClinit() {
        assertEquals(24, PatchCatalog.morpheRegistrations.size)
        assertEquals(false, ramblerWaveformAnimationPatch.options["offline_voice_dev_unlock"].default)

        fun assertOfflineVoiceDevBuildInsn(state: RamblerPatchRunState, expectedLiteral: Int) {
            val configClass = dexConfigClass()
            rewriteDynamicConfigClinitOnClass(configClass, state)
            val insns = configClass.methods.single { it.name == "<clinit>" }.insns
            val sputIdx = insns.indexOfFirst {
                it.opcode == Opcode.SPUT_BOOLEAN && it.fieldRefOrNull?.name == "OFFLINE_VOICE_DEV_BUILD"
            }
            assertTrue("Expected sput-boolean for OFFLINE_VOICE_DEV_BUILD in <clinit>", sputIdx > 0)
            val sput = insns[sputIdx]
            assertEquals(DYNAMIC_CONFIG_TYPE, sput.fieldRefOrNull?.definingClass)
            assertEquals("Z", sput.fieldRefOrNull?.type)
            assertEquals(0, (sput as OneRegisterInstruction).registerA)
            val constInsn = insns[sputIdx - 1]
            assertEquals(Opcode.CONST_4, constInsn.opcode)
            assertEquals(0, (constInsn as OneRegisterInstruction).registerA)
            assertEquals(expectedLiteral, (constInsn as NarrowLiteralInstruction).narrowLiteral)
        }

        assertOfflineVoiceDevBuildInsn(RamblerPatchRunState(), 0)
        assertOfflineVoiceDevBuildInsn(RamblerPatchRunState().apply { offlineVoiceDevUnlock = true }, 1)
    }

    @Test
    fun offlineNativeAssetsIncludeHexLlmAndContextServicesRegisterIdempotently() {
        assertTrue(
            "OFFLINE_NATIVE_ASSET_NAMES must include libhexllm.so.gz",
            "libhexllm.so.gz" in OFFLINE_NATIVE_ASSET_NAMES,
        )
        assertTrue(
            "OFFLINE_NATIVE_ASSET_NAMES must include libtinyasr_jni.so.gz",
            "libtinyasr_jni.so.gz" in OFFLINE_NATIVE_ASSET_NAMES,
        )
        val manifest = parseTestXml("""<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.google.android.inputmethod.latin"><application /></manifest>""")
        repeat(2) { registerBanglaAiContextServices(manifest) }
        val app = manifest.documentElement.childElements("application").single()
        val services = app.childElements("service")
        assertEquals(2, services.size)

        val nls = services.single { it.androidAttr("name") == "dev.abotmaker.ramblerenhancements.RamblerBanglaNotificationListenerService" }
        assertEquals("android.permission.BIND_NOTIFICATION_LISTENER_SERVICE", nls.androidAttr("permission"))
        assertTrue(
            nls.childElements("intent-filter").any { f ->
                f.childElements("action").any { it.androidAttr("name") == "android.service.notification.NotificationListenerService" }
            },
        )

        val a11y = services.single { it.androidAttr("name") == "dev.abotmaker.ramblerenhancements.RamblerBanglaContextAccessibilityService" }
        assertEquals("android.permission.BIND_ACCESSIBILITY_SERVICE", a11y.androidAttr("permission"))
        assertTrue(
            a11y.childElements("intent-filter").any { f ->
                f.childElements("action").any { it.androidAttr("name") == "android.accessibilityservice.AccessibilityService" }
            },
        )
        val meta = a11y.childElements("meta-data").single { it.androidAttr("name") == "android.accessibilityservice" }
        assertEquals("@xml/rambler_context_a11y_config", meta.androidAttr("resource"))
    }

    private fun Document.allKeys(): List<String> =
        getElementsByTagName("*").let { nodes -> (0 until nodes.length).mapNotNull { (nodes.item(it) as? Element)?.androidAttr("key") } }
}
