/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Contributed by kuro1337WStuff (https://github.com/kuro1337WStuff) in pull request #45.
 */
package app.morphe.extension.hushthreads.settings;

import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.graphics.Typeface;
import android.icu.text.RelativeDateTimeFormatter;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import android.util.SparseBooleanArray;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toolbar;
import android.widget.VideoView;

import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import app.morphe.extension.hushthreads.comments.LoadedReplies;
import app.morphe.extension.hushthreads.download.SavedVideos;
import app.morphe.extension.shared.L10n;

/** A local video and the parts of its post that were actually saved with it. */
final class SavedPostView {
    private static final int FILL = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    private static final ScreenColors COLORS = ScreenColors.DEFAULT;

    private SavedPostView() {}

    static AlertDialog show(Context context, SavedVideos.Entry entry) {
        Context themed = HushThreadsPreferenceFragment.themed(context);
        LinearLayout page = new LinearLayout(themed);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(COLORS.background);
        page.setFitsSystemWindows(true);
        Toolbar bar = new Toolbar(themed);
        bar.setMinimumHeight(dp(themed, 56));
        TypedValue back = new TypedValue();
        themed.getTheme().resolveAttribute(android.R.attr.homeAsUpIndicator, back, true);
        bar.setNavigationIcon(back.resourceId);
        bar.setNavigationContentDescription(L10n.t("Back"));
        bar.setTitle(L10n.t("Saved post"));
        bar.setTitleTextColor(COLORS.title);
        bar.setAccessibilityHeading(true);
        page.addView(bar, FILL, WRAP);
        divider(page);
        ListView list = new ListView(themed);
        list.setDivider(null);
        list.setItemsCanFocus(true);
        list.setScrollingCacheEnabled(false);
        page.addView(list, FILL, FILL);
        LinearLayout header = new LinearLayout(themed);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPaddingRelative(dp(themed, 16), dp(themed, 12), dp(themed, 16), 0);
        LinearLayout identity = new LinearLayout(themed);
        identity.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(identity, FILL, WRAP);
        SavedAvatar avatar = avatar(identity, 40);
        TextView author = text(themed, 18, true);
        author.setAccessibilityHeading(true);
        identity.addView(author, FILL, WRAP);
        avatar.bind(author, null);
        TextView caption = label(header, 17, false);
        caption.setTextColor(COLORS.title);
        Player player = new Player(header);
        Comments comments = new Comments(themed);
        LinearLayout postMetrics = new LinearLayout(themed);
        header.addView(postMetrics, FILL, WRAP);
        Metric postLikes = new Metric(postMetrics, 14, Reaction.LIKE);
        Metric postReposts = new Metric(postMetrics, 14, Reaction.REPOST);
        Metric postForwards = new Metric(postMetrics, 14, Reaction.FORWARD);
        divider(header);
        TextView heading = label(header, 18, true);
        heading.setText(L10n.t("Comments"));
        TextView empty = label(header, 16, false);
        ThreadDialog dialog = new ThreadDialog(themed, bar, list, header, comments, player::pause);
        Handler main = new Handler(Looper.getMainLooper());
        Context app = context.getApplicationContext();
        Thread reader = new Thread(() -> {
            if (ContentResolver.SCHEME_FILE.equals(entry.video.getScheme())) {
                // VideoView can log a failing URI. The Android 9 file name may contain the post's
                // author; give the player a process-local descriptor path without that name.
                ParcelFileDescriptor file = openFile(entry.video);
                main.post(() -> {
                    if (dialog.isShowing()) player.openFile(file);
                    else closeFile(file);
                });
            }
            if (Thread.currentThread().isInterrupted()) return;
            Post post;
            try {
                String text = SavedVideos.text(app, entry);
                if (Thread.currentThread().isInterrupted()) return;
                post = Post.parse(text);
            } catch (IOException | SecurityException unavailable) {
                // Neither the file name nor any of the post belongs in a diagnostic.
                post = null;
            }
            if (Thread.currentThread().isInterrupted()) return;
            Post loaded = post;
            main.post(() -> {
                if (!dialog.isShowing()) return;
                if (loaded == null) {
                    caption.setText(L10n.t("Saved text is unavailable."));
                    heading.setVisibility(View.GONE);
                    empty.setVisibility(View.GONE);
                } else {
                    avatar.bind(author, loaded.author);
                    postLikes.bind(loaded.likes, comments.numbers);
                    postReposts.bind(loaded.reposts, comments.numbers);
                    postForwards.bind(loaded.forwards, comments.numbers);
                    caption.setText(loaded.caption != null ? loaded.caption : L10n.t("No post text was saved."));
                    if (loaded.replies.isEmpty()) empty.setText(L10n.t("No comments were saved."));
                    else {
                        empty.setVisibility(View.GONE);
                        comments.setPost(loaded);
                    }
                }
            });
        }, "HushThreads-saved-post");
        dialog.setOnDismissListener(closed -> {
            reader.interrupt();
            player.close();
        });
        dialog.show();
        dialog.setContentView(page);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(COLORS.background));
        dialog.getWindow().setLayout(FILL, FILL);
        if (!ContentResolver.SCHEME_FILE.equals(entry.video.getScheme())) player.openMediaRow(entry.video);
        reader.start();
        return dialog;
    }

    /** History stores only the visible anchor and folds, never another window, player or copy of the post. */
    private static final class Page {
        final Page previous;
        final Reply focus;
        final SparseBooleanArray folded = new SparseBooleanArray(0);
        int first, offset;

        Page(Page previous, Reply focus) {
            this.previous = previous;
            this.focus = focus;
        }
    }

    static final class ThreadDialog extends AlertDialog {
        private final Toolbar bar;
        private final ListView list;
        private final Comments comments;
        private final Runnable pauseVideo;
        private final FrameLayout header;
        private final View postHeader;
        private LinearLayout detail;
        private ReplyRow article;
        private TextView empty;

        ThreadDialog(Context context, Toolbar bar, ListView list, View postHeader, Comments comments, Runnable pauseVideo) {
            super(context, ScreenColors.THEME);
            this.bar = bar;
            this.list = list;
            this.comments = comments;
            this.pauseVideo = pauseVideo;
            this.postHeader = postHeader;
            header = new FrameLayout(context);
            header.addView(postHeader, FILL, WRAP);
            comments.open = this::open;
            list.addHeaderView(header);
            list.setAdapter(comments);
            bar.setNavigationOnClickListener(v -> onBackPressed());
        }

        private void open(Reply reply) {
            Page current = comments.page;
            current.first = list.getFirstVisiblePosition();
            View first = list.getChildAt(0);
            current.offset = first == null ? 0 : first.getTop() - list.getListPaddingTop();
            if (current.focus == null) pauseVideo.run();
            display(new Page(current, reply));
        }

        private void display(Page page) {
            Context context = list.getContext();
            Reply focus = page.focus;
            if (focus != null) {
                if (detail == null) {
                    detail = new LinearLayout(context);
                    detail.setOrientation(LinearLayout.VERTICAL);
                    article = new ReplyRow(context, comments, true);
                    detail.addView(article, FILL, WRAP);
                    divider(detail);
                    LinearLayout labels = new LinearLayout(context);
                    labels.setOrientation(LinearLayout.VERTICAL);
                    labels.setPaddingRelative(dp(context, 16), 0, dp(context, 16), 0);
                    detail.addView(labels, FILL, WRAP);
                    label(labels, 18, true).setText(L10n.t(context, "Comments"));
                    empty = label(labels, 16, false);
                    empty.setText(L10n.t(context, "No replies were saved."));
                }
                article.bind(focus, false, focus.depth, focus.depth);
                empty.setVisibility(focus.hasChildren() ? View.GONE : View.VISIBLE);
            }
            View target = focus == null ? postHeader : detail;
            if (target.getParent() != header) {
                header.removeAllViews();
                header.addView(target, FILL, WRAP);
            }
            String title = focus == null ? L10n.t(context, "Saved post") : L10n.t(context, "Saved comment");
            bar.setTitle(title);
            list.setAccessibilityPaneTitle(focus == null ? title : title + ", " + L10n.isolate(article.name.getText()));
            comments.page = page;
            comments.collectVisible();
            // Drop the previous page's selected row, focus and pending stable-ID scroll sync.
            list.setAdapter(comments);
            list.setSelectionFromTop(page.first, page.offset);
        }

        @Override public void onBackPressed() {
            Page previous = comments.page.previous;
            if (previous == null) super.onBackPressed();
            else display(previous);
        }
    }

    private static ParcelFileDescriptor openFile(Uri uri) {
        try {
            return ParcelFileDescriptor.open(new File(uri.getPath()), ParcelFileDescriptor.MODE_READ_ONLY);
        } catch (IOException | SecurityException unavailable) {
            return null;
        }
    }

    private static void closeFile(ParcelFileDescriptor file) {
        if (file != null) {
            try {
                file.close();
            } catch (IOException ignored) {
                // Already dismissed; no private path in the log.
            }
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(context.getResources().getDisplayMetrics().density * value);
    }

    private static TextView text(Context context, int size, boolean bold) {
        TextView view = new TextView(context);
        view.setTextSize(size);
        view.setTextColor(bold ? COLORS.title : COLORS.summary);
        if (bold) view.setTypeface(Typeface.DEFAULT_BOLD);
        return view;
    }

    private static TextView label(LinearLayout parent, int size, boolean heading) {
        Context context = parent.getContext();
        TextView view = text(context, size, heading);
        view.setPaddingRelative(0, dp(context, 6), 0, dp(context, 8));
        view.setAccessibilityHeading(heading);
        parent.addView(view, FILL, WRAP);
        return view;
    }

    private enum Reaction {
        LIKE("threads_icons_cotton_heart_outline_24"),
        REPOST("threads_icons_cotton_repost_circle_outline_24"),
        FORWARD("threads_icons_cotton_plane_horizontal_outline_24");

        final String drawable;
        Reaction(String drawable) { this.drawable = drawable; }
    }

    /** Read-only counts using the running Threads build's own artwork, including renamed packages. */
    static final class Metric extends TextView {
        private final Reaction reaction;
        private final boolean hasIcon;

        Metric(LinearLayout bar, int sp, Reaction reaction) {
            super(bar.getContext());
            this.reaction = reaction;
            Context context = getContext();
            setTextSize(sp);
            setTextColor(COLORS.summary);
            setGravity(Gravity.CENTER_VERTICAL);
            setPaddingRelative(0, dp(context, 5), dp(context, 14), dp(context, 3));
            int id = getResources().getIdentifier(reaction.drawable, "drawable", context.getPackageName());
            hasIcon = id != 0;
            if (hasIcon) {
                Drawable icon = context.getDrawable(id).mutate();
                icon.setTint(COLORS.summary);
                int size = dp(context, 18);
                icon.setBounds(0, 0, size, size);
                setCompoundDrawablePadding(dp(context, 4));
                setCompoundDrawablesRelative(icon, null, null, null);
            }
            setVisibility(GONE);
            bar.addView(this, WRAP, WRAP);
        }

        void bind(long count, NumberFormat numbers) {
            if (count < 0) {
                setVisibility(GONE);
                setText(null);
                setContentDescription(null);
                return;
            }
            String label;
            switch (reaction) {
                case LIKE: label = L10n.f(getContext(), "Saved likes: %1$d", count); break;
                case REPOST: label = L10n.f(getContext(), "Saved reposts: %1$d", count); break;
                case FORWARD: label = L10n.f(getContext(), "Saved forwards: %1$d", count); break;
                default: throw new AssertionError(reaction);
            }
            setText(hasIcon ? numbers.format(count) : label);
            setContentDescription(label);
            setVisibility(VISIBLE);
        }
    }

    private static void divider(LinearLayout parent) {
        View line = new View(parent.getContext());
        line.setBackgroundColor(COLORS.divider);
        parent.addView(line, FILL, dp(parent.getContext(), 1));
    }

    private static SavedAvatar avatar(LinearLayout row, int diameter) {
        Context context = row.getContext();
        SavedAvatar icon = new SavedAvatar(context);
        icon.setTextColor(COLORS.title);
        icon.setTextSize(diameter / 2);
        icon.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable disc = new GradientDrawable();
        disc.setShape(GradientDrawable.OVAL);
        disc.setColor(COLORS.dialog);
        icon.setBackground(disc);
        icon.setClipToOutline(true);
        icon.setGravity(Gravity.CENTER);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(dp(context, diameter), dp(context, diameter));
        size.setMarginEnd(dp(context, 10));
        row.addView(icon, size);
        return icon;
    }

    /** Inline controls remain reachable with touch, a keyboard or TalkBack, even while paused. */
    private static final class Player {
        final FrameLayout frame;
        final VideoView video;
        final ImageButton play;
        final SeekBar position;
        final TextView unavailable;
        final Runnable tick = this::update;
        boolean dragging;
        boolean playing;
        ParcelFileDescriptor file;

        Player(LinearLayout header) {
            Context context = header.getContext();
            frame = new FrameLayout(context);
            frame.setBackgroundColor(Color.BLACK);
            header.addView(frame, FILL, dp(context, 200));
            video = new VideoView(context);
            video.setFocusable(false);
            video.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            frame.addView(video, new FrameLayout.LayoutParams(FILL, FILL, Gravity.CENTER));

            LinearLayout controls = new LinearLayout(context);
            controls.setGravity(Gravity.CENTER_VERTICAL);
            controls.setPaddingRelative(dp(context, 4), dp(context, 8), dp(context, 4), 0);
            controls.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{Color.TRANSPARENT, 0xb8000000, 0xd9000000}));
            frame.addView(controls, new FrameLayout.LayoutParams(FILL, WRAP, Gravity.BOTTOM));
            play = new ImageButton(context, null, android.R.attr.borderlessButtonStyle);
            play.setPadding(0, 0, 0, 0);
            play.setColorFilter(Color.WHITE);
            play.setImageResource(android.R.drawable.ic_media_play);
            play.setContentDescription(L10n.t("Play"));
            play.setEnabled(false);
            controls.addView(play, dp(context, 48), dp(context, 48));
            position = new SeekBar(context);
            position.setContentDescription(L10n.t("Video position"));
            position.setEnabled(false);
            ColorStateList white = ColorStateList.valueOf(Color.WHITE);
            position.setThumbTintList(white);
            position.setProgressTintList(white);
            position.setProgressBackgroundTintList(ColorStateList.valueOf(0x99ffffff));
            controls.addView(position, new LinearLayout.LayoutParams(0, dp(context, 48), 1));
            unavailable = label(header, 16, false);
            unavailable.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            unavailable.setVisibility(View.GONE);

            play.setOnClickListener(v -> {
                if (playing) video.pause(); else video.start();
                playing(!playing);
            });
            position.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onStartTrackingTouch(SeekBar bar) { dragging = true; }
                @Override public void onStopTrackingTouch(SeekBar bar) {
                    dragging = false;
                    video.seekTo(bar.getProgress());
                }
                @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                    // Accessibility and keyboard seeks have no touch tracking callbacks.
                    if (fromUser && !dragging) video.seekTo(progress);
                }
            });
            video.setOnPreparedListener(media -> {
                play.setEnabled(true);
                int length = video.getDuration();
                position.setMax(Math.max(1, length));
                position.setEnabled(length > 0);
                if (video.getCurrentPosition() == 0) video.seekTo(1);
                playing(false);
            });
            video.setOnCompletionListener(media -> playing(false));
            video.setOnErrorListener((media, what, extra) -> {
                missing();
                return true;
            });
        }

        void openMediaRow(Uri uri) {
            if (ContentResolver.SCHEME_CONTENT.equals(uri.getScheme()) && MediaStore.AUTHORITY.equals(uri.getAuthority())) {
                video.setVideoURI(uri);
            } else missing();
        }

        void openFile(ParcelFileDescriptor descriptor) {
            file = descriptor;
            if (file == null) missing();
            else video.setVideoURI(Uri.fromFile(new File("/proc/self/fd", String.valueOf(file.getFd()))));
        }

        void pause() {
            video.pause();
            playing(false);
        }

        void playing(boolean value) {
            playing = value;
            play.setImageResource(playing ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play);
            play.setContentDescription(playing ? L10n.t("Pause") : L10n.t("Play"));
            update();
        }

        void update() {
            video.removeCallbacks(tick);
            if (!dragging) position.setProgress(video.getCurrentPosition());
            if (playing) video.postDelayed(tick, 500);
        }

        void missing() {
            frame.setVisibility(View.GONE);
            unavailable.setText(L10n.t("Video unavailable"));
            unavailable.setVisibility(View.VISIBLE);
            close();
        }

        void close() {
            video.removeCallbacks(tick);
            video.setOnPreparedListener(null);
            video.setOnCompletionListener(null);
            video.setOnErrorListener(null);
            video.suspend();
            closeFile(file);
            file = null;
        }
    }

    /** Stable IDs and expansion state belong to saved replies, never to recycled list positions. */
    static final class Comments extends BaseAdapter {
        private final NumberFormat numbers;
        private final RelativeDateTimeFormatter relative;
        private final DateFormat exact;
        private Post post = new Post();
        private int[] visible = new int[0];
        private Page page = new Page(null, null);
        private Consumer<Reply> open;
        private int count;

        Comments(Context context) {
            Locale locale = L10n.locale(context);
            numbers = NumberFormat.getIntegerInstance(locale);
            relative = RelativeDateTimeFormatter.getInstance(locale);
            exact = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale);
        }

        /** Derive age from the original posting time, never the time of the download. */
        void bindAge(TextView view, long posted, long now) {
            if (posted <= 0 || posted > now) {
                view.setVisibility(View.GONE);
                view.setText(null);
                view.setTooltipText(null);
                view.setContentDescription(null);
                return;
            }
            long seconds = now - posted;
            String age;
            if (seconds < 60) {
                age = relative.format(RelativeDateTimeFormatter.Direction.PLAIN, RelativeDateTimeFormatter.AbsoluteUnit.NOW);
            } else {
                long unit = seconds < 3600 ? 60 : seconds < 86400 ? 3600 : 86400;
                age = relative.format(seconds / unit, RelativeDateTimeFormatter.Direction.LAST,
                        unit == 60 ? RelativeDateTimeFormatter.RelativeUnit.MINUTES :
                        unit == 3600 ? RelativeDateTimeFormatter.RelativeUnit.HOURS : RelativeDateTimeFormatter.RelativeUnit.DAYS);
            }
            String timestamp = exact.format(new Date(posted * 1000));
            view.setText(age);
            view.setTooltipText(timestamp);
            view.setContentDescription(age + ", " + timestamp);
            view.setVisibility(View.VISIBLE);
        }

        void setPost(Post post) {
            this.post = post;
            visible = new int[post.replies.size()];
            page = new Page(null, null);
            collectVisible();
            notifyDataSetChanged();
        }

        private void collectVisible() {
            Reply focus = page.focus;
            int end = focus == null ? visible.length : focus.end;
            count = 0;
            for (int i = focus == null ? 0 : focus.index + 1; i < end; ) {
                visible[count++] = i;
                i = page.folded.get(i) ? post.replies.get(i).end : i + 1;
            }
        }

        private void toggle(Reply reply) {
            if (page.folded.get(reply.index)) page.folded.delete(reply.index);
            else page.folded.put(reply.index, true);
            collectVisible();
            notifyDataSetChanged();
        }

        @Override public int getCount() { return count; }
        @Override public Reply getItem(int index) { return post.replies.get(visible[index]); }
        @Override public long getItemId(int index) { return visible[index]; }
        @Override public boolean hasStableIds() { return true; }

        @Override public View getView(int index, View recycled, ViewGroup parent) {
            ReplyRow row = recycled == null ? new ReplyRow(parent.getContext(), this, false) : (ReplyRow) recycled;
            Reply reply = getItem(index);
            int base = page.focus == null ? 0 : page.focus.depth + 1;
            row.bind(reply, page.folded.get(reply.index), base, post.maxDepth);
            return row;
        }
    }

    /** Rails run behind avatars. Ancestor rails survive only where another sibling follows. */
    static final class ReplyRow extends LinearLayout {
        final SavedAvatar icon;
        final TextView name, age, body, date;
        final Metric likes, reposts, forwards;
        final Button toggle, expand;
        private final Comments adapter;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int inset, stride;
        private final boolean article;
        private int baseDepth, maxDepth;
        private float step;
        private boolean folded;
        private Reply reply;

        ReplyRow(Context context, Comments adapter, boolean article) {
            super(context);
            this.adapter = adapter;
            this.article = article;
            setWillNotDraw(false);
            setBaselineAligned(false);
            inset = dp(context, 16);
            stride = dp(context, 24);
            paint.setColor(COLORS.switchOff);
            paint.setStrokeWidth(dp(context, 1));
            setPaddingRelative(inset, dp(context, 8), inset, dp(context, 6));
            icon = avatar(this, 30);
            LinearLayout words = new LinearLayout(context);
            words.setOrientation(VERTICAL);
            addView(words, new LayoutParams(0, WRAP, 1));
            LinearLayout content = new LinearLayout(context);
            content.setOrientation(VERTICAL);
            words.addView(content, FILL, WRAP);
            LinearLayout byline = new LinearLayout(context);
            byline.setGravity(Gravity.CENTER_VERTICAL);
            content.addView(byline, FILL, WRAP);
            name = text(context, 15, true);
            name.setAccessibilityHeading(article);
            name.setMinHeight(dp(context, 30));
            name.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            byline.addView(name, new LayoutParams(0, WRAP, 1));
            age = text(context, 12, false);
            age.setPaddingRelative(dp(context, 6), 0, 0, 0);
            byline.addView(age, WRAP, WRAP);
            body = text(context, 16, false);
            body.setTextColor(COLORS.title);
            content.addView(body, FILL, WRAP);
            if (!article && adapter.open != null) {
                TypedValue background = new TypedValue();
                context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, background, true);
                content.setBackgroundResource(background.resourceId);
                content.setMinimumHeight(dp(context, 48));
                content.setFocusable(true);
                content.setScreenReaderFocusable(true);
                View.OnClickListener open = v -> adapter.open.accept(reply);
                content.setOnClickListener(open);
                content.setAccessibilityDelegate(OPEN_ACTION);
                // A dated byline has a long-press tooltip; its TextView consumes the short tap too.
                age.setOnClickListener(open);
                age.setFocusable(false);
                age.setAccessibilityDelegate(OPEN_ACTION);
            }
            date = article ? text(context, 13, false) : null;
            if (date != null) {
                date.setPaddingRelative(0, dp(context, 6), 0, 0);
                words.addView(date, FILL, WRAP);
            }
            LinearLayout metrics = new LinearLayout(context);
            words.addView(metrics, FILL, WRAP);
            likes = new Metric(metrics, 13, Reaction.LIKE);
            reposts = new Metric(metrics, 13, Reaction.REPOST);
            forwards = new Metric(metrics, 13, Reaction.FORWARD);
            toggle = new Button(context, null, android.R.attr.borderlessButtonStyle);
            toggle.setPadding(0, 0, 0, 0);
            toggle.setTextColor(COLORS.summary);
            addView(toggle, dp(context, 48), dp(context, 48));
            toggle.setOnClickListener(v -> toggleBranch());
            expand = new Button(context, null, android.R.attr.borderlessButtonStyle);
            expand.setAllCaps(false);
            expand.setTextSize(14);
            expand.setTextColor(COLORS.summary);
            expand.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            expand.setPaddingRelative(0, 0, dp(context, 8), 0);
            expand.setMinHeight(dp(context, 48));
            words.addView(expand, WRAP, WRAP);
            expand.setOnClickListener(v -> toggleBranch());
        }

        private static final View.AccessibilityDelegate OPEN_ACTION = new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.addAction(new AccessibilityNodeInfo.AccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK,
                        L10n.t(host.getContext(), "Open saved comment")));
            }
        };

        private void toggleBranch() {
            if (reply.hasChildren()) adapter.toggle(reply);
        }

        void bind(Reply item, boolean collapsed, int base, int deepest) {
            reply = item;
            folded = collapsed;
            baseDepth = base;
            maxDepth = deepest - base;
            icon.bind(name, reply.author);
            adapter.bindAge(age, reply.postedSeconds, System.currentTimeMillis() / 1000);
            if (date != null) {
                date.setText(age.getTooltipText());
                date.setVisibility(age.getVisibility());
            }
            body.setText(reply.body);
            body.setVisibility(reply.body.isEmpty() ? GONE : VISIBLE);
            likes.bind(reply.likes, adapter.numbers);
            reposts.bind(reply.reposts, adapter.numbers);
            forwards.bind(reply.forwards, adapter.numbers);
            boolean open = !article && item.hasChildren() && !folded;
            toggle.setVisibility(open ? VISIBLE : GONE);
            toggle.setText(open ? "\u2303" : null);
            toggle.setContentDescription(open
                    ? L10n.f(getContext(), "Collapse replies to %1$s", L10n.isolate(name.getText())) : null);
            expand.setVisibility(folded ? VISIBLE : GONE);
            if (folded) {
                int hidden = reply.end - reply.index - 1;
                String label = L10n.quantity(getContext(), hidden, "View %1$d reply", "View %1$d replies", hidden);
                expand.setText(label);
                expand.setContentDescription(label + ". " + L10n.f(getContext(), "Expand replies to %1$s",
                        L10n.isolate(name.getText())));
            } else {
                expand.setText(null);
                expand.setContentDescription(null);
            }
            requestLayout();
            invalidate();
        }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            // All rows use the same scale, even short branches. Keep room for text on narrow screens.
            int budget = Math.max(0, MeasureSpec.getSize(widthSpec) - dp(getContext(), 202));
            step = maxDepth == 0 ? 0 : Math.min(stride, (float) budget / maxDepth);
            int start = inset + Math.round((reply.depth - baseDepth) * step);
            if (getPaddingStart() != start) setPaddingRelative(start, getPaddingTop(), inset, getPaddingBottom());
            super.onMeasure(widthSpec, heightSpec);
        }

        private float center(int depth) {
            float start = inset + Math.round((depth - baseDepth) * step) + icon.getWidth() / 2f;
            return getLayoutDirection() == LAYOUT_DIRECTION_RTL ? getWidth() - start : start;
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (article) return;
            float mid = (icon.getTop() + icon.getBottom()) / 2f;
            for (Reply child = reply; child.depth > baseDepth; child = child.parent) {
                float x = center(child.parent.depth);
                if (child.nextSibling || child == reply)
                    canvas.drawLine(x, 0, x, child.nextSibling ? getHeight() : mid, paint);
                if (child == reply) canvas.drawLine(x, mid, center(child.depth), mid, paint);
            }
            if (reply.hasChildren()) {
                float x = center(reply.depth);
                if (folded) {
                    View words = (View) expand.getParent();
                    float y = words.getTop() + (expand.getTop() + expand.getBottom()) / 2f;
                    int gap = dp(getContext(), 4);
                    float end = getLayoutDirection() == LAYOUT_DIRECTION_RTL
                            ? words.getLeft() + expand.getRight() + gap : words.getLeft() + expand.getLeft() - gap;
                    canvas.drawLine(x, icon.getBottom(), x, y, paint);
                    canvas.drawLine(x, y, end, y, paint);
                } else {
                    canvas.drawLine(x, icon.getBottom(), x, getHeight(), paint);
                }
            }
        }
    }

    static final class Reply {
        final Reply parent;
        final int index, indent, depth;
        final String author, body;
        final long likes, postedSeconds, forwards, reposts;
        int end; // exclusive end of this subtree in saved order
        boolean nextSibling;

        Reply(Reply parent, int index, int indent, String author, String body, long likes, long postedSeconds, long forwards, long reposts) {
            this.reposts = reposts;
            this.forwards = forwards;
            this.parent = parent;
            this.index = index;
            this.indent = indent;
            depth = parent == null ? 0 : parent.depth + 1;
            this.author = author;
            this.body = body;
            this.likes = likes;
            this.postedSeconds = postedSeconds;
        }

        boolean hasChildren() { return end > index + 1; }
    }

    static final class Post {
        private static final String QUOTED_HEADER = "Quoted text\n\n";
        private static final String DATE_HEADER = "Saved reply dates\n\n";
        private static final String REPOST_HEADER = "Saved reposts\nPost: ";
        private static final String FORWARD_HEADER = "Saved forwards\nPost: ";
        private static final String COUNT_HEADER = "Saved likes\nPost: ";
        String author, caption;
        long likes = -1, forwards = -1, reposts = -1;
        int maxDepth;
        final List<Reply> replies = new ArrayList<>();

        /** PostTextFile headings are English on every phone. Blank lines inside a post are content. */
        static Post parse(String saved) {
            Post post = new Post();
            if (saved == null || saved.isEmpty()) return post;
            String text = saved.replace("\r\n", "\n").replace('\r', '\n');
            int end = text.length();
            while (end > 0 && text.charAt(end - 1) == '\n') end--;
            Fields headers = new Fields();
            boolean quoted = text.startsWith(QUOTED_HEADER);
            if (quoted) headers.at = QUOTED_HEADER.length();
            boolean reposted = text.startsWith(REPOST_HEADER);
            if (reposted) post.reposts = headers.header(text, end, REPOST_HEADER);
            boolean sent = text.startsWith(FORWARD_HEADER, headers.at);
            if (sent) post.forwards = headers.header(text, end, FORWARD_HEADER);
            boolean dates = text.startsWith(DATE_HEADER, headers.at);
            if (dates) headers.at += DATE_HEADER.length();
            boolean counts = text.startsWith(COUNT_HEADER, headers.at);
            if (counts) post.likes = headers.header(text, end, COUNT_HEADER);
            int at = headers.at;
            if (text.startsWith("Author\n", at)) {
                at += 7;
                int nameEnd = text.indexOf('\n', at);
                if (nameEnd < 0) nameEnd = end;
                if (nameEnd > at) post.author = text.substring(at, nameEnd);
                at = nameEnd;
                while (at < end && text.charAt(at) == '\n') at++;
            }
            if (text.startsWith("Post\n", at)) {
                at += 5;
                int boundary = text.lastIndexOf("\n\nReplies\n");
                int captionEnd = end;
                // A literal heading in a caption isn't a section unless a reply follows it.
                if (boundary >= at && bullet(text, boundary + "\n\nReplies\n".length(), end) >= 0) captionEnd = boundary;
                if (captionEnd > at) post.caption = quoted || counts || dates || sent || reposted
                        ? unquoteCaption(text, at, captionEnd) : text.substring(at, captionEnd);
                at = captionEnd == end ? end : captionEnd + 2;
            }
            if (text.startsWith("Replies\n", at)) post.readReplies(text, at + 8, end, counts, dates, sent, reposted, headers);
            else if (at < end && post.caption == null) post.caption = text.substring(at, end);
            return post;
        }

        /** Dated, counted and quoted archives quote a literal Replies heading or an existing "| " at line start. */
        private static String unquoteCaption(String text, int start, int end) {
            StringBuilder result = null;
            int copyFrom = start;
            for (int line = start; line < end; ) {
                if (text.startsWith("| ", line)) {
                    if (result == null) result = new StringBuilder(end - start);
                    result.append(text, copyFrom, line);
                    copyFrom = line + 2;
                }
                int next = text.indexOf('\n', line);
                if (next < 0) break;
                line = next + 1;
            }
            return result == null ? text.substring(start, end) : result.append(text, copyFrom, end).toString();
        }

        /** Start of the list marker after any nesting spaces, or -1 for a continuation. */
        private static int bullet(String text, int at, int end) {
            while (at < end && text.charAt(at) == ' ') at++;
            return at + 1 < end && text.charAt(at) == '-' && text.charAt(at + 1) == ' ' ? at : -1;
        }

        /** Only a decimal integer from the metadata field counts; never scrape numbers from prose. */
        private static long number(String text, int start, int end) {
            if (start == end) return -1;
            long value = 0;
            for (int i = start; i < end; i++) {
                int digit = text.charAt(i) - '0';
                if (digit < 0 || digit > 9 || value > (Long.MAX_VALUE - digit) / 10) return -1;
                value = 10 * value + digit;
            }
            return value;
        }

        /** Consume one metadata field at the cursor, leaving malformed fields in the reply's words. */
        private static final class Fields {
            int at;

            long header(String text, int end, String prefix) {
                int start = at + prefix.length();
                int next = text.indexOf('\n', start);
                if (next < 0) next = end;
                at = next;
                while (at < end && text.charAt(at) == '\n') at++;
                return number(text, start, next);
            }

            long take(String text, int lineEnd, String prefix) {
                if (!text.startsWith(prefix, at)) return -1;
                int token = at + prefix.length(), close = token;
                while (close < lineEnd && text.charAt(close) != ']') close++;
                if (close + 1 >= lineEnd || text.charAt(close + 1) != ' ') return -1;
                long value = number(text, token, close);
                if (value >= 0 || (close == token + 1 && text.charAt(token) == '?')) at = close + 2;
                return value;
            }
        }

        /**
         * Whether a new reply starts here. In a file with dates or counts every other line of a reply
         * is quoted, so a bullet is one. A plain file isn't: there a bullet under a reply is a list
         * its author typed unless it names someone.
         */
        private static boolean startsReply(String text, int at, int end, boolean quoted) {
            int marker = bullet(text, at, end);
            if (marker < 0) return false;
            if (quoted || marker == at) return true;
            int newline = text.indexOf('\n', at);
            return LoadedReplies.readsAsReply(text, at, newline < 0 ? end : Math.min(end, newline));
        }

        private void readReplies(String text, int at, int end, boolean counts, boolean dates, boolean sent, boolean reposted, Fields fields) {
            boolean quoted = counts || dates || sent || reposted;
            Reply previous = null;
            while (at < end && !Thread.currentThread().isInterrupted()) {
                int marker = bullet(text, at, end);
                int indent = marker < 0 ? 0 : marker - at;
                int start = marker < 0 ? at : marker + 2;
                int newline = text.indexOf('\n', start);
                int lineEnd = newline < 0 ? end : Math.min(end, newline);
                at = lineEnd + 1;
                fields.at = start;
                long posted = dates && marker >= 0 ? fields.take(text, lineEnd, "[posted: ") : -1;
                long savedLikes = counts && marker >= 0 ? fields.take(text, lineEnd, "[likes: ") : -1;
                long savedForwards = sent && marker >= 0 ? fields.take(text, lineEnd, "[forwards: ") : -1;
                long savedReposts = reposted && marker >= 0 ? fields.take(text, lineEnd, "[reposts: ") : -1;
                start = fields.at;
                String name = null;
                if (start < lineEnd && text.charAt(start) == '@') {
                    int colon = start + 1;
                    while (colon < lineEnd && !Character.isWhitespace(text.charAt(colon)) && text.charAt(colon) != ':') colon++;
                    if (colon > start + 1 && colon + 1 < lineEnd && text.startsWith(": ", colon)) {
                        name = text.substring(start, colon);
                        if (name.equals(LoadedReplies.NO_AUTHOR)) name = null;
                        start = colon + 2;
                    }
                }
                StringBuilder multiline = null;
                while (at < end && !startsReply(text, at, end, quoted)) {
                    if (multiline == null) multiline = new StringBuilder().append(text, start, lineEnd);
                    int body = at;
                    while (body < end && body - at < indent + 2 && text.charAt(body) == ' ') body++;
                    newline = text.indexOf('\n', body);
                    lineEnd = newline < 0 ? end : Math.min(end, newline);
                    if (body - at == indent + 2 && text.startsWith("| ", body)
                            && (quoted || LoadedReplies.quotedInPlainFile(text, body + 2, lineEnd))) body += 2;
                    multiline.append('\n').append(text, body, lineEnd);
                    at = lineEnd + 1;
                }
                Reply parent = previous, closed = null;
                while (parent != null && parent.indent >= indent) {
                    parent.end = replies.size();
                    closed = parent;
                    parent = parent.parent;
                }
                if (closed != null) closed.nextSibling = true;
                String body = multiline == null ? text.substring(start, lineEnd) : multiline.toString();
                previous = new Reply(parent, replies.size(), indent, name, body, savedLikes, posted <= 0 ? -1 : posted, savedForwards, savedReposts);
                replies.add(previous);
                maxDepth = Math.max(maxDepth, previous.depth);
            }
            for (; previous != null; previous = previous.parent) previous.end = replies.size();
        }
    }
}
