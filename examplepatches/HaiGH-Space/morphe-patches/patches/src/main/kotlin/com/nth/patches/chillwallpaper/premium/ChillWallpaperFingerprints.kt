package com.nth.patches.chillwallpaper.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/**
 * Dynamic fingerprints for Chill Wallpaper (com.chilllive.chillwallpaperproject) permanent Ultimate Chill Pass unlock.
 * Identifies the secure license/preferences manager class and its subscription/feature evaluation methods
 * dynamically without hardcoding obfuscated class names (complying with AGENTS.md anti-hardcoding guidelines).
 */

// 1. Matches the subscription & Ultimate Chill Pass bitmask evaluation method in the secure license manager
internal object ChillWallpaperGetSubscriptionBitmaskFingerprint : Fingerprint(
    returnType = "I",
    parameters = emptyList(),
    custom = { method, classDef ->
        val classHasKeyStore = classDef.methods.any { m ->
            try {
                m.implementation?.instructions?.any { inst ->
                    val ref = (inst as? ReferenceInstruction)?.reference?.toString().orEmpty()
                    ref.contains("AndroidKeyStore") || ref.contains("pmk")
                } == true
            } catch (_: Throwable) {
                false
            }
        }

        val instructions = try {
            method.implementation?.instructions?.toList().orEmpty()
        } catch (_: Throwable) {
            emptyList()
        }

        val getBooleanCount = instructions.count { inst ->
            val ref = (inst as? ReferenceInstruction)?.reference?.toString().orEmpty()
            ref.contains("Landroid/content/SharedPreferences;->getBoolean")
        }

        classHasKeyStore && method.returnType == "I" && method.parameterTypes.isEmpty() && getBooleanCount >= 10
    }
)

// 2. Matches the feature pack bitmask evaluation method in the secure license manager
internal object ChillWallpaperGetFeaturePackBitmaskFingerprint : Fingerprint(
    returnType = "I",
    parameters = emptyList(),
    custom = { method, classDef ->
        val classHasKeyStore = classDef.methods.any { m ->
            try {
                m.implementation?.instructions?.any { inst ->
                    val ref = (inst as? ReferenceInstruction)?.reference?.toString().orEmpty()
                    ref.contains("AndroidKeyStore") || ref.contains("pmk")
                } == true
            } catch (_: Throwable) {
                false
            }
        }

        val instructions = try {
            method.implementation?.instructions?.toList().orEmpty()
        } catch (_: Throwable) {
            emptyList()
        }

        val getBooleanCount = instructions.count { inst ->
            val ref = (inst as? ReferenceInstruction)?.reference?.toString().orEmpty()
            ref.contains("Landroid/content/SharedPreferences;->getBoolean")
        }

        classHasKeyStore && method.returnType == "I" && method.parameterTypes.isEmpty() && getBooleanCount in 4..9
    }
)
