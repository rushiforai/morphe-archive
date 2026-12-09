package io.github.forsigh.waze

/**
 * The bundle version, carried into the patched app so the panel can name the build it is running in.
 *
 * <p>A version string that lives only in a screen is a version string that lies after the next bump.
 * `gradle.properties` is the number the release is made from; this mirrors it, and the `verifyVersion`
 * task fails the build when the two disagree.
 */
internal object PatchesVersion {
    const val VALUE = "0.30.75-dev.27"
}
