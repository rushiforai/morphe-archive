package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/**
 * List editor page: create a new Twitter list or edit an existing one.
 * Editing an existing list also exposes member management with pagination.
 */
final class ListEditPage implements HarpyPage {

    interface Host {
        void onListEditBack();

        void onListSaved(ListModel list);
    }

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;
    private final String editListId;
    private final boolean editingExisting;

    private ScrollView rootView;
    private LinearLayout content;
    private EditText nameInput;
    private EditText descriptionInput;
    private EditText memberInput;
    private HarpySwitch privateSwitch;
    private TextView saveButton;
    private static final int REQUEST_PICK_LIST_BANNER = 9103;
    private TextView bannerStatusView;
    private TextView setBannerButton;
    private TextView removeBannerButton;
    private boolean bannerBusy;
    private boolean bannerKnown;
    private boolean hasBanner;
    private TextView addMemberButton;
    private LinearLayout membersRows;
    private TextView loadMoreButton;

    private String nameDraft;
    private String descriptionDraft;
    private String memberDraft = "";
    private boolean privateValue;
    private boolean saving;
    private boolean addingMember;
    private boolean removingMember;
    private boolean destroyed;

    private final List<UserModel> members = new ArrayList<>();
    private boolean membersLoading;
    private boolean membersLoadingMore;
    private boolean membersError;
    private String nextMembersCursor = "";
    private int membersRequestGen;

    ListEditPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                 String editListId, String initialName, String initialDescription,
                 boolean initialPrivate) {
        this.activity = activity;
        this.host = host;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.topInsetPx = topInsetPx;
        String trimmedId = editListId != null ? editListId.trim() : "";
        this.editListId = trimmedId;
        this.editingExisting = !trimmedId.isEmpty();
        this.nameDraft = initialName != null ? initialName : "";
        this.descriptionDraft = initialDescription != null ? initialDescription : "";
        this.privateValue = initialPrivate;
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        destroyed = false;
        ScrollView scroll = new ScrollView(activity);
        content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), 0, dp(16), dp(24));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        rootView = scroll;
        buildContent();
        if (editingExisting) {
            loadMembers(null, false);
            loadBannerState();
        }
        return rootView;
    }

    private void buildContent() {
        captureDrafts();
        if (content == null) return;
        content.removeAllViews();

        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        content.addView(topSpacer);
        content.addView(buildHeader());
        content.addView(spacer(12));
        content.addView(buildForm());
        if (editingExisting) {
            content.addView(spacer(24));
            content.addView(buildBannerSection());
            content.addView(spacer(24));
            content.addView(buildMembersSection());
        }
    }

    private void captureDrafts() {
        if (nameInput != null && nameInput.getText() != null) {
            nameDraft = nameInput.getText().toString();
        }
        if (descriptionInput != null && descriptionInput.getText() != null) {
            descriptionDraft = descriptionInput.getText().toString();
        }
        if (memberInput != null && memberInput.getText() != null) {
            memberDraft = memberInput.getText().toString();
        }
    }

    private View buildHeader() {
        FrameLayout header = new FrameLayout(activity);
        header.setMinimumHeight(dp(56));

        ImageView back = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON, dp(20), theme.text);
        back.setPadding(dp(10), dp(10), dp(10), dp(10));
        back.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        HarpyA11y.button(back, HarpyI18n.t("common.back", "back"));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onListEditBack();
            }
        });
        header.addView(back, new FrameLayout.LayoutParams(dp(40), dp(40),
                Gravity.CENTER_VERTICAL | Gravity.START));

        TextView title = new TextView(activity);
        title.setText(editingExisting
                ? HarpyI18n.t("lists.edit", "edit list")
                : HarpyI18n.t("lists.new", "new list"));
        title.setTextSize(20 + theme.fontDelta);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER);
        tp.leftMargin = dp(48);
        tp.rightMargin = dp(48);
        header.addView(title, tp);
        return header;
    }

    private View buildForm() {
        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);

        nameInput = new EditText(activity);
        nameInput.setTextSize(15);
        nameInput.setTypeface(Fonts.openSans(activity, false));
        nameInput.setHint(HarpyI18n.t("lists.name_hint", "list name"));
        nameInput.setSingleLine(true);
        nameInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        nameInput.setImeOptions(EditorInfo.IME_ACTION_NEXT);
        HarpyInputs.styleField(activity, nameInput, theme, 12, false);
        nameInput.setText(nameDraft);
        nameInput.setSelection(nameInput.getText().length());
        form.addView(nameInput, new LinearLayout.LayoutParams(-1, -2));

        descriptionInput = new EditText(activity);
        descriptionInput.setTextSize(15);
        descriptionInput.setTypeface(Fonts.openSans(activity, false));
        descriptionInput.setHint(HarpyI18n.t("lists.description_hint", "description (optional)"));
        descriptionInput.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        descriptionInput.setMinLines(3);
        descriptionInput.setSingleLine(false);
        descriptionInput.setGravity(Gravity.TOP | Gravity.START);
        HarpyInputs.styleField(activity, descriptionInput, theme, 12, false);
        descriptionInput.setText(descriptionDraft);
        descriptionInput.setSelection(descriptionInput.getText().length());
        LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(-1, -2);
        descLp.topMargin = dp(12);
        form.addView(descriptionInput, descLp);

        LinearLayout privateRow = new LinearLayout(activity);
        privateRow.setOrientation(LinearLayout.HORIZONTAL);
        privateRow.setGravity(Gravity.CENTER_VERTICAL);
        privateRow.setPadding(dp(14), dp(10), dp(14), dp(10));
        privateRow.setBackground(HarpyButtons.cardRipple(activity, theme));

        TextView privateLabel = new TextView(activity);
        privateLabel.setText(HarpyI18n.t("lists.private", "private"));
        privateLabel.setTextSize(15);
        privateLabel.setTypeface(Fonts.comfortaaLight(activity));
        privateLabel.setTextColor(theme.text);
        privateRow.addView(privateLabel, new LinearLayout.LayoutParams(0, -2, 1f));

        privateSwitch = new HarpySwitch(activity, theme);
        privateSwitch.setChecked(privateValue);
        privateSwitch.setOnCheckedChangeListener(new HarpySwitch.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(HarpySwitch view, boolean isChecked) {
                privateValue = isChecked;
            }
        });
        privateRow.addView(privateSwitch, new LinearLayout.LayoutParams(-2, -2));
        privateRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (privateSwitch != null) privateSwitch.toggle();
            }
        });
        LinearLayout.LayoutParams privateLp = new LinearLayout.LayoutParams(-1, -2);
        privateLp.topMargin = dp(12);
        form.addView(privateRow, privateLp);

        saveButton = HarpyButtons.elevated(activity, theme, HarpyI18n.t("common.save", "save"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        submitForm();
                    }
                });
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(-1, -2);
        saveLp.topMargin = dp(20);
        form.addView(saveButton, saveLp);
        updateSaveState();
        return form;
    }

    private View buildBannerSection() {
        LinearLayout section = new LinearLayout(activity);
        section.setOrientation(LinearLayout.VERTICAL);

        TextView heading = new TextView(activity);
        heading.setText(HarpyI18n.t("lists.banner", "list banner"));
        heading.setTextSize(18 + theme.fontDelta);
        heading.setTypeface(Fonts.comfortaaLight(activity));
        heading.setTextColor(theme.text);
        section.addView(heading, new LinearLayout.LayoutParams(-1, -2));

        bannerStatusView = new TextView(activity);
        bannerStatusView.setTextSize(14 + theme.fontDelta);
        bannerStatusView.setTypeface(Fonts.openSans(activity, false));
        bannerStatusView.setTextColor(theme.subtext);
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(-1, -2);
        statusLp.topMargin = dp(8);
        section.addView(bannerStatusView, statusLp);

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(-1, -2);
        rowLp.topMargin = dp(8);
        section.addView(row, rowLp);

        setBannerButton = bannerActionButton(
                HarpyI18n.t("lists.set_banner", "set banner"), theme.primary,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        pickBanner();
                    }
                });
        row.addView(setBannerButton);

        removeBannerButton = bannerActionButton(
                HarpyI18n.t("lists.remove_banner", "remove banner"), theme.error,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        removeBanner();
                    }
                });
        LinearLayout.LayoutParams removeLp = new LinearLayout.LayoutParams(-2, -2);
        removeLp.leftMargin = dp(8);
        row.addView(removeBannerButton, removeLp);

        updateBannerButtons();
        return section;
    }

    private TextView bannerActionButton(String label, int color, View.OnClickListener click) {
        TextView button = new TextView(activity);
        button.setText(label);
        button.setTextSize(15);
        button.setTypeface(Fonts.comfortaa(activity, false));
        button.setTextColor(color);
        button.setPadding(dp(12), dp(10), dp(12), dp(10));
        button.setBackground(HarpyButtons.transparentRipple(activity, theme, 12));
        button.setClickable(true);
        button.setOnClickListener(click);
        HarpyA11y.button(button, label);
        return button;
    }

    private void updateBannerButtons() {
        if (bannerStatusView != null) {
            bannerStatusView.setText(bannerBusy
                    ? HarpyI18n.t("lists.banner_updating", "updating banner...")
                    : HarpyI18n.t(hasBanner ? "lists.has_banner" : "lists.no_banner",
                            hasBanner ? "banner set" : "no banner"));
        }
        if (setBannerButton != null) HarpyButtons.setEnabled(setBannerButton, !bannerBusy);
        if (removeBannerButton != null) {
            HarpyButtons.setEnabled(removeBannerButton,
                    !bannerBusy && bannerKnown && hasBanner);
        }
    }

    private void loadBannerState() {
        if (!editingExisting || destroyed || !HarpyBackend.isReady()
                || HarpyBackend.get() == null) {
            return;
        }
        HarpyBackend.get().lists().fetchListById(editListId,
                new BackendTypes.Callback<ListModel>() {
                    @Override
                    public void onSuccess(final ListModel list) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                bannerKnown = true;
                                hasBanner = list != null && list.bannerUrl != null
                                        && !list.bannerUrl.isEmpty();
                                updateBannerButtons();
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        // Unknown state: keep remove disabled until a set succeeds.
                    }
                });
    }

    private void pickBanner() {
        if (bannerBusy || destroyed) return;
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivityForResult(intent, REQUEST_PICK_LIST_BANNER);
        } catch (Throwable ignored) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("lists.banner_pick_failed", "failed to read image"), false);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST_PICK_LIST_BANNER) return;
        if (resultCode != Activity.RESULT_OK || data == null) return;
        final Uri uri = data.getData();
        if (uri == null) return;
        final File dest = new File(activity.getCacheDir(), "f4t_list_banner.jpg");
        new Thread(new Runnable() {
            @Override
            public void run() {
                final boolean ok = copyUriToFile(uri, dest);
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (destroyed) return;
                        if (!ok) {
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t("lists.banner_pick_failed",
                                            "failed to read image"), false);
                            return;
                        }
                        uploadBanner(dest);
                    }
                });
            }
        }).start();
    }

    private boolean copyUriToFile(Uri uri, File dest) {
        InputStream in = null;
        FileOutputStream out = null;
        boolean ok = false;
        try {
            in = activity.getContentResolver().openInputStream(uri);
            if (in == null) return false;
            out = new FileOutputStream(dest);
            byte[] buffer = new byte[8192];
            long total = 0L;
            int read;
            while ((read = in.read(buffer)) != -1) {
                total += read;
                if (total > 5L * 1024L * 1024L) return false;
                out.write(buffer, 0, read);
            }
            out.flush();
            ok = total > 0L && dest.length() > 0L;
        } catch (Throwable ignored) {
            ok = false;
        } finally {
            try {
                if (out != null) out.close();
            } catch (Throwable ignored) {
            }
            try {
                if (in != null) in.close();
            } catch (Throwable ignored) {
            }
        }
        if (!ok && dest.exists()) dest.delete();
        return ok;
    }

    private void uploadBanner(final File file) {
        if (bannerBusy || destroyed || !HarpyBackend.isReady()
                || HarpyBackend.get() == null) {
            return;
        }
        bannerBusy = true;
        updateBannerButtons();
        HarpyBackend.get().compose().uploadMedia(file, "image/jpeg", "tweet_image", "",
                null, new BackendTypes.Callback<BackendTypes.MediaUploadResult>() {
                    @Override
                    public void onSuccess(final BackendTypes.MediaUploadResult result) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                String mediaId = result != null ? result.mediaId : "";
                                if (mediaId == null || mediaId.isEmpty()) {
                                    finishBannerAction(false);
                                    return;
                                }
                                setBanner(mediaId);
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                bannerBusy = false;
                                updateBannerButtons();
                                HarpyToast.show(activity, theme,
                                        errorText(err, HarpyI18n.t("lists.banner_failed",
                                                "failed to update banner")), false);
                            }
                        });
                    }
                });
    }

    private void setBanner(final String mediaId) {
        HarpyBackend.get().lists().setListBanner(editListId, mediaId,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                if (ok != null && ok.booleanValue()) {
                                    bannerBusy = false;
                                    bannerKnown = true;
                                    hasBanner = true;
                                    updateBannerButtons();
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("lists.banner_set",
                                                    "banner updated"), false);
                                } else {
                                    finishBannerAction(false);
                                }
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                bannerBusy = false;
                                updateBannerButtons();
                                HarpyToast.show(activity, theme,
                                        errorText(err, HarpyI18n.t("lists.banner_failed",
                                                "failed to update banner")), false);
                            }
                        });
                    }
                });
    }

    private void removeBanner() {
        if (bannerBusy || destroyed || !editingExisting || !HarpyBackend.isReady()
                || HarpyBackend.get() == null) {
            return;
        }
        bannerBusy = true;
        updateBannerButtons();
        HarpyBackend.get().lists().removeListBanner(editListId,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                if (ok != null && ok.booleanValue()) {
                                    bannerBusy = false;
                                    bannerKnown = true;
                                    hasBanner = false;
                                    updateBannerButtons();
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("lists.banner_removed",
                                                    "banner removed"), false);
                                } else {
                                    finishBannerAction(false);
                                }
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                bannerBusy = false;
                                updateBannerButtons();
                                HarpyToast.show(activity, theme,
                                        errorText(err, HarpyI18n.t("lists.banner_failed",
                                                "failed to update banner")), false);
                            }
                        });
                    }
                });
    }

    private void finishBannerAction(boolean success) {
        bannerBusy = false;
        updateBannerButtons();
        if (!success) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("lists.banner_failed", "failed to update banner"), false);
        }
    }

    private View buildMembersSection() {
        LinearLayout section = new LinearLayout(activity);
        section.setOrientation(LinearLayout.VERTICAL);

        TextView heading = new TextView(activity);
        heading.setText(HarpyI18n.t("lists.members", "members"));
        heading.setTextSize(18 + theme.fontDelta);
        heading.setTypeface(Fonts.comfortaaLight(activity));
        heading.setTextColor(theme.text);
        section.addView(heading, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout inputRow = new LinearLayout(activity);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);
        inputRow.setBackground(outlinedBackground());
        LinearLayout.LayoutParams inputRowLp = new LinearLayout.LayoutParams(-1, -2);
        inputRowLp.topMargin = dp(10);
        section.addView(inputRow, inputRowLp);

        memberInput = new EditText(activity);
        memberInput.setBackground(null);
        memberInput.setPadding(dp(12), dp(10), dp(4), dp(10));
        memberInput.setTextSize(15);
        memberInput.setTypeface(Fonts.openSans(activity, false));
        memberInput.setTextColor(theme.text);
        memberInput.setHint(HarpyI18n.t("lists.add_member_hint", "@handle or screen name"));
        memberInput.setHintTextColor(theme.subtext);
        memberInput.setSingleLine(true);
        memberInput.setInputType(InputType.TYPE_CLASS_TEXT);
        memberInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        memberInput.setText(memberDraft);
        memberInput.setSelection(memberInput.getText().length());
        memberInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE
                        || actionId == EditorInfo.IME_ACTION_GO
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_DOWN)) {
                    addMember();
                    return true;
                }
                return false;
            }
        });
        inputRow.addView(memberInput, new LinearLayout.LayoutParams(0, -2, 1f));

        addMemberButton = new TextView(activity);
        addMemberButton.setTextSize(15);
        addMemberButton.setTypeface(Fonts.comfortaa(activity, false));
        addMemberButton.setTextColor(theme.primary);
        addMemberButton.setPadding(dp(12), dp(10), dp(12), dp(10));
        addMemberButton.setBackground(HarpyButtons.transparentRipple(activity, theme, 12));
        addMemberButton.setClickable(true);
        addMemberButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addMember();
            }
        });
        inputRow.addView(addMemberButton);
        updateAddMemberState();

        membersRows = new LinearLayout(activity);
        membersRows.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams rowsLp = new LinearLayout.LayoutParams(-1, -2);
        rowsLp.topMargin = dp(8);
        section.addView(membersRows, rowsLp);

        loadMoreButton = new TextView(activity);
        loadMoreButton.setTextSize(14);
        loadMoreButton.setTypeface(Fonts.comfortaa(activity, false));
        loadMoreButton.setTextColor(theme.primary);
        loadMoreButton.setGravity(Gravity.CENTER);
        loadMoreButton.setPadding(dp(12), dp(10), dp(12), dp(10));
        loadMoreButton.setBackground(HarpyButtons.transparentRipple(activity, theme, 12));
        loadMoreButton.setClickable(true);
        loadMoreButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!membersLoadingMore && !membersLoading
                        && nextMembersCursor != null && !nextMembersCursor.isEmpty()) {
                    loadMembers(nextMembersCursor, true);
                }
            }
        });
        LinearLayout.LayoutParams moreLp = new LinearLayout.LayoutParams(-1, -2);
        moreLp.topMargin = dp(4);
        section.addView(loadMoreButton, moreLp);

        renderMembers();
        return section;
    }

    private void updateSaveState() {
        if (saveButton == null) return;
        saveButton.setText(saving
                ? HarpyI18n.t("lists.saving", "saving...")
                : HarpyI18n.t("common.save", "save"));
        HarpyButtons.setEnabled(saveButton, !saving);
    }

    private void updateAddMemberState() {
        if (addMemberButton == null) return;
        addMemberButton.setText(addingMember
                ? HarpyI18n.t("lists.adding", "adding...")
                : HarpyI18n.t("common.add", "add"));
        HarpyButtons.setEnabled(addMemberButton, !addingMember);
    }

    private void submitForm() {
        if (saving) return;
        final String name = nameInput != null && nameInput.getText() != null
                ? nameInput.getText().toString().trim() : "";
        final String description = descriptionInput != null && descriptionInput.getText() != null
                ? descriptionInput.getText().toString().trim() : "";
        if (name.isEmpty()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("lists.name_required", "list name is required"), false);
            if (nameInput != null) nameInput.requestFocus();
            return;
        }
        if (!HarpyBackend.isReady() || HarpyBackend.get() == null) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("common.load_failed", "something went wrong"), false);
            return;
        }
        saving = true;
        updateSaveState();
        final boolean isPrivate = privateValue;
        if (!editingExisting) {
            HarpyBackend.get().lists().createList(name, description, isPrivate,
                    new BackendTypes.Callback<ListModel>() {
                        @Override
                        public void onSuccess(final ListModel created) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed) return;
                                    saving = false;
                                    updateSaveState();
                                    ListModel result = created;
                                    if (result == null || result.id == null || result.id.isEmpty()) {
                                        result = buildLocalModel(name, description, isPrivate);
                                        if (created != null && created.id != null) {
                                            result.id = created.id;
                                        }
                                    } else {
                                        if (result.name == null || result.name.trim().isEmpty()) {
                                            result.name = name;
                                        }
                                        if (result.description == null
                                                || result.description.isEmpty()) {
                                            result.description = description;
                                        }
                                        result.isPrivate = isPrivate;
                                        result.isOwned = true;
                                    }
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("lists.created", "list created"), false);
                                    host.onListSaved(result);
                                }
                            });
                        }

                        @Override
                        public void onError(final BackendTypes.Error err) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed) return;
                                    saving = false;
                                    updateSaveState();
                                    HarpyToast.show(activity, theme,
                                            errorText(err, HarpyI18n.t("lists.create_failed",
                                                    "failed to create list")), false);
                                }
                            });
                        }
                    });
            return;
        }
        HarpyBackend.get().lists().updateList(editListId, name, description,
                Boolean.valueOf(isPrivate), new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                if (ok != null && !ok.booleanValue()) {
                                    saving = false;
                                    updateSaveState();
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("lists.save_failed",
                                                    "failed to save list"), false);
                                    return;
                                }
                                fetchUpdatedList(name, description, isPrivate);
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                saving = false;
                                updateSaveState();
                                HarpyToast.show(activity, theme,
                                        errorText(err, HarpyI18n.t("lists.save_failed",
                                                "failed to save list")), false);
                            }
                        });
                    }
                });
    }

    private void fetchUpdatedList(final String name, final String description,
                                  final boolean isPrivate) {
        HarpyBackend.get().lists().fetchListById(editListId,
                new BackendTypes.Callback<ListModel>() {
                    @Override
                    public void onSuccess(final ListModel fetched) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                saving = false;
                                updateSaveState();
                                ListModel result = fetched != null
                                        ? fetched : buildLocalModel(name, description, isPrivate);
                                if (result.name == null || result.name.trim().isEmpty()) {
                                    result.name = name;
                                }
                                if (result.description == null
                                        || result.description.isEmpty()) {
                                    result.description = description;
                                }
                                result.isPrivate = isPrivate;
                                result.isOwned = true;
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("lists.saved", "list saved"), false);
                                host.onListSaved(result);
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                saving = false;
                                updateSaveState();
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("lists.saved", "list saved"), false);
                                host.onListSaved(buildLocalModel(name, description, isPrivate));
                            }
                        });
                    }
                });
    }

    private ListModel buildLocalModel(String name, String description, boolean isPrivate) {
        ListModel model = new ListModel();
        model.id = editListId;
        model.name = name;
        model.description = description;
        model.isPrivate = isPrivate;
        model.isOwned = true;
        UserModel current = HarpyAccount.getCurrentUser();
        if (current != null && current.screenName != null) {
            model.ownerHandle = current.screenName;
        }
        return model;
    }

    private void loadMembers(final String cursor, final boolean append) {
        if (!editingExisting || destroyed) return;
        if (!HarpyBackend.isReady() || HarpyBackend.get() == null) {
            membersLoading = false;
            membersLoadingMore = false;
            if (!append) {
                membersError = true;
                members.clear();
                nextMembersCursor = "";
            }
            renderMembers();
            return;
        }
        if (append && membersLoadingMore) return;
        final int gen = ++membersRequestGen;
        membersError = false;
        if (append) {
            membersLoadingMore = true;
        } else {
            membersLoading = true;
            membersLoadingMore = false;
        }
        renderMembers();
        HarpyBackend.get().lists().fetchListMembers(editListId, append ? cursor : null,
                new BackendTypes.Callback<BackendTypes.PageResult<UserModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<UserModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != membersRequestGen) return;
                                membersLoading = false;
                                membersLoadingMore = false;
                                membersError = false;
                                if (!append) members.clear();
                                if (page != null && page.items != null) {
                                    for (UserModel user : page.items) {
                                        if (user == null) continue;
                                        boolean exists = false;
                                        for (UserModel existing : members) {
                                            if (existing == null) continue;
                                            if (user.id != null && !user.id.isEmpty()
                                                    && user.id.equals(existing.id)) {
                                                exists = true;
                                                break;
                                            }
                                            if (user.screenName != null
                                                    && !user.screenName.isEmpty()
                                                    && user.screenName.equalsIgnoreCase(
                                                            existing.screenName)) {
                                                exists = true;
                                                break;
                                            }
                                        }
                                        if (!exists) members.add(user);
                                    }
                                    nextMembersCursor = page.bottomCursor != null
                                            ? page.bottomCursor : "";
                                } else {
                                    nextMembersCursor = "";
                                }
                                renderMembers();
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != membersRequestGen) return;
                                membersLoading = false;
                                membersLoadingMore = false;
                                if (!append) {
                                    membersError = true;
                                    members.clear();
                                    nextMembersCursor = "";
                                    HarpyToast.show(activity, theme,
                                            errorText(err, HarpyI18n.t("lists.members_load_failed",
                                                    "failed to load members")), false);
                                } else {
                                    nextMembersCursor = "";
                                    HarpyToast.show(activity, theme,
                                            errorText(err, HarpyI18n.t("common.load_failed",
                                                    "something went wrong")), false);
                                }
                                renderMembers();
                            }
                        });
                    }
                });
    }

    private void renderMembers() {
        if (membersRows == null) return;
        membersRows.removeAllViews();
        if (loadMoreButton != null) {
            boolean showMore = !membersLoading
                    && ((nextMembersCursor != null && !nextMembersCursor.isEmpty())
                    || membersLoadingMore);
            loadMoreButton.setVisibility(showMore ? View.VISIBLE : View.GONE);
            loadMoreButton.setText(membersLoadingMore
                    ? HarpyI18n.t("common.loading", "loading...")
                    : HarpyI18n.t("lists.load_more", "load more"));
            HarpyButtons.setEnabled(loadMoreButton, !membersLoadingMore);
        }
        if (membersLoading && members.isEmpty()) {
            HarpySpinner spinner = new HarpySpinner(activity, theme);
            LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(dp(28), dp(28));
            sp.topMargin = dp(16);
            sp.gravity = Gravity.CENTER_HORIZONTAL;
            membersRows.addView(spinner, sp);
            return;
        }
        if (membersError && members.isEmpty()) {
            ErrorRetryView retry = new ErrorRetryView(activity, theme, null, new Runnable() {
                @Override
                public void run() {
                    membersError = false;
                    loadMembers(null, false);
                }
            });
            membersRows.addView(retry, new LinearLayout.LayoutParams(-1, -2));
            return;
        }
        if (members.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setText(HarpyI18n.t("lists.no_members", "no members found"));
            empty.setTextSize(14 + theme.fontDelta);
            empty.setTypeface(Fonts.openSans(activity, false));
            empty.setTextColor(theme.subtext);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(16), dp(16), dp(16), dp(8));
            membersRows.addView(empty, new LinearLayout.LayoutParams(-1, -2));
            return;
        }
        for (int i = 0; i < members.size(); i++) {
            UserModel user = members.get(i);
            if (user == null) continue;
            membersRows.addView(buildMemberRow(user));
        }
    }

    private View buildMemberRow(final UserModel user) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(8), dp(8), dp(8));
        row.setBackground(outlinedBackground());
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(-1, -2);
        rowLp.topMargin = dp(8);
        row.setLayoutParams(rowLp);

        LinearLayout info = new LinearLayout(activity);
        info.setOrientation(LinearLayout.VERTICAL);

        TextView nameView = new TextView(activity);
        String displayName = user.name != null && !user.name.trim().isEmpty()
                ? user.name.trim() : user.screenName;
        nameView.setText(displayName != null ? displayName : "");
        nameView.setTextSize(15);
        nameView.setTypeface(Fonts.comfortaaLight(activity));
        nameView.setTextColor(theme.text);
        nameView.setSingleLine(true);
        nameView.setEllipsize(TextUtils.TruncateAt.END);
        info.addView(nameView, new LinearLayout.LayoutParams(-1, -2));

        String handle = user.screenName != null ? user.screenName.trim() : "";
        if (!handle.isEmpty()) {
            TextView handleView = new TextView(activity);
            handleView.setText("@" + handle);
            handleView.setTextSize(13);
            handleView.setTypeface(Fonts.openSans(activity, false));
            handleView.setTextColor(theme.subtext);
            handleView.setSingleLine(true);
            handleView.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(-1, -2);
            hl.topMargin = dp(2);
            info.addView(handleView, hl);
        }
        row.addView(info, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView remove = new TextView(activity);
        remove.setText(HarpyI18n.t("lists.remove", "remove"));
        remove.setTextSize(14);
        remove.setTypeface(Fonts.comfortaa(activity, false));
        remove.setTextColor(theme.error);
        remove.setPadding(dp(10), dp(6), dp(10), dp(6));
        remove.setBackground(HarpyButtons.transparentRipple(activity, theme, 12));
        remove.setClickable(true);
        remove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                removeMember(user);
            }
        });
        HarpyA11y.button(remove, HarpyI18n.t("lists.remove_member", "remove member"));
        row.addView(remove);
        return row;
    }

    private void addMember() {
        if (addingMember || !editingExisting) return;
        String raw = memberInput != null && memberInput.getText() != null
                ? memberInput.getText().toString().trim() : "";
        if (raw.startsWith("@")) raw = raw.substring(1).trim();
        final String handle = raw;
        if (handle.isEmpty()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("lists.member_required", "enter a handle or name"), false);
            return;
        }
        if (!HarpyBackend.isReady() || HarpyBackend.get() == null) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("common.load_failed", "something went wrong"), false);
            return;
        }
        addingMember = true;
        updateAddMemberState();
        HarpyBackend.get().users().fetchByScreenName(handle,
                new BackendTypes.Callback<UserModel>() {
                    @Override
                    public void onSuccess(final UserModel user) {
                        if (destroyed) return;
                        if (user == null || user.id == null || user.id.isEmpty()) {
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed) return;
                                    addingMember = false;
                                    updateAddMemberState();
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.tf("lists.user_not_found",
                                                    "user @%s not found", handle), false);
                                }
                            });
                            return;
                        }
                        addResolvedMember(user);
                    }

                    @Override
                    public void onError(final BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                addingMember = false;
                                updateAddMemberState();
                                HarpyToast.show(activity, theme,
                                        errorText(err, HarpyI18n.t("lists.user_not_found",
                                                "user not found")), false);
                            }
                        });
                    }
                });
    }

    private void addResolvedMember(final UserModel user) {
        if (!HarpyBackend.isReady() || HarpyBackend.get() == null) {
            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (destroyed) return;
                    addingMember = false;
                    updateAddMemberState();
                }
            });
            return;
        }
        HarpyBackend.get().lists().addListMember(editListId, user.id,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                addingMember = false;
                                updateAddMemberState();
                                if (ok != null && !ok.booleanValue()) {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("lists.member_add_failed",
                                                    "failed to add member"), false);
                                    return;
                                }
                                if (memberInput != null) memberInput.setText("");
                                memberDraft = "";
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("lists.member_added", "member added"), false);
                                loadMembers(null, false);
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                addingMember = false;
                                updateAddMemberState();
                                HarpyToast.show(activity, theme,
                                        errorText(err, HarpyI18n.t("lists.member_add_failed",
                                                "failed to add member")), false);
                            }
                        });
                    }
                });
    }

    private void removeMember(final UserModel user) {
        if (removingMember || user == null) return;
        if (user.id == null || user.id.trim().isEmpty()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("lists.member_remove_failed", "failed to remove member"), false);
            return;
        }
        if (!HarpyBackend.isReady() || HarpyBackend.get() == null) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("common.load_failed", "something went wrong"), false);
            return;
        }
        removingMember = true;
        HarpyBackend.get().lists().removeListMember(editListId, user.id,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                removingMember = false;
                                if (ok != null && !ok.booleanValue()) {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("lists.member_remove_failed",
                                                    "failed to remove member"), false);
                                    return;
                                }
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("lists.member_removed", "member removed"), false);
                                loadMembers(null, false);
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                removingMember = false;
                                HarpyToast.show(activity, theme,
                                        errorText(err, HarpyI18n.t("lists.member_remove_failed",
                                                "failed to remove member")), false);
                            }
                        });
                    }
                });
    }

    private String errorText(BackendTypes.Error err, String fallback) {
        if (err != null && err.message != null && !err.message.trim().isEmpty()) {
            return err.message;
        }
        return fallback;
    }

    private GradientDrawable outlinedBackground() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(0x00000000);
        drawable.setCornerRadius(dp(12));
        drawable.setStroke(dp(1), theme.divider);
        return drawable;
    }

    private View spacer(int dpValue) {
        View view = new View(activity);
        view.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(dpValue)));
        return view;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null) return;
        theme = newTheme;
        if (content == null) return;
        buildContent();
    }

    @Override
    public boolean onBackPressed() {
        host.onListEditBack();
        return true;
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        membersRequestGen++;
    }
}
