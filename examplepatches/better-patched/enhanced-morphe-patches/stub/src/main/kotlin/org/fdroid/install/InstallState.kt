package org.fdroid.install

sealed class InstallState(val showProgress: Boolean) {
    data class Installed(
        override val name: String,
        override val versionName: String,
        override val currentVersionName: String?,
        override val lastUpdated: Long,
        override val iconModel: Any?,
    ) : InstallStateWithInfo(false)

    data object UserAborted : InstallState(false)

    data class Error(
        val msg: String?,
        override val name: String,
        override val versionName: String,
        override val currentVersionName: String?,
        override val lastUpdated: Long,
        override val iconModel: Any?,
    ) : InstallStateWithInfo(false) {
        constructor(msg: String?, s: InstallStateWithInfo) : this(
            msg = msg,
            name = s.name,
            versionName = s.versionName,
            currentVersionName = s.currentVersionName,
            lastUpdated = s.lastUpdated,
            iconModel = s.iconModel,
        )
    }
}

sealed class InstallStateWithInfo(showProgress: Boolean) : InstallState(showProgress) {
    abstract val name: String
    abstract val versionName: String
    abstract val currentVersionName: String?
    abstract val lastUpdated: Long
    abstract val iconModel: Any?
}
