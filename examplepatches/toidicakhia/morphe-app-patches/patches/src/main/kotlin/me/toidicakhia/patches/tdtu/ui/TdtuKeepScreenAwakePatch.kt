package me.toidicakhia.patches.tdtu.ui

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants.TDTU_COMPATIBILITY
import me.toidicakhia.patches.tdtu.TDTU_BIT_KEEP_SCREEN_ON
import me.toidicakhia.patches.tdtu.setTdtuAppliedPatchBit
import me.toidicakhia.patches.tdtu.setTdtuConfigBoolean
import me.toidicakhia.patches.tdtu.tdtuWindowHookPatch

@Suppress("unused")
val tdtuKeepScreenAwakePatch = patch(
    name = "Keep screen awake",
    description = "Keeps the device screen awake while viewing TDTU Student (useful for schedules, exam rooms, and PDFs) via FLAG_KEEP_SCREEN_ON.",
    default = false,
) {
    compatibleWith(TDTU_COMPATIBILITY)
    dependsOn(tdtuWindowHookPatch)

    execute {
        setTdtuConfigBoolean("keepScreenOn", true)
        setTdtuAppliedPatchBit(TDTU_BIT_KEEP_SCREEN_ON)
    }
}
