package app.bin0culars.patches.reddit.layout.fullscreenreply

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

object ModernComposerFlagsConstructorFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("android_modern_comment_composer"),
)

object ReplyPreviewFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        string("composer_post_body_expand_header_tag"),
        string("composer_post_body_text_tag"),
    ),
)

object QuoteIconFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        resourceLiteral(ResourceType.DRAWABLE, "icon_quote_start"),
    ),
)

object RedditButtonFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Lkotlin/jvm/functions/Function0;",
        "L",
        "Lkotlin/jvm/functions/Function2;",
        "Lkotlin/jvm/functions/Function2;",
        "Z",
        "Z",
        "Lkotlin/jvm/functions/Function2;",
        "Lkotlin/jvm/functions/Function2;",
        "L",
        "L",
        "Lcom/reddit/ui/compose/ds/ButtonSize;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "L",
        "I",
        "I",
        "I",
    ),
)

object ButtonStyleToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("Bordered", "Secondary"),
)

object TextCallSiteFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "pro_landing_sign_up_cta"),
    ),
)
