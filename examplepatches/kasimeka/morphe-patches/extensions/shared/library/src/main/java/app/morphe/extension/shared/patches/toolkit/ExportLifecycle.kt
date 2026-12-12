package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionState

/** Where the export session stands. The ledger saves it, so it survives process death. */
internal sealed interface SessionPhase {
    val state: SessionState

    data object Idle : SessionPhase {
        override val state = SessionState.IDLE
    }

    data object Running : SessionPhase {
        override val state = SessionState.RUNNING
    }

    data class Paused(val reason: String) : SessionPhase {
        override val state = SessionState.PAUSED
    }

    data object Completed : SessionPhase {
        override val state = SessionState.COMPLETED
    }

    data object Cancelled : SessionPhase {
        override val state = SessionState.CANCELLED
    }

    companion object {
        const val DEFAULT_PAUSE_REASON = "Paused"

        /**
         * Whether Safe Offload may check and trash: never while the queue is paused or cancelled.
         */
        @JvmStatic
        fun offloadMayRun(phase: SessionPhase): Boolean =
            when (phase) {
                Idle,
                Running,
                Completed -> true
                is Paused,
                Cancelled -> false
            }

        /**
         * The phase a saved session reloads in; a run cut short by process death comes back paused.
         */
        @JvmStatic
        fun restored(savedState: String?, savedReason: String?): SessionPhase {
            val paused = Paused(savedReason.orEmpty().ifEmpty { DEFAULT_PAUSE_REASON })
            return when (SessionState.entries.firstOrNull { it.name == savedState }) {
                SessionState.IDLE -> Idle
                SessionState.RUNNING,
                SessionState.PAUSED,
                null -> paused
                SessionState.COMPLETED -> Completed
                SessionState.CANCELLED -> Cancelled
            }
        }
    }
}

/** Why a run was asked to stop. */
internal sealed interface StopRequest {
    data class Pause(val reason: String) : StopRequest

    data object Cancel : StopRequest

    /** A new session or a retry takes the place of the run in progress. */
    data object Replace : StopRequest
}

/** The engine's run loop and any stop asked of it. [EngineState.next] is the only way to move. */
internal sealed interface EngineState {
    data object Idle : EngineState

    data object Running : EngineState

    /** Running, with one worker waiting for the connection to come back. */
    data object WaitingForNetwork : EngineState

    /** The loop is still going and has been asked to stop. */
    data class Stopping(val request: StopRequest) : EngineState

    /** No loop, and the last stop asked for stands until the next session clears it. */
    data class Stopped(val request: StopRequest) : EngineState

    sealed interface Event {
        data object Start : Event

        data class Pause(val reason: String) : Event

        data object Cancel : Event

        data object Replace : Event

        data object ClearStop : Event

        data object NetworkLost : Event

        data object NetworkBack : Event

        data object LoopEnded : Event
    }

    /** How a run that is ending leaves the session. */
    sealed interface Outcome {
        val phase: SessionPhase

        data object Completed : Outcome {
            override val phase = SessionPhase.Completed
        }

        data class Paused(val reason: String) : Outcome {
            override val phase = SessionPhase.Paused(reason)
        }

        data object Cancelled : Outcome {
            override val phase = SessionPhase.Cancelled
        }
    }

    companion object {
        private const val CANCELLING_NOTE = "Cancelling..."
        private const val CANCELLED_NOTE = "Export cancelled"
        private const val WAITING_NOTE = "Waiting for internet connection..."

        @JvmStatic
        fun next(state: EngineState, event: Event): EngineState =
            when (event) {
                Event.Start -> if (runsLoop(state)) state else Running
                is Event.Pause -> stop(state, StopRequest.Pause(event.reason))
                Event.Cancel -> stop(state, StopRequest.Cancel)
                Event.Replace -> replace(state)
                Event.ClearStop -> clearStop(state)
                Event.NetworkLost -> if (state == Running) WaitingForNetwork else state
                Event.NetworkBack -> if (state == WaitingForNetwork) Running else state
                Event.LoopEnded -> loopEnded(state)
            }

        /** True while the run loop's threads are going, stopping or not. */
        @JvmStatic
        fun runsLoop(state: EngineState): Boolean =
            when (state) {
                Running,
                WaitingForNetwork,
                is Stopping -> true
                Idle,
                is Stopped -> false
            }

        @JvmStatic
        fun stopRequested(state: EngineState): Boolean =
            when (state) {
                is Stopping,
                is Stopped -> true
                Idle,
                Running,
                WaitingForNetwork -> false
            }

        /** How the session ends if the run ends in [state]. */
        @JvmStatic
        fun outcome(state: EngineState): Outcome =
            when (state) {
                Idle,
                Running,
                WaitingForNetwork -> Outcome.Completed
                is Stopping -> outcomeOf(state.request)
                is Stopped -> outcomeOf(state.request)
            }

        /** The banner line for [state], or null when there is nothing to say. */
        @JvmStatic
        fun statusNote(state: EngineState): String? =
            when (state) {
                Idle,
                Running -> null
                WaitingForNetwork -> WAITING_NOTE
                is Stopping -> stoppingNote(state.request)
                is Stopped -> stoppedNote(state.request)
            }

        private fun stop(state: EngineState, request: StopRequest): EngineState =
            if (runsLoop(state)) Stopping(request) else Stopped(request)

        private fun replace(state: EngineState): EngineState =
            when (state) {
                Running,
                WaitingForNetwork -> Stopping(StopRequest.Replace)
                Idle,
                is Stopping,
                is Stopped -> state
            }

        private fun clearStop(state: EngineState): EngineState =
            when (state) {
                is Stopping -> Running
                is Stopped -> Idle
                Idle,
                Running,
                WaitingForNetwork -> state
            }

        private fun loopEnded(state: EngineState): EngineState =
            when (state) {
                Running,
                WaitingForNetwork -> Idle
                is Stopping -> Stopped(state.request)
                Idle,
                is Stopped -> state
            }

        private fun outcomeOf(request: StopRequest): Outcome =
            when (request) {
                is StopRequest.Pause -> Outcome.Paused(request.reason)
                StopRequest.Cancel -> Outcome.Cancelled
                StopRequest.Replace -> Outcome.Paused(SessionPhase.DEFAULT_PAUSE_REASON)
            }

        private fun stoppingNote(request: StopRequest): String? =
            when (request) {
                is StopRequest.Pause -> request.reason
                StopRequest.Cancel -> CANCELLING_NOTE
                StopRequest.Replace -> null
            }

        private fun stoppedNote(request: StopRequest): String =
            when (request) {
                is StopRequest.Pause -> request.reason
                StopRequest.Cancel -> CANCELLED_NOTE
                StopRequest.Replace -> SessionPhase.DEFAULT_PAUSE_REASON
            }
    }
}
