package app.prism.integration.twitter;

import android.content.Context;
import app.prism.integration.twitter.api.PrismSavedPosts;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;

/** Carries a local action alongside the stock post-row callback. */
public final class PrismDedicatedAction implements Function1<Object, Object> {
    private static final Object SLOT = createSlot();
    private final Function1<Object, Object> stock;
    private final Context context;
    private final String postId;
    private final String screenName;
    private final String displayName;
    private final Object unit;

    @SuppressWarnings("unchecked")
    public PrismDedicatedAction(Function1<?, ?> stock, Context context, String postId, String screenName,
            String displayName, Object unit) {
        this.stock = (Function1<Object, Object>) stock;
        this.context = context;
        this.postId = postId;
        this.screenName = screenName;
        this.displayName = displayName;
        this.unit = unit;
    }

    @Override
    public Object invoke(Object event) {
        return stock.invoke(event);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof PrismDedicatedAction action
                && stock.equals(action.stock) && context == action.context
                && postId.equals(action.postId) && Objects.equals(screenName, action.screenName)
                && Objects.equals(displayName, action.displayName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(stock, context, postId, screenName, displayName);
    }

    public static void render(Object action, Object composer, float iconSize) {
        if (!(action instanceof PrismDedicatedAction dedicated)) return;
        var tap = PrismInlineAction.create(dedicated.context, dedicated.postId, dedicated.screenName,
                dedicated.displayName, dedicated.unit);
        var state = PrismSavedPosts.stateFor(dedicated.postId);
        Function3<Object, Object, Object, Object> icon = (scope, iconComposer, flags) -> {
            drawIcon(state, iconComposer, iconSize);
            return dedicated.unit;
        };
        drawButton(tap, ignored -> dedicated.unit, icon, SLOT, composer);
    }

    public static LinkedHashSet<Integer> selectSlots(int width, ArrayList<Integer> priorities,
            ArrayList<Boolean> alignments, int gap, ArrayList<Integer> widths, List<?> children,
            Object density, boolean admitPrism) {
        int stockCount = widths.size() - 1;
        if (stockCount < 0 || children.size() != widths.size()
                || parentData(children.get(stockCount)) != SLOT) {
            return selectNative(width, priorities, alignments, gap, widths);
        }

        var nativeWidths = new ArrayList<>(widths.subList(0, stockCount));
        var selected = selectNative(width, priorities, alignments, gap, nativeWidths);
        if (!admitPrism || selected.size() != stockCount) return selected;

        int target = Math.max(widths.get(stockCount), tapTarget(density));
        long required = target + (long) stockCount * gap;
        for (int index = 0; index < stockCount; index++) {
            required += Math.max(nativeWidths.get(index), priorities.get(index));
        }
        if (required <= width) {
            widths.set(stockCount, target);
            selected.add(stockCount);
        }
        return selected;
    }

    // Bound to the inspected NewX Compose methods by the dedicated placement patch.
    public static Object bindState(Object state, Object post, Object composer) {
        throw new IllegalStateException("NewX post action bridge is unavailable.");
    }

    private static Object createSlot() {
        throw new IllegalStateException("NewX inline slot bridge is unavailable.");
    }

    private static Object parentData(Object child) {
        throw new IllegalStateException("NewX inline layout bridge is unavailable.");
    }

    private static int tapTarget(Object density) {
        throw new IllegalStateException("NewX density bridge is unavailable.");
    }

    private static LinkedHashSet<Integer> selectNative(int width, ArrayList<Integer> priorities,
            ArrayList<Boolean> alignments, int gap, ArrayList<Integer> widths) {
        throw new IllegalStateException("NewX inline slot selection bridge is unavailable.");
    }

    private static void drawButton(Function0<?> tap, Function1<?, ?> menu,
            Function3<?, ?, ?, ?> icon, Object slot, Object composer) {
        throw new IllegalStateException("NewX inline button bridge is unavailable.");
    }

    private static void drawIcon(Object state, Object composer, float size) {
        throw new IllegalStateException("NewX inline icon bridge is unavailable.");
    }
}
