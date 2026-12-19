package app.trackerneutralizer.patches.all

/**
 * A tracker code signature (Exodus Privacy): a package or class-name prefix, or, when it
 * starts with ".", a part that may appear anywhere in a class name.
 *
 * Matches stop at name boundaries: "com.inmobi" matches com.inmobi.ads.X but not
 * com.inmobile.X (a different SDK), "com.tune" does not match com.tunein.X.
 */
internal class Signature(val tracker: String, val pattern: String, val remove: Boolean) {
    private val anywhere = pattern.startsWith(".")

    fun matches(className: String): Boolean {
        val name = if (anywhere) ".$className" else className
        var from = 0
        while (true) {
            val at = name.indexOf(pattern, from)
            if (at < 0 || (!anywhere && at > 0)) return false
            val end = at + pattern.length
            if (pattern.endsWith('.') || end == name.length || name[end] == '.' || name[end] == '$') return true
            from = at + 1
        }
    }
}

internal object Signatures {
    private const val RESOURCE = "/trackers/signatures.tsv"

    /** All signatures, in file order (name, signature, remove). */
    val all: List<Signature> by lazy {
        val stream = Signatures::class.java.getResourceAsStream(RESOURCE)
            ?: error("$RESOURCE missing from the patches file")
        stream.bufferedReader().useLines { lines ->
            lines.filter { it.isNotBlank() && !it.startsWith("#") }
                .map { line ->
                    val (name, pattern, remove) = line.split('\t')
                    Signature(name, pattern, remove == "yes")
                }
                .toList()
        }
    }

    /** The first signature matching a dotted class name, or null. */
    fun match(className: String): Signature? = all.firstOrNull { it.matches(className) }
}

/** `Lcom/example/Foo;` -> `com.example.Foo`. */
internal fun String.dottedClassName() = substring(1, length - 1).replace('/', '.')

/** `com.example.Foo` -> `Lcom/example/Foo;`. */
internal fun String.classType() = "L" + replace('.', '/') + ";"
