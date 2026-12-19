package app.template.patches.livescore.misc.time

import app.morphe.patcher.Fingerprint

// The shared "Just now / 5m ago / 2h ago / 3d ago" formatter (epoch milliseconds) behind the feed,
// aggregated news, live summary cards, tipsters and tweets. Kept Kotlin file-class name.
internal object ElapsedTimeFingerprint : Fingerprint(
    definingClass = "Lcom/livescore/utils/text/TimeUtilsKt;",
    name = "getElapsedTimeString",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;", "J"),
)

// The Watch tab's own formatter; despite its name it takes epoch milliseconds.
internal object WatchVideoTimeFingerprint : Fingerprint(
    definingClass = "Lcom/livescore/feature/watch/adapter/section/ViewHolderWatchVideo;",
    name = "getPublicationTimeFromSeconds",
    returnType = "Ljava/lang/String;",
    parameters = listOf("J"),
)
