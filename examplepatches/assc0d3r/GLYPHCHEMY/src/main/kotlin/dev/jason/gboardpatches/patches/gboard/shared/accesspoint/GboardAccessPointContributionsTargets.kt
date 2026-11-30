package dev.jason.gboardpatches.patches.gboard.shared.accesspoint

import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget

/**
 * 18.8.1 Access Point targets.
 *
 * The 18.6.3 classes are gone and ProposeRetarget only offers same-name candidates, so each member
 * was matched by shape against the 18.6.3 build as the control (exactly one class in each build):
 *
 * - catalog      `Lwim;`  -> `Lauco;`  a static `(Collection)` copy returning its own class, with a
 *                                      `serialVersionUID` and one field of the order type
 * - order type   `Lwhe;`  -> `Lauaz;`  the same class without that field
 * - order factory `Lmob;->m(Context, nbt, nru, wim, wim)Lmob;`
 *                `Laagb;->m(Context, aaiz, lackz, auco, auco)Laagb;`
 *                                      the only `(Context, *, *, catalog, catalog)` method returning
 *                                      its own class
 * - controller   `Lmpq;(Context, Lmqw;)V` -> `Laajh;(Context, Laalq;)V`
 *                                      same field layout (context, `Laalq;`, order, keyboard view)
 *                                      and the same `g(descriptor, Z)V` registration method
 */
internal object GboardAccessPointContributionsTargets {
    /** Access point catalog: 18.6.3 `Lwim;`. */
    const val CATALOG_TYPE = "Lauco;"

    /** 18.6.3: `Lmob;->m(Landroid/content/Context;Lnbt;Lnru;Lwim;Lwim;)Lmob;` */
    val orderFactory = GboardMethodTarget(
        classType = "Laagb;",
        name = "m",
        parameterTypes = listOf(
            "Landroid/content/Context;",
            "Laaiz;",
            "Lackz;",
            "Lauco;",
            "Lauco;",
        ),
        returnType = "Laagb;",
    )

    /** 18.6.3: `Lmpq;-><init>(Landroid/content/Context;Lmqw;)V` */
    val controllerConstructor = GboardMethodTarget(
        classType = "Laajh;",
        name = "<init>",
        parameterTypes = listOf("Landroid/content/Context;", "Laalq;"),
        returnType = "V",
    )
}
