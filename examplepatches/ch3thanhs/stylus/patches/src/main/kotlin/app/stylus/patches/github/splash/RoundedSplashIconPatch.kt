package app.stylus.patches.github.splash

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.stylus.patches.github.shared.Constants.COMPATIBILITY_GITHUB

private const val SPLASH_DRAWABLE_NAME = "github_splash_icon"

private val splashThemeRegex = Regex(
    """<style\s+name="GitHubTheme\.Starting"[^>]*>.*?</style>""",
    setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
)

private val animatedIconItemRegex = Regex(
    """<item\s+name="windowSplashScreenAnimatedIcon"\s*>[^<]*</item>""",
    setOf(RegexOption.IGNORE_CASE),
)

private val iconBackgroundColorItemRegex = Regex(
    """<item\s+name="windowSplashScreenIconBackgroundColor"\s*>[^<]*</item>""",
    setOf(RegexOption.IGNORE_CASE),
)

/**
 * The GitHub splash icon is the launcher foreground only; its dark backdrop is
 * the system-drawn windowSplashScreenIconBackgroundColor. HyperOS renders that
 * backdrop as a square instead of applying the launcher mask, so bake a
 * circular backdrop into the splash drawable and make the system backdrop blend
 * into the splash background.
 */
@Suppress("unused")
val roundedSplashIconGithubPatch = patch(
    name = "Round splash icon",
    description = "Fixes the square GitHub splash screen icon on HyperOS/MIUI by using a " +
        "self-contained circular icon.",
    default = false,
) {
    category("Theme")

    compatibleWith(COMPATIBILITY_GITHUB)

    execute {
        val stylesFile = resourceFile("res/values/styles.xml")
        val styles = stylesFile.readText()
        val splashTheme = splashThemeRegex.find(styles)?.value
            ?: throw PatchException("Could not find the GitHub splash screen theme.")

        val updatedTheme = splashTheme
            .replace(
                animatedIconItemRegex,
                """<item name="windowSplashScreenAnimatedIcon">@drawable/$SPLASH_DRAWABLE_NAME</item>""",
            )
            .replace(
                iconBackgroundColorItemRegex,
                """<item name="windowSplashScreenIconBackgroundColor">@color/backgroundPrimary</item>""",
            )

        if (!updatedTheme.contains(
                """name="windowSplashScreenAnimatedIcon">@drawable/$SPLASH_DRAWABLE_NAME</item>""",
            )
        ) {
            throw PatchException("Could not update the GitHub splash screen icon.")
        }

        if (!updatedTheme.contains(
                """name="windowSplashScreenIconBackgroundColor">@color/backgroundPrimary</item>""",
            )
        ) {
            throw PatchException("Could not update the GitHub splash screen icon background.")
        }

        stylesFile.writeText(styles.replace(splashTheme, updatedTheme))

        val splashDrawableFile = resourceFile(
            "res/drawable/$SPLASH_DRAWABLE_NAME.xml",
            false,
        )
        splashDrawableFile.parentFile?.mkdirs()
        splashDrawableFile.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <vector xmlns:android="http://schemas.android.com/apk/res/android"
                android:width="108dp"
                android:height="108dp"
                android:viewportWidth="95.652176"
                android:viewportHeight="95.652176">
                <path
                    android:fillColor="@color/ic_launcher_background"
                    android:pathData="M47.826088,16.326088 A31.5,31.5 0,1 1,47.826088,79.326088 A31.5,31.5 0,1 1,47.826088,16.326088 Z" />
                <group
                    android:translateX="25.826086"
                    android:translateY="25.826086">
                    <path
                        android:fillColor="#ffffff"
                        android:fillType="evenOdd"
                        android:pathData="M22,0.5C9.845,0.5 0,10.3646 0,22.5438C0,32.2982 6.2975,40.5371 15.0425,43.4579C16.1425,43.6508 16.555,42.9895 16.555,42.4108C16.555,41.8873 16.5275,40.1513 16.5275,38.3051C11,39.3247 9.57,36.955 9.13,35.715C8.8825,35.0812 7.81,33.1248 6.875,32.6013C6.105,32.188 5.005,31.1685 6.8475,31.1409C8.58,31.1134 9.8175,32.7391 10.23,33.4004C12.21,36.7345 15.3725,35.7977 16.6375,35.219C16.83,33.7862 17.4075,32.8217 18.04,32.2707C13.145,31.7196 8.03,29.8183 8.03,21.3865C8.03,18.9893 8.8825,17.0053 10.285,15.4622C10.065,14.9111 9.295,12.6517 10.505,9.6206C10.505,9.6206 12.3475,9.042 16.555,11.8801C18.315,11.3841 20.185,11.1361 22.055,11.1361C23.925,11.1361 25.795,11.3841 27.555,11.8801C31.7625,9.0144 33.605,9.6206 33.605,9.6206C34.815,12.6517 34.045,14.9111 33.825,15.4622C35.2275,17.0053 36.08,18.9617 36.08,21.3865C36.08,29.8458 30.9375,31.7196 26.0425,32.2707C26.84,32.9595 27.5275,34.2822 27.5275,36.3488C27.5275,39.2971 27.5,41.6668 27.5,42.4108C27.5,42.9895 27.9125,43.6783 29.0125,43.4579C37.7025,40.5371 44,32.2707 44,22.5438C44,10.3646 34.155,0.5 22,0.5Z" />
                </group>
            </vector>
            """.trimIndent() + "\n",
        )
    }
}
