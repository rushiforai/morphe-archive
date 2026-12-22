package app.template.patches.minimax

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.MINIMAX_COMPATIBILITY
import app.template.patches.shared.returnVoid
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.AnnotationVisibility
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotation
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotationElement
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue
import java.io.ByteArrayInputStream
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

class MiniMaxTargetsTest {
    @Test
    fun `settings screen hook covers early saved-state return and normal return`() {
        val method = ImmutableMethod(
            "Lcom/xproducer/yingshi/business/setting/impl/ui/SettingActivity;",
            "onCreate",
            listOf(ImmutableMethodParameter("Landroid/os/Bundle;", emptySet(), null)),
            "V",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                2,
                listOf(
                    BuilderInstruction10x(Opcode.NOP),
                    BuilderInstruction10x(Opcode.RETURN_VOID), // early return for restored state
                    BuilderInstruction10x(Opcode.NOP),
                    BuilderInstruction10x(Opcode.RETURN_VOID), // normal path return
                ),
                emptyList(),
                emptyList(),
            ),
        ).toMutable()

        method.injectMiniMaxSettingsScreenHook()

        val instructions = method.implementation!!.instructions.toList()
        val hookIndexes = instructions.withIndex().filter { (_, instruction) ->
            val reference = (instruction as? ReferenceInstruction)?.reference
            reference is MethodReference && reference.name == "decorateSettingsScreen"
        }.map { it.index }
        assertEquals(listOf(0), hookIndexes)
        assertEquals(Opcode.INVOKE_STATIC_RANGE, instructions[0].opcode)
        assertEquals(2, instructions.count { it.opcode == Opcode.RETURN_VOID })
        assertTrue(hookIndexes.single() < instructions.indexOfFirst { it.opcode == Opcode.RETURN_VOID })
    }

    @Test
    fun `settings row decoration keeps the ROW_TAG idempotency guard`() {
        val source = sourceFile(
            "extensions/extension/src/main/java/app/template/extension/phaseai/PhaseAiSettingsEntry.java",
        ).readText()
        assertTrue(source.contains("ROW_TAG"))
        assertTrue(source.contains("findViewWithTag(ROW_TAG)"))
        assertTrue(source.contains("wrapWithSettingsRow"))
    }

    @Test
    fun `compatibility targets both analyzed MiniMax builds`() {
        assertEquals("com.minimax.ai", MINIMAX_COMPATIBILITY.packageName)
        assertEquals(ApkFileType.APKM, MINIMAX_COMPATIBILITY.apkFileType)
        assertEquals(
            setOf("4.25.0", "4.26.1"),
            MINIMAX_COMPATIBILITY.targets.map { it.version }.toSet(),
        )
        val targets = MINIMAX_COMPATIBILITY.targets.associateBy { it.version }
        assertEquals(24, targets.getValue("4.25.0").minSdk)
        assertEquals(
            42500,
            targets.getValue("4.25.0").versionCodes.orEmpty()[SupportedAbi.ARM64_V8A],
        )
        assertEquals(24, targets.getValue("4.26.1").minSdk)
        assertEquals(
            42601,
            targets.getValue("4.26.1").versionCodes.orEmpty()[SupportedAbi.ARM64_V8A],
        )
    }

    @Test
    fun `remapped fingerprints are structural while fixed anchors stay exact`() {
        listOf(
            miniMaxBootGuard,
            sensorsInitialization,
            sensorsLoginStatus,
            sensorsOaid,
            sensorsNewDevice,
            meerkatEvent,
            sensorsEvent,
            webEventLog,
            requestFailureLog,
            responseLog,
            offlineBundleGate,
            modelPickerGate,
            mediaPickerGate,
            miniMaxSignatureVerifierStatic,
            miniMaxSignatureVerifierPackage,
            miniMaxSignatureVerifierName,
            miniMaxSignatureVerifierUid,
            miniMaxAvailability,
        ).forEach { assertNotNull(it.custom) }

        assertFingerprint(
            offlineUpdateSetting,
            "Lcom/xproducer/yingshi/business/setting/api/bean/AppSettingUltron;",
            "getSupportOfflineUpdate",
            "Z",
        )
        assertFingerprint(
            miniMaxSettingActivityOnCreate,
            "Lcom/xproducer/yingshi/business/setting/impl/ui/SettingActivity;",
            "onCreate",
            "V",
        )
        assertFingerprint(
            miniMaxHomeActivityOnCreate,
            "Lcom/xproducer/yingshi/business/home/impl/ui/HomeActivity;",
            "onCreate",
            "V",
        )
        assertFingerprint(
            miniMaxFrameworkCredentialGet,
            "LJ0/Y;",
            "onGetCredential",
            "V",
        )
        assertFingerprint(
            miniMaxPlayServicesCredentialGet,
            "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
            "onGetCredential",
            "V",
        )
    }

    @Test
    fun `boot guard structural matcher resolves old and new shapes and rejects a decoy`() {
        fun bootGuard(type: String, callback: String): ClassDef = classDef(
            type,
            methods = listOf(
                method(type, "b", "Ljava/io/File;"),
                method(type, "c", "Z"),
                method(type, "d", "Ljava/lang/String;"),
                method(type, "e", "V"),
                method(type, "f", "V", listOf(callback)),
            ),
            fields = listOf(
                field(type, "e", "Z", AccessFlags.STATIC.value),
            ),
        )
        for (classDef in listOf(bootGuard("LUa/c;", "LWa/a;"), bootGuard("Lcb/c;", "Leb/a;"))) {
            val target = classDef.methods.first { it.name == "e" }
            assertTrue(matchesMiniMaxBootGuard(target, classDef))
        }
        val decoy = classDef(
            "Ldecoy/c;",
            methods = listOf(method("Ldecoy/c;", "e", "V")),
        )
        assertFalse(matchesMiniMaxBootGuard(decoy.methods.single(), decoy))
    }

    @Test
    fun `sensors matchers resolve old and new owners including residual hooks`() {
        fun sensorsClass(type: String, newDeviceName: String): ClassDef = classDef(
            type,
            methods = listOf(
                method(type, "C", "V", listOf("Landroid/app/Application;")),
                method(type, "I", "V", listOf("I")),
                method(type, "G", "Lkotlin/Unit;", listOf("Ljava/lang/String;")),
                method(type, newDeviceName, "V", listOf("Z")),
            ),
            fields = listOf(stringConstantField(type, "e", MINIMAX_SENSORS_URL)),
        )

        for (classDef in listOf(
            sensorsClass("LUh/j0;", "g"),
            sensorsClass("Lgi/j0;", "h"),
        )) {
            val methods = classDef.methods.associateBy { it.name }
            assertTrue(matchesMiniMaxSensorsInitialization(methods.getValue("C"), classDef))
            assertTrue(matchesMiniMaxSensorsLoginStatus(methods.getValue("I"), classDef))
            assertTrue(matchesMiniMaxSensorsOaid(methods.getValue("G"), classDef))
            val newDevice = classDef.methods.single { it.returnType == "V" && it.hasParameters("Z") }
            assertTrue(matchesMiniMaxSensorsNewDevice(newDevice, classDef))
        }

        val decoy = classDef(
            "Ldecoy/j0;",
            methods = listOf(
                method("Ldecoy/j0;", "I", "V", listOf("I")),
                method("Ldecoy/j0;", "G", "Lkotlin/Unit;", listOf("Ljava/lang/String;")),
                method("Ldecoy/j0;", "h", "V", listOf("Z")),
            ),
        )
        for (method in decoy.methods) {
            assertFalse(matchesMiniMaxSensorsLoginStatus(method, decoy))
            assertFalse(matchesMiniMaxSensorsOaid(method, decoy))
            assertFalse(matchesMiniMaxSensorsNewDevice(method, decoy))
        }
    }

    @Test
    fun `residual sensors hooks are wired through the telemetry gate`() {
        val source = sourceFile(
            "patches/src/main/kotlin/app/template/patches/minimax/DisableTrackersPatch.kt",
        ).readText()
        assertTrue(source.contains("sensorsLoginStatus.method.guardWithTelemetry(unitField, hook = \"sensorsDisabled\")"))
        assertTrue(source.contains("sensorsOaid.method.guardWithTelemetry(unitField, returnUnit = true, hook = \"sensorsDisabled\")"))
        assertTrue(source.contains("sensorsNewDevice.method.guardWithTelemetry(unitField, hook = \"sensorsDisabled\")"))
        assertTrue(source.contains("webEventLog.method.guardWithTelemetry(unitField, hook = \"webTelemetryDisabled\")"))
        assertTrue(source.contains("requestFailureLog.method.guardWithTelemetry(unitField, hook = \"networkLoggingDisabled\")"))
    }

    @Test
    fun `meerkat and sensors event matchers resolve both versions and skip bridges`() {
        val meerkatType = "Lci/d;"
        val real = method(
            meerkatType, "e", "Lkotlin/Unit;",
            listOf("Landroid/app/Application;", meerkatType, "Ljava/lang/String;", "Z"),
        )
        val bridge = method(
            meerkatType, "b", "Lkotlin/Unit;",
            listOf("Landroid/app/Application;", meerkatType, "Ljava/lang/String;", "Z"),
            accessFlags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or
                AccessFlags.SYNTHETIC.value,
        )
        val clazz = classDef(
            meerkatType,
            methods = listOf(real, bridge),
            fields = listOf(
                stringConstantField(meerkatType, "b", "QaiwoHzGmobenrPehiEbUK"),
                stringConstantField(meerkatType, "c", "1994016611535298"),
            ),
        )
        assertTrue(matchesMiniMaxMeerkatEvent(real, clazz))
        assertFalse(matchesMiniMaxMeerkatEvent(bridge, clazz))

        val oldMeerkat = "LQh/d;"
        val oldReal = method(
            oldMeerkat, "f", "Lkotlin/Unit;",
            listOf("Landroid/app/Application;", oldMeerkat, "Ljava/lang/String;", "Z"),
        )
        val oldClazz = classDef(
            oldMeerkat,
            methods = listOf(oldReal),
            fields = listOf(
                stringConstantField(oldMeerkat, "b", "QaiwoHzGmobenrPehiEbUK"),
                stringConstantField(oldMeerkat, "c", "1994016611535298"),
            ),
        )
        assertTrue(matchesMiniMaxMeerkatEvent(oldReal, oldClazz))

        for (eventType in listOf("Lsg/e;", "LDg/e;")) {
            val eventMethod = method(
                eventType, "r", "V",
                instructions = listOf(
                    stringLiteral("Event-Sender"),
                    methodCall(
                        "Lcom/sensorsdata/analytics/android/sdk/SensorsDataAPI;",
                        "track",
                        "V",
                        listOf("Ljava/lang/String;", "Lorg/json/JSONObject;"),
                    ),
                ),
            )
            val eventClass = classDef(eventType, methods = listOf(eventMethod))
            assertTrue(matchesMiniMaxSensorsEvent(eventMethod, eventClass))
            val decoyMethod = method(eventType, "q", "V")
            assertFalse(
                matchesMiniMaxSensorsEvent(
                    decoyMethod,
                    classDef(eventType, methods = listOf(decoyMethod)),
                ),
            )
            // The TrackAppInstallEvent subclass logs the same string but sends via
            // trackAppInstall, not the base SensorsDataAPI.track call.
            val subclassMethod = method(
                eventType.replace("e", "y"), "r", "V",
                instructions = listOf(stringLiteral("Event-Sender")),
            )
            val subclass = classDef(
                eventType.replace("e", "y"), methods = listOf(subclassMethod),
            )
            assertFalse(matchesMiniMaxSensorsEvent(subclassMethod, subclass))
        }
    }

    @Test
    fun `web telemetry matcher resolves both parameter sets and rejects the bridge`() {
        for ((className, bridgeParam) in listOf(
            "LFf/w;" to "Lya/i;",
            "LQf/w;" to "LGa/i;",
        )) {
            val real = method(
                className, "h", "V", listOf(bridgeParam, "Lkotlin/jvm/functions/Function0;"),
            )
            val bridge = method(
                className, "c", "V", listOf(bridgeParam, "Ljava/lang/Object;"),
                accessFlags = AccessFlags.PUBLIC.value or AccessFlags.BRIDGE.value or
                    AccessFlags.SYNTHETIC.value,
            )
            val clazz = classDef(
                className,
                methods = listOf(
                    real,
                    bridge,
                    method(
                        className, "d", "Ljava/lang/String;",
                        instructions = listOf(stringLiteral("trackEvents")),
                    ),
                ),
            )
            assertTrue(matchesMiniMaxWebEventLog(real, clazz))
            assertFalse(matchesMiniMaxWebEventLog(bridge, clazz))
        }
    }

    @Test
    fun `okhttp log pair matchers resolve both versions without relying on method names`() {
        for (className in listOf("LKh/d;", "LWh/d;")) {
            val failure = method(
                className, "renamedFailure", "V",
                listOf("Lokhttp3/Request;", "Ljava/lang/Exception;"),
            )
            val response = method(
                className, "renamedResponse", "V", listOf("Lokhttp3/Response;"),
            )
            val clazz = classDef(className, methods = listOf(failure, response))
            assertTrue(matchesMiniMaxRequestFailureLog(failure, clazz))
            assertTrue(matchesMiniMaxResponseLog(response, clazz))

            val onlyFailure = classDef(className, methods = listOf(failure))
            assertFalse(matchesMiniMaxRequestFailureLog(failure, onlyFailure))
            val unrelated = method(className, "other", "V", listOf("Ljava/lang/String;"))
            assertFalse(matchesMiniMaxResponseLog(unrelated, onlyFailure))
        }
    }

    @Test
    fun `offline bundle gate matches the lookup call and rejects the reused Qb-a decoy`() {
        val getter = methodCall(
            "Lcom/xproducer/yingshi/business/setting/api/bean/AppSettingUltron;",
            "getForceUseAssetsBundleList",
            returnType = "Ljava/util/List;",
        )
        for (className in listOf("LQb/a;", "LYb/a;")) {
            val gate = method(
                className, "d", "Z", listOf("Ljava/lang/String;"), instructions = listOf(getter),
            )
            assertTrue(matchesMiniMaxOfflineBundleGate(gate, classDef(className, methods = listOf(gate))))
        }
        val decoyType = "LQb/a;"
        val decoyMethods = listOf(
            method(decoyType, "a", "I"),
            method(decoyType, "b", "V"),
            method(decoyType, "c", "V"),
            method(decoyType, "d", "Z", listOf("Ljava/lang/String;")),
        )
        val decoyClass = classDef(decoyType, methods = decoyMethods)
        for (method in decoyMethods) {
            assertFalse(matchesMiniMaxOfflineBundleGate(method, decoyClass))
        }
    }

    @Test
    fun `model and media picker matchers resolve both versions and reject wrong shapes`() {
        for (className in listOf("Llg/v;", "Lwg/v;")) {
            val gate = method(
                className, "n", "Z",
                instructions = listOf(
                    stringLiteral("upgrade"),
                    methodCall(
                        "Lkotlin/jvm/internal/Intrinsics;", "g", "Z",
                        listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
                    ),
                ),
            )
            val clazz = classDef(
                className,
                methods = listOf(gate),
                fields = listOf(
                    annotatedField(className, "a", "Ljava/lang/String;", "access_state"),
                ),
            )
            assertTrue(matchesMiniMaxModelPickerGate(gate, clazz))
        }
        val wrongModelClass = classDef(
            "Ldecoy/v;",
            methods = listOf(
                method(
                    "Ldecoy/v;", "n", "Z",
                    instructions = listOf(stringLiteral("upgrade")),
                ),
            ),
        )
        assertFalse(
            matchesMiniMaxModelPickerGate(wrongModelClass.methods.single(), wrongModelClass),
        )

        for (className in listOf("Llg/u;", "Lwg/u;")) {
            val gate = method(className, "F", "Z")
            val clazz = classDef(
                className,
                methods = listOf(gate),
                fields = listOf(
                    annotatedField(className, "c", "Z", "isMember"),
                ),
                interfaces = listOf("Landroid/os/Parcelable;"),
            )
            assertTrue(matchesMiniMaxMediaPickerGate(gate, clazz))
        }
        val nonParcelable = classDef(
            "Ldecoy/u;",
            methods = listOf(method("Ldecoy/u;", "F", "Z")),
            fields = listOf(annotatedField("Ldecoy/u;", "c", "Z", "isMember")),
        )
        assertFalse(
            matchesMiniMaxMediaPickerGate(nonParcelable.methods.single(), nonParcelable),
        )
    }

    @Test
    fun `google sign-in matchers select real verifier classes and reject LI5 decoys`() {
        for (className in listOf("LI5/p;", "LJ5/p;")) {
            val clazz = classDef(
                className,
                methods = listOf(
                    method(
                        className, "e", "V",
                        instructions = listOf(stringLiteral("GoogleSignatureVerifier")),
                    ),
                    method(className, "f", "Z", listOf("Landroid/content/pm/PackageInfo;", "Z")),
                    method(className, "b", "Z", listOf("Landroid/content/pm/PackageInfo;")),
                    method(className, "c", "Z", listOf("Ljava/lang/String;")),
                    method(className, "d", "Z", listOf("I")),
                ),
            )
            assertTrue(
                matchesGoogleSignatureVerifier(
                    clazz.methods.first { it.name == "f" },
                    clazz,
                    "Z",
                    listOf("Landroid/content/pm/PackageInfo;", "Z"),
                ),
            )
            assertTrue(
                matchesGoogleSignatureVerifier(
                    clazz.methods.first { it.name == "b" },
                    clazz,
                    "Z",
                    listOf("Landroid/content/pm/PackageInfo;"),
                ),
            )
            assertTrue(
                matchesGoogleSignatureVerifier(
                    clazz.methods.first { it.name == "c" },
                    clazz,
                    "Z",
                    listOf("Ljava/lang/String;"),
                ),
            )
            assertTrue(
                matchesGoogleSignatureVerifier(
                    clazz.methods.first { it.name == "d" },
                    clazz,
                    "Z",
                    listOf("I"),
                ),
            )
        }

        // 4.241's `LI5/p;` is Task.onComplete and must not be selected even with a
        // verifier-shaped method bolted onto a class lacking the verifier string.
        val taskDecoyType = "LI5/p;"
        val taskDecoy = classDef(
            taskDecoyType,
            methods = listOf(
                method(taskDecoyType, "onComplete", "V", listOf("Lcom/google/android/gms/tasks/Task;")),
                method(taskDecoyType, "f", "Z", listOf("Landroid/content/pm/PackageInfo;", "Z")),
            ),
        )
        assertFalse(
            matchesGoogleSignatureVerifier(
                taskDecoy.methods.first { it.name == "f" },
                taskDecoy,
                "Z",
                listOf("Landroid/content/pm/PackageInfo;", "Z"),
            ),
        )

        for (className in listOf("LI5/o;", "LJ5/o;")) {
            val clazz = classDef(
                className,
                methods = listOf(
                    method(
                        className, "log", "V",
                        instructions = listOf(stringLiteral("GooglePlayServicesUtil")),
                    ),
                    method(className, "m", "I", listOf("Landroid/content/Context;", "I")),
                ),
            )
            assertTrue(matchesGooglePlayServicesAvailability(clazz.methods.first { it.name == "m" }, clazz))
        }
        val runnableDecoyType = "LI5/o;"
        val runnableDecoy = classDef(
            runnableDecoyType,
            methods = listOf(
                method(runnableDecoyType, "execute", "V", listOf("Ljava/lang/Runnable;")),
                method(runnableDecoyType, "m", "I", listOf("Landroid/content/Context;", "I")),
            ),
        )
        assertFalse(
            matchesGooglePlayServicesAvailability(
                runnableDecoy.methods.first { it.name == "m" },
                runnableDecoy,
            ),
        )
    }

    @Test
    fun `facebook telemetry metadata is added idempotently without disabling auto init`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <application>
                    <meta-data android:name="com.facebook.sdk.ApplicationId" android:value="1994016611535298" />
                    <meta-data android:name="com.facebook.sdk.AutoInitEnabled" android:value="true" />
                    <activity android:name="com.facebook.FacebookActivity" />
                    <provider android:name="com.facebook.internal.FacebookInitProvider" />
                </application>
            </manifest>
        """.trimIndent()
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))

        applyMiniMaxTelemetry(document)
        applyMiniMaxTelemetry(document)

        val metadata = (0 until document.getElementsByTagName("meta-data").length)
            .map { document.getElementsByTagName("meta-data").item(it) as Element }
        assertEquals(
            listOf("false"),
            metadata.filter {
                it.getAttribute("android:name") == MINIMAX_FACEBOOK_AUTO_LOG_EVENTS
            }.map { it.getAttribute("android:value") },
        )
        assertEquals(
            listOf("false"),
            metadata.filter {
                it.getAttribute("android:name") == MINIMAX_FACEBOOK_ADVERTISER_ID_COLLECTION
            }.map { it.getAttribute("android:value") },
        )
        // AutoInitEnabled is preserved so Facebook login still initializes.
        assertEquals(
            "true",
            metadata.single {
                it.getAttribute("android:name") == "com.facebook.sdk.AutoInitEnabled"
            }.getAttribute("android:value"),
        )
        assertEquals(
            "1994016611535298",
            metadata.single {
                it.getAttribute("android:name") == "com.facebook.sdk.ApplicationId"
            }.getAttribute("android:value"),
        )
        assertEquals(1, document.getElementsByTagName("activity").length)
        assertEquals(1, document.getElementsByTagName("provider").length)
    }

    @Test
    fun `facebook metadata updates existing off-switches instead of duplicating them`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <application>
                    <meta-data android:name="com.facebook.sdk.AutoLogAppEventsEnabled" android:value="true" />
                    <meta-data android:name="com.facebook.sdk.AdvertiserIDCollectionEnabled" android:value="true" />
                </application>
            </manifest>
        """.trimIndent()
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))
        applyMiniMaxTelemetry(document)
        val metadata = (0 until document.getElementsByTagName("meta-data").length)
            .map { document.getElementsByTagName("meta-data").item(it) as Element }
        for (name in listOf(
            MINIMAX_FACEBOOK_AUTO_LOG_EVENTS,
            MINIMAX_FACEBOOK_ADVERTISER_ID_COLLECTION,
        )) {
            val matches = metadata.filter { it.getAttribute("android:name") == name }
            assertEquals(1, matches.size)
            assertEquals("false", matches.single().getAttribute("android:value"))
        }
        assertTrue(metadata.none { it.getAttribute("android:name") == "com.facebook.sdk.AutoInitEnabled" })
    }

    @Test
    fun `offline bundle and promotion anchors are covered`() {
        assertFingerprint(
            offlineUpdateSetting,
            "Lcom/xproducer/yingshi/business/setting/api/bean/AppSettingUltron;",
            "getSupportOfflineUpdate",
            "Z",
        )
        assertTrue(
            MINIMAX_TRACKER_COMPONENTS.contains(
                "com.sensorsdata.analytics.android.sdk.data.SensorsDataContentProvider",
            ),
        )
        val xml = "<androidx.constraintlayout.widget.ConstraintLayout xmlns:android=\"http://schemas.android.com/apk/res/android\" android:layout_height=\"wrap_content\" />"
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))
        applySubscriptionBanner(document)
        val root = document.documentElement as Element
        assertEquals("gone", root.getAttribute("android:visibility"))
        assertEquals("0dp", root.getAttribute("android:layout_height"))
    }

    @Test
    fun `boot guard is void and UI gates emit opposite booleans`() {
        val boot = ImmutableMethod(
            "Lcb/c;", "e", emptyList(), "V", AccessFlags.PUBLIC.value,
            emptySet(), emptySet(),
            ImmutableMethodImplementation(1, emptyList(), emptyList(), emptyList()),
        ).toMutable()
        boot.returnVoid()
        assertEquals(Opcode.RETURN_VOID, boot.implementation!!.instructions.single().opcode)

        val model = ImmutableMethod(
            "Lwg/v;", "n", emptyList(), "Z", AccessFlags.PUBLIC.value,
            emptySet(), emptySet(),
            ImmutableMethodImplementation(1, emptyList(), emptyList(), emptyList()),
        ).toMutable()
        val media = ImmutableMethod(
            "Lwg/u;", "F", emptyList(), "Z", AccessFlags.PUBLIC.value,
            emptySet(), emptySet(),
            ImmutableMethodImplementation(1, emptyList(), emptyList(), emptyList()),
        ).toMutable()
        applyMiniMaxModelUi(model, media)
        // Both gates now read the runtime toggle instead of hard-coded booleans.
        val modelRefs = model.implementation!!.instructions
            .filterIsInstance<ReferenceInstruction>()
            .map { it.reference }
            .filterIsInstance<MethodReference>()
        val mediaRefs = media.implementation!!.instructions
            .filterIsInstance<ReferenceInstruction>()
            .map { it.reference }
            .filterIsInstance<MethodReference>()
        val modelGate = modelRefs.single { it.name == "gatedModelsShown" }
        val mediaGate = mediaRefs.single { it.name == "gatedModelsShown" }
        assertEquals("Lapp/template/extension/phaseai/minimax/MiniMaxHooks;", modelGate.definingClass)
        assertEquals("Lapp/template/extension/phaseai/minimax/MiniMaxHooks;", mediaGate.definingClass)
        assertEquals(Opcode.RETURN, model.implementation!!.instructions.last().opcode)
        assertEquals(Opcode.RETURN, media.implementation!!.instructions.last().opcode)
    }

    private fun sourceFile(relative: String): File {
        var dir: File? = File(System.getProperty("user.dir")).absoluteFile
        while (dir != null) {
            val candidate = File(dir, relative)
            if (candidate.isFile) return candidate
            dir = dir.parentFile
        }
        return File(relative)
    }

    private fun assertFingerprint(
        fingerprint: Fingerprint,
        owner: String,
        name: String,
        returnType: String,
    ) {
        val description = fingerprint.toString()
        assertTrue(description.contains(owner))
        assertTrue(description.contains("name=$name"))
        assertTrue(description.contains(returnType))
    }

    private fun classDef(
        type: String,
        methods: List<Method> = emptyList(),
        fields: List<Field> = emptyList(),
        interfaces: List<String> = emptyList(),
    ): ClassDef = ImmutableClassDef(
        type,
        AccessFlags.PUBLIC.value,
        "Ljava/lang/Object;",
        interfaces,
        null,
        emptyList(),
        fields,
        methods,
    )

    private fun field(
        owner: String,
        name: String,
        type: String,
        accessFlags: Int,
    ): Field = ImmutableField(
        owner,
        name,
        type,
        AccessFlags.PUBLIC.value or accessFlags,
        null,
        emptySet(),
        emptySet(),
    )

    private fun stringConstantField(owner: String, name: String, value: String): Field =
        ImmutableField(
            owner,
            name,
            "Ljava/lang/String;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
            ImmutableStringEncodedValue(value),
            emptySet(),
            emptySet(),
        )

    private fun annotatedField(
        owner: String,
        name: String,
        type: String,
        serializedName: String,
    ): Field {
        val annotation = ImmutableAnnotation(
            AnnotationVisibility.SYSTEM,
            SERIALIZED_NAME_ANNOTATION,
            listOf(
                ImmutableAnnotationElement(
                    "value",
                    ImmutableStringEncodedValue(serializedName),
                ),
            ),
        )
        return ImmutableField(
            owner,
            name,
            type,
            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            null,
            setOf(annotation),
            emptySet(),
        )
    }

    private fun method(
        owner: String,
        name: String,
        returnType: String,
        parameters: List<String> = emptyList(),
        accessFlags: Int = AccessFlags.PUBLIC.value,
        instructions: List<Instruction> = emptyList(),
    ): Method = ImmutableMethod(
        owner,
        name,
        parameters.map { ImmutableMethodParameter(it, emptySet(), null) },
        returnType,
        accessFlags,
        emptySet(),
        emptySet(),
        ImmutableMethodImplementation(
            maxOf(2, parameters.size + 2),
            instructions,
            emptyList(),
            emptyList(),
        ),
    )

    private fun stringLiteral(value: String): Instruction =
        BuilderInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(value))

    private fun methodCall(
        owner: String,
        name: String,
        returnType: String = "V",
        parameters: List<String> = emptyList(),
    ): Instruction = ImmutableInstruction35c(
        Opcode.INVOKE_STATIC,
        0,
        0,
        0,
        0,
        0,
        0,
        ImmutableMethodReference(owner, name, parameters, returnType),
    )
}
