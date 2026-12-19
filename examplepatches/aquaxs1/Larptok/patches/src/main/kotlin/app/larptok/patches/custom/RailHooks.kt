package app.larptok.patches.custom

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException

private const val RAIL_ORDER = "Lapp/larptok/extension/custom/RailOrder;"

/** The feed's right-hand buttons; each builds its view in onViewCreated(View). */
private val RAIL_ASSEMS = listOf(
    "Lcom/ss/android/ugc/aweme/feed/assem/digg/VideoDiggAssem;",
    "Lcom/ss/android/ugc/aweme/feed/assem/videocomment/VideoCommentAssem;",
    "Lcom/ss/android/ugc/aweme/feed/assem/share/VideoShareAssem;",
)

/** Each rail button's view creation tells RailOrder, which finds the rail and orders it. */
internal fun BytecodePatchContext.hookRailOrder() {
    var hooked = 0
    RAIL_ASSEMS.forEach { type ->
        val owner = mutableClassDefByOrNull(type) ?: return@forEach
        val method = owner.methods.firstOrNull {
            it.name == "onViewCreated" && it.returnType == "V" &&
                it.parameterTypes.joinToString("") == "Landroid/view/View;" && it.implementation != null
        } ?: return@forEach
        method.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $RAIL_ORDER->slot(Landroid/view/View;)V",
        )
        hooked++
    }
    if (hooked == 0) throw PatchException("Customization: none of the feed button assems has onViewCreated(View).")
}
