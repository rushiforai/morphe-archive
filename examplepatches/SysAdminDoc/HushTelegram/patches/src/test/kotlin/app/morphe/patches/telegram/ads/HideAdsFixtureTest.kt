/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.ads

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import app.morphe.util.names.origRef
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origString
import app.morphe.util.names.tgMutableClassDefBy

/** The search row's `setAd`, which keeps the sponsored account the row's text for a screen reader asks about. */
internal fun storesASponsoredPeer(method: Method) = method.name == "setAd" && method.parameterTypes.map { it.toString() } == listOf(SPONSORED_PEER)

/**
 * Hide ads on each declared build: the messages controller's `getSponsoredMessages(long)`,
 * `VideoAds.load()` and global search's sponsored accounts request are all there, found by what
 * they build rather than by name, and the patch, run over the build's own classes, puts the
 * extension's question in front of each one and leaves the rest of the method alone. The search
 * row's text for a screen reader goes through the extension too, with the sponsored account.
 */
class HideAdsFixtureTest {
    private val videoAds = "Lorg/telegram/messenger/video/VideoAds;"
    private val ads = "Lapp/hushtelegram/extension/telegram/ads/Ads;"

    @Test
    fun `each declared build has all three ad requests, and the patch hooks them with nothing left to warn about`() {
        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val classes = FixtureDex.classes(build, setOf(MESSAGES_CONTROLLER, videoAds))
            assertEquals("$where: the messages controller and VideoAds", setOf(MESSAGES_CONTROLLER, videoAds), classes.keys)
            val searchClass = FixtureDex.classesWhere(build, { true }, ::asksForSponsoredPeers).single()
            val row = FixtureDex.classesWhere(build, { true }, ::storesASponsoredPeer).single()
            val words = FixtureDex.classes(build, setOf(LOCALE_CONTROLLER)).values

            val sponsored = classes.getValue(MESSAGES_CONTROLLER).methods.single { method ->
                method.origReturnType == "Lorg/telegram/messenger/MessagesController\$SponsoredMessagesInfo;" &&
                    method.origParameterTypes == listOf("J")
            }
            val video = classes.getValue(videoAds).methods.single { it.origName == "load" && it.parameterTypes.isEmpty() }
            val search = searchClass.methods.single(::asksForSponsoredPeers)

            val context = PatchContexts.of(ExtensionDex.classes() + classes.values + searchClass + row + words)
            val warnings = PatchLogCapture.warnings { hideAdsPatch.execute(context) }
            assertEquals("$where: the patch log", emptyList<String>(), warnings)

            assertSearchHooked(
                "$where: search", search,
                context.tgMutableClassDefBy(searchClass.type).methods.single { it.sameSignatureAs(search) },
            )

            assertRowNamed("$where: search row", row, context.tgMutableClassDefBy(row.type))
            val word = context.tgMutableClassDefBy(ads).methods.single { it.origName == "adWord" }.instructions()
            assertTrue("$where: the badge's word is Telegram's own", word.any { it.origRef()?.contains("LocaleController;->getString(I)") == true })

            assertHooked(
                "$where: getSponsoredMessages", sponsored,
                context.tgMutableClassDefBy(MESSAGES_CONTROLLER).methods.single { it.sameSignatureAs(sponsored) },
                "$ads->skipSponsoredMessages()Z", listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT),
            )
            assertHooked(
                "$where: VideoAds.load", video,
                context.tgMutableClassDefBy(videoAds).methods.single { it.sameSignatureAs(video) },
                "$ads->skipVideoAds()Z", listOf(Opcode.RETURN_VOID),
            )

            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "hideAds" }.instructions()
            assertEquals("$where: SettingsStatus.hideAds() answers true first", Opcode.CONST_4, status[0].opcode)
            assertEquals(1, (status[0] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(Opcode.RETURN, status[1].opcode)
            // A family flag alone can't prove all three independent targets were inserted.
            for (target in listOf("channelAds", "videoAds", "searchAds")) {
                val capability = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == target }.instructions()
                assertEquals("$where: $target is an injected build fact", Opcode.CONST_4, capability[0].opcode)
                assertEquals("$where: missing $target coverage", 1, (capability[0] as NarrowLiteralInstruction).narrowLiteral)
                assertEquals(Opcode.RETURN, capability[1].opcode)
            }
        }
    }

    @Test
    fun `a row that no longer tells a screen reader its text in one place costs only the badge's word`() {
        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val classes = FixtureDex.classes(build, setOf(MESSAGES_CONTROLLER, videoAds, LOCALE_CONTROLLER))
            val searchClass = FixtureDex.classesWhere(build, { true }, ::asksForSponsoredPeers).single()
            val row = FixtureDex.classesWhere(build, { true }, ::storesASponsoredPeer).single() as FixtureDex.FixtureClassDef
            val silent = FixtureDex.FixtureClassDef(row.versionCode, ImmutableClassDef(
                row.type, row.accessFlags, row.superclass, row.interfaces, row.sourceFile, row.annotations, row.fields,
                row.methods.filter { it.name != DESCRIBE },
            ))
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values + searchClass + silent)
            val warnings = PatchLogCapture.warnings { hideAdsPatch.execute(context) }
            assertEquals(
                where,
                listOf("Hide ads: the search row doesn't describe itself to a screen reader. A screen reader won't say that a sponsored search row is an ad."),
                warnings,
            )
            val word = context.tgMutableClassDefBy(ads).methods.single { it.origName == "adWord" }.instructions()
            assertEquals("$where: the word's stub is left alone", listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT), word.map { it.opcode })
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "hideAds" }.instructions()
            assertEquals("$where: the switch still works", 1, (status[0] as NarrowLiteralInstruction).narrowLiteral)
        }
    }

    /**
     * #187: with Telegram's sponsored message answered as none, Plus Messenger filled the slot at a
     * channel's end with an ad of its own from Google's ad SDK. On Plus every ad it loads itself now
     * asks the extension first: the banner loader gives its space back the way an empty banner does,
     * the native ad loaders start nothing, and the settings pages that keep a strip for a banner skip
     * it. The ad a user asks to watch for Plus's reward, and every other method of the classes read
     * here, Plus's ad-free check included, stay exactly as they were. Telegram's builds carry no ad
     * SDK, and the same run changes nothing in them.
     */
    @Test
    fun `Plus Messenger's own ads ask the extension first, and Telegram's builds have none to change`() {
        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val adClasses = FixtureDex.classesWhere(build, { true }) {
                it.buildsAdRequest() || it.loadsPlusUnit() || it.tellsABannerFailed() || it.mightStartABanner()
            }.distinctBy { it.type }
            val adMethods = adClasses.flatMap { it.methods }
            val loaders = adMethods.filter { it.buildsAdRequest() }
            val videoClass = FixtureDex.classes(build, setOf(videoAds)).values
            val context = PatchContexts.of(ExtensionDex.classes() + videoClass + adClasses.filter { it.type != videoAds })
            val warnings = PatchLogCapture.warnings { hideAdsPatch.execute(context) }
            assertEquals("$where: nothing about Plus's ads to warn about", emptyList<String>(), warnings.filter { "Plus" in it })
            fun patched(method: Method) = context.tgMutableClassDefBy(method.definingClass).methods.single { it.sameSignatureAs(method) }

            if (!where.startsWith("plus-")) {
                assertEquals("$where: Telegram builds no ad request", emptyList<String>(), loaders.map(::describe))
                assertEquals("$where: nor names Plus's ad units", emptyList<String>(), adMethods.filter { it.loadsPlusUnit() }.map(::describe))
                for (method in adMethods.filter { it.implementation != null }) {
                    assertEquals("$where: ${describe(method)} is left alone", method.kinds(), patched(method).kinds())
                }
                continue
            }

            val getters = adMethods.filter { it.loadsPlusUnit() && it.returnType == "Ljava/lang/String;" && it.parameterTypes.map(CharSequence::toString) == listOf("I") }
                .map(::describe).toSet()
            val own = loaders.filter { loader ->
                loader.instructions().none { it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH } &&
                    (loader.loadsPlusUnit() || loader.instructions().any { it.opcode == Opcode.INVOKE_STATIC && it.origRef()?.let(getters::contains) == true })
            }
            fun params(method: Method) = method.parameterTypes.map(CharSequence::toString)
            val banner = own.single { it.returnType == "V" && params(it) == listOf("Ljava/lang/String;") }
            val native = own.single { it.returnType == "Z" && params(it).size == 3 && params(it).take(2) == listOf("Landroid/content/Context;", "Z") }
            val chatList = own.single { it.returnType == "V" && params(it).isEmpty() }
            val rewarded = loaders.filter { it.loadsPlusUnit() && it !in own }
            assertTrue("$where: the ad a user asks to watch for the reward is Plus's too", rewarded.isNotEmpty())

            assertBannerSkipped(where, banner, patched(banner), adMethods)
            assertHooked("$where: Plus's native ad loader", native, patched(native), "$ads->skipPlusNativeAd()Z", listOf(Opcode.CONST_4, Opcode.RETURN))
            assertHooked("$where: Plus's chat list ad loader", chatList, patched(chatList), "$ads->skipPlusNativeAd()Z", listOf(Opcode.RETURN_VOID))

            val setup = adMethods.single { it.definingClass == banner.definingClass && "Landroid/widget/FrameLayout;" in params(it) &&
                it.instructions().any { call -> call.origRef() == describe(banner) } }
            val pages = adMethods.filter { it.name == "createView" && it.instructions().any { call -> call.origRef() == describe(setup) } }
            assertTrue("$where: Plus's settings pages start a banner", pages.isNotEmpty())
            pages.forEach { assertBannerSpaceSkipped("$where: ${it.definingClass}", it, patched(it), describe(setup)) }

            val hooked = (listOf(banner, native, chatList) + pages).map(::describe).toSet()
            for (method in adMethods.filter { it.implementation != null && describe(it) !in hooked }) {
                assertEquals("$where: ${describe(method)} is left alone", method.kinds(), patched(method).kinds())
            }
        }
    }

    /**
     * [patched], Plus's banner loader, first asks the extension. On true, before any ad view exists
     * or a retry is queued, it hides the loader's box and calls the screen listener's failure
     * method, the same field and call Plus's own failure listener makes after it hides the box, and
     * returns. On false it falls into every instruction [original] had.
     */
    private fun assertBannerSkipped(where: String, original: Method, patched: Method, adMethods: List<Method>) {
        val after = patched.instructions().filter { it.opcode != Opcode.NOP }
        val head = 11
        assertEquals("$where: the banner loader asks first", "$ads->skipPlusBanner()Z", after[0].origRef())
        assertEquals(
            "$where: the skip",
            listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.CONST_16, Opcode.INVOKE_VIRTUAL,
                Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.INVOKE_INTERFACE, Opcode.RETURN_VOID),
            after.subList(1, head).map { it.opcode },
        )
        val box = after[3].origRef()!!
        assertTrue("$where: the box is the loader's own", box.startsWith("${original.definingClass}->") && box.endsWith(":Landroid/widget/FrameLayout;"))
        assertTrue("$where: the loader fills that box", original.instructions().any { it.origRef() == box })
        assertEquals("$where: hidden", 8, (after[5] as NarrowLiteralInstruction).narrowLiteral)
        assertEquals("Landroid/view/View;->setVisibility(I)V", after[6].origRef())
        val failure = adMethods.single { it.tellsABannerFailed() && it.instructions().any { read -> read.origRef() == box } }.instructions()
        val listener = after[7].origRef()
        val failed = after[9].origRef()
        assertTrue(
            "$where: the same listener and call as Plus's failure listener",
            failure.indices.any { i -> failure[i].origRef() == listener && failure.drop(i + 1).take(2).any { it.origRef() == failed } },
        )
        val self = patched.implementation!!.registerCount - 2
        assertEquals("$where: the box is read from the loader itself", self, (after[3] as TwoRegisterInstruction).registerB)
        assertEquals("$where: so is the listener", self, (after[7] as TwoRegisterInstruction).registerB)
        val targets = branchTargets(patched)
        val at = patched.instructions().withIndex().filter { it.value.opcode != Opcode.NOP }.map { it.index }
        assertEquals("$where: false runs the loader", at[head], targets.getValue(at[2]))
        assertEquals("$where: no box, nothing to hide", at[7], targets.getValue(at[4]))
        assertEquals("$where: no listener, nothing to tell", at[10], targets.getValue(at[8]))
        assertEquals("$where: nothing else moved", original.kinds(), patched.kinds().drop(head))
    }

    /**
     * [patched], a Plus settings page's `createView`, asks the extension right before the test that
     * decides whether to keep a strip for the banner and start it, and on true clears the register
     * the test reads, so the page takes the way it takes with no banner. Every branch that led to
     * the test leads to the question, and nothing else moved.
     */
    private fun assertBannerSpaceSkipped(where: String, original: Method, patched: Method, setup: String) {
        val before = original.instructions()
        val after = patched.instructions()
        val hook = after.indexOfFirst { it.origRef() == "$ads->skipPlusBanner()Z" }
        assertTrue("$where: asks the extension", hook > 0)
        assertEquals(listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_16, Opcode.IF_EQZ), after.subList(hook + 1, hook + 5).map { it.opcode })
        val answer = (after[hook + 1] as OneRegisterInstruction).registerA
        assertEquals("$where: tests its own answer", answer, (after[hook + 2] as OneRegisterInstruction).registerA)
        val tested = (after[hook + 4] as OneRegisterInstruction).registerA
        assertTrue("$where: the answer's register is free", answer != tested)
        assertEquals("$where: true clears what the page's test reads", tested, (after[hook + 3] as OneRegisterInstruction).registerA)
        assertEquals(0, (after[hook + 3] as NarrowLiteralInstruction).narrowLiteral)
        val targets = branchTargets(patched)
        assertEquals("$where: false goes on to the page's own test", hook + 4, targets.getValue(hook + 2))
        val start = after.indexOfFirst { it.origRef() == setup }
        assertTrue("$where: the page's test skips the banner", targets.getValue(hook + 4) > start)
        assertTrue("$where: the test is on a switch the page reads", (maxOf(0, hook - 4) until hook).any { i ->
            before[i].opcode in setOf(Opcode.IGET_BOOLEAN, Opcode.SGET_BOOLEAN) && (before[i] as OneRegisterInstruction).registerA == tested
        })
        assertEquals("$where: the branches that led to the test lead to the question",
            branchTargets(original).values.count { it == hook }, targets.values.count { it == hook })
        assertEquals("$where: only the question's false reaches the test", listOf(hook + 2), targets.filterValues { it == hook + 4 }.keys.toList())
        assertEquals("$where: nothing else moved", original.kinds(), (after.subList(0, hook) + after.subList(hook + 4, after.size)).kinds())
    }

    private fun describe(method: Method) =
        "${method.definingClass}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"

    /** Opcodes as they run: payload padding left out, a goto the same whatever reach it grew to. */
    private fun List<Instruction>.kinds() = filter { it.opcode != Opcode.NOP }.map { if (it.opcode in GOTOS) Opcode.GOTO else it.opcode }
    private fun Method.kinds() = instructions().kinds()

    private fun Method.buildsAdRequest() = instructions().any { it.opcode == Opcode.NEW_INSTANCE && it.origRef() == AD_REQUEST }
    private fun Method.loadsPlusUnit() = instructions().any {
        (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((it as ReferenceInstruction).reference as StringReference).string.startsWith(PLUS_AD_UNITS)
    }
    private fun Method.tellsABannerFailed() = instructions().any {
        it.opcode == Opcode.CONST_STRING && ((it as ReferenceInstruction).reference as StringReference).string == PLUS_BANNER_FAILED
    }
    private fun Method.mightStartABanner() = name == "createView" && instructions().any {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.parameterTypes?.any { type -> type.toString() == "Landroid/widget/FrameLayout;" } == true
    }

    /**
     * [patched]'s text for a screen reader goes through the extension with the account the row's
     * `setAd` stored, right before the row hands it over, and nothing else moved.
     */
    private fun assertRowNamed(where: String, original: ClassDef, patched: ClassDef) {
        val stored = original.methods.single(::storesASponsoredPeer).instructions().single { it.opcode == Opcode.IPUT_OBJECT }
        val field = (stored as ReferenceInstruction).reference.toString()
        val before = original.methods.single { it.name == DESCRIBE }.instructions()
        val method = patched.methods.single { it.name == DESCRIBE }
        val after = method.instructions()
        assertEquals("$where: instructions added", before.size + 3, after.size)
        val read = after.indexOfFirst { it.opcode == Opcode.IGET_OBJECT && (it as ReferenceInstruction).reference.toString() == field }
        assertTrue("$where: reads the sponsored account", read > 0)
        val self = method.implementation!!.registerCount - 2
        val ad = after[read] as TwoRegisterInstruction
        assertEquals("$where: from the row itself", self, ad.registerB)
        val call = after[read + 1] as FiveRegisterInstruction
        assertEquals(
            "$ads->rowText(Ljava/lang/CharSequence;Ljava/lang/Object;)Ljava/lang/CharSequence;",
            (after[read + 1] as ReferenceInstruction).reference.origString(),
        )
        assertEquals("$where: hands over the account", ad.registerA, call.registerD)
        val hand = after[read + 3] as FiveRegisterInstruction
        assertTrue("$where: right before the row's text", after[read + 3].origRef()?.endsWith("AccessibilityNodeInfo;->setText(Ljava/lang/CharSequence;)V") == true)
        assertEquals("$where: the text goes in", hand.registerD, call.registerC)
        assertEquals("$where: and comes back", hand.registerD, (after[read + 2] as OneRegisterInstruction).registerA)
        assertTrue("$where: the account's register is its own", ad.registerA !in setOf(self, self + 1, hand.registerD))
        assertEquals("$where: nothing else moved", before.map { it.opcode }, (after.subList(0, read) + after.subList(read + 3, after.size)).map { it.opcode })
    }

    /**
     * [patched] starts with a call to [hook], reads its answer, skips the early return when it's
     * false, and otherwise runs [earlyReturn] before falling into every instruction [original] had,
     * unmoved.
     */
    private fun assertHooked(where: String, original: Method, patched: Method, hook: String, earlyReturn: List<Opcode>) {
        val before = original.instructions()
        val after = patched.instructions()
        val head = earlyReturn.size + 3
        assertEquals("$where: instructions added", before.size + head, after.size)
        assertEquals("$where: asks the extension first", Opcode.INVOKE_STATIC, after[0].opcode)
        assertEquals(hook, (after[0] as ReferenceInstruction).reference.origString())
        assertEquals(Opcode.MOVE_RESULT, after[1].opcode)
        assertEquals(Opcode.IF_EQZ, after[2].opcode)
        assertEquals("$where: the early return", earlyReturn, after.subList(3, head).map { it.opcode })
        assertEquals("$where: nothing else moved", before.map { it.opcode }, after.subList(head, after.size).map { it.opcode })
    }

    /**
     * [patched] asks the extension just before it builds `contacts.getSponsoredPeers`, and on true
     * jumps to the `goto` right above, Telegram's own way past the request. Every branch that led
     * to the request leads to the question now, so none can reach the request without asking, and
     * nothing else moved.
     */
    private fun assertSearchHooked(where: String, original: Method, patched: Method) {
        val before = original.instructions()
        val after = patched.instructions()
        assertEquals("$where: instructions added", before.size + 3, after.size)
        val hook = after.indexOfFirst { it.opcode == Opcode.INVOKE_STATIC && (it as ReferenceInstruction).reference.origString() == "$ads->skipSearchAds()Z" }
        assertTrue("$where: asks the extension", hook > 0)
        assertEquals(listOf(Opcode.MOVE_RESULT, Opcode.IF_NEZ, Opcode.NEW_INSTANCE), after.subList(hook + 1, hook + 4).map { it.opcode })
        assertEquals(GET_SPONSORED_PEERS, (after[hook + 3] as ReferenceInstruction).reference.origString())
        val targets = branchTargets(patched)
        // Up to 13.3 Telegram's way past is a goto right above; 13.4 branches past from the test itself.
        if (after[hook - 1].opcode == Opcode.GOTO) {
            assertEquals("$where: true jumps to that goto", hook - 1, targets.getValue(hook + 2))
        } else {
            assertTrue("$where: the skip is Telegram's own goto or test", after[hook - 1].opcode in setOf(Opcode.IF_NEZ, Opcode.IF_EQZ))
            assertEquals("$where: true jumps where that test does", targets.getValue(hook - 1), targets.getValue(hook + 2))
        }
        val sendIndex = after.indexOfFirst { it.origRef()?.contains("ConnectionsManager;->sendRequest(") == true }
        assertTrue("$where: the skip lands past the send", targets.getValue(hook - 1) > sendIndex)
        assertTrue("$where: no branch reaches the request without asking", targets.values.none { it == hook + 3 })
        assertEquals("$where: the branches that led to the request lead to the question", branchTargets(original).values.count { it == hook }, targets.values.count { it == hook })
        assertEquals("$where: nothing else moved", before.map { it.opcode }, (after.subList(0, hook) + after.subList(hook + 3, after.size)).map { it.opcode })
    }

    /** Each branch or goto's index, mapped to the index it jumps to. */
    private fun branchTargets(method: Method): Map<Int, Int> {
        val instructions = method.instructions()
        val address = IntArray(instructions.size + 1)
        instructions.forEachIndexed { i, it -> address[i + 1] = address[i] + it.codeUnits }
        return instructions.withIndex()
            .filter { (_, it) -> it is OffsetInstruction && it.opcode != Opcode.FILL_ARRAY_DATA && it.opcode != Opcode.PACKED_SWITCH && it.opcode != Opcode.SPARSE_SWITCH }
            .associate { (i, it) -> i to address.indexOf(address[i] + (it as OffsetInstruction).codeOffset) }
    }

    private fun asksForSponsoredPeers(method: Method) = method.parameterTypes.map { it.toString() } == listOf("I", "Ljava/lang/String;") &&
        method.instructions().any { it.opcode == Opcode.NEW_INSTANCE && (it as ReferenceInstruction).reference.origString() == GET_SPONSORED_PEERS }

    private fun Method.instructions(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

    private fun Method.sameSignatureAs(other: Method) = name == other.name && returnType == other.returnType &&
        parameterTypes.map { it.toString() } == other.parameterTypes.map { it.toString() }

    private companion object {
        const val DESCRIBE = "onInitializeAccessibilityNodeInfo"
        const val LOCALE_CONTROLLER = "Lorg/telegram/messenger/LocaleController;"
        val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
    }
}
