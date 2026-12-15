package app.sjshb57.patches.baidumap.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.referenceAt
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val ADAPTER_CLASS = "Lapp/morphe/extension/baidumap/talos/TalosBundleAdapter;"
private const val DATA_BUFFER_TRANSLATE = "Lcom/baidu/talos/core/data/DataBuffer;->translate(Ljava/lang/Object;)[B"
private val BRIDGE_RUNNERS = listOf(
    "Lcom/baidu/talos/core/bridge/TalosBridge\$2;",
    "Lcom/baidu/talos/core/bridge/TalosBridge\$3;",
)

private val hiddenCardIds = linkedSetOf<String>()
private val hiddenFeatures = linkedSetOf<String>()

internal fun mineCardPatch(
    name: String,
    description: String,
    vararg cardIds: String,
    default: Boolean = true,
) = patch(
    name = name,
    description = description,
    default = default,
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Mine")
    dependsOn(talosBundlePatch)

    execute {
        hiddenCardIds.addAll(cardIds)
    }
}

internal fun mineFeaturePatch(
    name: String,
    description: String,
    featureKey: String,
    default: Boolean = true,
) = talosFeaturePatch(
    name = name,
    description = description,
    categoryName = "Mine",
    featureKey = featureKey,
    default = default,
)

internal fun nearbyFeaturePatch(
    name: String,
    description: String,
    featureKey: String,
    default: Boolean = true,
) = talosFeaturePatch(
    name = name,
    description = description,
    categoryName = "Nearby",
    featureKey = featureKey,
    default = default,
)

internal fun talosFeaturePatch(
    name: String,
    description: String,
    categoryName: String,
    featureKey: String,
    default: Boolean = true,
) = patch(
    name = name,
    description = description,
    default = default,
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category(categoryName)
    dependsOn(talosBundlePatch)

    execute {
        hiddenFeatures.add(featureKey)
    }
}

internal val talosBundlePatch = patch {
    extendWith("extensions/baidumap.mpe")

    execute {
        hiddenCardIds.clear()
        hiddenFeatures.clear()
    }

    finalize {
        try {
            if (hiddenCardIds.isEmpty() && hiddenFeatures.isEmpty()) return@finalize

            val adapterClass = mutableClassDefBy(ADAPTER_CLASS)
            if (hiddenCardIds.isNotEmpty()) {
                setCsvGetter(adapterClass, "getHiddenCardIdsCsv", hiddenCardIds)
            }
            if (hiddenFeatures.isNotEmpty()) {
                setCsvGetter(adapterClass, "getHiddenFeaturesCsv", hiddenFeatures)
            }

            for (owner in BRIDGE_RUNNERS) {
                val method = mutableClassDefBy(owner).methods.single {
                    it.name == "run" && it.parameterTypes.isEmpty() && it.returnType == "V"
                }
                val instructions = checkNotNull(method.implementation).instructions
                val index = instructions.indices.single {
                    instructions[it].opcode == Opcode.INVOKE_STATIC && instructions.referenceAt(it)?.toString() == DATA_BUFFER_TRANSLATE
                }
                val call = instructions[index].registersUsed
                val paramGet = instructions.getOrNull(index - 1)
                check(
                    paramGet != null &&
                        paramGet.opcode == Opcode.IGET_OBJECT &&
                        instructions.referenceAt(index - 1)?.toString()?.endsWith(":Lcom/baidu/talos/core/data/ParamMap;") == true &&
                        call.size == 1 &&
                        paramGet.registersUsed.first() == call.single(),
                ) { "Unexpected TalosBridge.run ParamMap flow in $owner" }

                method.addInstructions(
                    index,
                    "invoke-static {v${call.single()}}, $ADAPTER_CLASS->adapt(Ljava/lang/Object;)V",
                )
            }
        } finally {
            hiddenCardIds.clear()
            hiddenFeatures.clear()
        }
    }
}

private fun setCsvGetter(
    adapterClass: MutableClass,
    methodName: String,
    values: Set<String>,
) {
    val method = adapterClass.methods.single {
        it.name == methodName && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
    }
    val implementation = checkNotNull(method.implementation)
    val instructions = implementation.instructions
    check(instructions.size == 2 && implementation.tryBlocks.isEmpty() &&
        instructions[0].opcode in listOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO) &&
        (instructions.referenceAt(0) as? StringReference)?.string == "" &&
        instructions[1].opcode == Opcode.RETURN_OBJECT &&
        instructions[0].registersUsed == instructions[1].registersUsed) {
        "Unexpected Talos configuration getter: $methodName"
    }
    val register = instructions[0].registersUsed.single()
    val csv = values.sorted().joinToString(",")
    method.replaceInstruction(0, "const-string v$register, \"$csv\"")
}
