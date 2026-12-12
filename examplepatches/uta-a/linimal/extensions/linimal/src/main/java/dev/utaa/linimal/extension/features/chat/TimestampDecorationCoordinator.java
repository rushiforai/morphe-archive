package dev.utaa.linimal.extension.features.chat;

import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.widget.TextView;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * メッセージ行の時刻（{@code chat_ui_row_timestamp}）の上側（既読者表示）と下側（送信取消ラベル）の
 * compound drawable、{@code compoundDrawablePadding}、および右寄せ {@code gravity} を一元調停します。
 *
 * <p>2 つの Decorator が個別に元の {@code gravity} や {@code padding} を保存・復元すると、片方の適用後に
 * 他方が初回 State を作って元の値を汚染したり、片方の解除で残っている側の右寄せや余白を消したりします。
 * ここで 1 回だけ元の値を記録し、上下どちらか一方でも有効な間は設定を維持し、両方とも解除されたときにだけ
 * 元の値へ戻すことで競合を防ぎます。main thread から呼びます。</p>
 */
public final class TimestampDecorationCoordinator {
    private static final Map<TextView, State> STATES = new WeakHashMap<>();

    private TimestampDecorationCoordinator() {
    }

    private static final class State {
        final Drawable originalTop;
        final Drawable originalBottom;
        final int originalDrawablePadding;
        final boolean alignEnd;
        int originalGravity;
        int appliedGravity = -1;
        boolean paddingApplied;
        Drawable topDrawable;
        Drawable bottomDrawable;

        State(TextView timestamp) {
            Drawable[] original = timestamp.getCompoundDrawablesRelative();
            this.originalTop = original[1];
            this.originalBottom = original[3];
            this.originalDrawablePadding = timestamp.getCompoundDrawablePadding();
            this.originalGravity = timestamp.getGravity();
            this.alignEnd = isConstraintParent(timestamp);
        }

        boolean isActive() {
            return topDrawable != null || bottomDrawable != null;
        }
    }

    /** 時刻が縦並び行（ConstraintLayout 直下）で右寄せ配置かどうかを返します。 */
    public static boolean isAlignEnd(TextView timestamp) {
        if (timestamp == null) {
            return false;
        }
        State state = STATES.get(timestamp);
        return state != null ? state.alignEnd : isConstraintParent(timestamp);
    }

    /** 上側（top）の drawable を設定します。null を渡すと解除と同じです。 */
    public static void setTop(TextView timestamp, Drawable drawable) {
        if (timestamp == null) {
            return;
        }
        if (drawable == null) {
            clearTop(timestamp);
            return;
        }
        State state = getOrCreate(timestamp);
        state.topDrawable = drawable;
        apply(timestamp, state);
    }

    /** 上側（top）の drawable を解除します。 */
    public static void clearTop(TextView timestamp) {
        if (timestamp == null) {
            return;
        }
        State state = STATES.get(timestamp);
        if (state == null || state.topDrawable == null) {
            return;
        }
        state.topDrawable = null;
        apply(timestamp, state);
        if (!state.isActive()) {
            STATES.remove(timestamp);
        }
    }

    /** 下側（bottom）の drawable を設定します。null を渡すと解除と同じです。 */
    public static void setBottom(TextView timestamp, Drawable drawable) {
        if (timestamp == null) {
            return;
        }
        if (drawable == null) {
            clearBottom(timestamp);
            return;
        }
        State state = getOrCreate(timestamp);
        state.bottomDrawable = drawable;
        apply(timestamp, state);
    }

    /** 下側（bottom）の drawable を解除します。 */
    public static void clearBottom(TextView timestamp) {
        if (timestamp == null) {
            return;
        }
        State state = STATES.get(timestamp);
        if (state == null || state.bottomDrawable == null) {
            return;
        }
        state.bottomDrawable = null;
        apply(timestamp, state);
        if (!state.isActive()) {
            STATES.remove(timestamp);
        }
    }

    private static State getOrCreate(TextView timestamp) {
        State state = STATES.get(timestamp);
        if (state == null) {
            state = new State(timestamp);
            STATES.put(timestamp, state);
        }
        return state;
    }

    private static void apply(TextView timestamp, State state) {
        Drawable[] current = timestamp.getCompoundDrawablesRelative();
        Drawable effectiveTop = state.topDrawable != null ? state.topDrawable : state.originalTop;
        Drawable effectiveBottom = state.bottomDrawable != null ? state.bottomDrawable : state.originalBottom;
        timestamp.setCompoundDrawablesRelative(current[0], effectiveTop, current[2], effectiveBottom);

        if (state.isActive()) {
            if (state.alignEnd) {
                int currentGravity = timestamp.getGravity();
                if (currentGravity != state.appliedGravity) {
                    // LINE 側が gravity を変えた場合は最新の復元先として覚えます。
                    state.originalGravity = currentGravity;
                }
                int gravity = (state.originalGravity & ~Gravity.RELATIVE_HORIZONTAL_GRAVITY_MASK)
                        | Gravity.RIGHT;
                timestamp.setGravity(gravity);
                state.appliedGravity = timestamp.getGravity();
            }
            if (current[0] == null && current[2] == null) {
                float density = timestamp.getResources().getDisplayMetrics().density;
                timestamp.setCompoundDrawablePadding(Math.round(2f * density));
                state.paddingApplied = true;
            }
        } else {
            if (state.paddingApplied) {
                timestamp.setCompoundDrawablePadding(state.originalDrawablePadding);
                state.paddingApplied = false;
            }
            if (state.appliedGravity != -1 && timestamp.getGravity() == state.appliedGravity) {
                timestamp.setGravity(state.originalGravity);
            }
            state.appliedGravity = -1;
        }
    }

    /** androidx の ConstraintLayout は LINE 側の class のため、名前で判定します。 */
    private static boolean isConstraintParent(TextView timestamp) {
        Object parent = timestamp.getParent();
        return parent != null && parent.getClass().getName().endsWith(".ConstraintLayout");
    }
}
