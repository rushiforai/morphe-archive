package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class RoadNamesTest {
    @Test public void readsOneRoadHoweverWritten() {
        assertEquals(RoadNames.key("國道一號"), RoadNames.key("中山高速公路"));
        assertEquals("N1", RoadNames.key("國道1號"));
        assertEquals("N3", RoadNames.key("國道三號"));
        assertEquals("T61", RoadNames.key("臺61線"));
        assertEquals("T1", RoadNames.key("台一線"));
        assertEquals("T17甲", RoadNames.key("台17甲線"));
        assertEquals(RoadNames.key("191縣道"), RoadNames.key("縣道191"));
        assertEquals(RoadNames.key("中華路1段"), RoadNames.key("中華路一段"));
        assertEquals("", RoadNames.key(null));
        assertEquals("", RoadNames.key("Zhonghua Rd"));
    }

    @Test public void differsOnlyWhenSure() {
        assertTrue(RoadNames.differ("文化一路", "三民路二段"));
        assertTrue(RoadNames.differ("國道五號", "191縣道"));
        assertTrue(RoadNames.differ("國道一號", "中山路"));
        assertTrue(RoadNames.differ("台1線", "台61線"));
        assertFalse("a section of it", RoadNames.differ("中華路1段", "中華路二段"));
        assertFalse("the street may carry the number", RoadNames.differ("中華路1段", "台1線"));
        assertFalse(RoadNames.differ("", "台1線"));
        assertFalse(RoadNames.differ("中華路", null));
        assertFalse("the app is in English", RoadNames.differ("中華路", "Zhonghua Rd"));
    }

    @Test public void tellsABranchFromItsMainRoad() {
        assertEquals("T1己", RoadNames.key("台1己線"));
        assertEquals("T2庚", RoadNames.read("台2庚線"));
        assertEquals("T1己", RoadNames.read("Provincial Highway 1F"));
        assertEquals("T1己", RoadNames.shield("https://www.google.com/maps/vt/icon/name=assets/icons/road/shield-triangle_rounded-fill-3-large.9.png&scale=2&text=1%E5%B7%B1"));
        assertEquals("[T2庚]", "" + RoadNames.numbers("朝台2庚線走"));
        assertFalse("Maps has 台2線 under a step named 台2庚線", RoadNames.differ("台2線", "台2庚線"));
        assertTrue(RoadNames.differ("台1己線", "台2己線"));
    }

    @Test public void readsNamesInEnglish() {
        for (String[] e : new String[][] {{"T64", "Provincial Highway 64"}, {"T64", "Prov Hwy 64"}, {"T64", "Expressway 64"}, {"T3甲", "Provincial Hwy 3A"},
                {"N1", "National Freeway 1"}, {"N3", "Nat'l Fwy 3"}, {"N3甲", "National Freeway 3A"}, {"N1", "Sun Yat-sen Freeway"}, {"N5", "Freeway No. 5"},
                {"C106", "County Route 106"}, {"C182", "City Route 182"}, {"T64", "台64線"}, {"N2甲", "國道2甲"}, {"N2", "國道二號"}, {"N10", "國道十號"}, {"N10", "國道10號"}}) {
            assertEquals(e[1], e[0], RoadNames.read(e[1]));
        }
        assertEquals(RoadNames.read("Section 2, Zhongshan Rd"), RoadNames.read("Zhongshan Road Sec. 2"));
        assertEquals("Ezhongshanrd", RoadNames.read("Zhongshan Rd."));
        assertEquals("", RoadNames.read(null));
        assertEquals("", RoadNames.read(""));
    }

    @Test public void readsShields() {
        String url = "https://www.google.com/maps/vt/icon/name=assets/icons/road/shield-%s-outer-3-large.9.png,assets/icons/road/shield-%s-fill-3-large.9.png&highlight=de9997,ffffff,da6161&color=ffffffff&psize=15?scale=2&text=%s";
        assertEquals("T65", RoadNames.shield(String.format(url, "triangle_rounded", "triangle_rounded", "65")));
        assertEquals("N1", RoadNames.shield(String.format(url, "flower", "flower", "1")));
        assertEquals("C106甲", RoadNames.shield(String.format(url, "rectangle", "rectangle", "106%E7%94%B2")));
        assertEquals("a district road", "", RoadNames.shield(String.format(url, "rectangle", "rectangle", "%E6%A1%837")));
        assertEquals("", RoadNames.shield(null));
        assertEquals("", RoadNames.shield("https://example.com/x.png"));
    }

    @Test public void findsNumbersInATextAndNoOthers() {
        assertEquals("[N1]", "" + RoadNames.numbers("Slight right onto the 國道1號 ramp to Taoyuan"));
        assertEquals("[T61]", "" + RoadNames.numbers("向右轉上匝道，朝台61線走"));
        assertEquals("[T68]", "" + RoadNames.numbers("Take the Provincial Highway 68 ramp"));
        assertEquals("[]", "" + RoadNames.numbers("Take exit 41A-林口交流道 toward Gueishan"));
        assertEquals("[]", "" + RoadNames.numbers(null));
    }

    @Test public void knowsExpressways() {
        for (String k : new String[] {"N1", "N3甲", "T61", "T64", "T62甲", "T88"}) assertTrue(k, RoadNames.limited(k));
        for (String k : new String[] {"T9", "T3", "T21", "C106", "S中正路", "", "T2乙"}) assertFalse(k, RoadNames.limited(k));
    }
}
