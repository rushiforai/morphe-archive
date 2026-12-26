package app.morphe.patches.barebrowser

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal object ImmersiveChromeTabbedConfigFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/ChromeTabbedActivity;",
    returnType = "V",
    parameters = listOf("Landroid/content/res/Configuration;"),
    strings = listOf("ChromeTabbedActivity.performOnConfigurationChanged"),
)

internal object ImmersiveViewCompatInsetsFingerprint : Fingerprint(
    name = "onApplyWindowInsets",
    returnType = "Landroid/view/WindowInsets;",
    parameters = listOf("Landroid/view/View;", "Landroid/view/WindowInsets;"),
    custom = { method, classDef ->
        classDef.interfaces.contains("Landroid/view/View\$OnApplyWindowInsetsListener;") &&
            method.implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference
                when (ref) {
                    is MethodReference -> ref.definingClass == "Landroid/view/View;" &&
                        ref.name == "requestApplyInsets"
                    is FieldReference -> ref.definingClass == "Landroid/os/Build\$VERSION;" &&
                        ref.name == "SDK_INT"
                    else -> false
                }
            } == true
    },
)

internal object ImmersiveControllerResolveFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("D", "D", "D", "I"),
    strings = listOf(
        "const v=bp.v;if(!v)return null;const st=v.style;st.setProperty('transition','scale %dms ease-out, translate %dms ease-out','important');if(%f<=1.001&&Math.abs(%f)<0.5&&Math.abs(%f)<0.5){st.setProperty('scale','1','important');bp.move(st,0,0,1);}else{st.setProperty('scale','%f','important');bp.move(st,%f,%f,%f);}return true;",
    ),
)

@Suppress("unused")
val alwaysImmersiveStatusBarPatch = bytecodePatch(
    name = "Always hide status bar (Immersive mode)",
    description = "Permanently hides the status bar in Bare Browser and removes the top cutout/inset white gap glitch.",
    default = false,
) {
    execute {
        val activityClass = ImmersiveChromeTabbedConfigFingerprint.classDef
        val activityType = activityClass.type
        val superType = activityClass.superclass

        // Pomocnicza funkcja szukająca metody w klasie lub w całej hierarchii jej nadklas
        fun findMethodInHierarchy(
            startType: String?,
            name: String,
            params: List<String>,
        ): MutableMethod? {
            var currentType = startType
            while (currentType != null && currentType != "Ljava/lang/Object;") {
                val cls = runCatching { mutableClassDefBy(currentType) }.getOrNull() ?: break
                val found = cls.methods.firstOrNull {
                    it.name == name &&
                        it.returnType == "V" &&
                        it.parameterTypes.map(CharSequence::toString) == params
                }
                if (found != null) return found
                currentType = cls.superclass
            }
            return null
        }

        // 1. Statyczna referencja (WeakReference) do DecorView aktywnego okna przeglądarki
        activityClass.fields.add(
            ImmutableField(
                activityType,
                "immersiveDecorRef",
                "Ljava/lang/ref/WeakReference;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                null,
            ).toMutable(),
        )

        // 2. Metoda nakładająca trwałe ukrycie paska stanu + tryb cutout ALWAYS
        val applyMethod = ImmutableMethod(
            activityType,
            "applyAlwaysImmersive",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            ImmutableMethodImplementation(6, emptyList(), null, null),
        ).toMutable()

        applyMethod.addInstructions(
            0,
            """
                invoke-virtual { p0 }, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object v0
                if-eqz v0, :end_immersive
                invoke-virtual { v0 }, Landroid/view/Window;->getDecorView()Landroid/view/View;
                move-result-object v1
                if-eqz v1, :end_immersive
                new-instance v2, Ljava/lang/ref/WeakReference;
                invoke-direct { v2, v1 }, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V
                sput-object v2, $activityType->immersiveDecorRef:Ljava/lang/ref/WeakReference;
                const/4 v2, 0x0
                invoke-virtual { v0, v2 }, Landroid/view/Window;->setStatusBarColor(I)V
                sget v2, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                const/16 v3, 0x1c
                if-lt v2, v3, :skip_cutout
                invoke-virtual { v0 }, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager${'$'}LayoutParams;
                move-result-object v3
                if-eqz v3, :skip_cutout
                const/16 v4, 0x1e
                if-lt v2, v4, :cutout_short
                const/4 v4, 0x3
                goto :set_cutout
                :cutout_short
                const/4 v4, 0x1
                :set_cutout
                iget v2, v3, Landroid/view/WindowManager${'$'}LayoutParams;->layoutInDisplayCutoutMode:I
                if-eq v2, v4, :skip_cutout
                iput v4, v3, Landroid/view/WindowManager${'$'}LayoutParams;->layoutInDisplayCutoutMode:I
                invoke-virtual { v0, v3 }, Landroid/view/Window;->setAttributes(Landroid/view/WindowManager${'$'}LayoutParams;)V
                :skip_cutout
                sget v2, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                const/16 v3, 0x1e
                if-lt v2, v3, :legacy_immersive
                const/4 v3, 0x0
                invoke-virtual { v0, v3 }, Landroid/view/Window;->setDecorFitsSystemWindows(Z)V
                invoke-virtual { v0 }, Landroid/view/Window;->getInsetsController()Landroid/view/WindowInsetsController;
                move-result-object v3
                if-eqz v3, :after_hide
                const/4 v4, 0x2
                invoke-interface { v3, v4 }, Landroid/view/WindowInsetsController;->setSystemBarsBehavior(I)V
                const/4 v4, 0x1
                invoke-interface { v3, v4 }, Landroid/view/WindowInsetsController;->hide(I)V
                goto :after_hide
                :legacy_immersive
                const/16 v3, 0x400
                invoke-virtual { v0, v3 }, Landroid/view/Window;->addFlags(I)V
                invoke-virtual { v1 }, Landroid/view/View;->getSystemUiVisibility()I
                move-result v3
                const/16 v4, 0x1504
                or-int/2addr v3, v4
                invoke-virtual { v1, v3 }, Landroid/view/View;->setSystemUiVisibility(I)V
                :after_hide
                invoke-virtual { v1 }, Landroid/view/View;->requestApplyInsets()V
                :end_immersive
                return-void
            """.trimIndent(),
        )

        // 3. Statyczne helpery bezpieczne pod hooki w klasie nadrzędnej (zero dodatkowych rejestrów)
        val onAnyResumeMethod = ImmutableMethod(
            activityType,
            "onAnyActivityResume",
            listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, "activity")),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(3, emptyList(), null, null),
        ).toMutable()

        onAnyResumeMethod.addInstructions(
            0,
            """
                instance-of v0, p0, $activityType
                if-eqz v0, :end_any_resume
                check-cast p0, $activityType
                invoke-virtual { p0 }, $activityType->applyAlwaysImmersive()V
                :end_any_resume
                return-void
            """.trimIndent(),
        )

        val onAnyFocusMethod = ImmutableMethod(
            activityType,
            "onAnyActivityFocus",
            listOf(
                ImmutableMethodParameter("Ljava/lang/Object;", null, "activity"),
                ImmutableMethodParameter("Z", null, "hasFocus"),
            ),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(4, emptyList(), null, null),
        ).toMutable()

        onAnyFocusMethod.addInstructions(
            0,
            """
                if-eqz p1, :end_any_focus
                instance-of v0, p0, $activityType
                if-eqz v0, :end_any_focus
                check-cast p0, $activityType
                invoke-virtual { p0 }, $activityType->applyAlwaysImmersive()V
                :end_any_focus
                return-void
            """.trimIndent(),
        )

        // 4. Zerowanie górnego insetu statusBars + displayCutout wyłącznie w głównym oknie ChromeTabbedActivity
        val sanitizeInsetsMethod = ImmutableMethod(
            activityType,
            "sanitizeImmersiveInsets",
            listOf(
                ImmutableMethodParameter("Landroid/view/View;", null, "view"),
                ImmutableMethodParameter("Landroid/view/WindowInsets;", null, "insets"),
            ),
            "Landroid/view/WindowInsets;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(10, emptyList(), null, null),
        ).toMutable()

        sanitizeInsetsMethod.addInstructions(
            0,
            """
                if-eqz p0, :ret_orig
                if-eqz p1, :ret_orig
                sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                const/16 v1, 0x1e
                if-lt v0, v1, :ret_orig
                sget-object v0, $activityType->immersiveDecorRef:Ljava/lang/ref/WeakReference;
                if-eqz v0, :ret_orig
                invoke-virtual { v0 }, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Landroid/view/View;
                if-eqz v0, :ret_orig
                invoke-virtual { p0 }, Landroid/view/View;->getRootView()Landroid/view/View;
                move-result-object v1
                if-ne v0, v1, :ret_orig
                new-instance v0, Landroid/view/WindowInsets${'$'}Builder;
                invoke-direct { v0, p1 }, Landroid/view/WindowInsets${'$'}Builder;-><init>(Landroid/view/WindowInsets;)V
                sget-object v1, Landroid/graphics/Insets;->NONE:Landroid/graphics/Insets;
                const/4 v2, 0x1
                invoke-virtual { v0, v2, v1 }, Landroid/view/WindowInsets${'$'}Builder;->setInsets(ILandroid/graphics/Insets;)Landroid/view/WindowInsets${'$'}Builder;
                invoke-virtual { v0, v2, v1 }, Landroid/view/WindowInsets${'$'}Builder;->setInsetsIgnoringVisibility(ILandroid/graphics/Insets;)Landroid/view/WindowInsets${'$'}Builder;
                const/16 v2, 0x80
                invoke-virtual { p1, v2 }, Landroid/view/WindowInsets;->getInsets(I)Landroid/graphics/Insets;
                move-result-object v3
                iget v4, v3, Landroid/graphics/Insets;->top:I
                if-lez v4, :check_cutout_obj
                iget v4, v3, Landroid/graphics/Insets;->left:I
                const/4 v5, 0x0
                iget v6, v3, Landroid/graphics/Insets;->right:I
                iget v7, v3, Landroid/graphics/Insets;->bottom:I
                invoke-static { v4, v5, v6, v7 }, Landroid/graphics/Insets;->of(IIII)Landroid/graphics/Insets;
                move-result-object v3
                invoke-virtual { v0, v2, v3 }, Landroid/view/WindowInsets${'$'}Builder;->setInsets(ILandroid/graphics/Insets;)Landroid/view/WindowInsets${'$'}Builder;
                invoke-virtual { v0, v2, v3 }, Landroid/view/WindowInsets${'$'}Builder;->setInsetsIgnoringVisibility(ILandroid/graphics/Insets;)Landroid/view/WindowInsets${'$'}Builder;
                :check_cutout_obj
                invoke-virtual { p1 }, Landroid/view/WindowInsets;->getDisplayCutout()Landroid/view/DisplayCutout;
                move-result-object v2
                if-eqz v2, :do_build
                invoke-virtual { v2 }, Landroid/view/DisplayCutout;->getSafeInsetTop()I
                move-result v3
                if-lez v3, :do_build
                const/4 v3, 0x0
                invoke-virtual { v0, v3 }, Landroid/view/WindowInsets${'$'}Builder;->setDisplayCutout(Landroid/view/DisplayCutout;)Landroid/view/WindowInsets${'$'}Builder;
                :do_build
                invoke-virtual { v0 }, Landroid/view/WindowInsets${'$'}Builder;->build()Landroid/view/WindowInsets;
                move-result-object v0
                return-object v0
                :ret_orig
                return-object p1
            """.trimIndent(),
        )

        activityClass.methods.add(applyMethod)
        activityClass.methods.add(onAnyResumeMethod)
        activityClass.methods.add(onAnyFocusMethod)
        activityClass.methods.add(sanitizeInsetsMethod)

        // 5. Podepnij pod istniejące metody cyklu życia na ChromeTabbedActivity (bez dodawania override'ów!)
        val lifecycleNames = setOf("onResume", "onResumeWithNative", "onStartWithNative", "finishNativeInitialization")
        for (method in activityClass.methods) {
            if ((method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                method.name in lifecycleNames &&
                method.returnType == "V" &&
                method.parameterTypes.isEmpty()
            ) {
                val impl = method.implementation ?: continue
                val p0Reg = impl.registerCount - 1
                val p0Written = impl.instructions.any { insn ->
                    insn.opcode.setsRegister() && insn is OneRegisterInstruction && insn.registerA == p0Reg
                }
                val returnIndices = method.instructions
                    .withIndex()
                    .filter { it.value.opcode == Opcode.RETURN_VOID }
                    .map { it.index }
                    .asReversed()
                if (!p0Written && returnIndices.isNotEmpty()) {
                    for (index in returnIndices) {
                        method.addInstructions(
                            index,
                            "invoke-static/range { p0 .. p0 }, $activityType->onAnyActivityResume(Ljava/lang/Object;)V",
                        )
                    }
                } else {
                    method.addInstructions(
                        0,
                        "invoke-static/range { p0 .. p0 }, $activityType->onAnyActivityResume(Ljava/lang/Object;)V",
                    )
                }
            }
        }

        // 6. Podepnij pod onWindowFocusChanged(Z) w ChromeTabbedActivity lub w dowolnej nadklasie
        findMethodInHierarchy(activityType, "onWindowFocusChanged", listOf("Z"))?.addInstructions(
            0,
            "invoke-static/range { p0 .. p1 }, $activityType->onAnyActivityFocus(Ljava/lang/Object;Z)V",
        )

        // 7. Podepnij pod onResume() w nadklasie, jeśli nie ma go bezpośrednio na ChromeTabbedActivity
        if (activityClass.methods.none { it.name == "onResume" && it.returnType == "V" && it.parameterTypes.isEmpty() }) {
            findMethodInHierarchy(superType, "onResume", emptyList())?.addInstructions(
                0,
                "invoke-static/range { p0 .. p0 }, $activityType->onAnyActivityResume(Ljava/lang/Object;)V",
            )
        }

        // 8. Podepnij pod performOnConfigurationChanged(Configuration)
        val configMethod = ImmersiveChromeTabbedConfigFingerprint.method
        val configImpl = configMethod.implementation
        val cfgP0Reg = if (configImpl != null) configImpl.registerCount - 2 else -1
        val cfgP0Written = configImpl?.instructions?.any { insn ->
            insn.opcode.setsRegister() && insn is OneRegisterInstruction && insn.registerA == cfgP0Reg
        } ?: true
        val cfgReturnIndices = configMethod.instructions
            .withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
            .asReversed()
        if (!cfgP0Written && cfgReturnIndices.isNotEmpty()) {
            for (index in cfgReturnIndices) {
                configMethod.addInstructions(
                    index,
                    "invoke-static/range { p0 .. p0 }, $activityType->onAnyActivityResume(Ljava/lang/Object;)V",
                )
            }
        } else {
            configMethod.addInstructions(
                0,
                "invoke-static/range { p0 .. p0 }, $activityType->onAnyActivityResume(Ljava/lang/Object;)V",
            )
        }

        // 9. Przechwyć WindowInsets w ViewCompat (usuwa biały pas nad stroną)
        ImmersiveViewCompatInsetsFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p2 }, $activityType->sanitizeImmersiveInsets(Landroid/view/View;Landroid/view/WindowInsets;)Landroid/view/WindowInsets;
                move-result-object p2
            """.trimIndent(),
        )

        // 10. Opcjonalnie: ponów ukrycie paska stanu po wyjściu z BarePlayera (bezpiecznie niezależnie od liczby rejestrów)
        runCatching {
            val controllerClass = ImmersiveControllerResolveFingerprint.classDef
            val controllerActivityField = controllerClass.fields.firstOrNull {
                (it.accessFlags and AccessFlags.STATIC.value) == 0 && it.type == activityType
            }
            val exitFsMethod = controllerClass.methods.firstOrNull { method ->
                (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
                    method.returnType == "V" &&
                    method.parameterTypes.size == 1 &&
                    method.parameterTypes[0].toString() == "Lorg/chromium/chrome/browser/tab/Tab;"
            }
            if (controllerActivityField != null && exitFsMethod != null) {
                val onExitFsHelper = ImmutableMethod(
                    controllerClass.type,
                    "onImmersiveControllerExitFs",
                    listOf(ImmutableMethodParameter(controllerClass.type, null, "controller")),
                    "V",
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    null,
                    null,
                    ImmutableMethodImplementation(2, emptyList(), null, null),
                ).toMutable()

                onExitFsHelper.addInstructions(
                    0,
                    """
                        iget-object v0, p0, ${controllerClass.type}->${controllerActivityField.name}:$activityType
                        invoke-static { v0 }, $activityType->onAnyActivityResume(Ljava/lang/Object;)V
                        return-void
                    """.trimIndent(),
                )
                controllerClass.methods.add(onExitFsHelper)

                val impl = exitFsMethod.implementation
                val p0Reg = if (impl != null) impl.registerCount - 2 else -1
                val p0Written = impl?.instructions?.any { insn ->
                    insn.opcode.setsRegister() && insn is OneRegisterInstruction && insn.registerA == p0Reg
                } ?: true
                val returnIndices = exitFsMethod.instructions
                    .withIndex()
                    .filter { it.value.opcode == Opcode.RETURN_VOID }
                    .map { it.index }
                    .asReversed()
                if (!p0Written && returnIndices.isNotEmpty()) {
                    for (index in returnIndices) {
                        exitFsMethod.addInstructions(
                            index,
                            "invoke-static/range { p0 .. p0 }, ${controllerClass.type}->onImmersiveControllerExitFs(${controllerClass.type})V",
                        )
                    }
                } else {
                    exitFsMethod.addInstructions(
                        0,
                        "invoke-static/range { p0 .. p0 }, ${controllerClass.type}->onImmersiveControllerExitFs(${controllerClass.type})V",
                    )
                }
            }
        }
    }
}

