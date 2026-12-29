package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.tiebaExtensionPatch

private const val FILTER = "Lapp/sjshb57/extension/tieba/WebPromotionFilter;"

internal val webPromotionsPatch = patch {
    dependsOn(tiebaExtensionPatch)

    execute {
        val marker = "WebViewClient onPageFinished"
        val finished = mutableClassDefBy(classDefByStrings(marker).single()).methods.single {
            it.name == "onPageFinished" && it.returnType == "V" && it.hasString(marker) &&
                it.parameterTypes == listOf("Landroid/webkit/WebView;", "Ljava/lang/String;")
        }
        finished.addInstruction(0, "invoke-static/range {p1 .. p2}, $FILTER->filter(Landroid/webkit/WebView;Ljava/lang/String;)V")
    }
}

internal fun enableWebPromotionFilter(name: String) {
    mutableClassDefBy(FILTER).methods.single {
        it.name == name && it.returnType == "Z" && it.parameterTypes.isEmpty()
    }.returnEarly(true)
}
