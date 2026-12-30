package tw.pamogug.manager

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import tw.pamogug.manager.update.UpdateFlow
import tw.pamogug.manager.update.UpdateStep
import tw.pamogug.manager.update.compareVersions
import tw.pamogug.manager.update.updateIn
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.Collections
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class UpdateFlowTest {
    private val server = Server()
    private val job = Job()
    private val visited = Collections.synchronizedList(mutableListOf<String>())
    private var offline = false
    private val flow = UpdateFlow("2.0.3", CoroutineScope(job + Dispatchers.Default), Dispatchers.IO, ::connect)

    /** GitHub's address leads to the local server, which speaks plain HTTP. */
    private fun connect(url: URL): HttpURLConnection {
        visited += url.toString()
        if (offline) throw IOException("No network")
        return URL("http://127.0.0.1:${server.port}${url.path}").openConnection() as HttpURLConnection
    }

    private fun answer(version: String) = """{"tag_name": "v$version", "body": "…", "assets": []}"""

    private fun outcome(vararg replies: Reply): UpdateStep {
        server.replies.run { clear(); addAll(replies) }
        flow.check()
        return runBlocking { withTimeout(20_000) { flow.step.first { it != UpdateStep.Idle && it != UpdateStep.Checking } } }
    }

    @After fun close() {
        job.cancel()
        server.close()
    }

    @Test fun `versions are compared as numbers`() {
        for ((older, newer) in listOf("2.0.1" to "2.0.2", "2.0.9" to "2.0.10", "1.0.3" to "2.0.0", "2.0.1" to "2.1", "2.9.9" to "10.0")) {
            assertTrue(compareVersions(older, newer) < 0, "$older $newer")
            assertTrue(compareVersions(newer, older) > 0, "$older $newer")
        }
        assertEquals(0, compareVersions("2.0", "2.0.0"))
    }

    @Test fun `only a newer release is told of`() {
        assertEquals(UpdateStep.Newer("2.0.10"), updateIn(answer("2.0.10"), "2.0.3"))
        for (version in listOf("2.0.3", "2.0.2", "1.0.3")) assertEquals(UpdateStep.Newest, updateIn(answer(version), "2.0.3"), version)
    }

    @Test fun `an answer that is not a release of this app is unclear`() {
        val wrong = listOf("", "<html>", "[]", "{}", """{"tag_name": null}""", answer("9"), answer("9.0/../../x"), answer("9.0-beta"), answer("9999999.0"))
        for (one in wrong) assertEquals(UpdateStep.Unclear, updateIn(one, "2.0.3"), one)
    }

    @Test fun `GitHub is asked only when told to, and once`() {
        assertEquals(UpdateStep.Idle, flow.step.value)
        assertTrue(visited.isEmpty())
        assertEquals(UpdateStep.Newer("2.0.4"), outcome(Reply(body = answer("2.0.4").toByteArray())))
        assertEquals(listOf(UpdateFlow.LATEST), visited)
    }

    @Test fun `too many questions`() = assertEquals(UpdateStep.Limited, outcome(Reply(code = 403)))

    @Test fun `a fault of the server is unclear`() = assertEquals(UpdateStep.Unclear, outcome(Reply(code = 500)))

    @Test fun `no network`() {
        offline = true
        assertEquals(UpdateStep.Offline, outcome())
    }
}
