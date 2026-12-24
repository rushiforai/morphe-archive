package com.nth.patches.payback3.money

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.nth.patches.payback3.shared.Payback3Constants.COMPATIBILITY_PAYBACK3

@Suppress("unused")
val payback3FullMoneyPatch = patch(
    name = "Full Money & Unlocks",
    description = "Unlocks all in-app purchases and grants 99,999,999 coins directly on game startup.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PAYBACK3)

    execute {
        // 1. Queue 99,999,999 coins on Activity onCreate
        try {
            Payback3OnCreateFingerprint.method.addInstructions(
                0,
                """
                    # Queue 99,999,999 coins (0x5f5e0ff) in SharedPreferences for C++ engine ANDROID_TakeAwardCoins
                    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;
                    move-result-object t0
                    invoke-static {t0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
                    move-result-object t0
                    invoke-interface {t0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object t0
                    const-string t1, "PBAwardCoins"
                    const t2, 0x5f5e0ff
                    invoke-interface {t0, t1, t2}, Landroid/content/SharedPreferences${'$'}Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object t0
                    invoke-interface {t0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
                """.trimIndent()
            )
        } catch (_: Throwable) {
        }

        // 2. Queue 99,999,999 coins and unlock all IAPs on Activity onResume
        try {
            Payback3OnResumeFingerprint.method.addInstructions(
                0,
                """
                    const/4 t1, 0x1
                    const/4 t2, 0x0

                    # Mark all IAPs as purchased if array is initialized
                    iget-object t0, p0, Lnet/apex_designs/pb3/PaybackActivity;->iapPurchased:[Z
                    if-eqz t0, :grant_coins

                    :loop_iap
                    array-length t3, t0
                    if-ge t2, t3, :grant_coins
                    aput-boolean t1, t0, t2
                    add-int/lit16 t2, t2, 0x1
                    goto :loop_iap

                    :grant_coins
                    # Queue 99,999,999 coins (0x5f5e0ff) in SharedPreferences
                    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;
                    move-result-object t0
                    invoke-static {t0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
                    move-result-object t0
                    invoke-interface {t0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object t0
                    const-string t1, "PBAwardCoins"
                    const t2, 0x5f5e0ff
                    invoke-interface {t0, t1, t2}, Landroid/content/SharedPreferences${'$'}Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object t0
                    invoke-interface {t0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
                """.trimIndent()
            )
        } catch (_: Throwable) {
        }

        // 3. Mark all IAPs as purchased and queue 99,999,999 coins on GMS_buyIAP
        try {
            Payback3BuyIAPFingerprint.method.addInstructions(
                0,
                """
                    const/4 t1, 0x1
                    const/4 t2, 0x0

                    # Mark all IAPs as purchased if array is initialized
                    iget-object t0, p0, Lnet/apex_designs/pb3/PaybackActivity;->iapPurchased:[Z
                    if-eqz t0, :grant_coins

                    :loop_iap
                    array-length t3, t0
                    if-ge t2, t3, :grant_coins
                    aput-boolean t1, t0, t2
                    add-int/lit16 t2, t2, 0x1
                    goto :loop_iap

                    :grant_coins
                    # Queue 99,999,999 coins
                    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;
                    move-result-object t0
                    invoke-static {t0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
                    move-result-object t0
                    invoke-interface {t0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object t0
                    const-string t1, "PBAwardCoins"
                    const t2, 0x5f5e0ff
                    invoke-interface {t0, t1, t2}, Landroid/content/SharedPreferences${'$'}Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object t0
                    invoke-interface {t0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V

                    return-void
                """.trimIndent()
            )
        } catch (_: Throwable) {
        }
    }
}
