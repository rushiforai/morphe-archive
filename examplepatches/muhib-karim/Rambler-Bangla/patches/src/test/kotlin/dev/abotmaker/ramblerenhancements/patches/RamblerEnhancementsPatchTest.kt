package dev.abotmaker.ramblerenhancements.patches

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory

class RamblerEnhancementsPatchTest {
    @Test
    fun catalogPublishesEverySingleAppGboardRamblerPatch() {
        val patches = PatchCatalog.morpheRegistrations
        assertEquals(21, patches.size)
        val names = patches.mapNotNull { it.name }.toSet()
        assertEquals(
            setOf(
                "Rambler Bangla Lite Script Policy",
                "Rambler Bangla Phonetic & Multilingual Engine",
                "AMOLED Dark Keyboard",
                "Clipboard Drag-to-Reorder",
                "Rambler Toolbar & Revert Extras",
                "Hidden Flags Override",
                "At-Mention & Email Strip Suggestions",
                "Rambler Waveform Animation",
                "Rambler Custom Instructions",
                "Rambler Personal Dictionary",
                "Rambler Contact Names",
                "Rambler Cursor-Aware Editing",
                "Rambler App Context",
                "Rambler Productivity Tools",
                "Rambler Voice Toolbar",
                "Row Swipe Undo & Redo",
                "Unlimited Undo History",
                "Unlimited Translate",
                "Inline Spell Checker Chips",
                "TalkBack Features Menu Fix",
                "Rambler Bangla Akkhor Keyboard Layout",
            ),
            names,
        )
        for (patch in patches) {
            // Single-app bundle (only com.google.android.inputmethod.latin) ensures Morphe Manager
            // recognizes it via soleAppByUid and displays "Update available / Repatch" badges on
            // Gboard whenever a new release ships, and named targets expose it in "Need help finding the APK?".
            assertEquals(1, patch.compatibility?.size)
            val gboardCompat = patch.compatibility!!.single()
            assertEquals(GBOARD_PACKAGE, gboardCompat.packageName)
            val targets = gboardCompat.targets
            assertTrue(
                "Patch ${patch.name} should declare stable verified target $VERIFIED_GBOARD_VERSION",
                targets.any { it.version == VERIFIED_GBOARD_VERSION && !it.isExperimental },
            )
            assertTrue(
                "Patch ${patch.name} should declare experimental target $EXPERIMENTAL_GBOARD_VERSION",
                targets.any { it.version == EXPERIMENTAL_GBOARD_VERSION && it.isExperimental },
            )
            assertTrue(
                "Patch ${patch.name} description should note verified 18.5.4 + unverified newer builds",
                patch.description.orEmpty().contains("18.5.4"),
            )
            assertTrue(
                "Patch ${patch.name} must depend on a feature-selection resource patch so selecting " +
                    "any subset registers RamblerEnhancementsActivity and injects settings XML",
                patch.dependencies.any { dep -> ramblerSharedSettingsResourcePatch in dep.dependencies },
            )
        }
    }

    @Test
    fun manifestRegistrationAndSettingsInjectionAreIdempotent() {
        val manifest = parseXml(
            """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.google.android.inputmethod.latin">
                <application />
            </manifest>
            """.trimIndent(),
        )
        registerSettingsActivity(manifest)
        registerSettingsActivity(manifest)
        ensureLauncherQueries(manifest)
        ensureLauncherQueries(manifest)
        registerOfflineInferenceService(manifest)
        registerOfflineInferenceService(manifest)
        val activities = manifest.documentElement.childElements("application").single().childElements("activity")
        assertEquals(1, activities.size)
        assertEquals("false", activities.single().androidAttr("exported"))
        assertEquals(SETTINGS_ACTIVITY_CLASS, activities.single().androidAttr("name"))
        val services = manifest.documentElement.childElements("application").single().childElements("service")
        assertEquals(1, services.size)
        assertEquals(OFFLINE_INFERENCE_SERVICE_CLASS, services.single().androidAttr("name"))
        assertEquals("false", services.single().androidAttr("exported"))
        assertEquals(OFFLINE_INFERENCE_PROCESS, services.single().androidAttr("process"))
        val queries = manifest.documentElement.childElements("queries")
        assertEquals(1, queries.size)
        assertEquals(1, queries.single().childElements("intent").size)

        val screen = parseXml(
            """
            <PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
                <Preference android:key="rambler_dictionary" />
                <androidx.preference.PreferenceCategory>
                    <Preference android:key="pref_key_jetson_feedback" />
                </androidx.preference.PreferenceCategory>
            </PreferenceScreen>
            """.trimIndent(),
        )
        val allFeatures = RamblerFeature.values().toSet()
        injectExhaustiveJetsonVoicePreferences(screen, allFeatures)
        injectExhaustiveJetsonVoicePreferences(screen, allFeatures)

        // Dead Google Play Services Help & feedback preference + its empty trailing category are
        // stripped cleanly; single crisp Rambler Enhancements category remains with zero duplicates.
        val topChildren = screen.documentElement.childElements()
        assertEquals(2, topChildren.size)
        assertEquals("rambler_dictionary", topChildren[0].androidAttr("key"))
        assertEquals("rambler_enh_cat_enhancements", topChildren[1].androidAttr("key"))
        val remainingKeys = (0 until screen.getElementsByTagName("*").length)
            .mapNotNull { (screen.getElementsByTagName("*").item(it) as? org.w3c.dom.Element)?.androidAttr("key") }
        assertTrue("pref_key_jetson_feedback must be stripped", "pref_key_jetson_feedback" !in remainingKeys)
        assertEquals(0, screen.getElementsByTagName("EditTextPreference").length)
        assertEquals(0, screen.getElementsByTagName("SwitchPreferenceCompat").length)
        val injectedPrefs = topChildren[1].childElements("Preference")
        assertEquals(
            listOf("rambler_enh_custom_instructions_entry", "rambler_enh_hub_entry"),
            injectedPrefs.map { it.androidAttr("key") },
        )
        val ciIntent = injectedPrefs[0].childElements("intent").single()
        assertEquals(OPEN_SETTINGS_ACTION, ciIntent.androidAttr("action"))
        val ciExtra = ciIntent.childElements("extra").single()
        assertEquals("section", ciExtra.androidAttr("name"))
        assertEquals("custom_instructions", ciExtra.androidAttr("value"))
        val hubIntent = injectedPrefs[1].childElements("intent").single()
        assertEquals(OPEN_SETTINGS_ACTION, hubIntent.androidAttr("action"))
        assertEquals(0, hubIntent.childElements("extra").size)

        // Mixed category containing a real preference + feedback keeps the real preference and
        // strips only the dead feedback preference.
        val mixedCategoryScreen = parseXml(
            """
            <PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
                <androidx.preference.PreferenceCategory android:key="cat_voice_misc">
                    <Preference android:key="pref_key_voice_haptic_feedback" />
                    <Preference android:key="pref_key_jetson_feedback" />
                    <Preference android:key="pref_key_help_and_feedback" />
                </androidx.preference.PreferenceCategory>
            </PreferenceScreen>
            """.trimIndent(),
        )
        injectExhaustiveJetsonVoicePreferences(mixedCategoryScreen, allFeatures)
        val mixedTop = mixedCategoryScreen.documentElement.childElements()
        assertEquals(2, mixedTop.size)
        assertEquals("cat_voice_misc", mixedTop[0].androidAttr("key"))
        assertEquals(
            listOf("pref_key_voice_haptic_feedback"),
            mixedTop[0].childElements("Preference").map { it.androidAttr("key") },
        )
        assertEquals("rambler_enh_cat_enhancements", mixedTop[1].androidAttr("key"))

        // Partial selection without Bangla or Custom Instructions injects only the single Hub entry
        // and still strips the dead feedback category cleanly.
        val waveformOnlyScreen = parseXml(
            """
            <PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
                <androidx.preference.PreferenceCategory>
                    <Preference android:key="pref_key_jetson_feedback" />
                </androidx.preference.PreferenceCategory>
            </PreferenceScreen>
            """.trimIndent(),
        )
        injectExhaustiveJetsonVoicePreferences(waveformOnlyScreen, setOf(RamblerFeature.WAVEFORM))
        assertEquals(0, waveformOnlyScreen.getElementsByTagName("EditTextPreference").length)
        assertEquals(0, waveformOnlyScreen.getElementsByTagName("SwitchPreferenceCompat").length)
        assertEquals(1, waveformOnlyScreen.documentElement.childElements().size)
        val waveformCat = waveformOnlyScreen.documentElement.childElements().single()
        assertEquals("rambler_enh_cat_enhancements", waveformCat.androidAttr("key"))
        assertEquals(
            listOf("rambler_enh_hub_entry"),
            waveformCat.childElements("Preference").map { it.androidAttr("key") },
        )
        assertEquals(0, waveformOnlyScreen.getElementsByTagName("extra").length)

        // Selecting only an nl-morphe-patches feature (e.g. AMOLED) also injects the Hub entry cleanly.
        val amoledOnlyScreen = parseXml(
            """
            <PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
                <androidx.preference.PreferenceCategory>
                    <Preference android:key="pref_key_jetson_feedback" />
                </androidx.preference.PreferenceCategory>
            </PreferenceScreen>
            """.trimIndent(),
        )
        injectExhaustiveJetsonVoicePreferences(amoledOnlyScreen, setOf(RamblerFeature.AMOLED_DARK_KEYBOARD))
        assertEquals(1, amoledOnlyScreen.documentElement.childElements().size)
        assertEquals(
            listOf("rambler_enh_hub_entry"),
            amoledOnlyScreen.documentElement.childElements().single()
                .childElements("Preference")
                .map { it.androidAttr("key") },
        )

        val voiceScreen = parseXml(
            """
            <PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
                <PreferenceCategory />
            </PreferenceScreen>
            """.trimIndent(),
        )
        // Never duplicate Rambler Enhancements on parent Voice typing screen when Rambler+ screen exists.
        assertEquals(false, shouldInjectParentVoiceTypingFallback(hasJetsonVoiceXml = true))
        assertEquals(true, shouldInjectParentVoiceTypingFallback(hasJetsonVoiceXml = false))
        injectSettingsEntryPreference(voiceScreen)
        injectSettingsEntryPreference(voiceScreen)
        assertEquals(1, voiceScreen.getElementsByTagName("Preference").length)

        val unifiedVoiceScreen = parseXml(
            """
            <PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
                <PreferenceCategory android:title="Typing">
                    <com.google.android.libraries.inputmethod.preferencewidgets.CustomSelectorWithWidgetPreference
                        android:key="dictation_type_jetson"
                        android:title="Rambler+" />
                    <com.google.android.libraries.inputmethod.preferencewidgets.CustomSelectorWithWidgetPreference
                        android:key="dictation_type_traditional"
                        android:title="Standard" />
                </PreferenceCategory>
            </PreferenceScreen>
            """.trimIndent(),
        )
        injectOfflineVoiceSelectorPreference(unifiedVoiceScreen)
        injectOfflineVoiceSelectorPreference(unifiedVoiceScreen)
        val selectors = unifiedVoiceScreen.getElementsByTagName(
            "com.google.android.libraries.inputmethod.preferencewidgets.CustomSelectorWithWidgetPreference",
        )
        assertEquals(3, selectors.length)
        val keys = (0 until selectors.length).map { (selectors.item(it) as org.w3c.dom.Element).androidAttr("key") }
        assertEquals(listOf("dictation_type_jetson", "dictation_type_traditional", "dictation_type_offline"), keys)
        val offlineEl = selectors.item(2) as org.w3c.dom.Element
        assertEquals("@drawable/ic_voice_offline_hex", offlineEl.androidAttr("icon"))
        assertTrue(offlineEl.androidAttr("enabled").isNullOrBlank())
        assertTrue(offlineEl.androidAttr("selectable").isNullOrBlank())

        val loader = object {}.javaClass.classLoader
        val hexSettingsXml = loader.getResourceAsStream("rambler-bangla/voice/drawable/ic_voice_offline_hex.xml")
            ?.bufferedReader()?.use { it.readText() }
            ?: error("Missing ic_voice_offline_hex.xml")
        assertTrue(hexSettingsXml.contains("android:tint=\"?android:attr/colorControlNormal\""))

        val hexKeyVectorXml = loader.getResourceAsStream("rambler-bangla/voice/drawable/ic_voice_offline_hex_key_vector.xml")
            ?.bufferedReader()?.use { it.readText() }
            ?: error("Missing ic_voice_offline_hex_key_vector.xml")
        assertFalse(
            "Keyboard vector drawable must not apply translucent ?android:attr/colorControlNormal tint",
            hexKeyVectorXml.contains("colorControlNormal"),
        )
        assertTrue(hexKeyVectorXml.contains("android:tint=\"?android:attr/textColorPrimary\""))
        assertTrue(hexKeyVectorXml.contains("android:tintMode=\"src_in\""))
        assertTrue(hexKeyVectorXml.contains("android:fillColor=\"@android:color/white\""))
        assertTrue("libhexspeech.so.gz" in OFFLINE_NATIVE_ASSET_NAMES)

        val hexKeyXml = loader.getResourceAsStream("rambler-bangla/voice/drawable/ic_voice_offline_hex_key.xml")
            ?.bufferedReader()?.use { it.readText() }
            ?: error("Missing ic_voice_offline_hex_key.xml")
        val hexKeyDoc = parseXml(hexKeyXml)
        assertEquals("layer-list", hexKeyDoc.documentElement.tagName)
        val layerItem = hexKeyDoc.documentElement.childElements("item").single()
        assertEquals("@drawable/ic_voice_offline_hex_key_vector", layerItem.androidAttr("drawable"))
        assertEquals("2dp", layerItem.androidAttr("left"))
        assertEquals("-2dp", layerItem.androidAttr("right"))
    }

    @Test
    fun patchesBundleJsonMatchesMorpheLocalDateTimeSchema() {
        val bundleFile = listOf(
            java.io.File("patches-bundle.json"),
            java.io.File("../patches-bundle.json"),
        ).first { it.isFile }
        val json = com.google.gson.JsonParser.parseString(bundleFile.readText()).asJsonObject
        val createdAt = json.get("created_at").asString
        // Morphe Manager deserializes created_at via java.time.LocalDateTime.parse (no 'Z' or offset!).
        val parsed = java.time.LocalDateTime.parse(createdAt)
        assertTrue(parsed.year >= 2026)
        assertTrue(json.get("download_url").asString.endsWith(".mpp"))
        assertTrue(json.get("version").asString.isNotBlank())
    }

    @Test
    fun dynamicConfigClinitAllocatesRegistersEvenWhenOriginalHadZero() {
        val zeroRegClinit = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            DYNAMIC_CONFIG_TYPE,
            "<clinit>",
            emptyList(),
            "V",
            com.android.tools.smali.dexlib2.AccessFlags.STATIC.value or
                com.android.tools.smali.dexlib2.AccessFlags.CONSTRUCTOR.value,
            emptySet(),
            emptySet(),
            com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(0),
        )
        val configClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                DYNAMIC_CONFIG_TYPE,
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(zeroRegClinit),
            ),
        )
        val state = RamblerPatchRunState().apply {
            selectedFeatures.addAll(RamblerFeature.values())
        }
        rewriteDynamicConfigClinitOnClass(configClass, state)

        val clinit = configClass.methods.single { it.name == "<clinit>" }
        val impl = clinit.implementation!!
        assertTrue(
            "Expected registerCount >= 1 so v0 passes ART DEX verification, got ${impl.registerCount}",
            impl.registerCount >= 1,
        )
        assertTrue("Expected non-empty <clinit> instructions", impl.instructions.size > 20)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.RETURN_VOID, impl.instructions.last().opcode)
    }

    @Test
    fun dynamicConfigClinitWritesResolvedSurroundingTextMethods() {
        fun makeConfigClass() = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                DYNAMIC_CONFIG_TYPE,
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                emptyList(),
            ),
        )

        fun extractStringAssignments(
            cls: app.morphe.patcher.util.proxy.mutableTypes.MutableClass,
        ): Map<String, String> {
            val insns = cls.methods.single { it.name == "<clinit>" }.implementation!!.instructions.toList()
            val out = mutableMapOf<String, String>()
            for (i in 1 until insns.size) {
                if (insns[i].opcode == com.android.tools.smali.dexlib2.Opcode.SPUT_OBJECT) {
                    val fieldRef = (insns[i] as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        ?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference
                        ?: continue
                    val strRef = (insns[i - 1] as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        ?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference
                        ?: continue
                    out[fieldRef.name] = strRef.string
                }
            }
            return out
        }

        val dummyClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lfhv;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                emptyList(),
            ),
        )
        val dummyMethod = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lfhv;",
                "commit",
                emptyList(),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(1),
            ),
        )

        val resolvedConfig = makeConfigClass()
        val resolvedState = RamblerPatchRunState().apply {
            selectedFeatures.add(RamblerFeature.PRODUCTIVITY_TOOLS)
            appendSpacingTargets = AppendSpacingTargets(
                extensionClass = dummyClass,
                targetMethod = dummyMethod,
                callIndex = 0,
                pcnRegister = 1,
                textRegister = 2,
                pcnType = "Lpcn;",
                commitMethodName = "h",
                surroundingMethodName = "surrX",
                pdxType = "Lpdx;",
                beforeCursorMethodName = "beforeY",
                afterCursorMethodName = "afterZ",
            )
        }
        rewriteDynamicConfigClinitOnClass(resolvedConfig, resolvedState)
        val resolvedValues = extractStringAssignments(resolvedConfig)
        assertEquals("surrX", resolvedValues["PCN_GET_SURROUNDING_METHOD"])
        assertEquals("beforeY", resolvedValues["PDX_BEFORE_CURSOR_METHOD"])
        assertEquals("afterZ", resolvedValues["PDX_AFTER_CURSOR_METHOD"])

        val defaultConfig = makeConfigClass()
        val defaultState = RamblerPatchRunState().apply {
            selectedFeatures.add(RamblerFeature.PRODUCTIVITY_TOOLS)
        }
        rewriteDynamicConfigClinitOnClass(defaultConfig, defaultState)
        val defaultValues = extractStringAssignments(defaultConfig)
        assertEquals("l", defaultValues["PCN_GET_SURROUNDING_METHOD"])
        assertEquals("n", defaultValues["PDX_BEFORE_CURSOR_METHOD"])
        assertEquals("m", defaultValues["PDX_AFTER_CURSOR_METHOD"])
    }

    @Test
    fun helperMethodRetainsTryCatchMetadataForMoveException() {
        val host = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lcom/example/Host;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                emptyList(),
            ),
        )
        host.addHelperMethodIfMissing(
            name = "safeCommit",
            parameterTypes = listOf("Ljava/lang/Object;"),
            returnType = "Z",
            accessFlags = com.android.tools.smali.dexlib2.AccessFlags.PRIVATE.value or
                com.android.tools.smali.dexlib2.AccessFlags.STATIC.value,
            registerCount = 3,
            body = """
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
        val helper = host.methods.single { it.name == "safeCommit" }
        val impl = helper.implementation!!
        assertEquals(1, impl.tryBlocks.size)
        val handler = impl.tryBlocks.single().exceptionHandlers.single()
        assertEquals("Ljava/lang/Throwable;", handler.exceptionType)
        val moveExIndex = impl.instructions.indexOfFirst {
            it.opcode == com.android.tools.smali.dexlib2.Opcode.MOVE_EXCEPTION
        }
        assertTrue("Expected move-exception instruction", moveExIndex > 0)
        assertEquals(
            impl.instructions[moveExIndex].location.codeAddress,
            handler.handlerCodeAddress,
        )
    }

    @Test
    fun flagHookInsertionTargetsFirstPostLoopSnapshotCheckBeforeBranchReusesV0() {
        val dummyField = com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference(
            "Loki;",
            "e",
            "Z",
        )
        val instructions = listOf(
            // 0: arrayLoadIndex (aget-object v8, v8, v7)
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction23x(
                com.android.tools.smali.dexlib2.Opcode.AGET_OBJECT,
                8,
                8,
                7,
            ),
            // 1: if-eqz v8, +4
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t(
                com.android.tools.smali.dexlib2.Opcode.IF_EQZ,
                8,
                4,
            ),
            // 2: const/4 v5, 1
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                com.android.tools.smali.dexlib2.Opcode.CONST_4,
                5,
                1,
            ),
            // 3: FIRST if-eqz v0 (if (okrVar != null)) -> MUST select this index!
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t(
                com.android.tools.smali.dexlib2.Opcode.IF_EQZ,
                0,
                10,
            ),
            // 4: iget-boolean v0, v10, Loki;.e:Z (reuses v0 inside okrVar != null branch)
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c(
                com.android.tools.smali.dexlib2.Opcode.IGET_BOOLEAN,
                0,
                10,
                dummyField,
            ),
            // 5: SECOND if-eqz v0 (if (this.e)) -> MUST NOT select this!
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t(
                com.android.tools.smali.dexlib2.Opcode.IF_EQZ,
                0,
                4,
            ),
            // 6: placeholder equalsIndex
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                com.android.tools.smali.dexlib2.Opcode.NOP,
            ),
        )
        val chosen = RamblerDynamicResolver.findPostLoopSnapshotCheckIndex(
            instructions = instructions,
            arrayLoadIndex = 0,
            equalsIndex = 6,
            snapshotReg = 0,
        )
        assertEquals(3, chosen)
    }

    @Test
    fun perAppCustomInstructionHookPreservesBranchesTargetingReturnObject() {
        val stockImpl = com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
            11,
            listOf(
                // addr 0 (size 1): const/4 v1, 0
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                    com.android.tools.smali.dexlib2.Opcode.CONST_4,
                    1,
                    0,
                ),
                // addr 1 (size 1): const/4 v4, 0
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                    com.android.tools.smali.dexlib2.Opcode.CONST_4,
                    4,
                    0,
                ),
                // addr 2 (size 2): if-eqz v4, +3 -> jumps directly to addr 5 (return-object v1)
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t(
                    com.android.tools.smali.dexlib2.Opcode.IF_EQZ,
                    4,
                    3,
                ),
                // addr 4 (size 1): const/4 v0, 1 (simulates user_preferences write block)
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                    com.android.tools.smali.dexlib2.Opcode.CONST_4,
                    0,
                    1,
                ),
                // addr 5 (size 1): return-object v1
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                    com.android.tools.smali.dexlib2.Opcode.RETURN_OBJECT,
                    1,
                ),
            ),
            emptyList(),
            emptyList(),
        )
        val method = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lfhv;",
                "t",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        "Lkth;",
                        emptySet(),
                        null,
                    ),
                ),
                "Landroid/os/Bundle;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                stockImpl,
            ),
        )
        val retIdx = method.implementation!!.instructions.indexOfLast {
            it.opcode == com.android.tools.smali.dexlib2.Opcode.RETURN_OBJECT
        }
        installPerAppCustomInstructionHook(
            SessionBundleTargets(
                bundleMethod = method,
                contextField = "b",
                editorInfoField = "h",
                returnIndicesAndRegisters = listOf(retIdx to 1),
            ),
        )

        val insns = method.implementation!!.instructions
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC, insns[0].opcode)
        val applyIdx = insns.indexOfFirst { insn ->
            val ref = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            ref?.name == "applyPerAppCustomInstruction"
        }
        val finalRetIdx = insns.indexOfLast {
            it.opcode == com.android.tools.smali.dexlib2.Opcode.RETURN_OBJECT
        }
        assertTrue("Expected applyPerAppCustomInstruction before return-object", applyIdx in 1 until finalRetIdx)
        val branch = insns.first {
            it.opcode == com.android.tools.smali.dexlib2.Opcode.IF_EQZ
        } as com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
        assertEquals(
            "Branch targeting return-object must land on applyPerAppCustomInstruction, not skip over it",
            insns[applyIdx].location.codeAddress,
            branch.target.location.codeAddress,
        )
    }

    @Test
    fun activateHookUsesInvokeStaticRangeForHighRegisterMethods() {
        val highRegMethod = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lfhv;",
                "I",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        "Landroid/view/inputmethod/EditorInfo;",
                        emptySet(),
                        null,
                    ),
                ),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    26,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        installExtensionActivateHook(ActivateHookTargets(highRegMethod, "b"))
        val first = highRegMethod.implementation!!.instructions.first()
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE, first.opcode)
    }

    @Test
    fun voiceLifecycleStatsHooksInjectZeroArgStaticCallsAtEntry() {
        fun stubMethod(name: String, params: List<String>) =
            app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    "Lfhv;",
                    name,
                    params.map {
                        com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                            it,
                            emptySet(),
                            null,
                        )
                    },
                    "V",
                    com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                        9,
                        listOf(
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                                com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                            ),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            )

        val onStart = stubMethod("f", listOf("Lyvx;"))
        val onStop = stubMethod("fH", emptyList())
        installVoiceLifecycleStatsHooks(VoiceLifecycleTargets(onStart, onStop))

        val startInsns = onStart.implementation!!.instructions.toList()
        val startFirst = startInsns[0] as
            com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
        val startSecond = startInsns[1] as
            com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
        val stopFirst = onStop.implementation!!.instructions.first() as
            com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC, startFirst.opcode)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE, startSecond.opcode)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC, stopFirst.opcode)
        val firstRef = startFirst.reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        val secondRef = startSecond.reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertEquals("onVoiceStart", firstRef.name)
        assertEquals("onVoiceStart", secondRef.name)
        assertEquals(listOf("Ljava/lang/Object;"), secondRef.parameterTypes.map { it.toString() })
        assertEquals(
            "onListeningStop",
            (stopFirst.reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference).name,
        )
    }

    @Test
    fun toolbarAccessPointHooksInjectCatalogAndControllerDelegates() {
        val orderMethod = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Laagb;",
                "m",
                listOf(
                    "Landroid/content/Context;",
                    "Laaiz;",
                    "Lackz;",
                    "Lauco;",
                    "Lauco;",
                ).map {
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        it,
                        emptySet(),
                        null,
                    )
                },
                "Laagb;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    21,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                            com.android.tools.smali.dexlib2.Opcode.CONST_4,
                            0,
                            0,
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_OBJECT,
                            0,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        // Simulate an R8-optimized constructor that clobbers p1 (v9) with an int before return-void.
        val controllerCtor = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            "Laajh;",
            "<init>",
            listOf("Landroid/content/Context;", "Laalq;").map {
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                    it,
                    emptySet(),
                    null,
                )
            },
            "V",
            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                com.android.tools.smali.dexlib2.AccessFlags.CONSTRUCTOR.value,
            emptySet(),
            emptySet(),
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                11,
                listOf(
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                        com.android.tools.smali.dexlib2.Opcode.INVOKE_DIRECT,
                        1,
                        8,
                        0,
                        0,
                        0,
                        0,
                        com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
                            "Ljava/lang/Object;",
                            "<init>",
                            emptyList(),
                            "V",
                        ),
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                        com.android.tools.smali.dexlib2.Opcode.CONST_4,
                        9,
                        1,
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                        com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                    ),
                ),
                emptyList(),
                emptyList(),
            ),
        )
        val controllerClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Laajh;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(controllerCtor),
            ),
        )

        val apTargets = AccessPointTargets(
            orderFactoryMethod = orderMethod,
            controllerOwnerClass = controllerClass,
            controllerConstructor = controllerClass.methods.single { it.name == "<init>" },
            immutableSetType = "Lauco;",
            controllerClass = "aajh",
            controllerOrderHelperField = "g",
            controllerRegisterMethod = "g",
            orderHelperClass = "aaia",
            orderHelperCatalogField = "b",
            immutableSetClass = "auco",
            immutableSetCopyMethod = "n",
            descriptorClass = "aadr",
            descriptorBuilderFactoryMethod = "m",
            builderBaseClass = "aadm",
            builderConcreteClass = "aaej",
            builderTokenMethod = "q",
            builderRunnableMethod = "v",
            builderBuildMethod = "b",
            builderIconField = "c",
            builderLabelField = "d",
        )
        installToolbarAccessPointHooks(apTargets)
        installToolbarAccessPointHooks(apTargets)

        val orderInvokes = orderMethod.implementation!!.instructions
            .filterIsInstance<com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction>()
            .mapNotNull { it.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference }
        assertEquals(1, orderInvokes.count { it.name == "includeOrderCatalog" })

        val publicWrapper = controllerClass.methods.single {
            it.name == "<init>" && it.parameterTypes.size == 2
        }
        val privateDelegate = controllerClass.methods.single {
            it.name == "<init>" && it.parameterTypes.size == 3
        }
        assertTrue(
            "Delegate constructor must be private",
            (privateDelegate.accessFlags and com.android.tools.smali.dexlib2.AccessFlags.PRIVATE.value) != 0,
        )
        assertEquals(TOOLBAR_ACCESS_POINT_TYPE, privateDelegate.parameterTypes.last().toString())
        assertEquals(12, privateDelegate.implementation!!.registerCount)
        assertEquals(3, privateDelegate.implementation!!.instructions.size)

        val wrapperInsns = publicWrapper.implementation!!.instructions.toList()
        assertEquals(4, publicWrapper.implementation!!.registerCount)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.CONST_4, wrapperInsns[0].opcode)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_DIRECT, wrapperInsns[1].opcode)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE, wrapperInsns[2].opcode)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.RETURN_VOID, wrapperInsns[3].opcode)
        val delegateRef = (wrapperInsns[1] as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            .reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertEquals("<init>", delegateRef.name)
        assertEquals(3, delegateRef.parameterTypes.size)
        val afterRef = (wrapperInsns[2] as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            .reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertEquals("afterControllerCreated", afterRef.name)

        // Verify the rewritten controller class serializes cleanly into DEX bytecode.
        val dexPool = com.android.tools.smali.dexlib2.writer.pool.DexPool(
            com.android.tools.smali.dexlib2.Opcodes.getDefault(),
        )
        dexPool.internClass(controllerClass)
        val memStore = com.android.tools.smali.dexlib2.writer.io.MemoryDataStore()
        dexPool.writeTo(memStore)
        assertTrue(memStore.data.isNotEmpty())
    }

    @Test
    fun spacebarTriggerHooksWrapInitialStateWithFiveRegistersAndCaptureExtensionSafely() {
        val agenticCtor = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lkov;",
                "<init>",
                listOf("Landroid/content/Context;", "Lagrh;", "Lagrd;", "Lkwy;", "Lkny;").map {
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        it,
                        emptySet(),
                        null,
                    )
                },
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.CONSTRUCTOR.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    7,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                            com.android.tools.smali.dexlib2.Opcode.INVOKE_DIRECT,
                            1,
                            1,
                            0,
                            0,
                            0,
                            0,
                            com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
                                "Ladbc;",
                                "<init>",
                                emptyList(),
                                "V",
                            ),
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        val agenticClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lkov;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ladbc;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(agenticCtor),
            ),
        )
        val consumeEvent = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lafzt;",
                "m",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        "Ladan;",
                        emptySet(),
                        null,
                    ),
                ),
                "Z",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    12,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                            com.android.tools.smali.dexlib2.Opcode.CONST_4,
                            0,
                            0,
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN,
                            0,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        val initialState = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lafzt;",
                "em",
                listOf("Laeuj;", "Landroid/view/inputmethod/EditorInfo;").map {
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        it,
                        emptySet(),
                        null,
                    )
                },
                "J",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    3,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction51l(
                            com.android.tools.smali.dexlib2.Opcode.CONST_WIDE,
                            0,
                            0x10000000000L,
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_WIDE,
                            0,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        val langPickerClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lafzt;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ladbc;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(consumeEvent, initialState),
            ),
        )
        val dispatchTouch = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;",
                "dispatchTouchEvent",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        "Landroid/view/MotionEvent;",
                        emptySet(),
                        null,
                    ),
                ),
                "Z",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    6,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                            com.android.tools.smali.dexlib2.Opcode.CONST_4,
                            0,
                            1,
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN,
                            0,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        val softKeyboardViewClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Landroid/widget/FrameLayout;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(dispatchTouch),
            ),
        )
        val agenticTargets = AgenticExtensionTargets(agenticClass, agenticClass.methods.single(), 1)
        val lpConsume = langPickerClass.methods.single { it.name == "m" }
        val lpInit = langPickerClass.methods.single { it.name == "em" }
        val skvDispatch = softKeyboardViewClass.methods.single { it.name == "dispatchTouchEvent" }

        installAgenticCtorStartupHook(agenticTargets)
        installSpacebarTriggerHooks(
            agenticTargets,
            SpacebarTriggerTargets(
                langPickerClass = langPickerClass,
                consumeEventMethod = lpConsume,
                initialStateMethod = lpInit,
                softKeyboardViewClass = softKeyboardViewClass,
                softKeyboardDispatchTouchMethod = skvDispatch,
                eventGetKeyDataMethod = "g",
                eventActionField = "a",
                keyDataCodeField = "d",
                keyDataDataField = "f",
                extGetContextMethod = "ae",
                agenticIsActiveMethod = "aj",
                agenticTriggerMethod = "C",
                agenticClassName = "kov",
                agenticUiManagerField = "c",
                uiManagerGetStateMethod = "h",
            ),
        )

        // Agentic.<init> calls onRamblerStart right after super.<init> and onAgenticExtensionCreated before return-void.
        val ctorInsns = agenticTargets.contextConstructor.implementation!!.instructions.toList()
        val ctorMethodNames = ctorInsns
            .filterIsInstance<com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction>()
            .mapNotNull { (it.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)?.name }
        assertEquals(listOf("<init>", "onRamblerStart", "onAgenticExtensionCreated"), ctorMethodNames)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.RETURN_VOID, ctorInsns.last().opcode)

        // consumeEvent calls maybeHandleSpaceLongPress at entry.
        val firstConsume = lpConsume.implementation!!.instructions.first()
            as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
        assertEquals(
            "maybeHandleSpaceLongPress",
            (firstConsume.reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference).name,
        )

        // SoftKeyboardView.dispatchTouchEvent is wrapped branchlessly and delegates to private morpheRamblerStockDispatchTouch.
        val wrappedTouch = softKeyboardViewClass.methods.single { it.name == "dispatchTouchEvent" }
        val stockTouch = softKeyboardViewClass.methods.single { it.name == "morpheRamblerStockDispatchTouch" }
        assertEquals(3, wrappedTouch.implementation!!.registerCount)
        assertEquals(6, stockTouch.implementation!!.registerCount)
        assertTrue((stockTouch.accessFlags and com.android.tools.smali.dexlib2.AccessFlags.PRIVATE.value) != 0)
        val wrappedTouchInvokes = wrappedTouch.implementation!!.instructions
            .filterIsInstance<com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction>()
            .mapNotNull { (it.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)?.name }
        assertEquals(listOf("onKeyboardTouchEvent", "morpheRamblerStockDispatchTouch"), wrappedTouchInvokes)

        // getInitialKeyboardState is wrapped with 7 registers, always invokes private
        // morpheRamblerStockInitialState, and clears ONLY bit 0x10000000000L via `& ~0x10000000000L`.
        val wrappedInit = langPickerClass.methods.single { it.name == "em" }
        val helperInit = langPickerClass.methods.single { it.name == "morpheRamblerStockInitialState" }
        assertEquals(7, wrappedInit.implementation!!.registerCount)
        assertEquals(3, helperInit.implementation!!.registerCount)
        assertTrue((helperInit.accessFlags and com.android.tools.smali.dexlib2.AccessFlags.PRIVATE.value) != 0)
        val wrappedInsns = wrappedInit.implementation!!.instructions.toList()
        val wrappedInvokes = wrappedInsns
            .filterIsInstance<com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction>()
            .mapNotNull { (it.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)?.name }
        assertEquals(listOf("morpheRamblerStockInitialState", "shouldClearNoImePickerState"), wrappedInvokes)
        val maskInsn = wrappedInsns.single { it.opcode == com.android.tools.smali.dexlib2.Opcode.CONST_WIDE }
            as com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
        assertEquals(0x10000000000L.inv(), maskInsn.wideLiteral)
        assertTrue(wrappedInsns.any { it.opcode == com.android.tools.smali.dexlib2.Opcode.AND_LONG_2ADDR })
        assertTrue(wrappedInsns.none { it.opcode == com.android.tools.smali.dexlib2.Opcode.CONST_WIDE_16 })
    }

    @Test
    fun spacebarTouchWrapperStacksCleanlyWithGboardWuV450ClipboardSelectAllInBothOrders() {
        fun makeSoftKeyboardView(): app.morphe.patcher.util.proxy.mutableTypes.MutableClass {
            val stockDispatch = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;",
                "dispatchTouchEvent",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        "Landroid/view/MotionEvent;",
                        emptySet(),
                        null,
                    ),
                ),
                "Z",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    6,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                            com.android.tools.smali.dexlib2.Opcode.CONST_4,
                            0,
                            1,
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN,
                            0,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            )
            return app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
                com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                    "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;",
                    com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                    "Landroid/widget/FrameLayout;",
                    emptyList(),
                    null,
                    emptySet(),
                    emptyList(),
                    listOf(stockDispatch),
                ),
            )
        }

        fun applyGboardWuV450ClipboardSelectAllTouchWrapper(
            skvClass: app.morphe.patcher.util.proxy.mutableTypes.MutableClass,
        ) {
            // Reproduces upstream GboardWu v4.5.0 GboardClipboardSelectAllPatch.wrapClipboardSelectAll:
            // renames dispatchTouchEvent -> jasondevClipboardStockTouch and builds the replacement
            // via plain addInstructions(0, ...) containing an internal `:stock` label.
            val target = skvClass.methods.single { it.name == "dispatchTouchEvent" }
            val stockImpl = target.implementation!!
            val helper = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    skvClass.type,
                    "jasondevClipboardStockTouch",
                    target.parameters,
                    "Z",
                    com.android.tools.smali.dexlib2.AccessFlags.PRIVATE.value or
                        com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
                    target.annotations,
                    target.hiddenApiRestrictions,
                    stockImpl,
                ),
            )
            skvClass.methods.remove(target)
            skvClass.methods.add(helper)
            val wrapper = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    skvClass.type,
                    "dispatchTouchEvent",
                    target.parameters,
                    "Z",
                    target.accessFlags,
                    emptySet(),
                    emptySet(),
                    com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(4),
                ),
            )
            app.morphe.patcher.extensions.InstructionExtensions.run {
                wrapper.addInstructions(
                    0,
                    """
                    invoke-static/range {p0 .. p1}, Ldev/jason/gboardpatches/extension/clipboard/GboardClipboardSelectAllRuntime;->interceptTouch(Ljava/lang/Object;Landroid/view/MotionEvent;)Z
                    move-result v0
                    if-eqz v0, :stock
                    return v0
                    :stock
                    invoke-direct/range {p0 .. p1}, ${skvClass.type}->jasondevClipboardStockTouch(Landroid/view/MotionEvent;)Z
                    move-result v0
                    return v0
                    """.trimIndent(),
                )
            }
            skvClass.methods.add(wrapper)
        }

        fun runRamblerSpacebarHook(
            skvClass: app.morphe.patcher.util.proxy.mutableTypes.MutableClass,
        ): app.morphe.patcher.util.proxy.mutableTypes.MutableClass {
            val agenticCtor = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lfhv;",
                "<init>",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        "Landroid/content/Context;",
                        emptySet(),
                        null,
                    ),
                ),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.CONSTRUCTOR.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    3,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            )
            val agenticClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
                com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                    "Lfhv;",
                    com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                    "Ljava/lang/Object;",
                    emptyList(),
                    null,
                    emptySet(),
                    emptyList(),
                    listOf(agenticCtor),
                ),
            )
            val consumeEvent = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lpvd;",
                "m",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        "Lohe;",
                        emptySet(),
                        null,
                    ),
                ),
                "Z",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    6,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                            com.android.tools.smali.dexlib2.Opcode.CONST_4,
                            0,
                            0,
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN,
                            0,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            )
            val initialState = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lpvd;",
                "em",
                listOf("Lfoo;", "Landroid/view/inputmethod/EditorInfo;").map {
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        it,
                        emptySet(),
                        null,
                    )
                },
                "J",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    3,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction51l(
                            com.android.tools.smali.dexlib2.Opcode.CONST_WIDE,
                            0,
                            0x10000000000L,
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_WIDE,
                            0,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            )
            val langPickerClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
                com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                    "Lpvd;",
                    com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                    "Ljava/lang/Object;",
                    emptyList(),
                    null,
                    emptySet(),
                    emptyList(),
                    listOf(consumeEvent, initialState),
                ),
            )
            installSpacebarTriggerHooks(
                AgenticExtensionTargets(agenticClass, agenticClass.methods.single(), 1),
                SpacebarTriggerTargets(
                    langPickerClass = langPickerClass,
                    consumeEventMethod = langPickerClass.methods.single { it.name == "m" },
                    initialStateMethod = langPickerClass.methods.single { it.name == "em" },
                    softKeyboardViewClass = skvClass,
                    softKeyboardDispatchTouchMethod = skvClass.methods.single { it.name == "dispatchTouchEvent" },
                    eventGetKeyDataMethod = "g",
                    eventActionField = "a",
                    keyDataCodeField = "d",
                    keyDataDataField = "f",
                    extGetContextMethod = "ae",
                    agenticIsActiveMethod = "aj",
                    agenticTriggerMethod = "C",
                    agenticClassName = "fhv",
                    agenticUiManagerField = "c",
                    uiManagerGetStateMethod = "h",
                ),
            )
            return langPickerClass
        }

        fun serializeAndVerifyBranches(
            cls: app.morphe.patcher.util.proxy.mutableTypes.MutableClass,
        ): Map<String, List<Pair<Int, Int>>> {
            val pool = com.android.tools.smali.dexlib2.writer.pool.DexPool(
                com.android.tools.smali.dexlib2.Opcodes.getDefault(),
            )
            pool.internClass(cls)
            val store = com.android.tools.smali.dexlib2.writer.io.MemoryDataStore()
            pool.writeTo(store)
            val dex = com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile(
                com.android.tools.smali.dexlib2.Opcodes.getDefault(),
                com.android.tools.smali.dexlib2.dexbacked.DexBuffer(store.data),
            )
            val serializedCls = dex.classes.single()
            val branchOffsetsByMethod = mutableMapOf<String, List<Pair<Int, Int>>>()
            for (method in serializedCls.methods) {
                val impl = method.implementation ?: continue
                val insns = impl.instructions.toList()
                val validOffsets = mutableSetOf<Int>()
                var addr = 0
                val addrByIdx = IntArray(insns.size)
                for (i in insns.indices) {
                    addrByIdx[i] = addr
                    validOffsets.add(addr)
                    addr += insns[i].codeUnits
                }
                val branches = mutableListOf<Pair<Int, Int>>()
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (insn is com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction) {
                        val offset = insn.codeOffset
                        val pc = addrByIdx[i]
                        assertTrue(
                            "${method.name} @0x${pc.toString(16)} must not have zero branch offset",
                            offset != 0,
                        )
                        val target = pc + offset
                        assertTrue(
                            "${method.name} @0x${pc.toString(16)} target 0x${target.toString(16)} must land on an instruction boundary (valid=$validOffsets)",
                            target in validOffsets,
                        )
                        branches.add(pc to offset)
                    }
                }
                branchOffsetsByMethod[method.name] = branches
            }
            return branchOffsetsByMethod
        }

        // Order 1: GboardWu v4.5.0 runs FIRST, Rambler Enhancements runs SECOND (the reported crash scenario).
        val skvWuFirst = makeSoftKeyboardView()
        applyGboardWuV450ClipboardSelectAllTouchWrapper(skvWuFirst)
        val lpClass = runRamblerSpacebarHook(skvWuFirst)
        val wuFirstBranches = serializeAndVerifyBranches(skvWuFirst)
        assertEquals(emptyList<Pair<Int, Int>>(), wuFirstBranches["dispatchTouchEvent"])
        assertEquals(listOf(4 to 3), wuFirstBranches["morpheRamblerStockDispatchTouch"])

        // Order 2: Rambler Enhancements runs FIRST, GboardWu v4.5.0 runs SECOND.
        val skvRamblerFirst = makeSoftKeyboardView()
        runRamblerSpacebarHook(skvRamblerFirst)
        applyGboardWuV450ClipboardSelectAllTouchWrapper(skvRamblerFirst)
        val ramblerFirstBranches = serializeAndVerifyBranches(skvRamblerFirst)
        assertEquals(listOf(4 to 3), ramblerFirstBranches["dispatchTouchEvent"])
        assertEquals(emptyList<Pair<Int, Int>>(), ramblerFirstBranches["jasondevClipboardStockTouch"])

        // Also verify our hardened getInitialKeyboardState wrapper survives another patch prepending
        // a 3-unit instruction at index 0 (internal `:rambler_stock_initial_state` label shifts cleanly).
        val wrappedInit = lpClass.methods.single { it.name == "em" }
        app.morphe.patcher.extensions.InstructionExtensions.run {
            wrappedInit.addInstructions(0, "invoke-static {}, Ljava/lang/System;->gc()V")
        }
        val lpBranches = serializeAndVerifyBranches(lpClass)
        assertTrue(lpBranches["em"]!!.isNotEmpty())
    }

    @Test
    fun nativeRequestCandidatesHookEnforcesRegisterBounds4To16() {
        fun makeRequestMethod(regCount: Int) = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lpbo;",
                "aa",
                listOf("I", "Z").map {
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        it,
                        emptySet(),
                        null,
                    )
                },
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    regCount,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        var threwLow = false
        try {
            installNativeRequestCandidatesHook(makeRequestMethod(3))
        } catch (_: app.morphe.patcher.patch.PatchException) {
            threwLow = true
        }
        assertTrue("registerCount=3 must fail closed so v0 cannot clobber p0", threwLow)

        var threwHigh = false
        try {
            installNativeRequestCandidatesHook(makeRequestMethod(17))
        } catch (_: app.morphe.patcher.patch.PatchException) {
            threwHigh = true
        }
        assertTrue("registerCount=17 must fail closed for 4-bit invoke-static", threwHigh)

        val okLow = makeRequestMethod(4)
        installNativeRequestCandidatesHook(okLow)
        assertEquals(
            com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC,
            okLow.implementation!!.instructions.first().opcode,
        )

        val okHigh = makeRequestMethod(16)
        installNativeRequestCandidatesHook(okHigh)
        assertEquals(
            com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC,
            okHigh.implementation!!.instructions.first().opcode,
        )
    }

    @Test
    fun agenticCtorStartupHookUsesInvokeStaticRangeForHighRegisterConstructors() {
        val highRegCtor = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lkov;",
                "<init>",
                listOf("Landroid/content/Context;", "La;", "Lb;", "Lc;", "Ld;").map {
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        it,
                        emptySet(),
                        null,
                    )
                },
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.CONSTRUCTOR.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    22,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc(
                            com.android.tools.smali.dexlib2.Opcode.INVOKE_DIRECT_RANGE,
                            16,
                            1,
                            com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
                                "Ladbc;",
                                "<init>",
                                emptyList(),
                                "V",
                            ),
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        val highRegClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lkov;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ladbc;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(highRegCtor),
            ),
        )
        val targets = AgenticExtensionTargets(highRegClass, highRegClass.methods.single(), 1)
        installAgenticCtorStartupHook(targets)
        val insns = targets.contextConstructor.implementation!!.instructions.toList()
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE, insns[1].opcode)
        val ref = (insns[1] as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            .reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertEquals("onRamblerStart", ref.name)
    }

    @Test
    fun nativeTextCandidatesAndHandleEventHooksEnforceRegisterSafety() {
        fun makeTextCandidatesMethod(regCount: Int) = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lpbh;",
                "K",
                listOf("Z").map {
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(it, emptySet(), null)
                },
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    regCount,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        val tcHigh = makeTextCandidatesMethod(20)
        installNativeTextCandidatesUpdatedHook(tcHigh)
        assertEquals(
            com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE,
            tcHigh.implementation!!.instructions.first().opcode,
        )

        fun makeHandleEventMethod(regCount: Int) = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lphr;",
                "aw",
                listOf("Lohe;").map {
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(it, emptySet(), null)
                },
                "Z",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    regCount,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                            com.android.tools.smali.dexlib2.Opcode.CONST_4,
                            0,
                            0,
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN,
                            0,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        var threwTooSmall = false
        try {
            installNativeHandleEventHook(makeHandleEventMethod(2))
        } catch (_: app.morphe.patcher.patch.PatchException) {
            threwTooSmall = true
        }
        assertTrue("registerCount=2 must fail closed so v0 cannot clobber p0", threwTooSmall)

        val heHigh = makeHandleEventMethod(20)
        installNativeHandleEventHook(heHigh)
        assertEquals(
            com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE,
            heHigh.implementation!!.instructions.first().opcode,
        )
    }

    @Test
    fun amoledIdempotencyChecksRuntimeHookNotColorBlack() {
        val surfaceFields = listOf("Lrmt;->a:I", "Lrmt;->b:I", "Lrmt;->c:I", "Lrmt;->d:I")
        val ctor = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lrmt;",
                "<init>",
                listOf("Landroid/content/Context;", "Z").map {
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(it, emptySet(), null)
                },
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.CONSTRUCTOR.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(5),
            ),
        )
        // Stock constructor already contains const/high16 0xff000000 (Color.BLACK) for an unrelated color!
        app.morphe.patcher.extensions.InstructionExtensions.run {
            ctor.addInstructions(
                0,
                """
                const/high16 v0, 0xff000000
                iput v0, p0, Lrmt;->a:I
                iput v0, p0, Lrmt;->b:I
                iput v0, p0, Lrmt;->c:I
                iput v0, p0, Lrmt;->d:I
                return-void
                """.trimIndent(),
            )
        }
        ctor.applyAmoledDarkPalette("Lrmt;->e:Z", surfaceFields)
        val firstCount = ctor.implementation!!.instructions.count { insn ->
            val ref = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            ref?.definingClass == SETTINGS_CLASS_TYPE && ref.name == "isAmoledDarkKeyboardEnabled"
        }
        assertEquals("Stock Color.BLACK must NOT prevent AMOLED hook injection", 1, firstCount)

        // Second call must be idempotent because isAmoledDarkKeyboardEnabled()Z is now present.
        ctor.applyAmoledDarkPalette("Lrmt;->e:Z", surfaceFields)
        val secondCount = ctor.implementation!!.instructions.count { insn ->
            val ref = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            ref?.definingClass == SETTINGS_CLASS_TYPE && ref.name == "isAmoledDarkKeyboardEnabled"
        }
        assertEquals("Second applyAmoledDarkPalette call must be idempotent", 1, secondCount)
    }

    @Test
    fun clipboardCallbackResolutionSkipsAbstractOnSwipedAndWrapsStockOverrides() {
        val rv = "Lrv;"
        val vh = "Lvh;"
        val emptyImpl = com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
            4,
            listOf(
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                    com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                ),
            ),
            emptyList(),
            emptyList(),
        )
        fun params(vararg types: String) = types.map {
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(it, emptySet(), null)
        }
        val baseCallback = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Llw;",
            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                com.android.tools.smali.dexlib2.AccessFlags.ABSTRACT.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                // Abstract onSwiped(VH, I)V
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    "Llw;",
                    "onSwiped",
                    params(vh, "I"),
                    "V",
                    com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                        com.android.tools.smali.dexlib2.AccessFlags.ABSTRACT.value,
                    emptySet(),
                    emptySet(),
                    null,
                ),
                // Concrete onSelectedChanged(VH, I)V
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    "Llw;",
                    "onSelectedChanged",
                    params(vh, "I"),
                    "V",
                    com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    emptyImpl,
                ),
                // Concrete clearView(RV, VH)V
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    "Llw;",
                    "clearView",
                    params(rv, vh),
                    "V",
                    com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    emptyImpl,
                ),
            ),
        )
        // Intermediate subclass overrides concrete onSwiped(VH, I)V (must STILL not be misidentified as onSelectedChanged!).
        val intermediate = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lma;",
            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                com.android.tools.smali.dexlib2.AccessFlags.ABSTRACT.value,
            "Llw;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    "Lma;",
                    "onSwiped",
                    params(vh, "I"),
                    "V",
                    com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    emptyImpl,
                ),
            ),
        )
        val (clearViewName, onSelectedName) = resolveItemTouchCallbackBaseMethods(
            superType = "Lma;",
            recyclerType = rv,
            holderType = vh,
            classesByType = mapOf("Lma;" to intermediate, "Llw;" to baseCallback),
        )
        assertEquals("clearView", clearViewName)
        assertEquals("onSelectedChanged", onSelectedName)

        // Now verify applyClipboardDragReorder wraps existing stock overrides of onSelectedChanged and clearView.
        val intRetImpl = com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
            4,
            listOf(
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                    com.android.tools.smali.dexlib2.Opcode.CONST_4,
                    0,
                    0,
                ),
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                    com.android.tools.smali.dexlib2.Opcode.RETURN,
                    0,
                ),
            ),
            emptyList(),
            emptyList(),
        )
        val drawImpl = com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
            10,
            listOf(
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                    com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                ),
            ),
            emptyList(),
            emptyList(),
        )
        val ownerClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lfqi;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Lma;",
                emptyList(),
                null,
                emptySet(),
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableField(
                        "Lfqi;",
                        "a",
                        "Ladapter;",
                        com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
                        null,
                        emptySet(),
                        emptySet(),
                    ),
                ),
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                        "Lfqi;",
                        "getMovementFlags",
                        params(rv, vh),
                        "I",
                        com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                        emptySet(),
                        emptySet(),
                        intRetImpl,
                    ),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                        "Lfqi;",
                        "onChildDraw",
                        params("Landroid/graphics/Canvas;", rv, vh, "F", "F", "I", "Z"),
                        "V",
                        com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                        emptySet(),
                        emptySet(),
                        drawImpl,
                    ),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                        "Lfqi;",
                        "isLongPressDragEnabled",
                        emptyList(),
                        "Z",
                        com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                        emptySet(),
                        emptySet(),
                        intRetImpl,
                    ),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                        "Lfqi;",
                        "onMove",
                        params(rv, vh, vh),
                        "Z",
                        com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                        emptySet(),
                        emptySet(),
                        intRetImpl,
                    ),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                        "Lfqi;",
                        "onSelectedChanged",
                        params(vh, "I"),
                        "V",
                        com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                        emptySet(),
                        emptySet(),
                        emptyImpl,
                    ),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                        "Lfqi;",
                        "clearView",
                        params(rv, vh),
                        "V",
                        com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                        emptySet(),
                        emptySet(),
                        emptyImpl,
                    ),
                ),
            ),
        )
        val targets = ClipboardTouchCallbackTargets(
            callbackClass = ownerClass,
            superClass = "Lma;",
            adapterFieldRef = "Lfqi;->a:Ladapter;",
            recyclerViewType = rv,
            viewHolderType = vh,
            getMovementFlagsMethod = ownerClass.methods.single { it.name == "getMovementFlags" },
            onChildDrawMethod = ownerClass.methods.single { it.name == "onChildDraw" },
            isLongPressDragMethod = ownerClass.methods.single { it.name == "isLongPressDragEnabled" },
            onMoveMethod = ownerClass.methods.single { it.name == "onMove" },
            clearViewMethodName = "clearView",
            onSelectedChangedMethodName = "onSelectedChanged",
        )
        applyClipboardDragReorder(targets)
        applyClipboardDragReorder(targets)

        assertTrue(ownerClass.methods.any { it.name == "ramblerStockOnSelectedChanged" })
        assertTrue(ownerClass.methods.any { it.name == "ramblerStockClearView" })
        val wrappedSelected = ownerClass.methods.single { it.name == "onSelectedChanged" }
        assertEquals(
            com.android.tools.smali.dexlib2.Opcode.INVOKE_DIRECT,
            wrappedSelected.implementation!!.instructions.first().opcode,
        )
        val wrappedClear = ownerClass.methods.single { it.name == "clearView" }
        assertEquals(
            com.android.tools.smali.dexlib2.Opcode.INVOKE_DIRECT,
            wrappedClear.implementation!!.instructions.first().opcode,
        )
    }

    @Test
    fun leadingInvokeSkipNeverSplitsInvokeFromMoveResult() {
        fun makeImeMethod(name: String, paramTypes: List<String>, regCount: Int, smali: String) =
            app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    "Lphr;",
                    name,
                    paramTypes.map {
                        com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(it, emptySet(), null)
                    },
                    "V",
                    com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(regCount),
                ),
            ).apply {
                app.morphe.patcher.extensions.InstructionExtensions.run {
                    addInstructions(0, smali.trimIndent())
                }
            }

        val onStart = makeImeMethod(
            "onStartInputView",
            listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
            5,
            """
            invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
            move-result-wide v0
            return-void
            """,
        )
        val onUpdate = makeImeMethod(
            "onUpdateSelection",
            listOf("I", "I", "I", "I", "I", "I"),
            9,
            """
            invoke-direct {p0}, Lphr;->helperObj()Ljava/lang/Object;
            move-result-object v0
            return-void
            """,
        )
        val onHidden = makeImeMethod("onWindowHidden", emptyList(), 2, "return-void")
        val onFinish = makeImeMethod(
            "onFinishInputView",
            listOf("Z"),
            4,
            """
            invoke-static/range {p0 .. p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;
            move-result-object v0
            return-void
            """,
        )
        val imeClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lphr;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(onStart, onUpdate, onHidden, onFinish),
            ),
        )
        installAtMentionLifecycleHooksOnClass(
            imeClass = imeClass,
            inputViewFieldRef = "Lphr;->iv:Lcom/google/android/libraries/inputmethod/inputview/InputView;",
        )

        val startInsns = imeClass.methods.single { it.name == "onStartInputView" }.implementation!!.instructions
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC, startInsns[0].opcode)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT_WIDE, startInsns[1].opcode)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE, startInsns[2].opcode)

        val updateInsns = imeClass.methods.single { it.name == "onUpdateSelection" }.implementation!!.instructions
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_DIRECT, updateInsns[0].opcode)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT_OBJECT, updateInsns[1].opcode)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_DIRECT, updateInsns[2].opcode)

        val finishInsns = imeClass.methods.single { it.name == "onFinishInputView" }.implementation!!.instructions
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE, finishInsns[0].opcode)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT_OBJECT, finishInsns[1].opcode)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE, finishInsns[2].opcode)
    }

    @Test
    fun banglaLiteEnforcesStrictMoveResultAliasAndWideRegisterSafety() {
        val testRule = "3. Test Hinglish Override Rule ".padEnd(240, 'x')
        val testRuleSha = java.security.MessageDigest.getInstance("SHA-256")
            .digest(testRule.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

        fun makeBuilder(smali: String) = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lkfd;",
                "build",
                listOf("Ljava/lang/String;", "Ljava/lang/String;").map {
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(it, emptySet(), null)
                },
                "Ljava/lang/String;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(8),
            ),
        ).apply {
            app.morphe.patcher.extensions.InstructionExtensions.run {
                addInstructions(0, smali.trimIndent())
            }
        }

        // 1. Non-immediate move-result-object (at idx+2 instead of idx+1) must fail closed.
        val nonImmediate = makeBuilder(
            """
            const-string v0, "$testRule"
            const-string v1, "{ENABLED_LANGUAGES}"
            invoke-virtual {p0, v1, p1}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;
            invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;
            move-result-object v2
            return-object v2
            """,
        )
        var threwNonImmediate = false
        try {
            analyzeBanglaLiteBuilder(nonImmediate, expectedHinglishSha256 = testRuleSha)
        } catch (_: app.morphe.patcher.patch.PatchException) {
            threwNonImmediate = true
        }
        assertTrue("move-result-object at idx+2 must fail closed", threwNonImmediate)

        // 2. promptResultRegister == languagesRegister (both p1=v7) must fail closed.
        val promptAlias = makeBuilder(
            """
            const-string v0, "$testRule"
            const-string v1, "{ENABLED_LANGUAGES}"
            invoke-virtual {p0, v1, p1}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;
            move-result-object p1
            return-object p1
            """,
        )
        val promptAliasTargets = analyzeBanglaLiteBuilder(promptAlias, expectedHinglishSha256 = testRuleSha)
        var threwPromptAlias = false
        try {
            installBanglaLiteScriptHooks(promptAliasTargets)
        } catch (_: app.morphe.patcher.patch.PatchException) {
            threwPromptAlias = true
        }
        assertTrue("promptResultRegister == languagesRegister must fail closed", threwPromptAlias)

        // 3. ruleRegister == languagesRegister (both v3) must fail closed.
        val ruleAlias = makeBuilder(
            """
            const-string v1, "{ENABLED_LANGUAGES}"
            invoke-virtual {p0, v1, v3}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;
            move-result-object v2
            const-string v3, "$testRule"
            return-object v2
            """,
        )
        val ruleAliasTargets = analyzeBanglaLiteBuilder(ruleAlias, expectedHinglishSha256 = testRuleSha)
        var threwRuleAlias = false
        try {
            installBanglaLiteScriptHooks(ruleAliasTargets)
        } catch (_: app.morphe.patcher.patch.PatchException) {
            threwRuleAlias = true
        }
        assertTrue("ruleRegister == languagesRegister must fail closed", threwRuleAlias)

        // 4. Wide write (`const-wide v2, 0x0`) clobbering languagesRegister (v3 = 2 + 1) must fail closed.
        val wideClobber1854 = makeBuilder(
            """
            const-string v0, "$testRule"
            const-wide/16 v2, 0x0
            const-string v1, "{ENABLED_LANGUAGES}"
            invoke-virtual {p0, v1, v3}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;
            move-result-object v4
            return-object v4
            """,
        )
        val wideClobberTargets = analyzeBanglaLiteBuilder(wideClobber1854, expectedHinglishSha256 = testRuleSha)
        var threwWideClobber = false
        try {
            installBanglaLiteScriptHooks(wideClobberTargets)
        } catch (_: app.morphe.patcher.patch.PatchException) {
            threwWideClobber = true
        }
        assertTrue("Wide write on languagesRegister - 1 must fail closed", threwWideClobber)

        // 5. Clean non-aliasing builder installs both hooks cleanly.
        val clean = makeBuilder(
            """
            const-string v0, "$testRule"
            const-string v1, "{ENABLED_LANGUAGES}"
            invoke-virtual {p0, v1, p1}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;
            move-result-object v2
            return-object v2
            """,
        )
        installBanglaLiteScriptHooks(analyzeBanglaLiteBuilder(clean, expectedHinglishSha256 = testRuleSha))
        val hookedNames = clean.implementation!!.instructions
            .filterIsInstance<com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction>()
            .mapNotNull { (it.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)?.name }
        assertTrue("selectHinglishOverrideRule" in hookedNames)
        assertTrue("rewriteCleanupPromptScriptGate" in hookedNames)
    }

    @Test
    fun dynamicResolverHandlesInvokeDirectRangeAndClearsStaleRegInts() {
        fun makeEnumClass(regCount: Int, clinitSmali: String): com.android.tools.smali.dexlib2.iface.ClassDef {
            val clinit = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    "Lsdo;",
                    "<clinit>",
                    emptyList(),
                    "V",
                    com.android.tools.smali.dexlib2.AccessFlags.STATIC.value or
                        com.android.tools.smali.dexlib2.AccessFlags.CONSTRUCTOR.value,
                    emptySet(),
                    emptySet(),
                    com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(regCount),
                ),
            ).apply {
                app.morphe.patcher.extensions.InstructionExtensions.run {
                    addInstructions(0, clinitSmali.trimIndent())
                }
            }
            return com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lsdo;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.ENUM.value,
                "Ljava/lang/Enum;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(clinit),
            )
        }

        // Stale v3=23 overwritten by const-string and by const-wide on v2 must NOT match,
        // while invoke-direct/range {v16 .. v19} with v19=23 MUST resolve field "z".
        val enumDef = makeEnumClass(
            22,
            """
            const/16 v3, 0x17
            const-string v3, "clobbered"
            new-instance v0, Lsdo;
            const-string v1, "A"
            const/4 v2, 0x0
            invoke-direct {v0, v1, v2, v3}, Lsdo;-><init>(Ljava/lang/String;II)V
            sput-object v0, Lsdo;->a:Lsdo;
            const/16 v3, 0x17
            const-wide/16 v2, 0x0
            invoke-direct {v0, v1, v4, v3}, Lsdo;-><init>(Ljava/lang/String;II)V
            sput-object v0, Lsdo;->b:Lsdo;
            new-instance v16, Lsdo;
            const-string v17, "Z"
            const/16 v18, 0x1
            const/16 v19, 0x17
            invoke-direct/range {v16 .. v19}, Lsdo;-><init>(Ljava/lang/String;II)V
            sput-object v16, Lsdo;->z:Lsdo;
            return-void
            """,
        )
        assertEquals("z", RamblerDynamicResolver.findEnumFieldForFeatureId(enumDef, 23))
    }

    @Test
    fun legacyWaveformCloseHookDefersAfterExternalLabelPatchAndSerializesCleanly() {
        val closeMethod = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lflb;",
                "i",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Z", emptySet(), null),
                ),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(6),
            ),
        )
        app.morphe.patcher.extensions.InstructionExtensions.run {
            closeMethod.addInstructions(
                0,
                """
                const/4 v0, 0x0
                return-void
                """.trimIndent(),
            )
            val fallbackTarget = closeMethod.implementation!!.instructions[1]
            // Simulate gboardRambler1803OfficialSelectorPatch.execute inserting preservePendingRamblerResetCleanup
            // with an ExternalLabel before ramblerSharedExtensionPatch.finalize hooks legacyCloseMethod.
            closeMethod.addInstructionsWithLabels(
                1,
                """
                if-eqz p1, :morphe_reset_fallback
                const/4 v0, 0x1
                """.trimIndent(),
                app.morphe.patcher.util.smali.ExternalLabel("morphe_reset_fallback", fallbackTarget),
            )
        }

        // Applying installLegacyWaveformCloseHook twice must be idempotent and prepend at index 0.
        installLegacyWaveformCloseHook(closeMethod)
        installLegacyWaveformCloseHook(closeMethod)

        val insns = closeMethod.implementation!!.instructions.toList()
        val firstRef = (insns[0] as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            .reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE, insns[0].opcode)
        assertEquals(LEGACY_WAVEFORM_RUNTIME_TYPE, firstRef.definingClass)
        assertEquals("onStop", firstRef.name)
        val stopCalls = insns.filterIsInstance<com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction>()
            .mapNotNull { it.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference }
            .count { it.definingClass == LEGACY_WAVEFORM_RUNTIME_TYPE && it.name == "onStop" }
        assertEquals(1, stopCalls)

        // Serialize to DEX and verify all branch offsets remain non-zero and instruction-aligned.
        val ownerClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lflb;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(closeMethod),
            ),
        )
        val pool = com.android.tools.smali.dexlib2.writer.pool.DexPool(
            com.android.tools.smali.dexlib2.Opcodes.getDefault(),
        )
        pool.internClass(ownerClass)
        val store = com.android.tools.smali.dexlib2.writer.io.MemoryDataStore()
        pool.writeTo(store)
        val dex = com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile(
            com.android.tools.smali.dexlib2.Opcodes.getDefault(),
            com.android.tools.smali.dexlib2.dexbacked.DexBuffer(store.data),
        )
        val serializedInsns = dex.classes.single().methods.single().implementation!!.instructions.toList()
        val validOffsets = mutableSetOf<Int>()
        var addr = 0
        val addrByIdx = IntArray(serializedInsns.size)
        for (idx in serializedInsns.indices) {
            addrByIdx[idx] = addr
            validOffsets.add(addr)
            addr += serializedInsns[idx].codeUnits
        }
        var checkedBranches = 0
        for (idx in serializedInsns.indices) {
            val insn = serializedInsns[idx]
            if (insn is com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction) {
                checkedBranches++
                assertTrue("Branch offset must be non-zero", insn.codeOffset != 0)
                assertTrue(
                    "Branch target must land on a valid instruction boundary",
                    (addrByIdx[idx] + insn.codeOffset) in validOffsets,
                )
            }
        }
        assertTrue("Expected at least one serialized branch instruction", checkedBranches >= 1)
    }

    @Test
    fun featureSelectionGatesMatchProductivityAndBanglaCapabilities() {
        for (standalone in listOf(
            RamblerFeature.AMOLED_DARK_KEYBOARD,
            RamblerFeature.CLIPBOARD_REORDER,
            RamblerFeature.WAVEFORM,
        )) {
            val selected = setOf(standalone)
            assertFalse(
                "$standalone must not install Toolbar Access Point or Spacebar hooks",
                needsProductivityAccessPointAndSpacebarHooks(selected),
            )
            assertFalse(needsSessionBundleHook(selected))
            assertFalse(needsActivateHook(selected))
            assertFalse(needsVoiceStartKeyboardSyncHook(selected))
        }

        val banglaPhoneticOnly = setOf(RamblerFeature.BANGLA_PHONETIC)
        assertTrue(needsSessionBundleHook(banglaPhoneticOnly))
        assertTrue(needsActivateHook(banglaPhoneticOnly))
        assertTrue(needsVoiceStartKeyboardSyncHook(banglaPhoneticOnly))
        assertFalse(needsProductivityAccessPointAndSpacebarHooks(banglaPhoneticOnly))

        val banglaLiteOnly = setOf(RamblerFeature.BANGLA_LITE_SCRIPT)
        assertFalse(needsSessionBundleHook(banglaLiteOnly))
        assertTrue(needsActivateHook(banglaLiteOnly))
        assertTrue(needsVoiceStartKeyboardSyncHook(banglaLiteOnly))
        assertFalse(needsProductivityAccessPointAndSpacebarHooks(banglaLiteOnly))

        val productivityOnly = setOf(RamblerFeature.PRODUCTIVITY_TOOLS)
        assertTrue(needsProductivityAccessPointAndSpacebarHooks(productivityOnly))
        assertTrue(needsActivateHook(productivityOnly))
        assertFalse(needsSessionBundleHook(productivityOnly))

        fun stubLifecycleMethod(name: String, params: List<String>) =
            app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    "Lfhv;",
                    name,
                    params.map {
                        com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(it, emptySet(), null)
                    },
                    "V",
                    com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                        6,
                        listOf(
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                                com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                            ),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            )

        val onStart = stubLifecycleMethod("f", listOf("Lyvx;"))
        val onStop = stubLifecycleMethod("fH", emptyList())
        installVoiceStartKeyboardSyncHook(VoiceLifecycleTargets(onStart, onStop))
        val startInsns = onStart.implementation!!.instructions.toList()
        assertEquals(2, startInsns.size)
        val syncRef = (startInsns[0] as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            .reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE, startInsns[0].opcode)
        assertEquals(TEXT_PIPELINE_TYPE, syncRef.definingClass)
        assertEquals("onVoiceStart", syncRef.name)
        assertEquals(1, onStop.implementation!!.instructions.size)
    }

    @Test
    fun agenticCtorStartupHookFailsClosedWithoutSuperInit() {
        val noSuperCtor = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            "Lfhv;",
            "<init>",
            listOf(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                    "Landroid/content/Context;",
                    emptySet(),
                    null,
                ),
            ),
            "V",
            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                com.android.tools.smali.dexlib2.AccessFlags.CONSTRUCTOR.value,
            emptySet(),
            emptySet(),
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                4,
                listOf(
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                        com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                    ),
                ),
                emptyList(),
                emptyList(),
            ),
        )
        val cls = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lfhv;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ladbc;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(noSuperCtor),
            ),
        )
        var threw = false
        try {
            installAgenticCtorStartupHook(AgenticExtensionTargets(cls, cls.methods.single(), 1))
        } catch (_: app.morphe.patcher.patch.PatchException) {
            threw = true
        }
        assertTrue("Missing super.<init> must fail closed with PatchException", threw)
    }

    @Test
    fun ramblerAutoStopDirectInvokeUsesRangeAboveSixteenRegistersAndFailsClosedBelowParamWords() {
        fun makeAutoStopTarget(regCount: Int) = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lkrm;",
                "e",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("I", emptySet(), null),
                ),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    regCount,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertEquals(
            "invoke-direct {p0, p1}, Lkrm;->morpheRamblerAutoStopLevel(I)V",
            dev.jason.gboardpatches.patches.gboard.features.rambler.buildAutoStopDirectInvoke(
                makeAutoStopTarget(16),
                "morpheRamblerAutoStopLevel",
                listOf("I"),
            ),
        )
        assertEquals(
            "invoke-direct/range {p0 .. p1}, Lkrm;->morpheRamblerAutoStopLevel(I)V",
            dev.jason.gboardpatches.patches.gboard.features.rambler.buildAutoStopDirectInvoke(
                makeAutoStopTarget(17),
                "morpheRamblerAutoStopLevel",
                listOf("I"),
            ),
        )
        var threw = false
        try {
            dev.jason.gboardpatches.patches.gboard.features.rambler.buildAutoStopDirectInvoke(
                makeAutoStopTarget(1),
                "morpheRamblerAutoStopLevel",
                listOf("I"),
            )
        } catch (_: app.morphe.patcher.patch.PatchException) {
            threw = true
        }
        assertTrue("registerCount < paramWords must fail closed with PatchException", threw)
    }

    @Test
    fun voiceOrbComputeInsetsHookCoversEveryReturnVoidPreservesBranchesIsIdempotentAndRangeSafe() {
        val insetsParam = listOf(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                "Landroid/inputmethodservice/InputMethodService\$Insets;",
                emptySet(),
                null,
            ),
        )
        // 21 registers (matching Lphr;->onComputeInsets in Gboard 18.5.4: p0=v19, p1=v20)
        // with two return-void exits and a conditional branch jumping directly to the second return-void.
        val computeInsets = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lphr;",
                "onComputeInsets",
                insetsParam,
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    21,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                            com.android.tools.smali.dexlib2.Opcode.CONST_4,
                            0,
                            0,
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t(
                            com.android.tools.smali.dexlib2.Opcode.IF_EQZ,
                            0,
                            3,
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                            com.android.tools.smali.dexlib2.Opcode.CONST_4,
                            1,
                            1,
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t(
                            com.android.tools.smali.dexlib2.Opcode.IF_EQZ,
                            1,
                            3,
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                            com.android.tools.smali.dexlib2.Opcode.CONST_4,
                            2,
                            2,
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        // Apply twice to verify idempotency.
        installVoiceOrbComputeInsetsHook(computeInsets)
        installVoiceOrbComputeInsetsHook(computeInsets)

        val insns = computeInsets.implementation!!.instructions.toList()
        val hookIndices = insns.indices.filter { idx ->
            val ref = (insns[idx] as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            ref?.definingClass == VOICE_ORB_RUNTIME_TYPE && ref.name == "adjustComputeInsets"
        }
        assertEquals("Expected exactly 2 adjustComputeInsets hooks (one per return-void)", 2, hookIndices.size)
        for (hookIdx in hookIndices) {
            val insn = insns[hookIdx]
            assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE, insn.opcode)
            val range = insn as com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
            assertEquals(19, range.startRegister)
            assertEquals(2, range.registerCount)
            assertEquals(
                "Each adjustComputeInsets call must be immediately followed by return-void",
                com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                insns[hookIdx + 1].opcode,
            )
        }
        val secondBranch = insns.filter { it.opcode == com.android.tools.smali.dexlib2.Opcode.IF_EQZ }[1]
            as com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
        assertEquals(
            "Branch targeting return-void must land on adjustComputeInsets, not skip over it",
            insns[hookIndices[1]].location.codeAddress,
            secondBranch.target.location.codeAddress,
        )

        // Verify DEX serialization succeeds with valid instruction-aligned branch targets.
        val owner = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lphr;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Landroid/inputmethodservice/InputMethodService;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(computeInsets),
            ),
        )
        val pool = com.android.tools.smali.dexlib2.writer.pool.DexPool(
            com.android.tools.smali.dexlib2.Opcodes.getDefault(),
        )
        pool.internClass(owner)
        val store = com.android.tools.smali.dexlib2.writer.io.MemoryDataStore()
        pool.writeTo(store)
        val dex = com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile(
            com.android.tools.smali.dexlib2.Opcodes.getDefault(),
            com.android.tools.smali.dexlib2.dexbacked.DexBuffer(store.data),
        )
        val serializedInsns = dex.classes.single().methods.single().implementation!!.instructions.toList()
        val validOffsets = mutableSetOf<Int>()
        var addr = 0
        val addrByIdx = IntArray(serializedInsns.size)
        for (idx in serializedInsns.indices) {
            addrByIdx[idx] = addr
            validOffsets.add(addr)
            addr += serializedInsns[idx].codeUnits
        }
        for (idx in serializedInsns.indices) {
            val insn = serializedInsns[idx]
            if (insn is com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction) {
                assertTrue("Branch offset must be non-zero", insn.codeOffset != 0)
                assertTrue(
                    "Branch target must land on a valid instruction boundary",
                    (addrByIdx[idx] + insn.codeOffset) in validOffsets,
                )
            }
        }

        // Register-count safety: < 2 registers must fail closed.
        val tinyMethod = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lphr;",
                "onComputeInsets",
                insetsParam,
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    1,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        var threwTiny = false
        try {
            installVoiceOrbComputeInsetsHook(tinyMethod)
        } catch (_: app.morphe.patcher.patch.PatchException) {
            threwTiny = true
        }
        assertTrue("onComputeInsets with registerCount < 2 must fail closed", threwTiny)
    }

    @Test
    fun voiceOrbConfigurationChangedHookPrependsRangeInvokeAtEntryAndIsIdempotent() {
        val cfgParam = listOf(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                "Landroid/content/res/Configuration;",
                emptySet(),
                null,
            ),
        )
        // 19 registers matching Lphr;->onConfigurationChanged in Gboard 18.5.4 (p0=v17, p1=v18).
        val onConfigChanged = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lphr;",
                "onConfigurationChanged",
                cfgParam,
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    19,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        installVoiceOrbConfigurationChangedHook(onConfigChanged)
        installVoiceOrbConfigurationChangedHook(onConfigChanged)

        val insns = onConfigChanged.implementation!!.instructions.toList()
        assertEquals(2, insns.size)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE, insns[0].opcode)
        val range = insns[0] as com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
        assertEquals(17, range.startRegister)
        assertEquals(2, range.registerCount)
        val ref = (insns[0] as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            .reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertEquals(VOICE_ORB_RUNTIME_TYPE, ref.definingClass)
        assertEquals("onConfigurationChanged", ref.name)
        assertEquals(
            listOf("Ljava/lang/Object;", "Landroid/content/res/Configuration;"),
            ref.parameterTypes.map { it.toString() },
        )
        assertEquals("V", ref.returnType)

        // Register-count safety: < 2 registers must fail closed.
        val tiny = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lphr;",
                "onConfigurationChanged",
                cfgParam,
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    1,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        var threwTiny = false
        try {
            installVoiceOrbConfigurationChangedHook(tiny)
        } catch (_: app.morphe.patcher.patch.PatchException) {
            threwTiny = true
        }
        assertTrue("onConfigurationChanged with registerCount < 2 must fail closed", threwTiny)
    }

    @Test
    fun floatingBottomBarSuppressionHookPrependsGuardWithExactSmaliAndIsIdempotent() {
        // Exact mirror of Lfln;->g()Lqcl; on Gboard 18.5.4 (1 register, static 0-arg).
        val modeSelect = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lfln;",
                "g",
                emptyList(),
                "Lqcl;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(1),
            ),
        ).apply {
            app.morphe.patcher.extensions.InstructionExtensions.run {
                addInstructions(
                    0,
                    """
                    invoke-static {}, Lmsg;->x()Z
                    move-result v0
                    if-eqz v0, :widget
                    sget-object v0, Lqcl;->a:Lqcl;
                    return-object v0
                    :widget
                    sget-object v0, Lqcl;->d:Lqcl;
                    return-object v0
                    """.trimIndent(),
                )
            }
        }

        // Apply twice to verify idempotency.
        installFloatingBottomBarSuppressionHook(modeSelect, "Lqcl;", "a")
        installFloatingBottomBarSuppressionHook(modeSelect, "Lqcl;", "a")

        val insns = modeSelect.implementation!!.instructions.toList()
        assertEquals(12, insns.size) // 5 prepended guard insns + 7 stock insns

        // Insn 0: invoke-static {}, RamblerVoiceOrbRuntime->isFloatingModeActive()Z
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC, insns[0].opcode)
        val activeRef = (insns[0] as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            .reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertEquals(VOICE_ORB_RUNTIME_TYPE, activeRef.definingClass)
        assertEquals("isFloatingModeActive", activeRef.name)
        assertEquals(emptyList<String>(), activeRef.parameterTypes.map { it.toString() })
        assertEquals("Z", activeRef.returnType)

        // Insn 1: move-result v0
        assertEquals(com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT, insns[1].opcode)
        assertEquals(0, (insns[1] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA)

        // Insn 2: if-eqz v0, :rambler_stock_ui_area -> jumps to original first insn (Lmsg;->x()Z at idx 5)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.IF_EQZ, insns[2].opcode)
        val guardBranch = insns[2] as com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
        assertEquals(
            "Guard branch must jump straight to original first instruction (Lmsg;->x()Z)",
            insns[5].location.codeAddress,
            guardBranch.target.location.codeAddress,
        )

        // Insn 3: sget-object v0, Lqcl;->a:Lqcl;
        assertEquals(com.android.tools.smali.dexlib2.Opcode.SGET_OBJECT, insns[3].opcode)
        val fieldRef = (insns[3] as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            .reference as com.android.tools.smali.dexlib2.iface.reference.FieldReference
        assertEquals("Lqcl;", fieldRef.definingClass)
        assertEquals("a", fieldRef.name)
        assertEquals("Lqcl;", fieldRef.type)

        // Insn 4: return-object v0
        assertEquals(com.android.tools.smali.dexlib2.Opcode.RETURN_OBJECT, insns[4].opcode)

        // Verify DEX serialization succeeds cleanly for 1-register method.
        val owner = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lfln;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(modeSelect),
            ),
        )
        val pool = com.android.tools.smali.dexlib2.writer.pool.DexPool(
            com.android.tools.smali.dexlib2.Opcodes.getDefault(),
        )
        pool.internClass(owner)
        val store = com.android.tools.smali.dexlib2.writer.io.MemoryDataStore()
        pool.writeTo(store)
        assertTrue(store.data.isNotEmpty())

        // Non-static method must fail closed so v0 cannot clobber p0 (this).
        val instanceMethod = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lfln;",
                "g",
                emptyList(),
                "Lqcl;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    1,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_OBJECT,
                            0,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        var threwNonStatic = false
        try {
            installFloatingBottomBarSuppressionHook(instanceMethod, "Lqcl;", "a")
        } catch (_: app.morphe.patcher.patch.PatchException) {
            threwNonStatic = true
        }
        assertTrue("Non-static mode selector must fail closed", threwNonStatic)
    }

    @Test
    fun resolveVoiceOrbTargetsResolvesAllHooksAndDefaultRamblerUiManagerAndFailsClosed() {
        fun makeMethod(
            owner: String,
            name: String,
            params: List<String>,
            ret: String,
            accessFlags: Int,
            regs: Int,
            smali: String,
        ) = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                owner,
                name,
                params.map { com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(it, emptySet(), null) },
                ret,
                accessFlags,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(regs),
            ),
        ).apply {
            app.morphe.patcher.extensions.InstructionExtensions.run {
                addInstructions(0, smali.trimIndent())
            }
        }

        val pub = com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value
        val pubStatic = pub or com.android.tools.smali.dexlib2.AccessFlags.STATIC.value
        val staticCtor = com.android.tools.smali.dexlib2.AccessFlags.STATIC.value or
            com.android.tools.smali.dexlib2.AccessFlags.CONSTRUCTOR.value

        val imeServiceClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/ImeSvc;",
            pub,
            "Landroid/inputmethodservice/InputMethodService;",
            emptyList(),
            null,
            emptySet(),
            listOf(
                com.android.tools.smali.dexlib2.immutable.ImmutableField(
                    "Lalt/ImeSvc;",
                    "iv",
                    "Lcom/google/android/libraries/inputmethod/inputview/InputView;",
                    pub,
                    null,
                    emptySet(),
                    emptySet(),
                ),
            ),
            listOf(
                makeMethod(
                    "Lalt/ImeSvc;",
                    "onComputeInsets",
                    listOf("Landroid/inputmethodservice/InputMethodService\$Insets;"),
                    "V",
                    pub,
                    4,
                    """
                    const/4 v0, 0x0
                    iput v0, p1, Landroid/inputmethodservice/InputMethodService${'$'}Insets;->visibleTopInsets:I
                    return-void
                    """,
                ),
                makeMethod(
                    "Lalt/ImeSvc;",
                    "onConfigurationChanged",
                    listOf("Landroid/content/res/Configuration;"),
                    "V",
                    pub,
                    3,
                    "return-void",
                ),
            ),
        )

        val switchSourceEnum = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/SrcEnum;",
            pub,
            "Ljava/lang/Enum;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                makeMethod(
                    "Lalt/SrcEnum;",
                    "<clinit>",
                    emptyList(),
                    "V",
                    staticCtor,
                    4,
                    """
                    new-instance v0, Lalt/SrcEnum;
                    const-string v1, "UNSPECIFIED"
                    const/4 v2, 0x0
                    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V
                    sput-object v0, Lalt/SrcEnum;->u:Lalt/SrcEnum;
                    new-instance v0, Lalt/SrcEnum;
                    const-string v1, "LANGUAGE_PICKER"
                    const/4 v2, 0x1
                    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V
                    sput-object v0, Lalt/SrcEnum;->lp:Lalt/SrcEnum;
                    return-void
                    """,
                ),
            ),
        )

        val enabledEntriesClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/EnabledEntries;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                makeMethod(
                    "Lalt/EnabledEntries;",
                    "getDumpableTag",
                    emptyList(),
                    "Ljava/lang/String;",
                    pub,
                    2,
                    """
                    const-string v0, "EnabledInputMethodEntriesNotification"
                    return-object v0
                    """,
                ),
                makeMethod(
                    "Lalt/EnabledEntries;",
                    "readAll",
                    emptyList(),
                    "Ljava/util/List;",
                    pubStatic,
                    1,
                    """
                    const/4 v0, 0x0
                    return-object v0
                    """,
                ),
            ),
        )

        val imeManagerClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/ImeMgr;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                makeMethod(
                    "Lalt/ImeMgr;",
                    "getDumpableTag",
                    emptyList(),
                    "Ljava/lang/String;",
                    pub,
                    2,
                    """
                    const-string v0, "InputMethodEntryManager"
                    return-object v0
                    """,
                ),
                makeMethod(
                    "Lalt/ImeMgr;",
                    "getInst",
                    listOf("Landroid/content/Context;"),
                    "Lalt/ImeMgr;",
                    pubStatic,
                    2,
                    """
                    const/4 v0, 0x0
                    return-object v0
                    """,
                ),
                makeMethod(
                    "Lalt/ImeMgr;",
                    "curEntry",
                    emptyList(),
                    "Lalt/Entry;",
                    pub,
                    2,
                    """
                    const/4 v0, 0x0
                    return-object v0
                    """,
                ),
                makeMethod(
                    "Lalt/ImeMgr;",
                    "swEntry",
                    listOf("Lalt/Entry;", "Lalt/SrcEnum;"),
                    "V",
                    pub,
                    4,
                    """
                    const-string v0, "setCurrentInputMethodEntry"
                    invoke-static {}, Lalt/EnabledEntries;->readAll()Ljava/util/List;
                    return-void
                    """,
                ),
            ),
        )

        val modeEnumClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/AccMode;",
            pub,
            "Ljava/lang/Enum;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                makeMethod(
                    "Lalt/AccMode;",
                    "<clinit>",
                    emptyList(),
                    "V",
                    staticCtor,
                    4,
                    """
                    new-instance v0, Lalt/AccMode;
                    const-string v1, "VOICE"
                    const/4 v2, 0x0
                    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V
                    sput-object v0, Lalt/AccMode;->vMode:Lalt/AccMode;
                    return-void
                    """,
                ),
            ),
        )

        val accessoryNotifClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/AccNotif;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                makeMethod(
                    "Lalt/AccNotif;",
                    "getDumpableTag",
                    emptyList(),
                    "Ljava/lang/String;",
                    pub,
                    2,
                    """
                    const-string v0, "AccessoryInputModeNotification"
                    return-object v0
                    """,
                ),
                makeMethod(
                    "Lalt/AccNotif;",
                    "isVk",
                    emptyList(),
                    "Z",
                    pubStatic,
                    1,
                    """
                    const/4 v0, 0x1
                    return v0
                    """,
                ),
                makeMethod(
                    "Lalt/AccNotif;",
                    "startMode",
                    listOf("Lalt/AccMode;", "Z"),
                    "V",
                    pubStatic,
                    3,
                    """
                    const-string v0, "AccessoryInputModeNotification.notifyStartMode->NotificationCenter.notify"
                    return-void
                    """,
                ),
                makeMethod(
                    "Lalt/AccNotif;",
                    "endModes",
                    listOf("[Lalt/AccMode;"),
                    "V",
                    pubStatic,
                    2,
                    """
                    const-string v0, "AccessoryInputModeNotification.notifyEndMode->NotificationCenter.notify"
                    return-void
                    """,
                ),
                makeMethod(
                    "Lalt/AccNotif;",
                    "openVoice",
                    emptyList(),
                    "V",
                    pubStatic,
                    2,
                    """
                    sget-object v0, Lalt/AccMode;->vMode:Lalt/AccMode;
                    const/4 v1, 0x0
                    invoke-static {v0, v1}, Lalt/AccNotif;->startMode(Lalt/AccMode;Z)V
                    return-void
                    """,
                ),
                makeMethod(
                    "Lalt/AccNotif;",
                    "closeVoice",
                    emptyList(),
                    "V",
                    pubStatic,
                    3,
                    """
                    const/4 v0, 0x1
                    new-array v0, v0, [Lalt/AccMode;
                    const/4 v1, 0x0
                    sget-object v2, Lalt/AccMode;->vMode:Lalt/AccMode;
                    aput-object v2, v0, v1
                    invoke-static {v0}, Lalt/AccNotif;->endModes([Lalt/AccMode;)V
                    return-void
                    """,
                ),
            ),
        )

        val viewAreaEnum = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/ViewArea;",
            pub,
            "Ljava/lang/Enum;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                makeMethod(
                    "Lalt/ViewArea;",
                    "<clinit>",
                    emptyList(),
                    "V",
                    staticCtor,
                    4,
                    """
                    new-instance v0, Lalt/ViewArea;
                    const-string v1, "HEADER"
                    const/4 v2, 0x0
                    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V
                    sput-object v0, Lalt/ViewArea;->vkArea:Lalt/ViewArea;
                    new-instance v0, Lalt/ViewArea;
                    const-string v1, "WIDGET"
                    const/4 v2, 0x1
                    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V
                    sput-object v0, Lalt/ViewArea;->widArea:Lalt/ViewArea;
                    return-void
                    """,
                ),
            ),
        )

        fun makeUiManager(modeSelectorSmali: String?) =
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lalt/UiMgr;",
                pub,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOfNotNull(
                    makeMethod(
                        "Lalt/UiMgr;",
                        "<clinit>",
                        emptyList(),
                        "V",
                        staticCtor,
                        1,
                        """
                        const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/DefaultRamblerUiManager"
                        return-void
                        """,
                    ),
                    modeSelectorSmali?.let { smali ->
                        makeMethod(
                            "Lalt/UiMgr;",
                            "pickArea",
                            emptyList(),
                            "Lalt/ViewArea;",
                            pubStatic,
                            1,
                            smali,
                        )
                    },
                ),
            )

        fun runResolver(classes: List<com.android.tools.smali.dexlib2.iface.ClassDef>): VoiceOrbTargets {
            val byType = classes.associateBy { it.type }
            val mutables = hashMapOf<String, app.morphe.patcher.util.proxy.mutableTypes.MutableClass>()
            return RamblerDynamicResolver.resolveVoiceOrbTargets(
                forEachClass = { block -> classes.forEach(block) },
                classDefByOrNull = { type -> byType[type] },
                mutableClassDefBy = { type ->
                    mutables.getOrPut(type) {
                        app.morphe.patcher.util.proxy.mutableTypes.MutableClass(byType.getValue(type))
                    }
                },
            )
        }

        // 1. Standard if-eqz branch (matches 18.5.4 Lfln;->g()Lqcl;).
        val uiMgrEqz = makeUiManager(
            """
            invoke-static {}, Lalt/AccNotif;->isVk()Z
            move-result v0
            if-eqz v0, :widget
            sget-object v0, Lalt/ViewArea;->vkArea:Lalt/ViewArea;
            return-object v0
            :widget
            sget-object v0, Lalt/ViewArea;->widArea:Lalt/ViewArea;
            return-object v0
            """,
        )
        val baseClasses = listOf(
            imeServiceClass,
            switchSourceEnum,
            enabledEntriesClass,
            imeManagerClass,
            modeEnumClass,
            accessoryNotifClass,
            viewAreaEnum,
        )
        val targetsEqz = runResolver(baseClasses + uiMgrEqz)
        assertEquals("Lalt/ImeSvc;", targetsEqz.computeInsetsMethod.definingClass)
        assertEquals("onComputeInsets", targetsEqz.computeInsetsMethod.name)
        assertEquals("onConfigurationChanged", targetsEqz.configurationChangedMethod?.name)
        assertEquals("alt.ImeMgr", targetsEqz.imeManagerClass)
        assertEquals("getInst", targetsEqz.imeManagerGetInstance)
        assertEquals("curEntry", targetsEqz.imeManagerGetCurrent)
        assertEquals("swEntry", targetsEqz.imeManagerSwitch)
        assertEquals("alt.EnabledEntries", targetsEqz.enabledEntriesClass)
        assertEquals("readAll", targetsEqz.enabledEntriesMethod)
        assertEquals("alt.SrcEnum", targetsEqz.switchSourceClass)
        assertEquals("lp", targetsEqz.switchSourceField)
        assertEquals("alt.AccNotif", targetsEqz.nativeToolbarClass)
        assertEquals("openVoice", targetsEqz.nativeToolbarOpen)
        assertEquals("closeVoice", targetsEqz.nativeToolbarClose)
        assertEquals("Lalt/UiMgr;", targetsEqz.ramblerUiModeSelectMethod?.definingClass)
        assertEquals("pickArea", targetsEqz.ramblerUiModeSelectMethod?.name)
        assertEquals("Lalt/ViewArea;", targetsEqz.ramblerUiVkAreaEnumType)
        assertEquals("vkArea", targetsEqz.ramblerUiVkAreaEnumField)

        // 2. Inverted if-nez branch must still pick vkArea (HEADER), never widArea (WIDGET).
        val uiMgrNez = makeUiManager(
            """
            invoke-static {}, Lalt/AccNotif;->isVk()Z
            move-result v0
            if-nez v0, :vk
            sget-object v0, Lalt/ViewArea;->widArea:Lalt/ViewArea;
            return-object v0
            :vk
            sget-object v0, Lalt/ViewArea;->vkArea:Lalt/ViewArea;
            return-object v0
            """,
        )
        val targetsNez = runResolver(baseClasses + uiMgrNez)
        assertEquals("pickArea", targetsNez.ramblerUiModeSelectMethod?.name)
        assertEquals("Lalt/ViewArea;", targetsNez.ramblerUiVkAreaEnumType)
        assertEquals("vkArea", targetsNez.ramblerUiVkAreaEnumField)

        // 3. Minimal synthetic DEX without DefaultRamblerUiManager returns null cleanly.
        val targetsMinimal = runResolver(baseClasses)
        assertEquals(null, targetsMinimal.ramblerUiModeSelectMethod)
        assertEquals(null, targetsMinimal.ramblerUiVkAreaEnumType)
        assertEquals(null, targetsMinimal.ramblerUiVkAreaEnumField)

        // 4. Fail-closed: DefaultRamblerUiManager exists, but mode selector is missing/mismatched.
        val brokenUiMgr = makeUiManager(null)
        var threwBroken = false
        try {
            runResolver(baseClasses + brokenUiMgr)
        } catch (_: app.morphe.patcher.patch.PatchException) {
            threwBroken = true
        }
        assertTrue(
            "DefaultRamblerUiManager present without valid mode selector must fail closed",
            threwBroken,
        )
    }

    @Test
    fun accessPointsPanelCompactHookPrependsRangeInvokeAtEntryAndIsIdempotent() {
        val intParams = listOf("I", "I").map {
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(it, emptySet(), null)
        }
        // 30 registers matching AccessPointsPanel.onMeasure(II)V in Gboard 18.5.4 (p0=v27, p1=v28, p2=v29).
        val onMeasure = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanel;",
                "onMeasure",
                intParams,
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PROTECTED.value or
                    com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    30,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        installAccessPointsPanelCompactHook(onMeasure)
        installAccessPointsPanelCompactHook(onMeasure)

        val insns = onMeasure.implementation!!.instructions.toList()
        assertEquals(2, insns.size)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE, insns[0].opcode)
        val range = insns[0] as com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
        assertEquals(27, range.startRegister)
        assertEquals(1, range.registerCount)
        val ref = (insns[0] as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            .reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertEquals(VOICE_ORB_RUNTIME_TYPE, ref.definingClass)
        assertEquals("compactLegacyAccessPointsPanel", ref.name)
        assertEquals(listOf("Landroid/view/ViewGroup;"), ref.parameterTypes.map { it.toString() })
        assertEquals("V", ref.returnType)

        // Verify DEX serialization succeeds for 30-register method.
        val panelClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanel;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Landroid/view/ViewGroup;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(onMeasure),
            ),
        )
        val pool = com.android.tools.smali.dexlib2.writer.pool.DexPool(
            com.android.tools.smali.dexlib2.Opcodes.getDefault(),
        )
        pool.internClass(panelClass)
        val store = com.android.tools.smali.dexlib2.writer.io.MemoryDataStore()
        pool.writeTo(store)
        assertTrue(store.data.isNotEmpty())

        // Register-count safety: < 3 registers must fail closed.
        val tinyMeasure = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanel;",
                "onMeasure",
                intParams,
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PROTECTED.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    2,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        var threwTiny = false
        try {
            installAccessPointsPanelCompactHook(tinyMeasure)
        } catch (_: app.morphe.patcher.patch.PatchException) {
            threwTiny = true
        }
        assertTrue("onMeasure with registerCount < 3 must fail closed", threwTiny)
    }

    @Test
    fun voiceOrbStandaloneGatingAndCombinedZeroDoubleHooking() {
        val voiceOrbOnly = setOf(RamblerFeature.VOICE_ORB)
        assertTrue(needsFlagHook(voiceOrbOnly))
        assertTrue(needsAccessPointHooks(voiceOrbOnly))
        assertFalse(
            "Standalone VOICE_ORB must not force Spacebar long-press hooks",
            needsProductivityAccessPointAndSpacebarHooks(voiceOrbOnly),
        )
        assertTrue(needsInputViewLifecycleHooks(voiceOrbOnly))
        assertTrue(needsWaveformAudioFeedHooks(voiceOrbOnly))
        assertFalse(needsSessionBundleHook(voiceOrbOnly))
        assertFalse(needsActivateHook(voiceOrbOnly))
        assertFalse(needsVoiceStartKeyboardSyncHook(voiceOrbOnly))

        // Standalone WAVEFORM, PRODUCTIVITY_TOOLS, AT_MENTION_SUGGESTIONS gating boundaries
        assertTrue(needsWaveformAudioFeedHooks(setOf(RamblerFeature.WAVEFORM)))
        assertFalse(needsInputViewLifecycleHooks(setOf(RamblerFeature.WAVEFORM)))
        assertFalse(needsAccessPointHooks(setOf(RamblerFeature.WAVEFORM)))
        assertFalse(needsFlagHook(setOf(RamblerFeature.WAVEFORM)))

        assertTrue(needsAccessPointHooks(setOf(RamblerFeature.PRODUCTIVITY_TOOLS)))
        assertTrue(needsProductivityAccessPointAndSpacebarHooks(setOf(RamblerFeature.PRODUCTIVITY_TOOLS)))
        assertFalse(needsWaveformAudioFeedHooks(setOf(RamblerFeature.PRODUCTIVITY_TOOLS)))
        assertFalse(needsInputViewLifecycleHooks(setOf(RamblerFeature.PRODUCTIVITY_TOOLS)))

        assertTrue(needsInputViewLifecycleHooks(setOf(RamblerFeature.AT_MENTION_SUGGESTIONS)))
        assertFalse(needsAccessPointHooks(setOf(RamblerFeature.AT_MENTION_SUGGESTIONS)))
        assertFalse(needsWaveformAudioFeedHooks(setOf(RamblerFeature.AT_MENTION_SUGGESTIONS)))

        val combined = setOf(
            RamblerFeature.VOICE_ORB,
            RamblerFeature.WAVEFORM,
            RamblerFeature.PRODUCTIVITY_TOOLS,
            RamblerFeature.AT_MENTION_SUGGESTIONS,
        )
        assertTrue(needsFlagHook(combined))
        assertTrue(needsAccessPointHooks(combined))
        assertTrue(needsProductivityAccessPointAndSpacebarHooks(combined))
        assertTrue(needsInputViewLifecycleHooks(combined))
        assertTrue(needsWaveformAudioFeedHooks(combined))

        fun makeVoidMethod(
            cls: String,
            name: String,
            params: List<String>,
            regs: Int,
            isStatic: Boolean = false,
        ) = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                cls,
                name,
                params.map {
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(it, emptySet(), null)
                },
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    (if (isStatic) com.android.tools.smali.dexlib2.AccessFlags.STATIC.value else 0),
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    regs,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        fun countCalls(
            method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
            owner: String,
            name: String,
        ): Int = method.implementation!!.instructions
            .filterIsInstance<com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction>()
            .mapNotNull { it.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference }
            .count { it.definingClass == owner && it.name == name }

        // 1. Waveform audio feed: combined WAVEFORM + VOICE_ORB produces zero double-hooking.
        val drawableClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lfkl;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Landroid/graphics/drawable/Drawable;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                emptyList(),
            ),
        )
        val drawMethod = makeVoidMethod("Lfkl;", "draw", listOf("Landroid/graphics/Canvas;"), 4)
        val attachMethod = makeVoidMethod("Lflb;", "attach", listOf("Landroid/view/View;", "Lfkl;"), 5)
        val speechMethod = makeVoidMethod(
            "Lflb;",
            "speechLevel",
            listOf("I", "Lfkl;", "Landroid/view/View;"),
            5,
            isStatic = true,
        )
        val legacyStart = makeVoidMethod("Lflb;", "start", emptyList(), 3)
        val legacyLevel = makeVoidMethod("Lflb;", "level", listOf("I"), 18)
        val legacyProcessing = makeVoidMethod("Lflb;", "processing", emptyList(), 18)
        val legacyDone = makeVoidMethod("Lflb;", "done", emptyList(), 18)
        val legacyClose = makeVoidMethod("Lflb;", "i", listOf("Z"), 6)

        val wfTargets = WaveformTargets(
            shaderType = "Lfkm;",
            drawableClass = drawableClass,
            drawMethod = drawMethod,
            attachMethod = attachMethod,
            speechLevelMethod = speechMethod,
            drawableShaderField = "e",
            drawableCornerRadiusField = "h",
            shaderProcessingField = "l",
            shaderCollapsingField = "i",
            shaderExitFadeField = "j",
            shaderGlobalAlphaField = "o",
            legacyControllerType = "Lflb;",
            legacyViewField = "e",
            legacyStartMethod = legacyStart,
            legacyLevelMethod = legacyLevel,
            legacyProcessingMethod = legacyProcessing,
            legacyDoneMethod = legacyDone,
            legacyCloseMethod = legacyClose,
        )

        // Simulate WAVEFORM execute already installing the 5 audio-feed hooks before finalize runs.
        app.morphe.patcher.extensions.InstructionExtensions.run {
            speechMethod.addInstructions(
                0,
                "invoke-static {p0, p1, p2}, $WAVEFORM_RUNTIME_TYPE->onSpeechLevel(ILandroid/graphics/drawable/Drawable;Landroid/view/View;)V",
            )
            legacyStart.addInstructions(0, "invoke-static {}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onSessionStart()V")
            legacyLevel.addInstructions(
                0,
                "invoke-static/range {p0 .. p1}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onListeningLevel(Ljava/lang/Object;I)V",
            )
            legacyProcessing.addInstructions(
                0,
                "invoke-static/range {p0 .. p0}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onProcessing(Ljava/lang/Object;)V",
            )
            legacyDone.addInstructions(
                0,
                "invoke-static/range {p0 .. p0}, $LEGACY_WAVEFORM_RUNTIME_TYPE->onStop(Ljava/lang/Object;)V",
            )
        }
        installWaveformAudioFeedHooks(wfTargets)
        installWaveformAudioFeedHooks(wfTargets)

        assertEquals(1, countCalls(speechMethod, WAVEFORM_RUNTIME_TYPE, "onSpeechLevel"))
        assertEquals(1, countCalls(legacyStart, LEGACY_WAVEFORM_RUNTIME_TYPE, "onSessionStart"))
        assertEquals(1, countCalls(legacyLevel, LEGACY_WAVEFORM_RUNTIME_TYPE, "onListeningLevel"))
        assertEquals(1, countCalls(legacyProcessing, LEGACY_WAVEFORM_RUNTIME_TYPE, "onProcessing"))
        assertEquals(1, countCalls(legacyDone, LEGACY_WAVEFORM_RUNTIME_TYPE, "onStop"))
        assertEquals(1, countCalls(legacyClose, LEGACY_WAVEFORM_RUNTIME_TYPE, "onStop"))

        // Standalone VOICE_ORB (without WAVEFORM execute): installs all 6 audio-feed hooks, leaves draw/attach untouched.
        val standaloneWf = WaveformTargets(
            shaderType = "Lfkm;",
            drawableClass = drawableClass,
            drawMethod = makeVoidMethod("Lfkl;", "draw", listOf("Landroid/graphics/Canvas;"), 4),
            attachMethod = makeVoidMethod("Lflb;", "attach", listOf("Landroid/view/View;", "Lfkl;"), 5),
            speechLevelMethod = makeVoidMethod(
                "Lflb;",
                "speechLevel",
                listOf("I", "Lfkl;", "Landroid/view/View;"),
                18,
                isStatic = true,
            ),
            drawableShaderField = "e",
            drawableCornerRadiusField = "h",
            shaderProcessingField = "l",
            shaderCollapsingField = "i",
            shaderExitFadeField = "j",
            shaderGlobalAlphaField = "o",
            legacyControllerType = "Lflb;",
            legacyViewField = "e",
            legacyStartMethod = makeVoidMethod("Lflb;", "start", emptyList(), 3),
            legacyLevelMethod = makeVoidMethod("Lflb;", "level", listOf("I"), 18),
            legacyProcessingMethod = makeVoidMethod("Lflb;", "processing", emptyList(), 18),
            legacyDoneMethod = makeVoidMethod("Lflb;", "done", emptyList(), 18),
            legacyCloseMethod = makeVoidMethod("Lflb;", "i", listOf("Z"), 6),
        )
        installWaveformAudioFeedHooks(standaloneWf)
        assertEquals(1, countCalls(standaloneWf.speechLevelMethod, WAVEFORM_RUNTIME_TYPE, "onSpeechLevel"))
        assertEquals(1, countCalls(standaloneWf.legacyStartMethod, LEGACY_WAVEFORM_RUNTIME_TYPE, "onSessionStart"))
        assertEquals(1, countCalls(standaloneWf.legacyLevelMethod, LEGACY_WAVEFORM_RUNTIME_TYPE, "onListeningLevel"))
        assertEquals(1, countCalls(standaloneWf.legacyProcessingMethod, LEGACY_WAVEFORM_RUNTIME_TYPE, "onProcessing"))
        assertEquals(1, countCalls(standaloneWf.legacyDoneMethod, LEGACY_WAVEFORM_RUNTIME_TYPE, "onStop"))
        assertEquals(1, countCalls(standaloneWf.legacyCloseMethod, LEGACY_WAVEFORM_RUNTIME_TYPE, "onStop"))
        assertEquals(1, standaloneWf.drawMethod.implementation!!.instructions.size)
        assertEquals(1, standaloneWf.attachMethod.implementation!!.instructions.size)

        // 2. InputView lifecycle hooks: combined VOICE_ORB + AT_MENTION_SUGGESTIONS produces zero double-hooking.
        val imeClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lphr;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Landroid/inputmethodservice/InputMethodService;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(
                    makeVoidMethod("Lphr;", "onStartInputView", listOf("Landroid/view/inputmethod/EditorInfo;", "Z"), 24),
                    makeVoidMethod("Lphr;", "onUpdateSelection", listOf("I", "I", "I", "I", "I", "I"), 8),
                    makeVoidMethod("Lphr;", "onViewClicked", listOf("Z"), 3),
                    app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
                        com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                            "Lphr;",
                            "onShowInputRequested",
                            listOf(
                                com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("I", emptySet(), null),
                                com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Z", emptySet(), null),
                            ),
                            "Z",
                            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                            emptySet(),
                            emptySet(),
                            com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                                7,
                                listOf(
                                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                                        com.android.tools.smali.dexlib2.Opcode.CONST_4, 0, 1,
                                    ),
                                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                                        com.android.tools.smali.dexlib2.Opcode.RETURN, 0,
                                    ),
                                ),
                                emptyList(),
                                emptyList(),
                            ),
                        ),
                    ),
                    makeVoidMethod("Lphr;", "onWindowHidden", emptyList(), 4),
                    makeVoidMethod("Lphr;", "onFinishInputView", listOf("Z"), 13),
                ),
            ),
        )
        installInputViewLifecycleHooksOnClass(imeClass)
        installAtMentionLifecycleHooksOnClass(
            imeClass = imeClass,
            inputViewFieldRef = "Lphr;->i:Lcom/google/android/libraries/inputmethod/inputview/InputView;",
        )
        installInputViewLifecycleHooksOnClass(imeClass)
        val onStart = imeClass.methods.single { it.name == "onStartInputView" }
        val onUpdate = imeClass.methods.single { it.name == "onUpdateSelection" }
        val onViewClicked = imeClass.methods.single { it.name == "onViewClicked" }
        val onShowRequested = imeClass.methods.single { it.name == "onShowInputRequested" }
        val onHidden = imeClass.methods.single { it.name == "onWindowHidden" }
        val onFinish = imeClass.methods.single { it.name == "onFinishInputView" }
        assertEquals(1, countCalls(onStart, AT_MENTION_STRIP_RUNTIME_TYPE, "onInputViewStarted"))
        assertEquals(1, countCalls(onUpdate, "Lphr;", "ramblerBanglaVoiceOrbSelection"))
        assertEquals(1, countCalls(onUpdate, "Lphr;", "ramblerBanglaAtMentionSelection"))
        assertEquals(1, countCalls(onViewClicked, "Lphr;", "ramblerBanglaVoiceOrbViewClicked"))
        assertEquals(1, countCalls(onShowRequested, "Lphr;", "ramblerBanglaVoiceOrbShowRequested"))
        assertEquals(1, countCalls(onHidden, AT_MENTION_STRIP_RUNTIME_TYPE, "onInputWindowHidden"))
        assertEquals(1, countCalls(onFinish, AT_MENTION_STRIP_RUNTIME_TYPE, "onInputViewFinished"))

        // 3. AgenticDictationExtension capture: combined VOICE_ORB + PRODUCTIVITY_TOOLS produces zero double-hooking.
        val agenticCtor = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lfhv;",
                "<init>",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        "Landroid/content/Context;",
                        emptySet(),
                        null,
                    ),
                ),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.CONSTRUCTOR.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    6,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        val agenticClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lfhv;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(agenticCtor),
            ),
        )
        val agenticTargets = AgenticExtensionTargets(agenticClass, agenticClass.methods.single(), 1)
        val consumeMethod = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lpvd;",
                "m",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Lohe;", emptySet(), null),
                ),
                "Z",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    4,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                            com.android.tools.smali.dexlib2.Opcode.CONST_4,
                            0,
                            0,
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN,
                            0,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        val initStateMethod = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lpvd;",
                "initState",
                listOf("Landroid/content/Context;", "Landroid/view/inputmethod/EditorInfo;").map {
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(it, emptySet(), null)
                },
                "J",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    5,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction51l(
                            com.android.tools.smali.dexlib2.Opcode.CONST_WIDE,
                            0,
                            0x10000000000L,
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_WIDE,
                            0,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        val langPickerClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lpvd;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(consumeMethod, initStateMethod),
            ),
        )
        val spTargets = SpacebarTriggerTargets(
            langPickerClass = langPickerClass,
            consumeEventMethod = langPickerClass.methods.single { it.name == "m" },
            initialStateMethod = langPickerClass.methods.single { it.name == "initState" },
            softKeyboardViewClass = null,
            softKeyboardDispatchTouchMethod = null,
            eventGetKeyDataMethod = "g",
            eventActionField = "a",
            keyDataCodeField = "c",
            keyDataDataField = "e",
            extGetContextMethod = "ac",
            agenticIsActiveMethod = "ag",
            agenticTriggerMethod = "C",
            agenticClassName = "fhv",
            agenticUiManagerField = "c",
            uiManagerGetStateMethod = "h",
        )
        installAgenticExtensionCaptureHook(agenticTargets)
        installSpacebarTriggerHooks(agenticTargets, spTargets)
        installSpacebarTriggerHooks(agenticTargets, spTargets)
        assertEquals(1, countCalls(agenticTargets.contextConstructor, SPACEBAR_TRIGGER_TYPE, "onAgenticExtensionCreated"))
        assertEquals(1, countCalls(spTargets.consumeEventMethod, SPACEBAR_TRIGGER_TYPE, "maybeHandleSpaceLongPress"))
    }

    @Test
    fun dynamicConfigClinitWritesVoiceOrbFlagAndResolvedOrDefaultBindings() {
        fun makeConfigClass() = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                DYNAMIC_CONFIG_TYPE,
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                emptyList(),
            ),
        )

        fun extractStrings(cls: app.morphe.patcher.util.proxy.mutableTypes.MutableClass): Map<String, String> {
            val insns = cls.methods.single { it.name == "<clinit>" }.implementation!!.instructions.toList()
            val out = mutableMapOf<String, String>()
            for (i in 1 until insns.size) {
                if (insns[i].opcode == com.android.tools.smali.dexlib2.Opcode.SPUT_OBJECT) {
                    val fRef = (insns[i] as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        ?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference ?: continue
                    val sRef = (insns[i - 1] as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        ?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference ?: continue
                    out[fRef.name] = sRef.string
                }
            }
            return out
        }

        fun extractBooleans(cls: app.morphe.patcher.util.proxy.mutableTypes.MutableClass): Map<String, Boolean> {
            val insns = cls.methods.single { it.name == "<clinit>" }.implementation!!.instructions.toList()
            val out = mutableMapOf<String, Boolean>()
            for (i in 1 until insns.size) {
                if (insns[i].opcode == com.android.tools.smali.dexlib2.Opcode.SPUT_BOOLEAN) {
                    val fRef = (insns[i] as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        ?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference ?: continue
                    val lit = (insns[i - 1] as? com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction)
                        ?.narrowLiteral ?: continue
                    out[fRef.name] = lit != 0
                }
            }
            return out
        }

        val dummyComputeInsets = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lphr;",
                "onComputeInsets",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        "Landroid/inputmethodservice/InputMethodService\$Insets;",
                        emptySet(),
                        null,
                    ),
                ),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    2,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        val resolvedConfig = makeConfigClass()
        val resolvedState = RamblerPatchRunState().apply {
            selectedFeatures.add(RamblerFeature.VOICE_ORB)
            voiceOrbTargets = VoiceOrbTargets(
                computeInsetsMethod = dummyComputeInsets,
                configurationChangedMethod = null,
                accessPointsPanelMeasureMethod = null,
                imeManagerClass = "aaa",
                imeManagerGetInstance = "getI",
                imeManagerGetCurrent = "curE",
                imeManagerSwitch = "swE",
                enabledEntriesClass = "bbb",
                enabledEntriesMethod = "enM",
                switchSourceClass = "ccc",
                switchSourceField = "srcF",
                nativeToolbarClass = "ddd",
                nativeToolbarOpen = "openV",
                nativeToolbarClose = "closeV",
            )
        }
        rewriteDynamicConfigClinitOnClass(resolvedConfig, resolvedState)
        assertEquals(true, extractBooleans(resolvedConfig)["FEATURE_VOICE_ORB"])
        val resolvedStrings = extractStrings(resolvedConfig)
        assertEquals("aaa", resolvedStrings["VOICE_ORB_IME_MANAGER_CLASS"])
        assertEquals("getI", resolvedStrings["VOICE_ORB_IME_MANAGER_GET_INSTANCE_METHOD"])
        assertEquals("curE", resolvedStrings["VOICE_ORB_IME_MANAGER_GET_CURRENT_METHOD"])
        assertEquals("swE", resolvedStrings["VOICE_ORB_IME_MANAGER_SWITCH_METHOD"])
        assertEquals("bbb", resolvedStrings["VOICE_ORB_ENABLED_ENTRIES_CLASS"])
        assertEquals("enM", resolvedStrings["VOICE_ORB_ENABLED_ENTRIES_METHOD"])
        assertEquals("ccc", resolvedStrings["VOICE_ORB_SWITCH_SOURCE_CLASS"])
        assertEquals("srcF", resolvedStrings["VOICE_ORB_SWITCH_SOURCE_FIELD"])
        assertEquals("ddd", resolvedStrings["VOICE_ORB_NATIVE_TOOLBAR_CLASS"])
        assertEquals("openV", resolvedStrings["VOICE_ORB_NATIVE_TOOLBAR_OPEN_METHOD"])
        assertEquals("closeV", resolvedStrings["VOICE_ORB_NATIVE_TOOLBAR_CLOSE_METHOD"])

        val defaultConfig = makeConfigClass()
        val defaultState = RamblerPatchRunState().apply {
            selectedFeatures.add(RamblerFeature.WAVEFORM)
        }
        rewriteDynamicConfigClinitOnClass(defaultConfig, defaultState)
        assertEquals(false, extractBooleans(defaultConfig)["FEATURE_VOICE_ORB"])
        val defaultStrings = extractStrings(defaultConfig)
        assertEquals("pga", defaultStrings["VOICE_ORB_IME_MANAGER_CLASS"])
        assertEquals("F", defaultStrings["VOICE_ORB_IME_MANAGER_GET_INSTANCE_METHOD"])
        assertEquals("C", defaultStrings["VOICE_ORB_IME_MANAGER_GET_CURRENT_METHOD"])
        assertEquals("l", defaultStrings["VOICE_ORB_IME_MANAGER_SWITCH_METHOD"])
        assertEquals("peu", defaultStrings["VOICE_ORB_ENABLED_ENTRIES_CLASS"])
        assertEquals("a", defaultStrings["VOICE_ORB_ENABLED_ENTRIES_METHOD"])
        assertEquals("pfi", defaultStrings["VOICE_ORB_SWITCH_SOURCE_CLASS"])
        assertEquals("c", defaultStrings["VOICE_ORB_SWITCH_SOURCE_FIELD"])
        assertEquals("msg", defaultStrings["VOICE_ORB_NATIVE_TOOLBAR_CLASS"])
        assertEquals("p", defaultStrings["VOICE_ORB_NATIVE_TOOLBAR_OPEN_METHOD"])
        assertEquals("k", defaultStrings["VOICE_ORB_NATIVE_TOOLBAR_CLOSE_METHOD"])
    }

    @Test
    fun dynamicResolverFindsEnumFieldByNameAcrossEnumInitAndInvokeRange() {
        val clinit = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lpfi;",
                "<clinit>",
                emptyList(),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.STATIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.CONSTRUCTOR.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(20),
            ),
        ).apply {
            app.morphe.patcher.extensions.InstructionExtensions.run {
                addInstructions(
                    0,
                    """
                    const-string v1, "LANGUAGE_PICKER"
                    const/4 v1, 0x0
                    new-instance v0, Lpfi;
                    const/4 v2, 0x0
                    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V
                    sput-object v0, Lpfi;->a:Lpfi;
                    new-instance v16, Lpfi;
                    const-string v17, "LANGUAGE_PICKER"
                    const/16 v18, 0x2
                    invoke-direct/range {v16 .. v18}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V
                    sput-object v16, Lpfi;->c:Lpfi;
                    return-void
                    """.trimIndent(),
                )
            }
        }
        val enumDef = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lpfi;",
            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                com.android.tools.smali.dexlib2.AccessFlags.ENUM.value,
            "Ljava/lang/Enum;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(clinit),
        )
        assertEquals("c", RamblerDynamicResolver.findEnumFieldByName(enumDef, "LANGUAGE_PICKER"))
        assertEquals(null, RamblerDynamicResolver.findEnumFieldByName(enumDef, "NON_EXISTENT"))
    }

    @Test
    fun nativeVoiceToolbarRamblerFixInsertsGuardIsIdempotentAndValidatesBranches() {
        val listenerMethod = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lkrt;",
                "gi",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Lqch;", emptySet(), null),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Lqcl;", emptySet(), null),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Landroid/view/View;", emptySet(), null),
                ),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(7),
            ),
        ).apply {
            app.morphe.patcher.extensions.InstructionExtensions.run {
                addInstructionsWithLabels(
                    0,
                    """
                    iget v4, p0, Lkrt;->cid:I
                    iget-object v3, p0, Lkrt;->a:Lkru;
                    const/4 v0, 0x0
                    if-eqz v4, :header
                    invoke-static {}, Lmsg;->a()Lmqz;
                    move-result-object v4
                    iget-object v1, v3, Lkru;->d:Lmqz;
                    sget-object v2, Lmqz;->c:Lmqz;
                    if-ne v1, v2, :skip
                    if-eq v4, v2, :skip
                    if-eqz v4, :skip
                    const/4 v4, 0x0
                    iput-object v4, v3, Lkru;->d:Lmqz;
                    invoke-virtual {v3}, Lkru;->stopVoice()V
                    return-void
                    :skip
                    iget-boolean v1, v3, Lkru;->e:Z
                    return-void
                    :header
                    iput-boolean v0, v3, Lkru;->h:Z
                    return-void
                    """.trimIndent(),
                )
            }
        }

        // Insert right after if-eqz v4, :skip (index 10 -> insertIndex = 11); :skip is index 15.
        val targets = NativeVoiceToolbarRamblerFixTargets(
            listenerMethod = listenerMethod,
            insertIndex = 11,
            skipTargetIndex = 15,
            currentModeRegister = 4,
            startedRegister = 1,
            facilitatorRegister = 3,
            voiceEnumRegister = 2,
            modeEnumType = "Lmqz;",
            ramblerEnumField = "d",
            facilitatorType = "Lkru;",
            facilitatorModeField = "d",
        )

        // Idempotent across repeated calls.
        installNativeVoiceToolbarRamblerFixHook(targets)
        val countAfterFirst = listenerMethod.implementation!!.instructions.size
        installNativeVoiceToolbarRamblerFixHook(targets)
        val insns = listenerMethod.implementation!!.instructions
        assertEquals(
            "Second installNativeVoiceToolbarRamblerFixHook call must be a no-op",
            countAfterFirst,
            insns.size,
        )

        // Verify inserted guard structure: sget-object v1, Lmqz->d; if-ne v4, v1; iput-object v4, v3, Lkru->d; goto/16 :skip
        val sgetRamblerIdx = insns.indexOfFirst { insn ->
            insn.opcode == com.android.tools.smali.dexlib2.Opcode.SGET_OBJECT &&
                ((insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                    ?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference)
                    ?.let { it.definingClass == "Lmqz;" && it.name == "d" } == true
        }
        assertEquals(11, sgetRamblerIdx)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.IF_NE, insns[sgetRamblerIdx + 1].opcode)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.IPUT_OBJECT, insns[sgetRamblerIdx + 2].opcode)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.GOTO_16, insns[sgetRamblerIdx + 3].opcode)

        // Verify all branch offsets land on valid instructions and goto/16 lands exactly on :skip (iget-boolean Lkru->e)
        val addrByIdx = IntArray(insns.size)
        var addr = 0
        for (idx in insns.indices) {
            addrByIdx[idx] = addr
            addr += insns[idx].codeUnits
        }
        val validOffsets = addrByIdx.toSet()
        for ((idx, insn) in insns.withIndex()) {
            if (insn is com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction) {
                assertTrue("Branch offset must be non-zero at $idx", insn.codeOffset != 0)
                assertTrue(
                    "Branch target at $idx must land on valid instruction address",
                    (addrByIdx[idx] + insn.codeOffset) in validOffsets,
                )
            }
        }
        val gotoInsn = insns[sgetRamblerIdx + 3] as com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
        val gotoTargetIdx = addrByIdx.indexOf(addrByIdx[sgetRamblerIdx + 3] + gotoInsn.codeOffset)
        val gotoTargetField = ((insns[gotoTargetIdx] as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference)
        assertEquals("Lkru;", gotoTargetField?.definingClass)
        assertEquals("e", gotoTargetField?.name)

        // Non-Rambler branch (:not_rambler_transition) lands directly on stock const/4 v4, 0 -> stopVoice()
        val ifNeInsn = insns[sgetRamblerIdx + 1] as com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
        val fallbackIdx = addrByIdx.indexOf(addrByIdx[sgetRamblerIdx + 1] + ifNeInsn.codeOffset)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.CONST_4, insns[fallbackIdx].opcode)

        // Outer :header branch (index 3) still lands on iput-boolean v0, v3, Lkru;->h:Z after insertion shift
        val headerInsn = insns[3] as com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
        val headerTargetIdx = addrByIdx.indexOf(addrByIdx[3] + headerInsn.codeOffset)
        val headerField = ((insns[headerTargetIdx] as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference)
        assertEquals("Lkru;", headerField?.definingClass)
        assertEquals("h", headerField?.name)

        // Reject colliding scratch registers fail-closed.
        var threw = false
        try {
            installNativeVoiceToolbarRamblerFixHook(targets.copy(startedRegister = targets.currentModeRegister))
        } catch (_: app.morphe.patcher.patch.PatchException) {
            threw = true
        }
        assertTrue("Colliding scratch register must throw PatchException", threw)
    }

    @Test
    fun rowSwipeUndoHooksCaptureUndoExtensionWrapDispatchTouchIdempotentlyAndRewriteConfig() {
        val ctor = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lryr;",
                "<init>",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Lqec;", emptySet(), null),
                ),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.CONSTRUCTOR.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(3),
            ),
        )
        app.morphe.patcher.extensions.InstructionExtensions.apply {
            ctor.addInstructions(
                0,
                """
                invoke-direct {p0}, Ljava/lang/Object;-><init>()V
                return-void
                """.trimIndent(),
            )
        }
        val undoExtClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lryr;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(ctor),
            ),
        )

        val stockDispatch = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;",
                "dispatchTouchEvent",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        "Landroid/view/MotionEvent;",
                        emptySet(),
                        null,
                    ),
                ),
                "Z",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(3),
            ),
        )
        app.morphe.patcher.extensions.InstructionExtensions.apply {
            stockDispatch.addInstructions(
                0,
                """
                const/4 v0, 0x0
                return v0
                """.trimIndent(),
            )
        }
        val skvClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Landroid/widget/FrameLayout;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(stockDispatch),
            ),
        )

        val targets = UndoExtensionTargets(
            undoExtensionClass = undoExtClass,
            undoExtensionCtor = undoExtClass.methods.single { it.name == "<init>" },
            undoExtensionClassName = "ryr",
            undoStackFieldName = "c",
            undoSuspendedFieldName = "f",
            undoStepMethodName = "u",
            undoStackGetRangeMethodName = "b",
            undoRangeOlderFieldName = "b",
            undoRangeNewerFieldName = "c",
            undoRangeCurrentIdFieldName = "d",
            softKeyboardViewClass = skvClass,
        )

        installRowSwipeUndoHooks(targets)
        // Idempotent second call must not double-wrap or double-insert capture hook
        installRowSwipeUndoHooks(targets)

        val hookedCtor = undoExtClass.methods.single { it.name == "<init>" }
        val captureCalls = hookedCtor.implementation!!.instructions.count { insn ->
            ((insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)
                ?.name == "onUndoExtensionCreated"
        }
        assertEquals(1, captureCalls)

        assertTrue(skvClass.methods.any { it.name == "morpheRamblerRowSwipeNextDispatchTouch" })
        val wrapper = skvClass.methods.single { it.name == "dispatchTouchEvent" }
        val insns = wrapper.implementation!!.instructions.toList()
        val addrByIdx = IntArray(insns.size)
        var addr = 0
        for (idx in insns.indices) {
            addrByIdx[idx] = addr
            addr += insns[idx].codeUnits
        }
        val branchIdx = insns.indexOfFirst { it.opcode == com.android.tools.smali.dexlib2.Opcode.IF_EQZ }
        assertTrue("Wrapper must contain if-eqz branch to next delegate", branchIdx >= 0)
        val branch = insns[branchIdx] as com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
        assertTrue("Wrapper branch offset must be non-zero", branch.codeOffset > 0)
        val targetIdx = addrByIdx.indexOf(addrByIdx[branchIdx] + branch.codeOffset)
        val targetMethod = ((insns[targetIdx] as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)?.name
        assertEquals("morpheRamblerRowSwipeNextDispatchTouch", targetMethod)

        // Dynamic config clinit rewrite includes FEATURE_ROW_SWIPE_UNDO and all 8 UNDO_* fields
        val cfgClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                DYNAMIC_CONFIG_TYPE,
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                emptyList(),
            ),
        )
        val runState = RamblerPatchRunState().apply {
            selectedFeatures.add(RamblerFeature.ROW_SWIPE_UNDO)
            rowSwipeTouchHookInstalled = true
            undoExtensionTargets = targets.copy(
                undoExtensionClassName = "altUndo",
                undoStackFieldName = "st",
                undoSuspendedFieldName = "sp",
                undoStepMethodName = "go",
                undoStackGetRangeMethodName = "rg",
                undoRangeOlderFieldName = "ol",
                undoRangeNewerFieldName = "nw",
                undoRangeCurrentIdFieldName = "ci",
            )
        }
        rewriteDynamicConfigClinitOnClass(cfgClass, runState)
        val clinitInsns = cfgClass.methods.single { it.name == "<clinit>" }.implementation!!.instructions.toList()
        val strMap = mutableMapOf<String, String>()
        var lastStr: String? = null
        var sawFeatureTrue = false
        var lastInt: Int? = null
        for (insn in clinitInsns) {
            when (insn.opcode) {
                com.android.tools.smali.dexlib2.Opcode.CONST_STRING -> {
                    lastStr = ((insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        ?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string
                }
                com.android.tools.smali.dexlib2.Opcode.CONST_4 -> {
                    lastInt = (insn as? com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction)
                        ?.narrowLiteral
                }
                com.android.tools.smali.dexlib2.Opcode.SPUT_OBJECT -> {
                    val fName = ((insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        ?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference)?.name
                    if (fName != null && lastStr != null) {
                        strMap[fName] = lastStr
                    }
                }
                com.android.tools.smali.dexlib2.Opcode.SPUT_BOOLEAN -> {
                    val fName = ((insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        ?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference)?.name
                    if (fName == "FEATURE_ROW_SWIPE_UNDO" && lastInt == 1) {
                        sawFeatureTrue = true
                    }
                }
                else -> {}
            }
        }
        assertTrue("FEATURE_ROW_SWIPE_UNDO must be written true", sawFeatureTrue)
        assertEquals("altUndo", strMap["UNDO_EXTENSION_CLASS"])
        assertEquals("st", strMap["UNDO_EXTENSION_STACK_FIELD"])
        assertEquals("sp", strMap["UNDO_EXTENSION_SUSPENDED_FIELD"])
        assertEquals("go", strMap["UNDO_EXTENSION_STEP_METHOD"])
        assertEquals("rg", strMap["UNDO_STACK_GET_RANGE_METHOD"])
        assertEquals("ol", strMap["UNDO_RANGE_OLDER_FIELD"])
        assertEquals("nw", strMap["UNDO_RANGE_NEWER_FIELD"])
        assertEquals("ci", strMap["UNDO_RANGE_CURRENT_ID_FIELD"])

        // Without rowSwipeTouchHookInstalled, FEATURE_ROW_SWIPE_UNDO must NOT be advertised true.
        val uninstalledCfg = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                DYNAMIC_CONFIG_TYPE,
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                emptyList(),
            ),
        )
        val uninstalledState = RamblerPatchRunState().apply {
            selectedFeatures.add(RamblerFeature.ROW_SWIPE_UNDO)
            rowSwipeTouchHookInstalled = false
        }
        rewriteDynamicConfigClinitOnClass(uninstalledCfg, uninstalledState)
        val unInsns = uninstalledCfg.methods.single { it.name == "<clinit>" }.implementation!!.instructions.toList()
        var advertisedUninstalled = false
        var prevLit: Int? = null
        for (insn in unInsns) {
            if (insn.opcode == com.android.tools.smali.dexlib2.Opcode.CONST_4) {
                prevLit = (insn as? com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction)?.narrowLiteral
            } else if (insn.opcode == com.android.tools.smali.dexlib2.Opcode.SPUT_BOOLEAN) {
                val fName = ((insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                    ?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference)?.name
                if (fName == "FEATURE_ROW_SWIPE_UNDO" && prevLit == 1) {
                    advertisedUninstalled = true
                }
            }
        }
        assertFalse("FEATURE_ROW_SWIPE_UNDO must remain false if touch hook was not installed", advertisedUninstalled)
    }

    @Test
    fun voiceToolbarParityHooksRedirectLaunchRestoreIdleAndRewriteDynamicConfig() {
        // 1. Launch parity hook on synthetic VoiceImeUtils.sendLaunchVoiceEventToInputBundle (Lkrb.h)
        val launchMethod = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lkrb;",
                "h",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Ljava/util/function/Consumer;", emptySet(), null),
                ),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(7),
            ),
        ).apply {
            app.morphe.patcher.extensions.InstructionExtensions.run {
                addInstructions(
                    0,
                    """
                    const/16 v0, -10042
                    invoke-static {v0, v5}, Lohe;->e(ILjava/lang/Object;)Lohe;
                    move-result-object v5
                    invoke-interface {v6, v5}, Ljava/util/function/Consumer;->accept(Ljava/lang/Object;)V
                    return-void
                    """.trimIndent(),
                )
            }
        }

        // 2. Non-AL widget Rambler idle method (Lflw.c) with branch jumping to return-void
        val widgetIdleMethod = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lflw;",
                "c",
                emptyList(),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(4),
            ),
        ).apply {
            app.morphe.patcher.extensions.InstructionExtensions.run {
                addInstructionsWithLabels(
                    0,
                    """
                    invoke-super {v3}, Lflb;->c()V
                    invoke-static {}, Lnca;->c()Z
                    move-result v0
                    if-eqz v0, :done
                    const/4 v1, 0x0
                    :done
                    return-void
                    """.trimIndent(),
                )
            }
        }

        val parityTargets = VoiceToolbarParityTargets(
            launchVoiceMethod = launchMethod,
            launchConstIndex = 0,
            launchKeyCodeRegister = 0,
            launchEventMoveResultIndex = 2,
            launchEventRegister = 5,
            ramblerSelectorClass = "altSel",
            ramblerSelectorMethod = "selM",
            eventSourceField = "srcF",
            accessPointSourceClass = "altAp",
            accessPointSourceField = "apF",
            widgetRamblerIdleMethod = widgetIdleMethod,
            widgetBaseControllerType = "Lflb;",
            widgetBaseStateField = "g",
            widgetBaseStateType = "Lfkw;",
            modeNotificationClass = "altMsg",
            modeNotificationGetMethod = "getM",
            modeNotificationListField = "listF",
            modeNotificationIsRamblerMethod = "isR",
            modeNotificationEndRamblerMethod = "endR",
            modeNotificationOpenVoiceMethod = "openV",
            modeEnumClass = "altEnum",
            modeEnumVoiceField = "vF",
        )

        // Launch hook installs both resolveLaunchVoiceKeyCode and prepareLaunchEventForRamblerIfNeeded idempotently
        installVoiceToolbarLaunchParityHook(parityTargets)
        val launchCountAfterFirst = launchMethod.implementation!!.instructions.size
        installVoiceToolbarLaunchParityHook(parityTargets)
        val launchInsns = launchMethod.implementation!!.instructions.toList()
        assertEquals(launchCountAfterFirst, launchInsns.size)
        val resolveIdx = launchInsns.indexOfFirst { insn ->
            ((insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)
                ?.let { it.definingClass == VOICE_TOOLBAR_RUNTIME_TYPE && it.name == "resolveLaunchVoiceKeyCode" } == true
        }
        assertEquals(1, resolveIdx)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT, launchInsns[2].opcode)
        val prepareIdx = launchInsns.indexOfFirst { insn ->
            ((insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)
                ?.let { it.definingClass == VOICE_TOOLBAR_RUNTIME_TYPE && it.name == "prepareLaunchEventForRamblerIfNeeded" } == true
        }
        assertEquals(5, prepareIdx)

        // Widget idle hook captures pre-idle state at entry, restores on exit, preserves :done branch, and is idempotent
        installWidgetRamblerIdleRestoreHook(parityTargets)
        val idleCountAfterFirst = widgetIdleMethod.implementation!!.instructions.size
        installWidgetRamblerIdleRestoreHook(parityTargets)
        val idleInsns = widgetIdleMethod.implementation!!.instructions.toList()
        assertEquals(idleCountAfterFirst, idleInsns.size)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.IGET_OBJECT, idleInsns[0].opcode)
        val captureRef = ((idleInsns[1] as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)
        assertEquals(VOICE_TOOLBAR_RUNTIME_TYPE, captureRef?.definingClass)
        assertEquals("capturePreIdleWidgetState", captureRef?.name)

        // Verify if-eqz v0, :done now jumps directly onto restoreVoiceToolbarAfterRamblerIdle() (before return-void)
        val addrByIdx = IntArray(idleInsns.size)
        var addr = 0
        for (idx in idleInsns.indices) {
            addrByIdx[idx] = addr
            addr += idleInsns[idx].codeUnits
        }
        val ifEqzIdx = idleInsns.indexOfFirst { it.opcode == com.android.tools.smali.dexlib2.Opcode.IF_EQZ }
        assertTrue(ifEqzIdx >= 0)
        val ifEqzOffset = (idleInsns[ifEqzIdx] as com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction).codeOffset
        val targetIdx = addrByIdx.indexOf(addrByIdx[ifEqzIdx] + ifEqzOffset)
        val restoreRef = ((idleInsns[targetIdx] as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)
        assertEquals(VOICE_TOOLBAR_RUNTIME_TYPE, restoreRef?.definingClass)
        assertEquals("restoreVoiceToolbarAfterRamblerIdle", restoreRef?.name)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.RETURN_VOID, idleInsns[targetIdx + 1].opcode)

        // Verify rewriteDynamicConfigClinitOnClass writes all 11 VOICE_TOOLBAR_* fields (resolved + 18.5.4 defaults)
        fun extractConfigStrings(state: RamblerPatchRunState): Map<String, String> {
            val cfg = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
                com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                    DYNAMIC_CONFIG_TYPE,
                    com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                    "Ljava/lang/Object;",
                    emptyList(),
                    null,
                    emptySet(),
                    emptyList(),
                    emptyList(),
                ),
            )
            rewriteDynamicConfigClinitOnClass(cfg, state)
            val result = mutableMapOf<String, String>()
            var last: String? = null
            for (insn in cfg.methods.single { it.name == "<clinit>" }.implementation!!.instructions) {
                if (insn.opcode == com.android.tools.smali.dexlib2.Opcode.CONST_STRING) {
                    last = ((insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        ?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string
                } else if (insn.opcode == com.android.tools.smali.dexlib2.Opcode.SPUT_OBJECT) {
                    val fName = ((insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        ?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference)?.name
                    if (fName != null && last != null) result[fName] = last
                }
            }
            return result
        }

        val resolvedStrings = extractConfigStrings(
            RamblerPatchRunState().apply {
                selectedFeatures.add(RamblerFeature.VOICE_ORB)
                voiceToolbarParityTargets = parityTargets
            },
        )
        assertEquals("altSel", resolvedStrings["VOICE_TOOLBAR_RAMBLER_SELECTOR_CLASS"])
        assertEquals("selM", resolvedStrings["VOICE_TOOLBAR_RAMBLER_SELECTOR_METHOD"])
        assertEquals("srcF", resolvedStrings["VOICE_TOOLBAR_EVENT_SOURCE_FIELD"])
        assertEquals("altAp", resolvedStrings["VOICE_TOOLBAR_ACCESS_POINT_SOURCE_CLASS"])
        assertEquals("apF", resolvedStrings["VOICE_TOOLBAR_ACCESS_POINT_SOURCE_FIELD"])
        assertEquals("getM", resolvedStrings["VOICE_TOOLBAR_MODE_NOTIFICATION_GET_METHOD"])
        assertEquals("listF", resolvedStrings["VOICE_TOOLBAR_MODE_NOTIFICATION_LIST_FIELD"])
        assertEquals("isR", resolvedStrings["VOICE_TOOLBAR_MODE_NOTIFICATION_IS_RAMBLER_METHOD"])
        assertEquals("endR", resolvedStrings["VOICE_TOOLBAR_MODE_NOTIFICATION_END_RAMBLER_METHOD"])
        assertEquals("altEnum", resolvedStrings["VOICE_TOOLBAR_MODE_ENUM_CLASS"])
        assertEquals("vF", resolvedStrings["VOICE_TOOLBAR_MODE_ENUM_VOICE_FIELD"])
        assertEquals("altMsg", resolvedStrings["VOICE_ORB_NATIVE_TOOLBAR_CLASS"])
        assertEquals("openV", resolvedStrings["VOICE_ORB_NATIVE_TOOLBAR_OPEN_METHOD"])

        val defaultStrings = extractConfigStrings(
            RamblerPatchRunState().apply {
                selectedFeatures.add(RamblerFeature.VOICE_ORB)
            },
        )
        assertEquals("nca", defaultStrings["VOICE_TOOLBAR_RAMBLER_SELECTOR_CLASS"])
        assertEquals("b", defaultStrings["VOICE_TOOLBAR_RAMBLER_SELECTOR_METHOD"])
        assertEquals("l", defaultStrings["VOICE_TOOLBAR_EVENT_SOURCE_FIELD"])
        assertEquals("mua", defaultStrings["VOICE_TOOLBAR_ACCESS_POINT_SOURCE_CLASS"])
        assertEquals("a", defaultStrings["VOICE_TOOLBAR_ACCESS_POINT_SOURCE_FIELD"])
        assertEquals("d", defaultStrings["VOICE_TOOLBAR_MODE_NOTIFICATION_GET_METHOD"])
        assertEquals("a", defaultStrings["VOICE_TOOLBAR_MODE_NOTIFICATION_LIST_FIELD"])
        assertEquals("t", defaultStrings["VOICE_TOOLBAR_MODE_NOTIFICATION_IS_RAMBLER_METHOD"])
        assertEquals("g", defaultStrings["VOICE_TOOLBAR_MODE_NOTIFICATION_END_RAMBLER_METHOD"])
        assertEquals("mqz", defaultStrings["VOICE_TOOLBAR_MODE_ENUM_CLASS"])
        assertEquals("c", defaultStrings["VOICE_TOOLBAR_MODE_ENUM_VOICE_FIELD"])
    }

    @Test
    fun wave1BFeatureGatesAndVoiceLifecycleExtendedHooksWorkCleanly() {
        assertTrue(needsHiddenFlagOverrideTargets(setOf(RamblerFeature.PERSONAL_DICTIONARY)))
        assertTrue(needsHiddenFlagOverrideTargets(setOf(RamblerFeature.CONTACT_NAMES)))
        assertTrue(needsFlagHook(setOf(RamblerFeature.CONTACT_NAMES)))
        assertTrue(needsFlagHook(setOf(RamblerFeature.UNLIMITED_UNDO)))
        assertTrue(needsFlagHook(setOf(RamblerFeature.UNLIMITED_TRANSLATE)))
        assertTrue(needsFlagHook(setOf(RamblerFeature.SPELL_CHECKER_CHIPS)))

        fun stubVoid(cls: String, name: String, params: List<String>, regs: Int) =
            app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    cls,
                    name,
                    params.map {
                        com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                            it,
                            emptySet(),
                            null,
                        )
                    },
                    "V",
                    com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                        regs,
                        listOf(
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                                com.android.tools.smali.dexlib2.Opcode.CONST_STRING,
                                0,
                                com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference("anchor"),
                            ),
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                                com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                            ),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            )

        val onStart = stubVoid("Lfhv;", "f", listOf("Lyvx;"), 9)
        val onListenStop = stubVoid("Lfhv;", "fH", emptyList(), 9)
        val onVoiceStop = stubVoid("Lfhv;", "g", emptyList(), 9)
        val onVoiceError = stubVoid("Lfhv;", "h", listOf("I"), 9)
        val onAbort = stubVoid("Lfhv;", "i", emptyList(), 9)
        val soundPlay = stubVoid("Lshf;", "c", listOf("I"), 6)

        installVoiceLifecycleStatsHooks(
            VoiceLifecycleTargets(
                onVoiceStartMethod = onStart,
                onListeningStopMethod = onListenStop,
                onVoiceStopMethod = onVoiceStop,
                onVoiceStopActiveStringIndex = 0,
                onVoiceStopAutoRetryStringIndex = null,
                onVoiceErrorMethod = onVoiceError,
                onVoiceErrorInactiveStringIndex = 0,
                onVoiceErrorPendingRetryStringIndex = null,
                abortVoiceSessionMethod = onAbort,
                abortVoiceSessionActiveStringIndex = 0,
                voiceSoundManagerPlayMethod = soundPlay,
            ),
        )

        val voiceStopCalls = onVoiceStop.implementation!!.instructions
            .mapNotNull { (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference }
            .map { it.name }
        assertTrue("onVoiceStop" in voiceStopCalls)

        val errorCalls = onVoiceError.implementation!!.instructions
            .mapNotNull { (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference }
            .map { it.name }
        assertEquals(listOf("onVoiceErrorBegin", "onVoiceErrorInactive", "onVoiceErrorFinished"), errorCalls)

        val abortCalls = onAbort.implementation!!.instructions
            .mapNotNull { (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference }
            .map { it.name }
        assertTrue("onVoiceAbort" in abortCalls)

        val soundCalls = soundPlay.implementation!!.instructions
            .mapNotNull { (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference }
            .map { it.name }
        assertTrue("shouldSuppressStockVoiceSound" in soundCalls)
    }

    @Test
    fun accessPointsVisibilityHookPassesThisAndVisibilityP2NotChangedViewP1() {
        val method = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelV2;",
                "onVisibilityChanged",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Landroid/view/View;", emptySet(), null),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("I", emptySet(), null),
                ),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PROTECTED.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    3,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertTrue(installAccessPointsVisibilityHook(method))
        val invoke = method.implementation!!.instructions.first()
            as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
        val ref = (invoke as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction).reference
            as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertEquals("onAccessPointsPanelVisibilityChanged", ref.name)
        assertEquals(0, invoke.registerC) // p0 = v0 (this)
        assertEquals(2, invoke.registerD) // p2 = v2 (visibility), NOT p1 = v1 (changedView)
    }

    @Test
    fun translateKeyboardFilterHookMatchesLowercaseDexlib2InvokeOpcodeName() {
        val setInputTypeRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
            "Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;",
            "setInputType",
            listOf("I"),
            "V",
        )
        val method = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;",
                "H",
                emptyList(),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PRIVATE.value or
                    com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    3,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                            com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL,
                            2,
                            2,
                            0,
                            0,
                            0,
                            0,
                            setInputTypeRef,
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertTrue(installTranslateKeyboardFilterHook(method))
        val calledMethods = method.implementation!!.instructions
            .mapNotNull { (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference }
            .map { it.name }
        assertTrue("Expected isUnlimitedTranslateEnabled guard", "isUnlimitedTranslateEnabled" in calledMethods)
        assertTrue("Expected TextView.setFilters clear", "setFilters" in calledMethods)
        assertFalse("Hook should be idempotent", installTranslateKeyboardFilterHook(method))
    }

    @Test
    fun bluetoothAudioHooksPatchAllFourTargetsIdempotently() {
        val startRecordingRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
            "Landroid/media/AudioRecord;",
            "startRecording",
            emptyList(),
            "V",
        )
        val postDelayedRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
            "Landroid/os/Handler;",
            "postDelayed",
            listOf("Ljava/lang/Runnable;", "J"),
            "Z",
        )
        val clearCommOutlineRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
            "Lps\$\$ExternalSyntheticApiModelOutline6;",
            "m",
            listOf("Landroid/media/AudioManager;"),
            "V",
        )

        val micCtor = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Laaxf;",
                "<init>",
                emptyList(),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.CONSTRUCTOR.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    4,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                            com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL,
                            1,
                            1,
                            0,
                            0,
                            0,
                            0,
                            startRecordingRef,
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        val isBtMicMethod = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            "Ltgq;",
            "b",
            listOf(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                    "Landroid/content/Context;",
                    emptySet(),
                    null,
                ),
            ),
            "Z",
            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                com.android.tools.smali.dexlib2.AccessFlags.STATIC.value,
            emptySet(),
            emptySet(),
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                2,
                listOf(
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                        com.android.tools.smali.dexlib2.Opcode.CONST_4,
                        0,
                        0,
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                        com.android.tools.smali.dexlib2.Opcode.RETURN,
                        0,
                    ),
                ),
                emptyList(),
                emptyList(),
            ),
        )
        val voiceUtilsClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Ltgq;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(isBtMicMethod),
            ),
        )

        val requestFocusMethod = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            "Ltfq;",
            "d",
            listOf(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                    "Ljava/lang/Runnable;",
                    emptySet(),
                    null,
                ),
            ),
            "Z",
            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                12,
                listOf(
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21s(
                        com.android.tools.smali.dexlib2.Opcode.CONST_WIDE_16,
                        8,
                        2000,
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                        com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL,
                        4,
                        2,
                        3,
                        8,
                        9,
                        0,
                        postDelayedRef,
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                        com.android.tools.smali.dexlib2.Opcode.CONST_4,
                        0,
                        1,
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                        com.android.tools.smali.dexlib2.Opcode.RETURN,
                        0,
                    ),
                ),
                emptyList(),
                emptyList(),
            ),
        )
        val releaseFocusMethod = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            "Ltfq;",
            "a",
            emptyList(),
            "V",
            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                4,
                listOf(
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                        com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC,
                        1,
                        1,
                        0,
                        0,
                        0,
                        0,
                        clearCommOutlineRef,
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                        com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                    ),
                ),
                emptyList(),
                emptyList(),
            ),
        )
        val focusClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Ltfq;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(requestFocusMethod, releaseFocusMethod),
            ),
        )

        val targets = BluetoothAudioTargets(
            micStreamCtor = micCtor,
            micStreamStartRecordingIndex = 0,
            micStreamAudioRecordRegister = 1,
            voiceInputUtilsClass = voiceUtilsClass,
            isBluetoothMicEnabledMethod = voiceUtilsClass.methods.single { it.name == "b" },
            audioFocusHandlerClass = focusClass,
            requestFocusMethod = focusClass.methods.single { it.name == "d" },
            requestFocusTimeoutConstIndex = 0,
            requestFocusTimeoutRegister = 8,
            releaseFocusMethod = focusClass.methods.single { it.name == "a" },
            releaseFocusClearCallIndex = 0,
            releaseFocusAudioManagerRegister = 1,
        )
        assertTrue(targets.hasAnyHook())

        installBluetoothAudioHooks(targets)
        // Second call must be strictly idempotent.
        installBluetoothAudioHooks(targets)

        fun calledNames(m: com.android.tools.smali.dexlib2.iface.Method): List<String> =
            m.implementation!!.instructions.mapNotNull {
                ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                    ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)?.name
            }

        assertEquals(listOf("configureAudioRecordBeforeStart", "startRecording"), calledNames(micCtor))
        assertEquals(1, voiceUtilsClass.methods.count { it.name == "morpheRamblerStockUseBtMic" })
        assertEquals(
            listOf("morpheRamblerStockUseBtMic", "overrideUseBluetoothMic"),
            calledNames(voiceUtilsClass.methods.single { it.name == "b" }),
        )
        assertEquals(1, focusClass.methods.count { it.name == "morpheRamblerStockRequestFocus" })
        assertEquals(
            listOf("onAudioFocusRequested", "morpheRamblerStockRequestFocus"),
            calledNames(focusClass.methods.single { it.name == "d" }),
        )
        assertEquals(
            listOf("resolveScoTimeoutMs", "postDelayed"),
            calledNames(focusClass.methods.single { it.name == "morpheRamblerStockRequestFocus" }),
        )
        assertEquals(
            listOf("handleClearCommunicationDevice"),
            calledNames(focusClass.methods.single { it.name == "a" }),
        )
    }

    @Test
    fun perAppAutocorrectHookWrapsLatinImeIdempotently() {
        val latinImeType = "Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;"
        val params = listOf(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                "Landroid/view/inputmethod/EditorInfo;",
                emptySet(),
                null,
            ),
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                "Lypu;",
                emptySet(),
                null,
            ),
        )
        val stockImpl = com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
            4,
            listOf(
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                    com.android.tools.smali.dexlib2.Opcode.CONST_4,
                    0,
                    1,
                ),
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                    com.android.tools.smali.dexlib2.Opcode.RETURN,
                    0,
                ),
            ),
            emptyList(),
            emptyList(),
        )
        val latinImeClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                latinImeType,
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Lcom/google/android/libraries/inputmethod/ime/AbstractIme;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                        latinImeType,
                        "y",
                        params,
                        "Z",
                        com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                        emptySet(),
                        emptySet(),
                        stockImpl,
                    ),
                ),
            ),
        )

        val targets = PerAppAutocorrectTargets(
            latinImeClass = latinImeClass,
            shouldAutoCorrectMethod = latinImeClass.methods.single { it.name == "y" },
        )
        installPerAppAutocorrectHooks(targets)
        // Second call must be strictly idempotent.
        installPerAppAutocorrectHooks(targets)

        assertEquals(1, latinImeClass.methods.count { it.name == "morpheRamblerStockShouldAutoCorrect" })
        val wrapper = latinImeClass.methods.single { it.name == "y" }
        val called = wrapper.implementation!!.instructions.mapNotNull {
            ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)?.name
        }
        assertEquals(
            listOf("shouldDisableAutocorrect", "morpheRamblerStockShouldAutoCorrect"),
            called,
        )
    }

    @Test
    fun translateKeyboardFilterHookFailsClosedWhenScratchRegisterIsLiveOrPartOfWidePair() {
        val setInputTypeRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
            "Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;",
            "setInputType",
            listOf("I"),
            "V",
        )
        val intFieldRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference(
            "Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;",
            "cachedInputType",
            "I",
        )

        fun buildMethod(
            regCount: Int,
            editTextReg: Int,
            scratchReg: Int,
            trailing: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>,
        ) = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;",
                "H",
                emptyList(),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PRIVATE.value or
                    com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    regCount,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                            com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL,
                            2,
                            editTextReg,
                            scratchReg,
                            0,
                            0,
                            0,
                            setInputTypeRef,
                        ),
                    ) + trailing,
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        // Live narrow read of scratchReg (v0) after setInputType -> fail closed
        val liveRead = buildMethod(
            regCount = 3,
            editTextReg = 2,
            scratchReg = 0,
            trailing = listOf(
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c(
                    com.android.tools.smali.dexlib2.Opcode.IPUT,
                    0,
                    2,
                    intFieldRef,
                ),
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                    com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                ),
            ),
        )
        assertFalse(
            "Live scratchReg read after setInputType must fail closed",
            installTranslateKeyboardFilterHook(liveRead),
        )

        // Live wide pair (v0, v1) read via move-wide v2, v0 when scratchReg == v1 -> fail closed
        val liveWidePair = buildMethod(
            regCount = 5,
            editTextReg = 4,
            scratchReg = 1,
            trailing = listOf(
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction12x(
                    com.android.tools.smali.dexlib2.Opcode.MOVE_WIDE,
                    2,
                    0,
                ),
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                    com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                ),
            ),
        )
        assertFalse(
            "scratchReg used as high half of live wide pair must fail closed",
            installTranslateKeyboardFilterHook(liveWidePair),
        )

        // Overwritten before read -> proven dead -> succeeds
        val overwrittenFirst = buildMethod(
            regCount = 3,
            editTextReg = 2,
            scratchReg = 0,
            trailing = listOf(
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                    com.android.tools.smali.dexlib2.Opcode.CONST_4,
                    0,
                    1,
                ),
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c(
                    com.android.tools.smali.dexlib2.Opcode.IPUT,
                    0,
                    2,
                    intFieldRef,
                ),
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                    com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                ),
            ),
        )
        assertTrue(
            "Overwritten scratchReg is dead and should patch cleanly",
            installTranslateKeyboardFilterHook(overwrittenFirst),
        )
    }

    @Test
    fun unlimitedUndoHookUsesGoto16FallbackWhenPostEvictIgetClobbersObjRegAndRecognizesIdempotency() {
        val addLastRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
            "Ljava/util/ArrayDeque;",
            "addLast",
            listOf("Ljava/lang/Object;"),
            "V",
        )
        val removeFirstRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
            "Ljava/util/ArrayDeque;",
            "removeFirst",
            emptyList(),
            "Ljava/lang/Object;",
        )
        val valueOfRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
            "Ljava/lang/Integer;",
            "valueOf",
            listOf("I"),
            "Ljava/lang/Integer;",
        )
        val sizeFieldRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference(
            "LUndoStack;",
            "size",
            "I",
        )

        fun buildOfferMethod(postEvictObjReg: Int, postEvictSizeReg: Int) =
            app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    "LUndoStack;",
                    "offer",
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                            "Ljava/lang/Object;",
                            emptySet(),
                            null,
                        ),
                    ),
                    "V",
                    com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                    emptySet(),
                    emptySet(),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                        6,
                        listOf(
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                                com.android.tools.smali.dexlib2.Opcode.CONST_STRING,
                                0,
                                com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference(
                                    "Chunk ID must be monotonically incremental",
                                ),
                            ),
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                                com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL,
                                2,
                                4,
                                5,
                                0,
                                0,
                                0,
                                addLastRef,
                            ),
                            // nextInstruction overwrites postEvictSizeReg without reading it
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                                com.android.tools.smali.dexlib2.Opcode.CONST_4,
                                postEvictSizeReg,
                                0,
                            ),
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31i(
                                com.android.tools.smali.dexlib2.Opcode.CONST,
                                2,
                                0x10000,
                            ),
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                                com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL,
                                1,
                                4,
                                0,
                                0,
                                0,
                                0,
                                removeFirstRef,
                            ),
                            // postEvictIdx: iget vSize, vObj, LUndoStack;->size:I
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c(
                                com.android.tools.smali.dexlib2.Opcode.IGET,
                                postEvictSizeReg,
                                postEvictObjReg,
                                sizeFieldRef,
                            ),
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22b(
                                com.android.tools.smali.dexlib2.Opcode.ADD_INT_LIT8,
                                postEvictSizeReg,
                                postEvictSizeReg,
                                -1,
                            ),
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                                com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC,
                                1,
                                postEvictSizeReg,
                                0,
                                0,
                                0,
                                0,
                                valueOfRef,
                            ),
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                                com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                            ),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            )

        // When iget v1, v1, size (registerB == sizeReg), cannot clobber v1 -> fallback goto/16
        val aliasing = buildOfferMethod(postEvictObjReg = 1, postEvictSizeReg = 1)
        assertTrue(installUnlimitedUndoHook(aliasing))
        val aliasingInsns = aliasing.implementation!!.instructions.toList()
        assertEquals(com.android.tools.smali.dexlib2.Opcode.GOTO_16, aliasingInsns[2].opcode)
        assertTrue(
            "Fallback goto/16 targeting postEvictTarget must be recognized as already patched",
            aliasing.isUnlimitedUndoAlreadyPatched(),
        )
        assertFalse("Fallback re-patch must be idempotent", installUnlimitedUndoHook(aliasing))

        // When iget v1, v4, size (registerB != sizeReg) and v1 is dead -> live toggle installed
        val clean = buildOfferMethod(postEvictObjReg = 4, postEvictSizeReg = 1)
        assertTrue(installUnlimitedUndoHook(clean))
        assertTrue(clean.isUnlimitedUndoAlreadyPatched())
        val cleanInsns = clean.implementation!!.instructions.toList()
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC, cleanInsns[2].opcode)
        assertFalse("Live-toggle re-patch must be idempotent", installUnlimitedUndoHook(clean))
    }

    @Test
    fun isRegisterDeadAtReturnsFalseWhenRegisterConsumedByCheckCast() {
        val stringType = com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference(
            "Ljava/lang/String;",
        )

        val checkCastOnly = com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
            2,
            listOf(
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                    com.android.tools.smali.dexlib2.Opcode.CHECK_CAST,
                    0,
                    stringType,
                ),
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                    com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                ),
            ),
            emptyList(),
            emptyList(),
        )
        assertFalse(
            "check-cast v0 consumes v0 and must not be treated as a pure register write",
            isRegisterDeadAt(checkCastOnly, startIndex = 0, targetReg = 0),
        )

        val checkCastBeforeOverwrite = com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
            2,
            listOf(
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                    com.android.tools.smali.dexlib2.Opcode.CHECK_CAST,
                    0,
                    stringType,
                ),
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                    com.android.tools.smali.dexlib2.Opcode.CONST_4,
                    0,
                    0,
                ),
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                    com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                ),
            ),
            emptyList(),
            emptyList(),
        )
        assertFalse(
            "check-cast v0 before const/4 v0 still reads v0 first",
            isRegisterDeadAt(checkCastBeforeOverwrite, startIndex = 0, targetReg = 0),
        )

        val unrelatedCheckCast = com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
            2,
            listOf(
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                    com.android.tools.smali.dexlib2.Opcode.CHECK_CAST,
                    1,
                    stringType,
                ),
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                    com.android.tools.smali.dexlib2.Opcode.CONST_4,
                    0,
                    0,
                ),
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                    com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                ),
            ),
            emptyList(),
            emptyList(),
        )
        assertTrue(
            "check-cast on an unrelated register followed by overwrite leaves targetReg dead",
            isRegisterDeadAt(unrelatedCheckCast, startIndex = 0, targetReg = 0),
        )
    }

    @Test
    fun isRegisterDeadAtReturnsFalseWhenTryBlockEndingAtStartIndexHasCatchReadingRegister() {
        val setInputTypeRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
            "Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;",
            "setInputType",
            listOf("I"),
            "V",
        )
        val intFieldRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference(
            "Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;",
            "cachedInputType",
            "I",
        )

        fun buildWithTryEndingAtStartIndex(
            handlerReadsTargetReg: Boolean,
        ): com.android.tools.smali.dexlib2.builder.MutableMethodImplementation {
            val handlerInsns = buildList {
                add(
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                        com.android.tools.smali.dexlib2.Opcode.MOVE_EXCEPTION,
                        1,
                    ),
                )
                if (handlerReadsTargetReg) {
                    add(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c(
                            com.android.tools.smali.dexlib2.Opcode.IPUT,
                            0,
                            2,
                            intFieldRef,
                        ),
                    )
                }
                add(
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                        com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                    ),
                )
            }
            val impl = com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    3,
                    listOf(
                        // idx 0: inside try block {0 .. 1}
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                            com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL,
                            2,
                            2,
                            0,
                            0,
                            0,
                            0,
                            setInputTypeRef,
                        ),
                        // idx 1 (startIndex): try end label sits here; normal path immediately overwrites v0
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                            com.android.tools.smali.dexlib2.Opcode.CONST_4,
                            0,
                            0,
                        ),
                        // idx 2: normal return
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ) + handlerInsns,
                    emptyList(),
                    emptyList(),
                ),
            )
            impl.addCatch(
                "Ljava/lang/Throwable;",
                impl.newLabelForIndex(0),
                impl.newLabelForIndex(1),
                impl.newLabelForIndex(3),
            )
            return impl
        }

        val catchReadsTarget = buildWithTryEndingAtStartIndex(handlerReadsTargetReg = true)
        assertFalse(
            "Try block ending at startIndex covers inserted throwing instructions; catch handler reading v0 must fail closed",
            isRegisterDeadAt(catchReadsTarget, startIndex = 1, targetReg = 0),
        )

        val catchDoesNotReadTarget = buildWithTryEndingAtStartIndex(handlerReadsTargetReg = false)
        assertTrue(
            "Try block ending at startIndex whose catch handler does not read v0 leaves v0 dead",
            isRegisterDeadAt(catchDoesNotReadTarget, startIndex = 1, targetReg = 0),
        )
    }

    @Test
    fun offlineVoiceResolverHardensEventArrFieldResolvesVoiceIconModuleAndPatchesSafely() {
        val pub = com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value
        val pubStatic = pub or com.android.tools.smali.dexlib2.AccessFlags.STATIC.value
        val staticCtor = com.android.tools.smali.dexlib2.AccessFlags.STATIC.value or
            com.android.tools.smali.dexlib2.AccessFlags.CONSTRUCTOR.value

        fun makeMethod(
            owner: String,
            name: String,
            params: List<String>,
            ret: String,
            accessFlags: Int,
            regs: Int,
            smali: String,
        ) = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                owner,
                name,
                params.map { com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(it, emptySet(), null) },
                ret,
                accessFlags,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(regs),
            ),
        ).apply {
            app.morphe.patcher.extensions.InstructionExtensions.run {
                addInstructionsWithLabels(0, smali.trimIndent())
            }
        }

        fun makeField(owner: String, name: String, type: String) =
            com.android.tools.smali.dexlib2.immutable.ImmutableField(
                owner,
                name,
                type,
                pub,
                null,
                emptySet(),
                emptySet(),
            )

        // Placed BEFORE real event handler to verify Loys;->handleMessage(Message)Z cannot shadow Lkrc;->g(Lohe;)Z.
        val decoyMsgHandler = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/MsgHandler;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                makeMethod(
                    "Lalt/MsgHandler;",
                    "handleMessage",
                    listOf("Landroid/os/Message;"),
                    "Z",
                    pub,
                    3,
                    """
                    const/16 v0, -0x273a
                    const/16 v1, -0x273b
                    const/4 v0, 0x0
                    return v0
                    """,
                ),
            ),
        )

        // Placed BEFORE real event handler: has -10042/-10043 on Lalt/KeyEv; without [L KeyData field
        // access, so arrField != null hardening must skip it cleanly.
        val decoyNoArrVoiceHandler = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/DecoyNoArrHandler;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                makeMethod(
                    "Lalt/DecoyNoArrHandler;",
                    "handle",
                    listOf("Lalt/KeyEv;"),
                    "Z",
                    pub,
                    3,
                    """
                    const/16 v0, -0x273a
                    const/16 v1, -0x273b
                    const/4 v0, 0x0
                    return v0
                    """,
                ),
            ),
        )

        val keyDataClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/KeyData;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            listOf(makeField("Lalt/KeyData;", "code", "I")),
            emptyList(),
        )
        val keyEventClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/KeyEv;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            listOf(makeField("Lalt/KeyEv;", "kd", "[Lalt/KeyData;")),
            emptyList(),
        )
        val voiceHandlerClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/VoiceHandler;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                makeMethod(
                    "Lalt/VoiceHandler;",
                    "handle",
                    listOf("Lalt/KeyEv;"),
                    "Z",
                    pub,
                    5,
                    """
                    iget-object v0, p1, Lalt/KeyEv;->kd:[Lalt/KeyData;
                    const/4 v1, 0x0
                    aget-object v0, v0, v1
                    iget v0, v0, Lalt/KeyData;->code:I
                    const/16 v1, -0x273a
                    const/16 v2, -0x273b
                    const/4 v0, 0x0
                    return v0
                    """,
                ),
            ),
        )
        val agenticHandlerClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/AgenticHandler;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                makeMethod(
                    "Lalt/AgenticHandler;",
                    "onEv",
                    listOf("Lalt/KeyEv;"),
                    "Z",
                    pub,
                    3,
                    """
                    const/16 v0, -0x27e9
                    const/4 v0, 0x0
                    return v0
                    """,
                ),
            ),
        )
        val ngaSwitcherClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/NgaSwitcher;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                makeMethod(
                    "Lalt/NgaSwitcher;",
                    "g",
                    listOf("Lalt/KeyEv;"),
                    "Z",
                    pub,
                    3,
                    """
                    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/NgaVoiceInputHandlerSwitcher"
                    const/16 v0, -0x273a
                    const/4 v0, 0x0
                    return v0
                    """,
                ),
            ),
        )
        val voiceImeExtClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/VoiceExt4;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                makeMethod(
                    "Lalt/VoiceExt4;",
                    "m",
                    listOf("Lalt/KeyEv;"),
                    "Z",
                    pub,
                    3,
                    """
                    const-string v0, "consuming LAUNCH_VOICE_IME [RD]"
                    const/16 v0, -0x273a
                    const/4 v0, 0x0
                    return v0
                    """,
                ),
            ),
        )

        val actTypeEnumClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/ActType;",
            pub,
            "Ljava/lang/Enum;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            emptyList(),
        )
        val actDefClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/ActDef;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            listOf(makeField("Lalt/ActDef;", "t", "Lalt/ActType;")),
            emptyList(),
        )
        val resListClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/ResList;",
            pub,
            "Ljava/lang/Object;",
            listOf("Ljava/util/List;"),
            null,
            emptySet(),
            emptyList(),
            emptyList(),
        )
        val resWrapClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/ResWrap;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            listOf(makeField("Lalt/ResWrap;", "lst", "Lalt/ResList;")),
            emptyList(),
        )
        val tokItemClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/TokItem;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            listOf(
                makeField("Lalt/TokItem;", "txt", "Ljava/lang/String;"),
                makeField("Lalt/TokItem;", "fin", "Z"),
                makeField("Lalt/TokItem;", "part", "Z"),
            ),
            emptyList(),
        )
        val predPartClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/PredPart;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                makeMethod(
                    "Lalt/PredPart;",
                    "apply",
                    listOf("Lalt/TokItem;"),
                    "Z",
                    pub,
                    3,
                    """
                    iget-boolean v0, p1, Lalt/TokItem;->part:Z
                    return v0
                    """,
                ),
            ),
        )
        val predFinClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/PredFin;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                makeMethod(
                    "Lalt/PredFin;",
                    "apply",
                    listOf("Lalt/TokItem;"),
                    "Z",
                    pub,
                    3,
                    """
                    iget-boolean v0, p1, Lalt/TokItem;->fin:Z
                    return v0
                    """,
                ),
            ),
        )
        val latinImeClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                makeMethod(
                    "Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;",
                    "vc",
                    listOf("Lalt/ResWrap;", "Ljava/lang/Object;", "Ljava/lang/String;"),
                    "V",
                    pub,
                    6,
                    """
                    const/4 v0, 0x0
                    iget-object v1, v0, Lalt/TokItem;->txt:Ljava/lang/String;
                    new-instance v0, Lalt/PredPart;
                    new-instance v1, Ljava/lang/StringBuilder;
                    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
                    new-instance v0, Lalt/PredFin;
                    return-void
                    """,
                ),
            ),
        )

        val apBuilderClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/ApBuilder;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            listOf(makeField("Lalt/ApBuilder;", "acts", "Ljava/lang/Object;")),
            listOf(
                makeMethod("Lalt/ApBuilder;", "ic", listOf("I"), "V", pub, 2, "return-void"),
                makeMethod("Lalt/ApBuilder;", "pk", listOf("I", "Ljava/lang/Object;"), "V", pub, 3, "return-void"),
                makeMethod(
                    "Lalt/ApBuilder;",
                    "ad",
                    listOf("Lalt/ActDef;"),
                    "V",
                    pub,
                    4,
                    """
                    iget-object v0, p0, Lalt/ApBuilder;->acts:Ljava/lang/Object;
                    iget-object v1, p1, Lalt/ActDef;->t:Lalt/ActType;
                    return-void
                    """,
                ),
                makeMethod(
                    "Lalt/ApBuilder;",
                    "bld",
                    emptyList(),
                    "Lalt/ApDef;",
                    pub,
                    2,
                    """
                    const/4 v0, 0x0
                    return-object v0
                    """,
                ),
            ),
        )
        val apDefClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/ApDef;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                makeMethod(
                    "Lalt/ApDef;",
                    "tb",
                    emptyList(),
                    "Lalt/ApBuilder;",
                    pub,
                    2,
                    """
                    const/4 v0, 0x0
                    return-object v0
                    """,
                ),
            ),
        )
        val apNotifClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/Notif;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                makeMethod(
                    "Lalt/Notif;",
                    "notify",
                    listOf("Lalt/ApDef;", "Z", "[I"),
                    "V",
                    pubStatic,
                    4,
                    """
                    const-string v0, "AddAccessPointNotification.notifyInternal->NotificationCenter.notify"
                    return-void
                    """,
                ),
            ),
        )

        // Listener inner class ($1) placed before module to ensure exact class-tag match picks Lalt/VoiceIconMod;.
        val listenerDecoyClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/VoiceIconListener;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                makeMethod(
                    "Lalt/VoiceIconListener;",
                    "onReceive",
                    listOf("Ljava/lang/Object;"),
                    "V",
                    pub,
                    2,
                    """
                    const-string v0, "com/google/android/apps/inputmethod/latin/voiceicon/VoiceIconAccessPointProviderModule$1"
                    return-void
                    """,
                ),
            ),
        )

        val voiceIconModClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/VoiceIconMod;",
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            listOf(
                makeField("Lalt/VoiceIconMod;", "ctxF", "Landroid/content/Context;"),
                makeField("Lalt/VoiceIconMod;", "stF", "I"),
            ),
            listOf(
                makeMethod(
                    "Lalt/VoiceIconMod;",
                    "<clinit>",
                    emptyList(),
                    "V",
                    staticCtor,
                    1,
                    """
                    const-string v0, "com/google/android/apps/inputmethod/latin/voiceicon/VoiceIconAccessPointProviderModule"
                    return-void
                    """,
                ),
                makeMethod(
                    "Lalt/VoiceIconMod;",
                    "rf",
                    emptyList(),
                    "V",
                    pub,
                    2,
                    """
                    iget v0, p0, Lalt/VoiceIconMod;->stF:I
                    invoke-virtual {p0, v0}, Lalt/VoiceIconMod;->upd(I)V
                    return-void
                    """,
                ),
                // 15 registers matching Gboard 18.5.4 Lfhc;->b(I)V (p0 = v13, p1 = v14, defReg = v5).
                makeMethod(
                    "Lalt/VoiceIconMod;",
                    "upd",
                    listOf("I"),
                    "V",
                    pub,
                    15,
                    """
                    iput p1, p0, Lalt/VoiceIconMod;->stF:I
                    const/4 v3, 0x0
                    const/4 v5, 0x0
                    const/4 v6, 0x0
                    const v4, 0x7f0805ec
                    invoke-virtual {v3, v4}, Lalt/ApBuilder;->ic(I)V
                    const/16 v8, -0x273a
                    invoke-virtual {v3, v8, v5}, Lalt/ApBuilder;->pk(ILjava/lang/Object;)V
                    invoke-virtual {v3}, Lalt/ApBuilder;->bld()Lalt/ApDef;
                    move-result-object v5
                    if-eqz v5, :hidden
                    filled-new-array {v6}, [I
                    move-result-object p0
                    invoke-static {v5, v6, p0}, Lalt/Notif;->notify(Lalt/ApDef;Z[I)V
                    :hidden
                    return-void
                    """,
                ),
            ),
        )

        val classes = listOf(
            decoyMsgHandler,
            decoyNoArrVoiceHandler,
            keyDataClass,
            keyEventClass,
            voiceHandlerClass,
            agenticHandlerClass,
            ngaSwitcherClass,
            voiceImeExtClass,
            actTypeEnumClass,
            actDefClass,
            resListClass,
            resWrapClass,
            tokItemClass,
            predPartClass,
            predFinClass,
            latinImeClass,
            apBuilderClass,
            apDefClass,
            apNotifClass,
            listenerDecoyClass,
            voiceIconModClass,
        )
        val byType = classes.associateBy { it.type }
        val mutables = hashMapOf<String, app.morphe.patcher.util.proxy.mutableTypes.MutableClass>()
        fun getMutable(type: String) = mutables.getOrPut(type) {
            app.morphe.patcher.util.proxy.mutableTypes.MutableClass(byType.getValue(type))
        }

        val targets = RamblerDynamicResolver.resolveOfflineVoiceTargets(
            forEachClass = { block -> classes.forEach(block) },
            mutableClassDefBy = ::getMutable,
        )

        assertEquals("Lalt/VoiceHandler;", targets.voiceInputEventMethod?.definingClass)
        assertEquals("handle", targets.voiceInputEventMethod?.name)
        assertEquals("kd", targets.eventKeyDataField)
        assertEquals("code", targets.keyDataCodeField)
        assertEquals("Lalt/AgenticHandler;", targets.agenticEventMethod?.definingClass)
        assertEquals("onEv", targets.agenticEventMethod?.name)
        assertEquals("Lalt/NgaSwitcher;", targets.ngaVoiceEventMethod?.definingClass)
        assertEquals("g", targets.ngaVoiceEventMethod?.name)
        assertEquals("Lalt/VoiceExt4;", targets.voiceImeExtensionEventMethod?.definingClass)
        assertEquals("m", targets.voiceImeExtensionEventMethod?.name)

        assertEquals("lst", targets.resultListField)
        assertEquals("txt", targets.tokenTextField)
        assertEquals("part", targets.tokenPartialField)
        assertEquals("fin", targets.tokenFinalField)

        assertEquals("Lalt/VoiceIconMod;", targets.voiceIconUpdateMethod?.definingClass)
        assertEquals("upd", targets.voiceIconUpdateMethod?.name)
        assertTrue(targets.voiceIconUpdateIfEqzIndex >= 0)
        assertEquals(5, targets.voiceIconUpdateDefReg)
        assertEquals("Lalt/ApDef;", targets.voiceIconDescriptorType)
        assertEquals("rf", targets.voiceIconRefreshMethodName)
        assertEquals("ctxF", targets.voiceIconContextFieldName)
        assertEquals("stF", targets.voiceIconStateFieldName)
        assertEquals("tb", targets.apToBuilderMethodName)
        assertEquals("ic", targets.apBuilderIconResMethodName)
        assertEquals("pk", targets.apBuilderPressKeyMethodName)
        assertEquals("alt.ApDef", targets.apDescriptorClass)
        assertEquals("alt.ApBuilder", targets.apBuilderClass)
        assertEquals("bld", targets.apBuilderBuildMethod)
        assertEquals("acts", targets.apBuilderActionsField)
        assertEquals("alt.ActType", targets.apActionEnumClass)

        // Hook twice to verify idempotency and exact bytecode layout.
        installOfflineVoiceAndTranslateHooks(::getMutable, targets)
        installOfflineVoiceAndTranslateHooks(::getMutable, targets)

        fun countInterceptCalls(clsType: String, methodName: String) = getMutable(clsType).methods
            .single { it.name == methodName }
            .implementation!!.instructions.count {
                ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                    ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)
                    ?.let { ref ->
                        ref.definingClass == OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE &&
                            ref.name == "maybeInterceptVoiceEvent"
                    } == true
            }
        assertEquals(1, countInterceptCalls("Lalt/VoiceHandler;", "handle"))
        assertEquals(1, countInterceptCalls("Lalt/AgenticHandler;", "onEv"))
        assertEquals(1, countInterceptCalls("Lalt/NgaSwitcher;", "g"))
        assertEquals(1, countInterceptCalls("Lalt/VoiceExt4;", "m"))

        val hookedUpd = targets.voiceIconUpdateMethod!!
        val updInsns = hookedUpd.implementation!!.instructions.toList()
        val captureRef = (updInsns[0] as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertEquals(OFFLINE_VOICE_SELECTOR_RUNTIME_TYPE, captureRef?.definingClass)
        assertEquals("captureVoiceIconModule", captureRef?.name)

        val rewriteCalls = updInsns.count {
            ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)
                ?.name == "maybeRewriteVoiceAccessPoint"
        }
        assertEquals(1, rewriteCalls)
        val eqzIdx = updInsns.indexOfFirst { it.opcode == com.android.tools.smali.dexlib2.Opcode.IF_EQZ }
        assertTrue(eqzIdx > 0)
        val eqzTargetIdx = (updInsns[eqzIdx] as com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction)
            .target.location.index
        assertEquals(com.android.tools.smali.dexlib2.Opcode.RETURN_VOID, updInsns[eqzTargetIdx].opcode)

        val rewriteInsn = updInsns[eqzIdx + 1]
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC, rewriteInsn.opcode)
        val moveInsn = updInsns[eqzIdx + 2] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
        assertEquals(com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT_OBJECT, moveInsn.opcode)
        assertEquals(5, moveInsn.registerA)
        val castInsn = updInsns[eqzIdx + 3] as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
        assertEquals(com.android.tools.smali.dexlib2.Opcode.CHECK_CAST, updInsns[eqzIdx + 3].opcode)
        assertEquals(
            "Lalt/ApDef;",
            (castInsn.reference as com.android.tools.smali.dexlib2.iface.reference.TypeReference).type,
        )

        // Verify mutated classes serialize cleanly to DEX.
        val dexPool = com.android.tools.smali.dexlib2.writer.pool.DexPool(
            com.android.tools.smali.dexlib2.Opcodes.getDefault(),
        )
        for (cls in mutables.values) {
            dexPool.internClass(cls)
        }
        val memStore = com.android.tools.smali.dexlib2.writer.io.MemoryDataStore()
        dexPool.writeTo(memStore)
        assertTrue(memStore.data.isNotEmpty())

        // Verify rewriteDynamicConfigClinitOnClass writes the 6 new fields (resolved + 18.5.4 defaults).
        fun extractConfigStrings(state: RamblerPatchRunState): Map<String, String> {
            val cfg = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
                com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                    DYNAMIC_CONFIG_TYPE,
                    pub,
                    "Ljava/lang/Object;",
                    emptyList(),
                    null,
                    emptySet(),
                    emptyList(),
                    emptyList(),
                ),
            )
            rewriteDynamicConfigClinitOnClass(cfg, state)
            val result = mutableMapOf<String, String>()
            var last: String? = null
            for (insn in cfg.methods.single { it.name == "<clinit>" }.implementation!!.instructions) {
                if (insn.opcode == com.android.tools.smali.dexlib2.Opcode.CONST_STRING) {
                    last = ((insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        ?.reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string
                } else if (insn.opcode == com.android.tools.smali.dexlib2.Opcode.SPUT_OBJECT) {
                    val fName = ((insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        ?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference)?.name
                    if (fName != null && last != null) result[fName] = last
                }
            }
            return result
        }

        val resolvedStrings = extractConfigStrings(
            RamblerPatchRunState().apply {
                selectedFeatures.add(RamblerFeature.WAVEFORM)
                offlineVoiceTargets = targets
            },
        )
        assertEquals("rf", resolvedStrings["VOICE_ICON_REFRESH_METHOD"])
        assertEquals("ctxF", resolvedStrings["VOICE_ICON_CONTEXT_FIELD"])
        assertEquals("stF", resolvedStrings["VOICE_ICON_STATE_FIELD"])
        assertEquals("tb", resolvedStrings["AP_TO_BUILDER_METHOD"])
        assertEquals("ic", resolvedStrings["AP_BUILDER_ICON_RES_METHOD"])
        assertEquals("pk", resolvedStrings["AP_BUILDER_PRESS_KEY_METHOD"])
        assertEquals("alt.ApDef", resolvedStrings["AP_DESCRIPTOR_CLASS"])
        assertEquals("alt.ApBuilder", resolvedStrings["AP_BUILDER_BASE_CLASS"])
        assertEquals("bld", resolvedStrings["AP_BUILDER_BUILD_METHOD"])
        assertEquals("acts", resolvedStrings["AP_BUILDER_ACTIONS_FIELD"])
        assertEquals("alt.ActType", resolvedStrings["AP_ACTION_ENUM_CLASS"])
        assertEquals("lst", resolvedStrings["LATIN_IME_RESULT_LIST_FIELD"])
        assertEquals("txt", resolvedStrings["LATIN_IME_TOKEN_TEXT_FIELD"])
        assertEquals("fin", resolvedStrings["LATIN_IME_TOKEN_FINAL_FIELD"])
        assertEquals("part", resolvedStrings["LATIN_IME_TOKEN_PARTIAL_FIELD"])

        val defaultStrings = extractConfigStrings(
            RamblerPatchRunState().apply {
                selectedFeatures.add(RamblerFeature.WAVEFORM)
            },
        )
        assertEquals("a", defaultStrings["VOICE_ICON_REFRESH_METHOD"])
        assertEquals("b", defaultStrings["VOICE_ICON_CONTEXT_FIELD"])
        assertEquals("d", defaultStrings["VOICE_ICON_STATE_FIELD"])
        assertEquals("d", defaultStrings["AP_TO_BUILDER_METHOD"])
        assertEquals("i", defaultStrings["AP_BUILDER_ICON_RES_METHOD"])
        assertEquals("p", defaultStrings["AP_BUILDER_PRESS_KEY_METHOD"])
        assertEquals("mtr", defaultStrings["AP_DESCRIPTOR_CLASS"])
        assertEquals("mtm", defaultStrings["AP_BUILDER_BASE_CLASS"])
        assertEquals("a", defaultStrings["AP_BUILDER_BUILD_METHOD"])
        assertEquals("a", defaultStrings["AP_BUILDER_ACTIONS_FIELD"])
        assertEquals("qae", defaultStrings["AP_ACTION_ENUM_CLASS"])
        assertEquals("d", defaultStrings["LATIN_IME_TOKEN_FINAL_FIELD"])
        assertEquals("e", defaultStrings["LATIN_IME_TOKEN_PARTIAL_FIELD"])

        // Verify installVoiceOrbInputViewLifecycleHooks runs installInputViewLifecycleHooksOnClass unconditionally
        // for ALL resolved IME classes, even when optional secondary hooks are absent.
        val imeClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/TestIme;",
            pub,
            "Landroid/inputmethodservice/InputMethodService;",
            emptyList(),
            null,
            emptySet(),
            listOf(makeField("Lalt/TestIme;", "iv", TYPE_INPUT_VIEW)),
            listOf(
                makeMethod(
                    "Lalt/TestIme;",
                    "onStartInputView",
                    listOf(TYPE_EDITOR_INFO, "Z"),
                    "V",
                    pub,
                    4,
                    "return-void",
                ),
                makeMethod(
                    "Lalt/TestIme;",
                    "onFinishInputView",
                    listOf("Z"),
                    "V",
                    pub,
                    3,
                    "return-void",
                ),
            ),
        )
        val imeNoOptionalClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            "Lalt/TestImeNoOptional;",
            pub,
            "Landroid/inputmethodservice/InputMethodService;",
            emptyList(),
            null,
            emptySet(),
            listOf(makeField("Lalt/TestImeNoOptional;", "iv", TYPE_INPUT_VIEW)),
            listOf(
                makeMethod(
                    "Lalt/TestImeNoOptional;",
                    "onStartInputView",
                    listOf(TYPE_EDITOR_INFO, "Z"),
                    "V",
                    pub,
                    4,
                    "return-void",
                ),
            ),
        )
        val imeClasses = listOf(imeClass, imeNoOptionalClass)
        val imeMutables = hashMapOf<String, app.morphe.patcher.util.proxy.mutableTypes.MutableClass>()
        fun getImeMutable(type: String) = imeMutables.getOrPut(type) {
            app.morphe.patcher.util.proxy.mutableTypes.MutableClass(imeClasses.first { it.type == type })
        }
        installVoiceOrbInputViewLifecycleHooks(
            forEachClass = { block -> imeClasses.forEach(block) },
            mutableClassDefBy = ::getImeMutable,
        )
        installVoiceOrbInputViewLifecycleHooks(
            forEachClass = { block -> imeClasses.forEach(block) },
            mutableClassDefBy = ::getImeMutable,
        )
        fun countStartedCalls(clsType: String) = getImeMutable(clsType).methods
            .single { it.name == "onStartInputView" }
            .implementation!!.instructions.count {
                ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                    ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)
                    ?.name == "onInputViewStarted"
            }
        val onFinishCalls = getImeMutable("Lalt/TestIme;").methods.single { it.name == "onFinishInputView" }
            .implementation!!.instructions.count {
                ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                    ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)
                    ?.name == "onInputViewFinished"
            }
        assertEquals(1, countStartedCalls("Lalt/TestIme;"))
        assertEquals(1, countStartedCalls("Lalt/TestImeNoOptional;"))
        assertEquals(1, onFinishCalls)
    }

    private fun parseXml(xml: String) = DocumentBuilderFactory.newInstance().apply {
        isNamespaceAware = true
    }.newDocumentBuilder().parse(InputSource(StringReader(xml)))
}
