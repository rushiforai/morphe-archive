package app.template.patches.pixelstudio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.SupportedAbi
import app.template.patches.shared.Constants.PIXEL_STUDIO_COMPATIBILITY
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

class PixelTargetsTest {
    @Test
    fun `compatibility targets the analyzed Pixel Studio build`() {
        assertEquals("com.google.android.apps.pixel.creativeassistant", PIXEL_STUDIO_COMPATIBILITY.packageName)
        assertEquals(ApkFileType.APKM, PIXEL_STUDIO_COMPATIBILITY.apkFileType)
        assertEquals("2.3.001.1014772875.01-release", PIXEL_STUDIO_COMPATIBILITY.targets.single().version)
        assertEquals(34, PIXEL_STUDIO_COMPATIBILITY.targets.single().minSdk)
        assertEquals(
            192741,
            PIXEL_STUDIO_COMPATIBILITY.targets.single().versionCodes.orEmpty()[SupportedAbi.ARM64_V8A],
        )
    }

    @Test
    fun `patch descriptions disclose the sunset content and server limits`() {
        val compatibility = pixelStudioEnableOnNonPixelDevicesPatch.description.orEmpty()
        assertTrue(compatibility.contains("sunset"))
        assertTrue(compatibility.contains("Open Gemini"))
        assertTrue(compatibility.contains("non-attested"))
        val signIn = pixelStudioGoogleSignInPatch.description.orEmpty()
        assertTrue(signIn.contains("account provider"))
        assertTrue(signIn.contains("server-side"))
    }

    @Test
    fun `launch and Primes anchors have exact descriptors`() {
        assertFingerprint(pixelExperienceGate, "Lhfp;", "c", "Z")
        assertFingerprint(
            clearcutUpload,
            "Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;",
            "a",
            "Lqnn;",
        )
        assertFingerprint(completedFutureFactory, "Lkig;", "bP", "Lqnn;")
        assertFingerprint(directClearcutLog, "Lqtm;", "b", "V")
    }

    @Test
    fun `Google Sign-In package verifier returns its second parameter from p1`() {
        val method = ImmutableMethod(
            "Lkcd;",
            "c",
            listOf(
                ImmutableMethodParameter("Landroid/content/pm/PackageInfo;", emptySet(), null),
                ImmutableMethodParameter("Z", emptySet(), null),
            ),
            "Z",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                12,
                listOf(
                    BuilderInstruction10x(Opcode.NOP),
                    BuilderInstruction11x(Opcode.RETURN, 11),
                ),
                null,
                null,
            ),
        ).toMutable()

        method.returnSecond()

        val first = method.implementation!!.instructions.first() as OneRegisterInstruction
        assertEquals(Opcode.RETURN, (first as com.android.tools.smali.dexlib2.iface.instruction.Instruction).opcode)
        // Static method with 2 parameters and 12 registers: p0=v10, p1=v11.
        assertEquals(11, first.registerA)
    }

    @Test
    fun `GoogleAuth request hooks return the extension task through the app Task type`() {
        val method = ImmutableMethod(
            "Ljyh;",
            "b",
            listOf(ImmutableMethodParameter("Ljxo;", emptySet(), null)),
            "Lktd;",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                3,
                listOf(
                    BuilderInstruction10x(Opcode.NOP),
                    BuilderInstruction11x(Opcode.RETURN_OBJECT, 1),
                ),
                null,
                null,
            ),
        ).toMutable()

        method.routeToPixelStudioGoogleAuth("googleAuthAccounts")

        val instructions = method.implementation!!.instructions.toList()
        val call = instructions.first() as ReferenceInstruction
        val reference = call.reference as MethodReference
        assertEquals("Lapp/template/extension/phaseai/pixelstudio/PixelStudioHooks;", reference.definingClass)
        assertEquals("googleAuthAccounts", reference.name)
        assertEquals("Ljava/lang/Object;,Ljava/lang/Object;", reference.parameterTypes.joinToString(","))
        assertEquals("Ljava/lang/Object;", reference.returnType)
        assertTrue(instructions.any { it.opcode == Opcode.CHECK_CAST })
        assertEquals(Opcode.RETURN_OBJECT, instructions.last().opcode)
    }

    @Test
    fun `GoogleAuth fingerprints target the three bundled AANG request methods`() {
        assertFingerprint(pixelStudioGoogleAuthAccounts, "Ljyh;", "b", "Lktd;")
        assertFingerprint(pixelStudioGoogleAuthCapabilities, "Ljyh;", "d", "Lktd;")
        assertFingerprint(pixelStudioGoogleAuthAccountRestriction, "Ljyh;", "a", "Lktd;")
    }

    @Test
    fun `manifest compatibility touches only Pixel 2024 and Lifeboat`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <uses-permission android:name="android.permission.INTERNET" />
                <uses-feature android:name="com.google.android.feature.PIXEL_2024_EXPERIENCE" android:required="true" />
                <uses-feature android:name="com.google.android.feature.PIXEL_2026_EXPERIENCE" android:required="true" />
                <application>
                    <receiver android:name="com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver" />
                </application>
            </manifest>
        """.trimIndent()
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))

        applyPixelCompatibility(document)
        applyPixelTelemetry(document)

        val features = document.getElementsByTagName("uses-feature")
        val pixel2024 = (0 until features.length)
            .map { features.item(it) as Element }
            .single { it.getAttribute("android:name").contains("PIXEL_2024") }
        assertEquals("false", pixel2024.getAttribute("android:required"))
        val pixel2026 = (0 until features.length)
            .map { features.item(it) as Element }
            .single { it.getAttribute("android:name").contains("PIXEL_2026") }
        assertEquals("true", pixel2026.getAttribute("android:required"))
        assertEquals(
            "false",
            (document.getElementsByTagName("receiver").item(0) as Element)
                .getAttribute("android:enabled"),
        )
        assertEquals(1, document.getElementsByTagName("uses-permission").length)
    }

    @Test
    fun `Clearcut body invokes the resolved qnn factory and returns it`() {
        val clearcut = ImmutableMethod(
            "Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;",
            "a",
            listOf(
                ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null),
                ImmutableMethodParameter("Lndi;", emptySet(), null),
            ),
            "Lqnn;",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                21,
                listOf(
                    BuilderInstruction10x(Opcode.NOP),
                    BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
                ),
                null,
                null,
            ),
        ).toMutable()
        val factory = ImmutableMethod(
            "Lkig;",
            "bP",
            listOf(ImmutableMethodParameter("Ljava/lang/Iterable;", emptySet(), null)),
            "Lqnn;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(1, emptyList(), emptyList(), emptyList()),
        )

        clearcut.returnCompletedFuture(factory)

        val instructions = clearcut.implementation!!.instructions.toList()
        // A non-empty body with register info makes liveness prove free scratch registers, so
        // the helper must emit the runtime gate (not a static ungated fallback).
        val gateIndex = instructions.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference.let { reference ->
                reference is MethodReference && reference.name == "telemetryDisabled"
            }
        }
        assertTrue(gateIndex >= 0)
        val gate = (instructions[gateIndex] as ReferenceInstruction).reference as MethodReference
        assertEquals("Lapp/template/extension/phaseai/pixelstudio/PixelStudioHooks;", gate.definingClass)
        assertTrue(instructions.any { it.opcode == Opcode.IF_EQZ })
        val factoryCall = instructions.mapNotNull { it as? ReferenceInstruction }
            .map { it.reference }
            .filterIsInstance<MethodReference>()
            .single { it.name == "bP" }
        assertEquals("Lkig;", factoryCall.definingClass)
        assertEquals("Lqnn;", factoryCall.returnType)
        assertEquals(Opcode.RETURN_OBJECT, instructions[factoryCall.let { call ->
            instructions.indexOfFirst { ins -> (ins as? ReferenceInstruction)?.reference == call }
        } + 2].opcode)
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
