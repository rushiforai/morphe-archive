/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/shared/NetflixPolicyBinder.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Declarative DEX policy binding kernel for Netflix

package app.zaxor.patches.netflix.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Clean-room declarative DEX bytecode policy binder for Netflix.
 *
 * Centralizes structural bytecode matching and Smali instrumentation across playback,
 * configuration, and profile policy hooks so individual patches express pure intent
 * rather than repeating low-level opcode scans.
 */
internal object NetflixPolicyBinder {

    data class VoidGuardSpec(
        val runtimePredicateMethod: String,
        val bypassLabel: String,
    )

    data class JsonBooleanKeyRule(
        val jsonKey: String,
        val unObfuscatedGetterName: String,
        val runtimeFilterMethod: String,
    )

    data class BooleanFieldReaderSpec(
        val fieldName: String,
        val runtimeWrapperMethod: String,
    )

    data class ParameterFilterSpec(
        val literalAnchor: String,
        val paramTypes: List<String>,
        val returnType: String,
        val targetParamIndex: Int,
        val runtimeFilterMethod: String,
    )

    /**
     * Prepends a live-toggleable boolean guard at index 0 of a void method.
     * When `NetflixRuntime.<predicate>()` returns `true`, the method returns immediately.
     */
    fun bindVoidEntryGuard(method: MutableMethod, spec: VoidGuardSpec) {
        if (method.returnType != "V") {
            throw PatchException(
                "Cannot bind void entry guard to non-void method ${method.definingClass}->${method.name}:${method.returnType}",
            )
        }
        val firstInstruction = method.implementation?.instructions?.firstOrNull()
            ?: throw PatchException("Method ${method.definingClass}->${method.name} has empty implementation")
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $RUNTIME_CLASS->${spec.runtimePredicateMethod}()Z
                move-result v0
                if-eqz v0, :${spec.bypassLabel}
                return-void
            """.trimIndent(),
            ExternalLabel(spec.bypassLabel, method.getInstruction(0)),
        )
        // Guard against unused variable warnings while keeping verification explicit
        check(firstInstruction.opcode != Opcode.NOP || method.implementation != null)
    }

    /**
     * Scans all non-extension classes for methods matching [predicate] and applies [bindVoidEntryGuard].
     * Returns the number of hooked methods, throwing if [minRequired] is not satisfied.
     */
    fun bindMatchingVoidMethods(
        description: String,
        spec: VoidGuardSpec,
        minRequired: Int = 1,
        predicate: (ClassDef, Method) -> Boolean,
    ): Int {
        val hits = mutableListOf<Triple<String, String, List<String>>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.returnType == "V" && m.implementation != null && predicate(cls, m)) {
                    hits += Triple(cls.type, m.name, m.paramTypeStrings())
                }
            }
        }
        var count = 0
        for ((ownerType, methodName, params) in hits) {
            val mutMethod = mutableClassDefBy(ownerType).methods.firstOrNull {
                it.name == methodName && it.returnType == "V" && it.paramTypeStrings() == params && it.implementation != null
            } ?: continue
            bindVoidEntryGuard(mutMethod, spec)
            count++
        }
        if (count < minRequired) {
            throw PatchException("Netflix policy target '$description' matched $count methods (required >= $minRequired)")
        }
        return count
    }

    /**
     * Resolves a boolean field stored in constructors of any class whose `toString()` (or anchor method)
     * contains [toStringMarker] and rewrites every `iput-boolean` to pass through [runtimeTransformMethod].
     */
    fun bindTrailingBooleanFieldInConstructors(
        toStringMarker: String,
        runtimeTransformMethod: String,
        description: String,
    ): Int {
        val candidateFields = linkedMapOf<String, MutableSet<String>>() // ownerDescriptor -> fieldNames
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                if (insns.none { it.stringConstantOrNull() == toStringMarker }) continue
                val trailingBoolField = insns.asReversed()
                    .firstOrNull { it.opcode == Opcode.IGET_BOOLEAN }
                    ?.let { (it as ReferenceInstruction).reference as? FieldReference }
                    ?: continue
                candidateFields.getOrPut(cls.type) { linkedSetOf() }.add(trailingBoolField.name)
            }
        }
        if (candidateFields.isEmpty()) {
            throw PatchException("Netflix policy target '$description' marker '$toStringMarker' not found")
        }

        var storeHooks = 0
        for ((ownerType, fields) in candidateFields) {
            val mutCls = mutableClassDefBy(ownerType)
            for (ctor in mutCls.methods) {
                if (ctor.name != "<init>") continue
                val insns = ctor.implementation?.instructions?.toList() ?: continue
                for (idx in insns.indices.reversed()) {
                    val ins = insns[idx]
                    if (ins.opcode != Opcode.IPUT_BOOLEAN) continue
                    val ref = (ins as ReferenceInstruction).reference as? FieldReference ?: continue
                    if (ref.definingClass != ownerType || ref.name !in fields) continue
                    val valueReg = (ins as TwoRegisterInstruction).registerA
                    ctor.addInstructions(
                        idx,
                        """
                            invoke-static/range {v$valueReg .. v$valueReg}, $RUNTIME_CLASS->$runtimeTransformMethod(Z)Z
                            move-result v$valueReg
                        """.trimIndent(),
                    )
                    storeHooks++
                }
            }
        }
        if (storeHooks == 0) {
            throw PatchException("Netflix policy target '$description' constructor field stores not found")
        }
        return storeHooks
    }

    /**
     * Resolves a class declaring a boolean field [spec.fieldName] and wraps every 0-arg boolean method
     * across DEX that reads it via `iget-boolean` through `NetflixRuntime.<runtimeWrapperMethod>(Z)Z`.
     */
    fun bindBooleanFieldReaders(
        spec: BooleanFieldReaderSpec,
        description: String,
    ): Int {
        val fieldOwners = linkedSetOf<String>()
        classDefForEach { cls ->
            if (!cls.type.startsWith(EXTENSION_PREFIX) &&
                cls.fields.any { it.name == spec.fieldName && it.type == "Z" }
            ) {
                fieldOwners += cls.type
            }
        }
        if (fieldOwners.isEmpty()) {
            throw PatchException("Netflix policy target '$description' field '${spec.fieldName}' owner not found")
        }

        val targets = mutableListOf<Pair<String, String>>() // ownerType -> methodName
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.returnType != "Z" || m.parameterTypes.isNotEmpty()) continue
                val readsField = m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.IGET_BOOLEAN &&
                        ((ins as ReferenceInstruction).reference as? FieldReference)?.let { ref ->
                            ref.name == spec.fieldName && ref.definingClass in fieldOwners
                        } == true
                } == true
                if (readsField) {
                    targets += cls.type to m.name
                }
            }
        }
        if (targets.isEmpty()) {
            throw PatchException("Netflix policy target '$description' readers of '${spec.fieldName}' not found")
        }

        var count = 0
        for ((ownerType, methodName) in targets.distinct()) {
            val mutCls = mutableClassDefBy(ownerType)
            mutCls.methods.filter {
                it.name == methodName && it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null
            }.forEach { mutMethod ->
                mutMethod.wrapBooleanReturn(spec.runtimeWrapperMethod)
                count++
            }
        }
        return count
    }

    /**
     * Filters a boolean parameter at method entry for every method matching [spec] (literal anchor + exact signature).
     */
    fun bindBooleanParameterFilter(spec: ParameterFilterSpec): Int {
        val targets = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.returnType == spec.returnType &&
                    m.paramTypeStrings() == spec.paramTypes &&
                    spec.literalAnchor in m.stringConstants()
                ) {
                    targets += cls.type to m.name
                }
            }
        }
        var count = 0
        for ((ownerType, methodName) in targets.distinct()) {
            mutableClassDefBy(ownerType).methods.filter {
                it.name == methodName &&
                    it.returnType == spec.returnType &&
                    it.paramTypeStrings() == spec.paramTypes &&
                    spec.literalAnchor in it.stringConstants()
            }.forEach { m ->
                val pOffset = if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
                val reg = "p${pOffset + spec.targetParamIndex}"
                m.addInstructions(
                    0,
                    """
                        invoke-static/range {$reg .. $reg}, $RUNTIME_CLASS->${spec.runtimeFilterMethod}(Z)Z
                        move-result $reg
                    """.trimIndent(),
                )
                count++
            }
        }
        return count
    }

    /**
     * Resolves profile boolean getters structurally via JSON serialization string keys (survives R8 renaming)
     * as well as explicit un-obfuscated method names, and wraps each getter's return value cleanly.
     */
    fun bindProfileJsonBooleanGetters(
        rules: List<JsonBooleanKeyRule>,
        description: String,
    ): Int {
        val byKey = rules.associateBy { it.jsonKey }
        val byName = rules.associateBy { it.unObfuscatedGetterName }
        val discovered = linkedMapOf<String, MutableSet<Pair<String, String>>>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.returnType == "Z" && m.parameterTypes.isEmpty() && m.implementation != null) {
                    byName[m.name]?.let { rule ->
                        discovered.getOrPut(cls.type) { linkedSetOf() }.add(m.name to rule.runtimeFilterMethod)
                    }
                }
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val lit = insns[i].stringConstantOrNull() ?: continue
                    val rule = byKey[lit] ?: continue
                    val callerMethod = (i - 1 downTo maxOf(0, i - 6))
                        .map { insns[it] }
                        .firstOrNull { prev ->
                            (prev.opcode == Opcode.INVOKE_VIRTUAL || prev.opcode == Opcode.INVOKE_INTERFACE) &&
                                ((prev as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                                    ref.returnType == "Z" && ref.parameterTypes.isEmpty()
                                } == true
                        }
                        ?.let { ((it as ReferenceInstruction).reference as MethodReference).name }
                    if (callerMethod != null) {
                        discovered.getOrPut(cls.type) { linkedSetOf() }.add(callerMethod to rule.runtimeFilterMethod)
                    }
                }
            }
        }

        if (discovered.isEmpty()) {
            throw PatchException("Netflix policy target '$description' found no matching JSON boolean getters")
        }

        var count = 0
        for ((ownerType, pairs) in discovered) {
            val mutCls = mutableClassDefBy(ownerType)
            for ((methodName, wrapper) in pairs) {
                mutCls.methods.firstOrNull {
                    it.name == methodName && it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null
                }?.let { mutMethod ->
                    mutMethod.wrapBooleanReturn(wrapper)
                    count++
                }
            }
        }
        if (count == 0) {
            throw PatchException("Netflix policy target '$description' failed to bind any getters")
        }
        return count
    }

    /**
     * Intercepts `iput-object` stores to [targetFieldNames] inside constructors of classes declaring
     * all [requiredListFields] of type `Ljava/util/List;`, filtering each value via
     * `NetflixRuntime.<runtimeFilterMethod>(List)List` with high-register-safe `invoke-static/range`.
     */
    fun bindListFieldStores(
        requiredListFields: Set<String>,
        targetFieldNames: Set<String>,
        runtimeFilterMethod: String,
        description: String,
    ): Int {
        val ownerTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val listFields = cls.fields.filter { it.type == "Ljava/util/List;" }.map { it.name }.toSet()
            if (requiredListFields.all { it in listFields }) {
                ownerTypes += cls.type
            }
        }
        var hooks = 0
        for (ownerType in ownerTypes) {
            val mutCls = mutableClassDefBy(ownerType)
            for (ctor in mutCls.methods) {
                if (ctor.name != "<init>") continue
                val insns = ctor.implementation?.instructions?.toList() ?: continue
                for (idx in insns.indices.reversed()) {
                    val ins = insns[idx]
                    if (ins.opcode != Opcode.IPUT_OBJECT) continue
                    val ref = (ins as ReferenceInstruction).reference as? FieldReference ?: continue
                    if (ref.name !in targetFieldNames) continue
                    val reg = (ins as TwoRegisterInstruction).registerA
                    ctor.addInstructions(
                        idx,
                        """
                            invoke-static/range {v$reg .. v$reg}, $RUNTIME_CLASS->$runtimeFilterMethod(Ljava/util/List;)Ljava/util/List;
                            move-result-object v$reg
                        """.trimIndent(),
                    )
                    hooks++
                }
            }
        }
        if (hooks == 0) {
            throw PatchException("Netflix policy target '$description' list field stores not found")
        }
        return hooks
    }

    /**
     * Wraps every `return` in a boolean-returning method through `NetflixRuntime.<runtimeFilterMethod>(String, Z)Z`,
     * safely handling arbitrary return registers including `v16+` when `registerCount >= 2`.
     */
    fun bindTaggedBooleanReturns(
        method: MutableMethod,
        tag: String,
        runtimeFilterMethod: String,
    ): Int {
        val impl = method.implementation ?: return 0
        if (impl.registerCount < 2) return 0
        val insns = impl.instructions.toList()
        var hooks = 0
        for (idx in insns.indices.reversed()) {
            val ins = insns[idx]
            if (ins.opcode != Opcode.RETURN) continue
            val reg = (ins as OneRegisterInstruction).registerA
            val strReg = if (reg == 0) 1 else 0
            val valReg = if (reg < 16) reg else 1
            val lines = buildList {
                if (reg >= 16) add("move/from16 v$valReg, v$reg")
                add("""const-string v$strReg, "${escapeSmali(tag)}"""")
                add("invoke-static {v$strReg, v$valReg}, $RUNTIME_CLASS->$runtimeFilterMethod(Ljava/lang/String;Z)Z")
                add("move-result v$valReg")
                if (reg >= 16) add("move/16 v$reg, v$valReg")
            }
            method.addInstructions(idx, lines.joinToString("\n"))
            hooks++
        }
        return hooks
    }

    /**
     * Wraps every `return` inside 0-arg `I`/`Z` reader methods referencing [targetFieldNames] on
     * [fieldOwnerDescriptor] via high-register-safe `invoke-static/range {v$reg .. v$reg}` (works
     * even when `registerCount == 1` or `reg >= 16`, with zero scratch registers or synthetic branches).
     */
    fun bindPrimitiveFieldReaderReturns(
        fieldOwnerDescriptor: String,
        targetFieldNames: Set<String>,
        intFilterMethod: String,
        specialIntFieldName: String?,
        specialIntFilterMethod: String?,
        boolFilterMethod: String,
        description: String,
    ): Int {
        val matches = mutableListOf<Triple<String, String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.parameterTypes.isNotEmpty()) continue
                if (m.returnType != "I" && m.returnType != "Z") continue
                val insns = m.implementation?.instructions ?: continue
                val readsTarget = insns.any { ins ->
                    ins.opcode == Opcode.IGET &&
                        ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.let { ref ->
                            ref.definingClass == fieldOwnerDescriptor && ref.name in targetFieldNames
                        } == true
                }
                if (readsTarget) {
                    matches += Triple(cls.type, m.name, m.returnType)
                }
            }
        }
        var hooks = 0
        for ((ownerType, methodName, retType) in matches.distinct()) {
            val mutMethod = mutableClassDefBy(ownerType).methods.firstOrNull {
                it.name == methodName && it.parameterTypes.isEmpty() && it.returnType == retType && it.implementation != null
            } ?: continue
            val insns = mutMethod.implementation!!.instructions.toList()
            val readsSpecial = specialIntFieldName != null && insns.any { ins ->
                ins.opcode == Opcode.IGET &&
                    ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.name == specialIntFieldName
            }
            val filterSig = when {
                retType == "Z" -> "$boolFilterMethod(Z)Z"
                readsSpecial && specialIntFilterMethod != null -> "$specialIntFilterMethod(I)I"
                else -> "$intFilterMethod(I)I"
            }
            for (idx in insns.indices.reversed()) {
                val ins = insns[idx]
                if (ins.opcode != Opcode.RETURN) continue
                val reg = (ins as OneRegisterInstruction).registerA
                mutMethod.addInstructions(
                    idx,
                    """
                        invoke-static/range {v$reg .. v$reg}, $RUNTIME_CLASS->$filterSig
                        move-result v$reg
                    """.trimIndent(),
                )
                hooks++
            }
        }
        if (hooks == 0) {
            throw PatchException("Netflix policy target '$description' reader methods not found")
        }
        return hooks
    }

    /**
     * Checks whether [method] writes to a specific instance field (`iput`) on [fieldOwnerDescriptor].[fieldName].
     */
    fun writesInstanceField(method: Method, fieldOwnerDescriptor: String, fieldName: String): Boolean {
        val insns = method.implementation?.instructions ?: return false
        return insns.any { ins ->
            ins.opcode == Opcode.IPUT &&
                ((ins as ReferenceInstruction).reference as? FieldReference)?.let { ref ->
                    ref.definingClass == fieldOwnerDescriptor && ref.name == fieldName
                } == true
        }
    }

    /**
     * Resolves an AndroidManifest `<application android:name="...">` attribute to a DEX descriptor (`L...;`).
     */
    fun resolveApplicationDescriptor(packageAttr: String, rawAppName: String): String {
        val trimmed = rawAppName.trim()
        if (trimmed.isEmpty()) {
            throw PatchException("Netflix AndroidManifest.xml missing android:name on <application>")
        }
        val fqcn = if (trimmed.startsWith(".")) {
            packageAttr.trim() + trimmed
        } else if ('.' !in trimmed && packageAttr.isNotBlank()) {
            "${packageAttr.trim()}.$trimmed"
        } else {
            trimmed
        }
        return "L${fqcn.replace('.', '/')};"
    }

    /**
     * Prepends a receiver-aware void entry guard (`NetflixRuntime.<predicate>(Object)Z`) at index 0
     * of an instance method; when `true`, returns immediately.
     */
    fun bindInstanceVoidEntryGuard(
        method: MutableMethod,
        runtimePredicateMethod: String,
        bypassLabel: String,
    ) {
        if (method.returnType != "V") {
            throw PatchException("Cannot bind instance void guard on ${method.definingClass}->${method.name}")
        }
        val orig = method.getInstruction(0)
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->$runtimePredicateMethod(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :$bypassLabel
                return-void
            """.trimIndent(),
            ExternalLabel(bypassLabel, orig),
        )
    }

    /**
     * Finds non-extension `String`-returning methods containing all [requiredStrings] (optionally
     * requiring `static`) and filters every `return-object` register through `NetflixRuntime.<runtimeFilterMethod>(String)String`.
     */
    fun bindStringReturnFilter(
        description: String,
        requiredStrings: Set<String>,
        runtimeFilterMethod: String,
        requireStatic: Boolean = true,
    ): Int {
        var hooked = 0
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (requireStatic && !AccessFlags.STATIC.isSet(m.accessFlags)) continue
                if (m.returnType != "Ljava/lang/String;" || m.implementation == null) continue
                val strings = m.stringConstants()
                if (!requiredStrings.all { it in strings }) continue

                val mutMethod = mutableClassDefBy(cls.type).methods.first {
                    it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType
                }
                val insns = mutMethod.implementation!!.instructions.toList()
                for (i in insns.indices.reversed()) {
                    if (insns[i].opcode != Opcode.RETURN_OBJECT) continue
                    val reg = (insns[i] as OneRegisterInstruction).registerA
                    mutMethod.addInstructions(
                        i,
                        """
                            invoke-static/range { v$reg .. v$reg }, $RUNTIME_CLASS->$runtimeFilterMethod(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$reg
                        """.trimIndent(),
                    )
                    hooked++
                }
            }
        }
        if (hooked == 0) {
            throw PatchException("Netflix policy target '$description' not found")
        }
        return hooked
    }

    /**
     * Finds the first method containing all [requiredStrings] and filters every `Z` result loaded from
     * `calleeClass->calleeName(...)Z` through `NetflixRuntime.<runtimeFilterMethod>(Z)Z`.
     */
    fun bindCalleeBooleanResultFilter(
        description: String,
        requiredStrings: Set<String>,
        calleeClass: String,
        calleeName: String,
        runtimeFilterMethod: String,
    ): Int {
        var hooked = 0
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX) || hooked > 0) return@classDefForEach
            val targetMethod = cls.methods.firstOrNull { m ->
                m.implementation != null && m.stringConstants().let { s -> requiredStrings.all { it in s } }
            } ?: return@classDefForEach

            val mutMethod = mutableClassDefBy(cls.type).methods.first {
                it.name == targetMethod.name &&
                    it.parameterTypes == targetMethod.parameterTypes &&
                    it.returnType == targetMethod.returnType
            }
            val insns = mutMethod.implementation!!.instructions.toList()
            for (i in insns.indices.reversed()) {
                val ins = insns[i]
                if ((ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    i + 1 < insns.size &&
                    insns[i + 1].opcode == Opcode.MOVE_RESULT
                ) {
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.definingClass == calleeClass && ref.name == calleeName && ref.returnType == "Z") {
                        val reg = (insns[i + 1] as OneRegisterInstruction).registerA
                        mutMethod.addInstructions(
                            i + 2,
                            """
                                invoke-static/range { v$reg .. v$reg }, $RUNTIME_CLASS->$runtimeFilterMethod(Z)Z
                                move-result v$reg
                            """.trimIndent(),
                        )
                        hooked++
                    }
                }
            }
        }
        if (hooked == 0) {
            throw PatchException("Netflix policy target '$description' not found")
        }
        return hooked
    }
}
