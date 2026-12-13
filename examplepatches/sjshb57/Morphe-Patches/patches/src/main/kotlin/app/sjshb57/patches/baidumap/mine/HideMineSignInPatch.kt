package app.sjshb57.patches.baidumap.mine

import app.sjshb57.patches.baidumap.shared.mineFeaturePatch

@Suppress("unused")
val hideMineSignInPatch = mineFeaturePatch(
    name = "Hide Mine Sign-in",
    description = "Hides the sign-in button and cash reward prompt on the Mine page.",
    featureKey = "signIn",
)
