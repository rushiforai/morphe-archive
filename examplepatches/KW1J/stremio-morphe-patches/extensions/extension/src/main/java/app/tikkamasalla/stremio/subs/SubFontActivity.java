package app.tikkamasalla.stremio.subs;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.Settings;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;

/**
 * Subtitle font folder screen (same look as Mod settings): all-files access, folder choice (system folder
 * picker mapped to a real path, or a typed path), on/off, reset and a live font count. Every change calls
 * SubFonts.apply, which takes effect when a player (re)starts its subtitle renderer.
 */
public final class SubFontActivity extends Activity {
    private static final String TAG = SubFonts.TAG;
    private static final int REQ_TREE = 0x5C;
    private static final int REQ_READ = 0x5D;
    private static final String EXT_AUTHORITY = "com.android.externalstorage.documents";

    private boolean isTv;
    private int titleSp;
    private int sumSp;
    private TextView permStatus;
    private TextView folderText;
    private TextView enabledPill;
    private TextView readout;
    private EditText pathEdit;
    private int scanGen;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            isTv = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_TELEVISION;
            final int hPad = dip(isTv ? 64 : 16);
            titleSp = isTv ? 20 : 18;
            sumSp = isTv ? 16 : 14;

            ScrollView scroll = new ScrollView(this);
            scroll.setFillViewport(true);
            scroll.setBackgroundColor(0xFF0C0B11);
            final LinearLayout root = new LinearLayout(this);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setPadding(hPad, hPad, hPad, hPad);
            scroll.addView(root);
            scroll.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                    root.setPadding(hPad + insets.getSystemWindowInsetLeft(), hPad + insets.getSystemWindowInsetTop(),
                        hPad + insets.getSystemWindowInsetRight(), hPad + insets.getSystemWindowInsetBottom());
                    return insets;
                }
            });
            setContentView(scroll);
            scroll.requestApplyInsets();
            try {
                getWindow().setStatusBarColor(0xFF0C0B11);
                getWindow().setNavigationBarColor(0xFF0C0B11);
            } catch (Throwable ignored) {
            }

            TextView mainTitle = new TextView(this);
            mainTitle.setText(SubI18n.t(SubI18n.TITLE));
            mainTitle.setTextSize(titleSp + 6);
            mainTitle.setTextColor(0xFFFFFFFF);
            mainTitle.setPadding(0, 0, 0, dip(8));
            root.addView(mainTitle);
            root.addView(note(SubI18n.t(SubI18n.INTRO)));

            header(root, SubI18n.t(SubI18n.PERMISSION));
            LinearLayout permRow = row(root);
            permStatus = rowTitle(permRow, "");
            permRow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    requestAccess();
                }
            });

            header(root, SubI18n.t(SubI18n.FOLDER));
            LinearLayout folderRow = row(root);
            LinearLayout col = column(folderRow);
            folderText = text(col, "", titleSp, 0xFFFFFFFF);
            text(col, SubI18n.t(SubI18n.TAP_TO_CHOOSE), sumSp, 0xFF888888);
            pill(folderRow, ">", 0xFF7B5BF5);
            folderRow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    chooseFolder();
                }
            });

            LinearLayout editRow = row(root);
            pathEdit = new EditText(this);
            pathEdit.setSingleLine(true);
            pathEdit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
            pathEdit.setImeOptions(EditorInfo.IME_ACTION_DONE);
            pathEdit.setTextColor(0xFFFFFFFF);
            pathEdit.setHintTextColor(0xFF666666);
            pathEdit.setTextSize(sumSp);
            pathEdit.setHint(SubI18n.t(SubI18n.PATH_HINT));
            pathEdit.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
            editRow.addView(pathEdit);
            editRow.setClickable(false);
            editRow.setFocusable(false);
            TextView use = pill(editRow, SubI18n.t(SubI18n.USE), 0xFF7B5BF5);
            use.setFocusable(true);
            use.setClickable(true);
            use.setPadding(dip(16), dip(8), dip(8), dip(8));
            use.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    useTypedPath();
                }
            });

            LinearLayout enRow = row(root);
            rowTitle(enRow, SubI18n.t(SubI18n.USE_FOLDER));
            enabledPill = pill(enRow, "", 0xFF7B5BF5);
            enRow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    FontPrefs.setEnabled(SubFontActivity.this, !FontPrefs.isEnabled(SubFontActivity.this));
                    changed();
                }
            });

            header(root, SubI18n.t(SubI18n.STATUS));
            LinearLayout stRow = row(root);
            stRow.setClickable(false);
            readout = rowTitle(stRow, "");
            readout.setTextSize(sumSp);

            LinearLayout resetRow = row(root);
            rowTitle(resetRow, SubI18n.t(SubI18n.RESET));
            resetRow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    FontPrefs.reset(SubFontActivity.this);
                    pathEdit.setText("");
                    changed();
                }
            });

            root.addView(note(SubI18n.t(SubI18n.CHANGES_NOTE)));
            String f = FontPrefs.folder(this);
            if (f != null) pathEdit.setText(f);
        } catch (Throwable t) {
            Log.w(TAG, "SubFontActivity", t);
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Access may have been granted in system settings meanwhile.
        SubFonts.apply(this);
        refresh();
    }

    // ------------------------------------------------------------------ actions

    static boolean hasAccess(Activity a) {
        try {
            if (Build.VERSION.SDK_INT >= 30) return Environment.isExternalStorageManager();
            return a.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable t) {
            return false;
        }
    }

    private void requestAccess() {
        if (hasAccess(this)) {
            toast(SubI18n.t(SubI18n.ALREADY_GRANTED));
            return;
        }
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                try {
                    startActivity(new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
                } catch (Throwable e) {
                    startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
                }
            } else {
                requestPermissions(new String[] {Manifest.permission.READ_EXTERNAL_STORAGE}, REQ_READ);
            }
        } catch (Throwable t) {
            Log.w(TAG, "requestAccess", t);
            toast(SubI18n.t(SubI18n.CANNOT_OPEN_PERMISSION));
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        changed();
    }

    private void chooseFolder() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            startActivityForResult(i, REQ_TREE);
        } catch (Throwable t) {
            Log.w(TAG, "chooseFolder", t);
            toast(SubI18n.t(SubI18n.NO_FOLDER_PICKER));
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_TREE || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        String path = null;
        try {
            if (EXT_AUTHORITY.equals(uri.getAuthority())) {
                path = SubFontsCore.treeDocIdToPath(DocumentsContract.getTreeDocumentId(uri),
                    Environment.getExternalStorageDirectory().getAbsolutePath());
            }
        } catch (Throwable t) {
            Log.w(TAG, "tree uri " + uri, t);
        }
        Log.i(TAG, "picked tree " + uri + " -> " + path);
        if (path == null) {
            toast(SubI18n.t(SubI18n.NO_FILE_PATH));
            return;
        }
        FontPrefs.setFolder(this, path);
        pathEdit.setText(path);
        changed();
    }

    private void useTypedPath() {
        String p = SubFontsCore.normalizePath(pathEdit.getText() == null ? null : pathEdit.getText().toString());
        if (p == null) {
            toast(SubI18n.t(SubI18n.TYPE_FULL_PATH));
            return;
        }
        FontPrefs.setFolder(this, p);
        pathEdit.setText(p);
        changed();
    }

    private void changed() {
        SubFonts.apply(this);
        refresh();
    }

    // ------------------------------------------------------------------ readout

    private void refresh() {
        try {
            boolean access = hasAccess(this);
            permStatus.setText(access
                ? SubI18n.t(SubI18n.ACCESS_GRANTED)
                : SubI18n.t(SubI18n.ACCESS_NEEDED));
            final String folder = FontPrefs.folder(this);
            final boolean enabled = FontPrefs.isEnabled(this);
            folderText.setText(folder == null ? SubI18n.t(SubI18n.NOT_SET) : folder);
            enabledPill.setText(SubI18n.t(enabled ? SubI18n.ON : SubI18n.OFF));
            enabledPill.setTextColor(enabled ? 0xFF7B5BF5 : 0xFF888888);
            if (folder == null) {
                readout.setText(SubI18n.t(SubI18n.CHOOSE_FOLDER));
                return;
            }
            readout.setText(SubI18n.t(SubI18n.SCANNING));
            final int gen = ++scanGen;
            final boolean acc = access;
            new Thread(new Runnable() {
                @Override
                public void run() {
                    final SubFontsCore.Scan s = SubFontsCore.scan(new File(folder));
                    final boolean active = SubFonts.usableFolder(SubFontActivity.this) != null;
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (gen != scanGen) return;
                            readout.setText(describe(folder, enabled, acc, s, active));
                        }
                    });
                }
            }, "SubFontsScan").start();
        } catch (Throwable t) {
            Log.w(TAG, "refresh", t);
        }
    }

    private static String describe(String folder, boolean enabled, boolean access, SubFontsCore.Scan s, boolean active) {
        StringBuilder b = new StringBuilder();
        b.append(SubI18n.f(SubI18n.PATH, folder)).append('\n');
        if (s.readable) {
            b.append(SubI18n.f(SubI18n.FONT_FILES, s.fonts + (s.capped ? "+" : ""))).append('\n');
        }
        if (!access) {
            b.append(SubI18n.t(SubI18n.NO_PERMISSION)).append('\n');
        }
        if (!s.readable) {
            b.append(SubI18n.t(SubI18n.FOLDER_UNREADABLE)).append('\n');
        } else if (s.fonts == 0) {
            b.append(SubI18n.t(SubI18n.NO_FONT_FILES)).append('\n');
        }
        if (!enabled) b.append(SubI18n.t(SubI18n.OFF_STOCK)).append('\n');
        b.append(active ? SubI18n.t(SubI18n.ACTIVE)
            : SubI18n.t(SubI18n.NOT_ACTIVE));
        return b.toString();
    }

    // ------------------------------------------------------------------ views

    private TextView note(String s) {
        TextView tv = new TextView(this);
        tv.setText(s);
        tv.setTextColor(0xFF888888);
        tv.setTextSize(sumSp);
        tv.setPadding(dip(8), dip(8), dip(8), dip(8));
        return tv;
    }

    private void header(LinearLayout root, String s) {
        TextView tv = new TextView(this);
        tv.setText(s);
        tv.setTextColor(0xFF7B5BF5);
        tv.setTextSize(sumSp);
        tv.setPadding(dip(8), dip(16), dip(8), dip(8));
        root.addView(tv);
    }

    private LinearLayout row(LinearLayout root) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setMinimumHeight(dip(isTv ? 64 : 56));
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dip(16), dip(8), dip(16), dip(8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 0, 0, dip(8));
        r.setLayoutParams(lp);
        r.setBackground(rowBg());
        r.setFocusable(true);
        r.setClickable(true);
        r.setFocusableInTouchMode(false);
        root.addView(r);
        return r;
    }

    private LinearLayout column(LinearLayout r) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        r.addView(c);
        return c;
    }

    private TextView rowTitle(LinearLayout r, String s) {
        TextView tv = new TextView(this);
        tv.setText(s);
        tv.setTextColor(0xFFFFFFFF);
        tv.setTextSize(titleSp);
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        r.addView(tv);
        return tv;
    }

    private TextView text(LinearLayout c, String s, int sp, int color) {
        TextView tv = new TextView(this);
        tv.setText(s);
        tv.setTextColor(color);
        tv.setTextSize(sp);
        c.addView(tv);
        return tv;
    }

    private TextView pill(LinearLayout r, String s, int color) {
        TextView tv = new TextView(this);
        tv.setText(s);
        tv.setTextColor(color);
        tv.setTextSize(titleSp);
        tv.setPadding(dip(16), 0, 0, 0);
        r.addView(tv);
        return tv;
    }

    private Drawable rowBg() {
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(0xFF1A1822);
        normal.setCornerRadius(dip(8));
        GradientDrawable focused = new GradientDrawable();
        focused.setColor(0xFF2B2840);
        focused.setCornerRadius(dip(8));
        focused.setStroke(dip(2), 0xFF7B5BF5);
        StateListDrawable sld = new StateListDrawable();
        sld.addState(new int[] {android.R.attr.state_focused}, focused);
        sld.addState(new int[] {android.R.attr.state_pressed}, focused);
        sld.addState(new int[] {}, normal);
        return sld;
    }

    private int dip(int dp) {
        return (int) (getResources().getDisplayMetrics().density * dp);
    }

    private void toast(String s) {
        try {
            Toast.makeText(this, s, Toast.LENGTH_LONG).show();
        } catch (Throwable ignored) {
        }
    }
}
