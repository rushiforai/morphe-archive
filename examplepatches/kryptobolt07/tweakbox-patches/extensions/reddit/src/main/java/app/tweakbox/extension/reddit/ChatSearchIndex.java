package app.tweakbox.extension.reddit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Unified in-memory search index shared by both Chats home and single-conversation search. */
final class ChatSearchIndex {
    enum Category { MESSAGES, MEDIA, PINS, LINKS }

    static final Comparator<Message> ORDER = (a, b) -> {
        int cmp = Long.compare(b.timestamp, a.timestamp);
        if (cmp != 0) return cmp;
        String roomA = a.roomId == null ? "" : a.roomId;
        String roomB = b.roomId == null ? "" : b.roomId;
        cmp = roomA.compareTo(roomB);
        if (cmp != 0) return cmp;
        return a.id.compareTo(b.id);
    };

    final Set<String> ids = new HashSet<>();
    final List<SenderOption> senders = new ArrayList<>();
    final List<Message> messages;
    final Map<String, List<Message>> byRoom = new HashMap<>();
    private final Map<String, List<SenderOption>> sendersByRoom = new HashMap<>();
    private final Map<String, Message> besideMedia = new HashMap<>();
    private final Map<String, List<Message>> mediaBeside = new HashMap<>();
    private String lastPlainQuery;
    private List<Match> lastPlainMatches;

    /** Projected from Reddit's in-room presentation Message model by the patch bridge. */
    static final class VisibleEvent {
        final String id;
        final String senderId;
        final String sender;
        final long timestamp;
        final String body;
        final String avatar;
        final String media;
        final boolean redacted;

        VisibleEvent(String id, String senderId, String sender, Long timestamp,
                     String body, String avatar, String media, boolean redacted) {
            this.id = id;
            this.senderId = senderId;
            this.sender = sender;
            this.timestamp = timestamp == null ? 0L : timestamp;
            this.body = body == null ? "" : body;
            this.avatar = avatar;
            this.media = media == null ? "" : media;
            this.redacted = redacted;
        }
    }

    /** Position of a message in Reddit's cache, and the edit that its text comes from. */
    static final class Cached {
        /** First message of the thread. Null in the main stream. */
        final String stream;
        final long position;
        final String edit;
        final long edited;

        Cached(String stream, long position, String edit, long edited) {
            this.stream = stream;
            this.position = position;
            this.edit = edit;
            this.edited = edited;
        }

        /** Grows when the message is edited or gets its first reply. Zero for a message that never changed. */
        long version(Message row) { return edited * 2 + (row.threadRoot ? 1 : 0); }
    }

    /** Sender identity option for the From filter picker, keyed by stable Matrix userId. */
    static final class SenderOption {
        final String id;
        final String displayName;
        final String username;
        final String avatar;
        final boolean self;
        final boolean duplicateName;
        final String searchable;

        SenderOption(String id, String displayName, String avatar, boolean self, boolean duplicateName) {
            this.id = id;
            int colon = id != null ? id.indexOf(':') : -1;
            String local = (id != null && colon > 1) ? id.substring(1, colon) : (id == null ? "" : id);
            String baseName = displayName == null || displayName.isEmpty() ? local : displayName;
            this.displayName = baseName;
            this.username = baseName.startsWith("u/") ? baseName.substring(2) : baseName;
            this.avatar = avatar;
            this.self = self;
            this.duplicateName = duplicateName;
            this.searchable = fold(baseName + "\nu/" + username + "\n" + local + (self ? "\nyou" : ""));
        }

        String shortId() {
            if (id == null || id.isEmpty()) return "";
            int colon = id.indexOf(':');
            return colon > 1 ? id.substring(1, colon) : id;
        }
    }

    ChatSearchIndex(List<Message> unsorted, String currentUserId) {
        List<Message> sorted = new ArrayList<>(unsorted);
        sorted.sort(ORDER);
        this.messages = sorted;
        for (Message m : sorted) {
            ids.add(m.id);
            byRoom.computeIfAbsent(m.roomId, ignored -> new ArrayList<>()).add(m);
        }
        for (List<Message> rows : byRoom.values()) {
            Map<String, Message> pairs = ChatMediaText.pair(rows);
            if (pairs.isEmpty()) continue;
            besideMedia.putAll(pairs);
            for (Message row : rows) {
                Message text = pairs.get(row.id);
                if (text != null) mediaBeside.computeIfAbsent(text.id, ignored -> new ArrayList<>()).add(row);
            }
        }
        buildSenders(sorted, currentUserId);
    }

    /** The words to show with a picture, or an empty string. */
    String mediaText(Message picture) {
        return ChatMediaText.of(picture, besideMedia.get(picture.id));
    }

    /** Pictures that this message is shown with. */
    List<Message> mediaWith(Message text) {
        return mediaBeside.getOrDefault(text.id, Collections.emptyList());
    }

    private void buildSenders(List<Message> sorted, String currentUserId) {
        Map<String, Message> globalMap = new LinkedHashMap<>();
        Map<String, Map<String, Message>> roomMaps = new HashMap<>();
        for (Message m : sorted) {
            String key = m.senderKey();
            if (key.isEmpty()) continue;
            globalMap.putIfAbsent(key, m);
            if (m.roomId != null) {
                Map<String, Message> perRoom = roomMaps.computeIfAbsent(m.roomId, k -> new LinkedHashMap<>());
                perRoom.putIfAbsent(key, m);
            }
        }
        senders.addAll(toSenderOptions(globalMap, currentUserId));
        for (Map.Entry<String, Map<String, Message>> entry : roomMaps.entrySet()) {
            sendersByRoom.put(entry.getKey(), toSenderOptions(entry.getValue(), currentUserId));
        }
    }

    private static List<SenderOption> toSenderOptions(Map<String, Message> map, String currentUserId) {
        Map<String, Integer> nameCounts = new HashMap<>();
        for (Message m : map.values()) {
            String folded = m.author;
            if (!folded.isEmpty()) {
                nameCounts.put(folded, nameCounts.getOrDefault(folded, 0) + 1);
            }
        }
        List<SenderOption> list = new ArrayList<>(map.size());
        for (Map.Entry<String, Message> entry : map.entrySet()) {
            Message m = entry.getValue();
            String key = entry.getKey();
            boolean self = currentUserId != null && !currentUserId.isEmpty() && currentUserId.equals(m.senderId);
            boolean dup = !m.author.isEmpty() && nameCounts.getOrDefault(m.author, 0) > 1;
            list.add(new SenderOption(key, m.sender, m.avatar, self, dup));
        }
        list.sort((a, b) -> {
            if (a.self != b.self) return a.self ? -1 : 1;
            return a.displayName.compareToIgnoreCase(b.displayName);
        });
        return list;
    }

    /** Messages sent before {@code time}. */
    int countBefore(long time) {
        int count = 0;
        while (count < messages.size() && messages.get(messages.size() - 1 - count).timestamp < time) count++;
        return count;
    }

    int totalMessages() {
        return messages.size();
    }

    List<SenderOption> sendersForRooms(ChatSelections rooms, ChatSelections selected) {
        if (rooms == ChatSelections.EMPTY) return senders;
        Set<String> ids = new HashSet<>();
        for (String room : rooms.ids()) {
            List<SenderOption> members = sendersByRoom.get(room);
            if (members != null) for (SenderOption sender : members) ids.add(sender.id);
        }
        List<SenderOption> scoped = new ArrayList<>();
        for (SenderOption sender : senders) if (ids.contains(sender.id) || selected.contains(sender.id)) scoped.add(sender);
        return scoped;
    }

    // One-to-one case mapping keeps excerpt and span offsets in the original UTF-16 text.
    static String fold(String value) {
        if (value == null || value.isEmpty()) return "";
        char[] lower = null;
        for (int i = 0; i < value.length();) {
            int cp = value.codePointAt(i);
            int mapped = Character.toLowerCase(Character.toUpperCase(cp));
            if (mapped != cp && Character.charCount(cp) == Character.charCount(mapped)) {
                if (lower == null) lower = value.toCharArray();
                Character.toChars(mapped, lower, i);
            }
            i += Character.charCount(cp);
        }
        return lower == null ? value : new String(lower);
    }

    List<Match> search(ChatQuery query) throws InterruptedException {
        return search(query, Category.MESSAGES);
    }

    synchronized List<Match> search(ChatQuery query, Category category) throws InterruptedException {
        if (category == Category.MESSAGES && query.plain) {
            String foldedQuery = query.highlight;
            if (foldedQuery.equals(lastPlainQuery) && lastPlainMatches != null) return lastPlainMatches;
            List<Match> results = new ArrayList<>();
            if (lastPlainQuery != null && foldedQuery.startsWith(lastPlainQuery) && lastPlainMatches != null) {
                for (Match candidate : lastPlainMatches) {
                    checkCancelled();
                    int pos = candidate.message.find(foldedQuery);
                    if (pos >= 0) {
                        results.add(new Match(candidate.message, pos, query.positiveTerms));
                    }
                }
            } else {
                for (Message candidate : messages) {
                    checkCancelled();
                    int pos = candidate.find(foldedQuery);
                    if (pos >= 0) {
                        results.add(new Match(candidate, pos, query.positiveTerms));
                    }
                }
            }
            lastPlainQuery = foldedQuery;
            lastPlainMatches = results;
            return results;
        }

        List<Match> matches = new ArrayList<>();
        int checked = 0;
        for (Message candidate : messages) {
            if ((++checked & 127) == 0) checkCancelled();
            if (!matchesCategory(candidate, category)) continue;
            if (!query.hasCriteria) {
                matches.add(new Match(candidate, 0, Collections.emptyList()));
                continue;
            }
            ChatQuery.Evaluation eval = query.evaluate(candidate);
            if (eval != null) {
                matches.add(new Match(candidate, eval.position, eval.matchedTerms));
            }
        }
        return matches;
    }

    private static boolean matchesCategory(Message message, Category category) {
        switch (category) {
            case MEDIA:
                return message.isMedia();
            case PINS:
                return message.pinned;
            case LINKS:
                return message.hasLink();
            case MESSAGES:
            default:
                return true;
        }
    }

    private static void checkCancelled() throws InterruptedException {
        if (Thread.currentThread().isInterrupted()) throw new InterruptedException();
    }

    // Replaced at patch time with getters from Reddit's visible presentation Message model.
    static VisibleEvent readMessage(Object item, String roomId) {
        throw new IllegalStateException();
    }

    static final class Message {
        final String id;
        final String senderId;
        final String sender;
        final String avatar;
        final long timestamp;
        final String body;
        final String foldedBody;
        final String roomId;
        final String roomName;
        final String room;
        final String author;
        final String media;
        final String mediaUrl;
        final int mediaWidth;
        final int mediaHeight;
        final List<ChatQuery.LinkHit> links;
        final boolean pinned;
        boolean threadRoot;
        /** First message of the thread this is a reply in. Null in the main stream or when unknown. */
        String thread;
        /** The sender deleted their account. */
        boolean gone;
        /** Where Reddit's cache has this message. Null for messages from anywhere else. */
        Cached cached;

        Message(String id, String senderId, String sender, long timestamp, String body,
                String avatar, String roomId, String roomName, String media,
                String mediaUrl, boolean pinned) {
            this(id, senderId, sender, timestamp, body, avatar, roomId, roomName,
                    media, mediaUrl, 0, 0, pinned);
        }

        Message(String id, String senderId, String sender, long timestamp, String body,
                String avatar, String roomId, String roomName, String media,
                String mediaUrl, int mediaWidth, int mediaHeight, boolean pinned) {
            this.id = id;
            this.senderId = senderId == null ? "" : senderId;
            this.sender = sender == null ? "" : sender;
            this.avatar = avatar;
            this.timestamp = timestamp;
            this.body = body == null ? "" : body;
            this.foldedBody = fold(this.body);
            this.roomId = roomId;
            this.roomName = roomName == null ? "" : roomName;
            this.room = fold(this.roomName);
            this.media = media == null ? "" : media;
            this.mediaUrl = mediaUrl == null ? "" : mediaUrl;
            this.mediaWidth = Math.max(0, mediaWidth);
            this.mediaHeight = Math.max(0, mediaHeight);
            this.pinned = pinned;
            String user = fold(this.sender);
            this.author = user.startsWith("u/") ? user.substring(2) : user;
            this.links = ChatQuery.extractLinks(this.body);
        }

        /** Same message under newer names. Body, folding and links are shared, not computed again. */
        private Message(Message row, String sender, String roomName, boolean gone) {
            this.gone = gone;
            id = row.id;
            senderId = row.senderId;
            this.sender = sender;
            avatar = row.avatar;
            timestamp = row.timestamp;
            body = row.body;
            foldedBody = row.foldedBody;
            roomId = row.roomId;
            this.roomName = roomName;
            room = roomName.equals(row.roomName) ? row.room : fold(roomName);
            String user = sender.equals(row.sender) ? null : fold(sender);
            author = user == null ? row.author : user.startsWith("u/") ? user.substring(2) : user;
            media = row.media;
            mediaUrl = row.mediaUrl;
            mediaWidth = row.mediaWidth;
            mediaHeight = row.mediaHeight;
            links = row.links;
            pinned = row.pinned;
            threadRoot = row.threadRoot;
            thread = row.thread;
        }

        /** Same message with what its chat knows about it now. */
        private Message(Message row, String avatar, boolean pinned, boolean threadRoot) {
            id = row.id;
            senderId = row.senderId;
            sender = row.sender;
            this.avatar = avatar;
            timestamp = row.timestamp;
            body = row.body;
            foldedBody = row.foldedBody;
            roomId = row.roomId;
            roomName = row.roomName;
            room = row.room;
            author = row.author;
            media = row.media;
            mediaUrl = row.mediaUrl;
            mediaWidth = row.mediaWidth;
            mediaHeight = row.mediaHeight;
            links = row.links;
            this.pinned = pinned;
            this.threadRoot = threadRoot;
            thread = row.thread;
            gone = row.gone;
        }

        Message placed(String avatar, boolean pinned, boolean threadRoot) {
            return new Message(this, avatar, pinned, threadRoot);
        }

        /** Names arrive after messages do, so they are applied when results are published. */
        Message labelled(ChatNames names, String title) {
            String person = names.label(senderId, sender);
            String name = title == null ? roomName : title;
            boolean deleted = names.deleted(senderId);
            return person.equals(sender) && name.equals(roomName) && deleted == gone ? this
                    : new Message(this, person, name, deleted);
        }

        boolean isSelf(String currentUserId) {
            return currentUserId != null && !currentUserId.isEmpty() && currentUserId.equals(senderId);
        }

        String senderKey() {
            if (!senderId.isEmpty()) return senderId;
            return author;
        }

        /** Metadata matches have no corresponding span in the displayed caption. */
        int find(String text) {
            int offset = foldedBody.indexOf(text);
            if (offset >= 0 || !isMedia()) return offset;
            if (media.contains(text)) return 0;
            return mediaWidth > 0 && mediaHeight > 0 && (mediaWidth + "x" + mediaHeight).contains(text) ? 0 : -1;
        }

        boolean isMedia() {
            return "image".equals(media) || "gif".equals(media) || "sticker".equals(media);
        }

        boolean isGif() {
            return "gif".equals(media);
        }

        boolean hasLink() {
            return !links.isEmpty();
        }
    }

    static final class Match {
        final Message message;
        final int position;
        final List<String> matchedTerms;

        Match(Message message, int position, List<String> matchedTerms) {
            this.message = message;
            this.position = position;
            this.matchedTerms = matchedTerms == null ? Collections.emptyList() : matchedTerms;
        }

        String excerpt() {
            String body = message.body;
            if (body.isEmpty()) return "";
            int start = excerptStart();
            int end = Math.min(body.length(), start + 180);
            if (end < body.length() && Character.isLowSurrogate(body.charAt(end))) end++;
            return (start == 0 ? "" : "\u2026") + body.substring(start, end)
                    + (end == body.length() ? "" : "\u2026");
        }

        private int excerptStart() {
            int start = Math.max(0, position - 36);
            if (start > 0 && start < message.body.length()
                    && Character.isLowSurrogate(message.body.charAt(start))) {
                start--;
            }
            return start;
        }
    }
}
