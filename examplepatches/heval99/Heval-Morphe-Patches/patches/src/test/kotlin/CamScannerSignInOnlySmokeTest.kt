import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

private const val CS_PKG = "com.intsig.camscanner"
private const val CS_MAIN_ACTIVITY = "Lcom/intsig/camscanner/mainmenu/mainactivity/MainActivity;"
private const val CS_SIGN_IN_START = "com.google.android.gms.auth.api.signin.service.START"
private const val CS_GOOGLE_SIGN_IN = "com.google.android.gms.auth.GOOGLE_SIGN_IN"
private const val CS_GOOGLE_GMS = "com.google.android.gms"
private const val CS_GMS_EXTENSION = "Lapp/template/extension/gmscore/GmsCoreSupport;"

// "GmsCore support" with its "signInOnly" option on: only the legacy Google sign-in (its client and
// its sign-in screen) goes to MicroG RE; push (FCM) and every other Google Play services client stay
// on the real one.
class CamScannerSignInOnlySmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun ClassDef.constStrings(): List<String> =
        methods.flatMap { m -> m.instructions().mapNotNull { it.stringRef() } }

    private fun List<ClassDef>.methodsHolding(value: String) =
        flatMap { cls -> cls.methods.filter { m -> m.instructions().any { it.stringRef() == value } }.map { cls.type to it.name } }

    private val microG = { value: String -> value.replace("com.google", "app.morphe") }

    @Test
    fun `GmsCore support in sign-in-only mode routes only Google sign-in`() {
        val root = repoRoot()
        val apk = File(root, "apks/camscanner/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = CS_PKG,
            version = "7.31.5.2612090000",
            patchNames = setOf("GmsCore support"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            versionCode = 73151,
            options = mapOf("GmsCore support" to mapOf("signInOnly" to true)),
        )
        val stock = patchedApkClasses(apk)
        val byType = classes.associateBy { it.type }

        // 1. The launcher's onCreate starts with the sign-in-only entry point.
        assertTrue(CS_GMS_EXTENSION in byType, "gmscore extension not merged")
        assertExtensionFindsMicroG(byType.getValue(CS_GMS_EXTENSION))
        val first = byType.getValue(CS_MAIN_ACTIVITY).method("onCreate", listOf("Landroid/os/Bundle;")).instructions().first()
        val call = (first as? ReferenceInstruction)?.reference as? MethodReference
        assertTrue(
            first.opcode == Opcode.INVOKE_STATIC_RANGE && call?.definingClass == CS_GMS_EXTENSION &&
                call.name == "checkGmsCoreSignInOnly",
            "MainActivity.onCreate does not start with checkGmsCoreSignInOnly(p0); got ${first.opcode} $call",
        )

        // 2. Manifest: push stays on Google Play services, MicroG RE meta-data is there, package unchanged.
        val manifestFile = workDir.walkTopDown()
            .firstOrNull { it.name == "AndroidManifest.xml" && it.readText().contains("SPOOFED_PACKAGE_NAME") }
            ?: error("no decoded AndroidManifest.xml with the MicroG meta-data under $workDir")
        val manifestText = manifestFile.readText()
        val manifest = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifestFile).documentElement
        assertEquals(CS_PKG, manifest.getAttribute("package"))
        assertTrue("com.google.android.c2dm.permission.RECEIVE" in manifestText, "c2dm RECEIVE permission was renamed")
        assertTrue("app.morphe.android.c2dm" !in manifestText && "app.revanced.android.c2dm" !in manifestText, "a c2dm manifest entry points at MicroG")
        val metaData = manifest.children("meta-data").associate { it.getAttribute("android:name") to it.getAttribute("android:value") }
        assertEquals(CS_PKG, metaData["$MICROG_PACKAGE.SPOOFED_PACKAGE_NAME"])
        assertEquals(MICROG_PACKAGE, metaData["app.revanced.MICROG_PACKAGE_NAME"])
        val queried = manifest.children("queries").flatMap { it.children("package") }.map { it.getAttribute("android:name") }
        assertTrue(
            queried.containsAll(listOf(MICROG_PACKAGE, OLD_MICROG_PACKAGE, CS_GOOGLE_GMS)),
            "<queries> misses a MicroG package or $CS_GOOGLE_GMS: $queried",
        )
        assertEquals("3573b53feb45b6bc34f56abcae5584c0071df854", metaData["$MICROG_PACKAGE.SPOOFED_PACKAGE_SIGNATURE"])

        // 3. The sign-in client: its action names MicroG RE, its start-service package answers
        // MicroG RE and its dynamic lookup is off.
        val clients = classes.filter { microG(CS_SIGN_IN_START) in it.constStrings() }
        assertEquals(1, clients.size, "classes holding the MicroG sign-in action: ${clients.map { it.type }}")
        val client = clients.single()
        assertTrue(client.constStrings().none { it == CS_SIGN_IN_START }, "the sign-in action still names Google Play services")
        val packageOverrides = client.methods.filter { m ->
            m.parameterTypes.isEmpty() && m.returnType == "Ljava/lang/String;" &&
                m.instructions().firstOrNull()?.stringRef() == MICROG_PACKAGE &&
                m.instructions().getOrNull(1)?.opcode == Opcode.RETURN_OBJECT
        }
        assertEquals(1, packageOverrides.size, "${client.type}: start-service package overrides ${client.methods.map { it.name }}")
        val lookupOverrides = client.methods.filter { m ->
            m.parameterTypes.isEmpty() && m.returnType == "Z" &&
                (m.instructions().firstOrNull() as? NarrowLiteralInstruction)?.narrowLiteral == 0 &&
                m.instructions().getOrNull(1)?.opcode == Opcode.RETURN
        }
        assertEquals(1, lookupOverrides.size, "${client.type}: dynamic-lookup overrides")

        // 4. The sign-in screen's action names MicroG RE everywhere.
        val signInScreen = classes.methodsHolding(microG(CS_GOOGLE_SIGN_IN))
        assertTrue(signInScreen.isNotEmpty(), "no method reads ${microG(CS_GOOGLE_SIGN_IN)}")
        assertTrue(classes.methodsHolding(CS_GOOGLE_SIGN_IN).isEmpty(), "$CS_GOOGLE_SIGN_IN still names Google Play services")

        // 5. The rewrite stays inside the scope: every "com.google.android.gms" constant that moved
        // was in the sign-in client or a sign-in screen class, and push keeps its c2dm strings.
        val scopeTypes = (signInScreen.map { it.first } + client.type).toSet()
        val gone = stock.methodsHolding(CS_GOOGLE_GMS).toSet() - classes.methodsHolding(CS_GOOGLE_GMS).toSet()
        assertTrue(gone.all { it.first in scopeTypes }, "out-of-scope $CS_GOOGLE_GMS holders rewritten: ${gone.filter { it.first !in scopeTypes }}")
        val c2dm = "com.google.android.c2dm.intent.REGISTER"
        assertTrue(stock.methodsHolding(c2dm).isNotEmpty(), "stock has no c2dm REGISTER constant: wrong anchor")
        assertEquals(stock.methodsHolding(c2dm), classes.methodsHolding(c2dm), "c2dm REGISTER holders changed")

        // 6. "GmsCore support" alone brings both spoofs along, like CamScanner's other patches (#287).
        assertSpoofSignature(
            classes,
            CS_PKG,
            "3573b53feb45b6bc34f56abcae5584c0071df854",
            "Lcom/intsig/camscanner/launch/CsApplication;",
        )
        assertInstallSourceSpoofed(classes, "com.android.vending")
    }
}
