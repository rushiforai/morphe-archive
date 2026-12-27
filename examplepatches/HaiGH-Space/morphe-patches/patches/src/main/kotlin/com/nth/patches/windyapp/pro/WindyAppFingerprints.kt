/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.windyapp.pro

import app.morphe.patcher.Fingerprint

/**
 * Fingerprint matching co.windyapp.android.domain.pro.UserProManager#d()
 * which returns whether the user is Pro (isProBlocking).
 */
object UserProManagerIsProBlockingFingerprint : Fingerprint(
    definingClass = "Lco/windyapp/android/domain/pro/UserProManager;",
    name = "d",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching app.windy.user.data.user.User#isPro()
 * which returns boolean Pro status.
 */
object UserIsProFingerprint : Fingerprint(
    definingClass = "Lapp/windy/user/data/user/User;",
    name = "isPro",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching app.windy.user.mapper.UserRolesMapper#a(List)
 * which maps a list of user role strings ("pro", "windy500", "fish-premium") into a role bitmask.
 */
object UserRolesMapperMapFingerprint : Fingerprint(
    definingClass = "Lapp/windy/user/mapper/UserRolesMapper;",
    name = "a",
    returnType = "I",
    parameters = listOf("Ljava/util/List;")
)
