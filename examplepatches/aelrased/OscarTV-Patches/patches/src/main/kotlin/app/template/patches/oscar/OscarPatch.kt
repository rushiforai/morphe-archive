package app.template.patches.oscar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

/**
 * Prepends [smali] to the method named [methodName] of [classType].
 * The smali always returns, so the original code after it is unreachable.
 * If the class or method does not exist (different app variant), this does nothing.
 */
internal fun stubMethod(classType: String, methodName: String, smali: String) {
    mutableClassDefBy(classType).methods.firstOrNull { it.name == methodName }
        ?.addInstructions(0, smali)
}

@Suppress("unused")
val oscarPatch = patch(
    name = "Oscar TV: TDM guard bypass + no ads",
    description = "Bypasses the unofficial TDM player guard, fakes the TDM entitlement locally and removes all ads."
) {
    compatibleWith(
        Compatibility(
            name = "Oscar TV",
            packageName = "com.drama.mp4",
            apkFileType = ApkFileType.APK,
            targets = listOf(
                AppTarget(
                    version = "1.1.7"
                )
            )
        )
    )

    execute {
        // Lnj5.d -> ProviderStatus(true, true, true)
        stubMethod(
            "Lnj5;", "d",
            """
                new-instance t0, Lmj5;
                const/4 t1, 0x1
                invoke-direct {t0, t1, t1, t1}, Lmj5;-><init>(ZZZ)V
                return-object t0
            """
        )

        // Lvo3.z -> fake entitlement Lkj5("token", 0, 0, 0)
        stubMethod(
            "Lvo3;", "z",
            """
                new-instance t0, Lkj5;
                const-string t1, "token"
                const-wide/16 t2, 0x0
                const-wide/16 t4, 0x0
                const/4 t6, 0x0
                invoke-direct/range {t0 .. t6}, Lkj5;-><init>(Ljava/lang/String; J J I)V
                return-object t0
            """
        )

        // Lvo3.J -> false (skip server entitlement sync)
        stubMethod(
            "Lvo3;", "J",
            """
                const/4 t0, 0x0
                return t0
            """
        )

        // Lbb.a -> false (AdMob master gate off)
        stubMethod(
            "Lbb;", "a",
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

        // Laa.d -> null (house ads off)
        stubMethod(
            "Laa;", "d",
            """
                const/4 t0, 0x0
                return-object t0
            """
        )

        // Lvb.f -> invoke failure callback, return dummy handle
        stubMethod(
            "Lvb;", "f",
            """
                invoke-virtual {p3}, Lh25;->invoke()Ljava/lang/Object;
                new-instance t0, Lvk4;
                new-instance t1, Lxk4;
                const/4 t2, 0x0
                new-instance t3, Lpb;
                invoke-direct {t3, t0, t1, t2}, Lpb;-><init>(Lvk4; Lxk4; I)V
                return-object t3
            """
        )

        // Lvb.g -> dummy handle (banner/native container stays hidden)
        stubMethod(
            "Lvb;", "g",
            """
                new-instance t0, Lvk4;
                new-instance t1, Lxk4;
                const/4 t2, 0x0
                new-instance t3, Lpb;
                invoke-direct {t3, t0, t1, t2}, Lpb;-><init>(Lvk4; Lxk4; I)V
                return-object t3
            """
        )

        // Lvb.d -> invoke failure callback (native preload off)
        stubMethod(
            "Lvb;", "d",
            """
                invoke-interface {p3}, Lk62;->invoke()Ljava/lang/Object;
                return-void
            """
        )

        // Lvb.e -> return (rewarded preload off)
        stubMethod("Lvb;", "e", "return-void")

        // Lvb.h -> return (delayed native preload off)
        stubMethod("Lvb;", "h", "return-void")

        // Lbb.s -> return (app-open ad show off)
        stubMethod("Lbb;", "s", "return-void")
    }
}
