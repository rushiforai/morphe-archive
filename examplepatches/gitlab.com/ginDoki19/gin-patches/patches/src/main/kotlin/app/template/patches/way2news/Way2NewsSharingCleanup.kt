package app.template.patches.way2news

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val ROOT = "Lsun/way2sms/hyd/com/way2news/flip_viewpager2/"
private const val MODEL = "Lsun/way2sms/hyd/com/way2news/pojo/NewspaperModel;"
private const val BINDER = ROOT + "flip_adapter/FlipNewsNormalShareStripBinder;"
private const val POLICY = ROOT + "share/FlipShareRowChromePolicy;"
private const val HELPER = ROOT + "share/FlipShareScreenshotHelper;"
private const val PAINTER = ROOT + "share/FlipShareGalleryScreenshotPainter;"
private const val VIDEO = ROOT + "flip_adapter/news_normal/FlipNewsNormalVideoUrls;"
private const val VIEW = "Landroid/view/View;"
private const val BITMAP = "Landroid/graphics/Bitmap;"

private fun fingerprint(owner: String, name: String, ret: String, vararg params: String) =
    Fingerprint(definingClass = owner, name = name, returnType = ret, parameters = params.toList())

private fun replaceBody(fp: Fingerprint, expectedMethod: String?, expectedField: String?, code: String) {
    val owner = fp.classDef
    val method = fp.method
    val insns = method.implementation?.instructions?.toList() ?: throw PatchException("Way2News: missing body for ${method.name}")
    if (expectedMethod != null && insns.none { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == expectedMethod }) {
        throw PatchException("Way2News: ${method.name} does not match the audited method references")
    }
    if (expectedField != null && insns.none { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == expectedField }) {
        throw PatchException("Way2News: ${method.name} does not match the audited field")
    }
    val target = owner.methods.singleOrNull { it.name == method.name && it.returnType == method.returnType && it.parameterTypes == method.parameterTypes }
        ?: throw PatchException("Way2News: mutable target missing: ${method.name}")
    val words = method.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } + if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    val replacement = ImmutableMethod(method.definingClass, method.name, method.parameters, method.returnType,
        method.accessFlags, method.annotations, method.hiddenApiRestrictions, MutableMethodImplementation(words + 1)).toMutable()
    replacement.addInstructions(0, code.trimIndent())
    owner.methods.remove(target)
    owner.methods.add(replacement)
}

internal fun disableWay2NewsScreenshotPrompt() {
    replaceBody(fingerprint(ROOT + "FlipFeedScreenshotDetectionCoordinator;", "openScreenshotMoreOptions", "V", MODEL, "Ljava/lang/String;"),
        "runOnUiThread", null, "return-void")
}

internal fun hideWay2NewsShareBranding() {
    // The policy is also used to choose a non-strip capture and restore path. Keep its
    // caller and all asynchronous completion callbacks intact.
    replaceBody(fingerprint(POLICY, "getUseShareStripOnCapture", "Z"), null, "useShareStripOnCapture", "const/4 v0, 0x0\nreturn v0")
    replaceBody(fingerprint(POLICY, "getUseShareStripOnSheetDismiss", "Z"), null, "useShareStripOnSheetDismiss", "const/4 v0, 0x0\nreturn v0")
    replaceBody(fingerprint(POLICY, "getUseShareStripOnSheetBrowse", "Z"), null, "useShareStripOnSheetBrowse", "const/4 v0, 0x0\nreturn v0")
    hideWay2NewsLogoDuringCapture()
    // Rasi/Panchangam composition and gallery screenshots can paint branding directly,
    // even when the share-strip view is hidden. Return the original content bitmap.
    replaceBody(fingerprint(HELPER, "appendShareStripBelowBitmap", BITMAP, VIEW, BITMAP),
        "captureShareStripBitmapForAppend", null, "return-object p2")
    replaceBody(fingerprint(PAINTER, "paintForShare", BITMAP, "Landroid/content/Context;", BITMAP, "Z", MODEL),
        "appendShareContentFooter", null, "return-object p2")
    // When the stock composer tries to put a strip below a capture, let the caller
    // use its existing unbranded capture fallback.
    replaceBody(fingerprint(HELPER, "resolveCaptureWithStripBelowFile", "Ljava/io/File;", VIEW, VIEW, "Landroid/content/Context;", "Ljava/lang/String;"),
        "captureShareStripBitmapForAppend\$default", null, "const/4 v0, 0x0\nreturn-object v0")
    // Other share types use this shared bitmap compositor rather than the gallery painter.
    replaceBody(fingerprint(ROOT + "share/FlipShareWatermark;", "createWaterMaskRightTop", BITMAP,
        "Landroid/content/Context;", BITMAP, BITMAP, "I", "I"),
        "createWaterMaskBitmap", null, "return-object p2")
}

private fun hideWay2NewsLogoDuringCapture() {
    val controller = ROOT + "share/FlipShareRowChromeController;"
    val visibility = ROOT + "share/FlipShareCaptureVisibility;"
    val session = "Lsun/way2sms/hyd/com/utilty/SessionManager;"
    val config = ROOT + "share/FlipShareScreenShotConfig;"
    val fp = fingerprint(controller, "applyCapturePhase", "V", VIEW, MODEL, session, config)
    val source = fp.method
    val owner = fp.classDef
    val method = owner.methods.singleOrNull { it.name == source.name && it.parameterTypes == source.parameterTypes && it.returnType == "V" }
        ?: throw PatchException("Way2News: capture method missing")
    val insns = method.implementation?.instructions ?: throw PatchException("Way2News: capture body missing")
    if (insns.none { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "applyCaptureOverlays" })
        throw PatchException("Way2News: unexpected capture method")
    val savedName = "ginOriginal_applyCapturePhase"
    if (owner.methods.any { it.name == savedName }) throw PatchException("Way2News: start with the stock APK")
    val privateFlags = (method.accessFlags and AccessFlags.PUBLIC.value.inv() and AccessFlags.PROTECTED.value.inv()) or AccessFlags.PRIVATE.value
    val original = ImmutableMethod(controller, savedName, method.parameters, method.returnType,
        privateFlags, emptySet(), method.hiddenApiRestrictions, method.implementation).toMutable()
    val wrapper = ImmutableMethod(controller, method.name, method.parameters, method.returnType,
        method.accessFlags, method.annotations, method.hiddenApiRestrictions, MutableMethodImplementation(8)).toMutable()
    wrapper.addInstructions(0, """
        invoke-direct {p0, p1, p2, p3, p4}, $controller->$savedName($VIEW$MODEL$session$config)V
        sget-object v0, $visibility->INSTANCE:$visibility
        const v1, 0x7f0a0538
        const/16 v2, 0x8
        invoke-virtual {v0, p1, v1, v2}, $visibility->setCaptureVisibility(${VIEW}II)V
        return-void
    """.trimIndent())
    owner.methods.remove(method)
    owner.methods.add(original)
    owner.methods.add(wrapper)
}

internal fun hideWay2NewsLogoAfterShare(hideFeed: Boolean, hideVideo: Boolean) {
    val methods = listOf("restoreOverlayVisibilityAfterCapture", "restoreHeroBottomOverlaysAfterShare",
        "restoreShareCaptureChrome", "restoreShareCaptureChromeShell\$app_release")
    val targets = methods.map { fingerprint(BINDER, it, "V", VIEW, MODEL) }
    val owner = targets.first().classDef
    val helperName = "ginHideWay2LogoAfterShare"
    if (owner.methods.any { it.name == helperName }) throw PatchException("Way2News: already patched; start with the stock APK")
    val helper = ImmutableMethod(BINDER, helperName,
        listOf(ImmutableMethodParameter(VIEW, emptySet(), null), ImmutableMethodParameter(MODEL, emptySet(), null)),
        "V", AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        emptySet(), emptySet(), MutableMethodImplementation(4)).toMutable()
    // Use the same video classification as NewsNormalViewHolder.hasInlineVideoContent.
    val classify = if (hideFeed && hideVideo) "" else """
        sget-object v1, $VIDEO->INSTANCE:$VIDEO
        invoke-virtual {v1, p1}, $VIDEO->hasAutoplayEligibleVideo($MODEL)Z
        move-result v1
        if-nez v1, :video
        sget-object v1, $VIDEO->INSTANCE:$VIDEO
        invoke-virtual {v1, p1}, $VIDEO->hasShortGalleryWithVideo($MODEL)Z
        move-result v1
        if-nez v1, :video
        sget-object v1, $VIDEO->INSTANCE:$VIDEO
        invoke-virtual {v1, p1}, $VIDEO->resolveYoutubeUrl($MODEL)Ljava/lang/String;
        move-result-object v1
        if-nez v1, :video
        sget-object v1, $VIDEO->INSTANCE:$VIDEO
        invoke-virtual {v1, p1}, $VIDEO->resolveExoUrl($MODEL)Ljava/lang/String;
        move-result-object v1
        if-eqz v1, :nonvideo
        invoke-static {v1}, Lkotlin/text/n;->h0(Ljava/lang/CharSequence;)Z
        move-result v1
        if-eqz v1, :video
        :nonvideo
        ${if (hideFeed) "goto :hide" else "return-void"}
        :video
        ${if (hideVideo) "goto :hide" else "return-void"}
    """.trimIndent()
    helper.addInstructions(0, """
        if-eqz p0, :done
        if-eqz p1, :done
        const v0, 0x7f0a0538
        invoke-virtual {p0, v0}, $VIEW->findViewById(I)$VIEW
        move-result-object v0
        if-eqz v0, :done
        $classify
        :hide
        const/16 v1, 0x8
        invoke-virtual {v0, v1}, $VIEW->setVisibility(I)V
        :done
        return-void
    """.trimIndent())
    owner.methods.add(helper)
    for (fp in targets) {
        val source = fp.method
        val m = fp.classDef.methods.singleOrNull { it.name == source.name && it.parameterTypes == source.parameterTypes && it.returnType == "V" }
            ?: throw PatchException("Way2News: missing logo restore method")
        val impl = m.implementation ?: throw PatchException("Way2News: missing restore instructions")
        // A callee may reuse its parameter registers. Preserve the caller's arguments
        // in a wrapper rather than injecting at returns in the original method.
        val savedName = "ginOriginal_" + m.name
        if (owner.methods.any { it.name == savedName }) throw PatchException("Way2News: duplicate restore wrapper")
        val privateFlags = (m.accessFlags and AccessFlags.PUBLIC.value.inv() and AccessFlags.PROTECTED.value.inv()) or AccessFlags.PRIVATE.value
        val original = ImmutableMethod(m.definingClass, savedName, m.parameters, m.returnType,
            privateFlags, emptySet(), m.hiddenApiRestrictions, impl).toMutable()
        val wrapper = ImmutableMethod(m.definingClass, m.name, m.parameters, m.returnType,
            m.accessFlags, m.annotations, m.hiddenApiRestrictions, MutableMethodImplementation(3)).toMutable()
        wrapper.addInstructions(0, """
            invoke-direct {p0, p1, p2}, $BINDER->$savedName($VIEW$MODEL)V
            invoke-static {p1, p2}, $BINDER->$helperName($VIEW$MODEL)V
            return-void
        """.trimIndent())
        owner.methods.remove(m)
        owner.methods.add(original)
        owner.methods.add(wrapper)
    }
}
