package app.zen.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val METRICA = "Lcom/yandex/metrica/YandexMetrica;"
private const val METRICA_CONFIG_BUILDER = "Lcom/yandex/metrica/YandexMetricaConfig\$Builder;"

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Отключает отправку статистики AppMetrica (Яндекс) и трекер myTracker (VK).",
    default = true,
) {
    compatibleWith(ZEN_COMPATIBILITY)

    execute {
        // myTracker: initTracker ничего не делает. Все остальные методы SDK сами проверяют,
        // инициализирован ли трекер, и в противном случае просто пишут в лог.
        mutableClassDefByOrNull("Lcom/my/tracker/MyTracker;")?.methods
            ?.filter { it.name == "initTracker" }
            ?.forEach { it.returnEarly() }

        // AppMetrica: активируется как обычно (иначе часть кода приложения может упасть),
        // но с отключённой отправкой статистики и геолокации.
        MetricaImplConstructorFingerprint.method.apply {
            // Перед YandexMetricaConfig$Builder.build(): withStatisticsSending(false), withLocationTracking(false)
            val buildIndex = indexOfMethodCall(METRICA_CONFIG_BUILDER, "build")
            if (buildIndex < 0) fail("YandexMetricaConfig.Builder.build() not found")
            val builder = getInstruction<FiveRegisterInstruction>(buildIndex).registerC
            val resultInstruction = getInstruction(buildIndex + 1)
            if (resultInstruction.opcode != Opcode.MOVE_RESULT_OBJECT) fail("move-result-object expected after build()")
            val free = (resultInstruction as OneRegisterInstruction).registerA
            if (free == builder) fail("No free register before build()")

            addInstructionsAtControlFlowLabel(
                buildIndex,
                """
                    const/4 v$free, 0x0
                    invoke-virtual {v$builder, v$free}, $METRICA_CONFIG_BUILDER->withStatisticsSending(Z)$METRICA_CONFIG_BUILDER
                    invoke-virtual {v$builder, v$free}, $METRICA_CONFIG_BUILDER->withLocationTracking(Z)$METRICA_CONFIG_BUILDER
                """,
            )

            // После YandexMetrica.activate(context, config): setStatisticsSending(context, false).
            val activateIndex = indexOfMethodCall(METRICA, "activate")
            if (activateIndex < 0) fail("YandexMetrica.activate() not found")
            val activate = getInstruction<FiveRegisterInstruction>(activateIndex)
            val context = activate.registerC
            val config = activate.registerD // после activate() конфиг больше не используется
            addInstructions(
                activateIndex + 1,
                """
                    const/4 v$config, 0x0
                    invoke-static {v$context, v$config}, $METRICA->setStatisticsSending(Landroid/content/Context;Z)V
                """,
            )
        }
    }
}
