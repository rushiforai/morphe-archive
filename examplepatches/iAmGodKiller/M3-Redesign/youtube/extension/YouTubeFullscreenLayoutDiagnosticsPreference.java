package app.morphe.extension.youtube.patches.fullscreen;

import android.content.Context;
import android.preference.Preference;
import android.preference.PreferenceManager;
import android.util.AttributeSet;
import android.view.View;
import android.widget.Toast;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.settings.preference.SettingPreference;
import app.morphe.extension.shared.ui.CustomDialog;

/**
 * Interactive diagnostics actions inside "Fullscreen player layout" settings:
 * copy live report + view tree to clipboard, arm next fullscreen frame capture, or clear buffer.
 */
@SuppressWarnings({"unused", "deprecation"})
public class YouTubeFullscreenLayoutDiagnosticsPreference extends Preference implements SettingPreference {

    static final String KEY_COPY = "morphe_yt_fullscreen_layout_diag_copy";
    static final String KEY_CAPTURE = "morphe_yt_fullscreen_layout_diag_capture";
    static final String KEY_CLEAR = "morphe_yt_fullscreen_layout_diag_clear";

    public YouTubeFullscreenLayoutDiagnosticsPreference(
            Context context,
            AttributeSet attrs,
            int defStyleAttr,
            int defStyleRes
    ) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init();
    }

    public YouTubeFullscreenLayoutDiagnosticsPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public YouTubeFullscreenLayoutDiagnosticsPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public YouTubeFullscreenLayoutDiagnosticsPreference(Context context) {
        super(context);
        init();
    }

    private void init() {
        setPersistent(false);
        setSelectable(true);
    }

    @Override
    protected void onAttachedToHierarchy(PreferenceManager preferenceManager) {
        super.onAttachedToHierarchy(preferenceManager);
        updateFromSetting();
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);
        updateSummaryText();
    }

    @Override
    public void updateFromSetting() {
        try {
            setEnabled(true);
            updateSummaryText();
        } catch (Exception ex) {
            Logger.printException(() -> "YouTubeFullscreenLayoutDiagnosticsPreference.updateFromSetting failure", ex);
        }
    }

    private void updateSummaryText() {
        String key = getKey();
        if (KEY_COPY.equals(key)) {
            setSummary("Copy hook status, device info, view tree, and event log ("
                    + YouTubeFullscreenLayoutDiagnostics.getStatusSummary() + ")");
        } else if (KEY_CAPTURE.equals(key)) {
            setSummary(YouTubeFullscreenLayoutDiagnostics.isCaptureArmed()
                    ? "Armed — open a video in fullscreen to capture its exact view tree"
                    : "Capture the exact overlay view hierarchy on the next fullscreen video");
        } else if (KEY_CLEAR.equals(key)) {
            setSummary("Clear captured fullscreen snapshot and buffered diagnostic events");
        }
    }

    @Override
    protected void onClick() {
        try {
            Context context = getContext();
            if (context == null) {
                return;
            }
            String key = getKey();
            if (KEY_COPY.equals(key)) {
                boolean copied = YouTubeFullscreenLayoutDiagnostics.copyDiagnosticsToClipboard(context);
                if (copied) {
                    new CustomDialog.Builder(context)
                            .setTitle("Fullscreen diagnostics copied")
                            .setMessage("Diagnostics report copied to clipboard.\n\n"
                                    + YouTubeFullscreenLayoutDiagnostics.getStatusSummary()
                                    + "\n\nPaste this report when sharing tablet or phone layout issues.")
                            .setOkButton("OK", () -> {})
                            .show();
                }
            } else if (KEY_CAPTURE.equals(key)) {
                YouTubeFullscreenLayoutDiagnostics.requestCaptureNextFullscreenFrame();
                Toast.makeText(
                        context,
                        "Armed — open a video in fullscreen, then copy diagnostics",
                        Toast.LENGTH_SHORT
                ).show();
            } else if (KEY_CLEAR.equals(key)) {
                YouTubeFullscreenLayoutDiagnostics.clear();
                Toast.makeText(context, "Diagnostics buffer cleared", Toast.LENGTH_SHORT).show();
            }
            updateSummaryText();
        } catch (Exception ex) {
            Logger.printException(() -> "YouTubeFullscreenLayoutDiagnosticsPreference.onClick failure", ex);
        }
    }
}
