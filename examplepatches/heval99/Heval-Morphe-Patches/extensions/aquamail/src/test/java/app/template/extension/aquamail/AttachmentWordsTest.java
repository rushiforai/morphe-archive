package app.template.extension.aquamail;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AttachmentWordsTest {
    private static void yes(String... texts) {
        for (String text : texts) assertTrue(text, AttachmentWords.mentioned(text, null));
    }

    private static void no(String... texts) {
        for (String text : texts) assertFalse(text, AttachmentWords.mentioned(text, null));
    }

    @Test
    public void findsAMentionInEveryLanguage() {
        yes("Please see the attached file.", "I attach the invoice", "Two ATTACHMENTS below", "Attached: report");
        yes("Se vedhæftede fil", "Jeg har vedhæftet den", "Fakturaen er vedlagt", "Se bilaget", "VEDHÆFTET");
        yes("Jag bifogar fakturan", "Se bifogad fil", "Se bilagan");
        yes("Se vedlegget", "Vedlagt er rapporten");
        yes("Die Rechnung findest du im Anhang", "Anbei der Bericht", "in der Anlage", "Als\nAnlage", "das beigefügte Dokument", "angehängt");
        yes("Vous trouverez ci-joint le rapport", "la pièce jointe", "en piece\u00A0jointe", "les pièces jointes");
        yes("Adjunto el informe", "los archivos adjuntos");
        yes("Zie de bijlage", "Bijgevoegd het rapport", "in de bijlagen");
    }

    @Test
    public void onlyWholeWordsCount() {
        no("The military attaché called", "They reattached it", "unattached", "an attachable part", "attached_file");
        no("bilagsnummer 12", "Der Anhänger ist kaputt", "Anhängerkupplung", "Die Anlage läuft wieder", "Kläranlage");
        no("a joint venture", "pièce de rechange", "adjuntar", "bijlagenummer", "vedlagte1");
        no("", "Hi, are we still on for lunch?", "Hej, ses vi i morgen?");
        assertFalse(AttachmentWords.mentioned(null, null));
    }

    @Test
    public void addressesAndQuotedLinesDoNotCount() {
        no("https://example.com/attachment/7", "write to attached@example.com", "> see the attached file\n  > attached\nThanks!");
        yes("> thanks\nSee the attached file", "https://example.com see attached");
    }

    @Test
    public void theSignatureDoesNotCount() {
        String signature = "Best regards\nAnn\nAny attachment is confidential.";
        assertFalse(AttachmentWords.mentioned("Hi Bob\n\nBest regards\n\nAnn\nAny attachment is confidential.\n", signature));
        assertTrue(AttachmentWords.mentioned("Hi Bob, file attached\n\nBest regards\nAnn\nAny attachment is confidential.", signature));
        // Only the last place goes, and text after it stays.
        assertEquals("a (x) b \n c", AttachmentWords.withoutSignature("a (x) b (x) c", "(x)"));
        assertEquals("text", AttachmentWords.withoutSignature("text", " \n"));
        assertEquals("text", AttachmentWords.withoutSignature("text", "other"));
    }

    @Test(timeout = 5000)
    public void aLongTextStaysQuick() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < 200000; i++) text.append('a');
        assertFalse(AttachmentWords.mentioned(text, "sig"));
        assertFalse(AttachmentWords.mentioned(text.append(" attached"), null));
    }
}
