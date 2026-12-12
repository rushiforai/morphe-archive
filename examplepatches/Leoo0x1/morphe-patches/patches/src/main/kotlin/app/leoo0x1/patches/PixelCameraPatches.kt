package app.leoo0x1.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val PIXEL_CAMERA_PACKAGE = "com.google.android.GoogleCamera"

internal val pixelCamera = Compatibility(
    packageName = PIXEL_CAMERA_PACKAGE,
    name = "Pixel Camera",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x4084F4,
    targets = listOf(AppTarget(
        version = "11.3.038.1034874806.21",
        versionCode = 69858666,
        minSdk = 37
    ))
)

private const val PHOTOS_PACKAGE = "com.google.android.apps.photos"
private const val PACKAGE_INFO = "Landroid/content/pm/PackageInfo;"

/**
 * Photos-only review actions and their standard equivalents. Few galleries answer to the standard ones (AOSP Gallery2
 * doesn't), so if nothing does, the intent falls back to [VIEW], which every gallery handles.
 */
private val REVIEW_ACTIONS = listOf(
    "$PHOTOS_PACKAGE.mars.api.ACTION_REVIEW" to "android.provider.action.REVIEW",
    "$PHOTOS_PACKAGE.mars.api.ACTION_REVIEW_SECURE" to "android.provider.action.REVIEW_SECURE",
)

/**
 * The thumbnail tap. Shows "Google Photos required" when the Photos PackageInfo is null:
 *   iget-object vThz, p0, LLauncher;->photos:LPhotosInfo;
 *   invoke-virtual {vThz}, LPhotosInfo;->packageInfo()Landroid/content/pm/PackageInfo;
 *   move-result-object vInfo
 *   …
 *   if-nez vInfo, :launch
 *   (the dialog)
 * then "Photos is disabled" when PhotosInfo.isEnabled() is false, which it also is for a missing package.
 */
private const val VIEW = "android.intent.action.VIEW"

private val photosThumbnailTap = Fingerprint(
    returnType = "V",
    strings = listOf("Cannot find Photos package info. Canceling.", "Photos is disabled. Canceling."),
)

/** The one place every review intent is started from, in the same class as [photosThumbnailTap]. */
private fun photosLaunchIntent(launcher: String) = Fingerprint(
    definingClass = launcher,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Landroid/content/Intent;", "Landroid/view/View;", "Landroid/graphics/Bitmap;"),
    strings = listOf("shared_element_return_transition"),
)

/** PhotosInfo.isEnabled(): getApplicationEnabledSetting("com.google.android.apps.photos") is default or enabled. */
private fun photosEnabled(photosInfo: String) = Fingerprint(
    definingClass = photosInfo,
    returnType = "Z",
    parameters = listOf(),
    strings = listOf(PHOTOS_PACKAGE),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getApplicationEnabledSetting"
        } == true
    },
)

/** Free registers before the parameters, or throws: [name] needs [count] of them. */
private fun requireLocals(method: MutableMethod, count: Int, name: String) {
    val implementation = method.implementation ?: throw PatchException("$name has no code")
    val types = method.parameterTypes.map { it.toString() }
    val parameterRegisters = types.size + types.count { it == "J" || it == "D" } +
        if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    if (implementation.registerCount - parameterRegisters < count) throw PatchException("$name ABI changed")
}

@Suppress("unused")
val pixelCameraGallery = bytecodePatch(
    name = "Open photos in your gallery",
    description = "Tapping the photo thumbnail opens your gallery app, such as GrapheneOS Gallery, when Google Photos " +
        "isn't installed, instead of asking you to install Google Photos.",
) {
    compatibleWith(pixelCamera)
    section(PLUGINS)

    execute {
        // 1. Find PhotosInfo.packageInfo() and the field holding PhotosInfo from the thumbnail tap.
        val tap = photosThumbnailTap.method
        val tapCode = tap.implementation?.instructions?.toList() ?: throw PatchException("Thumbnail tap has no code")
        val infoCall = tapCode.indexOfFirst {
            val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
            it.opcode == Opcode.INVOKE_VIRTUAL && reference?.returnType == PACKAGE_INFO && reference.parameterTypes.isEmpty()
        }
        if (infoCall < 1 || tapCode[infoCall + 1].opcode != Opcode.MOVE_RESULT_OBJECT)
            throw PatchException("Thumbnail tap no longer reads the Photos package info")
        val packageInfo = (tapCode[infoCall] as ReferenceInstruction).reference as MethodReference
        val photosField = ((tapCode[infoCall - 1] as? ReferenceInstruction)?.reference as? FieldReference)
            ?.takeIf { tapCode[infoCall - 1].opcode == Opcode.IGET_OBJECT && it.type == packageInfo.definingClass }
            ?: throw PatchException("Thumbnail tap no longer reads Photos from a field")
        val infoRegister = (tapCode[infoCall + 1] as OneRegisterInstruction).registerA

        // 2. Skip "Google Photos required": the null check jumps to the launch unconditionally.
        val nullCheck = (infoCall + 2 until tapCode.size).firstOrNull {
            tapCode[it].opcode == Opcode.IF_NEZ && (tapCode[it] as OneRegisterInstruction).registerA == infoRegister
        } ?: throw PatchException("Thumbnail tap no longer checks for Photos")
        val launch = (tap.implementation!!.instructions[nullCheck] as BuilderOffsetInstruction).target
        tap.replaceInstruction(nullCheck, BuilderInstruction30t(Opcode.GOTO_32, launch))

        // 3. Skip "Google Photos disabled": a missing Photos counts as enabled. The Photos-only features that also
        //    ask stay off, because they check the Photos version too, and a missing Photos has none.
        val enabled = photosEnabled(packageInfo.definingClass).method
        requireLocals(enabled, 1, "Photos enabled check")
        requireUnpatched(enabled, "leoo0x1")
        enabled.addInstructions(0, """
            invoke-virtual {p0}, $packageInfo
            move-result-object v0
            if-nez v0, :leoo0x1_photos_installed
            const/4 v0, 0x1
            return v0
            :leoo0x1_photos_installed
            nop
        """)

        // 4. Without Photos, send the review intent to whichever gallery handles it instead of to Photos, or as a
        //    plain VIEW if none does. The launch checks resolveActivity() first and silently cancels on null.
        val launchIntent = photosLaunchIntent(tap.definingClass).method
        requireLocals(launchIntent, 2, "Photos launch")
        requireUnpatched(launchIntent, "leoo0x1")
        val (photosReview, review) = REVIEW_ACTIONS[0]
        val (photosSecure, secure) = REVIEW_ACTIONS[1]
        launchIntent.addInstructions(0, """
            iget-object v0, p0, $photosField
            invoke-virtual {v0}, $packageInfo
            move-result-object v0
            if-nez v0, :leoo0x1_photos_installed
            const/4 v0, 0x0
            invoke-virtual {p1, v0}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;
            invoke-virtual {p1}, Landroid/content/Intent;->getAction()Ljava/lang/String;
            move-result-object v0
            const-string v1, "$photosReview"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :leoo0x1_not_review
            const-string v0, "$review"
            goto :leoo0x1_set_action
            :leoo0x1_not_review
            const-string v1, "$photosSecure"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :leoo0x1_resolve
            const-string v0, "$secure"
            :leoo0x1_set_action
            invoke-virtual {p1, v0}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;
            :leoo0x1_resolve
            invoke-virtual {p2}, Landroid/view/View;->getContext()Landroid/content/Context;
            move-result-object v0
            invoke-virtual {v0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;
            move-result-object v0
            invoke-virtual {p1, v0}, Landroid/content/Intent;->resolveActivity(Landroid/content/pm/PackageManager;)Landroid/content/ComponentName;
            move-result-object v0
            if-nez v0, :leoo0x1_photos_installed
            const-string v0, "$VIEW"
            invoke-virtual {p1, v0}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;
            :leoo0x1_photos_installed
            nop
        """)
    }
}
