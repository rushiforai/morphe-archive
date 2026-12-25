package me.toidicakhia.extension.tdtu.m3e.screens;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.InputStream;
import java.util.List;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.qr.M3eBarhopperDecoder;

/** Gallery decode flow and the permission and error cards. */
final class M3eQrScannerCards {
    private final M3eQrScannerScreen self;

    M3eQrScannerCards(M3eQrScannerScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Gallery Decode
    // -------------------------------------------------------------------------

    static Bitmap decodeDownsampledBitmap(Context ctx, Uri uri, int maxDimPx) {
        if (ctx == null || uri == null) {
            return null;
        }
        ContentResolver resolver = ctx.getContentResolver();
        if (resolver == null) {
            return null;
        }
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        InputStream metaStream = null;
        try {
            metaStream = resolver.openInputStream(uri);
            if (metaStream == null) {
                return null;
            }
            BitmapFactory.decodeStream(metaStream, null, bounds);
        } catch (Throwable ignored) {
            return null;
        } finally {
            closeQuietly(metaStream);
        }

        int srcW = bounds.outWidth;
        int srcH = bounds.outHeight;
        if (srcW <= 0 || srcH <= 0) {
            return null;
        }

        int sampleSize = 1;
        while ((srcW / sampleSize) > maxDimPx * 2 || (srcH / sampleSize) > maxDimPx * 2) {
            sampleSize *= 2;
        }

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sampleSize;
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        InputStream dataStream = null;
        Bitmap decoded = null;
        try {
            dataStream = resolver.openInputStream(uri);
            if (dataStream == null) {
                return null;
            }
            decoded = BitmapFactory.decodeStream(dataStream, null, opts);
        } catch (Throwable ignored) {
            return null;
        } finally {
            closeQuietly(dataStream);
        }

        if (decoded == null) {
            return null;
        }
        int w = decoded.getWidth();
        int h = decoded.getHeight();
        int maxSide = Math.max(w, h);
        if (maxSide > maxDimPx && w > 0 && h > 0) {
            float scale = (float) maxDimPx / maxSide;
            int nw = Math.max(1, Math.round(w * scale));
            int nh = Math.max(1, Math.round(h * scale));
            try {
                Bitmap scaled = Bitmap.createScaledBitmap(decoded, nw, nh, true);
                if (scaled != decoded) {
                    decoded.recycle();
                }
                return scaled;
            } catch (Throwable ignored) {
                return decoded;
            }
        }
        return decoded;
    }

    private static void closeQuietly(InputStream in) {
        if (in != null) {
            try {
                in.close();
            } catch (Throwable ignored) {
            }
        }
    }

    static String firstDecodedValue(List<M3eBarhopperDecoder.DecodedCode> codes) {
        if (codes == null || codes.isEmpty()) {
            return "";
        }
        for (M3eBarhopperDecoder.DecodedCode code : codes) {
            if (code == null) {
                continue;
            }
            if (code.rawValue != null && !code.rawValue.trim().isEmpty()) {
                return code.rawValue.trim();
            }
            if (code.displayValue != null && !code.displayValue.trim().isEmpty()) {
                return code.displayValue.trim();
            }
        }
        return "";
    }

    // -------------------------------------------------------------------------
    // Permission & Error Cards
    // -------------------------------------------------------------------------

    private boolean isCameraPermissionPermanentlyDenied() {
        if (!self.permissionDeniedOnce || self.activity == null) {
            return false;
        }
        try {
            return !self.activity.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void openAppSettings() {
        try {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(Uri.fromParts("package", self.activity.getPackageName(), null));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            self.activity.startActivity(intent);
        } catch (Throwable ignored) {
            self.uiHelpers.showToast(TdtuM3eStrings.get("error_generic"));
        }
    }

    void showPermissionCard() {
        self.permissionCardShown = true;
        self.cameraErrorShown = false;
        self.overlayView.stopSweep();
        self.overlayView.setVisibility(View.GONE);
        self.guidelinePill.setVisibility(View.GONE);
        self.textureView.setVisibility(View.INVISIBLE);
        self.uiHelpers.setTorchButtonVisible(false);

        final boolean permanentlyDenied = isCameraPermissionPermanentlyDenied();
        LinearLayout card = buildCenteredStateCard(
                M3eShapes.ShapeType.COOKIE_7,
                self.scheme.primaryContainer,
                M3eIcons.get(self.activity, M3eIcons.Icon.SHIELD, 28f, self.scheme.onPrimaryContainer),
                TdtuM3eStrings.get("qr_scanner_perm_title"),
                TdtuM3eStrings.get(permanentlyDenied ? "qr_perm_permanent_msg" : "qr_scanner_perm_sub"),
                TdtuM3eStrings.get(permanentlyDenied ? "qr_perm_settings_cta" : "qr_scanner_perm_grant"),
                self.scheme.primary,
                self.scheme.onPrimary,
                v -> {
                    if (permanentlyDenied) {
                        openAppSettings();
                    } else if (self.bridge != null) {
                        self.bridge.onRequestCameraPermission();
                    }
                }
        );
        mountStateCard(card);
    }

    void showCameraErrorCard() {
        self.permissionCardShown = false;
        self.cameraErrorShown = true;
        self.overlayView.stopSweep();
        self.overlayView.setVisibility(View.GONE);
        self.guidelinePill.setVisibility(View.GONE);
        self.textureView.setVisibility(View.INVISIBLE);
        self.uiHelpers.setTorchButtonVisible(false);

        LinearLayout card = buildCenteredStateCard(
                M3eShapes.ShapeType.ARCH,
                self.scheme.errorContainer,
                M3eIcons.get(self.activity, M3eIcons.Icon.ERROR, 28f, self.scheme.onErrorContainer),
                TdtuM3eStrings.get("qr_scanner_camera_error"),
                TdtuM3eStrings.get("qr_scanner_camera_error_sub"),
                TdtuM3eStrings.get("retry"),
                self.scheme.primary,
                self.scheme.onPrimary,
                v -> {
                    self.cameraErrorShown = false;
                    hideStateCard();
                    self.syncCameraAndState();
                }
        );
        mountStateCard(card);
    }

    private LinearLayout buildCenteredStateCard(
            M3eShapes.ShapeType shapeType,
            int badgeBg,
            Drawable badgeIcon,
            String title,
            String subtitle,
            String ctaLabel,
            int ctaBg,
            int ctaFg,
            View.OnClickListener ctaClick
    ) {
        LinearLayout card = M3eComponents.col(self.activity);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = M3eComponents.dp(self.activity, 24);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(M3eShapes.roundedRectWithStroke(
                self.activity, self.scheme.surfaceContainerHigh, 28f, self.scheme.outlineVariant, 0.75f));

        M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(self.activity, shapeType, badgeBg);
        badge.setIcon(badgeIcon, 0.46f);
        card.addView(badge, new LinearLayout.LayoutParams(
                M3eComponents.dp(self.activity, 64), M3eComponents.dp(self.activity, 64)));

        TextView tvTitle = M3eTypography.text(self.activity, title, M3eTypography.Role.TITLE_LARGE, self.scheme.onSurface);
        tvTitle.setGravity(Gravity.CENTER);
        card.addView(tvTitle, M3eComponents.marginLp(
                M3eQrScannerScreen.MATCH, M3eQrScannerScreen.WRAP, 0, M3eComponents.dp(self.activity, 16), 0, 0));

        TextView tvSub = M3eTypography.text(self.activity, subtitle, M3eTypography.Role.BODY_MEDIUM, self.scheme.onSurfaceVariant);
        tvSub.setGravity(Gravity.CENTER);
        card.addView(tvSub, M3eComponents.marginLp(
                M3eQrScannerScreen.MATCH, M3eQrScannerScreen.WRAP, 0, M3eComponents.dp(self.activity, 8), 0, M3eComponents.dp(self.activity, 20)));

        TextView btn = M3eScreenKit.createPillButton(self.activity, ctaLabel, ctaBg, ctaFg, ctaClick);
        card.addView(btn, new LinearLayout.LayoutParams(M3eQrScannerScreen.WRAP, M3eQrScannerScreen.WRAP));
        return card;
    }

    private void mountStateCard(View card) {
        self.stateContainer.removeAllViews();
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(M3eQrScannerScreen.MATCH, M3eQrScannerScreen.WRAP, Gravity.CENTER);
        int side = M3eComponents.dp(self.activity, 24);
        lp.setMargins(
                side,
                self.topInsetPx + M3eComponents.dp(self.activity, 72),
                side,
                self.bottomInsetPx + M3eComponents.dp(self.activity, 108)
        );
        self.stateContainer.addView(card, lp);
        self.stateContainer.setVisibility(View.VISIBLE);
    }

    void hideStateCard() {
        self.permissionCardShown = false;
        self.cameraErrorShown = false;
        self.stateContainer.removeAllViews();
        self.stateContainer.setVisibility(View.GONE);
    }
}
