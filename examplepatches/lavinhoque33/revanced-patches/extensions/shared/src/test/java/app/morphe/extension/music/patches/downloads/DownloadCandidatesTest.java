/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-11-28.
 * Written by lavinhoque33, 2026-11-11.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.*;

import org.junit.Test;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.ByteRange;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.Format;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.PlayerResponse;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.StreamingData;

public class DownloadCandidatesTest {
    private static final BooleanSupplier RUNNING = () -> false;

    private static Format format(int itag) {
        return Format.newBuilder().setItag(itag).setUrl("https://source/" + itag).build();
    }

    private static final class Sources implements Iterator<List<Format>> {
        private final List<List<Format>> replies;
        private int fetched;

        @SafeVarargs
        Sources(List<Format>... replies) {
            this.replies = List.of(replies);
        }

        @Override public boolean hasNext() {
            return fetched < replies.size();
        }

        @Override public List<Format> next() {
            return replies.get(fetched++);
        }
    }

    @Test public void everyPresetStopsAtItsOptimumWithoutRequestingAnotherClient() {
        int[] optimal = {141, 251, 140, 139};
        for (DownloadQuality quality : DownloadQuality.values()) {
            Format chosen = format(optimal[quality.ordinal()]);
            Sources sources = new Sources(List.of(chosen), List.of(format(249)));
            DownloadCandidates<Format> candidates = new DownloadCandidates<>(
                    sources, Function.identity(), quality, RUNNING);
            assertSame(chosen, candidates.next());
            assertEquals(1, sources.fetched);
        }
    }

    @Test public void highestSearchesPastTheFirstPublicStreamAndPremiumOpusForTheBestOfferedClass() {
        Format premium = format(141);
        Sources sources = new Sources(List.of(format(251)), List.of(format(774)), List.of(premium), List.of());
        DownloadCandidates<Format> candidates = new DownloadCandidates<>(
                sources, Function.identity(), DownloadQuality.HIGHEST, RUNNING);
        assertSame(premium, candidates.next());
        assertEquals(3, sources.fetched);
    }

    @Test public void highestPublicFallbackIsReturnedOnlyAfterTheRemainingClientsWereChecked() {
        Format publicAudio = format(251);
        Sources sources = new Sources(List.of(publicAudio), List.of(format(140)), List.of());
        DownloadCandidates<Format> candidates = new DownloadCandidates<>(
                sources, Function.identity(), DownloadQuality.HIGHEST, RUNNING);
        assertSame(publicAudio, candidates.next());
        assertEquals(3, sources.fetched);
    }

    @Test public void rejectedUrlRetainsTheSameReplyAndRanksOtherClientsBeforeTakingALowerFallback() {
        Format high = format(251);
        Format normal = format(140);
        Format low = format(139);
        Sources sources = new Sources(List.of(high, low), List.of(normal));
        DownloadCandidates<Format> candidates = new DownloadCandidates<>(
                sources, Function.identity(), DownloadQuality.HIGH, RUNNING);
        assertSame(high, candidates.next());
        assertEquals(1, sources.fetched);
        // The caller rejected high's URL: the next choice still considers both the next client and this reply.
        assertSame(normal, candidates.next());
        assertEquals(2, sources.fetched);
        assertSame(low, candidates.next());
        assertNull(candidates.next());
    }

    @Test public void oneReplyCanSupplyItsOwnFallbackWithoutRepeatingARequest() {
        Format high = format(251);
        Format normal = format(140);
        Sources sources = new Sources(List.of(high, normal));
        DownloadCandidates<Format> candidates = new DownloadCandidates<>(
                sources, Function.identity(), DownloadQuality.HIGH, RUNNING);
        assertSame(high, candidates.next());
        assertSame(normal, candidates.next());
        assertNull(candidates.next());
        assertEquals(1, sources.fetched);
    }

    @Test public void equalQualityKeepsClientArrivalOrderRatherThanItsReportedVbrBitrate() {
        Format first = format(251).toBuilder().setBitrate(101000).build();
        Format later = format(251).toBuilder().setBitrate(170000).build();
        Sources sources = new Sources(List.of(first), List.of(later));
        DownloadCandidates<Format> candidates = new DownloadCandidates<>(
                sources, Function.identity(), DownloadQuality.HIGHEST, RUNNING);
        assertSame(first, candidates.next());
        assertSame(later, candidates.next());
        assertEquals(2, sources.fetched);
    }

    @Test public void aSearchThatWasStoppedBeforeItStartedRequestsNoClient() {
        Sources sources = new Sources(List.of(format(251)), List.of(format(140)));
        DownloadCandidates<Format> candidates = new DownloadCandidates<>(
                sources, Function.identity(), DownloadQuality.HIGH, () -> true);
        assertNull(candidates.next());
        assertEquals(0, sources.fetched);
    }

    @Test public void aStopBetweenTwoClientsEndsTheSearchWithoutAskingTheNextOne() {
        Sources[] holder = new Sources[1];
        holder[0] = new Sources(List.of(format(251)), List.of(format(774)), List.of(format(141)));
        // The run is removed while the first client's request is in flight.
        BooleanSupplier stoppedAfterFirstFetch = () -> holder[0].fetched >= 1;
        DownloadCandidates<Format> candidates = new DownloadCandidates<>(
                holder[0], Function.identity(), DownloadQuality.HIGHEST, stoppedAfterFirstFetch);
        assertNull(candidates.next());
        assertEquals(1, holder[0].fetched);
    }

    @Test public void aStoppedSearchStaysStoppedEvenWhenAFormatIsAlreadyRetained() {
        Format high = format(251);
        Format low = format(139);
        Sources sources = new Sources(List.of(high, low));
        boolean[] stop = {false};
        DownloadCandidates<Format> candidates = new DownloadCandidates<>(
                sources, Function.identity(), DownloadQuality.HIGH, () -> stop[0]);
        assertSame(high, candidates.next());
        stop[0] = true;
        assertNull(candidates.next());
        assertEquals(1, sources.fetched);
    }

    private static final String AVC = "video/mp4; codecs=\"avc1.640028\"";
    private static final String VP9 = "video/webm; codecs=\"vp9\"";
    private static final String AAC = "audio/mp4; codecs=\"mp4a.40.2\"";
    private static final String OPUS = "audio/webm; codecs=\"opus\"";
    private static final VideoDecoders HARDWARE = (codec, width, height, fps) -> VideoDecoders.Support.HARDWARE;
    private static final long MIB = 1L << 20;
    private static final long PLENTY = 1L << 50;

    /** A downloadable adaptive format of one client: its url names the client, so two clients never share one. */
    private static Format stream(String client, int itag, String mime, long length) {
        return Format.newBuilder().setItag(itag).setMimeType(mime).setUrl("https://" + client + "/" + itag)
                .setContentLength(length).setLastModified(1_766_960_771_651_324L)
                .setInitRange(ByteRange.newBuilder().setStart(0).setEnd(9))
                .setIndexRange(ByteRange.newBuilder().setStart(10).setEnd(19)).build();
    }

    /** The pairs one client's reply offers within the cap. */
    private static List<VideoCopyLogic.Candidate> reply(String client, DownloadQuality quality,
                                                        VideoDownloadQuality cap, Format... formats) {
        StreamingData.Builder streaming = StreamingData.newBuilder();
        for (Format format : formats) streaming.addAdaptiveFormats(format);
        return VideoCopyLogic.candidates(PlayerResponse.newBuilder().setStreamingData(streaming).build(), quality,
                cap, HARDWARE, client);
    }

    private static final class Replies implements Iterator<List<VideoCopyLogic.Candidate>> {
        private final List<List<VideoCopyLogic.Candidate>> replies;
        private int fetched;

        @SafeVarargs
        Replies(List<VideoCopyLogic.Candidate>... replies) {
            this.replies = List.of(replies);
        }

        @Override public boolean hasNext() {
            return fetched < replies.size();
        }

        @Override public List<VideoCopyLogic.Candidate> next() {
            return replies.get(fetched++);
        }
    }

    private static DownloadCandidates<VideoCopyLogic.Candidate> search(Replies replies, VideoDownloadQuality cap,
                                                                      Set<String> refused) {
        return VideoCopyLogic.search(replies, DownloadQuality.NORMAL, cap, () -> PLENTY, refused, RUNNING);
    }

    @Test public void aLaterClientsHigherPictureBeatsTheFirstClientsLowerOneWithTheTopAudio() {
        VideoDownloadQuality cap = VideoDownloadQuality.FULL_HD;
        Replies replies = new Replies(
                reply("A", DownloadQuality.NORMAL, cap, stream("A", 134, AVC, 10 * MIB), stream("A", 140, AAC, MIB)),
                reply("B", DownloadQuality.NORMAL, cap, stream("B", 137, AVC, 40 * MIB), stream("B", 140, AAC, MIB)),
                reply("C", DownloadQuality.NORMAL, cap, stream("C", 137, AVC, 40 * MIB), stream("C", 140, AAC, MIB)));

        VideoCopyLogic.Candidate taken = search(replies, cap, new HashSet<>()).next();

        assertEquals("B", taken.source());
        assertEquals(1080, taken.video().rung());
        assertEquals(2, replies.fetched);
    }

    @Test public void theSearchStopsAtOnceWhenAPairHasTheCapsRungAndTheTopAudio() {
        VideoDownloadQuality cap = VideoDownloadQuality.HIGH;
        Replies replies = new Replies(
                reply("A", DownloadQuality.NORMAL, cap, stream("A", 136, AVC, 20 * MIB), stream("A", 140, AAC, MIB)),
                reply("B", DownloadQuality.NORMAL, cap, stream("B", 247, VP9, 9 * MIB), stream("B", 140, AAC, MIB)));

        VideoCopyLogic.Candidate taken = search(replies, cap, new HashSet<>()).next();

        assertEquals("A", taken.source());
        assertEquals(1, replies.fetched);
    }

    @Test public void aPairBelowTheCapKeepsAskingEveryClientAndTakesTheSmallestOfTheBestRung() {
        VideoDownloadQuality cap = VideoDownloadQuality.FULL_HD;
        Replies replies = new Replies(
                reply("A", DownloadQuality.NORMAL, cap, stream("A", 136, AVC, 20 * MIB), stream("A", 140, AAC, MIB)),
                reply("B", DownloadQuality.NORMAL, cap),
                reply("C", DownloadQuality.NORMAL, cap, stream("C", 247, VP9, 9 * MIB), stream("C", 140, AAC, MIB)));

        VideoCopyLogic.Candidate taken = search(replies, cap, new HashSet<>()).next();

        assertEquals("C", taken.source());
        assertEquals(247, taken.video().format().getItag());
        assertEquals(3, replies.fetched);
    }

    @Test public void theNextVideoOfTheSameResponseIsTriedBeforeAnotherClientWhenItIsEquallyOptimal() {
        VideoDownloadQuality cap = VideoDownloadQuality.FULL_HD;
        Replies replies = new Replies(
                reply("A", DownloadQuality.NORMAL, cap, stream("A", 137, AVC, 40 * MIB),
                        stream("A", 248, VP9, 30 * MIB), stream("A", 140, AAC, MIB)),
                reply("B", DownloadQuality.NORMAL, cap, stream("B", 137, AVC, 40 * MIB), stream("B", 140, AAC, MIB)));
        Set<String> refused = new HashSet<>();
        DownloadCandidates<VideoCopyLogic.Candidate> search = search(replies, cap, refused);

        VideoCopyLogic.Candidate first = search.next();
        assertEquals(248, first.video().format().getItag());
        refused.add(first.video().format().getUrl());
        VideoCopyLogic.Candidate second = search.next();
        assertEquals(137, second.video().format().getItag());
        assertEquals("A", second.source());
        assertEquals(1, replies.fetched);

        refused.add(second.video().format().getUrl());
        VideoCopyLogic.Candidate third = search.next();
        assertEquals("B", third.source());
        assertEquals(2, replies.fetched);
        refused.add(third.video().format().getUrl());
        assertNull(search.next());
    }

    @Test public void aRefusedUrlSkipsEveryPairThatSharesIt() {
        VideoDownloadQuality cap = VideoDownloadQuality.MEDIUM;
        Set<String> refused = new HashSet<>();
        Replies replies = new Replies(
                reply("A", DownloadQuality.HIGH, cap, stream("A", 134, AVC, 10 * MIB), stream("A", 251, OPUS, MIB),
                        stream("A", 140, AAC, MIB)),
                reply("B", DownloadQuality.HIGH, cap));
        DownloadCandidates<VideoCopyLogic.Candidate> search = VideoCopyLogic.search(replies, DownloadQuality.HIGH,
                cap, () -> PLENTY, refused, RUNNING);

        VideoCopyLogic.Candidate first = search.next();
        assertEquals(251, first.audio().getItag());
        refused.add(first.audio().getUrl());
        VideoCopyLogic.Candidate second = search.next();
        assertEquals(140, second.audio().getItag());
        assertEquals(2, replies.fetched);

        refused.add(second.video().format().getUrl());
        assertNull(search.next());
    }

    @Test public void aPairThatDoesNotFitIsPassedOverForASmallerOneAndNothingIsTakenWhenNothingFits() {
        VideoDownloadQuality cap = VideoDownloadQuality.FULL_HD;
        Replies replies = new Replies(
                reply("A", DownloadQuality.NORMAL, cap, stream("A", 137, AVC, 500 * MIB),
                        stream("A", 136, AVC, 50 * MIB), stream("A", 140, AAC, MIB)));
        long[] free = {260 * MIB};
        DownloadCandidates<VideoCopyLogic.Candidate> search = VideoCopyLogic.search(replies,
                DownloadQuality.NORMAL, cap, () -> free[0], new HashSet<>(), RUNNING);

        assertEquals(136, search.next().video().format().getItag());
        free[0] = 10 * MIB;
        assertNull(search.next());
        assertEquals(1, replies.fetched);
    }

    @Test public void aPairThatDoesNotFitLeavesTheSearchToTheNextClientsSmallerPair() {
        VideoDownloadQuality cap = VideoDownloadQuality.FULL_HD;
        Replies replies = new Replies(
                reply("A", DownloadQuality.NORMAL, cap, stream("A", 137, AVC, 500 * MIB), stream("A", 140, AAC, MIB)),
                reply("B", DownloadQuality.NORMAL, cap, stream("B", 135, AVC, 20 * MIB), stream("B", 140, AAC, MIB)));

        VideoCopyLogic.Candidate taken = VideoCopyLogic.search(replies, DownloadQuality.NORMAL, cap,
                () -> 260 * MIB, new HashSet<>(), RUNNING).next();

        assertEquals("B", taken.source());
        assertEquals(480, taken.video().rung());
        assertEquals(2, replies.fetched);
    }

    @Test public void aStoppedVideoSearchRequestsNoFurtherClient() {
        VideoDownloadQuality cap = VideoDownloadQuality.FULL_HD;
        Replies replies = new Replies(
                reply("A", DownloadQuality.NORMAL, cap, stream("A", 134, AVC, 10 * MIB), stream("A", 140, AAC, MIB)),
                reply("B", DownloadQuality.NORMAL, cap, stream("B", 137, AVC, 40 * MIB), stream("B", 140, AAC, MIB)));
        assertNull(VideoCopyLogic.search(replies, DownloadQuality.NORMAL, cap, () -> PLENTY, new HashSet<>(),
                () -> true).next());
        assertEquals(0, replies.fetched);

        BooleanSupplier stoppedAfterFirst = () -> replies.fetched >= 1;
        assertNull(VideoCopyLogic.search(replies, DownloadQuality.NORMAL, cap, () -> PLENTY, new HashSet<>(),
                stoppedAfterFirst).next());
        assertEquals(1, replies.fetched);
    }
}
