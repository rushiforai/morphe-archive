package app.sjshb57.patches.baidumap.search

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.sjshb57.patches.shared.compat.AppCompatibilities

private const val PLACE_DETAIL_FILTER = "Lapp/morphe/extension/baidumap/search/PlaceDetailFilter;"
private val enabledFilters = linkedSetOf<String>()

private val placeDetailCardsPatch = patch {
    extendWith("extensions/baidumap.mpe")

    execute {
        enabledFilters.clear()
    }

    finalize {
        try {
            val filter = when (enabledFilters.size) {
                0 -> return@finalize
                1 -> enabledFilters.single()
                2 -> "hideBoth"
                else -> error("Unexpected place detail filters")
            }
            classDefBy("Lcom/baidu/mapframework/braavos/CallbackContext;").methods.single {
                it.name == "success" && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
            }.getMutableMethod().addInstructions(0, """
                invoke-static/range {p1 .. p1}, $PLACE_DETAIL_FILTER->$filter(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
            """.trimIndent())
        } finally {
            enabledFilters.clear()
        }
    }
}

@Suppress("unused")
val hidePlaceDetailFeedPatch = placeDetailCardPatch(
    name = "Hide Place Detail Feed",
    description = "Hides the recommendation feed on place detail pages.",
    filter = "hideFeed",
)

@Suppress("unused")
val hidePlaceDetailHotelRecommendationsPatch = placeDetailCardPatch(
    name = "Hide Place Detail Hotel Recommendations",
    description = "Hides nearby hotel recommendations on place detail pages.",
    filter = "hideHotels",
)

private fun placeDetailCardPatch(name: String, description: String, filter: String) = patch(
    name = name,
    description = description,
    default = true,
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Search")
    dependsOn(placeDetailCardsPatch)

    execute {
        enabledFilters.add(filter)
    }
}
