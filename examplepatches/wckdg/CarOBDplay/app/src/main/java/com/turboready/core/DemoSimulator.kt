package com.turboready.core

import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Simulované dáta: zahrievanie (~90 s do zelenej), mesto, stop bez odpočtu,
 * ostrá diaľnica, zastavenie -> odpočet turba. Cyklus 270 s.
 */
class DemoSimulator(private val t0: Long, private val rnd: Random = Random(7)) {

    fun sample(now: Long): Snapshot {
        val t = (now - t0) / 1000.0
        val oil = 18 + 77 * (1 - exp(-t / 55.0))
        val cool = 18 + 72 * (1 - exp(-t / 30.0))
        val p = t % 270.0
        val speed: Double
        val rpm: Double
        val load: Double
        when {
            p < 90 -> { speed = 40 + 15 * sin(p / 7); rpm = 1200 + speed * 15; load = 28 + 10 * sin(p / 5) }
            p < 100 -> { speed = 0.0; rpm = 800.0; load = 18.0 }
            p < 110 -> { speed = (p - 100) * 15; rpm = 2600 + (p - 100) * 150; load = 92.0 }
            p < 160 -> { speed = 168 + 10 * sin(p / 4); rpm = 4000 + 200 * sin(p / 3); load = 86 + 8 * sin(p / 2) }
            p < 172 -> { speed = 168 * (1 - (p - 160) / 12); rpm = 1800 - (p - 160) * 80; load = 5.0 }
            else -> { speed = 0.0; rpm = 780.0; load = 15.0 }
        }
        fun n(a: Double) = (rnd.nextDouble() - 0.5) * 2 * a
        // Boost follows load and rpm: ~1.5 bar on the motorway run, a little in town, none at idle.
        val boost = if (rpm < 1000) 0.0 else (load / 100.0) * (rpm / 4000.0).coerceAtMost(1.0) * 1.6
        return Snapshot(
            oilTemp = (oil + n(0.3)).let { Math.round(it * 10) / 10.0 },
            coolantTemp = (cool + n(0.3)).let { Math.round(it * 10) / 10.0 },
            rpm = (rpm + n(20.0)).roundToInt().coerceAtLeast(0),
            speed = if (speed < 0.5) 0 else speed.roundToInt(),
            load = (load + n(2.0)).roundToInt().coerceIn(0, 100),
            oilFrom = "demo",
            t = now,
            mapKpa = (100 + boost * 100 + n(2.0)).roundToInt().coerceIn(95, 255),
            baroKpa = 100,
        )
    }
}
