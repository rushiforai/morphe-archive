package com.nth.patches.videoconverter.fingerprints

import app.morphe.patcher.Fingerprint

/**
 * Fingerprints matching subscription & pro feature checks in Inverse AI Video Converter.
 */
object VideoConverterUserUtilsV3IsSubscribedFingerprint : Fingerprint(
    definingClass = "Lcom/inverseai/audio_video_manager/noise_reducer_v3/core/utils/UserUtils;",
    name = "isSubscribedUser",
    returnType = "Z",
    parameters = emptyList()
)

object VideoConverterUserUtilsV3IsLifetimeFingerprint : Fingerprint(
    definingClass = "Lcom/inverseai/audio_video_manager/noise_reducer_v3/core/utils/UserUtils;",
    name = "isLifeTimeUser",
    returnType = "Z",
    parameters = emptyList()
)

object VideoConverterUserUtilsV3IsSubscribedLifetimeFingerprint : Fingerprint(
    definingClass = "Lcom/inverseai/audio_video_manager/noise_reducer_v3/core/utils/UserUtils;",
    name = "isSubscribedForLifetime",
    returnType = "Z",
    parameters = emptyList()
)

object VideoConverterUserUtilsV3IsSubscribedYearFingerprint : Fingerprint(
    definingClass = "Lcom/inverseai/audio_video_manager/noise_reducer_v3/core/utils/UserUtils;",
    name = "isSubscribedForYear",
    returnType = "Z",
    parameters = emptyList()
)

object VideoConverterUserUtilsV3IsSubscribedMonthFingerprint : Fingerprint(
    definingClass = "Lcom/inverseai/audio_video_manager/noise_reducer_v3/core/utils/UserUtils;",
    name = "isSubscribedForMonth",
    returnType = "Z",
    parameters = emptyList()
)

object VideoConverterUserUtilsV3IsSubscribedWeekFingerprint : Fingerprint(
    definingClass = "Lcom/inverseai/audio_video_manager/noise_reducer_v3/core/utils/UserUtils;",
    name = "isSubscribedForWeek",
    returnType = "Z",
    parameters = emptyList()
)

object VideoConverterUserUtilsV3IsLifeTimeMinuteFingerprint : Fingerprint(
    definingClass = "Lcom/inverseai/audio_video_manager/noise_reducer_v3/core/utils/UserUtils;",
    name = "isLifeTimeMinuteUser",
    returnType = "Z",
    parameters = emptyList()
)

object VideoConverterUserUtilsV3IsSubscribedMinutesFingerprint : Fingerprint(
    definingClass = "Lcom/inverseai/audio_video_manager/noise_reducer_v3/core/utils/UserUtils;",
    name = "isSubscribedMinutesUser",
    returnType = "Z",
    parameters = emptyList()
)

object VideoConverterUserUtilsV3IsSubscribeForOldPurchaseModelFingerprint : Fingerprint(
    definingClass = "Lcom/inverseai/audio_video_manager/noise_reducer_v3/core/utils/UserUtils;",
    name = "isSubscribeForOldPurchaseModel",
    returnType = "Z",
    parameters = emptyList()
)

object VideoConverterUserUtilsV1IsSubscribedFingerprint : Fingerprint(
    definingClass = "Lcom/inverseai/noise_reducer_v3/newAppV1V3/core/utils/UserUtils;",
    name = "isSubscribedUser",
    returnType = "Z",
    parameters = emptyList()
)

object VideoConverterUserUtilsV1IsLifetimeFingerprint : Fingerprint(
    definingClass = "Lcom/inverseai/noise_reducer_v3/newAppV1V3/core/utils/UserUtils;",
    name = "isLifeTimeUser",
    returnType = "Z",
    parameters = emptyList()
)

object VideoConverterUserUtilsV1IsLifeTimeMinuteFingerprint : Fingerprint(
    definingClass = "Lcom/inverseai/noise_reducer_v3/newAppV1V3/core/utils/UserUtils;",
    name = "isLifeTimeMinuteUser",
    returnType = "Z",
    parameters = emptyList()
)

object VideoConverterUserUtilsV1IsSubscribedMinutesFingerprint : Fingerprint(
    definingClass = "Lcom/inverseai/noise_reducer_v3/newAppV1V3/core/utils/UserUtils;",
    name = "isSubscribedMinutesUser",
    returnType = "Z",
    parameters = emptyList()
)

object VideoConverterUserUtilsV1IsSubscribeForMinutePurchaseModelFingerprint : Fingerprint(
    definingClass = "Lcom/inverseai/noise_reducer_v3/newAppV1V3/core/utils/UserUtils;",
    name = "isSubscribeForMinutePurchaseModel",
    returnType = "Z",
    parameters = emptyList()
)

object VideoConverterUserUtilsV1IsSubscribeForOldPurchaseModelFingerprint : Fingerprint(
    definingClass = "Lcom/inverseai/noise_reducer_v3/newAppV1V3/core/utils/UserUtils;",
    name = "isSubscribeForOldPurchaseModel",
    returnType = "Z",
    parameters = emptyList()
)

object VideoConverterJaCFingerprint : Fingerprint(
    definingClass = "Lja/c;",
    name = "F",
    returnType = "Z",
    parameters = emptyList()
)

// Billing Manager A8.c
object VideoConverterA8cBFingerprint : Fingerprint(
    definingClass = "LA8/c;",
    name = "B",
    returnType = "Z",
    parameters = listOf("Lwa/c;")
)

object VideoConverterA8cFingerprint : Fingerprint(
    definingClass = "LA8/c;",
    name = "C",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;")
)

object VideoConverterA8cDFingerprint : Fingerprint(
    definingClass = "LA8/c;",
    name = "D",
    returnType = "Z",
    parameters = listOf("Ljava/util/List;")
)

object VideoConverterA8cEFingerprint : Fingerprint(
    definingClass = "LA8/c;",
    name = "E",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;")
)

object VideoConverterA8cGFingerprint : Fingerprint(
    definingClass = "LA8/c;",
    name = "G",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;")
)

// SharedPreferences helper ra.l
object VideoConverterRaLa0Fingerprint : Fingerprint(
    definingClass = "Lra/l;",
    name = "a0",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;")
)

object VideoConverterRaLZFingerprint : Fingerprint(
    definingClass = "Lra/l;",
    name = "Z",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;")
)

object VideoConverterRaLd0Fingerprint : Fingerprint(
    definingClass = "Lra/l;",
    name = "d0",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;")
)

object VideoConverterRaLUFingerprint : Fingerprint(
    definingClass = "Lra/l;",
    name = "U",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;")
)

// State Manager C9.h
object VideoConverterC9hNFingerprint : Fingerprint(
    definingClass = "LC9/h;",
    name = "n",
    returnType = "Z",
    parameters = emptyList()
)

object VideoConverterC9hOFingerprint : Fingerprint(
    definingClass = "LC9/h;",
    name = "o",
    returnType = "Z",
    parameters = emptyList()
)

object VideoConverterC9hPFingerprint : Fingerprint(
    definingClass = "LC9/h;",
    name = "p",
    returnType = "Z",
    parameters = emptyList()
)

// SharedPreferences manager gd.b
object VideoConverterGdbVFingerprint : Fingerprint(
    definingClass = "Lgd/b;",
    name = "v",
    returnType = "Z",
    parameters = emptyList()
)
