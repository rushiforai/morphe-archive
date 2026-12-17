/*
 * Copyright (C) 2026 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-16
 */

package app.morphe.extension.assistant;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import androidx.concurrent.futures.ResolvableFuture;

import org.junit.Test;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class AssistantFutureTest {
    @Test
    public void sdkFailureWithoutDownloadCallbackClearsBusyAndReportsFailure() {
        AssistantFuture<Void> request = new AssistantFuture<>();
        ResolvableFuture<Void> sdkFuture = ResolvableFuture.create();
        List<String> outcomes = new ArrayList<>();
        request.observe(sdkFuture, Runnable::run, ignored -> outcomes.add("ready"), error -> {
            assertFalse(request.isPending());
            outcomes.add(error.getMessage());
        });

        sdkFuture.setException(new IOException("AI Core disconnected"));

        assertEquals(List.of("AI Core disconnected"), outcomes);
    }

    @Test
    public void cancellingAfterCallbackQueuedCannotPublishOldResultForReplacement() {
        AssistantFuture<Integer> request = new AssistantFuture<>();
        Queue<Runnable> main = new ArrayDeque<>();
        List<Integer> statuses = new ArrayList<>();
        List<Throwable> failures = new ArrayList<>();
        ResolvableFuture<Integer> staleProbe = ResolvableFuture.create();
        request.observe(staleProbe, main::add, statuses::add, failures::add);
        staleProbe.set(1);
        assertTrue(request.cancel());

        ResolvableFuture<Integer> currentProbe = ResolvableFuture.create();
        request.observe(currentProbe, main::add, statuses::add, failures::add);
        main.remove().run();
        assertTrue(request.isPending());
        currentProbe.set(2);
        main.remove().run();

        assertEquals(List.of(2), statuses);
        assertTrue(failures.isEmpty());
        assertFalse(request.isPending());
    }
}
