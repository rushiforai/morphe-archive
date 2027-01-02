package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY
import me.toidicakhia.patches.util.requireLocalRegisters

private const val PATCH = "Hide upsell and referral UI"
private const val SUBSCRIBE_TO_WARP_ID = 0x7f0a036a
private const val INVITE_BUTTON_ID = 0x7f0a019a
private const val REFER_FRIEND_ID = 0x7f0a028b
private const val SHARE_WARP_ID = 0x7f0a0324
private const val SHARE_WARP_SEPARATOR_ID = 0x7f0a0325
private const val UPGRADE_TO_UNLIMITED_ID = 0x7f0a03c6
private const val UPGRADE_TO_UNLIMITED_SEPARATOR_ID = 0x7f0a03c7
private const val WARP_DESCRIPTION_LABEL_ID = 0x7f0a03e9
private const val WARP_DESCRIPTION_LABEL2_ID = 0x7f0a03ea
private const val WARP_PLUS_BODY_DESCRIPTION_ID = 0x7f0a03ef
private const val REFERRAL_DATA_EARNED_ID = 0x7f0a03f1
private const val REFERRAL_COUNT_ID = 0x7f0a03f2
private const val DRAWER_HEADER_ID = 0x7f0a012a
private const val ACCOUNT_BINDING = "Lcom/cloudflare/app/databinding/FragmentAccountPersonalBinding;"
private const val SETTINGS_BINDING = "Lcom/cloudflare/app/databinding/ActivityWarpSettingsBinding;"
private const val SETTINGS_ACTIVITY = "Lcom/cloudflare/app/presentation/settings/WarpSettingsActivity;"

// layout_drawer_warp_header: LinearLayout(drawerHeader) > [TextView WARP+, TextView "Upgrade for an
// even better Internet"] - the upgrade line has no id, so hide the second child of the header.
private val HIDE_DRAWER_HEADER_UPSELL = """
    const v1, 0x${DRAWER_HEADER_ID.toString(16)}
    invoke-virtual {p1, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;
    move-result-object v0
    check-cast v0, Landroid/view/ViewGroup;
    const/4 v1, 0x1
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;
    move-result-object v0
    const/16 v1, 0x8
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
""".trimIndent()

// fragment_drawer_warp_plus_unlimited: root LinearLayout(drawerHeader) > [TextView "Give your
// friends a better Internet too.", Button Share] - the referral label has no id.
private val HIDE_UNLIMITED_REFERRAL_LABEL = """
    iget-object v0, p0, Lcom/cloudflare/app/presentation/warp/dashboarddrawer/WarpPlusUnlimitedDrawerFragment;->u:Lcom/cloudflare/app/databinding/FragmentDrawerWarpPlusUnlimitedBinding;
    iget-object v0, v0, Lcom/cloudflare/app/databinding/FragmentDrawerWarpPlusUnlimitedBinding;->a:Landroid/widget/Button;
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
    move-result-object v0
    check-cast v0, Landroid/view/ViewGroup;
    const/4 p2, 0x0
    invoke-virtual {v0, p2}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;
    move-result-object v0
    const/16 p2, 0x8
    invoke-virtual {v0, p2}, Landroid/view/View;->setVisibility(I)V
""".trimIndent()

private fun hideViewSmali(viewId: Int, useSecondLocal: Boolean): String {
    val visibilityRegister = if (useSecondLocal) "v1" else "p1"
    return """
        const v0, 0x${viewId.toString(16)}
        invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v0
        const/16 $visibilityRegister, 0x8
        invoke-virtual {v0, $visibilityRegister}, Landroid/view/View;->setVisibility(I)V
    """.trimIndent()
}

@Suppress("unused")
val hideUpsellPatch = patch(
    name = PATCH,
    description = "Hides WARP+ subscribe, invite and refer-friend buttons in the WARP drawer fragments while keeping the DNS mode switch intact.",
    default = false,
) {
    compatibleWith(WARP_COMPATIBILITY)
    dependsOn(warpAboutPatch)
    dependsOn(warpExtraPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val drawerFragmentClass = "Lcom/cloudflare/app/presentation/warp/dashboarddrawer/WarpDrawerFragment;"
        val unlimitedDrawerFragmentClass = "Lcom/cloudflare/app/presentation/warp/dashboarddrawer/WarpPlusUnlimitedDrawerFragment;"
        val targets = listOf(
            drawerFragmentClass to listOf(SUBSCRIBE_TO_WARP_ID, WARP_DESCRIPTION_LABEL_ID, WARP_DESCRIPTION_LABEL2_ID),
            "Lcom/cloudflare/app/presentation/warp/dashboarddrawer/WarpPlusDrawerFragment;" to listOf(SUBSCRIBE_TO_WARP_ID, INVITE_BUTTON_ID, WARP_PLUS_BODY_DESCRIPTION_ID),
            unlimitedDrawerFragmentClass to listOf(REFER_FRIEND_ID),
        )
        for ((classType, ids) in targets) {
            val classDef = mutableClassDefBy(classType)
            val onViewCreated = classDef.methods.firstOrNull {
                it.name == "onViewCreated" && it.parameterTypes.size == 2
            } ?: throw PatchException("$PATCH: onViewCreated not found in $classType")
            val instructions = onViewCreated.implementation!!.instructions
            val superIndex = instructions.indexOfFirst { instruction ->
                instruction is ReferenceInstruction &&
                    instruction.reference.toString().contains("DrawerFragment;->onViewCreated(")
            }
            if (superIndex < 0) {
                throw PatchException("$PATCH: super onViewCreated call not found in $classType")
            }
            // v0 is always a local register; v1 is only a local when locals >= 2.
            val localCount = onViewCreated.implementation!!.registerCount - 3
            val useSecondLocal = localCount >= 2
            if (!useSecondLocal && ids.size > 1) {
                throw PatchException("$PATCH: not enough local registers in $classType")
            }
            val hideIds = ids.joinToString("\n") { hideViewSmali(it, useSecondLocal) }
            val hideBlock = when (classType) {
                drawerFragmentClass -> HIDE_DRAWER_HEADER_UPSELL + "\n" + hideIds
                unlimitedDrawerFragmentClass -> HIDE_UNLIMITED_REFERRAL_LABEL + "\n" + hideIds
                else -> hideIds
            }
            onViewCreated.requireLocalRegisters(1, PATCH)
            val block = """
                invoke-static {}, $WARP_EXTRA_RUNTIME->hideUpsell()Z
                move-result v0
                if-eqz v0, :warp_extra_hide_continue
                $hideBlock
                :warp_extra_hide_continue
            """.trimIndent()
            // Inject after super.onViewCreated so p1 (the view parameter) is free to reuse
            // as the visibility constant in methods with a single local register.
            onViewCreated.addInstructions(superIndex + 1, block)
        }

        // The Account page share promo is server-independent; hide it on creation and
        // override its always-visible update in observeAppState$1.
        val accountFragment = mutableClassDefBy(
            "Lcom/cloudflare/app/presentation/settings/account/AccountPersonalFragment;",
        )
        val accountOnViewCreated = accountFragment.methods.firstOrNull {
            it.name == "onViewCreated" && it.parameterTypes.size == 2
        } ?: throw PatchException("$PATCH: AccountPersonalFragment.onViewCreated not found")
        val accountInstructions = accountOnViewCreated.implementation!!.instructions
        val accountSuperIndex = accountInstructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                instruction.reference.toString().contains("Fragment;->onViewCreated(")
        }
        if (accountSuperIndex < 0) {
            throw PatchException("$PATCH: AccountPersonalFragment super onViewCreated not found")
        }
        val accountLocals = accountOnViewCreated.implementation!!.registerCount - 3
        if (accountLocals < 2) {
            throw PatchException("$PATCH: not enough local registers in AccountPersonalFragment")
        }
        val accountHideBlock = listOf(
            SHARE_WARP_ID,
            SHARE_WARP_SEPARATOR_ID,
            UPGRADE_TO_UNLIMITED_ID,
            UPGRADE_TO_UNLIMITED_SEPARATOR_ID,
            WARP_DESCRIPTION_LABEL_ID,
            REFERRAL_DATA_EARNED_ID,
            REFERRAL_COUNT_ID,
        ).joinToString("\n") { hideViewSmali(it, true) }
        val accountBlock = """
            invoke-static {}, $WARP_EXTRA_RUNTIME->hideUpsell()Z
            move-result v0
            if-eqz v0, :warp_extra_hide_continue
            $accountHideBlock
            :warp_extra_hide_continue
        """.trimIndent()
        accountOnViewCreated.addInstructions(accountSuperIndex + 1, accountBlock)

        val observerClass = mutableClassDefBy(
            "Lcom/cloudflare/app/presentation/settings/account/AccountPersonalFragment\$observeAppState\$1;",
        )
        val observerInvoke = observerClass.methods.firstOrNull {
            it.name == "invoke" && it.returnType == "Ljava/lang/Object;"
        } ?: throw PatchException("$PATCH: AccountPersonalFragment observer invoke not found")
        val observerInstructions = observerInvoke.implementation!!.instructions
        val goneRegister = observerInstructions.firstOrNull { instruction ->
            instruction is NarrowLiteralInstruction &&
                instruction.narrowLiteral == 8 &&
                (instruction.opcode == Opcode.CONST_4 || instruction.opcode == Opcode.CONST_16)
        }?.let { (it as OneRegisterInstruction).registerA }
            ?: throw PatchException("$PATCH: AccountPersonalFragment gone constant not found")

        // These binding fields hold the upsell / referral widgets:
        // h share row, i share separator, k "Upgrade to UNLIMITED", l its separator,
        // m "Upgrade to WARP+..." subtitle, n "%s data earned", o "From %s referrals".
        val hiddenFields = setOf("h", "i", "k", "l", "m", "n", "o")
        fun isHiddenField(value: Instruction): Boolean {
            if (value !is ReferenceInstruction) return false
            val field = value.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference ?: return false
            if (field.definingClass != ACCOUNT_BINDING || field.name !in hiddenFields) return false
            return true
        }
        fun hiddenReceiverBefore(index: Int, receiver: Int): Boolean {
            // The observer loads the binding field into the receiver register and immediately
            // calls either View.setVisibility or ViewExtensionsKt show/hide on it.
            for (back in 1..3) {
                val j = index - back
                if (j < 0) break
                val prev = observerInstructions[j]
                if (isHiddenField(prev)) {
                    val dest = (prev as OneRegisterInstruction).registerA
                    return dest == receiver
                }
            }
            return false
        }

        var patchedObserver = 0
        for (index in observerInstructions.indices) {
            val current = observerInstructions[index]
            if (current !is ReferenceInstruction) continue
            val method = current.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference ?: continue
            if (method.definingClass == "Landroid/view/View;" &&
                method.name == "setVisibility" &&
                current.opcode == Opcode.INVOKE_VIRTUAL &&
                method.parameterTypes.size == 1
            ) {
                val receiver = (current as FiveRegisterInstruction).registerC
                val visibility = (current as FiveRegisterInstruction).registerD
                if (hiddenReceiverBefore(index, receiver)) {
                    observerInvoke.replaceInstruction(
                        index,
                        "invoke-static {v$receiver, v$visibility}, $WARP_EXTRA_RUNTIME->applyUpsellVisibility(Landroid/view/View;I)V",
                    )
                    patchedObserver++
                }
            } else if (method.definingClass == "Lcom/cloudflare/app/helpers/ViewExtensionsKt;" &&
                method.name == "f" &&
                current.opcode == Opcode.INVOKE_STATIC &&
                method.parameterTypes.size == 1
            ) {
                val receiver = (current as FiveRegisterInstruction).registerC
                if (hiddenReceiverBefore(index, receiver)) {
                    observerInvoke.replaceInstruction(
                        index,
                        "invoke-static {v$receiver}, $WARP_EXTRA_RUNTIME->showUpsellView(Landroid/view/View;)V",
                    )
                    patchedObserver++
                }
            }
        }
        if (patchedObserver == 0) {
            throw PatchException("$PATCH: AccountPersonalFragment upsell visibility call not found")
        }

        // Settings screen: the upgrade banner and referral card share the
        // warpPlusButtonsContainer (binding.k). Hide it on creation and make the
        // view-state update hide it instead of showing it for free accounts.
        val settingsActivity = mutableClassDefBy(SETTINGS_ACTIVITY)
        val onCreate = settingsActivity.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.size == 1 && it.returnType == "V"
        } ?: throw PatchException("$PATCH: WarpSettingsActivity.onCreate not found")
        val onCreateInstructions = onCreate.implementation!!.instructions
        val setContentViewIndex = onCreateInstructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                instruction.reference.toString().contains("Landroidx/appcompat/app/AppCompatActivity;->setContentView(Landroid/view/View;)V")
        }
        if (setContentViewIndex < 0) {
            throw PatchException("$PATCH: WarpSettingsActivity setContentView not found")
        }
        onCreate.addInstructions(
            setContentViewIndex + 1,
            """
                iget-object v1, v0, $SETTINGS_ACTIVITY->r:Lcom/cloudflare/app/databinding/ActivityWarpSettingsBinding;
                iget-object v1, v1, $SETTINGS_BINDING->k:Landroid/widget/LinearLayout;
                invoke-static {v1}, $WARP_EXTRA_RUNTIME->hideUpsellView(Landroid/view/View;)V
            """.trimIndent(),
        )

        val viewStateMethod = settingsActivity.methods.firstOrNull {
            it.name == "i" &&
                it.returnType == "V" &&
                it.parameterTypes.size == 2 &&
                it.parameterTypes[0] == SETTINGS_ACTIVITY
        } ?: throw PatchException("$PATCH: WarpSettingsActivity view-state method not found")
        val viewStateInstructions = viewStateMethod.implementation!!.instructions
        var upsellShowIndex = -1
        for (index in viewStateInstructions.indices) {
            val instruction = viewStateInstructions[index]
            if (instruction is ReferenceInstruction && instruction.reference is com.android.tools.smali.dexlib2.iface.reference.FieldReference) {
                val field = instruction.reference as com.android.tools.smali.dexlib2.iface.reference.FieldReference
                if (field.definingClass == SETTINGS_BINDING && field.name == "k") {
                    upsellShowIndex = index
                    continue
                }
            }
            if (upsellShowIndex < 0 || index > upsellShowIndex + 4) continue
            if (instruction is ReferenceInstruction && instruction.reference is com.android.tools.smali.dexlib2.iface.reference.MethodReference) {
                val method = instruction.reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
                if (method.definingClass == "Lcom/cloudflare/app/helpers/ViewExtensionsKt;" &&
                    method.name == "f" &&
                    method.parameterTypes.size == 1
                ) {
                    val receiver = (instruction as FiveRegisterInstruction).registerC
                    viewStateMethod.replaceInstruction(
                        index,
                        "invoke-static {v$receiver}, $WARP_EXTRA_RUNTIME->showUpsellView(Landroid/view/View;)V",
                    )
                    upsellShowIndex = -1
                    break
                }
            }
        }
        if (upsellShowIndex >= 0) {
            throw PatchException("$PATCH: WarpSettingsActivity upsell container show call not found")
        }
    }
}
