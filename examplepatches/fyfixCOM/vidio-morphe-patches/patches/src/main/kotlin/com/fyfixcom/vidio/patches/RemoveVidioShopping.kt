package com.fyfixcom.vidio.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.fyfixcom.vidio.patches.shared.COMPATIBILITY_VIDIO

/**
 * Hides Vidio Shopping everywhere it can surface, without touching playback,
 * ads or login:
 *
 * 1. Player controller: `kx1.invokeSuspend` is the only code that flips the
 *    shopping button visible (its XML default is `gone`) and attaches its
 *    click listener — parked, the button never shows.
 * 2. Watch-page banner: the `shopping_banner` fluid component flows
 *    `hx1` (dispatcher) → `oug.z` (state + loader) → `lug.a` (Compose UI).
 *    All three are parked, so the banner — including its promo/ads — never
 *    renders no matter which surface hosts it.
 * 3. Deep links: `ppe.d()` no longer yields the "shopping-route" and the
 *    games-capsule handler `cd7.n` is parked, so route opens land nowhere.
 *
 * Scene/ad gating, analytics and everything else in the bundle are untouched.
 */
@Suppress("unused")
val removeVidioShoppingPatch = bytecodePatch(
    name = "Remove Vidio Shopping",
    description = "Hides the player shopping button, the watch-page shopping banner (with its promos and ads) and the shopping deep-link route. Original APK: https://www.vidio.com/",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VIDIO)

    execute {
        // Player shopping button: never visible, no click listener.
        PlayerShoppingButtonFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;

                return-object v0
            """,
        )

        // Banner dispatcher coroutine: skip entirely (returns Unit).
        ShoppingBannerDispatchFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;

                return-object v0
            """,
        )

        // Banner state/loader: never populated, loader never launched.
        ShoppingBannerStateFingerprint.method.addInstructions(
            0,
            """
                return-void
            """,
        )

        // Banner composable: emits nothing on any surface.
        ShoppingBannerComposableFingerprint.method.addInstructions(
            0,
            """
                return-void
            """,
        )

        // Route provider: empty string never equals "shopping-route".
        ShoppingRouteFingerprint.method.addInstructions(
            0,
            """
                const-string p0, ""

                return-object p0
            """,
        )

        // Games-capsule shopping entry: bundle never built, no navigation.
        CapsuleShoppingRouteFingerprint.method.addInstructions(
            0,
            """
                return-void
            """,
        )
    }
}
