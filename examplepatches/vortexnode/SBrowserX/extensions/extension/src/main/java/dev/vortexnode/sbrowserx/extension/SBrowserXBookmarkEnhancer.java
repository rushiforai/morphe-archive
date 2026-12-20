package dev.vortexnode.sbrowserx.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.PorterDuff;
import java.util.HashMap;
import java.util.WeakHashMap;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.RectF;
import android.graphics.Path;
import android.graphics.Paint;
import android.graphics.Canvas;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import dev.vortexnode.sbrowserx.extension.settings.SBrowserXBackupActivity;

/**
 * UI enhancements for Samsung Internet's native Bookmarks screen:
 * - Strips leftover HTML tags/entities in bookmark & folder titles (<nobr>, &amp;, &quot;, etc.).
 * - Displays a subtle muted domain subtitle underneath bookmark titles (maxLines=3).
 * - Displays real item count next to folder titles (queried directly from SBrowserProvider with short cache).
 * - Adds an explicit, unmistakable three-dot (⋮) quick-actions button on the right edge of every row
 *   (auto-hidden during multi-select/edit/reorder mode).
 * - Adds "Export / Import bookmarks", "Find duplicates", and "Open folder in new tabs" to the overflow menu (⋮).
 */
public final class SBrowserXBookmarkEnhancer {
    private static final String TAG = "SBrowserXBookmarkUI";

    private static final int MENU_ID_IMPORT_EXPORT = 0x5B01;
    private static final int MENU_ID_DEDUP = 0x5B02;
    private static final int MENU_ID_OPEN_FOLDER = 0x5B03;

    private static final String TAG_ROW_DOTS = "sbx_bm_row_dots";
    private static final Map<Integer, Bitmap> sFilledFolderBitmaps = new HashMap<>();
    private static final WeakHashMap<ImageView, Drawable> sOrigFolderDrawables = new WeakHashMap<>();

    private static Drawable getFilledFolderDrawable(Context ctx, int color) {
        int sizePx = Math.max(24, Math.round(24f * ctx.getResources().getDisplayMetrics().density));
        int key = color ^ (sizePx << 1);
        Bitmap bmp = sFilledFolderBitmaps.get(key);
        if (bmp == null || bmp.isRecycled()) {
            bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(bmp);
            float w = sizePx;
            float h = sizePx;
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setStyle(Paint.Style.FILL);
            p.setColor(color);

            // One UI-style rounded solid folder silhouette
            float padX = w * 0.08f;
            float topY = h * 0.20f;
            float botY = h * 0.84f;
            float tabW = w * 0.36f;
            float tabH = h * 0.11f;
            float r = w * 0.11f;

            // Back tab slightly darker for subtle depth
            int darker = blendColorWithBlack(color, 0.14f);
            p.setColor(darker);
            Path tabPath = new Path();
            RectF tabRect = new RectF(padX, topY, padX + tabW, topY + tabH * 2.2f);
            tabPath.addRoundRect(tabRect, r * 0.85f, r * 0.85f, Path.Direction.CW);
            c.drawPath(tabPath, p);

            // Main solid body
            p.setColor(color);
            RectF bodyRect = new RectF(padX, topY + tabH * 0.72f, w - padX, botY);
            c.drawRoundRect(bodyRect, r, r, p);

            sFilledFolderBitmaps.put(key, bmp);
        }
        BitmapDrawable bd = new BitmapDrawable(ctx.getResources(), bmp);
        bd.setBounds(0, 0, sizePx, sizePx);
        return bd;
    }

    private static int blendColorWithBlack(int color, float ratio) {
        int a = (color >>> 24) & 0xFF;
        int r = Math.round(((color >>> 16) & 0xFF) * (1f - ratio));
        int g = Math.round(((color >>> 8) & 0xFF) * (1f - ratio));
        int b = Math.round((color & 0xFF) * (1f - ratio));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static void applyFolderIcon(Context ctx, ImageView favicon, int color) {
        if (favicon == null || ctx == null) return;
        if (color != 0) {
            if (!sOrigFolderDrawables.containsKey(favicon)) {
                Drawable cur = favicon.getDrawable();
                if (cur != null) {
                    sOrigFolderDrawables.put(favicon, cur);
                }
            }
            favicon.clearColorFilter();
            favicon.setImageDrawable(getFilledFolderDrawable(ctx, color));
        } else {
            Drawable orig = sOrigFolderDrawables.remove(favicon);
            if (orig != null) {
                favicon.setImageDrawable(orig);
            }
            favicon.clearColorFilter();
            boolean night = SBrowserXHooks.isBrowserNightMode(ctx);
            favicon.setColorFilter(night ? 0xFFD0D5DD : 0xFF5A6270, android.graphics.PorterDuff.Mode.SRC_IN);
        }
        favicon.invalidate();
    }
    private static final String PREFS_NAME = "sbrowserx_bm_prefs";
    private static final String KEY_FOLDER_COLOR_PREFIX = "folder_color_";

    private static final Pattern HTML_TAG_PATTERN = Pattern.compile(
            "</?[a-zA-Z][a-zA-Z0-9_-]*(?:\\s+[^>]*)?/?>");
    private static final Pattern NUMERIC_ENTITY_PATTERN = Pattern.compile("&#(x?[0-9a-fA-F]+);");
    private static final Pattern MULTI_SPACE_PATTERN = Pattern.compile("\\s{2,}");

    private static volatile Method sGetItemMethod;
    private static volatile Field sTextViewField;
    private static volatile Field sFaviconField;
    private static volatile Field sRowViewField;
    private static volatile Field sCheckBoxField;
    private static volatile Field sDragHandleField;
    private static volatile Field sActivityField;
    private static volatile Method sItemGetTitle;
    private static volatile Method sItemGetUrl;
    private static volatile Method sItemGetType;
    private static volatile Method sItemGetId;
    private static volatile Method sItemGetParentId;

    private static volatile Map<Long, Integer> sFolderCountsCache;
    private static volatile long sFolderCountsTimestamp = 0L;
    private static volatile long sLastViewedParentId = 0L;
    private static final long COUNTS_CACHE_TTL_MS = 1500L;

    private static final int[] FOLDER_PALETTE_COLORS = new int[] {
        0,          // Default
        0xFF0381FE, // One UI Blue
        0xFF22C55E, // Green
        0xFF8B5CF6, // Purple
        0xFFF59E0B, // Orange
        0xFFEF4444, // Red
        0xFF06B6D4, // Teal
        0xFFEC4899  // Pink
    };

    private SBrowserXBookmarkEnhancer() {}

    public static void invalidateFolderCountsCache() {
        sFolderCountsTimestamp = 0L;
    }

    private static Map<Long, Integer> getFolderCounts(Context ctx) {
        long now = System.currentTimeMillis();
        Map<Long, Integer> cached = sFolderCountsCache;
        if (cached != null && (now - sFolderCountsTimestamp) < COUNTS_CACHE_TTL_MS) {
            return cached;
        }
        Map<Long, Integer> fresh = SBrowserXBookmarkBackup.queryFolderChildCounts(ctx);
        sFolderCountsCache = fresh;
        sFolderCountsTimestamp = now;
        return fresh;
    }

    public static String cleanBookmarkTitle(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        String r = raw;
        if (r.indexOf('<') >= 0 && r.indexOf('>') >= 0) {
            r = HTML_TAG_PATTERN.matcher(r).replaceAll("");
        }
        if (r.indexOf('&') >= 0) {
            r = r.replace("&quot;", "\"")
                    .replace("&#34;", "\"")
                    .replace("&#39;", "'")
                    .replace("&apos;", "'")
                    .replace("&lt;", "<")
                    .replace("&gt;", ">")
                    .replace("&nbsp;", " ")
                    .replace("&amp;", "&");
            if (r.contains("&#")) {
                Matcher m = NUMERIC_ENTITY_PATTERN.matcher(r);
                StringBuffer sb = new StringBuffer();
                while (m.find()) {
                    try {
                        String num = m.group(1);
                        int cp = (num.startsWith("x") || num.startsWith("X"))
                                ? Integer.parseInt(num.substring(1), 16)
                                : Integer.parseInt(num, 10);
                        m.appendReplacement(sb, Matcher.quoteReplacement(new String(Character.toChars(cp))));
                    } catch (Throwable ignored) {}
                }
                m.appendTail(sb);
                r = sb.toString();
            }
        }
        r = r.replace('\r', ' ').replace('\n', ' ').trim();
        if (r.contains("  ")) {
            r = MULTI_SPACE_PATTERN.matcher(r).replaceAll(" ");
        }
        return r;
    }

    private static String extractDisplayHost(String url) {
        if (url == null || url.trim().isEmpty()) return "";
        try {
            String host = Uri.parse(url.trim()).getHost();
            if (host == null || host.isEmpty()) return "";
            String low = host.toLowerCase(Locale.US);
            if (low.startsWith("www.") && low.length() > 4) {
                low = low.substring(4);
            }
            return low;
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static int getSavedFolderColor(Context ctx, long folderId) {
        if (ctx == null || folderId <= 0L) return 0;
        try {
            SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            return sp.getInt(KEY_FOLDER_COLOR_PREFIX + folderId, 0);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static void saveFolderColor(Context ctx, long folderId, int color) {
        if (ctx == null || folderId <= 0L) return;
        try {
            SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            if (color == 0) {
                sp.edit().remove(KEY_FOLDER_COLOR_PREFIX + folderId).apply();
            } else {
                sp.edit().putInt(KEY_FOLDER_COLOR_PREFIX + folderId, color).apply();
            }
        } catch (Throwable ignored) {}
    }

    private static Field getFieldCached(Class<?> cls, String name, int slot) {
        try {
            Field f = cls.getDeclaredField(name);
            f.setAccessible(true);
            switch (slot) {
                case 0: sTextViewField = f; break;
                case 1: sFaviconField = f; break;
                case 2: sRowViewField = f; break;
                case 3: sCheckBoxField = f; break;
                case 4: sDragHandleField = f; break;
                case 5: sActivityField = f; break;
                default: break;
            }
            return f;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int dp(Context ctx, float value) {
        float d = ctx.getResources().getDisplayMetrics().density;
        return Math.round(value * d);
    }

    private static TextView ensureRowDotsButton(View rowView, View dragHandle, TextView tv, Context ctx, int baseColor, boolean hideForEditMode) {
        if (ctx == null) return null;
        // Samsung Internet bookmark_folder_url_view puts mTextView inside a weight=1 FrameLayout
        // next to mDragGrabHandle inside an inner horizontal LinearLayout.
        // Adding dotsBtn to mRowView directly pushes it off-screen because the inner wrapper spans match_parent.
        ViewGroup targetContainer = null;
        if (dragHandle != null && dragHandle.getParent() instanceof LinearLayout) {
            targetContainer = (LinearLayout) dragHandle.getParent();
        } else if (tv != null && tv.getParent() != null && tv.getParent().getParent() instanceof LinearLayout) {
            targetContainer = (LinearLayout) tv.getParent().getParent();
        } else if (rowView instanceof ViewGroup) {
            targetContainer = (ViewGroup) rowView;
        }
        if (targetContainer == null) return null;

        View existing = targetContainer.findViewWithTag(TAG_ROW_DOTS);
        TextView dots;
        if (existing instanceof TextView) {
            dots = (TextView) existing;
        } else {
            dots = new TextView(ctx);
            dots.setTag(TAG_ROW_DOTS);
            dots.setText("\u22EE"); // vertical ellipsis ⋮
            dots.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            dots.setTypeface(Typeface.DEFAULT_BOLD);
            dots.setGravity(Gravity.CENTER);
            dots.setClickable(true);
            dots.setFocusable(true);
            dots.setContentDescription("More actions");

            TypedValue outVal = new TypedValue();
            if (ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, outVal, true)) {
                dots.setBackgroundResource(outVal.resourceId);
            }

            int w = dp(ctx, 36f);
            int h = dp(ctx, 44f);
            if (targetContainer instanceof LinearLayout) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(w, h);
                lp.gravity = Gravity.CENTER_VERTICAL;
                lp.setMarginStart(dp(ctx, 2f));
                targetContainer.addView(dots, lp);
            } else {
                ViewGroup.LayoutParams lp = new ViewGroup.LayoutParams(w, h);
                targetContainer.addView(dots, lp);
            }
        }

        int subtleColor = (baseColor & 0x00FFFFFF) | 0x99000000;
        dots.setTextColor(subtleColor);
        dots.setVisibility(hideForEditMode ? View.GONE : View.VISIBLE);
        return dots;
    }

    public static void onBindBookmarkViewHolder(Object adapter, Object viewHolder, int position) {
        if (adapter == null || viewHolder == null) return;
        try {
            Method getItem = sGetItemMethod;
            if (getItem == null) {
                getItem = adapter.getClass().getMethod("getItem", int.class);
                sGetItemMethod = getItem;
            }
            Object item = getItem.invoke(adapter, position);
            if (item == null) return;

            Class<?> vhCls = viewHolder.getClass();
            Field tvField = sTextViewField != null ? sTextViewField : getFieldCached(vhCls, "mTextView", 0);
            if (tvField == null) return;
            Object tvObj = tvField.get(viewHolder);
            if (!(tvObj instanceof TextView)) return;
            TextView tv = (TextView) tvObj;

            Field favField = sFaviconField != null ? sFaviconField : getFieldCached(vhCls, "mFavicon", 1);
            ImageView favicon = (favField != null && favField.get(viewHolder) instanceof ImageView)
                    ? (ImageView) favField.get(viewHolder) : null;

            Field rowField = sRowViewField != null ? sRowViewField : getFieldCached(vhCls, "mRowView", 2);
            View rowView = (rowField != null && rowField.get(viewHolder) instanceof View)
                    ? (View) rowField.get(viewHolder) : (tv.getParent() instanceof View ? (View) tv.getParent() : null);

            Field cbField = sCheckBoxField != null ? sCheckBoxField : getFieldCached(vhCls, "mCheckBox", 3);
            View checkBox = (cbField != null && cbField.get(viewHolder) instanceof View)
                    ? (View) cbField.get(viewHolder) : null;

            Field dragField = sDragHandleField != null ? sDragHandleField : getFieldCached(vhCls, "mDragGrabHandle", 4);
            View dragHandle = (dragField != null && dragField.get(viewHolder) instanceof View)
                    ? (View) dragField.get(viewHolder) : null;

            boolean hideForEditMode = (checkBox != null && checkBox.getVisibility() == View.VISIBLE)
                    || (dragHandle != null && dragHandle.getVisibility() == View.VISIBLE);

            Field actField = sActivityField != null ? sActivityField : getFieldCached(vhCls, "mActivity", 5);
            Activity act = (actField != null && actField.get(viewHolder) instanceof Activity)
                    ? (Activity) actField.get(viewHolder) : null;
            Context ctx = act != null ? act : tv.getContext();

            Method mType = sItemGetType;
            if (mType == null) { mType = item.getClass().getMethod("getType"); sItemGetType = mType; }
            Method mTitle = sItemGetTitle;
            if (mTitle == null) { mTitle = item.getClass().getMethod("getTitle"); sItemGetTitle = mTitle; }
            Method mUrl = sItemGetUrl;
            if (mUrl == null) { mUrl = item.getClass().getMethod("getUrl"); sItemGetUrl = mUrl; }
            Method mId = sItemGetId;
            if (mId == null) { mId = item.getClass().getMethod("getId"); sItemGetId = mId; }
            Method mParentId = sItemGetParentId;
            if (mParentId == null) { mParentId = item.getClass().getMethod("getParentId"); sItemGetParentId = mParentId; }

            long itemId = 0L;
            try {
                Object idObj = mId.invoke(item);
                if (idObj instanceof Long) itemId = (Long) idObj;
            } catch (Throwable ignored) {}

            try {
                Object pidObj = mParentId.invoke(item);
                if (pidObj instanceof Long) sLastViewedParentId = (Long) pidObj;
            } catch (Throwable ignored) {}

            Object typeObj = mType.invoke(item);
            boolean isFolder = typeObj != null && "FOLDER".equals(typeObj.toString());

            String rawTitle = (String) mTitle.invoke(item);
            String cleanTitle = cleanBookmarkTitle(rawTitle);

            int baseColor = tv.getCurrentTextColor();
            int mutedColor = (baseColor & 0x00FFFFFF) | 0x8C000000;

            TextView dotsBtn = ensureRowDotsButton(rowView, dragHandle, tv, ctx, baseColor, hideForEditMode);

            if (favicon != null) {
                // Keep row tap behavior natural: favicon does not swallow clicks silently
                favicon.setOnClickListener(null);
                favicon.setClickable(false);
            }

            if (isFolder) {
                Map<Long, Integer> counts = getFolderCounts(ctx);
                int childCount = counts != null && counts.containsKey(itemId) ? counts.get(itemId) : 0;

                final String displayTitle = cleanTitle.isEmpty() ? "Folder" : cleanTitle;
                SpannableStringBuilder ssb = new SpannableStringBuilder(displayTitle);
                String suffix = "  " + childCount;
                int start = ssb.length();
                ssb.append(suffix);
                ssb.setSpan(new RelativeSizeSpan(0.84f), start, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                ssb.setSpan(new ForegroundColorSpan(mutedColor), start, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

                tv.setSingleLine(false);
                tv.setMaxLines(1);
                tv.setEllipsize(TextUtils.TruncateAt.END);
                tv.setText(ssb);

                if (favicon != null) {
                    int savedColor = getSavedFolderColor(ctx, itemId);
                    applyFolderIcon(ctx, favicon, savedColor);
                }
                if (dotsBtn != null) {
                    final long fId = itemId;
                    final Activity fAct = act;
                    final ImageView fFav = favicon;
                    dotsBtn.setOnClickListener(v -> {
                        if (fAct != null) {
                            showFolderActionsDialog(fAct, fId, displayTitle, fFav);
                        }
                    });
                }
            } else {
                final String url = (String) mUrl.invoke(item);
                String host = extractDisplayHost(url);
                final String displayTitle = cleanTitle.isEmpty() ? (host.isEmpty() ? (url != null ? url : "") : host) : cleanTitle;

                if (!host.isEmpty() && !host.equalsIgnoreCase(displayTitle)) {
                    SpannableStringBuilder ssb = new SpannableStringBuilder(displayTitle);
                    ssb.append('\n');
                    int start = ssb.length();
                    ssb.append(host);
                    ssb.setSpan(new RelativeSizeSpan(0.78f), start, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    ssb.setSpan(new ForegroundColorSpan(mutedColor), start, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

                    tv.setSingleLine(false);
                    tv.setMaxLines(3);
                    tv.setEllipsize(TextUtils.TruncateAt.END);
                    tv.setText(ssb);
                } else {
                    tv.setSingleLine(false);
                    tv.setMaxLines(2);
                    tv.setEllipsize(TextUtils.TruncateAt.END);
                    tv.setText(displayTitle);
                }

                if (favicon != null) {
                    sOrigFolderDrawables.remove(favicon);
                    favicon.clearColorFilter();
                }
                if (dotsBtn != null) {
                    final Activity fAct = act;
                    dotsBtn.setOnClickListener(v -> {
                        if (fAct != null && url != null && !url.trim().isEmpty()) {
                            showBookmarkQuickActionsDialog(fAct, displayTitle, url.trim());
                        }
                    });
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "onBindBookmarkViewHolder failed", t);
        }
    }

    private static void showBookmarkQuickActionsDialog(final Activity activity, final String title, final String url) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final String lang = getLang();
        final String[] items = new String[] {
                tr(lang, "Копировать ссылку", "Копіювати посилання", "Link kopieren", "Copier le lien", "Copiar enlace", "Copia link", "Copiar link", "Kopiuj link", "Bağlantıyı kopyala", "Link kopiëren", "نسخ الرابط", "लिंक कॉपी करें", "リンクをコピー", "링크 복사", "复制链接", "Sao chép liên kết", "คัดลอกลิงก์", "Salin tautan", "کپی پیوند", "Copy link"),
                tr(lang, "Добавить на стартовую SBrowserX", "Додати на стартову SBrowserX", "Zur SBrowserX-Startseite hinzufügen", "Ajouter à la page d'accueil SBrowserX", "Añadir a la página de inicio de SBrowserX", "Aggiungi alla pagina iniziale di SBrowserX", "Adicionar à página inicial do SBrowserX", "Dodaj do strony startowej SBrowserX", "SBrowserX başlangıç sayfasına ekle", "Toevoegen aan SBrowserX-startpagina", "إضافة إلى صفحة البداية SBrowserX", "SBrowserX स्टार्ट पेज में जोड़ें", "SBrowserXスタートページに追加", "SBrowserX 시작 페이지에 추가", "添加到 SBrowserX 起始页", "Thêm vào trang bắt đầu SBrowserX", "เพิ่มไปยังหน้าเริ่มต้น SBrowserX", "Tambahkan ke Halaman Awal SBrowserX", "افزودن به صفحه شروع SBrowserX", "Add to SBrowserX Start Page"),
                tr(lang, "Открыть в секретной вкладке", "Відкрити в секретній вкладці", "In geheimem Tab öffnen", "Ouvrir dans un onglet secret", "Abrir en pestaña secreta", "Apri in scheda segreta", "Abrir em guia secreta", "Otwórz w karcie tajnej", "Gizli sekmede aç", "Openen in geheim tabblad", "فتح في علامة تبويب سرية", "गुप्त टैब में खोलें", "シークレットタブで開く", "비밀 탭에서 열기", "在秘密标签页中打开", "Mở trong thẻ bí mật", "เปิดในแท็บลับ", "Buka di tab rahasia", "باز کردن در برگه محرمانه", "Open in Secret tab"),
                tr(lang, "Открыть в новой вкладке", "Відкрити в новій вкладці", "In neuem Tab öffnen", "Ouvrir dans un nouvel onglet", "Abrir en una nueva pestaña", "Apri in una nuova scheda", "Abrir em nova guia", "Otwórz w nowej karcie", "Yeni sekmede aç", "Openen in nieuw tabblad", "فتح في علامة تبويب جديدة", "नए टैब में खोलें", "新しいタブで開く", "새 탭에서 열기", "在新标签页中打开", "Mở trong thẻ mới", "เปิดในแท็บใหม่", "Buka di tab baru", "باز کردن در برگه جدید", "Open in new tab"),
        };

        new AlertDialog.Builder(activity)
                .setTitle(title)
                .setItems(items, (dialog, which) -> {
                    switch (which) {
                        case 0: copyUrl(activity, url, lang); break;
                        case 1: addToStartPage(activity, title, url, lang); break;
                        case 2: openUrlInTab(activity, url, true); break;
                        case 3: openUrlInTab(activity, url, false); break;
                        default: break;
                    }
                })
                .setNegativeButton(trClose(lang), null)
                .show();
    }

    private static void showFolderActionsDialog(final Activity activity, final long folderId, final String folderTitle, final ImageView favicon) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final String lang = getLang();
        final String[] items = new String[] {
                tr(lang, "Открыть всю папку в новых вкладках", "Відкрити всю папку в нових вкладках", "Alle im Ordner in neuen Tabs öffnen", "Tout ouvrir dans de nouveaux onglets", "Abrir toda la carpeta en nuevas pestañas", "Apri cartella in nuove schede", "Abrir pasta em novas guias", "Otwórz folder w nowych kartach", "Klasörü yeni sekmelerde aç", "Map openen in nieuwe tabbladen", "فتح المجلد في علامات تبويب جديدة", "फ़ोल्डर को नए टैब में खोलें", "フォルダを新しいタブで開く", "새 탭에서 폴더 열기", "在新标签页中打开整个文件夹", "Mở thư mục trong các thẻ mới", "เปิดโฟลเดอร์ในแท็บใหม่", "Buka folder di tab baru", "باز کردن پوشه در برگه‌های جدید", "Open all in new tabs"),
                tr(lang, "Сменить цвет папки", "Змінити колір папки", "Ordnerfarbe ändern", "Changer la couleur du dossier", "Cambiar color de carpeta", "Cambia colore cartella", "Alterar cor da pasta", "Zmień kolor folderu", "Klasör rengini değiştir", "Mapkleur wijzigen", "تغيير لون المجلد", "फ़ोल्डर का रंग बदलें", "フォルダの色を変更", "폴더 색상 변경", "更改文件夹颜色", "Đổi màu thư mục", "เปลี่ยนสีโฟลเดอร์", "Ubah warna folder", "تغییر رنگ پوشه", "Change folder color"),
        };

        new AlertDialog.Builder(activity)
                .setTitle(folderTitle)
                .setItems(items, (dialog, which) -> {
                    if (which == 0) {
                        openFolderUrls(activity, folderId, folderTitle, lang);
                    } else if (which == 1) {
                        showFolderColorPicker(activity, folderId, folderTitle, favicon, lang);
                    }
                })
                .setNegativeButton(trClose(lang), null)
                .show();
    }

    private static void showFolderColorPicker(final Activity activity, final long folderId, final String folderTitle, final ImageView favicon, final String lang) {
        final String[] colorNames = "ru".equals(lang)
                ? new String[] { "По умолчанию", "Синий One UI", "Зеленый", "Фиолетовый", "Оранжевый", "Красный", "Бирюзовый", "Розовый" }
                : ("uk".equals(lang)
                ? new String[] { "За замовчуванням", "Синій One UI", "Зелений", "Фіолетовий", "Помаранчевий", "Червоний", "Бірюзовий", "Рожевий" }
                : new String[] { "Default", "One UI Blue", "Green", "Purple", "Orange", "Red", "Teal", "Pink" });

        new AlertDialog.Builder(activity)
                .setTitle(folderTitle)
                .setItems(colorNames, (dialog, which) -> {
                    int color = (which >= 0 && which < FOLDER_PALETTE_COLORS.length) ? FOLDER_PALETTE_COLORS[which] : 0;
                    saveFolderColor(activity, folderId, color);
                    if (favicon != null) {
                        applyFolderIcon(activity, favicon, color);
                    }
                })
                .setNegativeButton("ru".equals(lang) ? "Отмена" : ("uk".equals(lang) ? "Скасувати" : "Cancel"), null)
                .show();
    }

    private static void copyUrl(Context ctx, String url, String lang) {
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("URL", url));
                String msg = "ru".equals(lang) ? "Ссылка скопирована"
                        : ("uk".equals(lang) ? "Посилання скопійовано" : "Link copied");
                Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable ignored) {}
    }

    private static void addToStartPage(Context ctx, String title, String url, String lang) {
        try {
            String raw = SBrowserXPrefs.getStartPageShortcutsJson(ctx);
            JSONArray arr;
            try {
                arr = new JSONArray(raw != null && !raw.trim().isEmpty() ? raw : "[]");
            } catch (Throwable ignored) {
                arr = new JSONArray();
            }
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o != null && url.equalsIgnoreCase(o.optString("url", ""))) {
                    String exists = "ru".equals(lang) ? "Уже есть на стартовой странице"
                            : ("uk".equals(lang) ? "Вже є на стартовій сторінці" : "Already on Start Page");
                    Toast.makeText(ctx, exists, Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            JSONObject item = new JSONObject();
            item.put("title", title != null && !title.isEmpty() ? title : extractDisplayHost(url));
            item.put("url", url);
            arr.put(item);
            SBrowserXPrefs.setStartPageShortcutsJson(ctx, arr.toString());
            String added = "ru".equals(lang) ? "Добавлено на стартовую SBrowserX"
                    : ("uk".equals(lang) ? "Додано на стартову SBrowserX" : "Added to SBrowserX Start Page");
            Toast.makeText(ctx, added, Toast.LENGTH_SHORT).show();
        } catch (Throwable t) {
            Log.w(TAG, "addToStartPage failed", t);
        }
    }

    private static void openUrlInTab(Activity activity, String url, boolean secretMode) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.setPackage(activity.getPackageName());
            intent.putExtra("com.android.browser.application_id", activity.getPackageName());
            intent.putExtra("create_new_tab", true);
            if (secretMode) {
                intent.putExtra("com.sec.android.app.sbrowser.beta.secretmode", true);
                intent.putExtra("secret_mode", true);
                intent.putExtra("com.google.android.apps.chrome.EXTRA_OPEN_NEW_INCOGNITO_TAB", true);
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
        } catch (Throwable t) {
            Log.w(TAG, "openUrlInTab failed", t);
        }
    }

    private static void openFolderUrls(final Activity activity, final long folderId, final String folderTitle, final String lang) {
        final Context appCtx = activity.getApplicationContext();
        new Thread(() -> {
            final List<String> urls = SBrowserXBookmarkBackup.getBookmarkUrlsInFolder(appCtx, folderId);
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (urls == null || urls.isEmpty()) {
                    String empty = "ru".equals(lang) ? "В этой папке нет ссылок"
                            : ("uk".equals(lang) ? "У цій папці немає посилань" : "No bookmarks in this folder");
                    Toast.makeText(activity, empty, Toast.LENGTH_SHORT).show();
                    return;
                }
                final int maxTabs = Math.min(urls.size(), 20);
                Runnable launcher = () -> {
                    for (int i = 0; i < maxTabs; i++) {
                        openUrlInTab(activity, urls.get(i), false);
                    }
                    String opened = "ru".equals(lang) ? ("Открыто вкладок: " + maxTabs)
                            : ("uk".equals(lang) ? ("Відкрито вкладок: " + maxTabs) : ("Opened tabs: " + maxTabs));
                    Toast.makeText(activity, opened, Toast.LENGTH_SHORT).show();
                };
                if (maxTabs > 5) {
                    String msg = "ru".equals(lang)
                            ? ("Открыть " + maxTabs + " вкладок из «" + folderTitle + "»?")
                            : ("uk".equals(lang)
                            ? ("Відкрити " + maxTabs + " вкладок з «" + folderTitle + "»?")
                            : ("Open " + maxTabs + " tabs from \"" + folderTitle + "\"?"));
                    new AlertDialog.Builder(activity)
                            .setTitle(folderTitle)
                            .setMessage(msg)
                            .setNegativeButton("ru".equals(lang) ? "Отмена" : ("uk".equals(lang) ? "Скасувати" : "Cancel"), null)
                            .setPositiveButton("ru".equals(lang) ? "Открыть" : ("uk".equals(lang) ? "Відкрити" : "Open"), (d, w) -> launcher.run())
                            .show();
                } else {
                    launcher.run();
                }
            });
        }, "SBrowserX-OpenFolder").start();
    }

    public static void onPrepareBookmarkOptionsMenu(Object fragment, Menu menu) {
        if (menu == null) return;
        try {
            String lang = getLang();
            String exportLabel = tr(lang, "Экспорт / Импорт закладок", "Експорт / Імпорт закладок", "Lesezeichen exportieren / importieren", "Exporter / Importer les favoris", "Exportar / Importar marcadores", "Esporta / Importa preferiti", "Exportar / Importar favoritos", "Eksport / Import zakładek", "Yer imlerini dışa / içe aktar", "Bladwijzers exporteren / importeren", "تصدير / استيراد الإشارات", "बुकमार्क निर्यात / आयात", "ブックマークの書き出し / 読み込み", "북마크 내보내기 / 가져오기", "导出 / 导入书签", "Xuất / Nhập dấu trang", "ส่งออก / นำเข้าบุ๊กมาร์ก", "Ekspor / Impor bookmark", "خروجی / ورودی نشانک‌ها", "Export / Import bookmarks");
            String dedupLabel = tr(lang, "Найти дубликаты", "Знайти дублікати", "Duplikate finden", "Trouver les doublons", "Buscar duplicados", "Trova duplicati", "Encontrar duplicados", "Znajdź duplikaty", "Yinelenenleri bul", "Duplicaten zoeken", "البحث عن التكرارات", "डुप्लिकेट खोजें", "重複を検索", "중복 항목 찾기", "查找重复项", "Tìm mục trùng lặp", "ค้นหารายการซ้ำ", "Temukan duplikat", "یافتن موارد تکراری", "Find duplicates");
            String openAllLabel = tr(lang, "Открыть папку в новых вкладках", "Відкрити папку в нових вкладках", "Ordner in neuen Tabs öffnen", "Ouvrir le dossier dans de nouveaux onglets", "Abrir carpeta en nuevas pestañas", "Apri cartella in nuove schede", "Abrir pasta em novas guias", "Otwórz folder w nowych kartach", "Klasörü yeni sekmelerde aç", "Map openen in nieuwe tabbladen", "فتح المجلد في علامات تبويب جديدة", "फ़ोल्डर को नए टैब में खोलें", "フォルダを新しいタブで開く", "새 탭에서 폴더 열기", "在新标签页中打开文件夹", "Mở thư mục trong thẻ mới", "เปิดโฟลเดอร์ในแท็บใหม่", "Buka folder di tab baru", "باز کردن پوشه در برگه‌های جدید", "Open folder in new tabs");

            if (menu.findItem(MENU_ID_IMPORT_EXPORT) == null) {
                MenuItem mi = menu.add(Menu.NONE, MENU_ID_IMPORT_EXPORT, 990, exportLabel);
                mi.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
            }
            if (menu.findItem(MENU_ID_DEDUP) == null) {
                MenuItem mi = menu.add(Menu.NONE, MENU_ID_DEDUP, 991, dedupLabel);
                mi.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
            }
            if (menu.findItem(MENU_ID_OPEN_FOLDER) == null) {
                MenuItem mi = menu.add(Menu.NONE, MENU_ID_OPEN_FOLDER, 992, openAllLabel);
                mi.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
            }
        } catch (Throwable t) {
            Log.w(TAG, "onPrepareBookmarkOptionsMenu failed", t);
        }
    }

    public static boolean onBookmarkOptionsItemSelected(Object fragment, MenuItem item) {
        if (item == null) return false;
        int id = item.getItemId();
        if (id != MENU_ID_IMPORT_EXPORT && id != MENU_ID_DEDUP && id != MENU_ID_OPEN_FOLDER) return false;

        Activity activity = resolveActivity(fragment);
        if (activity == null) return false;

        try {
            if (id == MENU_ID_IMPORT_EXPORT) {
                Intent intent = new Intent(activity, SBrowserXBackupActivity.class);
                activity.startActivity(intent);
                return true;
            }
            if (id == MENU_ID_DEDUP) {
                showDuplicatesDialog(activity);
                return true;
            }
            if (id == MENU_ID_OPEN_FOLDER) {
                String lang = getLang();
                String label = "ru".equals(lang) ? "Закладки" : ("uk".equals(lang) ? "Закладки" : "Bookmarks");
                openFolderUrls(activity, sLastViewedParentId, label, lang);
                return true;
            }
        } catch (Throwable t) {
            Log.w(TAG, "onBookmarkOptionsItemSelected failed", t);
        }
        return false;
    }

    private static void showDuplicatesDialog(final Activity activity) {
        final String lang = getLang();
        final Context appCtx = activity.getApplicationContext();
        new Thread(() -> {
            final SBrowserXBookmarkBackup.DuplicateReport report =
                    SBrowserXBookmarkBackup.findDuplicateBookmarks(appCtx);
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (report == null || report.duplicateIds.isEmpty()) {
                    String msg = "ru".equals(lang) ? "Дубликаты закладок не найдены"
                            : ("uk".equals(lang) ? "Дублікати закладок не знайдено" : "No duplicate bookmarks found");
                    Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show();
                    return;
                }
                int dupCount = report.duplicateIds.size();
                int urlCount = report.uniqueDuplicateUrls;
                String title = "ru".equals(lang) ? "Дубликаты закладок"
                        : ("uk".equals(lang) ? "Дублікати закладок" : "Duplicate bookmarks");
                String msg = "ru".equals(lang)
                        ? ("Найдено лишних закладок: " + dupCount + " (повторяющихся ссылок: " + urlCount + "). Самая ранняя копия каждой ссылки сохранится.")
                        : ("uk".equals(lang)
                        ? ("Знайдено зайвих закладок: " + dupCount + " (повторюваних посилань: " + urlCount + "). Найраніша копія кожного посилання збережеться.")
                        : ("Found " + dupCount + " duplicate bookmarks (" + urlCount + " repeated URLs). The earliest copy of each URL will be kept."));
                String posBtn = "ru".equals(lang) ? "Удалить лишние"
                        : ("uk".equals(lang) ? "Видалити зайві" : "Remove duplicates");
                String negBtn = "ru".equals(lang) ? "Отмена"
                        : ("uk".equals(lang) ? "Скасувати" : "Cancel");

                new AlertDialog.Builder(activity)
                        .setTitle(title)
                        .setMessage(msg)
                        .setNegativeButton(negBtn, null)
                        .setPositiveButton(posBtn, (d, w) -> {
                            new Thread(() -> {
                                final int deleted = SBrowserXBookmarkBackup.deleteDuplicateBookmarks(appCtx, report.duplicateIds);
                                invalidateFolderCountsCache();
                                activity.runOnUiThread(() -> {
                                    if (activity.isFinishing() || activity.isDestroyed()) return;
                                    String done = "ru".equals(lang)
                                            ? ("Удалено дубликатов: " + deleted)
                                            : ("uk".equals(lang)
                                            ? ("Видалено дублікатів: " + deleted)
                                            : ("Removed " + deleted + " duplicates"));
                                    Toast.makeText(activity, done, Toast.LENGTH_SHORT).show();
                                });
                            }, "SBrowserX-DedupDel").start();
                        })
                        .show();
            });
        }, "SBrowserX-DedupScan").start();
    }

    private static Activity resolveActivity(Object fragment) {
        if (fragment == null) return null;
        try {
            Method m = fragment.getClass().getMethod("getActivity");
            Object act = m.invoke(fragment);
            if (act instanceof Activity) return (Activity) act;
        } catch (Throwable ignored) {}
        return null;
    }

    private static String getLang() {
        try {
            String l = Locale.getDefault().getLanguage();
            return l != null ? l.toLowerCase(Locale.US) : "en";
        } catch (Throwable ignored) {
            return "en";
        }
    }

    private static String trClose(String lang) {
        return tr(lang, "Закрыть", "Закрити", "Schließen", "Fermer", "Cerrar", "Chiudi", "Fechar", "Zamknij", "Kapat", "Sluiten", "إغلاق", "बंद करें", "閉じる", "닫기", "关闭", "Đóng", "ปิด", "Tutup", "بستن", "Close");
    }

    private static String tr(String lang, String ru, String uk, String de, String fr, String es, String it,
                             String pt, String pl, String trStr, String nl, String ar, String hi, String ja,
                             String ko, String zh, String vi, String th, String id, String fa, String en) {
        switch (lang) {
            case "ru": return ru;
            case "uk": return uk;
            case "de": return de;
            case "fr": return fr;
            case "es": return es;
            case "it": return it;
            case "pt": return pt;
            case "pl": return pl;
            case "tr": return trStr;
            case "nl": return nl;
            case "ar": return ar;
            case "hi": return hi;
            case "ja": return ja;
            case "ko": return ko;
            case "zh": return zh;
            case "vi": return vi;
            case "th": return th;
            case "id": return id;
            case "fa": return fa;
            default: return en;
        }
    }
}
