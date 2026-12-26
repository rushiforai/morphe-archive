package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.instanceOf
import app.morphe.patcher.literal
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Play services client maps loader (MapsInitializer internals): returns the context whose class loader and
// resources host the maps module, cached in a static field. Real GMS rejects the re-signed app's Maps API key.
private const val MAPS_LOAD_FAILED = "Unable to load maps module, maps container context is null"

private object MapsContainerContext : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Landroid/content/Context;",
    parameters = listOf("Landroid/content/Context;", "L"),
    filters = listOf(
        string("com.google.android.gms.maps_legacy_dynamite"),
        string("com.google.android.gms.maps_core_dynamite"),
        string("com.google.android.gms.maps_dynamite"),
        string(MAPS_LOAD_FAILED),
    ),
)

// GoogleMap wrapper, anchored by addMarker; its constructor receives the IGoogleMapDelegate for every map.
private object GoogleMapAddMarker : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("Lcom/google/android/gms/maps/model/MarkerOptions;"),
    filters = listOf(
        instanceOf("Lcom/google/android/gms/maps/model/AdvancedMarkerOptions;"),
        string("MarkerOptions must not be null."),
        string("com.google.android.gms.maps.model.internal.IMarkerDelegate"),
    ),
)

private object GoogleMapConstructor : Fingerprint(
    classFingerprint = GoogleMapAddMarker,
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(opcode(Opcode.IPUT_OBJECT)),
)

// GoogleMap.getMyLocation (IGoogleMapDelegate code 23).
private object GoogleMapGetMyLocation : Fingerprint(
    classFingerprint = GoogleMapAddMarker,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Landroid/location/Location;",
    parameters = listOf(),
    filters = listOf(
        literal(0x17),
        fieldAccess(definingClass = "Landroid/location/Location;", name = "CREATOR"),
    ),
)

/**
 * Google Maps through microG, in every build with Nezumi's core. Without microG the maps come from Google
 * Play services as before. Called once per patching run, from [installNezumiCore].
 */
internal fun installMicroGMaps() {
    addMicroGQueries()
    check(MapsContainerContext.matchAll(1..1).size == 1)
    redirectMapsToMicroG(MapsContainerContext.method)
    check(GoogleMapAddMarker.matchAll(1..1).size == 1)
    check(GoogleMapConstructor.matchAll(1..1).size == 1)
    installMapLocationSource(GoogleMapConstructor.method)
    check(GoogleMapGetMyLocation.matchAll(1..1).size == 1)
    returnNullMyLocationOnFailure(GoogleMapGetMyLocation.method)
    registerTouched(PatchId.CORE, MapsContainerContext.method)
    registerTouched(PatchId.CORE, GoogleMapConstructor.method)
    registerTouched(PatchId.CORE, GoogleMapGetMyLocation.method)
}

// Serves the maps module from microG: while the loader's container cache is empty, asks MapsMicroG for microG's
// package context and caches and returns it; a null answer runs the original Google Play services lookup. The cache
// check comes first so the extension only runs on a fresh load (first use, or Zalo's UnsatisfiedLinkError retry,
// where MapsMicroG falls back to Google Play services).
private fun redirectMapsToMicroG(method: MutableMethod) {
    val instructions = method.implementation!!.instructions
    val first = instructions.first()
    fun FieldReference.same(other: FieldReference) =
        definingClass == other.definingClass && name == other.name && type == other.type
    val cache = (first as? ReferenceInstruction)?.reference as? FieldReference
    check(first.opcode == Opcode.SGET_OBJECT && cache != null && cache.definingClass == method.definingClass &&
        cache.type == "Landroid/content/Context;") { "Maps loader does not start with its container cache read" }
    val register = (first as OneRegisterInstruction).registerA
    check(register < 16) { "Maps loader cache register v$register is out of range" }
    val failure = instructions.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == MAPS_LOAD_FAILED
    }
    val stores = instructions.withIndex().filter { (_, instruction) ->
        instruction.opcode == Opcode.SPUT_OBJECT &&
            ((instruction as ReferenceInstruction).reference as? FieldReference)?.same(cache) == true
    }
    check(stores.size == 1 && stores.single().index < failure) { "Unexpected maps container cache writes" }
    val field = "${cache.definingClass}->${cache.name}:${cache.type}"
    method.addInstructionsWithLabels(0, """
        sget-object v$register, $field
        if-nez v$register, :nezumi_maps_original
        invoke-static {p0}, $MAPS_MICROG->getMapsContext(Landroid/content/Context;)Landroid/content/Context;
        move-result-object v$register
        if-eqz v$register, :nezumi_maps_original
        sput-object v$register, $field
        return-object v$register
    """.trimIndent(), ExternalLabel("nezumi_maps_original", first))
}

// microG's map asks microG's fused location service for the last location on the main thread once my-location is
// on, which never answers inside Zalo (ANR). Every GoogleMap is built here before Zalo enables my-location, so
// MapsLocationSource sets a LocationManager-backed location source on it first (no-op when maps use real GMS).
private fun installMapLocationSource(constructor: MutableMethod) {
    val owner = classDefBy(constructor.definingClass)
    check(owner.methods.count { it.name == "<init>" } == 1) { "GoogleMap wrapper has more than one constructor" }
    val delegateType = constructor.parameterTypes.single().toString()
    fun implementsIInterface(type: String): Boolean {
        var current: String? = type
        while (current != null && current != "Ljava/lang/Object;") {
            val classDef = classDefByOrNull(current) ?: return false
            if ("Landroid/os/IInterface;" in classDef.interfaces) return true
            current = classDef.superclass
        }
        return false
    }
    check(implementsIInterface(delegateType)) { "GoogleMap delegate $delegateType is not an IInterface" }
    val instructions = constructor.implementation!!.instructions
    check(constructor.implementation!!.tryBlocks.isEmpty()) { "GoogleMap constructor has unexpected try blocks" }
    val stores = instructions.filter { it.opcode == Opcode.IPUT_OBJECT }
    val store = stores.singleOrNull() as? TwoRegisterInstruction
    val field = (store as? ReferenceInstruction)?.reference as? FieldReference
    val delegateRegister = constructor.implementation!!.registerCount - 1
    check(store != null && field != null && field.definingClass == owner.type && field.type == delegateType &&
        store.registerA == delegateRegister) { "GoogleMap constructor does not store its delegate parameter" }
    val returns = instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
    check(returns.size == 1) { "GoogleMap constructor has ${returns.size} returns" }
    constructor.addInstructions(returns.single().index,
        "invoke-static {p1}, $MAPS_LOCATION_SOURCE->install(Ljava/lang/Object;)V")
}

// microG's getMyLocation runs in-process and throws Mapbox's LocationComponentNotInitializedException (a
// RuntimeException) until the map style has loaded; Zalo only catches RemoteException there, and that handler
// rethrows it as RuntimeRemoteException. Add a RuntimeException catch over the same range that returns null
// ("no location yet"), which every caller handles. The stock RemoteException handler is kept unchanged.
// Harmless with real GMS, where the call is a remote transact that does not throw RuntimeExceptions.
private fun returnNullMyLocationOnFailure(method: MutableMethod) {
    val implementation = method.implementation!!
    val tryBlocks = implementation.tryBlocks
    check(tryBlocks.size == 1 && tryBlocks.single().exceptionHandler.exceptionType == "Landroid/os/RemoteException;") {
        "GoogleMap.getMyLocation: expected one RemoteException try block"
    }
    check(implementation.registerCount >= 1) { "GoogleMap.getMyLocation has no register for null" }
    val tryBlock = tryBlocks.single()
    val handler = implementation.instructions.size
    method.addInstructions(handler, "const/4 v0, 0x0\nreturn-object v0")
    implementation.addCatch("Ljava/lang/RuntimeException;", tryBlock.start, tryBlock.end,
        implementation.newLabelForIndex(handler))
}
