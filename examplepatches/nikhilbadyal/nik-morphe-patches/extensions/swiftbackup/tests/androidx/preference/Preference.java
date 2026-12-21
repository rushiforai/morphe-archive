package androidx.preference;

import android.content.Context;
import android.graphics.drawable.Drawable;

/** Stub preference with the 5.1.x R8 member names; tests reach them through AppBridge.preferenceFields(). */
public class Preference {
    private static long ids;

    public int W; // layout resource
    public int X; // widget layout resource
    public boolean R; // set on every row by the app's settings fragment
    public boolean S; // set on every row by the app's settings fragment
    public boolean T;
    public boolean d; // has id
    public long c; // id
    public int q; // icon res id
    public Drawable r; // icon drawable
    public String t; // key
    public CharSequence n; // title
    public CharSequence p; // summary
    public int k; // order
    public Object a0; // parent group
    public Object b; // preference manager
    public Object f; // click listener
    public Object Y; // adapter

    public Preference(Context context) {}

    /** onAttachedToHierarchy: stores the manager and assigns an id unless one is set. */
    public void k(Object manager) {
        this.b = manager;
        if (!d) c = ++ids;
    }
}
