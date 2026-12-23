/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.crop

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import app.morphe.util.names.origName
import app.morphe.util.names.origRef
import app.morphe.util.names.tgMutableClassDefBy

/** PhotoViewer's applyCurrentEditMode, the crop view's Done button and the photo editor's send. */
class CropGuardFixtureTest {
    @Test fun `a crop that can't finish stops before Done or Send goes on`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val viewer = FixtureDex.classes(build, setOf(CROP_VIEWER)).values
            val callers = FixtureDex.classesWhere(build, { true }) { m -> m.readsCropAreaAndCallsViewer() }
            val hosts = (viewer + callers).distinctBy { it.type }.map(ImmutableClassDef::of)
            val context = PatchContexts.of(ExtensionDex.classes() + hosts)
            val sites = context.resolveCropGuard()
            val apply = ImmutableMethod.of(sites.apply)
            val done = ImmutableMethod.of(sites.done)
            val send = ImmutableMethod.of(sites.send)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { cropGuardPatch.execute(context) })

            val after = sites.apply.controlBody()
            val self = sites.self
            assertEquals("$name: begin first", CROP_GUARD_BEGIN, after[0].controlRef())
            assertEquals("$name: one begin", 1, after.count { it.controlRef() == CROP_GUARD_BEGIN })

            // The photo check, in front of the crop branch's first read and taking its jumps.
            val entry = after.indices.single { after[it].controlRef() == CROP_GUARD_MISSING && after[it - 2].controlRef() == GET_BITMAP } - 6
            assertEquals("$name: photo check", ENTRY_SHAPE, after.subList(entry, entry + ENTRY_SHAPE.size).map { it.opcode })
            val photoScratch = after[entry + 1].namedRegisters().first()
            assertNotEquals("$name: photo check keeps this", self, photoScratch)
            assertEquals("$name: photo check registers",
                listOf(listOf(photoScratch, self), listOf(photoScratch), listOf(photoScratch, self)) + List(5) { listOf(photoScratch) },
                after.subList(entry + 1, entry + 9).map { it.namedRegisters() })
            assertEquals("$name: says it's a crop, videos too", CROP_GUARD_CROPPING, after[entry].controlRef())
            assertEquals("$name: only there", 1, after.count { it.controlRef() == CROP_GUARD_CROPPING })
            assertEquals("$name: skips videos", sites.video, after[entry + 1].controlRef())
            assertEquals("$name: reads the shown photo", sites.photo, after[entry + 3].controlRef())
            assertEquals(GET_BITMAP, after[entry + 4].controlRef())
            assertEquals("$name: stock read after the check", apply.controlBody()[sites.entry].origRef(), after[entry + 11].origRef())

            // A live photo's still is read from the filter's copy, else its own path; each read is checked as it lands.
            val reads = after.indices.filter { after[it].controlRef() == CROP_GUARD_STILL_UNREAD }.map { it - 3 }
            assertEquals("$name: both still reads checked", 2, reads.size)
            // An unread still takes the crop back off the viewer's edit state too, which Telegram reads off the viewer after the reads.
            assertEquals("$name: the viewer's edit state", true, apply.controlBody().any {
                it.opcode == Opcode.IGET_OBJECT && it.controlRef() == sites.viewField && it.namedRegisters() == listOf(sites.viewState, self)
            })
            assertEquals(sites.viewCrop.substringBefore("->"), sites.viewField.substringAfterLast(":"))
            val pathFrom = reads.map { read ->
                assertEquals("$name: still read $read", READ_SHAPE, after.subList(read, read + READ_SHAPE.size).map { it.opcode })
                assertEquals(listOf(LOAD_BITMAP, null), after.subList(read - 2, read).map { it.controlRef() })
                assertEquals(Opcode.MOVE_RESULT_OBJECT, after[read - 1].opcode)
                val still = after[read - 1].namedRegisters().single()
                val scratch = after[read + 1].namedRegisters().single()
                val view = after[read + 6].namedRegisters().first()
                assertEquals("$name: still read $read registers",
                    listOf(listOf(sites.photoState), listOf(scratch), listOf(scratch), listOf(still), listOf(scratch), listOf(scratch), listOf(view, self)),
                    after.subList(read, read + 7).map { it.namedRegisters() })
                assertEquals(listOf(IS_LIVE_PHOTO, CROP_GUARD_STILL_UNREAD, sites.viewField), listOf(read, read + 3, read + 6).map { after[it].controlRef() })
                assertEquals("$name: still, photo and this kept", true,
                    scratch != view && listOf(scratch, view).none { it == still || it == sites.photoState || it == self })
                assertTakesBack("$name: still read $read", sites, after, read + 7, scratch, sites.photoState, view)
                assertEquals(Opcode.GOTO, kind(after[read + READ_SHAPE.size]))
                // Where the read's path came from.
                val path = after[read - 2].namedRegisters().first()
                val written = (0 until read - 2).last { after[it].opcode.setsRegister() && after[it].namedRegisters().first() == path }
                if (after[written].opcode == Opcode.IGET_OBJECT) after[written].controlRef() to after[written].namedRegisters()[1]
                else after[written - 1].controlRef() to after[written - 1].namedRegisters().single()
            }
            assertEquals("$name: the filter's copy first", "$EDIT_STATE->filterPath:Ljava/lang/String;" to sites.photoState, pathFrom[0])
            assertEquals("$name: then the photo's own path", sites.photoState, pathFrom[1].second)
            assertEquals(true, pathFrom[1].first!!.let { it.startsWith("$EDIT_STATE->") && it.endsWith("()Ljava/lang/String;") })
            assertEquals("$name: Telegram reads the photo's own path for a live photo", 1, (reads[0] + READ_SHAPE.size until reads[1]).count {
                after[it].controlRef() == IS_LIVE_PHOTO && after[it].namedRegisters() == listOf(sites.photoState)
            })

            // The earlier edited copy is set aside in front of the first look at it, for a photo or a live photo's still.
            val aside = after.indices.single { after[it].controlRef() == CROP_GUARD_SET_ASIDE } - 5
            assertEquals("$name: set aside", ASIDE_SHAPE, after.subList(aside, aside + ASIDE_SHAPE.size).map { it.opcode })
            val asideScratch = after[aside].namedRegisters().first()
            assertEquals("$name: set aside registers",
                listOf(listOf(asideScratch, self), listOf(asideScratch), listOf(sites.photoState), listOf(asideScratch), listOf(asideScratch),
                    listOf(sites.photoState, sites.shown, sites.turn)),
                after.subList(aside, aside + 6).map { it.namedRegisters() })
            assertEquals("$name: nothing it hands over is its scratch", false,
                asideScratch in listOf(self, sites.photoState, sites.shown, sites.turn))
            assertEquals(listOf(sites.video, IS_LIVE_PHOTO), listOf(aside, aside + 2).map { after[it].controlRef() })
            val copy = apply.controlBody()
            assertEquals("$name: then Telegram looks for a copy to delete", THUMB_PATH, copy[sites.deletes].controlRef())
            assertEquals("$name: no file is deleted between the photo's read and that", false,
                (copy.indexOfFirst { it.controlRef() == GET_BITMAP } until sites.deletes).any { copy[it].controlRef() == FILE_DELETE })
            assertEquals("$name: both the copy and its thumbnail are deleted after it", listOf(THUMB_PATH, IMAGE_PATH),
                (sites.deletes until sites.bake).filter { copy[it].controlRef() == FILE_DELETE }.take(2).map { at ->
                    copy[(0 until at).last { copy[it].opcode == Opcode.IGET_OBJECT && copy[it].controlRef()!!.startsWith("$EDIT_STATE->") }].controlRef()
                })
            assertEquals("$name: the photo and its turn are the crop's own", listOf(sites.shown, sites.turn),
                copy[sites.bake].namedRegisters().let { listOf(it[0], it[2]) })

            // The copy check, between the copy's move-result and the paint path read.
            val bake = after.single { it.controlRef() == CROP_GUARD_NOT_MADE }.let(after::indexOf) - 5
            assertEquals("$name: copy check", BAKE_SHAPE, after.subList(bake, bake + BAKE_SHAPE.size).map { it.opcode })
            val bakeScratch = after[bake].namedRegisters().first()
            assertEquals(Opcode.MOVE_RESULT_OBJECT, after[bake - 1].opcode)
            assertEquals("$name: copy check reads the copy", listOf(sites.cropped), after[bake - 1].namedRegisters())
            assertNotEquals("$name: copy kept", sites.cropped, bakeScratch)
            assertNotEquals("$name: this kept", self, bakeScratch)
            assertEquals("$name: copy check registers",
                listOf(listOf(bakeScratch, self), listOf(bakeScratch), listOf(sites.photoState), listOf(bakeScratch), listOf(bakeScratch),
                    listOf(sites.cropped), listOf(bakeScratch), listOf(bakeScratch)),
                after.subList(bake, bake + 8).map { it.namedRegisters() })
            assertEquals("$name: skips videos", sites.video, after[bake].controlRef())
            assertEquals("$name: but not live photos", IS_LIVE_PHOTO, after[bake + 2].controlRef())
            assertEquals(PAINT_PATH, after[bake + BAKE_SHAPE.size].controlRef())

            // A failed copy takes the crop off the photo's edit state and the viewer's, the two the stock code just set.
            val stockBody = apply.controlBody()
            assertEquals("$name: the copy's call", stockBody[sites.bake].origRef(), after[bake - 2].origRef())
            val cropArgument = after[bake - 2].namedRegisters()[1]
            val cropRead = stockBody.indices.last { it < sites.bake && stockBody[it].namedRegisters().firstOrNull() == cropArgument &&
                stockBody[it].opcode == Opcode.IGET_OBJECT }
            assertEquals("$name: crop read off the photo", listOf(CROP_STATE_WRITE, listOf(cropArgument, sites.photoState)),
                listOf(stockBody[cropRead].controlRef(), stockBody[cropRead].namedRegisters()))
            assertEquals("$name: crop handed to the viewer", 1, (cropRead + 1 until sites.bake).count {
                stockBody[it].opcode == Opcode.IPUT_OBJECT && stockBody[it].controlRef() == sites.viewCrop &&
                    stockBody[it].namedRegisters() == listOf(cropArgument, sites.viewState)
            })
            // The cropped drawing and stickers go to the viewer the same way, straight off the photo's state.
            for ((field, view) in listOf(CROPPED_PAINT_PATH to sites.viewPaint, CROPPED_ENTITIES to sites.viewEntities)) {
                assertEquals("$name: $field handed to the viewer", 1, (cropRead + 1 until sites.bake).count {
                    stockBody[it].opcode == Opcode.IPUT_OBJECT && stockBody[it].controlRef() == view &&
                        stockBody[it - 1].controlRef() == field && stockBody[it - 1].namedRegisters()[1] == sites.photoState &&
                        stockBody[it].namedRegisters() == listOf(stockBody[it - 1].namedRegisters()[0], sites.viewState)
                })
            }
            assertNotEquals("$name: viewer kept", sites.viewState, bakeScratch)
            assertNotEquals("$name: photo state kept", sites.photoState, bakeScratch)
            // The failed pass's cropped drawing file goes before the photo stops pointing at it.
            assertTakesBack("$name: copy check", sites, after, bake + 8, bakeScratch, sites.photoState, sites.viewState)
            assertEarlierCrop(name, sites, FixtureDex.classesWhere(build, { true }) { m ->
                m.controlBody().any { it.controlRef()?.endsWith(SET_VIEW_TRANSFORM) == true }
            })

            val flow = ControlFlow.of(sites.apply).normal
            for (branch in listOf(entry + 2, entry + 8)) assertEquals("$name: photo check $branch", setOf(branch + 1, entry + 10), flow[branch].toSet())
            assertEquals("$name: a photo's copy is set aside", setOf(aside + 2, aside + 5), flow[aside + 1].toSet())
            assertEquals("$name: a video's isn't", setOf(aside + 5, aside + 6), flow[aside + 4].toSet())
            val baked = bake + BAKE_SHAPE.size - 1
            assertEquals("$name: a still photo goes to the copy check", setOf(bake + 2, bake + 5), flow[bake + 1].toSet())
            for (branch in listOf(bake + 4, bake + 7)) assertEquals("$name: copy check $branch", setOf(branch + 1, baked), flow[branch].toSet())
            assertEquals("$name: a failed copy returns", emptySet<Int>(), flow[baked - 1].toSet())
            for (read in reads) {
                val goesOn = read + READ_SHAPE.size - 1
                assertEquals("$name: a video's still goes on $read", setOf(read + 3, goesOn), flow[read + 2].toSet())
                assertEquals("$name: a still that was read goes on $read", setOf(read + 6, goesOn), flow[read + 5].toSet())
                assertEquals("$name: an unread still returns $read", emptySet<Int>(), flow[goesOn - 1].toSet())
            }
            assertKept("$name apply", apply, sites.apply, setOf(0) + (entry until entry + ENTRY_SHAPE.size) + (bake until bake + BAKE_SHAPE.size) +
                (aside until aside + ASIDE_SHAPE.size) + reads.flatMap { it until it + READ_SHAPE.size },
                landsOn = mapOf(sites.entry to entry, sites.deletes to aside, sites.bake + 2 to bake) + sites.reads.map { it.at }.sorted().zip(reads))

            // Done and Send hold right after their apply call; a jump past it still lands on the stock code.
            for ((stock, patched, next) in listOf(Triple(done, sites.done, sites.doneAt), Triple(send, sites.send, sites.sendAt))) {
                val body = patched.controlBody()
                val call = next - 1
                assertEquals("$name: ${patched.name} applies", "$CROP_VIEWER->${sites.apply.origName}()V", body[call].controlRef())
                assertEquals("$name: ${patched.name} holds", HELD_SHAPE, body.subList(next, next + HELD_SHAPE.size).map { it.opcode })
                assertEquals(CROP_GUARD_HELD, body[next].controlRef())
                val scratch = body[next + 1].namedRegisters()
                assertEquals("$name: ${patched.name} checks the answer", scratch, body[next + 2].namedRegisters())
                assertEquals(setOf(next + 3, next + 4), ControlFlow.of(patched).normal[next + 2].toSet())
                assertKept("$name ${patched.name}", stock, patched, (next until next + HELD_SHAPE.size).toSet(),
                    fallsInto = mapOf(call to next))
            }
            val holds = hosts.sumOf { host ->
                context.tgMutableClassDefBy(host).methods.sumOf { m -> m.controlBody().count { it.controlRef() == CROP_GUARD_HELD } }
            }
            assertEquals("$name: only Done and Send hold", 2, holds)

            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "cropGuard" }.controlBody()
            assertEquals(1L, (status.first() as WideLiteralInstruction).wideLiteral)
        }
    }

    /**
     * Every stock instruction is still there, in order and unchanged, and goes where it went: a jump
     * to a stock target in [landsOn] now lands on the code put in front of it, and a stock
     * instruction in [fallsInto] now falls into the code put after it.
     */
    private fun assertKept(
        name: String,
        stock: Method,
        patched: Method,
        added: Set<Int>,
        landsOn: Map<Int, Int> = emptyMap(),
        fallsInto: Map<Int, Int> = emptyMap(),
    ) {
        val before = stock.controlBody()
        val after = patched.controlBody()
        val old = before.indices.filter { before[it].opcode != Opcode.NOP }
        val new = after.indices.filter { it !in added && after[it].opcode != Opcode.NOP }
        assertEquals("$name: stock count", old.size, new.size)
        val at = old.zip(new).toMap()
        for ((o, n) in at) {
            assertEquals("$name: stock $o", listOf(kind(before[o]), before[o].namedRegisters(), before[o].origRef()),
                listOf(kind(after[n]), after[n].namedRegisters(), after[n].origRef()))
        }
        val was = ControlFlow.of(stock).normal
        val now = ControlFlow.of(patched).normal
        for ((o, n) in at) {
            val expected = was[o].map { t -> fallsInto[o]?.takeIf { t == o + 1 } ?: landsOn[t] ?: at.getValue(t) }.toSet()
            assertEquals("$name: where stock $o goes", expected, now[n].toSet())
        }
    }

    /**
     * A failed crop taken back at [at], through [scratch]: the photo's edits given back while its
     * edit state in [state] still says whether it was cropped, its cropped drawing deleted, the crop,
     * cropped stickers, cropped drawing and cropped flag cleared from it, and the viewer's from the
     * viewer's edit state in [view]. Then the earlier crop is cleared off the viewer and the crop
     * button loses its tint.
     */
    private fun assertTakesBack(
        name: String,
        sites: CropGuardSites,
        after: List<Instruction>,
        at: Int,
        scratch: Int,
        state: Int,
        view: Int,
    ) {
        val photoFields = listOf(CROP_STATE_WRITE, CROPPED_ENTITIES, CROPPED_PAINT_PATH, IS_CROPPED)
        val viewFields = listOf(sites.viewCrop, sites.viewPaint, sites.viewEntities)
        val earlier = sites.earlierFlags + sites.earlierTurn
        val refs = listOf(CROP_GUARD_KEEP_EDITS, CROPPED_PAINT_PATH, CROP_GUARD_DROP_COPY, null) + photoFields + viewFields + earlier +
            listOf(sites.cropButton, CROP_GUARD_UNTINT)
        val code = after.subList(at, at + refs.size)
        assertEquals("$name: taken back", refs, code.map { it.controlRef() })
        assertEquals("$name: registers", listOf(listOf(state), listOf(scratch, state), listOf(scratch), listOf(scratch)) +
            photoFields.map { listOf(scratch, state) } + viewFields.map { listOf(scratch, view) } + earlier.map { listOf(scratch, sites.self) } +
            listOf(listOf(scratch, sites.self), listOf(scratch)), code.map { it.namedRegisters() })
        assertEquals("$name: cleared to nothing", 0L, (code[3] as WideLiteralInstruction).wideLiteral)
        assertEquals("$name: then it returns", Opcode.RETURN_VOID, after[at + refs.size].opcode)
    }

    /**
     * The fields a held crop clears are the ones Cancel hands back to the view: whether there was a
     * crop, how it was turned and whether it was mirrored, the first, fifth and last of what it sets.
     */
    private fun assertEarlierCrop(name: String, sites: CropGuardSites, setters: List<ClassDef>) {
        assertEquals("$name: two flags", 2, sites.earlierFlags.distinct().size)
        val cancels = setters.flatMap { host -> host.methods.map { it.controlBody() } }.flatMap { body ->
            body.indices.filter { at ->
                body[at].opcode == Opcode.INVOKE_VIRTUAL_RANGE && body[at].controlRef()?.endsWith(SET_VIEW_TRANSFORM) == true
            }.map { at -> body to at }
        }.mapNotNull { (body, at) ->
            val arguments = body[at].namedRegisters()
            fun source(register: Int): String? {
                var wanted = register
                for (back in at - 1 downTo maxOf(0, at - 40)) {
                    if (!body[back].opcode.setsRegister() || body[back].namedRegisters().firstOrNull() != wanted) continue
                    if (body[back].opcode.name.startsWith("move") && body[back].namedRegisters().size == 2) wanted = body[back].namedRegisters()[1]
                    else return body[back].controlRef()
                }
                return null
            }
            listOf(1, 5, 13).map { source(arguments[it]) }.takeIf { it[0] == sites.earlierFlags[0] }
        }
        assertEquals("$name: Cancel puts these back", true, cancels.isNotEmpty())
        assertEquals("$name: and no others of their kind", setOf(listOf(sites.earlierFlags[0], sites.earlierTurn, sites.earlierFlags[1])), cancels.toSet())
    }

    private fun kind(instruction: Instruction) = when (instruction.opcode) {
        Opcode.GOTO_16, Opcode.GOTO_32 -> Opcode.GOTO
        else -> instruction.opcode
    }

    private fun Method.readsCropAreaAndCallsViewer(): Boolean {
        val code = implementation?.instructions ?: return false
        var area = false
        var viewer = false
        for (instruction in code) {
            val reference = (instruction as? ReferenceInstruction)?.reference
            if (reference is FieldReference && reference.definingClass == CROP_AREA_VIEW) area = true
            if (reference is MethodReference && reference.definingClass == CROP_VIEWER) viewer = true
        }
        return area && viewer
    }

    private companion object {
        const val SET_VIEW_TRANSFORM = "(ZFFFIFFFFFFFZ)V"
        const val FILE_DELETE = "Ljava/io/File;->delete()Z"
        val ENTRY_SHAPE = listOf(
            Opcode.INVOKE_STATIC, Opcode.IGET_BOOLEAN, Opcode.IF_NEZ, Opcode.IGET_OBJECT, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.MOVE_RESULT_OBJECT,
            Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID, Opcode.NOP,
        )
        val ASIDE_SHAPE = listOf(
            Opcode.IGET_BOOLEAN, Opcode.IF_EQZ, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.INVOKE_STATIC, Opcode.NOP,
        )
        val TAKE_BACK_SHAPE = listOf(
            Opcode.INVOKE_STATIC, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC_RANGE, Opcode.CONST_4,
            Opcode.IPUT_OBJECT, Opcode.IPUT_OBJECT, Opcode.IPUT_OBJECT, Opcode.IPUT_BOOLEAN,
            Opcode.IPUT_OBJECT, Opcode.IPUT_OBJECT, Opcode.IPUT_OBJECT,
            Opcode.IPUT_BOOLEAN, Opcode.IPUT_BOOLEAN, Opcode.IPUT, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC_RANGE,
            Opcode.RETURN_VOID, Opcode.NOP,
        )
        val BAKE_SHAPE = listOf(
            Opcode.IGET_BOOLEAN, Opcode.IF_EQZ, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IF_EQZ,
            Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_EQZ,
        ) + TAKE_BACK_SHAPE
        val READ_SHAPE = listOf(
            Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT,
            Opcode.IF_EQZ, Opcode.IGET_OBJECT,
        ) + TAKE_BACK_SHAPE
        val HELD_SHAPE = listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID)
    }
}
