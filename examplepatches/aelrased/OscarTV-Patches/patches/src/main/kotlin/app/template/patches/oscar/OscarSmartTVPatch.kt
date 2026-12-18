package app.template.patches.oscar

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

@Suppress("unused")
val oscarSmartTVPatch = patch(
    name = "Oscar TV SmartTV: TDM guard bypass + no ads",
    description = "Bypasses the unofficial TDM player guard, fakes the TDM entitlement locally and removes all ads."
) {
    compatibleWith(
        Compatibility(
            name = "Oscar TV",
            packageName = "com.drama.mp4",
            apkFileType = ApkFileType.APK,
            targets = listOf(
                AppTarget(
                    version = "1.1.7-tv"
                )
            )
        )
    )

    execute {
        // Lvp5.d -> ProviderStatus(true, true, true)
        stubMethod(
            "Lvp5;", "d",
            """
                new-instance t0, Lup5;
                const/4 t1, 0x1
                invoke-direct {t0, t1, t1, t1}, Lup5;-><init>(ZZZ)V
                return-object t0
            """
        )

        // Lb41.L -> fake entitlement Lsp5("token", 0, 0, 0)
        stubMethod(
            "Lb41;", "L",
            """
                new-instance t0, Lsp5;
                const-string t1, "token"
                const-wide/16 t2, 0x0
                const-wide/16 t4, 0x0
                const/4 t6, 0x0
                invoke-direct/range {t0 .. t6}, Lsp5;-><init>(Ljava/lang/String; J J I)V
                return-object t0
            """
        )

        // Lb41.O -> false (skip server entitlement sync)
        stubMethod(
            "Lb41;", "O",
            """
                const/4 t0, 0x0
                return t0
            """
        )

        // Lva.a -> false (AdMob master gate off)
        stubMethod(
            "Lva;", "a",
            """
                const/4 t0, 0x0
                return t0
            """
        )

        // Ln9.a -> true (ad-free active)
        stubMethod(
            "Ln9;", "a",
            """
                const/4 t0, 0x1
                return t0
            """
        )

        // Lz9.d -> null (house ads off)
        stubMethod(
            "Lz9;", "d",
            """
                const/4 t0, 0x0
                return-object t0
            """
        )
    }
}
