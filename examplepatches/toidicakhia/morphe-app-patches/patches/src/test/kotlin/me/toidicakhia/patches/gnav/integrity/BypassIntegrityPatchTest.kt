package me.toidicakhia.patches.gnav.integrity

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.HiddenApiRestriction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Annotation
import com.android.tools.smali.dexlib2.iface.ExceptionHandler
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.MethodParameter
import com.android.tools.smali.dexlib2.iface.TryBlock
import com.android.tools.smali.dexlib2.iface.debug.DebugItem
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import java.io.ByteArrayInputStream
import java.security.MessageDigest
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.util.Base64
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import me.toidicakhia.patches.gnav.*
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY
import org.junit.jupiter.api.Test

class BypassIntegrityPatchTest {
    @Test
    fun `patch metadata registers expected name, default on, and compatibility`() {
        assertEquals("Disable signature & license verification", gnavBypassIntegrityPatch.name)
        assertTrue(gnavBypassIntegrityPatch.default)
        assertTrue(gnavBypassIntegrityPatch.compatibility?.contains(GNAV_COMPATIBILITY) == true)
        assertTrue(gnavBypassPairIpPatch in gnavBypassIntegrityPatch.dependencies)
        val targets = GNAV_COMPATIBILITY.targets
        assertEquals(listOf("3.2"), targets.map { it.version })
        assertEquals(2227, targets.single().versionCodes?.values?.distinct()?.singleOrNull())
        assertEquals(32, targets.single().minSdk)
        val xiaomiDirectBle = assertNotNull(gnavBypassIntegrityPatch.options["xiaomiDirectBle"])
        assertEquals(true, xiaomiDirectBle.default)
    }

    @Test
    fun `embedded release certificate Base64 decodes to exact X509 cert matching SHA-256 and SHA-1`() {
        val derBytes = Base64.getDecoder().decode(GNAV_RELEASE_CERT_DER_BASE64)
        assertEquals(1359, derBytes.size)

        val cert = CertificateFactory.getInstance("X.509")
            .generateCertificate(ByteArrayInputStream(derBytes)) as X509Certificate
        assertTrue(cert.subjectX500Principal.name.contains("G Navigation Upload"))

        val sha256 = MessageDigest.getInstance("SHA-256").digest(derBytes)
        val sha256Hex = sha256.joinToString("") { "%02x".format(it) }
        assertEquals(GNAV_SIGNATURE_SHA256, sha256Hex)

        val sha1 = MessageDigest.getInstance("SHA-1").digest(derBytes)
        val sha1Hex = sha1.joinToString("") { "%02x".format(it) }
        assertEquals(GNAV_ORIGINAL_CERT_SHA1, sha1Hex)

        val decodedSha1 = Base64.getDecoder().decode(GNAV_SIGNATURE_SHA1_BASE64)
        assertContentEquals(sha1, decodedSha1)
    }

    @Test
    fun `xiaomi watch cert fingerprints configure expected strings and custom predicates`() {
        val clinitMethod = ImmutableMethod(
            "Lx/CertUtil;",
            "<clinit>",
            emptyList<MethodParameter>(),
            "V",
            AccessFlags.STATIC.value or AccessFlags.CONSTRUCTOR.value,
            emptySet<Annotation>(),
            emptySet<HiddenApiRestriction>(),
            ImmutableMethodImplementation(
                2,
                listOf(
                    ImmutableInstruction21c(
                        Opcode.CONST_STRING,
                        0,
                        ImmutableStringReference("RPK Sig Block 42"),
                    ),
                    ImmutableInstruction10x(Opcode.RETURN_VOID),
                ),
                emptyList<TryBlock<ExceptionHandler>>(),
                emptyList<DebugItem>(),
            ),
        )
        val targetMethod = ImmutableMethod(
            "Lx/CertUtil;",
            "a",
            listOf(ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null)),
            "[B",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            emptySet<Annotation>(),
            emptySet<HiddenApiRestriction>(),
            ImmutableMethodImplementation(
                4,
                listOf(
                    ImmutableInstruction35c(
                        Opcode.INVOKE_VIRTUAL,
                        3,
                        1,
                        3,
                        2,
                        0,
                        0,
                        ImmutableMethodReference(
                            "Landroid/content/pm/PackageManager;",
                            "getPackageInfo",
                            listOf("Ljava/lang/String;", "I"),
                            "Landroid/content/pm/PackageInfo;",
                        ),
                    ),
                    ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                    ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                ),
                emptyList<TryBlock<ExceptionHandler>>(),
                emptyList<DebugItem>(),
            ),
        )
        val fakeClassDef = ImmutableClassDef("Lx/CertUtil;", AccessFlags.PUBLIC.value or AccessFlags.ABSTRACT.value,
            "Ljava/lang/Object;", emptyList(), null, emptySet(), emptySet(), listOf(clinitMethod, targetMethod))

        assertTrue(PhoneSigningCertDerFingerprint.custom?.invoke(targetMethod, fakeClassDef) == true)

        assertTrue(
            XiaomiOfflinePresenceCertFingerprint.strings?.containsAll(
                listOf("XIAOMI_PHONE_CERTIFICATE_MISSING_OR_AMBIGUOUS", "SHA-1", "Phone app offline: "),
            ) == true,
        )
        assertTrue(
            XiaomiHandshakeCertFingerprint.strings?.containsAll(
                listOf("XIAOMI_PHONE_CERTIFICATE_MISSING_OR_AMBIGUOUS", "SHA-1"),
            ) == true,
        )

        val offlineMethod = ImmutableMethod("Lx/WatchComms;", "i",
            listOf(ImmutableMethodParameter("Lx/Cont;", emptySet(), null)), "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, emptySet<Annotation>(),
            emptySet<HiddenApiRestriction>(), null)
        val handshakeMethod = ImmutableMethod(
            "Lx/WatchComms;",
            "y",
            listOf(
                ImmutableMethodParameter("Z", emptySet(), null),
                ImmutableMethodParameter("Lx/Cont;", emptySet(), null),
            ),
            "Ljava/lang/Object;",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            emptySet<Annotation>(),
            emptySet<HiddenApiRestriction>(),
            null,
        )
        assertTrue(XiaomiOfflinePresenceCertFingerprint.custom?.invoke(offlineMethod, fakeClassDef) == true)
        assertTrue(XiaomiHandshakeCertFingerprint.custom?.invoke(handshakeMethod, fakeClassDef) == true)
    }

    @Test
    fun `patchReleaseCertDer prepends Base64 decode of release DER cert`() {
        val method = MutableMethod(
            ImmutableMethod(
                "Lx/CertUtil;",
                "a",
                listOf(ImmutableMethodParameter("Landroid/content/Context;", emptySet(), null)),
                "[B",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet<Annotation>(),
                emptySet<HiddenApiRestriction>(),
                ImmutableMethodImplementation(
                    4,
                    listOf(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)),
                    emptyList<TryBlock<ExceptionHandler>>(),
                    emptyList<DebugItem>(),
                ),
            ),
        )

        assertTrue(patchReleaseCertDer(method))

        val insns = method.implementation!!.instructions
        assertEquals(Opcode.CONST_STRING, insns[0].opcode)
        assertEquals(GNAV_RELEASE_CERT_DER_BASE64,
            ((insns[0] as ReferenceInstruction).reference as StringReference).string)
        assertEquals(Opcode.CONST_4, insns[1].opcode)
        assertEquals(Opcode.INVOKE_STATIC, insns[2].opcode)
        val decodeRef = (insns[2] as ReferenceInstruction).reference as MethodReference
        assertEquals("Landroid/util/Base64;", decodeRef.definingClass)
        assertEquals("decode", decodeRef.name)
        assertEquals(Opcode.MOVE_RESULT_OBJECT, insns[3].opcode)
        assertEquals(0, (insns[3] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.RETURN_OBJECT, insns[4].opcode)
        assertEquals(0, (insns[4] as OneRegisterInstruction).registerA)
    }

    @Test
    fun `patchInlineXiaomiCertSha1 replaces MessageDigest SHA-1 output after digest call`() {
        val toByteArrayRef = ImmutableMethodReference("Landroid/content/pm/Signature;", "toByteArray",
            emptyList(), "[B")
        val digestRef = ImmutableMethodReference("Ljava/security/MessageDigest;", "digest", listOf("[B"), "[B")
        val implementation: MethodImplementation = ImmutableMethodImplementation(
            14,
            listOf(
                ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 6, 0, 0, 0, 0, toByteArrayRef),
                ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 6),
                ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 10, 6, 0, 0, 0, digestRef),
                ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 6),
                ImmutableInstruction11x(Opcode.RETURN_OBJECT, 6),
            ),
            emptyList<TryBlock<ExceptionHandler>>(),
            emptyList<DebugItem>(),
        )
        val method = MutableMethod(
            ImmutableMethod(
                "Lx/WatchComms;",
                "i",
                listOf(ImmutableMethodParameter("Lx/Cont;", emptySet(), null)),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                emptySet<Annotation>(),
                emptySet<HiddenApiRestriction>(),
                implementation,
            ),
        )

        assertTrue(patchInlineXiaomiCertSha1(method))

        val insns = method.implementation!!.instructions
        assertEquals(9, insns.size)
        assertEquals(Opcode.CONST_STRING, insns[4].opcode)
        assertEquals(6, (insns[4] as OneRegisterInstruction).registerA)
        assertEquals(GNAV_SIGNATURE_SHA1_BASE64,
            ((insns[4] as ReferenceInstruction).reference as StringReference).string)
        assertEquals(Opcode.CONST_4, insns[5].opcode)
        assertEquals(10, (insns[5] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.INVOKE_STATIC, insns[6].opcode)
        val invoke = insns[6] as FiveRegisterInstruction
        assertEquals(6, invoke.registerC)
        assertEquals(10, invoke.registerD)
        assertEquals(Opcode.MOVE_RESULT_OBJECT, insns[7].opcode)
        assertEquals(6, (insns[7] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.RETURN_OBJECT, insns[8].opcode)
    }

    @Test
    fun `patchInlineXiaomiCertSha1 picks dead scratch register when mdReg is still live after digest`() {
        val toByteArrayRef = ImmutableMethodReference("Landroid/content/pm/Signature;", "toByteArray",
            emptyList(), "[B")
        val digestRef = ImmutableMethodReference("Ljava/security/MessageDigest;", "digest", listOf("[B"), "[B")
        val method = MutableMethod(
            ImmutableMethod(
                "Lx/WatchComms;",
                "i",
                listOf(ImmutableMethodParameter("Lx/Cont;", emptySet(), null)),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    6,
                    listOf(
                        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 2, 0, 0, 0, 0, toByteArrayRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2),
                        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 3, 2, 0, 0, 0, digestRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2),
                        // Reuse mdReg (v3) after digest().
                        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 3, 2, 0, 0, 0, digestRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 2),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertTrue(patchInlineXiaomiCertSha1(method))
        val insns = method.implementation!!.instructions
        val zeroConst = insns[5] as OneRegisterInstruction
        assertEquals(Opcode.CONST_4, zeroConst.opcode)
        assertNotEquals(3, zeroConst.registerA, "Live mdReg v3 must not be clobbered")
        assertNotEquals(2, zeroConst.registerA, "destReg v2 must not be reused as flags scratch")
        assertTrue(zeroConst.registerA in 0 until 16)
    }

    @Test
    fun `patchInlineXiaomiCertSha1 throws when mdReg is live and no dead low scratch register exists`() {
        val toByteArrayRef = ImmutableMethodReference("Landroid/content/pm/Signature;", "toByteArray",
            emptyList(), "[B")
        val digestRef = ImmutableMethodReference("Ljava/security/MessageDigest;", "digest", listOf("[B"), "[B")
        val useRef = ImmutableMethodReference("Lx/Use;", "consume", listOf("Ljava/lang/Object;"), "V")
        val method = MutableMethod(
            ImmutableMethod(
                "Lx/WatchComms;",
                "i",
                emptyList(),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    2,
                    listOf(
                        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 1, 0, 0, 0, 0, 0, toByteArrayRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 1, 0, 0, 0, 0, digestRef),
                        ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                        // Both v0 (destReg) and v1 (mdReg) are live, and registerCount = 2 leaves no other low reg.
                        ImmutableInstruction35c(Opcode.INVOKE_STATIC, 1, 1, 0, 0, 0, 0, useRef),
                        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )

        assertFailsWith<PatchException> {
            patchInlineXiaomiCertSha1(method)
        }
    }
}
