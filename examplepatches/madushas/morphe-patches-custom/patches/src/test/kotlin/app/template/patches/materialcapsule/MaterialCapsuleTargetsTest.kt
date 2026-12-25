package app.template.patches.materialcapsule

import app.template.patches.shared.Constants.MATERIAL_CAPSULE_COMPATIBILITY
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/**
 * Fail-closed anchors for Material Capsule (`com.pryshedko.mtisland`).
 *
 * The class names in this app are R8-generated and reshuffle every release, so
 * every anchor below is either a **string literal** (the Cipher transformation,
 * the Play product IDs) or a **shape** (field/parameter types, method name and
 * descriptor). A drifting anchor must fail the build with a re-audit message —
 * it must never silently patch the wrong method.
 *
 * The fixture-anchored half of this suite only runs when the decoded base APK is
 * supplied: `MATERIAL_CAPSULE_DECODED=<apktool-dir> ./gradlew :patches:test`.
 * It re-verifies every anchor the patch sources actually use against a real
 * fixture, per the project rule "never trust archived session notes".
 */
class MaterialCapsuleTargetsTest {

    // ------------------------------------------------------------------
    // Compatibility: 20.5 must be a declared target (and 17.3 kept).
    // ------------------------------------------------------------------

    @Test
    fun `compatibility declares 20_5 with version code 205`() {
        val target = MATERIAL_CAPSULE_COMPATIBILITY.targets.firstOrNull { it.version == "20.5" }
        assertNotNull(
            "20.5 missing from Material Capsule targets " +
                "(${MATERIAL_CAPSULE_COMPATIBILITY.targets.map { it.version }})",
            target,
        )
        // The XAPK ships config.arm64_v8a and config.armeabi_v7a native splits.
        assertEquals(205, target!!.versionCodes?.get(app.morphe.patcher.patch.SupportedAbi.ARM64_V8A))
        assertEquals(205, target.versionCodes?.get(app.morphe.patcher.patch.SupportedAbi.ARMEABI_V7A))
        assertEquals(32, target.minSdk)
    }

    @Test
    fun `compatibility declares 20_9 with version code 209`() {
        val target = MATERIAL_CAPSULE_COMPATIBILITY.targets.firstOrNull { it.version == "20.9" }
        assertNotNull(
            "20.9 missing from Material Capsule targets " +
                "(${MATERIAL_CAPSULE_COMPATIBILITY.targets.map { it.version }})",
            target,
        )
        // The 20.9 XAPK ships config.arm64_v8a and config.armeabi_v7a like 20.5.
        assertEquals(209, target!!.versionCodes?.get(app.morphe.patcher.patch.SupportedAbi.ARM64_V8A))
        assertEquals(209, target.versionCodes?.get(app.morphe.patcher.patch.SupportedAbi.ARMEABI_V7A))
        assertEquals(32, target.minSdk)
    }

    @Test
    fun `compatibility keeps 17_3 supported`() {
        val target = MATERIAL_CAPSULE_COMPATIBILITY.targets.firstOrNull { it.version == "17.3" }
        assertNotNull(
            "17.3 dropped from Material Capsule targets " +
                "(${MATERIAL_CAPSULE_COMPATIBILITY.targets.map { it.version }})",
            target,
        )
        assertEquals(173, target!!.versionCodes?.get(app.morphe.patcher.patch.SupportedAbi.ARM64_V8A))
    }

    @Test
    fun `compatibility pins the play signing certificate`() {
        assertTrue(
            "Material Capsule signature pin missing",
            MATERIAL_CAPSULE_COMPATIBILITY.signatures.orEmpty().contains(
                "63e05db5ac02a4147a134b5209edca396cce8c46a9edb09b3173d3d5c821341e",
            ),
        )
    }

    // ------------------------------------------------------------------
    // Fingerprint definitions: string-anchored, no class-name dependence.
    // ------------------------------------------------------------------

    private fun stringFilters(f: app.morphe.patcher.Fingerprint): List<String> =
        f.filters.orEmpty().filterIsInstance<app.morphe.patcher.StringFilter>()
            .map { it.string.invoke() }

    @Test
    fun `pro store fingerprint is string anchored on the cipher transformation`() {
        val filters = stringFilters(ProStoreDecryptFingerprint)
        assertTrue(
            "ProStoreDecryptFingerprint lost its AES/CBC/PKCS7Padding anchor — re-audit " +
                "docs/materialcapsule.md (Premium mechanism)",
            filters.any { it.contains("AES/CBC/PKCS7Padding") },
        )
    }

    @Test
    fun `billing fingerprint requires both ordered product id literals`() {
        val filters = stringFilters(BillingProductsFingerprint)
        assertEquals(
            "BillingProductsFingerprint lost an ordered product-ID anchor — re-audit " +
                "docs/materialcapsule.md (Premium mechanism)",
            2,
            filters.size,
        )
        assertTrue(
            "BillingProductsFingerprint lost sku_five_dollars — re-audit docs/materialcapsule.md",
            filters[0].contains("sku_five_dollars"),
        )
        assertTrue(
            "BillingProductsFingerprint lost sku_one_dollar_with_trial — re-audit " +
                "docs/materialcapsule.md",
            filters[1].contains("sku_one_dollar_with_trial"),
        )
    }

    // ------------------------------------------------------------------
    // Fixture verification (opt-in): decode the XAPK and point this at it.
    // ------------------------------------------------------------------

    private val decoded: File? = System.getenv("MATERIAL_CAPSULE_DECODED")
        ?.let { File(it) }
        ?.takeIf { it.isDirectory }

    private fun smaliFiles(dir: File): List<File> =
        dir.walkTopDown().filter { it.isFile && it.extension == "smali" }.toList()

    /** Split a smali file into (class header, [(method header, method body)]). */
    private fun parseSmali(file: File): Triple<String, String, List<Pair<String, String>>> {
        val text = file.readText()
        val classType = Regex("""^\.class [^\n]*?(L[a-zA-Z0-9/${'$'}_/-]+;)\s*$""", RegexOption.MULTILINE)
            .find(text)?.groupValues?.get(1) ?: error("no class decl in ${file.name}")
        val superClass = Regex("""^\.super (L[a-zA-Z0-9/${'$'}_/-]+;)""", RegexOption.MULTILINE)
            .find(text)?.groupValues?.get(1) ?: ""
        val methods = Regex("""(?m)^(\.method .+?)$(.*?)^\.end method""", RegexOption.DOT_MATCHES_ALL)
            .findAll(text)
            .map { it.groupValues[1] to it.groupValues[2] }
            .toList()
        return Triple(classType, superClass, methods)
    }

    @Test
    fun `fixture keeps every pro store anchor`() {
        assumeTrue("MATERIAL_CAPSULE_DECODED not set — fixture verification skipped", decoded != null)
        val dir = decoded!!

        // ── 1. The secure pro store: its AES/CBC/PKCS7Padding decrypt helper ────
        var storeType: String? = null
        for (file in smaliFiles(dir)) {
            val (type, _, methods) = parseSmali(file)
            val decrypt = methods.firstOrNull { (header, body) ->
                header.contains("a(Ljava/lang/String;Ljavax/crypto/SecretKey;)Ljava/lang/String;") &&
                    body.contains("AES/CBC/PKCS7Padding")
            }
            if (decrypt != null) {
                storeType = type
                break
            }
        }
        assertNotNull(
            "ProStoreDecryptFingerprint anchor moved: no " +
                "(String, SecretKey)String method containing AES/CBC/PKCS7Padding — " +
                "re-audit docs/materialcapsule.md",
            storeType,
        )

        // The one-shot pro read the patch forces to TRUE: c(Continuation)Object.
        val storeFile = smaliFiles(dir).first { file -> parseSmali(file).first == storeType }
        val (_, _, storeMethods) = parseSmali(storeFile)
        val oneShot = storeMethods.filter { (header, _) ->
            Regex("""\bc\(L[a-zA-Z0-9/${'$'}_/-]+;\)Ljava/lang/Object;$""").containsMatchIn(header)
        }
        assertEquals(
            "Store $storeType has no c(Continuation)Object one-shot read (MockProPatch step 1) " +
                "— re-audit docs/materialcapsule.md",
            1,
            oneShot.size,
        )
    }

    @Test
    fun `fixture keeps exactly one pro flow source`() {
        assumeTrue("MATERIAL_CAPSULE_DECODED not set — fixture verification skipped", decoded != null)
        val dir = decoded!!

        val storeType = run {
            var found: String? = null
            for (file in smaliFiles(dir)) {
                val (type, _, methods) = parseSmali(file)
                if (methods.any { (h, b) ->
                        h.contains("a(Ljava/lang/String;Ljavax/crypto/SecretKey;)Ljava/lang/String;") &&
                            b.contains("AES/CBC/PKCS7Padding")
                    }) { found = type; break }
            }
            assertNotNull(
                "pro store class not found (flow-source scan depends on it)",
                found,
            )
            found!!
        }

        // Interface set: a FlowCollector-style interface is abstract and exposes
        // exactly one (Object, Continuation)Object method.
        val collectorInterfaces = smaliFiles(dir).mapNotNull { file ->
            val (type, _, methods) = parseSmali(file)
            val text = file.readText()
            if (!text.contains(".class public interface")) return@mapNotNull null
            val hasAbstract2Arg = methods.any { (header, _) ->
                Regex("""abstract \w+\(Ljava/lang/Object;L[a-zA-Z0-9/${'$'}_/-]+;\)Ljava/lang/Object;""")
                    .containsMatchIn(header)
            }
            if (hasAbstract2Arg) type else null
        }.toSet()

        // The flow source: holds a field of the store type and collects through
        // a (collector-interface, Continuation)Object method — the exact scan
        // MockProPatch runs. a42.a in the 20.5 fixture.
        val flowClasses = smaliFiles(dir).filter { file ->
            val (type, _, methods) = parseSmali(file)
            val holdsStore = file.readText()
                .lines()
                .any { it.startsWith(".field") && it.contains(":" + storeType) }
            if (!holdsStore) return@filter false
            methods.any { (header, _) ->
                Regex("""\w+\((L[a-zA-Z0-9/${'$'}_/-]+;)L[a-zA-Z0-9/${'$'}_/-]+;\)Ljava/lang/Object;$""")
                    .find(header)
                    ?.let { it.groupValues[1] in collectorInterfaces }
                    ?: false
            }
        }
        assertEquals(
            "pro flow source not unique: ${flowClasses.map { parseSmali(it).first }} — " +
                "MockProPatch step 2 would pick an arbitrary one; re-audit " +
                "docs/materialcapsule.md",
            1,
            flowClasses.size,
        )
        val collect = parseSmali(flowClasses.single()).let { (_, _, methods) ->
            methods.first { (header, _) ->
                Regex("""\w+\((L[a-zA-Z0-9/${'$'}_/-]+;)L[a-zA-Z0-9/${'$'}_/-]+;\)Ljava/lang/Object;$""")
                    .find(header)
                    ?.let { it.groupValues[1] in collectorInterfaces }
                    ?: false
            }
        }
        val locals = Regex("""\.locals (\d+)""")
            .find(collect.second)!!.groupValues[1].toInt()
        assertTrue(
            "flow source register frame has no free v0 for the injected smali — " +
                "re-audit docs/materialcapsule.md",
            locals >= 1,
        )
    }

    @Test
    fun `fixture keeps the billing purchase predicate`() {
        assumeTrue("MATERIAL_CAPSULE_DECODED not set — fixture verification skipped", decoded != null)
        val dir = decoded!!

        var billingType: String? = null
        for (file in smaliFiles(dir)) {
            val (type, _, methods) = parseSmali(file)
            val hit = methods.firstOrNull { (header, body) ->
                header.contains("constructor <init>") &&
                    body.contains("sku_five_dollars") &&
                    body.contains("sku_one_dollar_with_trial")
            }
            if (hit != null) { billingType = type; break }
        }
        assertNotNull(
            "BillingProductsFingerprint anchor moved: no constructor holds both " +
                "sku_five_dollars and sku_one_dollar_with_trial — re-audit " +
                "docs/materialcapsule.md",
            billingType,
        )

        val billingFile = smaliFiles(dir).first { parseSmali(it).first == billingType }
        val (_, _, methods) = parseSmali(billingFile)
        val predicate = methods.filter { (header, _) ->
            Regex("""\bb\(${Regex(billingType!!)}L[a-zA-Z0-9/${'$'}_/-]+;\)Ljava/lang/Object;$""")
                .containsMatchIn(header)
        }
        assertEquals(
            "billing class $billingType lost its static b(...) purchase predicate " +
                "(MockProPatch step 3) — re-audit docs/materialcapsule.md",
            1,
            predicate.size,
        )
    }

    @Test
    fun `fixture keeps the pairip license client anchors`() {
        assumeTrue("MATERIAL_CAPSULE_DECODED not set — fixture verification skipped", decoded != null)
        val dir = decoded!!
        val pairip = File(dir, "smali/com/pairip/licensecheck/LicenseClient.smali")
        assertTrue("LicenseClient.smali missing — PairIP shape changed", pairip.isFile)
        val clientText = pairip.readText()
        for (anchor in listOf(
            "checkLicense(Landroid/content/Context;)V",
            "initializeLicenseCheck()V",
            "processResponse(ILandroid/os/Bundle;)V",
            "startPaywallActivity(Landroid/app/PendingIntent;)V",
            "licenseCheckState:Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;",
        )) {
            assertTrue(
                "LicenseClient lost anchor: $anchor — re-audit PairIp.kt + " +
                    "docs/materialcapsule.md",
                clientText.contains(anchor),
            )
        }

        // The real Application class the manifest patch restores.
        val app = File(dir, "smali/com/pairip/application/Application.smali")
        assertTrue("com.pairip.application.Application missing", app.isFile)
        assertTrue(
            "com.pairip.application.Application no longer subclasses the real App — " +
                "pairIPManifestPatch(\"com.pryshedko.mtisland.App\") would break",
            app.readText().contains(".super Lcom/pryshedko/mtisland/App;"),
        )

        // License-check-only variant: no DEX VM to gut, no native core.
        assertFalse("VMRunner appeared — pairip is no longer license-check-only",
            File(dir, "smali/com/pairip/VMRunner.smali").isFile)
        assertFalse("SignatureCheck appeared — pairip is no longer license-check-only",
            File(dir, "smali/com/pairip/SignatureCheck.smali").isFile)
    }

    @Test
    fun `fixture ships no pairipcore native library`() {
        assumeTrue("MATERIAL_CAPSULE_DECODED not set — fixture verification skipped", decoded != null)
        val dir = decoded!!
        val natives = File(dir.parentFile, "com.pryshedko.mtisland.apk")
        // The splits carry the four androidx .so files only; check the base APK
        // and both ABI splits when present next to the decoded directory.
        val candidates = listOf(natives) + listOf(
            File(dir.parentFile, "config.arm64_v8a.apk"),
            File(dir.parentFile, "config.armeabi_v7a.apk"),
        ).filter { it.isFile }
        for (apk in candidates) {
            val listing = ProcessBuilder("unzip", "-l", apk.absolutePath)
                .redirectErrorStream(true)
                .start()
                .inputStream
                .bufferedReader()
                .readText()
            assertFalse(
                "${apk.name} ships a pairipcore native library — the " +
                    "license-check-only finding in docs/materialcapsule.md drifted",
                listing.contains("libpairipcore"),
            )
        }
    }
}