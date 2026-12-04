/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.navigation;

import android.view.View;
import android.view.ViewGroup;

import com.google.protobuf.CodedInputStream;
import com.google.protobuf.MessageLite;
import com.google.protobuf.WireFormat;

import java.io.IOException;

import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Hides the Samples button of the toolbar of artist and album pages. The server sends the top bar buttons without an
 * identifier, so the Samples button is told apart by the icon of its button renderer. The Samples button of the
 * navigation bar has settings of its own.
 */
public final class ToolbarSamplesButton {
    /** Field of the icon of a button renderer. The icon type is field {@link SamplesTab#ICON_TYPE} of the icon. */
    private static final int RENDERER_ICON = 8;

    private ToolbarSamplesButton() {
    }

    /**
     * Injection point.
     * Called for every top bar button of a page, right after the app looked up its image view.
     *
     * @param view     The image view of the button.
     * @param renderer The button renderer the server sent for the button.
     */
    public static void hide(View view, Object renderer) {
        if (!Settings.HIDE_TOOLBAR_SAMPLES_BUTTON.get() || !(renderer instanceof MessageLite message)) {
            return;
        }

        try {
            if (rendererIconType(message.toByteArray()) == SamplesTab.TAB_SAMPLES_ICON
                    && view.getParent() instanceof ViewGroup button) {
                Utils.hideViewBy0dpUnderCondition(true, button);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "ToolbarSamplesButton: could not read the button icon", ex);
        }
    }

    /** The wire value of the icon type of a serialized button renderer, or 0 when the renderer has no icon. */
    static int rendererIconType(byte[] renderer) throws IOException {
        CodedInputStream input = CodedInputStream.newInstance(renderer);
        for (int tag = input.readTag(); tag != 0; tag = input.readTag()) {
            if (isField(tag, RENDERER_ICON, WireFormat.WIRETYPE_LENGTH_DELIMITED)) {
                return iconType(input.readByteArray());
            }
            input.skipField(tag);
        }

        return 0;
    }

    private static boolean isField(int tag, int field, int wireType) {
        return WireFormat.getTagFieldNumber(tag) == field && WireFormat.getTagWireType(tag) == wireType;
    }

    private static int iconType(byte[] icon) throws IOException {
        CodedInputStream input = CodedInputStream.newInstance(icon);
        for (int tag = input.readTag(); tag != 0; tag = input.readTag()) {
            if (isField(tag, SamplesTab.ICON_TYPE, WireFormat.WIRETYPE_VARINT)) {
                return input.readInt32();
            }
            input.skipField(tag);
        }

        return 0;
    }
}
