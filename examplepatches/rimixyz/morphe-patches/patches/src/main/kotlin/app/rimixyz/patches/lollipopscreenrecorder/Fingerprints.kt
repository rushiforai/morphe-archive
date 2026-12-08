package app.rimixyz.patches.lollipopscreenrecorder

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * Writer único do estado pago do Lollipop Screen Recorder 4.22.1 (185).
 *
 * `MainActivity.x(Z)V` é o único método que grava `pref_key_main_test2`
 * (scan completo de const-string no DEX: só `x` escreve; o único leitor
 * confirmado é o branch de rename em `di3.onMenuItemClick`). O corpo:
 * se o parâmetro z for true, remove a view `O0` (LinearLayout) de
 * `fragment_container`; grava `pref_key_main_test2=z` e
 * `pref_key_main_test3=System.currentTimeMillis()` no SharedPreferences
 * (`tm.A()`/`ub`) e aplica.
 *
 * Quem chama `x`: `af1.e(...)` (árbitro vindo do queryPurchases:
 * `z = qualquer compra com o SKU adv_screen_recorder_pro`) e
 * `af1.c(...)` (`x(true)` no sucesso de compra). O gatilho `af1.d()`
 * é chamado pela própria `MainActivity` (scan de invokes no DEX).
 *
 * APK analisado: SHA-256
 * 20B935419FB91E347FE50FDDF5A576EFDDF9CBF5ADA2DDEB750756AC727F5112
 * (Documentos/APK-Analises/LollipopScreenRecorder-20261206-212902/).
 * Sem PairIP nesta build (0 entradas pairip no ZIP, DEX legível).
 */
internal object PremiumWriterFingerprint : Fingerprint(
    definingClass = "Lcom/blogspot/byterevapps/lollipopscreenrecorder/ui/views/MainActivity;",
    name = "x",
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        string("pref_key_main_test2"),
        string("pref_key_main_test3"),
    ),
)
