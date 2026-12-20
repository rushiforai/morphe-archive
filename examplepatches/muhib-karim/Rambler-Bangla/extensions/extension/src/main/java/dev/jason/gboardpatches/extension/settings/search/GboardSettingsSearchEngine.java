package dev.jason.gboardpatches.extension.settings.search;

import android.content.Context;
import java.util.*;
import dev.jason.gboardpatches.extension.settings.*;

public final class GboardSettingsSearchEngine {
    private static final String ENGLISH = "en", BREADCRUMB_SEPARATOR = " › ";
    private static final double ENGLISH_WEIGHT = 0.9;
    private static final int PAGE_BONUS = 20, STRONG_TERM_SCORE = (int) Math.round(GboardSettingsSearchMatcher.SUBSTRING * ENGLISH_WEIGHT);
    private final List<Candidate> candidates;
    private GboardSettingsSearchEngine(List<Candidate> candidates) { this.candidates = candidates; }

    public static final class Result {
        private final GboardSettingsSearchIndex.Entry entry; private final List<GboardPatchesSettingsContract.Feature> featurePath;
        private final String title, breadcrumb, englishMatch;
        Result(Candidate c, String em) { entry = c.entry; featurePath = c.featurePath; title = c.title; breadcrumb = c.breadcrumb; englishMatch = em; }
        public GboardSettingsSearchIndex.Entry getEntry() { return entry; }
        public List<GboardPatchesSettingsContract.Feature> getFeaturePath() { return featurePath; }
        public String getTitle() { return title; }
        public String getBreadcrumb() { return breadcrumb; }
        public String getEnglishMatch() { return englishMatch; }
    }

    static final class Candidate {
        final GboardSettingsSearchIndex.Entry entry; final List<GboardPatchesSettingsContract.Feature> featurePath;
        final String title, breadcrumb, englishTitle, englishSummary; final int order;
        final GboardSettingsSearchMatcher.Text titleText, summaryText, englishTitleText, englishSummaryText;
        Candidate(GboardSettingsSearchIndex.Entry e, List<GboardPatchesSettingsContract.Feature> fp,
                String t, String s, String et, String es, String bc, int ord) {
            entry = e; featurePath = fp; title = t; breadcrumb = bc; order = ord;
            titleText = GboardSettingsSearchMatcher.prepare(t); summaryText = GboardSettingsSearchMatcher.prepare(s);
            englishTitle = et; englishSummary = es;
            englishTitleText = et == null ? null : GboardSettingsSearchMatcher.prepare(et);
            englishSummaryText = es == null ? null : GboardSettingsSearchMatcher.prepare(es);
        }
    }

    public static GboardSettingsSearchEngine create(Context ctx, List<GboardPatchesSettingsContract.Feature> roots) {
        boolean enMatch = !ENGLISH.equals(GboardSettingsText.languageTag(ctx));
        var resolver = new GboardSettingsSearchIndex.PathResolver(ctx, roots);
        var entries = GboardSettingsSearchIndex.entries(); List<Candidate> list = new ArrayList<>(entries.size());
        for (int i = 0; i < entries.size(); i++) {
            var e = entries.get(i); var path = resolver.resolve(e.getPath()); if (path == null) continue;
            String title = string(ctx, e.getTitleRes()); if (title.isEmpty()) continue;
            int sr = e.getSummaryRes();
            list.add(new Candidate(e, path, title, sr == 0 ? "" : string(ctx, sr),
                    enMatch ? GboardSettingsText.getInLanguage(e.getTitleRes(), ENGLISH) : null,
                    enMatch && sr != 0 ? GboardSettingsText.getInLanguage(sr, ENGLISH) : null, breadcrumb(path, e.isPage()), i));
        }
        return new GboardSettingsSearchEngine(Collections.unmodifiableList(list));
    }

    public List<Result> search(String query, int limit) {
        List<String> terms = GboardSettingsSearchMatcher.terms(query); if (terms.isEmpty()) return Collections.emptyList();
        List<Scored> scored = new ArrayList<>(); boolean anyStrong = false;
        for (Candidate c : candidates) { Scored m = score(c, terms); if (m != null) { scored.add(m); anyStrong |= m.strong; } }
        if (anyStrong) {
            List<Scored> strong = new ArrayList<>(scored.size()); for (Scored m : scored) if (m.strong) strong.add(m); scored = strong;
        }
        Collections.sort(scored, (a, b) -> a.score != b.score ? Integer.compare(b.score, a.score) : Integer.compare(a.candidate.order, b.candidate.order));
        List<Scored> kept = new ArrayList<>(scored.subList(0, Math.min(limit, scored.size())));
        Collections.sort(kept, (a, b) -> Integer.compare(a.candidate.order, b.candidate.order));
        List<Result> results = new ArrayList<>(kept.size()); for (Scored m : kept) results.add(new Result(m.candidate, m.englishMatch));
        return Collections.unmodifiableList(results);
    }

    private static final class Scored {
        final Candidate candidate; final int score; final String englishMatch; final boolean strong;
        Scored(Candidate c, int sc, String em, boolean st) { candidate = c; score = sc; englishMatch = em; strong = st; }
    }

    private static Scored score(Candidate c, List<String> terms) {
        int total = 0; String englishMatch = null; boolean strong = true;
        for (String term : terms) {
            int cur = Math.max(GboardSettingsSearchMatcher.scoreTitle(term, c.titleText), GboardSettingsSearchMatcher.scoreSummary(term, c.summaryText));
            int enT = (int) Math.round(GboardSettingsSearchMatcher.scoreTitle(term, c.englishTitleText) * ENGLISH_WEIGHT);
            int enS = (int) Math.round(GboardSettingsSearchMatcher.scoreSummary(term, c.englishSummaryText) * ENGLISH_WEIGHT);
            int best = Math.max(cur, Math.max(enT, enS)); if (best == 0) return null;
            if (best > cur && englishMatch == null) englishMatch = enT >= enS ? c.englishTitle : c.englishSummary;
            strong &= best >= STRONG_TERM_SCORE; total += best;
        }
        return new Scored(c, c.entry.isPage() ? total + PAGE_BONUS : total, englishMatch, strong);
    }

    private static String breadcrumb(List<GboardPatchesSettingsContract.Feature> fp, boolean page) {
        int n = page ? fp.size() - 1 : fp.size(); List<String> t = new ArrayList<>(n);
        for (int i = 0; i < n; i++) { String s = fp.get(i).getEntryTitle(); if (s != null && !s.isEmpty()) t.add(s); }
        return String.join(BREADCRUMB_SEPARATOR, t);
    }
    private static String string(Context c, int resId) {
        try { String v = GboardSettingsText.get(c, resId); return v == null ? "" : v; } catch (Throwable ignored) { return ""; }
    }
}
