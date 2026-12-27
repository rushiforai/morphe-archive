package com.turboready.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CooldownTest {
    private fun drive(l: CooldownLogic, from: Long, secs: Int, rpm: Int, speed: Int, load: Int): Long {
        var t = from
        repeat(secs * 4) { t += 250; l.update(t, rpm, speed, load) }
        return t
    }

    @Test fun calmDriveNoCountdown() {
        val l = CooldownLogic()
        var t = drive(l, 0, 120, 2000, 60, 40)
        t = drive(l, t, 10, 800, 0, 15)
        assertEquals(CooldownState.Idle, l.state)
    }

    @Test fun hardDriveThenStopStartsCountdownAndFinishes() {
        val l = CooldownLogic()
        var t = drive(l, 0, 200, 4500, 180, 100) // dlho a naplno -> skóre 1
        t = drive(l, t, 3, 800, 0, 15)
        val s = l.state
        assertTrue(s is CooldownState.Running)
        assertEquals(90, (s as CooldownState.Running).totalSec)
        t = drive(l, t, 95, 800, 0, 15)
        assertTrue(l.state is CooldownState.Done)
        // po dokončení sa história zmaže -> ďalšie zastavenie bez odpočtu
        t = drive(l, t, 25, 800, 0, 15)
        assertEquals(CooldownState.Idle, l.state)
    }

    @Test fun lightLoadGivesShortCountdown() {
        val l = CooldownLogic()
        var t = drive(l, 0, 12, 3600, 100, 50) // 12 s mierne nad prahom otáčok
        t = drive(l, t, 3, 800, 0, 10)
        val s = l.state as CooldownState.Running
        assertTrue("total=${s.totalSec}", s.totalSec in 30..40)
    }

    @Test fun drivingAwayCancels() {
        val l = CooldownLogic()
        var t = drive(l, 0, 60, 4000, 160, 90)
        t = drive(l, t, 3, 800, 0, 15)
        assertTrue(l.state is CooldownState.Running)
        drive(l, t, 2, 1500, 20, 30)
        assertEquals(CooldownState.Idle, l.state)
    }

    @Test fun oldHardDrivingFallsOutOfWindow() {
        val l = CooldownLogic()
        var t = drive(l, 0, 60, 4000, 160, 90)
        t = drive(l, t, 320, 1800, 50, 30) // 5+ min pokojne
        t = drive(l, t, 3, 800, 0, 15)
        assertEquals(CooldownState.Idle, l.state)
    }

    @Test fun demoProducesFullCycle() {
        val sim = DemoSimulator(0)
        val l = CooldownLogic()
        var sawRun = false; var sawDone = false; var sawReady = false
        var t = 0L
        while (t < 270_000) {
            t += 250
            val s = sim.sample(t)
            when (l.update(t, s.rpm, s.speed, s.load)) {
                is CooldownState.Running -> sawRun = true
                is CooldownState.Done -> sawDone = true
                else -> {}
            }
            if (tempLevel(s.oilTemp, 60, 80) == TempLevel.READY) sawReady = true
        }
        assertTrue(sawRun); assertTrue(sawDone); assertTrue(sawReady)
    }
}
