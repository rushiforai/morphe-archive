package dev.jason.gboardpatches.patches.gboard.features.splitkeyboard

import dev.jason.gboardpatches.patches.gboard.shared.GboardFieldTarget
import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget

/**
 * 18.8.1 split-keyboard targets.
 *
 * Every 18.6.3 name is gone, so each member was matched by body shape against the 18.6.3 build as
 * the control. Three families moved:
 *
 * - access point slot   `Lsze;`  -> `Laadv;`  same four fields (descriptor array, int[], name,
 *                                             state) and the same monitor-guarded setters:
 *                                             `e(I)V` -> `b(I)V`, `d(Z)V` -> `a(Z)V`
 * - order provider      `Lmpb;`  -> `Laaia;`  same field list in the same order (catalog, order,
 *                                             cache, order object, set, two managers, context,
 *                                             two DI types) and `c()Lwhe;` -> `c()Lauaz;`
 * - split controller    `Lpks;`  -> `Lafri;`  same 0x19 singleton marker, same field order with
 *                                             one extra field in between, and identical bodies:
 *                                             `av()Z` -> `aJ()Z`, `H()I` -> `ad()I`,
 *                                             `F(...Z)V` -> `T(...Z)V`, `P()V` -> `A()V`,
 *                                             `R()V` -> `ai()V`, `X()V` -> `aa()V`,
 *                                             `ah(IZZ)Z` -> `aG(IZZ)Z`
 * - layout helpers      `Lpmm;`  -> `Lafvk;`  same method letters and sizes; `w()Z` is still the
 *                                             device gate and `q(Context,IZ)Z` the width gate
 *
 * The two remaining 18.6.3 controller members are not targeted because nothing resolves them:
 * `modeRestore` `P()V` is now `A()V` and `modeTransition` `ah(IZZ)Z` is now `aG(IZZ)Z`; the current
 * mode getter `H()I` is now `ad()I`.
 */
internal object GboardSplitKeyboardTargets {
    const val ORDER_RETURN_TYPE = "Lauaz;"

    val splitEligibility = GboardMethodTarget("Lafri;", "aJ", emptyList(), "Z")
    val splitDeviceEligibility = GboardMethodTarget("Lafvk;", "w", emptyList(), "Z")
    val splitWidthEligibility =
        GboardMethodTarget("Lafvk;", "q", listOf("Landroid/content/Context;", "I", "Z"), "Z")

    val accessPointName = GboardFieldTarget("Laadv;", "c", "Ljava/lang/String;")
    val accessPointState = GboardMethodTarget("Laadv;", "b", listOf("I"), "V")
    val accessPointOrder = GboardMethodTarget("Laaia;", "c", emptyList(), ORDER_RETURN_TYPE)

    val modeAttach =
        GboardMethodTarget("Lafri;", "T", listOf("Lafoo;", "Laeuj;", "Lafdi;", "Z"), "V")
    val modeEnvironmentReload = GboardMethodTarget("Lafri;", "ai", emptyList(), "V")
    val splitAction = GboardMethodTarget("Lafri;", "aa", emptyList(), "V")
}
