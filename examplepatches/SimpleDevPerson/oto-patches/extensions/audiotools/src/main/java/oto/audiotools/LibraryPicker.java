package oto.audiotools;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.Filter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import oto.settings.OtoDialogs;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

final class LibraryPicker extends BaseAdapter {
    private final TextView count;
    private final List<OtoLibrary.Song> library;
    private List<OtoLibrary.Song> visible;
    private final Filter filter = new Filter() {
        @Override protected FilterResults performFiltering(CharSequence query) {
            String[] words = OtoLibrary.normalize(query == null ? "" : query).split("\\s+");
            List<OtoLibrary.Song> matches = new ArrayList<>();
            for (OtoLibrary.Song song : library) {
                boolean match = true;
                for (String word : words) {
                    if (!song.search.contains(word)) {
                        match = false;
                        break;
                    }
                }
                if (match) matches.add(song);
            }
            FilterResults result = new FilterResults();
            result.values = matches;
            result.count = matches.size();
            return result;
        }

        @Override protected void publishResults(CharSequence query, FilterResults result) {
            @SuppressWarnings("unchecked") List<OtoLibrary.Song> matches = (List<OtoLibrary.Song>) result.values;
            if (matches == null) return;
            visible = matches;
            updateCount();
            notifyDataSetChanged();
        }
    };

    private LibraryPicker(TextView count, List<OtoLibrary.Song> library) {
        this.count = count;
        this.library = library;
        visible = library;
        updateCount();
    }

    private void updateCount() {
        int size = visible.size();
        count.setText(size == 1 ? "1 brano" : size + " brani");
    }

    static void show(ToolPage context, List<OtoLibrary.Song> library, Consumer<OtoLibrary.Song> select) {
        LinearLayout form = OtoDialogs.form(context);
        EditText search = OtoDialogs.inputField(form, InputType.TYPE_CLASS_TEXT);
        search.setHint("Titolo, artista o album");
        search.setContentDescription("Cerca per titolo, artista o album");
        form.setFocusableInTouchMode(true);
        form.requestFocus();

        TextView count = label(context, 0x7f150403, 1);
        count.setPadding(0, ToolPage.dp(context, 10), 0, ToolPage.dp(context, 8));
        form.addView(count);
        LibraryPicker adapter = new LibraryPicker(count, library);
        ListView list = new ListView(context);
        list.setAdapter(adapter);
        list.setDivider(null);
        list.setItemsCanFocus(false);
        FrameLayout results = new FrameLayout(context);
        form.addView(results, new LinearLayout.LayoutParams(-1, 0, 1));
        results.addView(list, new FrameLayout.LayoutParams(-1, -1));
        TextView empty = new TextView(context);
        empty.setText("Nessun brano trovato");
        empty.setTextAppearance(0x7f150403);
        empty.setPadding(0, ToolPage.dp(context, 12), 0, ToolPage.dp(context, 12));
        empty.setGravity(Gravity.CENTER);
        results.addView(empty, new FrameLayout.LayoutParams(-1, -1));
        list.setEmptyView(empty);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter.filter(s.toString(), ignored -> list.setSelection(0));
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        list.setOnItemClickListener((items, row, position, id) -> {
            OtoLibrary.Song song = adapter.getItem(position);
            context.closePanel();
            select.accept(song);
        });
        context.showPanel("Scegli un brano", form);
    }

    @Override public int getCount() { return visible.size(); }
    @Override public OtoLibrary.Song getItem(int position) { return visible.get(position); }
    @Override public long getItemId(int position) { return position; }

    @Override public View getView(int position, View recycled, ViewGroup parent) {
        SongRow row = recycled == null ? new SongRow(parent.getContext()) : (SongRow) recycled;
        OtoLibrary.Song song = getItem(position);
        row.title.setText(song.title);
        row.detail.setText(song.detail);
        row.detail.setVisibility(song.detail.isEmpty() ? View.GONE : View.VISIBLE);
        bindCover(row.cover, song.nativeSong);
        return row;
    }

    private static void bindCover(ImageView cover, Object song) {
        // Linked to the native artwork loader by the ABX patch.
    }

    private static TextView label(Context context, int appearance, int lines) {
        TextView label = new TextView(context);
        label.setTextAppearance(appearance);
        label.setMaxLines(lines);
        label.setEllipsize(TextUtils.TruncateAt.END);
        return label;
    }

    private static final class SongRow extends LinearLayout {
        final ImageView cover;
        final TextView title;
        final TextView detail;

        SongRow(Context context) {
            super(context);
            setGravity(Gravity.CENTER_VERTICAL);
            int gap = ToolPage.dp(context, 12);
            setPaddingRelative(0, gap / 2, 0, gap / 2);
            cover = new ImageView(context);
            cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
            cover.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(ToolPage.color(context, 0x7f040179, Color.DKGRAY));
            shape.setCornerRadius(ToolPage.dp(context, 10));
            cover.setBackground(shape);
            cover.setClipToOutline(true);
            int size = ToolPage.dp(context, 52);
            LayoutParams coverSize = new LayoutParams(size, size);
            coverSize.setMarginEnd(gap);
            addView(cover, coverSize);
            LinearLayout labels = new LinearLayout(context);
            labels.setOrientation(VERTICAL);
            title = label(context, 0x7f150405, 1);
            detail = label(context, 0x7f150403, 1);
            labels.addView(title);
            labels.addView(detail);
            addView(labels, new LayoutParams(0, -2, 1));
        }
    }
}
