package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Every room any source has shown this account, kept before filtering. Type, membership, visibility, access and
 * origin are independent. Missing fields never erase known ones. Only the directory writer may modify it.
 */
final class ChatRooms {
    // Ordinals are stored. Append only.
    enum Type { DIRECT, GROUP, MODMAIL, COMMUNITY, UNKNOWN }
    enum Status {
        UNKNOWN, JOINED, REQUEST, LEFT, BANNED, PREVIEW;

        static Status of(String membership) {
            switch (membership == null ? "" : membership.toUpperCase(java.util.Locale.ROOT)) {
                case "JOIN": return JOINED;
                case "INVITE":
                case "KNOCK": return REQUEST;
                case "LEAVE": return LEFT;
                case "BAN": return BANNED;
                case "PEEK": return PREVIEW;
                default: return UNKNOWN;
            }
        }

        boolean lost() { return this == REQUEST || this == LEFT || this == BANNED; }
    }

    static final int SDK = 1, LISTED = 2, MAPPED = 4, PINNED = 8;
    private static final int ORIGIN = 15, DIRECT = 16, DENIED = 32, CHECKED = 64, ASKED = 128;

    /** One row of the native cache. A missing value stays null or UNKNOWN. */
    static final class Local {
        final String id;
        String name, avatar, kind, partner, community;
        boolean direct;
        boolean portrait;
        Status status = Status.UNKNOWN;
        int visibility;
        long active;

        Local(String id) { this.id = id; }
    }

    static final class Room {
        final String id;
        String kind = "", name = "", avatar = "", partner = "", community = "";
        Status status = Status.UNKNOWN;
        int visibility;
        long active;
        private Status sdk;
        private int flags;
        private boolean pinned;
        private boolean gone;
        private boolean dirty = true;
        private ChatPeople.Member view;
        /** Everyone who is or was in this chat. Null until Reddit has listed them. Never modified, only replaced. */
        private Set<String> people;

        private Room(String id) { this.id = id; }

        boolean has(int flag) { return (flags & flag) != 0; }
        boolean denied() { return has(DENIED); }

        private void flag(int flag, boolean on) {
            int next = on ? flags | flag : flags & ~flag;
            if (next == flags) return;
            flags = next;
            touch();
        }

        private void touch() {
            dirty = true;
            view = null;
        }

        /** Same precedence as the native mapper, except that an unfamiliar type stays unknown. */
        Type type() {
            switch (kind) {
                case "direct":
                case "reddit_titled_direct":
                case "self_chat": return Type.DIRECT;
                case "private_group": return Type.GROUP;
                case "reddit_modmail": return Type.MODMAIL;
                case "community":
                case "reddit_ucc": return Type.COMMUNITY;
                case "": return !community.isEmpty() ? Type.COMMUNITY : has(DIRECT) ? Type.DIRECT : Type.UNKNOWN;
                default: return Type.UNKNOWN;
            }
        }

        /** Both sources must allow content. A stale native row can hide messages, never expose them. */
        boolean readable() {
            return status == Status.JOINED && !denied() && (sdk == null || !sdk.lost());
        }

        /** Only confirmed loss of access may purge saved messages. Absence and missing state may not. */
        boolean lost() { return denied() || status.lost(); }

        boolean unresolved() { return status == Status.UNKNOWN && !denied() && !has(CHECKED); }

        /** A direct chat without a usable name. Its member list is read once, ever. */
        boolean anonymous() { return unnamed() && type() == Type.DIRECT && readable() && !has(ASKED); }

        ChatPeople.Member member() {
            if (view == null) view = new ChatPeople.Member(this);
            return view;
        }

        Set<String> people() { return people; }
        boolean pinned() { return pinned; }
        /** The other person in this direct chat deleted their account. */
        boolean gone() { return gone; }
        boolean unnamed() { return ChatNames.weak(name); }

        private void kind(String value) {
            if (blank(value) || value.equals(kind)) return;
            kind = value;
            touch();
        }

        private void status(Status value) {
            if (value == Status.UNKNOWN || value == status) return;
            status = value;
            touch();
        }

        private void visibility(int value) {
            if (value == 0 || value == visibility) return;
            visibility = value;
            touch();
        }

        private void name(String value, boolean stronger) {
            if (blank(value) || value.equals(name) || (ChatNames.weak(value) && !name.isEmpty())
                    || (!stronger && !ChatNames.weak(name))) return;
            name = value;
            touch();
        }

        private void avatar(String value, boolean stronger) {
            if (blank(value) || value.equals(avatar) || (weakAvatar(value) && !avatar.isEmpty())
                    || (!stronger && !weakAvatar(avatar))) return;
            avatar = value;
            touch();
        }

        private void partner(String value) {
            if (blank(value) || value.equals(partner)) return;
            partner = value;
            touch();
        }

        private void community(String value) {
            if (blank(value) || value.equals(community)) return;
            community = value;
            touch();
        }

        // Activity alone reorders rows. It is not worth a disk write.
        private void active(long value) {
            if (value <= active) return;
            active = value;
            view = null;
        }

        long encode() {
            return flags | (long) visibility << 8 | (long) status.ordinal() << 12
                    | (long) (sdk == null ? 0 : sdk.ordinal() + 1) << 16;
        }

        private void decode(long value) {
            flags = (int) (value & 255);
            visibility = (int) (value >> 8 & 15);
            status = status((int) (value >> 12 & 15));
            int last = (int) (value >> 16 & 15);
            sdk = last == 0 ? null : status(last - 1);
        }

        private static Status status(int ordinal) {
            return ordinal < Status.values().length ? Status.values()[ordinal] : Status.UNKNOWN;
        }
    }

    private final Map<String, Room> rooms = new LinkedHashMap<>();
    private final Set<String> pins = new LinkedHashSet<>();
    private final Set<String> traversal = new HashSet<>();
    private int pages, rows, repeats;

    Room get(String id) { return rooms.get(id); }
    Collection<Room> all() { return rooms.values(); }
    boolean readable(String id) { Room room = rooms.get(id); return room != null && room.readable(); }
    boolean lost(String id) { Room room = rooms.get(id); return room != null && room.lost(); }

    private Room row(String id) { return rooms.computeIfAbsent(id, Room::new); }

    /** Apply before any live source, so every later source can correct it. */
    void restore(String id, long state, String kind, String name, String avatar, String partner,
                 String community, long active) {
        if (blank(id) || rooms.containsKey(id)) return;
        Room room = row(id);
        room.decode(state);
        room.kind = text(kind);
        room.name = text(name);
        room.avatar = text(avatar);
        room.partner = text(partner);
        room.community = text(community);
        room.active = active;
        room.dirty = false;
    }

    /**
     * Apply membership only when the native value changed since it was last seen. An unchanged native row can be
     * older than the server listing. Reddit drops inactive rooms from this cache, so absence means nothing.
     */
    void sdk(List<Local> snapshot) {
        Set<String> present = new HashSet<>();
        for (Local row : snapshot) {
            if (blank(row.id)) continue;
            present.add(row.id);
            Room room = row(row.id);
            room.flag(SDK, true);
            if (row.direct) room.flag(DIRECT, true);
            if (row.status != room.sdk) {
                if (row.status != Status.PREVIEW || room.status == Status.UNKNOWN) room.status(row.status);
                if (row.status == Status.JOINED) room.flag(DENIED, false);
                room.sdk = row.status;
                room.touch();
            }
            room.kind(row.kind);
            room.visibility(row.visibility);
            room.community(row.community);
            room.partner(row.partner);
            room.name(row.name, true);
            room.avatar(row.avatar, row.portrait || room.type() != Type.DIRECT);
            room.active(row.active);
        }
        for (Room room : rooms.values()) {
            if (present.contains(room.id)) continue;
            room.flag(SDK, false);
            if (room.sdk != null) {
                room.sdk = null;
                room.touch();
            }
        }
    }

    /** Synced m.direct account data. It proves a relationship, not membership. */
    void mapped(JSONObject content) {
        Set<String> present = new HashSet<>();
        Iterator<String> users = content.keys();
        while (users.hasNext()) {
            String user = users.next();
            JSONArray ids = content.optJSONArray(user);
            for (int i = 0; ids != null && i < ids.length(); i++) {
                String id = ids.optString(i, "");
                if (id.isEmpty()) continue;
                present.add(id);
                Room room = row(id);
                room.flag(MAPPED, true);
                room.flag(DIRECT, true);
                if (room.partner.isEmpty()) room.partner(user);
            }
        }
        for (Room room : rooms.values()) if (!present.contains(room.id)) room.flag(MAPPED, false);
    }

    void pins(JSONObject content) throws JSONException {
        JSONArray ids = content.getJSONArray("rooms");
        pins.clear();
        for (int i = 0; i < ids.length(); i++) if (!ids.optString(i, "").isEmpty()) pins.add(ids.optString(i));
        for (String id : pins) row(id);
        for (Room room : rooms.values()) {
            boolean pin = pins.contains(room.id);
            room.flag(PINNED, pin);
            if (pin == room.pinned) continue;
            room.pinned = pin;
            room.view = null;
        }
    }

    /** Forget which rooms the previous traversal listed, once the first page of a new one has arrived. */
    void begin() {
        traversal.clear();
        pages = rows = repeats = 0;
        for (Room room : rooms.values()) room.flag(LISTED, false);
    }

    void page() { pages++; }

    /** Returns false for a room already listed by this traversal. Its metadata still counts. */
    boolean listed(ChatRoomState state) {
        rows++;
        boolean first = traversal.add(state.id);
        if (!first) repeats++;
        Room room = row(state.id);
        // A listing is newer evidence than an earlier refusal.
        if (first && state.status == Status.JOINED) room.flag(DENIED, false);
        merge(state);
        room.flag(LISTED, true);
        return first;
    }

    Room merge(ChatRoomState state) {
        Room room = row(state.id);
        room.status(state.status);
        room.kind(state.kind);
        if (room.visibility == 0 || !room.has(SDK)) room.visibility(state.visibility);
        room.community(state.community);
        Type type = room.type();
        if (type == Type.DIRECT || type == Type.UNKNOWN) room.partner(state.partner);
        boolean direct = type == Type.DIRECT;
        String person = state.names.get(room.partner);
        String portrait = state.portraits.get(room.partner);
        room.name(direct && blank(state.name) ? person
                : blank(state.name) ? state.everyone() : state.name, !room.has(SDK));
        room.avatar(direct && portrait != null ? portrait : state.avatar,
                !direct || !room.has(SDK) || ChatCache.isSnoovatarUrl(portrait));
        room.active(state.active);
        return room;
    }

    void deny(String id) { row(id).flag(DENIED, true); }
    void checked(String id) { row(id).flag(CHECKED, true); }
    void asked(String id) { row(id).flag(ASKED, true); }

    /** The answer to one member-list request. Former members count, because their messages stay. */
    void people(String id, Set<String> people) {
        Room room = rooms.get(id);
        if (room == null) return;
        room.people = people;
        room.view = null;
    }

    /** Someone else wrote in this chat. That can name a direct chat, or add a person to a known member list. */
    void counterpart(String id, String user) {
        Room room = rooms.get(id);
        if (room == null) return;
        if (room.partner.isEmpty() && room.type() == Type.DIRECT) room.partner(user);
        if (room.people == null || room.people.contains(user)) return;
        Set<String> people = new HashSet<>(room.people);
        people.add(user);
        people(id, people);
    }

    /** Fill gaps from what is already known about each person. Never request a profile. */
    void people(ChatNames names, Map<String, String> avatars) {
        for (Room room : rooms.values()) {
            boolean gone = room.type() == Type.DIRECT && !room.partner.isEmpty() && names.deleted(room.partner);
            if (gone != room.gone) {
                room.gone = gone;
                room.view = null;
            }
            if (room.partner.isEmpty() || room.type() != Type.DIRECT) continue;
            if (room.unnamed()) room.name(names.get(room.partner), false);
            // Authoritative native user avatar (Snoovatar/NSFW rules) heals stale persisted direct avatars too.
            String authoritative = ChatCache.lookupUserAvatar(avatars, room.partner);
            if (authoritative != null) {
                room.avatar(authoritative, true);
            } else if (weakAvatar(room.avatar)) {
                room.avatar(ChatCache.resolveAvatarUrl(avatars, room.partner, null), false);
            }
        }
    }

    /** Pins in account order, then recent activity. Temporary previews are not conversations. */
    List<ChatPeople.Member> members() {
        List<ChatPeople.Member> result = new ArrayList<>(rooms.size());
        for (String id : pins) {
            Room room = rooms.get(id);
            if (room != null && room.status != Status.PREVIEW) result.add(room.member());
        }
        List<Room> rest = new ArrayList<>(rooms.size());
        for (Room room : rooms.values()) if (!room.pinned && room.status != Status.PREVIEW) rest.add(room);
        rest.sort((a, b) -> Long.compare(b.active, a.active));
        for (Room room : rest) result.add(room.member());
        return result;
    }

    List<Room> changed() {
        List<Room> result = new ArrayList<>();
        for (Room room : rooms.values()) if (room.dirty) result.add(room);
        return result;
    }

    void saved() { for (Room room : rooms.values()) room.dirty = false; }
    void rewrite() { for (Room room : rooms.values()) room.dirty = true; }

    Report report(boolean complete) { return new Report(this, complete); }

    /** Aggregate counts only. Every distinct room lands in exactly one type and status cell. */
    static final class Report {
        final int[][] cells = new int[Type.values().length][Status.values().length];
        final int pages, rows, repeats;
        int total, listed, sdk, both, mappedOnly, pinnedOnly, savedOnly;
        int hidden, visibilityUnknown, unnamed, denied, readable, displayed;
        final boolean complete;

        private Report(ChatRooms directory, boolean complete) {
            this.complete = complete;
            pages = directory.pages;
            rows = directory.rows;
            repeats = directory.repeats;
            for (Room room : directory.rooms.values()) {
                total++;
                cells[room.type().ordinal()][room.status.ordinal()]++;
                boolean local = room.has(SDK), server = room.has(LISTED);
                if (local) sdk++;
                if (server) listed++;
                if (local && server) both++;
                if (!local && !server) {
                    if (room.has(MAPPED)) mappedOnly++;
                    else if (room.has(PINNED)) pinnedOnly++;
                    else savedOnly++;
                }
                if (room.visibility == 2) hidden++;
                if (room.visibility == 0) visibilityUnknown++;
                if (room.unnamed()) unnamed++;
                if (room.denied()) denied++;
                if (room.readable()) readable++;
                if (room.status != Status.PREVIEW) displayed++;
            }
        }

        int type(Type type) {
            int sum = 0;
            for (int n : cells[type.ordinal()]) sum += n;
            return sum;
        }

        int status(Status status) {
            int sum = 0;
            for (int[] row : cells) sum += row[status.ordinal()];
            return sum;
        }

        /** Zero when every distinct room is explained by a source and by a cell. */
        int unexplained() {
            int types = 0;
            for (Type type : Type.values()) types += type(type);
            return Math.abs(total - (sdk + listed - both + mappedOnly + pinnedOnly + savedOnly))
                    + Math.abs(total - types) + Math.abs(total - displayed - status(Status.PREVIEW));
        }

        @Override public String toString() {
            StringBuilder out = new StringBuilder("directory ").append(complete ? "complete" : "partial")
                    .append(" total=").append(total).append(" displayed=").append(displayed)
                    .append(" readable=").append(readable)
                    .append(" | pages=").append(pages).append(" rows=").append(rows).append(" repeats=").append(repeats)
                    .append(" | sdk=").append(sdk).append(" listed=").append(listed).append(" both=").append(both)
                    .append(" mappedOnly=").append(mappedOnly).append(" pinnedOnly=").append(pinnedOnly)
                    .append(" savedOnly=").append(savedOnly)
                    .append(" | hidden=").append(hidden).append(" visibilityUnknown=").append(visibilityUnknown)
                    .append(" unnamed=").append(unnamed).append(" denied=").append(denied)
                    .append(" unexplained=").append(unexplained()).append(" |");
            for (Type type : Type.values()) {
                for (Status status : Status.values()) {
                    int n = cells[type.ordinal()][status.ordinal()];
                    if (n > 0) out.append(' ').append(type).append('/').append(status).append('=').append(n);
                }
            }
            return out.toString();
        }
    }

    private static boolean blank(String value) { return value == null || value.isEmpty(); }
    private static String text(String value) { return value == null ? "" : value; }

    static boolean weakAvatar(String url) { return blank(url) || url.contains("/avatars/defaults/"); }
}
