/*
 * KazeXor Chess X0R — Original Interface, Display, Theme & Accessibility Patches (GPL-3.0).
 */
package app.zaxor.patches.chess.x0r

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.zaxor.patches.chess.misc.settings.settingsPatch
import app.zaxor.patches.chess.shared.Constants
import app.zaxor.patches.chess.shared.markFeaturePatched
import app.zaxor.patches.chess.theme.amoledPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val LOCAL_TITLE = "${Constants.EXTENSION_PACKAGE}/x0r/LocalCustomTitle;"
private const val TYPOGRAPHY = "${Constants.EXTENSION_PACKAGE}/x0r/TypographyAccessibility;"

private object UserDataGetChessTitleFp : Fingerprint(
    definingClass = "Lcom/chess/net/model/UserData;",
    name = "getChess_title",
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

private object LiveUserInfoGetChessTitleFp : Fingerprint(
    definingClass = "Lcom/chess/entities/LiveUserInfo;",
    name = "getChessTitle",
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

private object DailyUserInfoGetChessTitleFp : Fingerprint(
    definingClass = "Lcom/chess/entities/DailyUserInfo;",
    name = "getChessTitle",
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

private object RcnPlayerDataGetChessTitleFp : Fingerprint(
    definingClass = "Lcom/chess/net/model/platform/RcnPlayerData;",
    name = "getChessTitle",
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

private object PlatformUserGetChessTitleFp : Fingerprint(
    definingClass = "Lcom/chess/net/model/platform/rcn/chat/PlatformUser;",
    name = "getChessTitle",
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

@Suppress("unused")
val curatedPalettesPatch = patch(
    name = "Curated dark theme palettes",
    description = "Extends AMOLED black with 6 hand-tuned dark palettes: Pitch Black, Catppuccin Mocha, Nord, Dracula, Tokyo Night & Forest.",
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch, amoledPatch)

    execute {
        markFeaturePatched("curatedPalettesPatched")
    }
}

@Suppress("unused")
val highRefreshRatePatch = patch(
    name = "120Hz high refresh rate",
    description = "Unlocks highest hardware display refresh rate (90Hz / 120Hz / 144Hz) for ultra-smooth piece dragging and board animations.",
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("highRefreshRatePatched")
    }
}

@Suppress("unused")
val nightDimmerPatch = patch(
    name = "Night dimmer & blue-light filter",
    description = "Non-interactive OLED sub-1% night dimmer and warm amber blue-light filter with optional dusk-to-dawn schedule.",
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("nightDimmerPatched")
    }
}

@Suppress("unused")
val displayControlsPatch = patch(
    name = "Orientation lock & immersive fullscreen",
    description = "Adds Portrait/Landscape orientation locking and Immersive fullscreen mode toggle in Chess X0R settings.",
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("displayControlsPatched")
    }
}

@Suppress("unused")
val typographyPatch = patch(
    name = "Custom UI font scale & high-contrast coordinates",
    description = "Independent UI typography scaling (85%–135%) across both Compose and XML views plus high-contrast board coordinate labels.",
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("typographyPatched")

        // Hook AppCompatActivity.attachBaseContext(Context) so both Jetpack Compose LocalDensity
        // and inflated XML Views honor the user's independent fontScale before super.onCreate().
        val attachBaseContext = mutableClassDefByOrNull("Landroidx/appcompat/app/AppCompatActivity;")
            ?.methods
            ?.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.name == "attachBaseContext" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;") &&
                    it.implementation != null
            }
            ?: throw PatchException("Typography: AppCompatActivity.attachBaseContext(Context) not found")

        attachBaseContext.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $TYPOGRAPHY->wrapBaseContext(Landroid/content/Context;)Landroid/content/Context;
                move-result-object p1
            """,
        )
    }
}

@Suppress("unused")
val localCustomTitlePatch = patch(
    name = "Local cosmetic title flair",
    description = "100% offline local-only cosmetic title badge (GM, IM, FM, X0R...) next to your own username. Zero external server calls.",
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("localCustomTitlePatched")

        var hooked = 0
        listOf(
            UserDataGetChessTitleFp,
            LiveUserInfoGetChessTitleFp,
            DailyUserInfoGetChessTitleFp,
            RcnPlayerDataGetChessTitleFp,
            PlatformUserGetChessTitleFp,
        ).forEach { fp ->
            val method = fp.methodOrNull ?: return@forEach
            if (AccessFlags.STATIC.isSet(method.accessFlags)) return@forEach
            if (app.zaxor.patches.shared.isParamRegisterClobbered(method, 0)) return@forEach
            val impl = method.implementation ?: return@forEach
            val p0Reg = impl.registerCount - 1 // 0-arg instance method
            if (p0Reg !in 1..15) return@forEach
            val retIndices = impl.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index }
                .reversed()
            for (retIdx in retIndices) {
                val reg = method.getInstruction<OneRegisterInstruction>(retIdx).registerA
                // Never clobber p0 (1-register getter hazard) and ensure 4-bit 35c operand range
                if (reg == p0Reg || reg > 15) continue
                // replaceInstruction preserves any branch labels targeting retIdx onto the hook
                method.replaceInstruction(
                    retIdx,
                    "invoke-static { p0, v$reg }, $LOCAL_TITLE->overrideTitle(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;",
                )
                method.addInstructions(
                    retIdx + 1,
                    """
                        move-result-object v$reg
                        return-object v$reg
                    """,
                )
                hooked++
            }
        }
        if (hooked == 0) throw PatchException("LocalCustomTitle: no safe chessTitle getters found to hook")
    }
}

@Suppress("unused")
val quickMenuGesturePatch = patch(
    name = "Top-bar long-press Quick Menu",
    description = "Long-press the top bar anywhere in Chess.com for instant Zen Mode, Blindfold, Coordinates, Dimmer & Audio toggles.",
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("quickMenuPatched")
    }
}

@Suppress("unused")
val cacheManagerPatch = patch(
    name = "Storage & cache manager",
    description = "Adds an in-app storage breakdown and safe one-tap cleaner for caches, Lichess puzzles DB, saved reviews, and logs.",
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("cacheManagerPatched")
    }
}
