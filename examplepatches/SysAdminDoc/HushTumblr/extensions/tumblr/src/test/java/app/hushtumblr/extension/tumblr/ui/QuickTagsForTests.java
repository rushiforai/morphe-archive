/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.tumblr.model.CanvasPostData;
import com.tumblr.posts.postform.blocks.AskWrapper;

import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadows.ShadowLooper;

import java.util.ArrayList;
import java.util.List;

/**
 * Tumblr's tag screen as its presenter leaves it: a box that takes a tag at a comma, a view per tag
 * beside it with a # in front, and the suggestions under both. Like Tumblr's, it refuses a tag over
 * 140 characters and takes the box away at {@link #most} tags.
 */
public final class QuickTagsForTests {
    final LinearLayout screen;
    final FrameLayout tags;
    final EditText box;
    final View suggestions;
    int most = 30;

    QuickTagsForTests(Context context) {
        screen = new LinearLayout(context);
        screen.setOrientation(LinearLayout.VERTICAL);
        tags = new FrameLayout(context);
        box = new EditText(context);
        tags.addView(box);
        suggestions = new View(context);
        screen.addView(tags);
        screen.addView(suggestions);
        box.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable text) {
                int comma = text.toString().indexOf(',');
                if (comma < 0) return;
                String tag = text.toString().substring(0, comma).trim();
                if (tag.isEmpty() || tag.length() > 140) return;
                RelativeLayout pill = new RelativeLayout(context);
                TextView label = new TextView(context);
                label.setText("#" + tag);
                pill.addView(label);
                tags.addView(pill, tags.getChildCount() - 1);
                text.clear();
                if (tags.getChildCount() > most) box.setVisibility(View.GONE);
            }
        });
    }

    void type(String... words) {
        for (String word : words) box.setText(word + ",");
    }

    void open() {
        QuickTags.bind(box, suggestions, tags);
    }

    /**
     * Tumblr's tag screen object, `k9m` in 47.7.0.108, which keeps the box in its one EditText field
     * `l` once its views are set up.
     */
    static final class Presenter {
        EditText l;
    }

    final Presenter presenter = new Presenter();

    /**
     * Tumblr hands the screen its [post] before the views are set up on the full page, then sets
     * them up, and the row is filled again on the next pass of the main thread.
     */
    void openFor(Object post) {
        QuickTags.post(presenter, post);
        presenter.l = box;
        open();
        ShadowLooper.idleMainLooper();
    }

    /** The post's tags, as a person reads them. */
    List<String> onPost() {
        List<String> found = new ArrayList<>();
        for (int i = 0; i < tags.getChildCount(); i++) {
            if (tags.getChildAt(i) == box) continue;
            found.add(((TextView) ((ViewGroup) tags.getChildAt(i)).getChildAt(0)).getText().toString());
        }
        return found;
    }

    /** The buttons in our row, none when it isn't there. */
    List<Button> buttons() {
        List<Button> found = new ArrayList<>();
        ViewGroup row = screen.findViewWithTag(QuickTags.ROW);
        if (row == null || row.getVisibility() != View.VISIBLE) return found;
        ViewGroup sets = (ViewGroup) row.getChildAt(0);
        for (int i = 0; i < sets.getChildCount(); i++) found.add((Button) sets.getChildAt(i));
        return found;
    }

    /** PausedHooksTest's probe for Quick tags. */
    public static boolean theSetsAreOffered() {
        QuickTagsForTests tumblr = new QuickTagsForTests(RuntimeEnvironment.getApplication());
        tumblr.open();
        return !tumblr.buttons().isEmpty();
    }

    /** PausedHooksTest's probe for Tag the asker: answering a named blog's ask offers its name. */
    public static boolean theAskerIsOffered() {
        QuickTagsForTests tumblr = new QuickTagsForTests(RuntimeEnvironment.getApplication());
        tumblr.openFor(new CanvasPostData(new AskWrapper("staff")));
        return tumblr.screen.findViewWithTag(QuickTags.ASKER) != null;
    }
}
