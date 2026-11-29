/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexkeyboard.misc.promo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.nyandex.patches.yandexkeyboard.shared.Constants.COMPATIBILITY_YANDEX_KEYBOARD
import app.nyandex.patches.yandexkeyboard.shared.cutUrlsInCode
import app.nyandex.patches.yandexkeyboard.shared.endpoints
import app.nyandex.patches.yandexkeyboard.shared.forceKeyboardFlags
import app.nyandex.patches.yandexkeyboard.shared.keyboardFlagsPatch
import app.nyandex.patches.yandexmusic.util.instructionsList
import app.nyandex.patches.yandexmusic.util.methodReference
import app.nyandex.patches.yandexmusic.util.stringValue
import com.android.tools.smali.dexlib2.iface.ClassDef
import java.util.logging.Logger

private val logger = Logger.getLogger("YandexKeyboardHidePromo")


internal const val SUGGEST_PROMO_VIEW = "Lru/yandex/androidkeyboard/suggest/promo/SuggestBarPromoView;"
internal const val RATE_VIEW = "Lru/yandex/androidkeyboard/rate/RateView;"

/** Remote A/B flag values forced by name. A Boolean or an Int. */
private val SUGGEST_PROMO_FLAGS = mapOf<String, Any>(
    "ai_assistant_fix_promo_on_input_changed" to false,
    "ai_assistant_fix_promo_by_schedule" to false,
    "alice_chat_suggest_panel_promo_enabled" to false,
)

private val SETTINGS_PROMO_FLAGS = mapOf<String, Any>(
    // Update banner and update dialog: they point to the stock app in the store.
    "s14r" to false,
    "s14g" to false,
    // Stories at the top of the settings.
    "s15s" to false,
)

private val ALICE_FLAGS = mapOf<String, Any>(
    // 0: disabled.
    "alice_chat_in_suggest_panel" to 0,
    "alice_chat_in_ai_panel" to 0,
)

val hideKeyboardPromoPatch = patch(
    name = "Скрыть промо",
    description = "Скрывает промо в панели подсказок (Нейрокорректор, плавающий режим, Алиса), " +
        "просьбу оценить приложение, баннер обновления и истории в настройках.",
) {
    compatibleWith(COMPATIBILITY_YANDEX_KEYBOARD)
    category("Кастомизация")

    dependsOn(keyboardFlagsPatch)

    val suggestPromo = booleanOption(
        key = "hideSuggestPromo",
        default = true,
        title = "Промо в панели подсказок",
        description = "«Включите Нейрокорректор», «Попробуйте плавающий режим» и плашка Алисы.",
    )
    val rateBar = booleanOption(
        key = "hideRateBar",
        default = true,
        title = "Просьба оценить",
        description = "Плашка «Оцените клавиатуру».",
    )
    val settingsPromo = booleanOption(
        key = "hideSettingsPromo",
        default = true,
        title = "Промо в настройках",
        description = "Баннер и диалог обновления, истории о новых функциях и промо-карточки с сервера.",
    )
    val aliceButtons = booleanOption(
        key = "hideAliceButtons",
        default = true,
        title = "Кнопки Алисы",
        description = "Убирает кнопку чата с Алисой из панели подсказок и AI-панели.",
    )

    execute {
        val flags = buildMap {
            if (suggestPromo.value == true) putAll(SUGGEST_PROMO_FLAGS)
            if (settingsPromo.value == true) putAll(SETTINGS_PROMO_FLAGS)
            if (aliceButtons.value == true) putAll(ALICE_FLAGS)
        }

        if (suggestPromo.value == true) hideSuggestBarPromo()
        if (rateBar.value == true) hideRateBar()
        // Divkit publications: server-driven promo cards and stories.
        if (settingsPromo.value == true) cutUrlsInCode(endpoints("api.divpro.yandex.ru"))
        forceKeyboardFlags(flags)
    }
}

/**
 * Every method of the presenter that shows the suggest bar promo returns at once. The presenter
 * decides whether a promo is showing by the view's visibility, so the strip stays as usual.
 */
private fun hideSuggestBarPromo() {
    var hooked = 0
    presentersWithField(SUGGEST_PROMO_VIEW).forEach { presenter ->
        val mutableClass = mutableClassDefBy(presenter.type)
        mutableClass.methods.filter { method ->
            method.returnType == "V" && method.implementation != null &&
                method.instructionsList().any { instruction ->
                    instruction.methodReference()?.let {
                        it.definingClass == SUGGEST_PROMO_VIEW && it.name == "a" &&
                            it.parameterTypes.firstOrNull()?.toString() == "I"
                    } == true
                }
        }.forEach { method ->
            method.addInstructions(0, "return-void")
            hooked++
        }
    }
    if (hooked == 0) throw PatchException("Suggest bar promo presenter was not found")
    logger.info("Disabled $hooked suggest bar promo triggers")
}

/** The method that shows the rate request logs `rate` / `show`; it returns at once. */
private fun hideRateBar() {
    fun isShow(method: com.android.tools.smali.dexlib2.iface.Method) =
        method.returnType == "V" && method.parameterTypes.isEmpty() && method.instructionsList().let { list ->
            list.any { it.stringValue() == "rate" } && list.any { it.stringValue() == "show" }
        }

    val presenter = presentersWithField(RATE_VIEW).singleOrNull { classDef -> classDef.methods.any(::isShow) }
        ?: throw PatchException("Rate bar presenter was not found")
    val show = mutableClassDefBy(presenter.type).methods.singleOrNull(::isShow)
        ?: throw PatchException("Rate bar show method was not found")
    show.addInstructions(0, "return-void")
}

private fun presentersWithField(type: String): List<ClassDef> {
    val result = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.type != type && classDef.fields.any { it.type == type }) result += classDef
    }
    return result
}
