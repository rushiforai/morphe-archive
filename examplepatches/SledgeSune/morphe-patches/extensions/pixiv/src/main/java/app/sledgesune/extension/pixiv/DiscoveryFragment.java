package app.sledgesune.extension.pixiv;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;

/**
 * The Discovery tab on pixiv's home screen. Only uses Fragment members that keep their names in the app; the
 * fragment manager re-creates it by class name, so it must stay public with an empty constructor.
 */
public final class DiscoveryFragment extends Fragment {
    private DiscoveryFeedPatch.Page page;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle state) {
        try {
            page = new DiscoveryFeedPatch.Page(SharedKt.findActivity(inflater.getContext()));
            return page.view();
        } catch (Throwable t) {
            Log.e("DiscoveryFragment", "create", t);
            return new View(inflater.getContext());
        }
    }

    @Override
    public void onDestroyView() {
        if (page != null) page.close();
        page = null;
        super.onDestroyView();
    }
}
