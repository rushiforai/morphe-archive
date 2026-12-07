package dev.filmcraft.extension.neofilm;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.ImageFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraExtensionCharacteristics;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CameraMetadata;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.os.Build;
import android.util.Range;
import android.util.Size;
import android.util.SizeF;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Displays a read-only Camera2 hardware diagnostics modal styled in NeoFilm's
 * dark charcoal/amber visual language. Reports only real device-queried hardware
 * capabilities without faking or altering platform features.
 */
@SuppressWarnings("unused")
public final class CameraInfoDialog {
    private CameraInfoDialog() {
    }

    public static String formatVersionSubtitle(String originalSubtitle) {
        if (originalSubtitle == null || originalSubtitle.trim().isEmpty()) {
            return "Camera Hardware Info";
        }
        return originalSubtitle + "  •  Camera Info";
    }

    public static String formatFooterVersionText(String originalText) {
        if (originalText == null || originalText.trim().isEmpty()) {
            return "Camera Hardware Info";
        }
        return originalText + "  ·  Camera Info";
    }

    public static void copyReportToClipboard(Context context) {
        if (context == null) {
            return;
        }
        Activity activity = findActivity(context);
        Context target = activity != null ? activity : context;
        try {
            String report = buildHardwareReport(target);
            ClipboardManager cm = (ClipboardManager) target.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("NeoFilm Camera Hardware Info", report));
                Toast.makeText(target, "Camera hardware report copied to clipboard", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(target, "Clipboard unavailable", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(target, "Failed to copy camera report", Toast.LENGTH_SHORT).show();
        }
    }

    public static void show(Context context) {
        if (context == null) {
            return;
        }
        Activity activity = findActivity(context);
        Context dialogContext = activity != null ? activity : context;
        if (activity != null && (activity.isFinishing() || activity.isDestroyed())) {
            return;
        }

        final String report = buildHardwareReport(dialogContext);

        try {
            final NeoFilmUiTheme theme = NeoFilmUiTheme.resolve(dialogContext);
            float density = dialogContext.getResources().getDisplayMetrics().density;
            int dp16 = Math.round(16 * density);
            int dp12 = Math.round(12 * density);
            int dp8 = Math.round(8 * density);
            int dp4 = Math.round(4 * density);
            int strokePx = theme.strokePx(density);

            LinearLayout root = new LinearLayout(dialogContext);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setPadding(dp16, dp16, dp16, dp12);
            GradientDrawable rootBg = new GradientDrawable();
            rootBg.setColor(theme.infoDialogBg);
            rootBg.setCornerRadius((theme.isModern ? 16f : 14f) * density);
            rootBg.setStroke(strokePx, theme.infoBorder);
            root.setBackground(rootBg);

            TextView title = new TextView(dialogContext);
            title.setText("CAMERA HARDWARE DIAGNOSTICS");
            title.setTextColor(theme.infoAccent);
            title.setTextSize(14f);
            title.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            title.setLetterSpacing(theme.isModern ? 0.10f : 0.08f);
            root.addView(title);

            TextView subtitle = new TextView(dialogContext);
            subtitle.setText(Build.MANUFACTURER + " " + Build.MODEL + " " + theme.separator + " Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
            subtitle.setTextColor(theme.infoMutedText);
            subtitle.setTextSize(11.5f);
            subtitle.setTypeface(Typeface.MONOSPACE);
            subtitle.setPadding(0, dp4, 0, dp12);
            root.addView(subtitle);

            ScrollView scrollView = new ScrollView(dialogContext);
            LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                Math.round(380 * density)
            );
            scrollView.setLayoutParams(scrollLp);
            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setColor(theme.infoCardBg);
            cardBg.setCornerRadius((theme.isModern ? 12f : 10f) * density);
            cardBg.setStroke(strokePx, theme.infoBorder);
            scrollView.setBackground(cardBg);
            scrollView.setPadding(dp12, dp12, dp12, dp12);

            TextView body = new TextView(dialogContext);
            body.setText(report);
            body.setTextColor(theme.infoBodyText);
            body.setTextSize(11.5f);
            body.setTypeface(Typeface.MONOSPACE);
            body.setTextIsSelectable(true);
            body.setLineSpacing(2 * density, 1.08f);
            scrollView.addView(body);
            root.addView(scrollView);

            LinearLayout actions = new LinearLayout(dialogContext);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setGravity(Gravity.END);
            actions.setPadding(0, dp12, 0, 0);

            Button copyBtn = createStyledButton(dialogContext, "COPY REPORT", theme.isModern ? theme.amberBg : theme.infoCardBg, theme.infoAccent, theme.isModern ? theme.amberBorder : theme.infoAccent, strokePx, density);
            Button closeBtn = createStyledButton(dialogContext, "CLOSE", theme.infoAccent, Color.BLACK, theme.infoAccent, strokePx, density);

            LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            copyLp.setMargins(0, 0, dp8, 0);
            actions.addView(copyBtn, copyLp);
            actions.addView(closeBtn);
            root.addView(actions);

            AlertDialog dialog = new AlertDialog.Builder(dialogContext)
                .setView(root)
                .setCancelable(true)
                .create();

            copyBtn.setOnClickListener(v -> {
                try {
                    ClipboardManager cm = (ClipboardManager) dialogContext.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("NeoFilm Camera Hardware Info", report));
                        Toast.makeText(dialogContext, "Camera report copied to clipboard", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception ignored) {
                }
            });
            closeBtn.setOnClickListener(v -> dialog.dismiss());

            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }
            dialog.show();
        } catch (Exception e) {
            Toast.makeText(dialogContext, "Camera diagnostics unavailable: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private static Button createStyledButton(Context ctx, String label, int bgColor, int textColor, int borderColor, int strokePx, float density) {
        Button btn = new Button(ctx);
        btn.setText(label);
        btn.setTextColor(textColor);
        btn.setTextSize(11.5f);
        btn.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        btn.setAllCaps(true);
        int padH = Math.round(14 * density);
        int padV = Math.round(8 * density);
        btn.setPadding(padH, padV, padH, padV);
        btn.setMinHeight(0);
        btn.setMinimumHeight(0);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(8 * density);
        bg.setStroke(strokePx, borderColor);
        btn.setBackground(bg);
        return btn;
    }

    private static Activity findActivity(Context context) {
        Context current = context;
        int depth = 0;
        while (current instanceof ContextWrapper && depth < 12) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
            depth++;
        }
        return null;
    }

    public static String buildHardwareReport(Context context) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== DEVICE & APP ===\n");
        sb.append("Device   : ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL).append("\n");
        sb.append("Hardware : ").append(Build.HARDWARE).append(" (").append(Build.BOARD).append(")\n");
        sb.append("Android  : ").append(Build.VERSION.RELEASE).append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("ABIs     : ").append(Arrays.toString(Build.SUPPORTED_ABIS)).append("\n");
        try {
            PackageInfo pkg = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            long vCode = Build.VERSION.SDK_INT >= 28 ? pkg.getLongVersionCode() : pkg.versionCode;
            sb.append("NeoFilm  : v").append(pkg.versionName).append(" (code ").append(vCode).append(")\n");
        } catch (Exception ignored) {
        }

        CameraManager manager = (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
        if (manager == null) {
            sb.append("\nCameraManager service not available.\n");
            return sb.toString();
        }

        try {
            String[] logicalIds = manager.getCameraIdList();
            Set<String> physicalOnlyIds = new LinkedHashSet<>();
            sb.append("\nLogical Camera IDs (").append(logicalIds.length).append("): ")
              .append(Arrays.toString(logicalIds)).append("\n");

            for (String camId : logicalIds) {
                sb.append("\n--- CAMERA ID ").append(camId).append(" (Logical) ---\n");
                CameraCharacteristics chars = manager.getCameraCharacteristics(camId);
                appendCharacteristics(sb, manager, camId, chars, true);

                if (Build.VERSION.SDK_INT >= 28) {
                    Set<String> phys = chars.getPhysicalCameraIds();
                    if (phys != null && !phys.isEmpty()) {
                        sb.append("Physical IDs : ").append(phys).append("\n");
                        for (String pId : phys) {
                            if (!Arrays.asList(logicalIds).contains(pId)) {
                                physicalOnlyIds.add(pId);
                            }
                        }
                    }
                }
            }

            for (String physId : physicalOnlyIds) {
                sb.append("\n--- PHYSICAL LENS ID ").append(physId).append(" ---\n");
                try {
                    CameraCharacteristics chars = manager.getCameraCharacteristics(physId);
                    appendCharacteristics(sb, manager, physId, chars, false);
                } catch (Exception e) {
                    sb.append("Direct query restricted by OEM/HAL: ").append(e.getClass().getSimpleName()).append("\n");
                }
            }
        } catch (SecurityException se) {
            sb.append("\nCamera permission not granted. Grant Camera permission to inspect sensors.\n");
        } catch (Exception e) {
            sb.append("\nError querying Camera2 API: ").append(e.getMessage()).append("\n");
        }

        return sb.toString().trim();
    }

    private static void appendCharacteristics(
        StringBuilder sb,
        CameraManager manager,
        String camId,
        CameraCharacteristics chars,
        boolean queryExtensions
    ) {
        Integer facing = chars.get(CameraCharacteristics.LENS_FACING);
        sb.append("Facing       : ").append(facingName(facing)).append("\n");

        Integer hwLevel = chars.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL);
        sb.append("HW Level     : ").append(hardwareLevelName(hwLevel)).append("\n");

        SizeF sensorSize = chars.get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE);
        Size pixelArray = chars.get(CameraCharacteristics.SENSOR_INFO_PIXEL_ARRAY_SIZE);
        if (sensorSize != null) {
            sb.append(String.format(Locale.US, "Sensor Size  : %.2f x %.2f mm", sensorSize.getWidth(), sensorSize.getHeight()));
            if (pixelArray != null) {
                double mp = (pixelArray.getWidth() * (double) pixelArray.getHeight()) / 1_000_000.0;
                sb.append(String.format(Locale.US, " (%dx%d, %.1f MP)", pixelArray.getWidth(), pixelArray.getHeight(), mp));
            }
            sb.append("\n");
        }

        float[] focals = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS);
        if (focals != null && focals.length > 0) {
            StringBuilder focalLine = new StringBuilder();
            double sensorDiag = sensorSize != null
                ? Math.hypot(sensorSize.getWidth(), sensorSize.getHeight())
                : 0.0;
            for (int i = 0; i < focals.length; i++) {
                if (i > 0) focalLine.append(", ");
                focalLine.append(String.format(Locale.US, "%.2fmm", focals[i]));
                if (sensorDiag > 0.1) {
                    int eq35 = (int) Math.round(focals[i] * (43.2666 / sensorDiag));
                    focalLine.append(" (~").append(eq35).append("mm eq)");
                }
            }
            sb.append("Focal Length : ").append(focalLine).append("\n");
        }

        float[] apertures = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_APERTURES);
        if (apertures != null && apertures.length > 0) {
            StringBuilder apLine = new StringBuilder();
            for (int i = 0; i < apertures.length; i++) {
                if (i > 0) apLine.append(", ");
                apLine.append(String.format(Locale.US, "f/%.2f", apertures[i]));
            }
            sb.append("Aperture     : ").append(apLine).append("\n");
        }

        Boolean hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
        int[] oisModes = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_OPTICAL_STABILIZATION);
        boolean hasOis = false;
        if (oisModes != null) {
            for (int m : oisModes) {
                if (m == CameraMetadata.LENS_OPTICAL_STABILIZATION_MODE_ON) {
                    hasOis = true;
                    break;
                }
            }
        }
        sb.append("Flash / OIS  : Flash=").append(Boolean.TRUE.equals(hasFlash) ? "Yes" : "No")
          .append(" | OIS=").append(hasOis ? "Yes" : "No").append("\n");

        if (Build.VERSION.SDK_INT >= 30) {
            Range<Float> zoomRange = chars.get(CameraCharacteristics.CONTROL_ZOOM_RATIO_RANGE);
            if (zoomRange != null) {
                sb.append(String.format(Locale.US, "Zoom Range   : %.2fx – %.2fx\n", zoomRange.getLower(), zoomRange.getUpper()));
            }
        } else {
            Float maxDigital = chars.get(CameraCharacteristics.SCALER_AVAILABLE_MAX_DIGITAL_ZOOM);
            if (maxDigital != null) {
                sb.append(String.format(Locale.US, "Max Zoom     : %.2fx\n", maxDigital));
            }
        }

        int[] caps = chars.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES);
        boolean hasRaw = false;
        boolean hasManual = false;
        List<String> capNames = new ArrayList<>();
        if (caps != null) {
            for (int c : caps) {
                switch (c) {
                    case CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_RAW:
                        hasRaw = true;
                        capNames.add("RAW");
                        break;
                    case CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR:
                        hasManual = true;
                        capNames.add("MANUAL_SENSOR");
                        break;
                    case CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_POST_PROCESSING:
                        capNames.add("MANUAL_POST");
                        break;
                    case CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_BURST_CAPTURE:
                        capNames.add("BURST");
                        break;
                    case CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_LOGICAL_MULTI_CAMERA:
                        capNames.add("LOGICAL_MULTI_CAM");
                        break;
                    default:
                        if (Build.VERSION.SDK_INT >= 31 && c == CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_ULTRA_HIGH_RESOLUTION_SENSOR) {
                            capNames.add("ULTRA_HIGH_RES");
                        }
                        break;
                }
            }
        }
        sb.append("RAW / Manual : RAW=").append(hasRaw ? "Supported" : "No")
          .append(" | Manual=").append(hasManual ? "Supported" : "No").append("\n");
        if (!capNames.isEmpty()) {
            sb.append("Capabilities : ").append(joinStrings(capNames)).append("\n");
        }

        Range<Integer> isoRange = chars.get(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE);
        Range<Long> expRange = chars.get(CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE);
        if (isoRange != null || expRange != null) {
            sb.append("ISO / Shutter: ");
            if (isoRange != null) {
                sb.append("ISO ").append(isoRange.getLower()).append("–").append(isoRange.getUpper());
            } else {
                sb.append("ISO N/A");
            }
            sb.append(" | ");
            if (expRange != null) {
                sb.append(formatShutterNs(expRange.getLower())).append("–").append(formatShutterNs(expRange.getUpper()));
            } else {
                sb.append("Shutter N/A");
            }
            sb.append("\n");
        }

        StreamConfigurationMap map = chars.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
        if (map != null) {
            Size[] jpegSizes = map.getOutputSizes(ImageFormat.JPEG);
            if (jpegSizes != null && jpegSizes.length > 0) {
                sb.append("Top JPEG     : ").append(formatTopSizes(jpegSizes, 3)).append("\n");
            }
            if (hasRaw) {
                Size[] rawSizes = map.getOutputSizes(ImageFormat.RAW_SENSOR);
                if (rawSizes != null && rawSizes.length > 0) {
                    sb.append("RAW Sizes    : ").append(formatTopSizes(rawSizes, 2)).append("\n");
                }
            }
        }

        if (queryExtensions && Build.VERSION.SDK_INT >= 31) {
            try {
                CameraExtensionCharacteristics extChars = manager.getCameraExtensionCharacteristics(camId);
                List<Integer> extList = extChars.getSupportedExtensions();
                if (extList != null && !extList.isEmpty()) {
                    List<String> names = new ArrayList<>();
                    for (Integer ext : extList) {
                        names.add(extensionName(ext));
                    }
                    sb.append("Extensions   : ").append(joinStrings(names)).append("\n");
                } else {
                    sb.append("Extensions   : None reported\n");
                }
            } catch (Exception ignored) {
            }
        }
    }

    private static String formatTopSizes(Size[] sizes, int limit) {
        List<Size> sorted = new ArrayList<>(Arrays.asList(sizes));
        Collections.sort(sorted, new Comparator<Size>() {
            @Override
            public int compare(Size a, Size b) {
                long areaA = (long) a.getWidth() * a.getHeight();
                long areaB = (long) b.getWidth() * b.getHeight();
                return Long.compare(areaB, areaA);
            }
        });
        StringBuilder sb = new StringBuilder();
        int count = Math.min(limit, sorted.size());
        for (int i = 0; i < count; i++) {
            Size s = sorted.get(i);
            double mp = (s.getWidth() * (double) s.getHeight()) / 1_000_000.0;
            if (i > 0) sb.append(", ");
            sb.append(s.getWidth()).append("x").append(s.getHeight())
              .append(String.format(Locale.US, " (%.1fMP)", mp));
        }
        return sb.toString();
    }

    private static String formatShutterNs(long ns) {
        if (ns <= 0L) {
            return "0s";
        }
        if (ns < 1_000_000_000L) {
            long denom = Math.max(1L, Math.round(1_000_000_000.0 / ns));
            return "1/" + denom + "s";
        }
        return String.format(Locale.US, "%.1fs", ns / 1_000_000_000.0);
    }

    private static String facingName(Integer facing) {
        if (facing == null) return "Unknown";
        switch (facing) {
            case CameraMetadata.LENS_FACING_BACK: return "Rear (Back)";
            case CameraMetadata.LENS_FACING_FRONT: return "Front (Selfie)";
            case CameraMetadata.LENS_FACING_EXTERNAL: return "External";
            default: return "Other (" + facing + ")";
        }
    }

    private static String hardwareLevelName(Integer level) {
        if (level == null) return "Unknown";
        switch (level) {
            case CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_3: return "LEVEL_3";
            case CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_FULL: return "FULL";
            case CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_LIMITED: return "LIMITED";
            case CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_LEGACY: return "LEGACY";
            case CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_EXTERNAL: return "EXTERNAL";
            default: return "Level " + level;
        }
    }

    private static String extensionName(int ext) {
        if (Build.VERSION.SDK_INT >= 31) {
            switch (ext) {
                case CameraExtensionCharacteristics.EXTENSION_AUTOMATIC: return "AUTO";
                case CameraExtensionCharacteristics.EXTENSION_BEAUTY: return "FACE_RETOUCH";
                case CameraExtensionCharacteristics.EXTENSION_BOKEH: return "BOKEH";
                case CameraExtensionCharacteristics.EXTENSION_HDR: return "HDR";
                case CameraExtensionCharacteristics.EXTENSION_NIGHT: return "NIGHT";
                default: return "EXT_" + ext;
            }
        }
        return "EXT_" + ext;
    }

    private static String joinStrings(List<String> items) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(items.get(i));
        }
        return sb.toString();
    }
}
