package io.github.atharvsshete.patches.signal.layout.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import com.android.tools.smali.dexlib2.AccessFlags

// Signal Android's Compose dark theme palette (org.signal.core.ui.compose.theme.SignalThemeKt).
internal const val SIGNAL_DARK_SURFACE_ARGB = 0xFF1B1C1FL
internal const val SIGNAL_DARK_SURFACE_1_ARGB = 0xFF23242AL
internal const val SIGNAL_DARK_SURFACE_2_ARGB = 0xFF272A31L
internal const val SIGNAL_DARK_SURFACE_3_ARGB = 0xFF2C2F37L
internal const val SIGNAL_DARK_SURFACE_4_ARGB = 0xFF2E3039L
internal const val SIGNAL_DARK_SURFACE_5_ARGB = 0xFF31343EL
internal const val SIGNAL_DARK_SURFACE_VARIANT_ARGB = 0xFF303133L
internal const val SIGNAL_DARK_NEUTRAL_ARGB = 0xFF121212L

internal fun Long.toComposePackedColor(): Long = (this and 0xFFFFFFFFL) shl 32

/**
 * Matches `SignalThemeKt.<clinit>()` when R8/kotlinc inlines Compose `Color(0xFF...)`
 * into packed 64-bit `ULong` color literals (`(argb and 0xFFFFFFFF) shl 32`).
 *
 * Note: `darkExtendedColors` (`colorSurface1`..`colorSurface5`) is initialized before
 * `darkColorScheme` (`surface`, `surfaceVariant`), and R8/D8 deduplicates `colorSurface1`
 * (`0xFF23242A`) so it only appears once before `surface` (`0xFF1B1C1F`). Filter order
 * must follow that bytecode order.
 */
internal object SignalComposeThemeInlinedFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        literal(SIGNAL_DARK_SURFACE_1_ARGB.toComposePackedColor()),
        literal(SIGNAL_DARK_SURFACE_2_ARGB.toComposePackedColor()),
        literal(SIGNAL_DARK_SURFACE_ARGB.toComposePackedColor()),
        literal(SIGNAL_DARK_SURFACE_VARIANT_ARGB.toComposePackedColor()),
    )
)

/**
 * Matches `SignalThemeKt.<clinit>()` when Compose `Color(0xFF...)` calls are not inlined
 * and raw 32-bit ARGB `Long` literals are loaded before calling `ColorKt.Color(J)J`.
 */
internal object SignalComposeThemeUninlinedFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        literal(SIGNAL_DARK_SURFACE_1_ARGB),
        literal(SIGNAL_DARK_SURFACE_2_ARGB),
        literal(SIGNAL_DARK_SURFACE_ARGB),
        literal(SIGNAL_DARK_SURFACE_VARIANT_ARGB),
    )
)
