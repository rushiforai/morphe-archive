/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.crimera.patches.instagram.misc.metaai

import app.crimera.patches.instagram.misc.hookFlags.hookFlagsPatch
import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.addFlags
import app.crimera.patches.instagram.utils.enableSettings
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideMetaAiPatch =
    bytecodePatch(
        name = HIDE_META_AI_PATCH_NAME,
        description = "Removes Meta AI across search bars, DMs, home top bar, reels menus, share sheet, profile, stories, feed, and restyle credits.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_INSTAGRAM)
        dependsOn(settingsPatch, hookFlagsPatch)

        execute {
            val followUp = findFollowUpBarCheck()
            val followUpStub = findFollowUpBarStub()
            val summaryRows = findSummaryRows()
            val homeButtons = findHomeButtonNames()
            val composer = findComposerButtonVisibility()
            val inbox = findOptionalInboxRow()
            val about = findAboutSummaryCalls()
            val askBox = findAskMetaAiBox()
            val shareTarget = findShareTargetCheck()
            val museRecipient = findMuseRecipientSetter()
            val museBanner = findMuseBannerBuilder()
            val museCard = findQuickPromotionBuilder()
            val museButton = findMuseButtonTest()
            val blend = findBlendVisibilityCheck()
            val storyCredit = findStoryCreditCheck()
            val restyleByline = findRestyleBylineGate()
            val restylePill = findRestylePillCheck()

            filterMetaAiFeedItems(META_AI_FEED_FILTER, META_AI_FEED_UNITS)
            followUp?.takeUnless { it.sameSiteAs(followUpStub) }?.let(::dropFollowUpBar)
            dropFollowUpBarStub(followUpStub)
            foldSummaryRows(summaryRows)
            homeButtons?.let(::dropHomeButton)
            holdComposerButtons(composer)
            holdOptionalInboxRow(inbox)
            dropAboutSummary(about)
            holdAskMetaAiBox(askBox)
            holdShareTarget(shareTarget)
            holdMuseRecipient(museRecipient)
            holdMuseBanner(museBanner)
            holdQuickPromotion(museCard)
            holdMuseButton(museButton)
            holdBlendButton(blend)
            holdStoryCredit(storyCredit)
            holdRestyleByline(restyleByline)
            holdRestylePill(restylePill)

            enableSettings("hideMetaAi")
            addFlags("hideMetaAiFlags")
        }
    }
