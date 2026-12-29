package app.nicoid.patches

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.formatter.DexFormatter

private const val APP_COMPAT = "Landroidx/appcompat/app/AppCompatDelegateImpl\$j;"
private const val SHARED = "Le/b/a/a/a;"
private const val SDK_GLUE = "Le/d/b/b/e/n/r/b;"
private const val PARCEL = "Landroid/os/Parcel;"
private const val STATUS = "Lcom/google/android/gms/common/api/Status;"

private data class LegacyMethod(val newName: String, val callCount: Int)

/** Require only the reviewed post-prune reference inventory. */
internal fun legacySdkReferenceProfile(
    expected: Map<String, Int>, observed: Map<String, Int>
): String {
    check(observed == expected) { "Unexpected post-prune SDK helper reference counts: $observed (expected $expected)" }
    return "reviewed"
}

/** Place inlined Google SDK functions back under the bundled SDK's ownership. */
internal fun BytecodePatchContext.isolateLegacyGoogleServices() {
    val plan = linkedMapOf(
        "$APP_COMPAT->a(${PARCEL})I" to LegacyMethod("validateObjectHeader", 58),
        "$APP_COMPAT->a(${PARCEL}II)V" to LegacyMethod("requireParcelFieldSize", 5),
        "$APP_COMPAT->a(${STATUS}Le/d/b/b/m/d;)V" to LegacyMethod("completeStatusTask", 2),
        "$APP_COMPAT->b(${PARCEL}II)V" to LegacyMethod("requireParcelValueSize", 2),
        "$APP_COMPAT->d(Ljava/lang/Object;)Le/d/b/b/e/n/o;" to LegacyMethod("newToStringHelper", 5),
        "$APP_COMPAT->j(${PARCEL}I)V" to LegacyMethod("ensureAtParcelEnd", 57),
        "$APP_COMPAT->k(${PARCEL}I)Z" to LegacyMethod("readParcelBoolean", 23),
        "$APP_COMPAT->l(${PARCEL}I)D" to LegacyMethod("readParcelDouble", 11),
        "$APP_COMPAT->m(${PARCEL}I)F" to LegacyMethod("readParcelFloat", 7),
        "$APP_COMPAT->o(${PARCEL}I)I" to LegacyMethod("readParcelInt", 91),
        "$APP_COMPAT->p(${PARCEL}I)Ljava/lang/Integer;" to LegacyMethod("readParcelInteger", 2),
        "$APP_COMPAT->q(${PARCEL}I)J" to LegacyMethod("readParcelLong", 26),
        "$SHARED->a(${PARCEL})Le/d/b/b/f/a;" to LegacyMethod("readObjectWrapperAndRecycle", 5)
    )

    val destination = mutableClassDefBy(SDK_GLUE)
    val destinationMethods = destination.methods
    val destinationDirect = destination.directMethods
    val formatter = DexFormatter.INSTANCE
    val found = mutableSetOf<String>()
    for (owner in listOf(APP_COMPAT, SHARED)) {
        val source = mutableClassDefBy(owner)
        val methods = source.methods
        val direct = source.directMethods
        for (method in direct.toList()) {
            val descriptor = formatter.getMethodDescriptor(method)
            val move = plan[descriptor] ?: continue
            check(method.accessFlags and 0x0009 == 0x0009) { "Expected public static method: $descriptor" }
            check(destinationMethods.none { it.name == move.newName }) { "Duplicate SDK helper: ${move.newName}" }
            val replacement = ImmutableMethod(SDK_GLUE, move.newName, method.parameters, method.returnType,
                method.accessFlags, method.annotations, method.hiddenApiRestrictions,
                checkNotNull(method.implementation)).toMutable()
            destinationMethods.add(replacement)
            destinationDirect.add(replacement)
            check(methods.remove(method))
            // Patcher may expose a live direct-method view or a separate set.
            direct.remove(method)
            check(method !in direct)
            found.add(descriptor)
        }
    }
    check(found == plan.keys) { "Missing SDK helpers: ${plan.keys - found}" }

    fun relocation(reference: MethodReference): String? {
        if (reference.definingClass != APP_COMPAT && reference.definingClass != SHARED) return null
        val descriptor = formatter.getMethodDescriptor(reference)
        return descriptor.takeIf(plan::containsKey)
    }

    val callers = sortedSetOf<String>()
    classDefForEach { type ->
        val usesGlue = type.methods.any { method ->
            method.implementation?.instructions?.any { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && relocation(ref) != null
            } == true
        }
        if (usesGlue) callers.add(type.type)
    }

    // Inventory actual mutable definitions after verified pruning.
    // Require the exact reviewed counts before rewriting any call sites.
    val preflight = mutableMapOf<String, Int>()
    for (caller in callers) {
        check(caller.startsWith("Le/d/b/b/") || caller.startsWith("Lcom/google/android/gms/")) {
            "Application code references a private SDK helper: $caller"
        }
        for (method in mutableClassDefBy(caller).methods) {
            val implementation = method.implementation ?: continue
            for (instruction in implementation.instructions) {
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                val signature = relocation(ref) ?: continue
                check(instruction.opcode == Opcode.INVOKE_STATIC || instruction.opcode == Opcode.INVOKE_STATIC_RANGE) {
                    "Unexpected SDK helper dispatch in $caller"
                }
                preflight[signature] = preflight.getOrDefault(signature, 0) + 1
            }
        }
    }
    legacySdkReferenceProfile(plan.mapValues { it.value.callCount }, preflight)
    val rewritten = mutableMapOf<String, Int>()
    for (caller in callers) {
        check(caller.startsWith("Le/d/b/b/") || caller.startsWith("Lcom/google/android/gms/")) {
            "Application code references a private SDK helper: $caller"
        }
        for (method in mutableClassDefBy(caller).methods) {
            val implementation = method.implementation ?: continue
            for ((index, instruction) in implementation.instructions.toList().withIndex()) {
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                val signature = relocation(ref) ?: continue
                val target = ImmutableMethodReference(SDK_GLUE, plan.getValue(signature).newName,
                    ref.parameterTypes, ref.returnType)
                val replacement = when (instruction.opcode) {
                    Opcode.INVOKE_STATIC -> {
                        val call = instruction as FiveRegisterInstruction
                        BuilderInstruction35c(Opcode.INVOKE_STATIC, call.registerCount, call.registerC,
                            call.registerD, call.registerE, call.registerF, call.registerG, target)
                    }
                    Opcode.INVOKE_STATIC_RANGE -> {
                        val call = instruction as RegisterRangeInstruction
                        BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, call.startRegister, call.registerCount, target)
                    }
                    else -> error("Unexpected SDK helper dispatch in $caller")
                }
                implementation.replaceInstruction(index, replacement)
                rewritten[signature] = rewritten.getOrDefault(signature, 0) + 1
            }
        }
    }
    check(rewritten == preflight) { "SDK helper rewrites differ from preflight: $rewritten vs $preflight" }
    val targetToOriginal = plan.entries.associate { (signature, move) ->
        val suffix = signature.substringAfter("->").substringAfter("(")
        "$SDK_GLUE->${move.newName}($suffix" to signature
    }
    val verified = mutableMapOf<String, Int>()
    classDefForEach { type ->
        for (method in type.methods) {
            val implementation = method.implementation ?: continue
            for (instruction in implementation.instructions) {
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                val descriptor = formatter.getMethodDescriptor(ref)
                check(relocation(ref) == null) { "Stale SDK helper reference in ${type.type}: $descriptor" }
                val original = targetToOriginal[descriptor] ?: continue
                check(type.type.startsWith("Le/d/b/b/") || type.type.startsWith("Lcom/google/android/gms/")) {
                    "Application code references relocated SDK helper: ${type.type}"
                }
                check(instruction.opcode == Opcode.INVOKE_STATIC || instruction.opcode == Opcode.INVOKE_STATIC_RANGE)
                verified[original] = verified.getOrDefault(original, 0) + 1
            }
        }
    }
    check(verified == preflight) { "SDK helper post-rewrite count differs: $verified vs $preflight" }
}
