package com.rainbowcondogames.app.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Fingerprints for Rainbow Condo Game (com.rainbowcondogames.app)
 * Target version: 0.1.0 (versionCode 16)
 */

/**
 * Fingerprint for GameAds.getsAds(String, String) method
 * This method checks if the user should see ads by calling /api/auth/me
 * and checking the badge field against AD_FREE list.
 *
 * Signature: static boolean getsAds(String str, String str2)
 * Returns: true = show ads, false = no ads
 */
object GetsAdsFingerprint : Fingerprint(
    definingClass = "Lcom/rainbowcondogames/app/GameAds;",
    name = "getsAds",
    filters = listOf(
        // The most unique string in this method - the API endpoint
        string("/api/auth/me"),
    )
)

/**
 * Fingerprint for GameAds.mightShow(Context, String, String) method
 * This method checks if ads might be shown based on various conditions.
 *
 * Signature: static boolean mightShow(Context context, String str, String str2)
 * Returns: true = might show ads, false = definitely no ads
 */
object MightShowFingerprint : Fingerprint(
    definingClass = "Lcom/rainbowcondogames/app/GameAds;",
    name = "mightShow",
    filters = listOf(
        // Filter 1: Look for "spectate=" string check
        string("spectate="),
    )
)