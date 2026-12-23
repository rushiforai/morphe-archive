package org.local.x2;

import java.util.*;
import org.json.*;
import org.local.x2.Snapshot.Item;

/** Pure planner. A selection is an explicit add, skip, positive target ID or negative keep-ID. */
final class Merge {
    static final int ADD = 0, SKIP = -256, RESOLVE = -257;
    final Snapshot source, target, expected;
    final Map<Integer,Integer> choices;
    final List<Entry> entries = new ArrayList<>();
    final List<Write> writes = new ArrayList<>();
    private final References refs = new References();
    private final Set<Integer> claimed = new HashSet<>();
    private final Set<Integer> occupied = new HashSet<>();
    private final List<Write> macros = new ArrayList<>(), mappings = new ArrayList<>();
    private boolean invalid;

    static final class Write {
        final String section, json;
        Write(String section, Object data) { this.section = section; json = data.toString(); }
    }

    static final class Entry {
        final Item item;
        final List<Integer> options = new ArrayList<>();
        final List<String> labels = new ArrayList<>();
        int selected = -1, order;
        String action, reason;
        Entry(Item item) { this.item = item; }
        void option(int code, String label) { options.add(code); labels.add(label); }
        void mark(String action, String reason) { this.action = action; this.reason = reason; }
    }

    Merge(Snapshot source, Snapshot target, Map<Integer,Integer> choices) throws JSONException {
        source.validate();
        target.validate();
        this.source = source;
        this.target = target;
        this.choices = new HashMap<>(choices);
        expected = new Snapshot(target.hub,target.hardware,target.firmware);
        expected.items.putAll(target.items);
        occupied.addAll(target.items.keySet());
        // Allocate in source display order, separately for each namespace.
        List<Item> ordered = new ArrayList<>(source.items.values());
        ordered.sort(Comparator.comparing((Item i) -> i.activity)
                .thenComparingInt(i -> i.header.optInt("sortorder")).thenComparingInt(i -> i.id));
        for (boolean activities : new boolean[]{false,true}) {
            for (Item item : ordered) if (item.activity == activities) select(item);
            for (Entry entry : entries)
                if (entry.item.activity == activities && entry.action == null) prepare(entry);
            writes.addAll(macros);
            writes.addAll(mappings);
            macros.clear();
            mappings.clear();
        }
        try { expected.validate(); }
        catch (IllegalArgumentException e) { invalid = true; }
        if (invalid || count("Conflict") > 0) writes.clear();
    }

    boolean ready() { return !writes.isEmpty(); }
    private int count(String action) {
        int n=0;
        for (Entry entry : entries) if (action.equals(entry.action)) n++;
        return n;
    }

    String summary() {
        StringBuilder text = new StringBuilder();
        for (String label : new String[]{"Unchanged","Add","Update","Conflict","Unsupported","Skip","Keep"}) {
            if (text.length()>0) text.append(" · ");
            text.append(label).append(": ").append(count(label));
        }
        if (invalid) text.append("\nThe combined configuration is invalid. Change the selection.");
        if (count("Conflict")>0) text.append("\nResolve conflicts or skip affected records before applying.");
        if (!ready()) text.append("\nNo writes scheduled.");
        return text.toString();
    }

    private static boolean same(JSONObject a, JSONObject b, String field) {
        return a.optString(field).equalsIgnoreCase(b.optString(field));
    }

    private static boolean compatible(Item a, Item b) {
        return !a.excluded && !b.excluded && a.activity == b.activity && a.type == b.type
                && same(a.header,b.header,"devicemodel");
    }

    private static boolean profile(Item a, Item b) throws JSONException {
        if (!compatible(a,b)) return false;
        if (a.activity) return !a.dependencies.isEmpty() && a.dependencies.equals(b.dependencies);
        String library = a.header.getString("libraryid");
        if (!library.matches("0+|f+"))
            return same(a.header,b.header,"libraryid") && same(a.header,b.header,"brandname");
        Set<String> keys = new HashSet<>();
        for (JSONObject key : References.index(a.part("keys")).values()) keys.add(References.fingerprint(key));
        if (keys.isEmpty()) return false;
        for (JSONObject key : References.index(b.part("keys")).values()) keys.remove(References.fingerprint(key));
        return keys.isEmpty();
    }

    private boolean participants(Item a, Item b) {
        Set<Integer> mapped = new TreeSet<>();
        for (int id : a.dependencies) {
            if (id == a.id) continue;
            if (!refs.ids.containsKey(id)) return false;
            mapped.add(refs.ids.get(id));
        }
        Set<Integer> actual = new TreeSet<>(b.dependencies);
        actual.remove(b.id);
        return !mapped.isEmpty() && mapped.equals(actual);
    }

    private boolean exact(Item a, Item b) throws JSONException {
        References normalized = new References();
        normalized.ids.putAll(refs.ids);
        normalized.ids.put(a.id,b.id);
        if (!normalized.ids.keySet().containsAll(a.dependencies)) return false;
        Item mapped = normalized.rewrite(a,b.header.getInt("sortorder"),b);
        return mapped.json().toString().equals(b.json().toString());
    }

    private void select(Item a) throws JSONException {
        Entry e = new Entry(a);
        entries.add(e);
        if (a.excluded) {
            e.mark("Unsupported","Credential-bearing or unknown command type. Reconfigure manually.");
            return;
        }
        List<Item> candidates = new ArrayList<>();
        boolean sameHub = source.hub.equals(target.hub);
        boolean reused = sameHub && target.items.containsKey(a.id);
        boolean duplicate = false;
        for (Item other : source.items.values())
            if (other != a && profile(a,other)) duplicate = true;
        int confident = RESOLVE;
        for (Item b : target.items.values()) {
            if (!compatible(a,b)) continue;
            boolean label = !a.name().isEmpty() && a.name().equalsIgnoreCase(b.name());
            boolean model = a.activity ? participants(a,b) : profile(a,b);
            boolean stable = sameHub && a.id == b.id;
            if (!model && !label && !stable) continue;
            candidates.add(b);
            // Slot and label alone are not evidence for an overwrite.
            if ((model && (label || stable)) || (label && exact(a,b))) confident = b.id;
            if (!model && stable) reused = true;
        }
        int suggested = candidates.isEmpty() && !reused && !duplicate ? ADD : RESOLVE;
        if (!duplicate && candidates.size()==1 && confident>0
                && (!reused || confident==a.id || exact(a,candidates.get(0)))) suggested = confident;
        for (Item candidate : candidates) {
            String label = "#" + candidate.id + " " + candidate.name();
            e.option(candidate.id,"Match / update " + label);
            e.option(-candidate.id,"Keep current " + label);
        }
        e.option(ADD,"Create separate");
        e.option(SKIP,"Skip");
        int option = choices.getOrDefault(a.id,suggested);
        e.selected = e.options.indexOf(option);
        if (e.selected < 0) {
            e.mark("Conflict","Ambiguous identity, duplicate model or reused slot. Choose explicitly.");
            return;
        }
        if (option == SKIP) { e.mark("Skip","Not imported."); return; }
        Item existing = target.items.get(Math.abs(option));
        int id = Math.abs(option);
        if (option == ADD) {
            int start = a.activity ? 101 : 1;
            int count = 0;
            id = start;
            for (int taken : occupied) if ((taken>=101) == a.activity) count++;
            while (occupied.contains(id)) id++;
            if (count >= Snapshot.LIMIT || id >= start+100) {
                e.mark("Conflict","No available X2 slots.");
                return;
            }
            occupied.add(id);
            Set<Integer> orders = new HashSet<>();
            for (Item item : target.items.values()) if (item.activity == a.activity)
                orders.add(item.header.optInt("sortorder"));
            for (Entry prior : entries) if (prior.item.activity == a.activity) orders.add(prior.order);
            e.order = 1;
            for (int taken : orders) if (taken < 250) e.order = Math.max(e.order,taken+1);
            while (orders.contains(e.order)) e.order = e.order % 250 + 1;
        } else {
            e.order = existing.header.getInt("sortorder");
        }
        if (!claimed.add(id)) {
            e.mark("Conflict","Another record already uses target #" + id + ".");
            return;
        }
        refs.link(a,id,existing);
        if (option < 0) e.mark("Keep","Retain #" + id + " and use its matching keys for dependencies.");
    }

    private void prepare(Entry e) throws JSONException {
        Item a = e.item;
        int id = refs.ids.get(a.id);
        Item old = target.items.get(id);
        if (!refs.ids.keySet().containsAll(a.dependencies)) {
            e.mark("Conflict","A referenced item is skipped, excluded or unresolved.");
            return;
        }
        Item mapped;
        try { mapped = refs.rewrite(a,e.order,old); }
        catch (IllegalArgumentException ex) {
            e.mark("Conflict","Missing or ambiguous key. Keep this target, create separately or skip.");
            return;
        }
        if (old != null) {
            update(e,mapped,old);
            return;
        }
        JSONArray keys = mapped.part("keys");
        for (int i=0; i<keys.length(); i++) {
            if (keys.getJSONObject(i).getString("librarydata").length()<4) {
                e.mark("Conflict","The stock writer cannot encode a single-byte key. Skip this item.");
                return;
            }
        }
        writes.add(new Write(mapped.kind(),mapped.header));
        if (!mapped.activity) {
            writes.add(new Write("power",mapped.header));
            if (keys.length()>0) writes.add(new Write("keys",keys));
            for (String part : new String[]{"sort","source"}) {
                JSONObject value = mapped.part(part).optJSONObject(0);
                if (value != null && (!part.equals("sort") || !value.getString("msg").isEmpty()))
                    writes.add(new Write(part,value));
            }
        }
        JSONArray steps = mapped.part("macros");
        for (int i=0; i<steps.length(); i++) macros.add(new Write("macros",steps.getJSONObject(i)));
        JSONArray presses = mapped.part("mappings");
        if (presses.length()>0) mappings.add(new Write("mappings",presses));
        expected.add(mapped);
        e.mark("Add","New #" + id + "; " + keys.length() + " keys, " + steps.length() + " macros, "
                + presses.length() + " mappings." + (mapped.type==3 ? " Pair Bluetooth again." : ""));
    }

    private static boolean contained(JSONArray imported, JSONArray current, String part) throws JSONException {
        if (imported.length()==0) return true;
        if (part.equals("source") || part.equals("sort")) return imported.toString().equals(current.toString());
        Map<Integer,JSONObject> target = References.index(current);
        for (JSONObject row : References.index(imported).values()) {
            JSONObject found = target.get(row.getInt("buttonid"));
            if (found == null || !row.toString().equals(found.toString())) return false;
        }
        return true;
    }

    private void update(Entry e, Item mapped, Item old) throws JSONException {
        List<String> blocked = new ArrayList<>(), changed = new ArrayList<>();
        for (String part : Snapshot.PARTS)
            if (!contained(mapped.part(part),old.part(part),part)) blocked.add(part);
        for (Iterator<String> it=mapped.header.keys(); it.hasNext();) {
            String field = it.next();
            if (mapped.header.get(field).equals(old.header.get(field))) continue;
            switch (field) {
            case "devicename": case "iconid": case "hiddenflag": case "irchannelstatus": case "powermode":
                changed.add(field);
                break;
            default: blocked.add(field);
            }
        }
        if (!blocked.isEmpty()) {
            e.mark("Conflict","Cannot safely replace " + String.join(", ",blocked)
                    + " on #" + old.id + ". Keep current, create separately or skip.");
            return;
        }
        if (changed.isEmpty()) {
            e.mark("Unchanged","Matches #" + old.id + "; target-only entries retained.");
            return;
        }
        Item combined = new Item(mapped.header,old.activity,false);
        for (String part : Snapshot.PARTS) combined.section(part,old.part(part));
        expected.items.put(old.id,combined);
        if (changed.size() > (changed.contains("powermode") ? 1 : 0))
            writes.add(new Write(old.activity ? "editActivity" : "editDevice",combined.header));
        if (changed.contains("powermode")) writes.add(new Write("power",combined.header));
        e.mark("Update","In place #" + old.id + " (" + old.name() + "): " + String.join(", ",changed));
    }
}
