import app.template.patches.browser.volumekeys.BROWSER_ACTIVITIES
import app.template.patches.browser.volumekeys.VOLUME_KEY_SCROLL
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val LINK_CALLS = "Lapp/template/extension/cleanlinks/LinkCalls;"
private const val CLIPBOARD = "Landroid/content/ClipboardManager;"
private const val CLIP = "Landroid/content/ClipData;"
private const val SEND_INTENT = "Landroid/content/Intent;"
private const val TEXT = "Ljava/lang/String;"

private const val COPY = "$CLIPBOARD->setPrimaryClip($CLIP)V"
private const val CLEAN_COPY = "$LINK_CALLS->setPrimaryClip($CLIPBOARD$CLIP)V"
private const val EXTRA = "$SEND_INTENT->putExtra($TEXT$TEXT)$SEND_INTENT"
private const val CLEAN_EXTRA = "$LINK_CALLS->putExtra($SEND_INTENT$TEXT$TEXT)$SEND_INTENT"

/** "Scroll with volume keys" and "Strip tracking parameters" (Brave's own link patch: BravePortBSmokeTest). */
class BrowserExtrasSmokeTest {

    @TempDir
    lateinit var workDir: File

    private val scroll = "Scroll with volume keys"
    private val links = "Strip tracking parameters"

    private fun patched(slug: String, pkg: String, version: String, vararg patches: String): List<ClassDef> {
        val root = repoRoot()
        val apk = File(root, "apks/$slug/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        return applyPatches(
            apk = apk, workDir = workDir, pkg = pkg, version = version,
            patchNames = patches.toSet(), allPatches = loadAllPatches(newestPatchBundle(root)),
        )
    }

    private fun List<ClassDef>.appMethodsCalling(target: String): List<Method> = methodsWithCodeWhere { m ->
        !m.definingClass.startsWith("Lapp/template/extension/") && m.instructions().any { it.methodRef()?.toString() == target }
    }

    private fun Method.calls(target: String) = instructions().count { it.methodRef()?.toString() == target }

    /** The activity and the event go in, the answer replaces the event, and the stock code follows unchanged. */
    private fun assertVolumeKeysScroll(classes: List<ClassDef>, activity: String) {
        assertTrue(activity in BROWSER_ACTIVITIES)
        val dispatch = classes.single { it.type == activity }.method("dispatchKeyEvent", listOf("Landroid/view/KeyEvent;"))
        val event = dispatch.implementation!!.registerCount - 1
        val hook = "$VOLUME_KEY_SCROLL->translate(Landroid/app/Activity;Landroid/view/KeyEvent;)Landroid/view/KeyEvent;"
        assertInserted(
            "dispatchKeyEvent", dispatch,
            mapOf(0 to listOf("invoke-static/range v${event - 1}..+2 $hook", "move-result-object v$event")),
        )
        assertEquals(listOf(dispatch.definingClass), classes.appMethodsCalling(hook).map { it.definingClass }, "hooked activities")
    }

    /**
     * Exactly [copies] clipboard and [shares] text extra calls go through the extension with the registers they had,
     * and nothing else changed in those methods. [stockCopies] clipboard calls stay stock.
     */
    private fun assertLinksCleaned(classes: List<ClassDef>, copies: Int, shares: Int, stockCopies: Map<String, Int>): Set<String> {
        val copying = classes.appMethodsCalling(CLEAN_COPY)
        val sharing = classes.appMethodsCalling(CLEAN_EXTRA)
        assertEquals(copies, copying.sumOf { it.calls(CLEAN_COPY) }, "copies in ${copying.map { "${it.definingClass}->${it.name}" }}")
        assertEquals(shares, sharing.sumOf { it.calls(CLEAN_EXTRA) }, "text extras in ${sharing.map { "${it.definingClass}->${it.name}" }}")
        for (method in (copying + sharing).distinct()) {
            val label = "${method.definingClass}->${method.name}"
            val expected = stockOf(method).code().map { line ->
                val target = when {
                    line.endsWith(" $COPY") && method in copying -> COPY to CLEAN_COPY
                    line.endsWith(" $EXTRA") && method in sharing -> EXTRA to CLEAN_EXTRA
                    else -> return@map line
                }
                line.replace("invoke-virtual", "invoke-static").replace(target.first, target.second)
            }
            assertEquals(expected, method.code(), "$label: more than the redirected calls changed")
        }
        for (method in sharing) assertTrue("android.intent.action.SEND" in method.strings(), "${method.definingClass}->${method.name} sends nothing")
        assertEquals(
            stockCopies, classes.appMethodsCalling(COPY).groupBy({ it.definingClass }, { it.calls(COPY) }).mapValues { it.value.sum() },
            "copies left stock",
        )
        assertTrue(classes.single { it.type == LINK_CALLS }.methods.filter { it.name == "setPrimaryClip" || it.name == "putExtra" }
            .all { AccessFlags.STATIC.isSet(it.accessFlags) }, "LinkCalls is static")
        return (copying + sharing).map { "${it.definingClass}->${it.name}" }.toSet()
    }

    @Test
    fun `Brave scrolls with the volume keys`() {
        val classes = patched("brave", "com.brave.browser", "1.101.68", scroll)
        assertVolumeKeysScroll(classes, "Lorg/chromium/chrome/browser/ChromeTabbedActivity;")
    }

    @Test
    fun `Lemur scrolls with the volume keys and cleans copied and shared links`() {
        val classes = patched("lemurbrowser", "com.lemurbrowser.exts", "2.7.6.049", scroll, links)
        assertVolumeKeysScroll(classes, "Lorg/chromium/chrome/browser/ChromeTabbedActivity;")

        val stockCopies = classes.appMethodsCalling(COPY).groupBy({ it.definingClass }, { it.calls(COPY) }).mapValues { it.value.sum() }
        assertEquals(5, stockCopies.values.sum(), "the PDF viewer's, Compose's and three small copies are not Chromium's clipboard: $stockCopies")
        assertLinksCleaned(classes, copies = 1, shares = 6, stockCopies = stockCopies)
        // Chromium's clipboard wrapper, the share sheet's intent and the selected text.
        assertEquals(CLIP, classes.appMethodsCalling(CLEAN_COPY).single().parameterTypes.single().toString())
        val sharing = classes.appMethodsCalling(CLEAN_EXTRA)
        assertEquals(setOf(SEND_INTENT to 5, "V" to 1), sharing.map { it.returnType to it.calls(CLEAN_EXTRA) }.toSet())
        assertTrue("org.chromium.chrome.browser.share_origin" in sharing.single { it.returnType == SEND_INTENT }.strings())
    }

    @Test
    fun `Firefox scrolls with the volume keys and cleans copied and shared links`() {
        val classes = patched("firefox", "org.mozilla.firefox", "162.0.2", scroll, links)
        assertVolumeKeysScroll(classes, "Lorg/mozilla/fenix/HomeActivity;")

        val changed = assertLinksCleaned(
            classes, copies = 12, shares = 10,
            stockCopies = mapOf(
                "Landroidx/preference/Preference\$e;" to 1,
                "Lorg/mozilla/fenix/perf/ProfilerViewModel\$handleProfileSaveInternal\$1\$1;" to 1,
                "Lorg/mozilla/fenix/settings/logins/ui/LoginsMiddleware;" to 2,
            ),
        )
        val kept = setOf(
            "Lorg/mozilla/fenix/share/DefaultShareController;->handleShareToApp",
            "Lorg/mozilla/fenix/components/share/ContextShareDelegate;->shareWithChooserActions",
            "Lorg/mozilla/gecko/Clipboard;->c",
        )
        assertTrue(changed.containsAll(kept), "not changed: ${kept - changed}")
        // The long-press menu's "Share link" and the web page's own share button.
        val strings = classes.appMethodsCalling(CLEAN_EXTRA).map { it.strings() }
        assertEquals(1, strings.count { "createShareLinkCandidate" in it }, "Share link")
        assertEquals(1, strings.count { "share" in it && "android.intent.extra.SUBJECT" in it && "android.intent.extra.TITLE" !in it }, "share helper")
    }

    @Test
    fun `Firefox Focus cleans copied and shared links`() {
        val classes = patched("firefox-focus", "org.mozilla.focus", "162.0.2", links)
        val changed = assertLinksCleaned(classes, copies = 7, shares = 6, stockCopies = mapOf("Landroidx/preference/Preference\$e;" to 1))
        assertTrue("Lorg/mozilla/gecko/Clipboard;->c" in changed, "$changed")
        assertEquals(2, changed.count { it.startsWith("Lorg/mozilla/focus/fragment/BrowserFragment\$customizeToolbar\$") }, "the toolbar's copy and share")
    }

    @Test
    fun `Via cleans copied and shared links and leaves download links whole`() {
        val classes = patched("via", "mark.via.gp", "7.7.0", links)
        assertLinksCleaned(classes, copies = 1, shares = 3, stockCopies = mapOf("Lmark/via/browser/PageImageActions;" to 1))

        val copy = classes.appMethodsCalling(CLEAN_COPY).single()
        assertTrue("android.content.extra.IS_SENSITIVE" in copy.strings(), "the clip is marked sensitive before the call")
        // The hand-over to an external download manager: the instance method (Context, String)Z.
        val download = classes.theMethod("download hand-over") { m ->
            m.returnType == "Z" && m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", TEXT) &&
                m.calls(EXTRA) == 1 && "android.intent.action.SEND" in m.strings()
        }
        assertEquals(stockOf(download).code(), download.code(), "download hand-over")
    }
}
