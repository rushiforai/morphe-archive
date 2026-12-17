package dev.syrup.tekelsilen.extension;

import android.content.Context;
import android.content.ContextWrapper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import app.reseam.runtime.Export;

import androidx.compose.runtime.o;
import androidx.compose.runtime.q0;
import androidx.compose.ui.platform.ComposeView;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;

/**
 * Shows the content of the "Kalan Kullanımlarım" page on the home screen: the tariff card and its
 * buttons above the bill, the add-on packages below it.
 *
 * <p>The app's own composables and view model are reused. They are obfuscated, so this only fits the
 * app version the patches are made for. The page itself is a lazy list, which can not be placed in
 * the scrolling home screen, so its items are put in plain columns instead.
 *
 * <p>Until the current usages have arrived, the last known ones are shown, slightly faded. This way
 * the layout does not change while the app starts.
 */
@SuppressWarnings({"unused", "unchecked", "rawtypes"})
public final class HomeUsage {
    private static final String TAG = "TekelSilen";
    private static final long MIN_REFRESH_INTERVAL_MS = 5_000;
    private static final long TIMEOUT_MS = 15_000;
    private static final float OUTDATED_ALPHA = 0.5f;

    /** The small usage card of the home screen. Only visible if there is nothing else to show. */
    private final View original;
    private final Function1 openLink;
    private t40.t viewModel;
    private long loadedAt;

    /** The last known usages, or null. */
    private final r40.e saved;
    private final List<View> views = new ArrayList<>();
    /** The line that was selected when the usages were requested. */
    private String line;
    private r40.e current;
    private boolean failed;

    private HomeUsage(View original, xt.b activity) {
        this.original = original;
        this.openLink = new ey.g(activity, 3);
        this.saved = SavedUsage.load(original.getContext());
    }

    /** Called when the home screen of a postpaid line is created, before it has any data. */
    @Export
    public static void onHomeCreated(View original) {
        add(original);
    }

    /** Called each time the home screen has received usage data, so also after a refresh. */
    @Export
    public static void onUsageLoaded(View original) {
        Object tag = original.getTag();
        if (tag instanceof HomeUsage) {
            ((HomeUsage) tag).refresh();
        } else {
            add(original);
        }
    }

    private static void add(View original) {
        if (!Settings.isOn("usage_on_home")) return;
        try {
            if (original.getTag() instanceof HomeUsage) return;
            // The component is also used in lists, where there is no bill to put the packages below.
            if (!(original.getParent() instanceof LinearLayout)) return;
            LinearLayout top = (LinearLayout) original.getParent();
            if (top.getId() != id(original, "offerBoxJoinedContainer")) return;
            LinearLayout home = (LinearLayout) top.getParent();
            View bill = home.findViewById(id(original, "lastInvoiceCardComponent"));
            xt.b activity = activityOf(original.getContext());
            if (bill == null || activity == null) return;

            HomeUsage usage = new HomeUsage(original, activity);
            original.setTag(usage);
            usage.loadedAt = SystemClock.elapsedRealtime();
            usage.line = SavedUsage.line();
            View tariff = usage.compose(0x7e4e1001, usage::tariff);
            View packages = usage.compose(0x7e4e1002, usage::packages);
            usage.views.add(tariff);
            usage.views.add(packages);
            top.addView(tariff, top.indexOfChild(original) + 1, wrap(original, 0));
            home.addView(packages, home.indexOfChild(bill) + 1, wrap(original, 48));
            // The app removes these once it knows that there is no offer to show around the card.
            LinearLayout.LayoutParams margins = (LinearLayout.LayoutParams) top.getLayoutParams();
            margins.setMargins(0, 0, 0, 0);
            top.setLayoutParams(margins);
            if (usage.saved != null) {
                for (View view : usage.views) view.setAlpha(OUTDATED_ALPHA);
                original.setVisibility(View.GONE);
                original.postDelayed(usage::onFailed, TIMEOUT_MS);
            }
        } catch (Throwable e) {
            Log.e(TAG, "Could not add usages to the home screen", e);
        }
    }

    private void refresh() {
        long now = SystemClock.elapsedRealtime();
        String selected = SavedUsage.line();
        boolean otherLine = !Objects.equals(line, selected);
        if (viewModel == null || !failed && !otherLine && now - loadedAt < MIN_REFRESH_INTERVAL_MS) return;
        loadedAt = now;
        line = selected;
        // What is shown belongs to the previous line until the new usages arrive.
        if (otherLine) for (View view : views) view.setAlpha(OUTDATED_ALPHA);
        a11.m0.p(androidx.lifecycle.g1.g(viewModel), null, null, new t40.o(viewModel, null, 0), 3);
    }

    private void onLoaded(r40.e state) {
        if (state == current) return;
        current = state;
        failed = false;
        original.setVisibility(View.GONE);
        for (View view : views) {
            view.setVisibility(View.VISIBLE);
            view.animate().alpha(1).setDuration(200);
        }
        if (line != null && line.equals(SavedUsage.line())) SavedUsage.save(original.getContext(), line, state);
    }

    /** Shows the small card again, which has its own data and can also show an error. */
    private void onFailed() {
        if (current != null || failed) return;
        failed = true;
        original.setVisibility(View.VISIBLE);
        for (View view : views) view.setVisibility(View.GONE);
    }

    private interface Content {
        void compose(r40.e state, q0 composer);
    }

    private ComposeView compose(int key, Content content) {
        ComposeView view = new ComposeView(original.getContext(), null);
        Function2 themed = new e3.p(key + 0x100, (Function2) (composer, changed) -> {
            q0 q = (q0) composer;
            int flags = (Integer) changed;
            if (q.P(flags & 1, (flags & 3) != 2)) {
                r40.e state = state(q);
                boolean loaded = state.d != null && !state.d.trim().isEmpty();
                if (loaded) original.post(() -> onLoaded(state));
                else if (state.b != null) original.post(this::onFailed);
                r40.e shown = loaded ? state : saved;
                if (shown != null) {
                    q.Y(1);
                    column(q, () -> content.compose(shown, q));
                } else {
                    q.Y(2);
                }
                q.p(false);
            } else {
                q.S();
            }
            return Unit.INSTANCE;
        }, true);
        view.setContent(new e3.p(key, (Function2) (composer, changed) -> {
            q0 q = (q0) composer;
            int flags = (Integer) changed;
            if (q.P(flags & 1, (flags & 3) != 2)) {
                fq.k.a(false, themed, q, 48, 1);
            } else {
                q.S();
            }
            return Unit.INSTANCE;
        }, true));
        return view;
    }

    /** Both views are in the same fragment, so they get the same view model and load only once. */
    private r40.e state(q0 q) {
        q.Z(1890788296);
        androidx.lifecycle.v1 owner = k7.a.a(q);
        if (owner == null) throw new IllegalStateException("No view model owner");
        oy0.f factory = an.a.e(owner, q);
        q.Z(1729797275);
        j7.c extras = owner instanceof androidx.lifecycle.l
                ? ((androidx.lifecycle.l) owner).getDefaultViewModelCreationExtras()
                : j7.a.b;
        viewModel = (t40.t) f5.q.q(t40.t.class, owner, factory, extras, q);
        q.p(false);
        q.p(false);
        return (r40.e) f5.q.g(viewModel.e, q, 0).getValue();
    }

    private void tariff(r40.e state, q0 q) {
        space(q, fq.e.b);
        s40.a.n(state, null, q, 0);
        space(q, fq.e.f);
        // The buttons arrive separately.
        s40.a.a(0, q, null, openLink, state.q.isEmpty() && saved != null ? saved.q : state.q);
    }

    private void packages(r40.e state, q0 q) {
        section(q, "remaining_included_packages_custom_title", state.j, false);
        section(q, "remaining_purchased_packages_custom_title", state.k, false);
        section(q, "remaining_gift_packages_title", state.l, false);
        section(q, "remaining_unlimited_packages_title", state.i, true);
    }

    private void section(q0 q, String title, List packages, boolean unlimited) {
        if (packages.isEmpty()) {
            q.Y(3);
        } else {
            q.Y(4);
            space(q, fq.e.f);
            Context context = original.getContext();
            s40.a.O(0, q, null, context.getString(
                    context.getResources().getIdentifier(title, "string", context.getPackageName())));
            space(q, fq.e.f);
            for (Object item : packages) {
                s40.a.A((r40.a) item, unlimited, null, q, 0);
                space(q, fq.e.d);
            }
        }
        q.p(false);
    }

    private static void space(q0 q, float height) {
        q1.j2.a(q, androidx.compose.foundation.layout.e.d(i3.p.b, height));
    }

    /** What the Compose compiler generates for a Column that is as wide as its parent. */
    private static void column(q0 q, Runnable content) {
        q1.w policy = q1.v.a(q1.k.c, i3.d.m, q, 0);
        androidx.compose.runtime.a2 locals = q.l();
        i3.s modifier = fc.d.j(q, androidx.compose.foundation.layout.e.c(i3.p.b, 1.0f));
        q.c0();
        if (q.S) {
            q.k(i4.l.b);
        } else {
            q.m0();
        }
        androidx.compose.runtime.j.D(q, policy, i4.l.f);
        androidx.compose.runtime.j.D(q, locals, i4.l.e);
        androidx.compose.runtime.j.D(q, modifier, i4.l.d);
        content.run();
        q.p(true);
    }

    private static LinearLayout.LayoutParams wrap(View view, int bottomMarginDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = (int) (bottomMarginDp * view.getResources().getDisplayMetrics().density);
        return params;
    }

    private static int id(View view, String name) {
        return view.getResources().getIdentifier(name, "id", view.getContext().getPackageName());
    }

    private static xt.b activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof xt.b) return (xt.b) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
