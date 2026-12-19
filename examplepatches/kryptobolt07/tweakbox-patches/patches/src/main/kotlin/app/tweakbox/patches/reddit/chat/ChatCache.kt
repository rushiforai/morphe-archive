package app.tweakbox.patches.reddit.chat

import app.morphe.patcher.Fingerprint

private const val DATABASE = "Lorg/matrix/android/sdk/internal/database/RoomSessionDatabase;"
private const val USERS_DB = "Lcom/reddit/matrix/data/datasource/local/db/MatrixUsersDB;"
private const val CACHE = "Lapp/tweakbox/extension/reddit/ChatCache;"

private object MatrixSessionFingerprint : Fingerprint(
    strings = listOf("Starting sync thread", "Attempt to start an already started thread"),
)

private object TimelineModeFingerprint : Fingerprint(
    strings = listOf("SeqIdMigration: activeTimelineMode cache miss, loaded from prefs: "),
)

private object RoomHelperFingerprint : Fingerprint(
    strings = listOf("Cannot return a SupportSQLiteOpenHelper since no SupportSQLiteOpenHelper.Factory was configured with Room."),
)

private object MatrixUsersDbFingerprint : Fingerprint(
    definingClass = USERS_DB,
    name = "<init>",
    parameters = emptyList(),
)

// Follow the same session that supplied this conversation or Chats home. Only the returned cursor belongs to us.
internal fun installCacheReader() {
    val session = MatrixSessionFingerprint.classDef
    val timeline = TimelineModeFingerprint.classDef
    val store = session.fields.single { it.type == timeline.type }
    val database = timeline.fields.single { it.type == DATABASE }
    val helper = RoomHelperFingerprint.originalMethod
    val connection = Fingerprint(
        definingClass = helper.returnType,
        parameters = emptyList(),
        returnType = "L",
        name = "getDatabaseName",
    ).classDef.methods.single { it.parameterTypes.isEmpty() && it.returnType != "Ljava/lang/String;" }
    val query = Fingerprint(
        definingClass = connection.returnType,
        parameters = listOf("Ljava/lang/String;"),
        returnType = "Landroid/database/Cursor;",
    ).originalMethod
    replaceBridge(CACHE, "query", 1) {
        """
            check-cast p0, ${session.type}
            iget-object v0, p0, $store
            iget-object v0, v0, $database
            invoke-virtual {v0}, $helper
            move-result-object v0
            invoke-interface {v0}, $connection
            move-result-object v0
            invoke-interface {v0, p1}, $query
            move-result-object v0
            return-object v0
        """
    }

    // Read RedditUserEntity (snoovatarIconUrl / profileIconUrl) from MatrixUsersDB's static singleton.
    val usersDbClass = MatrixUsersDbFingerprint.classDef
    val usersDbSingleton = usersDbClass.fields.single { it.type == USERS_DB }
    replaceBridge(CACHE, "queryUsers", 1) {
        """
            sget-object v0, $usersDbSingleton
            if-eqz v0, :missing
            invoke-virtual {v0}, $helper
            move-result-object v0
            invoke-interface {v0}, $connection
            move-result-object v0
            invoke-interface {v0, p0}, $query
            move-result-object v0
            return-object v0
            :missing
            const/4 v0, 0x0
            return-object v0
        """
    }

    // Current Matrix userId (@t2_...) from Session -> SessionParams -> Credentials -> userId.
    val sessionParamsClass = SessionParamsFingerprint.classDef
    val sessionParamsField = session.fields.single { it.type == sessionParamsClass.type }
    val credentialsField = sessionParamsClass.fields.single { it.type == CREDENTIALS }
    val credentials = CredentialsFingerprint.match().instructionMatches
    fun installSessionValue(owner: String, name: String, index: Int) = replaceBridge(owner, name, 1) {
        val field = credentials[index].fieldReference
        """
            instance-of v0, p0, ${session.type}
            if-eqz v0, :missing
            check-cast p0, ${session.type}
            iget-object v0, p0, $sessionParamsField
            if-eqz v0, :missing
            iget-object v0, v0, $credentialsField
            if-eqz v0, :missing
            iget-object v0, v0, $field
            return-object v0
            :missing
            const/4 v0, 0x0
            return-object v0
        """
    }
    installSessionValue(CACHE, "currentUserId", 2)
    installSessionValue("Lapp/tweakbox/extension/reddit/ChatDirectoryClient;", "access", 3)
}
