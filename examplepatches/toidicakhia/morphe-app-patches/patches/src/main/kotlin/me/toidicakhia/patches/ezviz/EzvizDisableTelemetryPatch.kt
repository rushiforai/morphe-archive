package me.toidicakhia.patches.ezviz

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.EZVIZ_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.EZVIZ_XAPK_COMPATIBILITY

@Suppress("unused")
val ezvizDisableTelemetryPatch = patch(
    name = "Disable telemetry & analytics",
    description = "Disables EZVIZ DCLOG, SensorsData analytics and mobile stat uploads.",
    default = true,
) {
    compatibleWith(EZVIZ_COMPATIBILITY, EZVIZ_XAPK_COMPATIBILITY)

    execute {
        listOf(
            EzvizLogEnableFingerprint,
            EzvizLogDebugFingerprint,
            EzvizLogPageActionFingerprint,
            EzvizLogOnCreateFingerprint,
            EzvizLogOnCreateTimedFingerprint,
            EzvizLogLogEventFingerprint,
            EzvizLogLogEventsFingerprint,
            EzvizLogLogJsonFingerprint,
            EzvizLogLogMapFingerprint,
            EzvizLogGroupEventsFingerprint,
            EzvizLogGroupJsonFingerprint,
            EzvizAnalyticsExposureFingerprint,
            EzvizAnalyticsEventFingerprint,
            EzvizDataInitFingerprint,
            EzvizDataEnableFingerprint,
            EzvizMobileStatDeleteFingerprint,
            EzvizMobileStatSaveFingerprint,
            EzvizMobileStatCoreLogFingerprint,
            EzvizMobileStatUploadFingerprint,
        ).forEach { fingerprint -> fingerprint.match().method.returnEarly() }
    }
}
