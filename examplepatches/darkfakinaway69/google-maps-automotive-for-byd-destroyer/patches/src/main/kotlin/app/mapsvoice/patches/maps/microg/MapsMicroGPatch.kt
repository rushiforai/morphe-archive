package app.mapsvoice.patches.maps.microg

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.mapsvoice.patches.maps.MAPS_PACKAGE
import app.mapsvoice.patches.maps.MAPS_SUPPORT
import app.mapsvoice.patches.maps.PATCHED_MAPS_PACKAGE
import app.mapsvoice.patches.maps.isExtensionCode
import app.mapsvoice.patches.maps.isMapsCode
import app.mapsvoice.patches.maps.mapsMethodsWhere
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.maps.stringRef
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.xml.XmlElement
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import java.util.logging.Logger

// Google Maps Automotive on a head unit without Google Play services, using Morphe MicroG 8.0 or newer (MicroG-RE until 7) instead.
//
// - The app is renamed to app.morphe.android.apps.maps (the way Morphe renames YouTube Music), with every name that
//   Android keeps per app: its processes, its own permissions and all its content provider names, so it installs
//   next to stock Maps. Maps' code names its ":horizon" process and three of its providers, which are renamed too.
// - Every name of Play services that Maps uses (package, permissions, intent actions, providers, the "com.google"
//   account type) gets Morphe MicroG's ("app.morphe" for "com.google"; MicroG 7 and older had "app.revanced"). The location
//   service is the exception: MicroG versions answer to Google's action or to their own, so MapsSupport picks.
// - Play services availability checks pass; the manifest tells MicroG the original app and signature.
// - Car.createCar goes through a bridge that answers "no car service" on Android without the car library (a BYD head
//   unit on plain Android), instead of crashing.
// - Maps exits at start as the system user on an automotive device, to leave user 0 to Android Automotive's own
//   users. BYD runs every app as user 0 (DiLink 5 declares the automotive feature), so that exit is skipped.
// - Opening Maps says so when MicroG is missing or turned off.

private const val MICROG = "app.morphe.android.gms"
private const val VENDOR = "app.morphe"

/** Which MicroG a patched app uses. This name is the same for every MicroG: 8.0 looks here for apps that still need 7. */
private const val MICROG_NAME_METADATA = "app.revanced.MICROG_PACKAGE_NAME"
/** MicroG 7 and older, to say that it has to be 8.0. */
private const val OLD_MICROG = "app.revanced.android.gms"
private const val GMS_PACKAGE = "com.google.android.gms"

/**
 * SHA-1 of the certificate MicroG presents for the app. Google's Maps certificate (as phone Maps), which Google's
 * servers accept for Maps' API key; the Automotive build's own certificate is not on MicroG's list.
 */
private const val MAPS_SIGNATURE_SHA1 = "38918a453d07199354f8b19af05ec6562ced5788"

private const val AUTOMOTIVE_FEATURE = "android.hardware.type.automotive"
private const val LOCATION_ACTION = "com.google.android.location.internal.GoogleLocationManagerService.START"
private const val GMS_VERSION_METADATA = "com.google.android.gms.version"
private const val PLAY_SERVICES_MISSING = "Google Play Services not available"
private const val SYSTEM_USER_MESSAGE = "Receivers must only be disabled for the system user."
private const val CAR_CLASS = "Landroid/car/Car;"

private val logger = Logger.getLogger("app.mapsvoice.patches.maps.microg.MapsMicroGPatch")

private val permissionTags = setOf("permission", "permission-group", "permission-tree")
private val permissionUseTags = permissionTags + setOf("uses-permission", "uses-permission-sdk-23")
private val permissionAttributes = setOf(
    "android:permission", "android:readPermission", "android:writePermission", "android:permissionGroup",
)

private fun toMicroG(name: String) = VENDOR + name.removePrefix("com.google")

/** Maps' own names for itself: the app ("Google Maps") and in choosers and recents ("Maps"). */
private val appLabels = setOf("@string/EGMM_MAPS_APP_NAME", "@string/MAPS_APP_NAME")

private val appNameOption = stringOption(
    key = "appName",
    default = "Maps",
    values = mapOf("Maps" to "Maps", "Google Maps" to "Google Maps"),
    title = "App name",
    description = "The name under the app's icon. Stock Google Maps Automotive says \"Google Maps\"; this " +
        "patch names it \"Maps\" unless you choose otherwise.",
    required = true,
) { !it.isNullOrBlank() }

private val packageNameOption = stringOption(
    key = "packageName",
    default = PATCHED_MAPS_PACKAGE,
    values = mapOf(
        "$PATCHED_MAPS_PACKAGE (renamed, default)" to PATCHED_MAPS_PACKAGE,
        "$MAPS_PACKAGE (original)" to MAPS_PACKAGE,
    ),
    title = "Package name",
    description = "Renamed ($PATCHED_MAPS_PACKAGE, the default, the way Morphe renames YouTube Music): installs " +
        "next to stock Maps. Original ($MAPS_PACKAGE): replaces it; uninstall Google's Maps first, as the signature " +
        "differs.",
    required = true,
) { it != null && Regex("[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+").matches(it.trim()) }

/** The package name Maps gets (the option's). */
private var targetPackage = PATCHED_MAPS_PACKAGE

@Suppress("unused")
val mapsMicroGPatch = patch(
    name = "MicroG-RE support" /* kept: Morphe Manager remembers which patches were chosen by their name */,
    description = "Lets Google Maps Automotive run without Google Play services, using Morphe MicroG 8.0 or newer " +
        "(app.morphe.android.gms) for sign-in, location and traffic. The app becomes " +
        "$PATCHED_MAPS_PACKAGE by default, so it installs next to stock Maps (Package name option). Morphe MicroG 8.0 " +
        "must be installed; MicroG 7 and older don't work with it.",
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE)
    extendWith("extensions/extension.mpe")
    appNameOption()
    packageNameOption()

    execute {
        targetPackage = packageNameOption.value!!.trim()
        val manifest = patchManifest(appNameOption.value!!.trim())
        val strings = rewriteStrings(manifest.authorities)
        val checks = passAvailabilityChecks()
        val locations = useMicroGLocation()
        val cars = guardCarCreation()
        val exit = skipSystemUserExit()
        hookMicroGCheck(manifest.mainActivity)
        logger.info(
            "MicroG support: $targetPackage, ${manifest.renamed} manifest names; $strings code strings; " +
                "$checks availability checks; $locations location actions; $cars Car.createCar calls; " +
                "system-user exit ${if (exit) "skipped" else "not found"}",
        )
    }
}

// ---- Manifest ----

private class ManifestResult(val authorities: Map<String, String>, val mainActivity: String, val renamed: Int)

private fun patchManifest(appName: String): ManifestResult = resourceXml("AndroidManifest.xml").use { xml ->
    val root = xml.root
    val packageName = root.attribute("package")
    if (packageName != MAPS_PACKAGE) {
        throw PatchException(
            "Expected $MAPS_PACKAGE, found $packageName: patch the original Google Maps Automotive, without " +
                "fangkampanat's patches (they bring his own MicroG patch)",
        )
    }
    if (xml.elements("uses-feature").none { it.attribute("android:name") == AUTOMOTIVE_FEATURE }) {
        throw PatchException("This is phone Google Maps (no $AUTOMOTIVE_FEATURE): use Google Maps Automotive")
    }
    val all = mutableListOf<XmlElement>()
    fun collect(element: XmlElement) {
        all += element
        element.children.forEach(::collect)
    }
    collect(root)

    root.setAttribute("package", targetPackage)
    // The app's name (under its icon, in recents and choosers), wherever the manifest uses Maps' own names for it.
    val labelled = all.filter { it.attribute("android:label") in appLabels }
    labelled.forEach { it.setAttribute("android:label", appName) }
    logger.info("App name \"$appName\" on ${labelled.size} manifest elements")
    // Phone and Automotive Maps share the user ID "com.google.android.apps.maps" up to Android 12L; the renamed app
    // must not join (or keep) another app's user ID.
    listOf("android:sharedUserId", "android:sharedUserMaxSdkVersion", "android:sharedUserLabel").forEach {
        if (root.hasAttribute(it)) root.removeAttribute(it)
    }

    val ownPermissions = all.filter { it.tag in permissionTags }
        .mapNotNull { it.attribute("android:name") }
        .filter { it.startsWith("$MAPS_PACKAGE.") }
        .associateWith { targetPackage + it.removePrefix(MAPS_PACKAGE) }
    val authorities = linkedMapOf<String, String>()
    var renamed = 0
    fun rename(element: XmlElement, attribute: String, value: String) {
        element.setAttribute(attribute, value)
        renamed++
    }
    for (element in all) {
        for (attribute in element.attributeNames.toList()) {
            val value = element.attribute(attribute) ?: continue
            when {
                attribute == "android:authorities" -> {
                    val names = value.split(';').map { name ->
                        val new = if (name.contains(MAPS_PACKAGE)) {
                            name.replace(MAPS_PACKAGE, targetPackage)
                        } else if (targetPackage == MAPS_PACKAGE) {
                            name   // the original name: Maps' own providers keep theirs
                        } else {
                            "$targetPackage.$name"
                        }
                        authorities[name] = new
                        new
                    }
                    rename(element, attribute, names.joinToString(";"))
                }

                (attribute == "android:process" || attribute == "android:taskAffinity") &&
                    (value == MAPS_PACKAGE || value.startsWith("$MAPS_PACKAGE:") || value.startsWith("$MAPS_PACKAGE.")) ->
                    rename(element, attribute, targetPackage + value.removePrefix(MAPS_PACKAGE))

                (attribute == "android:name" && element.tag in permissionUseTags) || attribute in permissionAttributes -> {
                    val new = ownPermissions[value] ?: microGName(value)
                    if (new != value) rename(element, attribute, new)
                }

                attribute == "android:name" && element.tag == "action" -> {
                    val new = microGName(value)
                    if (new != value) rename(element, attribute, new)
                }
            }
        }
    }

    // Android 11+ shows an app only the packages it declares.
    val queries = xml.elements("queries").firstOrNull() ?: root.insertChild(0, "queries") {}
    for (name in listOf(MICROG, OLD_MICROG)) {
        if (queries.children("package").none { it.attribute("android:name") == name }) {
            queries.appendChild("package") { setAttribute("android:name", name) }
        }
    }
    // Who the app really is, so MicroG signs in and answers as Google Maps.
    val application = xml.elements("application").single()
    fun metaData(name: String, value: String) {
        val existing = application.children("meta-data").firstOrNull { it.attribute("android:name") == name }
        (existing ?: application.appendChild("meta-data") {}).apply {
            setAttribute("android:name", name)
            setAttribute("android:value", value)
        }
    }
    metaData("$MICROG.SPOOFED_PACKAGE_NAME", MAPS_PACKAGE)
    metaData("$MICROG.SPOOFED_PACKAGE_SIGNATURE", MAPS_SIGNATURE_SHA1)
    metaData(MICROG_NAME_METADATA, MICROG)
    metaData("$MICROG.MICROG_PACKAGE_NAME", MICROG)

    val mainActivity = all.filter { it.tag == "activity" || it.tag == "activity-alias" }.firstOrNull { activity ->
        activity.children("intent-filter").any { filter ->
            filter.children("action").any { it.attribute("android:name") == "android.intent.action.MAIN" } &&
                filter.children("category").any { it.attribute("android:name") == "android.intent.category.LAUNCHER" }
        }
    }?.let { it.attribute("android:targetActivity") ?: it.attribute("android:name") }
        ?: throw PatchException("No launcher activity in the manifest")
    val mainName = if (mainActivity.startsWith('.')) MAPS_PACKAGE + mainActivity else mainActivity

    logger.info("Manifest: providers ${authorities.entries.joinToString { "${it.key} -> ${it.value}" }}")
    ManifestResult(authorities, "L" + mainName.replace('.', '/') + ";", renamed)
}

/** Play services' name for a permission or intent action, or [value] unchanged. */
private fun microGName(value: String): String = when {
    value.startsWith("com.google.android.c2dm.") -> toMicroG(value)
    value in gmsNames -> toMicroG(value)
    else -> value
}

private val gmsNames: Set<String> by lazy {
    (GMS_NAMES + GMS_AUTHORITIES + GMS_PACKAGE + listOf(
        "com.google.android.gms.auth.accounts",
        "com.google.android.gms.chimera",
        "com.google.android.gms.fonts",
        "com.google.android.gms.phenotype",
        "com.google.android.providers.gsf.permission.READ_GSERVICES",
    )).toSet()
}

// ---- Code strings ----

private fun rewriteStrings(authorities: Map<String, String>): Int {
    val exact = HashMap<String, String>()
    gmsNames.forEach { exact[it] = toMicroG(it) }
    exact["com.google"] = VENDOR   // the account type of MicroG's Google accounts
    exact["subscribedfeeds"] = "$VENDOR.subscribedfeeds"
    // Maps' own provider names that do not contain its package (the others it builds from getPackageName()).
    authorities.filterKeys { !it.contains(MAPS_PACKAGE) }.forEach { (old, new) -> exact[old] = new }

    fun contentRoute(uri: String): String {
        val rest = uri.removePrefix("content://")
        val authority = rest.substringBefore('/')
        val new = authorities[authority] ?: when {
            authority in GMS_AUTHORITIES || authority == GMS_PACKAGE || authority.startsWith("$GMS_PACKAGE.") ||
                authority == "com.google.android.gsf.gservices" || authority == "com.google.settings" ->
                toMicroG(authority)

            authority == "subscribedfeeds" -> "$VENDOR.subscribedfeeds"
            else -> return uri
        }
        return "content://$new" + rest.removePrefix(authority)
    }

    fun transform(value: String): String = exact[value] ?: when {
        value.startsWith("com.google.android.c2dm.") -> toMicroG(value)
        // Maps compares its process name with these, and the processes are renamed.
        value.startsWith("$MAPS_PACKAGE:") -> targetPackage + value.removePrefix(MAPS_PACKAGE)
        value.startsWith("content://") -> contentRoute(value)
        else -> value
    }

    val filters = exact.keys.map { string(it) } + listOf(
        string("com.google.android.c2dm.", StringComparisonType.STARTS_WITH),
        string("$MAPS_PACKAGE:", StringComparisonType.STARTS_WITH),
        string("content://", StringComparisonType.STARTS_WITH),
    )
    var changed = 0
    replaceStrings(filters) { method, _, value ->
        if (isExtensionCode(method.definingClass)) {
            value
        } else {
            transform(value).also { if (it != value) changed++ }
        }
    }
    return changed
}

// ---- Availability checks ----

private val contextInt = listOf("Landroid/content/Context;", "I")

private fun passAvailabilityChecks(): Int {
    // GooglePlayServicesUtil's check, which reads Play services' version from the manifest.
    val checks = mapsMethodsWhere { it.stringRef() == GMS_VERSION_METADATA }
        .filter { (_, m) -> m.returnType == "I" && m.parameterTypes.map(CharSequence::toString) == contextInt }
    // The "make sure Play services are available" check (throws when not), and GoogleApiAvailability's check it calls.
    val ensures = mapsMethodsWhere { it.stringRef() == PLAY_SERVICES_MISSING }
        .filter { (_, m) -> m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == contextInt }
    if (checks.isEmpty() || ensures.isEmpty()) {
        throw PatchException("Play services checks not found (${checks.size} checks, ${ensures.size} ensures)")
    }
    val apiChecks = ensures.flatMap { (_, m) ->
        m.implementation!!.instructions.mapNotNull { it.methodRef() }
            .filter { it.returnType == "I" && it.parameterTypes.map(CharSequence::toString) == contextInt }
            .mapNotNull { ref -> resolveMethod(ref.definingClass, ref.name, contextInt, "I") }
    }
    val returnSuccess = (checks + apiChecks).distinctBy { (c, m) -> c.type + m.name }
    returnSuccess.forEach { (c, m) -> mutable(c, m).addInstructions(0, "const/4 v0, 0x0\nreturn v0") }
    ensures.forEach { (c, m) -> mutable(c, m).addInstruction(0, "return-void") }
    return returnSuccess.size + ensures.size
}

/** [name]([parameters])[returnType] in [type] or the nearest Maps class above it that declares it. */
private fun resolveMethod(type: String, name: String, parameters: List<String>, returnType: String) =
    generateSequence(classDefByOrNull(type)) { c -> c.superclass?.takeIf(::isMapsCode)?.let { classDefByOrNull(it) } }
        .firstNotNullOfOrNull { c ->
            c.methods.firstOrNull {
                it.name == name && it.returnType == returnType && it.implementation != null &&
                    it.parameterTypes.map(CharSequence::toString) == parameters
            }?.let { c to it }
        }

// ---- Location ----

private fun useMicroGLocation(): Int {
    // Maps' getters of the action: const-string, return-object.
    val getters = mapsMethodsWhere { it.stringRef() == LOCATION_ACTION }.filter { (_, m) ->
        val code = m.implementation!!.instructions.toList()
        m.returnType == "Ljava/lang/String;" && m.parameterTypes.isEmpty() && code.size == 2 &&
            code[1].opcode == Opcode.RETURN_OBJECT
    }
    if (getters.isEmpty()) throw PatchException("Maps' location service action getters not found")
    getters.forEach { (c, m) ->
        val method = mutable(c, m)
        val register = (method.implementation!!.instructions.first() as OneRegisterInstruction).registerA
        method.replaceInstruction(0, "invoke-static {}, $MAPS_SUPPORT->locationAction()Ljava/lang/String;")
        method.addInstruction(1, "move-result-object v$register")
    }
    return getters.size
}

// ---- Car library ----

private fun guardCarCreation(): Int {
    val calls = mapsMethodsWhere { i ->
        (i.opcode == Opcode.INVOKE_STATIC || i.opcode == Opcode.INVOKE_STATIC_RANGE) &&
            i.methodRef()?.let { it.definingClass == CAR_CLASS && it.name == "createCar" } == true
    }
    if (calls.isEmpty()) return 0
    val support = mutableClassDefBy(MAPS_SUPPORT)
    val bridges = HashMap<String, ImmutableMethodReference>()
    var count = 0
    calls.forEach { (c, m) ->
        val method = mutable(c, m)
        method.implementation!!.instructions.toList().forEachIndexed { index, instruction ->
            val ref = instruction.methodRef() ?: return@forEachIndexed
            if (ref.definingClass != CAR_CLASS || ref.name != "createCar" ||
                (instruction.opcode != Opcode.INVOKE_STATIC && instruction.opcode != Opcode.INVOKE_STATIC_RANGE)
            ) {
                return@forEachIndexed
            }
            val parameters = ref.parameterTypes.map(CharSequence::toString)
            val bridge = bridges.getOrPut(parameters.joinToString("")) {
                val parameterRegisters = parameters.sumOf { if (it == "J" || it == "D") 2 else 1 }
                support.methods.add(
                    ImmutableMethod(
                        MAPS_SUPPORT, "createCar",
                        parameters.map { ImmutableMethodParameter(it, null, null) },
                        ref.returnType, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                        null, null, MutableMethodImplementation(parameterRegisters + 1),
                    ).toMutable().apply {
                        addInstructionsWithLabels(
                            0,
                            """
                                invoke-static {}, $MAPS_SUPPORT->hasCarLibrary()Z
                                move-result v0
                                if-eqz v0, :no_car
                                invoke-static/range { p0 .. p${parameterRegisters - 1} }, ${ref.definingClass}->createCar(${parameters.joinToString("")})${ref.returnType}
                                move-result-object v0
                                return-object v0
                                :no_car
                                const/4 v0, 0x0
                                return-object v0
                            """,
                        )
                    },
                )
                ImmutableMethodReference(MAPS_SUPPORT, "createCar", parameters, ref.returnType)
            }
            method.replaceInstruction(index, staticCall(instruction, bridge))
            count++
        }
    }
    return count
}

/** invoke-static of [reference] with the registers of [call] (an invoke of the same arguments). */
internal fun staticCall(call: com.android.tools.smali.dexlib2.iface.instruction.Instruction, reference: ImmutableMethodReference): com.android.tools.smali.dexlib2.builder.BuilderInstruction =
    when (call) {
        is RegisterRangeInstruction ->
            BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, call.startRegister, call.registerCount, reference)

        is FiveRegisterInstruction -> BuilderInstruction35c(
            Opcode.INVOKE_STATIC, call.registerCount, call.registerC, call.registerD, call.registerE,
            call.registerF, call.registerG, reference,
        )

        else -> throw PatchException("Not an invoke: ${call.opcode}")
    }

// ---- System user ----

/**
 * Maps' Application.onCreate: "if (main process && system user && automotive feature) { check; disable the main
 * process's receivers; System.exit(0) }". The feature check's result becomes false, so Maps starts normally.
 */
private fun skipSystemUserExit(): Boolean {
    val found = mapsMethodsWhere { it.stringRef() == SYSTEM_USER_MESSAGE }
    if (found.size != 1) {
        logger.warning("System-user exit: ${found.size} methods with its message; left as is")
        return false
    }
    val method = mutable(found[0].first, found[0].second)
    val code = method.implementation!!.instructions
    val message = code.indexOfFirst { it.stringRef() == SYSTEM_USER_MESSAGE }
    val exit = code.indexOfFirst { it.methodRef()?.let { r -> r.definingClass == "Ljava/lang/System;" && r.name == "exit" } == true }
    if (exit < message) {
        logger.warning("System-user exit: no System.exit after the message; left as is")
        return false
    }
    // The last (Context)Z static check before the message whose result skips the block.
    for (index in message - 1 downTo 0) {
        val call = code[index]
        val ref = call.methodRef() ?: continue
        if (call.opcode != Opcode.INVOKE_STATIC || ref.returnType != "Z" ||
            ref.parameterTypes.map(CharSequence::toString) != listOf("Landroid/content/Context;")
        ) {
            continue
        }
        val result = code.getOrNull(index + 1) as? OneRegisterInstruction ?: continue
        val branch = code.getOrNull(index + 2)
        if (code[index + 1].opcode != Opcode.MOVE_RESULT || branch?.opcode != Opcode.IF_EQZ) continue
        if ((branch as OneRegisterInstruction).registerA != result.registerA) continue
        if ((branch as BuilderOffsetInstruction).target.location.index <= exit) continue
        val register = result.registerA
        method.replaceInstruction(index + 1, if (register < 16) "const/4 v$register, 0x0" else "const/16 v$register, 0x0")
        logger.info("System-user exit: the automotive feature check at $index of ${method.definingClass} now answers no")
        return true
    }
    logger.warning("System-user exit: its condition was not found; left as is")
    return false
}

// ---- MicroG check ----

private fun hookMicroGCheck(mainActivity: String) {
    val (classDef, onCreate) = resolveMethod(mainActivity, "onCreate", listOf("Landroid/os/Bundle;"), "V")
        ?: throw PatchException("onCreate of $mainActivity not found")
    mutable(classDef, onCreate).addInstruction(0, "invoke-static {p0}, $MAPS_SUPPORT->checkMicroG(Landroid/app/Activity;)V")
}

