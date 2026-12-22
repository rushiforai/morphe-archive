package app.tweakbox.extension.reddit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.ToIntFunction;

/**
 * Reddit Search's two-column media layout, grouped by day like Messages. Pictures keep their own proportions: nothing
 * is stretched or cropped to level the columns. Ultra-wide images span full width; very tall ones show their top.
 */
final class ChatMediaRows {
    static final int GUTTER_DP = 12;
    static final int ROW_GAP_DP = 16;
    static final int SIDE_DP = 16;
    static final int MIN_WIDE_DP = 72;
    static final int MOST = 2;
    /** Most pictures in one recycled block. Blocks end where both columns are nearly level. */
    static final int BATCH = 12;
    private static final int MIN_BATCH = 6;
    /** Images at least this wide relative to height span both columns instead of being squashed into half width. */
    static final float WIDE_RATIO = 2.2f;
    /** Taller pictures than this (height / width) keep their top and lose the rest, like a long screenshot. */
    static final float TALL_RATIO = 2.4f;
    private static final float FIT_INSIDE_RATIO = 1.35f;
    private static final float RATIO_DRIFT = 1.15f;

    /** What each picture shows besides itself. Stored. Append only. */
    static final int LABEL_NONE = 0, LABEL_MESSAGE = 1, LABEL_SENDER = 2, LABEL_BOTH = 3;
    /** Which identity sits above each media preview when shown. Stored. Append only. */
    static final int IDENTITY_CHAT = 0, IDENTITY_SENDER = 1;

    /** Where the name and message go. Stored. Append only. */
    static final int PLACE_BELOW = 0, PLACE_SPLIT = 1, PLACE_ABOVE = 2;

    static boolean nameAbove(int place) { return place != PLACE_BELOW; }
    static boolean messageAbove(int place) { return place == PLACE_ABOVE; }

    static boolean sender(int labels) { return labels == LABEL_SENDER || labels == LABEL_BOTH; }
    static boolean message(int labels) { return labels == LABEL_MESSAGE || labels == LABEL_BOTH; }
    static boolean chatIdentity(int identity) { return identity != IDENTITY_SENDER; }

    /** Pure resolution of a media card's display name, avatar URL and group-avatar flag without extra network work. */
    static final class Identity {
        final String name;
        final String avatar;
        final boolean group;
        final boolean gone;
        /** Who sent it, when the name is the chat's and does not say so. Empty when it does. */
        String sender = "";
        boolean senderGone;
        /** Sent by the signed-in account, where the name is the chat's. */
        boolean sent;

        Identity(String name, String avatar, boolean group, boolean gone) {
            this.name = name == null ? "" : name;
            this.avatar = avatar == null ? "" : avatar;
            this.group = group;
            this.gone = gone;
        }
    }

    static Identity resolveIdentity(ChatSearchIndex.Message message, ChatPeople.Member room, String currentUserId,
                                    int identityMode, String senderName, String senderAvatarUrl) {
        if (!chatIdentity(identityMode)) {
            return new Identity(senderName, senderAvatarUrl, false, message.gone);
        }
        Identity chat = chatIdentity(message, room, message.isSelf(currentUserId), senderName, senderAvatarUrl);
        chat.sent = message.isSelf(currentUserId);
        // The name of a 1:1 chat is already the other person's.
        if (!chat.sent && (chat.group || room == null && !chat.name.equals(senderName)) && senderName != null) {
            chat.sender = senderName;
            chat.senderGone = message.gone;
        }
        return chat;
    }

    private static Identity chatIdentity(ChatSearchIndex.Message message, ChatPeople.Member room, boolean isSelf,
                                         String senderName, String senderAvatarUrl) {
        if (room != null) {
            if (room.group) {
                String name = !room.name.isEmpty() ? room.name
                        : (!message.roomName.isEmpty() ? message.roomName : senderName);
                return new Identity(name, room.avatar, true, false);
            }
            String name = room.placeholder && !isSelf && !ChatNames.weak(message.sender)
                    ? message.sender : room.name;
            String avatar = room.avatar != null && !room.avatar.isEmpty()
                    ? room.avatar : (!isSelf ? senderAvatarUrl : "");
            return new Identity(name, avatar, false, room.gone);
        }
        String fallbackName = !message.roomName.isEmpty() ? message.roomName : senderName;
        String fallbackAvatar = !isSelf ? senderAvatarUrl : "";
        return new Identity(fallbackName, fallbackAvatar, false, !isSelf && message.gone);
    }

    static boolean isWide(int w, int h) {
        return w > 0 && h > 0 && (float) w / h >= WIDE_RATIO;
    }

    /** True when the picture is taller than its box can show, so it is aligned to the top instead of the centre. */
    static boolean isTall(int w, int h) {
        return w > 0 && h > 0 && (float) h / w > TALL_RATIO;
    }

    /** True when decoded bitmap dimensions disagree with metadata (missing, EXIF-rotated, or bad server size). */
    static boolean preferDecoded(int metaW, int metaH, int drawW, int drawH) {
        if (drawW <= 0 || drawH <= 0) return false;
        if (metaW <= 0 || metaH <= 0) return true;
        float metaRatio = (float) metaW / metaH;
        float drawRatio = (float) drawW / drawH;
        float drift = metaRatio > drawRatio ? metaRatio / drawRatio : drawRatio / metaRatio;
        return drift > RATIO_DRIFT;
    }

    static int previewDp(int quality, boolean wide) {
        if (quality == 1) return wide ? 240 : 144;
        if (quality == 2) return wide ? 480 : 320;
        return wide ? 360 : 220;
    }

    /** File names are searchable metadata, not a message from the sender. */
    static String message(String body) {
        if (body == null || body.isEmpty()) return "";
        StringBuilder text = new StringBuilder();
        for (String line : body.split("\n")) {
            String part = caption(line, "");
            if (part.isEmpty() || FILE.matcher(part).matches()) continue;
            if (text.length() > 0) text.append(' ');
            text.append(part);
            if (text.length() >= 256) break;
        }
        return text.toString();
    }

    private static final java.util.regex.Pattern FILE =
            java.util.regex.Pattern.compile("(?i).+\\.(?:png|jpe?g|gif|webp|avif|heic|mp4|mov|webm|bmp)");

    static int height(int width, int w, int h) {
        if (w <= 0 || h <= 0) return width;
        return Math.max(1, Math.round(width * Math.max(1f / WIDE_RATIO, Math.min(TALL_RATIO, (float) h / w))));
    }

    /** Full-width height for very wide, short images: follows natural ratio down to a tappable minimum height. */
    static int wideHeight(int fullWidth, int minPx, int w, int h) {
        if (fullWidth <= 0) return Math.max(1, minPx);
        int floor = Math.max(minPx, Math.round(fullWidth * 0.22f));
        int ceil = Math.max(floor, Math.round(fullWidth * 0.50f));
        if (w <= 0 || h <= 0) return floor;
        int natural = Math.round(fullWidth * ((float) h / w));
        return Math.max(floor, Math.min(ceil, natural));
    }

    /**
     * Use {@code FIT_CENTER} instead of {@code CENTER_CROP} when the image is much wider than its clamped box
     * (for example an 8:1 screenshot strip), so neither horizontal edge gets sliced off.
     */
    static boolean fitInside(int tileW, int tileH, int imgW, int imgH) {
        if (tileW <= 0 || tileH <= 0 || imgW <= 0 || imgH <= 0) return false;
        return ((float) imgW / imgH) > ((float) tileW / tileH) * FIT_INSIDE_RATIO;
    }

    /** Keep the file name when Reddit supplies only a display caption for an already indexed event. */
    static String withFilename(String body, String filename) {
        if (filename == null || filename.isEmpty() || filename.contains("://") || body.contains(filename)) return body;
        return body.isEmpty() ? filename : body + "\n" + filename;
    }

    static String overlay(String live, String stored) {
        if (live.isEmpty()) return stored;
        if (caption(live, "").isEmpty() && !caption(stored, "").isEmpty()) return stored;
        String file = caption(stored, "");
        int dot = file.lastIndexOf('.');
        return dot > 0 && dot < file.length() - 1 && file.length() - dot <= 6
                ? withFilename(live, file) : live;
    }

    static String caption(String body, String fallback) {
        for (int end = body.length(); end > 0;) {
            final int start = body.lastIndexOf('\n', end - 1);
            final String line = body.substring(start + 1, end).trim();
            end = start;
            if (line.isEmpty() || line.contains("://") || line.startsWith("data:")) continue;
            final String label = line.toLowerCase(java.util.Locale.ROOT);
            switch (label) {
                case "image": case "images": case "picture": case "photo": case "photos":
                case "gif": case "gifs": case "sticker": case "stickers": case "media":
                case "m.image": case "m.sticker": case "[image]": case "[gif]": case "null":
                    continue;
                default: return line;
            }
        }
        return fallback;
    }

    private ChatMediaRows() {}

    static final class Row<T> {
        final List<T> cells;
        final boolean wide;

        Row(List<T> items, boolean wide) {
            cells = new ArrayList<>(items);
            this.wide = wide;
        }
    }

    static List<Row<ChatSearchIndex.Match>> masonry(List<ChatSearchIndex.Match> items) {
        return masonry(items, match -> 0);
    }

    /**
     * Splits one day's pictures into recycled blocks. Ultra-wide images get a row of their own. Other blocks end
     * where the two columns are closest to level, estimated with each picture's labels ({@code labelDp}).
     */
    static List<Row<ChatSearchIndex.Match>> masonry(List<ChatSearchIndex.Match> items,
                                                    ToIntFunction<ChatSearchIndex.Match> labelDp) {
        List<Row<ChatSearchIndex.Match>> rows = new ArrayList<>();
        int size = items.size();
        for (int at = 0; at < size;) {
            ChatSearchIndex.Message head = items.get(at).message;
            if (isWide(head.mediaWidth, head.mediaHeight)) {
                rows.add(new Row<>(Collections.singletonList(items.get(at)), true));
                at++;
                continue;
            }
            int runEnd = at;
            while (runEnd < size) {
                ChatSearchIndex.Message m = items.get(runEnd).message;
                if (isWide(m.mediaWidth, m.mediaHeight)) break;
                runEnd++;
            }
            while (at < runEnd) {
                int count = Math.min(BATCH, runEnd - at);
                if (at + count < runEnd) {
                    int left = 0, right = 0, best = Integer.MAX_VALUE;
                    for (int n = 1; n <= BATCH; n++) {
                        ChatSearchIndex.Match match = items.get(at + n - 1);
                        int tile = height(160, match.message.mediaWidth, match.message.mediaHeight)
                                + labelDp.applyAsInt(match) + ROW_GAP_DP;
                        if (left <= right) left += tile;
                        else right += tile;
                        int gap = Math.abs(left - right);
                        // Never leave a lone picture for the next block.
                        if (n >= MIN_BATCH && gap <= best && at + n != runEnd - 1) {
                            best = gap;
                            count = n;
                        }
                    }
                }
                rows.add(new Row<>(items.subList(at, at + count), false));
                at += count;
            }
        }
        return rows;
    }

    /** Places each picture in the shorter column. Heights stay as measured. Returns the block height. */
    static int arrange(int[] heights, int[] tops, boolean[] first, int count, int gap) {
        int left = 0, right = 0;
        for (int i = 0; i < count; i++) {
            first[i] = left <= right;
            if (first[i]) {
                tops[i] = left;
                left += heights[i] + gap;
            } else {
                tops[i] = right;
                right += heights[i] + gap;
            }
        }
        return Math.max(left, right);
    }

    static int size(int width, int gap) { return Math.max(1, (width - gap) / MOST); }
}
