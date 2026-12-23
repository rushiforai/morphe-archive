/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.settings;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.preference.Preference;
import android.text.TextUtils;
import android.text.format.DateUtils;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.hushgram.extension.instagram.download.KeptInstants;
import app.hushgram.extension.shared.L10n;
import app.hushgram.extension.shared.Utils;
import app.hushgram.extension.shared.ui.Dim;

/**
 * The page Save Instants lists its Instants on: each one's picture, who sent it, when, and whether
 * it's a photo or a video. A tap saves one to the phone and a long press takes it off the list.
 */
@SuppressWarnings("deprecation") // Preference is what the settings page builds on.
final class KeptInstantsPage {
    /** How big a row's picture is. */
    static final int MARK_DP = 56;

    final Dialog dialog;
    final ListView list;
    final TextView hint;
    final TextView empty;
    private final ScreenColors palette = ScreenColors.current();
    private final Rows rows;
    private final Preference row;

    private KeptInstantsPage(Context context, Preference row) {
        this.row = row;
        dialog = new Dialog(context, palette.theme());
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(palette.background);

        LinearLayout bar = new LinearLayout(context);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPaddingRelative(Dim.dp(4), Dim.dp(4), Dim.dp(4), Dim.dp(4));
        bar.addView(iconButton(context, SettingsIcons.BACK, L10n.t(context, "Back"), v -> dialog.dismiss()),
                new LinearLayout.LayoutParams(Dim.dp(48), Dim.dp(48)));
        TextView title = new TextView(context);
        title.setText(L10n.t(context, "Instants to save"));
        title.setTextColor(palette.title);
        title.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setPaddingRelative(Dim.dp(8), 0, 0, 0);
        title.setAccessibilityHeading(true);
        bar.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        bar.addView(iconButton(context, SettingsIcons.DELETE, L10n.t(context, "Clear the Instants list"), v ->
                HushgramPreferenceFragment.clearKeptInstants(row, row, this::read)),
                new LinearLayout.LayoutParams(Dim.dp(48), Dim.dp(48)));
        root.addView(bar);

        hint = new TextView(context);
        hint.setText(L10n.t(context, "Tap one to save it. Hold it to take it off the list."));
        hint.setTextColor(palette.summary);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        hint.setPaddingRelative(Dim.dp(18), 0, Dim.dp(18), Dim.dp(8));
        hint.setVisibility(View.GONE);
        root.addView(hint);

        FrameLayout body = new FrameLayout(context);
        list = new ListView(context);
        list.setDivider(null);
        list.setCacheColorHint(Color.TRANSPARENT);
        list.setClipToPadding(false);
        rows = new Rows(context, palette);
        list.setAdapter(rows);
        list.setOnItemClickListener((parent, view, position, id) -> save(rows.getItem(position)));
        list.setOnItemLongClickListener((parent, view, position, id) -> {
            remove(rows.getItem(position));
            return true;
        });
        body.addView(list, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        empty = new TextView(context);
        empty.setTextColor(palette.summary);
        empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(Dim.dp(32), Dim.dp(32), Dim.dp(32), Dim.dp(32));
        empty.setCompoundDrawablePadding(Dim.dp(12));
        Drawable nothing = SettingsIcons.icon(context, SettingsIcons.STORIES, palette.hint);
        nothing.setBounds(0, 0, Dim.dp(40), Dim.dp(40));
        empty.setCompoundDrawablesRelative(null, nothing, null, null);
        body.addView(empty, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));
        list.setEmptyView(empty);
        root.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        SettingsDialog.keepOffTheBars(root);
        FocusRest.on(root);
        dialog.setContentView(root);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(palette.background));
            palette.paintBars(window);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) window.setNavigationBarContrastEnforced(false);
        }
    }

    /** Opens the page over the settings, from the list's row. */
    static KeptInstantsPage open(Context context, Preference row) {
        KeptInstantsPage page = new KeptInstantsPage(context, row);
        page.empty.setText(L10n.t(context, "Reading the list…"));
        page.read();
        page.dialog.show();
        return page;
    }

    /** Reads the list off the main thread, since the first read comes from a file. */
    private void read() {
        Context application = dialog.getContext().getApplicationContext();
        if (!Utils.runOnBackgroundThread(() -> {
            List<KeptInstants.Row> read = KeptInstants.entries(application);
            Utils.runOnMainThread(() -> show(read));
        })) {
            show(KeptInstants.entries(application));
        }
    }

    private void show(List<KeptInstants.Row> read) {
        rows.set(read);
        hint.setVisibility(read.isEmpty() ? View.GONE : View.VISIBLE);
        String summary = HushgramPreferenceFragment.keptInstantsSummary(read.size());
        empty.setText(summary);
        row.setSummary(summary);
    }

    private void save(KeptInstants.Row instant) {
        Context context = dialog.getContext();
        if (!KeptInstants.save(context.getApplicationContext(), instant)) {
            Utils.showToastShort(L10n.t(context, "Download failed"));
        }
    }

    private void remove(KeptInstants.Row instant) {
        Context application = dialog.getContext().getApplicationContext();
        KeptInstants.remove(application, instant.id);
        show(KeptInstants.entries(application));
    }

    private ImageButton iconButton(Context context, String icon, String label, View.OnClickListener tap) {
        ImageButton button = new ImageButton(context);
        Drawable drawable = SettingsIcons.icon(context, icon, palette.title);
        drawable.setBounds(0, 0, Dim.dp(24), Dim.dp(24));
        button.setImageDrawable(drawable);
        button.setPadding(Dim.dp(12), Dim.dp(12), Dim.dp(12), Dim.dp(12));
        button.setBackground(ripple(palette));
        button.setContentDescription(label);
        button.setOnClickListener(tap);
        return button;
    }

    private static RippleDrawable ripple(ScreenColors palette) {
        return new RippleDrawable(ColorStateList.valueOf(ScreenColors.half(palette.heading)), null, new ColorDrawable(Color.WHITE));
    }

    /** What an Instant is and how long ago it was sent. */
    static String what(KeptInstants.Row instant, long now) {
        String ago = DateUtils.getRelativeTimeSpanString(instant.time, now, DateUtils.MINUTE_IN_MILLIS).toString();
        return instant.video ? L10n.f("Video, %s", ago) : L10n.f("Photo, %s", ago);
    }

    /** The list's rows: the Instant's picture, then who and when. */
    static final class Rows extends BaseAdapter {
        private final Context context;
        private final ScreenColors palette;
        private List<KeptInstants.Row> shown = Collections.emptyList();
        /** The pictures shown on this page, by Instant, up to about 4 MB. */
        private final LruCache<String, Bitmap> pictures = new LruCache<String, Bitmap>(4 * 1024 * 1024) {
            @Override protected int sizeOf(String key, Bitmap value) {
                return value.getByteCount();
            }
        };
        /** The Instants whose picture is on its way or couldn't be fetched, so none is asked for twice. */
        private final Set<String> asked = new HashSet<>();

        Rows(Context context, ScreenColors palette) {
            this.context = context;
            this.palette = palette;
        }

        void set(List<KeptInstants.Row> instants) {
            shown = instants;
            notifyDataSetChanged();
        }

        @Override public int getCount() {
            return shown.size();
        }

        @Override public KeptInstants.Row getItem(int position) {
            return shown.get(position);
        }

        @Override public long getItemId(int position) {
            return position;
        }

        @Override public View getView(int position, View reused, ViewGroup parent) {
            LinearLayout row = reused instanceof LinearLayout ? (LinearLayout) reused : make();
            KeptInstants.Row instant = shown.get(position);
            LinearLayout words = (LinearLayout) row.getChildAt(1);
            ((TextView) words.getChildAt(0)).setText(instant.owner.isEmpty() ? L10n.t("Unknown account") : "@" + instant.owner);
            ((TextView) words.getChildAt(1)).setText(what(instant, System.currentTimeMillis()));
            showPicture((ImageView) row.getChildAt(0), instant);
            return row;
        }

        /** Shows [instant]'s picture in [mark], or an icon until it's fetched. A recycled row keeps its new one's. */
        private void showPicture(ImageView mark, KeptInstants.Row instant) {
            String id = instant.id;
            mark.setTag(id);
            Bitmap cached = pictures.get(id);
            if (cached != null) {
                put(mark, cached);
                return;
            }
            mark.setScaleType(ImageView.ScaleType.FIT_CENTER);
            mark.setPadding(Dim.dp(16), Dim.dp(16), Dim.dp(16), Dim.dp(16));
            mark.setImageDrawable(SettingsIcons.icon(context, instant.video ? SettingsIcons.PLAYBACK : SettingsIcons.STORIES,
                    palette.summary));
            if (!asked.add(id)) return;
            Context application = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            int size = Dim.dp(MARK_DP);
            Utils.runOnBackgroundThread(() -> {
                Bitmap bitmap = KeptInstants.picture(application, instant, size);
                if (bitmap == null) return;
                Utils.runOnMainThread(() -> {
                    pictures.put(id, bitmap);
                    // Pushed out of the cache later, it may be asked for again.
                    asked.remove(id);
                    // The row it was asked for may be another Instant's by now, and another row this one's.
                    if (id.equals(mark.getTag())) put(mark, bitmap);
                    else notifyDataSetChanged();
                });
            });
        }

        private static void put(ImageView mark, Bitmap picture) {
            mark.setScaleType(ImageView.ScaleType.CENTER_CROP);
            mark.setPadding(0, 0, 0, 0);
            mark.setImageBitmap(picture);
        }

        private LinearLayout make() {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(Dim.dp(72));
            row.setPaddingRelative(Dim.dp(16), Dim.dp(8), Dim.dp(16), Dim.dp(8));
            row.setBackground(ripple(palette));

            ImageView mark = new ImageView(context);
            GradientDrawable well = new GradientDrawable();
            well.setColor(palette.card);
            well.setCornerRadius(Dim.dp(14));
            mark.setBackground(well);
            mark.setClipToOutline(true);
            // The words beside it say what the row is.
            mark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams space = new LinearLayout.LayoutParams(Dim.dp(MARK_DP), Dim.dp(MARK_DP));
            space.setMarginEnd(Dim.dp(12));
            row.addView(mark, space);

            LinearLayout words = new LinearLayout(context);
            words.setOrientation(LinearLayout.VERTICAL);
            words.addView(line(palette.title, 16));
            words.addView(line(palette.summary, 13));
            row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            return row;
        }

        private TextView line(int color, int size) {
            TextView line = new TextView(context);
            line.setTextColor(color);
            line.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
            line.setSingleLine(true);
            line.setEllipsize(TextUtils.TruncateAt.END);
            return line;
        }
    }
}
