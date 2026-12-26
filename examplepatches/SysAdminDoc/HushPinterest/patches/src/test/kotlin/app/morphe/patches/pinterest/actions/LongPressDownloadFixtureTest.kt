/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.actions

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.TestPatchContext
import app.morphe.execute
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.pinterest.misc.extension.SETTINGS_STATUS
import app.morphe.patches.pinterest.ui.EXPERIMENT_ACTIVATED
import app.morphe.patches.pinterest.ui.EXPERIMENT_HOOK
import app.morphe.patches.pinterest.ui.SEE_MORE_EXPERIMENT
import app.morphe.patches.pinterest.ui.experimentGroupLookup
import app.morphe.patches.pinterest.ui.mutable
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import org.junit.Assert.*
import org.junit.Test
import org.junit.experimental.categories.Category
import java.io.File

/**
 * Resolves the long-press menu's Download button against each declared Pinterest build. Every
 * class any of the patch's whole-APK rules could pick is loaded, so a target the patch finds once
 * here is the only one in the APK.
 */
@Category(FixtureTests::class)
class LongPressDownloadFixtureTest {
    @Test
    fun `the show hook and every stub resolve once and point at real members in each declared build`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val found = context.asCurrent { longPressMenu() }
            val compose = context.asCurrent { longPressCompose(found) }
            val ids = context.asCurrent { menuButtonIds() }
            assertNotNull("${build.name} button ids", ids)
            val stays = context.asCurrent { longPressStays() }
            assertNotNull("${build.name} the menu's touch handling for Keep the long-press menu open", stays)
            val stockTouch = stays!!.touch.implementation!!
            val stockLandings = landings(stockTouch.instructions.toList())
            val original = found.show.implementation!!
            val lookup = context.asCurrent { experimentGroupLookup() }
            longPressDownloadPatch.execute(context)
            assertFlag(context, "longPressDownload", 1)
            assertFlag(context, "longPressMenu", 1)
            assertFlag(context, "longPressChoices", 1)
            assertFlag(context, "longPressStays", 1)
            // #69: both experiments are still Pinterest's own reads, and the group lookup asks the extension first.
            assertFlag(context, "longPressSeeMore", 1)
            assertFlag(context, "longPressList", 1)
            val asked = context.asCurrent { mutable(lookup) }.implementation!!.instructions.toList()
            assertEquals("${build.name} the lookup asks first", EXPERIMENT_HOOK, (asked[0] as ReferenceInstruction).reference.toString())
            assertEquals("${build.name} one ask", 1, asked.count { (it as? ReferenceInstruction)?.reference?.toString() == EXPERIMENT_HOOK })

            val show = context.mutableClassDefBy(CONTEXT_MENU).methods.single { it.signature() == found.show.signature() }
            val body = show.implementation!!.instructions.toList()
            val hook = body.first()
            assertEquals("${build.name} hook opcode", Opcode.INVOKE_STATIC_RANGE, hook.opcode)
            assertEquals("${build.name} hook target", LONG_PRESS_HOOK, (hook as ReferenceInstruction).reference.toString())
            // p0 and p1, the menu and its event, as the method starts: nothing borrowed.
            assertEquals("${build.name} hook reads p0", original.registerCount - 3, (hook as RegisterRangeInstruction).startRegister)
            assertEquals("${build.name} hook reads p0..p1", 2, hook.registerCount)
            assertEquals("${build.name} register count", original.registerCount, show.implementation!!.registerCount)
            assertEquals("${build.name} the rest of the show method", render(original.instructions.toList()), render(body.drop(1)))
            val hosts = classes.flatMap { context.mutableClassDefBy(it.type).methods }.filter { method ->
                references(method).any { it.startsWith(LONG_PRESS) }
            }
            assertEquals("${build.name} host methods calling the extension",
                setOf(found.show.signature(), compose.dispatcher.signature(), compose.effect.signature(), stays.touch.signature()),
                hosts.map { it.signature() }.toSet())

            // Keep the long-press menu open (#48): right after the listener's one cast to the menu, the
            // menu and the MotionEvent parameter go to the extension through a free local. A 1 returns
            // true, the touch handled, and a 0 jumps to the listener's own next instruction.
            val touch = context.asCurrent { mutable(stays.touch) }
            val touched = touch.implementation!!.instructions.toList()
            val at = stays.castAt
            assertEquals(build.name, Opcode.CHECK_CAST, touched[at].opcode)
            assertEquals(build.name, CONTEXT_MENU, (touched[at] as ReferenceInstruction).reference.toString())
            assertEquals(build.name, stays.menu, (touched[at] as OneRegisterInstruction).registerA)
            val scratch = stays.scratch
            assertNotEquals("${build.name} the scratch keeps the menu", stays.menu, scratch)
            assertTrue("${build.name} the scratch fits the invoke", scratch <= 15 && stays.menu <= 15)
            assertEquals("${build.name} register count", stockTouch.registerCount, touch.implementation!!.registerCount)
            val copy = touched[at + 1]
            assertEquals(build.name, Opcode.MOVE_OBJECT_FROM16, copy.opcode)
            assertEquals(build.name, scratch, (copy as TwoRegisterInstruction).registerA)
            // The MotionEvent, the last of this, View and MotionEvent.
            assertEquals("${build.name} reads the MotionEvent", stockTouch.registerCount - 1, copy.registerB)
            val call = touched[at + 2]
            assertEquals(build.name, Opcode.INVOKE_STATIC, call.opcode)
            assertEquals(build.name, LONG_PRESS_STAYS_HOOK, (call as ReferenceInstruction).reference.toString())
            assertEquals(build.name, listOf(stays.menu, scratch), (call as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD) })
            assertEquals(build.name, 2, call.registerCount)
            assertEquals(build.name, Opcode.MOVE_RESULT, touched[at + 3].opcode)
            assertEquals(build.name, scratch, (touched[at + 3] as OneRegisterInstruction).registerA)
            assertEquals(build.name, Opcode.IF_EQZ, touched[at + 4].opcode)
            assertEquals(build.name, scratch, (touched[at + 4] as OneRegisterInstruction).registerA)
            assertEquals("${build.name} a 0 goes on with the listener's own next instruction",
                at + 7, (touched[at + 4] as BuilderOffsetInstruction).target.location.index)
            assertEquals(build.name, Opcode.CONST_4, touched[at + 5].opcode)
            assertEquals(build.name, scratch, (touched[at + 5] as OneRegisterInstruction).registerA)
            assertEquals(build.name, 1, (touched[at + 5] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(build.name, Opcode.RETURN, touched[at + 6].opcode)
            assertEquals(build.name, scratch, (touched[at + 6] as OneRegisterInstruction).registerA)
            val stockBody = stockTouch.instructions.toList()
            assertEquals("${build.name} the rest of the listener", render(stockBody),
                render(touched.subList(0, at + 1) + touched.subList(at + 7, touched.size)))
            // Every branch lands where it did, past the six new instructions when it was past the cast.
            assertEquals("${build.name} branch landings", stockLandings.map { (from, to) -> moved(from, at) to moved(to, at) },
                builderLandings(touched).filter { it.first !in at + 1..at + 6 })
            if (build.name.startsWith("pinterest-14.45.0-")) {
                assertEquals(build.name, "Lcom/google/android/material/search/g;", stays.touch.definingClass)
                assertEquals(build.name, "$CONTEXT_MENU->k(II)$CONTEXT_MENU_ITEM", stays.choose.signature())
                assertEquals(build.name, "$CONTEXT_MENU->g(Z)V", stays.close.signature())
            }
            println("${build.name}: keep open after the cast at $at in ${stays.touch.signature()}, menu v${stays.menu}, scratch v$scratch, " +
                "choose ${stays.choose.name}, close ${stays.close.name}")

            val extension = context.mutableClassDefBy(LONG_PRESS)
            fun stub(name: String) = references(extension.methods.single { it.name == name })
            val face = found.model.type
            assertTrue(build.name, "${found.event}->${found.model.name}:$face" in stub("eventPin"))
            assertTrue(build.name, found.pin in stub("eventPin"))
            assertEquals(build.name, listOf(CONTEXT_MENU, "$CONTEXT_MENU->${found.shown.name}:Ljava/lang/String;"), stub("menuModel"))
            assertEquals(build.name, listOf(face, "$face->${found.modelId.name}()Ljava/lang/String;"), stub("modelId"))
            assertEquals(build.name, listOf(CONTEXT_MENU, "$CONTEXT_MENU->${found.items.name}:Ljava/util/ArrayList;"), stub("menuItems"))
            assertEquals(build.name, listOf(CONTEXT_MENU, "$CONTEXT_MENU->${found.list.name}(Ljava/util/List;)V"), stub("layoutItems"))
            // The detached mark is the boolean the detach handler sets and the driver is the job it
            // cancels, both cleared from a zero so a put-back button springs in again.
            assertEquals(build.name, "Z", found.springsDetached.type)
            // Pinned by hand, so a search that drifts to another boolean and object pair fails here
            // instead of agreeing with itself (DexDiff repeats the same search).
            if (build.name.startsWith("pinterest-14.44.0-")) {
                assertEquals(build.name, "Lcom/pinterest/ui/menu/SpringLinearLayout;->d:Z", "${found.springsDetached}")
                assertEquals(build.name, "Lcom/pinterest/ui/menu/KotSpringLinearLayout;->g:Lbc3/d2;", "${found.springDriver}")
            }
            assertEquals(build.name, listOf(CONTEXT_MENU_ITEM, "${found.springsDetached}", "${found.springDriver}"), stub("springsReattached"))
            assertEquals(build.name, listOf(Opcode.CHECK_CAST, Opcode.CONST_4, Opcode.IPUT_BOOLEAN, Opcode.IPUT_OBJECT, Opcode.RETURN_VOID),
                extension.methods.single { it.name == "springsReattached" }.implementation!!.instructions.map { it.opcode })
            println("${build.name}: springs reset ${found.springsDetached} and ${found.springDriver}")
            val item = stub("downloadItem")
            assertTrue(build.name, "${found.icon}->DOWNLOAD:${found.icon}" in item)
            assertTrue(build.name, "${found.strings}->download:I" in item)
            assertTrue(build.name, item.any { it.startsWith("${found.factory.definingClass}->${found.factory.name}(") })
            assertTrue(build.name, item.any { it.startsWith("${found.styler.definingClass}->${found.styler.name}(") })
            // View (#37) is the same button with Pinterest's full-screen icon and a label the
            // extension looks up, since the strings class the menu reads has no View.
            assertFlag(context, "longPressView", 1)
            val view = stub("viewItem")
            assertTrue(build.name, "${found.icon}->MAXIMIZE:${found.icon}" in view)
            assertTrue(build.name, view.any { it.startsWith("${found.factory.definingClass}->${found.factory.name}(") })
            assertTrue(build.name, view.any { it.startsWith("${found.styler.definingClass}->${found.styler.name}(") })
            assertTrue(build.name, view.none { it.startsWith("${found.strings}->") })
            // Copy (#72) likewise, with the clipboard icon.
            assertFlag(context, "longPressCopy", 1)
            assertEquals(build.name, view.map { it.replace("->MAXIMIZE:", "->COPY_TO_CLIPBOARD:") }, stub("copyItem"))
            // Delete likewise, with the trash can. What it runs has a test of its own.
            assertFlag(context, "longPressDelete", 1)
            assertEquals(build.name, view.map { it.replace("->MAXIMIZE:", "->TRASH_CAN:") }, stub("deleteItem"))
            assertEquals(build.name, listOf(CONTEXT_MENU, stays.choose.signature()), stub("menuChoice"))
            assertEquals(build.name, listOf(CONTEXT_MENU, stays.close.signature()), stub("closeMenu"))
            // The button's id field and the three ids it's compared with, pinned by hand on 14.44.0
            // so a search that drifts to another int field fails here.
            if (build.name.startsWith("pinterest-14.44.0-")) {
                assertEquals(build.name, "Lzo0/e;", ids!!.owner)
                assertEquals(build.name, "j", ids.field)
                assertTrue(build.name, ids.closeup)
                assertTrue("${build.name}: Send with an app (#35)", ids.sendApp)
            }
            // The button that sends straight to an app writes its id into the field buttonKind reads,
            // so that id is the one that names it.
            if (ids!!.sendApp) {
                fun FieldReference.isSendApp() = definingClass == ids.owner && name == SEND_APP_ID
                fun FieldReference.isIdField() = definingClass == CONTEXT_MENU_ITEM && name == ids.field
                val writers = FixtureDex.methodsWhere(build, { true }) { method ->
                    val code = method.implementation?.instructions?.toList().orEmpty()
                    code.indices.any { at ->
                        at + 1 < code.size && code[at].opcode == Opcode.SGET && code[at + 1].opcode == Opcode.IPUT &&
                            ((code[at] as ReferenceInstruction).reference as FieldReference).isSendApp() &&
                            ((code[at + 1] as ReferenceInstruction).reference as FieldReference).isIdField()
                    }
                }
                assertTrue("${build.name}: a builder gives a button the $SEND_APP_ID id", writers.isNotEmpty())
            }
            val kinds = extension.methods.single { it.name == "buttonKind" }
            val idField = "$CONTEXT_MENU_ITEM->${ids!!.field}:I"
            assertEquals(build.name, listOf(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET),
                kinds.implementation!!.instructions.take(4).map { it.opcode })
            val compared = listOf(SAVE_ID, SEND_ID, SEARCH_ID) + listOfNotNull(CLOSEUP_SEARCH_ID.takeIf { ids.closeup }) +
                listOfNotNull(SEND_APP_ID.takeIf { ids.sendApp })
            assertEquals(build.name, listOf(CONTEXT_MENU_ITEM, CONTEXT_MENU_ITEM, idField) + compared.map { "${ids.owner}->$it:I" },
                references(kinds))
            println("${build.name}: button ids ${ids.owner}, id field $idField")
            // Every member a stub names is declared where it says, so none of them fails to link at run time.
            for (name in LONG_PRESS_STUBS + COMPOSE_STUBS + VIEW_STUBS + COPY_STUBS + DELETE_STUBS +
                listOf(OWN_PIN_STUB, CONFIRM_DELETE_STUB) + STAYS_STUBS) {
                for (target in extension.methods.single { it.name == name }.implementation!!.instructions.mapNotNull {
                    (it as? ReferenceInstruction)?.reference
                }) {
                    val owner = when (target) {
                        is FieldReference -> target.definingClass
                        is MethodReference -> target.definingClass
                        else -> continue
                    }
                    if (owner.startsWith("Ljava/") || owner.startsWith("Landroid/")) continue
                    val declared = context.classDefByOrNull(owner)
                    assertNotNull("${build.name} $name names $owner", declared)
                    val exists = when (target) {
                        is FieldReference -> declared!!.fields.any { it.name == target.name && it.type == target.type }
                        else -> declared!!.methods.any { it.signature() == (target as MethodReference).signature() }
                    }
                    assertTrue("${build.name} $name names $target, which isn't declared", exists)
                }
            }

            // The click only downloads while the menu still holds the pin's id, so the touch handler
            // has to click the button under the finger before it closes the menu and clears the id.
            val menu = context.classDefBy(CONTEXT_MENU)
            val clear = menu.methods.filter { method -> method.signature() != found.show.signature() &&
                method.implementation?.instructions?.any { it.opcode == Opcode.IPUT_OBJECT &&
                    ((it as ReferenceInstruction).reference as FieldReference).name == found.shown.name } == true
            }.single()
            val handler = classes.flatMap { it.methods }.filter { it.isMenuTouch() }.single()
            assertEquals("${build.name} the hook went into the handler that clicks", handler.signature(), stays.touch.signature())
            val calls = handler.implementation!!.instructions.toList().map { (it as? ReferenceInstruction)?.reference }
            val firstClose = calls.indexOfFirst { it is MethodReference && it.signature() == clear.signature() }
            assertTrue("${build.name} no close in ${handler.signature()}", firstClose > 0)
            val hit = calls.subList(0, firstClose).indexOfLast { it is MethodReference && it.definingClass == CONTEXT_MENU &&
                it.returnType == CONTEXT_MENU_ITEM }
            val click = calls.subList(0, firstClose).indexOfLast { it.toString() == "Landroid/view/View;->performClick()Z" }
            assertTrue("${build.name} the menu closes before it clicks the button under the finger", hit in 0 until click)

            println(
                "${build.name}: show ${found.show.signature()} regs=${original.registerCount} p0=v${original.registerCount - 3}, " +
                    "list ${found.list.name}, items ${found.items.name}, shown ${found.shown.name} cleared by ${clear.name}, " +
                    "id $face->${found.modelId.name}, event ${found.event}.${found.model.name}, pin ${found.pin}, " +
                    "model ${found.buttonModel.type}, icon ${found.icon}, factory ${found.factory.definingClass}->${found.factory.name}, " +
                    "styler ${found.styler.definingClass}->${found.styler.name}, strings ${found.strings}, touch ${handler.definingClass}",
            )
        }
    }

    /**
     * Accounts in android_longpress_menu_v2 get a Compose list and never reach the round menu's show
     * method (#16, #18). The list gets its options from a builder and hands each tap to an effect.
     */
    @Test
    fun `the newer menu's list and tap hooks and stubs resolve once in each declared build`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val menu = context.asCurrent { longPressMenu() }
            val found = context.asCurrent { longPressCompose(menu) }
            val listBefore = found.dispatcher.implementation!!.instructions.toList()
            val effectBefore = found.effect.implementation!!.instructions.toList()
            longPressDownloadPatch.execute(context)

            val list = context.asCurrent { mutable(found.dispatcher) }.implementation!!.instructions.toList()
            // A list kept past v15 goes to the hook as a range, after a copy of the event lands next to it.
            val hookAt = found.listAt + if (found.pair == null) 0 else 1
            if (found.pair != null) {
                assertEquals("${build.name} event copy", Opcode.MOVE_OBJECT_FROM16, list[found.listAt].opcode)
                assertEquals("${build.name} event copy", listOf(found.pair, found.event),
                    (list[found.listAt] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) })
                assertEquals("${build.name} list hook takes a range", Opcode.INVOKE_STATIC_RANGE, list[hookAt].opcode)
            }
            assertEquals("${build.name} list hook", COMPOSE_ITEMS_HOOK, (list[hookAt] as ReferenceInstruction).reference.toString())
            assertEquals("${build.name} list hook's answer", Opcode.MOVE_RESULT_OBJECT, list[hookAt + 1].opcode)
            assertEquals("${build.name} list hook's answer", found.items, (list[hookAt + 1] as OneRegisterInstruction).registerA)
            assertEquals("${build.name} the rest of the dispatcher", render(listBefore),
                render(list.filterIndexed { at, _ -> at !in found.listAt..hookAt + 1 }))

            val effect = context.asCurrent { mutable(found.effect) }.implementation!!.instructions.toList()
            assertEquals("${build.name} tap reads the pin", "${found.pinRead}", (effect[found.clickAt] as ReferenceInstruction).reference.toString())
            assertEquals("${build.name} the pin's type", menu.pin, found.pinRead.type)
            assertEquals("${build.name} tap hook", COMPOSE_CLICK_HOOK, (effect[found.clickAt + 1] as ReferenceInstruction).reference.toString())
            assertEquals("${build.name} tap answer", Opcode.MOVE_RESULT, effect[found.clickAt + 2].opcode)
            assertEquals("${build.name} tap branch", Opcode.IF_NEZ, effect[found.clickAt + 3].opcode)
            assertEquals("${build.name} the rest of the effect", render(effectBefore),
                render(effect.filterIndexed { at, _ -> at !in found.clickAt..found.clickAt + 3 }))
            // A tap on ours goes to the same Kotlin Unit the last native action finishes on.
            val finish = (effect[found.clickAt + 3] as BuilderOffsetInstruction).target.location.instruction
            assertEquals("${build.name} tap finishes on Unit", "Lkotlin/Unit;",
                ((finish as ReferenceInstruction).reference as FieldReference).definingClass)

            val extension = context.mutableClassDefBy(LONG_PRESS)
            fun stub(name: String) = references(extension.methods.single { it.name == name })
            // Pinned by hand on 14.44.0, so a search that drifts to another interface, enum or dispatcher fails here.
            if (build.name.startsWith("pinterest-14.44.0-")) {
                assertEquals(build.name, "Le33/z;", found.face.type)
                assertEquals(build.name, "Le33/t0;", found.kinds.type)
                assertEquals(build.name, "Lf33/u0;->l", "${found.dispatcher.definingClass}->${found.dispatcher.name}")
                assertEquals(build.name, 38, found.items)
            }
            assertEquals(build.name, listOf(found.face.type), stub("composeOptionType"))
            assertTrue(build.name, "${menu.icon}->DOWNLOAD:${menu.icon}" in stub("composeIconAndLabel"))
            assertTrue(build.name, "${menu.strings}->download:I" in stub("composeIconAndLabel"))
            assertTrue(build.name, "${menu.icon}->MAXIMIZE:${menu.icon}" in stub("composeViewIconAndLabel"))
            assertTrue(build.name, "${menu.icon}->COPY_TO_CLIPBOARD:${menu.icon}" in stub("composeCopyIconAndLabel"))
            assertTrue(build.name, "${menu.icon}->TRASH_CAN:${menu.icon}" in stub("composeDeleteIconAndLabel"))
            val kinds = found.kinds.type
            assertEquals(build.name, listOf(kinds, "$kinds->REPIN:$kinds", "$kinds->SEND:$kinds", "$kinds->VISUAL_SEARCH:$kinds"), stub("composeKind"))
            // Keep the long-press menu open answers this group for the list; the dispatcher checks it.
            assertTrue("${build.name} list a lift leaves open", "enabled_persisting" in found.dispatcher.strings())
            println("${build.name}: newer menu ${found.face.type} ${found.kinds.type} list ${found.dispatcher.definingClass}->${found.dispatcher.name}@${found.listAt} " +
                "tap ${found.effect.definingClass}@${found.clickAt} done ${found.done}")
        }
    }

    @Test
    fun `a newer menu with no Save option refuses before any edit`() {
        refuses(message = "newer pin menu options") { classes ->
            classes.map { owner ->
                if (owner.staticFields.none { it.name == "VISUAL_SEARCH" } || owner.staticFields.none { it.name == "REPIN" }) owner
                else ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile, owner.annotations,
                    owner.fields.filterNot { it.name == "REPIN" }, owner.methods)
            }
        }
    }

    @Test
    fun `a missing newer menu dispatcher refuses before any edit`() {
        refuses(message = "newer pin menu dispatcher") { classes ->
            classes.map { owner ->
                owner.withMethods(owner.methods.filterNot { it.strings().contains(LONG_PRESS_V2_FLAG) })
            }
        }
    }

    @Test
    fun `a missing newer menu stub refuses before any edit`() {
        refuses(message = "missing extension stub composeKind", extension = { classes ->
            classes.map { owner -> if (owner.type != LONG_PRESS) owner else owner.withMethods(owner.methods.filterNot { it.name == "composeKind" }) }
        }) { it }
    }

    @Test
    fun `ids without Save leave the hide switches out and still add Download`() {
        val classes = read(Fixtures.declaredBuilds().first()).map { owner ->
            if (owner.staticFields.none { it.name == SEARCH_ID }) owner
            else ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile, owner.annotations,
                owner.fields.filterNot { it.name == SAVE_ID }, owner.methods)
        }
        val context = PatchContexts.of(ExtensionDex.classes() + classes)
        assertNull(context.asCurrent { menuButtonIds() })
        fun kinds() = render(context.mutableClassDefBy(LONG_PRESS).methods.single { it.name == "buttonKind" }.implementation!!.instructions.toList())
        val before = kinds()
        longPressDownloadPatch.execute(context)
        assertFlag(context, "longPressMenu", 1)
        assertFlag(context, "longPressChoices", 0)
        assertEquals(before, kinds())
    }

    /**
     * Long-press delete opens Pinterest's own alert and leaves the rest to it. So what the stub builds is
     * compared with what the edit screen's Delete builds, call by call and argument by argument, once for
     * a pin and once for an idea pin, and the row's gate is Pinterest's check of whose pin it is.
     */
    @Test
    fun `Delete is gated on your own pins and asks with the edit screen's alert and delete in each declared build`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val menu = context.asCurrent { longPressMenu() }
            val found = context.asCurrent { longPressDelete(menu) }
            longPressDownloadPatch.execute(context)
            assertFlag(context, "longPressDelete", 1)
            val extension = context.mutableClassDefBy(LONG_PRESS)
            val own = extension.methods.single { it.name == OWN_PIN_STUB }
            val confirm = extension.methods.single { it.name == CONFIRM_DELETE_STUB }
            assertEquals(build.name, listOf(menu.pin, "${found.ownPin}"), references(own))
            assertEquals(build.name, listOf(Opcode.CHECK_CAST, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.RETURN),
                own.implementation!!.instructions.map { it.opcode })

            val click = classes.flatMap { it.methods }.single { it.isDeleteClick() }
            val stock = click.implementation!!.instructions.toList()
            // The check's answer is tested a few string loads later, by the next test there is.
            val asked = stock.indexOfFirst { "${(it as? ReferenceInstruction)?.reference}" == "${found.ideaPin}" }
            val tested = stock.indices.first { it > asked && stock[it].opcode == Opcode.IF_EQZ }
            val stockFlow = ControlFlow.of(click)
            val stubFlow = ControlFlow.of(confirm)
            for (kind in listOf("pin", "idea pin")) {
                fun ControlFlow.taken(at: Int) = if (kind == "pin") normal[at].single { it != at + 1 } else at + 1
                // Pinterest's click on its way to the idea pin check, that check's answer, then no null part on the way to the post.
                val pinterest = built(click) { at, read ->
                    if (at == tested) assertEquals("${build.name} $kind check", "${found.ideaPin}", read)
                    if (at == tested) stockFlow.taken(at) else if (at > tested) at + 1 else stockFlow.normal[at].first { stockFlow.leads(it, tested) }
                }
                val stub = built(confirm) { at, read ->
                    assertEquals("${build.name} $kind branch", "${found.ideaPin}", read)
                    stubFlow.taken(at)
                }
                assertEquals("${build.name} $kind", pinterest, stub)
                // The delete, the alert's words, the alert, its two callbacks kept on its view, and the post.
                assertEquals("${build.name} $kind", 8, stub.size)
                assertTrue("${build.name} $kind words", stub[1].contains("->delete_${if (kind == "pin") "pin" else "idea_pin"}_confirm_title:I"))
            }
            // The stub asks nothing but whether it's an idea pin, once.
            val ours = confirm.implementation!!.instructions.toList()
            assertEquals(build.name, 1, references(confirm).count { it == "${found.ideaPin}" })
            assertEquals(build.name, listOf(Opcode.IF_EQZ, Opcode.IF_EQZ), ours.map { it.opcode }.filter { it in setOf(Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_EQ, Opcode.IF_NE) })
            println("${build.name}: delete click ${click.signature()}, own pin ${found.ownPin}, delete ${found.handler}, component ${found.component}")
            if (build.name.startsWith("pinterest-14.47.0-")) {
                // The newer edit screen's click words the same alert, and the search had to tell the two apart.
                assertEquals(setOf("Lhxx;", "Lowx;"), classes.filter { owner -> owner.methods.any { it.namesDeleteTitle() } }.map { it.type }.toSet())
                assertEquals("Lhxx;", click.definingClass)
                // Read by hand from the APK, so a search that drifts to something else of the same shape fails here.
                assertEquals("Lxxx;->e(Lrxw;)Z", "${found.ownPin}")
                assertEquals("Lwxx;->J0(Lrxw;)Z", "${found.ideaPin}")
                assertEquals("Lcxx;-><init>(Luee0;Lrxw;Lkvy;Lthg;Lvly;Lk3e0;Lul1;Lnv5;)V", "${found.handler}")
                // The component's seven-instruction getter is s() in 14478010 and t() in 14478020, the one name here the rebuild moved.
                val getter = if (build.name.contains("-14478010")) "s" else "t"
                assertEquals(listOf("Lddd;->w3:Lp910;", null, "Lddd;->D1:Lp910;", "Lddd;->x0:Lp910;", "Lddd;->K4:Lp910;", "Lddd;->o1:Lp910;",
                    "Lddd;->$getter()Lul1;", "Lddd;->w4:Lt6e;"), found.parts.map { part -> part?.let { "${it.provider ?: it.getter}" } })
                assertEquals(3, found.bus)
                assertEquals(listOf("Lz650;->r()Landroid/content/Context;", "Luih0;->m(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;", "Lpk;"),
                    listOf("${found.context}", "${found.entry}", found.entryPoint))
                assertEquals(listOf(AlertKeys(0, 4), AlertKeys(1, 5)), listOf(found.pinKeys, found.ideaKeys))
            }
        }
    }

    /** Whether the instruction at [goal] can run after the one at [start]. */
    private fun ControlFlow.leads(start: Int, goal: Int): Boolean {
        val seen = mutableSetOf(start)
        val pending = ArrayDeque(seen)
        while (pending.isNotEmpty()) normal[pending.removeFirst()].forEach { if (seen.add(it)) pending += it }
        return goal in seen
    }

    /**
     * What a run through [method] builds: each constructor, callback kept and alert posted, with what each
     * argument is. [branch] picks the way on from each test, by its index and the value it reads.
     */
    private fun built(method: Method, branch: (Int, String?) -> Int): List<String> {
        val body = method.implementation!!.instructions.toList()
        val flow = ControlFlow.of(method)
        val held = mutableMapOf<Int, String>()
        val first = method.implementation!!.registerCount - method.parameterTypes.size
        method.parameterTypes.forEachIndexed { at, type -> held[first + at] = "$type" }
        if (!AccessFlags.STATIC.isSet(method.accessFlags)) held[first - 1] = method.definingClass
        val made = mutableListOf<String>()
        var at = 0
        while (true) {
            val instruction = body[at]
            val reference = (instruction as? ReferenceInstruction)?.reference
            fun put(value: String) { held[(instruction as OneRegisterInstruction).registerA] = value }
            when (instruction.opcode) {
                Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST -> put("${(instruction as NarrowLiteralInstruction).narrowLiteral}")
                Opcode.SGET -> put("$reference")
                Opcode.NEW_INSTANCE, Opcode.CHECK_CAST -> put("$reference")
                Opcode.NEW_ARRAY -> put("$reference of ${held[(instruction as TwoRegisterInstruction).registerB]}")
                Opcode.IGET_OBJECT -> put((reference as FieldReference).type)
                Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE, Opcode.MOVE_FROM16 ->
                    put(held.getValue((instruction as TwoRegisterInstruction).registerB))
                Opcode.MOVE_RESULT -> put("${(body[at - 1] as ReferenceInstruction).reference}")
                Opcode.MOVE_RESULT_OBJECT -> {
                    val call = (body[at - 1] as ReferenceInstruction).reference as MethodReference
                    val words = call.parameterTypes.map(CharSequence::toString) == listOf("[Ljava/lang/String;", "I")
                    put(if (words) "$call(${body[at - 1].namedRegisters().map { held[it] }})" else call.returnType)
                }
                Opcode.IPUT_OBJECT -> made += "$reference = ${held[(instruction as TwoRegisterInstruction).registerA]}"
                Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE -> made += "$reference ${instruction.namedRegisters().map { held[it] }}"
                Opcode.INVOKE_STATIC -> if ((reference as MethodReference).returnType == "V") {
                    return made + "$reference ${instruction.namedRegisters().map { held[it] }}"
                }
                else -> {}
            }
            at = flow.normal[at].singleOrNull() ?: branch(at, held[(instruction as OneRegisterInstruction).registerA])
        }
    }

    /**
     * Without the edit screen's Delete, with two of them, or with a part of it the extension couldn't
     * reach at run time, Delete stays out with its switch, and every other button goes in as before.
     */
    @Test
    fun `a build whose own delete changed leaves Delete out and still adds the rest`() {
        val original = read(Fixtures.declaredBuilds().first())
        val stock = PatchContexts.of(ExtensionDex.classes() + original).asCurrent { longPressDelete(longPressMenu()) }
        fun ClassDef.hidden() = ImmutableClassDef(type, accessFlags and AccessFlags.PUBLIC.value.inv(), superclass, interfaces, sourceFile, annotations,
            fields, methods)
        val changes = mapOf<String, (ClassDef) -> ClassDef>(
            "no Delete in the edit screen" to { owner -> owner.withMethods(owner.methods.filterNot { it.isDeleteClick() }) },
            "a second Delete" to { owner ->
                if (owner.type != stock.handler.definingClass) owner
                else owner.withMethods(owner.methods.filterNot { it.name == "onClick" } + original.flatMap { it.methods }.single { it.isDeleteClick() })
            },
            "a delete out of reach" to { owner -> if (owner.type == stock.handler.definingClass) owner.hidden() else owner },
            "an owner check out of reach" to { owner -> if (owner.type == stock.ownPin.definingClass) owner.hidden() else owner },
            "a confirm that runs nothing" to { owner ->
                if (owner.type == stock.confirm.definingClass) owner.withMethods(owner.methods.filterNot { it.name == "invoke" }) else owner
            },
            "no idea pin check" to { owner ->
                if (owner.type == stock.ideaPin.definingClass) owner.withMethods(owner.methods.filterNot { it.signature() == stock.ideaPin.signature() }) else owner
            },
        )
        for ((what, change) in changes) {
            val context = PatchContexts.of(ExtensionDex.classes() + original.map(change))
            assertThrows(what, PatchException::class.java) { context.asCurrent { longPressDelete(longPressMenu()) } }
            fun kept() = (DELETE_STUBS + OWN_PIN_STUB + CONFIRM_DELETE_STUB).map { name ->
                render(context.mutableClassDefBy(LONG_PRESS).methods.single { it.name == name }.implementation!!.instructions.toList())
            }
            val before = kept()
            longPressDownloadPatch.execute(context)
            assertFlag(context, "longPressDownload", 1)
            assertFlag(context, "longPressCopy", 1)
            assertFlag(context, "longPressDelete", 0)
            assertEquals(what, before, kept())
        }
    }

    /** View's button needs MAXIMIZE, Copy's COPY_TO_CLIPBOARD and Delete's TRASH_CAN. Each goes in or stays out by its own icon. */
    @Test
    fun `an icon set without one button's icon leaves that button out and still adds the rest`() {
        withoutIcon("MAXIMIZE", VIEW_STUBS, "longPressView", "longPressCopy")
        withoutIcon("COPY_TO_CLIPBOARD", COPY_STUBS, "longPressCopy", "longPressView")
        withoutIcon("TRASH_CAN", DELETE_STUBS + OWN_PIN_STUB + CONFIRM_DELETE_STUB, "longPressDelete", "longPressCopy")
    }

    private fun withoutIcon(name: String, stubs: List<String>, out: String, stays: String) {
        val original = read(Fixtures.declaredBuilds().first())
        val icon = PatchContexts.of(ExtensionDex.classes() + original).asCurrent { longPressMenu() }.icon
        val classes = original.map { owner ->
            if (owner.type != icon) owner
            else ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile, owner.annotations,
                owner.fields.filterNot { it.name == name }, owner.methods)
        }
        val context = PatchContexts.of(ExtensionDex.classes() + classes)
        fun written() = stubs.map { stub ->
            render(context.mutableClassDefBy(LONG_PRESS).methods.single { it.name == stub }.implementation!!.instructions.toList())
        }
        val before = written()
        longPressDownloadPatch.execute(context)
        assertFlag(context, "longPressMenu", 1)
        assertFlag(context, "longPressDownload", 1)
        assertFlag(context, out, 0)
        assertFlag(context, stays, 1)
        assertEquals(before, written())
    }

    /**
     * Keep the long-press menu open (#48) needs the menu's intercept to name its listener and one close
     * that takes a boolean. Without either the listener stays as it was, the switch stays out, and
     * the rest of the patch goes in.
     */
    @Test
    fun `a menu without its touch shape leaves Keep open out and still adds Download`() {
        val original = read(Fixtures.declaredBuilds().first())
        val stock = PatchContexts.of(ExtensionDex.classes() + original).asCurrent { longPressStays() }!!
        val shapes = listOf<(ClassDef) -> ClassDef>(
            { owner -> owner.withMethods(owner.methods.filterNot { it.name == "onInterceptTouchEvent" }) },
            { owner -> owner.withMethods(owner.methods + owner.methods.single { it.signature() == stock.close.signature() }.copy("hushSecondClose")) },
        )
        for (shape in shapes) {
            val classes = original.map { owner -> if (owner.type == CONTEXT_MENU) shape(owner) else owner }
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            assertNull(context.asCurrent { longPressStays() })
            fun kept() = (STAYS_STUBS.map { name -> context.mutableClassDefBy(LONG_PRESS).methods.single { it.name == name } } +
                context.asCurrent { mutable(stock.touch) }).map { render(it.implementation!!.instructions.toList()) }
            val before = kept()
            longPressDownloadPatch.execute(context)
            assertFlag(context, "longPressMenu", 1)
            assertFlag(context, "longPressDownload", 1)
            assertFlag(context, "longPressStays", 0)
            assertEquals(before, kept())
        }
    }

    /**
     * #69: Hide See more and See less and the list menu answer Pinterest's experiments in its one group
     * lookup. A build where that lookup changed keeps both switches out, and the rest still goes in.
     */
    @Test
    fun `a build without the experiment lookup leaves the two experiment switches out and still adds Download`() {
        val original = read(Fixtures.declaredBuilds().first())
        val classes = original.map { owner -> owner.withMethods(owner.methods.filterNot { EXPERIMENT_ACTIVATED in it.strings() }) }
        val context = PatchContexts.of(ExtensionDex.classes() + classes)
        longPressDownloadPatch.execute(context)
        assertFlag(context, "longPressMenu", 1)
        assertFlag(context, "longPressDownload", 1)
        assertFlag(context, "longPressChoices", 1)
        assertFlag(context, "longPressSeeMore", 0)
        assertFlag(context, "longPressList", 0)
    }

    @Test
    fun `a missing experiment switch status stub refuses before any edit`() {
        for (name in listOf("longPressSeeMore", "longPressList")) {
            refuses(extension = { classes ->
                classes.map { owner ->
                    if (owner.type != SETTINGS_STATUS) owner else owner.withMethods(owner.methods.filterNot { it.name == name })
                }
            }) { it }
        }
    }

    @Test
    fun `a missing Keep open stub or status stub refuses before any edit`() {
        for (name in STAYS_STUBS + "menuTouch") {
            refuses(message = "missing extension stub $name", extension = { classes ->
                classes.map { owner -> if (owner.type != LONG_PRESS) owner else owner.withMethods(owner.methods.filterNot { it.name == name }) }
            }) { it }
        }
        refuses(extension = { classes ->
            classes.map { owner ->
                if (owner.type != SETTINGS_STATUS) owner else owner.withMethods(owner.methods.filterNot { it.name == "longPressStays" })
            }
        }) { it }
    }

    @Test
    fun `a missing View, Copy or Delete stub or status stub refuses before any edit`() {
        for ((stub, status) in listOf("viewItem" to "longPressView", "copyItem" to "longPressCopy", CONFIRM_DELETE_STUB to "longPressDelete")) {
            refuses(message = "missing extension stub $stub", extension = { classes ->
                classes.map { owner -> if (owner.type != LONG_PRESS) owner else owner.withMethods(owner.methods.filterNot { it.name == stub }) }
            }) { it }
            refuses(extension = { classes ->
                classes.map { owner ->
                    if (owner.type != SETTINGS_STATUS) owner else owner.withMethods(owner.methods.filterNot { it.name == status })
                }
            }) { it }
        }
    }

    @Test
    fun `a missing choices status stub refuses before any edit`() {
        refuses(extension = { classes ->
            classes.map { owner ->
                if (owner.type != SETTINGS_STATUS) owner else owner.withMethods(owner.methods.filterNot { it.name == "longPressChoices" })
            }
        }) { it }
    }

    @Test
    fun `a menu with no void List method refuses before any edit`() {
        refuses { classes ->
            classes.map { owner -> if (owner.type != CONTEXT_MENU) owner else owner.withMethods(owner.methods.filterNot { it.isItemList() }) }
        }
    }

    @Test
    fun `a menu with two void List methods refuses before any edit`() {
        refuses { classes ->
            classes.map { owner ->
                if (owner.type != CONTEXT_MENU) return@map owner
                val list = owner.methods.single { it.isItemList() }
                owner.withMethods(owner.methods + list.copy("hushSecondList"))
            }
        }
    }

    @Test
    fun `a second button styler refuses before any edit`() {
        refuses { classes ->
            classes.map { owner ->
                val styler = owner.methods.firstOrNull { it.isStyler() } ?: return@map owner
                owner.withMethods(owner.methods + styler.copy("hushSecondStyler"))
            }
        }
    }

    @Test
    fun `a missing status stub refuses before any edit`() {
        refuses(extension = { classes ->
            classes.map { owner ->
                if (owner.type != SETTINGS_STATUS) owner else owner.withMethods(owner.methods.filterNot { it.name == "longPressMenu" })
            }
        }) { it }
    }

    @Test
    fun `a detach handler that no longer cancels its spring driver refuses before any edit`() {
        refuses(message = "no longer cancels its spring driver") { classes ->
            classes.map { owner ->
                if (owner.methods.none { method -> method.implementation?.instructions?.any { it.isJobCancel() } == true }) return@map owner
                owner.withMethods(owner.methods.map { method ->
                    val implementation = method.implementation ?: return@map method
                    if (implementation.instructions.none { it.isJobCancel() }) return@map method
                    // Same-size NOPs keep every branch offset and try range where it was.
                    ImmutableMethod(method.definingClass, method.name, method.parameters, method.returnType, method.accessFlags,
                        method.annotations, method.hiddenApiRestrictions, ImmutableMethodImplementation(implementation.registerCount,
                            implementation.instructions.flatMap { instruction ->
                                if (instruction.isJobCancel()) List(instruction.codeUnits) { ImmutableInstruction10x(Opcode.NOP) }
                                else listOf(instruction)
                            }, implementation.tryBlocks, null))
                })
            }
        }
    }

    private fun refuses(
        extension: (List<ClassDef>) -> List<ClassDef> = { it },
        message: String? = null,
        host: (List<ClassDef>) -> List<ClassDef>,
    ) {
        val classes = host(read(Fixtures.declaredBuilds().first()))
        val context = PatchContexts.of(extension(ExtensionDex.classes()) + classes)
        val watched = classes.map { it.type } + LONG_PRESS + SETTINGS_STATUS
        val before = snapshot(context, watched)
        val refusal = assertThrows(PatchException::class.java) { longPressDownloadPatch.execute(context) }
        if (message != null) assertTrue(refusal.message, refusal.message.orEmpty().contains(message))
        assertEquals(before, snapshot(context, watched))
    }

    private fun snapshot(context: TestPatchContext, types: List<String>): Map<String, List<String>> = types.associateWith { type ->
        context.mutableClassDefBy(type).methods.map { "${it.signature()} ${render(it.implementation?.instructions?.toList().orEmpty())}" }.sorted()
    }

    private fun assertFlag(context: TestPatchContext, name: String, expected: Int) {
        val instructions = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == name }.implementation!!.instructions.toList()
        assertEquals(Opcode.CONST_4, instructions[0].opcode)
        assertEquals(name, expected, (instructions[0] as NarrowLiteralInstruction).narrowLiteral)
    }

    private companion object {
        val builds = mutableMapOf<File, List<ClassDef>>()

        fun read(build: File): List<ClassDef> = builds.getOrPut(build) {
            val wanted = mutableMapOf<String, ClassDef>()
            FixtureDex.forEach(build) { dex ->
                for (owner in dex.classes) {
                    if (owner.type == CONTEXT_MENU || owner.type == PIN_MENU || owner.type == CONTEXT_MENU_ITEM ||
                        owner.isStrings() || owner.methods.any { it.isCandidate() || it.isComposeCandidate() || it.isExperimentCandidate() || it.namesDeleteTitle() }) {
                        wanted[owner.type] = ImmutableClassDef.of(owner)
                    }
                }
            }
            // The show event, the pin and the button icon, then the pin's interfaces, the id's owner.
            val menu = wanted.getValue(CONTEXT_MENU)
            val pin = wanted.getValue(PIN_MENU).fields.single { it.name == "pin" }.type
            val events = menu.methods.flatMap { it.parameterTypes.map(CharSequence::toString) }
                .filter { it.startsWith("L") && !it.startsWith("Ljava/") && !it.startsWith("Landroid/") }
            val icons = wanted.values.flatMap { it.methods }.filter { it.name == "<init>" && it.parameterTypes.size == 4 }
                .map { it.parameterTypes[0].toString() }
            // The ids class the menu's hover test reads the Search image button's id from.
            val ids = menu.methods.flatMap { it.implementation?.instructions?.toList().orEmpty() }.filter { it.opcode == Opcode.SGET }
                .map { (it as ReferenceInstruction).reference as FieldReference }.filter { it.name == SEARCH_ID }.map { it.definingClass }
            wanted += FixtureDex.classes(build, (events + icons + pin + ids).toSet() - wanted.keys)
            wanted += FixtureDex.classes(build, wanted.getValue(pin).interfaces.toSet() - wanted.keys)
            // What the newer menu's dispatcher takes and the classes of the list builders it calls.
            val dispatchers = wanted.values.flatMap { it.methods }.filter { LONG_PRESS_V2_FLAG in it.strings() }
            wanted += FixtureDex.classes(build, dispatchers.flatMap { method ->
                method.parameterTypes.map(CharSequence::toString) + method.implementation!!.instructions.mapNotNull {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { call -> call.returnType == "Ljava/util/ArrayList;" }?.definingClass
                }
            }.filter { it.startsWith("L") }.toSet() - wanted.keys)
            // The pair the newer menu's option answers with its icon and label.
            wanted += FixtureDex.classes(build, setOf("Lkotlin/Pair;") - wanted.keys)
            // The button's own superclasses, where its detached mark and spring driver live.
            var parent = wanted.getValue(CONTEXT_MENU_ITEM).superclass
            while (parent != null && parent !in wanted && !parent.startsWith("Landroid/") && !parent.startsWith("Ljava/")) {
                wanted += FixtureDex.classes(build, setOf(parent))
                parent = wanted[parent]?.superclass
            }
            deleteParts(build, wanted, pin)
            wanted.values.toList()
        }

        /** Every click that words the alert before a pin is deleted. Pinterest has two edit screens. */
        fun Method.namesDeleteTitle() = name == "onClick" && implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == DELETE_TITLE
        } == true

        /** The one that builds the alert itself. The other hands the words to its screen's presenter. */
        fun Method.isDeleteClick() = namesDeleteTitle() && implementation!!.instructions.any {
            it.opcode == Opcode.IPUT_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).type == "Lkotlin/jvm/functions/Function1;"
        }

        /**
         * What Pinterest's delete is made of: everything its click names, the owner check and the signed-in
         * account behind it, and the constructor that hands the edit screen its parts.
         */
        private fun deleteParts(build: File, wanted: MutableMap<String, ClassDef>, pin: String) {
            fun load(types: Collection<String>) {
                wanted += FixtureDex.classes(build, types.filter { it.startsWith("L") && !it.startsWith("Ljava/") && !it.startsWith("Landroid/") }.toSet() - wanted.keys)
            }
            fun Instruction.named(): List<String> = when (val target = (this as? ReferenceInstruction)?.reference) {
                is FieldReference -> listOf(target.definingClass, target.type)
                is MethodReference -> target.parameterTypes.map(CharSequence::toString) + target.definingClass + target.returnType
                is TypeReference -> listOf(target.type)
                else -> emptyList()
            }
            fun Method.code() = implementation?.instructions?.toList().orEmpty()
            val click = wanted.values.flatMap { it.methods }.single { it.isDeleteClick() }
            load(click.code().flatMap { it.named() })
            fun Method.asksAboutPin() = returnType == "Z" && parameterTypes.map(CharSequence::toString) == listOf(pin)
            val asked = click.code().mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .filter { it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf(pin) }.map { it.definingClass }.distinct()
            val checks = asked.flatMap { wanted.getValue(it).methods }.filter { it.asksAboutPin() }
            load(checks.flatMap { it.code() }.mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference) }
                .filter { it.parameterTypes.isEmpty() }.map { it.definingClass })
            val accounts = checks.flatMap { it.code() }.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .filter { it.parameterTypes.isEmpty() }.distinctBy { it.signature() }
                .mapNotNull { call -> wanted[call.definingClass]?.methods?.singleOrNull { it.signature() == call.signature() } }
                .filter { AccessFlags.STATIC.isSet(it.accessFlags) }
            load(accounts.flatMap { it.code() }.flatMap { it.named() })
            val screens = click.code().mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }.filter { it.type == pin }
                .map { it.definingClass }.toSet()
            for (screen in screens) {
                var parent: String? = screen
                while (parent != null && !parent.startsWith("Landroid")) {
                    load(listOf(parent))
                    val owner = wanted[parent] ?: break
                    for (code in owner.methods.map { it.code() }) for (at in code.indices) {
                        val kept = (code[at] as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                        if (code[at].opcode == Opcode.IPUT_OBJECT && kept.definingClass == screen) {
                            load(code.subList(maxOf(0, at - 4), at + 1).flatMap { it.named() })
                        }
                    }
                    parent = owner.superclass
                }
            }
        }

        /** The same sweep the patch makes over every class, widened so nothing it could pick is missed. */
        private fun Method.isCandidate(): Boolean {
            val static = AccessFlags.STATIC.isSet(accessFlags)
            return when {
                name == "toString" -> strings().any { it.startsWith(MENU_BUTTON_MODEL) }
                static && returnType == CONTEXT_MENU_ITEM -> true
                isStyler() -> true
                name == "onTouch" -> isMenuTouch()
                else -> false
            }
        }

        /** The newer menu's option types, its dispatcher and the effect that reads which option was tapped. */
        private fun Method.isComposeCandidate() = name == "iconAndLabel" || LONG_PRESS_V2_FLAG in strings() ||
            name == "invokeSuspend" && implementation?.instructions?.any { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == "REPIN" } == true

        /** Pinterest's experiment group lookup and every reader of the See more and See less experiment (#69). */
        private fun Method.isExperimentCandidate() = strings().let { EXPERIMENT_ACTIVATED in it || SEE_MORE_EXPERIMENT in it }

        private fun ClassDef.isStrings(): Boolean {
            val names = staticFields.filter { it.type == "I" }.map { it.name }
            return DOWNLOAD_LABEL in names && MENU_LABEL in names
        }

        fun Method.isStyler() = AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" &&
            parameterTypes.map(CharSequence::toString) == listOf(CONTEXT_MENU_ITEM) &&
            implementation?.instructions?.any { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == BUTTON_STYLE_COLOR } == true

        /** A touch handler that asks the menu which button is under the finger. */
        fun Method.isMenuTouch() = name == "onTouch" && implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { call ->
                call.definingClass == CONTEXT_MENU && call.returnType == CONTEXT_MENU_ITEM
            } == true
        } == true

        fun Method.isItemList() = returnType == "V" && parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;") &&
            !AccessFlags.STATIC.isSet(accessFlags)

        private fun Method.strings(): List<String> = implementation?.instructions?.mapNotNull {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
        }.orEmpty()

        /** A call to a coroutine Job's cancel(CancellationException), what the detach handler stops the springs with. */
        fun Instruction.isJobCancel() = ((this as? ReferenceInstruction)?.reference as? MethodReference)?.let {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/concurrent/CancellationException;")
        } == true

        fun Method.copy(name: String) = ImmutableMethod(
            definingClass, name, parameters, returnType, accessFlags, annotations, hiddenApiRestrictions, implementation,
        )

        fun ClassDef.withMethods(methods: Iterable<Method>) =
            ImmutableClassDef(type, accessFlags, superclass, interfaces, sourceFile, annotations, fields, methods)

        fun Method.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
        fun MethodReference.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

        fun references(method: Method): List<String> =
            method.implementation?.instructions?.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }.orEmpty()

        /**
         * Opcodes and references, without the alignment nop the builder moves when a payload shifts, and
         * with a goto the builder widened because code went in between it and its target read as a goto.
         */
        fun render(instructions: List<Instruction>): List<String> =
            instructions.filter { it.opcode != Opcode.NOP }.map { "${kind(it.opcode)} ${(it as? ReferenceInstruction)?.reference ?: ""}" }

        private fun kind(opcode: Opcode) = if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode

        private val TABLES = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA)

        /** Where each branch of a method read from the dex lands, by instruction index. A switch's own offset names its table, so it's left out. */
        fun landings(code: List<Instruction>): List<Pair<Int, Int>> {
            val addresses = code.runningFold(0) { at, instruction -> at + instruction.codeUnits }
            val index = addresses.withIndex().associate { (at, address) -> address to at }
            return code.indices.mapNotNull { at ->
                val branch = code[at] as? OffsetInstruction ?: return@mapNotNull null
                if (branch.opcode in TABLES) null else at to index.getValue(addresses[at] + branch.codeOffset)
            }
        }

        /** [landings] for a method being patched, whose labels moved with what went in. */
        fun builderLandings(code: List<Instruction>): List<Pair<Int, Int>> = code.indices.mapNotNull { at ->
            val branch = code[at] as? BuilderOffsetInstruction ?: return@mapNotNull null
            if (branch.opcode in TABLES) null else at to branch.target.location.index
        }

        /** Where stock instruction [index] sits once six went in after the cast at [cast]. */
        fun moved(index: Int, cast: Int) = if (index > cast) index + 6 else index
    }
}
