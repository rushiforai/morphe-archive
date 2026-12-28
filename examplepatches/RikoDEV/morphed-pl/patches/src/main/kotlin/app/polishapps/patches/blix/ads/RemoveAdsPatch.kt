package app.polishapps.patches.blix.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.polishapps.patches.blix.shared.adServerApi
import app.polishapps.patches.blix.shared.calls
import app.polishapps.patches.inpost.shared.findClasses
import app.polishapps.patches.inpost.shared.findMethods
import app.polishapps.patches.inpost.shared.mutableMethod
import app.polishapps.patches.inpost.shared.parameterTypeNames
import app.polishapps.patches.inpost.shared.singleClass
import app.polishapps.patches.inpost.shared.strings
import app.polishapps.patches.shared.Constants.COMPATIBILITY_BLIX
import app.polishapps.patches.shared.prependReturn

/** Leaflet pages, search suggestions, search results, live ops pages and the two kinds of home banner. */
private const val AD_LISTS = 6

/** The ad server's own banner and two kinds of Google banner. */
private const val BANNER_LOADERS = 3

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes the ad pages inserted into leaflets, the banners on the home screen, the sponsored search " +
        "suggestions and products, and the Google and Blix banner ads.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BLIX)

    execute {
        // Each of these returns a list and already answers with an empty one when the server has no ad.
        val api = adServerApi()
        val lists = findMethods { _, method ->
            method.name != "invokeSuspend" && method.returnType == "Ljava/lang/Object;" &&
                method.calls { it.definingClass == api.type }
        }
        if (lists.size != AD_LISTS) {
            throw PatchException("Expected $AD_LISTS ad lists, found ${lists.map { (c, m) -> "${c.type}->${m.name}" }}")
        }
        lists.forEach { (classDef, method) ->
            mutableMethod(classDef, method).prependReturn(
                """
                    invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                    move-result-object v0
                    return-object v0
                """,
            )
        }

        // The other banners are tried one after another: a loader reports success or failure to a callback, and
        // when none is left the screen hides the slot. Make every loader fail at once.
        val loader = singleClass("Google banner loader") { classDef ->
            classDef.methods.any { "yb_ab" in it.strings() }
        }.interfaces.singleOrNull() ?: throw PatchException("Banner loader interface not found")
        val load = classDefByOrNull(loader)?.methods?.singleOrNull { it.parameterTypes.size == 1 }
            ?: throw PatchException("$loader: load method not found")
        val callback = load.parameterTypeNames().single()
        val failed = classDefByOrNull(callback)?.methods?.singleOrNull { it.parameterTypes.isEmpty() }
            ?: throw PatchException("$callback: failure method not found")

        val loaders = findClasses { loader in it.interfaces }
        if (loaders.size != BANNER_LOADERS) {
            throw PatchException("Expected $BANNER_LOADERS banner loaders, found ${loaders.map { it.type }}")
        }
        loaders.forEach { classDef ->
            val method = classDef.methods.single { it.name == load.name && it.parameterTypeNames() == listOf(callback) }
            mutableMethod(classDef, method).prependReturn(
                """
                    invoke-interface { p1 }, $callback->${failed.name}()V
                    return-void
                """,
            )
        }
    }
}
