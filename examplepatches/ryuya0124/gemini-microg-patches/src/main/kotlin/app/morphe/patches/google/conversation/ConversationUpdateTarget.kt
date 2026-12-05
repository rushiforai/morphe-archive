package app.morphe.patches.google.conversation

import app.morphe.patches.google.common.TargetSpec

internal fun conversationUpdateTarget(
    receiver: String,
    receiverParent: String,
    history: String,
    reply: String,
    warning: String,
    replyWrappers: List<String>,
    receiverMethod: String = "a",
    warningFields: List<String> = listOf("b", "c", "f")
) = TargetSpec(
    className = receiver,
    methodName = receiverMethod,
    methodDescriptor = "(Ljava/lang/Object;)V",
    anchorStrings = listOf("Not intercepting onMessage of method %s due to non-proto message type!"),
    methodSignatures = replyWrappers.map { "$it-><init>($reply)V" },
    expectedMatches = replyWrappers.size,
    values = mapOf(
        "receiverParent" to receiverParent,
        "historyResponse" to history,
        "replyResponse" to reply,
        "warningType" to warning,
        "presenceField" to "b",
        "historyWarningFields" to "d",
        "replyWarningFields" to "p,q",
        "warningTitle" to warningFields[0],
        "warningBody" to warningFields[1],
        "warningBehavior" to warningFields[2]
    ),
    integers = mapOf("historyPresence" to 1, "replyPresence" to 512, "replyThreadPresence" to 1024),
    description = "Remove the recognized update notice from history and reply protobufs while preserving the response."
)
