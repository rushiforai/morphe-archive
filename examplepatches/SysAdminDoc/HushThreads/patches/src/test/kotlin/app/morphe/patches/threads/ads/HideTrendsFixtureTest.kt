/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.ads

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.download.TreeModelFixtures
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Hide trends and promo cards on each declared build. Three things change, each read here apart
 * from the patch: the ticker repository's fetch (the one method making its fetch coroutine) hands
 * its server switch's answer to the extension where it branches on it, so a no takes the way that
 * makes no coroutine and returns; the welcome card use case asks the extension before its one call
 * to the welcome card repository and, told no, goes to the Unit it answers after that call; and the
 * feed item's unit type is read for the extension's trends rule, whose kinds the unit type enum
 * names. A second fetch or a renamed kind is refused before anything changes.
 */
class HideTrendsFixtureTest {
    private val feedAds = "$EXTENSION_PACKAGE/ads/FeedAds;"
    private val feedTrends = "$EXTENSION_PACKAGE/ads/FeedTrends;"

    @Test
    fun `each declared build hands the ticker's switch and the welcome card's fetch to the extension`() {
        val ticker = ExtensionDex.classDef(feedTrends).methods.single { it.name == "ticker" }
        assertEquals(listOf("I"), ticker.parameterTypes.map { it.toString() })
        val welcome = ExtensionDex.classDef(feedTrends).methods.single { it.name == "welcomeCard" }
        assertTrue(welcome.parameterTypes.isEmpty())
        for (hook in listOf(ticker, welcome)) {
            assertTrue(hook.name, AccessFlags.STATIC.isSet(hook.accessFlags) && AccessFlags.PUBLIC.isSet(hook.accessFlags))
            assertEquals(hook.name, "Z", hook.returnType)
        }

        val builds = Fixtures.declaredBuilds()
        assertEquals(AppCompatibilities.THREADS_TARGET_VERSION_CODES.size, builds.size)
        for (build in builds) {
            FeedPageMergeFingerprint.clearMatch()
            val where = build.name
            val setup = setUp(build)
            val strings = setup.unitEnum.clinitStrings()
            for (kind in TREND_KINDS) assertTrue("$where: ${setup.unitEnum.type} names $kind", kind in strings)

            val fetch = setup.fetch(where)
            val useCase = setup.welcomeCardCall(where)
            val context = setup.context()
            assertEquals(where, 0, context.status("hideTrends"))
            feedPageFilterPatch.execute(context)
            feedUnitTypePatch.execute(context)
            hideTrendsPatch.execute(context)

            checkTicker(where, fetch.body(), context.patched(fetch))
            checkWelcomeCard(where, useCase.body(), context.patched(useCase))

            val unitType = context.mutableClassDefBy(feedAds).methods.single { it.name == "itemUnitType" }.body()
            assertEquals("$where: the read is the field the item's own feedItemType getter reads",
                setup.typeField.toString(), unitType.single { it.opcode == Opcode.IGET_OBJECT }.getReference<FieldReference>().toString())
            assertEquals("$where: SettingsStatus.hideTrends() answers true", 1, context.status("hideTrends"))
            assertEquals("$where: Hide ads stays as it was", 0, context.status("hideAds"))
            assertEquals("$where: Hide live chats stays as it was", 0, context.status("hideLiveChats"))
        }
    }

    @Test
    fun `a second ticker fetch is refused before anything changes`() {
        for (build in Fixtures.declaredBuilds()) {
            FeedPageMergeFingerprint.clearMatch()
            val setup = setUp(build)
            val context = setup.context()
            val fetch = setup.fetch(build.name)
            context.mutableClassDefBy(fetch.definingClass).methods.add(copyOf(fetch))
            feedPageFilterPatch.execute(context)
            val error = assertThrows(build.name, PatchException::class.java) { hideTrendsPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("the trends ticker's fetch") &&
                error.message.orEmpty().contains("expected exactly one match, found 2"))
            assertUnchanged(build.name, context)
        }
    }

    @Test
    fun `a unit type enum without a trending topics kind is refused before anything changes`() {
        for (build in Fixtures.declaredBuilds()) {
            FeedPageMergeFingerprint.clearMatch()
            val setup = setUp(build)
            val context = setup.context()
            val clinit = context.mutableClassDefBy(setup.unitEnum.type).methods.single { it.name == "<clinit>" }
            val at = clinit.body().indexOfFirst { it.stringText() == "TRENDING_TOPICS_INSPIRATION" }
            assertTrue("${build.name}: the enum loads TRENDING_TOPICS_INSPIRATION", at >= 0)
            val register = (clinit.body()[at] as OneRegisterInstruction).registerA
            clinit.replaceInstruction(at, "const-string v$register, \"TRENDING_TOPICS_INSPIRATION_RENAMED\"")
            feedPageFilterPatch.execute(context)
            val error = assertThrows(build.name, PatchException::class.java) { hideTrendsPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("TRENDING_TOPICS_INSPIRATION"))
            assertUnchanged(build.name, context)
        }
    }

    /**
     * The fetch: the extension's call sits where Threads' branch on its server switch was, on the
     * same register, anything that reached the branch reaches the call now, and the rest is
     * Threads' own. The branch's way for a no makes no coroutine and returns.
     */
    private fun checkTicker(where: String, original: List<Instruction>, patched: List<Instruction>) {
        val ask = original.indices.single { original[it].asksAServerSwitch() }
        assertEquals(where, Opcode.MOVE_RESULT, original[ask + 1].opcode)
        val answer = (original[ask + 1] as OneRegisterInstruction).registerA
        val check = ask + 2
        val branch = original[check]
        assertTrue(where, branch.opcode == Opcode.IF_NEZ || branch.opcode == Opcode.IF_EQZ)
        assertEquals(where, answer, (branch as OneRegisterInstruction).registerA)
        val jump = targets(original).getValue(check)
        val (no, yes) = if (branch.opcode == Opcode.IF_NEZ) check + 1 to jump else jump to check + 1
        assertFalse("$where: a switched off ticker makes no fetch", walk(original, no).any { it.makes(FETCH) })
        assertEquals("$where: a switched off ticker returns", Opcode.RETURN_VOID, walk(original, no).last().opcode)
        assertTrue("$where: a switched on ticker fetches", walk(original, yes).any { it.makes(FETCH) })

        assertEquals(where, original.size + 2, patched.size)
        assertEquals(where, Opcode.INVOKE_STATIC_RANGE, patched[check].opcode)
        assertEquals(where, "$feedTrends->ticker(I)Z", patched[check].getReference<MethodReference>().toString())
        assertEquals(where, answer, (patched[check] as RegisterRangeInstruction).startRegister)
        assertEquals(where, 1, (patched[check] as RegisterRangeInstruction).registerCount)
        assertEquals(where, Opcode.MOVE_RESULT, patched[check + 1].opcode)
        assertEquals(where, answer, (patched[check + 1] as OneRegisterInstruction).registerA)
        assertEquals(where, branch.opcode, patched[check + 2].opcode)
        assertEquals(where, answer, (patched[check + 2] as OneRegisterInstruction).registerA)
        assertEquals(where, original.map { it.opcode }, patched.filterIndexed { i, _ -> i != check && i != check + 1 }.map { it.opcode })

        fun moved(index: Int) = if (index >= check) index + 2 else index
        val into = targets(original).filterValues { it == check }.keys
        val patchedTargets = targets(patched)
        for (source in into) assertEquals(where, check, patchedTargets[moved(source)])
        assertEquals(where, moved(jump), patchedTargets[check + 2])
        assertFalse(where, patchedTargets.values.contains(check + 2))
    }

    /**
     * The use case: the extension is asked right before the call to the welcome card repository,
     * its answer lands in a register the call doesn't read, and a no jumps to the Unit the use case
     * answers after the call. Nothing else moves.
     */
    private fun checkWelcomeCard(where: String, original: List<Instruction>, patched: List<Instruction>) {
        val call = original.indices.single { original[it].callsTheWelcomeCardRepository() }
        val done = (call + 1 until original.size).first { original[it].readsUnit() }
        assertEquals(where, Opcode.RETURN_OBJECT, original[done + 1].opcode)
        assertFalse("$where: nothing jumps onto the call", targets(original).values.contains(call))

        assertEquals(where, original.size + 3, patched.size)
        assertEquals(where, Opcode.INVOKE_STATIC, patched[call].opcode)
        assertEquals(where, "$feedTrends->welcomeCard()Z", patched[call].getReference<MethodReference>().toString())
        assertEquals(where, Opcode.MOVE_RESULT, patched[call + 1].opcode)
        val borrowed = (patched[call + 1] as OneRegisterInstruction).registerA
        assertEquals(where, Opcode.IF_EQZ, patched[call + 2].opcode)
        assertEquals(where, borrowed, (patched[call + 2] as OneRegisterInstruction).registerA)
        assertEquals("$where: a no goes to the Unit answer", done + 3, targets(patched).getValue(call + 2))
        assertFalse("$where: the call doesn't read v$borrowed", borrowed in original[call].registers())
        assertTrue(where, patched[call + 3].callsTheWelcomeCardRepository())
        assertEquals(where, original.map { it.opcode }, patched.filterIndexed { i, _ -> i !in call until call + 3 }.map { it.opcode })
    }

    private fun assertUnchanged(where: String, context: BytecodePatchContext) {
        assertEquals("$where: nothing switched on", 0, context.status("hideTrends"))
        for (type in listOf(TICKER_REPOSITORY, WELCOME_USE_CASE)) {
            assertFalse(where, context.mutableClassDefBy(type).methods.any { method ->
                method.body().any { it.getReference<MethodReference>()?.definingClass == feedTrends }
            })
        }
    }

    private class Setup(val classes: List<ClassDef>, val unitEnum: ClassDef, val typeField: FieldReference) {
        fun context(): BytecodePatchContext = PatchContexts.of(classes)

        /** The ticker repository's one method making the fetch coroutine. */
        fun fetch(where: String): Method = classes.single { it.type == TICKER_REPOSITORY }.methods
            .filter { method -> method.body().any { it.makes(FETCH) } }
            .also { assertEquals("$where: one ticker fetch", 1, it.size) }.single()

        /** The welcome card use case's one method calling the welcome card repository. */
        fun welcomeCardCall(where: String): Method = classes.single { it.type == WELCOME_USE_CASE }.methods
            .filter { method -> method.body().any { it.callsTheWelcomeCardRepository() } }
            .also { assertEquals("$where: one call for the welcome card", 1, it.size) }.single()
    }

    /**
     * The feed cache, the post's tree model, the feed item the merge reads its post from with its
     * enums, the cache's done holders, the ticker repository and the welcome card use case, read
     * from the build, plus the extension. The unit type enum is the one the item's "feedItemType"
     * getter reads.
     */
    private fun setUp(build: File): Setup {
        val post = TreeModelFixtures.of(build).post
        val classes = FixtureDex.classes(build, setOf(FEED_CACHE, TICKER_REPOSITORY, WELCOME_USE_CASE)) + TreeModelFixtures.of(build).classes
        assertTrue("${build.name} carries $TICKER_REPOSITORY", TICKER_REPOSITORY in classes)
        assertTrue("${build.name} carries $WELCOME_USE_CASE", WELCOME_USE_CASE in classes)
        val merge = classes.getValue(FEED_CACHE).methods.single { it.isFeedMerge() }
        val getter = merge.body().mapNotNull { it.mediaGetter(post) }.distinct().single()
        val item = FixtureDex.classes(build, setOf(getter.definingClass)).getValue(getter.definingClass)
        val enums = FixtureDex.classes(build, item.fields.map { it.type }.toSet()).values.filter { it.superclass == "Ljava/lang/Enum;" }
        val typeField = itemTypeGetter(build.name, item).body().mapNotNull { it.getReference<FieldReference>() }.single()
        val unitEnum = enums.single { it.type == typeField.type }
        val done = FixtureDex.classes(build, classes.getValue(FEED_CACHE).methods.flatMap { it.body() }
            .filter { it.opcode == Opcode.SGET_OBJECT }
            .map { it.getReference<FieldReference>()!! }
            .filter { it.type == it.definingClass }.map { it.definingClass }.toSet() - classes.keys).values
        return Setup((ExtensionDex.classes() + classes.values + item + enums + done).distinctBy { it.type }, unitEnum, typeField)
    }

    private fun BytecodePatchContext.status(name: String): Int {
        val body = mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == name }.body()
        assertEquals(Opcode.RETURN, body[1].opcode)
        return (body[0] as NarrowLiteralInstruction).narrowLiteral
    }

    /** The patched copy of [stock], found by its signature. */
    private fun BytecodePatchContext.patched(stock: Method): List<Instruction> =
        mutableClassDefBy(stock.definingClass).methods.single {
            it.name == stock.name && it.returnType == stock.returnType &&
                it.parameterTypes.map { type -> type.toString() } == stock.parameterTypes.map { type -> type.toString() }
        }.body()

    private fun copyOf(found: Method) = ImmutableMethod(
        found.definingClass, "hushThreadsOther", found.parameters, found.returnType,
        found.accessFlags, found.annotations, found.hiddenApiRestrictions, found.implementation,
    ).toMutable()

    private fun Method.isFeedMerge(): Boolean =
        returnType == "Ljava/lang/Object;" && parameterTypes.size == 11 &&
            parameterTypes[4].toString() == "Ljava/util/List;" && parameterTypes[5].toString() == "Ljava/util/Set;" &&
            body().any {
                it.getReference<MethodReference>()?.let { call ->
                    call.definingClass == FEED_CACHE.removeSuffix(";") + "\$addAndSaveItemsFromFeedFetchSuccess\$2\$2;" &&
                        call.name == "<init>"
                } == true
            }

    private fun Instruction.mediaGetter(post: String): MethodReference? {
        if (opcode != Opcode.INVOKE_VIRTUAL) return null
        val reference = getReference<MethodReference>() ?: return null
        return reference.takeIf { it.returnType == post && it.parameterTypes.isEmpty() && it.definingClass != post }
    }

    private fun ClassDef.clinitStrings(): Set<String> = methods.single { it.name == "<clinit>" }.body().mapNotNull { it.stringText() }.toSet()

    private companion object {
        const val TICKER_REPOSITORY = "Lcom/instagram/barcelona/feed/trends/CommunityTrendsTickerRepository;"
        const val FETCH = "Lcom/instagram/barcelona/feed/trends/CommunityTrendsTickerRepository\$fetch\$1;"
        const val WELCOME_USE_CASE = "Lcom/instagram/barcelona/feed/viewmodel/WelcomeCardUseCase;"
        const val WELCOME_REPOSITORY = "Lcom/instagram/barcelona/feed/welcomecard/WelcomeCardNuxRepository;"
        val TREND_KINDS = listOf("TRENDING_TOPICS", "TRENDING_TOPICS_INSPIRATION")
        val RETURNS = setOf(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW)
        val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)

        private fun Instruction.makes(type: String) =
            opcode == Opcode.NEW_INSTANCE && getReference<TypeReference>()?.type == type

        /** A boolean question to a server switch: an interface call taking its long key. */
        private fun Instruction.asksAServerSwitch(): Boolean {
            val called = getReference<MethodReference>() ?: return false
            return opcode == Opcode.INVOKE_INTERFACE && called.returnType == "Z" &&
                called.parameterTypes.map { it.toString() } == listOf("J")
        }

        private fun Instruction.callsTheWelcomeCardRepository(): Boolean =
            opcode == Opcode.INVOKE_VIRTUAL && getReference<MethodReference>()?.definingClass == WELCOME_REPOSITORY

        private fun Instruction.readsUnit(): Boolean = opcode == Opcode.SGET_OBJECT &&
            getReference<FieldReference>()?.let { it.definingClass == "Lkotlin/Unit;" && it.name == "INSTANCE" } == true

        private fun Instruction.stringText(): String? = getReference<StringReference>()?.string

        private fun Instruction.registers(): List<Int> = when (this) {
            is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
            is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
            else -> emptyList()
        }

        private fun Method.body(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

        /** The straight run of code from [from], following gotos, up to and including the first return or throw. */
        private fun walk(body: List<Instruction>, from: Int): List<Instruction> {
            val jumps = targets(body)
            val seen = mutableListOf<Instruction>()
            var at = from
            while (at < body.size && seen.size <= body.size) {
                val instruction = body[at]
                seen += instruction
                if (instruction.opcode in RETURNS) break
                at = if (instruction.opcode in GOTOS) jumps.getValue(at) else at + 1
            }
            return seen
        }

        /** Each branch's target, by instruction index, from the code unit offsets. */
        private fun targets(body: List<Instruction>): Map<Int, Int> {
            val addresses = body.runningFold(0) { at, instruction -> at + instruction.codeUnits }
            val index = addresses.withIndex().associate { (i, address) -> address to i }
            return body.withIndex().filter { it.value is OffsetInstruction }
                .associate { (i, instruction) -> i to index.getValue(addresses[i] + (instruction as OffsetInstruction).codeOffset) }
        }
    }
}
