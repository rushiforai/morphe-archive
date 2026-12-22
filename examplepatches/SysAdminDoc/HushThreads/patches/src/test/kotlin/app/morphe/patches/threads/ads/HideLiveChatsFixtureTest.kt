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
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.threads.download.TreeModelFixtures
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Hide live chats on each declared build: runs independently of Hide ads, wires the shared feed
 * cache filter and itemUnitType stub, verifies the build's feedItemType enum defines
 * LIVE_CHAT_IN_FEED_UNIT, and refuses a build whose enum drops it before toggling status.
 */
class HideLiveChatsFixtureTest {
    private val feedAds = "$EXTENSION_PACKAGE/ads/FeedAds;"

    private fun buildContext(build: File): Pair<app.morphe.patcher.patch.BytecodePatchContext, String> {
        FeedPageMergeFingerprint.clearMatch()
        val models = TreeModelFixtures.of(build)
        val cache = FixtureDex.classes(build, setOf(FEED_CACHE))
        val merge = cache.getValue(FEED_CACHE).methods.single { m ->
            m.returnType == "Ljava/lang/Object;" &&
                m.implementation?.instructions?.any {
                    (it as? ReferenceInstruction)?.reference?.toString()
                        ?.contains("addAndSaveItemsFromFeedFetchSuccess\$2\$2;-><init>") == true
                } == true
        }
        val getter = merge.implementation!!.instructions.mapNotNull { ins ->
            if (ins.opcode != Opcode.INVOKE_VIRTUAL) return@mapNotNull null
            val ref = (ins as ReferenceInstruction).reference as? MethodReference ?: return@mapNotNull null
            ref.takeIf { it.returnType == models.post && it.parameterTypes.isEmpty() && it.definingClass != models.post }
        }.distinct().single()
        val item = FixtureDex.classes(build, setOf(getter.definingClass)).getValue(getter.definingClass)
        val enums = FixtureDex.classes(build, item.fields.map { it.type }.toSet()).values
            .filter { it.superclass == "Ljava/lang/Enum;" }
        val doneHolders = FixtureDex.classes(
            build,
            cache.getValue(FEED_CACHE).methods.flatMap { it.implementation?.instructions?.toList().orEmpty() }
                .filter { it.opcode == Opcode.SGET_OBJECT }
                .map { (it as ReferenceInstruction).reference as FieldReference }
                .filter { it.type == it.definingClass }.map { it.definingClass }.toSet() - cache.keys,
        ).values
        val context = PatchContexts.of(ExtensionDex.classes() + cache.values + models.classes.values + item + enums + doneHolders)
        return context to item.type
    }

    private fun status(context: app.morphe.patcher.patch.BytecodePatchContext): Int =
        (context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == "hideLiveChats" }
            .implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    @Test
    fun `each declared build wires itemUnitType and verifies LIVE_CHAT_IN_FEED_UNIT without Hide ads`() {
        for (build in Fixtures.declaredBuilds()) {
            val (context, itemType) = buildContext(build)
            assertEquals(build.name, 0, status(context))

            feedPageFilterPatch.execute(context)
            feedUnitTypePatch.execute(context)
            hideLiveChatsPatch.execute(context)

            assertEquals(build.name, 1, status(context))
            val unitTypeStub = context.mutableClassDefBy(feedAds).methods.single { it.name == "itemUnitType" }
            val reads = unitTypeStub.implementation!!.instructions.mapNotNull {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf { _ -> it.opcode == Opcode.IGET_OBJECT }
            }
            assertEquals(build.name, 1, reads.size)
            assertEquals(build.name, itemType, reads.single().definingClass)
            val enumClass = context.classDefBy(reads.single().type)
            val strings = enumClass.methods.single { it.name == "<clinit>" }.implementation!!.instructions
                .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.toSet()
            assertTrue(build.name, LIVE_CHAT_UNIT_TYPE in strings)
            assertTrue(build.name, LIVE_CHAT_WIRE_NAME in strings)
        }
    }

    @Test
    fun `an enum missing LIVE_CHAT_IN_FEED_UNIT is refused before enabling status`() {
        for (build in Fixtures.declaredBuilds()) {
            val (context, itemType) = buildContext(build)
            val unitField = context.feedUnitTypeField(itemType)
            val enumType = unitField.substringAfterLast(':')
            val clinit = context.mutableClassDefBy(enumType).methods.single { it.name == "<clinit>" }
            val at = clinit.implementation!!.instructions.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == LIVE_CHAT_UNIT_TYPE
            }
            assertTrue(build.name, at >= 0)
            val reg = (clinit.implementation!!.instructions[at] as OneRegisterInstruction).registerA
            clinit.replaceInstruction(at, "const-string v$reg, \"REMOVED_LIVE_CHAT\"")

            feedPageFilterPatch.execute(context)
            feedUnitTypePatch.execute(context)
            val error = assertThrows(build.name, PatchException::class.java) { hideLiveChatsPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains(LIVE_CHAT_UNIT_TYPE))
            assertEquals(build.name, 0, status(context))
        }
    }
}
