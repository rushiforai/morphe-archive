package app.morphe.patches.httpinjector

import app.morphe.patcher.Fingerprint

// SecNeo shell (classes.dex of the bundle): H.showToast(String, int) posts the
// apkwrapper.a Runnable that calls Toast.makeText(...).show(). Both the packer's
// tamper toast and the reference build's own credit toast ("MOD By: ...") go
// through this single entry point, so returning early silences every popup the
// shell raises. Pinned to 6.5.0 (244): the shell dex is part of the packed build.
internal object ShowToastFingerprint : Fingerprint(
    definingClass = "Lcom/secneo/apkwrapper/H;",
    name = "showToast",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "I"),
)

// The Runnable posted by showToast: run() does Toast.makeText(...).show().
// Native code can post it directly, bypassing showToast, so both are neutralized.
internal object ToastRunnableFingerprint : Fingerprint(
    definingClass = "Lcom/secneo/apkwrapper/a;",
    name = "run",
    returnType = "V",
    parameters = listOf(),
)

// Called once on startup to load the SecNeo loader. Used to load libtoastfilter.so
// after the loader is initialized, so its JNI_OnLoad can neutralize the credit
// toast without disturbing the unpack sequence. 6.5.0 (244): 7 registers, v5 free.
internal object LoadLibraryFingerprint : Fingerprint(
    definingClass = "Lcom/secneo/apkwrapper/H;",
    name = "load",
    returnType = "V",
    parameters = listOf("Landroid/content/pm/ApplicationInfo;"),
)
