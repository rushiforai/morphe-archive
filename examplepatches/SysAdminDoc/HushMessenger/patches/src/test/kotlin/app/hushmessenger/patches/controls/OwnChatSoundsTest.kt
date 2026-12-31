package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element
import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.recordedHooks
import app.hushmessenger.patches.stockApksByProfile
import org.junit.jupiter.api.Tag

/** 588's sound player, the one class whose static sound method plays the send, sent and in-app message sounds. */
private const val OCX_PLAYER = "LX/AhH;"
private const val OCX_DESCRIPTOR = "Landroid/content/res/AssetFileDescriptor;"
private const val OCX_OPEN = "Landroid/content/res/Resources;->openRawResourceFd(I)$OCX_DESCRIPTOR"
private const val OCX_SOUND = "$OCX_PLAYER->A05(${OCX_PLAYER}FIIZ)Z"
private const val OCX_PREPARED = "LX/Bx5;"
private const val OCX_RECEIVER = "LX/Ngl;"
private const val OCX_ATTRIBUTES = "Landroid/media/AudioAttributes\$Builder;"
private const val OCX_STREAM_CALL = "Lapp/hushmessenger/extension/OwnChatSounds;->stream(II)I"
private const val OCX_LEVEL_CALL = "Lapp/hushmessenger/extension/OwnChatSounds;->level(FI)F"
private const val OCX_DELIVERED_CALL = "Lapp/hushmessenger/extension/OwnChatSounds;->delivered()V"

internal const val SYNTHETIC_OWN_CHAT_SOUNDS = OCX_SOUND
internal const val SYNTHETIC_OWN_CHAT_SOUNDS_PREPARED = "$OCX_PREPARED->run()V"
internal const val SYNTHETIC_OWN_CHAT_SOUNDS_DELIVERED = "$OCX_RECEIVER->EzR(Landroid/content/Context;Landroid/content/Intent;LX/0Md;)V"

/**
 * The sound method cut down to its file descriptor route: it opens the raw sound by the id in its third parameter, hands
 * the descriptor's file, offset and length to a new MediaPlayer and closes it. With 16 registers the parameters are v11
 * (the player), v12 (volume), v13 (the sound), v14 (the stream) and v15, as in 588.
 */
private fun ocxPlayer(
    owner: String = OCX_PLAYER,
    registers: Int = 16,
    soundParameter: Int = 2,
    opens: Int = 1,
    closes: Boolean = true,
    static: Boolean = true,
): MutableMethod {
    val p = registers - 5
    val open = listOf("invoke-virtual {v0, v${p + soundParameter}}, $OCX_OPEN", "move-result-object v1")
    val body = listOf(
        "iget-object v8, v$p, $owner->A07:Landroid/content/Context;",
        "invoke-virtual {v8}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;",
        "move-result-object v0",
    ) + List(opens) { open }.flatten() + listOf(
        "if-eqz v1, :quiet",
        "new-instance v3, Landroid/media/MediaPlayer;",
        "invoke-direct {v3}, Landroid/media/MediaPlayer;-><init>()V",
        "iput-object v3, v$p, $owner->A00:Landroid/media/MediaPlayer;",
        "invoke-virtual {v1}, $OCX_DESCRIPTOR->getFileDescriptor()Ljava/io/FileDescriptor;",
        "move-result-object v4",
        "invoke-virtual {v1}, $OCX_DESCRIPTOR->getStartOffset()J",
        "move-result-wide v5",
        "invoke-virtual {v1}, $OCX_DESCRIPTOR->getLength()J",
        "move-result-wide v7",
        "invoke-virtual/range {v3 .. v8}, Landroid/media/MediaPlayer;->setDataSource(Ljava/io/FileDescriptor;JJ)V",
    ) + listOfNotNull(if (closes) "invoke-virtual {v1}, $OCX_DESCRIPTOR->close()V" else null) + listOf(
        "const/4 v2, 0x1",
        "return v2",
        ":quiet",
        "const/4 v2, 0x0",
        "return v2",
    )
    val flags = AccessFlags.PUBLIC.value or (if (static) AccessFlags.STATIC.value else 0)
    return fixtureMethod("$owner->A05(${owner}FIIZ)Z", body.joinToString("\n"), registers = registers, flags = flags)
}

/**
 * 590's LX/bqp;->run()V cut down: it calls the sound method with play off on v1 (the id) and v2 (the stream), then gives
 * the player audio attributes on v2, and after preparing it sets the player to the volume v4 it passed. [streamWritten]
 * puts another stream in v2 between the two, [attributes] leaves the attributes out, [calls] calls the sound method that
 * many times, [volumeWritten] puts another volume in v4 before the player takes it and [volumeSet] leaves that out.
 */
private fun ocxPrepared(streamWritten: Boolean = false, attributes: Boolean = true, calls: Int = 1, volumeWritten: Boolean = false,
                        volumeSet: Boolean = true): MutableMethod {
    val call = listOf("invoke-static {v3, v4, v1, v2, v0}, $OCX_SOUND", "move-result v0")
    val body = listOf(
        "iget-object v3, v5, $OCX_PREPARED->A02:$OCX_PLAYER",
        "iget v1, v5, $OCX_PREPARED->A01:I",
        "const/4 v2, 0x1",
        "const v4, 0x3db851ec",
        "const/4 v0, 0x0",
    ) + List(calls) { call }.flatten() + listOf(
        "if-eqz v0, :done",
        "iget-object v1, v3, $OCX_PLAYER->A00:Landroid/media/MediaPlayer;",
        "if-eqz v1, :done",
        "new-instance v0, $OCX_ATTRIBUTES",
        "invoke-direct {v0}, $OCX_ATTRIBUTES-><init>()V",
    ) + listOfNotNull(if (streamWritten) "const/4 v2, 0x3" else null) + listOfNotNull(
        if (attributes) "invoke-virtual {v0, v2}, $OCX_ATTRIBUTES->setLegacyStreamType(I)$OCX_ATTRIBUTES" else null,
    ) + listOf(
        "invoke-virtual {v0}, $OCX_ATTRIBUTES->build()Landroid/media/AudioAttributes;",
        "move-result-object v0",
        "invoke-virtual {v1, v0}, Landroid/media/MediaPlayer;->setAudioAttributes(Landroid/media/AudioAttributes;)V",
        "iget-object v2, v3, $OCX_PLAYER->A00:Landroid/media/MediaPlayer;",
        "invoke-virtual {v2}, Landroid/media/MediaPlayer;->prepare()V",
    ) + listOfNotNull(if (volumeWritten) "const v4, 0x3f800000" else null) + listOfNotNull(
        if (volumeSet) "invoke-virtual {v2, v4, v4}, Landroid/media/MediaPlayer;->setVolume(FF)V" else null,
    ) + listOf(
        ":done",
        "return-void",
    )
    return fixtureMethod(SYNTHETIC_OWN_CHAT_SOUNDS_PREPARED, body.joinToString("\n"), registers = 6)
}

/**
 * The open chat's thread update receiver cut down to its delivery receipt: the broadcast's cause, then for a delivery
 * receipt the trace entry Messenger starts. [value] is the trace's op, [traces] how many it starts, and [jumped] reaches
 * the trace by a goto from the receipt check, as 590 does. this, the Context, the Intent and the last are v4 to v7.
 */
private fun ocxReceiver(value: String = "delivery_receipt_rendered", traces: Int = 1, jumped: Boolean = false): MutableMethod {
    val trace = listOf(
        "const-string v1, \"op\"",
        "const-string v0, \"$value\"",
        "invoke-interface {v2, v1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
    )
    val body = listOf(
        "const-string v0, \"broadcast_cause\"",
        "invoke-virtual {v6, v0}, Landroid/content/Intent;->getSerializableExtra(Ljava/lang/String;)Ljava/io/Serializable;",
        "move-result-object v0",
        "sget-object v1, LX/Nnj;->A03:LX/Nnj;",
        "if-ne v0, v1, :done",
        "new-instance v2, Ljava/util/HashMap;",
        "invoke-direct {v2}, Ljava/util/HashMap;-><init>()V",
    ) + (if (jumped) listOf("goto :trace", ":skipped", "return-void", ":trace") else emptyList()) +
        List(traces) { trace }.flatten() + listOf(":done", "return-void")
    return fixtureMethod(SYNTHETIC_OWN_CHAT_SOUNDS_DELIVERED, body.joinToString("\n"), registers = 8)
}

internal fun ownChatSoundsFixture(): List<MutableClass> = listOf(
    fixtureClass(OCX_PLAYER, listOf(ocxPlayer())),
    fixtureClass(OCX_PREPARED, listOf(ocxPrepared()), interfaces = listOf("Ljava/lang/Runnable;")),
    fixtureClass(OCX_RECEIVER, listOf(ocxReceiver())),
)

private fun MutableMethod.ocxCode() = implementation!!.instructions.toList()

private fun Instruction.ocxReference() = (this as? ReferenceInstruction)?.reference?.toString()

private fun Instruction.ocxRegisters(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> emptyList()
}

private fun Instruction.ocxString() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

class OwnChatSoundsTest {
    // #393: the new-message sound rings from a channel whose sound address only this provider can open.
    @Test fun theManifestGetsTheSoundProviderUnderMessengersPackage() {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
            "<manifest package=\"com.facebook.orca\"><application/></manifest>".byteInputStream())
        document.addMessageSound()
        val provider = document.getElementsByTagName("provider").item(0) as Element
        assertEquals(SOUND_PROVIDER, provider.getAttribute("android:name"))
        assertEquals("com.facebook.orca$SOUND_AUTHORITY_SUFFIX", provider.getAttribute("android:authorities"))
        assertEquals("false", provider.getAttribute("android:exported"))
        assertEquals("true", provider.getAttribute("android:grantUriPermissions"))
        assertEquals("application", provider.parentNode.nodeName)
    }

    private fun hook(method: MutableMethod) = injectControl(OWN_CHAT_SOUNDS, mapOf(OWN_CHAT_SOUNDS to listOf(method)))

    @Test fun theFinderAndItsMirrorTakeThePlayer() {
        assertEquals(setOf(SYNTHETIC_OWN_CHAT_SOUNDS), findOwnChatSounds(ownChatSoundsFixture()).map { it.hookId() }.toSet())
        assertEquals(setOf(SYNTHETIC_OWN_CHAT_SOUNDS), findControls(ownChatSoundsFixture()).getValue(OWN_CHAT_SOUNDS).map { it.hookId() }.toSet())
    }

    /**
     * The open becomes the extension call on the same resources and sound registers, the id and stream go to the
     * extension's stream answer first, then the volume and id to its level answer, and nothing else moves.
     */
    @Test fun theRawSoundOpenGoesThroughTheExtension() {
        val method = ocxPlayer()
        val before = method.ocxCode()
        val open = before.indexOfFirst { it.ocxReference() == OCX_OPEN }
        hook(method)
        val code = method.ocxCode()
        assertEquals(before.size + 4, code.size)
        assertEquals(Opcode.INVOKE_STATIC_RANGE, code[0].opcode)
        assertEquals(OCX_STREAM_CALL, code[0].ocxReference())
        assertEquals(listOf(13, 14), code[0].ocxRegisters())
        assertEquals(Opcode.MOVE_RESULT, code[1].opcode)
        assertEquals(14, (code[1] as OneRegisterInstruction).registerA)
        // The volume is the second parameter, v12, right before the id.
        assertEquals(Opcode.INVOKE_STATIC_RANGE, code[2].opcode)
        assertEquals(OCX_LEVEL_CALL, code[2].ocxReference())
        assertEquals(listOf(12, 13), code[2].ocxRegisters())
        assertEquals(Opcode.MOVE_RESULT, code[3].opcode)
        assertEquals(12, (code[3] as OneRegisterInstruction).registerA)
        val rest = code.drop(4)
        assertEquals(Opcode.INVOKE_STATIC, rest[open].opcode)
        assertEquals(OWN_CHAT_SOUNDS_CALL, rest[open].ocxReference())
        val call = rest[open] as FiveRegisterInstruction
        assertEquals(listOf(2, 0, 13), listOf(call.registerCount, call.registerC, call.registerD))
        assertEquals(Opcode.MOVE_RESULT_OBJECT, rest[open + 1].opcode)
        assertEquals(1, (rest[open + 1] as OneRegisterInstruction).registerA)
        assertTrue(code.none { it.ocxReference() == OCX_OPEN })
        assertEquals(before.filterIndexed { i, _ -> i != open }.map { it.opcode }, rest.filterIndexed { i, _ -> i != open }.map { it.opcode })
    }

    @Test fun aSecondPassLeavesTheHookAsItIs() {
        val method = ocxPlayer()
        hook(method)
        assertTrue(method.validateOwnChatSounds().hooked)
        val code = method.ocxCode().map { it.opcode to it.ocxReference() }
        hook(method)
        assertEquals(code, method.ocxCode().map { it.opcode to it.ocxReference() })
        assertEquals(1, method.ocxCode().count { it.ocxReference() == OWN_CHAT_SOUNDS_CALL })
        assertEquals(1, method.ocxCode().count { it.ocxReference() == OCX_STREAM_CALL })
        assertEquals(1, method.ocxCode().count { it.ocxReference() == OCX_LEVEL_CALL })
    }

    @Test fun onlyTheStockShapeIsTaken() {
        assertFalse(ocxPlayer().validateOwnChatSounds().hooked)
        // An instance method, a sound from another parameter, two opens, a descriptor nobody closes.
        assertNull(ocxPlayer(static = false).rawSoundSite())
        assertNull(ocxPlayer(soundParameter = 3).rawSoundSite())
        assertNull(ocxPlayer(opens = 2).rawSoundSite())
        assertNull(ocxPlayer(closes = false).rawSoundSite())
        // Two players of the same shape leave the finder with nothing to pick.
        assertTrue(findOwnChatSounds(listOf(fixtureClass(OCX_PLAYER, listOf(ocxPlayer())), fixtureClass("LX/Ak0;", listOf(ocxPlayer(owner = "LX/Ak0;"))))).isEmpty())
        assertFailsWith<PatchException> { ocxPlayer(soundParameter = 3).validateOwnChatSounds() }
    }

    /** The sound's and stream's registers come from the method's frame, so a smaller one moves them with it. */
    @Test fun theHookFollowsTheFramesRegisters() {
        val method = ocxPlayer(registers = 14)
        val site = method.validateOwnChatSounds()
        assertEquals(11, site.id)
        assertEquals(12, site.stream)
        assertEquals(0, site.resources)
        hook(method)
        val call = method.ocxCode().single { it.ocxReference() == OWN_CHAT_SOUNDS_CALL } as FiveRegisterInstruction
        assertEquals(11, call.registerD)
        assertEquals(listOf(11, 12), method.ocxCode().single { it.ocxReference() == OCX_STREAM_CALL }.ocxRegisters())
        assertEquals(listOf(10, 11), method.ocxCode().single { it.ocxReference() == OCX_LEVEL_CALL }.ocxRegisters())
    }

    @Test fun thePreparedSoundAndTheDeliveryReceiptAreFoundByThePatchAndItsMirror() {
        val classes = ownChatSoundsFixture()
        assertEquals(listOf(SYNTHETIC_OWN_CHAT_SOUNDS_PREPARED), findPreparedChatSounds(classes).map { it.hookId() })
        assertEquals(listOf(SYNTHETIC_OWN_CHAT_SOUNDS_DELIVERED), findDeliveredChatSound(classes).map { it.hookId() })
        val mirrored = findControls(classes)
        assertEquals(listOf(SYNTHETIC_OWN_CHAT_SOUNDS_PREPARED), mirrored.getValue(OWN_CHAT_SOUNDS_PREPARED).map { it.hookId() })
        assertEquals(listOf(SYNTHETIC_OWN_CHAT_SOUNDS_DELIVERED), mirrored.getValue(OWN_CHAT_SOUNDS_DELIVERED).map { it.hookId() })
    }

    /**
     * The volume and id go to the extension's level answer, then the id and stream to its stream answer, right before the
     * sound call, so the call, the audio attributes and the player's volume after it get what they answer. Nothing else
     * moves, and a second pass adds nothing.
     */
    @Test fun thePreparedSoundsStreamGoesThroughTheExtensionBeforeTheCall() {
        val method = ocxPrepared()
        val before = method.ocxCode()
        val call = before.indexOfFirst { it.ocxReference() == OCX_SOUND }
        injectControl(OWN_CHAT_SOUNDS, mapOf(OWN_CHAT_SOUNDS_PREPARED to listOf(method)))
        val code = method.ocxCode()
        assertEquals(before.size + 4, code.size)
        assertEquals(Opcode.INVOKE_STATIC, code[call].opcode)
        assertEquals(OCX_LEVEL_CALL, code[call].ocxReference())
        assertEquals(listOf(4, 1), code[call].ocxRegisters())
        assertEquals(Opcode.MOVE_RESULT, code[call + 1].opcode)
        assertEquals(4, (code[call + 1] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.INVOKE_STATIC, code[call + 2].opcode)
        assertEquals(OCX_STREAM_CALL, code[call + 2].ocxReference())
        assertEquals(listOf(1, 2), code[call + 2].ocxRegisters())
        assertEquals(Opcode.MOVE_RESULT, code[call + 3].opcode)
        assertEquals(2, (code[call + 3] as OneRegisterInstruction).registerA)
        assertEquals(OCX_SOUND, code[call + 4].ocxReference())
        assertEquals(before.map { it.opcode }, (code.take(call) + code.drop(call + 4)).map { it.opcode })
        assertTrue(method.validatePreparedChatSounds().hooked)
        injectControl(OWN_CHAT_SOUNDS, mapOf(OWN_CHAT_SOUNDS_PREPARED to listOf(method)))
        assertEquals(1, method.ocxCode().count { it.ocxReference() == OCX_STREAM_CALL })
        assertEquals(1, method.ocxCode().count { it.ocxReference() == OCX_LEVEL_CALL })
    }

    @Test fun aPreparedSoundThatSetsAnotherStreamIsRefusedBeforeAnyEdit() {
        // Another stream written between the call and the attributes, no attributes, two calls, another volume written
        // before the player takes it, no volume set.
        for (method in listOf(ocxPrepared(streamWritten = true), ocxPrepared(attributes = false), ocxPrepared(calls = 2),
                ocxPrepared(volumeWritten = true), ocxPrepared(volumeSet = false))) {
            assertNull(method.preparedSoundSite())
            val before = method.ocxCode().map { it.opcode }
            assertFailsWith<PatchException> { injectControl(OWN_CHAT_SOUNDS, mapOf(OWN_CHAT_SOUNDS_PREPARED to listOf(method))) }
            assertEquals(before, method.ocxCode().map { it.opcode })
        }
        assertTrue(findPreparedChatSounds(listOf(fixtureClass(OCX_PREPARED, listOf(ocxPrepared(streamWritten = true))))).isEmpty())
        assertTrue(findControls(listOf(fixtureClass(OCX_PREPARED, listOf(ocxPrepared(attributes = false))))).getValue(OWN_CHAT_SOUNDS_PREPARED).isEmpty())
    }

    /** The Delivered sound plays right before the delivery receipt's trace entry, and a jump onto the trace runs it too. */
    @Test fun theDeliveryReceiptPlaysTheDeliveredSoundBeforeItsTrace() {
        for (jumped in listOf(false, true)) {
            val method = ocxReceiver(jumped = jumped)
            val before = method.ocxCode()
            val op = before.indexOfFirst { it.ocxString() == "op" }
            injectControl(OWN_CHAT_SOUNDS, mapOf(OWN_CHAT_SOUNDS_DELIVERED to listOf(method)))
            val code = method.ocxCode()
            assertEquals(before.size + 1, code.size, "jumped $jumped")
            assertEquals(Opcode.INVOKE_STATIC, code[op].opcode)
            assertEquals(OCX_DELIVERED_CALL, code[op].ocxReference())
            assertEquals("op", code[op + 1].ocxString())
            assertEquals(before.map { it.opcode }, code.filterIndexed { i, _ -> i != op }.map { it.opcode })
            if (jumped) assertTrue(op in method.jumpTargets(), "the goto lands on the sound")
            injectControl(OWN_CHAT_SOUNDS, mapOf(OWN_CHAT_SOUNDS_DELIVERED to listOf(method)))
            assertEquals(1, method.ocxCode().count { it.ocxReference() == OCX_DELIVERED_CALL })
        }
    }

    @Test fun aReceiverThatTracesSomethingElseOrTwiceIsNeitherFoundNorHooked() {
        for (method in listOf(ocxReceiver(value = "read_receipt_rendered"), ocxReceiver(traces = 2))) {
            assertNull(method.deliveredSoundSite())
            assertTrue(findDeliveredChatSound(listOf(fixtureClass(OCX_RECEIVER, listOf(method)))).isEmpty())
            assertTrue(findControls(listOf(fixtureClass(OCX_RECEIVER, listOf(method)))).getValue(OWN_CHAT_SOUNDS_DELIVERED).isEmpty())
            val before = method.ocxCode().map { it.opcode }
            assertFailsWith<PatchException> { injectControl(OWN_CHAT_SOUNDS, mapOf(OWN_CHAT_SOUNDS_DELIVERED to listOf(method))) }
            assertEquals(before, method.ocxCode().map { it.opcode })
        }
    }

    /** 590's sound method, prepared sound and open chat receiver take their hooks on every supported build. */
    @Tag("native") @Test fun everySupportedBuildHandsOverItsChatSoundsStreamAndDelivered() {
        try {
            for (apk in stockApksByProfile()) {
                val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
                activeProfile = controlProfileFor(code)
                val classes = StockFixtureCache.classes(apk)
                val stream = "Lapp/hushmessenger/extension/OwnChatSounds;->stream(II)I"
                val player = MutableMethod(recordedHooks(apk, "own_chat_sounds").single())
                val sound = player.hookId()
                // The sound method's id and stream parameters, the registers the stock method keeps them in.
                val idAndStream = listOf(player.parameterRegister(2), player.parameterRegister(3))
                val volumeAndId = listOf(player.parameterRegister(1), player.parameterRegister(2))
                injectControl("own_chat_sounds", mapOf("own_chat_sounds" to listOf(player)))
                val start = player.implementation!!.instructions.take(4)
                assertEquals(stream, start[0].ocxReference(), code)
                assertEquals(idAndStream, start[0].ocxRegisters(), code)
                assertEquals(idAndStream[1], (start[1] as OneRegisterInstruction).registerA, code)
                assertEquals(OCX_LEVEL_CALL, start[2].ocxReference(), code)
                assertEquals(volumeAndId, start[2].ocxRegisters(), code)
                assertEquals(volumeAndId[0], (start[3] as OneRegisterInstruction).registerA, code)

                val run = MutableMethod(recordedHooks(apk, "own_chat_sounds_prepared").single())
                val prepared = run.hookId()
                // The prepared sound's own call: its id and stream arguments are the registers the hook hands over.
                val stockCall = run.implementation!!.instructions.first { it.ocxReference() == sound }.ocxRegisters()
                injectControl("own_chat_sounds", mapOf("own_chat_sounds_prepared" to listOf(run)))
                val runCode = run.implementation!!.instructions.toList()
                val call = runCode.indexOfFirst { it.ocxReference() == sound }
                assertEquals(stream, runCode[call - 2].ocxReference(), code)
                assertEquals(listOf(stockCall[2], stockCall[3]), runCode[call - 2].ocxRegisters(), code)
                assertEquals(stockCall[3], (runCode[call - 1] as OneRegisterInstruction).registerA, code)
                assertEquals(OCX_LEVEL_CALL, runCode[call - 4].ocxReference(), code)
                assertEquals(listOf(stockCall[1], stockCall[2]), runCode[call - 4].ocxRegisters(), code)
                assertEquals(stockCall[1], (runCode[call - 3] as OneRegisterInstruction).registerA, code)

                val receiver = MutableMethod(recordedHooks(apk, "own_chat_sounds_delivered").single())
                val delivered = receiver.hookId()
                injectControl("own_chat_sounds", mapOf("own_chat_sounds_delivered" to listOf(receiver)))
                val receiverCode = receiver.implementation!!.instructions.toList()
                val op = receiverCode.indices.first { receiverCode[it].ocxString() == "op" && receiverCode.getOrNull(it + 1)?.ocxString() == "delivery_receipt_rendered" }
                assertEquals("Lapp/hushmessenger/extension/OwnChatSounds;->delivered()V", receiverCode[op - 1].ocxReference(), code)

                assertEquals(listOf(prepared), findPreparedChatSounds(classes).map { it.hookId() }, code)
                assertEquals(listOf(delivered), findDeliveredChatSound(classes).map { it.hookId() }, code)
            }
        } finally {
            activeProfile = SYNTHETIC_PROFILE
        }
    }
}
