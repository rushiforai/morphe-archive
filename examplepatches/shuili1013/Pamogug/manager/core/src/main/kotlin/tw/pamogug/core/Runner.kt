package tw.pamogug.core

import kotlinx.coroutines.flow.StateFlow
import java.io.File

sealed interface PatchState {
    data object Idle : PatchState
    data class Running(val step: PatchStep, val patch: String? = null, val done: Int = 0, val total: Int = 0) : PatchState
    /** [apk] is signed and ready to install. */
    data class Done(val apk: File) : PatchState
    data class Failed(val message: String, val outOfMemory: Boolean = false) : PatchState
}

/** Patches on the phone, in a process of its own that survives the app leaving the screen. */
interface PatchRunner {
    val state: StateFlow<PatchState>
    /** The log of the current or last run, for the user to share. */
    val log: File
    fun inspect(apk: File): ApkInfo
    fun patches(): List<PatchInfo>
    /** Starts a run unless one is going on. [patches] null means those enabled by default. */
    fun start(input: File, patches: Set<String>? = null)
    fun cancel()
}
