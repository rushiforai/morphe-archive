package patches.soundcloud

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val DYNAMIC_THEME_MANAGER = "Lnl/johninnl/soundcloud/DynamicCoverThemeManager;"
private const val COVER_PALETTE_TRACKER = "Lnl/johninnl/soundcloud/CoverPaletteTracker;"

private const val COMPOSER = "Landroidx/compose/runtime/Composer;"
private const val STATE = "Landroidx/compose/runtime/State;"
private const val MUTABLE_STATE = "Landroidx/compose/runtime/MutableState;"
private const val MUTABLE_LONG_STATE = "Landroidx/compose/runtime/MutableLongState;"
private const val MUTATION_POLICY = "Landroidx/compose/runtime/SnapshotMutationPolicy;"
private const val COMPOSE_COLOR = "Landroidx/compose/ui/graphics/Color;"
private const val COLOR_RESOURCES_KT = "Landroidx/compose/ui/res/ColorResources_androidKt;"
private const val MATERIAL_THEME = "Landroidx/compose/material/MaterialTheme;"
private const val MATERIAL_COLORS = "Landroidx/compose/material/Colors;"
private const val SOUNDCLOUD_THEME_KT = "Lcom/soundcloud/android/ui/components/compose/ThemeKt;"
private const val SOUNDCLOUD_COLORS = "Lcom/soundcloud/android/ui/components/compose/Colors;"

private data class SdkHookTarget(
    val owner: String,
    val name: String,
    val params: List<String>,
    val returnType: String,
    val replacementRef: ImmutableMethodReference,
)

private data class ResolvedMethod(
    val owner: String,
    val name: String,
    val isInterface: Boolean,
) {
    val invokeOp: String get() = if (isInterface) "invoke-interface" else "invoke-virtual"
}

private val PALETTE_SDK_HOOKS = listOf(
    SdkHookTarget(
        owner = "Landroid/media/session/MediaSession;",
        name = "setMetadata",
        params = listOf("Landroid/media/MediaMetadata;"),
        returnType = "V",
        replacementRef = ImmutableMethodReference(
            COVER_PALETTE_TRACKER,
            "onSetMediaMetadata",
            listOf("Landroid/media/session/MediaSession;", "Landroid/media/MediaMetadata;"),
            "V",
        ),
    ),
    SdkHookTarget(
        owner = "Landroid/app/Notification\$Builder;",
        name = "setLargeIcon",
        params = listOf("Landroid/graphics/Bitmap;"),
        returnType = "Landroid/app/Notification\$Builder;",
        replacementRef = ImmutableMethodReference(
            COVER_PALETTE_TRACKER,
            "onSetLargeIcon",
            listOf("Landroid/app/Notification\$Builder;", "Landroid/graphics/Bitmap;"),
            "Landroid/app/Notification\$Builder;",
        ),
    ),
    SdkHookTarget(
        owner = "Landroid/app/Notification\$Builder;",
        name = "setLargeIcon",
        params = listOf("Landroid/graphics/drawable/Icon;"),
        returnType = "Landroid/app/Notification\$Builder;",
        replacementRef = ImmutableMethodReference(
            COVER_PALETTE_TRACKER,
            "onSetLargeIconIcon",
            listOf("Landroid/app/Notification\$Builder;", "Landroid/graphics/drawable/Icon;"),
            "Landroid/app/Notification\$Builder;",
        ),
    ),
)

private fun MutableClass.replaceStaticStub(
    name: String,
    params: List<String>,
    returnType: String,
    registerCount: Int,
    bodySmali: String,
) {
    val existing = methods.firstOrNull {
        it.name == name && it.parameters.map { p -> p.type } == params && it.returnType == returnType
    } ?: throw PatchException("Stub method $type->$name(${params.joinToString("")})$returnType not found.")
    val immutableParams = existing.parameters.map { ImmutableMethodParameter(it.type, it.annotations, it.name) }
    methods.remove(existing)

    val rebuilt = ImmutableMethod(
        type,
        name,
        immutableParams,
        returnType,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(registerCount),
    ).toMutable()
    rebuilt.addInstructions(0, bodySmali.trimIndent())
    methods.add(rebuilt)
}

private fun BytecodePatchContext.buildInheritanceMap(): Map<String, Pair<String?, List<String>>> {
    val map = HashMap<String, Pair<String?, List<String>>>()
    classDefForEach { cls ->
        map[cls.type] = cls.superclass to cls.interfaces.toList()
    }
    return map
}

private fun implementsOrExtends(
    type: String,
    target: String,
    inheritance: Map<String, Pair<String?, List<String>>>,
): Boolean {
    val stack = ArrayDeque<String>()
    val visited = HashSet<String>()
    stack.add(type)
    while (stack.isNotEmpty()) {
        val cur = stack.removeLast()
        if (!visited.add(cur)) continue
        if (cur == target) return true
        val entry = inheritance[cur] ?: continue
        entry.first?.let { stack.add(it) }
        for (iface in entry.second) stack.add(iface)
    }
    return false
}

private fun BytecodePatchContext.findMethodInHierarchy(
    startType: String,
    inheritance: Map<String, Pair<String?, List<String>>>,
    preferred: (owner: String, method: Method) -> Boolean,
    fallback: (owner: String, method: Method) -> Boolean,
): ResolvedMethod? {
    val orderedTypes = ArrayList<String>()
    val queue = ArrayDeque<String>()
    val visited = HashSet<String>()
    queue.add(startType)
    while (queue.isNotEmpty()) {
        val cur = queue.removeFirst()
        if (!visited.add(cur)) continue
        orderedTypes.add(cur)
        val entry = inheritance[cur] ?: continue
        entry.first?.let { if (it != "Ljava/lang/Object;") queue.add(it) }
        for (iface in entry.second) queue.add(iface)
    }

    for (owner in orderedTypes) {
        val cls = mutableClassDefByOrNull(owner) ?: continue
        val m = cls.methods.firstOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && preferred(owner, it) }
        if (m != null) {
            return ResolvedMethod(owner, m.name, AccessFlags.INTERFACE.isSet(cls.accessFlags))
        }
    }
    for (owner in orderedTypes) {
        val cls = mutableClassDefByOrNull(owner) ?: continue
        val m = cls.methods.firstOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && fallback(owner, it) }
        if (m != null) {
            return ResolvedMethod(owner, m.name, AccessFlags.INTERFACE.isSet(cls.accessFlags))
        }
    }
    return null
}

private fun BytecodePatchContext.wireComposeInteropStubs(
    managerClass: MutableClass,
    inheritance: Map<String, Pair<String?, List<String>>>,
) {
    if (mutableClassDefByOrNull(MUTABLE_STATE) == null) {
        throw PatchException("Compose class $MUTABLE_STATE not found.")
    }

    val getValueMethod = findMethodInHierarchy(
        startType = MUTABLE_STATE,
        inheritance = inheritance,
        preferred = { _, m ->
            m.name == "getValue" && m.parameters.isEmpty() && m.returnType == "Ljava/lang/Object;"
        },
        fallback = { owner, m ->
            owner == STATE && m.parameters.isEmpty() && m.returnType == "Ljava/lang/Object;"
        },
    ) ?: findMethodInHierarchy(
        startType = MUTABLE_STATE,
        inheritance = inheritance,
        preferred = { _, m ->
            m.parameters.isEmpty()
                && m.returnType == "Ljava/lang/Object;"
                && m.name != "component1"
                && m.name != "toString"
                && m.name != "clone"
        },
        fallback = { _, m ->
            m.parameters.isEmpty() && m.returnType == "Ljava/lang/Object;" && m.name != "toString"
        },
    ) ?: throw PatchException("Could not find MutableState/State.getValue().")

    val setValueMethod = findMethodInHierarchy(
        startType = MUTABLE_STATE,
        inheritance = inheritance,
        preferred = { _, m ->
            m.name == "setValue"
                && m.parameters.size == 1
                && m.parameters[0].type == "Ljava/lang/Object;"
                && m.returnType == "V"
        },
        fallback = { _, m ->
            m.parameters.size == 1
                && m.parameters[0].type == "Ljava/lang/Object;"
                && m.returnType == "V"
        },
    ) ?: throw PatchException("Could not find MutableState.setValue(Object).")

    managerClass.replaceStaticStub(
        name = "isMutableState",
        params = listOf("Ljava/lang/Object;"),
        returnType = "Z",
        registerCount = 2,
        bodySmali = """
            instance-of v0, p0, $MUTABLE_STATE
            return v0
        """,
    )
    managerClass.replaceStaticStub(
        name = "readMutableState",
        params = listOf("Ljava/lang/Object;"),
        returnType = "Ljava/lang/Object;",
        registerCount = 2,
        bodySmali = """
            check-cast p0, $MUTABLE_STATE
            ${getValueMethod.invokeOp} {p0}, ${getValueMethod.owner}->${getValueMethod.name}()Ljava/lang/Object;
            move-result-object v0
            return-object v0
        """,
    )
    managerClass.replaceStaticStub(
        name = "writeMutableState",
        params = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
        returnType = "V",
        registerCount = 2,
        bodySmali = """
            check-cast p0, $MUTABLE_STATE
            ${setValueMethod.invokeOp} {p0, p1}, ${setValueMethod.owner}->${setValueMethod.name}(Ljava/lang/Object;)V
            return-void
        """,
    )

    val colorCls = mutableClassDefByOrNull(COMPOSE_COLOR)
        ?: throw PatchException("Compose class $COMPOSE_COLOR not found.")
    val boxMethod = colorCls.methods.firstOrNull {
        it.name == "box-impl" && AccessFlags.STATIC.isSet(it.accessFlags)
            && it.parameters.size == 1 && it.parameters[0].type == "J" && it.returnType == COMPOSE_COLOR
    } ?: colorCls.methods.firstOrNull {
        AccessFlags.STATIC.isSet(it.accessFlags)
            && it.parameters.size == 1 && it.parameters[0].type == "J" && it.returnType == COMPOSE_COLOR
    } ?: throw PatchException("Could not find Color.box-impl(J).")

    val unboxMethod = colorCls.methods.firstOrNull {
        it.name == "unbox-impl" && !AccessFlags.STATIC.isSet(it.accessFlags)
            && it.parameters.isEmpty() && it.returnType == "J"
    } ?: colorCls.methods.firstOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags)
            && it.parameters.isEmpty() && it.returnType == "J"
    }
    val colorValueField = if (unboxMethod == null) {
        colorCls.fields.firstOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "J" }
            ?: throw PatchException("Could not find Color.unbox-impl() or backing long field.")
    } else null

    managerClass.replaceStaticStub(
        name = "boxComposeColor",
        params = listOf("J"),
        returnType = "Ljava/lang/Object;",
        registerCount = 3,
        bodySmali = """
            invoke-static {p0, p1}, $COMPOSE_COLOR->${boxMethod.name}(J)$COMPOSE_COLOR
            move-result-object v0
            return-object v0
        """,
    )
    val unboxReadInsn = if (unboxMethod != null) {
        """
            invoke-virtual {p0}, $COMPOSE_COLOR->${unboxMethod.name}()J
            move-result-wide v0
        """
    } else {
        "iget-wide v0, p0, $COMPOSE_COLOR->${colorValueField!!.name}:J"
    }
    managerClass.replaceStaticStub(
        name = "unboxComposeColor",
        params = listOf("Ljava/lang/Object;"),
        returnType = "J",
        registerCount = 4,
        bodySmali = """
            instance-of v0, p0, $COMPOSE_COLOR
            if-eqz v0, :not_color
            check-cast p0, $COMPOSE_COLOR
            ${unboxReadInsn.trimIndent()}
            return-wide v0
            :not_color
            const-wide/16 v0, -0x1
            return-wide v0
        """,
    )

    if (mutableClassDefByOrNull(MUTABLE_LONG_STATE) != null) {
        val getLong = findMethodInHierarchy(
            startType = MUTABLE_LONG_STATE,
            inheritance = inheritance,
            preferred = { _, m ->
                m.name == "getLongValue" && m.parameters.isEmpty() && m.returnType == "J"
            },
            fallback = { _, m ->
                m.parameters.isEmpty() && m.returnType == "J"
            },
        )
        val setLong = findMethodInHierarchy(
            startType = MUTABLE_LONG_STATE,
            inheritance = inheritance,
            preferred = { _, m ->
                m.name == "setLongValue"
                    && m.parameters.size == 1
                    && m.parameters[0].type == "J"
                    && m.returnType == "V"
            },
            fallback = { _, m ->
                m.parameters.size == 1
                    && m.parameters[0].type == "J"
                    && m.returnType == "V"
            },
        )

        var longFactory: Pair<String, String>? = null
        var longCtorClass: String? = null
        classDefForEach { cls ->
            if (!cls.type.startsWith("Landroidx/compose/runtime/")) return@classDefForEach
            if (longFactory == null) {
                val m = cls.methods.firstOrNull {
                    AccessFlags.PUBLIC.isSet(it.accessFlags)
                        && AccessFlags.STATIC.isSet(it.accessFlags)
                        && it.parameters.size == 1
                        && it.parameters[0].type == "J"
                        && it.returnType == MUTABLE_LONG_STATE
                }
                if (m != null) longFactory = cls.type to m.name
            }
            if (longCtorClass == null
                && !AccessFlags.ABSTRACT.isSet(cls.accessFlags)
                && !AccessFlags.INTERFACE.isSet(cls.accessFlags)
                && implementsOrExtends(cls.type, MUTABLE_LONG_STATE, inheritance)
            ) {
                val ctor = cls.methods.firstOrNull {
                    it.name == "<init>"
                        && AccessFlags.PUBLIC.isSet(it.accessFlags)
                        && it.parameters.size == 1
                        && it.parameters[0].type == "J"
                }
                if (ctor != null) longCtorClass = cls.type
            }
        }

        if (getLong != null && setLong != null && (longFactory != null || longCtorClass != null)) {
            val createBody = if (longFactory != null) {
                val (owner, name) = longFactory!!
                """
                    invoke-static {p0, p1}, $owner->$name(J)$MUTABLE_LONG_STATE
                    move-result-object v0
                    return-object v0
                """
            } else {
                val impl = longCtorClass!!
                """
                    new-instance v0, $impl
                    invoke-direct {v0, p0, p1}, $impl-><init>(J)V
                    return-object v0
                """
            }
            managerClass.replaceStaticStub("createComposeColorState", listOf("J"), "Ljava/lang/Object;", 4, createBody)
            managerClass.replaceStaticStub(
                "readComposeColorState",
                listOf("Ljava/lang/Object;"),
                "J",
                4,
                """
                    check-cast p0, $MUTABLE_LONG_STATE
                    ${getLong.invokeOp} {p0}, ${getLong.owner}->${getLong.name}()J
                    move-result-wide v0
                    return-wide v0
                """,
            )
            managerClass.replaceStaticStub(
                "writeComposeColorState",
                listOf("Ljava/lang/Object;", "J"),
                "V",
                4,
                """
                    check-cast p0, $MUTABLE_LONG_STATE
                    ${setLong.invokeOp} {p0, p1, p2}, ${setLong.owner}->${setLong.name}(J)V
                    return-void
                """,
            )
            return
        }
    }

    var policyGetter: Pair<String, String>? = null
    var policyScore = -1
    var stateFactory: Pair<String, String>? = null
    var stateCtorClass: String? = null

    classDefForEach { cls ->
        if (!cls.type.startsWith("Landroidx/compose/runtime/")) return@classDefForEach
        for (m in cls.methods) {
            if (AccessFlags.PUBLIC.isSet(m.accessFlags) && AccessFlags.STATIC.isSet(m.accessFlags)) {
                if (m.parameters.isEmpty() && m.returnType == MUTATION_POLICY) {
                    val lower = m.name.lowercase()
                    val score = when {
                        lower.contains("structural") -> 3
                        m.implementation?.instructions?.any { insn ->
                            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                            ref.name == "areEqual" || ref.name == "equals"
                        } == true -> 2
                        else -> 1
                    }
                    if (score > policyScore) {
                        policyScore = score
                        policyGetter = cls.type to m.name
                    }
                }
                if (stateFactory == null
                    && m.parameters.size == 2
                    && m.parameters[0].type == "Ljava/lang/Object;"
                    && m.parameters[1].type == MUTATION_POLICY
                    && m.returnType == MUTABLE_STATE
                ) {
                    stateFactory = cls.type to m.name
                }
            }
        }
        if (stateCtorClass == null
            && !AccessFlags.ABSTRACT.isSet(cls.accessFlags)
            && !AccessFlags.INTERFACE.isSet(cls.accessFlags)
            && implementsOrExtends(cls.type, MUTABLE_STATE, inheritance)
        ) {
            val ctor = cls.methods.firstOrNull {
                it.name == "<init>"
                    && AccessFlags.PUBLIC.isSet(it.accessFlags)
                    && it.parameters.size == 2
                    && it.parameters[0].type == "Ljava/lang/Object;"
                    && it.parameters[1].type == MUTATION_POLICY
            }
            if (ctor != null) stateCtorClass = cls.type
        }
    }

    val (policyOwner, policyName) = policyGetter
        ?: throw PatchException("Could not find SnapshotMutationPolicy getter in Compose runtime.")

    if (stateFactory != null) {
        val (factoryOwner, factoryName) = stateFactory!!
        managerClass.replaceStaticStub(
            "createComposeColorState",
            listOf("J"),
            "Ljava/lang/Object;",
            4,
            """
                invoke-static {p0, p1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
                move-result-object v0
                invoke-static {}, $policyOwner->$policyName()$MUTATION_POLICY
                move-result-object v1
                invoke-static {v0, v1}, $factoryOwner->$factoryName(Ljava/lang/Object;$MUTATION_POLICY)$MUTABLE_STATE
                move-result-object v0
                return-object v0
            """,
        )
    } else if (stateCtorClass != null) {
        val impl = stateCtorClass!!
        managerClass.replaceStaticStub(
            "createComposeColorState",
            listOf("J"),
            "Ljava/lang/Object;",
            5,
            """
                invoke-static {p0, p1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
                move-result-object v0
                invoke-static {}, $policyOwner->$policyName()$MUTATION_POLICY
                move-result-object v1
                new-instance v2, $impl
                invoke-direct {v2, v0, v1}, $impl-><init>(Ljava/lang/Object;$MUTATION_POLICY)V
                return-object v2
            """,
        )
    } else {
        throw PatchException("Could not find MutableState factory or constructor in Compose runtime.")
    }

    managerClass.replaceStaticStub(
        "readComposeColorState",
        listOf("Ljava/lang/Object;"),
        "J",
        4,
        """
            check-cast p0, $MUTABLE_STATE
            ${getValueMethod.invokeOp} {p0}, ${getValueMethod.owner}->${getValueMethod.name}()Ljava/lang/Object;
            move-result-object v0
            check-cast v0, Ljava/lang/Long;
            invoke-virtual {v0}, Ljava/lang/Long;->longValue()J
            move-result-wide v0
            return-wide v0
        """,
    )
    managerClass.replaceStaticStub(
        "writeComposeColorState",
        listOf("Ljava/lang/Object;", "J"),
        "V",
        4,
        """
            check-cast p0, $MUTABLE_STATE
            invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
            move-result-object v0
            ${setValueMethod.invokeOp} {p0, v0}, ${setValueMethod.owner}->${setValueMethod.name}(Ljava/lang/Object;)V
            return-void
        """,
    )
}

private fun BytecodePatchContext.replaceStaticCallsGlobal(
    owner: String,
    name: String,
    params: List<String>,
    returnType: String,
    replacementRef: ImmutableMethodReference,
    skipClass: (String) -> Boolean,
): Int {
    val targetTypes = ArrayList<String>()
    classDefForEach { cls ->
        val type = cls.type
        if (skipClass(type)) return@classDefForEach
        var hit = false
        for (method in cls.methods) {
            val impl = method.implementation ?: continue
            for (insn in impl.instructions) {
                val op = insn.opcode
                if (op != Opcode.INVOKE_STATIC && op != Opcode.INVOKE_STATIC_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass == owner
                    && ref.name == name
                    && ref.returnType == returnType
                    && ref.parameterTypes == params
                ) {
                    hit = true
                    break
                }
            }
            if (hit) break
        }
        if (hit) targetTypes.add(type)
    }

    var count = 0
    for (type in targetTypes) {
        val mutableCls = mutableClassDefByOrNull(type) ?: continue
        for (method in mutableCls.methods) {
            if (method.implementation == null) continue
            val insns = method.instructions.toList()
            val replacements = ArrayList<Pair<Int, BuilderInstruction>>()
            for ((idx, insn) in insns.withIndex()) {
                val op = insn.opcode
                if (op != Opcode.INVOKE_STATIC && op != Opcode.INVOKE_STATIC_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass != owner
                    || ref.name != name
                    || ref.returnType != returnType
                    || ref.parameterTypes != params
                ) continue

                val newInsn: BuilderInstruction = if (op == Opcode.INVOKE_STATIC) {
                    val five = insn as? FiveRegisterInstruction ?: continue
                    BuilderInstruction35c(
                        Opcode.INVOKE_STATIC,
                        five.registerCount,
                        five.registerC,
                        five.registerD,
                        five.registerE,
                        five.registerF,
                        five.registerG,
                        replacementRef,
                    )
                } else {
                    val range = insn as? RegisterRangeInstruction ?: continue
                    BuilderInstruction3rc(
                        Opcode.INVOKE_STATIC_RANGE,
                        range.startRegister,
                        range.registerCount,
                        replacementRef,
                    )
                }
                replacements.add(idx to newInsn)
            }
            for ((idx, newInsn) in replacements) {
                method.replaceInstruction(idx, newInsn)
                count++
            }
        }
    }
    return count
}

private fun BytecodePatchContext.hookComposeColorResources() {
    val cls = mutableClassDefByOrNull(COLOR_RESOURCES_KT)
        ?: throw PatchException("Could not find $COLOR_RESOURCES_KT.")
    val params = listOf("I", COMPOSER, "I")
    val orig = cls.methods.firstOrNull {
        it.name == "colorResource"
            && AccessFlags.STATIC.isSet(it.accessFlags)
            && it.returnType == "J"
            && it.parameters.map { p -> p.type } == params
    } ?: throw PatchException("Could not find ColorResources_androidKt.colorResource(I, Composer, I)J.")

    val wrapperName = "morpheColorResource"
    if (cls.methods.none { it.name == wrapperName }) {
        val wrapper = ImmutableMethod(
            COLOR_RESOURCES_KT,
            wrapperName,
            listOf(
                ImmutableMethodParameter("I", null, null),
                ImmutableMethodParameter(COMPOSER, null, null),
                ImmutableMethodParameter("I", null, null),
            ),
            "J",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(5),
        ).toMutable()
        wrapper.addInstructions(
            0,
            """
                invoke-static {p0, p1, p2}, $COLOR_RESOURCES_KT->${orig.name}(I${COMPOSER}I)J
                move-result-wide v0
                invoke-static {p0, v0, v1}, $DYNAMIC_THEME_MANAGER->filterComposeResourceColor(IJ)J
                move-result-wide v0
                return-wide v0
            """.trimIndent(),
        )
        cls.methods.add(wrapper)
    }

    val replacementRef = ImmutableMethodReference(COLOR_RESOURCES_KT, wrapperName, params, "J")
    val replaced = replaceStaticCallsGlobal(
        owner = COLOR_RESOURCES_KT,
        name = orig.name,
        params = params,
        returnType = "J",
        replacementRef = replacementRef,
        skipClass = { type ->
            type == COLOR_RESOURCES_KT
                || type.startsWith("Lnl/johninnl/soundcloud/")
                || type.startsWith("Landroid/")
        },
    )
    if (replaced == 0) {
        throw PatchException("No call sites found for ColorResources_androidKt.colorResource.")
    }
}

private fun BytecodePatchContext.hookMaterialThemeColors() {
    val cls = mutableClassDefByOrNull(MATERIAL_THEME)
        ?: throw PatchException("Could not find $MATERIAL_THEME.")
    val params = listOf(COMPOSER)
    val orig = cls.methods.firstOrNull {
        AccessFlags.PUBLIC.isSet(it.accessFlags)
            && AccessFlags.STATIC.isSet(it.accessFlags)
            && it.returnType == MATERIAL_COLORS
            && it.parameters.map { p -> p.type } == params
    } ?: throw PatchException("Could not find MaterialTheme.getColors(Composer)Colors.")

    val wrapperName = "morpheGetColors"
    if (cls.methods.none { it.name == wrapperName }) {
        val wrapper = ImmutableMethod(
            MATERIAL_THEME,
            wrapperName,
            listOf(ImmutableMethodParameter(COMPOSER, null, null)),
            MATERIAL_COLORS,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable()
        wrapper.addInstructions(
            0,
            """
                invoke-static {p0}, $MATERIAL_THEME->${orig.name}($COMPOSER)$MATERIAL_COLORS
                move-result-object v0
                invoke-static {v0}, $DYNAMIC_THEME_MANAGER->onMaterialColors(Ljava/lang/Object;)V
                return-object v0
            """.trimIndent(),
        )
        cls.methods.add(wrapper)
    }

    val replacementRef = ImmutableMethodReference(MATERIAL_THEME, wrapperName, params, MATERIAL_COLORS)
    replaceStaticCallsGlobal(
        owner = MATERIAL_THEME,
        name = orig.name,
        params = params,
        returnType = MATERIAL_COLORS,
        replacementRef = replacementRef,
        skipClass = { type ->
            type == MATERIAL_THEME
                || type.startsWith("Lnl/johninnl/soundcloud/")
                || type.startsWith("Landroid/")
        },
    )
}

private fun BytecodePatchContext.hookSoundCloudThemeKt() {
    val themeKt = mutableClassDefByOrNull(SOUNDCLOUD_THEME_KT)
        ?: throw PatchException("Could not find $SOUNDCLOUD_THEME_KT.")
    val themeMethod = themeKt.methods.firstOrNull { m ->
        AccessFlags.STATIC.isSet(m.accessFlags)
            && m.returnType == "V"
            && m.parameters.map { p -> p.type } == listOf("J", "Lkotlin/jvm/functions/Function2;", COMPOSER, "I", "I")
            && m.implementation != null
    } ?: throw PatchException("Could not find SoundCloud ThemeKt entry composable.")

    val insns = themeMethod.instructions.toList()
    val colorsSurfaceIdx = insns.indexOfFirst { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@indexOfFirst false
        ref.definingClass == SOUNDCLOUD_COLORS
            && ref.returnType == "J"
            && ref.parameterTypes == listOf(COMPOSER)
    }
    if (colorsSurfaceIdx < 0) {
        throw PatchException("Could not find Colors surface getter call inside ThemeKt.")
    }

    val endDefaultsIdx = ((colorsSurfaceIdx + 1) until insns.size).firstOrNull { i ->
        val insn = insns[i]
        val op = insn.opcode
        if (op != Opcode.INVOKE_INTERFACE && op != Opcode.INVOKE_INTERFACE_RANGE) return@firstOrNull false
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstOrNull false
        ref.definingClass == COMPOSER && ref.returnType == "V" && ref.parameterTypes.isEmpty()
    } ?: throw PatchException("Could not find Composer.endDefaults() inside ThemeKt.")

    themeMethod.addInstructions(
        endDefaultsIdx + 1,
        """
            invoke-static/range { p0 .. p1 }, $DYNAMIC_THEME_MANAGER->resolveComposeSurfaceColor(J)J
            move-result-wide p0
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.hookSoundCloudToolbars() {
    val toolbarClasses = listOf(
        "Lcom/soundcloud/android/ui/components/toolbars/NavigationToolbar;",
        "Lcom/soundcloud/android/ui/components/toolbars/CollapsingAppBar;",
    )
    for (clsType in toolbarClasses) {
        val cls = mutableClassDefByOrNull(clsType) ?: continue
        cls.methods.filter {
            it.name == "<init>"
                && !AccessFlags.STATIC.isSet(it.accessFlags)
                && it.implementation != null
        }.forEach { ctor ->
            val retIndices = ctor.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
                .sortedDescending()
            for (retIdx in retIndices) {
                ctor.replaceInstruction(
                    retIdx,
                    "invoke-static/range { p0 .. p0 }, $DYNAMIC_THEME_MANAGER->onToolbarCreated(Landroid/view/View;)V",
                )
                ctor.addInstructions(retIdx + 1, "return-void")
            }
        }
    }
}

private fun BytecodePatchContext.hookDialogShow() {
    val owners = setOf(
        "Landroid/app/Dialog;",
        "Lcom/google/android/material/bottomsheet/BottomSheetDialog;",
    )
    val replacementRef = ImmutableMethodReference(
        DYNAMIC_THEME_MANAGER,
        "onDialogShow",
        listOf("Landroid/app/Dialog;"),
        "V",
    )

    val targetTypes = ArrayList<String>()
    classDefForEach { cls ->
        val type = cls.type
        if (type.startsWith("Lnl/johninnl/soundcloud/") || type.startsWith("Landroid/")) return@classDefForEach
        val hit = cls.methods.any { m ->
            m.implementation?.instructions?.any { insn ->
                val op = insn.opcode
                if (op != Opcode.INVOKE_VIRTUAL && op != Opcode.INVOKE_VIRTUAL_RANGE) return@any false
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                ref.definingClass in owners && ref.name == "show" && ref.returnType == "V" && ref.parameterTypes.isEmpty()
            } == true
        }
        if (hit) targetTypes.add(type)
    }

    for (type in targetTypes) {
        val mutableCls = mutableClassDefByOrNull(type) ?: continue
        for (method in mutableCls.methods) {
            if (method.implementation == null) continue
            val insns = method.instructions.toList()
            val replacements = ArrayList<Pair<Int, BuilderInstruction>>()
            for ((idx, insn) in insns.withIndex()) {
                val op = insn.opcode
                if (op != Opcode.INVOKE_VIRTUAL && op != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass !in owners || ref.name != "show" || ref.returnType != "V" || ref.parameterTypes.isNotEmpty()) {
                    continue
                }
                val newInsn: BuilderInstruction = if (op == Opcode.INVOKE_VIRTUAL) {
                    val five = insn as? FiveRegisterInstruction ?: continue
                    BuilderInstruction35c(
                        Opcode.INVOKE_STATIC,
                        five.registerCount,
                        five.registerC,
                        five.registerD,
                        five.registerE,
                        five.registerF,
                        five.registerG,
                        replacementRef,
                    )
                } else {
                    val range = insn as? RegisterRangeInstruction ?: continue
                    BuilderInstruction3rc(
                        Opcode.INVOKE_STATIC_RANGE,
                        range.startRegister,
                        range.registerCount,
                        replacementRef,
                    )
                }
                replacements.add(idx to newInsn)
            }
            for ((idx, newInsn) in replacements) {
                method.replaceInstruction(idx, newInsn)
            }
        }
    }
}

private fun BytecodePatchContext.hookApplicationOnCreate(inheritance: Map<String, Pair<String?, List<String>>>) {
    val knownRoots = setOf(
        "Landroid/app/Application;",
        "Landroidx/multidex/MultiDexApplication;",
        "Lcom/google/android/play/core/splitcompat/SplitCompatApplication;",
    )
    val targets = ArrayList<String>()
    classDefForEach { cls ->
        val type = cls.type
        if (type.startsWith("Lnl/johninnl/soundcloud/")
            || type.startsWith("Landroid/")
            || type.startsWith("Landroidx/")
            || type.startsWith("Lcom/google/")
        ) return@classDefForEach

        if (knownRoots.none { root -> implementsOrExtends(type, root, inheritance) }) return@classDefForEach

        val hasOnCreate = cls.methods.any { m ->
            m.name == "onCreate"
                && m.parameters.isEmpty()
                && m.returnType == "V"
                && !AccessFlags.STATIC.isSet(m.accessFlags)
                && m.implementation != null
        }
        if (hasOnCreate) targets.add(type)
    }

    var hooked = 0
    for (type in targets) {
        val mutable = mutableClassDefByOrNull(type) ?: continue
        val onCreate = mutable.methods.firstOrNull { m ->
            m.name == "onCreate"
                && m.parameters.isEmpty()
                && m.returnType == "V"
                && !AccessFlags.STATIC.isSet(m.accessFlags)
                && m.implementation != null
        } ?: continue
        onCreate.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $DYNAMIC_THEME_MANAGER->init(Landroid/app/Application;)V",
        )
        hooked++
    }
    if (hooked == 0) {
        throw PatchException("Could not locate Application.onCreate() to initialize DynamicCoverThemeManager.")
    }
}

private fun BytecodePatchContext.hookPaletteSdkCalls() {
    val targetClassTypes = ArrayList<String>()
    var alreadyHooked = false

    classDefForEach { cls ->
        val type = cls.type
        if (type.startsWith("Lnl/johninnl/soundcloud/")) return@classDefForEach
        if (type.startsWith("Landroidx/")) return@classDefForEach
        if (type.startsWith("Landroid/") && !type.startsWith("Landroid/support/v4/media/")) return@classDefForEach

        var classNeedsPatch = false
        for (method in cls.methods) {
            val impl = method.implementation ?: continue
            for (insn in impl.instructions) {
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass == COVER_PALETTE_TRACKER && ref.name == "onSetMediaMetadata") {
                    alreadyHooked = true
                }
                val op = insn.opcode
                if (op != Opcode.INVOKE_VIRTUAL && op != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val matches = PALETTE_SDK_HOOKS.any { hook ->
                    ref.definingClass == hook.owner
                        && ref.name == hook.name
                        && ref.returnType == hook.returnType
                        && ref.parameterTypes == hook.params
                }
                if (matches) {
                    classNeedsPatch = true
                    break
                }
            }
            if (classNeedsPatch) break
        }
        if (classNeedsPatch) targetClassTypes.add(type)
    }

    var replacedCount = 0
    for (type in targetTypesCopy(targetClassTypes)) {
        val mutableClass = mutableClassDefByOrNull(type) ?: continue
        for (method in mutableClass.methods) {
            if (method.implementation == null) continue
            val insns = method.instructions.toList()
            val replacements = ArrayList<Pair<Int, BuilderInstruction>>()

            for ((idx, insn) in insns.withIndex()) {
                val op = insn.opcode
                if (op != Opcode.INVOKE_VIRTUAL && op != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                val hook = PALETTE_SDK_HOOKS.firstOrNull { h ->
                    ref.definingClass == h.owner
                        && ref.name == h.name
                        && ref.returnType == h.returnType
                        && ref.parameterTypes == h.params
                } ?: continue

                val newInsn: BuilderInstruction = if (op == Opcode.INVOKE_VIRTUAL) {
                    val five = insn as? FiveRegisterInstruction ?: continue
                    BuilderInstruction35c(
                        Opcode.INVOKE_STATIC,
                        five.registerCount,
                        five.registerC,
                        five.registerD,
                        five.registerE,
                        five.registerF,
                        five.registerG,
                        hook.replacementRef,
                    )
                } else {
                    val range = insn as? RegisterRangeInstruction ?: continue
                    BuilderInstruction3rc(
                        Opcode.INVOKE_STATIC_RANGE,
                        range.startRegister,
                        range.registerCount,
                        hook.replacementRef,
                    )
                }
                replacements.add(idx to newInsn)
            }

            for ((idx, newInsn) in replacements) {
                method.replaceInstruction(idx, newInsn)
                replacedCount++
            }
        }
    }

    if (replacedCount == 0 && !alreadyHooked) {
        throw PatchException("Could not hook MediaSession.setMetadata or Notification.Builder.setLargeIcon.")
    }
}

private fun targetTypesCopy(src: List<String>): List<String> = src

@Suppress("unused")
val dynamicCoverThemePatch = bytecodePatch(
    name = "Dynamic cover theme",
    description = "Dynamically themes SoundCloud's Compose design system, tab headers, tablet RailTabBar, track menus, dividers, scrims, and window-space gradients smoothly from the playing track's cover art.",
    default = false,
) {
    compatibleWith(soundcloud)
    category(INTERFACE)
    dependsOn(originalInput)
    extendWith("extensions/soundcloud.mpe")

    val gradientStyleOption = stringOption(
        key = "gradientStyle",
        default = "full",
        values = mapOf(
            "Full gradient" to "full",
            "AMOLED fade (black bottom)" to "amoled",
            "Subtle tint" to "subtle",
        ),
        title = "Gradient style",
        description = "Controls how strongly the cover art colors tint dark theme surfaces and gradients.",
        required = true,
    ) { it != null && it in setOf("full", "amoled", "subtle") }

    val transitionSpeedOption = stringOption(
        key = "transitionSpeed",
        default = "650",
        values = mapOf(
            "Fast (350 ms)" to "350",
            "Smooth (650 ms)" to "650",
            "Slow (1100 ms)" to "1100",
        ),
        title = "Transition speed",
        description = "Duration of the smooth color crossfade when switching tracks.",
        required = true,
    ) {
        val ms = it?.trim()?.toIntOrNull()
        ms != null && ms in 100..3000
    }

    val tintLightModeOption = booleanOption(
        key = "tintLightMode",
        default = true,
        title = "Tint light theme",
        description = "Apply soft pastel cover tints when SoundCloud uses the light theme.",
    )

    val waitForPlaybackOption = booleanOption(
        key = "waitForPlayback",
        default = true,
        title = "Keep default theme until playback",
        description = "Wait until the first track plays before fading from the default or AMOLED background into the cover colors.",
    )

    execute {
        val style = gradientStyleOption.value?.trim()?.takeIf { it in setOf("full", "amoled", "subtle") } ?: "full"
        val transitionMs = transitionSpeedOption.value?.trim()?.toIntOrNull()?.coerceIn(100, 3000) ?: 650
        val tintLight = tintLightModeOption.value ?: true
        val waitForPlayback = waitForPlaybackOption.value ?: true

        val inheritance = buildInheritanceMap()
        val managerClass = mutableClassDefBy(DYNAMIC_THEME_MANAGER)

        managerClass.replaceStaticStub("isEnabled", emptyList(), "Z", 1, "const/4 v0, 0x1\nreturn v0")
        managerClass.replaceStaticStub("getGradientStyle", emptyList(), "Ljava/lang/String;", 1, "const-string v0, \"$style\"\nreturn-object v0")
        managerClass.replaceStaticStub("getTransitionMs", emptyList(), "I", 1, "const v0, $transitionMs\nreturn v0")
        managerClass.replaceStaticStub("shouldTintLightTheme", emptyList(), "Z", 1, "const/4 v0, ${if (tintLight) "0x1" else "0x0"}\nreturn v0")
        managerClass.replaceStaticStub("shouldWaitForPlayback", emptyList(), "Z", 1, "const/4 v0, ${if (waitForPlayback) "0x1" else "0x0"}\nreturn v0")

        wireComposeInteropStubs(managerClass, inheritance)
        hookComposeColorResources()
        hookMaterialThemeColors()
        hookSoundCloudThemeKt()
        hookSoundCloudToolbars()
        hookDialogShow()
        hookPaletteSdkCalls()
        hookApplicationOnCreate(inheritance)
    }
}