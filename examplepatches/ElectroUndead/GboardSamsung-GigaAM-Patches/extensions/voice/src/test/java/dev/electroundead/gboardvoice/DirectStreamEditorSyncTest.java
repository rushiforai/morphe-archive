package dev.electroundead.gboardvoice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DirectStreamEditorSyncTest {

    @Test
    public void repeatedIdenticalTinyAsrPartialsNeverDuplicateText() {
        DirectStreamEditorSync sync = new DirectStreamEditorSync();
        StringBuilder editor = new StringBuilder();

        // Simulate TinyASR live streaming: "А" -> "Алло, приём, как дела?" -> 8 identical silence ticks!
        apply(sync, editor, "А");
        assertEquals("А", editor.toString());

        apply(sync, editor, "Алло, приём, как дела?");
        assertEquals("Алло, приём, как дела?", editor.toString());

        for (int i = 0; i < 8; i++) {
            DirectStreamEditorSync.EditPlan plan = sync.planUpdate("Алло, приём, как дела?", editor.toString());
            assertTrue("Identical repeat #" + i + " must be a strict no-op", plan.isNoOp());
        }
        assertEquals("Алло, приём, как дела?", editor.toString());
    }

    @Test
    public void tailRevisionReplacesOnlyChangedSuffixCleanly() {
        DirectStreamEditorSync sync = new DirectStreamEditorSync();
        StringBuilder editor = new StringBuilder("Привет!");

        apply(sync, editor, " Алло, прием");
        assertEquals("Привет! Алло, прием", editor.toString());

        apply(sync, editor, " Алло, приём, как дела?");
        assertEquals("Привет! Алло, приём, как дела?", editor.toString());
    }

    @Test
    public void cursorMovedElsewhereNeverDeletesOrAppendsHalfWord() {
        DirectStreamEditorSync sync = new DirectStreamEditorSync();
        sync.planUpdate("тест", "");
        DirectStreamEditorSync.EditPlan plan = sync.planUpdate("текст", "другое слово");
        assertTrue("Mismatch before cursor must be a safe no-op", plan.isNoOp());
        assertEquals(0, plan.deleteChars);
        assertEquals("", plan.appendText);
    }

    @Test
    public void cancelDeleteUndoesOnlyMatchingCommittedPhrase() {
        DirectStreamEditorSync sync = new DirectStreamEditorSync();
        StringBuilder editor = new StringBuilder("Привет!");
        apply(sync, editor, " Алло, приём");
        assertEquals("Привет! Алло, приём", editor.toString());

        int del = sync.planCancelDelete(editor.toString());
        assertEquals(" Алло, приём".length(), del);
        assertEquals(0, sync.getCommittedLength());

        // If cursor moved elsewhere before Cancel, refuse to delete unrelated text
        sync.planUpdate("новое", "");
        assertEquals(0, sync.planCancelDelete("чужой текст"));
    }

    private static void apply(DirectStreamEditorSync sync, StringBuilder editor, String target) {
        DirectStreamEditorSync.EditPlan plan = sync.planUpdate(target, editor.toString());
        if (plan.isNoOp()) return;
        if (plan.deleteChars > 0) {
            editor.delete(editor.length() - plan.deleteChars, editor.length());
        }
        editor.append(plan.appendText);
    }
}
