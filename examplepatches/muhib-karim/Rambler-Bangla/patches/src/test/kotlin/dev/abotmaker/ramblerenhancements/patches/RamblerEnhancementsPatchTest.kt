package dev.abotmaker.ramblerenhancements.patches

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory

class RamblerEnhancementsPatchTest {
    @Test
    fun catalogPublishesEverySingleAppGboardRamblerPatch() {
        val patches = PatchCatalog.morpheRegistrations
        assertEquals(14, patches.size)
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
        val activities = manifest.documentElement.childElements("application").single().childElements("activity")
        assertEquals(1, activities.size)
        assertEquals("false", activities.single().androidAttr("exported"))
        assertEquals(SETTINGS_ACTIVITY_CLASS, activities.single().androidAttr("name"))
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

        // Single crisp Rambler Enhancements category sits above Help & feedback with zero Hub duplicates.
        val topChildren = screen.documentElement.childElements()
        assertEquals(3, topChildren.size)
        assertEquals("rambler_dictionary", topChildren[0].androidAttr("key"))
        assertEquals("rambler_enh_cat_enhancements", topChildren[1].androidAttr("key"))
        assertEquals(
            "pref_key_jetson_feedback",
            topChildren[2].childElements("Preference").single().androidAttr("key"),
        )
        assertEquals(0, screen.getElementsByTagName("EditTextPreference").length)
        assertEquals(0, screen.getElementsByTagName("SwitchPreferenceCompat").length)
        val injectedPrefs = topChildren[1].childElements("Preference")
        assertEquals(
            listOf(
                "rambler_enh_bangla_entry",
                "rambler_enh_custom_instructions_entry",
                "rambler_enh_hub_entry",
            ),
            injectedPrefs.map { it.androidAttr("key") },
        )
        val sections = (0 until screen.getElementsByTagName("extra").length).map { idx ->
            (screen.getElementsByTagName("extra").item(idx) as org.w3c.dom.Element)
                .androidAttr("value")
        }
        assertEquals(listOf("bangla", "custom_instructions"), sections)
        val hubIntent = injectedPrefs.last().childElements("intent").single()
        assertEquals(OPEN_SETTINGS_ACTION, hubIntent.androidAttr("action"))
        assertEquals(0, hubIntent.childElements("extra").size)

        // Partial selection without Bangla or Custom Instructions injects only the single Hub entry.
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
        val waveformCat = waveformOnlyScreen.documentElement.childElements().first()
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
        assertEquals(
            listOf("rambler_enh_hub_entry"),
            amoledOnlyScreen.documentElement.childElements().first()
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
        injectSettingsEntryPreference(voiceScreen)
        injectSettingsEntryPreference(voiceScreen)
        assertEquals(1, voiceScreen.getElementsByTagName("Preference").length)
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

    private fun parseXml(xml: String) = DocumentBuilderFactory.newInstance().apply {
        isNamespaceAware = true
    }.newDocumentBuilder().parse(InputSource(StringReader(xml)))
}
