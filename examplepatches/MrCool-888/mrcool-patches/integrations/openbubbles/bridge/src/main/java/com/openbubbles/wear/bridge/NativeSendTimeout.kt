package com.openbubbles.wear.bridge

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive

internal fun interface NativeSendAttempt {
    @Throws(Exception::class)
    suspend fun send(): Boolean
}

internal suspend fun retryNativeSendTimeout(
    attempt: NativeSendAttempt,
    replacement: () -> NativeSendAttempt?,
    isTimeout: (Exception) -> Boolean,
    onRetrying: (Boolean) -> Unit,
): Boolean {
    try {
        return attempt.send()
    } catch (error: Exception) {
        if (!isTimeout(error)) throw error
        try {
            onRetrying(true)
            delay(3_000)
            currentCoroutineContext().ensureActive()
            return (replacement() ?: throw error).send()
        } finally {
            onRetrying(false)
        }
    }
}
