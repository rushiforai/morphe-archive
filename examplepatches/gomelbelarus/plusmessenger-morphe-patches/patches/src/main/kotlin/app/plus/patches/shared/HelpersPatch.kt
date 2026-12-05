// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.shared

import app.morphe.patcher.patch.patch

/**
 * Внутренний патч: добавляет в приложение dex со вспомогательными классами
 * AntiDeleteHelper (дословно из AntiDelete_PlusMessenger.txt) и SecureHelper.
 * Исходники smali лежат в patches/src/main/smali.
 */
val helpersPatch = patch {
    extendWith("extensions/plus-helpers.dex")
}
