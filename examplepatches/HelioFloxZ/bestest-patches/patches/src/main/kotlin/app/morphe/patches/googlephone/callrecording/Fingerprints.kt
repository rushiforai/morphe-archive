/*
 * Google Phone call recording fingerprints.
 *
 * APK inspected: com.google.android.dialer 251.0.1043207106
 * These fingerprints identify the recording eligibility path and the
 * feature-flag registration method. They deliberately do not alter the
 * geofence or recording-disclosure path.
 */

package app.morphe.patches.googlephone.callrecording

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * Google Phone's CanRecord.java method.
 *
 * The method checks the recording-country geofence and other device / feature
 * requirements. Keep this fingerprint separate so the eventual patch can
 * change only the intended feature gate without skipping country eligibility.
 */
internal object CanRecordFingerprint : Fingerprint(
    name = "a",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        string("withinCallRecordingGeofence"),
        string("canRecordCall"),
        string("Call recording is disabled in the current country"),
        string("Call recording is disabled by the call recording flag")
    )
)

/**
 * Registration method containing the recording-related Phenotype flags.
 * This is used to locate the flag registration path, not to override every
 * flag or bypass the app's country / device eligibility checks.
 */
internal object CallRecordingFlagRegistrationFingerprint : Fingerprint(
    name = "a",
    returnType = "V",
    parameters = listOf("Laaxw;"),
    filters = listOf(
        string("CallRecording__call_recording_countries"),
        string("G__enable_call_recording"),
        string("G__force_within_call_recording_geofence_value"),
        string("G__use_call_recording_geofence_overrides")
    )
)
