import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import java.util.List;

import fr.josselinonduty.snapchat.ui.ProfileRowsProvider;

/**
 * Native RecyclerView adapter wrapper for the Snapchat profile page. Compiled against the
 * compile-only stubs in extension/stubs/snap-adapter-stubs.jar, which mirror the obfuscated
 * descriptors of Snapchat 14.33.1.0 (han0 = RecyclerView.Adapter, abn0 = ViewHolder,
 * jan0 = AdapterDataObserver, androidx.recyclerview.widget.RecyclerView). At runtime the app's
 * own classes satisfy these descriptors, so our rows live inside the profile's real adapter.
 * Kept in the default package because the obfuscated base classes are in the default package.
 */
public final class ProfileRowsAdapter extends han0 {
    private final han0 original;
    private final Context context;
    private final jan0 observer;
    private final int rowCount;
    private static final int ROW_TYPE_BASE = -100000;

    private ProfileRowsAdapter(han0 original, Context context) {
        this.original = original;
        this.context = context;
        this.rowCount = ProfileRowsProvider.ROW_COUNT;
        this.b = original.b;
        this.observer = new jan0() {
            @Override public void c() { ProfileRowsAdapter.this.g(); }
            @Override public void d(int p, int n) { ProfileRowsAdapter.this.g(); }
            @Override public void e(int p, int n, Object payload) { ProfileRowsAdapter.this.g(); }
            @Override public void f(int p, int n) { ProfileRowsAdapter.this.g(); }
            @Override public void g(int p, int n) { ProfileRowsAdapter.this.g(); }
            @Override public void h(int p, int n) { ProfileRowsAdapter.this.g(); }
        };
        original.r(observer);
    }

    /** Reflection entry: wrap(Object originalAdapter, Context context) -> ProfileRowsAdapter or null. */
    public static Object wrap(Object original, Context context) {
        if (!(original instanceof han0) || context == null) return null;
        return new ProfileRowsAdapter((han0) original, context);
    }

    /** Reflection entry: returns the wrapped original adapter, or null if this is not our wrapper. */
    public static Object unwrapOriginal(Object adapter) {
        return adapter instanceof ProfileRowsAdapter ? ((ProfileRowsAdapter) adapter).original : null;
    }

    /** Reflection entry: deregister the forwarding observer. */
    public void detach() {
        try {
            original.t(observer);
        } catch (Throwable ignored) {
        }
    }

    @Override
    public int getItemCount() {
        return rowCount + original.getItemCount();
    }

    @Override
    public int f(int position) {
        if (position < rowCount) return ROW_TYPE_BASE - position;
        return original.f(position - rowCount);
    }

    @Override
    public long e(int position) {
        if (position < rowCount) return Long.MIN_VALUE + position;
        return original.e(position - rowCount);
    }

    @Override
    public abn0 l(int viewType, ViewGroup parent) {
        int rowIndex = ROW_TYPE_BASE - viewType;
        if (viewType <= ROW_TYPE_BASE && rowIndex >= 0 && rowIndex < rowCount) {
            View row = ProfileRowsProvider.createRowView(context, rowIndex);
            return new RowHolder(row);
        }
        return original.l(viewType, parent);
    }

    @Override
    public void j(abn0 holder, int position) {
        if (position < rowCount) {
            if (holder instanceof RowHolder) {
                ProfileRowsProvider.bindRowView(((RowHolder) holder).rowView, position);
            }
            return;
        }
        original.j(holder, position - rowCount);
    }

    @Override
    public void k(abn0 holder, int position, List payloads) {
        if (position < rowCount) {
            j(holder, position);
            return;
        }
        original.k(holder, position - rowCount, payloads);
    }

    @Override
    public boolean n(abn0 holder) {
        return !(holder instanceof RowHolder) && original.n(holder);
    }

    @Override
    public void o(abn0 holder) {
        if (!(holder instanceof RowHolder)) original.o(holder);
    }

    @Override
    public void p(abn0 holder) {
        if (!(holder instanceof RowHolder)) original.p(holder);
    }

    @Override
    public void q(abn0 holder) {
        if (!(holder instanceof RowHolder)) original.q(holder);
    }

    @Override
    public void i(androidx.recyclerview.widget.RecyclerView recyclerView) {
        try {
            original.i(recyclerView);
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void m(androidx.recyclerview.widget.RecyclerView recyclerView) {
        try {
            original.m(recyclerView);
        } catch (Throwable ignored) {
        }
    }

    private static final class RowHolder extends abn0 {
        final View rowView;

        RowHolder(View view) {
            super(view);
            this.rowView = view;
        }
    }
}
