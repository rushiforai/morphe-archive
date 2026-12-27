package com.turboready.overlay

import com.turboready.core.ConnStatus
import com.turboready.core.CooldownState
import com.turboready.core.LiveState
import com.turboready.data.AppSettings
import com.turboready.data.MAX_PILL_ITEMS
import com.turboready.data.PillItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BadgeModelsTest {
    private val live = LiveState(status = ConnStatus.DEMO, displayTemp = 85.0)

    @Test fun keepsChosenOrder() {
        val s = AppSettings(pillItems = listOf(PillItem.RPM, PillItem.OIL, PillItem.SPEED))
        val cells = BadgeModels.build(live, s).cells.map { it.item }
        assertEquals(listOf(PillItem.RPM, PillItem.OIL, PillItem.SPEED), cells)
    }

    @Test fun neverMoreThanFive() {
        val s = AppSettings(pillItems = PillItem.entries.toList())
        assertTrue(BadgeModels.build(live, s).cells.size <= MAX_PILL_ITEMS)
        val cd = live.copy(cooldown = CooldownState.Running(40, 60, 0.5))
        assertTrue(BadgeModels.build(cd, s.copy(pillItems = PillItem.entries.filter { it != PillItem.TURBO })).cells.size <= MAX_PILL_ITEMS)
    }

    @Test fun cooldownPutsTurboFirstWhenMissing() {
        val s = AppSettings(pillItems = listOf(PillItem.TEMP, PillItem.RPM))
        val cd = live.copy(cooldown = CooldownState.Running(40, 60, 0.5))
        val cells = BadgeModels.build(cd, s).cells
        assertEquals(PillItem.TURBO, cells.first().item)
        assertEquals("40", cells.first().value)
    }

    @Test fun cooldownShowsCountdownInPlaceWhenPresent() {
        val s = AppSettings(pillItems = listOf(PillItem.TEMP, PillItem.TURBO))
        val cd = live.copy(cooldown = CooldownState.Running(12, 60, 0.5))
        val cells = BadgeModels.build(cd, s).cells
        assertEquals(listOf(PillItem.TEMP, PillItem.TURBO), cells.map { it.item })
        assertEquals("12", cells[1].value)
    }
}
