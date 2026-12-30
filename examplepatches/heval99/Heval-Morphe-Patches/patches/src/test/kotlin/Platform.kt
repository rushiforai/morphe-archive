import java.io.File
import java.net.URLClassLoader

/**
 * The Android and Java classes, from the newest installed SDK's android.jar (stubs of the public API, never run). java.* comes
 * from the JDK itself, so a member Android lacks there is not noticed; ext_api_check.py looks at that for the extensions.
 */
internal object Platform {
    /** Hidden Android classes our hooks use on purpose; the public stubs do not have them. */
    val HIDDEN = setOf("Landroid/app/ActivityThread;")

    private val stubs by lazy {
        val roots = listOfNotNull(System.getenv("ANDROID_HOME"), System.getenv("ANDROID_SDK_ROOT")) +
            File(repoRoot(), "local.properties").takeIf { it.isFile }?.readLines().orEmpty()
                .filter { it.startsWith("sdk.dir=") }.map { it.substringAfter('=').replace("\\:", ":").replace("\\\\", "\\") }
        val jar = roots.flatMap { File(it, "platforms").listFiles().orEmpty().toList() }
            .filter { File(it, "android.jar").isFile }.maxByOrNull { it.name.removePrefix("android-").toDoubleOrNull() ?: 0.0 }
            ?: error("no Android SDK platform found (ANDROID_HOME or sdk.dir in local.properties): the app's calls to Android cannot be checked")
        URLClassLoader(arrayOf(File(jar, "android.jar").toURI().toURL()), ClassLoader.getPlatformClassLoader())
    }
    private val members = java.util.concurrent.ConcurrentHashMap<Triple<Class<*>, String, String>, java.util.Optional<Boolean>>()
    private val known = java.util.concurrent.ConcurrentHashMap<String, java.util.Optional<Class<*>>>()

    /** java.* classes of Android that this JDK does not have and refuses to load from elsewhere (java.security.acl, Pack200): there, members not known. */
    private val unreadable = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

    /** Whether Android has a class of that name. */
    fun has(type: String): Boolean = type in HIDDEN || find(type) != null || type in unreadable

    /** The class of [type] (`Landroid/view/View;`), or null when Android has none of that name or it cannot be read ([has]). */
    fun find(type: String): Class<*>? = known.getOrPut(type) {
        java.util.Optional.ofNullable(
            if (!type.startsWith("L")) null
            else try { Class.forName(type.substring(1, type.length - 1).replace('/', '.'), false, stubs) } catch (_: ClassNotFoundException) { null }
            catch (_: SecurityException) { unreadable += type; null },
        )
    }.orElse(null)

    /** Static or not, for the method [name] with [descriptor] (`(I)V`) that [type] has or inherits; null when it has none. */
    fun method(type: Class<*>, name: String, descriptor: String): Boolean? = members.getOrPut(Triple(type, name, descriptor)) { java.util.Optional.ofNullable(findMethod(type, name, descriptor)) }.orElse(null)

    private fun findMethod(type: Class<*>, name: String, descriptor: String): Boolean? = lineage(type).firstNotNullOfOrNull { c ->
        val found = if (name == "<init>") c.declaredConstructors.takeIf { c == type }?.firstOrNull { it.parameterTypes.joinToString("", "(", ")V") { p -> p.descriptorString() } == descriptor }
        else c.declaredMethods.firstOrNull { it.name == name && it.parameterTypes.joinToString("", "(", ")") { p -> p.descriptorString() } + it.returnType.descriptorString() == descriptor }
        found?.let { java.lang.reflect.Modifier.isStatic(it.modifiers) }
    }

    fun field(type: Class<*>, name: String, descriptor: String): Boolean? = lineage(type).firstNotNullOfOrNull { c ->
        c.declaredFields.firstOrNull { it.name == name && it.type.descriptorString() == descriptor }?.let { java.lang.reflect.Modifier.isStatic(it.modifiers) }
    }

    /** The class, its parents and all their interfaces; an interface also answers for Object's methods. */
    private fun lineage(type: Class<*>): Sequence<Class<*>> {
        val seen = LinkedHashSet<Class<*>>()
        fun add(c: Class<*>?) { if (c != null && seen.add(c)) { add(c.superclass); c.interfaces.forEach(::add) } }
        add(type)
        add(Any::class.java)
        return seen.asSequence()
    }
}
