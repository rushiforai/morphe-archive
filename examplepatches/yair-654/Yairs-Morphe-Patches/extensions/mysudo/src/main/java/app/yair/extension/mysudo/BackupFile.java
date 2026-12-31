package app.yair.extension.mysudo;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * MySudo keeps the account's keys, encrypted with the recovery password, in one file (keys.json). It normally leaves
 * the phone only with Android's own backup. When the app starts with that file and without an account, it asks for the
 * recovery password and restores the account.
 */
@SuppressWarnings("unused")
public final class BackupFile {
    /** Remembers which keys.json came from the user's own file, by the time it was written. */
    private static final String PREFERENCES = "backup_file";
    private static final String RESTORED_AT = "restored_at";

    private BackupFile() {
    }

    static File file(Context context) {
        return new File(context.getFilesDir(), "keys.json");
    }

    /** Checks for the two parts MySudo can't open a backup without. It leaves out others that are empty. */
    static boolean isBackup(byte[] content) {
        try {
            JSONObject json = new JSONObject(new String(content, StandardCharsets.UTF_8));
            return !json.optString("Keys").isEmpty() && !json.optString("Salt").isEmpty();
        } catch (JSONException notJson) {
            return false;
        }
    }

    static byte[] read(Context context) throws IOException {
        return Files.readAllBytes(file(context).toPath());
    }

    static void restore(Context context, byte[] content) throws IOException {
        File target = file(context);
        File incoming = new File(target.getPath() + ".new");
        try (FileOutputStream out = new FileOutputStream(incoming)) {
            out.write(content);
            out.getFD().sync();
        }
        if (!incoming.renameTo(target)) throw new IOException("Can't replace " + target);
        // commit, not apply: the app restarts right after this.
        preferences(context).edit().putLong(RESTORED_AT, target.lastModified()).commit();
    }

    private static boolean cameFromUsersFile(Context context) {
        File file = file(context);
        return file.exists() && file.lastModified() == preferences(context).getLong(RESTORED_AT, -1);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    /** Adds "Save backup to a file" to Settings > Backup & Import/Export, under "Set recovery password". */
    public static void addSaveRow(View root) {
        View nextSection = App.find(root, "importExportLayout");
        if (nextSection == null) return;
        Context context = root.getContext();
        Ui ui = new Ui(context);
        String name = App.name(context);

        LinearLayout row = ui.column();
        row.setPadding(ui.dp(16), ui.dp(13), ui.dp(16), ui.dp(12));
        TypedValue ripple = new TypedValue();
        context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true);
        row.setForeground(context.getDrawable(ripple.resourceId));
        row.addView(ui.text("Save backup to a file", 16, ui.text));
        for (String note : new String[]{
                "Only " + name + " can save this file. The original app can't.",
                "Without your recovery password, the file can't be opened, and nobody can reset it.",
                "It restores your account, not everything on this phone. Sudo-to-Sudo messages may be lost.",
        }) {
            row.addView(ui.text("• " + note, 14, ui.dimText), ui.below(3));
        }
        row.setOnClickListener(view -> BackupFileActivity.save(context));

        ViewGroup page = (ViewGroup) nextSection.getParent();
        page.addView(row, page.indexOfChild(nextSection));
    }

    /**
     * The screen that asks for the recovery password. Its "Forgot recovery password?" starts a new account, which a
     * patched app can't do. After a restore from a file, there is also a way back in case it was the wrong file.
     */
    public static void addToPasswordScreen(View root) {
        if (!(root instanceof ScrollView) || ((ScrollView) root).getChildCount() == 0) return;
        ScrollView scroll = (ScrollView) root;
        Context context = root.getContext();
        Ui ui = new Ui(context);

        LinearLayout extra = ui.column();
        extra.setPadding(ui.dp(24), 0, ui.dp(24), ui.dp(24));
        extra.addView(ui.text("\"Forgot recovery password?\" starts a new account, which only works in the original "
                + "MySudo app.", 14, ui.dimText));
        if (cameFromUsersFile(context)) {
            extra.addView(ui.button("Use a different file", false, view -> {
                // Only the app's copy. The user's own file stays where it is.
                file(context).delete();
                App.restart(App.activity(context));
            }), ui.below(14));
        }

        View content = scroll.getChildAt(0);
        scroll.removeView(content);
        LinearLayout column = ui.column();
        column.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        column.addView(extra);
        scroll.addView(column);
    }
}
