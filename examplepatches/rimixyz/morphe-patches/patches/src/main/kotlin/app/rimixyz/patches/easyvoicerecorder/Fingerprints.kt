package app.rimixyz.patches.easyvoicerecorder

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall

/**
 * Fingerprint ancorada no base.apk de com.coffeebeanventures.easyvoicerecorder
 * 3.1.0 (versionCode 363100301), SHA-256
 * 3D5D7D2D3DDE0F818E30AD2D1610FC245391DD972A70DE66CCC7BA86FEF0AB52.
 *
 * Sem PairIP nesta build (0 hits pairip nos 3 DEX, sem libpairipcore.so).
 * Evidência: EasyVoiceRecorder-20261206-/reports/ (análise estática REA/JADX).
 */

/**
 * Árbitro Pro master: `Lek3;->d()Z` =
 * `AtomicBoolean(pw.b).get() || d.m() || e.m()`, onde `Lvxa;->m()Z` lê o
 * expiry (now + ~30 dias) gravado por `Lnq3;->a` (listener de compras).
 *
 * Os demais getters derivam deste: a() = d()||f||g (CloudUploads),
 * b() = d()||h (Themes), c() = d()||i (Transcriptions),
 * e() = d()||f||g||h||i||j (RemoveAds). Forçar d() abre todos.
 *
 * Único entre a-e que toca o AtomicBoolean de `pw.b` (campo b de Lek3;):
 * a/b/c/e chamam d() + Lvxa;->m() e nunca AtomicBoolean.get().
 */
internal object ProMasterFingerprint : Fingerprint(
    definingClass = "Lek3;",
    name = "d",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = "Lek3;", name = "b", type = "Lpw;"),
        methodCall(
            definingClass = "Ljava/util/concurrent/atomic/AtomicBoolean;",
            name = "get",
            returnType = "Z",
        ),
        methodCall(
            definingClass = "Lvxa;",
            name = "m",
            returnType = "Z",
        ),
    ),
)
