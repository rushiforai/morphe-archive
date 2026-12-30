package app.crimera.patches.newx.ads

import app.crimera.patches.newx.models.ModelFieldAccessor
import app.crimera.patches.newx.models.fieldForToStringLabel
import app.crimera.patches.newx.models.newXTimelineModelAdapterPatch
import app.crimera.patches.newx.models.patchBridge
import app.crimera.patches.newx.models.patchObjectAccessorGetter
import app.crimera.patches.newx.models.readModelAccessor
import app.crimera.patches.newx.models.requireBridge
import app.crimera.patches.newx.models.requireSingle
import app.crimera.patches.newx.models.resolveFieldAccessor
import app.crimera.patches.newx.utils.Constants.TIMELINE_FILTER_DESCRIPTOR
import app.crimera.bytecode.Target
import app.crimera.bytecode.insertHook
import app.crimera.patches.common.requireAtMostOne
import app.crimera.patches.common.scopedMatchAll
import app.crimera.patches.common.scopedMatchAllOrNull
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.cloneMutable

private const val OBJECT_DESCRIPTOR = "Ljava/lang/Object;"
private const val STRING_DESCRIPTOR = "Ljava/lang/String;"

/** Label the promoted-metadata bodies jump to when the nested model is absent. */
private const val NULL_RESULT_LABEL = "cond_null"

private object TimelineRtbImageAdModelFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/timelines/items/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("UrtTimelineRtbImageAd(advertiserAvatarImageUrl=")),
)

private object UrtTimelineTrendModelFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/timelines/items/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("UrtTimelineTrend(timelineTrend=")),
)

private object TimelineTrendModelFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("TimelineTrend(thumbnailImageUrl="), string(", promotedMetadata=")),
)

private object UrtTimelineEventSummaryModelFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/timelines/items/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("UrtTimelineEventSummary(eventSummary=")),
)

private object EventSummaryModelFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("EventSummary(title="), string(", promotedMetadata=")),
)

private object UrtTimelineUserModelFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/timelines/items/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("UrtTimelineUser(user="), string(", promotedMetadata=")),
)

private object UrtTimelineMessagePromptModelFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/timelines/items/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("UrtTimelineMessagePrompt(timelineMessagePrompt=")),
)

private object UrtTimelineRelevancePromptModelFingerprint : Fingerprint(
    definingClass = "Lcom/x/models/timelines/items/",
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(string("UrtTimelineRelevancePrompt(timelineRelevancePrompt=")),
)

internal val newXTimelineAdModelAdapterPatch =
    patch(default = false) {
        dependsOn(newXTimelineModelAdapterPatch)

        execute {
            val adMatches = TimelineRtbImageAdModelFingerprint.scopedMatchAll()
            if (adMatches.size != 1) {
                throw PatchException(
                    "Expected one NewX timeline RTB image-ad model, found ${adMatches.size}: " +
                        adMatches.joinToString { it.originalMethod.toString() },
                )
            }

            patchAdModelBridges(adMatches.single().classDef.type)
            patchExploreAdModelBridges()
            patchUserAndPromptModelBridges()
        }
    }

private fun patchAdModelBridges(adDescriptor: String) {
    val filterClass = mutableClassDefBy(TIMELINE_FILTER_DESCRIPTOR)
    val isTimelineRtbImageAd =
        filterClass.requireBridge("isTimelineRtbImageAd", OBJECT_DESCRIPTOR, "Z")
    isTimelineRtbImageAd.patchBridge {
        val receiver = isTimelineRtbImageAd.p0Register
        instanceOf(receiver, receiver, adDescriptor)
        returnValue(receiver)
    }
}

private fun patchExploreAdModelBridges() {
    val urtTrendMatch = UrtTimelineTrendModelFingerprint.requireSingle("URT trend item model")
    val trendMatch = TimelineTrendModelFingerprint.requireSingle("trend model")
    val urtEventMatch = UrtTimelineEventSummaryModelFingerprint.requireSingle("URT event summary item model")
    val eventMatch = EventSummaryModelFingerprint.requireSingle("event summary model")

    val urtTrendClass = mutableClassDefBy(urtTrendMatch.originalClassDef.type)
    val trendClass = mutableClassDefBy(trendMatch.originalClassDef.type)
    val urtEventClass = mutableClassDefBy(urtEventMatch.originalClassDef.type)
    val eventClass = mutableClassDefBy(eventMatch.originalClassDef.type)

    val timelineTrendField = urtTrendMatch.fieldForToStringLabel("UrtTimelineTrend(timelineTrend=")
    val trendEntryIdField = urtTrendMatch.fieldForToStringLabel(", entryId=")
    val trendClientEventInfoField = urtTrendMatch.fieldForToStringLabel(", clientEventInfo=")

    val trendPromotedMetadataField = trendMatch.fieldForToStringLabel(", promotedMetadata=")
    val trendPromotedDescField = trendMatch.fieldForToStringLabel(", promotedDescription=")

    val eventSummaryField = urtEventMatch.fieldForToStringLabel("UrtTimelineEventSummary(eventSummary=")
    val eventEntryIdField = urtEventMatch.fieldForToStringLabel(", entryId=")
    val eventClientEventInfoField = urtEventMatch.fieldForToStringLabel(", clientEventInfo=")

    val eventPromotedMetadataField = eventMatch.fieldForToStringLabel(", promotedMetadata=")

    val timelineTrendAccessor = urtTrendClass.resolveFieldAccessor(timelineTrendField, "URT timeline-trend model")
    val trendEntryIdAccessor = urtTrendClass.resolveFieldAccessor(trendEntryIdField, "URT trend entry ID")
    val trendClientEventInfoAccessor = urtTrendClass.resolveFieldAccessor(trendClientEventInfoField, "URT trend client-event info")

    val trendPromotedMetadataAccessor = trendClass.resolveFieldAccessor(trendPromotedMetadataField, "trend promoted metadata")
    val trendPromotedDescAccessor = trendClass.resolveFieldAccessor(trendPromotedDescField, "trend promoted description")

    val eventSummaryAccessor = urtEventClass.resolveFieldAccessor(eventSummaryField, "URT event-summary model")
    val eventEntryIdAccessor = urtEventClass.resolveFieldAccessor(eventEntryIdField, "URT event-summary entry ID")
    val eventClientEventInfoAccessor = urtEventClass.resolveFieldAccessor(eventClientEventInfoField, "URT event-summary client-event info")

    val eventPromotedMetadataAccessor = eventClass.resolveFieldAccessor(eventPromotedMetadataField, "event-summary promoted metadata")

    val filterClass = mutableClassDefBy(TIMELINE_FILTER_DESCRIPTOR)

    val isTimelineTrend = filterClass.requireBridge("isTimelineTrend", OBJECT_DESCRIPTOR, "Z")
    isTimelineTrend.patchBridge {
        val receiver = isTimelineTrend.p0Register
        instanceOf(receiver, receiver, urtTrendClass.type)
        returnValue(receiver)
    }
    filterClass.patchObjectAccessorGetter(
        "getTrendEntryId",
        urtTrendClass.type,
        trendEntryIdAccessor,
        STRING_DESCRIPTOR,
    )
    filterClass.patchObjectAccessorGetter(
        "getTrendClientEventInfo",
        urtTrendClass.type,
        trendClientEventInfoAccessor,
    )
    val getTrendPromotedMetadata =
        filterClass.requireBridge("getTrendPromotedMetadata", OBJECT_DESCRIPTOR, OBJECT_DESCRIPTOR)
    getTrendPromotedMetadata.patchBridge {
        val receiver = getTrendPromotedMetadata.p0Register
        checkCast(receiver, urtTrendClass.type)
        readModelAccessor(timelineTrendAccessor, receiver)
        ifEqz(receiver, Target.Local(NULL_RESULT_LABEL))
        checkCast(receiver, trendClass.type)
        readModelAccessor(trendPromotedMetadataAccessor, receiver)
        returnObject(receiver)
        label(NULL_RESULT_LABEL)
        constInt(receiver, 0)
        returnObject(receiver)
    }
    val getTrendPromotedDescription =
        filterClass.requireBridge("getTrendPromotedDescription", OBJECT_DESCRIPTOR, STRING_DESCRIPTOR)
    getTrendPromotedDescription.patchBridge {
        val receiver = getTrendPromotedDescription.p0Register
        checkCast(receiver, urtTrendClass.type)
        readModelAccessor(timelineTrendAccessor, receiver)
        ifEqz(receiver, Target.Local(NULL_RESULT_LABEL))
        checkCast(receiver, trendClass.type)
        readModelAccessor(trendPromotedDescAccessor, receiver)
        returnObject(receiver)
        label(NULL_RESULT_LABEL)
        constInt(receiver, 0)
        returnObject(receiver)
    }

    val isTimelineEventSummary =
        filterClass.requireBridge("isTimelineEventSummary", OBJECT_DESCRIPTOR, "Z")
    isTimelineEventSummary.patchBridge {
        val receiver = isTimelineEventSummary.p0Register
        instanceOf(receiver, receiver, urtEventClass.type)
        returnValue(receiver)
    }
    filterClass.patchObjectAccessorGetter(
        "getEventSummaryEntryId",
        urtEventClass.type,
        eventEntryIdAccessor,
        STRING_DESCRIPTOR,
    )
    filterClass.patchObjectAccessorGetter(
        "getEventSummaryClientEventInfo",
        urtEventClass.type,
        eventClientEventInfoAccessor,
    )
    val getEventSummaryPromotedMetadata =
        filterClass.requireBridge(
            "getEventSummaryPromotedMetadata",
            OBJECT_DESCRIPTOR,
            OBJECT_DESCRIPTOR,
        )
    getEventSummaryPromotedMetadata.patchBridge {
        val receiver = getEventSummaryPromotedMetadata.p0Register
        checkCast(receiver, urtEventClass.type)
        readModelAccessor(eventSummaryAccessor, receiver)
        ifEqz(receiver, Target.Local(NULL_RESULT_LABEL))
        checkCast(receiver, eventClass.type)
        readModelAccessor(eventPromotedMetadataAccessor, receiver)
        returnObject(receiver)
        label(NULL_RESULT_LABEL)
        constInt(receiver, 0)
        returnObject(receiver)
    }
}

private const val PROMPT_CHECK_RELEVANCE_LABEL = "cond_prompt_relevance"
private const val PROMPT_TRUE_LABEL = "cond_prompt_true"

private fun patchUserAndPromptModelBridges() {
    val filterClass = mutableClassDefBy(TIMELINE_FILTER_DESCRIPTOR)

    val urtUserMatch =
        requireAtMostOne(
            "NewX URT timeline user model",
            UrtTimelineUserModelFingerprint.scopedMatchAllOrNull().orEmpty(),
        )
    if (urtUserMatch != null) {
        val urtUserClass = mutableClassDefBy(urtUserMatch.originalClassDef.type)
        val userEntryIdAccessor =
            urtUserClass.resolveFieldAccessor(urtUserMatch.fieldForToStringLabel(", entryId="), "URT user entry ID")
        val userClientEventInfoAccessor =
            urtUserClass.resolveFieldAccessor(
                urtUserMatch.fieldForToStringLabel(", clientEventInfo="),
                "URT user client-event info",
            )
        val userPromotedMetadataAccessor =
            urtUserClass.resolveFieldAccessor(
                urtUserMatch.fieldForToStringLabel(", promotedMetadata="),
                "URT user promoted metadata",
            )

        val isTimelineUser = filterClass.requireBridge("isTimelineUser", OBJECT_DESCRIPTOR, "Z")
        isTimelineUser.patchBridge {
            val receiver = isTimelineUser.p0Register
            instanceOf(receiver, receiver, urtUserClass.type)
            returnValue(receiver)
        }
        filterClass.patchObjectAccessorGetter(
            "getUserEntryId",
            urtUserClass.type,
            userEntryIdAccessor,
            STRING_DESCRIPTOR,
        )
        filterClass.patchObjectAccessorGetter(
            "getUserClientEventInfo",
            urtUserClass.type,
            userClientEventInfoAccessor,
        )
        filterClass.patchObjectAccessorGetter(
            "getUserPromotedMetadata",
            urtUserClass.type,
            userPromotedMetadataAccessor,
        )
    }

    val messagePromptMatch =
        requireAtMostOne(
            "NewX URT message prompt model",
            UrtTimelineMessagePromptModelFingerprint.scopedMatchAllOrNull().orEmpty(),
        )
    val relevancePromptMatch =
        requireAtMostOne(
            "NewX URT relevance prompt model",
            UrtTimelineRelevancePromptModelFingerprint.scopedMatchAllOrNull().orEmpty(),
        )
    if (messagePromptMatch != null || relevancePromptMatch != null) {
        val msgClass = messagePromptMatch?.let { mutableClassDefBy(it.originalClassDef.type) }
        val relClass = relevancePromptMatch?.let { mutableClassDefBy(it.originalClassDef.type) }
        val msgEntryAccessor =
            messagePromptMatch?.let {
                msgClass!!.resolveFieldAccessor(it.fieldForToStringLabel(", entryId="), "URT message prompt entry ID")
            }
        val msgEventAccessor =
            messagePromptMatch?.let {
                msgClass!!.resolveFieldAccessor(
                    it.fieldForToStringLabel(", clientEventInfo="),
                    "URT message prompt client-event info",
                )
            }
        val relEntryAccessor =
            relevancePromptMatch?.let {
                relClass!!.resolveFieldAccessor(
                    it.fieldForToStringLabel(", entryId="),
                    "URT relevance prompt entry ID",
                )
            }
        val relEventAccessor =
            relevancePromptMatch?.let {
                relClass!!.resolveFieldAccessor(
                    it.fieldForToStringLabel(", clientEventInfo="),
                    "URT relevance prompt client-event info",
                )
            }

        emitTimelinePromptBridges(
            filterClass = filterClass,
            msgClassType = msgClass?.type,
            msgEntryAccessor = msgEntryAccessor,
            msgEventAccessor = msgEventAccessor,
            relClassType = relClass?.type,
            relEntryAccessor = relEntryAccessor,
            relEventAccessor = relEventAccessor,
        )
    }
}

/**
 * Replaces the prompt bridges using a dedicated local scratch register (v0) strictly below the
 * incoming Object parameter (p0 >= 1) so instance-of never clobbers the reference parameter.
 */
internal fun emitTimelinePromptBridges(
    filterClass: MutableClass,
    msgClassType: String?,
    msgEntryAccessor: ModelFieldAccessor?,
    msgEventAccessor: ModelFieldAccessor?,
    relClassType: String?,
    relEntryAccessor: ModelFieldAccessor?,
    relEventAccessor: ModelFieldAccessor?,
) {
    val isTimelinePrompt = filterClass.preparePromptBridge("isTimelinePrompt", "Z")
    isTimelinePrompt.insertHook(index = 0, relocateBranchTargets = false) {
        val check = 0
        val receiver = isTimelinePrompt.p0Register
        if (msgClassType != null) {
            instanceOf(check, receiver, msgClassType)
            ifNez(check, Target.Local(PROMPT_TRUE_LABEL))
        }
        if (relClassType != null) {
            instanceOf(check, receiver, relClassType)
            ifNez(check, Target.Local(PROMPT_TRUE_LABEL))
        }
        constInt(check, 0)
        returnValue(check)
        label(PROMPT_TRUE_LABEL)
        constInt(check, 1)
        returnValue(check)
    }

    val getPromptEntryId = filterClass.preparePromptBridge("getPromptEntryId", STRING_DESCRIPTOR)
    getPromptEntryId.insertHook(index = 0, relocateBranchTargets = false) {
        val work = 0
        val receiver = getPromptEntryId.p0Register
        if (msgClassType != null && msgEntryAccessor != null) {
            instanceOf(work, receiver, msgClassType)
            ifEqz(work, Target.Local(PROMPT_CHECK_RELEVANCE_LABEL))
            move(work, receiver, OBJECT_DESCRIPTOR)
            checkCast(work, msgClassType)
            readModelAccessor(msgEntryAccessor, work)
            if (msgEntryAccessor.field.type != STRING_DESCRIPTOR) {
                checkCast(work, STRING_DESCRIPTOR)
            }
            returnObject(work)
            label(PROMPT_CHECK_RELEVANCE_LABEL)
        }
        if (relClassType != null && relEntryAccessor != null) {
            instanceOf(work, receiver, relClassType)
            ifEqz(work, Target.Local(NULL_RESULT_LABEL))
            move(work, receiver, OBJECT_DESCRIPTOR)
            checkCast(work, relClassType)
            readModelAccessor(relEntryAccessor, work)
            if (relEntryAccessor.field.type != STRING_DESCRIPTOR) {
                checkCast(work, STRING_DESCRIPTOR)
            }
            returnObject(work)
        }
        label(NULL_RESULT_LABEL)
        constInt(work, 0)
        returnObject(work)
    }

    val getPromptClientEventInfo =
        filterClass.preparePromptBridge("getPromptClientEventInfo", OBJECT_DESCRIPTOR)
    getPromptClientEventInfo.insertHook(index = 0, relocateBranchTargets = false) {
        val work = 0
        val receiver = getPromptClientEventInfo.p0Register
        if (msgClassType != null && msgEventAccessor != null) {
            instanceOf(work, receiver, msgClassType)
            ifEqz(work, Target.Local(PROMPT_CHECK_RELEVANCE_LABEL))
            move(work, receiver, OBJECT_DESCRIPTOR)
            checkCast(work, msgClassType)
            readModelAccessor(msgEventAccessor, work)
            returnObject(work)
            label(PROMPT_CHECK_RELEVANCE_LABEL)
        }
        if (relClassType != null && relEventAccessor != null) {
            instanceOf(work, receiver, relClassType)
            ifEqz(work, Target.Local(NULL_RESULT_LABEL))
            move(work, receiver, OBJECT_DESCRIPTOR)
            checkCast(work, relClassType)
            readModelAccessor(relEventAccessor, work)
            returnObject(work)
        }
        label(NULL_RESULT_LABEL)
        constInt(work, 0)
        returnObject(work)
    }
}

private fun MutableClass.preparePromptBridge(
    name: String,
    returnType: String,
): MutableMethod {
    val original = requireBridge(name, OBJECT_DESCRIPTOR, returnType)
    val currentLocals = original.p0Register
    val target =
        if (currentLocals >= 1) {
            original
        } else {
            val cloned = original.cloneMutable(additionalRegisters = 1 - currentLocals)
            methods.remove(original)
            methods.add(cloned)
            cloned
        }
    val implementation =
        target.implementation
            ?: throw PatchException("NewX timeline bridge $name has no implementation")
    while (implementation.instructions.isNotEmpty()) {
        implementation.removeInstruction(implementation.instructions.lastIndex)
    }
    return target
}

