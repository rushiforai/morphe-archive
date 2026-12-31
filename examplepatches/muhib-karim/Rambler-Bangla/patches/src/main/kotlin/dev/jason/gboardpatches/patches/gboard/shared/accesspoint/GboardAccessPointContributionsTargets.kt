package dev.jason.gboardpatches.patches.gboard.shared.accesspoint

import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget

internal object GboardAccessPointContributionsTargets {
    val orderFactory = GboardMethodTarget(
        "Lmvg;", "m", listOf("Landroid/content/Context;", "Lniv;", "Lnyt;", "Lwpa;", "Lwpa;"), "Lmvg;",
    )
    val controllerConstructor = GboardMethodTarget("Lmwv;", "<init>", listOf("Landroid/content/Context;", "Lmyc;"), "V")
    val accessPointList = GboardMethodTarget("Lmwv;", "w", emptyList(), "Ljava/util/List;")
    val accessPointListUpdate = GboardMethodTarget("Lmwv;", "E", listOf("Ljava/util/List;"), "V")
    val accessPointsPanelLayout = GboardMethodTarget(
        "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelV2;",
        "o",
        emptyList(),
        "V",
    )
    val accessPointsPanelSetItems = GboardMethodTarget(
        "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelV2;",
        "m",
        listOf("Ljava/util/List;"),
        "V",
    )
    val accessPointsPanelClear = GboardMethodTarget(
        "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelV2;",
        "l",
        emptyList(),
        "V",
    )
}
