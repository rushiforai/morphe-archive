/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ads

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import org.junit.Assert.*
import org.junit.Test
import org.junit.experimental.categories.Category

@Category(FixtureTests::class)
class ShoppingFixtureTest {
    @Test fun `each declared build retains shoppable pins featured boards and typed shopping stories`() {
        for (build in Fixtures.declaredBuilds()) {
            var shoppable = false
            var featured = false
            var spotlight = false
            val spotlightEnums = mutableSetOf<String>()
            val storyTypes = mutableSetOf<String>()
            val featuredTypes = mutableSetOf<String>()
            val sponsoredTypes = mutableSetOf<String>()
            FixtureDex.forEach(build) { dex ->
                // Every class with JSON names: 14.46.0 moved the models out of com/pinterest/api/model.
                dex.classes.filter { model -> model.fields.any { it.json() != null } }.forEach { model ->
                    val json = model.fields.associateBy { it.json() }
                    if ("ai_disclosures" in json && json["is_shoppable"]?.type == "Ljava/lang/Boolean;") shoppable = true
                    json["featured_board_metadata"]?.let {
                        featured = true
                        featuredTypes += it.type
                    }
                    if (json["is_sponsored_content"]?.type == "Ljava/lang/Boolean;") sponsoredTypes += model.type
                    if (model.fields.any { it.name == "SHOPPING_SPOTLIGHT" && it.json() == "shopping_spotlight" }) {
                        spotlight = true
                        if (model.superclass == "Ljava/lang/Enum;") spotlightEnums += model.type
                    }
                    json["story_type"]?.let { storyTypes += it.type }
                }
            }
            assertTrue("${build.name}: no shoppable pin label", shoppable)
            assertTrue("${build.name}: no featured board metadata", featured)
            assertTrue("${build.name}: no typed shopping spotlight", spotlight)
            // Hide ads reads this flag inside the board's metadata (Ads.isSponsoredBoard).
            assertTrue("${build.name}: featured board metadata has no sponsored flag ($featuredTypes)",
                featuredTypes.any { it in sponsoredTypes })
            // Hide ads reads this enum's constant name (Ads.isSpotlight), not just the JSON text.
            assertTrue("${build.name}: no story_type field typed as the spotlight enum ($storyTypes)",
                storyTypes.any { it in spotlightEnums })
        }
    }

    private fun Method.loads(literal: String) = implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == literal
    } == true

    /**
     * Home's extra tabs come in one class with one constructor, which hands them to the extension
     * before it keeps them. The tabs are read by their JSON name, and Pinterest still has a tab type
     * for the Deal Board, so the switch has something to match. Without the class nothing goes in.
     */
    @Test fun `each declared build hands Home's tabs over before it keeps them`() {
        for (build in Fixtures.declaredBuilds()) {
            val answers = mutableListOf<ClassDef>()
            val typed = mutableListOf<String>()
            var dealBoards = 0
            FixtureDex.forEach(build) { dex ->
                for (model in dex.classes) {
                    if (model.methods.any { it.name == "toString" && it.loads(HOME_TABS_ANSWER) }) answers += ImmutableClassDef.of(model)
                    if (model.fields.any { it.json() == "tab_type" && it.type == "Ljava/lang/String;" }) typed += model.type
                    dealBoards += model.methods.count { it.loads("deal_ads_board") }
                }
            }
            assertEquals("${build.name}: classes describing themselves as Home's tabs", 1, answers.size)
            assertTrue("${build.name}: no model with a String tab_type", typed.isNotEmpty())
            assertTrue("${build.name}: nothing names the Deal Board's tab type", dealBoards > 0)
            val context = PatchContexts.of(ExtensionDex.classes() + answers)
            context.asCurrent { installDealBoardTab() }
            val stock = answers.single().methods.single { it.name == "<init>" }
            val body = context.mutable(stock).implementation!!.instructions.toList()
            val tabs = stock.implementation!!.registerCount - stock.parameterTypes.size
            assertEquals(build.name, DEAL_BOARD_HOOK, (body[0] as ReferenceInstruction).reference.toString())
            assertEquals("${build.name}: the hook takes the tabs", tabs, (body[0] as Instruction3rc).startRegister)
            assertEquals(build.name, Opcode.MOVE_RESULT_OBJECT, body[1].opcode)
            assertEquals("${build.name}: and its answer is what's kept", tabs, (body[1] as OneRegisterInstruction).registerA)
            assertEquals(build.name, stock.implementation!!.instructions.map { it.opcode }, body.drop(2).map { it.opcode })
            val without = PatchContexts.of(ExtensionDex.classes())
            assertThrows(PatchException::class.java) { without.asCurrent { installDealBoardTab() } }
        }
    }
}
