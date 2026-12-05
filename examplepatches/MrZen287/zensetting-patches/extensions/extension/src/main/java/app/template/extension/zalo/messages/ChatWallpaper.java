package app.template.extension.zalo.messages;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.LinearLayout;

import app.template.extension.zalo.settings.ZenPrefs;
import app.template.extension.zalo.ui.ZaloUi;

/** Shared background for chat lists and the empty Fold pane. */
public final class ChatWallpaper extends Drawable {
    static final String MODE = "zen_chat_wallpaper_mode";
    static final String DOODLE = "doodle";
    static final String CUSTOM = "custom";
    private static final String PLAIN = "zen_chat_wallpaper_plain";
    private static final String PATTERN = "zen_chat_wallpaper_pattern";
    private static Bitmap doodle;
    private final View themeSource;
    private final SharedPreferences prefs;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Matrix placement = new Matrix();
    private String image;
    private Bitmap custom;
    private BitmapShader tile;

    ChatWallpaper(View themeSource) {
        this.themeSource = themeSource;
        prefs = ZenPrefs.of(themeSource.getContext());
    }

    static void bind(View root) {
        int id = root.getResources().getIdentifier("chatlinelist", "id", root.getContext().getPackageName());
        View list = id == 0 ? null : root.findViewById(id);
        if (list == null) {
            root.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override public void onLayoutChange(View view, int l, int t, int r, int b,
                        int oldL, int oldT, int oldR, int oldB) {
                    View found = id == 0 ? null : root.findViewById(id);
                    if (found != null) {
                        root.removeOnLayoutChangeListener(this);
                        install(found);
                    }
                }
            });
        } else {
            install(list);
        }
    }

    private static void install(View list) {
        ChatWallpaper wallpaper = new ChatWallpaper(list);
        Drawable original = list.getBackground();
        Runnable sync = () -> {
            if (ZenPrefs.stockAppearance(list.getContext()) || wallpaper.useNative()) {
                if (list.getBackground() == wallpaper) setBackground(list, original);
            } else {
                if (list.getBackground() != wallpaper) setBackground(list, wallpaper);
                wallpaper.invalidateSelf();
            }
        };
        sync.run();
        watch(list, wallpaper.prefs, sync);
    }

    private static void setBackground(View view, Drawable drawable) {
        int start = view.getPaddingStart(), top = view.getPaddingTop();
        int end = view.getPaddingEnd(), bottom = view.getPaddingBottom();
        view.setBackground(drawable);
        view.setPaddingRelative(start, top, end, bottom);
    }

    static void watch(View view, SharedPreferences prefs, Runnable refresh) {
        SharedPreferences.OnSharedPreferenceChangeListener change = (settings, key) -> {
            if (MODE.equals(key) || PLAIN.equals(key) || PATTERN.equals(key)
                    || FoldArtworkPicker.IMAGE.equals(key) || ZenPrefs.STOCK_APPEARANCE.equals(key)) {
                view.post(refresh);
            }
        };
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View attached) {
                prefs.registerOnSharedPreferenceChangeListener(change);
                refresh.run();
            }
            @Override public void onViewDetachedFromWindow(View detached) {
                prefs.unregisterOnSharedPreferenceChangeListener(change);
            }
        });
        if (view.isAttachedToWindow()) prefs.registerOnSharedPreferenceChangeListener(change);
    }

    private boolean useNative() {
        return !CUSTOM.equals(prefs.getString(MODE, DOODLE)) && !prefs.getBoolean(PLAIN, false)
            && !prefs.getBoolean(PATTERN, true);
    }

    public static void addOptions(LinearLayout list, Context context, boolean dark, boolean vietnamese) {
        SharedPreferences prefs = ZenPrefs.of(context);
        ZaloUi.toggleRow(list, context, vietnamese ? "Mặc định" : "Default", "wallpaper",
            prefs.getBoolean(PLAIN, false), dark, (button, checked) ->
                prefs.edit().putBoolean(PLAIN, checked).putString(MODE, DOODLE).apply());
        ZaloUi.toggleRow(list, context, "Doodle", "wallpaper",
            prefs.getBoolean(PATTERN, true), dark, (button, checked) ->
                prefs.edit().putBoolean(PATTERN, checked).putString(MODE, DOODLE).apply());
        View custom = ZaloUi.row(context, vietnamese ? "Tùy chọn" : "Custom",
            ZaloUi.zdsIcon(context, "wallpaper", dark), true, dark, null);
        custom.setOnClickListener(anchor -> FoldArtworkPicker.pick(context));
        list.addView(custom);
    }

    @Override public void draw(Canvas canvas) {
        Context context = themeSource.getContext();
        boolean dark = ZaloUi.isDarkMode(context, themeSource);
        Rect bounds = getBounds();
        if (bounds.isEmpty()) return;
        boolean plain = prefs.getBoolean(PLAIN, false);
        boolean pattern = prefs.getBoolean(PATTERN, true);
        String chosen = CUSTOM.equals(prefs.getString(MODE, DOODLE)) ? prefs.getString(FoldArtworkPicker.IMAGE, null) : null;
        if (!java.util.Objects.equals(image, chosen)) {
            image = chosen;
            custom = null;
            if (chosen != null) {
                try {
                    custom = FoldArtworkPicker.decode(context, android.net.Uri.parse(chosen));
                } catch (java.io.IOException | RuntimeException ignored) {
                    // Fall back to the selected colors if the image is no longer available.
                }
            }
        }
        paint.setShader(null);
        paint.setColor(plain || !pattern ? (dark ? 0xFF000000 : 0xFFFFFFFF) : dark ? 0xFF0A0A0A : 0xFFFCEDE3);
        canvas.drawRect(bounds, paint);
        if (custom != null) {
            float scale = Math.max(bounds.width() / (float) custom.getWidth(), bounds.height() / (float) custom.getHeight());
            placement.setScale(scale, scale);
            placement.postTranslate(bounds.centerX() - custom.getWidth() * scale / 2,
                bounds.centerY() - custom.getHeight() * scale / 2);
            int save = canvas.save();
            canvas.clipRect(bounds);
            canvas.drawBitmap(custom, placement, paint);
            canvas.restoreToCount(save);
        } else if (pattern) {
            if (tile == null) {
                if (doodle == null) {
                    try (java.io.InputStream in = context.getAssets().open("zen_chat_doodle.png")) {
                        Bitmap mask = BitmapFactory.decodeStream(in);
                        if (mask != null) {
                            int width = mask.getWidth(), height = mask.getHeight();
                            int[] pixels = new int[width * height];
                            mask.getPixels(pixels, 0, width, 0, 0, width, height);
                            for (int i = 0; i < pixels.length; i++) {
                                // WhatsApp stores coverage in grayscale, with an opaque alpha channel.
                                pixels[i] = ((pixels[i] & 0xFF) << 24) | 0x00FFFFFF;
                            }
                            doodle = Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888);
                            mask.recycle();
                        }
                    } catch (java.io.IOException ignored) { return; }
                }
                if (doodle == null) return;
                tile = new BitmapShader(doodle, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
            }
            float scale = 360f * context.getResources().getDisplayMetrics().density / doodle.getWidth();
            placement.setScale(scale, scale);
            tile.setLocalMatrix(placement);
            paint.setShader(tile);
            paint.setColorFilter(new android.graphics.PorterDuffColorFilter(
                dark ? (plain ? 0xFF353535 : 0xFF211915) : (plain ? 0xFFE5E5E5 : 0xFFEDD4C5),
                android.graphics.PorterDuff.Mode.SRC_IN));
            canvas.drawRect(bounds, paint);
            paint.setColorFilter(null);
            paint.setShader(null);
        }
    }

    @Override public void setAlpha(int alpha) { }
    @Override public void setColorFilter(ColorFilter filter) { }
    @Override public int getOpacity() { return android.graphics.PixelFormat.OPAQUE; }
}
