package app.template.patches.kimi

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/**
 * Opt-in fixture checks against decoded Kimi APKs (never committed):
 *  - KIMI_3_2_6_DECODED -> apktool output of Kimi 3.2.6 (398)
 *  - KIMI_3_2_3_DECODED -> apktool output of Kimi 3.2.3 (395)
 *  - KIMI_PATCHED_DECODED -> apktool output of the statically patched 3.2.6 APK
 */
class KimiFixtureTest {
    private fun dir(env: String): File? =
        System.getenv(env)?.let(::File)?.takeIf { it.isDirectory }

    private fun file(root: File, relative: String): File {
        val direct = File(root, relative)
        if (direct.isFile) return direct
        return root.walkTopDown().firstOrNull {
            it.isFile && it.path.replace('\\', '/').endsWith("/$relative")
        } ?: error("$relative not found under ${root.path}")
    }

    @Test
    fun `fixture 3_2_6 keeps credential manager anchors response map and keys`() {
        val root = dir("KIMI_3_2_6_DECODED")
        assumeTrue("KIMI_3_2_6_DECODED not set - fixture verification skipped", root != null)
        val dir = root!!

        val manifest = file(dir, "AndroidManifest.xml").readText()
        assertTrue(manifest.contains("package=\"com.moonshot.kimichat\""))
        val apktool = file(dir, "apktool.yml").readText()
        assertTrue(apktool.contains("versionName: 3.2.6"))

        val framework = file(dir, "h6/m.smali").readText()
        assertTrue(framework.contains(
            "onGetCredential(Landroid/content/Context;Lh6/p;Landroid/os/CancellationSignal;" +
                "Ljava/util/concurrent/Executor;Lh6/i;)V",
        ))
        val playServices = file(dir, "androidx/credentials/playservices/CredentialProviderPlayServicesImpl.smali").readText()
        assertTrue(playServices.contains(
            "onGetCredential(Landroid/content/Context;Lh6/p;Landroid/os/CancellationSignal;" +
                "Ljava/util/concurrent/Executor;Lh6/i;)V",
        ))
        assertTrue(file(dir, "h6/n.smali").readText().contains(
            "constructor <init>(Landroid/os/Bundle;Ljava/lang/String;)V",
        ))
        assertTrue(file(dir, "h6/q.smali").readText().contains(
            "constructor <init>(Lff0/a;)V",
        ))
        assertTrue(file(dir, "i6/d.smali").readText().contains(
            "constructor <init>(Ljava/lang/CharSequence;)V",
        ))
        assertTrue(file(dir, "i6/j.smali").readText().contains(
            "constructor <init>(Ljava/lang/CharSequence;)V",
        ))
        val parser = file(dir, "jq/o.smali").readText()
        assertTrue(parser.contains("com.google.android.libraries.identity.googleid.BUNDLE_KEY_ID"))
        assertTrue(parser.contains("com.google.android.libraries.identity.googleid.BUNDLE_KEY_ID_TOKEN"))
        assertTrue(file(dir, "jq/m.smali").readText().contains(
            "com.google.android.libraries.identity.googleid.BUNDLE_KEY_NONCE",
        ))
        assertTrue(file(dir, "jq/n.smali").readText().contains(
            "com.google.android.libraries.identity.googleid.siwg.BUNDLE_KEY_NONCE",
        ))
    }

    @Test
    fun `fixture 3_2_3 keeps legacy credential manager anchors`() {
        val root = dir("KIMI_3_2_3_DECODED")
        assumeTrue("KIMI_3_2_3_DECODED not set - fixture verification skipped", root != null)
        val dir = root!!

        val apktool = file(dir, "apktool.yml").readText()
        assertTrue(apktool.contains("versionName: 3.2.3"))

        val framework = file(dir, "h6/n.smali").readText()
        assertTrue(framework.contains(
            "onGetCredential(Landroid/content/Context;Lh6/q;Landroid/os/CancellationSignal;" +
                "Ljava/util/concurrent/Executor;Lh6/j;)V",
        ))
        val playServices = file(dir, "androidx/credentials/playservices/CredentialProviderPlayServicesImpl.smali").readText()
        assertTrue(playServices.contains(
            "onGetCredential(Landroid/content/Context;Lh6/q;Landroid/os/CancellationSignal;" +
                "Ljava/util/concurrent/Executor;Lh6/j;)V",
        ))
        assertTrue(file(dir, "h6/o.smali").readText().contains(
            "constructor <init>(Landroid/os/Bundle;Ljava/lang/String;)V",
        ))
        assertTrue(file(dir, "h6/r.smali").readText().contains(
            "constructor <init>(Lh6/h;)V",
        ))
        assertTrue(file(dir, "i6/d.smali").readText().contains(
            "constructor <init>(Ljava/lang/CharSequence;)V",
        ))
        assertTrue(file(dir, "i6/j.smali").readText().contains(
            "constructor <init>(Ljava/lang/CharSequence;)V",
        ))
    }

    @Test
    fun `fixture patched 3_2_6 has morphe microg vendor and conditional hooks`() {
        val root = dir("KIMI_PATCHED_DECODED")
        assumeTrue("KIMI_PATCHED_DECODED not set - fixture verification skipped", root != null)
        val dir = root!!

        val manifest = file(dir, "AndroidManifest.xml").readText()
        assertTrue(manifest.contains(
            "app.template.extension.phaseai.kimi.KimiGoogleSignInActivity",
        ))
        assertTrue(manifest.contains("<package android:name=\"app.morphe.android.gms\"/>"))
        assertTrue(manifest.contains("app.morphe.gms.EXTENDED_ACCESS"))
        assertTrue(manifest.contains("app.morphe.android.gms.SPOOFED_PACKAGE_NAME"))
        assertTrue(manifest.contains("app.morphe.android.gms.SPOOFED_PACKAGE_SIGNATURE"))
        assertTrue(manifest.contains("app.morphe.MICROG_PACKAGE_NAME"))
        assertFalse(manifest.contains("app.revanced.android.gms"))

        val framework = file(dir, "h6/m.smali").readText()
        val playServices = file(dir, "androidx/credentials/playservices/CredentialProviderPlayServicesImpl.smali").readText()
        for (source in listOf(framework, playServices)) {
            assertTrue(source.contains("KimiHooks;->handleGoogleSignIn"))
            assertTrue(Regex("""if-eqz v0, :[A-Za-z0-9_]+""").containsMatchIn(source))
            assertFalse(Regex("""if-nez v0, :[A-Za-z0-9_]+""").containsMatchIn(source))
            assertTrue(source.contains("return-void"))
            assertFalse(source.contains("KimiHooks;->startNativeSignIn"))
        }
        val activity = file(dir, "app/template/extension/phaseai/kimi/KimiGoogleSignInActivity.smali").readText()
        assertTrue(activity.contains("GmsCoreSupportPatch;->getGmsCorePackageName"))
        assertFalse(activity.contains("626581754197-"))
        assertFalse(activity.contains("app.revanced.android.gms"))
        val hook = file(dir, "app/template/extension/phaseai/kimi/KimiHooks.smali").readText()
        assertTrue(hook.contains("readPendingClientId"))
        assertTrue(hook.contains("invokeResult"))
    }
}
