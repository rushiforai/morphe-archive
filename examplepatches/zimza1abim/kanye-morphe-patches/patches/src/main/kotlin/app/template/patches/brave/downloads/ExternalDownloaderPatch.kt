package app.template.patches.brave.downloads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.brave.ANDROID_NS
import app.template.patches.brave.PreferenceSetSummaryFingerprint
import app.template.patches.brave.BRAVE_PACKAGE_NAME
import app.template.patches.brave.addStrings
import app.template.patches.brave.ensureActivity
import com.android.tools.smali.dexlib2.Opcode
import java.io.File

private const val RUNTIME = "Lapp/fontism/extension/brave/BraveExternalDownloader;"
private const val ACTIVITY = "app.fontism.extension.brave.BraveExternalDownloaderActivity"
private const val DOWNLOAD_ITEM = "Lorg/chromium/chrome/browser/download/DownloadItem;"
private const val GURL = "Lorg/chromium/url/GURL;"
private const val PREFERENCE = "Landroidx/preference/Preference;"
private const val SETTINGS = "Lorg/chromium/chrome/browser/download/settings/BraveDownloadSettings;"

/** This patch is verified only against Brave 1.102.72. Other Brave patches keep the shared list. */
private fun braveExternalDownloaderCompatibility() = Compatibility(
    name = "Brave Browser",
    packageName = BRAVE_PACKAGE_NAME,
    apkFileType = ApkFileType.APK,
    targets = listOf(AppTarget(version = "1.102.72")),
)

private object DownloadCreatedFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/download/DownloadManagerService;",
    name = "onDownloadItemCreated",
    returnType = "V",
    parameters = listOf(DOWNLOAD_ITEM),
)

private object AndroidDownloadFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/download/DownloadController;",
    name = "enqueueAndroidDownloadManagerRequest",
    returnType = "V",
    parameters = listOf(GURL, "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", GURL),
)

private object DownloadSettingsCreateFingerprint : Fingerprint(
    definingClass = SETTINGS,
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf("automatically_open_when_possible", "enable_parallel_downloading"),
)

private val externalDownloaderHooksPatch = bytecodePatch {
    compatibleWith(braveExternalDownloaderCompatibility())
    extendWith("extensions/extension.mpe")

    execute {
        val created = DownloadCreatedFingerprint.match().method
        val createdImpl = created.implementation ?: throw PatchException("onDownloadItemCreated has no code")
        if (createdImpl.registerCount != 2) {
            throw PatchException("Unexpected onDownloadItemCreated registers: ${createdImpl.registerCount}")
        }
        // p1 is unused by the original body, so the handoff result can reuse it.
        created.addInstructions(
            0,
            """
                invoke-static {p1}, $RUNTIME->onCreated(Ljava/lang/Object;)Z
                move-result p1
                if-eqz p1, :brave_external_created
                return-void
                :brave_external_created
                nop
            """,
        )

        val enqueue = AndroidDownloadFingerprint.match().method
        val enqueueImpl = enqueue.implementation ?: throw PatchException("enqueueAndroidDownloadManagerRequest has no code")
        if (enqueueImpl.registerCount < 7) {
            throw PatchException("Unexpected enqueue registers: ${enqueueImpl.registerCount}")
        }
        enqueue.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p5}, $RUNTIME->onAndroidDownload(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :brave_external_enqueue
                return-void
                :brave_external_enqueue
                nop
            """,
        )

        val settings = DownloadSettingsCreateFingerprint.match().method
        val settingsImpl = settings.implementation ?: throw PatchException("BraveDownloadSettings create has no code")
        val returns = settingsImpl.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
        val exit = returns.singleOrNull()?.index
            ?: throw PatchException("Expected one BraveDownloadSettings exit: ${returns.size}")
        settings.addInstructions(
            exit,
            "invoke-static {p0}, $RUNTIME->bindSettings(Ljava/lang/Object;)V",
        )

        val symbols = resolveDownloadSymbols()
        val runtime = mutableClassDefBy(RUNTIME)
        val symbolsMethod = runtime.methods.singleOrNull { it.name == "symbols" }
            ?: throw PatchException("symbols() not found")
        symbolsMethod.addInstructions(
            0,
            """
                const-string v0, "$symbols"
                return-object v0
            """,
        )

        // Brave obfuscates Preference.setSummary, so the runtime's bridge calls it directly.
        val setSummary = PreferenceSetSummaryFingerprint.match().method
        val bridge = runtime.methods.singleOrNull { it.name == "summaryBridge" }
            ?: throw PatchException("summaryBridge not found")
        bridge.addInstructions(
            0,
            """
                check-cast p0, $PREFERENCE
                invoke-virtual {p0, p1}, $PREFERENCE->${setSummary.name}(Ljava/lang/CharSequence;)V
                return-void
            """,
        )
    }
}

@Suppress("unused")
val braveExternalDownloaderPatch = resourcePatch(
    name = "Brave external downloader",
    description = "Sends downloads to another app. Off until you turn it on in Downloads settings.",
    default = false,
) {
    compatibleWith(braveExternalDownloaderCompatibility())
    dependsOn(externalDownloaderHooksPatch)

    execute {
        val targetPackage = document("AndroidManifest.xml").use { manifest ->
            manifest.documentElement.getAttribute("package")
        }
        if (targetPackage != BRAVE_PACKAGE_NAME) {
            throw PatchException("Unexpected Brave package: $targetPackage")
        }

        addStrings(
            Triple("brave_external_downloader_title", "External downloader", "외부 다운로더"),
            Triple("brave_external_downloader_summary", "Send downloads to another app", "다른 앱으로 다운로드 보내기"),
            Triple("brave_external_downloader_app", "Downloader app", "다운로더 앱"),
            Triple("brave_external_downloader_ask", "Always ask", "항상 묻기"),
            Triple("brave_external_downloader_size", "Minimum size", "최소 크기"),
            Triple("brave_external_downloader_size_all", "All files", "모든 파일"),
            Triple("brave_external_downloader_size_custom", "Custom MiB", "직접 입력 (MiB)"),
            Triple("brave_external_downloader_size_save", "Save", "저장"),
            Triple("brave_external_downloader_none", "No downloader app found", "다운로더 앱이 없습니다"),
            Triple("brave_external_downloader_chooser", "Download with", "다운로드 앱 선택"),
        )

        decode("res/xml")
        val candidates = get("res/xml").listFiles { file ->
            if (!file.isFile || file.extension != "xml") return@listFiles false
            val content = file.readText()
            content.contains("android:key=\"automatically_open_when_possible\"") &&
                content.contains("android:key=\"enable_parallel_downloading\"")
        }.orEmpty()
        val settings = candidates.singleOrNull()
            ?: throw PatchException(
                "Brave Downloads settings resource fingerprint mismatch: candidates=${candidates.map(File::getName)}",
            )

        document("res/xml/${settings.name}").use { preferences ->
            fun alreadyAdded(key: String) = preferences.getElementsByTagName("*").let { nodes ->
                (0 until nodes.length).any { index ->
                    val attributes = nodes.item(index).attributes
                    attributes?.getNamedItemNS(ANDROID_NS, "key")?.nodeValue == key ||
                        attributes?.getNamedItem("android:key")?.nodeValue == key
                }
            }
            if (!alreadyAdded("brave_external_downloader")) {
                preferences.documentElement.appendChild(
                    preferences.createElement("org.chromium.components.browser_ui.settings.ChromeSwitchPreference").apply {
                        setAttributeNS(ANDROID_NS, "android:key", "brave_external_downloader")
                        setAttributeNS(ANDROID_NS, "android:title", "@string/brave_external_downloader_title")
                        setAttributeNS(ANDROID_NS, "android:summary", "@string/brave_external_downloader_summary")
                        setAttributeNS(ANDROID_NS, "android:defaultValue", "false")
                        setAttributeNS(ANDROID_NS, "android:persistent", "false")
                    },
                )
            }
            if (!alreadyAdded("brave_external_downloader_app")) {
                preferences.documentElement.appendChild(
                    preferences.createElement("Preference").apply {
                        setAttributeNS(ANDROID_NS, "android:key", "brave_external_downloader_app")
                        setAttributeNS(ANDROID_NS, "android:title", "@string/brave_external_downloader_app")
                        setAttributeNS(ANDROID_NS, "android:summary", "@string/brave_external_downloader_ask")
                        setAttributeNS(ANDROID_NS, "android:persistent", "false")
                    },
                )
            }
            if (!alreadyAdded("brave_external_downloader_size")) {
                preferences.documentElement.appendChild(
                    preferences.createElement("Preference").apply {
                        setAttributeNS(ANDROID_NS, "android:key", "brave_external_downloader_size")
                        setAttributeNS(ANDROID_NS, "android:title", "@string/brave_external_downloader_size")
                        setAttributeNS(ANDROID_NS, "android:summary", "1 MiB")
                        setAttributeNS(ANDROID_NS, "android:persistent", "false")
                    },
                )
            }
        }

        ensureActivity(ACTIVITY, "@android:style/Theme.Material.Light.NoActionBar")
    }
}
