package app.sjshb57.patches.baidumap.mine

import app.sjshb57.patches.baidumap.shared.mineCardPatch

@Suppress("unused")
val hideMineVoiceRecommendationsPatch = mineCardPatch(
    name = "Hide Mine Voice Recommendations",
    description = "Hides the voice pack recommendation cards on the Mine page.",
    "voice",
    "oldVoice",
)
