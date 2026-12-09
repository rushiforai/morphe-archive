package kltv.patches.example

import app.morphe.patcher.fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal val adProviderActivateFingerprint = fingerprint {
    accessFlags(AccessFlags.FINAL)
    returns("V")
    parameters()
    custom { method, classDef ->
        classDef.type == "Lcom/wsi/android/framework/app/advertising/AdViewController\$AdProvider;" &&
                method.name == "activate"
    }
}

internal val adProviderReactivateFingerprint = fingerprint {
    returns("V")
    parameters()
    custom { method, classDef ->
        classDef.type == "Lcom/wsi/android/framework/app/advertising/AdViewController\$AdProvider;" &&
                method.name == "reactivate"
    }
}

internal val adProviderRefreshFingerprint = fingerprint {
    returns("V")
    parameters()
    custom { method, classDef ->
        classDef.type == "Lcom/wsi/android/framework/app/advertising/AdViewController\$AdProvider;" &&
                method.name == "refresh"
    }
}

internal val cardAdPickAdFingerprint = fingerprint {
    accessFlags(AccessFlags.PRIVATE)
    returns("V")
    parameters()
    custom { method, classDef ->
        classDef.type == "Lcom/wsi/android/framework/app/ui/widget/cards/CardAd;" &&
                method.name == "pickAd"
    }
}

internal val cardAdIsViewableFingerprint = fingerprint {
    accessFlags(AccessFlags.PUBLIC)
    returns("Z")
    parameters()
    custom { method, classDef ->
        classDef.type == "Lcom/wsi/android/framework/app/ui/widget/cards/CardAd;" &&
                method.name == "isViewable"
    }
}

internal val taboolaGetUnitFingerprint = fingerprint {
    accessFlags(AccessFlags.PUBLIC)
    returns("Lcom/taboola/android/TBLClassicUnit;")
    parameters(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lcom/wsi/android/framework/app/settings/taboola/TaboolaData\$PlacementDetails;"
    )
    opcodes(Opcode.INVOKE_VIRTUAL)
    custom { method, classDef ->
        classDef.type == "Lcom/wsi/android/weather/ui/forecast/base/BaseTaboolaClassicUnitProvider;" &&
                method.name == "getTaboolaUnitClassic"
    }
}
