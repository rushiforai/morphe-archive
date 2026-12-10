// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/history/HistorySearchAndBookmarksPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit & real-bundle tests for HistorySearchAndBookmarksPatch (#7, #8)

package io.github.ryuuseiakira.locket.patches.locket.history

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDecoder
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class HistorySearchAndBookmarksPatchTest {

    @Test
    fun `patch metadata, category, compatibility, and dependencies are configured properly`() {
        assertEquals("History search, filters & bookmarks", historySearchAndBookmarksPatch.name)
        assertFalse(historySearchAndBookmarksPatch.description.isNullOrBlank())
        assertTrue(historySearchAndBookmarksPatch.default, "History search, filters & bookmarks patch must default ON.")
        assertEquals(Constants.CATEGORY_FEED_PRIVACY, historySearchAndBookmarksPatch.category)

        val compat = historySearchAndBookmarksPatch.compatibility?.singleOrNull()
        assertEquals("com.locket.Locket", compat?.packageName)
        assertTrue(compat?.targets?.any { it.version == "1.247.3" } == true)
        assertTrue(compat?.targets?.any { it.version == "1.247.2" } == true)
        assertTrue(compat?.targets?.any { it.version == "1.247.1" } == true)

        assertTrue(spoofSignaturePatch in historySearchAndBookmarksPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in historySearchAndBookmarksPatch.dependencies)

        assertEquals(
            "BookmarksVault(bookmark,bookmarks,filteredHistory)",
            HermesMutation.BookmarksVault().label,
        )

        val expectedDesc = checkNotNull(historySearchAndBookmarksPatch.description)
        assertTrue(
            expectedDesc.contains("sorted Custom category (Bookmark/Saved, Bookmarks Vault, Search) in the History Share & overflow menus"),
            "historySearchAndBookmarksPatch description must document the sorted Custom category in Share & overflow menus.",
        )
        val repoRoot = checkNotNull(HbcTestFixtures.locateRepoRoot()) {
            "Could not locate repo root from user.dir=${System.getProperty("user.dir")}"
        }
        val patchesListJson = File(repoRoot, "patches-list.json").readText()
        val entryMatch = Regex(
            """"name"\s*:\s*"History search, filters & bookmarks"\s*,\s*"description"\s*:\s*"((?:\\.|[^"\\])*)"""",
        ).find(patchesListJson)
        assertNotNull(entryMatch, "Expected 'History search, filters & bookmarks' entry in patches-list.json.")
        assertEquals(
            expectedDesc,
            entryMatch.groupValues[1],
            "patches-list.json description for 'History search, filters & bookmarks' must match HistorySearchAndBookmarksPatch.kt verbatim.",
        )

        val patchesMd = File(repoRoot, "PATCHES.md").readText()
        val mdRowMatch = Regex(
            """(?m)^\|\s*\*\*History search, filters (?:&|&amp;) bookmarks\*\*\s*\|\s*([^\r\n|]+?)\s*\|""",
        ).find(patchesMd)
        assertNotNull(mdRowMatch, "Expected '**History search, filters & bookmarks**' row in PATCHES.md.")
        assertEquals(
            expectedDesc,
            mdRowMatch.groupValues[1].trim().replace("&amp;", "&"),
            "PATCHES.md row for 'History search, filters & bookmarks' must match HistorySearchAndBookmarksPatch.kt verbatim.",
        )
    }

    @Test
    fun `feature IDs and default-ON in-app registry contract stay locked`() {
        assertEquals("history_search_filter", PatchFeatureId.HISTORY_SEARCH_FILTER)
        assertEquals("bookmarks_vault", PatchFeatureId.BOOKMARKS_VAULT)

        val repoRoot = checkNotNull(HbcTestFixtures.locateRepoRoot()) {
            "Could not locate repo root from user.dir=${System.getProperty("user.dir")}"
        }
        val featJava = File(
            repoRoot,
            "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchFeature.java",
        ).readText()

        val searchMatch = Regex(
            """HISTORY_SEARCH_FILTER\(\s*"history_search_filter",\s*"[^"]+",\s*"lp_history_search_filter",\s*"filteredHistory",\s*(true|false),\s*Section\.FEED_PRIVACY,\s*ToggleMode\.RESTART""",
            RegexOption.DOT_MATCHES_ALL,
        ).find(featJava)
        assertNotNull(searchMatch, "HISTORY_SEARCH_FILTER must be declared in Section.FEED_PRIVACY with ToggleMode.RESTART.")
        assertEquals("true", searchMatch.groupValues[1], "HISTORY_SEARCH_FILTER must default ON (true) in-app.")

        val bookmarkMatch = Regex(
            """BOOKMARKS_VAULT\(\s*"bookmarks_vault",\s*"[^"]+",\s*"lp_bookmarks_vault",\s*"bookmark",\s*(true|false),\s*Section\.FEED_PRIVACY,\s*ToggleMode\.RESTART""",
            RegexOption.DOT_MATCHES_ALL,
        ).find(featJava)
        assertNotNull(bookmarkMatch, "BOOKMARKS_VAULT must be declared in Section.FEED_PRIVACY with ToggleMode.RESTART.")
        assertEquals("true", bookmarkMatch.groupValues[1], "BOOKMARKS_VAULT must default ON (true) in-app.")
    }

    @Test
    fun `HistorySearchFilter and BookmarksVault validate cleanly in SOLO, FWD, and REV with openHistoryOverflow frameSize 24 and Home untouched`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()
        val origDoc = HbcDocument.parse(rawBundle)
        val homeId = origDoc.resolveStringIds(setOf("Home")).getValue("Home")
        origDoc.indexWantedFunctions(setOf(homeId))
        val origHomeFns = origDoc.functionsNamed(homeId)
        assertTrue(origHomeFns.isNotEmpty(), "Expected Home functions in real bundle.")

        fun verifyBundle(bytes: ByteArray, siteFns: List<Int>, label: String): HbcDocument {
            assertValidSha1Footer(bytes)
            val doc = HbcDocument.parse(bytes)
            assertEquals(origDoc.stringCount, doc.stringCount, "$label must add 0 new HBC strings.")
            for (fnIdx in siteFns.distinct()) {
                val meta = doc.readFunctionMeta(fnIdx)
                if (!meta.overflowed) {
                    assertTrue(
                        meta.frameSize <= HbcDocument.MAX_SMALL_FRAME_SIZE,
                        "$label fn#$fnIdx frameSize=${meta.frameSize} exceeds MAX_SMALL_FRAME_SIZE.",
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
                assertContentEquals(
                    origDoc.copySlice(origHome.codeOffset, origHome.codeSize),
                    doc.copySlice(curHome.codeOffset, curHome.codeSize),
                    "$label must leave Home fn#${origHome.index} unmodified (0 bytes changed).",
                )
            }
            return doc
        }

        // 1. SOLO: HistorySearchFilter
        val searchSolo = HermesPatcher.patch(rawBundle, HermesMutation.HistorySearchFilter())
        val searchDoc = verifyBundle(searchSolo.bytes, searchSolo.appliedSites.map { it.functionIndex }, "HistorySearchFilter SOLO")
        assertTrue(searchSolo.appliedSites.size >= 5, "Expected >= 5 sites for HistorySearchFilter, got ${searchSolo.appliedSites.size}")

        // 2. SOLO: BookmarksVault
        val bookmarkSolo = HermesPatcher.patch(rawBundle, HermesMutation.BookmarksVault())
        val bookmarkDoc = verifyBundle(bookmarkSolo.bytes, bookmarkSolo.appliedSites.map { it.functionIndex }, "BookmarksVault SOLO")
        val overflowSite = bookmarkSolo.appliedSites.firstOrNull { it.label.contains("openHistoryOverflow") }
        assertNotNull(overflowSite, "Expected openHistoryOverflow site in BookmarksVault.")
        val origOverflowMeta = origDoc.readFunctionMeta(overflowSite.functionIndex)
        val patchedOverflowMeta = bookmarkDoc.readFunctionMeta(overflowSite.functionIndex)
        assertEquals(24, origOverflowMeta.frameSize, "Expected stock openHistoryOverflow frameSize == 24.")
        assertEquals(24, patchedOverflowMeta.frameSize, "openHistoryOverflow MUST keep frameSize == 24 unchanged (CallBuiltin stackTop=true).")

        // 2b. Verify HistoryShareSheet TileGrid + actions.save custom category sites (Task 1)
        val tileGridSite = bookmarkSolo.appliedSites.firstOrNull { it.label.contains("TileGrid") }
        assertNotNull(tileGridSite, "Expected HistoryShareSheet.TileGrid site in BookmarksVault.")
        val actionsSaveSite = bookmarkSolo.appliedSites.firstOrNull { it.label.contains("actionsSave") }
        assertNotNull(actionsSaveSite, "Expected actions.save custom dispatcher site in BookmarksVault.")

        val origTgMeta = origDoc.readFunctionMeta(tileGridSite.functionIndex)
        val origTgCode = origDoc.copySlice(origTgMeta.codeOffset, origTgMeta.codeSize)
        val tgMeta = bookmarkDoc.readFunctionMeta(tileGridSite.functionIndex)
        val tgCode = bookmarkDoc.copySlice(tgMeta.codeOffset, tgMeta.codeSize)
        val tgStrIds = bookmarkDoc.resolveStringIds(
            setOf(
                "useCurrentHistoryMoment",
                "useHistoryMomentActions",
                "Custom",
                "ic_gold_heart",
                "ic_heart_outline",
                "bookmark-outline",
                "ic_search",
                "RNFBConfigModule",
                "paddingTop",
                "paddingBottom",
                "children",
                "slice",
                "push",
                "separator",
                "row",
            ),
        )
        var tgRowsReg = -1
        for (pc in HbcRewriterUtils.collectInsnPcs(origTgCode)) {
            val pno = HbcDecoder.decodePutNewOwnById(origTgCode, pc, origTgCode.size)
            if (pno != null && pno.stringId == tgStrIds.getValue("children")) {
                tgRowsReg = pno.valReg
            }
        }
        assertTrue(tgRowsReg >= 0, "Could not resolve TileGrid rRowsArray register in original bundle.")

        val tgPcs = HbcRewriterUtils.collectInsnPcs(tgCode)
        var hookMomentPc = -1
        var hookActionsPc = -1
        var firstConfigPc = -1
        var tgSliceCallPc = -1
        val foundStrs = mutableSetOf<Int>()
        val tgPutProps = mutableSetOf<Int>()
        val sliceStrId = tgStrIds.getValue("slice")
        val pushStrId = tgStrIds.getValue("push")
        for ((idx, pc) in tgPcs.withIndex()) {
            val g = HbcDecoder.decodeGetById(tgCode, pc, tgCode.size)
            if (g != null) {
                foundStrs.add(g.stringId)
                if (g.stringId == tgStrIds.getValue("useCurrentHistoryMoment") && hookMomentPc < 0) hookMomentPc = pc
                if (g.stringId == tgStrIds.getValue("useHistoryMomentActions") && hookActionsPc < 0) hookActionsPc = pc
                if (g.stringId == tgStrIds.getValue("RNFBConfigModule") && firstConfigPc < 0) firstConfigPc = pc
            }
            val pno = HbcDecoder.decodePutNewOwnById(tgCode, pc, tgCode.size)
            if (pno != null) {
                tgPutProps.add(pno.stringId)
            }
            val lcs = HbcRewriterUtils.readLoadConstStringId(tgCode, pc, tgCode.size)
            if (lcs != null) {
                foundStrs.add(lcs)
                if (lcs == tgStrIds.getValue("RNFBConfigModule") && firstConfigPc < 0) firstConfigPc = pc
            }
            if (idx > 0 &&
                tgCode[pc] == HbcOpcodes.OP_CALL1 &&
                (tgCode[pc + 1].toInt() and 0xFF) == tgRowsReg &&
                (tgCode[pc + 3].toInt() and 0xFF) == tgRowsReg
            ) {
                val prevGet = HbcDecoder.decodeGetById(tgCode, tgPcs[idx - 1], tgCode.size)
                if (prevGet != null &&
                    prevGet.objReg == tgRowsReg &&
                    prevGet.stringId == sliceStrId &&
                    prevGet.dstReg == (tgCode[pc + 2].toInt() and 0xFF)
                ) {
                    tgSliceCallPc = pc
                }
            }
        }
        assertTrue(hookMomentPc >= 0, "TileGrid must invoke useCurrentHistoryMoment.")
        assertTrue(hookActionsPc >= 0, "TileGrid must invoke useHistoryMomentActions.")
        assertTrue(firstConfigPc > hookMomentPc && firstConfigPc > hookActionsPc, "React hooks in TileGrid MUST run unconditionally before RNFBConfigModule checks.")
        assertTrue(tgStrIds.getValue("Custom") in foundStrs, "TileGrid must render Custom category label.")
        assertTrue(tgStrIds.getValue("ic_gold_heart") in foundStrs, "TileGrid must reference ic_gold_heart.")
        assertTrue(tgStrIds.getValue("ic_heart_outline") in foundStrs, "TileGrid must reference ic_heart_outline.")
        assertTrue(tgStrIds.getValue("bookmark-outline") in foundStrs, "TileGrid must reference bookmark-outline.")
        assertTrue(tgStrIds.getValue("ic_search") in foundStrs, "TileGrid must reference ic_search.")
        assertTrue(tgStrIds.getValue("separator") in foundStrs, "TileGrid Custom wrapper must key divider with 'separator'.")
        assertTrue(tgStrIds.getValue("row") in foundStrs, "TileGrid Custom wrapper must key tiles row with 'row'.")
        assertTrue(tgStrIds.getValue("paddingTop") in tgPutProps, "TileGrid Custom header style must set paddingTop.")
        assertTrue(tgStrIds.getValue("paddingBottom") in tgPutProps, "TileGrid Custom header style must set paddingBottom.")
        assertTrue(tgSliceCallPc >= 0, "TileGrid must clone rRowsArray via slice() before pushing Custom wrapper.")
        val rowsPushCount = tgPcs.withIndex().count { (idx, pc) ->
            idx > 0 &&
                pc > tgSliceCallPc &&
                tgCode[pc] == HbcOpcodes.OP_CALL2 &&
                (tgCode[pc + 3].toInt() and 0xFF) == tgRowsReg &&
                HbcDecoder.decodeGetById(tgCode, tgPcs[idx - 1], tgCode.size)?.let { prevGet ->
                    prevGet.objReg == tgRowsReg &&
                        prevGet.stringId == pushStrId &&
                        prevGet.dstReg == (tgCode[pc + 2].toInt() and 0xFF)
                } == true
        }
        assertEquals(
            1,
            rowsPushCount,
            "TileGrid must push exactly 1 single <View key=\"Custom\"> wrapper onto rRowsArray via push() after slice().",
        )

        // 2c. Verify Java bridge routes locket:open:bookmarks gated on BOOKMARKS_VAULT
        val repoRoot = checkNotNull(HbcTestFixtures.locateRepoRoot())
        val bridgeJava = File(
            repoRoot,
            "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketBridgeDispatcher.java",
        ).readText()
        assertTrue(
            bridgeJava.contains("\"bookmarks\".equals(target)") && bridgeJava.contains("LocketBookmarksDialog.show("),
            "LocketBridgeDispatcher must route locket:open:bookmarks to LocketBookmarksDialog.show().",
        )

        // 2d. Verify Task 2: openHistoryOverflow separate Custom group + FloatingActionSheet group header
        val ovCode = bookmarkDoc.copySlice(patchedOverflowMeta.codeOffset, patchedOverflowMeta.codeSize)
        val ovStrIds = bookmarkDoc.resolveStringIds(setOf("Custom", "title", "push", "unshift", "bookmark-outline", "ic_search"))
        val ovFoundStrs = mutableSetOf<Int>()
        for (pc in HbcRewriterUtils.collectInsnPcs(ovCode)) {
            HbcDecoder.decodeGetById(ovCode, pc, ovCode.size)?.let { ovFoundStrs.add(it.stringId) }
            HbcDecoder.decodePutNewOwnById(ovCode, pc, ovCode.size)?.let { ovFoundStrs.add(it.stringId) }
            HbcRewriterUtils.readPutByIdStringId(ovCode, pc)?.let { ovFoundStrs.add(it) }
            HbcRewriterUtils.readLoadConstStringId(ovCode, pc, ovCode.size)?.let { ovFoundStrs.add(it) }
        }
        assertTrue(ovStrIds.getValue("Custom") in ovFoundStrs, "openHistoryOverflow must label custom group with 'Custom'.")
        assertTrue(ovStrIds.getValue("title") in ovFoundStrs, "openHistoryOverflow must set customGroup.title.")
        assertTrue(ovStrIds.getValue("bookmark-outline") in ovFoundStrs, "openHistoryOverflow must include Bookmarks vault item (bookmark-outline).")
        assertTrue(ovStrIds.getValue("ic_search") in ovFoundStrs, "openHistoryOverflow must include Search item (ic_search).")
        assertTrue(ovStrIds.getValue("unshift") !in ovFoundStrs, "openHistoryOverflow must push a separate Custom group, not unshift into actionGroups[0].")

        val mapperSite = bookmarkSolo.appliedSites.firstOrNull { it.label.contains("overflowGroupMapper") }
        assertNotNull(mapperSite, "Expected openHistoryOverflow blur group mapper site in BookmarksVault.")
        val mapperMeta = bookmarkDoc.readFunctionMeta(mapperSite.functionIndex)
        val mapperCode = bookmarkDoc.copySlice(mapperMeta.codeOffset, mapperMeta.codeSize)
        val titleStrId = bookmarkDoc.resolveStringIds(setOf("title")).getValue("title")
        val mapperReadsTitle = HbcRewriterUtils.collectInsnPcs(mapperCode)
            .any { HbcDecoder.decodeGetById(mapperCode, it, mapperCode.size)?.stringId == titleStrId }
        val mapperWritesTitle = HbcRewriterUtils.collectInsnPcs(mapperCode).any { pc ->
            HbcDecoder.decodePutNewOwnById(mapperCode, pc, mapperCode.size)?.stringId == titleStrId ||
                HbcRewriterUtils.readPutByIdStringId(mapperCode, pc) == titleStrId
        }
        assertTrue(mapperReadsTitle, "Blur group mapper must read group.title before returning mapped array.")
        assertTrue(mapperWritesTitle, "Blur group mapper must copy group.title onto mapped array.")

        val fasHeaderSite = bookmarkSolo.appliedSites.firstOrNull { it.label.contains("FloatingActionSheet") }
        assertNotNull(fasHeaderSite, "Expected FloatingActionSheet group header site in BookmarksVault.")
        val fasMeta = bookmarkDoc.readFunctionMeta(fasHeaderSite.functionIndex)
        val fasCode = bookmarkDoc.copySlice(fasMeta.codeOffset, fasMeta.codeSize)
        val fasStrIds = bookmarkDoc.resolveStringIds(setOf("title", "LocketText", "uppercase", "letterSpacing"))
        val fasFoundStrs = mutableSetOf<Int>()
        var fasTitleReg = -1
        var fasLocketTextReg = -1
        val fasPcs = HbcRewriterUtils.collectInsnPcs(fasCode)
        for (pc in fasPcs) {
            HbcDecoder.decodeGetById(fasCode, pc, fasCode.size)?.let {
                fasFoundStrs.add(it.stringId)
                if (it.stringId == fasStrIds.getValue("title")) fasTitleReg = it.dstReg
                if (it.stringId == fasStrIds.getValue("LocketText")) fasLocketTextReg = it.dstReg
            }
            HbcDecoder.decodePutNewOwnById(fasCode, pc, fasCode.size)?.let { fasFoundStrs.add(it.stringId) }
            HbcRewriterUtils.readLoadConstStringId(fasCode, pc, fasCode.size)?.let { fasFoundStrs.add(it) }
        }
        assertTrue(fasStrIds.getValue("title") in fasFoundStrs, "FloatingActionSheet group renderer must check group.title.")
        assertTrue(fasStrIds.getValue("LocketText") in fasFoundStrs, "FloatingActionSheet group renderer must render LocketText header.")
        assertTrue(fasStrIds.getValue("uppercase") in fasFoundStrs, "FloatingActionSheet header must use uppercase styling.")
        assertTrue(fasTitleReg >= 0 && fasLocketTextReg >= 0, "Expected hTitle and hLocketText registers in FloatingActionSheet group renderer.")
        val fasHeaderHasKeyCall4 = fasPcs.any { pc ->
            fasCode[pc] == HbcOpcodes.OP_CALL4 &&
                (fasCode[pc + 4].toInt() and 0xFF) == fasLocketTextReg &&
                (fasCode[pc + 6].toInt() and 0xFF) == fasTitleReg
        }
        assertTrue(
            fasHeaderHasKeyCall4,
            "FloatingActionSheet LocketText header must be emitted via OP_CALL4 jsx(hLocketText, props, hTitle) with stable React key.",
        )

        // 3. Combined FWD & REV with all History/Feed/Overflow partners (Review Focus #4)
        val combinedBatch = listOf(
            HermesMutation.CommandChannel,
            HermesMutation.FriendDirectorySync,
            HermesMutation.HistorySearchFilter(),
            HermesMutation.BookmarksVault(),
            HermesMutation.LocalFriendMute(),
            HermesMutation.BulkSaveMoments,
            HermesMutation.GhostMomentManualView(),
            HermesMutation.UnlockUnsendAndDelete(),
            HermesMutation.DoubleTapQuickReact(),
            HermesMutation.CoverScreenLayout(),
        )
        val fwd = HermesPatcher.patch(rawBundle, combinedBatch)
        val rev = HermesPatcher.patch(rawBundle, combinedBatch.reversed())
        val fwdDoc = verifyBundle(fwd.bytes, fwd.appliedSites.map { it.functionIndex }, "Combined FWD")
        val revDoc = verifyBundle(rev.bytes, rev.appliedSites.map { it.functionIndex }, "Combined REV")

        assertEquals(
            fwd.appliedSites.map { it.functionIndex }.toSet(),
            rev.appliedSites.map { it.functionIndex }.toSet(),
            "FWD and REV batches must touch the exact same set of functions.",
        )
        assertEquals(24, fwdDoc.readFunctionMeta(overflowSite.functionIndex).frameSize, "FWD openHistoryOverflow must keep frameSize == 24.")
        assertEquals(24, revDoc.readFunctionMeta(overflowSite.functionIndex).frameSize, "REV openHistoryOverflow must keep frameSize == 24.")
        // Verify HistoryProvider itself has frameSize <= 127 in both FWD & REV
        val hpSite = searchSolo.appliedSites.first { it.label.contains("HistoryProvider") }
        assertTrue(fwdDoc.readFunctionMeta(hpSite.functionIndex).frameSize <= 127)
        assertTrue(revDoc.readFunctionMeta(hpSite.functionIndex).frameSize <= 127)
        assertTrue(searchDoc.readFunctionMeta(hpSite.functionIndex).frameSize <= 127)
    }

    @Test
    fun `CommandChannel handles pill, snapshots, saved, and mode rev updates with 0 new HBC strings`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()
        val bundle12473 = HbcTestFixtures.locateRepoRoot()?.parentFile
            ?.let { File(it, "sandbox/out/bundle_12473.hbc") }
            ?.takeIf { it.isFile }
        val targets = listOfNotNull("bundle_12472" to rawBundle, bundle12473?.let { "bundle_12473" to it.readBytes() })

        for ((name, bytes) in targets) {
            val origDoc = HbcDocument.parse(bytes)
            val res = HermesPatcher.patch(bytes, HermesMutation.CommandChannel)
            assertValidSha1Footer(res.bytes)
            val doc = HbcDocument.parse(res.bytes)
            assertEquals(origDoc.stringCount, doc.stringCount, "$name CommandChannel must add 0 new HBC strings.")

            for (site in res.appliedSites) {
                val meta = doc.readFunctionMeta(site.functionIndex)
                val code = doc.copySlice(meta.codeOffset, meta.codeSize)
                HbcValidator.validateFunction(
                    doc = doc,
                    code = code,
                    frameSize = meta.frameSize,
                    highestReadCacheIndex = meta.highestReadCacheIndex,
                    exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, meta),
                )
            }

            val handlerSite = res.appliedSites.firstOrNull { it.label.endsWith(":handler") }
            assertNotNull(handlerSite, "$name expected CommandChannel:handler site.")
            val hMeta = doc.readFunctionMeta(handlerSite.functionIndex)
            val hCode = doc.copySlice(hMeta.codeOffset, hMeta.codeSize)
            val sids = doc.resolveStringIds(
                setOf("pill", "snapshots", "saved", "mode", "bookmarks", "filter", "filteredHistory", "rev"),
            )
            assertEquals(8, sids.size, "$name missing expected CommandChannel string IDs.")

            val lcsStrings = mutableSetOf<Int>()
            val idOpStrings = mutableSetOf<Int>()
            for (pc in HbcRewriterUtils.collectInsnPcs(hCode)) {
                HbcRewriterUtils.readLoadConstStringId(hCode, pc, hCode.size)?.let { lcsStrings.add(it) }
                HbcDecoder.decodeGetById(hCode, pc, hCode.size)?.let { idOpStrings.add(it.stringId) }
                HbcDecoder.decodePutNewOwnById(hCode, pc, hCode.size)?.let { idOpStrings.add(it.stringId) }
                HbcRewriterUtils.readPutByIdStringId(hCode, pc)?.let { idOpStrings.add(it) }
            }
            for ((key, sid) in sids) {
                assertTrue(sid in lcsStrings, "$name CommandChannel handler must reference '$key' via LoadConstString.")
            }
            assertFalse(
                sids.getValue("saved") in idOpStrings,
                "$name CommandChannel handler must NEVER use GetById/PutById on non-Identifier 'saved'.",
            )
        }
    }

    @Test
    fun `HistorySearchFilter merges bookmark snapshots in FilterEffect and adds HistoryHeader mode indicators across 12472 and 12473`() {
        val raw12472 = HbcTestFixtures.requireRealBundle()
        val bundle12473File = HbcTestFixtures.locateRepoRoot()?.parentFile
            ?.let { File(it, "sandbox/out/bundle_12473.hbc") }
        val targets = buildList {
            add("bundle_12472" to raw12472)
            if (bundle12473File != null && bundle12473File.isFile) {
                add("bundle_12473" to bundle12473File.readBytes())
            }
        }
        assertTrue(targets.size >= 1)

        for ((name, rawBytes) in targets) {
            val origDoc = HbcDocument.parse(rawBytes)
            val solo = HermesPatcher.patch(rawBytes, HermesMutation.HistorySearchFilter())
            val batch = listOf(
                HermesMutation.CommandChannel,
                HermesMutation.FriendDirectorySync,
                HermesMutation.HistorySearchFilter(),
                HermesMutation.BookmarksVault(),
                HermesMutation.VideoPlaybackControl(),
                HermesMutation.KeepDeletedLockets(),
                HermesMutation.CoverScreenLayout(),
            )
            val fwd = HermesPatcher.patch(rawBytes, batch)
            val rev = HermesPatcher.patch(rawBytes, batch.reversed())

            for ((label, res) in listOf("SOLO" to solo, "FWD" to fwd, "REV" to rev)) {
                assertValidSha1Footer(res.bytes)
                val doc = HbcDocument.parse(res.bytes)
                assertEquals(origDoc.stringCount, doc.stringCount, "$name $label must add 0 new HBC strings.")
                for (site in res.appliedSites) {
                    val meta = doc.readFunctionMeta(site.functionIndex)
                    val code = doc.copySlice(meta.codeOffset, meta.codeSize)
                    HbcValidator.validateFunction(
                        doc = doc,
                        code = code,
                        frameSize = meta.frameSize,
                        highestReadCacheIndex = meta.highestReadCacheIndex,
                        exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, meta),
                    )
                }
            }
            assertEquals(
                fwd.appliedSites.map { it.functionIndex }.toSet(),
                rev.appliedSites.map { it.functionIndex }.toSet(),
                "$name FWD and REV must touch identical function indices.",
            )

            val doc = HbcDocument.parse(solo.bytes)
            // 1. FilterEffect keeps frameSize == 20 and invokes pushFilter0 twice with `this === 1`
            val feSite = solo.appliedSites.firstOrNull { it.label.endsWith(":FilterEffect") }
            assertNotNull(feSite, "$name expected HistorySearchFilter:FilterEffect site.")
            val origFe = origDoc.readFunctionMeta(feSite.functionIndex)
            val patchedFe = doc.readFunctionMeta(feSite.functionIndex)
            assertEquals(20, origFe.frameSize, "$name stock FilterEffect expected frameSize == 20.")
            assertEquals(20, patchedFe.frameSize, "$name FilterEffect MUST keep frameSize == 20 (CallBuiltin stackTop=true).")

            val push0Site = solo.appliedSites.firstOrNull { it.label.endsWith(":pushFilter0") }
            assertNotNull(push0Site, "$name expected HistorySearchFilter:pushFilter0 site.")
            val feCode = doc.copySlice(patchedFe.codeOffset, patchedFe.codeSize)
            val feClosures = HbcDecoder.collectChildClosures(feCode, generatorsOnly = false)
            assertTrue(
                feClosures.count { it == push0Site.functionIndex } >= 3,
                "$name FilterEffect must create closure fn#${push0Site.functionIndex} at stock site + fast-path + sortBy-path.",
            )

            // 2. pushFilter0 carries snapshot merge (`snapshots`, `Array`, `isArray`, `Number`)
            val p0Meta = doc.readFunctionMeta(push0Site.functionIndex)
            val p0Code = doc.copySlice(p0Meta.codeOffset, p0Meta.codeSize)
            assertFalse(HbcDecoder.containsStackTopCallOp(p0Code), "$name pushFilter0 must remain stackTop=false.")
            val p0Strs = doc.resolveStringIds(setOf("snapshots", "Array", "isArray", "Number", "canonical_uid", "date", "seconds"))
            val p0Found = collectAllReferencedStrings(p0Code)
            for ((k, sid) in p0Strs) {
                assertTrue(sid in p0Found, "$name pushFilter0 snapshot merge must reference '$k'.")
            }

            // 3. HistoryHeader quick-action pill + mode indicators + bridge child closure (actions 1..8)
            val hdrSite = solo.appliedSites.firstOrNull { it.label.endsWith(":HistoryHeader") }
            assertNotNull(hdrSite, "$name expected HistorySearchFilter:HistoryHeader site.")
            val origHdrMeta = origDoc.readFunctionMeta(hdrSite.functionIndex)
            val hdrMeta = doc.readFunctionMeta(hdrSite.functionIndex)
            val hdrCode = doc.copySlice(hdrMeta.codeOffset, hdrMeta.codeSize)
            assertFalse(HbcDecoder.containsStackTopCallOp(hdrCode), "$name HistoryHeader must remain stackTop=false.")
            assertTrue(hdrMeta.frameSize <= HbcDocument.MAX_SMALL_FRAME_SIZE)
            val hdrStrs = doc.resolveStringIds(
                setOf(
                    "useState", "mode", "m", "filter", "bookmark", "q", "media", "from", "all",
                    "TouchableOpacity", "Text", "View", "jsx", "jsxs",
                    "LocketVectorDrawable", "resourceName", "resizeMode", "contain", "tintColor", "width", "height",
                    "bookmark-outline", "bookmark-filled", "ic_search", "ic_activity_sparkles", "ic_close",
                    "historyZoomStyle", "default",
                    "layoutState", "active", "position", "absolute", "pointerEvents", "box-none",
                    "useDimensions", "REACTION_BAR_HEIGHT", "appHeight", "appWidth", "headerHeight", "insets",
                    "rgba(255, 255, 255, 0.08)", "rgba(255, 255, 255, 0.12)", "rgba(255, 255, 255, 0.84)",
                    "#FFB800", "600",
                    "Search", "B", "bookmarks", "slice", "activeOpacity", "hitSlop",
                    "onLongPress", "delayLongPress", "pill", "saved", "moment", "authUserId",
                ),
            )
            val hdrFound = collectAllReferencedStrings(hdrCode)
            for ((k, sid) in hdrStrs) {
                assertTrue(sid in hdrFound, "$name HistoryHeader must reference '$k'.")
            }
            val unusedHeartStrs = doc.resolveStringIds(setOf("ic_heart_outline", "ic_gold_heart"))
            for ((k, sid) in unusedHeartStrs) {
                assertFalse(
                    sid in hdrFound,
                    "$name HistoryHeader must use the unified bookmark ribbon, not '$k'.",
                )
            }

            val hdrIdOpStrings = collectIdOpStrings(hdrCode)
            for (nonId in listOf(
                "saved", "#FFB800", "rgba(255, 255, 255, 0.84)", "600",
                "rgba(255, 255, 255, 0.08)", "rgba(255, 255, 255, 0.12)",
                "bookmark-outline", "bookmark-filled", "ic_search", "ic_activity_sparkles", "ic_close",
            )) {
                assertFalse(
                    hdrStrs.getValue(nonId) in hdrIdOpStrings,
                    "$name HistoryHeader must NEVER use GetById/PutById/PutNewOwnById on non-Identifier '$nonId'.",
                )
            }

            val origHdrCode = origDoc.copySlice(origHdrMeta.codeOffset, origHdrMeta.codeSize)
            val viewAndDefault = origDoc.resolveStringIds(setOf("View", "default"))
            val directRnSlot = findDirectLoadEnvSlotBeforeGetById(origHdrCode, viewAndDefault.getValue("View"))
            assertTrue(directRnSlot >= 0, "$name expected direct LoadEnv -> GetById('View') in stock HistoryHeader.")
            val defaultId = viewAndDefault.getValue("default")
            assertEquals(
                countIdOpString(origHdrCode, defaultId) + 1,
                countIdOpString(hdrCode, defaultId),
                "$name HistoryHeader trampoline must add 1 .default dereference for Animated.View while keeping rRnMod direct.",
            )
            assertEquals(
                directRnSlot,
                findDirectLoadEnvSlotBeforeGetById(hdrCode, hdrStrs.getValue("TouchableOpacity")),
                "$name HistoryHeader must load TouchableOpacity from direct react-native env slot.",
            )
            val pubSite = solo.appliedSites.firstOrNull { it.label.endsWith(":HistoryDrawablePublisher") }
            assertNotNull(pubSite, "$name expected HistoryDrawablePublisher site.")
            val pubMeta = doc.readFunctionMeta(pubSite.functionIndex)
            assertTrue(pubMeta.frameSize <= 40, "$name FriendsDropdownButton must stay unmodified except tiny LVD publisher.")

            val hdrOnPressSite = solo.appliedSites.firstOrNull { it.label.endsWith(":HistoryHeader.onPress") }
            assertNotNull(hdrOnPressSite, "$name expected HistorySearchFilter:HistoryHeader.onPress site.")
            val hopMeta = doc.readFunctionMeta(hdrOnPressSite.functionIndex)
            val hopCode = doc.copySlice(hopMeta.codeOffset, hopMeta.codeSize)
            assertFalse(HbcDecoder.containsStackTopCallOp(hopCode), "$name HistoryHeader.onPress must remain stackTop=false.")
            val hopStrs = doc.resolveStringIds(
                setOf(
                    "VolumeKeyModule", "addListener", "locket", ":", "open", "clear", "_",
                    "bookmarks", "search", "mode", "rev", "function", "moment", "JSON",
                    "stringify", "bookmark", "history", "filter", "vi", "p", "confirm", "String",
                ),
            )
            val hopFound = collectAllReferencedStrings(hopCode)
            for ((k, sid) in hopStrs) {
                assertTrue(sid in hopFound, "$name HistoryHeader.onPress must reference '$k'.")
            }
            val openUrlId = doc.resolveStringIds(setOf("openURL"))["openURL"]
            if (openUrlId != null) {
                assertFalse(openUrlId in hopFound, "$name HistoryHeader.onPress must NEVER use Linking.openURL.")
            }
        }
    }

    @Test
    fun `BookmarksVault publishes active HistoryCell moment keeping frameSize 59 and commutes with KeepDeletedLockets across 12472 and 12473`() {
        val raw12472 = HbcTestFixtures.requireRealBundle()
        val bundle12473File = HbcTestFixtures.locateRepoRoot()?.parentFile
            ?.let { File(it, "sandbox/out/bundle_12473.hbc") }
        val targets = buildList {
            add("bundle_12472" to raw12472)
            if (bundle12473File != null && bundle12473File.isFile) {
                add("bundle_12473" to bundle12473File.readBytes())
            }
        }
        assertTrue(targets.isNotEmpty())

        for ((name, rawBytes) in targets) {
            val origDoc = HbcDocument.parse(rawBytes)
            val solo = HermesPatcher.patch(rawBytes, HermesMutation.BookmarksVault())
            val batch = buildList {
                add(HermesMutation.CommandChannel)
                add(HermesMutation.FriendDirectorySync)
                add(HermesMutation.HistorySearchFilter())
                add(HermesMutation.BookmarksVault())
                add(HermesMutation.VideoPlaybackControl())
                add(HermesMutation.KeepDeletedLockets())
                if (name == "bundle_12472") {
                    add(HermesMutation.GhostMomentManualView())
                }
                add(HermesMutation.CoverScreenLayout())
            }
            val fwd = HermesPatcher.patch(rawBytes, batch)
            val rev = HermesPatcher.patch(rawBytes, batch.reversed())

            for ((label, res) in listOf("SOLO" to solo, "FWD" to fwd, "REV" to rev)) {
                assertValidSha1Footer(res.bytes)
                val doc = HbcDocument.parse(res.bytes)
                assertEquals(origDoc.stringCount, doc.stringCount, "$name $label must add 0 new HBC strings.")
                for (site in res.appliedSites) {
                    val meta = doc.readFunctionMeta(site.functionIndex)
                    val code = doc.copySlice(meta.codeOffset, meta.codeSize)
                    HbcValidator.validateFunction(
                        doc = doc,
                        code = code,
                        frameSize = meta.frameSize,
                        highestReadCacheIndex = meta.highestReadCacheIndex,
                        exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, meta),
                    )
                }
            }
            assertEquals(
                fwd.appliedSites.map { it.functionIndex }.toSet(),
                rev.appliedSites.map { it.functionIndex }.toSet(),
                "$name FWD and REV must touch identical function indices.",
            )

            val hcSite = solo.appliedSites.firstOrNull { it.label.endsWith(":HistoryCell") }
            assertNotNull(hcSite, "$name expected BookmarksVault:HistoryCell site.")

            val origHcMeta = origDoc.readFunctionMeta(hcSite.functionIndex)
            assertEquals(59, origHcMeta.frameSize, "$name stock HistoryCell expected frameSize == 59.")
            val origClosures = HbcDecoder.collectChildClosures(
                origDoc.copySlice(origHcMeta.codeOffset, origHcMeta.codeSize),
                generatorsOnly = false,
            ).toSet()
            for ((label, res) in listOf("SOLO" to solo, "FWD" to fwd, "REV" to rev)) {
                val doc = HbcDocument.parse(res.bytes)
                val patchedHcMeta = doc.readFunctionMeta(hcSite.functionIndex)
                assertEquals(59, patchedHcMeta.frameSize, "$name $label HistoryCell MUST keep frameSize == 59.")
                val hcCode = doc.copySlice(patchedHcMeta.codeOffset, patchedHcMeta.codeSize)
                assertEquals(
                    origClosures,
                    HbcDecoder.collectChildClosures(hcCode, generatorsOnly = false).toSet(),
                    "$name $label HistoryCell must not add or drop child closures.",
                )
            }

            val soloDoc = HbcDocument.parse(solo.bytes)
            val hcMeta = soloDoc.readFunctionMeta(hcSite.functionIndex)
            val hcCode = soloDoc.copySlice(hcMeta.codeOffset, hcMeta.codeSize)
            val pubStrs = soloDoc.resolveStringIds(
                setOf("authUserId", "item", "index", "currentMomentIndex", "moment", "m", "function", "setTimeout"),
            )
            val hcFound = collectAllReferencedStrings(hcCode)
            for ((k, sid) in pubStrs) {
                assertTrue(sid in hcFound, "$name HistoryCell publisher must reference '$k'.")
            }
        }
    }

    private fun collectIdOpStrings(code: ByteArray): Set<Int> {
        val out = mutableSetOf<Int>()
        for (pc in HbcRewriterUtils.collectInsnPcs(code)) {
            HbcDecoder.decodeGetById(code, pc, code.size)?.let { out.add(it.stringId) }
            HbcDecoder.decodePutNewOwnById(code, pc, code.size)?.let { out.add(it.stringId) }
            HbcRewriterUtils.readPutByIdStringId(code, pc)?.let { out.add(it) }
        }
        return out
    }

    private fun countIdOpString(code: ByteArray, stringId: Int): Int {
        var count = 0
        for (pc in HbcRewriterUtils.collectInsnPcs(code)) {
            if (HbcDecoder.decodeGetById(code, pc, code.size)?.stringId == stringId) count++
            if (HbcDecoder.decodePutNewOwnById(code, pc, code.size)?.stringId == stringId) count++
            if (HbcRewriterUtils.readPutByIdStringId(code, pc) == stringId) count++
        }
        return count
    }

    private fun findDirectLoadEnvSlotBeforeGetById(code: ByteArray, stringId: Int): Int {
        val regEnvSlot = HashMap<Int, Int>()
        for (pc in HbcRewriterUtils.collectInsnPcs(code)) {
            val le = HbcDecoder.decodeLoadFromEnvironment(code, pc, code.size)
            if (le != null) {
                regEnvSlot[le.dstReg] = le.slot
                continue
            }
            val g = HbcDecoder.decodeGetById(code, pc, code.size)
            if (g != null) {
                if (g.stringId == stringId) {
                    regEnvSlot[g.objReg]?.let { return it }
                }
                regEnvSlot.remove(g.dstReg)
                continue
            }
            val access = HbcOpcodes.instructionRegAccess(code, pc, code.size)
            for (w in access.writes) regEnvSlot.remove(w)
        }
        return -1
    }

    private fun collectAllReferencedStrings(code: ByteArray): Set<Int> {
        val out = mutableSetOf<Int>()
        for (pc in HbcRewriterUtils.collectInsnPcs(code)) {
            HbcDecoder.decodeGetById(code, pc, code.size)?.let { out.add(it.stringId) }
            HbcDecoder.decodePutNewOwnById(code, pc, code.size)?.let { out.add(it.stringId) }
            HbcRewriterUtils.readPutByIdStringId(code, pc)?.let { out.add(it) }
            HbcRewriterUtils.readLoadConstStringId(code, pc, code.size)?.let { out.add(it) }
        }
        return out
    }

}
