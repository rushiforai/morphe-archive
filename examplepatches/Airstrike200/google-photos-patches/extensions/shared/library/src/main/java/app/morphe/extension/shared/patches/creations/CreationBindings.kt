package app.morphe.extension.shared.patches.creations

/** A status singleton: the classes that may declare it, bound name first, and its static field. */
internal data class StatusSymbol(val classes: List<String>, val field: String)

/** Getter and setter names of Photos' obfuscated MutableStateFlow. */
internal data class FlowMethods(val getter: String, val setter: String)

/**
 * Obfuscated Photos symbols, parsed from what CreationDownloaderPatch binds at build time with the
 * names of current builds filled in where the patch bound nothing.
 */
internal data class CreationBindings(
    val statusInterfaceClasses: List<String>,
    val savedStatus: StatusSymbol,
    val savingStatus: StatusSymbol,
    val tileStatusField: String,
    val tileCtorFields: List<String>,
    val stateWrapperCtorFields: List<String>,
    val mixinStateFlowField: String,
    val mixinPendingMapField: String,
    val stateFlow: FlowMethods,
    val presenterStateFlowField: String,
    val presenterRefreshMethod: String,
    val presenterPendingSetField: String,
    val presenterSavedSetField: String,
    val serviceLocatorClasses: List<String>,
    val serviceLocatorMethods: List<String>,
    val mediaUriProviderClasses: List<String>,
    val qualityEnumClasses: List<String>,
    val qualityOriginalField: String?,
    val glideClasses: List<String>,
)

/** Turns the patch's bound names into [CreationBindings] values; an empty name was not bound. */
internal object BoundNames {
    /** A constructor field order bound as "a,b,c", or the order of current builds. */
    fun fieldOrder(bound: String, fallback: List<String>): List<String> =
        if (bound.isEmpty()) fallback else bound.split(",")

    fun nameOr(bound: String, fallback: String): String = bound.ifEmpty { fallback }

    fun nameOrAbsent(bound: String): String? = bound.ifEmpty { null }
}
