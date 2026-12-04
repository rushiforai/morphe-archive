package app.morphe.patches.toffee.shared.morphe.com.api.model.baseConfig

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.morphe.java.lang.Boolean
import com.android.tools.smali.dexlib2.AccessFlags

object Configuration {
    override fun toString() = "Lcom/api/model/baseConfig/Configuration;"

    object SplashAd {
        override fun toString() = $$"Lcom/api/model/baseConfig/Configuration$SplashAd;"

        object GetVisibilityFingerprint :
            Fingerprint(
                definingClass = SplashAd.toString(),
                name = "getVisibility",
                accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
                returnType = Boolean.toString(),
                parameters = emptyList(),
            )
    }
}
