package app.fdroidbackends

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private val repoPreLoaderAddFingerprint = Fingerprint(
    definingClass = "Lorg/fdroid/repo/RepoPreLoader;",
    name = "addPreloadedRepositories",
    returnType = "V",
    parameters = listOf("Lorg/fdroid/database/FDroidDatabase;"),
)

private val databaseModuleProvideFingerprint = Fingerprint(
    definingClass = "Lorg/fdroid/db/DatabaseModule;",
    name = "provideFDroidDatabase",
    returnType = "Lorg/fdroid/database/FDroidDatabase;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lorg/fdroid/db/InitialData;",
    ),
)

private val jarIndexVerifierVerifyFingerprint = Fingerprint(
    definingClass = "Lorg/fdroid/index/JarIndexVerifier;",
    name = "verifyAndGetSigningCertificate",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/security/cert/X509Certificate;"),
)

val droidifyRepositoriesPatch = bytecodePatch(
    name = "Droid-ify repositories",
    description = "Adds all repositories from Droid-ify (enables IzzyOnDroid by default if missing or disabled; adds microG and other repos disabled by default).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FDROID_2)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Fresh DB creation: add/enable all Droid-ify repos right after F-Droid's default_repos.json is loaded.
        val preLoaderMethod = repoPreLoaderAddFingerprint.method
        if (!hasExtensionHook(preLoaderMethod)) {
            preLoaderMethod.addInstructions(
                6,
                """
                    iget-object v0, p0, Lorg/fdroid/repo/RepoPreLoader;->context:Landroid/content/Context;
                    invoke-static {v0, p1}, Lapp/fdroidbackends/extension/repo/DroidifyRepoSynchronizer;->onPrePopulateDb(Landroid/content/Context;Lorg/fdroid/database/FDroidDatabase;)V
                """,
            )
        }

        // 2. Existing DB / app startup: ensure missing Droid-ify repos are added and default-enabled ones (e.g. IzzyOnDroid) are enabled.
        val provideDbMethod = databaseModuleProvideFingerprint.method
        if (!hasExtensionHook(provideDbMethod)) {
            val provideDbReturnIdx = provideDbMethod.implementation!!.instructions.size - 1
            provideDbMethod.addInstructions(
                provideDbReturnIdx,
                """
                    invoke-static {p1, v0}, Lapp/fdroidbackends/extension/repo/DroidifyRepoSynchronizer;->onDatabaseProvided(Landroid/content/Context;Lorg/fdroid/database/FDroidDatabase;)V
                """,
            )
        }

        // 3. Support 64-char SHA-256 fingerprint pinning in JarIndexVerifier for fallback repos without bundled full DER certs.
        val jarVerifyMethod = jarIndexVerifierVerifyFingerprint.method
        if (!hasExtensionHook(jarVerifyMethod)) {
            jarVerifyMethod.addInstructions(
                0,
                """
                    iget-object v0, p0, Lorg/fdroid/index/JarIndexVerifier;->expectedSigningCertificate:Ljava/lang/String;
                    invoke-static {v0, p1}, Lapp/fdroidbackends/extension/repo/DroidifyRepoSynchronizer;->maybeVerifyShortFingerprint(Ljava/lang/String;Ljava/security/cert/X509Certificate;)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :useDefaultVerify
                    return-object v0
                    :useDefaultVerify
                """,
            )
        }
    }
}
