package app.morphe.patches.barebrowser

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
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
        val activityField = snackbarClass.fields.firstOrNull {
            it.type == "Landroidx/fragment/app/FragmentActivity;" ||
                it.type == "Landroid/app/Activity;" ||
                it.type == "Landroidx/appcompat/app/AppCompatActivity;"
        } ?: error("HideFsNotif: nie znaleziono pola Activity w $snackbarType")

        val controllerClass = HideFsControllerResolveFingerprint.classDef
        val controllerType = controllerClass.type
        val weakMapField = controllerClass.fields.firstOrNull {
            it.type == "Ljava/util/WeakHashMap;" &&
                (it.accessFlags and AccessFlags.STATIC.value) != 0
        } ?: error("HideFsNotif: nie znaleziono statycznego weakMapField w $controllerType")

        val playerViewType = HideFsPlayerViewResolveFingerprint.classDef.type
        val playerViewField = controllerClass.fields.firstOrNull { it.type == playerViewType }
            ?: error("HideFsNotif: nie znaleziono playerViewField ($playerViewType) w $controllerType")

        // Wykryj pole SnackbarView i jego metodę dismiss()V po wzorcu: view.dismiss(); this.mView = null;
        val instanceFieldTypes = snackbarClass.fields
            .filter { (it.accessFlags and AccessFlags.STATIC.value) == 0 }
            .associateBy { it.type }

        var snackbarViewFieldName: String? = null
        var snackbarViewType: String? = null
        var snackbarViewDismissName: String? = null

        for (method in snackbarClass.methods) {
            val insns = method.implementation?.instructions?.toList() ?: continue
            for (i in insns.indices) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL) continue
                val mRef = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (mRef.parameterTypes.isNotEmpty() || mRef.returnType != "V") continue
                val field = instanceFieldTypes[mRef.definingClass] ?: continue
                if (mRef.definingClass.startsWith("Landroid/") || mRef.definingClass.startsWith("Ljava/")) continue

                val nulledAfter = (i + 1..minOf(i + 4, insns.lastIndex)).any { j ->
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
                "activeSnackbarManager",
                snackbarType,
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                null,
            ).toMutable(),
        )

        val dismissCurrentSmali = if (snackbarViewFieldName != null && snackbarViewType != null && snackbarViewDismissName != null) {
            """
                sget-object v0, $snackbarType->activeSnackbarManager:$snackbarType
                if-eqz v0, :end_fs_on
                iget-object v1, v0, $snackbarType->$snackbarViewFieldName:$snackbarViewType
                if-eqz v1, :end_fs_on
                invoke-virtual { v1 }, $snackbarViewType->$snackbarViewDismissName()V
                const/4 v1, 0x0
                iput-object v1, v0, $snackbarType->$snackbarViewFieldName:$snackbarViewType
                :end_fs_on
            """.trimIndent()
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
            ImmutableMethodImplementation(2, emptyList(), null, null),
        ).toMutable()
        setFsOnMethod.addInstructions(
            0,
            """
                const/4 v0, 0x1
                sput-boolean v0, $snackbarType->isBareFullscreen:Z
                $dismissCurrentSmali
                return-void
            """.trimIndent(),
        )
        snackbarClass.methods.add(setFsOnMethod)

        val setFsOffMethod = ImmutableMethod(
            snackbarType,
            "setBareFullscreenOff",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(1, emptyList(), null, null),
        ).toMutable()
        setFsOffMethod.addInstructions(
            0,
            """
                const/4 v0, 0x0
                sput-boolean v0, $snackbarType->isBareFullscreen:Z
                return-void
            """.trimIndent(),
        )
        snackbarClass.methods.add(setFsOffMethod)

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
            "invoke-static {}, $snackbarType->setBareFullscreenOff()V",
        )

        val shouldBlockMethod = ImmutableMethod(
            snackbarType,
            "shouldBlockSnackbar",
            listOf(ImmutableMethodParameter("Landroid/app/Activity;", null, "activity")),
            "Z",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(4, emptyList(), null, null),
        ).toMutable()

        shouldBlockMethod.addInstructions(
            0,
            """
                sget-boolean v0, $snackbarType->isBareFullscreen:Z
                if-nez v0, :ret_true
                if-eqz p0, :ret_false
                sget-object v0, $controllerType->${weakMapField.name}:Ljava/util/WeakHashMap;
                invoke-virtual { v0, p0 }, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :check_insets
                check-cast v0, $controllerType
                iget-object v0, v0, $controllerType->${playerViewField.name}:$playerViewType
                if-eqz v0, :check_insets
                :ret_true
                const/4 v0, 0x1
                return v0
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
                const/4 v0, 0x1
                return v0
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
                const/4 v0, 0x1
                return v0
                :ret_false
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        snackbarClass.methods.add(shouldBlockMethod)

        SnackbarManagerShowFingerprint.method.addInstructions(
            0,
            """
                sput-object p0, $snackbarType->activeSnackbarManager:$snackbarType
                iget-object v0, p0, ${activityField.definingClass}->${activityField.name}:${activityField.type}
                invoke-static { v0 }, $snackbarType->shouldBlockSnackbar(Landroid/app/Activity;)Z
                move-result v0
                if-eqz v0, :continue_snackbar
                return-void
                :continue_snackbar
                nop
            """.trimIndent(),
        )
    }
}
