package app.polishapps.patches.poczta.ads

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.polishapps.patches.inpost.shared.parameterTypeNames
import app.polishapps.patches.inpost.shared.readsStaticField
import app.polishapps.patches.poczta.shared.methodIn
import app.polishapps.patches.shared.Constants.COMPATIBILITY_WP_POCZTA
import app.polishapps.patches.shared.prependReturn
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val OBSERVE_ADS = "Lpl/wp/domain/feature/listing/ObserveAdsImpl;"
private const val INIT_ADS = "Lpl/wp/pocztao2/utils/ads/InitAds;"
private const val GAM_INITIALIZER = "Lpl/wp/ads/render/GAMInitializer;"
private const val CONTINUATION = "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
private const val EMPTY_LIST = "Lkotlin/collections/EmptyList;"
private const val BOTTOM_BAR = "Lpl/wp/pocztao2/ui/customcomponents/bottom_bar/MainScreenBottomBarKt;"
private const val TAB = "Lpl/wp/pocztao2/ui/customcomponents/bottom_bar/BottomBarState\$Tab;"

/** The remote config entries that decide which ad slots the message list gets. */
private val SLOT_FEATURES = listOf(
    "Lpl/wp/pocztao2/remote_config/features/ads/AdsFeature;",
    "Lpl/wp/pocztao2/remote_config/features/ads/NativeLinkFeature;",
)

private fun Method.usesType(type: String) = implementation!!.instructions.any { instruction ->
    instruction.opcode == Opcode.CONST_CLASS &&
        ((instruction as ReferenceInstruction).reference as TypeReference).type == type
}

/** The enum constant built from the name PREMIUM: the first Tab stored after that string is loaded. */
private fun BytecodePatchContext.premiumTab(): FieldReference {
    val instructions = classDefByOrNull(TAB)?.methods?.singleOrNull { it.name == "<clinit>" }
        ?.implementation?.instructions?.toList()
        ?: throw PatchException("$TAB static initializer not found")
    val name = instructions.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "PREMIUM"
    }
    if (name < 0) throw PatchException("$TAB: PREMIUM not found")
    return instructions.drop(name).firstNotNullOfOrNull { instruction ->
        if (instruction.opcode != Opcode.SPUT_OBJECT) return@firstNotNullOfOrNull null
        ((instruction as ReferenceInstruction).reference as FieldReference).takeIf { it.type == TAB }
    } ?: throw PatchException("$TAB: PREMIUM is not stored")
}

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes the banner ads and sponsored links from the message list, removes the Pakiety " +
        "(paid packages) tab from the bottom bar and stops the WP and Google ad SDKs from starting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WP_POCZTA)

    execute {
        val emptyList = classDefByOrNull(EMPTY_LIST)?.fields
            ?.singleOrNull { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == EMPTY_LIST }
            ?: throw PatchException("$EMPTY_LIST instance not found")

        // The message list asks these two suspend functions where to put banners and sponsored links.
        SLOT_FEATURES.forEach { feature ->
            methodIn(OBSERVE_ADS, "slot list for $feature") { method ->
                method.returnType == "Ljava/lang/Object;" &&
                    method.parameterTypeNames().lastOrNull() == CONTINUATION &&
                    method.usesType(feature)
            }.prependReturn(
                """
                    sget-object v0, $EMPTY_LIST->${emptyList.name}:$EMPTY_LIST
                    return-object v0
                """,
            )
        }

        // The composable that draws the Pakiety tab. It returns before touching the composer, so it adds
        // nothing to the bar and the other tabs share the width.
        val premiumTab = premiumTab()
        methodIn(BOTTOM_BAR, "premium tab") { method ->
            method.returnType == "V" && method.readsStaticField(premiumTab) &&
                method.parameterTypeNames().let { TAB in it && it.last() == "I" && "Z" in it }
        }.prependReturn("return-void")

        // Configures the WP ads SDK. The caller ignores the result of this suspend function.
        methodIn(INIT_ADS, "ad SDK start") { method ->
            method.returnType == "Ljava/lang/Object;" && method.parameterTypeNames() == listOf(CONTINUATION)
        }.prependReturn(
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )

        // A ContentProvider that initialises Google Mobile Ads before the app runs.
        methodIn(GAM_INITIALIZER, "onCreate") { method ->
            method.name == "onCreate" && method.returnType == "Z" && method.parameterTypes.isEmpty()
        }.prependReturn(
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
