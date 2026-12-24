package app.tweakbox.extension.reddit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** One worker-side query, including room selection and the history demand it can satisfy. */
final class ChatSearchBatch {
    final List<ChatPeople.Member> directory;
    final ChatQuery parsed;
    final ChatBrowse matches;
    final int available;
    final Map<String, Integer> activeRoomCounts;
    final List<ChatSearchIndex.SenderOption> senderOptions;
    final Set<String> candidates;
    final ChatHistoryCursor.Window window;
    final ChatQuery asked;
    final boolean singleAscii;
    final boolean unread;
    final java.util.Set<String> highlighted;

    ChatSearchBatch(ChatSearchWorker worker, ChatCache loaded, ChatQuery.ScopeKind scopeKind,
                    String roomId, String roomName, Object roomModel, String words, ChatQuery.FilterSpec filterSpec,
                    java.util.function.BooleanSupplier cancelled) throws InterruptedException {
        boolean global = scopeKind == ChatQuery.ScopeKind.GLOBAL;
        ChatSelections rooms = global ? ChatRoomFilter.scope(loaded.rooms, filterSpec, worker.unread) : ChatSelections.EMPTY;
        parsed = new ChatQuery(words, global ? filterSpec.withRooms(rooms) : filterSpec,
                scopeKind, roomId, roomName);
        matches = !parsed.hasCriteria && loaded.browse != null ? loaded.browse
                : browse(loaded, loaded.search(parsed, global ? null : roomId, cancelled), filterSpec);
        if (cancelled.getAsBoolean()) throw new InterruptedException();
        available = loaded.totalMessages(global ? null : roomId);
        List<ChatSearchIndex.Match> msgs = matches.messages;

        activeRoomCounts = new HashMap<>();
        if (global) {
            if (filterSpec.hasMessageConstraint() || parsed.hasOperators) {
                for (ChatSearchIndex.Match m : msgs) {
                    if (m.message.roomId != null) {
                        activeRoomCounts.put(m.message.roomId,
                                activeRoomCounts.getOrDefault(m.message.roomId, 0) + 1);
                    }
                }
                List<ChatPeople.Member> activeChats = new ArrayList<>();
                for (ChatPeople.Member r : loaded.rooms) {
                    if (activeRoomCounts.containsKey(r.id)) {
                        activeChats.add(r);
                    }
                }
                directory = activeChats;
            } else {
                directory = ChatSearchWorker.filterDirectory(
                        ChatRoomFilter.filter(loaded.rooms, filterSpec.kinds, worker.unread), words);
            }
        } else if (scopeKind == ChatQuery.ScopeKind.GROUP) {
            directory = worker.findRoomMembers(roomModel, loaded, words);
        } else {
            directory = Collections.emptyList();
        }

        senderOptions = loaded.index.sendersForRooms(rooms, filterSpec.senders);
        candidates = candidates(loaded, filterSpec, parsed, global, roomId);
        window = parsed.window();
        asked = parsed.hasCriteria ? parsed : null;
        singleAscii = filterSpec.isEmpty() && !parsed.hasOperators
                && words.length() == 1 && words.charAt(0) < 128 && Character.isLetter(words.charAt(0));
        unread = loaded.hasUnread(candidates, window);

        java.util.Set<String> eligible = loaded.index.ids;
        if (!global && loaded.stored != null) {
            eligible = new java.util.HashSet<>(eligible);
            for (ChatSearchIndex.Match match : msgs) eligible.add(match.message.id);
        }
        highlighted = eligible;
    }

    private ChatBrowse browse(ChatCache loaded, List<ChatSearchIndex.Match> found, ChatQuery.FilterSpec spec) {
        // Without words, or asked for one kind of message, a text says nothing about the picture next to it.
        return parsed.positiveTerms.isEmpty() || spec.hasType != null ? new ChatBrowse(found)
                : new ChatBrowse(found, loaded.index, parsed.window());
    }

    static Set<String> candidates(ChatCache cache, ChatQuery.FilterSpec spec, ChatQuery parsed,
                                  boolean global, String id) {
        if (!global) {
            return id == null ? Collections.emptySet() : Collections.singleton(id);
        }
        Set<String> out = new LinkedHashSet<>();
        boolean communities = spec.inRoomId != null || spec.kinds.contains("type.COMMUNITY");
        for (ChatPeople.Member r : cache.rooms) {
            if (!(r.readable || (r.status == ChatRooms.Status.UNKNOWN && !r.denied))) continue;
            if (r.type == ChatRooms.Type.COMMUNITY && !communities) continue;
            if (parsed == null || parsed.reaches(r, cache.currentUserId, cache.names)) out.add(r.id);
        }
        return out;
    }

}
