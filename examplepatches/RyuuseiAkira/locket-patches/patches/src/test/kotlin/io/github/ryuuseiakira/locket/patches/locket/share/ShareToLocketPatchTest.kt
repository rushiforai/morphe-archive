// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/share/ShareToLocketPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit, manifest & real-bundle commutation tests for ShareToLocketPatch

package io.github.ryuuseiakira.locket.patches.locket.share

import app.morphe.patcher.xml.XmlElement
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.ensureMainActivityShareIntentFilter
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import io.github.ryuuseiakira.locket.patches.shared.hermes.TaggedMutation
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ShareToLocketPatchTest {

    @Test
    fun `patch metadata, category, dependencies, and default-ON contract are configured properly`() {
        assertEquals("Share to Locket", shareToLocketPatch.name)
        assertFalse(shareToLocketPatch.description.isNullOrBlank())
        assertEquals(Constants.CATEGORY_CAMERA_MEDIA, shareToLocketPatch.category)
        assertTrue(shareToLocketPatch.default, "Share to Locket patch must default ON.")

        val compat = shareToLocketPatch.compatibility?.singleOrNull()
        assertEquals("com.locket.Locket", compat?.packageName)
        assertTrue(compat?.targets?.any { it.version == "1.247.3" } == true)
        assertTrue(compat?.targets?.any { it.version == "1.247.2" } == true)
        assertTrue(compat?.targets?.any { it.version == "1.247.1" } == true)

        assertTrue(spoofSignaturePatch in shareToLocketPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in shareToLocketPatch.dependencies)
    }

    @Test
    fun `SHARE_TO_LOCKET feature ID and default-ON LIVE contract stay locked`() {
        assertEquals("share_to_locket", PatchFeatureId.SHARE_TO_LOCKET)

        val repoRoot = checkNotNull(HbcTestFixtures.locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val featJava = File(
            repoRoot,
            "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchFeature.java",
        ).readText()

        val match = Regex(
            """SHARE_TO_LOCKET\(\s*"share_to_locket",\s*"[^"]+",\s*"lp_share_to_locket",\s*null,\s*(true|false),\s*Section\.CAMERA_MEDIA,\s*ToggleMode\.LIVE""",
            RegexOption.DOT_MATCHES_ALL,
        ).find(featJava)
        assertNotNull(match, "SHARE_TO_LOCKET must be declared in Section.CAMERA_MEDIA with null configKey and ToggleMode.LIVE.")
        assertEquals("true", match.groupValues[1], "SHARE_TO_LOCKET must default ON (true) in-app.")

        // Guard against stale ACTION_SEND replay on Recents relaunch or Activity recreation.
        val receiverJava = File(
            repoRoot,
            "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketShareReceiver.java",
        ).readText()
        assertTrue(
            receiverJava.contains("FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY") &&
                receiverJava.contains("clearShareIntent(intent)") &&
                receiverJava.contains("""endsWith("/*")"""),
            "LocketShareReceiver must ignore Recents relaunch ACTION_SEND intents and resolve wildcard /* MIME subtypes.",
        )
        val settingsJava = File(
            repoRoot,
            "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchesSettings.java",
        ).readText()
        assertTrue(
            settingsJava.contains("savedInstanceState == null") &&
                settingsJava.contains("LocketShareReceiver.clearShareIntent("),
            "LocketPatchesSettings.recordLaunchIntent must guard handleShareIntent on savedInstanceState == null and clear stale ACTION_SEND on recreation.",
        )
    }

    @Test
    fun `HomeDraftsBridge works standalone and commutes cleanly with MomentDrafts in FWD and REV orders`() {
        assertEquals(HermesMutation.HomeDraftsBridge::class, HermesMutation.HomeDraftsBridge.singletonKey)

        val rawBundle = HbcTestFixtures.requireRealBundle()
        val origDoc = HbcDocument.parse(rawBundle)
        val homeId = origDoc.resolveStringIds(setOf("Home")).getValue("Home")
        origDoc.indexWantedFunctions(setOf(homeId))
        val origHomeFns = origDoc.functionsNamed(homeId)
        assertTrue(origHomeFns.isNotEmpty(), "Expected Home functions in real bundle.")

        fun verifyBundle(
            bytes: ByteArray,
            siteFns: List<Int>,
            label: String,
            requireHomeUntouched: Boolean = true,
        ): HbcDocument {
            assertValidSha1Footer(bytes)
            val doc = HbcDocument.parse(bytes)
            assertEquals(origDoc.stringCount, doc.stringCount, "$label must add 0 new HBC strings.")
            for (fnIdx in siteFns.distinct()) {
                val meta = doc.readFunctionMeta(fnIdx)
                if (!meta.overflowed) {
                    assertTrue(
                        meta.frameSize <= HbcDocument.MAX_SMALL_FRAME_SIZE,
                        "$label: fn#$fnIdx frameSize=${meta.frameSize} > 127",
                    )
                }
                val code = doc.copySlice(meta.codeOffset, meta.codeSize)
                val exc = HbcRelocator.readExceptionHandlers(doc, meta)
                HbcValidator.validateFunction(
                    doc = doc,
                    code = code,
                    frameSize = meta.frameSize,
                    highestReadCacheIndex = meta.highestReadCacheIndex,
                    exceptionHandlers = exc,
                )
            }
            for (origHome in origHomeFns) {
                val curHome = doc.readFunctionMeta(origHome.index)
                assertTrue(
                    curHome.frameSize <= HbcDocument.MAX_SMALL_FRAME_SIZE,
                    "$label: Home fn#${origHome.index} frameSize=${curHome.frameSize} > 127",
                )
                if (requireHomeUntouched) {
                    assertContentEquals(
                        origDoc.copySlice(origHome.codeOffset, origHome.codeSize),
                        doc.copySlice(curHome.codeOffset, curHome.codeSize),
                        "$label must leave Home fn#${origHome.index} untouched (0 bytes modified).",
                    )
                }
            }
            return doc
        }

        // 1. Standalone Share-to-Locket (HomeDraftsBridge + CommandChannel without MomentDrafts).
        val soloBridge = HermesPatcher.patch(rawBundle, HermesMutation.HomeDraftsBridge)
        assertEquals(1, soloBridge.appliedSites.size, "HomeDraftsBridge must patch exactly 1 site (captureStageEffect).")
        verifyBundle(soloBridge.bytes, soloBridge.appliedSites.map { it.functionIndex }, "SOLO HomeDraftsBridge")

        val standaloneShare = HermesPatcher.patch(
            rawBundle,
            listOf(HermesMutation.CommandChannel, HermesMutation.HomeDraftsBridge),
        )
        verifyBundle(standaloneShare.bytes, standaloneShare.appliedSites.map { it.functionIndex }, "Standalone ShareToLocket")

        // 2. Singleton deduplication when both ShareToLocketPatch and MomentDraftsPatch queue HomeDraftsBridge.
        val dupTagged = HermesPatcher.patchTagged(
            rawBundle,
            listOf(
                TaggedMutation("Share to Locket", HermesMutation.HomeDraftsBridge),
                TaggedMutation("Moment drafts", HermesMutation.HomeDraftsBridge),
            ),
        )
        assertEquals(soloBridge.appliedSites, dupTagged.appliedSites, "Duplicate HomeDraftsBridge must deduplicate.")
        assertContentEquals(soloBridge.bytes, dupTagged.bytes, "Duplicate HomeDraftsBridge must be byte-identical.")

        // 3. FWD and REV composition of ShareToLocket + MomentDrafts + ViewfinderDrawerStageSync (0 bytes in Home).
        val zeroHomeBatch = listOf(
            HermesMutation.CommandChannel,
            HermesMutation.HomeDraftsBridge,
            HermesMutation.MomentDrafts(),
            HermesMutation.ViewfinderDrawerStageSync,
        )
        val fwd = HermesPatcher.patch(rawBundle, zeroHomeBatch)
        val rev = HermesPatcher.patch(rawBundle, zeroHomeBatch.reversed())
        verifyBundle(fwd.bytes, fwd.appliedSites.map { it.functionIndex }, "FWD Share+Drafts", requireHomeUntouched = true)
        verifyBundle(rev.bytes, rev.appliedSites.map { it.functionIndex }, "REV Share+Drafts", requireHomeUntouched = true)
        assertEquals(fwd.appliedSites.size, rev.appliedSites.size)
        assertEquals(
            fwd.appliedSites.map { it.functionIndex }.toSet(),
            rev.appliedSites.map { it.functionIndex }.toSet(),
            "FWD and REV batches must patch the exact same functions.",
        )

        // 4. Also verify FWD/REV commutation with AlwaysOnTorch (which shares captureStageEffect).
        val withTorch = zeroHomeBatch + HermesMutation.AlwaysOnTorch()
        val fwdTorch = HermesPatcher.patch(rawBundle, withTorch)
        val revTorch = HermesPatcher.patch(rawBundle, withTorch.reversed())
        verifyBundle(fwdTorch.bytes, fwdTorch.appliedSites.map { it.functionIndex }, "FWD Share+Drafts+Torch", requireHomeUntouched = false)
        verifyBundle(revTorch.bytes, revTorch.appliedSites.map { it.functionIndex }, "REV Share+Drafts+Torch", requireHomeUntouched = false)
        assertEquals(
            fwdTorch.appliedSites.map { it.functionIndex }.toSet(),
            revTorch.appliedSites.map { it.functionIndex }.toSet(),
            "FWD and REV batches with AlwaysOnTorch must patch the exact same functions.",
        )
    }

    @Test
    fun `ensureMainActivityShareIntentFilter injects ACTION_SEND idempotently`() {
        // Case 1: Explicit .MainActivity
        val app1 = FakeXmlElement("application").apply {
            appendChild("activity") {
                setAttribute("android:name", ".MainActivity")
                setAttribute("android:exported", "true")
                appendChild("intent-filter") {
                    appendChild("action") { setAttribute("android:name", "android.intent.action.MAIN") }
                    appendChild("category") { setAttribute("android:name", "android.intent.category.LAUNCHER") }
                }
            }
        }
        app1.ensureMainActivityShareIntentFilter()
        app1.ensureMainActivityShareIntentFilter()

        val mainAct1 = app1.children("activity").single()
        val sendFilters1 = mainAct1.children("intent-filter").filter { filter ->
            filter.children("action").any { it.attribute("android:name") == "android.intent.action.SEND" }
        }
        assertEquals(1, sendFilters1.size, "Expected exactly 1 ACTION_SEND intent-filter after repeated calls.")
        val f1 = sendFilters1.single()
        assertEquals(
            setOf("android.intent.category.DEFAULT"),
            f1.children("category").mapNotNull { it.attribute("android:name") }.toSet(),
        )
        assertEquals(
            setOf("image/*", "video/*"),
            f1.children("data").mapNotNull { it.attribute("android:mimeType") }.toSet(),
        )

        // Case 2: Launcher fallback activity + partial existing ACTION_SEND filter (missing video/*)
        val app2 = FakeXmlElement("application").apply {
            appendChild("activity") {
                setAttribute("android:name", "com.locket.Locket.CustomLauncher")
                appendChild("intent-filter") {
                    appendChild("action") { setAttribute("android:name", "android.intent.action.MAIN") }
                    appendChild("category") { setAttribute("android:name", "android.intent.category.LAUNCHER") }
                }
                appendChild("intent-filter") {
                    appendChild("action") { setAttribute("android:name", "android.intent.action.SEND") }
                    appendChild("data") { setAttribute("android:mimeType", "image/*") }
                }
            }
        }
        app2.ensureMainActivityShareIntentFilter()
        app2.ensureMainActivityShareIntentFilter()

        val mainAct2 = app2.children("activity").single()
        val sendFilters2 = mainAct2.children("intent-filter").filter { filter ->
            filter.children("action").any { it.attribute("android:name") == "android.intent.action.SEND" }
        }
        assertEquals(1, sendFilters2.size, "Partial ACTION_SEND filter must be completed in place without duplicating.")
        val f2 = sendFilters2.single()
        assertEquals(1, f2.children("category").count { it.attribute("android:name") == "android.intent.category.DEFAULT" })
        assertEquals(1, f2.children("data").count { it.attribute("android:mimeType") == "image/*" })
        assertEquals(1, f2.children("data").count { it.attribute("android:mimeType") == "video/*" })
    }

    private class FakeXmlElement(
        override var tag: String,
        override var parent: XmlElement? = null,
    ) : XmlElement {
        private val childNodes = ArrayList<FakeXmlElement>()
        private val attrs = LinkedHashMap<String, String>()
        override var text: String = ""

        override val children: List<XmlElement>
            get() = childNodes.toList()

        override val attributeNames: List<String>
            get() = attrs.keys.toList()

        override fun attribute(name: String): String? = attrs[name]

        override fun setAttribute(name: String, value: String) {
            attrs[name] = value
        }

        override fun removeAttribute(name: String) {
            attrs.remove(name)
        }

        override fun elementByAttribute(name: String, value: String): XmlElement =
            elements().firstOrNull { it.attribute(name) == value }
                ?: error("No element with $name=$value")

        override fun insertChild(index: Int, tag: String, init: XmlElement.() -> Unit): XmlElement {
            val child = FakeXmlElement(tag, this)
            childNodes.add(index, child)
            child.init()
            return child
        }

        override fun insertCopy(index: Int, source: XmlElement): XmlElement {
            val copy = FakeXmlElement(source.tag, this)
            copy.text = source.text
            for (k in source.attributeNames) {
                source.attribute(k)?.let { copy.setAttribute(k, it) }
            }
            for (c in source.children) {
                copy.appendCopy(c)
            }
            childNodes.add(index, copy)
            return copy
        }

        override fun remove() {
            (parent as? FakeXmlElement)?.childNodes?.remove(this)
            parent = null
        }

        override fun removeChildren() {
            for (c in childNodes) c.parent = null
            childNodes.clear()
        }
    }

}
