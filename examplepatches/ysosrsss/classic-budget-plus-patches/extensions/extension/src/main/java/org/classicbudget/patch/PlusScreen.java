package org.classicbudget.patch;

import android.app.ActionBar;
import android.app.Activity;
import android.os.Bundle;

/** A Plus screen with a title bar: the arrow in the bar does exactly what the Back button does. */
public abstract class PlusScreen extends Activity {
    @Override protected void onPostCreate(Bundle state) {
        super.onPostCreate(state);
        ActionBar bar = getActionBar();
        // Opened on its own (first setup, a widget, a notification) there is no screen to go back to.
        if (bar != null && !isTaskRoot()) bar.setDisplayHomeAsUpEnabled(true);
    }

    /** Asks the budget off the drawing thread; each question ends by itself, so idle threads go away. */
    private static final java.util.concurrent.ExecutorService ASK = java.util.concurrent.Executors.newCachedThreadPool();
    /** What the drawing thread may wait for the answer: too short to be seen, and enough unless a sync holds the budget. */
    private static final long BLINK = 150;
    private Runnable waiting;
    private Object question;
    private android.widget.TextView note;

    /**
     * Runs the step at once when the budget is free. While a sync holds it, every read on the drawing thread waits 2.5
     * seconds or more, and after a few of them the phone says that the app isn't responding. Then a note stands in
     * {@code place} and the step runs when the sync is done; a step given meanwhile takes the place of the one that waits.
     * {@code withApp}: the step reads through the app's own connection (every screen that also writes).
     */
    protected final void whenBudgetFree(android.view.ViewGroup place, boolean withApp, Runnable step) {
        if (waiting != null) { waiting = step; say(place); return; }
        java.io.File budget = ReportData.database(this);
        if (budget == null) { step.run(); return; }
        android.content.Context app = getApplicationContext();
        java.util.concurrent.CountDownLatch answered = new java.util.concurrent.CountDownLatch(1);
        Object asked = new Object();
        ASK.execute(() -> {
            BudgetFile.awaitFree(app, budget, withApp);
            answered.countDown();
            runOnUiThread(() -> { if (question == asked) free(); });
        });
        boolean now = false;
        try { now = answered.await(BLINK, java.util.concurrent.TimeUnit.MILLISECONDS); }
        catch (InterruptedException stopped) { Thread.currentThread().interrupt(); }
        if (now) { step.run(); return; }
        waiting = step;
        question = asked;
        say(place);
    }

    /** A step waits for a sync: what the screen shows now is a note, or older than it should be. */
    protected final boolean waitsForBudget() { return waiting != null; }

    private void free() {
        Runnable step = waiting;
        waiting = null;
        question = null;
        if (note != null && note.getParent() != null) ((android.view.ViewGroup) note.getParent()).removeView(note);
        note = null;
        if (step != null && !isFinishing() && !isDestroyed()) step.run();
    }

    private void say(android.view.ViewGroup place) {
        if (note == null) {
            android.widget.TextView text = new android.widget.TextView(this);
            text.setText(PlusLang.tr("Loading the budget…", "Wczytuję budżet…"));
            text.setPadding(0, PlusUi.dp(this, 12), 0, PlusUi.dp(this, 12));
            PlusUi.id(text, "budget-wait");
            text.postDelayed(() -> text.setText(PlusLang.tr("A sync is saving changes. This opens when it is done.",
                "Synchronizacja zapisuje zmiany. Ekran otworzy się, gdy skończy.")), 2000);
            note = text;
        }
        if (note.getParent() == place) return;
        if (note.getParent() != null) ((android.view.ViewGroup) note.getParent()).removeView(note);
        place.addView(note, 0);
    }

    @Override public boolean onNavigateUp() {
        onBackPressed();
        return true;
    }
}
