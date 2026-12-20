package dev.jason.gboardpatches.patches.gboard.features.splitkeyboard

import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings

internal object GboardSplitKeyboardTargets {
    const val ORDER_RETURN_TYPE = "Lwns;"
    val splitEligibility get() = GboardVersionBindings.splitEligibility
    val splitDeviceEligibility get() = GboardVersionBindings.splitDeviceEligibility
    val splitWidthEligibility get() = GboardVersionBindings.splitWidthEligibility
    val accessPointName = GboardFieldTarget("Ltfm;", "d", "Ljava/lang/Object;")
    val accessPointState = GboardMethodTarget("Ltfm;", "e", listOf("I"), "V")
    val accessPointOrder = GboardMethodTarget("Lmwg;", "c", emptyList(), ORDER_RETURN_TYPE)
    val modeAttach = GboardMethodTarget("Lpqw;", "E", listOf("Lppu;", "Lpev;", "Lpjz;", "Z"), "V")
    val modeEnvironmentReload = GboardMethodTarget("Lpqw;", "Q", emptyList(), "V")
    val splitAction = GboardMethodTarget("Lpqw;", "W", emptyList(), "V")
}
