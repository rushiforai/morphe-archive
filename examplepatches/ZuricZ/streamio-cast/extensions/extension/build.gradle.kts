import java.util.zip.ZipFile
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.Annotation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.value.ArrayEncodedValue
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotation
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotationElement
import com.android.tools.smali.dexlib2.immutable.value.ImmutableArrayEncodedValue
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.rewriter.DexRewriter
import com.android.tools.smali.dexlib2.rewriter.Rewriter
import com.android.tools.smali.dexlib2.rewriter.RewriterModule
import com.android.tools.smali.dexlib2.rewriter.Rewriters
import com.android.tools.smali.dexlib2.writer.io.FileDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool

buildscript {
    repositories {
        maven("https://jitpack.io")
        mavenCentral()
        google()
    }
    dependencies {
        // The patcher's own dexlib2.
        classpath("com.github.MorpheApp.smali:smali-dexlib2:a68ae1212f")
    }
}

extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.streamiocast.extension"

    // Stremio 2.7.0 needs API 29; the Morphe plugin's default of 23 is below what Cast 23 needs (24).
    defaultConfig {
        minSdk = 29
    }
}

dependencies {
    // Bundled into the extension dex. Their Android resources are not merged by Morphe:
    // the castResourcesPatch adds the value resources and LibraryResources remaps the ids at runtime.
    implementation("com.google.android.gms:play-services-cast-framework:23.0.0")
    implementation("androidx.mediarouter:mediarouter:1.9.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}

/*
 * Morphe drops an extension class when the app has a class of the same name, and the app's copy is
 * shrunk and often renamed inside by R8. So the bundled libraries' classes get their own names:
 * `androidx/core/graphics/drawable/IconCompat` becomes `IconCompat$$sc` in the same package (package
 * private access keeps working). Strings are not changed, so Binder descriptors and resource names
 * stay as they are; generic signatures are rewritten.
 *
 * Kept as they are, because something finds them by name or they cannot collide:
 * - the extension's own classes, the Cast classes (the app has none) and R classes (LibraryResources
 *   reads the resource type from the name);
 * - platform classes (android.*, java.*, ...) that a library ships a copy of: the real one wins;
 * - classes named in the libraries' manifests (activities, services, receivers, providers, and class
 *   names in meta-data such as datatransport backends);
 * - classes named by a string in a method that looks classes up (Class.forName, ClassLoader.loadClass,
 *   ComponentName, Intent.setClassName);
 * - classes with native methods, and android.support Parcelables (MediaSessionCompat.Token and others
 *   cross processes in Bundles by class name);
 * - and, for all of these, their supertypes and the types in their members' signatures, so a kept
 *   class never refers to a renamed one in its API.
 * build/morphe/relocation.txt lists what was kept and why.
 */
val relocationSuffix = "\$\$sc"

// Resolved when the task runs: the configuration is created with the variants, after this script.
val libraryManifests: FileCollection = files({
    configurations.getByName("releaseRuntimeClasspath").incoming.artifactView {
        attributes { attribute(Attribute.of("artifactType", String::class.java), "android-manifest") }
    }.files
})

// Java resources of the dependencies, for their META-INF/services files.
val libraryJavaResources: FileCollection = files({
    configurations.getByName("releaseRuntimeClasspath").incoming.artifactView {
        attributes { attribute(Attribute.of("artifactType", String::class.java), "android-java-res") }
    }.files
})

/**
 * META-INF/services entries of the dependencies: service interface name to implementation names.
 * Morphe merges only dex code, so the patch adds these files to the APK (see CastResourcesPatch).
 */
fun serviceFiles(): Map<String, List<String>> {
    val services = LinkedHashMap<String, MutableList<String>>()
    fun read(name: String, text: String) {
        val service = name.substringAfter("META-INF/services/")
        text.lines().map { it.substringBefore('#').trim() }.filter { it.isNotEmpty() }
            .forEach { services.getOrPut(service) { ArrayList() }.add(it) }
    }
    for (file in libraryJavaResources.files) {
        if (file.isDirectory) {
            file.resolve("META-INF/services").listFiles()?.filter { it.isFile }?.forEach { read("META-INF/services/" + it.name, it.readText()) }
        } else if (file.name.endsWith(".jar")) {
            ZipFile(file).use { zip ->
                zip.entries().asSequence().filter { !it.isDirectory && it.name.startsWith("META-INF/services/") }
                    .forEach { read(it.name, zip.getInputStream(it).reader().readText()) }
            }
        }
    }
    return services
}

/** Class names in library manifests, as dex types. */
fun manifestClassNames(): Set<String> {
    val names = HashSet<String>()
    val className = Regex("""^\.?[A-Za-z_][\w$]*(\.[A-Za-z_][\w$]*)*$""")
    val token = Regex("""[A-Za-z_][\w$]*(\.[A-Za-z_][\w$]*)+""")
    for (file in libraryManifests.files) {
        val document = javax.xml.parsers.DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
            .newDocumentBuilder().parse(file)
        val packageName = document.documentElement.getAttribute("package")
        val all = document.getElementsByTagName("*")
        for (i in 0 until all.length) {
            val attributes = all.item(i).attributes ?: continue
            for (j in 0 until attributes.length) {
                val value = attributes.item(j).nodeValue ?: continue
                if (value.startsWith(".") && className.matches(value)) names += packageName + value
                token.findAll(value).forEach { names += it.value }
            }
        }
    }
    return names.mapTo(HashSet()) { "L" + it.replace('.', '/') + ";" }
}

val lookupMethods = setOf(
    "Ljava/lang/Class;->forName",
    "Ljava/lang/ClassLoader;->loadClass",
    "Landroid/content/ComponentName;-><init>",
    "Landroid/content/ComponentName;->createRelative",
    "Landroid/content/Intent;->setClassName",
)

/** Class names in strings of methods that look classes up by name, as dex types. */
fun lookedUpClassNames(dex: DexBackedDexFile): Set<String> {
    val names = HashSet<String>()
    val token = Regex("""^[A-Za-z_][\w$]*(\.[A-Za-z_][\w$]*)+$""")
    for (classDef in dex.classes) {
        for (method in classDef.methods) {
            val instructions = method.implementation?.instructions?.toList() ?: continue
            val looksUp = instructions.any { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference != null && "${reference.definingClass}->${reference.name}" in lookupMethods
            }
            if (!looksUp) continue
            for (instruction in instructions) {
                val string = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
                if (token.matches(string)) names += "L" + string.replace('.', '/') + ";"
            }
        }
    }
    return names
}

fun baseType(type: String) = type.trimStart('[')

fun relocateExtension(file: File) {
    val dex = file.inputStream().buffered().use { DexBackedDexFile.fromInputStream(Opcodes.forApi(29), it) }
    if (dex.classes.any { it.type.endsWith("$relocationSuffix;") }) {
        logger.lifecycle("${file.name} is already relocated")
        return
    }
    val classes = dex.classes.associateBy { it.type }

    val reasons = LinkedHashMap<String, String>()
    fun keep(type: String, reason: String) {
        if (type in classes && type !in reasons) reasons[type] = reason
    }
    val cannotCollide = Regex("""^L(app/streamiocast/|com/google/android/gms/cast/|com/google/android/gms/internal/cast)""")
    // Platform packages: at runtime the boot class path wins over a copy in the dex, so a renamed
    // copy would replace the real class for extension code.
    val platform = Regex("""^L(android/(?!support/)|java/|javax/(?!inject/)|dalvik/|org/json/|org/xml/|org/w3c/|org/apache/http/)""")
    val rClass = Regex("""/R(\$[a-zA-Z]+)?;$""")
    for (classDef in dex.classes) {
        val type = classDef.type
        when {
            cannotCollide.containsMatchIn(type) -> keep(type, "own or Cast class")
            platform.containsMatchIn(type) -> keep(type, "platform class")
            rClass.containsMatchIn(type) -> keep(type, "R class")
        }
    }
    val cannotCollideCount = reasons.size

    fun isParcelable(type: String, seen: MutableSet<String> = HashSet()): Boolean {
        if (type == "Landroid/os/Parcelable;") return true
        if (!seen.add(type)) return false
        val classDef = classes[type] ?: return false
        return (listOfNotNull(classDef.superclass) + classDef.interfaces).any { isParcelable(it, seen) }
    }

    // Roots of the closure: classes found by name.
    val roots = ArrayDeque<String>()
    fun root(type: String, reason: String) {
        if (type in classes && type !in reasons) {
            reasons[type] = reason
            roots += type
        }
    }
    manifestClassNames().forEach { root(it, "named in a library manifest") }
    lookedUpClassNames(dex).forEach { root(it, "looked up by name") }
    for (classDef in dex.classes) {
        if (classDef.type.startsWith("Landroid/support/") && isParcelable(classDef.type)) {
            root(classDef.type, "android.support Parcelable")
        }
        if (classDef.methods.any { AccessFlags.NATIVE.isSet(it.accessFlags) }) root(classDef.type, "native methods")
    }

    // A kept class can collide with the app's copy, so its API must use kept names only.
    while (roots.isNotEmpty()) {
        val classDef = classes.getValue(roots.removeFirst())
        val referenced = ArrayList<String>()
        classDef.superclass?.let(referenced::add)
        referenced += classDef.interfaces
        classDef.fields.forEach { referenced += baseType(it.type) }
        classDef.methods.forEach { method ->
            referenced += baseType(method.returnType)
            method.parameterTypes.forEach { referenced += baseType(it.toString()) }
        }
        referenced.forEach { root(it, "used by the API of kept ${classDef.type}") }
    }

    val relocated = dex.classes.map { it.type }.filter { it !in reasons }.toHashSet()
    fun relocate(type: String): String {
        val dims = type.indexOfFirst { it != '[' }
        if (dims < 0) return type
        val base = type.substring(dims)
        return if (base in relocated) type.substring(0, dims) + base.removeSuffix(";") + relocationSuffix + ";" else type
    }
    val signatureType = Regex("""L([\w/$]+)([;<])""")
    fun relocateSignature(fragment: String) = signatureType.replace(fragment) { match ->
        val type = "L" + match.groupValues[1] + ";"
        if (type in relocated) "L" + match.groupValues[1] + relocationSuffix + match.groupValues[2] else match.value
    }

    val rewriter = DexRewriter(object : RewriterModule() {
        override fun getTypeRewriter(rewriters: Rewriters): Rewriter<String> = Rewriter { relocate(it) }

        override fun getAnnotationRewriter(rewriters: Rewriters): Rewriter<Annotation> {
            val default = super.getAnnotationRewriter(rewriters)
            return Rewriter { annotation ->
                val rewritten = default.rewrite(annotation)
                if (rewritten.type != "Ldalvik/annotation/Signature;") return@Rewriter rewritten
                ImmutableAnnotation(
                    rewritten.visibility, rewritten.type,
                    rewritten.elements.map { element ->
                        val value = element.value
                        if (element.name == "value" && value is ArrayEncodedValue) {
                            ImmutableAnnotationElement(element.name, ImmutableArrayEncodedValue(value.value.map {
                                if (it is StringEncodedValue) ImmutableStringEncodedValue(relocateSignature(it.value)) else it
                            }))
                        } else {
                            element
                        }
                    },
                )
            }
        }
    })
    val rewritten = rewriter.dexFileRewriter.rewrite(dex)
    val pool = DexPool(dex.opcodes)
    rewritten.classes.forEach(pool::internClass)
    val output = File(file.parentFile, file.name + ".tmp")
    try {
        pool.writeTo(FileDataStore(output))
    } catch (e: Exception) {
        // A dex file holds at most 65536 method and field references; Morphe needs one file.
        throw GradleException("Could not write the relocated ${file.name} (over 64K references?)", e)
    }
    if (!file.delete() || !output.renameTo(file)) error("Could not replace $file")

    // Service files with the new names, for the patch. Only services and implementations in the dex.
    fun dotted(type: String) = type.substring(1, type.length - 1).replace('/', '.')
    fun typeOf(name: String) = "L" + name.replace('.', '/') + ";"
    val services = serviceFiles().mapNotNull { (service, implementations) ->
        if (typeOf(service) !in classes) return@mapNotNull null
        val present = implementations.filter { typeOf(it) in classes }.map { dotted(relocate(typeOf(it))) }
        if (present.isEmpty()) null else dotted(relocate(typeOf(service))) + "=" + present.joinToString(",")
    }
    File(file.parentFile, file.name.removeSuffix(".mpe") + ".services").writeText(services.joinToString("\n"))

    val report = File(file.parentFile.parentFile, "relocation.txt")
    report.writeText(
        "Relocated: ${relocated.size} of ${dex.classes.size} classes\n\nKept, and why:\n" +
            reasons.entries.sortedBy { it.key }.joinToString("\n") { "${it.key}  ${it.value}" } + "\n",
    )
    logger.lifecycle(
        "${file.name}: gave ${relocated.size} of ${dex.classes.size} classes their own names; kept " +
            "$cannotCollideCount own/Cast/R classes and ${reasons.size - cannotCollideCount} found by name. See $report",
    )
}

tasks.named("syncExtension") {
    inputs.files(libraryManifests, libraryJavaResources)
    doLast {
        outputs.files.asFileTree.matching { include("**/*.mpe") }.forEach(::relocateExtension)
    }
}
