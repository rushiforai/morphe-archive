package dev.zioyre.ramblercustomendpoint.bridge;

import android.content.Context;
import android.database.Cursor;
import android.provider.UserDictionary;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * Personal dictionary words to bias recognition: Rambler Enhancements' voice dictionary when
 * installed, plus Android's system user dictionary (Gboard holds READ_USER_DICTIONARY).
 */
public final class DictionarySource {
    public static final int MAX_WORDS = 500;

    private DictionarySource() {
    }

    public static List<String> read(Context context) {
        LinkedHashSet<String> words = new LinkedHashSet<>(
                RamblerEnhancementsBridge.readDictionaryWords(context));
        if (words.size() < MAX_WORDS && context != null) {
            Cursor c = null;
            try {
                c = context.getContentResolver().query(
                        UserDictionary.Words.CONTENT_URI,
                        new String[] {UserDictionary.Words.WORD},
                        null, null, UserDictionary.Words.FREQUENCY + " DESC");
                if (c != null) {
                    while (c.moveToNext() && words.size() < MAX_WORDS) {
                        String w = c.getString(0);
                        if (w != null && !w.trim().isEmpty()) {
                            words.add(w.trim());
                        }
                    }
                }
            } catch (Throwable ignored) {
                // Provider unavailable / permission denied.
            } finally {
                if (c != null) {
                    c.close();
                }
            }
        }
        return new ArrayList<>(words);
    }
}
