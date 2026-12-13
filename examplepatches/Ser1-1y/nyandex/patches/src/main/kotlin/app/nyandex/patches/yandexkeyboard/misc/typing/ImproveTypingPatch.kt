/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexkeyboard.misc.typing

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.nyandex.patches.yandexkeyboard.shared.Constants.COMPATIBILITY_YANDEX_KEYBOARD
import app.nyandex.patches.yandexkeyboard.shared.forceKeyboardFlags
import app.nyandex.patches.yandexkeyboard.shared.keyboardFlagsPatch

/**
 * Typing settings Yandex normally switches on through its experiments server. With the experiments
 * cut they stay at their built-in defaults, so they are set here, locally.
 *
 * - `c11n` picks the profile inside the bundled dictionary. `main_ru` has `Default` and
 *   `Exp/KEYBOARD-15463-muon-e72` (newer neural language model, swipe model and rankers, tap-model
 *   ranker and classifier, autocorrect model). Dictionaries without that profile use `Default`.
 * - `t22e` = 3: the tap model covers the space bar too (the default 0 ignores it), so a space hit
 *   next to a letter, or a letter next to the space bar, is resolved by the model.
 */
val improveKeyboardTypingPatch = patch(
    name = "Улучшенный набор",
    description = "Включает локально то, что Яндекс обычно включает с сервера: новые модели автокоррекции, " +
        "подсказок и свайпа из встроенного словаря и распознавание промахов по пробелу.",
) {
    compatibleWith(COMPATIBILITY_YANDEX_KEYBOARD)
    category("Кастомизация")
    dependsOn(keyboardFlagsPatch)

    val newModels by booleanOption(
        key = "newModels",
        default = true,
        title = "Новые модели",
        description = "Экспериментальный профиль русского словаря: новые модели языка, свайпа и автокоррекции.",
    )
    val spaceTapModel by booleanOption(
        key = "spaceTapModel",
        default = true,
        title = "Промахи по пробелу",
        description = "Модель нажатий учитывает пробел: меньше слипшихся слов и букв вместо пробела.",
    )

    execute {
        val flags = buildMap<String, Any> {
            if (newModels == true) put("c11n", "Exp/KEYBOARD-15463-muon-e72")
            if (spaceTapModel == true) put("t22e", 3)
        }
        forceKeyboardFlags(flags)
    }
}
