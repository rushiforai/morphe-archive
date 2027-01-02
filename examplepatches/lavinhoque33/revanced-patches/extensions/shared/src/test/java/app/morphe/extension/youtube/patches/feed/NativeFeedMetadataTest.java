/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */
package app.morphe.extension.youtube.patches.feed;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import android.content.pm.PackageInfo;
import android.graphics.Rect;
import android.widget.FrameLayout;

import com.google.protobuf.ByteString;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.innertube.FeedCardLayoutOuterClass.*;
import app.morphe.extension.youtube.patches.queue.ThumbnailQueuePatch;
import app.morphe.extension.youtube.patches.utils.ProtoNode;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34, qualifiers = "en-mdpi")
public class NativeFeedMetadataTest {
    private static final String VIDEO = "NWItxGY5NNk";
    private static final String OTHER = "Vpg9yizPP_g";

    @Before
    public void installTargetVersion() {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.49.128";
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
    }

    @Test
    public void splitRowsKeepAgeAndBindTheOriginalCountWithoutAnyAccessibilityLabels() throws Exception {
        var views = part("171K").setLeadingIcon(icon("play"));
        var age = part("12y ago").build();
        var rows = ContentMetadataViewModel.newBuilder().addMetadataRows(row("Channel 24"))
                .addMetadataRows(MetadataRow.newBuilder().addMetadataParts(views).addMetadataParts(age));
        byte[] input = card(VIDEO, rows, false);
        assertSame(input, NativeFeedMetadata.transform(input, false, false, false));
        assertSame(input, NativeFeedMetadata.transform(input, true, false, false));
        assertEquals("171\u00a0K", ThumbnailQueuePatch.nativeModel(input).viewCount());

        byte[] hidden = NativeFeedMetadata.transform(input, true, true, false);
        var result = details(hidden);
        assertEquals(rows.getMetadataRows(0), result.getMetadataRows(0));
        assertEquals(1, result.getMetadataRows(1).getMetadataPartsCount());
        assertEquals(age, result.getMetadataRows(1).getMetadataParts(0));
        assertEquals("171\u00a0K", ThumbnailQueuePatch.nativeModel(hidden).viewCount());
        assertEquals(result, details(NativeFeedMetadata.transform(input, false, true, false)));
        assertEquals(1, details(NativeFeedMetadata.transform(input, true, true, true)).getMetadataRowsCount());
    }

    @Test
    public void lithoRecommendationUsesTheOriginalCountAfterThePlayPartIsRemoved() throws Exception {
        var rows = ContentMetadataViewModel.newBuilder().addMetadataRows(row("Channel 24"))
                .addMetadataRows(MetadataRow.newBuilder()
                        .addMetadataParts(part("171K").setLeadingIcon(icon("play")))
                        .addMetadataParts(part("12y ago")));
        byte[] input = card(VIDEO, rows, false);
        byte[] edited = NativeFeedMetadata.transform(input, true, true, false);
        FeedElementViewCounts.register(VIDEO, ProtoNode.textNodes(ProtoNode.parse(edited)));

        assertNull(FeedElementViewCounts.get(VIDEO));
        assertEquals("171\u00a0K", FeedViewCountPatch.elementBadgeCount(VIDEO, true));
        assertNull(FeedViewCountPatch.elementBadgeCount(OTHER, true));

        rows.setMetadataRows(1, row("2.4M views"));
        NativeFeedMetadata.transform(card(VIDEO, rows, false), true, true, true);
        assertEquals("2.4\u00a0M", FeedViewCountPatch.elementBadgeCount(VIDEO, true));
    }

    @Test
    public void groupedViewsKeepTheOriginalBadgeWhenTheBylineIsEdited() throws Exception {
        for (String space : new String[] { "\u202f", "\u00a0" }) {
            String content = "Channel · 1" + space + "234 views · 2 days ago";
            var rows = ContentMetadataViewModel.newBuilder().addMetadataRows(row(content));
            for (boolean classic : new boolean[] { false, true }) {
                byte[] input = card(VIDEO, rows, classic);
                for (boolean hide : new boolean[] { false, true }) {
                    byte[] result = NativeFeedMetadata.transform(input, true, hide, false);
                    assertEquals(hide ? "Channel · 2 days ago" : content,
                            details(result).getMetadataRows(0).getMetadataParts(0).getText().getContent());
                    assertEquals("1 234", ThumbnailQueuePatch.nativeModel(result).viewCount());
                }
            }
            rows.addMetadataRows(row("Channel · 1 235 views · Streamed 2 days ago"));
            NativeFeedMetadata.transform(card(VIDEO, rows, false), true, true, false);
            assertNull(FeedViewCountPatch.elementBadgeCount(VIDEO, true));
        }
    }

    @Test
    public void classicPreservesTheLinkAndMovesTheDateStyleWhenDeletingACompactCount() throws Exception {
        String content = "Channel   2.4M   8d ago";
        var link = TextCommandRun.newBuilder().setLength(7).build();
        var text = AttributedText.newBuilder().setContent(content).addCommandRuns(link)
                .addAttachmentRuns(AttachmentRun.newBuilder().setStartIndex(8).setLength(1))
                .addAttachmentRuns(AttachmentRun.newBuilder().setStartIndex(15).setLength(1))
                .addStyleRuns(TextRunRange.newBuilder().setStartIndex(17).setLength(6));
        var rows = ContentMetadataViewModel.newBuilder().addMetadataRows(MetadataRow.newBuilder()
                .addMetadataParts(MetadataPart.newBuilder().setText(text)));
        byte[] input = card(VIDEO, rows, true);
        byte[] hidden = NativeFeedMetadata.transform(input, true, true, false);
        var edited = details(hidden).getMetadataRows(0).getMetadataParts(0).getText();
        assertEquals("Channel   8d ago", edited.getContent());
        assertEquals(link, edited.getCommandRuns(0));
        assertEquals(1, edited.getAttachmentRunsCount());
        assertEquals(8, edited.getAttachmentRuns(0).getStartIndex());
        assertEquals(10, edited.getStyleRuns(0).getStartIndex());
        assertEquals("2.4\u00a0M", ThumbnailQueuePatch.nativeModel(hidden).viewCount());
        assertSame(input, NativeFeedMetadata.transform(input, true, false, false));
    }

    @Test
    public void recycledHostDropsTheOldCountAndNeverUsesALikeOrChannelNumber() throws Exception {
        var rows = ContentMetadataViewModel.newBuilder().addMetadataRows(row("24"))
                .addMetadataRows(row("843K views"));
        byte[] first = NativeFeedMetadata.transform(card(VIDEO, rows, false), true, true, false);
        var firstModel = ThumbnailQueuePatch.nativeModel(first);
        assertEquals("843\u00a0K", firstModel.viewCount());
        var likes = MetadataRow.newBuilder().addMetadataParts(part("843K").setLeadingIcon(icon("thumb_up")))
                .addMetadataParts(part("8d ago"));
        rows.setMetadataRows(1, likes);
        byte[] second = card(OTHER, rows, false);
        assertSame(second, NativeFeedMetadata.transform(second, true, true, false));
        var secondModel = ThumbnailQueuePatch.nativeModel(second);
        assertNull(secondModel.viewCount());

        var host = new FrameLayout(RuntimeEnvironment.getApplication());
        var image = new Rect(10, 10, 410, 235);
        var timer = new Rect(350, 205, 402, 227);
        FeedViewCountPatch.bindBadge(host, firstModel.viewCount(), timer, image);
        var bounds = FeedViewCountPatch.getBadgeBounds(host);
        assertNotNull(bounds);
        assertEquals(timer.bottom, bounds.bottom);
        assertEquals(image.left + 8 + FeedViewCountPatch.EXTRA_LEFT_MARGIN_DP, bounds.left);
        FeedViewCountPatch.bindBadge(host, secondModel.viewCount(), null, image);
        assertNull(FeedViewCountPatch.getBadgeBounds(host));
        byte[] refreshed = NativeFeedMetadata.transform(card(VIDEO, rows, false), true, true, false);
        assertNull(ThumbnailQueuePatch.nativeModel(refreshed).viewCount());
        assertEquals("843\u00a0K", firstModel.viewCount());
    }

    private static ByteString icon(String name) throws Exception {
        return ByteString.copyFrom(ProtoNode.encodeString(1, "yt_outline_experimental_" + name + "_black_24"));
    }

    private static MetadataRow.Builder row(String text) {
        return MetadataRow.newBuilder().addMetadataParts(part(text));
    }

    private static MetadataPart.Builder part(String text) {
        return MetadataPart.newBuilder().setText(AttributedText.newBuilder().setContent(text));
    }

    private static byte[] card(String id, ContentMetadataViewModel.Builder rows, boolean classic) {
        var metadata = LockupMetadata.newBuilder().setLockupMetadataViewModel(LockupMetadataViewModel.newBuilder()
                .setMetadata(ContentMetadata.newBuilder().setContentMetadataViewModel(rows)));
        var model = ElementModel.newBuilder();
        if (classic) {
            var data = VideoWithContextData.newBuilder().setVideoData(VideoData.newBuilder()
                    .setUrl("https://www.youtube.com/watch?v=" + id).setLockupMetadata(metadata));
            model.setVideoWithContextModel(VideoWithContextModel.newBuilder().setData(data));
        } else {
            model.setLockupModel(LockupModel.newBuilder().setViewModel(LockupViewModelHolder.newBuilder()
                    .setLockupViewModel(LockupViewModel.newBuilder().setContentId(id).setContentType(1)
                            .setMetadata(metadata))));
        }
        String uri = classic ? "video_lockup_with_attachment.e-fe|2149128" : "lockup.eml-fe|2149128";
        return Element.newBuilder().setType(ElementType.newBuilder().setComponentType(ComponentType.newBuilder()
                .setTemplateConfig(TemplateConfig.newBuilder().setUriTemplateConfig(
                        UriTemplateConfig.newBuilder().setUri(uri))).setModel(model))).build().toByteArray();
    }

    private static ContentMetadataViewModel details(byte[] bytes) throws Exception {
        var model = Element.parseFrom(bytes).getType().getComponentType().getModel();
        var metadata = model.hasLockupModel()
                ? model.getLockupModel().getViewModel().getLockupViewModel().getMetadata()
                : model.getVideoWithContextModel().getData().getVideoData().getLockupMetadata();
        return metadata.getLockupMetadataViewModel().getMetadata().getContentMetadataViewModel();
    }
}
