/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.comments;

import java.util.ArrayList;
import java.util.List;

/** Loaded replies for tests outside this package: kept through the test reader, and let go of after. */
public final class RepliesForTests {
    private RepliesForTests() {
    }

    /**
     * Keeps one reply per [authorAndText] pair under the post [root], as Filter comments' hook
     * would once Threads loaded them. The switch has to be on, as on a phone.
     */
    public static void keep(String root, String... authorAndText) {
        keep(root, null, authorAndText);
    }

    public static void keep(String root, Long postedSeconds, String... authorAndText) {
        List<LoadedRepliesTest.Thread> threads = new ArrayList<>();
        for (int i = 0; i + 1 < authorAndText.length; i += 2) {
            String id = String.valueOf(7000 + i);
            LoadedRepliesTest.Post post = new LoadedRepliesTest.Post(id + "_9", authorAndText[i], authorAndText[i + 1]);
            post.takenAt = postedSeconds;
            threads.add(new LoadedRepliesTest.Thread(id, post));
        }
        LoadedReplies.Reader before = LoadedReplies.reader;
        LoadedReplies.reader = LoadedRepliesTest.FAKE;
        try {
            LoadedReplies.keep(root, threads);
        } finally {
            LoadedReplies.reader = before;
        }
    }

    public static void forget() {
        LoadedReplies.clear();
    }
}
