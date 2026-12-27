package tools.audit;

import com.reandroid.arsc.chunk.PackageBlock;
import com.reandroid.arsc.chunk.TableBlock;
import com.reandroid.arsc.chunk.TypeBlock;
import com.reandroid.arsc.chunk.xml.ResXmlAttribute;
import com.reandroid.arsc.chunk.xml.ResXmlDocument;
import com.reandroid.arsc.chunk.xml.ResXmlElement;
import com.reandroid.arsc.container.SpecTypePair;
import com.reandroid.arsc.value.Entry;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;

/**
 * The resource table differs from the official one only in its package name and {@code string/package_id}, own
 * permissions resolve and no owned identity keeps a vendor name. ARSCLib must agree with the raw reads.
 */
final class ResourceAudit {
    static final String MANIFEST = "AndroidManifest.xml";
    static final String TABLE = "resources.arsc";
    /** string/package_id. */
    private static final long PACKAGE_ID = 0x7f12027aL;
    static final String PACKAGE = "com.google.android.gms";
    static final String TARGET_PACKAGE = "app.revanced.android.gms";
    private static final String VENDOR_GOOGLE = "com.google";
    private static final String VENDOR_MICROG = "org.microg";

    private ResourceAudit() {
    }

    /** Every XML document and the table read twice, then the checks that a list of changes does not make by itself. */
    static void check(ZipArchive in, ZipArchive out, PatchProfile profile, Consumer<String> report) {
        for (ZipArchive side : List.of(in, out)) {
            for (String name : side.order) {
                if (!name.equals(MANIFEST) && !(name.startsWith("res/") && name.endsWith(".xml"))) continue;
                byte[] data = side.entries.get(name).data();
                crossCheck(name, data, BinaryXml.read(name, data));
            }
        }
        byte[] before = in.entries.get(TABLE).data();
        byte[] after = out.entries.get(TABLE).data();
        ArscTable tin = ArscTable.read(before);
        ArscTable tout = ArscTable.read(after);
        String target = profile == PatchProfile.ALONE ? PACKAGE : TARGET_PACKAGE;
        compareTables(tin, tout, target, report);
        crossCheck(before, tin);
        crossCheck(after, tout);
        // Without the companion microG keeps its own names, and the list shows every change of the manifest.
        if (profile == PatchProfile.ALONE) return;
        BinaryXml manifest = BinaryXml.read(MANIFEST, out.entries.get(MANIFEST).data());
        guards(manifest, report);
        ownedIdentities(manifest, report);
    }

    /** The element's android:name string, or empty. */
    static String owner(BinaryXml.Node node) {
        for (BinaryXml.Attribute attribute : node.attrs()) {
            if (attribute.resourceId() == 0x01010003L && attribute.string() != null) return attribute.string();
        }
        return "";
    }

    static void compareTables(ArscTable in, ArscTable out, String target, Consumer<String> report) {
        String c = "table/semantic";
        int packageId = 0;
        // The global value pool keeps every input string at its index and gains exactly one appended string,
        // the package_id target (ruling resources-4).
        int pool = in.values.strings.size();
        AuditFailure.require(!in.values.strings.contains(TARGET_PACKAGE), c, "input value pool already holds " + TARGET_PACKAGE);
        List<String> strings = new ArrayList<>(in.values.strings);
        if (!target.equals(PACKAGE)) strings.add(target);
        AuditFailure.require(out.values.strings.equals(strings), c, "value string pool is not the input's " + pool
                + " strings plus an appended new name (output holds " + out.values.strings.size() + ")");
        AuditFailure.require(in.values.styles.equals(out.values.styles), c, "value string pool styles differ");
        AuditFailure.require(in.values.utf8 == out.values.utf8 && in.values.sorted == out.values.sorted, c, "value pool flags");
        ArscTable.Package a = in.single();
        ArscTable.Package b = out.single();
        AuditFailure.require(a.id == 0x7f && b.id == 0x7f, c, "package id " + a.id + " -> " + b.id);
        AuditFailure.require(a.name.equals(PACKAGE), c, "input package name " + a.name);
        AuditFailure.require(b.name.equals(target), c, "output package name " + b.name + ", expected " + target);
        AuditFailure.require(a.headerSize == b.headerSize && a.typeIdOffset == b.typeIdOffset, c, "package header size/typeIdOffset");
        // ResTable_package lastPublicType/lastPublicKey (decision, see answers): either unchanged, or exactly
        // the pinned ARSCLib writer's value, which stores the type/key pool sizes there
        // (com.reandroid.arsc.header.PackageHeader typeStringPoolCount/specStringPoolCount) when the input holds 0.
        headerField(c, "lastPublicType", a.lastPublicType, b.lastPublicType, b.typeStrings.strings.size());
        headerField(c, "lastPublicKey", a.lastPublicKey, b.lastPublicKey, b.keyStrings.strings.size());
        AuditFailure.require(a.typeStrings.strings.equals(b.typeStrings.strings) && a.typeStrings.styles.equals(b.typeStrings.styles),
                c, "type string pool differs");
        AuditFailure.require(a.keyStrings.strings.equals(b.keyStrings.strings) && a.keyStrings.styles.equals(b.keyStrings.styles),
                c, "key string pool differs");
        // The flags of every pool are kept: SORTED_FLAG changes how a pool is searched (ResourceTypes.h), UTF8_FLAG how it is read.
        AuditFailure.require(a.typeStrings.utf8 == b.typeStrings.utf8 && a.typeStrings.sorted == b.typeStrings.sorted, c,
                "type string pool flags");
        AuditFailure.require(a.keyStrings.utf8 == b.keyStrings.utf8 && a.keyStrings.sorted == b.keyStrings.sorted, c,
                "key string pool flags");
        AuditFailure.require(a.specs.keySet().equals(b.specs.keySet()), c, "type spec ids differ");
        for (int id : a.specs.keySet()) {
            AuditFailure.require(Arrays.equals(a.specs.get(id), b.specs.get(id)), c, "type spec " + id + " flags differ");
        }
        AuditFailure.require(a.types.keySet().equals(b.types.keySet()), c, "type/configuration set differs: "
                + diff(a.types.keySet(), b.types.keySet()));
        // Older Android versions can't read the compact encodings.
        AuditFailure.require(a.encodings.equals(b.encodings), c, "type encodings differ");
        for (String key : a.types.keySet()) {
            Map<Integer, ArscTable.Entry> x = a.types.get(key);
            Map<Integer, ArscTable.Entry> y = b.types.get(key);
            AuditFailure.require(x.keySet().equals(y.keySet()), c, "entries of " + key + " differ: " + diff(x.keySet(), y.keySet()));
            for (int index : x.keySet()) {
                String before = resolved(x.get(index), in.values, c);
                String after = resolved(y.get(index), out.values, c);
                long id = 0x7f000000L | (long) Integer.parseInt(key.substring(0, 2), 16) << 16 | index;
                if (id == PACKAGE_ID) {
                    packageId++;
                    AuditFailure.require(key.substring(3 + 8).matches("0*"), c, "string/package_id outside the default configuration: " + key);
                    String stock = before.replace("s:" + PACKAGE, "s:" + target);
                    AuditFailure.require(before.contains("s:" + PACKAGE + " ") && after.equals(stock), c,
                            "string/package_id " + before + " -> " + after + ", expected the string " + target);
                    continue;
                }
                AuditFailure.require(before.equals(after), c, "entry " + index + " of " + key + ": " + before + " -> " + after);
            }
        }
        AuditFailure.require(packageId == 1, c, "string/package_id in " + packageId + " configurations, expected 1");
        AuditFailure.require(a.other.equals(b.other), c, "library/overlayable/staged-alias chunks differ");
        report.accept("table: package 0x7f " + a.name + " -> " + b.name + ", " + b.entryCount() + " entries in "
                + b.typeChunks + " type chunks, " + b.specs.size() + " specs, pools " + in.values.strings.size() + "+" + (strings.size() - pool) + "/"
                + b.typeStrings.strings.size() + "/" + b.keyStrings.strings.size() + "; only string/package_id -> " + target
                + " changed (values compared by resolved string); lastPublicType "
                + a.lastPublicType + "->" + b.lastPublicType + ", lastPublicKey " + a.lastPublicKey + "->" + b.lastPublicKey);
    }

    /**
     * An entry with its string values resolved: flags, key, parent and every value or bag item as
     * {@code s:<string>} or {@code tTT:DDDDDDDD}, so indices into the value pool never count, only strings.
     */
    static String resolved(ArscTable.Entry e, StringPool pool, String c) {
        StringBuilder s = new StringBuilder(String.format("flags=%x key=%d", e.flags(), e.key()));
        if (e.map() == null) return s.append(" value=").append(token(e.value().type(), e.value().data(), pool, c)).append(' ').toString();
        s.append(String.format(" parent=%08x map=", e.parent()));
        for (long[] m : e.map()) s.append(String.format("[%08x ", m[0])).append(token((int) m[1], m[2], pool, c)).append("] ");
        return s.toString();
    }

    private static String token(int type, long data, StringPool pool, String c) {
        if (type == BinaryXml.TYPE_STRING) {
            String v = pool.at(data, c);
            AuditFailure.require(v != null, c, "string value without a string");
            return "s:" + v;
        }
        return String.format("t%02x:%08x", type, data);
    }

    private static void headerField(String c, String field, long before, long after, int poolSize) {
        AuditFailure.require(after == before || (before == 0 && after == poolSize), c,
                field + " " + before + " -> " + after + " (allowed: unchanged, or 0 -> pool size " + poolSize + ")");
    }

    private static <T extends Comparable<T>> String diff(Set<T> a, Set<T> b) {
        Set<T> gone = new TreeSet<>(a);
        gone.removeAll(b);
        Set<T> added = new TreeSet<>(b);
        added.removeAll(a);
        return "removed " + first(gone) + ", added " + first(added);
    }

    private static String first(Set<?> set) {
        List<Object> list = new ArrayList<>(set);
        return list.size() <= 5 ? list.toString() : list.subList(0, 5) + "… (" + list.size() + ")";
    }

    /** Every permission in this app's own namespace that a component or request names is declared here. */
    static void guards(BinaryXml manifest, Consumer<String> report) {
        String c = "resources/guard";
        Set<String> declared = new HashSet<>();
        for (BinaryXml.Node node : manifest.nodes) {
            if (node.kind() == BinaryXml.START_ELEMENT && node.path().equals("manifest/permission")) declared.add(owner(node));
        }
        int owned = 0;
        for (BinaryXml.Node node : manifest.nodes) {
            if (node.kind() != BinaryXml.START_ELEMENT) continue;
            for (BinaryXml.Attribute a : node.attrs()) {
                boolean guard = Set.of("permission", "readPermission", "writePermission").contains(a.name());
                boolean request = node.path().equals("manifest/uses-permission") && a.name().equals("name");
                if ((!guard && !request) || a.string() == null) continue;
                String value = a.string();
                AuditFailure.require(!value.startsWith(VENDOR_GOOGLE) && !value.startsWith(VENDOR_MICROG), c, node.path() + " keeps " + value);
                if (!value.startsWith("app.revanced")) continue;
                AuditFailure.require(declared.contains(value), c, node.path() + " " + a.name() + " " + value + " resolves to no declaration");
                owned++;
            }
        }
        report.accept("guards: " + owned + " own references resolve to " + declared.size() + " declarations");
    }

    /** No owned identity slot holds com.google / org.microg: package, declarations, authorities, processes, libraries, account types. */
    static void ownedIdentities(BinaryXml manifest, Consumer<String> report) {
        int slots = 0;
        for (BinaryXml xml : List.of(manifest)) {
            for (BinaryXml.Node node : xml.nodes) {
                if (node.kind() != BinaryXml.START_ELEMENT) continue;
                for (BinaryXml.Attribute a : node.attrs()) {
                    if (a.string() == null) continue;
                    String n = a.name();
                    boolean slot = (node.path().equals("manifest") && n.equals("package"))
                            || (n.equals("name") && (node.path().equals("manifest/permission")
                                    || node.path().equals("manifest/permission-group")
                                    || node.path().equals("manifest/permission-tree")
                                    || node.path().equals("manifest/application/library")))
                            || n.equals("authorities") || n.equals("process") || n.equals("accountType")
                            || n.equals("sharedUserId") || n.equals("permissionGroup") || n.equals("targetPackage");
                    if (!slot) continue;
                    slots++;
                    for (String part : a.string().split(";", -1)) {
                        AuditFailure.require(!part.contains(VENDOR_GOOGLE) && !part.contains(VENDOR_MICROG),
                                "resources/residual-owned", xml.document + " " + node.path() + " " + n + " = " + part);
                    }
                }
            }
        }
        report.accept("owned identity slots without vendor names: " + slots);
    }

    /** ARSCLib must read the same elements, attribute names and resource IDs, in order, as the raw read. */
    static void crossCheck(String doc, byte[] bytes, BinaryXml raw) {
        String c = "xml/arsclib " + doc;
        ResXmlDocument document = new ResXmlDocument();
        try {
            document.readBytes(new ByteArrayInputStream(bytes));
        } catch (IOException | RuntimeException e) {
            throw new AuditFailure(c, "ARSCLib cannot read the document: " + e);
        }
        List<BinaryXml.Node> starts = new ArrayList<>();
        for (BinaryXml.Node node : raw.nodes) if (node.kind() == BinaryXml.START_ELEMENT) starts.add(node);
        Iterator<?> elements = document.recursiveElements();
        int i = 0;
        while (elements.hasNext()) {
            ResXmlElement element = (ResXmlElement) elements.next();
            AuditFailure.require(i < starts.size(), c, "ARSCLib reads more elements than the raw read");
            BinaryXml.Node node = starts.get(i++);
            AuditFailure.require(node.name().equals(element.getName()), c, "element " + i + ": " + element.getName() + " vs " + node.name());
            AuditFailure.require(element.getAttributeCount() == node.attrs().size(), c, "attribute count of " + node.path());
            Iterator<ResXmlAttribute> attributes = element.getAttributes();
            int j = 0;
            while (attributes.hasNext()) {
                ResXmlAttribute attribute = attributes.next();
                BinaryXml.Attribute a = node.attrs().get(j++);
                AuditFailure.require((attribute.getNameId() & 0xFFFFFFFFL) == a.resourceId(), c,
                        "resource ID of " + node.path() + " " + a.name());
                AuditFailure.require(a.resourceId() != 0 || a.name().equals(attribute.getName()), c,
                        "name of " + node.path() + " " + a.name());
            }
        }
        AuditFailure.require(i == starts.size(), c, "ARSCLib reads " + i + " elements, raw " + starts.size());
    }

    /** ARSCLib must read the same package id, name and number of defined entries as the raw read. */
    static void crossCheck(byte[] bytes, ArscTable raw) {
        String c = "table/arsclib";
        TableBlock table;
        try {
            table = TableBlock.load(new ByteArrayInputStream(bytes));
        } catch (IOException | RuntimeException e) {
            throw new AuditFailure(c, "ARSCLib cannot read the table: " + e);
        }
        AuditFailure.require(table.size() == raw.packages.size(), c, "package count");
        ArscTable.Package p = raw.single();
        PackageBlock block = table.iterator().next();
        AuditFailure.require(block.getId() == p.id && p.name.equals(block.getName()), c, "package id/name");
        int entries = 0;
        int chunks = 0;
        for (SpecTypePair pair : block.listSpecTypePairs()) {
            for (TypeBlock type : pair) {
                chunks++;
                for (Entry entry : type) if (entry != null && !entry.isNull()) entries++;
            }
        }
        AuditFailure.require(entries == p.entryCount() && chunks == p.typeChunks, c,
                "ARSCLib reads " + entries + " entries in " + chunks + " chunks, raw " + p.entryCount() + "/" + p.typeChunks);
    }
}
