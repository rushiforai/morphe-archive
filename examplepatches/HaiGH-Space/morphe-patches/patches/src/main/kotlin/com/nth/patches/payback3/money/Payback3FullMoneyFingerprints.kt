package com.nth.patches.payback3.money

import app.morphe.patcher.Fingerprint

object Payback3OnCreateFingerprint : Fingerprint(
    definingClass = "Lnet/apex_designs/pb3/PaybackActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

object Payback3OnResumeFingerprint : Fingerprint(
    definingClass = "Lnet/apex_designs/pb3/PaybackActivity;",
    name = "onResume",
    returnType = "V",
    parameters = listOf()
)

object Payback3BuyIAPFingerprint : Fingerprint(
    definingClass = "Lnet/apex_designs/pb3/PaybackActivity;",
    name = "GMS_buyIAP",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;")
)
