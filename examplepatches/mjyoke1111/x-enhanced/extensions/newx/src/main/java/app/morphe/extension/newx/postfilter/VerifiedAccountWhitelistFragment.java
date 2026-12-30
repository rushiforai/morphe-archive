package app.morphe.extension.newx.postfilter;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.morphe.extension.crimera.settings.CustomScreenFragment;
import app.morphe.extension.crimera.settings.SettingsUi;
import app.morphe.extension.crimera.ui.ButtonView;
import app.morphe.extension.crimera.ui.DialogView;
import app.morphe.extension.newx.settings.NewXSettingsActivity;
import app.morphe.extension.newx.ui.Theme;
import app.morphe.extension.shared.StringRef;

@SuppressWarnings("deprecation")
public final class VerifiedAccountWhitelistFragment extends CustomScreenFragment {
    private final VerifiedAccountWhitelistStore store = VerifiedAccountWhitelistStore.shared();
    private WhitelistAdapter adapter;
    private TextView emptyState;

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        Context context = requireContext();
        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(SettingsUi.backgroundColor(context));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        root.addView(content, matchParent());

        TextView summary = SettingsUi.summaryText(context);
        summary.setText(StringRef.str("piko_newx_verified_account_whitelist_summary"));
        summary.setPadding(
                Theme.dpToPx(context, 24f),
                Theme.dpToPx(context, 16f),
                Theme.dpToPx(context, 24f),
                Theme.dpToPx(context, 12f)
        );
        content.addView(summary, new LinearLayout.LayoutParams(-1, -2));

        FrameLayout listContainer = new FrameLayout(context);
        content.addView(listContainer, new LinearLayout.LayoutParams(-1, 0, 1f));

        ListView list = new ListView(context);
        list.setDivider(null);
        list.setDividerHeight(0);
        list.setClipToPadding(false);
        list.setPadding(0, Theme.dpToPx(context, 4f), 0, Theme.dpToPx(context, 96f));
        adapter = new WhitelistAdapter(context, this::confirmRemove);
        list.setAdapter(adapter);
        listContainer.addView(list, matchParent());

        emptyState = new TextView(context);
        emptyState.setText(StringRef.str("piko_newx_verified_account_whitelist_empty"));
        emptyState.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        emptyState.setTextColor(Theme.secondaryText(context));
        emptyState.setGravity(Gravity.CENTER);
        int emptyPadding = Theme.dpToPx(context, 32f);
        emptyState.setPadding(emptyPadding, emptyPadding, emptyPadding, emptyPadding);
        listContainer.addView(emptyState, matchParent());

        View addButton = SettingsUi.floatingActionButton(
                context,
                StringRef.str("piko_newx_verified_account_whitelist_add"),
                ignored -> showAccountDialog()
        );
        FrameLayout.LayoutParams addParams = new FrameLayout.LayoutParams(
                Theme.dpToPx(context, 56f),
                Theme.dpToPx(context, 56f)
        );
        addParams.gravity = Gravity.BOTTOM | Gravity.END;
        addParams.setMargins(
                0,
                0,
                Theme.dpToPx(context, 20f),
                Theme.dpToPx(context, 20f)
        );
        root.addView(addButton, addParams);

        refreshAccounts();
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        Activity activity = getActivity();
        if (activity instanceof NewXSettingsActivity settingsActivity) {
            settingsActivity.setPageTitle(StringRef.str("piko_newx_verified_account_whitelist_title"));
        }
        refreshAccounts();
    }

    private void confirmRemove(String account) {
        Context context = requireContext();
        DialogView dialog = new DialogView(context)
                .setTitle(StringRef.str("piko_newx_verified_account_whitelist_remove_title", account))
                .setSubtitle(StringRef.str("piko_newx_verified_account_whitelist_remove_message"));
        dialog.getDialog().setCanceledOnTouchOutside(true);

        ButtonView cancel = new ButtonView(
                context,
                ButtonView.ButtonStyle.TEXT,
                StringRef.str("piko_newx_verified_account_whitelist_cancel")
        );
        cancel.setOnClickListener(ignored -> dialog.dismiss());

        ButtonView remove = new ButtonView(
                context,
                ButtonView.ButtonStyle.TEXT,
                StringRef.str("piko_newx_verified_account_whitelist_remove")
        );
        remove.setTextColor(Theme.error(context));
        remove.setOnClickListener(ignored -> {
            store.remove(account);
            refreshAccounts();
            dialog.dismiss();
        });

        dialog.addButton(cancel).addButton(remove).show();
    }

    private void showAccountDialog() {
        Context context = requireContext();
        LinearLayout form = new LinearLayout(context);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(
                Theme.dpToPx(context, 24f),
                Theme.dpToPx(context, 8f),
                Theme.dpToPx(context, 24f),
                0
        );

        EditText account = SettingsUi.textInput(
                context,
                StringRef.str("piko_newx_verified_account_whitelist_account_hint"),
                InputType.TYPE_CLASS_TEXT
        );
        form.addView(account, new LinearLayout.LayoutParams(-1, -2));

        TextView validation = SettingsUi.summaryText(context);
        validation.setTextColor(Theme.error(context));
        validation.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        validation.setPadding(0, Theme.dpToPx(context, 8f), 0, 0);
        validation.setVisibility(View.GONE);
        form.addView(validation, new LinearLayout.LayoutParams(-1, -2));

        DialogView dialog = new DialogView(context)
                .setTitle(StringRef.str("piko_newx_verified_account_whitelist_add_title"))
                .setScrollableBodyView(form);
        dialog.getDialog().setCanceledOnTouchOutside(true);

        ButtonView cancel = new ButtonView(
                context,
                ButtonView.ButtonStyle.TEXT,
                StringRef.str("piko_newx_verified_account_whitelist_cancel")
        );
        cancel.setOnClickListener(ignored -> dialog.dismiss());

        ButtonView save = new ButtonView(
                context,
                ButtonView.ButtonStyle.TEXT,
                StringRef.str("piko_newx_verified_account_whitelist_save")
        );
        save.setOnClickListener(ignored -> {
            try {
                store.add(account.getText().toString());
                refreshAccounts();
                dialog.dismiss();
            } catch (VerifiedAccountWhitelistStore.ValidationException exception) {
                validation.setText(validationMessage(exception.getError()));
                validation.setVisibility(View.VISIBLE);
            }
        });

        dialog.addButton(cancel).addButton(save).show();
    }

    private CharSequence validationMessage(VerifiedAccountWhitelistStore.ValidationError error) {
        return switch (error) {
            case BLANK_ACCOUNT -> StringRef.str("piko_newx_verified_account_whitelist_error_blank");
            case DUPLICATE_ACCOUNT -> StringRef.str("piko_newx_verified_account_whitelist_error_duplicate");
        };
    }

    private void refreshAccounts() {
        if (adapter == null || emptyState == null) return;
        List<String> accounts = new ArrayList<>(store.snapshot());
        Collections.sort(accounts);
        adapter.submit(accounts);
        emptyState.setVisibility(accounts.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private Context requireContext() {
        Context context = getActivity();
        if (context == null) throw new IllegalStateException("Verified whitelist activity is missing");
        return context;
    }

    private static FrameLayout.LayoutParams matchParent() {
        return new FrameLayout.LayoutParams(-1, -1);
    }

    private static final class WhitelistAdapter extends BaseAdapter {
        interface RemoveListener {
            void onRemove(String account);
        }

        private final Context context;
        private final RemoveListener listener;
        private List<String> accounts = Collections.emptyList();

        WhitelistAdapter(Context context, RemoveListener listener) {
            this.context = context;
            this.listener = listener;
        }

        void submit(List<String> updated) {
            accounts = updated;
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return accounts.size();
        }

        @Override
        public String getItem(int position) {
            return accounts.get(position);
        }

        @Override
        public long getItemId(int position) {
            return accounts.get(position).hashCode();
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            RowHolder holder;
            if (convertView instanceof LinearLayout && convertView.getTag() instanceof RowHolder existing) {
                holder = existing;
            } else {
                holder = createRow();
                convertView = holder.root;
                convertView.setTag(holder);
            }
            String account = getItem(position);
            holder.label.setText(account);
            holder.removeButton.setContentDescription(
                    StringRef.str("piko_newx_verified_account_whitelist_remove_action", account)
            );
            holder.removeButton.setOnClickListener(ignored -> listener.onRemove(account));
            holder.root.setOnLongClickListener(ignored -> {
                listener.onRemove(account);
                return true;
            });
            return convertView;
        }

        private RowHolder createRow() {
            LinearLayout root = new LinearLayout(context);
            root.setOrientation(LinearLayout.HORIZONTAL);
            root.setGravity(Gravity.CENTER_VERTICAL);
            root.setMinimumHeight(Theme.dpToPx(context, 56f));
            root.setPadding(
                    Theme.dpToPx(context, 24f),
                    Theme.dpToPx(context, 8f),
                    Theme.dpToPx(context, 16f),
                    Theme.dpToPx(context, 8f)
            );
            SettingsUi.applyRippleBackground(root);

            TextView label = SettingsUi.titleText(context);
            label.setSingleLine(true);
            label.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, -2, 1f);
            labelParams.setMarginEnd(Theme.dpToPx(context, 12f));
            root.addView(label, labelParams);

            ButtonView remove = new ButtonView(
                    context,
                    ButtonView.ButtonStyle.TEXT,
                    StringRef.str("piko_newx_verified_account_whitelist_remove")
            );
            remove.setTextColor(Theme.error(context));
            remove.setMinimumHeight(Theme.dpToPx(context, 48f));
            root.addView(remove, new LinearLayout.LayoutParams(-2, -2));

            return new RowHolder(root, label, remove);
        }

        private static final class RowHolder {
            final LinearLayout root;
            final TextView label;
            final ButtonView removeButton;

            RowHolder(LinearLayout root, TextView label, ButtonView removeButton) {
                this.root = root;
                this.label = label;
                this.removeButton = removeButton;
            }
        }
    }
}
