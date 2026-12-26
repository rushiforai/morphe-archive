package io.github.ayushtnm.microg.core

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.apk.ApkSignatureScheme
import app.morphe.patcher.dex.NoOpDexVerifier
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.PatchResult
import app.morphe.patcher.patch.patch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.w3c.dom.Document
import java.io.File
import java.nio.file.Files
import java.security.cert.X509Certificate
import kotlin.coroutines.Continuation
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

/**
 * The verified standard input APK, one of the releases in [Version], which the build checks before any test runs
 * (see the APK environment variable in patches/build.gradle.kts), and helpers that run patches on it.
 */
internal object StandardInput {
    val apk: File = File(System.getenv("APK") ?: error("APK is not set"))

    /** The release under test. It is also the one in force from here on, for tests that read the tables directly. */
    val release: Version = sha256(apk.readBytes()).let { hash -> Version.entries.single { it.sha256 == hash } }

    /** The reviewed inventory file [name] of that release. */
    fun inventory(name: String) = File("../inventory/${release.versionName.substringBeforeLast('.')}/$name")

    init {
        selectVersion(release.versionName)
    }

    /** Runs [patches] on the standard input with validation on, and returns the results of the run. */
    fun run(
        vararg patches: Patch,
        onPatchExecuting: (Patch) -> Unit = {},
    ): List<PatchResult> {
        val work = Files.createTempDirectory("microg-test").toFile()
        try {
            val config = PatcherConfig(apk, work, emptySet(), NoOpDexVerifier, null, "2.9.0", true, null, emptyMap())
            return Patcher(config).use { patcher ->
                patcher += patches.toSet()
                collect(patcher, onPatchExecuting)
            }
        } finally {
            work.deleteRecursively()
        }
    }

    /**
     * Runs the patcher and collects its flow of results to completion.
     *
     * The patcher returns a kotlinx.coroutines flow, but kotlinx.coroutines is only on the runtime classpath
     * of the tests (the patcher depends on it), so it is called through reflection, as Java callers do.
     */
    private fun collect(
        patcher: Patcher,
        onPatchExecuting: (Patch) -> Unit,
    ): List<PatchResult> {
        val flow = Patcher::class.java.getMethod("invoke", Function1::class.java).invoke(patcher, onPatchExecuting)
        val results = ArrayList<PatchResult>()
        val toList =
            Class.forName("kotlinx.coroutines.flow.FlowKt").getMethod(
                "toList",
                Class.forName("kotlinx.coroutines.flow.Flow"),
                MutableList::class.java,
                Continuation::class.java,
            )
        val block =
            object : (Any?, Continuation<Any?>) -> Any? {
                override fun invoke(
                    scope: Any?,
                    continuation: Continuation<Any?>,
                ): Any? = toList.invoke(null, flow, results, continuation)
            }
        Class.forName("kotlinx.coroutines.BuildersKt")
            .getMethod("runBlocking", CoroutineContext::class.java, Function2::class.java)
            .invoke(null, EmptyCoroutineContext, block)
        return results
    }

    /** Runs [block] inside a patch on the standard input and returns its value. */
    fun <T : Any> inPatch(block: () -> T): T {
        var value: T? = null
        val results = run(patch { execute { value = block() } })
        results.forEach { result -> result.exception?.let { throw it } }
        return value ?: throw AssertionError("The patch did not run")
    }

    /** The input as validateInput observes it, read once. Use [observation] for a copy to change. */
    private val observed: InputObservation by lazy { inPatch { observeInput() } }

    /** A copy of the observation of the standard input that a test may change. */
    fun observation(
        packageName: String = observed.packageName,
        versionName: String = observed.versionName,
        versionCode: String = observed.versionCode,
        signingCertificates: Map<ApkSignatureScheme, List<X509Certificate>> = observed.signingCertificates,
        manifest: Document = observed.manifest.copy(),
        anchorClasses: Int = observed.anchorClasses,
        sourcePackageKeyLoads: Int = observed.sourcePackageKeyLoads,
    ) = InputObservation(packageName, versionName, versionCode, signingCertificates, manifest, anchorClasses, sourcePackageKeyLoads)
}

/** A deep copy of this document. */
internal fun Document.copy(): Document = cloneNode(true) as Document

/** Asserts that [block] fails with exactly the MG1 [message]. */
internal fun assertFailure(
    message: String,
    block: () -> Unit,
) {
    val exception =
        try {
            block()
            null
        } catch (exception: PatchException) {
            exception
        }
    assertNotNull("Expected the failure $message", exception)
    assertEquals(message, exception!!.message)
    assertTrue(message.matches(Regex("MG1 stage=[a-z-]+ reason=[a-z-]+ expected=\\d+ observed=\\d+")))
}
