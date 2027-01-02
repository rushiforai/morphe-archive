package dev.abotmaker.ramblerenhancements.patches

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory

class RamblerEnhancementsPatchTest {
    @Test
    fun catalogPublishesAllNineSingleAppGboardRamblerPatches() {
        val patches = PatchCatalog.morpheRegistrations
        assertEquals(10, patches.size)
        val names = patches.mapNotNull { it.name }.toSet()
        assertEquals(
            setOf(
                "App Name & ID",
                "Rambler Waveform Animation",
                "Rambler Custom Instructions",
                "Rambler Personal Dictionary",
                "Rambler Contact Names",
                "Rambler Cursor-Aware Editing",
                "Rambler App Context",
                "Rambler Productivity Tools",
                "Rambler AI Write & Saved Prompts",
                "Rambler Offline Dictation",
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
            assertEquals(2, targets.size)
            assertTrue(
                "Patch ${patch.name} should declare stable verified target $VERIFIED_GBOARD_VERSION",
                targets.any { it.version == VERIFIED_GBOARD_VERSION && !it.isExperimental },
            )
            assertTrue(
                "Patch ${patch.name} should declare stable verified target $LEGACY_GBOARD_VERSION",
                targets.any { it.version == LEGACY_GBOARD_VERSION && !it.isExperimental },
            )
            assertTrue(
                "Patch ${patch.name} should have a concise non-blank description",
                patch.description.orEmpty().isNotBlank() && patch.description.orEmpty().length <= 280,
            )
        }
    }

    @Test
    fun recommendedGboardVersionIs1883() {
        val targets = COMPATIBILITY_GBOARD.targets
        assertEquals("18.8.3.1022711984-release-arm64-v8a", targets.first().version)
    }

    @Test
    fun missingBindingsFallBackToTheNamesOfThePatchedVersion() {
        fun prefsClass(legacy: Boolean): String {
            val configClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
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
            rewriteDynamicConfigClinitOnClass(configClass, RamblerPatchRunState(), legacyGboard = legacy)
            val references = configClass.methods.single { it.name == "<clinit>" }.implementation!!.instructions
                .filterIsInstance<com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction>()
                .map { it.reference }
            val field = references.indexOfFirst {
                (it as? com.android.tools.smali.dexlib2.iface.reference.FieldReference)?.name == "PREFS_CLASS"
            }
            return (references[field - 1] as com.android.tools.smali.dexlib2.iface.reference.StringReference).string
        }
        assertEquals("qzm", prefsClass(legacy = false))
        assertEquals("qvt", prefsClass(legacy = true))
    }

    @Test
    fun ownAiServerIsReachable() {
        val manifest = parseXml(
            """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.google.android.inputmethod.latin">
                <application android:usesCleartextTraffic="false" />
            </manifest>
            """.trimIndent(),
        )
        repeat(2) { allowOwnAiServer(manifest) }
        val root = manifest.documentElement
        assertEquals("true", root.childElements("application").single().androidAttr("usesCleartextTraffic"))
        assertEquals(
            listOf("android.permission.ACCESS_LOCAL_NETWORK"),
            root.childElements("uses-permission").map { it.androidAttr("name") },
        )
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
        assertEquals("orientation|screenSize", activities.single().androidAttr("configChanges"))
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

        // No duplicate top Instructions shortcut; a single Rambler Enhancements (abotmaker patches)
        // category sits cleanly above Help and feedback with Open Hub + GitHub Issues + X follow.
        val topChildren = screen.documentElement.childElements()
        assertEquals(3, topChildren.size)
        assertEquals("rambler_dictionary", topChildren[0].androidAttr("key"))
        val enhCategory = topChildren[1]
        assertEquals("rambler_enh_cat_enhancements", enhCategory.androidAttr("key"))
        assertEquals("@string/rambler_enhancements_entry_title", enhCategory.androidAttr("title"))
        assertEquals(
            "pref_key_jetson_feedback",
            topChildren[2].childElements("Preference").single().androidAttr("key"),
        )
        assertEquals(0, screen.getElementsByTagName("EditTextPreference").length)
        assertEquals(0, screen.getElementsByTagName("SwitchPreferenceCompat").length)
        assertEquals(0, screen.getElementsByTagName("extra").length)

        val enhRows = enhCategory.childElements("Preference")
        assertEquals(
            listOf(
                "rambler_enh_hub_entry",
                "rambler_enh_github_issues_entry",
                "rambler_enh_x_follow_entry",
            ),
            enhRows.map { it.androidAttr("key") },
        )
        assertEquals("@drawable/ic_rambler_enh_hub", enhRows[0].androidAttr("icon"))
        assertEquals(OPEN_SETTINGS_ACTION, enhRows[0].childElements("intent").single().androidAttr("action"))
        assertEquals("@drawable/ic_rambler_enh_github", enhRows[1].androidAttr("icon"))
        assertEquals("android.intent.action.VIEW", enhRows[1].childElements("intent").single().androidAttr("action"))
        assertEquals(GITHUB_ISSUES_URL, enhRows[1].childElements("intent").single().androidAttr("data"))
        assertEquals("@drawable/ic_rambler_enh_x", enhRows[2].androidAttr("icon"))
        assertEquals("android.intent.action.VIEW", enhRows[2].childElements("intent").single().androidAttr("action"))
        assertEquals(X_PROFILE_URL, enhRows[2].childElements("intent").single().androidAttr("data"))

        // Partial selection still injects the unified single Hub + links category; empty selection is a no-op.
        val waveformOnlyScreen = parseXml(
            """
            <PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
                <androidx.preference.PreferenceCategory>
                    <Preference android:key="pref_key_jetson_feedback" />
                </androidx.preference.PreferenceCategory>
            </PreferenceScreen>
            """.trimIndent(),
        )
        injectExhaustiveJetsonVoicePreferences(waveformOnlyScreen, emptySet())
        assertEquals(1, waveformOnlyScreen.documentElement.childElements().size)
        injectExhaustiveJetsonVoicePreferences(waveformOnlyScreen, setOf(RamblerFeature.WAVEFORM))
        assertEquals(0, waveformOnlyScreen.getElementsByTagName("EditTextPreference").length)
        assertEquals(0, waveformOnlyScreen.getElementsByTagName("SwitchPreferenceCompat").length)
        assertEquals(
            listOf(
                "rambler_enh_hub_entry",
                "rambler_enh_github_issues_entry",
                "rambler_enh_x_follow_entry",
            ),
            waveformOnlyScreen.documentElement.childElements().first()
                .childElements("Preference").map { it.androidAttr("key") },
        )

        val voiceScreen = parseXml(
            """
            <PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
                <PreferenceCategory android:dependency="pref_voice_input" />
            </PreferenceScreen>
            """.trimIndent(),
        )
        injectSettingsEntryPreference(voiceScreen)
        injectSettingsEntryPreference(voiceScreen)
        val voiceCategories = voiceScreen.documentElement.childElements("PreferenceCategory")
        assertEquals(2, voiceCategories.size)
        assertEquals("rambler_enh_voice_entry_category", voiceCategories[1].androidAttr("key"))
        assertEquals("pref_voice_input", voiceCategories[1].androidAttr("dependency"))
        val voiceEntryPref = voiceCategories[1].childElements("Preference").single()
        assertEquals("rambler_enhancements_entry", voiceEntryPref.androidAttr("key"))
        assertEquals("@drawable/ic_rambler_enh_hub", voiceEntryPref.androidAttr("icon"))
        assertEquals(OPEN_SETTINGS_ACTION, voiceEntryPref.childElements("intent").single().androidAttr("action"))

        // Gboard 18.8+ setting_rambler_voice_typing.xml (two PreferenceCategory nodes + trailing FooterPreference)
        val rambler188Screen = parseXml(
            """
            <PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
                <androidx.preference.PreferenceCategory>
                    <SwitchPreferenceCompat android:key="import_user_contacts" />
                    <Preference android:key="rambler_dictionary" />
                </androidx.preference.PreferenceCategory>
                <androidx.preference.PreferenceCategory>
                    <Preference android:key="pref_key_jetson_feedback" />
                </androidx.preference.PreferenceCategory>
                <com.android.settingslib.widget.FooterPreference android:key="rambler_voice_typing_footer" />
            </PreferenceScreen>
            """.trimIndent(),
        )
        injectExhaustiveJetsonVoicePreferences(rambler188Screen, allFeatures)
        injectExhaustiveJetsonVoicePreferences(rambler188Screen, allFeatures)
        val children188 = rambler188Screen.documentElement.childElements()
        assertEquals(4, children188.size)
        assertEquals(
            "rambler_dictionary",
            children188[0].childElements("Preference").single().androidAttr("key"),
        )
        assertEquals(
            "rambler_enh_cat_enhancements",
            children188[1].androidAttr("key"),
        )
        assertEquals(3, children188[1].childElements("Preference").size)
        assertEquals(
            "pref_key_jetson_feedback",
            children188[2].childElements("Preference").single().androidAttr("key"),
        )
        assertEquals(
            "rambler_voice_typing_footer",
            children188[3].androidAttr("key"),
        )
    }

    @Test
    fun protoRepeatedFieldNumberResolverSelectsFieldThreeOn1854And188() {
        fun buildStatsClass(rawInfo: String, fieldNames: List<String>): com.android.tools.smali.dexlib2.iface.ClassDef {
            val insns = mutableListOf<com.android.tools.smali.dexlib2.iface.instruction.Instruction>(
                com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                    com.android.tools.smali.dexlib2.Opcode.CONST_STRING,
                    0,
                    com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference(rawInfo),
                ),
            )
            for (name in fieldNames) {
                insns += com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                    com.android.tools.smali.dexlib2.Opcode.CONST_STRING,
                    1,
                    com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference(name),
                )
            }
            insns += com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                com.android.tools.smali.dexlib2.Opcode.RETURN_OBJECT,
                0,
            )
            val method = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Ltest/MuseStats;",
                "a",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("I", emptySet(), null),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null),
                ),
                "Ljava/lang/Object;",
                com.android.tools.smali.dexlib2.AccessFlags.PROTECTED.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(2, insns, emptyList(), emptyList()),
            )
            return com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Ltest/MuseStats;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(method),
            )
        }

        // Gboard 18.5.4 scf: proto field #3 is "b"
        val scf1854 = buildStatsClass(
            rawInfo = "\u0004\u0004\u0000\u0001\u0003\u0007\u0004\u0001\u0001\u0000\u0003\u001b\u0005\u1009\u0001\u0006\u1009\u0002\u00072",
            fieldNames = listOf("f", "b", "c", "d", "e"),
        )
        assertEquals(
            "b",
            RamblerDynamicResolver.findProtoRepeatedFieldByNumber(scf1854, setOf("b"), 3),
        )

        // Gboard 18.8.x akjx: field #1 is "b", field #3 is "d", field #4 is "e", #9 is "i", #10 is "j"
        val akjx188 = buildStatsClass(
            rawInfo = "\u0004\t\u0000\u0001\u0001\n\t\u0001\u0005\u0000\u0001\u001b\u0002\u1002\u0000\u0003\u001b\u0004\u001b\u0005\u1009\u0001\u0006\u1009\u0002\u00072\t\u001b\n\u001b",
            fieldNames = listOf("k", "b", "c", "d", "e", "f", "g", "h", "i", "j"),
        )
        assertEquals(
            "d",
            RamblerDynamicResolver.findProtoRepeatedFieldByNumber(
                akjx188,
                setOf("b", "d", "e", "i", "j"),
                3,
            ),
        )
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

    /** Gboard's commit method in short: isPresent(), a copy to a high register, and the branch. */
    private fun commitInstructions(
        extra: com.android.tools.smali.dexlib2.iface.instruction.Instruction? = null,
        extraAt: Int = 0,
        optionalMethod: String = "isPresent",
    ): List<com.android.tools.smali.dexlib2.iface.instruction.Instruction> {
        fun call(opcode: com.android.tools.smali.dexlib2.Opcode, type: String, name: String, returns: String) =
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                opcode, 1, 9, 0, 0, 0, 0,
                com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
                    type, name, emptyList(), returns,
                ),
            )
        val list = mutableListOf<com.android.tools.smali.dexlib2.iface.instruction.Instruction>(
            call(com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL, "Lj$/util/Optional;", optionalMethod, "Z"),
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT, 10,
            ),
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22x(
                com.android.tools.smali.dexlib2.Opcode.MOVE_FROM16, 20, 10,
            ),
            call(com.android.tools.smali.dexlib2.Opcode.INVOKE_INTERFACE, "Lpfg;", "n", "V"),
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t(
                com.android.tools.smali.dexlib2.Opcode.IF_EQZ, 20, 3,
            ),
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
            ),
        )
        if (extra != null) list.add(extraAt, extra)
        return list
    }

    @Test
    fun commitHookOnlyReadsGboardsAppendAnswerWhenItIsProven() {
        fun setsInt(register: Int) =
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21s(
                com.android.tools.smali.dexlib2.Opcode.CONST_16, register, 1,
            )
        // The hook goes in after n(), at 4, right before the branch.
        assertEquals(20, RamblerDynamicResolver.resolveAppendedRegister(commitInstructions(), 4, 4))
        // An unrelated register in between is fine.
        assertEquals(
            20,
            RamblerDynamicResolver.resolveAppendedRegister(commitInstructions(setsInt(7), 4), 4, 5),
        )
        // Written again after the hook, before it, or a copy of something else: left alone.
        assertEquals(
            null,
            RamblerDynamicResolver.resolveAppendedRegister(commitInstructions(setsInt(20), 4), 4, 5),
        )
        assertEquals(
            null,
            RamblerDynamicResolver.resolveAppendedRegister(commitInstructions(setsInt(20), 3), 5, 5),
        )
        assertEquals(
            null,
            RamblerDynamicResolver.resolveAppendedRegister(commitInstructions(setsInt(10), 2), 5, 5),
        )
        assertEquals(
            null,
            RamblerDynamicResolver.resolveAppendedRegister(
                commitInstructions(optionalMethod = "isEmpty"), 4, 4,
            ),
        )
    }

    /** As in Gboard 18.8.3: both ways copy the answer, but one then reuses its first register. */
    @Test
    fun appendAnswerIsFollowedThroughBothWaysOfTheRealCode() {
        fun copy() = com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22x(
            com.android.tools.smali.dexlib2.Opcode.MOVE_FROM16, 20, 10,
        )
        fun code(secondWay: com.android.tools.smali.dexlib2.iface.instruction.Instruction) = listOf(
            commitInstructions()[0], // 0: isPresent()
            commitInstructions()[1], // 3: v10 = answer
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t(
                com.android.tools.smali.dexlib2.Opcode.IF_EQZ, 14, 6, // 4: to 10
            ),
            copy(), // 6
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                com.android.tools.smali.dexlib2.Opcode.CONST_4, 10, 0, // 8: v10 is reused
            ),
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10t(
                com.android.tools.smali.dexlib2.Opcode.GOTO, 3, // 9: to 12
            ),
            secondWay, // 10
            commitInstructions()[3], // 12: n()
            commitInstructions()[4], // 15: if-eqz v20
            commitInstructions()[5],
            commitInstructions()[5],
        )
        assertEquals(20, RamblerDynamicResolver.resolveAppendedRegister(code(copy()), 8, 8))
        // One of the two ways brings something else.
        assertEquals(
            null,
            RamblerDynamicResolver.resolveAppendedRegister(
                code(
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21s(
                        com.android.tools.smali.dexlib2.Opcode.CONST_16, 20, 1,
                    ),
                ),
                8, 8,
            ),
        )
    }

    @Test
    fun commitHookPassesTheAnswerFirstAndWorksWithoutIt() {
        for (register in listOf(20, null)) {
            val method = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    "Lfiu;", "G", emptyList(), "V",
                    com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                    emptySet(), emptySet(),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                        50, commitInstructions(), emptyList(), emptyList(),
                    ),
                ),
            )
            installCommitPipelineHook(
                CommitPipelineTargets(
                    targetMethod = method,
                    insertIndex = 4,
                    pcnRegister = 1,
                    textRegister = 3,
                    pcnGetEditorInfoMethod = "l",
                    pcnPerformActionMethod = "y",
                    appendedRegister = register,
                ),
            )
            val added = method.implementation!!.instructions.drop(4)
            val names = added
                .mapNotNull {
                    (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                        as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
                }
                .map { it.name }
            assertEquals(listOfNotNull("noteCommitKind".takeIf { register != null }, "processCommitText"), names)
            if (register != null) {
                val call = added.first() as
                    com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
                assertEquals(register, call.startRegister)
                assertEquals(1, call.registerCount)
            }
        }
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
        val onVoiceStop = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lfhv;",
                "fI",
                emptyList(),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    4,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                            com.android.tools.smali.dexlib2.Opcode.CONST_STRING,
                            0,
                            com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference("onVoiceStop"),
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                            com.android.tools.smali.dexlib2.Opcode.CONST_STRING,
                            1,
                            com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference(
                                "agentic_dictation_session_limit_reminder",
                            ),
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                            com.android.tools.smali.dexlib2.Opcode.CONST_STRING,
                            2,
                            com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference(
                                "Auto-retrying session on voice stop",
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
        val onVoiceError = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lfhv;",
                "d",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Lshg;", emptySet(), null),
                ),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    4,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                            com.android.tools.smali.dexlib2.Opcode.CONST_STRING,
                            0,
                            com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference(
                                "onVoiceError called after extension inactivation.",
                            ),
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                            com.android.tools.smali.dexlib2.Opcode.CONST_STRING,
                            1,
                            com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference(
                                "Pending auto-retry on voice error: %s",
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
        val abortVoiceSession = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lfhv;",
                "x",
                emptyList(),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PROTECTED.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    4,
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                            com.android.tools.smali.dexlib2.Opcode.CONST_STRING,
                            0,
                            com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference(
                                "Aborting Jetson session.",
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

        val stockSoundPlay = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                "Lshf;",
                "c",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("I", emptySet(), null),
                ),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                    com.android.tools.smali.dexlib2.AccessFlags.SYNCHRONIZED.value,
                emptySet(),
                emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    5,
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

        installVoiceLifecycleStatsHooks(
            VoiceLifecycleTargets(
                onVoiceStartMethod = onStart,
                onListeningStopMethod = onStop,
                onVoiceStopMethod = onVoiceStop,
                onVoiceStopActiveStringIndex = 1,
                onVoiceStopAutoRetryStringIndex = 2,
                onVoiceErrorMethod = onVoiceError,
                onVoiceErrorInactiveStringIndex = 0,
                onVoiceErrorPendingRetryStringIndex = 2,
                abortVoiceSessionMethod = abortVoiceSession,
                abortVoiceSessionActiveStringIndex = 0,
                voiceSoundManagerPlayMethod = stockSoundPlay,
            ),
        )

        val startFirst = onStart.implementation!!.instructions.first() as
            com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
        val stopFirst = onStop.implementation!!.instructions.first() as
            com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC, startFirst.opcode)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC, stopFirst.opcode)
        assertEquals(
            "onVoiceStart",
            (startFirst.reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference).name,
        )
        assertEquals(
            "onListeningStop",
            (stopFirst.reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference).name,
        )

        fun invokedNames(m: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod): List<String> =
            m.implementation!!.instructions
                .filter {
                    it.opcode == com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC ||
                        it.opcode == com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE
                }
                .map {
                    ((it as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                        .reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference).name
                }

        assertEquals(listOf("onVoiceStop", "onVoiceErrorPendingRetry"), invokedNames(onVoiceStop))
        // The error hook gets Gboard's reason: the method's only parameter, in its last register.
        val errorBegin = onVoiceError.implementation!!.instructions.first() as
            com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
        assertEquals(3, errorBegin.startRegister)
        assertEquals(1, errorBegin.registerCount)
        assertEquals(
            listOf(
                "onVoiceErrorBegin",
                "onVoiceErrorInactive",
                "onVoiceErrorFinished",
                "onVoiceErrorPendingRetry",
                "onVoiceErrorFinished",
            ),
            invokedNames(onVoiceError),
        )
        assertEquals(listOf("onVoiceAbort"), invokedNames(abortVoiceSession))
        assertEquals(listOf("shouldSuppressStockVoiceSound"), invokedNames(stockSoundPlay))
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
        val controllerCtor = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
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
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                        ),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        installToolbarAccessPointHooks(
            AccessPointTargets(
                orderFactoryMethod = orderMethod,
                controllerConstructor = controllerCtor,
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
            ),
        )

        val orderInvokes = orderMethod.implementation!!.instructions
            .filterIsInstance<com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction>()
            .mapNotNull { it.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference }
        assertTrue(orderInvokes.any { it.name == "includeOrderCatalog" })

        val ctorInsns = controllerCtor.implementation!!.instructions.toList()
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE, ctorInsns[0].opcode)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.RETURN_VOID, ctorInsns[1].opcode)
        val ctorRef = (ctorInsns[0] as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            .reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertEquals("afterControllerCreated", ctorRef.name)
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

        // getInitialKeyboardState is wrapped with 5 registers and delegates to private morpheRamblerStockInitialState.
        val wrappedInit = langPickerClass.methods.single { it.name == "em" }
        val helperInit = langPickerClass.methods.single { it.name == "morpheRamblerStockInitialState" }
        assertEquals(5, wrappedInit.implementation!!.registerCount)
        assertEquals(3, helperInit.implementation!!.registerCount)
        assertTrue((helperInit.accessFlags and com.android.tools.smali.dexlib2.AccessFlags.PRIVATE.value) != 0)
        val wrappedInvokes = wrappedInit.implementation!!.instructions
            .filterIsInstance<com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction>()
            .mapNotNull { (it.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)?.name }
        assertEquals(listOf("shouldClearNoImePickerState", "morpheRamblerStockInitialState"), wrappedInvokes)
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
        assertEquals(listOf(4 to 3), wuFirstBranches["dispatchTouchEvent"])
        assertEquals(listOf(4 to 3), wuFirstBranches["morpheRamblerStockDispatchTouch"])

        // Order 2: Rambler Enhancements runs FIRST, GboardWu v4.5.0 runs SECOND.
        val skvRamblerFirst = makeSoftKeyboardView()
        runRamblerSpacebarHook(skvRamblerFirst)
        applyGboardWuV450ClipboardSelectAllTouchWrapper(skvRamblerFirst)
        val ramblerFirstBranches = serializeAndVerifyBranches(skvRamblerFirst)
        assertEquals(listOf(4 to 3), ramblerFirstBranches["dispatchTouchEvent"])
        assertEquals(listOf(4 to 3), ramblerFirstBranches["jasondevClipboardStockTouch"])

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
    fun learnedFixesHooksInjectCleanlyAndRoundTripThroughDexPool() {
        fun makeInputCtxChanged(className: String, regs: Int): app.morphe.patcher.util.proxy.mutableTypes.MutableClass {
            val m = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                className,
                "a",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        "Lpdg;",
                        emptySet(),
                        null,
                    ),
                ),
                "V",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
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
            )
            return app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
                com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                    className,
                    com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                    "Ljava/lang/Object;",
                    emptyList(),
                    null,
                    emptySet(),
                    emptyList(),
                    listOf(m),
                ),
            )
        }

        val lowRegCls = makeInputCtxChanged("Lfhu;", 8)
        val highRegCls = makeInputCtxChanged("LfhuHigh;", 22)
        val onDeactivate = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            "Lfhv;",
            "hj",
            emptyList(),
            "V",
            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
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
        val extCls = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lfhv;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(onDeactivate),
            ),
        )

        installLearnedFixesHooks(
            LearnedFixesTargets(
                onAppInputContextChangedMethod = lowRegCls.methods.single(),
                onDeactivateMethod = extCls.methods.single(),
            ),
        )
        installLearnedFixesHooks(
            LearnedFixesTargets(
                onAppInputContextChangedMethod = highRegCls.methods.single(),
                onDeactivateMethod = null,
            ),
        )

        val lowFirst = lowRegCls.methods.single().implementation!!.instructions.first()
            as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC, lowFirst.opcode)
        assertEquals(
            "onAppInputContextChanged",
            (lowFirst.reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference).name,
        )

        val highFirst = highRegCls.methods.single().implementation!!.instructions.first()
            as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE, highFirst.opcode)
        assertEquals(
            "onAppInputContextChanged",
            (highFirst.reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference).name,
        )

        val deactFirst = extCls.methods.single().implementation!!.instructions.first()
            as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC, deactFirst.opcode)
        assertEquals(
            "onExtensionDeactivate",
            (deactFirst.reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference).name,
        )

        val pool = com.android.tools.smali.dexlib2.writer.pool.DexPool(
            com.android.tools.smali.dexlib2.Opcodes.getDefault(),
        )
        pool.internClass(lowRegCls)
        pool.internClass(highRegCls)
        pool.internClass(extCls)
        val store = com.android.tools.smali.dexlib2.writer.io.MemoryDataStore()
        pool.writeTo(store)
        val dex = com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile(
            com.android.tools.smali.dexlib2.Opcodes.getDefault(),
            com.android.tools.smali.dexlib2.dexbacked.DexBuffer(store.data),
        )
        assertEquals(3, dex.classes.size)
    }

    @Test
    fun preferenceVectorDrawablesAreValidTintedVectors() {
        val drawables = ramblerPreferenceDrawableXmls()
        assertEquals(
            setOf(
                "res/drawable/ic_rambler_enh_hub.xml",
                "res/drawable/ic_rambler_enh_github.xml",
                "res/drawable/ic_rambler_enh_x.xml",
            ),
            drawables.keys,
        )
        for ((path, xml) in drawables) {
            val doc = parseXml(xml)
            val root = doc.documentElement
            assertEquals("Root element for $path", "vector", root.tagName)
            assertEquals("24dp", root.androidAttr("width"))
            assertEquals("24dp", root.androidAttr("height"))
            assertEquals("?android:attr/colorControlNormal", root.androidAttr("tint"))
            val paths = root.childElements("path")
            assertTrue("Vector $path should have at least one <path>", paths.isNotEmpty())
            assertTrue(
                "Vector $path should have non-blank pathData",
                paths.all { !it.androidAttr("pathData").isNullOrBlank() },
            )
        }
    }

    @Test
    fun preferenceKeyAndSetVisibleResolversMatchObfuscatedAndroidxPreference() {
        val prefType = "Landroidx/preference/Preference;"
        val setKeyMethod = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            prefType,
            "K",
            listOf(com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null)),
            "V",
            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                3,
                listOf(
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c(
                        com.android.tools.smali.dexlib2.Opcode.IPUT_OBJECT,
                        2,
                        1,
                        com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference(
                            prefType,
                            "r",
                            "Ljava/lang/String;",
                        ),
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                        com.android.tools.smali.dexlib2.Opcode.CONST_STRING,
                        0,
                        com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference(
                            "Preference does not have a key assigned.",
                        ),
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                        com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                    ),
                ),
                emptyList(),
                emptyList(),
            ),
        )
        // Decoy boolean setter (like setEnabled): writes boolean AND calls zero-arg self notifyChanged().
        val setEnabledDecoy = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            prefType,
            "H",
            listOf(com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Z", emptySet(), null)),
            "V",
            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                2,
                listOf(
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c(
                        com.android.tools.smali.dexlib2.Opcode.IPUT_BOOLEAN,
                        1,
                        0,
                        com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference(
                            prefType,
                            "w",
                            "Z",
                        ),
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                        com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL,
                        1,
                        0,
                        0,
                        0,
                        0,
                        0,
                        com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
                            prefType,
                            "d",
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
        )
        // Real setVisible(Z)V: writes boolean AND invokes listener.b(Preference)V with no self zero-arg call.
        val setVisibleMethod = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            prefType,
            "W",
            listOf(com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Z", emptySet(), null)),
            "V",
            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
            emptySet(),
            emptySet(),
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                3,
                listOf(
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c(
                        com.android.tools.smali.dexlib2.Opcode.IPUT_BOOLEAN,
                        2,
                        1,
                        com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference(
                            prefType,
                            "x",
                            "Z",
                        ),
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                        com.android.tools.smali.dexlib2.Opcode.INVOKE_INTERFACE,
                        2,
                        0,
                        1,
                        0,
                        0,
                        0,
                        com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
                            "Landroidx/preference/d;",
                            "b",
                            listOf(prefType),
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
        )
        val prefClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            prefType,
            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(setKeyMethod, setEnabledDecoy, setVisibleMethod),
        )
        assertEquals("r", RamblerDynamicResolver.resolvePreferenceKeyField(prefClass))
        assertEquals("W", RamblerDynamicResolver.resolvePreferenceSetVisibleMethod(prefClass))

        // Fallback hasKey()Z resolver using TextUtils.isEmpty(this.k).
        val hasKeyMethod = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            prefType,
            "ab",
            emptyList(),
            "Z",
            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                2,
                listOf(
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c(
                        com.android.tools.smali.dexlib2.Opcode.IGET_OBJECT,
                        0,
                        1,
                        com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference(
                            prefType,
                            "k",
                            "Ljava/lang/String;",
                        ),
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                        com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC,
                        1,
                        0,
                        0,
                        0,
                        0,
                        0,
                        com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
                            "Landroid/text/TextUtils;",
                            "isEmpty",
                            listOf("Ljava/lang/CharSequence;"),
                            "Z",
                        ),
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                        com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT,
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
        val fallbackClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            prefType,
            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(hasKeyMethod),
        )
        assertEquals("k", RamblerDynamicResolver.resolvePreferenceKeyField(fallbackClass))
    }

    @Test
    fun voiceSettingsVisibilityAndAppStartupWrappersProduceValidDex() {
        val voiceType = "Lcom/google/android/apps/inputmethod/libs/voiceime/VoiceSettingsFragment;"
        val selectorType = "Lcom/google/android/apps/inputmethod/libs/voiceime/CustomSelectorWithWidgetPreference;"
        val selectorMethod = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            voiceType,
            "aE",
            listOf(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Z", emptySet(), null),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Lqvt;", emptySet(), null),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(selectorType, emptySet(), null),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(selectorType, emptySet(), null),
            ),
            "V",
            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                com.android.tools.smali.dexlib2.AccessFlags.STATIC.value or
                com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
            emptySet(),
            emptySet(),
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                4,
                listOf(
                    // Mirrors R8's in-place p0 mutation (`xor-int/lit8 p0, p0, 1`) that made a
                    // branchless wrapper mandatory.
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22b(
                        com.android.tools.smali.dexlib2.Opcode.XOR_INT_LIT8,
                        0,
                        0,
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
        val setupMethod = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            voiceType,
            "aJ",
            emptyList(),
            "V",
            com.android.tools.smali.dexlib2.AccessFlags.PRIVATE.value or
                com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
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
        )
        val voiceClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                voiceType,
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(selectorMethod, setupMethod),
            ),
        )
        val voiceTargets = VoiceSettingsVisibilityTargets(
            voiceSettingsClass = voiceClass,
            selectorUpdateMethod = voiceClass.methods.single { it.name == "aE" },
            setupUnifiedLayoutMethod = voiceClass.methods.single { it.name == "aJ" },
        )
        installVoiceSettingsVisibilityHooks(voiceTargets)
        // Idempotent on second call.
        installVoiceSettingsVisibilityHooks(voiceTargets)

        assertEquals(4, voiceClass.methods.size)
        assertTrue(voiceClass.methods.any { it.name == "morpheRamblerEnhStockSelectorUpdate" })
        assertTrue(voiceClass.methods.any { it.name == "morpheRamblerEnhStockSetupUnifiedLayout" })
        val wrappedSelector = voiceClass.methods.single { it.name == "aE" }
        val selectorCalls = wrappedSelector.implementation!!.instructions
            .mapNotNull { (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference }
            .map { it.name }
        assertEquals(
            listOf("morpheRamblerEnhStockSelectorUpdate", "syncVoiceSettingsVisibilityFromSelector"),
            selectorCalls,
        )
        val wrappedSetup = voiceClass.methods.single { it.name == "aJ" }
        val setupCalls = wrappedSetup.implementation!!.instructions
            .mapNotNull { (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference }
            .map { it.name }
        assertEquals(
            listOf("morpheRamblerEnhStockSetupUnifiedLayout", "syncVoiceSettingsVisibilityFromFragment"),
            setupCalls,
        )

        val appOnCreate = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            "Leux;",
            "onCreate",
            emptyList(),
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
        )
        val appClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Leux;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Landroid/app/Application;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(appOnCreate),
            ),
        )
        val appTargets = AppStartupTargets(
            ownerClass = appClass,
            onCreateMethod = appClass.methods.single { it.name == "onCreate" },
        )
        installAppStartupHook(appTargets)
        installAppStartupHook(appTargets)

        assertEquals(2, appClass.methods.size)
        assertTrue(appClass.methods.any { it.name == "morpheRamblerEnhStockAppOnCreate" })
        val wrappedOnCreate = appClass.methods.single { it.name == "onCreate" }
        val onCreateCalls = wrappedOnCreate.implementation!!.instructions
            .mapNotNull { (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference }
            .map { it.name }
        assertEquals(listOf("morpheRamblerEnhStockAppOnCreate", "install"), onCreateCalls)

        val pool = com.android.tools.smali.dexlib2.writer.pool.DexPool(
            com.android.tools.smali.dexlib2.Opcodes.getDefault(),
        )
        pool.internClass(voiceClass)
        pool.internClass(appClass)
        val store = com.android.tools.smali.dexlib2.writer.io.MemoryDataStore()
        pool.writeTo(store)
        val dex = com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile(
            com.android.tools.smali.dexlib2.Opcodes.getDefault(),
            com.android.tools.smali.dexlib2.dexbacked.DexBuffer(store.data),
        )
        assertEquals(2, dex.classes.size)
    }

    @Test
    fun minimizeKeyboardButtonHooksHandleMultipleReadsInSameMethodAndRoundTripDex() {
        val getFlagRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
            "Lomh;",
            "g",
            emptyList(),
            "Ljava/lang/Object;",
        )
        val boolValRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
            "Ljava/lang/Boolean;",
            "booleanValue",
            emptyList(),
            "Z",
        )
        val alFieldRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference(
            "Lmsb;",
            "n",
            "Lomh;",
        )
        val cursorFieldRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference(
            "Lmsb;",
            "m",
            "Lomh;",
        )
        val boolTypeRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference(
            "Ljava/lang/Boolean;",
        )

        // Single method reading BOTH flags (mirrors 18.5.4 Lnkk;->g), with registerCount = 18
        // to also exercise invoke-static/range in wide-register methods like Lfiu;->m.
        val multiReadMethod = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            "Lnlz;",
            "j",
            emptyList(),
            "Z",
            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                18,
                listOf(
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                        com.android.tools.smali.dexlib2.Opcode.SGET_OBJECT, 6, alFieldRef,
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                        com.android.tools.smali.dexlib2.Opcode.INVOKE_INTERFACE, 1, 6, 0, 0, 0, 0, getFlagRef,
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                        com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT_OBJECT, 6,
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                        com.android.tools.smali.dexlib2.Opcode.CHECK_CAST, 6, boolTypeRef,
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                        com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL, 1, 6, 0, 0, 0, 0, boolValRef,
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                        com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT, 6,
                    ),
                    // Second flag read in same method (index 6..11)
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                        com.android.tools.smali.dexlib2.Opcode.SGET_OBJECT, 16, cursorFieldRef,
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc(
                        com.android.tools.smali.dexlib2.Opcode.INVOKE_INTERFACE_RANGE, 16, 1, getFlagRef,
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                        com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT_OBJECT, 16,
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                        com.android.tools.smali.dexlib2.Opcode.CHECK_CAST, 16, boolTypeRef,
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc(
                        com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL_RANGE, 16, 1, boolValRef,
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                        com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT, 16,
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                        com.android.tools.smali.dexlib2.Opcode.RETURN, 6,
                    ),
                ),
                emptyList(),
                emptyList(),
            ),
        )
        val widgetClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lnlz;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Ljava/lang/Object;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(multiReadMethod),
            ),
        )
        val mutableMethod = widgetClass.methods.single { it.name == "j" }
        val targets = RamblerMinimizeButtonTargets(
            alToolbarFieldDescriptor = "Lmsb;->n:Lomh;",
            cursorPositionFieldDescriptor = "Lmsb;->m:Lomh;",
            sites = listOf(
                RamblerToolbarFlagReadSite(
                    method = mutableMethod,
                    insertIndex = 6,
                    boolRegister = 6,
                    isCursorPositionFlag = false,
                ),
                RamblerToolbarFlagReadSite(
                    method = mutableMethod,
                    insertIndex = 12,
                    boolRegister = 16,
                    isCursorPositionFlag = true,
                ),
            ),
        )

        installRamblerMinimizeButtonHooks(targets)

        val insns = mutableMethod.implementation!!.instructions.toList()
        assertEquals(17, insns.size)
        val firstCall = (insns[6] as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction).reference
            as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertEquals("overrideRamblerAlToolbar", firstCall.name)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT, insns[7].opcode)

        val secondCall = (insns[14] as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction).reference
            as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertEquals("overrideRamblerToolbarAtCursor", secondCall.name)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT, insns[15].opcode)

        // Verify DexPool serialization succeeds (validates v16 invoke-static/range encoding too).
        val pool = com.android.tools.smali.dexlib2.writer.pool.DexPool(
            com.android.tools.smali.dexlib2.Opcodes.getDefault(),
        )
        pool.internClass(widgetClass)
        val store = com.android.tools.smali.dexlib2.writer.io.MemoryDataStore()
        pool.writeTo(store)
        val dex = com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile(
            com.android.tools.smali.dexlib2.Opcodes.getDefault(),
            com.android.tools.smali.dexlib2.dexbacked.DexBuffer(store.data),
        )
        assertEquals(1, dex.classes.size)
    }

    @Test
    fun collapsedWidgetThemeHookInsertsAfterSuperOnLayoutAndRoundTripsDex() {
        val superOnLayoutRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
            "Lcom/google/android/libraries/inputmethod/widgets/ShadowedSoftKeyboardView;",
            "onLayout",
            listOf("Z", "I", "I", "I", "I"),
            "V",
        )
        val onLayoutMethod = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            "Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;",
            "onLayout",
            listOf("Z", "I", "I", "I", "I").map {
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(it, emptySet(), null)
            },
            "V",
            com.android.tools.smali.dexlib2.AccessFlags.PROTECTED.value or
                com.android.tools.smali.dexlib2.AccessFlags.FINAL.value,
            emptySet(),
            emptySet(),
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                6,
                listOf(
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc(
                        com.android.tools.smali.dexlib2.Opcode.INVOKE_SUPER_RANGE,
                        0,
                        6,
                        superOnLayoutRef,
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                        com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                    ),
                ),
                emptyList(),
                emptyList(),
            ),
        )
        val widgetViewClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                "Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
                "Lcom/google/android/libraries/inputmethod/widgets/ShadowedSoftKeyboardView;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                listOf(onLayoutMethod),
            ),
        )
        val mutableOnLayout = widgetViewClass.methods.single { it.name == "onLayout" }
        val targets = CollapsedWidgetThemeTargets(
            widgetOnLayoutMethod = mutableOnLayout,
            insertIndex = 1,
            styledInflaterBgColorMethod = "a",
            styledInflaterFgColorMethod = "d",
        )

        installCollapsedWidgetThemeHook(targets)
        // Idempotent second call must not insert a duplicate hook.
        installCollapsedWidgetThemeHook(targets)

        val insns = mutableOnLayout.implementation!!.instructions.toList()
        assertEquals(3, insns.size)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_SUPER_RANGE, insns[0].opcode)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE, insns[1].opcode)
        val hookRef = (insns[1] as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction).reference
            as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertEquals(WIDGET_THEME_HELPER_TYPE, hookRef.definingClass)
        assertEquals("ensureCollapsedWidgetTheme", hookRef.name)
        assertEquals(com.android.tools.smali.dexlib2.Opcode.RETURN_VOID, insns[2].opcode)

        val pool = com.android.tools.smali.dexlib2.writer.pool.DexPool(
            com.android.tools.smali.dexlib2.Opcodes.getDefault(),
        )
        pool.internClass(widgetViewClass)
        val store = com.android.tools.smali.dexlib2.writer.io.MemoryDataStore()
        pool.writeTo(store)
        val dex = com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile(
            com.android.tools.smali.dexlib2.Opcodes.getDefault(),
            com.android.tools.smali.dexlib2.dexbacked.DexBuffer(store.data),
        )
        assertEquals(1, dex.classes.size)
    }

    @Test
    fun pauseResumeFeatureFlagWritesIntoDynamicConfigClinitAndRoundTripsDex() {
        val pub = com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value
        val stat = com.android.tools.smali.dexlib2.AccessFlags.STATIC.value
        val fin = com.android.tools.smali.dexlib2.AccessFlags.FINAL.value

        fun writeAndReadFeatureFlag(hooked: Boolean): Int {
            val configClass = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
                com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                    DYNAMIC_CONFIG_TYPE,
                    pub or fin,
                    "Ljava/lang/Object;",
                    emptyList(),
                    null,
                    emptySet(),
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.ImmutableField(
                            DYNAMIC_CONFIG_TYPE, "FEATURE_PAUSE_RESUME", "Z", pub or stat,
                            null, emptySet(), emptySet(),
                        ),
                    ),
                    emptyList(),
                ),
            )
            val state = RamblerPatchRunState().apply { pauseResumeHooked = hooked }
            rewriteDynamicConfigClinitOnClass(configClass, state)

            val clinitInsns = configClass.methods.single { it.name == "<clinit>" }.implementation!!.instructions.toList()
            val featureIdx = clinitInsns.indexOfFirst {
                it.opcode == com.android.tools.smali.dexlib2.Opcode.SPUT_BOOLEAN &&
                    ((it as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction).reference
                        as com.android.tools.smali.dexlib2.iface.reference.FieldReference).name == "FEATURE_PAUSE_RESUME"
            }
            assertTrue(featureIdx > 0)

            val pool = com.android.tools.smali.dexlib2.writer.pool.DexPool(
                com.android.tools.smali.dexlib2.Opcodes.getDefault(),
            )
            pool.internClass(configClass)
            val store = com.android.tools.smali.dexlib2.writer.io.MemoryDataStore()
            pool.writeTo(store)
            val dex = com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile(
                com.android.tools.smali.dexlib2.Opcodes.getDefault(),
                com.android.tools.smali.dexlib2.dexbacked.DexBuffer(store.data),
            )
            assertEquals(1, dex.classes.size)
            return (clinitInsns[featureIdx - 1] as com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction).narrowLiteral
        }

        assertEquals(1, writeAndReadFeatureFlag(true))
        assertEquals(0, writeAndReadFeatureFlag(false))
    }

    @Test
    fun resolveAccessoryModeTargetsResolvesModeClassMinimizeAndExpand() {
        val pub = com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value
        val priv = com.android.tools.smali.dexlib2.AccessFlags.PRIVATE.value
        val stat = com.android.tools.smali.dexlib2.AccessFlags.STATIC.value
        val fin = com.android.tools.smali.dexlib2.AccessFlags.FINAL.value
        val ctor = com.android.tools.smali.dexlib2.AccessFlags.CONSTRUCTOR.value

        val modeType = "Lmtq;"
        val enumType = "Lmsa;"
        val ramblerField = com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference(
            enumType, "d", enumType,
        )
        val startRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
            modeType, "l", listOf(enumType, "Z"), "V",
        )
        val endRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
            modeType, "E", listOf("[$enumType"), "V",
        )

        val enumClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            enumType,
            pub or fin,
            "Ljava/lang/Enum;",
            emptyList(),
            null,
            emptySet(),
            listOf(
                com.android.tools.smali.dexlib2.immutable.ImmutableField(
                    enumType, "d", enumType, pub or stat or fin, null, emptySet(), emptySet(),
                ),
            ),
            listOf(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    enumType, "<clinit>", emptyList(), "V", stat or ctor, emptySet(), emptySet(),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                        2,
                        listOf(
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                                com.android.tools.smali.dexlib2.Opcode.NEW_INSTANCE, 0,
                                com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference(enumType),
                            ),
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                                com.android.tools.smali.dexlib2.Opcode.CONST_STRING, 1,
                                com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference("RAMBLER"),
                            ),
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                                com.android.tools.smali.dexlib2.Opcode.SPUT_OBJECT, 0, ramblerField,
                            ),
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                                com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                            ),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )

        val modeClass = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            modeType,
            pub,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    modeType, "getDumpableTag", emptyList(), "Ljava/lang/String;", pub or fin,
                    emptySet(), emptySet(),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                        2,
                        listOf(
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                                com.android.tools.smali.dexlib2.Opcode.CONST_STRING, 0,
                                com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference("AccessoryInputModeNotification"),
                            ),
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                                com.android.tools.smali.dexlib2.Opcode.RETURN_OBJECT, 0,
                            ),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    modeType, "l",
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(enumType, emptySet(), null),
                        com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Z", emptySet(), null),
                    ),
                    "V", pub or stat, emptySet(), emptySet(),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                        3,
                        listOf(
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                                com.android.tools.smali.dexlib2.Opcode.CONST_STRING, 0,
                                com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference(
                                    "AccessoryInputModeNotification.notifyStartMode->NotificationCenter.notify",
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
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    modeType, "E",
                    listOf(
                        com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("[$enumType", emptySet(), null),
                    ),
                    "V", priv or stat, emptySet(), emptySet(),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                        2,
                        listOf(
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                                com.android.tools.smali.dexlib2.Opcode.CONST_STRING, 0,
                                com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference(
                                    "AccessoryInputModeNotification.notifyEndMode->NotificationCenter.notify",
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
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    modeType, "m", emptyList(), "V", pub or stat, emptySet(), emptySet(),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                        2,
                        listOf(
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                                com.android.tools.smali.dexlib2.Opcode.SGET_OBJECT, 0, ramblerField,
                            ),
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n(
                                com.android.tools.smali.dexlib2.Opcode.CONST_4, 1, 0,
                            ),
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                                com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC, 2, 0, 1, 0, 0, 0, startRef,
                            ),
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                                com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                            ),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                    modeType, "g", emptyList(), "V", pub or stat, emptySet(), emptySet(),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                        2,
                        listOf(
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                                com.android.tools.smali.dexlib2.Opcode.SGET_OBJECT, 0, ramblerField,
                            ),
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                                com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC, 1, 0, 0, 0, 0, 0, endRef,
                            ),
                            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
                                com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
                            ),
                        ),
                        emptyList(),
                        emptyList(),
                    ),
                ),
            ),
        )

        val resolved = RamblerDynamicResolver.resolveAccessoryModeTargetsFromModeClass(modeClass) { type ->
            if (type == enumType) enumClass else null
        }
        org.junit.Assert.assertNotNull(resolved)
        assertEquals("mtq", resolved!!.modeClassName)
        assertEquals("m", resolved.minimizeMethodName)
        assertEquals("g", resolved.expandMethodName)
    }

    @Test
    fun micIconHookFindsTheViewAndFlagsOfTheVoiceButton() {
        val provider = "Ltest/VoiceButton;"
        val view = "Landroid/view/View;"
        fun field(owner: String, name: String, type: String) =
            com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference(owner, name, type)
        fun store(owner: String, name: String, type: String, op: com.android.tools.smali.dexlib2.Opcode) =
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c(
                op, 3, 2, field(owner, name, type),
            )
        val done = com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x(
            com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
        )
        fun method(
            owner: String,
            name: String,
            parameter: String,
            instructions: List<com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction>,
        ) = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            owner, name,
            listOf(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                    parameter, emptySet(), null,
                ),
            ),
            "V", com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value, emptySet(), emptySet(),
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                4, instructions, emptyList(), emptyList(),
            ),
        )
        val iput = com.android.tools.smali.dexlib2.Opcode.IPUT
        val iputObject = com.android.tools.smali.dexlib2.Opcode.IPUT_OBJECT
        val label = com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
            com.android.tools.smali.dexlib2.Opcode.CONST_STRING, 0,
            com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference(
                "android.speech.SpeechRecognizer.VoiceDictationButton",
            ),
        )
        // The callback class is shared, so another button's view is stored after ours.
        val shown = method(
            "Ltest/Shown;", "a", view,
            listOf(
                store(provider, "l", view, iputObject),
                store(provider, "k", view, iputObject),
                label,
                store("Ltest/Other;", "f", view, iputObject),
                done,
            ),
        )
        assertEquals(1, RamblerDynamicResolver.findMicViewStore(shown))
        org.junit.Assert.assertNull(
            RamblerDynamicResolver.findMicViewStore(
                method("Ltest/Shown;", "a", view, listOf(label, done)),
            ),
        )

        fun providerWith(flag: Int) = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            provider, com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;", emptyList(), null, emptySet(), emptyList(),
            listOf(
                method(
                    provider, "c", "I",
                    listOf(
                        store(provider, "h", "I", iput),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22b(
                            com.android.tools.smali.dexlib2.Opcode.AND_INT_LIT8, 0, 3, flag,
                        ),
                        done,
                    ),
                ),
            ),
        )
        assertEquals("h", RamblerDynamicResolver.findMicFlagsField(providerWith(0x40)))
        org.junit.Assert.assertNull(RamblerDynamicResolver.findMicFlagsField(providerWith(0x20)))

        val mutableShown = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(shown)
        installMicIconHook(MicIconTargets(mutableShown, 2, 3, 2, "h"))
        val call = mutableShown.implementation!!.instructions.elementAt(2)
            as com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
        assertEquals(2, call.registerCount)
        assertEquals(3, call.registerC)
        assertEquals(2, call.registerD)
        val target = call.reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertEquals("onMicShown", target.name)
    }

    @Test
    fun voiceKeyboardHookAsksBeforeGboardListens() {
        val handler = "Ltest/Handler;"
        val ctx = "Landroid/content/Context;"
        fun field(name: String, type: String) =
            com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference(
                handler, name, type,
            )
        fun iget(target: Int, name: String, type: String) =
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c(
                com.android.tools.smali.dexlib2.Opcode.IGET_OBJECT, target, 0, field(name, type),
            )
        fun text(register: Int, value: String) =
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c(
                com.android.tools.smali.dexlib2.Opcode.CONST_STRING, register,
                com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference(value),
            )
        fun start(vararg after: com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction) =
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                handler, "g", emptyList(), "Z",
                com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value, emptySet(), emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    8,
                    listOf(
                        text(5, RamblerDynamicResolver.VOICE_START_LOG),
                        iget(5, "d", "Ltest/Utils;"),
                        iget(6, "f", "Landroid/view/inputmethod/EditorInfo;"),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                            com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL, 3, 5, 6, 4, 0, 0,
                            com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
                                "Ltest/Utils;", "s",
                                listOf("Landroid/view/inputmethod/EditorInfo;", "Ljava/lang/Object;"),
                                "Ltest/Params;",
                            ),
                        ),
                        com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                            com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT_OBJECT, 4,
                        ),
                    ) + after,
                    emptyList(), emptyList(),
                ),
            )
        val owner = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            handler, com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;", emptyList(), null, emptySet(),
            listOf(
                com.android.tools.smali.dexlib2.immutable.ImmutableField(
                    handler, "b", ctx,
                    com.android.tools.smali.dexlib2.AccessFlags.PROTECTED.value,
                    null, emptySet(), emptySet(),
                ),
            ),
            emptyList(),
        )
        val chooser = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            "Ltest/Factory;", "a",
            listOf(ctx, "Ltest/Params;").map {
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(it, emptySet(), null)
            },
            "Ltest/Type;",
            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value or
                com.android.tools.smali.dexlib2.AccessFlags.STATIC.value,
            emptySet(), emptySet(), null,
        )
        val done = com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
            com.android.tools.smali.dexlib2.Opcode.RETURN, 5,
        )

        // A register Gboard still reads afterwards must not be borrowed.
        val stillRead = start(iget(5, "e", "Ltest/X;"), done)
        org.junit.Assert.assertNull(
            RamblerDynamicResolver.findVoiceKeyboardSite(owner, stillRead, chooser),
        )

        val usable = start(iget(5, "e", "Ltest/X;"), text(6, "start"), done)
        val mutable = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(usable)
        val site = RamblerDynamicResolver.findVoiceKeyboardSite(owner, usable, chooser)
        org.junit.Assert.assertNotNull(site)
        val targets = site!!(mutable)
        assertEquals(5, targets.insertIndex)
        assertEquals("Ltest/Handler;->b:$ctx", targets.contextField)
        installVoiceKeyboardHook(targets)
        val calls = mutable.implementation!!.instructions.mapNotNull {
            ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)?.name
        }
        assertEquals(
            listOf("onVoiceStartRequested", "s", "a", "maybeReplaceVoiceKeyboard"), calls,
        )
        assertEquals(5 + 1 + 8 + 3, mutable.implementation!!.instructions.count())

        // The handler's register may already hold something else on another Gboard version.
        val handlerGone = start(text(5, "x"), text(6, "x"), done).let { method ->
            val code = method.implementation!!.instructions.toMutableList()
            code.add(3, iget(0, "c", "Ltest/X;"))
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                method.definingClass, method.name, method.parameters, method.returnType,
                method.accessFlags, emptySet(), emptySet(),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                    8, code, emptyList(), emptyList(),
                ),
            )
        }
        org.junit.Assert.assertNull(
            RamblerDynamicResolver.findVoiceKeyboardSite(owner, handlerGone, chooser),
        )

        // Code that can be jumped into would skip part of what the hook relies on.
        val jumpedInto = start(
            text(5, "x"), text(6, "x"),
            com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10t(
                com.android.tools.smali.dexlib2.Opcode.GOTO, -4,
            ),
        )
        org.junit.Assert.assertNull(
            RamblerDynamicResolver.findVoiceKeyboardSite(owner, jumpedInto, chooser),
        )
    }

    @Test
    fun voiceKeyboardLaunchIsSkippedAsIfItHadOpened() {
        fun launch(result: Int) = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            "Ltest/Launch;", "m", emptyList(), "Z",
            com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value, emptySet(), emptySet(),
            com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation(
                3,
                listOf(
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c(
                        com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC, 1, 0, 0, 0, 0, 0,
                        com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
                            "Ltest/Open;", "d", listOf("Landroid/content/Context;"), "Z",
                        ),
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                        com.android.tools.smali.dexlib2.Opcode.MOVE_RESULT, result,
                    ),
                    com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x(
                        com.android.tools.smali.dexlib2.Opcode.RETURN, result,
                    ),
                ),
                emptyList(), emptyList(),
            ),
        )
        org.junit.Assert.assertNull(
            RamblerDynamicResolver.voiceKeyboardLaunchRegister(launch(1), 0),
        )
        assertEquals(0, RamblerDynamicResolver.voiceKeyboardLaunchRegister(launch(0), 0))

        val mutable = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(launch(0))
        installVoiceKeyboardLaunchHook(VoiceKeyboardLaunch(mutable, 0, 0))
        val code = mutable.implementation!!.instructions.toList()
        assertEquals(8, code.size)
        val skip = code[4] as com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
        assertEquals("past the call and its answer", code[7], skip.target.location.instruction)
        val ask = code[2] as com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
        assertEquals("still opens it", code[5], ask.target.location.instruction)
    }

    @Test
    fun installImeLifecycleHooksUsesRangeInvokeAndHandlesOptionalFinish() {
        val pub = com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value
        val serviceType = "Ltest/FakeGoogleIms;"
        val startImpl = com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(20)
        startImpl.addInstruction(
            com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x(
                com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
            ),
        )
        val finishImpl = com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(2)
        finishImpl.addInstruction(
            com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x(
                com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
            ),
        )
        val onStart = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                serviceType,
                "onStartInputView",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        "Landroid/view/inputmethod/EditorInfo;", emptySet(), null,
                    ),
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        "Z", emptySet(), null,
                    ),
                ),
                "V",
                pub,
                emptySet(),
                emptySet(),
                startImpl,
            ),
        )
        val onFinish = app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(
            com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
                serviceType,
                "onFinishInputView",
                listOf(
                    com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(
                        "Z", emptySet(), null,
                    ),
                ),
                "V",
                pub,
                emptySet(),
                emptySet(),
                finishImpl,
            ),
        )
        val mutableService = app.morphe.patcher.util.proxy.mutableTypes.MutableClass(
            com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
                serviceType,
                pub,
                "Landroid/inputmethodservice/InputMethodService;",
                emptyList(),
                null,
                emptySet(),
                emptyList(),
                emptyList(),
            ),
        )
        installImeLifecycleHooks(ImeLifecycleTargets(mutableService, onStart, onFinish))

        val startFirst = onStart.implementation!!.instructions.first()
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE, startFirst.opcode)
        val startRef = (startFirst as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            .reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertEquals(POST_DICTATION_BYOK_TYPE, startRef.definingClass)
        assertEquals("onImeStartInputView", startRef.name)

        val finishFirst = onFinish.implementation!!.instructions.first()
        assertEquals(com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC, finishFirst.opcode)
        val finishRef = (finishFirst as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            .reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertEquals(POST_DICTATION_BYOK_TYPE, finishRef.definingClass)
        assertEquals("onImeFinishInputView", finishRef.name)
    }

    @Test
    fun resolveInputConnectionProviderBindingFindsPublicSetterViaUpdateString() {
        val pub = com.android.tools.smali.dexlib2.AccessFlags.PUBLIC.value
        val priv = com.android.tools.smali.dexlib2.AccessFlags.PRIVATE.value
        val serviceType = "Ltest/FakeGoogleIms;"
        val providerType = "Lpfs;"

        val updateRef = com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference(
            serviceType,
            "aJ",
            listOf(providerType, "Z", "Z"),
            "V",
        )
        val updateImpl = com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(4)
        updateImpl.addInstruction(
            com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c(
                com.android.tools.smali.dexlib2.Opcode.CONST_STRING,
                0,
                com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference(
                    "updateInputConnectionProvider(), reset=%s",
                ),
            ),
        )
        updateImpl.addInstruction(
            com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x(
                com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
            ),
        )
        val updateMethod = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            serviceType,
            "aJ",
            listOf(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(providerType, emptySet(), null),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Z", emptySet(), null),
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Z", emptySet(), null),
            ),
            "V",
            priv,
            emptySet(),
            emptySet(),
            updateImpl,
        )

        val setterImpl = com.android.tools.smali.dexlib2.builder.MutableMethodImplementation(4)
        setterImpl.addInstruction(
            com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n(
                com.android.tools.smali.dexlib2.Opcode.CONST_4,
                0,
                0,
            ),
        )
        setterImpl.addInstruction(
            com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c(
                com.android.tools.smali.dexlib2.Opcode.INVOKE_DIRECT,
                4,
                2,
                3,
                0,
                0,
                0,
                updateRef,
            ),
        )
        setterImpl.addInstruction(
            com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x(
                com.android.tools.smali.dexlib2.Opcode.RETURN_VOID,
            ),
        )
        val setterMethod = com.android.tools.smali.dexlib2.immutable.ImmutableMethod(
            serviceType,
            "dY",
            listOf(
                com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter(providerType, emptySet(), null),
            ),
            "V",
            pub,
            emptySet(),
            emptySet(),
            setterImpl,
        )

        val cls = com.android.tools.smali.dexlib2.immutable.ImmutableClassDef(
            serviceType,
            pub,
            "Landroid/inputmethodservice/InputMethodService;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(updateMethod, setterMethod),
        )

        assertEquals("pfs" to "dY", RamblerDynamicResolver.resolveInputConnectionProviderBinding(cls))
    }

    private fun parseXml(xml: String) = DocumentBuilderFactory.newInstance().apply {
        isNamespaceAware = true
    }.newDocumentBuilder().parse(InputSource(StringReader(xml)))
}
