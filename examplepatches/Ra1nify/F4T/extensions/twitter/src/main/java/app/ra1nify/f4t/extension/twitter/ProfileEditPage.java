package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.Closeable;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/**
 * Edit profile page: updates display name, bio, location and website, plus
 * avatar / banner uploads and banner removal through the HarpyBackend facade.
 */
final class ProfileEditPage implements HarpyPage {

    interface Host {
        void onProfileEditBack();

        void onProfileUpdated();
    }

    static final int REQUEST_PICK_AVATAR = 9101;
    static final int REQUEST_PICK_BANNER = 9102;

    private static final long MAX_IMAGE_BYTES = 5L * 1024L * 1024L;
    private static final int COPY_OK = 0;
    private static final int COPY_TOO_LARGE = 1;
    private static final int COPY_FAILED = 2;
    private static final ExecutorService COPY_POOL = Executors.newFixedThreadPool(2);

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;

    private ScrollView rootView;
    private LinearLayout content;
    private EditText nameInput;
    private EditText bioInput;
    private EditText locationInput;
    private EditText urlInput;
    private ImageView avatarPreview;
    private ImageView bannerPreview;
    private TextView changePhotoButton;
    private TextView changeBannerButton;
    private TextView removeBannerButton;
    private TextView saveButton;

    private String initialName = "";
    private String initialBio = "";
    private String initialWebsite = "";
    private String initialAvatarUrl = "";
    private String initialBannerUrl = "";
    private String initialHandle = "";

    private File avatarFile;
    private File bannerFile;
    private boolean removeBannerRequested;
    private long previewVersion;
    private boolean saving;
    private boolean destroyed;

    ProfileEditPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.topInsetPx = topInsetPx;
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        destroyed = false;
        loadInitialUser();

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), 0, dp(16), dp(24));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        rootView = scroll;
        buildContent(initialName, initialBio, "", initialWebsite);
        return rootView;
    }

    private void loadInitialUser() {
        UserModel user = HarpyAccount.getCurrentUser();
        if (user == null) return;
        initialName = safe(user.name);
        initialBio = safe(user.bio);
        initialWebsite = safe(user.websiteUrl);
        initialAvatarUrl = safe(user.avatarUrl);
        initialBannerUrl = safe(user.bannerUrl);
        initialHandle = safe(user.screenName);
    }

    private void buildContent(String nameText, String bioText, String locationText,
                              String urlText) {
        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        content.addView(topSpacer);

        content.addView(buildHeader(), topMarginParams(8));

        bannerPreview = new ImageView(activity);
        bannerPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
        bannerPreview.setBackground(roundedBackground(theme.card, 12f));
        applyRoundedClip(bannerPreview, 12f);
        LinearLayout.LayoutParams bannerParams = new LinearLayout.LayoutParams(-1, dp(120));
        bannerParams.topMargin = dp(8);
        content.addView(bannerPreview, bannerParams);

        LinearLayout identityRow = new LinearLayout(activity);
        identityRow.setOrientation(LinearLayout.HORIZONTAL);
        identityRow.setGravity(Gravity.CENTER_VERTICAL);
        avatarPreview = new ImageView(activity);
        avatarPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable avatarBg = new GradientDrawable();
        avatarBg.setShape(GradientDrawable.OVAL);
        avatarBg.setColor(HarpyTheme.withAlpha(theme.accent, 0x33));
        avatarPreview.setBackground(avatarBg);
        applyOvalClip(avatarPreview);
        identityRow.addView(avatarPreview, new LinearLayout.LayoutParams(dp(68), dp(68)));
        if (!initialHandle.isEmpty()) {
            TextView handle = new TextView(activity);
            handle.setText("@" + initialHandle);
            handle.setTextSize(14 + theme.fontDelta);
            handle.setTypeface(Fonts.openSans(activity, false));
            handle.setTextColor(theme.subtext);
            handle.setSingleLine(true);
            handle.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(0, -2, 1f);
            hp.leftMargin = dp(14);
            identityRow.addView(handle, hp);
        }
        LinearLayout.LayoutParams identityParams = new LinearLayout.LayoutParams(-1, -2);
        identityParams.topMargin = dp(12);
        content.addView(identityRow, identityParams);

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(16));
        card.setBackground(roundedBackground(theme.card, 12f));

        nameInput = createInput(nameText, HarpyI18n.t("profile.name_hint", "your display name"),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PERSON_NAME, true);
        addField(card, HarpyI18n.t("profile.name", "Name"), nameInput, 0);

        bioInput = createInput(bioText, HarpyI18n.t("profile.bio_hint", "tell people about yourself"),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                        | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, false);
        bioInput.setMinLines(3);
        bioInput.setGravity(Gravity.TOP | Gravity.START);
        addField(card, HarpyI18n.t("profile.bio", "Bio"), bioInput, 14);

        locationInput = createInput(locationText, HarpyI18n.t("profile.location_hint", "location"),
                InputType.TYPE_CLASS_TEXT, true);
        addField(card, HarpyI18n.t("profile.location", "Location"), locationInput, 14);

        urlInput = createInput(urlText, HarpyI18n.t("profile.website_hint", "https://example.com"),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI, true);
        addField(card, HarpyI18n.t("profile.website", "Website"), urlInput, 14);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
        cardParams.topMargin = dp(16);
        content.addView(card, cardParams);

        LinearLayout pickRow = new LinearLayout(activity);
        pickRow.setOrientation(LinearLayout.HORIZONTAL);
        pickRow.setGravity(Gravity.CENTER_VERTICAL);
        changePhotoButton = HarpyButtons.outlined(activity, theme,
                HarpyI18n.t("profile.change_photo", "Change photo"), theme.primary,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        pickImage(REQUEST_PICK_AVATAR);
                    }
                });
        changeBannerButton = HarpyButtons.outlined(activity, theme,
                HarpyI18n.t("profile.change_banner", "Change banner"), theme.primary,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        pickImage(REQUEST_PICK_BANNER);
                    }
                });
        LinearLayout.LayoutParams photoParams = new LinearLayout.LayoutParams(0, -2, 1f);
        pickRow.addView(changePhotoButton, photoParams);
        LinearLayout.LayoutParams bannerBtnParams = new LinearLayout.LayoutParams(0, -2, 1f);
        bannerBtnParams.leftMargin = dp(8);
        pickRow.addView(changeBannerButton, bannerBtnParams);
        LinearLayout.LayoutParams pickParams = new LinearLayout.LayoutParams(-1, -2);
        pickParams.topMargin = dp(16);
        content.addView(pickRow, pickParams);

        removeBannerButton = HarpyButtons.outlined(activity, theme,
                HarpyI18n.t("profile.remove_banner", "Remove banner"), theme.error,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (saving) return;
                        removeBannerRequested = true;
                        bannerFile = null;
                        previewVersion++;
                        updatePreviews();
                        updateActionButtons();
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("profile.banner_remove_pending",
                                        "banner will be removed when you save"), false);
                    }
                });
        LinearLayout.LayoutParams removeParams = new LinearLayout.LayoutParams(-1, -2);
        removeParams.topMargin = dp(10);
        content.addView(removeBannerButton, removeParams);

        saveButton = HarpyButtons.elevated(activity, theme,
                HarpyI18n.t("profile.save", "Save"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        onSaveClicked();
                    }
                });
        saveButton.setMinHeight(dp(46));
        LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(-1, -2);
        saveParams.topMargin = dp(16);
        content.addView(saveButton, saveParams);

        updatePreviews();
        updateActionButtons();
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        ImageView back = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON,
                dp(20), theme.text);
        back.setPadding(dp(10), dp(10), dp(10), dp(10));
        HarpyA11y.button(back, HarpyI18n.t("common.back", "back"));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideKeyboard();
                host.onProfileEditBack();
            }
        });
        header.addView(back, new LinearLayout.LayoutParams(dp(40), dp(40)));

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("profile.edit_title", "Edit profile"));
        title.setTextSize(20 + theme.fontDelta);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
        tp.leftMargin = dp(4);
        tp.rightMargin = dp(4);
        header.addView(title, tp);

        View endSpacer = new View(activity);
        header.addView(endSpacer, new LinearLayout.LayoutParams(dp(40), 1));
        return header;
    }

    private EditText createInput(String value, String hint, int inputType, boolean singleLine) {
        EditText input = new EditText(activity);
        input.setText(value != null ? value : "");
        input.setHint(hint);
        input.setSingleLine(singleLine);
        input.setInputType(inputType);
        input.setTextSize(15 + theme.fontDelta);
        input.setTypeface(Fonts.openSans(activity, false));
        HarpyInputs.styleField(activity, input, theme, 12, false);
        return input;
    }

    private void addField(LinearLayout parent, String labelText, EditText input, int topMarginDp) {
        TextView label = new TextView(activity);
        label.setText(labelText);
        label.setTextSize(13 + theme.fontDelta);
        label.setTypeface(Fonts.comfortaa(activity, false));
        label.setTextColor(theme.subtext);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(topMarginDp);
        parent.addView(label, lp);

        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1, -2);
        ip.topMargin = dp(6);
        parent.addView(input, ip);
    }

    // ---- previews ----

    private void updatePreviews() {
        if (avatarPreview != null) {
            if (avatarFile != null) {
                ImageLoader.load(filePreviewUrl(avatarFile), avatarPreview, theme);
            } else if (!initialAvatarUrl.isEmpty()) {
                ImageLoader.load(initialAvatarUrl, avatarPreview, theme);
            } else {
                avatarPreview.setTag(null);
                avatarPreview.setImageDrawable(null);
            }
        }
        if (bannerPreview != null) {
            if (bannerFile != null) {
                ImageLoader.load(filePreviewUrl(bannerFile), bannerPreview, theme);
            } else if (!removeBannerRequested && !initialBannerUrl.isEmpty()) {
                ImageLoader.load(initialBannerUrl, bannerPreview, theme);
            } else {
                bannerPreview.setTag(null);
                bannerPreview.setImageDrawable(null);
            }
        }
    }

    private String filePreviewUrl(File file) {
        return "file://" + file.getAbsolutePath() + "?v=" + previewVersion;
    }

    private void updateActionButtons() {
        if (changePhotoButton != null) HarpyButtons.setEnabled(changePhotoButton, !saving);
        if (changeBannerButton != null) HarpyButtons.setEnabled(changeBannerButton, !saving);
        if (removeBannerButton != null) {
            boolean hasBanner = bannerFile != null
                    || (!removeBannerRequested && !initialBannerUrl.isEmpty());
            HarpyButtons.setEnabled(removeBannerButton, !saving && hasBanner);
        }
        if (saveButton != null) {
            HarpyButtons.setEnabled(saveButton, !saving);
            saveButton.setText(saving
                    ? HarpyI18n.t("profile.saving", "Saving...")
                    : HarpyI18n.t("profile.save", "Save"));
        }
    }

    // ---- image picking ----

    private void pickImage(int requestCode) {
        if (saving || destroyed) return;
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivityForResult(intent, requestCode);
        } catch (Throwable ignored) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("profile.no_picker", "no image picker available"), false);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST_PICK_AVATAR && requestCode != REQUEST_PICK_BANNER) return;
        if (resultCode != Activity.RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri == null) return;
        handlePickedImage(requestCode, uri);
    }

    private void handlePickedImage(final int requestCode, final Uri uri) {
        final boolean avatar = requestCode == REQUEST_PICK_AVATAR;
        final File dest;
        try {
            dest = new File(activity.getCacheDir(),
                    avatar ? "f4t_profile_image.jpg" : "f4t_profile_banner.jpg");
        } catch (Throwable t) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("profile.image_read_failed", "failed to read image"), false);
            return;
        }
        COPY_POOL.execute(new Runnable() {
            @Override
            public void run() {
                final int result = copyImageToFile(uri, dest);
                postUi(new Runnable() {
                    @Override
                    public void run() {
                        handleImageCopyResult(avatar, dest, result);
                    }
                });
            }
        });
    }

    private int copyImageToFile(Uri uri, File dest) {
        InputStream in = null;
        FileOutputStream out = null;
        boolean tooLarge = false;
        long total = 0L;
        try {
            in = activity.getContentResolver().openInputStream(uri);
            if (in == null) return COPY_FAILED;
            out = new FileOutputStream(dest);
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                total += read;
                if (total > MAX_IMAGE_BYTES) {
                    tooLarge = true;
                    break;
                }
                out.write(buffer, 0, read);
            }
            out.flush();
        } catch (Throwable ignored) {
            tooLarge = false;
            total = -1L;
        } finally {
            closeQuietly(out);
            closeQuietly(in);
        }
        if (!tooLarge && total > 0L && dest.isFile() && dest.length() > 0L
                && dest.length() <= MAX_IMAGE_BYTES) {
            return COPY_OK;
        }
        try {
            if (dest.exists()) dest.delete();
        } catch (Throwable ignored) {
        }
        return tooLarge ? COPY_TOO_LARGE : COPY_FAILED;
    }

    private void handleImageCopyResult(boolean avatar, File dest, int result) {
        if (result != COPY_OK) {
            HarpyToast.show(activity, theme,
                    result == COPY_TOO_LARGE
                            ? HarpyI18n.t("profile.image_too_large",
                                    "image is too large (max 5 MB)")
                            : HarpyI18n.t("profile.image_read_failed", "failed to read image"),
                    false);
            return;
        }
        if (avatar) {
            avatarFile = dest;
            previewVersion++;
            updatePreviews();
            updateActionButtons();
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("profile.photo_selected", "photo selected"), false);
        } else {
            bannerFile = dest;
            removeBannerRequested = false;
            previewVersion++;
            updatePreviews();
            updateActionButtons();
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("profile.banner_selected", "banner selected"), false);
        }
    }

    // ---- save flow ----

    private void onSaveClicked() {
        if (saving || destroyed) return;
        final String name = nameInput != null ? nameInput.getText().toString().trim() : "";
        if (name.isEmpty()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("profile.name_required", "name cannot be empty"), false);
            if (nameInput != null) nameInput.requestFocus();
            return;
        }
        final String bio = bioInput != null ? bioInput.getText().toString().trim() : "";
        final String location = locationInput != null
                ? locationInput.getText().toString().trim() : "";
        final String url = urlInput != null ? urlInput.getText().toString().trim() : "";
        if (!HarpyBackend.isReady() || HarpyBackend.get() == null) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("profile.backend_unavailable", "backend not available"), false);
            return;
        }
        final File avatarToUpload = avatarFile;
        final File bannerToUpload = bannerFile;
        final boolean removeBanner = removeBannerRequested;
        saving = true;
        updateActionButtons();
        hideKeyboard();
        stepUpdateProfile(name, bio, location, url, avatarToUpload, bannerToUpload, removeBanner);
    }

    private void stepUpdateProfile(final String name, final String bio, final String location,
                                   final String url, final File avatarToUpload,
                                   final File bannerToUpload, final boolean removeBanner) {
        try {
            HarpyBackend.get().users().updateProfile(name, bio, location, url,
                    new BackendTypes.Callback<Boolean>() {
                        @Override
                        public void onSuccess(final Boolean result) {
                            postUi(new Runnable() {
                                @Override
                                public void run() {
                                    if (!saving || destroyed) return;
                                    if (Boolean.FALSE.equals(result)) {
                                        failSave(HarpyI18n.t("profile.save_failed",
                                                "failed to update profile"));
                                        return;
                                    }
                                    stepUpdateAvatar(name, bio, url, avatarToUpload,
                                            bannerToUpload, removeBanner);
                                }
                            });
                        }

                        @Override
                        public void onError(final BackendTypes.Error error) {
                            postUi(new Runnable() {
                                @Override
                                public void run() {
                                    if (!saving || destroyed) return;
                                    failSave(saveErrorText(error));
                                }
                            });
                        }
                    });
        } catch (Throwable t) {
            failSave(errorText(t));
        }
    }

    private void stepUpdateAvatar(final String name, final String bio, final String url,
                                  final File avatarToUpload, final File bannerToUpload,
                                  final boolean removeBanner) {
        if (avatarToUpload == null) {
            stepUpdateBanner(name, bio, url, bannerToUpload, removeBanner);
            return;
        }
        try {
            HarpyBackend.get().users().updateProfileImage(avatarToUpload,
                    new BackendTypes.Callback<Boolean>() {
                        @Override
                        public void onSuccess(final Boolean result) {
                            postUi(new Runnable() {
                                @Override
                                public void run() {
                                    if (!saving || destroyed) return;
                                    if (Boolean.FALSE.equals(result)) {
                                        failSave(HarpyI18n.t("profile.save_failed",
                                                "failed to update profile"));
                                        return;
                                    }
                                    stepUpdateBanner(name, bio, url, bannerToUpload, removeBanner);
                                }
                            });
                        }

                        @Override
                        public void onError(final BackendTypes.Error error) {
                            postUi(new Runnable() {
                                @Override
                                public void run() {
                                    if (!saving || destroyed) return;
                                    failSave(saveErrorText(error));
                                }
                            });
                        }
                    });
        } catch (Throwable t) {
            failSave(errorText(t));
        }
    }

    private void stepUpdateBanner(final String name, final String bio, final String url,
                                  final File bannerToUpload, final boolean removeBanner) {
        if (bannerToUpload != null) {
            try {
                HarpyBackend.get().users().updateProfileBanner(bannerToUpload,
                        new BackendTypes.Callback<Boolean>() {
                            @Override
                            public void onSuccess(final Boolean result) {
                                postUi(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (!saving || destroyed) return;
                                        if (Boolean.FALSE.equals(result)) {
                                            failSave(HarpyI18n.t("profile.save_failed",
                                                    "failed to update profile"));
                                            return;
                                        }
                                        finishSave(name, bio, url, false);
                                    }
                                });
                            }

                            @Override
                            public void onError(final BackendTypes.Error error) {
                                postUi(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (!saving || destroyed) return;
                                        failSave(saveErrorText(error));
                                    }
                                });
                            }
                        });
            } catch (Throwable t) {
                failSave(errorText(t));
            }
            return;
        }
        if (removeBanner) {
            try {
                HarpyBackend.get().users().removeProfileBanner(
                        new BackendTypes.Callback<Boolean>() {
                            @Override
                            public void onSuccess(final Boolean result) {
                                postUi(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (!saving || destroyed) return;
                                        if (Boolean.FALSE.equals(result)) {
                                            failSave(HarpyI18n.t("profile.save_failed",
                                                    "failed to update profile"));
                                            return;
                                        }
                                        finishSave(name, bio, url, true);
                                    }
                                });
                            }

                            @Override
                            public void onError(final BackendTypes.Error error) {
                                postUi(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (!saving || destroyed) return;
                                        failSave(saveErrorText(error));
                                    }
                                });
                            }
                        });
            } catch (Throwable t) {
                failSave(errorText(t));
            }
            return;
        }
        finishSave(name, bio, url, false);
    }

    private void finishSave(String name, String bio, String url, boolean removedBanner) {
        if (destroyed) return;
        saving = false;
        avatarFile = null;
        bannerFile = null;
        removeBannerRequested = false;
        UserModel current = HarpyAccount.getCurrentUser();
        UserModel updated = current != null ? current : new UserModel();
        updated.name = name != null ? name : "";
        updated.bio = bio != null ? bio : "";
        updated.websiteUrl = url != null ? url : "";
        if (removedBanner) updated.bannerUrl = "";
        HarpyAccount.cacheProfile(updated);
        HarpyToast.show(activity, theme,
                HarpyI18n.t("profile.saved", "profile updated"), false);
        host.onProfileUpdated();
    }

    private void failSave(String message) {
        if (destroyed) return;
        saving = false;
        updateActionButtons();
        HarpyToast.show(activity, theme,
                message != null && !message.isEmpty()
                        ? message
                        : HarpyI18n.t("profile.save_failed", "failed to update profile"),
                true);
    }

    private String saveErrorText(BackendTypes.Error error) {
        String detail = error != null && error.message != null ? error.message.trim() : "";
        if (detail.isEmpty()) {
            return HarpyI18n.t("profile.save_failed", "failed to update profile");
        }
        return HarpyI18n.tf("profile.save_failed_detail",
                "failed to update profile: %s", detail);
    }

    private String errorText(Throwable t) {
        String detail = t != null && t.getMessage() != null ? t.getMessage().trim() : "";
        if (detail.isEmpty()) {
            return HarpyI18n.t("profile.save_failed", "failed to update profile");
        }
        return HarpyI18n.tf("profile.save_failed_detail",
                "failed to update profile: %s", detail);
    }

    // ---- helpers ----

    private void postUi(final Runnable action) {
        if (action == null || destroyed) return;
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (!destroyed) action.run();
            }
        });
    }

    private void hideKeyboard() {
        try {
            View focus = activity.getCurrentFocus();
            if (focus == null) return;
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(
                    Activity.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
        } catch (Throwable ignored) {
        }
    }

    private void applyRoundedClip(View view, final float radiusDp) {
        view.setClipToOutline(true);
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View v, Outline outline) {
                if (v == null || outline == null) return;
                int w = Math.max(1, v.getWidth());
                int h = Math.max(1, v.getHeight());
                outline.setRoundRect(0, 0, w, h, dp(radiusDp));
            }
        });
    }

    private void applyOvalClip(View view) {
        view.setClipToOutline(true);
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View v, Outline outline) {
                if (v == null || outline == null) return;
                int w = Math.max(1, v.getWidth());
                int h = Math.max(1, v.getHeight());
                outline.setOval(0, 0, w, h);
            }
        });
    }

    private GradientDrawable roundedBackground(int color, float radiusDp) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(radiusDp));
        return bg;
    }

    private LinearLayout.LayoutParams topMarginParams(int dpValue) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(dpValue);
        return params;
    }

    private void rebuild() {
        if (content == null) return;
        String nameText = nameInput != null ? nameInput.getText().toString() : initialName;
        String bioText = bioInput != null ? bioInput.getText().toString() : initialBio;
        String locationText = locationInput != null
                ? locationInput.getText().toString() : "";
        String urlText = urlInput != null ? urlInput.getText().toString() : initialWebsite;
        int scrollY = rootView != null ? rootView.getScrollY() : 0;
        content.removeAllViews();
        buildContent(nameText, bioText, locationText, urlText);
        if (rootView != null) rootView.scrollTo(0, scrollY);
    }

    private static void closeQuietly(Closeable closeable) {
        if (closeable == null) return;
        try {
            closeable.close();
        } catch (Throwable ignored) {
        }
    }

    private static String safe(String value) {
        return value != null ? value : "";
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }

    // ---- lifecycle ----

    @Override
    public boolean onBackPressed() {
        hideKeyboard();
        host.onProfileEditBack();
        return true;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null) return;
        theme = newTheme;
        if (rootView != null) rebuild();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        saving = false;
    }
}
