package io.github.kelsios.artistfix;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lets several checks share their calls to Apple, whose number is limited. The checks run side by
 * side. As soon as every one of them is waiting for an answer, questions of the same kind are put
 * together into as few calls as possible. Only one kind at a time, beginning with the check that is
 * furthest behind: until the others get their turn, more questions of their kind may have come up.
 *
 * <p>Pure Java.
 */
final class AppleBatch {

    private static final int BARCODES_PER_CALL = 25;
    /** Each one can bring 200 releases. */
    private static final int ARTISTS_PER_CALL = 6;
    /** And 200 songs, for which Apple needs longer. */
    private static final int ARTISTS_PER_SONG_CALL = 3;
    static final String SONGS = "entity=song";
    private static final String SHARED = "{\"shared\":true";
    /** For example "https://…/lookup?", "upc", "1,2,3", "&country=gr". */
    private static final Pattern QUESTION = Pattern.compile("(.*\\?)(upc|id)=([0-9,]+)(&.*)");

    private static final class Question {
        final String before;
        final String kind;
        final Set<String> values;
        final String after;
        /** How many questions the same check has had before. */
        final int step;
        String answer;
        boolean answered;

        Question(Matcher url, int step) {
            this.step = step;
            before = url.group(1);
            kind = url.group(2);
            values = new LinkedHashSet<>(java.util.Arrays.asList(url.group(3).split(",")));
            after = url.group(4);
        }

        /** Questions with the same one can be asked together. */
        String form() {
            return before + kind + after;
        }
    }

    private final Function<String, String> get;
    private final List<Question> open = new ArrayList<>();
    private final Map<Thread, Integer> steps = new IdentityHashMap<>();
    private int running;

    /**
     * @param checks how many checks take part. Each one must call {@link #leave} at its end.
     * @param get    makes a call; null on any failure
     */
    AppleBatch(int checks, Function<String, String> get) {
        running = checks;
        this.get = get;
    }

    /** True when an answer may hold releases that another check asked for. */
    static boolean isShared(String answer) {
        return answer != null && answer.startsWith(SHARED);
    }

    /** Waits until the other checks have a question, too. */
    String ask(String url) {
        Matcher parts = QUESTION.matcher(url);
        if (!parts.matches()) {
            return get.apply(url);
        }
        Question question;
        List<Question> next;
        synchronized (this) {
            int step = steps.merge(Thread.currentThread(), 1, Integer::sum);
            question = new Question(parts, step);
            open.add(question);
            next = takeIfReady();
        }
        answer(next);
        synchronized (this) {
            while (!question.answered) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    open.remove(question);
                    return null;
                }
            }
            return question.answer;
        }
    }

    /** A check has finished, so nobody has to wait for it any more. */
    void leave() {
        List<Question> next;
        synchronized (this) {
            running--;
            next = takeIfReady();
        }
        answer(next);
    }

    /** Questions that can be asked together, or none while a check is still busy. */
    private List<Question> takeIfReady() {
        List<Question> next = new ArrayList<>();
        if (open.isEmpty() || open.size() < running) {
            return next;
        }
        Question last = open.get(0);
        for (Question question : open) {
            last = question.step < last.step ? question : last;
        }
        for (Question question : open) {
            if (question.form().equals(last.form())) {
                next.add(question);
            }
        }
        open.removeAll(next);
        return next;
    }

    private void answer(List<Question> questions) {
        if (questions.isEmpty()) {
            return;
        }
        try {
            if (questions.get(0).kind.equals("upc")) {
                askBarcodes(questions);
            } else {
                askArtists(questions);
            }
        } catch (RuntimeException malformed) {
            // Whatever has no answer yet counts as failed and is tried again another time.
        } finally {
            synchronized (this) {
                for (Question question : questions) {
                    question.answered = true;
                }
                notifyAll();
            }
        }
    }

    private static List<List<String>> parts(List<Question> questions, int size) {
        Set<String> values = new LinkedHashSet<>();
        for (Question question : questions) {
            values.addAll(question.values);
        }
        List<String> all = new ArrayList<>(values);
        List<List<String>> out = new ArrayList<>();
        for (int from = 0; from < all.size(); from += size) {
            out.add(all.subList(from, Math.min(all.size(), from + size)));
        }
        return out;
    }

    private String call(Question form, List<String> values) {
        return get.apply(form.before + form.kind + "=" + String.join(",", values) + form.after);
    }

    /** Apple does not say which release belongs to which barcode, so everybody gets the whole answer. */
    private void askBarcodes(List<Question> questions) {
        List<List<String>> parts = parts(questions, BARCODES_PER_CALL);
        List<List<Object>> answers = new ArrayList<>();
        for (List<String> part : parts) {
            answers.add(ArtistAlbumMatcher.results(call(questions.get(0), part)));
        }
        for (Question question : questions) {
            List<Object> results = new ArrayList<>();
            boolean failed = false;
            boolean shared = false;
            for (int i = 0; i < parts.size(); i++) {
                if (!java.util.Collections.disjoint(parts.get(i), question.values)) {
                    failed |= answers.get(i) == null;
                    shared |= !question.values.containsAll(parts.get(i));
                    results.addAll(answers.get(i) == null ? new ArrayList<>() : answers.get(i));
                }
            }
            question.answer = failed ? null
                    : (shared ? SHARED + "," : "{") + "\"results\":" + Json.stringify(results) + "}";
        }
    }

    /** Here Apple puts each artist in front of what belongs to the artist. */
    private void askArtists(List<Question> questions) {
        Map<String, List<Object>> byArtist = new LinkedHashMap<>();
        List<List<String>> open = new ArrayList<>(parts(questions,
                questions.get(0).after.contains(SONGS) ? ARTISTS_PER_SONG_CALL : ARTISTS_PER_CALL));
        for (int i = 0; i < open.size(); i++) {
            List<String> part = open.get(i);
            List<Object> results = ArtistAlbumMatcher.results(call(questions.get(0), part));
            if (results == null) {
                // One artist with a long list must not spoil it for the others.
                for (String artist : part.size() > 1 ? part : new ArrayList<String>()) {
                    open.add(java.util.Collections.singletonList(artist));
                }
                continue;
            }
            for (String artist : part) {
                byArtist.put(artist, new ArrayList<>());
            }
            List<Object> current = null;
            for (Object o : results) {
                Map<String, Object> r = ArtistAlbumMatcher.asMap(o);
                if ("artist".equals(Json.str(r, "wrapperType", ""))) {
                    current = byArtist.get(Json.str(r, "artistId", ""));
                }
                if (current != null) {
                    current.add(o);
                }
            }
        }
        for (Question question : questions) {
            if (byArtist.keySet().containsAll(question.values)) {
                List<Object> results = new ArrayList<>();
                for (String artist : question.values) {
                    results.addAll(byArtist.get(artist));
                }
                question.answer = "{\"results\":" + Json.stringify(results) + "}";
            }
        }
    }
}
