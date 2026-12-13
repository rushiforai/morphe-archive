package app.sjshb57.patches.baidumap.search

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.baidumap.baiduMapMethod
import app.sjshb57.patches.shared.compat.AppCompatibilities

private const val FILTER = "Lapp/morphe/extension/baidumap/search/SearchAiTabFilter;"

@Suppress("unused")
val hideSearchAiTabPatch = patch(
    name = "Hide Search AI Tab",
    description = "Hides the AI recommendation tab on the search results page.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Search")
    extendWith("extensions/baidumap.mpe")

    execute {
        val cordova = "poi/newpoi/list/webview/PoiListCordovaView"
        val filterData = """
            invoke-static/range {p1 .. p1}, $FILTER->filter(Ljava/lang/String;)Ljava/lang/String;
            move-result-object p1
        """.trimIndent()

        baiduMapMethod(cordova, "notifyWebDataWhenReady(Ljava/lang/String;)V")
            .addInstructions(0, filterData)

        baiduMapMethod(cordova, "notifyJSRuntime(Ljava/lang/String;Lorg/json/JSONObject;)V")
            .addInstructions(0, """
                invoke-static/range {p2 .. p2}, $FILTER->filter(Lorg/json/JSONObject;)Lorg/json/JSONObject;
                move-result-object p2
            """.trimIndent())

        baiduMapMethod(
            "poi/newpoi/list/presenter/PoiListTalosPresenter",
            "createPageData(Ljava/lang/String;Z)Ljava/lang/String;"
        ).addInstructions(0, filterData)
    }
}
