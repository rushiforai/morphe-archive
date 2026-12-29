package app.jumpjump.patches.privacy

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.ArrayDeque

internal data class UnresolvedEdge(
    val source: String,
    val target: String,
    val categories: Set<String>,
    val reachableFromRoots: Boolean,
)

internal data class DepResolutionResult(
    val toRemove: Set<String>,
    val rescuedFromRoots: Set<String>,
    val rescuedFromInheritance: Set<String>,
    val unresolvedEdges: List<UnresolvedEdge>,
)

/**
 * Dependency-graph analyzer for safe DEX class pruning using HashMap / HashSet / ArrayDeque.
 * Collects 11 dependency categories: superclass, interfaces, field types, method params,
 * method returns, annotations, exception handlers, <clinit>, method refs/sigs, field refs/types,
 * and class/new-instance/cast type refs. External framework classes absent from [allClasses]
 * are never confused with deleted app/SDK classes.
 */
internal object DexDependencyResolver {

    private val FRAMEWORK_PREFIXES = listOf(
        "Ljava/", "Ljavax/", "Landroid/", "Ldalvik/",
        "Lorg/json/", "Lorg/xml/", "Lorg/w3c/", "Lorg/apache/http/",
    )

    private fun normalizeType(raw: String?): String? {
        if (raw.isNullOrEmpty()) return null
        var s: String = raw
        while (s.startsWith("[")) {
            s = s.substring(1)
        }
        if (!s.startsWith("L") || !s.endsWith(";")) return null
        if (FRAMEWORK_PREFIXES.any { s.startsWith(it) }) return null
        return s
    }

    private fun addEdge(
        edges: HashMap<String, HashMap<String, HashSet<String>>>,
        src: String,
        rawTarget: String?,
        category: String,
        knownClasses: Set<String>,
    ) {
        val target = normalizeType(rawTarget) ?: return
        if (target == src || target !in knownClasses) return
        val out = edges.getOrPut(src) { HashMap() }
        out.getOrPut(target) { HashSet() }.add(category)
    }

    private fun collectDescriptorTypes(desc: String, out: MutableList<String>) {
        var i = 0
        val n = desc.length
        while (i < n) {
            if (desc[i] == 'L') {
                val end = desc.indexOf(';', i)
                if (end > i) {
                    out.add(desc.substring(i, end + 1))
                    i = end + 1
                    continue
                }
            }
            i++
        }
    }

    fun buildEdges(classes: Collection<ClassDef>): HashMap<String, HashMap<String, HashSet<String>>> {
        val known = HashSet<String>(classes.size * 2)
        for (cd in classes) {
            known.add(cd.type)
        }
        val edges = HashMap<String, HashMap<String, HashSet<String>>>(classes.size)
        val scratchTypes = ArrayList<String>(8)

        for (cd in classes) {
            val src = cd.type

            // 1. Superclass & 2. Interfaces
            addEdge(edges, src, cd.superclass, "superclass", known)
            for (iface in cd.interfaces) {
                addEdge(edges, src, iface, "interface", known)
            }

            // 6. Class annotations
            for (ann in cd.annotations) {
                addEdge(edges, src, ann.type, "annotation", known)
            }

            // 3. Field types + field annotations
            for (field in cd.fields) {
                addEdge(edges, src, field.type, "field_type", known)
                for (ann in field.annotations) {
                    addEdge(edges, src, ann.type, "annotation", known)
                }
            }

            // 4-11. Methods
            for (method in cd.methods) {
                val isClinit = method.name == "<clinit>"
                for (pt in method.parameterTypes) {
                    addEdge(edges, src, pt.toString(), "param_type", known)
                }
                addEdge(edges, src, method.returnType, "return_type", known)
                for (ann in method.annotations) {
                    addEdge(edges, src, ann.type, "annotation", known)
                }
                for (param in method.parameters) {
                    for (ann in param.annotations) {
                        addEdge(edges, src, ann.type, "annotation", known)
                    }
                }

                val impl = method.implementation ?: continue

                // 7. Exception handlers
                for (tb in impl.tryBlocks) {
                    for (h in tb.exceptionHandlers) {
                        addEdge(edges, src, h.exceptionType, "catch", known)
                    }
                }

                // 8-11. Bytecode instructions
                // Skip trailing dead code strictly after an early unconditional return with no preceding branch
                // (e.g. stubbed plugin lifecycle or AdvertisingIdClient helper).
                val insns = impl.instructions
                var idx = 0
                var sawBranch = false
                for (insn in insns) {
                    val op = insn.opcode
                    if (op.name.startsWith("IF_") || op.name.startsWith("GOTO") || op.name.contains("SWITCH")) {
                        sawBranch = true
                    }
                    if (!isClinit && !sawBranch && idx <= 8 &&
                        (op == Opcode.RETURN_VOID || op == Opcode.RETURN || op == Opcode.RETURN_OBJECT)
                    ) {
                        break
                    }
                    idx++
                    if (insn !is ReferenceInstruction) continue
                    when (val ref = insn.reference) {
                        is MethodReference -> {
                            addEdge(edges, src, ref.definingClass, if (isClinit) "clinit_method_ref" else "method_ref", known)
                            for (pt in ref.parameterTypes) {
                                addEdge(edges, src, pt.toString(), if (isClinit) "clinit_sig" else "invoke_sig", known)
                            }
                            addEdge(edges, src, ref.returnType, if (isClinit) "clinit_sig" else "invoke_sig", known)
                        }

                        is FieldReference -> {
                            addEdge(edges, src, ref.definingClass, if (isClinit) "clinit_field_ref" else "field_ref", known)
                            addEdge(edges, src, ref.type, if (isClinit) "clinit_field_type" else "field_ref_type", known)
                        }

                        is TypeReference -> {
                            val baseCat = when (insn.opcode) {
                                Opcode.NEW_INSTANCE -> "new_instance"
                                Opcode.CHECK_CAST, Opcode.INSTANCE_OF -> "cast_or_instanceof"
                                Opcode.CONST_CLASS -> "const_class"
                                else -> "class_ref"
                            }
                            scratchTypes.clear()
                            collectDescriptorTypes(ref.type, scratchTypes)
                            for (t in scratchTypes) {
                                addEdge(edges, src, t, if (isClinit) "clinit_$baseCat" else baseCat, known)
                            }
                        }
                    }
                }
            }
        }
        return edges
    }

    /**
     * Resolves safe deletion set using:
     * 1. Reachability BFS from verified [roots] across all 11 dependency edge types
     *    (rescuing only candidates reachable from roots, never dead wrappers -> ad SDKs).
     * 2. Fixed-point superclass/interface closure for all surviving non-candidate classes
     *    so ART never fails class verification on extends/implements headers.
     */
    fun resolve(
        classes: Collection<ClassDef>,
        initialCandidates: Set<String>,
        roots: Set<String>,
        strictRootRescue: Boolean = true,
    ): DepResolutionResult {
        val edges = buildEdges(classes)
        val inheritance = HashMap<String, Pair<String?, List<String>>>(classes.size)
        for (cd in classes) {
            inheritance[cd.type] = cd.superclass to cd.interfaces.toList()
        }

        val candidates = HashSet(initialCandidates)
        val rescuedFromRoots = LinkedHashSet<String>()
        val reachable = HashSet<String>(roots.size * 2)
        val queue = ArrayDeque<String>()

        for (r in roots) {
            if (r in inheritance && r !in candidates && reachable.add(r)) {
                queue.add(r)
            }
        }

        if (strictRootRescue) {
            while (queue.isNotEmpty()) {
                val cur = queue.removeFirst()
                val out = edges[cur] ?: continue
                for ((dst, _) in out) {
                    if (dst in candidates) {
                        candidates.remove(dst)
                        rescuedFromRoots.add(dst)
                    }
                    if (reachable.add(dst)) {
                        queue.add(dst)
                    }
                }
            }
        } else {
            // Reachability analysis only (no candidate rescue beyond inheritance closure).
            while (queue.isNotEmpty()) {
                val cur = queue.removeFirst()
                val out = edges[cur] ?: continue
                for ((dst, _) in out) {
                    if (dst in candidates) continue
                    if (reachable.add(dst)) {
                        queue.add(dst)
                    }
                }
            }
        }

        // Fixed-point superclass/interface retention over ALL surviving classes.
        val rescuedFromInheritance = LinkedHashSet<String>()
        val inhQueue = ArrayDeque<String>()
        for (t in inheritance.keys) {
            if (t !in candidates) {
                inhQueue.add(t)
            }
        }
        while (inhQueue.isNotEmpty()) {
            val cur = inhQueue.removeFirst()
            val (sup, ifaces) = inheritance[cur] ?: continue
            if (sup != null && sup in candidates) {
                candidates.remove(sup)
                rescuedFromInheritance.add(sup)
                inhQueue.add(sup)
            }
            for (iface in ifaces) {
                if (iface in candidates) {
                    candidates.remove(iface)
                    rescuedFromInheritance.add(iface)
                    inhQueue.add(iface)
                }
            }
        }

        val unresolved = ArrayList<UnresolvedEdge>()
        for ((src, out) in edges) {
            if (src in candidates) continue
            val isReach = src in reachable
            for ((dst, cats) in out) {
                if (dst in candidates) {
                    unresolved.add(UnresolvedEdge(src, dst, cats, isReach))
                }
            }
        }

        return DepResolutionResult(
            toRemove = candidates,
            rescuedFromRoots = rescuedFromRoots,
            rescuedFromInheritance = rescuedFromInheritance,
            unresolvedEdges = unresolved,
        )
    }
}
