package app.stylus.patches.chatgpt.font

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val TYPEFACE = "Landroid/graphics/Typeface;"
internal const val STRING = "Ljava/lang/String;"
internal const val TEXT_PAINT = "Landroid/text/TextPaint;"
internal const val PAINT = "Landroid/graphics/Paint;"
internal const val TEXT_VIEW = "Landroid/widget/TextView;"

private const val ASSET_MANAGER = "Landroid/content/res/AssetManager;"
private const val CONTEXT = "Landroid/content/Context;"
private const val TYPE_LIST = "Ljava/util/List;"
private const val DESIGN_FONT_BUILDER =
    "Landroid/graphics/Typeface\$Builder;-><init>(Landroid/content/res/AssetManager;Ljava/lang/String;)V"
private const val TYPEFACE_CREATE_STRING = "$TYPEFACE->create(Ljava/lang/String;I)$TYPEFACE"
private const val TYPEFACE_CREATE_WEIGHTED = "$TYPEFACE->create(${TYPEFACE}IZ)$TYPEFACE"
private const val MONOSPACE_FIELD = "$TYPEFACE->MONOSPACE:$TYPEFACE"
private const val SET_PAINT_TYPEFACE = "$PAINT->setTypeface($TYPEFACE)$TYPEFACE"
private const val SET_PAINT_FEATURES = "$PAINT->setFontFeatureSettings($STRING)V"
private const val SET_VIEW_TYPEFACE = "$TEXT_VIEW->setTypeface($TYPEFACE)V"
private const val SET_VIEW_FEATURES = "$TEXT_VIEW->setFontFeatureSettings($STRING)V"

private val PAINT_CALLS = setOf(
    SET_PAINT_TYPEFACE,
    SET_PAINT_FEATURES,
    SET_VIEW_TYPEFACE,
    SET_VIEW_FEATURES,
)

private const val ELEMENT_FONT = "Lcom/snap/valdi/attributes/impl/fonts/ElementFont;"
private const val ELEMENT_TEXT_LAYOUT_BUILDER =
    "Lcom/snap/valdi/attributes/impl/richtext/ElementTextLayoutBuilder;"

/**
 * Compose's design-system font loader.
 *
 * R8 renames the containing class, but the method shape and the platform
 * Typeface.Builder call are stable.
 */
internal object ComposeDesignTypefaceFingerprint : Fingerprint(
    returnType = TYPEFACE,
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameters.size == 4 &&
            method.parameters[0].type == ASSET_MANAGER &&
            method.parameters[1].type == STRING &&
            method.parameters[2].type == CONTEXT &&
            method.calls(DESIGN_FONT_BUILDER)
    },
)

/**
 * Valdi's weighted typeface resolver.
 *
 * It is the only method in the app that takes a float weight and a boolean
 * italic flag and returns a Typeface derived from another Typeface.
 */
internal object ValdiWeightedTypefaceFingerprint : Fingerprint(
    returnType = TYPEFACE,
    custom = { method, _ ->
        method.parameters.size == 2 &&
            method.parameters[0].type == "F" &&
            method.parameters[1].type == "Z" &&
            method.calls(TYPEFACE_CREATE_WEIGHTED)
    },
)

/**
 * Compose's paragraph constructor.
 *
 * The constructor receives the text, the annotation and placeholder lists, and
 * the soft-wrap flag, then configures its TextPaint. R8 renames the class but
 * keeps this shape.
 */
internal object ComposeParagraphFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        method.name == "<init>" &&
            method.parameters.size >= 4 &&
            method.parameters[0].type == STRING &&
            method.parameters[2].type == TYPE_LIST &&
            method.parameters[3].type == TYPE_LIST &&
            method.parameters.last().type == "Z" &&
            method.paintCallCount() > 0
    },
)

internal data class ComposeTypefaceHooks(
    val platform: List<ComposePlatformTypefaceHook>,
    val generic: List<ComposeGenericTypefaceHook>,
)

internal data class ComposePlatformTypefaceHook(
    val method: MutableMethod,
    val weightField: FieldReference,
)

internal data class ComposeGenericTypefaceHook(
    val method: MutableMethod,
    val familyField: FieldReference,
    val weightField: FieldReference,
)

internal data class ValdiTypefaceHooks(
    val weightedMethod: MutableMethod,
    val descriptorField: FieldReference,
    val descriptorType: String,
    val nameField: FieldReference,
    val familyField: FieldReference,
    val namedMethod: MutableMethod,
    val enumField: FieldReference,
    val weightField: FieldReference,
    val styleField: FieldReference,
)

/**
 * Resolves the two Compose platform font implementations and their generic
 * family wrapper.
 *
 * The platform methods are matched by shape and by the call to
 * Typeface.create(String, int). The wrapper is then matched by the weight enum
 * type discovered from the platform methods, so no obfuscated name is used.
 */
internal fun resolveComposeTypefaceHooks(): ComposeTypefaceHooks {
    val classes = allClasses()

    val platformMethods = mutableListOf<Method>()
    for (classDef in classes) {
        for (method in classDef.methods) {
            if (!AccessFlags.STATIC.isSet(method.accessFlags)) continue
            if (method.returnType != TYPEFACE) continue
            val parameters = method.paramTypes()
            if (parameters.size != 3) continue
            if (parameters[0] != STRING) continue
            if (!parameters[1].startsWith("L")) continue
            if (parameters[2] != "I") continue
            if (!method.calls(TYPEFACE_CREATE_STRING)) continue
            platformMethods += method
        }
    }
    if (platformMethods.isEmpty()) {
        throw PatchException("Could not find ChatGPT's Compose platform typeface resolver.")
    }

    val weightFields = platformMethods
        .map { it.paramTypes()[1] }
        .distinct()
        .associateWith { weightType ->
            val weightClass = classDefByOrNull(weightType)
                ?: throw PatchException("Could not find ChatGPT's typeface weight enum $weightType.")
            weightClass.instanceIntField()
                ?: throw PatchException("Could not find the weight field on $weightType.")
        }

    val platform = platformMethods.map { method ->
        ComposePlatformTypefaceHook(
            method = method.toMutableMethod(),
            weightField = weightFields.getValue(method.paramTypes()[1]),
        )
    }

    val weightTypes = weightFields.keys
    val genericMethods = mutableListOf<Method>()
    for (classDef in classes) {
        for (method in classDef.methods) {
            if (AccessFlags.STATIC.isSet(method.accessFlags)) continue
            if (AccessFlags.ABSTRACT.isSet(method.accessFlags)) continue
            if (method.returnType != TYPEFACE) continue
            val parameters = method.paramTypes()
            if (parameters.size != 3) continue
            if (parameters[1] !in weightTypes) continue
            if (parameters[2] != "I") continue
            if (!parameters[0].startsWith("L")) continue
            if (method.readStringFields(parameters[0]).size != 1) continue
            genericMethods += method
        }
    }
    if (genericMethods.isEmpty()) {
        throw PatchException("Could not find ChatGPT's generic Compose typeface branch.")
    }

    val generic = genericMethods.map { method ->
        val familyField = method.readStringFields(method.paramTypes()[0]).single()
        ComposeGenericTypefaceHook(
            method = method.toMutableMethod(),
            familyField = familyField,
            weightField = weightFields.getValue(method.paramTypes()[1]),
        )
    }

    return ComposeTypefaceHooks(platform, generic)
}

/**
 * Resolves Valdi's font descriptor, weighted typeface method, named typeface
 * method, and the fields that carry the name, family, weight, and style.
 *
 * The descriptor type is discovered from the weighted method's own field. The
 * name/family fields are discovered from Valdi's registry lookup, which reads
 * the specific font name first and the fallback family second.
 */
internal fun resolveValdiTypefaceHooks(): ValdiTypefaceHooks {
    val weightedMethod = ValdiWeightedTypefaceFingerprint.method
    val weightedClass = classDefByOrNull(weightedMethod.definingClass)
        ?: throw PatchException("Could not find Valdi's weighted typeface class.")

    val descriptorField = weightedClass.fields.singleOrNull { field ->
        if (!field.type.startsWith("L")) return@singleOrNull false
        val descriptor = classDefByOrNull(field.type) ?: return@singleOrNull false
        descriptor.stringFields().size >= 2 && descriptor.enumField() != null
    } ?: throw PatchException("Could not find Valdi's font descriptor field.")

    val descriptorType = descriptorField.type
    val descriptor = classDefByOrNull(descriptorType)
        ?: throw PatchException("Could not find Valdi's font descriptor $descriptorType.")
    val enumField = descriptor.enumField()
        ?: throw PatchException("Could not find Valdi's font weight enum field.")
    val weightField = classDefByOrNull(enumField.type)?.shortField()
        ?: throw PatchException("Could not find Valdi's font weight field on ${enumField.type}.")
    val styleField = descriptor.instanceIntField()
        ?: throw PatchException("Could not find Valdi's font style field on $descriptorType.")

    val registryLookup = findValdiRegistryLookup(descriptorType, weightedMethod.definingClass)
    val stringFields = registryLookup.readStringFields(descriptorType)
    if (stringFields.size < 2) {
        throw PatchException("Could not find Valdi's font name and family fields.")
    }

    return ValdiTypefaceHooks(
        weightedMethod = weightedMethod,
        descriptorField = descriptorField,
        descriptorType = descriptorType,
        nameField = stringFields[0],
        familyField = stringFields[1],
        namedMethod = findValdiNamedLookup(descriptorType, weightedMethod.definingClass, registryLookup),
        enumField = enumField,
        weightField = weightField,
        styleField = styleField,
    )
}

internal fun resolveComposeDesignTypefaceMethod(): MutableMethod =
    ComposeDesignTypefaceFingerprint.method

internal fun resolveComposeParagraphMethod(): MutableMethod =
    ComposeParagraphFingerprint.method

/**
 * Finds every text span that reads Typeface.MONOSPACE directly.
 */
internal fun resolveDirectMonospaceSpans(): List<MutableMethod> {
    val methods = mutableListOf<Method>()
    classDefForEach { classDef ->
        for (method in classDef.methods) {
            if (!method.isTextPaintStateMethod()) continue
            if (!method.calls(MONOSPACE_FIELD)) continue
            methods += method
        }
    }
    if (methods.isEmpty()) {
        throw PatchException("Could not find ChatGPT's direct monospace text spans.")
    }
    return methods.map { it.toMutableMethod() }
}

/**
 * Finds every text span that applies a paint typeface or font-feature setting.
 */
internal fun resolvePaintSpanMethods(): List<MutableMethod> {
    val methods = mutableListOf<Method>()
    classDefForEach { classDef ->
        for (method in classDef.methods) {
            if (!method.isTextPaintStateMethod()) continue
            if (method.paintCallCount() == 0) continue
            methods += method
        }
    }
    if (methods.isEmpty()) {
        throw PatchException("Could not find ChatGPT's text span paint calls.")
    }
    return methods.map { it.toMutableMethod() }
}

/**
 * Resolves the Valdi paint classes.
 *
 * ElementFont and ElementTextLayoutBuilder keep their package names and are
 * stable anchors. The resolved-attributes class is discovered from the field
 * type in ElementTextLayoutBuilder, and the TextView binder is discovered from
 * the other Valdi class that references the resolved-attributes class.
 */
internal fun resolveValdiPaintClasses(): List<MutableClass> {
    val elementFont = classDefByOrNull(ELEMENT_FONT)
        ?: throw PatchException("Could not find Valdi's ElementFont class.")
    val elementLayout = classDefByOrNull(ELEMENT_TEXT_LAYOUT_BUILDER)
        ?: throw PatchException("Could not find Valdi's ElementTextLayoutBuilder class.")
    requirePaintCalls(elementFont)
    requirePaintCalls(elementLayout)

    val attributesType = elementLayout.fields
        .filter { it.type.startsWith("L") }
        .mapNotNull { field ->
            classDefByOrNull(field.type)?.takeIf { it.hasPaintCalls() }?.type
        }
        .singleOrNull()
        ?: throw PatchException("Could not find Valdi's resolved text attributes class.")
    val attributes = classDefByOrNull(attributesType)
        ?: throw PatchException("Could not find Valdi's resolved text attributes $attributesType.")
    requirePaintCalls(attributes)

    val binderType = attributes.methods
        .flatMap { it.paramTypes() }
        .filter { it.startsWith("L") }
        .distinct()
        .mapNotNull { type -> classDefByOrNull(type)?.takeIf { it.hasPaintCalls() }?.type }
        .filter { it != elementFont.type && it != elementLayout.type && it != attributesType }
        .singleOrNull()
        ?: throw PatchException("Could not find Valdi's TextView font binder.")
    val binder = classDefByOrNull(binderType)
        ?: throw PatchException("Could not find Valdi's TextView font binder $binderType.")

    return listOf(elementFont, elementLayout, attributes, binder).map(::mutableClassDefBy)
}

/**
 * Finds the Spaces visualization method that defines the font CSS variable.
 */
internal fun resolveSpacesVisualizationMethod(target: ChatGptFont): MutableMethod {
    val methods = mutableListOf<Method>()
    classDefForEach { classDef ->
        for (method in classDef.methods) {
            val strings = method.stringConstants()
            if (target.previewVariable in strings && target.previewFallback in strings) {
                methods += method
            }
        }
    }
    return methods.singleOrNull()?.toMutableMethod()
        ?: throw PatchException(
            "Could not find ChatGPT's Spaces ${target.previewVariable} visualization theme.",
        )
}

private fun findValdiRegistryLookup(descriptorType: String, valdiType: String): Method =
    allClasses().asSequence()
        .flatMap { it.methods.asSequence() }
        .singleOrNull { method ->
            method.paramTypes() == listOf(descriptorType, "F") &&
                method.returnType == valdiType &&
                method.readStringFields(descriptorType).size >= 2
        }
        ?: throw PatchException("Could not find Valdi's font registry lookup for $descriptorType.")

private fun findValdiNamedLookup(
    descriptorType: String,
    valdiType: String,
    registryLookup: Method,
): MutableMethod {
    val lookupReference = registryLookup.referenceString()
    return allClasses().asSequence()
        .flatMap { it.methods.asSequence() }
        .singleOrNull { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                !AccessFlags.ABSTRACT.isSet(method.accessFlags) &&
                method.returnType == TYPEFACE &&
                method.paramTypes() == listOf(descriptorType) &&
                method.calls(lookupReference)
        }?.toMutableMethod()
        ?: throw PatchException("Could not find Valdi's named typeface lookup.")
}

private fun allClasses(): List<ClassDef> {
    val classes = mutableListOf<ClassDef>()
    classDefForEach { classes += it }
    return classes
}

private fun Method.isTextPaintStateMethod(): Boolean =
    (name == "updateDrawState" || name == "updateMeasureState") &&
        paramTypes() == listOf(TEXT_PAINT)

private fun Method.calls(smali: String): Boolean =
    implementation?.instructions?.any { instruction ->
        (instruction as? ReferenceInstruction)?.reference?.toString() == smali
    } == true

private fun Method.paintCallCount(): Int =
    implementation?.instructions?.count { instruction ->
        val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ?: return@count false
        call.toString() in PAINT_CALLS
    } ?: 0

private fun Method.stringConstants(): Set<String> {
    val strings = mutableSetOf<String>()
    implementation?.instructions?.forEach { instruction ->
        val value = (instruction as? ReferenceInstruction)?.reference as? StringReference
        if (value != null) strings += value.string
    }
    return strings
}

private fun Method.readStringFields(owner: String): List<FieldReference> {
    val fields = LinkedHashMap<String, FieldReference>()
    implementation?.instructions?.forEach { instruction ->
        val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            ?: return@forEach
        if (field.definingClass == owner && field.type == STRING) {
            fields["${field.definingClass}->${field.name}:${field.type}"] = field
        }
    }
    return fields.values.toList()
}

private fun Method.referenceString(): String =
    "$definingClass->$name(${paramTypes().joinToString("")})$returnType"

private fun ClassDef.hasPaintCalls(): Boolean =
    methods.any { it.paintCallCount() > 0 }

private fun requirePaintCalls(classDef: ClassDef) {
    if (!classDef.hasPaintCalls()) {
        throw PatchException("Could not find Valdi font operations in ${classDef.type}.")
    }
}

private fun ClassDef.stringFields(): List<Field> =
    fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == STRING }

private fun ClassDef.instanceIntField(): Field? =
    fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "I" }

private fun ClassDef.shortField(): Field? =
    fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "S" }

private fun ClassDef.enumField(): Field? =
    fields.singleOrNull { field ->
        if (AccessFlags.STATIC.isSet(field.accessFlags)) return@singleOrNull false
        if (!field.type.startsWith("L")) return@singleOrNull false
        classDefByOrNull(field.type)?.shortField() != null
    }

private fun Method.toMutableMethod(): MutableMethod {
    val descriptor = descriptor()
    return mutableClassDefBy(definingClass).methods.singleOrNull {
        it.name == name && it.descriptor() == descriptor
    } ?: throw PatchException("Could not resolve ChatGPT hook $definingClass->$name$descriptor.")
}

private fun Method.descriptor(): String =
    paramTypes().joinToString("", "(", ")") + returnType

private fun Method.paramTypes(): List<String> =
    parameters.map { it.type }
