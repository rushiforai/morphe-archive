package app.template.patches.flatequalizer.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_FLATEQUALIZER
import app.template.patches.shared.addInstructionsWithLabelsChecked
import com.android.tools.smali.dexlib2.AccessFlags
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

// Singular methods that report a result (every concrete overload answers false) and the ones that
// return nothing (return at once). The class is kept by R8 (com.singular.sdk.Singular).
private val SINGULAR_BOOLEAN = setOf("init", "event", "eventJSON", "revenue", "customRevenue")
private val SINGULAR_VOID = setOf(
    "adRevenue", "setFCMDeviceToken", "setGCMDeviceToken", "setCustomUserId", "setDeviceCustomUserId",
    "onActivityResumed", "onActivityPaused",
)

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_FLATEQUALIZER)

    execute {
        // 1. Firebase Analytics (and the ad ID), Crashlytics and Sessions read as off, as the
        // manifest switches would set them but in the bytecode (no resource re-encode, rule 12).
        // Firebase Performance is not bundled.
        forceFirebaseManifestSwitches(
            app = "Flat Equalizer",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
        )

        // 2. The "analytics user id" that PremiumHelper's startup, analytics and Toto await normally
        // comes from Firebase (stock waits up to 120 s once, then falls back to a saved UUID). The
        // hook skips that wait and keeps the Firebase instance id out of Toto and analytics: it reads
        // the saved "app_instance_id" from the PremiumHelper preferences, makes and saves a UUID when
        // there is none, and returns it, so the id stays stable across calls and launches. The two
        // field references (entry object -> preferences holder -> SharedPreferences) are read from the
        // coroutine that stock uses to read the same key.
        val entry = appInstanceIdEntry()
        val (holderField, prefsField) = appInstanceIdFields()
        val registers = entry.implementation!!.registerCount
        if (AccessFlags.STATIC.isSet(entry.accessFlags) || registers !in 4..16) {
            throw PatchException("Disable telemetry: unexpected user-id entry shape (static=${AccessFlags.STATIC.isSet(entry.accessFlags)}, registers=$registers)")
        }
        // Every path returns here, so the stock registers (parameters included) are free after the
        // first read of p0; v0-v3 all sit below v16.
        entry.addInstructionsWithLabelsChecked(
            0,
            """
                iget-object v0, p0, $holderField
                iget-object v0, v0, $prefsField
                const-string v1, "app_instance_id"
                const/4 v2, 0x0
                invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v2
                if-eqz v2, :generate
                invoke-virtual {v2}, Ljava/lang/String;->length()I
                move-result v3
                if-nez v3, :done
                :generate
                invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;
                move-result-object v2
                invoke-virtual {v2}, Ljava/util/UUID;->toString()Ljava/lang/String;
                move-result-object v2
                invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object v3
                invoke-interface {v3, v1, v2}, Landroid/content/SharedPreferences${'$'}Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object v3
                invoke-interface {v3}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
                :done
                return-object v2
            """,
        )

        // 3. Singular: init and every event/revenue call report false, the token, user-id and
        // lifecycle hooks return at once, so the SDK never starts.
        val concrete = mutableClassDefBy(SINGULAR).methods.filter { it.implementation != null }
        for (name in SINGULAR_BOOLEAN) {
            val methods = concrete.filter { it.name == name && it.returnType == "Z" }
            if (methods.isEmpty()) throw PatchException("Disable telemetry: no concrete $SINGULAR->$name(...)Z")
            if (name == "init" && methods.size < 2) {
                throw PatchException("Disable telemetry: expected both Singular.init overloads, found ${methods.size}")
            }
            methods.forEach { it.returnEarly(false) }
        }
        for (name in SINGULAR_VOID) {
            val methods = concrete.filter { it.name == name && it.returnType == "V" }
            if (methods.isEmpty()) throw PatchException("Disable telemetry: no concrete $SINGULAR->$name(...)V")
            methods.forEach { it.returnEarly() }
        }
    }
}
