package app.voidhack.extension.applemusic.smartplaylist;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Field;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Kind;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Limit;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Node;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Op;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Order;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Unit;

/** Incomplete input stays in the editor until it forms a valid, immutable rule. */
final class SmartPlaylistDraft {
    final String id;
    final boolean creating;
    String name = "";
    final Row root;
    final SmartPlaylist.DisplaySort sort;
    final SmartPlaylist.CoverStyle cover;
    final boolean pinned;
    boolean enabled = true, limited, live = true;
    String amount = "25";
    Unit unit = Unit.ITEMS;
    Order order = Order.NEWEST;

    SmartPlaylistDraft(SmartPlaylist source) {
        creating = source == null;
        id = source == null ? UUID.randomUUID().toString() : source.id;
        root = source == null || source.root == null ? new Row(false) : new Row(source.root);
        sort = source == null ? null : source.sort;
        cover = source == null ? null : source.cover;
        pinned = source != null && source.pinned;
        if (source == null) return;
        name = source.name;
        enabled = source.enabled;
        live = source.snapshot == null;
        if (source.limit != null) {
            limited = true;
            amount = Integer.toString(source.limit.amount);
            unit = source.limit.unit;
            order = source.limit.order;
        }
    }

    static final class Row {
        final List<Row> children = new ArrayList<>();
        boolean all;
        Field field;
        Op op;
        String value = "", upper = "";

        Row(boolean all) { this.all = all; }
        Row(Field field) { setField(field); }
        Row(Node node) {
            field = node.field;
            op = node.op;
            value = node.value;
            upper = node.upper;
            all = node.all;
            for (Node child : node.children) children.add(new Row(child));
        }

        void setField(Field next) {
            if (next == field) return;
            field = next;
            value = upper = "";
            op = null;
            setOp(next.kind == Kind.TEXT ? Op.CONTAINS : next.kind == Kind.DATE ? Op.IN_LAST : Op.IS);
        }

        boolean relative() { return op == Op.IN_LAST || op == Op.NOT_IN_LAST; }
        boolean needsValue() { return op != Op.EMPTY && op != Op.NOT_EMPTY && field.kind != Kind.FLAG; }

        boolean hasPlaylist() {
            if (field != null) return field == Field.PLAYLIST;
            for (Row child : children) if (child.hasPlaylist()) return true;
            return false;
        }

        String playlistHint() {
            if (children.size() < 2) return null;
            boolean onlyPlaylists = true;
            for (Row child : children) {
                if (child.field != Field.PLAYLIST) onlyPlaylists = false;
                else if (child.op == Op.IS_NOT) return all ? "exclude_hint" : "any_exclusion_hint";
            }
            return onlyPlaylists ? all ? "intersection_hint" : "union_hint" : null;
        }

        void setOp(Op next) {
            boolean wasRelative = relative();
            op = next;
            if (field.kind == Kind.FLAG) value = "true";
            if (field.kind != Kind.DATE) return;
            if (relative()) {
                if (!wasRelative) {
                    value = "30";
                    upper = "DAYS";
                }
            } else if (wasRelative || value.isEmpty()) {
                value = upper = LocalDate.now().toString();
            } else if (op == Op.BETWEEN && upper.isEmpty()) upper = value;
        }

        Node build(Collection<Long> sources) {
            if (field != null) {
                Node result = new Node(field, op, value, upper);
                if (field == Field.PLAYLIST && sources != null && !sources.contains(Long.parseLong(value))) {
                    throw new IllegalArgumentException("missing");
                }
                return result;
            }
            List<Node> rows = new ArrayList<>(children.size());
            for (Row child : children) rows.add(child.build(sources));
            return new Node(all, rows);
        }
    }

    SmartPlaylist build(Collection<Long> sources) {
        return build(sources, null);
    }

    SmartPlaylist build(Collection<Long> sources, List<String> snapshot) {
        Node group = null;
        try {
            if (enabled || !root.children.isEmpty()) group = root.build(enabled ? sources : null);
        } catch (IllegalArgumentException error) {
            if (enabled) throw error;
        }
        Limit limit = limited ? new Limit(Integer.parseInt(amount), unit, order) : null;
        return new SmartPlaylist(id, name.trim().isEmpty() ? "…" : name.trim(), group, enabled, limit,
                snapshot, sort, cover, pinned);
    }
}
