package app.sjshb57.extension.tieba;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.Toast;

public final class VideoLinkMenu {
    private VideoLinkMenu() {}

    public static void attach(View view, String url) {
        if (view == null || view.isLongClickable() || url == null
                || !(url.startsWith("https://") || url.startsWith("http://"))) return;

        view.setOnLongClickListener(anchor -> {
            PopupMenu menu = new PopupMenu(anchor.getContext(), anchor);
            menu.getMenu().add("复制视频直链").setOnMenuItemClickListener(item -> {
                Context context = anchor.getContext();
                ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard != null) {
                    clipboard.setPrimaryClip(ClipData.newPlainText("视频直链", url));
                    Toast.makeText(context, "已复制视频直链", Toast.LENGTH_SHORT).show();
                }
                return true;
            });
            menu.show();
            return true;
        });
    }
}
