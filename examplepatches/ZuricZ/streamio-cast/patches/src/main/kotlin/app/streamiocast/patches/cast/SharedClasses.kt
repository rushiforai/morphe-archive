package app.streamiocast.patches.cast

import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.validate
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import java.io.BufferedInputStream
import java.util.logging.Logger

/**
 * Classes that are both in the app and in the extension.
 *
 * Morphe keeps the app's class and drops the extension's copy whole, including members the app's
 * copy lacks because R8 removed what the app does not use. Extension code that uses such a member
 * would fail at runtime with NoSuchMethodError or NoSuchFieldError.
 *
 * The extension build renames most library classes so they cannot collide (see
 * extensions/extension/build.gradle.kts); this handles the ones it keeps.
 *
 * [fix] adds the missing members to the app's class only when the app's copy is the extension's
 * copy minus members: same superclass and class flags, and every member of the app's copy is in the
 * extension's with the same signature, flags and, for methods, the same instructions (so R8 did not
 * rename, inline into or otherwise change anything the added code could depend on, such as the
 * fields a constructor sets). Members are added for the whole class, and again for classes that the
 * added code needs, until nothing more is missing. What cannot be fixed this way is logged.
 *
 * R classes get only their missing fields, without values; the patch adds them to the classes that
 * LibraryResources sets at runtime.
 */
internal object SharedClasses {
    private val logger = Logger.getLogger(SharedClasses::class.java.name)

    private val PLATFORM = Regex("""^L(android/(?!support/)|java/|javax/(?!inject/)|dalvik/|org/json/|org/xml/|org/w3c/|org/apache/http/)""")
    private val R_CLASS = Regex("""/R\$[a-z]+;$""")

    /** A member reference from extension code that the app's copy of its class does not have. */
    data class Missing(val fromClass: String, val member: String)

    data class Result(val mergedClasses: List<String>, val mergedRClasses: List<String>, val remaining: List<Missing>)

    fun fix(appTypes: Set<String>, extensionResource: String): Result {
        val stream = SharedClasses::class.java.getResourceAsStream(extensionResource) ?: run {
            logger.warning("Shared class check skipped: $extensionResource not found")
            return Result(emptyList(), emptyList(), emptyList())
        }
        val extension = BufferedInputStream(stream).use { DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it) }
        val extensionClasses = extension.classes.associateBy { it.type }

        // Code that runs: the extension's own classes, and members added to app classes.
        val code = ArrayList<Pair<String, Method>>()
        // Not R8's helper classes of a class the app has: only the extension's copy, which Morphe
        // drops, uses them.
        fun helperOfDropped(type: String): Boolean {
            val cut = type.indexOf("\$\$ExternalSynthetic")
            return cut > 0 && type.substring(0, cut) + ";" in appTypes
        }
        extension.classes.filter { it.type !in appTypes && !helperOfDropped(it.type) }
            .forEach { c -> c.methods.forEach { code += c.type to it } }

        val added = HashMap<String, MutableSet<String>>()
        val merged = ArrayList<String>()
        val mergedR = ArrayList<String>()
        val refused = HashSet<String>()
        var scanFrom = 0
        while (true) {
            val missing = scan(code, scanFrom, appTypes, added)
            scanFrom = code.size
            val toMerge = missing.mapNotNull { declaringClass(extensionClasses, it.member) }
                .filter { it in appTypes && it !in added && it !in refused }
                .toSortedSet()
            if (toMerge.isEmpty()) break
            for (type in toMerge) {
                val extensionClass = extensionClasses.getValue(type)
                if (R_CLASS.containsMatchIn(type)) {
                    added[type] = mergeRFields(mutableClassDefBy(type), extensionClass)
                    mergedR += type
                    continue
                }
                val reason = unsafeReason(classDefByOrNull(type)!!, extensionClass)
                if (reason != null) {
                    refused += type
                    logger.info("Not adding members to $type: $reason")
                    continue
                }
                val addedMethods = merge(mutableClassDefBy(type), extensionClass)
                added[type] = addedMethods.map { memberKey(it) }.toMutableSet().apply {
                    extensionClass.fields.forEach { add(memberKey(it)) }
                }
                addedMethods.forEach { code += type to it }
                merged += type
            }
        }

        // Everything that runs, scanned again against the final classes.
        val remaining = scan(code, 0, appTypes, added)
        if (merged.isNotEmpty()) {
            logger.info("Added the extension's missing members to ${merged.size} app classes: ${merged.joinToString()}")
        }
        if (remaining.isNotEmpty()) {
            val members = remaining.map { it.member }.toSortedSet()
            logger.warning(
                "${members.size} members that extension code uses are still missing from the app's copy " +
                    "of their class (${remaining.size} call sites). They fail at runtime only if that code " +
                    "runs. First ones: " + members.take(20).joinToString(", "),
            )
            if (validate) {
                remaining.groupBy { it.member }.toSortedMap().forEach { (member, sites) ->
                    logger.info("Missing $member, used by ${sites.map { it.fromClass }.distinct().joinToString()}")
                }
            }
        }
        if (mergedR.isNotEmpty()) logger.info("Added missing fields to ${mergedR.size} app R classes: ${mergedR.joinToString()}")
        return Result(merged, mergedR, remaining)
    }

    private fun scan(
        code: List<Pair<String, Method>>,
        from: Int,
        appTypes: Set<String>,
        added: Map<String, Set<String>>,
    ): List<Missing> {
        val missing = LinkedHashSet<Missing>()
        val resolved = HashMap<String, Boolean>()
        for (index in from until code.size) {
            val (fromClass, method) = code[index]
            val instructions = method.implementation?.instructions ?: continue
            for (instruction in instructions) {
                val reference = (instruction as? ReferenceInstruction)?.reference ?: continue
                val (owner, key) = when (reference) {
                    is MethodReference -> reference.definingClass to methodKey(reference)
                    is FieldReference -> reference.definingClass to fieldKey(reference)
                    else -> continue
                }
                // A copy of a platform class in a dex file loses to the real one at runtime.
                if (PLATFORM.containsMatchIn(owner)) continue
                // Owners outside the app can still inherit the member from an app class.
                if (owner !in appTypes && classDefByOrNull(owner) == null) continue
                val found = resolved.getOrPut("$owner->$key") { hasMember(owner, key, added, HashSet()) }
                if (!found) missing += Missing(fromClass, "$owner->$key")
            }
        }
        return missing.toList()
    }

    /**
     * Whether [type] or a supertype declares [key]. A supertype outside the dex files (the Android
     * framework or the JDK) is assumed to have it, except Object, whose members are known.
     */
    private fun hasMember(type: String, key: String, added: Map<String, Set<String>>, seen: MutableSet<String>): Boolean {
        if (!seen.add(type)) return false
        if (type == "Ljava/lang/Object;") return key in OBJECT_MEMBERS
        if (added[type]?.contains(key) == true) return true
        val classDef = classDefByOrNull(type) ?: return true
        if (classDef.methods.any { memberKey(it) == key } || classDef.fields.any { memberKey(it) == key }) return true
        val supertypes = listOfNotNull(classDef.superclass) + classDef.interfaces
        return supertypes.any { hasMember(it, key, added, seen) }
    }

    /** The class in the extension's own hierarchy that declares the member `Owner;->key`. */
    private fun declaringClass(extensionClasses: Map<String, ClassDef>, member: String): String? {
        val owner = member.substringBefore("->")
        val key = member.substringAfter("->")
        val seen = HashSet<String>()
        fun find(type: String): String? {
            if (!seen.add(type)) return null
            val classDef = extensionClasses[type] ?: return null
            if (classDef.methods.any { memberKey(it) == key } || classDef.fields.any { memberKey(it) == key }) return type
            return (listOfNotNull(classDef.superclass) + classDef.interfaces).firstNotNullOfOrNull(::find)
        }
        return find(owner)
    }

    private fun unsafeReason(app: ClassDef, extension: ClassDef): String? {
        if (app.superclass != extension.superclass) {
            return "superclass ${app.superclass} in the app, ${extension.superclass} in the extension"
        }
        if (AccessFlags.INTERFACE.isSet(app.accessFlags) != AccessFlags.INTERFACE.isSet(extension.accessFlags)) {
            return "interface in one of them only"
        }
        if (app.accessFlags != extension.accessFlags) return "class flags differ"
        if (app.interfaces.toSet() != extension.interfaces.toSet()) return "interfaces differ"
        val extensionFields = extension.fields.associateBy(::memberKey)
        val extensionMethods = extension.methods.associateBy(::memberKey)
        val foreign = app.fields.filter { extensionFields[memberKey(it)]?.accessFlags != it.accessFlags }.map(::memberKey) +
            app.methods.filter { extensionMethods[memberKey(it)]?.accessFlags != it.accessFlags }.map(::memberKey)
        if (foreign.isNotEmpty()) {
            return "the app's copy has members that the extension's lacks or declares differently (renamed or " +
                "changed by R8), such as " + foreign.take(3).joinToString()
        }
        val changed = app.methods.filter { method ->
            !sameCode(method, extensionMethods.getValue(memberKey(method)))
        }.map(::memberKey)
        if (changed.isNotEmpty()) {
            return "R8 changed the code of " + changed.take(3).joinToString()
        }
        return null
    }

    private fun sameCode(a: Method, b: Method): Boolean {
        val x = a.implementation?.instructions?.map { it.opcode }
        val y = b.implementation?.instructions?.map { it.opcode }
        return x == y
    }

    /** Adds the missing static int fields, without values: LibraryResources sets them by name. */
    private fun mergeRFields(app: MutableClass, extension: ClassDef): MutableSet<String> {
        val appKeys = app.fields.map(::memberKey).toSet()
        val added = HashSet<String>()
        extension.fields.filter { memberKey(it) !in appKeys && it.type == "I" && AccessFlags.STATIC.isSet(it.accessFlags) }
            .forEach { field ->
                app.fields += ImmutableField(
                    app.type, field.name, field.type, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    null, null, null,
                ).toMutable()
                added += memberKey(field)
            }
        return added
    }

    /** Adds the extension's members that [app] lacks. Returns the added methods, as in the extension. */
    private fun merge(app: MutableClass, extension: ClassDef): List<Method> {
        val appKeys = (app.methods.map(::memberKey) + app.fields.map(::memberKey)).toSet()
        // Same instructions in every method the app has, so a static initializer of the extension's
        // is added only when the app has none.
        extension.fields.filter { memberKey(it) !in appKeys }.forEach { field ->
            app.fields += ImmutableField(
                app.type, field.name, field.type, field.accessFlags, field.initialValue, field.annotations,
                field.hiddenApiRestrictions,
            ).toMutable()
        }

        val addedMethods = extension.methods.filter { memberKey(it) !in appKeys }
        addedMethods.forEach { app.methods += it.toMutable() }

        return addedMethods
    }

    private val OBJECT_MEMBERS = setOf(
        "<init>()V", "equals(Ljava/lang/Object;)Z", "hashCode()I", "toString()Ljava/lang/String;",
        "getClass()Ljava/lang/Class;", "clone()Ljava/lang/Object;", "finalize()V", "notify()V", "notifyAll()V",
        "wait()V", "wait(J)V", "wait(JI)V",
    )

    private fun memberKey(method: Method) = methodKey(method)
    private fun memberKey(field: Field) = fieldKey(field)

    private fun methodKey(method: MethodReference) =
        method.name + method.parameterTypes.joinToString("", "(", ")") + method.returnType

    private fun fieldKey(field: FieldReference) = field.name + ":" + field.type
}
