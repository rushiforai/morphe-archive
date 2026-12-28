package app.ayufa.extension.simeji;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/**
 * The "Ayufaパッチ設定" screen for Simeji, styled after the app's own
 * 24.0.1 settings home (setting_home_v2): a pale gradient page with
 * soft colour glows, a 52dp header with back arrow and bold title,
 * grey section captions, and white 16dp-radius cards of 56dp rows
 * with hairline insets and an accent-red switch. Shown as a dialog
 * because the extension manifest is not merged by the patcher, so a
 * real activity cannot be declared. All switches write through
 * {@link SimejiSettings} immediately, so changes apply without
 * re-patching.
 */
public final class SimejiSettingsUi {

    private static final int TEXT_PRIMARY = 0xFF000000;
    private static final int TEXT_SECONDARY = 0xFF676767;
    private static final int TEXT_SECTION = 0xFF888D96;
    private static final int DIVIDER = 0xFFE1E1E1;
    private static final int CARD_BG = 0xFFFFFFFF;
    private static final int ACCENT = 0xFF9A3324;
    private static final int RIPPLE = 0x0D000000;
    private static final float CARD_RADIUS_DP = 16f;

    private static final class Row {
        final String key;
        final String title;
        final String description;

        Row(String key, String title, String description) {
            this.key = key;
            this.title = title;
            this.description = description;
        }
    }

    private static final class Section {
        final String title;
        final Row[] rows;

        Section(String title, Row[] rows) {
            this.title = title;
            this.rows = rows;
        }
    }

    private static final Row HIDE_ADS = new Row(SimejiSettings.KEY_HIDE_ADS,
            "広告を非表示",
            "候補欄・ストア入口・Webキャンペーンの広告を出しません");
    private static final Row BLOCK_REWARDED_ADS = new Row(SimejiSettings.KEY_BLOCK_REWARDED_ADS,
            "リワード広告をブロック",
            "広告の視聴で解放される機能（お試し等）は使えなくなります");
    private static final Row HIDE_PROMOTIONS = new Row(SimejiSettings.KEY_HIDE_PROMOTIONS,
            "プロモーションを非表示",
            "全画面のキャンペーン・宣伝ページを開きません");
    private static final Row BLOCK_VIP_GUIDE = new Row(SimejiSettings.KEY_BLOCK_VIP_GUIDE,
            "VIP案内画面をブロック",
            "この画面は購入画面も兼ねるため、アプリ内での契約もできなくなります");
    private static final Row DISABLE_PUSH_POPUPS = new Row(SimejiSettings.KEY_DISABLE_PUSH_POPUPS,
            "プッシュポップアップを無効化",
            "プッシュ通知のポップアップだけを止めます（通常の通知は影響なし）");
    private static final Row HIDE_POINT_ENTRY = new Row(SimejiSettings.KEY_HIDE_POINT_ENTRY,
            "ポイント入口を非表示",
            "ポイントストアへの入口を出しません");
    private static final Row HIDE_AI_ASSISTANT = new Row(SimejiSettings.KEY_HIDE_AI_ASSISTANT,
            "AIアシスタントを非表示",
            "キーボード右上のロボットと、一番上の帯そのものを消します");
    private static final Row SKIP_SUBSCRIPTION_RETENTION = new Row(
            SimejiSettings.KEY_SKIP_SUBSCRIPTION_RETENTION,
            "解約時の引き止め画面をスキップ",
            "VIP解約時の確認画面を飛ばして解約フローへ進みます");
    private static final Row DISABLE_ANALYTICS = new Row(SimejiSettings.KEY_DISABLE_ANALYTICS,
            "解析レポートを無効化",
            "利用状況イベントの送信を止めます");
    private static final Row DISABLE_REVIEW_PROMPTS = new Row(SimejiSettings.KEY_DISABLE_REVIEW_PROMPTS,
            "レビュー依頼を無効化",
            "Google Play の評価依頼ダイアログを出しません");
    private static final Row SPOOF_VIP = new Row(SimejiSettings.KEY_SPOOF_VIP,
            "VIPを偽装",
            "端末内のVIP判定だけを有効にします。ツールバーのカスタマイズや"
                    + "自作きせかえのVIPパーツが使えるようになりますが、"
                    + "クラウド系の特典は使えません");

    private static final Section[] SECTIONS = {
            new Section("広告・表示", new Row[]{
                    HIDE_ADS,
                    BLOCK_REWARDED_ADS,
                    HIDE_PROMOTIONS,
                    BLOCK_VIP_GUIDE,
                    DISABLE_PUSH_POPUPS,
                    HIDE_POINT_ENTRY,
                    HIDE_AI_ASSISTANT,
            }),
            new Section("動作・アカウント", new Row[]{
                    SKIP_SUBSCRIPTION_RETENTION,
                    DISABLE_ANALYTICS,
                    DISABLE_REVIEW_PROMPTS,
                    SPOOF_VIP,
            }),
    };

    private SimejiSettingsUi() {
    }

    private static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /** Opens the settings as a full-screen, stock-styled dialog page. */
    public static void show(final Context context) {
        SimejiSettings.init(context);
        try {
            final Dialog dialog = new Dialog(
                    context, android.R.style.Theme_Material_Light_NoActionBar);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(createPage(context, new Runnable() {
                @Override
                public void run() {
                    dialog.dismiss();
                }
            }));
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                try {
                    window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                    window.setStatusBarColor(0xFFFAFAFA);
                    window.setNavigationBarColor(0xFFF2F2F6);
                } catch (Throwable ignored) {
                    // Status/navigation bar colouring is cosmetic.
                }
            }
            dialog.show();
            if (window != null) {
                window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                        WindowManager.LayoutParams.MATCH_PARENT);
                try {
                    View decor = window.getDecorView();
                    int flags = decor.getSystemUiVisibility()
                            | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    if (Build.VERSION.SDK_INT >= 26) {
                        flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    }
                    decor.setSystemUiVisibility(flags);
                } catch (Throwable ignored) {
                    // Dark icons on the light page are cosmetic.
                }
            }
        } catch (Throwable ignored) {
            // Never crash the host app because of the settings UI.
        }
    }

    /** Full page: gradient backdrop, header and the settings cards. */
    public static View createPage(final Context context, final Runnable onBack) {
        SimejiSettings.init(context);
        final LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(buildPageBackground(context));

        LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(context, 52));
        root.addView(buildHeader(context, onBack), headerParams);

        ScrollView scroller = new ScrollView(context);
        scroller.setFillViewport(true);
        scroller.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroller.setVerticalScrollBarEnabled(false);
        scroller.addView(createContentView(context));
        root.addView(scroller, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
                int top;
                int bottom;
                if (Build.VERSION.SDK_INT >= 30) {
                    android.graphics.Insets bars =
                            insets.getInsets(WindowInsets.Type.systemBars());
                    top = bars.top;
                    bottom = bars.bottom;
                } else {
                    top = insets.getSystemWindowInsetTop();
                    bottom = insets.getSystemWindowInsetBottom();
                }
                view.setPadding(0, top, 0, bottom);
                return insets;
            }
        });
        return root;
    }

    /**
     * Backdrop mirroring setting_home_v2_page_bg + header_bg: a
     * #FAFAFA to #F2F2F6 vertical gradient with cyan, cream and pink
     * radial glows concentrated at the top of the page.
     */
    private static Drawable buildPageBackground(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        GradientDrawable base = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFFFAFAFA, 0xFFFAFAFA, 0xFFF2F2F6});
        base.setShape(GradientDrawable.RECTANGLE);

        Drawable[] layers = new Drawable[]{
                base,
                radialGlow(0.86f, 0.06f, 260f * density,
                        new int[]{0xA6CFFFFD, 0x66FFF7F5, 0x00FAFAFA}),
                radialGlow(0.10f, 0.12f, 220f * density,
                        new int[]{0xCCFFFAE1, 0x00FAFAFA}),
                radialGlow(0.52f, 0.38f, 180f * density,
                        new int[]{0x88FFF7F5, 0x00FAFAFA}),
        };
        return new LayerDrawable(layers);
    }

    private static GradientDrawable radialGlow(float centerX, float centerY,
                                                float radiusPx, int[] colors) {
        GradientDrawable glow = new GradientDrawable();
        glow.setShape(GradientDrawable.RECTANGLE);
        glow.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        glow.setGradientCenter(centerX, centerY);
        glow.setGradientRadius(radiusPx);
        glow.setColors(colors);
        return glow;
    }

    private static View buildHeader(final Context context, final Runnable onBack) {
        RelativeLayout header = new RelativeLayout(context);

        ImageView back = new ImageView(context);
        back.setImageDrawable(new BackArrowDrawable(dp(context, 24), TEXT_PRIMARY));
        back.setScaleType(ImageView.ScaleType.CENTER);
        int backSize = dp(context, 48);
        RelativeLayout.LayoutParams backParams = new RelativeLayout.LayoutParams(
                backSize, RelativeLayout.LayoutParams.MATCH_PARENT);
        backParams.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
        backParams.addRule(RelativeLayout.CENTER_VERTICAL);
        back.setLayoutParams(backParams);
        back.setContentDescription("戻る");
        back.setClickable(true);
        back.setBackground(new RippleDrawable(
                ColorStateList.valueOf(RIPPLE), null, null));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBack.run();
            }
        });
        header.addView(back);

        TextView title = new TextView(context);
        title.setText("Ayufaパッチ設定");
        title.setTextSize(18);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(TEXT_PRIMARY);
        title.setGravity(Gravity.CENTER);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        int titlePad = dp(context, 60);
        title.setPadding(titlePad, 0, titlePad, 0);
        RelativeLayout.LayoutParams titleParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT);
        titleParams.addRule(RelativeLayout.CENTER_IN_PARENT);
        title.setLayoutParams(titleParams);
        header.addView(title);

        return header;
    }

    /** The settings list itself, as stock-styled section cards. */
    public static View createContentView(final Context context) {
        SimejiSettings.init(context);
        float density = context.getResources().getDisplayMetrics().density;
        int padH = Math.round(16 * density);

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);

        for (final Section section : SECTIONS) {
            TextView caption = new TextView(context);
            caption.setText(section.title);
            caption.setTextSize(13);
            caption.setTextColor(TEXT_SECTION);
            LinearLayout.LayoutParams captionParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            int captionTop = Math.round(16 * density);
            int captionBottom = Math.round(8 * density);
            captionParams.setMargins(Math.round(32 * density), captionTop,
                    Math.round(32 * density), captionBottom);
            caption.setLayoutParams(captionParams);
            root.addView(caption);

            LinearLayout card = new LinearLayout(context);
            card.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setShape(GradientDrawable.RECTANGLE);
            cardBg.setColor(CARD_BG);
            cardBg.setCornerRadius(CARD_RADIUS_DP * density);
            card.setBackground(cardBg);
            card.setClipToOutline(true);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            cardParams.setMargins(padH, 0, padH, 0);
            card.setLayoutParams(cardParams);

            for (int i = 0; i < section.rows.length; i++) {
                if (i > 0) {
                    card.addView(divider(context));
                }
                card.addView(buildRow(context, section.rows[i]));
            }
            root.addView(card);
        }

        TextView note = new TextView(context);
        note.setText("変更は即時反映されます。キーボード表示中に切り替えた場合は、"
                + "次にキーボードを開いたときから反映されます。");
        note.setTextSize(12);
        note.setTextColor(TEXT_SECTION);
        int notePadH = Math.round(32 * density);
        int notePadV = Math.round(16 * density);
        note.setPadding(notePadH, notePadV, notePadH, notePadV);
        note.setLineSpacing(0, 1.25f);
        root.addView(note);

        return root;
    }

    private static View divider(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        View line = new View(context);
        line.setBackgroundColor(DIVIDER);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                Math.max(1, Math.round(0.5f * density)));
        int inset = Math.round(16 * density);
        params.setMargins(inset, 0, inset, 0);
        line.setLayoutParams(params);
        return line;
    }

    private static View buildRow(final Context context, final Row row) {
        float density = context.getResources().getDisplayMetrics().density;
        int padH = Math.round(16 * density);
        int padV = Math.round(12 * density);

        final LinearLayout line = new LinearLayout(context);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPadding(padH, padV, padH, padV);
        line.setMinimumHeight(Math.round(56 * density));
        line.setClickable(true);
        line.setBackground(new RippleDrawable(
                ColorStateList.valueOf(RIPPLE), null, null));

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(context);
        title.setText(row.title);
        title.setTextSize(16);
        title.setTextColor(TEXT_PRIMARY);
        texts.addView(title);
        if (row.description != null && row.description.length() > 0) {
            TextView description = new TextView(context);
            description.setText(row.description);
            description.setTextSize(12);
            description.setTextColor(TEXT_SECONDARY);
            description.setPadding(0, Math.round(3 * density), 0, 0);
            description.setLineSpacing(0, 1.15f);
            texts.addView(description);
        }
        LinearLayout.LayoutParams textsParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        textsParams.setMarginEnd(padH);
        line.addView(texts, textsParams);

        final Switch toggle = new Switch(context);
        toggle.setShowText(false);
        toggle.setChecked(SimejiSettings.isOn(row.key));
        tintSwitch(toggle);
        toggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton button, boolean checked) {
                SimejiSettings.set(context, row.key, checked);
            }
        });
        line.addView(toggle);

        line.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                toggle.toggle();
            }
        });

        return line;
    }

    private static void tintSwitch(Switch toggle) {
        try {
            int[][] states = new int[][]{
                    new int[]{android.R.attr.state_checked},
                    new int[]{}
            };
            toggle.setThumbTintList(new ColorStateList(
                    states, new int[]{ACCENT, 0xFFF8F8F8}));
            toggle.setTrackTintList(new ColorStateList(
                    states, new int[]{0x4D9A3324, 0xFFD9D9D9}));
        } catch (Throwable ignored) {
            // Older runtimes keep the default switch colours.
        }
    }

    /** Thin centred chevron matching setting_home_v2_arrow_right_gray, flipped left. */
    private static final class BackArrowDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final int size;

        BackArrowDrawable(int sizePx, int color) {
            this.size = sizePx;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f, sizePx * 2f / 24f));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float w = bounds.width();
            float h = bounds.height();
            path.reset();
            path.moveTo(bounds.left + w * 15f / 24f, bounds.top + h * 5f / 24f);
            path.lineTo(bounds.left + w * 8f / 24f, bounds.top + h * 12f / 24f);
            path.lineTo(bounds.left + w * 15f / 24f, bounds.top + h * 19f / 24f);
            canvas.drawPath(path, paint);
        }

        @Override
        public int getIntrinsicWidth() {
            return size;
        }

        @Override
        public int getIntrinsicHeight() {
            return size;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
