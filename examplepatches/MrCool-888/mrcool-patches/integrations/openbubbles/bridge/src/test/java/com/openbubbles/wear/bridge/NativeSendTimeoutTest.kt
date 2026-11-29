package com.openbubbles.wear.bridge

import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class NativeSendTimeoutTest {
    private val timeout = Exception("native timeout")

    @Test fun retriesOnceAfterASuspendedSendTimesOut() = runBlocking {
        var attempts = 0
        val statuses = mutableListOf<Boolean>()
        val accepted = retryNativeSendTimeout({
            yield()
            if (++attempts == 1) throw timeout
            assertEquals(listOf(true), statuses)
            true
        }, { it === timeout }, { true }, { statuses.add(it) })

        assertTrue(accepted)
        assertEquals(2, attempts)
        assertEquals(listOf(true, false), statuses)
    }

    @Test fun aSecondTimeoutIsReturnedWithoutAnotherAttempt() = runBlocking {
        var attempts = 0
        val statuses = mutableListOf<Boolean>()
        val result = runCatching {
            retryNativeSendTimeout({
                attempts++
                throw timeout
            }, { it === timeout }, { true }, { statuses.add(it) })
        }

        assertSame(timeout, result.exceptionOrNull())
        assertEquals(2, attempts)
        assertEquals(listOf(true, false), statuses)
    }

    @Test fun skipsARetryWhenTheMessageIsNoLongerPending() = runBlocking {
        var attempts = 0
        val statuses = mutableListOf<Boolean>()
        val result = runCatching {
            retryNativeSendTimeout({
                attempts++
                throw timeout
            }, { it === timeout }, { false }, { statuses.add(it) })
        }

        assertSame(timeout, result.exceptionOrNull())
        assertEquals(1, attempts)
        assertEquals(listOf(true, false), statuses)
    }

    @Test fun preservesOtherErrorsAndSuccess() = runBlocking {
        val failure = IllegalStateException("some other failure")
        val result = runCatching {
            retryNativeSendTimeout({ throw failure }, { it === timeout },
                { error("checked a failed send") }, { fail("reported a retry for an unrelated failure") })
        }
        assertSame(failure, result.exceptionOrNull())
        assertTrue(retryNativeSendTimeout({ true }, { error("checked a successful send") },
            { false }, { fail("reported a retry for a successful send") }))
    }

    @Test fun cancellationDuringTheDelayPreventsRetry() = runBlocking {
        var attempts = 0
        val statuses = mutableListOf<Boolean>()
        val send = launch {
            retryNativeSendTimeout({
                attempts++
                throw timeout
            }, { it === timeout }, { true }, { statuses.add(it) })
            fail("The retry should have been cancelled")
        }
        yield()
        send.cancelAndJoin()
        assertEquals(1, attempts)
        assertEquals(listOf(true, false), statuses)
    }
}
