package dev.coloros17.gboard.extension.stickers;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.util.LruCache;
import android.view.*;
import android.widget.*;
import dev.coloros17.gboard.extension.drawable.CouiGlassKeyDrawable;
import dev.coloros17.gboard.extension.drawable.CouiVectorIcons;
import dev.coloros17.gboard.extension.theme.ColorOs17Palette;
import dev.coloros17.gboard.extension.theme.ColorOs17Prefs;
import java.io.File;
import java.util.function.Consumer;

final class StickerTray extends LinearLayout {
    private static final LruCache<String, Bitmap> CACHE = new LruCache<>(48);
    private final GridView grid;
    private final LinearLayout empty;
    private final TextView title, action;
    private final boolean vietnamese;
    private final int ink;
    private final Drawable addBackground;
    private File pending;

    static int dp(Context c, int size) {
        return Math.round(c.getResources().getDisplayMetrics().density * size);
    }

    private int px(int n) { return dp(getContext(), n); }
    private String label(String vi, String en) { return vietnamese ? vi : en; }

    private static int keyboardColor(View keys, int fallback) {
        for (View v=keys; v!=null; v=v.getParent() instanceof View ? (View)v.getParent() : null) {
            Drawable bg = v.getBackground();
            if (bg instanceof ColorDrawable) {
                int color = ((ColorDrawable)bg).getColor();
                if (Color.alpha(color) == 255) return color;
            } else if (bg instanceof GradientDrawable) {
                ColorStateList fill = ((GradientDrawable)bg).getColor();
                if (fill != null && Color.alpha(fill.getDefaultColor()) == 255) return fill.getDefaultColor();
            }
        }
        return fallback;
    }

    StickerTray(Context c, View keys, int headerHeight, Runnable close, Runnable add, Consumer<File> select) {
        super(c);
        Configuration config = getResources().getConfiguration();
        vietnamese = "vi".equals(config.getLocales().get(0).getLanguage());
        boolean night = (config.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        int fallback = night ? 0xff202124 : 0xfff1f3f4;
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            fallback = c.getColor(night ? android.R.color.system_neutral1_900 : android.R.color.system_neutral1_50);
        }
        int background = keyboardColor(keys, fallback);
        boolean dark = Color.luminance(background) < .36f;
        ColorOs17Prefs.Config cfg = ColorOs17Prefs.snapshot(c);
        ColorOs17Palette palette = ColorOs17Palette.resolve(c, cfg);
        ink = cfg.enabled ? palette.primaryText : (dark ? 0xffe3e5e8 : 0xff303134);
        setOrientation(VERTICAL);
        setClickable(true);
        setBackgroundColor(headerHeight > 0 ? Color.TRANSPARENT : background);
        setPadding(px(6), 0, px(6), px(4));

        LinearLayout bar = new LinearLayout(c);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        addView(bar, new LayoutParams(-1, Math.max(px(48), headerHeight)));
        ImageView back = new ImageView(c);
        back.setImageDrawable(CouiVectorIcons.create(CouiVectorIcons.ICON_BACK_ARROW,
                getResources().getDisplayMetrics().density, ink, 22f));
        back.setScaleType(ImageView.ScaleType.CENTER);
        back.setContentDescription(label("Quay lại bàn phím", "Back to keyboard"));
        back.setBackground(button(cfg, palette));
        addBackground = button(cfg, palette);
        back.setOnClickListener(v -> {
            if (pending == null) close.run();
            else confirm(null);
        });
        bar.addView(back, new LayoutParams(px(48), px(48)));
        title = text("", 19, ink);
        title.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        title.setTypeface(Typeface.DEFAULT);
        title.setSingleLine();
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        title.setPadding(px(4),0,0,0);
        bar.addView(title, new LayoutParams(0, -1, 1));
        action = text("", 28, ink);
        action.setMinWidth(px(48));
        action.setPadding(px(8), 0, px(8), 0);
        action.setOnClickListener(v -> {
            File file = pending;
            if (file == null) add.run();
            else removeSticker(file);
        });
        bar.addView(action, new LayoutParams(-2, px(48)));

        empty = new LinearLayout(c);
        empty.setGravity(Gravity.CENTER);
        empty.setVisibility(GONE);
        empty.setOnClickListener(v -> add.run());
        TextView prompt = text(label("Nhấn + để chọn ảnh", "Tap + to choose photos"), 14, ink);
        prompt.setAlpha(.72f);
        empty.addView(prompt);
        addView(empty, new LayoutParams(-1, 0, 1));

        grid = new GridView(c);
        grid.setNumColumns(GridView.AUTO_FIT);
        grid.setColumnWidth(px(68));
        grid.setHorizontalSpacing(px(7));
        grid.setVerticalSpacing(px(7));
        grid.setPadding(0, px(3), 0, px(6));
        grid.setClipToPadding(false);
        grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        grid.setSelector(new ColorDrawable(Color.TRANSPARENT));
        grid.setOnItemClickListener((parent, view, index, id) -> {
            if (pending != null) confirm(null);
            else select.accept((File) parent.getItemAtPosition(index));
        });
        grid.setOnItemLongClickListener((parent, view, index, id) -> {
            confirm((File) parent.getItemAtPosition(index));
            return true;
        });
        addView(grid, new LayoutParams(-1, 0, 1));
        confirm(null);
    }

    private TextView text(String value, int size, int color) {
        TextView v = new TextView(getContext());
        v.setGravity(Gravity.CENTER);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setText(value);
        v.setIncludeFontPadding(false);
        return v;
    }

    private Drawable button(ColorOs17Prefs.Config cfg, ColorOs17Palette palette) {
        float density = getResources().getDisplayMetrics().density;
        CouiGlassKeyDrawable bg = new CouiGlassKeyDrawable(null,
                CouiGlassKeyDrawable.ROLE_CIRCLE_PILL, density, null, null, false);
        boolean contour = cfg.contourEnabled && cfg.keyContourEnabled;
        bg.updateStyle(palette.circlePillFill, palette.modifierActivatedFill, px(18),
                contour ? palette.circleContourLineAlpha : 0f,
                contour ? palette.circleInnerGlowAlpha : 0f,
                palette.dark, palette.keyShadowColor, cfg.version);
        return new InsetDrawable(bg, px(8));
    }

    private Drawable tile(int color, int radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(px(radius));
        return new RippleDrawable(ColorStateList.valueOf(0x33808080), bg, null);
    }

    private void confirm(File file) {
        pending = file;
        boolean normal = file == null;
        title.setText(normal ? label("Nhãn dán", "Stickers") : label("Xóa sticker này?", "Delete sticker?"));
        action.setText(normal ? "+" : label("Xóa", "Delete"));
        action.setTextSize(normal ? 25 : 15);
        action.setContentDescription(normal ? label("Thêm ảnh", "Add images") : label("Xóa", "Delete"));
        action.setBackground(normal ? addBackground : tile(0x22ef5261, 24));
        action.setTextColor(normal ? ink : (Color.luminance(ink) > .5f ? 0xffffafb5 : 0xffb3261e));
        grid.invalidateViews();
    }

    private void removeSticker(File file) {
        confirm(null);
        StickerStore.IO.execute(() -> {
            boolean deleted = file.delete();
            if (deleted) dev.coloros17.gboard.extension.settings.AutoBackup.changed(getContext(), 2);
            CACHE.remove(file.getPath());
            StickerStore.MAIN.post(() -> {
                if (!isAttachedToWindow()) return;
                if (!deleted) Toast.makeText(getContext(), label("Không xóa được", "Delete failed"),
                        Toast.LENGTH_SHORT).show();
                refresh();
            });
        });
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        refresh();
    }

    void refresh() {
        Context app = getContext().getApplicationContext();
        StickerStore.IO.execute(() -> {
            File[] files = StickerStore.list(app);
            StickerStore.MAIN.post(() -> {
                if (!isAttachedToWindow()) return;
                grid.setVisibility(files.length == 0 ? GONE : VISIBLE);
                empty.setVisibility(files.length == 0 ? VISIBLE : GONE);
                grid.setAdapter(new BaseAdapter() {
                    public int getCount() { return files.length; }
                    public File getItem(int i) { return files[i]; }
                    public long getItemId(int i) { return i; }
                    public View getView(int i, View old, ViewGroup parent) {
                        ImageView cell = (ImageView) old;
                        if (cell == null) {
                            cell = new ImageView(parent.getContext());
                            cell.setLayoutParams(new AbsListView.LayoutParams(-1, dp(getContext(), 76)));
                            int p = dp(getContext(), 6);
                            cell.setPadding(p, p, p, p);
                            cell.setScaleType(ImageView.ScaleType.FIT_CENTER);
                        }
                        cell.setBackground(tile(files[i].equals(pending) ? 0x55ef5261 : Color.TRANSPARENT, 17));
                        cell.setContentDescription("Sticker " + (i + 1));
                        bind(cell, files[i].getPath());
                        return cell;
                    }
                });
                confirm(null);
            });
        });
    }

    private static void bind(ImageView cell, String path) {
        cell.setTag(path);
        Bitmap cached = CACHE.get(path);
        cell.setImageBitmap(cached);
        if (cached != null) return;
        StickerStore.IO.execute(() -> {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = 4;
            Bitmap bitmap = BitmapFactory.decodeFile(path, options);
            if (bitmap == null) return;
            CACHE.put(path, bitmap);
            StickerStore.MAIN.post(() -> {
                if (path.equals(cell.getTag())) cell.setImageBitmap(bitmap);
            });
        });
    }
}
