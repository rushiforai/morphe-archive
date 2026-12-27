package dev.jason.gboardpatches.extension.vietextras;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;
import android.util.LruCache;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** The stickers for a grid, most recently used first. Some can be marked as selected. */
final class StickerGrid extends BaseAdapter {
    private static final ExecutorService WORKERS = Executors.newFixedThreadPool(2);
    private static final LruCache<String, Bitmap> THUMBNAILS =
            new LruCache<String, Bitmap>(20 * 1024 * 1024) {
                @Override
                protected int sizeOf(String id, Bitmap bitmap) {
                    return bitmap.getAllocationByteCount();
                }
            };

    /** Before the stickers: these words as one, in each look. Null if there are none. */
    String words;
    /** In the order they were selected. */
    final Set<String> selected = new LinkedHashSet<>();
    private final Context context;
    private final int cell;
    private final int padding;
    private final KeyboardTheme theme;
    private List<String> ids = new ArrayList<>();
    /** Those with a white edge. */
    Set<String> outlined = new HashSet<>();

    StickerGrid(Context context, int cell, int padding, KeyboardTheme theme) {
        this.context = context;
        this.cell = cell;
        this.padding = padding;
        this.theme = theme;
        reload();
        // What the first swipe will reveal is ready before the finger gets there.
        for (String id : ids.subList(0, Math.min(ids.size(), 40))) {
            if (THUMBNAILS.get(key(id)) == null) load(id, key(id), null);
        }
    }

    /** The same sticker is two pictures, with the edge and without. */
    private static String key(String id, boolean outlined) {
        return outlined ? id + "+" : id;
    }

    private String key(String id) {
        return key(id, outlined.contains(id));
    }

    /** Puts the picture of a sticker into a view that will not be used for anything else. */
    static void show(Context context, String id, ImageView view) {
        boolean edge = StickerStore.outlined(context).contains(id);
        String key = key(id, edge);
        Bitmap cached = THUMBNAILS.get(key);
        if (cached != null) {
            view.setImageBitmap(cached);
            return;
        }
        WORKERS.execute(() -> {
            Bitmap ready = picture(context, id, key, edge);
            if (ready != null) KeyboardHost.MAIN.post(() -> view.setImageBitmap(ready));
        });
    }

    /** From the memory, or made now. Null if it cannot be read. */
    private static Bitmap picture(Context context, String id, String key, boolean edge) {
        Bitmap ready = THUMBNAILS.get(key);
        if (ready != null) return ready;
        try {
            ready = StickerStore.thumbnail(context, id, edge);
        } catch (IOException e) {
            Log.w(KeyboardHost.TAG, "No picture for " + id, e);
        }
        if (ready == null) return null;
        ready.prepareToDraw();
        THUMBNAILS.put(key, ready);
        return ready;
    }

    private int before() {
        return words == null ? 0 : TextSticker.looks();
    }

    /** The look at this place, or -1 for a sticker. */
    int lookAt(int position) {
        return position < before() ? position : -1;
    }

    void reload() {
        outlined = StickerStore.outlined(context);
        ids = StickerStore.list(context);
        selected.retainAll(ids);
        notifyDataSetChanged();
    }

    List<String> all() {
        return ids;
    }

    void toggle(String id) {
        if (!selected.remove(id)) selected.add(id);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return before() + ids.size();
    }

    @Override
    public String getItem(int position) {
        return ids.get(position - before());
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View recycled, ViewGroup parent) {
        Cell view = recycled instanceof Cell ? (Cell) recycled : new Cell();
        int look = lookAt(position);
        if (look >= 0) {
            view.mark.setVisibility(View.GONE);
            String key = look + ":" + words;
            if (key.equals(view.key)) return view;
            view.key = key;
            view.image.animate().cancel();
            view.image.setAlpha(1f);
            view.image.setImageBitmap(TextSticker.draw(words, look, Math.max(64, cell)));
            return view;
        }
        String id = getItem(position);
        view.mark.setVisibility(selected.contains(id) ? View.VISIBLE : View.GONE);
        String key = key(id);
        if (key.equals(view.key) && view.image.getDrawable() != null) return view;
        view.key = key;
        view.image.animate().cancel();
        Bitmap cached = THUMBNAILS.get(key);
        view.image.setAlpha(cached == null ? 0f : 1f);
        view.image.setImageBitmap(cached);
        if (cached == null) load(id, key, view);
        return view;
    }

    private void load(String id, String key, Cell view) {
        boolean edge = outlined.contains(id);
        WORKERS.execute(() -> {
            // Scrolled past already.
            if (view != null && !key.equals(view.key)) return;
            Bitmap bitmap = picture(context, id, key, edge);
            if (view == null || bitmap == null) return;
            KeyboardHost.MAIN.post(() -> {
                if (!key.equals(view.key)) return;
                view.image.setImageBitmap(bitmap);
                view.image.animate().alpha(1f).setDuration(120);
            });
        });
    }

    private final class Cell extends FrameLayout {
        final ImageView image;
        final ImageView mark;
        volatile String key;

        Cell() {
            super(StickerGrid.this.context);
            setLayoutParams(new AbsListView.LayoutParams(cell, cell));
            setForeground(PanelIcons.ripple(
                    KeyboardTheme.withAlpha(theme.text, 30), padding * 2f));
            image = new ImageView(getContext());
            image.setPadding(padding, padding, padding, padding);
            addView(image);
            mark = new ImageView(getContext());
            mark.setScaleType(ImageView.ScaleType.CENTER);
            mark.setImageDrawable(PanelIcons.glyph(PanelIcons.CHECK, theme.accent, padding * 5));
            mark.setBackground(KeyboardHost.rounded(
                    KeyboardTheme.withAlpha(theme.background, 170), padding * 2f));
            mark.setContentDescription("Đã chọn");
            addView(mark);
        }
    }
}
