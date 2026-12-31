package io.github.jibrilfr.truequeue.extension.queue;

import android.graphics.Canvas;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;

/**
 * Makes room for the titles between the rows of the queue, and draws them. The patch makes it extend the decoration class
 * of the app, and calls these methods from the ones the app calls.
 */
@SuppressWarnings("unused")
final class SectionDecoration {

    public void measure(Rect space, View row) {
        space.top += QueueSections.spaceAbove(row);
    }

    public void draw(Canvas canvas, ViewGroup list) {
        QueueSections.draw(canvas, list);
    }
}
