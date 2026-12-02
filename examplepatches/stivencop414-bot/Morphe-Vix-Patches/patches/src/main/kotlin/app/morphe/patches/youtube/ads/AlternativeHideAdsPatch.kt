package app.morphe.patches.youtube.ads

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.keepViewHidden

@Suppress("unused")
val alternativeHideAdsPatch = patch(
    name = "Alternative Hide Ads (clean-room)",
    description = "Keeps four ad player UI components hidden (`AdHighlightLayout`, `AdCountdownView`, " +
        "`AdProgressView`, `AdDisclosureBannerView`). The ad video itself still plays, and the Skip button is " +
        "left visible so ads can still be skipped.",
    default = true,
) {
    category("Ads")
    compatibleWith(*AppCompatibilities.youtube())

    execute {
        AdHighlightCtorFingerprint.classDef.keepViewHidden()
        AdCountdownCtorFingerprint.classDef.keepViewHidden()
        AdProgressCtorFingerprint.classDef.keepViewHidden()
        AdDisclosureCtorFingerprint.classDef.keepViewHidden()
    }
}
