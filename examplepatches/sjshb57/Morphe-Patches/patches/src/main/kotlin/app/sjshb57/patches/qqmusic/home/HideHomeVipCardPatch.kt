package app.sjshb57.patches.qqmusic.home

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

private const val HOME_ADAPTER = "Lcom/tencent/qqmusiclite/fragment/home/adapter/HomeAdapter;"
private const val VIP_ENTRY_CARD = "Lcom/tencent/qqmusiclite/fragment/home/view/VipEntryCard;"

private object CreateHomeVipCardFingerprint : Fingerprint(
    definingClass = HOME_ADAPTER,
    parameters = listOf("Landroid/view/ViewGroup;", "I"),
    filters = listOf(
        methodCall(
            definingClass = VIP_ENTRY_CARD,
            name = "<init>",
            returnType = "V"
        ),
        methodCall(
            definingClass = "Landroid/view/View;",
            name = "setLayoutParams",
            returnType = "V",
            parameters = listOf($$"Landroid/view/ViewGroup$LayoutParams;")
        )
    )
)

private object BindHomeVipCardFingerprint : Fingerprint(
    definingClass = HOME_ADAPTER,
    returnType = "V",
    filters = listOf(methodCall(definingClass = VIP_ENTRY_CARD, returnType = "V", parameters = listOf("Lcom/tencent/qqmusiclite/model/shelfcard/Card;")))
)

@Suppress("unused")
val hideHomeVipCardPatch = patch(
    name = "Hide Home Ads",
    description = "Hides the home page promotional banner card.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC)
    category("Home")

    execute {
        val binding = BindHomeVipCardFingerprint.matchAll().single()
        val creation = CreateHomeVipCardFingerprint.matchAll().single()
        replaceVipCard(
            creation.method, creation.instructionMatches[0].index,
            creation.instructionMatches[1].index,
            binding.method, binding.instructionMatches.single().index,
            VIP_ENTRY_CARD
        )
    }
}
