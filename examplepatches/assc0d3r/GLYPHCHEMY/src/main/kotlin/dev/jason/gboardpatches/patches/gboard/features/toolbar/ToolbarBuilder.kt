package dev.jason.gboardpatches.patches.gboard.features.toolbar

import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.shared.fieldDescriptor
import dev.jason.gboardpatches.patches.gboard.shared.fieldReferenceOrNull
import dev.jason.gboardpatches.patches.gboard.shared.stringOrNull

internal data class AccessPointBuilder(
    val newBuilder: String,
    val setId: String,
    val setIcon: String,
    val setLabel: String,
    val setContentDescription: String,
    val setAction: String,
    val build: String,
    val labelField: String,
    val contentDescriptionField: String,
)

internal data class BuilderProperty(
    val setter: String,
    val bit: Long,
    val resourceField: String,
)

// In 18.8.1 the seed method contains these three resource IDs together.
// In 18.8.3 release, aapt2 renumbers resource IDs, so we must find the seed by
// the builder call pattern: a static factory call (Lmvd;->c()Lmuy;) followed by
// setter calls on the returned builder (l(String), i(int), j(int)).
private const val SEED_ICON_18_8_1 = 0x7f080546L
private const val SEED_LABEL_18_8_1 = 0x7f140720L
private const val SEED_CONTENT_DESCRIPTION_18_8_1 = 0x7f141218L

private const val PROPERTY_ICON = " icon"
private const val PROPERTY_LABEL = " label"
private const val PROPERTY_CONTENT_DESCRIPTION = " contentDescription"

private val PROPERTIES = listOf(PROPERTY_ICON, PROPERTY_LABEL, PROPERTY_CONTENT_DESCRIPTION)

private fun Method.body(): List<Instruction> =
    implementation?.instructions?.toList() ?: emptyList()

private fun Method.literals(): List<Long> =
    body().filterIsInstance<WideLiteralInstruction>().map { it.wideLiteral }

/// Returns true if this method is an access-point seed method.
/// Supports both 18.8.1 (hardcoded resource IDs) and 18.8.3+ (builder call pattern).
private fun Method.isAccessPointSeed(): Boolean {
    // 18.8.1 pattern: method contains all three seed resource IDs
    val literals = literals()
    if (SEED_ICON_18_8_1 in literals &&
        SEED_LABEL_18_8_1 in literals &&
        SEED_CONTENT_DESCRIPTION_18_8_1 in literals) {
        return true
    }

    // 18.8.3+ pattern: look for the specific seed method that:
    // 1. Takes a String parameter (the label) - this distinguishes text editing seed
    //    methods (nku.c/d) from generic builder factories
    // 2. Calls Lmvd;->c()Lmuy; (static factory on Descriptor returning builder)
    // 3. Returns Lmuy; (the builder type)
    // 4. Calls builder setters (l, i, j, h, g, d, c, q, a) on the returned builder
    // 5. The nku class is the ONLY one with a method NAMED 'c' (first letter) - uniquely identifies it
    val takesLabelParameter = parameterTypes.size == 1 && parameterTypes[0] == "Ljava/lang/String;"
    if (!takesLabelParameter) return false

    // Filter: must be method named 'c' (nku.c is the only seed method with this name)
    if (name != "c") return false

    val body = body()
    var sawDescriptorFactory = false
    var sawBuilderSetters = false
    var returnsBuilder = (returnType == "Lmuy;")

    for (instruction in body) {
        if (instruction is ReferenceInstruction) {
            val ref = instruction.reference
            if (ref is MethodReference) {
                // Check for the specific descriptor factory: Lmvd;->c()Lmuy;
                if (instruction.opcodeName() == "INVOKE_STATIC" &&
                    ref.parameterTypes.isEmpty() &&
                    ref.definingClass == "Lmvd;" &&
                    ref.name == "c" &&
                    ref.returnType == "Lmuy;") {
                    sawDescriptorFactory = true
                }
                // Check for builder setters on the returned builder
                if (sawDescriptorFactory && instruction.opcodeName() == "INVOKE_VIRTUAL" &&
                    ref.definingClass == "Lmuy;" &&
                    ref.name in setOf("l", "i", "j", "h", "g", "d", "c", "q", "a")) {
                    sawBuilderSetters = true
                }
            }
        }
    }
    return sawDescriptorFactory && sawBuilderSetters && returnsBuilder
}

internal fun BytecodePatchContext.resolveAccessPointBuilder(): AccessPointBuilder {
    val seeds = methodsMatching { it.isAccessPointSeed() }

    val seed = seeds.sole {
        "Expected exactly one access-point seed method — but found $it: " +
            "${seeds.map { it.toDescriptor() }}. Gboard no longer builds the text editing access " +
            "point the way this derivation assumes."
    }
    val instructions = seed.body().ifEmpty {
        error("${seed.toDescriptor()} has no implementation")
    }

    val opening = instructions.first()
    val factory = (opening as? ReferenceInstruction)?.reference as? MethodReference
    check(
        factory != null &&
            opening.opcodeName() == "INVOKE_STATIC" &&
            factory.parameterTypes.isEmpty() &&
            factory.returnType != "V",
    ) {
        "${seed.toDescriptor()} opens with `${opening.opcodeName()}`, not the zero-argument " +
            "static builder factory this derivation reads the builder type from"
    }

    val builderType = factory.returnType
    val builderClass = classDefByOrNull(builderType)
        ?: error("$builderType is not in the APK, so the access-point builder cannot be resolved")

    fun soleBuilderMethod(signature: String, what: String): Method {
        val matches = builderClass.methods.filter {
            "(${it.parameterTypes.joinToString("")})${it.returnType}" == signature
        }
        return matches.sole {
            "Expected exactly one $what on $builderType — a method with signature $signature — " +
                "but found $it: ${matches.map { it.name }}"
        }
    }

    val build = soleBuilderMethod("()${factory.definingClass}", "build method")
    val buildBody = build.body()

    val masks = buildBody.filter { it.opcodeName() == "IGET_BYTE" }
        .map { it.fieldDescriptor() }
        .distinct()

    val properties = build.resolveProperties(masks.sole {
        "Expected exactly one byte field read in ${build.toDescriptor()} — the generated " +
            "completeness mask — but found $it: $masks"
    }, builderClass)
    fun property(name: String) = properties[name]

    val setId = soleBuilderMethod("(Ljava/lang/String;)V", "stringId setter")
    val idFields = setId.body().filter { it.opcodeName() == "IPUT_OBJECT" }.map { it.fieldDescriptor() }
    val idField = idFields.sole {
        "Expected the id setter ${setId.toDescriptor()} to write exactly one field, found $idFields"
    }

    // Collect all String fields read in the build method (excluding the id field)
    val allStringFields = buildBody.filter {
        it.opcodeName() == "IGET_OBJECT" &&
            it.fieldReferenceOrNull()?.type == "Ljava/lang/String;" &&
            it.fieldDescriptor() != idField
    }.map { it.fieldDescriptor() }.distinct().toMutableList()

    // Match String fields to properties by proximity to their resource fields
    fun literalFieldFor(name: String, property: BuilderProperty): String {
        val resourceIndex = buildBody.indexOfFirst {
            it.opcodeName() == "IGET" && it.fieldDescriptor() == property.resourceField
        }
        check(resourceIndex >= 0) {
            "${build.toDescriptor()} never reads ${property.resourceField}, so the literal that " +
                "pairs with the$name property cannot be located"
        }

        // Find the closest String field to this resource field (before or after)
        val candidates = allStringFields.map { field: String ->
            val fieldIndex = buildBody.indexOfFirst {
                it.opcodeName() == "IGET_OBJECT" && it.fieldDescriptor() == field
            }
            Pair(field, kotlin.math.abs(fieldIndex - resourceIndex))
        }.sortedBy { it.second }

        val bestMatch = candidates.first().first
        allStringFields.remove(bestMatch)
        return bestMatch
    }

    val label = property(PROPERTY_LABEL) ?: error("${build.toDescriptor()} never names a label property")
    val labelField = literalFieldFor(PROPERTY_LABEL, label)

    // contentDescription may not exist as a separate property in 18.8.3
    val contentDescription = property(PROPERTY_CONTENT_DESCRIPTION)
    val contentDescriptionField = contentDescription?.let { cd ->
        if (allStringFields.isNotEmpty()) {
            literalFieldFor(PROPERTY_CONTENT_DESCRIPTION, cd)
        } else {
            // Fall back to label field if no separate contentDescription String field
            labelField
        }
    } ?: labelField

    // Only check for distinct fields if we actually found a separate contentDescription literal field
    val hasSeparateContentDescription = (contentDescription != null && contentDescriptionField != labelField)
    if (hasSeparateContentDescription) {
        check(labelField != contentDescriptionField) {
            "The label and content description resolved to the same literal field ($labelField), so " +
                "one of the two resource-id fields is not being read where this expects it"
        }
    }

    return AccessPointBuilder(
        newBuilder = "${factory.definingClass}->${factory.name}()$builderType",
        setId = setId.toDescriptor(),
        setIcon = property(PROPERTY_ICON)?.setter ?: error("${build.toDescriptor()} never names an icon property"),
        setLabel = label.setter,
        setContentDescription = contentDescription?.setter ?: label.setter,
        setAction = soleBuilderMethod("(Ljava/lang/Runnable;)V", "Runnable action setter")
            .toDescriptor(),
        build = build.toDescriptor(),
        labelField = labelField,
        contentDescriptionField = contentDescriptionField,
    )
}

private fun Method.resolveProperties(
    maskField: String,
    builderClass: ClassDef,
): Map<String, BuilderProperty> {
    val byBit = mutableMapOf<Long, BuilderProperty>()
    builderClass.methods.forEach { method ->
        if (method.parameterTypes.map(Any::toString) != listOf("I")) return@forEach
        if (method.returnType != "V") return@forEach

        val body = method.body()
        val writesMask = body.any {
            it.opcodeName() == "IPUT_BYTE" && it.fieldDescriptor() == maskField
        }
        if (!writesMask) return@forEach

        val bits = body.filterIsInstance<WideLiteralInstruction>().map { it.wideLiteral }
        val written = body.filter { it.opcodeName() == "IPUT" }.map { it.fieldDescriptor() }

        val previous = byBit.put(
            bits.sole {
                "Expected ${method.toDescriptor()} to contribute exactly one bit to $maskField, " +
                    "found $it: $bits"
            },
            BuilderProperty(method.toDescriptor(), bits.single(), written.sole {
                "Expected ${method.toDescriptor()} to write exactly one int field, found $written"
            }),
        )
        check(previous == null) {
            "${method.toDescriptor()} and ${previous?.setter} both set bit ${bits.single()} of " +
                "$maskField, so neither can be told from the other"
        }
    }

    val body = body()
    return PROPERTIES.associateWith { name ->
        val named = body.withIndex().filter { (_, instruction) -> instruction.stringOrNull() == name }
        val tested = body.take(named.sole {
            "Expected ${toDescriptor()} to name the$name property exactly once among the " +
                "properties it refuses to build without, found $it"
        }.index).lastOrNull { it is WideLiteralInstruction }
            ?: error("No mask literal precedes the$name string in ${toDescriptor()}")
        val bit = (tested as WideLiteralInstruction).wideLiteral
        byBit[bit] ?: error(
            "The$name property is tested against bit $bit of $maskField, which no setter on " +
                "${builderClass.type} sets",
        )
    }
}