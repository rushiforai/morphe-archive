package app.yydarlinker.aicaptions;


import java.util.Objects;

/** Guarded result/progress channel. No Activity, View or application state is held here. */
public final class TranslationOutput {
    public interface RenderGuard {
        boolean isValid();

        /** Already accepted source work can survive a new snapshot within the same generation. */
        default boolean sourceGenerationValid() { return isValid(); }

        default void onApplied() {}

        default boolean onDisplayFault(boolean terminal) { return false; }

        default boolean sourceOnly() { return false; }


        default long displayPosition(long supplied) {
            return supplied;
        }

        default String identity() {
            return "";
        }

        default String session() {
            return "";
        }

        default long windowStart() {
            return -1;
        }

        default long windowEnd() {
            return -1;
        }

        default String blankReason() {
            return "";
        }

        default CaptionCredentialRef credential() {
            return CaptionCredentialRef.NONE;
        }
    }

    public interface Sink {
        default CaptionPresentationBudget budget() {
            return null;
        }

        default void clear(RenderGuard guard) {}

        default void hide(RenderGuard guard) {}

        default void refreshSurface() {}
        default void sourceUnits(CaptionSourceUnits units, long at, RenderGuard owner) {}

        default void position(long at, RenderGuard guard) {}

        default void showStatus(String text, RenderGuard guard) {}

        default void showWaitingEvent(
                String text, RenderGuard guard, String id, long start, long end, long at) {}

        default void showEvent(
                String text,
                RenderGuard guard,
                String id,
                long start,
                long end,
                long at,
                CaptionRenderSpec spec) {}

        default void showEvent(
                String text,
                RenderGuard guard,
                String id,
                long start,
                long end,
                long at,
                CaptionRenderSpec spec,
                CaptionEventTimeline sourceTimeline) {
            showEvent(text, guard, id, start, end, at, spec);
        }
    }

    private static volatile Sink sink = new Sink() {};

    public static void install(Sink value) {
        sink = Objects.requireNonNull(value);
    }

    static CaptionPresentationBudget budget() {
        return sink.budget();
    }

    static void clear(RenderGuard g) {
        sink.clear(g);
    }

    static void hide(RenderGuard g) {
        sink.hide(g);
    }

    static void sourceUnits(CaptionSourceUnits units, long at, RenderGuard owner) {
        sink.sourceUnits(units, at, owner);
    }

    static void refreshSurface() {
        sink.refreshSurface();
    }

    static void position(long at, RenderGuard g) {
        sink.position(at, g);
    }

    static void showStatus(String text, RenderGuard g) {
        sink.showStatus(text, g);
    }

    static void showWaitingEvent(
            String text, RenderGuard g, String id, long start, long end, long at) {
        sink.showWaitingEvent(text, g, id, start, end, at);
    }

    static void showEvent(
            String text,
            RenderGuard g,
            String id,
            long start,
            long end,
            long at,
            CaptionRenderSpec spec) {
        sink.showEvent(text, g, id, start, end, at, spec);
    }

    static void showEvent(
            String text,
            RenderGuard g,
            String id,
            long start,
            long end,
            long at,
            CaptionRenderSpec spec,
            CaptionEventTimeline sourceTimeline) {
        sink.showEvent(text, g, id, start, end, at, spec, sourceTimeline);
    }
}
