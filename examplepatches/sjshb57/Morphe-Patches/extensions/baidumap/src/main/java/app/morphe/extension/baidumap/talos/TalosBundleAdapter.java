package app.morphe.extension.baidumap.talos;

import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Runtime Talos bundle adapter for hiding selected cards and UI elements.
 * Keeps original bundles intact and writes a content-hashed adapted copy (minSdk 24+).
 */
public final class TalosBundleAdapter {
    private static final String TAG = "MorpheTalosBundle";
    private static final String COMPUTED_PROP = "__morpheMineCards";
    private static final String BUNDLE_PREFIX = "index.android.morphe-";
    private static final String BUNDLE_SUFFIX = ".bundle";
    private static final long MAX_BUNDLE_BYTES = 4L * 1024L * 1024L;
    private static final char[] HEX = "0123456789abcdef".toCharArray();
    private static final Set<String> KNOWN_IDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        "banner", "digitalAssets", "goldCoin", "dxmFinance", "gold", "voice", "oldVoice",
        "car", "carLogo", "sport", "contribution", "userOperation", "customService"
    )));

    private static final List<String> HIDDEN_IDS = parseHiddenIds(getHiddenCardIdsCsv());
    private static final Set<String> HIDDEN_FEATURES = parseHiddenFeatures(getHiddenFeaturesCsv());
    private static volatile BridgeMethods bridgeMethods;

    private static final class BridgeMethods {
        final Class<?> type;
        final Method getter;
        final Method setter;

        BridgeMethods(Class<?> type) throws NoSuchMethodException {
            this.type = type;
            getter = type.getMethod("getString", String.class);
            setter = type.getMethod("putString", String.class, String.class);
        }
    }

    private TalosBundleAdapter() {}

    /** Replaced at patch time with a comma-separated list of hidden card IDs. */
    private static String getHiddenCardIdsCsv() {
        return "";
    }

    /** Replaced at patch time with a comma-separated list of hidden UI feature keys. */
    private static String getHiddenFeaturesCsv() {
        return "";
    }

    public static void adapt(Object paramMap) {
        if (paramMap == null) return;
        try {
            Class<?> type = paramMap.getClass();
            BridgeMethods methods = bridgeMethods;
            if (methods == null || methods.type != type) {
                methods = new BridgeMethods(type);
                bridgeMethods = methods;
            }
            String pkgName = (String) methods.getter.invoke(paramMap, "biz_pkg_name");
            String pkgPath = (String) methods.getter.invoke(paramMap, "biz_pkg_path");
            String adaptedPath = adaptPath(pkgName, pkgPath);
            if (adaptedPath != null && !adaptedPath.equals(pkgPath)) {
                methods.setter.invoke(paramMap, "biz_pkg_path", adaptedPath);
            }
        } catch (Exception error) {
            Log.w(TAG, "Bridge adaptation skipped: " + error.getClass().getSimpleName());
        }
    }

    public static synchronized String adaptPath(String pkgName, String pkgPath) {
        if (pkgPath == null || !isSupportedPackage(pkgName)) {
            return pkgPath;
        }
        if (HIDDEN_IDS.isEmpty() && HIDDEN_FEATURES.isEmpty()) {
            return pkgPath;
        }

        File temp = null;
        try {
            File original = new File(pkgPath).getCanonicalFile();
            if (!"index.android.bundle".equals(original.getName())) return pkgPath;

            String canonicalPath = original.getPath();
            if (!canonicalPath.contains("/files/talos/dpmbundles/bdmap.mapclient.userCenter/")
                    && !canonicalPath.contains("/files/talos/dpmbundles/bdmap.mapclient.userSystem/")
                    && !canonicalPath.contains("/files/talos/dpmbundles/bdmap.mapcjh.pano/")
                    && !canonicalPath.contains("/files/talos/dpmbundles/bdmap.pubTravel.rtBus/BMPTBus/")
                    && !canonicalPath.contains("/files/talos/dpmbundles/bdmap.navi.mainPage/BNNaviTalosDrivePage/")) {
                return pkgPath;
            }

            File parentDir = original.getParentFile();
            File pkgDir = parentDir != null ? parentDir.getParentFile() : null;
            if (pkgDir == null || !pkgName.equals(pkgDir.getName())) return pkgPath;
            if (!original.isFile() || original.length() <= 0 || original.length() > MAX_BUNDLE_BYTES) {
                return pkgPath;
            }

            String source = new String(readBytes(original), StandardCharsets.UTF_8);
            String filtered = filterBundle(pkgName, source, HIDDEN_IDS, HIDDEN_FEATURES);
            if (source.equals(filtered)) {
                Log.w(TAG, "No compatible template: " + pkgName);
                return pkgPath;
            }

            byte[] outBytes = filtered.getBytes(StandardCharsets.UTF_8);
            String targetName = BUNDLE_PREFIX + sha256Hex(outBytes).substring(0, 16) + BUNDLE_SUFFIX;
            File target = new File(parentDir, targetName);

            if (!target.isFile()
                    || target.length() != outBytes.length
                    || !Arrays.equals(readBytes(target), outBytes)) {
                temp = File.createTempFile(".morphe-", ".tmp", parentDir);
                writeBytes(temp, outBytes);
                if (!temp.renameTo(target)) {
                    temp.delete();
                    return pkgPath;
                }
                temp = null;
            }
            return target.getAbsolutePath();
        } catch (Exception error) {
            if (temp != null) temp.delete();
            Log.w(TAG, "Path adaptation skipped: " + error.getClass().getSimpleName());
            return pkgPath;
        }
    }

    private static boolean isSupportedPackage(String pkgName) {
        return "userCore".equals(pkgName)
                || "userCenter".equals(pkgName)
                || "messageCenter".equals(pkgName)
                || "NearbyTalosPage".equals(pkgName)
                || ("BMPTBus".equals(pkgName) && HIDDEN_FEATURES.contains("busTaxiCornerBadge"))
                || ("BNNaviTalosDrivePage".equals(pkgName) && HIDDEN_FEATURES.contains("driveCarBindBanner"));
    }

    static String filterBundle(
            String pkgName, String source, List<String> hiddenIds, Set<String> hiddenFeatures) {
        if (source == null) return null;
        if ("messageCenter".equals(pkgName)) {
            return filterMessageCenterFeatures(source, hiddenFeatures);
        }
        if ("NearbyTalosPage".equals(pkgName)) {
            return filterNearbyFeatures(source, hiddenFeatures);
        }
        if ("BMPTBus".equals(pkgName)) {
            return hiddenFeatures != null && hiddenFeatures.contains("busTaxiCornerBadge")
                    ? replaceUnique(source, "s-if=\"item.red_name\"", "s-if=\"false\"")
                    : source;
        }
        if ("BNNaviTalosDrivePage".equals(pkgName)) {
            return hiddenFeatures != null && hiddenFeatures.contains("driveCarBindBanner")
                    ? filterDriveCarBindBanner(source)
                    : source;
        }
        String result = filterCardList(source, hiddenIds);
        return filterFeatures(result, hiddenFeatures);
    }

    private static String filterDriveCarBindBanner(String source) {
        String cardLoop = "s-for=\"item in cardSort\"";
        String bannerBinding = "banner-info=\"{{bannerInfo}}\"";
        int bannerIdx = uniqueIndex(source, "s-elif=\"item === \\'car_talos_banner\\' && isShowBanner\"");
        int initIdx = uniqueIndex(source, "initData:function(){return{containerId:\"du_card_navi_address\",");
        if (bannerIdx < 0 || initIdx < 0 || uniqueIndex(source, "id:\"car_bind\"") < 0
                || source.contains("__morpheDriveBanners") || source.contains("__morpheDriveCards")) return source;

        int loopIdx = source.lastIndexOf(cardLoop, bannerIdx);
        int bindingIdx = source.indexOf(bannerBinding, bannerIdx);
        int bannerEnd = source.indexOf("/>", bannerIdx);
        int createdIdx = source.indexOf("created:function(){", initIdx);
        if (loopIdx < 0 || source.indexOf("</div>", loopIdx) < bannerIdx
                || bindingIdx < 0 || bannerEnd < bindingIdx || initIdx <= bannerEnd
                || createdIdx < 0 || !source.regionMatches(createdIdx - 3, "}},", 0, 3)
                || source.substring(initIdx, createdIdx).contains("computed:")) return source;

        String computed = "computed:{__morpheDriveBanners:function(){var a=this.data.get('bannerInfo');"
                + "return Array.isArray(a)?a.filter(function(x){return !x||x.id!=='car_bind';}):a;},"
                + "__morpheDriveCards:function(){var a=this.data.get('cardSort'),b=this.data.get('bannerInfo');"
                + "return Array.isArray(a)&&Array.isArray(b)&&b.length>0&&"
                + "this.data.get('bannerLoadStatus')==='success'&&b.every(function(x){return x&&x.id==='car_bind';})"
                + "?a.filter(function(x){return x!=='car_talos_banner';}):a;}},";

        String result = source.substring(0, createdIdx) + computed + source.substring(createdIdx);
        result = result.substring(0, bindingIdx) + "banner-info=\"{{__morpheDriveBanners}}\""
                + result.substring(bindingIdx + bannerBinding.length());
        return result.substring(0, loopIdx) + "s-for=\"item in __morpheDriveCards\""
                + result.substring(loopIdx + cardLoop.length());
    }

    private static String filterCardList(String source, List<String> hiddenIds) {
        if (hiddenIds == null || hiddenIds.isEmpty()) return source;
        if (source.contains(COMPUTED_PROP)) return source;

        int processCardListIdx = uniqueIndex(source, "processCardList:function(");
        if (processCardListIdx < 0) return source;
        if (uniqueIndex(source, "processServerData:function(") < 0) return source;

        int initDataIdx = source.lastIndexOf("initData:function(", processCardListIdx);
        if (initDataIdx < 0) return source;

        String computedKey = "computed:{";
        int computedIdx = source.indexOf(computedKey, initDataIdx);
        if (computedIdx <= initDataIdx || computedIdx >= processCardListIdx) return source;

        int createdIdx = source.indexOf("created:function(){", initDataIdx);
        if (createdIdx <= computedIdx || createdIdx >= processCardListIdx) return source;

        int insertPos = computedIdx + computedKey.length();
        int nestedComputedIdx = source.indexOf(computedKey, insertPos);
        if (nestedComputedIdx >= 0 && nestedComputedIdx < createdIdx) return source;

        String tplPrefix = "s-for=\"cardName in ";
        String cmpSrc = "for:{item:\"cardName\",value:{type:4,paths:[{type:1,value:\"cardList\"}]}}";
        String listName = "cardList";
        String targetSrc = cmpSrc;
        int tplIdx = source.indexOf(tplPrefix);
        if (tplIdx >= 0) {
            if (source.indexOf(tplPrefix, tplIdx + 1) >= 0 || source.contains(cmpSrc)) return source;
            if (source.startsWith("showCardList", tplIdx + tplPrefix.length())) {
                int showIdx = source.indexOf("showCardList:function(", insertPos);
                if (showIdx < 0 || showIdx >= createdIdx) return source;
                listName = "showCardList";
            }
            targetSrc = tplPrefix + listName;
            if (!source.startsWith(targetSrc + "\"", tplIdx)
                    && !source.startsWith(targetSrc + " trackBy cardName\"", tplIdx)) return source;
        } else if (uniqueIndex(source, cmpSrc) < 0) {
            return source;
        }

        StringBuilder jsArray = new StringBuilder("[");
        for (int i = 0; i < hiddenIds.size(); i++) {
            if (i > 0) jsArray.append(',');
            jsArray.append('\'').append(hiddenIds.get(i)).append('\'');
        }
        jsArray.append(']');

        String computed = COMPUTED_PROP
                + ":function(){var a=this.data.get('" + listName + "');"
                + "return Array.isArray(a)?a.filter(function(x){return "
                + jsArray + ".indexOf(x)<0;}):[];}";
        if (source.charAt(insertPos) != '}') {
            computed += ",";
        }

        String withComputed = source.substring(0, insertPos) + computed + source.substring(insertPos);
        return withComputed.replace(targetSrc, targetSrc.replace(listName, COMPUTED_PROP));
    }

    private static String filterFeatures(String source, Set<String> hiddenFeatures) {
        if (hiddenFeatures == null || hiddenFeatures.isEmpty()) return source;
        String result = source;
        if (hiddenFeatures.contains("signIn")) {
            result = replaceUnique(result, "s-if=\"isShowNewSignBtn\"", "s-if=\"false\"");
        }
        if (hiddenFeatures.contains("level")) {
            String next = replaceUnique(result, "s-if=\"lvImg\"", "s-if=\"false\"");
            if (next.equals(result)) {
                next = replaceUnique(
                        result,
                        "directives:{if:{value:{type:4,paths:[{type:1,value:\"lvImg\"}]}}}",
                        "directives:{if:{value:{type:2,value:!1}}}");
            }
            result = next;
        }
        if (hiddenFeatures.contains("promotionalBadges")) {
            String next = replaceUnique(
                    result,
                    "bubbleDisplay:function(){var e=this.data.get(\"eachCornerMark\")||{};return Object.keys(e).length>0}",
                    "bubbleDisplay:function(){return !1}");
            if (next.equals(result)) {
                next = replaceUnique(
                        result,
                        "cornerMarks=\"{{serverData.corner_marks || {}}}\"",
                        "cornerMarks=\"{{({})}}\"");
            }
            result = replaceUnique(
                    next,
                    "t.data.set(\"displayBubble\",!0)",
                    "t.data.set(\"displayBubble\",!1)");
        }
        if (hiddenFeatures.contains("footprint")) {
            result = replaceUnique(
                    result,
                    "class=\"{{$style[\\'checkin-btn-wrap\\']}}\"",
                    "s-if=\"false\" class=\"{{$style[\\'checkin-btn-wrap\\']}}\"");
        }
        return result;
    }

    private static String filterMessageCenterFeatures(String source, Set<String> hiddenFeatures) {
        if (hiddenFeatures == null || hiddenFeatures.isEmpty()) return source;
        String result = source;
        if (hiddenFeatures.contains("messageCenterBanner")) {
            result = replaceUnique(result, "s-if=\"banner.data.image_new\"", "s-if=\"false\"");
        }
        return result;
    }

    private static String filterNearbyFeatures(String source, Set<String> hiddenFeatures) {
        if (hiddenFeatures == null || hiddenFeatures.isEmpty()) return source;
        String result = source;
        if (hiddenFeatures.contains("nearbyCornerBadges")) {
            String next = replaceUnique(result, "s-if=\"cornerBg\"", "s-if=\"false\"");
            if (next.equals(result)) {
                next = replaceUnique(
                        result,
                        "cornerBg:function(){var e=this.data.get(\"itemData\");return e.cornerUrl?{imgUrl:e.cornerUrl,cornerClass:\"corner_three\"}:e.cornerText?e.cornerText.length>2?{bgUrl:n(2046),cornerClass:\"corner_three\"}:e.cornerText.length<=2?{bgUrl:n(1415),cornerClass:\"corner_two\"}:\"\":\"\"}",
                        "cornerBg:function(){return\"\"}");
            }
            result = next;
        }
        if (hiddenFeatures.contains("nearbyFloatingAd")) {
            String next = replaceUnique(
                    result,
                    "this.data.set(\"freshShow\",!0)",
                    "this.data.set(\"freshShow\",!1)");
            if (next.equals(result)) {
                next = result.replace(
                        "s-if=\"{{freshShow && pageStore.activePageTab === 0}}\"",
                        "s-if=\"false\"");
            }
            result = next;
        }
        return result;
    }

    private static String replaceUnique(String text, String target, String replacement) {
        return uniqueIndex(text, target) >= 0 ? text.replace(target, replacement) : text;
    }

    private static List<String> parseHiddenIds(String csv) {
        if (csv == null || csv.isEmpty()) return Collections.emptyList();
        List<String> result = new ArrayList<>();
        for (String token : csv.split(",")) {
            String id = token.trim();
            if (!id.isEmpty() && KNOWN_IDS.contains(id) && !result.contains(id)) {
                result.add(id);
            }
        }
        return result;
    }

    private static Set<String> parseHiddenFeatures(String csv) {
        if (csv == null || csv.isEmpty()) return Collections.emptySet();
        Set<String> result = new HashSet<>();
        for (String token : csv.split(",")) {
            String key = token.trim();
            if (!key.isEmpty()) result.add(key);
        }
        return result;
    }

    private static int uniqueIndex(String text, String needle) {
        int first = text.indexOf(needle);
        if (first < 0) return -1;
        return first == text.lastIndexOf(needle) ? first : -1;
    }

    private static byte[] readBytes(File file) throws IOException {
        try (FileInputStream in = new FileInputStream(file);
             ByteArrayOutputStream out = new ByteArrayOutputStream((int) file.length())) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        }
    }

    private static void writeBytes(File file, byte[] bytes) throws IOException {
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(bytes);
        }
    }

    private static String sha256Hex(byte[] bytes) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
        char[] chars = new char[digest.length * 2];
        for (int i = 0; i < digest.length; i++) {
            int v = digest[i] & 0xFF;
            chars[i * 2] = HEX[v >>> 4];
            chars[i * 2 + 1] = HEX[v & 0x0F];
        }
        return new String(chars);
    }
}
