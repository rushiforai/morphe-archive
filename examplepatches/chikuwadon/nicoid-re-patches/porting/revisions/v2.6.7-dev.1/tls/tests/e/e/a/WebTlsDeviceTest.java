package e.e.a;

import java.io.InputStream;
import java.io.OutputStream;
import java.security.Key;
import java.security.KeyStore;
import java.security.KeyStoreSpi;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.cert.Certificate;
import java.util.*;

public final class WebTlsDeviceTest {
    static int checks;
    static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }
    static final class TestCertificate extends Certificate {
        final byte[] bytes;
        TestCertificate(int n) { super("fixture"); bytes = new byte[]{(byte)n}; }
        public byte[] getEncoded(){ return bytes.clone(); }
        public void verify(PublicKey k) {}
        public void verify(PublicKey k,String p) {}
        public String toString(){return "fixture";}
        public PublicKey getPublicKey(){return null;}
    }
    static String hash(Certificate c) throws Exception {
        StringBuilder s = new StringBuilder();
        for(byte b:MessageDigest.getInstance("SHA-256").digest(c.getEncoded()))
            s.append(String.format(Locale.ROOT,"%02x",b&255));
        return s.toString();
    }
    static final class Fixture extends KeyStoreSpi {
        final Map<String,Certificate> items = new HashMap<>();
        final List<String> seen = new ArrayList<>();
        boolean broken;
        public Certificate engineGetCertificate(String alias) {
            seen.add(alias);
            if(broken) throw new UnsupportedOperationException();
            return items.get(alias);
        }
        public Enumeration<String> engineAliases(){throw new AssertionError("must not enumerate stores");}
        public Date engineGetCreationDate(String a){return null;}
        public Key engineGetKey(String a,char[] p){return null;}
        public Certificate[] engineGetCertificateChain(String a){return null;}
        public boolean engineContainsAlias(String a){return items.containsKey(a);}
        public int engineSize(){return items.size();}
        public boolean engineIsKeyEntry(String a){return false;}
        public boolean engineIsCertificateEntry(String a){return items.containsKey(a);}
        public String engineGetCertificateAlias(Certificate c){return null;}
        public void engineSetKeyEntry(String a,Key k,char[] p,Certificate[] c){throw new AssertionError("no trust changes");}
        public void engineSetKeyEntry(String a,byte[] b,Certificate[] c){throw new AssertionError("no trust changes");}
        public void engineSetCertificateEntry(String a,Certificate c){throw new AssertionError("no trust changes");}
        public void engineDeleteEntry(String a){throw new AssertionError("no trust changes");}
        public void engineStore(OutputStream out,char[] p){throw new AssertionError("no trust changes");}
        public void engineLoad(InputStream in,char[] p){}
    }
    static final class TestStore extends KeyStore {
        TestStore(Fixture f) throws Exception {super(f,null,"fixture");load(null);}
    }
    public static void main(String[] args) throws Exception {
        TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Honolulu"));
        check(WebTlsDevice267.utc(0).equals("1970-01-01 00:00 UTC"),"clock is UTC, independent of timezone");
        check(WebTlsDevice267.eventClock().matches("\\nDevice clock at SSL callback: [0-9]{4}-[0-9]{2}-[0-9]{2} [0-9]{2}:[0-9]{2} UTC"),"bounded timestamp only");
        check(WebTlsDevice267.patch("2026-12-01").equals("2026-12-01"),"known patch date");
        for(String s: new String[]{null,"","user@device.local","2026-12-1","2026-12-01\nprivate"})
            check(WebTlsDevice267.patch(s).equals("unknown"),"redact invalid patch data");
        Fixture f=new Fixture();
        TestStore store=new TestStore(f);
        Certificate expected=new TestCertificate(42);
        Certificate wrong=new TestCertificate(43);
        String sha=hash(expected);
        f.items.put("system:test.0",wrong);
        f.items.put("system:test.1",expected);
        check(WebTlsDevice267.knownSystemRoot(store,"test",sha).equals("present"),"real digest match after collision");
        check(f.seen.equals(Arrays.asList("system:test.0","system:test.1")),"stop after exact system match");
        f.seen.clear();f.items.remove("system:test.1");f.items.put("user:test.1",expected);
        check(WebTlsDevice267.knownSystemRoot(store,"test",sha).equals("not found in checked system aliases"),"user anchor not consulted");
        check(f.seen.equals(Arrays.asList("system:test.0","system:test.1","system:test.2","system:test.3")),"bounded reads only");
        f.seen.clear();f.broken=true;
        check(WebTlsDevice267.knownSystemRoot(store,"test",sha).equals("unavailable"),"store error safely reported");
        check(WebTlsDevice267.details().contains("not the WebView's certificate-path result"),"no diagnostic trust claim");
        System.out.println("TLS device evidence: "+checks+" assertions passed");
    }
}
