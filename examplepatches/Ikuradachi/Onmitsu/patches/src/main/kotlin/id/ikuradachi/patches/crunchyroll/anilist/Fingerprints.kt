package id.ikuradachi.patches.crunchyroll.anilist

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

private const val CONTENT_SERVICE_CLASS =
    "Lcom/ellation/crunchyroll/api/etp/content/EtpContentServiceDecorator;"

object SavePlayheadFingerprint : Fingerprint(
    definingClass = CONTENT_SERVICE_CLASS,
    name = "savePlayhead",
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Lcom/ellation/crunchyroll/api/etp/content/model/SavePlayheadBody;", "L"),
)

object SavePlayheadBatchFingerprint : Fingerprint(
    definingClass = CONTENT_SERVICE_CLASS,
    name = "savePlayheadBatch",
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Lcom/ellation/crunchyroll/api/etp/content/model/SavePlayheadBatchBody;", "L"),
)

object MarkAsWatchedFingerprint : Fingerprint(
    definingClass = CONTENT_SERVICE_CLASS,
    name = "markAsWatched",
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Ljava/lang/String;", "L"),
)

object ConnectedAppsOnViewCreatedFingerprint : Fingerprint(
    name = "onViewCreated",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    filters = listOf(string("disconnect_app_dialog")),
)

object GetEpisodesFingerprint : Fingerprint(
    definingClass = CONTENT_SERVICE_CLASS,
    name = "getEpisodes",
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Ljava/lang/String;", "L"),
)

object ShowPageSeasonSelectedFingerprint : Fingerprint(
    definingClass = "Lcom/ellation/crunchyroll/presentation/showpage/ShowPageActivity;",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Lcom/ellation/crunchyroll/api/cms/model/Season;"),
    filters = listOf(string("selectedSeason")),
)
