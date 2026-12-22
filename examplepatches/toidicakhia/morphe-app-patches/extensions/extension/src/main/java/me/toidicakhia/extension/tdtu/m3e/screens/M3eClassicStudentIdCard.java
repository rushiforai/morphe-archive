package me.toidicakhia.extension.tdtu.m3e.screens;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eNavigationRail;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.StudentProfileData;

/**
 * Classic TDTU physical Student ID card view builder, bundled APK asset bitmap loader,
 * and pure-Java field resolution / avatar visibility policy helpers.
 */
public final class M3eClassicStudentIdCard {

    public static final String ASSET_TDT_LOGO = "flutter_assets/assets/images/logo_only.png";
    public static final String ASSET_UNKNOWN_AVATAR = "flutter_assets/assets/images/unknown_avatar.jpg";

    public static final int CARD_BG = 0xFFFFFFFF;
    public static final int CARD_BORDER = 0xFF5C86D3;
    public static final int HEADER_INDIGO = 0xFF2E0B7A;
    public static final int TITLE_RED = 0xFFEF402D;
    public static final int LABEL_INK = 0xFF111827;
    public static final int VALUE_INK = 0xFF000000;
    public static final int PLACEHOLDER_BG = 0xFFF3F4F6;
    public static final int PLACEHOLDER_STROKE = 0xFFE5E7EB;

    private static final int PLACEHOLDER_TEXT_INK = 0xFF6B7280;
    private static final float CARD_CORNER_RADIUS_DP = 16f;
    private static final float CARD_STROKE_DP = 1.5f;
    private static final int LEFT_COLUMN_WIDTH_DP = 70;
    private static final int LOGO_HEIGHT_DP = 45;
    private static final int PORTRAIT_HEIGHT_DP = 94;
    private static final int BARCODE_HEIGHT_DP = 46;

    private static final Map<String, Bitmap> ASSET_CACHE = new HashMap<>();

    private M3eClassicStudentIdCard() {
    }

    /**
     * Resolved, null-safe display fields for the classic TDTU Student ID card.
     */
    public static final class CardFields {
        public final String fullName;
        public final String dob;
        public final String gender;
        public final String mssv;
        public final String className;
        public final String major;
        public final String faculty;
        public final String barcodeValue;
        public final String initials;

        public CardFields(
                String fullName,
                String dob,
                String gender,
                String mssv,
                String className,
                String major,
                String faculty,
                String barcodeValue,
                String initials
        ) {
            this.fullName = fullName;
            this.dob = dob;
            this.gender = gender;
            this.mssv = mssv;
            this.className = className;
            this.major = major;
            this.faculty = faculty;
            this.barcodeValue = barcodeValue;
            this.initials = initials;
        }
    }

    /**
     * Pure-Java visibility policy for the student avatar inside the Me-tab hero card.
     */
    public static boolean shouldShowHubAvatar(boolean loggedIn, boolean hasBitmap, boolean maskMeAvatar) {
        return loggedIn && hasBitmap && !maskMeAvatar;
    }

    /**
     * Pure-Java visibility policy for the student portrait on the full Student ID card.
     * The Me-tab privacy mask must never hide the photo on the full card.
     */
    public static boolean shouldShowFullCardAvatar(boolean hasBitmap) {
        return hasBitmap;
    }

    /**
     * Resolves profile metadata and fallbacks into non-null display strings ("—" when missing,
     * never literal "null"), with barcodeValue falling back to "TDTU" when MSSV is absent.
     */
    public static CardFields resolveCardFields(
            StudentProfileData profile,
            String fallbackName,
            String fallbackMssv,
            String fallbackInitials
    ) {
        String rawName = profile != null ? cleanValue(profile.fullName) : "";
        if (rawName.isEmpty()) {
            rawName = cleanValue(fallbackName);
        }

        String rawDob = profile != null ? cleanValue(profile.dob) : "";
        String rawGender = profile != null ? cleanValue(profile.gender) : "";

        String rawMssv = profile != null ? cleanValue(profile.mssv) : "";
        if (rawMssv.isEmpty()) {
            rawMssv = cleanValue(fallbackMssv);
        }

        String rawClass = profile != null ? cleanValue(profile.className) : "";
        String rawMajor = profile != null ? cleanValue(profile.major) : "";
        String rawFaculty = profile != null ? cleanValue(profile.faculty) : "";

        String rawInitials = profile != null ? cleanValue(profile.initials) : "";
        if (rawInitials.isEmpty()) {
            rawInitials = cleanValue(fallbackInitials);
        }
        String resolvedInitials = rawInitials.isEmpty() ? "TD" : rawInitials;

        return new CardFields(
                displayOrDash(rawName),
                displayOrDash(rawDob),
                displayOrDash(rawGender),
                displayOrDash(rawMssv),
                displayOrDash(rawClass),
                displayOrDash(rawMajor),
                displayOrDash(rawFaculty),
                !rawMssv.isEmpty() ? rawMssv : "TDTU",
                resolvedInitials
        );
    }

    private static String cleanValue(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || "null".equalsIgnoreCase(trimmed)) {
            return "";
        }
        return trimmed;
    }

    private static String displayOrDash(String cleaned) {
        return cleaned.isEmpty() ? "—" : cleaned;
    }

    /**
     * Loads and caches a bundled APK asset bitmap safely. Returns null on any error.
     */
    public static Bitmap loadBundledAssetBitmap(Context context, String assetPath) {
        if (context == null || assetPath == null || assetPath.isEmpty()) {
            return null;
        }
        synchronized (ASSET_CACHE) {
            Bitmap cached = ASSET_CACHE.get(assetPath);
            if (cached != null && !cached.isRecycled()) {
                return cached;
            }
            try (InputStream is = context.getAssets().open(assetPath)) {
                Bitmap decoded = BitmapFactory.decodeStream(is);
                if (decoded != null && !decoded.isRecycled()) {
                    ASSET_CACHE.put(assetPath, decoded);
                    return decoded;
                }
            } catch (Throwable ignored) {
                return null;
            }
            return null;
        }
    }

    /**
     * Pure-Java computed layout for dual-field metadata rows on the classic Student ID card.
     */
    public static final class DualRowLayout {
        public final boolean stacked;
        public final int leftLabelWidthPx;
        public final int leftValueWidthPx;
        public final int rightLabelWidthPx;
        public final int rightValueWidthPx;

        public DualRowLayout(
                boolean stacked,
                int leftLabelWidthPx,
                int leftValueWidthPx,
                int rightLabelWidthPx,
                int rightValueWidthPx
        ) {
            this.stacked = stacked;
            this.leftLabelWidthPx = leftLabelWidthPx;
            this.leftValueWidthPx = leftValueWidthPx;
            this.rightLabelWidthPx = rightLabelWidthPx;
            this.rightValueWidthPx = rightValueWidthPx;
        }
    }

    /**
     * Pure-Java solver that allocates exact measured column widths for dual-field rows
     * without starving the right column, or flags {@code stacked = true} on genuine overflow.
     */
    public static DualRowLayout computeDualRowLayout(
            int availWidthPx,
            int leftLabelPx,
            int maxLeftValuePx,
            int rightLabelPx,
            int maxRightValuePx,
            int minGapPx
    ) {
        int safeAvail = Math.max(0, availWidthPx);
        int safeLeftLbl = Math.max(0, leftLabelPx);
        int safeLeftVal = Math.max(0, maxLeftValuePx);
        int safeRightLbl = Math.max(0, rightLabelPx);
        int safeRightVal = Math.max(0, maxRightValuePx);
        int safeGap = Math.max(0, minGapPx);
        int required = safeLeftLbl + safeLeftVal + safeGap + safeRightLbl + safeRightVal;
        if (safeAvail > 0 && required <= safeAvail) {
            int slack = safeAvail - required;
            int leftSlack = Math.min(slack / 3, safeGap * 2);
            int rightSlack = slack - leftSlack;
            return new DualRowLayout(
                    false,
                    safeLeftLbl,
                    safeLeftVal + leftSlack,
                    safeRightLbl,
                    safeRightVal + rightSlack
            );
        }
        return new DualRowLayout(true, safeLeftLbl, safeLeftVal, safeRightLbl, safeRightVal);
    }

    /**
     * Pure-Java single-line text size fitter floored to 0.25sp steps and clamped to [minSp, maxSp].
     */
    public static float computeFittingTextSizeSp(
            float measuredAtMaxPx,
            float maxWidthPx,
            float minSp,
            float maxSp
    ) {
        if (measuredAtMaxPx <= 0f || maxWidthPx <= 0f || measuredAtMaxPx <= maxWidthPx) {
            return maxSp;
        }
        float raw = maxSp * (maxWidthPx / measuredAtMaxPx);
        float stepped = (float) Math.floor(raw * 4f) / 4f;
        return Math.max(minSp, Math.min(maxSp, stepped));
    }

    private static int resolveDefaultCardWidthPx(Activity activity) {
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        int railPx = M3eComponents.shouldUseNavigationRail(activity)
                ? M3eComponents.dp(activity, M3eNavigationRail.RAIL_WIDTH_DP)
                : 0;
        return Math.max(0, dm.widthPixels - railPx - M3eComponents.dp(activity, 32));
    }

    /**
     * Builds the classic white, blue-bordered TDTU physical Student ID card using default
     * available width (accounting for adaptive navigation rail) minus horizontal margins (32dp).
     */
    public static LinearLayout buildClassicCard(
            Activity activity,
            CardFields fields,
            Bitmap avatarBitmap,
            View optionalQrSlot
    ) {
        return buildClassicCard(
                activity, fields, avatarBitmap, optionalQrSlot, resolveDefaultCardWidthPx(activity));
    }

    /**
     * Builds the classic white, blue-bordered TDTU physical Student ID card sized for
     * {@code targetCardWidthPx}.
     *
     * @param optionalQrSlot when null, renders the classic Code-128B barcode inline under Khoa;
     *                       when non-null, appends a hairline divider and the provided slot below.
     */
    public static LinearLayout buildClassicCard(
            Activity activity,
            CardFields fields,
            Bitmap avatarBitmap,
            View optionalQrSlot,
            int targetCardWidthPx
    ) {
        CardFields safeFields = fields != null ? fields : resolveCardFields(null, "", "", "");

        int safeCardWidthPx = targetCardWidthPx > 0
                ? targetCardWidthPx
                : resolveDefaultCardWidthPx(activity);
        int hPadPx = M3eComponents.dp(
                activity, safeCardWidthPx <= M3eComponents.dp(activity, 340) ? 8 : 10);
        int vPadPx = M3eComponents.dp(activity, 12);
        int colGapPx = M3eComponents.dp(activity, 8);
        int leftColW = M3eComponents.dp(activity, LEFT_COLUMN_WIDTH_DP);
        int innerWidthPx = Math.max(0, safeCardWidthPx - hPadPx * 2);
        int headerAvailPx = Math.max(0, innerWidthPx - leftColW - colGapPx);
        int detailsAvailPx = Math.max(0, innerWidthPx - leftColW - colGapPx);

        LinearLayout card = M3eComponents.col(activity);
        card.setBackground(M3eShapes.roundedRectWithStroke(
                activity, CARD_BG, CARD_CORNER_RADIUS_DP, CARD_BORDER, CARD_STROKE_DP));
        M3eShapes.clipToRoundedRect(card, CARD_CORNER_RADIUS_DP);
        card.setElevation(M3eComponents.dpF(activity, 4f));
        card.setPadding(hPadPx, vPadPx, hPadPx, vPadPx);

        // Row 1: Classic header row (TDT logo left + 3-line official Vietnamese header right)
        LinearLayout headerRow = M3eComponents.hRow(activity);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        int logoH = M3eComponents.dp(activity, LOGO_HEIGHT_DP);
        Bitmap logoBitmap = loadBundledAssetBitmap(activity, ASSET_TDT_LOGO);
        View logoView;
        if (logoBitmap != null && !logoBitmap.isRecycled()) {
            ImageView iv = new ImageView(activity);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setAdjustViewBounds(true);
            iv.setImageBitmap(logoBitmap);
            iv.setContentDescription("TDTU");
            logoView = iv;
        } else {
            TextView fallbackLogo = new TextView(activity);
            fallbackLogo.setText("TDT");
            fallbackLogo.setTextColor(HEADER_INDIGO);
            fallbackLogo.setTypeface(M3eTypography.typeface(700));
            fallbackLogo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            fallbackLogo.setGravity(Gravity.CENTER);
            fallbackLogo.setIncludeFontPadding(false);
            logoView = fallbackLogo;
        }
        headerRow.addView(logoView, new LinearLayout.LayoutParams(leftColW, logoH));

        LinearLayout headerTextCol = M3eComponents.col(activity);
        headerTextCol.setGravity(Gravity.CENTER_HORIZONTAL);

        int headerSafetyPx = M3eComponents.dp(activity, 2);
        String unionText = "TỔNG LIÊN ĐOÀN LAO ĐỘNG VIỆT NAM";
        float unionSp = computeFittingTextSizeSp(
                measureTextPx(activity, unionText, 11.5f, 400, false, headerSafetyPx),
                headerAvailPx, 7.5f, 11.5f);
        TextView unionTv = makeHeaderLine(activity, unionText, HEADER_INDIGO, 400, unionSp);
        headerTextCol.addView(unionTv, M3eComponents.matchWrap());

        String uniText = "TRƯỜNG ĐẠI HỌC TÔN ĐỨC THẮNG";
        float uniSp = computeFittingTextSizeSp(
                measureTextPx(activity, uniText, 12.5f, 700, false, headerSafetyPx),
                headerAvailPx, 8.0f, 12.5f);
        TextView uniTv = makeHeaderLine(activity, uniText, HEADER_INDIGO, 700, uniSp);
        headerTextCol.addView(uniTv, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, M3eComponents.dp(activity, 1), 0, 0));

        String titleText = "THẺ SINH VIÊN";
        float titleSp = computeFittingTextSizeSp(
                measureTextPx(activity, titleText, 13.0f, 700, false, headerSafetyPx),
                headerAvailPx, 9.0f, 13.0f);
        TextView titleTv = makeHeaderLine(activity, titleText, TITLE_RED, 700, titleSp);
        headerTextCol.addView(titleTv, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, M3eComponents.dp(activity, 2), 0, 0));

        LinearLayout.LayoutParams headerTextLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        headerTextLp.setMarginStart(colGapPx);
        headerRow.addView(headerTextCol, headerTextLp);

        card.addView(headerRow, M3eComponents.matchWrap());

        // Row 2: Classic body row (unmasked rectangular portrait left + 5 metadata rows & barcode right)
        LinearLayout bodyRow = M3eComponents.hRow(activity);
        bodyRow.setGravity(Gravity.TOP);

        int portraitH = M3eComponents.dp(activity, PORTRAIT_HEIGHT_DP);
        View portraitView = buildPortraitView(activity, safeFields, avatarBitmap);
        bodyRow.addView(portraitView, new LinearLayout.LayoutParams(leftColW, portraitH));

        LinearLayout detailsCol = M3eComponents.col(activity);
        int dualGapPx = M3eComponents.dp(activity, 6);
        int lblSafetyPx = M3eComponents.dp(activity, 4);
        int valSafetyPx = M3eComponents.dp(activity, 2);

        float chosenValSp = 9.0f;
        float chosenLblSp = 8.5f;
        DualRowLayout layout = null;
        for (float valSp = 11.5f; valSp >= 9.0f - 1e-3f; valSp -= 0.5f) {
            float lblSp = valSp - 0.5f;
            int leftLabelPx = Math.max(
                    measureTextPx(activity, "Họ và tên:", lblSp, 400, false, lblSafetyPx),
                    measureTextPx(activity, "Ngày sinh:", lblSp, 400, false, lblSafetyPx)
            );
            int maxLeftValPx = Math.max(
                    measureTextPx(activity, safeFields.dob, valSp, 700, true, valSafetyPx),
                    measureTextPx(activity, safeFields.mssv, valSp, 700, true, valSafetyPx)
            );
            int rightLabelPx = Math.max(
                    measureTextPx(activity, "Phái:", lblSp, 400, false, lblSafetyPx),
                    measureTextPx(activity, "Lớp:", lblSp, 400, false, lblSafetyPx)
            );
            int maxRightValPx = Math.max(
                    measureTextPx(activity, safeFields.gender, valSp, 700, false, valSafetyPx),
                    measureTextPx(activity, safeFields.className, valSp, 700, true, valSafetyPx)
            );
            DualRowLayout candidate = computeDualRowLayout(
                    detailsAvailPx, leftLabelPx, maxLeftValPx, rightLabelPx, maxRightValPx, dualGapPx);
            chosenValSp = valSp;
            chosenLblSp = lblSp;
            layout = candidate;
            if (!candidate.stacked) {
                break;
            }
        }

        int labelW = layout.leftLabelWidthPx;
        int rowGap = M3eComponents.dp(activity, 2);

        detailsCol.addView(
                makeSingleFieldRow(activity, "Họ và tên:", safeFields.fullName,
                        labelW, chosenLblSp, chosenValSp, 2, false, true),
                M3eComponents.matchWrap()
        );
        if (!layout.stacked) {
            detailsCol.addView(
                    makeDualFieldRow(
                            activity,
                            "Ngày sinh:", safeFields.dob, true,
                            "Phái:", safeFields.gender, false,
                            layout, dualGapPx, chosenLblSp, chosenValSp
                    ),
                    M3eComponents.marginLp(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            0, rowGap, 0, 0)
            );
            detailsCol.addView(
                    makeDualFieldRow(
                            activity,
                            "MSSV:", safeFields.mssv, true,
                            "Lớp:", safeFields.className, true,
                            layout, dualGapPx, chosenLblSp, chosenValSp
                    ),
                    M3eComponents.marginLp(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            0, rowGap, 0, 0)
            );
        } else {
            detailsCol.addView(
                    makeSingleFieldRow(activity, "Ngày sinh:", safeFields.dob,
                            labelW, chosenLblSp, chosenValSp, 2, true, false),
                    M3eComponents.marginLp(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            0, rowGap, 0, 0)
            );
            detailsCol.addView(
                    makeSingleFieldRow(activity, "Phái:", safeFields.gender,
                            labelW, chosenLblSp, chosenValSp, 2, false, false),
                    M3eComponents.marginLp(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            0, rowGap, 0, 0)
            );
            detailsCol.addView(
                    makeSingleFieldRow(activity, "MSSV:", safeFields.mssv,
                            labelW, chosenLblSp, chosenValSp, 2, true, false),
                    M3eComponents.marginLp(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            0, rowGap, 0, 0)
            );
            detailsCol.addView(
                    makeSingleFieldRow(activity, "Lớp:", safeFields.className,
                            labelW, chosenLblSp, chosenValSp, 2, true, false),
                    M3eComponents.marginLp(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            0, rowGap, 0, 0)
            );
        }
        detailsCol.addView(
                makeSingleFieldRow(activity, "Ngành:", safeFields.major,
                        labelW, chosenLblSp, chosenValSp, 2, false, true),
                M3eComponents.marginLp(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        0, rowGap, 0, 0)
        );
        detailsCol.addView(
                makeSingleFieldRow(activity, "Khoa:", safeFields.faculty,
                        labelW, chosenLblSp, chosenValSp, 2, false, true),
                M3eComponents.marginLp(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        0, rowGap, 0, 0)
        );

        if (optionalQrSlot == null) {
            M3eComponents.ExpressiveBarcodeView barcode = new M3eComponents.ExpressiveBarcodeView(activity);
            barcode.setShowLabel(false);
            barcode.setValue(safeFields.barcodeValue);
            detailsCol.addView(barcode, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, M3eComponents.dp(activity, BARCODE_HEIGHT_DP),
                    0, M3eComponents.dp(activity, 8), 0, 0));
        }

        LinearLayout.LayoutParams detailsLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        detailsLp.setMarginStart(colGapPx);
        bodyRow.addView(detailsCol, detailsLp);

        card.addView(bodyRow, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, M3eComponents.dp(activity, 10), 0, 0));

        if (optionalQrSlot != null) {
            View divider = new View(activity);
            divider.setBackgroundColor(PLACEHOLDER_STROKE);
            card.addView(divider, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, M3eComponents.dp(activity, 1),
                    0, M3eComponents.dp(activity, 14), 0, M3eComponents.dp(activity, 12)));
            card.addView(optionalQrSlot, M3eComponents.matchWrap());
        }

        return card;
    }

    private static View buildPortraitView(Activity activity, CardFields fields, Bitmap avatarBitmap) {
        boolean hasRealPhoto = shouldShowFullCardAvatar(avatarBitmap != null && !avatarBitmap.isRecycled());
        if (hasRealPhoto) {
            ImageView iv = new ImageView(activity);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setBackgroundColor(PLACEHOLDER_BG);
            iv.setImageBitmap(avatarBitmap);
            iv.setContentDescription(fields.fullName);
            return iv;
        }
        Bitmap unknownAvatar = loadBundledAssetBitmap(activity, ASSET_UNKNOWN_AVATAR);
        if (unknownAvatar != null && !unknownAvatar.isRecycled()) {
            ImageView iv = new ImageView(activity);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setBackgroundColor(PLACEHOLDER_BG);
            iv.setImageBitmap(unknownAvatar);
            iv.setContentDescription(fields.fullName);
            return iv;
        }
        TextView placeholder = new TextView(activity);
        placeholder.setBackground(M3eShapes.roundedRectWithStroke(
                activity, PLACEHOLDER_BG, 0f, PLACEHOLDER_STROKE, 1f));
        placeholder.setText(fields.initials);
        placeholder.setTextColor(PLACEHOLDER_TEXT_INK);
        placeholder.setTypeface(M3eTypography.typeface(700));
        placeholder.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        placeholder.setGravity(Gravity.CENTER);
        placeholder.setContentDescription(fields.fullName);
        return placeholder;
    }

    private static int measureTextPx(
            Context ctx,
            String text,
            float sizeSp,
            int weight,
            boolean tabular,
            int safetyPx
    ) {
        if (text == null || text.isEmpty()) {
            return Math.max(0, safetyPx);
        }
        TextPaint paint = new TextPaint();
        paint.setAntiAlias(true);
        paint.setTypeface(M3eTypography.typeface(weight));
        paint.setTextSize(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, sizeSp, ctx.getResources().getDisplayMetrics()));
        if (tabular) {
            paint.setFontFeatureSettings("tnum");
        }
        return (int) Math.ceil(paint.measureText(text)) + Math.max(0, safetyPx);
    }

    private static TextView makeHeaderLine(
            Context ctx,
            String text,
            int color,
            int weight,
            float sizeSp
    ) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTypeface(M3eTypography.typeface(weight));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setMaxLines(1);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setGravity(Gravity.CENTER_HORIZONTAL);
        tv.setIncludeFontPadding(false);
        return tv;
    }

    private static TextView makeLabel(Context ctx, String text, float sizeSp) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(LABEL_INK);
        tv.setTypeface(M3eTypography.typeface(400));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setMaxLines(1);
        tv.setIncludeFontPadding(false);
        return tv;
    }

    private static TextView makeValue(
            Context ctx,
            String text,
            float sizeSp,
            int maxLines,
            boolean tabular,
            boolean allowEllipsize
    ) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(VALUE_INK);
        tv.setTypeface(M3eTypography.typeface(700));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setMaxLines(maxLines);
        tv.setEllipsize(allowEllipsize ? TextUtils.TruncateAt.END : null);
        tv.setIncludeFontPadding(false);
        if (tabular) {
            M3eTypography.applyTabular(tv);
        }
        return tv;
    }

    private static LinearLayout makeSingleFieldRow(
            Context ctx,
            String label,
            String value,
            int labelWidthPx,
            float labelSizeSp,
            float valueSizeSp,
            int valueMaxLines,
            boolean tabular,
            boolean allowEllipsize
    ) {
        LinearLayout row = M3eComponents.hRow(ctx);
        row.setGravity(Gravity.TOP);

        TextView labelTv = makeLabel(ctx, label, labelSizeSp);
        row.addView(labelTv, new LinearLayout.LayoutParams(
                labelWidthPx, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView valueTv = makeValue(ctx, value, valueSizeSp, valueMaxLines, tabular, allowEllipsize);
        LinearLayout.LayoutParams valLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(valueTv, valLp);

        return row;
    }

    private static LinearLayout makeDualFieldRow(
            Context ctx,
            String leftLabel,
            String leftValue,
            boolean leftTabular,
            String rightLabel,
            String rightValue,
            boolean rightTabular,
            DualRowLayout layout,
            int gapPx,
            float labelSizeSp,
            float valueSizeSp
    ) {
        LinearLayout row = M3eComponents.hRow(ctx);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView leftLabelTv = makeLabel(ctx, leftLabel, labelSizeSp);
        row.addView(leftLabelTv, new LinearLayout.LayoutParams(
                layout.leftLabelWidthPx, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView leftValueTv = makeValue(ctx, leftValue, valueSizeSp, 1, leftTabular, false);
        row.addView(leftValueTv, new LinearLayout.LayoutParams(
                layout.leftValueWidthPx, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView rightLabelTv = makeLabel(ctx, rightLabel, labelSizeSp);
        LinearLayout.LayoutParams rightLabelLp = new LinearLayout.LayoutParams(
                layout.rightLabelWidthPx, ViewGroup.LayoutParams.WRAP_CONTENT);
        rightLabelLp.setMarginStart(gapPx);
        row.addView(rightLabelTv, rightLabelLp);

        TextView rightValueTv = makeValue(ctx, rightValue, valueSizeSp, 1, rightTabular, false);
        row.addView(rightValueTv, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        return row;
    }
}
