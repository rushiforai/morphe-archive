package app.morphe.patches.vk.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.vk.shared.Constants.COMPATIBILITY_VK
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val DONUT_FILTER = "Lapp/morphe/extension/vk/layout/DonutFilter;"

// DonutBannerComposeView content composable (K(ComposeRuntime, I)V in VK 10.4)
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

// DonutBannerCompact content composable (e(...)V with 16 parameters in VK 10.4)
internal object DonutBannerCompactFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.sourceFile == "DonutBannerCompact.kt" &&
            !classDef.type.contains("$") &&
            method.returnType == "V" &&
            method.parameterTypes.size >= 12
    }
)

// DonutBannerLego content composable (f(...)V with 16 parameters in VK 10.4)
internal object DonutBannerLegoFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.sourceFile == "DonutBannerLego.kt" &&
            !classDef.type.contains("$") &&
            method.returnType == "V" &&
            method.parameterTypes.size >= 14
    }
)

// UserProfileDonutBanner content composable (h171.S7(ComposeRuntime, I)V in VK 10.4)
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

// Binds the new Donut banner item (xsna.ext$a.J7(Object)V in VK 10.4)
internal object DonutNewBannerBindFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.sourceFile == "DonutNewBannerItem.kt" &&
            classDef.type.contains("$") &&
            method.returnType == "V" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "Ljava/lang/Object;"
    }
)

@Suppress("unused")
val hideDonutPatch = bytecodePatch(
    name = "Hide VK Donut",
    description = "Hides VK Donut cards, banners, and tabs on community and user profile pages.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VK)

    extendWith("extensions/extension.mpe")

    execute {
        // Donut banner composables: skip drawing completely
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

        // Collapse the new Donut banner ViewHolder to 0x0 and mark it GONE
        DonutNewBannerBindFingerprint.methodOrNull?.addInstructions(
            0,
            """
                invoke-static { p0 }, $DONUT_FILTER->hideViewHolder(Ljava/lang/Object;)V
                return-void
            """
        )

        // CommunityTabSettingMapper maps both the enabled tab-type list (a in 10.4) and the full
        // content-tab settings list (c in 10.4) to ArrayList. Filter returned lists of every such
        // mapper method so Donut tabs disappear from the community tab settings as well.
        val mapperMethods = buildList {
            classDefForEach { classDef ->
                if (classDef.sourceFile == "CommunityTabSettingMapper.kt" && !classDef.type.contains("$")) {
                    classDef.methods.forEach { method ->
                        if (method.returnType == "Ljava/util/ArrayList;" &&
                            method.parameterTypes.size == 1
                        ) {
                            add(mutableClassDefBy(classDef).methods.first {
                                it.name == method.name &&
                                    it.parameterTypes == method.parameterTypes &&
                                    it.returnType == method.returnType
                            })
                        }
                    }
                }
            }
        }
        check(mapperMethods.isNotEmpty()) { "No CommunityTabSettingMapper list methods found" }
        mapperMethods.forEach { method ->
            val impl = method.implementation ?: return@forEach
            val returns = impl.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index }
                .sortedDescending()
            returns.forEach { idx ->
                val reg = method.getInstruction<OneRegisterInstruction>(idx).registerA
                method.addInstructions(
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
