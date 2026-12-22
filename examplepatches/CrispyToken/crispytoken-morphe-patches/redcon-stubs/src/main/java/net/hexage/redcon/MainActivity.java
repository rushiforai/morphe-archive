package net.hexage.redcon;

/**
 * Compile-time stub for the game's main activity.
 *
 * The real class extends {@link android.app.Activity}, so extending the real SDK
 * Activity here gives the mod loader access to the genuine Context methods
 * ({@code getExternalMediaDirs()}, {@code getExternalFilesDir()}, {@code getFilesDir()})
 * without duplicating any SDK types in the stub set.
 *
 * This stub is a {@code compileOnly} dependency and is never packaged into the
 * extension dex — at runtime the real {@code net.hexage.redcon.MainActivity} satisfies
 * the references (e.g. {@code mojo.Platform.C}).
 */
public class MainActivity extends android.app.Activity {
}