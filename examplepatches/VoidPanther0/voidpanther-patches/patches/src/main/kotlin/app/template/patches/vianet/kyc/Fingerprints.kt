package app.template.patches.vianet.kyc

import app.morphe.patcher.Fingerprint

/*
 * LoginDataResponse.User.getUpdateKyc() is the boolean that drives the KYC update
 * prompt after login. Returning false suppresses the local prompt only.
 */
object LoginUserUpdateKycFingerprint : Fingerprint(
    definingClass = "Lcom/app/vianet/data/response/LoginDataResponse\$User;",
    name = "getUpdateKyc",
    returnType = "Z",
    parameters = emptyList(),
)
