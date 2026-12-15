package app.dan.patches.chotot.navigation

import app.dan.patches.chotot.settings.EXTENSION_PACKAGE
import app.dan.patches.chotot.settings.settingsPatch
import app.dan.patches.chotot.shared.Constants.COMPATIBILITY_CHOTOT
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val FILTER_CLASS = "$EXTENSION_PACKAGE/BottomNavFilter;"

/**
 * SDUIBottomNavConfig(int version, ImmutableList tabs, SDUIBottomNavConfigSource source).
 * Built only after SDUIValidateBottomNavConfigUseCase accepted the server config
 * (1..6 tabs, "home" present), so filtering here does not trigger the fallback config.
 */
object BottomNavConfigConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/chotot/vn/sdui/bottomnav/domain/model/SDUIBottomNavConfig;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "I",
        "Lkotlinx/collections/immutable/ImmutableList;",
        "Lcom/chotot/vn/sdui/bottomnav/domain/model/SDUIBottomNavConfigSource;",
    ),
)

@Suppress("unused")
val customizeBottomNavPatch = bytecodePatch(
    name = "Customize bottom navigation",
    description = "Lets you hide bottom navigation tabs (except Home) in the 'Cài đặt patch' shortcut.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHOTOT)
    dependsOn(settingsPatch)

    execute {
        // Reuses parameter register p2 (tabs); no free local is needed.
        BottomNavConfigConstructorFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p2}, $FILTER_CLASS->filterTabs(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p2
                check-cast p2, Lkotlinx/collections/immutable/ImmutableList;
            """
        )
    }
}
