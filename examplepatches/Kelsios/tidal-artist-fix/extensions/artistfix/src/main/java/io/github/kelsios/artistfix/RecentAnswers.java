package io.github.kelsios.artistfix;

import java.util.Iterator;
import java.util.LinkedHashMap;

/** Answers of the last half hour, up to a certain size, by address. Pure Java. */
final class RecentAnswers {

    private static final long KEEP_MS = 30L * 60_000L;

    private static final class Answer {
        final String body;
        final long atMs;

        Answer(String body, long atMs) {
            this.body = body;
            this.atMs = atMs;
        }
    }

    private final int mostChars;
    /** Oldest first. */
    private final LinkedHashMap<String, Answer> answers = new LinkedHashMap<>();

    RecentAnswers(int mostChars) {
        this.mostChars = mostChars;
    }

    /** @return null when there is none */
    synchronized String get(String url, long nowMs) {
        Answer answer = answers.get(url);
        return answer == null || ArtistBook.age(nowMs, answer.atMs) > KEEP_MS ? null : answer.body;
    }

    synchronized void put(String url, String body, long nowMs) {
        answers.remove(url);
        answers.put(url, new Answer(body, nowMs));
        int chars = 0;
        for (Answer answer : answers.values()) {
            chars += answer.body.length();
        }
        Iterator<Answer> oldest = answers.values().iterator();
        while (oldest.hasNext()) {
            Answer answer = oldest.next();
            if (chars <= mostChars && ArtistBook.age(nowMs, answer.atMs) <= KEEP_MS) {
                break;
            }
            chars -= answer.body.length();
            oldest.remove();
        }
    }

    synchronized void clear() {
        answers.clear();
    }
}
