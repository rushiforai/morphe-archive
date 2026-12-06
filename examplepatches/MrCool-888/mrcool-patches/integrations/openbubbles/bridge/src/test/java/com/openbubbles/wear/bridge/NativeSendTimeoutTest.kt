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

    @Test fun sendsAReplacementOnceAfterASuspendedSendTimesOut() = runBlocking {
        var attempts = 0
        var replacements = 0
        val statuses = mutableListOf<Boolean>()
        val accepted = retryNativeSendTimeout({
            attempts++
            yield()
            throw timeout
        }, {
            NativeSendAttempt {
                replacements++
                assertEquals(listOf(true), statuses)
                true
            }
        }, { it === timeout }, { statuses.add(it) })

        assertTrue(accepted)
        assertEquals(1, attempts)
        assertEquals(1, replacements)
        assertEquals(listOf(true, false), statuses)
    }

    @Test fun aSecondTimeoutIsReturnedWithoutAnotherAttempt() = runBlocking {
        val replacementTimeout = Exception("replacement timeout")
        var replacements = 0
        val statuses = mutableListOf<Boolean>()
        val result = runCatching {
            retryNativeSendTimeout({ throw timeout }, {
                NativeSendAttempt {
                    replacements++
                    throw replacementTimeout
                }
            }, { true }, { statuses.add(it) })
        }

        assertSame(replacementTimeout, result.exceptionOrNull())
        assertEquals(1, replacements)
        assertEquals(listOf(true, false), statuses)
    }

    @Test fun skipsARetryWhenTheMessageIsNoLongerPending() = runBlocking {
        var attempts = 0
        val statuses = mutableListOf<Boolean>()
        val result = runCatching {
            retryNativeSendTimeout({
                attempts++
                throw timeout
            }, { null }, { it === timeout }, { statuses.add(it) })
        }

        assertSame(timeout, result.exceptionOrNull())
        assertEquals(1, attempts)
        assertEquals(listOf(true, false), statuses)
    }

    @Test fun preservesOtherErrorsAndSuccess() = runBlocking {
        val failure = IllegalStateException("some other failure")
        val result = runCatching {
            retryNativeSendTimeout({ throw failure }, { error("prepared an unrelated replacement") },
                { it === timeout }, { fail("reported a retry for an unrelated failure") })
        }
        assertSame(failure, result.exceptionOrNull())
        assertTrue(retryNativeSendTimeout({ true }, { error("prepared a replacement after success") },
            { error("checked a successful send") }, { fail("reported a retry for a successful send") }))
    }

    @Test fun cancellationDuringTheDelayPreventsRetry() = runBlocking {
        var attempts = 0
        val statuses = mutableListOf<Boolean>()
        val send = launch {
            retryNativeSendTimeout({
                attempts++
                throw timeout
            }, { error("prepared a replacement after cancellation") }, { it === timeout }, { statuses.add(it) })
            fail("The retry should have been cancelled")
        }
        yield()
        send.cancelAndJoin()
        assertEquals(1, attempts)
        assertEquals(listOf(true, false), statuses)
    }
}
