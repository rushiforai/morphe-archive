package app.morphe.patches.picsart

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val picsartEnableDarkModePatch = bytecodePatch(
    name = "Enable dark mode",
    description = "Turns on Picsart's built-in dark theme, with pure-black backgrounds (best on OLED/AMOLED screens). Experimental: it rewrites a lot of the interface, so some screens can look wrong or misbehave.",
    default = true,
) {
    dependsOn(
        picsartBypassSignatureCheckPatch,
        picsartDayNightThemesPatch,
        picsartAmoledThemePatch,
    )
    compatibleWith(COMPATIBILITY_PICSART)

    val followSystem by booleanOption(
        key = "picsartFollowSystemTheme",
        default = false,
        title = "Follow system theme",
        description = "Off: always dark. On: dark only when the phone is in dark mode.",
    )

    execute {
        // MODE_NIGHT_YES = 2, MODE_NIGHT_UNSPECIFIED = -100 (no override: use the system uiMode).
        val result = if (followSystem == true) "const/16 v0, -0x64" else "const/4 v0, 0x2"

        MapNightModeFingerprint.method.addInstructions(
            0,
            """
                $result
                return v0
            """
        )

        applyPicsArtDarkUiFixes()
    }
}

// Verified against the installed Picsart 31.2.6 base APK: tokens Um0/a.b/c (Wm0/g),
// toolbar myobfuscated/KK/K1, badge myobfuscated/c90/f, WebView myobfuscated/WN/m
// (factory myobfuscated/WN/b), navigation super myobfuscated/F60/q with colors in d(...).
private fun BytecodePatchContext.applyPicsArtDarkUiFixes() {
    val designTokens = mutableClassDefBy("Lmyobfuscated/Um0/a;")
    val tokenInitializer = designTokens.methods.single { it.name == "<clinit>" }
    val tokenCode = tokenInitializer.implementation?.instructions?.toList()
        ?: throw PatchException("PicsArt: design token initializer has no implementation")

    listOf("b", "c").forEach { fieldName ->
        val fieldIndex = tokenCode.indexOfFirst { instruction ->
            instruction.opcode == Opcode.SPUT_OBJECT &&
                instruction.getReference<FieldReference>()?.let { reference ->
                    reference.definingClass == "Lmyobfuscated/Um0/a;" && reference.name == fieldName
                } == true
        }
        check(fieldIndex >= 3) { "PicsArt: design token $fieldName initialization not found" }
        val constructor = tokenCode[fieldIndex - 1]
        check(
            constructor.opcode == Opcode.INVOKE_DIRECT &&
                constructor.getReference<MethodReference>()?.let { reference ->
                    reference.definingClass == "Lmyobfuscated/Wm0/g;" && reference.name == "<init>"
                } == true,
        ) { "PicsArt: design token $fieldName constructor changed" }

        val darkIndex = fieldIndex - 2
        val lightIndex = fieldIndex - 3
        check(tokenCode[darkIndex].opcode == Opcode.CONST_STRING && tokenCode[lightIndex].opcode == Opcode.CONST_STRING) {
            "PicsArt: design token $fieldName literals changed"
        }
        val darkRegister = tokenCode[darkIndex].registersUsed[0]
        val lightRegister = tokenCode[lightIndex].registersUsed[0]
        tokenInitializer.replaceInstruction(darkIndex, "const-string v$darkRegister, \"#000000\"")
        tokenInitializer.replaceInstruction(lightIndex, "const-string v$lightRegister, \"#000000\"")
    }

    val homeToolbarBinder = mutableClassDefBy("Lmyobfuscated/KK/K1;")
    val toolbarConstructor = homeToolbarBinder.methods.single {
        it.name == "<init>" &&
            it.parameterTypes.map { type -> type.toString() } == listOf(
                "Lcom/picsart/home/HomeFragment;",
                "Lmyobfuscated/b7/c;",
                "Lmyobfuscated/SP/f;",
                "Lmyobfuscated/OX/o;",
                "Lmyobfuscated/yU/l0;",
                "Lmyobfuscated/de0/e;",
                "Lmyobfuscated/Bg/b;",
            )
    }
    val toolbarCode = toolbarConstructor.implementation?.instructions?.toList()
        ?: throw PatchException("PicsArt: home toolbar binder constructor has no implementation")
    val searchTintIndex = toolbarCode.indexOfFirst { instruction ->
        instruction.opcode == Opcode.INVOKE_VIRTUAL &&
            instruction.getReference<MethodReference>()?.let { reference ->
                reference.definingClass == "Landroid/widget/ImageView;" && reference.name == "setImageTintList"
            } == true
    }
    check(searchTintIndex >= 0) { "PicsArt: home toolbar search tint call not found" }
    val notificationDrawableIndex = toolbarCode.withIndex()
        .filter { (_, instruction) ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                instruction.getReference<MethodReference>()?.let { reference ->
                    reference.definingClass == "Landroidx/appcompat/widget/AppCompatImageView;" &&
                        reference.name == "setImageDrawable"
                } == true
        }
        .map { it.index }
        .last()
    val searchCall = toolbarCode[searchTintIndex] as FiveRegisterInstruction
    val notificationCall = toolbarCode[notificationDrawableIndex] as FiveRegisterInstruction
    check(searchCall.registerCount == 2 && notificationCall.registerCount == 2) {
        "PicsArt: home toolbar icon call register shape changed"
    }
    val searchRegister = searchCall.registerC
    val notificationRegister = notificationCall.registerC
    // Stock ctor already calls setImageTintList with a black Wm0/b.b(Z) list, so guard only
    // on our own ColorStateList.valueOf marker. Scratch v5/v6 are dead after the notification
    // setImageDrawable invoke (dexdump KK/K1 <init>, registers=10): v5 (c90/f drawable) is
    // redefined by new-instance at the next instruction before any read, v6 (last the
    // Wm0/b.b result / move-result at 00a4-00a5) is redefined by const/4 at 00ad before any read.
    val scratchColorRegister = 5
    val scratchListRegister = 6
    if (toolbarCode.none { instruction ->
            instruction.getReference<MethodReference>()?.let { reference ->
                reference.definingClass == "Landroid/content/res/ColorStateList;" && reference.name == "valueOf"
            } == true
        }) {
        check(toolbarConstructor.implementation!!.registerCount == 10) {
            "PicsArt: home toolbar binder register count changed (expected 10, scratch v5/v6)"
        }
        toolbarConstructor.addInstructions(
            notificationDrawableIndex + 1,
            """
                const v$scratchColorRegister, 0xffb3b3b3
                invoke-static { v$scratchColorRegister }, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;
                move-result-object v$scratchListRegister
                invoke-virtual { v$searchRegister, v$scratchListRegister }, Landroid/widget/ImageView;->setImageTintList(Landroid/content/res/ColorStateList;)V
                invoke-virtual { v$notificationRegister, v$scratchListRegister }, Landroid/widget/ImageView;->setImageTintList(Landroid/content/res/ColorStateList;)V
            """.trimIndent(),
        )
    }

    val notificationDrawable = mutableClassDefBy("Lmyobfuscated/c90/f;")
    val notificationConstructor = notificationDrawable.methods.single {
        it.name == "<init>" &&
            it.parameterTypes.map { type -> type.toString() } == listOf(
                "Landroid/graphics/drawable/Drawable;",
                "Landroid/content/Context;",
            )
    }
    val notificationCode = notificationConstructor.implementation?.instructions?.toList()
        ?: throw PatchException("PicsArt: notification badge drawable constructor has no implementation")
    val notificationTintIndex = notificationCode.indexOfFirst { instruction ->
        instruction.opcode == Opcode.INVOKE_VIRTUAL &&
            instruction.getReference<MethodReference>()?.let { reference ->
                reference.definingClass == "Landroid/graphics/drawable/Drawable;" && reference.name == "setTint"
            } == true
    }
    check(notificationTintIndex > 0) { "PicsArt: notification badge tint call not found" }
    val notificationTintLiteral = notificationCode[notificationTintIndex - 1]
    if (notificationTintLiteral.opcode == Opcode.CONST_HIGH16) {
        val tintRegister = notificationTintLiteral.registersUsed[0]
        notificationConstructor.replaceInstruction(notificationTintIndex - 1, "const v$tintRegister, 0xffb3b3b3")
    } else {
        check(notificationTintLiteral.opcode == Opcode.CONST) {
            "PicsArt: notification badge tint literal changed"
        }
    }

    val webViewConstructor = mutableClassDefBy("Lmyobfuscated/WN/m;")
        .methods
        .single {
            it.name == "<init>" &&
                it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/content/Context;")
        }
    val webViewCode = webViewConstructor.implementation?.instructions?.toList()
        ?: throw PatchException("PicsArt: Mini App WebView constructor has no implementation")
    val settingsCallIndex = webViewCode.indexOfFirst { instruction ->
        instruction.opcode == Opcode.INVOKE_VIRTUAL &&
            instruction.getReference<MethodReference>()?.let { reference ->
                reference.definingClass == "Landroid/webkit/WebView;" &&
                    reference.name == "getSettings" &&
                    reference.parameterTypes.isEmpty()
            } == true
    }
    check(settingsCallIndex >= 0) { "PicsArt: Mini App WebView getSettings call not found" }
    val settingsResult = webViewCode[settingsCallIndex + 1]
    check(settingsResult.opcode == Opcode.MOVE_RESULT_OBJECT) { "PicsArt: WebView settings move-result not found" }
    val settingsRegister = settingsResult.registersUsed.single()

    if (webViewCode.none { it.getReference<MethodReference>()?.name == "setAlgorithmicDarkeningAllowed" }) {
        val sdkRegister = 0
        val minSdkRegister = 1
        check(webViewConstructor.implementation!!.registerCount > minSdkRegister) {
            "PicsArt: WebView constructor lost its scratch registers"
        }
        check(settingsRegister !in setOf(sdkRegister, minSdkRegister)) {
            "PicsArt: WebView settings register overlaps darkening scratch registers"
        }

        webViewConstructor.addInstructionsWithLabels(
            settingsCallIndex + 2,
            """
                sget v$sdkRegister, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                const/16 v$minSdkRegister, 0x21
                if-lt v$sdkRegister, v$minSdkRegister, :picsart_web_dark_ready
                const/4 v$sdkRegister, 0x1
                invoke-virtual { v$settingsRegister, v$sdkRegister }, Landroid/webkit/WebSettings;->setAlgorithmicDarkeningAllowed(Z)V
            """.trimIndent(),
            ExternalLabel("picsart_web_dark_ready", webViewConstructor.getInstruction(settingsCallIndex + 2)),
        )
    }

    val webViewFactory = mutableClassDefBy("Lmyobfuscated/WN/b;")
        .methods
        .single { it.name == "invoke" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Object;" }
    val factoryCode = webViewFactory.implementation?.instructions?.toList()
        ?: throw PatchException("PicsArt: Mini App WebView factory has no implementation")
    val backgroundCallIndex = factoryCode.indexOfFirst { instruction ->
        instruction.opcode == Opcode.INVOKE_VIRTUAL &&
            instruction.getReference<MethodReference>()?.let { reference ->
                reference.definingClass == "Landroid/view/View;" && reference.name == "setBackgroundColor"
            } == true
    }
    check(backgroundCallIndex > 0) { "PicsArt: Mini App WebView background call not found" }
    val backgroundCall = factoryCode[backgroundCallIndex] as FiveRegisterInstruction
    check(backgroundCall.registerCount == 2) { "PicsArt: Mini App WebView background call register shape changed" }
    val backgroundRegister = backgroundCall.registerD
    check(factoryCode[backgroundCallIndex - 1].opcode == Opcode.CONST_4) {
        "PicsArt: Mini App WebView background literal changed"
    }
    webViewFactory.replaceInstruction(backgroundCallIndex - 1, "const/high16 v$backgroundRegister, -0x1000000")

    val navigationClass = mutableClassDefBy("Lcom/picsart/studio/navigation/MainTabsNavigationView;")
    val navigationConstructor = navigationClass.methods.single {
        it.name == "<init>" &&
            it.parameterTypes.map { type -> type.toString() } ==
            listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;")
    }
    val constructorCode = navigationConstructor.implementation?.instructions?.toList()
        ?: throw PatchException("PicsArt: navigation constructor has no implementation")
    val navigationBackgroundIndex = constructorCode.indexOfFirst { instruction ->
        instruction.opcode == Opcode.INVOKE_VIRTUAL &&
            instruction.getReference<MethodReference>()?.let { reference ->
                reference.definingClass == "Landroid/view/View;" && reference.name == "setBackgroundColor"
            } == true
    }
    check(navigationBackgroundIndex >= 0) { "PicsArt: navigation background call not found" }
    navigationConstructor.addInstructionsWithLabels(
        navigationBackgroundIndex,
        """
            if-eqz v0, :picsart_nav_keep_light
            const/high16 p1, -0x1000000
        """.trimIndent(),
        ExternalLabel("picsart_nav_keep_light", navigationConstructor.getInstruction(navigationBackgroundIndex)),
    )

    val updatedConstructorCode = navigationConstructor.implementation?.instructions?.toList()
        ?: throw PatchException("PicsArt: navigation constructor lost its implementation")
    val superIndex = updatedConstructorCode.indexOfFirst { instruction ->
        instruction.opcode == Opcode.INVOKE_DIRECT &&
            instruction.getReference<MethodReference>()?.let { reference ->
                reference.definingClass == "Lmyobfuscated/F60/q;" && reference.name == "<init>"
            } == true
    }
    check(superIndex >= 0) { "PicsArt: navigation super constructor call not found" }
    navigationConstructor.addInstructionsWithLabels(
        superIndex + 1,
        """
            const/4 v0, 0x0
            invoke-virtual { p1 }, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
            move-result-object p2
            invoke-virtual { p2 }, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
            move-result-object p2
            iget p2, p2, Landroid/content/res/Configuration;->uiMode:I
            and-int/lit8 p2, p2, 0x30
            const/16 p1, 0x20
            if-ne p2, p1, :picsart_nav_night_ready
            const/4 v0, 0x1
        """.trimIndent(),
        ExternalLabel("picsart_nav_night_ready", navigationConstructor.getInstruction(superIndex + 1)),
    )

    val navigationColors = navigationClass.methods.single {
        it.name == "d" && it.returnType == "V" &&
            it.parameterTypes.map { type -> type.toString() } == listOf(
                "Landroidx/appcompat/widget/AppCompatImageView;",
                "Lmyobfuscated/F60/y;",
                "Lcom/ds/picsart/view/text/PicsartTextView;",
                "Lmyobfuscated/F60/x;",
                "Z",
            )
    }
    val colorCode = navigationColors.implementation?.instructions?.toList()
        ?: throw PatchException("PicsArt: navigation color method has no implementation")
    val iconCallIndices = colorCode.withIndex()
        .filter { (_, instruction) ->
            instruction.opcode == Opcode.INVOKE_STATIC &&
                instruction.getReference<MethodReference>()?.let { reference ->
                    reference.definingClass == "Lcom/picsart/studio/navigation/MainTabsNavigationView;" &&
                        reference.name == "n"
                } == true
        }
        .map { it.index }
    check(iconCallIndices.size == 2) { "PicsArt: expected two navigation icon calls" }

    val colorIndices = colorCode.withIndex()
        .filter { (_, instruction) ->
            instruction.opcode == Opcode.IGET &&
                instruction.getReference<FieldReference>()?.let { reference ->
                    reference.definingClass == "Lmyobfuscated/F60/u;" &&
                        reference.name in setOf("c", "d") && reference.type == "I"
                } == true
        }
        .map { it.index }
    check(colorIndices.size == 4) { "PicsArt: expected four navigation color reads" }

    colorIndices.asReversed().forEach { index ->
        val field = colorCode[index].getReference<FieldReference>()!!
        val register = colorCode[index].registersUsed[0]
        val literal = if (field.name == "c") "const/4 p$register, -0x1" else "const p$register, -0x4c4c4d"
        val originalLabel = "picsart_nav_color_original_$index"
        val readyLabel = "picsart_nav_color_ready_$index"
        navigationColors.addInstructionsWithLabels(
            index,
            """
                if-eqz p4, :$originalLabel
                $literal
                goto :$readyLabel
            """.trimIndent(),
            ExternalLabel(originalLabel, navigationColors.getInstruction(index)),
            ExternalLabel(readyLabel, navigationColors.getInstruction(index + 1)),
        )
    }

    val updatedIconCallIndices = navigationColors.implementation!!.instructions.withIndex()
        .filter { (_, instruction) ->
            instruction.opcode == Opcode.INVOKE_STATIC &&
                instruction.getReference<MethodReference>()?.let { reference ->
                    reference.definingClass == "Lcom/picsart/studio/navigation/MainTabsNavigationView;" &&
                        reference.name == "n"
                } == true
        }
        .map { it.index }
    check(updatedIconCallIndices.size == 2) { "PicsArt: navigation icon calls changed after color patching" }

    updatedIconCallIndices.asReversed().forEach { index ->
        val readyLabel = "picsart_nav_flag_ready_$index"
        navigationColors.addInstructionsWithLabels(
            index + 1,
            """
                const/4 p4, 0x0
                invoke-virtual { p0 }, Landroid/view/View;->getContext()Landroid/content/Context;
                move-result-object p5
                invoke-virtual { p5 }, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
                move-result-object p5
                invoke-virtual { p5 }, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
                move-result-object p5
                iget p5, p5, Landroid/content/res/Configuration;->uiMode:I
                and-int/lit8 p5, p5, 0x30
                const/16 p2, 0x20
                if-ne p5, p2, :$readyLabel
                const/4 p4, 0x1
            """.trimIndent(),
            ExternalLabel(readyLabel, navigationColors.getInstruction(index + 1)),
        )
    }

    // Search zero-state root: Um0.g.k.a.a.c() paints it white in every mode; use the dark getter (theme2 A.4.1).
    val searchZeroStateMethod = mutableClassDefBy("Lcom/picsart/search/ui/fragment/SearchZeroStateFragment;")
        .methods.single {
            it.name == "T1" &&
                it.parameterTypes.map { type -> type.toString() } == listOf(
                    "Landroid/view/View;",
                    "Landroid/os/Bundle;",
                ) && it.returnType == "V"
        }
    val searchCode = searchZeroStateMethod.implementation?.instructions?.toList()
        ?: throw PatchException("PicsArt: SearchZeroStateFragment T1 has no implementation")
    val searchSites = searchCode.withIndex().filter { (index, instruction) ->
        instruction.opcode == Opcode.INVOKE_VIRTUAL &&
            instruction.getReference<MethodReference>()?.let { reference ->
                reference.definingClass == "Landroid/view/View;" && reference.name == "setBackgroundColor" &&
                    reference.parameterTypes.map { type -> type.toString() } == listOf("I") && reference.returnType == "V"
            } == true &&
            index >= 5 &&
            searchCode[index - 1].opcode == Opcode.MOVE_RESULT &&
            searchCode[index - 2].opcode == Opcode.INVOKE_VIRTUAL &&
            searchCode[index - 2].getReference<MethodReference>()?.let { reference ->
                reference.definingClass == "Lmyobfuscated/Wm0/g;" && reference.name == "c" &&
                    reference.parameterTypes.isEmpty() && reference.returnType == "I"
            } == true &&
            searchCode[index - 3].opcode == Opcode.IGET_OBJECT &&
            searchCode[index - 3].getReference<FieldReference>()?.let { reference ->
                reference.definingClass == "Lmyobfuscated/Wm0/b;" && reference.name == "a" &&
                    reference.type == "Lmyobfuscated/Wm0/g;"
            } == true &&
            searchCode[index - 4].opcode == Opcode.IGET_OBJECT &&
            searchCode[index - 4].getReference<FieldReference>()?.let { reference ->
                reference.definingClass == "Lmyobfuscated/Wm0/c;" && reference.name == "a" &&
                    reference.type == "Lmyobfuscated/Wm0/b;"
            } == true &&
            searchCode[index - 5].opcode == Opcode.SGET_OBJECT &&
            searchCode[index - 5].getReference<FieldReference>()?.let { reference ->
                reference.definingClass == "Lmyobfuscated/Um0/g;" && reference.name == "k" &&
                    reference.type == "Lmyobfuscated/Wm0/c;"
            } == true
    }.map { it.index }
    check(searchSites.size == 1) {
        "PicsArt: expected exactly one SearchZeroStateFragment root background site, found ${searchSites.size}"
    }
    val searchSite = searchSites.single()
    val searchBackgroundCall = searchCode[searchSite] as FiveRegisterInstruction
    val searchGetterCall = searchCode[searchSite - 2] as FiveRegisterInstruction
    check(searchBackgroundCall.registerCount == 2 && searchGetterCall.registerCount == 1) {
        "PicsArt: SearchZeroStateFragment root background register shape changed"
    }
    check(searchCode[searchSite - 1].registersUsed.single() == searchBackgroundCall.registerD) {
        "PicsArt: SearchZeroStateFragment root background color register changed"
    }
    check(searchGetterCall.registerC == searchCode[searchSite - 3].registersUsed[0]) {
        "PicsArt: SearchZeroStateFragment root background receiver register changed"
    }
    searchZeroStateMethod.replaceInstruction(
        searchSite - 2,
        "invoke-virtual {v${searchGetterCall.registerC}}, Lmyobfuscated/Wm0/g;->b()I",
    )

    // Onboarding quiz cards: Um0.f.b.a(false) is black in both modes (theme2 B.2). Inserting a
    // const/4 0x1 for the arg register here corrupts its later reuse as the ColorStateList
    // state-set array index (leaves entry 0 null -> crash), so replace this invoke with the
    // same-receiver dark getter b()I instead, touching no register.
    val onboardingConstructor = mutableClassDefBy(
        "Lcom/picsart/growth/onboardiq/impl/presentation/components/view/OnboardingItem;",
    ).methods.single {
        it.name == "<init>" &&
            it.parameterTypes.map { type -> type.toString() } == listOf(
                "Landroid/content/Context;",
                "Landroid/util/AttributeSet;",
            ) && it.returnType == "V"
    }
    val onboardingCode = onboardingConstructor.implementation?.instructions?.toList()
        ?: throw PatchException("PicsArt: OnboardingItem constructor has no implementation")
    val onboardingSites = onboardingCode.withIndex().filter { (index, instruction) ->
        instruction.opcode == Opcode.INVOKE_VIRTUAL &&
            instruction.getReference<MethodReference>()?.let { reference ->
                reference.definingClass == "Lmyobfuscated/Wm0/g;" && reference.name == "a" &&
                    reference.parameterTypes.map { type -> type.toString() } == listOf("Z") && reference.returnType == "I"
            } == true &&
            index >= 1 &&
            onboardingCode[index - 1].opcode == Opcode.SGET_OBJECT &&
            onboardingCode[index - 1].getReference<FieldReference>()?.let { reference ->
                reference.definingClass == "Lmyobfuscated/Um0/f;" && reference.name == "b" &&
                    reference.type == "Lmyobfuscated/Wm0/h;"
            } == true
    }.map { it.index }
    check(onboardingSites.size == 1) {
        "PicsArt: expected exactly one OnboardingItem Um0.f.b a(Z) site, found ${onboardingSites.size}"
    }
    val onboardingSite = onboardingSites.single()
    val onboardingCall = onboardingCode[onboardingSite] as FiveRegisterInstruction
    check(onboardingCall.registerCount == 2) { "PicsArt: OnboardingItem Um0.f.b a(Z) register shape changed" }
    check(onboardingCode[onboardingSite - 1].registersUsed[0] == onboardingCall.registerC) {
        "PicsArt: OnboardingItem Um0.f.b receiver register changed"
    }
    val onboardingBoolRegister = onboardingCall.registerD
    val onboardingBoolConst = onboardingCode.take(onboardingSite).lastOrNull { instruction ->
        instruction.opcode == Opcode.CONST_4 && instruction.registersUsed.firstOrNull() == onboardingBoolRegister
    }
    check(
        onboardingBoolConst is NarrowLiteralInstruction && onboardingBoolConst.narrowLiteral == 0,
    ) { "PicsArt: OnboardingItem Um0.f.b a(Z) boolean const changed" }
    // Stock shape only (undisturbed): receiver is Um0.f.b, a Wm0/h which extends Wm0/g, and
    // Wm0/g.b()I (dark hex) exists on the superclass, so the 1-register replacement is valid.
    onboardingConstructor.replaceInstruction(
        onboardingSite,
        "invoke-virtual {v${onboardingCall.registerC}}, Lmyobfuscated/Wm0/g;->b()I",
    )

    // FILLED button foreground is black in dark via h.t (theme2 B.3); return white when dark.
    // Actual dex descriptor is Lmyobfuscated/sb/e; (jadx renames the package to p2056sb).
    val filledMethod = mutableClassDefBy("Lmyobfuscated/sb/e;").methods.single {
        it.name == "a" &&
            it.parameterTypes.map { type -> type.toString() } == listOf(
                "Landroid/content/Context;",
                "Lmyobfuscated/Wm0/c;",
                "Z",
            ) && it.returnType == "Landroid/content/res/ColorStateList;"
    }
    val filledCode = filledMethod.implementation?.instructions?.toList()
        ?: throw PatchException("PicsArt: FILLED resolver has no implementation")
    check(filledCode.isNotEmpty()) { "PicsArt: FILLED resolver has no instructions" }
    if (filledCode.none { instruction ->
            instruction.getReference<MethodReference>()?.let { reference ->
                reference.definingClass == "Landroid/content/res/ColorStateList;" && reference.name == "valueOf"
            } == true
        }) {
        check(filledMethod.implementation!!.registerCount == 4) {
            "PicsArt: FILLED resolver register count changed (expected p0..p3)"
        }
        filledMethod.addInstructionsWithLabels(
            0,
            """
                if-eqz p3, :picsart_filled_original
                const p1, -0x1
                invoke-static { p1 }, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;
                move-result-object p1
                return-object p1
            """.trimIndent(),
            ExternalLabel("picsart_filled_original", filledMethod.getInstruction(0)),
        )
    }
}
