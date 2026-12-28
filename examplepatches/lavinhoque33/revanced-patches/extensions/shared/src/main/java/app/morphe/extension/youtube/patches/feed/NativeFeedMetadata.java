/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */
package app.morphe.extension.youtube.patches.feed;

import androidx.annotation.Nullable;

import com.google.protobuf.InvalidProtocolBufferException;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import app.morphe.extension.shared.utils.ByteTrieSearch;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.AttributedText;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ContentMetadataViewModel;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.ElementModel;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.LockupMetadata;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.MetadataPart;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.MetadataRow;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.TextRunRange;
import app.morphe.extension.youtube.patches.queue.ThumbnailQueuePatch;

/** RenderNext draws the subtitle itself. Read it before the layout patch flattens the metadata rows. */
public final class NativeFeedMetadata {
    // The processor receives a re-encoded element. Its video ID survives layout and queue edits.
    private static final Map<String, String> counts = Utils.createSizeRestrictedMap(1000, true);

    private static final ByteTrieSearch PLAY_ICON = new ByteTrieSearch(ByteTrieSearch.convertStringsToBytes("_play_"));

    private NativeFeedMetadata() {
    }

    @Nullable
    public static String count(String id) {
        synchronized (counts) {
            return counts.get(id);
        }
    }

    public static byte[] onElementLoaded(byte[] bytes) {
        return transform(bytes, FeedViewCountPatch.ENABLED, FeedViewCountPatch.HIDE_SUBTITLE_VIEWS,
                FeedViewCountPatch.HIDE_SUBTITLE_AGE);
    }

    static byte[] transform(byte[] bytes, boolean badge, boolean hideViews, boolean hideAge) {
        if (!badge && !hideViews && !hideAge) return bytes;
        try {
            var element = ThumbnailQueuePatch.videoElement(bytes);
            if (element == null) return bytes;
            var type = element.getType();
            var component = type.getComponentType();
            String id = ThumbnailQueuePatch.videoId(component);
            if (id == null) return bytes;

            var model = component.getModel();
            var metadata = model.hasLockupModel()
                    ? model.getLockupModel().getViewModel().getLockupViewModel().getMetadata()
                    : model.getVideoWithContextModel().getData().getVideoData().getLockupMetadata();
            var view = metadata.getLockupMetadataViewModel();
            var wrapper = view.getMetadata();
            var rows = wrapper.getContentMetadataViewModel();
            var result = edit(rows, hideViews, hideAge);
            if (badge) {
                String count = FeedViewCountPatch.shortenViewCount(result.label);
                synchronized (counts) {
                    if (count == null) counts.remove(id);
                    else counts.put(id, count);
                }
            }
            if (result.rows == rows) return bytes;

            var updated = metadata.toBuilder().setLockupMetadataViewModel(view.toBuilder()
                    .setMetadata(wrapper.toBuilder().setContentMetadataViewModel(result.rows))).build();
            return element.toBuilder().setType(type.toBuilder().setComponentType(component.toBuilder()
                    .setModel(replace(model, updated)))).build().toByteArray();
        } catch (InvalidProtocolBufferException ex) {
            return bytes;
        }
    }

    private static ElementModel.Builder replace(ElementModel model, LockupMetadata metadata) {
        if (model.hasLockupModel()) {
            var lockup = model.getLockupModel();
            var holder = lockup.getViewModel();
            var video = holder.getLockupViewModel();
            return model.toBuilder().setLockupModel(lockup.toBuilder().setViewModel(holder.toBuilder()
                    .setLockupViewModel(video.toBuilder().setMetadata(metadata))));
        }
        var classic = model.getVideoWithContextModel();
        var data = classic.getData();
        return model.toBuilder().setVideoWithContextModel(classic.toBuilder().setData(data.toBuilder()
                .setVideoData(data.getVideoData().toBuilder().setLockupMetadata(metadata))));
    }

    private record Result(ContentMetadataViewModel rows, @Nullable String label) {}

    private static Result edit(ContentMetadataViewModel rows, boolean hideViews, boolean hideAge) {
        ContentMetadataViewModel.Builder updated = null;
        String label = null;
        for (int i = rows.getMetadataRowsCount() - 1; i >= 0; i--) {
            var row = rows.getMetadataRows(i);
            MetadataRow.Builder changed = null;
            boolean followedByAge = false;
            for (int j = row.getMetadataPartsCount() - 1; j >= 0; j--) {
                var part = row.getMetadataParts(j);
                var text = part.getText();
                String content = text.getContent();
                var parts = content.isEmpty() || content.length() > 150 ? null : FeedSubtitle.split(content);
                if (parts == null) {
                    followedByAge = false;
                    continue;
                }
                int last = parts[2] != null ? 2 : parts[1] != null ? 1 : 0;
                boolean age = FeedSubtitle.isAge(parts[last].label(content));
                // Classic embeds the play image as an attachment before the count. The final segment
                // after it is the date even when the app uses an unfamiliar date format or language.
                boolean inlinePlay = last > 0 && hasPlayAttachment(text, parts, last - 1);
                boolean hasDate = age || inlinePlay;
                int index = hasDate ? last - 1 : last;
                String value = index < 0 ? null : parts[index].label(content);
                boolean views = value != null && (inlinePlay || FeedSubtitle.isViewLabel(value)
                        || (!hasDate && hasPlayAttachment(text, parts, last))
                        || (last == 0 && hasPlayIcon(part))
                        || (part.getLeadingIcon().isEmpty() && FeedSubtitle.isBareCount(value)
                        && (age || followedByAge) && (index == 1 || i > 0 || j > 0)));
                followedByAge = age && last == 0;
                if (views) {
                    if (label != null && !label.equals(value)) return new Result(rows, null);
                    label = value;
                }
                boolean removeViews = views && hideViews;
                boolean removeAge = hasDate && hideAge;
                if (!removeViews && !removeAge) continue;

                int first = removeViews ? index : last;
                int start = first == 0 ? 0 : parts[first - 1].end();
                int end = content.length();
                if (hasDate && !removeAge) end = first == 0 ? parts[last].start() : parts[index].end();
                if (start == 0 && end == content.length()) {
                    if (changed == null) changed = row.toBuilder();
                    changed.removeMetadataParts(j);
                } else {
                    var range = FeedSubtitle.preserveDirection(content, start, end);
                    if (range == null) continue;
                    var trimmed = delete(text, range.start(), range.end());
                    if (trimmed == null) continue;
                    if (changed == null) changed = row.toBuilder();
                    changed.setMetadataParts(j, part.toBuilder().setText(trimmed));
                }
            }
            if (changed == null) continue;
            if (updated == null) updated = rows.toBuilder();
            if (changed.getMetadataPartsCount() == 0 && changed.build().getSerializedSize() == 0) {
                updated.removeMetadataRows(i);
            } else {
                updated.setMetadataRows(i, changed);
            }
        }
        return new Result(updated == null ? rows : updated.build(), label);
    }

    private static boolean hasPlayAttachment(AttributedText text, FeedSubtitle.Part[] parts, int index) {
        int start = index == 0 ? 0 : parts[index - 1].end();
        int end = parts[index].start();
        for (var run : text.getAttachmentRunsList()) {
            if (run.getStartIndex() >= start && run.getStartIndex() < end
                    && PLAY_ICON.matches(run.toByteArray())) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasPlayIcon(MetadataPart part) {
        if (part.getLeadingIcon().isEmpty()) return false;
        var name = RawProto.field(part.getLeadingIcon(), 1);
        return name != null && name.toStringUtf8().contains("_play_");
    }

    /** Delete one interval, keeping the original offsets of the channel and shifting the surviving date. */
    @Nullable
    private static AttributedText.Builder delete(AttributedText text, int start, int end) {
        if (text.getContextualRunsCount() != 0) return null;
        String content = text.getContent();
        var result = text.toBuilder().setContent(content.substring(0, start) + content.substring(end))
                .clearAttachmentRuns().clearCommandRuns().clearStyleRuns().clearParagraphRuns().clearLocaleRuns();
        for (var run : text.getCommandRunsList()) {
            int offset = run.getStartIndex();
            if (offset >= end) result.addCommandRuns(run.toBuilder().setStartIndex(offset - (end - start)));
            else if (offset + run.getLength() <= start) result.addCommandRuns(run);
            else return null;
        }
        for (var run : text.getAttachmentRunsList()) {
            int offset = run.getStartIndex();
            if (offset >= end) result.addAttachmentRuns(run.toBuilder().setStartIndex(offset - (end - start)));
            else if (offset < start) result.addAttachmentRuns(run);
        }
        trim(text.getStyleRunsList(), start, end, result::addStyleRuns);
        trim(text.getParagraphRunsList(), start, end, result::addParagraphRuns);
        trim(text.getLocaleRunsList(), start, end, result::addLocaleRuns);
        return result;
    }

    private static void trim(List<TextRunRange> runs, int start, int end, Consumer<TextRunRange> add) {
        for (var run : runs) {
            int offset = run.getStartIndex();
            int limit = offset + run.getLength();
            int moved = offset - Math.max(0, Math.min(offset, end) - start);
            int length = limit - Math.max(0, Math.min(limit, end) - start) - moved;
            if (length > 0) add.accept(run.toBuilder().setStartIndex(moved).setLength(length).build());
        }
    }
}
