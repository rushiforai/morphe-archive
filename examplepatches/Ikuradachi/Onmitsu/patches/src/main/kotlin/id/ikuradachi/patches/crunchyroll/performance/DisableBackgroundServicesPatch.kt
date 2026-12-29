package id.ikuradachi.patches.crunchyroll.performance

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import id.ikuradachi.patches.crunchyroll.shared.Constants.COMPATIBILITY_CRUNCHYROLL

@Suppress("unused")
val disableBackgroundServicesPatch = bytecodePatch(
    name = "Disable background services",
    description = "Disables background broadcast receivers, schedulers, widget polling, Firebase sessions initialization, Remote Config real-time SSE streaming, Razorpay startup initializers, and DataTransport scheduling to eliminate background wakeups and idle battery drain.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRUNCHYROLL)
    category("Performance")

    execute {
        // Target 1: Google Engage continuation broadcast receiver
        GoogleEngageBroadcastReceiverFingerprint.matchAll(1..1).single().method.addInstruction(0, "return-void")

        // Target 2: Google Engage background task publisher scheduler
        GoogleEngagePublisherFingerprint.matchAll(1..1).single().method.addInstruction(0, "return-void")

        // Target 3: Continue Watching Glance widget receiver onEnabled
        ContinueWatchingWidgetReceiverOnEnabledFingerprint.matchAll(1..1).single().method.addInstruction(0, "return-void")

        // Target 4: Continue Watching 30-minute recurring PeriodicWorkRequest scheduler
        ContinueWatchingPeriodicSchedulerFingerprint.matchAll(1..1).single().method.addInstruction(0, "return-void")

        // Firebase Sessions eager startup (lifecycle callbacks + @Background coroutine)
        val sessionsInitMatch = FirebaseSessionsInitFingerprint.matchAll(1..1).single()
        sessionsInitMatch.method.addInstruction(sessionsInitMatch.instructionMatches.single().index + 1, "return-void")

        // Target 5: Firebase SharedSessionRepositoryImpl background coroutine init
        val sharedSessionInitMatch = FirebaseSharedSessionRepositoryInitFingerprint.matchAll(1..1).single()
        sharedSessionInitMatch.method.addInstruction(
            sharedSessionInitMatch.instructionMatches.single().index + 1,
            "return-void",
        )

        // Target 6: Google DataTransport JobScheduler upload dispatcher
        DataTransportJobInfoSchedulerFingerprint.matchAll(1..1).single().method.addInstruction(0, "return-void")

        // Target 7: Google DataTransport central scheduler & AlarmManager fallback
        DataTransportDefaultSchedulerFingerprint.matchAll(1..1).single().method.addInstructions(
            0,
            """
                if-eqz p3, :done
                const/4 v0, 0x0
                invoke-interface {p3, v0}, Lcom/google/android/datatransport/TransportScheduleCallback;->onSchedule(Ljava/lang/Exception;)V
                :done
                return-void
            """.trimIndent(),
        )
        DataTransportAlarmManagerSchedulerFingerprint.matchAll(1..1).single().method.addInstruction(0, "return-void")

        // Target 8: Razorpay androidx.startup auto-initializers (Lumberjack telemetry + API 34+ WebView warmup)
        RazorpayCoreInitializerFingerprint.matchAll(1..1).single().method.addInstruction(0, "return-void")
        RazorpayWebViewInitializerFingerprint.matchAll(1..1).single().method.addInstruction(0, "return-void")

        // Target 9: Firebase Remote Config persistent real-time SSE stream
        ConfigRealtimeStartHttpConnectionFingerprint.matchAll(1..1).single().method.addInstruction(0, "return-void")
        ConfigRealtimeBeginStreamFingerprint.matchAll(1..1).single().method.addInstruction(0, "return-void")
    }
}
