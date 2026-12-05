package dev.vortexnode.sbrowserx.extension.webapk;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SBrowserXWebApkManifestWriter {
    private static final String ANDROID_NS = "http://schemas.android.com/apk/res/android";

    private static final int TYPE_STRING = 0x03;
    private static final int TYPE_REFERENCE = 0x01;
    private static final int TYPE_INT_DEC = 0x10;
    private static final int TYPE_INT_BOOLEAN = 0x12;

    // Resource IDs in android.R.attr (must match first N strings in StringPool)
    private static final String[] ATTR_NAMES = {
        "theme",                    // 0x01010000
        "label",                    // 0x01010001
        "icon",                     // 0x01010002
        "name",                     // 0x01010003
        "exported",                 // 0x01010010
        "excludeFromRecents",       // 0x01010017
        "launchMode",               // 0x0101001d
        "value",                    // 0x01010024
        "resource",                 // 0x01010025
        "scheme",                   // 0x01010027
        "host",                     // 0x01010028
        "pathPrefix",               // 0x0101002a
        "minSdkVersion",            // 0x0101020c
        "versionCode",              // 0x0101021b
        "versionName",              // 0x0101021c
        "targetSdkVersion",         // 0x01010270
        "compileSdkVersion",        // 0x01010572
        "compileSdkVersionCodename" // 0x01010573
    };

    private static final int[] ATTR_RES_IDS = {
        0x01010000,
        0x01010001,
        0x01010002,
        0x01010003,
        0x01010010,
        0x01010017,
        0x0101001d,
        0x01010024,
        0x01010025,
        0x01010027,
        0x01010028,
        0x0101002a,
        0x0101020c,
        0x0101021b,
        0x0101021c,
        0x01010270,
        0x01010572,
        0x01010573
    };

    public static final class WebApkConfig {
        public String packageName;
        public String runtimeHost;
        public String name;
        public String shortName;
        public String startUrl;
        public String scope;
        public String manifestUrl;
        public String displayMode = "standalone";
        public String orientation = "natural";
        public long themeColor = 0L;
        public long backgroundColor = 0L;
        public String scopeScheme;
        public String scopeHost;
        public String scopePathPrefix;
    }

    private static final class Attr {
        final String ns;
        final String name;
        final int type;
        final int intData;
        final String strData;

        Attr(String ns, String name, String strData) {
            this.ns = ns;
            this.name = name;
            this.type = TYPE_STRING;
            this.intData = 0;
            this.strData = strData != null ? strData : "";
        }

        Attr(String ns, String name, int type, int intData) {
            this.ns = ns;
            this.name = name;
            this.type = type;
            this.intData = intData;
            this.strData = null;
        }
    }

    private static final class Pool {
        final Map<String, Integer> map = new LinkedHashMap<>();
        final List<String> list = new ArrayList<>();

        Pool() {
            for (String s : ATTR_NAMES) {
                intern(s);
            }
        }

        int intern(String s) {
            if (s == null) return -1;
            Integer existing = map.get(s);
            if (existing != null) return existing;
            int idx = list.size();
            list.add(s);
            map.put(s, idx);
            return idx;
        }
    }

    private SBrowserXWebApkManifestWriter() {}

    public static byte[] buildManifest(WebApkConfig cfg) throws IOException {
        Pool pool = new Pool();
        ByteArrayOutputStream tree = new ByteArrayOutputStream();

        int nsPrefix = pool.intern("android");
        int nsUri = pool.intern(ANDROID_NS);

        writeStartNamespace(tree, nsPrefix, nsUri);

        // <manifest ...>
        List<Attr> manifestAttrs = new ArrayList<>();
        manifestAttrs.add(new Attr(ANDROID_NS, "versionCode", TYPE_INT_DEC, 1));
        manifestAttrs.add(new Attr(ANDROID_NS, "versionName", "1.0"));
        manifestAttrs.add(new Attr(ANDROID_NS, "compileSdkVersion", TYPE_INT_DEC, 34));
        manifestAttrs.add(new Attr(ANDROID_NS, "compileSdkVersionCodename", "14"));
        manifestAttrs.add(new Attr(null, "package", cfg.packageName));
        writeStartTag(tree, pool, "manifest", manifestAttrs);

        // <uses-sdk .../>
        List<Attr> sdkAttrs = new ArrayList<>();
        sdkAttrs.add(new Attr(ANDROID_NS, "minSdkVersion", TYPE_INT_DEC, 26));
        sdkAttrs.add(new Attr(ANDROID_NS, "targetSdkVersion", TYPE_INT_DEC, 34));
        writeStartTag(tree, pool, "uses-sdk", sdkAttrs);
        writeEndTag(tree, pool, "uses-sdk");

        // <queries><package android:name="..."/></queries>
        writeStartTag(tree, pool, "queries", null);
        List<Attr> qPkgAttrs = new ArrayList<>();
        qPkgAttrs.add(new Attr(ANDROID_NS, "name", cfg.runtimeHost));
        writeStartTag(tree, pool, "package", qPkgAttrs);
        writeEndTag(tree, pool, "package");
        writeEndTag(tree, pool, "queries");

        // <application ...>
        String appLabel = (cfg.shortName != null && !cfg.shortName.isEmpty()) ? cfg.shortName : cfg.name;
        List<Attr> appAttrs = new ArrayList<>();
        appAttrs.add(new Attr(ANDROID_NS, "label", appLabel));
        appAttrs.add(new Attr(ANDROID_NS, "icon", TYPE_REFERENCE, SBrowserXWebApkTemplate.ICON_RES_ID));
        writeStartTag(tree, pool, "application", appAttrs);

        // Meta-data entries required by TerraceWebApkIntentDataProviderFactory
        writeMetaInt(tree, pool, "com.sec.terrace.browser.webapk.shell_apk.shellApkVersion", 6);
        writeMetaStr(tree, pool, "com.sec.terrace.browser.webapk.shell_apk.runtimeHost", cfg.runtimeHost);
        writeMetaStr(tree, pool, "com.sec.terrace.browser.webapk.shell_apk.startUrl", cfg.startUrl);
        writeMetaStr(tree, pool, "com.sec.terrace.browser.webapk.shell_apk.scope", cfg.scope);
        writeMetaStr(tree, pool, "com.sec.terrace.browser.webapk.shell_apk.name", cfg.name);
        writeMetaStr(tree, pool, "com.sec.terrace.browser.webapk.shell_apk.shortName", appLabel);
        writeMetaStr(tree, pool, "com.sec.terrace.browser.webapk.shell_apk.displayMode", cfg.displayMode);
        writeMetaStr(tree, pool, "org.chromium.content_public.common.orientation", cfg.orientation);
        writeMetaStr(tree, pool, "com.sec.terrace.browser.webapk.shell_apk.webManifestUrl", cfg.manifestUrl);
        if (cfg.themeColor != 0L) {
            writeMetaStr(tree, pool, "com.sec.terrace.browser.webapk.shell_apk.themeColor", cfg.themeColor + "L");
        }
        if (cfg.backgroundColor != 0L) {
            writeMetaStr(tree, pool, "com.sec.terrace.browser.webapk.shell_apk.backgroundColor", cfg.backgroundColor + "L");
        }
        writeMetaRef(tree, pool, "com.sec.terrace.browser.webapk.shell_apk.iconId", SBrowserXWebApkTemplate.ICON_RES_ID);
        writeMetaRef(tree, pool, "com.sec.terrace.browser.webapk.shell_apk.splashId", SBrowserXWebApkTemplate.ICON_RES_ID);

        // <activity MainActivity>
        List<Attr> actAttrs = new ArrayList<>();
        actAttrs.add(new Attr(ANDROID_NS, "theme", TYPE_REFERENCE, 0x01030010)); // @android:style/Theme.Translucent.NoTitleBar
        actAttrs.add(new Attr(ANDROID_NS, "name", "org.chromium.webapk.shell_apk.MainActivity"));
        actAttrs.add(new Attr(ANDROID_NS, "exported", TYPE_INT_BOOLEAN, -1));
        actAttrs.add(new Attr(ANDROID_NS, "excludeFromRecents", TYPE_INT_BOOLEAN, -1));
        actAttrs.add(new Attr(ANDROID_NS, "launchMode", TYPE_INT_DEC, 2)); // singleTask
        writeStartTag(tree, pool, "activity", actAttrs);

        // Launcher intent-filter
        writeStartTag(tree, pool, "intent-filter", null);
        writeSimpleNameTag(tree, pool, "action", "android.intent.action.MAIN");
        writeSimpleNameTag(tree, pool, "category", "android.intent.category.LAUNCHER");
        writeEndTag(tree, pool, "intent-filter");

        // WebAPK VIEW intent-filter (required by TinWebApkValidator.canWebApkHandleUrl)
        if (cfg.scopeScheme != null && cfg.scopeHost != null && !cfg.scopeHost.isEmpty()) {
            writeStartTag(tree, pool, "intent-filter", null);
            writeSimpleNameTag(tree, pool, "action", "android.intent.action.VIEW");
            writeSimpleNameTag(tree, pool, "category", "android.intent.category.DEFAULT");
            writeSimpleNameTag(tree, pool, "category", "android.intent.category.BROWSABLE");
            writeSimpleNameTag(tree, pool, "category", "android.intent.category.WEBAPK");
            List<Attr> dataAttrs = new ArrayList<>();
            dataAttrs.add(new Attr(ANDROID_NS, "scheme", cfg.scopeScheme));
            dataAttrs.add(new Attr(ANDROID_NS, "host", cfg.scopeHost));
            dataAttrs.add(new Attr(ANDROID_NS, "pathPrefix",
                    (cfg.scopePathPrefix != null && !cfg.scopePathPrefix.isEmpty()) ? cfg.scopePathPrefix : "/"));
            writeStartTag(tree, pool, "data", dataAttrs);
            writeEndTag(tree, pool, "data");
            writeEndTag(tree, pool, "intent-filter");
        }

        writeEndTag(tree, pool, "activity");

        // <service IdentityService>
        List<Attr> idSrvAttrs = new ArrayList<>();
        idSrvAttrs.add(new Attr(ANDROID_NS, "name", "org.chromium.webapk.shell_apk.IdentityService"));
        idSrvAttrs.add(new Attr(ANDROID_NS, "exported", TYPE_INT_BOOLEAN, -1));
        writeStartTag(tree, pool, "service", idSrvAttrs);
        writeStartTag(tree, pool, "intent-filter", null);
        writeSimpleNameTag(tree, pool, "action", "org.webapk.IDENTITY_SERVICE_API");
        writeEndTag(tree, pool, "intent-filter");
        writeEndTag(tree, pool, "service");

        // <service WebApkService>
        List<Attr> apiSrvAttrs = new ArrayList<>();
        apiSrvAttrs.add(new Attr(ANDROID_NS, "name", "org.chromium.webapk.shell_apk.WebApkService"));
        apiSrvAttrs.add(new Attr(ANDROID_NS, "exported", TYPE_INT_BOOLEAN, -1));
        writeStartTag(tree, pool, "service", apiSrvAttrs);
        writeStartTag(tree, pool, "intent-filter", null);
        writeSimpleNameTag(tree, pool, "action", "android.intent.category.WEBAPK_API");
        writeEndTag(tree, pool, "intent-filter");
        writeEndTag(tree, pool, "service");

        writeEndTag(tree, pool, "application");
        writeEndTag(tree, pool, "manifest");
        writeEndNamespace(tree, nsPrefix, nsUri);

        byte[] stringPoolChunk = buildStringPool(pool.list);
        byte[] resMapChunk = buildResourceMap();
        byte[] treeBytes = tree.toByteArray();

        int totalSize = 8 + stringPoolChunk.length + resMapChunk.length + treeBytes.length;
        ByteBuffer out = ByteBuffer.allocate(totalSize).order(ByteOrder.LITTLE_ENDIAN);
        out.putShort((short) 0x0003); // RES_XML_TYPE
        out.putShort((short) 0x0008);
        out.putInt(totalSize);
        out.put(stringPoolChunk);
        out.put(resMapChunk);
        out.put(treeBytes);
        return out.array();
    }

    private static void writeMetaStr(ByteArrayOutputStream out, Pool pool, String key, String val) throws IOException {
        List<Attr> attrs = new ArrayList<>();
        attrs.add(new Attr(ANDROID_NS, "name", key));
        attrs.add(new Attr(ANDROID_NS, "value", val));
        writeStartTag(out, pool, "meta-data", attrs);
        writeEndTag(out, pool, "meta-data");
    }

    private static void writeMetaInt(ByteArrayOutputStream out, Pool pool, String key, int val) throws IOException {
        List<Attr> attrs = new ArrayList<>();
        attrs.add(new Attr(ANDROID_NS, "name", key));
        attrs.add(new Attr(ANDROID_NS, "value", TYPE_INT_DEC, val));
        writeStartTag(out, pool, "meta-data", attrs);
        writeEndTag(out, pool, "meta-data");
    }

    private static void writeMetaRef(ByteArrayOutputStream out, Pool pool, String key, int resId) throws IOException {
        List<Attr> attrs = new ArrayList<>();
        attrs.add(new Attr(ANDROID_NS, "name", key));
        attrs.add(new Attr(ANDROID_NS, "value", TYPE_REFERENCE, resId));
        writeStartTag(out, pool, "meta-data", attrs);
        writeEndTag(out, pool, "meta-data");
    }

    private static void writeSimpleNameTag(ByteArrayOutputStream out, Pool pool, String tag, String name) throws IOException {
        List<Attr> attrs = new ArrayList<>();
        attrs.add(new Attr(ANDROID_NS, "name", name));
        writeStartTag(out, pool, tag, attrs);
        writeEndTag(out, pool, tag);
    }

    private static void writeStartNamespace(ByteArrayOutputStream out, int prefix, int uri) throws IOException {
        ByteBuffer b = ByteBuffer.allocate(24).order(ByteOrder.LITTLE_ENDIAN);
        b.putShort((short) 0x0100);
        b.putShort((short) 0x0010);
        b.putInt(24);
        b.putInt(1);
        b.putInt(-1);
        b.putInt(prefix);
        b.putInt(uri);
        out.write(b.array());
    }

    private static void writeEndNamespace(ByteArrayOutputStream out, int prefix, int uri) throws IOException {
        ByteBuffer b = ByteBuffer.allocate(24).order(ByteOrder.LITTLE_ENDIAN);
        b.putShort((short) 0x0101);
        b.putShort((short) 0x0010);
        b.putInt(24);
        b.putInt(1);
        b.putInt(-1);
        b.putInt(prefix);
        b.putInt(uri);
        out.write(b.array());
    }

    private static void writeStartTag(ByteArrayOutputStream out, Pool pool, String tagName, List<Attr> attrs) throws IOException {
        int attrCount = attrs != null ? attrs.size() : 0;
        int chunkSize = 36 + attrCount * 20;
        ByteBuffer b = ByteBuffer.allocate(chunkSize).order(ByteOrder.LITTLE_ENDIAN);
        b.putShort((short) 0x0102);
        b.putShort((short) 0x0010);
        b.putInt(chunkSize);
        b.putInt(1); // lineNumber
        b.putInt(-1); // comment
        b.putInt(-1); // ns
        b.putInt(pool.intern(tagName));
        b.putShort((short) 0x0014); // attributeStart
        b.putShort((short) 0x0014); // attributeSize
        b.putShort((short) attrCount);
        b.putShort((short) 0); // idIndex
        b.putShort((short) 0); // classIndex
        b.putShort((short) 0); // styleIndex

        if (attrs != null) {
            for (Attr a : attrs) {
                int nsIdx = a.ns != null ? pool.intern(a.ns) : -1;
                int nameIdx = pool.intern(a.name);
                int rawIdx = a.type == TYPE_STRING ? pool.intern(a.strData) : -1;
                int data = a.type == TYPE_STRING ? rawIdx : a.intData;

                b.putInt(nsIdx);
                b.putInt(nameIdx);
                b.putInt(rawIdx);
                b.putShort((short) 0x0008);
                b.put((byte) 0);
                b.put((byte) a.type);
                b.putInt(data);
            }
        }
        out.write(b.array());
    }

    private static void writeEndTag(ByteArrayOutputStream out, Pool pool, String tagName) throws IOException {
        ByteBuffer b = ByteBuffer.allocate(24).order(ByteOrder.LITTLE_ENDIAN);
        b.putShort((short) 0x0103);
        b.putShort((short) 0x0010);
        b.putInt(24);
        b.putInt(1);
        b.putInt(-1);
        b.putInt(-1);
        b.putInt(pool.intern(tagName));
        out.write(b.array());
    }

    private static byte[] buildStringPool(List<String> strings) throws IOException {
        int count = strings.size();
        ByteArrayOutputStream strData = new ByteArrayOutputStream();
        int[] offsets = new int[count];

        for (int i = 0; i < count; i++) {
            offsets[i] = strData.size();
            String s = strings.get(i);
            byte[] utf16 = s.getBytes(StandardCharsets.UTF_16LE);
            int charLen = s.length();
            ByteBuffer lenBuf = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN);
            lenBuf.putShort((short) charLen);
            strData.write(lenBuf.array());
            strData.write(utf16);
            strData.write(0);
            strData.write(0);
        }

        while (strData.size() % 4 != 0) {
            strData.write(0);
        }

        byte[] strBytes = strData.toByteArray();
        int stringsStart = 28 + count * 4;
        int chunkSize = stringsStart + strBytes.length;

        ByteBuffer b = ByteBuffer.allocate(chunkSize).order(ByteOrder.LITTLE_ENDIAN);
        b.putShort((short) 0x0001); // RES_STRING_POOL_TYPE
        b.putShort((short) 0x001c); // headerSize
        b.putInt(chunkSize);
        b.putInt(count);
        b.putInt(0); // styleCount
        b.putInt(0); // flags (UTF-16)
        b.putInt(stringsStart);
        b.putInt(0); // stylesStart
        for (int off : offsets) {
            b.putInt(off);
        }
        b.put(strBytes);
        return b.array();
    }

    private static byte[] buildResourceMap() {
        int chunkSize = 8 + ATTR_RES_IDS.length * 4;
        ByteBuffer b = ByteBuffer.allocate(chunkSize).order(ByteOrder.LITTLE_ENDIAN);
        b.putShort((short) 0x0180); // RES_XML_RESOURCE_MAP_TYPE
        b.putShort((short) 0x0008);
        b.putInt(chunkSize);
        for (int id : ATTR_RES_IDS) {
            b.putInt(id);
        }
        return b.array();
    }
}
