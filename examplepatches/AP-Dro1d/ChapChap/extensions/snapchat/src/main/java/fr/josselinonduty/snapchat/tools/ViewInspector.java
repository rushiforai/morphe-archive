package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

import fr.josselinonduty.snapchat.Prefs;

/** Developer view inspector: stamps view ids + text into accessibility descriptions while enabled. */
public final class ViewInspector {
    private static final Map<View, String> originals = new WeakHashMap<>();
    private static boolean stamped = false;

    private ViewInspector() {}

    public static void tick(View decor) {
        if (decor == null) return;
        if (!Prefs.getBool(Prefs.DEBUG_INSPECTOR, false)) {
            if (stamped) restoreAll();
            return;
        }
        apply(decor);
        stamped = true;
    }

    private static void apply(View v) {
        if (v == null) return;
        if (v instanceof TextView) {
            CharSequence text = ((TextView) v).getText();
            if (text != null && text.length() > 0) {
                String desc = "id=0x" + Integer.toHexString(v.getId()) + " " + text;
                CharSequence old = v.getContentDescription();
                if (!desc.equals(old == null ? null : old.toString())) {
                    if (!originals.containsKey(v)) {
                        originals.put(v, old == null ? null : old.toString());
                    }
                    v.setContentDescription(Loc.t(desc));
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = Math.min(g.getChildCount(), 120);
            for (int i = 0; i < n; i++) apply(g.getChildAt(i));
        }
    }

    public static void restoreAll() {
        Iterator<Map.Entry<View, String>> it = originals.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<View, String> e = it.next();
            try {
                if (e.getKey() != null) e.getKey().setContentDescription(e.getValue());
            } catch (Throwable ignored) {
            }
        }
        originals.clear();
        stamped = false;
    }
}
