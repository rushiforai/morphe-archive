// Based on SysAdminDoc/HushMessenger (GPL-3.0), patches/src/main/kotlin/app/hushmessenger/patches/controls/MessengerControlsPatch.kt:
// a settings host patch whose resource part adds a non-exported init provider and settings activity, with
// controls registered by their own patches only after every edit applied; modified 2026-10-14: rewritten for
// morphe-patcher 1.8.0, registry written into the extension at finalize instead of <meta-data>, no launcher
// alias or shortcuts, generic (not Messenger-specific).

package app.template.patches.shared.hevalcontrols

import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.jar.Manifest
import java.util.logging.Logger

/** The engine; hooks call `isEnabled(Ljava/lang/String;)Z` on it (see [addHevalGate]). */
const val HEVAL_SETTINGS_CLASS = "Lapp/template/extension/hevalcontrols/HevalSettings;"

/** The settings screen; in-app entry hooks call `open(Landroid/content/Context;)V` on it. */
const val HEVAL_CONTROLS_ACTIVITY_CLASS = "Lapp/template/extension/hevalcontrols/ui/HevalControlsActivity;"

internal const val HEVAL_REGISTRY_CLASS = "Lapp/template/extension/hevalcontrols/Registry;"
internal const val HEVAL_MOUNT_HOST_CLASS = "Lapp/template/extension/hevalcontrols/ui/MountHost;"
internal const val HEVAL_INIT_PROVIDER = "app.template.extension.hevalcontrols.InitProvider"
internal const val HEVAL_ACTIVITY = "app.template.extension.hevalcontrols.ui.HevalControlsActivity"
internal const val HEVAL_EXTENSION = "extensions/hevalcontrols.mpe"

/** Higher than Firebase's 100 and androidx-startup's default 0, so it is created first. */
internal const val HEVAL_INIT_ORDER = "1000"

private val logger = Logger.getLogger("HevalControls")

/**
 * The Heval Controls host of one app: the named "Patch settings" patch plus the registry its
 * feature patches fill. Create one per app with [hevalControlsPatch] and expose [patch] as a
 * top-level `val` so Manager lists it.
 */
class HevalControlsHost internal constructor(internal val compatibility: Compatibility) {
    private val features = mutableListOf<HevalFeature>()

    /** The "Patch settings" patch. Feature patches `dependsOn` it. */
    lateinit var patch: BytecodePatch
        internal set

    /**
     * Adds a feature to the registry. Call it from a feature patch's `execute`, after every edit
     * of that feature succeeded, so the screen lists only what was really patched.
     */
    fun register(feature: HevalFeature) {
        if (features.any { it.id == feature.id }) {
            throw PatchException("Patch settings feature ${feature.id} is registered twice")
        }
        features += feature
    }

    internal fun clear() = features.clear()

    internal fun registered(): List<HevalFeature> = features.toList()
}

/**
 * Builds the Heval Controls host for one app. Its patch:
 * 1. adds `InitProvider` (non-exported, no data, `initOrder` 1000) and `HevalControlsActivity`
 *    (non-exported) to the manifest;
 * 2. merges `extensions/hevalcontrols.mpe`;
 * 3. in `finalize`, which runs after every feature patch's `execute`, writes the registered
 *    features, the bundle version and the patched app version into the extension's `Registry`
 *    getters.
 *
 * Available on every installer, Root Mount included: the feature patches depend on it, so making
 * it unavailable would take them all away. A mount install keeps the stock manifest, so the
 * provider and the activity are not registered there, but the dex is the patched one: hooks
 * initialise the engine lazily through `AppContext.currentApplication()` (registered defaults until
 * the Application exists, then the saved choices), the crash guard (armed only by the provider)
 * stays off, and in-app entry points must check that the activity is registered before showing
 * themselves (see extensions/truecaller `HevalControlsEntry`).
 *
 * @param compatibility The app this host (and its feature patches) applies to.
 * @param default Whether "Patch settings" is selected by default.
 * @param dependencies Unnamed per-app patches that are part of the host, typically the in-app entry
 *        point that calls `HevalControlsActivity.open(Context)`. They run before the host.
 */
fun hevalControlsPatch(
    compatibility: Compatibility,
    default: Boolean = true,
    dependencies: Set<Patch> = emptySet(),
    mountHost: String? = null,
): HevalControlsHost {
    val host = HevalControlsHost(compatibility)
    val mountHostName = mountHost?.trim()?.takeIf { it.isNotEmpty() }
    var factoryName: String? = null
    var hostActivity: String? = null

    val manifestPatch = resourcePatch {
        execute {
            document("AndroidManifest.xml").use { manifest ->
                if (mountHostName != null) {
                    val prepared = manifest.prepareMountHost(mountHostName)
                    factoryName = prepared.first
                    hostActivity = prepared.second
                }
                manifest.addHevalControlsComponents()
            }
        }
    }

    host.patch = bytecodePatch(
        name = "Patch settings",
        description = "Adds a screen to turn supported features on or off.",
        default = default,
    ) {
        compatibleWith(compatibility)

        dependsOn(manifestPatch, *dependencies.toTypedArray())

        extendWith(HEVAL_EXTENSION)

        execute {
            // Top-level hosts outlive one patcher run (Manager, the smoke test JVM): start empty.
            host.clear()
            // Loud failure when the extension was not merged.
            classDefBy(HEVAL_SETTINGS_CLASS)
            classDefBy(HEVAL_REGISTRY_CLASS)
            classDefBy(HEVAL_INIT_PROVIDER.toDescriptor())
            classDefBy(HEVAL_ACTIVITY.toDescriptor())
            if (mountHostName != null) {
                classDefBy(HEVAL_MOUNT_HOST_CLASS)
                addMountHostFactory(
                    factoryName ?: throw PatchException(
                        "Patch settings: the manifest patch did not record an AppComponentFactory",
                    ),
                )
            }
        }

        finalize {
            val features = host.registered()
            host.clear()
            writeRegistry(features)
            if (mountHostName != null) {
                val hostName = hostActivity ?: throw PatchException(
                    "Patch settings: the manifest patch did not record a mount host",
                )
                mutableClassDefBy(HEVAL_MOUNT_HOST_CLASS).methods
                    .single { it.name == "hostActivity" }
                    .returnString(hostName)
            }
        }
    }

    return host
}

/**
 * A named feature patch that depends on this host and registers [feature] once [block] finished
 * without an exception. Validate every hook site before the first edit, so a failure leaves the
 * feature neither half-applied nor listed.
 */
fun HevalControlsHost.featurePatch(
    feature: HevalFeature,
    name: String = feature.name,
    description: String = feature.description,
    default: Boolean = true,
    dependencies: Set<Patch> = emptySet(),
    block: BytecodePatchContext.() -> Unit,
): BytecodePatch {
    val host = this
    return bytecodePatch(name = name, description = description, default = default) {
        compatibleWith(host.compatibility)
        dependsOn(host.patch, *dependencies.toTypedArray())
        execute {
            block()
            host.register(feature)
        }
    }
}

private fun BytecodePatchContext.writeRegistry(features: List<HevalFeature>) {
    val registered = features.map { it.id }.toSet()
    features.forEach { feature ->
        feature.dependencies.filter { it !in registered }.forEach { missing ->
            // Not fatal: the user may have left the dependency's patch out. The screen then shows
            // the feature as unsupported and its hooks stay stock.
            logger.warning("Patch settings feature ${feature.id} depends on $missing, which is not patched")
        }
    }

    // Every row needs a home group, from the feature or from its section title: the screen's own word guess is only a
    // fallback for registries written before groups existed.
    val unfiled = features.filter { HevalGroup.of(it).isEmpty() }
    if (unfiled.isNotEmpty()) {
        throw PatchException(
            "Patch settings: no home group for " + unfiled.joinToString { "${it.id} (section \"${it.category}\")" } +
                "; add the section to HevalGroup.BY_CATEGORY or set the feature's group",
        )
    }

    val metadata = packageMetadata
    mutableClassDefBy(HEVAL_REGISTRY_CLASS).methods.apply {
        single { it.name == "encoded" }.returnString(HevalRegistryCodec.encode(HevalGroup.filed(features)))
        single { it.name == "bundleVersion" }.returnString(bundleVersion())
        single { it.name == "patchedAppVersion" }.returnString("${metadata.versionName} (${metadata.versionCode})")
    }
}

/**
 * Validates the Root Mount host pair: the manifest-declared AppComponentFactory and a stock,
 * non-exported, opaque activity that the factory may substitute for our screen. Returns the
 * resolved factory and host class names.
 */
private fun Document.prepareMountHost(requestedHost: String): Pair<String, String> {
    val manifest = documentElement ?: throw PatchException("AndroidManifest.xml has no root element")
    val packageName = manifest.getAttribute("package").takeIf { it.isNotBlank() }
        ?: throw PatchException("AndroidManifest.xml has no package attribute")
    fun resolve(name: String): String = if (name.startsWith(".")) packageName + name else name

    val application = getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("AndroidManifest.xml has no <application>")
    val factory = application.getAttribute("android:appComponentFactory")
        .takeIf { it.isNotBlank() }
        ?.let(::resolve)
        ?: throw PatchException("Patch settings: the app has no android:appComponentFactory, so Root Mount cannot host the screen")

    val hostName = resolve(requestedHost)
    val activities = getElementsByTagName("activity")
    val activity = (0 until activities.length)
        .map { activities.item(it) as? Element }
        .filterNotNull()
        .firstOrNull { resolve(it.getAttribute("android:name")) == hostName }
        ?: throw PatchException("Patch settings: mount host $hostName is not declared in the manifest")

    if (activity.getAttribute("android:exported") == "true") {
        throw PatchException("Patch settings: mount host $hostName is exported")
    }
    if (activity.getElementsByTagName("intent-filter").length > 0) {
        throw PatchException("Patch settings: mount host $hostName has an intent filter")
    }
    if (activity.getAttribute("android:enabled") == "false") {
        throw PatchException("Patch settings: mount host $hostName is disabled")
    }
    val forbidden = listOf(
        "android:process",
        "android:excludeFromRecents",
        "android:noHistory",
        "android:taskAffinity",
        "android:documentLaunchMode",
        "android:permission",
        "android:configChanges",
        "android:screenOrientation",
    )
    forbidden.firstOrNull { activity.hasAttribute(it) }?.let { attribute ->
        throw PatchException("Patch settings: mount host $hostName sets $attribute")
    }
    val launchMode = activity.getAttribute("android:launchMode")
    if (launchMode.isNotEmpty() && launchMode != "standard") {
        throw PatchException("Patch settings: mount host $hostName uses launchMode $launchMode")
    }
    val theme = activity.getAttribute("android:theme")
    if (theme.isNotEmpty() && Regex("Translucent|Transparent|NoDisplay|Dialog", RegexOption.IGNORE_CASE).containsMatchIn(theme)) {
        throw PatchException("Patch settings: mount host $hostName uses translucent/non-display theme $theme")
    }
    return factory to hostName
}

/**
 * Adds the `instantiateActivity` override to the app's manifest-declared AppComponentFactory.
 * R8 strips the framework method down to the constructor, so this adds a new public method that
 * asks MountHost for the final class name and then calls the AppComponentFactory implementation.
 */
private fun BytecodePatchContext.addMountHostFactory(factoryName: String) {
    val factory = mutableClassDefBy(factoryName.toDescriptor())
    val superclass = factory.superclass
        ?: throw PatchException("Patch settings: $factoryName has no superclass")
    if (superclass != "Landroid/app/AppComponentFactory;") {
        throw PatchException("Patch settings: $factoryName extends $superclass, not AppComponentFactory")
    }
    val parameters = listOf(
        "Ljava/lang/ClassLoader;",
        "Ljava/lang/String;",
        "Landroid/content/Intent;",
    )
    val existing = factory.methods.firstOrNull {
        it.name == "instantiateActivity" && it.parameterTypes.map(CharSequence::toString) == parameters
    }
    if (existing != null) {
        // Newer builds (Samsung Keyboard 5.9.50.48) use androidx.core.app.CoreComponentFactory, which
        // already implements the framework method. Prepend the MountHost class-name mapping and let the
        // original body (super.instantiateActivity plus the AndroidX compatibility check) run.
        if (existing.implementation == null) {
            throw PatchException("Patch settings: $factoryName.instantiateActivity has no code")
        }
        existing.addInstructionsChecked(
            0,
            """
                invoke-static {p2, p3}, Lapp/template/extension/hevalcontrols/ui/MountHost;->className(Ljava/lang/String;Landroid/content/Intent;)Ljava/lang/String;
                move-result-object p2
            """.trimIndent(),
        )
        return
    }

    val method = ImmutableMethod(
        factory.type,
        "instantiateActivity",
        parameters.map { ImmutableMethodParameter(it, null, null) },
        "Landroid/app/Activity;",
        AccessFlags.PUBLIC.value,
        null,
        null,
        MutableMethodImplementation(4),
    ).toMutable().apply {
        addInstructionsChecked(
            0,
            """
                invoke-static {p2, p3}, Lapp/template/extension/hevalcontrols/ui/MountHost;->className(Ljava/lang/String;Landroid/content/Intent;)Ljava/lang/String;
                move-result-object p2
                invoke-super {p0, p1, p2, p3}, $superclass->instantiateActivity(Ljava/lang/ClassLoader;Ljava/lang/String;Landroid/content/Intent;)Landroid/app/Activity;
                move-result-object p2
                return-object p2
            """.trimIndent(),
        )
    }
    factory.methods.add(method)
}

/**
 * `return "<value>"` at index 0 of a static String getter. Not `returnEarly(String)`: that emits
 * smali text without escaping, and the registry holds tabs, line feeds and quotes. Built as an
 * instruction, any text is safe; `const-string/jumbo` is valid whatever the dex's string count.
 */
private fun MutableMethod.returnString(value: String) {
    val implementation = implementation
        ?: throw PatchException("$definingClass->$name has no code")
    if (returnType != "Ljava/lang/String;" || implementation.registerCount < 1) {
        throw PatchException("$definingClass->$name is not a String getter with a register")
    }
    implementation.addInstruction(0, BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, 0, ImmutableStringReference(value)))
    implementation.addInstruction(1, BuilderInstruction11x(Opcode.RETURN_OBJECT, 0))
}

/**
 * The `Version` attribute of the bundle this code was loaded from. The manifest is found next to
 * the bundled .mpe, which works for the JVM (CLI, tests) and for Manager's dex class loader.
 */
private fun bundleVersion(): String = runCatching {
    val loader = HevalControlsHost::class.java.classLoader
    val mpe = loader.getResource(HEVAL_EXTENSION)?.toString() ?: return@runCatching null
    val manifestUrl = java.net.URI(mpe.removeSuffix(HEVAL_EXTENSION) + "META-INF/MANIFEST.MF").toURL()
    manifestUrl.openStream().use { Manifest(it).mainAttributes.getValue("Version") }
}.getOrNull()?.takeIf { it.isNotBlank() } ?: "unknown"

private fun String.toDescriptor() = "L" + replace('.', '/') + ";"

/**
 * Adds the init provider and the settings activity under `<application>`. Both are
 * `exported="false"`: only the app itself can start the screen, and the provider serves no data.
 * The authority uses the manifest's current package, and "GmsCore support"'s package rename
 * rewrites `<oldpackage>.`-prefixed authorities, so either patch order gives a matching authority.
 */
internal fun Document.addHevalControlsComponents() {
    val manifest = documentElement ?: throw PatchException("AndroidManifest.xml has no root element")
    val packageName = manifest.getAttribute("package").takeIf { it.isNotBlank() }
        ?: throw PatchException("AndroidManifest.xml has no package attribute")
    val application = getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("AndroidManifest.xml has no <application>")

    val existing = getElementsByTagName("*")
    for (i in 0 until existing.length) {
        val name = (existing.item(i) as? Element)?.getAttribute("android:name") ?: continue
        if (name.startsWith("app.template.extension.hevalcontrols.")) {
            throw PatchException("This APK already contains Patch settings. Start from the original APK, not the installed patched app, and add this patch source only once in Manager.")
        }
    }

    application.appendChild(
        createElement("provider").apply {
            setAttribute("android:name", HEVAL_INIT_PROVIDER)
            setAttribute("android:authorities", "$packageName.hevalcontrols")
            setAttribute("android:exported", "false")
            setAttribute("android:initOrder", HEVAL_INIT_ORDER)
        },
    )
    application.appendChild(
        createElement("activity").apply {
            setAttribute("android:name", HEVAL_ACTIVITY)
            setAttribute("android:exported", "false")
            setAttribute("android:label", "Patch settings")
        },
    )
}
