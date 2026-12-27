package com.turboready.core

import kotlin.math.ceil
import kotlin.math.roundToInt

data class CooldownConfig(
    val loadThreshold: Int = 70,
    val rpmThreshold: Int = 3500,
    val speedThreshold: Int = 150,
    val windowSec: Int = 300,
    val minSec: Int = 30,
    val maxSec: Int = 90,
    /** Minimálny počet "vážených" sekúnd ostrej jazdy, aby sa odpočet vôbec spustil. */
    val minHardSec: Int = 10,
    /** Vážené sekundy ostrej jazdy, pri ktorých je skóre 100 % (= maxSec). */
    val fullHardSec: Int = 120,
    val idleRpmMax: Int = 1300,
    val stopConfirmMs: Long = 2000,
    val doneShowMs: Long = 20_000,
)

sealed class CooldownState {
    data object Idle : CooldownState()
    data class Running(val remainingSec: Int, val totalSec: Int, val score: Double) : CooldownState()
    data class Done(val atMs: Long) : CooldownState()
}

/**
 * Sleduje ostrú jazdu v kĺzavom okne a po zastavení spustí odpočet chladenia turba.
 * Každá vzorka nad prahom sa váži 1.0–2.0 podľa toho, o koľko prah prekročila.
 */
class CooldownLogic(var config: CooldownConfig = CooldownConfig()) {

    private class Sample(val t: Long, val weighted: Double)

    private val samples = ArrayDeque<Sample>()
    private var lastSampleT = -1L
    private var stopSince = -1L
    private var endAt = 0L

    var state: CooldownState = CooldownState.Idle
        private set

    fun reset() {
        samples.clear()
        lastSampleT = -1
        stopSince = -1
        state = CooldownState.Idle
    }

    /** Pri strate dát (auto vypnuté / odpojené): zruš bežiaci odpočet, históriu nechaj. */
    fun dataLost() {
        lastSampleT = -1
        stopSince = -1
        if (state !is CooldownState.Idle) state = CooldownState.Idle
    }

    fun weightedHardSeconds(now: Long): Double {
        prune(now)
        return samples.sumOf { it.weighted }
    }

    fun score(now: Long): Double = (weightedHardSeconds(now) / config.fullHardSec.coerceAtLeast(1)).coerceIn(0.0, 1.0)

    fun qualifies(now: Long): Boolean = weightedHardSeconds(now) >= config.minHardSec

    fun durationFor(score: Double): Int =
        (config.minSec + (config.maxSec - config.minSec) * score.coerceIn(0.0, 1.0)).roundToInt()

    /** 0 = pokojná vzorka, 1..2 = ostrá (podľa miery prekročenia prahu). */
    fun intensity(rpm: Int?, speed: Int?, load: Int?): Double {
        val c = config
        val ratios = listOfNotNull(
            load?.takeIf { it > c.loadThreshold }
                ?.let { (it - c.loadThreshold).toDouble() / (100 - c.loadThreshold).coerceAtLeast(1) },
            rpm?.takeIf { it > c.rpmThreshold }?.let { (it - c.rpmThreshold) / 1500.0 },
            speed?.takeIf { it > c.speedThreshold }?.let { (it - c.speedThreshold) / 60.0 },
        )
        if (ratios.isEmpty()) return 0.0
        return 1.0 + ratios.max().coerceIn(0.0, 1.0)
    }

    fun update(now: Long, rpm: Int?, speed: Int?, load: Int?): CooldownState {
        if (lastSampleT >= 0) {
            val dt = (now - lastSampleT).coerceIn(0, 3000) / 1000.0
            val w = intensity(rpm, speed, load)
            if (w > 0 && dt > 0) samples.addLast(Sample(now, dt * w))
        }
        lastSampleT = now
        prune(now)

        val engineOff = rpm != null && rpm < 300
        val moving = speed != null && speed > 3
        val idling = speed == 0 && rpm != null && rpm in 300..config.idleRpmMax
        if (!idling) stopSince = -1

        when (val s = state) {
            is CooldownState.Running -> when {
                engineOff -> { state = CooldownState.Idle; samples.clear() }
                moving -> state = CooldownState.Idle
                else -> tick(now)
            }
            is CooldownState.Done ->
                if (moving || engineOff || now - s.atMs > config.doneShowMs) state = CooldownState.Idle
            CooldownState.Idle -> {
                if (engineOff) samples.clear()
                if (idling) {
                    if (stopSince < 0) stopSince = now
                    if (now - stopSince >= config.stopConfirmMs && qualifies(now)) start(now)
                }
            }
        }
        return state
    }

    /** Časový tik (aj keď neprichádzajú dáta). */
    fun tick(now: Long): CooldownState {
        val s = state
        if (s is CooldownState.Running) {
            val rem = ceil((endAt - now) / 1000.0).toInt()
            state = if (rem <= 0) {
                samples.clear()
                CooldownState.Done(now)
            } else s.copy(remainingSec = rem)
        } else if (s is CooldownState.Done && now - s.atMs > config.doneShowMs) {
            state = CooldownState.Idle
        }
        return state
    }

    private fun start(now: Long) {
        val sc = score(now)
        val total = durationFor(sc)
        endAt = now + total * 1000L
        state = CooldownState.Running(total, total, sc)
    }

    private fun prune(now: Long) {
        val from = now - config.windowSec * 1000L
        while (samples.isNotEmpty() && samples.first().t < from) samples.removeFirst()
    }
}
