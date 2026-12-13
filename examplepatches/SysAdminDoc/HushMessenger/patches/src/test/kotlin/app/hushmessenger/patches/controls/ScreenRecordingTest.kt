package app.hushmessenger.patches.controls

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assumptions.assumeTrue
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The chat screenshot detector and its recording Consumer, as Redex names them in the synthetic builds. */
private const val RECORDING_DETECTOR = "LX/0RD;"
private const val RECORDING_CONSUMER = "LX/0RC;"
private const val OTHER_DETECTOR = "LX/0RE;"

internal const val SYNTHETIC_RECORD_OBSERVER = "$SCREEN_RECORD_OBSERVER->onChange(ZLandroid/net/Uri;)V"
internal const val SYNTHETIC_CHAT_HEAD_LOCK = "$CHAT_HEAD_SERVICE->A0a(Landroid/content/Intent;)V"
internal const val SYNTHETIC_INSTANTS_SHEET_LOCK = "$INSTANTS_FILTER_SHEET->A03()V"
internal const val SYNTHETIC_RECORDING_CONSUMER = "$RECORDING_CONSUMER->accept(Ljava/lang/Object;)V"
internal val SYNTHETIC_RECORDING_SITES =
    setOf(SYNTHETIC_RECORD_OBSERVER, SYNTHETIC_CHAT_HEAD_LOCK, SYNTHETIC_INSTANTS_SHEET_LOCK, SYNTHETIC_RECORDING_CONSUMER)

private const val BOOLEAN_EXTRA_READ = "invoke-virtual {p1, v1, v0}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z\nmove-result v1"

/** ChatHeadService.A0a as 588 has it: four registers, so p1 is v3. */
private fun chatHeadLockBody(extra: String = SCREENSHOT_BLOCKED_EXTRA, read: String = BOOLEAN_EXTRA_READ) = """
    const-string v1, "$extra"
    invoke-virtual {p1, v1}, Landroid/content/Intent;->hasExtra(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :done
    const/4 v0, 0x0
    $read
    iget-object v0, p0, $CHAT_HEAD_SERVICE->A09:LX/cwy;
    if-eqz v0, :done
    invoke-virtual {v0, v1}, LX/cwy;->A23(Z)V
    :done
    return-void
""".trimIndent()

/** MsgrInstantsFilterDetailsSheet.A03 cut down to the dialog window's lock. */
private fun sheetLockBody(flag: String = "0x2000") = """
    invoke-virtual {p0}, LX/09m;->A1B()Landroid/app/Dialog;
    move-result-object v0
    const/16 v2, $flag
    if-eqz v0, :done
    invoke-virtual {v0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;
    move-result-object v0
    if-eqz v0, :done
    invoke-virtual {v0, v2}, Landroid/view/Window;->addFlags(I)V
    :done
    return-void
""".trimIndent()

/** The Consumer's accept: a stop after the chat was recorded has the detector post its notice. */
private val ACCEPT_BODY = """
    iget-object v0, p0, $RECORDING_CONSUMER->A00:$RECORDING_DETECTOR
    invoke-virtual {v0}, $RECORDING_DETECTOR->A06()V
    return-void
""".trimIndent()

/** The same, as a merged Redex lambda would dispatch it. */
private val SWITCHING_ACCEPT_BODY = """
    const/4 v0, 0x0
    packed-switch v0, :cases
    iget-object v0, p0, $RECORDING_CONSUMER->A00:$RECORDING_DETECTOR
    invoke-virtual {v0}, $RECORDING_DETECTOR->A06()V
    :other
    return-void
    :cases
    .packed-switch 0x0
        :other
    .end packed-switch
""".trimIndent()

/** 589's merged Consumer: the case field its accept reads first, the Object it holds, and the other lambda's call. */
private const val CONSUMER_CASE = "$RECORDING_CONSUMER->\$t:I"
private const val CONSUMER_HELD = "$RECORDING_CONSUMER->A00:Ljava/lang/Object;"
private const val MERGED_OTHER_CALL = "LX/0RF;->A1N(Ljava/lang/Object;Ljava/lang/Object;)V"

/** The other lambda's case, as 589's LX/Bxw; has it: the held object and the value go to a static, and the case returns. */
private fun mergedOtherCase(extra: String = "") = listOf(
    extra,
    "iget-object v0, p0, $CONSUMER_HELD",
    "invoke-static {v0, p1}, $MERGED_OTHER_CALL",
    ":done",
    "return-void",
).filter { it.isNotEmpty() }.joinToString("\n")

/** The detector's case cut down: the value is a Number, the held object is the detector, and its branches share the other case's return. */
private fun mergedDetectorCase(extra: String = "", held: String = RECORDING_DETECTOR) = listOf(
    "check-cast p1, Ljava/lang/Number;",
    "iget-object v1, p0, $CONSUMER_HELD",
    "check-cast v1, $held",
    extra,
    "invoke-virtual {v1}, $RECORDING_DETECTOR->A05()Z",
    "move-result v0",
    "if-eqz v0, :done",
    "invoke-virtual {v1}, $RECORDING_DETECTOR->A06()V",
    "goto :done",
).filter { it.isNotEmpty() }.joinToString("\n")

/** 589's accept: `$t` picks the case. By default a zero jumps to the detector's case, which comes second. */
private fun mergedAcceptBody(
    branch: String = "if-eqz v0, :second",
    detectorFirst: Boolean = false,
    other: String = mergedOtherCase(),
    detector: String = mergedDetectorCase(),
    read: String = "iget v0, p0, $CONSUMER_CASE",
) = listOf(read, branch, if (detectorFirst) detector else other, ":second", if (detectorFirst) other else detector).joinToString("\n")

private fun mergedRecordingFixture(
    body: String = mergedAcceptBody(),
    fields: List<String> = listOf("I", "Ljava/lang/Object;"),
    names: List<String> = listOf("\$t", "A00"),
) = screenRecordingFixture(accept = fixtureMethod(SYNTHETIC_RECORDING_CONSUMER, body, registers = 4),
    consumerFields = fields, consumerFieldNames = names)

private fun recordingRegistration(detector: String) = fixtureMethod("$detector->A04()V", """
    const/4 v0, 0x0
    invoke-interface {v0, v0, v0}, $ADD_SCREEN_RECORDING_CALLBACK
    move-result v0
    return-void
""".trimIndent(), registers = 4)

private fun instanceField(owner: String, name: String, type: String) =
    ImmutableField(owner, name, type, AccessFlags.PRIVATE.value or AccessFlags.FINAL.value, null, null, null)

internal fun screenRecordingFixture(
    observer: Method = fixtureMethod(SYNTHETIC_RECORD_OBSERVER, "return-void", registers = 4),
    chatHead: Method = fixtureMethod(SYNTHETIC_CHAT_HEAD_LOCK, chatHeadLockBody(), registers = 4),
    sheet: Method = fixtureMethod(SYNTHETIC_INSTANTS_SHEET_LOCK, sheetLockBody(), registers = 4),
    accept: Method = fixtureMethod(SYNTHETIC_RECORDING_CONSUMER, ACCEPT_BODY, registers = 3),
    consumerFields: List<String> = listOf(RECORDING_DETECTOR),
    consumerFieldNames: List<String> = consumerFields.indices.map { "A0$it" },
    consumerInterfaces: List<String> = listOf(JAVA_CONSUMER),
    consumers: Int = 1,
    detectors: List<String> = listOf(RECORDING_DETECTOR),
): List<MutableClass> {
    val consumerClasses = (0 until consumers).map { i ->
        val type = if (i == 0) RECORDING_CONSUMER else "LX/0RC$i;"
        val method = if (i == 0) accept else fixtureMethod(accept.hookId().replace(RECORDING_CONSUMER, type), ACCEPT_BODY, registers = 3)
        fixtureClass(type, listOf(method), interfaces = consumerInterfaces,
            extraFields = consumerFields.mapIndexed { at, field -> instanceField(type, consumerFieldNames[at], field) })
    }
    return listOf(
        fixtureClass(observer.definingClass, listOf(observer), superclass = "Landroid/database/ContentObserver;"),
        fixtureClass(chatHead.definingClass, listOf(chatHead), superclass = "Landroid/app/Service;"),
        fixtureClass(sheet.definingClass, listOf(sheet)),
    ) + consumerClasses + detectors.map { fixtureClass(it, listOf(recordingRegistration(it))) }
}

private fun Method.recordingCode() = implementation!!.instructions.toList()

/** The switch's four instructions come first, its skip lands on the first stock one, and nothing stock moves or changes. */
private fun assertSwitchFirst(before: List<Instruction>, after: List<Instruction>, label: String) {
    assertEquals(before.size + 4, after.size, label)
    assertEquals(Opcode.INVOKE_STATIC, after[0].opcode, label)
    assertEquals("$SETTINGS->allowScreenshot()Z", (after[0] as ReferenceInstruction).reference.toString(), label)
    assertEquals(Opcode.MOVE_RESULT, after[1].opcode, label)
    assertEquals(0, (after[1] as OneRegisterInstruction).registerA, label)
    assertEquals(Opcode.IF_EQZ, after[2].opcode, label)
    assertEquals(0, (after[2] as OneRegisterInstruction).registerA, label)
    assertEquals(4, (after[2] as BuilderOffsetInstruction).target.location.index, label)
    assertEquals(Opcode.RETURN_VOID, after[3].opcode, label)
    assertStockKept(before, after.drop(4), label)
}

/** Where each branch of a body lands, read before the hook goes in (a builder branch's target follows the code). */
private fun List<Instruction>.recordingLandings(): Map<Int, Int> = indices
    .filter { this[it] is OffsetInstruction && this[it].opcode !in setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA) }
    .associateWith { branchTarget(it) }

/**
 * The switch sits where the detector's case starts: the branch that picked the case lands on it, its skip lands on the
 * case's own first instruction, every other branch lands where it did, and nothing stock changes.
 */
private fun assertSwitchAtCase(before: List<Instruction>, landings: Map<Int, Int>, after: List<Instruction>, entry: RecordingEntry, label: String) {
    val at = entry.at
    fun moved(index: Int) = if (index < at) index else index + 4
    assertEquals(before.size + 4, after.size, label)
    assertEquals(Opcode.INVOKE_STATIC, after[at].opcode, label)
    assertEquals("$SETTINGS->allowScreenshot()Z", (after[at] as ReferenceInstruction).reference.toString(), label)
    assertEquals(Opcode.MOVE_RESULT, after[at + 1].opcode, label)
    assertEquals(entry.selector, (after[at + 1] as OneRegisterInstruction).registerA, label)
    assertEquals(Opcode.IF_EQZ, after[at + 2].opcode, label)
    assertEquals(entry.selector, (after[at + 2] as OneRegisterInstruction).registerA, label)
    assertEquals(at + 4, (after[at + 2] as BuilderOffsetInstruction).target.location.index, label)
    assertEquals(Opcode.RETURN_VOID, after[at + 3].opcode, label)
    assertEquals(before[at].opcode, after[at + 4].opcode, label)
    assertEquals((before[at] as? ReferenceInstruction)?.reference?.toString(), (after[at + 4] as? ReferenceInstruction)?.reference?.toString(), label)
    for ((from, to) in landings) {
        val lands = (after[moved(from)] as BuilderOffsetInstruction).target.location.index
        assertEquals(if (to == at) at else moved(to), lands, "$label: branch $from")
    }
    assertStockKept(before.filterIndexed { i, _ -> i != at }, after.filterIndexed { i, _ -> i !in at..at + 4 }, label)
}

class ScreenRecordingTest {
    @BeforeTest @AfterTest fun synthetic() { activeProfile = SYNTHETIC_PROFILE }

    private fun found(fixture: List<MutableClass>): Set<String> {
        val ids = findScreenRecordingSites(fixture).map { it.hookId() }.toSet()
        assertEquals(ids, mirroredControls(fixture).getValue("allow_screenshot").map { it.hookId() }.toSet())
        return ids
    }

    @Test fun findsTheRecordingObserverTheBubbleAndSheetLocksAndTheRecordingConsumer() {
        assertEquals(SYNTHETIC_RECORDING_SITES, found(screenRecordingFixture()))
    }

    @Test fun lookalikesAreNotFound() {
        val cases = listOf(
            Triple("static observer", screenRecordingFixture(observer = fixtureMethod(SYNTHETIC_RECORD_OBSERVER, "return-void",
                registers = 4, flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)), SYNTHETIC_RECORD_OBSERVER),
            Triple("observer with other parameters", screenRecordingFixture(observer = fixtureMethod("$SCREEN_RECORD_OBSERVER->onChange(Z)V",
                "return-void", registers = 4)), SYNTHETIC_RECORD_OBSERVER),
            Triple("bubble step reading another extra", screenRecordingFixture(chatHead = fixtureMethod(SYNTHETIC_CHAT_HEAD_LOCK,
                chatHeadLockBody(extra = "com.facebook.orca.chatheads.EXTRA_THREAD_KEY"), registers = 4)), SYNTHETIC_CHAT_HEAD_LOCK),
            Triple("bubble step reading the extra as a string", screenRecordingFixture(chatHead = fixtureMethod(SYNTHETIC_CHAT_HEAD_LOCK,
                chatHeadLockBody(read = "invoke-virtual {p1, v1}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;\nmove-result-object v1"),
                registers = 4)), SYNTHETIC_CHAT_HEAD_LOCK),
            Triple("bubble step with another intent parameter", screenRecordingFixture(chatHead = fixtureMethod(
                "$CHAT_HEAD_SERVICE->A0a(Landroid/content/Intent;I)V", chatHeadLockBody(), registers = 5)), SYNTHETIC_CHAT_HEAD_LOCK),
            Triple("sheet adding another flag", screenRecordingFixture(sheet = fixtureMethod(SYNTHETIC_INSTANTS_SHEET_LOCK,
                sheetLockBody(flag = "0x80"), registers = 4)), SYNTHETIC_INSTANTS_SHEET_LOCK),
            Triple("sheet step with a parameter", screenRecordingFixture(sheet = fixtureMethod("$INSTANTS_FILTER_SHEET->A03(Z)V",
                sheetLockBody(), registers = 5)), SYNTHETIC_INSTANTS_SHEET_LOCK),
            Triple("consumer that isn't a Consumer", screenRecordingFixture(consumerInterfaces = emptyList()), SYNTHETIC_RECORDING_CONSUMER),
            Triple("consumer with a second field", screenRecordingFixture(consumerFields = listOf(RECORDING_DETECTOR, "I")), SYNTHETIC_RECORDING_CONSUMER),
            Triple("consumer of another class", screenRecordingFixture(consumerFields = listOf(OTHER_DETECTOR)), SYNTHETIC_RECORDING_CONSUMER),
            Triple("consumer that switches", screenRecordingFixture(accept = fixtureMethod(SYNTHETIC_RECORDING_CONSUMER, SWITCHING_ACCEPT_BODY,
                registers = 3)), SYNTHETIC_RECORDING_CONSUMER),
            Triple("two consumers", screenRecordingFixture(consumers = 2), SYNTHETIC_RECORDING_CONSUMER),
            Triple("two detectors", screenRecordingFixture(detectors = listOf(RECORDING_DETECTOR, OTHER_DETECTOR)), SYNTHETIC_RECORDING_CONSUMER),
            Triple("no detector", screenRecordingFixture(detectors = emptyList()), SYNTHETIC_RECORDING_CONSUMER),
        )
        for ((label, fixture, missing) in cases) assertEquals(SYNTHETIC_RECORDING_SITES - missing, found(fixture), label)
    }

    @Test fun eachRecordingSiteReturnsFirstWhileTheSwitchIsOn() {
        for (site in findScreenRecordingSites(screenRecordingFixture())) {
            val method = MutableMethod(site)
            val before = method.recordingCode()
            injectControl("allow_screenshot", mapOf("allow_screenshot" to listOf(method)))
            assertSwitchFirst(before, method.recordingCode(), site.hookId())
        }
    }

    @Test fun findsTheMergedRecordingConsumerWhicheverWayItsZeroCaseIsReached() {
        assertEquals(SYNTHETIC_RECORDING_SITES, found(mergedRecordingFixture()))
        assertEquals(SYNTHETIC_RECORDING_SITES, found(mergedRecordingFixture(mergedAcceptBody("if-nez v0, :second", detectorFirst = true))))
    }

    @Test fun mergedLookalikesAreNotFound() {
        val cases = listOf(
            "detector in the case a non-zero takes" to mergedRecordingFixture(mergedAcceptBody(detectorFirst = true)),
            "detector jumped to on non-zero" to mergedRecordingFixture(mergedAcceptBody("if-nez v0, :second")),
            "case read into another register than the branch's" to mergedRecordingFixture(mergedAcceptBody("if-eqz v1, :second")),
            "case read off the value" to mergedRecordingFixture(mergedAcceptBody(read = "iget v0, p1, $CONSUMER_CASE")),
            "case field under another name" to mergedRecordingFixture(names = listOf("A01", "A00")),
            "a third field" to mergedRecordingFixture(fields = listOf("I", "Ljava/lang/Object;", "I"), names = listOf("\$t", "A00", "A01")),
            "held object cast to two classes" to mergedRecordingFixture(mergedAcceptBody(
                detector = mergedDetectorCase("iget-object v0, p0, $CONSUMER_HELD\ncheck-cast v0, $OTHER_DETECTOR"))),
            "detector cast outside its case" to mergedRecordingFixture(mergedAcceptBody(
                other = mergedOtherCase("iget-object v1, p0, $CONSUMER_HELD\ncheck-cast v1, $RECORDING_DETECTOR"))),
            "another branch lands on the case" to mergedRecordingFixture(mergedAcceptBody(other = mergedOtherCase("if-eqz p1, :second"))),
            "held object of another class" to mergedRecordingFixture(mergedAcceptBody(
                detector = mergedDetectorCase(held = OTHER_DETECTOR))),
        )
        for ((label, fixture) in cases) assertEquals(SYNTHETIC_RECORDING_SITES - SYNTHETIC_RECORDING_CONSUMER, found(fixture), label)
    }

    @Test fun theMergedConsumerAsksWhereItsDetectorCaseStarts() {
        val layouts = listOf(
            Triple("zero case jumped to", mergedAcceptBody(), 5),
            Triple("zero case falling through", mergedAcceptBody("if-nez v0, :second", detectorFirst = true), 2),
        )
        for ((label, body, at) in layouts) {
            val site = findScreenRecordingSites(mergedRecordingFixture(body)).single { it.hookId() == SYNTHETIC_RECORDING_CONSUMER }
            val entry = site.recordingDetectorEntry()!!
            assertEquals(listOf<Any>(at, 0, RECORDING_DETECTOR), listOf(entry.at, entry.selector, entry.detector), label)
            val method = MutableMethod(site)
            val before = method.recordingCode()
            val landings = before.recordingLandings()
            injectControl("allow_screenshot", mapOf("allow_screenshot" to listOf(method)))
            assertSwitchAtCase(before, landings, method.recordingCode(), entry, label)
        }
    }

    @Test fun everySupportedBuildHooksItsFourRecordingSites() {
        val root = System.getenv("HUSH_NATIVE_FIXTURES")
        assumeTrue(root != null, "Set HUSH_NATIVE_FIXTURES to the exact stock fixture directory")
        val apks = Files.list(Path.of(root!!)).use { it.filter { p -> p.toString().endsWith(".apk") }.sorted().toList() }
        assertEquals(controlProfiles.size, apks.size)
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            val dex = DexFileFactory.loadDexContainer(apk.toFile(), Opcodes.forApi(35))
            val classes = dex.dexEntryNames.flatMap { dex.getEntry(it)!!.dexFile.classes }
            activeProfile = controlProfileFor(code)
            val sites = findScreenRecordingSites(classes)
            val ids = sites.map { it.hookId() }
            // findControls asks inside its shared walk, where the detector's callers come from the walk's index.
            assertEquals(ids, withSharedWalk(classes, emptyList()) { findScreenRecordingSites(classes) }.map { it.hookId() }, code)
            val recorded = activeProfile.hooks.getValue("allow_screenshot")
            // The screenshot sites stay as they were: four of them, beside these four.
            assertEquals(4, ids.toSet().size, "$code $ids")
            assertTrue(recorded.containsAll(ids), "$code $ids")
            assertEquals(recorded.size - 4, (recorded - ids.toSet()).size, code)
            assertEquals(listOf(CHAT_HEAD_SERVICE, INSTANTS_FILTER_SHEET, SCREEN_RECORD_OBSERVER),
                sites.map { it.definingClass }.filter { !it.startsWith("LX/") }.sorted(), code)
            val consumer = classes.single { it.type == sites.single { s -> s.definingClass.startsWith("LX/") }.definingClass }
            assertTrue(JAVA_CONSUMER in consumer.interfaces, code)
            for (site in sites) {
                val method = MutableMethod(site)
                val before = method.recordingCode()
                val landings = before.recordingLandings()
                val entry = site.recordingDetectorEntry()
                assertEquals(site.isMergedRecordingAccept(), entry != null, "$code ${site.hookId()}")
                injectControl("allow_screenshot", mapOf("allow_screenshot" to listOf(method)))
                if (entry == null) assertSwitchFirst(before, method.recordingCode(), "$code ${site.hookId()}")
                else assertSwitchAtCase(before, landings, method.recordingCode(), entry, "$code ${site.hookId()}")
            }
        }
    }
}
