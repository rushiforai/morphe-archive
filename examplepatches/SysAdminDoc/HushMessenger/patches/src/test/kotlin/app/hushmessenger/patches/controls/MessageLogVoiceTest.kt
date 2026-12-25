package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.recordedHooks
import app.hushmessenger.patches.stockApksByProfile
import org.junit.jupiter.api.Tag

/** The same model SaveVoiceMenuTest's fixture casts to, so the discovery fixture can hand it this one. */
private const val VOICE_BUBBLE = "LX/5HS;"
private const val VOICE_BUBBLE_BASE = "LX/4w8;"
private const val VOICE_BUILDER = "LX/B3f;"
private const val VOICE_CASTER = "LX/HBA;"
private const val VOICE_HOLDER = "LX/Hl4;"
private const val VOICE_CLIP = "Landroid/net/Uri;"
internal const val SYNTHETIC_MESSAGE_LOG_VOICE = "$VOICE_BUBBLE-><init>($VOICE_BUILDER)V"

/**
 * The voice bubble model's constructor as 588 writes it, four registers with `this` in v2 and the builder in v3: the
 * base's constructor, the builder's holder and clip copied over with the clip checked, the clip's length, then one
 * return-void and the throw a missing clip lands on.
 */
internal val VOICE_BUBBLE_BODY = """
    invoke-direct {p0, p1}, $VOICE_BUBBLE_BASE-><init>($VOICE_BUILDER)V
    iget-object v0, p1, $VOICE_BUILDER->A04:$VOICE_HOLDER
    iput-object v0, p0, $VOICE_BUBBLE->A04:$VOICE_HOLDER
    iget-object v1, p1, $VOICE_BUILDER->A01:$VOICE_CLIP
    if-eqz v1, :missing
    iput-object v1, p0, $VOICE_BUBBLE->A01:$VOICE_CLIP
    iget-wide v0, p1, $VOICE_BUILDER->A00:J
    iput-wide v0, p0, $VOICE_BUBBLE->A00:J
    return-void
    :missing
    const-string v0, "Required value was null."
    new-instance v1, Ljava/lang/IllegalArgumentException;
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V
    throw v1
""".trimIndent()

/**
 * HBA.A00 cut down: the held message asked for its model through its interface getter, the cast's error text handed to
 * Kotlin's null check, then the cast, the shape the Save row's caster has.
 */
private val VOICE_CASTER_BODY = """
    invoke-interface {p0}, LX/Hl5;->A00()LX/Hl6;
    move-result-object v1
    const-string v0, "$AUDIO_MESSAGE_CAST"
    invoke-static {v1, v0}, LX/Zkv;->A0n(Ljava/lang/Object;Ljava/lang/String;)V
    check-cast v1, $VOICE_BUBBLE
    return-void
""".trimIndent()

private fun voiceField(owner: String, name: String, type: String, flags: Int = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value): Field =
    ImmutableField(owner, name, type, flags, null, null, null)

/** The base every thread view message model shares: the message's id behind getId() and the time it was sent. */
internal fun voiceBubbleBase(idGetter: String = "getId()Ljava/lang/String;"): MutableClass =
    fixtureClass(VOICE_BUBBLE_BASE, listOf(
        fixtureMethod("$VOICE_BUBBLE_BASE->$idGetter", "iget-object v0, p0, $VOICE_BUBBLE_BASE->A08:Ljava/lang/String;\nreturn-object v0", 2),
    ), extraFields = listOf(voiceField(VOICE_BUBBLE_BASE, "A08", "Ljava/lang/String;"), voiceField(VOICE_BUBBLE_BASE, "A02", "J")),
        flags = AccessFlags.PUBLIC.value or AccessFlags.ABSTRACT.value)

/** The voice bubble model with its one constructor, its clip, its length and its holder. */
internal fun voiceBubbleModel(
    body: String = VOICE_BUBBLE_BODY,
    flags: Int = AccessFlags.PUBLIC.value,
    clips: Int = 1,
    secondConstructor: Boolean = false,
): MutableClass {
    val constructors = listOf(fixtureMethod(SYNTHETIC_MESSAGE_LOG_VOICE, body, 4, flags)) +
        if (secondConstructor) listOf(fixtureMethod("$VOICE_BUBBLE-><init>()V", "invoke-direct {p0}, $VOICE_BUBBLE_BASE-><init>()V\nreturn-void", 1)) else emptyList()
    val fields = listOf(voiceField(VOICE_BUBBLE, "A00", "J"), voiceField(VOICE_BUBBLE, "A04", VOICE_HOLDER)) +
        (1..clips).map { voiceField(VOICE_BUBBLE, "A0$it", VOICE_CLIP) }
    return fixtureClass(VOICE_BUBBLE, constructors, superclass = VOICE_BUBBLE_BASE, extraFields = fields)
}

private fun voiceCaster(body: String = VOICE_CASTER_BODY, type: String = VOICE_CASTER) =
    fixtureClass(type, listOf(fixtureMethod("$type->A00()V", body, 3)))

/** The model, its base and the one place that casts a row's model to it. */
internal fun voiceBubbleFixture(
    model: MutableClass = voiceBubbleModel(),
    base: MutableClass = voiceBubbleBase(),
    casters: List<MutableClass> = listOf(voiceCaster()),
) = listOf(base, model) + casters

class MessageLogVoiceTest {
    @AfterTest fun reset() { activeProfile = SYNTHETIC_PROFILE }

    private fun MutableMethod.code() = implementation!!.instructions.toList()
    private fun constructorOf(classes: List<MutableClass>) = classes.single { it.type == VOICE_BUBBLE }.methods.single { it.hookId() == SYNTHETIC_MESSAGE_LOG_VOICE }
    private fun reference(at: Int, code: List<Instruction>) = (code[at] as ReferenceInstruction).reference.toString()

    /**
     * The finished model goes to the extension right before its constructor returns, from the register `this` is in.
     * Nothing else moves, the missing clip's check still lands on the throw, and a second pass changes nothing.
     */
    @Test fun theFinishedVoiceBubbleGoesToTheExtensionBeforeItsConstructorReturns() {
        val classes = voiceBubbleFixture()
        val found = findControls(classes)
        assertEquals(activeProfile.hooks.getValue(MESSAGE_LOG_VOICE).toList(), found.getValue(MESSAGE_LOG_VOICE).map { it.hookId() })
        validateControls(found, setOf(MESSAGE_LOG_VOICE))
        val method = constructorOf(classes)
        val before = method.code()
        val ret = before.indexOfFirst { it.opcode == Opcode.RETURN_VOID }
        val missing = before.indexOfFirst { it.opcode == Opcode.CONST_STRING }
        assertEquals(missing, before.branchTarget(before.indexOfFirst { it.opcode == Opcode.IF_EQZ }))
        injectControl(MESSAGE_LOG_VOICE, mapOf(MESSAGE_LOG_VOICE to listOf(method)))
        val code = method.code()
        assertEquals(before.size + 1, code.size)
        assertEquals(before.take(ret).map { it.opcode }, code.take(ret).map { it.opcode })
        assertEquals(ENCRYPTED_VOICE_BUBBLE, reference(ret, code))
        val call = code[ret] as RegisterRangeInstruction
        assertEquals(Opcode.INVOKE_STATIC_RANGE, call.opcode)
        assertEquals(1, call.registerCount)
        assertEquals(2, call.startRegister)
        assertEquals(before.drop(ret).map { it.opcode }, code.drop(ret + 1).map { it.opcode })
        assertEquals(missing + 1, code.branchTarget(code.indexOfFirst { it.opcode == Opcode.IF_EQZ }))
        injectControl(MESSAGE_LOG_VOICE, mapOf(MESSAGE_LOG_VOICE to listOf(method)))
        assertEquals(code, method.code())
    }

    @Test fun aVoiceBubbleThatIsntShapedLikeMessengersIsRefusedBeforeAnyEdit() {
        // Each case's find text has to be in the body exactly once, so no case can run on the body unchanged.
        fun changed(vararg swaps: Pair<String, String>): List<MutableClass> {
            var body = VOICE_BUBBLE_BODY
            for ((old, new) in swaps) {
                assertEquals(1, body.split(old).size - 1, old)
                body = body.replace(old, new)
            }
            return voiceBubbleFixture(voiceBubbleModel(body))
        }
        val store = "iput-object v1, p0, $VOICE_BUBBLE->A01:$VOICE_CLIP"
        val shapes = mapOf(
            "the clip goes in another class's field" to changed(store to "iput-object v1, p0, $VOICE_BUBBLE_BASE->A01:$VOICE_CLIP"),
            "the clip goes on another object" to changed(store to "iput-object v1, p1, $VOICE_BUBBLE->A01:$VOICE_CLIP"),
            "this is written over" to changed("return-void" to "move-object p0, v1\nreturn-void"),
            "a long written over this" to changed("iget-wide v0, p1" to "iget-wide v1, p1"),
            "two returns" to changed("return-void" to "return-void\n:other\nreturn-void"),
            "something jumps onto the return" to changed("iget-wide v0, p1" to "if-nez v0, :end\niget-wide v0, p1",
                "return-void" to ":end\nreturn-void"),
            "a static constructor" to voiceBubbleFixture(voiceBubbleModel(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)),
        )
        for ((case, classes) in shapes) {
            assertEquals(emptyList(), findControls(classes)[MESSAGE_LOG_VOICE].orEmpty(), case)
            val method = constructorOf(classes)
            val before = method.code()
            assertFailsWith<PatchException>(case) { injectControl(MESSAGE_LOG_VOICE, mapOf(MESSAGE_LOG_VOICE to listOf(method))) }
            assertEquals(before, method.code(), case)
        }
        // A model the extension couldn't read, or one the casts don't settle on, is never looked for.
        val noCast = VOICE_CASTER_BODY.replace("check-cast v1, $VOICE_BUBBLE\n", "")
        assertEquals(1, VOICE_CASTER_BODY.split("check-cast v1, $VOICE_BUBBLE\n").size - 1)
        val models = mapOf(
            "no getId on its chain" to voiceBubbleFixture(base = voiceBubbleBase("getKey()Ljava/lang/String;")),
            "getId isn't a String" to voiceBubbleFixture(base = voiceBubbleBase("getId()Ljava/lang/Object;")),
            "two clips" to voiceBubbleFixture(voiceBubbleModel(clips = 2)),
            "no clip" to voiceBubbleFixture(voiceBubbleModel(clips = 0)),
            "two constructors" to voiceBubbleFixture(voiceBubbleModel(secondConstructor = true)),
            "no cast after the error text" to voiceBubbleFixture(casters = listOf(voiceCaster(noCast))),
            "the casts name two classes" to voiceBubbleFixture(casters = listOf(voiceCaster(),
                voiceCaster(VOICE_CASTER_BODY.replace("check-cast v1, $VOICE_BUBBLE", "check-cast v1, $VOICE_BUBBLE_BASE")
                    .replace(VOICE_CASTER, "LX/HBB;"), "LX/HBB;"))),
            "nothing casts to it" to voiceBubbleFixture(casters = emptyList()),
        )
        for ((case, classes) in models) {
            assertEquals(emptyList(), findControls(classes)[MESSAGE_LOG_VOICE].orEmpty(), case)
            assertEquals(emptyList(), findMessageLogVoice(classes), case)
        }
    }

    /** Each build's voice bubble model, by the id the profile records, hands itself over right before its constructor returns. */
    @Tag("native") @Test fun everySupportedBuildHandsOverItsVoiceBubble() {
        try {
            for (apk in stockApksByProfile()) {
                val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
                activeProfile = controlProfileFor(code)
                val classes = StockFixtureCache.classes(apk)
                // 591 names the voice cast through its string tables, which a patch run reads in before any finder.
                activeStringTables = redexStringTables(classes)
                val method = MutableMethod(recordedHooks(apk, "message_log_voice").single())
                val id = method.hookId()
                val before = method.implementation!!.instructions.toList()
                val ret = before.indices.single { before[it].opcode == Opcode.RETURN_VOID }
                // The register `this` is in, as the stock store of the clip on the model names it.
                val stored = before.single {
                    it.opcode == Opcode.IPUT_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).let { field ->
                        field.definingClass == method.definingClass && field.type == "Landroid/net/Uri;"
                    }
                } as TwoRegisterInstruction
                injectControl("message_log", mapOf("message_log_voice" to listOf(method)))
                val after = method.implementation!!.instructions.toList()
                assertEquals(before.size + 1, after.size, code)
                assertEquals(before.take(ret).map { it.opcode }, after.take(ret).map { it.opcode }, code)
                assertEquals("Lapp/hushmessenger/extension/Settings;->encryptedVoiceBubble(Ljava/lang/Object;)V",
                    (after[ret] as ReferenceInstruction).reference.toString(), code)
                val call = after[ret] as RegisterRangeInstruction
                assertEquals(Opcode.INVOKE_STATIC_RANGE, call.opcode, code)
                assertEquals(1, call.registerCount, code)
                assertEquals(stored.registerB, call.startRegister, code)
                assertEquals(Opcode.RETURN_VOID, after[ret + 1].opcode, code)
                assertEquals(setOf(id), activeProfile.hooks["message_log_voice"], code)
                assertEquals(listOf(id), findMessageLogVoice(classes).map { it.hookId() }, code)
            }
        } finally {
            activeProfile = SYNTHETIC_PROFILE
            activeStringTables = emptyMap()
        }
    }
}
