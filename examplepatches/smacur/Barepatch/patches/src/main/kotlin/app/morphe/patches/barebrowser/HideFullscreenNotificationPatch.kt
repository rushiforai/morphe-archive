package app.morphe.patches.barebrowser

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal object ExclusiveAccessBubbleShowFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/ui/ExclusiveAccessBubble;",
    name = "show",
    returnType = "V",
    parameters = emptyList(),
)

internal object ExclusiveAccessBubbleUpdateFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/ui/ExclusiveAccessBubble;",
    name = "update",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

internal object SnackbarManagerShowFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("Snackbar.Shown", "Snackbar.QueueDepthAtInsertion"),
)

internal object HideFsControllerResolveFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("D", "D", "D", "I"),
    strings = listOf(
        "const v=bp.v;if(!v)return null;const st=v.style;st.setProperty('transition','scale %dms ease-out, translate %dms ease-out','important');if(%f<=1.001&&Math.abs(%f)<0.5&&Math.abs(%f)<0.5){st.setProperty('scale','1','important');bp.move(st,0,0,1);}else{st.setProperty('scale','%f','important');bp.move(st,%f,%f,%f);}return true;",
    ),
)

internal object HideFsPlayerViewResolveFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("D"),
    strings = listOf("%d:%02d:%02d", "%d:%02d"),
)

@Suppress("unused")
val hideFullscreenNotificationPatch = bytecodePatch(
    name = "Hide fullscreen notification",
    description = "Hides the fullscreen exit bubble and all snackbars (e.g. tab closed) while in fullscreen mode.",
    default = false,
) {
    execute {
        runCatching {
            ExclusiveAccessBubbleShowFingerprint.method.addInstructions(0, "return-void")
        }
        runCatching {
            ExclusiveAccessBubbleUpdateFingerprint.method.addInstructions(0, "return-void")
        }

        val snackbarClass = SnackbarManagerShowFingerprint.classDef
        val snackbarType = snackbarClass.type
        val showSnackbarMethod = SnackbarManagerShowFingerprint.method

        val activityField = snackbarClass.fields.firstOrNull {
            (it.accessFlags and AccessFlags.STATIC.value) == 0 && (
                it.type == "Landroidx/fragment/app/FragmentActivity;" ||
                    it.type == "Landroid/app/Activity;" ||
                    it.type == "Landroidx/appcompat/app/AppCompatActivity;"
                )
        } ?: error("HideFsNotif: nie znaleziono pola Activity w $snackbarType")

        val handlerField = snackbarClass.fields.firstOrNull {
            (it.accessFlags and AccessFlags.STATIC.value) == 0 &&
                it.type == "Landroid/os/Handler;"
        }

        val controllerClass = HideFsControllerResolveFingerprint.classDef
        val controllerType = controllerClass.type
        val weakMapField = controllerClass.fields.firstOrNull {
            it.type == "Ljava/util/WeakHashMap;" &&
                (it.accessFlags and AccessFlags.STATIC.value) != 0
        } ?: error("HideFsNotif: nie znaleziono statycznego weakMapField w $controllerType")

        val playerViewType = HideFsPlayerViewResolveFingerprint.classDef.type
        val playerViewField = controllerClass.fields.firstOrNull {
            (it.accessFlags and AccessFlags.STATIC.value) == 0 && it.type == playerViewType
        } ?: error("HideFsNotif: nie znaleziono playerViewField ($playerViewType) w $controllerType")

        val controllerTabField = controllerClass.fields.firstOrNull {
            (it.accessFlags and AccessFlags.STATIC.value) == 0 &&
                it.type == "Lorg/chromium/chrome/browser/tab/Tab;"
        }

        // 1. Wykryj updateView()V wywoływane bezpośrednio z showSnackbar(Snackbar)
        val updateViewFromShow = showSnackbarMethod.instructions.firstNotNullOfOrNull { insn ->
            if (insn.opcode == Opcode.INVOKE_VIRTUAL ||
                insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE ||
                insn.opcode == Opcode.INVOKE_DIRECT ||
                insn.opcode == Opcode.INVOKE_DIRECT_RANGE
            ) {
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                if (ref != null &&
                    ref.definingClass == snackbarType &&
                    ref.parameterTypes.isEmpty() &&
                    ref.returnType == "V"
                ) {
                    snackbarClass.methods.firstOrNull { m ->
                        (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                            m.name == ref.name &&
                            m.parameterTypes.isEmpty() &&
                            m.returnType == "V"
                    }
                } else {
                    null
                }
            } else {
                null
            }
        }

        val updateViewMethod = updateViewFromShow ?: snackbarClass.methods.firstOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.name != "<init>" &&
                m.parameterTypes.isEmpty() &&
                m.returnType == "V" &&
                m.implementation?.instructions?.any { insn ->
                    (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                            ref.definingClass == "Landroid/os/Handler;" && ref.name == "postDelayed"
                        } == true
                } == true
        }

        // 2. Wykryj pole kolekcji snackbarów (mSnackbars) z wywołania mSnackbars.add(snackbar)
        val snackbarModelType = showSnackbarMethod.parameterTypes.firstOrNull()?.toString()
        val snackbarCollectionField = if (snackbarModelType != null) {
            val collectionTypes = showSnackbarMethod.instructions.mapNotNull { insn ->
                if (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref != null &&
                        ref.definingClass != snackbarType &&
                        !ref.definingClass.startsWith("Ljava/") &&
                        !ref.definingClass.startsWith("Landroid/") &&
                        ref.parameterTypes.size == 1 &&
                        ref.parameterTypes[0].toString() == snackbarModelType
                    ) {
                        ref.definingClass
                    } else {
                        null
                    }
                } else {
                    null
                }
            }.toSet()
            snackbarClass.fields.firstOrNull {
                (it.accessFlags and AccessFlags.STATIC.value) == 0 && it.type in collectionTypes
            }
        } else {
            null
        }

        // 3. Wykryj dismissAllSnackbars()V (czyści mSnackbars i woła updateView bez ruszania flagi foreground)
        val dismissAllMethod = if (snackbarCollectionField != null && updateViewMethod != null) {
            snackbarClass.methods.firstOrNull { m ->
                (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                    m.name != "<init>" &&
                    m.name != updateViewMethod.name &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType == "V" &&
                    m.implementation?.instructions?.toList()?.let { insns ->
                        val writesBoolField = insns.any { insn ->
                            insn.opcode == Opcode.IPUT_BOOLEAN &&
                                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass == snackbarType
                        }
                        val callsCollectionClear = insns.any { insn ->
                            (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                                    ref.definingClass == snackbarCollectionField.type &&
                                        ref.parameterTypes.isEmpty() &&
                                        ref.returnType == "V"
                                } == true
                        }
                        val callsUpdateView = insns.any { insn ->
                            (insn.opcode == Opcode.INVOKE_VIRTUAL ||
                                insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE ||
                                insn.opcode == Opcode.INVOKE_DIRECT ||
                                insn.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                                    ref.definingClass == snackbarType &&
                                        ref.name == updateViewMethod.name &&
                                        ref.parameterTypes.isEmpty() &&
                                        ref.returnType == "V"
                                } == true
                        }
                        !writesBoolField && callsCollectionClear && callsUpdateView && insns.size <= 25
                    } == true
            }
        } else {
            null
        }

        // 4. Wykryj pole SnackbarView i metodę dismiss()V
        val instanceFieldTypes = snackbarClass.fields
            .filter { (it.accessFlags and AccessFlags.STATIC.value) == 0 }
            .associateBy { it.type }

        var snackbarViewFieldName: String? = null
        var snackbarViewType: String? = null
        var snackbarViewDismissName: String? = null

        val methodsToScanForView = buildList {
            if (updateViewMethod != null) add(updateViewMethod)
            addAll(snackbarClass.methods.filter { it != updateViewMethod })
        }

        for (method in methodsToScanForView) {
            val insns = method.implementation?.instructions?.toList() ?: continue
            for (i in insns.indices) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val mRef = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (mRef.parameterTypes.isNotEmpty() || mRef.returnType != "V") continue
                val field = instanceFieldTypes[mRef.definingClass] ?: continue
                if (field.type == snackbarCollectionField?.type) continue
                if (mRef.definingClass.startsWith("Landroid/") || mRef.definingClass.startsWith("Ljava/")) continue

                val nulledAfter = (i + 1..minOf(i + 8, insns.lastIndex)).any { j ->
                    val next = insns[j]
                    next.opcode == Opcode.IPUT_OBJECT &&
                        ((next as? ReferenceInstruction)?.reference as? FieldReference)?.let { fRef ->
                            fRef.definingClass == snackbarType &&
                                fRef.name == field.name &&
                                fRef.type == field.type
                        } == true
                }
                if (nulledAfter) {
                    snackbarViewFieldName = field.name
                    snackbarViewType = field.type
                    snackbarViewDismissName = mRef.name
                    break
                }
            }
            if (snackbarViewFieldName != null) break
        }

        // 5. Wykryj pole mHideRunnable przekazywane do Handler.removeCallbacks(Runnable)
        var hideRunnableFieldName: String? = null
        var hideRunnableFieldType: String? = null
        if (handlerField != null) {
            for (method in methodsToScanForView) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val mRef = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (mRef.definingClass == "Landroid/os/Handler;" &&
                        mRef.name == "removeCallbacks" &&
                        mRef.parameterTypes.size == 1 &&
                        mRef.parameterTypes[0].toString() == "Ljava/lang/Runnable;"
                    ) {
                        val runnableReg = when (insn) {
                            is FiveRegisterInstruction -> insn.registerD
                            is RegisterRangeInstruction -> insn.startRegister + 1
                            else -> -1
                        }
                        if (runnableReg < 0) continue
                        for (j in (i - 1) downTo maxOf(0, i - 6)) {
                            val prev = insns[j]
                            if (prev is OneRegisterInstruction && prev.opcode.setsRegister() && prev.registerA == runnableReg) {
                                if (prev.opcode == Opcode.IGET_OBJECT) {
                                    val fRef = (prev as? ReferenceInstruction)?.reference as? FieldReference
                                    if (fRef != null && fRef.definingClass == snackbarType) {
                                        hideRunnableFieldName = fRef.name
                                        hideRunnableFieldType = fRef.type
                                    }
                                }
                                break
                            }
                        }
                    }
                    if (hideRunnableFieldName != null) break
                }
                if (hideRunnableFieldName != null) break
            }
        }

        // 6. Dodaj pola stanu na SnackbarManager
        snackbarClass.fields.add(
            ImmutableField(
                snackbarType,
                "isBareFullscreen",
                "Z",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                null,
            ).toMutable(),
        )
        snackbarClass.fields.add(
            ImmutableField(
                snackbarType,
                "fsOffGraceUntilMs",
                "J",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                null,
            ).toMutable(),
        )
        snackbarClass.fields.add(
            ImmutableField(
                snackbarType,
                "allSnackbarManagers",
                "Ljava/util/WeakHashMap;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                null,
            ).toMutable(),
        )

        val registerManagerMethod = ImmutableMethod(
            snackbarType,
            "registerManager",
            listOf(ImmutableMethodParameter(snackbarType, null, "mgr")),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(4, emptyList(), null, null),
        ).toMutable()

        registerManagerMethod.addInstructions(
            0,
            """
                if-eqz p0, :end_reg
                sget-object v0, $snackbarType->allSnackbarManagers:Ljava/util/WeakHashMap;
                if-nez v0, :have_map
                new-instance v0, Ljava/util/WeakHashMap;
                invoke-direct { v0 }, Ljava/util/WeakHashMap;-><init>()V
                sput-object v0, $snackbarType->allSnackbarManagers:Ljava/util/WeakHashMap;
                :have_map
                sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-virtual { v0, p0, v1 }, Ljava/util/WeakHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                :end_reg
                return-void
            """.trimIndent(),
        )

        val removeCallbacksSmali = if (handlerField != null && hideRunnableFieldName != null && hideRunnableFieldType != null) {
            """
                iget-object v0, p0, $snackbarType->${handlerField.name}:Landroid/os/Handler;
                if-eqz v0, :skip_cb
                iget-object v1, p0, $snackbarType->$hideRunnableFieldName:$hideRunnableFieldType
                if-eqz v1, :skip_cb
                invoke-virtual { v0, v1 }, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V
                :skip_cb
            """.trimIndent()
        } else {
            ""
        }

        val dismissViewSmali = if (snackbarViewFieldName != null && snackbarViewType != null && snackbarViewDismissName != null) {
            """
                iget-object v0, p0, $snackbarType->$snackbarViewFieldName:$snackbarViewType
                if-eqz v0, :skip_view
                invoke-virtual { v0 }, $snackbarViewType->$snackbarViewDismissName()V
                const/4 v0, 0x0
                iput-object v0, p0, $snackbarType->$snackbarViewFieldName:$snackbarViewType
                :skip_view
            """.trimIndent()
        } else {
            ""
        }

        val dismissViewOnlyMethod = ImmutableMethod(
            snackbarType,
            "dismissViewOnly",
            listOf(ImmutableMethodParameter(snackbarType, null, "mgr")),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(4, emptyList(), null, null),
        ).toMutable()

        dismissViewOnlyMethod.addInstructions(
            0,
            """
                if-eqz p0, :end_dismiss_view
                $removeCallbacksSmali
                $dismissViewSmali
                :end_dismiss_view
                return-void
            """.trimIndent(),
        )

        val callDismissAllSmali = if (dismissAllMethod != null) {
            "invoke-virtual { v1 }, $snackbarType->${dismissAllMethod.name}()V"
        } else {
            ""
        }

        val setFsOnMethod = ImmutableMethod(
            snackbarType,
            "setBareFullscreenOn",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(4, emptyList(), null, null),
        ).toMutable()

        setFsOnMethod.addInstructions(
            0,
            """
                const/4 v0, 0x1
                sput-boolean v0, $snackbarType->isBareFullscreen:Z
                const-wide/16 v0, 0x0
                sput-wide v0, $snackbarType->fsOffGraceUntilMs:J
                sget-object v0, $snackbarType->allSnackbarManagers:Ljava/util/WeakHashMap;
                if-eqz v0, :end_fs_on
                new-instance v1, Ljava/util/ArrayList;
                invoke-virtual { v0 }, Ljava/util/WeakHashMap;->keySet()Ljava/util/Set;
                move-result-object v0
                invoke-direct { v1, v0 }, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V
                invoke-virtual { v1 }, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;
                move-result-object v0
                :loop_mgr
                invoke-interface { v0 }, Ljava/util/Iterator;->hasNext()Z
                move-result v1
                if-eqz v1, :end_fs_on
                invoke-interface { v0 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v1
                check-cast v1, $snackbarType
                if-eqz v1, :loop_mgr
                $callDismissAllSmali
                invoke-static { v1 }, $snackbarType->dismissViewOnly($snackbarType)V
                goto :loop_mgr
                :end_fs_on
                return-void
            """.trimIndent(),
        )

        val setFsOffMethod = ImmutableMethod(
            snackbarType,
            "setBareFullscreenOff",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(4, emptyList(), null, null),
        ).toMutable()

        setFsOffMethod.addInstructions(
            0,
            """
                const/4 v0, 0x0
                sput-boolean v0, $snackbarType->isBareFullscreen:Z
                invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
                move-result-wide v0
                const-wide/16 v2, 0x258
                add-long/2addr v0, v2
                sput-wide v0, $snackbarType->fsOffGraceUntilMs:J
                return-void
            """.trimIndent(),
        )

        val onExitFsTabMethod = ImmutableMethod(
            snackbarType,
            "onExitFullscreenTab",
            listOf(
                ImmutableMethodParameter(controllerType, null, "ctrl"),
                ImmutableMethodParameter("Lorg/chromium/chrome/browser/tab/Tab;", null, "tab"),
            ),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(4, emptyList(), null, null),
        ).toMutable()

        if (controllerTabField != null) {
            onExitFsTabMethod.addInstructions(
                0,
                """
                    if-eqz p0, :do_off
                    iget-object v0, p0, $controllerType->${controllerTabField.name}:Lorg/chromium/chrome/browser/tab/Tab;
                    if-eqz v0, :do_off
                    if-eq v0, p1, :do_off
                    return-void
                    :do_off
                    invoke-static {}, $snackbarType->setBareFullscreenOff()V
                    return-void
                """.trimIndent(),
            )
        } else {
            onExitFsTabMethod.addInstructions(
                0,
                """
                    invoke-static {}, $snackbarType->setBareFullscreenOff()V
                    return-void
                """.trimIndent(),
            )
        }

        val shouldBlockMethod = ImmutableMethod(
            snackbarType,
            "shouldBlockSnackbar",
            listOf(ImmutableMethodParameter("Landroid/app/Activity;", null, "activity")),
            "Z",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(6, emptyList(), null, null),
        ).toMutable()

        shouldBlockMethod.addInstructions(
            0,
            """
                sget-boolean v0, $snackbarType->isBareFullscreen:Z
                if-nez v0, :ret_true
                sget-wide v0, $snackbarType->fsOffGraceUntilMs:J
                const-wide/16 v2, 0x0
                cmp-long v4, v0, v2
                if-lez v4, :check_activity
                invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
                move-result-wide v2
                cmp-long v4, v2, v0
                if-gez v4, :check_activity
                :ret_true
                const/4 v0, 0x1
                return v0
                :check_activity
                if-eqz p0, :ret_false
                sget-object v0, $controllerType->${weakMapField.name}:Ljava/util/WeakHashMap;
                if-eqz v0, :check_insets
                invoke-virtual { v0, p0 }, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :check_insets
                check-cast v0, $controllerType
                iget-object v0, v0, $controllerType->${playerViewField.name}:$playerViewType
                if-eqz v0, :check_insets
                goto :ret_true
                :check_insets
                sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                const/16 v1, 0x1e
                if-lt v0, v1, :check_legacy
                invoke-virtual { p0 }, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object v0
                if-eqz v0, :ret_false
                invoke-virtual { v0 }, Landroid/view/Window;->getDecorView()Landroid/view/View;
                move-result-object v0
                if-eqz v0, :ret_false
                invoke-virtual { v0 }, Landroid/view/View;->getRootWindowInsets()Landroid/view/WindowInsets;
                move-result-object v0
                if-eqz v0, :check_legacy
                const/4 v1, 0x1
                invoke-virtual { v0, v1 }, Landroid/view/WindowInsets;->isVisible(I)Z
                move-result v0
                if-nez v0, :check_legacy
                goto :ret_true
                :check_legacy
                invoke-virtual { p0 }, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object v0
                if-eqz v0, :ret_false
                invoke-virtual { v0 }, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager${'$'}LayoutParams;
                move-result-object v1
                if-eqz v1, :ret_false
                iget v1, v1, Landroid/view/WindowManager${'$'}LayoutParams;->flags:I
                and-int/lit16 v1, v1, 0x400
                if-eqz v1, :ret_false
                goto :ret_true
                :ret_false
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        val guardMethod = ImmutableMethod(
            snackbarType,
            "onSnackbarGuard",
            listOf(ImmutableMethodParameter(snackbarType, null, "mgr")),
            "Z",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(4, emptyList(), null, null),
        ).toMutable()

        guardMethod.addInstructions(
            0,
            """
                invoke-static { p0 }, $snackbarType->registerManager($snackbarType)V
                iget-object v0, p0, ${activityField.definingClass}->${activityField.name}:${activityField.type}
                invoke-static { v0 }, $snackbarType->shouldBlockSnackbar(Landroid/app/Activity;)Z
                move-result v0
                if-eqz v0, :allow_sb
                invoke-static { p0 }, $snackbarType->dismissViewOnly($snackbarType)V
                const/4 v0, 0x1
                return v0
                :allow_sb
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        snackbarClass.methods.add(registerManagerMethod)
        snackbarClass.methods.add(dismissViewOnlyMethod)
        snackbarClass.methods.add(setFsOnMethod)
        snackbarClass.methods.add(setFsOffMethod)
        snackbarClass.methods.add(onExitFsTabMethod)
        snackbarClass.methods.add(shouldBlockMethod)
        snackbarClass.methods.add(guardMethod)

        // 7. Rejestruj każdą instancję SnackbarManager przy tworzeniu (<init>)
        for (ctor in snackbarClass.methods.filter { it.name == "<init>" }) {
            val impl = ctor.implementation ?: continue
            val paramRegs = 1 + ctor.parameterTypes.sumOf {
                if (it.toString() == "J" || it.toString() == "D") 2 else 1
            }
            val p0Reg = impl.registerCount - paramRegs
            val p0Written = impl.instructions.any { insn ->
                insn.opcode.setsRegister() && insn is OneRegisterInstruction && insn.registerA == p0Reg
            }
            if (!p0Written) {
                val returnIndices = ctor.instructions
                    .withIndex()
                    .filter { it.value.opcode == Opcode.RETURN_VOID }
                    .map { it.index }
                    .asReversed()
                for (index in returnIndices) {
                    ctor.addInstructions(
                        index,
                        """
                            invoke-static/range { p0 .. p0 }, $snackbarType->registerManager($snackbarType)V
                        """.trimIndent(),
                    )
                }
            }
        }

        // 8. Podepnij kontroler BarePlayera (wejście i wyjście z pełnego ekranu)
        controllerClass.methods.firstOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.size == 2 &&
                method.parameterTypes[0].toString() == "Lorg/chromium/chrome/browser/tab/Tab;" &&
                method.parameterTypes[1].toString() == "Lorg/chromium/chrome/browser/fullscreen/FullscreenOptions;"
        }?.addInstructions(
            0,
            "invoke-static {}, $snackbarType->setBareFullscreenOn()V",
        )

        controllerClass.methods.firstOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == "Lorg/chromium/chrome/browser/tab/Tab;"
        }?.addInstructions(
            0,
            "invoke-static/range { p0 .. p1 }, $snackbarType->onExitFullscreenTab(${controllerType}Lorg/chromium/chrome/browser/tab/Tab;)V",
        )

        // 9. Podepnij strażnika do showSnackbar() ORAZ updateView()
        showSnackbarMethod.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $snackbarType->onSnackbarGuard($snackbarType)Z
                move-result v0
                if-eqz v0, :continue_snackbar
                return-void
                :continue_snackbar
                nop
            """.trimIndent(),
        )

        updateViewMethod?.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $snackbarType->onSnackbarGuard($snackbarType)Z
                move-result v0
                if-eqz v0, :continue_update_view
                return-void
                :continue_update_view
                nop
            """.trimIndent(),
        )
    }
}
