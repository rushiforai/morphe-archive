package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableExceptionHandler
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableTryBlock
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assumptions.assumeTrue
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

private const val FETCHER = "LX/9Kw;"
private const val LOOKUP_ROW = "LX/9Kv;"
private const val LOOKUP_STATIC = 0x9 // public static
internal const val SYNTHETIC_MESSAGE_LOG_LOOKUP = "$FETCHER->A00($FB_USER_SESSION${THREAD_KEY_TYPE}$LOOKUP_ROW)Landroid/net/Uri;"

/**
 * The fetcher's address method cut down to 588's, twelve registers with the session, thread key and row in v9 to v11:
 * the in-app address from the row's pk and tokens when it has a preview token, a parsed one otherwise, and both ways
 * meeting at the one return-object in v8, which a goto and an if-eqz land on.
 */
internal val LOOKUP_ADDRESS_BODY = """
    iget-object v4, p2, $LOOKUP_ROW->A0F:Ljava/lang/String;
    if-eqz v4, :parsed
    invoke-static {}, LX/195;->A02()Ljava/lang/Object;
    move-result-object v1
    check-cast v1, LX/58Y;
    move-object v2, p0
    sget-object v3, LX/9Nm;->A06:LX/9Nm;
    iget-object v5, p2, $LOOKUP_ROW->A0A:Ljava/lang/String;
    iget-object v0, p2, $LOOKUP_ROW->A09:Ljava/lang/String;
    invoke-static {v0}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J
    move-result-wide v6
    invoke-virtual/range {v1 .. v7}, LX/58Y;->A03(${FB_USER_SESSION}LX/9Nm;Ljava/lang/String;Ljava/lang/String;J)Landroid/net/Uri;
    move-result-object v8
    goto :done
    :parsed
    iget-object v0, p2, $LOOKUP_ROW->A0H:Ljava/lang/String;
    const/4 v8, 0x0
    if-eqz v0, :done
    invoke-static {v0}, LX/09E;->A04(Ljava/lang/String;)Landroid/net/Uri;
    move-result-object v8
    :done
    return-object v8
""".trimIndent()

/** The fetcher class: one method loads its log tag, the other builds the row's address. */
internal fun lookupFetcherFixture(
    body: String = LOOKUP_ADDRESS_BODY,
    tag: String = LOOKUP_FETCHER_TAG,
    flags: Int = LOOKUP_STATIC,
) = listOf(fixtureClass(FETCHER, listOf(
    fixtureMethod("$FETCHER->A02(${FB_USER_SESSION}$LOOKUP_ROW)V", "const-string v0, \"$tag\"\nreturn-void", 3, LOOKUP_STATIC),
    fixtureMethod(SYNTHETIC_MESSAGE_LOG_LOOKUP, body, 12, flags),
)))

class MessageLogLookupTest {
    @AfterTest fun reset() { activeProfile = SYNTHETIC_PROFILE }

    private fun MutableMethod.code() = implementation!!.instructions.toList()
    private fun addressOf(classes: List<MutableClass>) = classes.single().methods.single { it.hookId() == SYNTHETIC_MESSAGE_LOG_LOOKUP }
    private fun reference(at: Int, code: List<Instruction>) = (code[at] as ReferenceInstruction).reference.toString()

    /**
     * The row and the address go to the extension right before the return, and both branches that landed on the return
     * land on the call now, so every way out passes it. Nothing else moves, and a second pass changes nothing.
     */
    @Test fun theAddressMethodHandsTheRowAndItsAddressOverBeforeItReturns() {
        val classes = lookupFetcherFixture()
        val found = mirroredControls(classes)
        assertEquals(activeProfile.hooks.getValue(MESSAGE_LOG_LOOKUP).toList(), found.getValue(MESSAGE_LOG_LOOKUP).map { it.hookId() })
        validateControls(found, setOf(MESSAGE_LOG_LOOKUP))
        val method = addressOf(classes)
        val before = method.code()
        val back = before.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
        assertEquals(back, before.branchTarget(13))
        assertEquals(back, before.branchTarget(16))
        injectControl(MESSAGE_LOG_LOOKUP, mapOf(MESSAGE_LOG_LOOKUP to listOf(method)))
        val code = method.code()
        assertEquals(before.size + 1, code.size)
        assertEquals(before.take(back).map { it.opcode }, code.take(back).map { it.opcode })
        assertEquals(ENCRYPTED_MEDIA_LOOKED_UP, reference(back, code))
        val call = code[back] as FiveRegisterInstruction
        assertEquals(Opcode.INVOKE_STATIC, call.opcode)
        assertEquals(listOf(11, 8), listOf(call.registerC, call.registerD).take(call.registerCount))
        assertEquals(Opcode.RETURN_OBJECT, code[back + 1].opcode)
        assertEquals(8, (code[back + 1] as OneRegisterInstruction).registerA)
        assertEquals(back, code.branchTarget(13))
        assertEquals(back, code.branchTarget(16))
        injectControl(MESSAGE_LOG_LOOKUP, mapOf(MESSAGE_LOG_LOOKUP to listOf(method)))
        assertEquals(code, method.code())
    }

    @Test fun anAddressMethodThatIsntShapedLikeTheFetchersIsRefusedBeforeAnyEdit() {
        // A class that doesn't log as the fetcher isn't looked in at all.
        assertEquals(emptyList(), findMessageLogLookup(lookupFetcherFixture(tag = "SomeOtherFetcher")))
        // Each case's find text has to be in the body exactly once, so no case can run on the body unchanged.
        fun changed(vararg swaps: Pair<String, String>): List<MutableClass> {
            var body = LOOKUP_ADDRESS_BODY
            for ((old, new) in swaps) {
                assertEquals(1, body.split(old).size - 1, old)
                body = body.replace(old, new)
            }
            return lookupFetcherFixture(body)
        }
        val build = "invoke-virtual/range {v1 .. v7}, LX/58Y;->A03(${FB_USER_SESSION}LX/9Nm;Ljava/lang/String;Ljava/lang/String;J)Landroid/net/Uri;"
        val cases = mapOf(
            "no address built" to changed("$build\nmove-result-object v8\n" to ""),
            "two addresses built" to changed("$build\n" to "$build\n$build\n"),
            "the row's register is written" to changed("move-object v2, p0" to "move-object v2, p0\nmove-object p2, v2"),
            "the row's register is half of a wide write" to changed("move-result-wide v6" to "move-result-wide v10"),
            "an instance method" to lookupFetcherFixture(flags = AccessFlags.PUBLIC.value),
            "the return in a try block" to lookupFetcherFixture().let { listOf(fixtureClass(FETCHER, it.single().methods.map { method ->
                if (method.hookId() != SYNTHETIC_MESSAGE_LOG_LOOKUP) method else method.guardedToTheEnd()
            })) },
        )
        for ((case, classes) in cases) {
            // The Java mirror refuses it too: mirroredControls holds the two finders to the same answer.
            assertEquals(emptyList(), mirroredControls(classes)[MESSAGE_LOG_LOOKUP].orEmpty(), case)
            val method = addressOf(classes)
            val before = method.code()
            assertFailsWith<PatchException>(case) { injectControl(MESSAGE_LOG_LOOKUP, mapOf(MESSAGE_LOG_LOOKUP to listOf(method))) }
            assertEquals(before, method.code(), case)
        }
    }

    /** The same method with one try block over the whole body, its handler at the first instruction. */
    private fun MutableMethod.guardedToTheEnd(): MutableMethod {
        val code = code()
        val units = code.sumOf { it.codeUnits }
        return MutableMethod(ImmutableMethod(definingClass, name, parameters, returnType, accessFlags, null, null,
            ImmutableMethodImplementation(implementation!!.registerCount, code,
                listOf(ImmutableTryBlock(0, units, listOf(ImmutableExceptionHandler(null, 0)))), null)))
    }

    @Test fun everySupportedBuildRoutesItsFetchersAddressMethod() {
        val root = System.getenv("HUSH_NATIVE_FIXTURES")
        assumeTrue(root != null, "Set HUSH_NATIVE_FIXTURES to the exact stock fixture directory")
        val apks = Files.list(Path.of(root!!)).use { it.filter { p -> p.toString().endsWith(".apk") }.sorted().toList() }
        assertEquals(controlProfiles.size, apks.size)
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            val dex = DexFileFactory.loadDexContainer(apk.toFile(), Opcodes.forApi(35))
            val classes = dex.dexEntryNames.flatMap { dex.getEntry(it)!!.dexFile.classes }
            val found = findMessageLogLookup(classes)
            assertEquals(controlProfiles.getValue(code.toInt()).hooks.getValue(MESSAGE_LOG_LOOKUP).toList(), found.map { it.hookId() }, code)
            val method = MutableMethod(found.single())
            val before = method.code()
            val returns = before.indices.filter { before[it].opcode == Opcode.RETURN_OBJECT }
            val landings = before.indices.filter { before[it] is OffsetInstruction && before.branchTarget(it) in returns }
            method.injectMessageLogLookup()
            val after = method.code()
            assertEquals(before.size + returns.size, after.size, code)
            val calls = after.indices.filter { (after[it] as? ReferenceInstruction)?.reference?.toString() == ENCRYPTED_MEDIA_LOOKED_UP }
            assertEquals(returns.size, calls.size, code)
            for (at in calls) assertEquals(Opcode.RETURN_OBJECT, after[at + 1].opcode, code)
            // Every branch that landed on a return lands on the call in front of it.
            // Each call moved what came after it on by one.
            for (at in landings) assertTrue(after.branchTarget(at + returns.count { it < at }) in calls, "$code: the branch at $at")
        }
    }
}
