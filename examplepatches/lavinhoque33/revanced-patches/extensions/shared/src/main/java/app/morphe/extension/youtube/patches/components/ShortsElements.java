/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/7249
 * Copyright (C) 2026 lavin33
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.components;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.utils.ProtoNode;

/** Matches only Shorts models, not every video whose length happens to be under three minutes. */
public final class ShortsElements {
    public static final String ITEM_PREFIX = "shorts-shelf-item-";
    private static final Pattern ITEM_KEY = Pattern.compile("(?:subscriptions-)?" + ITEM_PREFIX + "([a-zA-Z0-9_-]{11})");
    private static final int[] IDENTIFIER = {2, 183314536, 1};
    private static final Pattern THUMBNAIL = Pattern.compile("/vi(?:_[a-zA-Z0-9_]+)?/([A-Za-z0-9_-]{11})/");
    private static final int[] CELL = {519005951, 17};
    private static final int[] SHELF_ITEM = {315733268, 30};
    private static final int[] ITEM_IMAGE = {24, 1036, 1, 1, 1};
    private static final int[] PIVOT = {343516017, 9};
    private static final int SHORTS_LOCKUP = 518308277;
    private static final int LOCKUP = 8179;
    private static final int[] TITLE = {22, 1, 1};
    private static final int[] LOCKUP_TITLE = {8178, 1, 1};
    private static final int[] LIVE_STYLE = {1128, 3};
    private static final Pattern INVISIBLE = Pattern.compile("\\p{Cf}+");
    private static final String AMBIGUOUS = "";

    private final Map<String, String> titles = Utils.createSizeRestrictedMap(2000, true);
    private final Map<String, String> labeledTitles = Utils.createSizeRestrictedMap(1000, true);
    private final Map<String, String> durations = Utils.createSizeRestrictedMap(1000, true);

    @Nullable
    public synchronized String duration(String id) {
        return durations.get(id);
    }

    @Nullable
    public synchronized String match(CharSequence text) {
        String id = titles.get(normalize(text));
        return AMBIGUOUS.equals(id) ? null : id;
    }

    public synchronized boolean ambiguousTitle(CharSequence text) {
        return AMBIGUOUS.equals(titles.get(normalize(text)));
    }

    /** Only an independently matched accessibility label can resolve a duplicate or shortened title. */
    public synchronized boolean matchesLabeledTitle(String id, CharSequence text) {
        String title = labeledTitles.get(id);
        if (title == null) return false;
        String key = normalize(text);
        if (title.equals(key)) return true;
        String prefix = ellipsisPrefix(key);
        if (prefix == null || title.length() <= prefix.length() || !title.startsWith(prefix)) return false;
        // A displayed prefix is not an identity. Reject even a labeled tile if a different registered
        // title can produce the same truncation. Do not extend the global title/label lookup to prefixes.
        if (titles.containsKey(key)) return false;
        for (var entry : titles.entrySet()) {
            String candidate = entry.getKey();
            if (candidate.length() > prefix.length() && candidate.startsWith(prefix)
                    && !id.equals(entry.getValue())) return false;
        }
        return true;
    }

    private static String normalize(CharSequence text) {
        return INVISIBLE.matcher(text).replaceAll("").trim();
    }

    /** A processor owns this exact set of titles, even if other elements have identical text. */
    public record Item(String id, String title, String label, boolean keyedCell) {
        public boolean matches(String key) {
            return !key.isEmpty() && (key.equals(title) || key.equals(label));
        }
    }

    @Nullable
    public static String match(List<Item> items, CharSequence text, int column, int columns, boolean label) {
        String key = normalize(text);
        Item expected = items.size() == columns && column >= 0 && column < columns ? items.get(column) : null;
        if (expected != null && expected.matches(key)) return expected.id;
        String id = null;
        for (Item item : items) {
            if (!item.matches(key)) continue;
            if (expected != null || (id != null && !id.equals(item.id))) return null;
            id = item.id;
        }
        if (id != null || label) return id;
        id = ellipsized(items, key);
        return expected == null || expected.id.equals(id) ? id : null;
    }

    /** Paint can indicate a possible match, but only the mounted row can decide its column. */
    public static boolean mayMatchTitle(List<Item> items, String text) {
        String key = normalize(text);
        for (Item item : items) if (item.matches(key)) return true;
        return ellipsized(items, key) != null;
    }

    @Nullable
    private static String ellipsisPrefix(String key) {
        int suffix = key.endsWith("…") ? 1 : key.endsWith("...") ? 3 : 0;
        if (suffix == 0) return null;
        String prefix = key.substring(0, key.length() - suffix).trim();
        return prefix.length() < 6 ? null : prefix;
    }

    @Nullable
    private static String ellipsized(List<Item> items, String key) {
        // RenderNext can pass the displayed, ellipsized title. Never prefix-match an ordinary short
        // string or an accessibility label, or resolve a shared prefix just by the position of a tile.
        String prefix = ellipsisPrefix(key);
        if (prefix == null) return null;
        String id = null;
        for (Item item : items) {
            if (item.title.length() <= prefix.length() || !item.title.startsWith(prefix)) continue;
            if (id != null && !id.equals(item.id)) return null;
            id = item.id;
        }
        return id;
    }

    private void remember(String key, String id) {
        if (key.isEmpty()) return;
        String previous = titles.get(key);
        titles.put(key, previous == null || previous.equals(id) ? id : AMBIGUOUS);
    }

    private static boolean isCell(ProtoNode node) {
        return node.pathEndsWith(CELL) || node.pathEndsWith(SHELF_ITEM) || node.pathEndsWith(PIVOT);
    }

    private static boolean isItemKey(ProtoNode node) {
        return node.getFieldNumber() == 1 && node.getParent() != null
                && (isCell(node.getParent()) || node.pathEndsWith(IDENTIFIER));
    }

    /** A single shelf can contain multiple Shorts. Keep each URL and duration within its own model. */
    public List<Item> register(List<ProtoNode> root, List<ProtoNode> texts) {
        // Search puts the key in the individual cell, watch in each repeated shelf item. An Element
        // identifier can also be a sibling of the model. Never use keys embedded in commands or titles.
        Map<ProtoNode, String> keys = null;
        for (ProtoNode node : texts) {
            String text = node.getText();
            if (!text.contains(ITEM_PREFIX) || !isItemKey(node)) continue;
            Matcher key = ITEM_KEY.matcher(text);
            if (!key.matches()) continue;
            ProtoNode element = node.getParent();
            if (node.pathEndsWith(IDENTIFIER)) element = element.getParent().getParent();
            if (keys == null) keys = new IdentityHashMap<>();
            keys.merge(element, key.group(1), (a, b) -> a.equals(b) ? a : AMBIGUOUS);
        }
        List<Item> found = null;
        List<ProtoNode> previous = null;
        for (ProtoNode node : texts) {
            String text = node.getText();
            if (!text.contains("/vi") && (keys == null || !isItemKey(node))) continue;
            ProtoNode owner = node.getParent();
            if (keys != null) {
                while (owner != null && !keys.containsKey(owner)) owner = owner.getParent();
            }
            String key = keys == null ? null : keys.get(owner);
            if (AMBIGUOUS.equals(key)) continue;
            if (key == null) {
                owner = modelOf(node);
                if (owner == null) continue;
            }
            List<ProtoNode> group = owner == null ? root : owner.children;
            if (group == previous) continue;
            previous = group;
            boolean cell = owner != null && isCell(owner);
            Item item = registerModel(group, key, cell, key != null && owner != null && owner.pathEndsWith(CELL));
            if (item == null) continue;
            if (found == null) found = new ArrayList<>(1);
            found.add(item);
        }
        return found == null ? List.of() : found;
    }

    @Nullable
    private static ProtoNode modelOf(ProtoNode node) {
        for (ProtoNode parent = node.getParent(); parent != null; parent = parent.getParent()) {
            int field = parent.getFieldNumber();
            if (field == SHORTS_LOCKUP || isCell(parent)) return parent;
            if (field == LOCKUP) {
                ProtoNode type = ProtoNode.field(parent.children, 5);
                if (type == null) return null;
                if (Long.valueOf(3).equals(type.getVarint())) return parent;
                if (Long.valueOf(1).equals(type.getVarint())) {
                    for (ProtoNode image = node.getParent(); image != parent; image = image.getParent()) {
                        if (image.pathEndsWith(8179, 2, 1036, 1)) {
                            return ShortsShelfFilter.isShortsThumbnail(image.getPayload()) ? parent : null;
                        }
                    }
                }
                return null;
            }
        }
        return null;
    }

    @Nullable
    private Item registerModel(List<ProtoNode> group, @Nullable String id, boolean cell, boolean keyedCell) {
        if (isLive(group)) return null;
        List<ProtoNode> texts = ProtoNode.textNodes(group);
        String title = null;
        String label = null;
        // The cell also contains thumbnails and keys in menu commands. Only the cell's own image may
        // corroborate its key. Older typed cells without field 24 still require a single unambiguous ID.
        boolean ownImage = cell && ProtoNode.field(group, 24) != null;
        for (ProtoNode node : texts) {
            String text = node.getText();
            if (node.pathEndsWith(TITLE) || node.pathEndsWith(LOCKUP_TITLE)) {
                if (title != null && !title.equals(text)) return null;
                title = text;
            } else if (node.getFieldNumber() == 4 && node.getParent() != null
                    && (isCell(node.getParent()) || node.getParent().getFieldNumber() == SHORTS_LOCKUP)) {
                label = text;
            }
            if (text.startsWith("yt_") && text.contains("_live_")) return null;
            if (text.contains("/vi") && (!ownImage || (node.pathEndsWith(ITEM_IMAGE)
                    && group.contains(node.getParent().getParent().getParent().getParent())))) {
                Matcher matcher = THUMBNAIL.matcher(text);
                while (matcher.find()) {
                    String found = matcher.group(1);
                    if (id != null && !id.equals(found)) return null;
                    id = found;
                }
            }
        }
        // Even a title-less native model owns its thumbnail while it is mounted.
        if (id == null) return null;
        title = title == null ? "" : normalize(title);
        label = label == null ? "" : normalize(label);
        String duration = findDuration(texts);
        synchronized (this) {
            if (duration != null) durations.put(id, duration);
            remember(title, id);
            remember(label, id);
            if (!label.isEmpty() && !title.isEmpty()) labeledTitles.put(id, title);
        }
        return new Item(id, title, label, keyedCell && ownImage);
    }

    private static boolean isLive(List<ProtoNode> nodes) {
        for (ProtoNode node : nodes) {
            if (node.pathEndsWith(LIVE_STYLE) && Long.valueOf(2).equals(node.getVarint())) return true;
            if (node.children != null && isLive(node.children)) return true;
        }
        return false;
    }

    @Nullable
    static String findDuration(List<ProtoNode> texts) {
        String duration = null;
        for (ProtoNode node : texts) {
            String text = node.getText().trim();
            if (text.length() < 4 || text.length() > 5) continue;
            if (text.charAt(text.length() - 3) == '.' && node.pathEndsWith(1128, 2)) {
                text = text.replace('.', ':');
            }
            if (!FeedTitleModels.isShortDuration(text)) continue;
            if (node.pathEndsWith(TITLE) || node.pathEndsWith(LOCKUP_TITLE)) continue;
            if (duration != null && !duration.equals(text)) return null;
            duration = text;
        }
        return duration;
    }
}
