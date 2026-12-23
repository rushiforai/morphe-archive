/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.stickers

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.hostsOf
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.extension.parameterRegisterNumber
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.replaceInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import app.morphe.util.names.origRef
import app.morphe.util.names.loadsInt
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.tgMutableClassDefBy

/** The message bubble's content setter, Telegram's message model and the runtime. */
class StickerSizeFixtureTest {
    private val contentLabel = "Lorg/telegram/messenger/R\$string;->SponsoredMessageAdWhatIsThis:I"

    @Test fun `the extension gets a sticker's largest side right after the bubble works it out`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of((ExtensionDex.classes() + sizeHosts(build) + cacheHosts(build) + panelHosts(build) +
                recentHosts(build) + cacheLimitHosts(build)).distinctBy { it.type })
            val plan = context.resolveStickerSize()
            val old = ImmutableMethod.of(plan.method)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { stickerSizePatch.execute(context) })

            val before = old.controlBody()
            val after = plan.method.controlBody()
            val at = plan.multiply
            assertEquals("$name: two instructions", before.size + 2, after.size)
            assertEquals(Opcode.MUL_FLOAT_2ADDR, after[at].opcode)
            // Plus Messenger adds its own size setting to the 0.5 right before the multiply.
            val entry = if (after[at - 1].opcode == Opcode.ADD_FLOAT_2ADDR) at - 1 else at
            assertEquals(Opcode.CONST_HIGH16, after[entry - 1].opcode)
            assertEquals(SIZE_HOOK, after[at + 1].controlRef())
            assertEquals("$name: the message and the size", listOf(plan.message, plan.size), after[at + 1].namedRegisters())
            assertEquals(Opcode.MOVE_RESULT, after[at + 2].opcode)
            assertEquals(listOf(plan.size), after[at + 2].namedRegisters())
            assertEquals("$name: Telegram rounds what the extension answers", Opcode.FLOAT_TO_INT, after[at + 3].opcode)
            assertEquals(plan.size, after[at + 3].namedRegisters().last())
            for (i in before.indices) {
                val shift = if (i > at) 2 else 0
                assertEquals("$name: stock $i", listOf(before[i].opcode, before[i].namedRegisters(), before[i].origRef()),
                    listOf(after[i + shift].opcode, after[i + shift].namedRegisters(), after[i + shift].origRef()))
            }
            // The phone's share falls into the multiply and the tablet's jumps to it, so both reach the hook.
            val flow = ControlFlow.of(plan.method)
            assertEquals("$name: the phone and the tablet", 2, flow.normal.indices.count { entry in flow.normal[it] })
            if (entry != at) assertEquals("$name: and only the add reaches the multiply", listOf(entry), flow.normal.indices.filter { at in flow.normal[it] })
            assertEquals("$name: only the multiply reaches the hook", listOf(at), flow.normal.indices.filter { at + 1 in flow.normal[it] })

            val stub = context.tgMutableClassDefBy(STICKER_SIZE).methods.single { it.origName == "emoji" }.controlBody().map { it.controlRef() }
            assertTrue("$name: the stub asks about animated emoji", "$MESSAGE_OBJECT->isAnimatedEmoji()Z" in stub)
            assertTrue("$name: and about dice", "$MESSAGE_OBJECT->isDice()Z" in stub)
            assertEquals(1L, statusOf(context, "stickerSize"))
            assertEquals(1L, statusOf(context, "keepStickerCache"))
            assertEquals(1L, statusOf(context, "stickerPanelSize"))
            assertEquals(1L, statusOf(context, "recentStickers"))
            assertEquals(1L, statusOf(context, "cacheSizeLimit"))
        }
    }

    @Test fun `the sticker panel and its search ask the runtime for their columns, cell height and sticker size`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of((ExtensionDex.classes() + panelHosts(build)).distinctBy { it.type })
            val plan = context.resolveStickerPanel()
            assertNull("$name: ${plan.missing}", plan.missing)
            val methods = plan.edits.map { it.method }.distinct()
            val stockBodies = methods.associateWith { it.controlBody() }
            val stock = methods.associateWith { m -> m.controlBody().map(::operands) }
            val stockFlow = methods.associateWith { ControlFlow.of(it) }
            plan.rehearse()
            for (m in methods) assertEquals("$name: a rehearsal edits nothing", stock.getValue(m), m.controlBody().map(::operands))
            plan.apply()

            val columns = mutableListOf<String>()
            val cells = mutableListOf<String>()
            val cellTypes = mutableSetOf<String>()
            var heights = 0
            var caps = 0
            for (m in methods) {
                val after = m.controlBody()
                val hooks = after.indices.filter { after[it].controlRef() in PANEL_HOOKS }
                // Every hook but the cell's hands its answer back through a move-result right after it.
                val added = hooks.flatMap { if (after[it].controlRef() == PANEL_CELL) listOf(it) else listOf(it, it + 1) }.toSet()
                // Telegram's own instructions, payload alignment aside, line up one for one.
                val stockReal = stockBodies.getValue(m).indices.filter { stockBodies.getValue(m)[it].opcode != Opcode.NOP }
                val kept = after.indices.filter { it !in added && after[it].opcode != Opcode.NOP }
                assertEquals("$name: ${m.definingClass}->${m.name} keeps Telegram's code in order",
                    stockReal.map { kind(stockBodies.getValue(m)[it]) }, kept.map { kind(after[it]) })
                val moved = stockReal.zip(kept).toMap()
                for (at in hooks) {
                    val registers = after[at].namedRegisters()
                    when (after[at].controlRef()) {
                        PANEL_COLUMN -> {
                            columns += m.definingClass
                            assertDp(name, after, at, COLUMN_DP, registers.single())
                            val divide = after[at + 2]
                            assertTrue("$name: the width divides the panel", divide.opcode == Opcode.DIV_INT_2ADDR || divide.opcode == Opcode.DIV_INT)
                            assertEquals("$name: by the answer", registers.single(), divide.namedRegisters().last())
                            assertEquals("$name: into the column count", Opcode.IPUT, after[at + 3].opcode)
                        }
                        PANEL_CELL -> {
                            cells += m.definingClass
                            val init = (after[at - 1] as ReferenceInstruction).reference as MethodReference
                            assertEquals("$name: right after the cell is built", listOf("<init>", registers.single()),
                                listOf(init.name, after[at - 1].namedRegisters().first()))
                            cellTypes += init.definingClass
                        }
                        PANEL_HEIGHT -> {
                            heights++
                            assertEquals("$name: while the cell measures itself", "onMeasure", m.name)
                            assertEquals("$name: the cell and its height", m.localRegisterCount(), registers.first())
                            assertDp(name, after, at, HEIGHT_DP, registers.last())
                        }
                        PANEL_CAP -> {
                            caps++
                            assertEquals("$name: the cell and its cap", m.localRegisterCount(), registers.first())
                            assertDp(name, after, at, CAP_DP, registers.last())
                            assertEquals("$name: before the cell's measured size", listOf(MEASURED_HEIGHT_REF, listOf(registers.first())),
                                listOf(after[at + 2].controlRef(), after[at + 2].namedRegisters()))
                        }
                    }
                }
                // A hook runs only on the way from the instruction before it, and whatever jumped to
                // Telegram's instruction still lands on it, past the hook.
                val flow = ControlFlow.of(m)
                for (at in hooks) assertEquals("$name: ${m.name} $at", listOf(at - 1), flow.normal.indices.filter { at in flow.normal[it] })
                val before = stockFlow.getValue(m)
                for (p in before.normal.indices) for (s in before.normal[p]) {
                    val from = moved[p] ?: continue
                    val to = moved[s] ?: continue
                    val hooked = to - 1 in added
                    if (hooked && s == p + 1) {
                        assertEquals("$name: ${m.name} $p falls into the hook", listOf(from + 1), flow.normal[from])
                    } else {
                        assertTrue("$name: ${m.name} $p still goes to $s", to in flow.normal[from])
                    }
                }
            }
            assertEquals("$name: the grid counts its columns in two places, both in one class", 2, columns.size)
            assertEquals(name, 1, columns.toSet().size)
            assertEquals("$name: the grid and its search each hand over their cells", 2, cells.toSet().size)
            assertTrue("$name: the grid is one of them", columns.first() in cells)
            assertEquals("$name: both make the same cell class", 1, cellTypes.size)
            assertTrue("$name: its height, in every branch", heights >= 1)
            assertEquals("$name: and the one cap", 1, caps)
            // Every dp(82) the cell class measures with goes through the runtime.
            val measure = context.tgMutableClassDefBy(cellTypes.single()).methods.single { it.name == "onMeasure" }
            assertEquals(name, heights, measure.controlBody().count { it.isLiteral(HEIGHT_DP) })
        }
    }

    @Test fun `a sticker cell that no longer caps its sticker leaves only Sticker panel size out`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val others = sizeHosts(build) + cacheHosts(build) + recentHosts(build) + cacheLimitHosts(build)
            // The bubble that sizes chat stickers also sizes things with dp(72) on some builds, and its hook still goes in.
            val hosts = panelHosts(build).filter { cls -> others.none { it.type == cls.type } }
            val context = PatchContexts.of((ExtensionDex.classes() + others + hosts).distinctBy { it.type })
            // StickerEmojiCell's draw: dp(66), then the smaller of that and the cell's measured size.
            fun capAt(body: List<Instruction>) = body.indices.firstOrNull { body[it].isLiteral(CAP_DP) && body.getOrNull(it + 3)?.controlRef() == MEASURED_HEIGHT_REF }
            val cap = hosts.flatMap { cls -> context.tgMutableClassDefBy(cls.type).methods.filter { m -> capAt(m.controlBody()) != null } }
                .single { m -> m.controlBody().any { it.controlRef() == SET_IMAGE_COORDS_REF } }
            val at = capAt(cap.controlBody())!!
            cap.replaceInstruction(at, "const/high16 v${cap.controlBody()[at].namedRegisters().single()}, 0x42800000")
            val stock = hosts.associate { cls -> cls.type to context.tgMutableClassDefBy(cls.type).methods.map { m -> m.controlBody().map(::operands) } }

            assertEquals(name, listOf("Change sticker size: a sticker cell no longer caps its sticker in one place (0). " +
                "The patch goes on without Sticker panel size."), PatchLogCapture.warnings { stickerSizePatch.execute(context) })
            assertEquals(1L, statusOf(context, "stickerSize"))
            assertEquals(1L, statusOf(context, "keepStickerCache"))
            assertEquals(0L, statusOf(context, "stickerPanelSize"))
            assertEquals(1L, statusOf(context, "recentStickers"))
            assertEquals(1L, statusOf(context, "cacheSizeLimit"))
            for (cls in hosts) {
                assertEquals("$name: ${cls.type} stays as it was", stock.getValue(cls.type),
                    context.tgMutableClassDefBy(cls.type).methods.map { m -> m.controlBody().map(::operands) })
            }
        }
    }

    @Test fun `the cache cleanup asks the runtime whether each file is in use`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + cacheHosts(build))
            val plan = context.resolveStickerCache()
            assertNull("$name: ${plan.missing}", plan.missing)
            val methods = plan.sites.map { it.first }.distinct()
            val stock = methods.associateWith { m -> m.controlBody().map(::operands) }
            plan.rehearse()
            for (m in methods) assertEquals("$name: a rehearsal edits nothing", stock.getValue(m), m.controlBody().map(::operands))
            plan.apply()
            var walks = 0
            var passes = 0
            for (m in methods) {
                val before = stock.getValue(m)
                val after = m.controlBody().map(::operands)
                assertEquals(name, before.size, after.size)
                val changed = before.indices.filter { before[it] != after[it] }
                for (at in changed) {
                    assertEquals("$name: ${m.name} $at", listOf(Opcode.INVOKE_INTERFACE, SET_CONTAINS_REF), listOf(before[at][0], before[at][2]))
                    assertEquals("$name: ${m.name} $at", listOf(Opcode.INVOKE_STATIC, before[at][1], CACHE_KEPT), after[at])
                    assertEquals("$name: the answer lands where Telegram's did", Opcode.MOVE_RESULT, after[at + 1][0])
                }
                if (m.isWalk()) walks += changed.size else passes += changed.size
            }
            // AutoDeleteMediaTask: once as the size limit's walk lists a file, and twice in the daily
            // pass, before it lists a file and again before it deletes one.
            assertEquals("$name: the size limit's walk", 1, walks)
            assertEquals("$name: the daily pass", 2, passes)
            // Every one of them asks about the same set, the one the walk reads.
            val sets = methods.flatMap { m -> m.controlBody().filter { it.opcode == Opcode.SGET_OBJECT && it.origRef()?.endsWith(":Ljava/util/Set;") == true }
                .map { it.origRef() } }.toSet()
            val walkSet = methods.single { it.isWalk() }.controlBody().single { it.opcode == Opcode.SGET_OBJECT }.origRef()
            assertTrue("$name: $sets", walkSet in sets && methods.all { m -> m.controlBody().any { it.origRef() == walkSet } })
        }
    }

    @Test fun `a cleanup walk that no longer asks about files in use leaves only Keep downloaded stickers out`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val hosts = cacheHosts(build)
            val context = PatchContexts.of((ExtensionDex.classes() + sizeHosts(build) + hosts + panelHosts(build) + recentHosts(build) +
                cacheLimitHosts(build)).distinctBy { it.type })
            val walk =hosts.flatMap { cls -> context.tgMutableClassDefBy(cls.type).methods.filter { it.isWalk() } }.single()
            val ask = walk.controlBody().indexOfFirst { it.controlRef() == SET_CONTAINS_REF }
            val (set, path) = walk.controlBody()[ask].namedRegisters()
            walk.replaceInstruction(ask, "invoke-interface {v$set, v$path}, Ljava/util/Collection;->contains(Ljava/lang/Object;)Z")
            val stock = hosts.associate { cls -> cls.type to context.tgMutableClassDefBy(cls.type).methods.map { m -> m.withoutCacheLimit() } }

            assertEquals(name, listOf("Change sticker size: the cache cleanup's walk no longer asks once whether a file is in use (0). " +
                "The patch goes on without Keep downloaded stickers."), PatchLogCapture.warnings { stickerSizePatch.execute(context) })
            assertEquals(1L, statusOf(context, "stickerSize"))
            assertEquals(0L, statusOf(context, "keepStickerCache"))
            assertEquals(1L, statusOf(context, "stickerPanelSize"))
            assertEquals(1L, statusOf(context, "recentStickers"))
            assertEquals(1L, statusOf(context, "cacheSizeLimit"))
            // The cleanup still takes Cache size limit's hooks, which ride along in the same method.
            for (cls in hosts) {
                assertEquals("$name: ${cls.type} stays as it was", stock.getValue(cls.type),
                    context.tgMutableClassDefBy(cls.type).methods.map { m -> m.withoutCacheLimit() })
            }
        }
    }

    @Test fun `the Recently Used list asks the runtime how many stickers to show and to keep`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of((ExtensionDex.classes() + recentHosts(build)).distinctBy { it.type })
            val plan = context.resolveRecentStickers()
            assertNull("$name: ${plan.missing}", plan.missing)
            val methods = plan.edits.map { it.method }.distinct()
            assertEquals("$name: the getter, a sent sticker and a loaded list's save", 3, methods.size)
            val stockBodies = methods.associateWith { it.controlBody() }
            val stock = methods.associateWith { m -> m.controlBody().map(::operands) }
            val stockFlow = methods.associateWith { ControlFlow.of(it) }
            plan.rehearse()
            for (m in methods) assertEquals("$name: a rehearsal edits nothing", stock.getValue(m), m.controlBody().map(::operands))
            plan.apply()

            var kinds = 0
            var shown = 0
            val keptIn = mutableListOf<String>()
            for (m in methods) {
                val after = m.controlBody()
                val hooks = after.indices.filter { after[it].controlRef() in RECENT_HOOKS }
                val added = hooks.flatMap { if (after[it].controlRef() == RECENT_KIND) listOf(it) else listOf(it, it + 1) }.toSet()
                val stockReal = stockBodies.getValue(m).indices.filter { stockBodies.getValue(m)[it].opcode != Opcode.NOP }
                val kept = after.indices.filter { it !in added && after[it].opcode != Opcode.NOP }
                assertEquals("$name: ${m.definingClass}->${m.name} keeps Telegram's code in order",
                    stockReal.map { kind(stockBodies.getValue(m)[it]) }, kept.map { kind(after[it]) })
                val moved = stockReal.zip(kept).toMap()
                for (at in hooks) {
                    val registers = after[at].namedRegisters()
                    when (after[at].controlRef()) {
                        RECENT_KIND -> {
                            kinds++
                            assertEquals("$name: the getter hands over the list's type on the way in", 0, at)
                            assertEquals(name, listOf(m.parameterRegisterNumber(0)), registers)
                            assertEquals(name, "getRecentStickers", m.origName)
                        }
                        RECENT_SHOWN -> {
                            shown++
                            val load = after[at - 1]
                            assertEquals("$name: right after Telegram's 20", listOf(Opcode.CONST_16, 20, registers),
                                listOf(load.opcode, (load as NarrowLiteralInstruction).narrowLiteral, load.namedRegisters()))
                            assertEquals(name, listOf(Opcode.MOVE_RESULT, registers), listOf(after[at + 1].opcode, after[at + 1].namedRegisters()))
                            assertEquals("$name: before Math.min takes it", RECENT_MIN, after[at + 2].controlRef())
                            assertTrue(name, registers.single() in after[at + 2].namedRegisters())
                        }
                        RECENT_KEPT -> {
                            keptIn += m.name
                            val read = after[at - 1]
                            assertEquals("$name: right after the limit is read", listOf(Opcode.IGET, RECENT_LIMIT), listOf(read.opcode, read.controlRef()))
                            val (type, limit) = registers
                            assertEquals("$name: the limit goes in and comes back", read.namedRegisters()[0], limit)
                            assertEquals(name, listOf(Opcode.MOVE_RESULT, listOf(limit)), listOf(after[at + 1].opcode, after[at + 1].namedRegisters()))
                            // The type: a sent sticker's copy of its parameter, or the save's own field.
                            val source = after.subList(0, at).last { it.opcode.setsRegister() && it.namedRegisters().firstOrNull() == type }
                            if (m.name == "run") {
                                assertEquals("$name: the save's own type field", m.definingClass, source.controlField()?.definingClass)
                            } else {
                                assertEquals("$name: the sent sticker's type", listOf(type, m.parameterRegisterNumber(0)), source.namedRegisters())
                            }
                        }
                    }
                }
                // A hook runs only on the way from the instruction before it, and whatever jumped to
                // Telegram's instruction still lands on it, past the hook. Plus Messenger's unlimited
                // recent stickers jump to Math.min with their own count and keep it.
                val flow = ControlFlow.of(m)
                for (at in hooks) {
                    assertEquals("$name: ${m.name} $at", if (at == 0) emptyList() else listOf(at - 1), flow.normal.indices.filter { at in flow.normal[it] })
                }
                val before = stockFlow.getValue(m)
                for (p in before.normal.indices) for (s in before.normal[p]) {
                    val from = moved[p] ?: continue
                    val to = moved[s] ?: continue
                    val hooked = to - 1 in added
                    if (hooked && s == p + 1) {
                        assertEquals("$name: ${m.name} $p falls into the hook", listOf(from + 1), flow.normal[from])
                    } else {
                        assertTrue("$name: ${m.name} $p still goes to $s", to in flow.normal[from])
                    }
                }
            }
            assertEquals(name, 1, kinds)
            assertEquals(name, 1, shown)
            assertEquals("$name: a sent sticker and a loaded list's save", 2, keptIn.size)
            assertEquals(name, 1, keptIn.count { it == "run" })
        }
    }

    @Test fun `a Recently Used list no longer cut at 20 leaves only Recent stickers to keep out`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val others = sizeHosts(build) + cacheHosts(build) + panelHosts(build) + cacheLimitHosts(build)
            val hosts = recentHosts(build).filter { cls -> others.none { it.type == cls.type } }
            val context = PatchContexts.of((ExtensionDex.classes() + others + hosts).distinctBy { it.type })
            val getter = context.tgMutableClassDefBy(RECENT_MEDIA_DATA).methods.single { it.origName == "getRecentStickers" }
            val body = getter.controlBody()
            val cut = body.indices.single { body[it].opcode == Opcode.CONST_16 && (body[it] as NarrowLiteralInstruction).narrowLiteral == 20 }
            getter.replaceInstruction(cut, "const/16 v${body[cut].namedRegisters().single()}, 30")
            val stock = hosts.associate { cls -> cls.type to context.tgMutableClassDefBy(cls.type).methods.map { m -> m.controlBody().map(::operands) } }

            assertEquals(name, listOf("Change sticker size: the recent stickers' list is no longer cut at 20 in one place (0). " +
                "The patch goes on without Recent stickers to keep."), PatchLogCapture.warnings { stickerSizePatch.execute(context) })
            assertEquals(1L, statusOf(context, "stickerSize"))
            assertEquals(1L, statusOf(context, "keepStickerCache"))
            assertEquals(1L, statusOf(context, "stickerPanelSize"))
            assertEquals(0L, statusOf(context, "recentStickers"))
            assertEquals(1L, statusOf(context, "cacheSizeLimit"))
            for (cls in hosts) {
                assertEquals("$name: ${cls.type} stays as it was", stock.getValue(cls.type),
                    context.tgMutableClassDefBy(cls.type).methods.map { m -> m.controlBody().map(::operands) })
            }
        }
    }

    @Test fun `the cache cleanup, Storage Usage's cache slider and the slider's save ask the runtime for the cache size limit`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of((ExtensionDex.classes() + cacheLimitHosts(build)).distinctBy { it.type })
            val plan = context.resolveCacheLimit()
            assertNull("$name: ${plan.missing}", plan.missing)
            val methods = plan.edits.map { it.method }.distinct()
            assertEquals("$name: the cleanup, the slider and its callback", 3, methods.size)
            val stockBodies = methods.associateWith { it.controlBody() }
            val stock = methods.associateWith { m -> m.controlBody().map(::operands) }
            val stockFlow = methods.associateWith { ControlFlow.of(it) }
            plan.rehearse()
            for (m in methods) assertEquals("$name: a rehearsal edits nothing", stock.getValue(m), m.controlBody().map(::operands))
            plan.apply()

            val seen = mutableListOf<String>()
            for (m in methods) {
                val after = m.controlBody()
                val added = cacheLimitAdded(after)
                val stockReal = stockBodies.getValue(m).indices.filter { stockBodies.getValue(m)[it].opcode != Opcode.NOP }
                val kept = after.indices.filter { it !in added && after[it].opcode != Opcode.NOP }
                assertEquals("$name: ${m.definingClass}->${m.name} keeps Telegram's code in order",
                    stockReal.map { kind(stockBodies.getValue(m)[it]) }, kept.map { kind(after[it]) })
                val moved = stockReal.zip(kept).toMap()
                val hooks = after.indices.filter { after[it].controlRef() in CACHE_LIMIT_HOOKS }
                for (at in hooks) {
                    val registers = after[at].namedRegisters()
                    seen += after[at].controlRef()!!
                    when (after[at].controlRef()) {
                        CACHE_CODE -> {
                            // Right after Telegram reads its code, before it tests the code for no limit.
                            assertEquals("$name: after the read", PREFS_GET_INT, after[at - 2].controlRef())
                            assertEquals(name, CACHE_KEY, after.subList(at - 5, at - 2).single { it.controlString() != null }.controlString())
                            assertEquals(name, listOf(Opcode.MOVE_RESULT, registers), listOf(after[at - 1].opcode, after[at - 1].namedRegisters()))
                            assertEquals(name, listOf(Opcode.MOVE_RESULT, registers), listOf(after[at + 1].opcode, after[at + 1].namedRegisters()))
                            assertTrue("$name: the test of the code reads the answer", registers.single() in after[at + 2].namedRegisters())
                        }
                        CACHE_BYTES -> {
                            val load = after[at - 1]
                            assertEquals("$name: right after Telegram's 300 MB", STOCK_300_MB, (load as WideLiteralInstruction).wideLiteral)
                            val bytes = load.namedRegisters().single()
                            assertEquals(name, listOf(bytes, bytes + 1), registers)
                            assertEquals(name, listOf(Opcode.MOVE_RESULT_WIDE, listOf(bytes)), listOf(after[at + 1].opcode, after[at + 1].namedRegisters()))
                        }
                        CACHE_LABELS -> {
                            val options = after[at + 4]
                            assertEquals("$name: right before the slider gets its sizes", SLIDER_OPTIONS,
                                ((options as ReferenceInstruction).reference as MethodReference).parameterTypes.map(CharSequence::toString))
                            val (_, index, _, labels) = options.namedRegisters()
                            val list = registers[0]
                            assertEquals(name, listOf(list, labels), registers)
                            assertEquals(name, listOf(Opcode.MOVE_RESULT_OBJECT, listOf(labels)), listOf(after[at + 1].opcode, after[at + 1].namedRegisters()))
                            assertEquals(name, listOf(CACHE_INDEX, listOf(list, index)), listOf(after[at + 2].controlRef(), after[at + 2].namedRegisters()))
                            assertEquals(name, listOf(Opcode.MOVE_RESULT, listOf(index)), listOf(after[at + 3].opcode, after[at + 3].namedRegisters()))
                            // The list is the one Telegram looked its code up in and handed the callback.
                            val lookup = after.subList(0, at).last { it.controlRef() == LIST_INDEX_OF }
                            assertEquals(name, list, lookup.namedRegisters()[0])
                            assertTrue(name, after.subList(0, at).any { call ->
                                ((call as? ReferenceInstruction)?.reference as? MethodReference)?.name == "<init>" && call.namedRegisters().getOrNull(1) == list
                            })
                        }
                        CACHE_INDEX -> assertEquals(name, CACHE_LABELS, after[at - 2].controlRef())
                        CACHE_PICKED -> {
                            assertEquals("$name: first thing in the callback", 1, at)
                            val read = after[0]
                            val self = m.localRegisterCount()
                            assertEquals(name, listOf(Opcode.IGET_OBJECT, m.definingClass), listOf(read.opcode, read.controlField()?.definingClass))
                            assertEquals("$name: the list from the callback's own field", listOf(0, self), read.namedRegisters())
                            assertEquals("$name: and the stop picked", listOf(0, self + 1), registers)
                            assertEquals(name, listOf(Opcode.MOVE_RESULT, listOf(0)), listOf(after[2].opcode, after[2].namedRegisters()))
                            assertEquals(name, listOf(Opcode.IF_EQZ, listOf(0)), listOf(after[3].opcode, after[3].namedRegisters()))
                            assertEquals(name, Opcode.RETURN_VOID, after[4].opcode)
                            assertEquals("$name: no skips Telegram's own save", listOf(4, 5), ControlFlow.of(m).normal[3].sorted())
                            assertTrue("$name: which saves under cache_limit", after.any { it.controlString() == CACHE_KEY })
                        }
                    }
                }
                // A hook runs on every way Telegram reached the instruction it's put in front of: the
                // cleanup's two only on the way from the instruction before, the slider's from its jump too.
                val flow = ControlFlow.of(m)
                val before = stockFlow.getValue(m)
                for (p in before.normal.indices) for (s in before.normal[p]) {
                    val from = moved[p] ?: continue
                    val to = moved[s] ?: continue
                    var start = to
                    while (start - 1 in added) start--
                    if (start == to) {
                        assertTrue("$name: ${m.name} $p still goes to $s", to in flow.normal[from])
                    } else {
                        assertTrue("$name: ${m.name} $p goes through the hook before $s", start in flow.normal[from] && to !in flow.normal[from])
                    }
                }
            }
            assertEquals(name, listOf(CACHE_BYTES, CACHE_CODE, CACHE_INDEX, CACHE_LABELS, CACHE_PICKED), seen.sorted())
        }
    }

    @Test fun `a cache cleanup that no longer loads 300 MB leaves only Cache size limit out`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val limitHosts = cacheLimitHosts(build)
            val context = PatchContexts.of((ExtensionDex.classes() + sizeHosts(build) + cacheHosts(build) + panelHosts(build) +
                recentHosts(build) + limitHosts).distinctBy { it.type })
            fun Instruction.is300Mb() = opcode == Opcode.CONST_WIDE_32 && (this as WideLiteralInstruction).wideLiteral == STOCK_300_MB
            val users = limitHosts.flatMap { cls -> context.tgMutableClassDefBy(cls.type).methods.filter { m -> m.controlBody().any { it.controlString() == CACHE_KEY } } }
            val cleanup = users.single { m -> m.controlBody().any { it.is300Mb() } }
            val small = cleanup.controlBody().indexOfFirst { it.is300Mb() }
            cleanup.replaceInstruction(small, "const-wide/32 v${cleanup.controlBody()[small].namedRegisters().single()}, 0x12c00001")
            val untouched = users.filter { it !== cleanup }
            val stock = untouched.associateWith { m -> m.controlBody().map(::operands) }

            assertEquals(name, listOf("Change sticker size: Telegram's cache cleanup no longer holds the cache to 300 MB in one place (0). " +
                "The patch goes on without Cache size limit."), PatchLogCapture.warnings { stickerSizePatch.execute(context) })
            assertEquals(1L, statusOf(context, "stickerSize"))
            assertEquals(1L, statusOf(context, "keepStickerCache"))
            assertEquals(1L, statusOf(context, "stickerPanelSize"))
            assertEquals(1L, statusOf(context, "recentStickers"))
            assertEquals(0L, statusOf(context, "cacheSizeLimit"))
            assertEquals("$name: the slider and its callback", 2, untouched.size)
            for (m in untouched) {
                assertEquals("$name: ${m.definingClass}->${m.name} stays as it was", stock.getValue(m), m.controlBody().map(::operands))
            }
            assertTrue("$name: the cleanup takes none of its hooks", cleanup.controlBody().none { it.origRef()?.startsWith(CACHE_LIMIT) == true })
        }
    }

    /** The indices of [body] that Cache size limit's hooks put there: each call with the results it hands back, and the callback's start. */
    private fun cacheLimitAdded(body: List<Instruction>): Set<Int> = body.indices.filter { body[it].controlRef() in CACHE_LIMIT_HOOKS }.flatMap { at ->
        if (body[at].controlRef() == CACHE_PICKED) listOf(at - 1, at, at + 1, at + 2, at + 3) else listOf(at, at + 1)
    }.toSet()

    /** [operands] of this method's body without what Cache size limit added, the same before and after its hooks go in. */
    private fun Method.withoutCacheLimit(): List<List<Any?>> {
        val body = controlBody()
        val added = cacheLimitAdded(body)
        return body.indices.filter { it !in added }.map { operands(body[it]) }
    }

    /** The cache cleanup, Storage Usage and the slider's callback: every class with a method that names "cache_limit". */
    private fun cacheLimitHosts(build: File): List<ClassDef> = cacheLimitSlices.hostsOf(build) {
        FixtureDex.classesWhere(build, { true }) { m -> m.controlBody().any { it.controlString() == CACHE_KEY } }.map(ImmutableClassDef::of)
    }

    private fun sizeHosts(build: File) = FixtureDex.classesWhere(build, { true }) { m ->
        m.origDefiningClass == MESSAGE_OBJECT ||
            // 13.2 loads the label's id as a number, without the R field.
            m.controlBody().any { it.loadsInt() && it.controlRef() == contentLabel }
    }.map(ImmutableClassDef::of)

    /** AutoDeleteMediaTask's classes: the daily pass reads each Keep media time, and the walk passes over .nomedia. */
    private fun cacheHosts(build: File) = FixtureDex.classesWhere(build, { true }) { m ->
        m.controlBody().any { it.controlString() == "keep_media_type_" || it.controlString() == ".nomedia" }
    }.map(ImmutableClassDef::of)

    /**
     * The sticker panel and what looks like it: every class sizing something with dp(72), dp(82) or
     * dp(66) (the panel's grid, the masks sheet's and another sheet's, the panel's cells and the
     * sticker cell they extend), the grid's own "trend2", and then every class that builds one of
     * that sticker cell's subclasses (the panel's search and the masks sheet's adapters too).
     */
    private fun panelHosts(build: File): List<ClassDef> = panelSlices.hostsOf(build) {
        val sized = FixtureDex.classesWhere(build, { true }) { m ->
            val body = m.controlBody()
            body.any { it.controlString() == "trend2" } || body.indices.any { i ->
                PANEL_LITERALS.any { body[i].isLiteral(it) } && body.getOrNull(i + 1)?.controlRef() == DP_REF
            }
        }
        val capping = sized.filter { cls -> cls.methods.any { m -> m.controlBody().any { it.controlRef() == SET_IMAGE_COORDS_REF } } }.map { it.type }.toSet()
        val cells = sized.filter { it.superclass in capping }.map { it.type }.toSet()
        val building = FixtureDex.classesWhere(build, { true }) { m ->
            m.controlBody().any { it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type in cells }
        }
        (sized + building).distinctBy { it.type }
    }

    /**
     * MediaDataController and every class its processLoadedRecentDocuments (by its parameters, which
     * R8 leaves alone) makes, the Runnable that saves a loaded list among them.
     */
    private fun recentHosts(build: File): List<ClassDef> = recentSlices.hostsOf(build) {
        val controller = FixtureDex.classes(build, setOf(RECENT_MEDIA_DATA)).values.toList()
        val made = controller.flatMap { cls -> cls.methods }.filter { m ->
            m.parameterTypes.map(CharSequence::toString) == listOf("I", "Ljava/util/ArrayList;", "Z", "I", "Z") && m.returnType == "V"
        }.flatMap { m ->
            m.controlBody().filter { it.opcode == Opcode.NEW_INSTANCE }.map { ((it as ReferenceInstruction).reference as TypeReference).type }
        }.toSet()
        val runnables = FixtureDex.classesWhere(build, { true }) { m -> m.definingClass in made }
        (controller + runnables).distinctBy { it.type }
    }

    /** [operands], with a goto an insert pushed out of reach and widened read as the goto it was. */
    private fun kind(instruction: Instruction): List<Any?> = operands(instruction).let { shape ->
        if (instruction.opcode == Opcode.GOTO_16 || instruction.opcode == Opcode.GOTO_32) listOf(Opcode.GOTO) + shape.drop(1) else shape
    }

    private fun Instruction.isLiteral(value: Int) = opcode == Opcode.CONST_HIGH16 && (this as NarrowLiteralInstruction).narrowLiteral == value

    /** const/high16 [literal], dp, its move-result, then the hook on that register, which hands its answer back to it. */
    private fun assertDp(name: String, after: List<Instruction>, at: Int, literal: Int, register: Int) {
        assertTrue("$name: dp(${java.lang.Float.intBitsToFloat(literal)}) before the hook at $at", after[at - 3].isLiteral(literal))
        assertEquals(name, DP_REF, after[at - 2].controlRef())
        assertEquals(name, listOf(Opcode.MOVE_RESULT, listOf(register)), listOf(after[at - 1].opcode, after[at - 1].namedRegisters()))
        assertEquals(name, listOf(Opcode.MOVE_RESULT, listOf(register)), listOf(after[at + 1].opcode, after[at + 1].namedRegisters()))
    }

    private fun statusOf(context: BytecodePatchContext, flag: String) =
        (context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody().first() as WideLiteralInstruction).wideLiteral

    private fun operands(instruction: Instruction): List<Any?> = listOf(instruction.opcode, instruction.namedRegisters(), instruction.origRef())

    /** fillFilesRecursive(File, ArrayList). */
    private fun Method.isWalk() = AccessFlags.STATIC.isSet(accessFlags) &&
        parameterTypes.map(CharSequence::toString) == listOf("Ljava/io/File;", "Ljava/util/ArrayList;") &&
        controlBody().any { it.controlString() == ".nomedia" }

    private companion object {
        const val SET_CONTAINS_REF = "Ljava/util/Set;->contains(Ljava/lang/Object;)Z"
        const val DP_REF = "Lorg/telegram/messenger/AndroidUtilities;->dp(F)I"
        const val SET_IMAGE_COORDS_REF = "Lorg/telegram/messenger/ImageReceiver;->setImageCoords(FFFF)V"
        const val MEASURED_HEIGHT_REF = "Landroid/view/View;->getMeasuredHeight()I"
        val PANEL_LITERALS = listOf(COLUMN_DP, HEIGHT_DP, CAP_DP)
        val PANEL_HOOKS = setOf(PANEL_COLUMN, PANEL_CELL, PANEL_HEIGHT, PANEL_CAP)
        val panelSlices = KeptClasses<File, ClassDef>()
        val recentSlices = KeptClasses<File, ClassDef>()
        val cacheLimitSlices = KeptClasses<File, ClassDef>()
        val RECENT_HOOKS = setOf(RECENT_KIND, RECENT_SHOWN, RECENT_KEPT)
        val CACHE_LIMIT_HOOKS = setOf(CACHE_CODE, CACHE_BYTES, CACHE_LABELS, CACHE_INDEX, CACHE_PICKED)
    }
}
