package is.xyz.mpv;

import android.net.Uri;
import android.widget.VideoView;

/**
 * Stub of mpv-android's MPVLib. In the real library command and destroy are native; here they
 * drive a VideoView. The patch hooks their call sites, so it does not matter which they are.
 */
public final class MPVLib {
    private static VideoView view;

    private MPVLib() {
    }

    public static void create(VideoView videoView) {
        view = videoView;
    }

    public static void command(String[] args) {
        if (view == null) return;
        switch (args[0]) {
            case "loadfile":
                view.setVideoURI(Uri.parse(args[1]));
                view.start();
                break;
            case "seek":
                view.seekTo((int) (Double.parseDouble(args[1]) * 1000));
                break;
            default:
                break;
        }
    }

    public static Double getPropertyDouble(String property) {
        return "time-pos".equals(property) && view != null ? view.getCurrentPosition() / 1000.0 : null;
    }

    public static void setPropertyBoolean(String property, Boolean value) {
        if ("pause".equals(property) && view != null) {
            if (value) view.pause(); else view.start();
        }
    }

    public static void destroy() {
        if (view != null) view.stopPlayback();
        view = null;
    }
}
