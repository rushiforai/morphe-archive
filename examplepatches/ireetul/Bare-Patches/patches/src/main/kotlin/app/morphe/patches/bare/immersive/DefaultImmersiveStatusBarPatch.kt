package app.morphe.patches.bare.immersive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private const val CHROME_TABBED_ACTIVITY = "Lorg/chromium/chrome/browser/ChromeTabbedActivity;"
private const val ACTIVITY_FIELD_NAME = "morpheActivity"
private const val SCHEDULE_METHOD_NAME = "morpheScheduleReapply"

private fun FieldReference.toSmali() = "$definingClass->$name:$type"

private fun MethodReference.toSmali() =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun Opcode.toInvokeMnemonic() =
    if (this == Opcode.INVOKE_INTERFACE) "invoke-interface" else "invoke-virtual"

@Suppress("unused")
val defaultImmersiveStatusBarPatch = patch(
    name = "Hide status bar by default",
    description = "Enables Bare Browser's built-in immersive status bar mode on launch.",
) {
    compatibleWith(
        Compatibility(
            name = "Bare Browser",
            packageName = "org.barebrowser",
        ),
    )

    execute {
        // 1. Resolve ChromeActivity (Liy2;) from ChromeTabbedActivity's superclass.
        val chromeActivityType = classDefBy(CHROME_TABBED_ACTIVITY).superclass
            ?: throw PatchException("ChromeTabbedActivity has no superclass.")
        val chromeActivityClass = mutableClassDefBy(chromeActivityType)

        // 2. Locate ChromeActivity.onWindowFocusChanged(Z)V and extract Ln61;->a:Z + Ln61;->a(Liy2;)V.
        val onFocusMethod = chromeActivityClass.methods.firstOrNull {
            it.name == "onWindowFocusChanged" &&
                it.returnType == "V" &&
                it.parameterTypes == listOf("Z")
        } ?: throw PatchException("onWindowFocusChanged(Z)V not found in $chromeActivityType.")

        val focusInstructions = onFocusMethod.implementation?.instructions
            ?: throw PatchException("onWindowFocusChanged(Z)V has no implementation.")

        var flagField: FieldReference? = null
        var applyMethodRef: MethodReference? = null
        var applyCallIndex = -1

        for (i in focusInstructions.indices) {
            val insn = focusInstructions[i]
            if (insn.opcode != Opcode.SGET_BOOLEAN) continue

            val candidateField = (insn as ReferenceInstruction).reference as FieldReference
            val maxLookahead = minOf(i + 4, focusInstructions.lastIndex)
            for (j in (i + 1)..maxLookahead) {
                val next = focusInstructions[j]
                if (next.opcode != Opcode.INVOKE_STATIC) continue
                val ref = (next as ReferenceInstruction).reference as MethodReference
                if (ref.definingClass == candidateField.definingClass &&
                    ref.returnType == "V" &&
                    ref.parameterTypes == listOf(chromeActivityType)
                ) {
                    flagField = candidateField
                    applyMethodRef = ref
                    applyCallIndex = j
                    break
                }
            }
            if (flagField != null) break
        }

        val immersiveFlag = flagField
            ?: throw PatchException("Immersive flag reference not found in onWindowFocusChanged.")
        val immersiveApplyRef = applyMethodRef
            ?: throw PatchException("Immersive apply method reference not found in onWindowFocusChanged.")

        // 3. Patch Ln61;-><clinit>()V to initialize Ln61;->a = true.
        val immersiveClass = mutableClassDefBy(immersiveFlag.definingClass)
        val clinitMethod = immersiveClass.methods.firstOrNull { it.name == "<clinit>" }
            ?: throw PatchException("<clinit>()V not found in ${immersiveFlag.definingClass}.")

        clinitMethod.addInstructions(
            0,
            """
                const/4 v0, 0x1
                sput-boolean v0, ${immersiveFlag.toSmali()}
            """.trimIndent(),
        )

        // 3b. Inject requestApplyInsets() inside Ln61.a(Liy2;)V before the hide-branch GOTO
        //     to clear stale Recents top insets immediately for quick (<1s) bounces.
        val applyMethod = immersiveClass.methods.firstOrNull {
            it.name == immersiveApplyRef.name &&
                it.returnType == immersiveApplyRef.returnType &&
                it.parameterTypes == immersiveApplyRef.parameterTypes
        } ?: throw PatchException("Immersive apply method ${immersiveApplyRef.toSmali()} not found.")

        val applyInsns = applyMethod.implementation?.instructions
            ?: throw PatchException("${immersiveApplyRef.toSmali()} has no implementation.")

        val weakHashMapGetIndex = applyInsns.indexOfFirst { insn ->
            if (insn.opcode != Opcode.INVOKE_VIRTUAL) return@indexOfFirst false
            val ref = (insn as ReferenceInstruction).reference as? MethodReference
                ?: return@indexOfFirst false
            ref.definingClass == "Ljava/util/WeakHashMap;" &&
                ref.name == "get" &&
                ref.parameterTypes == listOf("Ljava/lang/Object;")
        }
        if (weakHashMapGetIndex < 0) {
            throw PatchException("WeakHashMap.get not found in ${immersiveApplyRef.toSmali()}.")
        }

        val hideBranchGotoIndex = (weakHashMapGetIndex - 1 downTo 0).firstOrNull { idx ->
            applyInsns[idx].opcode == Opcode.GOTO
        } ?: throw PatchException("Immersive hide-branch GOTO not found in ${immersiveApplyRef.toSmali()}.")

        applyMethod.addInstructions(
            hideBranchGotoIndex,
            """
                invoke-virtual { p0 }, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object v1
                if-eqz v1, :skip_reapply_insets
                invoke-virtual { v1 }, Landroid/view/Window;->getDecorView()Landroid/view/View;
                move-result-object v1
                if-eqz v1, :skip_reapply_insets
                invoke-virtual { v1 }, Landroid/view/View;->requestApplyInsets()V
                :skip_reapply_insets
                nop
            """.trimIndent(),
        )

        // 3c. Turn Ln61 into a concrete Runnable and add a 300ms delayed re-apply helper
        //     (mirroring Chromium's Lbr7.onWindowFocusChanged) to outlast Recents exit animations.
        immersiveClass.accessFlags = immersiveClass.accessFlags and AccessFlags.ABSTRACT.value.inv()
        if ("Ljava/lang/Runnable;" !in immersiveClass.interfaces) {
            immersiveClass.interfaces.add("Ljava/lang/Runnable;")
        }

        immersiveClass.fields.add(
            MutableField(
                ImmutableField(
                    immersiveClass.type,
                    ACTIVITY_FIELD_NAME,
                    chromeActivityType,
                    AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
                    null,
                    null,
                    null,
                ),
            ),
        )

        val initMethod = MutableMethod(
            ImmutableMethod(
                immersiveClass.type,
                "<init>",
                listOf(ImmutableMethodParameter(chromeActivityType, null, null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
                null,
                null,
                ImmutableMethodImplementation(
                    2,
                    listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                    null,
                    null,
                ),
            ),
        )
        initMethod.addInstructions(
            0,
            """
                invoke-direct { p0 }, Ljava/lang/Object;-><init>()V
                iput-object p1, p0, ${immersiveClass.type}->$ACTIVITY_FIELD_NAME:$chromeActivityType
            """.trimIndent(),
        )
        immersiveClass.methods.add(initMethod)

        val runMethod = MutableMethod(
            ImmutableMethod(
                immersiveClass.type,
                "run",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                ImmutableMethodImplementation(
                    3,
                    listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                    null,
                    null,
                ),
            ),
        )
        runMethod.addInstructions(
            0,
            """
                sget-boolean v0, ${immersiveFlag.toSmali()}
                if-eqz v0, :skip_delayed_immersive
                iget-object v0, p0, ${immersiveClass.type}->$ACTIVITY_FIELD_NAME:$chromeActivityType
                if-eqz v0, :skip_delayed_immersive
                invoke-virtual { v0 }, Landroid/app/Activity;->isFinishing()Z
                move-result v1
                if-nez v1, :skip_delayed_immersive
                invoke-virtual { v0 }, Landroid/app/Activity;->isDestroyed()Z
                move-result v1
                if-nez v1, :skip_delayed_immersive
                invoke-static { v0 }, ${immersiveApplyRef.toSmali()}
                :skip_delayed_immersive
                nop
            """.trimIndent(),
        )
        immersiveClass.methods.add(runMethod)

        val scheduleMethod = MutableMethod(
            ImmutableMethod(
                immersiveClass.type,
                SCHEDULE_METHOD_NAME,
                listOf(ImmutableMethodParameter(chromeActivityType, null, null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(
                    5,
                    listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                    null,
                    null,
                ),
            ),
        )
        scheduleMethod.addInstructions(
            0,
            """
                invoke-virtual { p0 }, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object v0
                if-eqz v0, :skip_schedule
                invoke-virtual { v0 }, Landroid/view/Window;->getDecorView()Landroid/view/View;
                move-result-object v0
                if-eqz v0, :skip_schedule
                new-instance v1, ${immersiveClass.type}
                invoke-direct { v1, p0 }, ${immersiveClass.type}-><init>($chromeActivityType)V
                const-wide/16 v2, 0x12c
                invoke-virtual { v0, v1, v2, v3 }, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z
                :skip_schedule
                nop
            """.trimIndent(),
        )
        immersiveClass.methods.add(scheduleMethod)

        // Schedule the 300ms re-apply right after the immediate Ln61.a(this) call in onWindowFocusChanged.
        onFocusMethod.addInstructions(
            applyCallIndex + 1,
            "invoke-static { p0 }, ${immersiveClass.type}->$SCHEDULE_METHOD_NAME($chromeActivityType)V",
        )

        // 4. Scan ChromeActivity's menu toggle (:cond_d35) for the fullscreen-exit observer wiring.
        var getHolderMethod: MethodReference? = null
        var hostField: FieldReference? = null
        var observerSetField: FieldReference? = null
        var observerType: String? = null
        var observerInit: MethodReference? = null
        var observerActivityField: FieldReference? = null
        var addObserverMethod: MethodReference? = null
        var addObserverOpcode: Opcode = Opcode.INVOKE_VIRTUAL

        for (method in chromeActivityClass.methods) {
            val insns = method.implementation?.instructions ?: continue
            val sputIdx = insns.indexOfFirst {
                it.opcode == Opcode.SPUT_BOOLEAN &&
                    (it as ReferenceInstruction).reference == immersiveFlag
            }
            if (sputIdx == -1) continue

            // Backward scan: invoke-virtual {this}, s2() -> iget-object M
            for (k in (sputIdx - 1) downTo maxOf(0, sputIdx - 8)) {
                val insn = insns[k]
                if (hostField == null && insn.opcode == Opcode.IGET_OBJECT) {
                    hostField = (insn as ReferenceInstruction).reference as FieldReference
                } else if (hostField != null && getHolderMethod == null && insn.opcode == Opcode.INVOKE_VIRTUAL) {
                    val ref = (insn as ReferenceInstruction).reference as MethodReference
                    if (ref.definingClass == chromeActivityType &&
                        ref.parameterTypes.isEmpty() &&
                        ref.returnType == hostField.definingClass
                    ) {
                        getHolderMethod = ref
                        break
                    }
                }
            }

            // Forward scan: sget-object Set -> new-instance Lm61 -> invoke-direct <init> -> iput-object -> invoke c()
            for (k in (sputIdx + 1)..minOf(insns.lastIndex, sputIdx + 16)) {
                val insn = insns[k]
                when (insn.opcode) {
                    Opcode.SGET_OBJECT -> if (observerSetField == null) {
                        val ref = (insn as ReferenceInstruction).reference as FieldReference
                        if (ref.definingClass == immersiveFlag.definingClass && ref.type == "Ljava/util/Set;") {
                            observerSetField = ref
                        }
                    }
                    Opcode.NEW_INSTANCE -> if (observerType == null) {
                        observerType = ((insn as ReferenceInstruction).reference as TypeReference).type
                    }
                    Opcode.INVOKE_DIRECT -> if (observerType != null && observerInit == null) {
                        val ref = (insn as ReferenceInstruction).reference as MethodReference
                        if (ref.name == "<init>" && ref.parameterTypes.isEmpty()) {
                            observerInit = ref
                        }
                    }
                    Opcode.IPUT_OBJECT -> if (observerType != null && observerActivityField == null) {
                        val ref = (insn as ReferenceInstruction).reference as FieldReference
                        if (ref.definingClass == observerType && ref.type == chromeActivityType) {
                            observerActivityField = ref
                        }
                    }
                    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_INTERFACE ->
                        if (hostField != null && observerActivityField != null && addObserverMethod == null) {
                            val ref = (insn as ReferenceInstruction).reference as MethodReference
                            if (ref.definingClass == hostField.type && ref.parameterTypes.size == 1) {
                                addObserverMethod = ref
                                addObserverOpcode = insn.opcode
                                break
                            }
                        }
                    else -> Unit
                }
            }
            break
        }

        // 5. Inspect s2() to extract the underlying supplier field (Liy2;->L0) and Supplier.get(),
        //    so we bypass s2()'s IllegalStateException throw when called early in onWindowFocusChanged.
        var holderSupplierField: FieldReference? = null
        var supplierGetMethod: MethodReference? = null
        var supplierGetOpcode: Opcode = Opcode.INVOKE_INTERFACE

        val holderGetter = getHolderMethod
        if (holderGetter != null) {
            val s2Method = chromeActivityClass.methods.firstOrNull {
                it.name == holderGetter.name &&
                    it.returnType == holderGetter.returnType &&
                    it.parameterTypes == holderGetter.parameterTypes
            }
            val s2Insns = s2Method?.implementation?.instructions.orEmpty()
            for (insn in s2Insns) {
                if (holderSupplierField == null && insn.opcode == Opcode.IGET_OBJECT) {
                    val ref = (insn as ReferenceInstruction).reference as FieldReference
                    if (ref.definingClass == chromeActivityType) {
                        holderSupplierField = ref
                    }
                } else if (holderSupplierField != null &&
                    supplierGetMethod == null &&
                    (insn.opcode == Opcode.INVOKE_INTERFACE || insn.opcode == Opcode.INVOKE_VIRTUAL)
                ) {
                    val ref = (insn as ReferenceInstruction).reference as MethodReference
                    if (ref.parameterTypes.isEmpty()) {
                        supplierGetMethod = ref
                        supplierGetOpcode = insn.opcode
                        break
                    }
                }
            }
        }

                // 6. Attach observer safely before Lm61.a(this) inside `if (hasFocus && Lm61.a)`.
        //    Use v1/v2 so v0 (const/4 v0, 0x1) is never clobbered across branches.
        val registerCount = onFocusMethod.implementation?.registerCount ?: 0
        if (registerCount >= 5 &&
            holderGetter != null &&
            holderSupplierField != null &&
            supplierGetMethod != null &&
            hostField != null &&
            observerSetField != null &&
            observerType != null &&
            observerInit != null &&
            observerActivityField != null &&
            addObserverMethod != null
        ) {
            val castLine = if (supplierGetMethod.returnType != holderGetter.returnType) {
                "check-cast v1, ${holderGetter.returnType}"
            } else {
                ""
            }

            onFocusMethod.addInstructions(
                applyCallIndex,
                """
                    iget-object v1, p0, ${holderSupplierField.toSmali()}
                    if-eqz v1, :skip_immersive_observer
                    ${supplierGetOpcode.toInvokeMnemonic()} { v1 }, ${supplierGetMethod.toSmali()}
                    move-result-object v1
                    if-eqz v1, :skip_immersive_observer
                    $castLine
                    iget-object v1, v1, ${hostField.toSmali()}
                    if-eqz v1, :skip_immersive_observer
                    sget-object v2, ${observerSetField.toSmali()}
                    invoke-interface { v2, v1 }, Ljava/util/Set;->add(Ljava/lang/Object;)Z
                    move-result v2
                    if-eqz v2, :skip_immersive_observer
                    new-instance v2, $observerType
                    invoke-direct { v2 }, ${observerInit.toSmali()}
                    iput-object p0, v2, ${observerActivityField.toSmali()}
                    ${addObserverOpcode.toInvokeMnemonic()} { v1, v2 }, ${addObserverMethod.toSmali()}
                    :skip_immersive_observer
                    nop
                """.trimIndent(),
            )
        }
    }
}
