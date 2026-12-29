package app.template.patches.walmart

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

private const val EXTENSION_CLASS = "Lapp/template/extension/extension/WalmartRemoveShop;"

// The bottom nav provider (integration/navigation/d.j() in 26.49.1, b.i() in 26.38) is the only
// implementation of glass.platform.bottom.nav.a that returns the tab -> destination map.
object BottomNavMapFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/util/Map;",
    parameters = emptyList(),
    custom = { _, classDef -> classDef.interfaces.contains("Lglass/platform/bottom/nav/a;") },
)

// RootActivity's static (Bundle, String) helper that picks the startup tab (S in 26.49.1, G in
// 26.38). It returns the obfuscated tab enum (navigation/api/j, was i).
object RootActivityDefaultTabFingerprint : Fingerprint(
    definingClass = "Lcom/walmart/glass/integration/root/RootActivity;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/os/Bundle;", "Ljava/lang/String;"),
    custom = { method, _ -> method.returnType.startsWith("Lglass/platform/navigation/api/") },
)

object RootActivityOnStartFingerprint : Fingerprint(
    definingClass = "Lcom/walmart/glass/integration/root/RootActivity;",
    name = "onStart",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
)

val removeShopPatch = bytecodePatch(
    name = "Remove Shop",
    description = "Removes the Shop tab entirely from the bottom navigation bar and opens to My Items by default.",
    default = true,
) {
    compatibleWith(walmartCompatibility)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Remove Shop from the bottom navigation map
        val navMapMethod = BottomNavMapFingerprint.method
        navMapMethod.addInstructions(
            navMapMethod.instructions.size - 1,
            """
                invoke-static {v0}, $EXTENSION_CLASS->filterNavMap(Ljava/util/Map;)Ljava/util/Map;
                move-result-object v0
            """.trimIndent()
        )

        // 2. Default startup tab to My Items (TAB_2)
        val defaultTabMethod = RootActivityDefaultTabFingerprint.method
        val tabEnum = defaultTabMethod.returnType
        defaultTabMethod.addInstructions(
            0,
            """
                const-class v0, $tabEnum
                invoke-static {v0}, $EXTENSION_CLASS->getTab2(Ljava/lang/Class;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, $tabEnum
                return-object v0
            """.trimIndent()
        )

        // 3. Ensure the Shop tab view is hidden if rendered
        val onStartMethod = RootActivityOnStartFingerprint.method
        onStartMethod.addInstructions(
            1,
            "invoke-static {p0}, $EXTENSION_CLASS->onActivityStart(Landroid/app/Activity;)V"
        )
    }
}
