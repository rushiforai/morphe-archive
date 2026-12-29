package app.template.extension.pdb;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import app.template.extension.shared.settings.MorpheShortcut;

/**
 * Wires the native "Morphe settings" row injected at the top of Pdb's own
 * Settings screen (`res/layout/fragment_app_setting.xml`). The patch calls
 * {@link #wire(View)} from the settings fragment's `onViewCreated(View, Bundle)`,
 * matched by method signature (the fragment class is obfuscated).
 *
 * The entry is the only in-app entry point; the launcher long-press shortcut is
 * published by PdbInitProvider. No FAB is added on Pdb's main/home screen.
 */
public final class SettingsEntryHook {
    public static final String ENTRY_ID = "morphe_settings_entry";
    public static final String LABEL = "Morphe settings";

    private SettingsEntryHook() {}

    public static void wire(View root) {
        try {
            if (root == null) return;
            Context ctx = root.getContext();
            if (ctx == null) return;
            try {
                MorpheShortcut.ensure(ctx, PdbSettingsActivity.class);
            } catch (Throwable ignored) {
            }
            View entry = find(root, ctx, ENTRY_ID);
            if (entry == null) return;
            setRowText(entry, LABEL);
            entry.setContentDescription(LABEL);
            entry.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    open(v, PdbSettingsActivity.class.getName());
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void setRowText(View row, CharSequence text) {
        try {
            row.getClass().getMethod("setActionText", CharSequence.class).invoke(row, text);
            return;
        } catch (Throwable ignored) {
        }
        try {
            row.getClass().getMethod("l", String.class, boolean.class)
                .invoke(row, text.toString(), false);
            return;
        } catch (Throwable ignored) {
        }
        if (row instanceof TextView) ((TextView) row).setText(text);
    }

    private static View find(View root, Context ctx, String idName) {
        try {
            int id = ctx.getResources().getIdentifier(idName, "id", ctx.getPackageName());
            if (id == 0) return null;
            return root.findViewById(id);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void open(View v, String className) {
        try {
            Context c = v.getContext();
            Intent intent = new Intent();
            intent.setClassName(c.getPackageName(), className);
            c.startActivity(intent);
        } catch (Throwable ignored) {
        }
    }
}
