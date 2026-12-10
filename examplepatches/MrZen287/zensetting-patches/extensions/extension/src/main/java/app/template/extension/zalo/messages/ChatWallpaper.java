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
    private static final int CUSTOM_IMAGE_DARK_OVERLAY = 0x4D000000; // 30% black
    static final String MODE = "zen_chat_wallpaper_mode";
    static final String DOODLE = "doodle";
    static final String CUSTOM = "custom";
    private static final String PLAIN = "zen_chat_wallpaper_plain";
    private static final String PATTERN = "zen_chat_wallpaper_pattern";
    private static final String ACTIVE = "zen_wallpaper_active";
    static final String APPLY_TO_LIST = "zen_chat_wallpaper_apply_list";
    static final String FADE = "zen_chat_wallpaper_fade";
    private static final int DEFAULT_FADE = 30;
    private static final String TELEGRAM = "telegram";
    private static final String CAT = "cat";
    private static final java.util.Map<String, Bitmap> masks = new java.util.HashMap<>();
    private Bitmap doodle;
    private String tileKind;
    private final View themeSource;
    private final boolean forConversationList;
    private final Rect wallpaperViewport = new Rect();
    private final int[] viewLocation = new int[2];
    private final int[] paneLocation = new int[2];
    private final SharedPreferences prefs;
    private boolean dark;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Matrix placement = new Matrix();
    private String image;
    private Bitmap custom;
    private BitmapShader tile;

    ChatWallpaper(View themeSource) {
        this(themeSource, false);
    }

    ChatWallpaper(View themeSource, boolean forConversationList) {
        this.themeSource = themeSource;
        this.forConversationList = forConversationList;
        prefs = ZenPrefs.of(themeSource.getContext());
        syncTheme();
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

    public static void installWithFallback(View view, int fallbackColor) {
        if (view == null) return;
        view.setBackgroundColor(fallbackColor);
        install(view);
    }

    private static final int INSTALLED_TAG = 0x7e0f0334;
    private static final int LIST_INSTALLED_TAG = 0x7e0f0335;

    /** Applies the shared wallpaper behind the conversation list when enabled in wallpaper options. */
    public static void bindConversationList(View messagesRoot) {
        if (messagesRoot == null || Boolean.TRUE.equals(messagesRoot.getTag(LIST_INSTALLED_TAG))) return;
        messagesRoot.setTag(LIST_INSTALLED_TAG, Boolean.TRUE);
        ChatWallpaper wallpaper = new ChatWallpaper(messagesRoot, true);
        Drawable originalRootBg = messagesRoot.getBackground();
        java.util.WeakHashMap<View, Drawable> originalChildBgs = new java.util.WeakHashMap<>();
        Runnable sync = () -> {
            Context ctx = messagesRoot.getContext();
            boolean glassList = app.template.extension.zalo.navigation.ZenLiquidGlass.isChatBubbleGlassActive(ctx);
            boolean enabled = !ZenPrefs.stockAppearance(ctx)
                && (glassList || (wallpaper.prefs.getBoolean(ACTIVE, true)
                    && wallpaper.prefs.getBoolean(APPLY_TO_LIST, false)));
            if (!enabled) {
                if (messagesRoot.getBackground() == wallpaper) setBackground(messagesRoot, originalRootBg);
                restoreConversationRowGlass(messagesRoot);
                for (java.util.Map.Entry<View, Drawable> entry : new java.util.ArrayList<>(originalChildBgs.entrySet())) {
                    View v = entry.getKey();
                    if (v != null && v.getBackground() instanceof android.graphics.drawable.ColorDrawable cd
                            && cd.getColor() == android.graphics.Color.TRANSPARENT) {
                        setBackground(v, entry.getValue());
                    }
                }
                originalChildBgs.clear();
            } else {
                if (messagesRoot.getBackground() != wallpaper) setBackground(messagesRoot, wallpaper);
                clearListOpaqueSurfaces(messagesRoot, originalChildBgs, 0, glassList);
                if (glassList) {
                    applyConversationRowGlass(messagesRoot, ZaloUi.isDarkMode(ctx, messagesRoot));
                } else {
                    restoreConversationRowGlass(messagesRoot);
                }
                wallpaper.invalidateSelf();
            }
        };
        sync.run();
        watch(messagesRoot, wallpaper.prefs, sync);
        View.OnAttachStateChangeListener lifecycle = new View.OnAttachStateChangeListener() {
            private long lastGlassPassMs;
            private final android.view.ViewTreeObserver.OnPreDrawListener beforeDraw = () -> {
                if (ThanosEffect.isDissolving()) return true;
                wallpaper.syncTheme();
                Context ctx = messagesRoot.getContext();
                boolean glassList = app.template.extension.zalo.navigation.ZenLiquidGlass.isChatBubbleGlassActive(ctx);
                boolean enabled = !ZenPrefs.stockAppearance(ctx)
                    && (glassList || (wallpaper.prefs.getBoolean(ACTIVE, true)
                        && wallpaper.prefs.getBoolean(APPLY_TO_LIST, false)));
                if (enabled) {
                    if (messagesRoot.getBackground() != wallpaper) setBackground(messagesRoot, wallpaper);
                    long now = android.os.SystemClock.uptimeMillis();
                    if (now - lastGlassPassMs >= 160L) {
                        lastGlassPassMs = now;
                        clearListOpaqueSurfaces(messagesRoot, originalChildBgs, 0, glassList);
                        if (glassList) {
                            applyConversationRowGlass(messagesRoot, ZaloUi.isDarkMode(ctx, messagesRoot));
                        } else {
                            restoreConversationRowGlass(messagesRoot);
                        }
                    }
                } else if (messagesRoot.getBackground() == wallpaper) {
                    sync.run();
                }
                return true;
            };
            private android.view.ViewTreeObserver observer;

            @Override public void onViewAttachedToWindow(View view) {
                observer = view.getViewTreeObserver();
                observer.addOnPreDrawListener(beforeDraw);
            }

            @Override public void onViewDetachedFromWindow(View view) {
                if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(beforeDraw);
                observer = null;
            }
        };
        messagesRoot.addOnAttachStateChangeListener(lifecycle);
        if (messagesRoot.isAttachedToWindow()) lifecycle.onViewAttachedToWindow(messagesRoot);
    }

    private static void clearListOpaqueSurfaces(View view, java.util.WeakHashMap<View, Drawable> saved,
            int depth, boolean glassRowCardsActive) {
        if (!(view instanceof android.view.ViewGroup group) || depth > 5) return;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof app.template.extension.zalo.navigation.liquidglass.LiquidGlassView) continue;
            Object tag = child.getTag();
            if ("zen_folders".equals(tag)) continue;
            String name = child.getClass().getName();
            if (name.contains("ActionBar") || name.contains("Tab") || name.contains("Header")) continue;
            Drawable bg = child.getBackground();
            if (bg instanceof ConversationGlassRowDrawable) continue;
            if (bg instanceof android.graphics.drawable.ColorDrawable cd
                    && android.graphics.Color.alpha(cd.getColor()) >= 240) {
                saved.putIfAbsent(child, bg);
                setBackground(child, new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
            }
            if (isScrollableList(child)) {
                if (!glassRowCardsActive && child instanceof android.view.ViewGroup listGroup) {
                    for (int r = 0; r < listGroup.getChildCount(); r++) {
                        View row = listGroup.getChildAt(r);
                        if (row.isSelected() || row.isActivated()) continue;
                        Drawable rowBg = row.getBackground();
                        if (rowBg instanceof ConversationGlassRowDrawable) continue;
                        if (rowBg instanceof android.graphics.drawable.ColorDrawable rcd
                                && android.graphics.Color.alpha(rcd.getColor()) >= 240) {
                            saved.putIfAbsent(row, rowBg);
                            setBackground(row, new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
                        }
                    }
                }
                continue;
            }
            clearListOpaqueSurfaces(child, saved, depth + 1, glassRowCardsActive);
        }
    }

    private static boolean isScrollableList(View view) {
        if (view == null) return false;
        if (view instanceof android.widget.AbsListView) return true;
        for (Class<?> c = view.getClass(); c != null && c != View.class; c = c.getSuperclass()) {
            String n = c.getName();
            if (n.contains("RecyclerView") || n.contains("ListView")) return true;
        }
        return false;
    }

    private static void applyConversationRowGlass(View root, boolean dark) {
        applyConversationRowGlass(root, dark, 0);
    }

    private static void applyConversationRowGlass(View view, boolean dark, int depth) {
        if (view == null || depth > 6) return;
        String name = view.getClass().getName();
        if (name.contains("TabMsgCommonItem") || name.contains("TabMsg") && name.contains("Item")) {
            styleRowAsGlassCard(view, dark);
            return;
        }
        if (!(view instanceof android.view.ViewGroup group)) return;
        if (isScrollableList(view)) {
            if (group.getClipToPadding()) group.setClipToPadding(false);
            float density = view.getResources().getDisplayMetrics().density;
            int minRowH = Math.round(44 * density);
            for (int r = 0; r < group.getChildCount(); r++) {
                View row = group.getChildAt(r);
                if (row == null || !row.isShown() || row.getHeight() < minRowH) continue;
                styleRowAsGlassCard(row, dark);
            }
            return;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            applyConversationRowGlass(group.getChildAt(i), dark, depth + 1);
        }
    }

    private static void styleRowAsGlassCard(View row, boolean dark) {
        float density = row.getResources().getDisplayMetrics().density;
        boolean selected = row.isSelected() || row.isActivated();
        Drawable current = row.getBackground();
        if (current instanceof ConversationGlassRowDrawable card) {
            card.updateLook(dark, selected);
        } else {
            setBackground(row, new ConversationGlassRowDrawable(current, dark, selected, density));
        }
        if (row instanceof android.view.ViewGroup rowGroup) {
            int maxDivH = Math.max(2, Math.round(2 * density));
            for (int c = 0; c < rowGroup.getChildCount(); c++) {
                View sub = rowGroup.getChildAt(c);
                if (sub == null) continue;
                if (!(sub instanceof android.view.ViewGroup)
                        && sub.getHeight() > 0 && sub.getHeight() <= maxDivH
                        && sub.getVisibility() == View.VISIBLE) {
                    sub.setVisibility(View.INVISIBLE);
                } else if (sub.getBackground() instanceof android.graphics.drawable.ColorDrawable cd
                        && android.graphics.Color.alpha(cd.getColor()) >= 200) {
                    setBackground(sub, new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
                }
            }
        }
    }

    private static void restoreConversationRowGlass(View view) {
        restoreConversationRowGlass(view, 0);
    }

    private static void restoreConversationRowGlass(View view, int depth) {
        if (view == null || depth > 6) return;
        if (view.getBackground() instanceof ConversationGlassRowDrawable card) {
            setBackground(view, card.original);
            return;
        }
        if (!(view instanceof android.view.ViewGroup group)) return;
        for (int i = 0; i < group.getChildCount(); i++) {
            restoreConversationRowGlass(group.getChildAt(i), depth + 1);
        }
    }

    private static final class ConversationGlassRowDrawable extends Drawable {
        final Drawable original;
        private boolean dark;
        private boolean selected;
        private final float insetH;
        private final float insetV;
        private final float radius;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.RectF rect = new android.graphics.RectF();
        private int lastW = -1;
        private int lastH = -1;

        ConversationGlassRowDrawable(Drawable original, boolean dark, boolean selected, float density) {
            this.original = original;
            this.dark = dark;
            this.selected = selected;
            this.insetH = 10f * density;
            this.insetV = 4.5f * density;
            this.radius = 22f * density;
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setStrokeWidth(Math.max(1f, 1.0f * density));
            applyPalette();
        }

        void updateLook(boolean dark, boolean selected) {
            if (this.dark == dark && this.selected == selected) return;
            this.dark = dark;
            this.selected = selected;
            applyPalette();
            lastW = -1;
            invalidateSelf();
        }

        private void applyPalette() {
            if (dark) {
                // Ultra-clear crystal dark glass matching reference screenshot
                fillPaint.setColor(selected ? 0x3A0E4DA4 : 0x200C1420);
            } else {
                // Ultra-clear crystal light glass letting custom wallpaper shine through
                fillPaint.setColor(selected ? 0x5EC8E4FF : 0x42FFFFFF);
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            int w = b.width();
            int h = b.height();
            if (w <= 0 || h <= 0) return;
            rect.set(b.left + insetH, b.top + insetV, b.right - insetH, b.bottom - insetV);
            if (rect.width() <= 0 || rect.height() <= 0) return;
            if (w != lastW || h != lastH) {
                lastW = w;
                lastH = h;
                int topSheen = dark ? 0x22FFFFFF : 0x48FFFFFF;
                int botSheen = dark ? 0x05FFFFFF : 0x0CFFFFFF;
                sheenPaint.setShader(new android.graphics.LinearGradient(
                    rect.left, rect.top, rect.left, rect.bottom,
                    new int[] { topSheen, botSheen },
                    new float[] { 0f, 1f },
                    android.graphics.Shader.TileMode.CLAMP));
                int rimStart = selected
                    ? (dark ? 0x8860B5FF : 0x880068FF)
                    : (dark ? 0x58FFFFFF : 0xB8FFFFFF);
                int rimMid = selected
                    ? (dark ? 0x3860B5FF : 0x380068FF)
                    : (dark ? 0x1EFFFFFF : 0x42FFFFFF);
                int rimEnd = selected
                    ? (dark ? 0x6660B5FF : 0x660068FF)
                    : (dark ? 0x42FFFFFF : 0x88FFFFFF);
                rimPaint.setShader(new android.graphics.LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    new int[] { rimStart, rimMid, rimEnd },
                    new float[] { 0f, 0.5f, 1f },
                    android.graphics.Shader.TileMode.CLAMP));
            }
            canvas.drawRoundRect(rect, radius, radius, fillPaint);
            canvas.drawRoundRect(rect, radius, radius, sheenPaint);
            canvas.drawRoundRect(rect, radius, radius, rimPaint);
        }

        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(android.graphics.ColorFilter colorFilter) { }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    private static void install(View list) {
        if (Boolean.TRUE.equals(list.getTag(INSTALLED_TAG))) return;
        list.setTag(INSTALLED_TAG, Boolean.TRUE);
        ChatWallpaper wallpaper = new ChatWallpaper(list);
        Drawable original = list.getBackground();
        Runnable sync = () -> {
            if (ZenPrefs.stockAppearance(list.getContext())) {
                if (list.getBackground() == wallpaper) setBackground(list, original);
            } else {
                if (list.getBackground() != wallpaper) setBackground(list, wallpaper);
                wallpaper.invalidateSelf();
            }
        };
        sync.run();
        watch(list, wallpaper.prefs, sync);
        // Reapply the shared wallpaper before a native background replacement can reach the screen.
        View.OnAttachStateChangeListener lifecycle = new View.OnAttachStateChangeListener() {
            private final android.view.ViewTreeObserver.OnPreDrawListener beforeDraw = () -> {
                if (ThanosEffect.isDissolving()) return true;
                wallpaper.syncTheme();
                if (!ZenPrefs.stockAppearance(list.getContext()) && list.getBackground() != wallpaper) sync.run();
                return true;
            };
            private android.view.ViewTreeObserver observer;

            @Override public void onViewAttachedToWindow(View view) {
                observer = view.getViewTreeObserver();
                observer.addOnPreDrawListener(beforeDraw);
            }

            @Override public void onViewDetachedFromWindow(View view) {
                if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(beforeDraw);
                observer = null;
            }
        };
        list.addOnAttachStateChangeListener(lifecycle);
        if (list.isAttachedToWindow()) lifecycle.onViewAttachedToWindow(list);
    }
    private static void setBackground(View view, Drawable drawable) {
        int start = view.getPaddingStart(), top = view.getPaddingTop();
        int end = view.getPaddingEnd(), bottom = view.getPaddingBottom();
        view.setBackground(drawable);
        view.setPaddingRelative(start, top, end, bottom);
    }

    static void watch(View view, SharedPreferences prefs, Runnable refresh) {
        SharedPreferences.OnSharedPreferenceChangeListener change = (settings, key) -> {
            if (ACTIVE.equals(key) || MODE.equals(key) || PLAIN.equals(key) || PATTERN.equals(key)
                    || APPLY_TO_LIST.equals(key) || FADE.equals(key)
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

    /** Inline wallpaper switches for Zen Settings 4.1 (Built-in Telegram + Custom image). */
    public static void addInlineOptions(LinearLayout list, Context context, boolean dark, boolean vietnamese) {
        SharedPreferences prefs = ZenPrefs.of(context);
        boolean active = prefs.getBoolean(ACTIVE, true);
        String currentMode = prefs.getString(MODE, TELEGRAM);
        boolean isCustom = CUSTOM.equals(currentMode);

        LinearLayout group = ZaloUi.linkedRows(list, context, dark);
        LinearLayout sub = new LinearLayout(context);
        sub.setOrientation(LinearLayout.VERTICAL);

        ZaloUi.toggleRow(group, context, vietnamese ? "Đổi nền tin nhắn" : "Chat wallpaper", "wallpaper",
            active, dark, (button, checked) -> {
                prefs.edit().putBoolean(ACTIVE, checked).apply();
                if (checked && !prefs.contains(MODE)) {
                    prefs.edit().putString(MODE, TELEGRAM).putBoolean(PATTERN, true).apply();
                }
                sub.setVisibility(checked ? View.VISIBLE : View.GONE);
            });

        android.widget.CompoundButton[] builtInSw = { null };
        android.widget.CompoundButton[] customSw = { null };
        boolean[] syncing = { false };

        View builtInRow = ZaloUi.toggleRow(sub, context,
            vietnamese ? "Dùng nền có sẵn (Telegram)" : "Built-in wallpaper (Telegram)",
            "wallpaper", !isCustom, dark, (button, checked) -> {
                if (syncing[0]) return;
                syncing[0] = true;
                if (checked) {
                    prefs.edit().putString(MODE, TELEGRAM).putBoolean(PATTERN, true).apply();
                    if (customSw[0] != null) customSw[0].setChecked(false);
                } else {
                    prefs.edit().putString(MODE, CUSTOM).apply();
                    if (customSw[0] != null) customSw[0].setChecked(true);
                }
                syncing[0] = false;
            });
        builtInSw[0] = findSwitch(builtInRow);

        View customRow = ZaloUi.toggleRow(sub, context,
            vietnamese ? "Chọn ảnh tùy chỉnh" : "Custom image",
            "wallpaper", isCustom, dark, (button, checked) -> {
                if (syncing[0]) return;
                syncing[0] = true;
                if (checked) {
                    prefs.edit().putString(MODE, CUSTOM).apply();
                    if (builtInSw[0] != null) builtInSw[0].setChecked(false);
                    FoldArtworkPicker.pick(context);
                } else {
                    prefs.edit().putString(MODE, TELEGRAM).putBoolean(PATTERN, true).apply();
                    if (builtInSw[0] != null) builtInSw[0].setChecked(true);
                }
                syncing[0] = false;
            });
        customSw[0] = findSwitch(customRow);

        sub.setVisibility(active ? View.VISIBLE : View.GONE);
        group.addView(sub);
    }

    private static android.widget.CompoundButton findSwitch(View view) {
        if (view instanceof android.widget.CompoundButton cb) return cb;
        if (view instanceof android.view.ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                android.widget.CompoundButton found = findSwitch(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    public static void addOptions(LinearLayout list, Context context, boolean dark, boolean vietnamese) {
        SharedPreferences prefs = ZenPrefs.of(context);
        LinearLayout options = new LinearLayout(context);
        options.setOrientation(LinearLayout.VERTICAL);
        boolean active = prefs.getBoolean(ACTIVE, true);
        ZaloUi.toggleRow(list, context, vietnamese ? "Nền hội thoại" : "Chat wallpaper", "wallpaper",
            active, dark, (button, checked) -> {
                prefs.edit().putBoolean(ACTIVE, checked).apply();
                setActive(options, checked);
            });
        View pattern = ZaloUi.row(context, "Doodle", ZaloUi.zdsIcon(context, "wallpaper", dark), true, dark, null);
        pattern.setOnClickListener(anchor -> {
            var menu = new app.template.extension.zalo.navigation.AnchoredPopover(anchor);
            menu.addAction("WhatsApp", android.R.drawable.ic_menu_gallery, dark,
                () -> prefs.edit().putString(MODE, DOODLE).putBoolean(PATTERN, true).apply());
            menu.addAction("Telegram", android.R.drawable.ic_menu_gallery, dark,
                () -> prefs.edit().putString(MODE, TELEGRAM).putBoolean(PATTERN, true).apply());
            menu.show(200);
        });
        options.addView(pattern);
        View cat = ZaloUi.row(context, vietnamese ? "Mèo lười" : "Lazy cat", ZaloUi.zdsIcon(context, "wallpaper", dark), false, dark, null);
        cat.setOnClickListener(v -> prefs.edit().putString(MODE, CAT).apply());
        options.addView(cat);
        View custom = ZaloUi.row(context, vietnamese ? "Ảnh tùy chọn" : "Custom image",
            ZaloUi.zdsIcon(context, "wallpaper", dark), true, dark, null);
        custom.setOnClickListener(v -> FoldArtworkPicker.pick(context));
        options.addView(custom);

        boolean applyList = prefs.getBoolean(APPLY_TO_LIST, false);
        ZaloUi.toggleRow(options, context,
            vietnamese ? "Áp dụng cho danh sách tin nhắn" : "Apply to conversation list",
            "chat", applyList, dark,
            (button, checked) -> prefs.edit().putBoolean(APPLY_TO_LIST, checked).apply());

        int currentFade = Math.max(0, Math.min(100, prefs.getInt(FADE, DEFAULT_FADE)));
        LinearLayout sliderBox = new LinearLayout(context);
        sliderBox.setOrientation(LinearLayout.VERTICAL);
        int padH = ZaloUi.px(context, 16);
        int padV = ZaloUi.px(context, 10);
        sliderBox.setPadding(padH, padV, padH, padV);
        android.widget.TextView fadeLabel = ZaloUi.text(context,
            (vietnamese ? "Độ mờ của ảnh: " : "Image fade: ") + currentFade + "%", dark);
        fadeLabel.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14);
        sliderBox.addView(fadeLabel);
        android.widget.TextView fadeHint = ZaloUi.text(context,
            vietnamese ? "Áp dụng cho cả ảnh tùy chọn và hoa văn (0%: rõ gốc · 100%: mờ tối đa)"
                : "Applies to both custom images and doodle patterns (0%: clear · 100%: faintest)",
            dark);
        fadeHint.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 12);
        fadeHint.setTextColor(ZaloUi.secondaryText(dark));
        sliderBox.addView(fadeHint);
        android.widget.SeekBar seek = new android.widget.SeekBar(context);
        seek.setMax(100);
        seek.setProgress(currentFade);
        seek.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(android.widget.SeekBar bar, int progress, boolean fromUser) {
                fadeLabel.setText((vietnamese ? "Độ mờ của ảnh: " : "Image fade: ") + progress + "%");
                if (fromUser) prefs.edit().putInt(FADE, progress).apply();
            }
            @Override public void onStartTrackingTouch(android.widget.SeekBar bar) { }
            @Override public void onStopTrackingTouch(android.widget.SeekBar bar) { }
        });
        LinearLayout.LayoutParams seekParams = new LinearLayout.LayoutParams(-1, -2);
        seekParams.topMargin = ZaloUi.px(context, 6);
        sliderBox.addView(seek, seekParams);
        options.addView(sliderBox);

        list.addView(options);
        setActive(options, active);
    }

    private static void setActive(LinearLayout options, boolean active) {
        options.setAlpha(active ? 1f : .45f);
        setEnabledTree(options, active);
    }

    private static void setEnabledTree(View view, boolean enabled) {
        view.setEnabled(enabled);
        if (view instanceof android.view.ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                setEnabledTree(group.getChildAt(i), enabled);
            }
        }
    }

    private void syncTheme() {
        int nightMode = android.content.res.Resources.getSystem().getConfiguration().uiMode
            & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        if (nightMode == android.content.res.Configuration.UI_MODE_NIGHT_UNDEFINED) return;
        boolean nextDark = nightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        if (dark == nextDark) return;
        dark = nextDark;
        invalidateSelf();
    }

    @Override public void draw(Canvas canvas) {
        Context context = themeSource.getContext();
        Rect bounds = getBounds();
        if (bounds.isEmpty()) return;
        findWallpaperViewport(bounds);
        if (!prefs.getBoolean(ACTIVE, true)) {
            paint.setShader(null);
            paint.setColor(dark ? android.graphics.Color.BLACK : android.graphics.Color.WHITE);
            canvas.drawRect(bounds, paint);
            return;
        }
        String kind = prefs.getString(MODE, DOODLE);
        if (!java.util.Objects.equals(tileKind, kind)) {
            tile = null;
            doodle = null;
            tileKind = kind;
        }
        boolean plain = prefs.getBoolean(PLAIN, false);
        boolean pattern = prefs.getBoolean(PATTERN, true);
        String chosen = CAT.equals(kind) ? CAT : CUSTOM.equals(prefs.getString(MODE, DOODLE)) ? prefs.getString(FoldArtworkPicker.IMAGE, null) : null;
        if (!java.util.Objects.equals(image, chosen)) {
            image = chosen;
            custom = null;
            if (chosen != null) {
                try {
                                        if (CAT.equals(chosen)) {
                        try (java.io.InputStream stream = context.getAssets().open("zen_lazy_cat.jpg")) {
                            custom = BitmapFactory.decodeStream(stream);
                        }
                    } else custom = FoldArtworkPicker.decode(context, android.net.Uri.parse(chosen));
                } catch (java.io.IOException | RuntimeException ignored) {
                    // Fall back to the selected colors if the image is no longer available.
                }
            }
        }
        paint.setShader(null);
        paint.setAlpha(255);
        paint.setColor(plain || !pattern ? (dark ? 0xFF000000 : 0xFFFFFFFF) : dark ? 0xFF0A0A0A : 0xFFFCEDE3);
        canvas.drawRect(bounds, paint);
        int fadePercent = Math.max(0, Math.min(100, prefs.getInt(FADE, DEFAULT_FADE)));
        float fadeFraction = fadePercent / 100f;
        int imageAlpha = Math.max(24, Math.round(255f * (1f - fadeFraction * 0.85f)));
        if (custom != null) {
            float scale = Math.max(wallpaperViewport.width() / (float) custom.getWidth(),
                wallpaperViewport.height() / (float) custom.getHeight());
            placement.setScale(scale, scale);
            placement.postTranslate(wallpaperViewport.exactCenterX() - custom.getWidth() * scale / 2,
                wallpaperViewport.exactCenterY() - custom.getHeight() * scale / 2);
            int save = canvas.save();
            canvas.clipRect(bounds);
            paint.setAlpha(imageAlpha);
            canvas.drawBitmap(custom, placement, paint);
            paint.setAlpha(255);
            if (dark && fadePercent > 0) {
                paint.setColor(CUSTOM_IMAGE_DARK_OVERLAY);
                paint.setAlpha(Math.min(0x88, Math.round(fadeFraction * 0x88)));
                canvas.drawRect(bounds, paint);
                paint.setAlpha(255);
            }
            canvas.restoreToCount(save);
        } else if (pattern) {
            if (tile == null) {
                doodle = masks.get(kind);
                if (doodle == null) {
                    try (java.io.InputStream in = context.getAssets().open(TELEGRAM.equals(kind) ? "zen_telegram_pattern.png" : "zen_chat_doodle.png")) {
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
                            masks.put(kind, doodle);
                            mask.recycle();
                        }
                    } catch (java.io.IOException ignored) { return; }
                }
                if (doodle == null) return;
                tile = new BitmapShader(doodle, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
            }
            float scale = 360f * context.getResources().getDisplayMetrics().density / doodle.getWidth();
            placement.setScale(scale, scale);
            placement.postTranslate(wallpaperViewport.left, wallpaperViewport.top);
            tile.setLocalMatrix(placement);
            paint.setShader(tile);
            paint.setAlpha(imageAlpha);
            paint.setColorFilter(new android.graphics.PorterDuffColorFilter(
                dark ? (plain ? 0xFF404040 : 0xFF2A211C) : (plain ? 0xFFDCDCDC : 0xFFE8CBB9),
                android.graphics.PorterDuff.Mode.SRC_IN));
            canvas.drawRect(bounds, paint);
            paint.setAlpha(255);
            paint.setColorFilter(null);
            paint.setShader(null);
        }
    }

    private void findWallpaperViewport(Rect bounds) {
        wallpaperViewport.set(bounds);
        for (View ancestor = themeSource; ancestor != null;
                ancestor = ancestor.getParent() instanceof View parent ? parent : null) {
            if (!(ancestor instanceof FoldMessages.Pane pane)) continue;
            if (pane.getWidth() <= themeSource.getWidth() || pane.getHeight() <= 0) return;
            themeSource.getLocationInWindow(viewLocation);
            pane.getLocationInWindow(paneLocation);
            int left = paneLocation[0] - viewLocation[0];
            int top = Math.min(bounds.top, paneLocation[1] - viewLocation[1]);
            wallpaperViewport.set(left, top, left + pane.getWidth(),
                Math.max(bounds.bottom, paneLocation[1] - viewLocation[1] + pane.getHeight()));
            return;
        }
    }
    @Override public void setAlpha(int alpha) { }
    @Override public void setColorFilter(ColorFilter filter) { }
    @Override public int getOpacity() { return android.graphics.PixelFormat.OPAQUE; }
}
