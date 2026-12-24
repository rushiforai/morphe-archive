package app.morphe.extension.qconcursos.patches;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Read-only accessor for QConcursos's own local SQLite database (qc.db).
 * Zero network requests: reads only data already stored by the app on device.
 */
public final class LocalNotebookStore {

    private static final String DB_NAME = "qc.db";

    public static final class NotebookUnresolvedResult {
        public final long notebookId;
        public final int totalCount;
        public final List<Integer> unresolvedPositions; // 1-based positions

        public NotebookUnresolvedResult(long notebookId, int totalCount, List<Integer> unresolvedPositions) {
            this.notebookId = notebookId;
            this.totalCount = totalCount;
            this.unresolvedPositions = unresolvedPositions;
        }
    }

    private LocalNotebookStore() {
    }

    private static SQLiteDatabase openReadOnly(Context context) {
        if (context == null) {
            return null;
        }
        File dbFile = context.getDatabasePath(DB_NAME);
        if (dbFile == null || !dbFile.exists()) {
            // sqflite sometimes places databases under databases/qc.db or app_flutter/qc.db
            File alt1 = new File(context.getApplicationInfo().dataDir, "databases/" + DB_NAME);
            File alt2 = new File(context.getApplicationInfo().dataDir, "app_flutter/" + DB_NAME);
            if (alt1.exists()) {
                dbFile = alt1;
            } else if (alt2.exists()) {
                dbFile = alt2;
            } else {
                return null;
            }
        }
        try {
            return SQLiteDatabase.openDatabase(
                    dbFile.getAbsolutePath(),
                    null,
                    SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.NO_LOCALIZED_COLLATORS
            );
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Looks up the downloaded notebook containing currentQuestionId and returns all 1-based
     * question indices that are currently unresolved in qc.db.
     */
    public static NotebookUnresolvedResult findUnresolvedInLocalNotebook(
            Context context,
            long currentQuestionId,
            int expectedTotalCount
    ) {
        if (currentQuestionId <= 0) {
            return null;
        }
        SQLiteDatabase db = openReadOnly(context);
        if (db == null) {
            return null;
        }

        try {
            long notebookId = findNotebookIdForQuestion(db, currentQuestionId, expectedTotalCount);
            if (notebookId < 0) {
                return null;
            }

            Set<Long> syncedResolved = loadSyncedResolvedIds(db);

            List<Integer> unresolved = new ArrayList<>();
            int pos = 0;
            Cursor c = db.rawQuery(
                    "SELECT nq.id_question, q.resolved " +
                            "FROM notebook_questions nq " +
                            "LEFT JOIN questions q ON q.id = nq.id_question " +
                            "WHERE nq.id_notebook = ? " +
                            "ORDER BY nq.id ASC",
                    new String[]{String.valueOf(notebookId)}
            );
            try {
                while (c.moveToNext()) {
                    pos++;
                    long qId = c.getLong(0);
                    boolean resolvedInQuestions = !c.isNull(1) && c.getInt(1) != 0;
                    boolean resolvedInSync = syncedResolved.contains(qId);
                    if (!resolvedInQuestions && !resolvedInSync) {
                        unresolved.add(pos);
                    }
                }
            } finally {
                c.close();
            }

            if (pos <= 0) {
                return null;
            }
            return new NotebookUnresolvedResult(notebookId, pos, unresolved);
        } catch (Throwable ignored) {
            return null;
        } finally {
            try {
                db.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static long findNotebookIdForQuestion(SQLiteDatabase db, long questionId, int expectedTotalCount) {
        long bestNotebookId = -1L;
        Cursor c = db.rawQuery(
                "SELECT nq.id_notebook, COUNT(nq2.id) AS cnt " +
                        "FROM notebook_questions nq " +
                        "JOIN notebook_questions nq2 ON nq2.id_notebook = nq.id_notebook " +
                        "WHERE nq.id_question = ? " +
                        "GROUP BY nq.id_notebook",
                new String[]{String.valueOf(questionId)}
        );
        try {
            while (c.moveToNext()) {
                long nbId = c.getLong(0);
                int cnt = c.getInt(1);
                if (expectedTotalCount > 0 && cnt == expectedTotalCount) {
                    return nbId;
                }
                if (bestNotebookId < 0) {
                    bestNotebookId = nbId;
                }
            }
        } finally {
            c.close();
        }
        return bestNotebookId;
    }

    private static Set<Long> loadSyncedResolvedIds(SQLiteDatabase db) {
        Set<Long> set = new HashSet<>();
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT DISTINCT question_id FROM questions_resolved_sync", null);
            while (c.moveToNext()) {
                set.add(c.getLong(0));
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) {
                c.close();
            }
        }
        return set;
    }

    /**
     * Enriches QuestionData with full local fields (HTML statement, associated text, subject,
     * alternatives, right answer) if the question is stored in qc.db.
     */
    public static void enrichQuestionFromLocalDb(Context context, SemanticsSnapshot.QuestionData data) {
        if (data == null || data.questionId <= 0) {
            return;
        }
        SQLiteDatabase db = openReadOnly(context);
        if (db == null) {
            return;
        }

        Cursor c = null;
        try {
            c = db.rawQuery(
                    "SELECT * FROM questions WHERE id = ? LIMIT 1",
                    new String[]{String.valueOf(data.questionId)}
            );
            if (!c.moveToFirst()) {
                return;
            }

            int colResolved = c.getColumnIndex("resolved");
            if (colResolved >= 0 && !c.isNull(colResolved) && c.getInt(colResolved) != 0) {
                data.isResolved = true;
            }
            int colYear = c.getColumnIndex("year");
            if (data.ano.isEmpty() && colYear >= 0 && !c.isNull(colYear)) {
                data.ano = String.valueOf(c.getInt(colYear));
            }
            int colDisc = c.getColumnIndex("discipline");
            if (data.materia.isEmpty() && colDisc >= 0 && !c.isNull(colDisc)) {
                data.materia = c.getString(colDisc);
            }
            int colBoard = c.getColumnIndex("examining_board");
            if (data.banca.isEmpty() && colBoard >= 0 && !c.isNull(colBoard)) {
                data.banca = c.getString(colBoard);
            }
            int colInst = c.getColumnIndex("institute");
            if (data.orgao.isEmpty() && colInst >= 0 && !c.isNull(colInst)) {
                data.orgao = c.getString(colInst);
            }
            int colStmt = c.getColumnIndex("statement");
            String statement = (colStmt >= 0 && !c.isNull(colStmt)) ? c.getString(colStmt) : null;
            if (statement != null && !statement.trim().isEmpty()) {
                data.enunciado = statement.trim();
                data.enrichedFromLocalDb = true;
            }

            // Direct gabarito column if present in schema
            String directGab = firstNonEmptyColumn(c, "right_answer", "gabarito", "correct_answer", "answer");
            if (!directGab.isEmpty() && VisualGabaritoDetector.isGabaritoPending(data.gabarito)) {
                data.gabarito = directGab;
            }

            int colContent = c.getColumnIndex("content");
            String contentJson = (colContent >= 0 && !c.isNull(colContent)) ? c.getString(colContent) : null;
            if (contentJson != null && contentJson.trim().startsWith("{")) {
                parseContentJson(contentJson, data);
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) {
                c.close();
            }
            try {
                db.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static String firstNonEmptyColumn(Cursor c, String... cols) {
        for (String col : cols) {
            int idx = c.getColumnIndex(col);
            if (idx >= 0 && !c.isNull(idx)) {
                String val = c.getString(idx);
                if (val != null && !val.trim().isEmpty()) {
                    return val.trim();
                }
            }
        }
        return "";
    }

    private static void parseContentJson(String contentJson, SemanticsSnapshot.QuestionData data) {
        try {
            JSONObject obj = new JSONObject(contentJson);

            // Associated text
            String assoc = firstNonEmpty(obj, "associated_text", "associatedText", "texto_associado");
            if (assoc.isEmpty() && obj.has("associated_text") && obj.optJSONObject("associated_text") != null) {
                JSONObject at = obj.optJSONObject("associated_text");
                assoc = firstNonEmpty(at, "statement", "text", "body", "content");
            }
            if (!assoc.isEmpty()) {
                data.textoAssociado = assoc;
                if (!data.enunciado.contains(assoc)) {
                    data.enunciado = "<div class=\"texto-associado\">" + assoc + "</div><hr>" + data.enunciado;
                }
            }

            // Subject / Assunto
            if (data.assunto.isEmpty()) {
                String subj = firstNonEmpty(obj, "subject", "assunto");
                if (subj.isEmpty() && obj.has("subjects")) {
                    JSONArray arr = obj.optJSONArray("subjects");
                    if (arr != null && arr.length() > 0) {
                        Object first = arr.opt(0);
                        if (first instanceof JSONObject) {
                            subj = firstNonEmpty((JSONObject) first, "name", "title");
                        } else if (first != null) {
                            subj = first.toString();
                        }
                    }
                }
                if (!subj.isEmpty()) {
                    data.assunto = subj;
                }
            }

            // Right answer / Gabarito (top-level keys)
            String right = firstNonEmpty(obj,
                    "right_answer", "rightAnswer", "correct_answer", "correctAnswer",
                    "gabarito", "answer_key", "answerKey", "right_option", "correct_option");

            // Alternatives
            JSONArray alts = obj.optJSONArray("alternatives");
            String matchedBody = "";
            boolean isTrueFalse = false;
            if (alts != null && alts.length() > 0) {
                StringBuilder html = new StringBuilder();
                StringBuilder plain = new StringBuilder();
                isTrueFalse = (alts.length() == 2);
                for (int i = 0; i < alts.length(); i++) {
                    JSONObject alt = alts.optJSONObject(i);
                    if (alt == null) continue;
                    String letter = firstNonEmpty(alt, "letter", "option", "key");
                    String body = firstNonEmpty(alt, "body", "text", "statement", "description");
                    if (!body.equalsIgnoreCase("Certo") && !body.equalsIgnoreCase("Errado")) {
                        isTrueFalse = false;
                    }
                    if (!letter.isEmpty() || !body.isEmpty()) {
                        html.append("<p><strong>").append(SemanticsSnapshot.escapeHtml(letter))
                                .append(")</strong> ").append(body).append("</p>\n");
                        plain.append(letter).append(") ").append(body).append("\n");
                    }

                    boolean altMarkedCorrect = alt.optBoolean("correct", false)
                            || alt.optBoolean("is_correct", false)
                            || alt.optBoolean("isCorrect", false)
                            || alt.optBoolean("right", false)
                            || alt.optBoolean("is_right", false)
                            || alt.optBoolean("isRight", false);
                    if (altMarkedCorrect && right.isEmpty()) {
                        right = !letter.isEmpty() ? letter : body;
                    }
                    if (!right.isEmpty() && (right.equalsIgnoreCase(letter) || right.equalsIgnoreCase(body))) {
                        matchedBody = body;
                    }
                }
                if (html.length() > 0) {
                    data.alternativasHtml = html.toString().trim();
                    data.alternativasCompletas = plain.toString().trim();
                    data.enrichedFromLocalDb = true;
                }
            }

            if (!right.isEmpty()) {
                if (isTrueFalse) {
                    if (right.equalsIgnoreCase("C") || right.equalsIgnoreCase("Certo")) {
                        data.gabarito = "Certo";
                        data.gabaritoTexto = "";
                    } else if (right.equalsIgnoreCase("E") || right.equalsIgnoreCase("Errado")) {
                        data.gabarito = "Errado";
                        data.gabaritoTexto = "";
                    } else {
                        data.gabarito = right;
                    }
                } else {
                    data.gabarito = right;
                    if (data.gabaritoTexto.isEmpty() && !matchedBody.isEmpty()) {
                        data.gabaritoTexto = matchedBody;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static String firstNonEmpty(JSONObject obj, String... keys) {
        if (obj == null) return "";
        for (String k : keys) {
            if (obj.has(k) && !obj.isNull(k)) {
                Object v = obj.opt(k);
                if (v instanceof String) {
                    String s = ((String) v).trim();
                    if (!s.isEmpty()) return s;
                }
            }
        }
        return "";
    }
}
