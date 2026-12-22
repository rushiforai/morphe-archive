/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.TestPatchContext
import app.morphe.execute
import app.morphe.patches.pinterest.misc.extension.PatchLogCapture
import app.morphe.patches.pinterest.misc.extension.SETTINGS_STATUS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/**
 * Hide Creator Hub and board suggestions (#62), a second switch in Hide header buttons, in each
 * declared APK. The Creator Hub button and the card are found by their resource names, so a build
 * that renames either fails here instead of shipping the switch with nothing behind it.
 */
@Category(FixtureTests::class)
class CreatorHubFixtureTest {
    @Test
    fun `each declared APK hands the Creator Hub button and the board suggestions card to the extension`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = slice(build)
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val add = context.asCurrent { creatorHubAdd("test") }
            val before = original(classes, add.method)
            val wasAdd = before.instructions()[add.index] as FiveRegisterInstruction
            val cardType = context.asCurrent { boardSuggestionsCard("test") }.type
            val wasCard = classes.single { it.type == cardType }
            val warnings = PatchLogCapture.warnings { hideHeaderButtonsPatch.execute(context) }
            assertEquals("${build.name}: $warnings", emptyList<String>(), warnings)
            for (name in listOf("hideHeaderButtons", "headerButtons", "creatorHub")) {
                assertEquals("${build.name}: $name", 1, flag(context, name))
            }

            // The button's add becomes the hook on the same list and button, and nothing else moves.
            val body = context.mutable(before).implementation!!.instructions.toList()
            val hook = body[add.index]
            assertEquals(build.name, Opcode.INVOKE_STATIC, hook.opcode)
            assertEquals(build.name, CREATOR_HUB_HOOK, (hook as ReferenceInstruction).reference.toString())
            assertEquals("${build.name}: the list, then the button", listOf(wasAdd.registerC, wasAdd.registerD),
                (hook as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD) })
            assertEquals(build.name, 2, hook.registerCount)
            assertEquals("${build.name}: one call swapped for another", before.instructions().map { it.opcode }
                .toMutableList().also { it[add.index] = Opcode.INVOKE_STATIC }, body.map { it.opcode })
            assertEquals("${build.name}: the add was the Creator Hub button's", "add",
                ((wasAdd as ReferenceInstruction).reference as MethodReference).name)

            // The card asks the extension first in setVisibility and for both sizes in onMeasure.
            val card = context.mutableClassDefBy(cardType)
            for ((name, hooks) in listOf("setVisibility" to listOf("boardSuggestionsVisibility"),
                    "onMeasure" to listOf("boardSuggestionsMeasureSpec", "boardSuggestionsMeasureSpec"))) {
                val method = card.methods.single { it.name == name && it.returnType == "V" }
                val start = method.instructions().take(hooks.size * 2)
                assertEquals("${build.name}: the card's $name starts with the hooks",
                    hooks.flatMap { listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT) }, start.map { it.opcode })
                assertEquals(build.name, hooks.map { "$UI_HOOKS->$it(I)I" },
                    start.filter { it.opcode == Opcode.INVOKE_STATIC_RANGE }.map { (it as ReferenceInstruction).reference.toString() })
                val own = wasCard.methods.singleOrNull { it.name == name && it.returnType == "V" }
                if (own != null) {
                    assertEquals("${build.name}: the card's own $name still runs", own.instructions().map { it.opcode },
                        method.instructions().drop(hooks.size * 2).map { it.opcode })
                } else {
                    val call = method.instructions().first { it.opcode == Opcode.INVOKE_SUPER_RANGE } as ReferenceInstruction
                    assertEquals("${build.name}: the card still runs its superclass's $name", wasCard.superclass,
                        (call.reference as MethodReference).definingClass)
                }
            }
        }
    }

    @Test
    fun `a build without the card or the button keeps Hide header buttons and changes neither`() {
        val build = Fixtures.declaredBuilds().last()
        val classes = slice(build)
        val probe = PatchContexts.of(ExtensionDex.classes() + classes)
        val builder = probe.asCurrent { creatorHubAdd("test") }.method.definingClass
        val card = probe.asCurrent { boardSuggestionsCard("test") }.type
        for (missing in listOf(card, builder)) {
            val kept = classes.filter { it.type != missing }
            val context = PatchContexts.of(ExtensionDex.classes() + kept)
            val warnings = PatchLogCapture.warnings { hideHeaderButtonsPatch.execute(context) }
            assertEquals("without $missing: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), "Creator Hub and board suggestions left out" in warnings.single())
            assertEquals("without $missing", 1, flag(context, "hideHeaderButtons"))
            assertEquals("without $missing", 1, flag(context, "headerButtons"))
            assertEquals("without $missing", 0, flag(context, "creatorHub"))
            for (owner in kept.filter { it.type == builder || it.type == card }) {
                val patched = context.mutableClassDefBy(owner.type)
                assertEquals("without $missing, ${owner.type} gained a method", owner.methods.count(), patched.methods.size)
                for (method in owner.methods.filter { it.implementation != null }) {
                    assertEquals("without $missing, ${owner.type}->${method.name} changed", method.instructions().map { it.opcode },
                        context.mutable(method).implementation!!.instructions.map { it.opcode })
                }
            }
        }
    }

    private fun flag(context: TestPatchContext, name: String) =
        (context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == name }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private fun original(classes: List<ClassDef>, method: Method) = classes.single { it.type == method.definingClass }.methods.single {
        it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
    }

    private companion object {
        val slices = mutableMapOf<File, List<ClassDef>>()

        /**
         * The header bar, the class building your profile's row of buttons, the board suggestions
         * card and the card's superclasses as far as the APK carries them.
         */
        fun slice(build: File) = slices.getOrPut(build) {
            val found = FixtureDex.classesWhere(build, { true }) { method ->
                method.fields().any { it.name == CREATOR_HUB_TEXT } ||
                    method.name == "<init>" && method.fields().any { it.name == BOARD_SUGGESTIONS_LAYOUT }
            }.associateBy { it.type }.toMutableMap()
            found += FixtureDex.classes(build, setOf(HEADER_BAR) - found.keys)
            var wanted = found.values.mapNotNull { it.superclass }.toSet() - found.keys
            while (wanted.isNotEmpty()) {
                val loaded = FixtureDex.classes(build, wanted)
                found += loaded
                wanted = loaded.values.mapNotNull { it.superclass }.toSet() - found.keys
            }
            found.values.toList()
        }
    }
}
