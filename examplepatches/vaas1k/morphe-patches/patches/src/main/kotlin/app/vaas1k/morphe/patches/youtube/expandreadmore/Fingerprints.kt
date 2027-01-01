package app.vaas1k.morphe.patches.youtube.expandreadmore

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object TextComponentConstructorFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(
        string("TextComponent")
    )
)

internal object TextComponentOnCreateLayoutFingerprint : Fingerprint(
    classFingerprint = TextComponentConstructorFingerprint,
    accessFlags = listOf(AccessFlags.PROTECTED, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("L"),
    filters = listOf(
        string("…")
    )
)

internal object TextViewComponentConstructorFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(
        string("TextViewComponent")
    )
)

internal object TextViewComponentOnMeasureFingerprint : Fingerprint(
    classFingerprint = TextViewComponentConstructorFingerprint,
    returnType = "V",
    parameters = listOf("L", "L", "I", "I", "L", "L"),
    filters = listOf(
        string("…")
    )
)

internal object TextViewComponentOnBoundsDefinedFingerprint : Fingerprint(
    classFingerprint = TextViewComponentConstructorFingerprint,
    returnType = "V",
    parameters = listOf("L", "L", "L"),
    filters = listOf(
        string("…"),
        methodCall(
            definingClass = "Landroid/text/StaticLayout;",
            name = "getLineCount"
        )
    )
)

internal object TextViewComponentOnMountFingerprint : Fingerprint(
    classFingerprint = TextViewComponentConstructorFingerprint,
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/Object;", "L"),
    filters = listOf(
        string("…")
    )
)

internal object ExpandableTextComponentConstructorFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(
        string("ExpandableTextComponent")
    )
)

internal object ExpandableTextComponentInitialStateFingerprint : Fingerprint(
    classFingerprint = ExpandableTextComponentConstructorFingerprint,
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Ljava/lang/Boolean;",
            name = "FALSE"
        )
    )
)

internal object YouTubeTextViewTruncateConstructorFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(
        string("YouTubeTextView.maybeTruncateAndAppendText")
    )
)

internal object YouTubeTextViewTruncateRunFingerprint : Fingerprint(
    classFingerprint = YouTubeTextViewTruncateConstructorFingerprint,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(name = "removeGlobalOnLayoutListener")
    )
)

internal object MultiplatformTextLayoutFingerprint : Fingerprint(
    returnType = "Landroid/text/Layout;",
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/android/libraries/multiplatform/elements/text/experimental/Paragraph;",
            name = "jniGetParagraphStyleLineClamp"
        )
    )
)

internal object ParagraphHasTruncatedAltFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/multiplatform/elements/text/experimental/Paragraph;",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(name = "jniHasTruncatedAlt")
    )
)

internal object LithoTextLayoutBuilderFingerprint : Fingerprint(
    returnType = "Landroid/text/Layout;",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/text/StaticLayout\$Builder;",
            name = "obtain"
        ),
        methodCall(
            definingClass = "Landroid/text/StaticLayout\$Builder;",
            name = "setMaxLines"
        )
    )
)

internal object ExtraStaticLayoutBuilderFingerprint : Fingerprint(
    returnType = "Landroid/text/StaticLayout;",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/text/StaticLayout\$Builder;",
            name = "obtain"
        ),
        methodCall(
            definingClass = "Landroid/text/StaticLayout\$Builder;",
            name = "setMaxLines"
        )
    )
)

internal object MultiplatformStaticLayoutFingerprint : Fingerprint(
    returnType = "Landroid/text/Layout;",
    filters = listOf(
        methodCall(
            definingClass = "Landroid/text/StaticLayout\$Builder;",
            name = "obtain"
        ),
        methodCall(
            definingClass = "Landroid/text/StaticLayout\$Builder;",
            name = "setMaxLines"
        )
    )
)

internal object MultiplatformTextTypeLayoutFingerprint : Fingerprint(
    returnType = "Landroid/text/Layout;",
    parameters = listOf(
        "Lcom/google/protos/youtube/elements/upb/TextTypeOuterClass\$TextType;",
        "L",
        "I",
        "I",
        "Lcom/google/android/libraries/multiplatform/elements/ElementsServices;",
        "Z"
    ),
    filters = listOf(
        methodCall(
            definingClass = "Llibcore/io/Memory;",
            name = "peekInt"
        )
    )
)

internal object YouTubeTextViewSetTextFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/youtube/common/ui/YouTubeTextView;",
    name = "setText",
    returnType = "V",
    parameters = listOf("Ljava/lang/CharSequence;", "Landroid/widget/TextView\$BufferType;")
)

internal object YouTubeAppCompatTextViewSetTextFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/youtube/rendering/ui/spec/typography/YouTubeAppCompatTextView;",
    name = "setText",
    returnType = "V",
    parameters = listOf("Ljava/lang/CharSequence;", "Landroid/widget/TextView\$BufferType;")
)

internal object ByteStoreCppProxyConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/elements/interfaces/ByteStore\$CppProxy;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("J")
)

internal object ByteStoreSetBytesFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/elements/interfaces/ByteStore\$CppProxy;",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "[B"),
    custom = { method, _ -> !AccessFlags.NATIVE.isSet(method.accessFlags) }
)

internal object ByteStoreSetBytesWithMetadataFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/elements/interfaces/ByteStore\$CppProxy;",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "[B", "[B"),
    custom = { method, _ -> !AccessFlags.NATIVE.isSet(method.accessFlags) }
)

internal object ByteStoreGetBytesFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/elements/interfaces/ByteStore\$CppProxy;",
    returnType = "[B",
    parameters = listOf("Ljava/lang/String;"),
    custom = { method, _ -> !AccessFlags.NATIVE.isSet(method.accessFlags) }
)

internal object ElementProtoParserFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC),
    returnType = "[B",
    parameters = listOf("L"),
    custom = { method, classDef ->
        !method.name.startsWith("patch_") &&
            classDef.fields.any { it.type == "Lcom/google/protobuf/ExtensionRegistryLite;" } &&
            classDef.fields.any { it.type == "Ljava/lang/reflect/Field;" }
    }
)
