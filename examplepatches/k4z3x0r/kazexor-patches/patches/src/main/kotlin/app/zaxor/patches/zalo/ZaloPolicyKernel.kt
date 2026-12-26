/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/ZaloPolicyKernel.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / KazeXor DEX policy kernel for Zalo

package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Element

internal const val ZALO_EXTENSION_FILE = "extensions/zalo.mpe"
internal const val ZALO_MAIN_APP_CLASS = "Lcom/zing/zalo/MainApplication;"

internal val ZALO_COMPATIBILITY = Compatibility(
    name = "Zalo",
    packageName = "com.zing.zalo",
    description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x0068FF,
    targets = listOf(
        AppTarget(version = "26.12.01", minSdk = 32),
        AppTarget(
            version = "26.12.02",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 261202903),
            isExperimental = true,
            minSdk = 29,
        ),
        AppTarget(
            version = "26.12.02.r1",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 261202911),
            isExperimental = true,
            minSdk = 24,
        ),
    ),
)

/**
 * KazeXor DEX policy kernel for Zalo.
 *
 * Centralizes high-register-safe Smali emission (`invoke-static/range`, `const/16`), AndroidManifest
 * privacy policy rewriting, structural feed/ad-row discovery, and Room analytics DAO neutralization.
 */
internal object ZaloPolicyKernel {

    private const val ARRAY_LIST_TYPE = "Ljava/util/ArrayList;"
    private const val LIST_TYPE = "Ljava/util/List;"

    data class FeedTimelineUpdateSite(
        val method: MutableMethod,
        val insertionIndex: Int,
        val listRegister: Int,
    )

    data class AdRowInsertionSite(
        val method: MutableMethod,
        val insertionIndex: Int,
        val skipTargetIndex: Int,
        val scratchRegister: Int,
    )

    /** Emits a register-zeroing instruction valid for both low (`v0..v15`) and high (`v16..v255`) registers. */
    fun emitZeroIntRegister(reg: Int): String {
        require(reg in 0..255) { "Register v$reg out of 8-bit Dalvik const/16 range" }
        return if (reg < 16) "const/4 v$reg, 0x0" else "const/16 v$reg, 0x0"
    }

    /**
     * Inserts a high-register-safe 1-arg static filter (`invoke-static/range {vR .. vR}`) transforming
     * an object reference in [reg] in-place before [insertionIndex].
     */
    fun bindSingleObjectFilter(
        method: MutableMethod,
        insertionIndex: Int,
        reg: Int,
        helperClass: String,
        helperMethod: String,
        typeDescriptor: String,
    ) {
        method.addInstructions(
            insertionIndex,
            """
                invoke-static/range {v$reg .. v$reg}, $helperClass->$helperMethod($typeDescriptor)$typeDescriptor
                move-result-object v$reg
            """.trimIndent(),
        )
    }

    /**
     * Inserts a high-register-safe Context-backed boolean gate at [insertionIndex]: when
     * `helperClass->predicateMethod(Context)Z` returns `true`, jumps directly to [skipTarget].
     */
    fun bindContextBooleanSkipGate(
        method: MutableMethod,
        insertionIndex: Int,
        continueTarget: Instruction,
        skipTarget: Instruction,
        scratchReg: Int,
        helperClass: String,
        predicateMethod: String,
        labelPrefix: String,
    ) {
        val showLabel = "${labelPrefix}_keep"
        val skipLabel = "${labelPrefix}_skip"
        method.addInstructionsWithLabels(
            insertionIndex,
            """
                invoke-static {}, $ZALO_MAIN_APP_CLASS->getAppContext()Landroid/content/Context;
                move-result-object v$scratchReg
                invoke-static/range {v$scratchReg .. v$scratchReg}, $helperClass->$predicateMethod(Landroid/content/Context;)Z
                move-result v$scratchReg
                if-eqz v$scratchReg, :$showLabel
                goto :$skipLabel
            """.trimIndent(),
            ExternalLabel(showLabel, continueTarget),
            ExternalLabel(skipLabel, skipTarget),
        )
    }

    /** Removes [permissionsToStrip] from AndroidManifest.xml and upserts [metaData] under `<application>`. */
    fun applyManifestPrivacyPolicy(
        permissionsToStrip: Set<String>,
        metaData: Map<String, String>,
    ) {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            if (permissionsToStrip.isNotEmpty()) {
                val perms = manifest.getElementsByTagName("uses-permission")
                val removable = (0 until perms.length)
                    .mapNotNull { perms.item(it) as? Element }
                    .filter { it.getAttribute("android:name") in permissionsToStrip }
                removable.forEach { it.parentNode?.removeChild(it) }
            }
            if (metaData.isNotEmpty()) {
                val app = manifest.getElementsByTagName("application").item(0) as Element
                val existingMetas = app.getElementsByTagName("meta-data")
                val byName = mutableMapOf<String, Element>()
                for (i in 0 until existingMetas.length) {
                    val el = existingMetas.item(i) as? Element ?: continue
                    byName[el.getAttribute("android:name")] = el
                }
                for ((name, value) in metaData) {
                    val existing = byName[name]
                    if (existing != null) {
                        existing.setAttribute("android:value", value)
                    } else {
                        val el = doc.createElement("meta-data")
                        el.setAttribute("android:name", name)
                        el.setAttribute("android:value", value)
                        app.appendChild(el)
                    }
                }
            }
        }
    }

    /** Neutralizes void sink methods (`return-void`) and 0-arg boolean methods (`false`) on [classDescriptor]. */
    fun neutralizeSinksOnClass(
        classDescriptor: String,
        voidMethods: Set<String>,
        falseBoolMethods: Set<String>,
        patchId: String,
        minExpected: Int,
    ): Int {
        val target = mutableClassDefBy(classDescriptor)
        var count = 0
        for (method in target.methods) {
            if (method.implementation == null) continue
            when {
                method.name in voidMethods && method.returnType == "V" -> {
                    method.addInstructions(0, "return-void")
                    registerTouched(patchId, method)
                    count++
                }
                method.name in falseBoolMethods && method.parameterTypes.isEmpty() && method.returnType == "Z" -> {
                    method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
                    registerTouched(patchId, method)
                    count++
                }
            }
        }
        check(count >= minExpected) {
            "Expected >=$minExpected neutralized sinks on $classDescriptor, patched $count"
        }
        return count
    }

    /**
     * Structurally neutralizes Room `@Insert` transaction methods belonging to [roomDbImplDescriptor]
     * while strictly skipping `@Delete`/`@Update` cleanup methods and R8 horizontally-merged switch dispatchers.
     */
    fun neutralizeRoomAnalyticsInserts(
        roomDbImplDescriptor: String,
        patchId: String,
        minExpected: Int,
    ): Int {
        val analyticsDb = classDefByOrNull(roomDbImplDescriptor) ?: return 0
        val roomDbBase = analyticsDb.superclass?.let { classDefByOrNull(it) }?.superclass
        val daoTypes = analyticsDb.methods
            .filter { m ->
                m.parameterTypes.isEmpty() &&
                    m.returnType.startsWith("L") &&
                    !m.returnType.startsWith("Ljava/") &&
                    !m.returnType.startsWith("Landroid/") &&
                    !m.returnType.startsWith("Landroidx/")
            }
            .map { it.returnType }
            .distinct()

        var patched = 0
        for (daoType in daoTypes) {
            if (classDefByOrNull(daoType) == null) continue
            val daoClass = mutableClassDefBy(daoType)
            for (method in daoClass.methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                if (method.name == "<init>" || method.returnType != "V") continue
                if (insns.any { it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH }) continue
                val referencesDb = insns.any { ins ->
                    (ins as? ReferenceInstruction)?.reference?.toString()?.contains(roomDbImplDescriptor) == true
                }
                val callsEntityInsert = insns.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null &&
                        ref.parameterTypes.size == 1 &&
                        ref.parameterTypes[0].toString() == "Ljava/lang/Object;" &&
                        ref.returnType == "J"
                }
                val commitsTx = insns.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null &&
                        ref.parameterTypes.isEmpty() &&
                        ref.returnType == "V" &&
                        (roomDbBase == null || ref.definingClass == roomDbBase)
                }
                if (!referencesDb || !callsEntityInsert || !commitsTx) continue
                method.addInstructions(0, "return-void")
                registerTouched(patchId, method)
                patched++
            }
        }
        check(patched >= minExpected) {
            "Expected >=$minExpected Room analytics DAO @Insert methods for $roomDbImplDescriptor, patched $patched"
        }
        return patched
    }

    /**
     * Structurally locates synchronized `new ArrayList(list)` feed snapshot stores inside methods
     * operating on [timelineViewDescriptor], supporting both `invoke-direct` and `invoke-direct/range`.
     */
    fun findFeedTimelineListUpdateSites(timelineViewDescriptor: String): List<FeedTimelineUpdateSite> {
        val results = mutableListOf<FeedTimelineUpdateSite>()
        classDefForEach { cls ->
            for (orig in cls.methods) {
                if (orig.accessFlags and AccessFlags.ABSTRACT.value != 0) continue
                val insns = orig.implementation?.instructions?.toList() ?: continue
                for (i in 0 until insns.size - 3) {
                    if (insns[i].opcode != Opcode.NEW_INSTANCE) continue
                    if ((insns[i] as? ReferenceInstruction)?.reference.toString() != ARRAY_LIST_TYPE) continue
                    val initIns = insns[i + 1]
                    if (initIns.opcode != Opcode.INVOKE_DIRECT && initIns.opcode != Opcode.INVOKE_DIRECT_RANGE) continue
                    val initRef = (initIns as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (initRef.definingClass != ARRAY_LIST_TYPE ||
                        initRef.name != "<init>" ||
                        initRef.parameterTypes != listOf("Ljava/util/Collection;")
                    ) continue
                    if (insns[i + 2].opcode != Opcode.IPUT_OBJECT) continue
                    if (((insns[i + 2] as? ReferenceInstruction)?.reference as? FieldReference)?.type != ARRAY_LIST_TYPE) continue
                    if (insns[i + 3].opcode != Opcode.MONITOR_EXIT) continue

                    val listReg = when (initIns) {
                        is FiveRegisterInstruction -> {
                            if (initIns.registerCount != 2) continue
                            initIns.registerD
                        }
                        is RegisterRangeInstruction -> {
                            if (initIns.registerCount != 2) continue
                            initIns.startRegister + 1
                        }
                        else -> continue
                    }

                    val hasTimelineCast = (0 until i).any { k ->
                        insns[k].opcode == Opcode.CHECK_CAST &&
                            (insns[k] as? ReferenceInstruction)?.reference.toString() == timelineViewDescriptor
                    }
                    val hasListCast = (0 until i).any { k ->
                        insns[k].opcode == Opcode.CHECK_CAST &&
                            (insns[k] as? ReferenceInstruction)?.reference.toString() == LIST_TYPE &&
                            (insns[k] as? OneRegisterInstruction)?.registerA == listReg
                    }
                    if (!hasTimelineCast || !hasListCast) continue

                    val mutMethod = mutableClassDefBy(cls).methods.single {
                        it.name == orig.name && it.parameterTypes == orig.parameterTypes && it.returnType == orig.returnType
                    }
                    results += FeedTimelineUpdateSite(mutMethod, i, listReg)
                }
            }
        }
        return results
    }

    /**
     * Structurally locates the Messages row builder constructing an ad row class tagged with [stableAdId]
     * and appending it into an `ArrayList` via `ArrayList.add(int, Object)`.
     */
    fun findAdRowInsertionSites(stableAdId: String): List<AdRowInsertionSite> {
        var rowClass: String? = null
        classDefForEach { cls ->
            if (cls.superclass == "Ljava/lang/Object;" || cls.type == "Ljava/lang/Object;") return@classDefForEach
            val matchesAdId = cls.methods.any { m ->
                m.returnType == "Ljava/lang/String;" &&
                    m.implementation?.instructions?.any { ins ->
                        ins.opcode == Opcode.CONST_STRING &&
                            (ins as? ReferenceInstruction)?.reference.toString() == stableAdId
                    } == true
            }
            if (matchesAdId) {
                check(rowClass == null) { "Multiple ad row classes matched '$stableAdId': $rowClass, ${cls.type}" }
                rowClass = cls.type
            }
        }
        val targetRow = checkNotNull(rowClass) { "Ad row class matching '$stableAdId' not found" }

        val sites = mutableListOf<AdRowInsertionSite>()
        classDefForEach { cls ->
            for (orig in cls.methods) {
                if (orig.accessFlags and AccessFlags.ABSTRACT.value != 0) continue
                if (orig.returnType != "V" || orig.parameterTypes.firstOrNull()?.toString() != ARRAY_LIST_TYPE) continue
                val insns = orig.implementation?.instructions?.toList() ?: continue
                for (i in 0 until insns.size - 5) {
                    if (insns[i].opcode != Opcode.NEW_INSTANCE) continue
                    if ((insns[i] as? ReferenceInstruction)?.reference.toString() != targetRow) continue
                    val ctor = insns[i + 1]
                    if (ctor.opcode != Opcode.INVOKE_DIRECT && ctor.opcode != Opcode.INVOKE_DIRECT_RANGE) continue
                    val ctorRef = (ctor as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ctorRef.definingClass != targetRow || ctorRef.name != "<init>" || ctorRef.parameterTypes.size != 1) continue
                    if (insns[i + 2].opcode != Opcode.ADD_INT_LIT8) continue
                    val addIns = insns[i + 3]
                    if (addIns.opcode != Opcode.INVOKE_VIRTUAL && addIns.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    if ((addIns as? ReferenceInstruction)?.reference.toString() != "Ljava/util/ArrayList;->add(ILjava/lang/Object;)V") continue
                    if (insns[i + 4].opcode != Opcode.MOVE || insns[i + 5].opcode != Opcode.GOTO) continue

                    val scratchReg = (insns[i] as OneRegisterInstruction).registerA
                    val mutMethod = mutableClassDefBy(cls).methods.single {
                        it.name == orig.name && it.parameterTypes == orig.parameterTypes && it.returnType == orig.returnType
                    }
                    sites += AdRowInsertionSite(mutMethod, i, i + 5, scratchReg)
                }
            }
        }
        return sites
    }

    /**
     * Wraps a void instance method [orig] on [cls] in a verifier-safe trampoline that delegates to a
     * `private final` clone (`[copyName]`) first and then executes [postHookSmali] with intact
     * parameter registers (`p0..pN`), preventing ART `VerifyError` when R8 clobbers parameters inside
     * the original method body.
     */
    fun wrapVoidMethodWithPostHook(
        cls: MutableClass,
        orig: MutableMethod,
        copyName: String = "${orig.name}\$zaxorOrig",
        postHookSmali: String,
    ): MutableMethod {
        val origImpl = checkNotNull(orig.implementation) {
            "Cannot wrap abstract method ${orig.definingClass}->${orig.name}"
        }
        val clonedParams = orig.parameters.map { ImmutableMethodParameter(it.type, it.annotations, it.name) }
        val origCopy = ImmutableMethod(
            orig.definingClass,
            copyName,
            clonedParams,
            "V",
            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            orig.annotations,
            orig.hiddenApiRestrictions,
            MutableMethodImplementation(origImpl),
        ).toMutable()
        val paramWords = 1 + orig.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
        val paramDesc = orig.parameterTypes.joinToString("")
        val wrapper = ImmutableMethod(
            orig.definingClass,
            orig.name,
            clonedParams,
            "V",
            orig.accessFlags,
            orig.annotations,
            orig.hiddenApiRestrictions,
            MutableMethodImplementation(paramWords),
        ).toMutable()
        wrapper.addInstructions(
            0,
            """
                invoke-direct/range {p0 .. p${paramWords - 1}}, ${orig.definingClass}->$copyName($paramDesc)V
                $postHookSmali
                return-void
            """.trimIndent(),
        )
        cls.methods.remove(orig)
        cls.methods.add(origCopy)
        cls.methods.add(wrapper)
        return wrapper
    }

    /**
     * Inserts a high-register-safe 1-arg static `int -> int` filter (`invoke-static/range {vR .. vR}`)
     * transforming an `int` in [reg] at [insertionIndex].
     */
    fun bindSingleIntFilter(
        method: MutableMethod,
        insertionIndex: Int,
        reg: Int,
        helperClass: String,
        helperMethod: String,
    ) {
        method.addInstructions(
            insertionIndex,
            """
                invoke-static/range {v$reg .. v$reg}, $helperClass->$helperMethod(I)I
                move-result v$reg
            """.trimIndent(),
        )
    }

    /**
     * Prepends a zero-arg float override gate at index 0 of an `F`-returning method: when
     * `helperClass->predicateMethod()Z` returns `true`, returns IEEE-754 float [overrideValue].
     */
    fun bindFloatOverrideEntry(
        method: MutableMethod,
        helperClass: String,
        predicateMethod: String,
        overrideValue: Float,
        labelName: String,
    ) {
        val impl = checkNotNull(method.implementation) {
            "Cannot bind float override on abstract ${method.definingClass}->${method.name}"
        }
        check(method.returnType == "F") { "Expected float method, got ${method.returnType}" }
        val paramWords = (if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1) +
            method.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
        check(impl.registerCount - paramWords >= 1) {
            "${method.definingClass}->${method.name} lacks free local register v0"
        }
        val bits = java.lang.Float.floatToRawIntBits(overrideValue)
        val constInsn = if ((bits and 0xffff) == 0) {
            "const/high16 v0, 0x${Integer.toHexString(bits)}"
        } else {
            "const v0, 0x${Integer.toHexString(bits)}"
        }
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $helperClass->$predicateMethod()Z
                move-result v0
                if-eqz v0, :$labelName
                $constInsn
                return v0
            """.trimIndent(),
            ExternalLabel(labelName, impl.instructions.first()),
        )
    }

    /**
     * Prepends a zero-arg boolean override gate at index 0 of a `Z`-returning method: when
     * `helperClass->predicateMethod()Z` returns `true`, returns [overrideValue] immediately.
     */
    fun bindBooleanOverrideEntry(
        method: MutableMethod,
        helperClass: String,
        predicateMethod: String,
        overrideValue: Boolean,
        labelName: String,
    ) {
        val impl = checkNotNull(method.implementation) {
            "Cannot bind boolean override on abstract ${method.definingClass}->${method.name}"
        }
        check(method.returnType == "Z") { "Expected boolean method, got ${method.returnType}" }
        check(impl.registerCount >= 1) { "${method.definingClass}->${method.name} has no free local register" }
        val first = impl.instructions.first()
        val lit = if (overrideValue) "0x1" else "0x0"
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $helperClass->$predicateMethod()Z
                move-result v0
                if-eqz v0, :$labelName
                const/4 v0, $lit
                return v0
            """.trimIndent(),
            ExternalLabel(labelName, first),
        )
    }

    /**
     * Inserts an early `return-void` guard at [insertionIndex] using a caller-verified [scratchReg]
     * (`v0..v15`): when `helperClass->predicateMethod()Z` returns `true`, exits immediately.
     */
    fun bindVoidEarlyReturnAt(
        method: MutableMethod,
        insertionIndex: Int,
        scratchReg: Int,
        helperClass: String,
        predicateMethod: String,
        labelName: String,
    ) {
        val impl = checkNotNull(method.implementation) {
            "Cannot bind void early return on abstract ${method.definingClass}->${method.name}"
        }
        check(method.returnType == "V") { "Expected void method, got ${method.returnType}" }
        check(scratchReg in 0..15) { "Scratch register v$scratchReg out of 4-bit invoke/if range" }
        val continueTarget = impl.instructions[insertionIndex]
        method.addInstructionsWithLabels(
            insertionIndex,
            """
                invoke-static {}, $helperClass->$predicateMethod()Z
                move-result v$scratchReg
                if-eqz v$scratchReg, :$labelName
                return-void
            """.trimIndent(),
            ExternalLabel(labelName, continueTarget),
        )
    }

    /**
     * Rewrites every `sget-object` reading [sourceField] inside [method] to read [replacementField]
     * instead, returning the number of rewritten instructions.
     */
    fun redirectStaticObjectFieldReads(
        method: MutableMethod,
        sourceField: FieldReference,
        replacementField: FieldReference,
    ): Int {
        check(sourceField.definingClass == replacementField.definingClass && sourceField.type == replacementField.type) {
            "Incompatible field redirect: $sourceField -> $replacementField"
        }
        val insns = checkNotNull(method.implementation).instructions.toList()
        var replaced = 0
        for (idx in insns.indices) {
            val ins = insns[idx]
            if (ins.opcode != Opcode.SGET_OBJECT) continue
            val ref = (ins as ReferenceInstruction).reference as? FieldReference ?: continue
            if (ref.definingClass == sourceField.definingClass && ref.name == sourceField.name) {
                val reg = (ins as OneRegisterInstruction).registerA
                method.addInstructions(idx, "sget-object v$reg, $replacementField")
                method.removeInstruction(idx + 1)
                replaced++
            }
        }
        return replaced
    }

    /**
     * Structurally finds static `(I, String, Z) -> I` config readers anchored by string constant [key]
     * and zeroes the loaded register right after `move-result` using high-register-safe `const/4`/`const/16`.
     */
    fun zeroStaticIntConfigReaders(key: String, minExpected: Int): List<MutableMethod> {
        val sites = mutableListOf<Pair<MutableMethod, Pair<Int, Int>>>()
        classDefForEach { cls ->
            for (orig in cls.methods) {
                val insns = orig.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    if (insns[i].opcode != Opcode.CONST_STRING) continue
                    val str = ((insns[i] as ReferenceInstruction).reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string
                    if (str != key) continue
                    val window = (i + 1..minOf(i + 8, insns.lastIndex - 1))
                    val invokeIdx = window.firstOrNull { w ->
                        val ref = (insns[w] as? ReferenceInstruction)?.reference as? MethodReference
                        insns[w].opcode == Opcode.INVOKE_STATIC &&
                            ref != null &&
                            ref.returnType == "I" &&
                            ref.parameterTypes.map(CharSequence::toString) == listOf("I", "Ljava/lang/String;", "Z")
                    } ?: continue
                    val moveResult = insns[invokeIdx + 1]
                    if (moveResult.opcode != Opcode.MOVE_RESULT) continue
                    val reg = (moveResult as OneRegisterInstruction).registerA
                    val mutMethod = mutableClassDefBy(cls).methods.single {
                        it.name == orig.name && it.parameterTypes == orig.parameterTypes && it.returnType == orig.returnType
                    }
                    sites += mutMethod to ((invokeIdx + 1) to reg)
                }
            }
        }
        check(sites.size >= minExpected) { "Expected >=$minExpected '$key' config readers, found ${sites.size}" }
        sites.groupBy({ it.first }, { it.second }).forEach { (method, methodSites) ->
            methodSites.sortedByDescending { it.first }.forEach { (moveIdx, reg) ->
                method.addInstructions(moveIdx + 1, emitZeroIntRegister(reg))
            }
        }
        return sites.map { it.first }.distinct()
    }

    /**
     * Returns `true` iff register `v0` is never read before its first write along the entry sequence
     * of [method], guaranteeing `v0` is verifier-safe as a scratch register at instruction index `0`.
     */
    fun isV0UnusedBeforeFirstWrite(method: MutableMethod): Boolean {
        val insns = method.implementation?.instructions?.toList() ?: return false
        for (ins in insns) {
            val readsV0 = when (ins) {
                is FiveRegisterInstruction -> (0 until ins.registerCount).any { idx ->
                    val r = when (idx) {
                        0 -> ins.registerC
                        1 -> ins.registerD
                        2 -> ins.registerE
                        3 -> ins.registerF
                        else -> ins.registerG
                    }
                    r == 0
                }
                is RegisterRangeInstruction -> 0 in ins.startRegister until (ins.startRegister + ins.registerCount)
                is TwoRegisterInstruction -> ins.registerB == 0 || (!ins.opcode.setsRegister() && ins.registerA == 0)
                is OneRegisterInstruction -> !ins.opcode.setsRegister() && ins.registerA == 0
                else -> false
            }
            if (readsV0) return false
            if (ins.opcode.setsRegister() && ins is OneRegisterInstruction && ins.registerA == 0) {
                return true
            }
        }
        return true
    }
}
