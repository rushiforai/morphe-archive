package app.template.extension.zalo.media;

import android.app.Dialog;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.buglog.ZenLog;

/**
 * Zoomable photo annotation & privacy editor with pinch-to-zoom (1x-8x), 2-finger pan,
 * tap-to-select/move/resize/re-edit, professional CAD DIM rendering, Zalo-style full-screen
 * text editor, and a cohesive 24x24 custom vector icon set.
 */
public final class ZenPhotoEditor {
    private ZenPhotoEditor() { }

    private static final String BUTTON_TAG = "zen_photo_draw_btn";
    private static final String TAG = "ZenPhotoEditor";
    private static final int MAX_DECODE_EDGE_PX = 2560;

    // Translucent dark surfaces
    private static final int SURFACE_TRANSLUCENT_BLACK = 0xC40A0C12;
    private static final int SURFACE_POPUP_BLACK = 0xEC12151E;
    private static final int SURFACE_CARD = 0x99202532;
    private static final int SURFACE_PILL = 0xAA262B38;
    private static final int BORDER_SUBTLE = 0x33FFFFFF;
    private static final int ACCENT_BLUE = 0xFF0068FF;
    private static final int TEXT_PRIMARY = 0xFFF5F7FA;
    private static final int TEXT_SECONDARY = 0xFFB0B9CA;

    private static final int TEXT_STYLE_PLAIN = 0;
    private static final int TEXT_STYLE_SOLID_BG = 1;
    private static final int TEXT_STYLE_TRANSLUCENT_BG = 2;

    private static final int ALIGN_CENTER = 0;
    private static final int ALIGN_LEFT = 1;
    private static final int ALIGN_RIGHT = 2;

    private static final int[] ZALO_TEXT_COLORS = {
        0xFFFFFFFF, // White
        0xFF1C1C1E, // Black
        0xFFFF3B30, // Red
        0xFFFF9500, // Orange
        0xFFFFCC00, // Yellow
        0xFF34C759, // Green
        0xFF32ADE6, // Cyan
        0xFF007AFF, // Blue
        0xFFAF52DE, // Purple
        0xFFFF2D55  // Pink
    };

    private static final class PhotoTarget {
        final Bitmap bitmap;
        final Object landingPageView;
        final Object landingPhotoView;
        final Object mediaItem;

        PhotoTarget(Bitmap bitmap, Object landingPageView, Object landingPhotoView, Object mediaItem) {
            this.bitmap = bitmap;
            this.landingPageView = landingPageView;
            this.landingPhotoView = landingPhotoView;
            this.mediaItem = mediaItem;
        }
    }

    /** Pure visible intersection area helper used to reject offscreen ViewPager neighbor pages. */
    public static int computeIntersectionArea(int leftA, int topA, int rightA, int bottomA,
            int leftB, int topB, int rightB, int bottomB) {
        int left = Math.max(leftA, leftB);
        int top = Math.max(topA, topB);
        int right = Math.min(rightA, rightB);
        int bottom = Math.min(bottomA, bottomB);
        if (right <= left || bottom <= top) return 0;
        long area = (long) (right - left) * (long) (bottom - top);
        return area > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) area;
    }

    /** Pure distance from point (px, py) to line segment (x1, y1)-(x2, y2). */
    public static float pointToSegmentDistance(float px, float py, float x1, float y1, float x2, float y2) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float lenSq = dx * dx + dy * dy;
        if (lenSq <= 0.0001f) return (float) Math.hypot(px - x1, py - y1);
        float t = Math.max(0f, Math.min(1f, ((px - x1) * dx + (py - y1) * dy) / lenSq));
        float projX = x1 + t * dx;
        float projY = y1 + t * dy;
        return (float) Math.hypot(px - projX, py - projY);
    }

    /** Pure orientation angle + horizontal flip decision for EXIF orientation tags. */
    public static int exifRotationDegrees(int exifOrientation) {
        return switch (exifOrientation) {
            case ExifInterface.ORIENTATION_ROTATE_90, ExifInterface.ORIENTATION_TRANSPOSE -> 90;
            case ExifInterface.ORIENTATION_ROTATE_180 -> 180;
            case ExifInterface.ORIENTATION_ROTATE_270, ExifInterface.ORIENTATION_TRANSVERSE -> 270;
            default -> 0;
        };
    }

    public static boolean exifFlipHorizontal(int exifOrientation) {
        return exifOrientation == ExifInterface.ORIENTATION_FLIP_HORIZONTAL
            || exifOrientation == ExifInterface.ORIENTATION_FLIP_VERTICAL
            || exifOrientation == ExifInterface.ORIENTATION_TRANSPOSE
            || exifOrientation == ExifInterface.ORIENTATION_TRANSVERSE;
    }

    public static int exifScaleY(int exifOrientation) {
        return exifOrientation == ExifInterface.ORIENTATION_FLIP_VERTICAL ? -1 : 1;
    }

    public static int exifScaleX(int exifOrientation) {
        return exifFlipHorizontal(exifOrientation) && exifOrientation != ExifInterface.ORIENTATION_FLIP_VERTICAL
            ? -1 : 1;
    }

    /** True when the color/stroke options dock sits on the right rail instead of the bottom dock. */
    public static boolean useRightOptionsDock(int screenWidthDp) {
        return screenWidthDp >= 600;
    }

    private enum Tool {
        PEN, HIGHLIGHTER, MOSAIC, NUMBER, DIM, CALLOUT, ARROW, LINE, CLOUD, RECT, OVAL, TEXT
    }

    private static final int[] COLORS = {
        0xFFFF3B30, // Red
        0xFFFF6B35, // Coral Orange
        0xFFFF9500, // Orange
        0xFFFFCC00, // Yellow
        0xFFA8E600, // Lime
        0xFF34C759, // Green
        0xFF00C7BE, // Teal
        0xFF32ADE6, // Cyan
        0xFF007AFF, // Blue
        0xFF5856D6, // Indigo
        0xFFAF52DE, // Purple
        0xFFFF2D55, // Pink
        0xFFFF85A2, // Rose
        0xFF8E5A3C, // Brown
        0xFFFFFFFF, // White
        0xFFD1D5DB, // Light Gray
        0xFF6B7280, // Gray
        0xFF1C1C1E  // Black
    };

    private static final float MIN_STROKE_WIDTH = 3f;
    private static final float MAX_STROKE_WIDTH = 36f;
    private static final float DEFAULT_STROKE_WIDTH = 14f;

    /** Attaches the clean text-only Edit/Annotate pill to Zalo's photo preview (no icon). */
    public static void attach(View previewRoot) {
        if (!(previewRoot instanceof ViewGroup root)) return;
        if (root.findViewWithTag(BUTTON_TAG) != null) return;
        Context context = root.getContext();
        float density = context.getResources().getDisplayMetrics().density;

        TextView button = new TextView(context);
        button.setTag(BUTTON_TAG);
        button.setText("Chỉnh & Vẽ");
        button.setTextColor(TEXT_PRIMARY);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setGravity(Gravity.CENTER);
        button.setMinimumHeight(Math.round(42 * density));
        button.setPadding(Math.round(16 * density), Math.round(8 * density),
            Math.round(16 * density), Math.round(8 * density));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xD9141822);
        bg.setCornerRadius(21 * density);
        bg.setStroke(Math.max(1, Math.round(density)), 0x40FFFFFF);
        button.setBackground(bg);
        button.setElevation(8 * density);
        button.setContentDescription("Chỉnh và vẽ chú thích ảnh");

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.TOP | Gravity.END);
        lp.topMargin = Math.round(52 * density);
        lp.rightMargin = Math.round(14 * density);
        root.addView(button, lp);

        button.setOnClickListener(v -> {
            PhotoTarget target = extractActivePhotoTarget(root);
            if (target == null || target.bitmap == null) {
                Toast.makeText(context, "Không lấy được ảnh để sửa", Toast.LENGTH_SHORT).show();
                return;
            }
            openEditor(context, target);
        });
    }

    private static PhotoTarget extractActivePhotoTarget(ViewGroup root) {
        Object landingPageView = null;
        Object activeItem = null;
        Object activePhotoView = null;

        Context context = root.getContext();
        int pagerId = context.getResources().getIdentifier("landing_page_pager", "id", context.getPackageName());
        View pager = pagerId != 0 ? root.findViewById(pagerId) : null;
        if (pager instanceof ViewGroup pagerGroup) {
            for (int i = 0; i < pagerGroup.getChildCount(); i++) {
                View child = pagerGroup.getChildAt(i);
                if (child.getClass().getName().endsWith(".LandingPhotoView")) {
                    try {
                        Object candidateOwner = child.getClass().getField("c").get(child);
                        if (candidateOwner != null) {
                            landingPageView = candidateOwner;
                            break;
                        }
                    } catch (ReflectiveOperationException | RuntimeException ignored) { }
                }
            }
        }

        if (landingPageView != null) {
            try {
                activeItem = landingPageView.getClass().getMethod("Y6").invoke(landingPageView);
                if (activeItem != null) {
                    activePhotoView = landingPageView.getClass()
                        .getMethod("W6", activeItem.getClass())
                        .invoke(landingPageView, activeItem);
                }
            } catch (ReflectiveOperationException | RuntimeException failure) {
                ZenLog.swallowedOnce(Patch.SAVE_MEDIA, TAG, "active MediaItem lookup failed", failure);
            }
        }

        Bitmap bitmap = null;
        if (activeItem != null) {
            String editedPath = readStringField(activeItem, "l");
            String origPath = invokeStringMethod(activeItem, "e0");
            bitmap = decodeOrientedBitmap(editedPath, MAX_DECODE_EDGE_PX);
            if (bitmap == null) bitmap = decodeOrientedBitmap(origPath, MAX_DECODE_EDGE_PX);
        }
        if (bitmap == null && activePhotoView instanceof ViewGroup activeGroup) {
            bitmap = extractFromLandingPhotoView(activePhotoView, activeGroup);
        }
        if (bitmap == null) {
            View scope = (pager instanceof ViewGroup) ? pager : root;
            ImageView visible = findMostVisibleImageView((ViewGroup) scope);
            bitmap = extractImageViewBitmap(visible);
        }
        return bitmap == null ? null : new PhotoTarget(bitmap, landingPageView, activePhotoView, activeItem);
    }

    private static Bitmap extractFromLandingPhotoView(Object photoViewObj, ViewGroup photoViewGroup) {
        try {
            Object k2d = photoViewObj.getClass().getField("a2").get(photoViewObj);
            if (k2d != null) {
                Object bmp = k2d.getClass().getField("c").get(k2d);
                if (bmp instanceof Bitmap raw && !raw.isRecycled()) {
                    return raw.copy(Bitmap.Config.ARGB_8888, false);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        return extractImageViewBitmap(findMostVisibleImageView(photoViewGroup));
    }

    private static Bitmap extractImageViewBitmap(ImageView iv) {
        if (iv == null) return null;
        Drawable d = iv.getDrawable();
        if (d instanceof BitmapDrawable bd && bd.getBitmap() != null && !bd.getBitmap().isRecycled()) {
            return bd.getBitmap().copy(Bitmap.Config.ARGB_8888, false);
        }
        if (iv.getWidth() > 0 && iv.getHeight() > 0) {
            Bitmap copy = Bitmap.createBitmap(iv.getWidth(), iv.getHeight(), Bitmap.Config.ARGB_8888);
            iv.draw(new Canvas(copy));
            return copy;
        }
        return null;
    }

    private static ImageView findMostVisibleImageView(ViewGroup root) {
        Rect rootRect = new Rect();
        if (!root.getGlobalVisibleRect(rootRect)) {
            return findLargestImageView(root, null);
        }
        return findMostVisibleRecursive(root, rootRect, null, new int[]{0});
    }

    private static ImageView findMostVisibleRecursive(View view, Rect rootRect, ImageView best, int[] bestArea) {
        if (view instanceof ImageView iv && iv.isShown() && iv.getDrawable() != null
                && iv.getWidth() > 100 && iv.getHeight() > 100) {
            Rect rect = new Rect();
            if (iv.getGlobalVisibleRect(rect)) {
                int area = computeIntersectionArea(
                    rect.left, rect.top, rect.right, rect.bottom,
                    rootRect.left, rootRect.top, rootRect.right, rootRect.bottom);
                if (area > bestArea[0]) {
                    bestArea[0] = area;
                    best = iv;
                }
            }
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                best = findMostVisibleRecursive(group.getChildAt(i), rootRect, best, bestArea);
            }
        }
        return best;
    }

    private static ImageView findLargestImageView(View view, ImageView best) {
        if (view instanceof ImageView iv && iv.isShown() && iv.getDrawable() != null
                && iv.getWidth() > 100 && iv.getHeight() > 100) {
            int area = iv.getWidth() * iv.getHeight();
            int bestArea = best == null ? 0 : best.getWidth() * best.getHeight();
            if (area > bestArea) best = iv;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                best = findLargestImageView(group.getChildAt(i), best);
            }
        }
        return best;
    }

    private static Bitmap decodeOrientedBitmap(String path, int maxEdge) {
        if (path == null || path.isEmpty()) return null;
        File file = new File(path);
        if (!file.isFile() || !file.canRead()) return null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            int sample = 1;
            int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
            while (maxDim / sample > maxEdge) sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap raw = BitmapFactory.decodeFile(path, opts);
            if (raw == null) return null;

            int orientation = ExifInterface.ORIENTATION_NORMAL;
            try {
                orientation = new ExifInterface(path).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            } catch (Exception ignored) { }
            int rot = exifRotationDegrees(orientation);
            int sx = exifScaleX(orientation);
            int sy = exifScaleY(orientation);
            if (rot == 0 && sx == 1 && sy == 1) {
                return raw.getConfig() == Bitmap.Config.ARGB_8888 ? raw : raw.copy(Bitmap.Config.ARGB_8888, false);
            }
            Matrix m = new Matrix();
            if (sx != 1 || sy != 1) m.postScale(sx, sy);
            if (rot != 0) m.postRotate(rot);
            Bitmap oriented = Bitmap.createBitmap(raw, 0, 0, raw.getWidth(), raw.getHeight(), m, true);
            if (oriented != raw) raw.recycle();
            return oriented;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String readStringField(Object target, String name) {
        try {
            Object v = target.getClass().getField(name).get(target);
            return v instanceof String ? (String) v : "";
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return "";
        }
    }

    private static String invokeStringMethod(Object target, String name) {
        try {
            Object v = target.getClass().getMethod(name).invoke(target);
            return v instanceof String ? (String) v : "";
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return "";
        }
    }

    public static void openEditor(Context context, Bitmap source) {
        if (source == null) return;
        openEditor(context, new PhotoTarget(source, null, null, null));
    }

    private static void openEditor(Context context, PhotoTarget target) {
        Bitmap source = target.bitmap;
        Dialog dialog = new Dialog(context, android.R.style.Theme_Black_NoTitleBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        float density = context.getResources().getDisplayMetrics().density;

        FrameLayout container = new FrameLayout(context);
        container.setBackgroundColor(0xFF090B0F);

        ZoomDrawCanvas canvasView = new ZoomDrawCanvas(context, source);
        container.addView(canvasView, new FrameLayout.LayoutParams(-1, -1));

        // Floating HUD container padded cleanly by safe system/cutout/nav insets
        FrameLayout hud = new FrameLayout(context);
        container.addView(hud, new FrameLayout.LayoutParams(-1, -1));

        Tool[] tools = {
            Tool.PEN, Tool.HIGHLIGHTER, Tool.MOSAIC, Tool.NUMBER, Tool.DIM, Tool.CALLOUT,
            Tool.ARROW, Tool.LINE, Tool.CLOUD, Tool.RECT, Tool.OVAL, Tool.TEXT
        };
        String[] toolNames = {
            "Bút", "Sáng", "Mờ", "Số", "Dim", "Chú thích",
            "Mũi tên", "Thẳng", "Mây", "Khung", "Tròn", "Chữ"
        };
        List<LinearLayout> toolCards = new ArrayList<>();
        List<View> colorDots = new ArrayList<>();

        Runnable refreshToolSelection = () -> {
            for (int j = 0; j < toolCards.size(); j++) {
                styleCardButton(toolCards.get(j), tools[j] == canvasView.currentTool, density);
            }
        };

        // --- Left Rail (capsule pill with circular icon-only buttons) ---
        LinearLayout leftDock = new LinearLayout(context);
        leftDock.setOrientation(LinearLayout.VERTICAL);
        leftDock.setGravity(Gravity.CENTER_HORIZONTAL);
        leftDock.setBackground(translucentPanelDrawable(999, density));
        leftDock.setElevation(8 * density);
        int railPadH = Math.round(6 * density);
        int railPadV = Math.round(8 * density);
        leftDock.setPadding(railPadH, railPadV, railPadH, railPadV);

        int circleBtnSize = Math.round(42 * density);
        for (int i = 0; i < tools.length; i++) {
            final int idx = i;
            LinearLayout tb = toolCard(context, tools[idx], toolNames[idx], i == 0, density);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(circleBtnSize, circleBtnSize);
            if (i > 0) tlp.topMargin = Math.round(6 * density);
            tb.setOnClickListener(v -> {
                canvasView.currentTool = tools[idx];
                canvasView.clearSelection();
                refreshToolSelection.run();
            });
            toolCards.add(tb);
            leftDock.addView(tb, tlp);
        }

        ScrollView leftScroll = new ScrollView(context);
        leftScroll.setVerticalScrollBarEnabled(false);
        leftScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        leftScroll.addView(leftDock);
        FrameLayout.LayoutParams leftLp = new FrameLayout.LayoutParams(-2, -2, Gravity.START | Gravity.CENTER_VERTICAL);
        leftLp.setMargins(Math.round(8 * density), Math.round(10 * density), 0, Math.round(10 * density));
        hud.addView(leftScroll, leftLp);

        // --- Right Rail (capsule pill: Circular Actions + Scrollable Colors + Stroke Slider) ---
        LinearLayout rightDock = new LinearLayout(context);
        rightDock.setOrientation(LinearLayout.VERTICAL);
        rightDock.setGravity(Gravity.CENTER_HORIZONTAL);
        rightDock.setBackground(translucentPanelDrawable(999, density));
        rightDock.setElevation(8 * density);
        rightDock.setPadding(railPadH, railPadV, railPadH, railPadV);

        int actionBtnW = circleBtnSize;
        int actionBtnH = circleBtnSize;
        int actionGap = Math.round(6 * density);

        FrameLayout doneBtn = vectorActionPill(context, "done", "Hoàn thiện và sẵn sàng gửi", ACCENT_BLUE, density);
        doneBtn.setOnClickListener(v -> finishAndPrepareSend(context, dialog, target, canvasView));
        rightDock.addView(doneBtn, new LinearLayout.LayoutParams(actionBtnW, actionBtnH));

        FrameLayout redoBtn = vectorActionPill(context, "redo", "Làm lại", SURFACE_PILL, density);
        redoBtn.setOnClickListener(v -> canvasView.redo());
        LinearLayout.LayoutParams redoLp = new LinearLayout.LayoutParams(actionBtnW, actionBtnH);
        redoLp.topMargin = actionGap;
        rightDock.addView(redoBtn, redoLp);

        FrameLayout undoBtn = vectorActionPill(context, "undo", "Hoàn tác", SURFACE_PILL, density);
        undoBtn.setOnClickListener(v -> canvasView.undo());
        LinearLayout.LayoutParams undoLp = new LinearLayout.LayoutParams(actionBtnW, actionBtnH);
        undoLp.topMargin = actionGap;
        rightDock.addView(undoBtn, undoLp);

        FrameLayout rotateBtn = vectorActionPill(context, "rotate", "Xoay 90°", SURFACE_PILL, density);
        rotateBtn.setOnClickListener(v -> canvasView.rotate90());
        LinearLayout.LayoutParams rotLp = new LinearLayout.LayoutParams(actionBtnW, actionBtnH);
        rotLp.topMargin = actionGap;
        rightDock.addView(rotateBtn, rotLp);

        FrameLayout clearBtn = vectorActionPill(context, "clear", "Xóa hết nét vẽ", SURFACE_PILL, density);
        clearBtn.setOnClickListener(v -> {
            if (!canvasView.hasAnnotations()) return;
            showConfirmClearDialog(context, density, canvasView::clearAll);
        });
        LinearLayout.LayoutParams clearLp = new LinearLayout.LayoutParams(actionBtnW, actionBtnH);
        clearLp.topMargin = actionGap;
        rightDock.addView(clearBtn, clearLp);

        FrameLayout saveGalleryBtn = vectorActionPill(context, "save", "Lưu vào thư viện", SURFACE_PILL, density);
        saveGalleryBtn.setOnClickListener(v -> {
            Bitmap rendered = canvasView.renderFinalBitmap();
            Uri savedUri = saveBitmapToGallery(context, rendered);
            rendered.recycle();
            Toast.makeText(context,
                savedUri != null ? "Đã lưu bản sao vào Pictures/ZenZalo" : "Không thể lưu ảnh",
                Toast.LENGTH_SHORT).show();
        });
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(actionBtnW, actionBtnH);
        saveLp.topMargin = actionGap;
        rightDock.addView(saveGalleryBtn, saveLp);

        View topDivider = new View(context);
        topDivider.setBackgroundColor(BORDER_SUBTLE);
        LinearLayout.LayoutParams topDivLp = new LinearLayout.LayoutParams(Math.round(30 * density), Math.max(1, Math.round(density)));
        topDivLp.topMargin = Math.round(8 * density);
        topDivLp.bottomMargin = Math.round(6 * density);
        rightDock.addView(topDivider, topDivLp);

        VerticalStrokeSlider strokeSlider = new VerticalStrokeSlider(context, canvasView, density);

        ScrollView colorScroll = new ScrollView(context) {
            @Override public boolean onTouchEvent(MotionEvent ev) {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                return super.onTouchEvent(ev);
            }
        };
        colorScroll.setVerticalScrollBarEnabled(false);
        colorScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout colorList = new LinearLayout(context);
        colorList.setOrientation(LinearLayout.VERTICAL);
        colorList.setGravity(Gravity.CENTER_HORIZONTAL);
        for (int color : COLORS) {
            FrameLayout hitTarget = colorSwatch(context, color, color == canvasView.currentColor,
                colorDots, canvasView, strokeSlider::invalidate, density);
            colorList.addView(hitTarget, new LinearLayout.LayoutParams(
                Math.round(42 * density), Math.round(34 * density)));
        }
        colorScroll.addView(colorList, new FrameLayout.LayoutParams(-2, -2));
        rightDock.addView(colorScroll, new LinearLayout.LayoutParams(
            Math.round(42 * density), Math.round(204 * density)));

        View bottomDivider = new View(context);
        bottomDivider.setBackgroundColor(BORDER_SUBTLE);
        LinearLayout.LayoutParams botDivLp = new LinearLayout.LayoutParams(Math.round(30 * density), Math.max(1, Math.round(density)));
        botDivLp.topMargin = Math.round(6 * density);
        botDivLp.bottomMargin = Math.round(8 * density);
        rightDock.addView(bottomDivider, botDivLp);

        rightDock.addView(strokeSlider, new LinearLayout.LayoutParams(
            Math.round(46 * density), Math.round(128 * density)));

        ScrollView rightScroll = new ScrollView(context);
        rightScroll.setVerticalScrollBarEnabled(false);
        rightScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        rightScroll.addView(rightDock);
        FrameLayout.LayoutParams rightLp = new FrameLayout.LayoutParams(-2, -2, Gravity.END | Gravity.CENTER_VERTICAL);
        rightLp.setMargins(0, Math.round(10 * density), Math.round(8 * density), Math.round(10 * density));
        hud.addView(rightScroll, rightLp);

        Runnable syncEditorState = () -> {
            boolean canUndo = canvasView.canUndo();
            boolean canRedo = canvasView.canRedo();
            boolean hasAny = canvasView.hasAnnotations();
            undoBtn.setEnabled(canUndo);
            undoBtn.setAlpha(canUndo ? 1f : 0.35f);
            redoBtn.setEnabled(canRedo);
            redoBtn.setAlpha(canRedo ? 1f : 0.35f);
            clearBtn.setEnabled(hasAny);
            clearBtn.setAlpha(hasAny ? 1f : 0.35f);
        };
        canvasView.onStateChanged = syncEditorState;
        syncEditorState.run();

        dialog.setOnDismissListener(d -> canvasView.recycleSource());
        dialog.setContentView(container);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0xFF090B0F));
            window.setWindowAnimations(0);
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
                | WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION
                | WindowManager.LayoutParams.FLAG_FULLSCREEN);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
            if (Build.VERSION.SDK_INT >= 28) {
                WindowManager.LayoutParams attrs = window.getAttributes();
                attrs.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                window.setAttributes(attrs);
            }
            if (Build.VERSION.SDK_INT >= 30) {
                window.setDecorFitsSystemWindows(false);
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    controller.setSystemBarsAppearance(0, WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
                }
                container.setOnApplyWindowInsetsListener((view, insets) -> {
                    android.graphics.Insets safe = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                    if (hud.getPaddingLeft() != safe.left || hud.getPaddingTop() != safe.top
                            || hud.getPaddingRight() != safe.right || hud.getPaddingBottom() != safe.bottom) {
                        hud.setPadding(safe.left, safe.top, safe.right, safe.bottom);
                    }
                    return WindowInsets.CONSUMED;
                });
            } else {
                window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
                container.setOnApplyWindowInsetsListener((view, insets) -> {
                    int left = insets.getSystemWindowInsetLeft();
                    int top = insets.getSystemWindowInsetTop();
                    int right = insets.getSystemWindowInsetRight();
                    int bottom = insets.getSystemWindowInsetBottom();
                    if (hud.getPaddingLeft() != left || hud.getPaddingTop() != top
                            || hud.getPaddingRight() != right || hud.getPaddingBottom() != bottom) {
                        hud.setPadding(left, top, right, bottom);
                    }
                    return insets.consumeSystemWindowInsets();
                });
            }
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
        }
        dialog.show();
    }

    private static GradientDrawable translucentPanelDrawable(int radiusDp, float density) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(SURFACE_TRANSLUCENT_BLACK);
        bg.setCornerRadius(radiusDp * density);
        bg.setStroke(Math.max(1, Math.round(density)), BORDER_SUBTLE);
        return bg;
    }

    private static void finishAndPrepareSend(Context context, Dialog dialog, PhotoTarget target, ZoomDrawCanvas canvasView) {
        Bitmap rendered = canvasView.renderFinalBitmap();
        if (target.landingPageView != null && target.mediaItem != null) {
            File editFile = saveBitmapToCache(context, rendered);
            if (editFile != null && applyEditedPhotoToZalo(target.landingPageView, target.landingPhotoView,
                    target.mediaItem, editFile.getAbsolutePath(), rendered)) {
                Toast.makeText(context, "Đã hoàn thiện — nhấn Gửi để gửi ngay", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                return;
            }
        }
        Uri savedUri = saveBitmapToGallery(context, rendered);
        rendered.recycle();
        if (savedUri != null) {
            Toast.makeText(context, "Đã lưu ảnh vào Pictures/ZenZalo", Toast.LENGTH_LONG).show();
            dialog.dismiss();
        } else {
            Toast.makeText(context, "Không thể lưu ảnh", Toast.LENGTH_SHORT).show();
        }
    }

    private static File saveBitmapToCache(Context context, Bitmap bitmap) {
        try {
            File dir = new File(context.getCacheDir(), "zen_edits");
            if (!dir.exists() && !dir.mkdirs()) return null;
            File out = new File(dir, "zen_" + System.currentTimeMillis() + ".jpg");
            try (FileOutputStream fos = new FileOutputStream(out)) {
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 95, fos)) return null;
            }
            return out;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean applyEditedPhotoToZalo(Object landingPageView, Object landingPhotoView,
            Object mediaItem, String editedPath, Bitmap rendered) {
        try {
            ClassLoader loader = landingPageView.getClass().getClassLoader();
            Class<?> itemCls = mediaItem.getClass();
            itemCls.getField("d").set(mediaItem, editedPath);
            itemCls.getField("l").set(mediaItem, editedPath);
            itemCls.getField("y").setInt(mediaItem, rendered.getWidth());
            itemCls.getField("z").setInt(mediaItem, rendered.getHeight());
            itemCls.getField("k").setBoolean(mediaItem, true);

            Class<?> decorCls = Class.forName("com.zing.zalo.data.mediapicker.model.MediaItem$RestoreDecorData", false, loader);
            itemCls.getField("A").set(mediaItem, decorCls.getConstructor().newInstance());

            if (landingPhotoView != null) {
                landingPhotoView.getClass().getMethod("h").invoke(landingPhotoView);
                try {
                    Field p1Field = landingPhotoView.getClass().getField("p1");
                    if (!p1Field.getBoolean(landingPhotoView)) {
                        try {
                            landingPhotoView.getClass().getMethod("k").invoke(landingPhotoView);
                            landingPhotoView.getClass().getField("n").set(landingPhotoView, null);
                        } catch (ReflectiveOperationException ignored) { }
                        try {
                            Field fField = landingPhotoView.getClass().getField("f");
                            Object decorView = fField.get(landingPhotoView);
                            if (decorView instanceof View v) {
                                try {
                                    decorView.getClass().getMethod("C").invoke(decorView);
                                    decorView.getClass().getMethod("s").invoke(decorView);
                                    decorView.getClass().getMethod("h").invoke(decorView);
                                } catch (ReflectiveOperationException ignored) { }
                                v.setVisibility(View.GONE);
                            }
                        } catch (ReflectiveOperationException ignored) { }
                        p1Field.setBoolean(landingPhotoView, true);
                    }
                } catch (ReflectiveOperationException ignored) { }

                Class<?> figCls = Class.forName("fig", false, loader);
                Object figDefault = figCls.getField("DEFAULT").get(null);
                Class<?> k2dCls = Class.forName("k2d", false, loader);
                Object info = k2dCls.getConstructor(Bitmap.class, figCls).newInstance(rendered, figDefault);
                landingPhotoView.getClass().getMethod("setPhotoViewImageInfo", k2dCls).invoke(landingPhotoView, info);
                landingPhotoView.getClass().getMethod("A", int.class).invoke(landingPhotoView, 0);
            }

            boolean alreadySelected = itemCls.getField("j").getBoolean(mediaItem);
            if (!alreadySelected) {
                landingPageView.getClass().getMethod("n7").invoke(landingPageView);
            }
            try {
                Method q6 = landingPageView.getClass().getDeclaredMethod(
                    "Q6", landingPageView.getClass(), itemCls, Bitmap.class);
                q6.setAccessible(true);
                q6.invoke(null, landingPageView, mediaItem, rendered);
            } catch (ReflectiveOperationException ignored) { }
            return true;
        } catch (Throwable failure) {
            ZenLog.swallowedOnce(Patch.SAVE_MEDIA, TAG, "applyEditedPhotoToZalo failed", failure);
            return false;
        }
    }

    private static void showConfirmClearDialog(Context context, float density, Runnable onConfirm) {
        Dialog d = new Dialog(context);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setCanceledOnTouchOutside(true);
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(translucentPopupDrawable(18, density));
        int p = Math.round(16 * density);
        card.setPadding(p, p, p, p);

        TextView msg = new TextView(context);
        msg.setText("Xóa toàn bộ nét vẽ hiện tại?");
        msg.setTextColor(TEXT_PRIMARY);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        card.addView(msg);

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.END);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
        rlp.topMargin = Math.round(14 * density);

        TextView ok = actionPill(context, "Xóa hết", 0xFFD9383A, Color.WHITE, false, density);
        ok.setOnClickListener(v -> {
            d.dismiss();
            onConfirm.run();
        });
        row.addView(ok);
        card.addView(row, rlp);

        d.setContentView(card);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = Math.min(context.getResources().getDisplayMetrics().widthPixels - Math.round(48 * density),
                Math.round(320 * density));
            w.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        d.show();
    }

    private static GradientDrawable translucentPopupDrawable(int radiusDp, float density) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(SURFACE_POPUP_BLACK);
        bg.setCornerRadius(radiusDp * density);
        bg.setStroke(Math.max(1, Math.round(density)), 0x38FFFFFF);
        return bg;
    }

    private static FrameLayout colorSwatch(Context context, int color, boolean selected,
            List<View> dots, ZoomDrawCanvas canvasView, Runnable onChanged, float density) {
        FrameLayout hit = new FrameLayout(context);
        hit.setContentDescription("Chọn màu");
        View dot = new View(context);
        int size = Math.round(22 * density);
        FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(size, size, Gravity.CENTER);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(color);
        circle.setStroke(Math.round((selected ? 3f : 1.5f) * density), selected ? ACCENT_BLUE : 0x55FFFFFF);
        dot.setBackground(circle);
        hit.addView(dot, dlp);
        dots.add(dot);
        hit.setOnClickListener(v -> {
            canvasView.setActiveColor(color);
            for (int i = 0; i < dots.size(); i++) {
                GradientDrawable gd = (GradientDrawable) dots.get(i).getBackground();
                boolean active = COLORS[i] == color;
                gd.setStroke(Math.round((active ? 3f : 1.5f) * density), active ? ACCENT_BLUE : 0x55FFFFFF);
            }
            if (onChanged != null) onChanged.run();
        });
        return hit;
    }

    private static LinearLayout toolCard(Context context, Tool tool, String label, boolean selected, float density) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setContentDescription(label);
        styleCardButton(card, selected, density);

        ImageView icon = new ImageView(context);
        icon.setImageDrawable(new ToolVectorIcon(tool, TEXT_PRIMARY, density));
        int iconSize = Math.round(20 * density);
        card.addView(icon, new LinearLayout.LayoutParams(iconSize, iconSize));
        return card;
    }

    /** Vertical drag slider controlling stroke thickness continuously (pull up = thicker, down = thinner). */
    private static final class VerticalStrokeSlider extends View {
        private final ZoomDrawCanvas canvasView;
        private final float density;
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean capturedUndo;

        VerticalStrokeSlider(Context context, ZoomDrawCanvas canvasView, float density) {
            super(context);
            this.canvasView = canvasView;
            this.density = density;
            setContentDescription("Kéo lên xuống để chỉnh độ dày nét");
        }

        @Override public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                capturedUndo = false;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                capturedUndo = false;
            }
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                float pad = 12 * density;
                float usable = Math.max(1f, getHeight() - 2f * pad);
                float ratio = 1f - Math.max(0f, Math.min(1f, (event.getY() - pad) / usable));
                float nextW = MIN_STROKE_WIDTH + ratio * (MAX_STROKE_WIDTH - MIN_STROKE_WIDTH);
                canvasView.setActiveStrokeWidth(nextW, !capturedUndo);
                capturedUndo = true;
                invalidate();
                return true;
            }
            return super.onTouchEvent(event);
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float pad = 12 * density;
            float cx = getWidth() * 0.5f;
            float top = pad;
            float bottom = Math.max(top + 1f, getHeight() - pad);
            float trackW = 4f * density;
            float ratio = Math.max(0f, Math.min(1f,
                (canvasView.currentWidth - MIN_STROKE_WIDTH) / (MAX_STROKE_WIDTH - MIN_STROKE_WIDTH)));
            float thumbY = bottom - ratio * (bottom - top);

            trackPaint.setColor(0x40FFFFFF);
            canvas.drawRoundRect(cx - trackW / 2f, top, cx + trackW / 2f, bottom,
                trackW / 2f, trackW / 2f, trackPaint);

            int activeColor = (canvasView.currentColor & 0x00FFFFFF) == 0x1C1C1E ? ACCENT_BLUE : canvasView.currentColor;
            fillPaint.setColor(activeColor);
            canvas.drawRoundRect(cx - trackW / 2f, thumbY, cx + trackW / 2f, bottom,
                trackW / 2f, trackW / 2f, fillPaint);

            float outerR = (7.5f + ratio * 6.5f) * density;
            thumbPaint.setColor(activeColor);
            canvas.drawCircle(cx, thumbY, outerR, thumbPaint);
            ringPaint.setStyle(Paint.Style.STROKE);
            ringPaint.setStrokeWidth(2f * density);
            ringPaint.setColor(Color.WHITE);
            canvas.drawCircle(cx, thumbY, outerR, ringPaint);
        }
    }

    private static void styleCardButton(View card, boolean selected, float density) {
        if (!selected) {
            card.setBackground(null);
            return;
        }
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(ACCENT_BLUE);
        card.setBackground(bg);
    }

    private static TextView actionPill(Context context, String label, int bgColor, int textColor,
            boolean outlined, float density) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setMinimumHeight(Math.round(40 * density));
        btn.setPadding(Math.round(16 * density), Math.round(8 * density),
            Math.round(16 * density), Math.round(8 * density));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(12 * density);
        if (outlined) bg.setStroke(Math.max(1, Math.round(density)), BORDER_SUBTLE);
        btn.setBackground(bg);
        return btn;
    }

    private static FrameLayout vectorActionPill(Context context, String action, String desc, int bgColor, float density) {
        FrameLayout btn = new FrameLayout(context);
        btn.setContentDescription(desc);
        if (bgColor == ACCENT_BLUE) {
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(ACCENT_BLUE);
            btn.setBackground(bg);
        } else {
            btn.setBackground(null);
        }

        ImageView iv = new ImageView(context);
        iv.setImageDrawable(new ActionVectorIcon(action, bgColor == ACCENT_BLUE ? Color.WHITE : TEXT_PRIMARY));
        int iconSize = Math.round(20 * density);
        btn.addView(iv, new FrameLayout.LayoutParams(iconSize, iconSize, Gravity.CENTER));
        return btn;
    }

    private static Uri saveBitmapToGallery(Context context, Bitmap bitmap) {
        String name = "ZenEdit_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".jpg";
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, name);
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ZenZalo");
                Uri uri = context.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (uri == null) return null;
                try (OutputStream out = context.getContentResolver().openOutputStream(uri)) {
                    if (out == null || !bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)) return null;
                }
                return uri;
            }
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "ZenZalo");
            if (!dir.exists() && !dir.mkdirs()) return null;
            File outFile = new File(dir, name);
            try (FileOutputStream out = new FileOutputStream(outFile)) {
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)) return null;
            }
            return Uri.fromFile(outFile);
        } catch (Throwable ignored) {
            return null;
        }
    }

    // =========================================================================
    // Cohesive 24x24 Lucide-grade Vector Icon Set (Actions & Drawing Tools)
    // =========================================================================

    private static final class ActionVectorIcon extends Drawable {
        private final String action;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        ActionVectorIcon(String action, int color) {
            this.action = action;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            fillPaint.setColor(color);
            fillPaint.setStyle(Paint.Style.FILL);
        }

        @Override public void draw(Canvas canvas) {
            Rect b = getBounds();
            float w = b.width(), h = b.height();
            float s = Math.min(w, h) / 24f;
            float ox = b.left + (w - 24f * s) * 0.5f;
            float oy = b.top + (h - 24f * s) * 0.5f;
            paint.setStrokeWidth(1.9f * s);

            canvas.save();
            canvas.translate(ox, oy);
            canvas.scale(s, s);
            path.reset();

            switch (action) {
                case "done" -> {
                    paint.setStrokeWidth(2.3f);
                    path.moveTo(4.8f, 12.6f);
                    path.lineTo(9.6f, 17.4f);
                    path.lineTo(19.4f, 7.2f);
                    canvas.drawPath(path, paint);
                }
                case "undo" -> {
                    paint.setStrokeWidth(1.95f);
                    path.moveTo(9f, 14f);
                    path.lineTo(4f, 9f);
                    path.lineTo(9f, 4f);
                    canvas.drawPath(path, paint);
                    path.reset();
                    path.moveTo(4.5f, 9f);
                    path.lineTo(14.5f, 9f);
                    path.arcTo(new RectF(9f, 9f, 20f, 20f), -90f, 180f, false);
                    path.lineTo(11f, 20f);
                    canvas.drawPath(path, paint);
                }
                case "redo" -> {
                    paint.setStrokeWidth(1.95f);
                    path.moveTo(15f, 14f);
                    path.lineTo(20f, 9f);
                    path.lineTo(15f, 4f);
                    canvas.drawPath(path, paint);
                    path.reset();
                    path.moveTo(19.5f, 9f);
                    path.lineTo(9.5f, 9f);
                    path.arcTo(new RectF(4f, 9f, 15f, 20f), -90f, -180f, false);
                    path.lineTo(13f, 20f);
                    canvas.drawPath(path, paint);
                }
                case "rotate" -> {
                    paint.setStrokeWidth(1.9f);
                    // Modern rotate-cw 90 deg icon
                    canvas.drawArc(new RectF(4.2f, 4.2f, 19.8f, 19.8f), -55f, 295f, false, paint);
                    path.moveTo(19.2f, 3.8f);
                    path.lineTo(19.6f, 8.8f);
                    path.lineTo(14.6f, 8.8f);
                    canvas.drawPath(path, paint);
                }
                case "clear" -> {
                    paint.setStrokeWidth(1.85f);
                    // Clean Lucide Trash-2 icon
                    canvas.drawLine(3.8f, 6.5f, 20.2f, 6.5f, paint);
                    path.moveTo(8.5f, 6.5f);
                    path.lineTo(8.5f, 4.6f);
                    path.quadTo(8.5f, 3.4f, 9.8f, 3.4f);
                    path.lineTo(14.2f, 3.4f);
                    path.quadTo(15.5f, 3.4f, 15.5f, 4.6f);
                    path.lineTo(15.5f, 6.5f);
                    canvas.drawPath(path, paint);
                    path.reset();
                    path.moveTo(6f, 6.5f);
                    path.lineTo(7f, 19.2f);
                    path.quadTo(7.1f, 20.6f, 8.6f, 20.6f);
                    path.lineTo(15.4f, 20.6f);
                    path.quadTo(16.9f, 20.6f, 17f, 19.2f);
                    path.lineTo(18f, 6.5f);
                    canvas.drawPath(path, paint);
                    canvas.drawLine(10.2f, 10.6f, 10.5f, 16.6f, paint);
                    canvas.drawLine(13.8f, 10.6f, 13.5f, 16.6f, paint);
                }
                case "save" -> {
                    paint.setStrokeWidth(1.85f);
                    // Classic Floppy Disk Save icon (Lucide save)
                    path.moveTo(5.2f, 3.5f);
                    path.lineTo(15.6f, 3.5f);
                    path.lineTo(20.5f, 8.4f);
                    path.lineTo(20.5f, 18.8f);
                    path.quadTo(20.5f, 20.5f, 18.8f, 20.5f);
                    path.lineTo(5.2f, 20.5f);
                    path.quadTo(3.5f, 20.5f, 3.5f, 18.8f);
                    path.lineTo(3.5f, 5.2f);
                    path.quadTo(3.5f, 3.5f, 5.2f, 3.5f);
                    path.close();
                    canvas.drawPath(path, paint);
                    // Top metal shutter
                    path.reset();
                    path.moveTo(7.4f, 3.5f);
                    path.lineTo(7.4f, 8.4f);
                    path.lineTo(14.8f, 8.4f);
                    path.lineTo(14.8f, 3.5f);
                    canvas.drawPath(path, paint);
                    // Bottom label card
                    path.reset();
                    path.moveTo(7.0f, 20.5f);
                    path.lineTo(7.0f, 13.5f);
                    path.lineTo(17.0f, 13.5f);
                    path.lineTo(17.0f, 20.5f);
                    canvas.drawPath(path, paint);
                }
                case "align_left" -> {
                    paint.setStrokeWidth(2.0f);
                    canvas.drawLine(4f, 6.5f, 20f, 6.5f, paint);
                    canvas.drawLine(4f, 12f, 14.5f, 12f, paint);
                    canvas.drawLine(4f, 17.5f, 18f, 17.5f, paint);
                }
                case "align_center" -> {
                    paint.setStrokeWidth(2.0f);
                    canvas.drawLine(4f, 6.5f, 20f, 6.5f, paint);
                    canvas.drawLine(6.8f, 12f, 17.2f, 12f, paint);
                    canvas.drawLine(5f, 17.5f, 19f, 17.5f, paint);
                }
                case "align_right" -> {
                    paint.setStrokeWidth(2.0f);
                    canvas.drawLine(4f, 6.5f, 20f, 6.5f, paint);
                    canvas.drawLine(9.5f, 12f, 20f, 12f, paint);
                    canvas.drawLine(6f, 17.5f, 20f, 17.5f, paint);
                }
                default -> { }
            }
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); fillPaint.setAlpha(alpha); }
        @Override public void setColorFilter(android.graphics.ColorFilter cf) { paint.setColorFilter(cf); fillPaint.setColorFilter(cf); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    private static final class ToolVectorIcon extends Drawable {
        private final Tool tool;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        ToolVectorIcon(Tool tool, int color, float density) {
            this.tool = tool;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            fillPaint.setColor(color);
            fillPaint.setStyle(Paint.Style.FILL);
        }

        @Override public void draw(Canvas canvas) {
            Rect b = getBounds();
            float w = b.width(), h = b.height();
            float s = Math.min(w, h) / 24f;
            float ox = b.left + (w - 24f * s) * 0.5f;
            float oy = b.top + (h - 24f * s) * 0.5f;

            canvas.save();
            canvas.translate(ox, oy);
            canvas.scale(s, s);
            paint.setStrokeWidth(1.85f);
            path.reset();

            switch (tool) {
                case PEN -> {
                    // Sleek angled pencil (Lucide pencil)
                    path.moveTo(16.8f, 3.6f);
                    path.lineTo(20.4f, 7.2f);
                    path.lineTo(8.6f, 19.0f);
                    path.lineTo(4.0f, 20.0f);
                    path.lineTo(5.0f, 15.4f);
                    path.close();
                    canvas.drawPath(path, paint);
                    canvas.drawLine(14.3f, 6.1f, 17.9f, 9.7f, paint);
                }
                case HIGHLIGHTER -> {
                    // Chisel-tip highlighter marker + translucent swipe bar
                    path.moveTo(14.8f, 3.6f);
                    path.lineTo(20.2f, 9.0f);
                    path.lineTo(11.4f, 17.8f);
                    path.lineTo(6.0f, 12.4f);
                    path.close();
                    canvas.drawPath(path, paint);
                    path.reset();
                    path.moveTo(6.0f, 12.4f);
                    path.lineTo(4.2f, 16.8f);
                    path.lineTo(7.4f, 18.8f);
                    path.lineTo(11.4f, 17.8f);
                    canvas.drawPath(path, paint);
                    paint.setStrokeWidth(2.4f);
                    canvas.drawLine(4.0f, 21.0f, 19.5f, 21.0f, paint);
                }
                case MOSAIC -> {
                    // Clean 3x3 pixel mosaic grid inside rounded square
                    canvas.drawRoundRect(new RectF(3.5f, 3.5f, 20.5f, 20.5f), 2.8f, 2.8f, paint);
                    float cell = 17f / 3f;
                    for (int r = 0; r < 3; r++) {
                        for (int c = 0; c < 3; c++) {
                            if ((r + c) % 2 == 0) {
                                float x = 3.5f + c * cell + 0.9f;
                                float y = 3.5f + r * cell + 0.9f;
                                canvas.drawRoundRect(new RectF(x, y, x + cell - 1.8f, y + cell - 1.8f),
                                    0.8f, 0.8f, fillPaint);
                            }
                        }
                    }
                }
                case NUMBER -> {
                    // Circle pin badge with crisp "1"
                    canvas.drawCircle(12f, 12f, 8.6f, paint);
                    path.moveTo(10.1f, 9.6f);
                    path.lineTo(12.2f, 7.6f);
                    path.lineTo(12.2f, 16.4f);
                    canvas.drawPath(path, paint);
                    canvas.drawLine(10.0f, 16.4f, 14.4f, 16.4f, paint);
                }
                case DIM -> {
                    // Architectural CAD dimension symbol: |<--->|
                    canvas.drawLine(3.6f, 5.2f, 3.6f, 18.8f, paint);
                    canvas.drawLine(20.4f, 5.2f, 20.4f, 18.8f, paint);
                    canvas.drawLine(5.4f, 12f, 18.6f, 12f, paint);
                    path.moveTo(7.8f, 9.2f);
                    path.lineTo(4.6f, 12f);
                    path.lineTo(7.8f, 14.8f);
                    canvas.drawPath(path, paint);
                    path.reset();
                    path.moveTo(16.2f, 9.2f);
                    path.lineTo(19.4f, 12f);
                    path.lineTo(16.2f, 14.8f);
                    canvas.drawPath(path, paint);
                }
                case CALLOUT -> {
                    // Leader arrow with elbow & note lines
                    path.moveTo(4.0f, 19.6f);
                    path.lineTo(10.6f, 9.2f);
                    path.lineTo(20.2f, 9.2f);
                    canvas.drawPath(path, paint);
                    path.reset();
                    path.moveTo(4.0f, 15.2f);
                    path.lineTo(4.0f, 19.6f);
                    path.lineTo(8.3f, 18.2f);
                    canvas.drawPath(path, paint);
                    canvas.drawLine(12.2f, 5.6f, 19.6f, 5.6f, paint);
                    canvas.drawLine(12.2f, 12.8f, 17.8f, 12.8f, paint);
                }
                case ARROW -> {
                    // Precision diagonal arrow (Lucide arrow-up-right)
                    canvas.drawLine(5.2f, 18.8f, 18.8f, 5.2f, paint);
                    path.moveTo(10.5f, 5.2f);
                    path.lineTo(18.8f, 5.2f);
                    path.lineTo(18.8f, 13.5f);
                    canvas.drawPath(path, paint);
                }
                case LINE -> {
                    // Diagonal segment with clean circular endpoints
                    canvas.drawLine(6.4f, 17.6f, 17.6f, 6.4f, paint);
                    canvas.drawCircle(5.0f, 19.0f, 2.0f, paint);
                    canvas.drawCircle(19.0f, 5.0f, 2.0f, paint);
                }
                case CLOUD -> {
                    // Scalloped architectural revision cloud
                    path.moveTo(7.2f, 17.5f);
                    path.cubicTo(3.4f, 17.5f, 3.0f, 12.0f, 6.5f, 10.6f);
                    path.cubicTo(6.2f, 6.4f, 11.4f, 4.6f, 14.4f, 7.6f);
                    path.cubicTo(17.8f, 6.2f, 21.0f, 9.5f, 19.4f, 12.8f);
                    path.cubicTo(21.4f, 14.8f, 19.6f, 17.8f, 16.6f, 17.5f);
                    path.close();
                    canvas.drawPath(path, paint);
                }
                case RECT -> canvas.drawRoundRect(new RectF(4.0f, 5.2f, 20.0f, 18.8f), 2.8f, 2.8f, paint);
                case OVAL -> canvas.drawOval(new RectF(3.6f, 5.4f, 20.4f, 18.6f), paint);
                case TEXT -> {
                    // Classic serif typography T (Lucide type)
                    path.moveTo(4.8f, 7.4f);
                    path.lineTo(4.8f, 4.8f);
                    path.lineTo(19.2f, 4.8f);
                    path.lineTo(19.2f, 7.4f);
                    canvas.drawPath(path, paint);
                    canvas.drawLine(12.0f, 4.8f, 12.0f, 19.4f, paint);
                    canvas.drawLine(8.8f, 19.4f, 15.2f, 19.4f, paint);
                }
            }
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); fillPaint.setAlpha(alpha); }
        @Override public void setColorFilter(android.graphics.ColorFilter cf) { paint.setColorFilter(cf); fillPaint.setColorFilter(cf); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }

    // =========================================================================
    // Interactive Zoom/Draw/Select/Move/Resize Canvas
    // =========================================================================

    private static final class ZoomDrawCanvas extends View {
        private static final float MIN_SCALE = 1f;
        private static final float MAX_SCALE = 8f;
        private static final int MAX_UNDO_HISTORY = 40;

        private static final int HANDLE_NONE = 0;
        private static final int HANDLE_START = 1;
        private static final int HANDLE_END = 2;
        private static final int HANDLE_TL = 3;
        private static final int HANDLE_TR = 4;
        private static final int HANDLE_BL = 5;
        private static final int HANDLE_BR = 6;
        private static final int HANDLE_TEXT_SCALE = 7;
        private static final int HANDLE_DELETE = 8;

        private enum DragMode { NONE, DRAW, MOVE_SELECTED, RESIZE_HANDLE }

        private Bitmap source;
        private final Matrix imageMatrix = new Matrix();
        private final Matrix inverseMatrix = new Matrix();
        private final float[] matrixValues = new float[9];
        private final ScaleGestureDetector scaleDetector;
        private final float density;
        private final int touchSlop;

        Tool currentTool = Tool.PEN;
        int currentColor = COLORS[0];
        float currentWidth = DEFAULT_STROKE_WIDTH;
        Runnable onStateChanged;

        private final List<Annotation> annotations = new ArrayList<>();
        private final List<List<Annotation>> undoHistory = new ArrayList<>();
        private final List<List<Annotation>> redoHistory = new ArrayList<>();
        private Annotation active;
        private Annotation selected;

        private final Rect bitmapBounds = new Rect();
        private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
        private final RectF mappedBounds = new RectF();
        private final Paint selBoxPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint handleFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint handleStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint deleteFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint deleteCrossPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float baseScale = 1f;

        private boolean multiTouchPan;
        private DragMode dragMode = DragMode.NONE;
        private int activeHandle = HANDLE_NONE;
        private boolean movedDuringGesture;
        private boolean undoPushedForGesture;
        private Annotation downHitAnnotation;
        private boolean downHitTextArea;
        private float downScreenX, downScreenY;
        private float lastPanX, lastPanY;
        private float lastImgX, lastImgY;

        ZoomDrawCanvas(Context context, Bitmap source) {
            super(context);
            this.source = source;
            this.density = context.getResources().getDisplayMetrics().density;
            this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();

            selBoxPaint.setStyle(Paint.Style.STROKE);
            selBoxPaint.setColor(0xE638A1FF);
            handleFillPaint.setStyle(Paint.Style.FILL);
            handleFillPaint.setColor(Color.WHITE);
            handleStrokePaint.setStyle(Paint.Style.STROKE);
            handleStrokePaint.setColor(ACCENT_BLUE);
            deleteFillPaint.setStyle(Paint.Style.FILL);
            deleteFillPaint.setColor(0xFFE53935);
            deleteCrossPaint.setStyle(Paint.Style.STROKE);
            deleteCrossPaint.setColor(Color.WHITE);
            deleteCrossPaint.setStrokeCap(Paint.Cap.ROUND);

            this.scaleDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override public boolean onScale(ScaleGestureDetector detector) {
                    float factor = detector.getScaleFactor();
                    float currentScale = currentScale();
                    float target = Math.max(baseScale * MIN_SCALE, Math.min(baseScale * MAX_SCALE, currentScale * factor));
                    float applied = target / Math.max(0.0001f, currentScale);
                    imageMatrix.postScale(applied, applied, detector.getFocusX(), detector.getFocusY());
                    constrainMatrix();
                    invalidate();
                    notifyStateChanged();
                    return true;
                }
            });
        }

        private List<Annotation> snapshotList() {
            List<Annotation> snap = new ArrayList<>(annotations.size());
            for (Annotation a : annotations) snap.add(a.copy());
            return snap;
        }

        private void pushUndoSnapshot() {
            undoHistory.add(snapshotList());
            if (undoHistory.size() > MAX_UNDO_HISTORY) undoHistory.remove(0);
            redoHistory.clear();
            notifyStateChanged();
        }

        void clearSelection() {
            if (selected != null) {
                selected = null;
                invalidate();
            }
        }

        void setActiveColor(int color) {
            currentColor = color;
            if (selected != null) {
                pushUndoSnapshot();
                selected.setColor(color);
                invalidate();
            }
        }

        void setActiveStrokeWidth(float width, boolean recordUndo) {
            currentWidth = width;
            if (selected != null) {
                if (recordUndo) pushUndoSnapshot();
                float imgStroke = width / Math.max(0.2f, currentScale());
                selected.setStrokeWidth(imgStroke);
                invalidate();
            }
        }

        @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if (w <= 0 || h <= 0 || source == null || source.isRecycled()) return;
            if (oldw <= 0 || oldh <= 0) {
                resetZoom();
                return;
            }
            PointF center = toImagePoint(oldw / 2f, oldh / 2f);
            fitImage(center.x, center.y, relativeZoom());
        }

        void resetZoom() {
            if (source == null || source.isRecycled()) return;
            fitImage(source.getWidth() / 2f, source.getHeight() / 2f, 1f);
        }

        private void fitImage(float centerX, float centerY, float zoom) {
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            bitmapBounds.set(0, 0, source.getWidth(), source.getHeight());
            baseScale = Math.min(w / (float) bitmapBounds.width(), h / (float) bitmapBounds.height());
            float scale = baseScale * zoom;
            imageMatrix.setScale(scale, scale);
            imageMatrix.postTranslate(w / 2f - centerX * scale, h / 2f - centerY * scale);
            constrainMatrix();
            invalidate();
            notifyStateChanged();
        }

        float relativeZoom() {
            if (baseScale <= 0.0001f) return 1f;
            return Math.max(1f, currentScale() / baseScale);
        }

        boolean canUndo() { return !undoHistory.isEmpty(); }
        boolean canRedo() { return !redoHistory.isEmpty(); }
        boolean hasAnnotations() { return !annotations.isEmpty(); }

        void undo() {
            if (undoHistory.isEmpty()) return;
            redoHistory.add(snapshotList());
            annotations.clear();
            annotations.addAll(undoHistory.remove(undoHistory.size() - 1));
            selected = null;
            invalidate();
            notifyStateChanged();
        }

        void redo() {
            if (redoHistory.isEmpty()) return;
            undoHistory.add(snapshotList());
            annotations.clear();
            annotations.addAll(redoHistory.remove(redoHistory.size() - 1));
            selected = null;
            invalidate();
            notifyStateChanged();
        }

        void clearAll() {
            if (annotations.isEmpty()) return;
            pushUndoSnapshot();
            annotations.clear();
            selected = null;
            invalidate();
            notifyStateChanged();
        }

        void rotate90() {
            if (source == null || source.isRecycled()) return;
            selected = null;
            Bitmap baked = renderFinalBitmap();
            Matrix rot = new Matrix();
            rot.postRotate(90f);
            Bitmap rotated = Bitmap.createBitmap(baked, 0, 0, baked.getWidth(), baked.getHeight(), rot, true);
            baked.recycle();
            if (source != rotated && !source.isRecycled()) source.recycle();
            source = rotated;
            annotations.clear();
            undoHistory.clear();
            redoHistory.clear();
            resetZoom();
        }

        void recycleSource() {
            if (source != null && !source.isRecycled()) source.recycle();
        }

        private void notifyStateChanged() {
            if (onStateChanged != null) onStateChanged.run();
        }

        Bitmap renderFinalBitmap() {
            Bitmap out = source.copy(Bitmap.Config.ARGB_8888, true);
            Canvas c = new Canvas(out);
            for (Annotation a : annotations) a.draw(c, source);
            return out;
        }

        private int nextPinNumber() {
            int count = 0;
            for (Annotation a : annotations) {
                if (a.tool == Tool.NUMBER) count++;
            }
            return count + 1;
        }

        private float currentScale() {
            imageMatrix.getValues(matrixValues);
            return Math.max(0.0001f, matrixValues[Matrix.MSCALE_X]);
        }

        private float pxToImg(float screenPx) {
            return screenPx / currentScale();
        }

        private void constrainMatrix() {
            RectF bounds = mappedBounds;
            bounds.set(bitmapBounds);
            imageMatrix.mapRect(bounds);
            float dx = 0f, dy = 0f;
            if (bounds.width() <= getWidth()) dx = (getWidth() - bounds.width()) / 2f - bounds.left;
            else if (bounds.left > 0) dx = -bounds.left;
            else if (bounds.right < getWidth()) dx = getWidth() - bounds.right;
            if (bounds.height() <= getHeight()) dy = (getHeight() - bounds.height()) / 2f - bounds.top;
            else if (bounds.top > 0) dy = -bounds.top;
            else if (bounds.bottom < getHeight()) dy = getHeight() - bounds.bottom;
            imageMatrix.postTranslate(dx, dy);
        }

        private PointF toImagePoint(float vx, float vy) {
            imageMatrix.invert(inverseMatrix);
            float[] pts = { vx, vy };
            inverseMatrix.mapPoints(pts);
            return new PointF(pts[0], pts[1]);
        }

        private Annotation findAnnotationAt(float imgX, float imgY) {
            float slop = pxToImg(22f * density);
            for (int i = annotations.size() - 1; i >= 0; i--) {
                Annotation a = annotations.get(i);
                if (a.hitTestBody(imgX, imgY, slop)) return a;
            }
            return null;
        }

        private int hitTestSelectedHandle(Annotation a, float imgX, float imgY) {
            if (a == null) return HANDLE_NONE;
            float hitR = pxToImg(24f * density);

            // Check top-right delete badge first
            PointF del = deleteBadgeCenter(a);
            if (Math.hypot(imgX - del.x, imgY - del.y) <= hitR) return HANDLE_DELETE;

            switch (a.tool) {
                case LINE, ARROW, DIM, CALLOUT -> {
                    if (Math.hypot(imgX - a.startX, imgY - a.startY) <= hitR) return HANDLE_START;
                    if (Math.hypot(imgX - a.endX, imgY - a.endY) <= hitR) return HANDLE_END;
                }
                case RECT, OVAL, CLOUD -> {
                    float l = Math.min(a.startX, a.endX), r = Math.max(a.startX, a.endX);
                    float t = Math.min(a.startY, a.endY), b = Math.max(a.startY, a.endY);
                    if (Math.hypot(imgX - l, imgY - t) <= hitR) return HANDLE_TL;
                    if (Math.hypot(imgX - r, imgY - t) <= hitR) return HANDLE_TR;
                    if (Math.hypot(imgX - l, imgY - b) <= hitR) return HANDLE_BL;
                    if (Math.hypot(imgX - r, imgY - b) <= hitR) return HANDLE_BR;
                }
                case TEXT -> {
                    RectF box = a.bounds();
                    if (Math.hypot(imgX - box.right, imgY - box.bottom) <= hitR) return HANDLE_TEXT_SCALE;
                }
                default -> { }
            }
            return HANDLE_NONE;
        }

        private PointF deleteBadgeCenter(Annotation a) {
            RectF b = a.bounds();
            float offset = pxToImg(16f * density);
            return new PointF(b.right + offset, b.top - offset);
        }

        @Override public boolean onTouchEvent(MotionEvent event) {
            scaleDetector.onTouchEvent(event);
            int action = event.getActionMasked();
            int pointers = event.getPointerCount();

            if (pointers >= 2) {
                active = null;
                dragMode = DragMode.NONE;
                activeHandle = HANDLE_NONE;
                float fx = (event.getX(0) + event.getX(1)) * 0.5f;
                float fy = (event.getY(0) + event.getY(1)) * 0.5f;
                if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN
                        || action == MotionEvent.ACTION_POINTER_UP || !multiTouchPan) {
                    multiTouchPan = true;
                    lastPanX = fx;
                    lastPanY = fy;
                } else if (action == MotionEvent.ACTION_MOVE) {
                    float moveDx = fx - lastPanX;
                    float moveDy = fy - lastPanY;
                    if (Math.abs(moveDx) > 0.1f || Math.abs(moveDy) > 0.1f) {
                        imageMatrix.postTranslate(moveDx, moveDy);
                        constrainMatrix();
                        invalidate();
                    }
                    lastPanX = fx;
                    lastPanY = fy;
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    multiTouchPan = false;
                }
                return true;
            }

            if (multiTouchPan) {
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) multiTouchPan = false;
                return true;
            }

            PointF pt = toImagePoint(event.getX(), event.getY());
            float imgStroke = currentWidth / Math.max(0.2f, currentScale());
            float hitSlopImg = pxToImg(22f * density);

            switch (action) {
                case MotionEvent.ACTION_DOWN -> {
                    downScreenX = event.getX();
                    downScreenY = event.getY();
                    lastImgX = pt.x;
                    lastImgY = pt.y;
                    lastPanX = event.getX();
                    lastPanY = event.getY();
                    movedDuringGesture = false;
                    undoPushedForGesture = false;
                    downHitAnnotation = null;
                    downHitTextArea = false;

                    // 1. Interact with already-selected annotation first
                    if (selected != null) {
                        int handle = hitTestSelectedHandle(selected, pt.x, pt.y);
                        if (handle == HANDLE_DELETE) {
                            pushUndoSnapshot();
                            annotations.remove(selected);
                            selected = null;
                            dragMode = DragMode.NONE;
                            invalidate();
                            return true;
                        }
                        if (handle != HANDLE_NONE) {
                            activeHandle = handle;
                            dragMode = DragMode.RESIZE_HANDLE;
                            invalidate();
                            return true;
                        }
                        if (selected.hitTestBody(pt.x, pt.y, hitSlopImg)) {
                            downHitAnnotation = selected;
                            downHitTextArea = selected.hitTestTextLabel(pt.x, pt.y, hitSlopImg);
                            dragMode = DragMode.MOVE_SELECTED;
                            return true;
                        }
                        selected = null;
                        invalidate();
                    }

                    // 2. TEXT tool: tap existing text to select/move/edit, tap blank for Zalo-style text editor
                    if (currentTool == Tool.TEXT) {
                        Annotation hit = findAnnotationAt(pt.x, pt.y);
                        if (hit != null && hit.tool == Tool.TEXT) {
                            selected = hit;
                            downHitAnnotation = hit;
                            downHitTextArea = true;
                            dragMode = DragMode.MOVE_SELECTED;
                            invalidate();
                            return true;
                        }
                        dragMode = DragMode.NONE;
                        openZaloTextOverlay(null, pt.x, pt.y, imgStroke);
                        return true;
                    }

                    // 4. NUMBER pin tool: tap existing annotation to select/drag, blank to drop next pin
                    if (currentTool == Tool.NUMBER) {
                        Annotation hit = findAnnotationAt(pt.x, pt.y);
                        if (hit != null) {
                            selected = hit;
                            downHitAnnotation = hit;
                            downHitTextArea = hit.hitTestTextLabel(pt.x, pt.y, hitSlopImg);
                            dragMode = DragMode.MOVE_SELECTED;
                            invalidate();
                            return true;
                        }
                        pushUndoSnapshot();
                        annotations.add(Annotation.number(currentColor, imgStroke, pt.x, pt.y, nextPinNumber()));
                        dragMode = DragMode.NONE;
                        invalidate();
                        return true;
                    }

                    // 5. All drag-to-draw tools: drag draws immediately; short tap selects/edits existing item
                    downHitAnnotation = findAnnotationAt(pt.x, pt.y);
                    downHitTextArea = downHitAnnotation != null
                        && downHitAnnotation.hitTestTextLabel(pt.x, pt.y, hitSlopImg);
                    active = Annotation.start(currentTool, currentColor, imgStroke, pt.x, pt.y);
                    dragMode = DragMode.DRAW;
                    invalidate();
                    return true;
                }
                case MotionEvent.ACTION_MOVE -> {
                    float screenDist = (float) Math.hypot(event.getX() - downScreenX, event.getY() - downScreenY);
                    if (screenDist > touchSlop) movedDuringGesture = true;

                    switch (dragMode) {
                        case MOVE_SELECTED -> {
                            if (selected != null && movedDuringGesture) {
                                if (!undoPushedForGesture) {
                                    pushUndoSnapshot();
                                    undoPushedForGesture = true;
                                }
                                selected.translate(pt.x - lastImgX, pt.y - lastImgY);
                                invalidate();
                            }
                            lastImgX = pt.x;
                            lastImgY = pt.y;
                        }
                        case RESIZE_HANDLE -> {
                            if (selected != null) {
                                if (!undoPushedForGesture) {
                                    pushUndoSnapshot();
                                    undoPushedForGesture = true;
                                }
                                resizeSelectedByHandle(selected, activeHandle, pt.x, pt.y, lastImgX, lastImgY);
                                invalidate();
                            }
                            lastImgX = pt.x;
                            lastImgY = pt.y;
                        }
                        case DRAW -> {
                            if (active != null) {
                                active.move(pt.x, pt.y, lastImgX, lastImgY);
                                lastImgX = pt.x;
                                lastImgY = pt.y;
                                invalidate();
                            }
                        }
                        default -> { }
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP -> {
                    DragMode finishedMode = dragMode;
                    int finishedHandle = activeHandle;
                    dragMode = DragMode.NONE;
                    activeHandle = HANDLE_NONE;

                    if (finishedMode == DragMode.RESIZE_HANDLE) {
                        // DIM resized -> automatically re-open input popup to update dimension!
                        if (selected != null && selected.tool == Tool.DIM && movedDuringGesture) {
                            promptEditExistingDimension(selected);
                        }
                        invalidate();
                        return true;
                    }

                    if (finishedMode == DragMode.MOVE_SELECTED) {
                        if (!movedDuringGesture && selected != null) {
                            // Short tap on Text, Callout text, or Dim pill opens its editor!
                            if (selected.tool == Tool.TEXT) {
                                openZaloTextOverlay(selected, selected.startX, selected.startY, selected.paint.getStrokeWidth());
                            } else if (selected.tool == Tool.CALLOUT && downHitTextArea) {
                                promptEditExistingCallout(selected);
                            } else if (selected.tool == Tool.DIM && downHitTextArea) {
                                promptEditExistingDimension(selected);
                            }
                        }
                        invalidate();
                        return true;
                    }

                    if (finishedMode == DragMode.DRAW && active != null) {
                        Annotation finished = active;
                        active = null;
                        if (!movedDuringGesture && downHitAnnotation != null) {
                            // Short tap on an existing annotation -> select it (and edit text/callout directly!)
                            selected = downHitAnnotation;
                            if (selected.tool == Tool.TEXT) {
                                openZaloTextOverlay(selected, selected.startX, selected.startY, selected.paint.getStrokeWidth());
                            } else if (selected.tool == Tool.CALLOUT && downHitTextArea) {
                                promptEditExistingCallout(selected);
                            } else if (selected.tool == Tool.DIM && downHitTextArea) {
                                promptEditExistingDimension(selected);
                            }
                            invalidate();
                            return true;
                        }
                        double dist = Math.hypot(finished.endX - finished.startX, finished.endY - finished.startY);
                        if (finished.tool == Tool.DIM && dist > 8) {
                            promptNewDimension(finished);
                        } else if (finished.tool == Tool.CALLOUT && dist > 8) {
                            promptNewCallout(finished);
                        } else if (movedDuringGesture || finished.tool == Tool.PEN
                                || finished.tool == Tool.HIGHLIGHTER || finished.tool == Tool.MOSAIC) {
                            pushUndoSnapshot();
                            annotations.add(finished);
                        }
                        invalidate();
                    }
                    return true;
                }
                case MotionEvent.ACTION_CANCEL -> {
                    active = null;
                    dragMode = DragMode.NONE;
                    activeHandle = HANDLE_NONE;
                    invalidate();
                    return true;
                }
                default -> {
                    return true;
                }
            }
        }

        private void resizeSelectedByHandle(Annotation a, int handle, float x, float y, float prevX, float prevY) {
            switch (handle) {
                case HANDLE_START -> {
                    a.startX = x;
                    a.startY = y;
                }
                case HANDLE_END -> {
                    a.endX = x;
                    a.endY = y;
                }
                case HANDLE_TL -> {
                    float right = Math.max(a.startX, a.endX);
                    float bottom = Math.max(a.startY, a.endY);
                    a.startX = Math.min(x, right - 12f);
                    a.startY = Math.min(y, bottom - 12f);
                    a.endX = right;
                    a.endY = bottom;
                }
                case HANDLE_TR -> {
                    float left = Math.min(a.startX, a.endX);
                    float bottom = Math.max(a.startY, a.endY);
                    a.startX = left;
                    a.startY = Math.min(y, bottom - 12f);
                    a.endX = Math.max(x, left + 12f);
                    a.endY = bottom;
                }
                case HANDLE_BL -> {
                    float right = Math.max(a.startX, a.endX);
                    float top = Math.min(a.startY, a.endY);
                    a.startX = Math.min(x, right - 12f);
                    a.startY = top;
                    a.endX = right;
                    a.endY = Math.max(y, top + 12f);
                }
                case HANDLE_BR -> {
                    float left = Math.min(a.startX, a.endX);
                    float top = Math.min(a.startY, a.endY);
                    a.startX = left;
                    a.startY = top;
                    a.endX = Math.max(x, left + 12f);
                    a.endY = Math.max(y, top + 12f);
                }
                case HANDLE_TEXT_SCALE -> {
                    float delta = ((x - prevX) + (y - prevY)) * 0.35f;
                    float cur = Math.max(20f, a.paint.getTextSize());
                    a.paint.setTextSize(Math.max(20f, Math.min(260f, cur + delta)));
                }
                default -> { }
            }
        }

        // ---------------------------------------------------------------------
        // Input Popups (Unified "Nhập nội dung...", Enter = OK, tap outside = Cancel)
        // ---------------------------------------------------------------------

        private void promptNewDimension(Annotation dim) {
            showAnnotationInputDialog(null, txt -> {
                pushUndoSnapshot();
                dim.text = txt;
                annotations.add(dim);
                selected = dim;
                invalidate();
            });
        }

        private void promptEditExistingDimension(Annotation dim) {
            showAnnotationInputDialog(dim.text, txt -> {
                pushUndoSnapshot();
                dim.text = txt;
                invalidate();
            });
        }

        private void promptNewCallout(Annotation callout) {
            showAnnotationInputDialog(null, txt -> {
                pushUndoSnapshot();
                callout.text = txt;
                annotations.add(callout);
                selected = callout;
                invalidate();
            });
        }

        private void promptEditExistingCallout(Annotation callout) {
            showAnnotationInputDialog(callout.text, txt -> {
                pushUndoSnapshot();
                callout.text = txt;
                invalidate();
            });
        }

        private void showAnnotationInputDialog(String initialText, java.util.function.Consumer<String> onConfirm) {
            Context context = getContext();
            Dialog popup = new Dialog(context);
            popup.requestWindowFeature(Window.FEATURE_NO_TITLE);
            popup.setCancelable(true);
            popup.setCanceledOnTouchOutside(true);

            // Outer container & inner EditText share mathematically concentric corners (20dp outer - 8dp pad = 12dp inner)
            LinearLayout card = new LinearLayout(context);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(translucentPopupDrawable(20, density));
            card.setElevation(12 * density);
            int pad = Math.round(8 * density);
            card.setPadding(pad, pad, pad, pad);

            EditText input = new EditText(context);
            input.setHint("Nhập nội dung...");
            input.setHintTextColor(0x66B0B9CA);
            input.setTextColor(TEXT_PRIMARY);
            input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            input.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            input.setSingleLine(true);
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            input.setImeOptions(EditorInfo.IME_ACTION_DONE);
            input.setMinHeight(Math.round(46 * density));
            int inputPadH = Math.round(14 * density);
            int inputPadV = Math.round(10 * density);
            input.setPadding(inputPadH, inputPadV, inputPadH, inputPadV);
            GradientDrawable inputBg = new GradientDrawable();
            inputBg.setColor(0xFF1E2330);
            inputBg.setCornerRadius(12 * density);
            inputBg.setStroke(Math.max(1, Math.round(density)), 0x28FFFFFF);
            input.setBackground(inputBg);
            if (initialText != null && !initialText.isEmpty()) {
                input.setText(initialText);
                input.setSelection(initialText.length());
            }
            card.addView(input, new LinearLayout.LayoutParams(-1, -2));

            final boolean[] submitted = { false };
            Runnable submit = () -> {
                if (submitted[0]) return;
                submitted[0] = true;
                hideKeyboard(input);
                popup.dismiss();
                onConfirm.accept(input.getText().toString().trim());
            };

            input.setOnEditorActionListener((tv, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_DONE
                        || actionId == EditorInfo.IME_ACTION_GO
                        || actionId == EditorInfo.IME_ACTION_SEND
                        || actionId == EditorInfo.IME_NULL
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                    submit.run();
                    return true;
                }
                return false;
            });
            input.setOnKeyListener((v, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_UP) {
                    submit.run();
                    return true;
                }
                return false;
            });

            // Only confirm pill (no Cancel button; tapping outside dismisses cleanly)
            LinearLayout actions = new LinearLayout(context);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(-1, -2);
            alp.topMargin = Math.round(8 * density);

            TextView okBtn = actionPill(context, "Xong", ACCENT_BLUE, Color.WHITE, false, density);
            okBtn.setOnClickListener(v -> submit.run());
            actions.addView(okBtn);
            card.addView(actions, alp);

            popup.setContentView(card);
            Window window = popup.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
                int width = Math.min(context.getResources().getDisplayMetrics().widthPixels - Math.round(36 * density),
                    Math.round(370 * density));
                window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
            popup.setOnShowListener(d -> {
                input.requestFocus();
                input.post(() -> {
                    input.requestFocus();
                    InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
                });
            });
            popup.show();
        }

        // ---------------------------------------------------------------------
        // 100% Zalo-style Full-Screen Text Input Overlay (Style, Align, Size, Colors)
        // ---------------------------------------------------------------------

        private void openZaloTextOverlay(Annotation existing, float imgX, float imgY, float stroke) {
            Context context = getContext();
            Dialog overlay = new Dialog(context, android.R.style.Theme_Translucent_NoTitleBar);
            overlay.requestWindowFeature(Window.FEATURE_NO_TITLE);

            final int[] chosenColor = { existing != null ? existing.paint.getColor()
                : (currentColor == 0xFF1C1C1E ? Color.WHITE : currentColor) };
            final int[] chosenStyle = { existing != null ? existing.textStyle : TEXT_STYLE_PLAIN };
            final int[] chosenAlign = { existing != null ? existing.textAlign : ALIGN_CENTER };
            final float[] chosenSp = { existing != null
                ? Math.max(18f, Math.min(54f, existing.paint.getTextSize() * currentScale() / context.getResources().getDisplayMetrics().scaledDensity))
                : 26f };

            FrameLayout root = new FrameLayout(context);
            root.setBackgroundColor(0xBF000000);

            LinearLayout shell = new LinearLayout(context);
            shell.setOrientation(LinearLayout.VERTICAL);
            root.addView(shell, new FrameLayout.LayoutParams(-1, -1));

            // Top bar: [Style A] [Align] ....... [Xong]
            LinearLayout topBar = new LinearLayout(context);
            topBar.setOrientation(LinearLayout.HORIZONTAL);
            topBar.setGravity(Gravity.CENTER_VERTICAL);
            topBar.setPadding(Math.round(14 * density), Math.round(12 * density),
                Math.round(14 * density), Math.round(8 * density));

            TextView styleBtn = new TextView(context);
            styleBtn.setText("A");
            styleBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            styleBtn.setTypeface(Typeface.DEFAULT_BOLD);
            styleBtn.setGravity(Gravity.CENTER);
            int topBtnSize = Math.round(40 * density);
            topBar.addView(styleBtn, new LinearLayout.LayoutParams(topBtnSize, topBtnSize));

            FrameLayout alignBtn = new FrameLayout(context);
            ImageView alignIcon = new ImageView(context);
            alignBtn.addView(alignIcon, new FrameLayout.LayoutParams(Math.round(20 * density),
                Math.round(20 * density), Gravity.CENTER));
            GradientDrawable alignBg = new GradientDrawable();
            alignBg.setColor(0x33FFFFFF);
            alignBg.setCornerRadius(12 * density);
            alignBtn.setBackground(alignBg);
            LinearLayout.LayoutParams alignLp = new LinearLayout.LayoutParams(topBtnSize, topBtnSize);
            alignLp.leftMargin = Math.round(10 * density);
            topBar.addView(alignBtn, alignLp);

            View spacer = new View(context);
            topBar.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

            TextView doneBtn = new TextView(context);
            doneBtn.setText("Xong");
            doneBtn.setTextColor(Color.WHITE);
            doneBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            doneBtn.setTypeface(Typeface.DEFAULT_BOLD);
            doneBtn.setGravity(Gravity.CENTER);
            doneBtn.setPadding(Math.round(18 * density), Math.round(8 * density),
                Math.round(18 * density), Math.round(8 * density));
            GradientDrawable doneBg = new GradientDrawable();
            doneBg.setColor(ACCENT_BLUE);
            doneBg.setCornerRadius(20 * density);
            doneBtn.setBackground(doneBg);
            topBar.addView(doneBtn);

            shell.addView(topBar, new LinearLayout.LayoutParams(-1, -2));

            // Middle live-typing stage + left vertical size slider
            FrameLayout middle = new FrameLayout(context);
            shell.addView(middle, new LinearLayout.LayoutParams(-1, 0, 1f));

            EditText input = new EditText(context);
            input.setHint("Nhập nội dung...");
            input.setHintTextColor(0x66FFFFFF);
            input.setTypeface(Typeface.DEFAULT_BOLD);
            input.setBackground(null);
            input.setSingleLine(false);
            input.setMaxLines(8);
            input.setPadding(Math.round(16 * density), Math.round(10 * density),
                Math.round(16 * density), Math.round(10 * density));
            if (existing != null && existing.text != null) {
                input.setText(existing.text);
                input.setSelection(existing.text.length());
            }
            FrameLayout.LayoutParams inputLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
            inputLp.leftMargin = Math.round(48 * density);
            inputLp.rightMargin = Math.round(28 * density);
            middle.addView(input, inputLp);

            Runnable syncLiveStyle = () -> {
                input.setTextSize(TypedValue.COMPLEX_UNIT_SP, chosenSp[0]);
                int gravity = switch (chosenAlign[0]) {
                    case ALIGN_LEFT -> Gravity.START | Gravity.CENTER_VERTICAL;
                    case ALIGN_RIGHT -> Gravity.END | Gravity.CENTER_VERTICAL;
                    default -> Gravity.CENTER;
                };
                input.setGravity(gravity);
                String alignKey = switch (chosenAlign[0]) {
                    case ALIGN_LEFT -> "align_left";
                    case ALIGN_RIGHT -> "align_right";
                    default -> "align_center";
                };
                alignIcon.setImageDrawable(new ActionVectorIcon(alignKey, Color.WHITE));

                int c = chosenColor[0];
                boolean lightColor = (c == Color.WHITE || c == 0xFFFFCC00);
                GradientDrawable styleBtnBg = new GradientDrawable();
                styleBtnBg.setCornerRadius(12 * density);
                if (chosenStyle[0] == TEXT_STYLE_PLAIN) {
                    input.setTextColor(c);
                    input.setShadowLayer(4f * density, 0f, 1.5f * density,
                        c == 0xFF1C1C1E ? 0xCCFFFFFF : 0xCC000000);
                    input.setBackground(null);
                    styleBtnBg.setColor(0x28FFFFFF);
                    styleBtnBg.setStroke(Math.max(1, Math.round(1.5f * density)), Color.WHITE);
                    styleBtn.setTextColor(Color.WHITE);
                } else if (chosenStyle[0] == TEXT_STYLE_SOLID_BG) {
                    input.setTextColor(lightColor ? 0xFF1C1C1E : Color.WHITE);
                    input.setShadowLayer(0f, 0f, 0f, Color.TRANSPARENT);
                    GradientDrawable pill = new GradientDrawable();
                    pill.setColor(c);
                    pill.setCornerRadius(12 * density);
                    input.setBackground(pill);
                    styleBtnBg.setColor(Color.WHITE);
                    styleBtn.setTextColor(0xFF1C1C1E);
                } else {
                    input.setTextColor(lightColor ? Color.WHITE : c);
                    input.setShadowLayer(0f, 0f, 0f, Color.TRANSPARENT);
                    GradientDrawable pill = new GradientDrawable();
                    pill.setColor(0x9912151E);
                    pill.setCornerRadius(12 * density);
                    pill.setStroke(Math.max(1, Math.round(density)), 0x44FFFFFF);
                    input.setBackground(pill);
                    styleBtnBg.setColor(0x80FFFFFF);
                    styleBtn.setTextColor(0xFF1C1C1E);
                }
                styleBtn.setBackground(styleBtnBg);
            };

            // Left vertical text-size slider (Zalo / Story style)
            View sizeSlider = new View(context) {
                private final Paint trackP = new Paint(Paint.ANTI_ALIAS_FLAG);
                private final Paint thumbP = new Paint(Paint.ANTI_ALIAS_FLAG);

                @Override public boolean onTouchEvent(MotionEvent ev) {
                    int a = ev.getActionMasked();
                    if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_MOVE) {
                        float pad = 14 * density;
                        float usable = Math.max(1f, getHeight() - 2f * pad);
                        float ratio = 1f - Math.max(0f, Math.min(1f, (ev.getY() - pad) / usable));
                        chosenSp[0] = 18f + ratio * 36f;
                        syncLiveStyle.run();
                        invalidate();
                        return true;
                    }
                    return super.onTouchEvent(ev);
                }

                @Override protected void onDraw(Canvas canvas) {
                    float pad = 14 * density;
                    float cx = getWidth() * 0.5f;
                    float top = pad, bottom = Math.max(top + 1f, getHeight() - pad);
                    float ratio = Math.max(0f, Math.min(1f, (chosenSp[0] - 18f) / 36f));
                    float ty = bottom - ratio * (bottom - top);
                    trackP.setColor(0x55FFFFFF);
                    canvas.drawRoundRect(cx - 2f * density, top, cx + 2f * density, bottom,
                        2f * density, 2f * density, trackP);
                    thumbP.setColor(Color.WHITE);
                    canvas.drawCircle(cx, ty, (7f + ratio * 4f) * density, thumbP);
                }
            };
            FrameLayout.LayoutParams sliderLp = new FrameLayout.LayoutParams(
                Math.round(34 * density), Math.round(180 * density), Gravity.START | Gravity.CENTER_VERTICAL);
            sliderLp.leftMargin = Math.round(8 * density);
            middle.addView(sizeSlider, sliderLp);

            // Bottom color strip above keyboard (Zalo palette)
            HorizontalScrollView colorScroll = new HorizontalScrollView(context);
            colorScroll.setHorizontalScrollBarEnabled(false);
            LinearLayout colorRow = new LinearLayout(context);
            colorRow.setOrientation(LinearLayout.HORIZONTAL);
            colorRow.setGravity(Gravity.CENTER_VERTICAL);
            colorRow.setPadding(Math.round(14 * density), Math.round(10 * density),
                Math.round(14 * density), Math.round(12 * density));

            List<View> chips = new ArrayList<>();
            Runnable refreshColorChips = () -> {
                for (int i = 0; i < chips.size(); i++) {
                    GradientDrawable gd = (GradientDrawable) chips.get(i).getBackground();
                    boolean active = ZALO_TEXT_COLORS[i] == chosenColor[0];
                    gd.setStroke(Math.round((active ? 3f : 1.5f) * density), active ? Color.WHITE : 0x55FFFFFF);
                    chips.get(i).setScaleX(active ? 1.14f : 1f);
                    chips.get(i).setScaleY(active ? 1.14f : 1f);
                }
            };

            for (int c : ZALO_TEXT_COLORS) {
                FrameLayout hit = new FrameLayout(context);
                View dot = new View(context);
                GradientDrawable gd = new GradientDrawable();
                gd.setShape(GradientDrawable.OVAL);
                gd.setColor(c);
                dot.setBackground(gd);
                hit.addView(dot, new FrameLayout.LayoutParams(Math.round(26 * density),
                    Math.round(26 * density), Gravity.CENTER));
                chips.add(dot);
                hit.setOnClickListener(v -> {
                    chosenColor[0] = c;
                    refreshColorChips.run();
                    syncLiveStyle.run();
                });
                colorRow.addView(hit, new LinearLayout.LayoutParams(Math.round(42 * density), Math.round(40 * density)));
            }
            colorScroll.addView(colorRow);
            shell.addView(colorScroll, new LinearLayout.LayoutParams(-1, -2));

            styleBtn.setOnClickListener(v -> {
                chosenStyle[0] = (chosenStyle[0] + 1) % 3;
                syncLiveStyle.run();
            });
            alignBtn.setOnClickListener(v -> {
                chosenAlign[0] = (chosenAlign[0] + 1) % 3;
                syncLiveStyle.run();
            });

            Runnable commitText = () -> {
                String txt = input.getText().toString().trim();
                hideKeyboard(input);
                overlay.dismiss();
                float imgTextSize = (chosenSp[0] * context.getResources().getDisplayMetrics().scaledDensity)
                    / Math.max(0.2f, currentScale());
                if (existing != null) {
                    pushUndoSnapshot();
                    if (txt.isEmpty()) {
                        annotations.remove(existing);
                        if (selected == existing) selected = null;
                    } else {
                        existing.text = txt;
                        existing.setColor(chosenColor[0]);
                        existing.paint.setTextSize(Math.max(20f, imgTextSize));
                        existing.textStyle = chosenStyle[0];
                        existing.textAlign = chosenAlign[0];
                    }
                    invalidate();
                } else if (!txt.isEmpty()) {
                    pushUndoSnapshot();
                    Annotation created = Annotation.text(chosenColor[0], stroke, imgX, imgY, txt);
                    created.paint.setTextSize(Math.max(20f, imgTextSize));
                    created.textStyle = chosenStyle[0];
                    created.textAlign = chosenAlign[0];
                    annotations.add(created);
                    selected = created;
                    invalidate();
                }
            };

            doneBtn.setOnClickListener(v -> commitText.run());
            middle.setOnClickListener(v -> commitText.run());

            refreshColorChips.run();
            syncLiveStyle.run();

            overlay.setContentView(root);
            Window window = overlay.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
                if (Build.VERSION.SDK_INT >= 30) {
                    window.setDecorFitsSystemWindows(false);
                    root.setOnApplyWindowInsetsListener((v, insets) -> {
                        android.graphics.Insets sys = insets.getInsets(
                            WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                        shell.setPadding(sys.left, sys.top, sys.right, sys.bottom);
                        return WindowInsets.CONSUMED;
                    });
                }
            }
            overlay.setOnShowListener(d -> {
                input.requestFocus();
                input.post(() -> {
                    input.requestFocus();
                    InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
                });
            });
            overlay.show();
        }

        private static void hideKeyboard(View view) {
            InputMethodManager imm = (InputMethodManager) view.getContext()
                .getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (source == null || source.isRecycled()) return;
            canvas.save();
            canvas.concat(imageMatrix);
            canvas.drawBitmap(source, null, bitmapBounds, bitmapPaint);
            for (Annotation a : annotations) a.draw(canvas, source);
            if (active != null) active.draw(canvas, source);
            if (selected != null && annotations.contains(selected)) {
                drawSelectionOverlay(canvas, selected);
            }
            canvas.restore();
        }

        private void drawSelectionOverlay(Canvas canvas, Annotation a) {
            float scale = currentScale();
            float dash = 6f * density / scale;
            float strokeW = 1.6f * density / scale;
            float handleR = 8.5f * density / scale;
            float pad = 8f * density / scale;

            selBoxPaint.setStrokeWidth(strokeW);
            selBoxPaint.setPathEffect(new DashPathEffect(new float[] { dash, dash * 0.8f }, 0f));
            RectF b = a.bounds();
            RectF padded = new RectF(b.left - pad, b.top - pad, b.right + pad, b.bottom + pad);
            canvas.drawRoundRect(padded, 6f * density / scale, 6f * density / scale, selBoxPaint);

            handleStrokePaint.setStrokeWidth(2.2f * density / scale);

            switch (a.tool) {
                case LINE, ARROW, DIM, CALLOUT -> {
                    drawHandle(canvas, a.startX, a.startY, handleR);
                    drawHandle(canvas, a.endX, a.endY, handleR);
                }
                case RECT, OVAL, CLOUD -> {
                    float l = Math.min(a.startX, a.endX), r = Math.max(a.startX, a.endX);
                    float t = Math.min(a.startY, a.endY), bt = Math.max(a.startY, a.endY);
                    drawHandle(canvas, l, t, handleR);
                    drawHandle(canvas, r, t, handleR);
                    drawHandle(canvas, l, bt, handleR);
                    drawHandle(canvas, r, bt, handleR);
                }
                case TEXT -> drawHandle(canvas, b.right, b.bottom, handleR);
                default -> { }
            }

            // Crisp red X badge at top-right to delete just the selected annotation
            PointF del = deleteBadgeCenter(a);
            float delR = 11f * density / scale;
            canvas.drawCircle(del.x, del.y, delR, deleteFillPaint);
            handleStrokePaint.setColor(Color.WHITE);
            handleStrokePaint.setStrokeWidth(1.5f * density / scale);
            canvas.drawCircle(del.x, del.y, delR, handleStrokePaint);
            handleStrokePaint.setColor(ACCENT_BLUE);

            float xr = delR * 0.38f;
            deleteCrossPaint.setStrokeWidth(2f * density / scale);
            canvas.drawLine(del.x - xr, del.y - xr, del.x + xr, del.y + xr, deleteCrossPaint);
            canvas.drawLine(del.x + xr, del.y - xr, del.x - xr, del.y + xr, deleteCrossPaint);
        }

        private void drawHandle(Canvas canvas, float cx, float cy, float radius) {
            canvas.drawCircle(cx, cy, radius, handleFillPaint);
            canvas.drawCircle(cx, cy, radius, handleStrokePaint);
        }
    }

    // =========================================================================
    // Annotation Model, CAD DIM, Zalo Text Rendering & Hit-Testing
    // =========================================================================

    private static final class Annotation {
        private static final class DrawScratch {
            final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
            final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
            final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
            final Path path = new Path();

            DrawScratch() {
                fill.setStyle(Paint.Style.FILL);
                stroke.setStyle(Paint.Style.STROKE);
                stroke.setStrokeCap(Paint.Cap.ROUND);
                text.setTypeface(Typeface.DEFAULT_BOLD);
                text.setTextAlign(Paint.Align.CENTER);
            }
        }

        private static final ThreadLocal<DrawScratch> SCRATCH = ThreadLocal.withInitial(DrawScratch::new);

        final Tool tool;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Path path = new Path();
        final List<PointF> strokePoints = new ArrayList<>();
        final List<PointF> mosaicPoints = new ArrayList<>();
        float startX, startY, endX, endY;
        String text;
        int textStyle = TEXT_STYLE_PLAIN;
        int textAlign = ALIGN_CENTER;

        private Annotation(Tool tool, int color, float stroke) {
            this.tool = tool;
            paint.setColor(color);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            if (tool == Tool.HIGHLIGHTER) {
                paint.setAlpha(110);
                paint.setStrokeWidth(stroke * 2.4f);
                paint.setStyle(Paint.Style.STROKE);
            } else if (tool == Tool.MOSAIC) {
                paint.setStyle(Paint.Style.FILL);
                paint.setStrokeWidth(stroke * 2.8f);
            } else if (tool == Tool.TEXT || tool == Tool.NUMBER) {
                paint.setStyle(Paint.Style.FILL);
                paint.setTextSize(Math.max(24f, stroke * 4.5f));
                paint.setStrokeWidth(stroke);
                paint.setTypeface(Typeface.DEFAULT_BOLD);
            } else {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(stroke);
            }
        }

        Annotation copy() {
            Annotation c = new Annotation(tool, paint.getColor(), paint.getStrokeWidth());
            c.paint.set(paint);
            c.path.set(path);
            for (PointF p : strokePoints) c.strokePoints.add(new PointF(p.x, p.y));
            for (PointF p : mosaicPoints) c.mosaicPoints.add(new PointF(p.x, p.y));
            c.startX = startX;
            c.startY = startY;
            c.endX = endX;
            c.endY = endY;
            c.text = text;
            c.textStyle = textStyle;
            c.textAlign = textAlign;
            return c;
        }

        void setColor(int color) {
            paint.setColor(color);
            if (tool == Tool.HIGHLIGHTER) paint.setAlpha(110);
        }

        void setStrokeWidth(float stroke) {
            if (tool == Tool.HIGHLIGHTER) {
                paint.setStrokeWidth(stroke * 2.4f);
            } else if (tool == Tool.MOSAIC) {
                paint.setStrokeWidth(stroke * 2.8f);
            } else if (tool == Tool.TEXT) {
                paint.setStrokeWidth(stroke);
                paint.setTextSize(Math.max(24f, stroke * 4.5f));
            } else {
                paint.setStrokeWidth(stroke);
            }
        }

        void translate(float dx, float dy) {
            startX += dx;
            startY += dy;
            endX += dx;
            endY += dy;
            if (tool == Tool.PEN || tool == Tool.HIGHLIGHTER) {
                path.offset(dx, dy);
                for (PointF p : strokePoints) p.offset(dx, dy);
            } else if (tool == Tool.MOSAIC) {
                for (PointF p : mosaicPoints) p.offset(dx, dy);
            }
        }

        static Annotation start(Tool tool, int color, float stroke, float x, float y) {
            Annotation a = new Annotation(tool, color, stroke);
            a.startX = a.endX = x;
            a.startY = a.endY = y;
            if (tool == Tool.PEN || tool == Tool.HIGHLIGHTER) {
                a.path.moveTo(x, y);
                a.strokePoints.add(new PointF(x, y));
            }
            if (tool == Tool.MOSAIC) a.mosaicPoints.add(new PointF(x, y));
            return a;
        }

        static Annotation text(int color, float stroke, float x, float y, String text) {
            Annotation a = new Annotation(Tool.TEXT, color, stroke);
            a.startX = x;
            a.startY = y;
            a.text = text;
            return a;
        }

        static Annotation number(int color, float stroke, float x, float y, int index) {
            Annotation a = new Annotation(Tool.NUMBER, color, stroke);
            a.startX = x;
            a.startY = y;
            a.text = String.valueOf(index);
            return a;
        }

        void move(float x, float y, float prevX, float prevY) {
            endX = x;
            endY = y;
            if (tool == Tool.PEN || tool == Tool.HIGHLIGHTER) {
                path.quadTo(prevX, prevY, (x + prevX) / 2f, (y + prevY) / 2f);
                strokePoints.add(new PointF(x, y));
            } else if (tool == Tool.MOSAIC) {
                mosaicPoints.add(new PointF(x, y));
            }
        }

        RectF bounds() {
            switch (tool) {
                case PEN, HIGHLIGHTER -> {
                    RectF b = new RectF();
                    path.computeBounds(b, true);
                    float r = paint.getStrokeWidth() * 0.5f;
                    b.inset(-r, -r);
                    return b;
                }
                case MOSAIC -> {
                    if (mosaicPoints.isEmpty()) return new RectF(startX, startY, endX, endY);
                    float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE;
                    float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
                    for (PointF p : mosaicPoints) {
                        if (p.x < minX) minX = p.x;
                        if (p.y < minY) minY = p.y;
                        if (p.x > maxX) maxX = p.x;
                        if (p.y > maxY) maxY = p.y;
                    }
                    float r = Math.max(18f, paint.getStrokeWidth() * 0.7f);
                    return new RectF(minX - r, minY - r, maxX + r, maxY + r);
                }
                case NUMBER -> {
                    float r = Math.max(22f, paint.getStrokeWidth() * 2.2f);
                    return new RectF(startX - r, startY - r, startX + r, startY + r);
                }
                case TEXT -> {
                    return computeTextBounds();
                }
                case CALLOUT -> {
                    RectF b = new RectF(Math.min(startX, endX), Math.min(startY, endY),
                        Math.max(startX, endX), Math.max(startY, endY));
                    RectF textRect = computeCalloutTextRect();
                    if (textRect != null) b.union(textRect);
                    return b;
                }
                default -> {
                    return new RectF(Math.min(startX, endX), Math.min(startY, endY),
                        Math.max(startX, endX), Math.max(startY, endY));
                }
            }
        }

        boolean hitTestBody(float x, float y, float slop) {
            switch (tool) {
                case LINE, ARROW -> {
                    return pointToSegmentDistance(x, y, startX, startY, endX, endY)
                        <= slop + paint.getStrokeWidth() * 0.5f;
                }
                case DIM -> {
                    if (hitTestTextLabel(x, y, slop)) return true;
                    return pointToSegmentDistance(x, y, startX, startY, endX, endY)
                        <= slop + paint.getStrokeWidth();
                }
                case CALLOUT -> {
                    if (hitTestTextLabel(x, y, slop)) return true;
                    if (pointToSegmentDistance(x, y, startX, startY, endX, endY) <= slop + paint.getStrokeWidth()) {
                        return true;
                    }
                    float tail = calloutTailLength();
                    return pointToSegmentDistance(x, y, endX, endY, endX + tail, endY) <= slop + paint.getStrokeWidth();
                }
                case RECT, OVAL, CLOUD -> {
                    RectF r = bounds();
                    r.inset(-slop, -slop);
                    return r.contains(x, y);
                }
                case NUMBER -> {
                    float radius = Math.max(22f, paint.getStrokeWidth() * 2.2f);
                    return Math.hypot(x - startX, y - startY) <= radius + slop;
                }
                case TEXT -> {
                    RectF r = computeTextBounds();
                    r.inset(-slop, -slop);
                    return r.contains(x, y);
                }
                case PEN, HIGHLIGHTER -> {
                    float tol = slop + paint.getStrokeWidth() * 0.6f;
                    for (int i = 0; i < strokePoints.size(); i++) {
                        PointF p = strokePoints.get(i);
                        if (Math.hypot(x - p.x, y - p.y) <= tol) return true;
                    }
                    return false;
                }
                case MOSAIC -> {
                    float tol = slop + Math.max(18f, paint.getStrokeWidth() * 0.7f);
                    for (PointF p : mosaicPoints) {
                        if (Math.hypot(x - p.x, y - p.y) <= tol) return true;
                    }
                    return false;
                }
                default -> {
                    return false;
                }
            }
        }

        boolean hitTestTextLabel(float x, float y, float slop) {
            if (tool == Tool.TEXT) {
                RectF r = computeTextBounds();
                r.inset(-slop, -slop);
                return r.contains(x, y);
            }
            if (tool == Tool.CALLOUT) {
                RectF r = computeCalloutTextRect();
                if (r == null) return false;
                r.inset(-slop, -slop);
                return r.contains(x, y);
            }
            if (tool == Tool.DIM) {
                float midX = (startX + endX) * 0.5f;
                float midY = (startY + endY) * 0.5f;
                float radius = Math.max(36f, paint.getStrokeWidth() * 4.5f) + slop;
                return Math.hypot(x - midX, y - midY) <= radius;
            }
            return false;
        }

        private float calloutTailLength() {
            return Math.max(36f, paint.getStrokeWidth() * 6f) * (endX >= startX ? 1f : -1f);
        }

        private RectF computeCalloutTextRect() {
            float tail = calloutTailLength();
            float textSize = Math.max(22f, paint.getStrokeWidth() * 3.8f);
            String label = (text != null && !text.isEmpty()) ? text : " ";
            Paint measure = new Paint(paint);
            measure.setStyle(Paint.Style.FILL);
            measure.setTypeface(Typeface.DEFAULT_BOLD);
            measure.setTextSize(textSize);
            float tw = Math.max(48f, measure.measureText(label));
            float tx = endX + tail + (endX >= startX ? 6f : -6f);
            float left = endX >= startX ? tx : tx - tw;
            return new RectF(left - 8f, endY - textSize * 0.7f, left + tw + 8f, endY + textSize * 0.6f);
        }

        private RectF computeTextBounds() {
            float size = Math.max(20f, paint.getTextSize());
            String content = (text == null || text.isEmpty()) ? " " : text;
            String[] lines = content.split("\n", -1);
            Paint p = new Paint(paint);
            p.setStyle(Paint.Style.FILL);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setTextSize(size);
            float maxW = 0f;
            for (String line : lines) {
                float w = p.measureText(line);
                if (w > maxW) maxW = w;
            }
            float lineH = size * 1.28f;
            float totalH = lines.length * lineH;
            float padH = size * 0.42f;
            float padV = size * 0.28f;
            float left;
            if (textAlign == ALIGN_LEFT) {
                left = startX - padH;
            } else if (textAlign == ALIGN_RIGHT) {
                left = startX - maxW - padH;
            } else {
                left = startX - maxW * 0.5f - padH;
            }
            float top = startY - totalH * 0.5f - padV;
            return new RectF(left, top, left + maxW + padH * 2f, top + totalH + padV * 2f);
        }

        void draw(Canvas canvas, Bitmap source) {
            switch (tool) {
                case PEN, HIGHLIGHTER -> canvas.drawPath(path, paint);
                case MOSAIC -> drawMosaic(canvas, source);
                case NUMBER -> drawNumberPin(canvas);
                case LINE -> canvas.drawLine(startX, startY, endX, endY, paint);
                case RECT -> canvas.drawRect(Math.min(startX, endX), Math.min(startY, endY),
                    Math.max(startX, endX), Math.max(startY, endY), paint);
                case OVAL -> canvas.drawOval(Math.min(startX, endX), Math.min(startY, endY),
                    Math.max(startX, endX), Math.max(startY, endY), paint);
                case ARROW -> drawArrow(canvas, startX, startY, endX, endY);
                case DIM -> drawDimension(canvas);
                case CALLOUT -> drawCallout(canvas);
                case CLOUD -> drawRevisionCloud(canvas);
                case TEXT -> drawZaloText(canvas);
                default -> { }
            }
        }

        private void drawMosaic(Canvas canvas, Bitmap source) {
            if (source == null || source.isRecycled()) return;
            float brushRadius = Math.max(18f, paint.getStrokeWidth() * 0.7f);
            int cell = Math.max(14, Math.round(brushRadius * 0.55f));
            int imgW = source.getWidth(), imgH = source.getHeight();
            Paint blockPaint = new Paint();
            blockPaint.setStyle(Paint.Style.FILL);

            for (PointF p : mosaicPoints) {
                int minX = Math.max(0, ((int) (p.x - brushRadius) / cell) * cell);
                int maxX = Math.min(imgW - 1, (int) (p.x + brushRadius));
                int minY = Math.max(0, ((int) (p.y - brushRadius) / cell) * cell);
                int maxY = Math.min(imgH - 1, (int) (p.y + brushRadius));
                for (int y = minY; y <= maxY; y += cell) {
                    for (int x = minX; x <= maxX; x += cell) {
                        int sx = Math.min(imgW - 1, x + cell / 2);
                        int sy = Math.min(imgH - 1, y + cell / 2);
                        blockPaint.setColor(source.getPixel(sx, sy));
                        canvas.drawRect(x, y, Math.min(imgW, x + cell), Math.min(imgH, y + cell), blockPaint);
                    }
                }
            }
        }

        private void drawNumberPin(Canvas canvas) {
            DrawScratch s = SCRATCH.get();
            float radius = Math.max(22f, paint.getStrokeWidth() * 2.2f);
            s.fill.setColor(paint.getColor());
            canvas.drawCircle(startX, startY, radius, s.fill);

            s.stroke.setStrokeWidth(Math.max(3f, radius * 0.14f));
            s.stroke.setColor(paint.getColor() == Color.WHITE ? 0xFF1C1C1E : Color.WHITE);
            canvas.drawCircle(startX, startY, radius, s.stroke);

            if (text != null) {
                s.text.setColor(paint.getColor() == Color.WHITE || paint.getColor() == 0xFFFFCC00
                    ? 0xFF1C1C1E : Color.WHITE);
                s.text.setTextSize(radius * 1.15f);
                Paint.FontMetrics fm = s.text.getFontMetrics();
                float textY = startY - (fm.ascent + fm.descent) / 2f;
                canvas.drawText(text, startX, textY, s.text);
            }
        }

        private void drawArrow(Canvas canvas, float x0, float y0, float x1, float y1) {
            canvas.drawLine(x0, y0, x1, y1, paint);
            double angle = Math.atan2(y1 - y0, x1 - x0);
            float headLen = Math.max(18f, paint.getStrokeWidth() * 3.5f);
            canvas.drawLine(x1, y1,
                (float) (x1 - headLen * Math.cos(angle - Math.PI / 6)),
                (float) (y1 - headLen * Math.sin(angle - Math.PI / 6)), paint);
            canvas.drawLine(x1, y1,
                (float) (x1 - headLen * Math.cos(angle + Math.PI / 6)),
                (float) (y1 - headLen * Math.sin(angle + Math.PI / 6)), paint);
        }

        /**
         * Clean CAD / architectural DIM rendering:
         * - Thin asymmetric witness/extension lines
         * - Sharp filled tapered CAD arrowheads pointing at both extension bars
         * - Clean dimension number placed directly ABOVE the dimension line (no box, no black border)
         */
        private void drawDimension(Canvas canvas) {
            float dx = endX - startX;
            float dy = endY - startY;
            float len = (float) Math.hypot(dx, dy);
            if (len < 4f) return;

            float ux = dx / len;
            float uy = dy / len;
            float nx = -uy;
            float ny = ux;

            float baseStroke = Math.max(2.5f, paint.getStrokeWidth() * 0.52f);
            float extStroke = Math.max(2f, baseStroke * 0.72f);
            float extTop = Math.max(20f, baseStroke * 5.2f);
            float extBot = Math.max(10f, baseStroke * 2.4f);

            DrawScratch s = SCRATCH.get();
            s.stroke.setColor(paint.getColor());

            // 1. Witness / extension lines
            s.stroke.setStrokeWidth(extStroke);
            canvas.drawLine(startX - nx * extBot, startY - ny * extBot, startX + nx * extTop, startY + ny * extTop, s.stroke);
            canvas.drawLine(endX - nx * extBot, endY - ny * extBot, endX + nx * extTop, endY + ny * extTop, s.stroke);

            // 2. Main dimension line
            s.stroke.setStrokeWidth(baseStroke);
            canvas.drawLine(startX, startY, endX, endY, s.stroke);

            // 3. Filled slim CAD arrowheads at both endpoints
            float arrowLen = Math.min(len * 0.36f, Math.max(20f, baseStroke * 4.4f));
            float arrowHalfW = arrowLen * 0.28f;
            s.fill.setColor(paint.getColor());

            drawCadArrowhead(canvas, startX, startY, ux, uy, nx, ny, arrowLen, arrowHalfW, s.fill, s.path);
            drawCadArrowhead(canvas, endX, endY, -ux, -uy, nx, ny, arrowLen, arrowHalfW, s.fill, s.path);

            // 4. Dimension text placed cleanly ABOVE the dimension line (no pill box, no black border)
            if (text != null && !text.isEmpty()) {
                float midX = (startX + endX) * 0.5f;
                float midY = (startY + endY) * 0.5f;
                float deg = (float) Math.toDegrees(Math.atan2(dy, dx));
                if (deg > 90f) deg -= 180f;
                else if (deg < -90f) deg += 180f;

                float textSize = Math.max(24f, paint.getStrokeWidth() * 3.1f);
                s.text.setTextSize(textSize);
                s.text.setColor(paint.getColor());

                Paint.FontMetrics fm = s.text.getFontMetrics();
                float gapAboveLine = Math.max(6f, baseStroke * 1.4f);
                float baseline = midY - baseStroke * 0.5f - gapAboveLine - fm.descent;

                canvas.save();
                canvas.rotate(deg, midX, midY);
                canvas.drawText(text, midX, baseline, s.text);
                canvas.restore();
            }
        }

        private static void drawCadArrowhead(Canvas canvas, float tipX, float tipY,
                float dirX, float dirY, float nx, float ny, float len, float halfW,
                Paint fill, Path head) {
            head.reset();
            head.moveTo(tipX, tipY);
            head.lineTo(tipX + dirX * len + nx * halfW, tipY + dirY * len + ny * halfW);
            head.lineTo(tipX + dirX * (len * 0.84f), tipY + dirY * (len * 0.84f));
            head.lineTo(tipX + dirX * len - nx * halfW, tipY + dirY * len - ny * halfW);
            head.close();
            canvas.drawPath(head, fill);
        }

        private void drawCallout(Canvas canvas) {
            drawArrow(canvas, endX, endY, startX, startY);
            float tail = calloutTailLength();
            canvas.drawLine(endX, endY, endX + tail, endY, paint);
            if (text != null && !text.isEmpty()) {
                float textSize = Math.max(22f, paint.getStrokeWidth() * 3.8f);
                Paint.Align align = endX >= startX ? Paint.Align.LEFT : Paint.Align.RIGHT;
                drawOutlinedText(canvas, text, endX + tail + (endX >= startX ? 6f : -6f),
                    endY + textSize * 0.35f, textSize, align);
            }
        }

        private void drawRevisionCloud(Canvas canvas) {
            float left = Math.min(startX, endX), right = Math.max(startX, endX);
            float top = Math.min(startY, endY), bottom = Math.max(startY, endY);
            float w = right - left, h = bottom - top;
            if (w < 12f || h < 12f) return;
            float arcSize = Math.max(22f, paint.getStrokeWidth() * 4.5f);
            Path cloud = new Path();
            cloud.moveTo(left, top);
            addCloudEdge(cloud, left, top, right, top, arcSize);
            addCloudEdge(cloud, right, top, right, bottom, arcSize);
            addCloudEdge(cloud, right, bottom, left, bottom, arcSize);
            addCloudEdge(cloud, left, bottom, left, top, arcSize);
            canvas.drawPath(cloud, paint);
        }

        private static void addCloudEdge(Path p, float x0, float y0, float x1, float y1, float step) {
            float dx = x1 - x0, dy = y1 - y0;
            float dist = (float) Math.hypot(dx, dy);
            int count = Math.max(1, Math.round(dist / step));
            float nx = dy / Math.max(1f, dist);
            float ny = -dx / Math.max(1f, dist);
            float bulge = step * 0.42f;
            for (int i = 0; i < count; i++) {
                float t1 = (i + 1f) / count;
                float tm = (i + 0.5f) / count;
                float mx = x0 + dx * tm + nx * bulge;
                float my = y0 + dy * tm + ny * bulge;
                p.quadTo(mx, my, x0 + dx * t1, y0 + dy * t1);
            }
        }

        /** Renders Zalo-style multi-line text (Plain / Solid Pill / Translucent Pill + Alignment). */
        private void drawZaloText(Canvas canvas) {
            if (text == null || text.isEmpty()) return;
            float size = Math.max(20f, paint.getTextSize());
            String[] lines = text.split("\n", -1);
            float lineH = size * 1.28f;
            float totalH = lines.length * lineH;

            Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
            txt.setStyle(Paint.Style.FILL);
            txt.setTextSize(size);
            txt.setTypeface(Typeface.DEFAULT_BOLD);
            Paint.Align pAlign = switch (textAlign) {
                case ALIGN_LEFT -> Paint.Align.LEFT;
                case ALIGN_RIGHT -> Paint.Align.RIGHT;
                default -> Paint.Align.CENTER;
            };
            txt.setTextAlign(pAlign);

            int c = paint.getColor();
            boolean lightColor = (c == Color.WHITE || c == 0xFFFFCC00);
            RectF box = computeTextBounds();

            if (textStyle == TEXT_STYLE_SOLID_BG) {
                Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
                bg.setStyle(Paint.Style.FILL);
                bg.setColor(c);
                float r = size * 0.42f;
                canvas.drawRoundRect(box, r, r, bg);
                txt.setColor(lightColor ? 0xFF1C1C1E : Color.WHITE);
            } else if (textStyle == TEXT_STYLE_TRANSLUCENT_BG) {
                Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
                bg.setStyle(Paint.Style.FILL);
                bg.setColor(0xA612151E);
                float r = size * 0.42f;
                canvas.drawRoundRect(box, r, r, bg);
                txt.setColor(lightColor ? Color.WHITE : c);
            } else {
                txt.setColor(c);
            }

            Paint.FontMetrics fm = txt.getFontMetrics();
            float firstCenterY = startY - totalH * 0.5f + lineH * 0.5f;
            float textX = switch (textAlign) {
                case ALIGN_LEFT -> startX;
                case ALIGN_RIGHT -> startX;
                default -> startX;
            };

            if (textStyle == TEXT_STYLE_PLAIN) {
                Paint outline = new Paint(txt);
                outline.setStyle(Paint.Style.STROKE);
                outline.setStrokeWidth(size * 0.14f);
                outline.setColor(c == 0xFF1C1C1E || c == Color.BLACK ? Color.WHITE : 0xCC000000);
                for (int i = 0; i < lines.length; i++) {
                    float y = firstCenterY + i * lineH - (fm.ascent + fm.descent) * 0.5f;
                    canvas.drawText(lines[i], textX, y, outline);
                    canvas.drawText(lines[i], textX, y, txt);
                }
            } else {
                for (int i = 0; i < lines.length; i++) {
                    float y = firstCenterY + i * lineH - (fm.ascent + fm.descent) * 0.5f;
                    canvas.drawText(lines[i], textX, y, txt);
                }
            }
        }

        private void drawOutlinedText(Canvas canvas, String str, float x, float y, float size, Paint.Align align) {
            Paint fill = new Paint(paint);
            fill.setStyle(Paint.Style.FILL);
            fill.setTextSize(size);
            fill.setTypeface(Typeface.DEFAULT_BOLD);
            fill.setTextAlign(align);
            Paint outline = new Paint(fill);
            outline.setStyle(Paint.Style.STROKE);
            outline.setStrokeWidth(size * 0.16f);
            outline.setColor(paint.getColor() == Color.BLACK || paint.getColor() == 0xFF1C1C1E
                ? Color.WHITE : Color.BLACK);
            canvas.drawText(str, x, y, outline);
            canvas.drawText(str, x, y, fill);
        }
    }
}
