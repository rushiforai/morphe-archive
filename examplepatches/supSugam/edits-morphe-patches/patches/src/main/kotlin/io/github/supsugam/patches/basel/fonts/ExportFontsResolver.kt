package io.github.supsugam.patches.basel.fonts

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal data class FontExportMetadata(
    val packedConfig: String,
    val composerType: String,
    val itemType: String,
    val localContextField: FieldReference,
    val compositionLocalReadMethod: MethodReference,
    val combinedClickableMethod: MethodReference,
    val actionInterfaceType: String,
)

internal fun resolveFontExportMetadata(
    loadTypefaceMethod: MutableMethod,
    loadTypefaceClass: MutableClass,
    repoFactoryMethod: MutableMethod,
    assetResolveMethod: MutableMethod,
    spanInitMethod: MutableMethod,
    formatItemMethod: MutableMethod,
    combinedClickableClass: MutableClass,
): FontExportMetadata {
    val spanInstructions = spanInitMethod.implementation?.instructions?.toList()
        ?: error("Missing instructions for TextFormatItemSpanInit")
    val itemType = spanInitMethod.parameterTypes[1].toString()
    val composerType = formatItemMethod.parameterTypes[0].toString()
    val repoType = loadTypefaceMethod.definingClass
    val descriptorType = loadTypefaceMethod.parameterTypes[0].toString()

    check(repoFactoryMethod.returnType == repoType) { "TypefaceRepositoryFactory return type mismatch" }
    val itemStyleField = spanInstructions.firstIgetOn(itemType) { it.type != "Ljava/lang/String;" }
    val itemPathField = spanInstructions.firstIgetOn(itemType) { it.type == "Ljava/lang/String;" }
    val styleToTypefaceRef = spanInstructions.firstStaticCall { it.returnType == "Landroid/graphics/Typeface;" }

    val itemInstructions = formatItemMethod.implementation?.instructions?.toList()
        ?: error("Missing instructions for TextComposerFormatItem")
    val itemKeyField = findKeyFieldBeforeString(itemInstructions, itemType, "benguiat_pro_itc_bold_condensed")
    val itemLabelResField = findLastIntField(itemInstructions, itemType)
    val (localContextField, compositionReadMethod) = findLocalContextAccessor(itemInstructions)

    val repoInstructions = loadTypefaceMethod.implementation?.instructions?.toList()
        ?: error("Missing instructions for TypefaceRepository.loadTypeface")
    val (customFontType, customFontPathField) = findCustomFontField(repoInstructions, descriptorType)
    val resIdField = repoInstructions.firstIgetOn(descriptorType) { it.type == "Ljava/lang/Integer;" }
    val assetSpecField = repoInstructions.firstIgetOn(descriptorType) {
        it.type != "Ljava/lang/Integer;" && it.type != "Ljava/lang/String;" && it.type != "Ljava/util/List;"
    }
    val downloadMapField = repoInstructions.lastIgetOn(repoType, "Ljava/util/Map;")

    val ensureDownloadMethod = loadTypefaceClass.methods.firstOrNull { method ->
        method.returnType == "V" && method.parameterTypes.singleOrNull()?.toString() == descriptorType
    } ?: error("Missing TypefaceRepository.ensureDownload method")

    val assetFutureRefField = findFutureAtomicRefField(assetResolveMethod)

    val combinedClickableMethod = combinedClickableClass.methods.firstOrNull { method ->
        method.returnType == formatItemMethod.parameterTypes[1].toString() &&
            method.parameterTypes.size == 5 &&
            method.parameterTypes[3].toString() == method.parameterTypes[4].toString() &&
            method.parameterTypes.none { it.toString() == "Ljava/lang/String;" }
    } ?: error("Missing 5-param CombinedClickable A04 helper")

    val actionInterfaceType = combinedClickableMethod.parameterTypes[3].toString()
    val configEntries = listOf(
        toBinaryName(itemType), itemStyleField.name, itemKeyField.name, itemLabelResField.name, itemPathField.name,
        toBinaryName(repoFactoryMethod.definingClass), repoFactoryMethod.name,
        toBinaryName(styleToTypefaceRef.definingClass), toBinaryName(repoType),
        toBinaryName(itemStyleField.type), styleToTypefaceRef.name,
        toBinaryName(descriptorType), ensureDownloadMethod.name, downloadMapField.name,
        assetSpecField.name, resIdField.name, toBinaryName(customFontType), customFontPathField.name,
        toBinaryName(assetResolveMethod.definingClass), assetResolveMethod.name, assetFutureRefField.name,
        toBinaryName(actionInterfaceType),
    )

    return FontExportMetadata(
        packedConfig = configEntries.joinToString("|"),
        composerType = composerType,
        itemType = itemType,
        localContextField = localContextField,
        compositionLocalReadMethod = compositionReadMethod,
        combinedClickableMethod = combinedClickableMethod,
        actionInterfaceType = actionInterfaceType,
    )
}
