package io.github.supsugam.patches.basel.fonts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

internal object TypefaceRepositoryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Landroid/graphics/Typeface;",
    parameters = listOf("L"),
    strings = listOf("TypefaceRepository:load_typeface"),
)

internal object TypefaceRepositoryFactoryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/concurrent/ConcurrentHashMap;", name = "<init>"),
    ),
    custom = { _, classDef -> classDef.methods.count() == 1 && classDef.fields.none() },
)

internal object AssetLoadHandleFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/concurrent/Future;", name = "isDone"),
        methodCall(definingClass = "Ljava/util/concurrent/Future;", name = "get"),
    ),
    custom = { _, classDef ->
        classDef.fields.count { it.type == "Ljava/util/concurrent/atomic/AtomicReference;" } == 2 &&
            classDef.fields.any { it.type == "I" }
    },
)

internal object TextFormatItemSpanInitFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "L"),
    custom = { method, classDef ->
        classDef.superclass == "Landroid/text/style/MetricAffectingSpan;" &&
            method.parameterTypes.getOrNull(1)?.toString() != "Landroid/graphics/Typeface;"
    },
)

internal object TextComposerFormatItemFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "L", "L", "L", "L", "I", "I", "Z", "Z"),
    strings = listOf("benguiat_pro_itc_bold_condensed", "ig_squeeze"),
)

internal object FontGridItemModifierFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.BRIDGE, AccessFlags.SYNTHETIC),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L", "L", "L", "L", "L"),
    strings = listOf(
        "com.instagram.basel.text.composer.ui.compose.TextComposerFormatBottomSheetGrid.<anonymous>.<anonymous> (TextComposerFormatBottomSheetGrid.kt:168)",
    ),
)

internal object CombinedClickableHelperFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("L", "L", "L", "L", "Ljava/lang/String;", "L", "L", "Z"),
    filters = listOf(
        methodCall(
            definingClass = "Landroidx/compose/foundation/CombinedClickableElement;",
            name = "<init>",
            returnType = "V",
        ),
    ),
)
