/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-11.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.components;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.youtube.patches.utils.ProtoNode;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Closes the gaps that 'Hide Members only videos' and 'Hide watched videos' leave in the grid of the channel
 * Videos tab (issues 159 and 171).
 * <p>
 * Every row of the grid is one element of the server response ({@code rich_grid_row}) with a list of cards, and
 * the app lays out the same rows with 2 columns on windows up to 840 dp and with 3 columns on wider windows, so
 * the server sends the cards of both layouts in each row. The rows come in groups of 3 that hold 6 cards
 * {@code V0..V5}, and the row {@code k} of a group (0, 1 or 2, a number that is in the row) holds the cards
 * <pre>
 *   k = 0: V0 V1 V2        k = 1: V2 V3 V4 V5        k = 2: V4 V5
 * </pre>
 * The 2 column layout shows the first 2 cards of each row, the 3 column layout skips {@code k} cards and shows
 * the next 3 (the row {@code k = 2} is empty there). Hiding a card hides its component only, so the public card
 * keeps its place in the row and the other place stays blank. The rows cannot be changed once they are
 * components, so the cards are regrouped in the response, in two steps:
 * <ol>
 * <li>{@link #recordElement(byte[])} sees the bytes of each row when the response is parsed. The rows of a page
 * are recorded one after the other, and are not decoded yet.</li>
 * <li>{@link #rewrite(byte[])} runs when the first of the recorded rows is decoded into a message. It plans the
 * whole page at once: the cards that stay are dealt out again to groups of 6, in order, and each row of a new
 * group gets the cards that it holds in the layout above and its number. The rows that are left over get no
 * cards.</li>
 * </ol>
 * The rows that lose all their cards stay in the list as rows without cards, and {@link #isEmptiedRow(byte[])}
 * lets the component filter hide them.
 * <p>
 * A card is dropped if it has the 'Members only' badge, or, on the channel page, if it is a video that is watched
 * to the percentage of 'Hide watched videos'. The watch progress is in the thumbnail of the card, which is the
 * data of a classic video. The plan of a row belongs to the settings that were set when the row was recorded, so
 * a row that is loaded again after a setting changed, or after the watched video changed, is planned again.
 * <p>
 * The cards are found by the thumbnail that every card holds, the field numbers of the row are not assumed: the
 * cards are the children of the message that holds at least two children with a thumbnail, and the number of the
 * row is the only number next to that message. Rows that are not built like that are never changed.
 */
public final class ChannelGridReflow {

    /** The thumbnails of the cards of the grid, which the bytes of every card hold. */
    private static final String CARD_THUMBNAIL = "ytimg.com/vi";

    private static final byte[] ROW_MARKER = "rich_grid_row".getBytes(StandardCharsets.US_ASCII);

    /** The identifier of the row, such as {@code rich_grid_row.eml-js-fe|b38f9ab5cd4c19b7}. */
    private static final byte[] ROW_IDENTIFIER = "rich_grid_row.e".getBytes(StandardCharsets.US_ASCII);

    /** Icons of the 'Members only' badge. The text of the badge is localized, so the icon identifies it. */
    private static final byte[][] MEMBERS_ONLY_BADGE_ICONS = {
            "yt_fill_experimental_star_circle".getBytes(StandardCharsets.US_ASCII),
            "yt_fill_memberships_black".getBytes(StandardCharsets.US_ASCII),
    };

    /** The identifier of the row is at the start of its bytes, other elements only mention it much later. */
    private static final int MAX_IDENTIFIER_OFFSET = 128;

    /** The id of the row is a number of 19 digits after its identifier. */
    private static final int ROW_KEY_MIN_DIGITS = 15;
    private static final int ROW_KEY_MAX_DIGITS = 19;
    private static final int ROW_KEY_MAX_DISTANCE = 120;

    private static final int SMALL_COLUMNS = 2;
    private static final int LARGE_COLUMNS = 3;
    private static final int ROWS_PER_GROUP = 3;
    private static final int CARDS_PER_GROUP = SMALL_COLUMNS * ROWS_PER_GROUP;

    /** Rows that were planned, which the plans of the app session keep until the oldest are replaced. */
    private static final int MAX_PLANNED_ROWS = 1024;

    /**
     * The rows of a response are recorded one after the other. Rows that were recorded earlier than this and are
     * not decoded yet are of a response that was never shown, and are never planned together with the next one.
     */
    private static final long MAX_RECORD_GAP_NANOS = 3_000_000_000L;

    private static final int MAX_PENDING_ROWS = 128;

    private static final Object LOCK = new Object();

    /** Rows recorded since the last plan, in the order of the response, by their plan key. */
    private static final Map<String, byte[]> pendingRows = new LinkedHashMap<>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, byte[]> eldest) {
            return size() > MAX_PENDING_ROWS;
        }
    };

    /** The cards that the pending rows drop, as they were set when the first of the pending rows was recorded. */
    @Nullable
    private static Criteria pendingCriteria;

    /**
     * If a pending row has no plan yet, or changed since it was planned. The rows of a page are all planned
     * together, so every row of a response is pending, also those that keep their plan.
     */
    private static boolean pendingNeedsPlan;

    private static long lastRecordNanos;

    private static final Map<String, Plan> plannedRows = new LinkedHashMap<>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Plan> eldest) {
            return size() > MAX_PLANNED_ROWS;
        }
    };

    private ChannelGridReflow() {
    }

    /**
     * Injection point. Called with the bytes of every element when the response is parsed.
     *
     * @return The same bytes.
     */
    public static byte[] recordElement(byte[] element) {
        try {
            if (!isEnabled() || !isRow(element)) {
                return element;
            }

            Criteria criteria = Criteria.current();
            if (!criteria.dropsCards()) {
                return element;
            }

            String rowKey = rowKey(element);
            if (rowKey == null) {
                return element;
            }
            String key = planKey(rowKey);

            synchronized (LOCK) {
                final long now = System.nanoTime();
                // Rows that were recorded for other settings are another page, never planned with this one.
                if (now - lastRecordNanos > MAX_RECORD_GAP_NANOS
                        || (pendingCriteria != null && !pendingCriteria.sameAs(criteria))) {
                    clearPendingRows();
                }
                lastRecordNanos = now;

                if (pendingRows.isEmpty()) {
                    pendingCriteria = criteria;
                }
                pendingRows.put(key, element);

                // A row that is loaded again is planned again if it changed, such as a video that was watched.
                // Its page is planned again with it, as the cards of the rows depend on each other.
                if (!isPlannedFor(key, element)) {
                    pendingNeedsPlan = true;
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "recordElement failure", ex);
        }
        return element;
    }

    /**
     * Injection point. Called with the bytes of every element that is decoded into a message.
     *
     * @return The bytes of the element with the cards that the plan of its page gives to it,
     *         or the same bytes if the element is not a recorded row or keeps its cards.
     */
    public static byte[] rewrite(byte[] element) {
        try {
            if (!isEnabled() || !isRow(element)) {
                return element;
            }

            String rowKey = rowKey(element);
            if (rowKey == null) {
                return element;
            }
            String key = planKey(rowKey);

            synchronized (LOCK) {
                if (pendingRows.containsKey(key)) {
                    planPendingRows();
                }

                Plan plan = plannedRows.get(key);
                if (plan == null || plan.output == null) {
                    return element;
                }

                if (plan.originalLength != element.length || plan.originalHash != Arrays.hashCode(element)) {
                    Logger.printDebug(() -> "Grid row " + key + " differs from the recorded row, not rewritten");
                    return element;
                }
                return plan.output;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "rewrite failure", ex);
            return element;
        }
    }

    /**
     * @return If the bytes are the row of the grid that lost all its cards in {@link #rewrite(byte[])}.
     */
    public static boolean isEmptiedRow(byte[] row) {
        if (!isEnabled()) {
            return false;
        }

        String rowKey = rowKey(row);
        if (rowKey == null) {
            return false;
        }

        synchronized (LOCK) {
            Plan plan = plannedRows.get(planKey(rowKey));
            return plan != null && plan.emptied;
        }
    }

    private static boolean isEnabled() {
        return Settings.HIDE_MEMBERS_ONLY_VIDEOS.get() || WatchedVideoFilter.isHidingWatchedOnChannelPages();
    }

    /**
     * The plans are kept for each state of the settings, so a plan never outlives the settings it was made for.
     */
    private static String planKey(String rowKey) {
        return rowKey + Criteria.settingsSignature();
    }

    private static boolean isPlannedFor(String key, byte[] element) {
        Plan plan = plannedRows.get(key);
        return plan != null && plan.originalLength == element.length
                && plan.originalHash == Arrays.hashCode(element);
    }

    // region Planning

    /** Legacy lists have an explicit page boundary, even if the app never renders the prefetched list. */
    static void finishPrefetch(boolean complete) {
        synchronized (LOCK) {
            if (complete && !pendingRows.isEmpty()) {
                planPendingRows();
            } else {
                clearPendingRows();
            }
        }
    }

    /**
     * Deals out the cards that stay to the pending rows. The pending rows are always all rows of a page: they are
     * planned when the first of them is decoded, and rows that are recorded later are another page.
     * Rows that are all planned already, such as a page that is parsed again, keep their plans.
     */
    private static void planPendingRows() {
        final Criteria criteria = pendingCriteria;
        final boolean needsPlan = pendingNeedsPlan;
        if (!needsPlan || criteria == null) {
            clearPendingRows();
            return;
        }

        Map<String, Plan> changedRows = Map.of();
        try {
            changedRows = planRows(pendingRows, criteria);
        } catch (Exception ex) {
            Logger.printException(() -> "planRows failure", ex);
        }

        // Every row of the page gets a plan that replaces the earlier one, as its cards depend on the rows around
        // it: a row that keeps its bytes does not keep the cards that an earlier plan dealt to it.
        for (Map.Entry<String, byte[]> row : pendingRows.entrySet()) {
            Plan plan = changedRows.get(row.getKey());
            plannedRows.put(row.getKey(), plan != null ? plan : Plan.unchanged(row.getValue()));
        }
        clearPendingRows();
    }

    private static void clearPendingRows() {
        pendingRows.clear();
        pendingCriteria = null;
        pendingNeedsPlan = false;
    }

    /**
     * @return The plans of the rows that change, by their plan key. Empty if the page is not planned, or keeps
     *         all its cards.
     */
    private static Map<String, Plan> planRows(Map<String, byte[]> rows, Criteria criteria) throws IOException {
        List<Row> page = readPage(rows);
        if (page == null) {
            return Map.of();
        }

        List<List<ProtoNode>> groups = groupCards(page);
        if (groups == null) {
            return Map.of();
        }

        List<ProtoNode> visibleCards = new ArrayList<>();
        int hiddenCards = 0;
        for (List<ProtoNode> group : groups) {
            for (ProtoNode card : group) {
                if (isHiddenCard(card, criteria)) {
                    hiddenCards++;
                } else {
                    visibleCards.add(card);
                }
            }
        }
        if (hiddenCards == 0) {
            return Map.of();
        }

        List<NewRow> newRows = dealOut(visibleCards);
        if (newRows.size() > page.size()) {
            Logger.printDebug(() -> "The cards need more rows than the page has, not rewritten");
            return Map.of();
        }

        Map<String, Plan> plans = new LinkedHashMap<>();
        int changedRows = 0;
        int emptiedRows = 0;
        for (int index = 0; index < page.size(); index++) {
            Row row = page.get(index);
            NewRow newRow = index < newRows.size() ? newRows.get(index) : NewRow.EMPTY;

            if (newRow.number == row.number && newRow.cards.equals(row.cells())) {
                continue;
            }

            plans.put(row.key, new Plan(row.original, buildRow(row, newRow), newRow.cards.isEmpty()));
            changedRows++;
            if (newRow.cards.isEmpty()) {
                emptiedRows++;
            }
        }

        final int rowCount = page.size();
        final int hidden = hiddenCards;
        final int changed = changedRows;
        final int emptied = emptiedRows;
        Logger.printDebug(() -> "Planned " + rowCount + " grid rows: " + hidden + " hidden cards, "
                + changed + " changed rows, " + emptied + " emptied rows");
        return plans;
    }

    /**
     * @return The rows of the page with their cards and numbers, or null if one of them is not built like the first
     *         row that holds cards.
     */
    @Nullable
    private static List<Row> readPage(Map<String, byte[]> rows) {
        List<Row> page = new ArrayList<>();
        for (Map.Entry<String, byte[]> entry : rows.entrySet()) {
            List<ProtoNode> root = ProtoNode.parse(entry.getValue());
            if (root == null) {
                return null;
            }
            page.add(new Row(entry.getKey(), entry.getValue(), root));
        }

        Layout reference = null;
        for (Row row : page) {
            reference = findLayout(row.root);
            if (reference != null) {
                break;
            }
        }
        if (reference == null) {
            return null;
        }

        for (Row row : page) {
            Layout layout = findLayoutAtPath(row.root, reference);
            if (layout == null || layout.number == null) {
                Logger.printDebug(() -> "Grid row " + row.key + " is not built like the others, not rewritten");
                return null;
            }

            row.layout = layout;
            row.number = layout.number.getVarint().intValue();
        }
        return page;
    }

    /**
     * @return The cards of each group of the rows: the row {@code k} holds the cards from {@code 2 * k} of its
     *         group, so the cards of the groups are in order and complete. Null if the rows are not in that order.
     */
    @Nullable
    private static List<List<ProtoNode>> groupCards(List<Row> page) {
        List<List<ProtoNode>> groups = new ArrayList<>();
        List<ProtoNode> group = null;
        int previousNumber = -1;

        for (Row row : page) {
            final int number = row.number;
            if (number == 0) {
                group = new ArrayList<>();
                groups.add(group);
            } else if (group == null || number != previousNumber + 1 || number >= ROWS_PER_GROUP) {
                Logger.printDebug(() -> "Grid row " + row.key + " has the number " + number
                        + " out of order, not rewritten");
                return null;
            }
            previousNumber = number;

            List<ProtoNode> cells = row.cells();
            for (int index = 0; index < cells.size(); index++) {
                final int position = SMALL_COLUMNS * number + index;
                if (position > group.size()) {
                    Logger.printDebug(() -> "Grid row " + row.key + " does not follow the cards of the group,"
                            + " not rewritten");
                    return null;
                }
                if (position == group.size()) {
                    group.add(cells.get(index));
                }
            }
        }
        return groups;
    }

    /**
     * Deals out the cards to groups of 6 and gives each row of a group the cards that it holds.
     */
    private static List<NewRow> dealOut(List<ProtoNode> cards) {
        List<NewRow> newRows = new ArrayList<>();

        for (int start = 0; start < cards.size(); start += CARDS_PER_GROUP) {
            final int end = Math.min(start + CARDS_PER_GROUP, cards.size());
            for (int number = 0; number < ROWS_PER_GROUP; number++) {
                final int first = start + SMALL_COLUMNS * number;
                if (first >= end) {
                    break;
                }

                // The last card of the row is the last card that either layout shows in it.
                final int last = Math.min(CARDS_PER_GROUP - 1, Math.max(
                        SMALL_COLUMNS * (number + 1) - 1, LARGE_COLUMNS * (number + 1) - 1));
                newRows.add(new NewRow(number, new ArrayList<>(cards.subList(first, Math.min(end, start + last + 1)))));
            }
        }
        return newRows;
    }

    /**
     * @return The bytes of the row with the cards and the number of the new row. The place of the cards in the
     *         row stays the place of its first card.
     */
    private static byte[] buildRow(Row row, NewRow newRow) throws IOException {
        Layout layout = row.layout;
        byte[] payload = ProtoNode.encode(output -> {
            boolean written = false;
            for (ProtoNode child : layout.message) {
                if (!layout.cells.contains(child)) {
                    child.writeTo(output);
                } else if (!written) {
                    written = true;
                    for (ProtoNode card : newRow.cards) {
                        card.writeTo(output);
                    }
                }
            }
        });

        layout.owner.setPayload(payload);
        layout.number.setVarint(newRow.number);
        return ProtoNode.write(row.root);
    }

    // endregion

    // region Reading rows

    /**
     * The message that holds the cards of a row: the cells are its children with the field number.
     */
    private static final class Layout {
        /** The field that holds the message. */
        final ProtoNode owner;
        final List<ProtoNode> message;
        final int cellField;
        /** The cells, in the order of the message. */
        final List<ProtoNode> cells;
        /** The number of the row in its group, which is the only number next to the message. Null if none. */
        @Nullable
        final ProtoNode number;
        /** Field numbers from the element to the cells, which tell if two rows are built the same way. */
        final int[] path;

        Layout(ProtoNode owner, List<ProtoNode> message, int cellField, List<ProtoNode> cells) {
            this.owner = owner;
            this.message = message;
            this.cellField = cellField;
            this.cells = cells;
            this.number = numberNextTo(owner);
            this.path = pathOf(owner, cellField);
        }

        @Nullable
        private static ProtoNode numberNextTo(ProtoNode owner) {
            ProtoNode parent = owner.getParent();
            if (parent == null || parent.children == null) {
                return null;
            }

            ProtoNode number = null;
            for (ProtoNode sibling : parent.children) {
                if (sibling.getVarint() != null) {
                    if (number != null) {
                        return null;
                    }
                    number = sibling;
                }
            }
            return number;
        }

        private static int[] pathOf(ProtoNode owner, int cellField) {
            List<Integer> fields = new ArrayList<>();
            fields.add(cellField);
            for (ProtoNode node = owner; node != null; node = node.getParent()) {
                fields.add(0, node.getFieldNumber());
            }
            return fields.stream().mapToInt(Integer::intValue).toArray();
        }
    }

    /**
     * @return The first message, from the element down, that has at least two children with the same field number
     *         that are cards, or null if the element has no such message, such as a row with a single card.
     */
    @Nullable
    private static Layout findLayout(List<ProtoNode> message) {
        Map<Integer, Integer> cardsByField = new LinkedHashMap<>();
        for (ProtoNode child : message) {
            if (isCard(child)) {
                cardsByField.merge(child.getFieldNumber(), 1, Integer::sum);
            }
        }

        for (Map.Entry<Integer, Integer> entry : cardsByField.entrySet()) {
            if (entry.getValue() >= 2) {
                return layoutOf(message, entry.getKey());
            }
        }

        for (ProtoNode child : message) {
            if (child.children != null && containsCardThumbnail(child.children)) {
                Layout layout = findLayout(child.children);
                if (layout != null) {
                    return layout;
                }
            }
        }
        return null;
    }

    /**
     * @return The cards that are at the same place as the cards of the reference, or null if there is none.
     */
    @Nullable
    private static Layout findLayoutAtPath(List<ProtoNode> root, Layout reference) {
        List<ProtoNode> message = root;

        for (int index = 0; index < reference.path.length - 1; index++) {
            ProtoNode next = null;
            for (ProtoNode child : message) {
                if (child.getFieldNumber() == reference.path[index]
                        && child.children != null && containsCardThumbnail(child.children)) {
                    next = child;
                    break;
                }
            }
            if (next == null) {
                return null;
            }
            message = next.children;
        }

        Layout layout = layoutOf(message, reference.cellField);
        return layout != null && !layout.cells.isEmpty() ? layout : null;
    }

    @Nullable
    private static Layout layoutOf(List<ProtoNode> message, int cellField) {
        List<ProtoNode> cells = new ArrayList<>();
        for (ProtoNode child : message) {
            if (child.getFieldNumber() == cellField && isCard(child)) {
                cells.add(child);
            }
        }

        ProtoNode owner = message.isEmpty() ? null : message.get(0).getParent();
        return owner == null ? null : new Layout(owner, message, cellField, cells);
    }

    /** @return If the field is a message that holds a video card. */
    private static boolean isCard(ProtoNode node) {
        return node.children != null && containsCardThumbnail(node.children);
    }

    private static boolean containsCardThumbnail(List<ProtoNode> message) {
        for (ProtoNode node : message) {
            if (node.isText()) {
                if (node.getText().contains(CARD_THUMBNAIL)) {
                    return true;
                }
            } else if (node.children != null && containsCardThumbnail(node.children)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isHiddenCard(ProtoNode card, Criteria criteria) {
        byte[] bytes = card.getPayload();
        if (criteria.membersOnly) {
            for (byte[] icon : MEMBERS_ONLY_BADGE_ICONS) {
                if (indexOf(bytes, icon) >= 0) {
                    return true;
                }
            }
        }

        return criteria.watchedPercentage > 0
                && WatchedVideoFilter.isWatchedGridCard(bytes, criteria.watchedPercentage);
    }

    /**
     * @return If the bytes start with the identifier of a row of the grid.
     */
    private static boolean isRow(byte[] bytes) {
        final int last = Math.min(bytes.length - ROW_MARKER.length, MAX_IDENTIFIER_OFFSET);
        for (int index = 0; index <= last; index++) {
            if (matches(bytes, index, ROW_MARKER)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return The id of the row, the number of at least 15 digits that follows the identifier of the row, or null
     *         if there is none. The identifier is also mentioned at the start of the element, far from the id, so
     *         the first mention that is followed by the id counts.
     */
    @Nullable
    static String rowKey(byte[] bytes) {
        for (int index = indexOf(bytes, ROW_IDENTIFIER); index >= 0;
             index = indexOf(bytes, ROW_IDENTIFIER, index + 1)) {
            String key = idAfter(bytes, index + ROW_IDENTIFIER.length);
            if (key != null) {
                return key;
            }
        }
        return null;
    }

    @Nullable
    private static String idAfter(byte[] bytes, int from) {
        final int end = Math.min(bytes.length, from + ROW_KEY_MAX_DISTANCE);
        int digits = 0;
        for (int index = from; index <= end; index++) {
            if (index < end && bytes[index] >= '0' && bytes[index] <= '9') {
                digits++;
                continue;
            }

            if (digits >= ROW_KEY_MIN_DIGITS) {
                // The tag of the next field can be a digit, so only the first digits are the id.
                final int start = index - digits;
                return new String(bytes, start, Math.min(digits, ROW_KEY_MAX_DIGITS), StandardCharsets.US_ASCII);
            }
            digits = 0;
        }
        return null;
    }

    static int indexOf(byte[] bytes, byte[] pattern) {
        return indexOf(bytes, pattern, 0);
    }

    private static int indexOf(byte[] bytes, byte[] pattern, int from) {
        final int last = bytes.length - pattern.length;
        for (int index = from; index <= last; index++) {
            if (matches(bytes, index, pattern)) {
                return index;
            }
        }
        return -1;
    }

    private static boolean matches(byte[] bytes, int index, byte[] pattern) {
        for (int offset = 0; offset < pattern.length; offset++) {
            if (bytes[index + offset] != pattern[offset]) {
                return false;
            }
        }
        return true;
    }

    // endregion

    /** A row recorded from the response, that is planned when its page is decoded. */
    private static final class Row {
        final String key;
        final byte[] original;
        final List<ProtoNode> root;
        Layout layout;
        /** The number of the row in its group. */
        int number;

        Row(String key, byte[] original, List<ProtoNode> root) {
            this.key = key;
            this.original = original;
            this.root = root;
        }

        List<ProtoNode> cells() {
            return layout.cells;
        }
    }

    /** The cards and the number that a row of the page gets. */
    private static final class NewRow {
        static final NewRow EMPTY = new NewRow(0, List.of());

        final int number;
        final List<ProtoNode> cards;

        NewRow(int number, List<ProtoNode> cards) {
            this.number = number;
            this.cards = cards;
        }
    }

    /** The result of the plan for a row. */
    private static final class Plan {
        final int originalLength;
        final int originalHash;
        /** The row with its planned cards, or null if the row keeps its bytes. */
        @Nullable
        final byte[] output;
        final boolean emptied;

        Plan(byte[] original, @Nullable byte[] output, boolean emptied) {
            this.originalLength = original.length;
            this.originalHash = Arrays.hashCode(original);
            this.output = output;
            this.emptied = emptied;
        }

        static Plan unchanged(byte[] original) {
            return new Plan(original, null, false);
        }
    }

    /** Which cards a page drops, from the settings. */
    private static final class Criteria {
        final boolean membersOnly;
        /** Watched percentage from which a card is dropped, or 0 if watched cards stay. */
        final int watchedPercentage;

        private Criteria(boolean membersOnly, int watchedPercentage) {
            this.membersOnly = membersOnly;
            this.watchedPercentage = watchedPercentage;
        }

        /** The watched cards are only dropped while the channel page is shown. */
        static Criteria current() {
            return new Criteria(Settings.HIDE_MEMBERS_ONLY_VIDEOS.get(),
                    WatchedVideoFilter.isHidingWatchedOnChannelPages()
                            && WatchedVideoFilter.getCurrentScreen() == WatchedVideoFilter.Screen.CHANNEL
                            ? Settings.WATCHED_VIDEO_PERCENTAGE.get()
                            : 0);
        }

        boolean dropsCards() {
            return membersOnly || watchedPercentage > 0;
        }

        boolean sameAs(Criteria other) {
            return membersOnly == other.membersOnly && watchedPercentage == other.watchedPercentage;
        }

        /**
         * The settings that decide the plan of a row, without the screen: the plans are looked up while the rows
         * are converted, when another screen can be shown already.
         */
        static String settingsSignature() {
            return '|' + (Settings.HIDE_MEMBERS_ONLY_VIDEOS.get() ? "m" : "-")
                    + (WatchedVideoFilter.isHidingWatchedOnChannelPages()
                    ? "w" + Settings.WATCHED_VIDEO_PERCENTAGE.get()
                    : "-");
        }
    }
}
