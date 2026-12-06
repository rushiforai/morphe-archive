package arpit.morphe.patches.healthifyme.workout

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import arpit.morphe.patches.healthifyme.shared.Constants.COMPATIBILITY_HEALTHIFYME
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Unlocks the client-side premium workout locks.
 *
 * All four locks are plain Gson model booleans that the UI reads locally (category list
 * badge, set row treatment, media-workout detail overlay, set-detail blur), so forcing
 * the getters to "unlocked" removes the lock UI regardless of the cached server payload.
 *
 * The three primitive getters keep their existing bodies but are prefixed with
 * `const/4 v0, 0x0; return v0`; the nullable `Boolean` getter returns
 * `Boolean.FALSE`, preserving the callers' existing `null`-as-false handling.
 *
 * The call-site counts are asserted at patch time: they are identical in v31.5 and
 * v31.6 (3 / 1 / 1 / 5), so a future build that adds or moves a locked path fails the
 * patch instead of silently leaving it enabled.
 *
 * Playback caveat: this only unlocks the client-side model/UI layer. The media URLs and
 * streaming content are delivered by the server, so a real account limit may still stop
 * playback at the player.
 */
@Suppress("unused")
val unlockPremiumWorkoutsPatch = bytecodePatch(
    name = "Unlock premium workouts",
    description = "Unlocks the client-side premium workout locks: workout categories, " +
        "workout sets, workout details, and the workout set detail response are always " +
        "treated as unlocked, so lock badges and paywall overlays are removed. Media " +
        "playback and workout content may still be gated by the server.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HEALTHIFYME)

    execute {
        //
        // Target 1 — workout category lock (`WorkoutSetCategory.getIsLocked()Z`).
        //
        // Read by `WorkoutSetsCategoryListActivity` (lock badge and locked-item
        // treatment) and copied into the detail model by `jc0/i` (31.6) / `rc0/i`
        // (31.5). Three invoke sites in both versions.
        //
        val categoryLock = WorkoutSetCategoryIsLockedFingerprint.method
        assertCallSites(categoryLock, 3)
        categoryLock.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        //
        // Target 2 — workout set lock (`WorkoutSet.getIsLocked()Z`).
        //
        // Applied by the category-list item binder
        // (`WorkoutSetsCategoryListActivity$a`); one invoke site in both versions.
        //
        val workoutSetLock = WorkoutSetIsLockedFingerprint.method
        assertCallSites(workoutSetLock, 1)
        workoutSetLock.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        //
        // Target 3 — media-workout detail lock (`WorkoutDetailModel.getIsLocked()Z`).
        //
        // Captured by `MediaWorkoutMainViewModel$e.onSuccess()` and used by
        // `MediaWorkoutMainActivity` to draw/hide the lock overlay; one invoke site in
        // both versions.
        //
        val workoutDetailLock = WorkoutDetailModelIsLockedFingerprint.method
        assertCallSites(workoutDetailLock, 1)
        workoutDetailLock.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        //
        // Target 4 — workout set detail response lock
        // (`WorkoutSetDetailResponse.getIsLocked()`).
        //
        // `WorkoutSetsDetailActivity` (and the `e20/h` / `m20/h` view-model path) use
        // this nullable flag to blur/block the set detail and to seed
        // `WorkoutDetailModel`. Five invoke sites in both versions. Returning
        // `Boolean.FALSE` matches the callers' existing null-as-false behavior.
        //
        val workoutSetDetailLock = WorkoutSetDetailResponseIsLockedFingerprint.method
        assertCallSites(workoutSetDetailLock, 5)
        workoutSetDetailLock.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """,
        )
    }
}

/**
 * Fails the patch when [method] does not have exactly [expected] invoke sites in the
 * APK. The counts are version-specific hunts (v31.5 and v31.6 currently agree), so any
 * drift means a locked path could be left unhandled.
 */
private fun BytecodePatchContext.assertCallSites(method: MethodReference, expected: Int) {
    val callSites = countCallSitesOf(method)
    check(callSites == expected) {
        "Expected ${method.definingClass}->${method.name} to have exactly $expected " +
            "call sites, found $callSites."
    }
}

/**
 * Counts instructions across all app classes that invoke [reference].
 */
private fun BytecodePatchContext.countCallSitesOf(reference: MethodReference): Int {
    var callSites = 0
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            method.implementation?.instructions?.forEach { instruction ->
                if (instruction is ReferenceInstruction) {
                    val target = instruction.reference
                    if (target is MethodReference &&
                        target.definingClass == reference.definingClass &&
                        target.name == reference.name &&
                        target.returnType == reference.returnType &&
                        target.parameterTypes == reference.parameterTypes
                    ) {
                        callSites++
                    }
                }
            }
        }
    }
    return callSites
}
