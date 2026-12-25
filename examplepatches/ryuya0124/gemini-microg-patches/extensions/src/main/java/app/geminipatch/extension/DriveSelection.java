package app.geminipatch.extension;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.format.Formatter;
import android.view.*;
import android.graphics.Color;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** A private, foreground-only bridge. Resolve the selection under the account Gemini requested. */
public final class DriveSelection extends Activity implements View.OnClickListener {
    private static final String DRIVE = "com.google.android.apps.docs";
    private static final int EXTERNAL = 404;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Deque<DriveCatalog.Item> path = new ArrayDeque<>();
    private final Map<String, DriveCatalog.Item> chosen = new LinkedHashMap<>();
    private final List<DriveCatalog.Item> visible = new ArrayList<>();
    private DriveCatalog catalog;
    private Account account;
    private int section;
    private volatile int generation;
    private String continuation;
    private String search = "";
    private TextView status;
    private TextView attach, more;
    private ImageView up;
    private DriveStyle ui;
    private DriveText words;
    private TextView[] chips;
    private LinearLayout content;
    private ListView list;
    private EditText field;
    private boolean approved;

    public static Intent route(Intent request, String original) {
        if (!DRIVE.equals(original) || !(DRIVE + ".GET_METADATA").equals(request.getAction()))
            return request.setPackage(original);
        return request.setClassName("com.google.android.googlequicksearchbox.morphe", DriveSelection.class.getName());
    }

    public static int availability(Context app) {
        try {
            return app.getPackageManager().getActivityInfo(
                    new android.content.ComponentName(app, DriveSelection.class), 0).enabled ? 4 : 3;
        } catch (PackageManager.NameNotFoundException | RuntimeException e) { return 3; }
    }

    @Override protected void onCreate(Bundle state) {
        ui = new DriveStyle(this);
        words = new DriveText(this);
        setTheme(ui.dark ? android.R.style.Theme_Material_NoActionBar : android.R.style.Theme_Material_Light_NoActionBar);
        super.onCreate(state);
        setResult(RESULT_CANCELED);
        if (!(DRIVE + ".GET_METADATA").equals(getIntent().getAction())) { finish(); return; }
        catalog = new DriveCatalog(getIntent());
        setTitle("Google Drive");
        getWindow().setStatusBarColor(ui.background);
        getWindow().setNavigationBarColor(ui.background);
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController controller = getWindow().getDecorView().getWindowInsetsController();
            int bars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            if (controller != null) controller.setSystemBarsAppearance(ui.dark ? 0 : bars, bars);
        }
        content = ui.column();
        content.setBackgroundColor(ui.background);
        content.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                v.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
                return insets;
            }
        });
        setContentView(content);
        selectAccount();
    }

    private LinearLayout.LayoutParams space(int width, int height, int horizontal, int vertical) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(width, height);
        lp.setMargins(ui.dp(horizontal), ui.dp(vertical), ui.dp(horizontal), ui.dp(vertical));
        return lp;
    }

    private ImageView action(String glyph, String tag, String label) {
        ImageView icon = ui.icon(glyph, ui.secondary, 12);
        icon.setContentDescription(label);
        icon.setBackground(ui.touch(Color.TRANSPARENT, 24, false));
        icon.setTag(tag);
        icon.setOnClickListener(this);
        return icon;
    }

    private void toolbar() {
        LinearLayout header = ui.row();
        header.addView(action("close", "cancel", getString(android.R.string.cancel)), ui.dp(48), ui.dp(48));
        TextView title = ui.text("Google Drive", 22, ui.ink, false);
        title.setPaddingRelative(ui.dp(6), 0, 0, 0);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        content.addView(header, space(-1, ui.dp(56), 6, 2));
    }

    private TextView button(String id, String label, boolean primary) {
        TextView view = ui.text(label, 15, ui.accent, true);
        view.setMinHeight(ui.dp(48));
        ui.button(view, primary ? ui.accent : Color.TRANSPARENT, primary ? ui.onAccent : ui.accent, 26, !primary);
        view.setTag(id);
        view.setOnClickListener(this);
        return view;
    }

    // Never fall back to another account when Gemini asks for a specific identity.
    static Account matchAccount(Account[] accounts, String requested) {
        if (requested == null || requested.isEmpty()) return accounts.length == 1 ? accounts[0] : null;
        for (Account account : accounts) {
            if (requested.equals(account.name)) return account;
        }
        return null;
    }

    private void selectAccount() {
        String requested = getIntent().getStringExtra("accountName");
        Account[] available;
        try { available = AccountManager.get(this).getAccountsByType(MicrogConfig.VENDOR); }
        catch (RuntimeException denied) { available = new Account[0]; }
        account = matchAccount(available, requested);
        toolbar();
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout panel = ui.column();
        panel.setGravity(Gravity.CENTER);
        panel.setPadding(ui.dp(26), ui.dp(16), ui.dp(26), ui.dp(44));
        ImageView cloud = ui.icon("cloud", ui.accent, 17);
        cloud.setBackground(ui.shape(ui.surfaceHigh, 40, false));
        panel.addView(cloud, space(ui.dp(80), ui.dp(80), 0, 10));
        TextView label = ui.text(account == null ? "Gemini · microG" : account.name, account == null ? 23 : 18, ui.ink, true);
        label.setGravity(Gravity.CENTER);
        panel.addView(label, space(-1,-2,0,10));
        TextView body = ui.text(account == null ? words.missing : words.read, 16, ui.secondary, false);
        body.setGravity(Gravity.CENTER);
        body.setLineSpacing(ui.dp(3), 1);
        panel.addView(body, space(-1,-2,0,6));
        panel.addView(new Space(this), -1, ui.dp(18));
        if (account == null) {
            panel.addView(button("cancel", getString(android.R.string.ok), true), space(-1,-2,0,6));
        } else {
            panel.addView(button("browse", words.browse, true), space(-1,-2,0,6));
            if (catalog.allowFiles && stockIntent().resolveActivity(getPackageManager()) != null)
                panel.addView(button("stock", words.stock, false), space(-1,-2,0,6));
        }
        scroll.addView(panel);
        content.addView(scroll, new LinearLayout.LayoutParams(-1,0,1));
    }

    private Intent stockIntent() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT).setPackage(DRIVE)
                .setType("*/*").addCategory(Intent.CATEGORY_OPENABLE)
                .putExtra("accountName", account.name);
        if (catalog.types != null && catalog.types.length > 0)
            intent.putExtra(Intent.EXTRA_MIME_TYPES, catalog.types);
        return intent;
    }

    private void browser() {
        if (approved) return;
        approved = true;
        content.removeAllViews();
        toolbar();
        LinearLayout controls = ui.row();
        controls.setBackground(ui.shape(ui.surfaceHigh, 32, false));
        boolean rtl = content.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        up = action(rtl ? "forward" : "back", "up", getString(android.R.string.cancel));
        controls.addView(up, ui.dp(48), ui.dp(48));
        field = new EditText(this);
        field.setHint(words.search);
        field.setHintTextColor(ui.secondary);
        field.setTextColor(ui.ink);
        field.setTextSize(16);
        field.setSingleLine(true);
        field.setBackground(null);
        field.setPaddingRelative(ui.dp(14), ui.dp(10), 0, ui.dp(10));
        field.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        field.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override public boolean onEditorAction(TextView v, int action, KeyEvent key) {
                if (action != EditorInfo.IME_ACTION_SEARCH) return false;
                find();
                return true;
            }
        });
        controls.addView(field, new LinearLayout.LayoutParams(0,-2,1));
        controls.addView(action("search", "find", words.search), ui.dp(48), ui.dp(48));
        controls.setPadding(ui.dp(4), ui.dp(2), ui.dp(4), ui.dp(2));
        content.addView(controls, space(-1,-2,16,4));

        HorizontalScrollView rail = new HorizontalScrollView(this);
        rail.setHorizontalScrollBarEnabled(false);
        LinearLayout tabs = ui.row();
        tabs.setPadding(ui.dp(12),0,ui.dp(12),0);
        String[] labels = {words.recent, words.root, words.shared, words.stars};
        chips = new TextView[labels.length];
        for (int i = 0; i < labels.length; i++) {
            chips[i] = button(Integer.toString(i), labels[i], false);
            chips[i].setTextSize(14);
            chips[i].setMinHeight(ui.dp(36));
            tabs.addView(chips[i], space(-2,-2,3,8));
        }
        rail.addView(tabs);
        content.addView(rail);
        status = ui.text("", 14, ui.secondary, true);
        content.addView(status, space(-1,-2,20,10));
        list = new ListView(this);
        list.setDivider(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        list.setDividerHeight(ui.dp(3));
        list.setSelector(android.R.color.transparent);
        list.setAdapter(new BaseAdapter() {
            @Override public int getCount() { return visible.size(); }
            @Override public DriveCatalog.Item getItem(int i) { return visible.get(i); }
            @Override public long getItemId(int i) { return i; }
            @Override public View getView(int i, View old, ViewGroup parent) {
                DriveCatalog.Item file = getItem(i);
                String detail = "";
                if (!file.modified.isEmpty()) {
                    try {
                        long time = java.time.Instant.parse(file.modified).toEpochMilli();
                        detail = android.text.format.DateFormat.getDateFormat(DriveSelection.this).format(new Date(time));
                    } catch (java.time.DateTimeException ignored) {}
                }
                if (file.size >= 0) detail += (detail.isEmpty() ? "" : "  ·  ") + Formatter.formatFileSize(DriveSelection.this, file.size);
                return ui.item(file, detail, chosen.containsKey(file.id));
            }
        });
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override public void onItemClick(AdapterView<?> p, View row, int index, long id) {
                DriveCatalog.Item item = visible.get(index);
                if (DriveCatalog.LINK.equals(item.type)) load(false, item);
                else open(item);
            }
        });
        list.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override public boolean onItemLongClick(AdapterView<?> p, View row, int index, long id) {
                toggle(visible.get(index));
                return true;
            }
        });
        LinearLayout.LayoutParams area = space(-1, 0, 12, 0);
        area.weight = 1;
        content.addView(list, area);
        LinearLayout footer = ui.row();
        more = button("more", words.more, false);
        attach = button("attach", "", true);
        footer.addView(more, new LinearLayout.LayoutParams(0,-2,1));
        footer.addView(new Space(this), new LinearLayout.LayoutParams(0,0,0.12f));
        footer.addView(attach, new LinearLayout.LayoutParams(0,-2,1));
        content.addView(footer, space(-1,-2,16,14));
        refresh();
    }

    private void find() {
        search = field.getText().toString().trim();
        getSystemService(android.view.inputmethod.InputMethodManager.class).hideSoftInputFromWindow(field.getWindowToken(), 0);
        load(false, null);
    }

    @Override public void onClick(View view) {
        String key = (String) view.getTag();
        switch (key) {
            case "cancel": finish(); return;
            case "stock":
                try { startActivityForResult(stockIntent(), EXTERNAL); return; }
                catch (RuntimeException unavailable) { browser(); break; }
            case "browse": browser(); break;
            case "more": load(true, null); return;
            case "attach": confirm(); return;
            case "up": onBackPressed(); return;
            case "find": find(); return;
            default:
                section = Integer.parseInt(key);
                path.clear();
                search = "";
        }
        field.setText(search);
        load(false, null);
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        super.onActivityResult(code, result, data);
        if (code != EXTERNAL || result != RESULT_OK || data == null || account == null) return;
        Uri file = data.getData();
        if (file == null || !"content".equals(file.getScheme())) return;
        // A Drive content URI is not a Drive file ID. Use its display name only as a search hint.
        worker.execute(new Runnable() {
            @Override public void run() {
                String hint = "";
                try (Cursor c = getContentResolver().query(file, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
                    if (c != null && c.moveToFirst() && c.getString(0) != null) hint = c.getString(0);
                } catch (RuntimeException ignored) {}
                final String text = hint.replaceFirst("(?i)[.](docx|xlsx|pptx)$", "");
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (isDestroyed() || isFinishing()) return;
                        browser();
                        search = text;
                        field.setText(search);
                        load(false, null);
                    }
                });
            }
        });
    }

    private void open(DriveCatalog.Item item) {
        if (!item.directory()) { toggle(item); return; }
        path.push(item);
        field.setText("");
        search = "";
        load(false, null);
    }

    private void toggle(DriveCatalog.Item item) {
        if (!catalog.accepts(item)) return;
        if (chosen.remove(item.id) == null) {
            if (!catalog.multiple) chosen.clear();
            chosen.put(item.id, item);
        }
        refresh();
    }

    private void refresh() {
        ((BaseAdapter) list.getAdapter()).notifyDataSetChanged();
        for (int i = 0; i < chips.length; i++) {
            boolean active = section == i;
            chips[i].setSelected(active);
            ui.button(chips[i], active ? ui.selected : Color.TRANSPARENT,
                    active ? ui.tint : ui.secondary, 12, !active);
            chips[i].setPadding(ui.dp(9), ui.dp(6), ui.dp(9), ui.dp(6));
        }
        up.setVisibility(path.isEmpty() ? View.GONE : View.VISIBLE);
        more.setVisibility(continuation == null ? View.INVISIBLE : View.VISIBLE);
        attach.setText(words.attach + (chosen.isEmpty() ? "" : " (" + chosen.size() + ")"));
        attach.setEnabled(!chosen.isEmpty());
        ui.button(attach, chosen.isEmpty() ? ui.surfaceHigh : ui.accent,
                chosen.isEmpty() ? ui.secondary : ui.onAccent, 28, false);
    }

    private void confirm() {
        StringBuilder titles = new StringBuilder(account.name);
        for (DriveCatalog.Item f : chosen.values()) titles.append("\n• ").append(f.title);
        android.app.Dialog confirm = new android.app.Dialog(this);
        confirm.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout panel = ui.column();
        panel.setPadding(ui.dp(24),ui.dp(24),ui.dp(24),ui.dp(16));
        panel.setBackground(ui.shape(ui.surface, 28, false));
        panel.addView(ui.text(words.attach, 23, ui.ink, false));
        ScrollView preview = new ScrollView(this) {
            @Override protected void onMeasure(int width, int height) {
                int limit = getResources().getDisplayMetrics().heightPixels / 3;
                super.onMeasure(width, MeasureSpec.makeMeasureSpec(limit, MeasureSpec.AT_MOST));
            }
        };
        TextView values = ui.text(titles.toString(),15,ui.secondary,false);
        preview.addView(values);
        panel.addView(preview, space(-1,-2,0,18));
        TextView accept = button("confirm", words.attach, true);
        accept.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                confirm.dismiss();
                setResult(RESULT_OK, catalog.result(chosen.values()));
                finish();
            }
        });
        panel.addView(accept, space(-1,-2,0,4));
        TextView cancel = button("dismiss", getString(android.R.string.cancel), false);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { confirm.dismiss(); }
        });
        panel.addView(cancel, space(-1,-2,0,4));
        confirm.setContentView(panel);
        confirm.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        confirm.show();
        confirm.getWindow().setLayout((int) (getResources().getDisplayMetrics().widthPixels * .88f), -2);
    }

    private String authorize(AccountManager manager, int ticket) throws Exception {
        if (ticket != generation || Thread.currentThread().isInterrupted()) throw new InterruptedException();
        Bundle auth = manager.getAuthToken(account, DriveAccess.SCOPE, null, this, null, null)
                .getResult(45, java.util.concurrent.TimeUnit.SECONDS);
        if (ticket != generation || Thread.currentThread().isInterrupted()) throw new InterruptedException();
        String identity = auth.getString(AccountManager.KEY_ACCOUNT_NAME);
        String type = auth.getString(AccountManager.KEY_ACCOUNT_TYPE);
        if ((identity != null && !account.name.equals(identity)) || (type != null && !account.type.equals(type)))
            throw new SecurityException("Unexpected Drive account");
        String token = auth.getString(AccountManager.KEY_AUTHTOKEN);
        if (token == null || token.isEmpty()) throw new android.accounts.AuthenticatorException();
        return token;
    }

    private void load(boolean append, DriveCatalog.Item link) {
        final int ticket = ++generation;
        final int tab = section;
        final String folder = path.isEmpty() ? "" : path.peek().id;
        final String keyword = search;
        final String next = append ? continuation : null;
        if (!append && link == null) {
            visible.clear();
            continuation = null;
            refresh();
        }
        status.setText(words.loading);
        more.setEnabled(false);
        worker.execute(new Runnable() {
            @Override public void run() {
                if (ticket != generation || Thread.currentThread().isInterrupted()) return;
                DriveCatalog.Page data = null;
                DriveCatalog.Item target = null;
                try {
                    final AccountManager manager = AccountManager.get(DriveSelection.this);
                    Callable<String> grant = new Callable<String>() {
                        @Override public String call() throws Exception { return authorize(manager, ticket); }
                    };
                    Consumer<String> discard = new Consumer<String>() {
                        @Override public void accept(String token) { manager.invalidateAuthToken(account.type, token); }
                    };
                    if (link == null) {
                        data = DriveAccess.read(grant, discard, new DriveAccess.Request<DriveCatalog.Page>() {
                            @Override public DriveCatalog.Page execute(String token) throws Exception {
                                return DriveCatalog.list(token, tab, folder, keyword, next);
                            }
                        });
                    } else {
                        target = DriveAccess.read(grant, discard, new DriveAccess.Request<DriveCatalog.Item>() {
                            @Override public DriveCatalog.Item execute(String token) throws Exception {
                                return DriveCatalog.follow(token, link);
                            }
                        });
                    }
                } catch (DriveAccess.HttpError failure) {
                    android.util.Log.w("GeminiDrive", "Metadata HTTP " + failure.status);
                } catch (InterruptedException stopped) {
                    return;
                } catch (android.accounts.OperationCanceledException cancelled) {
                    // Do not retry a declined or timed-out permission request.
                } catch (Exception unavailable) {
                    // Exception messages may contain account, file, or network data.
                    android.util.Log.w("GeminiDrive", "Drive unavailable (" + unavailable.getClass().getSimpleName() + ")");
                }
                final DriveCatalog.Page page = data;
                final DriveCatalog.Item resolved = target;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (ticket != generation || isDestroyed() || isFinishing()) return;
                        more.setEnabled(true);
                        if (resolved != null && (resolved.directory() || catalog.accepts(resolved))) {
                            status.setText(resolved.title);
                            open(resolved);
                            return;
                        }
                        if (page == null) {
                            status.setText(words.error);
                            return;
                        }
                        for (DriveCatalog.Item row : page.items)
                            if (row.directory() || DriveCatalog.LINK.equals(row.type) || catalog.accepts(row)) visible.add(row);
                        continuation = page.more;
                        String caption = path.isEmpty() ? account.name : path.peek().title;
                        if (visible.isEmpty()) caption += " · " + words.empty;
                        if (catalog.allowFolders) caption += " · " + words.hold;
                        status.setText(caption);
                        refresh();
                    }
                });
            }
        });
    }

    @Override public void onBackPressed() {
        if (path.isEmpty()) { super.onBackPressed(); return; }
        path.pop();
        search = "";
        field.setText("");
        load(false, null);
    }

    @Override protected void onDestroy() {
        generation++;
        worker.shutdownNow();
        super.onDestroy();
    }
}
