package app.crack.extension

/**
 * Which bundle hot-updater's `prepareLaunch` launches in a patched Crack.
 *
 * The Disable hot updates patch makes `prepareLaunch` ask [launchesApkBundle] before it chooses a
 * bundle. The Pin last-known-good bundle patch, which has hot-updater download one bundle and launch
 * it from its own store, replaces the answer with false.
 */
@Suppress("unused")
object HotUpdateBundle {
    /** Whether Crack launches the bundle in the APK, whatever hot-updater downloaded earlier. */
    @JvmStatic
    fun launchesApkBundle(): Boolean = true
}
