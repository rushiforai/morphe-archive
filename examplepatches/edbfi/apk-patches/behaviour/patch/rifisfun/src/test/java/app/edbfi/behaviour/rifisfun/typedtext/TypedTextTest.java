// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.typedtext;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import app.edbfi.behaviour.xml.dom.TestXml;
import app.edbfi.behaviour.xml.nodes.XmlNode;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.Test;

public class TypedTextTest {
    private static final String LAYOUT = "<FrameLayout xmlns:android='a' android:background='@drawable/box'>"
            + "<ScrollView android:padding='@dimen/space'><EditText android:padding='1dp'/></ScrollView></FrameLayout>";

    @Test
    public void turnsTheScrollViewsPaddingIntoAMargin() throws Exception {
        TestXml first = new TestXml(LAYOUT);
        TestXml second = new TestXml(LAYOUT);
        Runnable edit = TypedText.edit(layouts(first, second));
        assertEquals("" + new TestXml(LAYOUT) + new TestXml(LAYOUT), "" + first + second);
        edit.run();
        String margin = LAYOUT.replace("ScrollView android:padding", "ScrollView android:layout_margin");
        assertEquals("" + new TestXml(margin) + new TestXml(margin), "" + first + second);
    }

    @Test
    public void refusesAnotherLayoutBeforeChangingAny() throws Exception {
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
            TestXml good = new TestXml(LAYOUT);
            Map<String, XmlNode> layouts = layouts(good, new TestXml(changed));
            assertThrows(changed, IllegalStateException.class, () -> TypedText.edit(layouts));
            assertEquals("" + new TestXml(LAYOUT), "" + good);
        }
    }

    private static Map<String, XmlNode> layouts(TestXml first, TestXml second) {
        Map<String, XmlNode> layouts = new LinkedHashMap<>();
        layouts.put("first", first.root());
        layouts.put("second", second.root());
        return layouts;
    }
}
