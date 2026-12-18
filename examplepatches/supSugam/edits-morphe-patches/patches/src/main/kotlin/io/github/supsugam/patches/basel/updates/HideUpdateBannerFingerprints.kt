package io.github.supsugam.patches.basel.updates

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import com.android.tools.smali.dexlib2.AccessFlags

internal const val FLAG_MIN_VERSION_BANNER = 36613470917176535L

internal object ShouldShowUpdateBuildBannerFingerprint : Fingerprint(
    definingClass = "Lcom/instagram/basel/projects/viewmodel/ProjectsViewModel;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lcom/instagram/basel/projects/viewmodel/ProjectsViewModel;", "L"),
    strings = listOf("UPDATE_BUILD_BANNER_DISMISS_COUNT"),
    filters = listOf(literal(FLAG_MIN_VERSION_BANNER)),
)
