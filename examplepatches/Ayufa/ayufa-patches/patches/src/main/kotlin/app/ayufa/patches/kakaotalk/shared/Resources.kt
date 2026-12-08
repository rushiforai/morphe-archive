package app.ayufa.patches.kakaotalk.shared

import app.morphe.patches.all.misc.resources.AppLocale
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.setAddResourceLocale

internal val localesKakaoTalk = listOf(
    AppLocale("", ""),
    AppLocale("ja-rJP", "ja"),
    AppLocale("ko-rKR", "ko"),
)

internal fun addKakaoTalkResources() {
    setAddResourceLocale(localesKakaoTalk)
    addAppResources("kakaotalk")
}