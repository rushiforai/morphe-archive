package app.template.patches.chromium.downloads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE
import app.template.patches.shared.Constants.COMPATIBILITY_LEMUR_BROWSER
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

internal const val EXTERNAL_DOWNLOADS = "Lapp/template/extension/chromiumdownloads/ExternalDownloads;"
private const val GURL = "Lorg/chromium/url/GURL;"
private const val OTR_PROFILE_ID = "Lorg/chromium/chrome/browser/profiles/OtrProfileId;"

// The parameters of DownloadInfo.createDownloadInfo, a @CalledByNative factory (name kept for JNI), as the extension's
// capture(...) takes them: Chromium types are passed as Object. A changed list fails the patch instead of the app.
internal val CREATE_DOWNLOAD_INFO_PARAMETERS = listOf(
    "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", GURL, "Ljava/lang/String;", "J", "J",
    OTR_PROFILE_ID, "I", "I", "Z", "Z", "Z", "Z", GURL, GURL, "J", "J", "I", "Z", "I", "Z", "Z",
)

internal object CreateDownloadInfoFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/download/DownloadInfo;",
    name = "createDownloadInfo",
    returnType = "Lorg/chromium/chrome/browser/download/DownloadInfo;",
)

// @CalledByNative right after native built the new item's DownloadInfo, on the same (UI) thread.
internal object DownloadItemCreatedFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/download/DownloadManagerService;",
    name = "onDownloadItemCreated",
    returnType = "V",
    parameters = listOf("Lorg/chromium/chrome/browser/download/DownloadItem;"),
)

// @CalledByNative for every later change of an item, including the target path being set after the browser's prompts.
internal object DownloadItemUpdatedFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/download/DownloadManagerService;",
    name = "onDownloadItemUpdated",
    returnType = "V",
    parameters = listOf("Lorg/chromium/chrome/browser/download/DownloadItem;"),
)

internal object ChromeApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/base/SplitChromeApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

@Suppress("unused")
val externalDownloadManagerPatch = bytecodePatch(
    name = "External download manager",
    description = "Lets you send downloads to another app, such as a download manager.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BRAVE, COMPATIBILITY_LEMUR_BROWSER)

    extendWith("extensions/chromiumdownloads.mpe")

    execute {
        // 1. The resumed activity shows the chooser.
        ChromeApplicationOnCreateFingerprint.method.addInstructionsChecked(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTERNAL_DOWNLOADS->onApplicationCreate(Landroid/app/Application;)V",
        )

        // 2. Every built DownloadInfo is recorded. The factory is static, so p0..pN are exactly its arguments.
        val create = CreateDownloadInfoFingerprint.method
        val parameters = create.parameterTypes.map(CharSequence::toString)
        if (parameters != CREATE_DOWNLOAD_INFO_PARAMETERS) {
            throw PatchException("createDownloadInfo parameters changed: $parameters")
        }
        // Its first call reads the URL's spec for the MIME remap; the extension calls the same getter by name.
        val specCall = create.instructions.firstOrNull { it.opcode == Opcode.INVOKE_VIRTUAL }
        val specRef = (specCall as? ReferenceInstruction)?.reference as? MethodReference
        if (specRef == null || specRef.definingClass != GURL || specRef.returnType != "Ljava/lang/String;" ||
            specRef.parameterTypes.isNotEmpty()
        ) {
            throw PatchException("createDownloadInfo no longer starts by reading the URL spec")
        }
        val remap = create.instructions.firstOrNull { it.opcode == Opcode.INVOKE_STATIC }
        if (((remap as? ReferenceInstruction)?.reference as? MethodReference)?.name != "remapGenericMimeType") {
            throw PatchException("createDownloadInfo: the spec is no longer passed to remapGenericMimeType")
        }
        val captureDescriptor = parameters.joinToString("") { if (it == GURL || it == OTR_PROFILE_ID) "Ljava/lang/Object;" else it }
        val lastRegister = parameters.sumOf { if (it == "J" || it == "D") 2 else 1 } - 1
        create.addInstructionsChecked(
            0,
            "invoke-static/range { p0 .. p$lastRegister }, $EXTERNAL_DOWNLOADS->capture($captureDescriptor)V",
        )

        // 3. The new item gets the chooser once its target is set (the extension filters what qualifies).
        DownloadItemCreatedFingerprint.method.addInstructionsChecked(
            0,
            "invoke-static { }, $EXTERNAL_DOWNLOADS->onItemCreated()V",
        )
        DownloadItemUpdatedFingerprint.method.addInstructionsChecked(
            0,
            "invoke-static { }, $EXTERNAL_DOWNLOADS->onItemUpdated()V",
        )

        // 4. The extension learns this build's name for GURL's spec getter.
        val getter = mutableClassDefBy(EXTERNAL_DOWNLOADS).methods.single { it.name == "specGetter" }
        val implementation = getter.implementation ?: throw PatchException("specGetter has no code")
        implementation.addInstruction(0, BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, 0, ImmutableStringReference(specRef.name)))
        implementation.addInstruction(1, BuilderInstruction11x(Opcode.RETURN_OBJECT, 0))
    }
}
