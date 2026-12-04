/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import android.widget.FrameLayout;
import android.widget.ImageView;

import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.MessageLite;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.innertube.ListItemElementOuterClass.ListItemElement;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class ToolbarSamplesButtonTest {
    private static final int OTHER_ICON = 1157;

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        Settings.HIDE_TOOLBAR_SAMPLES_BUTTON.resetToDefault();
    }

    @Test
    public void readsTheIconTypeOfTheButtonRenderer() throws IOException {
        assertEquals(SamplesTab.TAB_SAMPLES_ICON, ToolbarSamplesButton.rendererIconType(renderer(1060)));
        assertEquals(OTHER_ICON, ToolbarSamplesButton.rendererIconType(renderer(OTHER_ICON)));
    }

    @Test
    public void rendererWithoutAnIconOrWithOtherFieldsGivesNoIconType() throws IOException {
        assertEquals(0, ToolbarSamplesButton.rendererIconType(new byte[0]));
        assertEquals(0, ToolbarSamplesButton.rendererIconType(write(out -> out.writeString(1, "text"))));
        assertEquals(0, ToolbarSamplesButton.rendererIconType(
                write(out -> out.writeByteArray(8, new byte[0]))));
    }

    @Test
    public void rendererFieldsBeforeTheIconAreSkipped() throws IOException {
        byte[] bytes = write(out -> {
            out.writeString(1, "text");
            out.writeInt32(2, 7);
            out.writeByteArray(8, write(icon -> {
                icon.writeString(2, "ignored");
                icon.writeInt32(1, 1060);
            }));
        });

        assertEquals(1060, ToolbarSamplesButton.rendererIconType(bytes));
    }

    @Test
    public void hidesTheButtonOfTheSamplesIconWhileTheSettingIsOn() throws IOException {
        Settings.HIDE_TOOLBAR_SAMPLES_BUTTON.save(true);

        assertEquals(0, hideTopBarButton(1060).width);
        assertNotEquals(0, hideTopBarButton(OTHER_ICON).width);
    }

    @Test
    public void keepsTheButtonWhileTheSettingIsOff() throws IOException {
        assertNotEquals(0, hideTopBarButton(1060).width);
    }

    /** The layout parameters of the parent of a button, after the hook ran for a renderer with the icon. */
    private static FrameLayout.LayoutParams hideTopBarButton(int icon) throws IOException {
        var context = RuntimeEnvironment.getApplication();
        var parent = new FrameLayout(context);
        var button = new ImageView(context);
        parent.addView(button);
        var container = new FrameLayout(context);
        container.addView(parent, new FrameLayout.LayoutParams(48, 48));

        ToolbarSamplesButton.hide(button, protoMessageOf(renderer(icon)));

        return (FrameLayout.LayoutParams) parent.getLayoutParams();
    }

    /** A protobuf message like the button renderer of the app, which serializes to the bytes unchanged. */
    private static MessageLite protoMessageOf(byte[] bytes) throws IOException {
        return ListItemElement.parseFrom(bytes);
    }

    private static byte[] renderer(int icon) throws IOException {
        return write(out -> out.writeByteArray(8, write(iconOut -> iconOut.writeInt32(1, icon))));
    }

    private interface Writer {
        void write(CodedOutputStream out) throws IOException;
    }

    private static byte[] write(Writer writer) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        CodedOutputStream out = CodedOutputStream.newInstance(bytes);
        writer.write(out);
        out.flush();
        return bytes.toByteArray();
    }
}
