package org.local.x2;

import static org.junit.Assert.assertTrue;
import org.junit.Test;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeoutException;
import org.json.*;
import org.local.x2.Snapshot.Item;

/** Synthetic fixtures only: no sockets, SDK or connected hardware. */
public final class MergeTest {
    private static final String HUB = "fixture|3|16";
    private static final String OTHER = "second|3|16";
    private static final Map<Integer,Integer> AUTO = Collections.emptyMap();

    static String repeat(String s, int n) { return String.join("",Collections.nCopies(n,s)); }

    static Item item(int id, int profile, String name) throws Exception {
        JSONObject h = new JSONObject().put("deviceid",id).put("librarytype",id>100 ? 0 : 1)
                .put("devicename",name).put("brandname","ACME").put("libraryid",repeat(Snapshot.octet(profile),16))
                .put("modelname",repeat("00",60)).put("sortorder",1);
        for (String key : "tag iconid devicemodel hiddenflag sourcestatus irchannelstatus powerstatus powermode".split(" "))
            h.put(key,0);
        Item item = new Item(h,id>100,false);
        for (String part : Snapshot.PARTS) item.section(part,new JSONArray());
        return item;
    }

    static JSONObject key(int id,int button,String data) throws Exception {
        return new JSONObject().put("deviceid",id).put("buttonid",button).put("librarytype",13)
                .put("buttonname","Power").put("buttoncode",22).put("librarydata",data);
    }

    static Item activity(int owner,int device,int button) throws Exception {
        Item a = item(owner,0,"Watch");
        JSONObject m = new JSONObject().put("deviceid",owner).put("buttonid",16);
        for (String p : Snapshot.PRESSES)
            m.put(p+"deviceid",device).put(p+"buttonid",button).put(p+"buttoncode",22);
        a.section("mappings",new JSONArray().put(m));
        macro(a,device,button);
        return a;
    }

    static void macro(Item a,int device,int button) throws Exception {
        String step = Snapshot.octet(device)+Snapshot.octet(button)+"00000000001600ff";
        a.section("macros",new JSONArray().put(new JSONObject().put("deviceid",a.id)
                .put("buttonid",31).put("buttonname","Start").put("keynum",2)
                .put("librarydata",step+repeat("ff",9)+"17")));
    }

    static Snapshot snapshot(String identity, Item... items) throws Exception {
        Snapshot s = Snapshot.connected(identity);
        for (Item item : items) s.add(item);
        return s;
    }

    interface Attempt { void run() throws Exception; }
    static void reject(Attempt attempt) throws Exception {
        try { attempt.run(); throw new AssertionError("Expected rejection"); }
        catch (IllegalArgumentException | JSONException | IOException | TimeoutException
                | java.util.concurrent.ExecutionException | InterruptedException expected) {}
    }

    @Test public void validation() throws Exception {
        Item tv = item(2,1,"TV ®");
        tv.section("keys",new JSONArray().put(key(2,5,"ab12")));
        Snapshot s = snapshot(HUB,tv,activity(101,2,5));
        String json = s.encode();
        assertTrue(!json.contains("fixture"));
        assertTrue(Snapshot.decode(json.getBytes(StandardCharsets.UTF_8)).encode().equals(json));
        ByteArrayOutputStream encrypted = new ByteArrayOutputStream();
        char[] password = "fixture only".toCharArray();
        Archive.write(encrypted,password,json.getBytes(StandardCharsets.UTF_8));
        assertTrue(Snapshot.decode(Archive.read(new ByteArrayInputStream(encrypted.toByteArray()),password))
                .encode().equals(json));
        reject(() -> Snapshot.decode(json.replace("ab12","zxyz").getBytes(StandardCharsets.UTF_8)));
        reject(() -> Snapshot.decode(json.replace("\"schema\":1","\"schema\":2").getBytes(StandardCharsets.UTF_8)));
        reject(() -> Snapshot.decode((json+"{}").getBytes(StandardCharsets.UTF_8)));
        reject(() -> Snapshot.decode(repeat("[",10000).getBytes(StandardCharsets.UTF_8)));
        reject(() -> snapshot(HUB,activity(101,2,5)).validate());
        reject(() -> snapshot(HUB,tv,activity(101,2,6)).validate());
        Item cycle = item(1,1,"Cycle");
        macro(cycle,1,31);
        reject(() -> snapshot(HUB,cycle).validate());
        reject(() -> tv.section("keys",new JSONArray().put(key(3,1,"abcd"))));
        reject(() -> tv.section("keys",new JSONArray().put(key(2,1,"ab")).put(key(2,1,"cd"))));
        JSONObject raw = new JSONObject().put("librarytype",28).put("deviceid",1).put("devicename","SENSITIVE");
        Item redacted = new Item(raw,false,false);
        assertTrue(!snapshot(HUB,redacted).encode().contains("SENSITIVE"));
        Merge excluded = new Merge(snapshot(HUB,redacted,activity(101,1,6)),snapshot(OTHER),AUTO);
        assertTrue(!excluded.ready() && excluded.summary().contains("Unsupported: 1"));
    }

    @Test public void matching() throws Exception {
        Item tv = item(7,1,"TV");
        Item renamed = item(7,1,"Old TV");
        renamed.section("keys",new JSONArray().put(key(7,42,"1234")));
        Snapshot incoming = snapshot(HUB,tv);
        Snapshot current = snapshot(HUB,renamed,item(8,3,"Other"));
        Merge edit = new Merge(incoming,current,AUTO);
        assertTrue(edit.writes.size()==1 && edit.writes.get(0).section.equals("editDevice"));
        assertTrue(edit.expected.items.get(7).part("keys").length()==1 && edit.expected.items.size()==2);
        assertTrue(!new Merge(incoming,edit.expected,AUTO).ready());
        assertTrue(!new Merge(incoming,snapshot(HUB,item(7,2,"TV")),AUTO).ready());
        Snapshot duplicates = snapshot(OTHER,item(1,1,"TV"),item(2,1,"Bedroom"));
        assertTrue(new Merge(incoming,duplicates,AUTO).summary().contains("Conflict: 1"));
        assertTrue(new Merge(incoming,duplicates,Collections.singletonMap(7,2)).ready());
        assertTrue(!new Merge(incoming,duplicates,Collections.singletonMap(7,-2)).ready());
        assertTrue(new Merge(incoming,duplicates,Collections.singletonMap(7,Merge.ADD)).expected.items.size()==3);
        assertTrue(!new Merge(incoming,duplicates,Collections.singletonMap(7,Merge.SKIP)).ready());
        Snapshot full = snapshot(OTHER);
        for (int i=1; i<=50; i++) full.add(item(i,i+1,"Device"+i));
        assertTrue(!new Merge(incoming,full,AUTO).ready());
        Item a = item(3,0,"Learned"), b = item(6,0,"Learned");
        a.section("keys",new JSONArray().put(key(3,4,"1201")));
        b.section("keys",new JSONArray().put(key(6,9,"1201")));
        orderAndInput(a,4);
        orderAndInput(b,9);
        Snapshot learned = snapshot(HUB,a,activity(102,3,4));
        Merge map = new Merge(learned,snapshot(OTHER,b),AUTO);
        assertTrue(map.summary(), map.ready());
        Item watch = map.expected.items.get(101);
        JSONObject presses = watch.part("mappings").getJSONObject(0);
        for (String p : Snapshot.PRESSES) {
            assertTrue(presses.getInt(p+"deviceid")==6);
            assertTrue(presses.getInt(p+"buttonid")==9);
        }
        String steps = watch.part("macros").getJSONObject(0).getString("librarydata");
        assertTrue(steps.startsWith("0609") && steps.endsWith(repeat("ff",9)+"17"));
        Merge again = new Merge(learned,map.expected,AUTO);
        assertTrue(again.summary(), again.summary().contains("Unchanged: 2") && again.writes.isEmpty());
        b.section("sort",new JSONArray());
        b.section("source",new JSONArray());
        b.section("keys",new JSONArray().put(key(6,4,"dead")));
        assertTrue(!new Merge(learned,snapshot(OTHER,b),Collections.singletonMap(3,-6)).ready());
    }

    static void orderAndInput(Item item, int button) throws Exception {
        String id = Snapshot.octet(button);
        JSONObject order = new JSONObject().put("deviceid",item.id).put("msg",id+"01");
        item.section("sort",new JSONArray().put(order));
        JSONObject source = new JSONObject().put("deviceid",item.id).put("sourcetype",1)
                .put("sourcenum",1).put("startposition",1).put("restartposition",0)
                .put("menu_msg",id+repeat("00",47)).put("key_num",id+repeat("00",70));
        for (String field : new String[]{"key_start","key_up","key_down","key_end"})
            source.put(field,id+repeat("00",8));
        item.section("source",new JSONArray().put(source));
    }

    static final class Fake implements HubPort {
        String identity = HUB;
        Snapshot state;
        boolean silent, failRead, synced, ignoreWrites;
        int writes, failAt;
        Fake(Snapshot state) { this.state = state; }
        public String identity() { return identity; }
        public void read(String section,int id,Reply reply) {
            if (silent) return;
            if (failRead) { reply.failed("fixture"); return; }
            if (id==0) {
                JSONArray list = new JSONArray();
                for (Item item : state.items.values()) if (item.kind().equals(section)) list.put(item.header);
                reply.done(list.toString());
            } else {
                Item item = state.items.get(id);
                reply.done(section.equals("power") ? item.header.optString("powermode") : item.part(section).toString());
            }
        }
        public void write(String section,String data,Reply reply) {
            if (++writes==failAt) { reply.failed("interrupted"); return; }
            try {
                if (!ignoreWrites) {
                    boolean array = data.startsWith("[");
                    JSONArray list = array ? new JSONArray(data) : new JSONArray().put(new JSONObject(data));
                    JSONObject first = list.getJSONObject(0);
                    int id = first.getInt("deviceid");
                    if (section.equals("devices") || section.equals("activities")) {
                        Item item = new Item(first,id>100,false);
                        for (String part : Snapshot.PARTS) item.section(part,new JSONArray());
                        state.add(item);
                    } else if (section.startsWith("edit") || section.equals("power")) {
                        Item old = state.items.get(id);
                        Item item = new Item(first,id>100,false);
                        for (String part : Snapshot.PARTS) item.section(part,old.part(part));
                        state.items.put(id,item);
                    } else state.items.get(id).section(section,list);
                }
                reply.done("true");
            } catch (Exception e) { throw new AssertionError(e); }
        }
        public void cancel() {}
        public void sync(Reply reply) { synced = true; reply.done("true"); }
        HubBackupAdapter connect() throws Exception {
            return new HubBackupAdapter(this,Runnable::run,HUB,ignored -> {},20);
        }
    }

    @Test public void transport() throws Exception {
        Item tv = item(7,1,"TV");
        tv.section("keys",new JSONArray().put(key(7,3,"abcd")));
        Snapshot file = snapshot(OTHER,tv,activity(103,7,3));
        Fake hub = new Fake(snapshot(HUB,item(1,2,"Unrelated")));
        try (HubBackupAdapter job = hub.connect()) {
            reject(hub::connect);
            Merge plan = new Merge(file,job.snapshot(),AUTO);
            assertTrue(plan.ready() && hub.writes==0);
            reject(() -> job.apply(plan, s -> { throw new IOException("Provider failed"); }));
            hub.identity = OTHER;
            reject(() -> job.apply(plan, s -> {}));
            hub.identity = HUB;
            hub.failRead = true;
            reject(job::snapshot);
            hub.failRead = false;
            hub.silent = true;
            reject(job::snapshot);
            hub.silent = false;
            hub.state.add(item(4,4,"Changed"));
            reject(() -> job.apply(plan,s -> {}));
            assertTrue(hub.writes==0);
            Merge fresh = new Merge(file,job.snapshot(),AUTO);
            job.apply(fresh,s -> { assertTrue(hub.writes==0); });
            assertTrue(hub.synced && hub.state.items.size()==4);
            assertTrue(new Merge(file,job.snapshot(),AUTO).summary().contains("Unchanged: 2"));
            Snapshot edited = job.snapshot();
            edited.items.get(2).header.put("devicename","New TV");
            edited.items.get(101).header.put("devicename","New activity");
            Merge update = new Merge(edited,job.snapshot(),AUTO);
            assertTrue(update.writes.size()==2 && update.writes.get(1).section.equals("editActivity"));
            job.apply(update,s -> {});
            assertTrue(hub.state.items.get(2).name().equals("New TV"));
            assertTrue(hub.state.items.get(101).name().equals("New activity"));
            assertTrue(!new Merge(edited,job.snapshot(),AUTO).ready());
        }
        Fake broken = new Fake(snapshot(HUB));
        try (HubBackupAdapter job = broken.connect()) {
            Merge plan = new Merge(file,job.snapshot(),AUTO);
            broken.failAt=2;
            reject(() -> job.apply(plan,s -> {}));
            assertTrue(job.acknowledged==1 && broken.writes==2 && !broken.synced);
        }
        Fake lost = new Fake(snapshot(HUB));
        try (HubBackupAdapter job = lost.connect()) {
            Merge plan = new Merge(file,job.snapshot(),AUTO);
            lost.ignoreWrites = true;
            reject(() -> job.apply(plan,s -> {}));
            assertTrue(!lost.synced);
            job.cancel();
            reject(job::snapshot);
        }
    }

    @Test public void frames() {
        for (boolean activity : new boolean[]{false,true}) {
            byte[] f = new byte[218];
            f[3]=(byte)(activity ? 55 : 7);
            f[4]=f[6]=f[7]=f[9]=1;
            f[11]=42;
            X2Frames.edit(Collections.singletonList(f),activity);
            assertTrue(f[11]==42 && f[3]==(activity ? 56 : 8));
            int sum=0;
            for (int i=0; i<217; i++) sum += f[i];
            assertTrue((byte)sum==f[217]);
        }
        byte[] first = new byte[255], last = new byte[69];
        first[3]=last[3]=70;
        first[12]=4;
        X2Frames.input(Arrays.asList(first,last),repeat("ab",71));
        assertTrue((first[243]&255)==171 && (last[7]&255)==171);
    }
}
