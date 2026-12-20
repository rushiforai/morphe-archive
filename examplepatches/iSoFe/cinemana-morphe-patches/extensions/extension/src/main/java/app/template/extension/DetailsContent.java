package app.template.extension;

import android.animation.LayoutTransition;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.PathShape;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Details page, tablet landscape: one column at the start side of the hero with the title logo, info line,
 * category chips, description and the three actions. The app's own views stay the source of the texts and
 * do the clicks, so its logic keeps working.
 */
final class DetailsContent {

    private static final String PREFS = "cinemana_tmdb_logo";
    private static final String COLUMN_TAG = "details-column";
    private static final String SLOT_TAG = "subscribe-slot";
    /** Both button rows share this width (dp), so their edges line up. */
    private static final int BLOCK_WIDTH = 440;
    private static final int CAPSULE_HEIGHT = 44;
    private static final String[] HIDDEN = {
            "video_info_views", "video_info_dot_separator5", "video_info_imdb_rating", "video_info_year",
            "video_info_dot_separator6", "video_info_categories", "video_info_dot_separator7",
            "video_info_duration", "season_and_episode_txt", "video_info_play_button",
            "video_info_download_text", "video_info_description",
            "video_info_parental_rating", "imageView6", "likes_dislikes"};

    private DetailsContent() {
    }

    static void apply(final View root, TmdbImages.Media media, String title, String story, String durationSeconds) {
        try {
            View host = byName(root, "video_info_top_actions");
            if (!(host instanceof ViewGroup)) return;
            View existing = host.findViewWithTag(COLUMN_TAG);
            final Column column = existing instanceof Column ? (Column) existing : build(root, (ViewGroup) host);
            if (column == null) return;
            // Keep the previous story/expansion on same-series episode rebinds, but never on a new title.
            if (media != null && !media.same(column.media)) {
                column.story = null;
                column.durationSeconds = null;
                column.titleText.setText("");
                column.description.collapse();
            }
            if (media != null) column.media = media;
            if (durationSeconds != null) column.durationSeconds = durationSeconds;
            if (title != null && !title.isEmpty() && !TextUtils.equals(column.titleText.getText(), title))
                column.titleText.setText(title);
            if (story != null && story.trim().length() > 0) column.story = story.trim();
            column.refresh();
            if (media != null) {
                String identity = media.key + "|" + media.imdb;
                if (!identity.equals(column.imdb)) {
                    ArtworkQueue81.cancel(column.logoTask);
                    column.imdb = identity;
                    column.logo.setImageDrawable(null);
                    column.logo.setVisibility(View.GONE);
                    column.titleText.setVisibility(View.VISIBLE);
                    column.logoGeneration = new Object();
                    loadLogo(column, media, identity, column.logoGeneration, 0);
                }
            }
        } catch (Throwable t) {
            problem(root.getContext(), "apply", t);
        }
    }

    /** The column and the app views it mirrors. */
    private static final class Column extends LinearLayout {
        View root;
        ImageView logo;
        TextView titleText;
        TextView info;
        LinearLayout chips;
        CollapsibleStory description;
        View host;
        View actionsBlock;
        DetailsLayout geometry;
        TmdbImages.Media media;
        String imdb;
        Object logoGeneration;
        java.util.concurrent.Future<?> logoTask;
        boolean recoverLogo;
        String story;
        String durationSeconds;
        String shownCategories;
        private final View[] hidden = new View[HIDDEN.length];
        private boolean guardOn;
        private ViewTreeObserver guardObserver;
        View subscribe;
        View subscribeSlot;

        /** The app shows some old views again after a like, a dislike or a rebind: hide them before the frame is drawn. */
        private final ViewTreeObserver.OnPreDrawListener guard = new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                // Retained tabs share the window observer; don't mutate an inactive page.
                if (!VisibleWork96.visible(root)) return true;
                try {
                    boolean hid = hideOldViews();
                    boolean kept = keepSubscribeSlot();
                    boolean stable = keepGeometry();
                    return !(hid || kept || stable);
                } catch (Throwable t) {
                    return true;
                }
            }
        };

        Column(Context context) {
            super(context);
        }

        // kl1.i directly sets the original host GONE while data is loading. Once our column
        // lives inside it, that also collapses the entire hero and lets the cast jump upwards.
        boolean keepGeometry() {
            boolean changed = false;
            if (host.getVisibility() != View.VISIBLE) {
                host.setVisibility(View.VISIBLE);
                changed = true;
            }
            if (actionsBlock != null) {
                int target = media == null ? View.INVISIBLE : View.VISIBLE;
                if (actionsBlock.getVisibility() != target) {
                    actionsBlock.setVisibility(target);
                    changed = true;
                }
            }
            return geometry.apply(media) || changed;
        }

        /** Hides the app's old views again. True when one of them had come back. */
        boolean hideOldViews() {
            boolean changed = false;
            for (int i = 0; i < HIDDEN.length; i++) {
                if (hidden[i] == null || !hidden[i].isAttachedToWindow()) hidden[i] = byName(root, HIDDEN[i]);
                View v = hidden[i];
                if (v == null) continue;
                // Stage 20: GONE alone was not enough (old views flashed after a like). Each old view is also
                // 1 px, without margins and fully transparent, so even if the app shows it, nothing can be seen.
                ViewGroup.LayoutParams lp = v.getLayoutParams();
                if (lp != null && (lp.width != 1 || lp.height != 1)) {
                    lp.width = 1;
                    lp.height = 1;
                    if (lp instanceof ViewGroup.MarginLayoutParams) {
                        ((ViewGroup.MarginLayoutParams) lp).setMargins(0, 0, 0, 0);
                    }
                    v.setLayoutParams(lp);
                    changed = true;
                }
                if (v.getAlpha() != 0f) v.setAlpha(0f);
                if (v.getVisibility() != View.GONE) {
                    v.setVisibility(View.GONE);
                    changed = true;
                }
            }
            return changed;
        }

        /**
         * The app hides the subscribe view while it sends the request and shows it again after. Its slot in the
         * second row stays reserved once the view has been shown, so the trailer capsule does not jump into it.
         * A page where the app never shows it (a movie) keeps the slot closed.
         */
        boolean keepSubscribeSlot() {
            if (subscribe == null || subscribeSlot == null) return false;
            if (subscribe.getVisibility() == View.VISIBLE && subscribeSlot.getVisibility() != View.VISIBLE) {
                subscribeSlot.setVisibility(View.VISIBLE);
                return true;
            }
            return false;
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if(recoverLogo&&media!=null&&imdb!=null){recoverLogo=false;loadLogo(this,media,imdb,logoGeneration,0);}
            try {
                if (!guardOn && root != null) {
                    guardObserver = getViewTreeObserver();
                    guardObserver.addOnPreDrawListener(guard);
                    guardOn = true;
                }
            } catch (Throwable ignored) {
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            recoverLogo=media!=null&&(logoTask!=null||logo.getDrawable()==null);
            ArtworkQueue81.cancel(logoTask);logoTask=null;logoGeneration=new Object();
            try {
                if (guardOn && guardObserver != null && guardObserver.isAlive()) {
                    guardObserver.removeOnPreDrawListener(guard);
                }
                guardObserver = null;
            } catch (Throwable ignored) {
            }
            guardOn = false;
        }

        void refresh() {
            hideOldViews();
            keepSubscribeSlot();
            keepGeometry();
            StringBuilder line = new StringBuilder();
            String rating = textOf(root, "video_info_imdb_rating");
            if (rating.length() > 0) line.append("\u2066\u2605 ").append(rating).append("\u2069");
            add(line, textOf(root, "video_info_year"));
            // Native season/episode text also returns season zero for films. The kind
            // is already resolved by the shared media identity; only TV shows use that text.
            boolean ar = "ar".equals(java.util.Locale.getDefault().getLanguage())
                    || root.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            add(line, DetailsMetadata.trailing(media == null ? null : media.tv,
                    textOf(root, "season_and_episode_txt"), durationSeconds, ar));
            if (!TextUtils.equals(info.getText(), line)) info.setText(line);

            String categories = textOf(root, "video_info_categories");
            if (!categories.equals(shownCategories)) {
                shownCategories = categories;
                chips.removeAllViews();
                int count = 0;
                for (String part : categories.split("[|,\u060C]")) {
                    String name = part.trim();
                    if (name.length() == 0 || count++ >= 4) continue;
                    chips.addView(chip(getContext(), name));
                }
            }
            // The full story from the video itself: the app's view only holds a shortened one.
            String full = story != null ? story : textOf(root, "video_info_description");
            description.setStory(full);
        }

        private static void add(StringBuilder line, String part) {
            if (part.length() == 0) return;
            if (line.length() > 0) line.append("     ");
            line.append(part);
        }
    }

    private static Column build(final View root, ViewGroup host) {
        final View play = byName(root, "video_info_play_button");
        if (play == null) return null;
        Context context = root.getContext();

        final Column column = new Column(context);
        column.root = root;
        column.host = host;
        column.geometry = new DetailsLayout(root);
        column.setTag(COLUMN_TAG);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPaddingRelative(dp(context, 16), 0, dp(context, 16), dp(context, 8));

        // One reserved title slot: text is usable immediately, while a logo replaces it in-place.
        FrameLayout titleSlot = new FrameLayout(context);
        column.addView(titleSlot, params(dp(context, 520), dp(context, 96), 0));
        column.logo = new ImageView(context);
        column.logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        column.logo.setVisibility(View.GONE);
        titleSlot.addView(column.logo, new FrameLayout.LayoutParams(dp(context, 340), dp(context, 96),
                Gravity.START | Gravity.CENTER_VERTICAL));
        column.titleText = text(context, 36f, 0xFFFFFFFF, 2);
        column.titleText.setTypeface(Typeface.DEFAULT_BOLD);
        titleSlot.addView(column.titleText, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.START | Gravity.CENTER_VERTICAL));

        column.info = text(context, 14f, 0xFFD3D6E2, 1);
        column.info.setMinLines(1);
        column.addView(column.info, params(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(context, 10)));

        column.chips = new LinearLayout(context);
        TextView chipSample = chip(context, "");
        column.addView(column.chips, params(ViewGroup.LayoutParams.WRAP_CONTENT,
                chipSample.getLineHeight() + dp(context, 12), dp(context, 10)));

        column.description = new CollapsibleStory(context);
        column.description.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        column.description.setTextColor(0xFFD3D6E2);
        column.description.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        column.description.setLineSpacing(0f, 1.2f);
        column.addView(column.description, params(dp(context, 520), ViewGroup.LayoutParams.WRAP_CONTENT,
                dp(context, 10)));

        // The column goes in first. After that every part is moved on its own, so one failure
        // cannot take the other buttons with it, and the error is written on the debug panel.
        host.addView(column, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Both button rows live in one block of a fixed width, so their edges line up.
        LinearLayout block = new LinearLayout(context);
        column.actionsBlock = block;
        block.setMinimumHeight(dp(context, 48 + 10 + CAPSULE_HEIGHT));
        block.setOrientation(LinearLayout.VERTICAL);
        column.addView(block, params(dp(context, BLOCK_WIDTH), ViewGroup.LayoutParams.WRAP_CONTENT,
                dp(context, 16)));

        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        block.addView(actions, params(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 0));
        try {
            actions.addView(playButton(context, play), weighted(0, dp(context, 48), 1f));
        } catch (Throwable t) {
            problem(context, "play button", t);
        }
        try {
            View heart = findHeart(root);
            if (heart == null) {
                problem(context, "favourite heart not found", null);
            } else {
                try {
                    styleHeart(context, heart);
                } catch (Throwable t) {
                    problem(context, "heart style", t);
                }
                detach(heart);
                actions.addView(heart, circleParams(context));
            }
        } catch (Throwable t) {
            problem(context, "heart", t);
        }
        try {
            View later = byName(root, "video_info_add");
            if (later != null) {
                detach(later);
                actions.addView(laterCircle(context, later), circleParams(context));
            }
        } catch (Throwable t) {
            problem(context, "watch later", t);
        }
        try {
            final View button = byName(root, "video_info_download");
            if (button != null) {
                detach(button);
                FrameLayout circle = new FrameLayout(context);
                circle.setBackground(circle(0x2EFFFFFF));
                circle.setTag(SeasonDownload.CIRCLE_TAG);
                circle.addView(button, new FrameLayout.LayoutParams(dp(context, 26), dp(context, 26), Gravity.CENTER));
                circle.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        button.performClick();
                    }
                });
                actions.addView(circle, circleParams(context));
            }
        } catch (Throwable t) {
            problem(context, "download", t);
        }
        try {
            block.addView(secondRow(context, root), params(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(context, 10)));
        } catch (Throwable t) {
            problem(context, "likes row", t);
        }
        try {
            column.subscribe = byName(root, "video_info_subscribe");
            column.subscribeSlot = column.findViewWithTag(SLOT_TAG);
        } catch (Throwable t) {
            problem(context, "subscribe slot", t);
        }

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                column.post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            column.refresh();
                        } catch (Throwable ignored) {
                        }
                    }
                });
            }
        };
        String[] watched = {"video_info_imdb_rating", "video_info_year", "video_info_categories",
                "season_and_episode_txt", "video_info_description", "video_info_parental_rating"};
        for (String name : watched) {
            View v = byName(root, name);
            if (v instanceof TextView) ((TextView) v).addTextChangedListener(watcher);
        }
        return column;
    }

    private static void problem(Context context, String what, Throwable error) {
        DebugLog.log(context, "DetailsContent " + what + (error == null ? "" : ": " + error));
    }

    /** The heart sits in the collapsing bar without an id; our own pictures there are tagged "tmdbhero". */
    private static View findHeart(View root) {
        View bar = byName(root, "video_info_collapsing_toolbar");
        if (!(bar instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) bar;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            Object tag = child.getTag();
            boolean ours = tag instanceof String && ((String) tag).startsWith("tmdbhero");
            if (child instanceof ImageView && child.getId() == View.NO_ID && !ours) return child;
        }
        return null;
    }

    private static void styleHeart(Context context, View heart) {
        heart.setBackground(circle(0x2EFFFFFF));
        heart.setPadding(dp(context, 12), dp(context, 12), dp(context, 12), dp(context, 12));
        if (heart instanceof ImageView) ((ImageView) heart).setScaleType(ImageView.ScaleType.FIT_CENTER);
    }

    /**
     * Second row: likes and dislikes, the trailer and the subscribe view as three capsules of one height.
     * The app's own views are moved here, so their clicks and states stay. A view the app hides (a movie has
     * nothing to subscribe to) takes no room and the others share the width.
     */
    private static View secondRow(Context context, View root) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout capsule = new LinearLayout(context);
        capsule.setGravity(Gravity.CENTER_VERTICAL);
        capsule.setBackground(capsuleShape(context));
        row.addView(capsule, weighted(0, dp(context, CAPSULE_HEIGHT), 1.65f));

        View like = byName(root, "video_info_likes");
        View dislike = byName(root, "video_info_dislikes");
        if (like != null) addVote(context, capsule, like, "like");
        if (like != null && dislike != null) {
            View line = new View(context);
            line.setBackgroundColor(0x40FFFFFF);
            capsule.addView(line, params(dp(context, 1), dp(context, 18), 0));
        }
        if (dislike != null) addVote(context, capsule, dislike, "dislike");

        View trailer = byName(root, "video_info_trailer");
        try {
            if (trailer instanceof TextView) ((TextView) trailer).setTextColor(0xFFD3D6E2);
        } catch (Throwable error) {
            problem(context, "trailer colour", error);
        }
        fixTrailerLabel(context, trailer);
        addCapsule(context, row, trailer, "trailer", 1.2f);
        addSubscribe(context, row, byName(root, "video_info_subscribe"));
        return row;
    }

    /** One of the app's own text views as a capsule of the second row. Its text, icon and state stay the app's. */
    private static void addCapsule(Context context, LinearLayout row, View view, String name, float weight) {
        if (view == null) return;
        try {
            if (view instanceof TextView) {
                TextView t = (TextView) view;
                t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                t.setGravity(Gravity.CENTER);
                t.setMaxLines(1);
                t.setEllipsize(TextUtils.TruncateAt.END);
                t.setPadding(dp(context, 10), 0, dp(context, 10), 0);
                t.setCompoundDrawablePadding(dp(context, 6));
            }
            view.setBackground(capsuleShape(context));
        } catch (Throwable error) {
            problem(context, name + " style", error);
        }
        try {
            detach(view);
            LinearLayout.LayoutParams lp = weighted(0, dp(context, CAPSULE_HEIGHT), weight);
            lp.setMarginStart(dp(context, 8));
            row.addView(view, lp);
        } catch (Throwable error) {
            problem(context, name, error);
        }
    }

    /** The subscribe view in a slot of its own: same capsule as the others, but its width stays when the app hides it. */
    private static void addSubscribe(Context context, LinearLayout row, View view) {
        if (view == null) return;
        try {
            if (view instanceof TextView) {
                TextView t = (TextView) view;
                t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                t.setGravity(Gravity.CENTER);
                t.setMaxLines(1);
                t.setEllipsize(TextUtils.TruncateAt.END);
                t.setPadding(dp(context, 10), 0, dp(context, 10), 0);
                t.setCompoundDrawablePadding(dp(context, 6));
            }
            view.setBackground(capsuleShape(context));
        } catch (Throwable error) {
            problem(context, "subscribe style", error);
        }
        try {
            boolean shown = view.getVisibility() == View.VISIBLE;
            detach(view);
            FrameLayout slot = new FrameLayout(context);
            slot.setTag(SLOT_TAG);
            slot.setVisibility(shown ? View.VISIBLE : View.GONE);
            slot.addView(view, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            LinearLayout.LayoutParams lp = weighted(0, dp(context, CAPSULE_HEIGHT), 1f);
            lp.setMarginStart(dp(context, 8));
            row.addView(slot, lp);
        } catch (Throwable error) {
            problem(context, "subscribe", error);
        }
    }

    /** The trailer label loses the word "مشاهدة" and keeps only "الإعلان"; the app's own text stays the source. */
    private static void fixTrailerLabel(Context context, View trailer) {
        if (!(trailer instanceof TextView)) return;
        try {
            final TextView t = (TextView) trailer;
            cutTrailerPrefix(t);
            t.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    t.post(new Runnable() {
                        @Override
                        public void run() {
                            cutTrailerPrefix(t);
                        }
                    });
                }
            });
        } catch (Throwable e) {
            problem(context, "trailer label", e);
        }
    }

    private static void cutTrailerPrefix(TextView t) {
        String prefix = "\u0645\u0634\u0627\u0647\u062F\u0629";
        String value = t.getText().toString().trim();
        if (value.startsWith(prefix) && value.length() > prefix.length()) {
            t.setText(value.substring(prefix.length()).trim());
        }
    }

    private static GradientDrawable capsuleShape(Context context) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(0x2EFFFFFF);
        shape.setCornerRadius(dp(context, CAPSULE_HEIGHT / 2));
        return shape;
    }

    private static void addVote(Context context, LinearLayout capsule, View vote, String name) {
        try {
            if (vote instanceof TextView) {
                final TextView t = (TextView) vote;
                t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                t.setGravity(Gravity.CENTER);
                t.setPadding(dp(context, 3), 0, dp(context, 3), 0);
                t.setCompoundDrawablePadding(dp(context, 3));
                t.setMaxLines(1);
                t.setHorizontallyScrolling(false);
                if(android.os.Build.VERSION.SDK_INT>=26)
                    t.setAutoSizeTextTypeUniformWithConfiguration(9,13,1,TypedValue.COMPLEX_UNIT_SP);
            }
        } catch (Throwable e) {
            problem(context, name + " style", e);
        }
        try {
            detach(vote);
            capsule.addView(vote, weighted(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        } catch (Throwable e) {
            problem(context, name, e);
            return;
        }
        try {
            if (vote instanceof TextView) {
                final TextView t = (TextView) vote;
                t.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        shorten(t);
                    }
                });
                shorten(t);
            }
        } catch (Throwable e) {
            problem(context, name + " number", e);
        }
    }

    /** 56874 becomes 56.8K. A shortened text is no longer a plain number, so this runs once per value. */
    private static void shorten(TextView view) {
        String value = view.getText().toString().trim();
        String shortened = DetailsMetadata.votes(value);
        if (!value.equals(shortened)) view.setText(shortened);
    }

    /** Same style as the home banner: white pill with an outlined play triangle in the accent color. */
    private static View playButton(Context context, final View original) {
        CharSequence label = original instanceof TextView ? ((TextView) original).getText() : null;
        if (label == null || label.length() == 0) label = "\u0634\u0627\u0647\u062F \u0627\u0644\u0622\u0646";
        TextView button = text(context, 16f, 0xFF10131D, 1);
        button.setText(label);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(context, 22), 0, dp(context, 22), 0);
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(0xFFFFFFFF);
        pill.setCornerRadius(dp(context, 24));
        button.setBackground(pill);

        Path triangle = new Path();
        triangle.moveTo(3f, 2f);
        triangle.lineTo(14f, 8f);
        triangle.lineTo(3f, 14f);
        triangle.close();
        ShapeDrawable icon = new ShapeDrawable(new PathShape(triangle, 16f, 16f));
        Paint paint = icon.getPaint();
        paint.setAntiAlias(true);
        paint.setColor(accent(context));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2f);
        paint.setStrokeJoin(Paint.Join.ROUND);
        icon.setBounds(0, 0, dp(context, 16), dp(context, 16));
        button.setCompoundDrawablesRelative(icon, null, null, null);
        button.setCompoundDrawablePadding(dp(context, 8));
        ContinueWatching83.prepareButton(button);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!ContinueWatching83.play(button)) original.performClick();
            }
        });
        return button;
    }

    /**
     * The app's own "watch later" view inside a circle. Its picture is a drawable above the (hidden) label,
     * and a TextView always draws such a picture at its top edge. So the view is sized to the picture and the
     * circle centres it, whatever the picture is (plus, or the tick once it is added).
     */
    private static View laterCircle(Context context, final View later) {
        FrameLayout circle = new FrameLayout(context);
        circle.setBackground(circle(0x2EFFFFFF));
        try {
            later.setBackground(null);
            if (later instanceof TextView) {
                TextView t = (TextView) later;
                t.setTextSize(TypedValue.COMPLEX_UNIT_PX, 0f);
                t.setGravity(Gravity.CENTER);
                t.setPadding(0, 0, 0, 0);
                t.setCompoundDrawablePadding(0);
            }
        } catch (Throwable error) {
            problem(context, "watch later style", error);
        }
        circle.addView(later, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        circle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                later.performClick();
            }
        });
        return circle;
    }

    private static TextView chip(Context context, String name) {
        TextView chip = text(context, 13f, 0xFFFFFFFF, 1);
        chip.setText(name);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(0x2EFFFFFF);
        shape.setCornerRadius(dp(context, 14));
        chip.setBackground(shape);
        chip.setPadding(dp(context, 14), dp(context, 4), dp(context, 14), dp(context, 4));
        LinearLayout.LayoutParams lp = params(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 0);
        lp.setMarginEnd(dp(context, 8));
        chip.setLayoutParams(lp);
        return chip;
    }

    // ---------- title logo from TMDb: Arabic first, then English, one download ----------

    private static void loadLogo(final Column column, final TmdbImages.Media media, final String identity, final Object generation, final int attempt) {
        final Context app = column.getContext().getApplicationContext();
        long started=android.os.SystemClock.elapsedRealtime();
        column.logoTask=TmdbImages.hero(()->{
            TmdbImages.Artwork result=new TmdbImages.Artwork(null,true);
            try{result=TmdbImages.logo(app,media);}
            catch(Throwable error){TmdbImages.log(app,"logo: "+error.getClass().getSimpleName());}
            final Bitmap bitmap=result.bitmap;
            final boolean retry=result.retry;
            column.post(()->{
                if(column.logoGeneration!=generation||!identity.equals(column.imdb))return;
                column.logoTask=null;
                if(bitmap!=null){
                    int h=dp(app,96);
                    int w=Math.min(dp(app,340),h*bitmap.getWidth()/Math.max(1,bitmap.getHeight()));
                    column.logo.setLayoutParams(new FrameLayout.LayoutParams(Math.max(1,w),h,Gravity.START|Gravity.CENTER_VERTICAL));
                    column.logo.setImageBitmap(bitmap);
                    column.logo.setVisibility(View.VISIBLE);
                    column.titleText.setVisibility(View.GONE);
                    CrashLog.note("Stage81 displayed logo "+(android.os.SystemClock.elapsedRealtime()-started)+"ms");
                }
                if(retry&&attempt<2)retryLogo(column,media,identity,generation,attempt,attempt==0?2500L:6000L);
            });
        });
        if(column.logoTask==null&&attempt<2)retryLogo(column,media,identity,generation,attempt,1200L);
    }
    private static void retryLogo(Column column,TmdbImages.Media media,String identity,Object generation,int attempt,long delay){
        column.postDelayed(()->{
            if(column.isAttachedToWindow()&&column.logoGeneration==generation&&identity.equals(column.imdb))
                loadLogo(column,media,identity,generation,attempt+1);
        },delay);
    }

    private static TextView text(Context context, float sp, int color, int lines) {
        TextView view = new TextView(context);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        view.setMaxLines(lines);
        view.setEllipsize(TextUtils.TruncateAt.END);
        view.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        return view;
    }

    private static LinearLayout.LayoutParams params(int width, int height, int top) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(width, height);
        lp.topMargin = top;
        return lp;
    }

    private static LinearLayout.LayoutParams weighted(int width, int height, float weight) {
        return new LinearLayout.LayoutParams(width, height, weight);
    }

    private static LinearLayout.LayoutParams circleParams(Context context) {
        LinearLayout.LayoutParams lp = params(dp(context, 48), dp(context, 48), 0);
        lp.setMarginStart(dp(context, 8));
        return lp;
    }

    private static GradientDrawable circle(int color) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(color);
        return shape;
    }

    private static int accent(Context context) {
        int id = context.getResources().getIdentifier("colorAccent", "color", context.getPackageName());
        return Appearance85.accent(id == 0 ? 0xFFD32020 : context.getResources().getColor(id));
    }

    private static String textOf(View root, String name) {
        View v = byName(root, name);
        CharSequence value = v instanceof TextView ? ((TextView) v).getText() : null;
        return value == null ? "" : value.toString().trim();
    }

    /**
     * Takes a view out of its place. A view that is playing an animation or a layout transition stays
     * attached to its old parent after removeView, so those are stopped first.
     */
    private static void detach(View v) {
        if (!(v.getParent() instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) v.getParent();
        v.clearAnimation();
        v.animate().cancel();
        group.endViewTransition(v);
        LayoutTransition transition = group.getLayoutTransition();
        if (transition != null) group.setLayoutTransition(null);
        group.removeView(v);
        group.endViewTransition(v);
        if (transition != null) group.setLayoutTransition(transition);
        if (v.getParent() != null) {
            throw new IllegalStateException("still inside " + v.getParent().getClass().getName());
        }
    }

    /** Looks in the whole page: moved views are still under the same root. */
    private static View byName(View root, String name) {
        Context context = root.getContext();
        int id = context.getResources().getIdentifier(name, "id", context.getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    private static int dp(Context context, int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }
}
