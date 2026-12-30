package app.bbcpatches

import app.bbcpatches.patches.appearance.themeLoadingSurface
import app.bbcpatches.patches.content.removeAds
import app.bbcpatches.patches.content.hideSubscriptionPrompts
import app.bbcpatches.patches.content.disableVideoAutoplay
import app.bbcpatches.patches.privacy.disableOptimizelyReporting
import app.bbcpatches.shared.BBC_BUNDLE
import app.bbcpatches.shared.LIVE_EXTENSION
import app.bbcpatches.extension.BbcAnalyticsPrivacy
import app.bbcpatches.extension.BbcTrackingPolicy
import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkUtils.applyTo
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.loadPatchesFromJar
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile
import org.w3c.dom.Element

class BbcSubscriptionPromptsTest {
    @TempDir
    lateinit var workDir: File

    private val apk = File("apks/bbcnews/base.apk")

    private fun readBundle(file: File): ByteArray = ZipFile(file).use { zip ->
        zip.getInputStream(zip.getEntry(BBC_BUNDLE) ?: error("$BBC_BUNDLE missing from $file"))
            .use { it.readBytes() }
    }

    private fun dexClass(file: File, type: String): ClassDef {
        val container = DexFileFactory.loadDexContainer(file, Opcodes.getDefault())
        for (entry in container.dexEntryNames) {
            container.getEntry(entry)!!.dexFile.classes.firstOrNull { it.type == type }?.let { return it }
        }
        error("$type missing from $file")
    }

    private fun assertWebViewFeatures(output: File, ads: Boolean, theme: Boolean, prompts: Boolean, tracking: Boolean) {
        val extension = dexClass(output, LIVE_EXTENSION)
        for ((method, enabled) in listOf("adsEnabled" to ads, "themeEnabled" to theme, "promptsEnabled" to prompts)) {
            val stub = extension.methods.single { it.name == method }
            val literal = stub.implementation!!.instructions.first() as NarrowLiteralInstruction
            assertEquals(if (enabled) 1 else 0, literal.narrowLiteral, method)
        }
        val originalConstructors = dexClass(apk, "Lcom/reactnativecommunity/webview/RNCWebView;").methods
            .filter { it.name == "<init>" }
        val patchedConstructors = dexClass(output, "Lcom/reactnativecommunity/webview/RNCWebView;").methods
            .filter { it.name == "<init>" }
        for (original in originalConstructors) {
            val patched = patchedConstructors.single { it.parameterTypes == original.parameterTypes }
                .implementation!!.instructions.toList()
            val hook = "$LIVE_EXTENSION->onViewCreated(Landroid/webkit/WebView;)V"
            val hooks = patched.filter { (it as? ReferenceInstruction)?.reference?.toString() == hook }
            val instructions = original.implementation!!.instructions.toList()
            assertEquals(instructions.count { it.opcode == Opcode.RETURN_VOID }, hooks.size)
            assertEquals(
                instructions.map { it.opcode to (it as? ReferenceInstruction)?.reference?.toString() },
                patched.filterNot { it in hooks }
                    .map { it.opcode to (it as? ReferenceInstruction)?.reference?.toString() },
                "Existing WebView constructor behavior changed",
            )
        }
        for ((type, method, hook) in listOf(
            Triple("Lcom/reactnativecommunity/webview/RNCWebViewClient;", "onPageStarted", "onPageStarted"),
            Triple("Lcom/reactnativecommunity/webview/RNCWebChromeClient;", "onProgressChanged", "onProgressChanged"),
            Triple("Lcom/reactnativecommunity/webview/RNCWebViewClient;", "onPageFinished", "onPageFinished"),
            Triple("Lcom/mobile/piano/PianoComposer;", "setCustomVariable", "onThemeVariable"),
        )) {
            val original = dexClass(apk, type).methods.single { it.name == method }.implementation!!.instructions.toList()
            val patched = dexClass(output, type).methods.single { it.name == method }.implementation!!.instructions.toList()
            val hooks = if (tracking && method == "onPageStarted") 2 else 1
            val expected = mutableSetOf("$LIVE_EXTENSION->$hook")
            if (hooks == 2) expected += "Lapp/bbcpatches/extension/BbcTrackingWebView;->onPageStarted"
            assertEquals(expected, patched.take(hooks).map {
                (it as ReferenceInstruction).reference.toString().substringBefore('(')
            }.toSet())
            assertEquals(
                original.map { it.opcode to (it as? ReferenceInstruction)?.reference?.toString() },
                patched.drop(hooks).map { it.opcode to (it as? ReferenceInstruction)?.reference?.toString() },
                "Existing $method behavior changed",
            )
        }
        ZipFile(output).use { zip ->
            val script = zip.getEntry("assets/bbc-patches/live-webview.js")
            assertTrue(script != null, "Live-page script asset missing")
            assertArrayEquals(
                File("src/main/resources/bbc-live-webview.js").readBytes(),
                zip.getInputStream(script).use { it.readBytes() },
            )
        }
    }

    private fun assertTemplateEffectDisabled(stock: ByteArray, patched: ByteArray) {
        assertEquals(stock.size, patched.size)
        // Independently located in the original Hermes disassembly: the only PIANO_TEMPLATE
        // listener effect. Its existing early return is LoadConstUndefined r0; Ret r0.
        val effect = 0xA7BBEB
        assertArrayEquals(byteArrayOf(0x34, 0x02, 0x00), stock.copyOfRange(effect, effect + 3))
        assertArrayEquals(byteArrayOf(0xAE.toByte(), 0x11, 0x00), patched.copyOfRange(effect, effect + 3))
        assertArrayEquals(
            byteArrayOf(0x93.toByte(), 0x00, 0x76, 0x00),
            patched.copyOfRange(effect + 0x11, effect + 0x15),
        )
        val footer = stock.size - 20
        assertArrayEquals(stock.copyOfRange(0, effect), patched.copyOfRange(0, effect))
        assertArrayEquals(stock.copyOfRange(effect + 3, footer), patched.copyOfRange(effect + 3, footer))
        assertArrayEquals(
            MessageDigest.getInstance("SHA-1").digest(patched.copyOfRange(0, footer)),
            patched.copyOfRange(footer, patched.size),
        )
    }

    @Test
    fun `rewrite preserves everything outside the effect and checksum`() {
        val stock = readBundle(apk)
        val original = stock.copyOf()
        assertTemplateEffectDisabled(stock, hideSubscriptionPrompts(stock))
        assertArrayEquals(original, stock)
    }

    @Test
    fun `rewrite rejects changed and truncated bundles without modifying input`() {
        val changed = readBundle(apk).also { it[8] = 96 }
        val original = changed.copyOf()
        assertThrows(PatchException::class.java) { hideSubscriptionPrompts(changed) }
        assertArrayEquals(original, changed)
        assertThrows(PatchException::class.java) { hideSubscriptionPrompts(byteArrayOf()) }
    }

    private fun updateChecksum(bundle: ByteArray) {
        val footer = bundle.size - 20
        MessageDigest.getInstance("SHA-1").digest(bundle.copyOfRange(0, footer))
            .copyInto(bundle, footer)
    }

    private fun assertAdsRemoved(stock: ByteArray, patched: ByteArray) {
        val expected = stock.copyOf()
        // Article dictionary: advertisement's component becomes undefined (r0).
        "5a180000".hexToByteArray().copyInto(expected, 0x679989)
        // Null returns precede all hooks, requests, native views and layout wrappers.
        for (offset in listOf(0x86D32D, 0x8BBD54, 0x8C18F7)) {
            "940076000000".hexToByteArray().copyInto(expected, offset)
        }
        "93007600000000".hexToByteArray().copyInto(expected, 0x84B833)
        "94007600000000".hexToByteArray().copyInto(expected, 0xA340BA)
        "ae0300".hexToByteArray().copyInto(expected, 0x8E13C5)
        "ae0a00".hexToByteArray().copyInto(expected, 0x886D25)
        updateChecksum(expected)
        assertArrayEquals(expected, patched, "Unexpected changes outside the eight ad sites and checksum")
    }

    @Test
    fun `ads rewrite removes components and wrappers without changing other content`() {
        val stock = readBundle(apk)
        val original = stock.copyOf()
        assertAdsRemoved(stock, removeAds(stock))
        assertArrayEquals(original, stock)
    }

    @Test
    fun `ad-free video readiness requires media data but not an ad tag`() {
        val stock = readBundle(apk)
        val patched = removeAds(stock)

        fun reachesPlayer(bundle: ByteArray, start: Int, end: Int, vararg registers: Pair<Int, Boolean>): Boolean {
            val values = BooleanArray(11)
            registers.forEach { (register, value) -> values[register] = value }
            var pc = start
            // Execute the actual Hermes readiness branch sequence, stopping before player construction.
            repeat(8) {
                if (pc == end) return true
                val opcode = bundle[pc].toInt() and 0xff
                when (opcode) {
                    0xb0, 0xb2 -> {
                        val value = values[bundle[pc + 2].toInt() and 0xff]
                        val jump = if (opcode == 0xb0) value else !value
                        pc += if (jump) bundle[pc + 1].toInt() else 3
                    }
                    0xae -> pc += bundle[pc + 1].toInt()
                    0x94 -> pc += 2
                    0x76 -> return false
                    else -> error("Unexpected readiness opcode $opcode at ${pc.toString(16)}")
                }
            }
            error("Readiness gate did not terminate")
        }

        val videoGate = 0x8E13C2
        val videoPlayer = 0x8E13CF
        assertEquals(false, reachesPlayer(stock, videoGate, videoPlayer, 5 to true, 7 to true))
        for (adTag in listOf(false, true)) {
            for (model in listOf(false, true)) {
                for (metadata in listOf(false, true)) {
                    assertEquals(
                        model && metadata,
                        reachesPlayer(patched, videoGate, videoPlayer, 5 to model, 7 to metadata, 10 to adTag),
                        "Video readiness: model=$model, metadata=$metadata, adTag=$adTag",
                    )
                }
            }
        }
        val newsGate = 0x886D25
        val newsPlayer = 0x886D2F
        assertEquals(false, reachesPlayer(stock, newsGate, newsPlayer, 5 to true))
        for (adsEnabled in listOf(false, true)) {
            for (adTag in listOf(false, true)) {
                assertTrue(reachesPlayer(patched, newsGate, newsPlayer, 5 to adsEnabled, 4 to adTag))
            }
        }
    }

    @Test
    fun `previous ad patch upgrades but partial media fixes are rejected`() {
        val stock = readBundle(apk)
        val patched = removeAds(stock)
        val legacy = patched.copyOf().also {
            stock.copyOfRange(0x8E13C5, 0x8E13C8).copyInto(it, 0x8E13C5)
            stock.copyOfRange(0x886D25, 0x886D28).copyInto(it, 0x886D25)
            updateChecksum(it)
        }
        assertArrayEquals(patched, removeAds(legacy))
        assertArrayEquals(hideSubscriptionPrompts(patched), removeAds(hideSubscriptionPrompts(legacy)))
        for (offset in listOf(0x8E13C5, 0x886D25)) {
            val partial = patched.copyOf().also {
                stock.copyOfRange(offset, offset + 3).copyInto(it, offset)
                updateChecksum(it)
            }
            assertThrows(PatchException::class.java) { removeAds(partial) }
        }
        val mediaOnly = stock.copyOf().also {
            patched.copyOfRange(0x8E13C5, 0x8E13C8).copyInto(it, 0x8E13C5)
            patched.copyOfRange(0x886D25, 0x886D28).copyInto(it, 0x886D25)
            updateChecksum(it)
        }
        assertThrows(PatchException::class.java) { removeAds(mediaOnly) }
    }

    private fun assertAutoplayDisabled(stock: ByteArray, patched: ByteArray) {
        val expected = stock.copyOf()
        "ae040000".hexToByteArray().copyInto(expected, 0x8E02F4)
        "ae1800".hexToByteArray().copyInto(expected, 0xA3DE1B)
        updateChecksum(expected)
        assertArrayEquals(expected, patched, "Unexpected changes outside autoplay defaults, next-video timer and checksum")
        // Both jumps land on existing code, not on padding or in the middle of an instruction.
        assertArrayEquals("9621".hexToByteArray(), patched.copyOfRange(0x8E02F8, 0x8E02FA))
        assertArrayEquals("93007600".hexToByteArray(), patched.copyOfRange(0xA3DE33, 0xA3DE37))
    }

    @Test
    fun `autoplay patch preserves manual playback and composes independently in any order`() {
        val stock = readBundle(apk)
        val original = stock.copyOf()
        val autoplayOnly = disableVideoAutoplay(stock)
        assertAutoplayDisabled(stock, autoplayOnly)
        assertArrayEquals(original, stock)
        assertArrayEquals(autoplayOnly, disableVideoAutoplay(autoplayOnly))
        val features = listOf<(ByteArray) -> ByteArray>(::hideSubscriptionPrompts, ::removeAds, ::disableVideoAutoplay)
        val expected = disableVideoAutoplay(removeAds(hideSubscriptionPrompts(stock)))
        for (first in features.indices) {
            for (second in features.indices.filter { it != first }) {
                val third = features.indices.single { it != first && it != second }
                assertArrayEquals(expected, features[third](features[second](features[first](stock))))
            }
        }
        assertAutoplayDisabled(removeAds(hideSubscriptionPrompts(stock)), expected)
        assertAdsRemoved(hideSubscriptionPrompts(autoplayOnly), expected)
        assertTemplateEffectDisabled(removeAds(autoplayOnly), expected)
    }

    @Test
    fun `autoplay patch rejects partial rewrites and unrelated corruption`() {
        val stock = readBundle(apk)
        val patched = disableVideoAutoplay(stock)
        for (offset in listOf(0x8E02F4, 0xA3DE1B, 0x1000)) {
            val invalid = patched.copyOf().also {
                it[offset] = stock[offset]
                if (offset == 0x1000) it[offset] = (it[offset].toInt() xor 1).toByte()
                updateChecksum(it)
            }
            val original = invalid.copyOf()
            assertThrows(PatchException::class.java) { disableVideoAutoplay(invalid) }
            assertThrows(PatchException::class.java) { removeAds(invalid) }
            assertThrows(PatchException::class.java) { hideSubscriptionPrompts(invalid) }
            assertArrayEquals(original, invalid)
        }
        assertThrows(PatchException::class.java) { disableVideoAutoplay(byteArrayOf()) }
    }

    @Test
    fun `patches compose in either order and are idempotent`() {
        val stock = readBundle(apk)
        val promptsOnly = hideSubscriptionPrompts(stock)
        val adsOnly = removeAds(stock)
        val combined = removeAds(promptsOnly)
        assertAdsRemoved(promptsOnly, combined)
        assertTemplateEffectDisabled(adsOnly, combined)
        assertArrayEquals(combined, hideSubscriptionPrompts(adsOnly))
        assertArrayEquals(combined, removeAds(combined))
        assertArrayEquals(combined, hideSubscriptionPrompts(combined))
        assertArrayEquals(promptsOnly, hideSubscriptionPrompts(promptsOnly))
        assertArrayEquals(adsOnly, removeAds(adsOnly))
    }

    @Test
    fun `composition rejects corruption and partial ad rewrites even with a valid checksum`() {
        val combined = removeAds(hideSubscriptionPrompts(readBundle(apk)))
        val unknownInstruction = combined.copyOf().also {
            it[0x8C18F7 + 4] = 1
            updateChecksum(it)
        }
        val changedContent = combined.copyOf().also {
            it[0x1000] = (it[0x1000].toInt() xor 1).toByte()
            updateChecksum(it)
        }
        val partialPatch = readBundle(apk).also {
            it[0x67998B] = 0
            updateChecksum(it)
        }
        val badChecksum = combined.copyOf().also {
            it[it.lastIndex] = (it.last().toInt() xor 1).toByte()
        }
        for (invalid in listOf(unknownInstruction, changedContent, partialPatch, badChecksum, byteArrayOf())) {
            val original = invalid.copyOf()
            assertThrows(PatchException::class.java) { removeAds(invalid) }
            assertThrows(PatchException::class.java) { hideSubscriptionPrompts(invalid) }
            assertArrayEquals(original, invalid)
        }
    }

    @Test
    fun `loading theme preserves the spinner and error renderer and composes with existing patches`() {
        val stock = readBundle(apk)
        val original = stock.copyOf()
        val themed = themeLoadingSurface(stock)
        val expected = stock.copyOf()
        "0206b4070000002204009300100606".hexToByteArray().copyInto(expected, 0x88BBE5)
        updateChecksum(expected)
        assertArrayEquals(expected, themed, "Only the loading style and checksum may change")
        assertArrayEquals(original, stock)
        assertArrayEquals(themed, themeLoadingSurface(themed))
        val otherPatches = disableVideoAutoplay(removeAds(hideSubscriptionPrompts(stock)))
        assertArrayEquals(
            themeLoadingSurface(otherPatches),
            disableVideoAutoplay(removeAds(hideSubscriptionPrompts(themed))),
        )
        val damaged = themed.copyOf().also {
            it[0x88BBE5] = stock[0x88BBE5]
            updateChecksum(it)
        }
        assertThrows(PatchException::class.java) { themeLoadingSurface(damaged) }
        assertThrows(PatchException::class.java) { removeAds(damaged) }
    }

    @Test
    fun `Optimizely opt-out completes events using the SDK disabled dispatcher and preserves configuration`() {
        val stock = readBundle(apk)
        val original = stock.copyOf()
        val patched = disableOptimizelyReporting(stock)
        val expected = stock.copyOf()
        stock.copyOfRange(0x8472C3, 0x8472C6).copyInto(expected, 0x8472BD)
        stock.copyOfRange(0x844701, 0x844713).copyInto(expected, 0x8472C0)
        updateChecksum(expected)
        assertArrayEquals(expected, patched, "Only the event transport prefix and checksum may change")
        assertArrayEquals(original, stock)
        assertArrayEquals(patched, disableOptimizelyReporting(patched))
        val otherPatches = themeLoadingSurface(disableVideoAutoplay(removeAds(hideSubscriptionPrompts(stock))))
        assertArrayEquals(
            disableOptimizelyReporting(otherPatches),
            themeLoadingSurface(disableVideoAutoplay(removeAds(hideSubscriptionPrompts(patched)))),
        )
        val partial = patched.copyOf().also {
            it[0x8472BD] = stock[0x8472BD]
            updateChecksum(it)
        }
        assertThrows(PatchException::class.java) { disableOptimizelyReporting(partial) }
        assertThrows(PatchException::class.java) { removeAds(partial) }
    }

    @Test
    fun `Echo opt-out overrides reporting defaults without replacing playback configuration`() {
        val config = hashMapOf(
            "destination" to "BBCS_BBC",
            "ati.domain" to "a1.api.bbc.com",
            "enabled" to "true",
            "ati.enabled" to "true",
            "webview_cookies_enabled" to "true",
        )
        BbcAnalyticsPrivacy.configureEcho(config)
        assertEquals("BBCS_BBC", config["destination"])
        assertEquals("a1.api.bbc.com", config["ati.domain"])
        for (key in listOf(
            "enabled", "auto-start", "ati.enabled", "comscore.enabled", "ukom.enabled",
            "barb.enabled", "bag.enabled", "appsflyer.enabled", "test.enabled",
            "webview_cookies_enabled", "use_ess",
        )) assertEquals("false", config[key], key)
        val firstPass = config.toMap()
        BbcAnalyticsPrivacy.configureEcho(config)
        assertEquals(firstPass, config)
    }

    @Test
    fun `WebView policy blocks telemetry but preserves content authentication and main frame loads`() {
        for (url in listOf(
            "https://www.bbc.com/news/live/test", "https://bbc.co.uk/news/articles/test",
            "https://WWW.BBC.COM:443/sport/snooker/live/test", "https://www.bbc.com/sport",
            "https://bbc.com./news",
        )) assertTrue(BbcTrackingPolicy.isContentPage(url), url)
        for (url in listOf(
            "https://account.bbc.com/news/test", "https://www.bbc.com/signin",
            "https://www.bbc.com/account", "https://bbc.com.attacker.test/news/test",
            "https://notbbc.com/news/test", "https://www.bbc.com:8443/news/test",
            "http://www.bbc.com/news/test", "https://www.bbc.com/newspaper",
            "https://attacker.test/?url=https://bbc.com/news/test", "about:blank",
            "data:text/html,test", "invalid url", "",
        )) assertFalse(BbcTrackingPolicy.isContentPage(url), url)
        for (url in listOf(
            "https://a1.api.bbc.com/event", "https://ping.chartbeat.net/ping",
            "https://static.chartbeat.com/js/chartbeat.js", "http://sb.scorecardresearch.com/p",
            "https://www.google-analytics.com/g/collect", "https://region1.google-analytics.com/g/collect",
            "https://analytics.google.com/g/collect", "https://stats.g.doubleclick.net/g/collect",
            "https://logx.optimizely.com/v1/events", "https://PING.CHARTBEAT.NET./ping",
            "https://cm.g.doubleclick.net/pixel", "https://ep1.adtrafficquality.google/metric",
            "https://ep2.adtrafficquality.google/metric", "https://vtrk.dv.tech/verify",
            "https://maestro-uw1.tps.dv.tech/verify", "https://s.update.adsrvr.org/sync",
            "https://api.permutive.com/events", "https://cdn.permutive.com/sdk.js",
        )) {
            assertTrue(BbcTrackingPolicy.shouldBlock(true, false, url), url)
            assertFalse(BbcTrackingPolicy.shouldBlock(true, true, url), "Main frame: $url")
            assertFalse(BbcTrackingPolicy.shouldBlock(false, false, url), "Outside BBC: $url")
        }
        for (url in listOf(
            "https://www.bbc.com/news/live/test", "https://account.bbc.com/signin",
            "https://session.bbc.com/session", "https://ichef.bbci.co.uk/news/image.jpg",
            "https://vod-dash-ww-live.akamaized.net/media.mpd",
            "https://av.bbc.co.uk/player/player.js", "https://imasdk.googleapis.com/js/sdkloader/ima3.js",
            "https://cdn.optimizely.com/datafiles/test.json",
            "https://firebaseremoteconfig.googleapis.com/config",
            "https://firebaseinstallations.googleapis.com/installations",
            "https://chartbeat.net.attacker.test/ping", "https://notchartbeat.net/ping",
            "https://www.bbc.com/?next=https://ping.chartbeat.net/ping",
            "https://google.com/search", "wss://ping.chartbeat.net/socket",
            "https://ep1.adtrafficquality.google.attacker.test/metric",
            "https://notvtrk.dv.tech/verify", "https://notadtrafficquality.google/metric",
            "https://permutive.com.attacker.test/events", "https://notpermutive.com/events",
            "https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js",
            "https://elb.the-ozone-project.com/auction",
            "about:blank", "data:text/plain,test", "invalid url", "",
        )) assertFalse(BbcTrackingPolicy.shouldBlock(true, false, url), url)
        assertFalse(BbcTrackingPolicy.isContentPage(null))
        assertFalse(BbcTrackingPolicy.shouldBlock(true, false, null))
    }

    @Test
    fun `privacy policy theme scope is separate from News and Sport tracking scope`() {
        for (url in listOf(
            "https://www.bbc.com/pages/privacy-policy",
            "https://bbc.co.uk/pages/privacy-policy/",
            "https://WWW.BBC.COM:443/pages/privacy-policy#rights",
            "https://bbc.com./pages/privacy-policy",
        )) {
            assertTrue(BbcTrackingPolicy.isPrivacyPolicyPage(url), url)
            assertFalse(BbcTrackingPolicy.isContentPage(url), url)
        }
        for (url in listOf(
            "http://www.bbc.com/pages/privacy-policy",
            "https://account.bbc.com/pages/privacy-policy",
            "https://bbc.com.attacker.test/pages/privacy-policy",
            "https://www.bbc.com:8443/pages/privacy-policy",
            "https://www.bbc.com/pages/privacy-policy-extra",
            "https://www.bbc.com/pages/privacy-policy/account",
            "https://www.bbc.com/account", "https://www.bbc.com/news",
            "invalid url", "",
        )) assertFalse(BbcTrackingPolicy.isPrivacyPolicyPage(url), url)
        assertFalse(BbcTrackingPolicy.isPrivacyPolicyPage(null))
    }

    private fun assertPrivacyBytecode(output: File, selection: Set<String>) {
        val disabledMethods = mutableListOf<Pair<String, String>>()
        if ("Disable usage analytics" in selection) {
            disabledMethods += listOf(
                "Lcom/mobile/analytics/AnalyticsManager;" to "trackViewEvent",
                "Lcom/mobile/analytics/AnalyticsManager;" to "trackUserAction",
                "Lcom/mobile/MainApplication;" to "initComscore",
                "Lcom/chartbeat/androidsdk/Tracker;" to "userInteracted",
                "Luk/co/bbc/echo/EchoClient;" to "enable",
                "Luk/co/bbc/echo/remote/RemoteConfigManager;" to "runFetchConfigSchedule",
                "Luk/co/bbc/echo/remote/RemoteConfigManager;" to "fetchConfig",
                "Lcom/mobile/permutive/PermutiveModule;" to "startSDK",
                "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;" to "sendUnsentReports",
            )
            for (method in listOf("setupTracker", "stopTracker", "userLeftView", "trackView")) {
                disabledMethods += "Lcom/mobile/chartbeat/Chartbeat;" to method
            }
            val type = "Lcom/mobile/analytics/AnalyticsManager;"
            val stock = dexClass(apk, type).methods.single { it.name == "initialiseEcho" }
                .implementation!!.instructions.toList()
            val patched = dexClass(output, type).methods.single { it.name == "initialiseEcho" }
                .implementation!!.instructions.toList()
            assertEquals(
                "Lapp/bbcpatches/extension/BbcAnalyticsPrivacy;->configureEcho(Ljava/util/Map;)V",
                (patched.first() as ReferenceInstruction).reference.toString(),
            )
            assertEquals(
                stock.map { it.opcode to (it as? ReferenceInstruction)?.reference?.toString() },
                patched.drop(1).map { it.opcode to (it as? ReferenceInstruction)?.reference?.toString() },
                "Echo object initialization must remain intact",
            )
            val privacy = "Lcom/urbanairship/PrivacyManager;"
            val stockFeatures = dexClass(apk, privacy).methods.single { it.name == "getEnabledFeatures" }
                .implementation!!.instructions.toList()
            val patchedFeatures = dexClass(output, privacy).methods.single { it.name == "getEnabledFeatures" }
                .implementation!!.instructions.toList()
            fun signatures(instructions: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>) =
                instructions.map { it.opcode to (it as? ReferenceInstruction)?.reference?.toString() }
            val arbiter = "Lcom/google/firebase/crashlytics/internal/common/DataCollectionArbiter;"
            val crashlytics = dexClass(output, arbiter)
            val gate = crashlytics.methods.single { it.name == "isAutomaticDataCollectionEnabled" }
                .implementation!!.instructions.toList()
            assertEquals(Opcode.CONST_4, gate[0].opcode)
            assertEquals(0, (gate[0] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(Opcode.RETURN, gate[1].opcode)
            val setter = crashlytics.methods.single { it.name == "setCrashlyticsDataCollectionEnabled" }
                .implementation!!.instructions.toList()
            assertEquals("Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;",
                (setter.first() as ReferenceInstruction).reference.toString())
            assertEquals(
                signatures(dexClass(apk, arbiter).methods.single { it.name == "setCrashlyticsDataCollectionEnabled" }
                    .implementation!!.instructions.toList()),
                signatures(setter.drop(1)), "Keep Crashlytics' normal opt-out task and preference handling",
            )
            assertEquals(signatures(stockFeatures.dropLast(1)), signatures(patchedFeatures.dropLast(4)))
            assertEquals(listOf(
                "Lcom/urbanairship/PrivacyManager\$Feature;->ANALYTICS:Lcom/urbanairship/PrivacyManager\$Feature;",
                "Lcom/urbanairship/PrivacyManager\$Feature;->subtracting\$urbanairship_core_release(Lcom/urbanairship/PrivacyManager\$Feature;)Lcom/urbanairship/PrivacyManager\$Feature;",
            ), patchedFeatures.takeLast(4).filterIsInstance<ReferenceInstruction>().map { it.reference.toString() })
            val permutive = dexClass(output, "Lcom/mobile/permutive/PermutiveModule;")
            for (method in permutive.methods.filter {
                it.parameterTypes.lastOrNull() == "Lcom/facebook/react/bridge/Promise;" &&
                    it.name !in setOf("stopSDK", "getGoogleCustomTargeting", "trackPageEvent", "trackSharedEvent")
            }) {
                val prefix = method.implementation!!.instructions.takeWhile { it.opcode != Opcode.RETURN_VOID }.toList()
                val calls = prefix.filterIsInstance<ReferenceInstruction>().map { it.reference.toString() }
                    .filter { "->" in it }
                val expectedCalls = mutableListOf<String>()
                if (method.name == "getCohorts") {
                    expectedCalls += "Lcom/facebook/react/bridge/Arguments;->createArray()Lcom/facebook/react/bridge/WritableArray;"
                }
                expectedCalls += "Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V"
                assertEquals(expectedCalls, calls, "${method.name} must settle without creating the SDK")
            }
        }
        if ("Disable advertising SDK initialization" in selection) {
            disabledMethods += "Lcom/mobile/MainApplication;" to "initPrebid"
        }
        for ((type, name) in disabledMethods) {
            val method = dexClass(output, type).methods.single { it.name == name }
            assertEquals(Opcode.RETURN_VOID, method.implementation!!.instructions.first().opcode, "$type->$name")
        }
        for ((type, name) in listOf(
            "Lcom/mobile/MainApplication;" to "onCreate",
            "Lcom/mobile/MainActivity;" to "onUserInteraction",
            "Lcom/mobile/analytics/AnalyticsManager;" to "initialise",
            "Lcom/mobile/analytics/AnalyticsManager;" to "setupAuthListener",
            "Lcom/google/firebase/messaging/FirebaseMessaging;" to "getToken",
        )) {
            fun code(file: File) = dexClass(file, type).methods.single { it.name == name }
                .implementation!!.instructions.map { it.opcode to (it as? ReferenceInstruction)?.reference?.toString() }
            assertEquals(code(apk), code(output), "$type->$name must remain unchanged")
        }
        val client = dexClass(output, "Lcom/reactnativecommunity/webview/RNCWebViewClient;")
        val intercept = client.methods.filter { it.name == "shouldInterceptRequest" }
        if ("Block WebView tracking" in selection) {
            assertEquals(1, intercept.size)
            val method = intercept.single()
            assertEquals(listOf("Landroid/webkit/WebView;", "Landroid/webkit/WebResourceRequest;"), method.parameterTypes)
            val calls = method.implementation!!.instructions.filterIsInstance<ReferenceInstruction>()
                .map { it.reference.toString() }
            assertEquals(listOf(
                "Lapp/bbcpatches/extension/BbcTrackingWebView;->intercept(Landroid/webkit/WebView;Landroid/webkit/WebResourceRequest;)Landroid/webkit/WebResourceResponse;",
                "Landroid/webkit/WebViewClient;->shouldInterceptRequest(Landroid/webkit/WebView;Landroid/webkit/WebResourceRequest;)Landroid/webkit/WebResourceResponse;",
            ), calls)
            assertTrue(client.methods.single { it.name == "onPageStarted" }.implementation!!.instructions
                .filterIsInstance<ReferenceInstruction>()
                .any { it.reference.toString().startsWith("Lapp/bbcpatches/extension/BbcTrackingWebView;->onPageStarted(") })
        } else assertTrue(intercept.isEmpty())
    }

    @Test
    fun `BBC-only bundle emits all seven independent patches and their combinations`() {
        val stock = readBundle(apk)
        val bundle = File(requireNotNull(System.getProperty("bbc.patches.bundle")) {
            "Run integration tests through build-patches.ps1."
        })
        val prompts = "Hide subscription prompts"
        val ads = "Remove ads"
        val theme = "Dark live reporting"
        val autoplay = "Disable video autoplay"
        val analytics = "Disable usage analytics"
        val sdk = "Disable advertising SDK initialization"
        val tracking = "Block WebView tracking"
        val names = setOf(prompts, ads, theme, autoplay, analytics, sdk, tracking)
        for ((index, selection) in listOf(
            setOf(prompts), setOf(ads), setOf(theme), setOf(autoplay),
            setOf(prompts, ads, theme), setOf(prompts, ads, theme, autoplay),
            setOf(analytics), setOf(sdk), setOf(tracking), names,
        ).withIndex()) {
            val exported = loadPatchesFromJar(setOf(bundle)).filter {
                it.compatibility?.any { app -> app.packageName == "bbc.mobile.news.ww" } == true
            }
            assertEquals(names, exported.map { it.name }.toSet())
            assertEquals(7, exported.size)
            assertTrue(exported.all { it.compatibility!!.single().packageName == "bbc.mobile.news.ww" })
            val selected = exported.filter { it.name in selection }.toSet()
            assertEquals(selection.size, selected.size)
            val requested = selected.toMutableSet()
            if (analytics in selection || sdk in selection) requested += resourcePatch {
                dependsOn(*selected.toTypedArray())
                execute {
                    document("AndroidManifest.xml").use { xml ->
                        val elements = xml.getElementsByTagName("*")
                        val entries = (0 until elements.length).map { elements.item(it) as Element }
                        val metadata = entries.filter { it.tagName == "meta-data" }
                            .associate { it.getAttribute("android:name") to it.getAttribute("android:value") }
                        assertEquals((analytics !in selection).toString(), metadata["firebase_analytics_collection_enabled"])
                        assertEquals((analytics in selection).toString(), metadata["firebase_analytics_collection_deactivated"])
                        for (flag in listOf(
                            "google_analytics_adid_collection_enabled", "google_analytics_ssaid_collection_enabled",
                            "google_analytics_automatic_screen_reporting_enabled",
                            "google_analytics_default_allow_analytics_storage", "google_analytics_default_allow_ad_storage",
                            "google_analytics_default_allow_ad_user_data",
                            "google_analytics_default_allow_ad_personalization_signals",
                        )) assertEquals((analytics !in selection).toString(), metadata[flag], flag)
                        assertEquals("false", metadata["firebase_crashlytics_collection_enabled"])
                        val components = entries.map { it.getAttribute("android:name") }.toSet()
                        assertEquals(sdk !in selection, "com.google.android.gms.ads.MobileAdsInitProvider" in components)
                        assertTrue("com.google.firebase.provider.FirebaseInitProvider" in components)
                        assertTrue("com.google.firebase.messaging.FirebaseMessagingService" in components)
                        assertTrue("android.permission.INTERNET" in components)
                    }
                }
            }
            val output = workDir.resolve("patched-$index-unsigned.apk")
            Patcher(PatcherConfig(apk, workDir.resolve("out-$index"), validate = true)).use { patcher ->
                assertEquals("bbc.mobile.news.ww", patcher.context.packageMetadata.packageName)
                assertEquals("2026.10.0", patcher.context.packageMetadata.versionName)
                assertEquals("10007113", patcher.context.packageMetadata.versionCode)
                patcher += requested
                val results = runBlocking { patcher.invoke().toList() }
                assertEquals(requested.size, results.size)
                results.forEach { assertNull(it.exception) }
                val result = patcher.get()
                apk.copyTo(output)
                result.applyTo(output)
            }
            val patched = readBundle(output)
            when (selection) {
                setOf(prompts) -> assertTemplateEffectDisabled(stock, patched)
                setOf(ads) -> assertAdsRemoved(stock, patched)
                setOf(theme) -> assertArrayEquals(themeLoadingSurface(stock), patched)
                setOf(autoplay) -> assertAutoplayDisabled(stock, patched)
                else -> {
                    var expected = stock
                    if (theme in selection) expected = themeLoadingSurface(expected)
                    if (analytics in selection) expected = disableOptimizelyReporting(expected)
                    if (autoplay in selection) expected = disableVideoAutoplay(expected)
                    if (prompts in selection) expected = hideSubscriptionPrompts(expected)
                    if (ads in selection) expected = removeAds(expected)
                    assertArrayEquals(expected, patched, "Unexpected Hermes changes for $selection")
                }
            }
            assertPrivacyBytecode(output, selection)
            if (selection.any { it in setOf(ads, theme, prompts) }) {
                assertWebViewFeatures(output, ads in selection, theme in selection, prompts in selection, tracking in selection)
            }
        }
    }
}
