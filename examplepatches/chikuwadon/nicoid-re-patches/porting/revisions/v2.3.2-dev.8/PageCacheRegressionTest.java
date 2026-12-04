package e.e.a;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;

public final class PageCacheRegressionTest {
    static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    static class Connection extends HttpURLConnection {
        final byte[] body;
        int reads;
        Connection(String name, String value) throws Exception {
            super(new URL("https://www.nicovideo.jp/search/" + name));
            body = ("<meta name=\"server-response\" content=\"" + value + "\">").getBytes(StandardCharsets.UTF_8);
        }
        @Override public InputStream getInputStream() throws IOException {
            reads++; return new ByteArrayInputStream(body);
        }
        @Override public void disconnect() { }
        @Override public void connect() { }
        @Override public boolean usingProxy() { return false; }
    }
    static byte[] read(Connection connection) throws IOException {
        try (InputStream input = PageCache.input(connection); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            for (int n; (n=input.read(buffer))!=-1;) output.write(buffer,0,n);
            return output.toByteArray();
        }
    }
    static String oldHeaderText(Connection c) {
        Map<String,List<String>> h=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        h.putAll(c.getRequestProperties());
        return h.toString();
    }
    static void headerCollision() throws Exception {
        PageCache.refresh();
        Connection single=new Connection("collision","single"), multiple=new Connection("collision","multiple");
        single.setRequestProperty("X-A","one, two");
        multiple.addRequestProperty("X-A","one"); multiple.addRequestProperty("X-A","two");
        check(oldHeaderText(single).equals(oldHeaderText(multiple)),"Fixture must reproduce old cache-key collision");
        check(Arrays.equals(read(single),single.body),"Single value fetched");
        check(Arrays.equals(read(multiple),multiple.body),"Distinct header list must not reuse single-value page");
        check(single.reads==1 && multiple.reads==1,"Each distinct request fetched exactly once");
        Connection repeat=new Connection("collision","wrong-if-fetched");
        repeat.setRequestProperty("X-A","one, two");
        check(Arrays.equals(read(repeat),single.body) && repeat.reads==0,"Identical header values still reuse cache");
        Connection cookieA=new Connection("cookies","a"),cookieB=new Connection("cookies","b");
        cookieA.setRequestProperty("Cookie","user_session=a");cookieB.setRequestProperty("Cookie","user_session=b");
        check(Arrays.equals(read(cookieA),cookieA.body)&&Arrays.equals(read(cookieB),cookieB.body),"Cookie scopes separated");
        Connection ordered=new Connection("order","a"),reordered=new Connection("order","b");
        ordered.setRequestProperty("X-A","a");ordered.setRequestProperty("X-B","b");
        reordered.setRequestProperty("X-B","b");reordered.setRequestProperty("X-A","a");
        check(Arrays.equals(read(ordered),ordered.body)&&Arrays.equals(read(reordered),ordered.body)&&reordered.reads==0,
            "Header insertion order does not affect cache");
        Connection oversized=new Connection("oversized","a");
        char[] large=new char[65536];Arrays.fill(large,'a');
        oversized.setRequestProperty("X-A",new String(large));
        read(oversized);read(oversized);
        check(oversized.reads==2,"Unencodable oversized header bypasses cache");
    }
    static void refreshRace() throws Exception {
        PageCache.refresh();
        CountDownLatch entered=new CountDownLatch(1), finish=new CountDownLatch(1);
        Connection old=new Connection("refresh","old") {
            @Override public InputStream getInputStream() throws IOException {
                entered.countDown();
                try {
                    if(!finish.await(5,TimeUnit.SECONDS))throw new IOException("test deadline");
                } catch(InterruptedException error) {Thread.currentThread().interrupt();throw new InterruptedIOException();}
                return super.getInputStream();
            }
        };
        ExecutorService workers=Executors.newSingleThreadExecutor();
        try {
            Future<byte[]> pending=workers.submit(()->read(old));
            check(entered.await(5,TimeUnit.SECONDS),"Old request started");
            Field field=PageCache.class.getDeclaredField("flights");field.setAccessible(true);
            synchronized(PageCache.class){check(((Map<?,?>)field.get(null)).size()==1,"Old flight registered");}
            PageCache.refresh();
            synchronized(PageCache.class){check(((Map<?,?>)field.get(null)).isEmpty(),"Obsolete flights no longer occupy current slots");}
            Connection fresh=new Connection("refresh","new");
            check(Arrays.equals(read(fresh),fresh.body),"New request not blocked by obsolete flight");
            finish.countDown();
            check(Arrays.equals(pending.get(5,TimeUnit.SECONDS),old.body),"Existing caller still completes");
            Connection after=new Connection("refresh","wrong-if-fetched");
            check(Arrays.equals(read(after),fresh.body)&&after.reads==0,"Old flight cannot repopulate current cache");
        } finally {finish.countDown();workers.shutdownNow();}
    }
    public static void main(String[] args) throws Exception {
        headerCollision();refreshRace();
        System.out.println("PASS PageCache header framing, cookie scope, deterministic order, oversized bypass, refresh-flight race");
    }
}
