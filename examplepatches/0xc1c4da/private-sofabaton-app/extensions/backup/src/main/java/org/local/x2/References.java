package org.local.x2;

import java.util.*;
import org.json.*;
import org.local.x2.Snapshot.Item;

/** Maps portable references; never guess which physical key a changed code represents. */
final class References {
    final Map<Integer,Integer> ids = new HashMap<>();
    private final Map<Integer,Map<Integer,Integer>> buttons = new HashMap<>();

    static String fingerprint(JSONObject key) throws JSONException {
        return key.getInt("librarytype") + ":" + key.getInt("buttoncode") + ":" + key.getString("librarydata");
    }

    static Map<Integer,JSONObject> index(JSONArray list) throws JSONException {
        Map<Integer,JSONObject> map = new TreeMap<>();
        for (int i=0; i<list.length(); i++) {
            JSONObject obj = list.getJSONObject(i);
            map.put(obj.getInt("buttonid"),obj);
        }
        return map;
    }

    void link(Item source, int id, Item target) throws JSONException {
        ids.put(source.id,id);
        if (target == null || source.activity) return;
        Map<Integer,JSONObject> existing = index(target.part("keys"));
        Map<Integer,Integer> mapping = new HashMap<>();
        Set<Integer> used = new HashSet<>();
        for (JSONObject key : index(source.part("keys")).values()) {
            int old = key.getInt("buttonid");
            String code = fingerprint(key);
            int match = -1;
            for (Map.Entry<Integer,JSONObject> candidate : existing.entrySet()) {
                if (!code.equals(fingerprint(candidate.getValue()))) continue;
                int slot = candidate.getKey();
                if (slot == old) { match = old; break; }
                match = match == -1 ? slot : -2;
            }
            if (match >= 0 && !used.add(match)) match = -2;
            mapping.put(old,match);
        }
        buttons.put(source.id,mapping);
    }

    private int button(int device, int key) {
        Map<Integer,Integer> local = buttons.get(device);
        int mapped = local == null ? key : local.getOrDefault(key,key);
        if (mapped < 0) throw new IllegalArgumentException("Unresolved button");
        return mapped;
    }

    private void replace(StringBuilder bytes, int offset, int device) {
        int p = offset*2;
        int before = Integer.parseInt(bytes.substring(p,p+2),16);
        bytes.replace(p,p+2,Snapshot.octet(button(device,before)));
    }

    private void input(JSONObject o, String field, int step, int count, int device) throws JSONException {
        StringBuilder bytes = new StringBuilder(o.getString(field));
        for (int p=0; p<count; p++) replace(bytes,p*step,device);
        o.put(field,bytes.toString());
    }

    Item rewrite(Item item, int order, Item existing) throws JSONException {
        int id = ids.get(item.id);
        JSONObject header = new JSONObject(item.header.toString()).put("deviceid",id).put("sortorder",order);
        if (existing != null) header.put("powerstatus",existing.header.getInt("powerstatus"));
        Item rewritten = new Item(header,item.activity,false);
        for (String part : Snapshot.PARTS) {
            JSONArray list = new JSONArray(item.part(part).toString());
            for (int i=0; i<list.length(); i++) {
                JSONObject row = list.getJSONObject(i).put("deviceid",id);
                switch (part) {
                case "keys":
                    row.put("buttonid",button(item.id,row.getInt("buttonid")));
                    break;
                case "mappings":
                    for (String press : Snapshot.PRESSES) {
                        int ref = row.getInt(press+"deviceid");
                        if (ref == 0 || ref == 255) continue;
                        row.put(press+"deviceid",ids.get(ref));
                        row.put(press+"buttonid",button(ref,row.getInt(press+"buttonid")));
                    }
                    break;
                case "macros":
                    StringBuilder data = new StringBuilder(row.getString("librarydata"));
                    for (int p=0; p<data.length(); p+=20) {
                        int ref = Integer.parseInt(data.substring(p,p+2),16);
                        if (ref == 255) continue;
                        data.replace(p,p+2,Snapshot.octet(ids.get(ref)));
                        replace(data,p/2+1,ref);
                    }
                    row.put("librarydata",data.toString());
                    break;
                case "sort":
                    input(row,"msg",2,row.getString("msg").length()/4,item.id);
                    break;
                case "source":
                    input(row,"menu_msg",48,row.getInt("sourcenum"),item.id);
                    for (String key : new String[]{"key_start","key_up","key_down","key_end"})
                        input(row,key,9,1,item.id);
                    input(row,"key_num",7,10,item.id);
                    break;
                }
            }
            rewritten.section(part,list);
        }
        return rewritten;
    }
}
