package app.morphe.extension.newx.translation;

import android.os.Handler;
import android.os.Looper;
import android.webkit.WebView;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.newx.settings.NewXLogger;

/**
 * Translates X Articles rendered inside X's WebView fallback ({@code ArticleBody.Web}) or X's
 * in-app WebView browser using pure {@link WebView#evaluateJavascript} DOM Text-node patching
 * (preserving React node identity, inline links, bold/italic spans, and code/handle exclusions).
 */
final class ArticleWebViewTranslator {
    static final int MAX_DOM_SEGMENTS = 240;
    private static final int MIN_CODE_POINTS_TO_LATCH_SKIP = 30;
    private static final long[] SCAN_DELAYS_MS = {0L, 350L, 1000L, 2200L};
    private static final long MUTATION_POLL_MS = 1200L;
    private static final int MAX_IDLE_POLLS = 150;

    private static final Pattern ARTICLE_PATH_PATTERN =
            Pattern.compile("^/(?:i|[A-Za-z0-9_]+)/article/([A-Za-z0-9_-]+)/?$");
    private static final Pattern AT_HANDLE_PATTERN =
            Pattern.compile("^@[A-Za-z0-9_.]+$");
    private static final Pattern URL_PATTERN =
            Pattern.compile("^https?://\\S+$", Pattern.CASE_INSENSITIVE);
    private static final Pattern METRIC_OR_AGE_PATTERN =
            Pattern.compile("^\\d+(?:\\.\\d+)?\\s*[smhdwykmb]$", Pattern.CASE_INSENSITIVE);

    private static final Map<WebView, WebViewSession> SESSIONS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final ConcurrentHashMap<String, WeakReference<WebView>> WEBVIEW_BY_ARTICLE_ID =
            new ConcurrentHashMap<>();
    private static volatile WeakReference<WebView> activeWebViewRef = new WeakReference<>(null);

    private ArticleWebViewTranslator() {
    }

    static void onArticleWebViewBound(@Nullable WebView webView, @Nullable Object articleArgs) {
        if (webView == null) return;
        String articleId = null;
        String fallbackUrl = null;
        if (articleArgs != null) {
            try {
                articleId = ArticleTranslator.readArticleArgsId(articleArgs);
                fallbackUrl = ArticleTranslator.readArticleArgsFallbackUrl(articleArgs);
            } catch (RuntimeException exception) {
                NewXLogger.printException(() -> "NewX failed reading ArticleArgs", exception);
            }
        }
        if ((articleId == null || articleId.isEmpty()) && fallbackUrl != null) {
            articleId = extractArticleIdFromUrl(fallbackUrl);
        }
        if (articleId == null || articleId.isEmpty()) {
            articleId = "webview:" + System.identityHashCode(webView);
        }

        final WebViewSession session = getOrCreateSession(webView);
        session.articleId = articleId;
        session.boundToArticleComponent = true;
        session.skipped = false;
        session.activeJobs.set(0);
        session.lastSeenDomRev = -1L;
        session.lastFailedAtMs = 0L;
        session.lastLanguageKey = null;
        session.lastDetectedSource = null;
        final long boundGen = session.generation.incrementAndGet();

        WEBVIEW_BY_ARTICLE_ID.put(articleId, new WeakReference<>(webView));
        activeWebViewRef = new WeakReference<>(webView);

        final String boundArticleId = articleId;
        runOnMain(() -> {
            if (session.generation.get() != boundGen) return;
            cancelSessionRunnablesLocked(session);
            evalJs(webView, buildResetJs(), null);
            boolean shouldTranslate = ArticleTranslator.shouldTranslateArticle(boundArticleId);
            ArticleTranslator.updateToggleChipState(boundArticleId, shouldTranslate, false, false);
        });
    }

    static void onArticleWebViewState(@Nullable WebView webView, boolean isLoading) {
        if (webView == null) return;
        WebViewSession session;
        synchronized (SESSIONS) {
            session = SESSIONS.get(webView);
            if (session == null) {
                session = new WebViewSession(webView);
                session.articleId = "webview:" + System.identityHashCode(webView);
                session.boundToArticleComponent = true;
                SESSIONS.put(webView, session);
                WEBVIEW_BY_ARTICLE_ID.put(session.articleId, new WeakReference<>(webView));
            }
        }
        activeWebViewRef = new WeakReference<>(webView);
        if (isLoading) return;

        final WebViewSession activeSession = session;
        final long gen = activeSession.generation.get();
        runOnMain(() -> {
            if (activeSession.generation.get() != gen) return;
            syncAndMaybeScanOnMain(activeSession);
        });
    }

    static void onArticleWebViewReleased(@Nullable WebView webView) {
        if (webView == null) return;
        final WebViewSession removed;
        synchronized (SESSIONS) {
            removed = SESSIONS.remove(webView);
        }
        if (removed != null) {
            removed.generation.incrementAndGet();
            String id = removed.articleId;
            if (id != null) {
                WeakReference<WebView> mapped = WEBVIEW_BY_ARTICLE_ID.get(id);
                if (mapped != null && mapped.get() == webView) {
                    WEBVIEW_BY_ARTICLE_ID.remove(id, mapped);
                }
            }
        }
        if (activeWebViewRef.get() == webView) {
            activeWebViewRef = new WeakReference<>(null);
        }
        runOnMain(() -> {
            if (removed != null) {
                cancelSessionRunnablesLocked(removed);
            }
            synchronized (SESSIONS) {
                if (SESSIONS.containsKey(webView)) return;
            }
            evalJs(webView, buildResetJs(), null);
        });
    }

    static void onWebViewPageFinished(@Nullable WebView webView, @Nullable String url) {
        if (webView == null) return;
        final String articleIdFromUrl = extractArticleIdFromUrl(url);
        ArticleTranslator.mainHandler().post(() -> {
            WebViewSession session;
            synchronized (SESSIONS) {
                session = SESSIONS.get(webView);
            }
            if (session != null) {
                if (url != null) {
                    if (isPreloadOrBlankUrl(url) || !isXOrTwitterUrl(url)) return;
                    if (articleIdFromUrl != null
                            && session.articleId != null
                            && session.articleId.startsWith("webview:")) {
                        session.articleId = articleIdFromUrl;
                        WEBVIEW_BY_ARTICLE_ID.put(articleIdFromUrl, new WeakReference<>(webView));
                    }
                }
                syncAndMaybeScanOnMain(session);
                return;
            }
            if (articleIdFromUrl == null) return;
            WebViewSession untracked = getOrCreateSession(webView);
            untracked.articleId = articleIdFromUrl;
            untracked.boundToArticleComponent = false;
            WEBVIEW_BY_ARTICLE_ID.put(articleIdFromUrl, new WeakReference<>(webView));
            syncAndMaybeScanOnMain(untracked);
        });
    }

    static void onArticleOverrideChanged(@Nullable String articleId, boolean showTranslated) {
        if (articleId == null || articleId.isEmpty()) return;
        WeakReference<WebView> ref = WEBVIEW_BY_ARTICLE_ID.get(articleId);
        WebView webView = ref == null ? null : ref.get();
        if (webView == null) return;
        final WebViewSession session;
        synchronized (SESSIONS) {
            session = SESSIONS.get(webView);
        }
        if (session == null) return;
        if (showTranslated) {
            session.skipped = false;
            session.lastFailedAtMs = 0L;
        }
        final long gen = session.generation.get();
        runOnMain(() -> {
            if (session.generation.get() != gen) return;
            evalJs(webView, buildShowModeJs(showTranslated), null);
            if (showTranslated) {
                scheduleScansOnMain(session);
            } else {
                stopPollingLocked(session);
            }
        });
    }

    static void onReaderResumed() {
        final List<WebViewSession> snapshot = new ArrayList<>();
        synchronized (SESSIONS) {
            snapshot.addAll(SESSIONS.values());
        }
        runOnMain(() -> {
            for (WebViewSession session : snapshot) {
                WebView webView = session.webViewRef.get();
                if (webView == null || !session.boundToArticleComponent) continue;
                if (webView.isAttachedToWindow() || webView == activeWebViewRef.get()) {
                    syncAndMaybeScanOnMain(session);
                }
            }
        });
    }

    static void onReaderPaused() {
        final List<WebViewSession> snapshot = new ArrayList<>();
        synchronized (SESSIONS) {
            snapshot.addAll(SESSIONS.values());
        }
        runOnMain(() -> {
            for (WebViewSession session : snapshot) {
                if (session.boundToArticleComponent) {
                    stopPollingLocked(session);
                }
            }
        });
    }

    static void clearStates() {
        final List<WebViewSession> snapshot = new ArrayList<>();
        synchronized (SESSIONS) {
            snapshot.addAll(SESSIONS.values());
        }
        for (WebViewSession session : snapshot) {
            session.generation.incrementAndGet();
            session.skipped = false;
            session.activeJobs.set(0);
            session.lastSeenDomRev = -1L;
            session.lastFailedAtMs = 0L;
            session.lastLanguageKey = null;
            session.lastDetectedSource = null;
        }
        runOnMain(() -> {
            for (WebViewSession session : snapshot) {
                cancelSessionRunnablesLocked(session);
                WebView webView = session.webViewRef.get();
                if (webView != null) {
                    evalJs(webView, buildResetJs(), null);
                    if (session.boundToArticleComponent && !ArticleTranslator.RESUMED_READER_COMPONENTS.isEmpty()) {
                        syncAndMaybeScanOnMain(session);
                    }
                }
            }
        });
    }

    static void onOverridesCleared() {
        onReaderResumed();
    }

    private static WebViewSession getOrCreateSession(WebView webView) {
        synchronized (SESSIONS) {
            WebViewSession existing = SESSIONS.get(webView);
            if (existing != null) return existing;
            WebViewSession created = new WebViewSession(webView);
            SESSIONS.put(webView, created);
            return created;
        }
    }

    private static void syncAndMaybeScanOnMain(WebViewSession session) {
        WebView webView = session.webViewRef.get();
        if (webView == null) return;
        String articleId = session.articleId;
        boolean shouldTranslate = session.boundToArticleComponent
                ? ArticleTranslator.shouldTranslateArticle(articleId)
                : ArticleTranslator.articleAutoTranslateEnabled();
        if (!shouldTranslate) {
            stopPollingLocked(session);
            evalJs(webView, buildShowModeJs(false), null);
            if (session.boundToArticleComponent && articleId != null) {
                ArticleTranslator.updateToggleChipState(articleId, false, false, false);
            }
            return;
        }

        TranslationProvider provider = PostTranslator.inlineTextProvider();
        String target = PostTranslator.resolveTargetLanguage();
        String langKey = languageKey(provider, target);
        if (session.lastLanguageKey != null && !session.lastLanguageKey.equals(langKey)) {
            session.generation.incrementAndGet();
            session.skipped = false;
            session.activeJobs.set(0);
            session.lastSeenDomRev = -1L;
            session.lastFailedAtMs = 0L;
            session.lastDetectedSource = null;
        }
        session.lastLanguageKey = langKey;

        if (session.skipped) {
            if (session.boundToArticleComponent && articleId != null) {
                ArticleTranslator.updateToggleChipState(articleId, false, false, true);
            }
            return;
        }

        evalJs(webView, buildShowModeJs(true), null);
        scheduleScansOnMain(session);
    }

    private static void scheduleScansOnMain(WebViewSession session) {
        cancelScanRunnablesLocked(session);
        Handler handler = ArticleTranslator.mainHandler();
        final long gen = session.generation.get();
        for (long delayMs : SCAN_DELAYS_MS) {
            Runnable task = () -> {
                if (session.generation.get() != gen) return;
                triggerDomScanOnMain(session, gen);
            };
            session.scheduledScans.add(task);
            if (delayMs == 0L) {
                task.run();
            } else {
                handler.postDelayed(task, delayMs);
            }
        }
        ensurePollingOnMain(session, gen);
    }

    private static void ensurePollingOnMain(WebViewSession session, long gen) {
        stopPollingLocked(session);
        if (session.skipped) return;
        final Handler handler = ArticleTranslator.mainHandler();
        final int[] idleCount = {0};
        Runnable[] holder = new Runnable[1];
        holder[0] = () -> {
            if (session.generation.get() != gen || session.skipped) return;
            WebView webView = session.webViewRef.get();
            if (webView == null) return;
            if (session.boundToArticleComponent && ArticleTranslator.RESUMED_READER_COMPONENTS.isEmpty()) {
                return;
            }
            if (!session.boundToArticleComponent && idleCount[0] >= 16) {
                return;
            }
            if (idleCount[0] >= MAX_IDLE_POLLS) return;
            boolean shouldTranslate = session.boundToArticleComponent
                    ? ArticleTranslator.shouldTranslateArticle(session.articleId)
                    : ArticleTranslator.articleAutoTranslateEnabled();
            if (!shouldTranslate) return;

            evalJs(webView, buildPollRevJs(), raw -> {
                if (session.generation.get() != gen || session.skipped) return;
                long rev = parseRevNumber(raw);
                if (rev >= 0L && rev != session.lastSeenDomRev) {
                    idleCount[0] = 0;
                    triggerDomScanOnMain(session, gen);
                } else {
                    idleCount[0]++;
                }
            });
            handler.postDelayed(holder[0], MUTATION_POLL_MS);
        };
        session.pollRunnable = holder[0];
        handler.postDelayed(holder[0], MUTATION_POLL_MS);
    }

    private static void triggerDomScanOnMain(WebViewSession session, long expectedGen) {
        if (session.generation.get() != expectedGen || session.skipped) return;
        WebView webView = session.webViewRef.get();
        if (webView == null) return;
        boolean shouldTranslate = session.boundToArticleComponent
                ? ArticleTranslator.shouldTranslateArticle(session.articleId)
                : ArticleTranslator.articleAutoTranslateEnabled();
        if (!shouldTranslate) return;

        if (session.lastFailedAtMs > 0L
                && System.currentTimeMillis() - session.lastFailedAtMs < ArticleTranslator.RETRY_TTL_MS) {
            return;
        }

        String script = buildScanAndExtractJs(expectedGen, session.boundToArticleComponent, MAX_DOM_SEGMENTS);
        evalJs(webView, script, raw -> {
            if (session.generation.get() != expectedGen || session.skipped) return;
            ScanResult scan = parseScanResult(raw);
            if (scan == null || !"OK".equals(scan.status)) return;
            session.lastSeenDomRev = scan.rev;
            if (scan.items.isEmpty()) {
                if (session.boundToArticleComponent && session.articleId != null && session.activeJobs.get() == 0) {
                    ArticleTranslator.updateToggleChipState(
                            session.articleId,
                            ArticleTranslator.shouldTranslateArticle(session.articleId),
                            false,
                            false
                    );
                }
                return;
            }
            submitDomTranslation(session, expectedGen, scan.items);
        });
    }

    private static void submitDomTranslation(
            WebViewSession session,
            long expectedGen,
            List<DomSegment> items
    ) {
        final TranslationProvider provider = PostTranslator.inlineTextProvider();
        final String target = PostTranslator.resolveTargetLanguage();
        final String langKey = languageKey(provider, target);
        session.lastLanguageKey = langKey;
        session.activeJobs.incrementAndGet();
        if (session.boundToArticleComponent && session.articleId != null) {
            ArticleTranslator.updateToggleChipState(session.articleId, true, true, false);
        }

        Runnable task = () -> {
            boolean keepScanning = false;
            try {
                if (session.generation.get() != expectedGen || session.skipped) return;
                Set<String> excluded = TranslatorConfig.shared().excludedLanguages();
                ActiveCheck activeCheck = () -> session.generation.get() == expectedGen
                        && session.webViewRef.get() != null
                        && (session.boundToArticleComponent
                                ? ArticleTranslator.shouldTranslateArticle(session.articleId)
                                : ArticleTranslator.articleAutoTranslateEnabled());

                TranslateOutcome outcome = translateItemsSync(
                        items,
                        provider,
                        target,
                        excluded,
                        session.lastDetectedSource,
                        activeCheck,
                        batch -> {
                            WebView wv = session.webViewRef.get();
                            if (wv == null || !activeCheck.isActive()) return;
                            String js = buildApplyJs(expectedGen, batch);
                            runOnMain(() -> {
                                if (!activeCheck.isActive()) return;
                                evalJs(wv, js, null);
                            });
                        }
                );

                if (session.generation.get() != expectedGen) return;
                if (outcome.detectedSourceLanguage != null) {
                    session.lastDetectedSource = outcome.detectedSourceLanguage;
                }
                if (outcome.skipped) {
                    boolean substantialBody = totalCodePoints(items) >= MIN_CODE_POINTS_TO_LATCH_SKIP;
                    if (substantialBody) {
                        session.skipped = true;
                    }
                    clearPendingOnWebView(session, expectedGen, items);
                    if (substantialBody && session.boundToArticleComponent && session.articleId != null) {
                        ArticleTranslator.updateToggleChipState(session.articleId, false, false, true);
                    }
                    return;
                }

                if (items.size() >= MAX_DOM_SEGMENTS && activeCheck.isActive()) {
                    keepScanning = true;
                }
            } catch (Exception exception) {
                session.lastFailedAtMs = System.currentTimeMillis();
                clearPendingOnWebView(session, expectedGen, items);
                NewXLogger.printException(() -> "NewX article WebView translation failed", exception);
            } finally {
                int remaining = session.activeJobs.decrementAndGet();
                if (remaining < 0) {
                    session.activeJobs.set(0);
                    remaining = 0;
                }
                if (session.generation.get() == expectedGen
                        && !session.skipped
                        && session.boundToArticleComponent
                        && session.articleId != null) {
                    boolean showing = ArticleTranslator.shouldTranslateArticle(session.articleId);
                    ArticleTranslator.updateToggleChipState(
                            session.articleId, showing, showing && remaining > 0, false
                    );
                }
            }
            if (keepScanning) {
                runOnMain(() -> triggerDomScanOnMain(session, expectedGen));
            }
        };

        try {
            ArticleTranslator.EXECUTOR.execute(task);
        } catch (RejectedExecutionException exception) {
            session.activeJobs.decrementAndGet();
            clearPendingOnWebView(session, expectedGen, items);
        }
    }

    private static int totalCodePoints(List<DomSegment> items) {
        int total = 0;
        for (DomSegment seg : items) {
            if (seg != null && seg.text != null) {
                total += seg.text.codePointCount(0, seg.text.length());
            }
        }
        return total;
    }

    private static void clearPendingOnWebView(
            WebViewSession session,
            long expectedGen,
            List<DomSegment> items
    ) {
        WebView wv = session.webViewRef.get();
        if (wv == null || items.isEmpty()) return;
        List<String> ids = new ArrayList<>(items.size());
        for (DomSegment seg : items) {
            ids.add(seg.id);
        }
        String js = buildClearPendingJs(expectedGen, ids);
        runOnMain(() -> evalJs(wv, js, null));
    }

    static TranslateOutcome translateItemsSync(
            List<DomSegment> rawItems,
            TranslationProvider initialProvider,
            String targetLanguage,
            Set<String> excludedLanguages,
            @Nullable String knownSourceLanguage,
            ActiveCheck activeCheck,
            BatchApplyCallback applyCallback
    ) throws IOException {
        if (rawItems == null || rawItems.isEmpty() || !activeCheck.isActive()) {
            return new TranslateOutcome(knownSourceLanguage, false);
        }

        List<DomSegment> items = new ArrayList<>(rawItems.size());
        List<String> texts = new ArrayList<>(rawItems.size());
        for (DomSegment seg : rawItems) {
            if (seg == null || isSkippableWebText(seg.text)) continue;
            items.add(seg);
            texts.add(seg.text);
        }
        if (items.isEmpty()) {
            return new TranslateOutcome(knownSourceLanguage, false);
        }

        long startEpoch = TranslationCache.currentEpoch();
        String[] translated = new String[items.size()];
        TranslationProvider activeProvider = initialProvider;
        String detectedSource = knownSourceLanguage;

        if (detectedSource == null) {
            int probeIndex = selectLongestIndex(texts, -1);
            String probeText = texts.get(probeIndex);
            PostTranslator.ProviderTextResult probeResult = PostTranslator.translateTextCachedWithFallback(
                    activeProvider,
                    probeText,
                    null,
                    targetLanguage
            );
            if (!activeCheck.isActive()) {
                return new TranslateOutcome(null, false);
            }
            activeProvider = probeResult.provider;
            detectedSource = probeResult.result.sourceLanguage;
            String probeTranslation = probeResult.result.text;

            if (ArticleTranslator.isSkippedSourceLanguage(detectedSource, targetLanguage, excludedLanguages)) {
                return new TranslateOutcome(detectedSource, true);
            }
            if (detectedSource == null && ArticleTranslator.normalizedEquals(probeText, probeTranslation)) {
                int secondIndex = selectLongestIndex(texts, probeIndex);
                if (secondIndex < 0) {
                    return new TranslateOutcome(null, true);
                }
                PostTranslator.ProviderTextResult secondResult = PostTranslator.translateTextCachedWithFallback(
                        activeProvider,
                        texts.get(secondIndex),
                        null,
                        targetLanguage
                );
                if (!activeCheck.isActive()) {
                    return new TranslateOutcome(null, false);
                }
                activeProvider = secondResult.provider;
                String secondSource = secondResult.result.sourceLanguage;
                if (ArticleTranslator.isSkippedSourceLanguage(secondSource, targetLanguage, excludedLanguages)
                        || (secondSource == null
                        && ArticleTranslator.normalizedEquals(texts.get(secondIndex), secondResult.result.text))) {
                    return new TranslateOutcome(secondSource, true);
                }
                detectedSource = secondSource;
                translated[probeIndex] = probeTranslation;
                translated[secondIndex] = secondResult.result.text;
            } else {
                translated[probeIndex] = probeTranslation;
            }
        }

        final String sourceHint = detectedSource;
        List<TranslationProvider> fallbacks = PostTranslator.fallbackProvidersFor(activeProvider);
        for (int i = 0; i < texts.size(); i++) {
            if (translated[i] != null) continue;
            TranslationCache.CachedHit cached = TranslationCache.getWithFallbacks(
                    activeProvider,
                    fallbacks,
                    sourceHint,
                    targetLanguage,
                    texts.get(i)
            );
            if (cached != null) {
                translated[i] = cached.result.text;
            }
        }

        // Apply any probe / cached segments immediately before waiting on remaining batches.
        Map<String, String> readyBatch = new LinkedHashMap<>();
        for (int i = 0; i < items.size(); i++) {
            if (translated[i] != null) {
                readyBatch.put(items.get(i).id, translated[i]);
            }
        }
        if (!readyBatch.isEmpty()) {
            if (!activeCheck.isActive()) return new TranslateOutcome(sourceHint, false);
            applyCallback.apply(readyBatch);
        }

        List<List<Integer>> batches = ArticleTranslator.buildBatches(texts, translated);
        final TranslationProvider[] providerRef = {activeProvider};
        for (List<Integer> batch : batches) {
            if (!activeCheck.isActive()) return new TranslateOutcome(sourceHint, false);
            if (providerRef[0].supportsNativeBatch() && batch.size() > 1) {
                List<String> inputs = new ArrayList<>(batch.size());
                for (int idx : batch) inputs.add(texts.get(idx));
                PostTranslator.ProviderBatchResult batchResult = PostTranslator.translateBatchWithFallback(
                        providerRef[0],
                        inputs,
                        sourceHint,
                        targetLanguage
                );
                if (!activeCheck.isActive()) return new TranslateOutcome(sourceHint, false);
                if (batchResult.results != null && batchResult.results.size() == batch.size()) {
                    providerRef[0] = batchResult.provider;
                    for (int i = 0; i < batch.size(); i++) {
                        int idx = batch.get(i);
                        TranslationResult res = batchResult.results.get(i);
                        translated[idx] = res.text;
                        TranslationCache.putIfEpoch(
                                startEpoch,
                                providerRef[0],
                                sourceHint,
                                targetLanguage,
                                texts.get(idx),
                                res
                        );
                    }
                } else {
                    translateJoinedOrSingleBatch(
                            batch, texts, translated, providerRef, sourceHint, targetLanguage, startEpoch
                    );
                }
            } else {
                translateJoinedOrSingleBatch(
                        batch, texts, translated, providerRef, sourceHint, targetLanguage, startEpoch
                );
            }

            if (!activeCheck.isActive()) return new TranslateOutcome(sourceHint, false);
            Map<String, String> delta = new LinkedHashMap<>(batch.size());
            for (int idx : batch) {
                if (translated[idx] != null) {
                    delta.put(items.get(idx).id, translated[idx]);
                }
            }
            if (!delta.isEmpty()) {
                applyCallback.apply(delta);
            }
        }
        return new TranslateOutcome(sourceHint, false);
    }

    private static void translateJoinedOrSingleBatch(
            List<Integer> batch,
            List<String> texts,
            String[] translated,
            TranslationProvider[] providerRef,
            @Nullable String sourceHint,
            String targetLanguage,
            long startEpoch
    ) throws IOException {
        ArticleTranslator.translateBatchInto(
                batch,
                texts,
                translated,
                joined -> {
                    PostTranslator.ProviderTextResult r = PostTranslator.translateTextDirectWithFallback(
                            providerRef[0], joined, sourceHint, targetLanguage
                    );
                    providerRef[0] = r.provider;
                    return r.result;
                },
                single -> {
                    PostTranslator.ProviderTextResult r = PostTranslator.translateTextCachedWithFallback(
                            providerRef[0], single, sourceHint, targetLanguage
                    );
                    providerRef[0] = r.provider;
                    return r.result;
                },
                (text, result) -> TranslationCache.putIfEpoch(
                        startEpoch,
                        providerRef[0],
                        sourceHint,
                        targetLanguage,
                        text,
                        result
                )
        );
    }

    private static int selectLongestIndex(List<String> texts, int excludeIndex) {
        int bestIndex = -1;
        int bestLength = -1;
        for (int i = 0; i < texts.size(); i++) {
            if (i == excludeIndex) continue;
            String text = texts.get(i);
            int cp = text == null ? 0 : text.codePointCount(0, text.length());
            if (cp > bestLength) {
                bestLength = cp;
                bestIndex = i;
            }
        }
        return bestIndex;
    }

    static boolean isSkippableWebText(@Nullable String text) {
        if (!ArticleTranslator.isTranslatable(text)) return true;
        String trimmed = text.trim();
        if (AT_HANDLE_PATTERN.matcher(trimmed).matches()) return true;
        if (URL_PATTERN.matcher(trimmed).matches()) return true;
        return METRIC_OR_AGE_PATTERN.matcher(trimmed).matches();
    }

    @Nullable
    static String extractArticleIdFromUrl(@Nullable String url) {
        if (url == null) return null;
        String trimmed = url.trim();
        if (trimmed.isEmpty()) return null;
        try {
            URI uri = URI.create(trimmed);
            String scheme = uri.getScheme();
            if (scheme == null
                    || (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme))) {
                return null;
            }
            if (!isXOrTwitterHost(uri.getHost())) return null;
            String path = uri.getPath();
            if (path == null) return null;
            Matcher m = ARTICLE_PATH_PATTERN.matcher(path);
            return m.matches() ? m.group(1) : null;
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    static boolean isArticleUrl(@Nullable String url) {
        return extractArticleIdFromUrl(url) != null;
    }

    static boolean isXOrTwitterHost(@Nullable String host) {
        if (host == null) return false;
        String lower = host.toLowerCase(Locale.ROOT);
        return "x.com".equals(lower)
                || lower.endsWith(".x.com")
                || "twitter.com".equals(lower)
                || lower.endsWith(".twitter.com");
    }

    private static boolean isXOrTwitterUrl(@Nullable String url) {
        if (url == null) return false;
        try {
            return isXOrTwitterHost(URI.create(url.trim()).getHost());
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    private static boolean isPreloadOrBlankUrl(@Nullable String url) {
        if (url == null) return true;
        String trimmed = url.trim();
        if (trimmed.isEmpty() || "about:blank".equalsIgnoreCase(trimmed)) return true;
        return trimmed.contains("/i/webview-preload");
    }

    @Nullable
    static ScanResult parseScanResult(@Nullable String evaluateJsResult) {
        if (evaluateJsResult == null) return null;
        String trimmed = evaluateJsResult.trim();
        if (trimmed.isEmpty() || "null".equals(trimmed) || "undefined".equals(trimmed)) return null;
        try {
            Object first = new JSONTokener(trimmed).nextValue();
            JSONObject obj;
            if (first instanceof String jsonStr) {
                if (jsonStr.isEmpty()) return null;
                obj = new JSONObject(jsonStr);
            } else if (first instanceof JSONObject jsonObj) {
                obj = jsonObj;
            } else {
                return null;
            }
            String status = obj.optString("status", "");
            long rev = obj.optLong("rev", 0L);
            int total = obj.optInt("total", 0);
            JSONArray rawItems = obj.optJSONArray("items");
            List<DomSegment> items;
            if (rawItems == null || rawItems.length() == 0) {
                items = Collections.emptyList();
            } else {
                items = new ArrayList<>(rawItems.length());
                for (int i = 0; i < rawItems.length(); i++) {
                    JSONArray pair = rawItems.optJSONArray(i);
                    if (pair == null || pair.length() < 2) continue;
                    String id = pair.optString(0, "");
                    String text = pair.optString(1, "");
                    if (!id.isEmpty() && !text.isEmpty()) {
                        items.add(new DomSegment(id, text));
                    }
                }
            }
            return new ScanResult(status, rev, total, items);
        } catch (JSONException ignored) {
            return null;
        }
    }

    private static long parseRevNumber(@Nullable String evaluateJsResult) {
        if (evaluateJsResult == null) return -1L;
        String trimmed = evaluateJsResult.trim();
        if (trimmed.isEmpty() || "null".equals(trimmed) || "undefined".equals(trimmed)) return -1L;
        if (trimmed.length() >= 2 && trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
            trimmed = trimmed.substring(1, trimmed.length() - 1);
        }
        try {
            return Long.parseLong(trimmed);
        } catch (NumberFormatException ignored) {
            return -1L;
        }
    }

    static String buildScanAndExtractJs(long gen, boolean allowPreloadShell, int maxSegments) {
        return "(function(){try{"
                + "var h=(location.hostname||'').toLowerCase();"
                + "if(h!=='x.com'&&h!=='twitter.com'&&!h.endsWith('.x.com')&&!h.endsWith('.twitter.com')){"
                + "return JSON.stringify({status:'NON_X'});"
                + "}"
                + "var p=location.pathname||'';"
                + "if(!" + (allowPreloadShell ? "true" : "false") + "&&p.indexOf('/i/webview-preload')===0){"
                + "return JSON.stringify({status:'PRELOAD'});"
                + "}"
                + "var S=window.__xeArt;"
                + "if(!S){"
                + "S=window.__xeArt={"
                + "gen:0,rev:0,nextId:0,mode:'translated',mutating:false,"
                + "byId:new Map(),byNode:new WeakMap(),obs:null,"
                + "restoreAll:function(){"
                + "S.mutating=true;"
                + "S.byId.forEach(function(e){"
                + "if(e.node&&e.node.isConnected&&e.node.nodeValue!==e.origRaw){"
                + "e.node.nodeValue=e.origRaw;"
                + "}"
                + "});"
                + "S.mutating=false;"
                + "},"
                + "reset:function(){"
                + "S.restoreAll();"
                + "if(S.obs){try{S.obs.disconnect();}catch(_){}}"
                + "S.obs=null;S.byId.clear();S.byNode=new WeakMap();"
                + "S.nextId=0;S.gen=0;S.rev=0;S.mode='translated';"
                + "},"
                + "showOriginal:function(){S.mode='original';S.restoreAll();},"
                + "showTranslated:function(){"
                + "S.mode='translated';S.mutating=true;"
                + "S.byId.forEach(function(e){"
                + "if(e.translatedRaw!=null&&e.node&&e.node.isConnected&&e.node.nodeValue!==e.translatedRaw){"
                + "e.node.nodeValue=e.translatedRaw;"
                + "}"
                + "});"
                + "S.mutating=false;"
                + "},"
                + "apply:function(expectedGen,map){"
                + "if(S.gen!==expectedGen||!map)return;"
                + "S.mutating=true;"
                + "var keys=Object.keys(map);"
                + "for(var i=0;i<keys.length;i++){"
                + "var id=keys[i],e=S.byId.get(id);"
                + "if(!e)continue;"
                + "e.translatedRaw=e.lead+map[id]+e.trail;"
                + "e.pending=false;"
                + "if(S.mode==='translated'&&e.node&&e.node.isConnected){"
                + "var cur=e.node.nodeValue;"
                + "if(cur===e.origRaw||cur===e.translatedRaw){e.node.nodeValue=e.translatedRaw;}"
                + "}"
                + "}"
                + "S.mutating=false;"
                + "},"
                + "clearPending:function(expectedGen,ids){"
                + "if(S.gen!==expectedGen||!ids)return;"
                + "for(var i=0;i<ids.length;i++){var e=S.byId.get(ids[i]);if(e)e.pending=false;}"
                + "},"
                + "pollRev:function(){return String(S.rev);},"
                + "scan:function(expectedGen,maxSeg){"
                + "if(S.gen!==expectedGen){"
                + "S.restoreAll();S.byId.clear();S.byNode=new WeakMap();"
                + "S.nextId=0;S.gen=expectedGen;S.mode='translated';"
                + "}"
                + "var body=document.body;"
                + "if(!body)return JSON.stringify({status:'NO_BODY'});"
                + "if(!S.obs&&typeof MutationObserver!=='undefined'){"
                + "S.obs=new MutationObserver(function(){if(!S.mutating)S.rev++;});"
                + "S.obs.observe(body,{childList:true,subtree:true,characterData:true});"
                + "}"
                + "S.byId.forEach(function(e,id){if(!e.node||!e.node.isConnected)S.byId.delete(id);});"
                + "var root=document.querySelector('main')||document.querySelector('article')||body;"
                + "if(root!==body&&((root.innerText||root.textContent||'').trim().length<10)){root=body;}"
                + "var skipTags={SCRIPT:1,STYLE:1,NOSCRIPT:1,TEMPLATE:1,TEXTAREA:1,INPUT:1,SELECT:1,OPTION:1,SVG:1,CODE:1,PRE:1,KBD:1,SAMP:1,MATH:1};"
                + "var hasLetter;"
                + "try{var lRe=new RegExp('\\\\p{L}','u');hasLetter=function(s){return lRe.test(s);};}"
                + "catch(_){hasLetter=function(s){return /[A-Za-z\\u00C0-\\u024F\\u0370-\\u1FFF\\u2C00-\\uD7AF\\uF900-\\uFFFF]/.test(s);};}"
                + "function isSkipEl(el){"
                + "while(el&&el!==root){"
                + "if(skipTags[el.tagName])return true;"
                + "if(el.isContentEditable)return true;"
                + "if(el.hasAttribute&&(el.hasAttribute('hidden')||el.getAttribute('aria-hidden')==='true'||el.getAttribute('data-testid')==='User-Name'))return true;"
                + "el=el.parentElement;"
                + "}"
                + "return false;"
                + "}"
                + "function isSkipText(c){"
                + "if(!c||!hasLetter(c))return true;"
                + "if(/^@[A-Za-z0-9_.]+$/.test(c))return true;"
                + "if(/^https?:\\/\\/\\S+$/i.test(c))return true;"
                + "if(/^\\d+(?:\\.\\d+)?\\s*[smhdwykmb]$/i.test(c))return true;"
                + "return false;"
                + "}"
                + "var tw=document.createTreeWalker(root,NodeFilter.SHOW_TEXT,null,false);"
                + "var items=[],node;"
                + "while((node=tw.nextNode())){"
                + "var parent=node.parentElement;"
                + "if(!parent||isSkipEl(parent))continue;"
                + "var raw=node.nodeValue||'';"
                + "var core=raw.trim();"
                + "if(!core)continue;"
                + "var start=raw.indexOf(core);"
                + "var lead=start>0?raw.slice(0,start):'';"
                + "var trail=raw.slice(start+core.length);"
                + "var entry=S.byNode.get(node);"
                + "if(entry){"
                + "if(raw!==entry.origRaw&&raw!==entry.translatedRaw){"
                + "if(isSkipText(core)){S.byId.delete(entry.id);S.byNode.delete(node);continue;}"
                + "entry.origRaw=raw;entry.lead=lead;entry.core=core;entry.trail=trail;"
                + "entry.translatedRaw=null;entry.pending=false;"
                + "if(!S.byId.has(entry.id))S.byId.set(entry.id,entry);"
                + "}else{"
                + "if(!S.byId.has(entry.id))S.byId.set(entry.id,entry);"
                + "if(entry.translatedRaw!=null){"
                + "if(S.mode==='translated'&&raw!==entry.translatedRaw){"
                + "S.mutating=true;node.nodeValue=entry.translatedRaw;S.mutating=false;"
                + "}"
                + "continue;"
                + "}"
                + "if(entry.pending)continue;"
                + "}"
                + "}else{"
                + "if(isSkipText(core))continue;"
                + "var id=String(++S.nextId);"
                + "entry={id:id,node:node,origRaw:raw,lead:lead,core:core,trail:trail,translatedRaw:null,pending:false};"
                + "S.byNode.set(node,entry);S.byId.set(id,entry);"
                + "}"
                + "if(items.length<maxSeg){entry.pending=true;items.push([entry.id,entry.core]);}"
                + "}"
                + "return JSON.stringify({status:'OK',rev:S.rev,total:S.byId.size,items:items});"
                + "}"
                + "};"
                + "}"
                + "return S.scan(" + gen + "," + maxSegments + ");"
                + "}catch(err){return JSON.stringify({status:'ERR'});}"
                + "})();";
    }

    static String buildApplyJs(long gen, Map<String, String> translatedById) {
        StringBuilder sb = new StringBuilder(128);
        sb.append("window.__xeArt&&window.__xeArt.apply(").append(gen).append(",{");
        boolean first = true;
        for (Map.Entry<String, String> entry : translatedById.entrySet()) {
            if (!first) sb.append(',');
            first = false;
            appendJsString(sb, entry.getKey());
            sb.append(':');
            appendJsString(sb, entry.getValue());
        }
        sb.append("});");
        return sb.toString();
    }

    static String buildClearPendingJs(long gen, List<String> ids) {
        StringBuilder sb = new StringBuilder(64);
        sb.append("window.__xeArt&&window.__xeArt.clearPending(").append(gen).append(",[");
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) sb.append(',');
            appendJsString(sb, ids.get(i));
        }
        sb.append("]);");
        return sb.toString();
    }

    static String buildResetJs() {
        return "window.__xeArt&&window.__xeArt.reset();";
    }

    static String buildShowModeJs(boolean translated) {
        return translated
                ? "window.__xeArt&&window.__xeArt.showTranslated();"
                : "window.__xeArt&&window.__xeArt.showOriginal();";
    }

    static String buildPollRevJs() {
        return "window.__xeArt?window.__xeArt.pollRev():'-1';";
    }

    private static void appendJsString(StringBuilder sb, @Nullable String value) {
        sb.append('"');
        if (value != null) {
            for (int i = 0; i < value.length(); i++) {
                char c = value.charAt(i);
                switch (c) {
                    case '"' -> sb.append("\\\"");
                    case '\\' -> sb.append("\\\\");
                    case '\n' -> sb.append("\\n");
                    case '\r' -> sb.append("\\r");
                    case '\t' -> sb.append("\\t");
                    case '\b' -> sb.append("\\b");
                    case '\f' -> sb.append("\\f");
                    case '/' -> {
                        if (i > 0 && value.charAt(i - 1) == '<') {
                            sb.append("\\/");
                        } else {
                            sb.append('/');
                        }
                    }
                    case '\u2028' -> sb.append("\\u2028");
                    case '\u2029' -> sb.append("\\u2029");
                    default -> {
                        if (c < 0x20) {
                            sb.append(String.format(Locale.ROOT, "\\u%04x", (int) c));
                        } else {
                            sb.append(c);
                        }
                    }
                }
            }
        }
        sb.append('"');
    }

    private static String languageKey(TranslationProvider provider, String targetLanguage) {
        return provider.id() + "|" + provider.displayName() + "|" + targetLanguage;
    }

    private static void runOnMain(Runnable action) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action.run();
        } else {
            ArticleTranslator.mainHandler().post(action);
        }
    }

    private static void evalJs(
            WebView webView,
            String script,
            @Nullable android.webkit.ValueCallback<String> callback
    ) {
        try {
            webView.evaluateJavascript(script, callback);
        } catch (RuntimeException | LinkageError ignored) {
        }
    }

    private static void cancelSessionRunnablesLocked(WebViewSession session) {
        cancelScanRunnablesLocked(session);
        stopPollingLocked(session);
    }

    private static void cancelScanRunnablesLocked(WebViewSession session) {
        Handler handler = ArticleTranslator.mainHandler();
        for (Runnable r : session.scheduledScans) {
            handler.removeCallbacks(r);
        }
        session.scheduledScans.clear();
    }

    private static void stopPollingLocked(WebViewSession session) {
        Runnable poll = session.pollRunnable;
        if (poll != null) {
            ArticleTranslator.mainHandler().removeCallbacks(poll);
            session.pollRunnable = null;
        }
    }

    @FunctionalInterface
    interface ActiveCheck {
        boolean isActive();
    }

    @FunctionalInterface
    interface BatchApplyCallback {
        void apply(Map<String, String> translatedById);
    }

    static final class DomSegment {
        final String id;
        final String text;

        DomSegment(String id, String text) {
            this.id = id;
            this.text = text;
        }
    }

    static final class ScanResult {
        final String status;
        final long rev;
        final int total;
        final List<DomSegment> items;

        ScanResult(String status, long rev, int total, List<DomSegment> items) {
            this.status = status;
            this.rev = rev;
            this.total = total;
            this.items = items;
        }
    }

    static final class TranslateOutcome {
        @Nullable
        final String detectedSourceLanguage;
        final boolean skipped;

        TranslateOutcome(@Nullable String detectedSourceLanguage, boolean skipped) {
            this.detectedSourceLanguage = detectedSourceLanguage;
            this.skipped = skipped;
        }
    }

    private static final class WebViewSession {
        final WeakReference<WebView> webViewRef;
        final AtomicLong generation = new AtomicLong(1L);
        final AtomicInteger activeJobs = new AtomicInteger(0);
        final List<Runnable> scheduledScans = new ArrayList<>();
        volatile String articleId;
        volatile boolean boundToArticleComponent;
        volatile boolean skipped;
        volatile long lastSeenDomRev = -1L;
        volatile long lastFailedAtMs;
        volatile String lastLanguageKey;
        volatile String lastDetectedSource;
        volatile Runnable pollRunnable;

        WebViewSession(WebView webView) {
            this.webViewRef = new WeakReference<>(webView);
        }
    }
}
