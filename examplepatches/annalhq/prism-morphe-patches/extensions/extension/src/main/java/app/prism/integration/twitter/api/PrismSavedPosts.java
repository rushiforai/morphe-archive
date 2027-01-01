package app.prism.integration.twitter.api;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** Session-local confirmations, observed by the native Compose icon for each post. */
public final class PrismSavedPosts {
    private static final int MAX_CONFIRMED = 512;
    private static final Set<String> confirmed = new LinkedHashSet<>();
    private static final Map<String, PostState> states = new HashMap<>();
    private static final ReferenceQueue<Object> released = new ReferenceQueue<>();
    private static long generation;

    private PrismSavedPosts() {}

    public static synchronized Object stateFor(String postId) {
        if (!PrismPostCapture.validPostId(postId)) return null;
        forgetReleasedStates();
        PostState existing = states.get(postId);
        Object value = existing == null ? null : existing.get();
        if (value == null) {
            value = newState(confirmed.contains(postId));
            states.put(postId, new PostState(postId, value));
        }
        return value;
    }

    public static boolean isSaved(Object state) {
        return state != null && readState(state);
    }

    static synchronized long generation() {
        return generation;
    }

    static synchronized boolean confirm(String postId, long submittedGeneration) {
        if (generation != submittedGeneration) return false;
        if (!confirmed.add(postId)) return true;
        forgetReleasedStates();
        if (confirmed.size() > MAX_CONFIRMED) {
            var entries = confirmed.iterator();
            String oldest = entries.next();
            entries.remove();
            updateState(oldest, false);
        }
        updateState(postId, true);
        return true;
    }

    static synchronized void clear() {
        generation++;
        confirmed.clear();
    }

    static synchronized void refreshStates() {
        forgetReleasedStates();
        for (String postId : states.keySet()) updateState(postId, confirmed.contains(postId));
    }

    private static void updateState(String postId, boolean saved) {
        PostState reference = states.get(postId);
        Object state = reference == null ? null : reference.get();
        if (state != null) writeState(state, saved);
    }

    private static void forgetReleasedStates() {
        PostState reference;
        while ((reference = (PostState) released.poll()) != null) {
            states.remove(reference.postId, reference);
        }
    }

    // The inline-icon patch binds these methods to NewX's existing Compose runtime.
    private static Object newState(boolean saved) {
        throw new IllegalStateException("NewX snapshot state bridge is unavailable.");
    }

    private static boolean readState(Object state) {
        throw new IllegalStateException("NewX snapshot state bridge is unavailable.");
    }

    private static void writeState(Object state, boolean saved) {
        throw new IllegalStateException("NewX snapshot state bridge is unavailable.");
    }

    private static final class PostState extends WeakReference<Object> {
        final String postId;

        PostState(String postId, Object state) {
            super(state, released);
            this.postId = postId;
        }
    }
}
