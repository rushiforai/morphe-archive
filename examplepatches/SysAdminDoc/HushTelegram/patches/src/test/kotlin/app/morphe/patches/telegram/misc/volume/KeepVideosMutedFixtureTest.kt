/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.volume

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.stateDigest
import app.morphe.util.names.inTelegramPackage
import app.morphe.util.names.origRef
import app.morphe.util.names.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.lang.ref.SoftReference
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origString
import app.morphe.util.names.origType
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy

/** LaunchActivity, the chat screen, and the runtime. */
class KeepVideosMutedFixtureTest {
    @Test fun `both offers of a volume key to the chat ask the runtime and the chat's answer stays Telegram's`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val site = context.resolveKeepVideosMuted()
            assertEquals("$name: the phone's screen and a tablet's side screen", 2, site.indices.size)
            val turn = context.resolveFullScreenTurn()
            assertEquals("$name", null, turn.missing)
            assertEquals("$name: one turn for each landscape side", 2, turn.calls.size)
            val turnMethod = turn.method!!
            val old = ImmutableMethod.of(site.dispatch)
            val oldTurn = ImmutableMethod.of(turnMethod)
            // The viewer's other orientation calls are checked in their own test.
            val upright = context.resolveVideoUpright(turn)
            val sound = context.resolveVideoSound()
            val tracks = context.resolveVideoTracks()
            assertEquals("$name", null, tracks.missing)
            val external = context.resolveExternalVideo()
            assertEquals("$name", null, external.missing)
            val seek = context.resolveVideoSeek()
            assertEquals("$name", null, seek.missing)
            assertEquals("$name: the viewer's check, skip and floor, then the floating player's step, floor and hint",
                listOf(SEEK_MILLIS_HOOK, SEEK_MILLIS_HOOK, SEEK_FLOOR_HOOK, SEEK_STEP_HOOK, SEEK_FLOOR_HOOK, SEEK_MILLIS_HOOK),
                seek.edits.map { it.hook })
            assertEquals("$name: three methods", 3, seek.edits.map { it.signature }.distinct().size)
            // Video files sent as documents have a test of their own.
            val files = context.resolveVideoFiles()
            assertEquals("$name", null, files.missing)
            val seekStock = seek.edits.map { it.signature }.distinct().associateWith { ImmutableMethod.of(seekMethod(context, seek, it)) }
            val beside = (upright.edits + sound.edits).filter { it.signature == turnMethod.toString() }.map { it.index }.toSet()
            val edited = setOf(key(site.dispatch), key(turnMethod)) + upright.edits.map { it.signature } + sound.edits.map { it.signature } +
                tracks.edits.map { it.signature } + external.edits.map { key(it.method) } + seek.edits.map { it.signature } +
                files.entries.map { key(it.method) } + files.swaps.map { key(it.method) } +
                context.resolveVideoDownloads().edits.map { key(it.method) }
            val untouched = hostState(build, context, edited)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { keepVideosMutedPatch.execute(context) })

            val before = old.controlBody()
            val after = site.dispatch.controlBody()
            assertEquals("$name: same length", before.size, after.size)
            for (i in before.indices) {
                if (i in site.indices) {
                    assertEquals(site.handler.toString(), before[i].controlRef())
                    assertEquals(Opcode.INVOKE_STATIC, after[i].opcode)
                    assertEquals("$VOLUME_KEYS->chatTakesKey(Ljava/lang/Object;)Z", after[i].controlRef())
                    assertEquals("$name: the chat", before[i].namedRegisters(), after[i].namedRegisters())
                } else {
                    assertEquals("$name: stock operand $i", before[i].operand(), after[i].operand())
                }
            }
            val a = ControlFlow.of(old)
            val b = ControlFlow.of(site.dispatch)
            assertEquals("$name: same paths", a.normal.toList(), b.normal.toList())
            assertEquals("$name: same handlers", a.exceptional.toList(), b.exceptional.toList())
            assertEquals("$name: the chat's answer and every other method", untouched, hostState(build, context, edited))

            // Both fixed landscape turns hand the activity and Telegram's side to the extension instead.
            val turnBefore = oldTurn.controlBody()
            val turnAfter = turnMethod.withoutTracks()
            assertEquals("$name: same turn length", turnBefore.size, turnAfter.size)
            for (i in turnBefore.indices) {
                if (i in turn.calls) {
                    assertEquals(SET_ORIENTATION, turnBefore[i].controlRef())
                    assertEquals(Opcode.INVOKE_STATIC, turnAfter[i].opcode)
                    assertEquals(FULL_SCREEN, turnAfter[i].controlRef())
                    assertEquals("$name: the activity and its side", turnBefore[i].namedRegisters(), turnAfter[i].namedRegisters())
                } else if (i !in beside) {
                    assertEquals("$name: stock turn operand $i", turnBefore[i].operand(), turnAfter[i].operand())
                }
            }
            val e = ControlFlow.of(oldTurn)
            val f = turnMethod.pathsWithoutTracks()
            assertEquals("$name: same turn paths", e.normal.toList(), f.first)
            assertEquals("$name: same turn handlers", e.exceptional.toList(), f.second)

            val stub = context.tgMutableClassDefBy(VOLUME_KEYS).methods.single { it.origName == "stockChatTakesKey" }.controlBody()
            assertEquals(listOf(Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.RETURN), stub.map { it.opcode })
            assertEquals(site.handler.toString(), stub[1].controlRef())
            assertEquals(1L, status(context, "keepVideosMuted"))
            assertEquals(1L, status(context, "videoEitherLandscape"))
            assertEquals(1L, status(context, "videoOnlyFromButton"))
            assertEquals(1L, status(context, "videoStartsSilent"))
            assertEquals(1L, status(context, "videoTracks"))
            assertEquals(1L, status(context, "externalPlayer"))
            for ((edit, hook) in external.edits.zip(listOf(EXTERNAL_OPEN, EXTERNAL_PRESSED))) {
                assertEquals("$name: $hook goes in once", 1, edit.method.controlBody().count { it.controlRef() == hook })
            }
            assertEquals(1L, status(context, "videoSeek"))
            assertEquals(1L, status(context, "videoFiles"))
            assertEquals(1L, status(context, "backgroundVideo"))
            assertEquals(1L, status(context, "stopVideoDownloads"))
            for ((signature, stock) in seekStock) {
                assertSeekHooked("$name $signature", stock, seekMethod(context, seek, signature), seek.edits.filter { it.signature == signature })
            }
        }
    }

    @Test fun `a floating player whose skip changed keeps the rest of the patch and goes on without the skip length`() {
        for (build in Fixtures.declaredBuilds()) {
            val c = context(build)
            val seek = c.resolveVideoSeek()
            val step = seek.edits.single { it.hook == SEEK_STEP_HOOK }
            val player = seekMethod(c, seek, step.signature)
            // Five seconds back where Telegram had ten isn't the shape the hook knows.
            val back = player.controlBody().indexOfFirst { it.opcode == Opcode.CONST_16 && (it as WideLiteralInstruction).wideLiteral == -10_000L }
            player.replaceInstruction(back, "const/16 v${step.register}, -5000")
            val warnings = PatchLogCapture.warnings { keepVideosMutedPatch.execute(c) }
            assertEquals("${build.name}: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), "floating player no longer picks 10 seconds either way" in warnings.single() &&
                "goes on without the double tap skip length" in warnings.single())
            assertEquals(0L, status(c, "videoSeek"))
            assertEquals(1L, status(c, "keepVideosMuted"))
            assertEquals(1L, status(c, "videoTracks"))
            assertEquals(1L, status(c, "externalPlayer"))
            for (signature in seek.edits.map { it.signature }.distinct()) {
                assertTrue("${build.name}: $signature stays Telegram's",
                    seekMethod(c, seek, signature).controlBody().none { it.controlRef() in seekHooks })
            }
        }
    }

    @Test fun `a build whose videos can't open elsewhere keeps the rest of the patch`() {
        for (build in Fixtures.declaredBuilds()) {
            val c = context(build)
            val viewer = c.resolveExternalVideo().edits.first().method
            viewer.accessFlags = viewer.accessFlags and AccessFlags.FINAL.value.inv()
            assertEquals(build.name, listOf("Keep videos muted on volume keys: the video viewer's open can be overridden. " +
                "The patch goes on without opening videos in another app."), PatchLogCapture.warnings { keepVideosMutedPatch.execute(c) })
            assertEquals(build.name, 0L, status(c, "externalPlayer"))
            assertEquals(build.name, 1L, status(c, "keepVideosMuted"))
            assertEquals(build.name, 1L, status(c, "videoTracks"))
            assertTrue(build.name, viewer.controlBody().none { it.controlRef() == EXTERNAL_OPEN })
        }
    }

    @Test fun `the video viewer's mute and volume calls go to the extension in the same registers`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val sound = context.resolveVideoSound()
            assertEquals("$name", null, sound.missing)
            val mute = sound.setMute!!
            val volume = sound.setVolume!!
            assertEquals("$name: one player", mute.definingClass, volume.definingClass)
            // A video starting, buffering, showing its first frame, the cast button and the editor's sound button.
            assertEquals("$name: every place the viewer mutes its player", 5, sound.edits.count { it.hook == SET_MUTE_HOOK })
            // Volume keys, the editor's tap and the editor starting a video.
            assertEquals("$name: every place the viewer sets its player's volume", 3, sound.edits.count { it.hook == SET_VOLUME_HOOK })
            assertEquals("$name: the window's volume keys", 1,
                sound.edits.count { it.hook == SET_VOLUME_HOOK && "->dispatchKeyEvent(Landroid/view/KeyEvent;)Z" in it.signature })
            val turn = context.resolveFullScreenTurn()
            val others = context.resolveVideoUpright(turn).edits.map { it.signature to it.index }.toSet() +
                turn.calls.map { turn.method.toString() to it }
            val before = sound.edits.groupBy { it.signature }.mapValues { (signature, edits) ->
                ImmutableMethod.of(context.tgMutableClassDefBy(edits.first().type).methods.single { it.toString() == signature })
            }
            // The window's key dispatch also hands its player and the key to the extension first.
            val key = sound.key!!
            val window = before.getValue(key.signature)
            val windowRegisters = window.implementation!!.registerCount
            assertEquals("$name: the window's own register", windowRegisters - 2, key.window)
            assertEquals("$name: the key's register", windowRegisters - 1, key.event)
            assertTrue("$name: a local to read into", key.scratch < key.window)
            assertEquals("$name: the viewer the window reads from itself", key.viewer, window.controlBody().first {
                it.opcode == Opcode.IGET_OBJECT && it.namedRegisters()[1] == key.window && it.controlRef()!!.endsWith(":$PHOTO_VIEWER")
            }.controlField())
            assertEquals("$name: the viewer's player", mute.definingClass, key.player.type)
            assertEquals("$name: a viewer field", key.viewer.type, key.player.definingClass)
            assertEquals("$name", emptyList<String>(), PatchLogCapture.warnings { keepVideosMutedPatch.execute(context) })
            for ((signature, old) in before) {
                val here = sound.edits.filter { it.signature == signature }.associateBy { it.index }
                val now = context.tgMutableClassDefBy(here.values.first().type).methods.single { it.toString() == signature }
                val a = old.controlBody()
                val shift = if (signature == key.signature) 3 else 0
                val head = now.withoutTracks().take(shift)
                if (shift > 0) {
                    assertEquals("$name: the key hook", listOf(Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC), head.map { it.opcode })
                    assertEquals("$name: the window's viewer", listOf(key.scratch, key.window), head[0].namedRegisters())
                    assertEquals(key.viewer, head[0].controlField())
                    assertEquals("$name: the viewer's player", listOf(key.scratch, key.scratch), head[1].namedRegisters())
                    assertEquals(key.player, head[1].controlField())
                    assertEquals(VOLUME_KEY_HOOK, head[2].controlRef())
                    assertEquals("$name: the player and the key", listOf(key.scratch, key.event), head[2].namedRegisters())
                }
                val b = now.withoutTracks().drop(shift)
                assertEquals("$name: $signature keeps its length", a.size, b.size)
                for (i in a.indices) {
                    val edit = here[i]
                    if (edit != null) {
                        assertEquals(if (edit.hook == SET_MUTE_HOOK) mute.toString() else volume.toString(), a[i].controlRef())
                        assertEquals(Opcode.INVOKE_STATIC, b[i].opcode)
                        assertEquals(edit.hook, b[i].controlRef())
                        assertEquals("$name: $signature $i the player and its value", a[i].namedRegisters(), b[i].namedRegisters())
                    } else if ((signature to i) !in others) {
                        assertEquals("$name: $signature stock operand $i", a[i].operand(), b[i].operand())
                    }
                }
                val x = ControlFlow.of(old)
                val (normal, exceptional) = now.pathsWithoutTracks()
                fun List<List<Int>>.past(shift: Int) = drop(shift).map { next -> next.map { it - shift } }
                assertEquals("$name: $signature same paths", x.normal.toList(), normal.past(shift))
                assertEquals("$name: $signature same handlers", x.exceptional.toList(), exceptional.past(shift))
                assertEquals("$name: the key hook runs straight into Telegram's", (1..shift).map { listOf(it) }, normal.take(shift))
            }
            val stubs = context.tgMutableClassDefBy(VIDEO_SOUND).methods
            for ((stub, call) in listOf("stockSetMute" to mute, "stockSetVolume" to volume)) {
                val body = stubs.single { it.origName == stub }.controlBody()
                assertEquals("$name: $stub", listOf(Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID), body.map { it.opcode })
                assertEquals("$name: $stub", call.toString(), body[1].controlRef())
            }
            assertEquals(1L, status(context, "videoStartsSilent"))
        }
    }

    @Test fun `a viewer whose volume keys changed keeps the rest of the patch and goes on without the silent start switch`() {
        for (build in Fixtures.declaredBuilds()) {
            val c = context(build)
            val sound = c.resolveVideoSound()
            val keys = sound.edits.single { it.hook == SET_VOLUME_HOOK && "->dispatchKeyEvent(" in it.signature }
            c.tgMutableClassDefBy(keys.type).methods.single { it.toString() == keys.signature }.replaceInstruction(keys.index, "nop")
            val warnings = PatchLogCapture.warnings { keepVideosMutedPatch.execute(c) }
            assertEquals("${build.name}: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), "in one place (0)" in warnings.single() && "starts videos without sound" in warnings.single())
            assertEquals(1L, status(c, "keepVideosMuted"))
            assertEquals(1L, status(c, "videoOnlyFromButton"))
            assertEquals(0L, status(c, "videoStartsSilent"))
            for (edit in sound.edits.filter { it !== keys }) {
                val m = c.tgMutableClassDefBy(edit.type).methods.single { it.toString() == edit.signature }
                assertTrue("${build.name}: ${edit.signature} ${edit.index} stays Telegram's", m.withoutTracks()[edit.index].controlRef() != edit.hook)
            }
            val window = c.tgMutableClassDefBy(keys.type).methods.single { it.toString() == keys.signature }
            assertTrue("${build.name}: no key hook", window.controlBody().none { it.controlRef() == VOLUME_KEY_HOOK })
        }
    }

    @Test fun `the video viewer's orientation reads, restores and sensor listener go to the extension in the same registers`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val turn = context.resolveFullScreenTurn()
            val upright = context.resolveVideoUpright(turn)
            assertEquals("$name", null, upright.missing)
            fun count(hook: String) = upright.edits.count { it.hook == hook }
            assertEquals("$name: the one place the sensor listener starts", 1, count(LISTENER_ON_HOOK))
            // Opening a video stops it when the phone can't sense turns, and letting a player go stops it
            // behind a null check. Closing the viewer comes through the second, so it gives the screen back.
            val offs = upright.edits.filter { it.hook == LISTENER_OFF_HOOK }
            assertEquals("$name: both places the sensor listener stops", 2, offs.size)
            val on = upright.edits.single { it.hook == LISTENER_ON_HOOK }
            assertEquals("$name: opening a video stops it where it would start it", 1, offs.count { it.signature == on.signature })
            val release = offs.single { it.signature != on.signature }
            val released = context.tgMutableClassDefBy(release.type).methods.single { it.toString() == release.signature }.controlBody()
            assertEquals("$name: letting a player go stops it behind a null check", Opcode.IF_EQZ, released[release.index - 1].opcode)
            assertEquals("$name: the null check is the listener's", released[release.index].namedRegisters(), released[release.index - 1].namedRegisters())
            assertTrue("$name: the orientation Telegram saves is read", count(REQUESTED_HOOK) >= 1)
            assertTrue("$name: full screen ends in at least three places", count(RESTORE_HOOK) >= 3)
            assertTrue("$name: the two landscape turns stay the button's",
                upright.edits.none { it.signature == turn.method.toString() && it.index in turn.calls })
            val before = upright.edits.groupBy { it.signature }.mapValues { (signature, _) ->
                val type = upright.edits.first { it.signature == signature }.type
                ImmutableMethod.of(context.tgMutableClassDefBy(type).methods.single { it.toString() == signature })
            }
            val soundAt = context.resolveVideoSound().edits.map { it.signature to it.index }.toSet()
            assertEquals("$name", emptyList<String>(), PatchLogCapture.warnings { keepVideosMutedPatch.execute(context) })
            for ((signature, old) in before) {
                val type = upright.edits.first { it.signature == signature }.type
                val now = context.tgMutableClassDefBy(type).methods.single { it.toString() == signature }
                val a = old.controlBody()
                val b = now.withoutTracks()
                assertEquals("$name: $signature keeps its length", a.size, b.size)
                val here = upright.edits.filter { it.signature == signature }.associateBy { it.index }
                for (i in a.indices) {
                    val edit = here[i]
                    if (edit != null) {
                        assertEquals(Opcode.INVOKE_STATIC, b[i].opcode)
                        assertEquals(edit.hook, b[i].controlRef())
                        assertEquals("$name: $signature $i registers", a[i].namedRegisters(), b[i].namedRegisters())
                    } else if ((i !in turn.calls || signature != turn.method.toString()) && (signature to i) !in soundAt) {
                        assertEquals("$name: $signature stock operand $i", a[i].operand(), b[i].operand())
                    }
                }
                val x = ControlFlow.of(old)
                val y = now.pathsWithoutTracks()
                assertEquals("$name: $signature same paths", x.normal.toList(), y.first)
                assertEquals("$name: $signature same handlers", x.exceptional.toList(), y.second)
            }
            assertEquals(1L, status(context, "videoOnlyFromButton"))
        }
    }

    @Test fun `a viewer whose sensor listener moved keeps the rest of the patch and goes on without the upright switch`() {
        for (build in Fixtures.declaredBuilds()) {
            val c = context(build)
            val upright = c.resolveVideoUpright(c.resolveFullScreenTurn())
            val on = upright.edits.single { it.hook == LISTENER_ON_HOOK }
            val method = c.tgMutableClassDefBy(on.type).methods.single { it.toString() == on.signature }
            method.replaceInstruction(on.index, "nop")
            val warnings = PatchLogCapture.warnings { keepVideosMutedPatch.execute(c) }
            assertEquals("${build.name}: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), "in one place (0)" in warnings.single() && "keeps a video upright" in warnings.single())
            assertEquals(1L, status(c, "keepVideosMuted"))
            assertEquals(1L, status(c, "videoEitherLandscape"))
            assertEquals(0L, status(c, "videoOnlyFromButton"))
            for (edit in upright.edits.filter { it.hook != LISTENER_ON_HOOK }) {
                val m = c.tgMutableClassDefBy(edit.type).methods.single { it.toString() == edit.signature }
                assertTrue("${build.name}: ${edit.signature} ${edit.index} stays Telegram's", m.withoutTracks()[edit.index].controlRef() != edit.hook)
            }
        }
    }

    @Test fun `a full screen button that changed keeps the volume keys and goes on without the turning switch`() {
        for (build in Fixtures.declaredBuilds()) {
            val c = context(build)
            val method = c.resolveFullScreenTurn().method!!
            method.controlBody().indices.filter { method.controlBody()[it].controlRef() == GET_ROTATION }
                .forEach { method.replaceInstruction(it, "nop") }
            val before = method.state()
            val warnings = PatchLogCapture.warnings { keepVideosMutedPatch.execute(c) }
            assertEquals("${build.name}: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), "in one place (0)" in warnings.single() && "goes on without" in warnings.single())
            assertEquals("${build.name}: the full screen button stays Telegram's", before, method.state())
            assertEquals(1L, status(c, "keepVideosMuted"))
            assertEquals(0L, status(c, "videoEitherLandscape"))
            assertEquals(0L, status(c, "videoOnlyFromButton"))
        }
    }

    @Test fun `the video menu, its taps and the player's subtitles reach the extension and the rest stays Telegram's`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val tracks = context.resolveVideoTracks()
            assertEquals("$name", null, tracks.missing)
            val refs = tracks.refs!!
            assertEquals("$name: the menu, its click handler and the player's subtitles", listOf(TRACKS_MENU_HOOK, TRACKS_CHOICE_HOOK, TRACKS_CUES_HOOK),
                tracks.edits.map { it.smali.substringAfterLast(", ") })
            val before = tracks.edits.associate { it.signature to ImmutableMethod.of(it.method(context)) }
            assertEquals("$name: three methods", 3, before.size)
            val turn = context.resolveFullScreenTurn()
            val others = (context.resolveVideoUpright(turn).edits.map { it.signature to it.index } +
                context.resolveVideoSound().edits.map { it.signature to it.index } + turn.calls.map { turn.method.toString() to it }).toSet()
            assertEquals("$name", emptyList<String>(), PatchLogCapture.warnings { keepVideosMutedPatch.execute(context) })

            for (edit in tracks.edits) {
                val old = before.getValue(edit.signature)
                val now = edit.method(context)
                val hook = now.controlBody()[edit.index]
                assertEquals("$name: ${edit.signature}", Opcode.INVOKE_STATIC_RANGE, hook.opcode)
                assertEquals("$name: one track call in ${edit.signature}", 1, now.controlBody().count { it.controlRef() in trackHooks })
                // A call put in ahead of a payload can move the nop that aligns it, so nops don't count.
                val a = old.controlBody().withIndex().filter { it.value.opcode != Opcode.NOP }
                val b = now.controlBody().filter { it.opcode != Opcode.NOP && it.controlRef() !in menuHooks }
                assertEquals("$name: ${edit.signature} keeps the rest", a.size, b.size)
                for ((k, stock) in a.withIndex()) {
                    if ((edit.signature to stock.index) !in others) {
                        assertEquals("$name: ${edit.signature} stock operand ${stock.index}", stock.value.operand(), b[k].operand())
                    }
                }
                val x = old.pathsWithout { it.opcode == Opcode.NOP }
                val y = now.pathsWithout { it.opcode == Opcode.NOP || it.controlRef() in menuHooks }
                assertEquals("$name: ${edit.signature} same paths", x.first, y.first)
                assertEquals("$name: ${edit.signature} same handlers", x.second, y.second)
            }
            val (menu, click, cue) = tracks.edits
            // Right after the viewer keeps its Loop video row, on the viewer it kept it on.
            val built = before.getValue(menu.signature).controlBody()
            val store = built[menu.index - 1]
            assertEquals("$name", PHOTO_VIEWER, menu.type)
            assertEquals("$name: the Loop video row", refs.addSubItem, built[menu.index - 3].controlRef())
            assertEquals("$name: kept on the viewer", Opcode.IPUT_OBJECT, store.opcode)
            assertEquals("$name: the viewer", listOf(store.namedRegisters()[1]), menu.method(context).controlBody()[menu.index].namedRegisters())
            // First thing in the click handler and the player's subtitles, with what they were handed.
            val tapped = click.method(context)
            assertEquals("$name", 0, click.index)
            assertEquals("$name: a tap's id", listOf("I"), tapped.parameterTypes.map(CharSequence::toString))
            assertEquals("$name: the id", listOf(tapped.implementation!!.registerCount - 1), tapped.controlBody()[0].namedRegisters())
            val cues = cue.method(context)
            assertEquals("$name", 0, cue.index)
            assertEquals("$name: the viewer's player", refs.player, cue.type)
            assertEquals("$name: its subtitles", 1, cues.parameterTypes.size)
            assertTrue("$name: its subtitles are a list", isTracksList(cues.parameterTypes.single().toString()))
            val count = cues.implementation!!.registerCount
            assertEquals("$name: the player and its lines", listOf(count - 2, count - 1), cues.controlBody()[0].namedRegisters())

            val stubs = context.tgMutableClassDefBy(VIDEO_TRACKS).methods
            fun calls(stub: String) = stubs.single { it.origName == stub }.controlBody().mapNotNull { it.controlRef() }
            assertTrue("$name: a row on Telegram's menu", refs.addSubItem in calls("addRow"))
            assertTrue("$name: the viewer's player", refs.viewerPlayer in calls("player"))
            assertTrue("$name: the choice goes back to the player's selector", refs.setParameters in calls("apply"))
            assertTrue("$name: an override for the track picked", refs.overrideInit in calls("override"))
            if (name == "telegram-web-13.4.6-74219.apk") {
                // 13.4's R8 keeps the String overload, where 13.2's folded it into the CharSequence one.
                assertEquals("Lr7;->e(IILjava/lang/String;)La8;", refs.addSubItem)
            }
            assertEquals(1L, status(context, "videoTracks"))
        }
    }

    @Test fun `the mute button goes in right after the track menu's call, on the viewer that kept the Loop row`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val turn = context.resolveFullScreenTurn()
            val sound = context.resolveVideoSound()
            val mute = context.resolveVideoMuteButton(sound)
            assertEquals("$name", null, mute.missing)
            val tracks = context.resolveVideoTracks()
            val menu = tracks.edits.first()
            assertEquals("$name: where the track menu's call goes", menu.signature to menu.index, mute.signature to mute.index)
            val others = (context.resolveVideoUpright(turn).edits.map { it.signature to it.index } +
                sound.edits.map { it.signature to it.index } + turn.calls.map { turn.method.toString() to it }).toSet()
            val old = ImmutableMethod.of(mute.method(context))
            assertEquals("$name", emptyList<String>(), PatchLogCapture.warnings { keepVideosMutedPatch.execute(context) })

            val now = mute.method(context)
            val body = now.controlBody()
            assertEquals("$name: one mute button call", 1, body.count { it.controlRef() == MUTE_BUTTON_HOOK })
            val at = body.indexOfFirst { it.controlRef() == MUTE_BUTTON_HOOK }
            assertEquals("$name", Opcode.INVOKE_STATIC_RANGE, body[at].opcode)
            assertEquals("$name: right after the track menu's call", TRACKS_MENU_HOOK, body[at - 1].controlRef())
            assertEquals("$name: the same viewer", body[at - 1].namedRegisters(), body[at].namedRegisters())
            val a = old.controlBody().withIndex().filter { it.value.opcode != Opcode.NOP }
            val b = body.filter { it.opcode != Opcode.NOP && it.controlRef() !in menuHooks }
            assertEquals("$name: keeps the rest", a.size, b.size)
            for ((k, stock) in a.withIndex()) {
                if ((mute.signature to stock.index) !in others) {
                    assertEquals("$name: stock operand ${stock.index}", stock.value.operand(), b[k].operand())
                }
            }
            val x = old.pathsWithout { it.opcode == Opcode.NOP }
            val y = now.pathsWithout { it.opcode == Opcode.NOP || it.controlRef() in menuHooks }
            assertEquals("$name: same paths", x.first, y.first)
            assertEquals("$name: same handlers", x.second, y.second)

            val stubs = context.tgMutableClassDefBy(VIDEO_MUTE_BUTTON).methods
            fun reads(stub: String) = stubs.single { it.origName == stub }.controlBody().mapNotNull { it.controlRef() }
            val player = sound.key!!.player
            assertTrue("$name: the speed and quality button", tracks.refs!!.menu in reads("settingsItem"))
            assertTrue("$name: the viewer's player", "${player.definingClass}->${player.name}:${player.type}" in reads("player"))
            assertEquals(1L, status(context, "videoMuteButton"))
        }
    }

    @Test fun `a video menu without its Loop row keeps the rest of the patch and goes on without the track choice`() {
        for (build in Fixtures.declaredBuilds()) {
            val c = context(build)
            val tracks = c.resolveVideoTracks()
            val menu = tracks.edits.first()
            menu.method(c).replaceInstruction(menu.index - 1, "nop")
            val warnings = PatchLogCapture.warnings { keepVideosMutedPatch.execute(c) }
            assertEquals("${build.name}: $warnings", 2, warnings.size)
            assertTrue(warnings[0], "in one place (0)" in warnings[0] && "goes on without the mute button for videos" in warnings[0])
            assertTrue(warnings[1], "in one place (0)" in warnings[1] && "goes on without the audio and subtitle track choice" in warnings[1])
            assertEquals(1L, status(c, "keepVideosMuted"))
            assertEquals(1L, status(c, "videoOnlyFromButton"))
            assertEquals(1L, status(c, "videoStartsSilent"))
            assertEquals(0L, status(c, "videoTracks"))
            assertEquals(0L, status(c, "videoMuteButton"))
            assertTrue("${build.name}: no mute button call", menu.method(c).controlBody().none { it.controlRef() == MUTE_BUTTON_HOOK })
            for (edit in tracks.edits) {
                assertTrue("${build.name}: ${edit.signature} stays Telegram's", edit.method(c).controlBody().none { it.controlRef() in trackHooks })
            }
            val apply = c.tgMutableClassDefBy(VIDEO_TRACKS).methods.single { it.origName == "apply" }.controlBody()
            assertTrue("${build.name}: the stubs keep their own bodies", apply.none { it.controlRef() == tracks.refs!!.setParameters })
        }
    }

    @Test fun `a changed dispatch, chat or runtime refuses before any method changes`() {
        for (build in Fixtures.declaredBuilds()) {
            val mutations: List<Pair<String, (BytecodePatchContext, KeepVideosMutedSite) -> Unit>> = listOf(
                "no cast before the offer" to { _, s -> s.indices.forEach { s.dispatch.replaceInstruction(it - 1, "nop") } },
                "the answer isn't read" to { _, s -> s.dispatch.replaceInstruction(s.indices.first() + 1, "nop") },
                "the answer no longer plays a video" to { c, s -> val m = c.tgMutableClassDefBy(s.handler.definingClass).methods.single { it.toString() == s.handler.toString() }
                    m.replaceInstruction(m.controlBody().indexOfFirst { it.controlRef()?.endsWith("->setNoSoundHintShowed(Z)V") == true }, "nop") },
                "private answer" to { c, s -> val m = c.tgMutableClassDefBy(s.handler.definingClass).methods.single { it.toString() == s.handler.toString() }
                    m.accessFlags = m.accessFlags and AccessFlags.PUBLIC.value.inv() or AccessFlags.PRIVATE.value },
                "missing build flag" to { c, _ -> c.tgMutableClassDefBy(SETTINGS_STATUS).methods.removeAll { it.origName == "keepVideosMuted" } },
                "private volume hook" to { c, _ -> val h = c.tgMutableClassDefBy(VOLUME_KEYS).methods.single { it.origName == "chatTakesKey" }
                    h.accessFlags = h.accessFlags and AccessFlags.PUBLIC.value.inv() or AccessFlags.PRIVATE.value },
                "missing stock stub" to { c, _ -> c.tgMutableClassDefBy(VOLUME_KEYS).methods.removeAll { it.origName == "stockChatTakesKey" } },
                "missing turn flag" to { c, _ -> c.tgMutableClassDefBy(SETTINGS_STATUS).methods.removeAll { it.origName == "videoEitherLandscape" } },
                "missing upright flag" to { c, _ -> c.tgMutableClassDefBy(SETTINGS_STATUS).methods.removeAll { it.origName == "videoOnlyFromButton" } },
                "private upright hook" to { c, _ -> val h = c.tgMutableClassDefBy(VIDEO_UPRIGHT).methods.single { it.origName == "restore" }
                    h.accessFlags = h.accessFlags and AccessFlags.PUBLIC.value.inv() or AccessFlags.PRIVATE.value },
                "private turn hook" to { c, _ -> val h = c.tgMutableClassDefBy(VIDEO_TURN).methods.single { it.origName == "fullScreen" }
                    h.accessFlags = h.accessFlags and AccessFlags.PUBLIC.value.inv() or AccessFlags.PRIVATE.value },
                "missing silent start flag" to { c, _ -> c.tgMutableClassDefBy(SETTINGS_STATUS).methods.removeAll { it.origName == "videoStartsSilent" } },
                "private sound hook" to { c, _ -> val h = c.tgMutableClassDefBy(VIDEO_SOUND).methods.single { it.origName == "setMute" }
                    h.accessFlags = h.accessFlags and AccessFlags.PUBLIC.value.inv() or AccessFlags.PRIVATE.value },
                "missing sound stub" to { c, _ -> c.tgMutableClassDefBy(VIDEO_SOUND).methods.removeAll { it.origName == "stockSetVolume" } },
                "missing tracks flag" to { c, _ -> c.tgMutableClassDefBy(SETTINGS_STATUS).methods.removeAll { it.origName == "videoTracks" } },
                "private tracks hook" to { c, _ -> val h = c.tgMutableClassDefBy(VIDEO_TRACKS).methods.single { it.origName == "menuChoice" }
                    h.accessFlags = h.accessFlags and AccessFlags.PUBLIC.value.inv() or AccessFlags.PRIVATE.value },
                "missing tracks stub" to { c, _ -> c.tgMutableClassDefBy(VIDEO_TRACKS).methods.removeAll { it.origName == "apply" } },
                "missing mute button flag" to { c, _ -> c.tgMutableClassDefBy(SETTINGS_STATUS).methods.removeAll { it.origName == "videoMuteButton" } },
                "private mute button hook" to { c, _ -> val h = c.tgMutableClassDefBy(VIDEO_MUTE_BUTTON).methods.single { it.origName == "viewer" }
                    h.accessFlags = h.accessFlags and AccessFlags.PUBLIC.value.inv() or AccessFlags.PRIVATE.value },
                "missing external player flag" to { c, _ -> c.tgMutableClassDefBy(SETTINGS_STATUS).methods.removeAll { it.origName == "externalPlayer" } },
                "private external player hook" to { c, _ -> val h = c.tgMutableClassDefBy(EXTERNAL_VIDEO).methods.single { it.origName == "open" }
                    h.accessFlags = h.accessFlags and AccessFlags.PUBLIC.value.inv() or AccessFlags.PRIVATE.value },
                "missing external player stub" to { c, _ -> c.tgMutableClassDefBy(EXTERNAL_VIDEO).methods.removeAll { it.origName == "streamRead" } },
                "missing video seek flag" to { c, _ -> c.tgMutableClassDefBy(SETTINGS_STATUS).methods.removeAll { it.origName == "videoSeek" } },
                "missing video files flag" to { c, _ -> c.tgMutableClassDefBy(SETTINGS_STATUS).methods.removeAll { it.origName == "videoFiles" } },
                "private video files hook" to { c, _ -> val h = c.tgMutableClassDefBy(VIDEO_FILES).methods.single { it.origName == "plays" }
                    h.accessFlags = h.accessFlags and AccessFlags.PUBLIC.value.inv() or AccessFlags.PRIVATE.value },
                "missing background video flag" to { c, _ -> c.tgMutableClassDefBy(SETTINGS_STATUS).methods.removeAll { it.origName == "backgroundVideo" } },
                "private background video stub" to { c, _ -> val h = c.tgMutableClassDefBy(BACKGROUND_VIDEO).methods.single { it.origName == "pause" }
                    h.accessFlags = h.accessFlags and AccessFlags.PUBLIC.value.inv() or AccessFlags.PRIVATE.value },
                "private video seek hook" to { c, _ -> val h = c.tgMutableClassDefBy(VIDEO_SEEK).methods.single { it.origName == "seekStep" }
                    h.accessFlags = h.accessFlags and AccessFlags.PUBLIC.value.inv() or AccessFlags.PRIVATE.value },
                "missing video downloads flag" to { c, _ -> c.tgMutableClassDefBy(SETTINGS_STATUS).methods.removeAll { it.origName == "stopVideoDownloads" } },
                "private video downloads hook" to { c, _ -> val h = c.tgMutableClassDefBy(VIDEO_DOWNLOADS).methods.single { it.origName == "viewerLeft" }
                    h.accessFlags = h.accessFlags and AccessFlags.PUBLIC.value.inv() or AccessFlags.PRIVATE.value },
            )
            for ((case, change) in mutations) {
                val c = context(build)
                change(c, c.resolveKeepVideosMuted())
                val before = completeState(build, c)
                assertThrows("${build.name}: $case", PatchException::class.java) { keepVideosMutedPatch.execute(c) }
                assertEquals("${build.name}: $case preserves every method, path and build fact", before, completeState(build, c))
            }
        }
    }

    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + hosts(build))
    private fun status(c: BytecodePatchContext, name: String) =
        (c.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.controlBody().first() as WideLiteralInstruction).wideLiteral
    private fun completeState(build: File, c: BytecodePatchContext) = (hosts(build).map { it.type } + listOf(VOLUME_KEYS, VIDEO_TURN, VIDEO_UPRIGHT, VIDEO_SOUND, VIDEO_TRACKS, VIDEO_MUTE_BUTTON, EXTERNAL_VIDEO, VIDEO_SEEK, VIDEO_FILES, BACKGROUND_VIDEO, VIDEO_DOWNLOADS, SETTINGS_STATUS))
        .filter { c.tgClassDefByOrNull(it) != null }.associateWith { type -> c.tgMutableClassDefBy(type).let { cls ->
            listOf(cls.accessFlags, cls.methods.map { key(it) to stateDigest(it.state()) }) } }
    private fun hostState(build: File, c: BytecodePatchContext, except: Set<String>) = hosts(build)
        .flatMap { c.tgMutableClassDefBy(it.type).methods }.filter { key(it) !in except }.associate { key(it) to stateDigest(it.state()) }

    internal fun hosts(build: File): List<ClassDef> {
        val identity = FixtureDex.inputIdentity(build)
        return HOSTS[identity]?.get() ?: loadHosts(build).also {
            if (HOSTS.size >= 2) HOSTS.clear()
            HOSTS[identity] = SoftReference(it)
        }
    }

    /**
     * LaunchActivity, the screen its key dispatch casts to before asking, the video viewer's full
     * screen button and orientation calls, and the viewer's code that reads one of its flags and
     * calls something with a boolean or a float, which holds every mute and volume call.
     */
    private fun loadHosts(build: File): List<ClassDef> {
        val launch = FixtureDex.classes(build, setOf(LAUNCH_ACTIVITY)).values.single()
        val dispatch = launch.methods.single { it.toString() == DISPATCH_KEY }.controlBody()
        val chats = dispatch.filter { it.opcode == Opcode.CHECK_CAST }.map { (it as ReferenceInstruction).reference.origString() }
            .filter { type -> dispatch.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.origDefiningClass == type } }.toSet()
        val turns = FixtureDex.classesWhere(build, { true }) { m ->
            val refs = m.instructions().mapNotNull { it.origRef() }
            refs.any { it.startsWith("$PHOTO_VIEWER->") } &&
                (refs.any { it == SET_ORIENTATION || it == GET_ORIENTATION || it == LISTENER_ON || it == LISTENER_OFF } ||
                    refs.any { it.startsWith("$PHOTO_VIEWER->") && it.endsWith(":Z") } && refs.any { it.endsWith("(Z)V") || it.endsWith("(F)V") } ||
                    // The action bar's click handler, which tells Loop video's id 22 apart from the rest.
                    m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                    m.instructions().any { (it as? WideLiteralInstruction)?.wideLiteral == 22L }) ||
                // Both players' double tap skips: the hint's "Seconds" and the 9 seconds below zero a skip back stops at.
                m.instructions().any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "Seconds" } &&
                m.instructions().any { (it as? WideLiteralInstruction)?.wideLiteral == -9_000L }
        }
        // The viewer's player, whose mute and volume calls the extension makes.
        val players = turns.flatMap { cls -> cls.methods.flatMap { it.instructions() } }
            .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
            .mapNotNull { (it as ReferenceInstruction).reference as? MethodReference }
            .filter { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString).let { p -> p == listOf("Z") || p == listOf("F") } }
            .map { it.origDefiningClass }.filter { it.inTelegramPackage("Lorg/telegram/") && it != PHOTO_VIEWER }.toSet() -
            turns.map { it.origType }.toSet()
        val playerDefs = FixtureDex.classes(build, players).values
        // The player's listeners, every media3 piece its quality choice names and the viewer's action bar
        // classes, each with its parents: what the track choice reads and calls.
        // 13.4 narrows the cue list to the player's own immutable list class, so one-argument listener calls bring theirs.
        val quality = playerDefs.flatMap { cls ->
            cls.interfaces + cls.methods.filter { it.returnType == "V" && it.parameterTypes.size == 1 }.map { it.parameterTypes.single().toString() }
                .filter { it.startsWith("L") } +
                cls.methods.filter { m ->
                m.instructions().any { it.origRef() == "Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I" } &&
                    m.instructions().any { it.origRef() == "Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;" }
            }.flatMap { it.namedTypes() }
        }
        val menus = turns.filter { it.origType == PHOTO_VIEWER }.flatMap { it.fields }.map { it.type }.filter { it.inTelegramPackage("Lorg/telegram/ui/ActionBar/") }
        val known = (listOf(launch.type) + chats + players + turns.map { it.origType }).toMutableSet()
        val tracks = mutableListOf<ClassDef>()
        var wanted = (quality + menus).filter { it !in known && !it.startsWith("Lorg/telegram/messenger/") }.toSet()
        while (wanted.isNotEmpty()) {
            val found = FixtureDex.classes(build, wanted)
            known += wanted
            tracks += found.values
            wanted = found.values.flatMap { listOfNotNull(it.superclass) + it.interfaces }
                .filter { it !in known && !it.startsWith("Ljava/") && !it.startsWith("Landroid/") && !it.startsWith("Lorg/telegram/messenger/") }.toSet()
        }
        return ((listOf(launch) + FixtureDex.classes(build, chats).values + playerDefs + tracks).map(ImmutableClassDef::of) + turns +
            externalVideoHosts(build) + videoFilesHosts(build) + backgroundVideoHosts(build)).distinctBy { it.type }
    }

    /** Every app class a method names: owners, field types, parameters, results and the types it makes. */
    private fun Method.namedTypes(): Set<String> = instructions().mapNotNull { (it as? ReferenceInstruction)?.reference }.flatMap { ref ->
        when (ref) {
            is FieldReference -> listOf(ref.definingClass, ref.type)
            is MethodReference -> listOf(ref.definingClass, ref.returnType) + ref.parameterTypes.map(CharSequence::toString)
            is TypeReference -> listOf(ref.type)
            else -> emptyList()
        }
    }.map { it.trimStart('[') }.filter { it.startsWith("L") && !it.startsWith("Ljava/") && !it.startsWith("Landroid/") }.toSet()

    private fun Method.instructions(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

    private val trackHooks = setOf(TRACKS_MENU_HOOK, TRACKS_CHOICE_HOOK, TRACKS_CUES_HOOK)

    /** The track choice's calls and the mute button's, which goes in beside the track menu's. */
    private val menuHooks = trackHooks + MUTE_BUTTON_HOOK

    /** The body with the track choice's and mute button's calls taken out, which is what the other edits are checked against. */
    private fun Method.withoutTracks(): List<Instruction> = controlBody().filter { it.controlRef() !in menuHooks }

    /** The paths between the instructions of [withoutTracks], numbered as if those calls were never put in. */
    private fun Method.pathsWithoutTracks() = pathsWithout { it.controlRef() in menuHooks }

    /** The paths between the instructions [drop] leaves, numbered among those, a path into a dropped one going on to the next. */
    private fun Method.pathsWithout(drop: (Instruction) -> Boolean): Pair<List<List<Int>>, List<List<Int>>> {
        val body = controlBody()
        return pathsWithoutAt(body.indices.filter { drop(body[it]) }.toSet())
    }

    /** As [pathsWithout], for the instructions at [gone]. */
    private fun Method.pathsWithoutAt(gone: Set<Int>): Pair<List<List<Int>>, List<List<Int>>> {
        val flow = ControlFlow.of(this)
        fun kept(i: Int): Int {
            var at = i
            while (at in gone) at++
            return at - gone.count { it < at }
        }
        fun Array<List<Int>>.cut() = indices.filter { it !in gone }.map { i -> this[i].map(::kept) }
        return flow.normal.cut() to flow.exceptional.cut()
    }

    private val seekHooks = setOf(SEEK_MILLIS_HOOK, SEEK_STEP_HOOK, SEEK_FLOOR_HOOK)

    private fun seekMethod(c: BytecodePatchContext, seek: VideoSeekHooks, signature: String) =
        c.tgMutableClassDefBy(seek.edits.first { it.signature == signature }.type).methods.single { it.toString() == signature }

    /**
     * [patched] is [stock] with each of [sites]' two instructions in: the hook on the number's own
     * register, where it was loaded or, for the floating player's step, where both sides meet, so
     * the jump past the other side lands on the hook. Everything else is Telegram's, paths included.
     */
    private fun assertSeekHooked(name: String, stock: Method, patched: Method, sites: List<VideoSeekHooks.Edit>) {
        val before = stock.controlBody()
        val after = patched.controlBody()
        assertEquals("$name: two instructions a hook", before.size + 2 * sites.size, after.size)
        val flow = ControlFlow.of(patched)
        val gone = mutableSetOf<Int>()
        for (site in sites) {
            val at = site.at + 2 * sites.count { it.at < site.at }
            val call = after[at] as RegisterRangeInstruction
            assertEquals("$name: ${site.hook}", Opcode.INVOKE_STATIC_RANGE, after[at].opcode)
            assertEquals("$name", site.hook, after[at].controlRef())
            assertEquals("$name: the number's own register", site.register, call.startRegister)
            assertEquals("$name: the whole number", if (site.wide) 2 else 1, call.registerCount)
            assertEquals("$name", if (site.wide) Opcode.MOVE_RESULT_WIDE else Opcode.MOVE_RESULT, after[at + 1].opcode)
            assertEquals("$name: the answer goes back where it came from", site.register, (after[at + 1] as OneRegisterInstruction).registerA)
            if (site.wide) {
                val load = before[site.at - 1]
                assertTrue("$name: right after its load", load.opcode in setOf(Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE))
                assertEquals("$name: the load's register", site.register, (load as OneRegisterInstruction).registerA)
                assertTrue("$name: 10 or 9 seconds", (load as WideLiteralInstruction).wideLiteral in setOf(10_000L, -9_000L))
                assertEquals("$name: reached only from its load", listOf(at - 1), flow.normal.indices.filter { at in flow.normal[it] })
                assertTrue("$name: no handler starts there", flow.exceptional.none { at in it })
            } else {
                assertEquals("$name: before the widening", Opcode.INT_TO_LONG, before[site.at].opcode)
                assertEquals("$name: ten seconds either way", setOf(10_000L, -10_000L),
                    setOf(site.at - 1, site.at - 3).map { (before[it] as WideLiteralInstruction).wideLiteral }.toSet())
                assertEquals("$name: the jump past the other side lands on the hook", listOf(at), flow.normal[at - 2])
                assertEquals("$name: the other side runs into it", listOf(at), flow.normal[at - 1])
            }
            gone += at
            gone += at + 1
        }
        assertEquals("$name: Telegram's instructions", before.map { it.operand() }, after.filterIndexed { i, _ -> i !in gone }.map { it.operand() })
        val stockFlow = ControlFlow.of(stock)
        val (normal, exceptional) = patched.pathsWithoutAt(gone)
        assertEquals("$name: Telegram's paths", stockFlow.normal.toList(), normal)
        assertEquals("$name: Telegram's handlers", stockFlow.exceptional.toList(), exceptional)
    }

    private fun Method.state(): List<Any?> {
        val body = controlBody(); val flow = if (body.isEmpty()) null else ControlFlow.of(this)
        return listOf(accessFlags, implementation?.registerCount, body.map { it.operand() }, body.map { listOf(it.codeUnits, (it as? OffsetInstruction)?.codeOffset) },
            flow?.normal?.toList(), flow?.exceptional?.toList())
    }
    private fun Instruction.operand() = listOf(opcode, namedRegisters(), origRef(),
        (this as? WideLiteralInstruction)?.wideLiteral)
    private fun key(m: Method) = "${m.definingClass}->${m.name}(${m.parameterTypes.joinToString("")})${m.returnType}"

    companion object {
        private val HOSTS = mutableMapOf<String, SoftReference<List<ClassDef>>>()
        @AfterClass @JvmStatic fun releaseFixtures() { HOSTS.clear() }
    }
}
