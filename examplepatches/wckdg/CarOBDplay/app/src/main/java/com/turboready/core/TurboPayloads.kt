package com.turboready.core

/** Builds the public [TurboPayload] from the engine state. Colours come from the theme (default = traffic light). */
fun TurboPayload.Companion.from(
    st: LiveState, cold: Int, warm: Int, ready: Int, cooldown: Int, lang: Lang, nowMs: Long, readyAt: Int? = null,
): TurboPayload {
    val live = st.status == ConnStatus.CONNECTED || st.status == ConnStatus.DEMO
    val cd = st.cooldown
    val temp = st.displayTemp?.let { Math.round(it).toInt() }
    val state = when {
        !live -> TurboPublicState.UNKNOWN
        cd is CooldownState.Running -> TurboPublicState.COOLDOWN
        cd is CooldownState.Done -> TurboPublicState.DONE
        st.level == TempLevel.COLD -> TurboPublicState.COLD
        st.level == TempLevel.WARM -> TurboPublicState.WARM
        st.level == TempLevel.READY -> TurboPublicState.READY
        else -> TurboPublicState.UNKNOWN
    }
    val levelColor = when (st.level) { TempLevel.COLD -> cold; TempLevel.WARM -> warm; TempLevel.READY -> ready; else -> 0 }
    return TurboPayload(
        state = state,
        color = when (state) { TurboPublicState.COOLDOWN, TurboPublicState.DONE -> cooldown; else -> levelColor },
        temp = temp,
        source = st.source?.short,
        label = when (state) {
            TurboPublicState.DONE -> Labels.done(lang)
            TurboPublicState.UNKNOWN -> ""
            else -> Labels.level(st.level, lang)
        },
        cooldownSec = (cd as? CooldownState.Running)?.remainingSec,
        cooldownTotal = (cd as? CooldownState.Running)?.totalSec,
        timeMs = nowMs,
        connected = live,
        oil = st.snapshot.oilTemp?.let { Math.round(it).toInt() },
        coolant = st.snapshot.coolantTemp?.let { Math.round(it).toInt() },
        // Rounded to 0.1 bar: finer steps would only make the payload change all the time.
        boostCbar = st.snapshot.boostBar?.let { (Math.round(it * 10) * 10).toInt() },
        boostPeakCbar = st.boostPeakBar?.let { (Math.round(it * 10) * 10).toInt() },
        readyAt = readyAt,
    )
}
