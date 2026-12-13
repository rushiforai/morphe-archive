package app.sjshb57.patches.baidumap.mine

import app.sjshb57.patches.baidumap.shared.mineCardPatch

@Suppress("unused")
val hideMineCustomerServicePatch = mineCardPatch(
    name = "Hide Mine Customer Service",
    description = "Hides the customer service card on the Mine page.",
    "customService",
)
