/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/gmail/privacy/GmailAccountSwitcherVisibilityPatch.kt
// Inspired by https://github.com/Mlkem/Morphe (GPL-3.0): ca.mlkem.gmail.GmailPatches
// Modified by https://github.com/k4z3x0r/kazexor-patches
// Modernized for Gmail X0R with 100% structural discovery (zero hardcoded R8 class or method names).

package app.zaxor.patches.gmail.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.zaxor.patches.gmail.settings.gmailSettingsMenuPatch
import app.zaxor.patches.gmail.shared.GmailConstants.ACCOUNT_VIS_CLASS
import app.zaxor.patches.gmail.shared.GmailConstants.CATEGORY_PRIVACY
import app.zaxor.patches.gmail.shared.GmailConstants.COMPATIBILITY_GMAIL
import app.zaxor.patches.gmail.shared.GmailConstants.EXTENSION_MPE
import app.zaxor.patches.gmail.shared.GmailFeatureId
import app.zaxor.patches.gmail.shared.gmailMethodsUsing
import app.zaxor.patches.gmail.shared.gmailSingle
import app.zaxor.patches.gmail.shared.markGmailFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

private const val ACCOUNT_MENU_MANAGER_PREFIX = "AccountMenuManager{applicationContext="

@Suppress("unused")
val gmailAccountSwitcherVisibilityPatch = bytecodePatch(
    name = "Account switcher visibility",
    description = "Hide or show individual accounts in Gmail's account switcher via Gmail X0R Settings without removing accounts or stopping mail sync (GPL-3.0 credit: https://github.com/Mlkem/Morphe).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_PRIVACY)
    dependsOn(gmailSettingsMenuPatch)
    extendWith(EXTENSION_MPE)

    execute {
        markGmailFeatureApplied(GmailFeatureId.ACCOUNT_SWITCHER_VISIBILITY)

        val managerClass = gmailMethodsUsing(setOf(ACCOUNT_MENU_MANAGER_PREFIX))
            .gmailSingle(ACCOUNT_MENU_MANAGER_PREFIX, "OneGoogle AccountMenuManager")
            .classDef
        val managerCtor = managerClass.methods.firstOrNull {
            it.name == "<init>" && it.parameterTypes.size >= 4 &&
                it.parameterTypes[0].toString() == "Landroid/content/Context;"
        } ?: throw PatchException("Gmail Account visibility: AccountMenuManager constructor changed shape")

        val wrapperType = managerCtor.parameterTypes[1].toString()
        val converterType = managerCtor.parameterTypes[2].toString()
        val wrapperClass = classDefByOrNull(wrapperType)
            ?: throw PatchException("Gmail Account visibility: AccountsModelWrapper $wrapperType not found")

        val implField = wrapperClass.fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) }
            ?: throw PatchException("Gmail Account visibility: AccountsModelWrapper delegate field changed")
        val implType = implField.type
        val implClass = mutableClassDefBy(implType)

        val converterField = implClass.fields.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == converterType
        } ?: throw PatchException("Gmail Account visibility: AccountsModelImpl lacks converter $converterType")

        val selectedGetter = implClass.methods.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.implementation != null &&
                it.parameterTypes.isEmpty() &&
                it.returnType == "Ljava/lang/Object;"
        } ?: throw PatchException("Gmail Account visibility: AccountsModelImpl lacks ()Object selected-account getter")

        data class ListTarget(val method: MutableMethod, val listType: String, val copyOfName: String)
        val listCandidates = implClass.methods.mapNotNull { m ->
            if (AccessFlags.STATIC.isSet(m.accessFlags) ||
                m.implementation == null ||
                m.parameterTypes.isNotEmpty() ||
                m.name == "<init>"
            ) return@mapNotNull null
            val ret = m.returnType
            if (!ret.startsWith("L") || ret == "Ljava/lang/Object;" || ret == "Ljava/lang/String;") return@mapNotNull null
            val retCls = classDefByOrNull(ret) ?: return@mapNotNull null
            val copyOf = retCls.methods.firstOrNull { cm ->
                AccessFlags.STATIC.isSet(cm.accessFlags) &&
                    cm.returnType == ret &&
                    cm.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/Collection;")
            } ?: return@mapNotNull null
            ListTarget(m, ret, copyOf.name)
        }
        val target = listCandidates.singleOrNull()
            ?: throw PatchException("Gmail Account visibility: expected 1 ImmutableList getter, found ${listCandidates.size}")

        val originalName = target.method.name
        val originalMethod = target.method
        val allInvokeOp = if (AccessFlags.PRIVATE.isSet(originalMethod.accessFlags)) "invoke-direct" else "invoke-virtual"
        val selectedInvokeOp = if (AccessFlags.PRIVATE.isSet(selectedGetter.accessFlags)) "invoke-direct" else "invoke-virtual"
        val wrapperMethod = MutableMethod(
            ImmutableMethod(
                originalMethod.definingClass,
                originalName,
                originalMethod.parameters,
                originalMethod.returnType,
                originalMethod.accessFlags,
                originalMethod.annotations,
                originalMethod.hiddenApiRestrictions,
                ImmutableMethodImplementation(4, emptyList(), emptyList(), emptyList()),
            ),
        ).apply {
            addInstructions(
                0,
                """
                    $allInvokeOp { p0 }, $implType->zaxorAllAccounts()${target.listType}
                    move-result-object v0
                    $selectedInvokeOp { p0 }, $implType->${selectedGetter.name}()Ljava/lang/Object;
                    move-result-object v1
                    iget-object v2, p0, $implType->${converterField.name}:$converterType
                    invoke-static { v0, v1, v2 }, $ACCOUNT_VIS_CLASS->filterSwitcherAccounts(Ljava/util/List;Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/List;
                    move-result-object v0
                    invoke-static { v0 }, ${target.listType}->${target.copyOfName}(Ljava/util/Collection;)${target.listType}
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
            )
        }
        originalMethod.setName("zaxorAllAccounts")
        implClass.methods.add(wrapperMethod)
    }
}
