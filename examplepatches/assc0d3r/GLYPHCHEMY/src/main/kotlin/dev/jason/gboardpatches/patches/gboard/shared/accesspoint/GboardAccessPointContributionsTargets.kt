package dev.jason.gboardpatches.patches.gboard.shared.accesspoint

import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget

/**
 * 18.8.3 Release Access Point targets.
 *
 * Matched by shape against 18.8.3.1022711984-release-arm64-v8a:
 *
 * - catalog type   `Lxaf;` (com.google.android.libraries.inputmethod.accesspoint.AccessPointCatalog)
 * - order type     `Lmwr;` (com.google.android.libraries.inputmethod.accesspoint.impl.AbstractAccessPointOrder)
 * - order factory  `Lmwr;->m(Landroid/content/Context;Lnki;Loam;Lxaf;Lxaf;)Lmwr;`
 *                                      the only `(Context, *, *, catalog, catalog)` method returning
 *                                      its own class
 * - controller     `Lmyf;` (AccessPointsListHolderController)
 *                  constructor `(Landroid/content/Context;Lmzl;)V`
 *                  registration `g(Lmvd;Z)V`
 */
internal object GboardAccessPointContributionsTargets {
    /** Access point catalog: 18.8.3 `Lxaf;`. */
    const val CATALOG_TYPE = "Lxaf;"

    /** 18.8.3: `Lmwr;->m(Landroid/content/Context;Lnki;Loam;Lxaf;Lxaf;)Lmwr;` */
    val orderFactory = GboardMethodTarget(
        classType = "Lmwr;",
        name = "m",
        parameterTypes = listOf(
            "Landroid/content/Context;",
            "Lnki;",
            "Loam;",
            "Lxaf;",
            "Lxaf;",
        ),
        returnType = "Lmwr;",
    )

    /** 18.8.3: `Lmyf;-><init>(Landroid/content/Context;Lmzl;)V` */
    val controllerConstructor = GboardMethodTarget(
        classType = "Lmyf;",
        name = "<init>",
        parameterTypes = listOf("Landroid/content/Context;", "Lmzl;"),
        returnType = "V",
    )
}
