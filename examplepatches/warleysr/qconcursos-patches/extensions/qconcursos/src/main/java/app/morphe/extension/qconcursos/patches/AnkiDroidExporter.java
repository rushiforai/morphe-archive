package app.morphe.extension.qconcursos.patches;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Exports the current QConcursos question directly to AnkiDroid using AnkiDroid's
 * ContentProvider API (FlashCardsContract: content://com.ichi2.anki.flashcards/...),
 * matching tec-tools HTML formatting and subdeck organization.
 */
public final class AnkiDroidExporter {

    private static final String TAG = "QconcursosBridge";
    private static final String ANKI_PERMISSION = "com.ichi2.anki.permission.READ_WRITE_DATABASE";
    private static final int REQ_ANKI_PERMISSION = 9401;

    private static final Uri AUTHORITY_URI = Uri.parse("content://com.ichi2.anki.flashcards");
    private static final Uri DECKS_URI = Uri.withAppendedPath(AUTHORITY_URI, "decks");
    private static final Uri MODELS_URI = Uri.withAppendedPath(AUTHORITY_URI, "models");
    private static final Uri NOTES_URI = Uri.withAppendedPath(AUTHORITY_URI, "notes");
    private static final String FIELD_SEPARATOR = "\u001f";

    private static final String DEFAULT_DECK = "TEC-Tools";
    private static final String DEFAULT_MODEL = "Básico";

    private static final String DEFAULT_FRONT_TEMPLATE =
            "<h3>{{materia}}</h3>\n"
                    + "<h4>{{assunto}}</h4>\n"
                    + "<p><strong>Questão:</strong> {{id}} ({{banca}} / {{ano}} - {{orgao}})</p>\n"
                    + "<div class=\"enunciado\">{{enunciado}}</div>\n"
                    + "<hr>\n"
                    + "<div class=\"alternativas\">{{alternativas}}</div>";

    private static final String DEFAULT_BACK_TEMPLATE =
            "<h3>Gabarito: {{gabarito}}</h3>\n"
                    + "<div class=\"gabarito-texto\">{{gabarito_texto}}</div>\n"
                    + "<hr>\n"
                    + "<p><small><a href=\"{{url}}\">Ver no QConcursos</a></small></p>";

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private AnkiDroidExporter() {
    }

    /**
     * Patched at build time if the user customizes the Anki deck option.
     */
    public static String getAnkiDeck() {
        return DEFAULT_DECK;
    }

    /**
     * Patched at build time if the user customizes the Anki model (note type) option.
     */
    public static String getAnkiModel() {
        return DEFAULT_MODEL;
    }

    /**
     * Patched at build time if the user customizes the Front template option.
     */
    public static String getFrontTemplate() {
        return DEFAULT_FRONT_TEMPLATE;
    }

    /**
     * Patched at build time if the user customizes the Back template option.
     */
    public static String getBackTemplate() {
        return DEFAULT_BACK_TEMPLATE;
    }

    public static void exportQuestion(final Activity activity, final SemanticsSnapshot.QuestionData data) {
        if (activity == null || data == null) {
            return;
        }

        // Check AnkiDroid READ_WRITE_DATABASE runtime permission (API 23+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                && activity.checkSelfPermission(ANKI_PERMISSION) != PackageManager.PERMISSION_GRANTED) {
            try {
                activity.requestPermissions(new String[]{ANKI_PERMISSION}, REQ_ANKI_PERMISSION);
                showToast(activity, "Conceda a permissão do AnkiDroid e toque novamente em Anki.");
            } catch (Throwable t) {
                Log.e(TAG, "Failed requesting AnkiDroid permission", t);
                showToast(activity, "Erro ao solicitar permissão do AnkiDroid: " + t.getMessage());
            }
            return;
        }

        new Thread(new Runnable() {
            @Override
            public void run() {
                addNoteViaAnkiApi(activity, data);
            }
        }, "QConcursosAnkiExport").start();
    }

    private static void addNoteViaAnkiApi(Activity activity, SemanticsSnapshot.QuestionData data) {
        try {
            // 1. Apply any previously detected visual gabarito cached for this question in-session
            VisualGabaritoDetector.applyCached(data);

            // 2. Enrich with local SQLite data if the notebook was downloaded (zero network requests)
            LocalNotebookStore.enrichQuestionFromLocalDb(activity, data);

            // 3. Visually detect the green correct alternative on the rendered Flutter screen (PixelCopy)
            if (VisualGabaritoDetector.isGabaritoPending(data.gabarito)) {
                VisualGabaritoDetector.detectFromScreenSync(activity, data);
            }

            // Require official answer (question resolved) before sending to AnkiDroid
            if (VisualGabaritoDetector.isGabaritoPending(data.gabarito)) {
                if (data.isResolved) {
                    showToast(activity, "Role até a alternativa verde (gabarito) e toque em Anki novamente.");
                } else {
                    showToast(activity, "Resolva a questão antes de enviar ao AnkiDroid (gabarito pendente).");
                }
                return;
            }

            showToast(activity, "Enviando card ao AnkiDroid...");

            String front = renderTemplate(getFrontTemplate(), data);
            String back = renderTemplate(getBackTemplate(), data);
            if (front.trim().isEmpty()) {
                front = !data.enunciado.isEmpty() ? data.enunciado : ("Questão " + data.displayId);
            }
            if (back.trim().isEmpty()) {
                back = "Gabarito: " + data.gabarito;
            }

            ContentResolver resolver = activity.getContentResolver();

            // 1. Resolve or create target deck (default: "TEC-Tools")
            String baseDeck = getAnkiDeck();
            if (baseDeck == null || baseDeck.trim().isEmpty()) {
                baseDeck = DEFAULT_DECK;
            }
            String targetDeckName = baseDeck.trim();

            long deckId = findOrCreateDeck(resolver, targetDeckName);
            if (deckId < 0) {
                showToast(activity, "AnkiDroid não respondeu. Verifique se o AnkiDroid está instalado.");
                return;
            }

            // 2. Resolve model (note type)
            ModelInfo model = findModel(resolver, getAnkiModel());
            if (model == null) {
                showToast(activity, "Nenhum modelo de nota compatível encontrado no AnkiDroid.");
                return;
            }

            // 3. Build fields separated by \u001f (matching model field count)
            StringBuilder flds = new StringBuilder();
            flds.append(front).append(FIELD_SEPARATOR).append(back);
            for (int i = 2; i < model.fieldCount; i++) {
                flds.append(FIELD_SEPARATOR);
            }

            // 4. Build tags
            StringBuilder tags = new StringBuilder("qconcursos");
            appendTag(tags, data.materia);
            appendTag(tags, data.banca);
            if (data.ano != null && !data.ano.isEmpty()) {
                appendTag(tags, data.ano);
            }

            // 5. Insert note via FlashCardsContract.Note.CONTENT_URI
            ContentValues noteValues = new ContentValues();
            noteValues.put("mid", model.id);
            noteValues.put("flds", flds.toString());
            noteValues.put("tags", tags.toString());

            Uri noteUri = resolver.insert(NOTES_URI, noteValues);
            if (noteUri == null) {
                showToast(activity, "Falha ao inserir nota no AnkiDroid.");
                return;
            }

            // 6. Move card(s) of the note to targetDeckName
            moveNoteCardsToDeck(resolver, noteUri, deckId);

            Log.i(TAG, "Added note to AnkiDroid: uri=" + noteUri + " deck=" + targetDeckName);
            showToast(activity, "\u2713 Card adicionado ao AnkiDroid! [" + targetDeckName + "]");
        } catch (SecurityException se) {
            Log.e(TAG, "AnkiDroid API permission denied", se);
            showToast(activity, "Permissão do AnkiDroid negada. Conceda acesso ao banco do AnkiDroid.");
        } catch (Throwable t) {
            Log.e(TAG, "AnkiDroid API error", t);
            showToast(activity, "Erro AnkiDroid API: " + t.getMessage());
        }
    }

    private static long findOrCreateDeck(ContentResolver resolver, String deckName) {
        Cursor c = null;
        try {
            c = resolver.query(DECKS_URI, new String[]{"deck_id", "deck_name"}, null, null, null);
            if (c != null) {
                int idCol = c.getColumnIndex("deck_id");
                int nameCol = c.getColumnIndex("deck_name");
                while (c.moveToNext()) {
                    if (idCol >= 0 && nameCol >= 0) {
                        String existing = c.getString(nameCol);
                        if (existing != null && existing.equalsIgnoreCase(deckName)) {
                            return c.getLong(idCol);
                        }
                    }
                }
            }
        } finally {
            if (c != null) {
                c.close();
            }
        }

        // Create deck
        ContentValues cv = new ContentValues();
        cv.put("deck_name", deckName);
        Uri created = resolver.insert(DECKS_URI, cv);
        if (created != null) {
            try {
                return ContentUris.parseId(created);
            } catch (Throwable ignored) {
            }
        }
        return -1L;
    }

    private static final class ModelInfo {
        final long id;
        final String name;
        final int fieldCount;

        ModelInfo(long id, String name, int fieldCount) {
            this.id = id;
            this.name = name;
            this.fieldCount = fieldCount;
        }
    }

    private static ModelInfo findModel(ContentResolver resolver, String preferredName) {
        Cursor c = null;
        ModelInfo exactMatch = null;
        ModelInfo basicMatch = null;
        ModelInfo fallback = null;
        try {
            c = resolver.query(MODELS_URI, new String[]{"_id", "name", "field_names"}, null, null, null);
            if (c == null) {
                return null;
            }
            int idCol = c.getColumnIndex("_id");
            int nameCol = c.getColumnIndex("name");
            int fieldsCol = c.getColumnIndex("field_names");
            while (c.moveToNext()) {
                if (idCol < 0 || nameCol < 0) continue;
                long id = c.getLong(idCol);
                String name = c.getString(nameCol);
                String fldsStr = fieldsCol >= 0 ? c.getString(fieldsCol) : null;
                int count = (fldsStr != null && !fldsStr.isEmpty())
                        ? fldsStr.split(FIELD_SEPARATOR, -1).length
                        : 2;
                if (count < 2) continue;

                ModelInfo info = new ModelInfo(id, name != null ? name : "", count);
                if (preferredName != null && info.name.equalsIgnoreCase(preferredName.trim())) {
                    exactMatch = info;
                    break;
                }
                String lower = info.name.toLowerCase(Locale.ROOT);
                if (basicMatch == null && (lower.equals("básico") || lower.equals("basico") || lower.equals("basic"))) {
                    basicMatch = info;
                }
                if (fallback == null) {
                    fallback = info;
                }
            }
        } finally {
            if (c != null) {
                c.close();
            }
        }
        if (exactMatch != null) return exactMatch;
        if (basicMatch != null) return basicMatch;
        return fallback;
    }

    private static void moveNoteCardsToDeck(ContentResolver resolver, Uri noteUri, long deckId) {
        Uri cardsUri = Uri.withAppendedPath(noteUri, "cards");
        ContentValues cv = new ContentValues();
        cv.put("deck_id", deckId);
        Cursor c = null;
        boolean updatedAny = false;
        try {
            c = resolver.query(cardsUri, new String[]{"card_ord"}, null, null, null);
            if (c != null) {
                int ordCol = c.getColumnIndex("card_ord");
                while (c.moveToNext()) {
                    int ord = ordCol >= 0 ? c.getInt(ordCol) : 0;
                    Uri cardUri = Uri.withAppendedPath(cardsUri, String.valueOf(ord));
                    resolver.update(cardUri, cv, null, null);
                    updatedAny = true;
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) {
                c.close();
            }
        }
        if (!updatedAny) {
            try {
                resolver.update(Uri.withAppendedPath(cardsUri, "0"), cv, null, null);
            } catch (Throwable ignored) {
            }
        }
    }

    private static String renderTemplate(String template, SemanticsSnapshot.QuestionData q) {
        if (template == null) {
            return "";
        }
        Map<String, String> vars = new LinkedHashMap<>();
        vars.put("id", nonNull(q.displayId));
        vars.put("materia", nonNull(q.materia));
        vars.put("assunto", nonNull(q.assunto));
        vars.put("banca", q.banca != null && !q.banca.isEmpty() ? q.banca : "QConcursos");
        vars.put("ano", nonNull(q.ano));
        vars.put("orgao", nonNull(q.orgao));
        vars.put("enunciado", nonNull(q.enunciado));
        vars.put("alternativas", nonNull(q.alternativasHtml));
        vars.put("alternativas_completas", nonNull(q.alternativasCompletas));
        vars.put("gabarito", nonNull(q.gabarito));
        vars.put("gabarito_texto", nonNull(q.gabaritoTexto));
        vars.put("url", nonNull(q.url));

        String out = template;
        for (Map.Entry<String, String> entry : vars.entrySet()) {
            out = replaceIgnoreCase(out, "{{" + entry.getKey() + "}}", entry.getValue());
        }
        out = out.replace("<h4></h4>\n", "").replace("<h4></h4>", "");
        out = out.replace("<div class=\"gabarito-texto\"></div>\n", "")
                .replace("<div class=\"gabarito-texto\"></div>", "");
        return out.trim();
    }

    private static void appendTag(StringBuilder sb, String raw) {
        if (raw == null || raw.trim().isEmpty()) return;
        String norm = Normalizer.normalize(raw.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replaceAll("[^a-zA-Z0-9_]+", "_")
                .replaceAll("^_+|_+$", "");
        if (!norm.isEmpty()) {
            sb.append(' ').append(norm);
        }
    }

    private static void showToast(final Activity activity, final String message) {
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private static String nonNull(String s) {
        return s != null ? s : "";
    }

    private static String replaceIgnoreCase(String source, String target, String replacement) {
        String lowerSrc = source.toLowerCase(Locale.ROOT);
        String lowerTarget = target.toLowerCase(Locale.ROOT);
        int idx = lowerSrc.indexOf(lowerTarget);
        if (idx < 0) {
            return source;
        }
        StringBuilder sb = new StringBuilder(source.length());
        int prev = 0;
        while (idx >= 0) {
            sb.append(source, prev, idx).append(replacement);
            prev = idx + target.length();
            idx = lowerSrc.indexOf(lowerTarget, prev);
        }
        sb.append(source, prev, source.length());
        return sb.toString();
    }
}
