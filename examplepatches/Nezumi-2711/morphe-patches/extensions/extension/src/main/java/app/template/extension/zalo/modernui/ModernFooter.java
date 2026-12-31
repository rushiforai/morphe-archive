package app.template.extension.zalo.modernui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.text.TextPaint;
import android.transition.ChangeBounds;
import android.transition.ChangeScroll;
import android.transition.TransitionManager;
import android.transition.TransitionSet;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.TimeZone;
import java.util.WeakHashMap;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.RecalledMessages;
import app.template.extension.zalo.modernui.ModernChat.Look;
import app.template.extension.zalo.settings.NezumiSettings;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Modern UI chat screen, phase 3 (time and status).
 *
 * <p>On a modern row the footer line ({@code ChatRow}'s time pill) is hidden until the user taps the text
 * bubble. The line is drawn as plain 11sp grey text below the bubble, on the bubble's side. It reads
 * {@code 14:32}, or {@code 14:32 · Đã xem} for a sent message (the status label is Zalo's own, {@code ChatRow.k4}).
 * The last sent message always shows its status line, with no time until revealed. Zalo's status pill
 * is gone from every modern row except a failed send ({@code d4}), which stays exactly as stock, and
 * rows Keep recalled messages labels, which keep Zalo's footer.
 *
 * <p>How it hooks in (all in {@code ChatRow}, nothing in {@code E()}, so Keep recalled messages' own
 * edits of {@code E} work in either patch order): {@code p2} and {@code L} are the only callers of
 * {@code E(sy3)} and of {@code getCurrentTimeText()}, so each result goes through {@link #timeVisible}
 * and {@link #footerText} right after the call, and both methods see the same answer. {@link #belowBubble}
 * turns the in-bubble time of text rows into the pill below the bubble, {@link #footerWidth} keeps the
 * pill from widening a short bubble, {@link #statusPill} keeps Zalo's status pill out of modern rows and
 * {@link #drawFooter} draws the line in place of the pill. Taps come from {@link #onBubbleTap}.
 *
 * <p>All state is in memory: the revealed message is remembered with the chat's delegate (so a new chat
 * starts with nothing revealed). Every hook falls back to stock behaviour on failure.
 */
public final class ModernFooter {
    private ModernFooter() { }

    private static final String TAG = "ModernFooter";
    private static final String CHAT_ROW = "com.zing.zalo.ui.chat.chatrow.ChatRow";
    private static final long TRANSITION_MS = 150;
    /** Separator Keep recalled messages puts between the time and its label. */
    private static final String RECALL_SEPARATOR = " - ";

    // ==================== reflection on Zalo's types ====================

    /**
     * Zalo's {@code ChatRow} and {@code h04} members, found once. Obfuscated names pinned to 26.12.01;
     * every member is public, like the ones {@code RecalledMessages} reads.
     */
    private static final class Rows {
        final Class<?> base;
        final Method getMessage;
        final Method getDelegate;
        final Method chatMode;
        final Method bind;
        /** {@code hj4.z1(zj4)}: a tap on the quick-react heart, with Zalo's own checks; null when not found. */
        final Method react;
        /** {@code N4}: the message can be reacted to. {@link #chipOn} is false for a text row that shows no heart or chip. */
        final Method reactable;
        /** {@code d4}: the send failed. */
        final Field failed;
        /** {@code k4}: Zalo's status label ("Đã gửi", "Đã nhận", "Đã xem", ...). */
        final Field label;
        /** {@code c4}: the newest row of the chat. */
        final Field newest;
        /** {@code A2}: the footer text. */
        final Field text;
        /** {@code Q}, {@code R}: left and right edge of the row's content block. */
        final Field left;
        final Field right;
        /** {@code J2}, {@code K2}: top and box of the footer pill. */
        final Field top;
        final Field box;
        /** {@code j}: the row's {@code sy3} grouping state. */
        final Field binding;
        /** {@code V6}: Zalo's footer text paint, for its typeface (Custom font changes it). */
        final Field stockPaint;
        /** {@code w5}, {@code x5}: the reaction chip is enabled, and its view state. */
        final Field chipOn;
        final Field chip;
        final Field messageId;
        final Field messageTime;
        final Field messageType;
        /** {@code R3}: sent by me. {@code S4} and {@code f3}: the two kinds {@code ChatRow.q2} gives no status. */
        final Method sent;
        final Method s4;
        final Method f3;

        Rows(Class<?> rowClass) throws ReflectiveOperationException {
            Class<?> found = null;
            for (Class<?> type = rowClass; type != null; type = type.getSuperclass()) {
                if (CHAT_ROW.equals(type.getName())) found = type;
            }
            if (found == null) throw new ClassNotFoundException(CHAT_ROW);
            base = found;
            getMessage = base.getMethod("getMessage");
            getDelegate = base.getMethod("getDelegate");
            chatMode = getDelegate.getReturnType().getMethod("Y0");
            failed = base.getField("d4");
            label = base.getField("k4");
            newest = base.getField("c4");
            text = base.getField("A2");
            left = base.getField("Q");
            right = base.getField("R");
            top = base.getField("J2");
            box = base.getField("K2");
            binding = base.getField("j");
            chipOn = base.getField("w5");
            chip = base.getField("x5");
            Field paint = null;
            try {
                paint = base.getField("V6");
            } catch (NoSuchFieldException ignored) {
                // The typeface falls back to the default one.
            }
            stockPaint = paint;
            Class<?> message = getMessage.getReturnType();
            messageId = message.getField("b");
            messageTime = message.getField("k");
            messageType = message.getField("p");
            sent = message.getMethod("R3");
            s4 = message.getMethod("S4");
            f3 = message.getMethod("f3");
            reactable = message.getMethod("N4");
            Method p2 = null;
            for (Method candidate : base.getMethods()) {
                Class<?>[] types = candidate.getParameterTypes();
                if (candidate.getName().equals("p2") && types.length == 2 && types[0] == message
                    && types[1] == binding.getType()) {
                    p2 = candidate;
                }
            }
            if (p2 == null) throw new NoSuchMethodException("ChatRow.p2");
            bind = p2;
            Method z1 = null;
            for (Method candidate : getDelegate.getReturnType().getMethods()) {
                Class<?>[] types = candidate.getParameterTypes();
                if (candidate.getName().equals("z1") && types.length == 1 && types[0].isAssignableFrom(base)) z1 = candidate;
            }
            react = z1;
        }
    }

    private static volatile Rows rows;

    private static Rows rows(View row) throws ReflectiveOperationException {
        Rows known = rows;
        if (known != null) return known;
        synchronized (ModernFooter.class) {
            if (rows == null) rows = new Rows(row.getClass());
            return rows;
        }
    }

    /** The reaction control's chip list ({@code ff4.g}), found separately from {@link Rows} so a missing one only turns the chip spacing off. */
    private static final class Reactions {
        /** {@code ff4.g}: the chips (emoji) shown. */
        final Field chips;

        Reactions(Rows r) throws ReflectiveOperationException {
            chips = r.chip.getType().getField("g");
        }
    }

    private static volatile Reactions reactions;

    private static Reactions reactions(Rows r) throws ReflectiveOperationException {
        Reactions known = reactions;
        if (known != null) return known;
        synchronized (ModernFooter.class) {
            if (reactions == null) reactions = new Reactions(r);
            return reactions;
        }
    }

    /** The row can be reacted to and its reaction control has at least one chip (emoji summary) to show. */
    private static boolean hasChips(Rows r, Reactions x, View row) throws ReflectiveOperationException {
        if (!r.chipOn.getBoolean(row)) return false;
        Object bar = r.chip.get(row);
        if (bar == null) return false;
        List<?> chips = (List<?>) x.chips.get(bar);
        return chips != null && !chips.isEmpty();
    }

    private static boolean flag(Method method, Object target) throws ReflectiveOperationException {
        return (Boolean) method.invoke(target);
    }

    // ==================== which rows are restyled ====================

    /**
     * The look for a row whose footer is restyled: Modern UI chat is on, the chat is in its normal mode and the
     * row does not bring a footer rule of its own. Null keeps every stock behaviour.
     */
    private static Look footerLook(View row, Rows r) throws ReflectiveOperationException {
        if (ChatStyle.keepsOwnFooter(row.getClass().getName())) return null;
        Look look = ModernChat.look(row.getContext());
        if (!look.enabled) return null;
        Object delegate = r.getDelegate.invoke(row);
        return delegate != null && (Integer) r.chatMode.invoke(delegate) == 1 ? look : null;
    }

    private static boolean recalled(View row, Object message) {
        try {
            // Cheap pref check first: the recall lookup hashes the message id and may load the store.
            return RecalledMessages.isRecalledMessagesKept(row.getContext())
                && RecalledMessages.isMarkedRecall(message);
        } catch (LinkageError failure) {
            return false;
        }
    }

    /** Rows whose footer the modern look draws itself (not recalled, not stock). */
    private static final WeakHashMap<View, Boolean> DRAWN = new WeakHashMap<>();

    private static void drawn(View row, boolean value) {
        synchronized (DRAWN) {
            DRAWN.put(row, value);
        }
    }

    private static boolean isDrawn(View row) {
        synchronized (DRAWN) {
            return Boolean.TRUE.equals(DRAWN.get(row));
        }
    }

    // ==================== reveal state ====================

    private static final Object UNKNOWN = new Object();
    private static WeakReference<Object> revealOwner = new WeakReference<>(null);
    private static Object revealId;
    private static WeakReference<View> revealRow = new WeakReference<>(null);

    private static boolean isRevealed(Object delegate, Object messageId) {
        synchronized (ModernFooter.class) {
            return revealId != null && revealOwner.get() == delegate && revealId.equals(messageId);
        }
    }

    /** Modern UI is part of this build and turned on. Its pref alone is not enough: it defaults to on. */
    private static boolean modern(Context context) {
        return NezumiSettings.isApplied("attachModernUi") && ModernChat.look(context).enabled;
    }

    /**
     * The react button is hidden and a double tap on a text message reacts instead: always with the Chat reaction
     * picker patch, else only under Modern UI.
     */
    private static boolean doubleTapReacts(Context context) {
        return NezumiSettings.isApplied("attachReaction") || modern(context);
    }

    /**
     * At the {@code fr4.O} call in {@code p6c.D0}, which Zalo reaches for a plain tap on a text bubble (types
     * 0, 3, 4, 19), after its own multi-select check. Returns true when the tap was taken. A single tap on a modern
     * row reveals the time of the bubble, hides it again, or moves it from another bubble; on a stock row it is
     * Zalo's select-bubble. When a double tap can react to the message, that waits until no second tap can follow.
     * {@code screen} is the {@code fr4} of the chat.
     */
    public static boolean onBubbleTap(Object screen, View row) {
        try {
            Rows r = rows(row);
            boolean modern = modern(row.getContext()) && footerLook(row, r) != null;
            if (!modern && !doubleTapReacts(row.getContext())) return false;
            Object message = r.getMessage.invoke(row);
            if (message == null || !ChatStyle.revealsOnTap(r.messageType.getInt(message))) return false;
            // A failed send and a recalled message keep their footer: nothing to reveal, but not Zalo's select either.
            if (r.failed.getBoolean(row) || recalled(row, message)) return modern;
            Object id = r.messageId.get(message);
            Object delegate = r.getDelegate.invoke(row);
            if (r.react == null || !flag(r.reactable, message) || (int) r.chatMode.invoke(delegate) != 1) {
                if (modern) toggleTime(r, row, id);
                return modern;
            }
            Runnable waiting = waitingTap;
            if (waiting != null) {
                MAIN.removeCallbacks(waiting);
                waitingTap = null;
                if (id.equals(waitingId)) {
                    prepareBar(r, row);
                    r.react.invoke(delegate, row);
                    return true;
                }
                // Another bubble: the first one was tapped once.
                waiting.run();
            }
            waitingId = id;
            waitingTap = () -> {
                waitingTap = null;
                if (modern) toggleTime(r, row, id);
                else selectBubble(r, screen, row, id);
            };
            MAIN.postDelayed(waitingTap, ViewConfiguration.getDoubleTapTimeout());
            return true;
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "bubble tap failed", failure);
            return false;
        }
    }

    /** Zalo's own answer to a single tap ({@code fr4.O}), unless {@code row} was reused for another message meanwhile. */
    private static void selectBubble(Rows r, Object screen, View row, Object id) {
        try {
            Object message = r.getMessage.invoke(row);
            if (message == null || !id.equals(r.messageId.get(message)) || !row.isAttachedToWindow()) return;
            Class<?> type = Class.forName("fr4");
            type.getMethod("O", type, r.base).invoke(null, screen, row);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "select bubble failed", failure);
        }
    }

    /**
     * The heart's handler reads my earlier reaction from the row's reaction control. A row without a heart or chip
     * has no control yet, or one left over from the message it showed before; nobody reacted to its message.
     */
    private static void prepareBar(Rows r, View row) throws ReflectiveOperationException {
        if (r.chipOn.getBoolean(row)) return;
        Class<?> type = r.chip.getType();
        Object bar = r.chip.get(row);
        if (bar == null) {
            // As ChatRow.setupReaction creates it.
            Object listener = Class.forName("iix").getConstructor(Object.class, int.class).newInstance(row, 12);
            bar = type.getConstructor(Context.class, Class.forName("ef4")).newInstance(row.getContext(), listener);
            r.chip.set(row, bar);
        }
        type.getField("z").set(bar, null);
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    /** The single tap that waits for a second one, and its message. Taps arrive on the main thread only. */
    private static Runnable waitingTap;
    private static Object waitingId;

    /** Shows or hides the time of message {@code id}, unless {@code row} was reused for another message meanwhile. */
    private static void toggleTime(Rows r, View row, Object id) {
        try {
            Object message = r.getMessage.invoke(row);
            if (message == null || !id.equals(r.messageId.get(message))) return;
            Object delegate = r.getDelegate.invoke(row);
            View previousRow;
            synchronized (ModernFooter.class) {
                Object current = revealOwner.get() == delegate ? revealId : null;
                revealId = ChatStyle.nextReveal(current, id);
                revealOwner = new WeakReference<>(revealId == null ? null : delegate);
                previousRow = revealRow.get();
                revealRow = new WeakReference<>(revealId == null ? null : row);
            }
            animate(row);
            refresh(r, row);
            if (previousRow != null && previousRow != row && previousRow.isAttachedToWindow()) refresh(r, previousRow);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "time toggle failed", failure);
        }
    }

    /** Zalo's select-bubble animation: the rows slide while the revealed row changes height. */
    private static void animate(View row) {
        ViewParent parent = row.getParent();
        if (!(parent instanceof ViewGroup)) return;
        TransitionSet set = new TransitionSet().addTransition(new ChangeBounds()).addTransition(new ChangeScroll());
        set.setDuration(TRANSITION_MS).setOrdering(TransitionSet.ORDERING_TOGETHER);
        TransitionManager.beginDelayedTransition((ViewGroup) parent, set);
    }

    /**
     * Binds the row again with its own message and state, the way Zalo does when {@code L} says the row changed
     * ({@code setMessage}); {@code p2} requests the layout. A bare requestLayout would re-measure with the old
     * footer fields.
     */
    private static void refresh(Rows r, View row) {
        try {
            Object message = r.getMessage.invoke(row);
            Object binding = r.binding.get(row);
            if (message == null || binding == null) return;
            r.bind.invoke(row, message, binding);
            row.invalidate();
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "row refresh failed", failure);
        }
    }

    // ==================== the last sent message ====================

    /** The last sent message of the chat, found by walking the adapter's groups from the newest. */
    private static final class LastSent {
        WeakReference<Object> adapter = new WeakReference<>(null);
        int size = -1;
        Object newest;
        Object id;
    }

    private static final LastSent LAST = new LastSent();
    private static Field adapterField;
    private static Field groupsField;
    private static Field groupMessagesField;

    /** Zalo's own rule for which sent messages carry a status ({@code ChatRow.q2}). */
    private static boolean hasStatus(Rows r, Object message) throws ReflectiveOperationException {
        return flag(r.sent, message) && !flag(r.s4, message) && !flag(r.f3, message);
    }

    /**
     * Id of the last sent message that carries a status, null when the chat has none, or {@link #UNKNOWN} when
     * the adapter could not be read (the caller falls back to Zalo's "newest row" rule). Recomputed when the
     * chat's message list changes; when the answer changes, the rows of the old and the new last message are
     * rebound, because Zalo only rebinds the rows whose own state changed.
     */
    private static Object lastSentId(View row, Rows r, Object delegate) {
        try {
            if (adapterField == null) adapterField = delegate.getClass().getField("b");
            Object adapter = adapterField.get(delegate);
            if (adapter == null) return UNKNOWN;
            if (groupsField == null) groupsField = adapter.getClass().getField("j");
            List<?> groups = (List<?>) groupsField.get(adapter);
            int size = groups.size();
            Object newest = size == 0 ? null : lastOf(groups.get(size - 1));
            Object previous;
            synchronized (LAST) {
                boolean sameChat = LAST.adapter.get() == adapter;
                if (sameChat && LAST.size == size && LAST.newest == newest) return LAST.id;
                previous = sameChat ? LAST.id : null;
            }
            Object found = null;
            scan:
            for (int g = size - 1; g >= 0; g--) {
                Object group = groups.get(g);
                if (group == null) continue;
                List<?> messages = messagesOf(group);
                for (int m = messages.size() - 1; m >= 0; m--) {
                    Object message = messages.get(m);
                    if (message != null && hasStatus(r, message)) {
                        found = r.messageId.get(message);
                        break scan;
                    }
                }
            }
            synchronized (LAST) {
                LAST.adapter = new WeakReference<>(adapter);
                LAST.size = size;
                LAST.newest = newest;
                LAST.id = found;
            }
            if (previous != null && !previous.equals(found)) {
                scheduleRefresh(row, r, previous, found);
            }
            return found;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "last sent message unavailable", failure);
            return UNKNOWN;
        }
    }

    private static List<?> messagesOf(Object group) throws ReflectiveOperationException {
        if (groupMessagesField == null) groupMessagesField = group.getClass().getField("c");
        return (List<?>) groupMessagesField.get(group);
    }

    private static Object lastOf(Object group) throws ReflectiveOperationException {
        if (group == null) return null;
        List<?> messages = messagesOf(group);
        return messages.isEmpty() ? null : messages.get(messages.size() - 1);
    }

    /** Rebinds the visible rows (other than {@code from}) that show the two messages, once this bind is over. */
    private static void scheduleRefresh(View from, Rows r, Object first, Object second) {
        from.post(() -> {
            try {
                ViewParent parent = from.getParent();
                if (!(parent instanceof ViewGroup)) return;
                ViewGroup list = (ViewGroup) parent;
                for (int i = 0; i < list.getChildCount(); i++) {
                    View child = list.getChildAt(i);
                    if (child == from || !r.base.isInstance(child)) continue;
                    Object message = r.getMessage.invoke(child);
                    if (message == null) continue;
                    Object id = r.messageId.get(message);
                    if (id != null && (id.equals(first) || id.equals(second))) refresh(r, child);
                }
            } catch (ReflectiveOperationException | RuntimeException failure) {
                NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "status refresh failed", failure);
            }
        });
    }

    /** Whether the row shows the status line of the chat's last sent message. */
    private static boolean showsLastStatus(View row, Rows r, Object message, Object delegate) throws ReflectiveOperationException {
        if (!hasStatus(r, message) || r.failed.getBoolean(row)) return false;
        Object last = lastSentId(row, r, delegate);
        if (last == UNKNOWN) return r.newest.getBoolean(row);
        return last != null && last.equals(r.messageId.get(message));
    }

    // ==================== hooks in ChatRow.p2, L, q2, i2 ====================

    /**
     * Right after {@code E(sy3)} in {@code p2} and {@code L}: whether the row has a footer line. A modern row
     * has one when it is revealed or when it carries the last sent message's status; a failed send and a
     * recalled message keep the answer Zalo (and Keep recalled messages) gave.
     */
    public static boolean timeVisible(View row, boolean stock) {
        try {
            Rows r = rows(row);
            Look look = footerLook(row, r);
            if (look == null) return stock;
            Object message = r.getMessage.invoke(row);
            if (message == null) return stock;
            Object delegate = r.getDelegate.invoke(row);
            boolean keeps = stock && (r.failed.getBoolean(row) || recalled(row, message));
            boolean revealed = isRevealed(delegate, r.messageId.get(message));
            boolean last = !keeps && !revealed && showsLastStatus(row, r, message, delegate);
            return ChatStyle.footerVisible(stock, keeps, revealed, last);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "footer visibility failed", failure);
            return stock;
        }
    }

    /**
     * Right after {@code l2()} in {@code p2}: text rows put their time inside the bubble; a modern row always
     * puts it below (the pill path), where it is restyled.
     */
    public static boolean belowBubble(View row, boolean stock) {
        try {
            return footerLook(row, rows(row)) == null && stock;
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "footer placement failed", failure);
            return stock;
        }
    }

    /**
     * {@code ChatRow.l1} stores the reaction control's left edge ({@code ff4.a}) as the bubble's right edge less
     * its width, so on a short received bubble it overflows left over the avatar. A received row stops it at
     * the bubble's left edge ({@code Q}), so it overflows right there; a sent row keeps {@code stock}. Zalo's touch handling reads the same {@code ff4.a}, so it follows.
     */
    public static int chipLeft(View row, int stock) {
        try {
            Rows r = rows(row);
            if (footerLook(row, r) == null) return stock;
            Object message = r.getMessage.invoke(row);
            if (message == null || flag(r.sent, message)) return stock;
            return Math.max(stock, r.left.getInt(row));
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "chip position failed", failure);
            return stock;
        }
    }

    /**
     * Right after each {@code H2} read that decides whether the reaction chip's lower half is reserved
     * ({@code C1} and {@code l1}): stock Zalo reserves it only when {@code H2} (the footer is below the
     * bubble) is false. The answer is false (reserve) only for a row that has reactions; without any, nothing is
     * reserved, whatever {@code H2} says:
     * <pre>
     * stock H2  chips   answer (H2 seen by Zalo)   reserves 14dp
     * true      no      true                       no
     * true      yes     false if the footer is drawn by the modern look, else true
     * false     no      true                       no  (stock reserves, for the button)
     * false     yes     false                      yes (as stock)
     * </pre>
     * A modern row sets {@code H2}, so with a reaction chip the footer would start under the bubble and be covered
     * by the chip; answering false there pushes the footer below the chip, as stock does. While the react button
     * shows, the stock value is returned.
     */
    public static boolean chipH2(View row, boolean stock) {
        try {
            if (!doubleTapReacts(row.getContext())) return stock;
            Rows r = rows(row);
            boolean chips = hasChips(r, reactions(r), row);
            if (!stock) return !chips;
            return !(chips && isDrawn(row));
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "chip spacing failed", failure);
            return stock;
        }
    }

    /**
     * Right after the {@code w5} read in {@code ChatRow.C1} (the row can be reacted to, so the control's height is
     * reserved under the bubble): with the heart hidden, a row without reactions reserves nothing, because
     * there is no chip. {@code l1} follows, since it only places the chip when the reserved height is set.
     */
    public static boolean chipSlot(View row, boolean stock) {
        if (!stock) return false;
        try {
            if (!doubleTapReacts(row.getContext())) return true;
            Rows r = rows(row);
            return hasChips(r, reactions(r), row);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "chip slot failed", failure);
            return true;
        }
    }

    // ==================== quick-react heart ====================

    /**
     * The value stored in {@code ff4.n}, the quick-react heart's visibility, by the control's constructor
     * ({@code stock} is the default, true): no heart while a double tap reacts. The chip stays.
     */
    public static boolean quickReact(Context context, boolean stock) {
        if (!stock) return false;
        try {
            return !doubleTapReacts(context);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "quick react failed", failure);
            return stock;
        }
    }

    private static volatile Field barContext;

    /** The same for the store at the end of {@code ff4.j}, which runs on every bind; {@code bar} is the control. */
    public static boolean quickReactOf(Object bar, boolean stock) {
        if (!stock) return false;
        try {
            Field field = barContext;
            if (field == null) barContext = field = bar.getClass().getField("m");
            return quickReact((Context) field.get(bar), true);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "quick react failed", failure);
            return stock;
        }
    }

    /**
     * Right after {@code getCurrentTimeText()} in {@code p2} and {@code L}: the footer text of a modern row. Time
     * (when revealed or failed) and status (when revealed, or last sent), joined by a dot. Recalled rows keep
     * Zalo's text, which carries the recalled label.
     */
    public static String footerText(View row, String stock) {
        try {
            Rows r = rows(row);
            Look look = footerLook(row, r);
            Object message = look == null ? null : r.getMessage.invoke(row);
            if (message == null) {
                drawn(row, false);
                return stock;
            }
            if (recalled(row, message)) {
                // Keep recalled messages' label, drawn as a modern line (grey time, accent label) instead of
                // Zalo's grey pill: "11:29 · Đã thu hồi".
                Context context = row.getContext();
                String time = ChatStyle.formatTime(r.messageTime.getLong(message), System.currentTimeMillis(),
                    TimeZone.getDefault(), ZaloEnv.isVietnamese(Patch.MODERN_UI, context));
                drawn(row, true);
                // Keep recalled messages appends " - <label>" to this text itself when its hook runs after
                // this one; when it ran first, the label is already in the stock text and is kept.
                String label = RecalledMessages.recalledLabel(context);
                return endsWithLabel(stock, label) ? time + RECALL_SEPARATOR + label : time;
            }
            Object delegate = r.getDelegate.invoke(row);
            boolean sent = flag(r.sent, message);
            boolean failed = r.failed.getBoolean(row);
            boolean revealed = isRevealed(delegate, r.messageId.get(message));
            String time = null;
            if (revealed || failed) {
                Context context = row.getContext();
                time = ChatStyle.formatTime(r.messageTime.getLong(message), System.currentTimeMillis(),
                    TimeZone.getDefault(), ZaloEnv.isVietnamese(Patch.MODERN_UI, context));
            }
            String status = null;
            if (sent && !failed && hasStatus(r, message)
                && (revealed || showsLastStatus(row, r, message, delegate))) {
                status = (String) r.label.get(row);
            }
            drawn(row, true);
            return ChatStyle.footerLine(time, status);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "footer text failed", failure);
            drawn(row, false);
            return stock;
        }
    }

    /** The {@code c4} argument of {@code C(d4, c4)} in {@code q2}: no status pill on the newest row of a modern chat. */
    public static boolean statusPill(View row, boolean stock) {
        try {
            return footerLook(row, rows(row)) == null && stock;
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "status pill failed", failure);
            return stock;
        }
    }

    /**
     * Width Zalo measured for the footer pill ({@code D2}, in {@code i2}). The line is drawn unclipped from
     * the bubble's side, so it must not widen a short bubble.
     */
    public static int footerWidth(View row, int measured) {
        return isDrawn(row) ? 0 : measured;
    }

    // ==================== drawing ====================

    private static final TextPaint PAINT = new TextPaint(Paint.ANTI_ALIAS_FLAG);

    /**
     * Prologue of {@code ChatRow.c0(canvas, inBubble)}: draws the footer line in place of the pill. Returns false
     * to let Zalo draw (stock rows, recalled rows, and the in-bubble time).
     */
    public static boolean drawFooter(View row, Canvas canvas, boolean inBubble) {
        try {
            if (inBubble || !isDrawn(row)) return false;
            Look look = ModernChat.look(row.getContext());
            if (!look.enabled) return false;
            Rows r = rows(row);
            String text = (String) r.text.get(row);
            if (text == null || text.isEmpty()) return true;
            Object message = r.getMessage.invoke(row);
            if (message == null) return false;
            TextPaint paint = PAINT;
            paint.setTextSize(ChatStyle.FOOTER_TEXT_SP * look.scaledDensity);
            paint.setColor(look.footer);
            paint.setTypeface(stockTypeface(r));
            float width = paint.measureText(text);
            float x = ChatStyle.footerX(flag(r.sent, message), r.left.getInt(row), r.right.getInt(row), width,
                Math.round(ChatStyle.FOOTER_INSET_DP * look.density));
            RectF box = (RectF) r.box.get(row);
            Paint.FontMetrics metrics = paint.getFontMetrics();
            float height = metrics.descent - metrics.ascent;
            float y = r.top.getInt(row) + ((box == null ? height : box.height()) - height) / 2f - metrics.ascent;
            int split = recallLabelStart(row, message, text);
            if (split < 0) {
                canvas.drawText(text, x, y, paint);
                return true;
            }
            // "11:29 - Đã thu hồi" -> "11:29 · Đã thu hồi", the separator of the other footer lines.
            String time = text.substring(0, split);
            if (time.endsWith(RECALL_SEPARATOR)) time = time.substring(0, time.length() - RECALL_SEPARATOR.length());
            String prefix = time.isEmpty() ? "" : time + ChatStyle.FOOTER_SEPARATOR;
            canvas.drawText(prefix, x, y, paint);
            float offset = paint.measureText(prefix);
            int grey = paint.getColor();
            paint.setColor(look.accent);
            canvas.drawText(text, split, text.length(), x + offset, y, paint);
            paint.setColor(grey);
            return true;
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "footer drawing failed", failure);
            return false;
        }
    }

    /** Where the recalled label starts in a recalled row's footer line, or -1. */
    private static int recallLabelStart(View row, Object message, String text) {
        if (!recalled(row, message)) return -1;
        String label = RecalledMessages.recalledLabel(row.getContext());
        return endsWithLabel(text, label) ? text.length() - label.length() : -1;
    }

    /** Whether Keep recalled messages already appended the recalled label to this footer text. */
    private static boolean endsWithLabel(String text, String label) {
        return text != null && text.endsWith(label);
    }

    private static Typeface stockTypeface(Rows r) {
        try {
            if (r.stockPaint != null) {
                Paint stock = (Paint) r.stockPaint.get(null);
                if (stock != null && stock.getTypeface() != null) return stock.getTypeface();
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // The default typeface is fine.
        }
        return Typeface.DEFAULT;
    }

    // ==================== date separator and markers ====================

    private static boolean plainMarkers;

    /**
     * Start of {@code ChatRow.Y} for a row that has a time separator or an unread marker: whether the markers
     * drawn in this pass are plain text without side lines. Zalo draws them from this one method.
     */
    public static void markers(View row, int mode) {
        try {
            plainMarkers = ModernChat.activeLook(row, 0, mode) != null;
        } catch (RuntimeException | LinkageError failure) {
            plainMarkers = false;
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "markers failed", failure);
        }
    }

    /** True while the markers of the row being drawn are restyled ({@code vm4.a}). */
    public static boolean plainMarkers() {
        return plainMarkers;
    }

    /** {@code ChatRowSectionDivider.Y}: whether its side lines are dropped. */
    public static boolean plainSection(View row, int mode) {
        try {
            return ModernChat.activeLook(row, 0, mode) != null;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "section divider failed", failure);
            return false;
        }
    }
}
