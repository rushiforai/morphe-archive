package app.template.patches.brave.downloads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.brave.ANDROID_NS
import app.template.patches.brave.PreferenceSetSummaryFingerprint
import app.template.patches.brave.BRAVE_PACKAGE_NAME
import app.template.patches.brave.addStrings
import app.template.patches.brave.braveVersionsFrom
import app.template.patches.brave.ensureActivity
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import java.io.File

private const val RUNTIME = "Lapp/fontism/extension/brave/BraveExternalDownloader;"
private const val ACTIVITY = "app.fontism.extension.brave.BraveExternalDownloaderActivity"
private const val DOWNLOAD_ITEM = "Lorg/chromium/chrome/browser/download/DownloadItem;"
private const val GURL = "Lorg/chromium/url/GURL;"
private const val PREFERENCE = "Landroidx/preference/Preference;"
private const val SETTINGS = "Lorg/chromium/chrome/browser/download/settings/BraveDownloadSettings;"
private const val CONTEXT_MENU_PARAMS =
    "Lorg/chromium/components/embedder_support/contextmenu/ContextMenuParams;"
private const val JNI_NATIVES = "LJ/N;"

/** The download classes this patch hooks were first verified in this release. */
private const val FIRST_VERSION = "1.102.72"

/** Supported Brave releases from [FIRST_VERSION] on, so a release the compat check adds is included. */
private fun braveExternalDownloaderCompatibility() = Compatibility(
    name = "Brave Browser",
    packageName = BRAVE_PACKAGE_NAME,
    apkFileType = ApkFileType.APK,
    targets = braveVersionsFrom(FIRST_VERSION).map { AppTarget(version = it) },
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

/**
 * Native code calls this when a download starts from a tab that has nothing else to show, such as
 * a link opened from another app. The downloads screen it opens would cover the picker.
 */
private object OpenDownloadsPageFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/download/DownloadManagerService;",
    name = "openDownloadsPage",
    returnType = "V",
    parameters = listOf("Lorg/chromium/chrome/browser/profiles/OtrProfileId;", "I"),
)

/** Brave's "Download again?" prompt for a file it already has. Native code waits for the answer. */
private object DuplicateDialogFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/download/DuplicateDownloadDialogBridge;",
    name = "showDialog",
    returnType = "V",
)

private object DownloadSettingsCreateFingerprint : Fingerprint(
    definingClass = SETTINGS,
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf("automatically_open_when_possible", "enable_parallel_downloading"),
)

/**
 * The context menu populator's click handler. The populator is the class that reads a
 * ContextMenuParams field and whose (int)boolean handler reaches the JNI dispatcher for the native
 * download of a saved link, image or video. Identifying it by structure keeps the obfuscated class
 * name out of the patch.
 */
private fun BytecodePatchContext.contextMenuClickMethod(): MutableMethod {
    val matches = mutableListOf<MutableMethod>()
    classDefForEach { classDef ->
        if (classDef.fields.none { it.type == CONTEXT_MENU_PARAMS }) return@classDefForEach
        classDef.methods.forEach { method ->
            if (AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "Z") return@forEach
            if (method.parameterTypes.map(CharSequence::toString) != listOf("I")) return@forEach
            val startsNativeDownload = method.implementation?.instructions?.any { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == JNI_NATIVES && reference.name == "VJOOZ"
            } == true
            if (!startsNativeDownload) return@forEach
            val mutable = mutableClassDefBy(classDef.type)
            matches += mutable.methods.single {
                it.name == method.name && it.returnType == method.returnType &&
                    it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
            }
        }
    }
    return matches.singleOrNull()
        ?: throw PatchException("Context menu download click not found: ${matches.size} matches")
}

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

        // Brave asks "Download again?" before it creates a download whose file already exists.
        // While the external downloader is on, answer yes for Brave so the download reaches
        // onDownloadItemCreated, where the picker or the chosen app takes it. The answer uses the
        // same native callback Brave's own early exit in showDialog uses, found by its shape.
        val duplicate = DuplicateDialogFingerprint.match().method
        val duplicateImpl = duplicate.implementation ?: throw PatchException("showDialog has no code")
        val duplicateInstructions = duplicateImpl.instructions.toList()
        fun methodRef(i: com.android.tools.smali.dexlib2.iface.instruction.Instruction) =
            (i as? ReferenceInstruction)?.reference as? MethodReference
        val answerIndex = duplicateInstructions.indices.singleOrNull { index ->
            val ref = methodRef(duplicateInstructions[index]) ?: return@singleOrNull false
            duplicateInstructions[index].opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                ref.definingClass == JNI_NATIVES &&
                ref.returnType == "V" && ref.parameterTypes.map { it.toString() } == listOf("I", "J", "J", "Z")
        } ?: throw PatchException("showDialog native answer not found")
        val answer = duplicateInstructions[answerIndex]
        // The selector reaches the call's first register directly or through register moves.
        var selectorRegister = when (answer) {
            is RegisterRangeInstruction -> answer.startRegister
            is FiveRegisterInstruction -> answer.registerC
            else -> throw PatchException("showDialog native answer has an unexpected format")
        }
        var selector: NarrowLiteralInstruction? = null
        for (index in answerIndex - 1 downTo 0) {
            val instruction = duplicateInstructions[index]
            if (instruction !is OneRegisterInstruction || instruction.registerA != selectorRegister) continue
            if (instruction is NarrowLiteralInstruction) {
                selector = instruction
                break
            }
            if (instruction.opcode in setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16) &&
                instruction is TwoRegisterInstruction
            ) {
                selectorRegister = instruction.registerB
                continue
            }
            break
        }
        if (selector == null) throw PatchException("showDialog native selector not found")
        val pointer = duplicateInstructions.subList(0, answerIndex).lastOrNull { instruction ->
            val ref = methodRef(instruction)
            instruction.opcode == Opcode.INVOKE_STATIC && ref != null && ref.returnType == "J" &&
                ref.parameterTypes.size == 1 && ref.parameterTypes[0].toString().startsWith("Lorg/jni_zero/Jni")
        }?.let { methodRef(it) } ?: throw PatchException("showDialog native pointer not found")
        val pointerField = duplicateInstructions.subList(0, answerIndex).lastOrNull { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.IGET_OBJECT && ref?.type == "Lorg/jni_zero/JniRawPtr;"
        }?.let { (it as ReferenceInstruction).reference as FieldReference }
            ?: throw PatchException("showDialog bridge pointer not found")
        // this, window, path, page URL, size (2), exists, profile, callback (2).
        if (duplicate.parameterTypes.size != 7 || duplicateImpl.registerCount < 10 + 6) {
            throw PatchException("Unexpected showDialog registers: ${duplicateImpl.registerCount}")
        }
        val answerRef = methodRef(answer)!!
        duplicate.addInstructions(
            0,
            """
                move-object/from16 v0, p7
                move-wide/from16 v1, p4
                invoke-static {v0, v1, v2}, $RUNTIME->acceptDuplicate(Ljava/lang/Object;J)Z
                move-result v0
                if-eqz v0, :brave_external_duplicate
                const v0, ${selector.narrowLiteral}
                move-object/from16 v1, p0
                iget-object v1, v1, ${pointerField.definingClass}->${pointerField.name}:${pointerField.type}
                invoke-static {v1}, ${pointer.definingClass}->${pointer.name}(${pointer.parameterTypes[0]})J
                move-result-wide v1
                move-wide/from16 v3, p8
                const/4 v5, 0x1
                invoke-static/range {v0 .. v5}, ${answerRef.definingClass}->${answerRef.name}(IJJZ)V
                return-void
                :brave_external_duplicate
                nop
            """,
        )

        val downloadsPage = OpenDownloadsPageFingerprint.match().method
        val downloadsPageImpl = downloadsPage.implementation
            ?: throw PatchException("openDownloadsPage has no code")
        if (!AccessFlags.STATIC.isSet(downloadsPage.accessFlags) ||
            downloadsPageImpl.registerCount <= downloadsPage.parameterTypes.size
        ) {
            throw PatchException("Unexpected openDownloadsPage shape: ${downloadsPageImpl.registerCount} registers")
        }
        downloadsPage.addInstructions(
            0,
            """
                invoke-static {}, $RUNTIME->skipDownloadsPage()Z
                move-result v0
                if-eqz v0, :brave_external_page
                return-void
                :brave_external_page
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

        // Context menu "save link as", "save image" and "save video" start the native download
        // from this click handler; handling the click here keeps Brave's download from starting.
        val menuClick = contextMenuClickMethod()
        val menuImpl = menuClick.implementation ?: throw PatchException("Context menu click has no code")
        if (menuImpl.registerCount < menuClick.parameterTypes.size + 2) {
            throw PatchException("Unexpected context menu click registers: ${menuImpl.registerCount}")
        }
        menuClick.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                move/from16 v1, p1
                invoke-static {v0, v1}, $RUNTIME->onContextMenu(Ljava/lang/Object;I)Z
                move-result v1
                if-eqz v1, :brave_external_menu
                const/4 v1, 0x1
                return v1
                :brave_external_menu
                nop
            """,
        )

        val symbols = resolveDownloadSymbols() + ";" + resolveContextMenuSymbols()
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
            Triple("brave_external_downloader_keep", "Download in Brave", "Brave에서 다운로드"),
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

        // Translucent: the activity draws its own Brave-styled dialog card over the current screen.
        ensureActivity(ACTIVITY, "@android:style/Theme.Translucent.NoTitleBar")
    }
}
