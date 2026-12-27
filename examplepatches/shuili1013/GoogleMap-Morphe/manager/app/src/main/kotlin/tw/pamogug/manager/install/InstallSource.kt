package tw.pamogug.manager.install

import tw.pamogug.core.Packages

/** Who Android recorded as having installed an app. Null when it recorded nobody. */
data class InstallSource(val initiating: String?, val installing: String?) {
    /**
     * The check Android Auto makes itself (read from 18.3): it takes the initiating app, or the
     * installing app when the initiating one is exactly Google's package installer, and wants the
     * Play Store. Other makers' installers are refused however similar their name is.
     */
    val acceptedByAndroidAuto: Boolean
        get() = Packages.PLAY_STORE ==
            if (initiating == Packages.GOOGLE_PACKAGE_INSTALLER) installing else initiating
}
