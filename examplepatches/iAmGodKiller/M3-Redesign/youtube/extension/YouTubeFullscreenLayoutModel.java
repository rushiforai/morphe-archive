package app.morphe.extension.youtube.patches.fullscreen;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Data model & serialization for the "Fullscreen player layout" customizer.
 * Maps every native YouTube and Morphe fullscreen overlay item to one of 7 visual zones
 * with custom horizontal ordering and per-element visibility toggles.
 */
final class YouTubeFullscreenLayoutModel {

    private static final String ZONE_SEP = "|";
    private static final String ZONE_KV_SEP = ":";
    private static final String ITEM_SEP = ",";
    private static final String HIDDEN_PREFIX = "#H:";

    enum Zone {
        TOP_LEFT("TL", "Top Left"),
        TOP_RIGHT("TR", "Top Right"),
        CENTER("C", "Center"),
        ABOVE_LEFT("AL", "Above Bar (L)"),
        ABOVE_RIGHT("AR", "Above Bar (R)"),
        BOTTOM_LEFT("BL", "Bottom Left"),
        BOTTOM_RIGHT("BR", "Bottom Right");

        final String code;
        final String label;

        Zone(String code, String label) {
            this.code = code;
            this.label = label;
        }

        boolean isBarZone() {
            return this != CENTER;
        }

        boolean isRightAligned() {
            return this == TOP_RIGHT || this == ABOVE_RIGHT || this == BOTTOM_RIGHT;
        }

        boolean isCentered() {
            return this == CENTER;
        }

        @Nullable
        static Zone fromCode(String code) {
            for (Zone z : values()) {
                if (z.code.equals(code)) {
                    return z;
                }
            }
            return null;
        }
    }

    enum ElementId {
        COLLAPSE("COLLAPSE", "Collapse", "v", Zone.TOP_LEFT),
        TITLE("TITLE", "Title", "Title", Zone.TOP_LEFT),
        CHANNEL("CHANNEL", "Channel", "Channel", Zone.TOP_LEFT),
        MORPHE_TOP("MORPHE_TOP", "4K / Top Addons", "4K+", Zone.TOP_RIGHT),
        CAST("CAST", "Cast", "Cast", Zone.TOP_RIGHT),
        AUTOPLAY("AUTOPLAY", "Autoplay", "Auto", Zone.TOP_RIGHT),
        CAPTIONS("CAPTIONS", "Captions (CC)", "CC", Zone.TOP_RIGHT),
        SETTINGS("SETTINGS", "Settings", "Gear", Zone.TOP_RIGHT),
        PREV_NEXT("PREV_NEXT", "Prev / Next", "|< >|", Zone.CENTER),
        PLAY_PAUSE("PLAY_PAUSE", "Play / Pause", "Play", Zone.CENTER),
        TIMESTAMP("TIMESTAMP", "Timestamp", "0:56", Zone.ABOVE_LEFT),
        CHAPTER("CHAPTER", "Chapter", "Chap", Zone.ABOVE_LEFT),
        ACTION_BAR("ACTION_BAR", "Action Bar", "Likes", Zone.BOTTOM_LEFT),
        MORE_VIDEOS("MORE_VIDEOS", "More Videos", "More", Zone.BOTTOM_RIGHT),
        MORPHE_BOTTOM("MORPHE_BOTTOM", "Bottom Addons", "Add+", Zone.BOTTOM_RIGHT),
        FULLSCREEN("FULLSCREEN", "Fullscreen", "[ ]", Zone.BOTTOM_RIGHT);

        final String code;
        final String displayName;
        final String chipLabel;
        final Zone defaultZone;

        ElementId(String code, String displayName, String chipLabel, Zone defaultZone) {
            this.code = code;
            this.displayName = displayName;
            this.chipLabel = chipLabel;
            this.defaultZone = defaultZone;
        }

        @Nullable
        static ElementId fromCode(String code) {
            for (ElementId id : values()) {
                if (id.code.equals(code)) {
                    return id;
                }
            }
            return null;
        }
    }

    private final Map<Zone, List<ElementId>> zones = new EnumMap<>(Zone.class);
    private final Set<ElementId> hidden = EnumSet.noneOf(ElementId.class);

    YouTubeFullscreenLayoutModel() {
        for (Zone z : Zone.values()) {
            zones.put(z, new ArrayList<>());
        }
    }

    static YouTubeFullscreenLayoutModel load() {
        YouTubeFullscreenLayoutModel model = parse(YouTubeAddonSettings.FULLSCREEN_LAYOUT_DATA.get());
        if (YouTubeAddonSettings.FULLSCREEN_LAYOUT_HIDE_CHANNEL.get()) {
            model.setHidden(ElementId.CHANNEL, true);
        }
        return model;
    }

    static YouTubeFullscreenLayoutModel createDefault() {
        return parse("");
    }

    /**
     * Preset matching: Play/Pause moved to Bottom-Left where Like sits, Title right beside it,
     * Channel hidden, Action Bar moved cleanly to Top-Left, Top-Right buttons preserved.
     */
    static YouTubeFullscreenLayoutModel createPresetPlayTitleBottom() {
        YouTubeFullscreenLayoutModel m = createDefault();
        m.setHidden(ElementId.CHANNEL, true);
        m.move(ElementId.PLAY_PAUSE, Zone.BOTTOM_LEFT, null);
        m.move(ElementId.TITLE, Zone.BOTTOM_LEFT, null);
        m.move(ElementId.ACTION_BAR, Zone.TOP_LEFT, null);
        return m;
    }

    /**
     * Preset putting Title + Timestamp above seekbar and moving Play/Pause + Action Bar to bottom.
     */
    static YouTubeFullscreenLayoutModel createPresetCinemaBottom() {
        YouTubeFullscreenLayoutModel m = createDefault();
        m.setHidden(ElementId.CHANNEL, true);
        m.move(ElementId.TITLE, Zone.ABOVE_LEFT, ElementId.TIMESTAMP);
        m.move(ElementId.PLAY_PAUSE, Zone.BOTTOM_LEFT, ElementId.ACTION_BAR);
        m.move(ElementId.MORE_VIDEOS, Zone.ABOVE_RIGHT, null);
        return m;
    }

    static YouTubeFullscreenLayoutModel parse(@Nullable String raw) {
        YouTubeFullscreenLayoutModel model = new YouTubeFullscreenLayoutModel();
        Set<ElementId> placed = EnumSet.noneOf(ElementId.class);

        if (raw != null && !raw.isEmpty()) {
            String zonePart = raw;
            int hiddenIdx = raw.indexOf(HIDDEN_PREFIX);
            if (hiddenIdx >= 0) {
                zonePart = raw.substring(0, hiddenIdx);
                String hiddenStr = raw.substring(hiddenIdx + HIDDEN_PREFIX.length());
                for (String token : hiddenStr.split(ITEM_SEP)) {
                    ElementId id = ElementId.fromCode(token.trim());
                    if (id != null) {
                        model.hidden.add(id);
                    }
                }
            }

            for (String segment : zonePart.split("\\" + ZONE_SEP)) {
                int colon = segment.indexOf(ZONE_KV_SEP);
                if (colon <= 0) continue;
                Zone zone = Zone.fromCode(segment.substring(0, colon).trim());
                if (zone == null) continue;
                String itemList = segment.substring(colon + 1);
                if (itemList.isEmpty()) continue;
                List<ElementId> list = model.zones.get(zone);
                for (String token : itemList.split(ITEM_SEP)) {
                    ElementId id = ElementId.fromCode(token.trim());
                    if (id != null && placed.add(id)) {
                        list.add(id);
                    }
                }
            }
        }

        // Fill in any elements missing (e.g. default layout or new elements added in updates).
        for (ElementId id : ElementId.values()) {
            if (!placed.contains(id)) {
                model.zones.get(id.defaultZone).add(id);
            }
        }
        return model;
    }

    String serialize() {
        StringBuilder sb = new StringBuilder();
        Zone[] allZones = Zone.values();
        for (int i = 0; i < allZones.length; i++) {
            Zone z = allZones[i];
            if (i > 0) sb.append(ZONE_SEP);
            sb.append(z.code).append(ZONE_KV_SEP);
            List<ElementId> list = zones.get(z);
            for (int j = 0; j < list.size(); j++) {
                if (j > 0) sb.append(ITEM_SEP);
                sb.append(list.get(j).code);
            }
        }
        sb.append(HIDDEN_PREFIX);
        boolean firstHidden = true;
        for (ElementId id : ElementId.values()) {
            if (hidden.contains(id)) {
                if (!firstHidden) sb.append(ITEM_SEP);
                sb.append(id.code);
                firstHidden = false;
            }
        }
        return sb.toString();
    }

    @NonNull
    List<ElementId> getZoneElements(@NonNull Zone zone) {
        return Collections.unmodifiableList(zones.get(zone));
    }

    @NonNull
    List<ElementId> getVisibleZoneElements(@NonNull Zone zone) {
        List<ElementId> src = zones.get(zone);
        List<ElementId> out = new ArrayList<>(src.size());
        for (int i = 0; i < src.size(); i++) {
            ElementId id = src.get(i);
            if (!hidden.contains(id)) {
                out.add(id);
            }
        }
        return out;
    }

    @NonNull
    Zone getZoneOf(@NonNull ElementId id) {
        for (Zone z : Zone.values()) {
            if (zones.get(z).contains(id)) {
                return z;
            }
        }
        return id.defaultZone;
    }

    boolean isHidden(@NonNull ElementId id) {
        return hidden.contains(id);
    }

    void setHidden(@NonNull ElementId id, boolean hide) {
        if (hide) {
            hidden.add(id);
        } else {
            hidden.remove(id);
        }
    }

    List<ElementId> getHiddenElements() {
        List<ElementId> out = new ArrayList<>();
        for (ElementId id : ElementId.values()) {
            if (hidden.contains(id)) {
                out.add(id);
            }
        }
        return out;
    }

    void move(@NonNull ElementId id, @NonNull Zone targetZone, @Nullable ElementId before) {
        for (Zone z : Zone.values()) {
            zones.get(z).remove(id);
        }
        List<ElementId> target = zones.get(targetZone);
        if (before != null) {
            int idx = target.indexOf(before);
            if (idx >= 0) {
                target.add(idx, id);
                return;
            }
        }
        target.add(id);
    }

    void shiftWithinZone(@NonNull ElementId id, int delta) {
        Zone zone = getZoneOf(id);
        List<ElementId> list = zones.get(zone);
        int idx = list.indexOf(id);
        if (idx < 0) return;
        int nextIdx = Math.max(0, Math.min(list.size() - 1, idx + delta));
        if (nextIdx == idx) return;
        list.remove(idx);
        list.add(nextIdx, id);
    }

    boolean isElementMovedOrReordered(@NonNull ElementId id) {
        Zone z = getZoneOf(id);
        if (z != id.defaultZone) {
            return true;
        }
        // Also check if another non-default item sits in the same zone affecting position.
        List<ElementId> current = zones.get(z);
        List<ElementId> defList = createDefault().zones.get(z);
        if (current.size() != defList.size()) {
            return true;
        }
        for (int i = 0; i < current.size(); i++) {
            if (current.get(i) != defList.get(i)) {
                return true;
            }
        }
        return false;
    }

    int countCustomizedItems() {
        YouTubeFullscreenLayoutModel def = createDefault();
        int count = 0;
        for (ElementId id : ElementId.values()) {
            if (isHidden(id) || getZoneOf(id) != id.defaultZone) {
                count++;
                continue;
            }
            Zone z = getZoneOf(id);
            if (zones.get(z).indexOf(id) != def.zones.get(z).indexOf(id)) {
                count++;
            }
        }
        return count;
    }

    boolean isDefaultLayout() {
        return createDefault().serialize().equals(serialize());
    }
}
