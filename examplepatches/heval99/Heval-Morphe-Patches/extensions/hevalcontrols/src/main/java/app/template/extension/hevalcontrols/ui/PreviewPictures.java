package app.template.extension.hevalcontrols.ui;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

/**
 * Real Off / On pictures of an option (issue #275). The option's patch puts them in the app; without them the info
 * pop-up shows a drawing ({@link PreviewScene}) or only text.
 */
final class PreviewPictures {
    private static final String FOLDER = "heval_previews";
    private static final String LAST = "_dark_on.webp";

    private final AssetManager assets;
    private final Collection<String> files;

    PreviewPictures(AssetManager assets) {
        this.assets = assets;
        Collection<String> found = Collections.emptyList();
        try {
            String[] list = assets.list(FOLDER);
            if (list != null) found = Arrays.asList(list);
        } catch (IOException ignored) {
            // No pictures.
        }
        files = found;
    }

    /** The name of the option's pictures, or null. */
    String nameOf(String featureId) {
        return nameOf(featureId, files);
    }

    /**
     * The longest name that is the id's part after the app, or its start up to an underscore: every
     * {@code hide_main_tab_...} shares {@code hide_main_tab}.
     */
    static String nameOf(String featureId, Collection<String> files) {
        if (featureId == null) return null;
        String name = featureId.substring(featureId.indexOf('.') + 1);
        while (!name.isEmpty()) {
            if (files.contains(name + LAST)) return name;
            name = name.substring(0, Math.max(0, name.lastIndexOf('_')));
        }
        return null;
    }

    /** One picture, or null when it cannot be read. */
    Bitmap load(String name, boolean light, boolean on) {
        try (InputStream in = assets.open(FOLDER + "/" + name + (light ? "_light" : "_dark") + (on ? "_on" : "_off") + ".webp")) {
            return BitmapFactory.decodeStream(in);
        } catch (IOException missing) {
            return null;
        }
    }
}
