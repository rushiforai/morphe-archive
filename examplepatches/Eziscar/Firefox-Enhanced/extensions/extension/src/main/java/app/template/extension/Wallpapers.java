package app.template.extension;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/** A "Custom" section inside Firefox's wallpaper page, holding the two newest own photos. */
public final class Wallpapers {
    private Wallpapers() {}

    /** Called while the page's scrolling column is being built, before its first group. */
    public static void section(Object composer, Object onSelect, Object selected) {
        Compose.view(composer, context -> {
            View section = new Section(context, onSelect, selected);
            section.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return section;
        });
    }

    private static File photo(Context context, int slot) {
        return new File(new File(context.getFilesDir(), "fxmods_wallpapers"), slot + ".png");
    }

    /** The new photo becomes the first; the first becomes the second; the old second goes. */
    static String add(Context context, Uri uri) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            try (InputStream in = context.getContentResolver().openInputStream(uri)) {
                BitmapFactory.decodeStream(in, null, options);
            }
            options.inSampleSize = 1;
            while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > 3000) {
                options.inSampleSize *= 2;
            }
            options.inJustDecodeBounds = false;
            Bitmap bitmap;
            try (InputStream in = context.getContentResolver().openInputStream(uri)) {
                bitmap = BitmapFactory.decodeStream(in, null, options);
            }
            if (bitmap == null) return "Could not read that picture.";
            File first = photo(context, 1);
            first.getParentFile().mkdirs();
            if (first.exists()) {
                Files.move(first.toPath(), photo(context, 2).toPath(),
                        StandardCopyOption.REPLACE_EXISTING);
            }
            try (OutputStream out = new FileOutputStream(first)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            }
            return "Added. Tap it to use it.";
        } catch (Exception e) {
            return "Could not add the picture: " + e.getMessage();
        }
    }

    /** White buttons and text on a dark photo, dark ones on a light photo. */
    private static boolean isLight(File source) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 8;
        Bitmap bitmap = BitmapFactory.decodeFile(source.getPath(), options);
        if (bitmap == null) return false;
        // The top and bottom quarters, where the header and the toolbar sit.
        long sum = 0;
        int count = 0;
        for (int y = 0; y < bitmap.getHeight(); y += 4) {
            if (y > bitmap.getHeight() / 4 && y < bitmap.getHeight() * 3 / 4) continue;
            for (int x = 0; x < bitmap.getWidth(); x += 4) {
                int pixel = bitmap.getPixel(x, y);
                sum += (Color.red(pixel) * 299 + Color.green(pixel) * 587
                        + Color.blue(pixel) * 114) / 1000;
                count++;
            }
        }
        return count > 0 && sum / count > 140;
    }

    private static String nameOf(File source) {
        return "fxmods_custom_v2_" + source.lastModified();
    }

    /** Copies the photo to where Firefox looks for wallpapers. Slow, so not on the main thread. */
    private static boolean prepare(Context context, File source) throws java.io.IOException {
        File folder = new File(new File(context.getFilesDir(), "wallpapers"), nameOf(source));
        folder.mkdirs();
        for (String file : new String[] {"portrait.png", "landscape.png", "thumbnail.png"}) {
            File target = new File(folder, file);
            if (target.length() != source.length()) {
                Files.copy(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        }
        return isLight(source);
    }

    /**
     * Hands the prepared photo to the page's own "selected" action, so Firefox shows it at once,
     * with its usual message.
     */
    private static void use(Context context, File source, boolean light, Object onSelect,
            Object selected) {
        try {
            String name = nameOf(source);
            // Firefox tints the homepage buttons and text with these.
            Long text = light ? 0xFF15141AL : 0xFFFBFBFEL;
            Long cardLight = 0xE6FFFFFFL;
            Long cardDark = 0xE62B2A33L;
            context.getSharedPreferences("fenix_preferences", Context.MODE_PRIVATE).edit()
                    .putString("pref_key_current_wallpaper", name)
                    .putLong("pref_key_current_wallpaper_text_color", text)
                    .putLong("pref_key_current_wallpaper_card_color_light", cardLight)
                    .putLong("pref_key_current_wallpaper_card_color_dark", cardDark)
                    .apply();

            Constructor<?> create = selected.getClass().getConstructors()[0];
            for (Constructor<?> c : selected.getClass().getConstructors()) {
                if (c.getParameterTypes().length == 7) create = c;
            }
            Class<?>[] types = create.getParameterTypes();
            Object collection = Reflect.field(selected, types[1].getName());
            @SuppressWarnings({"unchecked", "rawtypes"})
            Object ready = Enum.valueOf((Class) types[5], "Downloaded");
            Object wallpaper = create.newInstance(
                    name, collection, text, cardLight, cardDark, ready, ready);
            Method choose = onSelect.getClass().getMethod("invoke", Object.class);
            choose.setAccessible(true);
            choose.invoke(onSelect, wallpaper);
        } catch (Exception e) {
            android.util.Log.w("FirefoxMods", "Could not set the wallpaper", e);
            Toast.makeText(context, "Could not set the wallpaper.", Toast.LENGTH_LONG).show();
        }
    }

    /** Small pictures of the photos, so opening the page doesn't decode them again. */
    private static final java.util.HashMap<String, Bitmap> THUMBNAILS = new java.util.HashMap<>();

    private static Bitmap thumbnail(File file) {
        String key = file.getPath() + file.lastModified();
        Bitmap found = THUMBNAILS.get(key);
        if (found == null) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = 4;
            found = BitmapFactory.decodeFile(file.getPath(), options);
            THUMBNAILS.put(key, found);
        }
        return found;
    }

    /**
     * Drawn with the measurements of Firefox's own wallpaper tiles: 80dp wide, 1.1 times as wide
     * as tall, 8dp corners, a small shadow and a 4dp ring around the one in use. The tiles are
     * kept; choosing one only fades the ring over, with the usual press ripple.
     */
    private static final class Section extends LinearLayout {
        private final float dp;
        private final boolean large;
        private final Object onSelect, selected;
        /** Photo tiles and the wallpaper name each one stands for. */
        private final java.util.LinkedHashMap<ImageView, String> tiles = new java.util.LinkedHashMap<>();
        private String built = "";
        private final SharedPreferences prefs;
        private final SharedPreferences.OnSharedPreferenceChangeListener watcher;

        Section(Context context, Object onSelect, Object selected) {
            super(context);
            this.onSelect = onSelect;
            this.selected = selected;
            dp = context.getResources().getDisplayMetrics().density;
            large = context.getResources().getConfiguration().screenWidthDp >= 600;
            prefs = context.getSharedPreferences("fenix_preferences", Context.MODE_PRIVATE);
            // Moves the ring when one of Firefox's own wallpapers is chosen.
            watcher = (changed, key) -> {
                if ("pref_key_current_wallpaper".equals(key)) mark(true);
            };
            setOrientation(VERTICAL);
            setPadding(0, 0, 0, px(large ? 40 : 32));
            setClipChildren(false);
            setClipToPadding(false);
            render();
        }

        private int px(float value) {
            return Math.round(value * dp);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            prefs.registerOnSharedPreferenceChangeListener(watcher);
            mark(false);
        }

        @Override
        protected void onDetachedFromWindow() {
            prefs.unregisterOnSharedPreferenceChangeListener(watcher);
            super.onDetachedFromWindow();
        }

        @Override
        public void onWindowFocusChanged(boolean focused) {
            super.onWindowFocusChanged(focused);
            // Coming back from the photo picker.
            if (focused) render();
        }

        /** Builds the tiles, only when the photos themselves have changed. */
        private void render() {
            Context context = getContext();
            String photos = "1:" + photo(context, 1).lastModified()
                    + " 2:" + photo(context, 2).lastModified();
            if (photos.equals(built)) {
                mark(false);
                return;
            }
            built = photos;
            removeAllViews();
            tiles.clear();
            int accent = accent(context);
            TextView title = new TextView(context);
            title.setText("Custom");
            title.setTextSize(16);
            title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            title.setTextColor(Reflect.themed(context, android.R.attr.textColorPrimary, 0xFF888888));
            title.setPadding(0, 0, 0, px(large ? 16 : 12));
            addView(title);

            LinearLayout row = new LinearLayout(context);
            row.setClipChildren(false);
            row.setClipToPadding(false);
            TextView plus = new TextView(context);
            plus.setText("+");
            plus.setTextSize(28);
            plus.setGravity(Gravity.CENTER);
            plus.setTextColor(accent);
            plus.setContentDescription("Add a photo");
            GradientDrawable back = new GradientDrawable();
            back.setColor(Reflect.system(context, Reflect.night(context)
                    ? "system_neutral1_800" : "system_neutral1_100",
                    Reflect.night(context) ? 0xFF2B2930 : 0xFFECE6F0));
            back.setCornerRadius(8 * dp);
            plus.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33888888), back, null));
            plus.setOnClickListener(v -> context.startActivity(new Intent()
                    .setClassName(context, FirefoxMods.OptionActivity.class.getName())
                    .setAction("custom_wallpaper")));
            tile(row, plus);

            for (int slot = 1; slot <= 2; slot++) {
                File file = photo(context, slot);
                if (!file.exists()) continue;
                ImageView image = new ImageView(context);
                image.setImageBitmap(thumbnail(file));
                image.setScaleType(ImageView.ScaleType.CENTER_CROP);
                image.setContentDescription("Your photo " + slot);
                image.setClipToOutline(true);
                image.setOutlineProvider(new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, Outline shape) {
                        shape.setRoundRect(0, 0, view.getWidth(), view.getHeight(), 8 * dp);
                    }
                });
                GradientDrawable ring = new GradientDrawable();
                ring.setCornerRadius(8 * dp);
                ring.setStroke(px(4), accent);
                ring.setAlpha(0);
                GradientDrawable shape = new GradientDrawable();
                shape.setColor(Color.WHITE);
                shape.setCornerRadius(8 * dp);
                image.setForeground(new LayerDrawable(new Drawable[] {ring,
                        new RippleDrawable(ColorStateList.valueOf(0x40FFFFFF), null, shape)}));
                tiles.put(image, nameOf(file));
                image.setOnClickListener(v -> choose(image, file));
                tile(row, image);
            }
            addView(row);
            mark(false);
        }

        /** The ring moves at once; the files are copied behind it. */
        private void choose(ImageView image, File file) {
            ring(tiles.get(image), true);
            Context context = getContext();
            new Thread(() -> {
                try {
                    boolean light = prepare(context, file);
                    post(() -> use(context, file, light, onSelect, selected));
                } catch (Exception e) {
                    android.util.Log.w("FirefoxMods", "Could not set the wallpaper", e);
                    post(() -> mark(true));
                }
            }).start();
        }

        private void mark(boolean smooth) {
            ring(prefs.getString("pref_key_current_wallpaper", ""), smooth);
        }

        private void ring(String current, boolean smooth) {
            for (java.util.Map.Entry<ImageView, String> tile : tiles.entrySet()) {
                Drawable ring = ((LayerDrawable) tile.getKey().getForeground()).getDrawable(0);
                int wanted = tile.getValue().equals(current) ? 255 : 0;
                if (ring.getAlpha() == wanted) continue;
                if (smooth) {
                    ObjectAnimator.ofInt(ring, "alpha", ring.getAlpha(), wanted)
                            .setDuration(250).start();
                } else {
                    ring.setAlpha(wanted);
                }
            }
        }

        private void tile(LinearLayout row, View view) {
            view.setElevation(3 * dp);
            LayoutParams size = new LayoutParams(px(80), px(80 / 1.1f));
            size.setMarginEnd(px(large ? 16 : 12));
            row.addView(view, size);
        }

        private static int accent(Context context) {
            int attr = context.getResources()
                    .getIdentifier("colorPrimary", "attr", context.getPackageName());
            int fallback = Reflect.themed(context, android.R.attr.colorAccent, 0xFF7B61FF);
            return attr == 0 ? fallback : Reflect.themed(context, attr, fallback);
        }
    }
}
