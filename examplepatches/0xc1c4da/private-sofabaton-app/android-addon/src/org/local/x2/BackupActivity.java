package org.local.x2;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;
import java.util.ArrayList;
import java.util.List;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

public final class BackupActivity extends Activity {
    private static final int EXPORT = 1, PREVIEW = 2, SAFETY = 3;
    private static final int BACKGROUND = 0xfff2f6fa;
    private static final int INK = 0xff162c40;
    private static final int SECONDARY = 0xff465c6e;
    private static final int BLUE = 0xff00669c;

    private BackupSession session;
    private int request;
    private Uri document;
    private AlertDialog prompt, progress;
    private Button export, preview, apply;
    private TextView status;
    private LinearLayout items, safety;
    private final List<Runnable> bindRows = new ArrayList<>();

    public static void open(Activity activity) {
        if (!FeaturePolicy.allow(activity, "backup")) return;
        if (!new BackupSession().connected()) {
            Toast.makeText(activity, FeaturePolicy.text(activity, "x2_backup_disconnected"),
                    Toast.LENGTH_LONG).show();
            return;
        }
        activity.startActivity(new Intent(activity, BackupActivity.class));
    }

    @Override protected void onCreate(Bundle state) {
        setTheme(android.R.style.Theme_Material_Light_NoActionBar);
        super.onCreate(state);
        FeaturePolicy.init(this);
        Object[] retained = (Object[]) getLastNonConfigurationInstance();
        if (retained != null) {
            session = (BackupSession) retained[0];
            request = (int) retained[1];
            document = (Uri) retained[2];
        } else if (state != null) {
            // A recreated process cannot safely resume a picker result or a merge plan.
            notice("x2_backup_interrupted");
            finish();
            return;
        } else {
            session = new BackupSession();
        }
        if (!running() && !available()) {
            finish();
            return;
        }
        setTitle(text("x2_local_backup"));
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);

        LinearLayout page = column();
        page.setBackgroundColor(BACKGROUND);
        page.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });
        Toolbar toolbar = new Toolbar(this);
        toolbar.setTitle(getTitle());
        toolbar.setTitleTextColor(INK);
        TypedValue up = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.homeAsUpIndicator, up, true);
        toolbar.setNavigationIcon(up.resourceId);
        toolbar.setNavigationContentDescription(text("x2_back"));
        toolbar.setNavigationOnClickListener(view -> onBackPressed());
        page.addView(toolbar, MATCH_PARENT, WRAP_CONTENT);

        ScrollView scroll = new ScrollView(this);
        scroll.setId(android.R.id.list);
        LinearLayout cards = column();
        cards.setPadding(dp(16), dp(4), dp(16), dp(24));
        scroll.addView(cards, MATCH_PARENT, WRAP_CONTENT);
        page.addView(scroll, MATCH_PARENT, MATCH_PARENT);

        LinearLayout scope = card(cards, "x2_backup_scope");
        description(scope, "x2_backup_coverage");
        description(scope, "x2_backup_local");
        export = action(scope, "x2_backup_export", EXPORT);

        LinearLayout restore = card(cards, "x2_backup_merge");
        description(restore, "x2_backup_review");
        preview = action(restore, "x2_backup_open", PREVIEW);
        status = label(16, INK);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        cards.addView(status);
        items = column();
        cards.addView(items, MATCH_PARENT, WRAP_CONTENT);
        safety = card(cards, "x2_backup_safety");
        description(safety, "x2_backup_safety_info");
        apply = action(safety, "x2_backup_destination", SAFETY);
        setContentView(page);
    }

    @Override protected void onStart() {
        super.onStart();
        if (isFinishing()) return;
        session.listen(this::render);
        render();
        if (document != null && prompt == null && !running()) askPassphrase();
    }

    @Override protected void onStop() {
        if (session != null) session.listen(null);
        super.onStop();
    }

    @Override public Object onRetainNonConfigurationInstance() {
        // Only an in-memory session and picker metadata survive rotation, never the views.
        return new Object[] {session, request, document};
    }

    @Override protected void onDestroy() {
        if (prompt != null) prompt.dismiss();
        if (progress != null) progress.dismiss();
        if (session != null && !isChangingConfigurations()) session.close();
        super.onDestroy();
    }

    @Override public void onBackPressed() {
        if (session == null || !running()) super.onBackPressed();
    }

    private boolean running() {
        return session.busy || session.writing;
    }

    private boolean available() {
        if (!FeaturePolicy.allow(this, "backup")) return false;
        if (session.connected()) return true;
        notice("x2_backup_disconnected");
        return false;
    }

    private void pick(int operation) {
        if (request != 0 || running() || (operation == SAFETY && !session.canApply)
                || !available()) return;
        Intent intent = new Intent(operation == PREVIEW
                ? Intent.ACTION_OPEN_DOCUMENT : Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.putExtra(Intent.EXTRA_LOCAL_ONLY, true);
        intent.setType("application/octet-stream");
        if (operation != PREVIEW) {
            intent.putExtra(Intent.EXTRA_TITLE, operation == EXPORT
                    ? "X2.x2backup" : "X2-before-merge.x2backup");
        }
        request = operation;
        render();
        try {
            startActivityForResult(intent, request);
        } catch (ActivityNotFoundException | SecurityException e) {
            clearRequest();
            notice("x2_backup_picker_error");
        }
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        super.onActivityResult(code, result, data);
        if (code != request || request == 0 || document != null || isFinishing()) return;
        Uri uri = data == null ? null : data.getData();
        if (result != RESULT_OK || uri == null || !ContentResolver.SCHEME_CONTENT.equals(uri.getScheme())) {
            clearRequest();
            if (result == RESULT_OK) notice("x2_backup_picker_error");
            return;
        }
        document = uri;
        askPassphrase();
    }

    private void clearRequest() {
        request = 0;
        document = null;
        prompt = null;
        render();
    }

    private void askPassphrase() {
        int operation = request;
        boolean reading = operation == PREVIEW;
        boolean merging = operation == SAFETY;
        if (!reading && !merging && operation != EXPORT) return;
        LinearLayout fields = column();
        fields.setPadding(dp(24), dp(8), dp(24), dp(8));
        fields.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);
        if (merging) description(fields, "x2_backup_confirm");
        description(fields, reading ? "x2_backup_unlock_info" : "x2_backup_password_info");
        EditText first = password(fields, "x2_backup_password");
        EditText repeat = reading ? null : password(fields, "x2_backup_repeat");
        ScrollView scroll = new ScrollView(this);
        scroll.addView(fields, MATCH_PARENT, WRAP_CONTENT);
        prompt = new AlertDialog.Builder(this)
                .setTitle(text(reading ? "x2_backup_open" : merging ? "x2_backup_safety" : "x2_backup_export"))
                .setView(scroll)
                .setNegativeButton(android.R.string.cancel, (dialog, which) -> clearRequest())
                .setOnCancelListener(dialog -> clearRequest())
                .setPositiveButton(text(reading ? "x2_backup_preview" : merging
                        ? "x2_backup_apply" : "x2_backup_export"), null)
                .create();
        prompt.setOnDismissListener(dialog -> {
            first.getText().clear();
            if (repeat != null) repeat.getText().clear();
        });
        prompt.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        prompt.show();
        Button submit = prompt.getButton(AlertDialog.BUTTON_POSITIVE);
        submit.setAllCaps(false);
        submit.setOnClickListener(view -> {
            if (request != operation || document == null || running() || isFinishing()) return;
            if (first.length() == 0) {
                first.requestFocus();
                first.setError(text("x2_backup_required"));
                return;
            }
            if (repeat != null && !TextUtils.equals(first.getText(), repeat.getText())) {
                repeat.requestFocus();
                repeat.setError(text("x2_backup_mismatch"));
                return;
            }
            if ((merging && !session.canApply) || !available()) return;
            Uri uri = document;
            char[] secret = new char[first.length()];
            first.getText().getChars(0, secret.length, secret, 0);
            prompt.dismiss();
            clearRequest();
            // The session owns and clears the array when its asynchronous work finishes.
            ContentResolver resolver = getApplicationContext().getContentResolver();
            if (merging) session.apply(resolver, uri, secret);
            else if (reading) session.preview(resolver, uri, secret);
            else session.exportTo(resolver, uri, secret);
            if (!running()) revealStatus(); // A file or hub check may fail synchronously.
        });
    }

    private EditText password(LinearLayout fields, String name) {
        EditText field = new EditText(this);
        field.setId(View.generateViewId());
        field.setSaveEnabled(false);
        field.setSaveFromParentEnabled(false);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        field.setImeOptions(EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        field.setSingleLine(true);
        field.setMinHeight(dp(48));
        TextView title = label(16, INK);
        title.setText(text(name));
        title.setLabelFor(field.getId());
        fields.addView(title);
        fields.addView(field, MATCH_PARENT, WRAP_CONTENT);
        return field;
    }

    private void render() {
        if (isFinishing() || isDestroyed()) return;
        boolean enabled = !running() && request == 0;
        export.setEnabled(enabled);
        preview.setEnabled(enabled);
        apply.setEnabled(enabled && session.canApply);
        // Dependency checks keep the preview rows. Leave those in place without
        // opening a dialog or scrolling away from the choice being checked.
        if (session.writing || (session.busy && session.rows.isEmpty())) {
            // A modal window also consumes system back gestures on newer Android releases.
            if (progress == null) {
                progress = new AlertDialog.Builder(this)
                        .setTitle(getTitle())
                        .setMessage(session.status)
                        .setCancelable(false)
                        .setNegativeButton(android.R.string.cancel, null)
                        .show();
                progress.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(view -> {
                    view.setEnabled(false);
                    session.cancel();
                });
            } else {
                progress.setMessage(session.status);
            }
            return;
        }
        status.setText(session.status);
        status.setVisibility(TextUtils.isEmpty(session.status) ? View.GONE : View.VISIBLE);
        if (progress != null) {
            progress.dismiss();
            progress = null;
            revealStatus();
        }
        safety.setVisibility(session.rows.isEmpty() ? View.GONE : View.VISIBLE);
        if (bindRows.size() != session.rows.size()) {
            items.removeAllViews();
            bindRows.clear();
            for (int i = 0; i < session.rows.size(); i++) addRow(i);
        }
        for (Runnable bind : bindRows) bind.run();
    }

    private void revealStatus() {
        // Results can otherwise be off-screen after reviewing a long merge plan.
        status.post(() -> status.requestRectangleOnScreen(
                new Rect(0, 0, status.getWidth(), status.getHeight())));
    }

    private void addRow(int index) {
        LinearLayout card = card(items, null);
        TextView title = heading(card);
        TextView detail = label(15, SECONDARY);
        card.addView(detail);
        RadioGroup choices = new RadioGroup(this);
        choices.setOrientation(RadioGroup.VERTICAL);
        card.addView(choices, MATCH_PARENT, WRAP_CONTENT);
        // Reuse controls so a choice or an updated plan does not lose keyboard focus.
        bindRows.add(() -> {
            BackupSession.Row row = session.rows.get(index);
            title.setText(row.title);
            detail.setText(row.detail);
            int count = row.choices == null ? 0 : row.choices.length;
            if (count != choices.getChildCount()) {
                choices.removeAllViews();
                for (int i = 0; i < count; i++) {
                    int option = i;
                    RadioButton button = new RadioButton(this);
                    button.setId(View.generateViewId());
                    button.setSaveEnabled(false);
                    button.setMinHeight(dp(48));
                    button.setTextColor(INK);
                    button.setButtonTintList(ColorStateList.valueOf(BLUE));
                    button.setOnClickListener(view -> {
                        if (request == 0 && !running()) session.choose(index, option);
                    });
                    choices.addView(button, MATCH_PARENT, WRAP_CONTENT);
                }
            }
            for (int i = 0; i < count; i++) {
                RadioButton button = (RadioButton) choices.getChildAt(i);
                button.setText(row.choices[i]);
                button.setContentDescription(row.title + ", " + row.choices[i]);
                button.setEnabled(request == 0 && !running());
            }
            choices.check(row.selected >= 0 && row.selected < count
                    ? choices.getChildAt(row.selected).getId() : View.NO_ID);
        });
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout card(LinearLayout parent, String name) {
        LinearLayout card = column();
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(16));
        card.setBackground(background);
        card.setElevation(dp(1));
        card.setPadding(dp(16), dp(16), dp(16), dp(10));
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        layout.bottomMargin = dp(14);
        parent.addView(card, layout);
        if (name != null) heading(card).setText(text(name));
        return card;
    }

    private TextView heading(LinearLayout card) {
        TextView title = label(18, BLUE);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(title);
        return title;
    }

    private TextView label(int size, int color) {
        TextView view = new TextView(this);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setPadding(0, dp(4), 0, dp(6));
        return view;
    }

    private void description(LinearLayout parent, String name) {
        TextView view = label(14, SECONDARY);
        view.setText(text(name));
        parent.addView(view);
    }

    private Button action(LinearLayout parent, String name, int operation) {
        Button button = new Button(this, null, android.R.attr.borderlessButtonStyle);
        button.setText(text(name));
        button.setAllCaps(false);
        button.setTextColor(new ColorStateList(new int[][] {{android.R.attr.state_enabled}, {}},
                new int[] {BLUE, SECONDARY}));
        button.setMinHeight(dp(48));
        button.setOnClickListener(view -> pick(operation));
        parent.addView(button, MATCH_PARENT, WRAP_CONTENT);
        return button;
    }

    private void notice(String name) {
        Toast.makeText(this, text(name), Toast.LENGTH_LONG).show();
    }

    private String text(String name) {
        return FeaturePolicy.text(this, name);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
