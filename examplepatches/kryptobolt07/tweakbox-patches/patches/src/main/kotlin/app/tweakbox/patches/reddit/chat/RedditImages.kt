package app.tweakbox.patches.reddit.chat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.patch.patch
import app.tweakbox.patches.shared.body
import app.tweakbox.patches.shared.executeNamed
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PEOPLE = "Lapp/tweakbox/extension/reddit/ChatPeople;"
private const val AVATAR = "Lcom/reddit/ui/AvatarView;"

// Shared image loading for chat and the profile picker, installed once even when both are selected.
internal val redditImagesPatch = patch {
    extendWith("extensions/reddit.mpe")
    executeNamed("Reddit images") { installImages() }
}

/**
 * Reddit Glide image loader and cancellation bridge operating directly on a single ImageView.
 * Guarantees strictly one exclusive src state (placeholder, loaded bitmap, or fallback) with no flip or double Snoo.
 */
private fun installImages() {
    val loader = Fingerprint(
        definingClass = AVATAR,
        parameters = listOf(AVATAR, "Ljava/lang/String;", "I"),
        returnType = "V",
    ).match()
    val loaderCalls = loader.originalMethod.body.instructions
        .filterIsInstance<ReferenceInstruction>()
        .mapNotNull { it.reference as? MethodReference }

    // Glide.with(Context) -> RequestManager
    val glideWith = loaderCalls.first {
        it.parameterTypes == listOf("Landroid/content/Context;") &&
            it.definingClass != "Landroid/view/View;" &&
            it.returnType != "V"
    }
    val requestManagerType = glideWith.returnType
    // RequestManager.load(String) -> RequestBuilder
    val glideLoad = loaderCalls.first {
        it.definingClass == requestManagerType && it.parameterTypes == listOf("Ljava/lang/String;")
    }
    val requestBuilderType = glideLoad.returnType
    // BaseRequestOptions.circleCrop() -> BaseRequestOptions
    val circleCrop = loaderCalls.first {
        it.parameterTypes.isEmpty() && it.returnType == it.definingClass
    }
    val baseOptionsType = circleCrop.definingClass
    val placeholderRes = Fingerprint(
        definingClass = baseOptionsType,
        parameters = listOf("I"),
        returnType = baseOptionsType,
        filters = listOf(literal(0x80), literal(-0x41)),
    ).originalMethod
    val errorRes = Fingerprint(
        definingClass = baseOptionsType,
        parameters = listOf("I"),
        returnType = baseOptionsType,
        filters = listOf(literal(0x20), literal(-0x11)),
    ).originalMethod
    val intoImageView = Fingerprint(
        definingClass = requestBuilderType,
        parameters = listOf("Landroid/widget/ImageView;"),
    ).originalMethod

    // Extract Glide clear target (View -> Target) and RequestManager.clear(Target) from AvatarView's clear helper.
    val avatarClass = loader.classDef
    val clearMethod = avatarClass.methods.single { method ->
        method.parameterTypes.isEmpty() && method.returnType == "V" &&
            method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == requestManagerType
            } == true
    }
    val clearInsns = clearMethod.body.instructions.toList()
    val clearTargetInit = clearInsns.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .first { it.name == "<init>" && it.parameterTypes == listOf("Landroid/view/View;") }
    val clearTargetType = clearTargetInit.definingClass
    val glideClear = clearInsns.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .first { it.definingClass == requestManagerType && it.parameterTypes.size == 1 && it.returnType == "V" }

    val resolve = AvatarUrlFingerprint.originalMethod
    val session = resolve.parameterTypes.first()

    replaceBridge(PEOPLE, "clearImage", 2) {
        """
            invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
            move-result-object v0
            invoke-static {v0}, $glideWith
            move-result-object v0
            new-instance v1, $clearTargetType
            invoke-direct {v1, p0}, $clearTargetInit
            invoke-virtual {v0, v1}, $glideClear
            return-void
        """
    }

    replaceBridge(PEOPLE, "loadImage", 2) {
        """
            if-eqz p2, :done
            const-string v0, "mxc://"
            invoke-virtual {p2, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :request
            if-nez p1, :resolve
            goto :done
            :resolve
            check-cast p1, $session
            invoke-static {p1, p2, p3}, $resolve
            move-result-object p2
            if-nez p2, :request
            goto :done
            :request
            invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
            move-result-object v0
            invoke-static {v0}, $glideWith
            move-result-object v0
            invoke-virtual {v0, p2}, $glideLoad
            move-result-object v0
            if-eqz p5, :after_circle
            invoke-virtual {v0}, $circleCrop
            move-result-object v0
            :after_circle
            if-eqz p4, :into
            invoke-virtual {v0, p4}, $placeholderRes
            move-result-object v0
            invoke-virtual {v0, p4}, $errorRes
            move-result-object v0
            :into
            check-cast v0, $requestBuilderType
            invoke-virtual {v0, p0}, $intoImageView
            :done
            return-void
        """
    }
}
