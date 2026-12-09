package app.sjshb57.patches.qqmusic.my

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall

private const val MY_ASSETS_VIEW = "Lcom/tencent/qqmusiclite/ui/MyAssetsView;"
private const val LOGIN_LAYOUT = "Lcom/tencent/qqmusiclite/ui/LoginLayoutViewHolder;"
private const val RESOURCE_IDS = $$"Lcom/tencent/qqmusiclite/R$id;"

private object MyAssetsViewFingerprint : Fingerprint(
    definingClass = MY_ASSETS_VIEW,
    name = "<init>",
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = MY_ASSETS_VIEW,
            name = "showPopupWindow",
            returnType = "V",
            parameters = listOf("Landroid/view/View;")
        )
    )
)

internal fun hideMyAssetsView(viewId: String) {
    val target = MyAssetsViewFingerprint.matchAll().single()
    val index = target.instructionMatches.last().index
    target.method.addInstructions(index + 1, """
        move-object/from16 t0, p0
        iget-object t0, t0, $MY_ASSETS_VIEW->loginLayoutViewHolder:$LOGIN_LAYOUT
        invoke-virtual {t0}, $LOGIN_LAYOUT->getRootView()Landroid/view/View;
        move-result-object t0
        sget t1, $RESOURCE_IDS->$viewId:I
        invoke-virtual {t0, t1}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object t0
        if-eqz t0, :skip
        const/16 t1, 0x8
        invoke-virtual {t0, t1}, Landroid/view/View;->setVisibility(I)V
        :skip
    """.trimIndent())
}
