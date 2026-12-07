/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.patches.threads.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.zaxor.patches.threads.misc.extension.enableStatus
import app.zaxor.patches.threads.misc.extension.requireLocals
import app.zaxor.patches.threads.misc.extension.requireStatusMethod
import app.zaxor.patches.threads.misc.extension.threadsExtensionPatch
import app.zaxor.patches.threads.misc.settings.settingsPatch
import app.zaxor.patches.threads.util.getReference
import app.zaxor.patches.threads.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Hide feed trends & promo cards"
private const val PROMO_HOOK = "$EXTENSION_PACKAGE/feed/FeedTrendsPromo;"
private const val TRENDS_REPO = "Lcom/instagram/barcelona/feed/trends/CommunityTrendsTickerRepository;"
private const val WELCOME_USE_CASE = "Lcom/instagram/barcelona/feed/viewmodel/WelcomeCardUseCase;"

@Suppress("unused")
val hideFeedTrendsPromoPatch = bytecodePatch(
    name = PATCH,
    description = "Adds 4 independent Feed switches to hide trending topic cards & ticker, communities/channels promos, " +
        "surveys/upsells/welcome cards, and cross-app Reels & shopping units. All start off in Threads X0R settings > Feed.",
    default = true,
) {
    category("Feed")
    dependsOn(settingsPatch)
    dependsOn(feedPageFilterPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("hideFeedTrendsPromo")

        // 1. Optional kept-class hook: CommunityTrendsTickerRepository fetch(Z)V
        val trendsClass = mutableClassDefByOrNull(TRENDS_REPO)
        if (trendsClass != null) {
            val fetchMethod = trendsClass.methods.filter { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameterTypes.map { it.toString() } == listOf("Z") &&
                    m.implementation?.instructions?.any {
                        it.opcode == Opcode.NEW_INSTANCE &&
                            it.getReference<TypeReference>()?.type?.contains("CommunityTrendsTickerRepository\$fetch") == true
                    } == true
            }.singleOrPatchException("$PATCH: trends ticker fetch method in $TRENDS_REPO")

            fetchMethod.requireLocals(PATCH, 1)
            fetchMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $PROMO_HOOK->blockTrendsTicker()Z
                    move-result v0
                    if-eqz v0, :proceed
                    return-void
                """,
                ExternalLabel("proceed", fetchMethod.getInstruction(0)),
            )
        }

        // 2. Optional kept-class hook: WelcomeCardUseCase suspend entry returning Unit
        val welcomeClass = mutableClassDefByOrNull(WELCOME_USE_CASE)
        if (welcomeClass != null) {
            val entry = welcomeClass.methods.filter { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.name != "<init>" &&
                    m.returnType == "Ljava/lang/Object;" &&
                    m.parameterTypes.size == 1 &&
                    m.implementation != null
            }.singleOrPatchException("$PATCH: welcome card use-case method in $WELCOME_USE_CASE")

            val done = entry.selfTypedAnswers().singleOrNull()
                ?: throw PatchException("$PATCH: $WELCOME_USE_CASE->${entry.name} has no single Unit singleton return")
            entry.requireLocals(PATCH, 1)
            entry.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $PROMO_HOOK->blockWelcomeCard()Z
                    move-result v0
                    if-eqz v0, :proceed
                    sget-object v0, $done
                    return-object v0
                """,
                ExternalLabel("proceed", entry.getInstruction(0)),
            )
        }

        enableStatus("hideFeedTrendsPromo")
    }
}
