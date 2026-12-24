package app.czyeru.patches.tasks.misc.branding

import app.czyeru.patches.shared.Constants.COMPATIBILITY_TASKS
import app.czyeru.util.findMutableMethodOf
import app.czyeru.util.readOnly
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val PATCH = "Run beside the store app"
private const val STOCK = "org.tasks"
private const val DEFAULT_PACKAGE = "org.tasks.czyeru"

/** Each content provider authority Tasks names in its code, as the part after [STOCK]. */
private val AUTHORITY_SUFFIXES = setOf("", ".file_provider", ".tasksprovider", ".api", ".widgeticons", ".opentasks")

/** The permissions TasksApiProvider checks its callers for, named in its code. */
private val PERMISSION_SUFFIXES = setOf(".permission.READ_TASKS", ".permission.WRITE_TASKS")

/** Links to the store listings of Tasks itself: they keep naming the real package. */
private const val WORKS_WITH_CATALOG = "Lorg/tasks/compose/settings/WorksWithCatalogKt;"

/** Manifest attributes that hold a permission name. */
private val PERMISSION_ATTRIBUTES = listOf(
    "android:permission", "android:readPermission", "android:writePermission", "android:permissionGroup",
)

/** Elements whose android:name is a permission, not a class. */
private val PERMISSION_ELEMENTS = setOf("permission", "permission-tree", "permission-group", "uses-permission")

private val JAVA_PACKAGE = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")

/**
 * What [value] becomes in the renamed copy, or null when it isn't Tasks' package or one of its
 * authorities or permissions: "org.tasks.api", "org.tasks.permission.READ_TASKS",
 * "content://org.tasks.api/v0/tasks" and "package:org.tasks" are renamed, "org.tasks.REFRESH"
 * (an action) and "org.tasks/15.14.1 ..." (the user agent) are not.
 */
internal fun renamedString(value: String, packageName: String): String? {
    val scheme = listOf("content://", "package:").firstOrNull { value.startsWith(it) } ?: ""
    val rest = value.removePrefix(scheme)
    if (!rest.startsWith(STOCK)) return null
    val tail = rest.removePrefix(STOCK)
    val authority = tail.substringBefore('/')
    val renamed = when (scheme) {
        "content://" -> authority in AUTHORITY_SUFFIXES
        "package:" -> tail.isEmpty()
        else -> tail in PERMISSION_SUFFIXES || (tail == authority && authority in AUTHORITY_SUFFIXES)
    }
    return if (renamed) scheme + packageName + tail else null
}

/** [name] with Tasks' package prefix swapped, or null when it doesn't start with it. */
private fun renamedName(name: String, packageName: String): String? =
    if (name == STOCK || name.startsWith("$STOCK.")) packageName + name.removePrefix(STOCK) else null

private fun checkedPackageName(raw: String?): String {
    val name = raw?.trim().orEmpty()
    if (!JAVA_PACKAGE.matches(name)) {
        throw PatchException("$PATCH: \"$name\" is not a package name like $DEFAULT_PACKAGE.")
    }
    if (name == STOCK) throw PatchException("$PATCH: the package name must differ from $STOCK.")
    if (name.length > 200) throw PatchException("$PATCH: the package name is too long.")
    return name
}

@Suppress("unused")
val runBesideStoreAppPatch = bytecodePatch(
    name = PATCH,
    description = "Renames the app's package so this copy installs beside the regular Tasks.org " +
        "and keeps its own data. Google Tasks and Google Drive sign-in don't work in the copy; " +
        "CalDAV, EteSync and the other accounts are not tied to the package.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TASKS)

    val packageNameOption by stringOption(
        key = "packageName",
        default = DEFAULT_PACKAGE,
        title = "Package name",
        description = "The copy's package name, like $DEFAULT_PACKAGE. Letters, digits and _ in " +
            "at least two dot-separated parts.",
        required = true,
    )

    dependsOn(
        resourcePatch {
            execute {
                val packageName = checkedPackageName(packageNameOption)

                document("AndroidManifest.xml").use { document ->
                    val manifest = document.documentElement
                    if (manifest.getAttribute("package") != STOCK) {
                        throw PatchException("$PATCH: the manifest's package isn't $STOCK.")
                    }
                    // Component names are already absolute in the decoded manifest, so they keep
                    // pointing at the original classes when the package changes.
                    manifest.setAttribute("package", packageName)

                    val all = document.getElementsByTagName("*").elements()
                    for (element in all) {
                        val authorities = element.getAttribute("android:authorities")
                        if (authorities.isNotEmpty()) {
                            element.setAttribute(
                                "android:authorities",
                                authorities.split(';').joinToString(";") { renamedName(it, packageName) ?: it },
                            )
                        }
                        for (attribute in PERMISSION_ATTRIBUTES) {
                            renamedName(element.getAttribute(attribute), packageName)
                                ?.let { element.setAttribute(attribute, it) }
                        }
                        if (element.tagName in PERMISSION_ELEMENTS) {
                            renamedName(element.getAttribute("android:name"), packageName)
                                ?.let { element.setAttribute("android:name", it) }
                        }
                        // UriHandler opens content://org.tasks/... links to tasks.
                        if (element.tagName == "data" && element.getAttribute("android:scheme") == "content") {
                            renamedName(element.getAttribute("android:host"), packageName)
                                ?.let { element.setAttribute("android:host", it) }
                        }
                    }
                }

                document("res/xml/shortcuts.xml").use { document ->
                    document.getElementsByTagName("intent").elements()
                        .filter { it.getAttribute("android:targetPackage") == STOCK }
                        .forEach { it.setAttribute("android:targetPackage", packageName) }
                }

                document("res/values/strings.xml").use { document ->
                    val authority = document.getElementsByTagName("string").elements()
                        .firstOrNull { it.getAttribute("name") == "opentasks_authority" }
                        ?: throw PatchException("$PATCH: the opentasks_authority string is missing.")
                    authority.textContent = "$packageName.opentasks"
                }
            }
        },
    )

    execute {
        val packageName = checkedPackageName(packageNameOption)
        val renamed = mutableSetOf<String>()

        classDefForEach { classDef ->
            if (classDef.type == WORKS_WITH_CATALOG) return@classDefForEach
            classDef.methods.forEach { method ->
                val instructions = method.readOnly().implementation?.instructions?.toList() ?: return@forEach
                val hits = instructions.withIndex().mapNotNull { (index, instruction) ->
                    if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) {
                        return@mapNotNull null
                    }
                    val string = ((instruction as ReferenceInstruction).reference as StringReference).string
                    renamedString(string, packageName)?.let { Triple(index, instruction as OneRegisterInstruction, string to it) }
                }
                if (hits.isEmpty()) return@forEach
                val mutable = mutableClassDefBy(classDef).findMutableMethodOf(method)
                hits.forEach { (index, instruction, strings) ->
                    mutable.replaceInstruction(index, "const-string v${instruction.registerA}, \"${strings.second}\"")
                    renamed += strings.first
                }
            }
        }

        // The file provider, the widget's RemoteViews package, the content providers' own URIs
        // and the API's permissions; missing any of them means a later build changed where these
        // live.
        val required = listOf(
            "org.tasks", "org.tasks.file_provider", "org.tasks.tasksprovider", "org.tasks.api",
            "content://org.tasks", "content://org.tasks.widgeticons/icon/",
            "org.tasks.permission.READ_TASKS", "org.tasks.permission.WRITE_TASKS",
        )
        val missing = required - renamed
        if (missing.isNotEmpty()) throw PatchException("$PATCH: no code found that uses $missing.")
    }
}
