package app.zen.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FEED_STUBS_GETTER = "getAdFeedStubsFeature"

/**
 * WQ/c.N2(AQ/a) — BaseLoadingViewModel (общий для LoadingAdCardViewModel и MtLoadingAdCardViewModel):
 * привязка карточки «реклама загружается» (LoadingAdDomainItem, типы AD_LOADING / AD_MT_LOADING).
 * Если у карточки нет провайдера рекламы, приложение само удаляет её из ленты
 * (feedInteractor.remove(id)); иначе ждёт объявление и до тех пор рисует серый скелетон.
 */
object LoadingAdBindFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L"),
    strings = listOf("model"),
    custom = { method, classDef ->
        classDef.sourceFile == "BaseLoadingViewModel.kt" &&
            method.instructions.any { it.opcode == Opcode.IF_NEZ }
    },
)

/**
 * WQ/b.a(boolean, Composer, int) — BaseLoadingAdContent: при включённом флаге «ad_feed_stubs»
 * рисует скелетон видеокарточки (картинка, аватар, строки текста), иначе — пустую полоску 1 dp.
 */
object LoadingAdContentFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z", "L", "I"),
    custom = { method, classDef ->
        classDef.sourceFile == "BaseLoadingAdContent.kt" &&
            method.instructions.any { it.getReference<MethodReference>()?.name == FEED_STUBS_GETTER }
    },
)

@Suppress("unused")
val removeVideoAdsPatch = patch(
    name = "Remove VideoADS",
    description = "Убирает пустые серые блоки-заглушки рекламы (скелетоны «реклама загружается») " +
        "под видео на экране просмотра и в лентах. Карточка рекламного места сразу удаляется из " +
        "списка, а если всё же успела появиться — не рисует скелетон.",
    default = true,
) {
    compatibleWith(ZEN_COMPATIBILITY)

    execute {
        // 1. Рекламное место удаляется из ленты сразу при привязке: провайдер рекламы
        //    принудительно считается отсутствующим, срабатывает штатная ветка удаления.
        LoadingAdBindFingerprint.method.apply {
            val list = instructions.toList()
            val index = list.indexOfFirst { it.opcode == Opcode.IF_NEZ }
            if (index < 0) fail("Provider check not found in BaseLoadingViewModel")
            val register = (list[index] as OneRegisterInstruction).registerA
            addInstructions(index, "const/4 v$register, 0x0")
        }

        // 2. Отрисовка: флаг «ad_feed_stubs» считается выключенным → вместо скелетона полоска 1 dp.
        LoadingAdContentFingerprint.method.apply {
            val list = instructions.toList()
            val getter = list.indexOfFirst { it.getReference<MethodReference>()?.name == FEED_STUBS_GETTER }
            val isEnabled = (getter + 1 until list.size).firstOrNull { i ->
                list[i].getReference<MethodReference>()?.let { it.name == "isEnabled" && it.returnType == "Z" } == true
            } ?: fail("isEnabled() not found in BaseLoadingAdContent")
            val moveResult = list[isEnabled + 1]
            if (moveResult.opcode != Opcode.MOVE_RESULT) fail("move-result expected after isEnabled()")
            val register = (moveResult as OneRegisterInstruction).registerA
            addInstructions(isEnabled + 2, "const/4 v$register, 0x0")
        }
    }
}
