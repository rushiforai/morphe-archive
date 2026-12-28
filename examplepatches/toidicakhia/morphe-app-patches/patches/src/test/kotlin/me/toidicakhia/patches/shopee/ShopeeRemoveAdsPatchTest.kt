/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.shopee

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ShopeeRemoveAdsPatchTest {
    private fun instructionOffsets(insns: List<Instruction>): Pair<IntArray, Map<Int, Int>> {
        val offsets = IntArray(insns.size + 1)
        val offsetToIndex = HashMap<Int, Int>(insns.size * 2)
        for (i in insns.indices) {
            offsetToIndex[offsets[i]] = i
            offsets[i + 1] = offsets[i] + insns[i].codeUnits
        }
        return offsets to offsetToIndex
    }

    private fun branchTargetIndex(
        insns: List<Instruction>,
        offsets: IntArray,
        offsetToIndex: Map<Int, Int>,
        branchIdx: Int,
    ): Int {
        val branch = insns[branchIdx] as OffsetInstruction
        return assertNotNull(
            offsetToIndex[offsets[branchIdx] + branch.codeOffset],
            "Branch at index $branchIdx did not resolve to an instruction offset",
        )
    }

    private fun stringConstIndices(insns: List<Instruction>, literal: String): List<Int> = insns.indices.filter { i ->
        ((insns[i] as? ReferenceInstruction)?.reference as? StringReference)?.string == literal
    }

    private fun findMethodCall(
        insns: List<Instruction>,
        definingClass: String,
        name: String,
        startIndex: Int = 0,
    ): Int = (startIndex until insns.size).firstOrNull { i ->
        val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == definingClass && ref.name == name
    } ?: error("Missing call to $definingClass->$name starting at $startIndex")

    @Test
    fun `patch metadata targets Shopee VN and PH and is enabled by default`() {
        assertEquals("Remove ads", shopeeRemoveAdsPatch.name)
        assertTrue(shopeeRemoveAdsPatch.default)
        assertNotNull(shopeeRemoveAdsPatch.description)
        val packages = shopeeRemoveAdsPatch.compatibility.orEmpty().map { it.packageName }.toSet()
        assertEquals(setOf("com.shopee.vn", "com.shopee.ph"), packages)
    }

    @Test
    fun `home feed filter skips null elements, top-level isAds, and nested data isAds`() {
        val method = buildStaticFilterHelper(
            "Lcom/shopee/app/biz/home/js/handler/d;",
            "filterShopeeAds",
            HOME_FEED_FILTER_SMALI,
        )
        val insns = method.implementation!!.instructions
        val (offsets, offsetToIndex) = instructionOffsets(insns)

        val putIdx = findMethodCall(insns, "Lorg/json/JSONArray;", "put")
        val nextIdx = putIdx + 1
        assertEquals(Opcode.ADD_INT_LIT8, insns[nextIdx].opcode)

        // Null input returns p0 (v7) unchanged.
        assertEquals(Opcode.IF_EQZ, insns[0].opcode)
        assertEquals(7, (insns[0] as OneRegisterInstruction).registerA)
        val nullTarget = branchTargetIndex(insns, offsets, offsetToIndex, 0)
        assertEquals(Opcode.RETURN_OBJECT, insns[nullTarget].opcode)
        assertEquals(7, (insns[nullTarget] as OneRegisterInstruction).registerA)

        // Null element check: optJSONObject(i) -> move-result-object v3 -> if-eqz v3, :next.
        val elemCallIdx = findMethodCall(insns, "Lorg/json/JSONArray;", "optJSONObject")
        val elemBranchIdx = elemCallIdx + 2
        assertEquals(Opcode.IF_EQZ, insns[elemBranchIdx].opcode)
        assertEquals(3, (insns[elemBranchIdx] as OneRegisterInstruction).registerA)
        assertEquals(nextIdx, branchTargetIndex(insns, offsets, offsetToIndex, elemBranchIdx))

        // Top-level isAds and nested data.isAds checks both skip to :next when true (non-zero).
        val isAdsConstIndices = stringConstIndices(insns, "isAds")
        assertEquals(2, isAdsConstIndices.size)
        for (constIdx in isAdsConstIndices) {
            val optBoolIdx = findMethodCall(insns, "Lorg/json/JSONObject;", "optBoolean", constIdx)
            val branchIdx = optBoolIdx + 2
            assertEquals(Opcode.IF_NEZ, insns[branchIdx].opcode)
            assertEquals(6, (insns[branchIdx] as OneRegisterInstruction).registerA)
            assertEquals(nextIdx, branchTargetIndex(insns, offsets, offsetToIndex, branchIdx))
        }

        // Missing data object jumps to :keep (the JSONArray.put call).
        val dataConstIdx = stringConstIndices(insns, "data").single()
        val dataCallIdx = findMethodCall(insns, "Lorg/json/JSONObject;", "optJSONObject", dataConstIdx)
        val dataBranchIdx = dataCallIdx + 2
        assertEquals(Opcode.IF_EQZ, insns[dataBranchIdx].opcode)
        assertEquals(4, (insns[dataBranchIdx] as OneRegisterInstruction).registerA)
        assertEquals(putIdx, branchTargetIndex(insns, offsets, offsetToIndex, dataBranchIdx))
    }

    @Test
    fun `live items filter skips null elements and entries with ads_reason`() {
        val method = buildStaticFilterHelper(
            "Lcom/shopee/app/biz/home/ui/home/native_home/ShopeeLiveMappingRules;",
            "filterShopeeLiveAds",
            LIVE_ITEMS_FILTER_SMALI,
        )
        val insns = method.implementation!!.instructions
        val (offsets, offsetToIndex) = instructionOffsets(insns)

        val putIdx = findMethodCall(insns, "Lorg/json/JSONArray;", "put")
        val nextIdx = putIdx + 1
        assertEquals(Opcode.ADD_INT_LIT8, insns[nextIdx].opcode)

        // Null input returns p0 (v7) unchanged.
        assertEquals(Opcode.IF_EQZ, insns[0].opcode)
        assertEquals(7, (insns[0] as OneRegisterInstruction).registerA)
        val nullTarget = branchTargetIndex(insns, offsets, offsetToIndex, 0)
        assertEquals(Opcode.RETURN_OBJECT, insns[nullTarget].opcode)
        assertEquals(7, (insns[nullTarget] as OneRegisterInstruction).registerA)

        // Null element check: optJSONObject(i) -> move-result-object v3 -> if-eqz v3, :next.
        val elemCallIdx = findMethodCall(insns, "Lorg/json/JSONArray;", "optJSONObject")
        val elemBranchIdx = elemCallIdx + 2
        assertEquals(Opcode.IF_EQZ, insns[elemBranchIdx].opcode)
        assertEquals(3, (insns[elemBranchIdx] as OneRegisterInstruction).registerA)
        assertEquals(nextIdx, branchTargetIndex(insns, offsets, offsetToIndex, elemBranchIdx))

        // Non-null ads_reason skips to :next.
        val adsReasonConstIdx = stringConstIndices(insns, "ads_reason").single()
        val adsReasonCallIdx = findMethodCall(insns, "Lorg/json/JSONObject;", "optJSONObject", adsReasonConstIdx)
        val adsReasonBranchIdx = adsReasonCallIdx + 2
        assertEquals(Opcode.IF_NEZ, insns[adsReasonBranchIdx].opcode)
        assertEquals(4, (insns[adsReasonBranchIdx] as OneRegisterInstruction).registerA)
        assertEquals(nextIdx, branchTargetIndex(insns, offsets, offsetToIndex, adsReasonBranchIdx))
        assertEquals(putIdx, adsReasonBranchIdx + 1)
    }
}
