package org.local.x2;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import org.json.*;

/** Only the allowlisted local wire fields cross the archive boundary. */
final class Snapshot {
    static final int LIMIT = 50;
    static final String[] PARTS = {"mappings", "macros", "keys", "sort", "source"};
    static final String[] PRESSES = {"shortpress", "longpress"};
    final SortedMap<Integer, Item> items = new TreeMap<>();
    final String hub;
    final int hardware, firmware;

    Snapshot(String hub, int hardware, int firmware) {
        require(hub.matches("[a-f0-9]{64}") && hardware == 3 && firmware >= 0);
        this.hub = hub;
        this.hardware = hardware;
        this.firmware = firmware;
    }

    static Snapshot connected(String identity) throws Exception {
        String[] fields = identity.split("\\|", -1);
        require(fields.length == 3 && !fields[0].isEmpty());
        byte[] hash = MessageDigest.getInstance("SHA-256").digest(fields[0].getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for (byte b : hash) hex.append(octet(b & 255));
        return new Snapshot(hex.toString(), Integer.parseInt(fields[1]), Integer.parseInt(fields[2]));
    }

    static void require(boolean ok) {
        if (!ok) throw new IllegalArgumentException("Invalid or unsupported X2 configuration");
    }

    static String octet(int i) {
        require(i >= 0 && i <= 255);
        return Integer.toHexString(256 + i).substring(1);
    }

    static int number(JSONObject o, String key) throws JSONException {
        Object n = o.get(key);
        require(n instanceof Integer);
        return (Integer)n;
    }

    static int field(JSONObject o, String key) throws JSONException {
        int i = number(o, key);
        require(i >= 0 && i <= 255);
        return i;
    }

    private static void fields(JSONObject dst, JSONObject src, String names) throws JSONException {
        for (String key : names.split(" ")) dst.put(key, field(src, key));
    }

    private static String text(JSONObject o, String key) throws JSONException {
        Object value = o.get(key);
        require(value instanceof String);
        String s = (String)value;
        require(s.length() <= 30 && !s.contains("\0") && StandardCharsets.UTF_8.newEncoder().canEncode(s));
        return s;
    }

    private static String hex(JSONObject o, String key, int min, int max) throws JSONException {
        Object value = o.get(key);
        require(value instanceof String);
        String s = (String)value;
        require(s.length() % 2 == 0 && s.length() >= min*2 && s.length() <= max*2
                && s.matches("[a-fA-F0-9]*"));
        return s.toLowerCase(Locale.ROOT);
    }

    static boolean portable(int type) {
        return type == 1 || type == 3 || type == 29 || type == 30;
    }

    static final class Item {
        final int id, type;
        final boolean activity, excluded;
        final JSONObject header;
        final Map<String, JSONArray> parts = new LinkedHashMap<>();
        final Set<Integer> dependencies = new TreeSet<>();

        Item(JSONObject raw, boolean activity, boolean excluded) throws JSONException {
            this.activity = activity;
            id = field(raw, "deviceid");
            require(activity ? id >= 101 && id < 201 : id > 0 && id <= 100);
            type = field(raw, "librarytype");
            this.excluded = excluded || (!activity && !portable(type));
            header = new JSONObject().put("deviceid", id).put("librarytype", type);
            if (this.excluded) return;
            fields(header, raw, "tag iconid sortorder devicemodel hiddenflag sourcestatus irchannelstatus powerstatus powermode");
            header.put("devicename", text(raw,"devicename")).put("brandname", text(raw,"brandname"));
            String model = hex(raw,"modelname",60,60);
            // ActivitySets stamps byte 4 on import, while the native editor clears it.
            if (activity) model = model.substring(0,8)+"00"+model.substring(10);
            header.put("libraryid", hex(raw,"libraryid",16,16)).put("modelname", model);
        }

        String name() { return header.optString("devicename", "Excluded command type " + type); }
        JSONArray part(String key) { return parts.get(key); }
        String kind() { return activity ? "activities" : "devices"; }

        void section(String section, JSONArray raw) throws JSONException {
            boolean single = section.equals("sort") || section.equals("source");
            require(raw.length() <= (single ? 1 : 255));
            SortedMap<Integer, JSONObject> byButton = new TreeMap<>();
            for (int i = 0; i < raw.length(); i++) {
                JSONObject src = raw.getJSONObject(i);
                require(field(src, "deviceid") == id);
                JSONObject dst = new JSONObject().put("deviceid", id);
                int button = single ? 0 : field(src, "buttonid");
                if (!single) dst.put("buttonid", button);
                require(byButton.put(button, dst) == null);
                switch (section) {
                case "keys":
                    int keyType = field(src, "librarytype");
                    require(portable(keyType) || keyType == 13);
                    dst.put("librarytype", keyType).put("buttoncode", number(src,"buttoncode"));
                    dst.put("buttonname", text(src,"buttonname")).put("librarydata",hex(src,"librarydata",1,65535));
                    break;
                case "macros":
                    int count = field(src, "keynum");
                    String data = hex(src,"librarydata",count*10,count*10);
                    require(count > 0);
                    dst.put("keynum", count).put("buttonname", text(src,"buttonname")).put("librarydata",data);
                    for (int p = 0; p < data.length(); p += 20) {
                        int ref = Integer.parseInt(data.substring(p,p+2),16);
                        if (ref == 255) require(data.startsWith("ffffffffffffffffff", p));
                        else {
                            require(ref > 0 && ref <= 100);
                            dependencies.add(ref);
                        }
                    }
                    break;
                case "mappings":
                    for (String press : PRESSES) {
                        int ref = field(src, press+"deviceid");
                        dst.put(press+"deviceid", ref).put(press+"buttonid", field(src,press+"buttonid"))
                                .put(press+"buttoncode", number(src,press+"buttoncode"));
                        if (ref != 0 && ref != 255) dependencies.add(ref);
                    }
                    break;
                case "sort":
                    String order = hex(src,"msg",0,511);
                    // KeySortGets includes the object checksum; KeySortSets adds its own.
                    if (order.length() % 4 == 2) {
                        int sum = 1 + (order.length()/2 + 250)/247 + id;
                        int last = order.length()-2;
                        for (int p=0; p<last; p+=2) sum += Integer.parseInt(order.substring(p,p+2),16);
                        require(order.endsWith(octet(sum & 255)));
                        order = order.substring(0,last);
                    }
                    Set<Integer> sorted = new HashSet<>();
                    for (int p=0; p<order.length(); p+=4)
                        require(sorted.add(Integer.parseInt(order.substring(p,p+2),16)));
                    dst.put("msg", order);
                    break;
                case "source":
                    for (String key : new String[]{"sourcetype","sourcenum","startposition","restartposition"}) {
                        int value = number(src,key);
                        require(value >= -128 && value <= 255);
                        dst.put(key,value & 255);
                    }
                    require(dst.getInt("sourcenum") <= 127);
                    int bytes = dst.getInt("sourcenum") * 48;
                    dst.put("menu_msg",hex(src,"menu_msg",bytes,bytes));
                    for (String k : new String[]{"key_start","key_up","key_down","key_end"})
                        dst.put(k,hex(src,k,9,9));
                    dst.put("key_num",hex(src,"key_num",71,71));
                    break;
                default: throw new IllegalArgumentException();
                }
            }
            parts.put(section, new JSONArray(byButton.values()));
        }

        static Item from(JSONObject raw, boolean activity, Map<String,JSONArray> parts) throws JSONException {
            boolean redact = false;
            if (parts.containsKey("keys")) {
                JSONArray keys = parts.get("keys");
                for (int i = 0; i < keys.length(); i++) {
                    int type = field(keys.getJSONObject(i),"librarytype");
                    if (!portable(type) && type != 13) redact = true;
                }
            }
            Item item = new Item(raw, activity, redact);
            if (!item.excluded) {
                for (String part : PARTS) {
                    boolean mandatory = !activity || part.equals("mappings") || part.equals("macros");
                    item.section(part, mandatory ? parts.get(part) : new JSONArray());
                }
            }
            return item;
        }

        JSONObject json() throws JSONException {
            JSONObject o = new JSONObject().put("kind",kind()).put("header",header).put("excluded",excluded);
            if (!excluded) {
                for (String part : PARTS) o.put(part,part(part));
                o.put("retry","unavailable");
            }
            return o;
        }
    }

    void add(Item item) {
        require(!items.containsKey(item.id));
        items.put(item.id,item);
        require(items.size() <= 2 * LIMIT);
    }

    void validate() throws JSONException {
        int devices = 0;
        Map<Integer,Set<Integer>> edges = new TreeMap<>();
        Set<Integer> defined = new HashSet<>();
        for (Item item : items.values()) {
            if (item.excluded) continue;
            for (String section : new String[]{"keys","macros"}) {
                JSONArray list = item.part(section);
                for (int i=0; i<list.length(); i++)
                    defined.add(item.id * 256 + list.getJSONObject(i).getInt("buttonid"));
            }
        }
        for (Item item : items.values()) {
            if (!item.activity) devices++;
            require(items.keySet().containsAll(item.dependencies));
            if (item.excluded) continue;
            JSONArray macros = item.part("macros");
            for (int m = 0; m < macros.length(); m++) {
                JSONObject macro = macros.getJSONObject(m);
                Set<Integer> refs = new HashSet<>();
                edges.put(item.id * 256 + macro.getInt("buttonid"),refs);
                String data = macro.getString("librarydata");
                for (int p = 0; p < data.length(); p += 20) {
                    int ref = Integer.parseInt(data.substring(p,p+4),16);
                    if (ref == 65535) continue; // delay
                    checkButton(defined,ref >> 8,ref & 255);
                    refs.add(ref);
                }
            }
            JSONArray mappings = item.part("mappings");
            for (int i=0; i<mappings.length(); i++) {
                JSONObject row = mappings.getJSONObject(i);
                for (String press : PRESSES) {
                    int ref = row.getInt(press+"deviceid");
                    if (ref != 0 && ref != 255) checkButton(defined,ref,row.getInt(press+"buttonid"));
                }
            }
            JSONObject sort = item.part("sort").optJSONObject(0);
            if (sort != null) {
                String order = sort.getString("msg");
                for (int p=0; p<order.length(); p+=4)
                    checkButton(defined,item.id,Integer.parseInt(order.substring(p,p+2),16));
            }
            JSONObject source = item.part("source").optJSONObject(0);
            if (source != null) {
                for (String key : new String[]{"key_start","key_up","key_down","key_end","key_num","menu_msg"}) {
                    String data = source.getString(key);
                    int step = key.equals("menu_msg") ? 96 : key.equals("key_num") ? 14 : 18;
                    int count = key.equals("key_num") ? 10 : data.length()/step;
                    for (int i=0; i<count; i++) {
                        int button = Integer.parseInt(data.substring(i*step,i*step+2),16);
                        if (button != 0 && button != 255) checkButton(defined,item.id,button);
                    }
                }
            }
        }
        require(devices <= LIMIT && items.size() - devices <= LIMIT);
        Set<Integer> done = new HashSet<>();
        for (int node : edges.keySet()) visit(node,edges,new HashSet<>(),done);
    }

    private void checkButton(Set<Integer> defined, int device, int key) {
        // ca0 encodes the built-in input and power actions without a learned key.
        require(items.containsKey(device) && (items.get(device).excluded || defined.contains(device*256+key)
                || key == 197 || key == 198 || key == 199));
    }

    private static void visit(int node, Map<Integer,Set<Integer>> edges, Set<Integer> path, Set<Integer> done) {
        if (done.contains(node) || !edges.containsKey(node)) return;
        require(path.size() < 100 && path.add(node));
        for (int ref : edges.get(node)) visit(ref,edges,path,done);
        path.remove(node);
        done.add(node);
    }

    String encode() throws JSONException {
        JSONArray list = new JSONArray();
        for (Item item : items.values()) list.put(item.json());
        return new JSONObject().put("schema",1).put("family","X2").put("hub",hub)
                .put("hardware",hardware).put("firmware",firmware).put("items",list).toString();
    }

    static Snapshot decode(byte[] bytes) throws Exception {
        require(bytes.length <= Archive.MAX_BYTES);
        String data = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        // Limit depth before invoking Android's recursive JSONTokener. V1 always emits
        // compact canonical JSON; the final comparison also rejects extra/duplicate fields.
        int depth = 0, objects = 0;
        boolean quoted = false;
        for (int i=0; i<data.length(); i++) {
            char c = data.charAt(i);
            if (quoted && c == '\\') { i++; continue; }
            if (c == '"') quoted = !quoted;
            if (quoted) continue;
            require(c != '\'' && c != '/' && c != '#');
            if (c == '{' || c == '[') require(++depth <= 6 && ++objects <= 80000);
            if (c == '}' || c == ']') require(--depth >= 0);
        }
        require(depth == 0 && !quoted);
        JSONObject root = new JSONObject(data);
        require(number(root,"schema") == 1 && root.getString("family").equals("X2"));
        Snapshot result = new Snapshot(root.getString("hub"),number(root,"hardware"),number(root,"firmware"));
        JSONArray list = root.getJSONArray("items");
        require(list.length() <= 2 * LIMIT);
        for (int i=0; i<list.length(); i++) {
            JSONObject o = list.getJSONObject(i);
            Item item = new Item(o.getJSONObject("header"),o.getString("kind").equals("activities"),o.getBoolean("excluded"));
            if (!item.excluded) {
                for (String part : PARTS) {
                    JSONArray section = o.getJSONArray(part);
                    require(!item.activity || part.equals("macros") || part.equals("mappings") || section.length()==0);
                    item.section(part,section);
                }
            }
            result.add(item);
        }
        result.validate();
        require(data.equals(result.encode()));
        return result;
    }
}
