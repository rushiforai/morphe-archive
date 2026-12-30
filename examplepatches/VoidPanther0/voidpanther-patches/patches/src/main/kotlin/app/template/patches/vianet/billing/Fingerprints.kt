package app.template.patches.vianet.billing

import app.morphe.patcher.Fingerprint

/*
 * PackageIPTVResponse.getStatus() returns the server order status checked by the
 * package-order UI. Forcing "0" fakes the success state on the client only.
 */
object PackageIptvStatusFingerprint : Fingerprint(
    definingClass = "Lcom/app/vianet/data/response/PackageIPTVResponse;",
    name = "getStatus",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

/*
 * PackageRenewResponse.getStatus() returns the server renewal order status checked
 * by the package-renew UI. Forcing "0" fakes the success state on the client only.
 */
object PackageRenewStatusFingerprint : Fingerprint(
    definingClass = "Lcom/app/vianet/data/response/PackageRenewResponse;",
    name = "getStatus",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)
