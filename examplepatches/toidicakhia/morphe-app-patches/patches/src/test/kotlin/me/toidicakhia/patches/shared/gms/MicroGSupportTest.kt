package me.toidicakhia.patches.shared.gms

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.w3c.dom.Document
import org.w3c.dom.Element

class MicroGSupportTest {
    private fun parseXml(xml: String): Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())

    private fun syntheticStaticMethod(
        params: List<String>,
        returnType: String,
        registerCount: Int,
        body: List<Instruction> = listOf(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)),
    ): MutableMethod = ImmutableMethod(
        "LTestMicroGSupport;",
        "target",
        params.map { ImmutableMethodParameter(it, emptySet(), null) },
        returnType,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        emptySet(),
        emptySet(),
        ImmutableMethodImplementation(registerCount, body, emptyList(), emptyList()),
    ).toMutable()

    @Test
    fun `vendor group ID validation accepts MicroG vendors and rejects Google`() {
        assertTrue(isValidVendorGroupId("app.revanced"))
        assertTrue(isValidVendorGroupId("app.morphe"))
        assertTrue(isValidVendorGroupId("com.mgoogle"))
        assertTrue(isValidVendorGroupId("org.microg"))
        assertTrue(isValidVendorGroupId("  org.microg  "))
        assertTrue(isValidVendorGroupId("app.revanced.android.gms"))
        assertTrue(isValidVendorGroupId("app.morphe.android.gms"))
        assertTrue(isValidVendorGroupId("  app.morphe.android.gms  "))
        assertFalse(isValidVendorGroupId("com.google"))
        assertFalse(isValidVendorGroupId("com.google.android.gms"))
        assertFalse(isValidVendorGroupId("orgmicrog"))
        assertFalse(isValidVendorGroupId(".android.gms"))
        assertFalse(isValidVendorGroupId(""))
        assertFalse(isValidVendorGroupId(null))
    }

    @Test
    fun `normalizeVendorGroupId accepts full GmsCore package names and keeps vendor IDs`() {
        assertEquals("app.morphe", normalizeVendorGroupId("app.morphe"))
        assertEquals("app.morphe", normalizeVendorGroupId("  app.morphe.android.gms  "))
        assertEquals("app.morphe", normalizeVendorGroupId("app.morphe.android.gms.android.gms"))
        assertEquals("app.revanced", normalizeVendorGroupId("app.revanced.android.gms"))
        assertEquals("com.mgoogle", normalizeVendorGroupId("com.mgoogle.android.gms"))
        assertEquals("org.microg", normalizeVendorGroupId("  org.microg  "))
        assertEquals("", normalizeVendorGroupId(null))
    }

    @Test
    fun `SHA-1 hex validation accepts 40-char hex and rejects malformed inputs`() {
        val sample = "0227113ec27989fcf07860430d8d7fb2adb5e150"
        assertTrue(CERT_SHA1_HEX.matches(sample))
        assertTrue(isValidSha1Hex(sample))
        assertTrue(isValidSha1Hex("  ${sample.uppercase()}  "))
        assertFalse(isValidSha1Hex(sample.take(16)))
        assertFalse(isValidSha1Hex("ZZ" + sample.drop(2)))
        assertFalse(isValidSha1Hex("short"))
        assertFalse(isValidSha1Hex(""))
        assertFalse(isValidSha1Hex(null))
    }

    @Test
    fun `manifest edits rewrite permissions, add queries without duplicates, and set spoof metadata`() {
        val sampleSha1 = "a2fc9db5a6a9fe2e3694a33cf32aaa9941fd5a1d"
        val manifest = parseXml(
            """<manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <uses-permission android:name="com.google.android.c2dm.permission.RECEIVE"/>
                <uses-permission android:name="com.google.android.gms.permission.AD_ID"/>
                <queries>
                    <package android:name="org.microg.gms"/>
                </queries>
                <application>
                    <receiver android:permission="com.google.android.c2dm.permission.SEND"/>
                </application>
            </manifest>
            """.trimIndent(),
        )
        val permReplacements = GmsConstants.PERMISSIONS.associateWith { it.replaceFirst("com.google", "org.microg") }
        applyMicroGManifestEdits(manifest, "org.microg", permReplacements, "com.example.app", sampleSha1)

        val perms = (0 until manifest.getElementsByTagName("uses-permission").length)
            .map { (manifest.getElementsByTagName("uses-permission").item(it) as Element).getAttribute("android:name") }
        assertTrue("org.microg.android.c2dm.permission.RECEIVE" in perms)
        assertTrue("org.microg.android.gms.permission.AD_ID" in perms)
        assertTrue("org.microg.gms.permission.FAKE_PACKAGE_SIGNATURE" in perms)

        val receiver = manifest.getElementsByTagName("receiver").item(0) as Element
        assertEquals("org.microg.android.c2dm.permission.SEND", receiver.getAttribute("android:permission"))

        val pkgNames = (0 until manifest.getElementsByTagName("package").length)
            .map { (manifest.getElementsByTagName("package").item(it) as Element).getAttribute("android:name") }
        assertTrue("org.microg.android.gms" in pkgNames)
        assertTrue("app.morphe.android.gms" in pkgNames)
        assertTrue("app.revanced.android.gms" in pkgNames)
        assertTrue("com.mgoogle.android.gms" in pkgNames)
        // Pre-existing query package must not be duplicated.
        assertEquals(1, pkgNames.count { it == "org.microg.gms" })

        val meta = (0 until manifest.getElementsByTagName("meta-data").length)
            .map { manifest.getElementsByTagName("meta-data").item(it) as Element }
            .associate { it.getAttribute("android:name") to it.getAttribute("android:value") }
        assertEquals("com.example.app", meta["org.microg.android.gms.SPOOFED_PACKAGE_NAME"])
        assertEquals(sampleSha1, meta["org.microg.android.gms.SPOOFED_PACKAGE_SIGNATURE"])
        assertEquals("org.microg.android.gms", meta["org.microg.MICROG_PACKAGE_NAME"])
    }

    @Test
    fun `manifest edits target Morphe MicroG 8 without legacy MicroG-RE markers`() {
        val sampleSha1 = "a2fc9db5a6a9fe2e3694a33cf32aaa9941fd5a1d"
        val manifest = parseXml(
            """<manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <uses-permission android:name="com.google.android.c2dm.permission.RECEIVE"/>
                <application/>
            </manifest>
            """.trimIndent(),
        )
        // A full package name typed into the option is accepted and normalized.
        val configuredVendor = "app.morphe.android.gms"
        val vendor = normalizeVendorGroupId(configuredVendor)
        val permReplacements = GmsConstants.PERMISSIONS.associateWith { it.replaceFirst("com.google", vendor) }
        applyMicroGManifestEdits(manifest, configuredVendor, permReplacements, "com.example.app", sampleSha1)

        val perms = (0 until manifest.getElementsByTagName("uses-permission").length)
            .map { (manifest.getElementsByTagName("uses-permission").item(it) as Element).getAttribute("android:name") }
        assertTrue("app.morphe.android.c2dm.permission.RECEIVE" in perms)
        assertFalse(
            perms.any { it.startsWith("app.revanced.") },
            "Morphe MicroG 8 builds must not declare legacy MicroG-RE permissions",
        )

        val pkgNames = (0 until manifest.getElementsByTagName("package").length)
            .map { (manifest.getElementsByTagName("package").item(it) as Element).getAttribute("android:name") }
        assertTrue("app.morphe.android.gms" in pkgNames)
        assertTrue("app.revanced.android.gms" in pkgNames)
        assertTrue("com.mgoogle.android.gms" in pkgNames)
        assertEquals(1, pkgNames.count { it == "app.morphe.android.gms" })

        val meta = (0 until manifest.getElementsByTagName("meta-data").length)
            .map { manifest.getElementsByTagName("meta-data").item(it) as Element }
            .associate { it.getAttribute("android:name") to it.getAttribute("android:value") }
        assertEquals("com.example.app", meta["app.morphe.android.gms.SPOOFED_PACKAGE_NAME"])
        assertEquals(sampleSha1, meta["app.morphe.android.gms.SPOOFED_PACKAGE_SIGNATURE"])
        assertEquals("app.morphe.android.gms", meta["app.morphe.MICROG_PACKAGE_NAME"])
        // LegacyMicroG treats this metadata entry as an old-MicroG dependency.
        assertNull(meta["app.revanced.MICROG_PACKAGE_NAME"])
    }

    @Test
    fun `GMS name sets cover upstream GmsCore actions and permissions`() {
        assertTrue("com.google.android.gms.credential.manager.service.firstparty.START" in GmsConstants.ACTIONS)
        assertTrue("com.google.android.gms.fido.credentialstore.internal_service.START" in GmsConstants.ACTIONS)
        assertTrue("com.google.android.gms.auth.proximity.START" in GmsConstants.ACTIONS)
        assertTrue("com.google.android.gms.cast.service.BIND_CAST_DEVICE_CONTROLLER_SERVICE" in GmsConstants.ACTIONS)
        assertTrue("com.google.android.gms.permission.CAR_SPEED" in GmsConstants.PERMISSIONS)
        assertTrue("com.google.android.gms.permission.CAR_VENDOR_EXTENSION" in GmsConstants.PERMISSIONS)
        assertTrue("com.google.android.c2dm.intent.REGISTRATION" in GmsConstants.ACTIONS)
        assertTrue("com.google.android.gms.auth.account.workaccount.START" in GmsConstants.ACTIONS)
        assertTrue("com.google.android.gms.auth.api.signin.permission.REVOCATION_NOTIFICATION" in GmsConstants.PERMISSIONS)

        val permReplacements = GmsConstants.PERMISSIONS.associateWith { it.replaceFirst("com.google", "app.revanced") }
        val replacements = microGExactStringReplacements("app.revanced", permReplacements)
        assertEquals("app.revanced.android.gms.credential.manager.service.firstparty.START",
            replacements["com.google.android.gms.credential.manager.service.firstparty.START"])
    }

    @Test
    fun `exact replacements rewrite the Google ID credential type to the vendor prefix`() {
        val permReplacements = GmsConstants.PERMISSIONS.associateWith { it.replaceFirst("com.google", "app.revanced") }
        val replacements = microGExactStringReplacements("app.revanced", permReplacements)

        assertEquals("app.revanced.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL",
            replacements["com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL"])
        assertEquals(
            "org.microg.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL",
            microGExactStringReplacements("org.microg", permReplacements)["com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL"],
        )
        assertNull(replacements["com.google.android.libraries.identity.googleid.BUNDLE_KEY_SERVER_CLIENT_ID"])
        assertNull(replacements["com.google.android.libraries.identity.googleid.siwg.BUNDLE_KEY_SERVER_CLIENT_ID"])
        assertNull(replacements["com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_SIWG_CREDENTIAL"])

        // Morphe MicroG 8 rewrites to the app.morphe vendor, including when a
        // full GmsCore package name was configured.
        val morphePerms = GmsConstants.PERMISSIONS.associateWith { it.replaceFirst("com.google", "app.morphe") }
        val morphe = microGExactStringReplacements("app.morphe", morphePerms)
        assertEquals("app.morphe", morphe["com.google"])
        assertEquals("app.morphe.android.gms", morphe["com.google.android.gms"])
        assertEquals("app.morphe.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL",
            morphe["com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL"])
        assertEquals("app.morphe.android.gms.auth.api.signin.service.START",
            morphe["com.google.android.gms.auth.api.signin.service.START"])
        assertEquals("app.morphe.android.gms",
            microGExactStringReplacements("app.morphe.android.gms", morphePerms)["com.google.android.gms"])
    }

    @Test
    fun `rewriteGmsString handles exact, content authority, and unrelated URIs`() {
        val vendor = "app.revanced"
        val exact = mapOf(
            "com.google" to vendor,
            "com.google.android.gms" to "$vendor.android.gms",
            "com.google.android.gms.auth.api.signin.service.START" to
                "$vendor.android.gms.auth.api.signin.service.START",
        )
        val auths = GmsConstants.AUTHORITIES.associateWith { it.replaceFirst("com.google", vendor) }

        assertEquals("$vendor.android.gms", rewriteGmsString("com.google.android.gms", exact, auths))
        assertEquals("$vendor.android.gms.auth.api.signin.service.START",
            rewriteGmsString("com.google.android.gms.auth.api.signin.service.START", exact, auths))
        assertEquals("content://app.revanced.android.gms.phenotype/foo?x=1",
            rewriteGmsString("content://com.google.android.gms.phenotype/foo?x=1", exact, auths))
        assertNull(rewriteGmsString("content://com.example/bar", exact, auths))
        assertNull(rewriteGmsString("content://app.revanced.android.gms.phenotype/foo", exact, auths))
        assertNull(rewriteGmsString("com.example.app", exact, auths))
    }

    @Test
    fun `resource session reset clears pending vendor and spoof fields`() {
        try {
            MicroGResourceSession.pending = "org.microg" to emptyMap()
            MicroGResourceSession.spoofedPackageName = "com.example.app"
            MicroGResourceSession.spoofedSignatureSha1 = "0227113ec27989fcf07860430d8d7fb2adb5e150"
            MicroGResourceSession.reset()
            assertNull(MicroGResourceSession.pending)
            assertEquals("", MicroGResourceSession.spoofedPackageName)
            assertEquals("", MicroGResourceSession.spoofedSignatureSha1)
        } finally {
            MicroGResourceSession.reset()
        }
    }

    @Test
    fun `zeroConstInstruction picks const4 for low registers and const16 for high registers`() {
        val low = zeroConstInstruction(15)
        assertEquals(Opcode.CONST_4, low.opcode)
        assertEquals(15, (low as OneRegisterInstruction).registerA)
        assertEquals(0, (low as NarrowLiteralInstruction).narrowLiteral)

        val high = zeroConstInstruction(16)
        assertEquals(Opcode.CONST_16, high.opcode)
        assertEquals(16, (high as OneRegisterInstruction).registerA)
        assertEquals(0, (high as NarrowLiteralInstruction).narrowLiteral)
    }

    @Test
    fun `credential hidden activity classes contain all three expected descriptors`() {
        assertEquals(
            setOf(
                "Landroidx/credentials/playservices/HiddenActivity;",
                "Landroidx/credentials/playservices/controllers/identityauth/HiddenActivity;",
                "Landroidx/credentials/playservices/controllers/identitycredentials/IdentityCredentialApiHiddenActivity;",
            ),
            CREDENTIAL_HIDDEN_ACTIVITY_CLASSES.toSet(),
        )
    }

    @Test
    fun `injectGoogleSignatureVerifier accepts MicroG package and guards register bounds`() {
        val method = syntheticStaticMethod(
            params = listOf("Landroid/content/pm/PackageInfo;", "Z"),
            returnType = "Z",
            registerCount = 14,
            body = listOf(ImmutableInstruction11x(Opcode.RETURN, 0)),
        )
        injectGoogleSignatureVerifier(method, "app.revanced")

        val insns = method.implementation!!.instructions
        assertTrue(
            insns.any {
                it.opcode == Opcode.IGET_OBJECT &&
                    ((it as ReferenceInstruction).reference as FieldReference).let { ref ->
                        ref.definingClass == "Landroid/content/pm/PackageInfo;" && ref.name == "packageName"
                    }
            },
        )
        assertTrue(
            insns.any {
                it.opcode == Opcode.CONST_STRING &&
                    ((it as ReferenceInstruction).reference as StringReference).string == "app.revanced.android.gms"
            },
        )
        val returnIdx = insns.indexOfFirst { it.opcode == Opcode.RETURN }
        assertTrue(returnIdx > 0)
        assertEquals(0x1, (insns[returnIdx - 1] as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(Opcode.NOP, insns[returnIdx + 1].opcode)
        val microgOrig = insns[returnIdx + 1]
        val ifEqzP0Idx = insns.indexOfFirst { it.opcode == Opcode.IF_EQZ }
        val ifEqzMatchIdx = insns.indexOfLast { it.opcode == Opcode.IF_EQZ }
        assertEquals(0, ifEqzP0Idx)
        assertTrue(ifEqzMatchIdx > ifEqzP0Idx)
        assertTrue((insns[ifEqzP0Idx] as OffsetInstruction).codeOffset > 0)
        assertTrue((insns[ifEqzMatchIdx] as OffsetInstruction).codeOffset > 0)
        assertTrue(branchTarget(insns, ifEqzP0Idx) === microgOrig, "null PackageInfo branch must jump to :microg_orig")
        assertTrue(branchTarget(insns, ifEqzMatchIdx) === microgOrig, "non-matching package branch must jump to :microg_orig")

        val tooFewRegs = syntheticStaticMethod(
            params = listOf("Landroid/content/pm/PackageInfo;", "Z"),
            returnType = "Z",
            registerCount = 3,
        )
        assertFailsWith<PatchException> { injectGoogleSignatureVerifier(tooFewRegs, "app.revanced") }

        val highParam = syntheticStaticMethod(
            params = listOf("Landroid/content/pm/PackageInfo;", "Z"),
            returnType = "Z",
            registerCount = 18,
        )
        assertFailsWith<PatchException> { injectGoogleSignatureVerifier(highParam, "app.revanced") }

        // Morphe MicroG 8 is accepted by its full package name as well.
        val morpheMethod = syntheticStaticMethod(
            params = listOf("Landroid/content/pm/PackageInfo;", "Z"),
            returnType = "Z",
            registerCount = 14,
            body = listOf(ImmutableInstruction11x(Opcode.RETURN, 0)),
        )
        injectGoogleSignatureVerifier(morpheMethod, "app.morphe.android.gms")
        assertTrue(
            morpheMethod.implementation!!.instructions.any {
                it.opcode == Opcode.CONST_STRING &&
                    ((it as ReferenceInstruction).reference as StringReference).string == "app.morphe.android.gms"
            },
        )
        assertFalse(
            morpheMethod.implementation!!.instructions.any {
                it.opcode == Opcode.CONST_STRING &&
                    ((it as ReferenceInstruction).reference as StringReference).string
                        .contains("app.morphe.android.gms.android.gms")
            },
        )
    }

    @Test
    fun `resolveAndInjectCredentialResponseFromIntent guards SDK_INT 34, register bounds, and missing parser`() {
        val parserRef = ImmutableMethodReference(
            "LParser;",
            "parse",
            listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
            "LCred;",
        )
        val body = listOf(
            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 2, 0, 1, 0, 0, 0, parserRef),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
        )
        val method = syntheticStaticMethod(
            params = listOf("Landroid/content/Intent;"),
            returnType = "LResp;",
            registerCount = 3,
            body = body,
        )

        resolveAndInjectCredentialResponseFromIntent(method)

        val insns = method.implementation!!.instructions
        val sdkField = (insns[0] as ReferenceInstruction).reference as FieldReference
        assertEquals(Opcode.SGET, insns[0].opcode)
        assertEquals("Landroid/os/Build\$VERSION;", sdkField.definingClass)
        assertEquals("SDK_INT", sdkField.name)
        assertEquals(Opcode.CONST_16, insns[1].opcode)
        assertEquals(0x22, (insns[1] as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(Opcode.IF_LT, insns[2].opcode)
        assertTrue((insns[2] as OffsetInstruction).codeOffset > 0)

        assertTrue(
            insns.any {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                        ref.definingClass == "Landroid/content/Intent;" &&
                            ref.name == "getParcelableExtra" &&
                            ref.parameterTypes.map { t -> t.toString() } ==
                            listOf("Ljava/lang/String;", "Ljava/lang/Class;")
                    }
            },
        )
        assertTrue(
            insns.any {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                        ref.definingClass == "Landroid/content/Intent;" && ref.name == "getBundleExtra"
                    }
            },
        )
        val strings = insns.mapNotNull {
            if (it.opcode == Opcode.CONST_STRING) {
                ((it as ReferenceInstruction).reference as StringReference).string
            } else {
                null
            }
        }
        assertTrue("androidx.credentials.provider.extra.EXTRA_CREDENTIAL_TYPE" in strings)
        assertTrue("androidx.credentials.provider.extra.EXTRA_CREDENTIAL_DATA" in strings)
        assertTrue(
            insns.any {
                it.opcode == Opcode.INVOKE_STATIC &&
                    ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                        ref.definingClass == "LParser;" && ref.name == "parse"
                    }
            },
        )
        assertTrue(
            insns.any {
                it.opcode == Opcode.NEW_INSTANCE &&
                    ((it as ReferenceInstruction).reference).toString() == "LResp;"
            },
        )

        val tooFewRegs = syntheticStaticMethod(
            params = listOf("Landroid/content/Intent;"),
            returnType = "LResp;",
            registerCount = 2,
            body = body,
        )
        assertFailsWith<PatchException> { resolveAndInjectCredentialResponseFromIntent(tooFewRegs) }

        val highParam = syntheticStaticMethod(
            params = listOf("Landroid/content/Intent;"),
            returnType = "LResp;",
            registerCount = 17,
            body = body,
        )
        assertFailsWith<PatchException> { resolveAndInjectCredentialResponseFromIntent(highParam) }

        val missingParser = syntheticStaticMethod(
            params = listOf("Landroid/content/Intent;"),
            returnType = "LResp;",
            registerCount = 3,
            body = emptyList(),
        )
        assertFailsWith<PatchException> { resolveAndInjectCredentialResponseFromIntent(missingParser) }
    }

    @Test
    fun `resolveAndInjectCredentialExceptionFromIntent handles swapped and standard orders, bounds, and missing factory`() {
        val swappedRef = ImmutableMethodReference(
            "LSwappedFactory;",
            "create",
            listOf("Ljava/lang/CharSequence;", "Ljava/lang/String;"),
            "LExc;",
        )
        val swappedBody = listOf(
            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 2, 0, 1, 0, 0, 0, swappedRef),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
        )
        val swappedMethod = syntheticStaticMethod(
            params = listOf("Landroid/content/Intent;"),
            returnType = "LExc;",
            registerCount = 3,
            body = swappedBody,
        )

        resolveAndInjectCredentialExceptionFromIntent(swappedMethod)

        val swappedInsns = swappedMethod.implementation!!.instructions
        assertEquals(Opcode.SGET, swappedInsns[0].opcode)
        val exSdkField = (swappedInsns[0] as ReferenceInstruction).reference as FieldReference
        assertEquals("Landroid/os/Build\$VERSION;", exSdkField.definingClass)
        assertEquals("SDK_INT", exSdkField.name)
        assertEquals(Opcode.CONST_16, swappedInsns[1].opcode)
        assertEquals(0x22, (swappedInsns[1] as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(Opcode.IF_LT, swappedInsns[2].opcode)
        assertTrue((swappedInsns[2] as OffsetInstruction).codeOffset > 0)
        val exClassIdx = swappedInsns.indexOfFirst {
            it.opcode == Opcode.CONST_CLASS &&
                ((it as ReferenceInstruction).reference as TypeReference).type ==
                "Landroid/credentials/GetCredentialException;"
        }
        assertTrue(exClassIdx > 2, "Expected API 34 const-class after SDK_INT guard")
        assertTrue(
            swappedInsns.any {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                        ref.definingClass == "Landroid/content/Intent;" &&
                            ref.name == "getSerializableExtra" &&
                            ref.parameterTypes.map { t -> t.toString() } ==
                            listOf("Ljava/lang/String;", "Ljava/lang/Class;")
                    }
            },
        )
        assertTrue(
            swappedInsns.any {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                        ref.definingClass == "Landroid/content/Intent;" && ref.name == "getBundleExtra"
                    }
            },
        )
        val exStrings = swappedInsns.mapNotNull {
            if (it.opcode == Opcode.CONST_STRING) {
                ((it as ReferenceInstruction).reference as StringReference).string
            } else {
                null
            }
        }
        assertTrue("androidx.credentials.provider.extra.CREATE_CREDENTIAL_EXCEPTION_TYPE" in exStrings)
        assertTrue("androidx.credentials.provider.extra.CREATE_CREDENTIAL_EXCEPTION_MESSAGE" in exStrings)
        val swappedInvoke = swappedInsns.first {
            it.opcode == Opcode.INVOKE_STATIC &&
                ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                    ref.definingClass == "LSwappedFactory;" && ref.name == "create"
                }
        } as FiveRegisterInstruction
        assertEquals(0, swappedInvoke.registerC)
        assertEquals(1, swappedInvoke.registerD)

        val standardRef = ImmutableMethodReference(
            "LHelper;",
            "from",
            listOf("Ljava/lang/String;", "Ljava/lang/CharSequence;"),
            "LExc;",
        )
        val standardBody = listOf(
            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 2, 0, 1, 0, 0, 0, standardRef),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
        )
        val standardMethod = syntheticStaticMethod(
            params = listOf("Landroid/content/Intent;"),
            returnType = "LExc;",
            registerCount = 3,
            body = standardBody,
        )

        resolveAndInjectCredentialExceptionFromIntent(standardMethod)

        val standardInvoke = standardMethod.implementation!!.instructions.first {
            it.opcode == Opcode.INVOKE_STATIC &&
                ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                    ref.definingClass == "LHelper;" && ref.name == "from"
                }
        } as FiveRegisterInstruction
        assertEquals(1, standardInvoke.registerC)
        assertEquals(0, standardInvoke.registerD)

        val tooFewRegs = syntheticStaticMethod(
            params = listOf("Landroid/content/Intent;"),
            returnType = "LExc;",
            registerCount = 2,
            body = swappedBody,
        )
        assertFailsWith<PatchException> { resolveAndInjectCredentialExceptionFromIntent(tooFewRegs) }

        val highParam = syntheticStaticMethod(
            params = listOf("Landroid/content/Intent;"),
            returnType = "LExc;",
            registerCount = 17,
            body = swappedBody,
        )
        assertFailsWith<PatchException> { resolveAndInjectCredentialExceptionFromIntent(highParam) }

        val missingFactory = syntheticStaticMethod(
            params = listOf("Landroid/content/Intent;"),
            returnType = "LExc;",
            registerCount = 3,
            body = emptyList(),
        )
        assertFailsWith<PatchException> { resolveAndInjectCredentialExceptionFromIntent(missingFactory) }
    }

    @Test
    fun `injectFirebaseCertSpoof materializes 20-byte SHA-1, preserves fallback, and validates inputs`() {
        val sampleSha1 = "0227113ec27989fcf07860430d8d7fb2adb5e150"
        val method = syntheticStaticMethod(
            params = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
            returnType = "[B",
            registerCount = 6,
            body = listOf(
                ImmutableInstruction11n(Opcode.CONST_4, 0, 0),
                ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
            ),
        )
        injectFirebaseCertSpoof(method, "com.example.app", sampleSha1.uppercase())

        val insns = method.implementation!!.instructions
        val firstString = (insns.first { it.opcode == Opcode.CONST_STRING } as ReferenceInstruction).reference as StringReference
        assertEquals("com.example.app", firstString.string)
        assertTrue(
            insns.any {
                it.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((it as ReferenceInstruction).reference as MethodReference).name == "equals"
            },
        )
        assertTrue(insns.any { it.opcode == Opcode.IF_EQZ })
        val ifEqzIdx = insns.indexOfFirst { it.opcode == Opcode.IF_EQZ }
        assertTrue((insns[ifEqzIdx] as OffsetInstruction).codeOffset > 0)
        assertEquals(20, insns.count { it.opcode == Opcode.APUT_BYTE })
        val newArrayIdx = insns.indexOfFirst { it.opcode == Opcode.NEW_ARRAY }
        assertEquals(0x14, (insns[newArrayIdx - 1] as NarrowLiteralInstruction).narrowLiteral)
        val byteLiterals = insns.mapIndexedNotNull { i, insn ->
            if (insn.opcode == Opcode.APUT_BYTE) (insns[i - 2] as NarrowLiteralInstruction).narrowLiteral else null
        }
        assertEquals(sampleSha1.chunked(2).map { it.toInt(16) }, byteLiterals)
        val nopIdx = insns.indexOfLast { it.opcode == Opcode.NOP }
        assertTrue(nopIdx > insns.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT })
        assertTrue(branchTarget(insns, ifEqzIdx) === insns[nopIdx], "non-matching package branch must jump to :cert_original")
        assertEquals(Opcode.CONST_4, insns[nopIdx + 1].opcode)
        assertEquals(Opcode.RETURN_OBJECT, insns[nopIdx + 2].opcode)

        val tooFewRegs = syntheticStaticMethod(
            params = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
            returnType = "[B",
            registerCount = 2,
            body = emptyList(),
        )
        assertFailsWith<PatchException> { injectFirebaseCertSpoof(tooFewRegs, "com.example.app", sampleSha1) }

        val highParam = syntheticStaticMethod(
            params = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
            returnType = "[B",
            registerCount = 17,
            body = emptyList(),
        )
        assertFailsWith<PatchException> { injectFirebaseCertSpoof(highParam, "com.example.app", sampleSha1) }

        val invalidSha1 = syntheticStaticMethod(
            params = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
            returnType = "[B",
            registerCount = 6,
            body = emptyList(),
        )
        assertFailsWith<PatchException> { injectFirebaseCertSpoof(invalidSha1, "com.example.app", "not-a-sha1") }
    }

    private fun branchTarget(insns: List<Instruction>, ifIdx: Int): Instruction {
        var address = 0
        val addresses = insns.map { insn ->
            val current = address
            address += insn.codeUnits
            current
        }
        val targetAddress = addresses[ifIdx] + (insns[ifIdx] as OffsetInstruction).codeOffset
        val targetIdx = addresses.indexOf(targetAddress)
        assertTrue(targetIdx >= 0, "Branch target at code unit $targetAddress not found")
        return insns[targetIdx]
    }
}
