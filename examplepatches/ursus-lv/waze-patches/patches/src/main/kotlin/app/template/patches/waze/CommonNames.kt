package app.template.patches.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.Method

internal const val CONFIG_VALUES = "Lcom/waze/config/ConfigValues;"
private const val CONFIG_MANAGER = "Lcom/waze/ConfigManager;"
internal const val COMPOSER = "Landroidx/compose/runtime/Composer;"
internal const val MODIFIER = "Landroidx/compose/ui/Modifier;"

/** Gets the configuration from Waze's dependency injection. */
internal object ConfigManagerInstanceFingerprint : Fingerprint(
    definingClass = CONFIG_MANAGER,
    isStatic = true,
    returnType = CONFIG_MANAGER,
    parameters = listOf(),
)

/** Compose's collectAsState() for a StateFlow. Kotlin's own types in it are minified. */
internal object CollectAsStateFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/runtime/SnapshotStateKt;",
    name = "collectAsState",
    parameters = listOf(
        "L", "L", "Landroidx/compose/runtime/SnapshotMutationPolicy;", COMPOSER, "I", "I"
    ),
)

/** Compose's AndroidView(), whose first parameter is a Kotlin function with one parameter. */
internal object AndroidViewFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/ui/viewinterop/AndroidView_androidKt;",
    name = "AndroidView",
    parameters = listOf("L", MODIFIER, "L", COMPOSER, "I", "I"),
)

/** Kotlin's Unit, which tells its name in toString(). */
private object UnitFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("kotlin.Unit"),
)

/** Kotlin's StateFlow. */
internal fun stateFlow() = CollectAsStateFingerprint.originalMethod.typeList[0]

/** Kotlin's Function1. */
internal fun function1() = AndroidViewFingerprint.originalMethod.typeList[0]

/** The class of the configuration values that hold a text. */
internal fun textConfig() = configType("CONFIG_VALUE_MAP_PERSPECTIVE")

private fun configType(name: String) = classDefBy(CONFIG_VALUES).fields.filter { it.name == name }
    .only(name).type

/** The names that more than one patch needs. */
internal fun commonNames(): Map<String, String> {
    val stateFlow = classDefBy(stateFlow())
    val config = classDefBy(classDefBy(textConfig()).superclass!!)
    // Waze reads a value with a method that returns its own type, such as Boolean. The one of the base
    // class returns any object, and calls that method.
    val typedGet = MarketplaceValueFingerprint.originalMethod.instructions
        .dropWhile { it.fieldReference?.definingClass != CONFIG_VALUES }
        .firstNotNullOf { it.methodReference }
    val get = classDefBy(typedGet.definingClass).method(OBJECT) { method ->
        method.instructions.any { it.methodReference?.toString() == typedGet.toString() }
    }
    val inject = ConfigManagerInstanceFingerprint.originalMethod.instructions
        .mapNotNull { it.methodReference }
        .filter { it.returnType == OBJECT && it.parameterTypes.singleOrNull()?.toString() == "Ljava/lang/Class;" }
        .only("the call to Waze's dependency injection")
    val unit = UnitFingerprint.originalClassDef
    // Kotlin's name for its internal values is in the class.
    val flows = classWithStrings("NONE", "PENDING") { flows ->
        flows.methods.any { it.makesFlow(stateFlow.type) }
    }

    return mapOf(
        "Unit" to unit.type.className,
        "Unit.INSTANCE" to unit.fields.filter { it.type == unit.type }.only("Kotlin's Unit").name,
        "Function1" to function1().className,
        "Injection" to inject.definingClass.className,
        "Injection.get" to inject.name,
        "ConfigValue" to config.type.className,
        "ConfigValue.get" to get.name,
        "ConfigValue.flow" to config.method(stateFlow.type).name,
        "StateFlow" to stateFlow.type.className,
        "StateFlow.value" to stateFlow.method(OBJECT).name,
        "StateFlows" to flows.type.className,
        "StateFlows.create" to flows.methods.filter { it.makesFlow(stateFlow.type) }
            .only("Kotlin's MutableStateFlow()").name,
    )
}

private fun Method.makesFlow(stateFlow: String) =
    isStatic && typeList == listOf(OBJECT) && returnType.startsWith("L") &&
        classDefByOrNull(returnType)?.interfaces?.contains(stateFlow) == true

/** Adds the names that more than one patch needs. Not a patch to choose. */
internal val commonNamesPatch = patch {
    extendWith("extensions/extension.mpe")

    execute {
        addNames(commonNames())
    }
}
