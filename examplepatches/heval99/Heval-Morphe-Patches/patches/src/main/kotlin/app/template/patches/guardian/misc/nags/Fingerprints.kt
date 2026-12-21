package app.template.patches.guardian.misc.nags

import app.morphe.patcher.Fingerprint

// The in-app messaging framework's message ids (a kept enum: com.theguardian.appmessaging.MessageId).
internal const val MESSAGE_ID = "Lcom/theguardian/appmessaging/MessageId;"

// The coroutine body of the combine() lambda that computes AppMessagingApi's active messages
// (6.244: AppMessagingApiImpl$activeMessages$1.invokeSuspend). It walks every MessageId, adds the
// eligible ones to one ArrayList and returns that list as a set (an Iterable -> set static call
// followed by return-object). Every consumer (home, fronts, article, My Guardian, puzzles,
// subscriptions, Play review) reads that StateFlow and checks whether its own id is in the set.
// It is the only method that reads both counter keys below.
internal object ActiveMessagesFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("BreakingNews_ArticlesReadCounter", "MyGuardianTab_VisitCounter"),
)
