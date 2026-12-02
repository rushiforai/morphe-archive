package io.github.liongalahad.stremio.patches.addonreordering

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.Method

private fun Method.parameters() = parameterTypes.map(CharSequence::toString)

internal object AddonItemSelectedFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.type == "Lcom/stremio/tv/views/addons/AddonsFragment;" &&
            method.name == "onViewCreated\$lambda\$1" &&
            method.parameters() == listOf(
                "Lcom/stremio/tv/views/addons/AddonsFragment;",
                "Landroidx/leanback/widget/Presenter\$ViewHolder;",
                "Ljava/lang/Object;",
                "Landroidx/leanback/widget/RowPresenter\$ViewHolder;",
                "Landroidx/leanback/widget/Row;"
            )
    }
)

internal object AddonItemClickedFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.type == "Lcom/stremio/tv/views/addons/AddonsFragment;" &&
            method.name == "onViewCreated\$lambda\$2" &&
            method.parameters() == listOf(
                "Lcom/stremio/tv/views/addons/AddonsFragment;",
                "Landroidx/leanback/widget/Presenter\$ViewHolder;",
                "Ljava/lang/Object;",
                "Landroidx/leanback/widget/RowPresenter\$ViewHolder;",
                "Landroidx/leanback/widget/Row;"
            )
    }
)

internal object AddonBackPressedFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.type ==
            "Lcom/stremio/tv/views/addons/AddonsFragment\$backPressedCallback\$1;" &&
            method.name == "handleOnBackPressed" && method.parameters().isEmpty()
    }
)

internal object ComposeActivityKeyFingerprint : Fingerprint(
    returnType = "Z",
    custom = { method, classDef ->
        classDef.type == "Lcl;" && method.name == "dispatchKeyEvent" &&
            method.parameters() == listOf("Landroid/view/KeyEvent;")
    }
)

internal object ComposeAddonScreenFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.type == "Li9;" && method.name == "b" &&
            method.parameters() == listOf("Ljt4;", "Lj8;", "Lrp2;", "I")
    }
)

internal object ComposeAddonClickableFingerprint : Fingerprint(
    returnType = "Lgm4;",
    custom = { method, classDef ->
        classDef.type == "Lbs2;" && method.name == "e0" &&
            method.parameters() == listOf("Lgm4;", "Liq4;", "Lln2;", "J", "Lrp2;", "I")
    }
)

internal object ComposeAddonClearedFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.type == "Lr9;" && method.name == "d" && method.parameters().isEmpty()
    }
)
