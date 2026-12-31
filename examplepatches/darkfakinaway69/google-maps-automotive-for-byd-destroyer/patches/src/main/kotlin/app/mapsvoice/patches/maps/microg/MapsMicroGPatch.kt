package app.mapsvoice.patches.maps.microg

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.mapsvoice.patches.maps.CodeMap
import app.mapsvoice.patches.maps.MAPS_PACKAGE
import app.mapsvoice.patches.maps.MAPS_SUPPORT
import app.mapsvoice.patches.maps.PATCHED_MAPS_PACKAGE
import app.mapsvoice.patches.maps.callInstead
import app.mapsvoice.patches.maps.isExtensionCode
import app.mapsvoice.patches.maps.isPartOfMaps
import app.mapsvoice.patches.maps.key
import app.mapsvoice.patches.maps.mapsMethodsWhere
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.maps.named
import app.mapsvoice.patches.maps.stringRef
import app.mapsvoice.patches.maps.written
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.xml.XmlElement
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

// Google Maps Automotive on a head unit without Google Play services, using Morphe MicroG 8.0 or newer (MicroG-RE until 7) instead.
//
// - The app is renamed to app.morphe.android.apps.maps (the way Morphe renames YouTube Music), with every name that
//   Android keeps per app: its processes, its own permissions and all its content provider names, so it installs
//   next to stock Maps. Maps' code names its ":horizon" process and three of its providers, which are renamed too.
// - Every name of Play services that Maps uses (package, permissions, intent actions, providers, the "com.google"
//   account type) gets Morphe MicroG's ("app.morphe" for "com.google"; MicroG 7 and older had "app.revanced"). The location
//   service is the exception: which name MicroG has for it is asked while Maps runs (MapsSupport).
// - Play services availability checks pass; the manifest tells MicroG the original app and signature.
// - Maps' calls for the car service go to MapsCar in the extension, which does without where Android has none.
// - On Android Automotive nobody uses the first user, so Maps switches itself off and quits when it is started there. In a
//   BYD that is the only user, and DiLink 5 calls itself automotive: Maps now goes around that part.
// - Opening Maps says so when MicroG is missing or turned off.

private const val MICROG = "app.morphe.android.gms"
private const val VENDOR = "app.morphe"

/** Where a patched app says which MicroG it was made for, in the words of MicroG 7. MicroG 8.0 asks to keep 7 while an app needs it. */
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
private const val MAPS_CAR = "Lapp/mapsvoice/extension/maps/MapsCar;"

private val logger = Logger.getLogger("app.mapsvoice.patches.maps.microg.MapsMicroGPatch")

/** A tag that makes a permission, or a group of them; with "uses-" before it, one that asks for it. */
private fun makesPermission(tag: String) = tag.startsWith("permission")
private fun namesPermission(tag: String) = makesPermission(tag.removePrefix("uses-"))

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
        val locations = askForLocationService()
        val cars = goThroughMapsCar()
        val exit = stayOpenForFirstUser()
        hookMicroGCheck(manifest.mainActivity)
        logger.info(
            "MicroG support: $targetPackage, ${manifest.renamed} manifest names; $strings code strings; " +
                "$checks availability checks; $locations location actions; $cars Car.createCar calls; " +
                "quitting for the first user ${if (exit) "left out" else "not found"}",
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
                "patches of others that bring MicroG support too",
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
    // Google's Maps apps of one signature can run under a common user ID. This one is on its own: a user ID is for life, only
    // uninstalling ends it.
    root.attributeNames.filter { it.startsWith("android:sharedUser") }.forEach(root::removeAttribute)

    val ownPermissions = all.filter { makesPermission(it.tag) }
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

                (attribute == "android:name" && namesPermission(element.tag)) || attribute.endsWith("ermission") ||
                    attribute == "android:permissionGroup" -> {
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
    queries.named("package", MICROG)
    queries.named("package", OLD_MICROG)
    // Who the app really is, so MicroG signs in and answers as Google Maps.
    val application = xml.elements("application").single()
    mapOf(
        "$MICROG.SPOOFED_PACKAGE_NAME" to MAPS_PACKAGE,
        "$MICROG.SPOOFED_PACKAGE_SIGNATURE" to MAPS_SIGNATURE_SHA1,
        MICROG_NAME_METADATA to MICROG,
        "$MICROG.MICROG_PACKAGE_NAME" to MICROG,
    ).forEach { (name, value) -> application.named("meta-data", name).setAttribute("android:value", value) }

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
    generateSequence(classDefByOrNull(type)) { c -> c.superclass?.takeIf(::isPartOfMaps)?.let { classDefByOrNull(it) } }
        .firstNotNullOfOrNull { c ->
            c.methods.firstOrNull {
                it.name == name && it.returnType == returnType && it.implementation != null &&
                    it.parameterTypes.map(CharSequence::toString) == parameters
            }?.let { c to it }
        }

// ---- Location ----

/** Wherever Maps' code names the location service, the name goes through MapsSupport.locationService. */
private fun askForLocationService(): Int {
    var places = 0
    for ((owner, method) in mapsMethodsWhere { it.stringRef() == LOCATION_ACTION }) {
        val open = mutable(owner, method)
        for ((index, instruction) in CodeMap(owner, method).code.withIndex().reversed()) {
            if (instruction.stringRef() != LOCATION_ACTION) continue
            val v = instruction.written
            open.addInstructions(
                index + 1,
                """
                    invoke-static/range { v$v .. v$v }, $MAPS_SUPPORT->locationService(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$v
                """,
            )
            places++
        }
    }
    if (places == 0) throw PatchException("Maps names no location service")
    return places
}

// ---- Car service ----

/** Every static call of the car library's Car.createCar, to the method of the same form in MapsCar. */
private fun goThroughMapsCar(): Int {
    fun MethodReference.isCreateCar() = definingClass == CAR_CLASS && name == "createCar"
    val ours = classDefBy(MAPS_CAR).methods.associateBy { method -> method.parameterTypes.map(CharSequence::toString) }
    var calls = 0
    for ((owner, method) in mapsMethodsWhere { it.methodRef()?.isCreateCar() == true }) {
        val open = mutable(owner, method)
        CodeMap(owner, method).code.forEachIndexed { index, call ->
            val wanted = call.methodRef()?.takeIf { it.isCreateCar() } ?: return@forEachIndexed
            val replacement = ours[wanted.parameterTypes.map(CharSequence::toString)]
                ?: throw PatchException("MapsCar has no ${wanted.key()}")
            open.replaceInstruction(index, callInstead(call, replacement))
            calls++
        }
    }
    return calls
}

// ---- First user ----

/**
 * The start of Maps' Application checks, among others, for the first user, and then ends in System.exit. The last
 * decision before that part (its first own words are SYSTEM_USER_MESSAGE) is made for good: around it.
 */
private fun stayOpenForFirstUser(): Boolean {
    val (owner, method) = mapsMethodsWhere { it.stringRef() == SYSTEM_USER_MESSAGE }.singleOrNull() ?: return false
    val map = CodeMap(owner, method)
    val quits = map.code.indices.filter { at -> map.code[at].methodRef()?.let { it.definingClass + it.name } == "Ljava/lang/System;exit" }
    val words = map.code.indexOfFirst { it.stringRef() == SYSTEM_USER_MESSAGE }
    val decision = map.decisions(words).firstOrNull { at -> quits.isNotEmpty() && quits.all { at in map.decisions(it) } } ?: return false
    val around = map.wayAround(decision, words)
    mutable(owner, method).apply {
        addInstructionsWithLabels(decision, "goto/32 :around", ExternalLabel("around", getInstruction(around)))
    }
    logger.info("First user: ${owner.type}->${method.name} goes from $decision to $around")
    return true
}

// ---- MicroG check ----

private fun hookMicroGCheck(mainActivity: String) {
    val (classDef, onCreate) = resolveMethod(mainActivity, "onCreate", listOf("Landroid/os/Bundle;"), "V")
        ?: throw PatchException("onCreate of $mainActivity not found")
    mutable(classDef, onCreate).addInstruction(0, "invoke-static {p0}, $MAPS_SUPPORT->checkMicroG(Landroid/app/Activity;)V")
}

