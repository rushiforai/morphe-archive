package oto.navigation;

import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Outline;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;

public final class FloatingPlayer {
    private static final int PLAYER_SHEET = 0x7f0a04b9;
    private static final int MINI_PLAYER = 0x7f0a03f8;
    private static final int MINI_PROGRESS = 0x7f0a050b;
    private static final int MINI_HEIGHT = 0x7f070684;
    private static final int NATIVE_COLLAPSED_RADIUS = 0x7f070652;
    private static final int SIDE_GAP = 16;
    private static final int VERTICAL_GAP = 3;
    private static final ViewOutlineProvider CIRCULAR_ARTWORK = new ViewOutlineProvider() {
        @Override public void getOutline(View view, Outline outline) {
            outline.setOval(0, 0, view.getWidth(), view.getHeight());
        }
    };

    private FloatingPlayer() {}

    public static void roundArtwork(View artwork) {
        if (!LayoutChoice.useFloatingPlayer(artwork)) return;
        if (artwork.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) artwork.getLayoutParams();
            int height = artwork.getResources().getDimensionPixelSize(MINI_HEIGHT);
            if (params.height > 0) {
                params.topMargin = Math.max(0, (height - params.height) / 2 - dp(artwork, VERTICAL_GAP));
                artwork.setLayoutParams(params);
            }
        }
        artwork.setOutlineProvider(CIRCULAR_ARTWORK);
        artwork.setClipToOutline(true);
    }

    public static void prepareMiniPlayer(View root) {
        if (!LayoutChoice.useFloatingPlayer(root)) return;
        int inset = dp(root, SIDE_GAP + 10);
        root.setPaddingRelative(root.getPaddingStart() + inset, root.getPaddingTop() + dp(root, VERTICAL_GAP),
                root.getPaddingEnd() + inset, root.getPaddingBottom() + dp(root, 7));
        View progress = root.findViewById(MINI_PROGRESS);
        if (progress != null && progress.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) progress.getLayoutParams();
            int margin = dp(root, 8);
            params.setMarginStart(params.getMarginStart() + margin);
            params.setMarginEnd(params.getMarginEnd() + margin);
            progress.setLayoutParams(params);
        }
    }

    public static void addSheetShape(Path path, RectF nativeBounds, float[] nativeRadii, Path.Direction direction, View sheet) {
        if (sheet.getId() == PLAYER_SHEET && LayoutChoice.useFloatingPlayer(sheet)
                && addFloatingShape(path, nativeBounds, nativeRadii, direction, sheet)) return;
        path.addRoundRect(nativeBounds, nativeRadii, direction);
    }

    private static boolean addFloatingShape(Path path, RectF nativeBounds, float[] nativeRadii,
                                            Path.Direction direction, View sheet) {
        if (nativeRadii[0] <= 0) return false;
        float collapsedRadius = sheet.getResources().getDimension(NATIVE_COLLAPSED_RADIUS);
        // Oto interpolates the collapsed corner radius to zero over the full sheet slide.
        float progress = Math.max(0f, (1f - nativeRadii[0] / collapsedRadius) * 4f);
        View mini = sheet.findViewById(MINI_PLAYER);
        if (progress >= 1f || mini == null || mini.getWidth() == 0 || mini.getHeight() == 0) return false;

        float side = dp(mini, SIDE_GAP);
        float vertical = dp(mini, VERTICAL_GAP);
        float left = mini.getX() + side;
        float right = mini.getX() + mini.getWidth() - side;
        float top = mini.getY() + vertical;
        float bottom = mini.getY() + mini.getHeight() - vertical;
        if (right <= left || bottom <= top) return false;
        float radius = (bottom - top) / 2f;
        if (progress == 0f) {
            path.addRoundRect(left, top, right, bottom, radius, radius, direction);
        } else {
            RectF outline = new RectF(blend(left, nativeBounds.left, progress), blend(top, nativeBounds.top, progress),
                    blend(right, nativeBounds.right, progress), blend(bottom, nativeBounds.bottom, progress));
            float[] corners = new float[nativeRadii.length];
            for (int i = 0; i < corners.length; i++) corners[i] = blend(radius, nativeRadii[i], progress);
            path.addRoundRect(outline, corners, direction);
        }
        return true;
    }

    private static float blend(float start, float end, float progress) {
        return start + (end - start) * progress;
    }

    private static int dp(View view, int value) {
        return Math.round(view.getResources().getDisplayMetrics().density * value);
    }
}
