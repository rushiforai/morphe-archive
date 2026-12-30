import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.jupiter.api.Assertions.assertTrue

private const val EXTENSION_PACKAGE = "Lapp/template/extension/"

/**
 * What app code uses of our extensions, and our extensions of the app, that ART refuses at run time: a class or
 * member that is not public (the two are never in one package), or a member that does not exist. The build and
 * the patcher accept both; Brave crashed at every start on a package-private class (2026-12-23).
 */
internal fun refusedExtensionUses(classes: List<ClassDef>): List<String> {
    val byType = classes.associateBy { it.type }

    /** Null when the member is usable or lives in a class outside the APK. */
    fun memberProblem(from: String, owner: String, flagsOf: (ClassDef) -> Int?): String? {
        val queue = ArrayDeque(listOf(owner))
        val seen = HashSet<String>()
        var leavesApk = false
        while (queue.isNotEmpty()) {
            val type = queue.removeFirst()
            if (!seen.add(type)) continue
            val classDef = byType[type]
            if (classDef == null) {
                leavesApk = true
                continue
            }
            val flags = flagsOf(classDef)
            if (flags != null) {
                if (AccessFlags.PUBLIC.isSet(flags)) return null
                val inherits = AccessFlags.PROTECTED.isSet(flags) && generateSequence(from) { byType[it]?.superclass }.any { it == type }
                return if (inherits) null else "is not public"
            }
            classDef.superclass?.let(queue::add)
            queue.addAll(classDef.interfaces)
        }
        return if (leavesApk) null else "does not exist"
    }

    return classes.parallelStream().map { from ->
        val ours = from.type.startsWith(EXTENSION_PACKAGE)
        val problems = LinkedHashSet<String>()
        for (method in from.methods) for (insn in method.implementation?.instructions ?: continue) {
            val reference = (insn as? ReferenceInstruction)?.reference ?: continue
            val owner = when (reference) {
                is MethodReference -> reference.definingClass
                is FieldReference -> reference.definingClass
                is TypeReference -> reference.type
                else -> continue
            }.trimStart('[')
            if (owner.startsWith(EXTENSION_PACKAGE) == ours) continue
            val target = byType[owner] ?: continue
            val problem = if (!AccessFlags.PUBLIC.isSet(target.accessFlags)) "is in a class that is not public" else when (reference) {
                is MethodReference -> memberProblem(from.type, owner) { c ->
                    c.methods.firstOrNull {
                        it.name == reference.name && it.returnType == reference.returnType &&
                            it.parameterTypes.map(CharSequence::toString) == reference.parameterTypes.map(CharSequence::toString)
                    }?.accessFlags
                }
                is FieldReference -> memberProblem(from.type, owner) { c ->
                    c.fields.firstOrNull { it.name == reference.name && it.type == reference.type }?.accessFlags
                }
                else -> null
            }
            if (problem != null) problems += "${from.type}->${method.name} uses $reference, which $problem"
        }
        problems
    }.toList().flatten()
}

internal fun assertExtensionUsesAllowed(classes: List<ClassDef>) {
    val refused = refusedExtensionUses(classes)
    assertTrue(refused.isEmpty(), "the app would crash on ${refused.size} uses across our extension code:\n${refused.take(10).joinToString("\n")}")
}

/**
 * A view of ours under an id that another view's saved state can sit under. setSaveEnabled(false) alone only stops
 * the saving; Android still hands such a view the state, and a plain View throws on it (Truecaller, #304).
 */
internal fun assertIgnoresSavedState(view: ClassDef) {
    fun uses(name: String) = view.methods.filter { it.name == name }.flatMap { it.instructions() }
        .mapNotNull { (it as? ReferenceInstruction)?.reference }
    assertTrue(uses("<init>").any { it is MethodReference && it.name == "setSaveEnabled" }, "${view.type} saves a state")
    assertTrue(
        uses("onRestoreInstanceState").any { it is FieldReference && it.name == "EMPTY_STATE" },
        "${view.type} passes a saved state on to View",
    )
}
