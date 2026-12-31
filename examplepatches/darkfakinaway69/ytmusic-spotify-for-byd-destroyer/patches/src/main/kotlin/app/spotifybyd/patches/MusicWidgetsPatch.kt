package app.spotifybyd.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import java.io.File

// Music widgets for the home screen, in the look of the BYD Destroyer apps' widgets. The extension (MusicWidgets) draws
// them and runs their buttons through the app's own player, which it connects to like the cluster relay does.
// - YouTube Music: its player allowlist also lets in YouTube Music itself, and each page it loads is also handed to
//   the extension, which reads the home page's covers (quick picks).
// - Spotify: its player allowlist lets in Spotify itself as Waze (with command caller renaming), its lyrics service
//   is hooked (shared with "Live card: Now playing support"), and quick picks are read from its media browser.
// - A receiver for each widget, one for their buttons, and a provider that starts them with the app.
// - The layouts, the font (Google Sans Flex, OFL) and the previews: resources/byd-widgets.

/** The request for one of YouTube Music's pages (its cache key, of all things the page depends on). */
internal object BrowseRequestFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("browseId"),
        string("continuation"),
        string("browseNotificationsParams"),
    ),
)

/** Where such a request and the page that came for it are together: (request, page, ...). */
internal object BrowsePageFingerprint : Fingerprint(
    custom = { method, _ ->
        method.parameterTypes.size == 3 && method.returnType != "V" && method.name != "<init>" &&
            method.parameterTypes[0].toString() == BrowseRequestFingerprint.method.definingClass &&
            !method.parameterTypes[1].startsWith("Lj")
    },
)

private const val HOME = "Lapp/spotifybyd/extension/widget/HomePage;"
private const val WIDGETS = "Lapp/spotifybyd/extension/widget/MusicWidgets;"
private const val PACKAGE = "app.spotifybyd.extension.widget"
private const val FILES = "byd-widgets"
private const val LAUNCHER = "com.gil.byd.destroyer.launcher"

/** [id]: its class in MusicWidget and its files; sizes in dp: when it is added, and the smallest it can be made. */
private class Widget(val id: String, val label: String, val width: Int, val height: Int, val leastWidth: Int, val leastHeight: Int) {
    val file get() = "byd_widget_" + id.replace(Regex("(?<=[a-z])(?=[A-Z])"), "_").lowercase()
}

private val ALL = listOf(
    Widget("SongStrip", "Song strip", 370, 84, 130, 72),
    Widget("Player", "Player", 370, 200, 140, 84),
    Widget("BigCover", "Big cover", 370, 300, 120, 120),
    Widget("TallCover", "Tall cover", 185, 300, 120, 160),
    Widget("SongAndKeys", "Song and keys", 370, 84, 140, 80),
    Widget("LyricsAndKeys", "Lyrics and keys", 370, 300, 140, 110),
    Widget("KaraokeBar", "Karaoke bar", 764, 200, 250, 96),
    Widget("UpNext", "Up next", 370, 176, 140, 72),
    Widget("PlayerAndUpNext", "Player and up next", 370, 260, 140, 150),
    Widget("QuickPicks", "Quick picks", 370, 240, 110, 96),
    Widget("Dashboard", "Music dashboard", 764, 300, 300, 180),
)

@Suppress("unused")
val musicWidgetsPatch = patch(
    name = "Music widgets",
    description = "Adds 11 home screen widgets to YouTube Music and Spotify in the look of the BYD Destroyer apps' widgets: " +
        "players, lyrics, up next, quick picks and a dashboard. Each one adapts to the size you give it. YouTube Music " +
        "lyrics need Morphe's Third-party lyrics patch; Spotify uses its own lyrics.",
) {
    compatibleWith(COMPATIBILITY_SPOTIFY, COMPATIBILITY_YOUTUBE_MUSIC)
    extendWith(EXTENSION)

    execute {
        if (isSpotify) {
            allowSpotifyCaller(OnGetRootFingerprint.method, WIDGETS, "Music widgets")
            renameSpotifyCommandCaller("Music widgets")
            spotifyLyrics()
        } else {
            allowYouTubeMusicCaller(WIDGETS)

            // The home page, whenever YouTube Music loads it (from the net or its cache): its covers are the quick picks.
            // Every page becomes an object that holds the page's protobuf message; the request's method shows its class.
            val page = BrowsePageFingerprint.method.parameterTypes[1].toString()
            val made = mutableClassDefBy(page).methods.singleOrNull { it.name == "<init>" && it.parameterTypes.size == 1 }
                ?: throw PatchException("Music widgets: YouTube Music's page has an unknown layout.")
            made.addInstructions(0, "invoke-static/range { p1 .. p1 }, $HOME->loaded(Ljava/lang/Object;)V")
        }

        fun bundled(name: String) = object {}.javaClass.classLoader.getResourceAsStream("$FILES/$name")
            ?: throw PatchException("Music widgets: $name is missing in the patches file.")
        fun write(target: File, name: String) {
            target.parentFile.mkdirs()
            bundled(name).use { from -> target.outputStream().use(from::copyTo) }
        }
        for (name in listOf("layout/byd_widget.xml", "layout/byd_widget_zone.xml", "drawable/byd_widget_ground.xml", "drawable/byd_widget_press.xml")) {
            write(resourceFile("res/$name"), "res/$name")
        }
        for (name in listOf("google_sans_400.ttf", "google_sans_500.ttf", "google_sans_700.ttf", "google-sans-flex-OFL.txt")) {
            write(resourceFile("assets/byd-widgets/$name"), "assets/$name")
        }
        for (w in ALL) {
            write(resourceFile("res/drawable-nodpi/${w.file}_preview.webp"), "res/drawable-nodpi/${w.file}_preview.webp")
            resourceFile("res/xml/${w.file}.xml").apply { parentFile.mkdirs() }.writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
                    android:initialLayout="@layout/byd_widget"
                    android:minWidth="${w.width}dp"
                    android:minHeight="${w.height}dp"
                    android:minResizeWidth="${w.leastWidth}dp"
                    android:minResizeHeight="${w.leastHeight}dp"
                    android:previewImage="@drawable/${w.file}_preview"
                    android:resizeMode="horizontal|vertical"
                    android:updatePeriodMillis="1800000"
                    android:widgetCategory="home_screen" />
                """.trimIndent() + "\n",
            )
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            val packageName = manifest.root.attribute("package")
                ?: if (isSpotify) "com.spotify.music" else "com.google.android.apps.youtube.music"
            // From Android 11 on an app only sees the apps it names: without this the widgets can't ask BYD Destroyer
            // Launcher for its colours, and keep their own on its home screen.
            val queries = manifest.elements("queries").firstOrNull() ?: manifest.root.appendChild("queries")
            if (queries.children("package").none { it.attribute("android:name") == LAUNCHER }) {
                queries.appendChild("package") { setAttribute("android:name", LAUNCHER) }
            }
            val application = manifest.elements("application").first()
            for (w in ALL) {
                application.appendChild("receiver") {
                    setAttribute("android:name", "$PACKAGE.MusicWidget\$${w.id}")
                    setAttribute("android:label", w.label)
                    setAttribute("android:exported", "true")
                    appendChild("intent-filter") {
                        appendChild("action") { setAttribute("android:name", "android.appwidget.action.APPWIDGET_UPDATE") }
                    }
                    appendChild("meta-data") {
                        setAttribute("android:name", "android.appwidget.provider")
                        setAttribute("android:resource", "@xml/${w.file}")
                    }
                }
            }
            application.appendChild("receiver") {
                setAttribute("android:name", "$PACKAGE.WidgetTap")
                setAttribute("android:exported", "false")
            }
            application.appendChild("provider") {
                setAttribute("android:name", "$PACKAGE.WidgetStarter")
                setAttribute("android:authorities", "$packageName.spotifybyd.widgets")
                setAttribute("android:exported", "false")
            }
        }
    }
}
