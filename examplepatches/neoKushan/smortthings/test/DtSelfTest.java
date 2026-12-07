package biz.kushan.ltkey;

import java.io.ByteArrayOutputStream;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Standalone JDK self-test for the Android-free extraction core (DtCbor / DtStoreCrypto /
 * DtCredParser). Builds a synthetic `.datenc` with the exact native recipe, then asserts the
 * round-trip recovers the OwnerPSK/identity, and exercises the guard paths. No device needed.
 *
 *   javac -d out <core>/*.java test/DtSelfTest.java && java -cp out biz.kushan.ltkey.DtSelfTest
 */
public class DtSelfTest {
    static int pass = 0, fail = 0;

    public static void main(String[] args) throws Exception {
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);

        String di = "11112222-3333-4444-5555-666677778888";
        String identity = "aaaa1111-bbbb-2222-cccc-333344445555";
        byte[] psk = hex("00112233445566778899aabbccddeeff"); // 16 bytes

        // --- happy path: inline "cred" map, single credtype:1 ---
        byte[] store = buildStore(di, identity, psk, false, false);
        byte[] datenc = encryptStore(key, store);
        List<DtCred> creds = DtCredParser.parse(DtStoreCrypto.decrypt(key, datenc));
        check("inline: one cred recovered", creds.size() == 1);
        if (!creds.isEmpty()) {
            check("inline: di matches", di.equals(creds.get(0).di));
            check("inline: identity matches", identity.equals(creds.get(0).identity));
            check("inline: psk hex matches", "00112233445566778899aabbccddeeff".equals(creds.get(0).pskHex));
        }

        // --- nested-bytestring "cred" variant ---
        byte[] store2 = buildStore(di, identity, psk, true, false);
        List<DtCred> creds2 = DtCredParser.parse(DtStoreCrypto.decrypt(key, encryptStore(key, store2)));
        check("nested: one cred recovered", creds2.size() == 1 && di.equals(creds2.get(0).di));

        // --- 32-byte PSK ---
        byte[] psk32 = new byte[32]; new SecureRandom().nextBytes(psk32);
        byte[] store32 = buildStore(di, identity, psk32, false, false);
        List<DtCred> creds32 = DtCredParser.parse(DtStoreCrypto.decrypt(key, encryptStore(key, store32)));
        check("32-byte psk recovered", creds32.size() == 1 && creds32.get(0).pskHex.length() == 64);

        // --- multiple creds (two devices, mixed with a non-PSK credtype:8) ---
        byte[] storeMulti = buildMultiStore(identity);
        List<DtCred> credsMulti = DtCredParser.parse(DtStoreCrypto.decrypt(key, encryptStore(key, storeMulti)));
        check("multi: only credtype:1 kept (2 of 3)", credsMulti.size() == 2);

        // --- GUARD: wrong key → HMAC failure (must throw, not return garbage) ---
        byte[] wrongKey = key.clone(); wrongKey[0] ^= 0xff;
        boolean threw = false;
        try { DtStoreCrypto.decrypt(wrongKey, datenc); } catch (SecurityException e) { threw = true; }
        check("guard: wrong key throws HMAC failure", threw);

        // --- GUARD: truncated file → throws ---
        boolean threw2 = false;
        try { DtStoreCrypto.decrypt(key, new byte[]{1, 2, 3}); } catch (Exception e) { threw2 = true; }
        check("guard: tiny file throws", threw2);

        // --- GUARD: store with no credtype:1 → empty, no throw ---
        byte[] noPsk = buildStore(di, identity, psk, false, true); // credtype forced to 8
        List<DtCred> none = DtCredParser.parse(DtStoreCrypto.decrypt(key, encryptStore(key, noPsk)));
        check("guard: no OwnerPSK → empty list", none.isEmpty());

        // --- GUARD: all-zero identity rejected ---
        byte[] zeroId = buildStore(di, "00000000-0000-0000-0000-000000000000", psk, false, false);
        List<DtCred> zero = DtCredParser.parse(DtStoreCrypto.decrypt(key, encryptStore(key, zeroId)));
        check("guard: all-zero identity rejected", zero.isEmpty());

        // --- GUARD: garbage plaintext parses to empty, never throws ---
        List<DtCred> garbage = DtCredParser.parse(new byte[]{(byte) 0xff, 0x00, 0x11});
        check("guard: garbage → empty list, no throw", garbage.isEmpty());

        // --- indefinite-length CBOR (how IoTivity actually encodes the SVR DB) ---
        byte[] indef = buildStoreIndef(di, identity, psk);
        List<DtCred> credsIndef = DtCredParser.parse(indef);
        check("indefinite-length CBOR: one cred recovered", credsIndef.size() == 1);
        if (!credsIndef.isEmpty()) {
            check("indefinite: di matches", di.equals(credsIndef.get(0).di));
            check("indefinite: identity matches", identity.equals(credsIndef.get(0).identity));
            check("indefinite: psk hex matches", "00112233445566778899aabbccddeeff".equals(credsIndef.get(0).pskHex));
        }

        // --- CoAP + OCF /oic/d + /oic/p + DtDeviceMatcher + DB-reader tests ---
        testCoapAndMatcher();
        testDbReadersAndGuards();

        System.out.println("\n" + pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }

    static void testDbReadersAndGuards() {
        // Real 1.8.54.23 Room CREATE TABLE schemas (extracted verbatim from base-1.8.54.23.apk):
        String ddlDatalayerDeviceDomain =
                "CREATE TABLE IF NOT EXISTS `DeviceDomain` (`deviceId` TEXT NOT NULL, `name` TEXT NOT NULL, "
                + "`label` TEXT, `manufacturerCode` TEXT, `locationId` TEXT NOT NULL, `roomId` TEXT, "
                + "`brandId` TEXT, `productId` TEXT, `components` TEXT NOT NULL, `parentDeviceId` TEXT, "
                + "`childDeviceSummaries` TEXT NOT NULL, `integration` TEXT NOT NULL, `restrictionTier` INTEGER NOT NULL, "
                + "`ownerId` TEXT, `presentationId` TEXT, `manufacturerName` TEXT, `deviceModel` TEXT, `profile` TEXT, "
                + "`externalId` TEXT, `ocfDeviceType` TEXT, PRIMARY KEY(`deviceId`))";
        String ddlMediaOutputDeviceDomain =
                "CREATE TABLE IF NOT EXISTS `DeviceDomain` (`deviceId` TEXT NOT NULL, `deviceName` TEXT NOT NULL, "
                + "`iconUrl` TEXT NOT NULL, `locationId` TEXT NOT NULL, `locationName` TEXT NOT NULL, "
                + "`roomId` TEXT NOT NULL, `roomName` TEXT NOT NULL, `contentInfo` TEXT NOT NULL, "
                + "`macAddress` TEXT NOT NULL, `isHidden` INTEGER NOT NULL, `nearbyStatus` TEXT NOT NULL, "
                + "`devicePowerStatus` INTEGER NOT NULL, `healthStatus` TEXT NOT NULL, "
                + "`currentMediaOutputDeviceId` TEXT NOT NULL, `connectedMediaOutputDevices` TEXT NOT NULL, "
                + "`isMediaOutputSupported` INTEGER NOT NULL, `udn` TEXT NOT NULL, PRIMARY KEY(`deviceId`))";
        String ddlDeviceItem =
                "CREATE TABLE IF NOT EXISTS `DeviceItem` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, "
                + "`locationId` TEXT NOT NULL, `groupId` TEXT, `displayName` TEXT NOT NULL, `roomName` TEXT NOT NULL, "
                + "`vendorId` TEXT, `manufacturerName` TEXT, `deviceType` TEXT, `modelCode` TEXT, "
                + "`firmwareVersion` TEXT, `serialNumber` TEXT, PRIMARY KEY(`id`))";
        String ddlNearbyDeviceItem =
                "CREATE TABLE IF NOT EXISTS `NearbyDeviceItem` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, "
                + "`deviceType` TEXT, `upnpUUID` TEXT, `p2pMac` TEXT, `p2pIfAddr` TEXT, `wifiMac` TEXT, "
                + "`btMac` TEXT, `bleMac` TEXT, `ethMac` TEXT, `deviceIP` TEXT, `mainMacAddress` TEXT, PRIMARY KEY(`id`))";

        // 1. Schema drift guard: every column constant declared in DtDeviceMatcher must exist in real DDL.
        String combinedDeviceDomainDdl = ddlDatalayerDeviceDomain + " " + ddlMediaOutputDeviceDomain;
        for (String col : DtDeviceMatcher.DEVICE_DOMAIN_COLS) {
            check("schema DeviceDomain has `" + col + "`", combinedDeviceDomainDdl.contains("`" + col + "`"));
        }
        for (String col : DtDeviceMatcher.DEVICE_ITEM_COLS) {
            check("schema DeviceItem has `" + col + "`", ddlDeviceItem.contains("`" + col + "`"));
        }
        for (String col : DtDeviceMatcher.NEARBY_ITEM_COLS) {
            check("schema NearbyDeviceItem has `" + col + "`", ddlNearbyDeviceItem.contains("`" + col + "`"));
        }

        // 2. End-to-end DB reader merge + NearbyDeviceItem join (using real 1.8.54.23 column names,
        //    including NearbyDeviceItem.id = "NearbyDevice_42" and NO cloudDeviceId column).
        String tvCloudId = "29fe5ea6-ef6c-452a-9dc8-7a9a07eed509";
        String tvDi      = "b5a9137e-4b05-4fa9-b3e9-d14bd1d58882";
        String tvUpnp    = "aaaa0000-1111-2222-3333-444455556666";

        Map<String, DtDeviceMatcher.CloudProfile> profiles = new LinkedHashMap<>();

        // Row from datalayer.DeviceDomain
        DtDeviceMatcher.mergeDeviceDomainRow(mapRow(
                "deviceId", tvCloudId,
                "name", "[TV] Samsung Q80 Series (55)",
                "label", "Living Room TV",
                "ocfDeviceType", "oic.d.tv",
                "integration", "{\"ocfDeviceType\":\"oic.d.tv\",\"modelNumber\":\"QE55Q80R\","
                        + "\"firmwareVersion\":\"T-MSMDEUC-1406.4\",\"vendorId\":\"VD-STV-2019\"}"
        ), profiles);

        // Row from mediaoutput.DeviceDomain (provides macAddress + udn keyed by cloud deviceId)
        DtDeviceMatcher.mergeDeviceDomainRow(mapRow(
                "deviceId", tvCloudId,
                "deviceName", "Living Room TV",
                "macAddress", "AA:BB:CC:DD:EE:FF",
                "udn", "uuid:" + tvUpnp
        ), profiles);

        // Row from domainlayer.DeviceItem (keyed by `id`, not `cloudDeviceId`)
        DtDeviceMatcher.mergeDeviceItemRow(mapRow(
                "id", tvCloudId,
                "name", "[TV] Samsung Q80 Series (55)",
                "displayName", "Living Room TV",
                "deviceType", "oic.d.tv",
                "vendorId", "VD-STV-2019",
                "modelCode", "QE55Q80R",
                "firmwareVersion", "T-MSMDEUC-1406.4"
        ), profiles);

        // Row from NearbyDeviceItem (PK `id` = "NearbyDevice_42", NO `cloudDeviceId` column!)
        List<DtDeviceMatcher.NearbyRow> nearbyRows = new ArrayList<>();
        DtDeviceMatcher.NearbyRow nr = DtDeviceMatcher.readNearbyRow(mapRow(
                "id", "NearbyDevice_42",
                "name", "Living Room TV",
                "deviceType", "TV",
                "upnpUUID", "uuid:" + tvUpnp,
                "wifiMac", "aa:bb:cc:dd:ee:ff",
                "deviceIP", "192.168.3.50"
        ));
        check("nearby reader: parsed without cloudDeviceId col", nr != null && "192.168.3.50".equals(nr.deviceIp));
        nearbyRows.add(nr);

        java.util.Set<String> hintIps = new java.util.LinkedHashSet<>();
        DtDeviceMatcher.joinNearbyRows(nearbyRows, profiles, hintIps);

        DtDeviceMatcher.CloudProfile tvProf = profiles.get(tvCloudId);
        check("nearby join: attached deviceIp via upnpUUID/MAC", tvProf != null && "192.168.3.50".equals(tvProf.deviceIp));
        check("nearby join: hintIps populated", hintIps.contains("192.168.3.50"));
        check("nearby join: did not create bogus profile for NearbyDevice_42", !profiles.containsKey("NearbyDevice_42"));

        // 3. Tier-1 IP hardening: IP-alone (DHCP reassignment to a DIFFERENT TV model) MUST BE REFUSED.
        DtCoap.OcfDeviceInfo wrongTvAtSameIp = new DtCoap.OcfDeviceInfo(
                "192.168.3.50", "dddddddd-1111-2222-3333-444455556666", "Bedroom TV",
                java.util.Arrays.asList("oic.wk.d", "oic.d.tv"));
        wrongTvAtSameIp.modelNumber = "QE65S95B";   // different model at reassigned DHCP IP!
        DtDeviceMatcher.MatchResult dhcpGuard = DtDeviceMatcher.match(
                tvProf, new ArrayList<>(profiles.values()), java.util.Collections.singletonList(wrongTvAtSameIp));
        check("guard: stale DHCP IP alone with different model refused", dhcpGuard.di == null);

        // Same IP with ZERO corroborating attributes (no model/fw/name) MUST ALSO BE REFUSED.
        DtCoap.OcfDeviceInfo bareAtSameIp = new DtCoap.OcfDeviceInfo(
                "192.168.3.50", "dddddddd-1111-2222-3333-444455556666", null,
                java.util.Arrays.asList("oic.wk.d", "oic.d.tv"));
        DtDeviceMatcher.MatchResult bareIpGuard = DtDeviceMatcher.match(
                tvProf, new ArrayList<>(profiles.values()), java.util.Collections.singletonList(bareAtSameIp));
        check("guard: bare IP alone without corroboration refused", bareIpGuard.di == null);

        // Corroborated IP (same IP + matching model) succeeds in Tier-1.
        DtCoap.OcfDeviceInfo rightTvAtSameIp = new DtCoap.OcfDeviceInfo(
                "192.168.3.50", tvDi, "[TV] Samsung Q80 Series (55)",
                java.util.Arrays.asList("oic.wk.d", "oic.d.tv"));
        rightTvAtSameIp.modelNumber = "QE55Q80RATXXU";
        DtDeviceMatcher.MatchResult corrIpOk = DtDeviceMatcher.match(
                tvProf, new ArrayList<>(profiles.values()), java.util.Collections.singletonList(rightTvAtSameIp));
        check("tier1: IP + corroborating model matches", tvDi.equals(corrIpOk.di)
                && "tier1:nearby-ip+corroborated".equals(corrIpOk.reason));

        // 4. Subnet sweep enumeration (/24 excludes self/net/bcast -> 253 hosts; /16 clamped to /24 -> 253 hosts)
        List<String> hosts24 = DtCoap.subnetHosts("192.168.3.42", 24);
        check("subnet /24: 253 peer hosts, excludes self",
                hosts24.size() == 253 && !hosts24.contains("192.168.3.42")
                && !hosts24.contains("192.168.3.0") && !hosts24.contains("192.168.3.255")
                && hosts24.contains("192.168.3.50"));
        List<String> hosts16 = DtCoap.subnetHosts("10.0.5.12", 16);
        check("subnet /16: clamped to local /24 (253 hosts)", hosts16.size() == 253 && hosts16.contains("10.0.5.1"));
    }

    static DtDeviceMatcher.RowAccessor mapRow(final String... kv) {
        final Map<String, String> m = new LinkedHashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) m.put(kv[i], kv[i + 1]);
        return new DtDeviceMatcher.RowAccessor() {
            @Override public String getString(String column) { return m.get(column); }
        };
    }

    static void testCoapAndMatcher() {
        // 1. CoAP GET /oic/d request encoding & 2.05 response parsing
        byte[] tok = new byte[]{ 0x12, 0x34, 0x56, 0x78 };
        byte[] req = DtCoap.buildGetRequest(0x1a2b, tok, false, "oic", "d");
        check("coap: NON GET header + token", req[0] == 0x54 && req[1] == 0x01
                && req[2] == 0x1a && req[3] == 0x2b && req[4] == 0x12);

        String tvCloudId = "29fe5ea6-ef6c-452a-9dc8-7a9a07eed509";
        String tvDi      = "b5a9137e-4b05-4fa9-b3e9-d14bd1d58882";

        Map<Object, Object> oicD = new LinkedHashMap<>();
        oicD.put("di", tvDi);
        oicD.put("n", "[TV] Samsung Q80 Series (55)");
        List<Object> rt = new ArrayList<>();
        rt.add("oic.wk.d");
        rt.add("oic.d.tv");
        oicD.put("rt", rt);
        byte[] oicDCbor = encode(oicD);

        // Wrap oicDCbor in a CoAP 2.05 Content packet with Content-Format option (12) + 0xFF marker
        ByteArrayOutputStream resp = new ByteArrayOutputStream();
        resp.write(0x54); resp.write(0x45); resp.write(0x1a); resp.write(0x2b);
        resp.write(tok, 0, 4);
        resp.write(0xc1); resp.write(60); // Option 12 (Content-Format) = 60 (CBOR)
        resp.write(0xff);
        resp.write(oicDCbor, 0, oicDCbor.length);
        byte[] respPkt = resp.toByteArray();

        byte[] parsed = DtCoap.parseResponse(respPkt, respPkt.length, tok);
        check("coap: 2.05 response payload extracted", parsed != null && parsed.length == oicDCbor.length);
        check("coap: wrong token rejected", DtCoap.parseResponse(respPkt, respPkt.length, new byte[]{0,0,0,0}) == null);

        DtCoap.OcfDeviceInfo tvOcf = DtCoap.parseOicD(parsed, "192.168.3.50");
        check("oic/d: di parsed", tvOcf != null && tvDi.equals(tvOcf.di));
        check("oic/d: deviceType parsed", tvOcf != null && "oic.d.tv".equals(tvOcf.deviceType()));

        Map<Object, Object> oicP = new LinkedHashMap<>();
        oicP.put("mnmo", "QE55Q80RATXXU");
        oicP.put("mnfv", "T-MSMDEUC-1406.4");
        oicP.put("vid", "VD-STV-2019");
        oicP.put("mnmn", "Samsung Electronics");
        oicP.put("pi", tvDi);
        DtCoap.parseOicP(encode(oicP), tvOcf);
        check("oic/p: mnmo + mnfv + vid parsed",
                "QE55Q80RATXXU".equals(tvOcf.modelNumber)
                && "T-MSMDEUC-1406.4".equals(tvOcf.firmwareVersion)
                && "VD-STV-2019".equals(tvOcf.vendorId));

        // 2. Concrete reproduction scenario: Q80R TV + Washer
        DtDeviceMatcher.CloudProfile tvCloud = new DtDeviceMatcher.CloudProfile(tvCloudId);
        tvCloud.addName("Living Room TV");
        DtDeviceMatcher.extractIntegrationFields(
                "{\"ocfDeviceType\":\"oic.d.tv\",\"name\":\"[TV] Samsung Q80 Series (55)\","
                + "\"modelNumber\":\"QE55Q80R\",\"firmwareVersion\":\"T-MSMDEUC-1406.4\","
                + "\"vendorId\":\"VD-STV-2019\"}",
                tvCloud);

        DtDeviceMatcher.CloudProfile washerCloud = new DtDeviceMatcher.CloudProfile("11111111-2222-3333-4444-555555555555");
        washerCloud.ocfDeviceType = "oic.d.washer";
        washerCloud.modelNumber = "WW90T534DAN";
        washerCloud.addName("Washer");

        List<DtDeviceMatcher.CloudProfile> fleet = new ArrayList<>();
        fleet.add(tvCloud);
        fleet.add(washerCloud);
        List<DtCoap.OcfDeviceInfo> lan = new ArrayList<>();
        lan.add(tvOcf);

        DtDeviceMatcher.MatchResult tvRes = DtDeviceMatcher.match(tvCloud, fleet, lan);
        check("repro Q80R TV: resolves to exact OCF di", tvDi.equals(tvRes.di));

        DtDeviceMatcher.MatchResult washerRes = DtDeviceMatcher.match(washerCloud, fleet, lan);
        check("repro Washer: refused (never borrows TV key)", washerRes.di == null);

        // 3. Collision guard: two identical Q80R TVs in account, only one online -> MUST REFUSE under Tier 2
        DtDeviceMatcher.CloudProfile tvCloud2 = new DtDeviceMatcher.CloudProfile("99999999-aaaa-bbbb-cccc-dddddddddddd");
        tvCloud2.addName("Bedroom TV");
        DtDeviceMatcher.extractIntegrationFields(
                "{\"ocfDeviceType\":\"oic.d.tv\",\"name\":\"[TV] Samsung Q80 Series (55)\","
                + "\"modelNumber\":\"QE55Q80R\",\"firmwareVersion\":\"T-MSMDEUC-1406.4\","
                + "\"vendorId\":\"VD-STV-2019\"}",
                tvCloud2);
        List<DtDeviceMatcher.CloudProfile> dualFleet = new ArrayList<>();
        dualFleet.add(tvCloud);
        dualFleet.add(tvCloud2);

        DtDeviceMatcher.MatchResult dualRefused = DtDeviceMatcher.match(tvCloud, dualFleet, lan);
        check("guard: dual identical TVs refused on Tier 2", dualRefused.di == null
                && dualRefused.reason.startsWith("tier2-fleet-ambiguous"));

        // 4. Tier 1 breaks the tie safely when TV REST :8001/api/v2/ or NearbyDeviceItem IP/MAC matches
        DtCoap.parseTvRestV2(
                "{\"id\":\"uuid:" + tvCloudId + "\",\"device\":{\"wifiMac\":\"AA:BB:CC:DD:EE:FF\",\"modelName\":\"QE55Q80RATXXU\"}}",
                tvOcf);
        DtDeviceMatcher.MatchResult dualTier1 = DtDeviceMatcher.match(tvCloud, dualFleet, lan);
        check("tier1: dual identical TVs resolved uniquely by TV REST UUID", tvDi.equals(dualTier1.di)
                && "tier1:tvRest-cloudId".equals(dualTier1.reason));

        // 5. Dual identical TVs on LAN -> Tier 2 LAN ambiguity refused
        DtCoap.OcfDeviceInfo tvOcfA = DtCoap.parseOicD(oicDCbor, "192.168.3.51");
        DtCoap.parseOicP(encode(oicP), tvOcfA);
        Map<Object, Object> oicDB = new LinkedHashMap<>(oicD);
        oicDB.put("di", "cccccccc-dddd-eeee-ffff-000000000001");
        DtCoap.OcfDeviceInfo tvOcfB = DtCoap.parseOicD(encode(oicDB), "192.168.3.52");
        DtCoap.parseOicP(encode(oicP), tvOcfB);
        List<DtCoap.OcfDeviceInfo> dualLan = new ArrayList<>();
        dualLan.add(tvOcfA);
        dualLan.add(tvOcfB);
        DtDeviceMatcher.MatchResult lanAmbig = DtDeviceMatcher.match(tvCloud, fleet, dualLan);
        check("guard: two identical LAN responders refused", lanAmbig.di == null
                && lanAmbig.reason.startsWith("tier2-lan-ambiguous"));
    }

    // ---------- synthetic store builders (minimal CBOR encoder) ----------

    static byte[] buildStore(String di, String identity, byte[] psk, boolean nestCred, boolean forceCredtype8) {
        Map<Object, Object> priv = new LinkedHashMap<>();
        priv.put("encoding", "oic.sec.encoding.base64");
        priv.put("data", Base64.getEncoder().encodeToString(psk));

        Map<Object, Object> cred = new LinkedHashMap<>();
        cred.put("credtype", forceCredtype8 ? 8L : 1L);
        cred.put("subjectuuid", di);
        cred.put("privatedata", priv);

        List<Object> creds = new ArrayList<>();
        creds.add(cred);

        Map<Object, Object> credRes = new LinkedHashMap<>();
        credRes.put("creds", creds);
        credRes.put("rowneruuid", identity);

        Map<Object, Object> root = new LinkedHashMap<>();
        root.put("cred", nestCred ? encode(credRes) : credRes);  // nested → byte string of CBOR
        return encode(root);
    }

    static byte[] buildMultiStore(String identity) {
        List<Object> creds = new ArrayList<>();
        creds.add(credMap(1L, "dev-1-uuid", new byte[16]));
        creds.add(credMap(8L, "trust-ca-uuid", new byte[16])); // not a PSK
        creds.add(credMap(1L, "dev-2-uuid", new byte[16]));
        Map<Object, Object> credRes = new LinkedHashMap<>();
        credRes.put("creds", creds);
        credRes.put("rowneruuid", identity);
        Map<Object, Object> root = new LinkedHashMap<>();
        root.put("cred", credRes);
        return encode(root);
    }

    static Map<Object, Object> credMap(long type, String subject, byte[] psk) {
        Map<Object, Object> priv = new LinkedHashMap<>();
        priv.put("encoding", "oic.sec.encoding.base64");
        priv.put("data", Base64.getEncoder().encodeToString(psk));
        Map<Object, Object> cred = new LinkedHashMap<>();
        cred.put("credtype", type);
        cred.put("subjectuuid", subject);
        cred.put("privatedata", priv);
        return cred;
    }

    // ---------- encrypt with the exact psiDecrypt-compatible scheme ----------

    static byte[] encryptStore(byte[] key, byte[] plaintext) throws Exception {
        int L = plaintext.length;
        int nibble = L % 16;
        int ctLen = L + 16 - nibble;             // multiple of 16, >= 16
        byte[] padded = new byte[ctLen];
        System.arraycopy(plaintext, 0, padded, 0, L);

        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);
        iv[15] = (byte) ((iv[15] & 0xf0) | (nibble & 0x0f));

        Cipher c = Cipher.getInstance("AES/CBC/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new IvParameterSpec(iv));
        byte[] ct = c.doFinal(padded);

        Mac hmac = Mac.getInstance("HmacSHA256");
        hmac.init(new SecretKeySpec(key, "HmacSHA256"));
        byte[] mac = hmac.doFinal(ct);

        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        bo.write(iv); bo.write(ct); bo.write(mac);
        return bo.toByteArray();
    }

    // ---------- tiny CBOR encoder (test only) ----------

    @SuppressWarnings("unchecked")
    static byte[] encode(Object o) {
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        enc(bo, o);
        return bo.toByteArray();
    }

    @SuppressWarnings("unchecked")
    static void enc(ByteArrayOutputStream bo, Object o) {
        try {
            if (o instanceof Long) { head(bo, 0, (Long) o); }
            else if (o instanceof Integer) { head(bo, 0, ((Integer) o).longValue()); }
            else if (o instanceof String) {
                byte[] s = ((String) o).getBytes(java.nio.charset.StandardCharsets.UTF_8);
                head(bo, 3, s.length); bo.write(s);
            } else if (o instanceof byte[]) {
                byte[] s = (byte[]) o; head(bo, 2, s.length); bo.write(s);
            } else if (o instanceof List) {
                List<Object> l = (List<Object>) o; head(bo, 4, l.size());
                for (Object e : l) enc(bo, e);
            } else if (o instanceof Map) {
                Map<Object, Object> m = (Map<Object, Object>) o; head(bo, 5, m.size());
                for (Map.Entry<Object, Object> e : m.entrySet()) { enc(bo, e.getKey()); enc(bo, e.getValue()); }
            } else throw new IllegalArgumentException("unencodable: " + o);
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    static void head(ByteArrayOutputStream bo, int major, long n) {
        int m = major << 5;
        if (n < 24) bo.write(m | (int) n);
        else if (n < 256) { bo.write(m | 24); bo.write((int) n); }
        else if (n < 65536) { bo.write(m | 25); bo.write((int) (n >> 8)); bo.write((int) (n & 0xff)); }
        else { bo.write(m | 26); bo.write((int) (n >> 24)); bo.write((int) (n >> 16)); bo.write((int) (n >> 8)); bo.write((int) n); }
    }

    // Build the store with INDEFINITE-length maps/arrays (0xBF map, 0x9F array, 0xFF break),
    // the way IoTivity encodes the SVR DB.
    static byte[] buildStoreIndef(String di, String identity, byte[] psk) {
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        bo.write(0xBF);                                  // root map (indefinite)
          es(bo, "cred");
          bo.write(0xBF);                                // cred resource map
            es(bo, "creds");
            bo.write(0x9F);                              // creds array (indefinite)
              bo.write(0xBF);                            // one cred entry
                es(bo, "credtype"); head(bo, 0, 1);
                es(bo, "subjectuuid"); es(bo, di);
                es(bo, "privatedata");
                bo.write(0xBF);
                  es(bo, "encoding"); es(bo, "oic.sec.encoding.base64");
                  es(bo, "data"); es(bo, Base64.getEncoder().encodeToString(psk));
                bo.write(0xFF);                          // break privatedata
              bo.write(0xFF);                            // break cred entry
            bo.write(0xFF);                              // break creds array
            es(bo, "rowneruuid"); es(bo, identity);
          bo.write(0xFF);                                // break cred resource
        bo.write(0xFF);                                  // break root
        return bo.toByteArray();
    }

    static void es(ByteArrayOutputStream bo, String s) {
        byte[] b = s.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        head(bo, 3, b.length); bo.write(b, 0, b.length);
    }

    // ---------- helpers ----------
    static void check(String name, boolean ok) {
        System.out.println((ok ? "  PASS  " : "  FAIL  ") + name);
        if (ok) pass++; else fail++;
    }
    static byte[] hex(String s) {
        byte[] b = new byte[s.length() / 2];
        for (int i = 0; i < b.length; i++) b[i] = (byte) Integer.parseInt(s.substring(2 * i, 2 * i + 2), 16);
        return b;
    }
}
