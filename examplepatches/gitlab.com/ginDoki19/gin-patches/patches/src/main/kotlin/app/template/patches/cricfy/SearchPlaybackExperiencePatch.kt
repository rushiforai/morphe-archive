package app.template.patches.cricfy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_CRICFY_TV
import app.template.patches.shared.patching.addOptionMarker
import app.template.patches.shared.patching.checkOptionMarker
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val MAIN = "Lcom/android/vending/activities/MainActivity;"
private const val MAIN_BINDING = "Lcom/cricfytv/sports/databinding/ActivityMainBinding;"
private const val SEARCH_VIEW = "Landroidx/appcompat/widget/SearchView;"
private const val SEARCH_TEXT = "Landroidx/appcompat/widget/SearchView\$SearchAutoComplete;"
private const val TV_TOGGLE = "Lxm1;"
private const val TV_BACK = "Lfn1;"
private const val MENU_ACTIONS = "Lin1;"
private const val PLAYER_ACTIVITY = "Lcom/android/vending/player/PlayerActivity;"
private const val PLAYER_VIEW = "Lcom/android/vending/player/CricfyPlayerView;"
private const val MEDIA_PLAYER_VIEW = "Landroidx/media3/ui/PlayerView;"
private const val MEDIA_CONTROL_VIEW = "Landroidx/media3/ui/PlayerControlView;"
private const val MEDIA_CONTROL_STATE = "Ldh2;"
private const val ANDROID_VIEW = "Landroid/view/View;"
private const val TIME_BAR_ID = 0x7f0a0189
private const val PLAYER_ROOT_ID = 0x7f0a03b4

private const val MARKER_PREFIX = "ginCricfyStage2Options"
private const val OPEN_SEARCH_HELPER = "ginStage2OpenSearch"
private const val CLOSE_SEARCH_HELPER = "ginStage2CloseSearch"
private const val TOGGLE_SEARCH_HELPER = "ginStage2ToggleSearch"
private const val HIDE_TV_SEARCH_HELPER = "ginStage2HideTvSearch"
private const val ACTION_SEARCH_HELPER = "ginStage2ActionSearch"
private const val CLOSE_TOGGLE_HELPER = "ginStage2CloseToggleSearch"
private const val RESOLVE_TV_ROOT_HELPER = "ginStage2ResolveTvPlayerRoot"
private const val IS_TV_HELPER = "ginStage2IsTvContext"
private const val PREFER_TIME_BAR_HELPER = "ginStage2PreferTimeBar"
private const val KEEP_TIME_BAR_HELPER = "ginStage2KeepTimeBar"

private val tvSearchClick = Fingerprint(definingClass = TV_TOGGLE, name = "onClick", returnType = "V", parameters = listOf(ANDROID_VIEW))
private val tvBackCallback = Fingerprint(definingClass = TV_BACK, name = "b", returnType = "V", parameters = emptyList())
private val menuExpand = Fingerprint(definingClass = MENU_ACTIONS, name = "onMenuItemActionExpand", returnType = "Z", parameters = listOf("Landroid/view/MenuItem;"))
private val menuCollapse = Fingerprint(definingClass = MENU_ACTIONS, name = "onMenuItemActionCollapse", returnType = "Z", parameters = listOf("Landroid/view/MenuItem;"))
private val playerShowController = Fingerprint(definingClass = MEDIA_PLAYER_VIEW, name = "j", returnType = "V", parameters = listOf("Z"))
private val playerControlVisibilityState = Fingerprint(definingClass = MEDIA_CONTROL_STATE, name = "i", returnType = "V", parameters = listOf("I"))
private val playerActivityConfiguration = Fingerprint(definingClass = PLAYER_ACTIVITY, name = "onConfigurationChanged", returnType = "V", parameters = listOf("Landroid/content/res/Configuration;"))
private val playerActivityResume = Fingerprint(definingClass = PLAYER_ACTIVITY, name = "onResume", returnType = "V", parameters = emptyList())

private fun methodRef(i: Instruction) = (i as? ReferenceInstruction)?.reference as? MethodReference
private fun fieldRef(i: Instruction) = (i as? ReferenceInstruction)?.reference as? FieldReference
private fun regA(i: Instruction) = (i as? OneRegisterInstruction)?.registerA
private fun regs(i: Instruction) = i as? FiveRegisterInstruction
private fun hex(value: Int) = "0x" + value.toUInt().toString(16)

private fun MutableClass.addStaticHelper(name: String, parameters: List<String>, returnType: String, registers: Int, body: String) {
    check(methods.none { it.name == name }) { "Stage 2 helper already exists: $name" }
    val args = parameters.map { ImmutableMethodParameter(it, emptySet(), null) }
    val helper = ImmutableMethod(
        type, name, args, returnType, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        emptySet(), emptySet(), MutableMethodImplementation(registers),
    ).toMutable()
    helper.addInstructions(0, body.trimIndent())
    check(methods.add(helper)) { "Cannot add Stage 2 helper $name" }
}

private fun MutableClass.addSearchHelpers() {
    addStaticHelper(OPEN_SEARCH_HELPER, listOf(SEARCH_VIEW), "V", 4, """
        const/4 v0, 0x0
        invoke-virtual {p0, v0}, $SEARCH_VIEW->setIconified(Z)V
        iget-object v0, p0, $SEARCH_VIEW->p:$SEARCH_TEXT
        if-eqz v0, :done
        invoke-virtual {v0}, $ANDROID_VIEW->requestFocus()Z
        const/4 v1, 0x1
        invoke-virtual {v0, v1}, $SEARCH_TEXT->setImeVisibility(Z)V
        :done
        return-void
    """)
    addStaticHelper(CLOSE_SEARCH_HELPER, listOf(SEARCH_VIEW), "V", 4, """
        iget-object v0, p0, $SEARCH_VIEW->p:$SEARCH_TEXT
        if-eqz v0, :clear_focus
        const/4 v1, 0x0
        invoke-virtual {v0, v1}, $SEARCH_TEXT->setImeVisibility(Z)V
        :clear_focus
        invoke-virtual {p0}, $SEARCH_VIEW->clearFocus()V
        return-void
    """)
    addStaticHelper(TOGGLE_SEARCH_HELPER, listOf(SEARCH_VIEW, "I", "Z"), "V", 5, """
        invoke-virtual {p0, p1}, $ANDROID_VIEW->setVisibility(I)V
        if-eqz p2, :open
        invoke-static {p0}, $MAIN->$CLOSE_SEARCH_HELPER($SEARCH_VIEW)V
        return-void
        :open
        invoke-static {p0}, $MAIN->$OPEN_SEARCH_HELPER($SEARCH_VIEW)V
        return-void
    """)
    addStaticHelper(HIDE_TV_SEARCH_HELPER, listOf(SEARCH_VIEW), "V", 3, """
        const/16 v0, 0x8
        invoke-virtual {p0, v0}, $ANDROID_VIEW->setVisibility(I)V
        invoke-static {p0}, $MAIN->$CLOSE_SEARCH_HELPER($SEARCH_VIEW)V
        return-void
    """)
    addStaticHelper(ACTION_SEARCH_HELPER, listOf("Landroid/view/MenuItem;", "Z"), "V", 4, """
        if-eqz p0, :done
        invoke-interface {p0}, Landroid/view/MenuItem;->getActionView()Landroid/view/View;
        move-result-object v0
        instance-of v1, v0, $SEARCH_VIEW
        if-eqz v1, :done
        check-cast v0, $SEARCH_VIEW
        if-eqz p1, :close
        invoke-static {v0}, $MAIN->$OPEN_SEARCH_HELPER($SEARCH_VIEW)V
        return-void
        :close
        invoke-static {v0}, $MAIN->$CLOSE_SEARCH_HELPER($SEARCH_VIEW)V
        :done
        return-void
    """)
    addStaticHelper(CLOSE_TOGGLE_HELPER, listOf(SEARCH_VIEW, "Z"), "V", 4, """
        if-eqz p1, :done
        invoke-static {p0}, $MAIN->$CLOSE_SEARCH_HELPER($SEARCH_VIEW)V
        :done
        return-void
    """)
}

private fun BytecodePatchContext.patchPhoneSearchExpansion() {
    val expand = menuExpand.repairedMethod
    val collapse = menuCollapse.repairedMethod
    check(expand.implementation?.registerCount == 4 && collapse.implementation?.registerCount == 4) {
        "Unexpected 7.6 toolbar SearchView action-listener registers."
    }
    val expandInsns = expand.instructions.toList()
    val collapseInsns = collapse.instructions.toList()
    check(expandInsns.firstOrNull()?.opcode == Opcode.INVOKE_VIRTUAL &&
        methodRef(expandInsns.first())?.name == "getClass" &&
        collapseInsns.firstOrNull()?.opcode == Opcode.INVOKE_VIRTUAL &&
        methodRef(collapseInsns.first())?.name == "getClass") {
        "Unexpected 7.6 toolbar SearchView action-listener prologue."
    }
    // At this entry point p1 is the SearchView menu item; p0 must remain the listener instance.
    expand.addInstructions(1, """
        const/4 v0, 0x1
        invoke-static {p1, v0}, $MAIN->$ACTION_SEARCH_HELPER(Landroid/view/MenuItem;Z)V
    """.trimIndent())
    collapse.addInstructions(1, """
        const/4 v0, 0x0
        invoke-static {p1, v0}, $MAIN->$ACTION_SEARCH_HELPER(Landroid/view/MenuItem;Z)V
    """.trimIndent())
}

private fun BytecodePatchContext.patchTvSearchToggle() {
    val method = tvSearchClick.repairedMethod
    val xs = method.instructions.toList()
    val searchLoads = xs.indices.filter { i ->
        val f = fieldRef(xs[i])
        xs[i].opcode == Opcode.IGET_OBJECT &&
            f?.definingClass == MAIN_BINDING && f.name == "k" && f.type == SEARCH_VIEW
    }
    check(searchLoads.size >= 2) { "Expected the verified tv_search reads in the TV toggle; found ${searchLoads.size}." }

    val visibilityCalls = xs.indices.filter { i ->
        val r = methodRef(xs[i])
        val call = regs(xs[i])
        if (xs[i].opcode != Opcode.INVOKE_VIRTUAL || r?.definingClass != ANDROID_VIEW ||
            r.name != "setVisibility" || r.returnType != "V" || r.parameterTypes.map(CharSequence::toString) != listOf("I") ||
            call?.registerCount != 2) false
        else searchLoads.any { load ->
            val searchReg = regA(xs[load])
            searchReg == call.registerC && load < i &&
                xs.subList(load + 1, i).none { ins ->
                    val f = fieldRef(ins)
                    ins.opcode == Opcode.IGET_OBJECT && f?.definingClass == MAIN_BINDING && f.name == "k"
                }
        }
    }
    check(visibilityCalls.size == 1) { "Expected one tv_search visibility toggle call; found ${visibilityCalls.size}." }
    val visibilityIndex = visibilityCalls.single()
    val visibilityCall = regs(xs[visibilityIndex])!!
    val searchReg = visibilityCall.registerC
    val visibilityReg = visibilityCall.registerD
    check(searchReg < 16 && visibilityReg < 16) { "Unexpected register shape at tv_search visibility toggle." }

    // The old-visible Boolean controls both the TV-top layout and whether the close or open path runs.
    val oldVisibleReg = (maxOf(0, visibilityIndex - 6) until visibilityIndex)
        .mapNotNull { i ->
            val ins = xs[i]
            if (ins.opcode == Opcode.IF_NEZ) regA(ins) else null
        }.lastOrNull() ?: error("Missing old-visible branch before tv_search visibility toggle.")
    check(oldVisibleReg < 16) { "Unexpected old-visible register at tv_search toggle." }

    method.replaceInstruction(
        visibilityIndex,
        "invoke-static {v$searchReg, v$visibilityReg, v$oldVisibleReg}, $MAIN->$TOGGLE_SEARCH_HELPER(${SEARCH_VIEW}IZ)V",
    )

    val requestSites = method.instructions.withIndex().filter { (_, ins) ->
        val r = methodRef(ins)
        val call = regs(ins)
        ins.opcode == Opcode.INVOKE_VIRTUAL && r?.definingClass == ANDROID_VIEW &&
            r.name == "requestFocus" && r.returnType == "Z" && r.parameterTypes.isEmpty() &&
            call?.registerCount == 1
    }
    check(requestSites.size == 1) { "Expected the one outer SearchView requestFocus after opening TV search." }
    val requestIndex = requestSites.single().index
    check(requestIndex > visibilityIndex &&
        method.instructions.take(requestIndex).any { ins ->
            val f = fieldRef(ins)
            ins.opcode == Opcode.IGET_OBJECT && f?.definingClass == MAIN_BINDING && f.name == "k" && f.type == SEARCH_VIEW
        }) { "The TV search focus call is not downstream of the verified tv_search toggle." }
    // The new helper already focuses SearchAutoComplete and shows its IME. Retain the stock outer
    // SearchView focus call afterward as a harmless fallback for TV launchers with different focus trees.
}

private fun BytecodePatchContext.patchTvSearchBack() {
    val method = tvBackCallback.repairedMethod
    val xs = method.instructions.toList()
    val calls = xs.indices.filter { i ->
        val f = fieldRef(xs[i])
        if (xs[i].opcode != Opcode.IGET_OBJECT || f?.definingClass != MAIN_BINDING || f.name != "k" || f.type != SEARCH_VIEW) false
        else (i + 1 until minOf(xs.size, i + 5)).any { j ->
            val r = methodRef(xs[j])
            val call = regs(xs[j])
            xs[j].opcode == Opcode.INVOKE_VIRTUAL && r?.definingClass == ANDROID_VIEW &&
                r.name == "setVisibility" && r.returnType == "V" && r.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                call?.registerCount == 2 && call.registerC == regA(xs[i]) &&
                (xs[j - 1] as? NarrowLiteralInstruction)?.narrowLiteral == 8
        }
    }
    check(calls.size == 1) { "Expected the unique TV Back hide of ActivityMainBinding.k; found ${calls.size}." }
    val fieldIndex = calls.single()
    val setVisibilityIndex = (fieldIndex + 1 until minOf(xs.size, fieldIndex + 5)).single { j ->
        val r = methodRef(xs[j])
        r?.definingClass == ANDROID_VIEW && r.name == "setVisibility" && xs[j].opcode == Opcode.INVOKE_VIRTUAL
    }
    val receiver = regs(xs[setVisibilityIndex] as Instruction)?.registerC
        ?: error("Missing SearchView receiver in TV Back hide call.")
    check(receiver < 16) { "Unexpected register at TV Back SearchView hide." }
    method.replaceInstruction(setVisibilityIndex, "invoke-static {v$receiver}, $MAIN->$HIDE_TV_SEARCH_HELPER($SEARCH_VIEW)V")
}

private fun MutableClass.addTvFocusHelpers() {
    addStaticHelper(IS_TV_HELPER, listOf("Landroid/content/Context;"), "Z", 5, """
        if-eqz p0, :not_tv
        invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
        move-result-object v0
        if-eqz v0, :check_features
        invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
        move-result-object v0
        if-eqz v0, :check_features
        iget v0, v0, Landroid/content/res/Configuration;->uiMode:I
        and-int/lit8 v0, v0, 0xf
        const/4 v1, 0x4
        if-ne v0, v1, :check_features
        const/4 v0, 0x1
        return v0
        :check_features
        invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;
        move-result-object v0
        if-eqz v0, :not_tv
        const-string v1, "android.software.leanback"
        invoke-virtual {v0, v1}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z
        move-result v1
        if-nez v1, :tv
        const-string v1, "android.hardware.type.television"
        invoke-virtual {v0, v1}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z
        move-result v1
        if-eqz v1, :not_tv
        :tv
        const/4 v0, 0x1
        return v0
        :not_tv
        const/4 v0, 0x0
        return v0
    """)
    addStaticHelper(RESOLVE_TV_ROOT_HELPER, listOf(ANDROID_VIEW), PLAYER_VIEW, 7, """
        move-object v0, p0
        const/16 v1, 0x10
        :parent_loop
        if-eqz v1, :not_found
        add-int/lit8 v1, v1, -0x1
        invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
        move-result-object v2
        instance-of v3, v2, Landroid/view/View;
        if-eqz v3, :not_found
        check-cast v2, Landroid/view/View;
        instance-of v3, v2, $PLAYER_VIEW
        if-eqz v3, :next_parent
        invoke-virtual {v2}, Landroid/view/View;->getId()I
        move-result v3
        const v4, ${hex(PLAYER_ROOT_ID)}
        if-ne v3, v4, :next_parent
        invoke-virtual {v2}, Landroid/view/View;->getContext()Landroid/content/Context;
        move-result-object v3
        invoke-static {v3}, $MEDIA_PLAYER_VIEW->$IS_TV_HELPER(Landroid/content/Context;)Z
        move-result v3
        if-eqz v3, :next_parent
        return-object v2
        :next_parent
        move-object v0, v2
        goto :parent_loop
        :not_found
        const/4 v0, 0x0
        return-object v0
    """)
    addStaticHelper(PREFER_TIME_BAR_HELPER, listOf(ANDROID_VIEW), "Z", 6, """
        invoke-static {p0}, $MEDIA_PLAYER_VIEW->$RESOLVE_TV_ROOT_HELPER($ANDROID_VIEW)$PLAYER_VIEW
        move-result-object v0
        if-eqz v0, :fallback
        const v1, ${hex(TIME_BAR_ID)}
        invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v1
        if-eqz v1, :fallback
        invoke-virtual {v1}, Landroid/view/View;->isShown()Z
        move-result v2
        if-eqz v2, :fallback
        invoke-virtual {v1}, Landroid/view/View;->isEnabled()Z
        move-result v2
        if-eqz v2, :fallback
        invoke-virtual {v1}, Landroid/view/View;->isFocusable()Z
        move-result v2
        if-eqz v2, :fallback
        invoke-virtual {v1}, Landroid/view/View;->requestFocus()Z
        move-result v2
        if-eqz v2, :fallback
        return v2
        :fallback
        invoke-virtual {p0}, Landroid/view/View;->requestFocus()Z
        move-result v0
        return v0
    """)
    addStaticHelper(KEEP_TIME_BAR_HELPER, listOf(ANDROID_VIEW), "Z", 6, """
        invoke-static {p0}, $MEDIA_PLAYER_VIEW->$RESOLVE_TV_ROOT_HELPER($ANDROID_VIEW)$PLAYER_VIEW
        move-result-object v0
        if-eqz v0, :fallback
        const v1, ${hex(TIME_BAR_ID)}
        invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v1
        if-eqz v1, :fallback
        invoke-virtual {v1}, Landroid/view/View;->isShown()Z
        move-result v2
        if-eqz v2, :fallback
        invoke-virtual {v1}, Landroid/view/View;->isEnabled()Z
        move-result v2
        if-eqz v2, :fallback
        invoke-virtual {v1}, Landroid/view/View;->isFocusable()Z
        move-result v2
        if-eqz v2, :fallback
        invoke-virtual {v0}, Landroid/view/View;->findFocus()Landroid/view/View;
        move-result-object v2
        if-ne v1, v2, :fallback
        const/4 v0, 0x1
        return v0
        :fallback
        invoke-virtual {p0}, Landroid/view/View;->requestFocus()Z
        move-result v0
        return v0
    """)
}

private fun BytecodePatchContext.patchTvInitialFocus() {
    val method = playerShowController.repairedMethod
    val xs = method.instructions.toList()
    val sites = xs.indices.filter { i ->
        if (i < 2 || xs[i].opcode != Opcode.INVOKE_VIRTUAL) false
        else {
            val focus = methodRef(xs[i])
            val invocation = regs(xs[i])
            val field = fieldRef(xs[i - 2])
            xs[i - 2].opcode == Opcode.IGET_OBJECT &&
                field?.definingClass == MEDIA_CONTROL_VIEW && field.name == "v" && field.type == "Landroid/widget/ImageView;" &&
                xs[i - 1].opcode == Opcode.IF_EQZ && regA(xs[i - 1]) == regA(xs[i - 2]) &&
                focus?.definingClass == ANDROID_VIEW && focus.name == "requestFocus" && focus.returnType == "Z" &&
                focus.parameterTypes.isEmpty() && invocation?.registerCount == 1 && invocation.registerC == regA(xs[i - 2])
        }
    }
    check(sites.size == 1) { "Expected the unique Media3 controller focus request in PlayerView.j(Z); found ${sites.size}." }
    val callIndex = sites.single()
    val buttonRegister = regs(xs[callIndex])!!.registerC
    check(buttonRegister < 16) { "Unexpected register for Media3 controller focus request." }
    val owner = mutableClassDefBy(MEDIA_PLAYER_VIEW)
    owner.addTvFocusHelpers()
    method.replaceInstruction(
        callIndex,
        "invoke-static {v$buttonRegister}, $MEDIA_PLAYER_VIEW->$PREFER_TIME_BAR_HELPER($ANDROID_VIEW)Z",
    )
}

private fun BytecodePatchContext.patchTvSelectedSourceFocus() {
    val method = playerControlVisibilityState.repairedMethod
    val xs = method.instructions.toList()
    check(xs.any { ins ->
        val f = fieldRef(ins)
        ins.opcode == Opcode.IGET_OBJECT && f?.definingClass == MEDIA_PLAYER_VIEW && f.name == "u" && f.type == "Lai2;"
    } && xs.any { ins ->
        val f = fieldRef(ins)
        ins.opcode == Opcode.IGET_OBJECT && f?.definingClass == PLAYER_VIEW && f.name == "M" &&
            f.type == "Lcom/google/android/material/chip/ChipGroup;"
    }) { "Missing verified 7.6 TV controller-visibility/source-chip callback context." }
    val sites = xs.indices.filter { i ->
        if (i < 2 || xs[i].opcode != Opcode.INVOKE_VIRTUAL) false
        else {
            val focus = methodRef(xs[i])
            val invoke = regs(xs[i])
            val cast = xs[i - 2]
            val castType = ((cast as? ReferenceInstruction)?.reference as? TypeReference)?.type
            val branch = xs[i - 1]
            cast.opcode == Opcode.CHECK_CAST && castType == ANDROID_VIEW &&
                branch.opcode == Opcode.IF_EQZ && regA(branch) == regA(cast) &&
                focus?.definingClass == ANDROID_VIEW && focus.name == "requestFocus" && focus.returnType == "Z" &&
                focus.parameterTypes.isEmpty() && invoke?.registerCount == 1 && invoke.registerC == regA(cast)
        }
    }
    check(sites.size == 1) { "Expected the unique selected-source requestFocus in dh2.i(I); found ${sites.size}." }
    val callIndex = sites.single()
    val chipRegister = regs(xs[callIndex])!!.registerC
    check(chipRegister < 16) { "Unexpected selected-chip focus register in dh2.i(I)." }
    val owner = mutableClassDefBy(MEDIA_PLAYER_VIEW)
    check(owner.methods.any { it.name == PREFER_TIME_BAR_HELPER } && owner.methods.any { it.name == KEEP_TIME_BAR_HELPER }) {
        "Missing Stage 2 Android TV focus helpers."
    }
    method.replaceInstruction(
        callIndex,
        "invoke-static {v$chipRegister}, $MEDIA_PLAYER_VIEW->$KEEP_TIME_BAR_HELPER($ANDROID_VIEW)Z",
    )
}

private fun MutableClass.addPlayerSetPlayerOverride() {
    check(superclass == MEDIA_PLAYER_VIEW) { "CricfyPlayerView no longer directly extends Media3 PlayerView." }
    val descriptor = listOf("Ljg2;")
    check(methods.none { it.name == "setPlayer" && it.parameterTypes.map(CharSequence::toString) == descriptor }) {
        "CricfyPlayerView.setPlayer(Ljg2;)V already exists; refusing to replace it."
    }
    val implementation = MutableMethodImplementation(3)
    val helper = ImmutableMethod(
        type, "setPlayer", listOf(ImmutableMethodParameter("Ljg2;", emptySet(), null)), "V",
        AccessFlags.PUBLIC.value, emptySet(), emptySet(), implementation,
    ).toMutable()
    helper.addInstructions(0, """
        const/4 v0, 0x0
        invoke-virtual {p0, v0}, $MEDIA_PLAYER_VIEW->setControllerAutoShow(Z)V
        invoke-super {p0, p1}, $MEDIA_PLAYER_VIEW->setPlayer(Ljg2;)V
        invoke-virtual {p0}, $MEDIA_PLAYER_VIEW->c()V
        return-void
    """.trimIndent())
    check(methods.add(helper)) { "Cannot add stream-open control policy override." }
}

private fun BytecodePatchContext.patchFullscreenControlState() {
    val config = playerActivityConfiguration.repairedMethod
    val resume = playerActivityResume.repairedMethod
    Stage2Correction.hideAfterFullscreen(config, "onConfigurationChanged")
    Stage2Correction.hideAfterFullscreen(resume, "onResume")
}

private fun BytecodePatchContext.applyStage2(fixSearch: Boolean, hideControls: Boolean, tvControls: Boolean) {
    check(
        packageMetadata.packageName == "com.cricfytv.sports" &&
            packageMetadata.versionName == "7.6" &&
            packageMetadata.versionCode == "56",
    ) { "This patch only supports CRICFy TV 7.6 (versionCode 56)." }

    val stage2Owner = classDefBy(MAIN)
    val pristine = stage2Owner.methods.none { it.name.startsWith("ginStage2") }
    val markerToAdd = checkOptionMarker(MAIN, MARKER_PREFIX, listOf(fixSearch, hideControls, tvControls), pristine = pristine)
    if (markerToAdd == null) return

    if (fixSearch) {
        // SearchView uses field p in the supported build; verify the IME contract before editing.
        val searchClass = classDefBy(SEARCH_VIEW)
        check(searchClass.fields.any { it.name == "p" && it.type == SEARCH_TEXT }) {
            "Missing the exact 7.6 SearchView.p SearchAutoComplete field."
        }
        check(searchClass.methods.any { m ->
            m.name == "setIconified" && m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                m.implementation?.instructions?.any { ins ->
                    val r = methodRef(ins)
                    r?.definingClass == SEARCH_TEXT && r.name == "setImeVisibility" &&
                        r.returnType == "V" && r.parameterTypes.map(CharSequence::toString) == listOf("Z")
                } == true
        }) { "SearchView.setIconified no longer configures the SearchAutoComplete IME." }
        val owner = mutableClassDefBy(MAIN)
        owner.addSearchHelpers()
        Stage2Correction.categorySearch(this, fixSearch)
        patchPhoneSearchExpansion()
        patchTvSearchToggle()
        patchTvSearchBack()
    }

    if (hideControls) {
        repairClassPayloads(PLAYER_VIEW)
        val playerView = mutableClassDefBy(PLAYER_VIEW)
        playerView.addPlayerSetPlayerOverride()
        patchFullscreenControlState()
    }

    if (tvControls) {
        // Repair protected/media classes before obtaining mutable methods. All subsequent edits are
        // guarded by the exact callback shapes observed in the 7.6 disassembly.
        repairClassPayloads(MEDIA_PLAYER_VIEW, MEDIA_CONTROL_STATE)
        patchTvInitialFocus()
        patchTvSelectedSourceFocus()
    }

    addOptionMarker(MAIN, markerToAdd)
}

@Suppress("unused")
val cricfySearchPlaybackExperiencePatch = bytecodePatch(
    name = "Improve Search & Playback Experience",
    description = "Fixes search focus, hides playback controls at stream open and fullscreen changes, improves Android TV control focus, and hides the player app logo. Choose each change independently.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRICFY_TV)

    val fixSearchFocus by booleanOption(
        key = "fixSearchFocus",
        default = true,
        title = "Fix search keyboard focus",
        description = "Focuses the search input when opened and dismisses the keyboard when search closes.",
    )
    val hideControlsOnOpen by booleanOption(
        key = "hideControlsOnOpen",
        default = true,
        title = "Hide playback controls at stream open",
        description = "Hides controls at stream open and after entering or exiting fullscreen. Tap the player to show them; PiP behavior is unchanged.",
    )
    val improveTvControls by booleanOption(
        key = "improveTvControls",
        default = true,
        title = "Improve Android TV playback controls",
        description = "Prefers the seekbar when controls open on TV and avoids stealing focus from it. Seeking depends on the stream.",
    )

    PlayerLogoOption.install(this) { context ->
        context.applyStage2(
            fixSearch = fixSearchFocus == true,
            hideControls = hideControlsOnOpen == true,
            tvControls = improveTvControls == true,
        )
    }
}
