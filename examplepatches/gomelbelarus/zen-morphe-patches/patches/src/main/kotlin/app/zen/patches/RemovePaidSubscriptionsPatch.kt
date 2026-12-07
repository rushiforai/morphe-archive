package app.zen.patches

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val removePaidSubscriptionsPatch = patch(
    name = "Hide paid subscriptions",
    description = "Убирает пункт «Платные подписки» из экрана настроек.",
    default = true,
) {
    compatibleWith(ZEN_COMPATIBILITY)

    execute {
        SettingsScreenFingerprint.method.apply {
            // ... invoke-static {..}, Lkotlin/jvm/internal/o;->e(Object, Object)Z
            //     move-result vX          <- заменяем на const/4 vX, 0x1
            //     if-nez vX, :skip_item   <- теперь переход всегда
            //     ...
            //     const-string vY, "settings_paid_subscriptions_item"
            val stringIndex = indexOfString("settings_paid_subscriptions_item")
            val ifIndex = (stringIndex downTo 0).firstOrNull {
                getInstruction(it).opcode == Opcode.IF_NEZ
            } ?: fail("if-nez before paid subscriptions item not found")
            val moveResult = getInstruction(ifIndex - 1)
            if (moveResult.opcode != Opcode.MOVE_RESULT) fail("Unexpected code before if-nez: ${moveResult.opcode}")

            val register = getInstruction<OneRegisterInstruction>(ifIndex).registerA
            replaceInstruction(ifIndex - 1, "const/4 v$register, 0x1")
        }
    }
}
