// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.typedtext;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import app.edbfi.behaviour.xml.dom.TestXml;
import org.junit.Test;

public class TypedTextTest {
    private static final String LAYOUT = "<FrameLayout xmlns:android='a' android:background='@drawable/box'>"
            + "<ScrollView android:padding='@dimen/space'><EditText android:padding='1dp'/></ScrollView></FrameLayout>";

    @Test
    public void turnsTheScrollViewsPaddingIntoAMargin() throws Exception {
        TestXml layout = new TestXml(LAYOUT);
        TypedText.edit("layout", layout.root());
        assertEquals("" + new TestXml(LAYOUT.replace("ScrollView android:padding", "ScrollView android:layout_margin")), "" + layout);
    }

    @Test
    public void refusesAnotherLayout() throws Exception {
        String scroll = "<ScrollView android:padding='@dimen/space'>";
        for (String changed : new String[] {
            LAYOUT.replace("ScrollView", "ListView"),
            LAYOUT.replace("</FrameLayout>", "<ScrollView android:padding='1dp'/></FrameLayout>"),
            LAYOUT.replace(scroll, "<ScrollView>"),
            LAYOUT.replace(scroll, "<ScrollView android:padding='1dp' android:layout_margin='1dp'>"),
            LAYOUT.replace(scroll, "<ScrollView android:padding='1dp' android:layout_marginStart='1dp'>"),
            LAYOUT.replace(scroll, "<ScrollView android:padding='1dp' android:background='#fff'>"),
            LAYOUT.replace("FrameLayout", "ViewGroup"),
            "<ScrollView xmlns:android='a' android:padding='1dp'/>",
        }) {
            TestXml xml = new TestXml(changed);
            assertThrows(changed, IllegalStateException.class, () -> TypedText.edit("layout", xml.root()));
            assertEquals("" + new TestXml(changed), "" + xml);
        }
    }
}
