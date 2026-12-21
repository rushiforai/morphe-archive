package app.template.patches.bizcal.misc.rating

import app.morphe.patcher.Fingerprint

// StoreUtil.showRateUsDialog() is the store-flavour switch for the automatic "Rate us" dialog: the
// Play build returns a constant true. Its only caller is RateUsDialogFragment.showDialog(Activity),
// called from MainActivity.onCreate, which bails out right away when it reads false (before the
// 30-day install age, the 90/365-day repeat checks and showDialog(Activity, int)). That is the only
// path to the dialog. The app code is not obfuscated, so the names are stable.
internal object ShowRateUsDialogFingerprint : Fingerprint(
    definingClass = "Lcom/appgenix/bizcal/util/StoreUtil;",
    name = "showRateUsDialog",
    returnType = "Z",
    parameters = listOf(),
)
