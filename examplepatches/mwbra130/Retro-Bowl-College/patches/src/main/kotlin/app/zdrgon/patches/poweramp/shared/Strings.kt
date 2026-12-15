package app.zdrgon.patches.poweramp.shared

object Strings {
    const val APP_NAME = "Poweramp"
    const val BYPASS_SIGNATURE_CHECK_NAME = "Bypass signature check"
    const val BYPASS_SIGNATURE_CHECK_DESCRIPTION = "Stops Poweramp showing the modified APK " +
        "warning and closing on first launch after patching, by skipping the warning " +
        "post and clearing the tampered flag its startup signature check sets."
    const val BYPASS_SIGNATURE_CHECK_LOG_FORCED = "Poweramp: modified APK warning post " +
        "skipped and tampered flag cleared after its final store in " +
        "BaseApplication.onCreate."
    const val BYPASS_SIGNATURE_CHECK_FLAG_STORE_NOT_FOUND = "Poweramp: Bypass signature " +
        "check expected the tampered flag store after the warning post in " +
        "BaseApplication.onCreate, but did not find it. The signature check has " +
        "changed; refusing to patch."
    const val IMPORT_SEAL_HOST_NOT_FOUND = "Poweramp: import crypto host (string dS) not " +
        "found. Re-derive the settings-import pin for this build."
    const val IMPORT_SEAL_NOT_FOUND = "Poweramp: import seal B([B)[B with dS not found. " +
        "Re-derive the settings-import pin."
    fun signatureCheckAnchorError(count: Int): String =
        "Poweramp: Bypass signature check expected exactly one warning Runnable in " +
            "BaseApplication.onCreate, but found $count. The signature check has " +
            "changed; refusing to patch."
    fun signatureCheckPostError(count: Int): String =
        "Poweramp: Bypass signature check expected exactly one warning post call " +
            "after the warning Runnable in BaseApplication.onCreate, but found " +
            "$count. The signature check has changed; refusing to patch."
}
