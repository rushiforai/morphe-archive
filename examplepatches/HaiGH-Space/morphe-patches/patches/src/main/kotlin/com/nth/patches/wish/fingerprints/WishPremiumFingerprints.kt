package com.nth.patches.wish.fingerprints

import app.morphe.patcher.Fingerprint

internal object GoogleHandleIsVipFingerprint : Fingerprint(
    definingClass = "Lcom/lp/channel/google/GoogleHandle;",
    name = "b",
    returnType = "Z",
    parameters = emptyList()
)

internal object UserEntityIsVipFingerprint : Fingerprint(
    definingClass = "Lcom/habits/todolist/plan/wish/data/entity/UserEntity;",
    name = "isVip",
    returnType = "Z",
    parameters = emptyList()
)

internal object UserEntityGetUserTypeFingerprint : Fingerprint(
    definingClass = "Lcom/habits/todolist/plan/wish/data/entity/UserEntity;",
    name = "getUserType",
    returnType = "Ljava/lang/String;",
    parameters = emptyList()
)

internal object GoogleUserEntityGetUserTypeFingerprint : Fingerprint(
    definingClass = "Lcom/habits/todolist/plan/wish/data/entity/GoogleUserEntity;",
    name = "getUserType",
    returnType = "Ljava/lang/String;",
    parameters = emptyList()
)

internal object ServerUserTypeIsVipFingerprint : Fingerprint(
    definingClass = "Lcom/lp/diff/common/base/ServerUserType;",
    name = "isVip",
    returnType = "Z",
    parameters = emptyList()
)

internal object ServerUserTypeGetCodeFingerprint : Fingerprint(
    definingClass = "Lcom/lp/diff/common/base/ServerUserType;",
    name = "getCode",
    returnType = "Ljava/lang/String;",
    parameters = emptyList()
)

internal object BaseCHUserInfoIsVipFingerprint : Fingerprint(
    definingClass = "Lcom/lp/diff/common/data/BaseCHUserInfo;",
    name = "isVip",
    returnType = "Z",
    parameters = emptyList()
)

internal object ServerUserBaseInfoGetServerUserTypeCodeFingerprint : Fingerprint(
    definingClass = "Lcom/lp/diff/common/data/ServerUserBaseInfo;",
    name = "getServerUserTypeCode",
    returnType = "Ljava/lang/String;",
    parameters = emptyList()
)

internal object ServerUserBaseInfoGetExpirationTimeFingerprint : Fingerprint(
    definingClass = "Lcom/lp/diff/common/data/ServerUserBaseInfo;",
    name = "getExpirationTime",
    returnType = "J",
    parameters = emptyList()
)

internal object RevenueCatEntitlementInfoIsActiveFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/EntitlementInfo;",
    name = "isActive",
    returnType = "Z",
    parameters = emptyList()
)

internal object RevenueCatEntitlementInfosGetActiveFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/EntitlementInfos;",
    name = "getActive",
    returnType = "Ljava/util/Map;",
    parameters = emptyList()
)
