import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.LinkedHashSet;

/**
 * JVM smoke test for PR #5 — DOM-removal behaviour of
 * RemoveAdTrackingPermissionsPatch.kt, executed against the REAL
 * org.w3c.dom implementation of a stock JVM (the same DOM API the Kotlin
 * patch calls: getElementsByTagName, getAttribute/getAttributeNS,
 * parentNode.removeChild).
 *
 * HONEST SCOPE: this is NOT the compiled Kotlin patch — it executes the same
 * algorithm and the same DOM API call sequence on the JVM's own
 * org.w3c.dom tree (Java DOM is the reference implementation family the
 * patch's ARSCLib document mirrors). It complements the Python model test
 * (tools/test_manifest_property_nesting.py) by validating the semantics on a
 * second, independent DOM implementation. The compiled artefact is validated
 * by the Gradle build when the read:packages credential is available.
 *
 * Run (JDK 11+; works on a plain JRE via the single-file source launcher):
 *   java tools/DomRemovalJvmTest.java
 * Exit 0 = all assertions pass; exit 1 = regression.
 */
public class DomRemovalJvmTest {

    static final String NS = "http://schemas.android.com/apk/res/android";
    static final String TARGET_PROP = "android.adservices.AD_SERVICES_CONFIG";
    static final String TARGET_PERM = "android.permission.ACCESS_ADSERVICES_AD_ID";
    static final String AD_ID_PERM = "com.google.android.gms.permission.AD_ID";
    static final String KEEP_PERM = "android.permission.INTERNET";
    static final String KEEP_PROP = "com.example.app.UNRELATED_PROPERTY";
    static final Set<String> PERMISSION_NAMES = new LinkedHashSet<>(Arrays.asList(
            TARGET_PERM,
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
            AD_ID_PERM,
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
            "android.permission.READ_BASIC_PHONE_STATE",
            "com.huawei.appmarket.service.commondata.permission.GET_COMMON_DATA"));
    static final Set<String> PROPERTY_NAMES = new LinkedHashSet<>(Arrays.asList(TARGET_PROP));
    static final Set<String> PERMISSION_TAGS = new LinkedHashSet<>(Arrays.asList(
            "uses-permission", "uses-permission-sdk-23"));

    static int failures = 0;

    public static void main(String[] args) throws Exception {
        // 1. Discovery: getElementsByTagName finds the nested property the
        //    pre-PR direct-child scan misses.
        Document d = parse(MANIFEST_NESTED);
        int directChildMatches = 0;
        NodeList kids = d.getDocumentElement().getChildNodes();
        for (int i = 0; i < kids.getLength(); i++) {
            Node n = kids.item(i);
            if (n instanceof Element && n.getNodeName().equals("property")
                    && TARGET_PROP.equals(name((Element) n))) directChildMatches++;
        }
        int docWide = countNamed(d, "property", TARGET_PROP);
        check(directChildMatches == 0 && docWide == 1,
                "1. nested <property> under <application>: pre-PR direct-child scan misses it, getElementsByTagName finds it");

        // 2. Removal via the patched algorithm: nested property + permission
        //    both removed, structure intact (structural counts, not substrings).
        Document d2 = parse(MANIFEST_NESTED);
        List<String> removed = runPatch(d2);
        check(removed.size() == 2 && removed.contains(TARGET_PERM) && removed.contains(TARGET_PROP)
                        && countNamed(d2, "property", TARGET_PROP) == 0
                        && countNamed(d2, "uses-permission", TARGET_PERM) == 0
                        && d2.getElementsByTagName("application").getLength() == 1
                        && d2.getElementsByTagName("manifest").getLength() == 1,
                "2. nested removal via parentNode.removeChild: matches gone (structural), document intact");

        // 3. The historical defect: manifest.removeChild(nestedNode) throws
        //    DOMException with code NOT_FOUND; the DOM is unchanged.
        Document d3 = parse(MANIFEST_NESTED);
        Element nested = firstNamed(d3, "property", TARGET_PROP);
        Short caughtCode = null;
        try {
            d3.getDocumentElement().removeChild(nested);
        } catch (DOMException e) {
            caughtCode = e.code;
        }
        check(caughtCode != null && caughtCode == DOMException.NOT_FOUND_ERR
                        && countNamed(d3, "property", TARGET_PROP) == 1
                        && nested.getParentNode() != null,
                "3. old manifest.removeChild(nestedNode) throws DOMException(NOT_FOUND); DOM unchanged");

        // 4. Multiple matching nested properties under different parents.
        Document d4 = parse(MANIFEST_MULTI_NESTED);
        List<String> r4 = runPatch(d4);
        check(r4.size() == 3 && countNamed(d4, "property", TARGET_PROP) == 0
                        && d4.getElementsByTagName("service").getLength() == 1
                        && countNamed(d4, "property", KEEP_PROP) == 1,
                "4. multiple matching nested properties (application + service): all removed; unrelated kept");

        // 5. Mixed root-level + nested matching properties: both removed.
        Document d5 = parse(MANIFEST_MIXED);
        List<String> r5 = runPatch(d5);
        check(r5.size() == 4 && countNamed(d5, "property", TARGET_PROP) == 0,
                "5. mixed root-level + nested matching properties: both removed (4 matches total)");

        // 6. Unrelated property and permission preserved — structurally
        //    attached to their parents after the removals.
        Element keptProp = firstNamed(d5, "property", KEEP_PROP);
        Element keptPerm = firstNamed(d5, "uses-permission", KEEP_PERM);
        check(keptProp != null && keptProp.getParentNode() != null
                        && keptPerm != null && keptPerm.getParentNode() != null,
                "6. unrelated property + permission preserved after removal (parent linkage intact)");

        // 7. Both permission tag variants matched and removed.
        check(countNamed(d5, "uses-permission", TARGET_PERM) == 0
                        && countNamed(d5, "uses-permission-sdk-23", AD_ID_PERM) == 0
                        && countNamed(d5, "uses-permission", KEEP_PERM) == 1,
                "7. both permission tag variants removed; unrelated permission kept");

        // 8. Namespace-prefix variation: android URI bound to prefix a: —
        //    the getAttributeNS fallback must resolve and remove the matches.
        Document d6 = parse(MANIFEST_NS_PREFIX);
        List<String> r6 = runPatch(d6);
        check(r6.size() == 2 && countNamed(d6, "property", TARGET_PROP) == 0
                        && countNamed(d6, "uses-permission", TARGET_PERM) == 0
                        && countNamed(d6, "uses-permission", KEEP_PERM) == 1,
                "8. namespace-prefix variation (a:name without android: prefix): fallback resolves, matches removed");

        System.out.println();
        if (failures > 0) {
            System.out.println(failures + " JVM DOM assertion(s) FAILED");
            System.exit(1);
        }
        System.out.println("All 8 JVM DOM assertions pass (org.w3c.dom semantics, single-file launcher).");
        System.exit(0);
    }

    // ---- algorithm mirror of RemoveAdTrackingPermissionsPatch.kt (post-PR) ----

    static List<String> runPatch(Document doc) {
        Element manifest = doc.getDocumentElement();
        List<Node> toRemove = new ArrayList<>();
        List<String> removedNames = new ArrayList<>();

        NodeList children = manifest.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node n = children.item(i);
            if (!(n instanceof Element)) continue;
            Element e = (Element) n;
            String name = name(e);
            if (PERMISSION_TAGS.contains(e.getTagName()) && PERMISSION_NAMES.contains(name)) {
                toRemove.add(e);
                removedNames.add(name);
            }
        }
        NodeList properties = doc.getElementsByTagName("property");
        for (int i = 0; i < properties.getLength(); i++) {
            Node n = properties.item(i);
            if (!(n instanceof Element)) continue;
            Element e = (Element) n;
            String name = name(e);
            if (PROPERTY_NAMES.contains(name)) {
                toRemove.add(e);
                removedNames.add(name);
            }
        }
        for (Node n : toRemove) {
            n.getParentNode().removeChild(n);   // the PR's node.parentNode?.removeChild(node)
        }
        return removedNames;
    }

    static String name(Element e) {
        String v = e.getAttribute("android:name");          // android: prefix first
        return v.isEmpty() ? e.getAttributeNS(NS, "name") : v; // namespace-qualified fallback
    }

    static int countNamed(Document doc, String tag, String value) {
        int c = 0;
        NodeList l = doc.getElementsByTagName(tag);
        for (int i = 0; i < l.getLength(); i++) {
            if (value.equals(name((Element) l.item(i)))) c++;
        }
        return c;
    }

    static Element firstNamed(Document doc, String tag, String value) {
        NodeList l = doc.getElementsByTagName(tag);
        for (int i = 0; i < l.getLength(); i++) {
            Element e = (Element) l.item(i);
            if (value.equals(name(e))) return e;
        }
        return null;
    }

    static Document parse(String xml) throws Exception {
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        f.setNamespaceAware(true);   // required for the getAttributeNS fallback path
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        return f.newDocumentBuilder()
                .parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
    }

    static void check(boolean ok, String label) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + label);
        if (!ok) failures++;
    }

    // ---- fixtures ----

    static final String MANIFEST_NESTED = manifest("android",
            "    <uses-permission android:name=\"" + TARGET_PERM + "\" />\n"
            + "    <application>\n"
            + "        <property android:name=\"" + TARGET_PROP + "\" />\n"
            + "    </application>\n");

    static final String MANIFEST_MULTI_NESTED = manifest("android",
            "    <uses-permission android:name=\"" + TARGET_PERM + "\" />\n"
            + "    <application>\n"
            + "        <property android:name=\"" + TARGET_PROP + "\" />\n"
            + "        <property android:name=\"" + KEEP_PROP + "\" />\n"
            + "        <service android:name=\"com.opera.some.Service\">\n"
            + "            <property android:name=\"" + TARGET_PROP + "\" />\n"
            + "        </service>\n"
            + "    </application>\n");

    static final String MANIFEST_MIXED = manifest("android",
            "    <uses-permission android:name=\"" + TARGET_PERM + "\" />\n"
            + "    <uses-permission-sdk-23 android:name=\"" + AD_ID_PERM + "\" />\n"
            + "    <uses-permission android:name=\"" + KEEP_PERM + "\" />\n"
            + "    <property android:name=\"" + TARGET_PROP + "\" />\n"
            + "    <application>\n"
            + "        <property android:name=\"" + TARGET_PROP + "\" />\n"
            + "        <property android:name=\"" + KEEP_PROP + "\" />\n"
            + "    </application>\n");

    static final String MANIFEST_NS_PREFIX = manifest("a",
            "    <uses-permission a:name=\"" + TARGET_PERM + "\" />\n"
            + "    <uses-permission a:name=\"" + KEEP_PERM + "\" />\n"
            + "    <application>\n"
            + "        <property a:name=\"" + TARGET_PROP + "\" />\n"
            + "    </application>\n");

    static String manifest(String prefix, String body) {
        return "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
                + "<manifest xmlns:" + prefix + "=\"" + NS + "\" package=\"com.opera.browser\">\n"
                + body
                + "</manifest>";
    }
}
