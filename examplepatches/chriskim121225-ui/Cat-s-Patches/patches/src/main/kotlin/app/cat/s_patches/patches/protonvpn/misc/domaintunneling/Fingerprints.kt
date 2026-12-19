package app.cat.s_patches.patches.protonvpn.misc.domaintunneling

import app.morphe.patcher.fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal val ipRoutesBuilderFingerprint = fingerprint {
    accessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returns("Ljava/util/ArrayList;")
    parameters("L", "Lcom/protonvpn/android/settings/data/LocalUserSettings;")
    strings(
        "::/0",
        "Excluded local networks: ",
    )
}
