package app.danielthemaniel.patches.crossplay

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

// =====================================================================================
// Firebase init fix — stops the instant launch crash on a patched/de-Googled build
// (com.nytimes.wordgame 2.39.0)
//
// Symptom (logcat):
//   java.lang.RuntimeException: Unable to create application com.pairip.application.Application
//   Caused by: java.lang.IllegalStateException: Default FirebaseApp is not initialized in
//       this process com.nytimes.wordgame. Make sure to call FirebaseApp.initializeApp(Context) first.
//       at m44.c(...)                         <- FirebaseApp.getInstance() throws
//       ...
//       at yh5.onCreate(...:153)              <- Hilt-generated Application superclass
//       at com.nytimes.wordgame.CrossplayApplication.onCreate(...:1139)   <- super.onCreate() @ insn 3191
//
// Root cause: Crossplay relies on com.google.firebase.provider.FirebaseInitProvider
// (manifest, initOrder 100) to create the default FirebaseApp from resources before the
// app's Hilt graph is built in CrossplayApplication.onCreate -> super (yh5.onCreate). On
// this build that default app isn't present when Hilt resolves a Firebase-backed binding,
// so FirebaseApp.getInstance() (m44.c) throws and the process dies instantly.
//
// This is NOT caused by the PairIP / No-Ads / theme patches — it's the *next* blocker the
// app hits now that the license bypass lets it reach onCreate at all (previously the
// license check closed the app before onCreate on a microG/de-Googled device).
//
// Fix: explicitly initialize the default FirebaseApp at the very start of
// CrossplayApplication.onCreate, before the Hilt super.onCreate() at instruction 3191.
//
//   FirebaseApp (obfuscated m44) in 2.39.0:
//     c()Lm44;                          = getInstance()             (the thrower)
//     f(Landroid/content/Context;)Lm44; = initializeApp(Context)    <- we call this
//     g(Context, La54;)Lm44;            = initializeApp(Context, FirebaseOptions)
//
// f() is idempotent (verified in smali): if "[DEFAULT]" already exists it returns the
// existing instance and does NOT throw; otherwise it builds options from resources and
// initializes. So calling it unconditionally is safe whether or not the provider already
// ran. p0 is the Application (a Context); the return value is discarded.
//
// onCreate() is a big method (.locals 43), so `this` (p0) lives in a HIGH register (v43).
// A plain `invoke-static { p0 }` can't encode a register above v15 and the inline smali
// compiler bails ("Collection is empty") — same failure QuickJoinButtonPatch documents.
// So bring p0 down with `move-object/from16` into a low register first. v0 is safe here:
// the original onCreate re-initializes it immediately (its first real op is
// `new-instance v0, Lgn3;`), so clobbering it before that op has no effect.
//
// NOTE: m44/f are version-specific (2.39.0 R8 map). Re-verify on version bumps:
//   FirebaseApp = the class whose c()Lm44; holds the "Default FirebaseApp is not
//   initialized" string; initializeApp(Context) = its public static (Context)->self that
//   first checks the "[DEFAULT]" key.
//
// Diagnostic value: if the app still crashes after this with
// "...failed to initialize because no default options were found", the real problem is the
// google_app_id string resource not resolving at runtime (a resource/build issue) rather
// than the provider simply not running — grab the full main-buffer logcat filtered to
// FirebaseApp to tell the two apart.
// =====================================================================================

private const val CROSSPLAY_APPLICATION = "Lcom/nytimes/wordgame/CrossplayApplication;"
private const val FIREBASE_APP = "Lm44;"

@Suppress("unused")
val firebaseInitFixPatch = patch(
    name = "Fix Firebase init crash",
    description = "Initializes the default FirebaseApp at the start of Application.onCreate so " +
        "the app doesn't crash on launch with \"Default FirebaseApp is not initialized\" once " +
        "PairIP is bypassed. Idempotent — safe whether or not Firebase's own init provider ran.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CROSSPLAY)

    execute {
        mutableClassDefBy(CROSSPLAY_APPLICATION).methods
            .first {
                it.name == "onCreate" &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "V"
            }
            .addInstructions(
                0,
                """
                move-object/from16 v0, p0
                invoke-static { v0 }, $FIREBASE_APP->f(Landroid/content/Context;)Lm44;
                """.trimIndent(),
            )
    }
}
