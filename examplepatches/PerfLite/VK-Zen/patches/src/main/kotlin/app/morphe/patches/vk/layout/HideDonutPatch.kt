package app.morphe.patches.vk.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.vk.shared.Constants.COMPATIBILITY_VK
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val DONUT_FILTER = "Lapp/morphe/extension/vk/layout/DonutFilter;"

internal object DonutBannerComposeViewContentFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.sourceFile == "DonutBannerComposeView.kt" &&
            !classDef.type.contains("$") &&
            method.returnType == "V" &&
            method.parameterTypes.size == 2 &&
            method.parameterTypes[0].toString().contains("androidx/compose/runtime") &&
            method.parameterTypes[1].toString() == "I"
    }
)

internal object DonutBannerCompactFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.sourceFile == "DonutBannerCompact.kt" &&
            !classDef.type.contains("$") &&
            method.returnType == "V" &&
            method.parameterTypes.size >= 12
    }
)

internal object DonutBannerLegoFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.sourceFile == "DonutBannerLego.kt" &&
            !classDef.type.contains("$") &&
            method.returnType == "V" &&
            method.parameterTypes.size >= 14
    }
)

internal object UserProfileDonutBannerContentFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.sourceFile == "UserProfileDonutBannerViewHolder.kt" &&
            !classDef.type.contains("$") &&
            method.returnType == "V" &&
            method.parameterTypes.size == 2 &&
            method.parameterTypes[0].toString().contains("androidx/compose/runtime") &&
            method.parameterTypes[1].toString() == "I"
    }
)

internal object DonutNewBannerBindFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.sourceFile == "DonutNewBannerItem.kt" &&
            classDef.type.contains("$") &&
            method.returnType == "V" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "Ljava/lang/Object;"
    }
)

internal object CommunityTabSettingMapperFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.sourceFile == "CommunityTabSettingMapper.kt" &&
            !classDef.type.contains("$") &&
            method.returnType == "Ljava/util/ArrayList;" &&
            method.parameterTypes.size == 1
    }
)

@Suppress("unused")
val hideDonutPatch = bytecodePatch(
    name = "Hide VK Donut",
    description = "Hides VK Donut cards, banners, and tabs on community and user profile pages.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VK)

    extendWith("extensions/vk.mpe")

    execute {
        DonutBannerComposeViewContentFingerprint.methodOrNull?.addInstructions(
            0,
            """
                return-void
            """
        )

        DonutBannerCompactFingerprint.methodOrNull?.addInstructions(
            0,
            """
                return-void
            """
        )

        DonutBannerLegoFingerprint.methodOrNull?.addInstructions(
            0,
            """
                return-void
            """
        )

        UserProfileDonutBannerContentFingerprint.methodOrNull?.addInstructions(
            0,
            """
                return-void
            """
        )

        DonutNewBannerBindFingerprint.methodOrNull?.addInstructions(
            0,
            """
                invoke-static { p0 }, $DONUT_FILTER->hideViewHolder(Ljava/lang/Object;)V
                return-void
            """
        )

        CommunityTabSettingMapperFingerprint.methodOrNull?.apply {
            val impl = implementation ?: return@apply
            val returns = impl.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index }
                .sortedDescending()
            returns.forEach { idx ->
                val reg = getInstruction<OneRegisterInstruction>(idx).registerA
                addInstructions(
                    idx,
                    """
                        invoke-static/range { v$reg .. v$reg }, $DONUT_FILTER->filterTabs(Ljava/util/ArrayList;)Ljava/util/ArrayList;
                        move-result-object v$reg
                    """
                )
            }
        }
    }
}
