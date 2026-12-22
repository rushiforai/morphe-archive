package app.tweakbox.extension.reddit;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Serializes index loads and member enrichment for one search session. */
final class ChatSearchWorker {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private Future<?> pending;
    // Worker-owned cache state.
    volatile ChatCache cache;
    private List<?> workerRoomSource;
    private List<?> workerMemberSource;
    private List<ChatPeople.Member> workerAllMembers;

    volatile java.util.Set<String> unread = Collections.emptySet();

    void prepareUnread(Object session, Runnable ready) {
        android.content.SharedPreferences reminders = ChatReadActions.reminders(session);
        executor.execute(() -> {
            unread = ChatUnread.snapshot(session, reminders);
            if (!unread.isEmpty()) ready.run();
        });
    }

    void cancel(boolean interrupt) {
        if (pending != null) pending.cancel(interrupt);
    }

    void submit(Runnable task) {
        pending = executor.submit(task);
    }

    private ChatCache local;
    private ChatCache mergedWith;

    void close() {
        executor.shutdownNow();
    }

    ChatCache load(Context context, Object session, boolean global, String roomId, String roomName,
                   List<?> messages, Object model, ChatCache shared) throws InterruptedException {
        if (global) {
            if (shared != null) cache = shared;
            else if (cache == null) cache = ChatCache.loadGlobal(context, session);
        } else {
            if (local == null || workerRoomSource != messages || cache == null) {
                local = ChatCache.loadRoom(context, session, roomId, roomName, messages, ChatPeople.readPinned(model));
                workerRoomSource = messages;
                cache = null;
            }
            if (cache == null || mergedWith != shared) {
                cache = ChatCatalog.overlay(local, shared, roomId);
                mergedWith = shared;
                workerMemberSource = null;
            }
        }
        return cache;
    }

    List<ChatPeople.Member> findRoomMembers(Object model, ChatCache cache, String term)
            throws InterruptedException {
        if (model == null) return Collections.emptyList();
        List<?> source = ChatPeople.joined(model);
        if (source == null) return Collections.emptyList();
        if (source != workerMemberSource || workerAllMembers == null) {
            List<ChatPeople.Member> raw = ChatPeople.read(model, source);
            List<ChatPeople.Member> enriched = new ArrayList<>(raw.size());
            for (ChatPeople.Member m : raw) {
                String resolved = cache.resolveAvatar(m.id, m.avatar);
                enriched.add(new ChatPeople.Member(m.id, m.name, resolved, m.host ? 100 : 0, false, false));
            }
            workerAllMembers = enriched;
            workerMemberSource = source;
        }
        return filterDirectory(workerAllMembers, term);
    }

    static List<ChatPeople.Member> filterDirectory(List<ChatPeople.Member> source, String term)
            throws InterruptedException {
        if (source == null || source.isEmpty()) return Collections.emptyList();
        if (term == null || term.isEmpty()) return source;
        String needle = ChatSearchIndex.fold(term);
        List<ChatPeople.Member> result = new ArrayList<>();
        for (ChatPeople.Member member : source) {
            if (Thread.interrupted()) throw new InterruptedException();
            if (member.searchable.contains(needle)) result.add(member);
        }
        return result;
    }
}
