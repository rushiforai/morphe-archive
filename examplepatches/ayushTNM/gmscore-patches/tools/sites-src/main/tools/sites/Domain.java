package tools.sites;

import com.reandroid.arsc.chunk.TableBlock;
import com.reandroid.arsc.chunk.xml.ResXmlAttribute;
import com.reandroid.arsc.chunk.xml.ResXmlDocument;
import com.reandroid.arsc.chunk.xml.ResXmlElement;
import com.reandroid.arsc.model.ResourceEntry;
import com.reandroid.arsc.value.DataType;
import com.reandroid.arsc.value.Entry;
import com.reandroid.arsc.value.ResValue;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * The literal baseline of the counts domain, built from the contract's exact row rules and the declarations of the
 * verified input (Namespace interface, Ledger v1). It never reads the Kotlin Namespace, a ledger or patched output.
 */
final class Domain {
    private static final String ANDROID = "http://schemas.android.com/apk/res/android";
    private static final String GOOGLE = "com.google";
    private static final String MICROG = "org.microg";
    private static final String SUBSCRIBED_FEEDS = "subscribedfeeds";
    private static final String GSERVICES_TARGET = Pins.BASE + ".android.gsf.gservices";
    private static final List<String> URI_SUFFIXES = List.of("", "/", "/main", "/override");
    private static final List<String> CONDITIONAL_SELF_ALIASES = List.of("com.google.android.gsf", "org.microg.gms");

    /** Each source literal and its only allowed target: the union of all Namespace maps and dexTargets pairs. */
    final Map<String, String> targets;

    /** The whole counts domain: both sides of every pair and the probes (site literals are added by the checker). */
    final TreeSet<String> values;

    /** The input's application ID. */
    final String packageName;

    /** android:name of every application-level meta-data element of the input manifest (ruling bytecode-1 Q2 rule 2). */
    final Set<String> applicationMetaData = new TreeSet<>();

    private byte[] manifestBytes = new byte[0];

    /**
     * True when [key] may be an application meta-data key of the input: a parsed application-level meta-data name, or
     * its UTF-8 or UTF-16LE bytes anywhere in the binary manifest (conservative raw check).
     */
    boolean metaDataKeyMayExist(String key) {
        if (applicationMetaData.contains(key)) return true;
        return contains(manifestBytes, key.getBytes(java.nio.charset.StandardCharsets.UTF_8))
                || contains(manifestBytes, key.getBytes(java.nio.charset.StandardCharsets.UTF_16LE));
    }

    private static boolean contains(byte[] hay, byte[] needle) {
        outer:
        for (int i = 0; i + needle.length <= hay.length; i++) {
            for (int j = 0; j < needle.length; j++) if (hay[i + j] != needle[j]) continue outer;
            return true;
        }
        return false;
    }

    private Domain(Map<String, String> targets, String packageName) {
        this.targets = Collections.unmodifiableMap(targets);
        this.packageName = packageName;
        TreeSet<String> all = new TreeSet<>();
        targets.forEach((source, target) -> {
            all.add(source);
            all.add(target);
        });
        all.addAll(Pins.PROBES);
        this.values = all;
    }

    /** Builds the domain from the manifest, table and authenticator registrations of [apk]. */
    static Domain of(Input apk) throws IOException {
        ResXmlDocument manifest = xml(apk.entry("AndroidManifest.xml"));
        TableBlock table = TableBlock.load(new ByteArrayInputStream(apk.entry("resources.arsc")));
        ResXmlElement root = manifest.getDocumentElement();
        require("manifest".equals(root.getName()), "manifest root");
        String packageName = attribute(root, null, "package");
        require(packageName != null, "manifest package");

        Map<String, String> union = new LinkedHashMap<>();
        put(union, packageName, Pins.PACKAGE);

        List<String> accounts = new ArrayList<>();
        List<String> authorities = new ArrayList<>();
        List<String> permissions = new ArrayList<>();
        List<String> groups = new ArrayList<>();
        List<String> trees = new ArrayList<>();
        List<String> processes = new ArrayList<>();
        List<String> libraries = new ArrayList<>();
        List<String> metaData = new ArrayList<>();
        for (Visit visit : elements(root, "manifest")) {
            ResXmlElement element = visit.element;
            switch (visit.path) {
                case "manifest/permission" -> permissions.add(name(element));
                case "manifest/permission-group" -> groups.add(name(element));
                case "manifest/permission-tree" -> trees.add(name(element));
                case "manifest/application/library" -> libraries.add(name(element));
                case "manifest/application/provider" -> {
                    String value = attribute(element, ANDROID, "authorities");
                    require(value != null, "provider authorities");
                    for (String authority : value.split(";")) authorities.add(authority);
                }
                case "manifest/application/meta-data" -> metaData.add(name(element));
                case "manifest/application/service/meta-data" -> {
                    if ("android.accounts.AccountAuthenticator".equals(name(element))) {
                        accounts.add(accountType(apk, table, element));
                    }
                }
                default -> {}
            }
            String process = attribute(element, ANDROID, "process");
            if (process != null && !process.startsWith(":")) processes.add(process);
        }

        require(accounts.size() == 2, "two authenticators");
        for (String account : accounts) put(union, account, leading(account, GOOGLE));
        for (String authority : authorities) {
            put(union, authority, authority.equals(SUBSCRIBED_FEEDS) ? Pins.BASE + ".android.gsf." + authority : leading(authority, GOOGLE));
        }
        for (String permission : permissions) put(union, permission, owned(permission));
        for (String group : groups) put(union, group, owned(group));
        for (String tree : trees) put(union, tree, owned(tree));
        require(processes.size() >= 1 && new TreeSet<>(processes).size() == 1, "one shared process name");
        put(union, processes.get(0), Pins.BASE + ".unstable");
        require(libraries.size() == 1, "one library");
        put(union, libraries.get(0), Pins.PACKAGE);

        require(trees.size() == 1, "one tree");
        put(union, trees.get(0) + ".", owned(trees.get(0)) + ".");
        String defaultAccount = accounts.stream().filter(GOOGLE::equals).findFirst().orElse(null);
        require(defaultAccount != null && accounts.contains(defaultAccount + ".work"), "default and work account types");
        put(union, defaultAccount + ".", leading(defaultAccount, GOOGLE) + ".");
        String gservices = null;
        for (String authority : authorities) if (union.get(authority).equals(GSERVICES_TARGET)) gservices = authority;
        require(gservices != null, "gservices authority");
        for (String suffix : URI_SUFFIXES) put(union, "content://" + gservices + suffix, "content://" + GSERVICES_TARGET + suffix);
        for (String alias : CONDITIONAL_SELF_ALIASES) put(union, alias, Pins.PACKAGE);
        Domain domain = new Domain(union, packageName);
        domain.applicationMetaData.addAll(metaData);
        domain.manifestBytes = apk.entry("AndroidManifest.xml").clone();
        return domain;
    }

    /** Target of [source] when it is a domain source key, else null. */
    String target(String source) {
        return targets.get(source);
    }

    private static void put(Map<String, String> union, String source, String target) {
        String previous = union.putIfAbsent(source, target);
        require(previous == null || previous.equals(target), "conflicting targets for one source key");
    }

    private static String leading(String source, String prefix) {
        require(source.equals(prefix) || source.startsWith(prefix + "."), "unexpected source key");
        return Pins.BASE + source.substring(prefix.length());
    }

    private static String owned(String source) {
        return leading(source, source.startsWith(MICROG + ".") ? MICROG : GOOGLE);
    }

    /** The account type of the authenticator registration a manifest meta-data element names through the table. */
    private static String accountType(Input apk, TableBlock table, ResXmlElement metaData) throws IOException {
        ResXmlAttribute resource = attributeNode(metaData, ANDROID, "resource");
        require(resource != null && resource.getDataType() == DataType.REFERENCE, "authenticator resource reference");
        ResourceEntry entry = table.getResource(resource.getData());
        require(entry != null, "authenticator resource entry");
        List<String> paths = new ArrayList<>();
        for (Iterator<Entry> it = entry.iterator(); it.hasNext(); ) {
            Entry value = it.next();
            if (value == null || value.isNull()) continue;
            ResValue resValue = value.getResValue();
            require(resValue != null && resValue.getDataType() == DataType.STRING, "authenticator path");
            paths.add(resValue.getDataAsString());
        }
        require(paths.size() == 1, "one authenticator path");
        ResXmlElement root = xml(apk.entry(paths.get(0))).getDocumentElement();
        require("account-authenticator".equals(root.getName()), "authenticator root");
        String type = attribute(root, ANDROID, "accountType");
        require(type != null, "authenticator account type");
        return type;
    }

    record Visit(String path, ResXmlElement element) {}

    /** Every element under [root] with its exact tag path, in document order. */
    static List<Visit> elements(ResXmlElement root, String rootPath) {
        List<Visit> out = new ArrayList<>();
        out.add(new Visit(rootPath, root));
        for (Iterator<ResXmlElement> it = root.getElements(); it.hasNext(); ) {
            ResXmlElement child = it.next();
            out.addAll(elements(child, rootPath + "/" + child.getName()));
        }
        return out;
    }

    private static String name(ResXmlElement element) {
        String value = attribute(element, ANDROID, "name");
        require(value != null, "android:name");
        return value;
    }

    private static ResXmlAttribute attributeNode(ResXmlElement element, String uri, String name) {
        ResXmlAttribute found = null;
        for (Iterator<ResXmlAttribute> it = element.getAttributes(); it.hasNext(); ) {
            ResXmlAttribute attribute = it.next();
            String attributeUri = attribute.getUri();
            boolean sameUri = uri == null ? attributeUri == null || attributeUri.isEmpty() : uri.equals(attributeUri);
            if (sameUri && name.equals(attribute.getName(false))) {
                require(found == null, "duplicate attribute " + name);
                found = attribute;
            }
        }
        return found;
    }

    /** A string-typed attribute value, or null when absent. Any other type fails. */
    private static String attribute(ResXmlElement element, String uri, String name) {
        ResXmlAttribute attribute = attributeNode(element, uri, name);
        if (attribute == null) return null;
        require(attribute.getDataType() == DataType.STRING, "string attribute " + name);
        return attribute.getDataAsString();
    }

    private static ResXmlDocument xml(byte[] bytes) throws IOException {
        ResXmlDocument document = new ResXmlDocument();
        document.readBytes(new ByteArrayInputStream(bytes));
        return document;
    }

    private static void require(boolean condition, String what) {
        if (!condition) throw new IllegalStateException("domain: unexpected input structure: " + what);
    }
}
