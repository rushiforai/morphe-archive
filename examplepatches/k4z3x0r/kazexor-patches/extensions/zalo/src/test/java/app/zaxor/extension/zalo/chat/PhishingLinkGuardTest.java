package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PhishingLinkGuardTest {

    @Test
    public void officialVietnameseBanksGovAndZaloPassCleanly() {
        String[] safeUrls = {
            "https://zalo.me/g/abc123",
            "https://vcbdigibank.vietcombank.com.vn/login",
            "https://dichvucong.gov.vn/p/home/dvc-trang-chu.html",
            "https://vneid.gov.vn/",
            "https://www.techcombank.com.vn/ca-nhan",
            "https://mbbank.com.vn/",
            "https://zalopay.vn/",
            "https://github.com/k4z3x0r/kazexor-patches"
        };
        for (String url : safeUrls) {
            PhishingLinkGuard.Analysis a = PhishingLinkGuard.analyzeUrl(url);
            assertEquals("Expected SAFE for " + url, PhishingLinkGuard.RISK_SAFE, a.riskLevel);
            assertFalse("Should not prompt for " + url, a.shouldPrompt(true));
        }
    }

    @Test
    public void detectsPunycodeAndHomoglyphSpoofing() {
        PhishingLinkGuard.Analysis puny = PhishingLinkGuard.analyzeUrl("https://xn--vietcmbank-75a.com/login");
        assertEquals(PhishingLinkGuard.RISK_CRITICAL, puny.riskLevel);
        assertTrue(puny.reasons.contains(PhishingLinkGuard.REASON_PUNYCODE));
        assertTrue(puny.shouldPrompt(false));

        // Cyrillic 'а' (U+0430) inside "zalo"
        PhishingLinkGuard.Analysis homo = PhishingLinkGuard.analyzeUrl("https://z\u0430lo.me/verify");
        assertEquals(PhishingLinkGuard.RISK_CRITICAL, homo.riskLevel);
        assertTrue(homo.reasons.contains(PhishingLinkGuard.REASON_HOMOGLYPH));
    }

    @Test
    public void detectsUserinfoAtSpoofingDirectApkAndBrandLookalikes() {
        PhishingLinkGuard.Analysis atSpoof = PhishingLinkGuard.analyzeUrl(
            "https://vietcombank.com.vn@evil-login.xyz/auth");
        assertEquals(PhishingLinkGuard.RISK_CRITICAL, atSpoof.riskLevel);
        assertTrue(atSpoof.reasons.contains(PhishingLinkGuard.REASON_USERINFO_SPOOF));
        assertEquals("evil-login.xyz", atSpoof.host);

        PhishingLinkGuard.Analysis apk = PhishingLinkGuard.analyzeUrl(
            "https://dichvucong-capnhat.xyz/download/VNeID_v2.apk");
        assertEquals(PhishingLinkGuard.RISK_CRITICAL, apk.riskLevel);
        assertTrue(apk.reasons.contains(PhishingLinkGuard.REASON_DIRECT_APK));
        assertTrue(apk.reasons.contains(PhishingLinkGuard.REASON_BRAND_SPOOF));

        PhishingLinkGuard.Analysis fakeBank = PhishingLinkGuard.analyzeUrl(
            "https://vietc0mbank-xacthuc.top/otp");
        assertEquals(PhishingLinkGuard.RISK_CRITICAL, fakeBank.riskLevel);
        assertTrue(fakeBank.reasons.contains(PhishingLinkGuard.REASON_BRAND_SPOOF));
    }

    @Test
    public void detectsRawIpShortenersDangerousSchemesAndBidiOverrides() {
        PhishingLinkGuard.Analysis ip = PhishingLinkGuard.analyzeUrl("http://185.220.101.5:8080/login");
        assertTrue(ip.riskLevel >= PhishingLinkGuard.RISK_WARNING);
        assertTrue(ip.reasons.contains(PhishingLinkGuard.REASON_IP_LITERAL));

        PhishingLinkGuard.Analysis decIp = PhishingLinkGuard.analyzeUrl("http://3232235777/admin");
        assertTrue(decIp.reasons.contains(PhishingLinkGuard.REASON_IP_LITERAL));

        PhishingLinkGuard.Analysis shortener = PhishingLinkGuard.analyzeUrl("https://bit.ly/3xFake1");
        assertEquals(PhishingLinkGuard.RISK_NOTICE, shortener.riskLevel);
        assertTrue(shortener.isShortener);
        assertTrue(shortener.shouldPrompt(true));
        assertFalse(shortener.shouldPrompt(false));

        PhishingLinkGuard.Analysis js = PhishingLinkGuard.analyzeUrl("javascript:alert(1)");
        assertEquals(PhishingLinkGuard.RISK_CRITICAL, js.riskLevel);
        assertTrue(js.reasons.contains(PhishingLinkGuard.REASON_DANGEROUS_SCHEME));

        PhishingLinkGuard.Analysis bidi = PhishingLinkGuard.analyzeUrl("https://example.com/\u202Ekpa.txt");
        assertEquals(PhishingLinkGuard.RISK_CRITICAL, bidi.riskLevel);
        assertTrue(bidi.reasons.contains(PhishingLinkGuard.REASON_BIDI_OVERRIDE));
    }

    @Test
    public void ssrfIpFilterBlocksPrivateLoopbackCgnatAndAllowsPublicAddresses() {
        // Blocked IPv4 ranges
        assertFalse(PhishingLinkGuard.isPublicIpBytes(new byte[] { 127, 0, 0, 1 }));
        assertFalse(PhishingLinkGuard.isPublicIpBytes(new byte[] { 10, 0, 0, 1 }));
        assertFalse(PhishingLinkGuard.isPublicIpBytes(new byte[] { (byte) 192, (byte) 168, 1, 1 }));
        assertFalse(PhishingLinkGuard.isPublicIpBytes(new byte[] { (byte) 172, 16, 0, 5 }));
        assertFalse(PhishingLinkGuard.isPublicIpBytes(new byte[] { (byte) 169, (byte) 254, (byte) 169, (byte) 254 }));
        assertFalse(PhishingLinkGuard.isPublicIpBytes(new byte[] { 100, 64, 0, 1 }));
        assertFalse(PhishingLinkGuard.isPublicIpBytes(new byte[] { 0, 0, 0, 0 }));
        assertFalse(PhishingLinkGuard.isPublicIpBytes(new byte[] { (byte) 224, 0, 0, 1 }));

        // Public IPv4
        assertTrue(PhishingLinkGuard.isPublicIpBytes(new byte[] { 1, 1, 1, 1 }));
        assertTrue(PhishingLinkGuard.isPublicIpBytes(new byte[] { 8, 8, 8, 8 }));
        assertTrue(PhishingLinkGuard.isPublicIpBytes(new byte[] { (byte) 172, 32, 0, 1 }));

        // IPv6 loopback (::1), ULA (fc00::1), link-local (fe80::1), IPv4-mapped private (::ffff:127.0.0.1)
        byte[] v6Loopback = new byte[16];
        v6Loopback[15] = 1;
        assertFalse(PhishingLinkGuard.isPublicIpBytes(v6Loopback));

        byte[] v6Ula = new byte[16];
        v6Ula[0] = (byte) 0xFD;
        v6Ula[15] = 1;
        assertFalse(PhishingLinkGuard.isPublicIpBytes(v6Ula));

        byte[] v6MappedPriv = new byte[] { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, (byte) 0xFF, (byte) 0xFF, 127, 0, 0, 1 };
        assertFalse(PhishingLinkGuard.isPublicIpBytes(v6MappedPriv));

        // Public IPv6 (2606:4700:4700::1111)
        byte[] v6Public = new byte[] { 0x26, 0x06, 0x47, 0x00, 0x47, 0x00, 0, 0, 0, 0, 0, 0, 0, 0, 0x11, 0x11 };
        assertTrue(PhishingLinkGuard.isPublicIpBytes(v6Public));
    }

    @Test
    public void formatsBilingualReasonsSummary() {
        PhishingLinkGuard.Analysis a = PhishingLinkGuard.analyzeUrl("https://vneid-fake.xyz/app.apk");
        String vi = PhishingLinkGuard.buildReasonsSummary(a, true);
        String en = PhishingLinkGuard.buildReasonsSummary(a, false);
        assertTrue(vi.contains("vneid-fake.xyz") && vi.contains("APK"));
        assertTrue(en.contains("vneid-fake.xyz") && en.contains("APK"));
    }
}
