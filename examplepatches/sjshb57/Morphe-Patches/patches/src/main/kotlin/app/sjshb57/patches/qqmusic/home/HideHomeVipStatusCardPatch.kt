package app.sjshb57.patches.qqmusic.home

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

private const val HOME_ADAPTER = "Lcom/tencent/qqmusiclite/fragment/home/adapter/HomeAdapter;"
private const val VIP_STATUS_SHELF = "Lcom/tencent/qqmusiclite/fragment/home/view/VIPStatusShelf;"

private object CreateHomeVipStatusCardFingerprint : Fingerprint(
    definingClass = HOME_ADAPTER,
    parameters = listOf("Landroid/view/ViewGroup;", "I"),
    filters = listOf(
        methodCall(
            definingClass = VIP_STATUS_SHELF,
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

private object BindHomeVipStatusCardFingerprint : Fingerprint(
    definingClass = HOME_ADAPTER,
    returnType = "V",
    filters = listOf(methodCall(definingClass = VIP_STATUS_SHELF, returnType = "V", parameters = listOf("Lcom/tencent/qqmusiclite/model/shelfcard/Shelf;")))
)

@Suppress("unused")
val hideHomeVipStatusCardPatch = patch(
    name = "Hide Home Membership Promotions",
    description = "Hides the home page membership promotion card, including its status display.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC)
    category("Home")

    execute {
        val binding = BindHomeVipStatusCardFingerprint.matchAll().single()
        val creation = CreateHomeVipStatusCardFingerprint.matchAll().single()
        replaceVipCard(
            creation.method, creation.instructionMatches[0].index,
            creation.instructionMatches[1].index,
            binding.method, binding.instructionMatches.single().index,
            VIP_STATUS_SHELF
        )
    }
}
