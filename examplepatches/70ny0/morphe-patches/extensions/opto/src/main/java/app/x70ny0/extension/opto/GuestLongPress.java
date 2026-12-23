package app.x70ny0.extension.opto;

import android.app.Activity;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.View;
import androidx.fragment.app.FragmentManager;
import com.magycal.ottmodels.core.MGOTTCorePlaylist;
import java.util.List;
import l1.g;

/** Opens the same Continue Watching options dialog used by the TV long press. */
public final class GuestLongPress implements View.OnLongClickListener {
    private final Activity activity;
    private final Object content;

    public GuestLongPress(Activity activity, Object content) {
        this.activity = activity;
        this.content = content;
    }

    /** Makes a long press on the view run the same handler as a click on it. */
    public static void mirrorClick(View view, final View.OnClickListener listener) {
        if (view == null) return;
        if (listener == null) {
            view.setOnLongClickListener(null);
            return;
        }
        view.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                listener.onClick(v);
                return true;
            }
        });
    }

    /** Poster cards of a playlist with progress open the Continue Watching options on long press. */
    public static void attachPoster(View view, MGOTTCorePlaylist playlist, List items, Activity activity) {
        try {
            if (view == null || playlist == null || !playlist.hasProgress()) return;
            int position = ((Integer) view.getTag()).intValue();
            view.setOnLongClickListener(new GuestLongPress(activity, items.get(position)));
        } catch (Throwable ignored) {
        }
    }

    @Override
    public boolean onLongClick(View view) {
        try {
            if (activity == null || content == null) return true;
            Bundle bundle = new Bundle();
            bundle.putString("dialogAction", "dialogContinueWatchingOptions");
            bundle.putParcelable("dialogCoreContent", (Parcelable) content);
            g dialog = new g();
            dialog.setArguments(bundle);
            Object fm = activity.getClass().getMethod("getSupportFragmentManager").invoke(activity);
            dialog.show((FragmentManager) fm, "genericDialogTag");
        } catch (Throwable ignored) {
        }
        return true;
    }
}
