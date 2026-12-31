package app.hushmessenger.extension;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A 591 chat list the way Messenger builds it, named from 591.1.0.72.94's dex (the base build's names, the S22 build's in
 * brackets where they differ). The list LX/2t2 [X.2tS] is a RecyclerView whose adapter LX/2EB [LX/2Eb] keeps the
 * RecyclerBinder LX/1Z3 [LX/1ZT] in A00. The binder keeps one ComponentTreeHolder LX/2li [LX/2m8] per row in A18, and a
 * holder keeps its render info (LX/2kp) in A09 next to its com.facebook.litho.ComponentTree in A05. The render info's
 * A00 is the row's component (LX/9aK for a text, LX/9al for a photo), whose A04 is the row model LX/6ta, whose A00 is
 * the message (#429, #398).
 */
final class Chat591 {
    private Chat591() { }

    /**
     * LX/2t2. Its own A00 stands for everything else the view reaches: forty objects of forty objects, as many as the
     * list search read in all before it learned to read the adapter first. A0I is RecyclerView's adapter field on 591
     * (RecyclerView's own, kept here since the stand-in RecyclerView has none), after A00.
     */
    public static final class List2t2 extends RecyclerView {
        final Wide A00 = new Wide();
        Adapter3Fy A0I;

        List2t2(Context context) {
            super(context);
        }
    }

    /**
     * LX/3Fy [LX/3GS]: RecyclerView.Adapter, renamed, keeping the names of the methods its adapters override.
     */
    public abstract static class Adapter3Fy {
        public abstract int getItemCount();

        public int getItemViewType(int position) {
            return 0;
        }

        public long getItemId(int position) {
            return -1;
        }
    }

    /** LX/2EB: the adapter, with the binder in A00. */
    public static final class Adapter2EB extends Adapter3Fy {
        final Binder1Z3 A00;

        Adapter2EB(Binder1Z3 binder) {
            A00 = binder;
        }

        @Override public int getItemCount() {
            return A00.A18.size();
        }
    }

    /** LX/1Z3: the RecyclerBinder, with its rows' holders in A18. */
    public static final class Binder1Z3 {
        final List<Holder2li> A18 = new ArrayList<>();
    }

    /** LX/2li: one row's holder, its component tree (A05) read before its render info (A09). */
    public static final class Holder2li {
        final ComponentTree A05 = new ComponentTree();
        final RenderInfo2kp A09;

        Holder2li(Object component) {
            A09 = new RenderInfo2kp(component);
        }
    }

    /** Stands for com.facebook.litho.ComponentTree: eight objects of forty objects each. */
    public static final class ComponentTree {
        final Forty a = new Forty(), b = new Forty(), c = new Forty(), d = new Forty(), e = new Forty(), f = new Forty(), g = new Forty(), h = new Forty();
    }

    /** LX/2kp: a component render info. */
    public static final class RenderInfo2kp {
        final Object A00;

        RenderInfo2kp(Object component) {
            A00 = component;
        }
    }

    /** LX/9aK: a text message's row component. */
    public static final class Row9aK {
        final Model6ta A04;

        Row9aK(Object message) {
            A04 = new Model6ta(message);
        }
    }

    /** LX/9al: a photo's row component, another class holding the same row model. */
    public static final class Row9al {
        final Model6ta A04;

        Row9al(Object message) {
            A04 = new Model6ta(message);
        }
    }

    /** A date line's component, with no message. */
    public static final class DateRow {
        final String text = "Today";
    }

    /** LX/6ta: the row model. */
    public static final class Model6ta {
        final Object A00;

        Model6ta(Object message) {
            A00 = message;
        }
    }

    public static final class Forty {
        final Object a0 = new Object(), a1 = new Object(), a2 = new Object(), a3 = new Object(), a4 = new Object(),
            a5 = new Object(), a6 = new Object(), a7 = new Object(), a8 = new Object(), a9 = new Object(),
            b0 = new Object(), b1 = new Object(), b2 = new Object(), b3 = new Object(), b4 = new Object(),
            b5 = new Object(), b6 = new Object(), b7 = new Object(), b8 = new Object(), b9 = new Object(),
            c0 = new Object(), c1 = new Object(), c2 = new Object(), c3 = new Object(), c4 = new Object(),
            c5 = new Object(), c6 = new Object(), c7 = new Object(), c8 = new Object(), c9 = new Object(),
            d0 = new Object(), d1 = new Object(), d2 = new Object(), d3 = new Object(), d4 = new Object(),
            d5 = new Object(), d6 = new Object(), d7 = new Object(), d8 = new Object(), d9 = new Object();
    }

    public static final class Wide {
        final Forty a0 = new Forty(), a1 = new Forty(), a2 = new Forty(), a3 = new Forty(), a4 = new Forty(),
            a5 = new Forty(), a6 = new Forty(), a7 = new Forty(), a8 = new Forty(), a9 = new Forty(),
            b0 = new Forty(), b1 = new Forty(), b2 = new Forty(), b3 = new Forty(), b4 = new Forty(),
            b5 = new Forty(), b6 = new Forty(), b7 = new Forty(), b8 = new Forty(), b9 = new Forty(),
            c0 = new Forty(), c1 = new Forty(), c2 = new Forty(), c3 = new Forty(), c4 = new Forty(),
            c5 = new Forty(), c6 = new Forty(), c7 = new Forty(), c8 = new Forty(), c9 = new Forty(),
            d0 = new Forty(), d1 = new Forty(), d2 = new Forty(), d3 = new Forty(), d4 = new Forty(),
            d5 = new Forty(), d6 = new Forty(), d7 = new Forty(), d8 = new Forty(), d9 = new Forty();
    }

    static Holder2li text(Object message) {
        return new Holder2li(new Row9aK(message));
    }

    static Holder2li photo(Object message) {
        return new Holder2li(new Row9al(message));
    }

    static Holder2li date() {
        return new Holder2li(new DateRow());
    }

    /** The chat list showing [rows] through its adapter and binder. */
    static List2t2 list(Context context, Holder2li... rows) {
        Binder1Z3 binder = new Binder1Z3();
        binder.A18.addAll(Arrays.asList(rows));
        List2t2 list = new List2t2(context);
        list.A0I = new Adapter2EB(binder);
        return list;
    }
}
