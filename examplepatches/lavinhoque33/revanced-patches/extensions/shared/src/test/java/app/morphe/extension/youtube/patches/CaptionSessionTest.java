package app.morphe.extension.youtube.patches;

import org.junit.Test;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

public class CaptionSessionTest {
    private static final List<StableCaptionBlockPolicy.Block> SOURCE = List.of(
            new StableCaptionBlockPolicy.Block(0, 3000, "first source", true),
            new StableCaptionBlockPolicy.Block(4000, 7000, "second source", true),
            new StableCaptionBlockPolicy.Block(31000, 34000, "far source", true));
    static final class Jobs implements Executor {
        final Queue<Runnable> queue = new ArrayDeque<>();
        public void execute(Runnable r) { queue.add(r); }
        void run() { while (!queue.isEmpty()) queue.remove().run(); }
    }

    static List<StableCaptionBlockPolicy.Block> generatedRows(long... times) {
        var blocks = new ArrayList<StableCaptionBlockPolicy.Block>();
        for (int i = 0; i < times.length; i += 2) {
            long start = times[i], naturalEnd = times[i + 1];
            long next = i + 2 < times.length ? times[i + 2] : Long.MAX_VALUE;
            boolean chain = next - naturalEnd <= StableCaptionBlockPolicy.MAX_GAP_MS;
            blocks.add(new StableCaptionBlockPolicy.Block(start, chain ? next : naturalEnd, "source " + i, true,
                    naturalEnd, StableCaptionBlockPolicy.displayEnd(start, naturalEnd, next, chain, Long.MAX_VALUE, -1),
                    Long.MAX_VALUE, -1, true, i > 0 && start - times[i - 1] <= StableCaptionBlockPolicy.MAX_GAP_MS));
        }
        return blocks;
    }

    @Test public void punctuationOnlyRowIsAbsorbedWithoutDroppingItsTimeOrChangingTheCache() {
        var source = generatedRows(0, 2200, 2200, 3100, 3100, 5500);
        var raw = List.of("… 끝났습니다", ".”", "새로운 문장이 여기 있습니다.");
        var session = new CaptionSession(source, "en", "ko", null, (f, t, rows) -> raw,
                Runnable::run, () -> {}, () -> {});
        session.demand(0);

        assertEquals("… 끝났습니다.”", session.snapshot(100).primary);
        assertEquals("… 끝났습니다.”", session.snapshot(2500).primary);
        assertEquals("새로운 문장이 여기 있습니다.", session.snapshot(3100).primary);
        assertEquals(".”", raw.get(1));
    }

    @Test public void severalPunctuationOnlyRowsHaveOneDisplayOwnerAcrossTheirEntireInterval() {
        var rows = generatedRows(0, 1100, 1100, 1300, 1300, 1500, 1500, 1700, 1700, 1900, 1900, 2100);
        var session = new CaptionSession(rows, "en", "ko", null, (f, t, batch) -> batch.stream()
                .map(text -> switch (text) {
                    case "source 0" -> "정말 끝났습니다";
                    case "source 2" -> "?";
                    case "source 4" -> "!";
                    case "source 6" -> "”";
                    case "source 8" -> "）";
                    default -> "】";
                }).toList(), Runnable::run, () -> {}, () -> {});
        session.demand(0);

        for (long time : new long[]{0, 1100, 1300, 1500, 1700, 1900, 3099}) {
            var visible = session.snapshot(time);
            assertEquals(0, visible.start);
            assertEquals("정말 끝났습니다?!”）】", visible.primary);
        }
        assertNull(session.snapshot(3100));
    }

    @Test public void forwardAndBackwardFragmentMergesRespectMeasuredWidthAndSentenceClosure() {
        var source = generatedRows(0, 1500, 1500, 3000, 3000, 4500);
        var session = new CaptionSession(source, "en", "ko", null,
                (f, t, rows) -> List.of("초기", "시장은 크게 달라졌습니다.", "맞아요."), Runnable::run, () -> {}, () -> {});
        session.demand(0);

        assertEquals("초기 시장은 크게 달라졌습니다.", session.snapshot(0).primary);
        assertEquals("초기 시장은 크게 달라졌습니다.", session.snapshot(1500).primary);
        assertEquals("맞아요.", session.snapshot(3000).primary);
        assertEquals("초기", session.generatedSnapshot(0, 5000, (text, compact) -> false).primary);

        var tail = new CaptionSession(generatedRows(0, 1500, 1500, 2333, 2333, 4500), "en", "ko", null,
                (f, t, rows) -> List.of("앞부분 문장이 있었습니다.", "네.", "다음 문장이 또 나옵니다."),
                Runnable::run, () -> {}, () -> {});
        tail.demand(0);
        assertEquals("앞부분 문장이 있었습니다. 네.", tail.snapshot(1500).primary);
        assertEquals("다음 문장이 또 나옵니다.", tail.snapshot(2333).primary);
    }

    @Test public void exactly834MillisecondsDoesNotMergeALegitimateShortSentence() {
        var session = new CaptionSession(generatedRows(0, 1500, 1500, 2334, 2334, 4500), "en", "ko", null,
                (f, t, rows) -> List.of("앞부분 문장이 있었습니다.", "네.", "다음 문장이 또 나옵니다."),
                Runnable::run, () -> {}, () -> {});
        session.demand(0);
        assertEquals("네.", session.snapshot(1500).primary);
    }

    @Test public void pendingSlotHoldsOnlyItsOwnPreviousTranslationUntilReadyOrExpired() {
        var source = generatedRows(0, 2200, 2200, 4800);
        var jobs = new Jobs();
        long[] now = {0};
        var session = new CaptionSession(source, "en", "ko", "fr", (f, t, rows) -> {
            if (t.equals("fr")) return List.of("Précédent.", "Suivant.");
            return now[0] == 0 ? Arrays.asList("이전 문장이 끝났습니다.", null) : List.of("다음 문장이 시작합니다.");
        }, jobs, () -> {}, () -> {}, () -> now[0]);
        session.demand(0);
        jobs.run();

        var held = session.snapshot(2500);
        assertEquals("이전 문장이 끝났습니다.", held.primary);
        assertEquals("Suivant.", held.secondary);
        assertEquals(3200, held.end);
        assertEquals("", session.snapshot(3200).primary);
        assertEquals("Suivant.", session.snapshot(3200).secondary);

        now[0] = 1000;
        session.demand(2600);
        jobs.run();
        assertEquals("다음 문장이 시작합니다.", session.snapshot(2600).primary);
    }

    @Test public void authoredOnlyTrackDoesNotResampleEvenWithAnOldDueBoundary() throws Exception {
        var state = new StableCaptionBlocks.State(false);
        state.translation = new CaptionSession(SOURCE, "en", "en", null,
                (from, to, rows) -> { throw new AssertionError("Uploaded English should be native"); },
                Runnable::run, () -> {}, () -> {});
        state.refreshSourceAt = 2000;

        var installed = CaptionTracks.class.getDeclaredField("installedState");
        var handler = CaptionTracks.class.getDeclaredField("uploadedHandler");
        installed.setAccessible(true);
        handler.setAccessible(true);
        Object originalState = installed.get(null);
        Object originalHandler = handler.get(null);
        var nativeHandler = new CaptionTracks.CaptionTrackHandlerInterface() {
            @Override public void patch_updateCaption(long time, float speed) {
                fail("A scheduled refresh must not drive the authored caption clock");
            }

            @Override public void patch_fetchCaption(Object track, CaptionTracks.UploadedCaptionCallback callback) {
                fail("A scheduled refresh must not load an authored track");
            }

            @Override public void patch_reloadCaption() {
                fail("A scheduled refresh must not reload an authored track");
            }
        };
        try {
            installed.set(null, new WeakReference<>(state));
            handler.set(null, new WeakReference<>(nativeHandler));
            CaptionTracks.refreshCaptionBoundary(2400);
            assertEquals(2000, state.refreshSourceAt);
        } finally {
            installed.set(null, originalState);
            handler.set(null, originalHandler);
        }
    }

    @Test public void requestedSeekIsConsumedByFirstChangeEvenWithinOrdinaryPlaybackTolerance() {
        var clock = new CaptionPlaybackClock();
        assertFalse(clock.tick(20000, 1000, 1, false));
        clock.requestSeek(20000);
        assertFalse(clock.tick(20000, 1100, 1, false));
        assertTrue(clock.tick(20376, 1200, 1, false));
        assertFalse(clock.tick(20200, 1300, 1, false));
        assertFalse(clock.tick(20400, 1400, 1, false));
    }

    @Test public void forwardPresentationSurvivesLaggingRefreshAndOutOfOrderPublication() {
        var rows = generatedRows(0, 1800, 1800, 3600, 3600, 5400, 5400, 7200, 7200, 9000, 9000, 9300);
        var jobs = new Jobs();
        var published = new HashMap<String, String>();
        published.put("source 0", "초기");
        published.put("source 4", "다음 문장이 여기 있습니다.");
        published.put("source 8", "마지막 문장이 끝났습니다");
        published.put("source 10", ".");
        long[] now = {0};
        var session = new CaptionSession(rows, "en", "ko", null,
                (from, to, batch) -> batch.stream().map(published::get).toList(),
                jobs, () -> {}, () -> {}, () -> now[0]);
        CaptionDisplayPlan.Fit fit = (text, compact) -> true;
        int epoch = session.presentationEpoch();
        long end = 10300;
        session.demand(0);
        jobs.run();

        var first = session.presentGenerated(0, epoch, end, fit);
        assertEquals("초기", first.primary);
        assertEquals(1800, first.end);
        // Template lookahead can find a later cue without making it the displayed cue.
        assertEquals("마지막 문장이 끝났습니다.", session.previewGenerated(7200, end, fit).primary);
        assertEquals(first.primary, session.presentGenerated(1799, epoch, end, fit).primary);
        assertEquals("초기", session.presentGenerated(1950, epoch, end, fit).primary);

        published.put("source 2", ". 하지만 시장은 빠르게 커집니다.");
        now[0] = 1000;
        session.demand(1950);
        jobs.run();
        assertEquals("하지만 시장은 빠르게 커집니다.", session.previewGenerated(1500, end, fit).primary);
        var second = session.presentGenerated(1950, epoch, end, fit);
        assertEquals("하지만 시장은 빠르게 커집니다.", second.primary);
        assertEquals(1800, second.firstKey);
        assertEquals(3600, second.end);

        session.advancePresentation(1700); // Stale boundary tick and subsequently measured old native window.
        assertEquals(second.primary, session.presentGenerated(1700, epoch, end, fit).primary);
        assertEquals(second.primary, session.presentGenerated(3599, epoch, end, fit).primary);
        var third = session.presentGenerated(3600, epoch, end, fit);
        assertEquals("다음 문장이 여기 있습니다.", third.primary);
        assertEquals(third.primary, session.presentGenerated(6399, epoch, end, fit).primary);
        session.advancePresentation(6400);
        assertEquals("", session.presentGenerated(6250, epoch, end, fit).primary);

        var last = session.presentGenerated(7200, epoch, end, fit);
        assertEquals("마지막 문장이 끝났습니다.", last.primary);
        assertEquals(7200, last.firstKey);
        assertEquals(end, last.end);
        assertEquals(last.primary, session.presentGenerated(9250, epoch, end, fit).primary);

        published.put("source 6", "늦은 자막이 돌아오지 않습니다.");
        now[0] = 3000;
        session.demand(6000);
        jobs.run();
        assertTrue(session.generatedSnapshot(6000, end, fit).primary.contains("늦은 자막이 돌아오지 않습니다."));
        assertEquals(last.primary, session.presentGenerated(6000, epoch, end, fit).primary);
        assertNull(session.presentGenerated(end, epoch, end, fit));

        session.resetPresentation(0);
        assertNull(session.presentGenerated(9250, epoch, end, fit));
        var rewound = session.presentGenerated(0, session.presentationEpoch(), end, fit);
        assertEquals(0, rewound.firstKey);
        assertTrue(rewound.primary.startsWith("초기."));
    }

    @Test public void overlappingMergeCandidatesCannotRepeatTheMiddleRow() {
        var source = generatedRows(0, 1500, 1500, 3000, 3000, 4500);
        var session = new CaptionSession(source, "en", "ko", null,
                (f, t, rows) -> List.of("초기", "그 당시", "시장은 크게 달라졌습니다."),
                Runnable::run, () -> {}, () -> {});
        session.demand(0);

        assertEquals("초기 그 당시", session.snapshot(100).primary);
        assertEquals("초기 그 당시", session.snapshot(1500).primary);
        assertEquals("시장은 크게 달라졌습니다.", session.snapshot(3000).primary);
    }

    @Test public void translatingAnUploadedSourceRepairsAndHoldsOnlyTheGeneratedLanguage() {
        var blocks = StableCaptionBlockPolicy.parseManual(CaptionXml.read(("<timedtext format='3'><body>"
                + "<p t='0' d='1800'>First authored\nline.</p>"
                + "<p t='2600' d='2000'>Second authored line.</p></body></timedtext>")
                .getBytes(java.nio.charset.StandardCharsets.UTF_8))).sourceBlocks("en");
        var session = new CaptionSession(blocks, "en", "en", "ko",
                (f, t, rows) -> List.of("이전 문장이 끝났습니다", ". 하지만 다음 문장입니다."),
                Runnable::run, () -> {}, () -> {}, true, true, false);
        session.demand(0);

        var first = session.snapshot(100);
        assertEquals("First authored\nline.", first.primary);
        assertEquals("이전 문장이 끝났습니다.", first.secondary);
        var gap = session.snapshot(2200);
        assertEquals("", gap.primary);
        assertEquals(first.secondary, gap.secondary);
        assertEquals("하지만 다음 문장입니다.", session.snapshot(2600).secondary);
        assertEquals("Second authored line.", session.snapshot(2600).primary);
        assertEquals("", session.snapshot(4600).primary);
        assertEquals("하지만 다음 문장입니다.", session.snapshot(4600).secondary);
        assertNull(session.snapshot(5600));

        int epoch = session.presentationEpoch();
        CaptionDisplayPlan.Fit fit = CaptionDisplayPlan.FALLBACK_FIT;
        assertEquals("First authored\nline.", session.presentGenerated(100, epoch, 7000, fit).primary);
        var held = session.presentGenerated(2200, epoch, 7000, fit);
        assertEquals("", held.primary);
        assertEquals("이전 문장이 끝났습니다.", held.secondary);
        var next = session.presentGenerated(2600, epoch, 7000, fit);
        assertEquals("Second authored line.", next.primary);
        assertEquals("하지만 다음 문장입니다.", next.secondary);
    }

    @Test public void mergesUntranslatedAsrWithoutMakingAProviderRequest() {
        var source = StableCaptionBlockPolicyTest.policy(StableCaptionBlockPolicyTest.p(0, 1500, "초기")
                + StableCaptionBlockPolicyTest.p(1500, 2000, "시장은 크게 달라졌습니다 ."))
                .plan(text -> !text.contains("초기") || text.equals("초기"));
        var session = new CaptionSession(source, "ko", "ko", null, (f, t, rows) -> {
            fail("Untranslated ASR must not call the provider");
            return List.of();
        }, Runnable::run, () -> {}, () -> {});

        session.demand(0);
        assertEquals("초기 시장은 크게 달라졌습니다.", session.snapshot(0).primary);
        assertEquals("초기 시장은 크게 달라졌습니다.", session.snapshot(1500).primary);
    }

    @Test public void resamplesAtTheNaturalEndAndDoesNotRearmTheSameBoundary() {
        var session = new CaptionSession(generatedRows(0, 1000, 2800, 4000), "en", "ko", null,
                (f, t, rows) -> List.of("이전 문장이 끝났습니다.", "다음 문장이 시작합니다."),
                Runnable::run, () -> {}, () -> {});
        session.demand(0);

        var natural = session.snapshot(999);
        assertEquals(1000, natural.refreshAt);
        var held = session.snapshot(1000);
        assertEquals(natural.primary, held.primary);
        assertEquals(2800, held.refreshAt);
        assertEquals("다음 문장이 시작합니다.", session.snapshot(2800).primary);
    }

    @Test public void sevenSecondsIsAnInclusiveMergeLimitAndMediaEndClipsTheHold() {
        var exact = new CaptionSession(generatedRows(0, 3500, 3500, 7000), "en", "ko", null,
                (f, t, rows) -> List.of("초기", "시장은 크게 달라졌습니다."), Runnable::run, () -> {}, () -> {});
        exact.demand(0);
        assertEquals("초기 시장은 크게 달라졌습니다.", exact.snapshot(100).primary);
        var clipped = exact.generatedSnapshot(6400, 6500, CaptionDisplayPlan.FALLBACK_FIT);
        assertEquals(6500, clipped.end);
        assertNull(exact.generatedSnapshot(6500, 6500, CaptionDisplayPlan.FALLBACK_FIT));

        var over = new CaptionSession(generatedRows(0, 3500, 3500, 7001), "en", "ko", null,
                (f, t, rows) -> List.of("초기", "시장은 크게 달라졌습니다."), Runnable::run, () -> {}, () -> {});
        over.demand(0);
        assertEquals("초기", over.snapshot(100).primary);
    }

    @Test public void ownershipWorksAcrossProviderBatchesWithoutAffectingTheirAlignment() {
        var source = generatedRows(0, 2000, 2000, 4000, 4000, 6000, 6000, 8000, 8000, 10000, 10000, 12000);
        var batches = new ArrayList<List<String>>();
        var session = new CaptionSession(source, "en", "ko", null, (f, t, rows) -> {
            batches.add(List.copyOf(rows));
            return rows.stream().map(text -> "source 10".equals(text) ? ". 하지만" : "한 문장이 끝났습니다").toList();
        }, Runnable::run, () -> {}, () -> {});
        session.demand(0);

        assertEquals(List.of("source 8", "source 10"), List.of(batches.get(0).get(4), batches.get(1).get(0)));
        assertEquals("한 문장이 끝났습니다.", session.snapshot(9000).primary);
        assertEquals("하지만", session.snapshot(10000).primary);
    }

    @Test public void pendingTranslationDoesNotTemporarilyShowSourceLanguage() {
        Jobs jobs = new Jobs();
        var session = new CaptionSession(SOURCE, "en", "de", "tr",
                (from, to, texts) -> texts.stream().map(text -> to + ":" + text).toList(),
                jobs, () -> {}, () -> {});
        session.demand(0);
        assertEquals("", session.snapshot(100).primary);
        assertEquals("", session.snapshot(100).secondary);
        jobs.run();
        assertEquals("de:first source", session.snapshot(200).primary);
    }

    @Test public void warmTranslationsRemainVisibleWhileReplacementWorkerIsQueued() {
        Jobs jobs = new Jobs();
        CaptionSession.Translator cached = new CaptionSession.Translator() {
            public List<String> translate(String from, String to, List<String> texts) {
                fail("Snapshot must not start network work");
                return null;
            }
            public String cached(String from, String to, String text) {
                return to + ":" + text;
            }
        };
        var session = new CaptionSession(SOURCE, "en", "de", "tr", cached,
                jobs, () -> {}, () -> {});
        session.demand(0);
        var cue = session.snapshot(100);
        assertEquals("de:first source", cue.primary);
        assertEquals("tr:first source", cue.secondary);
        assertTrue(cue.complete);
    }
    @Test public void secondaryFailureCannotExposeSourceOfAnotherPendingCue() {
        Jobs jobs = new Jobs();
        var session = new CaptionSession(SOURCE, "en", "de", "tr", (from, to, texts) -> {
            if (to.equals("tr")) throw new IOException("secondary unavailable");
            return texts.stream().map(text -> "de:" + text).toList();
        }, jobs, () -> {}, () -> {});
        session.demand(0);
        jobs.run();
        session.demand(31000);
        assertEquals("", session.snapshot(31000).primary);
    }

    @Test public void fastPrefetchCannotCycleThroughEvictedTranslations() {
        assertBoundedPrefetch(1500, 4);
    }
    @Test public void denseAuthoredCuesCannotCycleAtNormalSpeed() {
        assertBoundedPrefetch(300, 1);
    }
    private void assertBoundedPrefetch(int duration, float speed) {
        List<StableCaptionBlockPolicy.Block> cues = new ArrayList<>();
        for (int i = 0; i < 70; i++) cues.add(new StableCaptionBlockPolicy.Block(
                (long) i * duration, (long) (i + 1) * duration, "cue" + i, true));
        AtomicInteger calls = new AtomicInteger();
        var session = new CaptionSession(cues, "en", "de", null, (from, to, texts) -> {
            assertTrue("Prefetch must finish without revisiting evicted blocks", calls.incrementAndGet() < 30);
            return texts.stream().map(text -> "de:" + text).toList();
        }, Runnable::run, () -> {}, () -> {});
        session.demand(0, speed);
        assertTrue(session.isActive());
        assertEquals("de:cue0", session.snapshot(0).primary);
        session.demand(6L * duration, speed);
        assertEquals("de:cue69", session.snapshot(69L * duration).primary);
        assertTrue(calls.get() <= 15);
    }
    @Test public void nativeCueOutsidePlanningHintStillUsesSelectedLanguages() {
        String text = "on my phone okay so you might get this message as you can see we have a got";
        var source = List.of(new StableCaptionBlockPolicy.Block(116799, 122159, text, false));
        for (String secondary : new String[]{null, "fr"}) {
            var session = new CaptionSession(source, "en", "de", secondary,
                    (from, to, texts) -> texts.stream().map(value -> to + ":" + value).toList(),
                    Runnable::run, () -> {}, () -> fail("Valid native cue must be translated"));
            session.demand(116803);
            var cue = session.snapshot(116803);
            assertEquals("de:" + text, cue.primary);
            assertEquals(secondary == null ? "" : "fr:" + text, cue.secondary);
            assertTrue(cue.complete);
            assertEquals(116799, cue.start);
            assertEquals(122159, cue.end);
        }
    }

    @Test public void oversizedNativeCueIsNotSentToProvider() {
        String text = "😀".repeat(StableCaptionBlockPolicy.MAX_BLOCK_CHARS + 1);
        var session = new CaptionSession(List.of(new StableCaptionBlockPolicy.Block(0, 3000, text, false)),
                "en", "de", "fr", (from, to, texts) -> {
                    fail("Provider input limit must be enforced independently of layout hints");
                    return null;
                }, Runnable::run, () -> {}, () -> {});
        session.demand(0);
        assertFalse(session.snapshot(100).complete);
    }

    @Test public void outputsUseOneSourceClockAndOneBoundedDemand() {
        Jobs jobs = new Jobs(); List<String> requests = new ArrayList<>();
        var session = new CaptionSession(SOURCE, "en", "de", "tr",
                (from,to,texts) -> { requests.add(to+":"+texts.size()); return texts.stream().map(t -> to+":"+t).toList(); }, jobs, () -> {}, () -> {});
        session.demand(0);session.demand(0);assertEquals(1,jobs.queue.size());jobs.run();
        assertEquals(List.of("de:2","tr:2"),requests);
        var cue=session.snapshot(100);
        assertEquals(0,cue.start);assertEquals(3000,cue.end);
        assertEquals("de:first source",cue.primary);assertEquals("tr:first source",cue.secondary);
        assertSame(cue,session.snapshot(200));assertNull(session.snapshot(3500));
        session.demand(100);jobs.run();assertEquals(2,requests.size());
    }
    @Test public void latePayloadDoesNotFlashWithTooLittleReadingTime() {
        Jobs jobs=new Jobs();var session=new CaptionSession(SOURCE,"en","de","tr",
                (f,t,texts)->texts.stream().map(x->t+":"+x).toList(),jobs,()->{},()->{});
        session.demand(2000);assertEquals("",session.snapshot(2000).primary);jobs.run();
        assertEquals("",session.snapshot(2100).primary);
        assertEquals("de:second source",session.snapshot(4100).primary);
        assertEquals("de:first source",session.snapshot(500).primary);
    }
    @Test public void cancellationStopsSecondTargetAndLateDelivery() {
        Jobs jobs=new Jobs();AtomicInteger calls=new AtomicInteger(),updates=new AtomicInteger();CaptionSession[] holder=new CaptionSession[1];
        holder[0]=new CaptionSession(SOURCE,"en","de","tr",(f,t,texts)->{
            calls.incrementAndGet();holder[0].invalidate();return texts;},jobs,updates::incrementAndGet,()->fail("Cancellation is not failure"));
        holder[0].demand(0);jobs.run();assertEquals(1,calls.get());assertEquals(0,updates.get());assertNull(holder[0].snapshot(0));
    }
    @Test public void sameLanguageNeedsNoProviderAndDuplicateOutputIsNotRequested() {
        Jobs jobs=new Jobs();var session=new CaptionSession(SOURCE,"en","en","en",
                (f,t,texts)->{fail("No network for same-language output");return null;},jobs,()->{},()->{});
        session.demand(0);jobs.run();var cue=session.snapshot(100);assertEquals("first source",cue.primary);assertEquals("",cue.secondary);
    }
    @Test public void failurePreservesAvailablePrimaryAndDoesNotRetryEachFrame() {
        Jobs jobs=new Jobs();AtomicInteger failures=new AtomicInteger(),calls=new AtomicInteger();
        var session=new CaptionSession(SOURCE,"en","de","tr",(f,t,texts)->{calls.incrementAndGet();if(t.equals("tr"))throw new IOException("unavailable");return texts.stream().map(x->"de:"+x).toList();},jobs,()->{},failures::incrementAndGet);
        session.demand(0);jobs.run();var cue=session.snapshot(100);assertEquals("de:first source",cue.primary);assertEquals("",cue.secondary);
        session.demand(100);jobs.run();assertEquals(2,calls.get());assertEquals(1,failures.get());
    }
    @Test public void partialProviderResultCannotShiftCaptions() {
        Jobs jobs=new Jobs();var session=new CaptionSession(SOURCE,"en","de",null,
                (f,t,texts)->List.of("wrong count"),jobs,()->{},()->{});
        session.demand(0);jobs.run();assertEquals("first source",session.snapshot(100).primary);
        assertEquals("second source",session.snapshot(4100).primary);
    }
    @Test public void primaryFailureDoesNotSuppressAvailableSecondary() {
        Jobs jobs = new Jobs();
        var session = new CaptionSession(SOURCE, "en", "de", "tr", (from, to, texts) -> {
            if (to.equals("de")) throw new IOException("unavailable");
            return texts.stream().map(text -> "tr:" + text).toList();
        }, jobs, () -> {}, () -> {});
        session.demand(0); jobs.run();
        var cue = session.snapshot(100);
        assertEquals("first source", cue.primary);
        assertEquals("tr:first source", cue.secondary);
    }
    @Test public void pausedCaptionCanAcceptLateTranslationWithoutAFlash() {
        Jobs jobs = new Jobs();
        var session = new CaptionSession(SOURCE, "en", "de", null,
                (from, to, texts) -> texts.stream().map(text -> "de:" + text).toList(), jobs, () -> {}, () -> {});
        session.demand(2900);
        assertEquals("", session.snapshot(2900, true).primary);
        jobs.run();
        assertEquals("de:first source", session.snapshot(2900, true).primary);
    }
    @Test public void originalAndTranslatedOutputsShareTheClockAcrossSeekAndClear() {
        Jobs jobs = new Jobs(); List<String> targets = new ArrayList<>();
        var session = new CaptionSession(SOURCE, "en", "en", "de", (from, to, texts) -> {
            targets.add(to); return texts.stream().map(text -> "de:" + text).toList();
        }, jobs, () -> {}, () -> {});
        session.demand(0); jobs.run();
        var cue = session.snapshot(100);
        assertEquals(List.of("de"), targets);
        assertEquals("first source", cue.primary); assertEquals("de:first source", cue.secondary);
        assertEquals(0, cue.start); assertEquals(3000, cue.end);
        assertNull(session.snapshot(3500));
        assertEquals("second source", session.snapshot(4100).primary);
        assertEquals("first source", session.snapshot(100).primary);
    }
    @Test public void singleTranslatedOutputUsesTheSameSessionWithoutASecondRequest() {
        Jobs jobs = new Jobs(); AtomicInteger requests = new AtomicInteger();
        var session = new CaptionSession(SOURCE, "en", "ja", null, (from, to, texts) -> {
            assertEquals("ja", to); requests.incrementAndGet();
            return texts.stream().map(text -> "訳:" + text).toList();
        }, jobs, () -> {}, () -> {});
        session.demand(0); jobs.run(); var cue = session.snapshot(4100);
        assertEquals(1, requests.get()); assertTrue(cue.complete);
        assertEquals(4000, cue.start); assertEquals(7000, cue.end);
        assertEquals("訳:second source", cue.primary); assertEquals("", cue.secondary);
    }
    @Test public void failedCueRetriesOnExplicitBackwardSeekButNotEveryFrame() {
        Jobs jobs = new Jobs(); AtomicInteger calls = new AtomicInteger(); boolean[] unavailable = {true};
        var session = new CaptionSession(SOURCE, "en", "de", null, (from, to, texts) -> {
            calls.incrementAndGet(); if (unavailable[0]) throw new IOException("temporary failure");
            return texts.stream().map(text -> "de:" + text).toList();
        }, jobs, () -> {}, () -> {});
        session.demand(2000); jobs.run(); assertEquals(1, calls.get());
        session.demand(2100); jobs.run(); assertEquals(1, calls.get());
        unavailable[0] = false;
        session.demand(100); jobs.run(); assertEquals(2, calls.get());
        assertEquals("de:first source", session.snapshot(100).primary);
        session.demand(200); jobs.run(); assertEquals(2, calls.get());
    }
    @Test public void shortSourceIsStillTranslated() {
        Jobs jobs = new Jobs(); AtomicInteger requests = new AtomicInteger();
        var session = new CaptionSession(List.of(new StableCaptionBlockPolicy.Block(0, 1000, "short", true)), "en", "de", null,
                (f,t,texts) -> { requests.incrementAndGet(); return List.of("kurz"); }, jobs, () -> {}, () -> {});
        session.demand(0); jobs.run();
        assertEquals(1, requests.get()); assertEquals("kurz", session.snapshot(100).primary);
    }
    @Test public void alignedPartialResultsKeepSuccessfulSiblings() {
        Jobs jobs = new Jobs();
        var session = new CaptionSession(SOURCE, "en", "de", null,
                (f,t,texts) -> Arrays.asList("eins", null), jobs, () -> {}, () -> {});
        session.demand(0); jobs.run();
        assertEquals("eins", session.snapshot(100).primary);
        assertEquals("second source", session.snapshot(4100).primary);
    }
    @Test public void primaryPublishesBeforeSecondaryFinishes() {
        Jobs jobs = new Jobs(); CaptionSession[] holder = new CaptionSession[1]; AtomicInteger updates = new AtomicInteger();
        holder[0] = new CaptionSession(SOURCE, "en", "de", "tr", (f,t,texts) -> {
            if (t.equals("tr")) { assertTrue(updates.get() > 0); assertEquals("de:first source", holder[0].snapshot(100).primary); }
            return texts.stream().map(x -> t + ":" + x).toList();
        }, jobs, updates::incrementAndGet, () -> {});
        holder[0].demand(0); jobs.run();
        assertEquals("tr:first source", holder[0].snapshot(100).secondary);
    }

    @Test public void transientRetryIsBoundedAndKeepsSuccessfulLanguage() {
        Jobs jobs = new Jobs(); long[] now = {0}; AtomicInteger first = new AtomicInteger(), second = new AtomicInteger();
        var session = new CaptionSession(SOURCE, "en", "de", "tr", (f,t,texts) -> {
            if (t.equals("de")) { first.incrementAndGet(); return texts.stream().map(x -> "de:" + x).toList(); }
            second.incrementAndGet(); throw new IOException("temporary");
        }, jobs, () -> {}, () -> {}, () -> now[0]);
        session.demand(0); jobs.run(); now[0] = 999; session.demand(100); jobs.run();
        assertEquals(1, second.get());
        now[0] = 1000; session.demand(200); jobs.run();
        now[0] = 3000; session.demand(300); jobs.run();
        now[0] = 60000; session.demand(400); jobs.run();
        assertEquals(1, first.get()); assertEquals(3, second.get());
        assertEquals("de:first source", session.snapshot(400).primary);
    }
    @Test public void retryHonorsProviderDelayAndRecoversWithoutSeek() {
        Jobs jobs = new Jobs(); long[] now = {0}; AtomicInteger calls = new AtomicInteger();
        var session = new CaptionSession(SOURCE, "en", "de", null, (f,t,texts) -> {
            if (calls.incrementAndGet() == 1) throw new CaptionBlockTranslator.Failure("limited", 60000, true);
            return texts.stream().map(x -> "de:" + x).toList();
        }, jobs, () -> {}, () -> {}, () -> now[0]);
        session.demand(0); jobs.run(); now[0] = 59999; session.demand(100); jobs.run(); assertEquals(1, calls.get());
        now[0] = 60000; session.demand(200); jobs.run();
        assertEquals(2, calls.get()); assertEquals("de:first source", session.snapshot(200).primary);
    }
    @Test public void fastPlaybackPreparesFurtherAheadAndPreservesSourceClock() {
        Jobs jobs = new Jobs(); List<Integer> sizes = new ArrayList<>();
        var session = new CaptionSession(SOURCE, "en", "de", null, (f,t,texts) -> {
            sizes.add(texts.size()); return texts.stream().map(x -> "de:" + x).toList();
        }, jobs, () -> {}, () -> {});
        session.demand(0, 2); jobs.run(); assertEquals(List.of(3), sizes);
        var cue = session.snapshot(32000); assertEquals(31000, cue.start); assertEquals(34000, cue.end);
    }
    @Test public void lateTranslationGuardUsesWallTimeAtPlaybackSpeed() {
        Jobs jobs = new Jobs(); var session = new CaptionSession(SOURCE, "en", "de", null,
                (f,t,texts) -> texts.stream().map(x -> "de:" + x).toList(), jobs, () -> {}, () -> {});
        session.demand(0, 2); assertEquals("", session.snapshot(0).primary); jobs.run();
        assertEquals("", session.snapshot(1000).primary);
        assertEquals("de:first source", session.snapshot(1000, true).primary);
    }

    @Test public void terminalMissingResultDoesNotEraseCachedPrimarySibling() {
        Jobs jobs = new Jobs(); long[] now = {0}; AtomicInteger calls = new AtomicInteger();
        var session = new CaptionSession(SOURCE, "en", "de", "tr", (f,t,texts) -> {
            if (!t.equals("de")) throw new IOException("secondary unavailable");
            if (calls.incrementAndGet() == 1) return Arrays.asList("eins", null);
            throw new CaptionBlockTranslator.Failure("unsupported", 0, false);
        }, jobs, () -> {}, () -> {}, () -> now[0]);
        session.demand(0); jobs.run(); now[0] = 1000; session.demand(100); jobs.run();
        assertEquals("eins", session.snapshot(200).primary);
    }


    @Test public void uploadedPrimaryTranslatesOnlyMissingSecondary() {
        Jobs jobs = new Jobs(); List<String> targets = new ArrayList<>(); AtomicInteger failures = new AtomicInteger();
        var session = new CaptionSession(SOURCE, "en", "tr", "de", (from, to, texts) -> {
            targets.add(to); return texts.stream().map(text -> to + ":" + text).toList();
        }, jobs, () -> {}, failures::incrementAndGet, false, true);
        session.demand(0); jobs.run();
        assertEquals(List.of("de"), targets);
        var cue = session.snapshot(100);
        assertEquals("", cue.primary); assertEquals("de:first source", cue.secondary);
        assertTrue(cue.complete); assertEquals(0, failures.get());
    }

    @Test public void uploadedSecondaryTranslatesOnlyMissingPrimary() {
        Jobs jobs = new Jobs(); List<String> targets = new ArrayList<>();
        var session = new CaptionSession(SOURCE, "en", "tr", "de", (from, to, texts) -> {
            targets.add(to); return texts.stream().map(text -> to + ":" + text).toList();
        }, jobs, () -> {}, () -> {}, true, false);
        session.demand(0); jobs.run();
        assertEquals(List.of("tr"), targets);
        var cue = session.snapshot(100);
        assertEquals("tr:first source", cue.primary); assertEquals("", cue.secondary);
        assertTrue(cue.complete);
    }

    @Test public void bothUploadedOutputsDoNotQueueOrReadTranslations() {
        Jobs jobs = new Jobs();
        CaptionSession.Translator translator = new CaptionSession.Translator() {
            public List<String> translate(String from, String to, List<String> texts) {
                throw new AssertionError("Both outputs are uploaded");
            }
            public String cached(String from, String to, String text) {
                throw new AssertionError("Uploaded slots do not need translation cache reads");
            }
        };
        var session = new CaptionSession(SOURCE, "en", "tr", "de", translator,
                jobs, () -> {}, () -> {}, false, false);
        session.demand(0); assertTrue(jobs.queue.isEmpty());
        var cue = session.snapshot(100);
        assertEquals("", cue.primary); assertEquals("", cue.secondary); assertTrue(cue.complete);
    }

    @Test public void missingOutputFailureDoesNotExposeSourceInUploadedSlot() {
        Jobs jobs = new Jobs(); List<String> targets = new ArrayList<>(); AtomicInteger failures = new AtomicInteger();
        var session = new CaptionSession(SOURCE, "en", "tr", "de", (from, to, texts) -> {
            targets.add(to); throw new IOException("Missing output unavailable");
        }, jobs, () -> {}, failures::incrementAndGet, false, true);
        session.demand(0); jobs.run();
        assertEquals(List.of("de"), targets); assertEquals(1, failures.get());
        var cue = session.snapshot(100);
        assertEquals("", cue.primary); assertEquals("", cue.secondary); assertFalse(cue.complete);
    }

    @Test public void replacementAfterUploadFailureRequestsTheFormerlyOwnedSlot() {
        Jobs jobs = new Jobs(); List<String> targets = new ArrayList<>();
        CaptionSession.Translator translator = (from, to, texts) -> {
            targets.add(to); return texts.stream().map(text -> to + ":" + text).toList();
        };
        var old = new CaptionSession(SOURCE, "en", "tr", "de", translator,
                jobs, () -> {}, () -> {}, false, true);
        old.demand(0); old.invalidate();
        var replacement = new CaptionSession(SOURCE, "en", "tr", "de", translator,
                jobs, () -> {}, () -> {}, true, true);
        replacement.demand(0); jobs.run();
        assertEquals(List.of("tr", "de"), targets);
        assertEquals("tr:first source", replacement.snapshot(100).primary);
        assertEquals("de:first source", replacement.snapshot(100).secondary);
        assertFalse(old.isActive());
    }
}
