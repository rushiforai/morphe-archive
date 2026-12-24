package app.template.patches.yandexweather

import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_YANDEX_WEATHER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import org.w3c.dom.Element

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes ads across Yandex Weather screens and fixes permission conflict with other Yandex apps.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YANDEX_WEATHER)

    execute {
        // 1. Убираем конфликтующее разрешение Яндекс Паспорта из AndroidManifest.xml
        document("AndroidManifest.xml").use { document ->
            val permissions = document.getElementsByTagName("permission")
            for (i in permissions.length - 1 downTo 0) {
                val element = permissions.item(i) as? Element ?: continue
                if (element.getAttribute("android:name") == "com.yandex.permission.READ_CREDENTIALS") {
                    element.parentNode.removeChild(element)
                }
            }
        }

        // 2. Отключаем проверку подписи Яндекс Паспорта
        PassportSignatureCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )

        // 3. Отключаем парсинг AdvertConfigDto -> всегда null
        AdvertConfigParseFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )

        // 4. Отключаем AdExperimentHelperImpl (isEnabled -> false, c() -> null)
        val helperClass = AdExperimentHelperConstructorFingerprint.classDef

        helperClass.methods.first {
            it.name == "isEnabled" &&
                it.parameterTypes.isEmpty() &&
                it.returnType == "Z"
        }.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        helperClass.methods.first { method ->
            method.parameterTypes.isEmpty() &&
                method.returnType.startsWith("L") &&
                method.implementation?.instructions?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == "Ljava/util/Map;" && ref.name == "get"
                } == true
        }.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )

        // 5. Отключаем рекламу на карте осадков (NowcastManager$appendAdsParams$2 -> hideAds = true)
        val invokeSuspend = NowcastAppendAdsParamsFingerprint.method
        val igetIndex = invokeSuspend.implementation!!.instructions.indexOfFirst {
            it.opcode == Opcode.IGET_BOOLEAN
        }
        val reg = (invokeSuspend.implementation!!.instructions.elementAt(igetIndex) as TwoRegisterInstruction).registerA
        invokeSuspend.replaceInstruction(igetIndex, "const/4 v$reg, 0x1")

        // 6. Убираем лишний верхний отступ (32.dp -> 0.dp) перед кнопкой «О технологии Метеум»
        val mainContentMethod = MainScreenContentFingerprint.method
        val insns = mainContentMethod.implementation!!.instructions.toList()
        val callIndex = insns.indexOfFirst { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == mainContentMethod.definingClass && ref.name == "a"
        }
        val paddingInsnIndex = (callIndex downTo maxOf(0, callIndex - 80)).first { i ->
            val lit = (insns[i] as? NarrowLiteralInstruction)?.narrowLiteral
            lit == 32 || lit == 0x42000000
        }
        val paddingReg = (insns[paddingInsnIndex] as OneRegisterInstruction).registerA
        mainContentMethod.replaceInstruction(paddingInsnIndex, "const/16 v$paddingReg, 0x0")
    }
}