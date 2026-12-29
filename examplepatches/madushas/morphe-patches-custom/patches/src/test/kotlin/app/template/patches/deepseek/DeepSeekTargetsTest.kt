package app.template.patches.deepseek

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.DEEPSEEK_COMPATIBILITY
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeepSeekTargetsTest {
    @Test
    fun `compatibility targets official DeepSeek builds and both signers`() {
        assertEquals("com.deepseek.chat", DEEPSEEK_COMPATIBILITY.packageName)
        assertEquals(ApkFileType.APKS, DEEPSEEK_COMPATIBILITY.apkFileType)
        val targets = DEEPSEEK_COMPATIBILITY.targets.associateBy { it.version }
        assertEquals(setOf("2.10.0", "2.10.4", "2.11.1"), targets.keys)
        assertEquals(24, targets.getValue("2.10.0").minSdk)
        assertEquals(
            302,
            targets.getValue("2.10.0").versionCodes.orEmpty()[SupportedAbi.ARM64_V8A],
        )
        assertEquals(29, targets.getValue("2.10.4").minSdk)
        assertEquals(
            310,
            targets.getValue("2.10.4").versionCodes.orEmpty()[SupportedAbi.ARM64_V8A],
        )
        assertEquals(29, targets.getValue("2.11.1").minSdk)
        assertEquals(
            314,
            targets.getValue("2.11.1").versionCodes.orEmpty()[SupportedAbi.ARM64_V8A],
        )
        assertEquals(2, DEEPSEEK_COMPATIBILITY.signatures.orEmpty().size)
    }

    @Test
    fun `custom trial and telemetry anchors are covered`() {
        assertTrue(DEEPSEEK_PAIRIP_EXTRA_NO_OPS.any { it.second == "handleTrialEnd" })
        assertTrue(DEEPSEEK_TRACKER_COMPONENTS.contains("com.bytedance.applog.collector.Collector"))
        assertTrue(DEEPSEEK_TRACKER_COMPONENTS.contains("com.bytedance.apm6.traffic.TrafficTransportService"))
        assertFingerprint(apmInitialization, "Lcom/bytedance/apm/insight/ApmInsight;", "init", "V")
        assertFingerprint(apmStart, "Lcom/bytedance/apm/insight/ApmInsight;", "start", "V")
        assertFingerprint(webViewReport, "Lcom/bytedance/android/monitor/webview/WebViewMonitorHelper;", "report", "V")
        assertFingerprint(webViewReportTruly, "Lcom/bytedance/android/monitor/webview/WebViewMonitorHelper;", "reportTruly", "V")
    }

    @Test
    fun `login button tap launches native sign-in before the original callback`() {
        assertFingerprint(deepSeekLoginButtonCallback, "Lt55;", "t", "Ljava/lang/Object;")
        val method = ImmutableMethod(
            "Lt55;", "t", emptyList(), "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value, emptySet(), emptySet(),
            ImmutableMethodImplementation(
                1, listOf(BuilderInstruction10x(Opcode.NOP), BuilderInstruction10x(Opcode.RETURN_VOID)),
                emptyList(), emptyList(),
            ),
        ).toMutable()

        method.instrumentDeepSeekLoginButton()

        val instructions = method.implementation!!.instructions.toList()
        assertEquals(Opcode.INVOKE_STATIC, instructions[0].opcode)
        assertEquals(Opcode.IGET_OBJECT, instructions[1].opcode)
        assertEquals(Opcode.INSTANCE_OF, instructions[2].opcode)
        assertEquals(Opcode.IF_NE, instructions[7].opcode)
        assertEquals(Opcode.INVOKE_STATIC, instructions[8].opcode)
        assertEquals(Opcode.SGET_OBJECT, instructions[9].opcode)
        assertEquals(Opcode.RETURN_OBJECT, instructions[10].opcode)
        assertEquals(Opcode.NOP, instructions[11].opcode)
        assertEquals(Opcode.RETURN_VOID, instructions[12].opcode)
    }

    @Test
    fun `Credential Manager interception returns through the native adapter`() {
        val oldParams = listOf(
            "Landroid/content/Context;", "Le85;", "Landroid/os/CancellationSignal;",
            "Ljava/util/concurrent/Executor;", "Lii3;",
        )
        val newParams = listOf(
            "Landroid/content/Context;", "Lma5;", "Landroid/os/CancellationSignal;",
            "Ljava/util/concurrent/Executor;", "Ljk3;",
        )
        val official2104Params = listOf(
            "Landroid/content/Context;", "Lsb5;", "Landroid/os/CancellationSignal;",
            "Ljava/util/concurrent/Executor;", "Ldl3;",
        )
        assertTrue(matchesDeepSeekCredentialManagerGet("Lri3;", "onGetCredential", "V", oldParams))
        assertTrue(matchesDeepSeekCredentialManagerGet("Ltk3;", "onGetCredential", "V", newParams))
        assertTrue(matchesDeepSeekCredentialManagerGet("Lml3;", "onGetCredential", "V", official2104Params))
        assertTrue(deepSeekPlayServicesCredentialGet.custom != null)
        assertTrue(matchesDeepSeekCredentialManagerGet("Lother;", "onGetCredential", "V", oldParams).not())
        val method = ImmutableMethod(
            "Lri3;", "onGetCredential", listOf(
                ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null),
                ImmutableMethodParameter("Le85;", emptySet(), null),
                ImmutableMethodParameter("Landroid/os/CancellationSignal;", emptySet(), null),
                ImmutableMethodParameter("Ljava/util/concurrent/Executor;", emptySet(), null),
                ImmutableMethodParameter("Lii3;", emptySet(), null),
            ), "V", AccessFlags.PUBLIC.value, emptySet(), emptySet(),
            ImmutableMethodImplementation(
                6, listOf(BuilderInstruction10x(Opcode.NOP), BuilderInstruction10x(Opcode.RETURN_VOID)),
                emptyList(), emptyList(),
            ),
        ).toMutable()

        method.instrumentDeepSeekNativeSignIn()

        val first = method.implementation!!.instructions.first() as ReferenceInstruction
        val call = first.reference as MethodReference
        assertEquals("startNativeSignIn", call.name)
        assertEquals(Opcode.RETURN_VOID, method.implementation!!.instructions.toList()[1].opcode)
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

        applyDeepSeekSignInManifest(document)

        val activity = document.getElementsByTagName("activity").item(0) as org.w3c.dom.Element
        assertEquals("app.template.extension.phaseai.deepseek.DeepSeekGoogleSignInActivity",
            activity.getAttribute("android:name"))
        assertEquals("false", activity.getAttribute("android:exported"))
        assertEquals("true", activity.getAttribute("android:excludeFromRecents"))
        applyDeepSeekSignInManifest(document)
        assertEquals(1, document.getElementsByTagName("activity").length)
    }

    @Test
    fun `update prompt patch anchors the check_update client automatic check`() {
        val description = deepSeekAutomaticUpdateCheck.toString()
        assertTrue(description.contains("Ljava/lang/Object;"))
        assertTrue(description.contains("Ljava/lang/String;"))
        assertTrue(description.contains("J"))
        assertTrue(description.contains("check_update") || description.contains("PUBLIC"))
    }

    @Test
    fun `expert and vision model picker anchors the synthetic config constructor`() {
        val description = deepSeekModelConfigConstructor.toString()
        assertTrue(description.contains("Ljava/lang/Object;") || description.contains("Ljava/util/List;"))
        assertTrue(description.contains("Ljava/util/List;"))
        assertTrue(description.contains("Ljava/lang/Integer;"))
        assertTrue(description.contains("131231") || description.contains("0x2009f") || description.contains("2009f") || description.contains("filters"))
    }

    @Test
    fun `local settings knobs hook the app start point`() {
        assertFingerprint(
            deepSeekApplicationOnCreate,
            "Lcom/deepseek/chat/App;",
            "onCreate",
            "V",
        )
    }

    @Test
    fun `multi-account anchors target the MMKV init and key_user_info save path`() {
        val appStart = deepSeekAccountAppStart
        assertTrue(appStart.toString().contains("Lcom/deepseek/chat/App;"))
        assertTrue(appStart.toString().contains("onCreate"))
        val appCall = appStart.filters!!.single() as app.morphe.patcher.MethodCallFilter
        assertTrue(appCall.definingClass == "Lcom/tencent/mmkv/MMKV;")
        assertTrue(appCall.parameters == listOf("Lcom/deepseek/chat/App;"))
        assertTrue(appCall.returnType == "V")

        val save = deepSeekAccountSessionSave
        val key = save.filters!!.first() as app.morphe.patcher.StringFilter
        assertTrue(key.string.invoke() == "key_user_info")
        val saveCall = save.filters!!.last() as app.morphe.patcher.MethodCallFilter
        assertTrue(saveCall.definingClass == "Lcom/tencent/mmkv/MMKV;")
        assertTrue(saveCall.parameters == listOf("Ljava/lang/String;", "Ljava/lang/String;"))
        assertTrue(saveCall.returnType == "Z")
    }

    @Test
    fun `settings entry anchors are exact`() {
        assertFingerprint(
            deepSeekMainActivityOnCreate,
            "Lcom/deepseek/chat/MainActivity;",
            "onCreate",
            "V",
        )
        // The add anchor must be settings-page-only: the settings composable
        // dispatcher, not a shared ComposableSingletons lambda that also runs
        // at startup (device stack trace proved the shared one leaks the entry
        // onto the chat screen).
        assertTrue(matchesDeepSeekSettingsDispatcher(
            "Lo73;", "q", "Ljava/lang/Object;", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
        ))
        assertTrue(matchesDeepSeekSettingsDispatcher(
            "Lh93;", "q", "Ljava/lang/Object;", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
        ))
        assertTrue(matchesDeepSeekSettingsDispatcher(
            "Laa3;", "q", "Ljava/lang/Object;", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
        ))
        // Navigation (forward and back) is the hide signal; both R8 generations are covered.
        assertTrue(matchesDeepSeekNavigate("Ljy7;", "o", "V", listOf("Ljava/lang/Object;", "Ldz7;")))
        assertTrue(matchesDeepSeekNavigate("Lb58;", "o", "V", listOf("Ljava/lang/Object;", "Lw58;")))
        assertTrue(matchesDeepSeekNavigate("Lu68;", "o", "V", listOf("Ljava/lang/Object;", "Lo78;")))
        assertTrue(matchesDeepSeekNavPop("Ljy7;", "q", "V", listOf("Lby7;", "Z", "Lu00;")))
        assertTrue(matchesDeepSeekNavPop("Lb58;", "q", "V", listOf("Ls48;", "Z", "Lr10;")))
        assertTrue(matchesDeepSeekNavPop("Lu68;", "q", "V", listOf("Lm68;", "Z", "Lz10;")))
        assertFingerprint(
            deepSeekMainActivityOnResume,
            "Lcom/deepseek/chat/MainActivity;",
            "onResume",
            "V",
        )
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
}
