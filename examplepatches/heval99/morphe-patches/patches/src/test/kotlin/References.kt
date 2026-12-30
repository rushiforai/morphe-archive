import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * Whether Android finds what an instruction names, may use it, and is asked the right way. The build and the patcher check
 * none of it: mail.com's hook returned kotlin.Unit under a name R8 had changed, and the news apps asked the interface
 * WebResourceRequest with invoke-virtual; both passed every "the hook is there" assertion and fail at run time.
 */
internal class References(private val byType: Map<String, ClassDef>) {

    private class Member(val static: Boolean, val flags: Int, val owner: String, val constructor: Boolean)

    /** What is wrong with the names [insn] uses in a method of [from], or null. */
    fun problem(from: String, insn: Instruction): String? {
        val reference = (insn as? ReferenceInstruction)?.reference ?: return null
        return when (reference) {
            is TypeReference -> typeProblem(from, reference.type)
            is FieldReference -> typeProblem(from, reference.definingClass) ?: memberProblem(from, insn, reference.definingClass, "$reference", "${reference.name}:${reference.type}") ?: wrongWay(insn, reference)
            is MethodReference -> {
                typeProblem(from, reference.definingClass) ?: memberProblem(from, insn, reference.definingClass, "$reference", reference.name + reference.parameterTypes.joinToString("", "(", ")") + reference.returnType) ?: wrongWay(insn, reference)
            }
            else -> null
        }
    }

    private fun typeProblem(from: String, name: String): String? {
        val type = name.trimStart('[')
        if (!type.startsWith("L")) return null
        val inApk = byType[type]
        return when {
            inApk != null -> if (AccessFlags.PUBLIC.isSet(inApk.accessFlags) || samePackage(from, type)) null else "$type is in a class that is not public"
            Platform.has(type) -> null
            else -> "$type does not exist, not in the app and not in Android"
        }
    }

    private fun samePackage(a: String, b: String) = a.substringBeforeLast('/', "") == b.substringBeforeLast('/', "")

    /** The members of an APK class by name and type. */
    private fun membersOf(c: ClassDef): Map<String, Member> = members.getOrPut(c.type) {
        c.fields.associate { "${it.name}:${it.type}" to Member(AccessFlags.STATIC.isSet(it.accessFlags), it.accessFlags, c.type, false) } +
            c.methods.associate {
                it.name + it.parameterTypes.joinToString("", "(", ")") + it.returnType to
                    Member(AccessFlags.STATIC.isSet(it.accessFlags), it.accessFlags, c.type, it.name == "<init>")
            }
    }
    private val members = java.util.concurrent.ConcurrentHashMap<String, Map<String, Member>>()

    /** The member [key] of [owner], in the APK's classes; where they end, the platform's classes answer. */
    private fun memberProblem(from: String, insn: Instruction, owner: String, name: String, key: String): String? {
        if (owner.startsWith("[") || owner in Platform.HIDDEN) return null
        val queue = ArrayDeque(listOf(owner))
        val seen = HashSet<String>()
        var unknown = false
        while (queue.isNotEmpty()) {
            val type = queue.removeFirst()
            if (!seen.add(type)) continue
            val classDef = byType[type]
            if (classDef == null) {
                val static = platformMember(type, (insn as ReferenceInstruction).reference)
                if (static != null) return staticProblem(insn, static, name)
                if (Platform.find(type) == null) unknown = true
                continue
            }
            val member = membersOf(classDef)[key]
            if (member != null) {
                val flags = member.flags
                val allowed = AccessFlags.PUBLIC.isSet(flags) || from == member.owner ||
                    !AccessFlags.PRIVATE.isSet(flags) && samePackage(from, member.owner) ||
                    AccessFlags.PROTECTED.isSet(flags) && generateSequence(from) { byType[it]?.superclass }.any { it == member.owner }
                return if (!allowed) "$name is not public" else staticProblem(insn, member.static, name) ?: directProblem(insn, member, name)
            }
            if (name.contains("-><init>")) break
            classDef.superclass?.let(queue::add)
            queue.addAll(classDef.interfaces)
        }
        return if (unknown) null else "$name does not exist"
    }

    private fun platformMember(type: String, reference: Any): Boolean? {
        val owner = Platform.find(type) ?: return null
        return when (reference) {
            is FieldReference -> Platform.field(owner, reference.name, reference.type)
            is MethodReference -> when {
                // Its methods take whatever they are given.
                type == "Ljava/lang/invoke/MethodHandle;" || type == "Ljava/lang/invoke/VarHandle;" -> false
                else -> Platform.method(owner, reference.name, reference.parameterTypes.joinToString("", "(", ")") + reference.returnType)
            }
            else -> null
        }
    }

    private fun staticProblem(insn: Instruction, static: Boolean, name: String): String? {
        val op = insn.opcode.name
        val wanted = op.startsWith("invoke-static") || op.startsWith("sget") || op.startsWith("sput")
        return if (wanted == static) null else "$name is ${if (static) "" else "not "}static, but is used with $op"
    }

    /** invoke-direct is for private methods and constructors, and nothing else is for them. */
    private fun directProblem(insn: Instruction, member: Member, name: String): String? {
        val direct = member.constructor || AccessFlags.PRIVATE.isSet(member.flags)
        return when (insn.opcode) {
            Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE -> if (direct) null else "$name is not private, but is called with ${insn.opcode.name}"
            Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE -> if (!direct) null else "$name is private or a constructor, but is called with ${insn.opcode.name}"
            else -> null
        }
    }

    /** invoke-interface is for interfaces, invoke-virtual for classes. */
    private fun wrongWay(insn: Instruction, reference: Any): String? {
        val owner = (reference as? MethodReference)?.definingClass ?: return null
        val isInterface = byType[owner]?.let { AccessFlags.INTERFACE.isSet(it.accessFlags) } ?: Platform.find(owner)?.isInterface ?: return null
        return when (insn.opcode) {
            Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE -> if (isInterface) null else "$owner is a class, but is called with ${insn.opcode.name}"
            Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE -> if (!isInterface) null else "$owner is an interface, but is called with ${insn.opcode.name}"
            else -> null
        }
    }
}
