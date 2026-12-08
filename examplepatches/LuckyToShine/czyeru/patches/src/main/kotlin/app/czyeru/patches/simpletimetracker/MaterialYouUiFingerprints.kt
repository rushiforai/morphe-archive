package app.czyeru.patches.simpletimetracker

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

object ColorViewDataInteractorGetColorsViewDataFingerprint : Fingerprint(
    definingClass = "Lcom/example/util/simpletimetracker/core/interactor/ColorViewDataInteractor;",
    name = "getColorsViewData",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcom/example/util/simpletimetracker/domain/color/model/AppColor;",
        "Ljava/lang/Boolean;",
        "Lkotlin/coroutines/Continuation;"
    )
)

object MainFragmentUpdateNavBarPositionFingerprint : Fingerprint(
    definingClass = "Lcom/example/util/simpletimetracker/feature_main/view/MainFragment;",
    name = "updateNavBarPosition",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Z")
)
