package app.yydarlinker.aicaptions.overlay;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.widget.TextView;

import app.yydarlinker.aicaptions.appearance.CaptionFontLoader;
import app.yydarlinker.aicaptions.appearance.MorpheCaptionStyleMirror;
import app.yydarlinker.aicaptions.appearance.ResolvedCaptionAppearance;
import app.yydarlinker.aicaptions.appearance.ResolvedCaptionAppearance.Edge;
import app.yydarlinker.aicaptions.appearance.ResolvedCaptionAppearance.Mode;
import app.yydarlinker.aicaptions.appearance.ResolvedCaptionAppearance.Row;

import app.yydarlinker.aicaptions.settings.AiCaptionConfig;
import java.util.EnumSet;

/** Main-thread adapter between official presentation preferences and the committed page. */
final class CaptionMirrorPresentation {
    enum Change { PAINT, PLACEMENT, MEASUREMENT }

    private Mode mode;
    private ResolvedCaptionAppearance appearance;
    private CaptionFontLoader fonts;
    private CaptionFontLoader bilingualPrimaryFonts, bilingualSecondaryFonts;
    private CaptionFontLoader.FontResult font = CaptionFontLoader.builtIn(0);
    private long generation, placementRevision;

    private Runnable fontChanged;

    void bind(Context context, java.util.function.Consumer<EnumSet<Change>> changed) {
        if (fonts == null) fonts = new CaptionFontLoader(context);
        if (bilingualPrimaryFonts == null) bilingualPrimaryFonts = new CaptionFontLoader(context);
        if (bilingualSecondaryFonts == null) bilingualSecondaryFonts = new CaptionFontLoader(context);
        fontChanged = () -> {
            pollFont();
            generation++;
            changed.accept(EnumSet.of(Change.MEASUREMENT));
        };
        MorpheCaptionStyleMirror mirror = MorpheCaptionStyleMirror.get(context);
        mirror.observe(snapshot -> update(snapshot, changed));
        mirror.observePosition(() -> {
            invalidateDragPosition();
            changed.accept(EnumSet.of(Change.PLACEMENT));
        });
        mirror.refresh();
        update(mirror.snapshot(), changed);
    }

    void update(ResolvedCaptionAppearance snapshot,
            java.util.function.Consumer<EnumSet<Change>> changed) {
        Mode next = snapshot == null ? null : snapshot.single();
        EnumSet<Change> changes = changes(mode, next);
        if (!java.util.Objects.equals(appearance, snapshot)) changes.add(Change.PAINT);
        if (appearance != null && snapshot != null)
            changes.addAll(changes(appearance.bilingual(), snapshot.bilingual()));
        boolean systemScaleChanged = appearance != null && snapshot != null
                && appearance.systemFontScale() != snapshot.systemFontScale();
        if (systemScaleChanged) changes.add(Change.MEASUREMENT);
        if (appearance != null && snapshot != null && (appearance.independent() != snapshot.independent()
                || appearance.primaryBelow() != snapshot.primaryBelow() || appearance.gapDp() != snapshot.gapDp()))
            changes.add(Change.MEASUREMENT);
        if (appearance != null && snapshot != null
                && appearance.bilingual().position() != snapshot.bilingual().position())
            changes.add(Change.PLACEMENT);
        appearance = snapshot;
        mode = next;
        if (systemScaleChanged || snapshot == null) clearSample();
        if (changes.contains(Change.MEASUREMENT)) generation++;
        if (!changes.isEmpty()) changed.accept(changes);
    }

    static EnumSet<Change> changes(Mode before, Mode after) {
        if (before == null || after == null)
            return before == after ? EnumSet.noneOf(Change.class) : EnumSet.allOf(Change.class);
        EnumSet<Change> changes = EnumSet.noneOf(Change.class);
        Row prior = before.primary(), next = after.primary();
        if (before.scale() != after.scale() || before.automaticWidth() != after.automaticWidth()
                || !after.automaticWidth() && before.widthPercent() != after.widthPercent()
                || !java.util.Objects.equals(prior.systemFont(), next.systemFont())
                || prior.fontId() != next.fontId() || edgeUnits(prior.edge()) != edgeUnits(next.edge()))
            changes.add(Change.MEASUREMENT);
        if (before.position() != after.position()) changes.add(Change.PLACEMENT);
        if (before.secondaryScale() != after.secondaryScale()
                || before.secondary().fontId() != after.secondary().fontId()
                || before.secondary().edge() != after.secondary().edge())
            changes.add(Change.MEASUREMENT);
        if (!prior.equals(next) || !before.secondary().equals(after.secondary())) changes.add(Change.PAINT);
        return changes;
    }

    private static int edgeUnits(Edge edge) {
        return switch (edge) {
            case HARD -> 1;
            case SOFT -> 2;
            case OUTLINE -> 3;
            case NONE -> 0;
        };
    }

    boolean active() { return mode != null; }
    Row row() { return active() ? mode.primary() : null; }

    ResolvedCaptionAppearance appearance() { return appearance; }

    Typeface bilingualPrimary(Runnable changed) {
        Typeface system = appearance.bilingual().primary().systemFont();
        if (system != null) return system;
        return bilingualPrimaryFonts.resolve(appearance.bilingual().primary().fontId(),
                SystemClock.uptimeMillis(), changed).typeface();
    }

    Typeface bilingualSecondary(Runnable changed) {
        Typeface system = appearance.bilingual().secondary().systemFont();
        if (system != null) return system;
        return bilingualSecondaryFonts.resolve(appearance.bilingual().secondary().fontId(),
                SystemClock.uptimeMillis(), changed).typeface();
    }

    void pollFont() {
        if (active()) font = fonts.resolve(row().fontId(), SystemClock.uptimeMillis(), fontChanged);
    }

    int padding(float density, float size) {
        return padding(row().edge(), density, size);
    }

    int padding(Edge style, float density, float size) {
        int edge = switch (style) {
            case NONE -> 0;
            case OUTLINE -> (int) Math.ceil(Math.max(1, size / 14f) / 2f);
            case HARD -> (int) Math.ceil(Math.max(1, size * .065f) + .25f);
            case SOFT -> (int) Math.ceil(2 * Math.max(1, size * .065f));
        };
        return edge + (int) Math.ceil(2 * density);
    }

    void prepare(TextView text, int padding, Typeface typeface) {
        if (text.getTypeface() != typeface) text.setTypeface(typeface);
        if (text.getPaddingLeft() != padding || text.getPaddingTop() != padding)
            text.setPadding(padding, padding, padding, padding);
    }

    Typeface typeface() { return row().systemFont() != null ? row().systemFont() : font.typeface(); }

    String measurementIdentity(int padding) {
        return font.identity() + "/" + padding + "/" + generation;
    }

    private java.lang.ref.WeakReference<android.view.View> window;
    private float base;
    private boolean spUnits;
    private int width, height;

    void clearSample() {
        window = null;
        base = 0;
    }

    boolean sample(android.view.View view, float raw, float applied, boolean dual, boolean ordinary) {
        if (!active() || appearance.usesSystemStyle() || !view.isAttachedToWindow() || !(view.getParent() instanceof android.view.View parent))
            return false;
        int scale = dual ? appearance.bilingual().scale() : mode.scale();
        // Both host versions feed SP to the native row. Dev converts its pixel result
        // back to SP first. Undo that conversion before removing the profile scale.
        float next = ordinary ? android.util.TypedValue.applyDimension(
                android.util.TypedValue.COMPLEX_UNIT_SP, applied, view.getResources().getDisplayMetrics())
                * 100f / scale : raw;
        if (!Float.isFinite(next) || next <= 0) return false;
        boolean changed = window == null || window.get() != view || base != next || spUnits == ordinary
                || width != parent.getMeasuredWidth() || height != parent.getMeasuredHeight();
        if (changed) {
            window = new java.lang.ref.WeakReference<>(view);
            width = parent.getMeasuredWidth();
            height = parent.getMeasuredHeight();
            base = next;
            spUnits = !ordinary;
            generation++;
        }
        return changed;
    }

    private float size(Rect video, DisplayMetrics metrics, int percent) {
        if (appearance.usesSystemStyle()) {
            // Native samples may already include the captioning scale in system mode.
            return android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,
                    14f * appearance.systemFontScale(), metrics);
        }
        android.view.View view = window == null ? null : window.get();
        if (view != null && view.isAttachedToWindow() && view.getParent() instanceof android.view.View parent
                && width == parent.getMeasuredWidth() && height == parent.getMeasuredHeight())
            return spUnits ? android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,
                    base * percent / 100f, metrics) : base * percent / 100f;
        clearSample();
        return app.yydarlinker.aicaptions.host.NativeCaptionBridge.fallbackSize(video, metrics, percent);
    }

    float rowSize(Rect video, DisplayMetrics metrics, boolean secondary) {
        Mode dual = appearance.bilingual();
        int scale = secondary && dual.secondaryScale() >= 0 ? dual.secondaryScale() : dual.scale();
        return size(video, metrics, scale);
    }

    float textSize(Rect video, DisplayMetrics metrics) {
        return size(video, metrics, mode.scale());
    }

    int width(int automatic, int videoWidth, boolean bilingual, boolean miniplayer) {
        Mode profile = bilingual ? appearance.bilingual() : mode;
        return miniplayer || profile.automaticWidth() ? automatic
                : Math.round(videoWidth * profile.widthPercent() / 100f);
    }

    boolean automaticPosition(boolean bilingual) {
        return (bilingual ? appearance.bilingual() : mode).position() < 0;
    }

    /** Project the default bottom-aligned cue into the central 85% of the local viewport. */
    static float automaticCenter(Rect video, float drawnHeight, boolean shorts) {
        int height = video.height();
        if (shorts) return video.top + height * .72f;
        int inset = height * 15 / 200;
        int safeHeight = height * 85 / 100;
        return video.top + inset + safeHeight * 95 / 100 - drawnHeight / 2f;
    }

    float fixedCenter(Rect video, float drawnHeight, int safeInset, boolean bilingual) {
        int position = (bilingual ? appearance.bilingual() : mode).position();
        float travel = Math.max(0, video.height() - 2 * safeInset - drawnHeight);
        return video.top + safeInset + drawnHeight / 2 + travel * (100 - position) / 100f;
    }

    long placementRevision() { return placementRevision; }

    void savePosition(Context context, long revision, boolean shorts, float fraction) {
        if (revision == placementRevision) AiCaptionConfig.saveDragPosition(context, shorts, fraction);
    }

    void invalidateDragPosition() { placementRevision++; }
}
