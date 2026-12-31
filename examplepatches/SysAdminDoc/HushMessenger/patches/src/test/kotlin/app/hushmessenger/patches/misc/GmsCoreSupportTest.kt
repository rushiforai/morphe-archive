package app.hushmessenger.patches.misc

import app.hushmessenger.patches.stockApksByCode
import app.hushmessenger.patches.useClasses
import app.hushmessenger.patches.withPatcherContext
import app.hushmessenger.patches.controls.CountedClass
import app.hushmessenger.patches.controls.fixtureClass
import app.hushmessenger.patches.controls.fixtureMethod
import app.hushmessenger.patches.controls.hookId
import app.hushmessenger.patches.controls.invokeArgs
import app.hushmessenger.patches.controls.lifecycleApk
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.xml.sax.InputSource
import java.io.ByteArrayInputStream
import java.io.RandomAccessFile
import java.io.StringReader
import java.io.StringWriter
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.io.TempDir
import app.hushmessenger.patches.StockFixtureCache

private const val AVAILABILITY = "LX/1qi;->A01(Landroid/content/Context;I)I"
private const val PROVIDER = "LX/btj;"

/** 585's availability check cut down to the three texts it's found by. */
private fun availabilityMethod(id: String = AVAILABILITY, version: String = "MetadataValueReader",
    flags: Int = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, registers: Int = 4) = fixtureMethod(id, """
    const-string v0, "com.google.android.gms"
    const-string v0, "$version"
    const-string v0, "This should never happen."
    const/4 v0, 0x0
    return v0
""".trimIndent(), registers, flags)

/** androidx's framework provider: true on Android 14 and later when Android hands it a CredentialManager. */
private val PROVIDER_BODY = """
    sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
    const/16 v1, 0x22
    if-lt v0, v1, :no
    iget-object v0, p0, $PROVIDER->A00:Landroid/credentials/CredentialManager;
    if-eqz v0, :no
    const/4 v0, 0x1
    return v0
    :no
    const/4 v0, 0x0
    return v0
""".trimIndent()

private fun providerClass(type: String = PROVIDER, body: String = PROVIDER_BODY.replace(PROVIDER, type), registers: Int = 3) =
    fixtureClass(type, listOf(fixtureMethod("$type->isAvailableOnDevice()Z", body, registers)), extraFields = listOf(ImmutableField(type, "A00", "Landroid/credentials/CredentialManager;",
    AccessFlags.PRIVATE.value or AccessFlags.FINAL.value, null, null, null)))

/** The two ways 585 asks for a Cloud Messaging token, and an Instance ID static field. */
private fun registrationClass(owner: String = "LX/3Ua;", texts: List<String> = listOf("com.google.android.c2dm.intent.REGISTER",
    "com.google.iid.TOKEN_REQUEST")) = fixtureClass(owner, listOf(fixtureMethod("$owner->A00(Landroid/content/Context;)V",
    texts.joinToString("\n") { "const-string v0, \"$it\"" } + "\nreturn-void", 2)),
    extraFields = listOf(ImmutableField(owner, "A01", "Ljava/lang/String;", AccessFlags.STATIC.value,
        ImmutableStringEncodedValue("com.google.android.gms"), null, null)))

private fun supportedClasses(): List<ClassDef> =
    listOf(fixtureClass("LX/1qi;", listOf(availabilityMethod())), providerClass(), registrationClass(), pushReceiverClass()) + tokenCacheClasses()

/**
 * 591's push receiver cut down to its certificate check: the owner Set load and its branch to the drop, the load of
 * Google's certificates and its branch to the drop, the call on to the receiver it extends, then the drop. Eight
 * registers with this, a Context and an Intent: this is v5, the Context v6 (p1), the Intent v7.
 */
private val PUSH_RECEIVER_BODY = """
    sget-object v0, LX/VlQ;->A01:Ljava/util/Set;
    if-eqz v0, :drop
    sget-object v1, LX/VlQ;->A00:Ljava/util/List;
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z
    move-result v0
    if-nez v0, :drop
    invoke-super {p0, p1, p2}, LX/0zx;->onReceive(Landroid/content/Context;Landroid/content/Intent;)V
    return-void
    :drop
    const-string v1, "Dropping FCM broadcast: Google Play services does not own its permission"
    return-void
""".trimIndent()

private fun pushReceiverClass(body: String = PUSH_RECEIVER_BODY) = fixtureClass(TRUSTED_PUSH_RECEIVER, listOf(fixtureMethod(
    "$TRUSTED_PUSH_RECEIVER->onReceive(Landroid/content/Context;Landroid/content/Intent;)V", body, 8)), superclass = "LX/100;")

/** [PUSH_RECEIVER_BODY] with its one [find] swapped for [replace]. */
private fun pushReceiverVariant(find: String, replace: String): String {
    assertEquals(1, PUSH_RECEIVER_BODY.windowed(find.length).count { it == find }, find)
    return PUSH_RECEIVER_BODY.replace(find, replace)
}

private const val TOKEN = "LX/1pQ;"
private const val INSTANCE_ID = "Lcom/google/firebase/iid/FirebaseInstanceId;"

/** 591's Firebase Instance ID token cache: the load naming the token class, the token's constructor, the check and the save. */
private fun tokenCacheClasses(): List<ClassDef> = listOf(
    fixtureClass(TOKEN, listOf(fixtureMethod("$TOKEN-><init>(Ljava/lang/String;Ljava/lang/String;J)V", """
        invoke-direct {p0}, Ljava/lang/Object;-><init>()V
        iput-object p1, p0, $TOKEN->A01:Ljava/lang/String;
        iput-object p2, p0, $TOKEN->A02:Ljava/lang/String;
        iput-wide p3, p0, $TOKEN->A00:J
        return-void
    """.trimIndent(), 5, AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value))),
    fixtureClass(INSTANCE_ID, listOf(
        fixtureMethod("$INSTANCE_ID->A00(Ljava/lang/String;Ljava/lang/String;)$TOKEN", """
            const-string v0, "appVersion"
            const-string v0, "Failed to parse token: "
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(), 3, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value),
        fixtureMethod("$INSTANCE_ID->A0A($TOKEN)Z", """
            const-string v1, "348119500"
            iget-object v0, p1, $TOKEN->A02:Ljava/lang/String;
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            return v0
        """.trimIndent(), 4))),
    fixtureClass("LX/5Fy;", listOf(fixtureMethod("LX/5Fy;->run()V", """
        new-instance v0, Lorg/json/JSONObject;
        invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V
        const-string v2, "348119500"
        const-string v1, "appVersion"
        invoke-virtual {v0, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
        const-string v1, "Failed to encode token: "
        return-void
    """.trimIndent(), 4))),
)

private fun xml(text: String): Document =
    DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(InputSource(StringReader(text.trimIndent())))

private fun Document.text(): String = StringWriter().also {
    TransformerFactory.newInstance().newTransformer().transform(DOMSource(this), StreamResult(it))
}.toString()

private fun Document.elements(tag: String) = getElementsByTagName(tag).let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }

/** 585's manifest cut down to the Cloud Messaging parts and a query block. */
private val MANIFEST = """
    <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.facebook.orca">
      <uses-permission android:name="com.google.android.c2dm.permission.RECEIVE"/>
      <uses-permission android:name="com.google.android.gms.permission.AD_ID"/>
      <queries><package android:name="com.facebook.katana"/></queries>
      <application>
        <meta-data android:name="com.google.android.gms.version" android:value="@integer/google_play_services_version"/>
        <receiver android:name="com.google.firebase.iid.FirebaseInstanceIdReceiver" android:permission="com.google.android.c2dm.permission.SEND">
          <intent-filter><action android:name="com.google.android.c2dm.intent.RECEIVE"/></intent-filter>
        </receiver>
      </application>
    </manifest>
"""

class GmsCoreSupportTest {
    @Test fun namesMoveToMicrogsVendorAndEverythingElseStays() {
        assertEquals("app.revanced.android.gms", gmsCoreText("com.google.android.gms"))
        assertEquals("app.revanced", gmsCoreText("com.google"))
        assertEquals("app.revanced.android.c2dm.intent.REGISTER", gmsCoreText("com.google.android.c2dm.intent.REGISTER"))
        assertEquals("app.revanced.iid.TOKEN_REQUEST", gmsCoreText("com.google.iid.TOKEN_REQUEST"))
        assertEquals("app.revanced.android.c2dm.permission.RECEIVE", gmsCoreText("com.google.android.c2dm.permission.RECEIVE"))
        assertEquals("content://app.revanced.android.gsf.gservices/prefix", gmsCoreText("content://com.google.android.gsf.gservices/prefix"))
        assertEquals("content://app.revanced.settings", gmsCoreText("content://com.google.settings"))
        // The version key and the ad ID service keep Google's names: microG-RE answers to both as they are.
        for (kept in listOf("com.google.android.gms.version", "com.google.android.gms.ads.identifier.service.START",
            "com.google.android.gms.ads.identifier.internal.IAdvertisingIdService", "content://com.google.settingsx",
            "com.google.android.gmsx", "com.facebook.orca")) assertNull(gmsCoreText(kept), kept)
    }

    // GmsCore support applies the preflight's plan, since only the manifest reroute runs between the two, so the app
    // is read for it once. The plan holds Messenger's methods, so nothing of it is kept once it's applied.
    @Test fun theEditsArePlannedOnceAndAppliedAsPlanned(@TempDir temporary: Path) {
        val probe = CountedClass(fixtureClass("LX/Probe;", listOf(fixtureMethod("LX/Probe;->A00()V", "return-void", 1))))
        val mark = fixtureClass(GMS_CORE_BUNDLED.substringBefore("->"), listOf(fixtureMethod(GMS_CORE_BUNDLED, "const/4 v0, 0x0\nreturn v0", 1,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)))
        val classes = supportedClasses() + mark + probe
        // microG-RE, whose names the extension is built with, so the vendor mark stays out of this run.
        val option = gmsCoreSupportPatch.options[GMS_CORE_VENDOR_OPTION]
        gmsCoreSupportPatch.options.set(GMS_CORE_VENDOR_OPTION, GMS_CORE_VENDOR)
        try {
            withPatcherContext(lifecycleApk(temporary.resolve("input"), classes), temporary.resolve("work")) { _, context ->
                context.useClasses(classes.toSet())
                probe.reset()
                gmsCorePreflightPatch.execute(context)
                gmsCoreSupportPatch.execute(context)
                assertEquals(1, probe.listed, "the app was read for the plan more than once")
                assertNull(plannedGmsCore)
                val texts = context.classDefBy("LX/3Ua;").methods.single().implementation!!.instructions
                    .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
                assertEquals(listOf("app.revanced.android.c2dm.intent.REGISTER", "app.revanced.iid.TOKEN_REQUEST"), texts)
                val flipped = context.classDefBy(mark.type).methods.single().implementation!!.instructions.first()
                assertEquals(1, (flipped as NarrowLiteralInstruction).narrowLiteral)
                val receiver = context.classDefBy(TRUSTED_PUSH_RECEIVER).methods.single().implementation!!.instructions.toList()
                assertEquals(GMS_CORE_TRUSTS_PUSH, receiver[2].called(), "the push receiver asks the extension first")
            }
        } finally {
            option.reset()
        }
    }

    /**
     * Messenger's push receiver drops every push whose send permission isn't owned by an app signed with Google's
     * certificates, so with MicroG every push went nowhere. The extension answers right before the certificate load, with
     * the Context from p1, and a yes lands on the call that delivers the push. A no falls through to the stock check.
     */
    @Test fun microgsPushesReachTheReceiverMessengerExtends() {
        val plan = planGmsCore(supportedClasses())
        assertEquals(TRUSTED_PUSH_RECEIVER, plan.pushTrust.method.definingClass)
        assertEquals(2 to 6, plan.pushTrust.certificates to plan.pushTrust.deliver, "the certificate load, then the delivering call")

        val code = pushReceiverClass().methods.single().apply { trustMicroGPushes(plan.pushTrust) }.instructions()
        assertEquals(13, code.size)
        assertEquals(Opcode.INVOKE_STATIC_RANGE, code[2].opcode)
        val call = code[2] as RegisterRangeInstruction
        assertEquals(6 to 1, call.startRegister to call.registerCount, "the call takes the Context (p1) alone")
        assertEquals(GMS_CORE_TRUSTS_PUSH, code[2].called())
        assertEquals(Opcode.MOVE_RESULT to 1, code[3].opcode to (code[3] as OneRegisterInstruction).registerA,
            "the answer goes in the load's own register")
        assertEquals(Opcode.IF_NEZ to 1, code[4].opcode to (code[4] as OneRegisterInstruction).registerA)
        assertEquals(9, (code[4] as BuilderOffsetInstruction).target.location.index, "a yes lands on the delivering call")
        assertEquals(Opcode.INVOKE_SUPER, code[9].opcode)
        assertEquals(Opcode.SGET_OBJECT, code[5].opcode, "the stock certificate load is kept")
        assertEquals(listOf(11, 11), listOf(code[1], code[8]).map { (it as BuilderOffsetInstruction).target.location.index },
            "the stock drop branches still land on the drop")

        // Refused before any edit: no receiver, a branch onto the load, a Context or a passed-on register written first,
        // and a second certificate list.
        val others = supportedClasses().filter { it.type != TRUSTED_PUSH_RECEIVER }
        fun receiving(find: String, replace: String) = others + pushReceiverClass(pushReceiverVariant(find, replace))
        val refusals = mapOf(
            "push receiver has 0 matches" to others,
            "branches onto its certificate check" to receiving("if-eqz v0, :drop\nsget-object v1,", "if-eqz v0, :load\n:load\nsget-object v1,"),
            "reuses its Context register" to receiving("sget-object v0, LX/VlQ;->A01", "const/4 p1, 0x0\nsget-object v0, LX/VlQ;->A01"),
            "changes what it passes on" to receiving("move-result v0\n", "move-result v0\nconst/4 p2, 0x0\n"),
            "no longer checks certificates" to receiving("move-result v0\n", "move-result v0\nsget-object v1, LX/VlQ;->A02:Ljava/util/List;\n"),
        )
        for ((reason, classes) in refusals) {
            assertContains(assertFailsWith<PatchException> { planGmsCore(classes) }.message!!, reason)
        }
    }

    @Test fun planFindsTheTwoChecksAndEveryRewrittenText() {
        val plan = planGmsCore(supportedClasses())
        assertEquals(AVAILABILITY, "${plan.availability.definingClass}->${plan.availability.name}(Landroid/content/Context;I)I")
        assertEquals(PROVIDER, plan.frameworkProvider.definingClass)
        assertEquals(listOf("app.revanced.android.gms", "app.revanced.android.c2dm.intent.REGISTER", "app.revanced.iid.TOKEN_REQUEST"),
            plan.texts.map { it.text })
        assertEquals(listOf(GmsCoreField("LX/3Ua;", "A01", "app.revanced.android.gms")), plan.fields)
    }

    @Test fun hushMessengersOwnClassesKeepGooglesNames() {
        val extension = fixtureClass("Lapp/hushmessenger/extension/Probe;", listOf(fixtureMethod(
            "Lapp/hushmessenger/extension/Probe;->A00()V", "const-string v0, \"com.google.android.gms\"\nreturn-void", 1)))
        val plan = planGmsCore(supportedClasses() + extension)
        assertTrue(plan.texts.none { it.method.definingClass.startsWith("Lapp/hushmessenger/") })
    }

    @Test fun refusesWhenACheckIsMissingOrDoubled() {
        val noAvailability = assertFailsWith<PatchException> { planGmsCore(listOf(providerClass(), registrationClass())) }
        assertContains(noAvailability.message!!, "availability check has 0 matches")
        val twoAvailability = assertFailsWith<PatchException> {
            planGmsCore(supportedClasses() + fixtureClass("LX/1qj;", listOf(availabilityMethod("LX/1qj;->A01(Landroid/content/Context;I)I"))))
        }
        assertContains(twoAvailability.message!!, "availability check has 2 matches")
        // Without the version metadata read it's some other method that names Play services.
        val other = assertFailsWith<PatchException> {
            planGmsCore(listOf(fixtureClass("LX/1qi;", listOf(availabilityMethod(version = "MetadataReader"))), providerClass(), registrationClass()))
        }
        assertContains(other.message!!, "availability check has 0 matches")
        val twoProviders = assertFailsWith<PatchException> { planGmsCore(supportedClasses() + providerClass("LX/btk;")) }
        assertContains(twoProviders.message!!, "framework provider has 2 matches")
        // With this as its only register, the answer would have nowhere to put the extension's reply.
        val noLocal = assertFailsWith<PatchException> {
            planGmsCore(listOf(fixtureClass("LX/1qi;", listOf(availabilityMethod())),
                providerClass(body = "const/4 v0, 0x1\nreturn v0", registers = 1), registrationClass()))
        }
        assertContains(noLocal.message!!, "framework provider has no local register")
    }

    @Test fun theAvailabilityCheckAnswersWhateverTheExtensionSaysAboutMicrog() {
        // A static check of four registers holds its Context in v2 (p0).
        val static = availabilityMethod().apply { answerFromMicroG() }
        assertAsksTheExtension(static.instructions(), contextRegister = 2)
        // Five registers with this, a Context and an int as parameters: this is v2 (p0) and the Context v3 (p1).
        val instance = availabilityMethod(flags = AccessFlags.PUBLIC.value, registers = 5).apply { answerFromMicroG() }
        assertAsksTheExtension(instance.instructions(), contextRegister = 3)
    }

    @Test fun theFrameworkProviderStepsAsideOnlyForMicrog() {
        val provider = providerClass().methods.single().apply { stepAsideForMicroG() }.instructions()
        assertEquals(Opcode.INVOKE_STATIC, provider[0].opcode)
        assertEquals(GMS_CORE_SIGNS_IN_THROUGH_MICROG, provider[0].called())
        assertEquals(Opcode.MOVE_RESULT to 0, provider[1].opcode to (provider[1] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.IF_EQZ to 0, provider[2].opcode to (provider[2] as OneRegisterInstruction).registerA)
        assertEquals(5, (provider[2] as BuilderOffsetInstruction).target.location.index, "the branch skips to the provider's own body")
        assertEquals(Opcode.CONST_4 to 0, provider[3].opcode to (provider[3] as OneRegisterInstruction).registerA)
        assertEquals(0, (provider[3] as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(Opcode.RETURN to 0, provider[4].opcode to (provider[4] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.SGET, provider[5].opcode, "the provider's own body is still there")
        assertEquals(14, provider.size)
    }

    /** Runs [check] over every method in the embedded release extension, R8 and all. */
    private fun withReleaseExtension(check: (List<com.android.tools.smali.dexlib2.iface.Method>) -> Unit) {
        val extension = Files.createTempFile("hush-gmscore-extension-", ".mpe")
        try {
            javaClass.classLoader.getResourceAsStream("extensions/messenger.mpe").use { input ->
                assertNotNull(input, "The embedded release extension must be built before patch tests")
                Files.copy(input, extension, StandardCopyOption.REPLACE_EXISTING)
            }
            val dex = DexFileFactory.loadDexContainer(extension.toFile(), Opcodes.forApi(35))
            check(dex.dexEntryNames.flatMap { dex.getEntry(it)!!.dexFile.classes }.flatMap { it.methods })
        } finally {
            Files.deleteIfExists(extension)
        }
    }

    @Test fun theExtensionCarriesTheMethodsTheChecksCall() = withReleaseExtension { methods ->
        for (reference in listOf(GMS_CORE_AVAILABILITY, GMS_CORE_SIGNS_IN_THROUGH_MICROG, GMS_CORE_TRUSTS_PUSH)) {
            val found = methods.filter { it.hookId() == reference }
            assertEquals(1, found.size, reference)
            assertTrue(AccessFlags.PUBLIC.isSet(found.single().accessFlags) && AccessFlags.STATIC.isSet(found.single().accessFlags),
                "$reference is public static, so Messenger's classes can call it")
        }
    }

    /** #173: the settings tell GmsCore support is in from a mark the patch flips, so it holds on a Root Mount's stock manifest. */
    @Test fun theExtensionsMarkSurvivesR8AndIsAskedFor() = withReleaseExtension { methods ->
        val mark = methods.single { it.hookId() == GMS_CORE_BUNDLED }
        assertEquals(listOf(Opcode.CONST_4, Opcode.RETURN), mark.implementation!!.instructions.map { it.opcode })
        assertEquals(0, (mark.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral, "false until patched")
        val callers = methods.filter { method -> method.implementation?.instructions?.any { it is ReferenceInstruction &&
            it.reference is MethodReference && it.called() == GMS_CORE_BUNDLED } == true }
        assertTrue(callers.isNotEmpty(), "R8 kept the calls, so the patched answer reaches the settings")
    }

    @Test fun thePatchFlipsTheMarkAndRefusesAnotherShape() {
        val mark = fixtureMethod(GMS_CORE_BUNDLED, "const/4 v0, 0x0\nreturn v0", 1).apply { markGmsCoreBundled() }.instructions()
        assertEquals(listOf(Opcode.CONST_4, Opcode.RETURN), mark.map { it.opcode })
        assertEquals(1, (mark[0] as NarrowLiteralInstruction).narrowLiteral)
        assertFailsWith<PatchException> {
            fixtureMethod(GMS_CORE_BUNDLED, "const/4 v0, 0x0\nconst/4 v0, 0x0\nreturn v0", 1).markGmsCoreBundled()
        }
        assertFailsWith<PatchException> {
            fixtureMethod("Lapp/hushmessenger/extension/GmsCore;->other()Z", "const/4 v0, 0x0\nreturn v0", 1).markGmsCoreBundled()
        }
    }

    /**
     * #423: the MicroG option starts on Morphe MicroG 8.0, which MicroG's stable releases are since 2026-12-25, and every
     * rewritten name and the extension's mark say app.morphe.
     */
    @Test fun theMicroGOptionStartsOnMorpheMicroGAndCarriesItThroughEveryEdit(@TempDir temporary: Path) {
        val gmsCore = GMS_CORE_BUNDLED.substringBefore("->")
        val flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value
        val mark = fixtureClass(gmsCore, listOf(fixtureMethod(GMS_CORE_BUNDLED, "const/4 v0, 0x0\nreturn v0", 1, flags),
            fixtureMethod(GMS_CORE_VENDOR_MARK, "const-string v0, \"$GMS_CORE_VENDOR\"\nreturn-object v0", 1, flags)))
        val classes = supportedClasses() + mark
        val option = gmsCoreSupportPatch.options[GMS_CORE_VENDOR_OPTION]
        option.reset()
        assertEquals(MORPHE_MICROG_VENDOR, option.value)
        try {
            withPatcherContext(lifecycleApk(temporary.resolve("input"), classes), temporary.resolve("work")) { _, context ->
                context.useClasses(classes.toSet())
                gmsCorePreflightPatch.execute(context)
                gmsCoreSupportPatch.execute(context)
                val texts = context.classDefBy("LX/3Ua;").methods.single().implementation!!.instructions
                    .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
                assertEquals(listOf("app.morphe.android.c2dm.intent.REGISTER", "app.morphe.iid.TOKEN_REQUEST"), texts)
                val vendor = context.classDefBy(gmsCore).methods.single { it.hookId() == GMS_CORE_VENDOR_MARK }
                    .implementation!!.instructions.first()
                assertEquals(MORPHE_MICROG_VENDOR, ((vendor as ReferenceInstruction).reference as StringReference).string)
            }
        } finally {
            option.reset()
        }
        // The manifest takes the same vendor, and one already pointed at either MicroG isn't rerouted again.
        val document = xml(MANIFEST)
        rerouteManifestToGmsCore(document, MORPHE_MICROG_VENDOR)
        val names = document.elements("*").flatMap { element -> (0 until element.attributes.length).map { element.attributes.item(it).nodeValue } }
        for (name in listOf("app.morphe.android.c2dm.permission.RECEIVE", "app.morphe.android.c2dm.intent.RECEIVE", "app.morphe.android.gms",
            "app.morphe.android.gms.SPOOFED_PACKAGE_SIGNATURE")) assertContains(names, name)
        assertTrue(names.none { it.startsWith("app.revanced.") }, document.text())
        assertContains(assertFailsWith<PatchException> {
            rerouteManifestToGmsCore(xml(MANIFEST.replace("com.facebook.katana", "app.morphe.android.gms")))
        }.message!!, "already names app.morphe.android.gms")
    }

    /** The check opens by asking the extension about microG-RE with its Context and returning that answer. */
    private fun assertAsksTheExtension(answered: List<Instruction>, contextRegister: Int) {
        assertEquals(Opcode.INVOKE_STATIC_RANGE, answered[0].opcode)
        val call = answered[0] as RegisterRangeInstruction
        assertEquals(contextRegister to 1, call.startRegister to call.registerCount, "the call takes the Context register alone")
        assertEquals(GMS_CORE_AVAILABILITY, answered[0].called())
        assertEquals(Opcode.MOVE_RESULT to contextRegister, answered[1].opcode to (answered[1] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.RETURN to contextRegister, answered[2].opcode to (answered[2] as OneRegisterInstruction).registerA)
    }

    private fun MutableMethod.instructions(): List<Instruction> = implementation!!.instructions.toList()

    private fun Instruction.called() = ((this as ReferenceInstruction).reference as MethodReference).let {
        "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}"
    }

    /**
     * #423: a push token works only with the MicroG install that gave it out, so Firebase's token cache saves and checks
     * its version through the extension, which adds MicroG's install time. No index or register moves.
     */
    @Test fun firebasesTokenCacheAsksTheExtensionWhichMicroGGaveTheToken(@TempDir temporary: Path) {
        val plan = planGmsCore(supportedClasses())
        assertEquals(listOf(0, 1, 2), plan.tokenSave.registers)
        assertEquals(listOf("$INSTANCE_ID->A0A" to listOf(1, 0)),
            plan.tokenChecks.map { "${it.method.definingClass}->${it.method.name}" to it.registers })
        val mark = fixtureClass(GMS_CORE_BUNDLED.substringBefore("->"), listOf(fixtureMethod(GMS_CORE_BUNDLED, "const/4 v0, 0x0\nreturn v0", 1,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)))
        val classes = supportedClasses() + mark
        val option = gmsCoreSupportPatch.options[GMS_CORE_VENDOR_OPTION]
        gmsCoreSupportPatch.options.set(GMS_CORE_VENDOR_OPTION, GMS_CORE_VENDOR)
        try {
            withPatcherContext(lifecycleApk(temporary.resolve("input"), classes), temporary.resolve("work")) { _, context ->
                context.useClasses(classes.toSet())
                gmsCorePreflightPatch.execute(context)
                gmsCoreSupportPatch.execute(context)
                val save = context.classDefBy("LX/5Fy;").methods.single().implementation!!.instructions.toList()
                val check = context.classDefBy(INSTANCE_ID).methods.single { it.name == "A0A" }.implementation!!.instructions.toList()
                assertEquals(7, save.size)
                assertEquals(GMS_CORE_PUT_TOKEN_VERSION to listOf(0, 1, 2), save[plan.tokenSave.index].called() to save[plan.tokenSave.index].invokeArgs())
                assertEquals(GMS_CORE_TOKEN_VERSION_CURRENT to listOf(1, 0), check[2].called() to check[2].invokeArgs())
                assertEquals(Opcode.MOVE_RESULT, check[3].opcode)
            }
        } finally {
            option.reset()
        }
        // Without the load, nothing names the token class, so the plan refuses.
        assertContains(assertFailsWith<PatchException> { planGmsCore(supportedClasses().filter { it.type != INSTANCE_ID }) }.message!!,
            "push token load has 0 matches")
    }

    @Test fun refusesWhenMessengerStopsAskingForATokenTheOldWay() {
        for (gone in listOf("com.google.android.c2dm.intent.REGISTER", "com.google.iid.TOKEN_REQUEST")) {
            val classes = listOf(fixtureClass("LX/1qi;", listOf(availabilityMethod())), providerClass(),
                registrationClass(texts = listOf("com.google.android.c2dm.intent.REGISTER", "com.google.iid.TOKEN_REQUEST") - gone))
            assertContains(assertFailsWith<PatchException> { planGmsCore(classes) }.message!!, "no longer names $gone")
        }
    }

    @Test fun manifestSendsCloudMessagingToMicrogAndNamesMessengersCertificate() {
        val document = xml(MANIFEST)
        rerouteManifestToGmsCore(document)
        val names = document.elements("*").flatMap { element -> (0 until element.attributes.length).map { element.attributes.item(it).nodeValue } }
        assertTrue(names.none { it.startsWith("com.google.android.c2dm.") }, document.text())
        assertContains(names, "app.revanced.android.c2dm.permission.RECEIVE")
        assertContains(names, "app.revanced.android.c2dm.permission.SEND")
        assertContains(names, "app.revanced.android.c2dm.intent.RECEIVE")
        // Only Cloud Messaging's names move in the manifest: microG-RE reads the version key and AD_ID as Google's.
        assertContains(names, "com.google.android.gms.version")
        assertContains(names, "com.google.android.gms.permission.AD_ID")
        assertEquals(listOf("com.facebook.katana", GMS_CORE_PACKAGE),
            document.elements("queries").single().let { q -> document.elements("package").filter { it.parentNode === q } }.map { it.getAttribute("android:name") })
        val spoof = document.elements("meta-data").single { it.getAttribute("android:name") == SPOOFED_SIGNATURE_METADATA }
        assertEquals("8a3c4b262d721acd49a4bf97d5213199c86fa2b9", spoof.getAttribute("android:value"))
        assertEquals("application", (spoof.parentNode as Element).tagName)
    }

    @Test fun aManifestWithoutQueriesGetsOneBeforeTheApplication() {
        val document = xml(MANIFEST.replace("""<queries><package android:name="com.facebook.katana"/></queries>""", ""))
        rerouteManifestToGmsCore(document)
        val queries = document.elements("queries").single()
        assertEquals("application", (queries.nextSibling as Element).tagName)
        assertEquals(GMS_CORE_PACKAGE, (queries.firstChild as Element).getAttribute("android:name"))
    }

    @Test fun manifestRefusesUnchangedWhenItCantBeRerouted() {
        val cases = mapOf(
            "doesn't ask for Cloud Messaging's receive permission" to MANIFEST.replace(
                """<uses-permission android:name="com.google.android.c2dm.permission.RECEIVE"/>""", ""),
            "already names app.revanced.android.gms" to MANIFEST.replace("com.facebook.katana", GMS_CORE_PACKAGE),
            "already names $SPOOFED_SIGNATURE_METADATA" to MANIFEST.replace("<application>",
                """<application><meta-data android:name="$SPOOFED_SIGNATURE_METADATA" android:value="00"/>"""),
            "already names app.revanced.android.c2dm.intent.RECEIVE" to MANIFEST.replace(
                "</intent-filter>", """<action android:name="app.revanced.android.c2dm.intent.RECEIVE"/></intent-filter>"""),
        )
        for ((reason, text) in cases) {
            val document = xml(text)
            val before = document.text()
            assertContains(assertFailsWith<PatchException> { rerouteManifestToGmsCore(document) }.message!!, reason)
            assertEquals(before, document.text(), reason)
        }
    }

    /**
     * Every supported stock build has exactly one of each check and still asks for a token both ways, and its push
     * receiver takes the extension's answer right before the certificate load, with a yes landing on the delivering call.
     */
    @Tag("native") @Test fun everyStockBuildPlansTheSameReroute() {
        val apks = stockApksByCode().values
        val problems = mutableListOf<String>()
        for (apk in apks) {
            val classes = StockFixtureCache.classes(apk)
            val plan = runCatching { planGmsCore(classes) }.getOrElse { problems += "${apk.fileName}: ${it.message}"; continue }
            val rewritten = plan.texts.map { it.text }.toSet()
            for (text in GMS_CORE_REQUIRED_TEXTS) if (gmsCoreText(text) !in rewritten) problems += "${apk.fileName}: $text kept"
            val trust = plan.pushTrust
            val context = trust.method.implementation!!.registerCount - 2
            val code = MutableMethod(trust.method).apply { trustMicroGPushes(trust) }.instructions()
            val call = code[trust.certificates] as? RegisterRangeInstruction
            val yes = code[trust.certificates + 2] as? BuilderOffsetInstruction
            if (call == null || call.called() != GMS_CORE_TRUSTS_PUSH || call.startRegister != context || call.registerCount != 1 ||
                yes == null || yes.opcode != Opcode.IF_NEZ || yes.target.location.index != trust.deliver + 3 ||
                code[trust.deliver + 3].opcode != Opcode.INVOKE_SUPER || code[trust.certificates + 3].opcode != Opcode.SGET_OBJECT
            ) problems += "${apk.fileName}: the push receiver's answer didn't go in as planned"
        }
        assertEquals(emptyList(), problems)
    }

    /**
     * The certificate microG-RE shows Google is the first of Messenger's signing lineage. 585 carries only v3 and v3.1
     * signatures, so the certificates are read out of the APK signing block: the oldest of them is the one pinned.
     * 589's 347826175 is signed with v2 alone, by that same first certificate, so it carries just the one.
     */
    @Tag("native") @Test fun everyStockBuildIsSignedFirstWithThePinnedCertificate() {
        val apks = stockApksByCode().values
        for (apk in apks) {
            val certificates = signingBlockCertificates(apk)
            assertTrue(certificates.isNotEmpty(), "${apk.fileName}: no certificates")
            val oldest = certificates.minBy { it.notBefore }
            assertEquals(MESSENGER_CERTIFICATE_SHA1, sha1(oldest), "${apk.fileName}: ${oldest.subjectX500Principal}")
        }
    }

    private fun sha1(certificate: X509Certificate) = MessageDigest.getInstance("SHA-1").digest(certificate.encoded).joinToString("") { "%02x".format(it) }

    /** Every DER certificate in the APK signing block, the block that sits right before the central directory. */
    private fun signingBlockCertificates(apk: Path): List<X509Certificate> = RandomAccessFile(apk.toFile(), "r").use { file ->
        val tailSize = minOf(file.length(), 65_557L).toInt()
        val tail = ByteArray(tailSize).also { file.seek(file.length() - tailSize); file.readFully(it) }
        val eocd = (tailSize - 22 downTo 0).first { ByteBuffer.wrap(tail, it, 4).order(ByteOrder.LITTLE_ENDIAN).int == 0x06054b50 }
        val centralDirectory = ByteBuffer.wrap(tail, eocd + 16, 4).order(ByteOrder.LITTLE_ENDIAN).int.toLong() and 0xffffffffL
        val footer = ByteArray(24).also { file.seek(centralDirectory - 24); file.readFully(it) }
        assertEquals("APK Sig Block 42", String(footer, 8, 16, Charsets.US_ASCII))
        val size = ByteBuffer.wrap(footer, 0, 8).order(ByteOrder.LITTLE_ENDIAN).long
        val block = ByteArray(size.toInt()).also { file.seek(centralDirectory - size); file.readFully(it) }
        val factory = CertificateFactory.getInstance("X.509")
        val found = linkedMapOf<String, X509Certificate>()
        for (start in 0 until block.size - 4) {
            if (block[start] != 0x30.toByte() || block[start + 1] != 0x82.toByte()) continue
            val length = 4 + ((block[start + 2].toInt() and 0xff) shl 8 or (block[start + 3].toInt() and 0xff))
            if (start + length > block.size) continue
            val certificate = runCatching {
                factory.generateCertificate(ByteArrayInputStream(block, start, length)) as X509Certificate
            }.getOrNull() ?: continue
            found.putIfAbsent(sha1(certificate), certificate)
        }
        found.values.toList()
    }
}
