/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.links

import app.morphe.ExtensionDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.drafts.LINK_PREVIEW_RULES_SEND
import app.morphe.patches.telegram.misc.drafts.applyLinkPreviewRules
import app.morphe.patches.telegram.misc.drafts.linkPreviewRulesClasses
import app.morphe.patches.telegram.misc.drafts.resolveLinkPreviewRules
import app.morphe.patches.telegram.misc.extension.parameterRegister
import app.morphe.patches.telegram.misc.extension.parameterRegisterNumber
import app.morphe.util.ControlFlow
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origRef
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/** Clean links in messages you send (#142) on the pinned builds: the send's start hands its parameters over, and nothing else moves. */
class SentLinksFixtureTest {
    @Test
    fun `the send hands its parameters to the cleaner first and keeps every stock instruction`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = contextOf(build)
            val site = context.resolveSentLinks()
            val send = site.method
            assertEquals("$name: the send is SendMessagesHelper's", "sendMessage", send.origName)
            assertEquals("$name: the send takes its parameters only", listOf(SENT_PARAMS), send.origParameterTypes)
            val stock = shapeOf(send.body())
            val params = send.parameterRegisterNumber(0)
            assertStubsUnwritten(name, context)

            context.applySentLinks(site)

            val body = send.body()
            val hook = body[0]
            assertEquals("$name: the hook is a range call", Opcode.INVOKE_STATIC_RANGE, hook.opcode)
            assertEquals("$name: the hook calls the cleaner", CLEAN_SENT, hook.origRef())
            hook as RegisterRangeInstruction
            assertEquals("$name: the hook hands over the send's parameters", params, hook.startRegister)
            assertEquals("$name: the hook hands over one register", 1, hook.registerCount)
            assertEquals("$name: every stock instruction follows the hook", stock, shapeOf(body.drop(1)))
            val flow = ControlFlow.of(send)
            assertEquals("$name: the hook runs on into the stock code", listOf(1), flow.normal[0])
            assertTrue("$name: nothing comes back to the hook", flow.normal.none { 0 in it } && flow.exceptional.none { 0 in it })
            assertStubsWritten(name, context)
        }
    }

    @Test
    fun `Fix link previews and the cleaner both run before the send in either order`() {
        for (build in Fixtures.declaredBuilds()) for (previewsFirst in listOf(true, false)) {
            val context = contextOf(build)
            val sent = context.resolveSentLinks()
            val rules = context.resolveLinkPreviewRules()
            val stock = shapeOf(sent.method.body())
            if (previewsFirst) {
                context.applyLinkPreviewRules(rules)
                context.applySentLinks(sent)
            } else {
                context.applySentLinks(sent)
                context.applyLinkPreviewRules(rules)
            }
            val body = sent.method.body()
            assertEquals("${build.name}: both hooks, the last applied first", setOf(CLEAN_SENT, LINK_PREVIEW_RULES_SEND),
                body.take(2).map { it.origRef() }.toSet())
            assertEquals("${build.name}: then every stock instruction", stock, shapeOf(body.drop(2)))
        }
    }

    @Test
    fun `a send that changed shape is refused and nothing is written`() {
        for (build in Fixtures.declaredBuilds()) {
            val cases = linkedMapOf<String, Pair<Set<String>, (MutableMethod) -> Unit>>(
                "SendMessagesHelper is missing" to (setOf(SENT_HELPER) to { _: MutableMethod -> }),
                "the send no longer reads its text" to (emptySet<String>() to { send -> nopReads(send, SENT_MESSAGE) }),
                "the send no longer reads its formatting" to (emptySet<String>() to { send -> nopReads(send, SENT_ENTITIES) }),
                "the send no longer reads the picked link preview" to (emptySet<String>() to { send ->
                    nopReads(send, "$SENT_PARAMS->mediaWebPage:$SENT_MEDIA_WEB_PAGE")
                }),
                "the send branches back to its start" to (emptySet<String>() to { send ->
                    send.addInstructionsWithLabels(1, "if-eqz ${send.parameterRegister(0)}, :hush_top",
                        ExternalLabel("hush_top", send.getInstruction(0)))
                }),
                "$SENT_WEB_PAGE is missing" to (setOf(SENT_WEB_PAGE) to { _: MutableMethod -> }),
            )
            for ((why, case) in cases) {
                val (leaveOut, change) = case
                val context = contextOf(build, leaveOut)
                val send = if (SENT_HELPER in leaveOut) null else sendOf(context).also(change)
                val before = send?.let { shapeOf(it.body()) }
                try {
                    context.resolveSentLinks()
                    fail("${build.name}: $why was accepted")
                } catch (refused: PatchException) {
                    assertEquals("${build.name}: says why", why, refused.message)
                }
                if (send != null) assertEquals("${build.name}: $why leaves the send alone", before, shapeOf(send.body()))
                assertStubsUnwritten("${build.name}: $why", context)
            }
        }
    }

    private fun nopReads(send: MutableMethod, field: String) {
        val reads = send.body().indices.filter { send.body()[it].opcode == Opcode.IGET_OBJECT && send.body()[it].origRef() == field }
        assertTrue("the send reads $field", reads.isNotEmpty())
        reads.forEach { send.replaceInstruction(it, "nop") }
    }

    /** Until the patch writes them, the stubs read the extension's own stand-in. */
    private fun assertStubsUnwritten(name: String, context: BytecodePatchContext) {
        val links = context.tgMutableClassDefBy(LINKS)
        for ((stub, _, _) in SENT_LINK_STUBS) {
            val body = links.methods.single { it.origName == stub }.body()
            assertTrue("$name: $stub is still the stand-in", body.any { it.origRef()?.startsWith(SENT_FACE) == true })
        }
    }

    /** Every stub reads and writes only the send's own fields. */
    private fun assertStubsWritten(name: String, context: BytecodePatchContext) {
        val links = context.tgMutableClassDefBy(LINKS)
        val wanted = mapOf(
            "sentText" to setOf("$SENT_PARAMS->richMessage:Lorg/telegram/tgnet/tl/TL_iv\$RichMessage;",
                "$SENT_PARAMS->retryMessageObject:Lorg/telegram/messenger/MessageObject;", SENT_MESSAGE),
            "setSentText" to setOf(SENT_MESSAGE),
            "sentEntities" to setOf(SENT_ENTITIES),
            "sentPreview" to setOf(CHOSEN, PAGE, URL),
            "setSentPreview" to setOf(CHOSEN, PAGE, URL),
        )
        assertEquals("$name: one check per stub", SENT_LINK_STUBS.map { it.first }.toSet(), wanted.keys)
        for ((stub, fields) in wanted) {
            val body = links.methods.single { it.origName == stub }.body()
            assertTrue("$name: $stub no longer asks the extension's stand-in", body.none { it.origRef()?.startsWith(SENT_FACE) == true })
            val touched = body.filter { (it as? ReferenceInstruction)?.reference is FieldReference }.mapNotNull { it.origRef() }.toSet()
            assertEquals("$name: the fields $stub reads and writes", fields, touched)
        }
        val writes = links.methods.single { it.origName == "setSentPreview" }.body().filter { it.opcode == Opcode.IPUT_OBJECT }
        assertEquals("$name: only the picked page's address is written", listOf(URL), writes.map { it.origRef() })
    }

    private fun contextOf(build: File, leaveOut: Set<String> = emptySet()): BytecodePatchContext =
        PatchContexts.of((ExtensionDex.classes() + linkPreviewRulesClasses(build, leaveOut)).distinctBy(ClassDef::getType))

    private fun sendOf(context: BytecodePatchContext): MutableMethod = context.tgMutableClassDefBy(SENT_HELPER).methods.single {
        it.origName == "sendMessage" && it.origParameterTypes == listOf(SENT_PARAMS) && it.implementation != null }

    private fun Method.body(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()

    /** What each instruction does, nops left out and every goto read alike, since an insert can widen one. */
    private fun shapeOf(body: List<Instruction>): List<Pair<Opcode, String?>> = body.filter { it.opcode != Opcode.NOP }
        .map { (if (it.opcode in GOTOS) Opcode.GOTO else it.opcode) to it.origRef() }

    private companion object {
        const val CHOSEN = "$SENT_PARAMS->mediaWebPage:$SENT_MEDIA_WEB_PAGE"
        const val PAGE = "$SENT_MESSAGE_MEDIA->webpage:$SENT_WEB_PAGE"
        const val URL = "$SENT_WEB_PAGE->url:Ljava/lang/String;"
        const val SENT_FACE = "Lapp/hushtelegram/extension/telegram/misc/LinkRouting\$Sent;"
        val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
    }
}
