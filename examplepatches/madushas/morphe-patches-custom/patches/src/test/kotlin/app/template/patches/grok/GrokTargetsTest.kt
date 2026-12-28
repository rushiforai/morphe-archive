package app.template.patches.grok

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.SupportedAbi
import app.template.patches.shared.Constants.GROK_COMPATIBILITY
import app.template.patches.shared.gms.applyGmsCoreIdentityMetadata
import app.template.patches.shared.gms.detectMainActivitySuffix
import app.template.patches.shared.gms.instrumentGmsCoreActivity
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference

class GrokTargetsTest {
    @Test
    fun `app-open paywall anchor targets the campaign decision point on both releases`() {
        // The single point that either opens the campaign paywall or skips it.
        assertDualFingerprint(
            grokAppOpenPaywall,
            GrokMethodShape(
                "Lbh0/n0;", "u", "Ljava/lang/Object;",
                listOf("Z", "Lkotlin/text/k;", "Lqp0/c;"),
            ),
            GrokMethodShape(
                "Lci0/k;", "u", "Ljava/lang/Object;",
                listOf("Z", "Lkotlin/text/l;", "Lqq0/c;"),
            ),
        )
    }

    @Test
    fun `compatibility targets the analyzed Grok builds`() {
        assertEquals("ai.x.grok", GROK_COMPATIBILITY.packageName)
        assertEquals(ApkFileType.APKM, GROK_COMPATIBILITY.apkFileType)
        assertEquals(3, GROK_COMPATIBILITY.targets.size)
        val current = GROK_COMPATIBILITY.targets.single { it.version == "1.2.66-release.00" }
        assertEquals(29, current.minSdk)
        assertEquals(
            11266200,
            current.versionCodes.orEmpty()[SupportedAbi.ARM64_V8A],
        )
        val previous = GROK_COMPATIBILITY.targets.single { it.version == "1.2.60-release.01" }
        assertEquals(32, previous.minSdk)
        assertEquals(
            11260201,
            previous.versionCodes.orEmpty()[SupportedAbi.ARM64_V8A],
        )
        val newest = GROK_COMPATIBILITY.targets.single { it.version == "1.2.67-release.01" }
        assertEquals(29, newest.minSdk)
        assertEquals(
            11267201,
            newest.versionCodes.orEmpty()[SupportedAbi.ARM64_V8A],
        )
        assertTrue(GROK_COMPATIBILITY.supports("1.2.66-release.00", 11266200L))
        assertTrue(GROK_COMPATIBILITY.supports("1.2.60-release.01", 11260201L))
        assertTrue(GROK_COMPATIBILITY.supports("1.2.67-release.01", 11267201L))
    }

    @Test
    fun `analytics and session replay anchors cover old and new shapes`() {
        assertTrue(GROK_PAIRIP_EXTRA_NO_OPS.any { it.second == "handleTrialEnd" })
        assertDualFingerprint(
            grokAnalyticsEvent,
            GrokMethodShape.of(
                "Lm/d1;", "b", "V",
                "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/List;",
            ),
            GrokMethodShape.of(
                "Lo/c1;", "c", "V",
                "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/List;",
            ),
        )
        assertDualFingerprint(
            grokAnalyticsAsyncEvent,
            GrokMethodShape.of(
                "Lm/d1;", "l", "Ljava/lang/Object;",
                "Ljava/lang/String;", "Ljava/lang/String;", "Lop0/a;",
            ),
            GrokMethodShape.of(
                "Lo/c1;", "j", "Ljava/lang/Object;",
                "Ljava/lang/String;", "Ljava/lang/String;", "Loq0/a;",
            ),
        )
        assertDualFingerprint(
            mixpanelTrack,
            GrokMethodShape.of(
                "Lve0/v;", "m", "V",
                "Ljava/lang/String;", "Lorg/json/JSONObject;",
            ),
            GrokMethodShape.of(
                "Ljf0/x;", "m", "V",
                "Ljava/lang/String;", "Lorg/json/JSONObject;",
            ),
        )
        assertDualFingerprint(
            sessionReplayStart,
            GrokMethodShape.of("Lwe0/c;", "onStart", "V", "Landroidx/lifecycle/d0;"),
            GrokMethodShape.of("Lkf0/c;", "onStart", "V", "Landroidx/lifecycle/c0;"),
        )
        assertDualFingerprint(
            sessionReplayEvent,
            GrokMethodShape.of(
                "Lwe0/i;", "emit", "Ljava/lang/Object;",
                "Ljava/lang/Object;", "Lop0/a;",
            ),
            GrokMethodShape.of("Lkf0/g;", "e", "V", "D"),
        )
        assertTrue(GROK_TRACKER_COMPONENTS.contains("com.braze.push.BrazePushReceiver"))
        assertTrue(GROK_FIREBASE_TRACKING_REGISTRARS.any { it.contains("FirebasePerfRegistrar") })
    }

    @Test
    fun `all dual-version Grok anchors match both shapes and reject decoys`() {
        val anchors = listOf(
            Triple(
                grokAnalyticsUserProperties,
                GrokMethodShape.of("Lm/d1;", "c", "V", "Z"),
                GrokMethodShape.of("Lo/c1;", "f", "V", "Z"),
            ),
            Triple(
                grokAnalyticsTrackEvent,
                GrokMethodShape.of(
                    "Lm/d1;", "f", "V",
                    "Lm/h0;", "Ljava/util/Map;", "Ljava/lang/Double;",
                ),
                GrokMethodShape.of(
                    "Lo/c1;", "n", "V",
                    "Lo/i0;", "Ljava/util/Map;", "Ljava/lang/Double;",
                ),
            ),
            Triple(
                grokAnalyticsTrackEventWithName,
                GrokMethodShape.of(
                    "Lm/d1;", "g", "V",
                    "Ljava/lang/Double;", "Ljava/lang/String;", "Ljava/util/Map;",
                ),
                GrokMethodShape.of(
                    "Lo/c1;", "i", "V",
                    "Ljava/lang/Double;", "Ljava/lang/String;", "Ljava/util/Map;",
                ),
            ),
            Triple(
                grokAnalyticsTrack,
                GrokMethodShape.of("Lm/d1;", "i", "V", "Lm/h0;", "Ljava/util/Map;"),
                GrokMethodShape.of("Lo/c1;", "h", "V", "Lo/i0;", "Ljava/util/Map;"),
            ),
            Triple(
                grokAnalyticsTrackList,
                GrokMethodShape.of(
                    "Lm/d1;", "j", "V",
                    "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/List;",
                ),
                GrokMethodShape.of(
                    "Lo/c1;", "l", "V",
                    "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/List;",
                ),
            ),
            Triple(
                grokAnalyticsEnabled,
                GrokMethodShape.of("Lm/d1;", "m", "V", "Z"),
                GrokMethodShape.of("Lo/c1;", "m", "V", "Z"),
            ),
            Triple(
                grokAnalyticsFlush,
                GrokMethodShape.of("Lm/d1;", "e", "Ljava/lang/Object;", "Lop0/a;"),
                GrokMethodShape.of("Lo/c1;", "e", "Ljava/lang/Object;", "Loq0/a;"),
            ),
            Triple(
                grokAnalyticsIdentify,
                GrokMethodShape.of(
                    "Lm/d1;", "p", "Ljava/lang/Object;", "Lve0/v;", "Lop0/a;",
                ),
                GrokMethodShape.of(
                    "Lo/c1;", "p", "Ljava/lang/Object;", "Ljf0/x;", "Loq0/a;",
                ),
            ),
            Triple(
                grokAnalyticsRegister,
                GrokMethodShape.of("Lm/d1;", "r", "V", "Lve0/v;"),
                GrokMethodShape.of("Lo/c1;", "r", "V", "Ljf0/x;"),
            ),
            Triple(
                grokAnalyticsInit,
                GrokMethodShape.of(
                    "Lm/d1;", "w", "Ljava/lang/Object;",
                    "Lve0/v;", "Lz6/p;", "Lqp0/c;",
                ),
                GrokMethodShape.of(
                    "Lo/c1;", "w", "Ljava/lang/Object;",
                    "Ljf0/x;", "Le7/r;", "Lqq0/c;",
                ),
            ),
            Triple(
                grokAnalyticsEventDouble,
                GrokMethodShape.of(
                    "Lm/d1;", "x", "V",
                    "Ljava/lang/Double;", "Ljava/lang/String;", "Ljava/util/Map;",
                ),
                GrokMethodShape.of(
                    "Lo/c1;", "x", "V",
                    "Ljava/lang/Double;", "Ljava/lang/String;", "Ljava/util/Map;",
                ),
            ),
            Triple(
                grokAnalyticsEventVoice,
                GrokMethodShape.of(
                    "Lm/d1;", "y", "V",
                    "Lve0/v;", "Ljava/lang/String;", "Ljava/util/Map;", "Ljava/lang/Double;",
                ),
                GrokMethodShape.of(
                    "Lo/c1;", "y", "V",
                    "Ljf0/x;", "Ljava/lang/String;", "Ljava/util/Map;", "Ljava/lang/Double;",
                ),
            ),
            Triple(
                mixpanelTrackAutomatic,
                GrokMethodShape.of(
                    "Lve0/v;", "n", "V",
                    "Ljava/lang/String;", "Lorg/json/JSONObject;", "Z",
                ),
                GrokMethodShape.of(
                    "Ljf0/x;", "n", "V",
                    "Ljava/lang/String;", "Lorg/json/JSONObject;", "Z",
                ),
            ),
            Triple(
                mixpanelFlush,
                GrokMethodShape.of("Lve0/v;", "c", "V"),
                GrokMethodShape.of("Ljf0/x;", "c", "V"),
            ),
            Triple(
                mixpanelSuperProperties,
                GrokMethodShape.of("Lve0/v;", "i", "V", "Lorg/json/JSONObject;"),
                GrokMethodShape.of("Ljf0/x;", "i", "V", "Lorg/json/JSONObject;"),
            ),
            Triple(
                mixpanelSuperPropertiesUpdate,
                GrokMethodShape.of("Lve0/v;", "k", "V", "Lorg/json/JSONObject;"),
                GrokMethodShape.of("Ljf0/x;", "k", "V", "Lorg/json/JSONObject;"),
            ),
            Triple(
                castleEventQueue,
                GrokMethodShape.of("Lqf0/c;", "a", "V", "Lio/castle/events/Event;"),
                GrokMethodShape.of("Lfg0/c;", "l", "V", "Lio/castle/events/Event;"),
            ),
            Triple(
                grokGoogleSignInButton,
                GrokMethodShape.of("Lc0/t;", "k1", "V"),
                GrokMethodShape.of("Le0/y;", "o1", "V"),
            ),
            Triple(
                grokGoogleSignInStart,
                GrokMethodShape.of("Lc0/t;", "Y", "V", "Lvr/t;"),
                GrokMethodShape.of("Le0/y;", "l0", "V", "Lks/t;"),
            ),
            Triple(
                grokBooleanFlagReader,
                GrokMethodShape.of(
                    "Ln/k;", "b", "Z",
                    "Ljava/lang/String;", "Ljava/lang/String;", "Z",
                ),
                GrokMethodShape.of(
                    "Lp/k;", "b", "Z",
                    "Ljava/lang/String;", "Ljava/lang/String;", "Z",
                ),
            ),
            Triple(
                grokShortcutPublisher,
                GrokMethodShape.of(
                    "Lyq/c;", "n", "V",
                    "Landroid/content/Context;", "Ljava/util/List;",
                ),
                GrokMethodShape.of(
                    "Lnr/c;", "n", "V",
                    "Landroid/content/Context;", "Ljava/util/List;",
                ),
            ),
        )
        for ((fingerprint, oldShape, newShape) in anchors) {
            assertDualFingerprint(fingerprint, oldShape, newShape)
        }
        // Old owner names survive in 1.2.66 as unrelated decoy classes; require the exact method shape.
        assertFalse(matches(
            grokGoogleSignInButton,
            GrokMethodShape.of("Lc0/t;", "invokeSuspend", "Ljava/lang/Object;", "Ljava/lang/Object;"),
        ))
        assertFalse(matches(
            grokBooleanFlagReader,
            GrokMethodShape.of("Ln/k;", "toString", "Ljava/lang/String;"),
        ))
        assertFalse(matches(
            grokShortcutPublisher,
            GrokMethodShape.of("Lyq/c;", "a", "F", "F"),
        ))
    }

    @Test
    fun `feature overrides use one shared typed boolean reader`() {
        assertDualFingerprint(
            grokBooleanFlagReader,
            GrokMethodShape.of(
                "Ln/k;", "b", "Z",
                "Ljava/lang/String;", "Ljava/lang/String;", "Z",
            ),
            GrokMethodShape.of(
                "Lp/k;", "b", "Z",
                "Ljava/lang/String;", "Ljava/lang/String;", "Z",
            ),
        )
        assertEquals("ANDROID_SHOW_DEBUG_MENU", GROK_DEBUG_MENU_FLAG)
        assertEquals("IMAGINE_WATERMARK_ENABLED", GROK_WATERMARK_FLAG)
        assertEquals("ANDROID_IMAGINE_SUPERGROK_REQUIRED", GROK_PROMOTION_FLAG)
        assertEquals("app.morphe", GROK_GMS_VENDOR_GROUP)
    }

    @Test
    fun `selective flags return overrides and preserve the original reader`() {
        val method = ImmutableMethod(
            "Lp/k;",
            "b",
            listOf(
                ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null),
                ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null),
                ImmutableMethodParameter("Z", emptySet(), null),
            ),
            "Z",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                6,
                listOf(BuilderInstruction11x(Opcode.RETURN, 5)),
                emptyList(),
                emptyList(),
            ),
        ).toMutable()

        method.installGrokFlagDispatcher()

        val instructions = method.implementation!!.instructions.toList()
        val methods = instructions.mapNotNull { it as? ReferenceInstruction }
            .mapNotNull { it.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference }
        assertEquals(1, methods.count {
            it.definingClass == "Lapp/template/extension/phaseai/grok/GrokHooks;" &&
                it.name == "flagOverride"
        })
        assertEquals(1, methods.count {
            it.definingClass == "Ljava/lang/Boolean;" && it.name == "booleanValue"
        })
        assertTrue(instructions.none { it.opcode == Opcode.CONST_4 })
        assertEquals(2, instructions.count { it.opcode == Opcode.RETURN })
        assertEquals(5, (instructions.last() as OneRegisterInstruction).registerA)
    }

    @Test
    fun `async analytics guard returns Unit when disabled and preserves original body`() {
        val method = ImmutableMethod(
            "Lo/c1;",
            "j",
            listOf(
                ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null),
                ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null),
                ImmutableMethodParameter("Loq0/a;", emptySet(), null),
            ),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                4,
                listOf(
                    BuilderInstruction10x(Opcode.NOP),
                    BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
                ),
                emptyList(),
                emptyList(),
            ),
        ).toMutable()

        method.conditionalReturnUnit("sessionReplayDisabled", "Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;")

        val instructions = method.implementation!!.instructions.toList()
        assertEquals(2, instructions.count { it.opcode == Opcode.RETURN_OBJECT })
        assertEquals(1, instructions.count { it.opcode == Opcode.NOP })
        val unitField = instructions.mapNotNull { it as? ReferenceInstruction }
            .map { it.reference }
            .filterIsInstance<FieldReference>()
            .single()
        assertEquals("Lkotlin/Unit;", unitField.definingClass)
        assertEquals("INSTANCE", unitField.name)
        assertTrue(instructions.mapNotNull { it as? ReferenceInstruction }
            .mapNotNull { it.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference }
            .any { it.name == "sessionReplayDisabled" })
    }

    @Test
    fun `void analytics guard returns when disabled and preserves original body`() {
        val method = ImmutableMethod(
            "Lo/c1;",
            "c",
            listOf(
                ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null),
                ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null),
                ImmutableMethodParameter("Ljava/util/List;", emptySet(), null),
            ),
            "V",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                5,
                listOf(
                    BuilderInstruction10x(Opcode.NOP),
                    BuilderInstruction10x(Opcode.RETURN_VOID),
                ),
                emptyList(),
                emptyList(),
            ),
        ).toMutable()

        method.conditionalReturnVoid("telemetryDisabled")

        val instructions = method.implementation!!.instructions.toList()
        assertEquals(2, instructions.count { it.opcode == Opcode.RETURN_VOID })
        assertEquals(1, instructions.count { it.opcode == Opcode.NOP })
        assertTrue(instructions.mapNotNull { it as? ReferenceInstruction }
            .mapNotNull { it.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference }
            .any { it.name == "telemetryDisabled" })
    }

    @Test
    fun `telemetry guard never overwrites the instance register`() {
        val method = ImmutableMethod(
            "Lo/c1;",
            "n",
            listOf(
                ImmutableMethodParameter("Lo/i0;", emptySet(), null),
                ImmutableMethodParameter("Ljava/util/Map;", emptySet(), null),
                ImmutableMethodParameter("Ljava/lang/Double;", emptySet(), null),
            ),
            "V",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                4,
                listOf(
                    BuilderInstruction22c(
                        Opcode.IGET_OBJECT,
                        1,
                        0,
                        ImmutableFieldReference("Lo/c1;", "a", "Ljava/lang/Object;"),
                    ),
                    BuilderInstruction10x(Opcode.RETURN_VOID),
                ),
                emptyList(),
                emptyList(),
            ),
        ).toMutable()

        method.conditionalReturnVoid("telemetryDisabled")

        val moveResult = method.implementation!!.instructions
            .filterIsInstance<OneRegisterInstruction>()
            .first { it.opcode == Opcode.MOVE_RESULT }
        assertNotEquals(0, moveResult.registerA)
        assertTrue(method.implementation!!.instructions.any {
            it.opcode == Opcode.IGET_OBJECT
        })
    }

    @Test
    fun `Crashlytics component remains available with collection disabled`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <application>
                    <provider android:name="com.google.firebase.provider.FirebaseInitProvider">
                        <meta-data android:name="com.google.firebase.components:com.google.firebase.crashlytics.CrashlyticsRegistrar" android:value="com.google.firebase.components.ComponentRegistrar" />
                        <meta-data android:name="com.google.firebase.components:com.google.firebase.perf.FirebasePerfRegistrar" android:value="com.google.firebase.components.ComponentRegistrar" />
                    </provider>
                </application>
            </manifest>
        """.trimIndent()
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))

        applyGrokTelemetry(document)

        val metadata = document.getElementsByTagName("meta-data")
        val values = (0 until metadata.length).associate { index ->
            val element = metadata.item(index) as org.w3c.dom.Element
            element.getAttribute("android:name") to element.getAttribute("android:value")
        }
        assertTrue(values.keys.any { it.endsWith("crashlytics.CrashlyticsRegistrar") })
        assertTrue(values.keys.none { it.endsWith("perf.FirebasePerfRegistrar") })
        assertEquals("false", values["firebase_crashlytics_collection_enabled"])
    }

    @Test
    fun `AppsFlyer queries action is never treated as a manifest component`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <queries>
                    <intent>
                        <action android:name="com.appsflyer.referrer.INSTALL_PROVIDER" />
                        <action android:name="com.braze.push.BrazePushReceiver" />
                    </intent>
                </queries>
                <application>
                    <provider android:name="com.braze.push.BrazePushReceiver" android:enabled="true" />
                </application>
            </manifest>
        """.trimIndent()
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))

        applyGrokTelemetry(document)

        assertFalse(GROK_TRACKER_COMPONENTS.contains("com.appsflyer.referrer.INSTALL_PROVIDER"))
        val actions = document.getElementsByTagName("action")
        for (index in 0 until actions.length) {
            val action = actions.item(index) as org.w3c.dom.Element
            assertEquals("", action.getAttribute("android:enabled"))
        }
        val component = document.getElementsByTagName("provider").item(0) as org.w3c.dom.Element
        assertEquals("false", component.getAttribute("android:enabled"))
    }

    @Test
    fun `Google action uses native MicroG adapter`() {
        val method = ImmutableMethod(
            "Le0/y;", "l0", listOf(ImmutableMethodParameter("Lks/t;", emptySet(), null)), "V",
            AccessFlags.PUBLIC.value, emptySet(), emptySet(),
            ImmutableMethodImplementation(
                2, listOf(BuilderInstruction10x(Opcode.NOP), BuilderInstruction10x(Opcode.RETURN_VOID)),
                emptyList(), emptyList(),
            ),
        ).toMutable()

        method.instrumentGrokNativeSignIn()

        val instructions = method.implementation!!.instructions.toList()
        val first = instructions.first() as ReferenceInstruction
        val call = first.reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertEquals(Opcode.INVOKE_STATIC_RANGE, first.opcode)
        assertEquals("startNativeSignIn", call.name)
        assertEquals(listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
            call.parameterTypes.map { it.toString() })
        assertEquals(Opcode.RETURN_VOID, instructions[1].opcode)
    }

    @Test
    fun `Google provider button intercepts before server configuration`() {
        val method = ImmutableMethod(
            "Le0/y;", "o1", emptyList(),
            "V", AccessFlags.PUBLIC.value, emptySet(), emptySet(),
            ImmutableMethodImplementation(
                3, listOf(BuilderInstruction10x(Opcode.NOP), BuilderInstruction10x(Opcode.RETURN_VOID)),
                emptyList(), emptyList(),
            ),
        ).toMutable()

        method.instrumentGrokNativeSignInButton()

        val calls = method.implementation!!.instructions.mapNotNull { it as? ReferenceInstruction }
            .mapNotNull { it.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference }
        assertTrue(calls.any { it.name == "startNativeSignInFromButton" })
        assertTrue(method.implementation!!.instructions.any { it.opcode == Opcode.NOP })
        assertTrue(method.implementation!!.instructions.count { it.opcode == Opcode.RETURN_VOID } >= 2)
    }

    @Test
    fun `native sign-in activity is private and transient`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <application />
            </manifest>
        """.trimIndent()
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))

        applyGrokSignInManifest(document)

        val activity = document.getElementsByTagName("activity").item(0) as org.w3c.dom.Element
        assertEquals("app.template.extension.phaseai.grok.GrokGoogleSignInActivity",
            activity.getAttribute("android:name"))
        assertEquals("false", activity.getAttribute("android:exported"))
        assertEquals("true", activity.getAttribute("android:excludeFromRecents"))
        applyGrokSignInManifest(document)
        assertEquals(1, document.getElementsByTagName("activity").length)
    }

    @Test
    fun `manifest discovers the actual launcher activity`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="ai.x.grok">
                <application>
                    <activity-alias android:name="grok.launcher" android:targetActivity="ai.x.grok.main.GrokActivity">
                        <intent-filter>
                            <action android:name="android.intent.action.MAIN" />
                            <category android:name="android.intent.category.LAUNCHER" />
                        </intent-filter>
                    </activity-alias>
                </application>
            </manifest>
        """.trimIndent()
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))

        assertEquals("/GrokActivity;", detectMainActivitySuffix(document))
    }

    @Test
    fun `shared GmsCore activity hook includes account permissions`() {
        val method = ImmutableMethod(
            "LTest;", "onCreate", listOf(ImmutableMethodParameter("Landroid/os/Bundle;", emptySet(), null)),
            "V", AccessFlags.PUBLIC.value, emptySet(), emptySet(),
            ImmutableMethodImplementation(
                2, listOf(BuilderInstruction10x(Opcode.NOP), BuilderInstruction10x(Opcode.RETURN_VOID)),
                emptyList(), emptyList(),
            ),
        ).toMutable()

        method.instrumentGmsCoreActivity()

        val calls = method.implementation!!.instructions.mapNotNull { it as? ReferenceInstruction }
            .mapNotNull { it.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference }
        assertTrue(calls.any { it.name == "checkGmsCore" })
        assertTrue(calls.any {
            it.definingClass == "Lapp/template/extension/phaseai/PhaseAiMicrogPermissions;" &&
                it.name == "onCreate"
        })
        assertTrue(method.implementation!!.instructions.any { it.opcode == Opcode.NOP })
    }

    @Test
    fun `MicroG transformation writes final metadata names and values`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="ai.x.grok">
                <application />
            </manifest>
        """.trimIndent()
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))

        applyGmsCoreIdentityMetadata(
            document,
            originalPackageName = "ai.x.grok",
            spoofedPackageSignature = GROK_ORIGINAL_CERT_SHA1,
            gmsCoreVendor = GROK_GMS_VENDOR_GROUP,
        )

        val metadata = document.getElementsByTagName("meta-data")
        val values = (0 until metadata.length).associate { index ->
            val element = metadata.item(index) as org.w3c.dom.Element
            element.getAttribute("android:name") to element.getAttribute("android:value")
        }
        assertEquals("ai.x.grok", values["app.morphe.android.gms.SPOOFED_PACKAGE_NAME"])
        assertEquals(GROK_ORIGINAL_CERT_SHA1, values["app.morphe.android.gms.SPOOFED_PACKAGE_SIGNATURE"])
        assertEquals("app.morphe.android.gms", values["app.morphe.MICROG_PACKAGE_NAME"])

        val permissions = document.getElementsByTagName("uses-permission")
        val permissionNames = (0 until permissions.length).map { index ->
            (permissions.item(index) as org.w3c.dom.Element).getAttribute("android:name")
        }
        assertTrue("app.morphe.gms.EXTENDED_ACCESS" in permissionNames)
        assertTrue("com.google.android.providers.gsf.permission.READ_GSERVICES" in permissionNames)
        assertTrue("android.permission.GET_ACCOUNTS" in permissionNames)
        val queries = document.getElementsByTagName("queries")
        val queryPackages = (0 until queries.length).flatMap { index ->
            val query = queries.item(index) as org.w3c.dom.Element
            query.getElementsByTagName("package").let { packages ->
                (0 until packages.length).map { packageIndex ->
                    (packages.item(packageIndex) as org.w3c.dom.Element)
                        .getAttribute("android:name")
                }
            }
        }
        assertTrue("app.morphe.android.gms" in queryPackages)
    }

    @Test
    fun `full MicroG vendor form uses canonical metadata names`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="ai.x.grok">
                <application />
            </manifest>
        """.trimIndent()
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))

        applyGmsCoreIdentityMetadata(document, "ai.x.grok", GROK_ORIGINAL_CERT_SHA1,
            "app.morphe.android.gms")

        val metadata = document.getElementsByTagName("meta-data")
        val values = (0 until metadata.length).associate { index ->
            val element = metadata.item(index) as org.w3c.dom.Element
            element.getAttribute("android:name") to element.getAttribute("android:value")
        }
        assertEquals("ai.x.grok", values["app.morphe.android.gms.SPOOFED_PACKAGE_NAME"])
        assertEquals("app.morphe.android.gms", values["app.morphe.MICROG_PACKAGE_NAME"])
        assertTrue(values.keys.none { it.contains("android.gms.android.gms") })
        assertTrue(values.keys.none { it == "app.morphe.android.gms.MICROG_PACKAGE_NAME" })

        val legacyDoc = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))
        applyGmsCoreIdentityMetadata(legacyDoc, "ai.x.grok", GROK_ORIGINAL_CERT_SHA1,
            "app.revanced.android.gms")
        val legacyMeta = legacyDoc.getElementsByTagName("meta-data")
        val legacyValues = (0 until legacyMeta.length).associate { index ->
            val element = legacyMeta.item(index) as org.w3c.dom.Element
            element.getAttribute("android:name") to element.getAttribute("android:value")
        }
        assertEquals("ai.x.grok", legacyValues["app.revanced.android.gms.SPOOFED_PACKAGE_NAME"])
        assertEquals("app.revanced.android.gms", legacyValues["app.revanced.MICROG_PACKAGE_NAME"])
    }

    @Test
    fun `session replay gate handles old Object emit and new void start entry`() {
        val oldFlow = ImmutableMethod(
            "Lwe0/i;", "emit",
            listOf(
                ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null),
                ImmutableMethodParameter("Lop0/a;", emptySet(), null),
            ),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value, emptySet(), emptySet(),
            ImmutableMethodImplementation(
                3,
                listOf(BuilderInstruction10x(Opcode.NOP), BuilderInstruction11x(Opcode.RETURN_OBJECT, 0)),
                emptyList(), emptyList(),
            ),
        ).toMutable()
        oldFlow.guardSessionReplay("Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;")
        assertTrue(oldFlow.implementation!!.instructions.any { it.opcode == Opcode.RETURN_OBJECT })
        assertEquals(2, oldFlow.implementation!!.instructions.count { it.opcode == Opcode.RETURN_OBJECT })

        val newStart = ImmutableMethod(
            "Lkf0/g;", "e",
            listOf(ImmutableMethodParameter("D", emptySet(), null)),
            "V",
            AccessFlags.PUBLIC.value, emptySet(), emptySet(),
            ImmutableMethodImplementation(
                4,
                listOf(BuilderInstruction10x(Opcode.NOP), BuilderInstruction10x(Opcode.RETURN_VOID)),
                emptyList(), emptyList(),
            ),
        ).toMutable()
        newStart.guardSessionReplay("Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;")
        assertFalse(newStart.implementation!!.instructions.any { it.opcode == Opcode.RETURN_OBJECT })
        assertEquals(2, newStart.implementation!!.instructions.count { it.opcode == Opcode.RETURN_VOID })
        assertTrue(newStart.implementation!!.instructions.mapNotNull { it as? ReferenceInstruction }
            .mapNotNull { it.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference }
            .any { it.name == "sessionReplayDisabled" })
    }

    private fun assertDualFingerprint(
        fingerprint: Fingerprint,
        oldShape: GrokMethodShape,
        newShape: GrokMethodShape,
    ) {
        assertTrue("matches old shape $oldShape", matches(fingerprint, oldShape))
        assertTrue("matches new shape $newShape", matches(fingerprint, newShape))
        assertFalse("rejects decoy owner", matches(fingerprint, newShape.copy(owner = "Ldecoy/c;")))
        assertFalse(
            "rejects decoy name",
            matches(fingerprint, newShape.copy(name = newShape.name + "Decoy")),
        )
        assertFalse(
            "rejects decoy parameters",
            matches(fingerprint, newShape.copy(parameters = newShape.parameters + "Z")),
        )
    }

    private fun matches(fingerprint: Fingerprint, shape: GrokMethodShape): Boolean {
        val method = ImmutableMethod(
            shape.owner,
            shape.name,
            shape.parameters.map { ImmutableMethodParameter(it, emptySet(), null) },
            shape.returnType,
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(1, emptyList(), emptyList(), emptyList()),
        )
        val classDef = ImmutableClassDef(
            shape.owner,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptyList(),
            emptyList(),
            listOf(method),
        )
        val custom = fingerprint.custom
        if (custom != null) return custom.invoke(method, classDef)
        val description = fingerprint.toString()
        return description.contains(shape.owner) &&
            description.contains("name=${shape.name}") &&
            description.contains(shape.returnType)
    }
}
