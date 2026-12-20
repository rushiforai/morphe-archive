/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-19.
 */

package app.morphe.extension.youtube.patches.feed;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.patches.components.ByteArrayFilterGroup;
import app.morphe.extension.shared.utils.ElementTemplates;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.youtube.patches.utils.ProtoNode;
import app.morphe.extension.youtube.settings.Settings;

import java.io.IOException;
import java.util.List;

public final class ChannelHeaderLayoutPatch {
    private static final String PAGE_HEADER = "page_header.e";
    private static final ByteArrayFilterGroup HEADER_MARKER = new ByteArrayFilterGroup(null, PAGE_HEADER);
    private static final int ELEMENT_COMPONENT_TYPE = 168777401;
    private static final int COMPONENT_URI = 172035250;
    private static final int YOUTUBE_MODEL = 413471385;
    private static final int PAGE_HEADER_VIEW_MODEL = 508686415;
    private static final int DYNAMIC_TEXT_VIEW_MODEL = 509603841;
    private static final int CONTENT_METADATA_VIEW_MODEL = 514549827;

    private static final int HEADER_TITLE = 2;
    private static final int HEADER_METADATA = 4;
    private static final int TITLE_TYPOGRAPHY = 3;
    private static final int METADATA_ROW = 1;
    private static final int METADATA_PART = 1;
    private static final int PART_TEXT = 2;
    private static final int PART_ACCESSIBILITY_LABEL = 3;
    private static final int PART_COMMAND = 5;
    private static final int PART_LEADING_ICON = 6;
    private static final int TEXT_CONTENT = 1;
    private static final int TEXT_ATTACHMENT_RUN = 8;
    private static final int ATTACHMENT_START_INDEX = 1;
    /** Placeholder character that marks an inline image in text. */
    private static final char OBJECT_REPLACEMENT = '\uFFFC';
    private static final int TEXT_COMMAND_RUN = 5;

    private ChannelHeaderLayoutPatch() {
    }

    /** Injection point: rewrites the native header before its Elements template is evaluated. */
    public static byte[] onElementLoaded(byte[] bytes) {
        return rewrite(bytes, Settings.CLASSIC_CHANNEL_HEADER.get(), ChannelCountLabels.appPatterns());
    }

    static byte[] rewrite(byte[] bytes, boolean enabled, ChannelCountLabels.Patterns labels) {
        if (!enabled || !HEADER_MARKER.check(bytes).isFiltered()) {
            return bytes;
        }

        List<ProtoNode> root = ProtoNode.parse(bytes);
        if (root == null) {
            return bytes;
        }

        List<ProtoNode> component = ProtoNode.message(root, 1, ELEMENT_COMPONENT_TYPE);
        String uri = text(ProtoNode.message(component, 3, COMPONENT_URI), 1);
        if (uri == null || !ElementTemplates.startsWithTemplate(uri, PAGE_HEADER)) {
            return bytes;
        }

        List<ProtoNode> header = ProtoNode.message(component, 5, YOUTUBE_MODEL, 1, PAGE_HEADER_VIEW_MODEL);
        ProtoNode metadata = ProtoNode.field(ProtoNode.message(header, HEADER_METADATA), CONTENT_METADATA_VIEW_MODEL);
        if (metadata == null || metadata.children == null) {
            return bytes;
        }

        try {
            if (!moveCountsToSecondRow(metadata, labels)) {
                return bytes;
            }

            // The classic channel header supplied no typography token; the title template then uses
            // its original smaller, bold style rather than the explicit large headline role.
            List<ProtoNode> title = ProtoNode.message(header, HEADER_TITLE, DYNAMIC_TEXT_VIEW_MODEL);
            ProtoNode typography = ProtoNode.field(title, TITLE_TYPOGRAPHY);
            if (typography != null) {
                typography.remove();
            }

            return ProtoNode.write(root);
        } catch (IOException ex) {
            Logger.printException(() -> "Could not restore the classic channel header", ex);
            return bytes;
        }
    }

    private static boolean moveCountsToSecondRow(ProtoNode metadata, ChannelCountLabels.Patterns labels)
            throws IOException {
        ProtoNode row = singleField(metadata.children, METADATA_ROW);
        if (row == null || row.children == null) {
            return false;
        }

        ProtoNode handle = null;
        ProtoNode counts = null;
        for (ProtoNode field : row.children) {
            if (field.getFieldNumber() != METADATA_PART) {
                continue;
            }
            if (handle == null) {
                handle = field;
            } else if (counts == null) {
                counts = field;
            } else {
                return false;
            }
        }
        if (handle == null || handle.children == null || counts == null || counts.children == null) {
            return false;
        }

        String handleText = text(ProtoNode.message(handle.children, PART_TEXT), TEXT_CONTENT);
        String countLabel = text(counts.children, PART_ACCESSIBILITY_LABEL);
        List<ProtoNode> countText = ProtoNode.message(counts.children, PART_TEXT);
        if (handleText == null || !handleText.startsWith("@") || countLabel == null || countLabel.isBlank()
                || ProtoNode.field(counts.children, PART_LEADING_ICON) == null
                || ProtoNode.field(counts.children, PART_COMMAND) != null
                || ProtoNode.field(countText, TEXT_COMMAND_RUN) != null) {
            return false;
        }

        // Show YouTube's own compact counts ("7.19K", "539") with the app's localized labels. If the counts
        // cannot be told apart or the app has no label for them, reuse the complete localized count label.
        // Keep the original handle row and its copy-handle command intact. Only the new count row is plain text.
        String compactLine = compactCountLine(countText, labels);
        String displayText = compactLine != null ? compactLine : countLabel;
        byte[] countPart = ProtoNode.encode(out -> {
            out.writeByteArray(PART_TEXT, ProtoNode.encodeString(TEXT_CONTENT, displayText));
            out.writeString(PART_ACCESSIBILITY_LABEL, countLabel);
        });
        byte[] countRow = ProtoNode.encodeMessage(METADATA_PART, countPart);
        counts.remove();
        metadata.setPayload(ProtoNode.encode(out -> {
            for (ProtoNode field : metadata.children) {
                field.writeTo(out);
                if (field == row) {
                    out.writeByteArray(METADATA_ROW, countRow);
                }
            }
        }));
        return true;
    }

    /**
     * The stock count text is the subscriber count and the video count, split by one inline image.
     *
     * @return "7.19K subscribers • 539 videos", or null if the text is not in that form.
     */
    @Nullable
    private static String compactCountLine(List<ProtoNode> countText, ChannelCountLabels.Patterns labels) {
        String text = text(countText, TEXT_CONTENT);
        ProtoNode attachment = singleField(countText, TEXT_ATTACHMENT_RUN);
        if (text == null || attachment == null || attachment.children == null) {
            return null;
        }

        ProtoNode startIndex = ProtoNode.field(attachment.children, ATTACHMENT_START_INDEX);
        Long split = startIndex == null ? null : startIndex.getVarint();
        if (split == null || split <= 0 || split >= text.length()) {
            return null;
        }

        String subscribers = stripCountText(text.substring(0, split.intValue()));
        String videos = stripCountText(text.substring(split.intValue()));
        if (subscribers.isEmpty() || videos.isEmpty()) {
            return null;
        }

        return ChannelCountLabels.join(labels, subscribers, videos);
    }

    private static String stripCountText(String text) {
        return text.replace(String.valueOf(OBJECT_REPLACEMENT), "").trim();
    }

    @Nullable
    private static ProtoNode singleField(List<ProtoNode> fields, int number) {
        ProtoNode single = null;
        for (ProtoNode field : fields) {
            if (field.getFieldNumber() == number) {
                if (single != null) {
                    return null;
                }
                single = field;
            }
        }
        return single;
    }

    @Nullable
    private static String text(List<ProtoNode> fields, int number) {
        ProtoNode field = ProtoNode.field(fields, number);
        return field == null ? null : field.decodeText();
    }
}
